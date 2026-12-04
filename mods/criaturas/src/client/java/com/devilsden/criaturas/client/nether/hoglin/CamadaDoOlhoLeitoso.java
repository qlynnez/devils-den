package com.devilsden.criaturas.client.nether.hoglin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.HoglinModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.monster.hoglin.Hoglin;

/**
 * O OLHO LEITOSO QUE BRILHA NO ESCURO (PROPOSTA ao dono, a correção 9 do crítico de arte, 04/12/2026): à noite, o hoglin de pelagem escura
 * sumia inteiro e só as feridas apareciam. Os 2 planos {@code dd_olho_brilho_e/_d} da {@link CamadaDoHoglin} (sobre os olhos) se desenham
 * aqui no tipo dos olhos que brilham ({@code RenderType.eyes}, o da aranha: a luz cheia, somado ao que está atrás) com a MESMA textura da
 * variante: só a textura com o olho leitoso tem a área deles pintada, do lado dele, num Branco-osso apagado; nas outras a área é
 * transparente (preta), e a soma não muda nada. O filhote não brilha (a cabeça dele tem outra escala).
 * <p>
 * Custa os 8 vértices dos 2 planos, numa passada a mais por hoglin. Para desligar a proposta: {@link #LIGADO} = false.
 */
final class CamadaDoOlhoLeitoso extends RenderLayer<Hoglin, HoglinModel<Hoglin>> {
	/** PROPOSTA: o dono decide se o olho leitoso brilha. */
	static final boolean LIGADO = true;
	/** A luz cheia (a do céu e a do bloco no máximo). */
	private static final int LUZ_CHEIA = 15728640;

	private final ModelPart cabeca;
	private final ModelPart olhoE;
	private final ModelPart olhoD;

	CamadaDoOlhoLeitoso(RenderLayerParent<Hoglin, HoglinModel<Hoglin>> pai, ModelPart cabeca, ModelPart olhoE, ModelPart olhoD) {
		super(pai);
		this.cabeca = cabeca;
		this.olhoE = olhoE;
		this.olhoD = olhoD;
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int luz, Hoglin mob, float passo, float passada, float parcial, float idade,
			float yawCabeca, float pitchCabeca) {
		if (!LIGADO || mob.isBaby() || mob.isInvisible()) {
			return;
		}
		VertexConsumer vc = buffers.getBuffer(RenderType.eyes(this.getTextureLocation(mob)));
		pose.pushPose();
		this.cabeca.translateAndRotate(pose);
		this.olhoE.visible = true;
		this.olhoD.visible = true;
		this.olhoE.render(pose, vc, LUZ_CHEIA, OverlayTexture.NO_OVERLAY);
		this.olhoD.render(pose, vc, LUZ_CHEIA, OverlayTexture.NO_OVERLAY);
		this.olhoE.visible = false;
		this.olhoD.visible = false;
		pose.popPose();
	}
}
