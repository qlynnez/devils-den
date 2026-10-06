package com.devilsden.carros.client;

import com.devilsden.carros.bloco.CarroBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Desenha o carro inteiro a partir do bloco do meio (M4a). Três passadas, com a mesma geometria:
 * 1. a PINTURA, tingida com a cor do carro (a textura é cinza; transparente onde não é pintura);
 * 2. os DETALHES do vidro do carro (inteiro, trincado ou sem): vidro, pneu, farol, grade, interior;
 * 3. a FERRUGEM (se tiver), por cima da pintura.
 * O carro gira para o rumo, inclina com a estrada, desce sem os pneus (fica nos aros) ou sem as rodas e
 * vira de rodas para cima se capotou; a porta aberta gira na dobradiça (o porta-malas, o quanto o tipo
 * pede: TipoDeCarro.abertura) e a que falta some. É desenhado mesmo fora da tela do
 * bloco do meio (o carro passa dos limites do chunk) e até 128 blocos.
 */
public class CarroRenderer implements BlockEntityRenderer<CarroBlockEntity> {
	public CarroRenderer(BlockEntityRendererProvider.Context contexto) {
	}

	@Override
	public void render(CarroBlockEntity be, float parcial, PoseStack pose, MultiBufferSource buffers, int luz, int overlay) {
		ModeloDoCarro m = ModelosDosCarros.de(be.tipo());
		if (m == null) {
			return;
		}
		pose.pushPose();
		pose.translate(be.dx(), be.dy(), be.dz());
		pose.mulPose(Axis.YP.rotationDegrees(180 - be.rumo()));
		pose.mulPose(Axis.XP.rotationDegrees(-be.inclinacao()));
		if (be.capotado()) {
			pose.translate(0, be.tipo().alturaMaxima() / 16.0F, 0);
			pose.mulPose(Axis.ZP.rotationDegrees(180));
		} else if (be.rodas() > 0) {
			// sem os pneus, o carro fica nos aros (1,5 pixel mais baixo); sem as rodas, na lataria (3)
			pose.translate(0, (be.rodas() == 1 ? -1.5F : -3F) / 16, 0);
		}
		pose.scale(-1, -1, 1);
		m.rodas.visible = be.rodas() == 0;
		m.aros.visible = be.rodas() == 1;
		m.portaEsquerda.visible = be.portaFaltando() != 0;
		m.portaDireita.visible = be.portaFaltando() != 1;
		// ⛑ 06/10/2026 — com os sinais trocados, as portas abriam para dentro da cabine e sumiam (rodada
		// m4a-carros): no modelo (X invertido), a da esquerda abre girando para +Y, a da direita para -Y
		m.portaEsquerda.yRot = be.portaAberta() == 0 ? 1.1F : 0;
		m.portaDireita.yRot = be.portaAberta() == 1 ? -1.1F : 0;
		m.portaMalas.xRot = be.portaAberta() == 2 ? be.tipo().abertura : 0;
		int cor = be.cor();
		float r = ((cor >> 16) & 255) / 255.0F;
		float g = ((cor >> 8) & 255) / 255.0F;
		float b = (cor & 255) / 255.0F;
		m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(m.pintura)), luz, overlay, r, g, b, 1);
		m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(m.detalhes[Math.max(0, Math.min(2, be.vidro()))])), luz, overlay, 1, 1,
				1, 1);
		if (be.ferrugem() > 0) {
			m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(m.ferrugem[Math.min(3, be.ferrugem()) - 1])), luz, overlay, 1, 1,
					1, 1);
		}
		pose.popPose();
	}

	@Override
	public boolean shouldRenderOffScreen(CarroBlockEntity be) {
		return true;
	}

	@Override
	public int getViewDistance() {
		return 128;
	}
}
