package com.devilsden.criaturas.client;

import com.devilsden.criaturas.corpo.Pele;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.noite.ParametrosDoSusto;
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
 * indivíduo × o {@code ParametrosDoSusto.EMISSIVO}; com o shader, a compensação medida), subindo com a cena ({@link SustoNaTela#fracaoNoDesenho}). A forma se lê no escuro e a pele fica escura: a
 * criatura preta da lore, não clara. As rodadas j3-susto: a luz de bloco do desenho não acende com o shader (a 1ª e a 2ª: uma silhueta
 * preta no Baixo e no Ultra); o emissivo cinza neutro a 0,32 (a 3ª) a deixava cinza médio no Mínimo e marrom avermelhado no Ultra (a
 * ressalva do integrador, 28/11/2026). Nada se acende no mundo; os outros jogadores a veem como sempre.
 */
final class CamadaDoSusto extends RenderLayer<CriaturaDoVirus, ModeloDaCriatura> {
	private static boolean irisProcurado;
	private static Object irisApi;
	private static java.lang.reflect.Method irisEmUso;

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
		ModeloDaCriatura modelo = this.getParentModel();
		Pele p = modelo.pele();
		// a cor da pele × o emissivo × a fração da cena; com o shader, a compensação medida (a conta pura no ParametrosDoSusto)
		float[] cor = ParametrosDoSusto.corDoEmissivo(p.r(), p.g(), p.b(), f, comShader());
		VertexConsumer vertices = buffers.getBuffer(RenderType.eyes(this.getTextureLocation(criatura)));
		modelo.root().render(pose, vertices, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, cor[0], cor[1], cor[2], 1.0F);
	}

	/**
	 * Um pacote de shader do Iris está em uso agora? Pela API pública do Iris ({@code net.irisshaders.iris.api.v0.IrisApi}), por reflexão: o mod
	 * das criaturas não depende do Iris (sem ele, ou sem a API, falso).
	 */
	static boolean comShader() {
		if (!irisProcurado) {
			irisProcurado = true;
			try {
				Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
				irisApi = api.getMethod("getInstance").invoke(null);
				irisEmUso = api.getMethod("isShaderPackInUse");
			} catch (Throwable t) {
				irisApi = null;
			}
		}
		if (irisApi == null || irisEmUso == null) {
			return false;
		}
		try {
			return Boolean.TRUE.equals(irisEmUso.invoke(irisApi));
		} catch (Throwable t) {
			return false;
		}
	}
}
