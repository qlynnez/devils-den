package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Veiculos2C;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;

/**
 * AS BUSCAS DO /dd veiculos2c (a frente 2C da decoração parte 3, 30/10/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de relevo
 * dos testes, o do VariedadeTest e do Rua2RNasBuscasTest): a partir da metrópole das rodadas (-2720, -4573), cada coisa da 2C acha a mais perto
 * dentro das buscas (2.000, 6.000, 16.000 e 32.000); o lugar e a distância vão para a saída e para o doc 05. ⚑ O que depende do chão (o pátio
 * do aeroporto, os lotes) pode cair noutro lugar no jogo: o roteiro usa a busca do jogo (o /dd veiculos2c ir) e guarda os pontos que ela achou.
 * Nenhuma checagem é de tempo.
 */
class Veiculos2CNasBuscasTest {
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
		int alcance = IrNosVeiculos2C.ALCANCES[IrNosVeiculos2C.ALCANCES.length - 1];
		for (String coisa : Veiculos2C.COISAS) {
			List<Veiculos2C.Alvo> l = IrNosVeiculos2C.nasBuscas(mundo, coisa, PX, PZ, 0);
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d", coisa, alcance));
				continue;
			}
			Veiculos2C.Alvo a = l.get(0);
			double d = Math.hypot(a.x() - PX, a.z() - PZ);
			assertTrue(Math.abs(a.x() - PX) <= alcance && Math.abs(a.z() - PZ) <= alcance, coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos (%d na busca): %s", coisa, d, l.size(), a.texto()));
		}
		System.out.println("[medida] as buscas da 2C a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(achadas >= Veiculos2C.COISAS.size() - 4, "quase todas as coisas da 2C se acham nas buscas");
	}
}
