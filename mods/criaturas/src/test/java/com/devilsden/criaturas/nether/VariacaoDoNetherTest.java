package com.devilsden.criaturas.nether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoPiglin;
import com.devilsden.criaturas.nether.aparencia.VariacaoDoNether;

import org.junit.jupiter.api.Test;

/** A variação pelo UUID (a retexturização, 03/12/2026; a especificação 06, seções 5 e 7.1, com a correção 10 dos críticos). */
class VariacaoDoNetherTest {
	static UUID aleatorio(Random r) {
		return new UUID(r.nextLong(), r.nextLong());
	}

	@Test
	void aMesmaRespostaSempre() {
		UUID u = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
		long m = VariacaoDoNether.mistura(u, "piglin/textura");
		for (int i = 0; i < 1000; i++) {
			assertEquals(m, VariacaoDoNether.mistura(u, "piglin/textura"));
		}
	}

	/** ⚑ Os valores gravados: se mudarem, a cara de todos os mobs dos saves do dono muda. */
	@Test
	void osValoresGravados() {
		String[] us = {"00000000-0000-0000-0000-000000000001", "123e4567-e89b-12d3-a456-426614174000", "f81d4fae-7dec-11d0-a765-00a0c91e6bf6",
				"5a0f1c2e-9b7d-4e3a-8c6f-1d2e3f4a5b6c", "ffffffff-ffff-ffff-ffff-ffffffffffff"};
		long[] mistura = {-408463221404044268L, -7042683911853649764L, -2354528746121582273L, -7548738324033487932L, 487270281120886343L};
		int[] textura = {4, 0, 7, 0, 11};
		int[] presas8 = {0, 2, 0, 5, 6};
		for (int i = 0; i < us.length; i++) {
			UUID u = UUID.fromString(us[i]);
			assertEquals(mistura[i], VariacaoDoNether.mistura(u, "piglin/textura"), us[i]);
			assertEquals(textura[i], VariacaoDoNether.indice(u, "piglin/textura", 12), us[i]);
			assertEquals(presas8[i], VariacaoDoNether.indice(u, "piglin/presas", 8), us[i]);
		}
	}

	@Test
	void indicesUniformes() {
		Random r = new Random(20261203);
		int n = 100_000;
		for (int k : new int[] {8, 12}) {
			int[] c = new int[k];
			for (int i = 0; i < n; i++) {
				c[VariacaoDoNether.indice(aleatorio(r), "teste/indice", k)]++;
			}
			for (int x : c) {
				assertEquals(1.0 / k, x / (double) n, 0.005, "n=" + k);
			}
		}
	}

	@Test
	void chanceECorrelacao() {
		Random r = new Random(20261203);
		int n = 100_000;
		int sim = 0;
		double sa = 0, sb = 0, sab = 0, saa = 0, sbb = 0;
		for (int i = 0; i < n; i++) {
			UUID u = aleatorio(r);
			if (VariacaoDoNether.chance(u, "piglin/tumor", 0.3)) {
				sim++;
			}
			double a = VariacaoDoNether.unidade(u, "piglin/orelha_e");
			double b = VariacaoDoNether.unidade(u, "piglin/orelha_d");
			sa += a;
			sb += b;
			sab += a * b;
			saa += a * a;
			sbb += b * b;
		}
		assertEquals(0.3, sim / (double) n, 0.005);
		double cov = sab / n - (sa / n) * (sb / n);
		double corr = cov / Math.sqrt((saa / n - (sa / n) * (sa / n)) * (sbb / n - (sb / n) * (sb / n)));
		assertTrue(Math.abs(corr) < 0.02, "a correlação " + corr);
	}

	@Test
	void osSaisNaoSeRepetem() {
		Set<String> s = new HashSet<>(AparenciaDoPiglin.SAIS);
		assertEquals(AparenciaDoPiglin.SAIS.size(), s.size());
		Set<Integer> h = new HashSet<>();
		for (String sal : s) {
			assertTrue(h.add(sal.hashCode()), "o hash do sal repete: " + sal);
		}
	}
}
