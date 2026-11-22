package com.devilsden.ruinas.client;

import java.util.List;
import java.util.function.Function;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.devilsden.ruinas.BlocosDaRua3R;
import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.bloco.DefensaBlockEntity;
import com.devilsden.ruinas.estrada.DesenhoDaDefensa;
import com.devilsden.ruinas.estrada.FichaDaDefensa;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Desenha a DEFENSA CONTÍNUA (a frente B3 dos ajustes da Alpha, 22/11/2026; o pedido do dono: os guard rails que se emendam como os
 * trilhos; a opção B do escopo, como a lança da cancela e o arame da cerca): as faces do DesenhoDaDefensa (a lâmina de junta a junta, a
 * ponta, o corte e o poste), com as texturas do modelo de antes no atlas dos blocos. UMA passada só, num tipo de desenho só (o recorte das
 * entidades no atlas dos blocos, sem o descarte das faces de trás): a ferrugem é a outra textura, nunca uma camada por cima (a lição
 * o-iris-inverte-as-passadas-do-block-entity). O vizinho que faltou (o bloco quebrado, o chunk carregado sem ele) vira o CORTE (o "faltou"
 * do FiosRenderer), conferido a cada 40 tiques. Desenhado mesmo fora da tela do bloco (a lâmina passa dele), uma vez por quadro e só no
 * campo de visão (GuardaDoQuadro), até 256 blocos (o alcance do Ultra: a defensa some só com o chão).
 */
public class DefensaRenderer implements BlockEntityRenderer<DefensaBlockEntity> {
	private static final ResourceLocation LAMINA = DevilsDenRuinas.id("block/r3_lamina");
	private static final ResourceLocation LAMINA_FERRUGEM = DevilsDenRuinas.id("block/r3_lamina_ferrugem");
	private static final ResourceLocation LAMINA_AMASSADA = DevilsDenRuinas.id("block/r3_lamina_amassada");
	private static final ResourceLocation POSTE_C = DevilsDenRuinas.id("block/r3_poste_c");
	/** A distância de desenho (blocos): a de 16 chunks, a maior dos degraus. */
	public static final int DISTANCIA = 256;

	public DefensaRenderer(BlockEntityRendererProvider.Context contexto) {
	}

	@Override
	public void render(DefensaBlockEntity be, float parcial, PoseStack pose, MultiBufferSource buffers, int luz, int overlay) {
		FichaDaDefensa f = be.ficha();
		BlockState estado = be.getBlockState();
		if (f == null || !estado.is(BlocosDaRua3R.DEFENSA_METALICA) || !estado.getValue(BlocosDaRua3R.CONTINUA)) {
			return;
		}
		if (!GuardaDoQuadro.desenhar(be, be.caixaDeDesenho())) {
			return;
		}
		Level level = be.getLevel();
		if (level != null && be.conferirVizinhos(level.getGameTime())) {
			be.faltaram(faltou(level, be.getBlockPos(), f.fimA(), f.vizA()), faltou(level, be.getBlockPos(), f.fimB(), f.vizB()));
		}
		List<DesenhoDaDefensa.Quad> quads = be.quads();
		Function<ResourceLocation, TextureAtlasSprite> atlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
		TextureAtlasSprite[] sprites = {atlas.apply(estado.getValue(BlocosDaRua3R.FERRUGEM_FORTE) ? LAMINA_FERRUGEM : LAMINA), atlas.apply(LAMINA_AMASSADA),
				atlas.apply(POSTE_C)};
		VertexConsumer v = buffers.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
		Matrix4f m = pose.last().pose();
		Matrix3f n = pose.last().normal();
		for (DesenhoDaDefensa.Quad q : quads) {
			TextureAtlasSprite s = sprites[q.textura()];
			float[] a = q.v();
			for (int i = 0; i < 4; i++) {
				int k = i * 5;
				v.vertex(m, a[k], a[k + 1], a[k + 2]).color(1.0F, 1.0F, 1.0F, 1.0F).uv(s.getU(a[k + 3]), s.getV(a[k + 4])).overlayCoords(overlay).uv2(luz)
						.normal(n, q.nx(), q.ny(), q.nz()).endVertex();
			}
		}
	}

	/**
	 * A ponta que CONTINUA perdeu o vizinho? (o chunk dele carregado e nenhuma defensa no bloco dono dele, um bloco para cima ou para baixo:
	 * o jogador quebrou, ou a coluna era de outra estrada)
	 */
	private static boolean faltou(Level level, BlockPos origem, int fim, int vizinho) {
		if (fim != FichaDaDefensa.CONTINUA) {
			return false;
		}
		int[] d = FichaDaDefensa.doVizinho(vizinho);
		if (d == null) {
			return true;
		}
		BlockPos alvo = origem.offset(d[0], d[1], d[2]);
		if (!level.hasChunkAt(alvo)) {
			return false;
		}
		for (int dy = -1; dy <= 1; dy++) {
			if (level.getBlockState(alvo.offset(0, dy, 0)).is(BlocosDaRua3R.DEFENSA_METALICA)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public boolean shouldRenderOffScreen(DefensaBlockEntity be) {
		return true;
	}

	@Override
	public int getViewDistance() {
		return DISTANCIA;
	}
}
