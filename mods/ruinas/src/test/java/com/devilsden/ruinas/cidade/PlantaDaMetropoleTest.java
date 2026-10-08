package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * A planta da metrópole (M3c3): avenidas e ruas, os prédios altos no centro, nada na rua nem na rodovia,
 * a rodovia terminando na primeira rua e o chão aplainado.
 */
class PlantaDaMetropoleTest {
	private static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};
	private static final Povoado METRO = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
	/** Uma rodovia chegando ao centro, de nordeste. */
	private static final Trecho RODOVIA = POVOADOS.trecho(new Povoado(Povoados.Tipo.VILA, 8000, -6000, 120, 3), METRO);

	private static Greide terreno() {
		return new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
	}

	private static PlantaDaMetropole planta(Greide g) {
		return PlantaDaMetropole.de(METRO, POVOADOS, g, List.of(RODOVIA), PESOS);
	}

	@Test
	void mesmaMetropoleMesmaPlanta() {
		PlantaDaMetropole a = planta(terreno());
		PlantaDaMetropole b = planta(terreno());
		assertEquals(a.predios(), b.predios());
		assertEquals(a.explosoes(), b.explosoes());
		assertEquals(a.ruas().size(), b.ruas().size());
	}

	@Test
	void temAvenidasRuasEPrediosAltosNoCentro() {
		PlantaDaMetropole p = planta(terreno());
		Map<Tipo, Integer> tipos = new TreeMap<>();
		int altosNoCentro = 0;
		int maisAlta = 0;
		for (Predio predio : p.predios()) {
			tipos.merge(predio.tipo(), 1, Integer::sum);
			double d = Math.hypot((predio.x0() + predio.x1()) / 2.0 - METRO.x(), (predio.z0() + predio.z1()) / 2.0 - METRO.z()) / METRO.raio();
			if (predio.tipo() == Tipo.TORRE) {
				maisAlta = Math.max(maisAlta, predio.andares());
				if (d < 0.3 && predio.andares() >= 10) {
					altosNoCentro++;
				}
			}
		}
		long avenidas = p.ruas().stream().filter(t -> t.via() == Via.AVENIDA).count();
		System.out.printf("[medida] metrópole de raio %d: %d trechos de rua (%d de avenida), %d explosões, a torre mais alta com %d andares, "
				+ "%d torres de 10+ andares no centro; prédios %s%n", METRO.raio(), p.ruas().size(), avenidas, p.explosoes().size(), maisAlta,
				altosNoCentro, tipos);
		assertTrue(avenidas >= 10 && avenidas < p.ruas().size(), "avenidas: " + avenidas);
		assertTrue(altosNoCentro >= 8, "torres altas no centro: " + altosNoCentro);
		assertTrue(tipos.getOrDefault(Tipo.EDIFICIO, 0) >= 40, "edifícios: " + tipos);
		assertTrue(tipos.getOrDefault(Tipo.PARQUE, 0) + tipos.getOrDefault(Tipo.SHOPPING, 0) + tipos.getOrDefault(Tipo.HOSPITAL, 0) >= 2,
				"quarteirões inteiros: " + tipos);
		// a praça de calçada virou a rotatória (07/10/2026): o centro dela é um Predio ROTATORIA, e não há mais PRACA
		assertEquals(1, tipos.getOrDefault(Tipo.ROTATORIA, 0));
		assertEquals(0, tipos.getOrDefault(Tipo.PRACA, 0));
	}

	@Test
	void prediosNaoSeEncostamNemSaemDoCirculo() {
		List<Predio> predios = planta(terreno()).predios();
		for (int i = 0; i < predios.size(); i++) {
			Predio a = predios.get(i);
			for (int[] c : new int[][] {{a.x0(), a.z0()}, {a.x1(), a.z0()}, {a.x0(), a.z1()}, {a.x1(), a.z1()}}) {
				assertTrue(Math.hypot(c[0] - METRO.x(), c[1] - METRO.z()) <= METRO.raio(), "fora do círculo: " + a);
			}
			for (int j = i + 1; j < predios.size(); j++) {
				Predio b = predios.get(j);
				assertFalse(a.encosta(b.x0(), b.z0(), b.x1(), b.z1(), 0), "encostados: " + a + " e " + b);
			}
		}
	}

	@Test
	void nenhumPredioNaRuaNaAvenidaNemNaRodovia() {
		PlantaDaMetropole p = planta(terreno());
		double[] dePe = p.rodoviaConstruida(RODOVIA);
		int conferidas = 0;
		for (Predio predio : p.predios()) {
			if (predio.tipo() == Tipo.ROTATORIA) {
				continue;   // o centro da rotatória fica na ilha, no cruzamento das avenidas da cruz
			}
			for (Trecho rua : p.ruas()) {
				int folga = (rua.via() == Via.AVENIDA ? PlantaDaMetropole.MEIA_AVENIDA : PlantaDaMetropole.MEIA_RUA) + 4;
				if (!predio.encosta(Math.min(rua.a().x(), rua.b().x()) - folga, Math.min(rua.a().z(), rua.b().z()) - folga,
						Math.max(rua.a().x(), rua.b().x()) + folga, Math.max(rua.a().z(), rua.b().z()) + folga, 0)) {
					continue;
				}
				double meia = rua.via() == Via.AVENIDA ? PlantaDaMetropole.MEIA_AVENIDA : PlantaDaMetropole.MEIA_RUA;
				for (int x = predio.x0(); x <= predio.x1(); x++) {
					for (int z = predio.z0(); z <= predio.z1(); z++) {
						if (x != predio.x0() && x != predio.x1() && z != predio.z0() && z != predio.z1()) {
							continue;
						}
						double lado = Math.abs(Povoados.posicao(rua, x + 0.5, z + 0.5).lado());
						assertTrue(lado > meia + 0.5, "prédio na via (" + rua.via() + "): " + predio + " em " + x + "," + z);
						conferidas++;
					}
				}
			}
			for (int x = predio.x0(); x <= predio.x1(); x++) {
				for (int z = predio.z0(); z <= predio.z1(); z++) {
					if (x == predio.x0() || x == predio.x1() || z == predio.z0() || z == predio.z1()) {
						// só o pedaço de pé da rodovia: o resto, dentro da grade, não existe
						Povoados.Posicao naRodovia = Povoados.posicao(RODOVIA, x + 0.5, z + 0.5);
						if (naRodovia.estacao() >= dePe[0] && naRodovia.estacao() <= dePe[1]) {
							assertTrue(Math.abs(naRodovia.lado()) > 7, "prédio na rodovia: " + predio);
						}
					}
				}
			}
		}
		assertTrue(conferidas > 100);
	}

	@Test
	void asEsquinasRespeitamASubidaEOCentroFicaNaAlturaDaMetropole() {
		Greide g = terreno();
		PlantaDaMetropole p = planta(g);
		for (Trecho rua : p.ruas()) {
			double subida = Math.abs(g.alturaDoNo(rua.b()) - g.alturaDoNo(rua.a())) / rua.comprimento();
			assertTrue(subida <= PlantaDaMetropole.INCLINACAO + 1e-6, "rua íngreme: " + subida);
			if (rua.a().equals(METRO)) {
				assertEquals(g.alturaDoNo(METRO), g.altura(rua, 0), 1e-9);
			}
		}
	}

	@Test
	void aRodoviaTerminaNaPrimeiraRuaNaAlturaDela() {
		Greide g = terreno();
		PlantaDaMetropole p = planta(g);
		double[] dePe = p.rodoviaConstruida(RODOVIA);
		assertTrue(dePe != null && dePe[0] == 0 && dePe[1] < RODOVIA.comprimento(), "a rodovia não foi cortada");
		double[] fim = Povoados.pontoNaEstacao(RODOVIA, dePe[1]);
		double doCentro = METRO.distancia(fim[0], fim[1]);
		assertTrue(doCentro < METRO.raio() && doCentro > METRO.raio() * 0.6, "a rodovia termina a " + doCentro + " do centro");
		Trecho rua = null;
		double s = 0;
		for (Trecho r : p.ruas()) {
			Povoados.Posicao pos = Povoados.posicao(r, fim[0], fim[1]);
			if (Math.abs(pos.lado()) < 0.01) {
				rua = r;
				s = pos.estacao();
				break;
			}
		}
		assertTrue(rua != null, "a rodovia não termina numa rua");
		assertEquals(g.altura(RODOVIA, dePe[1]), g.altura(rua, s), 0.01);
		System.out.printf("[medida] a rodovia termina numa %s a %.0f blocos do centro (raio %d), na estação %.0f de %.0f%n",
				rua.via(), doCentro, METRO.raio(), dePe[1], RODOVIA.comprimento());
	}

	@Test
	void oChaoAplainadoSegueAsRuasENaoTemDegrau() {
		Greide g = terreno();
		PlantaDaMetropole p = planta(g);
		// em cima da rua, o chão aplainado fica um bloco acima do asfalto
		int naRua = 0;
		for (Trecho rua : p.ruas()) {
			for (double s = 0; s <= rua.comprimento(); s += 3) {
				double[] ponto = Povoados.pontoNaEstacao(rua, s);
				int x = (int) Math.floor(ponto[0]);
				int z = (int) Math.floor(ponto[1]);
				if (METRO.distancia(x + 0.5, z + 0.5) > METRO.raio() * 0.8) {
					continue;
				}
				int esperado = (int) Math.floor(g.altura(rua, s)) + 1;
				assertEquals(esperado, p.chaoAplainado(x, z, g.chaoEm(x, z)), 1, "fora da rua em " + x + "," + z);
				naRua++;
			}
		}
		// de um bloco ao vizinho, no máximo 1 de diferença: dentro, na borda e fora do círculo
		int maior = 0;
		int r = METRO.raio() + PlantaDaMetropole.FORA_DO_CHAO + 8;
		for (int a = -r; a <= r; a += 5) {
			for (int b = -r; b < r; b++) {
				int x = METRO.x() + b;
				int z = METRO.z() + a;
				maior = Math.max(maior, Math.abs(p.chaoAplainado(x + 1, z, g.chaoEm(x + 1, z)) - p.chaoAplainado(x, z, g.chaoEm(x, z))));
				x = METRO.x() + a;
				z = METRO.z() + b;
				maior = Math.max(maior, Math.abs(p.chaoAplainado(x, z + 1, g.chaoEm(x, z + 1)) - p.chaoAplainado(x, z, g.chaoEm(x, z))));
			}
		}
		System.out.printf("[medida] chão aplainado: %d pontos conferidos em cima das ruas; o maior degrau entre vizinhos, %d%n", naRua, maior);
		assertTrue(naRua > 1000, "pontos nas ruas: " + naRua);
		assertTrue(maior <= 1, "degrau de " + maior);
	}
}
