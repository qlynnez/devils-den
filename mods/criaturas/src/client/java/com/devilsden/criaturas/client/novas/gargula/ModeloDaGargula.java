package com.devilsden.criaturas.client.novas.gargula;

import static com.devilsden.criaturas.novas.aparencia.PoseDaGargula.*;

import com.devilsden.criaturas.client.nether.PecasLigaveis;
import com.devilsden.criaturas.novas.aparencia.AparenciaDaGargula;
import com.devilsden.criaturas.novas.gargula.Gargula;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * O MODELO DA GÁRGULA (as criaturas novas, 04/12/2026; a especificação 08, seção 6.2): a malha da {@link CamadaDaGargula}, um só para todas as
 * gárgulas. A cada quadro o {@link RenderizadorDaGargula} escolhe a pose (a conta pura {@code PoseDaGargula}, já suavizada) e as partes do
 * indivíduo ({@link #preparar}); o {@link #setupAnim} só aplica. As partes que ligam e desligam vão pelo {@link PecasLigaveis}: o
 * {@code zerar} a cada quadro volta tudo ao padrão (nada que uma gárgula ligou passa para a próxima).
 */
public class ModeloDaGargula extends HierarchicalModel<Gargula> {
	private final ModelPart raiz;
	final ModelPart corpo, cabeca, mandibula, bracoE, antebracoE, bracoD, antebracoD, coxaE, canelaE, coxaD, canelaD, asaE, asaE2, asaD,
			asaD2, cauda1, cauda2;
	final ModelPart[] chifreE = new ModelPart[3];
	final ModelPart[] chifreD = new ModelPart[3];
	final PecasLigaveis pecas = new PecasLigaveis();

	private float[] pose;
	private AparenciaDaGargula aparencia;
	private boolean longe;
	private boolean voando;

	public ModeloDaGargula(ModelPart raiz) {
		this.raiz = raiz;
		this.corpo = raiz.getChild("corpo");
		this.cabeca = this.corpo.getChild("cabeca");
		this.mandibula = this.cabeca.getChild("mandibula");
		this.bracoE = this.corpo.getChild("braco_e");
		this.antebracoE = this.bracoE.getChild("antebraco_e");
		this.bracoD = this.corpo.getChild("braco_d");
		this.antebracoD = this.bracoD.getChild("antebraco_d");
		this.coxaE = raiz.getChild("coxa_e");
		this.canelaE = this.coxaE.getChild("canela_e");
		this.coxaD = raiz.getChild("coxa_d");
		this.canelaD = this.coxaD.getChild("canela_d");
		this.asaE = this.corpo.getChild("asa_e");
		this.asaE2 = this.asaE.getChild("asa_e_2");
		this.asaD = this.corpo.getChild("asa_d");
		this.asaD2 = this.asaD.getChild("asa_d_2");
		this.cauda1 = this.corpo.getChild("cauda_1");
		this.cauda2 = this.cauda1.getChild("cauda_2");
		this.chifreE[0] = this.cabeca.getChild("chifre_e_1");
		this.chifreE[1] = this.chifreE[0].getChild("chifre_e_2");
		this.chifreE[2] = this.chifreE[1].getChild("chifre_e_3");
		this.chifreD[0] = this.cabeca.getChild("chifre_d_1");
		this.chifreD[1] = this.chifreD[0].getChild("chifre_d_2");
		this.chifreD[2] = this.chifreD[1].getChild("chifre_d_3");
		// as fixas (contam sempre) e as opcionais (desligadas a cada quadro)
		for (ModelPart p : new ModelPart[] {this.corpo, this.cabeca, this.mandibula, this.bracoE, this.antebracoE, this.bracoD, this.antebracoD,
				this.coxaE, this.canelaE, this.coxaD, this.canelaD}) {
			this.pecas.registrar(nome(p), p, 24, false);
		}
		// os planos com as costas (a CamadaDaGargula.costas, 04/12/2026): 8 vértices, a frente e a cópia virada
		// os planos com as costas (a CamadaDaGargula.costas, 04/12/2026): 8 vértices, a frente e a cópia virada
		this.pecas.registrar("garra_e", this.antebracoE.getChild("garra_e"), 8, false);
		this.pecas.registrar("garra_d", this.antebracoD.getChild("garra_d"), 8, false);
		this.pecas.registrar("focinho_comprido", this.cabeca.getChild("focinho_comprido"), 24, true);
		this.pecas.registrar("focinho_achatado", this.cabeca.getChild("focinho_achatado"), 24, true);
		for (String f : AparenciaDaGargula.NOMES_DAS_FACES) {
			this.pecas.registrar("face_" + f, this.cabeca.getChild("face_" + f), 4, true);
		}
		for (int i = 0; i < 3; i++) {
			this.pecas.registrar("chifre_e_" + (i + 1), this.chifreE[i], 24, true);
			this.pecas.registrar("chifre_d_" + (i + 1), this.chifreD[i], 24, true);
		}
		this.pecas.registrar("orelha_e", this.cabeca.getChild("orelha_e"), 8, true);
		this.pecas.registrar("orelha_d", this.cabeca.getChild("orelha_d"), 8, true);
		this.pecas.registrar("barba", this.mandibula.getChild("barba"), 8, true);
		this.pecas.registrar("lingua", this.mandibula.getChild("lingua"), 8, true);
		this.pecas.registrar("asa_e", this.asaE, 24, true);
		this.pecas.registrar("membrana_e_1", this.asaE.getChild("membrana_e_1"), 8, true);
		this.pecas.registrar("asa_e_2", this.asaE2, 24, true);
		this.pecas.registrar("membrana_e_2", this.asaE2.getChild("membrana_e_2"), 8, true);
		this.pecas.registrar("asa_d", this.asaD, 24, true);
		this.pecas.registrar("membrana_d_1", this.asaD.getChild("membrana_d_1"), 8, true);
		this.pecas.registrar("asa_d_2", this.asaD2, 24, true);
		this.pecas.registrar("membrana_d_2", this.asaD2.getChild("membrana_d_2"), 8, true);
		this.pecas.registrar("cauda_1", this.cauda1, 24, true);
		this.pecas.registrar("cauda_2", this.cauda2, 24, true);
	}

	private String nome(ModelPart p) {
		if (p == this.corpo) {
			return "corpo";
		}
		if (p == this.cabeca) {
			return "cabeca";
		}
		if (p == this.mandibula) {
			return "mandibula";
		}
		if (p == this.bracoE) {
			return "braco_e";
		}
		if (p == this.antebracoE) {
			return "antebraco_e";
		}
		if (p == this.bracoD) {
			return "braco_d";
		}
		if (p == this.antebracoD) {
			return "antebraco_d";
		}
		if (p == this.coxaE) {
			return "coxa_e";
		}
		if (p == this.canelaE) {
			return "canela_e";
		}
		if (p == this.coxaD) {
			return "coxa_d";
		}
		return "canela_d";
	}

	@Override
	public ModelPart root() {
		return this.raiz;
	}

	/** O que o renderizador escolheu para este quadro: a pose (já suavizada), a aparência, o corte de longe e o voo (as asas sempre abertas). */
	void preparar(float[] pose, AparenciaDaGargula a, boolean longe, boolean voando) {
		this.pose = pose;
		this.aparencia = a;
		this.longe = longe;
		this.voando = voando;
	}

	@Override
	public void setupAnim(Gargula g, float passo, float amplitude, float idade, float giro, float inclinacao) {
		if (this.pose == null || this.aparencia == null) {
			return;
		}
		float[] p = this.pose;
		AparenciaDaGargula a = this.aparencia;
		this.pecas.zerar();
		// o quadril desce e o corpo recua (os pés no bloco)
		this.corpo.y += p[DESCE];
		this.corpo.z += p[RECUO];
		this.coxaE.y += p[DESCE];
		this.coxaE.z += p[RECUO];
		this.coxaD.y += p[DESCE];
		this.coxaD.z += p[RECUO];
		this.corpo.xRot = p[CORPO_X];
		this.corpo.zRot = p[CORPO_Z];
		this.cabeca.xRot = p[CABECA_X];
		this.cabeca.yRot = p[CABECA_Y];
		this.cabeca.zRot = p[CABECA_Z];
		this.mandibula.xRot = p[MANDIBULA_X];
		this.bracoE.xRot = p[BRACO_E_X];
		this.bracoE.zRot = p[BRACO_E_Z];
		this.antebracoE.xRot = p[ANTEBRACO_E_X];
		this.bracoD.xRot = p[BRACO_D_X];
		this.bracoD.zRot = p[BRACO_D_Z];
		this.antebracoD.xRot = p[ANTEBRACO_D_X];
		this.coxaE.xRot = p[COXA_E_X];
		this.coxaE.zRot = p[COXA_E_Z];
		this.canelaE.xRot = p[CANELA_E_X];
		this.coxaD.xRot = p[COXA_D_X];
		this.coxaD.zRot = p[COXA_D_Z];
		this.canelaD.xRot = p[CANELA_D_X];

		// o rosto: um focinho, uma face (a face, as garras, a língua e a barba desligam de longe: o corte da 6.2)
		this.pecas.ligar(a.focinhoComprido() ? "focinho_comprido" : "focinho_achatado", true);
		this.pecas.ligar("face_" + AparenciaDaGargula.NOMES_DAS_FACES.get(a.face()), !this.longe);
		this.pecas.ligar("garra_e", !this.longe);
		this.pecas.ligar("garra_d", !this.longe);
		this.pecas.ligar("barba", a.barba() && !this.longe);
		this.pecas.ligar("lingua", a.lingua() && !this.longe);
		this.pecas.ligar("orelha_e", a.orelhas());
		this.pecas.ligar("orelha_d", a.orelhas());

		// os chifres
		chifres(true, a);
		chifres(false, a);

		// as asas
		asa(true, a, p);
		asa(false, a, p);

		// a cauda
		int seg = a.segmentosDaCauda();
		this.pecas.ligar("cauda_1", seg >= 1);
		this.pecas.ligar("cauda_2", seg >= 2);
		this.cauda1.xRot = p[CAUDA_X];
		this.cauda1.yRot = p[CAUDA_Y];
		this.cauda2.xRot = p[CAUDA2_X];
		if (seg == 1) {
			this.cauda1.zScale = 0.55F;
		}
	}

	private void chifres(boolean esquerdo, AparenciaDaGargula a) {
		int n = a.segmentosDoChifre(esquerdo);
		ModelPart[] c = esquerdo ? this.chifreE : this.chifreD;
		String lado = esquerdo ? "e" : "d";
		float s = esquerdo ? 1F : -1F;
		for (int i = 0; i < 3; i++) {
			this.pecas.ligar("chifre_" + lado + "_" + (i + 1), i < n);
		}
		if (n == 0) {
			return;
		}
		switch (a.chifres()) {
			case AparenciaDaGargula.CHIFRES_CURTOS -> {
				// curtos e retos: para cima e um pouco para fora
				c[0].xRot = -0.10F;
				c[0].zRot = s * 0.30F;
			}
			case AparenciaDaGargula.CHIFRES_DE_BODE -> {
				// de bode em espiral: para trás, para fora e enrolando para baixo
				c[0].xRot = -0.55F;
				c[0].zRot = s * 0.50F;
				c[1].xRot = -0.85F;
				c[1].yRot = s * 0.35F;
				c[2].xRot = -1.05F;
				c[2].zRot = s * 0.40F;
			}
			default -> {
				// curvos para trás (e o lado bom do quebrado)
				c[0].xRot = -0.45F;
				c[0].zRot = s * 0.25F;
				c[1].xRot = -0.70F;
			}
		}
		if (a.chifres() == AparenciaDaGargula.CHIFRE_QUEBRADO && n == 1) {
			// o quebrado: o toco curto e torto
			c[0].yScale = 0.55F;
			c[0].xRot = -0.35F;
			c[0].zRot = s * 0.45F;
		}
	}

	private void asa(boolean esquerda, AparenciaDaGargula a, float[] p) {
		String lado = esquerda ? "e" : "d";
		int b = esquerda ? ASA_E_X : ASA_D_X;
		ModelPart osso = esquerda ? this.asaE : this.asaD;
		ModelPart ponta = esquerda ? this.asaE2 : this.asaD2;
		this.pecas.ligar("asa_" + lado, true);
		osso.xRot = p[b];
		osso.yRot = p[b + 1];
		osso.zRot = p[b + 2];
		if (a.asaQuebrada(esquerda)) {
			// o toco: o osso curto, sem a ponta e sem as membranas
			osso.xScale = 0.45F;
			return;
		}
		this.pecas.ligar("membrana_" + lado + "_1", true);
		this.pecas.ligar("asa_" + lado + "_2", true);
		this.pecas.ligar("membrana_" + lado + "_2", true);
		ponta.yRot = p[b + 3];
		ponta.zRot = p[b + 4];
	}

	/** Os vértices das partes ligadas agora (a conta: 24 por cubo, 4 por plano, 8 pelo plano com as costas). */
	int vertices() {
		return this.pecas.vertices();
	}
}
