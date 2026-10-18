package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O PATINETE (a decoração parte 3, a frente 1C, 18/10/2026; NaCalcada.daParte3): ocasional nas calçadas da metrópole (proposta: ~10 por
 * metrópole), nunca na vila, na calçada da própria rua, sem encostar nos de antes nem nos outros, a bateria arrancada em ~25%, deitado ou no
 * descanso nas rolagens medidas do modelo. Conta pura no mundo 11.
 */
class PatineteTest {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	@Test
	void osPatinetesDaMetropoleENenhumNaVila() {
		Rodovias r = ComposicoesTest.mundo(11);
		List<Povoado> ms = MotoDaPoliciaTest.metropoles(r);
		int patinetes = 0;
		int semBateria = 0;
		int deitados = 0;
		double km = 0;
		for (Povoado m : ms) {
			for (Trecho t : r.plantaDaMetropole(m).ruas()) {
				km += t.comprimento() / 1000.0;
				List<Carro> vistos = new ArrayList<>(Frota.daEstrada(r, t));
				for (Carro c : NaCalcada.daParte3(r, t)) {
					if (c.tipo() != TipoDeCarro.PATINETE) {
						vistos.add(c);
						continue;
					}
					patinetes++;
					semBateria += (c.extras() & c.tipo().bit("bateria")) == 0 ? 1 : 0;
					deitados += c.apoio() == Postura.Apoio.CHAO ? 1 : 0;
					double lado = Math.abs(Povoados.posicao(t, c.x(), c.z()).lado());
					assertTrue(lado >= t.via().meiaPista && lado <= t.via().borda, c + ": fora da calçada (" + lado + ")");
					assertFalse(NaFrente.encostaEmAlgum(c, vistos), c + ": encosta noutro veículo");
					assertTrue(Pegada.temMeio(c), c + ": sem a célula do meio");
					float rol = c.rolagem();
					assertTrue(Math.abs(rol + 9.5) < 0.8 || Math.abs(rol + 87.9) < 0.8 || Math.abs(rol - 81.6) < 0.8, c + ": a rolagem " + rol);
					vistos.add(c);
				}
			}
		}
		int naVila = 0;
		for (int cx = 0; cx < 24; cx++) {
			for (int cz = 0; cz < 24; cz++) {
				Povoado v = r.povoados().noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA) {
					Planta pv = r.planta(v);
					if (pv instanceof PlantaDaVila vila) {
						for (Trecho t : vila.ruas()) {
							naVila += NaCalcada.daParte3(r, t).size();
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os patinetes em %d metrópoles (%.0f km de rua): %d (%.1f por metrópole, 1 a cada %.1f km de rua); sem a "
				+ "bateria %.0f%%, deitados %.0f%%; nas vilas, %d veículos da parte 3%n", ms.size(), km, patinetes, patinetes / (double) ms.size(),
				km / Math.max(1, patinetes), 100.0 * semBateria / Math.max(1, patinetes), 100.0 * deitados / Math.max(1, patinetes), naVila);
		assertEquals(0, naVila, "na vila, nada da parte 3 na calçada");
		double porMetropole = patinetes / (double) ms.size();
		assertTrue(porMetropole > 3 && porMetropole < 25, "ocasional na metrópole (proposta: ~10): " + porMetropole);
		assertEquals(0.25, semBateria / (double) patinetes, 0.12);
		assertEquals(0.65, deitados / (double) patinetes, 0.15);
	}
}
