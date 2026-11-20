package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.Map;

import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.goals.caca.JeitoDaCaca;
import com.devilsden.criaturas.goals.caca.NumerosDaCaca;

import org.junit.jupiter.api.Test;

/**
 * OS NÚMEROS DA CAÇA pela semente, em 10.000 sementes (a V4, pacote 1; a {@code lista-v4p1.md}, M-02, M-08, M-09, M-11, T-01 a T-05): cada
 * número dentro da faixa, a mesma semente dá os mesmos números, as fatias dos temperamentos (cada um de 5 a 35%, a silenciosa de 5 a 10%),
 * nenhum número igual em todas (nada com cara de padrão) e a conta da velocidade (blocos/s ≈ 43,2 × s²).
 */
class NumerosDaCacaTest {
	static final int N = 10_000;

	static NumerosDaCaca de(long semente) {
		return NumerosDaCaca.de(Genomas.sortear(semente));
	}

	@Test
	void asFaixas() {
		double golpeMin = 99, golpeMax = -1, cacaMin = 99, cacaMax = -1;
		for (long s = 0; s < N; s++) {
			long semente = Genomas.mistura(s * 7919L + 13L);
			NumerosDaCaca n = de(semente);
			assertTrue(n.golpe() >= NumerosDaCaca.GOLPE_MIN && n.golpe() <= NumerosDaCaca.GOLPE_MAX, "o golpe: " + n.golpe());
			assertTrue(n.memoria() >= 120 && n.memoria() <= 240, "a memória de 6 a 12 s: " + n.memoria());
			assertTrue(n.distanciaDePerder() >= 20.0 && n.distanciaDePerder() <= 32.0, "perder de 20 a 32: " + n.distanciaDePerder());
			assertTrue(n.presenca() >= 400 && n.presenca() <= 800, "a presença de 20 a 40 s: " + n.presenca());
			assertTrue(n.caca() >= 5.0 - 1.0E-9 && n.caca() <= 5.8 + 1.0E-9, "a caça de 5,0 a 5,8: " + n.caca());
			assertTrue(n.freioNaLuz() >= 0.30 && n.freioNaLuz() <= 0.50, "o freio na luz: " + n.freioNaLuz());
			double naLuz = n.cacaNaLuz(true);
			assertTrue(naLuz >= n.caca() * 0.5 - 1.0E-9 && naLuz <= n.caca() * 0.7 + 1.0E-9, "na luz, −30 a −50%: " + naLuz);
			assertTrue(n.bote() >= 7.0 && n.bote() <= 7.5, "o bote: " + n.bote());
			assertTrue(n.busca() >= 3.5 && n.busca() <= 4.0, "a busca: " + n.busca());
			assertTrue(n.rondar() >= 2.5 && n.rondar() <= 3.0, "rondar: " + n.rondar());
			assertTrue(n.bote() > n.caca() && n.caca() > n.busca() && n.busca() > n.rondar(), "o bote > a caça > a busca > rondar");
			if (n.jeito() == JeitoDaCaca.CORREDORA) {
				assertEquals(120, n.memoria(), "a corredora perde em 6 s");
				assertEquals(5.8, n.caca(), 1.0E-9);
			}
			if (n.jeito() == JeitoDaCaca.PACIENTE) {
				assertEquals(5.0, n.caca(), 1.0E-9);
			}
			assertEquals(n, de(semente), "a mesma semente, os mesmos números");
			golpeMin = Math.min(golpeMin, n.golpe());
			golpeMax = Math.max(golpeMax, n.golpe());
			cacaMin = Math.min(cacaMin, n.caca());
			cacaMax = Math.max(cacaMax, n.caca());
		}
		assertTrue(golpeMin < 3.2 && golpeMax > 5.8, "o golpe varia de verdade: " + golpeMin + " a " + golpeMax);
		assertTrue(cacaMin < 5.05 && cacaMax > 5.75, "a caça varia de verdade: " + cacaMin + " a " + cacaMax);
	}

	@Test
	void asFatiasDosTemperamentos() {
		Map<JeitoDaCaca, Integer> conta = new EnumMap<>(JeitoDaCaca.class);
		for (long s = 0; s < N; s++) {
			Genoma g = Genomas.sortear(Genomas.mistura(s + 1L));
			JeitoDaCaca j = JeitoDaCaca.de(g);
			assertEquals(JeitoDaCaca.de(g.temperamento()), j, "o jeito é o gene da V2");
			conta.merge(j, 1, Integer::sum);
		}
		assertEquals(0, conta.getOrDefault(JeitoDaCaca.COMUM, 0), "com a Q26 ligada, nenhuma sem temperamento");
		for (JeitoDaCaca j : JeitoDaCaca.values()) {
			if (j == JeitoDaCaca.COMUM) {
				continue;
			}
			double fatia = conta.getOrDefault(j, 0) / (double) N;
			assertTrue(fatia >= 0.05 && fatia <= 0.35, j + ": " + fatia);
		}
		double silenciosa = conta.getOrDefault(JeitoDaCaca.SILENCIOSA, 0) / (double) N;
		assertTrue(silenciosa >= 0.05 && silenciosa <= 0.10, "a silenciosa de 5 a 10%: " + silenciosa);
	}

	@Test
	void aContaDaVelocidade() {
		assertEquals(0.3402, NumerosDaCaca.atributoPara(5.0), 1.0E-4, "5,0 blocos/s");
		assertEquals(0.3664, NumerosDaCaca.atributoPara(5.8), 1.0E-4, "5,8 blocos/s");
		assertEquals(0.4025, NumerosDaCaca.atributoPara(7.0), 1.0E-4, "o bote");
		assertEquals(1.0, NumerosDaCaca.modificador(5.0, NumerosDaCaca.atributoPara(5.0)), 1.0E-9);
		Genoma g = Genomas.sortear(42L);
		double atributo = 0.34 * g.velocidade();
		double s = NumerosDaCaca.modificador(5.4, atributo) * atributo;
		assertEquals(5.4, NumerosDaCaca.BLOCOS_POR_S2 * s * s, 1.0E-9, "o modificador dá a velocidade pedida com qualquer genoma");
	}
}
