package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * Os postes de luz pela conta (PostesDeLuz, 07/10/2026): a mesma regra que a Estrada.postes e a Sinalizacao tinham
 * (a estação, o lado, a coluna e o sorteio 31), o batido tirado dos inteiros, e a medida dos postes das ruas que a
 * laje da calçada recusa (a pergunta para o dono). As cidades são as do SinalizacaoTest.
 */
class PostesDeLuzTest {
	private static final Povoados SAL = new Povoados(4242, (x, z) -> false);
	private static final Povoados METRO_SAL = new Povoados(91, (x, z) -> false);
	private static final Povoado METRO = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
	private static final Trecho RODOVIA_DA_METRO = METRO_SAL.trecho(new Povoado(Povoados.Tipo.VILA, 8000, -6000, 120, 3), METRO);
	private static final Povoados VILA_SAL = new Povoados(77, (x, z) -> false);
	private static final Povoado VILA = new Povoado(Povoados.Tipo.VILA, 1000, 2000, 130, 4242);
	private static final Trecho RODOVIA_DA_VILA = VILA_SAL.trecho(new Povoado(Povoados.Tipo.VILA, -1500, 300, 100, 1), VILA);
	private static final double[] PESOS = {25, 25, 25, 25};

	/** O poste da regra antiga (Estrada.postes antes de 07/10/2026), copiada: {lado, x, z, sorte}, ou null. */
	private static double[] antigo(Trecho t, Desgaste d, long k) {
		double espaco = t.via() == Via.AVENIDA ? 24 : t.rua() ? 20 : 36;
		double pontas = t.rua() ? 6 : 80;
		double s = k * espaco + espaco / 2;
		if (s < pontas || s > t.comprimento() - pontas || d.destruido(t, s)) {
			return null;
		}
		int lado = (k & 1) == 0 ? 1 : -1;
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		double nx = -dir[1];
		double nz = dir[0];
		int bx = (int) Math.floor(p[0] + nx * lado * (t.via().borda - 0.5));
		int bz = (int) Math.floor(p[1] + nz * lado * (t.via().borda - 0.5));
		return new double[] {lado, bx, bz, d.dado(t.semente(), k, 31)};
	}

	/** A cópia antiga da Sinalizacao (posteDeLuz). */
	private static boolean pertoAntigo(Trecho t, Desgaste d, double s, int lado, double folga) {
		double espaco = t.via() == Via.AVENIDA ? 24 : t.rua() ? 20 : 36;
		double pontas = t.rua() ? 6 : 80;
		for (long k = (long) Math.floor((s - folga) / espaco) - 1; k <= (long) Math.ceil((s + folga) / espaco); k++) {
			double sk = k * espaco + espaco / 2;
			int ladoK = (k & 1) == 0 ? 1 : -1;
			if (ladoK == lado && Math.abs(sk - s) < folga && sk >= pontas && sk <= t.comprimento() - pontas && !d.destruido(t, sk)) {
				return true;
			}
		}
		return false;
	}

	/** Rodovias entre vilas, ruas e avenidas retas, e as ruas da metrópole. */
	private static List<Trecho> trechos() {
		List<Trecho> lista = new ArrayList<>();
		for (int i = 0; i < 40; i++) {
			lista.add(SAL.trecho(new Povoado(Povoados.Tipo.VILA, i * 5000, 0, 100, 10 + i), new Povoado(Povoados.Tipo.VILA, i * 5000 + 3000, 1500, 100,
					1000 + i)));
			Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 0, 0, 77 + i);
			Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 400, 0, 177 + i);
			lista.add(i % 3 == 0 ? Povoados.avenida(a, b) : Povoados.rua(a, b));
		}
		lista.addAll(PlantaDaMetropole.de(METRO, METRO_SAL, new Greide((x, z) -> 66), List.of(RODOVIA_DA_METRO), PESOS).ruas());
		return lista;
	}

	/**
	 * A regra de antes (a atualização de variação, 17/10/2026): as ruas e as avenidas com a rede de hoje, e as rodovias na regra de antes
	 * (RedeDaRodovia.naRegraDeAntes: a prova de que, sem os regimes, a conta é a de antes, poste a poste). As rodovias com a rede são do
	 * RedeDaRodoviaTest.
	 */
	@Test
	void aRegraEAMesmaDaEstradaEDaSinalizacao() {
		conferir(true);
		RedeDaRodovia.naRegraDeAntes(() -> {
			conferir(false);
			return null;
		});
	}

	private static void conferir(boolean soAsRuas) {
		Desgaste d = new Desgaste(SAL);
		Map<String, Integer> estados = new TreeMap<>();
		int postes = 0;
		double kmDeRodovia = 0;
		int batidosNaRodovia = 0;
		SplittableRandom r = new SplittableRandom(7);
		for (Trecho t : trechos()) {
			if (soAsRuas && !t.rua()) {
				continue;
			}
			double espaco = PostesDeLuz.espaco(t);
			List<PostesDeLuz.Poste> todos = PostesDeLuz.doTrecho(t, d);
			int i = 0;
			if (!t.rua()) {
				kmDeRodovia += t.comprimento() / 1000;
			}
			for (long k = -3; k <= (long) Math.ceil(t.comprimento() / espaco) + 3; k++) {
				double[] velho = antigo(t, d, k);
				PostesDeLuz.Poste p = PostesDeLuz.daEstacao(t, d, k);
				if (velho == null) {
					assertNull(p, "um poste a mais na estação " + k + " de " + t.via());
					continue;
				}
				assertNotNull(p, "um poste a menos na estação " + k);
				assertEquals(p, todos.get(i++), "o doTrecho e o daEstacao");
				assertEquals((int) velho[0], p.lado());
				assertEquals((int) velho[1], p.x());
				assertEquals((int) velho[2], p.z());
				double sorte = velho[3];
				PostesDeLuz.Estado esperado = sorte < 0.35 ? PostesDeLuz.Estado.INTEIRO : sorte < 0.6 ? PostesDeLuz.Estado.TOCO
						: sorte < 0.8 ? PostesDeLuz.Estado.CAIDO : PostesDeLuz.Estado.SUMIDO;
				// o batido sai do começo dos inteiros
				if (esperado == PostesDeLuz.Estado.INTEIRO && sorte < PostesDeLuz.CHANCE_BATIDO) {
					esperado = PostesDeLuz.Estado.BATIDO;
				}
				assertEquals(esperado, p.estado());
				if (p.estado() == PostesDeLuz.Estado.TOCO) {
					assertEquals(1 + (int) ((sorte - 0.35) / 0.25 * 3), p.toco());
				}
				if (p.estado() == PostesDeLuz.Estado.BATIDO) {
					assertTrue(p.toco() == 1 || p.toco() == 2, "o toco do batido: " + p.toco());
					batidosNaRodovia += t.rua() ? 0 : 1;
				}
				estados.merge(p.estado().name(), 1, Integer::sum);
				postes++;
			}
			assertEquals(i, todos.size(), "o doTrecho com postes a mais");
			// a cópia da Sinalizacao: a mesma resposta em 200 perguntas por trecho
			for (int j = 0; j < 200; j++) {
				double s = r.nextDouble() * t.comprimento();
				int lado = r.nextBoolean() ? 1 : -1;
				double folga = 1 + r.nextDouble() * 6;
				assertEquals(pertoAntigo(t, d, s, lado, folga), PostesDeLuz.perto(t, d, s, lado, folga), "perto de " + s + " (" + lado + ")");
			}
		}
		System.out.printf("[medida] postes de luz de 40 rodovias, 40 ruas e avenidas e da metrópole de raio 460: %d, %s; batidos na rodovia, %.2f por km%n",
				postes, estados, batidosNaRodovia / kmDeRodovia);
		int batidos = estados.getOrDefault("BATIDO", 0);
		assertTrue(soAsRuas || batidos > postes * 0.02 && batidos < postes * 0.05, "batidos: " + batidos + " de " + postes);
	}

	@Test
	void aMesmaContaDaOMesmoPoste() {
		Desgaste d = new Desgaste(SAL);
		for (Trecho t : trechos()) {
			assertEquals(PostesDeLuz.doTrecho(t, d), PostesDeLuz.doTrecho(t, new Desgaste(SAL)));
		}
	}

	/**
	 * Os postes das ruas e das avenidas (⛑ 07/10/2026): a coluna do poste de luz só é firme no meio bloco (a calçada
	 * inteira) ou onde a placa de cima da calçada falta; a laje de baixo não é firme por cima, e ~40% dos postes desenhados
	 * não nasciam. O dono mandou consertar ("Pode consertar os postes"): a Estrada troca a laje pela sapata. Mede quantos
	 * ficam na sapata e confere que todo poste que não sumiu nasce (no chão firme ou na laje).
	 */
	@Test
	void osPostesDasRuasNascemTodos() {
		List<String> linhas = new ArrayList<>();
		int desenhadosTodos = 0;
		int firmesTodos = 0;
		// a metrópole e as 13 vilas do SinalizacaoTest
		List<Object[]> cidades = new ArrayList<>();
		Greide gm = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		cidades.add(new Object[] {"metrópole", PlantaDaMetropole.de(METRO, METRO_SAL, gm, List.of(RODOVIA_DA_METRO), PESOS).ruas(), gm,
				new Desgaste(METRO_SAL)});
		Greide gv = new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
		List<Trecho> ruasDasVilas = new ArrayList<>(PlantaDaVila.de(VILA, VILA_SAL, gv, List.of(RODOVIA_DA_VILA), PESOS).ruas());
		for (int i = 0; i < 12; i++) {
			ruasDasVilas.addAll(PlantaDaVila.de(new Povoado(Povoados.Tipo.VILA, 1000 + i * 4096, 2000, 100 + i * 4, 4242 + i), VILA_SAL, gv, List.of(),
					PESOS).ruas());
		}
		cidades.add(new Object[] {"13 vilas", ruasDasVilas, gv, new Desgaste(VILA_SAL)});
		for (Object[] cidade : cidades) {
			@SuppressWarnings("unchecked")
			List<Trecho> ruas = (List<Trecho>) cidade[1];
			Greide g = (Greide) cidade[2];
			Desgaste d = (Desgaste) cidade[3];
			int desenhados = 0;
			int naCalcada = 0;
			int firmes = 0;
			int visiveis = 0;
			int nascem = 0;
			int batidos = 0;
			int batidosFirmes = 0;
			int naSapata = 0;
			for (Trecho t : ruas) {
				for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, d)) {
					desenhados++;
					Leito l = Leito.em(ruas, p.x(), p.z());
					if (l == null || l.rua().semente() != t.semente() || l.faixa() != Leito.Faixa.CALCADA) {
						continue;
					}
					naCalcada++;
					boolean firme = PostesDeLuz.firme(p, t, d, g);
					firmes += firme ? 1 : 0;
					// nasce em chão firme ou na laje (a sapata): os outros chãos não firmes não existem na calçada da rua
					if (p.estado() != PostesDeLuz.Estado.SUMIDO) {
						visiveis++;
						double hp = g.altura(t, Math.max(0, Math.min(t.comprimento(), Povoados.posicao(t, p.x() + 0.5, p.z() + 0.5).estacao())));
						boolean naLaje = Leito.topoDaCalcada(d, p.x(), p.z(), hp) == Math.floor(hp) + 1.5;
						assertTrue(firme || naLaje, "um poste sem chão firme e fora da laje: " + p);
						nascem++;
						naSapata += firme ? 0 : 1;
					}
					if (p.estado() == PostesDeLuz.Estado.BATIDO) {
						batidos++;
						batidosFirmes += firme ? 1 : 0;
						// o batido sem chão firme está em cima da laje (o topo meio bloco acima da pista): a Estrada só troca a
						// laje pela sapata, e noutro chão sem firmeza ele não nasceria
						double h = g.altura(t, Math.max(0, Math.min(t.comprimento(), Povoados.posicao(t, p.x() + 0.5, p.z() + 0.5).estacao())));
						assertTrue(firme || Leito.topoDaCalcada(d, p.x(), p.z(), h) == Math.floor(h) + 1.5, "o batido fora da laje e sem chão firme");
					}
				}
			}
			desenhadosTodos += naCalcada;
			firmesTodos += firmes;
			linhas.add(String.format("%s: %d desenhados, %d na calçada da própria rua, %d firmes (%.0f%%); dos que não sumiram, %d de %d nascem, %d na "
					+ "sapata; %d batidos, %d em chão firme e %d na laje", cidade[0], desenhados, naCalcada, firmes, 100.0 * firmes / Math.max(1, naCalcada), nascem,
					visiveis, naSapata, batidos, batidosFirmes, batidos - batidosFirmes));
		}
		System.out.printf("[medida] os postes de luz das ruas e avenidas (a laje da calçada vira a sapata): %s%n",
				String.join("; ", linhas));
		assertTrue(desenhadosTodos > 100, "postes nas calçadas: " + desenhadosTodos);
		assertTrue(firmesTodos < desenhadosTodos, "nenhum recusado");
	}
}
