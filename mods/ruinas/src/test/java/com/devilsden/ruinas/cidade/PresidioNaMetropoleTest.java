package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O PRESÍDIO NA PLANTA DA METRÓPOLE (M4A3, 15/10/2026): em 200 metrópoles sintéticas (raios de 380 a 520), cerca de metade tem o presídio
 * (o dado de 50% menos as que não acharam quarteirão), sempre no anel de fora, um só; e O LIMITE DA MUDANÇA: a planta com o presídio é a de
 * antes (a mesma conta com o passo 4c desligado), menos os lotes que caíam no quarteirão dele, mais o PRESIDIO no fim. As ruas, as
 * explosões e todo o resto, iguais. É a prova para os hashes de antes: a cidade sem presídio sai igual, bloco a bloco.
 */
class PresidioNaMetropoleTest {
	private static final QuedaNaMetropole.Regras SEM_QUEDA = new QuedaNaMetropole.Regras(false, 0, QuedaNaMetropole.Regras.PADRAO.tentativas(),
			true, Set.of(), null, false);

	private static Povoado metropole(int i) {
		return PlantaDoMetroTest.metropole(380 + (i * 29) % 141, 17_000 + i * 61L);
	}

	private static PlantaDaMetropole planta(Povoado m, boolean acidentado, boolean comPresidio) {
		return PlantaDaMetropole.de(m, PlantaDoMetroTest.POVOADOS, PlantaDoMetroTest.terreno(acidentado), List.of(), PlantaDoMetroTest.PESOS, null,
				SEM_QUEDA, comPresidio);
	}

	@Test
	void metadeDasMetropolesTemOPresidioNoAnelDeFora() {
		int com = 0;
		int dado = 0;
		int n = 200;
		for (int i = 0; i < n; i++) {
			Povoado m = metropole(i);
			PlantaDaMetropole p = planta(m, i % 4 == 3, true);
			boolean tem = PlantaDaMetropole.temPresidio(PlantaDoMetroTest.POVOADOS, m);
			dado += tem ? 1 : 0;
			int presidios = 0;
			for (Predio pr : p.predios()) {
				if (pr.tipo() == Predio.Tipo.PRESIDIO) {
					presidios++;
					double meio = Math.hypot((pr.x0() + pr.x1()) / 2.0 - m.x(), (pr.z0() + pr.z1()) / 2.0 - m.z());
					assertTrue(meio >= PlantaDaMetropole.ANEL_DO_PRESIDIO * m.raio(), "o presídio no meio da cidade: " + meio + " de " + m.raio());
					boolean deLado = pr.frente() == Predio.Frente.LESTE || pr.frente() == Predio.Frente.OESTE;
					assertTrue(PrediosDoPresidio.cabe(deLado ? pr.profundidade() : pr.largura(), deLado ? pr.largura() : pr.profundidade()));
					// nenhum outro prédio encosta nele
					for (Predio outro : p.predios()) {
						assertTrue(outro == pr || !outro.encosta(pr.x0(), pr.z0(), pr.x1(), pr.z1(), 0), "um prédio dentro do presídio: " + outro);
					}
				}
			}
			assertTrue(presidios <= 1, "dois presídios");
			assertTrue(presidios == 0 || tem, "o presídio sem o dado");
			com += presidios;
		}
		System.out.printf("[medida] presídio: %d de %d metrópoles (o dado: %d)%n", com, n, dado);
		assertTrue(com >= 0.40 * n && com <= 0.60 * n, "presídios: " + com + " de " + n);
	}

	@Test
	void aPlantaComOPresidioEADeAntesMenosOsLotesDeleMaisEle() {
		int conferidas = 0;
		int semPresidio = 0;
		for (int i = 0; i < 60; i++) {
			Povoado m = metropole(i);
			PlantaDaMetropole com = planta(m, i % 4 == 3, true);
			PlantaDaMetropole sem = planta(m, i % 4 == 3, false);
			assertEquals(sem.ruas().size(), com.ruas().size());
			for (int k = 0; k < sem.ruas().size(); k++) {
				assertEquals(sem.ruas().get(k).semente(), com.ruas().get(k).semente());
			}
			assertEquals(sem.explosoes(), com.explosoes());
			Predio presidio = com.presidio();
			List<Predio> esperado = new ArrayList<>(sem.predios());
			if (presidio == null) {
				semPresidio++;
				assertEquals(esperado, com.predios(), "a cidade sem presídio mudou");
				continue;
			}
			esperado.removeIf(p -> p.tipo() != Predio.Tipo.ROTATORIA && p.encosta(presidio.x0(), presidio.z0(), presidio.x1(), presidio.z1(), 0));
			int tirados = sem.predios().size() - esperado.size();
			esperado.add(presidio);
			assertEquals(esperado, com.predios(), "a planta com o presídio não é a de antes menos os lotes dele");
			assertTrue(tirados > 0, "o quarteirão do presídio estava vazio");
			conferidas++;
		}
		System.out.printf("[medida] limite do presídio: %d conferidas com presídio, %d sem (iguais)%n", conferidas, semPresidio);
		assertTrue(conferidas >= 15 && semPresidio >= 15);
	}
}
