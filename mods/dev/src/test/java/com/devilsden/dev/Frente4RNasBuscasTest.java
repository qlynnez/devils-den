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
 * AS BUSCAS DO /dd decoracao4r (a frente 4R da decoração parte 3, 10/11/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de
 * relevo dos testes, o do VariedadeTest): a partir da metrópole das rodadas (-2720, -4573), as coisas da 4R se acham dentro das buscas (a até
 * 32.000; o fio e o terceiro trilho, a até 6.000); cada coisa sai na saída com o lugar e a distância (o doc 05 e o roteiro d3-4r). ⚑ O que
 * depende do chão pode cair noutro lugar no jogo: o roteiro usa a busca do jogo. Nenhuma checagem é de tempo.
 */
class Frente4RNasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

	/**
	 * As que o roteiro precisa: as da cidade e da rua (a metrópole das rodadas e as vilas de perto; no jogo, todas se acharam) e a pista de
	 * obstáculos. As das bases e da indústria dependem do chão (o sítio), e o mundo dos testes não é o do jogo: as macas (5% das bases, só na
	 * barraca hospital) não se acharam a até 32.000 no 1º build com este teste (12/11/2026), nem no jogo a pista, o pórtico, as macas e o
	 * extintor dos tanques (a rodada d3-4r_b): ficam na medida, não na exigência.
	 */
	static final Set<String> PRECISAM = Set.of("garagem", "posto", "giratoria", "gaiola", "torre", "heliponto", "tabela", "cabine", "skate", "fita_de_pregos",
			"pilha", "pilarete", "vala_pista", "vala_calcada", "pipa_poste", "pista_de_obstaculos");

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
		List<String> faltam = new java.util.ArrayList<>();
		for (String coisa : IrNa4R.COISAS) {
			List<IrNaCampanha.Achado> l = IrNa4R.nasBuscas(mundo, coisa, PX, PZ, 0);
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum", coisa));
				if (PRECISAM.contains(coisa)) {
					faltam.add(coisa);
				}
				continue;
			}
			IrNaCampanha.Achado a = l.get(0);
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos em (%.0f, %.0f, %.0f) (%d na busca): %s", coisa, a.distancia(), a.ponto()[0],
					a.ponto()[1], a.ponto()[2], l.size(), a.texto()));
		}
		System.out.println("[medida] as buscas da 4R a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(faltam.isEmpty(), "não se acham nas buscas: " + faltam);
		assertTrue(achadas >= IrNa4R.COISAS.size() - 14, "quase todas as coisas da 4R se acham: " + achadas + " de " + IrNa4R.COISAS.size());
	}
}
