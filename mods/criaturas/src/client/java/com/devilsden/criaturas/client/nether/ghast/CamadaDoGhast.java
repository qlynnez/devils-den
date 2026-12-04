package com.devilsden.criaturas.client.nether.ghast;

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
 * A MALHA NOSSA DO GHAST (a retexturização, 03/12/2026; a especificação 06, seção 4.2): 128 × 64 declarado (o PNG tem o dobro, 256 × 128:
 * 2 pixels por unidade do modelo, porque o ghast é desenhado 4,5 vezes maior), a UV toda nossa. A malha nasce do zero com os nomes que o
 * {@code GhastModel} exige ({@code tentacle0} a {@code tentacle8}) e o {@code body}, todos filhos da RAIZ, nas posições e nos tamanhos do
 * jogo: os comprimentos dos tentáculos são os do {@code RandomSource.create(1660L).nextInt(7) + 8} do jogo (8, 13, 9, 11, 11, 10, 12, 9,
 * 12), escritos aqui por extenso (o {@code AparenciaDoGhastTest} refaz a conta). O {@code GhastModel} do jogo só mexe no {@code xRot} dos
 * tentáculos; as partes novas ({@code dd_*}) ficam paradas onde o renderizador as põe.
 * <p>
 * As partes novas (refeitas em 04/12/2026 pelas correções do crítico de arte): a MANDÍBULA com volume (14 × 4 × 9, filha do corpo; a
 * dobradiça dentro do corpo, 6 atrás da frente; sempre entreaberta, o queixo pesado para a frente e para baixo), os DENTES em 3 planos de
 * 1 face (os de cima pendurados no rosto; os de baixo em 2 fileiras de pé na borda de cima da mandíbula), os 3 TUMORES (o flanco esquerdo,
 * o alto e as costas: a mesma caixa 5 × 5 × 3, metade enterrada, a profundidade virada para fora), os 2 FEIXES DE OSSOS (3 ossos
 * 2 × 2 × 5 cada, como costelas: o flanco direito e as costas) e a PONTA RASGADA de cada
 * tentáculo (a caixa 2 × 3 × 2 inflada em 0,2 sobre as 3 últimas unidades, torta; o tentáculo continua do tamanho do jogo).
 * <p>
 * ⚑ O formato das linhas {@code .texOffs(U, V).addBox(x, y, z, W, H, D} é lido pelo {@code lab/test_texturas_ghast.py}, que confere a UV
 * contra a tabela {@code UV} do {@code lab/texturas_nether/ghast.py}: mude os dois juntos.
 */
public final class CamadaDoGhast {
	public static final ModelLayerLocation LOCAL = new ModelLayerLocation(new ResourceLocation(DevilsDenCriaturas.MOD_ID, "nether_ghast"),
			"main");
	public static final int LARGURA = 128;
	public static final int ALTURA = 64;
	/** Os comprimentos dos tentáculos do jogo ({@code RandomSource.create(1660L)}, {@code nextInt(7) + 8}, um por tentáculo). */
	public static final int[] COMPRIMENTOS = {8, 13, 9, 11, 11, 10, 12, 9, 12};
	static final float RETO = 1.5707964F;
	static final Set<Direction> NORTE = EnumSet.of(Direction.NORTH);
	static final CubeDeformation INFLADA = new CubeDeformation(0.2F);

	private CamadaDoGhast() {
	}

	/** O x do tentáculo {@code i} (a conta do jogo). */
	static float tentaculoX(int i) {
		return ((i % 3 - i / 3 % 2 * 0.5F + 0.25F) / 2.0F * 2.0F - 1.0F) * 5.0F;
	}

	/** O z do tentáculo {@code i} (a conta do jogo). */
	static float tentaculoZ(int i) {
		return (i / 3 / 2.0F * 2.0F - 1.0F) * 5.0F;
	}

	public static LayerDefinition criar() {
		MeshDefinition malha = new MeshDefinition();
		PartDefinition raiz = malha.getRoot();

		// ---- o corpo (a caixa do jogo, 16 × 16 × 16, o pivô do jogo) e as filhas nossas
		PartDefinition corpo = raiz.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.offset(0.0F, 17.6F, 0.0F));
		// a mandíbula (a revisão de 04/12/2026, o crítico de arte): 14 × 4 × 9, a dobradiça dentro do corpo (y 5, z −2); fechada, ocuparia
		// y 5 a 9 e z −11 a −2 (3 para fora da frente). Ela NUNCA fica fechada: o repouso é 0,28 a 0,40 rad, então o queixo pesado desce
		// ~3 abaixo do corpo e sai ~2,6 para a frente, e a boca fica sempre entreaberta, com a garganta e os dentes à mostra
		PartDefinition mandibula = corpo.addOrReplaceChild("dd_mandibula",
				CubeListBuilder.create().texOffs(72, 32).addBox(-7.0F, 0.0F, -9.0F, 14.0F, 4.0F, 9.0F), PartPose.offset(0.0F, 5.0F, -2.0F));
		// os dentes de baixo, em 2 fileiras de pé na BORDA DE CIMA da mandíbula (acima dela: nenhum plano dentro de caixa): a da frente,
		// 3 de altura, 0,6 atrás da frente do queixo; a de trás, 3 de altura, 1,8 atrás, deslocada 0,4 para o lado (a fileira torta)
		mandibula.addOrReplaceChild("dd_dentes_inf",
				CubeListBuilder.create().texOffs(64, 4).addBox(-7.0F, -3.0F, -8.4F, 14.0F, 3.0F, 0.0F, NORTE), PartPose.ZERO);
		mandibula.addOrReplaceChild("dd_dentes_inf2",
				CubeListBuilder.create().texOffs(96, 0).addBox(-6.5F, -3.0F, -7.2F, 13.0F, 3.0F, 0.0F, NORTE), PartPose.offset(0.4F, 0.0F, 0.0F));
		// os dentes de cima: pendurados no rosto (z −8,15, a 0,15 da face: não coplanar), y 4,5 a 8,5 (4 de altura); a ponta entra atrás
		// do queixo, então o que aparece na boca entreaberta são ~2 unidades de dente
		corpo.addOrReplaceChild("dd_dentes_sup",
				CubeListBuilder.create().texOffs(64, 0).addBox(-7.0F, 4.5F, -8.15F, 14.0F, 4.0F, 0.0F, NORTE), PartPose.ZERO);
		// os tumores: a mesma caixa, a profundidade (o +z da caixa) virada para fora, metade enterrada
		corpo.addOrReplaceChild("dd_tumor_1",
				CubeListBuilder.create().texOffs(64, 8).addBox(-2.5F, -2.5F, -1.5F, 5.0F, 5.0F, 3.0F),
				PartPose.offsetAndRotation(8.0F, -3.0F, 1.0F, 0.0F, RETO, 0.0F));
		corpo.addOrReplaceChild("dd_tumor_2",
				CubeListBuilder.create().texOffs(80, 8).addBox(-2.5F, -2.5F, -1.5F, 5.0F, 5.0F, 3.0F),
				PartPose.offsetAndRotation(-2.0F, -8.0F, 2.0F, RETO, 0.0F, 0.0F));
		corpo.addOrReplaceChild("dd_tumor_3",
				CubeListBuilder.create().texOffs(96, 8).addBox(-2.5F, -2.5F, -1.5F, 5.0F, 5.0F, 3.0F), PartPose.offset(3.0F, 1.0F, 8.0F));
		// os ossos (a revisão de 04/12/2026): cada um é um FEIXE de 3 ossos 2 × 2 × 5 saindo do mesmo ponto, como costelas (1 enterrado,
		// 4 para fora; a ponta lascada pela textura); os 3 do feixe usam a MESMA área da textura
		PartDefinition osso1 = corpo.addOrReplaceChild("dd_osso_1",
				CubeListBuilder.create().texOffs(64, 16).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(-8.0F, 2.0F, -2.0F, 0.35F, -RETO + 0.3F, 0.0F));
		osso1.addOrReplaceChild("dd_osso_1b",
				CubeListBuilder.create().texOffs(64, 16).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 2.6F, 0.4F, -0.30F, 0.10F, 0.0F));
		osso1.addOrReplaceChild("dd_osso_1c",
				CubeListBuilder.create().texOffs(64, 16).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(0.3F, -2.6F, 0.2F, 0.35F, -0.15F, 0.0F));
		PartDefinition osso2 = corpo.addOrReplaceChild("dd_osso_2",
				CubeListBuilder.create().texOffs(80, 16).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(-3.0F, 5.0F, 8.0F, -0.5F, 0.25F, 0.0F));
		osso2.addOrReplaceChild("dd_osso_2b",
				CubeListBuilder.create().texOffs(80, 16).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(2.6F, 0.3F, 0.3F, 0.15F, 0.30F, 0.0F));
		osso2.addOrReplaceChild("dd_osso_2c",
				CubeListBuilder.create().texOffs(80, 16).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(-2.6F, -0.2F, 0.2F, -0.10F, -0.30F, 0.0F));

		// ---- os 9 tentáculos (as posições e os comprimentos do jogo; a UV nossa: um lugar para cada) e a ponta rasgada de cada um
		PartDefinition t0 = raiz.addOrReplaceChild("tentacle0",
				CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offset(tentaculoX(0), 24.6F, tentaculoZ(0)));
		PartDefinition t1 = raiz.addOrReplaceChild("tentacle1",
				CubeListBuilder.create().texOffs(8, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F), PartPose.offset(tentaculoX(1), 24.6F, tentaculoZ(1)));
		PartDefinition t2 = raiz.addOrReplaceChild("tentacle2",
				CubeListBuilder.create().texOffs(16, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F), PartPose.offset(tentaculoX(2), 24.6F, tentaculoZ(2)));
		PartDefinition t3 = raiz.addOrReplaceChild("tentacle3",
				CubeListBuilder.create().texOffs(24, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(tentaculoX(3), 24.6F, tentaculoZ(3)));
		PartDefinition t4 = raiz.addOrReplaceChild("tentacle4",
				CubeListBuilder.create().texOffs(32, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(tentaculoX(4), 24.6F, tentaculoZ(4)));
		PartDefinition t5 = raiz.addOrReplaceChild("tentacle5",
				CubeListBuilder.create().texOffs(40, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.offset(tentaculoX(5), 24.6F, tentaculoZ(5)));
		PartDefinition t6 = raiz.addOrReplaceChild("tentacle6",
				CubeListBuilder.create().texOffs(48, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(tentaculoX(6), 24.6F, tentaculoZ(6)));
		PartDefinition t7 = raiz.addOrReplaceChild("tentacle7",
				CubeListBuilder.create().texOffs(56, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F), PartPose.offset(tentaculoX(7), 24.6F, tentaculoZ(7)));
		PartDefinition t8 = raiz.addOrReplaceChild("tentacle8",
				CubeListBuilder.create().texOffs(64, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(tentaculoX(8), 24.6F, tentaculoZ(8)));
		PartDefinition[] tentaculos = {t0, t1, t2, t3, t4, t5, t6, t7, t8};
		for (int k = 0; k < tentaculos.length; k++) {
			// a ponta: a MESMA área da textura nos 9 (compartilhada); o renderizador entorta para um lado ou para o outro
			tentaculos[k].addOrReplaceChild("dd_ponta_rasgada_" + k,
					CubeListBuilder.create().texOffs(72, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, INFLADA),
					PartPose.offset(0.0F, COMPRIMENTOS[k] - 3.0F, 0.0F));
		}
		return LayerDefinition.create(malha, LARGURA, ALTURA);
	}
}
