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
 * AS BUSCAS DO /dd decoracao4a (a frente 4A da decoração parte 3, 10/11/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de
 * relevo dos testes, o do VariedadeTest): a partir da metrópole das rodadas (-2720, -4573), as coisas que o pedido exige se acham dentro das
 * buscas da 4A (a até 32.000): o terminal internacional com a imigração, o free shop e a revistaria; o hangar com o macaco; a base com o
 * rancho, o alojamento e a torre; o galpão do envase (o reator) e o do ensacamento (a ensacadeira); o pé dos silos; a lixeira seletiva. Cada
 * coisa do comando sai na saída com o lugar e a distância (o doc 05). ⚑ O que depende do chão pode cair noutro lugar no jogo: o roteiro usa a
 * busca do jogo e guarda os pontos que ela achou. Nenhuma checagem é de tempo.
 */
class Decoracao4ANasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

	static final Set<String> PRECISAM = Set.of("imigracao", "free_shop", "revistaria", "macaco", "rancho", "alojamento", "torre_da_base", "reator",
			"ensacadeira", "silos", "seletiva_praca");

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
		for (String coisa : IrNa4A.todas()) {
			List<IrNaCampanha.Achado> l = IrNa4A.nasBuscas(mundo, coisa, PX, PZ, 0);
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum na busca", coisa));
				assertTrue(!PRECISAM.contains(coisa), coisa + " não se acha na busca");
				continue;
			}
			IrNaCampanha.Achado a = l.get(0);
			assertTrue(a.distancia() <= (IrNa4A.ateLonge(coisa) ? 48000 : 32000), coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos em (%.0f, %.0f, %.0f) (%d na busca): %s", coisa, a.distancia(), a.ponto()[0],
					a.ponto()[1], a.ponto()[2], l.size(), a.texto()));
		}
		System.out.println("[medida] as buscas da 4A a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(achadas >= IrNa4A.todas().size() - 8, "quase todas as coisas da 4A se acham: " + achadas + " de " + IrNa4A.todas().size());
	}
}
