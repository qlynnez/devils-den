package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.Cena;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.LugarDoCaminhao;

/**
 * O CAMINHÃO FORA DE ESTRADA NA MINERADORA (a decoração parte 3, a frente 1C, 18/10/2026; NaMineradora): cada lugar do contrato da 1M vira o
 * caminhão com o NÚMERO DA FROTA pintado (de 1 a 99: a dezena e a unidade nos acessórios), a carga de rachão no carregado, deitado no
 * tombado, na cor da frota da mina. Os lugares são sintéticos: a mina é da 1M (o contrato, vazio neste ramo, dá nada e não quebra).
 */
class NaMineradoraTest {
	@Test
	void oNumeroDaFrotaACargaEAPoseDeCadaCena() {
		TipoDeCarro t = TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA;
		// ⛑ 31/10/2026 (a frente 3C): e o calço do sem pneu (o acessório novo, depois dos de antes)
		// ⛑ 13/11/2026 (a 2ª parte da 4C): e os cavaletes da oficina (tras_nos_cavaletes, o acessório novo, depois dos de antes)
		assertEquals(23, t.quantosExtras(), "a carga, os 20 algarismos, o calço e os cavaletes");
		Set<Integer> vistos = new HashSet<>();
		for (int frota = 1; frota <= 99; frota++) {
			int e = NaMineradora.numero(t, frota);
			assertEquals(frota >= 10 ? 2 : 1, Integer.bitCount(e), frota + ": um algarismo por casa");
			Carro c = NaMineradora.caminhao(new LugarDoCaminhao(10.5 * frota, -3.5 * frota, 64, 90F, Cena.PARADO, frota), 7L);
			assertEquals(frota, NaMineradora.numeroPintado(c), "o número pintado");
			assertTrue(vistos.add(c.extras()), frota + ": dois números com os mesmos acessórios");
		}
		assertEquals(0, NaMineradora.numero(t, 0));
		assertEquals(0, NaMineradora.numero(t, 100));
		int base = Pinturas.foraDeEstrada(99L, new SplittableRandom(1)).cor();
		for (Cena cena : Cena.values()) {
			Carro c = NaMineradora.caminhao(new LugarDoCaminhao(100.5, 200.5, 70, 180F, cena, 23), 99L);
			assertEquals(t, c.tipo());
			assertEquals(70, c.chao(), 1e-9);
			assertEquals(cena == Cena.CARREGADO, (c.extras() & t.bit("carga")) != 0, cena + ": a carga de rachão");
			assertEquals(cena == Cena.TOMBADO ? 90 : 0, Math.abs(c.rolagem()), 1e-6, cena + ": a pose");
			assertEquals(23, NaMineradora.numeroPintado(c));
			assertTrue(Pegada.temMeio(c), cena + ": sem a célula do meio");
			// a cor da frota da mina: a mesma família (o tom muda pouco de um caminhão para outro)
			assertTrue(Math.abs((c.cor() >> 16 & 0xFF) - (base >> 16 & 0xFF)) < 40, cena + ": a cor da frota da mina");
		}
		// ⛑ 18/10/2026 (a revisão da 1C): o caminhão CABE NO ALCANCE do perto (o lugar cujo meio cai no retângulo alargado de ALCANCE): em toda
		// cena, em todo rumo e em qualquer fração do meio, cada célula a até ALCANCE blocos do meio, em x e em z; senão o chunk com um pedaço
		// dele não o lista, e ele sai cortado na beira do chunk (o tombado de lado é o mais largo)
		int a = NaMineradora.ALCANCE;
		for (Cena cena : Cena.values()) {
			for (int rumo = 0; rumo < 360; rumo += 15) {
				for (double f : new double[] {0.02, 0.5, 0.98}) {
					Carro c = NaMineradora.caminhao(new LugarDoCaminhao(100 + f, 200 + f, 70, rumo, cena, 23), 99L);
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						assertTrue(cel.x() - c.x() <= a && c.x() - (cel.x() + 1) < a && cel.z() - c.z() <= a && c.z() - (cel.z() + 1) < a,
								cena + " no rumo " + rumo + ": a célula " + cel + " passa do ALCANCE " + a + " do meio (" + c.x() + ", " + c.z() + ")");
					}
				}
			}
		}
		// o contrato vazio (a 1M não entrou neste ramo): nada, sem quebrar
		assertTrue(NaMineradora.perto(MineradorasDoMundo.NENHUMA, 0, 0, 15, 15).isEmpty());
		System.out.printf(Locale.ROOT, "[medida] o fora de estrada: os 99 números da frota conferidos, as %d cenas; a cor da mina 99 %06X%n",
				Cena.values().length, base);
	}
}
