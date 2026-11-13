package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaPista;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A SEÇÃO F DA 2ª PARTE DA FRENTE 4C (13/11/2026; o Carros): AS MALAS RACHADAS E O ESTOJO DE VIOLÃO (MalasDa4C2), a troca à parte das malas
 * novas da 2C que o Carros põe (os destroços dos aviões dos aeroportos, das quedas, da queda na metrópole e das pistas de terra; a cena do
 * atendimento de solo; os pertences dos bloqueios militares; a carga dos carros), medidas nos mundos de teste (ComposicoesTest.mundo 11 e 22):
 * cada jeito no mundo (um zero na medida é defeito), as frações contra o sorteio, o raro que fica raro (nenhuma cena com a coisa em todas), a
 * troca na mesma célula (a mesma cor, o mesmo rumo, a forma pela de hoje), a PROVA DO LIMITE nos chunks das malas (a do Frente4C2Test compara as
 * listas dos veículos e não pega os miúdos: na regra de antes, as malas de antes; com a 2ª parte, só as trocadas, pela mesma semente) e a busca
 * do /dd. Os números vão no [medida] (o -i do gradle).
 */
class MalasDa4C2Test {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	/** Uma cena com malas: o lugar, as malas dela como a 2C as dá (antes da troca daqui; a de hoje da 2C entra como MALA) e os chunks delas. */
	record Cena(String lugar, List<Miudos2C.Miudo> malas) {
	}

	/** A mala dos destroços como a 2C a põe (a de hoje fica MALA; a chapa, null). */
	static Miudos2C.Miudo da2C(Avioes.Miudo m) {
		if (m.chapa()) {
			return null;
		}
		Miudos2C.Miudo n = Destrocos2C.trocar(m);
		return n != null ? n : new Miudos2C.Miudo(m.x(), m.y(), m.z(), Miudos2C.Coisa.MALA, m.forma(), m.cor(), m.rumo());
	}

	/** A mala da carga como a 2C a põe (a de hoje fica MALA; o tambor e o pallet, null). */
	static Miudos2C.Miudo da2C(Carga.Peca p) {
		if (p.bloco() != Carga.Bloco.MALA) {
			return null;
		}
		Miudos2C.Miudo n = Destrocos2C.trocar(p);
		return n != null ? n : new Miudos2C.Miudo(p.x(), p.y(), p.z(), Miudos2C.Coisa.MALA, p.forma(), p.cor(), p.rumo());
	}

	/** As malas (as da troca e a de hoje) de uma lista de miúdos da 2C. */
	static List<Miudos2C.Miudo> soMalas(List<Miudos2C.Miudo> l) {
		List<Miudos2C.Miudo> s = new ArrayList<>();
		for (Miudos2C.Miudo m : l) {
			if (MalasDa4C2.daTroca(m.coisa()) || m.coisa() == Miudos2C.Coisa.MALA) {
				s.add(m);
			}
		}
		return s;
	}

	/** As cenas com malas do mundo 'r' (a amostra: os aeroportos, as pistas e os bloqueios das metrópoles, 40 quedas, a carga de 2 metrópoles e 20 vilas). */
	static List<Cena> cenas(Rodovias r) {
		List<Cena> l = new ArrayList<>();
		Set<Long> vistos = new HashSet<>();
		List<Povoado> metropoles = MotoDaPoliciaTest.metropoles(r);
		BasesDoMundo bases = BasesDoMundo.de(r);
		for (Povoado m : metropoles) {
			for (PlantaDoAeroporto p : r.aeroportos().perto(m.x() - 2000, m.z() - 2000, m.x() + 2000, m.z() + 2000, 0)) {
				if (!vistos.add(p.sitio().semente())) {
					continue;
				}
				Map<Integer, List<Miudos2C.Miudo>> porAviao = new TreeMap<>();
				for (Avioes.Miudo mi : Avioes.doAeroporto(p, r).miudos()) {
					Miudos2C.Miudo n = da2C(mi);
					if (n != null) {
						porAviao.computeIfAbsent(mi.aviao(), k -> new ArrayList<>()).add(n);
					}
				}
				porAviao.values().forEach(v -> l.add(new Cena("destroco_do_aeroporto", v)));
				List<Miudos2C.Miudo> at = soMalas(AtendimentoDeSolo.doAeroporto(p).miudos());
				if (!at.isEmpty()) {
					l.add(new Cena("atendimento", at));
				}
			}
			for (PlantaDaPista p : r.pistas().perto(m.x() - 3000, m.z() - 3000, m.x() + 3000, m.z() + 3000, 0)) {
				if (!vistos.add(Povoados.mistura(p.sitio().cidade().semente() ^ 0x5157AL))) {
					continue;
				}
				Map<Integer, List<Miudos2C.Miudo>> porAviao = new TreeMap<>();
				for (Avioes.Miudo mi : NasPistasDeTerra.daPista(p, r).miudos()) {
					Miudos2C.Miudo n = da2C(mi);
					if (n != null) {
						porAviao.computeIfAbsent(mi.aviao(), k -> new ArrayList<>()).add(n);
					}
				}
				porAviao.values().forEach(v -> l.add(new Cena("pista_de_terra", v)));
			}
			for (BloqueiosMilitares.Bloqueio b : bases.bloqueiosPerto(m.x() - 4000, m.z() - 4000, m.x() + 4000, m.z() + 4000, 0)) {
				if (b.t() == null || !"entrada".equals(b.onde()) || b.rompido() || !vistos.add(b.t().semente() ^ Double.doubleToLongBits(b.estacao()))) {
					continue;
				}
				List<Miudos2C.Miudo> pe = soMalas(NaBase2C.doBloqueio(b, NaBase.doBloqueio(b, r)).miudos());
				if (!pe.isEmpty()) {
					l.add(new Cena("pertences", pe));
				}
			}
			PlantaDaMetropole pm = r.plantaDaMetropole(m);
			if (pm.queda() != null) {
				List<Miudos2C.Miudo> qm = new ArrayList<>();
				for (Avioes.Miudo mi : QuedasNaMetropole.daQueda(pm, r).avioes().miudos()) {
					Miudos2C.Miudo n = da2C(mi);
					if (n != null) {
						qm.add(n);
					}
				}
				if (!qm.isEmpty()) {
					l.add(new Cena("queda_na_metropole", qm));
				}
			}
		}
		int quedas = 0;
		for (Queda q : QuedasTest.doMundo(r)) {
			if (quedas++ >= 40) {
				break;
			}
			List<Miudos2C.Miudo> qq = new ArrayList<>();
			for (Avioes.Miudo mi : Quedas.daQueda(q, r).avioes().miudos()) {
				Miudos2C.Miudo n = da2C(mi);
				if (n != null) {
					qq.add(n);
				}
			}
			if (!qq.isEmpty()) {
				l.add(new Cena("queda", qq));
			}
		}
		// a carga: os carros da Frota das ruas e das rodovias perto de 2 metrópoles e 20 vilas, decorados como no veiculosDoChunk
		List<Povoado> cidades = new ArrayList<>(metropoles.subList(0, Math.min(2, metropoles.size())));
		int vilas = 0;
		for (int cx = 0; cx < 24 && vilas < 20; cx++) {
			for (int cz = 0; cz < 24 && vilas < 20; cz++) {
				Povoado v = r.povoados().noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA) {
					cidades.add(v);
					vilas++;
				}
			}
		}
		Set<Long> trechos = new HashSet<>();
		Set<Long> carros = new HashSet<>();
		for (Povoado c : cidades) {
			int a = c.raio() + 200;
			for (Trecho t : r.trechosPerto(c.x() - a, c.z() - a, c.x() + a, c.z() + a)) {
				if (t.ferrovia() || !trechos.add(t.semente())) {
					continue;
				}
				for (Carro v : Frota.daEstrada(r, t)) {
					if (!carros.add(v.semente())) {
						continue;
					}
					List<Miudos2C.Miudo> cg = new ArrayList<>();
					for (Carga.Peca p : Carga.doVeiculo(Variacoes.decorado(v)).pecas()) {
						Miudos2C.Miudo n = da2C(p);
						if (n != null) {
							cg.add(n);
						}
					}
					if (!cg.isEmpty()) {
						l.add(new Cena("carga", cg));
					}
				}
			}
		}
		return l;
	}

	// ============================================================================================ as malas no mundo
	/** As chances de cada mala que a curva da medida experimenta (a presença esperada por cena: a proposta pela medida). */
	static final double[] CURVA = {0.08, 0.10, 0.12, 0.15, 0.18, 0.20, 0.25};

	/** A curva escrita: para cada chance da CURVA, a parte esperada das 'cenas' com ao menos uma trocada ("a chance: a parte"). */
	static String curva(double[] somas, int cenas) {
		StringBuilder s = new StringBuilder("{");
		for (int i = 0; somas != null && cenas > 0 && i < CURVA.length; i++) {
			s.append(String.format(Locale.ROOT, "%sa %.0f%%: %.0f%%", i > 0 ? ", " : "", CURVA[i] * 100, 100 * somas[i] / cenas));
		}
		return s.append("}").toString();
	}

	@Test
	void asMalasRachadasEOEstojoNoMundo() {
		Map<String, Integer> n = new TreeMap<>();
		Map<String, int[]> porLugar = new TreeMap<>();
		// a curva: a soma, por cena com a rígida (com a bolsa), da chance de ao menos uma trocada, para cada chance da CURVA (por lugar e ao todo)
		Map<String, double[]> curvaDaRachada = new TreeMap<>();
		Map<String, double[]> curvaDoEstojo = new TreeMap<>();
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			for (Cena c : cenas(r)) {
				int nr = 0;
				int nb = 0;
				for (Miudos2C.Miudo m : c.malas()) {
					nr += m.coisa() == Miudos2C.Coisa.MALA_DE_BORDO || m.coisa() == Miudos2C.Coisa.MALA_GRANDE ? 1 : 0;
					nb += m.coisa() == Miudos2C.Coisa.BOLSA_DE_VIAGEM ? 1 : 0;
				}
				for (String lugar : new String[] {c.lugar(), "ao_todo"}) {
					double[] cr = curvaDaRachada.computeIfAbsent(lugar, x -> new double[CURVA.length]);
					double[] ce = curvaDoEstojo.computeIfAbsent(lugar, x -> new double[CURVA.length]);
					for (int i = 0; i < CURVA.length; i++) {
						cr[i] += nr > 0 ? 1 - Math.pow(1 - CURVA[i], nr) : 0;
						ce[i] += nb > 0 ? 1 - Math.pow(1 - CURVA[i], nb) : 0;
					}
				}
				// {cenas, cenas com rígida, rígidas, rachadas, cenas com rachada, cenas com bolsa, bolsas, estojos, cenas com estojo, malas}
				int[] k = porLugar.computeIfAbsent(c.lugar(), x -> new int[10]);
				k[0]++;
				int rigidas = 0;
				int rachadas = 0;
				int bolsas = 0;
				int estojos = 0;
				for (Miudos2C.Miudo m : c.malas()) {
					k[9]++;
					Miudos2C.Miudo t = MalasDa4C2.trocar(m);
					boolean rigida = m.coisa() == Miudos2C.Coisa.MALA_DE_BORDO || m.coisa() == Miudos2C.Coisa.MALA_GRANDE;
					rigidas += rigida ? 1 : 0;
					bolsas += m.coisa() == Miudos2C.Coisa.BOLSA_DE_VIAGEM ? 1 : 0;
					if (t == m) {
						continue;
					}
					String nome = t.coisa().name().toLowerCase(Locale.ROOT) + "/" + MalasDa4C2.jeito(t);
					n.merge(nome, 1, Integer::sum);
					if (t.coisa() == Miudos2C.Coisa.ESTOJO_DE_VIOLAO) {
						estojos++;
					} else {
						rachadas++;
						n.merge("de_" + (m.coisa() == Miudos2C.Coisa.MALA_DE_BORDO ? "bordo_" : "grande_") + m.forma() + "_a_" + MalasDa4C2.jeito(t), 1,
								Integer::sum);
					}
				}
				k[1] += rigidas > 0 ? 1 : 0;
				k[2] += rigidas;
				k[3] += rachadas;
				k[4] += rachadas > 0 ? 1 : 0;
				k[5] += bolsas > 0 ? 1 : 0;
				k[6] += bolsas;
				k[7] += estojos;
				k[8] += estojos > 0 ? 1 : 0;
			}
		}
		StringBuilder t = new StringBuilder();
		int[] soma = new int[10];
		for (Map.Entry<String, int[]> e : porLugar.entrySet()) {
			int[] k = e.getValue();
			for (int i = 0; i < 10; i++) {
				soma[i] += k[i];
			}
			t.append(String.format(Locale.ROOT, "%n  %s: %d cenas, %d malas; rachadas %d de %d rígidas (%d de %d cenas com rígida); estojos %d de %d bolsas"
					+ " (%d de %d cenas com bolsa); a curva das cenas com rígida %s, com bolsa %s", e.getKey(), k[0], k[9], k[3], k[2], k[4], k[1], k[7], k[6],
					k[8], k[5], curva(curvaDaRachada.get(e.getKey()), k[1]), curva(curvaDoEstojo.get(e.getKey()), k[5])));
		}
		System.out.printf(Locale.ROOT, "[medida] as malas rachadas e o estojo de violão (MalasDa4C2):%s%n  a curva ao todo: as cenas com rígida %s, com bolsa %s"
				+ "%n  ao todo: %s%n", t, curva(curvaDaRachada.get("ao_todo"), soma[1]), curva(curvaDoEstojo.get("ao_todo"), soma[5]), n);
		// um zero é defeito: cada jeito de cada uma no mundo de amostra
		for (String c : new String[] {"mala_de_bordo_rachada", "mala_grande_rachada"}) {
			for (String j : new String[] {"de_pe", "deitada", "estourada"}) {
				assertTrue(n.getOrDefault(c + "/" + j, 0) > 0, "nenhuma " + c + " " + j);
			}
		}
		for (String j : new String[] {"fechado", "aberto_vazio", "com_violao"}) {
			assertTrue(n.getOrDefault("estojo_de_violao/" + j, 0) > 0, "nenhum estojo de violão " + j);
		}
		// em cada lugar com amostra que dê (20 rígidas, 40 bolsas), alguma trocada: a troca é a mesma em todo lugar, e o atendimento e a carga
		// da amostra têm poucas (13/11/2026: 7 e 9 rígidas, 0 e 2 bolsas), onde o zero é o tamanho da amostra, não uma recusa
		for (Map.Entry<String, int[]> e : porLugar.entrySet()) {
			int[] k = e.getValue();
			if (k[2] >= 20) {
				assertTrue(k[3] > 0, "nenhuma rachada em " + e.getKey() + " (" + k[2] + " rígidas)");
			}
			if (k[6] >= 40) {
				assertTrue(k[7] > 0, "nenhum estojo em " + e.getKey() + " (" + k[6] + " bolsas)");
			}
		}
		// as frações contra o sorteio (a amostra tem centenas de cada)
		double fr = soma[3] / (double) soma[2];
		double fe = soma[7] / (double) soma[6];
		assertTrue(Math.abs(fr - MalasDa4C2.RACHADA) < 0.05, "a rachada fora do sorteio: " + fr);
		assertTrue(Math.abs(fe - MalasDa4C2.ESTOJO) < 0.04, "o estojo fora do sorteio: " + fe);
		// o raro fica raro (de 20% a 60% dos lugares: aqui, as cenas com a rígida e as com a bolsa), e não some
		assertTrue(soma[4] >= 0.2 * soma[1] && soma[4] <= 0.6 * soma[1], "a rachada fora de 20% a 60% das cenas com a rígida: " + soma[4] + " de " + soma[1]);
		assertTrue(soma[8] >= 0.15 * soma[5] && soma[8] <= 0.45 * soma[5], "o estojo fora de 15% a 45% das cenas com a bolsa: " + soma[8] + " de "
				+ soma[5]);
	}

	// ============================================================================================ a troca na mesma célula
	@Test
	void aTrocaNaMesmaCelulaPelaMesmaSemente() {
		Map<String, Integer> n = new TreeMap<>();
		Miudos2C.Coisa[] coisas = Miudos2C.Coisa.values();
		for (int k = 0; k < 24000; k++) {
			Miudos2C.Coisa c = coisas[k % coisas.length];
			Miudos2C.Miudo m = new Miudos2C.Miudo(k * 7 - 9000, 40 + k % 90, 5000 - k * 13, c, (k / 3) % 3, (k / 7) % 4, (k / 11) % 4);
			Miudos2C.Miudo t = MalasDa4C2.trocar(m);
			// na regra de antes, o mesmo miúdo (o mesmo objeto)
			assertSame(m, RegraDa4C2.naRegraDeAntes(() -> MalasDa4C2.trocar(m)), "a troca na regra de antes");
			// o mesmo sorteio em qualquer chunk e em qualquer ordem
			assertEquals(t, MalasDa4C2.trocar(m), "o sorteio mudou na 2ª vez");
			if (!MalasDa4C2.daTroca(c)) {
				assertSame(m, t, "trocou um " + c);
				continue;
			}
			n.merge(c.name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			if (t == m) {
				continue;
			}
			// a mesma célula, o mesmo rumo e a mesma cor
			assertEquals(m.x(), t.x());
			assertEquals(m.y(), t.y());
			assertEquals(m.z(), t.z());
			assertEquals(m.rumo(), t.rumo(), "a troca virou a mala");
			assertEquals(m.cor(), t.cor(), "a troca mudou a cor");
			switch (c) {
				case MALA_DE_BORDO -> {
					assertEquals(Miudos2C.Coisa.MALA_DE_BORDO_RACHADA, t.coisa());
					assertEquals(m.forma() < 2, t.forma() == 0, "a de pé não ficou de pé (ou o contrário)");
				}
				case MALA_GRANDE -> {
					assertEquals(Miudos2C.Coisa.MALA_GRANDE_RACHADA, t.coisa());
					assertEquals(m.forma() == 0, t.forma() == 0, "a de pé não ficou de pé (ou o contrário)");
					if (m.forma() == 2) {
						assertEquals(2, t.forma(), "a grande aberta não estourou");
					}
				}
				default -> {
					assertEquals(Miudos2C.Coisa.ESTOJO_DE_VIOLAO, t.coisa());
					assertEquals(m.forma(), t.forma(), "o estojo fora da forma da bolsa");
				}
			}
			n.merge(t.coisa().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
		}
		assertNull(MalasDa4C2.trocar(null), "o nulo (a mala de hoje dos destroços) virou outra coisa");
		System.out.printf(Locale.ROOT, "[medida] a troca na mesma célula (24.000 miúdos de mentira): %s%n", n);
		assertTrue(n.getOrDefault("mala_de_bordo_rachada", 0) > 0 && n.getOrDefault("mala_grande_rachada", 0) > 0 && n.getOrDefault("estojo_de_violao", 0) > 0,
				"alguma troca de cada");
	}

	// ============================================================================================ a prova do limite nos chunks das malas
	/**
	 * As malas que o mundo põe no chunk de (x0, z0), como a 2C as dá (antes da troca daqui; a de hoje fica MALA), na ordem do construir: os
	 * destroços (os aviões dos aeroportos, as quedas, as pistas de terra e a queda na metrópole: o Estacionar junta os quatro), a carga dos
	 * carros com a variação (sem as colunas da coleta), os miúdos da 2C (o atendimento de solo; os outros não têm mala) e os pertences do
	 * bloqueio militar (o NaBase). 'comCarga': a carga pede o veiculosDoChunk inteiro (a busca não precisa).
	 */
	static List<Miudos2C.Miudo> fonte(Rodovias r, int x0, int z0, boolean comCarga) {
		List<Miudos2C.Miudo> l = new ArrayList<>();
		QuedasNaMetropole.NoChunk qm = QuedasNaMetropole.perto(r, x0, z0, x0 + 15, z0 + 15);
		Avioes.NoChunk av = Avioes.perto(r, x0, z0, x0 + 15, z0 + 15);
		av = Quedas.perto(r, x0, z0, x0 + 15, z0 + 15).junto(av);
		av = NasPistasDeTerra.somar(av, r, x0, z0, x0 + 15, z0 + 15);
		av = qm.junto(av);
		for (Avioes.Miudo m : av.miudos()) {
			Miudos2C.Miudo n = da2C(m);
			if (n != null) {
				l.add(n);
			}
		}
		if (comCarga) {
			Set<Long> daColeta = Estacionar.colunasDaColeta(r, x0, z0);
			for (Carga.Peca p : Carga.doChunk(Estacionar.veiculosDoChunk(r, x0, z0, qm).comVariacao(), x0, z0)) {
				Miudos2C.Miudo n = da2C(p);
				if (n != null && !daColeta.contains(Estacionar.coluna(p.x(), p.z()))) {
					l.add(n);
				}
			}
		}
		l.addAll(soMalas(Estacionar.miudos2C(r, x0, z0)));
		for (BloqueiosMilitares.Bloqueio b : BasesDoMundo.de(r).bloqueiosPerto(x0, z0, x0 + 15, z0 + 15, 16)) {
			for (Miudos2C.Miudo m : NaBase2C.doBloqueio(b, NaBase.doBloqueio(b, r)).miudos()) {
				if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
					l.add(m);
				}
			}
		}
		return l;
	}

	/** As malas rachadas e os estojos que o mundo põe no chunk de (x0, z0) (a busca do Busca4C2Test confere por aqui; sem a carga). */
	static List<Miudos2C.Miudo> trocadasNoChunk(Rodovias r, int x0, int z0) {
		List<Miudos2C.Miudo> l = new ArrayList<>();
		for (Miudos2C.Miudo m : fonte(r, x0, z0, false)) {
			Miudos2C.Miudo t = MalasDa4C2.trocar(m);
			if (t != m) {
				l.add(t);
			}
		}
		return l;
	}

	@Test
	void aRegraDeAntesSaiExataEAsMalasSoTrocam() {
		Rodovias r = ComposicoesTest.mundo(11);
		// os chunks das malas das cenas da amostra: até 12 cenas de cada lugar
		Set<Long> chunks = new LinkedHashSet<>();
		Map<String, Integer> porLugar = new TreeMap<>();
		for (Cena c : cenas(r)) {
			if (porLugar.merge(c.lugar(), 1, Integer::sum) > 12) {
				continue;
			}
			for (Miudos2C.Miudo m : c.malas()) {
				chunks.add(((long) Math.floorDiv(m.x(), 16) << 32) ^ (Math.floorDiv(m.z(), 16) & 0xFFFFFFFFL));
			}
		}
		Map<String, Integer> trocas = new TreeMap<>();
		int iguais = 0;
		for (long k : chunks) {
			final int x0 = (int) (k >> 32) * 16;
			final int z0 = (int) k * 16;
			// as malas de hoje (o sorteio da 2C) são as mesmas na regra de antes e com a 2ª parte
			List<Miudos2C.Miudo> hoje = fonte(r, x0, z0, true);
			List<Miudos2C.Miudo> antes = RegraDa4C2.naRegraDeAntes(() -> fonte(r, x0, z0, true));
			assertEquals(antes, hoje, "o chunk (" + x0 + ", " + z0 + "): a 2ª parte mudou as malas de hoje");
			for (Miudos2C.Miudo m : hoje) {
				// na regra de antes, a de antes; com a 2ª parte, a mesma ou a trocada, na mesma célula, pela mesma semente
				assertSame(m, RegraDa4C2.naRegraDeAntes(() -> MalasDa4C2.trocar(m)), "o chunk (" + x0 + ", " + z0 + "): a troca na regra de antes");
				Miudos2C.Miudo t = MalasDa4C2.trocar(m);
				if (t == m) {
					iguais++;
					continue;
				}
				assertTrue(MalasDa4C2.daTroca(m.coisa()), "o chunk (" + x0 + ", " + z0 + "): trocou " + m.coisa());
				assertEquals(List.of(m.x(), m.y(), m.z(), m.rumo(), m.cor()), List.of(t.x(), t.y(), t.z(), t.rumo(), t.cor()),
						"o chunk (" + x0 + ", " + z0 + "): a troca saiu da célula, virou ou mudou a cor");
				assertNotEquals(m.coisa(), t.coisa());
				trocas.merge(t.coisa().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite das malas em %d chunks (as cenas %s): %d malas iguais, as trocas %s%n", chunks.size(),
				porLugar, iguais, trocas);
		assertTrue(trocas.getOrDefault("mala_de_bordo_rachada", 0) > 0 && trocas.getOrDefault("mala_grande_rachada", 0) > 0
				&& trocas.getOrDefault("estojo_de_violao", 0) > 0, "a amostra tem as três trocas: " + trocas);
	}

	// ============================================================================================ a busca do /dd veiculos4c
	/**
	 * As duas coisas da busca (Busca4C2: "mala_rachada" e "estojo_de_violao") se acham a partir da metrópole do Busca4C2Test e são o que o mundo
	 * põe: o miúdo trocado nas malas do chunk dele; fora da RegraDa4C2, nada.
	 */
	@Test
	void aBuscaAchaAsDuasComoOMundoPoe() {
		StringBuilder t = new StringBuilder();
		for (String coisa : new String[] {"mala_rachada", "estojo_de_violao"}) {
			assertEquals(Busca4C2.Alcance.DOS_LUGARES, Busca4C2.alcance(coisa));
			boolean achou = false;
			for (long sal : new long[] {11, 22}) {
				Rodovias r = ComposicoesTest.mundo(sal);
				Povoado m = Busca4C2Test.metropole(r);
				for (int raio : new int[] {4000, 12000, 24000, 48000}) {
					List<Busca4C2.Achado> l = Busca4C2.achados(r, null, coisa, m.x(), m.z(), raio);
					if (l.isEmpty()) {
						continue;
					}
					Busca4C2.Achado a = l.get(0);
					t.append(String.format(Locale.ROOT, "%n  %s: no mundo %d, %d na busca de %d: %s", coisa, sal, l.size(), raio, a.alvo().texto()));
					Miudos2C.Miudo e = a.miudo();
					assertTrue(coisa.equals("estojo_de_violao") ? e.coisa() == Miudos2C.Coisa.ESTOJO_DE_VIOLAO
							: e.coisa() == Miudos2C.Coisa.MALA_DE_BORDO_RACHADA || e.coisa() == Miudos2C.Coisa.MALA_GRANDE_RACHADA, a.alvo().texto());
					for (Busca4C2.Achado b : l.subList(0, Math.min(6, l.size()))) {
						Miudos2C.Miudo f = b.miudo();
						assertTrue(trocadasNoChunk(r, Math.floorDiv(f.x(), 16) * 16, Math.floorDiv(f.z(), 16) * 16).contains(f),
								b.alvo().texto() + ": fora das malas do chunk dele");
					}
					assertTrue(RegraDa4C2.naRegraDeAntes(() -> Busca4C2.achados(r, null, coisa, m.x(), m.z(), raio)).isEmpty(), coisa + " na regra de antes");
					achou = true;
					break;
				}
				if (achou) {
					break;
				}
			}
			assertTrue(achou, "a busca não acha " + coisa + " a até 48.000 blocos das metrópoles dos dois mundos");
		}
		System.out.printf(Locale.ROOT, "[medida] a busca da seção F (Busca4C2):%s%n", t);
	}

	// ============================================================================================ a vitrine
	@Test
	void aVitrineTemOsTresJeitosDeCada() {
		Set<String> vistos = new HashSet<>();
		for (String nome : MalasDa4C2.VITRINE) {
			List<Miudos2C.Miudo> l = MalasDa4C2.vitrine(nome, 100, 64, 200);
			assertEquals(6, l.size(), nome);
			Set<Long> celulas = new HashSet<>();
			for (Miudos2C.Miudo m : l) {
				assertTrue(celulas.add(((long) m.x() << 32) ^ (m.z() & 0xFFFFFFFFL)), nome + ": dois na mesma célula");
				assertTrue(Math.abs(m.x() - 100) <= 3 && Math.abs(m.z() - 200) <= 1 && m.y() == 64, nome + ": fora do lugar");
				vistos.add(m.coisa().name() + "/" + m.forma());
			}
		}
		assertEquals(9, vistos.size(), "os 3 jeitos de cada: " + vistos);
		assertTrue(MalasDa4C2.vitrine("a mesa dobrável e a cadeira de plástico, de pé e tombadas", 100, 64, 200).isEmpty(), "o lugar de outro item");
	}
}
