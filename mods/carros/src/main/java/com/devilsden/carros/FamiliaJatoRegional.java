package com.devilsden.carros;

import com.devilsden.carros.FamiliaDeAviao.Papel;

/**
 * A FAMÍLIA jato_regional (M4A2c, 08/10/2026; a classe E175/E190, sem marca nem nome: o NACIONAL). GERADO por {@code python
 * lab/veiculos/_jato_regional.py --familia}, de lab/veiculos/_jato_regional.py (secoes, apoios, porta_1e, centro): não editar à
 * mão; mudou o _jato_regional.py, gere de novo (o NacionalTest confere as seções contra os modelos). Em px (16 por bloco), no
 * espaço do avião: x para a direita, y para cima com o chão em 0 (o D0, com os pneus), a frente em -z, o z = 0 no meio do tonel da
 * asa. A asa é uma peça só por lado (o papel ASA_EXT).
 */
final class FamiliaJatoRegional {
	private FamiliaJatoRegional() {
	}

	static FamiliaDeAviao criar() {
		FamiliaDeAviao.Construtor f = new FamiliaDeAviao.Construtor("jato_regional");
		f.toneis(TipoDeCarro.AVIAO_JR_TONEL_A, TipoDeCarro.AVIAO_JR_TONEL_B);
		// 2 tonéis: 31.69 m
		f.secao(2, Papel.NARIZ, TipoDeCarro.AVIAO_JR_NARIZ, 0, 50, -154.5, 0F, 0, false);
		f.secao(2, Papel.TONEL, null, 0, 50, -60, 0F, 0, true);
		f.secao(2, Papel.TONEL_ASA, TipoDeCarro.AVIAO_JR_TONEL_ASA, 0, 50, 0, 0F, 0, false);
		f.secao(2, Papel.TONEL, null, 0, 50, 60, 0F, 0, true);
		f.secao(2, Papel.CAUDA, TipoDeCarro.AVIAO_JR_CAUDA, 0, 50, 177, 0F, 0, false);
		f.secao(2, Papel.DERIVA, TipoDeCarro.AVIAO_JR_DERIVA, 0, 112, 230.5, 0F, 0, false);
		f.secao(2, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JR_PROFUNDOR, -43.7809, 62.1811, 237.5, 6F, -1, false);
		f.secao(2, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JR_PROFUNDOR, 43.7809, 62.1811, 237.5, 174F, 1, false);
		f.secao(2, Papel.ASA_EXT, TipoDeCarro.AVIAO_JR_ASA, -109.6423, 42.1926, 19.5, 5F, -1, false);
		f.secao(2, Papel.ASA_EXT, TipoDeCarro.AVIAO_JR_ASA, 109.6423, 42.1926, 19.5, 175F, 1, false);
		f.secao(2, Papel.MOTOR, TipoDeCarro.AVIAO_JR_MOTOR, -64, 19, -24, 0F, -1, false);
		f.secao(2, Papel.MOTOR, TipoDeCarro.AVIAO_JR_MOTOR, 64, 19, -24, 0F, 1, false);
		f.apoio(2, "roda_nariz", 0, 0, -165);
		f.apoio(2, "principal_e", -46, 0, 22);
		f.apoio(2, "principal_d", 46, 0, 22);
		f.apoio(2, "radome", 0, 33.8, -223.5);
		f.apoio(2, "barriga_nariz", 0, 24.5, -177);
		f.apoio(2, "barriga", 0, 23, 0);
		f.apoio(2, "nacele_e", -64, 7, -24);
		f.apoio(2, "nacele_d", 64, 7, -24);
		f.apoio(2, "ponta_e", -203.2846, 46.3853, 69.556);
		f.apoio(2, "ponta_d", 203.2846, 46.3853, 69.556);
		f.apoio(2, "barriga_cauda", 0, 24.5, 154);
		f.apoio(2, "cone_cauda", 0, 32.7308, 198);
		f.porta(2, -23.859, 41, -156);
		f.centro(2, 0, 50, 22.5);
		// 4 tonéis: 36.19 m
		f.secao(4, Papel.NARIZ, TipoDeCarro.AVIAO_JR_NARIZ, 0, 50, -190.5, 0F, 0, false);
		f.secao(4, Papel.TONEL, null, 0, 50, -96, 0F, 0, true);
		f.secao(4, Papel.TONEL, null, 0, 50, -60, 0F, 0, true);
		f.secao(4, Papel.TONEL_ASA, TipoDeCarro.AVIAO_JR_TONEL_ASA, 0, 50, 0, 0F, 0, false);
		f.secao(4, Papel.TONEL, null, 0, 50, 60, 0F, 0, true);
		f.secao(4, Papel.TONEL, null, 0, 50, 96, 0F, 0, true);
		f.secao(4, Papel.CAUDA, TipoDeCarro.AVIAO_JR_CAUDA, 0, 50, 213, 0F, 0, false);
		f.secao(4, Papel.DERIVA, TipoDeCarro.AVIAO_JR_DERIVA, 0, 112, 266.5, 0F, 0, false);
		f.secao(4, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JR_PROFUNDOR, -43.7809, 62.1811, 273.5, 6F, -1, false);
		f.secao(4, Papel.PROFUNDOR, TipoDeCarro.AVIAO_JR_PROFUNDOR, 43.7809, 62.1811, 273.5, 174F, 1, false);
		f.secao(4, Papel.ASA_EXT, TipoDeCarro.AVIAO_JR_ASA, -109.6423, 42.1926, 19.5, 5F, -1, false);
		f.secao(4, Papel.ASA_EXT, TipoDeCarro.AVIAO_JR_ASA, 109.6423, 42.1926, 19.5, 175F, 1, false);
		f.secao(4, Papel.MOTOR, TipoDeCarro.AVIAO_JR_MOTOR, -64, 19, -24, 0F, -1, false);
		f.secao(4, Papel.MOTOR, TipoDeCarro.AVIAO_JR_MOTOR, 64, 19, -24, 0F, 1, false);
		f.apoio(4, "roda_nariz", 0, 0, -201);
		f.apoio(4, "principal_e", -46, 0, 22);
		f.apoio(4, "principal_d", 46, 0, 22);
		f.apoio(4, "radome", 0, 33.8, -259.5);
		f.apoio(4, "barriga_nariz", 0, 24.5, -213);
		f.apoio(4, "barriga", 0, 23, 0);
		f.apoio(4, "nacele_e", -64, 7, -24);
		f.apoio(4, "nacele_d", 64, 7, -24);
		f.apoio(4, "ponta_e", -203.2846, 46.3853, 69.556);
		f.apoio(4, "ponta_d", 203.2846, 46.3853, 69.556);
		f.apoio(4, "barriga_cauda", 0, 24.5, 190);
		f.apoio(4, "cone_cauda", 0, 32.7308, 234);
		f.porta(4, -23.859, 41, -192);
		f.centro(4, 0, 50, 22.5);
		f.planta(TipoDeCarro.AVIAO_JR_ASA, new double[][] {{94, -60.5}, {-94, 39.6249}, {-94, 60.4872}, {94, 21.5}});
		return f.pronta();
	}

	/**
	 * A ESCADA EMBUTIDA da porta 1E no avião de 'toneis' tonéis (px, no espaço do avião, o D0): {o x do pé, o x do topo, a altura do
	 * topo (a soleira), o z do meio, a meia largura do vão}. Ela não tem caixa (como o escorregador): quem põe um veículo na porta
	 * não entra nela (FamiliasNacionais.peDaEscada).
	 */
	static double[] escada(int toneis) {
		return switch (toneis) {
			case 2 -> new double[] {-61.2755, -24.359, 41, -156, 7};
			case 4 -> new double[] {-61.2755, -24.359, 41, -192, 7};
			default -> throw new IllegalArgumentException("jato_regional: não tem " + toneis + " tonéis");
		};
	}
}
