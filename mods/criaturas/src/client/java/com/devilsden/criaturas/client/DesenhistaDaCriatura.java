package com.devilsden.criaturas.client;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * O DESENHISTA PROVISÓRIO da criatura (a V0, 20/11/2026; a família V-c): o {@link ModeloDaCriatura} na escala do pixel do jogador (0,9375,
 * a do corpo do trailer) × a escala do genoma, com a pele provisória quase preta. A V1 (o pacote 2) o troca: a árvore por indivíduo, a pele
 * de 4 a 8 texturas, o nível de detalhe.
 * <p>
 * A distância do desenho NÃO é daqui: a criatura mesma diz até onde se desenha (96 blocos fixos, {@code CriaturaDoVirus
 * .shouldRenderAtSqrDistance}) e a caixa de recorte ({@code getBoundingBoxForCulling}).
 */
public class DesenhistaDaCriatura extends MobRenderer<CriaturaDoVirus, ModeloDaCriatura> {
	/** O pixel do jogador: o corpo do trailer foi feito nele (o {@code "escala_do_desenho"} do {@code .bbmodel}). */
	public static final float ESCALA = 0.9375F;
	static final ResourceLocation PELE = DevilsDenCriaturas.id("textures/entity/criatura/pele_provisoria.png");

	public DesenhistaDaCriatura(EntityRendererProvider.Context contexto) {
		super(contexto, new ModeloDaCriatura(contexto.bakeLayer(ModeloDaCriatura.CAMADA)), 0.7F);
	}

	@Override
	public ResourceLocation getTextureLocation(CriaturaDoVirus criatura) {
		return PELE;
	}

	@Override
	protected void scale(CriaturaDoVirus criatura, PoseStack pose, float parcial) {
		float e = ESCALA * criatura.genoma().escala();
		pose.scale(e, e, e);
	}
}
