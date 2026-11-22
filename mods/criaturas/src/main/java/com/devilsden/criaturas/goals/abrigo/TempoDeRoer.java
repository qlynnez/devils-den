package com.devilsden.criaturas.goals.abrigo;

import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.navegacao.Folhas;
import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;

import net.fabricmc.fabric.api.tag.convention.v1.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.RedstoneWallTorchBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * O TEMPO DE ROER (a V4, pacote 2; o plano da Alpha, 2.1 "A noite como jogo" 3 e 9; a lista {@code lista-v4-abrigo.md}, D e E): o que ela pode
 * abrir do que o JOGADOR pôs, e quanto tempo leva. Um bloco por vez, pela dureza ({@code getDestroySpeed}): abaixo de 1, de 4 a 8 s; de 1 a
 * 2,5, de 15 a 30 s; acima de 2,5 e abaixo de 10, de 45 a 90 s; de 10 em diante (e o inquebrável), nunca. A porta de madeira (a porta, o
 * alçapão, o portão da cerca), da N2, ela abre em 6 a 10 s; o vidro quebra em 1 a 2 s. Na noite pesada, tudo 30% mais rápido (o tempo ÷ 1,3).
 * <p>
 * O que dá luz não se rói (a lanterna na parede, a abóbora acesa, a fogueira acesa): é a fraqueza dela. A célula que SEGURA uma luz também
 * não ({@link #seguraLuz}: a tocha de parede presa nela, a luz em pé em cima, a lanterna pendurada embaixo): ela nunca apaga nada (a revisão
 * independente, 21/11/2026). O que não colide (a tocha, a flor) não fecha nada: não há o que roer. Os números são PROPOSTA; o sorteio
 * dentro da faixa sai da semente dela e da posição (o mesmo bloco, a mesma criatura, o mesmo tempo).
 */
public final class TempoDeRoer {
	/** As faixas de dureza (em segundos). */
	public enum Faixa {
		MOLE(4, 8), MEDIA(15, 30), DURA(45, 90), NUNCA(-1, -1);

		public final int min;
		public final int max;

		Faixa(int min, int max) {
			this.min = min;
			this.max = max;
		}
	}

	/** O que ela faz com a célula. */
	public enum Tipo {
		/** pela dureza */
		ROER,
		/** a porta de madeira: abre (da N2) */
		PORTA,
		/** o vidro: quebra (da N2) */
		VIDRO
	}

	public static final int PORTA_MIN = 6;
	public static final int PORTA_MAX = 10;
	public static final int VIDRO_MIN = 1;
	public static final int VIDRO_MAX = 2;
	/** A noite pesada: 30% mais rápido. */
	public static final double PESADA = 1.3;
	/** A dureza que nunca se rói. */
	public static final float DUREZA_NUNCA = 10.0F;
	/** O sal do sorteio do tempo dentro da faixa (a faixa da V4, pacote 2). */
	public static final long SAL_DO_TEMPO = 0xA1FA_0481L;

	private TempoDeRoer() {
	}

	/** A faixa da dureza (a borda de 2,5 fica na do meio, como no plano: "1 a 2,5"). */
	public static Faixa faixa(float dureza) {
		if (dureza < 0.0F || dureza >= DUREZA_NUNCA) {
			return Faixa.NUNCA;
		}
		if (dureza < 1.0F) {
			return Faixa.MOLE;
		}
		return dureza <= 2.5F ? Faixa.MEDIA : Faixa.DURA;
	}

	/** O mínimo de segundos do tipo e da dureza (-1: nunca). */
	public static int minimo(Tipo tipo, float dureza) {
		return switch (tipo) {
			case PORTA -> PORTA_MIN;
			case VIDRO -> VIDRO_MIN;
			case ROER -> faixa(dureza).min;
		};
	}

	/** O máximo de segundos do tipo e da dureza (-1: nunca). */
	public static int maximo(Tipo tipo, float dureza) {
		return switch (tipo) {
			case PORTA -> PORTA_MAX;
			case VIDRO -> VIDRO_MAX;
			case ROER -> faixa(dureza).max;
		};
	}

	/** Os segundos médios (o custo do caminho da brecha). */
	public static float segundosMedios(Tipo tipo, float dureza) {
		return (minimo(tipo, dureza) + maximo(tipo, dureza)) / 2.0F;
	}

	/** Os tiques de abrir: o sorteio {@code u} (de 0 a 1) dentro da faixa, ÷ 1,3 na noite pesada; no mínimo 1. */
	public static int tiques(int minimoS, int maximoS, double u, boolean pesada) {
		double s = minimoS + (maximoS - minimoS) * Math.max(0.0, Math.min(1.0, u));
		if (pesada) {
			s /= PESADA;
		}
		return Math.max(1, (int) Math.round(s * 20.0));
	}

	/** O sorteio dentro da faixa: a semente dela e a posição. */
	public static double sorteio(long semente, long posicao) {
		return CustosDoCaminho.unidade(semente ^ posicao * 0x9E3779B97F4A7C15L ^ SAL_DO_TEMPO);
	}

	/** A porta de madeira (a porta, o alçapão, o portão da cerca: as tags do jogo). */
	public static boolean portaDeMadeira(BlockState estado) {
		return estado.is(BlockTags.WOODEN_DOORS) || estado.is(BlockTags.WOODEN_TRAPDOORS) || estado.is(BlockTags.FENCE_GATES);
	}

	/**
	 * O vidro: o som de vidro do jogo ({@code SoundType.GLASS}), o VIDRO da S0 ({@code SonsDosMateriais.tipo(Material.VIDRO)}, outro objeto,
	 * sempre o mesmo: o balcão, o box e as garrafas da decoração; a revisão independente, 21/11/2026) ou as tags de vidro da convenção (os
	 * blocos e os painéis).
	 */
	public static boolean vidro(BlockState estado) {
		SoundType som = estado.getSoundType();
		return som == SoundType.GLASS || som == SonsDosMateriais.tipo(Material.VIDRO) || estado.is(ConventionalBlockTags.GLASS_BLOCKS)
				|| estado.is(ConventionalBlockTags.GLASS_PANES);
	}

	/**
	 * A porta de madeira posta que ela FORÇA (da N2; na N1, bate): a de folha de través ({@link Folhas#atravessada}: a porta comum fechada,
	 * o alçapão posto no chão do vão e aberto, a porta de lado aberta), o alçapão fechado (o tampão) e o portão fechado. A folha encostada
	 * (a porta aberta no batente, a porta de lado fechada contra a parede, o alçapão aberto contra a parede) é passagem, não porta a forçar
	 * (a 8ª onda da revisão, 22/11/2026, o item 2). Forçar a de través é tirar a folha do vão: a fechada abre; a que já está aberta é rompida
	 * (a 9ª onda, o laço: antes, forçar a aberta a fechava, e a porta entre batentes sem face firme, de través aberta e fechada, abria e
	 * fechava sem fim).
	 */
	static boolean aForcar(BlockGetter level, BlockPos pos, BlockState estado) {
		if (Folhas.lado(estado) != null) {
			return Folhas.atravessada(level, pos, estado);
		}
		return fechada(estado);
	}

	/** Fechada (a porta, o alçapão e o portão têm a propriedade OPEN). */
	public static boolean fechada(BlockState estado) {
		return !estado.hasProperty(BlockStateProperties.OPEN) || !estado.getValue(BlockStateProperties.OPEN);
	}

	/**
	 * O que ela faz com a célula, ou null se não pode (não foi o jogador que pôs, dá luz, segura uma luz, não colide, é dura demais). Só no
	 * servidor.
	 */
	@Nullable
	public static Tipo tipo(ServerLevel level, BlockPos pos, BlockState estado) {
		return tipo(level, pos, estado, false);
	}

	/**
	 * O mesmo, com {@code doPilar}: a célula é do pilar que afunda ({@code RoerOAbrigo.doPilar}: debaixo de onde ela acha que ele está, com a
	 * coluna posta em cima). Nela, a luz presa não impede o roer (a decisão do integrador, 21/11/2026): a coluna desce para o lugar dela, e a
	 * luz fica presa no bloco que desce. A regra "a célula que segura uma luz não se rói" continua nas paredes.
	 */
	@Nullable
	public static Tipo tipo(ServerLevel level, BlockPos pos, BlockState estado, boolean doPilar) {
		if (estado.isAir() || estado.getLightEmission() > 0) {
			return null;
		}
		if (portaDeMadeira(estado)) {
			return aForcar(level, pos, estado) && MarcaDoPosto.posto(level, pos, estado) && (doPilar || !seguraLuz(level, pos)) ? Tipo.PORTA : null;
		}
		if (estado.getCollisionShape(level, pos).isEmpty()) {
			return null;
		}
		Tipo t = vidro(estado) ? Tipo.VIDRO : faixa(estado.getDestroySpeed(level, pos)) == Faixa.NUNCA ? null : Tipo.ROER;
		return t != null && MarcaDoPosto.posto(level, pos, estado) && (doPilar || !seguraLuz(level, pos)) ? t : null;
	}

	/** Os segundos médios de abrir a célula (o custo do caminho da brecha), ou -1 se ela não pode. */
	public static float segundosParaAbrir(ServerLevel level, BlockPos pos, BlockState estado) {
		return segundosParaAbrir(level, pos, estado, false);
	}

	/** O mesmo, na célula do pilar que afunda ({@code doPilar}: a luz presa não impede). */
	public static float segundosParaAbrir(ServerLevel level, BlockPos pos, BlockState estado, boolean doPilar) {
		Tipo t = tipo(level, pos, estado, doPilar);
		return t == null ? -1.0F : segundosMedios(t, estado.getDestroySpeed(level, pos));
	}

	/**
	 * A célula SEGURA uma luz (a revisão independente, 21/11/2026): uma luz vizinha (ou o fogo) que perde o apoio se a célula sair. "Ela nunca
	 * apaga nada" só pede isto: que ela não roa a célula que segura a luz. A luz parada em volta (a tocha de dentro, as do kit) não protege
	 * mais as 9 células do cubo: a brecha sai pela coluna ao lado.
	 */
	public static boolean seguraLuz(BlockGetter level, BlockPos pos) {
		return seguraLuz(level, pos, p -> false);
	}

	/** O mesmo, sem contar as luzes em {@code ignorar} (o pilar: a luz que desce junto com a coluna não perde o apoio). */
	public static boolean seguraLuz(BlockGetter level, BlockPos pos, Predicate<BlockPos> ignorar) {
		for (Direction d : Direction.values()) {
			BlockPos v = pos.relative(d);
			BlockState s = level.getBlockState(v);
			if ((s.getLightEmission() > 0 || s.is(BlockTags.FIRE)) && !ignorar.test(v) && presa(level, v, s, d.getOpposite())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A luz {@code s} em {@code v} está presa no vizinho do lado {@code lado} (a direção da luz para ele)? A presa pela face: a tocha de parede
	 * (a do jogo, a das almas, a de redstone: o FACING aponta para fora do apoio), o que tem o FACING de 6 lados (a drusa de ametista, a vara do
	 * End), o que marca a face (o líquen brilhante, o fogo do lado: as propriedades do {@code PipeBlock}); a pendurada (a lanterna, as
	 * trepadeiras das cavernas), no de cima; o resto que não é bloco cheio, em pé no de baixo (a tocha, a vela, a lanterna no chão, o fogo, a
	 * fogueira). O bloco de luz cheio (a abóbora acesa, a pedra luminosa) fica de pé sozinho.
	 */
	static boolean presa(BlockGetter level, BlockPos v, BlockState s, Direction lado) {
		if (s.isCollisionShapeFullBlock(level, v)) {
			return false;
		}
		Block b = s.getBlock();
		if (b instanceof WallTorchBlock || b instanceof RedstoneWallTorchBlock) {
			return lado.getAxis().isHorizontal() && s.getValue(HorizontalDirectionalBlock.FACING) == lado.getOpposite();
		}
		if (s.hasProperty(BlockStateProperties.FACING)) {
			return s.getValue(BlockStateProperties.FACING) == lado.getOpposite();
		}
		if (s.hasProperty(BlockStateProperties.HANGING)) {
			return s.getValue(BlockStateProperties.HANGING) ? lado == Direction.UP : lado == Direction.DOWN;
		}
		if (b instanceof CaveVines) {
			return lado == Direction.UP;
		}
		BooleanProperty face = PipeBlock.PROPERTY_BY_DIRECTION.get(lado);
		if (s.hasProperty(face)) {
			return s.getValue(face);
		}
		return lado == Direction.DOWN;
	}
}
