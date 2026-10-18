package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDoMetro.Chao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.ChaoDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.ParedeDeAzulejo;

/**
 * O METRÔ NA DECORAÇÃO (a decoração parte 3, a frente 1F, 18/10/2026), sem o jogo e sem a base 10 de verdade (a 1R a escreve na mesma onda:
 * até o merge, a PlantaDoMetro devolve as listas vazias): num metrô de mentira com as células de cada chão (12 estações: as plataformas
 * rasas e as ilhas, os mezaninos, os patamares e as passagens dos acessos, o lastro das vias) e as paredes de azulejo, cada miúdo numa
 * célula de chão dada, no ar de cima dela, um por célula; o de parede na frente de uma parede com a altura livre, virado para fora dela;
 * o mesmo resultado duas vezes e por chunk (a conta pura por célula); a parte de cada ambiente perto da chance dele; cada miúdo só nos
 * ambientes que a conta deixa (a complementaridade).
 */
class InterioresDoMetroTest {
	/** O metrô de mentira: 12 estações em fila, cada uma com 49 de comprido. */
	static List<ChaoDoMetro> chao() {
		List<ChaoDoMetro> l = new ArrayList<>();
		for (int e = 0; e < 12; e++) {
			int x0 = e * 120 - 700;
			int z0 = (e % 3) * 200 - 300;
			for (int x = x0; x < x0 + 49; x++) {
				for (int z = z0; z < z0 + 3; z++) {
					l.add(new ChaoDoMetro(x, z, 40, e % 2 == 0 ? Chao.PLATAFORMA : Chao.ILHA, e % 3, e));
				}
				for (int z = z0 + 3; z < z0 + 6; z++) {
					l.add(new ChaoDoMetro(x, z, 39, Chao.LASTRO, e % 3, e));
				}
				for (int z = z0 + 8; z < z0 + 14; z++) {
					l.add(new ChaoDoMetro(x, z, 50, Chao.MEZANINO, e % 3, e));
				}
			}
			for (int k = 0; k < 40; k++) {
				l.add(new ChaoDoMetro(x0 + k % 5, z0 + 20 + k / 5, 55, k < 25 ? Chao.PATAMAR : Chao.PASSAGEM, e % 3, e));
			}
		}
		return l;
	}

	/** As paredes de azulejo do metrô de mentira: a de trás de cada plataforma (quem olha para ela olha para o norte) e a do mezanino. */
	static List<ParedeDeAzulejo> paredes() {
		List<ParedeDeAzulejo> l = new ArrayList<>();
		for (int e = 0; e < 12; e++) {
			int x0 = e * 120 - 700;
			int z0 = (e % 3) * 200 - 300;
			for (int x = x0; x < x0 + 49; x++) {
				l.add(new ParedeDeAzulejo(x, z0, 40, 0, 4, Chao.PLATAFORMA));
				l.add(new ParedeDeAzulejo(x, z0 + 13, 50, 2, x % 7 == 0 ? 1 : 3, Chao.MEZANINO));
			}
		}
		return l;
	}

	@Test
	void cadaMiudoNumaCelulaDeChao() {
		List<ChaoDoMetro> chao = chao();
		List<ParedeDeAzulejo> paredes = paredes();
		long semente = 0x3E7_0L;
		List<Interiores.Movel> m = InterioresDoMetro.doChao(chao, paredes, semente);
		assertEquals(m, InterioresDoMetro.doChao(chao, paredes, semente), "o mesmo resultado duas vezes");
		Map<Long, ChaoDoMetro> doChao = new HashMap<>();
		for (ChaoDoMetro c : chao) {
			doChao.put(InterioresDaBase.chave(c.x(), c.y(), c.z()), c);
		}
		Map<Long, ParedeDeAzulejo> daParede = new HashMap<>();
		for (ParedeDeAzulejo p : paredes) {
			daParede.put(InterioresDaBase.chave(p.x(), p.y(), p.z()), p);
		}
		Map<Ambiente, Integer> celulas = new EnumMap<>(Ambiente.class);
		for (ChaoDoMetro c : chao) {
			celulas.merge(InterioresDoMetro.ambiente(c.chao()), 1, Integer::sum);
		}
		Map<Ambiente, Integer> postos = new EnumMap<>(Ambiente.class);
		Map<Mobilia, Integer> porMovel = new EnumMap<>(Mobilia.class);
		Set<Long> vistos = new HashSet<>();
		int deParede = 0;
		for (Interiores.Movel x : m) {
			porMovel.merge(x.mobilia(), 1, Integer::sum);
			if (x.mobilia().naParede()) {
				ParedeDeAzulejo p = daParede.get(InterioresDaBase.chave(x.x(), x.y() - 1, x.z()));
				assertTrue(p != null, "o de parede fora de uma parede: " + x);
				assertTrue(p.altura() >= 2 && x.rumo() == ((p.rumo() + 2) & 3), "o de parede sem a altura ou virado errado: " + x + " " + p);
				deParede++;
				continue;
			}
			ChaoDoMetro c = doChao.get(InterioresDaBase.chave(x.x(), x.y() - 1, x.z()));
			assertTrue(c != null, "o miúdo fora de uma célula de chão: " + x);
			assertTrue(vistos.add(InterioresDaBase.chave(x.x(), x.y(), x.z())), "dois na mesma célula: " + x);
			Ambiente a = InterioresDoMetro.ambiente(c.chao());
			postos.merge(a, 1, Integer::sum);
			// a complementaridade: o miúdo é um dos que a conta do ambiente dá, e o novo da família só nos ambientes dele
			boolean daConta = false;
			for (int k = 0; k < 1000 && !daConta; k++) {
				daConta = InterioresDoMetro.qual(a, (k + 0.5) / 1000) == x.mobilia();
			}
			assertTrue(daConta, x.mobilia() + " não é do " + a);
			Set<Ambiente> onde = InterioresDoMetro.ONDE.get(x.mobilia());
			assertTrue(onde == null || onde.contains(a), x.mobilia() + " fora dos ambientes dele: " + a);
			assertTrue(x.variante() < x.mobilia().variantes(), "a variante fora do móvel: " + x);
		}
		StringBuilder t = new StringBuilder();
		for (Map.Entry<Ambiente, Integer> e : celulas.entrySet()) {
			double f = postos.getOrDefault(e.getKey(), 0) / (double) e.getValue();
			t.append(String.format(Locale.ROOT, " %s %.2f%% (a chance %.1f%%, %d células)", e.getKey(), 100 * f, 100 * InterioresDoMetro.chance(e.getKey()),
					e.getValue()));
			assertTrue(Math.abs(f - InterioresDoMetro.chance(e.getKey())) <= 0.4 * InterioresDoMetro.chance(e.getKey()), e.getKey() + " longe da chance: " + f);
		}
		System.out.println("[InterioresDoMetroTest] os miúdos por ambiente:" + t + "; " + deParede + " de parede; " + porMovel);
		assertTrue(deParede > 0 && porMovel.getOrDefault(Mobilia.LATINHA, 0) > 0 && porMovel.getOrDefault(Mobilia.GARRAFA_PET, 0) > 0);
	}

	@Test
	void oMesmoPorChunk() {
		// a conta pura por célula: o metrô inteiro é a soma dos chunks, cada um com as células dele (a base 10 dá as do retângulo)
		List<ChaoDoMetro> chao = chao();
		List<ParedeDeAzulejo> paredes = paredes();
		Set<Interiores.Movel> todos = new HashSet<>(InterioresDoMetro.doChao(chao, paredes, 99));
		Map<Long, List<ChaoDoMetro>> porChunk = new HashMap<>();
		Map<Long, List<ParedeDeAzulejo>> paredesPorChunk = new HashMap<>();
		for (ChaoDoMetro c : chao) {
			porChunk.computeIfAbsent(LixoNasRuas.chave(c.x() >> 4, c.z() >> 4), k -> new ArrayList<>()).add(c);
		}
		for (ParedeDeAzulejo p : paredes) {
			paredesPorChunk.computeIfAbsent(LixoNasRuas.chave(p.x() >> 4, p.z() >> 4), k -> new ArrayList<>()).add(p);
		}
		Set<Interiores.Movel> soma = new HashSet<>();
		Set<Long> chunks = new HashSet<>(porChunk.keySet());
		chunks.addAll(paredesPorChunk.keySet());
		for (long k : chunks) {
			soma.addAll(InterioresDoMetro.doChao(porChunk.getOrDefault(k, List.of()), paredesPorChunk.getOrDefault(k, List.of()), 99));
		}
		assertEquals(todos, soma, "o metrô por chunk não é o inteiro");
	}
}
