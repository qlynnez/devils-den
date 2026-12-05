package com.devilsden.criaturas.client.novas.gargula;

import java.util.EnumSet;
import java.util.Set;

import com.devilsden.criaturas.DevilsDenCriaturas;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * A MALHA DA GÁRGULA (as criaturas novas, 04/12/2026; a especificação 08, seção 6.2): nossa, do zero, 128 × 64 declarado (1 pixel por
 * unidade). De pé, os pés ficam no y 24 (o chão do bloco) e o quadril no y 13; a {@code PoseDaGargula} (a conta pura, do lado comum) tem os
 * mesmos pivôs e calcula quanto o quadril desce em cada pose para a sola encostar no chão.
 * <ul>
 * <li>a RAIZ tem o {@code corpo} (8 × 10 × 6) e as 2 coxas (3 × 5 × 4) com as canelas (3 × 6 × 3);</li>
 * <li>o corpo tem a {@code cabeca} (7 × 7 × 7), os 2 braços (3 × 7 × 3) com os antebraços (3 × 8 × 3) e as garras (planos 3 × 3), as 2
 * asas (o osso 9 × 2 × 1 com a membrana 9 × 10 em plano, e o osso da ponta 8 × 2 × 1 com a membrana 8 × 12) e a cauda (2 segmentos
 * 2 × 2 × 6);</li>
 * <li>a cabeça tem a {@code mandibula} (5 × 2 × 4, com a barba e a língua em plano), os 2 focinhos (o comprido 3 × 3 × 4 e o achatado
 * 4 × 2 × 2: um só ligado), as 3 faces em plano (a careta, a boca escancarada, os olhos vazios: uma só ligada, 0,1 na frente do rosto), os
 * chifres (3 segmentos por lado: 2 × 3 × 2, 2 × 3 × 2 e 1 × 3 × 1; o renderizador liga e entorta cada tipo) e as orelhas de morcego
 * (planos 3 × 4).</li>
 * </ul>
 * O lado direito ({@code _d}) é o espelho do esquerdo (o {@code mirror}: a mesma área da textura). Os planos têm só a face NORTE (o
 * {@code entityCutoutNoCull} desenha dos dois lados e recorta pelo alfa); desde a crítica de 04/12/2026, os que se veem por trás (as
 * membranas, as orelhas, a barba, a língua e as garras) ganham as {@link #costas}: a cópia virada, com a luz certa do lado de trás.
 * <p>
 * ⚑ O formato das linhas {@code .texOffs(U, V).addBox(x, y, z, W, H, D} é lido pelo {@code lab/test_texturas_gargula.py}, que confere a UV
 * contra a tabela {@code UV} do {@code lab/texturas_nether/gargula.py}: mude os dois juntos.
 */
public final class CamadaDaGargula {
	public static final ModelLayerLocation LOCAL = new ModelLayerLocation(new ResourceLocation(DevilsDenCriaturas.MOD_ID, "gargula"), "main");
	public static final int LARGURA = 128;
	public static final int ALTURA = 64;
	static final Set<Direction> NORTE = EnumSet.of(Direction.NORTH);

	private CamadaDaGargula() {
	}

	public static LayerDefinition criar() {
		MeshDefinition malha = new MeshDefinition();
		PartDefinition raiz = malha.getRoot();

		// ---- o corpo e a cabeça
		PartDefinition corpo = raiz.addOrReplaceChild("corpo",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -3.0F, 8.0F, 10.0F, 6.0F), PartPose.offset(0.0F, 13.0F, 0.0F));
		PartDefinition cabeca = corpo.addOrReplaceChild("cabeca",
				CubeListBuilder.create().texOffs(28, 0).addBox(-3.5F, -7.0F, -4.5F, 7.0F, 7.0F, 7.0F), PartPose.offset(0.0F, -10.0F, -1.0F));
		PartDefinition mandibula = cabeca.addOrReplaceChild("mandibula",
				CubeListBuilder.create().texOffs(56, 0).addBox(-2.5F, 0.0F, -4.0F, 5.0F, 2.0F, 4.0F), PartPose.offset(0.0F, -1.0F, -4.0F));
		costas(mandibula.addOrReplaceChild("barba",
				CubeListBuilder.create().texOffs(90, 16).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, NORTE), PartPose.offset(0.0F, 2.0F, -3.2F)), 90, 16, -1.5F, 0.0F, 3.0F, 4.0F, false);
		costas(mandibula.addOrReplaceChild("lingua",
				CubeListBuilder.create().texOffs(93, 16).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 5.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(0.0F, 0.3F, -3.6F, 0.25F, 0.0F, 0.0F)), 93, 16, -1.0F, 0.0F, 2.0F, 5.0F, false);
		cabeca.addOrReplaceChild("focinho_comprido",
				CubeListBuilder.create().texOffs(74, 0).addBox(-1.5F, -1.5F, -4.0F, 3.0F, 3.0F, 4.0F), PartPose.offset(0.0F, -2.5F, -4.5F));
		cabeca.addOrReplaceChild("focinho_achatado",
				CubeListBuilder.create().texOffs(88, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 2.0F, 2.0F), PartPose.offset(0.0F, -2.5F, -4.5F));
		// as 3 faces em plano, 0,1 na frente do rosto (não coplanar)
		cabeca.addOrReplaceChild("face_careta",
				CubeListBuilder.create().texOffs(95, 16).addBox(-3.5F, -7.0F, -4.6F, 7.0F, 7.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca.addOrReplaceChild("face_boca",
				CubeListBuilder.create().texOffs(102, 16).addBox(-3.5F, -7.0F, -4.6F, 7.0F, 7.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca.addOrReplaceChild("face_vazios",
				CubeListBuilder.create().texOffs(109, 16).addBox(-3.5F, -7.0F, -4.6F, 7.0F, 7.0F, 0.0F, NORTE), PartPose.ZERO);
		// os chifres: 3 segmentos por lado, cada um filho do anterior
		PartDefinition chifreE1 = cabeca.addOrReplaceChild("chifre_e_1",
				CubeListBuilder.create().texOffs(100, 0).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(2.5F, -7.0F, -1.5F));
		PartDefinition chifreE2 = chifreE1.addOrReplaceChild("chifre_e_2",
				CubeListBuilder.create().texOffs(108, 0).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, -3.0F, 0.0F));
		chifreE2.addOrReplaceChild("chifre_e_3",
				CubeListBuilder.create().texOffs(116, 0).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offset(0.0F, -3.0F, 0.0F));
		PartDefinition chifreD1 = cabeca.addOrReplaceChild("chifre_d_1",
				CubeListBuilder.create().mirror().texOffs(100, 0).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(-2.5F, -7.0F, -1.5F));
		PartDefinition chifreD2 = chifreD1.addOrReplaceChild("chifre_d_2",
				CubeListBuilder.create().mirror().texOffs(108, 0).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, -3.0F, 0.0F));
		chifreD2.addOrReplaceChild("chifre_d_3",
				CubeListBuilder.create().mirror().texOffs(116, 0).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offset(0.0F, -3.0F, 0.0F));
		// as orelhas de morcego (planos para fora, um pouco para trás)
		costas(cabeca.addOrReplaceChild("orelha_e",
				CubeListBuilder.create().texOffs(87, 16).addBox(0.0F, -2.0F, 0.0F, 3.0F, 4.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(3.5F, -5.5F, -1.5F, 0.0F, -0.55F, -0.35F)), 87, 16, 0.0F, -2.0F, 3.0F, 4.0F, false);
		costas(cabeca.addOrReplaceChild("orelha_d",
				CubeListBuilder.create().mirror().texOffs(87, 16).addBox(-3.0F, -2.0F, 0.0F, 3.0F, 4.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(-3.5F, -5.5F, -1.5F, 0.0F, 0.55F, 0.35F)), 87, 16, -3.0F, -2.0F, 3.0F, 4.0F, true);

		// ---- os braços (o braço, o antebraço e as garras em plano)
		PartDefinition bracoE = corpo.addOrReplaceChild("braco_e",
				CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offset(5.0F, -9.0F, 0.0F));
		PartDefinition antebracoE = bracoE.addOrReplaceChild("antebraco_e",
				CubeListBuilder.create().texOffs(12, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offset(0.5F, 6.0F, 0.0F));
		costas(antebracoE.addOrReplaceChild("garra_e",
				CubeListBuilder.create().texOffs(120, 0).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 3.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(0.0F, 8.0F, -1.2F, -0.35F, 0.0F, 0.0F)), 120, 0, -1.5F, 0.0F, 3.0F, 3.0F, false);
		PartDefinition bracoD = corpo.addOrReplaceChild("braco_d",
				CubeListBuilder.create().mirror().texOffs(0, 16).addBox(-2.0F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offset(-5.0F, -9.0F, 0.0F));
		PartDefinition antebracoD = bracoD.addOrReplaceChild("antebraco_d",
				CubeListBuilder.create().mirror().texOffs(12, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offset(-0.5F, 6.0F, 0.0F));
		costas(antebracoD.addOrReplaceChild("garra_d",
				CubeListBuilder.create().mirror().texOffs(120, 0).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 3.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(0.0F, 8.0F, -1.2F, -0.35F, 0.0F, 0.0F)), 120, 0, -1.5F, 0.0F, 3.0F, 3.0F, true);

		// ---- as pernas (filhas da raiz: o quadril desce com a pose)
		PartDefinition coxaE = raiz.addOrReplaceChild("coxa_e",
				CubeListBuilder.create().texOffs(24, 16).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F), PartPose.offset(2.0F, 13.0F, 0.0F));
		coxaE.addOrReplaceChild("canela_e",
				CubeListBuilder.create().texOffs(38, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 5.0F, 0.0F));
		PartDefinition coxaD = raiz.addOrReplaceChild("coxa_d",
				CubeListBuilder.create().mirror().texOffs(24, 16).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F), PartPose.offset(-2.0F, 13.0F, 0.0F));
		coxaD.addOrReplaceChild("canela_d",
				CubeListBuilder.create().mirror().texOffs(38, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 5.0F, 0.0F));

		// ---- as asas (nas costas, no alto): o osso e a membrana pendurada nele, o osso da ponta e a membrana dele
		PartDefinition asaE = corpo.addOrReplaceChild("asa_e",
				CubeListBuilder.create().texOffs(50, 16).addBox(0.0F, -1.0F, -0.5F, 9.0F, 2.0F, 1.0F), PartPose.offset(2.0F, -8.0F, 3.0F));
		costas(asaE.addOrReplaceChild("membrana_e_1",
				CubeListBuilder.create().texOffs(70, 16).addBox(0.0F, 0.0F, 0.0F, 9.0F, 10.0F, 0.0F, NORTE), PartPose.offset(0.0F, 0.5F, 0.0F)), 70, 16, 0.0F, 0.0F, 9.0F, 10.0F, false);
		PartDefinition asaE2 = asaE.addOrReplaceChild("asa_e_2",
				CubeListBuilder.create().texOffs(50, 19).addBox(0.0F, -1.0F, -0.5F, 8.0F, 2.0F, 1.0F), PartPose.offset(9.0F, 0.0F, 0.0F));
		costas(asaE2.addOrReplaceChild("membrana_e_2",
				CubeListBuilder.create().texOffs(79, 16).addBox(0.0F, 0.0F, 0.0F, 8.0F, 12.0F, 0.0F, NORTE), PartPose.offset(0.0F, 0.5F, 0.0F)), 79, 16, 0.0F, 0.0F, 8.0F, 12.0F, false);
		PartDefinition asaD = corpo.addOrReplaceChild("asa_d",
				CubeListBuilder.create().mirror().texOffs(50, 16).addBox(-9.0F, -1.0F, -0.5F, 9.0F, 2.0F, 1.0F), PartPose.offset(-2.0F, -8.0F, 3.0F));
		costas(asaD.addOrReplaceChild("membrana_d_1",
				CubeListBuilder.create().mirror().texOffs(70, 16).addBox(-9.0F, 0.0F, 0.0F, 9.0F, 10.0F, 0.0F, NORTE), PartPose.offset(0.0F, 0.5F, 0.0F)), 70, 16, -9.0F, 0.0F, 9.0F, 10.0F, true);
		PartDefinition asaD2 = asaD.addOrReplaceChild("asa_d_2",
				CubeListBuilder.create().mirror().texOffs(50, 19).addBox(-8.0F, -1.0F, -0.5F, 8.0F, 2.0F, 1.0F), PartPose.offset(-9.0F, 0.0F, 0.0F));
		costas(asaD2.addOrReplaceChild("membrana_d_2",
				CubeListBuilder.create().mirror().texOffs(79, 16).addBox(-8.0F, 0.0F, 0.0F, 8.0F, 12.0F, 0.0F, NORTE), PartPose.offset(0.0F, 0.5F, 0.0F)), 79, 16, -8.0F, 0.0F, 8.0F, 12.0F, true);

		// ---- a cauda (2 segmentos, para trás)
		PartDefinition cauda1 = corpo.addOrReplaceChild("cauda_1",
				CubeListBuilder.create().texOffs(0, 28).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F), PartPose.offset(0.0F, -0.5F, 3.0F));
		cauda1.addOrReplaceChild("cauda_2",
				CubeListBuilder.create().texOffs(16, 28).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 6.0F));
		return LayerDefinition.create(malha, LARGURA, ALTURA);
	}

	/** A distância da face de trás à da frente (em unidades do modelo: 0,1 = 0,006 bloco): sem ela, as duas faces brigam pela profundidade. */
	static final float FOLGA_DAS_COSTAS = 0.1F;

	/**
	 * AS COSTAS DE UM PLANO (a correção 3 da crítica, 04/12/2026): o plano de uma face só (a {@code NORTE}) é desenhado dos dois lados pelo
	 * {@code entityCutoutNoCull}, mas a luz do lado de trás usa a normal da frente: visto por trás, ou inclinado, o tom caía para ~0,4 e as
	 * membranas das asas saíam quase pretas nas pedras claras. A cópia é a mesma área da textura, espelhada ({@code mirror} trocado) e girada
	 * meia volta no Y, a {@link #FOLGA_DAS_COSTAS} atrás: o recorte pelo alfa coincide pixel a pixel e cada lado tem a normal dele. É filha
	 * do plano: o liga e desliga das variações e os giros valem para as duas.
	 */
	private static PartDefinition costas(PartDefinition plano, int u, int v, float x, float y, float w, float h, boolean espelho) {
		CubeListBuilder c = CubeListBuilder.create();
		if (!espelho) {
			c = c.mirror();
		}
		plano.addOrReplaceChild("costas", c.texOffs(u, v).addBox(-x - w, y, 0.0F, w, h, 0.0F, NORTE),
				PartPose.offsetAndRotation(0.0F, 0.0F, FOLGA_DAS_COSTAS, 0.0F, (float) Math.PI, 0.0F));
		return plano;
	}
}
