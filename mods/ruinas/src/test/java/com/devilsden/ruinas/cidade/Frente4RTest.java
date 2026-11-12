package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A FRENTE 4R nos PRÉDIOS (a decoração parte 3, a onda 4, 06/11/2026): a garagem da casa, o posto de saúde, a porta giratória, a gaiola de
 * botijões, a teresa, a torre de treino, o heliponto, a tabela de basquete, a cabine da polícia e a pista de skate, cada um no lugar dele, com a
 * raridade medida e o mínimo do que define cada variante (um zero é defeito); e a prova do limite: na regra de antes (RegraDa4R), nada da 4R;
 * com ela, nos desenhos só mudam os prédios das linhas dela. O mundo 11 no chão de relevo (o HashDeAntes.comTudo), as 5 cidades do hash e mais
 * vilas e metrópoles, e os presídios delas. Nenhuma checagem é de tempo.
 */
class Frente4RTest {
	private static Rodovias mundo;
	private static List<Povoado> cidades;

	/** Solta o mundo no fim da classe (a lição do executor das Ruínas: o mundo guardado num campo estático vive até o fim da suíte). */
	@AfterAll
	static synchronized void soltar() {
		mundo = null;
		cidades = null;
	}

	static synchronized Rodovias mundo() {
		if (mundo == null) {
			mundo = HashDeAntes.comTudo();
			cidades = new ArrayList<>(HashDeAntes.cidades(mundo));
			Povoados p = mundo.povoados();
			for (int cx = 0; cx < 48 && cidades.size() < 125; cx++) {
				for (int cz = 0; cz < 48 && cidades.size() < 125; cz++) {
					Povoado v = p.noDaCelula(cx, cz);
					if (v != null && v.tipo() == Povoados.Tipo.VILA && !cidades.contains(v)) {
						cidades.add(v);
					}
				}
			}
			for (int cx = 0; cx < 16 && cidades.size() < 145; cx++) {
				for (int cz = 0; cz < 16 && cidades.size() < 145; cz++) {
					Povoado m = p.metropoleDaCelula(cx, cz);
					if (m != null && !cidades.contains(m)) {
						cidades.add(m);
					}
				}
			}
		}
		return mundo;
	}

	static Planta planta(Rodovias r, Povoado c) {
		return c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
	}

	/** Os prédios do mundo de amostra com a planta deles (as cidades e os presídios das metrópoles). */
	static List<Object[]> predios(Rodovias r) {
		List<Object[]> l = new ArrayList<>();
		Set<Long> trechos = new HashSet<>();
		for (Povoado c : cidades) {
			// os postos de gasolina e as borracharias ficam na planta da rodovia
			for (Povoados.Trecho t : r.rodoviasDaCidade(c)) {
				if (!t.rua() && !t.ferrovia() && trechos.add(t.semente())) {
					PlantaDaRodovia pr = r.plantaDaRodovia(t);
					for (Predio p : pr.predios()) {
						l.add(new Object[] {p, pr, c});
					}
				}
			}
			Planta pl = planta(r, c);
			for (Predio p : pl.predios()) {
				l.add(new Object[] {p, pl, c});
			}
			if (c.tipo() == Povoados.Tipo.METROPOLE) {
				com.devilsden.ruinas.presidio.PlantaDoPresidio pp = r.presidios().planta(c);
				if (pp != null) {
					for (Predio p : pp.predios()) {
						l.add(new Object[] {p, pp, c});
					}
				}
			}
		}
		return l;
	}

	private static int contar(Volume v, Peca peca, int forma) {
		int n = 0;
		for (int[] c : Obras4R.celulas(v, peca)) {
			Volume.Marca m = v.marcaEm(c[0], c[1], c[2], Volume.MARCA_4R);
			if (forma < 0 || m != null && (m.valor() & 0xFF) == forma) {
				n++;
			}
		}
		return n;
	}

	private static int estado(Volume v, Peca peca) {
		for (int[] c : Obras4R.celulas(v, peca)) {
			Volume.Marca m = v.marcaEm(c[0], c[1], c[2], Volume.MARCA_4R);
			if (m != null) {
				return m.valor() >>> 8 & 0xFF;
			}
		}
		return -1;
	}

	// ============================================================================================ a regra de antes
	@Test
	void naRegraDeAntesNadaDa4RNasce() {
		Rodovias r = HashDeAntes.comTudo();
		List<Povoado> cs = HashDeAntes.cidades(r);
		RegraDa4R.naRegraDeAntes(() -> {
			for (Povoado c : cs) {
				for (Predio p : planta(r, c).predios()) {
					assertTrue(p.tipo() != Predio.Tipo.POSTO_DE_SAUDE, "o posto de saúde na regra de antes");
					Volume v = Arquiteto.projetar(p, List.of());
					assertEquals(0, Obras4R.pecas(v), "uma peça da 4R no desenho de " + p.tipo() + " na regra de antes");
					assertNull(Obras4R.garagem(p, v), "a garagem na regra de antes");
					assertNull(Obras4R.heliponto(p, v), "o heliponto na regra de antes");
				}
			}
			return null;
		});
	}

	// ============================================================================================ a garagem da casa
	@Test
	void aGaragemDaCasa() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		int casas = 0;
		int largas = 0;
		int comGaragem = 0;
		for (Object[] o : predios(r)) {
			Predio p = (Predio) o[0];
			if (p.tipo() != Predio.Tipo.CASA) {
				continue;
			}
			casas++;
			Volume v = r.volume(p, ((Planta) o[1]).explosoes());
			int[] corpo = Obras4R.corpoDaCasa(Obras4R.Quadro.de(v, p));
			if (corpo != null && corpo[2] - corpo[0] + 1 >= 10 && corpo[3] - corpo[1] >= 6) {
				largas++;
			}
			Obras4R.Garagem g = Obras4R.garagem(p, v);
			if (g == null) {
				continue;
			}
			comGaragem++;
			conta.merge(g.estado().name(), 1, Integer::sum);
			assertTrue(p.contem(g.x0(), g.z0()) && p.contem(g.x1(), g.z1()), "a garagem fora do lote");
			int largura = Math.min(g.x1() - g.x0(), g.z1() - g.z0()) + 1;
			int fundo = Math.max(g.x1() - g.x0(), g.z1() - g.z0()) + 1;
			assertEquals(3, largura, "a garagem de 3 de largo");
			assertTrue(fundo >= 4 && fundo <= 5, "a garagem de 4 ou 5 de fundo: " + fundo);
			assertEquals(p.frente().ordinal(), new int[] {0, 2, 1, 3}[g.rumoDaPorta()], "a porta da garagem para a frente da casa");
			// o que define cada estado: a porta de aço na fachada (fechada: as duas; meio aberta: só a de cima; sem: nenhuma); a desabada sem teto
			int portoes = 0;
			for (int z = g.z0() - p.z0() - 1; z <= g.z1() - p.z0() + 1; z++) {
				for (int x = g.x0() - p.x0() - 1; x <= g.x1() - p.x0() + 1; x++) {
					for (int y = 1; y <= 2; y++) {
						portoes += v.em(x, y, z) == Peca.PORTAO ? 1 : 0;
					}
				}
			}
			switch (g.estado()) {
				case FECHADA, DEPOSITO -> assertTrue(portoes >= 6, "a porta fechada sem as duas fileiras: " + portoes);
				case MEIO_ABERTA -> assertTrue(portoes >= 3 && portoes < 6 + 6, "a meio aberta: " + portoes);
				default -> {
				}
			}
			if (g.estado() == Obras4R.EstadoDaGaragem.DESABADA) {
				int x = (g.x0() + g.x1()) / 2 - p.x0();
				int z = (g.z0() + g.z1()) / 2 - p.z0();
				boolean teto = false;
				for (int y = 4; y < Math.min(v.altura, 10); y++) {
					teto |= v.em(x, y, z) == Peca.LAJE || v.em(x, y, z) == Peca.TELHADO;
				}
				conta.merge("desabada sem o teto no meio", teto ? 0 : 1, Integer::sum);
			}
		}
		System.out.printf("[4R] a garagem: %d casas, %d de corpo largo, %d com garagem (%.1f%% das casas, %.1f%% das largas): %s%n", casas, largas,
				comGaragem, 100.0 * comGaragem / Math.max(1, casas), 100.0 * comGaragem / Math.max(1, largas), conta);
		assertTrue(comGaragem > 0, "nenhuma garagem");
		for (Obras4R.EstadoDaGaragem e : Obras4R.EstadoDaGaragem.values()) {
			assertTrue(conta.getOrDefault(e.name(), 0) > 0, "nenhuma garagem " + e);
		}
		assertTrue(conta.getOrDefault("desabada sem o teto no meio", 0) > 0, "nenhuma desabada sem o teto");
		double fracao = (double) comGaragem / largas;
		assertTrue(fracao >= 0.10 && fracao <= 0.40, "a garagem em " + fracao + " das casas largas (a ficha: ~20%)");
	}

	// ============================================================================================ o posto de saúde
	@Test
	void oPostoDeSaude() {
		Rodovias r = mundo();
		int vilasSemHospital = 0;
		int vilasComPosto = 0;
		int metropoles = 0;
		Map<Integer, Integer> porMetropole = new TreeMap<>();
		Map<String, Integer> salas = new TreeMap<>();
		int postos = 0;
		int letreiros = 0;
		for (Povoado c : cidades) {
			Planta pl = planta(r, c);
			int n = 0;
			boolean hospital = false;
			for (Predio p : pl.predios()) {
				hospital |= p.tipo() == Predio.Tipo.HOSPITAL;
				if (p.tipo() != Predio.Tipo.POSTO_DE_SAUDE) {
					continue;
				}
				n++;
				postos++;
				Volume v = r.volume(p, pl.explosoes());
				letreiros += Obras4R.celulas(v, Peca.LETREIRO_DO_POSTO).size() == 2 ? 1 : 0;
				List<PostosDeSaude.Sala> ss = PostosDeSaude.salas(p);
				assertTrue(ss.size() >= 3, "o posto com menos de 3 salas");
				assertEquals(PostosDeSaude.Cara.ESPERA_DO_POSTO, ss.get(0).cara(), "a espera é a primeira");
				for (PostosDeSaude.Sala s : ss) {
					salas.merge(s.cara().name(), 1, Integer::sum);
					assertTrue(s.x0() >= 0 && s.z0() >= 0 && s.x1() < v.largura && s.z1() < v.profundidade, "a sala fora do lote");
				}
				// nenhum posto em cima de outro prédio
				for (Predio q : pl.predios()) {
					assertTrue(q == p || !q.encosta(p.x0(), p.z0(), p.x1(), p.z1(), 0), "o posto em cima de " + q.tipo());
				}
			}
			if (c.tipo() == Povoados.Tipo.VILA && !hospital) {
				vilasSemHospital++;
				vilasComPosto += n > 0 ? 1 : 0;
			}
			if (c.tipo() == Povoados.Tipo.VILA && hospital) {
				assertEquals(0, n, "o posto na vila com hospital");
			}
			if (c.tipo() == Povoados.Tipo.METROPOLE) {
				metropoles++;
				porMetropole.merge(n, 1, Integer::sum);
				assertTrue(n <= 4, "mais de 4 postos na metrópole");
			}
		}
		System.out.printf("[4R] o posto de saúde: %d postos; %d de %d vilas sem hospital (%.0f%%); por metrópole %s (%d); as salas %s; %d com o letreiro%n",
				postos, vilasComPosto, vilasSemHospital, 100.0 * vilasComPosto / Math.max(1, vilasSemHospital), porMetropole, metropoles, salas, letreiros);
		assertTrue(vilasComPosto > 0 && postos > 0, "nenhum posto");
		assertTrue(letreiros > 0, "nenhum letreiro do posto");
		for (String cara : new String[] {"CONSULTORIO", "SALA_DE_VACINA", "SALA_DE_CURATIVO", "ODONTOLOGIA", "FARMACIA_BASICA"}) {
			assertTrue(salas.getOrDefault(cara, 0) > 0, "nenhuma sala " + cara);
		}
	}

	// ============================================================================================ os prédios da cidade
	@Test
	void asObrasDosPredios() {
		Rodovias r = mundo();
		Map<String, int[]> por = new TreeMap<>();
		Map<String, Integer> conta = new TreeMap<>();
		for (Object[] o : predios(r)) {
			Predio p = (Predio) o[0];
			Predio.Tipo t = p.tipo();
			if (t != Predio.Tipo.BANCO && t != Predio.Tipo.POSTO && t != Predio.Tipo.MERCADO && t != Predio.Tipo.DELEGACIA && t != Predio.Tipo.PRESIDIO
					&& t != Predio.Tipo.BOMBEIROS && t != Predio.Tipo.HOSPITAL && t != Predio.Tipo.ESCOLA && t != Predio.Tipo.PRACA
					&& t != Predio.Tipo.PARQUE) {
				continue;
			}
			Volume v = r.volume(p, ((Planta) o[1]).explosoes());
			int[] n = por.computeIfAbsent(t.name(), k -> new int[2]);
			n[0]++;
			boolean tem = Obras4R.pecas(v) > 0;
			n[1] += tem ? 1 : 0;
			switch (t) {
				case BANCO -> {
					if (contar(v, Peca.PORTA_GIRATORIA, -1) > 0) {
						assertEquals(12, contar(v, Peca.PORTA_GIRATORIA, -1), "a porta giratória sem as 12 partes");
						conta.merge("giratória estado " + estado(v, Peca.PORTA_GIRATORIA), 1, Integer::sum);
						conta.merge("porta-objetos", contar(v, Peca.PORTA_OBJETOS, -1), Integer::sum);
					}
				}
				case POSTO, MERCADO -> {
					int g = contar(v, Peca.GAIOLA_DE_BOTIJOES, -1);
					assertTrue(g == 0 || g == 2, "a gaiola sem as duas partes");
					if (g > 0) {
						conta.merge("gaiola " + t + " estado " + estado(v, Peca.GAIOLA_DE_BOTIJOES), 1, Integer::sum);
						conta.merge("gaiola " + t, 1, Integer::sum);
					}
				}
				case DELEGACIA, PRESIDIO -> {
					if (contar(v, Peca.TERESA, BlocosDa4R.TERESA_ALTO) > 0) {
						conta.merge("teresa " + t, 1, Integer::sum);
						conta.merge("teresa colchão", contar(v, Peca.TERESA, BlocosDa4R.TERESA_COLCHAO), Integer::sum);
						conta.merge("teresa partida", contar(v, Peca.TERESA, BlocosDa4R.TERESA_PARTIDA), Integer::sum);
						conta.merge("teresa curta", contar(v, Peca.TERESA, BlocosDa4R.TERESA_PONTA), Integer::sum);
					}
					if (t == Predio.Tipo.PRESIDIO && contar(v, Peca.TABELA_DE_BASQUETE, BlocosDa4R.TABELA_TABELA) > 0) {
						conta.merge("tabela no presídio", 1, Integer::sum);
					}
					if (t == Predio.Tipo.PRESIDIO) {
						// a conta da muralha (o lugar da teresa) acha a coluna de fora em todo presídio murado
						conta.merge("presídio com lugar da teresa", Obras4R.lugaresDaTeresaNoPresidio(v).isEmpty() ? 0 : 1, Integer::sum);
					}
				}
				case BOMBEIROS -> {
					conta.merge("torre com mangueira", contar(v, Peca.MANGUEIRA_DA_TORRE, -1) > 0 ? 1 : 0, Integer::sum);
					conta.merge("torre com corda", contar(v, Peca.CORDA_DE_RAPEL, -1) > 0 ? 1 : 0, Integer::sum);
					conta.merge("torre com escada", contar(v, Peca.ESCADA_PROLONGAVEL, -1) > 0 ? 1 : 0, Integer::sum);
					conta.merge("torre com uma das duas", contar(v, Peca.MANGUEIRA_DA_TORRE, -1) + contar(v, Peca.CORDA_DE_RAPEL, -1) > 0 ? 1 : 0, Integer::sum);
				}
				case HOSPITAL -> {
					Obras4R.Heliponto h = Obras4R.heliponto(p, v);
					if (h != null) {
						conta.merge("heliponto", 1, Integer::sum);
						conta.merge("heliponto com biruta", contar(v, Peca.BIRUTA_DO_HELIPONTO, -1) > 0 ? 1 : 0, Integer::sum);
						conta.merge("heliponto com luzes", contar(v, Peca.LUZ_DO_HELIPONTO, -1) > 0 ? 1 : 0, Integer::sum);
						conta.merge("heliponto com tela", v.contar(Peca.ALAMBRADO) > 0 ? 1 : 0, Integer::sum);
					}
				}
				case ESCOLA -> {
					conta.merge("tabela na escola", contar(v, Peca.TABELA_DE_BASQUETE, BlocosDa4R.TABELA_TABELA) > 0 ? 1 : 0, Integer::sum);
					for (int[] cel : Obras4R.celulas(v, Peca.TABELA_DE_BASQUETE)) {
						Volume.Marca m = v.marcaEm(cel[0], cel[1], cel[2], Volume.MARCA_4R);
						if (m != null && (m.valor() & 0xFF) == BlocosDa4R.TABELA_TABELA) {
							conta.merge("tabela estado " + (m.valor() >>> 8 & 0xFF), 1, Integer::sum);
						}
					}
				}
				case PRACA, PARQUE -> {
					Obras4R.Retangulo4R cab = Obras4R.cabine(p, v);
					if (cab != null) {
						conta.merge("cabine " + t, 1, Integer::sum);
						assertTrue(!v.em(cab.x0() - p.x0(), 1, cab.z0() - p.z0()).solida(), "a cabine sem o cômodo de dentro");
					}
					if (Obras4R.pistaDeSkate(p, v) != null) {
						conta.merge("pista de skate", 1, Integer::sum);
						conta.merge("quarter", contar(v, Peca.RAMPA_DE_SKATE, BlocosDa4R.QUARTER_BAIXO) > 0 ? 1 : 0, Integer::sum);
					}
				}
				default -> {
				}
			}
		}
		System.out.println("[4R] os prédios (o total, os com a 4R): " + por.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()[0] + "/"
				+ e.getValue()[1]).toList());
		System.out.println("[4R] as obras: " + conta);
		for (String k : new String[] {"porta-objetos", "torre com mangueira", "torre com corda", "torre com escada", "heliponto com biruta",
				"heliponto com luzes", "heliponto com tela", "tabela na escola", "cabine PRACA", "cabine PARQUE", "pista de skate",
				"gaiola POSTO", "gaiola MERCADO", "presídio com lugar da teresa", "tabela estado 1", "tabela estado 2", "tabela estado 3", "tabela estado 4",
				"teresa DELEGACIA"}) {
			assertTrue(conta.getOrDefault(k, 0) > 0, "nenhum: " + k);
		}
	}

	/**
	 * O que DEFINE cada jeito da teresa (a cena raríssima: no mundo de amostra, 2 delegacias): numa coluna de 8 colada na parede, a de até o chão
	 * desce até o y 1 (o pano encosta no chão), a curta acaba no y 3 com a ponta (2 de ar embaixo), a partida acaba com a ponta rasgada e o
	 * resto amontoado no pé; o alto amarrado sempre em cima, o rumo para longe da parede.
	 */
	@Test
	void aTeresaEmCadaJeito() {
		Predio p = new Predio(Predio.Tipo.DELEGACIA, 0, 0, 2, 2, 1, 0, Predio.Estilo.REBOCO, Predio.Frente.NORTE, 0.5, 4242L);
		for (int jeito = 0; jeito < 3; jeito++) {
			Volume v = new Volume(3, 10, 3);
			for (int x = 0; x < 3; x++) {
				for (int z = 0; z < 3; z++) {
					v.por(x, 0, z, Peca.BASE);
				}
			}
			for (int y = 1; y <= 8; y++) {
				v.por(1, y, 2, Peca.PAREDE);
			}
			Obras4R.teresaNaColuna(v, p, 1, 1, 8, 2, jeito, 0);
			int[] forma = new int[10];
			for (int y = 1; y <= 8; y++) {
				Volume.Marca m = v.marcaEm(1, y, 1, Volume.MARCA_4R);
				forma[y] = v.em(1, y, 1) == Peca.TERESA && m != null ? m.valor() & 0xFF : -1;
				if (v.em(1, y, 1) == Peca.TERESA) {
					assertEquals(0, v.rumo(1, y, 1), "a teresa virada para longe da parede (o norte)");
				}
			}
			assertEquals(BlocosDa4R.TERESA_ALTO, forma[8], "o alto amarrado em cima");
			switch (jeito) {
				case 0 -> assertEquals(BlocosDa4R.TERESA_MEIO, forma[1], "até o chão: o pano no y 1");
				case 1 -> {
					assertEquals(BlocosDa4R.TERESA_PONTA, forma[3], "a curta: a ponta no y 3");
					assertEquals(-1, forma[1], "a curta: o ar no pé");
				}
				default -> {
					assertEquals(BlocosDa4R.TERESA_PARTIDA, forma[6], "a partida: a ponta rasgada");
					assertEquals(BlocosDa4R.TERESA_MONTE, forma[1], "a partida: o resto amontoado no pé");
				}
			}
		}
	}

	// ============================================================================================ o limite nos desenhos
	/**
	 * O LIMITE nos desenhos das 5 cidades do hash: os mesmos prédios com e sem a 4R (cada regra no seu Rodovias), célula a célula: só os tipos das
	 * linhas da 4R mudam (a casa, o banco, o posto, o mercado, a delegacia, os bombeiros, o hospital, a escola, a praça, o parque); o resto,
	 * igual. As listas dos prédios: as de antes e, no fim, os postos de saúde.
	 */
	@Test
	void soOsLugaresDa4RMudamNosDesenhos() {
		Rodovias com = HashDeAntes.comTudo();
		Rodovias sem = RegraDa4R.naRegraDeAntes(HashDeAntes::comTudo);
		List<Povoado> cs = HashDeAntes.cidades(com);
		Set<Predio.Tipo> meus = Set.of(Predio.Tipo.CASA, Predio.Tipo.BANCO, Predio.Tipo.POSTO, Predio.Tipo.MERCADO, Predio.Tipo.DELEGACIA,
				Predio.Tipo.BOMBEIROS, Predio.Tipo.HOSPITAL, Predio.Tipo.ESCOLA, Predio.Tipo.PRACA, Predio.Tipo.PARQUE, Predio.Tipo.PRESIDIO);
		Map<String, Integer> mudaram = new TreeMap<>();
		int iguais = 0;
		for (Povoado c : cs) {
			List<Predio> ps = planta(com, c).predios();
			List<Predio> psAntes = RegraDa4R.naRegraDeAntes(() -> planta(sem, c).predios());
			assertTrue(ps.size() >= psAntes.size(), "a lista dos prédios encolheu");
			for (int i = 0; i < psAntes.size(); i++) {
				Predio p = ps.get(i);
				Predio q = psAntes.get(i);
				if (p.tipo() == Predio.Tipo.POSTO_DE_SAUDE) {
					// o muro ou a casa térrea que virou o posto (o mesmo lote)
					assertTrue((q.tipo() == Predio.Tipo.MURO || q.tipo() == Predio.Tipo.CASA) && q.x0() == p.x0() && q.z1() == p.z1(), "o posto no lugar de " + q);
					mudaram.merge("POSTO_DE_SAUDE (no lugar de " + q.tipo() + ")", 1, Integer::sum);
					continue;
				}
				assertEquals(q, p, "um prédio de antes mudou na lista");
				Volume vc = Arquiteto.projetar(p, planta(com, c).explosoes());
				Volume vs = RegraDa4R.naRegraDeAntes(() -> Arquiteto.projetar(q, planta(sem, c).explosoes()));
				int dif = 0;
				for (int y = 0; y < Math.max(vc.altura, vs.altura); y++) {
					for (int z = 0; z < vc.profundidade; z++) {
						for (int x = 0; x < vc.largura; x++) {
							if (vc.em(x, y, z) != vs.em(x, y, z) || vc.rumo(x, y, z) != vs.rumo(x, y, z) && vc.em(x, y, z).solida()) {
								dif++;
							}
						}
					}
				}
				if (dif > 0) {
					assertTrue(meus.contains(p.tipo()), "mudou fora das linhas da 4R: " + p.tipo());
					mudaram.merge(p.tipo().name(), 1, Integer::sum);
				} else {
					iguais++;
				}
			}
			for (int i = psAntes.size(); i < ps.size(); i++) {
				assertEquals(Predio.Tipo.POSTO_DE_SAUDE, ps.get(i).tipo(), "o prédio novo no fim da lista não é o posto");
				mudaram.merge("POSTO_DE_SAUDE (novo)", 1, Integer::sum);
			}
		}
		System.out.println("[4R] o limite: mudaram " + mudaram + ", iguais " + iguais);
		assertTrue(iguais > 0 && !mudaram.isEmpty());
	}

	// ============================================================================================ a decoração não muda nada aqui
	@Test
	void osContratosSaoContaPura() {
		Rodovias a = HashDeAntes.comTudo();
		Rodovias b = HashDeAntes.comTudo();
		List<Povoado> cs = HashDeAntes.cidades(a);
		Set<String> vistos = new HashSet<>();
		for (Povoado c : cs) {
			for (Predio p : planta(a, c).predios()) {
				Volume va = a.volume(p, planta(a, c).explosoes());
				Volume vb = b.volume(p, planta(b, c).explosoes());
				assertEquals(String.valueOf(Obras4R.garagem(p, va)), String.valueOf(Obras4R.garagem(p, vb)));
				assertEquals(String.valueOf(Obras4R.heliponto(p, va)), String.valueOf(Obras4R.heliponto(p, vb)));
				Obras4R.Garagem g = Obras4R.garagem(p, va);
				if (g != null) {
					vistos.add("garagem");
					assertNotNull(Obras4R.garagemNoVolume(p, va));
				}
			}
		}
		System.out.println("[4R] os contratos iguais em dois mundos: " + vistos);
	}

	// ============================================================================================ a rua (a Rua4R), a praça e o fio
	@Test
	void aRuaDa4R() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		Map<Integer, Integer> formasDaFita = new TreeMap<>();
		Map<String, Integer> obras = new TreeMap<>();
		double metrosDeRua = 0;
		int valas = 0;
		for (Povoado c : cidades) {
			com.devilsden.ruinas.estrada.Rua4R.Cidade rc = com.devilsden.ruinas.estrada.Rua4R.daCidade(r, c);
			rc.conta.forEach((k, v) -> conta.merge(k, v, Integer::sum));
			for (com.devilsden.ruinas.estrada.Rua4R.FitaDePregos f : rc.fitas()) {
				assertTrue(f.celulas().size() >= 2, "a fita de pregos de uma célula só");
				for (int[] x : f.celulas()) {
					formasDaFita.merge(x[2], 1, Integer::sum);
				}
			}
			for (com.devilsden.ruinas.estrada.Rua4R.ObraParada o : rc.obras()) {
				obras.merge(o.tipo().name(), 1, Integer::sum);
				if (o.t() != null) {
					valas++;
					// a vala feita cabe numa das reservas (a conta barata das 8 tentativas, 12/11/2026): o carro e a moto nunca caem nela
					boolean coberta = false;
					for (double[] q : com.devilsden.ruinas.estrada.Rua4R.reservas(r, o.t())) {
						coberta |= q[0] <= o.estacao0() - 2 + 1e-9 && q[1] >= o.estacao1() + 2 - 1e-9;
					}
					assertTrue(coberta, "a vala sem a reserva para o Carros: " + o.estacao0() + " a " + o.estacao1());
				}
				if (!o.livres().isEmpty()) {
					obras.merge(o.tipo().name() + " com lugar para os miúdos", 1, Integer::sum);
				}
			}
			for (Povoados.Trecho t : c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas()) {
				metrosDeRua += t.comprimento();
			}
		}
		System.out.println("[4R rua] " + conta);
		System.out.println("[4R rua] as formas da fita " + formasDaFita + ", as obras " + obras + ", " + valas + " valas em " + Math.round(metrosDeRua)
				+ " blocos de rua (" + String.format(java.util.Locale.ROOT, "%.2f", valas / metrosDeRua * 10000) + " por 10 km)");
		for (String onde : List.of("fita de pregos, esticada", "fita de pregos, meio recolhida", "fita de pregos, arrastada torta", "fita de pregos, partida",
				"fita de pregos desbotada", "bloqueio pela metade", "pilha de 2", "pilha de 3", "pilha de 4", "pilha tombada", "pilha com um caído",
				"cavalete com o pisca", "cavalete com o pisca quebrado", "cavalete partido", "cone esmagado", "pilarete listrado", "pilarete cinza",
				"pilarete torto", "pilarete arrancado", "pilarete caído", "pilarete frade de cone", "pilarete frade de bola", "pilarete frade de cilindro",
				"pilarete frade rachado", "pilarete frade rolado",
				"pilaretes na esquina", "frades na esquina", "vala na pista", "vala na calçada", "vala de fundo 1", "vala de fundo 2", "tapume no lote vazio",
				"tapume com portão", "preso no poste, a pipa", "preso no poste, a armação", "preso no poste, o tênis", "preso no poste, a sacola")) {
			assertTrue(conta.getOrDefault(onde, 0) >= 1, "nenhum: " + onde);
		}
		boolean frente = false;
		for (String k : conta.keySet()) {
			frente |= k.startsWith("pilaretes na frente");
		}
		assertTrue(frente, "nenhuma fila de pilaretes na frente de um prédio grande");
		// a raridade: a fita em ~35% dos bloqueios, o pela metade em ~20%; a vala rara (λ ≤ 0,4 por caminhada de 10 km de rua)
		int vistos = conta.getOrDefault("bloqueio visto", 0);
		int comFita = 0;
		for (Map.Entry<String, Integer> e : conta.entrySet()) {
			if (e.getKey().startsWith("fita de pregos, ")) {
				comFita += e.getValue();
			}
		}
		assertTrue(vistos > 20, "poucos bloqueios na amostra: " + vistos);
		double fracaoDaFita = comFita / (double) vistos;
		assertTrue(fracaoDaFita > 0.2 && fracaoDaFita < 0.45, "a fita em " + fracaoDaFita + " dos bloqueios");
		double porDez = valas / metrosDeRua * 10000;
		assertTrue(porDez >= 1.2 && porDez <= 3.4, "a vala fora da ficha (1 a cada 3 a 6 km de rua): " + porDez + " por 10 km");
		// a praça da vila: os frades e a pipa na árvore
		Map<String, Integer> praca = new TreeMap<>();
		for (Object[] o : predios(r)) {
			Predio p = (Predio) o[0];
			if (p.tipo() != Predio.Tipo.PRACA) {
				continue;
			}
			praca.merge("praça", 1, Integer::sum);
			Volume v = Arquiteto.projetar(p, List.of());
			if (!Obras4R.celulas(v, Peca.FRADE).isEmpty()) {
				praca.merge("com frades", 1, Integer::sum);
			}
			if (contar(v, Peca.FRADE, BlocosDa4R.FRADE_ROLADO) > 0) {
				praca.merge("frade rolado", 1, Integer::sum);
			}
			if (!Obras4R.celulas(v, Peca.PIPA_NA_ARVORE).isEmpty()) {
				praca.merge("pipa na árvore", 1, Integer::sum);
				praca.merge(contar(v, Peca.PIPA_NA_ARVORE, BlocosDa4R.PIPA_ARMACAO) > 0 ? "a armação na árvore" : "a pipa inteira na árvore", 1, Integer::sum);
			}
		}
		System.out.println("[4R praça] " + praca);
		for (String onde : List.of("com frades", "pipa na árvore", "a armação na árvore", "a pipa inteira na árvore")) {
			assertTrue(praca.getOrDefault(onde, 0) >= 1, "nenhuma praça: " + onde);
		}
	}

	@Test
	void osTransportes() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		Set<Long> aeroportos = new HashSet<>();
		Set<Long> chunks = new HashSet<>();
		// as estações das vilas (todas as do mundo de amostra): os sinais de mastro
		Set<Long> vilas = new HashSet<>();
		for (com.devilsden.ruinas.povoado.Estacoes.Estacao e : r.ferrovias().estacoes().candidatasPerto(-40000, -40000, 40000, 40000, 0)) {
			if (!vilas.add(e.vila().semente())) {
				continue;
			}
			for (com.devilsden.ruinas.estrada.Rua4R.Sinal s : com.devilsden.ruinas.estrada.Rua4R.sinaisDaEstacao(r, e.vila())) {
				conta.merge("sinal de mastro", 1, Integer::sum);
				conta.merge(s.caido() ? "sinal caído" : s.torto() ? "sinal torto" : "sinal de pé, jeito " + s.jeito(), 1, Integer::sum);
				if (s.quebrada()) {
					conta.merge("sinal de lente quebrada", 1, Integer::sum);
				}
			}
		}
		conta.put("estações vistas", vilas.size());
		// os aeroportos das metrópoles do mundo (as células de 0 a 23): os miúdos do pátio, num mundo do método (os aeroportos guardados saem
		// com ele: o executor não guarda 48 aeroportos até o fim da suíte)
		Rodovias ra = HashDeAntes.comTudo();
		for (int cx = 0; cx < 24; cx++) {
			for (int cz = 0; cz < 24; cz++) {
				Povoado c = ra.povoados().metropoleDaCelula(cx, cz);
				if (c == null) {
					continue;
				}
				for (PlantaDoAeroporto a : ra.aeroportos().perto(c.x() - (int) c.raio() - 900, c.z() - (int) c.raio() - 900, c.x() + (int) c.raio() + 900,
						c.z() + (int) c.raio() + 900, 0)) {
					if (!aeroportos.add((long) System.identityHashCode(a))) {
						continue;
					}
					conta.merge("aeroporto", 1, Integer::sum);
					for (int[] m : com.devilsden.ruinas.estrada.ChaoDoAeroporto.miudosDoPatio(a, -30_000_000, -30_000_000, 30_000_000, 30_000_000)) {
						conta.merge("miúdo do pátio " + m[2], 1, Integer::sum);
					}
				}
			}
		}
		for (Povoado c : cidades) {
			if (c.tipo() != Povoados.Tipo.METROPOLE) {
				continue;
			}
			// o metrô: o terceiro trilho pela conta do plano de cada chunk das linhas, e o auto de linha
			PlantaDoMetro metro = r.plantaDaMetropole(c).metro();
			if (metro == null) {
				continue;
			}
			conta.merge("metrô", 1, Integer::sum);
			if (com.devilsden.ruinas.estrada.Metro4R.autoDeLinha(metro) != null) {
				conta.merge("auto de linha", 1, Integer::sum);
			}
			for (PlantaDoMetro.Linha l : metro.linhas()) {
				for (int s = l.de(); s <= l.ate(); s += 8) {
					for (int lado : new int[] {-4, 0, 4}) {
						int x = l.x(s, lado) & ~15;
						int z = l.z(s, lado) & ~15;
						if (!chunks.add(((long) x << 32) ^ (z & 0xFFFFFFFFL))) {
							continue;
						}
						for (int[] t : com.devilsden.ruinas.estrada.Metro4R.terceirosDoPlano(metro, com.devilsden.ruinas.estrada.PlanoDoMetro.doChunk(metro, x, z))) {
							conta.merge("terceiro trilho " + t[3], 1, Integer::sum);
						}
					}
				}
			}
		}
		System.out.println("[4R transportes] " + conta);
		for (String onde : List.of("sinal de mastro", "sinal caído", "sinal de pé, jeito 0", "sinal de pé, jeito 1", "sinal de pé, jeito 2", "miúdo do pátio 0",
				"miúdo do pátio 1", "miúdo do pátio 2", "miúdo do pátio 3", "miúdo do pátio 4", "miúdo do pátio 5", "terceiro trilho 0", "terceiro trilho 1",
				"terceiro trilho 2", "terceiro trilho 3", "auto de linha")) {
			assertTrue(conta.getOrDefault(onde, 0) >= 1, "nenhum: " + onde);
		}
	}

	@Test
	void oLixaoDaVila() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		int vilas = 0;
		for (Povoado c : cidades) {
			if (c.tipo() != Povoados.Tipo.VILA) {
				continue;
			}
			vilas++;
			com.devilsden.ruinas.estrada.Lixao4R.Lixao l = com.devilsden.ruinas.estrada.Lixao4R.lixao(r, c);
			if (l == null) {
				continue;
			}
			conta.merge("lixão", 1, Integer::sum);
			conta.merge(l.grande() ? "grande" : "pequeno", 1, Integer::sum);
			if (l.queimado()) {
				conta.merge("queimado", 1, Integer::sum);
			}
			Map<String, Integer> m = com.devilsden.ruinas.estrada.Lixao4R.contar(l);
			assertTrue(m.getOrDefault("coluna", 0) > 200, "a mancha pequena demais: " + m);
			for (Map.Entry<String, Integer> e : m.entrySet()) {
				conta.merge("célula " + e.getKey(), e.getValue(), Integer::sum);
			}
			assertTrue(l.dentro(l.carcacaX(), l.carcacaZ()), "a carcaça fora da mancha");
			assertNull(RegraDa4R.naRegraDeAntes(() -> com.devilsden.ruinas.estrada.Lixao4R.lixao(mundo, c)), "o lixão na regra de antes");
		}
		System.out.println("[4R lixão] " + vilas + " vilas: " + conta);
		for (String onde : List.of("lixão", "grande", "pequeno", "queimado", "célula queimado", "célula fardo", "célula monte 3")) {
			assertTrue(conta.getOrDefault(onde, 0) >= 1, "nenhum: " + onde);
		}
		assertTrue(conta.getOrDefault("lixão", 0) <= 0.15 * vilas, "o lixão comum demais");
	}

	@Test
	void oPresoNoFio() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		Set<Long> vistos = new HashSet<>();
		double perto = 0;
		for (Povoado c : cidades) {
			for (Povoados.Trecho t : r.rodoviasDaCidade(c)) {
				if (t.rua() || t.ferrovia() || !vistos.add(t.semente())) {
					continue;
				}
				List<com.devilsden.ruinas.estrada.RedeDaRodovia.Pedaco> pedacos = com.devilsden.ruinas.estrada.RedeDaRodovia.pedacos(t, r.desgaste());
				double espaco = com.devilsden.ruinas.estrada.PostesDeLuz.espaco(t);
				for (long k = 0; k * espaco < t.comprimento(); k++) {
					com.devilsden.ruinas.estrada.PostesDeLuz.Poste p = com.devilsden.ruinas.estrada.PostesDeLuz.daEstacao(t, r.desgaste(), pedacos, k);
					if (p == null || p.feitio() != com.devilsden.ruinas.estrada.PostesDeLuz.Feitio.MADEIRA) {
						continue;
					}
					boolean daVila = false;
					for (Povoado no : new Povoado[] {t.a(), t.b()}) {
						daVila |= no.tipo() == Povoados.Tipo.VILA && Math.hypot(p.x() - no.x(), p.z() - no.z()) <= no.raio()
								+ com.devilsden.ruinas.estrada.Rua4R.PERTO_DA_VILA;
					}
					if (!daVila) {
						continue;
					}
					perto += espaco;
					int base = com.devilsden.ruinas.estrada.FichaDosFios.base(t, r.greide(), p);
					for (com.devilsden.ruinas.estrada.FichaDosFios.Fio f : com.devilsden.ruinas.estrada.FichaDosFios.doPoste(t, r.desgaste(), r.greide(),
							pedacos, p, base, x -> false)) {
						if (f.enfeite() != com.devilsden.ruinas.estrada.FichaDosFios.Enfeite.NENHUM) {
							conta.merge(f.enfeite().name(), 1, Integer::sum);
						}
						if (f.material() == com.devilsden.ruinas.estrada.FichaDosFios.Material.LINHA) {
							conta.merge("a linha até o chão", 1, Integer::sum);
						}
					}
				}
			}
		}
		int enfeites = 0;
		for (String e : List.of("PIPA", "ARMACAO", "TENIS", "SACOLA")) {
			enfeites += conta.getOrDefault(e, 0);
		}
		System.out.println("[4R fio] " + conta + " em " + Math.round(perto) + " blocos de rede de madeira perto das vilas (um a cada "
				+ (enfeites > 0 ? Math.round(perto / enfeites) : -1) + ")");
		for (String onde : List.of("PIPA", "ARMACAO", "TENIS", "SACOLA", "a linha até o chão")) {
			assertTrue(conta.getOrDefault(onde, 0) >= 1, "nenhum enfeite: " + onde);
		}
		assertTrue(perto / enfeites >= 1000 && perto / enfeites <= 4000, "o enfeite a cada " + perto / enfeites);
		// na regra de antes, nenhum
		RegraDa4R.naRegraDeAntes(() -> {
			assertEquals(-1, com.devilsden.ruinas.estrada.Rua4R.fioEnfeitado(null, null, 0, 100, 3));
			return null;
		});
	}
}
