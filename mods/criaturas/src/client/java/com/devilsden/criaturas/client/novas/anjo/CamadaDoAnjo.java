package com.devilsden.criaturas.client.novas.anjo;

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
 * A MALHA DO ANJO ADORMECIDO (as criaturas novas, 04/12/2026; a especificação 08, seção 6.3; a frente {@code novo-anjo}): 128 × 64, a UV toda
 * nossa, desenhada do zero (nada do jogo). O chão do modelo é o y 24; a altura vai do y −12 (o alto da cabeça) ao 24 (a sola), e o
 * renderizador escala o todo para os ~2,1 blocos da caixa.
 * <ul>
 * <li>a raiz: a {@code tunica_inf} (11 × 8 × 7, a barra no chão) e os 2 {@code pe_e/_d} (3 × 2 × 4, a ponta sai de baixo da túnica: no
 * passo, um pé fica no ar);</li>
 * <li>o {@code corpo} (o pivô na cintura): a {@code tunica_sup} (10 × 8 × 6), o {@code torso} (8 × 12 × 4), a {@code cabeca} (8 × 8 × 8) com
 * o {@code veu} (9 × 11 × 9, a frente vazada pelo alfa), as 3 FACES em plano, cada uma em 2 metades ({@code face_<rosto>_e/_d}: na pose do
 * golpe as metades se afastam e o rosto RACHA AO MEIO) e a {@code fenda} atrás delas (o plano de dentro: o escuro com a borda de carne);
 * os {@code braco_e/_d} (3 × 6 × 3) com o {@code antebraco} (3 × 8 × 3, a mão na ponta) ou o {@code toco_antebraco} (3 × 3 × 3, o
 * quebrado); as {@code asa_e/_d} (o pivô nas costas) com o {@code osso} (2 × 16 × 2), as 2 {@code pena_1/_2} (planos 14 × 20), a
 * {@code pena_quebrada} (o plano rasgado) e o {@code toco_asa} (3 × 5 × 3).</li>
 * </ul>
 * As peças dos 2 lados dividem a mesma área da textura (o braço, o antebraço, o toco, o pé, o osso, o toco da asa); as penas
 * da direita têm a área delas, o espelho das da esquerda.
 * <p>
 * ⚑ O formato das linhas {@code .texOffs(U, V).addBox(x, y, z, W, H, D} é lido pelo {@code lab/test_texturas_anjo.py}, que confere a UV
 * contra a tabela {@code UV} do {@code lab/texturas_nether/anjo.py}: mude os dois juntos.
 */
public final class CamadaDoAnjo {
	public static final ModelLayerLocation LOCAL = new ModelLayerLocation(new ResourceLocation(DevilsDenCriaturas.MOD_ID, "novas_anjo"), "main");
	public static final int LARGURA = 128;
	public static final int ALTURA = 64;
	/** O plano de 1 face, virado para a frente (o −z do modelo). */
	static final Set<Direction> NORTE = EnumSet.of(Direction.NORTH);
	/** As faces, na ordem do {@code AparenciaDoAnjo.Rosto}. */
	static final String[] ROSTOS = {"serena", "rachada", "lisa"};
	/**
	 * A barra da túnica esticada até o chão (o yScale no renderizador: os 8 px do cubo viram 10, do y 14 ao 24). Os pés ficam embaixo dela
	 * e só a ponta (0,5 px) sai na frente; no passo, o pé sai mais. Antes, a barra parava no y 22 e os 2 pés apareciam inteiros embaixo
	 * (a silhueta de boneco: a crítica de 05/12/2026, item 4).
	 */
	static final float BARRA_ATE_O_CHAO = 1.25F;
	/** O afastamento de cada metade da face na pose do golpe (a fenda aberta: 1,5 unidade entre elas). */
	static final float FENDA = 0.75F;

	private CamadaDoAnjo() {
	}

	public static LayerDefinition criar() {
		MeshDefinition malha = new MeshDefinition();
		PartDefinition raiz = malha.getRoot();

		// ---- a barra da túnica no chão e os pés que saem de baixo dela
		raiz.addOrReplaceChild("tunica_inf",
				CubeListBuilder.create().texOffs(56, 28).addBox(-5.5F, 0.0F, -3.5F, 11.0F, 8.0F, 7.0F), PartPose.offset(0.0F, 14.0F, 0.0F));
		raiz.addOrReplaceChild("pe_e",
				CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, 0.0F, -3.0F, 3.0F, 2.0F, 4.0F), PartPose.offset(2.0F, 22.0F, -1.0F));
		raiz.addOrReplaceChild("pe_d",
				CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, 0.0F, -3.0F, 3.0F, 2.0F, 4.0F), PartPose.offset(-2.0F, 22.0F, -1.0F));

		// ---- o corpo (o pivô na cintura, o y 14)
		PartDefinition corpo = raiz.addOrReplaceChild("corpo", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 0.0F));
		corpo.addOrReplaceChild("tunica_sup",
				CubeListBuilder.create().texOffs(24, 28).addBox(-5.0F, -8.0F, -3.0F, 10.0F, 8.0F, 6.0F), PartPose.ZERO);
		corpo.addOrReplaceChild("torso",
				CubeListBuilder.create().texOffs(0, 28).addBox(-4.0F, -18.0F, -2.0F, 8.0F, 12.0F, 4.0F), PartPose.ZERO);

		// ---- a cabeça (o pivô no pescoço), o véu, as 3 faces em 2 metades e a fenda atrás delas. Os planos a >= 0,12 px um do outro e da frente
		// da cabeça (a fenda no z −4,12, as metades no −4,25; antes −4,02 e −4,06: o risco de z-fighting de longe, a crítica de 05/12/2026,
		// item 2); a fenda só é desenhada com o rosto rachado ao meio (o renderizador)
		PartDefinition cabeca = corpo.addOrReplaceChild("cabeca",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, -18.0F, 0.0F));
		cabeca.addOrReplaceChild("veu",
				CubeListBuilder.create().texOffs(32, 0).addBox(-4.5F, -8.5F, -4.5F, 9.0F, 11.0F, 9.0F), PartPose.ZERO);
		cabeca.addOrReplaceChild("fenda",
				CubeListBuilder.create().texOffs(48, 20).addBox(-4.0F, -8.0F, -4.12F, 8.0F, 8.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca.addOrReplaceChild("face_serena_d",
				CubeListBuilder.create().texOffs(0, 20).addBox(-4.0F, -8.0F, -4.25F, 4.0F, 8.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca.addOrReplaceChild("face_serena_e",
				CubeListBuilder.create().texOffs(8, 20).addBox(0.0F, -8.0F, -4.25F, 4.0F, 8.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca.addOrReplaceChild("face_rachada_d",
				CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, -8.0F, -4.25F, 4.0F, 8.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca.addOrReplaceChild("face_rachada_e",
				CubeListBuilder.create().texOffs(24, 20).addBox(0.0F, -8.0F, -4.25F, 4.0F, 8.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca.addOrReplaceChild("face_lisa_d",
				CubeListBuilder.create().texOffs(32, 20).addBox(-4.0F, -8.0F, -4.25F, 4.0F, 8.0F, 0.0F, NORTE), PartPose.ZERO);
		cabeca.addOrReplaceChild("face_lisa_e",
				CubeListBuilder.create().texOffs(40, 20).addBox(0.0F, -8.0F, -4.25F, 4.0F, 8.0F, 0.0F, NORTE), PartPose.ZERO);

		// ---- os braços (o pivô no ombro, o y −3 do modelo), o antebraço com a mão na ponta e o toco do quebrado
		for (String lado : new String[] {"e", "d"}) {
			float fora = lado.equals("e") ? 1.0F : -1.0F;
			PartDefinition braco = corpo.addOrReplaceChild("braco_" + lado,
					CubeListBuilder.create().texOffs(92, 28).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 6.0F, 3.0F),
					PartPose.offset(5.5F * fora, -17.0F, 0.0F));
			braco.addOrReplaceChild("antebraco_" + lado,
					CubeListBuilder.create().texOffs(104, 28).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offset(0.0F, 5.0F, 0.0F));
			braco.addOrReplaceChild("toco_antebraco_" + lado,
					CubeListBuilder.create().texOffs(116, 28).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offset(0.0F, 5.0F, 0.0F));
			asa(corpo, lado, fora);
		}
		return LayerDefinition.create(malha, LARGURA, ALTURA);
	}

	/**
	 * A asa de um lado: o pivô nas costas (o y −16 do corpo, o z 2), o osso que sobe (o −y), as 2 penas em plano que pendem dele para fora
	 * (o +x na esquerda, o −x na direita), a pena rasgada (a quebrada) e o toco. O ângulo de cada pose vem do renderizador.
	 */
	private static void asa(PartDefinition corpo, String lado, float fora) {
		PartDefinition asa = corpo.addOrReplaceChild("asa_" + lado, CubeListBuilder.create(),
				PartPose.offset(2.0F * fora, -16.0F, 2.5F));
		asa.addOrReplaceChild("osso_" + lado,
				CubeListBuilder.create().texOffs(14, 44).addBox(-1.0F, -15.0F, -1.0F, 2.0F, 16.0F, 2.0F), PartPose.ZERO);
		asa.addOrReplaceChild("toco_asa_" + lado,
				CubeListBuilder.create().texOffs(64, 44).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.ZERO);
		if (lado.equals("e")) {
			asa.addOrReplaceChild("pena_1_e",
					CubeListBuilder.create().texOffs(22, 44).addBox(0.0F, -15.0F, 0.6F, 14.0F, 20.0F, 0.0F, NORTE), PartPose.ZERO);
			asa.addOrReplaceChild("pena_2_e",
					CubeListBuilder.create().texOffs(36, 44).addBox(0.0F, -9.0F, 1.2F, 14.0F, 20.0F, 0.0F, NORTE), PartPose.ZERO);
			asa.addOrReplaceChild("pena_quebrada_e",
					CubeListBuilder.create().texOffs(50, 44).addBox(0.0F, -15.0F, 0.6F, 14.0F, 20.0F, 0.0F, NORTE), PartPose.ZERO);
		} else {
			asa.addOrReplaceChild("pena_1_d",
					CubeListBuilder.create().texOffs(76, 44).addBox(-14.0F, -15.0F, 0.6F, 14.0F, 20.0F, 0.0F, NORTE), PartPose.ZERO);
			asa.addOrReplaceChild("pena_2_d",
					CubeListBuilder.create().texOffs(90, 44).addBox(-14.0F, -9.0F, 1.2F, 14.0F, 20.0F, 0.0F, NORTE), PartPose.ZERO);
			asa.addOrReplaceChild("pena_quebrada_d",
					CubeListBuilder.create().texOffs(104, 44).addBox(-14.0F, -15.0F, 0.6F, 14.0F, 20.0F, 0.0F, NORTE), PartPose.ZERO);
		}
	}
}
