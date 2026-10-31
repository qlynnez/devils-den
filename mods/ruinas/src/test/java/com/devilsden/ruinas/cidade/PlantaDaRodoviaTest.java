package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/** Os postos da beira da rodovia (M3c2): fora da pista, de frente para ela, na altura do asfalto. */
class PlantaDaRodoviaTest {
	private static final Povoados POVOADOS = new Povoados(123, (x, z) -> false);

	@Test
	void oPostoFicaForaDaPistaDeFrenteParaElaENaAlturaDoAsfalto() {
		Greide plano = new Greide((x, z) -> 70);
		Desgaste desgaste = new Desgaste(POVOADOS);
		int postos = 0;
		double km = 0;
		for (int i = 0; i < 40; i++) {
			double angulo = i * 0.61;
			Povoado a = new Povoado(Povoados.Tipo.VILA, i * 20000, 50000, 110, 1000 + i);
			Povoado b = new Povoado(Povoados.Tipo.VILA, a.x() + (int) (Math.cos(angulo) * 3200), a.z() + (int) (Math.sin(angulo) * 3200), 120, 2000 + i);
			Trecho t = POVOADOS.trecho(a, b);
			km += t.comprimento() / 1000;
			// os postos (a borracharia da 3R, 31/10/2026, fica no fim da lista: o Frente3RTest; aqui, a regra de antes)
			for (Predio p : com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> PlantaDaRodovia.de(t, POVOADOS, plano, desgaste)).predios()) {
				postos++;
				assertEquals(Tipo.POSTO, p.tipo());
				assertEquals(70, p.piso(), "o pátio do posto fica na altura do asfalto");
				double menor = Double.MAX_VALUE;
				for (int x = p.x0(); x <= p.x1(); x++) {
					for (int z = p.z0(); z <= p.z1(); z++) {
						menor = Math.min(menor, Math.abs(Povoados.posicao(t, x + 0.5, z + 0.5).lado()));
					}
				}
				assertTrue(menor >= PlantaDaRodovia.RECUO - 1e-9, "o posto entra na pista: " + menor + " em " + p);
				assertTrue(menor <= PlantaDaRodovia.RECUO + 16, "o posto ficou longe da pista: " + menor + " em " + p);
				// a fachada olha para a pista: andando da fachada para fora, chega-se mais perto dela
				double mx = (p.x0() + p.x1() + 1) / 2.0;
				double mz = (p.z0() + p.z1() + 1) / 2.0;
				double fx = p.frente() == Frente.LESTE ? 1 : p.frente() == Frente.OESTE ? -1 : 0;
				double fz = p.frente() == Frente.SUL ? 1 : p.frente() == Frente.NORTE ? -1 : 0;
				double antes = Math.abs(Povoados.posicao(t, mx, mz).lado());
				double depois = Math.abs(Povoados.posicao(t, mx + fx * 8, mz + fz * 8).lado());
				assertTrue(depois < antes, "a fachada não olha para a pista em " + p);
			}
		}
		System.out.printf("[medida] %.0f km de rodovia: %d postos (1 a cada %.1f km)%n", km, postos, km / Math.max(1, postos));
		assertTrue(postos >= 15, "postos: " + postos);
	}
}
