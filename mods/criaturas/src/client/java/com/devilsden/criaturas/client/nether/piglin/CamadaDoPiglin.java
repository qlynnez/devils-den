package com.devilsden.criaturas.client.nether.piglin;

import java.util.EnumSet;
import java.util.Set;

import com.devilsden.criaturas.DevilsDenCriaturas;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * A MALHA NOSSA DO PIGLIN (a retexturização, 03/12/2026; a especificação 06, seção 4.1): 128 × 64, a UV toda nossa. A malha nasce do zero com
 * os 14 nomes que o {@code PiglinModel} (e o {@code PlayerModel} e o {@code HumanoidModel} que ele herda) exige: {@code head} (com
 * {@code left_ear} e {@code right_ear}), {@code hat}, {@code body}, {@code jacket}, os braços, as mangas, as pernas, as calças, {@code ear} e
 * {@code cloak}. As caixas exigidas têm as dimensões e os pivôs do jogo (a armadura, o capacete e o item na mão caem no lugar); só o
 * {@code texOffs} é nosso. O {@code hat}, o {@code ear} e o {@code cloak} ficam vazios (nunca desenhados no mob). As presas do jogo saem:
 * as nossas ficam na mandíbula e mexem com ela. As partes novas ({@code dd_*}) são FILHAS das partes do jogo e acompanham o movimento delas.
 * <p>
 * ⚑ O formato das linhas {@code .texOffs(U, V).addBox(x, y, z, W, H, D} é lido pelo {@code lab/test_texturas_nether.py}, que confere a UV
 * contra a tabela {@code UV} do {@code lab/texturas_nether/piglin.py}: mude os dois juntos.
 */
public final class CamadaDoPiglin {
	public static final ModelLayerLocation LOCAL = new ModelLayerLocation(new ResourceLocation(DevilsDenCriaturas.MOD_ID, "nether_piglin"),
			"main");
	public static final int LARGURA = 128;
	public static final int ALTURA = 64;
	/** O plano de 1 face, virado para a frente (o −z do modelo). */
	static final Set<Direction> NORTE = EnumSet.of(Direction.NORTH);
	static final CubeDeformation FOLGA = new CubeDeformation(0.25F);

	private CamadaDoPiglin() {
	}

	public static LayerDefinition criar() {
		MeshDefinition malha = new MeshDefinition();
		PartDefinition raiz = malha.getRoot();

		// ---- a cabeça (a caixa do jogo, 10 × 8 × 8) e as filhas nossas
		PartDefinition cabeca = raiz.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -8.0F, -4.0F, 10.0F, 8.0F, 8.0F), PartPose.ZERO);
		cabeca.addOrReplaceChild("dd_focinho",
				CubeListBuilder.create().texOffs(36, 0).addBox(-2.0F, -4.0F, -5.0F, 4.0F, 3.0F, 1.0F), PartPose.ZERO);
		// a boca LARGA (o ajuste da crítica de arte, 03/12/2026): a goela escura no fundo (um plano, rente ao peito), a fileira de cima pendurada debaixo do
		// focinho e a de baixo na mandíbula, as duas de 8 texels com os dentes de 1 texel; a mandíbula fica 1,5 abaixo do focinho (a fresta
		// escura com os dentes cruzados aparece até no calmo) e desce além da linha da cabeça (a silhueta do queixo caído)
		cabeca.addOrReplaceChild("dd_goela",
				CubeListBuilder.create().texOffs(48, 9).addBox(-4.0F, -1.5F, -2.3F, 8.0F, 4.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca.addOrReplaceChild("dd_dentes_sup",
				CubeListBuilder.create().texOffs(60, 0).addBox(-4.0F, -1.5F, -5.1F, 8.0F, 3.0F, 0.0F, NORTE), PartPose.ZERO);
		// a mandíbula: a dobradiça atrás, na altura das pontas dos dentes de baixo (assim, ao abrir, a fileira de baixo desce e fica ATRÁS da
		// de cima, e a goela, no fundo, aparece entre as duas); o xRot + abre para baixo
		PartDefinition mandibula = cabeca.addOrReplaceChild("dd_mandibula",
				CubeListBuilder.create().texOffs(36, 4).addBox(-4.0F, 1.5F, -3.0F, 8.0F, 2.0F, 3.0F), PartPose.offset(0.0F, -1.0F, -2.0F));
		mandibula.addOrReplaceChild("dd_dentes_inf",
				CubeListBuilder.create().texOffs(60, 3).addBox(-4.0F, -0.5F, -3.05F, 8.0F, 3.0F, 0.0F, NORTE), PartPose.ZERO);
		mandibula.addOrReplaceChild("dd_presa_e",
				CubeListBuilder.create().texOffs(76, 0).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offset(3.5F, 1.5F, -2.7F));
		mandibula.addOrReplaceChild("dd_presa_d",
				CubeListBuilder.create().texOffs(80, 0).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offset(-3.5F, 1.5F, -2.7F));
		mandibula.addOrReplaceChild("dd_toco_e",
				CubeListBuilder.create().texOffs(84, 0).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offset(3.5F, 1.5F, -2.7F));
		mandibula.addOrReplaceChild("dd_toco_d",
				CubeListBuilder.create().texOffs(76, 4).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offset(-3.5F, 1.5F, -2.7F));
		// as sobrancelhas: o OSSO DA TESTA (o ajuste da crítica), metade enterrada na testa (sai 0,5); o pivô na ponta de dentro; o zRot
		// gira a ponta de fora (que nunca passa do contorno da cabeça: o ExpressaoDoPiglinTest mede)
		cabeca.addOrReplaceChild("dd_sobrancelha_e",
				CubeListBuilder.create().texOffs(88, 0).addBox(0.0F, -0.5F, -1.0F, 4.0F, 1.0F, 1.0F), PartPose.offset(1.0F, -6.0F, -3.5F));
		cabeca.addOrReplaceChild("dd_sobrancelha_d",
				CubeListBuilder.create().texOffs(98, 0).addBox(-4.0F, -0.5F, -1.0F, 4.0F, 1.0F, 1.0F), PartPose.offset(-1.0F, -6.0F, -3.5F));
		// o tumor (3 × 4 × 4, sai 2,5 do lado da cabeça), num lado (as duas partes dividem a mesma área da textura; só uma liga)
		cabeca.addOrReplaceChild("dd_tumor_e",
				CubeListBuilder.create().texOffs(108, 0).addBox(-0.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F), PartPose.offset(5.0F, -5.0F, 0.0F));
		cabeca.addOrReplaceChild("dd_tumor_d",
				CubeListBuilder.create().texOffs(108, 0).addBox(-2.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F), PartPose.offset(-5.0F, -5.0F, 0.0F));
		// as orelhas: os pivôs do jogo (vazios; o setupAnim mexe no zRot deles) e, debaixo, a inteira e a rasgada
		PartDefinition orelhaE = cabeca.addOrReplaceChild("left_ear", CubeListBuilder.create(),
				PartPose.offsetAndRotation(4.5F, -6.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
		orelhaE.addOrReplaceChild("dd_orelha_inteira_e",
				CubeListBuilder.create().texOffs(88, 16).addBox(0.0F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F), PartPose.ZERO);
		orelhaE.addOrReplaceChild("dd_orelha_rasgada_e",
				CubeListBuilder.create().texOffs(108, 16).addBox(0.0F, 0.0F, -2.0F, 1.0F, 3.0F, 4.0F), PartPose.ZERO);
		PartDefinition orelhaD = cabeca.addOrReplaceChild("right_ear", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-4.5F, -6.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
		orelhaD.addOrReplaceChild("dd_orelha_inteira_d",
				CubeListBuilder.create().texOffs(98, 16).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F), PartPose.ZERO);
		orelhaD.addOrReplaceChild("dd_orelha_rasgada_d",
				CubeListBuilder.create().texOffs(118, 16).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 3.0F, 4.0F), PartPose.ZERO);
		raiz.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

		// ---- o corpo e a jaqueta (a roupa de fora, com a folga de 0,25), a estaca (2 × 2 × 16: sai 6 de cada lado) e a tanga
		PartDefinition corpo = raiz.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F), PartPose.ZERO);
		corpo.addOrReplaceChild("dd_estaca",
				CubeListBuilder.create().texOffs(88, 32).addBox(-1.0F, -1.0F, -8.0F, 2.0F, 2.0F, 16.0F),
				PartPose.offsetAndRotation(2.5F, 1.5F, 0.0F, 0.35F, 0.3F, 0.0F));
		corpo.addOrReplaceChild("dd_tanga",
				CubeListBuilder.create().texOffs(36, 9).addBox(-3.0F, 10.0F, -2.45F, 6.0F, 6.0F, 0.0F, NORTE), PartPose.ZERO);
		raiz.addOrReplaceChild("jacket",
				CubeListBuilder.create().texOffs(0, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, FOLGA), PartPose.ZERO);

		// ---- os braços (os do jogo) com a ombreira, e as mangas
		PartDefinition bracoD = raiz.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(24, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-5.0F, 2.0F, 0.0F));
		bracoD.addOrReplaceChild("dd_ombreira_d",
				CubeListBuilder.create().texOffs(88, 25).addBox(-3.5F, -3.0F, -2.5F, 5.0F, 2.0F, 5.0F), PartPose.ZERO);
		PartDefinition bracoE = raiz.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(5.0F, 2.0F, 0.0F));
		bracoE.addOrReplaceChild("dd_ombreira_e",
				CubeListBuilder.create().texOffs(88, 25).addBox(-1.5F, -3.0F, -2.5F, 5.0F, 2.0F, 5.0F), PartPose.ZERO);
		raiz.addOrReplaceChild("right_sleeve",
				CubeListBuilder.create().texOffs(24, 32).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, FOLGA), PartPose.offset(-5.0F, 2.0F, 0.0F));
		raiz.addOrReplaceChild("left_sleeve",
				CubeListBuilder.create().texOffs(40, 32).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, FOLGA), PartPose.offset(5.0F, 2.0F, 0.0F));

		// ---- as pernas e as calças
		raiz.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(56, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-1.9F, 12.0F, 0.0F));
		raiz.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(72, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(1.9F, 12.0F, 0.0F));
		raiz.addOrReplaceChild("right_pants",
				CubeListBuilder.create().texOffs(56, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, FOLGA), PartPose.offset(-1.9F, 12.0F, 0.0F));
		raiz.addOrReplaceChild("left_pants",
				CubeListBuilder.create().texOffs(72, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, FOLGA), PartPose.offset(1.9F, 12.0F, 0.0F));

		// ---- as do PlayerModel que o mob nunca desenha: vazias
		raiz.addOrReplaceChild("ear", CubeListBuilder.create(), PartPose.ZERO);
		raiz.addOrReplaceChild("cloak", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(malha, LARGURA, ALTURA);
	}
}
