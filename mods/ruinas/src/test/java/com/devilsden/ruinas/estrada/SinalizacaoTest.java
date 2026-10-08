package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaRodovia;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.estrada.Sinalizacao.Objeto;
import com.devilsden.ruinas.estrada.Sinalizacao.Pintura;
import com.devilsden.ruinas.estrada.Sinalizacao.Tipo;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O mobiliário das ruas (o ajuste do M4a, pedido do dono de 06/10/2026): nem toda esquina tem semáforo,
 * as faixas não saturam, os estados variam, tudo fica na calçada (ou na pista, ou no alto) e na altura da
 * rua, a PARE olha para quem chega, os pontos de ônibus ficam nas metrópoles e as placas nas vilas. As
 * cidades são as mesmas do PlantaDaMetropoleTest e do PlantaDaVilaTest.
 */
class SinalizacaoTest {
	private static final Povoados METRO_SAL = new Povoados(91, (x, z) -> false);
	private static final Povoado METRO = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
	private static final Trecho RODOVIA_DA_METRO = METRO_SAL.trecho(new Povoado(Povoados.Tipo.VILA, 8000, -6000, 120, 3), METRO);
	private static final Povoados VILA_SAL = new Povoados(77, (x, z) -> false);
	private static final Povoado VILA = new Povoado(Povoados.Tipo.VILA, 1000, 2000, 130, 4242);
	private static final Trecho RODOVIA_DA_VILA = VILA_SAL.trecho(new Povoado(Povoados.Tipo.VILA, -1500, 300, 100, 1), VILA);
	private static final double[] PESOS = {25, 25, 25, 25};

	private record Cidade(List<Trecho> ruas, List<Predio> predios, Sinalizacao sinais, Greide greide, Povoado centro, Rotatoria rotatoria) {
	}

	private static Greide terrenoDaMetropole() {
		return new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
	}

	private static Greide terrenoDaVila() {
		return new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
	}

	private static Cidade metropole() {
		Greide g = terrenoDaMetropole();
		PlantaDaMetropole p = PlantaDaMetropole.de(METRO, METRO_SAL, g, List.of(RODOVIA_DA_METRO), PESOS);
		return new Cidade(p.ruas(), p.predios(), Sinalizacao.daMetropole(p, METRO_SAL, g, new Desgaste(METRO_SAL), List.of(RODOVIA_DA_METRO)), g, METRO,
				p.rotatoria());
	}

	private static Cidade vila(Povoado vila, List<Trecho> rodovias) {
		Greide g = terrenoDaVila();
		PlantaDaVila p = PlantaDaVila.de(vila, VILA_SAL, g, rodovias, PESOS);
		return new Cidade(p.ruas(), p.predios(), Sinalizacao.daVila(p, VILA_SAL, g, new Desgaste(VILA_SAL), rodovias), g, vila, null);
	}

	/** As 12 vilas do PlantaDaVilaTest (sem rodovia) e a vila dele com a rodovia. */
	private static List<Cidade> vilas() {
		List<Cidade> vilas = new ArrayList<>();
		vilas.add(vila(VILA, List.of(RODOVIA_DA_VILA)));
		for (int i = 0; i < 12; i++) {
			vilas.add(vila(new Povoado(Povoados.Tipo.VILA, 1000 + i * 4096, 2000, 100 + i * 4, 4242 + i), List.of()));
		}
		return vilas;
	}

	/** As ruas que chegam em cada nó (a chave é a coluna), na ordem da planta. */
	private static Map<Long, List<Trecho>> incidentes(List<Trecho> ruas) {
		Map<Long, List<Trecho>> m = new LinkedHashMap<>();
		for (Trecho t : ruas) {
			for (Povoado no : new Povoado[] {t.a(), t.b()}) {
				m.computeIfAbsent(((long) no.x() << 32) ^ (no.z() & 0xFFFFFFFFL), k -> new ArrayList<>()).add(t);
			}
		}
		return m;
	}

	private static List<Objeto> doTipo(Sinalizacao s, Tipo tipo) {
		return s.objetos().stream().filter(o -> o.tipo() == tipo).toList();
	}

	private static String classe(List<Trecho> doNo) {
		boolean ns = false;
		boolean lo = false;
		for (Trecho t : doNo) {
			if (t.via() == Via.AVENIDA) {
				if (t.a().x() == t.b().x()) {
					ns = true;
				} else {
					lo = true;
				}
			}
		}
		return ns && lo ? "avenida x avenida" : ns || lo ? "avenida x rua" : "rua x rua";
	}

	@Test
	void mesmaCidadeMesmaSinalizacao() {
		Sinalizacao a = metropole().sinais();
		Sinalizacao b = metropole().sinais();
		assertEquals(a.objetos().size(), b.objetos().size());
		for (int i = 0; i < a.objetos().size(); i++) {
			Objeto x = a.objetos().get(i);
			Objeto y = b.objetos().get(i);
			assertEquals(x.tipo(), y.tipo());
			assertEquals(x.estado(), y.estado());
			assertEquals(x.blocos(), y.blocos());
		}
		assertEquals(a.pinturas(), b.pinturas());
	}

	@Test
	void nemTodaEsquinaTemSemaforo() {
		long inicio = System.nanoTime();
		Cidade c = metropole();
		double ms = (System.nanoTime() - inicio) / 1e6;
		Map<String, int[]> porClasse = new TreeMap<>();
		Map<Long, List<Trecho>> inc = incidentes(c.ruas());
		Map<Long, Objeto> cruzamentos = new HashMap<>();
		for (Objeto o : doTipo(c.sinais(), Tipo.CRUZAMENTO)) {
			cruzamentos.put(((long) o.x() << 32) ^ (o.z() & 0xFFFFFFFFL), o);
		}
		int nos = 0;
		for (Map.Entry<Long, List<Trecho>> e : inc.entrySet()) {
			Trecho t = e.getValue().get(0);
			Povoado no = ((t.a().x() == (int) (e.getKey() >> 32)) && t.a().z() == (int) (long) e.getKey()) ? t.a() : t.b();
			if (e.getValue().size() < 3 || no.equals(METRO)) {
				continue;
			}
			nos++;
			int[] conta = porClasse.computeIfAbsent(classe(e.getValue()), k -> new int[2]);
			conta[0]++;
			conta[1] += cruzamentos.containsKey(e.getKey()) ? 1 : 0;
		}
		int comSemaforo = cruzamentos.size();
		int postes = doTipo(c.sinais(), Tipo.SEMAFORO).size();
		StringBuilder sb = new StringBuilder();
		porClasse.forEach((k, v) -> sb.append(String.format(" %s %d de %d (%.0f%%);", k, v[1], v[0], 100.0 * v[1] / v[0])));
		System.out.printf("[medida] metrópole de raio %d: %d cruzamentos, %d com semáforo (%.0f%%), %d postes;%s planejada em %.0f ms%n", METRO.raio(), nos,
				comSemaforo, 100.0 * comSemaforo / nos, postes, sb, ms);
		assertTrue(comSemaforo >= 40 && comSemaforo <= 90, "com semáforo: " + comSemaforo);
		int[] aa = porClasse.get("avenida x avenida");
		int[] rr = porClasse.get("rua x rua");
		// ⚑ 80% dos cruzamentos de avenida com avenida, menos os da borda (metade) e os perto da rodovia (nenhum)
		assertTrue(aa[1] >= 0.45 * aa[0], "avenida x avenida: " + aa[1] + " de " + aa[0]);
		assertTrue(rr[1] <= 0.12 * rr[0], "rua x rua: " + rr[1] + " de " + rr[0]);
		int naVila = 0;
		int nosDaVila = 0;
		for (Cidade v : vilas()) {
			naVila += doTipo(v.sinais(), Tipo.CRUZAMENTO).size();
			for (List<Trecho> doNo : incidentes(v.ruas()).values()) {
				nosDaVila += doNo.size() >= 3 ? 1 : 0;
			}
		}
		System.out.printf("[medida] 13 vilas: %d cruzamentos, %d com semáforo%n", nosDaVila, naVila);
		assertTrue(naVila <= 0.15 * nosDaVila, "semáforos nas vilas: " + naVila);
	}

	@Test
	void osEstadosVariam() {
		Map<String, Integer> postes = new TreeMap<>();
		Map<String, Integer> placas = new TreeMap<>();
		Map<String, Integer> abrigos = new TreeMap<>();
		List<Sinalizacao> todas = new ArrayList<>();
		todas.add(metropole().sinais());
		// mais metrópoles, para a conta dos estados ter número
		for (int i = 1; i <= 3; i++) {
			Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000 + i * 20000, -3000, 400 + i * 30, 777 + i);
			Greide g = terrenoDaMetropole();
			PlantaDaMetropole p = PlantaDaMetropole.de(m, METRO_SAL, g, List.of(), PESOS);
			todas.add(Sinalizacao.daMetropole(p, METRO_SAL, g, new Desgaste(METRO_SAL), List.of()));
		}
		vilas().forEach(v -> todas.add(v.sinais()));
		for (Sinalizacao s : todas) {
			for (Objeto o : s.objetos()) {
				String estado = o.estado().split(",")[0];
				switch (o.tipo()) {
					case SEMAFORO -> postes.merge(estado, 1, Integer::sum);
					case PARE, PEDESTRE, ATENCAO, PONTO_VILA -> placas.merge(estado, 1, Integer::sum);
					case PONTO_METROPOLE -> abrigos.merge(estado, 1, Integer::sum);
					default -> {
					}
				}
			}
		}
		System.out.printf("[medida] estados: postes de semáforo %s; placas %s; abrigos %s%n", postes, placas, abrigos);
		confereVariedade("poste", postes, 6, 0.03, 0.40);
		confereVariedade("placa", placas, 5, 0.02, 0.60);
		confereVariedade("abrigo", abrigos, 6, 0.02, 0.40);
	}

	private static void confereVariedade(String nome, Map<String, Integer> estados, int quantos, double minimo, double maximo) {
		int total = estados.values().stream().mapToInt(Integer::intValue).sum();
		assertEquals(quantos, estados.size(), nome + ": " + estados);
		estados.forEach((k, v) -> {
			assertTrue(v >= minimo * total, nome + " " + k + " raro demais: " + estados);
			assertTrue(v <= maximo * total, nome + " " + k + " comum demais: " + estados);
		});
	}

	@Test
	void asFaixasNaoSaturam() {
		Cidade c = metropole();
		Map<Long, List<Trecho>> inc = incidentes(c.ruas());
		int aproximacoes = 0;
		for (Map.Entry<Long, List<Trecho>> e : inc.entrySet()) {
			if (e.getValue().size() >= 3 && e.getKey() != (((long) METRO.x() << 32) ^ (METRO.z() & 0xFFFFFFFFL))) {
				aproximacoes += e.getValue().size();
			}
		}
		List<Objeto> faixas = doTipo(c.sinais(), Tipo.FAIXA);
		double parte = (double) faixas.size() / aproximacoes;
		int faixasNaVila = 0;
		int aproximacoesNaVila = 0;
		for (Cidade v : vilas()) {
			faixasNaVila += doTipo(v.sinais(), Tipo.FAIXA).size();
			for (List<Trecho> doNo : incidentes(v.ruas()).values()) {
				aproximacoesNaVila += doNo.size() >= 3 ? doNo.size() : 0;
			}
		}
		System.out.printf("[medida] faixas de pedestre: metrópole %d de %d ruas que chegam num cruzamento (%.0f%%), %d colunas pintadas; 13 vilas %d de %d%n",
				faixas.size(), aproximacoes, 100 * parte, c.sinais().pinturas().size(), faixasNaVila, aproximacoesNaVila);
		assertTrue(parte >= 0.10 && parte <= 0.28, "parte das ruas com faixa: " + parte);
		assertTrue(faixasNaVila <= 0.15 * aproximacoesNaVila, "faixas nas vilas: " + faixasNaVila);
		// nenhum cruzamento sem semáforo tem faixa em todas as ruas
		Map<Long, Integer> porNo = new HashMap<>();
		for (Objeto f : faixas) {
			long perto = noMaisPerto(inc, f.x(), f.z());
			porNo.merge(perto, 1, Integer::sum);
		}
		Map<Long, Boolean> comSemaforo = new HashMap<>();
		for (Objeto o : doTipo(c.sinais(), Tipo.CRUZAMENTO)) {
			comSemaforo.put(((long) o.x() << 32) ^ (o.z() & 0xFFFFFFFFL), true);
		}
		porNo.forEach((no, n) -> assertTrue(comSemaforo.containsKey(no) || n < inc.get(no).size(), "faixa em todas as ruas de um cruzamento sem semáforo"));
	}

	/** A chave do nó (com 3 ruas ou mais) mais perto de (x, z). */
	private static long noMaisPerto(Map<Long, List<Trecho>> inc, int x, int z) {
		long melhor = 0;
		double menor = Double.MAX_VALUE;
		for (long k : inc.keySet()) {
			if (inc.get(k).size() < 3) {
				continue;
			}
			double d = Math.max(Math.abs((int) (k >> 32) - x), Math.abs((int) k - z));
			if (d < menor) {
				menor = d;
				melhor = k;
			}
		}
		return melhor;
	}

	@Test
	void tudoNaCalcadaNaPistaOuNoAlto() {
		List<Cidade> cidades = new ArrayList<>(vilas());
		cidades.add(0, metropole());
		int nasVilas = 0;
		for (Cidade c : cidades) {
			int conferidos = 0;
			for (Objeto o : c.sinais().objetos()) {
				for (Bloco b : o.blocos()) {
					for (Predio p : c.predios()) {
						assertFalse(p.contem(b.x(), b.z()), "peça dentro de um lote (" + p.tipo() + "): " + o.tipo() + " " + b);
					}
					if (b.y() == Sinalizacao.NO_CHAO) {
						continue;
					}
					if (o.tipo() == Tipo.PREFERENCIA) {
						// a placa de dê a preferência da rotatória (07/10/2026): na calçada de fora ou na ilha divisora dela
						Rotatoria.Zona zona = c.rotatoria().zona(b.x(), b.z());
						assertTrue(zona == Rotatoria.Zona.CALCADA || zona == Rotatoria.Zona.DIVISOR, "a placa da rotatória fora da calçada: " + b + " " + zona);
						conferidos++;
						continue;
					}
					List<Trecho> ruas = new ArrayList<>();
					if (o.estado().contains("fim da rodovia")) {
						ruas.add(RODOVIA_DA_METRO);
					}
					ruas.addAll(c.ruas());
					Leito l = Leito.em(ruas, b.x(), b.z());
					assertNotNull(l, "peça fora das ruas: " + o.tipo() + " " + b);
					assertTrue(l.faixa() != Leito.Faixa.FORA, "peça fora da via: " + o.tipo() + " " + o.estado() + " " + b + " " + l.faixa());
					boolean emPe = b.coisa() == Coisa.POSTE || b.coisa() == Coisa.SAPATA || b.coisa().placa() && b.estado() != Sinalizacao.PLACA_CAIDA
							|| b.coisa() == Coisa.BANCO || b.coisa() == Coisa.VIDRO_SUJO || b.coisa() == Coisa.VIDRO_QUEBRADO;
					if (emPe) {
						assertEquals(Leito.Faixa.CALCADA, l.faixa(), "peça em pé fora da calçada: " + o.tipo() + " " + o.estado() + " " + b);
					}
					conferidos++;
				}
			}
			if (c.centro().tipo() == Povoados.Tipo.METROPOLE) {
				System.out.printf("[medida] metrópole: %d blocos de mobiliário conferidos (calçada, pista ou no alto; nenhum num lote)%n", conferidos);
				assertTrue(conferidos > 1000, "conferidos: " + conferidos);
			} else {
				nasVilas += conferidos;
			}
		}
		System.out.printf("[medida] 13 vilas: %d blocos de mobiliário conferidos%n", nasVilas);
		assertTrue(nasVilas > 100, "conferidos nas vilas: " + nasVilas);
	}

	@Test
	void aAlturaBateComARua() {
		Cidade c = metropole();
		for (Objeto o : c.sinais().objetos()) {
			if (o.blocos().isEmpty()) {
				continue;
			}
			Leito l = Leito.em(c.ruas(), o.x(), o.z());
			assertNotNull(l);
			int asfalto = (int) Math.floor(c.greide().altura(l.rua(), l.estacao()));
			int d = o.y() - asfalto;
			assertTrue(d == 1 || d == 2, o.tipo() + " com o pé a " + d + " do asfalto: " + o);
			// a sapata fica logo debaixo do pé; o braço, no alto do poste
			int topo = Integer.MIN_VALUE;
			for (Bloco b : o.blocos()) {
				if (b.coisa() == Coisa.SAPATA && o.tipo() != Tipo.PONTO_METROPOLE) {
					assertEquals(o.y() - 1, b.y(), "a sapata fora do lugar: " + o);
				}
				if (b.coisa() == Coisa.POSTE && b.x() == o.x() && b.z() == o.z()) {
					topo = Math.max(topo, b.y());
				}
			}
			for (Bloco b : o.blocos()) {
				if (o.tipo() == Tipo.SEMAFORO && b.coisa() == Coisa.BRACO) {
					assertEquals(topo, b.y(), "o braço fora do alto do poste: " + o);
				}
			}
		}
	}

	@Test
	void oQueCaiFicaNaCaixaDoCruzamento() {
		Cidade c = metropole();
		Map<Long, List<Trecho>> inc = incidentes(c.ruas());
		int caidos = 0;
		for (Objeto o : doTipo(c.sinais(), Tipo.SEMAFORO)) {
			long no = noMaisPerto(inc, o.x(), o.z());
			int nx = (int) (no >> 32);
			int nz = (int) no;
			for (Bloco b : o.blocos()) {
				assertTrue(Math.abs(b.x() - nx) <= 8 && Math.abs(b.z() - nz) <= 8, "peça do semáforo longe do cruzamento: " + o.estado() + " " + b);
				caidos += b.coisa() == Coisa.POSTE_CAIDO ? 1 : 0;
			}
		}
		assertTrue(caidos > 0);
	}

	@Test
	void aPareOlhaParaQuemChegaENuncaComSemaforo() {
		for (Cidade c : List.of(metropole(), vila(VILA, List.of(RODOVIA_DA_VILA)))) {
			Map<Long, List<Trecho>> inc = incidentes(c.ruas());
			Map<Long, Boolean> comSemaforo = new HashMap<>();
			for (Objeto o : doTipo(c.sinais(), Tipo.CRUZAMENTO)) {
				comSemaforo.put(((long) o.x() << 32) ^ (o.z() & 0xFFFFFFFFL), true);
			}
			int pares = 0;
			for (Tipo tipo : new Tipo[] {Tipo.PARE, Tipo.PEDESTRE, Tipo.ATENCAO}) {
				for (Objeto o : doTipo(c.sinais(), tipo)) {
					if (o.estado().contains("rodovia")) {
						continue;
					}
					long no = noMaisPerto(inc, o.x(), o.z());
					int dx = o.x() - (int) (no >> 32);
					int dz = o.z() - (int) no;
					int[] frente = Sinalizacao.passo(o.rumo());
					// a frente olha para longe do cruzamento (para quem chega); a placa fica à direita de quem chega
					assertTrue(dx * frente[0] + dz * frente[1] > 0, tipo + " de costas para quem chega: " + o);
					int direitaX = frente[1];
					int direitaZ = -frente[0];
					assertTrue(dx * direitaX + dz * direitaZ > 0, tipo + " do lado esquerdo de quem chega: " + o);
					if (tipo == Tipo.PARE) {
						assertFalse(comSemaforo.containsKey(no), "PARE num cruzamento com semáforo: " + o);
						pares++;
					}
				}
			}
			System.out.printf("[medida] %s: %d placas de PARE nos cruzamentos, %d de pedestres, %d de atenção%n", c.centro().tipo(), pares,
					doTipo(c.sinais(), Tipo.PEDESTRE).size(), doTipo(c.sinais(), Tipo.ATENCAO).size());
			assertTrue(c.centro().tipo() != Povoados.Tipo.METROPOLE || pares >= 25, "PARE na metrópole: " + pares);
		}
	}

	@Test
	void osPontosDeOnibus() {
		Cidade c = metropole();
		List<Objeto> abrigos = doTipo(c.sinais(), Tipo.PONTO_METROPOLE);
		int pontosNaAvenida = 0;
		for (Trecho t : c.ruas()) {
			for (Sinalizacao.Ponto p : c.sinais().pontosDeOnibus(t)) {
				assertTrue(p.abrigo());
				assertTrue(p.estacao() >= 14 && p.estacao() + p.comprimento() <= t.comprimento() - 14, "ponto perto da esquina: " + p);
				pontosNaAvenida += t.via() == Via.AVENIDA ? 1 : 0;
			}
		}
		int naVila = 0;
		int abrigosNaVila = 0;
		int comAmarela = 0;
		for (Cidade v : vilas()) {
			naVila += doTipo(v.sinais(), Tipo.PONTO_VILA).size();
			abrigosNaVila += doTipo(v.sinais(), Tipo.PONTO_METROPOLE).size();
			comAmarela += (int) doTipo(v.sinais(), Tipo.PONTO_VILA).stream().filter(o -> o.estado().contains("amarela")).count();
		}
		System.out.printf("[medida] pontos de ônibus: metrópole %d abrigos (%d nas avenidas); 13 vilas %d placas (%d com a faixa amarela), %d abrigos%n",
				abrigos.size(), pontosNaAvenida, naVila, comAmarela, abrigosNaVila);
		assertTrue(abrigos.size() >= 40 && abrigos.size() <= 160, "abrigos: " + abrigos.size());
		assertTrue(pontosNaAvenida * 2 >= abrigos.size(), "a maior parte dos abrigos nas avenidas");
		assertEquals(0, abrigosNaVila, "abrigo na vila");
		assertTrue(naVila >= 15, "placas de ônibus nas vilas: " + naVila);
	}

	@Test
	void asFaixasFicamNaPistaDaRua() {
		for (Cidade c : List.of(metropole(), vila(VILA, List.of(RODOVIA_DA_VILA)))) {
			for (Pintura p : c.sinais().pinturas()) {
				Leito l = Leito.em(c.ruas(), p.x(), p.z());
				assertNotNull(l);
				assertEquals(Leito.Faixa.PISTA, l.faixa(), "tinta fora da pista: " + p);
				assertEquals((int) Math.floor(c.greide().altura(l.rua(), l.estacao())), p.y(), "tinta fora do asfalto: " + p);
				// a listra corre ao longo da rua
				assertEquals(l.rua().a().z() == l.rua().b().z(), p.emX(), "listra atravessada: " + p);
			}
		}
	}

	@Test
	void osBaldesDosChunks() {
		Sinalizacao s = metropole().sinais();
		for (Objeto o : s.objetos()) {
			for (Bloco b : o.blocos()) {
				assertTrue(s.noChunk(b.x() >> 4, b.z() >> 4).contains(o), "bloco fora do balde do chunk: " + b);
			}
		}
		for (Pintura p : s.pinturas()) {
			assertTrue(s.pinturasNoChunk(p.x() >> 4, p.z() >> 4).contains(p));
		}
	}

	@Test
	void asReservasDosCarros() {
		Cidade c = metropole();
		int reservas = 0;
		for (Trecho t : c.ruas()) {
			for (double[] r : c.sinais().reservas(t)) {
				assertTrue(r[0] <= r[1] && r[2] <= r[3]);
				assertTrue(Math.abs(r[2]) <= t.via().borda + 1 && Math.abs(r[3]) <= t.via().borda + 1, "reserva fora da rua: " + java.util.Arrays.toString(r));
				reservas++;
			}
		}
		System.out.printf("[medida] metrópole: %d reservas para os carros%n", reservas);
		assertTrue(reservas > 100);
	}

	@Test
	void aPareDoFimDaRodoviaNaMetropole() {
		Cidade c = metropole();
		List<Objeto> fim = c.sinais().objetos().stream().filter(o -> o.tipo() == Tipo.PARE && o.estado().contains("fim da rodovia")).toList();
		PlantaDaMetropole p = PlantaDaMetropole.de(METRO, METRO_SAL, terrenoDaMetropole(), List.of(RODOVIA_DA_METRO), PESOS);
		double[] pe = p.rodoviaConstruida(RODOVIA_DA_METRO);
		for (Objeto o : fim) {
			Povoados.Posicao pos = Povoados.posicao(RODOVIA_DA_METRO, o.x() + 0.5, o.z() + 0.5);
			assertTrue(pos.lado() >= 3.5 && pos.lado() < 4.5, "a PARE fora do acostamento, à direita de quem chega: " + o);
			assertTrue(pe[1] - pos.estacao() >= 7 && pe[1] - pos.estacao() <= 21, "a PARE longe do fim da rodovia: " + o);
		}
		System.out.printf("[medida] metrópole: %d PARE no fim da rodovia que chega (o fim em %.0f)%n", fim.size(), pe[1]);
	}

	@Test
	void asPlacasDaRodovia() {
		Povoados povoados = new Povoados(123, (x, z) -> false);
		Greide plano = new Greide((x, z) -> 70);
		Desgaste desgaste = new Desgaste(povoados);
		int placas = 0;
		Map<String, Integer> porMotivo = new TreeMap<>();
		double km = 0;
		for (int i = 0; i < 40; i++) {
			double angulo = i * 0.61;
			Povoado a = new Povoado(Povoados.Tipo.VILA, i * 20000, 50000, 110, 1000 + i);
			Povoado b = new Povoado(Povoados.Tipo.VILA, a.x() + (int) (Math.cos(angulo) * 3200), a.z() + (int) (Math.sin(angulo) * 3200), 120, 2000 + i);
			Trecho t = povoados.trecho(a, b);
			km += t.comprimento() / 1000;
			List<Predio> postos = PlantaDaRodovia.de(t, povoados, plano, desgaste).predios();
			Sinalizacao s = Sinalizacao.daRodovia(t, povoados, plano, desgaste, postos);
			Map<Integer, List<Double>> porLado = new HashMap<>();
			for (Objeto o : s.objetos()) {
				placas++;
				porMotivo.merge(o.tipo() + o.estado().substring(o.estado().indexOf(',')), 1, Integer::sum);
				Povoados.Posicao p = Povoados.posicao(t, o.x() + 0.5, o.z() + 0.5);
				assertTrue(Math.abs(p.lado()) >= 3.5 && Math.abs(p.lado()) < 4.5, "placa fora do acostamento: " + o);
				assertEquals(71, o.y(), "placa fora da altura do acostamento: " + o);
				assertFalse(desgaste.destruido(t, p.estacao()), "placa no trecho destruído: " + o);
				for (Predio posto : postos) {
					double sp = Povoados.posicao(t, (posto.x0() + posto.x1() + 1) / 2.0, (posto.z0() + posto.z1() + 1) / 2.0).estacao();
					assertTrue(Math.abs(sp - p.estacao()) >= 39, "placa no posto: " + o);
				}
				List<Double> doLado = porLado.computeIfAbsent((int) Math.signum(p.lado()), k -> new ArrayList<>());
				for (double outra : doLado) {
					assertTrue(Math.abs(outra - p.estacao()) >= 145, "duas placas de atenção perto: " + o);
				}
				doLado.add(p.estacao());
			}
		}
		System.out.printf("[medida] %.0f km de rodovia no plano: %d placas de atenção (1 a cada %.1f km) %s%n", km, placas, km / Math.max(1, placas), porMotivo);
		assertTrue(placas >= 20 && placas <= 90, "placas na rodovia: " + placas);
	}
}
