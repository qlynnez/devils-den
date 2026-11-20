package com.devilsden.criaturas.goals.abrigo;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A FOGUEIRA QUE QUEIMA LENHA (a V4, pacote 2; o plano da Alpha, 2.1 "As fraquezas"; a Q12 (a): "a fogueira afasta enquanto queima e apaga
 * sozinha sem lenha (3 a 6 min por tora), e aí ela avança, como no Trailer 3"). FATO: a fogueira do jogo nunca apaga sozinha
 * ({@code CampfireBlock.java:182}). Aqui (pelos mixins {@code FogueiraMixin} e {@code FogueiraDoBlocoMixin}, na comum e na das almas):
 * <ul>
 * <li>acesa, ela queima: a 1ª vez que acende, a lenha da receita (as 3 toras) dá de 3 a 6 min;</li>
 * <li>o clique com a lenha (a tag {@link Etiquetas#LENHA}: as toras, as tábuas e o carvão, a madeira morta da Terra junto) soma de 2 a 4 min, até o
 * teto de 12 a 15 min guardados (o teto de cada fogueira sai da posição); cheia, recusa sem gastar. Acesa ou apagada;</li>
 * <li>acabou, apaga: o {@code LIT} vira falso, com o chiado; acesa de novo sem lenha, apaga no tique seguinte.</li>
 * </ul>
 * Ela nunca apaga a fogueira: só o tempo. O raio de 4 a 6 blocos que a afasta só vale acesa (o avaliador lê o {@code LIT}). Os números são
 * PROPOSTA (a lista, B).
 */
public final class Fogueiras {
	/**
	 * A lenha: as toras, as tábuas e o carvão (data/devilsden_criaturas/tags/items/lenha.json). Numa classe à parte: o teste sem o jogo usa as
	 * contas daqui sem criar a etiqueta (a etiqueta criada fora do jogo pode falhar ao carregar a classe).
	 */
	public static final class Etiquetas {
		public static final TagKey<Item> LENHA = TagKey.create(Registries.ITEM, DevilsDenCriaturas.id("lenha"));

		private Etiquetas() {
		}
	}

	public static final int MINUTO = 60 * 20;
	public static final int ACESA_MIN = 3 * MINUTO;
	public static final int ACESA_MAX = 6 * MINUTO;
	public static final int SOMA_MIN = 2 * MINUTO;
	public static final int SOMA_MAX = 4 * MINUTO;
	public static final int TETO_MIN = 12 * MINUTO;
	public static final int TETO_MAX = 15 * MINUTO;
	/** O sal do teto de cada fogueira (a faixa da V4, pacote 2). */
	public static final long SAL_DO_TETO = 0xA1FA_0482L;

	private Fogueiras() {
	}

	/** O teto de lenha guardada da fogueira nesta posição (de 12 a 15 min, sempre o mesmo no mesmo lugar). */
	public static int teto(BlockPos pos) {
		double u = CustosDoCaminho.unidade(pos.asLong() ^ SAL_DO_TETO);
		return TETO_MIN + (int) Math.floor(u * (TETO_MAX - TETO_MIN + 1));
	}

	static int sortear(RandomSource random, int min, int max) {
		return min + random.nextInt(max - min + 1);
	}

	/** O tique da fogueira acesa (o {@code cookTick}, no servidor): gasta a lenha; acabou, apaga. */
	public static void queimar(Level level, BlockPos pos, BlockState estado, CampfireBlockEntity fogueira) {
		LenhaDaFogueira l = (LenhaDaFogueira) fogueira;
		int lenha = l.devilsden$lenha();
		if (lenha == LenhaDaFogueira.NOVA) {
			lenha = sortear(level.random, ACESA_MIN, ACESA_MAX);
		}
		lenha--;
		if (lenha <= 0) {
			l.devilsden$definirLenha(0);
			fogueira.setChanged();
			apagar(level, pos, estado);
			return;
		}
		l.devilsden$definirLenha(lenha);
		if (lenha % 20 == 0) {
			fogueira.setChanged();
		}
	}

	/** Apaga a fogueira (o molde da pá: o chiado, a fumaça e o {@code LIT} falso). */
	static void apagar(Level level, BlockPos pos, BlockState estado) {
		if (!CampfireBlock.isLitCampfire(estado)) {
			return;
		}
		level.setBlock(pos, estado.setValue(CampfireBlock.LIT, false), 11);
		CampfireBlock.dowse(null, level, pos, estado);
		SonsDoAbrigo.tocador().apagar(level, pos);
		AvisosDoAbrigo.avisar(null, AvisosDoAbrigo.Tipo.FOGUEIRA_APAGOU, pos, 0);
	}

	/**
	 * O clique na fogueira (o {@code CampfireBlock.use}, antes do jogo): com a lenha na mão, soma; devolve null se o item não é lenha (o jogo
	 * segue: a comida assa). No cliente, só o braço (a lenha guardada não vai ao cliente).
	 */
	@Nullable
	public static InteractionResult porLenha(Level level, BlockPos pos, Player jogador, InteractionHand mao) {
		ItemStack item = jogador.getItemInHand(mao);
		if (!item.is(Etiquetas.LENHA)) {
			return null;
		}
		if (level.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (!(level.getBlockEntity(pos) instanceof CampfireBlockEntity fogueira)) {
			return null;
		}
		LenhaDaFogueira l = (LenhaDaFogueira) fogueira;
		int lenha = l.devilsden$lenha();
		if (lenha == LenhaDaFogueira.NOVA) {
			lenha = sortear(level.random, ACESA_MIN, ACESA_MAX);
		}
		int teto = teto(pos);
		if (lenha >= teto) {
			l.devilsden$definirLenha(lenha);
			jogador.displayClientMessage(Component.translatableWithFallback("devilsden_criaturas.fogueira.cheia", "A fogueira está cheia."), true);
			return InteractionResult.CONSUME;
		}
		lenha = Math.min(teto, lenha + sortear(level.random, SOMA_MIN, SOMA_MAX));
		l.devilsden$definirLenha(lenha);
		fogueira.setChanged();
		if (!jogador.getAbilities().instabuild) {
			item.shrink(1);
		}
		SonsDoAbrigo.tocador().lenha(level, pos);
		int minutos = Math.max(1, Math.round(lenha / (float) MINUTO));
		jogador.displayClientMessage(Component.translatableWithFallback("devilsden_criaturas.fogueira.lenha", "Lenha para uns %s min.", minutos),
				true);
		return InteractionResult.CONSUME;
	}

	/** A lenha da fogueira em {@code pos} (os testes e o /dd), ou {@link Integer#MIN_VALUE} se não há fogueira. */
	public static int lenha(Level level, BlockPos pos) {
		return level.getBlockEntity(pos) instanceof CampfireBlockEntity f ? ((LenhaDaFogueira) f).devilsden$lenha() : Integer.MIN_VALUE;
	}

	/** Põe a lenha da fogueira em {@code pos} (os testes e o /dd). */
	public static boolean definirLenha(Level level, BlockPos pos, int tiques) {
		if (level.getBlockEntity(pos) instanceof CampfireBlockEntity f) {
			((LenhaDaFogueira) f).devilsden$definirLenha(tiques);
			f.setChanged();
			return true;
		}
		return false;
	}
}
