package com.devilsden.ruinas.loot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.povoado.Povoados;
import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * O VASCULHAR COMUM (a frente L0 da Alpha, 19/11/2026; o plano da Alpha, 2.2; a crítica técnica M10): o clique num bloco que guarda sem ser
 * contêiner (a mala, a bolsa, a gôndola, a gaveta, a lixeira cheia, a caixa militar fechada...) solta de uma vez o que ele tinha, até 3
 * pilhas, e o lugar fica vasculhado para sempre. Nenhum bloco com ficha a mais: a marca é a forma aberta do próprio bloco, se o desenho a
 * tem, ou a posição gravada num anexo do chunk (a Fabric API de anexos, experimental na 0.92.12), com o {@code setUnsaved(true)} depois:
 * sem ele, a marca sumiria quando o chunk descarregasse sem outra mudança, e o móvel soltaria de novo.
 * <p>
 * A decoração (a L1), o Carros (a L2) e as Ruínas (a L3) chamam o {@link #usar} no {@code use} dos seus blocos, com a tabela da
 * {@link TabelasDoLoot} e a chance do bloco (a da lista de cada frente: o vazio do lugar inteiro é de quem põe). O sorteio usa a semente do
 * mundo e da posição com um sal próprio: o mesmo mundo dá o mesmo achado no mesmo lugar, e nenhum sorteio da geração anda (nenhuma digital
 * muda: o vasculhar só existe no clique).
 */
public final class Vasculhar {
	/**
	 * As chaves das mensagens ao jogador (a revisão independente de 21/11/2026: nada fixo em português), no pt_br.json e no en_us.json das
	 * Ruínas, escritas pelo lab/gera_loot.py. A L3 (o RuinasQueGuardam) usa as mesmas.
	 */
	public static final String MENSAGEM_NADA = "devilsden_ruinas.vasculhar.nada";
	public static final String MENSAGEM_JA_REVIRADO = "devilsden_ruinas.vasculhar.ja_revirado";
	/** O máximo de pilhas que um clique solta (o "menor" das tabelas vasculhar/*). */
	public static final int MAXIMO_DE_PILHAS = 3;
	/** O sal da semente do achado (a posição e o mundo). */
	public static final long SAL_DO_VASCULHAR = 0x5EA2_C4A0_0001L;
	/** O sal do "há algo aqui?" (a chance de quem chama). */
	public static final long SAL_DA_CHANCE_DO_VASCULHAR = 0x5EA2_C4A0_0002L;

	/**
	 * Os blocos que se vasculham, de qualquer mod (cada um no próprio data/devilsden_ruinas/tags/blocks/vasculhaveis.json): o censo os conta, e
	 * o lugar de um deles posto à mão nasce marcado. PREGUIÇOSA (a ressalva do 1º expresso, 20/11/2026): a TagKey toca o Registries, que
	 * inicia o BuiltInRegistries e pede o Bootstrap do jogo; na inicialização da classe, ela derrubava o VasculharTest na suíte inteira (o
	 * "Not bootstrapped"). A classe não toca registro nenhum ao carregar (o VasculharTest.aClasseCarregaSemOBootstrap prova).
	 */
	public static TagKey<Block> vasculhaveis() {
		return Tag.VASCULHAVEIS;
	}

	/** O holder da tag: só inicia na primeira chamada do vasculhaveis(), já com o jogo de pé. */
	private static final class Tag {
		static final TagKey<Block> VASCULHAVEIS = TagKey.create(Registries.BLOCK, new ResourceLocation(DevilsDenRuinas.MOD_ID, "vasculhaveis"));
	}

	/** O que o clique deu. */
	public enum Resultado {
		/** soltou ao menos uma pilha */
		ACHOU,
		/** o lugar foi vasculhado agora, mas não tinha nada (a chance, ou a tabela vazia) */
		NADA,
		/** o lugar já tinha sido vasculhado: nada acontece */
		JA_VASCULHADO
	}

	/** As posições já vasculhadas de cada chunk (o BlockPos.asLong), gravadas com o chunk. */
	private static AttachmentType<List<Long>> vasculhados;
	/** O gancho da colocação já foi ligado. */
	private static boolean gancho;

	private Vasculhar() {
	}

	/**
	 * Registra o anexo do chunk. Chamado no onInitialize das Ruínas: o anexo precisa existir ANTES do primeiro chunk lido do disco (o anexo
	 * de tipo desconhecido é jogado fora na leitura).
	 */
	public static void registrar() {
		registrarAnexo();
		// o bloco que se vasculha, posto à mão, nasce "já revirado" (a ressalva da L3, 20/11/2026): sem isto, quebrar e pôr de novo daria o
		// loot outra vez, sem fim (o item põe o estado padrão: a forma fechada, ou o lugar novo sem marca). O gancho marca ANTES de o jogo
		// pôr (o UseBlockCallback vem antes do use do bloco e do BlockItem.place) e devolve o PASS: o jogo segue igual.
		if (!gancho) {
			gancho = true;
			UseBlockCallback.EVENT.register((jogador, level, mao, acerto) -> {
				marcarAoPor(level, jogador, mao, acerto, bloco -> bloco.defaultBlockState().is(vasculhaveis()));
				return InteractionResult.PASS;
			});
		}
	}

	/** Só o anexo (o VasculharTest o grava e o lê sem o jogo; o gancho da colocação é do onInitialize). */
	static void registrarAnexo() {
		if (vasculhados == null) {
			vasculhados = AttachmentRegistry.createPersistent(new ResourceLocation(DevilsDenRuinas.MOD_ID, "vasculhados"), Codec.LONG.listOf());
		}
	}

	/**
	 * Marca o lugar onde o jogador vai pôr um bloco que se vasculha (o item na mão é o de um bloco que o filtro aceita; o gancho usa a tag
	 * {@link #vasculhaveis()}). O lugar sai do mesmo BlockPlaceContext que o BlockItem.place usa; se o jogo não puser (o use de outro bloco
	 * consumiu o clique, o lugar ocupado), a marca fica num lugar vazio, sem efeito. Devolve o lugar marcado, ou null.
	 */
	@Nullable
	public static BlockPos marcarAoPor(Level level, Player jogador, InteractionHand mao, BlockHitResult acerto, Predicate<Block> vasculhavel) {
		if (!(level instanceof ServerLevel servidor) || jogador.isSpectator()) {
			return null;
		}
		ItemStack item = jogador.getItemInHand(mao);
		if (!(item.getItem() instanceof BlockItem bloco) || !vasculhavel.test(bloco.getBlock())) {
			return null;
		}
		BlockPlaceContext contexto = bloco.updatePlacementContext(new BlockPlaceContext(jogador, mao, item, acerto));
		if (contexto == null || !contexto.canPlace() || servidor.isOutsideBuildHeight(contexto.getClickedPos())) {
			return null;
		}
		BlockPos onde = contexto.getClickedPos();
		marcarComoVasculhado(servidor, onde);
		return onde;
	}

	/** Marca o lugar como já vasculhado (no anexo do chunk), sem sortear: o "chance 0" de quem precisa só da marca. */
	public static void marcarComoVasculhado(Level level, BlockPos pos) {
		ChunkAccess chunk = level.getChunk(pos);
		if (!marcas(chunk).contains(pos.asLong())) {
			marcar(chunk, pos.asLong());
		}
	}

	/** O tipo do anexo (registrado; o VasculharTest o grava e o lê como o chunk). */
	static AttachmentType<List<Long>> tipo() {
		if (vasculhados == null) {
			DevilsDenRuinas.LOGGER.warn("[vasculhar] o anexo foi registrado tarde (fora do onInitialize): as marcas dos chunks já lidos se perderam");
			registrarAnexo();
		}
		return vasculhados;
	}

	/**
	 * O {@code use} de um bloco que se vasculha. No cliente, só o braço (o cliente não sabe da marca do anexo). No servidor, o
	 * {@link #vasculhar}; o aviso na barra quando não acha nada ou o lugar já foi revirado ({@link #MENSAGEM_NADA}, {@link #MENSAGEM_JA_REVIRADO},
	 * na língua do jogador).
	 *
	 * @param tabela      a tabela da {@link TabelasDoLoot} (vasculhar/PAPEL, vasculhar/lixo, carga/mercadoria...)
	 * @param chance      a chance de o lugar ter algo (de 0 a 1; a da lista de quem chama)
	 * @param formaAberta o estado do bloco depois de vasculhado (a forma aberta do desenho), ou null para marcar no anexo do chunk
	 */
	public static InteractionResult usar(Level level, BlockPos pos, Player jogador, BlockHitResult hit, ResourceLocation tabela, double chance,
			@Nullable BlockState formaAberta) {
		if (!(level instanceof ServerLevel servidor)) {
			return InteractionResult.SUCCESS;
		}
		Resultado r = vasculhar(servidor, pos, jogador, hit.getDirection(), tabela, chance, formaAberta);
		if (r == Resultado.NADA) {
			jogador.displayClientMessage(Component.translatable(MENSAGEM_NADA), true);
		} else if (r == Resultado.JA_VASCULHADO) {
			jogador.displayClientMessage(Component.translatable(MENSAGEM_JA_REVIRADO), true);
		}
		return InteractionResult.CONSUME;
	}

	/**
	 * Vasculha o lugar (no servidor): a marca do anexo vem PRIMEIRO, para qualquer bloco (inclusive os que se vasculham pela forma: o posto à
	 * mão nasce marcado). Se ainda não foi vasculhado, decide pela chance se há algo, sorteia a tabela, solta até
	 * {@link #MAXIMO_DE_PILHAS} pilhas pela face (ou do meio do bloco, sem a face) e marca o lugar: passa à forma aberta, ou grava a posição
	 * no anexo do chunk com o {@code setUnsaved(true)}.
	 */
	public static Resultado vasculhar(ServerLevel level, BlockPos pos, @Nullable Player jogador, @Nullable Direction face,
			ResourceLocation tabela, double chance, @Nullable BlockState formaAberta) {
		LevelChunk chunk = level.getChunkAt(pos);
		long chave = pos.asLong();
		if (marcas(chunk).contains(chave)) {
			return Resultado.JA_VASCULHADO;
		}
		long base = semente(level.getSeed(), pos);
		List<ItemStack> achados = temAlgo(base, chance) ? sortear(level, pos, jogador, tabela, base) : List.of();
		for (ItemStack pilha : achados) {
			if (face != null) {
				Block.popResourceFromFace(level, pos, face, pilha);
			} else {
				Block.popResource(level, pos, pilha);
			}
		}
		if (formaAberta != null) {
			level.setBlock(pos, formaAberta, Block.UPDATE_ALL);
		} else {
			marcar(chunk, chave);
		}
		return achados.isEmpty() ? Resultado.NADA : Resultado.ACHOU;
	}

	/** O lugar já foi vasculhado (marcado no anexo do chunk)? A forma aberta, quem sabe é o próprio bloco. */
	public static boolean jaVasculhado(Level level, BlockPos pos) {
		return marcas(level.getChunk(pos)).contains(pos.asLong());
	}

	/** As posições vasculhadas do chunk (o BlockPos.asLong), ou a lista vazia. */
	public static List<Long> marcas(ChunkAccess chunk) {
		List<Long> marcas = chunk.getAttached(tipo());
		return marcas == null ? List.of() : marcas;
	}

	/** Grava a posição no anexo do chunk e marca o chunk para salvar (sem o setUnsaved, o anexo sozinho não grava: a crítica técnica M10). */
	static void marcar(ChunkAccess chunk, long chave) {
		List<Long> novas = new ArrayList<>(marcas(chunk));
		novas.add(chave);
		chunk.setAttached(tipo(), novas);
		chunk.setUnsaved(true);
	}

	private static List<ItemStack> sortear(ServerLevel level, BlockPos pos, @Nullable Player jogador, ResourceLocation tabela, long base) {
		LootTable t = level.getServer().getLootData().getLootTable(tabela);
		if (t == LootTable.EMPTY) {
			// a tabela que falta vira o vazio sem erro no jogo (LootDataResolver): aqui, o aviso
			DevilsDenRuinas.LOGGER.warn("[vasculhar] não há a tabela {} (em {})", tabela, pos.toShortString());
			return List.of();
		}
		LootParams.Builder params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos));
		if (jogador != null) {
			params.withLuck(jogador.getLuck()).withParameter(LootContextParams.THIS_ENTITY, jogador);
		}
		List<ItemStack> itens = t.getRandomItems(params.create(LootContextParamSets.CHEST), Povoados.mistura(base));
		return itens.size() > MAXIMO_DE_PILHAS ? List.copyOf(itens.subList(0, MAXIMO_DE_PILHAS)) : itens;
	}

	/** A semente do lugar: o mundo e a posição, com o sal do vasculhar (nenhum sorteio da geração anda). */
	static long semente(long sementeDoMundo, BlockPos pos) {
		return Povoados.mistura(sementeDoMundo ^ pos.asLong() * 0x9E3779B97F4A7C15L ^ SAL_DO_VASCULHAR);
	}

	/** O lugar tem algo? A chance de quem chama, pela semente do lugar (sempre a mesma resposta no mesmo lugar). */
	static boolean temAlgo(long semente, double chance) {
		return chance >= 1.0 || (Povoados.mistura(semente ^ SAL_DA_CHANCE_DO_VASCULHAR) >>> 11) * 0x1.0p-53 < chance;
	}
}
