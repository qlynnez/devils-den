package com.devilsden.carros;

import com.devilsden.carros.FamiliaDeAviao.Papel;

/**
 * AS FAMÍLIAS INTERNACIONAIS (M4A2d, 08/10/2026): a jato_largo, o widebody bimotor da classe do 767 e do A330 de referência,
 * sem marca nem nome. GERADO por {@code python lab/veiculos/_jato_largo.py --familia}, de lab/veiculos/_jato_largo.py (secoes,
 * apoios, porta, centro, envergadura): não editar à mão; mudou o _jato_largo.py, gere de novo (o InternacionalTest confere as seções
 * contra os modelos e as envergaduras contra o desenho). Em px (16 por bloco), no espaço do avião: x para a direita, y para cima
 * com o chão em 0 (o D0, com os pneus), a frente em -z, o z = 0 no meio do tonel da asa.
 * <p>
 * A ASA VAI COM O COMPRIMENTO (a crítica do M4A2, 20): o curto (3 tonéis, 55 m) leva a asa curta (47,6 m), que cabe na posição
 * de 48 m do pátio internacional com a vizinha ocupada; o médio e o longo (4 e 5 tonéis, 61,5 e 68 m) levam a asa longa (60,3 m
 * com a aleta), e a posição vizinha fica vazia (o dono, P2: "Vizinha fica vazia"). A regra da vizinha (a parte e2) lê a
 * envergadura daqui.
 */
public final class FamiliasInternacionais {
	/** O id da família (FamiliasDeAviao.porId). */
	public static final String JATO_LARGO = "jato_largo";
	/** A envergadura da asa curta (m: o curto, 3 tonéis; sem aleta), medida no desenho. */
	public static final double ENVERGADURA_CURTA = 47.402;
	/** A envergadura da asa longa (m: o médio e o longo), com a aleta e sem ela, medidas no desenho. */
	public static final double ENVERGADURA_LONGA = 60.423;
	public static final double ENVERGADURA_LONGA_SEM_ALETA = 59.849;

	private FamiliasInternacionais() {
	}

	/** A envergadura do jato_largo de 'toneis' tonéis (m), com a aleta (a ponta curva da Montagem) ou sem ela. */
	public static double envergadura(int toneis, boolean aleta) {
		return toneis <= 3 ? ENVERGADURA_CURTA : aleta ? ENVERGADURA_LONGA : ENVERGADURA_LONGA_SEM_ALETA;
	}

	/** A envergadura do jato_largo de 'toneis' tonéis com a aleta (m: a maior, a que a vizinha do pátio vê). */
	public static double envergadura(int toneis) {
		return envergadura(toneis, true);
	}

	/**
	 * O jato_largo de 'toneis' tonéis cabe numa posição de 'largura' blocos com as duas vizinhas ocupadas por aviões que também
	 * cabem nela? (as pontas a 'folga' blocos da divisa: a CaixaAlta da parte e2 usa 0,3.) O curto cabe na de 48 m; o médio e o
	 * longo, não: a vizinha fica vazia.
	 */
	public static boolean cabeComAVizinha(int toneis, double largura, double folga) {
		return envergadura(toneis) + folga <= largura;
	}

	static FamiliaDeAviao jatoLargo() {
		FamiliaDeAviao.Construtor f = new FamiliaDeAviao.Construtor(JATO_LARGO);
		f.toneis(TipoDeCarro.AVIAO_JL_TONEL_A, TipoDeCarro.AVIAO_JL_TONEL_B);
		// 3 tonéis: 55.00 m, a asa curta (47.40 m)
		f.secao(3, Papel.NARIZ, TipoDeCarro.AVIAO_JL_NARIZ, 0, 88, -384, 0F, 0, false);
		f.secao(3, Papel.TONEL, null, 0, 88, -244, 0F, 0, true);
		f.secao(3, Papel.TONEL, null, 0, 88, -140, 0F, 0, true);
		f.secao(3, Papel.TONEL_ASA, TipoDeCarro.AVIAO_JL_TONEL_ASA, 0, 88, 0, 0F, 0, false);
		f.secao(3, Papel.TONEL, null, 0, 88, 140, 0F, 0, true);
		f.secao(3, Papel.CAUDA, TipoDeCarro.AVIAO_JL_CAUDA, 0, 88, 300, 0F, 0, false);
		f.secao(3, Papel.DERIVA, TipoDeCarro.AVIAO_JL_DERIVA, 0, 195, 373.5, 0F, 0, false);
		f.secao(3, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JL_PROFUNDOR, -80.6111, 107.4215, 375, 6F, -1, false);
		f.secao(3, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JL_PROFUNDOR, 80.6111, 107.4215, 375, 174F, 1, false);
		f.secao(3, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_INT, -92.6915, 62.4217, 0, 5.5F, -1, false);
		f.secao(3, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_INT, 92.6915, 62.4217, 0, 174.5F, 1, false);
		f.secao(3, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_MEIO, -229.0608, 75.5525, 69, 5.5F, -1, false);
		f.secao(3, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_MEIO, 229.0608, 75.5525, 69, 174.5F, 1, false);
		f.secao(3, Papel.ASA_EXT, TipoDeCarro.AVIAO_JL_ASA_EXT_CURTA, -338.5544, 86.0956, 128, 5.5F, -1, false);
		f.secao(3, Papel.ASA_EXT, TipoDeCarro.AVIAO_JL_ASA_EXT_CURTA, 338.5544, 86.0956, 128, 174.5F, 1, false);
		f.secao(3, Papel.MOTOR, TipoDeCarro.AVIAO_JL_MOTOR, -149.4, 35, -15, 0F, -1, false);
		f.secao(3, Papel.MOTOR, TipoDeCarro.AVIAO_JL_MOTOR, 149.4, 35, -15, 0F, 1, false);
		f.apoio(3, "roda_nariz", 0, 0, -380);
		f.apoio(3, "principal_e", -84, 0, 45);
		f.apoio(3, "principal_d", 84, 0, 45);
		f.apoio(3, "radome", 0, 59.9, -461);
		f.apoio(3, "barriga_nariz", 0, 43.7444, -382);
		f.apoio(3, "barriga", 0, 38, 0);
		f.apoio(3, "nacele_e", -149.4, 11, -15);
		f.apoio(3, "nacele_d", 149.4, 11, -15);
		f.apoio(3, "ponta_e", -378.3703, 86.9294, 152.36);
		f.apoio(3, "ponta_d", 378.3703, 86.9294, 152.36);
		f.apoio(3, "barriga_cauda", 0, 43, 242);
		f.apoio(3, "cone_cauda", 0, 80.8, 372);
		f.porta(3, -43.8748, 78, -327.5);
		f.centro(3, 0, 88, -32);
		// 4 tonéis: 61.50 m, a asa longa (60.42 m)
		f.secao(4, Papel.NARIZ, TipoDeCarro.AVIAO_JL_NARIZ, 0, 88, -488, 0F, 0, false);
		f.secao(4, Papel.TONEL, null, 0, 88, -348, 0F, 0, true);
		f.secao(4, Papel.TONEL, null, 0, 88, -244, 0F, 0, true);
		f.secao(4, Papel.TONEL, null, 0, 88, -140, 0F, 0, true);
		f.secao(4, Papel.TONEL_ASA, TipoDeCarro.AVIAO_JL_TONEL_ASA, 0, 88, 0, 0F, 0, false);
		f.secao(4, Papel.TONEL, null, 0, 88, 140, 0F, 0, true);
		f.secao(4, Papel.CAUDA, TipoDeCarro.AVIAO_JL_CAUDA, 0, 88, 300, 0F, 0, false);
		f.secao(4, Papel.DERIVA, TipoDeCarro.AVIAO_JL_DERIVA, 0, 195, 373.5, 0F, 0, false);
		f.secao(4, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JL_PROFUNDOR, -80.6111, 107.4215, 375, 6F, -1, false);
		f.secao(4, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JL_PROFUNDOR, 80.6111, 107.4215, 375, 174F, 1, false);
		f.secao(4, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_INT, -92.6915, 62.4217, 0, 5.5F, -1, false);
		f.secao(4, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_INT, 92.6915, 62.4217, 0, 174.5F, 1, false);
		f.secao(4, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_MEIO, -229.0608, 75.5525, 69, 5.5F, -1, false);
		f.secao(4, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_MEIO, 229.0608, 75.5525, 69, 174.5F, 1, false);
		f.secao(4, Papel.ASA_EXT, TipoDeCarro.AVIAO_JL_ASA_EXT_LONGA, -388.3242, 90.8879, 158, 5.5F, -1, false);
		f.secao(4, Papel.ASA_EXT, TipoDeCarro.AVIAO_JL_ASA_EXT_LONGA, 388.3242, 90.8879, 158, 174.5F, 1, false);
		f.secao(4, Papel.MOTOR, TipoDeCarro.AVIAO_JL_MOTOR, -149.4, 35, -15, 0F, -1, false);
		f.secao(4, Papel.MOTOR, TipoDeCarro.AVIAO_JL_MOTOR, 149.4, 35, -15, 0F, 1, false);
		f.apoio(4, "roda_nariz", 0, 0, -484);
		f.apoio(4, "principal_e", -84, 0, 45);
		f.apoio(4, "principal_d", 84, 0, 45);
		f.apoio(4, "radome", 0, 59.9, -565);
		f.apoio(4, "barriga_nariz", 0, 43.7444, -486);
		f.apoio(4, "barriga", 0, 38, 0);
		f.apoio(4, "nacele_e", -149.4, 11, -15);
		f.apoio(4, "nacele_d", 149.4, 11, -15);
		f.apoio(4, "ponta_e", -477.9099, 96.514, 212.7868);
		f.apoio(4, "ponta_d", 477.9099, 96.514, 212.7868);
		f.apoio(4, "barriga_cauda", 0, 43, 242);
		f.apoio(4, "cone_cauda", 0, 80.8, 372);
		f.porta(4, -43.8748, 78, -431.5);
		f.centro(4, 0, 88, -84);
		// 5 tonéis: 68.00 m, a asa longa (60.42 m)
		f.secao(5, Papel.NARIZ, TipoDeCarro.AVIAO_JL_NARIZ, 0, 88, -488, 0F, 0, false);
		f.secao(5, Papel.TONEL, null, 0, 88, -348, 0F, 0, true);
		f.secao(5, Papel.TONEL, null, 0, 88, -244, 0F, 0, true);
		f.secao(5, Papel.TONEL, null, 0, 88, -140, 0F, 0, true);
		f.secao(5, Papel.TONEL_ASA, TipoDeCarro.AVIAO_JL_TONEL_ASA, 0, 88, 0, 0F, 0, false);
		f.secao(5, Papel.TONEL, null, 0, 88, 140, 0F, 0, true);
		f.secao(5, Papel.TONEL, null, 0, 88, 244, 0F, 0, true);
		f.secao(5, Papel.CAUDA, TipoDeCarro.AVIAO_JL_CAUDA, 0, 88, 404, 0F, 0, false);
		f.secao(5, Papel.DERIVA, TipoDeCarro.AVIAO_JL_DERIVA, 0, 195, 477.5, 0F, 0, false);
		f.secao(5, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JL_PROFUNDOR, -80.6111, 107.4215, 479, 6F, -1, false);
		f.secao(5, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JL_PROFUNDOR, 80.6111, 107.4215, 479, 174F, 1, false);
		f.secao(5, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_INT, -92.6915, 62.4217, 0, 5.5F, -1, false);
		f.secao(5, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_INT, 92.6915, 62.4217, 0, 174.5F, 1, false);
		f.secao(5, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_MEIO, -229.0608, 75.5525, 69, 5.5F, -1, false);
		f.secao(5, Papel.ASA_INT, TipoDeCarro.AVIAO_JL_ASA_MEIO, 229.0608, 75.5525, 69, 174.5F, 1, false);
		f.secao(5, Papel.ASA_EXT, TipoDeCarro.AVIAO_JL_ASA_EXT_LONGA, -388.3242, 90.8879, 158, 5.5F, -1, false);
		f.secao(5, Papel.ASA_EXT, TipoDeCarro.AVIAO_JL_ASA_EXT_LONGA, 388.3242, 90.8879, 158, 174.5F, 1, false);
		f.secao(5, Papel.MOTOR, TipoDeCarro.AVIAO_JL_MOTOR, -149.4, 35, -15, 0F, -1, false);
		f.secao(5, Papel.MOTOR, TipoDeCarro.AVIAO_JL_MOTOR, 149.4, 35, -15, 0F, 1, false);
		f.apoio(5, "roda_nariz", 0, 0, -484);
		f.apoio(5, "principal_e", -84, 0, 45);
		f.apoio(5, "principal_d", 84, 0, 45);
		f.apoio(5, "radome", 0, 59.9, -565);
		f.apoio(5, "barriga_nariz", 0, 43.7444, -486);
		f.apoio(5, "barriga", 0, 38, 0);
		f.apoio(5, "nacele_e", -149.4, 11, -15);
		f.apoio(5, "nacele_d", 149.4, 11, -15);
		f.apoio(5, "ponta_e", -477.9099, 96.514, 212.7868);
		f.apoio(5, "ponta_d", 477.9099, 96.514, 212.7868);
		f.apoio(5, "barriga_cauda", 0, 43, 346);
		f.apoio(5, "cone_cauda", 0, 80.8, 476);
		f.porta(5, -43.8748, 78, -431.5);
		f.centro(5, 0, 88, -32);
		f.planta(TipoDeCarro.AVIAO_JL_ASA_INT, new double[][] {{67, -84}, {-67, -2.1892}, {-67, 84}, {67, 84}});
		f.planta(TipoDeCarro.AVIAO_JL_ASA_MEIO, new double[][] {{70, -71.1892}, {-70, 14.2274}, {-70, 71.5774}, {70, 15}});
		f.planta(TipoDeCarro.AVIAO_JL_ASA_EXT_CURTA, new double[][] {{40, -44.7726}, {-40, 4.5832}, {-40, 44.1368}, {40, 12.5774}});
		f.planta(TipoDeCarro.AVIAO_JL_ASA_EXT_LONGA, new double[][] {{90, -74.7726}, {-90, 35.3228}, {-90, 74.2507}, {90, -17.4226}});
		return f.pronta();
	}
}
