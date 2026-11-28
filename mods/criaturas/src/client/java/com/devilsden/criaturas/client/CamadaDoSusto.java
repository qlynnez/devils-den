package com.devilsden.criaturas.client;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * SÓ ELA SE ACENDE, também com o shader (a J3, 26/11/2026; a D5 (a)): na cena do susto, a pele dela de novo por cima, EMISSIVA (o
 * {@code RenderType.eyes}: somada, na luz cheia, fora da luz do mundo), na cor da base cinza × um tom frio, subindo com a cena
 * ({@link SustoNaTela#fracaoNoDesenho}). A luz de bloco do desenho ({@code DesenhistaDaCriatura.getBlockLightLevel}) acende só sem o shader: na
 * 1ª rodada j3-susto (27/11/2026), nos degraus Baixo e Ultra (o Iris e o Devils Den Shaders), ela ficava uma silhueta preta no rosto dele; o
 * emissivo o Iris desenha como emissivo. Nada se acende no mundo; os outros jogadores a veem como sempre.
 */
final class CamadaDoSusto extends RenderLayer<CriaturaDoVirus, ModeloDaCriatura> {
	/** A força do emissivo no auge da cena (0 a 1, × a base cinza). PROPOSTA: o dono ajusta pelo que vir. */
	static final float BRILHO = 0.32F;
	/** O tom frio: o azul um pouco acima (a luz que não é de tocha). */
	static final float AZUL = 1.12F;

	CamadaDoSusto(RenderLayerParent<CriaturaDoVirus, ModeloDaCriatura> pai) {
		super(pai);
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int luz, CriaturaDoVirus criatura, float passo, float quantoPasso, float parcial,
			float idade, float cabecaYaw, float cabecaPitch) {
		float f = SustoNaTela.fracaoNoDesenho(criatura);
		if (f <= 0.0F || criatura.isInvisible()) {
			return;
		}
		float k = BRILHO * f;
		VertexConsumer vertices = buffers.getBuffer(RenderType.eyes(this.getTextureLocation(criatura)));
		this.getParentModel().root().render(pose, vertices, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, k, k, Math.min(1.0F, k * AZUL), 1.0F);
	}
}
