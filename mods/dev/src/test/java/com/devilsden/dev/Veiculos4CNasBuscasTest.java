package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Veiculos4C;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;

/**
 * AS BUSCAS DO /dd veiculos4c (a frente 4C da decoração parte 3, 05/11/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de relevo
 * do VariedadeTest), a partir da metrópole das rodadas (-2720, -4573): cada coisa da 4C se acha na busca dela (as bases, as minas e os
 * aeroportos, as delegacias, os quartéis e o resgate até 48.000, a calçada até 24.000), com a distância da mais perto e o tempo (a
 * lição da 2S: a varredura cresce com a área; o limite de cada busca: 64.000 travou o servidor). TODAS se acham, menos as RARÍSSIMAS (⛑
 * 06/11/2026: o auto-escada erguido até a janela, a 1 em 40 quartéis da metrópole, e o shelter apeado, em 18% das bases, não estão a até
 * 48.000 da metrópole das rodadas; o Frente4CTest acha os da amostra dos mundos 11 e 22; a foto deles é a da vitrine). O roteiro d3-4c leva a
 * câmera ao ponto achado aqui e a busca do jogo parte de lá.
 */
class Veiculos4CNasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	/** As que a busca não precisa alcançar (a foto delas é a da vitrine, VitrineDa4C). */
	static final java.util.Set<String> RARISSIMAS = java.util.Set.of("auto_escada_janela", "shelter_apeado");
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
		java.util.List<String> faltam = new java.util.ArrayList<>();
		for (String coisa : Veiculos4C.COISAS) {
			long inicio = System.nanoTime();
			List<Veiculos4C.Alvo> l = IrNosVeiculos4C.nasBuscas(mundo, coisa, PX, PZ, 0);
			double s = (System.nanoTime() - inicio) / 1e9;
			int[] a = IrNosVeiculos4C.alcances(coisa);
			int alcance = a[a.length - 1];
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d (%.1f s)", coisa, alcance, s));
				if (!RARISSIMAS.contains(coisa)) {
					faltam.add(coisa);
				}
				continue;
			}
			Veiculos4C.Alvo v = l.get(0);
			double d = Math.hypot(v.x() - PX, v.z() - PZ);
			assertTrue(Math.abs(v.x() - PX) <= alcance && Math.abs(v.z() - PZ) <= alcance, coisa + " além da busca");
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos (%d na busca, %.1f s): %s", coisa, d, l.size(), s, v.texto()));
		}
		System.out.println("[medida] as buscas da 4C a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(faltam.isEmpty(), "cada coisa da 4C (menos as raríssimas) se acha na busca dela: faltam " + faltam);
	}
}
