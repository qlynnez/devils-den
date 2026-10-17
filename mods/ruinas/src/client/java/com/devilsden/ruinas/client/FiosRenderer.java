package com.devilsden.ruinas.client;

import org.joml.Matrix4f;

import com.devilsden.ruinas.BlocosDaEnergia;
import com.devilsden.ruinas.bloco.FiosBlockEntity;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Desenha os FIOS de um poste ou de uma torre (a atualização de variação, a frente 1E, 17/10/2026; o plano da variação §5.4 B): cada pedaço
 * da FichaDosFios é uma fita de 24 pedaços como a guia do jogo (MobRenderer.renderLeash do 1.20.1: o RenderType.leash, a cor por vértice e a
 * luz, sem textura; uma tira que vai e volta, as duas faces em X), cinza-escuro, a luz de cada ponta (LevelRenderer.getLightColor). A
 * ponta que faltou: o meio-vão cujo poste da outra ponta está num chunk carregado e não tem o bloco do alto da rede (a Estrada não o pôs)
 * vira o fio pendurado. Desenhado mesmo fora da tela do pé (o fio passa do bloco), uma vez por quadro e só no campo de visão
 * (GuardaDoQuadro): até 128 blocos nos postes e 256 nas torres.
 */
public class FiosRenderer implements BlockEntityRenderer<FiosBlockEntity> {
	private static final int PEDACOS = 24;

	public FiosRenderer(BlockEntityRendererProvider.Context contexto) {
	}

	@Override
	public void render(FiosBlockEntity be, float parcial, PoseStack pose, MultiBufferSource buffers, int luz, int overlay) {
		if (be.fios().isEmpty() || !GuardaDoQuadro.desenhar(be, be.caixaDeDesenho())) {
			return;
		}
		Level level = be.getLevel();
		BlockPos origem = be.getBlockPos();
		boolean daTorre = be.getBlockState().is(BlocosDaEnergia.PONTA_DA_TORRE);
		for (FichaDosFios.Fio f : be.fios()) {
			FichaDosFios.Fio fio = f.confere() && faltou(level, origem, f) ? pendurado(f) : f;
			desenhar(fio, pose, buffers, level, origem, luz, daTorre);
		}
	}

	/** O poste da outra ponta faltou? (o chunk dele carregado e nenhum bloco da rede no alto, a um bloco para cima ou para baixo) */
	private static boolean faltou(Level level, BlockPos origem, FichaDosFios.Fio f) {
		if (level == null) {
			return false;
		}
		BlockPos alvo = origem.offset(f.cx(), f.cy(), f.cz());
		if (!level.hasChunkAt(alvo)) {
			return false;
		}
		for (int dy = -1; dy <= 1; dy++) {
			BlockState s = level.getBlockState(alvo.offset(0, dy, 0));
			if (s.is(BlocosDaEnergia.ISOLADOR_DO_POSTE) || s.is(BlocosDaEnergia.CRUZETA) || s.is(BlocosDaEnergia.PONTA_DA_TORRE)) {
				return false;
			}
		}
		return true;
	}

	/** O meio-vão que perdeu a outra ponta: o fio pendurado da ponta de cá (1 bloco para o lado do vão, 3 para baixo). */
	private static FichaDosFios.Fio pendurado(FichaDosFios.Fio f) {
		double hx = f.bx() - f.ax();
		double hz = f.bz() - f.az();
		double hl = Math.max(1e-6, Math.hypot(hx, hz));
		double ay = f.ay() + f.dy();
		return new FichaDosFios.Fio(f.ax(), ay, f.az(), f.ax() + hx / hl, ay - 3, f.az() + hz / hl, 0.12, 0, 1, 0, f.grossura(), false, 0, 0, 0);
	}

	/** Uma fita de PEDACOS pedaços de ta a tb (a tira que vai e volta, como a guia: as duas faces em X). */
	private static void desenhar(FichaDosFios.Fio f, PoseStack pose, MultiBufferSource buffers, Level level, BlockPos origem, int luz, boolean daTorre) {
		double[] a = f.em(f.ta());
		double[] b = f.em(f.tb());
		int luzA = luzEm(level, origem, a, luz);
		int luzB = luzEm(level, origem, b, luz);
		double hx = b[0] - a[0];
		double hz = b[2] - a[2];
		double hl = Math.hypot(hx, hz);
		// a largura da fita, de través do fio no plano (o fio de pé, sem direção no chão, usa o x)
		float g = f.grossura() / 2;
		float ox = hl < 1e-6 ? g : (float) (hz / hl) * g;
		float oz = hl < 1e-6 ? 0 : (float) (-hx / hl) * g;
		VertexConsumer v = buffers.getBuffer(RenderType.leash());
		Matrix4f m = pose.last().pose();
		float cinza = daTorre ? 0.34F : 0.22F;
		for (int i = 0; i <= PEDACOS; i++) {
			par(v, m, f, i, false, luzA, luzB, ox, oz, g, cinza);
		}
		for (int i = PEDACOS; i >= 0; i--) {
			par(v, m, f, i, true, luzA, luzB, ox, oz, g, cinza);
		}
	}

	private static void par(VertexConsumer v, Matrix4f m, FichaDosFios.Fio f, int i, boolean volta, int luzA, int luzB, float ox, float oz, float g,
			float cinza) {
		float r = i / (float) PEDACOS;
		double t = f.ta() + (f.tb() - f.ta()) * r;
		double[] p = f.em(t);
		int bloco = (int) (LightTexture.block(luzA) + (LightTexture.block(luzB) - LightTexture.block(luzA)) * r);
		int ceu = (int) (LightTexture.sky(luzA) + (LightTexture.sky(luzB) - LightTexture.sky(luzA)) * r);
		int luz = LightTexture.pack(bloco, ceu);
		float tom = i % 2 == (volta ? 1 : 0) ? 0.8F : 1.0F;
		float c = cinza * tom;
		float x = (float) p[0];
		float y = (float) p[1];
		float z = (float) p[2];
		if (!volta) {
			v.vertex(m, x - ox, y + g, z - oz).color(c, c, c, 1.0F).uv2(luz).endVertex();
			v.vertex(m, x + ox, y - g, z + oz).color(c, c, c, 1.0F).uv2(luz).endVertex();
		} else {
			v.vertex(m, x - ox, y - g, z - oz).color(c, c, c, 1.0F).uv2(luz).endVertex();
			v.vertex(m, x + ox, y + g, z + oz).color(c, c, c, 1.0F).uv2(luz).endVertex();
		}
	}

	/** A luz no ponto (relativo ao canto do bloco), ou a do bloco, se o mundo não estiver à mão. */
	private static int luzEm(Level level, BlockPos origem, double[] p, int luzDoBloco) {
		if (level == null) {
			return luzDoBloco;
		}
		return LevelRenderer.getLightColor(level, BlockPos.containing(origem.getX() + p[0], origem.getY() + p[1] + 0.2, origem.getZ() + p[2]));
	}

	@Override
	public boolean shouldRenderOffScreen(FiosBlockEntity be) {
		return true;
	}

	@Override
	public int getViewDistance() {
		return 256;
	}

	@Override
	public boolean shouldRender(FiosBlockEntity be, net.minecraft.world.phys.Vec3 camera) {
		double limite = be.getBlockState().is(BlocosDaEnergia.PONTA_DA_TORRE) ? 256 : 128;
		return net.minecraft.world.phys.Vec3.atCenterOf(be.getBlockPos()).closerThan(camera, limite);
	}
}
