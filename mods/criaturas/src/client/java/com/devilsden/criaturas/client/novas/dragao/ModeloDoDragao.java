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
 * asa); no MERGULHO, as asas varridas para trás com as pontas para cima, a boca escancarada e as pernas recolhidas na mordida, a boca
 * fechada e as pernas esticadas à frente no arranhão; na SUBIDA, as batidas sem parar. Desde a revisão de 04/12/2026 (a crítica 4), a
 * deformação contínua: o pescoço em S, os chifres curvos, a 2ª cabeça fundida, os espinhos desiguais, a cauda curva e as asas desiguais.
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
		for (String l : new String[] {"e", "d"}) {
			ModelPart chifre = cabeca.getChild("chifre_" + l);
			this.pecas.registrar("chifre_" + l, chifre, 24, true);
			this.pecas.registrar("chifre_" + l + "_ponta", chifre.getChild("chifre_" + l + "_ponta"), 24, true);
		}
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
		boolean mordida = mergulho && golpe == DragaoDeformado.Golpe.MORDIDA;
		boolean arranhao = mergulho && golpe == DragaoDeformado.Golpe.ARRANHAO;

		// ---- o pescoço (a revisão de 04/12/2026, a crítica 4): no voo, um S de abutre (sobe do peito e a cabeça pende para a frente e para
		// baixo), nada da vara reta; o torto INTEIRO no voo e no mergulho (antes, a metade no mergulho)
		float[] curva = mergulho ? (arranhao ? new float[] {-0.85F, 0.25F, 0.35F} : new float[] {-0.25F, 0.10F, 0.15F})
				: new float[] {-0.80F, 0.40F, 0.60F};
		float torto = mergulho ? 0.8F : 1.0F;
		for (int i = 0; i < 3; i++) {
			ModelPart s = p.parte("pescoco_" + (i + 1));
			s.xRot = curva[i] + 0.04F * Mth.sin(t * 0.05F + i);
			s.yRot += a.pescocoGiro(i) * torto + 0.04F * Mth.sin(t * 0.05F + i);
			s.zRot += a.pescocoTombo(i) * torto;
		}

		// ---- a boca: entreaberta e respirando; ESCANCARADA na mordida (a cabeça sobe e a mandíbula cai: a crítica 5); fechada no arranhão
		float torta = a.mandibulaTorta();
		ModelPart cabeca = p.parte("cabeca");
		ModelPart mand = p.parte("mandibula");
		float boca = 0.10F + 0.07F * (0.5F + 0.5F * Mth.sin(t * 0.09F));
		if (mordida) {
			boca = 1.15F;
			cabeca.xRot = -0.40F;
		} else if (arranhao) {
			boca = 0.06F;
		}
		mand.xRot = boca;
		mand.zRot = torta;
		cabeca.zRot = -0.5F * torta;

		// ---- os chifres curvos (a base e a ponta); o quebrado é um toco sem a ponta
		if (a.chifres() != AparenciaDoDragao.Chifres.NENHUM) {
			for (String l : new String[] {"e", "d"}) {
				p.ligar("chifre_" + l, true);
				p.ligar("chifre_" + l + "_ponta", true);
			}
			if (a.chifres() == AparenciaDoDragao.Chifres.UM_QUEBRADO) {
				String l = a.chifreQuebradoADireita() ? "d" : "e";
				ModelPart q = p.parte("chifre_" + l);
				q.zScale = 0.45F;
				q.xRot += 0.35F;
				p.ligar("chifre_" + l + "_ponta", false);
			}
		}

		// ---- a 2ª cabeça, FUNDIDA na 1ª (a crítica 4): as duas se sobrepõem e dividem o crânio; a 1ª cede para o outro lado
		if (a.duasCabecas()) {
			p.ligar("cabeca2", true);
			ModelPart c2 = p.parte("cabeca2");
			float lado = a.cabeca2ADireita() ? 1.0F : -1.0F;
			cabeca.x = -1.2F * lado;
			cabeca.yRot = -0.12F * lado;
			cabeca.zRot += -0.15F * lado;
			c2.x = 2.0F * lado;
			c2.y = -0.6F;
			c2.z = -0.8F;
			c2.yRot = 0.30F * lado;
			c2.zRot = 0.45F * lado;
			c2.xRot = mordida ? -0.25F : 0.12F;
			c2.xScale = AparenciaDoDragao.CABECA2_ESCALA;
			c2.yScale = AparenciaDoDragao.CABECA2_ESCALA;
			c2.zScale = AparenciaDoDragao.CABECA2_ESCALA;
			// a boca dela abre fora do compasso da 1ª
			p.parte("mandibula2").xRot = mordida ? 0.95F : 0.12F + 0.14F * (0.5F + 0.5F * Mth.sin(t * 0.13F + 2.0F));
		}

		// ---- os espinhos: desiguais e tortos (a altura e o tombo pela semente), nada da fileira regular
		for (int k = 0; k < AparenciaDoDragao.ESPINHOS; k++) {
			p.ligar("espinho_" + k, a.espinho(k));
			ModelPart e = p.parte("espinho_" + k);
			e.yScale = a.espinhoAltura(k);
			e.zRot = a.espinhoTombo(k);
			e.xRot += 0.25F * a.espinhoTombo(5 - k);
		}

		// ---- as costelas e a cauda: a cauda pende e faz a curva de lado do indivíduo
		if (a.costelas() != 0) {
			p.ligar(a.costelas() == 1 ? "costelas_e" : "costelas_d", true);
		}
		p.ligar("cauda_2", !a.cotoco());
		float onda = mergulho ? 0.03F : 0.12F;
		float lateral = a.caudaCurva();
		String[] cauda = {"cauda_1", "cauda_2", "cauda_3"};
		float[] pende = mergulho ? new float[] {0.05F, 0.05F, 0.05F} : new float[] {0.12F, 0.18F, 0.22F};
		for (int i = 0; i < 3; i++) {
			ModelPart c = p.parte(cauda[i]);
			c.yRot += lateral + onda * Mth.sin(t * 0.11F - 0.8F * i);
			c.xRot = pende[i];
		}

		// ---- as asas: os painéis de cada lado (a inteira, a rasgada, a furada), a assimetria e a pose
		boolean curtaE = a.asaCurtaAEsquerda();
		for (boolean esq : new boolean[] {true, false}) {
			String l = esq ? "e" : "d";
			AparenciaDoDragao.Asa asa = a.asa(esq);
			for (int i = 1; i <= 3; i++) {
				if (asa.aparece(i)) {
					p.ligar("membrana_" + l + "_" + i + "_" + (asa.furado(i) ? "f" : "i"), true);
				}
			}
			// a rasgada (a crítica 3): o painel do braço encurtado, o do meio em farrapo; de longe se vê a asa curta e franjada
			if (asa == AparenciaDoDragao.Asa.RASGADA) {
				p.parte("membrana_" + l + "_1_i").zScale = 0.72F;
				p.parte("membrana_" + l + "_2_f").zScale = 0.55F;
			}
			// o sinal: na asa da direita (o +x), o zRot negativo sobe a ponta (o y do modelo cresce para baixo)
			float s = esq ? 1.0F : -1.0F;
			ModelPart braco = p.parte("asa_" + l);
			ModelPart ante = p.parte("antebraco_" + l);
			boolean curta = esq == curtaE;
			if (curta) {
				float k = a.asaCurta();
				braco.xScale = k;
				braco.yScale = k;
				braco.zScale = k;
			}
			float caida = curta ? a.asaCaida() : 0F;
			if (mergulho) {
				// o mergulho de ave de rapina: as asas varridas para trás com as pontas para cima (o V), nada da pipa fechada
				braco.yRot = s * 0.85F;
				braco.zRot = s * (0.45F - caida);
				ante.yRot = s * 0.70F;
				ante.zRot = s * -0.30F;
			} else {
				float f = planar ? 0.0F : a.asa(t, fase);
				// o planar: as pontas um pouco para cima (o diedro), o antebraço caído e um balanço lento; a curta pende mais
				braco.zRot = s * (0.10F + 0.75F * f - caida) + s * 0.03F * Mth.sin(t * 0.07F);
				ante.zRot = s * (-0.10F + 0.45F * a.asa(t - 2.0F, fase) * (planar ? 0.0F : 1.0F) - (asa == AparenciaDoDragao.Asa.RASGADA ? 0.2F : 0F));
				braco.yRot = s * -0.05F;
			}
		}

		// ---- as pernas: penduradas para trás; na mordida, recolhidas; no arranhão, ESTICADAS à frente do peito com as garras abertas (a
		// crítica 5); a atrofiada menor
		for (boolean esq : new boolean[] {true, false}) {
			String l = esq ? "e" : "d";
			float s = esq ? 1.0F : -1.0F;
			ModelPart coxa = p.parte("perna_" + l);
			ModelPart canela = p.parte("canela_" + l);
			if (arranhao) {
				// para baixo e para a frente (a 55° da vertical), abertas: rente à barriga elas sumiam de lado (a foto da revisão)
				coxa.xRot = -0.95F;
				coxa.zRot = s * 0.35F;
				canela.xRot = -0.55F;
			} else if (mordida) {
				coxa.xRot = 1.45F;
				canela.xRot = 0.7F;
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
