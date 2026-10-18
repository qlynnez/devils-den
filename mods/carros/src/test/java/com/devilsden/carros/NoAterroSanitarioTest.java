package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.Cena;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario;

/**
 * O CAMINHÃO DE LIXO NO ATERRO (a decoração parte 3, a frente 1C, 18/10/2026; NoAterroSanitario): os aterros do mundo 11 com 1 a 3 caminhões
 * (nesta onda, o da frente de trabalho e o tombado do aterro gasto: o da rampa fica para a base 9), a tampa levantada só no de rodas, deitado
 * no tombado; e o perto do chunk do meio dá o mesmo caminhão.
 */
class NoAterroSanitarioTest {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	@Test
	void osCaminhoesDosAterros() {
		Rodovias r = ComposicoesTest.mundo(11);
		AterrosSanitariosDoMundo mundo = AterrosSanitariosDoMundo.de(r);
		int aterros = 0;
		int caminhoes = 0;
		int levantadas = 0;
		int tombados = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			PlantaDoAterroSanitario p = mundo.planta(m);
			if (p == null) {
				continue;
			}
			aterros++;
			List<Carro> l = NoAterroSanitario.daPlanta(p);
			long tombadosDaPlanta = p.lugaresDoCaminhao().stream().filter(x -> x.cena() == Cena.TOMBADO).count();
			assertTrue(l.size() >= 1 && l.size() <= 3, m + ": " + l.size() + " caminhões");
			for (Carro c : l) {
				caminhoes++;
				assertEquals(TipoDeCarro.CAMINHAO_DE_LIXO, c.tipo());
				boolean tombado = Math.abs(c.rolagem()) == 90;
				tombados += tombado ? 1 : 0;
				levantadas += c.portaAberta() == 2 ? 1 : 0;
				assertFalse(tombado && c.portaAberta() == 2, "o tombado com a tampa levantada");
				assertTrue(Pegada.temMeio(c), c + ": sem a célula do meio");
				int cx = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
				int cz = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
				assertTrue(NoAterroSanitario.perto(r, cx, cz, cx + 15, cz + 15).contains(c), c + ": o chunk do meio não o vê");
			}
			assertEquals(tombadosDaPlanta, l.stream().filter(c -> Math.abs(c.rolagem()) == 90).count(), m + ": os tombados da planta");
		}
		System.out.printf(Locale.ROOT, "[medida] os caminhões de lixo nos %d aterros do mundo 11: %d (%.2f por aterro), a tampa levantada %d, tombados %d%n",
				aterros, caminhoes, caminhoes / (double) Math.max(1, aterros), levantadas, tombados);
		assertTrue(aterros >= 3, "poucos aterros no mundo 11: " + aterros);
	}
}
