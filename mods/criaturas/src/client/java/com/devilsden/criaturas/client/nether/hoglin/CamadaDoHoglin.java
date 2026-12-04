package com.devilsden.criaturas.client.nether.hoglin;

import java.util.EnumSet;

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
 * A MALHA NOSSA DO HOGLIN (a retexturização, 03/12/2026; a especificação 06, seção 4.3; refeita pelas correções do crítico de arte em
 * 04/12/2026): 128 × 128, a UV toda nossa. A malha nasce do zero com os nomes que o {@code HoglinModel} do jogo exige ({@code body} com
 * {@code mane}; {@code head} com {@code right_ear} e {@code left_ear}; as 4 pernas), nas dimensões e nos pivôs do jogo: a cabeça baixa
 * (0,87 rad), o golpe que a levanta e o balanço das orelhas e das pernas continuam os do jogo. Os chifres do jogo saíram: os nossos são
 * curvos, em 3 segmentos.
 * <p>
 * As partes novas ({@code dd_*}) são FILHAS das do jogo (o {@code HoglinModel} só desenha o {@code headParts} e o {@code bodyParts}): os
 * chifres em segmentos; os dentes de cima com volume (a fileira da frente, por fora da boca, e os 2 planos dos lados); a mandíbula com
 * volume, debaixo da cabeça (o pivô no fundo da boca; o {@code xRot} + abre), com os dentes de baixo (2 planos de 1 face) e o par de presas
 * de baixo; o tumor na testa; os 2 planos do olho que brilha (só a {@link CamadaDoOlhoLeitoso} os desenha); as costelas expostas nos
 * flancos e os espinhos de osso no lombo (filhos do corpo).
 * <p>
 * ⚑ O formato das linhas {@code .texOffs(U, V).addBox(x, y, z, W, H, D} é lido pelo {@code lab/test_texturas_hoglin.py}, que confere a UV
 * contra a tabela {@code UV} do {@code lab/texturas_nether/hoglin.py}: mude os dois juntos.
 */
public final class CamadaDoHoglin {
	public static final ModelLayerLocation LOCAL = new ModelLayerLocation(new ResourceLocation(DevilsDenCriaturas.MOD_ID, "nether_hoglin"),
			"main");
	public static final int LARGURA = 128;
	public static final int ALTURA = 128;
	/** A cabeça baixa do jogo ({@code HoglinModel.DEFAULT_HEAD_X_ROT}). */
	static final float CABECA_X = 0.87266463F;
	/** A folga da crina do jogo (o plano não briga com o corpo). */
	static final CubeDeformation FOLGA_CRINA = new CubeDeformation(0.001F);

	private CamadaDoHoglin() {
	}

	public static LayerDefinition criar() {
		MeshDefinition malha = new MeshDefinition();
		PartDefinition raiz = malha.getRoot();

		// ---- o corpo (o do jogo, 16 × 14 × 26), a crina, as costelas expostas e os espinhos
		PartDefinition corpo = raiz.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -7.0F, -13.0F, 16.0F, 14.0F, 26.0F), PartPose.offset(0.0F, 7.0F, 0.0F));
		corpo.addOrReplaceChild("mane",
				CubeListBuilder.create().texOffs(66, 40).addBox(0.0F, 0.0F, -9.0F, 0.0F, 10.0F, 19.0F, FOLGA_CRINA),
				PartPose.offset(0.0F, -14.0F, -5.0F));
		// as costelas (a correção 4 do crítico, 04/12/2026): o pivô no alto do flanco (y −5, rente ao pelo no x ±8,5) e a ponta de baixo
		// ARQUEADA para fora (o zRot ±0,32: 2,5 px para fora no pé da costela) e abertas em leque (o xRot); com 0,12 rad sobrava 1 px
		corpo.addOrReplaceChild("dd_costela_e_1",
				CubeListBuilder.create().texOffs(88, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(8.5F, -5.0F, -3.5F, 0.14F, 0.0F, -0.32F));
		corpo.addOrReplaceChild("dd_costela_e_2",
				CubeListBuilder.create().texOffs(92, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(8.5F, -5.0F, 0.0F, 0.0F, 0.0F, -0.36F));
		corpo.addOrReplaceChild("dd_costela_e_3",
				CubeListBuilder.create().texOffs(96, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(8.5F, -5.0F, 3.5F, -0.14F, 0.0F, -0.30F));
		corpo.addOrReplaceChild("dd_costela_d_1",
				CubeListBuilder.create().texOffs(88, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(-8.5F, -5.0F, -3.5F, 0.14F, 0.0F, 0.32F));
		corpo.addOrReplaceChild("dd_costela_d_2",
				CubeListBuilder.create().texOffs(92, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(-8.5F, -5.0F, 0.0F, 0.0F, 0.0F, 0.36F));
		corpo.addOrReplaceChild("dd_costela_d_3",
				CubeListBuilder.create().texOffs(96, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(-8.5F, -5.0F, 3.5F, -0.14F, 0.0F, 0.30F));
		// os espinhos de osso no lombo, atrás da crina, a ponta para trás
		corpo.addOrReplaceChild("dd_espinho_1",
				CubeListBuilder.create().texOffs(100, 100).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -7.0F, 5.0F, -0.35F, 0.0F, 0.15F));
		corpo.addOrReplaceChild("dd_espinho_2",
				CubeListBuilder.create().texOffs(104, 100).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.5F, -7.0F, 8.0F, -0.45F, 0.0F, -0.10F));
		corpo.addOrReplaceChild("dd_espinho_3",
				CubeListBuilder.create().texOffs(108, 100).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(-0.5F, -7.0F, 11.0F, -0.30F, 0.0F, 0.20F));

		// ---- a cabeça (a do jogo, 14 × 6 × 19, baixa), as orelhas e as filhas nossas
		PartDefinition cabeca = raiz.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 40).addBox(-7.0F, -3.0F, -19.0F, 14.0F, 6.0F, 19.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, -12.0F, CABECA_X, 0.0F, 0.0F));
		cabeca.addOrReplaceChild("right_ear",
				CubeListBuilder.create().texOffs(84, 0).addBox(-6.0F, -1.0F, -2.0F, 6.0F, 1.0F, 4.0F),
				PartPose.offsetAndRotation(-6.0F, -2.0F, -3.0F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0)));
		cabeca.addOrReplaceChild("left_ear",
				CubeListBuilder.create().texOffs(84, 5).addBox(0.0F, -1.0F, -2.0F, 6.0F, 1.0F, 4.0F),
				PartPose.offsetAndRotation(6.0F, -2.0F, -3.0F, 0.0F, 0.0F, (float) (Math.PI * 2.0 / 9.0)));
		// os chifres NOSSOS (a correção 3 do crítico, 04/12/2026; o do jogo, 2 × 11 × 2 reto, saiu): 3 segmentos encadeados, cada um filho
		// do de antes (a base 3 × 5 × 3, o meio 2 × 5 × 2, a ponta 1 × 4 × 1), abertos para fora (o zRot) e curvados pelo indivíduo (o
		// xRot de cada segmento, posto pelo renderizador: para trás e para cima, ou para a frente, de chifrar); desligar o meio esconde a
		// ponta (o chifre partido) e só a base é o toco
		PartDefinition chifreE = cabeca.addOrReplaceChild("dd_chifre_e_1",
				CubeListBuilder.create().texOffs(48, 70).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F),
				PartPose.offsetAndRotation(6.5F, -1.0F, -12.5F, 0.0F, 0.0F, 0.45F));
		PartDefinition chifreE2 = chifreE.addOrReplaceChild("dd_chifre_e_2",
				CubeListBuilder.create().texOffs(60, 70).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, -4.5F, 0.0F, 0.0F, 0.0F, -0.25F));
		chifreE2.addOrReplaceChild("dd_chifre_e_3",
				CubeListBuilder.create().texOffs(68, 70).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -4.5F, 0.0F, 0.0F, 0.0F, -0.30F));
		PartDefinition chifreD = cabeca.addOrReplaceChild("dd_chifre_d_1",
				CubeListBuilder.create().texOffs(72, 70).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F),
				PartPose.offsetAndRotation(-6.5F, -1.0F, -12.5F, 0.0F, 0.0F, -0.45F));
		PartDefinition chifreD2 = chifreD.addOrReplaceChild("dd_chifre_d_2",
				CubeListBuilder.create().texOffs(84, 70).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, -4.5F, 0.0F, 0.0F, 0.0F, 0.25F));
		chifreD2.addOrReplaceChild("dd_chifre_d_3",
				CubeListBuilder.create().texOffs(92, 70).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -4.5F, 0.0F, 0.0F, 0.0F, 0.30F));
		// o tumor na testa (a face de cima da cabeça, a que olha para a frente): o lado e o deslocamento são do indivíduo
		cabeca.addOrReplaceChild("dd_tumor",
				CubeListBuilder.create().texOffs(40, 110).addBox(-2.0F, -2.5F, -1.5F, 4.0F, 4.0F, 3.0F), PartPose.offset(3.5F, -3.0F, -10.0F));
		// os dentes de CIMA com volume (a correção 2 do crítico): a fileira da frente (12 × 4 × 1, a gengiva na linha de cima e os dentes
		// recortados pelo alfa), pendurada da borda de baixo da frente do focinho, por FORA da boca: aparece com a boca fechada, na frente da
		// ponta da mandíbula; e os 2 planos dos lados (0 × 3 × 11, 1 face cada, a mesma área da textura: o da esquerda usa a face EAST, o da
		// direita a WEST), pendurados por fora da mandíbula (que é mais estreita que a cabeça)
		cabeca.addOrReplaceChild("dd_dentes_frente",
				CubeListBuilder.create().texOffs(96, 85).addBox(-6.0F, 3.0F, -19.0F, 12.0F, 4.0F, 1.0F), PartPose.ZERO);
		cabeca.addOrReplaceChild("dd_dentes_cima_e",
				CubeListBuilder.create().texOffs(96, 70).addBox(5.8F, 3.0F, -17.5F, 0.0F, 3.0F, 11.0F, EnumSet.of(Direction.EAST)),
				PartPose.ZERO);
		cabeca.addOrReplaceChild("dd_dentes_cima_d",
				CubeListBuilder.create().texOffs(96, 70).addBox(-5.8F, 3.0F, -17.5F, 0.0F, 3.0F, 11.0F, EnumSet.of(Direction.WEST)),
				PartPose.ZERO);
		// o olho leitoso que brilha no escuro (PROPOSTA, a correção 9 do crítico): 2 planos de 1 face sobre os olhos (z −8 a −6, y −2 a 0),
		// a mesma área da textura (o da esquerda na face EAST, o da direita na WEST); desligados no desenho de sempre, só a
		// CamadaDoOlhoLeitoso os desenha, no tipo dos olhos que brilham (o da aranha)
		cabeca.addOrReplaceChild("dd_olho_brilho_e",
				CubeListBuilder.create().texOffs(104, 0).addBox(7.02F, -2.0F, -8.0F, 0.0F, 2.0F, 2.0F, EnumSet.of(Direction.EAST)),
				PartPose.ZERO);
		cabeca.addOrReplaceChild("dd_olho_brilho_d",
				CubeListBuilder.create().texOffs(104, 0).addBox(-7.02F, -2.0F, -8.0F, 0.0F, 2.0F, 2.0F, EnumSet.of(Direction.WEST)),
				PartPose.ZERO);
		// a mandíbula (a correção 7 do crítico): 10 × 3 × 12, mais estreita que a cabeça (os dentes de cima dos lados ficam de fora) e mais
		// curta; o pivô no y 3 e no z −6 (a ponta no z −18, atrás da fileira de dentes da frente); o xRot + abre (a frente desce)
		PartDefinition mandibula = cabeca.addOrReplaceChild("dd_mandibula",
				CubeListBuilder.create().texOffs(0, 85).addBox(-5.0F, 0.0F, -12.0F, 10.0F, 3.0F, 12.0F), PartPose.offset(0.0F, 3.0F, -6.0F));
		// os dentes de baixo: um plano de cada lado, por fora da mandíbula; a ponta fica dentro da cabeça com a boca fechada
		mandibula.addOrReplaceChild("dd_dentes_e",
				CubeListBuilder.create().texOffs(44, 85).addBox(5.05F, -2.0F, -11.5F, 0.0F, 3.0F, 11.0F, EnumSet.of(Direction.EAST)),
				PartPose.ZERO);
		mandibula.addOrReplaceChild("dd_dentes_d",
				CubeListBuilder.create().texOffs(66, 85).addBox(-5.05F, -2.0F, -11.5F, 0.0F, 3.0F, 11.0F, EnumSet.of(Direction.WEST)),
				PartPose.ZERO);
		// as presas de baixo: dos cantos da boca, para fora e para a frente
		mandibula.addOrReplaceChild("dd_presa_baixa_e",
				CubeListBuilder.create().texOffs(88, 85).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
				PartPose.offsetAndRotation(5.5F, 0.5F, -11.0F, 0.30F, 0.0F, 0.45F));
		mandibula.addOrReplaceChild("dd_presa_baixa_d",
				CubeListBuilder.create().texOffs(92, 85).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
				PartPose.offsetAndRotation(-5.5F, 0.5F, -11.0F, 0.30F, 0.0F, -0.45F));

		// ---- as pernas (as do jogo)
		raiz.addOrReplaceChild("right_front_leg",
				CubeListBuilder.create().texOffs(0, 65).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F), PartPose.offset(-4.0F, 10.0F, -8.5F));
		raiz.addOrReplaceChild("left_front_leg",
				CubeListBuilder.create().texOffs(24, 65).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F), PartPose.offset(4.0F, 10.0F, -8.5F));
		raiz.addOrReplaceChild("right_hind_leg",
				CubeListBuilder.create().texOffs(0, 110).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(-5.0F, 13.0F, 10.0F));
		raiz.addOrReplaceChild("left_hind_leg",
				CubeListBuilder.create().texOffs(20, 110).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(5.0F, 13.0F, 10.0F));
		return LayerDefinition.create(malha, LARGURA, ALTURA);
	}
}
