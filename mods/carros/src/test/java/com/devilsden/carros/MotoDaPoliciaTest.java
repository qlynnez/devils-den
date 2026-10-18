package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A MOTO DA POLÍCIA (a decoração parte 3, a frente 1C, 18/10/2026; MotosDaPolicia): as frequências pelos lugares (a frente da delegacia, os
 * bloqueios, o pátio do presídio, a calçada da metrópole) contra o plano-onda1 §4.3 (~4 por metrópole), nada encostado nos de antes nem nas
 * outras, a pose em que ela para sozinha e o molde (a farda, os acessórios). Conta pura no mundo 11 (ComposicoesTest.mundo).
 */
class MotoDaPoliciaTest {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	/** As metrópoles do mundo 11. */
	static List<Povoado> metropoles(Rodovias r) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m != null) {
					l.add(m);
				}
			}
		}
		return l;
	}

	@Test
	void asMotosDosLugaresNasFrequenciasDoPlano() {
		Rodovias r = ComposicoesTest.mundo(11);
		List<Povoado> ms = metropoles(r);
		int delegacias = 0;
		int comMoto = 0;
		int bloqueios = 0;
		int bloqueiosComMoto = 0;
		int presidios = 0;
		int presidiosComMoto = 0;
		int motos = 0;
		int naCalcada = 0;
		int motosDaCalcadaDeAntes = 0;
		int duplas = 0;
		for (Povoado m : ms) {
			PlantaDaMetropole planta = r.plantaDaMetropole(m);
			for (Predio p : planta.predios()) {
				if (p.tipo() == Predio.Tipo.DELEGACIA) {
					delegacias++;
					List<Carro> l = MotosDaPolicia.daDelegacia(r, p);
					comMoto += l.isEmpty() ? 0 : 1;
					duplas += l.size() == 2 ? 1 : 0;
					motos += l.size();
					conferir(l, NaFrente.doPredio(r, p));
				}
			}
			for (Trecho t : planta.ruas()) {
				List<Carro> antes = Frota.daEstrada(r, t);
				for (Carro c : antes) {
					motosDaCalcadaDeAntes += c.tipo() == TipoDeCarro.MOTO && NaCalcada.naCalcada(c, t) ? 1 : 0;
				}
				List<Carro> novos = NaCalcada.daParte3(r, t);
				conferir(novos, antes);
				for (Carro c : novos) {
					naCalcada += c.tipo() == TipoDeCarro.MOTO_DA_POLICIA ? 1 : 0;
				}
			}
			int a = m.raio() + 40;
			for (Bloqueios.Bloqueio b : r.bloqueiosDasCidadesPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 24)) {
				bloqueios++;
				List<Carro> l = MotosDaPolicia.doBloqueio(r, b);
				bloqueiosComMoto += l.isEmpty() ? 0 : 1;
				motos += l.size();
				conferir(l, NoBloqueio.doBloqueio(b, r));
			}
			for (Planta pl : r.plantasPerto(m.x() - a - 400, m.z() - a - 400, m.x() + a + 400, m.z() + a + 400)) {
				for (Predio p : pl.predios()) {
					if (p.tipo() == Predio.Tipo.PRESIDIO) {
						presidios++;
						List<Carro> l = MotosDaPolicia.doPresidio(r, pl, p);
						presidiosComMoto += l.isEmpty() ? 0 : 1;
						motos += l.size();
						conferir(l, NoPresidio.doPredio(pl, p, () -> r.volume(p, pl.explosoes())));
					}
				}
			}
		}
		motos += naCalcada;
		System.out.printf(Locale.ROOT, "[medida] as motos da polícia em %d metrópoles: %d (%.2f por metrópole); a frente da delegacia em %d de %d (%.0f%%, "
				+ "%d duplas), os bloqueios em %d de %d (%.0f%%), os presídios em %d de %d, a calçada %d (1 em %.0f das %d motos da calçada de antes)%n",
				ms.size(), motos, motos / (double) ms.size(), comMoto, delegacias, 100.0 * comMoto / Math.max(1, delegacias), duplas, bloqueiosComMoto,
				bloqueios, 100.0 * bloqueiosComMoto / Math.max(1, bloqueios), presidiosComMoto, presidios, naCalcada,
				naCalcada == 0 ? Double.POSITIVE_INFINITY : motosDaCalcadaDeAntes / (double) naCalcada, motosDaCalcadaDeAntes);
		assertTrue(delegacias > 10 && bloqueios > 5, "poucas delegacias ou bloqueios");
		double f = comMoto / (double) delegacias;
		assertTrue(f > 0.15 && f < 0.36, "a frente da delegacia (o plano: 30%): " + f);
		double g = bloqueiosComMoto / (double) bloqueios;
		assertTrue(g > 0.15 && g < 0.42, "os bloqueios (o plano: 35%): " + g);
		double porMetropole = motos / (double) ms.size();
		assertTrue(porMetropole > 1.2 && porMetropole < 8, "por metrópole (o plano: ~4; as chances dele dão ~2,5 no mundo 11): " + porMetropole);
		assertTrue(naCalcada * 60 <= motosDaCalcadaDeAntes, "a calçada: mais que 1 em 60 motos");
	}

	/** Cada moto nova não encosta nos de antes do lugar nem nas outras novas; é a moto da polícia, com a pose dela. */
	private static void conferir(List<Carro> novas, List<Carro> antes) {
		List<Carro> vistas = new ArrayList<>(antes);
		for (Carro c : novas) {
			if (c.tipo() == TipoDeCarro.MOTO_DA_POLICIA) {
				pose(c);
			}
			assertFalse(NaFrente.encostaEmAlgum(c, vistas), c + ": encosta num veículo de antes ou noutro novo");
			assertTrue(Pegada.temMeio(c), c + ": sem a célula do meio");
			vistas.add(c);
		}
	}

	/** A pose: no cavalete (em pé, com o acessório), no descanso ou deitada, nas rolagens medidas do modelo. */
	private static void pose(Carro c) {
		float r = c.rolagem();
		boolean cavalete = (c.extras() & c.tipo().bit("cavalete")) != 0;
		if (cavalete) {
			assertEquals(0, r, 1e-6, c + ": no cavalete fica em pé");
		} else if (c.apoio() == Postura.Apoio.DESCANSO) {
			assertEquals(MotosDaPolicia.DESCANSO, r, 0.8, c + ": no descanso");
		} else {
			assertTrue(Math.abs(r - MotosDaPolicia.DEITADA_ESQUERDA) < 0.8 || Math.abs(r - MotosDaPolicia.DEITADA_DIREITA) < 0.8, c + ": deitada");
		}
	}

	@Test
	void oMoldeTemAFardaEOsAcessoriosNasChances() {
		int n = 4000;
		int[] cont = new int[TipoDeCarro.MOTO_DA_POLICIA.quantosExtras()];
		int cavalete = 0;
		int descanso = 0;
		for (int i = 0; i < n; i++) {
			Carro c = MotosDaPolicia.moto(new SplittableRandom(i * 7919L + 3), new Frota.Cidade(i % 37, true), true);
			assertTrue(c.cor2() != -1, "a cor 2 da farda");
			for (int k = 0; k < cont.length; k++) {
				cont[k] += (c.extras() >> k & 1);
			}
			pose(c);
			cavalete += c.rolagem() == 0 ? 1 : 0;
			descanso += c.apoio() == Postura.Apoio.DESCANSO ? 1 : 0;
		}
		TipoDeCarro t = TipoDeCarro.MOTO_DA_POLICIA;
		double pb = cont[Integer.numberOfTrailingZeros(t.bit("para_brisa"))] / (double) n;
		double gf = cont[Integer.numberOfTrailingZeros(t.bit("giroflex"))] / (double) n;
		double ae = cont[Integer.numberOfTrailingZeros(t.bit("alforje_e"))] / (double) n;
		System.out.printf(Locale.ROOT, "[medida] o molde da moto da polícia (%d): o para-brisa %.2f, o giroflex %.2f, o alforje da esquerda %.2f, no "
				+ "cavalete %.2f, no descanso %.2f%n", n, pb, gf, ae, cavalete / (double) n, descanso / (double) n);
		assertEquals(0.70, pb, 0.04);
		assertEquals(0.75, gf, 0.04);
		assertEquals(0.65 * 0.88, ae, 0.04);
		assertEquals(0.25, cavalete / (double) n, 0.04);
		assertEquals(0.50, descanso / (double) n, 0.04);
		assertFalse(t.categoria.daRua(), "fora da Mistura");
	}
}
