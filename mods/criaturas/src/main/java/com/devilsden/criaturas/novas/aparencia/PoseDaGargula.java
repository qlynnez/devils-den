package com.devilsden.criaturas.novas.aparencia;

import java.util.List;

/**
 * A POSE DA GÁRGULA (as criaturas novas, 04/12/2026; a especificação 08, seções 3.2 e 6.2): a conta pura dos ângulos de cada parte do modelo,
 * sem classe do cliente, para o renderizador aplicar e para o {@code PoseDaGargulaTest} conferir "os pés sempre no bloco" ("nada
 * flutuando") sem abrir o jogo.
 * <p>
 * A pose é um vetor de {@link #CANAIS} números: os ângulos (em radianos, os do {@code ModelPart}: o {@code xRot}, o {@code yRot} e o
 * {@code zRot}, aplicados na ordem do jogo, Z·Y·X) de cada parte, mais o {@link #DESCE} (quanto o quadril desce, em unidades do modelo) e o
 * {@link #RECUO} (quanto o corpo inteiro vai para trás, para os apoios caberem dentro do bloco). A geometria (os pivôs e as caixas) é a mesma
 * da {@code CamadaDaGargula} do cliente: o modelo de pé tem os pés no y 24 (o chão do bloco) e o quadril no y 13.
 * <ul>
 * <li>as 4 POSES DE PEDRA (a 6.2): de quatro na beirada (as mãos e os pés no bloco), de cócoras com as mãos nos joelhos, debruçada para a rua
 * com a boca aberta (as mãos agarradas à beirada), de pé com as asas fechadas. O {@link #apoiar} desce o quadril até a sola mais baixa
 * encostar no y 24 e centra os apoios no bloco, sem passar da beirada da frente (−7,5);</li>
 * <li>a pose VIVA: agachada (vigiando), andando, voando (o corpo deitado, as asas abertas batendo), o golpe (os braços), a cabeça que segue o
 * alvo; as asas em repouso seguem o traço (abertas, capa, quebrada);</li>
 * <li>a troca da pedra para a viva (o acordar e o petrificar, 30 tiques) é a mistura ({@link #misturar}) suavizada no renderizador.</li>
 * </ul>
 */
public final class PoseDaGargula {
	// ---------------------------------------------------------------- os canais
	public static final int CORPO_X = 0, CORPO_Z = 1, CABECA_X = 2, CABECA_Y = 3, CABECA_Z = 4, MANDIBULA_X = 5;
	public static final int BRACO_E_X = 6, BRACO_E_Z = 7, ANTEBRACO_E_X = 8, BRACO_D_X = 9, BRACO_D_Z = 10, ANTEBRACO_D_X = 11;
	public static final int COXA_E_X = 12, COXA_E_Z = 13, CANELA_E_X = 14, COXA_D_X = 15, COXA_D_Z = 16, CANELA_D_X = 17;
	public static final int ASA_E_X = 18, ASA_E_Y = 19, ASA_E_Z = 20, ASA2_E_Y = 21, ASA2_E_Z = 22;
	public static final int ASA_D_X = 23, ASA_D_Y = 24, ASA_D_Z = 25, ASA2_D_Y = 26, ASA2_D_Z = 27;
	public static final int CAUDA_X = 28, CAUDA_Y = 29, CAUDA2_X = 30, DESCE = 31, RECUO = 32;
	public static final int CANAIS = 33;

	public static final int POSES_DE_PEDRA = 4;
	public static final List<String> NOMES_DAS_POSES = List.of("de quatro na beirada", "de cócoras com as mãos nos joelhos",
			"debruçada para a rua com a boca aberta", "de pé com as asas fechadas");

	// ---------------------------------------------------------------- a geometria (a mesma da CamadaDaGargula)
	/** O chão do bloco no modelo (o y cresce para baixo). */
	public static final float CHAO = 24F;
	/** O quadril (o pivô do corpo e das coxas) com a gárgula de pé. */
	public static final float QUADRIL = 13F;
	public static final float PERNA_X = 2F;
	public static final float COXA = 5F;
	public static final float CANELA = 6F;
	public static final float OMBRO_X = 5F;
	public static final float OMBRO_Y = -9F;
	public static final float BRACO = 6F;
	public static final float ANTEBRACO = 8F;
	/** A beirada da frente do bloco no modelo (o −z é a frente): os apoios não passam dela. */
	public static final float BEIRADA = -7.5F;
	/** A mão conta como apoio se a sola dela fica a menos disto do chão. */
	static final float MAO_NO_CHAO = 1.0F;

	private PoseDaGargula() {
	}

	// ---------------------------------------------------------------- as poses de pedra

	/** A pose de pedra do indivíduo (a pose dele, o giro da cabeça, as asas do traço), já apoiada no bloco. */
	public static float[] pedra(AparenciaDaGargula a) {
		float[] p = new float[CANAIS];
		float g = a.giroDaCabeca();
		switch (a.pose()) {
			case 0 -> {
				// de quatro na beirada: o corpo quase deitado, as mãos na beirada, a cabeça erguida olhando a rua
				corpo(p, 1.15F, 0F);
				pernas(p, -1.25F, 1.35F, -0.10F);
				bracos(p, 1.15F, -1.05F, 0.80F, -0.10F, 0F);
				cabeca(p, 1.15F, 0.15F, g, 0F);
				p[MANDIBULA_X] = 0.12F;
			}
			case 1 -> {
				// de cócoras, as mãos nos joelhos, a cabeça baixa vigiando
				corpo(p, 0.45F, 0F);
				pernas(p, -1.40F, 1.75F, -0.25F);
				bracos(p, 0.45F, -0.50F, -0.55F, -0.15F, 0F);
				cabeca(p, 0.45F, -0.35F, g, 0.08F * Math.signum(g));
				p[MANDIBULA_X] = 0.08F;
			}
			case 2 -> {
				// debruçada para a rua: o corpo inclinado para fora, as mãos agarradas à beirada, a cabeça para baixo, a boca aberta
				corpo(p, 1.00F, 0.06F * Math.signum(g));
				pernas(p, -1.10F, 1.30F, -0.15F);
				bracos(p, 1.00F, -0.60F, 0.90F, -0.20F, 0F);
				cabeca(p, 1.00F, -0.55F, g * 0.6F, 0F);
				p[MANDIBULA_X] = 0.65F;
			}
			default -> {
				// de pé, as asas fechadas como capa, a cabeça um pouco baixa
				corpo(p, 0.15F, 0F);
				pernas(p, -0.25F, 0.45F, -0.06F);
				bracos(p, 0.15F, 0.00F, -0.35F, -0.12F, 0F);
				cabeca(p, 0.15F, -0.25F, g, 0F);
				p[MANDIBULA_X] = 0.05F;
			}
		}
		asasEmRepouso(p, a, a.pose() == 3);
		cauda(p, -0.55F, a.giroDaCabeca() * -0.8F, -0.45F);
		apoiar(p);
		return p;
	}

	// ---------------------------------------------------------------- a pose viva

	/**
	 * A pose viva: {@code t} é a idade (tiques e a fração), {@code passo} e {@code amplitude} são os do andar do jogo ({@code limbSwing},
	 * {@code limbSwingAmount}), {@code voando} é o corpo fora do chão, {@code golpe} é o {@code attackAnim} (0 a 1), e a cabeça segue o alvo
	 * ({@code giro} e {@code inclinacao}, em radianos, já relativos ao corpo).
	 */
	public static float[] viva(AparenciaDaGargula a, float t, float passo, float amplitude, boolean voando, float golpe, float giro,
			float inclinacao) {
		float[] p = new float[CANAIS];
		float arco = (float) Math.sin(golpe * Math.PI);
		if (voando) {
			// o corpo deitado, as pernas para trás, os braços à frente com as garras, as asas abertas batendo devagar (o planar)
			corpo(p, 1.30F, 0F);
			pernas(p, 0.45F, 0.55F, -0.12F);
			bracos(p, 1.30F, -1.30F - 0.8F * arco, -0.35F, -0.22F, 0F);
			cabeca(p, 1.30F, inclinacao * 0.5F, giro * 0.5F, 0F);
			float batida = (float) Math.sin(t * 0.32F);
			for (int lado = 0; lado < 2; lado++) {
				float s = lado == 0 ? 1F : -1F;
				int b = lado == 0 ? ASA_E_X : ASA_D_X;
				if (a.asaQuebrada(lado == 0)) {
					p[b] = 0F;
					p[b + 1] = s * -0.3F;
					p[b + 2] = s * (0.9F + 0.15F * batida);
					continue;
				}
				p[b] = 0F;
				p[b + 1] = s * -0.10F;
				p[b + 2] = s * (-0.10F - 0.40F * batida);
				p[b + 3] = 0F;
				p[b + 4] = s * (0.20F + 0.30F * batida);
			}
			cauda(p, 0.10F, (float) Math.sin(t * 0.2F) * 0.15F, -0.10F);
			p[MANDIBULA_X] = 0.20F + 0.50F * arco;
			p[DESCE] = 2.0F;
			p[RECUO] = 2.0F;
			return p;
		}
		// no chão: agachada, vigiando; o andar balança as pernas e os braços
		corpo(p, 0.55F, 0F);
		float bal = (float) Math.cos(passo * 0.6662F) * 0.9F * amplitude;
		p[COXA_E_X] = -1.20F + bal;
		p[COXA_D_X] = -1.20F - bal;
		p[COXA_E_Z] = -0.15F;
		p[COXA_D_Z] = 0.15F;
		p[CANELA_E_X] = 1.50F - Math.max(0F, bal) * 0.6F;
		p[CANELA_D_X] = 1.50F - Math.max(0F, -bal) * 0.6F;
		bracos(p, 0.55F, -0.45F, -0.55F, -0.15F, bal * 0.8F);
		p[BRACO_E_X] -= 1.1F * arco;
		p[BRACO_D_X] -= 1.3F * (float) Math.sin(Math.min(1F, golpe * 1.2F) * Math.PI);
		cabeca(p, 0.55F, inclinacao, giro, 0F);
		p[MANDIBULA_X] = 0.10F + 0.06F * (float) Math.sin(t * 0.09F) + 0.60F * arco;
		asasEmRepouso(p, a, false);
		// as asas respiram devagar, acordadas
		float resp = 0.05F * (float) Math.sin(t * 0.07F);
		p[ASA_E_Z] += resp;
		p[ASA_D_Z] -= resp;
		cauda(p, -0.35F, (float) Math.sin(t * 0.11F) * 0.25F, -0.35F);
		apoiar(p);
		return p;
	}

	// ---------------------------------------------------------------- as partes

	static void corpo(float[] p, float inclinacao, float lado) {
		p[CORPO_X] = inclinacao;
		p[CORPO_Z] = lado;
	}

	/** As pernas iguais: a coxa (o ângulo dela no mundo), a canela (relativa à coxa) e o abrir das pernas. */
	static void pernas(float[] p, float coxa, float canela, float abrir) {
		p[COXA_E_X] = coxa;
		p[COXA_D_X] = coxa;
		p[CANELA_E_X] = canela;
		p[CANELA_D_X] = canela;
		p[COXA_E_Z] = abrir;
		p[COXA_D_Z] = -abrir;
	}

	/**
	 * Os braços pelo ângulo do braço NO MUNDO (o do corpo descontado: {@code corpoX}), o antebraço relativo ao braço, o abrir e o balanço (um
	 * para a frente, o outro para trás).
	 */
	static void bracos(float[] p, float corpoX, float bracoNoMundo, float antebraco, float abrir, float balanco) {
		p[BRACO_E_X] = bracoNoMundo - corpoX + balanco;
		p[BRACO_D_X] = bracoNoMundo - corpoX - balanco;
		p[ANTEBRACO_E_X] = antebraco;
		p[ANTEBRACO_D_X] = antebraco;
		p[BRACO_E_Z] = abrir;
		p[BRACO_D_Z] = -abrir;
	}

	/** A cabeça pelo olhar NO MUNDO (0: para a frente, na horizontal; negativo: para cima), o giro e a inclinação de lado. */
	static void cabeca(float[] p, float corpoX, float olharNoMundo, float giro, float lado) {
		p[CABECA_X] = olharNoMundo - corpoX;
		p[CABECA_Y] = giro;
		p[CABECA_Z] = lado;
	}

	/** A cauda pelo ângulo NO MUNDO (negativo: para baixo), o balanço de lado e a ponta (relativa). */
	static void cauda(float[] p, float noMundo, float lado, float ponta) {
		p[CAUDA_X] = noMundo - p[CORPO_X];
		p[CAUDA_Y] = lado;
		p[CAUDA2_X] = ponta;
	}

	/** As asas em repouso pelo traço (abertas, capa, quebrada); {@code capa} força a capa (a pose de pé). */
	static void asasEmRepouso(float[] p, AparenciaDaGargula a, boolean capa) {
		int tipo = capa ? AparenciaDaGargula.ASAS_CAPA : a.asas();
		for (int lado = 0; lado < 2; lado++) {
			boolean esquerda = lado == 0;
			float s = esquerda ? 1F : -1F;
			int b = esquerda ? ASA_E_X : ASA_D_X;
			if (a.asaQuebrada(esquerda)) {
				// o toco: curto, caído
				p[b] = 0F;
				p[b + 1] = s * -0.35F;
				p[b + 2] = s * 0.85F;
				continue;
			}
			if (tipo == AparenciaDaGargula.ASAS_CAPA) {
				// fechadas como capa: o osso para trás e para baixo, a membrana rente às costas
				p[b] = 0.55F;
				p[b + 1] = s * -0.86F;
				p[b + 2] = s * 1.00F;
				p[b + 3] = s * -0.45F;
				p[b + 4] = s * 0.30F;
			} else {
				// abertas (e a boa, ao lado da quebrada): erguidas, para trás, a ponta caída
				p[b] = 0.15F;
				p[b + 1] = s * -0.45F;
				p[b + 2] = s * -0.55F;
				p[b + 3] = s * -0.30F;
				p[b + 4] = s * 0.90F;
			}
		}
	}

	// ---------------------------------------------------------------- o apoio (os pés no bloco)

	/**
	 * Desce o quadril até a sola mais baixa encostar no chão ({@link #CHAO}) e põe o corpo para trás ou para a frente até os apoios (as solas
	 * e as mãos no chão) ficarem centrados no bloco, sem nenhum passar da beirada da frente ({@link #BEIRADA}).
	 */
	public static void apoiar(float[] p) {
		p[DESCE] = 0F;
		p[RECUO] = 0F;
		float pe = Math.max(sola(p, true)[1], sola(p, false)[1]);
		p[DESCE] = CHAO - pe;
		float zMin = Float.MAX_VALUE;
		float zMax = -Float.MAX_VALUE;
		for (boolean e : new boolean[] {true, false}) {
			float[] s = sola(p, e);
			zMin = Math.min(zMin, s[2]);
			zMax = Math.max(zMax, s[3]);
			float[] m = mao(p, e);
			if (m[1] >= CHAO - MAO_NO_CHAO) {
				zMin = Math.min(zMin, m[2]);
				zMax = Math.max(zMax, m[3]);
			}
		}
		float recuo = -(zMin + zMax) / 2F;
		if (zMin + recuo < BEIRADA) {
			recuo = BEIRADA - zMin;
		}
		p[RECUO] = recuo;
	}

	/** A sola de uma perna: {o x do meio, o y mais baixo, o z mínimo, o z máximo} (as 4 quinas de baixo da canela), com o DESCE e o RECUO. */
	public static float[] sola(float[] p, boolean esquerda) {
		float lado = esquerda ? 1F : -1F;
		double[] m = mat(p[esquerda ? COXA_E_X : COXA_D_X], 0F, p[esquerda ? COXA_E_Z : COXA_D_Z]);
		double[] m2 = mul(m, mat(p[esquerda ? CANELA_E_X : CANELA_D_X], 0F, 0F));
		double[] piv = {lado * PERNA_X, QUADRIL + p[DESCE], p[RECUO]};
		double[] joelho = add(piv, apply(m, new double[] {0, COXA, 0}));
		return extremos(joelho, m2, -1.5, CANELA, 1.5);
	}

	/** A ponta de um antebraço (as 4 quinas da ponta): {o x do meio, o y mais baixo, o z mínimo, o z máximo}. */
	public static float[] mao(float[] p, boolean esquerda) {
		float lado = esquerda ? 1F : -1F;
		double[] mc = mat(p[CORPO_X], 0F, p[CORPO_Z]);
		double[] corpo = {0, QUADRIL + p[DESCE], p[RECUO]};
		double[] ombro = add(corpo, apply(mc, new double[] {lado * OMBRO_X, OMBRO_Y, 0}));
		double[] mb = mul(mc, mat(p[esquerda ? BRACO_E_X : BRACO_D_X], 0F, p[esquerda ? BRACO_E_Z : BRACO_D_Z]));
		double[] cotovelo = add(ombro, apply(mb, new double[] {lado * 0.5, BRACO, 0}));
		double[] ma = mul(mb, mat(p[esquerda ? ANTEBRACO_E_X : ANTEBRACO_D_X], 0F, 0F));
		return extremos(cotovelo, ma, -1.5, ANTEBRACO, 1.5);
	}

	private static float[] extremos(double[] origem, double[] m, double a, double comprimento, double b) {
		float yMax = -Float.MAX_VALUE;
		float zMin = Float.MAX_VALUE;
		float zMax = -Float.MAX_VALUE;
		double xs = 0;
		for (double x : new double[] {a, b}) {
			for (double z : new double[] {a, b}) {
				double[] q = add(origem, apply(m, new double[] {x, comprimento, z}));
				yMax = Math.max(yMax, (float) q[1]);
				zMin = Math.min(zMin, (float) q[2]);
				zMax = Math.max(zMax, (float) q[2]);
				xs += q[0];
			}
		}
		return new float[] {(float) (xs / 4), yMax, zMin, zMax};
	}

	// ---------------------------------------------------------------- a mistura

	/** A mistura linear de duas poses ({@code k} = 0: {@code de}; 1: {@code para}). */
	public static float[] misturar(float[] de, float[] para, float k) {
		float[] r = new float[CANAIS];
		for (int i = 0; i < CANAIS; i++) {
			r[i] = de[i] + (para[i] - de[i]) * k;
		}
		return r;
	}

	// ---------------------------------------------------------------- as matrizes (a ordem do ModelPart: Z·Y·X)

	static double[] mat(float x, float y, float z) {
		double cx = Math.cos(x), sx = Math.sin(x), cy = Math.cos(y), sy = Math.sin(y), cz = Math.cos(z), sz = Math.sin(z);
		double[] rx = {1, 0, 0, 0, cx, -sx, 0, sx, cx};
		double[] ry = {cy, 0, sy, 0, 1, 0, -sy, 0, cy};
		double[] rz = {cz, -sz, 0, sz, cz, 0, 0, 0, 1};
		return mul(mul(rz, ry), rx);
	}

	static double[] mul(double[] a, double[] b) {
		double[] r = new double[9];
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				r[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
			}
		}
		return r;
	}

	static double[] apply(double[] m, double[] v) {
		return new double[] {m[0] * v[0] + m[1] * v[1] + m[2] * v[2], m[3] * v[0] + m[4] * v[1] + m[5] * v[2],
				m[6] * v[0] + m[7] * v[1] + m[8] * v[2]};
	}

	static double[] add(double[] a, double[] b) {
		return new double[] {a[0] + b[0], a[1] + b[1], a[2] + b[2]};
	}
}
