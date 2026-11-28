package com.devilsden.criaturas.client;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.corpo.Montagem;
import com.devilsden.criaturas.corpo.Pele;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.genoma.Genoma;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * O DESENHISTA da criatura (a V1, pacote 2, 20/11/2026; a família V-c): o {@link ModeloDaCriatura} (a árvore do indivíduo) com:
 * <ul>
 * <li><b>a escala</b> do pixel do jogador (0,9375: o corpo do trailer foi feito nele) × o tamanho do genoma, no gancho {@code scale} do
 * {@code LivingEntityRenderer} (entre o {@code scale(-1, -1, 1)} e o translate de 1,501: os pés no chão em qualquer escala);</li>
 * <li><b>a pele</b> ({@code corpo.Pele}): a 1ª passada é a textura de base do indivíduo (cinza) × a tinta dele, quase preta; a 2ª (a
 * {@link CamadaUmida}, os escorridos e o brilho) só no nível de detalhe 0. Nunca 3 passadas, nunca uma textura por indivíduo;</li>
 * <li><b>o nível de detalhe</b> pela distância da câmera ÷ o tamanho do genoma ({@code Montagem.nivel}, com a histerese): os dedos e os
 * caroços pequenos somem além de 14 blocos; além de 32, só a silhueta;</li>
 * <li><b>a sombra</b> do chão pequena (0,45 × o tamanho): o corpo rastejando passa da caixa, e a sombra do jogo é um borrão redondo.</li>
 * </ul>
 * A DISTÂNCIA do desenho e a caixa de recorte NÃO são daqui: a criatura mesma diz até onde se desenha (96 blocos fixos,
 * {@code CriaturaDoVirus.shouldRenderAtSqrDistance}) e a caixa de recorte ({@code getBoundingBoxForCulling}, inflada pelo alcance do genoma).
 * O tempo de cada desenho vai ao {@link MedidorDoDesenho} (desligado fora da medida).
 */
public class DesenhistaDaCriatura extends MobRenderer<CriaturaDoVirus, ModeloDaCriatura> {
	/** O pixel do jogador: o corpo do trailer foi feito nele (o {@code "escala_do_desenho"} do {@code .bbmodel}). */
	public static final float ESCALA = 0.9375F;
	/** O raio da sombra do chão, × o tamanho do genoma. */
	public static final float SOMBRA = 0.45F;
	/** As texturas de base e as camadas úmidas ({@code lab/gera_pele_criatura.py}). */
	static final ResourceLocation[] BASES = new ResourceLocation[Pele.BASES];
	static final ResourceLocation[] UMIDAS = new ResourceLocation[Pele.UMIDAS];

	static {
		for (int k = 0; k < Pele.BASES; k++) {
			BASES[k] = DevilsDenCriaturas.id("textures/entity/criatura/pele_" + (k + 1) + ".png");
		}
		for (int k = 0; k < Pele.UMIDAS; k++) {
			UMIDAS[k] = DevilsDenCriaturas.id("textures/entity/criatura/umida_" + (k + 1) + ".png");
		}
	}

	public DesenhistaDaCriatura(EntityRendererProvider.Context contexto) {
		super(contexto, new ModeloDaCriatura(), SOMBRA);
		this.addLayer(new CamadaUmida(this));
		// a J3: a pele emissiva na cena do susto (só ela se acende, também com o shader)
		this.addLayer(new CamadaDoSusto(this));
	}

	/** A base da pele do quadro (o modelo a pegou da árvore no {@code setupAnim}, que o jogo chama antes de pedir a textura). */
	@Override
	public ResourceLocation getTextureLocation(CriaturaDoVirus criatura) {
		return BASES[Math.max(1, Math.min(Pele.BASES, this.model.pele().base())) - 1];
	}

	@Override
	public void render(CriaturaDoVirus criatura, float rumo, float parcial, PoseStack pose, MultiBufferSource buffers, int luz) {
		long t0 = MedidorDoDesenho.ligado() ? System.nanoTime() : 0L;
		Genoma genoma = criatura.genoma();
		ArvoreDaCriatura arvore = CacheDeArvores.de(criatura);
		double distancia = Math.sqrt(this.entityRenderDispatcher.distanceToSqr(criatura)) / Math.max(0.1F, genoma.escala());
		arvore.nivel = Montagem.nivel(arvore.nivel, distancia);
		this.model.nivel(arvore.nivel);
		this.shadowRadius = SOMBRA * genoma.escala();
		super.render(criatura, rumo, parcial, pose, buffers, luz);
		if (t0 != 0L) {
			MedidorDoDesenho.contar(arvore, System.nanoTime() - t0);
		}
	}

	@Override
	protected void scale(CriaturaDoVirus criatura, PoseStack pose, float parcial) {
		float e = ESCALA * criatura.genoma().escala();
		pose.scale(e, e, e);
	}

	/**
	 * A luz de bloco do desenho (o {@code EntityRenderer.getBlockLightLevel}, :42 do 1.20.1: o fogo nela dá 15, senão a do mundo). Na cena do
	 * susto (a J3, 26/11/2026; a D5 (a)), só ela se acende na tela da vítima: a luz do desenho sobe até a da cena ({@link SustoNaTela}); nada se
	 * acende no mundo, e os outros jogadores a veem como sempre.
	 */
	@Override
	protected int getBlockLightLevel(CriaturaDoVirus criatura, BlockPos pos) {
		int doJogo = super.getBlockLightLevel(criatura, pos);
		int daCena = SustoNaTela.luzNoDesenho(criatura);
		return Math.max(doJogo, daCena);
	}
}
