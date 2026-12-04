package com.devilsden.criaturas.client.novas.dragao;

import com.devilsden.criaturas.client.nether.PecasLigaveis;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoDragao;
import com.devilsden.criaturas.novas.dragao.DragaoDeformado;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * O MODELO DO DRAGÃO DEFORMADO (a frente {@code novo-dragao}, 04/12/2026; a especificação 08, seção 6.1): a malha da {@link CamadaDoDragao}
 * e a pose. O modelo é UM SÓ para todos os dragões: a cada quadro, o renderizador chama {@link #posar} (as partes zeradas pelo
 * {@link PecasLigaveis}, ligadas e mexidas só as deste indivíduo); o {@code setupAnim} do jogo fica vazio.
 * <p>
 * A animação é procedural (o tique e o {@code partialTick}): as batidas e o planar (a {@link AparenciaDoDragao#asa}, a MESMA conta do som da
 * asa); no MERGULHO, as asas fechadas para trás, o pescoço reto, a boca aberta na mordida e as garras à frente no arranhão; na SUBIDA, as
 * batidas sem parar; a cauda e o pescoço balançam devagar.
 */
public class ModeloDoDragao extends HierarchicalModel<DragaoDeformado> {
	private final ModelPart raiz;
	final PecasLigaveis pecas = new PecasLigaveis();

	public ModeloDoDragao(ModelPart raiz) {
		this.raiz = raiz;
		ModelPart corpo = raiz.getChild("corpo");
		this.pecas.registrar("corpo", corpo, 24, false);
		ModelPart p1 = corpo.getChild("pescoco_1");
		ModelPart p2 = p1.getChild("pescoco_2");
		ModelPart p3 = p2.getChild("pescoco_3");
		this.pecas.registrar("pescoco_1", p1, 24, false);
		this.pecas.registrar("pescoco_2", p2, 24, false);
		this.pecas.registrar("pescoco_3", p3, 24, false);
		ModelPart cabeca = p3.getChild("cabeca");
		this.pecas.registrar("cabeca", cabeca, 24, false);
		ModelPart mand = cabeca.getChild("mandibula");
		this.pecas.registrar("mandibula", mand, 24, false);
		this.pecas.registrar("dentes_baixo", mand.getChild("dentes_baixo"), 4, false);
		this.pecas.registrar("dentes_cima", cabeca.getChild("dentes_cima"), 4, false);
		this.pecas.registrar("chifre_e", cabeca.getChild("chifre_e"), 24, true);
		this.pecas.registrar("chifre_d", cabeca.getChild("chifre_d"), 24, true);
		// a 2ª cabeça: a cabeça, a mandíbula e os 2 dentes (2 cubos e 2 planos) ligam e desligam juntos
		ModelPart cabeca2 = p3.getChild("cabeca2");
		this.pecas.registrar("cabeca2", cabeca2, 2 * 24 + 2 * 4, true);
		this.pecas.registrar("mandibula2", cabeca2.getChild("mandibula2"), 0, false);
		for (int k = 0; k < 4; k++) {
			this.pecas.registrar("espinho_" + k, corpo.getChild("espinho_" + k), 24, true);
		}
		this.pecas.registrar("espinho_5", p1.getChild("espinho_5"), 24, true);
		ModelPart c1 = corpo.getChild("cauda_1");
		this.pecas.registrar("cauda_1", c1, 24, false);
		this.pecas.registrar("espinho_4", c1.getChild("espinho_4"), 24, true);
		// o resto da cauda (2 segmentos e a ponta) liga e desliga junto: o cotoco
		ModelPart c2 = c1.getChild("cauda_2");
		this.pecas.registrar("cauda_2", c2, 3 * 24, false);
		ModelPart c3 = c2.getChild("cauda_3");
		this.pecas.registrar("cauda_3", c3, 0, false);
		this.pecas.registrar("ponta", c3.getChild("ponta"), 0, false);
		for (String l : new String[] {"e", "d"}) {
			ModelPart asa = corpo.getChild("asa_" + l);
			ModelPart ante = asa.getChild("antebraco_" + l);
			this.pecas.registrar("asa_" + l, asa, 24, false);
			this.pecas.registrar("antebraco_" + l, ante, 24, false);
			for (String v : new String[] {"i", "f"}) {
				this.pecas.registrar("membrana_" + l + "_1_" + v, asa.getChild("membrana_" + l + "_1_" + v), 4, true);
				this.pecas.registrar("membrana_" + l + "_2_" + v, ante.getChild("membrana_" + l + "_2_" + v), 4, true);
				this.pecas.registrar("membrana_" + l + "_3_" + v, ante.getChild("membrana_" + l + "_3_" + v), 4, true);
			}
			ModelPart coxa = corpo.getChild("perna_" + l);
			ModelPart canela = coxa.getChild("canela_" + l);
			this.pecas.registrar("perna_" + l, coxa, 24, false);
			this.pecas.registrar("canela_" + l, canela, 24, false);
			this.pecas.registrar("garras_" + l, canela.getChild("garras_" + l), 4, false);
			this.pecas.registrar("costelas_" + l, corpo.getChild("costelas_" + l), 3 * 4, true);
		}
	}

	@Override
	public ModelPart root() {
		return this.raiz;
	}

	@Override
	public void setupAnim(DragaoDeformado d, float limbSwing, float limbSwingAmount, float idade, float giroDaCabeca, float pitchDaCabeca) {
		// a pose vem do posar (o renderizador chama antes do desenho)
	}

	/**
	 * A pose deste indivíduo neste quadro.
	 *
	 * @param a      a aparência (o UUID)
	 * @param fase   a fase do voo (ou a forçada pela foto)
	 * @param golpe  o golpe do mergulho
	 * @param t      o tique com o {@code partialTick}
	 * @param planar a foto pediu as asas paradas no planar
	 */
	public void posar(AparenciaDoDragao a, DragaoDeformado.Fase fase, DragaoDeformado.Golpe golpe, float t, boolean planar) {
		PecasLigaveis p = this.pecas;
		p.zerar();
		boolean mergulho = fase == DragaoDeformado.Fase.MERGULHO;

		// ---- o pescoço torto (no mergulho, reto para a frente: o torto fica pela metade)
		float reto = mergulho ? 0.5F : 1.0F;
		for (int i = 0; i < 3; i++) {
			ModelPart s = p.parte("pescoco_" + (i + 1));
			s.yRot += a.pescocoGiro(i) * reto + 0.04F * Mth.sin(t * 0.05F + i);
			s.zRot += a.pescocoTombo(i) * reto;
			if (mergulho) {
				// o pescoço esticado à frente
				s.xRot = i == 0 ? -0.1F : 0.05F;
			}
		}

		// ---- a boca: entreaberta e respirando; escancarada no mergulho da mordida
		float boca = 0.10F + 0.07F * (0.5F + 0.5F * Mth.sin(t * 0.09F));
		if (mergulho && golpe == DragaoDeformado.Golpe.MORDIDA) {
			boca = 0.75F;
		}
		p.parte("mandibula").xRot = boca;

		// ---- os chifres
		if (a.chifres() != AparenciaDoDragao.Chifres.NENHUM) {
			p.ligar("chifre_e", true);
			p.ligar("chifre_d", true);
			if (a.chifres() == AparenciaDoDragao.Chifres.UM_QUEBRADO) {
				ModelPart q = p.parte(a.chifreQuebradoADireita() ? "chifre_d" : "chifre_e");
				q.zScale = 0.35F;
				q.xRot += 0.4F;
			}
		}

		// ---- a 2ª cabeça, meio fundida (o lado, o giro de 25° para fora e a escala 0,7)
		if (a.duasCabecas()) {
			p.ligar("cabeca2", true);
			ModelPart c2 = p.parte("cabeca2");
			float lado = a.cabeca2ADireita() ? 1.0F : -1.0F;
			c2.x = 5.0F * lado;
			c2.z = -2.0F;
			c2.yRot = AparenciaDoDragao.CABECA2_GIRO * lado;
			c2.zRot = 0.2F * lado;
			c2.xScale = AparenciaDoDragao.CABECA2_ESCALA;
			c2.yScale = AparenciaDoDragao.CABECA2_ESCALA;
			c2.zScale = AparenciaDoDragao.CABECA2_ESCALA;
			// a boca dela abre fora do compasso da 1ª
			p.parte("mandibula2").xRot = mergulho && golpe == DragaoDeformado.Golpe.MORDIDA ? 0.6F
					: 0.12F + 0.12F * (0.5F + 0.5F * Mth.sin(t * 0.13F + 2.0F));
		}

		// ---- os espinhos, as costelas e a cauda
		for (int k = 0; k < AparenciaDoDragao.ESPINHOS; k++) {
			p.ligar("espinho_" + k, a.espinho(k));
		}
		if (a.costelas() != 0) {
			p.ligar(a.costelas() == 1 ? "costelas_e" : "costelas_d", true);
		}
		p.ligar("cauda_2", !a.cotoco());
		float onda = mergulho ? 0.03F : 0.12F;
		p.parte("cauda_1").yRot += onda * Mth.sin(t * 0.11F);
		p.parte("cauda_2").yRot += onda * Mth.sin(t * 0.11F - 0.8F);
		p.parte("cauda_3").yRot += onda * Mth.sin(t * 0.11F - 1.6F);
		if (mergulho) {
			p.parte("cauda_1").xRot = 0.05F;
		}

		// ---- as asas: os painéis de cada lado (a inteira, a rasgada, a furada) e a pose
		for (boolean esq : new boolean[] {true, false}) {
			String l = esq ? "e" : "d";
			AparenciaDoDragao.Asa asa = a.asa(esq);
			for (int i = 1; i <= 3; i++) {
				if (asa.aparece(i)) {
					p.ligar("membrana_" + l + "_" + i + "_" + (asa.furado(i) ? "f" : "i"), true);
				}
			}
			// o sinal: na asa da direita (o +x), o zRot negativo sobe a ponta (o y do modelo cresce para baixo)
			float s = esq ? 1.0F : -1.0F;
			ModelPart braco = p.parte("asa_" + l);
			ModelPart ante = p.parte("antebraco_" + l);
			if (mergulho) {
				// fechadas para trás, rentes ao corpo
				braco.yRot = s * 1.05F;
				braco.zRot = s * -0.25F;
				ante.yRot = s * 0.9F;
				ante.zRot = s * 0.2F;
			} else {
				float f = planar ? 0.0F : a.asa(t, fase);
				// o planar: as pontas um pouco para cima (o diedro) e um balanço lento
				braco.zRot = s * (0.10F + 0.75F * f) + s * 0.03F * Mth.sin(t * 0.07F);
				ante.zRot = s * (0.08F + 0.45F * a.asa(t - 2.0F, fase) * (planar ? 0.0F : 1.0F));
				braco.yRot = s * -0.05F;
			}
		}

		// ---- as pernas: penduradas para trás; à frente no arranhão; a atrofiada menor
		for (boolean esq : new boolean[] {true, false}) {
			String l = esq ? "e" : "d";
			ModelPart coxa = p.parte("perna_" + l);
			ModelPart canela = p.parte("canela_" + l);
			if (mergulho && golpe == DragaoDeformado.Golpe.ARRANHAO) {
				coxa.xRot = -0.7F;
				canela.xRot = -0.3F;
			} else {
				coxa.xRot += 0.05F * Mth.sin(t * 0.06F + (esq ? 0.0F : 1.3F));
			}
			if (a.pernaAtrofiada() == (esq ? 1 : 2)) {
				coxa.xScale = AparenciaDoDragao.PERNA_ATROFIADA;
				coxa.yScale = AparenciaDoDragao.PERNA_ATROFIADA;
				coxa.zScale = AparenciaDoDragao.PERNA_ATROFIADA;
				coxa.xRot += 0.4F;
			}
		}
	}

	/** Os vértices das partes ligadas agora (a conta, pelas peças). */
	public int vertices() {
		return this.pecas.vertices();
	}
}
