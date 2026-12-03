package com.devilsden.ruinas.nether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * O CRITÉRIO DO ABRIGO, sem {@code Level} (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, 3.3 e 8.1): o teto, o céu 12, o
 * jogador a 16, a reserva a 2, a nota, as caixas que não cabem, a coluna de no máximo 17 células; a velocidade e o som sorteados.
 */
class AbrigoDoNetherTest {
	@Test
	void oLugarServe() {
		assertTrue(AbrigoDoNether.serve(12, true, 16.0, 2.0), "o céu 12, o jogador a 16, a reserva a 2");
		assertFalse(AbrigoDoNether.serve(13, true, 40.0, 9.0), "o céu 13 recusa");
		assertFalse(AbrigoDoNether.serve(0, false, 40.0, 9.0), "sem teto recusa");
		assertFalse(AbrigoDoNether.serve(0, true, 15.9, 9.0), "o jogador a 15,9 recusa");
		assertFalse(AbrigoDoNether.serve(0, true, 40.0, 1.9), "outra reserva a 1,9 recusa");
	}

	@Test
	void oTeto() {
		// o piglin (1,95: ceil 2) nos pés em y = 64: o mapa de alturas tem de passar de 66 (o teto em 66 dá o mapa 67)
		assertTrue(AbrigoDoNether.teto(67, 64, 1.95));
		assertFalse(AbrigoDoNether.teto(66, 64, 1.95), "o bloco em 65 é a cabeça dele: não é teto");
		assertFalse(AbrigoDoNether.teto(64, 64, 1.95), "a céu aberto: o mapa nos pés");
		// o wither (2,4: ceil 3)
		assertFalse(AbrigoDoNether.teto(67, 64, 2.4));
		assertTrue(AbrigoDoNether.teto(68, 64, 2.4));
	}

	@Test
	void aNota() {
		assertTrue(AbrigoDoNether.nota(3, 10.0, false, 0) < AbrigoDoNether.nota(4, 1.0, false, 0), "menos céu primeiro");
		assertTrue(AbrigoDoNether.nota(5, 4.0, false, 0) < AbrigoDoNether.nota(5, 9.0, false, 0), "depois, mais perto");
		assertEquals(AbrigoDoNether.nota(5, 12.0, false, 0), AbrigoDoNether.nota(6, 12.0, true, 0), 1e-9, "o disco do piglin vale 1 de céu");
		assertTrue(AbrigoDoNether.nota(6, 12.0, true, 0) < AbrigoDoNether.nota(6, 12.0, false, 0), "dentro do disco ganha");
		assertEquals(AbrigoDoNether.nota(5, 12.0, false, 7), AbrigoDoNether.nota(6, 12.0, false, 8), 1e-9, "a luz de bloco 8 vale 1 de céu");
	}

	@Test
	void quemCabeOnde() {
		// as caixas do EntityType (1.20.1): o piglin 0,6 x 1,95; o hoglin 1,3965 x 1,4; o wither 0,7 x 2,4
		assertTrue(AbrigoDoNether.cabe(0.6, 1.95, 1, 2), "o piglin na porta de 1 x 2");
		assertFalse(AbrigoDoNether.cabe(1.3965, 1.4, 1, 2), "o hoglin não cabe no vão de 1");
		assertTrue(AbrigoDoNether.cabe(1.3965, 1.4, 2, 2), "o hoglin no vão de 2");
		assertFalse(AbrigoDoNether.cabe(0.7, 2.4, 1, 2), "o wither não cabe no vão de 2 de altura");
		assertTrue(AbrigoDoNether.cabe(0.7, 2.4, 1, 3));
	}

	@Test
	void aColunaTemNoMaximo17Celulas() {
		int[] f = AbrigoDoNether.faixa(64, 200, -64);
		assertEquals(72, f[0]);
		assertEquals(56, f[1]);
		assertEquals(17, f[0] - f[1] + 1);
		// o mapa baixo corta em cima; o fundo do mundo corta embaixo
		int[] g = AbrigoDoNether.faixa(64, 66, -64);
		assertEquals(65, g[0]);
		int[] h = AbrigoDoNether.faixa(-60, 200, -64);
		assertEquals(-63, h[1]);
		for (int y = -64; y < 320; y += 7) {
			int[] k = AbrigoDoNether.faixa(y, y + 100, -64);
			assertTrue(k[0] - k[1] + 1 <= 17, "a coluna em " + y);
		}
	}

	// ---------------------------------------------------------------- a busca (a revisão da busca, 03/12/2026)

	/** A busca de antes: a coluna do mob e 11 sorteadas num disco de 16 (o {@code FugaDoNether.buscar} até 03/12/2026). */
	private static boolean buscaDeAntesAcha(java.util.Random r, double mx, double mz, int cx, int cz) {
		if (dentro(Mth_floor(mx), Mth_floor(mz), cx, cz)) {
			return true;
		}
		for (int k = 1; k < 12; k++) {
			double a = r.nextDouble() * Math.PI * 2.0;
			double d = Math.sqrt(r.nextDouble()) * 16;
			if (dentro(Mth_floor(mx + Math.cos(a) * d), Mth_floor(mz + Math.sin(a) * d), cx, cz)) {
				return true;
			}
		}
		return false;
	}

	/** A busca de agora: a coluna do mob e a grade de passo 5 numa fase sorteada (sem pistas). */
	private static boolean buscaDeAgoraAcha(java.util.Random r, double mx, double mz, int cx, int cz) {
		int bx = Mth_floor(mx);
		int bz = Mth_floor(mz);
		if (dentro(bx, bz, cx, cz)) {
			return true;
		}
		int[] g = AbrigoDoNether.grade(bx, bz, r.nextInt(5), r.nextInt(5));
		for (int k = 0; k < g.length; k += 2) {
			if (dentro(g[k], g[k + 1], cx, cz)) {
				return true;
			}
		}
		return false;
	}

	private static boolean dentro(int x, int z, int cx, int cz) {
		return Math.abs(x - cx) <= 2 && Math.abs(z - cz) <= 2;
	}

	private static int Mth_floor(double v) {
		return (int) Math.floor(v);
	}

	/**
	 * A chance de uma busca achar o miolo de um cômodo de 5 x 5 (as 25 colunas servem) com o centro a {@code dist} blocos do mob, num rumo e
	 * numa posição sorteados: {uma busca, alguma de 3 seguidas}, antes e agora.
	 */
	private static double[] chance(double dist, long semente) {
		java.util.Random r = new java.util.Random(semente);
		int n = 40_000;
		int antes1 = 0;
		int antes3 = 0;
		int agora1 = 0;
		int agora3 = 0;
		for (int k = 0; k < n; k++) {
			double mx = r.nextDouble() * 100;
			double mz = r.nextDouble() * 100;
			double a = r.nextDouble() * Math.PI * 2.0;
			int cx = Mth_floor(mx + Math.cos(a) * dist);
			int cz = Mth_floor(mz + Math.sin(a) * dist);
			boolean b1 = buscaDeAntesAcha(r, mx, mz, cx, cz);
			antes1 += b1 ? 1 : 0;
			antes3 += b1 || buscaDeAntesAcha(r, mx, mz, cx, cz) || buscaDeAntesAcha(r, mx, mz, cx, cz) ? 1 : 0;
			boolean g1 = buscaDeAgoraAcha(r, mx, mz, cx, cz);
			agora1 += g1 ? 1 : 0;
			agora3 += g1 || buscaDeAgoraAcha(r, mx, mz, cx, cz) || buscaDeAgoraAcha(r, mx, mz, cx, cz) ? 1 : 0;
		}
		return new double[] {antes1 / (double) n, antes3 / (double) n, agora1 / (double) n, agora3 / (double) n};
	}

	@Test
	void aBuscaAchaOComodo5x5() {
		double[] a10 = chance(10.0, 20261203L);
		double[] a16 = chance(16.0, 20261204L);
		String conta = String.format(java.util.Locale.ROOT,
				"o cômodo 5 x 5 a 10 blocos: antes %.1f%% numa busca, %.1f%% em 3 (erra as 3: %.1f%%); agora %.1f%% numa, %.1f%% em 3. "
						+ "A 16 blocos: antes %.1f%% numa, %.1f%% em 3; agora %.1f%% numa, %.1f%% em 3",
				100 * a10[0], 100 * a10[1], 100 * (1 - a10[1]), 100 * a10[2], 100 * a10[3], 100 * a16[0], 100 * a16[1], 100 * a16[2],
				100 * a16[3]);
		System.out.println("[busca] " + conta);
		// antes (o medido do agente de 03/12/2026: ~35% erravam as 3 primeiras)
		assertTrue(a10[0] > 0.2 && a10[0] < 0.4, conta);
		assertTrue(1 - a10[1] > 0.25 && 1 - a10[1] < 0.45, conta);
		// agora: o cômodo inteiro no disco nunca escapa; a 16, metade dele fica fora do disco (o caminho de 256 nós não passa dos 16) e a
		// metade de dentro tem ~12 colunas: a grade de 1 em 25 acha em ~46% (o teto dessa densidade é 12/25), o triplo de antes
		assertEquals(1.0, a10[2], 1e-9, conta);
		assertEquals(1.0, a10[3], 1e-9, conta);
		assertTrue(a16[2] > 0.4 && a16[3] > 0.8, conta);
		assertTrue(a16[2] > 2.5 * a16[0] && a16[3] > 2 * a16[1], conta);
	}

	@Test
	void aGradeDoPerto() {
		for (int fx = 0; fx < 5; fx++) {
			for (int fz = 0; fz < 5; fz++) {
				int[] g = AbrigoDoNether.grade(7, -3, fx, fz);
				int n = g.length / 2;
				assertTrue(n >= 29 && n <= 36, "as colunas da grade: " + n);
				int antes = -1;
				for (int k = 0; k < g.length; k += 2) {
					int dx = g[k] - 7;
					int dz = g[k + 1] + 3;
					int d2 = dx * dx + dz * dz;
					assertTrue(d2 > 0 && d2 <= 256, "dentro do disco de 16, sem a própria");
					assertTrue(d2 >= antes, "do perto para o longe");
					antes = d2;
					assertEquals(fx, Math.floorMod(g[k], 5));
					assertEquals(fz, Math.floorMod(g[k + 1], 5));
				}
			}
		}
	}

	@Test
	void aPistaDoVizinhoCaiNoComodo() {
		// de qualquer coluna de um cômodo 5 x 5 (a reserva do vizinho), alguma das 8 em volta, a 2 ou mais dela, cai dentro
		for (int px = -2; px <= 2; px++) {
			for (int pz = -2; pz <= 2; pz++) {
				boolean alguma = false;
				for (int[] o : AbrigoDoNether.EM_VOLTA_DA_PISTA) {
					boolean longeDaReserva = o[0] * o[0] + o[1] * o[1] >= 4;
					alguma |= longeDaReserva && dentro(px + o[0], pz + o[1], 0, 0);
				}
				assertTrue(alguma, "a reserva em " + px + ", " + pz);
			}
		}
	}

	@Test
	void aVelocidadeEOSomPorMob() {
		int tocam = 0;
		double min = 9;
		double max = 0;
		java.util.Set<Float> distintas = new java.util.HashSet<>();
		for (int h = -5000; h < 5000; h++) {
			float v = FugaDoNether.velocidade(h * 7919);
			assertTrue(v >= 1.15F - 1e-6 && v <= 1.40F + 1e-6, "a velocidade " + v);
			min = Math.min(min, v);
			max = Math.max(max, v);
			distintas.add(v);
			if (FugaDoNether.tocaOSom(h * 7919)) {
				tocam++;
			}
		}
		assertTrue(min < 1.17 && max > 1.38, "a faixa inteira: " + min + " a " + max);
		assertTrue(distintas.size() > 500, "nada com cara de padrão: " + distintas.size() + " velocidades");
		assertTrue(tocam > 6500 && tocam < 7500, "70% tocam o som: " + tocam + " de 10.000");
	}
}
