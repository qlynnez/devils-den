package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/** A planta da vila e o estrago dos prédios conferem com a proposta do M3b (04/10/2026). */
class PlantaDaVilaTest {
	private static final Povoados POVOADOS = new Povoados(77, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};
	private static final Povoado VILA = new Povoado(Povoados.Tipo.VILA, 1000, 2000, 130, 4242);
	/** Uma rodovia passando pela vila de sudoeste a nordeste, até o centro. */
	private static final Trecho RODOVIA = POVOADOS.trecho(new Povoado(Povoados.Tipo.VILA, -1500, 300, 100, 1), VILA);

	private static Greide terreno() {
		return new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
	}

	private static PlantaDaVila planta() {
		return PlantaDaVila.de(VILA, POVOADOS, terreno(), List.of(RODOVIA), PESOS);
	}

	@Test
	void mesmaVilaMesmaPlanta() {
		PlantaDaVila a = planta();
		PlantaDaVila b = planta();
		assertEquals(a.predios(), b.predios());
		assertEquals(a.explosoes(), b.explosoes());
		assertEquals(a.ruas().size(), b.ruas().size());
	}

	@Test
	void temRuasPracaEPredios() {
		PlantaDaVila p = planta();
		Map<Tipo, Integer> tipos = new TreeMap<>();
		for (Predio predio : p.predios()) {
			tipos.merge(predio.tipo(), 1, Integer::sum);
		}
		System.out.printf("[medida] vila de raio %d: %d ruas, %d explosões, prédios %s%n", VILA.raio(), p.ruas().size(),
				p.explosoes().size(), tipos);
		assertEquals(1, tipos.getOrDefault(Tipo.PRACA, 0));
		assertTrue(p.ruas().size() >= 8, "ruas: " + p.ruas().size());
		int construidos = tipos.getOrDefault(Tipo.CASA, 0) + tipos.getOrDefault(Tipo.SOBRADO, 0) + tipos.getOrDefault(Tipo.ESQUELETO, 0);
		assertTrue(construidos >= 20 && construidos <= 120, "prédios: " + construidos);
	}

	@Test
	void prediosNaoSeEncostamNemSaemDoCirculo() {
		List<Predio> predios = planta().predios();
		for (int i = 0; i < predios.size(); i++) {
			Predio a = predios.get(i);
			for (int[] c : new int[][] {{a.x0(), a.z0()}, {a.x1(), a.z0()}, {a.x0(), a.z1()}, {a.x1(), a.z1()}}) {
				assertTrue(Math.hypot(c[0] - VILA.x(), c[1] - VILA.z()) <= VILA.raio(), "fora do círculo: " + a);
			}
			for (int j = i + 1; j < predios.size(); j++) {
				assertFalse(a.encosta(predios.get(j).x0(), predios.get(j).z0(), predios.get(j).x1(), predios.get(j).z1(), 0),
						"encostados: " + a + " e " + predios.get(j));
			}
		}
	}

	@Test
	void nenhumPredioNaRuaNemNaRodovia() {
		PlantaDaVila p = planta();
		for (Predio predio : p.predios()) {
			if (predio.tipo() == Tipo.PRACA) {
				continue;
			}
			for (int x = predio.x0(); x <= predio.x1(); x++) {
				for (int z = predio.z0(); z <= predio.z1(); z++) {
					for (Trecho rua : p.ruas()) {
						double lado = Math.abs(Povoados.posicao(rua, x + 0.5, z + 0.5).lado());
						assertTrue(lado > PlantaDaVila.MEIA_RUA + 0.5, "prédio na rua: " + predio + " em " + x + "," + z);
					}
					assertTrue(Math.abs(Povoados.posicao(RODOVIA, x + 0.5, z + 0.5).lado()) > 7, "prédio na rodovia: " + predio);
				}
			}
		}
	}

	@Test
	void asEsquinasRespeitamASubidaEOCentroFicaNaAlturaDaVila() {
		Greide g = terreno();
		PlantaDaVila p = PlantaDaVila.de(VILA, POVOADOS, g, List.of(RODOVIA), PESOS);
		for (Trecho rua : p.ruas()) {
			double subida = Math.abs(g.alturaDoNo(rua.b()) - g.alturaDoNo(rua.a())) / rua.comprimento();
			assertTrue(subida <= Greide.INCLINACAO_MAXIMA + 1e-6, "rua íngreme: " + subida);
			if (rua.a().equals(VILA)) {
				assertEquals(g.alturaDoNo(VILA), g.altura(rua, 0), 1e-9);
			}
		}
	}

	@Test
	void oPisoDoPredioFicaUmAcimaDaRuaDaFrente() {
		Greide g = terreno();
		PlantaDaVila p = PlantaDaVila.de(VILA, POVOADOS, g, List.of(RODOVIA), PESOS);
		int conferidos = 0;
		for (Predio predio : p.predios()) {
			if (predio.tipo() == Tipo.PRACA) {
				continue;
			}
			// o meio da fachada e a rua mais perto dele
			double fx = switch (predio.frente()) {
				case OESTE -> predio.x0() - 0.5;
				case LESTE -> predio.x1() + 1.5;
				default -> (predio.x0() + predio.x1() + 1) / 2.0;
			};
			double fz = switch (predio.frente()) {
				case NORTE -> predio.z0() - 0.5;
				case SUL -> predio.z1() + 1.5;
				default -> (predio.z0() + predio.z1() + 1) / 2.0;
			};
			// a rua da frente: paralela à fachada, a 1 bloco dela (o quintal) mais a meia rua
			boolean fachadaEmZ = predio.frente() == Predio.Frente.OESTE || predio.frente() == Predio.Frente.LESTE;
			Trecho melhor = null;
			Povoados.Posicao pos = null;
			for (Trecho rua : p.ruas()) {
				boolean ruaNorteSul = rua.a().x() == rua.b().x();
				Povoados.Posicao q = Povoados.posicao(rua, fx, fz);
				if (ruaNorteSul == fachadaEmZ && Math.abs(q.lado()) < 7 && (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado()))) {
					pos = q;
					melhor = rua;
				}
			}
			if (melhor == null) {
				continue;
			}
			int esperado = (int) Math.floor(g.altura(melhor, pos.estacao())) + 1;
			assertTrue(Math.abs(predio.piso() - esperado) <= 1, "piso " + predio.piso() + " e a rua pede " + esperado);
			conferidos++;
		}
		assertTrue(conferidos > 10);
	}

	@Test
	void paredeNuncaFicaPenduradaSobreAExplosao() {
		Estrago estrago = new Estrago(new Desgaste(POVOADOS));
		Predio p = new Predio(Tipo.SOBRADO, 0, 0, 13, 11, 4, 70, Predio.Estilo.CONCRETO, Predio.Frente.NORTE, 0.9, 5);
		List<Explosao> explosoes = List.of(new Explosao(6, 76, 0, 6));
		int cortadas = 0;
		for (int x = p.x0(); x <= p.x1(); x++) {
			for (int z = p.z0(); z <= p.z1(); z++) {
				int h = estrago.alturaDaParede(p, x, z, explosoes);
				Explosao e = explosoes.get(0);
				double d = e.distancia(x, z);
				double raioMinimo = e.raio() * 0.85;
				if (d < raioMinimo) {
					// a esfera pega a coluna: nada fica acima do ponto mais baixo dela
					double baixo = e.y() - Math.sqrt(raioMinimo * raioMinimo - d * d) - p.piso();
					assertTrue(h <= Math.max(0, baixo) + 1e-9, "parede de " + h + " acima do buraco em " + baixo);
					cortadas++;
				}
				assertTrue(estrago.alturaDentro(p, x, z, explosoes) <= h || (x != p.x0() && x != p.x1() && z != p.z0() && z != p.z1()));
			}
		}
		assertTrue(cortadas > 0);
	}

	@Test
	void predioInteiroFicaQuaseTodoDePe() {
		Estrago estrago = new Estrago(new Desgaste(POVOADOS));
		Predio p = new Predio(Tipo.CASA, 0, 0, 9, 9, 2, 70, Predio.Estilo.REBOCO, Predio.Frente.SUL, 0.95, 9);
		int soma = 0;
		int colunas = 0;
		for (int x = p.x0(); x <= p.x1(); x++) {
			soma += estrago.alturaDaParede(p, x, p.z0(), List.of());
			colunas++;
		}
		assertTrue(soma >= colunas * p.altura() * 0.85, "parede média de " + (double) soma / colunas + " em " + p.altura());
	}
}
