package com.devilsden.atmosfera.vento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * A queda do vento pelo Medo (o pedido S2: "cai 6 a 12 dB em 2 a 4 s quando o Medo sobe"), o presságio (o vento morre de todo no pôr do
 * sol da noite pesada) e o chamado do crepúsculo (o vento abre espaço). O Medo segue o núcleo: segura e cai à metade a cada 5 s.
 */
class QuedaDoVentoTest {
	static final long MEIA_NOITE = 18_000L;
	static final long MEIO_DIA = 6_000L;

	/** O nível do Medo no cliente: segura {@code segurar} tiques e cai pela meia-vida de 100 tiques (o {@code Medo.decair}). */
	static float medo(float nivel, int segurar, int t) {
		if (t < 0) {
			return 0F;
		}
		if (t <= segurar) {
			return nivel;
		}
		float v = (float) (nivel * Math.pow(0.5, (t - segurar) / 100.0));
		return v < 0.01F ? 0F : v;
	}

	/**
	 * A semente espalhada: o java.util.Random com sementes pequenas seguidas dá o 1º sorteio quase igual (0, 1, 2... saem todos perto
	 * de 0,73), e o teste não varreria o fator do evento. O motor semeia com um long inteiro (o {@code sorte.nextLong()}).
	 */
	static Random sorte(long semente) {
		return new Random((semente + 1) * 0x9E3779B97F4A7C15L);
	}

	@Test
	void oAvisoCai6a12dBEm2a4s() {
		float menorQueda = 99F;
		float maiorQueda = 0F;
		int menorAtaque = 999;
		int maiorAtaque = 0;
		for (int semente = 0; semente < 200; semente++) {
			QuedaDoVento q = new QuedaDoVento(sorte(semente));
			for (int t = 0; t < 40; t++) {
				q.avancar(1.0, 0F, MEIA_NOITE + t);
			}
			assertEquals(0F, q.queda(), 1e-6);
			int chegou = -1;
			float maior = 0;
			for (int t = 0; t < 400; t++) {
				float d = q.avancar(1.0, medo(QuedaDoVento.AVISO, 340, t), MEIA_NOITE + 40 + t);
				maior = Math.max(maior, d);
				if (chegou < 0 && d >= q.alvo() - 1e-4 && q.alvo() >= QuedaDoVento.MIN_DB) {
					chegou = t + 1;
				}
			}
			assertTrue(maior >= 6F && maior <= 12F, "a queda do aviso: " + maior + " dB (semente " + semente + ")");
			assertTrue(chegou >= 40 && chegou <= 80, "o ataque: " + chegou + " tiques (semente " + semente + ")");
			menorQueda = Math.min(menorQueda, maior);
			maiorQueda = Math.max(maiorQueda, maior);
			menorAtaque = Math.min(menorAtaque, chegou);
			maiorAtaque = Math.max(maiorAtaque, chegou);
		}
		System.out.printf(java.util.Locale.ROOT, "[medida] o aviso (0,85), 200 sementes: de %.2f a %.2f dB, o ataque de %d a %d tiques%n",
				menorQueda, maiorQueda, menorAtaque, maiorAtaque);
		assertTrue(maiorQueda - menorQueda > 1F, "dois avisos caem igual: o fator do evento não variou");
	}

	@Test
	void aQuedaSemCacadaEaVolta() {
		QuedaDoVento q = new QuedaDoVento(new Random(1));
		float maior = 0;
		for (int t = 0; t < 2_400; t++) {
			// o alarme falso do diretor: 0,7 segurado 4 a 8 s (aqui 6 s)
			float d = q.avancar(1.0, medo(0.7F, 120, t), MEIA_NOITE + t);
			maior = Math.max(maior, d);
		}
		assertTrue(maior >= 6F && maior <= 12F, "a queda sem caçada: " + maior);
		assertEquals(0F, q.queda(), 1e-6, "o vento voltou de todo");
		assertEquals(1F, q.ganho(), 1e-6);
	}

	@Test
	void nuncaMaisDe12dBForaDoPresságio() {
		QuedaDoVento q = new QuedaDoVento(new Random(2));
		Random r = new Random(3);
		float m = 0F;
		for (int t = 0; t < 24_000; t++) {
			if (r.nextInt(40) == 0) {
				m = r.nextFloat();
			}
			m *= 0.993F;
			long hora = 13_000 + (t % 9_000);
			float d = q.avancar(1.0, m, hora);
			assertTrue(d <= 12F + 1e-4, "a queda passou de 12 dB à noite: " + d + " com o Medo " + m);
		}
		// a caçada perto e intensa (1,0) à meia-noite: no máximo 12
		QuedaDoVento p = new QuedaDoVento(new Random(4));
		for (int t = 0; t < 400; t++) {
			assertTrue(p.avancar(1.0, 1F, MEIA_NOITE + t) <= 12F + 1e-4);
		}
		assertTrue(p.ganho() > 0.2F);
	}

	@Test
	void oPresságioMataOVento() {
		int menor = 999;
		int maior = 0;
		for (int semente = 0; semente < 50; semente++) {
			QuedaDoVento q = new QuedaDoVento(sorte(semente));
			for (int t = 0; t < 40; t++) {
				q.avancar(1.0, 0F, 11_960 + t);
			}
			int morreu = -1;
			for (int t = 0; t < 600; t++) {
				q.avancar(1.0, 0.9F, 12_000 + t);
				if (morreu < 0 && q.ganho() == 0F) {
					morreu = t + 1;
				}
			}
			assertTrue(morreu > 0 && morreu <= 100, "o vento morreu em " + morreu + " tiques (semente " + semente + ")");
			menor = Math.min(menor, morreu);
			maior = Math.max(maior, morreu);
			assertEquals(QuedaDoVento.Fonte.PRESSAGIO, q.fonte());
			// depois dos 30 s, o Medo cai e o vento volta
			for (int t = 0; t < 1_200; t++) {
				q.avancar(1.0, medo(0.9F, 0, t), 12_600 + t);
			}
			assertEquals(0F, q.queda(), 1e-6, "o vento não voltou depois do presságio");
		}
		System.out.printf("[medida] o presságio, 50 sementes: o vento morreu em %d a %d tiques%n", menor, maior);
	}

	@Test
	void oChamadoDoCrepusculo() {
		for (long dia = 0; dia < 60; dia++) {
			long base = dia * 24_000L;
			QuedaDoVento q = new QuedaDoVento(new Random(dia));
			float em11500 = -1;
			float em11800 = -1;
			for (int r = 11_000; r <= 12_200; r++) {
				float d = q.avancar(1.0, 0F, base + r);
				if (r == 11_500) {
					em11500 = d;
				}
				if (r == 11_800) {
					em11800 = d;
				}
			}
			assertEquals(0F, em11500, 1e-6, "às 11.500 (dia " + dia + ")");
			assertTrue(em11800 >= 4F - 1e-3 && em11800 <= 8F + 1e-3, "às 11.800: " + em11800 + " dB (dia " + dia + ")");
			assertEquals(0F, q.queda(), 1e-6, "às 12.200 (dia " + dia + ")");
		}
		assertTrue(QuedaDoVento.chamado(11_800) != QuedaDoVento.chamado(24_000 + 11_800) || QuedaDoVento.chamado(11_800)
				!= QuedaDoVento.chamado(48_000 + 11_800), "o chamado igual em 3 dias seguidos");
	}

	@Test
	void deDiaSemMedoNada() {
		QuedaDoVento q = new QuedaDoVento(new Random(5));
		for (int t = 0; t < 2_000; t++) {
			assertEquals(0F, q.avancar(1.0, 0F, MEIO_DIA + t), 1e-6);
		}
		assertEquals(1F, q.ganho(), 1e-6);
	}

	@Test
	void aPausaNaoMexe() {
		QuedaDoVento q = new QuedaDoVento(new Random(6));
		q.avancar(1.0, 0F, MEIA_NOITE);
		for (int t = 0; t < 200; t++) {
			assertEquals(0F, q.avancar(0.0, 0.85F, MEIA_NOITE), 1e-6, "a queda andou com o relógio parado");
		}
	}
}
