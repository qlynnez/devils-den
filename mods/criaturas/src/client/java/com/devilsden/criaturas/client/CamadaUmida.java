package com.devilsden.criaturas.client;

import com.devilsden.criaturas.corpo.Pele;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

/**
 * A CAMADA ÚMIDA, a 2ª passada da pele (a V1, pacote 2, 20/11/2026): a mesma árvore do quadro, com a textura úmida do indivíduo
 * ({@code umida_<n>.png}: os escorridos mais escuros que a base e o brilho na ponta deles, recortados) e a tinta dele um pouco mais fria
 * ({@code Pele.tintaUmida}). Só em quem tem a umidade do gene (~80%: a pele seca da crosta não tem) e só no nível de detalhe 0 (perto: o brilho é de um texel e de longe não se vê; a passada custa os vértices da
 * árvore inteira). O mesmo desenho do jogo para as camadas tingidas ({@code RenderLayer.renderColoredCutoutModel}: o
 * {@code entityCutoutNoCull} e o vermelho do golpe), sem passar pela tinta da 1ª passada.
 */
final class CamadaUmida extends RenderLayer<CriaturaDoVirus, ModeloDaCriatura> {
	CamadaUmida(RenderLayerParent<CriaturaDoVirus, ModeloDaCriatura> pai) {
		super(pai);
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int luz, CriaturaDoVirus criatura, float passo, float quantoPasso, float parcial,
			float idade, float cabecaYaw, float cabecaPitch) {
		ModeloDaCriatura modelo = this.getParentModel();
		Pele pele = modelo.pele();
		if (modelo.nivel() != 0 || !pele.temUmida() || criatura.isInvisible()) {
			return;
		}
		float[] t = pele.tintaUmida();
		VertexConsumer vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(DesenhistaDaCriatura.UMIDAS[pele.umida() - 1]));
		modelo.root().render(pose, vertices, luz, LivingEntityRenderer.getOverlayCoords(criatura, 0.0F), t[0], t[1], t[2], 1.0F);
	}
}
