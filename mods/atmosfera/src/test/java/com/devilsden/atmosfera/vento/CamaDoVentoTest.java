package com.devilsden.atmosfera.vento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.atmosfera.vento.CamaDoVento.Tocando;
import com.devilsden.atmosfera.vento.CatalogoDoVento.Segmento;

/**
 * A cama no tempo: o sorteio sem os 4 últimos e sem repetir o par (a regra que a prova do pacote 1 pediu), e o cruzamento de 80 tiques
 * do arquivo com a noite mexendo no tom, sem buraco.
 */
class CamaDoVentoTest {
	static final String ERMO = "devilsden_terra:ermo_de_pedra";

	@Test
	void nenhumDosQuatroUltimosNemOPar() {
		CatalogoDoVento c = CatalogoDoVentoTest.catalogo();
		for (String bioma : c.paleta().keySet()) {
			CamaDoVento cama = new CamaDoVento(c.cruzamentoTiques(), new Random(bioma.hashCode()));
			Map<String, Double> pesos = c.pesos(bioma, false);
			List<String> saiu = new ArrayList<>();
			Map<String, String> depoisDe = new HashMap<>();
			Map<String, Integer> vezes = new HashMap<>();
			for (int i = 0; i < 10_000; i++) {
				String s = cama.sortear(c.cama(), pesos).id();
				for (int k = Math.max(0, saiu.size() - CamaDoVento.SEM_OS_ULTIMOS); k < saiu.size(); k++) {
					assertNotEquals(saiu.get(k), s, "voltou um dos 4 últimos no sorteio " + i + " (" + bioma + ")");
				}
				if (!saiu.isEmpty()) {
					String anterior = saiu.get(saiu.size() - 1);
					assertNotEquals(depoisDe.get(anterior), s, "o par " + anterior + " → " + s + " repetiu no sorteio " + i + " (" + bioma + ")");
					depoisDe.put(anterior, s);
				}
				saiu.add(s);
				vezes.merge(s, 1, Integer::sum);
			}
			assertEquals(24, vezes.size(), "os 24 aparecem em " + bioma + " (um zero na medida é defeito): " + vezes);
			int menor = vezes.values().stream().mapToInt(Integer::intValue).min().orElse(0);
			int maior = vezes.values().stream().mapToInt(Integer::intValue).max().orElse(0);
			System.out.printf("[medida] %s: 10.000 sorteios, o mais raro %d vezes, o mais comum %d%n", bioma, menor, maior);
			assertTrue(menor >= 100, "o mais raro saiu " + menor + " vezes em 10.000 (" + bioma + ")");
		}
	}

	@Test
	void naTempestadeNenhumCalmo() {
		CatalogoDoVento c = CatalogoDoVentoTest.catalogo();
		CamaDoVento cama = new CamaDoVento(c.cruzamentoTiques(), new Random(7));
		Map<String, Double> pesos = c.pesos(ERMO, true);
		for (int i = 0; i < 2_000; i++) {
			assertNotEquals("calmo", cama.sortear(c.cama(), pesos).forca(), "o calmo saiu na tempestade, sorteio " + i);
		}
	}

	@Test
	void oCruzamentoDe80TiquesDoArquivoSemBuraco() {
		CatalogoDoVento c = CatalogoDoVentoTest.catalogo();
		Random r = new Random(20261120L);
		CamaDoVento cama = new CamaDoVento(c.cruzamentoTiques(), r);
		Map<String, Double> pesos = c.pesos(ERMO, false);
		Set<String> diferentes = new HashSet<>();
		int segmentos = 0;
		double cruzMin = Double.MAX_VALUE;
		double cruzMax = 0;
		// 10 min de jogo: o tom de fora desce de 1 a 0,87 no meio (a noite entrando) e sobe de novo
		for (int t = 0; t < 12_000; t++) {
			float tomDeFora = t < 4_000 ? 1F : t < 6_000 ? 1F - 0.13F * (t - 4_000) / 2_000F : t < 9_000 ? 0.87F : 0.87F + 0.13F * (t - 9_000) / 3_000F;
			Tocando antes = cama.atual();
			Tocando novo = cama.avancar(1.0, tomDeFora, c.cama(), pesos);
			if (novo != null) {
				segmentos++;
				diferentes.add(novo.segmento().id());
				if (antes != null) {
					double falta = antes.falta();
					cruzMin = Math.min(cruzMin, falta);
					cruzMax = Math.max(cruzMax, falta);
				}
			}
			assertFalse(cama.tocando().isEmpty(), "um buraco: nada tocando no tique " + t);
			assertTrue(cama.tocando().size() <= 2, "mais de 2 segmentos juntos no tique " + t);
			for (Tocando k : cama.tocando()) {
				assertTrue(k.tomDoPar() >= CamaDoVento.TOM_DO_PAR_MIN && k.tomDoPar() <= CamaDoVento.TOM_DO_PAR_MAX);
			}
		}
		System.out.printf(java.util.Locale.ROOT, "[medida] a cama em 10 min: %d segmentos, %d diferentes, o cruzamento de %.2f a %.2f tiques do arquivo%n",
				segmentos, diferentes.size(), cruzMin, cruzMax);
		// o próximo entra no 1º tique com ≤ 80 do arquivo faltando: no máximo um passo (o tom, até 1,05) abaixo de 80
		assertTrue(cruzMin >= 80.0 - 1.06 && cruzMax <= 80.0, "o cruzamento em tiques do arquivo: de " + cruzMin + " a " + cruzMax);
		assertTrue(segmentos >= 15 && segmentos <= 40, "segmentos em 10 min: " + segmentos);
		assertTrue(diferentes.size() >= 15 && diferentes.size() <= 24, "diferentes em 10 min: " + diferentes.size());
	}

	@Test
	void comOJogoPausadoNadaAndaNemComeca() {
		CatalogoDoVento c = CatalogoDoVentoTest.catalogo();
		CamaDoVento cama = new CamaDoVento(c.cruzamentoTiques(), new Random(3));
		Map<String, Double> pesos = c.pesos(ERMO, false);
		Tocando primeiro = cama.avancar(1.0, 1F, c.cama(), pesos);
		assertNotNull(primeiro);
		// anda até faltar pouco para o cruzamento
		while (primeiro.falta() > c.cruzamentoTiques() + 2) {
			assertNull(cama.avancar(1.0, 1F, c.cama(), pesos));
		}
		double cabeca = primeiro.cabeca();
		// a pausa: o relógio do motor manda dt = 0 (o RelogioDoVento): 10 min parado
		for (int i = 0; i < 12_000; i++) {
			assertNull(cama.avancar(0.0, 1F, c.cama(), pesos), "um segmento começou com o jogo pausado");
		}
		assertEquals(cabeca, primeiro.cabeca(), 1e-9, "a cabeça andou na pausa");
		assertEquals(1, cama.sorteios());
	}

	@Test
	void aParadaGuardaAMemoria() {
		CatalogoDoVento c = CatalogoDoVentoTest.catalogo();
		CamaDoVento cama = new CamaDoVento(c.cruzamentoTiques(), new Random(11));
		Map<String, Double> pesos = c.pesos(ERMO, false);
		Segmento a = cama.avancar(1.0, 1F, c.cama(), pesos).segmento();
		cama.parar();
		assertEquals(1, cama.acabados().size());
		assertTrue(cama.tocando().isEmpty());
		Segmento b = cama.avancar(1.0, 1F, c.cama(), pesos).segmento();
		assertNotEquals(a.id(), b.id(), "a volta do vento repetiu o último");
	}
}
