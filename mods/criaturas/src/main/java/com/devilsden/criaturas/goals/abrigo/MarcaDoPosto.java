package com.devilsden.criaturas.goals.abrigo;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.DevilsDenCriaturas;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * A MARCA DO POSTO (a V4, pacote 2; o plano da Alpha, 2.1 "A noite como jogo" 3; a crítica técnica M10): as posições que o JOGADOR pôs, num
 * anexo de chunk ({@link #TIPO}, a API de anexos da Fabric 0.92.12, experimental). Ela rói só essas posições: o que o mundo gerou é intocável
 * (o dono, a Q17). A marca é um anexo, não geração: nenhuma digital muda, e o anexo só existe no chunk em que o jogador pôs.
 * <ul>
 * <li>grava no {@code BlockItem.place} (o mixin {@code BlocoPostoMixin}), só com jogador, as duas metades da porta e da cama;</li>
 * <li>apaga no {@code PlayerBlockBreakEvents.AFTER} (o jogador quebrou);</li>
 * <li>vale só se o lugar ainda tem o bloco que o jogador pôs ({@link #posto}): a marca velha (o pistão, a explosão, o bloco que caiu) some
 * quando lida. O que não se marca não se rói: o erro fica a favor do jogador (os casos na lista, C).</li>
 * </ul>
 * Toda mudança chama o {@code setUnsaved(true)} do chunk (o javadoc do {@code AttachmentTarget}; o molde do {@code Vasculhar} da L0): sem
 * ele, a marca sumiria quando o chunk descarregasse sem outra mudança.
 */
public final class MarcaDoPosto {
	/** O anexo do chunk: devilsden_criaturas:postos. Registrado no onInitialize (antes do 1º chunk lido do disco). */
	public static final AttachmentType<MarcasDoChunk> TIPO = AttachmentRegistry.createPersistent(DevilsDenCriaturas.id("postos"),
			MarcasDoChunk.CODEC);

	private static boolean iniciada;

	private MarcaDoPosto() {
	}

	/** O anexo (ao carregar a classe) e o apagar ao quebrar. Chamado pelo {@code MetasDoAbrigo.iniciar()}. */
	public static void iniciar() {
		if (iniciada) {
			return;
		}
		iniciada = true;
		PlayerBlockBreakEvents.AFTER.register((level, jogador, pos, estado, be) -> desmarcar(level, pos));
	}

	/** O jogador pôs {@code estado} em {@code pos} (o mixin do BlockItem): marca, e a outra metade da porta e da cama. */
	public static void aoPor(Level level, @Nullable Player jogador, BlockPos pos, BlockState estado) {
		if (jogador == null || level.isClientSide) {
			return;
		}
		Block bloco = estado.getBlock();
		marcar(level, pos, bloco);
		if (estado.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			marcar(level, estado.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below(), bloco);
		}
		if (bloco instanceof BedBlock && estado.hasProperty(BedBlock.PART)) {
			Direction lado = BedBlock.getConnectedDirection(estado);
			marcar(level, pos.relative(lado), bloco);
		}
	}

	/** Marca a posição como posta pelo jogador com o bloco dado (o GameTest e o /dd põem por aqui). */
	public static void marcar(Level level, BlockPos pos, Block bloco) {
		LevelChunk chunk = chunk(level, pos);
		if (chunk == null) {
			return;
		}
		MarcasDoChunk m = chunk.getAttached(TIPO);
		if (m == null) {
			m = new MarcasDoChunk();
		}
		m.marcar(pos.asLong(), BuiltInRegistries.BLOCK.getKey(bloco));
		salvar(chunk, m);
	}

	/** Tira a marca da posição (o jogador quebrou, ela roeu). */
	public static void desmarcar(Level level, BlockPos pos) {
		LevelChunk chunk = chunk(level, pos);
		if (chunk == null) {
			return;
		}
		MarcasDoChunk m = chunk.getAttached(TIPO);
		if (m != null && m.desmarcar(pos.asLong())) {
			salvar(chunk, m);
		}
	}

	/** A posição foi posta pelo jogador, e ainda tem o bloco que ele pôs? */
	public static boolean posto(Level level, BlockPos pos) {
		return posto(level, pos, level.getBlockState(pos));
	}

	public static boolean posto(Level level, BlockPos pos, BlockState estado) {
		LevelChunk chunk = chunk(level, pos);
		if (chunk == null) {
			return false;
		}
		MarcasDoChunk m = chunk.getAttached(TIPO);
		if (m == null) {
			return false;
		}
		ResourceLocation bloco = m.bloco(pos.asLong());
		if (bloco == null) {
			return false;
		}
		if (bloco.equals(BuiltInRegistries.BLOCK.getKey(estado.getBlock()))) {
			return true;
		}
		// a marca velha: o lugar mudou de bloco (o pistão, a explosão, o bloco que caiu); sai agora
		m.desmarcar(pos.asLong());
		salvar(chunk, m);
		return false;
	}

	/** Quantas posições postas o chunk guarda (o /dd e o GameTest). */
	public static int quantos(@Nullable LevelChunk chunk) {
		MarcasDoChunk m = chunk == null ? null : chunk.getAttached(TIPO);
		return m == null ? 0 : m.tamanho();
	}

	/** O chunk carregado da posição, só no servidor (nada carrega por causa da marca). */
	@Nullable
	public static LevelChunk chunk(Level level, BlockPos pos) {
		if (!(level instanceof ServerLevel servidor)) {
			return null;
		}
		return servidor.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
	}

	/** Grava o valor (ou tira o anexo vazio) e marca o chunk para salvar. */
	private static void salvar(LevelChunk chunk, MarcasDoChunk m) {
		chunk.setAttached(TIPO, m.vazio() ? null : m);
		chunk.setUnsaved(true);
	}
}
