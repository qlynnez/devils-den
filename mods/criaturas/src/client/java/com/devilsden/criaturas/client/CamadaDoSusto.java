package com.devilsden.criaturas.client;

import com.devilsden.criaturas.corpo.Pele;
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
 * SÓ ELA SE ACENDE, a mesma nos 3 degraus (a J3, 26/11/2026; a D5 (a)): na cena do susto, a pele dela de novo por cima, EMISSIVA (o
 * {@code RenderType.eyes}: somada, na luz cheia, fora da luz do mundo), NA COR DA PRÓPRIA PELE (a base cinza × a tinta quase preta do
 * indivíduo × {@link #BRILHO}), subindo com a cena ({@link SustoNaTela#fracaoNoDesenho}). A forma se lê no escuro e a pele fica escura: a
 * criatura preta da lore, não clara. As rodadas j3-susto: a luz de bloco do desenho não acende com o shader (a 1ª e a 2ª: uma silhueta
 * preta no Baixo e no Ultra); o emissivo cinza neutro a 0,32 (a 3ª) a deixava cinza médio no Mínimo e marrom avermelhado no Ultra (a
 * ressalva do integrador, 28/11/2026). Nada se acende no mundo; os outros jogadores a veem como sempre.
 */
final class CamadaDoSusto extends RenderLayer<CriaturaDoVirus, ModeloDaCriatura> {
	/** O emissivo no auge da cena, em vezes a cor da pele dela (1: a pele como na luz cheia, o sRGB de 18 a 39). PROPOSTA. */
	static final float BRILHO = 1.5F;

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
		ModeloDaCriatura modelo = this.getParentModel();
		Pele p = modelo.pele();
		VertexConsumer vertices = buffers.getBuffer(RenderType.eyes(this.getTextureLocation(criatura)));
		modelo.root().render(pose, vertices, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, Math.min(1.0F, p.r() * k),
				Math.min(1.0F, p.g() * k), Math.min(1.0F, p.b() * k), 1.0F);
	}
}
