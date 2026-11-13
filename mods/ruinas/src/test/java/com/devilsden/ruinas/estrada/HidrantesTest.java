package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.BlocosDaRua;
import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.RegraDaParte3;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.estrada.Sinalizacao.Objeto;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS HIDRANTES E OS ORELHÕES (a decoração parte 3, a frente 1R, 18/10/2026: o hidrante_de_coluna e o orelhao, na Sinalizacao.parte3), nas
 * 5 cidades do hash de antes (o mundo 11 no chão de relevo, com tudo): cada peça na calçada da própria rua, longe de qualquer peça de antes e
 * das outras novas (a menos de um bloco, nunca), a concha do orelhão em cima do poste dele (ou, no caído, na calçada da frente), o contrato
 * hidrantesPerto, as chances, a mesma conta duas vezes, e a prova: a lista de antes (os objetos e as reservas dos carros) fica igual, e na
 * regra de antes a parte 3 some. Nenhuma checagem é de tempo.
 */
class HidrantesTest {
	private static Rodovias mundo;
	private static List<Povoado> cidades;

	private static synchronized Rodovias mundo() {
		if (mundo == null) {
			mundo = HashDeAntes.comTudo();
			cidades = HashDeAntes.cidades(mundo);
		}
		return mundo;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	private static List<Trecho> ruas(Rodovias r, Povoado c) {
		return c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
	}

	@Test
	void cadaPecaFicaNaCalcadaLongeDasOutras() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		int hidrantes = 0;
		int orelhoes = 0;
		int prata = 0;
		for (Povoado c : cidades) {
			Sinalizacao s = r.sinalizacao(c);
			List<Trecho> ruas = ruas(r, c);
			Set<Long> antigas = new HashSet<>();
			for (Objeto o : s.objetos()) {
				for (Bloco b : o.blocos()) {
					antigas.add(chave(b.x(), b.z()));
				}
			}
			Map<Long, Objeto> novas = new HashMap<>();
			for (Objeto o : s.parte3()) {
				assertTrue(o.tipo() == Sinalizacao.Tipo.HIDRANTE || o.tipo() == Sinalizacao.Tipo.ORELHAO, "o tipo: " + o.tipo());
				Bloco pe = null;
				for (Bloco b : o.blocos()) {
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							assertFalse(antigas.contains(chave(b.x() + dx, b.z() + dz)), "a peça nova encosta numa de antes: " + o.estado() + " em " + b);
							Objeto outra = novas.get(chave(b.x() + dx, b.z() + dz));
							assertTrue(outra == null || outra == o, "duas peças novas encostadas: " + o.estado() + " e " + (outra == null ? "" : outra.estado()));
						}
					}
					Leito l = Leito.em(ruas, b.x(), b.z());
					assertTrue(l != null && l.faixa() == Leito.Faixa.CALCADA, "fora da calçada: " + o.estado() + " em " + b);
					if (b.coisa() == Coisa.HIDRANTE || b.coisa() == Coisa.ORELHAO && !b.marca()) {
						pe = b;
					}
				}
				for (Bloco b : o.blocos()) {
					novas.put(chave(b.x(), b.z()), o);
				}
				if (o.tipo() == Sinalizacao.Tipo.HIDRANTE) {
					hidrantes++;
					prata += pe.marca() ? 1 : 0;
					assertTrue(pe.ferrugem() >= 1 && pe.ferrugem() <= 3);
					conta.merge("hidrante " + o.estado().split(", ")[0], 1, Integer::sum);
				} else {
					orelhoes++;
					conta.merge("orelhão " + o.estado().split(", ")[0], 1, Integer::sum);
					// a concha: em cima do poste (o mesmo x e z, um acima) ou, no caído, na coluna da frente (o rumo), no chão
					for (Bloco b : o.blocos()) {
						if (b.coisa() != Coisa.ORELHAO || !b.marca()) {
							continue;
						}
						boolean caido = b.estado() % 8 == BlocosDaRua.ORELHAO_CAIDO;
						boolean achou = false;
						for (Bloco q : o.blocos()) {
							if (q.coisa() == Coisa.ORELHAO && !q.marca()) {
								int[] f = Sinalizacao.passo(q.rumo());
								achou |= caido ? q.x() + f[0] == b.x() && q.z() + f[1] == b.z() : q.x() == b.x() && q.z() == b.z() && q.y() + 1 == b.y();
							}
						}
						assertTrue(achou, "a concha sem o poste dela: " + o.estado());
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] nas 5 cidades do hash de antes: %d hidrantes (%d prata) e %d orelhões; %s%n", hidrantes, prata, orelhoes,
				conta);
		assertTrue(hidrantes >= 40, "hidrantes: " + hidrantes);
		assertTrue(orelhoes >= 8, "orelhões: " + orelhoes);
		assertTrue(conta.getOrDefault("hidrante inteiro", 0) > conta.getOrDefault("hidrante arrancado", 0), "o inteiro é o mais comum");
	}

	@Test
	void hidrantesPertoDevolveOsDoRetangulo() {
		Rodovias r = mundo();
		Povoado m = cidades.get(0);
		List<Sinalizacao.Hidrante> todos = r.sinalizacao(m).hidrantes();
		assertFalse(todos.isEmpty());
		int conferidos = 0;
		for (Sinalizacao.Hidrante h : todos.subList(0, Math.min(10, todos.size()))) {
			List<Sinalizacao.Hidrante> perto = Sinalizacao.hidrantesPerto(r, h.x() - 8, h.z() - 8, h.x() + 8, h.z() + 8);
			assertTrue(perto.contains(h), "o hidrante não veio: " + h);
			for (Sinalizacao.Hidrante q : perto) {
				assertTrue(Math.abs(q.x() - h.x()) <= 8 && Math.abs(q.z() - h.z()) <= 8, "fora do retângulo: " + q);
			}
			conferidos++;
		}
		assertTrue(conferidos > 0);
	}

	@Test
	void aMesmaCidadeDaAMesmaRuaEARegraDeAntesNaoTemAParte3() {
		Rodovias a = HashDeAntes.comTudo();
		Rodovias b = HashDeAntes.comTudo();
		List<Povoado> cs = HashDeAntes.cidades(a);
		// a prova: na regra de antes (um mundo novo, as plantas pedidas lá dentro), nenhuma peça nova; nas metrópoles, a mesma lista de antes e
		// as mesmas reservas dos carros (nas vilas a lista de antes muda com a vocação: o bicicletário segue a escola e o mercado)
		Rodovias velha = HashDeAntes.comTudo();
		List<Sinalizacao> antes = RegraDaParte3.naRegraDeAntes(() -> {
			List<Sinalizacao> l = new ArrayList<>();
			for (Povoado c : cs) {
				l.add(velha.sinalizacao(c));
			}
			return l;
		});
		for (int k = 0; k < cs.size(); k++) {
			Povoado c = cs.get(k);
			// a prova da 1R é com a 2R desligada (a 2R muda as reservas de propósito: os poços; a prova dela é o Rua2RTest)
			Sinalizacao sa = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> a.sinalizacao(c));
			Sinalizacao sb = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> b.sinalizacao(c));
			assertEquals(HashDeAntes.hash(sa.parte3()), HashDeAntes.hash(sb.parte3()), "a parte 3 mudou de uma conta para a outra: " + c);
			Sinalizacao sv = antes.get(k);
			assertTrue(sv.parte3().isEmpty(), "a regra de antes com a parte 3");
			if (c.tipo() == Povoados.Tipo.METROPOLE) {
				assertEquals(HashDeAntes.daSinalizacao(sv), HashDeAntes.daSinalizacao(sa), "a lista de antes mudou com a parte 3: " + c);
				for (Trecho t : ruas(a, c)) {
					assertEquals(HashDeAntes.hash(sv.reservas(t)), HashDeAntes.hash(sa.reservas(t)), "as reservas dos carros mudaram: " + c);
				}
			}
		}
		List<Objeto> todas = new ArrayList<>();
		for (Povoado c : cs) {
			todas.addAll(a.sinalizacao(c).parte3());
		}
		System.out.printf(Locale.ROOT, "[medida] a rua da parte 3: %d peças nas 5 cidades, iguais nas duas contas; na regra de antes, nenhuma%n", todas.size());
	}

	/**
	 * AS DIGITAIS DA PARTE 3 (18/10/2026): no mundo do hash de antes (o mundo 11 no relevo, sem o M4A3 e sem o comércio) COM a parte 3, a
	 * rua nova das 5 cidades, a sinalização das 2 vilas e os 300 desenhos; sem ela (o HashDeAntes.mundo, semParte3), os números de antes
	 * (o QuedaNaMetropoleTest). Mudou de propósito: o número novo vai aqui, com o porquê. Tiradas na frente 1R (18/10/2026): a rua, 903 peças;
	 * a vila 1 mudou com a vocação (era 0x79BB2D49F915F6F4L: o bicicletário segue a escola e o mercado) e a vila 2 ficou igual (o mesmo
	 * 0x19D443350724E72AL de antes); os 300 desenhos mudaram com os prédios das 2 vilas (eram 0x9F01D62F0D71431DL). A prova do limite das três:
	 * o comAVocacaoSoMudaOKit do PlantaDaVilaTest e o aMesmaCidadeDaAMesmaRuaEARegraDeAntesNaoTemAParte3 daqui.
	 */
	static final long DIGITAL_DA_RUA_3 = 0xE9F574A7AC45443CL;
	static final long[] DIGITAL_DAS_VILAS_COM_A_PARTE_3 = {0xB485EB0B5C252E75L, 0x19D443350724E72AL};
	static final long DIGITAL_DOS_DESENHOS_COM_A_PARTE_3 = 0xAD06E745770A6869L;
	/**
	 * Os 300 desenhos com a 2R (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026; ◆): o poste de descida e a sirene da torre do quartel e
	 * as paredes de cima da delegacia; na regra de antes da 2R, o DIGITAL_DOS_DESENHOS_COM_A_PARTE_3 exato.
	 */
	static final long DIGITAL_DOS_DESENHOS_COM_A_2R = 0x34716787CA8750F1L;

	@Test
	void asDigitaisDaParte3() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		Rodovias r = new Rodovias(HashDeAntes.povoados(HashDeAntes.MUNDO), RelevoDeMentira::chao, HashDeAntes.vulcoes(HashDeAntes.MUNDO),
				(x, z) -> HashDeAntes.PESOS).semComercio().semM4A3();
		List<Povoado> cs = HashDeAntes.cidades(r);
		List<Objeto> rua = new ArrayList<>();
		for (Povoado c : cs) {
			rua.addAll(r.sinalizacao(c).parte3());
		}
		long daRua = HashDeAntes.hash(rua);
		long[] vilas = {HashDeAntes.daSinalizacao(r.sinalizacao(cs.get(3))), HashDeAntes.daSinalizacao(r.sinalizacao(cs.get(4)))};
		// na regra de antes da 3R (31/10/2026: o andaime, o tapume e o coreto; com ela, o DIGITAL_DOS_DESENHOS_COM_A_3R do Frente3RTest)
		// e na regra de antes da varanda larga da 3D (05/11/2026: a casa muda de propósito; o Varandas3DTest)
		long desenhos = HashDeAntes.hash(com.devilsden.ruinas.cidade.Varandas3D.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(
				() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> HashDeAntes.desenhos(r, cs)))));
		long desenhos2R = HashDeAntes.hash(com.devilsden.ruinas.cidade.Varandas3D.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> HashDeAntes.desenhos(r, cs))));
		System.out.printf(Locale.ROOT, "[medida] as digitais da parte 3: a rua 0x%016XL (%d peças), as vilas 0x%016XL e 0x%016XL, os 300 desenhos 0x%016XL%n",
				daRua, rua.size(), vilas[0], vilas[1], desenhos);
		assertEquals(DIGITAL_DA_RUA_3, daRua, "a rua da parte 3 mudou");
		assertEquals(DIGITAL_DAS_VILAS_COM_A_PARTE_3[0], vilas[0], "a sinalização da vila 1 mudou");
		assertEquals(DIGITAL_DAS_VILAS_COM_A_PARTE_3[1], vilas[1], "a sinalização da vila 2 mudou");
		assertEquals(DIGITAL_DOS_DESENHOS_COM_A_PARTE_3, desenhos, "os 300 desenhos mudaram");
		System.out.printf(Locale.ROOT, "[medida] os 300 desenhos com a 2R: 0x%016XL%n", desenhos2R);
		assertEquals(DIGITAL_DOS_DESENHOS_COM_A_2R, desenhos2R, "os 300 desenhos com a 2R mudaram");
			return null;
		});
	}

	/**
	 * O CUSTO DA RUA DA PARTE 3 (só impresso: nenhum teste novo afirma tempo): a sinalização das 3 metrópoles do hash de antes, a conta
	 * fria, com e sem a parte 3 (a mesma planta, pedida antes; a CPU da thread).
	 */
	@Test
	void oCustoDaParte3() {
		java.lang.management.ThreadMXBean mx = java.lang.management.ManagementFactory.getThreadMXBean();
		Rodovias r = HashDeAntes.comTudo();
		List<Povoado> cs = HashDeAntes.cidades(r);
		double com = 0;
		double sem = 0;
		for (int volta = 0; volta < 3; volta++) {
			for (int k = 0; k < 3; k++) {
				com.devilsden.ruinas.cidade.PlantaDaMetropole pl = r.plantaDaMetropole(cs.get(k));
				List<Trecho> perto = r.rodoviasDaCidade(cs.get(k));
				long t0 = mx.getCurrentThreadCpuTime();
				RegraDaParte3.naRegraDeAntes(() -> Sinalizacao.daMetropole(pl, r.povoados(), r.greide(), r.desgaste(), perto));
				long t1 = mx.getCurrentThreadCpuTime();
				Sinalizacao.daMetropole(pl, r.povoados(), r.greide(), r.desgaste(), perto);
				long t2 = mx.getCurrentThreadCpuTime();
				if (volta > 0) {
					sem += (t1 - t0) / 1e6;
					com += (t2 - t1) / 1e6;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o custo da rua da parte 3: a sinalização das 3 metrópoles, %.1f ms de CPU sem e %.1f com (cada uma, a média de 2 voltas)%n",
				sem / 6, com / 6);
	}
}
