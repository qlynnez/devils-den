package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.ObrasDoTrilho.Arrancado;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Ponte;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Tunel;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Zona;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Tipo;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Coluna;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Obra;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * As obras e o estrago de cada trilho (M4A1a, rodada 2): os canais (o par sal e canal nunca se repete, nem com os da
 * malha), as chances medidas em muitos trilhos de mentira (os pedaços arrancados, os dormentes, os soltos, a cobertura, a
 * treliça, o vão caído, a boca entulhada, o desabamento), a via inteira nas pontas e nas zonas de NÍVEL, e o vão caído
 * sem nada solto (o vizinho fica nos seus apoios).
 */
class ObrasDoTrilhoTest {
	private static final Povoados POVOADOS = new Povoados(42, (x, z) -> false);

	/** Uma linha reta de (0, 0) a (6000, 0), de semente dada, no chão dado, sem rodovia. */
	private static ObrasDoTrilho obras(long semente, Greide g, List<Trecho> rodovias) {
		Trilho t = PerfilDoTrilhoTest.trilho(semente, Papel.LINHA, null, 0, 65, 65, null, 0, 0, 6000, 0);
		PerfilDoTrilho p = new PerfilDoTrilho(g, (x0, z0, x1, z1, f) -> rodovias, (x0, z0, x1, z1, f) -> List.of());
		return ObrasDoTrilho.de(t, p.perfil(t), POVOADOS, g);
	}

	@Test
	void osCanaisNaoSeRepetem() {
		Set<String> pares = new HashSet<>();
		for (long[] c : Ferrovias.CANAIS) {
			pares.add(c[0] + ":" + c[1]);
		}
		for (long[] c : ObrasDoTrilho.CANAIS) {
			assertTrue(c[1] >= 1000 && c[1] <= 1099, "o canal " + c[1] + " fora da faixa da ferrovia");
			assertTrue(pares.add(c[0] + ":" + c[1]), "o par repetido " + c[0] + ", " + c[1]);
		}
		Set<Long> canais = new HashSet<>();
		for (long[] c : ObrasDoTrilho.CANAIS) {
			canais.add(c[1]);
		}
		for (long r : new long[] {ObrasDoTrilho.R_GUARDA, ObrasDoTrilho.R_REVESTIMENTO, ObrasDoTrilho.R_ENTULHO, ObrasDoTrilho.R_COBRE,
				ObrasDoTrilho.R_MONTE}) {
			assertTrue(r >= 1060 && r <= 1069 && canais.add(r), "o canal de ruído " + r);
		}
	}

	@Test
	void asChancesDoEstrago() {
		Greide g = new Greide((x, z) -> 64);
		int linhas = 400;
		int madeira = 0;
		long celulas = 0;
		long arrancados = 0;
		long soDormentes = 0;
		long comSoltos = 0;
		long celulasDeCobertura = 0;
		long cobertas = 0;
		for (int i = 0; i < linhas; i++) {
			ObrasDoTrilho o = obras(20_000 + i, g, List.of());
			madeira += o.madeira() ? 1 : 0;
			celulas += (long) Math.ceil(6000 / ObrasDoTrilho.CADA_ARRANCADO);
			for (Arrancado a : o.arrancados()) {
				arrancados++;
				soDormentes += a.soDormentes() ? 1 : 0;
				comSoltos += a.soltos() > 0 ? 1 : 0;
				assertTrue(a.soltos() == 0 || a.soltos() >= 2 && a.soltos() <= 6);
				assertTrue(a.s1() - a.s0() >= 8 && a.s1() - a.s0() <= 40);
			}
			for (double s = 0; s < 6000; s += ObrasDoTrilho.CADA_COBERTURA) {
				celulasDeCobertura++;
				cobertas += o.sorteDaCobertura(s) < ObrasDoTrilho.CHANCE_COBERTURA ? 1 : 0;
			}
			// a via inteira nas pontas
			for (double s = 0; s < ObrasDoTrilho.INTEIRO_NAS_PONTAS; s += 0.5) {
				assertNull(o.arrancado(s));
				assertNull(o.arrancado(6000 - s));
				assertEquals(0, o.cobre(s));
				assertEquals(0, o.cobre(6000 - s));
			}
		}
		double pa = (double) arrancados / celulas;
		double pd = (double) soDormentes / arrancados;
		double ps = (double) comSoltos / arrancados;
		double pc = (double) cobertas / celulasDeCobertura;
		double pm = (double) madeira / linhas;
		System.out.printf(Locale.ROOT,
				"[medida] o estrago em %d linhas de 6 km: %.1f%% das células de 120 com pedaço arrancado (%.1f%% com dormentes, %.1f%% com trilhos soltos), %.1f%% das células de 64 cobertas (antes do bioma), %.1f%% de madeira%n",
				linhas, 100 * pa, 100 * pd, 100 * ps, 100 * pc, 100 * pm);
		assertEquals(ObrasDoTrilho.CHANCE_ARRANCADO, pa, 0.03);
		assertEquals(ObrasDoTrilho.CHANCE_SO_DORMENTES, pd, 0.05);
		assertEquals(ObrasDoTrilho.CHANCE_SOLTOS, ps, 0.05);
		assertEquals(ObrasDoTrilho.CHANCE_COBERTURA, pc, 0.03);
		assertEquals(ObrasDoTrilho.CHANCE_MADEIRA, pm, 0.08);
	}

	@Test
	void naZonaDeNivelAViaFicaInteira() {
		Greide g = new Greide((x, z) -> 64);
		int zonas = 0;
		for (int i = 0; i < 60; i++) {
			Trecho r = PerfilDoTrilhoTest.rodovia(300 + i, 1000 + 70 * i, -2000, 1000 + 70 * i, 2000);
			ObrasDoTrilho o = obras(21_000 + i, g, List.of(r));
			for (Zona z : o.zonas()) {
				assertEquals(Tipo.NIVEL, z.tipo());
				zonas++;
				for (double s = z.sTrilho() - z.zona(); s <= z.sTrilho() + z.zona(); s += 0.5) {
					assertTrue(o.inteiro(s));
					assertNull(o.arrancado(s), "pedaço arrancado na passagem de nível");
					assertEquals(0, o.cobre(s));
				}
			}
		}
		assertEquals(60, zonas);
	}

	@Test
	void asPontesEOVaoCaido() {
		// o vale de 80 blocos: o viaduto de 32 a 96 blocos, numa perna reta (pode ser treliça). Mais estreito que 2 estações do
		// perfil (64), o vale não vira viaduto: é o pontilhão do leito, pelo chão de verdade (Trilhos)
		Greide vale = new Greide((x, z) -> Math.abs(x - 3000) < 40 ? 34 : 64);
		int elegiveis = 0;
		int trelicas = 0;
		int vaos = 0;
		int caidos = 0;
		for (int i = 0; i < 300; i++) {
			ObrasDoTrilho o = obras(22_000 + i, vale, List.of());
			assertEquals(1, o.pontes().size());
			Ponte p = o.pontes().get(0);
			assertFalse(p.sobreRodovia());
			if (p.s1() - p.s0() <= ObrasDoTrilho.TRELICA_ATE) {
				elegiveis++;
				trelicas += p.trelica() ? 1 : 0;
				assertEquals(0, p.eixo());
			}
			if (!p.trelica()) {
				assertTrue(p.pilares() >= 1 || p.s1() - p.s0() < ObrasDoTrilho.VAO_ATE * 1.5);
			}
			for (boolean c : p.caidos()) {
				vaos++;
				caidos += c ? 1 : 0;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as pontes do vale: %d de %d curtas e retas de treliça (%.0f%%); %d de %d vãos caídos (%.0f%%)%n", trelicas,
				elegiveis, 100.0 * trelicas / Math.max(1, elegiveis), caidos, vaos, 100.0 * caidos / Math.max(1, vaos));
		assertTrue(elegiveis > 100, "poucas pontes curtas: " + elegiveis);
		assertEquals(ObrasDoTrilho.CHANCE_TRELICA, (double) trelicas / elegiveis, 0.1);
		assertEquals(ObrasDoTrilho.CHANCE_VAO_CAIDO, (double) caidos / vaos, 0.07);
		// sobre a rodovia (POR_CIMA), nunca treliça nem vão caído
		Greide valeComRodovia = new Greide((x, z) -> Math.abs(x - 3000) < 25 ? 52 : 64);
		for (int i = 0; i < 60; i++) {
			ObrasDoTrilho o = obras(23_000 + i, valeComRodovia, List.of(PerfilDoTrilhoTest.rodovia(31, 3000, -2000, 3000, 2000)));
			for (Ponte p : o.pontes()) {
				if (p.sobreRodovia()) {
					assertFalse(p.trelica());
					for (boolean c : p.caidos()) {
						assertFalse(c, "vão caído sobre a rodovia");
					}
				}
			}
		}
		// debaixo da ponte da rodovia (POR_BAIXO, a ravina que as duas atravessam), também não (⛑ 07/10/2026, a revisão)
		Greide fosso = new Greide((x, z) -> Math.abs(x - 3000) < 60 && Math.abs(z) < 12 ? 44 : 64);
		int debaixo = 0;
		for (int i = 0; i < 60; i++) {
			ObrasDoTrilho o = obras(23_500 + i, fosso, List.of(PerfilDoTrilhoTest.rodovia(36, 3000, -2000, 3000, 2000)));
			for (Ponte p : o.pontes()) {
				boolean toca = false;
				for (Zona z : o.zonas()) {
					toca |= z.tipo() == Tipo.POR_BAIXO && z.sTrilho() + z.zona() >= p.s0() && z.sTrilho() - z.zona() <= p.s1();
				}
				if (!toca) {
					continue;
				}
				debaixo++;
				assertFalse(p.trelica(), "treliça debaixo da ponte da rodovia");
				for (boolean c : p.caidos()) {
					assertFalse(c, "vão caído debaixo da ponte da rodovia");
				}
			}
		}
		assertEquals(60, debaixo, "o viaduto debaixo da ponte da rodovia");
	}

	@Test
	void oVaoCaidoNaoDeixaNadaSolto() {
		Greide vale = new Greide((x, z) -> x >= 2000 && x < 2300 ? 34 : 64);
		int conferidos = 0;
		for (int i = 0; i < 80 && conferidos < 5; i++) {
			Trilho t = PerfilDoTrilhoTest.trilho(24_000 + i, Papel.LINHA, null, 0, 65, 65, null, 0, 0, 6000, 0);
			FerroviaNoChao f = PlanoDaFerroviaTest.noChao(vale, List.of(t), List.of());
			ObrasDoTrilho o = f.obras(t);
			Ponte p = o.pontes().get(0);
			boolean algum = false;
			for (boolean c : p.caidos()) {
				algum |= c;
			}
			if (!algum || p.trelica()) {
				continue;
			}
			conferidos++;
			for (int cx = (int) Math.floor(p.s0() / 16) - 1; cx <= (int) Math.floor(p.s1() / 16) + 1; cx++) {
				for (int cz = -1; cz <= 0; cz++) {
					for (Coluna c : PlanoDaFerrovia.doChunk(f, cx * 16, cz * 16, null).colunas()) {
						if (c.obra() != Obra.VIADUTO) {
							continue;
						}
						int v = p.vao(c.estacao());
						boolean dentroDoCaido = v >= 0 && p.caidos()[v] && c.estacao() > p.apoios()[v] + 1 && c.estacao() < p.apoios()[v + 1] - 1;
						assertEquals(dentroDoCaido, c.tem(PlanoDaFerrovia.CAIDO), "a coluna " + c.x() + ", " + c.z() + " no vão " + v);
						if (c.tem(PlanoDaFerrovia.CAIDO)) {
							assertFalse(c.dono(), "trilho no vão que caiu");
						}
						if (c.tem(PlanoDaFerrovia.PARTIDO)) {
							// a borda partida fica num apoio de dentro, ao lado do vão caído
							boolean ao = false;
							for (int k = 1; k + 1 < p.apoios().length; k++) {
								ao |= Math.abs(c.estacao() - p.apoios()[k]) <= 1 && (p.caidos()[k - 1] || p.caidos()[k]);
							}
							assertTrue(ao, "a borda partida longe do vão caído");
						}
					}
				}
			}
		}
		assertTrue(conferidos >= 3, "poucas pontes com vão caído: " + conferidos);
	}

	@Test
	void osTuneis() {
		Greide morro = new Greide((x, z) -> x >= 1000 && x < 5000 ? 104 : 64);
		int tuneis = 0;
		int bocas = 0;
		int entulhadas = 0;
		double tunelKm = 0;
		int desabamentos = 0;
		for (int i = 0; i < 200; i++) {
			ObrasDoTrilho o = obras(25_000 + i, morro, List.of());
			for (Tunel tu : o.tuneis()) {
				tuneis++;
				bocas += 2;
				entulhadas += (tu.entulhoA() > 0 ? 1 : 0) + (tu.entulhoB() > 0 ? 1 : 0);
				tunelKm += (tu.s1() - tu.s0()) / 1000;
				desabamentos += tu.desabamentos().size();
				assertTrue(!tu.tijolo() || o.madeira(), "túnel de tijolo numa linha de concreto");
				assertTrue(tu.nicho() >= ObrasDoTrilho.NICHO_DE && tu.nicho() <= ObrasDoTrilho.NICHO_ATE);
				for (double[] d : tu.desabamentos()) {
					assertTrue(d[0] > tu.s0() && d[1] < tu.s1());
					assertTrue(d[2] >= 2 && d[2] <= 4);
				}
			}
		}
		double porCelula = desabamentos / (tunelKm * 1000 / ObrasDoTrilho.CADA_DESABAMENTO);
		System.out.printf(Locale.ROOT, "[medida] %d túneis (%.1f km): %d de %d bocas entulhadas (%.0f%%), %.2f desabamentos por 200 blocos%n", tuneis,
				tunelKm, entulhadas, bocas, 100.0 * entulhadas / bocas, porCelula);
		assertEquals(200, tuneis);
		assertEquals(ObrasDoTrilho.CHANCE_BOCA_ENTULHADA, (double) entulhadas / bocas, 0.05);
		assertEquals(ObrasDoTrilho.CHANCE_DESABAMENTO, porCelula, 0.06);

		// o morro na ponta da linha: o túnel começa a menos de 80 blocos dela, e a via fica inteira ali (nem a boca
		// entulhada nem o desabamento; ⛑ 07/10/2026, a revisão)
		Greide naPonta = new Greide((x, z) -> x >= 20 && x < 1400 ? 104 : 64);
		int pertoDaPonta = 0;
		int fora = 0;
		for (int i = 0; i < 300; i++) {
			ObrasDoTrilho o = obras(26_000 + i, naPonta, List.of());
			double comprimento = o.trilho().trecho().comprimento();
			for (Tunel tu : o.tuneis()) {
				if (tu.s0() < ObrasDoTrilho.INTEIRO_NAS_PONTAS) {
					pertoDaPonta++;
					assertEquals(0, tu.entulhoA(), "a boca entulhada na ponta da linha");
				}
				for (double[] d : tu.desabamentos()) {
					assertTrue(d[0] > ObrasDoTrilho.INTEIRO_NAS_PONTAS && d[1] < comprimento - ObrasDoTrilho.INTEIRO_NAS_PONTAS,
							"o desabamento de " + d[0] + " a " + d[1] + " na ponta da linha");
					fora += d[0] < 200 ? 1 : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d túneis começando a menos de %.0f da ponta; %d desabamentos na primeira célula, todos depois dela%n",
				pertoDaPonta, ObrasDoTrilho.INTEIRO_NAS_PONTAS, fora);
		assertTrue(pertoDaPonta > 100, "poucos túneis perto da ponta: " + pertoDaPonta);
	}

	/**
	 * A boca entulhada fecha até o teto, na coroa e no ombro, em toda altura do lastro (no ombro, Y cai um bloco quando
	 * T mod 16 < 4): o monte do plano vai de Y até debaixo do teto da faixa (⛑ 07/10/2026, a revisão: sobravam 1 ou 2
	 * blocos de ar, e o jogador passava pelo ombro).
	 */
	@Test
	void aBocaEntulhadaFechaAteOTeto() {
		Greide morro = new Greide((x, z) -> x >= 1000 && x < 5000 ? 104 : 64);
		int bocas = 0;
		int colunas = 0;
		int ombroCaido = 0;
		for (int i = 0; i < 400 && bocas < 40; i++) {
			Trilho t = PerfilDoTrilhoTest.trilho(27_000 + i, Papel.LINHA, null, 0, 65, 65, null, 0, 0, 6000, 0);
			FerroviaNoChao f = PlanoDaFerroviaTest.noChao(morro, List.of(t), List.of());
			for (Tunel tu : f.obras(t).tuneis()) {
				for (int lado = 0; lado < 2; lado++) {
					double fundo = lado == 0 ? tu.entulhoA() : tu.entulhoB();
					if (fundo <= 0) {
						continue;
					}
					bocas++;
					// cheio na boca: até 'fundo' − 6 blocos para dentro (depois, o monte desce a 45°)
					double de = lado == 0 ? tu.s0() : tu.s1() - fundo + 6;
					double ate = lado == 0 ? tu.s0() + fundo - 6 : tu.s1();
					for (long[] ch : PlanoDaFerroviaTest.chunks(t, de - 2, ate + 2, 8)) {
						for (Coluna c : PlanoDaFerrovia.doChunk(f, (int) ch[0] * 16, (int) ch[1] * 16, null).colunas()) {
							if (c.obra() != Obra.TUNEL || c.estacao() < de || c.estacao() > ate || c.tem(PlanoDaFerrovia.BOCA_M)
									|| c.faixa() != PlanoDaFerrovia.Faixa.COROA && c.faixa() != PlanoDaFerrovia.Faixa.OMBRO) {
								continue;
							}
							assertTrue(c.tem(PlanoDaFerrovia.ENTULHO), "a boca sem entulho em " + c.x() + ", " + c.z());
							int y = Math.floorDiv(c.topo(), 16);
							assertEquals(PlanoDaFerrovia.tetoDoTunel(c.faixa(), c.topoDaVia()), y + c.extra(),
									"o entulho não chega no teto em " + c.x() + ", " + c.z() + " (" + c.faixa() + ", T = " + c.topoDaVia() + ")");
							colunas++;
							ombroCaido += c.faixa() == PlanoDaFerrovia.Faixa.OMBRO && y < Math.floorDiv(c.topoDaVia(), 16) ? 1 : 0;
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a boca entulhada: %d bocas, %d colunas cheias até o teto (%d do ombro com Y um bloco abaixo)%n", bocas,
				colunas, ombroCaido);
		assertTrue(bocas >= 20 && colunas > 100, "poucas bocas entulhadas: " + bocas + ", " + colunas);
	}
}
