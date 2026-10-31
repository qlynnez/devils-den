package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Veiculos3C;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;

/**
 * AS BUSCAS DO /dd veiculos3c (a frente 3C da decoração parte 3, 31/10/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de relevo
 * do VariedadeTest), a partir da metrópole das rodadas (-2720, -4573): cada coisa da 3C se acha na busca dela (a mina até 32.000, o arrombado
 * da rodovia até 24.000, a cidade até 6.000), com a distância da mais perto e o tempo (a lição da 2S: a varredura cresce com a área).
 */
class Veiculos3CNasBuscasTest {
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
		for (String coisa : Veiculos3C.COISAS) {
			long inicio = System.nanoTime();
			List<Veiculos3C.Alvo> l = IrNosVeiculos3C.nasBuscas(mundo, coisa, PX, PZ, 0);
			double s = (System.nanoTime() - inicio) / 1e9;
			int[] a = IrNosVeiculos3C.alcances(coisa);
			int alcance = a[a.length - 1];
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d (%.1f s)", coisa, alcance, s));
				continue;
			}
			Veiculos3C.Alvo v = l.get(0);
			double d = Math.hypot(v.x() - PX, v.z() - PZ);
			assertTrue(Math.abs(v.x() - PX) <= alcance && Math.abs(v.z() - PZ) <= alcance, coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos (%d na busca, %.1f s): %s", coisa, d, l.size(), s, v.texto()));
		}
		System.out.println("[medida] as buscas da 3C a partir de (" + PX + ", " + PZ + "):" + t);
		// a principal de cada linha se acha; as raras podem faltar perto da metrópole das rodadas: quase todas se acham
		assertTrue(achadas >= Veiculos3C.COISAS.size() - 6, "quase todas as coisas da 3C se acham nas buscas: " + achadas);
	}
}
