package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.Saude2S;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;

/**
 * AS BUSCAS DO /dd saude2s (a frente 2S da decoração parte 3, 30/10/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de relevo
 * dos testes, o do VariedadeTest e do Veiculos2CNasBuscasTest): a partir da metrópole das rodadas (-2720, -4573), cada coisa da 2S acha a mais
 * perto dentro das buscas (2.000, 6.000, 16.000 e 32.000); o lugar e a distância vão para a saída e para o doc 05. ⚑ O que depende do chão (as
 * bases: o sítio e o porte medem o chão de verdade) pode cair noutro lugar no jogo: o roteiro usa a busca do jogo (o /dd saude2s ir) e guarda
 * os pontos que ela achou. Nenhuma checagem é de tempo.
 */
class Saude2SNasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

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
		int alcance = IrNaSaude2S.ALCANCES[IrNaSaude2S.ALCANCES.length - 1];
		for (String coisa : Saude2S.COISAS) {
			List<Saude2S.Alvo> l = IrNaSaude2S.nasBuscas(mundo, coisa, PX, PZ, 0, IrNaSaude2S.ALCANCES);
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d", coisa, alcance));
				continue;
			}
			Saude2S.Alvo a = l.get(0);
			double d = Math.hypot(a.x() - PX, a.z() - PZ);
			assertTrue(Math.abs(a.x() - PX) <= alcance && Math.abs(a.z() - PZ) <= alcance, coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos (%d na busca): %s", coisa, d, l.size(), a.texto()));
		}
		System.out.println("[medida] as buscas da 2S a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(achadas >= Saude2S.COISAS.size() - 3, "quase todas as coisas da 2S se acham nas buscas: " + achadas + " de " + Saude2S.COISAS.size());
	}
}
