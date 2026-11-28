package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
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
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O PATINETE ENCOSTADO (PatinetesEncostados, a 2ª parte da frente 4C, a seção E, 13/11/2026): nas metrópoles dos mundos de teste
 * (ComposicoesTest.mundo 11 e 22), os patinetes da calçada (NaCalcada.daParte3) que têm uma coisa de pé ao lado (o poste de luz, a lixeira) e os
 * que viraram o encostado: a mesma semente e a mesma pintura (a troca no lugar), de pé inclinado de 6 a 10 graus PARA a coisa, a manopla a VAO da
 * face dela, na altura da face, ao longo dela; o bloco do meio fora da coluna da coisa; as colunas na calçada da rua; nada encostado nos de antes;
 * o raro fica raro (até 60% dos que têm a coisa ao lado); um zero na medida é defeito. A PROVA da troca, chunk a chunk (a lista do Estacionar na
 * regra de antes e na de hoje: só o patinete de antes sai e o encostado entra); a busca do /dd acha o que o mundo põe; a vitrine. Os números vão
 * no [medida] (o -i do gradle).
 */
class PatinetesEncostadosTest {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	/** A coisa de pé da rua 't' na coluna (bx, bz). */
	private static PatinetesEncostados.CoisaDePe coisa(Rodovias r, Trecho t, int bx, int bz) {
		for (PatinetesEncostados.CoisaDePe k : PatinetesEncostados.coisasDaRua(r, t, PatinetesEncostados.bairro(r, t))) {
			if (k.bx() == bx && k.bz() == bz) {
				return k;
			}
		}
		return null;
	}

	/** Do patinete para a coisa (a conta do encostarNa): {nx, nz}. */
	private static double[] paraACoisa(Trecho t, PatinetesEncostados.CoisaDePe k) {
		double[] dir = Povoados.direcaoNaEstacao(t, Math.max(0, Math.min(t.comprimento(), k.estacao())));
		int dentro = k.a() > (t.via().meiaPista + t.via().borda) / 2 ? 1 : -1;
		return new double[] {-dir[1] * k.lado() * dentro, dir[0] * k.lado() * dentro};
	}

	@Test
	void osEncostadosNoMundo() {
		Map<String, Integer> n = new TreeMap<>();
		List<String> exemplos = new ArrayList<>();
		double maiorPasso = 0;
		double somaPasso = 0;
		double km = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> vistos = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				PlantaDaMetropole planta = r.plantaDaMetropole(m);
				for (Trecho t : planta.ruas()) {
					if (!vistos.add(t.semente())) {
						continue;
					}
					km += t.comprimento() / 1000.0;
					List<Carro> patinetes = new ArrayList<>();
					for (Carro c : NaCalcada.daParte3(r, t)) {
						if (c.tipo() == TipoDeCarro.PATINETE) {
							patinetes.add(c);
						}
					}
					n.merge("patinetes", patinetes.size(), Integer::sum);
					if (patinetes.isEmpty()) {
						continue;
					}
					NaCalcada.Bairro b = PatinetesEncostados.bairro(r, t);
					if (b == null) {
						n.merge(planta.queda() != null ? "patinetes_na_metropole_da_queda" : "patinetes_em_rua_diagonal", patinetes.size(), Integer::sum);
						assertTrue(PatinetesEncostados.daRua(r, t).isEmpty(), "encostado na rua sem a conta (a queda, a diagonal)");
						continue;
					}
					// os que têm a coisa ao lado (sem o sorteio), e a coisa mais perto em cada distância (a medida do ALCANCE)
					List<PatinetesEncostados.CoisaDePe> coisas = PatinetesEncostados.coisasDaRua(r, t, b);
					for (Carro p : patinetes) {
						Povoados.Posicao pp = Povoados.posicao(t, p.x(), p.z());
						int lado = pp.lado() >= 0 ? 1 : -1;
						for (PatinetesEncostados.Coisa tipo : PatinetesEncostados.Coisa.values()) {
							double perto = Double.MAX_VALUE;
							for (PatinetesEncostados.CoisaDePe k : coisas) {
								if (k.coisa() == tipo && k.lado() == lado) {
									perto = Math.min(perto, Math.abs(k.estacao() - pp.estacao()));
								}
							}
							for (double d : new double[] {2, 3, 4, 5}) {
								if (perto <= d) {
									n.merge(String.format(Locale.ROOT, "perto_%s_ate_%.0f", tipo.name().toLowerCase(Locale.ROOT), d), 1, Integer::sum);
								}
							}
						}
						List<PatinetesEncostados.CoisaDePe> junto = PatinetesEncostados.juntoDe(r, t, p);
						if (!junto.isEmpty()) {
							n.merge("com_a_coisa_ao_lado", 1, Integer::sum);
						}
						for (PatinetesEncostados.Coisa tipo : PatinetesEncostados.Coisa.values()) {
							if (junto.stream().anyMatch(k -> k.coisa() == tipo)) {
								n.merge("com_" + tipo.name().toLowerCase(Locale.ROOT) + "_ao_lado", 1, Integer::sum);
							}
						}
					}
					// os encostados
					List<PatinetesEncostados.Item> itens = PatinetesEncostados.daRua(r, t);
					List<Carro> antes = Pecas4C2.outrosDaCalcada(r, t);
					for (PatinetesEncostados.Item it : itens) {
						Carro p = it.antes();
						Carro e = it.encostado();
						String doQue = "o encostado " + e;
						assertTrue(patinetes.contains(p), "o de antes não é um patinete da calçada");
						assertTrue(PatinetesEncostados.encostado(e), doQue + ": sem o apoio");
						assertFalse(PatinetesEncostados.encostado(p), "o de antes já encostado");
						// a troca no lugar: a mesma semente e o mesmo patinete
						assertEquals(p.semente(), e.semente(), doQue + ": outra semente");
						assertEquals(p.cor(), e.cor(), doQue + ": outra pintura");
						assertEquals(p.extras(), e.extras(), doQue + ": outra bateria");
						assertEquals(p.ferrugem(), e.ferrugem(), doQue + ": outra ferrugem");
						assertEquals(p.vidro(), e.vidro(), doQue + ": outro visor");
						assertEquals(0, e.inclinacao(), 1e-9, doQue + ": a arfagem");
						assertTrue(e.rolagem() >= PatinetesEncostados.INCLINACAO_MINIMA - 1e-6 && e.rolagem() <= PatinetesEncostados.INCLINACAO_MAXIMA + 1e-6,
								doQue + ": a inclinação " + e.rolagem());
						double passo = Math.hypot(e.x() - p.x(), e.z() - p.z());
						assertTrue(passo <= PatinetesEncostados.ALCANCE + 1.5, doQue + ": longe do lugar dele (" + passo + ")");
						maiorPasso = Math.max(maiorPasso, passo);
						somaPasso += passo;
						// a coisa: a face, a altura, ao longo
						PatinetesEncostados.CoisaDePe k = coisa(r, t, it.bx(), it.bz());
						assertNotNull(k, doQue + ": sem a coisa na coluna dela");
						assertEquals(it.coisa(), k.coisa(), doQue);
						double[] nn = paraACoisa(t, k);
						double face = (k.bx() + 0.5) * nn[0] + (k.bz() + 0.5) * nn[1] - k.protrusao();
						double[] mao = PatinetesEncostados.manopla(e, nn[0], nn[1]);
						assertEquals(face - PatinetesEncostados.VAO, mao[0], 1e-6, doQue + ": a manopla não encosta na face");
						assertTrue(mao[1] >= k.pe() + k.baixo() - 1e-9 && mao[2] <= k.pe() + k.alto() + 1e-9, doQue + ": a manopla fora da altura da face");
						// o alto do patinete vai para a coisa (a inclinação é para ela): o pé dele fica mais longe da face que a manopla
						double pe = (e.x()) * nn[0] + (e.z()) * nn[1];
						assertTrue(pe < mao[0] - 0.1, doQue + ": inclinado para o outro lado");
						// o bloco do meio fora da coluna da coisa, com a célula, acima da laje
						assertFalse(e.mestreX() == k.bx() && e.mestreZ() == k.bz(), doQue + ": o bloco do meio na coluna da coisa");
						assertTrue(Pegada.temMeio(e), doQue + ": sem o bloco do meio");
						// as colunas (menos a da coisa) na calçada desta rua
						for (Pegada.Celula cel : Pegada.celulas(e)) {
							if (cel.x() == k.bx() && cel.z() == k.bz()) {
								n.merge("com_pedaco_na_coluna_da_coisa", 1, Integer::sum);
								continue;
							}
							Leito le = Leito.em(b.vizinhas(t), cel.x(), cel.z());
							assertTrue(le != null && le.rua().semente() == t.semente() && le.faixa() == Leito.Faixa.CALCADA, doQue + ": uma coluna fora da calçada");
						}
						// o chão: o topo da calçada (ou 0,07 acima: o bloco do meio acima da laje, como os do NaCalcada)
						double topo = Leito.topoDaCalcada(r.desgaste(), e.mestreX(), e.mestreZ(), r.greide().altura(t, Math.max(0, Math.min(t.comprimento(),
								Povoados.posicao(t, e.mestreX() + 0.5, e.mestreZ() + 0.5).estacao()))));
						double sobe = e.chao() - topo;
						assertTrue(Math.abs(sobe) < 1e-9 || Math.abs(sobe - 0.07) < 1e-9, doQue + ": fora do chão (" + sobe + ")");
						n.merge(Math.abs(sobe) < 1e-9 ? "roda_no_chao" : "roda_um_px_acima", 1, Integer::sum);
						// ninguém de antes encostado
						List<Carro> outros = new ArrayList<>(antes);
						outros.remove(p);
						for (PatinetesEncostados.Item o : itens) {
							if (o != it) {
								outros.remove(o.antes());
								outros.add(o.encostado());
							}
						}
						assertFalse(NaFrente.encostaEmAlgum(e, outros), doQue + ": encosta num de antes");
						n.merge("encostado_" + (k.coisa() == PatinetesEncostados.Coisa.POSTE ? "no_poste" : "na_lixeira"), 1, Integer::sum);
						if (k.coisa() == PatinetesEncostados.Coisa.LIXEIRA) {
							n.merge("na_lixeira_modelo_" + k.modelo(), 1, Integer::sum);
						}
						n.merge(String.format(Locale.ROOT, "inclinacao_%d", (int) Math.floor(e.rolagem())), 1, Integer::sum);
						n.merge(p.apoio() == Postura.Apoio.DESCANSO ? "era_de_pe" : "era_deitado", 1, Integer::sum);
						if (exemplos.size() < 6) {
							exemplos.add(String.format(Locale.ROOT, "%s (%d, %d) era (%.2f, %.2f) %.1f graus, ficou (%.2f, %.2f, %.2f) %.1f graus, rumo %.1f", k.coisa(),
									k.bx(), k.bz(), p.x(), p.z(), p.rolagem(), e.x(), e.chao(), e.z(), e.rolagem(), e.rumo()));
						}
					}
				}
			}
		}
		int encostados = n.getOrDefault("encostado_no_poste", 0) + n.getOrDefault("encostado_na_lixeira", 0);
		System.out.printf(Locale.ROOT, "[medida] os patinetes encostados (%.0f km de rua de metrópole): %s; %d encostados, %.2f por 10 km; o passo maior %.2f, "
				+ "o médio %.2f%n", km, n, encostados, encostados / (km / 10), maiorPasso, somaPasso / Math.max(1, encostados));
		System.out.printf(Locale.ROOT, "[medida] os encostados (exemplos): %s%n", exemplos);
		for (String c : new String[] {"encostado_no_poste", "encostado_na_lixeira", "com_poste_ao_lado", "com_lixeira_ao_lado"}) {
			assertTrue(n.getOrDefault(c, 0) > 0, "nenhum " + c);
		}
		// o raro fica raro: até 60% dos que têm a coisa ao lado
		assertTrue(encostados <= 0.6 * n.get("com_a_coisa_ao_lado"), "o encostado em mais de 60% dos que têm a coisa ao lado: " + n);
	}

	/**
	 * A PROVA DA TROCA NO LUGAR, chunk a chunk: em cada chunk que tem o bloco do meio de um encostado ou do patinete de antes dele, a lista do
	 * Estacionar (sem o filtro da coleta, a das provas) na regra de antes da 2ª parte e na de hoje: a de hoje é a de antes com o patinete trocado
	 * pelo encostado (a mesma semente, no mesmo lugar da lista), e o resto igual; os outros cortes da 2ª parte no chunk (as estações, as pilhas, o
	 * articulado...) entram como na prova do Frente4C2Test, e ficam de fora daqui.
	 */
	@Test
	void aTrocaNoLugarChunkAChunk() {
		Map<String, Integer> n = new TreeMap<>();
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> chunks = new LinkedHashSet<>();
			Map<Long, PatinetesEncostados.Item> porSemente = new HashMap<>();
			Set<Long> vistos = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (Trecho t : r.plantaDaMetropole(m).ruas()) {
					if (!vistos.add(t.semente())) {
						continue;
					}
					for (PatinetesEncostados.Item it : PatinetesEncostados.daRua(r, t)) {
						porSemente.put(it.antes().semente(), it);
						for (Carro c : new Carro[] {it.antes(), it.encostado()}) {
							chunks.add(((long) (c.mestreX() >> 4) << 32) ^ ((c.mestreZ() >> 4) & 0xFFFFFFFFL));
						}
					}
				}
			}
			for (long k : chunks) {
				final int cx = (int) (k >> 32) * 16;
				final int cz = (int) k * 16;
				QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15);
				List<Carro> antes = RegraDa4C2.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false)).carros();
				// a F6 da rota nova (28/11/2026) fica de fora: as variações do articulado e os carros que elas tiram têm a prova delas (ArticuladosTest)
				List<Carro> hoje = RegraDaF6.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false)).carros();
				n.merge("chunks", 1, Integer::sum);
				// cada patinete de antes que virou o encostado: no mesmo índice de hoje está o encostado dele (a troca no lugar da lista)
				for (Carro a : antes) {
					PatinetesEncostados.Item it = porSemente.get(a.semente());
					if (it == null || !it.antes().equals(a)) {
						continue;
					}
					assertFalse(hoje.contains(a), "o chunk (" + cx + ", " + cz + "): o de antes ficou com o encostado");
					assertTrue(hoje.contains(it.encostado()), "o chunk (" + cx + ", " + cz + "): o encostado não entrou no lugar do de antes");
					n.merge("trocas", 1, Integer::sum);
				}
				// nenhum encostado sem o de antes no chunk, e nenhum patinete de antes sumido sem o encostado
				for (Carro h : hoje) {
					if (PatinetesEncostados.encostado(h)) {
						PatinetesEncostados.Item it = porSemente.get(h.semente());
						assertNotNull(it, "o chunk (" + cx + ", " + cz + "): um encostado sem a conta");
						assertEquals(it.encostado(), h, "o chunk (" + cx + ", " + cz + "): outro encostado");
						assertTrue(antes.contains(it.antes()), "o chunk (" + cx + ", " + cz + "): o encostado entrou sem o de antes na lista");
					}
				}
				// o resto: tudo de antes que não é patinete trocado está hoje (os outros cortes da 2ª parte só somam ou trocam os deles)
				for (Carro a : antes) {
					PatinetesEncostados.Item it = porSemente.get(a.semente());
					if (a.tipo() == TipoDeCarro.PATINETE && it != null && it.antes().equals(a)) {
						continue;
					}
					if (a.tipo() == TipoDeCarro.PATINETE) {
						assertTrue(hoje.contains(a), "o chunk (" + cx + ", " + cz + "): um patinete de antes sumiu sem virar o encostado");
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a troca no lugar do patinete encostado, chunk a chunk: %s%n", n);
		assertTrue(n.getOrDefault("trocas", 0) > 0, "nenhuma troca na prova");
	}

	/** A busca do /dd (Busca4C2) acha o encostado a partir da metrópole do mundo 11 (ou do 22) e o alvo é o da lista do chunk do meio dele. */
	@Test
	void aBuscaAchaOQueOMundoPoe() {
		String coisa = "patinete_encostado";
		assertTrue(Busca4C2.COISAS.contains(coisa), "a busca sem " + coisa);
		assertEquals(Busca4C2.Alcance.DA_CIDADE, Busca4C2.alcance(coisa));
		String achado = null;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Povoado m = Busca4C2Test.metropole(r);
			List<Busca4C2.Achado> l = List.of();
			for (int raio : Busca4C2Test.BUSCAS) {
				l = Busca4C2.achados(r, null, coisa, m.x(), m.z(), raio);
				if (!l.isEmpty()) {
					break;
				}
			}
			if (l.isEmpty()) {
				continue;
			}
			Carro c = l.get(0).carro();
			assertTrue(PatinetesEncostados.encostado(c), "a busca achou um patinete que não está encostado");
			int x0 = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
			int z0 = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
			QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, x0, z0, x0 + 15, z0 + 15);
			assertTrue(Estacionar.veiculosDoChunk(r, x0, z0, q, false).carros().contains(c), "o encostado fora da lista do chunk dele: " + l.get(0).alvo().texto());
			assertTrue(Estacionar.veiculosDoChunk(r, x0, z0, q).carros().contains(c), "o encostado sai no filtro da coleta: " + l.get(0).alvo().texto());
			assertTrue(RegraDa4C2.naRegraDeAntes(() -> Busca4C2.achar(r, null, coisa, m.x(), m.z(), 24000)).isEmpty(), "a busca na regra de antes");
			achado = String.format(Locale.ROOT, "no mundo %d, %d na busca, o 1º a %.0f blocos da metrópole: %s", sal, l.size(),
					Math.hypot(c.x() - m.x(), c.z() - m.z()), l.get(0).alvo().texto());
			break;
		}
		System.out.printf(Locale.ROOT, "[medida] a busca do patinete encostado: %s%n", achado);
		assertNotNull(achado, "a busca não acha o encostado a até 24.000 blocos nos dois mundos");
	}

	/** A vitrine: o encostado no poste de mentira e na lixeira de grade, a manopla a VAO da face, o meio fora da coluna da coisa, inclinado para ela. */
	@Test
	void aVitrine() {
		List<PatinetesEncostados.NaVitrine> l = PatinetesEncostados.vitrine(-2320 + 0.5, 28, -4633 + 0.5, 150, 90);
		assertEquals(2, l.size());
		double[] protrusao = {2 / 16.0, 4.3 / 16};
		for (int i = 0; i < l.size(); i++) {
			Carro c = l.get(i).carro();
			assertTrue(PatinetesEncostados.encostado(c), l.get(i).cena());
			int bx = (int) Math.floor(-2320 + 0.5 + i * 28) + 1;
			int bz = (int) Math.floor(-4633 + 0.5);
			double[] mao = PatinetesEncostados.manopla(c, 1, 0);
			assertEquals(bx + 0.5 - protrusao[i] - PatinetesEncostados.VAO, mao[0], 1e-6, l.get(i).cena() + ": a manopla não encosta");
			assertNotEquals(bx, c.mestreX(), l.get(i).cena() + ": o bloco do meio na coluna da coisa");
			assertTrue(c.x() < mao[0] - 0.1, l.get(i).cena() + ": inclinado para o outro lado");
			assertTrue(Pegada.temMeio(c), l.get(i).cena() + ": sem o bloco do meio");
			assertTrue(Math.abs(c.z() - (bz + 0.5)) < 0.6, l.get(i).cena() + ": fora do lugar");
		}
	}
}
