package com.devilsden.dev.variedade;

import java.util.List;

import com.devilsden.ruinas.estrada.Rodovias;

/**
 * AS FONTES DAS FRENTES NOVAS (o plano da variação, §9.6; a lição das duas frentes que fizeram a mesma Lona): UMA LINHA RESERVADA POR
 * FONTE, cada uma vazia até a dona preenchê-la (a 2A, no pacote variedade.fontes, trocando o "vazia" da linha dela pela fonte). Ninguém
 * disputa a mesma linha no merge. O medidor lê as fontes nas caminhadas (as coisas a até VISTA_PERTO do caminho), chunk a chunk (os chunks
 * a até VISTA_PERTO: a 2A, 17/10/2026). Seis das oito escritas pela 2A; os postes e o vidro ficaram vazios (o orçamento).
 */
public final class Fontes {
	/** As oito, na ordem do plano. */
	public static final List<Fonte> TODAS = List.of(
			new com.devilsden.dev.variedade.fontes.Coleta(), // "lixo": as lixeiras, as caçambas e os focos do lixo novo (2A, 17/10/2026)
			new com.devilsden.dev.variedade.fontes.Aterro(), // "aterro": os aterros sanitários, a família rara (2A)
			vazia("postes"), // o estado e o material dos postes, o vão (não coube no orçamento da 2A: o RedeDaRodoviaTest mede na região inteira)
			new com.devilsden.dev.variedade.fontes.Rede(), // "rede": as torres e as subestações, com a forma (2A)
			vazia("vidro"), // as janelas por estágio e forma (não coube no orçamento da 2A: o VidroNaConstrucaoTest mede a forma mais comum)
			new com.devilsden.dev.variedade.fontes.Decoracao2(), // "decoracao2": os móveis novos por ambiente e a sala saqueada (2A)
			new com.devilsden.dev.variedade.fontes.VeiculosRaros(), // "veiculos_raros": cada variação e o caminhão de lixo, pelo rótulo (2A)
			new com.devilsden.dev.variedade.fontes.Integracao(), // "integracao": o par caminhão de lixo e caçamba, na rua (2A)
			// a decoração parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): uma linha por frente, vazia até a dona a preencher
			new com.devilsden.dev.variedade.fontes.Mineradora(), // "mineradora": as minas, a rara de longe, com o teto do aterro (1M, 18/10/2026)
			new com.devilsden.dev.variedade.fontes.Cidade3(), // "cidade3" (1R): os hidrantes e os orelhões da rua (o metrô e o terminal não se veem da rua; o kit da vila é a família kit_da_vila)
			new com.devilsden.dev.variedade.fontes.Veiculos3(), // "veiculos3" (1C): a moto da polícia, o patinete, o fora de estrada, o carro partido, o caminhão no aterro
			new com.devilsden.dev.variedade.fontes.DecoracaoDeFora(), // "decoracao3_fora" (1F, 18/10/2026): os miúdos de verdade, os jornais na porta, o carrinho, as bases, o metrô
			new com.devilsden.dev.variedade.fontes.Decoracao3Dentro(), // "decoracao3_dentro" (1D, 18/10/2026; a autoauditoria final, 13/11/2026: a parte 3 inteira nos prédios)
			// a autoauditoria final da decoração parte 3 (13/11/2026): as fontes das ondas 2 a 4 que faltavam
			new com.devilsden.dev.variedade.fontes.Decoracao3Base(), // "decoracao3_base": a base por dentro (1F, 2S, 4A), as cenas da partida e do paiol
			new com.devilsden.dev.variedade.fontes.Decoracao3Metro(), // "decoracao3_metro": o metrô da 3I, da 4A, da 4S e da 4D, a cena do abrigo
			new com.devilsden.dev.variedade.fontes.Decoracao3Rua(), // "decoracao3_rua": a rua da 3I e da 4D, a cena do bota-fora grande
			new com.devilsden.dev.variedade.fontes.Decoracao3Industria(), // "decoracao3_industria": a indústria por dentro (1F, 3I, 4A, 4S), o turno e o dominó
			new com.devilsden.dev.variedade.fontes.Ruinas3(), // "ruinas3": a 2R, a 3R, a 3O, a 4R e a 2B pelos contratos das Ruínas
			new com.devilsden.dev.variedade.fontes.Veiculos3Ondas()); // "veiculos3_ondas": o Carros da 2C, da 3C, da 4C e da 4C2

	private Fontes() {
	}

	/** A fonte reservada e ainda vazia (nenhuma coisa). */
	static Fonte vazia(String nome) {
		return new Fonte() {
			@Override
			public String nome() {
				return nome;
			}

			@Override
			public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
				return List.of();
			}
		};
	}
}
