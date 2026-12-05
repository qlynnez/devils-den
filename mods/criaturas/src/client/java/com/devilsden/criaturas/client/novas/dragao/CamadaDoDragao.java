package com.devilsden.criaturas.client.novas.dragao;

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
 * A MALHA DO DRAGÃO DEFORMADO (a frente {@code novo-dragao}, 04/12/2026; a especificação 08, seção 6.1): nossa e do zero, 128 × 128
 * declarado (o PNG tem 256 × 256: 2 pixels por unidade, porque o dragão é desenhado 2 vezes maior). A cabeça fica no −z (a frente), o y cresce
 * para baixo (o 24 é o chão).
 * <ul>
 * <li>o {@code corpo} 8 × 6 × 14; o {@code pescoco_1..3} (4 × 4 × 5 cada, a mesma área da textura); a {@code cabeca} 6 × 5 × 8 com a
 * {@code mandibula} 5 × 2 × 7 e os {@code dentes_cima/baixo} (planos 5 × 2: escondidos na boca fechada, à mostra na aberta); os
 * {@code chifre_e/_d} com a {@code _ponta} curvada (a mesma área); a {@code cabeca2} (a 2ª cabeça meio fundida, filha do {@code pescoco_3}, com mandíbula e dentes próprios, a MESMA
 * área da textura da 1ª);</li>
 * <li>os 6 {@code espinho_0..5} (4 no dorso, 1 na cauda, 1 no pescoço; a mesma área); a {@code cauda_1..3} e a {@code ponta};</li>
 * <li>as asas: o braço 2 × 2 × 14 e o antebraço 2 × 2 × 12 de cada lado, e 3 painéis de membrana em 2 versões cada (a inteira {@code _i} e a
 * furada {@code _f}: 6 planos por asa, 3 visíveis), planos de 1 face (a de cima, {@code DOWN} no modelo) atrás do osso: o painel 1 (14 × 14)
 * no braço, o 2 (6 × 14) e o 3 (7 × 11, a ponta) no antebraço. Cada painel tem a área dele na textura (a borda de trás recortada pelo alfa
 * fica no alto da área: a primeira linha é o +z);</li>
 * <li>as pernas: a coxa e a canela (2 × 5 × 2) e as {@code garras} (plano 3 × 3); as {@code costelas_e/_d} (3 planos 3 × 5 cada, girados
 * para o lado).</li>
 * </ul>
 * ⚑ O formato das linhas {@code .texOffs(U, V).addBox(x, y, z, W, H, D} é lido pelo {@code lab/test_texturas_dragao.py}, que confere a UV
 * contra a tabela {@code UV} do {@code lab/texturas_nether/dragao.py}: mude os dois juntos. Nenhuma linha fica num laço (o teste conta as
 * linhas).
 */
public final class CamadaDoDragao {
	public static final ModelLayerLocation LOCAL = new ModelLayerLocation(new ResourceLocation(DevilsDenCriaturas.MOD_ID, "dragao_deformado"),
			"main");
	public static final int LARGURA = 128;
	public static final int ALTURA = 128;
	static final Set<Direction> NORTE = EnumSet.of(Direction.NORTH);
	/** A face de cima de um plano deitado (o {@code DOWN} do modelo, que tem o y para baixo). */
	static final Set<Direction> CIMA = EnumSet.of(Direction.DOWN);
	static final float RETO = 1.5707964F;

	private CamadaDoDragao() {
	}

	public static LayerDefinition criar() {
		MeshDefinition malha = new MeshDefinition();
		PartDefinition raiz = malha.getRoot();

		// ---- o corpo
		PartDefinition corpo = raiz.addOrReplaceChild("corpo",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.0F, -7.0F, 8.0F, 6.0F, 14.0F), PartPose.offset(0.0F, 18.0F, 0.0F));

		// ---- o pescoço (3 segmentos, a mesma área), a cabeça e a 2ª cabeça
		PartDefinition p1 = corpo.addOrReplaceChild("pescoco_1",
				CubeListBuilder.create().texOffs(44, 0).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -1.0F, -6.5F, -0.45F, 0.0F, 0.0F));
		PartDefinition p2 = p1.addOrReplaceChild("pescoco_2",
				CubeListBuilder.create().texOffs(44, 0).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -4.5F, 0.15F, 0.0F, 0.0F));
		PartDefinition p3 = p2.addOrReplaceChild("pescoco_3",
				CubeListBuilder.create().texOffs(44, 0).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -4.5F, 0.2F, 0.0F, 0.0F));
		PartDefinition cabeca = p3.addOrReplaceChild("cabeca",
				CubeListBuilder.create().texOffs(64, 0).addBox(-3.0F, -3.0F, -8.0F, 6.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 0.0F, -4.5F));
		PartDefinition mandibula = cabeca.addOrReplaceChild("mandibula",
				CubeListBuilder.create().texOffs(92, 0).addBox(-2.5F, 0.0F, -7.0F, 5.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 2.0F, -1.0F));
		mandibula.addOrReplaceChild("dentes_baixo",
				CubeListBuilder.create().texOffs(116, 2).addBox(-2.5F, -2.0F, -6.7F, 5.0F, 2.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca.addOrReplaceChild("dentes_cima",
				CubeListBuilder.create().texOffs(116, 0).addBox(-2.5F, 2.0F, -7.7F, 5.0F, 2.0F, 0.0F, NORTE), PartPose.ZERO);
		// os chifres curvos (a revisão de 04/12/2026, a crítica 4): a base sobe para trás e para fora; a ponta (filha, a mesma área) dobra
		// para baixo e mais para fora, o arco do chifre de bode; nada de antena reta
		PartDefinition chifreE = cabeca.addOrReplaceChild("chifre_e",
				CubeListBuilder.create().texOffs(0, 20).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(-2.0F, -3.0F, -2.0F, 0.75F, -0.55F, 0.25F));
		chifreE.addOrReplaceChild("chifre_e_ponta",
				CubeListBuilder.create().texOffs(0, 20).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 4.5F, -1.05F, -0.45F, 0.0F));
		PartDefinition chifreD = cabeca.addOrReplaceChild("chifre_d",
				CubeListBuilder.create().texOffs(0, 20).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(2.0F, -3.0F, -2.0F, 0.75F, 0.55F, -0.25F));
		chifreD.addOrReplaceChild("chifre_d_ponta",
				CubeListBuilder.create().texOffs(0, 20).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 4.5F, -1.05F, 0.45F, 0.0F));
		// a 2ª cabeça: o lado, o giro e a escala (0,7) vêm do desenho, pelo UUID
		PartDefinition cabeca2 = p3.addOrReplaceChild("cabeca2",
				CubeListBuilder.create().texOffs(64, 0).addBox(-3.0F, -3.0F, -8.0F, 6.0F, 5.0F, 8.0F),
				PartPose.offsetAndRotation(3.0F, 0.5F, -3.0F, 0.0F, 0.4363F, 0.0F));
		PartDefinition mandibula2 = cabeca2.addOrReplaceChild("mandibula2",
				CubeListBuilder.create().texOffs(92, 0).addBox(-2.5F, 0.0F, -7.0F, 5.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 2.0F, -1.0F));
		mandibula2.addOrReplaceChild("dentes_baixo2",
				CubeListBuilder.create().texOffs(116, 2).addBox(-2.5F, -2.0F, -6.7F, 5.0F, 2.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca2.addOrReplaceChild("dentes_cima2",
				CubeListBuilder.create().texOffs(116, 0).addBox(-2.5F, 2.0F, -7.7F, 5.0F, 2.0F, 0.0F, NORTE), PartPose.ZERO);

		// ---- os espinhos (4 no dorso, 1 na cauda, 1 no pescoço; a mesma área)
		corpo.addOrReplaceChild("espinho_0",
				CubeListBuilder.create().texOffs(12, 20).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -3.0F, -5.0F, 0.35F, 0.0F, 0.0F));
		corpo.addOrReplaceChild("espinho_1",
				CubeListBuilder.create().texOffs(12, 20).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -3.0F, -2.0F, 0.35F, 0.0F, 0.0F));
		corpo.addOrReplaceChild("espinho_2",
				CubeListBuilder.create().texOffs(12, 20).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -3.0F, 1.0F, 0.35F, 0.0F, 0.0F));
		corpo.addOrReplaceChild("espinho_3",
				CubeListBuilder.create().texOffs(12, 20).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -3.0F, 4.0F, 0.35F, 0.0F, 0.0F));
		p1.addOrReplaceChild("espinho_5",
				CubeListBuilder.create().texOffs(12, 20).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -2.0F, -2.5F, 0.35F, 0.0F, 0.0F));

		// ---- a cauda
		PartDefinition c1 = corpo.addOrReplaceChild("cauda_1",
				CubeListBuilder.create().texOffs(16, 20).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 7.0F),
				PartPose.offsetAndRotation(0.0F, -1.0F, 6.5F, -0.15F, 0.0F, 0.0F));
		c1.addOrReplaceChild("espinho_4",
				CubeListBuilder.create().texOffs(12, 20).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -2.0F, 3.5F, 0.35F, 0.0F, 0.0F));
		PartDefinition c2 = c1.addOrReplaceChild("cauda_2",
				CubeListBuilder.create().texOffs(38, 20).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 7.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 6.5F, 0.1F, 0.0F, 0.0F));
		PartDefinition c3 = c2.addOrReplaceChild("cauda_3",
				CubeListBuilder.create().texOffs(58, 20).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 6.5F));
		c3.addOrReplaceChild("ponta",
				CubeListBuilder.create().texOffs(76, 20).addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 6.5F));

		// ---- as asas: o braço, o antebraço e os painéis (a inteira _i e a furada _f)
		PartDefinition asaE = corpo.addOrReplaceChild("asa_e",
				CubeListBuilder.create().texOffs(0, 32).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F), PartPose.offset(-4.0F, -2.0F, -4.0F));
		PartDefinition anteE = asaE.addOrReplaceChild("antebraco_e",
				CubeListBuilder.create().texOffs(32, 32).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F), PartPose.offset(-14.0F, 0.0F, 0.0F));
		asaE.addOrReplaceChild("membrana_e_1_i",
				CubeListBuilder.create().texOffs(58, 40).addBox(-14.0F, 0.0F, 1.0F, 14.0F, 0.0F, 14.0F, CIMA), PartPose.ZERO);
		asaE.addOrReplaceChild("membrana_e_1_f",
				CubeListBuilder.create().texOffs(86, 40).addBox(-14.0F, 0.0F, 1.0F, 14.0F, 0.0F, 14.0F, CIMA), PartPose.ZERO);
		anteE.addOrReplaceChild("membrana_e_2_i",
				CubeListBuilder.create().texOffs(72, 40).addBox(-6.0F, 0.0F, 1.0F, 6.0F, 0.0F, 14.0F, CIMA), PartPose.ZERO);
		anteE.addOrReplaceChild("membrana_e_2_f",
				CubeListBuilder.create().texOffs(100, 40).addBox(-6.0F, 0.0F, 1.0F, 6.0F, 0.0F, 14.0F, CIMA), PartPose.ZERO);
		anteE.addOrReplaceChild("membrana_e_3_i",
				CubeListBuilder.create().texOffs(81, 40).addBox(-13.0F, 0.0F, 1.0F, 7.0F, 0.0F, 11.0F, CIMA), PartPose.ZERO);
		anteE.addOrReplaceChild("membrana_e_3_f",
				CubeListBuilder.create().texOffs(109, 40).addBox(-13.0F, 0.0F, 1.0F, 7.0F, 0.0F, 11.0F, CIMA), PartPose.ZERO);
		PartDefinition asaD = corpo.addOrReplaceChild("asa_d",
				CubeListBuilder.create().texOffs(0, 32).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F), PartPose.offset(4.0F, -2.0F, -4.0F));
		PartDefinition anteD = asaD.addOrReplaceChild("antebraco_d",
				CubeListBuilder.create().texOffs(32, 32).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F), PartPose.offset(14.0F, 0.0F, 0.0F));
		asaD.addOrReplaceChild("membrana_d_1_i",
				CubeListBuilder.create().texOffs(2, 40).addBox(0.0F, 0.0F, 1.0F, 14.0F, 0.0F, 14.0F, CIMA), PartPose.ZERO);
		asaD.addOrReplaceChild("membrana_d_1_f",
				CubeListBuilder.create().texOffs(30, 40).addBox(0.0F, 0.0F, 1.0F, 14.0F, 0.0F, 14.0F, CIMA), PartPose.ZERO);
		anteD.addOrReplaceChild("membrana_d_2_i",
				CubeListBuilder.create().texOffs(16, 40).addBox(0.0F, 0.0F, 1.0F, 6.0F, 0.0F, 14.0F, CIMA), PartPose.ZERO);
		anteD.addOrReplaceChild("membrana_d_2_f",
				CubeListBuilder.create().texOffs(44, 40).addBox(0.0F, 0.0F, 1.0F, 6.0F, 0.0F, 14.0F, CIMA), PartPose.ZERO);
		anteD.addOrReplaceChild("membrana_d_3_i",
				CubeListBuilder.create().texOffs(25, 40).addBox(6.0F, 0.0F, 1.0F, 7.0F, 0.0F, 11.0F, CIMA), PartPose.ZERO);
		anteD.addOrReplaceChild("membrana_d_3_f",
				CubeListBuilder.create().texOffs(53, 40).addBox(6.0F, 0.0F, 1.0F, 7.0F, 0.0F, 11.0F, CIMA), PartPose.ZERO);

		// ---- as pernas (a coxa, a canela e as garras; a mesma área dos 2 lados)
		PartDefinition coxaE = corpo.addOrReplaceChild("perna_e",
				CubeListBuilder.create().texOffs(60, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
				PartPose.offsetAndRotation(-2.5F, 2.5F, 4.0F, 0.9F, 0.0F, 0.0F));
		PartDefinition canelaE = coxaE.addOrReplaceChild("canela_e",
				CubeListBuilder.create().texOffs(68, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.5F, 0.0F, 0.0F));
		canelaE.addOrReplaceChild("garras_e",
				CubeListBuilder.create().texOffs(76, 32).addBox(-1.5F, 5.0F, -1.0F, 3.0F, 3.0F, 0.0F, NORTE), PartPose.ZERO);
		PartDefinition coxaD = corpo.addOrReplaceChild("perna_d",
				CubeListBuilder.create().texOffs(60, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
				PartPose.offsetAndRotation(2.5F, 2.5F, 4.0F, 0.9F, 0.0F, 0.0F));
		PartDefinition canelaD = coxaD.addOrReplaceChild("canela_d",
				CubeListBuilder.create().texOffs(68, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.5F, 0.0F, 0.0F));
		canelaD.addOrReplaceChild("garras_d",
				CubeListBuilder.create().texOffs(76, 32).addBox(-1.5F, 5.0F, -1.0F, 3.0F, 3.0F, 0.0F, NORTE), PartPose.ZERO);

		// ---- as costelas expostas (3 planos de cada lado, girados para fora; a mesma área)
		PartDefinition costE = corpo.addOrReplaceChild("costelas_e", CubeListBuilder.create(), PartPose.offset(-4.05F, 0.0F, 0.0F));
		costE.addOrReplaceChild("costela_e_1",
				CubeListBuilder.create().texOffs(80, 32).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, RETO, 0.0F));
		costE.addOrReplaceChild("costela_e_2",
				CubeListBuilder.create().texOffs(80, 32).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, RETO, 0.0F));
		costE.addOrReplaceChild("costela_e_3",
				CubeListBuilder.create().texOffs(80, 32).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, RETO, 0.0F));
		PartDefinition costD = corpo.addOrReplaceChild("costelas_d", CubeListBuilder.create(), PartPose.offset(4.05F, 0.0F, 0.0F));
		costD.addOrReplaceChild("costela_d_1",
				CubeListBuilder.create().texOffs(80, 32).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, -RETO, 0.0F));
		costD.addOrReplaceChild("costela_d_2",
				CubeListBuilder.create().texOffs(80, 32).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -RETO, 0.0F));
		costD.addOrReplaceChild("costela_d_3",
				CubeListBuilder.create().texOffs(80, 32).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 0.0F, NORTE),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, -RETO, 0.0F));
		return LayerDefinition.create(malha, LARGURA, ALTURA);
	}
}
