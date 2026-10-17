package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.bloco.VidroQuebravel.Estagio;
import com.devilsden.ruinas.cidade.VidroNaConstrucao.Vidro;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O VIDRO NO MUNDO (a frente 2G da atualização de variação, 17/10/2026; o plano da variação, §6.1, "As frequências" e "As provas"), nas 3
 * metrópoles e nas 2 vilas do mundo 11 (as do HashDeAntes, com tudo: o comércio e o M4A3), todo vidro de todo prédio pelo VidroNaConstrucao:
 * <ul>
 * <li>o mesmo duas vezes (e num Rodovias novo);
 * <li>o inteiro nunca sai furado, metade nem estilhaçado (só trincado, e só no prédio de estado abaixo de 0,8);
 * <li>as frações de cada estágio do quebrado contra a conta (pelo estado de cada prédio), por tipo de prédio;
 * <li>a forma mais comum (o estágio e o ponto) ≤ 40% dos vidros quebrados de cada cidade; o estágio mais comum também;
 * <li>nenhuma fachada com 6 ou mais vidros quebrados toda na mesma forma;
 * <li>a fachada fumê quebra em fumê; o prédio sem fumê nunca;
 * <li>o abrigo do ponto de ônibus e as obras pela posição; os canais do sal.
 * </ul>
 * O desenho não muda (o Volume guarda a peça): o HASH_DOS_DESENHOS, as plantas e a sinalização das 5 cidades são as provas do
 * QuedaNaMetropoleTest, e o InterioresTest da decoração (que lê a peça) fica igual. Nenhuma checagem é de tempo: o custo só é impresso.
 */
class VidroNaConstrucaoTest {
	/** Um vidro de um prédio: a peça e o que o VidroNaConstrucao deu. */
	record Achado(int cidade, Predio p, int lx, int ly, int lz, Peca peca, Vidro vidro) {
	}

	private static List<Achado> achados;
	private static long nanos;
	private static int pecas;

	/** Todo vidro dos prédios das 5 cidades do mundo 11 (feito uma vez). */
	static synchronized List<Achado> achados() {
		if (achados == null) {
			achados = varrer(HashDeAntes.comTudo());
		}
		return achados;
	}

	static List<Achado> varrer(Rodovias r) {
		List<Povoado> cidades = HashDeAntes.cidades(r);
		List<Achado> l = new ArrayList<>();
		for (int k = 0; k < cidades.size(); k++) {
			Planta pl = k < 3 ? r.plantaDaMetropole(cidades.get(k)) : r.planta(cidades.get(k));
			for (Predio p : pl.predios()) {
				Volume v = r.volume(p, pl.explosoes());
				for (int y = 0; y < v.altura; y++) {
					for (int z = 0; z < v.profundidade; z++) {
						for (int x = 0; x < v.largura; x++) {
							Peca peca = v.em(x, y, z);
							if (!VidroNaConstrucao.vidro(peca)) {
								continue;
							}
							long t0 = System.nanoTime();
							Vidro vd = VidroNaConstrucao.daPeca(v, x, y, z, p.semente(), p.estado());
							nanos += System.nanoTime() - t0;
							pecas++;
							l.add(new Achado(k, p, x, y, z, peca, vd));
						}
					}
				}
			}
		}
		return l;
	}

	@Test
	void oMesmoDuasVezes() {
		List<Achado> a = achados();
		assertTrue(a.size() > 20_000, "poucos vidros: " + a.size());
		System.out.printf("[medida] %d vidros nas 5 cidades; %.0f ns por peça%n", a.size(), nanos / (double) Math.max(1, pecas));
		// a conta outra vez, sobre os mesmos desenhos
		Rodovias r = HashDeAntes.comTudo();
		List<Achado> b = varrer(r);
		assertEquals(a.size(), b.size());
		for (int i = 0; i < a.size(); i++) {
			assertEquals(a.get(i).vidro(), b.get(i).vidro(), "o vidro " + i);
		}
		// a peça que não é vidro não tem vidro (o vão da janela é AR)
		Volume v = new Volume(1, 1, 1);
		v.por(0, 0, 0, Peca.AR);
		assertNull(VidroNaConstrucao.daPeca(v, 0, 0, 0, 1, 0.5));
		v.por(0, 0, 0, Peca.VIDRO_QUEBRADO_Z);
		assertNotNull(VidroNaConstrucao.daPeca(v, 0, 0, 0, 1, 0.5));
	}

	@Test
	void oInteiroNuncaQuebra() {
		int inteiros = 0;
		int trincados = 0;
		int deEstadoBaixo = 0;
		for (Achado a : achados()) {
			Vidro v = a.vidro();
			if (a.peca() != Peca.VIDRO_FUME) {
				assertEquals(a.peca() == Peca.VIDRO_X || a.peca() == Peca.VIDRO_QUEBRADO_X, v.emX(), "o eixo da placa é o da peça");
			}
			if (VidroNaConstrucao.quebrada(a.peca())) {
				assertTrue(v.estagio() != Estagio.INTEIRO, "o quebrado saiu inteiro");
				continue;
			}
			inteiros++;
			assertEquals(a.peca() == Peca.VIDRO_FUME, v.fume(), "o material do inteiro é o da peça");
			assertTrue(v.estagio() == Estagio.INTEIRO || v.estagio() == Estagio.TRINCADO, "o inteiro saiu " + v.estagio());
			if (v.estagio() == Estagio.TRINCADO) {
				assertTrue(a.p().estado() < VidroNaConstrucao.ESTADO_DA_TRINCA, "o trincado num prédio de estado " + a.p().estado());
				trincados++;
			} else {
				assertEquals(VidroNaConstrucao.MEIO, v.ponto(), "o inteiro guarda o ponto do meio");
			}
			if (a.p().estado() < VidroNaConstrucao.ESTADO_DA_TRINCA) {
				deEstadoBaixo++;
			}
		}
		double fracao = trincados / (double) Math.max(1, deEstadoBaixo);
		System.out.printf("[medida] %d inteiros; %d trincados = %.1f%% dos %d de prédio de estado < 0,8 (alvo 15%%)%n", inteiros, trincados,
				100 * fracao, deEstadoBaixo);
		assertEquals(VidroNaConstrucao.TRINCA_DO_INTEIRO, fracao, 0.01);
	}

	@Test
	void asFracoesDoQuebrado() {
		Map<Predio.Tipo, double[]> esperado = new EnumMap<>(Predio.Tipo.class);
		Map<Predio.Tipo, int[]> visto = new EnumMap<>(Predio.Tipo.class);
		double[] todosEsperado = new double[4];
		int[] todosVisto = new int[4];
		for (Achado a : achados()) {
			if (!VidroNaConstrucao.quebrada(a.peca())) {
				continue;
			}
			double[] e = esperado.computeIfAbsent(a.p().tipo(), t -> new double[4]);
			int[] o = visto.computeIfAbsent(a.p().tipo(), t -> new int[4]);
			double[] f = fracoes(a.p().estado());
			for (int k = 0; k < 4; k++) {
				e[k] += f[k];
				todosEsperado[k] += f[k];
			}
			o[a.vidro().estagio().ordinal() - 1]++;
			todosVisto[a.vidro().estagio().ordinal() - 1]++;
		}
		int total = todosVisto[0] + todosVisto[1] + todosVisto[2] + todosVisto[3];
		for (Map.Entry<Predio.Tipo, int[]> en : visto.entrySet()) {
			int[] o = en.getValue();
			int n = o[0] + o[1] + o[2] + o[3];
			double[] e = esperado.get(en.getKey());
			System.out.printf("[medida] %-14s %6d quebrados: trincado %4.1f%% (conta %4.1f), furado %4.1f%% (%4.1f), metade %4.1f%% (%4.1f), "
					+ "estilhaçado %4.1f%% (%4.1f)%n", en.getKey(), n, 100.0 * o[0] / n, 100 * e[0] / n, 100.0 * o[1] / n, 100 * e[1] / n,
					100.0 * o[2] / n, 100 * e[2] / n, 100.0 * o[3] / n, 100 * e[3] / n);
			if (n >= 2000) {
				for (int k = 0; k < 4; k++) {
					assertEquals(e[k] / n, o[k] / (double) n, 0.03, en.getKey() + ", o estágio " + (k + 1));
				}
			}
		}
		for (int k = 0; k < 4; k++) {
			assertEquals(todosEsperado[k] / total, todosVisto[k] / (double) total, 0.01, "todos, o estágio " + (k + 1));
		}
		System.out.printf("[medida] todos: %d quebrados; trincado %.1f%%, furado %.1f%%, metade %.1f%%, estilhaçado %.1f%% (alvo 30, 25, 25, 20 no "
				+ "prédio de estado ≥ 0,5)%n", total, 100.0 * todosVisto[0] / total, 100.0 * todosVisto[1] / total, 100.0 * todosVisto[2] / total,
				100.0 * todosVisto[3] / total);
	}

	/** As chances do quebrado no prédio de 'estado' (a conta do VidroNaConstrucao.doQuebrado, varrida). */
	static double[] fracoes(double estado) {
		double[] f = new double[4];
		int n = 4000;
		for (int i = 0; i < n; i++) {
			f[VidroNaConstrucao.doQuebrado((i + 0.5) / n, estado).ordinal() - 1] += 1.0 / n;
		}
		return f;
	}

	@Test
	void aFormaMaisComumFicaAbaixoDe40() {
		for (int c = 0; c < 5; c++) {
			Map<String, Integer> formas = new HashMap<>();
			Map<Estagio, Integer> estagios = new EnumMap<>(Estagio.class);
			int quebrados = 0;
			for (Achado a : achados()) {
				if (a.cidade() != c || a.vidro().estagio() == Estagio.INTEIRO) {
					continue;
				}
				quebrados++;
				formas.merge(a.vidro().estagio() + "@" + a.vidro().ponto() + (a.vidro().fume() ? " fumê" : ""), 1, Integer::sum);
				estagios.merge(a.vidro().estagio(), 1, Integer::sum);
			}
			int maisForma = formas.values().stream().mapToInt(Integer::intValue).max().orElse(0);
			int maisEstagio = estagios.values().stream().mapToInt(Integer::intValue).max().orElse(0);
			System.out.printf("[medida] a cidade %d: %d vidros não inteiros em %d formas; a mais comum %.1f%%, o estágio mais comum %.1f%% (teto 40%%)%n",
					c, quebrados, formas.size(), 100.0 * maisForma / quebrados, 100.0 * maisEstagio / quebrados);
			assertTrue(quebrados > 500, "poucos quebrados na cidade " + c);
			assertTrue(maisForma <= 0.4 * quebrados, "a forma mais comum passou de 40%");
			// o estágio sozinho (sem o ponto) também, onde a amostra é grande (as metrópoles; nas vilas, 600 a 800 vidros: só impresso)
			assertTrue(quebrados < 5000 || maisEstagio <= 0.4 * quebrados, "o estágio mais comum passou de 40%");
		}
	}

	@Test
	void nenhumaFachadaTodaNaMesmaForma() {
		Map<String, List<Vidro>> fachadas = new HashMap<>();
		for (Achado a : achados()) {
			if (a.vidro().estagio() == Estagio.INTEIRO) {
				continue;
			}
			// a fachada: o prédio e o plano da placa
			String chave = a.p().semente() + (a.vidro().emX() ? " z" + a.lz() : " x" + a.lx());
			fachadas.computeIfAbsent(chave, k -> new ArrayList<>()).add(a.vidro());
		}
		int comSeis = 0;
		int todaNoMesmoEstagio = 0;
		int todaNaMesmaForma = 0;
		for (List<Vidro> l : fachadas.values()) {
			if (l.size() < 6) {
				continue;
			}
			comSeis++;
			Set<String> formas = new HashSet<>();
			Set<Estagio> estagios = new HashSet<>();
			for (Vidro v : l) {
				formas.add(v.estagio() + "@" + v.ponto());
				estagios.add(v.estagio());
			}
			todaNaMesmaForma += formas.size() == 1 ? 1 : 0;
			todaNoMesmoEstagio += estagios.size() == 1 ? 1 : 0;
		}
		System.out.printf("[medida] %d fachadas com 6 ou mais vidros quebrados: %d toda na mesma forma (o estágio e o ponto); %d toda no mesmo "
				+ "estágio%n", comSeis, todaNaMesmaForma, todaNoMesmoEstagio);
		assertTrue(comSeis > 500, "poucas fachadas: " + comSeis);
		assertEquals(0, todaNaMesmaForma, "fachadas com os quebrados todos na mesma forma");
	}

	@Test
	void aFachadaFumeQuebraEmFume() {
		Map<Long, int[]> porPredio = new HashMap<>();
		for (Achado a : achados()) {
			int[] c = porPredio.computeIfAbsent(a.p().semente(), k -> new int[4]);
			if (a.peca() == Peca.VIDRO_FUME) {
				c[0]++;
			} else if (a.peca() == Peca.VIDRO_X || a.peca() == Peca.VIDRO_Z) {
				c[1]++;
			} else {
				c[a.vidro().fume() ? 2 : 3]++;
			}
		}
		int fumeQuebrado = 0;
		int comumQuebrado = 0;
		int deTorreFume = 0;
		int deTorreFumeEmFume = 0;
		for (int[] c : porPredio.values()) {
			if (c[0] == 0) {
				assertEquals(0, c[2], "um prédio sem fumê quebrou em fumê");
			}
			if (c[0] > 20 && c[1] == 0) {
				deTorreFume += c[2] + c[3];
				deTorreFumeEmFume += c[2];
			}
			fumeQuebrado += c[2];
			comumQuebrado += c[3];
		}
		System.out.printf("[medida] os quebrados: %d em fumê, %d no comum; nos prédios só de fumê inteiro, %.1f%% dos %d quebrados em fumê%n",
				fumeQuebrado, comumQuebrado, 100.0 * deTorreFumeEmFume / Math.max(1, deTorreFume), deTorreFume);
		assertTrue(deTorreFume > 200, "poucos prédios só de fumê: " + deTorreFume);
		assertTrue(deTorreFumeEmFume >= 0.9 * deTorreFume, "a fachada fumê quebrou no comum");
	}

	@Test
	void oAbrigoEAsObras() {
		Map<Estagio, Integer> abrigo = new TreeMap<>();
		Map<Estagio, Integer> obra = new TreeMap<>();
		int n = 0;
		for (int x = -300; x < 300; x += 3) {
			for (int z = -300; z < 300; z += 7) {
				int y = 60 + (x * 7 + z) % 20;
				Vidro a = VidroNaConstrucao.doAbrigo(true, (x & 1) == 0, x, y, z);
				assertEquals(a, VidroNaConstrucao.doAbrigo(true, (x & 1) == 0, x, y, z));
				assertTrue(a.estagio() == Estagio.TRINCADO || a.estagio() == Estagio.ESTILHACADO, "o temperado saiu " + a.estagio());
				abrigo.merge(a.estagio(), 1, Integer::sum);
				Vidro ai = VidroNaConstrucao.doAbrigo(false, true, x, y, z);
				assertTrue(ai.estagio() == Estagio.INTEIRO || ai.estagio() == Estagio.TRINCADO);
				Vidro o = VidroNaConstrucao.daPosicao(true, true, x, y, z, 12345L);
				assertTrue(o.estagio() != Estagio.INTEIRO && !o.fume());
				obra.merge(o.estagio(), 1, Integer::sum);
				Vidro oi = VidroNaConstrucao.daPosicao(false, false, x, y, z, 12345L);
				assertTrue(oi.estagio() == Estagio.INTEIRO || oi.estagio() == Estagio.TRINCADO);
				n++;
			}
		}
		System.out.printf("[medida] o abrigo quebrado: %s; a obra quebrada: %s (em %d)%n", abrigo, obra, n);
		assertEquals(VidroNaConstrucao.TRINCADO_DO_ABRIGO, abrigo.get(Estagio.TRINCADO) / (double) n, 0.02);
		double[] f = fracoes(VidroNaConstrucao.ESTADO_DESTRUIDO);
		for (Estagio e : List.of(Estagio.TRINCADO, Estagio.FURADO, Estagio.METADE, Estagio.ESTILHACADO)) {
			assertEquals(f[e.ordinal() - 1], obra.getOrDefault(e, 0) / (double) n, 0.02, "a obra, " + e);
		}
	}

	@Test
	void osCanaisDoSal() {
		assertEquals(0x71D2_0A00_0ACA_2020L, VidroNaConstrucao.SAL_VIDRO, "o sal reservado (o plano da variação, §9.4)");
		Set<Integer> vistos = new HashSet<>();
		for (int c : VidroNaConstrucao.CANAIS) {
			assertTrue(c >= 2020 && c <= 2039, "o canal " + c + " fora de 2020 a 2039");
			assertTrue(vistos.add(c), "o canal " + c + " repetido");
		}
	}
}
