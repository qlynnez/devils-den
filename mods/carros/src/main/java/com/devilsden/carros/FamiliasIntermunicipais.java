package com.devilsden.carros;

import com.devilsden.carros.FamiliaDeAviao.Papel;

/**
 * AS FAMÍLIAS DO INTERMUNICIPAL (M4A2b, 08/10/2026; o pedido do dono: os voos de até uma hora, o "teco-teco"): o teco_teco, o
 * bimotor e o turboelice_regional (o Cessna 172 e o 180, o Baron 58, o ATR 42 e o 72 de referência, sem marca nem nome). GERADO por
 * {@code python lab/veiculos/_intermunicipal.py --familia}, de lab/veiculos/_intermunicipal.py (secoes, apoios, porta, centro):
 * não editar à mão; mudou o _intermunicipal.py, gere de novo (o IntermunicipalTest confere as seções contra os modelos). Em px (16
 * por bloco), no espaço do avião: x para a direita, y para cima com o chão em 0 (debaixo das rodas principais), a frente em -z.
 * O "comprimento" do teco-teco é o modelo (1 o triciclo, 2 a bequilha); o do turbo-hélice, os tonéis (1 o ATR 42, 2 o 72).
 */
final class FamiliasIntermunicipais {
	private FamiliasIntermunicipais() {
	}

	static FamiliaDeAviao tecoTeco() {
		FamiliaDeAviao.Construtor f = new FamiliaDeAviao.Construtor("teco_teco");
		// 1: 8.25 m (a referência, 8.28 m)
		f.secao(1, Papel.TONEL_ASA, TipoDeCarro.AVIAO_TT_ASA, 0, 35, 0, 0F, 0, false);
		f.secao(1, Papel.NARIZ, TipoDeCarro.AVIAO_TT_CABINE, 0, 20, -10, 0F, 0, false);
		f.secao(1, Papel.CAUDA, TipoDeCarro.AVIAO_TT_CAUDA, 0, 24, 56, 0F, 0, false);
		f.apoio(1, "roda_nariz", 0, 0, -28);
		f.apoio(1, "principal_e", -20, 0, 2);
		f.apoio(1, "principal_d", 20, 0, 2);
		f.apoio(1, "radome", 0, 20, -46);
		f.apoio(1, "barriga_nariz", 0, 9.6, -28);
		f.apoio(1, "barriga", 0, 8, 0);
		f.apoio(1, "nacele_e", -7, 8.6, 0);
		f.apoio(1, "nacele_d", 7, 8.6, 0);
		f.apoio(1, "ponta_e", -88, 33, -4);
		f.apoio(1, "ponta_d", 88, 33, -4);
		f.apoio(1, "barriga_cauda", 0, 18, 68);
		f.apoio(1, "cone_cauda", 0, 21.2, 86);
		f.apoio(1, "topo_asa_e", -80, 37, -4);
		f.apoio(1, "topo_asa_d", 80, 37, -4);
		f.apoio(1, "topo_deriva", 0, 43, 81);
		f.apoio(1, "topo_capo", 0, 27.2, -32);
		f.porta(1, -9, 10, -1);
		f.centro(1, 0, 20, 20);
		// 2: 8.25 m (a referência, 8.28 m)
		f.secao(2, Papel.TONEL_ASA, TipoDeCarro.AVIAO_TT_ASA, 0, 35, 0, 0F, 0, false);
		f.secao(2, Papel.NARIZ, TipoDeCarro.AVIAO_TT_CABINE_B, 0, 20, -10, 0F, 0, false);
		f.secao(2, Papel.CAUDA, TipoDeCarro.AVIAO_TT_CAUDA_B, 0, 24, 56, 0F, 0, false);
		f.apoio(2, "roda_nariz", 0, 16.4, 82);
		f.apoio(2, "principal_e", -20, 0, -16);
		f.apoio(2, "principal_d", 20, 0, -16);
		f.apoio(2, "bequilha", 0, 16.4, 82);
		f.apoio(2, "radome", 0, 20, -46);
		f.apoio(2, "barriga_nariz", 0, 9.6, -28);
		f.apoio(2, "barriga", 0, 8, 0);
		f.apoio(2, "nacele_e", -7, 8.6, 0);
		f.apoio(2, "nacele_d", 7, 8.6, 0);
		f.apoio(2, "ponta_e", -88, 33, -4);
		f.apoio(2, "ponta_d", 88, 33, -4);
		f.apoio(2, "barriga_cauda", 0, 18, 68);
		f.apoio(2, "cone_cauda", 0, 21.2, 86);
		f.apoio(2, "topo_asa_e", -80, 37, -4);
		f.apoio(2, "topo_asa_d", 80, 37, -4);
		f.apoio(2, "topo_deriva", 0, 41, 81);
		f.apoio(2, "topo_capo", 0, 27.2, -32);
		f.porta(2, -9, 10, -1);
		f.centro(2, 0, 20, 20);
		return f.pronta();
	}

	static FamiliaDeAviao bimotor() {
		FamiliaDeAviao.Construtor f = new FamiliaDeAviao.Construtor("bimotor");
		// 1: 9.12 m (a referência, 9.09 m)
		f.secao(1, Papel.MOTOR, TipoDeCarro.AVIAO_BM_MOTOR, -42, 21, -7, 0F, -1, false);
		f.secao(1, Papel.MOTOR, TipoDeCarro.AVIAO_BM_MOTOR, 42, 21, -7, 0F, 1, false);
		f.secao(1, Papel.TONEL_ASA, TipoDeCarro.AVIAO_BM_ASA, 0, 13.5, 0, 0F, 0, false);
		f.secao(1, Papel.NARIZ, TipoDeCarro.AVIAO_BM_CABINE, 0, 22, -21, 0F, 0, false);
		f.secao(1, Papel.CAUDA, TipoDeCarro.AVIAO_BM_CAUDA, 0, 26, 52, 0F, 0, false);
		f.apoio(1, "roda_nariz", 0, 0, -50);
		f.apoio(1, "principal_e", -25, 0, 4);
		f.apoio(1, "principal_d", 25, 0, 4);
		f.apoio(1, "radome", 0, 18.5, -66);
		f.apoio(1, "barriga_nariz", 0, 13, -50);
		f.apoio(1, "barriga", 0, 11.5, 0);
		f.apoio(1, "nacele_e", -42, 13.4, -20);
		f.apoio(1, "nacele_d", 42, 13.4, -20);
		f.apoio(1, "ponta_e", -92, 21.1696, 0);
		f.apoio(1, "ponta_d", 92, 21.1696, 0);
		f.apoio(1, "barriga_cauda", 0, 18, 52);
		f.apoio(1, "cone_cauda", 0, 22.8, 80);
		f.apoio(1, "topo_asa_e", -84, 24.3288, 0);
		f.apoio(1, "topo_asa_d", 84, 24.3288, 0);
		f.apoio(1, "topo_deriva", 0, 47.5, 77);
		f.apoio(1, "topo_capo", 0, 33.6, -6);
		f.porta(1, -9.6, 14.5, 5);
		f.centro(1, 0, 22, 7);
		return f.pronta();
	}

	static FamiliaDeAviao turboeliceRegional() {
		FamiliaDeAviao.Construtor f = new FamiliaDeAviao.Construtor("turboelice_regional");
		f.toneis(TipoDeCarro.AVIAO_TR_TONEL_A, TipoDeCarro.AVIAO_TR_TONEL_B);
		// 1: 22.00 m (a referência, 22.67 m)
		f.secao(1, Papel.NARIZ, TipoDeCarro.AVIAO_TR_NARIZ, 0, 30, -156, 0F, 0, false);
		f.secao(1, Papel.TONEL, null, 0, 30, -76, 0F, 0, true);
		f.secao(1, Papel.TONEL_ASA, TipoDeCarro.AVIAO_TR_TONEL_ASA, 0, 30, 0, 0F, 0, false);
		f.secao(1, Papel.CAUDA, TipoDeCarro.AVIAO_TR_CAUDA, 0, 30, 96, 0F, 0, false);
		f.secao(1, Papel.DERIVA, TipoDeCarro.AVIAO_TR_DERIVA, 0, 83, 120, 0F, 0, false);
		f.secao(1, Papel.ASA_EXT, TipoDeCarro.AVIAO_TR_ASA, -113.9379, 60.0597, 4.5, 2F, -1, false);
		f.secao(1, Papel.ASA_EXT, TipoDeCarro.AVIAO_TR_ASA, 113.9379, 60.0597, 4.5, 178F, 1, false);
		f.secao(1, Papel.MOTOR, TipoDeCarro.AVIAO_TR_MOTOR, -66, 44, -9, 0F, -1, false);
		f.secao(1, Papel.MOTOR, TipoDeCarro.AVIAO_TR_MOTOR, 66, 44, -9, 0F, 1, false);
		f.apoio(1, "roda_nariz", 0, 0, -170);
		f.apoio(1, "principal_e", -33, 0, 4);
		f.apoio(1, "principal_d", 33, 0, 4);
		f.apoio(1, "radome", 0, 23.5, -200);
		f.apoio(1, "barriga_nariz", 0, 7.4, -160);
		f.apoio(1, "barriga", 0, 7, 0);
		f.apoio(1, "nacele_e", -66, 33, -17);
		f.apoio(1, "nacele_d", 66, 33, -17);
		f.apoio(1, "ponta_e", -215.8757, 60.1195, 7);
		f.apoio(1, "ponta_d", 215.8757, 60.1195, 7);
		f.apoio(1, "barriga_cauda", 0, 13.4, 98);
		f.apoio(1, "cone_cauda", 0, 40.2, 152);
		f.apoio(1, "topo_asa_e", -195.8757, 66.1195, 7);
		f.apoio(1, "topo_asa_d", 195.8757, 66.1195, 7);
		f.apoio(1, "topo_deriva", 0, 123, 136);
		f.apoio(1, "topo_capo", 0, 53, -150);
		f.apoio(1, "helice_e", -66, 13, -60);
		f.apoio(1, "helice_d", 66, 13, -60);
		f.apoio(1, "sponson_e", -24, 13.8, -4);
		f.apoio(1, "sponson_d", 24, 13.8, -4);
		f.porta(1, -20.199, 19, 54);
		f.centro(1, 0, 30, -24);
		// 2: 26.50 m (a referência, 27.17 m)
		f.secao(2, Papel.NARIZ, TipoDeCarro.AVIAO_TR_NARIZ, 0, 30, -156, 0F, 0, false);
		f.secao(2, Papel.TONEL, null, 0, 30, -76, 0F, 0, true);
		f.secao(2, Papel.TONEL_ASA, TipoDeCarro.AVIAO_TR_TONEL_ASA, 0, 30, 0, 0F, 0, false);
		f.secao(2, Papel.TONEL, null, 0, 30, 76, 0F, 0, true);
		f.secao(2, Papel.CAUDA, TipoDeCarro.AVIAO_TR_CAUDA, 0, 30, 168, 0F, 0, false);
		f.secao(2, Papel.DERIVA, TipoDeCarro.AVIAO_TR_DERIVA, 0, 83, 192, 0F, 0, false);
		f.secao(2, Papel.ASA_EXT, TipoDeCarro.AVIAO_TR_ASA, -113.9379, 60.0597, 4.5, 2F, -1, false);
		f.secao(2, Papel.ASA_EXT, TipoDeCarro.AVIAO_TR_ASA, 113.9379, 60.0597, 4.5, 178F, 1, false);
		f.secao(2, Papel.MOTOR, TipoDeCarro.AVIAO_TR_MOTOR, -66, 44, -9, 0F, -1, false);
		f.secao(2, Papel.MOTOR, TipoDeCarro.AVIAO_TR_MOTOR, 66, 44, -9, 0F, 1, false);
		f.apoio(2, "roda_nariz", 0, 0, -170);
		f.apoio(2, "principal_e", -33, 0, 4);
		f.apoio(2, "principal_d", 33, 0, 4);
		f.apoio(2, "radome", 0, 23.5, -200);
		f.apoio(2, "barriga_nariz", 0, 7.4, -160);
		f.apoio(2, "barriga", 0, 7, 0);
		f.apoio(2, "nacele_e", -66, 33, -17);
		f.apoio(2, "nacele_d", 66, 33, -17);
		f.apoio(2, "ponta_e", -215.8757, 60.1195, 7);
		f.apoio(2, "ponta_d", 215.8757, 60.1195, 7);
		f.apoio(2, "barriga_cauda", 0, 13.4, 170);
		f.apoio(2, "cone_cauda", 0, 40.2, 224);
		f.apoio(2, "topo_asa_e", -195.8757, 66.1195, 7);
		f.apoio(2, "topo_asa_d", 195.8757, 66.1195, 7);
		f.apoio(2, "topo_deriva", 0, 123, 208);
		f.apoio(2, "topo_capo", 0, 53, -150);
		f.apoio(2, "helice_e", -66, 13, -60);
		f.apoio(2, "helice_d", 66, 13, -60);
		f.apoio(2, "sponson_e", -24, 13.8, -4);
		f.apoio(2, "sponson_d", 24, 13.8, -4);
		f.porta(2, -20.199, 19, 126);
		f.centro(2, 0, 30, 12);
		f.planta(TipoDeCarro.AVIAO_TR_ASA, new double[][] {{102, -20.5}, {-102, -8.5}, {-102, 13.5}, {102, 20.5}});
		return f.pronta();
	}
}
