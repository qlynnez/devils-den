package com.devilsden.ruinas.povoado;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Ferrovias.Linha;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Patio;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A malha ferroviária (M4A1a) confere com o pedido do dono de 07/10/2026 ("cerca de 3 pátios a cada 10 metrópoles", só
 * pátios terminais fora da cidade; na rodada 2, um pátio só por metrópole, com as linhas saindo pelas chaves do
 * tronco) e com o contrato técnico do plano: a mesma semente dá a mesma malha, a conta local bate com a global, a ordem
 * dos chunks não muda nada, as folgas, o desvio, as pernas octilineares e as cordas, os pátios longe das rodovias, a
 * chave com cara de agulha, nenhuma via colada em outra nem em cima do pátio de outra metrópole, os pátios contados na
 * saída da rede, a densidade. Os mundos de teste têm os vulcões como no jogo (SalDosPovoados): o
 * 'proibido' é a região vulcânica e a rota contorna os centros. Os números medidos ficam em docs/arquitetura/10-a-ferrovia.md.
 */
class FerroviasTest {
	/** Os sais dos vulcões dos mundos medidos (o dos povoados sai dele, como no jogo). */
	private static final long[] SAIS = {11, 22, 33, 44, 55};
	/** A área medida em cada mundo: LADO × LADO blocos, a partir de (0, 0). */
	private static final int LADO = 98304;
	private static final List<Mundo> MUNDOS = new ArrayList<>();

	/** Um mundo de teste: os povoados (com os vulcões), a malha e tudo o que ela pôs na área. */
	private record Mundo(long salDosVulcoes, Povoados povoados, Ferrovias ferrovias, List<Povoado> metropoles, List<Povoado> vilas,
			List<Trilho> trilhos) {
	}

	static Povoados povoados(long salDosVulcoes) {
		return new Povoados(Povoados.mistura(salDosVulcoes ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(salDosVulcoes, x, z));
	}

	static Ferrovias.Vulcoes vulcoes(long salDosVulcoes) {
		return (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(salDosVulcoes, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
	}

	/** O chão de mentira: ondulado, para o H dos pátios variar um pouco. */
	static int chao(int x, int z) {
		return 64 + (int) Math.round(4 * Math.sin(x / 700.0) + 3 * Math.cos(z / 900.0));
	}

	static Ferrovias ferrovias(long salDosVulcoes) {
		return new Ferrovias(povoados(salDosVulcoes), FerroviasTest::chao, vulcoes(salDosVulcoes));
	}

	@BeforeAll
	static void medir() {
		for (long sal : SAIS) {
			long inicio = System.nanoTime();
			Ferrovias f = ferrovias(sal);
			Povoados p = f.povoados();
			List<Povoado> metropoles = new ArrayList<>();
			for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
				for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
					Povoado m = p.metropoleDaCelula(cx, cz);
					if (m != null) {
						metropoles.add(m);
					}
				}
			}
			List<Povoado> vilas = new ArrayList<>();
			for (int cx = 0; cx < LADO / Povoados.CELULA_VILA; cx++) {
				for (int cz = 0; cz < LADO / Povoados.CELULA_VILA; cz++) {
					Povoado v = p.noDaCelula(cx, cz);
					if (v != null && v.tipo() == Tipo.VILA) {
						vilas.add(v);
					}
				}
			}
			List<Trilho> trilhos = f.trilhosPerto(0, 0, LADO - 1, LADO - 1, 0);
			MUNDOS.add(new Mundo(sal, p, f, metropoles, vilas, trilhos));
			System.out.printf(Locale.ROOT, "[medida] mundo %d: %d metrópoles, %d vilas, %d trilhos, %.1f s%n", sal, metropoles.size(), vilas.size(),
					trilhos.size(), (System.nanoTime() - inicio) / 1e9);
		}
	}

	private static List<Linha> linhas(Mundo w) {
		Map<Long, Linha> saida = new LinkedHashMap<>();
		for (Povoado m : w.metropoles()) {
			for (Povoado o : w.ferrovias().ligadas(m)) {
				Linha l = w.ferrovias().linha(m, o);
				if (l != null) {
					saida.putIfAbsent(l.semente(), l);
				}
			}
		}
		return new ArrayList<>(saida.values());
	}

	// ------------------------------------------------------------------------------------ a rede
	@Test
	void mesmoSalDaAMesmaMalha() {
		Ferrovias a = ferrovias(SAIS[0]);
		Ferrovias b = ferrovias(SAIS[0]);
		List<Trilho> ta = a.trilhosPerto(0, 0, 40000, 40000, 0);
		List<Trilho> tb = b.trilhosPerto(0, 0, 40000, 40000, 0);
		assertFalse(ta.isEmpty(), "nenhum trilho em 40 × 40 km");
		assertMesmos(ta, tb);
		Ferrovias outro = ferrovias(SAIS[0] + 1000);
		List<Trilho> tc = outro.trilhosPerto(0, 0, 40000, 40000, 0);
		Set<Long> sa = new HashSet<>();
		ta.forEach(t -> sa.add(t.semente()));
		long iguais = tc.stream().filter(t -> sa.contains(t.semente())).count();
		assertTrue(iguais < ta.size() / 2, "outro sal, outra malha: " + iguais + " trilhos iguais");
	}

	@Test
	void asLigacoesSaoSimetricas() {
		Ferrovias f = ferrovias(SAIS[1]);
		Povoados p = f.povoados();
		int vistas = 0;
		int ligacoes = 0;
		for (int cx = -40; cx < 40 && vistas < 2000; cx++) {
			for (int cz = -40; cz < 40 && vistas < 2000; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				vistas++;
				for (Povoado o : f.ligadas(m)) {
					ligacoes++;
					assertTrue(f.ligadas(o).contains(m), m + " liga com " + o + ", mas não o contrário");
					assertTrue(f.comTrem(m) && f.comTrem(o), "ligação sem trem: " + m + " " + o);
				}
			}
		}
		assertTrue(vistas >= 2000, "só " + vistas + " metrópoles");
		System.out.printf(Locale.ROOT, "[medida] %d metrópoles, %d ligações (contadas das duas pontas)%n", vistas, ligacoes);
	}

	@Test
	void aContaLocalBateComAGlobal() {
		// 120 × 120 km: a força bruta, com todas as metrópoles com trem da área mais 20 km de folga, dá as mesmas ligações
		Ferrovias f = ferrovias(SAIS[2]);
		Povoados p = f.povoados();
		int area = 120000;
		int celulas = area / Povoados.CELULA_METROPOLE;
		int folga = 20000 / Povoados.CELULA_METROPOLE + 1;
		List<Povoado> todas = new ArrayList<>();
		for (int cx = -folga; cx < celulas + folga; cx++) {
			for (int cz = -folga; cz < celulas + folga; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null && f.comTrem(m)) {
					todas.add(m);
				}
			}
		}
		int conferidas = 0;
		for (Povoado m : todas) {
			if (m.x() < 0 || m.z() < 0 || m.x() >= area || m.z() >= area) {
				continue;
			}
			conferidas++;
			Set<Povoado> global = new HashSet<>();
			for (Povoado o : todas) {
				if (o.equals(m)) {
					continue;
				}
				double d = m.distancia(o.x(), o.z());
				if (d > Ferrovias.LIGACAO_MAXIMA) {
					continue;
				}
				boolean rng = true;
				for (Povoado w : todas) {
					if (!w.equals(m) && !w.equals(o) && Math.max(w.distancia(m.x(), m.z()), w.distancia(o.x(), o.z())) < d) {
						rng = false;
						break;
					}
				}
				if (!rng) {
					continue;
				}
				boolean essencial = o.equals(maisPerto(m, todas)) || m.equals(maisPerto(o, todas));
				if (essencial || p.dado(Ferrovias.semente(m, o), 0, Ferrovias.C_LINHA) < Ferrovias.CHANCE_LINHA) {
					global.add(o);
				}
			}
			assertEquals(global, new HashSet<>(f.ligadas(m)), "as ligações de " + m);
		}
		assertTrue(conferidas > 40, "só " + conferidas + " metrópoles com trem conferidas");
	}

	private static Povoado maisPerto(Povoado m, List<Povoado> todas) {
		Povoado melhor = null;
		double menor = Double.MAX_VALUE;
		for (Povoado o : todas) {
			double d = m.distancia(o.x(), o.z());
			if (o.equals(m) || d > Ferrovias.LIGACAO_MAXIMA) {
				continue;
			}
			if (d < menor || d == menor && o.semente() < melhor.semente()) {
				menor = d;
				melhor = o;
			}
		}
		return melhor;
	}

	@Test
	void aBuscaCobreALigacaoMaisLonga() {
		// a prova do comentário da Ferrovias: o centro fica a 764 da borda do quadrado; ±BUSCA quadrados cobrem a ligação
		assertTrue(Ferrovias.BUSCA * Povoados.CELULA_METROPOLE + 2 * Ferrovias.MARGEM_METROPOLE > Ferrovias.LIGACAO_MAXIMA);
		Povoados p = povoados(SAIS[0]);
		for (int cx = -40; cx < 40; cx++) {
			for (int cz = -40; cz < 40; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null) {
					int bx = Math.floorMod(m.x(), Povoados.CELULA_METROPOLE);
					int bz = Math.floorMod(m.z(), Povoados.CELULA_METROPOLE);
					int borda = Math.min(Math.min(bx, Povoados.CELULA_METROPOLE - 1 - bx), Math.min(bz, Povoados.CELULA_METROPOLE - 1 - bz));
					assertTrue(borda >= Ferrovias.MARGEM_METROPOLE - 1, "metrópole a " + borda + " da borda do quadrado: " + m);
				}
			}
		}
	}

	@Test
	void aOrdemDasRegioesNaoImporta() {
		// 300 regiões de 256, cada uma pedida em ordem embaralhada por 3 instâncias novas: as mesmas sementes e os mesmos pontos
		Ferrovias referencia = ferrovias(SAIS[3]);
		Random r = new Random(7);
		List<int[]> regioes = new ArrayList<>();
		List<Trilho> todos = referencia.trilhosPerto(0, 0, 40000, 40000, 0);
		// metade das regiões em cima dos trilhos (as vazias não testam nada), metade ao acaso
		for (int i = 0; i < 150; i++) {
			Trilho t = todos.get(r.nextInt(todos.size()));
			int k = r.nextInt(t.trecho().xs().length);
			regioes.add(new int[] {Math.floorDiv((int) t.trecho().xs()[k], 256), Math.floorDiv((int) t.trecho().zs()[k], 256)});
		}
		for (int i = 0; i < 150; i++) {
			regioes.add(new int[] {r.nextInt(160), r.nextInt(160)});
		}
		List<List<Trilho>> esperado = new ArrayList<>();
		for (int[] g : regioes) {
			esperado.add(referencia.trilhosPerto(g[0] * 256, g[1] * 256, g[0] * 256 + 255, g[1] * 256 + 255, 22));
		}
		int naoVazias = 0;
		for (int vez = 0; vez < 3; vez++) {
			Ferrovias nova = ferrovias(SAIS[3]);
			List<Integer> ordem = new ArrayList<>();
			for (int i = 0; i < regioes.size(); i++) {
				ordem.add(i);
			}
			Collections.shuffle(ordem, new Random(vez));
			for (int i : ordem) {
				int[] g = regioes.get(i);
				List<Trilho> aqui = nova.trilhosPerto(g[0] * 256, g[1] * 256, g[0] * 256 + 255, g[1] * 256 + 255, 22);
				assertMesmos(esperado.get(i), aqui);
				naoVazias += aqui.isEmpty() ? 0 : 1;
			}
		}
		assertTrue(naoVazias > 300, "só " + naoVazias + " regiões com trilho");
	}

	@Test
	void oRetanguloGrandeEAsRegioesDaoOMesmo() {
		Ferrovias f = ferrovias(SAIS[4]);
		List<Trilho> grande = f.trilhosPerto(10000, 10000, 30000, 30000, 0);
		Map<Long, Trilho> juntos = new LinkedHashMap<>();
		for (int x = 10000; x <= 30000; x += 1024) {
			for (int z = 10000; z <= 30000; z += 1024) {
				for (Trilho t : f.trilhosPerto(x, z, Math.min(30000, x + 1023), Math.min(30000, z + 1023), 0)) {
					juntos.putIfAbsent(t.semente(), t);
				}
			}
		}
		List<Trilho> pedacos = new ArrayList<>(juntos.values());
		pedacos.sort(Desenho.PRIORIDADE);
		assertMesmos(grande, pedacos);
	}

	private static void assertMesmos(List<Trilho> a, List<Trilho> b) {
		assertEquals(a.size(), b.size(), "quantos trilhos");
		for (int i = 0; i < a.size(); i++) {
			assertEquals(a.get(i).semente(), b.get(i).semente());
			assertEquals(a.get(i).papel(), b.get(i).papel());
			assertArrayEquals(a.get(i).trecho().xs(), b.get(i).trecho().xs());
			assertArrayEquals(a.get(i).trecho().zs(), b.get(i).trecho().zs());
			assertEquals(a.get(i).pernas(), b.get(i).pernas());
		}
	}

	// ----------------------------------------------------------------------------------- o traçado
	@Test
	void nenhumPontoPertoDeVilaDeMetropoleOuNoProibido() {
		int pontos = 0;
		for (Mundo w : MUNDOS) {
			Povoados p = w.povoados();
			for (Trilho t : w.trilhos()) {
				if (t.papel() == Papel.PATIO) {
					continue;
				}
				Trecho tr = t.trecho();
				for (int i = 0; i < tr.xs().length; i++) {
					double x = tr.xs()[i];
					double z = tr.zs()[i];
					pontos++;
					assertFalse(p.proibido((int) Math.floor(x), (int) Math.floor(z)), "trilho na região vulcânica em " + x + "," + z);
					for (Povoado no : p.nosPerto((int) x, (int) z, 1)) {
						double d = no.distancia(x - 0.5, z - 0.5);
						if (no.tipo() == Tipo.VILA) {
							// o ramal termina a raio + 48 da própria vila
							assertTrue(d >= no.raio() + Ferrovias.PORTA - 1, "trilho a " + d + " de " + no);
						} else if (t.papel() == Papel.LINHA) {
							boolean ponta = no.equals(achaPonta(w, t, true)) || no.equals(achaPonta(w, t, false));
							assertTrue(d >= no.raio() + (ponta ? Ferrovias.FOLGA_PONTA : Ferrovias.FINAL_METROPOLE), "trilho a " + d + " de " + no);
						} else {
							assertTrue(d >= no.raio() + Ferrovias.FINAL_METROPOLE, "ramal a " + d + " de " + no);
						}
					}
				}
			}
		}
		assertTrue(pontos > 10000, "só " + pontos + " pontos");
	}

	/** A metrópole da ponta a (ou b) da linha: a dona do pátio em cujo tronco (ou garganta) a ponta fica. */
	private static Povoado achaPonta(Mundo w, Trilho linha, boolean a) {
		Povoado no = a ? linha.trecho().a() : linha.trecho().b();
		for (Povoado m : w.povoados().nosPerto(no.x(), no.z(), 1)) {
			if (m.tipo() == Tipo.METROPOLE && m.distancia(no.x(), no.z()) < m.raio() + Ferrovias.PORTA + Ferrovias.PATIO + Ferrovias.TRONCO_MAXIMO + 4) {
				return m;
			}
		}
		throw new AssertionError("a ponta da linha não fica num pátio: " + no);
	}

	@Test
	void nenhumaLinhaSeAfastaDemaisDaReta() {
		double maior = 0;
		for (Mundo w : MUNDOS) {
			for (Linha l : linhas(w)) {
				Trecho t = l.trilho().trecho();
				double ax = t.xs()[0];
				double az = t.zs()[0];
				double bx = t.xs()[t.xs().length - 1];
				double bz = t.zs()[t.zs().length - 1];
				for (int i = 0; i < t.xs().length; i++) {
					maior = Math.max(maior, Roteador.distanciaAoSegmento(t.xs()[i], t.zs()[i], ax, az, bx, bz));
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o maior afastamento da reta entre as gargantas: %.0f blocos%n", maior);
		// a sinuosidade (o comprimento pela reta entre as pontas), das linhas e dos ramais
		for (Papel papel : new Papel[] {Papel.LINHA, Papel.RAMAL}) {
			List<Double> razoes = new ArrayList<>();
			for (Mundo w : MUNDOS) {
				for (Trilho t : w.trilhos()) {
					if (t.papel() == papel) {
						Trecho tr = t.trecho();
						int n = tr.xs().length - 1;
						razoes.add(tr.comprimento() / Math.hypot(tr.xs()[n] - tr.xs()[0], tr.zs()[n] - tr.zs()[0]));
					}
				}
			}
			Collections.sort(razoes);
			double media = razoes.stream().mapToDouble(Double::doubleValue).average().orElse(0);
			System.out.printf(Locale.ROOT, "[medida] sinuosidade %s: média %.3f, p95 %.3f, maior %.3f (%d)%n", papel, media,
					razoes.get((int) (0.95 * (razoes.size() - 1))), razoes.get(razoes.size() - 1), razoes.size());
			double limite = papel == Papel.LINHA ? Ferrovias.SINUOSIDADE_MAXIMA : Ferrovias.SINUOSIDADE_DO_RAMAL;
			assertTrue(razoes.get(razoes.size() - 1) <= limite + 1e-9, papel + " sinuoso demais");
		}
		assertTrue(maior <= Ferrovias.DESVIO_MAXIMO, "a linha se afastou " + maior);
	}

	@Test
	void asPernasSaoRetasOctilinearesOuCordasEmendadas() {
		int curvas = 0;
		double emCorda = 0;
		double total = 0;
		for (Mundo w : MUNDOS) {
			for (Trilho t : w.trilhos()) {
				List<Perna> pernas = t.pernas();
				assertFalse(pernas.isEmpty());
				double s = 0;
				for (int i = 0; i < pernas.size(); i++) {
					Perna p = pernas.get(i);
					assertTrue(p.passos() > 0, "perna vazia");
					assertTrue(Roteador.rumo32(p.dx(), p.dz()) == p.rumo(), "rumo fora das 32 direções");
					assertEquals(s, p.s0(), 1e-6, "a estação da perna");
					s += p.comprimento();
					total += p.comprimento();
					if (!p.octilinear()) {
						emCorda += p.comprimento();
					}
					if (i > 0) {
						Perna a = pernas.get(i - 1);
						assertEquals(a.x1(), p.x0(), "a perna começa onde a outra acaba");
						assertEquals(a.z1(), p.z0(), "a perna começa onde a outra acaba");
						int d = Math.floorMod(p.rumo() - a.rumo(), 32);
						assertTrue(d == 1 || d == 31, "dobra maior que uma corda: " + a.rumo() + " → " + p.rumo());
						curvas += p.octilinear() && !a.octilinear() ? 1 : 0;
					}
				}
				assertEquals(t.trecho().comprimento(), s, 1e-6, "o comprimento do trecho é o das pernas");
				// o trecho passa pelos meios dos blocos das pernas
				for (Perna p : pernas) {
					Povoados.Posicao pos = Povoados.posicao(t.trecho(), p.x0() + 0.5, p.z0() + 0.5);
					assertEquals(0, pos.lado(), 1e-6, "o vértice fora do eixo");
					assertEquals(p.s0(), pos.estacao(), 1e-6, "a estação do vértice");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d arcos; %.1f%% do comprimento em corda%n", curvas, 100 * emCorda / total);
		assertTrue(curvas > 50, "só " + curvas + " arcos");
	}

	// ---------------------------------------------------------------------------------------- os pátios
	@Test
	void osPatiosFicamForaDaCidadeLongeDasRodoviasEDasSaidas() {
		int patios = 0;
		int troncos = 0;
		for (Mundo w : MUNDOS) {
			Povoados p = w.povoados();
			Map<Povoado, List<Trilho>> daRede = patiosDaRede(w);
			for (Povoado m : w.metropoles()) {
				// um pátio só por metrópole (a rodada 2: "mantenha cerca de 3 pátios a cada 10 metrópoles"): o que a rede entrega
				// para m (o trilhosPerto, que a construção e o mapa leem) são os trilhos do patio(m), e só eles
				List<Patio> dela = w.ferrovias().patios(m);
				Set<Long> esperados = new HashSet<>();
				dela.forEach(pt -> pt.trilhos().forEach(t -> esperados.add(t.semente())));
				Set<Long> naRede = new HashSet<>();
				daRede.getOrDefault(m, List.of()).forEach(t -> naRede.add(t.semente()));
				assertEquals(esperados, naRede, "os trilhos de pátio que a rede entrega para " + m);
				int r = m.raio() + 1500;
				List<Trecho> rodovias = p.trechosPerto(m.x() - r, m.z() - r, m.x() + r, m.z() + r, 0);
				for (Patio pt : dela) {
					patios++;
					assertEquals(m, pt.metropole());
					assertTrue(pt.vias().size() >= 1 && pt.vias().size() <= Ferrovias.VIAS_ATE, "vias: " + pt.vias().size());
					Perna eixo = pt.principal().pernas().get(0);
					double ax = eixo.x0() + 0.5;
					double az = eixo.z0() + 0.5;
					double bx = eixo.x1() + 0.5;
					double bz = eixo.z1() + 0.5;
					assertTrue(m.distancia(bx - 0.5, bz - 0.5) >= m.raio() + Ferrovias.PORTA - 2, "o para-choque dentro da cidade");
					double meia = Math.max(pt.meiaEsquerda(), pt.meiaDireita());
					// o tronco: a principal continuada reta para fora da garganta, plano em H, papel PATIO, ordem 0
					int[] ponta = pt.pontaDoTronco();
					if (pt.tronco() != null) {
						troncos++;
						Trilho tr = pt.tronco();
						Perna pe = tr.pernas().get(0);
						assertEquals(1, tr.pernas().size());
						assertArrayEquals(pt.garganta(), new int[] {pe.x0(), pe.z0()}, "o tronco não começa na garganta");
						assertEquals(4 * pt.rumo(), pe.rumo(), "o tronco não segue o rumo do pátio");
						assertTrue(tr.papel() == Papel.PATIO && tr.ordem() == 0 && tr.alturaA() == pt.H() && tr.alturaB() == pt.H());
						assertTrue(pe.comprimento() <= Ferrovias.TRONCO_MAXIMO + 1, "tronco de " + pe.comprimento());
					}
					for (Trecho t : rodovias) {
						for (int i = 0; i < t.xs().length; i++) {
							double d = Roteador.distanciaAoSegmento(t.xs()[i], t.zs()[i], ax, az, bx, bz);
							assertTrue(d >= Ferrovias.LONGE_DA_RODOVIA + meia - 1e-6, "rodovia a " + d + " do pátio de " + m);
							double dt = Roteador.distanciaAoSegmento(t.xs()[i], t.zs()[i], ax, az, ponta[0] + 0.5, ponta[1] + 0.5);
							assertTrue(dt >= Ferrovias.LONGE_DA_RODOVIA + Ferrovias.MEIA_LARGURA - 1e-6, "rodovia a " + dt + " do tronco de " + m);
						}
						if (t.a().equals(m) || t.b().equals(m)) {
							// a saída da rodovia, medida em raio + PORTA
							int n = t.xs().length;
							for (int i = 0; i < n; i++) {
								int k = t.a().equals(m) ? i : n - 1 - i;
								if (m.distancia(t.xs()[k], t.zs()[k]) >= m.raio() + Ferrovias.PORTA) {
									double ang = Math.toDegrees(Math.atan2(t.zs()[k] - m.z(), t.xs()[k] - m.x()));
									assertTrue(Ferrovias.diferenca(ang, pt.rumo() * 45.0) >= Ferrovias.ANGULO_DAS_SAIDAS, "pátio na saída da rodovia");
									break;
								}
							}
						}
					}
					// as vias laterais: paralelas à principal, no lado certo, cada uma saindo da anterior
					for (Trilho via : pt.vias()) {
						Perna fim = via.pernas().get(via.pernas().size() - 1);
						assertEquals(eixo.rumo(), fim.rumo(), "a via lateral termina paralela");
						Povoados.Posicao pos = Povoados.posicao(pt.principal().trecho(), fim.x1() + 0.5, fim.z1() + 0.5);
						assertTrue(Math.abs(pos.lado()) <= meia - Ferrovias.MEIA_LARGURA + 1e-6, "via lateral fora da meia largura");
						assertTrue(pos.lado() > 0 ? pos.lado() <= pt.meiaDireita() : -pos.lado() <= pt.meiaEsquerda(), "via do lado errado");
						assertNotNull(via.mae());
						Povoados.Posicao naMae = Povoados.posicao(via.mae().trecho(), via.pernas().get(0).x0() + 0.5, via.pernas().get(0).z0() + 0.5);
						assertEquals(0, naMae.lado(), 1e-6, "a agulha fora da mãe");
						assertEquals(via.agulha(), naMae.estacao(), 1e-6, "a estação da agulha");
					}
				}
			}
		}
		assertTrue(patios > 60, "só " + patios + " pátios");
		assertTrue(troncos > 20, "só " + troncos + " troncos");
	}

	/**
	 * Os trilhos de pátio que a REDE entrega (o trilhosPerto da área: o que a construção e o mapa recebem), por metrópole
	 * da área. Cada um sobe pela mãe até a via principal (ordem 1), achada pela porta (a raio + PORTA do centro, num dos 8
	 * rumos), ou até o tronco (ordem 0), achado pela garganta onde ele começa. Os das metrópoles de fora da área ficam de
	 * fora (a porta de uma metrópole da área fica sempre dentro dela: o centro fica a 764 ou mais da borda).
	 */
	private static Map<Povoado, List<Trilho>> patiosDaRede(Mundo w) {
		Map<Long, Povoado> porPorta = new HashMap<>();
		Map<Long, Povoado> porGarganta = new HashMap<>();
		for (Povoado m : w.metropoles()) {
			for (int k = 0; k < 8; k++) {
				int[] p = Ferrovias.porta(m, k, m.raio() + Ferrovias.PORTA);
				int[] g = Ferrovias.garganta(m, k);
				porPorta.put(Desenho.chave(p[0], p[1]), m);
				porGarganta.put(Desenho.chave(g[0], g[1]), m);
			}
		}
		Map<Povoado, List<Trilho>> saida = new HashMap<>();
		for (Trilho t : w.trilhos()) {
			if (t.papel() != Papel.PATIO) {
				continue;
			}
			Trilho raiz = t;
			while (raiz.mae() != null) {
				raiz = raiz.mae();
			}
			Perna e = raiz.pernas().get(0);
			Povoado m = raiz.ordem() == 1 ? porPorta.get(Desenho.chave(e.x1(), e.z1())) : porGarganta.get(Desenho.chave(e.x0(), e.z0()));
			if (m != null) {
				saida.computeIfAbsent(m, x -> new ArrayList<>()).add(t);
			}
		}
		return saida;
	}

	/**
	 * Nenhuma linha nem ramal passa em cima de um pátio que não é o seu (o corpo, as laterais e o tronco): a menos de
	 * 2·MEIA_LARGURA + 4 do eixo de um trilho de pátio os lastros se tocam, e o cruzamento com o pátio não vira passagem
	 * nenhuma (o PerfilDoTrilho ignora o PATIO). A linha só encosta no pátio das duas pontas dela; o ramal, em nenhum. É o
	 * que a busca dos nós da rota (com o ALCANCE_DO_PATIO) e a trava seguram.
	 */
	@Test
	void nenhumaViaPassaEmCimaDeOutroPatio() {
		double longe = 2 * Ferrovias.MEIA_LARGURA + 4;
		// a medida olha até 512 blocos da caixa do pátio
		double perto = 512;
		double menor = Double.MAX_VALUE;
		int vias = 0;
		for (Mundo w : MUNDOS) {
			List<Trilho> doPatio = w.trilhos().stream().filter(t -> t.papel() == Papel.PATIO).toList();
			List<double[]> caixas = new ArrayList<>();
			for (Trilho o : doPatio) {
				caixas.add(caixa(o.trecho()));
			}
			for (Trilho t : w.trilhos()) {
				if (t.papel() == Papel.PATIO) {
					continue;
				}
				vias++;
				Set<Long> seus = new HashSet<>();
				if (t.papel() == Papel.LINHA) {
					for (boolean a : new boolean[] {true, false}) {
						Patio pt = w.ferrovias().patio(achaPonta(w, t, a));
						if (pt != null) {
							pt.trilhos().forEach(o -> seus.add(o.semente()));
						}
					}
				}
				Trecho tr = t.trecho();
				double[] ct = caixa(tr);
				for (int i = 0; i < doPatio.size(); i++) {
					double[] co = caixas.get(i);
					if (seus.contains(doPatio.get(i).semente()) || ct[2] < co[0] - perto || ct[0] > co[2] + perto || ct[3] < co[1] - perto
							|| ct[1] > co[3] + perto) {
						continue;
					}
					for (int k = 0; k < tr.xs().length; k++) {
						double x = tr.xs()[k];
						double z = tr.zs()[k];
						if (x < co[0] - perto || x > co[2] + perto || z < co[1] - perto || z > co[3] + perto) {
							continue;
						}
						double d = Math.abs(Povoados.posicao(doPatio.get(i).trecho(), x, z).lado());
						menor = Math.min(menor, d);
						assertTrue(d >= longe - 1e-6, t.papel() + " a " + d + " de um trilho de pátio que não é o dela, em " + x + "," + z);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d linhas e ramais; o ponto mais perto de um pátio que não é o seu: %.0f blocos (até 512)%n", vias,
				menor);
	}

	/**
	 * Todas as linhas de uma metrópole saem do pátio dela: cada ponta da linha fica em cima do tronco (ou na garganta,
	 * sem tronco) do pátio da sua metrópole, e o tronco acaba na chave mais longe que tem linha (sem toco de trilho morto).
	 */
	@Test
	void cadaLinhaSaiDoTroncoDoPatioDaPonta() {
		int pontas = 0;
		int deLado = 0;
		int retas = 0;
		Map<Long, Double> maisLonge = new HashMap<>();
		Map<Long, Patio> patios = new HashMap<>();
		for (Mundo w : MUNDOS) {
			// só as metrópoles da área têm todas as linhas na lista (o tronco sem toco é conferido nelas)
			Set<Povoado> daArea = new HashSet<>(w.metropoles());
			for (Linha l : linhas(w)) {
				for (boolean a : new boolean[] {true, false}) {
					Povoado m = a ? l.de() : l.ate();
					Patio pt = w.ferrovias().patio(m);
					assertNotNull(pt, "a linha sai de " + m + ", que ficou sem pátio");
					List<Perna> pernas = l.trilho().pernas();
					Perna ponta = a ? pernas.get(0) : pernas.get(pernas.size() - 1);
					int px = a ? ponta.x0() : ponta.x1();
					int pz = a ? ponta.z0() : ponta.z1();
					int[] g = pt.garganta();
					int[] u = Roteador.RUMO[pt.rumo()];
					// em cima do eixo do tronco: (ponta − garganta) = j·u, com 0 ≤ j ≤ o comprimento do tronco
					int j = u[0] != 0 ? (px - g[0]) / u[0] : (pz - g[1]) / u[1];
					assertTrue(px == g[0] + u[0] * j && pz == g[1] + u[1] * j, "a ponta da linha fora do eixo do tronco de " + m);
					int fim = pt.tronco() == null ? 0 : pt.tronco().pernas().get(0).passos();
					assertTrue(j >= 0 && j <= fim, "a ponta da linha fora do tronco de " + m + ": " + j + " de " + fim);
					// a chave de lado: um passo reto em cima do tronco e a corda; a agulha fica um passo depois da ponta
					Perna depois = pernas.size() < 2 ? null : a ? pernas.get(1) : pernas.get(pernas.size() - 2);
					boolean lado = ponta.octilinear() && ponta.passos() == 1 && depois != null && !depois.octilinear();
					int agulha = lado ? j + 1 : j;
					if (lado) {
						deLado++;
						assertEquals(a ? 4 * pt.rumo() : 4 * ((pt.rumo() + 4) & 7), ponta.rumo(), "o passo reto não segue o tronco");
					} else {
						retas++;
						assertTrue(j == fim, "a linha reta não começa na ponta do tronco de " + m);
					}
					if (daArea.contains(m)) {
						maisLonge.merge(pt.semente(), (double) agulha, Math::max);
						patios.put(pt.semente(), pt);
					}
					pontas++;
				}
			}
		}
		for (Patio pt : patios.values()) {
			int fim = pt.tronco() == null ? 0 : pt.tronco().pernas().get(0).passos();
			assertEquals(fim, maisLonge.get(pt.semente()), 1e-9, "o tronco de " + pt.metropole() + " passa da última chave");
		}
		System.out.printf(Locale.ROOT, "[medida] %d pontas de linha: %d por chave de lado, %d retas (pela ponta do tronco ou pela garganta)%n", pontas,
				deLado, retas);
		assertTrue(deLado > 20, "só " + deLado + " chaves de lado");
	}

	/**
	 * A chave de lado parece uma agulha (trilho.md, "A agulha"): na coluna da agulha, a dona é a linha, com a dobra (o
	 * passo reto antes da corda); o tronco perde as primeiras colunas depois dela (LINHA > PATIO) e volta a ser dono logo
	 * depois, se ele continua.
	 */
	@Test
	void aChaveDeLadoEUmaAgulha() {
		int chaves = 0;
		for (Mundo w : MUNDOS) {
			for (Linha l : linhas(w)) {
				List<Perna> pernas = l.trilho().pernas();
				for (boolean a : new boolean[] {true, false}) {
					Patio pt = w.ferrovias().patio(a ? l.de() : l.ate());
					Perna ponta = a ? pernas.get(0) : pernas.get(pernas.size() - 1);
					Perna corda = a ? pernas.get(1) : pernas.get(pernas.size() - 2);
					if (!(ponta.octilinear() && ponta.passos() == 1 && !corda.octilinear())) {
						continue;
					}
					chaves++;
					int d = Math.floorMod(corda.rumo() - ponta.rumo(), 32);
					assertTrue(d == 1 || d == 31, "a corda da chave não é a vizinha do rumo do tronco");
					int ax = a ? ponta.x1() : ponta.x0();
					int az = a ? ponta.z1() : ponta.z0();
					Map<Long, Desenho.Dono> donos = Desenho.donos(List.of(pt.tronco(), l.trilho()), ax - 12, az - 12, ax + 12, az + 12);
					Desenho.Dono naAgulha = donos.get(Desenho.chave(ax, az));
					assertNotNull(naAgulha);
					assertEquals(l.trilho().semente(), naAgulha.trilho(), "a coluna da agulha não é da linha");
					assertTrue(naAgulha.dobra() >= 0, "a coluna da agulha sem a dobra");
					// o tronco que segue, para fora: perde 2 ou 3 colunas e volta a ser dono antes da 5ª
					int[] u = Roteador.RUMO[pt.rumo()];
					int fim = pt.tronco().pernas().get(0).passos();
					int[] g = pt.garganta();
					int j = u[0] != 0 ? (ax - g[0]) / u[0] : (az - g[1]) / u[1];
					if (j + 5 <= fim) {
						Desenho.Dono quinta = donos.get(Desenho.chave(ax + 5 * u[0], az + 5 * u[1]));
						assertEquals(pt.tronco().semente(), quinta.trilho(), "o tronco não volta depois da agulha");
						Desenho.Dono primeira = donos.get(Desenho.chave(ax + u[0], az + u[1]));
						assertEquals(l.trilho().semente(), primeira.trilho(), "a agulha não comeu a coluna seguinte do tronco");
					}
				}
			}
		}
		assertTrue(chaves > 20, "só " + chaves + " chaves");
	}

	/**
	 * Duas vias nunca correm lado a lado a 3-12 blocos por muito tempo (leria como erro): para cada par de trilhos (as
	 * linhas, os ramais e os troncos), o trecho mais comprido em que um corre a 3-12 blocos do outro, paralelo a menos de
	 * 10°, tem no máximo 48 blocos (perto da agulha de uma chave a curva corre colada uns 10 a 30).
	 */
	@Test
	void duasViasNuncaCorremColadas() {
		double maior = 0;
		int pares = 0;
		for (Mundo w : MUNDOS) {
			List<Trilho> vias = w.trilhos().stream().filter(t -> t.papel() != Papel.PATIO || t.ordem() == 0).toList();
			List<double[]> caixas = new ArrayList<>();
			for (Trilho t : vias) {
				caixas.add(caixa(t.trecho()));
			}
			for (int i = 0; i < vias.size(); i++) {
				for (int j = 0; j < vias.size(); j++) {
					double[] cb = caixas.get(j);
					double[] ca = caixas.get(i);
					if (i == j || ca[2] < cb[0] - 13 || ca[0] > cb[2] + 13 || ca[3] < cb[1] - 13 || ca[1] > cb[3] + 13) {
						continue;
					}
					Trecho ta = vias.get(i).trecho();
					Trecho tb = vias.get(j).trecho();
					double comeco = -1;
					double aqui = 0;
					for (int k = 0; k < ta.xs().length; k++) {
						double x = ta.xs()[k];
						double z = ta.zs()[k];
						boolean colado = false;
						if (x > cb[0] - 13 && x < cb[2] + 13 && z > cb[1] - 13 && z < cb[3] + 13) {
							Povoados.Posicao pos = Povoados.posicao(tb, x, z);
							double[] dir = Povoados.direcaoNaEstacao(ta, ta.s()[k]);
							double cos = Math.abs(dir[0] * pos.dirX() + dir[1] * pos.dirZ());
							colado = Math.abs(pos.lado()) >= 3 && Math.abs(pos.lado()) <= 12 && cos > Math.cos(Math.toRadians(10));
						}
						if (colado) {
							comeco = comeco < 0 ? ta.s()[k] : comeco;
							aqui = Math.max(aqui, ta.s()[k] - comeco);
						} else {
							comeco = -1;
						}
					}
					if (aqui > 0) {
						pares++;
						maior = Math.max(maior, aqui);
					}
					assertTrue(aqui <= 48, vias.get(i).papel() + " corre colado a " + vias.get(j).papel() + " por " + aqui + " blocos, perto de "
							+ ta.xs()[0] + "," + ta.zs()[0]);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] vias lado a lado (3 a 12 blocos, paralelas): %d pares encostam, o maior trecho %.0f blocos%n", pares,
				maior);
	}

	/** A caixa {x0, z0, x1, z1} dos pontos do trecho. */
	private static double[] caixa(Trecho t) {
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (int i = 0; i < t.xs().length; i++) {
			c[0] = Math.min(c[0], t.xs()[i]);
			c[1] = Math.min(c[1], t.zs()[i]);
			c[2] = Math.max(c[2], t.xs()[i]);
			c[3] = Math.max(c[3], t.zs()[i]);
		}
		return c;
	}

	// ---------------------------------------------------------------------------------------- a densidade
	@Test
	void aDensidadeDaMalha() {
		int metropoles = 0;
		int comTrem = 0;
		int comPatio = 0;
		int patios = 0;
		int vilas = 0;
		int ramais = 0;
		int aoLado = 0;
		double km = 0;
		double kmPatio = 0;
		double kmRamal = 0;
		int linhas = 0;
		int ligacoes = 0;
		int saiu = 0;
		int pontasDeLinha = 0;
		int componentes = 0;
		int componentesPlanejados = 0;
		Map<Integer, Integer> porPatio = new java.util.TreeMap<>();
		double area = 0;
		for (Mundo w : MUNDOS) {
			area += (double) LADO * LADO / 1e6;
			Map<Long, Long> uniao = new HashMap<>();
			Map<Long, Long> uniaoPlanejada = new HashMap<>();
			Map<Povoado, List<Trilho>> daRede = patiosDaRede(w);
			for (Povoado m : w.metropoles()) {
				metropoles++;
				comTrem += w.ferrovias().comTrem(m) ? 1 : 0;
				int dela = 0;
				for (Povoado o : w.ferrovias().ligadas(m)) {
					ligacoes++;
					unir(uniaoPlanejada, m.semente(), o.semente());
					if (w.ferrovias().linha(m, o) != null) {
						saiu++;
						dela++;
						unir(uniao, m.semente(), o.semente());
					}
				}
				// os pátios contados na saída da rede (a via principal, uma por pátio) e os troncos: no máximo um de cada
				List<Trilho> naRede = daRede.getOrDefault(m, List.of());
				int n = (int) naRede.stream().filter(t -> t.ordem() == 1).count();
				int troncos = (int) naRede.stream().filter(t -> t.ordem() == 0).count();
				assertTrue(n <= 1 && troncos <= n, "a rede entrega " + n + " pátios e " + troncos + " troncos em " + m);
				patios += n;
				boolean temPatio = w.ferrovias().patio(m) != null;
				comPatio += temPatio ? 1 : 0;
				pontasDeLinha += temPatio ? dela : 0;
				if (temPatio) {
					porPatio.merge(dela, 1, Integer::sum);
				}
			}
			// as componentes da malha (contadas pelas metrópoles da área), com todas as ligações e só com as linhas que saíram
			Set<Long> raizes = new HashSet<>();
			Set<Long> raizesPlanejadas = new HashSet<>();
			for (Povoado m : w.metropoles()) {
				if (!w.ferrovias().ligadas(m).isEmpty()) {
					raizesPlanejadas.add(achar(uniaoPlanejada, m.semente()));
				}
				if (w.ferrovias().patio(m) != null) {
					raizes.add(achar(uniao, m.semente()));
				}
			}
			componentes += raizes.size();
			componentesPlanejados += raizesPlanejadas.size();
			for (Povoado v : w.vilas()) {
				vilas++;
				ramais += w.ferrovias().ramal(v) != null ? 1 : 0;
				aoLado += w.ferrovias().aoLado(v) != null ? 1 : 0;
			}
			for (Trilho t : w.trilhos()) {
				double dentro = metrosDentro(t.trecho()) / 1000;
				if (t.papel() == Papel.LINHA) {
					km += dentro;
					linhas++;
				} else if (t.papel() == Papel.PATIO) {
					kmPatio += dentro;
				} else {
					kmRamal += dentro;
				}
			}
		}
		double fracao = (double) comPatio / metropoles;
		double porMetropole = (double) patios / metropoles;
		System.out.printf(Locale.ROOT,
				"[medida] %d mundos de %.0f km²: %d metrópoles, %.1f%% com trem, %.1f%% com pátio (%.2f pátios por metrópole com pátio, %.2f por "
						+ "metrópole); %d ligações (das duas pontas), %.1f%% sem linha; %d linhas; %.2f linhas por metrópole com pátio; %.2f km de "
						+ "linha, %.2f de pátio e %.2f de ramal por 100 km²; %d vilas, %.1f%% com ramal, %.1f%% ao lado%n",
				MUNDOS.size(), area / MUNDOS.size(), metropoles, 100.0 * comTrem / metropoles, 100 * fracao, (double) patios / Math.max(1, comPatio),
				porMetropole, ligacoes, 100.0 * (ligacoes - saiu) / Math.max(1, ligacoes), linhas, (double) pontasDeLinha / Math.max(1, comPatio),
				100 * km / area, 100 * kmPatio / area, 100 * kmRamal / area, vilas, 100.0 * ramais / vilas, 100.0 * aoLado / vilas);
		System.out.printf(Locale.ROOT, "[medida] metrópoles com pátio pelo número de linhas: %s; pedaços da malha: %d com todas as ligações, %d com as "
				+ "linhas que saíram%n", porPatio, componentesPlanejados, componentes);
		// o pedido do dono (D2 e a rodada 2, 07/10/2026): cerca de 3 pátios a cada 10 metrópoles, um pátio por metrópole. Os
		// pátios saem da rede (o trilhosPerto) e as metrópoles com pátio do patio(m): as duas contas têm de bater
		assertTrue(fracao >= 0.25 && fracao <= 0.35, "metrópoles com pátio: " + fracao);
		assertEquals(comPatio, patios, "os pátios que a rede entrega e as metrópoles com pátio");
		assertTrue(porMetropole <= 0.35, "pátios por metrópole: " + porMetropole);
		double kmPor100 = 100 * (km + kmPatio + kmRamal) / area;
		assertTrue(kmPor100 >= 2 && kmPor100 <= 6, "km de trilho por 100 km²: " + kmPor100);
		assertTrue(ramais > 0 && 100.0 * ramais / vilas <= 8, "vilas com ramal: " + ramais);
		assertTrue(ligacoes - saiu <= 0.06 * ligacoes, "ligações sem linha: " + (ligacoes - saiu) + " de " + ligacoes);
	}

	private static long achar(Map<Long, Long> uniao, long a) {
		long r = a;
		while (uniao.containsKey(r) && uniao.get(r) != r) {
			r = uniao.get(r);
		}
		return r;
	}

	private static void unir(Map<Long, Long> uniao, long a, long b) {
		long ra = achar(uniao, a);
		long rb = achar(uniao, b);
		if (ra != rb) {
			uniao.put(ra, rb);
		}
	}

	/** Os metros do trecho dentro da área medida (pelo meio de cada segmento). */
	private static double metrosDentro(Trecho t) {
		double m = 0;
		for (int i = 0; i + 1 < t.xs().length; i++) {
			double x = (t.xs()[i] + t.xs()[i + 1]) / 2;
			double z = (t.zs()[i] + t.zs()[i + 1]) / 2;
			if (x >= 0 && x < LADO && z >= 0 && z < LADO) {
				m += t.s()[i + 1] - t.s()[i];
			}
		}
		return m;
	}

	@Test
	void aLinhaNaoCorreColadaNaRodovia() {
		// plano §3.9: os km de trilho a menos de 30 de uma rodovia (fora da zona de um cruzamento) ficam em até 1%
		double total = 0;
		double colado = 0;
		for (Mundo w : MUNDOS) {
			for (Trilho t : w.trilhos()) {
				if (t.papel() == Papel.PATIO) {
					continue;
				}
				Trecho tr = t.trecho();
				int x0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE;
				for (int i = 0; i < tr.xs().length; i++) {
					x0 = Math.min(x0, (int) tr.xs()[i]);
					z0 = Math.min(z0, (int) tr.zs()[i]);
					x1 = Math.max(x1, (int) tr.xs()[i]);
					z1 = Math.max(z1, (int) tr.zs()[i]);
				}
				List<Trecho> rodovias = w.povoados().trechosPerto(x0, z0, x1, z1, 40);
				List<double[]> cruzamentos = new ArrayList<>();
				for (Trecho r : rodovias) {
					cruzamentos.addAll(Ferrovias.cortes(tr, r));
				}
				for (int i = 0; i + 1 < tr.xs().length; i++) {
					double x = (tr.xs()[i] + tr.xs()[i + 1]) / 2;
					double z = (tr.zs()[i] + tr.zs()[i + 1]) / 2;
					double s = (tr.s()[i] + tr.s()[i + 1]) / 2;
					double l = tr.s()[i + 1] - tr.s()[i];
					total += l;
					boolean naPassagem = false;
					for (double[] c : cruzamentos) {
						double sen = Math.max(0.1, Math.sin(Math.toRadians(c[4])));
						naPassagem |= Math.abs(s - c[0]) < 30 / sen + 8;
					}
					if (naPassagem) {
						continue;
					}
					for (Trecho r : rodovias) {
						Povoados.Posicao pos = Povoados.posicao(r, x, z);
						if (pos != null && Math.abs(pos.lado()) < 30) {
							colado += l;
							break;
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] trilho a menos de 30 de uma rodovia, fora dos cruzamentos: %.2f%% de %.0f km%n", 100 * colado / total,
				total / 1000);
		assertTrue(colado <= 0.01 * total, "trilho colado na rodovia: " + 100 * colado / total + "%");
	}

	@Test
	void oRamalSaiDaLinhaEChegaNaVila() {
		int ramais = 0;
		for (Mundo w : MUNDOS) {
			for (Povoado v : w.vilas()) {
				Trilho r = w.ferrovias().ramal(v);
				if (r == null) {
					continue;
				}
				ramais++;
				Trecho t = r.trecho();
				// começa em cima da mãe, na agulha
				Povoados.Posicao naMae = Povoados.posicao(r.mae().trecho(), t.xs()[0], t.zs()[0]);
				assertEquals(0, naMae.lado(), 1e-6, "o ramal não sai da linha");
				assertEquals(r.agulha(), naMae.estacao(), 1e-6, "a estação da agulha");
				// a primeira perna é a corda que sai da reta da mãe
				assertFalse(r.pernas().get(0).octilinear(), "o ramal sai reto, sem a corda");
				// termina a raio + PORTA da vila, no eixo cardeal (deslizado até DESLIZE_DA_PORTA de lado), com a plataforma reta
				Perna ultima = r.pernas().get(r.pernas().size() - 1);
				assertTrue(ultima.octilinear() && ultima.rumo() % 8 == 0, "a plataforma não é cardeal");
				int[] u = Roteador.vetor(ultima.rumo() + 16);
				double ex = ultima.x1() - v.x();
				double ez = ultima.z1() - v.z();
				assertEquals(v.raio() + Ferrovias.PORTA, ex * u[0] + ez * u[1], 1.0, "o fim do ramal");
				assertTrue(Math.abs(-ex * u[1] + ez * u[0]) <= Ferrovias.DESLIZE_DA_PORTA + 1, "a porta deslizou demais");
				assertTrue(ultima.comprimento() >= Ferrovias.PLATAFORMA, "a plataforma tem " + ultima.comprimento());
				assertTrue(Double.isNaN(r.alturaA()) && !Double.isNaN(r.alturaB()));
			}
		}
		assertTrue(ramais > 5, "só " + ramais + " ramais");
	}

	@Test
	void trilhoContraTrilhoERaroEFicaCortado() {
		// o trilho de menos prioridade (Desenho.PRIORIDADE) fica CORTADA onde cruza outro; a mãe e o ramal na agulha não contam.
		// Na malha medida não há nenhum, e o laço não confere nada: o caminho da CORTADA é conferido com trilhos de mentira no
		// PerfilDoTrilhoTest.oTrilhoContraTrilhoFicaCortadoSoNoDeMenosPrioridade
		int cruzamentos = 0;
		double km = 0;
		for (Mundo w : MUNDOS) {
			PerfilDoTrilho pt = new PerfilDoTrilho(new Greide((x, z) -> 64), w.povoados(), w.ferrovias());
			List<Trilho> vias = w.trilhos().stream().filter(t -> t.papel() != Papel.PATIO).toList();
			for (Trilho t : vias) {
				km += metrosDentro(t.trecho()) / 1000;
			}
			for (int i = 0; i < vias.size(); i++) {
				for (int j = i + 1; j < vias.size(); j++) {
					Trilho a = vias.get(i);
					Trilho b = vias.get(j);
					Trilho menor = Desenho.PRIORIDADE.compare(a, b) > 0 ? a : b;
					Trilho maior = menor == a ? b : a;
					for (double[] c : Ferrovias.cortes(menor.trecho(), maior.trecho())) {
						boolean agulha = menor.mae() != null && menor.mae().semente() == maior.semente() && c[0] < 80;
						if (agulha) {
							continue;
						}
						cruzamentos++;
						System.out.printf(Locale.ROOT, "[medida]   trilho x trilho em %.0f,%.0f: %s (%d) x %s (%d), θ %.0f°, s %.0f de %.0f%n", c[2], c[3],
								menor.papel(), menor.semente() % 1000, maior.papel(), maior.semente() % 1000, c[4], c[0], menor.trecho().comprimento());
						boolean cortada = pt.passagens(menor).stream()
								.anyMatch(pa -> pa.tipo() == PerfilDoTrilho.Tipo.CORTADA && Math.abs(pa.cruzamento().sTrilho() - c[0]) < 2);
						assertTrue(cortada, "o cruzamento de trilhos em " + c[2] + "," + c[3] + " não ficou CORTADA");
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] trilho contra trilho: %d cruzamentos em %.0f km de linha e ramal%n", cruzamentos, km);
		// o juiz (seção 13, teste 10): no máximo 1 por 1.000 km
		assertTrue(cruzamentos <= km / 1000, "trilho contra trilho demais: " + cruzamentos);
	}

	@Test
	void osCanaisSaoUnicosENaFaixaDaFerrovia() {
		Set<String> vistos = new HashSet<>();
		for (long[] par : Ferrovias.CANAIS) {
			assertTrue(vistos.add(par[0] + ":" + par[1]), "par (sal, canal) repetido: " + par[1]);
			assertTrue(par[1] >= 1000 && par[1] <= 1099, "canal fora da faixa da ferrovia (1000 a 1099): " + par[1]);
		}
		Set<Long> canais = new HashSet<>();
		for (long[] par : Ferrovias.CANAIS) {
			assertTrue(canais.add(par[1]), "o mesmo canal em dois sorteios: " + par[1]);
		}
	}
}
