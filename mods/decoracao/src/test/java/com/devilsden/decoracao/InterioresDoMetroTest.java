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
import com.devilsden.ruinas.estrada.PlanoDoMetro;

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

	/**
	 * A COSTURA COM A 1R (a integração da onda 1, 18/10/2026): o metrô DE VERDADE, pela base 10 (o PlantaDoMetro.chaoEm e o paredesEm de 4
	 * metrópoles com metrô, as de prova do PainelDeAnuncioTest da 1R), na caixa de cada estação. A decoração acha o chão (a plataforma, o
	 * mezanino, o patamar e a passagem, o lastro) e as paredes de azulejo, põe os miúdos só nas células de chão (um bloco acima do piso) e os de
	 * parede só nas células de parede, e a fração de cada ambiente fica perto da chance dele.
	 */
	@Test
	void oMetroDeVerdadePelaBase10() {
		com.devilsden.ruinas.povoado.Povoados povoados = new com.devilsden.ruinas.povoado.Povoados(91, (x, z) -> false);
		double[] pesos = {25, 25, 25, 25};
		Map<Ambiente, int[]> porAmbiente = new EnumMap<>(Ambiente.class);
		int metros = 0;
		int deParede = 0;
		int doChao = 0;
		for (long semente = 1; metros < 4 && semente < 60; semente++) {
			com.devilsden.ruinas.povoado.Povoados.Povoado m = new com.devilsden.ruinas.povoado.Povoados.Povoado(
					com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE, 5000, -3000, 470 + (int) (semente * 7 % 50), semente);
			com.devilsden.ruinas.estrada.Greide g = new com.devilsden.ruinas.estrada.Greide(
					(x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
			com.devilsden.ruinas.cidade.PlantaDaMetropole p = com.devilsden.ruinas.cidade.PlantaDaMetropole.de(m, povoados, g, List.of(), pesos);
			com.devilsden.ruinas.cidade.PlantaDoMetro metro = p.metro();
			if (metro == null) {
				continue;
			}
			metros++;
			for (com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao e : metro.estacoes()) {
				com.devilsden.ruinas.cidade.PlantaDoMetro.Linha l = metro.linhas().get(e.linha());
				int xa = l.x(e.s() - 24, -9);
				int xb = l.x(e.s() + 24, 9);
				int za = l.z(e.s() - 24, -9);
				int zb = l.z(e.s() + 24, 9);
				int x0 = Math.min(xa, xb);
				int z0 = Math.min(za, zb);
				int x1 = Math.max(xa, xb);
				int z1 = Math.max(za, zb);
				List<ChaoDoMetro> chao = metro.chaoEm(x0, z0, x1, z1);
				List<ParedeDeAzulejo> paredes = metro.paredesEm(x0, z0, x1, z1);
				Set<Long> celulas = new HashSet<>();
				for (ChaoDoMetro c : chao) {
					if (celulas.add(InterioresDaBase.chave(c.x(), c.y() + 1, c.z()))) {
						porAmbiente.computeIfAbsent(InterioresDoMetro.ambiente(c.chao()), k -> new int[2])[0]++;
					}
				}
				Set<Long> naParede = new HashSet<>();
				for (ParedeDeAzulejo w : paredes) {
					naParede.add(InterioresDaBase.chave(w.x(), w.y() + 1, w.z()));
				}
				for (Interiores.Movel mv : InterioresDoMetro.doMetro(metro, x0, z0, x1, z1)) {
					long k = InterioresDaBase.chave(mv.x(), mv.y(), mv.z());
					if (mv.mobilia().naParede()) {
						deParede++;
						assertTrue(naParede.contains(k), "o de parede fora da parede de azulejo: " + mv);
					} else {
						doChao++;
						assertTrue(celulas.contains(k), "o miúdo fora do chão do metrô: " + mv);
					}
				}
				for (Interiores.Movel mv : InterioresDoMetro.doChao(chao, List.of(), metro.semente())) {
					for (ChaoDoMetro c : chao) {
						if (c.x() == mv.x() && c.z() == mv.z() && c.y() + 1 == mv.y()) {
							porAmbiente.get(InterioresDoMetro.ambiente(c.chao()))[1]++;
							break;
						}
					}
				}
			}
		}
		StringBuilder sb = new StringBuilder();
		for (Map.Entry<Ambiente, int[]> e : porAmbiente.entrySet()) {
			int[] v = e.getValue();
			sb.append(String.format(Locale.ROOT, " %s %.2f%% (a chance %.1f%%, %d células)", e.getKey(), 100.0 * v[1] / v[0],
					100 * InterioresDoMetro.chance(e.getKey()), v[0]));
		}
		System.out.println("[InterioresDoMetroTest] o metrô de verdade (" + metros + " metrópoles):" + sb + "; " + doChao + " miúdos no chão, " + deParede
				+ " de parede");
		assertEquals(4, metros, "faltou metrópole com metrô na amostra");
		assertTrue(doChao > 0 && deParede > 0, "o metrô de verdade sem miúdo ou sem o de parede");
		for (Map.Entry<Ambiente, int[]> e : porAmbiente.entrySet()) {
			int[] v = e.getValue();
			if (v[0] >= 400) {
				double f = (double) v[1] / v[0];
				double c = InterioresDoMetro.chance(e.getKey());
				assertTrue(f >= c / 2 && f <= c * 2, "a fração de " + e.getKey() + " longe da chance: " + f);
			}
		}
	}

	/**
	 * O CONSERTO DO METRÔ (30/10/2026; o integrador fotografou a plataforma vazia, e o save do teste_d3_conserto não tinha nenhum miúdo de
	 * chão no metrô, só os relógios de parede): cada miúdo de chão do metrô de verdade (as 4 metrópoles do oMetroDeVerdadePelaBase10) ASSENTA
	 * no plano do chunk dele (o que o ObrasDoMetro constrói antes da decoração): o ar onde fica e, embaixo, a face cheia (o miúdo) ou a laje
	 * de baixo (a camada fina da meia-laje). A medida de antes: os mesmos sorteios sem a camada fina (o miúdo de bloco inteiro também na
	 * meia-laje, como era; a via já fora): só assentam os das estações de piso inteiro e os do mezanino.
	 */
	@Test
	void cadaMiudoAssentaNoPlanoDoChunk() {
		com.devilsden.ruinas.povoado.Povoados povoados = new com.devilsden.ruinas.povoado.Povoados(91, (x, z) -> false);
		double[] pesos = {25, 25, 25, 25};
		int metros = 0;
		int[] estacoes = new int[2];
		int naLaje = 0;
		int inteiros = 0;
		int antes = 0;
		int antesAssentam = 0;
		Map<Mobilia, Integer> porMovel = new EnumMap<>(Mobilia.class);
		for (long semente = 1; metros < 4 && semente < 60; semente++) {
			com.devilsden.ruinas.povoado.Povoados.Povoado m = new com.devilsden.ruinas.povoado.Povoados.Povoado(
					com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE, 5000, -3000, 470 + (int) (semente * 7 % 50), semente);
			com.devilsden.ruinas.estrada.Greide g = new com.devilsden.ruinas.estrada.Greide(
					(x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
			com.devilsden.ruinas.cidade.PlantaDoMetro metro = com.devilsden.ruinas.cidade.PlantaDaMetropole.de(m, povoados, g, List.of(), pesos).metro();
			if (metro == null) {
				continue;
			}
			metros++;
			Map<Long, PlanoDoMetro.Plano> planos = new HashMap<>();
			for (com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao e : metro.estacoes()) {
				com.devilsden.ruinas.cidade.PlantaDoMetro.Linha l = metro.linhas().get(e.linha());
				int xa = l.x(e.s() - 24, -9);
				int xb = l.x(e.s() + 24, 9);
				int za = l.z(e.s() - 24, -9);
				int zb = l.z(e.s() + 24, 9);
				int x0 = Math.min(xa, xb);
				int z0 = Math.min(za, zb);
				int x1 = Math.max(xa, xb);
				int z1 = Math.max(za, zb);
				estacoes[e.plataforma() - Math.floor(e.plataforma()) >= 0.5 ? 1 : 0]++;
				for (Interiores.Movel mv : InterioresDoMetro.doMetro(metro, x0, z0, x1, z1)) {
					if (mv.mobilia().naParede()) {
						continue;
					}
					PlanoDoMetro.Plano plano = planos.computeIfAbsent(LixoNasRuas.chave(mv.x() >> 4, mv.z() >> 4),
							k -> PlanoDoMetro.doChunk(metro, mv.x() & ~15, mv.z() & ~15));
					assertTrue(InterioresDoMetro.assentaNoPlano(mv, plano), "o miúdo não assenta no plano do chunk: " + mv);
					porMovel.merge(mv.mobilia(), 1, Integer::sum);
					if (mv.mobilia().naLaje()) {
						naLaje++;
					} else {
						inteiros++;
					}
				}
				for (Interiores.Movel mv : InterioresDoMetro.doChao(metro.chaoEm(x0, z0, x1, z1), List.of(), metro.semente())) {
					antes++;
					PlanoDoMetro.Plano plano = planos.computeIfAbsent(LixoNasRuas.chave(mv.x() >> 4, mv.z() >> 4),
							k -> PlanoDoMetro.doChunk(metro, mv.x() & ~15, mv.z() & ~15));
					if (InterioresDoMetro.assentaNoPlano(mv, plano)) {
						antesAssentam++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o metrô assenta (%d metrópoles, %d estações de piso inteiro e %d de meia-laje): %d miúdos de bloco inteiro e %d"
				+ " na camada fina, todos no plano do chunk; antes, %d de %d assentavam; %s%n", metros, estacoes[0], estacoes[1], inteiros, naLaje, antesAssentam,
				antes, porMovel);
		assertEquals(4, metros, "faltou metrópole com metrô na amostra");
		assertTrue(estacoes[0] > 0 && estacoes[1] > 0, "a amostra sem as duas alturas de plataforma");
		assertTrue(naLaje > 0 && inteiros > 0, "faltou a camada fina ou o miúdo de bloco inteiro");
		assertTrue(antesAssentam < antes, "antes já assentava tudo: a falha seria outra");
	}
}
