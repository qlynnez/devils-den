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
 * AS BUSCAS DO /dd decoracao4s (a frente 4S da decoração parte 3, 12/11/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de
 * relevo dos testes, o do VariedadeTest): a partir da metrópole das rodadas (-2720, -4573), as coisas que o pedido exige se acham dentro das
 * buscas da 4S (a até 16.000 na cidade e 32.000 no presídio e no terminal): o hospital com o raio-x, a lavanderia e o necrotério, a UTI com
 * o leito, o corredor com o corrimão; a farmácia; a delegacia com a sala de provas, o cartório e o interrogatório; o quartel; o presídio com a
 * oficina de costura e a cela. Cada coisa do comando sai na saída com o lugar e a distância (o doc 05). ⚑ O que depende do chão pode cair noutro
 * lugar no jogo: o roteiro usa a busca do jogo e guarda os pontos que ela achou. Nenhuma checagem é de tempo.
 */
class Decoracao4SNasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

	static final Set<String> PRECISAM = Set.of("raio_x", "lavanderia", "necroterio", "leito_de_uti", "corrimao", "pressao", "geladeira",
			"expositor", "sala_de_provas", "cartorio", "espelho", "epr", "mangueira", "costura", "bandeja", "abrigo", "abrigo_metro", "abrigo_industria",
			"posto_espera", "sala_de_vacina", "sala_de_curativo", "dentista");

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
		for (String coisa : IrNa4S.todas()) {
			List<IrNaCampanha.Achado> l = IrNa4S.nasBuscas(mundo, coisa, PX, PZ, 0);
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum na busca", coisa));
				assertTrue(!PRECISAM.contains(coisa), coisa + " não se acha na busca");
				continue;
			}
			IrNaCampanha.Achado a = l.get(0);
			assertTrue(a.distancia() <= 32000, coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos em (%.0f, %.0f, %.0f) (%d na busca): %s", coisa, a.distancia(), a.ponto()[0],
					a.ponto()[1], a.ponto()[2], l.size(), a.texto()));
		}
		System.out.println("[medida] as buscas da 4S a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(achadas >= IrNa4S.todas().size() - 8, "quase todas as coisas da 4S se acham: " + achadas + " de " + IrNa4S.todas().size());
	}
}
