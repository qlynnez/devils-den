package com.devilsden.criaturas.client.novas.gargula;

import com.devilsden.criaturas.novas.gargula.Gargula;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * OS OLHOS QUE BRILHAM DA GÁRGULA ACORDADA (as criaturas novas, 04/12/2026; a especificação 08, seção 6.2): no indivíduo sorteado (1 de 3,
 * pelo UUID) e SÓ acordada (a textura acordada: nunca na pedra, porque é a entidade que brilha, não um bloco gerado aceso), uma passada a mais
 * que desenha só a cabeça e as filhas dela com o {@code RenderType.eyes} do {@code gargula_olhos.png}: a luz cheia, somada, como os olhos da
 * aranha e do wither. O PNG é transparente fora dos olhos (o da cabeça e o fundo das órbitas da face "olhos vazios"): o preto não soma nada.
 * A pose é a do quadro (o {@code setupAnim} já rodou). Com a profundidade, a face em plano tapa o olho de trás dela.
 */
public class CamadaDosOlhosDaGargula extends RenderLayer<Gargula, ModeloDaGargula> {
	private static final RenderType OLHOS = RenderType.eyes(RenderizadorDaGargula.OLHOS);
	/** A luz cheia (a mesma do {@code EyesLayer} do jogo). */
	private static final int LUZ_CHEIA = 15728640;

	private final RenderizadorDaGargula renderizador;

	public CamadaDosOlhosDaGargula(RenderizadorDaGargula renderizador) {
		super(renderizador);
		this.renderizador = renderizador;
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int luz, Gargula g, float passo, float amplitude, float partialTick,
			float idade, float giro, float inclinacao) {
		if (g.isInvisible() || !this.renderizador.olhosAcesos(g)) {
			return;
		}
		VertexConsumer vc = buffers.getBuffer(OLHOS);
		// a cabeça está dentro do corpo: o caminho inteiro (o corpo traduz e gira) sem desenhar o corpo
		ModeloDaGargula m = this.getParentModel();
		pose.pushPose();
		m.corpo.translateAndRotate(pose);
		m.cabeca.render(pose, vc, LUZ_CHEIA, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
		pose.popPose();
	}
}
