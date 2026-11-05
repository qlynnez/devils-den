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
 * AS BUSCAS DO /dd decoracao3i (a frente 3I da decoração parte 3, 05/11/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de
 * relevo dos testes, o do VariedadeTest): a partir da metrópole das rodadas (-2720, -4573), as coisas que o pedido exige se acham dentro das
 * buscas da 3I (a indústria e o presídio a até 32.000; a cidade e o metrô a até 16.000, as raras a até 32.000): a usinagem com a prensa e o
 * posto de solda, o galpão com a porta-pallet desabada e o dominó, o turno interrompido, o relógio de ponto na entrada do distrito, o bar com
 * as mesas na calçada, a cena bota-fora, a sacola enganchada, o lixo acumulado, a estação com o abrigo no metrô e a banca aberta e revirada;
 * cada coisa do comando sai na saída com o lugar e a distância (o doc 05). ⚑ O que depende do chão pode cair noutro lugar no jogo: o roteiro
 * usa a busca do jogo e guarda os pontos que ela achou. Nenhuma checagem é de tempo.
 */
class Decoracao3INasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

	static final Set<String> PRECISAM = Set.of("usinagem", "galpao_desabado", "turno", "relogio", "mesas", "bota_fora", "sacola_grade",
			"acumulado_fachada", "acumulado_grade", "acumulado_abrigo", "abrigo_metro", "banca");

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
		for (String coisa : IrNa3I.todas()) {
			List<IrNaCampanha.Achado> l = IrNa3I.nasBuscas(mundo, coisa, PX, PZ, 0);
			int limite = IrNa3I.alcance(coisa);
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d", coisa, limite));
				assertTrue(!PRECISAM.contains(coisa), coisa + " não se acha a até " + limite);
				continue;
			}
			IrNaCampanha.Achado a = l.get(0);
			assertTrue(a.distancia() <= limite, coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos em (%.0f, %.0f, %.0f) (%d na busca): %s", coisa, a.distancia(), a.ponto()[0],
					a.ponto()[1], a.ponto()[2], l.size(), a.texto()));
		}
		System.out.println("[medida] as buscas da 3I a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(achadas >= IrNa3I.todas().size() - 6, "quase todas as coisas da 3I se acham: " + achadas + " de " + IrNa3I.todas().size());
	}
}
