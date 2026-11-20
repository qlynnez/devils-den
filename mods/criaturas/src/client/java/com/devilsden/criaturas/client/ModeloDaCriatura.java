package com.devilsden.criaturas.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * O MODELO PROVISÓRIO da criatura (a V0, 20/11/2026; a família V-c): a V1 (o pacote 2) o troca pela árvore por indivíduo montada da biblioteca
 * de peças ({@code assets/devilsden_criaturas/models/criatura/*.bbmodel}).
 * <p>
 * As 91 partes do corpo do Trailer 3 com os NOMES DO CONTRATO ({@link Ossos}: os 44 ossos e os 47 caroços), cada uma com UMA caixa, a que
 * envolve os cubos dela no {@code corpo_trailer.bbmodel} da V1, nos eixos do leitor do Carros (X e Y trocam de sinal; a raiz no chão, em Y =
 * 24), e a POSE DE RASTEJAR do arquivo assada no repouso (a rotação do {@code degreeVec} e a posição do {@code posVec}): o corpo provisório
 * rasteja, como a caixa de 1,25. A tabela foi gerada do arquivo de 19/11/2026 (o SHA256 do trailer 38e7fcc5...); a pele é uma só, quase preta.
 * <p>
 * As duas chamadas que a V0 deixa vazias, no {@link #setupAnim}: o {@link AplicaFenotipo} (a V2) e o {@link AnimadorDaCriatura} (a V3).
 */
public class ModeloDaCriatura extends HierarchicalModel<CriaturaDoVirus> {
	public static final ModelLayerLocation CAMADA = new ModelLayerLocation(DevilsDenCriaturas.id("criatura"), "main");
	/** O tamanho da pele provisória (as caixas usam o canto 0, 0: a pele é uma cor só, com o ruído). */
	public static final int PELE_LARGURA = 64;
	public static final int PELE_ALTURA = 64;

	/**
	 * Uma parte por linha: o nome, o pai ("-" para a raiz), a posição (x, y, z) e a rotação (radianos, x, y, z) relativas ao pai e, se a
	 * parte tem cubo, a caixa (o canto x, y, z e o tamanho).
	 */
	static final String[] PARTES = {
			"raiz - 0 24 0 0 0 0",
			"quadril raiz 0 -9 0 0.1396 0 0 -5.4 -2.4 -2.8 11 4.4 5.8",
			"tronco_a quadril 0 0 0 1.309 0 0 -5.2 -10 -3.4 10 8.8 9.4",
			"tronco_b tronco_a 0 -8 0 0.4015 -0.6728 0.4927 -6.8 -8.4 -3.9 14 9.6 9.7",
			"pescoco_a tronco_b 0 -8 0 -0.9553 -0.1143 -0.0804 -1.8 -3.3 -1.6 3.7 3.7 3.5",
			"pescoco_b pescoco_a 0 -3 0 -0.5059 -0.1594 0.0936 -1.5 -2.4 -1.4 3.1 2.5 3",
			"cabeca pescoco_b 0 -2 0 -0.4612 -0.0817 1.8033 -3 -7 -4 6.1 6.8 7",
			"mandibula cabeca 0 -1 1 0.384 0 0 -2.6 0.6 -4.6 5 2.2 4.4",
			"caroco_8 cabeca 3.6 -5.7 0.7 0 0 0 -1 -1.9 -1.9 2 3.8 3.8",
			"caroco_9 cabeca -3.2 -2.6 1.1 0 0 0 -0.6 -1.6 -1.5 1.2 3.2 3",
			"caroco_16 cabeca -0.9 -5.6 3.7 0 0 0 -1.5 -1.2 -0.9 3 2.4 1.8",
			"caroco_26 cabeca 0.89 -4.22 -3 0 0 0 -1.11 -1.26 -1.11 2.23 2.52 2.23",
			"caroco_28 cabeca -3 -4.94 -1.52 0 0 0 -0.53 -0.67 -0.53 1.07 1.34 1.07",
			"caroco_38 cabeca -0.66 -2.77 3 0 0 0 -1.03 -1.12 -1.03 2.06 2.24 2.06",
			"caroco_15 pescoco_a 2.7 -1.3 0.3 0 0 0 -1.1 -1.3 -1.3 2.2 2.6 2.6",
			"broto_1 tronco_b -6.6 -4.6 0.6 0.1332 -0.2261 -0.5387 -2.6 -2.6 -0.8 1.8 1.2 2",
			"broto_2 broto_1 -4 0 0 0.0522 -0.1115 -0.4392",
			"caroco_18 broto_2 -0.8 0 0 0 0 0 -1.2 -1.2 -1.1 2.4 2.4 2.2",
			"caroco_19 broto_2 -2.3 0.65 -0.2 0 0 0 -0.5 -0.35 -0.4 1 0.7 0.8",
			"caroco_20 broto_2 -2.2 -0.35 0.65 0 0 0 -0.4 -0.35 -0.35 0.8 0.7 0.7",
			"caroco_21 broto_2 -3 -1.2 0.05 0 0 0 -0.4 -0.4 -0.45 0.8 0.8 0.9",
			"caroco_17 broto_1 -1.8 0 0 0 0 0 -2 -1.6 -1.5 4 3.2 3",
			"braco_a_e_1 tronco_b 6 -7 0 0.007 0.0841 2.2412 -1.25 -0.2 -2.45 4.05 6.8 3.2",
			"braco_a_e_2 braco_a_e_1 0.3 6 -0.9 -0.0828 -0.3571 0.3859 -1.15 -0.2 -0.2 2.91 6.8 3.46",
			"braco_a_e_3 braco_a_e_2 0.3 6 1.8 0.0854 0.2349 -0.0743 -1.36 -0.2 -3.06 3.16 7 3.22",
			"braco_a_e_4 braco_a_e_3 0 5 -1.7 -0.1044 -0.0179 -0.0384 -0.81 -0.2 -0.51 1.82 4.4 1.82",
			"mao_a_e braco_a_e_4 0.2 4 0.8 2.6117 0.2581 3.0265 -2.12 -0.2 -1.08 4.24 7.8 2.16",
			"braco_a_d_1 tronco_b -6 -7 0 -0.0227 -0.0278 0.2694 -1.6 -0.2 -2.2 2.8 6.3 2.85",
			"braco_a_d_2 braco_a_d_1 -0.2 5.5 -0.8 0.6213 -0.12 0.8086 -2.2 -0.2 -0.12 3.32 6.3 3.13",
			"braco_a_d_3 braco_a_d_2 -0.2 5.5 1.7 -0.4545 0.255 0.7724 -1.23 -0.2 -2.83 2.46 5.8 2.91",
			"braco_a_d_4 braco_a_d_3 0 5 -1.6 0.4463 -0.2313 0.4509 -0.85 -0.2 -0.45 1.6 4.4 1.6",
			"mao_a_d braco_a_d_4 -0.1 4 0.7 2.8539 -0.061 3.1131 -1.89 -0.2 -0.94 3.79 7.2 1.89",
			"caroco_4 tronco_b -5.2 -6.9 1.6 0 0 0 -2.2 -2.9 -2.8 4.4 5.8 5.6",
			"caroco_5 tronco_b 5.2 -7.4 1.7 0 0 0 -2.6 -3 -2.9 5.2 6 5.8",
			"caroco_6 tronco_b -6.05 -2.2 -2 0 0 0 -0.85 -1.2 -1.6 1.7 2.4 3.2",
			"caroco_7 tronco_b 6.5 -1.6 -1.5 0 0 0 -0.9 -1.2 -2.1 1.8 2.4 4.2",
			"caroco_10 tronco_b 5.8 -7.7 3.8 0 0 0 -2.2 -2.1 -2.2 4.4 4.2 4.4",
			"caroco_11 tronco_b 6.7 -10.1 4.8 0 0 0 -0.9 -0.9 -1 1.8 1.8 2",
			"caroco_22 tronco_b -6.8 -4.36 -0.41 0 0 0 -1.2 -1.07 -1.2 2.39 2.14 2.39",
			"caroco_25 tronco_b 2 -1.91 3.7 0 0 0 -0.69 -0.8 -0.69 1.38 1.6 1.38",
			"caroco_29 tronco_b 5.46 -7.21 -3.9 0 0 0 -0.55 -0.52 -0.55 1.09 1.03 1.09",
			"caroco_32 tronco_b -6.8 -2.52 0.23 0 0 0 -0.48 -0.42 -0.48 0.96 0.84 0.96",
			"caroco_34 tronco_b 7.2 -4.87 1.66 0 0 0 -0.91 -0.82 -0.91 1.83 1.65 1.83",
			"caroco_36 tronco_b 7.2 -3.66 -1.03 0 0 0 -0.88 -0.97 -0.88 1.76 1.93 1.76",
			"caroco_40 tronco_b 7.2 -5.85 0.88 0 0 0 -0.45 -0.55 -0.45 0.89 1.09 0.89",
			"caroco_46 tronco_b -6.8 -3.22 0.34 0 0 0 -0.93 -0.81 -0.93 1.87 1.62 1.87",
			"caroco_47 tronco_b 7.2 -4.73 -1.68 0 0 0 -0.47 -0.61 -0.47 0.95 1.21 0.95",
			"braco_b_e_1 tronco_a 4 -7 3 -0.1758 -0.0036 -1.8722 -0.35 -0.2 -0.4 2.55 6.8 3",
			"braco_b_e_2 braco_b_e_1 1 6 0.9 -0.7425 0.1742 0.3932 -0.73 -0.2 -2.83 2.26 6.8 2.76",
			"braco_b_e_3 braco_b_e_2 0.4 6 -1.7 -0.0497 -0.0178 0.382 -0.66 -0.2 0.09 2.13 5.8 2.58",
			"braco_b_e_4 braco_b_e_3 0.4 5 1.6 -0.4619 0.1258 0.1785 -0.55 -0.2 -1.05 1.29 3.9 1.29",
			"mao_b_e braco_b_e_4 0.2 3.5 -0.8 -2.0253 -1.2991 0.0367 -1.59 -0.2 -0.77 3.19 8.4 1.53",
			"braco_b_d_1 tronco_a -4 -6 3 -0.333 0.002 1.9865 -2.15 -0.2 -0.4 2.45 6.8 2.35",
			"braco_b_d_2 braco_b_d_1 -1 6 0.8 -0.5726 -0.0505 -0.0867 -1.6 -0.2 -2.59 2.39 6.3 2.99",
			"braco_b_d_3 braco_b_d_2 -0.3 5.5 -1.5 -0.0782 0.0001 -0.0641 -1.32 -0.2 0.03 2.04 5.3 2.39",
			"braco_b_d_4 braco_b_d_3 -0.3 4.5 1.4 -0.2949 -0.0297 -0.0276 -0.71 -0.2 -0.96 1.22 3.6 1.22",
			"mao_b_d braco_b_d_4 -0.2 3.2 -0.7 2.472 1.1053 -2.3334 -1.52 -0.2 -0.72 3.04 7.8 1.44",
			"braco_c_d_1 tronco_a -2.5 -4 -2.5 -0.8012 0.3931 0.3554 -1.4 -0.2 -1.6 1.8 3.8 1.8",
			"braco_c_d_2 braco_c_d_1 -0.5 3 -0.7 -0.5236 0 -0 -1.06 -0.2 -0.26 1.71 3.3 1.71",
			"braco_c_d_3 braco_c_d_2 -0.2 2.5 0.6 -0.6981 0 -0 -0.51 -0.2 -0.66 0.92 2.4 0.92",
			"mao_c_d braco_c_d_3 -0.1 2 -0.4 0 0 0 -1.04 -0.2 -0.52 2.09 4.8 1.02",
			"braco_c_e_1 tronco_a 2.5 -5 -2.5 -0.4942 -0.2177 -0.3812 -0.3 -0.2 -1.4 1.6 3.3 1.6",
			"braco_c_e_2 braco_c_e_1 0.5 2.5 -0.6 -0.6109 0 0 -0.56 -0.2 -0.36 1.53 2.8 1.53",
			"braco_c_e_3 braco_c_e_2 0.2 2 0.4 -0.8727 0 0 -0.33 -0.2 -0.53 0.76 2.4 0.76",
			"mao_c_e braco_c_e_3 0.1 2 -0.3 0 0 0 -0.9 -0.2 -0.52 1.79 4.32 0.92",
			"caroco_2 tronco_a 5.6 -5.15 0.3 0 0 0 -1.4 -2.65 -2.1 2.8 5.3 4.2",
			"caroco_3 tronco_a -5.1 -4.3 0.2 0 0 0 -0.7 -1.3 -1.4 1.4 2.6 2.8",
			"caroco_12 tronco_a -6.1 -4.2 0.7 0 0 0 -1.5 -2.2 -2.1 3 4.4 4.2",
			"caroco_13 tronco_a -0.4 -4 -4 0 0 0 -2.6 -1.8 -1 5.2 3.6 2",
			"caroco_27 tronco_a 4.8 -5.63 -1.13 0 0 0 -0.41 -0.45 -0.41 0.82 0.9 0.82",
			"caroco_30 tronco_a 3.69 -7.67 -3.4 0 0 0 -0.6 -0.76 -0.6 1.21 1.52 1.21",
			"caroco_31 tronco_a 4.8 -4.94 -1.94 0 0 0 -0.56 -0.64 -0.56 1.12 1.27 1.12",
			"caroco_33 tronco_a 2.16 -6.02 3.4 0 0 0 -0.62 -0.7 -0.62 1.23 1.4 1.23",
			"caroco_35 tronco_a -1.98 -3.02 3.4 0 0 0 -0.73 -0.82 -0.73 1.46 1.65 1.46",
			"caroco_41 tronco_a -0.18 -4.88 -3.4 0 0 0 -0.58 -0.58 -0.58 1.16 1.17 1.16",
			"caroco_45 tronco_a -2.53 -6.9 -3.4 0 0 0 -0.9 -1.04 -0.9 1.79 2.08 1.79",
			"coxa_e quadril 3 0 0 1.2721 -0.4006 -0.0857 -1.9 -0.6 -1.6 3.8 7.6 3.8",
			"canela_e coxa_e 0 7 0.9 -1.0634 -0.6838 -1.0315 -1.4 -0.6 -2.5 3.8 7.4 3.4",
			"pe_e canela_e 0 6.8 -0.9 0.1174 -0.2249 1.0659 -1.7 -0.4 -4.2 3.4 1.6 5.4",
			"caroco_1 coxa_e 2.2 3.25 0.2 0 0 0 -0.6 -1.75 -1.2 1.2 3.5 2.4",
			"coxa_d quadril -3 0 0 -0.1887 -0.0511 0.1348 -2.2 -0.6 -2.2 3.6 7.6 4.8",
			"canela_d coxa_d 0 7 -0.9 1.2607 -0.2042 0.2504 -1.1 -0.6 -0.9 2.2 7.4 2.7",
			"pe_d canela_d 0 6.8 0.9 -1.1917 -0.27 -0.3831 -1.6 -0.2 -3.8 3.2 1.4 4.8",
			"caroco_14 quadril 5.3 0.6 2.9 0 0 0 -1.5 -1.8 -1.7 3 3.6 3.4",
			"caroco_23 quadril -5.4 -0.26 2.2 0 0 0 -0.36 -0.36 -0.36 0.72 0.71 0.72",
			"caroco_24 quadril -5.4 -0.6 0.42 0 0 0 -0.57 -0.72 -0.57 1.13 1.44 1.13",
			"caroco_37 quadril -5.4 -1.32 1.06 0 0 0 -0.47 -0.48 -0.47 0.94 0.95 0.94",
			"caroco_39 quadril 5.6 -0.19 -0.36 0 0 0 -0.82 -0.96 -0.82 1.63 1.92 1.63",
			"caroco_42 quadril 5.6 -0.97 -1.6 0 0 0 -0.48 -0.53 -0.48 0.96 1.06 0.96",
			"caroco_43 quadril -0.96 -0.72 -2.8 0 0 0 -0.83 -0.87 -0.83 1.67 1.75 1.67",
			"caroco_44 quadril 4.05 -0.38 3 0 0 0 -0.72 -0.71 -0.72 1.43 1.42 1.43"
	};

	private final ModelPart topo;
	private final Map<String, ModelPart> porNome = new HashMap<>();

	public ModeloDaCriatura(ModelPart topo) {
		this.topo = topo;
		// as linhas vêm na ordem da árvore (o pai antes do filho): cada parte se acha no pai
		this.porNome.put("-", topo);
		for (String linha : PARTES) {
			String[] c = linha.split(" ");
			this.porNome.put(c[0], this.porNome.get(c[1]).getChild(c[0]));
		}
		this.porNome.remove("-");
	}

	public static LayerDefinition criarCamada() {
		MeshDefinition malha = new MeshDefinition();
		Map<String, PartDefinition> definidas = new HashMap<>();
		definidas.put("-", malha.getRoot());
		for (String linha : PARTES) {
			String[] c = linha.split(" ");
			PartDefinition pai = definidas.get(c[1]);
			CubeListBuilder cubos = CubeListBuilder.create();
			if (c.length >= 14) {
				cubos.texOffs(0, 0).addBox(f(c[8]), f(c[9]), f(c[10]), f(c[11]), f(c[12]), f(c[13]));
			}
			definidas.put(c[0], pai.addOrReplaceChild(c[0], cubos,
					PartPose.offsetAndRotation(f(c[2]), f(c[3]), f(c[4]), f(c[5]), f(c[6]), f(c[7]))));
		}
		return LayerDefinition.create(malha, PELE_LARGURA, PELE_ALTURA);
	}

	private static float f(String s) {
		return Float.parseFloat(s);
	}

	@Override
	public ModelPart root() {
		return this.topo;
	}

	/** A parte pelo nome do contrato ({@link Ossos}), se existe neste modelo. */
	public Optional<ModelPart> parte(String nome) {
		return Optional.ofNullable(this.porNome.get(nome));
	}

	@Override
	public void setupAnim(CriaturaDoVirus criatura, float passo, float quantoPasso, float idade, float cabecaYaw, float cabecaPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		AplicaFenotipo.aplicar(this, criatura);
		AnimadorDaCriatura.animar(this, criatura, passo, quantoPasso, idade, cabecaYaw, cabecaPitch);
	}
}
