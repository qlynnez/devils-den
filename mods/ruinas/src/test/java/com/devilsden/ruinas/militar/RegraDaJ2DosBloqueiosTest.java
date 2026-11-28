package com.devilsden.ruinas.militar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A REGRA DA J2 DOS BLOQUEIOS MILITARES (28/11/2026; BasesDoMundo.nasce): no MAPA DO JOGO (os povoados 30% maiores na área, o
 * Povoados.doJogo), nos mundos 11 e 22 inteiros: (1) a regra é a especificação, o guloso pela ordem fixa sobre TODAS as vistas de duas
 * rodovias seguidas (a conta global, feita aqui à parte, dá os mesmos nascidos que a conta local e guardada do BasesDoMundo); (2) nenhuma
 * vista de duas rodovias seguidas fica com 3 bloqueios a até 512; (3) todos os leitores concordam (o bloqueios, a planta, o
 * bloqueiosPerto e as reservas não têm o que não nasce, e têm o que nasce); (4) a mesma resposta em outra ordem (um mundo novo, perguntado
 * de trás para a frente). E no MAPA DE ANTES ela não intervém: todo bloqueio nasce, e o guloso daqui diz quantos ela tiraria lá.
 */
class RegraDaJ2DosBloqueiosTest {
	static final int LADO = 98304;
	static final double[] PESOS = {25, 25, 25, 25};

	static Rodovias mundo(long sal, boolean doJogo) {
		Povoados p = doJogo ? Povoados.doJogo(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z))
				: new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
		return new Rodovias(p, RelevoDeMentira::chao, MundoDaBase.vulcoes(sal), (x, z) -> PESOS, false);
	}

	/** Todos os bloqueios crus (as entradas e os acessos das bases, antes da regra) das metrópoles das células de -1 a 16. */
	static List<BloqueiosMilitares.Bloqueio> crus(BasesDoMundo mundo) {
		int m = Povoados.CELULA_METROPOLE;
		return mundo.crusPerto(-m, -m, LADO + m, LADO + m, 0);
	}

	/** As rodovias da regra que saem do nó. */
	static List<Trecho> saidas(Povoados pv, Povoado no) {
		List<Trecho> l = new ArrayList<>();
		for (Trecho t : pv.trechosPerto(no.x() - 2, no.z() - 2, no.x() + 2, no.z() + 2, 0)) {
			if (BasesDoMundo.rodoviaDaRegra(t) && (t.a().equals(no) || t.b().equals(no))) {
				l.add(t);
			}
		}
		return l;
	}

	/**
	 * A ESPECIFICAÇÃO, à parte: os bloqueios na ordem fixa; cada um nasce se nenhuma vista de duas rodovias seguidas onde ele fica já tem 2
	 * nascidos de antes dele. As vistas: de cada rodovia com algum bloqueio a até 512, as duas pontas e cada rodovia que sai dali.
	 */
	static Set<String> guloso(List<BloqueiosMilitares.Bloqueio> crus, Povoados pv) {
		List<BloqueiosMilitares.Bloqueio> ordem = new ArrayList<>(crus);
		ordem.sort((a, b) -> BasesDoMundo.antes(a, b) ? -1 : BasesDoMundo.antes(b, a) ? 1 : 0);
		Map<Long, Set<Integer>> aVista = new TreeMap<>();
		Map<Long, Trecho> trechos = new TreeMap<>();
		for (int i = 0; i < ordem.size(); i++) {
			int[] c = ordem.get(i).caixa();
			for (Trecho t : pv.trechosPerto(c[0], c[1], c[2], c[3], BasesDoMundo.VISTA_DA_REGRA + 8)) {
				if (BasesDoMundo.rodoviaDaRegra(t) && BasesDoMundo.distancia(c, t) <= BasesDoMundo.VISTA_DA_REGRA) {
					aVista.computeIfAbsent(t.semente(), k -> new TreeSet<>()).add(i);
					trechos.put(t.semente(), t);
				}
			}
		}
		List<Set<Integer>> vistas = new ArrayList<>();
		for (Trecho t : trechos.values()) {
			for (Povoado no : new Povoado[] {t.a(), t.b()}) {
				for (Trecho u : saidas(pv, no)) {
					Set<Integer> v = new TreeSet<>(aVista.get(t.semente()));
					v.addAll(aVista.getOrDefault(u.semente(), Set.of()));
					vistas.add(v);
				}
			}
		}
		boolean[] nasce = new boolean[ordem.size()];
		for (int i = 0; i < ordem.size(); i++) {
			nasce[i] = true;
			for (Set<Integer> v : vistas) {
				if (!v.contains(i)) {
					continue;
				}
				int antes = 0;
				for (int j : v) {
					antes += j < i && nasce[j] ? 1 : 0;
				}
				if (antes >= BasesDoMundo.NA_VISTA) {
					nasce[i] = false;
					break;
				}
			}
		}
		Set<String> s = new TreeSet<>();
		for (int i = 0; i < ordem.size(); i++) {
			if (nasce[i]) {
				s.add(BasesDoMundo.chave(ordem.get(i)));
			}
		}
		return s;
	}

	/** Os nascidos a até 512 da rodovia (guardados pela semente dela). */
	static Set<String> nascidosAVista(Map<Long, Set<String>> guardados, Trecho t, Map<String, BloqueiosMilitares.Bloqueio> nascidos) {
		return guardados.computeIfAbsent(t.semente(), k -> {
			Set<String> s = new TreeSet<>();
			for (Map.Entry<String, BloqueiosMilitares.Bloqueio> e : nascidos.entrySet()) {
				if (BasesDoMundo.distancia(e.getValue().caixa(), t) <= BasesDoMundo.VISTA_DA_REGRA) {
					s.add(e.getKey());
				}
			}
			return s;
		});
	}

	/** O bloqueio está no miolo do mundo (longe da borda da coleta: a conta local pode olhar para fora dela)? */
	static boolean noMiolo(BloqueiosMilitares.Bloqueio b) {
		int m = Povoados.CELULA_METROPOLE;
		return b.x() >= m && b.x() <= LADO - m && b.z() >= m && b.z() <= LADO - m;
	}

	@Test
	void noMapaDoJogoOTerceiroNaoNasce() {
		int[] tirados = new int[2];
		int[] crusDe = new int[2];
		int vistas = 0;
		int maior = 0;
		for (long sal : BasesTest.SAIS) {
			Rodovias r = mundo(sal, true);
			BasesDoMundo mundo = BasesDoMundo.de(r);
			Povoados pv = r.povoados();
			List<BloqueiosMilitares.Bloqueio> crus = crus(mundo);
			Set<String> especificacao = guloso(crus, pv);
			Map<String, BloqueiosMilitares.Bloqueio> nascidos = new TreeMap<>();
			for (BloqueiosMilitares.Bloqueio b : crus) {
				boolean nasce = mundo.nasce(b);
				if (noMiolo(b)) {
					assertEquals(especificacao.contains(BasesDoMundo.chave(b)), nasce, () -> "a conta local contra a especificação: " + BasesDoMundo.chave(b));
				}
				if (nasce) {
					nascidos.put(BasesDoMundo.chave(b), b);
				}
				if (b.x() >= 0 && b.x() < LADO && b.z() >= 0 && b.z() < LADO) {
					int k = b.onde().equals("base") ? 1 : 0;
					crusDe[k]++;
					tirados[k] += nasce ? 0 : 1;
				}
			}
			// (2) nenhuma vista de duas rodovias seguidas com 3 nascidos a até 512, nos nós do miolo
			Map<Long, Set<String>> aVista = new TreeMap<>();
			for (int cx = 3; cx < LADO / Povoados.CELULA_VILA - 3; cx++) {
				for (int cz = 3; cz < LADO / Povoados.CELULA_VILA - 3; cz++) {
					Povoado no = pv.noDaCelula(cx, cz);
					if (no == null) {
						continue;
					}
					List<Trecho> s = saidas(pv, no);
					for (Trecho t : s) {
						for (Trecho u : s) {
							Set<String> v = new TreeSet<>(nascidosAVista(aVista, t, nascidos));
							v.addAll(nascidosAVista(aVista, u, nascidos));
							vistas++;
							maior = Math.max(maior, v.size());
							assertTrue(v.size() <= BasesDoMundo.NA_VISTA, v.size() + " bloqueios à vista no nó " + no.x() + "," + no.z() + ": " + v);
						}
					}
				}
			}
			// (3) os leitores: o bloqueios, a planta, o bloqueiosPerto e as reservas
			for (BloqueiosMilitares.Bloqueio b : crus) {
				boolean nasce = nascidos.containsKey(BasesDoMundo.chave(b));
				int[] c = b.caixa();
				boolean noPerto = mundo.bloqueiosPerto(c[0], c[1], c[2], c[3], 0).stream().anyMatch(x -> BasesDoMundo.chave(x).equals(BasesDoMundo.chave(b)));
				assertEquals(nasce, noPerto, () -> "o bloqueiosPerto e a regra: " + BasesDoMundo.chave(b));
				if (b.onde().equals("base")) {
					PlantaDaBase p = mundo.planta(b.cidade());
					if (nasce) {
						assertSame(b, p.bloqueio());
					} else {
						assertNull(p.bloqueio(), "a planta com o bloqueio que não nasce");
						assertTrue(p.marcos().stream().noneMatch(k -> k.nome().equals("bloqueio")), "o marco do bloqueio que não nasce");
						assertTrue(p.acesso() != null, "a base sem o acesso");
					}
				} else {
					boolean naLista = mundo.bloqueios(b.cidade()).lista().contains(b);
					assertEquals(nasce, naLista, () -> "o bloqueios(c) e a regra: " + BasesDoMundo.chave(b));
					int reservas = 0;
					for (double[] q : mundo.reservas(b.t())) {
						for (double[] o : b.reservas()) {
							reservas += java.util.Arrays.equals(q, o) ? 1 : 0;
						}
					}
					assertEquals(nasce ? b.reservas().size() : 0, reservas, () -> "as reservas e a regra: " + BasesDoMundo.chave(b));
					if (!nasce) {
						assertTrue(mundo.bloqueios(b.cidade()).recusas().containsKey(BloqueiosMilitares.RECUSA_DA_J2), "a recusa da J2");
					}
				}
			}
			// (4) outra ordem: um mundo novo, perguntado de trás para a frente
			if (sal == BasesTest.SAIS[1]) {
				Rodovias outro = mundo(sal, true);
				BasesDoMundo m2 = BasesDoMundo.de(outro);
				List<BloqueiosMilitares.Bloqueio> l = crus(m2);
				Collections.reverse(l);
				Set<String> deTras = new TreeSet<>();
				for (BloqueiosMilitares.Bloqueio b : l) {
					if (m2.nasce(b)) {
						deTras.add(BasesDoMundo.chave(b));
					}
				}
				assertEquals(nascidos.keySet(), deTras, "outra ordem, outros nascidos");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a regra da J2 no mapa do jogo (os mundos 11 e 22, 98 x 98 km): não nascem %d das %d entradas e %d das %d bases"
				+ " (%d bases sem o bloqueio); %d vistas de duas rodovias seguidas, a maior com %d%n", tirados[0], crusDe[0], tirados[1], crusDe[1], tirados[1],
				vistas, maior);
		assertTrue(tirados[0] + tirados[1] > 0, "a regra não tirou nenhum: o caso medido (3 a até 512 no mundo 22) sumiu?");
		assertTrue(tirados[0] + tirados[1] <= 0.05 * (crusDe[0] + crusDe[1]), "a regra tirou demais");
	}

	@Test
	void noMapaDeAntesNadaMuda() {
		int seria = 0;
		int todos = 0;
		for (long sal : BasesTest.SAIS) {
			Rodovias r = mundo(sal, false);
			BasesDoMundo mundo = BasesDoMundo.de(r);
			List<BloqueiosMilitares.Bloqueio> crus = crus(mundo);
			Set<String> especificacao = guloso(crus, r.povoados());
			for (BloqueiosMilitares.Bloqueio b : crus) {
				assertTrue(mundo.nasce(b), "no mapa de antes, a regra não intervém");
				if (b.x() >= 0 && b.x() < LADO && b.z() >= 0 && b.z() < LADO) {
					todos++;
					seria += especificacao.contains(BasesDoMundo.chave(b)) ? 0 : 1;
				}
				if (b.t() != null) {
					assertTrue(!mundo.bloqueios(b.cidade()).recusas().containsKey(BloqueiosMilitares.RECUSA_DA_J2));
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a regra da J2 no mapa de antes: nenhum bloqueio sai (a regra só vale no mapa escalado); se valesse, %d dos %d"
				+ " não nasceriam%n", seria, todos);
	}

	/**
	 * A VISTA PELA POLILINHA (a revisão da J2, 28/11/2026: o aVistaDe só monta as metrópoles e as bases que podem ter um bloqueio à vista da
	 * rodovia, e não as de toda a caixa dela): em toda rodovia da regra dos mundos 11 e 22 inteiros (o mapa do jogo), os bloqueios à vista são
	 * os mesmos da busca pela caixa (o crusPerto da caixa alargada, filtrado a até VISTA_DA_REGRA da rodovia). E a CONTA, sem afirmar tempo:
	 * quantas metrópoles (o BloqueiosMilitares.daMetropole, o chão cru) e bases (o PlantaDaBase.de) cada consulta monta, pela caixa e pela
	 * polilinha.
	 */
	@Test
	void aVistaPelaPolilinhaEAMesmaDaCaixa() {
		int consultas = 0;
		long[] soma = new long[4];
		int[] maior = new int[4];
		int vistos = 0;
		int perto = 0;
		for (long sal : BasesTest.SAIS) {
			Rodovias r = mundo(sal, true);
			BasesDoMundo mundo = BasesDoMundo.de(r);
			for (Trecho t : r.povoados().trechosPerto(0, 0, LADO, LADO, 0)) {
				if (!BasesDoMundo.rodoviaDaRegra(t)) {
					continue;
				}
				consultas++;
				int[] c = BasesDoMundo.caixaDe(t);
				Set<String> pelaCaixa = new TreeSet<>();
				for (BloqueiosMilitares.Bloqueio b : mundo.crusPerto(c[0], c[1], c[2], c[3], BasesDoMundo.VISTA_DA_REGRA + 8)) {
					if (BasesDoMundo.distancia(b.caixa(), t) <= BasesDoMundo.VISTA_DA_REGRA) {
						pelaCaixa.add(BasesDoMundo.chave(b));
					}
				}
				Set<String> pelaPolilinha = new TreeSet<>();
				for (BloqueiosMilitares.Bloqueio b : mundo.aVistaDe(t)) {
					pelaPolilinha.add(BasesDoMundo.chave(b));
				}
				assertEquals(pelaCaixa, pelaPolilinha, () -> "a vista pela polilinha não é a da caixa: a rodovia " + t.semente());
				vistos += pelaCaixa.size();
				int[] n = mundo.montadosNaVista(t);
				perto += n[0] + n[2] > 0 ? 1 : 0;
				for (int k = 0; k < 4; k++) {
					soma[k] += n[k];
					maior[k] = Math.max(maior[k], n[k]);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a vista da regra da J2 pela polilinha (os mundos 11 e 22, o mapa do jogo): %d consultas (as rodovias da regra), "
				+ "%d bloqueios à vista, os mesmos da caixa; montadas por consulta, pela caixa → pela polilinha: as metrópoles (os bloqueios crus) %.2f → %.2f "
				+ "(a maior %d → %d), as bases (a planta crua) %.2f → %.2f (a maior %d → %d); nas %d consultas com alguma pela caixa, as metrópoles %.2f → %.2f e "
				+ "as bases %.2f → %.2f; no todo, %d → %d metrópoles e %d → %d bases%n", consultas, vistos, (double) soma[0] / consultas,
				(double) soma[1] / consultas, maior[0], maior[1], (double) soma[2] / consultas, (double) soma[3] / consultas, maior[2], maior[3], perto,
				(double) soma[0] / Math.max(1, perto), (double) soma[1] / Math.max(1, perto), (double) soma[2] / Math.max(1, perto),
				(double) soma[3] / Math.max(1, perto), soma[0], soma[1], soma[2], soma[3]);
		assertTrue(consultas > 100 && vistos > 0, "poucas consultas: " + consultas);
		assertTrue(soma[1] <= soma[0] && soma[3] <= soma[2]);
	}

	/**
	 * A 1ª CONSULTA DE CADA METRÓPOLE (a revisão da J2, 28/11/2026: o achado "a regra faz a 1ª consulta perto de uma metrópole montar os
	 * bloqueios crus e as bases das metrópoles vizinhas"): no mundo 11 (o mapa do jogo), o bloqueios(c) das 40 primeiras metrópoles, cada um
	 * num BasesDoMundo novo (nada guardado), pela caixa (a busca de antes do filtro: a chave pelaCaixa) e pela polilinha: os mesmos
	 * bloqueios, e quantas metrópoles (os bloqueios crus: o daMetropole, com o chão cru) e bases (a planta crua: o PlantaDaBase.de) a cascata
	 * da regra monta. No mapa de antes, a regra não roda: só a própria. Só conta, sem afirmar tempo (a conta cai na geração do mundo).
	 */
	@Test
	void aPrimeiraConsultaDeCadaMetropole() {
		Rodovias r = mundo(11, true);
		Rodovias r0 = mundo(11, false);
		int n = 0;
		int comVizinhas = 0;
		long[] soma = new long[4];
		int[] maior = new int[4];
		for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE && n < 40; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE && n < 40; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				n++;
				BasesDoMundo caixa = BasesDoMundo.criar(r);
				caixa.pelaCaixa = true;
				Set<String> a = new TreeSet<>();
				for (BloqueiosMilitares.Bloqueio b : caixa.bloqueios(m).lista()) {
					a.add(BasesDoMundo.chave(b));
				}
				BasesDoMundo poli = BasesDoMundo.criar(r);
				Set<String> p = new TreeSet<>();
				for (BloqueiosMilitares.Bloqueio b : poli.bloqueios(m).lista()) {
					p.add(BasesDoMundo.chave(b));
				}
				assertEquals(a, p, () -> "os bloqueios da metrópole pela polilinha não são os da caixa: " + m);
				int[] ma = caixa.montados();
				int[] mp = poli.montados();
				int[] v = {ma[0], mp[0], ma[1], mp[1]};
				for (int k = 0; k < 4; k++) {
					soma[k] += v[k];
					maior[k] = Math.max(maior[k], v[k]);
				}
				comVizinhas += mp[0] > 1 ? 1 : 0;
				// no mapa de antes, a regra não roda: o bloqueios(c) monta só a própria
				BasesDoMundo deAntes = BasesDoMundo.criar(r0);
				deAntes.bloqueios(r0.povoados().metropoleDaCelula(cx, cz));
				assertEquals(1, deAntes.montados()[0], "no mapa de antes, o bloqueios(c) montou outra metrópole");
				assertEquals(0, deAntes.montados()[1], "no mapa de antes, o bloqueios(c) montou uma base");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a 1ª consulta de cada metrópole (o bloqueios(c) num BasesDoMundo novo; o mundo 11, o mapa do jogo; %d metrópoles): "
				+ "monta, pela caixa → pela polilinha, %.2f → %.2f metrópoles por consulta (com a própria; a maior %d → %d) e %.2f → %.2f bases (a maior %d → %d); "
				+ "%d de %d montam alguma vizinha; no mapa de antes, só a própria (1 metrópole, nenhuma base)%n", n, (double) soma[0] / n, (double) soma[1] / n,
				maior[0], maior[1], (double) soma[2] / n, (double) soma[3] / n, maior[2], maior[3], comVizinhas, n);
		assertTrue(n >= 30 && soma[1] <= soma[0] && soma[3] <= soma[2]);
	}
}
