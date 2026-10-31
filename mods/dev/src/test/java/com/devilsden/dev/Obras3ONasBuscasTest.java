package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;

/**
 * AS BUSCAS DO /dd obras3o (a frente 3O da decoração parte 3, 31/10/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de relevo
 * dos testes, o do VariedadeTest): a partir da metrópole das rodadas (-2720, -4573), cada coisa da 3O acha a mais perto dentro das buscas
 * dela (a indústria e a mina a até 32.000; a rede e a cerca a até 16.000); o lugar e a distância vão para a saída e para o doc 05. Têm de se
 * achar: o distrito com a subestação (a seccionadora), a mina grande (a torre ou a reserva da peneira), o transformador perto de uma vila e
 * a cerca com a porteira. ⚑ O que depende do chão pode cair noutro lugar no jogo: o roteiro usa a busca do jogo e guarda os pontos que ela
 * achou. Nenhuma checagem é de tempo.
 */
class Obras3ONasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

	static final Set<String> PRECISAM = Set.of("bobina", "bomba", "recipientes", "carretel", "placa_epi", "seccionadora", "saque_do_cobre",
			"seccionadora_da_cidade", "bomba_de_drenagem", "pneu_marco", "pneu_deitado", "transformador", "cerca", "cerca_caida", "porteira");

	@BeforeAll
	static void montar() throws IOException {
		mundo = VariedadeTest.mundo(SementeDoJogo.salDosVulcoes(ConsertoDaOnda1Test.SEMENTE));
	}

	@AfterAll
	static void soltar() {
		mundo = null;
	}

	@Test
	void cadaCoisaSeAchaNasBuscas() {
		StringBuilder t = new StringBuilder();
		int achadas = 0;
		for (String coisa : IrNasObras3O.todas()) {
			List<IrNaCampanha.Achado> l = IrNasObras3O.nasBuscas(mundo, coisa, PX, PZ, 0);
			int limite = IrNasObras3O.DA_REDE.contains(coisa) || IrNasObras3O.DA_CERCA.contains(coisa) ? 16000 : 32000;
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d", coisa, limite));
				assertTrue(!PRECISAM.contains(coisa), coisa + " não se acha a até " + limite);
				continue;
			}
			IrNaCampanha.Achado a = l.get(0);
			assertTrue(a.distancia() <= limite * 1.5, coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos em (%.0f, %.0f, %.0f) (%d na busca): %s", coisa, a.distancia(), a.ponto()[0],
					a.ponto()[1], a.ponto()[2], l.size(), a.texto()));
		}
		System.out.println("[medida] as buscas da 3O a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(achadas >= IrNasObras3O.todas().size() - 8, "quase todas as coisas da 3O se acham: " + achadas + " de " + IrNasObras3O.todas().size());
	}
}
