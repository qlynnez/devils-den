package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A REDE DA RODOVIA (a atualização de variação, a frente 1E, 17/10/2026; o plano da variação §5.4 A e B, as frequências e as provas): no
 * mundo 11 (o do HashDeAntes, com tudo), as rodovias a até raio + 420 das metrópoles das 16 × 16 células: as partes de cada regime, os
 * postes de um lado só por pedaço, a madeira só nas estações pares, os estados (o torto e o inclinado no teto de 10%), os vãos com fio
 * esticado entre dois postes de pé (o alvo de 60 a 80%, o teto de 85%), nenhum fio esticado para um poste que falta, nenhum poste dentro
 * de um bloqueio militar (a caixa: as peças, o acampamento, os veículos), a sequência derrubada e o custo (só impresso).
 */
public class RedeDaRodoviaTest {
	/** As rodovias do mundo 11 perto das metrópoles (a mesma escolha do RodoviasDeAntesTest do Carros). */
	public static List<Trecho> rodovias(Rodovias r) {
		Map<Long, Trecho> trechos = new TreeMap<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				int a = m.raio() + 420;
				for (Trecho t : r.povoados().trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 0)) {
					if (!t.rua() && !t.ferrovia()) {
						trechos.put(t.semente(), t);
					}
				}
			}
		}
		return new ArrayList<>(trechos.values());
	}

	/** As rodovias de uma região de 24 × 24 km do mundo (a amostra da cobertura: as rodovias de vila a vila pesam o que pesam no mapa). */
	static List<Trecho> daRegiao(Rodovias r) {
		Map<Long, Trecho> trechos = new TreeMap<>();
		for (Trecho t : r.povoados().trechosPerto(0, 0, 24000, 24000, 0)) {
			if (!t.rua() && !t.ferrovia()) {
				trechos.put(t.semente(), t);
			}
		}
		return new ArrayList<>(trechos.values());
	}

	/** O pedaço de pé do trecho {de, até}: fora das pontas (80) e do pedaço que virou rua na metrópole. */
	static double[] util(Rodovias r, Trecho t) {
		double de = PostesDeLuz.pontas(t);
		double ate = t.comprimento() - PostesDeLuz.pontas(t);
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;
		for (int i = 0; i < t.xs().length; i++) {
			x0 = Math.min(x0, (int) t.xs()[i]);
			z0 = Math.min(z0, (int) t.zs()[i]);
			x1 = Math.max(x1, (int) t.xs()[i]);
			z1 = Math.max(z1, (int) t.zs()[i]);
		}
		double[] dePe = r.faixaConstruida(t, x0, z0, x1, z1);
		if (dePe != null) {
			de = Math.max(de, dePe[0]);
			ate = Math.min(ate, dePe[1]);
		}
		return new double[] {de, ate};
	}

	@Test
	void aCoberturaDaRegiao() {
		Rodovias r = HashDeAntes.comTudo();
		Desgaste d = r.desgaste();
		Map<String, Double> km = new TreeMap<>();
		double comPoste = 0;
		double total = 0;
		double comFio = 0;
		List<Trecho> rodovias = daRegiao(r);
		for (Trecho t : rodovias) {
			double[] u = util(r, t);
			for (RedeDaRodovia.Pedaco p : RedeDaRodovia.pedacos(t, d)) {
				double dentro = Math.max(0, Math.min(p.s1(), u[1]) - Math.max(p.s0(), u[0]));
				km.merge(p.regime().name(), dentro / 1000, Double::sum);
				comPoste += p.regime() != RedeDaRodovia.Regime.VAZIA ? dentro : 0;
				comFio += p.comFio() ? dentro : 0;
				total += dentro;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a cobertura da rede numa região de 24 × 24 km do mundo 11: %d rodovias, %.0f km de pé; com poste %.1f%% (alvo 85 a"
				+ " 88%%), com fio %.1f%%; os km por regime %s%n", rodovias.size(), total / 1000, 100 * comPoste / total, 100 * comFio / total, km);
		assertTrue(rodovias.size() > 100, "poucas rodovias: " + rodovias.size());
		assertTrue(comPoste / total > 0.80 && comPoste / total < 0.92, "a rodovia com poste: " + comPoste / total);
	}

	@Test
	void osCanaisNaoSeRepetem() {
		Set<Long> vistos = new HashSet<>();
		for (long c : RedeDaRodovia.CANAIS) {
			assertTrue(vistos.add(c), "o canal " + c + " repetido");
			assertTrue(c >= 2000 && c <= 2019, "o canal " + c + " fora da faixa da rede (2000 a 2019, o plano §9.4)");
		}
		// os de antes do poste (31 a 33) e do desgaste (11 a 18) ficam com eles
		for (long c = 11; c <= 33; c++) {
			assertTrue(!vistos.contains(c), "o canal " + c + " é de antes");
		}
	}

	@Test
	void asPartesDeCadaRegime() {
		long t0 = System.nanoTime();
		Rodovias r = HashDeAntes.comTudo();
		Desgaste d = r.desgaste();
		Greide g = r.greide();
		BasesDoMundo bases = BasesDoMundo.de(r);
		Map<String, Double> km = new TreeMap<>();
		Map<String, Integer> estados = new TreeMap<>();
		double comPoste = 0;
		double total = 0;
		int postes = 0;
		int tortos = 0;
		int vaosDePe = 0;
		int vaosEsticados = 0;
		int derrubadas = 0;
		int pedacosComFio = 0;
		int apagados = 0;
		int fios = 0;
		List<Trecho> rodovias = rodovias(r);
		for (Trecho t : rodovias) {
			List<RedeDaRodovia.Pedaco> pedacos = RedeDaRodovia.pedacos(t, d);
			assertEquals(0, pedacos.get(0).s0(), 1e-9, "o primeiro pedaço começa no 0");
			assertEquals(t.comprimento(), pedacos.get(pedacos.size() - 1).s1(), 1e-9, "o último acaba no fim");
			for (int i = 1; i < pedacos.size(); i++) {
				assertEquals(pedacos.get(i - 1).s1(), pedacos.get(i).s0(), 1e-9, "os pedaços emendam");
			}
			double[] u = util(r, t);
			double util = Math.max(0, u[1] - u[0]);
			for (RedeDaRodovia.Pedaco p : pedacos) {
				double dentro = Math.max(0, Math.min(p.s1(), u[1]) - Math.max(p.s0(), u[0]));
				km.merge(p.regime().name(), dentro / 1000, Double::sum);
				if (p.regime() != RedeDaRodovia.Regime.VAZIA) {
					comPoste += dentro;
				}
				pedacosComFio += p.comFio() ? 1 : 0;
				derrubadas += p.derrubada0() >= 0 ? 1 : 0;
			}
			total += util;
			List<PostesDeLuz.Poste> todos = PostesDeLuz.doTrecho(t, d);
			Map<Long, PostesDeLuz.Poste> porK = new TreeMap<>();
			double[] dePe = r.faixaConstruida(t, (int) t.xs()[0] - 600, (int) t.zs()[0] - 600, (int) t.xs()[0] + 600, (int) t.zs()[0] + 600);
			PassagensDaRodovia ferrovia = r.ferroviaNoChao().passagens(t);
			java.util.function.Predicate<PostesDeLuz.Poste> apagado = q -> ferrovia.apagaPoste(q) || RedeDaRodovia.apagaNoMundo(r, q);
			for (PostesDeLuz.Poste p : todos) {
				porK.put(p.k(), p);
				RedeDaRodovia.Pedaco pedaco = RedeDaRodovia.em(pedacos, p.estacao());
				assertEquals(pedaco.lado(), p.lado(), "um lado só por pedaço");
				if (p.feitio() == PostesDeLuz.Feitio.MADEIRA) {
					assertEquals(0, p.k() & 1, "a madeira só nas estações pares");
				}
				assertTrue(pedaco.regime() != RedeDaRodovia.Regime.VAZIA, "um poste no pedaço vazio");
				if (pedaco.derrubado(p.estacao())) {
					assertEquals(PostesDeLuz.Estado.CAIDO, p.estado(), "o derrubado de pé");
				}
				estados.merge(p.feitio() + " " + p.estado(), 1, Integer::sum);
				postes++;
				tortos += p.estado() == PostesDeLuz.Estado.TORTO || p.estado() == PostesDeLuz.Estado.INCLINADO ? 1 : 0;
				if (apagado.test(p)) {
					apagados++;
					// nenhum poste do mundo dentro de um bloqueio militar: este foi apagado; os outros, conferidos abaixo
					continue;
				}
				for (BloqueiosMilitares.Bloqueio b : bases.bloqueiosPerto(p.x(), p.z(), p.x(), p.z(), 0)) {
					int[] c = b.caixa();
					assertTrue(p.x() < c[0] || p.x() > c[2] || p.z() < c[1] || p.z() > c[3], "um poste dentro do bloqueio militar " + b.onde());
				}
				List<FichaDosFios.Fio> doPoste = FichaDosFios.doPoste(t, d, g, pedacos, p, FichaDosFios.base(t, g, p), apagado);
				fios += doPoste.size();
				for (FichaDosFios.Fio f : doPoste) {
					if (f.confere()) {
						// o meio-vão esticado: a outra ponta é um poste de pé, que segura fio e que o mundo tem
						PostesDeLuz.Poste outro = null;
						for (PostesDeLuz.Poste q : todos) {
							if (q.x() == f.cx() && q.z() == f.cz()) {
								outro = q;
							}
						}
						assertTrue(outro != null && outro.seguraFio() && !apagado.test(outro), "o fio esticado para um poste que falta: " + p);
					}
				}
			}
			// os vãos entre dois postes de pé (consecutivos no mesmo pedaço com fio, os dois no mundo)
			for (PostesDeLuz.Poste p : todos) {
				RedeDaRodovia.Pedaco pedaco = RedeDaRodovia.em(pedacos, p.estacao());
				int passo = p.feitio() == PostesDeLuz.Feitio.MADEIRA ? 2 : 1;
				PostesDeLuz.Poste n = porK.get(p.k() + passo);
				if (!pedaco.comFio() || n == null || !pedaco.tem(n.estacao()) || !p.seguraFio() || !n.seguraFio() || apagado.test(p) || apagado.test(n)
						|| dePe != null && (p.estacao() < dePe[0] || n.estacao() > dePe[1])) {
					continue;
				}
				vaosDePe++;
				vaosEsticados += FichaDosFios.vao(t, d, pedaco, p.k()) == FichaDosFios.Vao.ESTICADO ? 1 : 0;
			}
		}
		double fracao = comPoste / total;
		double esticados = vaosEsticados / (double) Math.max(1, vaosDePe);
		double kmTotal = total / 1000;
		System.out.printf(Locale.ROOT, "[medida] a rede da rodovia no mundo 11: %d rodovias, %.0f km; com poste %.1f%% (perto das metrópoles; a cobertura é a da região); os km por regime %s;"
				+ " %d postes %s; o torto e o inclinado %.1f%% (teto 10%%); %d vãos de pé, %.1f%% esticados (alvo 60 a 80%%, teto 85%%); %d pedaços com fio,"
				+ " %d sequências derrubadas (%.2f por 100 km); %d postes apagados (bloqueio, sítio, passagem); %d pedaços de fio; %.1f s%n", rodovias.size(),
				kmTotal, 100 * fracao, km, postes, estados, 100.0 * tortos / postes, vaosDePe, 100 * esticados, pedacosComFio, derrubadas,
				100 * derrubadas / kmTotal, apagados, fios, (System.nanoTime() - t0) / 1e9);
		assertTrue(rodovias.size() > 200, "poucas rodovias: " + rodovias.size());
		assertTrue(tortos <= 0.10 * postes, "o poste torto passou de 10%: " + tortos + " de " + postes);
		assertTrue(esticados >= 0.6 && esticados <= 0.85, "os vãos esticados: " + esticados);
		assertTrue(derrubadas > 0, "nenhuma sequência derrubada");
	}

	@Test
	void naRegraDeAntesOsPostesSaoOsDeAntes() {
		Rodovias r = HashDeAntes.comTudo();
		Desgaste d = r.desgaste();
		for (Trecho t : rodovias(r).subList(0, 40)) {
			List<PostesDeLuz.Poste> antes = RedeDaRodovia.naRegraDeAntes(() -> PostesDeLuz.doTrecho(t, d));
			for (PostesDeLuz.Poste p : antes) {
				assertEquals(PostesDeLuz.Feitio.SIMPLES, p.feitio());
				assertEquals((p.k() & 1) == 0 ? 1 : -1, p.lado(), "o lado alternado de antes");
				assertEquals(PostesDeLuz.estado(d.dado(t.semente(), p.k(), 31)), p.estado(), "o estado de antes");
			}
			assertTrue(!RedeDaRodovia.naRegraDeAntes(), "a regra de antes vazou da conta");
		}
	}
}
