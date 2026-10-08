package com.devilsden.carros;

import com.devilsden.carros.FamiliaDeAviao.Papel;

/**
 * A FAMÍLIA jato_medio (M4A2a, 08/10/2026; o A320 de referência, sem marca nem nome). GERADO por {@code python
 * lab/tipos_java.py --familia jato_medio}, de lab/veiculos/_aviao.py (secoes, apoios, porta, centro): não editar à mão; mudou o
 * _aviao.py, gere de novo (o AvioesBaseTest confere as seções contra os modelos). Em px (16 por bloco), no espaço do avião: x
 * para a direita, y para cima com o chão em 0 (o D0, com os pneus), a frente em -z, o z = 0 no meio do tonel da asa.
 */
final class FamiliaJatoMedio {
	private FamiliaJatoMedio() {
	}

	static FamiliaDeAviao criar() {
		FamiliaDeAviao.Construtor f = new FamiliaDeAviao.Construtor("jato_medio");
		f.toneis(TipoDeCarro.AVIAO_JM_TONEL_A, TipoDeCarro.AVIAO_JM_TONEL_B);
		// 1 tonel(is): 31.69 m
		f.secao(1, Papel.NARIZ, TipoDeCarro.AVIAO_JM_NARIZ, 0, 62, -198, 0F, 0, false);
		f.secao(1, Papel.TONEL, null, 0, 62, -95, 0F, 0, true);
		f.secao(1, Papel.TONEL_ASA, TipoDeCarro.AVIAO_JM_TONEL_ASA, 0, 62, 0, 0F, 0, false);
		f.secao(1, Papel.CAUDA, TipoDeCarro.AVIAO_JM_CAUDA, 0, 62, 150.5, 0F, 0, false);
		f.secao(1, Papel.DERIVA, TipoDeCarro.AVIAO_JM_DERIVA, 0, 132, 192, 0F, 0, false);
		f.secao(1, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JM_PROFUNDOR, -52.7535, 80.7038, 221, 6F, -1, false);
		f.secao(1, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JM_PROFUNDOR, 52.7535, 80.7038, 221, 174F, 1, false);
		f.secao(1, Papel.ASA_INT, TipoDeCarro.AVIAO_JM_ASA_INT, -77.7793, 47.055, 19, 5F, -1, false);
		f.secao(1, Papel.ASA_INT, TipoDeCarro.AVIAO_JM_ASA_INT, 77.7793, 47.055, 19, 175F, 1, false);
		f.secao(1, Papel.ASA_EXT, TipoDeCarro.AVIAO_JM_ASA_EXT, -204.296, 58.1238, 60, 5F, -1, false);
		f.secao(1, Papel.ASA_EXT, TipoDeCarro.AVIAO_JM_ASA_EXT, 204.296, 58.1238, 60, 175F, 1, false);
		f.secao(1, Papel.MOTOR, TipoDeCarro.AVIAO_JM_MOTOR, -92, 25, -30, 0F, -1, false);
		f.secao(1, Papel.MOTOR, TipoDeCarro.AVIAO_JM_MOTOR, 92, 25, -30, 0F, 1, false);
		f.apoio(1, "roda_nariz", 0, 0, -173);
		f.apoio(1, "principal_e", -60, 0, 29);
		f.apoio(1, "principal_d", 60, 0, 29);
		f.apoio(1, "radome", 0, 42, -245);
		f.apoio(1, "barriga_nariz", 0, 30.5, -194);
		f.apoio(1, "barriga", 0, 28, 0);
		f.apoio(1, "nacele_e", -92, 7.5, -30);
		f.apoio(1, "nacele_d", 92, 7.5, -30);
		f.apoio(1, "ponta_e", -273.0335, 61.1376, 95.283);
		f.apoio(1, "ponta_d", 273.0335, 61.1376, 95.283);
		f.apoio(1, "barriga_cauda", 0, 30.5, 88);
		f.apoio(1, "cone_cauda", 0, 41, 148);
		f.porta(1, -30.5694, 54.4, -158.5);
		f.centro(1, 0, 62, -0.5);
		// 2 tonel(is): 37.56 m
		f.secao(2, Papel.NARIZ, TipoDeCarro.AVIAO_JM_NARIZ, 0, 62, -198, 0F, 0, false);
		f.secao(2, Papel.TONEL, null, 0, 62, -95, 0F, 0, true);
		f.secao(2, Papel.TONEL_ASA, TipoDeCarro.AVIAO_JM_TONEL_ASA, 0, 62, 0, 0F, 0, false);
		f.secao(2, Papel.TONEL, null, 0, 62, 95, 0F, 0, true);
		f.secao(2, Papel.CAUDA, TipoDeCarro.AVIAO_JM_CAUDA, 0, 62, 244.5, 0F, 0, false);
		f.secao(2, Papel.DERIVA, TipoDeCarro.AVIAO_JM_DERIVA, 0, 132, 286, 0F, 0, false);
		f.secao(2, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JM_PROFUNDOR, -52.7535, 80.7038, 315, 6F, -1, false);
		f.secao(2, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JM_PROFUNDOR, 52.7535, 80.7038, 315, 174F, 1, false);
		f.secao(2, Papel.ASA_INT, TipoDeCarro.AVIAO_JM_ASA_INT, -77.7793, 47.055, 19, 5F, -1, false);
		f.secao(2, Papel.ASA_INT, TipoDeCarro.AVIAO_JM_ASA_INT, 77.7793, 47.055, 19, 175F, 1, false);
		f.secao(2, Papel.ASA_EXT, TipoDeCarro.AVIAO_JM_ASA_EXT, -204.296, 58.1238, 60, 5F, -1, false);
		f.secao(2, Papel.ASA_EXT, TipoDeCarro.AVIAO_JM_ASA_EXT, 204.296, 58.1238, 60, 175F, 1, false);
		f.secao(2, Papel.MOTOR, TipoDeCarro.AVIAO_JM_MOTOR, -92, 25, -30, 0F, -1, false);
		f.secao(2, Papel.MOTOR, TipoDeCarro.AVIAO_JM_MOTOR, 92, 25, -30, 0F, 1, false);
		f.apoio(2, "roda_nariz", 0, 0, -173);
		f.apoio(2, "principal_e", -60, 0, 29);
		f.apoio(2, "principal_d", 60, 0, 29);
		f.apoio(2, "radome", 0, 42, -245);
		f.apoio(2, "barriga_nariz", 0, 30.5, -194);
		f.apoio(2, "barriga", 0, 28, 0);
		f.apoio(2, "nacele_e", -92, 7.5, -30);
		f.apoio(2, "nacele_d", 92, 7.5, -30);
		f.apoio(2, "ponta_e", -273.0335, 61.1376, 95.283);
		f.apoio(2, "ponta_d", 273.0335, 61.1376, 95.283);
		f.apoio(2, "barriga_cauda", 0, 30.5, 182);
		f.apoio(2, "cone_cauda", 0, 41, 242);
		f.porta(2, -30.5694, 54.4, -158.5);
		f.centro(2, 0, 62, 46.5);
		// 3 tonel(is): 43.44 m
		f.secao(3, Papel.NARIZ, TipoDeCarro.AVIAO_JM_NARIZ, 0, 62, -292, 0F, 0, false);
		f.secao(3, Papel.TONEL, null, 0, 62, -189, 0F, 0, true);
		f.secao(3, Papel.TONEL, null, 0, 62, -95, 0F, 0, true);
		f.secao(3, Papel.TONEL_ASA, TipoDeCarro.AVIAO_JM_TONEL_ASA, 0, 62, 0, 0F, 0, false);
		f.secao(3, Papel.TONEL, null, 0, 62, 95, 0F, 0, true);
		f.secao(3, Papel.CAUDA, TipoDeCarro.AVIAO_JM_CAUDA, 0, 62, 244.5, 0F, 0, false);
		f.secao(3, Papel.DERIVA, TipoDeCarro.AVIAO_JM_DERIVA, 0, 132, 286, 0F, 0, false);
		f.secao(3, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JM_PROFUNDOR, -52.7535, 80.7038, 315, 6F, -1, false);
		f.secao(3, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JM_PROFUNDOR, 52.7535, 80.7038, 315, 174F, 1, false);
		f.secao(3, Papel.ASA_INT, TipoDeCarro.AVIAO_JM_ASA_INT, -77.7793, 47.055, 19, 5F, -1, false);
		f.secao(3, Papel.ASA_INT, TipoDeCarro.AVIAO_JM_ASA_INT, 77.7793, 47.055, 19, 175F, 1, false);
		f.secao(3, Papel.ASA_EXT, TipoDeCarro.AVIAO_JM_ASA_EXT, -204.296, 58.1238, 60, 5F, -1, false);
		f.secao(3, Papel.ASA_EXT, TipoDeCarro.AVIAO_JM_ASA_EXT, 204.296, 58.1238, 60, 175F, 1, false);
		f.secao(3, Papel.MOTOR, TipoDeCarro.AVIAO_JM_MOTOR, -92, 25, -30, 0F, -1, false);
		f.secao(3, Papel.MOTOR, TipoDeCarro.AVIAO_JM_MOTOR, 92, 25, -30, 0F, 1, false);
		f.apoio(3, "roda_nariz", 0, 0, -267);
		f.apoio(3, "principal_e", -60, 0, 29);
		f.apoio(3, "principal_d", 60, 0, 29);
		f.apoio(3, "radome", 0, 42, -339);
		f.apoio(3, "barriga_nariz", 0, 30.5, -288);
		f.apoio(3, "barriga", 0, 28, 0);
		f.apoio(3, "nacele_e", -92, 7.5, -30);
		f.apoio(3, "nacele_d", 92, 7.5, -30);
		f.apoio(3, "ponta_e", -273.0335, 61.1376, 95.283);
		f.apoio(3, "ponta_d", 273.0335, 61.1376, 95.283);
		f.apoio(3, "barriga_cauda", 0, 30.5, 182);
		f.apoio(3, "cone_cauda", 0, 41, 242);
		f.porta(3, -30.5694, 54.4, -252.5);
		f.centro(3, 0, 62, -0.5);
		f.planta(TipoDeCarro.AVIAO_JM_ASA_INT, new double[][] {{58, -65}, {-58, -6.3144}, {-58, 64.7246}, {58, 34}});
		f.planta(TipoDeCarro.AVIAO_JM_ASA_EXT, new double[][] {{69, -47.3144}, {-69, 23.2618}, {-69, 47.3042}, {69, 23.7246}});
		return f.pronta();
	}
}
