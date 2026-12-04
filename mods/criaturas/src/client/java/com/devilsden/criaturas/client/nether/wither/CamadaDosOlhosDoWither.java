package com.devilsden.criaturas.client.nether.wither;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;

/**
 * OS OLHOS DE BRASA DO WITHER (a retexturização, 03/12/2026; a especificação 06, seções 2.4 e 4.4): no indivíduo sorteado (1 de cada 3, pelo
 * UUID), uma passada a mais que desenha SÓ o crânio e as filhas dele (a mandíbula e os 2 planos dos dentes: 56 vértices) com o
 * {@code RenderType.eyes} do {@code wither_olhos.png}: a luz cheia, somada, que brilha no escuro como os olhos da aranha e do enderman. O
 * PNG é transparente fora das órbitas e do fundo da boca (o preto não soma nada). A pose é a do quadro: o {@code setupAnim} e a mandíbula
 * já foram postos antes das camadas.
 */
public class CamadaDosOlhosDoWither extends RenderLayer<AbstractSkeleton, SkeletonModel<AbstractSkeleton>> {
	public static final ResourceLocation TEXTURA = new ResourceLocation(DevilsDenCriaturas.MOD_ID,
			"textures/entity/nether/wither/wither_olhos.png");
	private static final RenderType OLHOS = RenderType.eyes(TEXTURA);
	/** A luz cheia (a mesma do {@code EyesLayer} do jogo). */
	private static final int LUZ_CHEIA = 15728640;

	private final RenderizadorDoWither renderizador;

	public CamadaDosOlhosDoWither(RenderLayerParent<AbstractSkeleton, SkeletonModel<AbstractSkeleton>> pai, RenderizadorDoWither renderizador) {
		super(pai);
		this.renderizador = renderizador;
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int luz, AbstractSkeleton mob, float limbSwing, float limbSwingAmount,
			float partialTick, float idade, float yaw, float pitch) {
		if (mob.isInvisible() || !this.renderizador.temOlhos(mob)) {
			return;
		}
		VertexConsumer vc = buffers.getBuffer(OLHOS);
		this.getParentModel().head.render(pose, vc, LUZ_CHEIA, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
	}
}
