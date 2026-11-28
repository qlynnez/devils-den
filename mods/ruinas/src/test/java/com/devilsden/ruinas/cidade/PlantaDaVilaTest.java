package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SortedSet;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/** A planta da vila confere com a proposta do M3b (04/10/2026). O estrago dos prédios está no ArquitetoTest. */
class PlantaDaVilaTest {
	private static final Povoados POVOADOS = new Povoados(77, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};
	private static final Povoado VILA = new Povoado(Povoados.Tipo.VILA, 1000, 2000, 130, 4242);
	/** Uma rodovia passando pela vila de sudoeste a nordeste, até o centro. */
	private static final Trecho RODOVIA = POVOADOS.trecho(new Povoado(Povoados.Tipo.VILA, -1500, 300, 100, 1), VILA);

	private static Greide terreno() {
		return new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
	}

	private static PlantaDaVila planta() {
		return PlantaDaVila.de(VILA, POVOADOS, terreno(), List.of(RODOVIA), PESOS);
	}

	@Test
	void mesmaVilaMesmaPlanta() {
		PlantaDaVila a = planta();
		PlantaDaVila b = planta();
		assertEquals(a.predios(), b.predios());
		assertEquals(a.explosoes(), b.explosoes());
		assertEquals(a.ruas().size(), b.ruas().size());
	}

	@Test
	void temRuasPracaEPredios() {
		PlantaDaVila p = planta();
		Map<Tipo, Integer> tipos = new TreeMap<>();
		for (Predio predio : p.predios()) {
			tipos.merge(predio.tipo(), 1, Integer::sum);
		}
		System.out.printf("[medida] vila de raio %d: %d ruas, %d explosões, prédios %s%n", VILA.raio(), p.ruas().size(),
				p.explosoes().size(), tipos);
		assertEquals(1, tipos.getOrDefault(Tipo.PRACA, 0));
		assertTrue(p.ruas().size() >= 8, "ruas: " + p.ruas().size());
		int construidos = 0;
		for (Predio predio : p.predios()) {
			construidos += predio.tipo() != Tipo.PRACA && predio.tipo() != Tipo.MURO ? 1 : 0;
		}
		assertTrue(construidos >= 20 && construidos <= 120, "prédios: " + construidos);
	}

	@Test
	void temEstabelecimentosGrandesELojasDeRua() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		int grandes = 0;
		int lojas = 0;
		int vilas = 0;
		for (int i = 0; i < 12; i++) {
			Povoado vila = new Povoado(Povoados.Tipo.VILA, 1000 + i * 4096, 2000, 100 + i * 4, 4242 + i);
			PlantaDaVila p = PlantaDaVila.de(vila, POVOADOS, terreno(), List.of(), PESOS);
			vilas++;
			for (Predio predio : p.predios()) {
				if (!predio.tipo().estabelecimento()) {
					continue;
				}
				// o banco e a oficina (o comércio, 16/10/2026) são lotes de casa trocados: contam com os pequenos
				boolean pequeno = predio.tipo() == Tipo.LOJA || predio.tipo() == Tipo.FARMACIA || predio.tipo() == Tipo.CONVENIENCIA
						|| predio.tipo() == Tipo.BANCO || predio.tipo() == Tipo.OFICINA;
				if (pequeno) {
					lojas++;
				} else {
					grandes++;
					// o grande ocupa o miolo do quarteirão: maior que qualquer lote de casa
					assertTrue(predio.largura() >= 15 && predio.profundidade() >= 15, "estabelecimento pequeno demais: " + predio);
				}
			}
		}
		System.out.printf("[medida] %d vilas: %d estabelecimentos grandes e %d lojas de rua%n", vilas, grandes, lojas);
		assertTrue(grandes >= vilas, "estabelecimentos grandes: " + grandes);
		assertTrue(lojas >= 2 * vilas, "lojas de rua: " + lojas);
			return null;
		});
	}

	@Test
	void prediosNaoSeEncostamNemSaemDoCirculo() {
		List<Predio> predios = planta().predios();
		for (int i = 0; i < predios.size(); i++) {
			Predio a = predios.get(i);
			for (int[] c : new int[][] {{a.x0(), a.z0()}, {a.x1(), a.z0()}, {a.x0(), a.z1()}, {a.x1(), a.z1()}}) {
				assertTrue(Math.hypot(c[0] - VILA.x(), c[1] - VILA.z()) <= VILA.raio(), "fora do círculo: " + a);
			}
			for (int j = i + 1; j < predios.size(); j++) {
				assertFalse(a.encosta(predios.get(j).x0(), predios.get(j).z0(), predios.get(j).x1(), predios.get(j).z1(), 0),
						"encostados: " + a + " e " + predios.get(j));
			}
		}
	}

	@Test
	void nenhumPredioNaRuaNemNaRodovia() {
		PlantaDaVila p = planta();
		for (Predio predio : p.predios()) {
			if (predio.tipo() == Tipo.PRACA) {
				continue;
			}
			for (int x = predio.x0(); x <= predio.x1(); x++) {
				for (int z = predio.z0(); z <= predio.z1(); z++) {
					for (Trecho rua : p.ruas()) {
						double lado = Math.abs(Povoados.posicao(rua, x + 0.5, z + 0.5).lado());
						assertTrue(lado > PlantaDaVila.MEIA_RUA + 0.5, "prédio na rua: " + predio + " em " + x + "," + z);
					}
					assertTrue(Math.abs(Povoados.posicao(RODOVIA, x + 0.5, z + 0.5).lado()) > 7, "prédio na rodovia: " + predio);
				}
			}
		}
	}

	@Test
	void asEsquinasRespeitamASubidaEOCentroFicaNaAlturaDaVila() {
		Greide g = terreno();
		PlantaDaVila p = PlantaDaVila.de(VILA, POVOADOS, g, List.of(RODOVIA), PESOS);
		for (Trecho rua : p.ruas()) {
			double subida = Math.abs(g.alturaDoNo(rua.b()) - g.alturaDoNo(rua.a())) / rua.comprimento();
			assertTrue(subida <= Greide.INCLINACAO_MAXIMA + 1e-6, "rua íngreme: " + subida);
			if (rua.a().equals(VILA)) {
				assertEquals(g.alturaDoNo(VILA), g.altura(rua, 0), 1e-9);
			}
		}
	}

	@Test
	void oPisoDoPredioFicaUmAcimaDaRuaDaFrente() {
		Greide g = terreno();
		PlantaDaVila p = PlantaDaVila.de(VILA, POVOADOS, g, List.of(RODOVIA), PESOS);
		int conferidos = 0;
		for (Predio predio : p.predios()) {
			if (predio.tipo() == Tipo.PRACA) {
				continue;
			}
			// o meio da fachada e a rua mais perto dele
			double fx = switch (predio.frente()) {
				case OESTE -> predio.x0() - 0.5;
				case LESTE -> predio.x1() + 1.5;
				default -> (predio.x0() + predio.x1() + 1) / 2.0;
			};
			double fz = switch (predio.frente()) {
				case NORTE -> predio.z0() - 0.5;
				case SUL -> predio.z1() + 1.5;
				default -> (predio.z0() + predio.z1() + 1) / 2.0;
			};
			// a rua da frente: paralela à fachada, a 1 bloco dela (o quintal) mais a meia rua
			boolean fachadaEmZ = predio.frente() == Predio.Frente.OESTE || predio.frente() == Predio.Frente.LESTE;
			Trecho melhor = null;
			Povoados.Posicao pos = null;
			for (Trecho rua : p.ruas()) {
				boolean ruaNorteSul = rua.a().x() == rua.b().x();
				Povoados.Posicao q = Povoados.posicao(rua, fx, fz);
				if (ruaNorteSul == fachadaEmZ && Math.abs(q.lado()) < 7 && (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado()))) {
					pos = q;
					melhor = rua;
				}
			}
			if (melhor == null) {
				continue;
			}
			int esperado = (int) Math.floor(g.altura(melhor, pos.estacao())) + 1;
			assertTrue(Math.abs(predio.piso() - esperado) <= 1, "piso " + predio.piso() + " e a rua pede " + esperado);
			conferidos++;
		}
		assertTrue(conferidos > 10);
	}

	// ================================================================== a vocação da vila (a decoração parte 3, a frente 1R, 18/10/2026)
	/** O kit planejado da regra de antes (a ordem e as chances fixas de antes da vocação, o mesmo sorteio): para comparar. */
	static SortedSet<String> kitDeAntes(Povoado v, Povoados p) {
		Tipo[] ordem = {Tipo.IGREJA, Tipo.MERCADO, Tipo.ESCOLA, Tipo.DELEGACIA, Tipo.HOSPITAL, Tipo.SHOPPING, Tipo.BOMBEIROS, Tipo.GALPAO};
		double[] chance = {0.8, 0.9, 0.85, 0.6, 0.45, 0.25, 0.35, 0.4};
		SortedSet<String> l = new java.util.TreeSet<>();
		int quantos = 1 + v.raio() / 45;
		for (int k = 0; k < ordem.length && l.size() < quantos; k++) {
			if (ordem[k] == Tipo.SHOPPING && v.raio() < 120 || ordem[k] == Tipo.HOSPITAL && v.raio() < 100 || p.dado(v.semente(), 20 + k, 501) >= chance[k]) {
				continue;
			}
			l.add(ordem[k].name());
		}
		return l;
	}

	/** As vilas de um quadrado de 40 × 40 células de vila do mundo 11, por célula. */
	private static Map<Long, Povoado> vilasDoMundo(Povoados p) {
		Map<Long, Povoado> vilas = new java.util.LinkedHashMap<>();
		for (int cx = 0; cx < 40; cx++) {
			for (int cz = 0; cz < 40; cz++) {
				Povoado v = p.noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA) {
					vilas.put(((long) cx << 32) ^ (cz & 0xFFFFFFFFL), v);
				}
			}
		}
		return vilas;
	}

	/**
	 * A VOCAÇÃO (a pendência do kit da vila): nenhuma vizinha (as 8 células em volta) com o mesmo kit planejado; a igreja, o mercado e a
	 * escola continuam comuns (±15 pontos da regra de antes); e o mesmo kit numa caminhada de 10 km (a conta aproximada do medidor: de vila
	 * em vila vizinha pela rede) cai para ≤ 0,4.
	 */
	@Test
	void aVocacaoVariaOKitENaoRepeteOdaVizinha() {
		vocacao(HashDeAntes.povoados(HashDeAntes.MUNDO), "o mapa de antes");
	}

	/**
	 * A 1R NO MAPA DO JOGO (a reverificação da J2, 28/11/2026): as vagas a mais da área completavam o kit igual ao de uma vizinha (3,47% dos
	 * pares); com a regra da 1R nas vagas a mais (PlantaDaVila.planejadoEmOrdem), o mesmo ≤ 1% do mapa de antes.
	 */
	@Test
	void aVocacaoNoMapaDoJogo() {
		long sal = HashDeAntes.MUNDO;
		vocacao(Povoados.doJogo(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> com.devilsden.terra.vulcao.Vulcoes.naRegiao(sal, x, z)),
				"o mapa do jogo");
	}

	static void vocacao(Povoados p, String mapa) {
		Map<Long, Povoado> vilas = vilasDoMundo(p);
		Map<Long, SortedSet<String>> novo = new HashMap<>();
		Map<Long, SortedSet<String>> velho = new HashMap<>();
		Map<String, Integer> vocacoes = new java.util.TreeMap<>();
		for (Map.Entry<Long, Povoado> e : vilas.entrySet()) {
			int t = PlantaDaVila.tentativa(e.getValue(), p);
			novo.put(e.getKey(), PlantaDaVila.kitPlanejado(e.getValue(), p, t));
			velho.put(e.getKey(), kitDeAntes(e.getValue(), p));
			vocacoes.merge(PlantaDaVila.kit(e.getValue(), p, t).vocacao().name(), 1, Integer::sum);
		}
		int pares = 0;
		int iguaisNovo = 0;
		int iguaisVelho = 0;
		for (long k : vilas.keySet()) {
			int cx = (int) (k >> 32);
			int cz = (int) k;
			for (int dx = 0; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (dx == 0 && dz <= 0) {
						continue;
					}
					long o = ((long) (cx + dx) << 32) ^ (cz + dz & 0xFFFFFFFFL);
					if (!vilas.containsKey(o)) {
						continue;
					}
					pares++;
					iguaisNovo += novo.get(k).equals(novo.get(o)) ? 1 : 0;
					iguaisVelho += velho.get(k).equals(velho.get(o)) ? 1 : 0;
				}
			}
		}
		double[] fracNovo = new double[3];
		double[] fracVelho = new double[3];
		String[] marcos = {"IGREJA", "MERCADO", "ESCOLA"};
		for (long k : vilas.keySet()) {
			for (int i = 0; i < 3; i++) {
				fracNovo[i] += novo.get(k).contains(marcos[i]) ? 1.0 / vilas.size() : 0;
				fracVelho[i] += velho.get(k).contains(marcos[i]) ? 1.0 / vilas.size() : 0;
			}
		}
		// as caminhadas de 10 km pela rede (a conta aproximada do medidor, que anda pelas rodovias de vila em vila): de uma vila sorteada, para
		// uma vizinha (as 8 células em volta) sorteada, até somar 10 km; o kit repetido na mesma caminhada
		java.util.SplittableRandom r = new java.util.SplittableRandom(20261018);
		List<Long> chaves = new ArrayList<>(vilas.keySet());
		int caminhadas = 600;
		int repNovo = 0;
		int repVelho = 0;
		int vistas = 0;
		for (int c = 0; c < caminhadas; c++) {
			long aqui = chaves.get(r.nextInt(chaves.size()));
			double andado = 0;
			Set<SortedSet<String>> vistoNovo = new HashSet<>();
			Set<SortedSet<String>> vistoVelho = new HashSet<>();
			Set<Long> passou = new HashSet<>();
			while (true) {
				if (passou.add(aqui)) {
					vistas++;
					repNovo += vistoNovo.add(novo.get(aqui)) ? 0 : 1;
					repVelho += vistoVelho.add(velho.get(aqui)) ? 0 : 1;
				}
				List<Long> vizinhas = new ArrayList<>();
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						long o = ((long) ((int) (aqui >> 32) + dx) << 32) ^ ((int) aqui + dz & 0xFFFFFFFFL);
						if ((dx != 0 || dz != 0) && vilas.containsKey(o) && !passou.contains(o)) {
							vizinhas.add(o);
						}
					}
				}
				if (vizinhas.isEmpty()) {
					break;
				}
				long proxima = vizinhas.get(r.nextInt(vizinhas.size()));
				andado += vilas.get(aqui).distancia(vilas.get(proxima).x(), vilas.get(proxima).z());
				if (andado > 10000) {
					break;
				}
				aqui = proxima;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a vocação (" + mapa + ") em %d vilas do mundo 11: %s; vizinhas com o mesmo kit %d de %d pares (antes %d); a igreja %.0f%%, "
				+ "o mercado %.0f%%, a escola %.0f%% (antes %.0f, %.0f, %.0f%%); o mesmo kit por caminhada de 10 km pela rede %.2f (antes %.2f; %.1f vilas por caminhada)%n",
				vilas.size(), vocacoes, iguaisNovo, pares, iguaisVelho, 100 * fracNovo[0], 100 * fracNovo[1], 100 * fracNovo[2], 100 * fracVelho[0],
				100 * fracVelho[1], 100 * fracVelho[2], repNovo / (double) caminhadas, repVelho / (double) caminhadas, vistas / (double) caminhadas);
		assertTrue(iguaisNovo <= pares / 100, "vizinhas com o mesmo kit: " + iguaisNovo);
		for (int i = 0; i < 3; i++) {
			assertTrue(Math.abs(fracNovo[i] - fracVelho[i]) <= 0.15, marcos[i] + ": " + fracNovo[i] + " contra " + fracVelho[i]);
		}
		// a caminhada desta conta (de vila em vila vizinha) mede 0,31 e fica no teto de 0,4. O dono, 25/10/2026 (docs/design/01-capitulo-1-
		// ambientacao.md, "A volta ao Max e as decisões da onda 1 da decoração 3"): o kit da vila fica em 0,47 por caminhada no MEDIDOR do dev (a
		// caminhada de 10 km pelas rodovias; a meta era 0,4): a catraca dele vale o medido (o Relatorio.catracas)
		assertTrue(repNovo / (double) caminhadas <= 0.4, "o mesmo kit por caminhada: " + repNovo / (double) caminhadas);
		assertTrue(repNovo < repVelho, "a vocação não diminuiu a repetição");
	}

	/**
	 * A PROVA DO LIMITE da vocação: na regra de antes, a vila de antes; com a vocação, só mudam os estabelecimentos grandes e o que fica no
	 * quarteirão deles (os lotes de casa que ele ocupava ou deixou, o comércio que escolhe entre os que sobraram); as ruas e as explosões
	 * iguais.
	 */
	@Test
	void comAVocacaoSoMudaOKit() {
		int mudaram = 0;
		int vilas = 0;
		for (int i = 0; i < 12; i++) {
			Povoado vila = new Povoado(Povoados.Tipo.VILA, 1000 + i * 4096, 2000, 100 + i * 4, 4242 + i);
			// na regra de antes da 3R (31/10/2026: o coreto marca a praça pela vocação; o limite dele é do Frente3RTest)
			PlantaDaVila novo = com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> PlantaDaVila.de(vila, POVOADOS, terreno(), List.of(), PESOS));
			PlantaDaVila velho = RegraDaParte3.naRegraDeAntes(() -> PlantaDaVila.de(vila, POVOADOS, terreno(), List.of(), PESOS));
			vilas++;
			assertEquals(velho.ruas().size(), novo.ruas().size());
			assertEquals(velho.explosoes(), novo.explosoes());
			List<int[]> quarteiroes = new ArrayList<>();
			for (PlantaDaVila pl : List.of(novo, velho)) {
				for (Predio p : pl.predios()) {
					boolean grande = p.tipo().estabelecimento() && p.tipo() != Tipo.LOJA && p.tipo() != Tipo.FARMACIA && p.tipo() != Tipo.CONVENIENCIA
							&& p.tipo() != Tipo.POSTO;
					if (grande) {
						quarteiroes.add(new int[] {p.x0() - 20, p.z0() - 20, p.x1() + 20, p.z1() + 20});
					}
				}
			}
			Set<Predio> deAntes = new HashSet<>(velho.predios());
			Set<Predio> deHoje = new HashSet<>(novo.predios());
			boolean mudou = false;
			for (PlantaDaVila pl : List.of(novo, velho)) {
				for (Predio p : pl.predios()) {
					if (deAntes.contains(p) && deHoje.contains(p)) {
						continue;
					}
					mudou = true;
					boolean noKit = false;
					for (int[] q : quarteiroes) {
						noKit |= p.encosta(q[0], q[1], q[2], q[3], 0);
					}
					assertTrue(noKit, "um prédio fora do kit mudou: " + p);
				}
			}
			mudaram += mudou ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite da vocação: %d de %d vilas mudaram, só nos quarteirões do kit%n", mudaram, vilas);
		assertTrue(mudaram > 0, "a vocação não mudou nenhuma vila");
	}
}
