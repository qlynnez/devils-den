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
 * A MALHA NOSSA DO HOGLIN (a retexturização, 03/12/2026; a especificação 06, seção 4.3): 128 × 128, a UV toda nossa. A malha nasce do zero
 * com os nomes que o {@code HoglinModel} do jogo exige ({@code body} com {@code mane}; {@code head} com {@code right_ear} e
 * {@code left_ear}; as 4 pernas) e com os chifres ({@code right_horn}, {@code left_horn}, que o modelo do jogo não mexe), nas dimensões e
 * nos pivôs do jogo: a cabeça baixa (0,87 rad), o golpe que a levanta e o balanço das orelhas e das pernas continuam os do jogo. Só o
 * {@code texOffs} é nosso.
 * <p>
 * As partes novas ({@code dd_*}) são FILHAS das do jogo (o {@code HoglinModel} só desenha o {@code headParts} e o {@code bodyParts}): a
 * mandíbula com volume, debaixo da cabeça (o pivô no fundo da boca; o {@code xRot} + abre), com os dentes de baixo (2 planos de 1 face,
 * um de cada lado, escondidos dentro da cabeça com a boca fechada) e o par de presas de baixo; o toco do chifre quebrado (irmão do
 * chifre, filho da cabeça: desligar o chifre não o esconde); o tumor na testa; as costelas expostas nos flancos e os espinhos de osso
 * no lombo (filhos do corpo).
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
		// as costelas: por fora do flanco (x ±8,5: a caixa de 8 a 9), a ponta de baixo para fora; os dois flancos dividem as mesmas 3 áreas da textura
		corpo.addOrReplaceChild("dd_costela_e_1",
				CubeListBuilder.create().texOffs(88, 100).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(8.5F, -1.0F, -3.5F, 0.0F, 0.0F, -0.12F));
		corpo.addOrReplaceChild("dd_costela_e_2",
				CubeListBuilder.create().texOffs(92, 100).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(8.5F, -1.0F, 0.0F, 0.0F, 0.0F, -0.12F));
		corpo.addOrReplaceChild("dd_costela_e_3",
				CubeListBuilder.create().texOffs(96, 100).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(8.5F, -1.0F, 3.5F, 0.0F, 0.0F, -0.12F));
		corpo.addOrReplaceChild("dd_costela_d_1",
				CubeListBuilder.create().texOffs(88, 100).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(-8.5F, -1.0F, -3.5F, 0.0F, 0.0F, 0.12F));
		corpo.addOrReplaceChild("dd_costela_d_2",
				CubeListBuilder.create().texOffs(92, 100).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(-8.5F, -1.0F, 0.0F, 0.0F, 0.0F, 0.12F));
		corpo.addOrReplaceChild("dd_costela_d_3",
				CubeListBuilder.create().texOffs(96, 100).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F),
				PartPose.offsetAndRotation(-8.5F, -1.0F, 3.5F, 0.0F, 0.0F, 0.12F));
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

		// ---- a cabeça (a do jogo, 14 × 6 × 19, baixa), as orelhas, os chifres e as filhas nossas
		PartDefinition cabeca = raiz.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 40).addBox(-7.0F, -3.0F, -19.0F, 14.0F, 6.0F, 19.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, -12.0F, CABECA_X, 0.0F, 0.0F));
		cabeca.addOrReplaceChild("right_ear",
				CubeListBuilder.create().texOffs(84, 0).addBox(-6.0F, -1.0F, -2.0F, 6.0F, 1.0F, 4.0F),
				PartPose.offsetAndRotation(-6.0F, -2.0F, -3.0F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0)));
		cabeca.addOrReplaceChild("left_ear",
				CubeListBuilder.create().texOffs(84, 5).addBox(0.0F, -1.0F, -2.0F, 6.0F, 1.0F, 4.0F),
				PartPose.offsetAndRotation(6.0F, -2.0F, -3.0F, 0.0F, 0.0F, (float) (Math.PI * 2.0 / 9.0)));
		cabeca.addOrReplaceChild("right_horn",
				CubeListBuilder.create().texOffs(104, 0).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(-7.0F, 2.0F, -12.0F));
		cabeca.addOrReplaceChild("left_horn",
				CubeListBuilder.create().texOffs(112, 0).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(7.0F, 2.0F, -12.0F));
		// o toco do chifre quebrado: na linha do chifre, irmão dele; 3 acima do pivô do chifre, para a ponta partida sair 2 da testa
		cabeca.addOrReplaceChild("dd_presa_quebrada_e",
				CubeListBuilder.create().texOffs(108, 85).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(7.0F, -1.0F, -12.0F));
		cabeca.addOrReplaceChild("dd_presa_quebrada_d",
				CubeListBuilder.create().texOffs(116, 85).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(-7.0F, -1.0F, -12.0F));
		// o tumor na testa (a face de cima da cabeça, a que olha para a frente): o lado e o deslocamento são do indivíduo
		cabeca.addOrReplaceChild("dd_tumor",
				CubeListBuilder.create().texOffs(40, 110).addBox(-2.0F, -2.5F, -1.5F, 4.0F, 4.0F, 3.0F), PartPose.offset(3.5F, -3.0F, -10.0F));
		// a mandíbula: debaixo da cabeça, o pivô no fundo da boca; o xRot + abre (a frente desce)
		PartDefinition mandibula = cabeca.addOrReplaceChild("dd_mandibula",
				CubeListBuilder.create().texOffs(0, 85).addBox(-6.0F, 0.0F, -14.0F, 12.0F, 3.0F, 14.0F), PartPose.offset(0.0F, 3.0F, -4.0F));
		// os dentes de baixo: um plano de cada lado, por fora da mandíbula; a ponta fica dentro da cabeça com a boca fechada
		mandibula.addOrReplaceChild("dd_dentes_e",
				CubeListBuilder.create().texOffs(52, 85).addBox(6.05F, -2.0F, -13.5F, 0.0F, 3.0F, 12.0F, EnumSet.of(Direction.EAST)),
				PartPose.ZERO);
		mandibula.addOrReplaceChild("dd_dentes_d",
				CubeListBuilder.create().texOffs(76, 85).addBox(-6.05F, -2.0F, -13.5F, 0.0F, 3.0F, 12.0F, EnumSet.of(Direction.WEST)),
				PartPose.ZERO);
		// as presas de baixo: dos cantos da boca, para fora e para a frente
		mandibula.addOrReplaceChild("dd_presa_baixa_e",
				CubeListBuilder.create().texOffs(100, 85).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
				PartPose.offsetAndRotation(6.5F, 0.5F, -12.5F, 0.30F, 0.0F, 0.45F));
		mandibula.addOrReplaceChild("dd_presa_baixa_d",
				CubeListBuilder.create().texOffs(104, 85).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
				PartPose.offsetAndRotation(-6.5F, 0.5F, -12.5F, 0.30F, 0.0F, -0.45F));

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
