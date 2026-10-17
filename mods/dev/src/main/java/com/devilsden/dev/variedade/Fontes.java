package com.devilsden.dev.variedade;

import java.util.List;

import com.devilsden.ruinas.estrada.Rodovias;

/**
 * AS FONTES DAS FRENTES NOVAS (o plano da variação, §9.6; a lição das duas frentes que fizeram a mesma Lona): UMA LINHA RESERVADA POR
 * FONTE, cada uma vazia até a dona preenchê-la (a 2A, no pacote variedade.fontes, trocando o "vazia" da linha dela pela fonte). Ninguém
 * disputa a mesma linha no merge. O medidor lê as fontes nas caminhadas (as coisas a até VISTA_PERTO do caminho).
 */
public final class Fontes {
	/** As oito, na ordem do plano. */
	public static final List<Fonte> TODAS = List.of(
			vazia("lixo"), // as lixeiras por lote, as caçambas por quarteirão, o lixo novo por coluna (2A)
			vazia("aterro"), // os aterros sanitários, a família rara (2A)
			vazia("postes"), // o estado e o material dos postes, o vão (2A)
			vazia("rede"), // as torres, as linhas e as subestações, com a forma (2A)
			vazia("vidro"), // as janelas por estágio e forma (2A)
			vazia("decoracao2"), // os móveis novos por ambiente e as cenas raras (2A)
			vazia("veiculos_raros"), // cada variação e o caminhão de lixo, pelo rótulo (2A)
			vazia("integracao")); // o par veículo e lixo (2A)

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
