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
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.LugarDoCaminhao;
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

	/**
	 * ⛑ 18/10/2026 (a revisão da 1C): o caminhão CABE NO ALCANCE do perto (NaColeta.ALCANCE: o meio no retângulo alargado dele): de rodas e
	 * tombado, em todo rumo e em qualquer fração do meio, cada célula a até ALCANCE blocos do meio, em x e em z; senão o chunk com um pedaço
	 * dele não o lista, e ele sai cortado na beira do chunk (o tombado de lado é o mais largo).
	 */
	@Test
	void oCaminhaoCabeNoAlcance() {
		int a = NaColeta.ALCANCE;
		for (Cena cena : new Cena[] {Cena.PLATAFORMA, Cena.TOMBADO}) {
			for (int rumo = 0; rumo < 360; rumo += 15) {
				for (double f : new double[] {0.02, 0.5, 0.98}) {
					for (long cidade = 1; cidade <= 4; cidade++) {
						for (Carro c : NoAterroSanitario.sortear(cidade, List.of(new LugarDoCaminhao(100 + f, 200 + f, 70, rumo, cena)))) {
							for (Pegada.Celula cel : Pegada.celulas(c)) {
								assertTrue(cel.x() - c.x() <= a && c.x() - (cel.x() + 1) <= a && cel.z() - c.z() <= a && c.z() - (cel.z() + 1) <= a,
										cena + " no rumo " + rumo + ": a célula " + cel + " passa do ALCANCE " + a + " do meio (" + c.x() + ", " + c.z() + ")");
							}
						}
					}
				}
			}
		}
	}
}
