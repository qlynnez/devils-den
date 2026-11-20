package com.devilsden.atmosfera.vento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.devilsden.atmosfera.vento.CatalogoDoVento.Rajada;

/** As rajadas: Poisson de verdade (o intervalo exponencial, nunca fixo) e nenhuma das 12 últimas. */
class RajadasTest {
	@Test
	void oIntervaloEPoisson() {
		for (double taxa : new double[] {1.5, 3.0, 5.0, 18.0}) {
			Rajadas r = new Rajadas(new Random((long) (taxa * 1000)));
			int n = 20_000;
			double soma = 0;
			double soma2 = 0;
			for (int i = 0; i < n; i++) {
				double x = r.intervalo(taxa);
				assertTrue(x > 0, "um intervalo zero ou negativo");
				soma += x;
				soma2 += x * x;
			}
			double media = soma / n;
			double desvio = Math.sqrt(soma2 / n - media * media);
			double esperado = 1200.0 / taxa;
			assertEquals(esperado, media, 0.05 * esperado, "a média do intervalo com " + taxa + " por minuto");
			double cv = desvio / media;
			System.out.printf(java.util.Locale.ROOT, "[medida] %.1f por minuto: a média %.1f tiques (esperado %.1f), o CV %.3f%n", taxa, media, esperado, cv);
			assertTrue(cv >= 0.9 && cv <= 1.1, "o coeficiente de variação " + cv + " (Poisson: 1) com " + taxa + " por minuto");
		}
	}

	@Test
	void aTaxaPelaForcaAAlturaEATempestade() {
		assertEquals(Rajadas.CALMO, Rajadas.porMinuto("calmo", 0, 0), 1e-9);
		assertEquals(Rajadas.MEDIO, Rajadas.porMinuto("medio", 0, 0), 1e-9);
		assertEquals(Rajadas.AGITADO, Rajadas.porMinuto("agitado", 0, 0), 1e-9);
		assertEquals(Rajadas.MEDIO * 1.5, Rajadas.porMinuto("medio", 1, 0), 1e-9);
		assertEquals(Rajadas.MEDIO + Rajadas.NA_TEMPESTADE, Rajadas.porMinuto("medio", 0, 1), 1e-9);
		assertEquals(Rajadas.MEDIO, Rajadas.porMinuto(null, 0, 0), 1e-9);
	}

	@Test
	void nenhumaDas12UltimasEAs36Aparecem() {
		CatalogoDoVento c = CatalogoDoVentoTest.catalogo();
		for (int caso = 0; caso < 3; caso++) {
			boolean areia = caso == 1;
			boolean deserto = caso == 2;
			Rajadas r = new Rajadas(new Random(99 + caso));
			List<String> saiu = new ArrayList<>();
			Map<String, Integer> vezes = new HashMap<>();
			for (int i = 0; i < 6_000; i++) {
				Rajada x = r.sortear(c.rajadas(), k -> Rajadas.pesoDoTipo(k.tipo(), areia, deserto));
				int de = Math.max(0, saiu.size() - Rajadas.SEM_AS_ULTIMAS);
				assertFalse(saiu.subList(de, saiu.size()).contains(x.id()), "voltou uma das 12 últimas no sorteio " + i);
				saiu.add(x.id());
				vezes.merge(x.id(), 1, Integer::sum);
			}
			assertEquals(36, vezes.size(), "as 36 aparecem (caso " + caso + "): " + vezes);
		}
	}

	@Test
	void naTempestadeDeAreiaMaisAreia() {
		CatalogoDoVento c = CatalogoDoVentoTest.catalogo();
		int comAreiaNormal = contarAreia(c, false, false);
		int comAreiaNaTempestade = contarAreia(c, true, false);
		assertTrue(comAreiaNaTempestade > comAreiaNormal * 1.5, "a com areia: " + comAreiaNormal + " no normal, " + comAreiaNaTempestade
				+ " na tempestade de areia");
	}

	private static int contarAreia(CatalogoDoVento c, boolean areia, boolean deserto) {
		Rajadas r = new Rajadas(new Random(5));
		int n = 0;
		for (int i = 0; i < 6_000; i++) {
			if (r.sortear(c.rajadas(), k -> Rajadas.pesoDoTipo(k.tipo(), areia, deserto)).tipo().equals("com_areia")) {
				n++;
			}
		}
		return n;
	}
}
