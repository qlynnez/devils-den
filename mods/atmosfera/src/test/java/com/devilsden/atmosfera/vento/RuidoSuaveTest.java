package com.devilsden.atmosfera.vento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** O ruído suave do assobio: cobre a faixa (o tom de 0,8 a 1,3 e o volume de 0 a 0,4 de verdade), sem pulo, e a mesma semente repete. */
class RuidoSuaveTest {
	@Test
	void cobreAFaixaSemPuloEm10Minutos() {
		for (long semente = 1; semente <= 6; semente++) {
			for (double periodoS : new double[] {8.0, 12.0, 20.0}) {
				RuidoSuave r = new RuidoSuave(semente * 7919L, periodoS * 20.0);
				double menor = 1;
				double maior = 0;
				double passoMaior = 0;
				double antes = r.valor(0);
				for (int t = 1; t <= 12_000; t++) {
					double v = r.valor(t);
					assertTrue(v >= 0.0 && v <= 1.0, "fora de [0, 1]: " + v);
					menor = Math.min(menor, v);
					maior = Math.max(maior, v);
					passoMaior = Math.max(passoMaior, Math.abs(v - antes));
					antes = v;
				}
				String caso = "semente " + semente + ", período " + periodoS + " s";
				System.out.printf(java.util.Locale.ROOT, "[medida] o ruído, %s: de %.3f a %.3f, o maior passo %.4f%n", caso, menor, maior, passoMaior);
				assertTrue(menor < 0.1, caso + ": o mínimo " + menor);
				assertTrue(maior > 0.9, caso + ": o máximo " + maior);
				assertTrue(passoMaior <= 0.03, caso + ": o maior passo por tique " + passoMaior);
			}
		}
	}

	@Test
	void aMesmaSementeAMesmaCurva() {
		RuidoSuave a = new RuidoSuave(42L, 200.0);
		RuidoSuave b = new RuidoSuave(42L, 200.0);
		RuidoSuave c = new RuidoSuave(43L, 200.0);
		int iguais = 0;
		for (int t = 0; t < 2_000; t += 7) {
			assertEquals(a.valor(t), b.valor(t), 0.0);
			if (Math.abs(a.valor(t) - c.valor(t)) < 1e-9) {
				iguais++;
			}
		}
		assertTrue(iguais < 5, "a semente 43 deu a mesma curva da 42");
		assertNotEquals(a.valor(1234.5), c.valor(1234.5));
	}
}
