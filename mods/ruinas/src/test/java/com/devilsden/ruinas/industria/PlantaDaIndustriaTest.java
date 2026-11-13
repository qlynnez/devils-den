package com.devilsden.ruinas.industria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.industria.Industrias.Sitio;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Chao;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.industria.PlantaDaIndustria.LoteNoMundo;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A PLANTA E OS DESENHOS DA INDÚSTRIA (M4A5, 16/10/2026): nada voando em nenhum desenho (200 sementes de cada tipo, nos dois estados: a
 * conferência independente da do Obra.suporte, que a prova estraga de propósito), nenhum material de água nem de fogo, a chaminé partida
 * com o pedaço no chão e a inteira com o anel de concreto no alto, o silo oco, a tubovia apoiada nos pórticos, a girada das obras (a
 * frente vai para a rua; ida e volta das coordenadas), e nos distritos do mundo 11: as obras dentro do núcleo e dos lotes, os lotes sem se
 * sobrepor e de frente para a espinha, a portaria na espinha, os veículos no chão do distrito.
 */
class PlantaDaIndustriaTest {
	/** As células sólidas da obra que não chegam ao chão (y ≤ 1) por uma cadeia de células sólidas encostadas. */
	static int soltas(Obra.Pronta p) {
		int lu = p.lu();
		int la = Math.max(1, p.la());
		int lv = p.lv();
		boolean[] solido = new boolean[lu * la * lv];
		for (int u = 0; u < lu; u++) {
			for (int v = 0; v < lv; v++) {
				short[] c = p.coluna(u, v);
				if (c == null) {
					continue;
				}
				for (int i = 0; i < c.length; i += 2) {
					if (Obra.material(c[i + 1]).solido()) {
						solido[(c[i] * lv + v) * lu + u] = true;
					}
				}
			}
		}
		boolean[] preso = new boolean[solido.length];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int u = 0; u < lu; u++) {
			for (int v = 0; v < lv; v++) {
				for (int y = 0; y <= Math.min(1, la - 1); y++) {
					int i = (y * lv + v) * lu + u;
					if (solido[i]) {
						preso[i] = true;
						fila.add(new int[] {u, y, v});
					}
				}
			}
		}
		while (!fila.isEmpty()) {
			int[] q = fila.poll();
			int[][] viz = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
			for (int[] d : viz) {
				int u = q[0] + d[0];
				int y = q[1] + d[1];
				int v = q[2] + d[2];
				if (u < 0 || y < 0 || v < 0 || u >= lu || y >= la || v >= lv) {
					continue;
				}
				int i = (y * lv + v) * lu + u;
				if (solido[i] && !preso[i]) {
					preso[i] = true;
					fila.add(new int[] {u, y, v});
				}
			}
		}
		int n = 0;
		for (int i = 0; i < solido.length; i++) {
			if (solido[i] && !preso[i]) {
				n++;
			}
		}
		return n;
	}

	/**
	 * A SUBESTAÇÃO DE CADA PLANTA (a atualização de variação, a frente 1E, 17/10/2026; o plano §5.4 E e a prova do limite da §10): em 600
	 * lotes de metalúrgica, química e silos (os tamanhos e os estados do nadaVoando), o lote com a subestação e sem ela: tudo o que muda
	 * fica no retângulo dela (com 2 de folga: o suporte), e só os veículos de cima dela saem. As formas: as 3, a mais comum até 50%; o lote
	 * sem lugar para ela, medido.
	 */
	@Test
	void aSubestacaoDaPlantaSoMudaOCanto() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		Map<String, Integer> formas = new TreeMap<>();
		int lotes = 0;
		int sem = 0;
		int veiculosQueSairam = 0;
		for (TipoDePlanta t : new TipoDePlanta[] {TipoDePlanta.METALURGICA, TipoDePlanta.QUIMICA, TipoDePlanta.SILOS}) {
			for (int k = 0; k < 200; k++) {
				double estado = k % 2 == 0 ? 0.25 + 0.1 * (k % 7) / 7 : 0.9;
				int lu = 64 + 4 * (k % 10);
				int lv = 64 + 4 * (k % 8);
				long semente = 1000L * t.ordinal() + k;
				// na regra de antes da 3O (31/10/2026): a frente põe as peças dela no vazio do lote, e o vazio muda com a subestação (a prova
				// da 3O é a do Frente3OTest)
				Desenhos.Lote com = RegraDa3O.naRegraDeAntes(() -> Desenhos.planta(t, lu, lv, semente, estado));
				Desenhos.Lote semEla = RegraDa3O.naRegraDeAntes(() -> Desenhos.planta(t, lu, lv, semente, estado, false));
				lotes++;
				Desenhos.Marco m = null;
				for (Desenhos.Marco q : com.marcos()) {
					if (q.nome().startsWith("subestacao_da_planta_")) {
						m = q;
					}
				}
				if (m == null) {
					sem++;
					assertEquals(semEla.veiculos(), com.veiculos(), "sem a subestação, os veículos de antes");
					continue;
				}
				String forma = m.nome().substring("subestacao_da_planta_".length());
				formas.merge(forma, 1, Integer::sum);
				int[] tam = Desenhos.tamanho(Desenhos.FormaDaSubestacao.valueOf(forma.toUpperCase(Locale.ROOT)), 0);
				double u0 = m.u() - tam[0] / 2.0 - 3;
				double u1 = m.u() + tam[0] / 2.0 + 3;
				double v0 = m.v() - tam[1] / 2.0 - 3;
				double v1 = m.v() + tam[1] / 2.0 + 3;
				for (int u = 0; u < lu; u++) {
					for (int v = 0; v < lv; v++) {
						short[] a = com.obra().coluna(u, v);
						short[] b = semEla.obra().coluna(u, v);
						if (!java.util.Arrays.equals(a, b)) {
							assertTrue(u >= u0 && u <= u1 && v >= v0 && v <= v1, t + " " + k + ": mudou a coluna (" + u + ", " + v + ") fora do canto da "
									+ "subestação " + m);
						}
					}
				}
				for (Desenhos.Veiculo v : semEla.veiculos()) {
					if (!com.veiculos().contains(v)) {
						veiculosQueSairam++;
						assertTrue(v.u() >= u0 && v.u() <= u1 && v.v() >= v0 && v.v() <= v1, "saiu um veículo longe da subestação: " + v);
					}
				}
				assertEquals(semEla.veiculos().size(), com.veiculos().size() + semEla.veiculos().stream().filter(v -> !com.veiculos().contains(v)).count(),
						"um veículo novo");
			}
		}
		int maisComum = formas.values().stream().max(Integer::compare).orElse(0);
		System.out.printf(Locale.ROOT, "[medida] a subestação de cada planta: %d lotes, %d com (%.1f%%), %d sem lugar; as formas %s (a mais comum %.0f%%); %d"
				+ " veículos saíram%n", lotes, lotes - sem, 100.0 * (lotes - sem) / lotes, sem, formas, 100.0 * maisComum / Math.max(1, lotes - sem),
				veiculosQueSairam);
		assertEquals(3, formas.size(), "as 3 formas");
		assertTrue(maisComum <= 0.5 * (lotes - sem), "a forma mais comum passou de 50%: " + formas);
		assertTrue(lotes - sem >= 0.95 * lotes, "lotes sem a subestação: " + sem + " de " + lotes);
			return null;
		});
	}

	@Test
	void nadaVoandoEmNenhumDesenho() {
		Map<String, Integer> blocos = new TreeMap<>();
		for (TipoDePlanta t : TipoDePlanta.values()) {
			for (int k = 0; k < 200; k++) {
				double estado = k % 2 == 0 ? 0.25 + 0.1 * (k % 7) / 7 : 0.9;
				int lu = t == TipoDePlanta.SUBESTACAO ? 44 + 4 * (k % 4) : 64 + 4 * (k % 10);
				int lv = 64 + 4 * (k % 8);
				Desenhos.Lote l = Desenhos.planta(t, lu, lv, 1000L * t.ordinal() + k, estado);
				assertEquals(0, soltas(l.obra()), t + " " + k + " tem blocos voando");
				blocos.merge(t.name(), 1, Integer::sum);
			}
		}
		for (int k = 0; k < 50; k++) {
			Desenhos.Lote e = Desenhos.entrada(150 + 2 * (k % 10), 50, 70 + k % 9, k % 2 == 0 ? 1 : -1, k, 0.3 + 0.6 * (k % 3) / 2);
			assertEquals(0, soltas(e.obra()), "a entrada " + k + " tem blocos voando");
		}
		// a prova: um bloco solto de propósito no ar é achado
		Obra o = new Obra(10, 10, 10, 1);
		o.por(5, 6, 5, Material.CHAPA);
		assertEquals(1, soltas(o.compactar()));
		assertEquals(1, o.suporte());
		System.out.println("[medida] desenhos sem nada voando: " + blocos);
	}

	@Test
	void nenhumMaterialDeAguaNemDeFogo() {
		for (Material m : Material.values()) {
			String n = m.name();
			assertFalse(n.contains("AGUA") || n.contains("LAVA") || n.contains("FOGO") || n.contains("CHAMA") || n.contains("FUMACA"), n);
		}
	}

	@Test
	void aChaminePartidaTemOPedacoNoChao() {
		int partidas = 0;
		for (int k = 0; k < 200; k++) {
			Obra o = new Obra(90, 60, 30, k);
			int altura = 32 + k % 17;
			boolean partida = k % 2 == 0;
			Desenhos.chamine(o, 15, 15, altura, partida, 1, 70, new SplittableRandom(k));
			o.suporte();
			int topo = 0;
			int noChao = 0;
			for (int u = 0; u < 90; u++) {
				for (int v = 0; v < 30; v++) {
					for (int y = 0; y < 60; y++) {
						if (o.em(u, y, v) != Material.TIJOLO && o.em(u, y, v) != Material.CONCRETO) {
							continue;
						}
						if (Math.abs(u - 15) <= 3 && Math.abs(v - 15) <= 3) {
							topo = Math.max(topo, y);
						} else if (u >= 21 && y <= 5) {
							noChao++;
						}
					}
				}
			}
			if (partida) {
				partidas++;
				assertTrue(topo < altura * 0.7, "a partida chega a " + topo + " de " + altura);
				assertTrue(noChao > 20, "o pedaço caído: " + noChao);
			} else {
				assertEquals(altura, topo, "a inteira chega ao alto");
				assertEquals(Material.CONCRETO, o.em(15 + 2, altura, 15), "o anel de concreto do alto");
				assertEquals(0, noChao);
			}
		}
		assertEquals(100, partidas);
	}

	@Test
	void oSiloEOcoEATubouviaFicaNosPorticos() {
		Obra o = new Obra(40, 40, 40, 3);
		Desenhos.silo(o, 10, 10, 3, 24, Material.CONCRETO, false, false, new SplittableRandom(3));
		Desenhos.tubovia(o, 2, 37, 30, 6, 0.7);
		o.suporte();
		for (int y = 2; y < 24; y++) {
			assertEquals(Material.NADA, o.em(10, y, 10), "o silo oco");
			assertEquals(Material.CONCRETO, o.em(13, y, 10), "a casca do silo");
		}
		int tubos = o.contar(Material.TUBO);
		assertTrue(tubos > 40, "os tubos da tubovia: " + tubos);
		// cada pórtico tem as duas pernas inteiras
		for (int u = 2; u <= 37; u += 6) {
			for (int y = 1; y <= 9; y++) {
				assertEquals(Material.VIGA, o.em(u, y, 28));
				assertEquals(Material.VIGA, o.em(u, y, 32));
			}
		}
	}

	@Test
	void aGiradaVaiEVolta() {
		Obra o = new Obra(7, 3, 5, 1);
		o.por(0, 1, 0, Material.CHAPA);
		Obra.Pronta p = o.compactar();
		for (Frente f : Frente.values()) {
			Colocada c = new Colocada(p, 100, 200, 60, f);
			int[] r = c.retangulo();
			for (int x = r[0]; x <= r[2]; x++) {
				for (int z = r[1]; z <= r[3]; z++) {
					int[] uv = c.local(x, z);
					double[] m = c.mundo(uv[0] + 0.5, uv[1] + 0.5);
					assertEquals(x + 0.5, m[0], 1e-9, f + " x");
					assertEquals(z + 0.5, m[1], 1e-9, f + " z");
				}
			}
			// a frente (v = 0) fica do lado 'f' do retângulo
			double[] frente = c.mundo(3.5, 0);
			switch (f) {
				case NORTE -> assertEquals(r[1], frente[1], 1e-9);
				case SUL -> assertEquals(r[3] + 1, frente[1], 1e-9);
				case LESTE -> assertEquals(r[2] + 1, frente[0], 1e-9);
				case OESTE -> assertEquals(r[0], frente[0], 1e-9);
			}
		}
	}

	@Test
	void osDistritosDoMundo11() {
		MundoDaIndustria w = new MundoDaIndustria(11);
		int distritos = 0;
		int veiculos = 0;
		Map<String, Integer> tipos = new TreeMap<>();
		for (Povoado m : w.metropoles()) {
			PlantaDaIndustria p = w.mundo.planta(m);
			if (p == null) {
				continue;
			}
			distritos++;
			Sitio s = p.sitio();
			assertNotNull(p.acesso(), "sem acesso: " + s);
			// as obras dentro do núcleo; os lotes sem se sobrepor, de frente para a espinha
			for (Colocada c : p.colocadas()) {
				int[] r = c.retangulo();
				assertTrue(r[0] >= s.x0() && r[2] <= s.x1() && r[1] >= s.z0() && r[3] <= s.z1(), "a obra fora do núcleo: " + s);
			}
			List<LoteNoMundo> lotes = p.lotes();
			for (LoteNoMundo a : lotes) {
				tipos.merge(a.tipo().name(), 1, Integer::sum);
				for (LoteNoMundo b : lotes) {
					if (a != b) {
						assertTrue(a.x1() < b.x0() || b.x1() < a.x0() || a.z1() < b.z0() || b.z1() < a.z0(), "lotes sobrepostos");
					}
				}
				// a coluna logo na frente do lote (o meio da frente, um passo para fora) é a rua
				double[] f = a.colocada().mundo(a.colocada().obra().lu() / 2.0, -0.5);
				assertEquals(Chao.RUA, p.chao((int) Math.floor(f[0]), (int) Math.floor(f[1])), "o lote não dá para a rua: " + a.local());
			}
			// a portaria é rua, e o acesso começa nela
			double[] porta = s.portaria();
			int[] dentro = s.noMundo(0, 0);
			assertEquals(Chao.RUA, p.chao(dentro[0], dentro[1]));
			assertEquals(porta[0], p.acesso()[0], 1e-9);
			for (PlantaDaIndustria.Veiculo v : p.veiculos()) {
				veiculos++;
				assertTrue(s.noNucleo((int) Math.floor(v.x()), (int) Math.floor(v.z())), "o veículo fora: " + v);
				assertEquals(s.altura() + 1, v.chao(), 1e-9);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o mundo 11: %d distritos, %d veículos pedidos, os lotes %s%n", distritos, veiculos, tipos);
		assertTrue(distritos >= 20);
	}
}
