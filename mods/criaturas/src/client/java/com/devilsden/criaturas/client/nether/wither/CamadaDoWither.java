package com.devilsden.criaturas.client.nether.wither;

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
 * A MALHA NOSSA DO WITHER SKELETON (a retexturização, 03/12/2026; a especificação 06, seção 4.4): 64 × 64, a UV toda nossa. A malha nasce do
 * zero com os 7 nomes que o {@code SkeletonModel} (o {@code HumanoidModel}) exige: {@code head}, {@code hat}, {@code body}, os 2 braços e
 * as 2 pernas. A cabeça, o corpo e as pernas têm as caixas e os pivôs do jogo (a armadura, o que vai na cabeça e o item na mão caem no
 * lugar); só o {@code texOffs} é nosso. O {@code hat} é o capuz de trapos (+0,5, ligado em 35%). Os braços do jogo ficam VAZIOS (os pivôs:
 * o {@code setupAnim} e o {@code translateToHand} os usam) e, debaixo, o braço inteiro ou o partido no cotovelo (o antebraço pendurado e a
 * lasca de osso). As partes novas ({@code dd_*}) são FILHAS das partes do jogo e acompanham o movimento delas.
 * <p>
 * ⚑ O formato das linhas {@code .texOffs(U, V).addBox(x, y, z, W, H, D} é lido pelo {@code lab/test_texturas_wither.py}, que confere a UV
 * contra a tabela {@code UV} do {@code lab/texturas_nether/wither.py}: mude os dois juntos.
 */
public final class CamadaDoWither {
	public static final ModelLayerLocation LOCAL = new ModelLayerLocation(new ResourceLocation(DevilsDenCriaturas.MOD_ID, "nether_wither"),
			"main");
	public static final int LARGURA = 64;
	public static final int ALTURA = 64;
	/** O plano de 1 face, virado para a frente (o −z do modelo). */
	static final Set<Direction> NORTE = EnumSet.of(Direction.NORTH);
	static final CubeDeformation CAPUZ = new CubeDeformation(0.5F);

	private CamadaDoWither() {
	}

	public static LayerDefinition criar() {
		MeshDefinition malha = new MeshDefinition();
		PartDefinition raiz = malha.getRoot();

		// ---- o crânio (a caixa do jogo, 8 × 8 × 8), os dentes de cima e a mandíbula com os de baixo (a rodada do crítico de arte, 04/12/2026:
		// a boca de lado a lado, 8 de largura; os dentes de cima num plano 8 × 7 NA FRENTE da mandíbula, com as presas que passam do queixo;
		// a mandíbula 8 × 2 × 4 DEBAIXO do crânio, a dobradiça atrás, que abre 0,75 rad no ataque)
		PartDefinition cabeca = raiz.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
		cabeca.addOrReplaceChild("dd_dentes_sup",
				CubeListBuilder.create().texOffs(24, 40).addBox(-4.0F, -3.0F, -4.75F, 8.0F, 7.0F, 0.0F, NORTE), PartPose.ZERO);
		// a mandíbula: a dobradiça atrás, logo abaixo do crânio (0,1 de folga: a face de cima não briga com a de baixo do crânio); o xRot + abre
		PartDefinition mandibula = cabeca.addOrReplaceChild("dd_mandibula",
				CubeListBuilder.create().texOffs(0, 32).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 0.1F, -0.5F));
		mandibula.addOrReplaceChild("dd_dentes_inf",
				CubeListBuilder.create().texOffs(24, 47).addBox(-4.0F, -3.0F, -4.15F, 8.0F, 3.0F, 0.0F, NORTE), PartPose.ZERO);
		// o capuz de trapos (o chapéu do jogo, com a folga de 0,5) e a PONTA dele, para trás e para cima (some debaixo do capacete)
		PartDefinition capuz = raiz.addOrReplaceChild("hat",
				CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CAPUZ), PartPose.ZERO);
		capuz.addOrReplaceChild("dd_capuz_ponta",
				CubeListBuilder.create().texOffs(40, 40).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 5.0F),
				PartPose.offsetAndRotation(0.5F, -8.0F, 2.0F, 0.75F, 0.0F, 0.2F));

		// ---- o corpo (as costelas) e as 2 costelas quebradas para fora (o lugar de cada uma vem do UUID, no quadro)
		PartDefinition corpo = raiz.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F), PartPose.ZERO);
		corpo.addOrReplaceChild("dd_costela_quebrada_1",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F),
				PartPose.offsetAndRotation(2.0F, 3.5F, -1.2F, 0.25F, 0.35F, 0.0F));
		corpo.addOrReplaceChild("dd_costela_quebrada_2",
				CubeListBuilder.create().texOffs(40, 32).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F),
				PartPose.offsetAndRotation(-2.5F, 6.5F, -1.2F, -0.15F, -0.35F, 0.0F));

		// ---- os braços do jogo, VAZIOS (os pivôs), com o inteiro e o partido debaixo
		PartDefinition bracoD = raiz.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
		bracoD.addOrReplaceChild("dd_braco_inteiro_d",
				CubeListBuilder.create().texOffs(24, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.ZERO);
		partido(bracoD, "d");
		// os farrapos pendurados no ombro (o pano em volta do braço de cima: alarga os ombros e desfia embaixo)
		bracoD.addOrReplaceChild("dd_farrapo_d",
				CubeListBuilder.create().texOffs(0, 48).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 6.0F, 5.0F), PartPose.ZERO);
		PartDefinition bracoE = raiz.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
		bracoE.addOrReplaceChild("dd_braco_inteiro_e",
				CubeListBuilder.create().texOffs(32, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.ZERO);
		partido(bracoE, "e");
		bracoE.addOrReplaceChild("dd_farrapo_e",
				CubeListBuilder.create().texOffs(0, 48).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 6.0F, 5.0F), PartPose.ZERO);

		// ---- as pernas e a lasca do fêmur (a perna sorteada; as duas dividem a mesma área da textura)
		PartDefinition pernaD = raiz.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-2.0F, 12.0F, 0.0F));
		pernaD.addOrReplaceChild("dd_lasca_do_femur_d",
				CubeListBuilder.create().texOffs(48, 32).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(-1.1F, 4.5F, -0.4F, -0.2F, 0.0F, 0.55F));
		PartDefinition pernaE = raiz.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(48, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(2.0F, 12.0F, 0.0F));
		pernaE.addOrReplaceChild("dd_lasca_do_femur_e",
				CubeListBuilder.create().texOffs(48, 32).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(1.1F, 4.5F, -0.4F, -0.2F, 0.0F, -0.55F));
		return LayerDefinition.create(malha, LARGURA, ALTURA);
	}

	/** O braço partido no cotovelo: o de cima (do ombro ao cotovelo), o antebraço pendurado (o ângulo vem do UUID) e a lasca na quebra. */
	private static void partido(PartDefinition braco, String lado) {
		float fora = lado.equals("d") ? 1.0F : -1.0F;
		PartDefinition sup = braco.addOrReplaceChild("dd_braco_partido_sup_" + lado,
				CubeListBuilder.create().texOffs(0, 40).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.ZERO);
		sup.addOrReplaceChild("dd_braco_partido_inf_" + lado,
				CubeListBuilder.create().texOffs(8, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.7F, 0.0F, 0.3F * fora));
		sup.addOrReplaceChild("dd_lasca_" + lado,
				CubeListBuilder.create().texOffs(16, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
				PartPose.offsetAndRotation(0.4F * -fora, 3.6F, -0.5F, -0.35F, 0.0F, -0.25F * fora));
	}
}
