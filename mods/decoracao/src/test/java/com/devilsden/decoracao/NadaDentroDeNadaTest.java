package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A PROVA DA FRENTE B4 dos ajustes da Alpha (22/11/2026): nada dentro de nada (o extintor da parede dentro da cadeira de pressão da farmácia,
 * o print 4 do dono).
 */
class NadaDentroDeNadaTest {
	/**
	 * A regra de antes da J2 (28/11/2026: o corrimão do corredor do hospital de 65% para 55%): as provas desta classe afirmam as digitais de
	 * antes dela (a HOSPITAL mudava); a prova da J2 é o medidor (o teto do item que não define o cômodo).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDaJ2() {
		RegraDaJ2.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDaJ2() {
		RegraDaJ2.naLinhaDoTeste(false);
	}

	@BeforeEach
	void comARegra() {
		RegraDaSobreposicao.naLinhaDoTeste(false);
	}

	@AfterEach
	void semARegraDeAntes() {
		RegraDaSobreposicao.naLinhaDoTeste(false);
	}

	/** O par do print: a cadeira de pressão (inteira, a variante 0, virada para o norte) e o extintor no bloco de cima, 1 px dentro do encosto. */
	@Test
	void oParDoPrint() {
		CaixasDaMobilia.Geometria cadeira = CaixasDaMobilia.geometria(Mobilia.CADEIRA_DE_PRESSAO, Mobilia.Estado.INTEIRO, 0, false, 0);
		CaixasDaMobilia.Geometria extintor = CaixasDaMobilia.geometria(Mobilia.EXTINTOR, Mobilia.Estado.INTEIRO, 0, false, 0);
		double px = CaixasDaMobilia.penetracao(cadeira, 0, 0, 0, extintor, 0, 1, 0);
		System.out.println("[medida] NadaDentroDeNadaTest: o extintor na cadeira de pressão, " + px + " px");
		assertEquals(1.0, px, 1e-6, "o par do print");
		for (int rumo = 1; rumo < 4; rumo++) {
			double r = CaixasDaMobilia.penetracao(CaixasDaMobilia.geometria(Mobilia.CADEIRA_DE_PRESSAO, Mobilia.Estado.INTEIRO, 0, false, rumo), 0, 0, 0,
					CaixasDaMobilia.geometria(Mobilia.EXTINTOR, Mobilia.Estado.INTEIRO, 0, false, rumo), 0, 1, 0);
			assertEquals(1.0, r, 1e-6, "o par do print no rumo " + rumo);
		}
	}

	/** A identidade de um móvel (o lugar, o móvel, o rumo, a variante e a metade): o estado é o que a regra pode mudar. */
	static String id(Interiores.Movel m) {
		return m.x() + "," + m.y() + "," + m.z() + "," + m.mobilia() + "," + m.rumo() + "," + m.variante() + "," + m.pes();
	}

	/** O resumo do que a regra fez num prédio (os estados voltados e as peças fora, por móvel) e as brigas de antes e de depois. */
	static final class Resumo {
		int predios;
		int brigasAntes;
		int brigasDepois;
		final Map<String, Integer> voltados = new TreeMap<>();
		final Map<String, Integer> fora = new TreeMap<>();
		final Map<String, Integer> pecasAntes = new TreeMap<>();
		final List<String> erros = new ArrayList<>();
		/** O móvel e a variante de cada peça, na regra de antes e com a regra (um zero na medida é defeito). */
		final java.util.Set<String> combosAntes = new java.util.TreeSet<>();
		final java.util.Set<String> combosAgora = new java.util.TreeSet<>();
	}

	/**
	 * Os que podem sumir da amostra com a regra (o móvel x variante continua no mundo onde não briga): o armário aéreo despencado (a variante
	 * 5: pelo pedido B4 §3.7, ele não fica em cima do fogão nem da pia; na amostra das frentes, ele fica nos outros lugares).
	 */
	static final java.util.Set<String> PODEM_SUMIR = java.util.Set.of("armario_aereo v5");

	/** O teto do que SAI de cada móvel (com 20 peças ou mais na amostra): a fração do que a regra tira (o maior medido: 12%). */
	static final double TETO_DO_QUE_SAI = 0.15;

	/**
	 * A PROVA DO LIMITE num prédio: com a regra, nenhuma briga; o que mudou da regra de antes é só a peça que brigava (o estado voltado a
	 * gasto, ou fora; o duplo fora inteiro); todo o resto, móvel a móvel, igual; os emprestados, os ambientes e a cena iguais.
	 */
	static void conferirLimite(Predio p, Volume v, Resumo r) {
		Interiores.Mobiliado antes = RegraDaSobreposicao.naRegraDeAntes(() -> Interiores.mobiliado(p, v));
		Interiores.Mobiliado agora = Interiores.mobiliado(p, v);
		r.predios++;
		List<CaixasDaMobilia.Peca> pa = new ArrayList<>();
		for (Interiores.Movel m : antes.moveis()) {
			pa.add(CaixasDaMobilia.Peca.de(m));
			r.pecasAntes.merge(m.mobilia().id(), 1, Integer::sum);
			r.combosAntes.add(m.mobilia().id() + " v" + m.variante());
		}
		for (Interiores.Movel m : agora.moveis()) {
			r.combosAgora.add(m.mobilia().id() + " v" + m.variante());
		}
		java.util.Set<String> brigavam = new java.util.HashSet<>();
		for (CaixasDaMobilia.Briga b : CaixasDaMobilia.brigas(pa)) {
			r.brigasAntes++;
			brigavam.add(id(antes.moveis().get(b.a())));
			brigavam.add(id(antes.moveis().get(b.b())));
		}
		List<CaixasDaMobilia.Briga> depois = CaixasDaMobilia.brigasDosMoveis(agora.moveis());
		r.brigasDepois += depois.size();
		// a regra do mundo inteira (o InterioresTest.conferir, com a asserção da B4: nada dentro de nada) no prédio com a regra; os tipos de
		// fora da 4D (a plataforma a céu aberto, o esqueleto, o muro) têm a conferência deles no Frente4DTest
		if (!java.util.Arrays.asList(Frente4DTest.OUTROS).contains(p.tipo()) || p.tipo() == Predio.Tipo.TERMINAL || p.tipo() == Predio.Tipo.PRESIDIO) {
			InterioresTest.conferir(p, v, agora.moveis(), new java.util.HashMap<>());
		}
		for (CaixasDaMobilia.Briga b : depois) {
			r.erros.add("briga com a regra em " + p.tipo() + ": " + agora.moveis().get(b.a()) + " x " + agora.moveis().get(b.b()) + " " + b.px() + " px");
		}
		Map<String, Interiores.Movel> deAntes = new java.util.LinkedHashMap<>();
		for (Interiores.Movel m : antes.moveis()) {
			deAntes.put(id(m), m);
		}
		Map<String, Interiores.Movel> deAgora = new java.util.LinkedHashMap<>();
		for (Interiores.Movel m : agora.moveis()) {
			deAgora.put(id(m), m);
			Interiores.Movel a = deAntes.get(id(m));
			if (a == null) {
				r.erros.add("móvel novo com a regra em " + p.tipo() + ": " + m);
			} else if (a.estado() != m.estado()) {
				boolean volta = (a.estado() == Mobilia.Estado.TOMBADO || a.estado() == Mobilia.Estado.ABERTO || a.estado() == Mobilia.Estado.QUEBRADO)
						&& m.estado() == Mobilia.Estado.GASTO;
				if (!volta || !brigavam.contains(id(a))) {
					r.erros.add("o estado mudou sem briga em " + p.tipo() + ": " + a + " -> " + m.estado());
				}
				r.voltados.merge(m.mobilia().id() + " " + a.estado() + "->" + m.estado(), 1, Integer::sum);
			}
		}
		for (Interiores.Movel a : antes.moveis()) {
			if (deAgora.containsKey(id(a))) {
				continue;
			}
			// o duplo sai inteiro: a outra metade pode não ter brigado
			boolean metade = false;
			if (a.mobilia().duplo()) {
				int sx = a.pes() ? -Comodos.DX[a.rumo()] : Comodos.DX[a.rumo()];
				int sz = a.pes() ? -Comodos.DZ[a.rumo()] : Comodos.DZ[a.rumo()];
				Interiores.Movel o = new Interiores.Movel(a.x() + sx, a.y(), a.z() + sz, a.mobilia(), a.rumo(), a.estado(), !a.pes(), a.variante());
				metade = brigavam.contains(id(o));
			}
			if (!brigavam.contains(id(a)) && !metade) {
				r.erros.add("saiu sem briga em " + p.tipo() + ": " + a);
			}
			r.fora.merge(a.mobilia().id(), 1, Integer::sum);
		}
		if (!antes.emprestados().equals(agora.emprestados()) || !antes.ambientes().equals(agora.ambientes()) || antes.cena() != agora.cena()
				|| antes.comodoDaCena() != agora.comodoDaCena()) {
			r.erros.add("os emprestados, os ambientes ou a cena mudaram em " + p.tipo() + " " + p.x0() + "," + p.z0());
		}
	}

	static void imprimir(String onde, Resumo r) {
		int voltados = r.voltados.values().stream().mapToInt(Integer::intValue).sum();
		int fora = r.fora.values().stream().mapToInt(Integer::intValue).sum();
		System.out.println("[medida] NadaDentroDeNadaTest: " + onde + ": " + r.predios + " prédios, " + r.brigasAntes + " brigas na regra de antes, "
				+ r.brigasDepois + " com a regra; " + voltados + " estados voltados, " + fora + " peças fora");
		System.out.println("[NadaDentroDeNadaTest]   " + onde + ", os voltados: " + r.voltados);
		System.out.println("[NadaDentroDeNadaTest]   " + onde + ", os que saíram: " + r.fora);
		// as frações: o que saiu de cada móvel sobre o que havia (os mínimos das frentes leem as frações)
		Map<String, String> fracao = new TreeMap<>();
		r.fora.forEach((m, n) -> fracao.put(m, n + "/" + r.pecasAntes.get(m)));
		r.fora.forEach((m, n) -> {
			int de = r.pecasAntes.get(m);
			if (de >= 20 && n > TETO_DO_QUE_SAI * de) {
				r.erros.add("a regra tira " + n + " de " + de + " " + m + " (o teto: " + TETO_DO_QUE_SAI + ")");
			}
		});
		System.out.println("[NadaDentroDeNadaTest]   " + onde + ", saíram de quantos: " + fracao);
		java.util.Set<String> zeros = new java.util.TreeSet<>(r.combosAntes);
		zeros.removeAll(r.combosAgora);
		System.out.println("[medida] NadaDentroDeNadaTest: " + onde + ", os móveis x variante que sumiram da amostra: " + zeros);
		zeros.removeAll(PODEM_SUMIR);
		if (!zeros.isEmpty()) {
			r.erros.add("um zero na medida com a regra: " + zeros);
		}
		r.erros.stream().limit(30).forEach(e -> System.out.println("[NadaDentroDeNadaTest]   ERRO " + e));
	}

	/**
	 * As digitais dos 20 tipos do main 9307c7ee (todas as frentes e a autoauditoria; medidas no WIP 2 da B4, na regra de antes dela: o código
	 * do main).
	 */
	static final Map<Predio.Tipo, Long> DO_MAIN = Map.ofEntries(Map.entry(Predio.Tipo.CASA, 0xCB9CBBB7BF301B5AL),
			Map.entry(Predio.Tipo.SOBRADO, 0x2D6263B0AB04A689L), Map.entry(Predio.Tipo.PRACA, 0x7D7C05A6BA80E465L),
			Map.entry(Predio.Tipo.TORRE, 0x8A3709CCCD2EF51EL), Map.entry(Predio.Tipo.EDIFICIO, 0xE98B520BB2CE27EAL),
			Map.entry(Predio.Tipo.PARQUE, 0x2D2AD8050FC1C77BL), Map.entry(Predio.Tipo.LOJA, 0x14C5EA3F4D0AE6A9L),
			Map.entry(Predio.Tipo.FARMACIA, 0x4C81F4946A9E1E9AL), Map.entry(Predio.Tipo.CONVENIENCIA, 0x8CB3CD8ACCA23231L),
			Map.entry(Predio.Tipo.POSTO, 0x1C6B0E2BA9A0826BL), Map.entry(Predio.Tipo.MERCADO, 0xA2C7DF91C89F648AL),
			Map.entry(Predio.Tipo.HOSPITAL, 0xBEA98B6949BA270EL), Map.entry(Predio.Tipo.DELEGACIA, 0x84B58B0E0E13A413L),
			Map.entry(Predio.Tipo.ESCOLA, 0x25F1477AED1C0D7AL), Map.entry(Predio.Tipo.SHOPPING, 0xEEFF38899E5236E6L),
			Map.entry(Predio.Tipo.IGREJA, 0xBEE1BDB2E81F5965L), Map.entry(Predio.Tipo.BOMBEIROS, 0x9A4A43E48008FC79L),
			Map.entry(Predio.Tipo.BANCO, 0xF71CE25C314D4324L), Map.entry(Predio.Tipo.OFICINA, 0x7B2074318EB0A58AL),
			Map.entry(Predio.Tipo.FEIRA, 0x9C958AECB9FCBF18L));

	/**
	 * A amostra das digitais (os 20 tipos): nenhuma briga com a regra, o limite e as DIGITAIS: na regra de antes, as do main; com a regra,
	 * mudam só as dos tipos cuja amostra tem uma briga (todas elas mudam: a briga sempre tira ou volta alguma coisa).
	 */
	@Test
	void naAmostraDasDigitais() {
		Resumo r = new Resumo();
		Map<Predio.Tipo, List<Predio>> amostra = DigitaisDa2STest.amostra();
		java.util.Set<Predio.Tipo> comBriga = java.util.EnumSet.noneOf(Predio.Tipo.class);
		for (Map.Entry<Predio.Tipo, List<Predio>> t : amostra.entrySet()) {
			int antes = r.brigasAntes;
			for (Predio p : t.getValue()) {
				conferirLimite(p, Arquiteto.projetar(p, List.of()), r);
			}
			if (r.brigasAntes > antes) {
				comBriga.add(t.getKey());
			}
		}
		imprimir("os 20 tipos", r);
		Map<Predio.Tipo, Long> com = DigitaisDa2STest.digitaisDosPredios(amostra);
		Map<Predio.Tipo, Long> antes = RegraDaSobreposicao.naRegraDeAntes(() -> DigitaisDa2STest.digitaisDosPredios(amostra));
		List<Predio.Tipo> mudaram = new ArrayList<>();
		StringBuilder s = new StringBuilder();
		for (Predio.Tipo t : com.keySet()) {
			if (!com.get(t).equals(antes.get(t))) {
				mudaram.add(t);
			}
			s.append(' ').append(t).append(' ').append(String.format("0x%016XL", antes.get(t)));
		}
		System.out.println("[medida] NadaDentroDeNadaTest: com a regra, mudaram " + mudaram + "; na regra de antes:" + s);
		assertTrue(r.erros.isEmpty(), "o limite da B4: " + r.erros.subList(0, Math.min(10, r.erros.size())));
		assertEquals(0, r.brigasDepois, "brigas com a regra");
		assertTrue(r.brigasAntes > 0, "a amostra sem nenhuma briga na regra de antes: a prova não prova nada");
		assertEquals(DO_MAIN, antes, "na regra de antes da B4, as digitais do main");
		assertEquals(comBriga, new java.util.HashSet<>(mudaram), "com a regra, mudam só (e todas) as dos tipos com uma briga na amostra");
	}

	/**
	 * A amostra dos cômodos de TODAS AS FRENTES (a da autoauditoria, sem os 20 tipos das digitais: a delegacia, o terminal, o presídio, a
	 * praça, o parque, o sobrado, a casa, o hospital, os postos de saúde e os bombeiros; e os tipos de fora da 4D: o esqueleto, o muro, a
	 * estação, a plataforma e o armazém): nenhuma briga com a regra e o limite.
	 */
	@Test
	void naAmostraDeTodasAsFrentes() {
		Resumo r = new Resumo();
		java.util.Set<Predio> dasDigitais = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
		List<Predio> l = new ArrayList<>(AutoauditoriaDecoracaoTest.amostra());
		int vinte = 0;
		for (List<Predio> t : DigitaisDa2STest.amostra().values()) {
			vinte += t.size();
		}
		l = l.subList(vinte, l.size());
		for (Predio.Tipo t : Frente4DTest.OUTROS) {
			if (t != Predio.Tipo.TERMINAL && t != Predio.Tipo.PRESIDIO) {
				l.addAll(Frente2ATest.amostra(t, 40, 21));
			}
		}
		for (Predio p : l) {
			conferirLimite(p, Arquiteto.projetar(p, List.of()), r);
		}
		imprimir("as frentes", r);
		assertTrue(r.erros.isEmpty(), "o limite da B4: " + r.erros.subList(0, Math.min(10, r.erros.size())));
		assertEquals(0, r.brigasDepois, "brigas com a regra");
		assertTrue(r.brigasAntes > 0 && dasDigitais.isEmpty(), "a amostra sem nenhuma briga na regra de antes: a prova não prova nada");
	}

	/** O HEAP da tabela (a revisão da junção 30): os dados planos do norte e as vistas dos 4 rumos, a conta dos vetores que ela retém. */
	@Test
	void aTabelaCabeNoHeap() {
		long b = CaixasDaMobilia.bytesDaTabela();
		System.out.println("[medida] NadaDentroDeNadaTest: a tabela das caixas reais retém " + b + " bytes (" + Math.round(b / 104857.6) / 10.0
				+ " MB) no heap");
		assertTrue(b < 4L << 20, "a tabela passa de 4 MB: " + b);
	}

	/**
	 * FORA DO PASSE (a medida que a revisão da junção 30 pediu): a base e a indústria não passam pelo Interiores.parteDois. Quantas brigas cada
	 * uma tem hoje (as 40 bases de cada porte do InterioresDaBaseTest; as 120 obras da indústria do Frente4ATest).
	 */
	@Test
	void aBaseEAIndustriaForaDoPasse() {
		int[] base = new int[3];
		for (com.devilsden.ruinas.militar.Bases.Porte porte : com.devilsden.ruinas.militar.Bases.Porte.values()) {
			for (int k = 0; k < InterioresDaBaseTest.AMOSTRA; k++) {
				List<Interiores.Movel> m = InterioresDaBaseTest.base(porte, k).moveis();
				base[0]++;
				base[1] += m.size();
				base[2] += CaixasDaMobilia.brigasDosMoveis(m).size();
			}
		}
		int[] ind = new int[3];
		Map<String, int[]> pares = new TreeMap<>();
		Frente4ATest.obras(120, o -> {
			List<Interiores.Movel> m = InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado());
			ind[0]++;
			ind[1] += m.size();
			for (CaixasDaMobilia.Briga b : CaixasDaMobilia.brigasDosMoveis(m)) {
				ind[2]++;
				pares.computeIfAbsent(m.get(b.a()).mobilia().id() + " x " + m.get(b.b()).mobilia().id(), q -> new int[1])[0]++;
			}
		});
		System.out.println("[medida] NadaDentroDeNadaTest: fora do passe, as bases: " + base[0] + " bases, " + base[1] + " peças, " + base[2]
				+ " brigas; a indústria: " + ind[0] + " obras, " + ind[1] + " peças, " + ind[2] + " brigas");
		pares.forEach((k, n) -> System.out.println("[NadaDentroDeNadaTest]   a indústria: " + n[0] + " " + k));
		assertTrue(base[0] > 0 && ind[0] > 0);
	}

	/** A medida das brigas da amostra das frentes, na regra de antes: o censo de todos os pares (os dois móveis, a direção, o prédio). */
	@Test
	void oCensoNaRegraDeAntes() {
		Map<String, int[]> censo = new TreeMap<>();
		Map<String, Double> maior = new TreeMap<>();
		int predios = 0;
		int pecas = 0;
		int brigas = 0;
		List<Predio> l = new ArrayList<>(AutoauditoriaDecoracaoTest.amostra());
		for (Predio p : l) {
			{
				Volume v = Arquiteto.projetar(p, List.of());
				List<Interiores.Movel> moveis = RegraDaSobreposicao.naRegraDeAntes(() -> Interiores.mobiliado(p, v).moveis());
				List<CaixasDaMobilia.Peca> pl = new ArrayList<>();
				for (Interiores.Movel m : moveis) {
					pl.add(CaixasDaMobilia.Peca.de(m));
				}
				predios++;
				pecas += pl.size();
				for (CaixasDaMobilia.Briga b : CaixasDaMobilia.brigas(pl)) {
					brigas++;
					CaixasDaMobilia.Peca a = pl.get(b.a());
					CaixasDaMobilia.Peca c = pl.get(b.b());
					String k = a.mobilia.id() + " x " + c.mobilia.id() + " (" + (c.x - a.x) + "," + (c.y - a.y) + "," + (c.z - a.z) + ") " + p.tipo();
					censo.computeIfAbsent(k, q -> new int[1])[0]++;
					maior.merge(k, b.px(), Math::max);
				}
			}
		}
		System.out.println("[NadaDentroDeNadaTest] na regra de antes: " + predios + " prédios, " + pecas + " peças, " + brigas + " brigas");
		censo.forEach((k, n) -> System.out.println("[NadaDentroDeNadaTest]   " + n[0] + " " + k + " até " + Math.round(maior.get(k) * 100) / 100.0 + " px"));
		assertTrue(predios > 0);
	}
}
