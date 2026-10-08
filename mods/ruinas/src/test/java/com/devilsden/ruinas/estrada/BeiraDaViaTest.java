package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.bloco.CamadaInclinada;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Caixa;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Peca;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Coluna;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Cruza;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Estado;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Faixa;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Obra;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Rodovia;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A BEIRA DA VIA (08/10/2026, o pendente das fotos finais do teste_m4n, docs/design/fotos/ajustes-m4a2/tr_so_lastro.png e
 * tr_rampa.png: o trilho, os dormentes e a laje do dono subiam lisos, mas as colunas de fora do dono, as vizinhas da coroa, o
 * ombro e a berma, continuavam nas camadas de 2 em 2 px, e na rampa cada degrau aparecia como uma marca escura atravessando a
 * beira do lastro, a intervalos). Agora essas colunas levam o lastro e o cascalho INCLINADOS (CamadaInclinada): o topo passa
 * pelos 4 cantos da coluna, e cada canto fica na altura que o plano dá ao PONTO dele (PlanoDaFerrovia.canto, pelo topo do
 * lastro contínuo do trilho ali).
 *
 * O teste confere o bloco (o estado, a superfície do jogo, a luz da via em todas as faces) e, no plano, que o topo de toda
 * coluna de lastro e de cascalho da beira emenda com o das vizinhas da mesma faixa (0 px em todo canto que elas dividem: ao
 * longo da via e na divisa dos blocos, em reta, diagonal e curva, no pátio, no túnel, no trecho só com o lastro, na passagem
 * cortada), que a beira de antes (as camadas, PlanoDaFerrovia.doChunk com 'beiraLisa' falso, só para a medida) tinha os
 * degraus de 2 px, que a beira fica abaixo da laje de todo dono que passa por cima dela, sem fresta debaixo da laje, e que a
 * seção não inverte (a coroa acima do ombro, o ombro acima da berma). E onde o Trilhos põe o que o plano manda (a revisão de
 * 08/10/2026): a coroa na ponte no bloco do plano, com o tabuleiro debaixo dela (Trilhos.naPilha), e o trilho solto da berma
 * nunca um bloco abaixo do cascalho inclinado (Trilhos.deitaNoInclinado), com a regra de antes medida junto. O metrô fica no
 * PlanoDoMetroTest (aBeiraDoMetroNaoTemDegrau).
 */
class BeiraDaViaTest {
	private static final int LADO = 40000;

	// ============================================================================================ o bloco
	/** O estado guarda os cantos: 65 padrões (um canto no mais baixo, os outros até 2 px acima), o nível de 1 a 16. */
	@Test
	void oEstadoGuardaOsCantos() {
		assertEquals(65, CantosDoLastro.PADROES);
		Set<String> vistos = new HashSet<>();
		int estados = 0;
		for (int n = CantosDoLastro.NIVEL_DE; n < CantosDoLastro.NIVEL_DE + CantosDoLastro.NIVEIS; n++) {
			for (int p = 0; p < CantosDoLastro.PADROES; p++) {
				int[] c = CantosDoLastro.noBloco(n, p);
				int menor = Math.min(Math.min(c[0], c[1]), Math.min(c[2], c[3])), maior = Math.max(Math.max(c[0], c[1]), Math.max(c[2], c[3]));
				assertEquals(n, menor);
				assertTrue(maior - menor <= CantosDoLastro.SUBIDA);
				assertEquals(maior, CantosDoLastro.topo(n, p));
				for (int y : new int[] {-4, 0, 3, 17}) {
					int[] a = {c[0] + 16 * y, c[1] + 16 * y, c[2] + 16 * y, c[3] + 16 * y};
					assertEquals(y, CantosDoLastro.linha(menor + 16 * y));
					assertEquals(n, CantosDoLastro.nivel(menor + 16 * y));
					assertEquals(p, CantosDoLastro.padraoDe(a));
				}
				if (n == 1) {
					assertTrue(vistos.add(Arrays.toString(CantosDoLastro.deltas(p))), "o padrão " + p + " repetido");
				}
				assertTrue(CantosDoLastro.topoDaOclusao(n) <= 15, "o nível " + n + " opaco");
				estados++;
			}
		}
		assertArrayEquals(new int[] {5, 7, 7, 6}, CantosDoLastro.aparados(new int[] {5, 9, 7, 6}));
		assertArrayEquals(new int[] {64, 65, 66, 65}, CantosDoLastro.aparados(new int[] {64, 65, 66, 65}));
		System.out.printf(Locale.ROOT, "[medida] o lastro inclinado: %d padrões, %d estados por bloco (o lastro e o cascalho: %d; a ~4 KB por estado, a conta"
				+ " da via, ~%.1f MB)%n", CantosDoLastro.PADROES, estados, 2 * estados, 2 * estados * 4 / 1024.0);
	}

	/**
	 * A superfície emenda com o vizinho: na aresta que dois inclinados dividem, só os dois cantos dela contam (a mesma reta dos
	 * dois lados); e o topo que o modelo desenha (os triângulos 0-1-2 e 2-3-0 da face de cima, a ordem do FaceInfo.UP) é o da
	 * conta CantosDoLastro.altura em todo ponto.
	 */
	@Test
	void aSuperficieEmendaComOVizinho() {
		SplittableRandom r = new SplittableRandom(808);
		int conferidos = 0;
		for (int i = 0; i < 2000; i++) {
			int[] a = cantos(r), b = cantos(r), c = cantos(r);
			// b a leste de a (os cantos 0 e 3 dele são o 1 e o 2 de a) e c ao sul (os cantos 0 e 1 dele são o 3 e o 2 de a)
			b[0] = a[1];
			b[3] = a[2];
			c[0] = a[3];
			c[1] = a[2];
			for (int k = 0; k <= 16; k++) {
				double t = k / 16.0;
				assertEquals(CantosDoLastro.altura(a, 1, t), CantosDoLastro.altura(b, 0, t), 1e-12);
				assertEquals(CantosDoLastro.altura(a, t, 1), CantosDoLastro.altura(c, t, 0), 1e-12);
				conferidos += 2;
			}
		}
		// o modelo: a face de cima de cada estado, partida como o jogo parte o quad
		for (int n = 1; n <= 16; n++) {
			for (int p = 0; p < CantosDoLastro.PADROES; p++) {
				CantosDoLastro.Face cima = CantosDoLastro.faces(n, p).get(0);
				assertEquals(CantosDoLastro.CIMA, cima.direcao());
				int[] k = CantosDoLastro.noBloco(n, p);
				for (int ix = 0; ix <= 8; ix++) {
					for (int iz = 0; iz <= 8; iz++) {
						double fx = ix / 8.0, fz = iz / 8.0;
						assertEquals(CantosDoLastro.altura(k, fx, fz), noQuad(cima.v(), 16 * fx, 16 * fz), 1e-9, n + " " + p + " em " + fx + ", " + fz);
						conferidos++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a superfície do inclinado: %d pontos conferidos (a aresta com o vizinho e os triângulos do jogo)%n", conferidos);
	}

	private static int[] cantos(SplittableRandom r) {
		int b = 60 + r.nextInt(10);
		return new int[] {b + r.nextInt(3), b + r.nextInt(3), b + r.nextInt(3), b + r.nextInt(3)};
	}

	/** A altura (px) do quad de cima no ponto (x, z), pelos triângulos que o jogo desenha: 0-1-2 e 2-3-0. */
	private static double noQuad(double[][] v, double x, double z) {
		double h = noTriangulo(v[0], v[1], v[2], x, z);
		return Double.isNaN(h) ? noTriangulo(v[2], v[3], v[0], x, z) : h;
	}

	private static double noTriangulo(double[] a, double[] b, double[] c, double x, double z) {
		double d = (b[2] - c[2]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[2] - c[2]);
		double l1 = ((b[2] - c[2]) * (x - c[0]) + (c[0] - b[0]) * (z - c[2])) / d;
		double l2 = ((c[2] - a[2]) * (x - c[0]) + (a[0] - c[0]) * (z - c[2])) / d;
		double l3 = 1 - l1 - l2;
		if (l1 < -1e-9 || l2 < -1e-9 || l3 < -1e-9) {
			return Double.NaN;
		}
		return l1 * a[1] + l2 * b[1] + l3 * c[1];
	}

	/** As direções do jogo (o get3DDataValue) e a normal de cada uma. */
	private static final int[][] NORMAL = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
	private static final int[] EIXO = {1, 1, 2, 2, 0, 0};

	/** FaceBakery.calculateFacing (1.20.1): a direção mais perto da normal dos vértices 0, 1 e 2 (em float, como o jogo guarda). */
	private static int facing(float[][] v) {
		double ax = v[0][0] - v[1][0], ay = v[0][1] - v[1][1], az = v[0][2] - v[1][2];
		double bx = v[2][0] - v[1][0], by = v[2][1] - v[1][1], bz = v[2][2] - v[1][2];
		double nx = by * az - bz * ay, ny = bz * ax - bx * az, nz = bx * ay - by * ax, l = Math.sqrt(nx * nx + ny * ny + nz * nz);
		int melhor = 1;
		double maior = 0;
		for (int d = 0; d < 6; d++) {
			double g = (nx * NORMAL[d][0] + ny * NORMAL[d][1] + nz * NORMAL[d][2]) / l;
			if (g >= 0 && g > maior) {
				maior = g;
				melhor = d;
			}
		}
		return melhor;
	}

	/**
	 * ModelBlockRenderer.calculateShape (1.20.1), o bit 0 (a regra do LuzDaViaTest): a face é rente (o jogo a acende pelo
	 * vizinho) quando é paralela ao eixo da direção (exato, em float) e fica no lado do bloco ou além, ou com a colisão cheia.
	 */
	private static boolean rente(float[][] v, int direcao, boolean cheio) {
		float min = Float.MAX_VALUE, max = -Float.MAX_VALUE;
		int e = EIXO[direcao];
		for (float[] p : v) {
			min = Math.min(min, p[e]);
			max = Math.max(max, p[e]);
		}
		if (min != max) {
			return false;
		}
		boolean positivo = NORMAL[direcao][e] > 0;
		return cheio || (positivo ? max > 0.9999F : min < 1.0E-4F);
	}

	private static float[][] emBloco(double[][] v) {
		float[][] f = new float[4][3];
		for (int i = 0; i < 4; i++) {
			for (int k = 0; k < 3; k++) {
				f[i][k] = (float) (v[i][k] / 16);
			}
		}
		return f;
	}

	/**
	 * A luz da beira vem do próprio bloco (a luz da via): em todos os estados, nenhuma face olha para baixo, a de cima olha
	 * para cima (a conta do jogo), e nenhum lado é rente, nem supondo a colisão cheia: o jogo acende os lados pela posição do
	 * bloco, que nunca é opaca (a oclusão cortada em 15 px). Sem a inclinação, todo lado seria rente (no lado do bloco: o
	 * vizinho, que na divisa pode ser a cama cheia de outra coluna, opaca, e a face sairia preta): o teste separa os dois.
	 * Os lados vão do pé (0) aos cantos de cima, e a UV não sai da textura.
	 */
	@Test
	void aLuzDaBeiraVemDoProprioBloco() {
		int faces = 0, lados = 0, rentesSemInclinar = 0;
		for (int n = 1; n <= 16; n++) {
			for (int p = 0; p < CantosDoLastro.PADROES; p++) {
				int[] k = CantosDoLastro.noBloco(n, p);
				List<CantosDoLastro.Face> fs = CantosDoLastro.faces(n, p);
				assertEquals(5, fs.size());
				for (CantosDoLastro.Face f : fs) {
					float[][] v = emBloco(f.v());
					for (double[] uv : f.uv()) {
						assertTrue(uv[0] >= 0 && uv[0] <= 16 && uv[1] >= 0 && uv[1] <= 16, "a UV fora da textura");
					}
					if (f.direcao() == CantosDoLastro.CIMA) {
						assertEquals(CantosDoLastro.CIMA, facing(v), "a face de cima de " + n + " " + p);
					} else {
						assertEquals(f.direcao(), facing(v), "o lado de " + n + " " + p);
						assertFalse(rente(v, f.direcao(), true), "o lado " + f.direcao() + " de " + n + " " + p + " é rente: o jogo o acenderia pelo vizinho");
						// os vértices 0 e 3 em cima, nos cantos; o 1 e o 2 no pé
						assertEquals(0, f.v()[1][1], 0);
						assertEquals(0, f.v()[2][1], 0);
						assertTrue(contem(k, f.v()[0][1]) && contem(k, f.v()[3][1]));
						// sem a inclinação (os vértices 0 e 1 de volta ao plano do 2 e do 3), rente
						double[][] reto = new double[4][];
						for (int i = 0; i < 4; i++) {
							reto[i] = f.v()[i].clone();
						}
						int e = EIXO[f.direcao()];
						reto[0][e] = reto[2][e];
						reto[1][e] = reto[2][e];
						rentesSemInclinar += rente(emBloco(reto), f.direcao(), false) ? 1 : 0;
						lados++;
					}
					faces++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a luz da beira: %d faces nos %d estados, %d lados, nenhum rente (sem a inclinação, %d rentes)%n", faces,
				16 * CantosDoLastro.PADROES, lados, rentesSemInclinar);
		assertEquals(lados, rentesSemInclinar, "sem a inclinação nem todo lado seria rente: o teste não separa nada");
	}

	private static boolean contem(int[] k, double y) {
		for (int c : k) {
			if (c == y) {
				return true;
			}
		}
		return false;
	}

	/** O bloco deixa a luz do céu descer (a posição dele acende os lados) e corta a oclusão: confere por reflexão, sem o jogo. */
	@Test
	void oBlocoDeixaALuzDoCeuDescer() {
		for (String nome : new String[] {"propagatesSkylightDown", "getOcclusionShape"}) {
			Method m = assertDoesNotThrow(() -> CamadaInclinada.class.getDeclaredMethod(nome, BlockState.class, BlockGetter.class, BlockPos.class),
					"a CamadaInclinada não sobrescreve o " + nome);
			assertTrue(java.lang.reflect.Modifier.isPublic(m.getModifiers()), nome);
		}
	}

	// ============================================================================================ o plano
	/** As colunas das rodovias de um chunk. */
	private interface ColunasDaRodovia {
		Rodovia[] doChunk(int x0, int z0);
	}

	/** Os planos dos chunks num jeito (a beira lisa ou a de antes), pedidos uma vez: as colunas pela posição. */
	private static final class Planos {
		private final FerroviaNoChao f;
		private final ColunasDaRodovia rodovias;
		private final boolean beiraLisa;
		private final Map<Long, Map<Long, Coluna>> porChunk = new HashMap<>();
		private final Map<Long, List<PlanoDaFerrovia.Solto>> soltosPorChunk = new HashMap<>();

		Planos(FerroviaNoChao f, ColunasDaRodovia rodovias, boolean beiraLisa) {
			this.f = f;
			this.rodovias = rodovias;
			this.beiraLisa = beiraLisa;
		}

		Map<Long, Coluna> chunk(int cx, int cz) {
			return this.porChunk.computeIfAbsent(Desenho.chave(cx, cz), k -> {
				Map<Long, Coluna> m = new LinkedHashMap<>();
				PlanoDaFerrovia.Plano p = PlanoDaFerrovia.doChunk(this.f, cx * 16, cz * 16, this.rodovias.doChunk(cx * 16, cz * 16), true, this.beiraLisa);
				for (Coluna c : p.colunas()) {
					m.put(Desenho.chave(c.x(), c.z()), c);
				}
				this.soltosPorChunk.put(k, p.soltos());
				return m;
			});
		}

		/** Os trilhos soltos do plano do chunk. */
		List<PlanoDaFerrovia.Solto> soltos(int cx, int cz) {
			this.chunk(cx, cz);
			return this.soltosPorChunk.get(Desenho.chave(cx, cz));
		}

		Coluna em(int x, int z) {
			return this.chunk(Math.floorDiv(x, 16), Math.floorDiv(z, 16)).get(Desenho.chave(x, z));
		}
	}

	/** O que se mediu num jeito. */
	private static final class Medida {
		int colunas, inclinadas, pares, naReta, naDiagonal, naCurva, semDono, naDivisa, naBordaDoChunk, noPatio, noSoLastro, noTunel, naPonte, porFaixa[] = new int[3],
				degraus, invertidas, pontosSobALaje, furam, frestas, frestasDeOutro;
		double maior, menorFolga = Double.POSITIVE_INFINITY, maiorFresta, maiorFrestaDeOutro;
		/**
		 * A coroa na ponte (o Trilhos.naPilha): as colunas, as fora do lugar do plano (agora e pela pilha de antes, o topo na
		 * linha da via), o tabuleiro que desce um bloco e o que desceria mais, e o topo encostado no tabuleiro (sem lastro).
		 */
		int coroaNaPonte, coroaNaPonteNaTrelica, foraDoLugar, foraDoLugarAntes, foraDoLugarAntesNaTrelica, tabuleiroDesce, tabuleiroDesceMais, semLastroNaPonte;
		/** Os trilhos soltos da berma (o Trilhos.deitaNoInclinado): no inclinado, no de 16 px, e os que afundam um bloco (agora e antes). */
		int soltos, soltosNoInclinado, soltosNo16, soltosFundos, soltosFundosAntes, maiorFundo;
		final List<String> exemplos = new ArrayList<>();
		final List<String> exemplosDeOutro = new ArrayList<>();
		final List<String> exemplosDaPonte = new ArrayList<>();
	}

	/** A coluna leva o lastro ou o cascalho da beira (fora do dono, fora do talude; no viaduto e na treliça só a coroa; no túnel, sem a parede). */
	private static boolean daBeira(Coluna c) {
		if (c.desenha() || c.faixa() == Faixa.TALUDE || c.cruza() == Cruza.PISTA
				|| c.tem(PlanoDaFerrovia.CAIDO | PlanoDaFerrovia.PARTIDO | PlanoDaFerrovia.BOCA_M)) {
			return false;
		}
		if ((c.obra() == Obra.VIADUTO || c.obra() == Obra.TRELICA) && c.faixa() != Faixa.COROA) {
			return false;
		}
		return !(c.obra() == Obra.TUNEL && c.faixa() == Faixa.BERMA);
	}

	/** O índice do canto (dx, dz) da coluna (0 a 3, a ordem do CantosDoLastro), ou −1. */
	private static int indice(int dx, int dz) {
		return dx == 0 && dz == 0 ? 0 : dx == 1 && dz == 0 ? 1 : dx == 1 && dz == 1 ? 2 : dx == 0 && dz == 1 ? 3 : -1;
	}

	private static final Map<String, List<Caixa>> LAJES = new HashMap<>();

	/** As caixas da LAJE do dono que a coluna desenha (o inteiro, o só os dormentes ou o só o lastro: a mesma laje). */
	private static List<Caixa> laje(Coluna d) {
		return LAJES.computeIfAbsent(d.forma() + " " + d.nivel() + " " + d.rampa(), k -> {
			List<Caixa> l = new ArrayList<>();
			for (Caixa c : GeometriaDoTrilho.soOLastro(d.forma(), d.nivel(), d.rampa())) {
				if (c.peca() == Peca.LAJE) {
					l.add(c);
				}
			}
			return l;
		});
	}

	/**
	 * Mede a beira das colunas dos chunks dados num jeito: cada par de colunas da beira do mesmo trilho e da mesma faixa que
	 * dividem um canto (as 8 vizinhas) e o degrau nos cantos divididos; a seção que inverte (a coluna de fora acima da de dentro
	 * num canto dividido); e, na coroa e no ombro, os donos que passam por cima: a beira abaixo da laje (a folga) e não abaixo
	 * da base dela (a fresta).
	 */
	private static void medir(Planos planos, List<long[]> chunks, Map<Long, Trilho> trilhos, Medida m) {
		for (long[] ch : chunks) {
			for (Coluna c : planos.chunk((int) ch[0], (int) ch[1]).values()) {
				if (!daBeira(c)) {
					continue;
				}
				m.colunas++;
				m.inclinadas += c.inclinada() ? 1 : 0;
				int[] a = c.cantosNoMundo();
				for (int dz = -1; dz <= 1; dz++) {
					for (int dx = -1; dx <= 1; dx++) {
						if (dx == 0 && dz == 0) {
							continue;
						}
						Coluna n = planos.em(c.x() + dx, c.z() + dz);
						if (n == null || !daBeira(n) || n.trilho() != c.trilho()) {
							continue;
						}
						int[] b = n.cantosNoMundo();
						double pior = 0;
						boolean inverte = false;
						for (int k = 0; k < 4; k++) {
							int px = (k == 1 || k == 2 ? 1 : 0), pz = k >= 2 ? 1 : 0;
							int kn = indice(px - dx, pz - dz);
							if (kn < 0) {
								continue;
							}
							pior = Math.max(pior, Math.abs(a[k] - b[kn]));
							// a de fora (a faixa maior) nunca acima da de dentro
							inverte |= n.faixa().ordinal() > c.faixa().ordinal() && b[kn] > a[k] || n.faixa().ordinal() < c.faixa().ordinal() && a[k] > b[kn];
						}
						m.invertidas += inverte ? 1 : 0;
						// o par uma vez só (a vizinha depois desta na ordem do chunk), da mesma faixa
						if (n.faixa() != c.faixa() || dz < 0 || dz == 0 && dx < 0) {
							continue;
						}
						m.pares++;
						m.porFaixa[c.faixa().ordinal()]++;
						classificar(planos, c, n, trilhos, m);
						m.maior = Math.max(m.maior, pior);
						if (pior > 0) {
							m.degraus++;
							if (m.exemplos.size() < 5) {
								m.exemplos.add(String.format(Locale.ROOT, "%s %s em %d,%d e %d,%d: %.0f px (%s %s)", c.papel(), c.faixa(), c.x(), c.z(), n.x(), n.z(), pior,
										Arrays.toString(a), Arrays.toString(b)));
							}
						}
					}
				}
				if (c.faixa() != Faixa.BERMA) {
					sobALaje(planos, c, m);
				}
				if (c.inclinada() && c.faixa() == Faixa.COROA && (c.obra() == Obra.VIADUTO || c.obra() == Obra.TRELICA)) {
					naPonte(c, m);
				}
			}
			for (PlanoDaFerrovia.Solto s : planos.soltos((int) ch[0], (int) ch[1])) {
				solto(planos, s, m);
			}
		}
	}

	/**
	 * A coroa de fora do dono na ponte (o viaduto, a treliça): onde o Trilhos.pilha a põe (Trilhos.naPilha). O inclinado que o
	 * jogo desenha (no bloco da pilha, com o nível e o padrão do plano) tem os cantos do plano (0 px), o tabuleiro fica debaixo
	 * do topo e no máximo um bloco abaixo do da linha da via, e o canto mais baixo fica acima do topo do tabuleiro (o lastro em
	 * cima dele). A pilha de antes (o topo nunca abaixo da linha da via) é medida junto: ali a vizinha rente ao tabuleiro subia
	 * um bloco (⛑ 08/10/2026, a revisão da beira da via).
	 */
	private static void naPonte(Coluna c, Medida m) {
		int linha = PlanoDaFerrovia.linhaDaVia(c.topoDaVia());
		int[] p = Trilhos.naPilha(c);
		int[] plano = c.cantosNoMundo();
		int[] k = CantosDoLastro.noBloco(c.nivel(), c.cantos());
		int antes = Math.max(linha, c.y());
		boolean trelica = c.obra() == Obra.TRELICA, fora = false, foraAntes = false;
		for (int i = 0; i < 4; i++) {
			fora |= 16 * p[1] + k[i] != plano[i];
			foraAntes |= 16 * antes + k[i] != plano[i];
		}
		int menor = Math.min(Math.min(plano[0], plano[1]), Math.min(plano[2], plano[3]));
		boolean semLastro = p[0] >= p[1] || menor <= 16 * (p[0] + 1);
		m.coroaNaPonte++;
		m.coroaNaPonteNaTrelica += trelica ? 1 : 0;
		m.foraDoLugar += fora ? 1 : 0;
		m.foraDoLugarAntes += foraAntes ? 1 : 0;
		m.foraDoLugarAntesNaTrelica += foraAntes && trelica ? 1 : 0;
		m.tabuleiroDesce += p[0] < linha - 1 ? 1 : 0;
		m.tabuleiroDesceMais += p[0] < linha - 2 ? 1 : 0;
		m.semLastroNaPonte += semLastro ? 1 : 0;
		if ((fora || semLastro || foraAntes) && m.exemplosDaPonte.size() < 4) {
			m.exemplosDaPonte.add(String.format(Locale.ROOT, "%s %d,%d (T = %d, linha %d, cantos %s): a pilha põe o topo em %d e o tabuleiro em %d (antes, o topo em %d)",
					c.obra(), c.x(), c.z(), c.topoDaVia(), linha, Arrays.toString(plano), p[1], p[0], antes));
		}
	}

	/**
	 * O trilho solto da berma em cima do cascalho inclinado do plano (Trilhos.deitaNoInclinado): o pé dele, no lugar do inclinado
	 * (o pé do bloco) ou por cima (o pé do de cima), fica de 0 a 15 px abaixo do canto mais baixo da berma, nunca um bloco
	 * inteiro (antes, sempre no lugar: no de 16 px, 16 px abaixo, um buraco na berma).
	 */
	private static void solto(Planos planos, PlanoDaFerrovia.Solto s, Medida m) {
		m.soltos++;
		Coluna c = planos.em(s.x(), s.z());
		if (c == null || !c.inclinada()) {
			return;
		}
		m.soltosNoInclinado++;
		m.soltosNo16 += c.nivel() == 16 ? 1 : 0;
		int pe = Trilhos.deitaNoInclinado(c.nivel()) ? 16 * c.y() : 16 * (c.y() + 1);
		int fundo = c.topo() - pe;
		m.maiorFundo = Math.max(m.maiorFundo, fundo);
		m.soltosFundos += fundo >= 16 || fundo < 0 ? 1 : 0;
		m.soltosFundosAntes += c.topo() - 16 * c.y() >= 16 ? 1 : 0;
	}

	/** Onde fica o par: a direção do dono mais perto (reta, diagonal, curva), a divisa dos blocos e do chunk, o pátio, o só o lastro, a obra. */
	private static void classificar(Planos planos, Coluna c, Coluna n, Map<Long, Trilho> trilhos, Medida m) {
		Coluna dono = null;
		double perto = Double.MAX_VALUE;
		for (int dz = -3; dz <= 3; dz++) {
			for (int dx = -3; dx <= 3; dx++) {
				Coluna d = planos.em(c.x() + dx, c.z() + dz);
				if (d != null && d.desenha() && d.trilho() == c.trilho() && Math.hypot(dx, dz) < perto) {
					perto = Math.hypot(dx, dz);
					dono = d;
				}
			}
		}
		if (dono == null || dono.estado() == Estado.PARA_CHOQUE) {
			m.semDono++;
		} else {
			FormasDoTrilho.Forma f = FormasDoTrilho.forma(dono.forma());
			if (f.tipo() == FormasDoTrilho.Tipo.DOBRA || f.direcao() % 4 != 0) {
				m.naCurva++;
			} else if (f.direcao() == 0 || f.direcao() == 8) {
				m.naReta++;
			} else {
				m.naDiagonal++;
			}
		}
		m.naDivisa += c.y() != n.y() ? 1 : 0;
		m.naBordaDoChunk += Math.floorDiv(c.x(), 16) != Math.floorDiv(n.x(), 16) || Math.floorDiv(c.z(), 16) != Math.floorDiv(n.z(), 16) ? 1 : 0;
		m.noPatio += c.papel() == Papel.PATIO ? 1 : 0;
		m.noTunel += c.obra() == Obra.TUNEL ? 1 : 0;
		m.naPonte += c.obra() == Obra.VIADUTO || c.obra() == Obra.TRELICA ? 1 : 0;
		Trilho t = trilhos.get(c.trilho());
		if (t != null && PlanoDaFerrovia.estadoDaVia(planos.f.obras(t), c.estacao()) == Estado.SO_LASTRO) {
			m.noSoLastro++;
		}
	}

	/**
	 * Os donos (de qualquer trilho) a até 2 colunas cuja laje passa por cima da coluna c: em 5 × 5 pontos dela, onde uma caixa
	 * da LAJE cobre o ponto, o topo da beira fica abaixo do topo da laje (a folga, o menor de todos) e não abaixo da base dela (a
	 * fresta: a face de lado da laje ficaria pendurada, com o céu passando por baixo).
	 */
	private static void sobALaje(Planos planos, Coluna c, Medida m) {
		for (int dz = -2; dz <= 2; dz++) {
			for (int dx = -2; dx <= 2; dx++) {
				Coluna d = planos.em(c.x() + dx, c.z() + dz);
				if (d == null || !d.desenha() || d.estado() == Estado.PARA_CHOQUE) {
					continue;
				}
				for (int i = 0; i < 5; i++) {
					for (int j = 0; j < 5; j++) {
						double x = c.x() + (i == 0 ? 0.01 : i == 4 ? 0.99 : i / 4.0), z = c.z() + (j == 0 ? 0.01 : j == 4 ? 0.99 : j / 4.0);
						double lx = 16 * (x - d.x()), lz = 16 * (z - d.z());
						for (Caixa k : laje(d)) {
							double ao = (lx - k.cx()) * k.ux() + (lz - k.cz()) * k.uz(), lado = -(lx - k.cx()) * k.uz() + (lz - k.cz()) * k.ux();
							if (Math.abs(ao) > k.comprimento() / 2 || Math.abs(lado) > k.largura() / 2 || k.vertice() != null
									&& Math.abs(Math.abs(ao) - k.comprimento() / 2) < 1.5) {
								continue; // fora da caixa (na meia-esquadria da dobra, a ponta da caixa é outra: fora da conta)
							}
							double topo = 16 * d.y() + k.topoEm(lx, lz), base = 16 * d.y() + k.baseEm(lx, lz), aqui = c.topoEm(x, z);
							m.pontosSobALaje++;
							m.menorFolga = Math.min(m.menorFolga, topo - aqui);
							if (topo - aqui < 0.5) {
								m.furam++;
								if (m.exemplos.size() < 8) {
									m.exemplos.add(String.format(Locale.ROOT, "a beira %s %s %d,%d (cantos %s) a %.2f px da laje do dono %s %d,%d (forma %d, nível %d, rampa %d, %s)",
											c.papel(), c.faixa(), c.x(), c.z(), Arrays.toString(c.cantosNoMundo()), topo - aqui, d.papel(), d.x(), d.z(), d.forma(),
											d.nivel(), d.rampa(), d.trilho() == c.trilho() ? "o mesmo trilho" : "outro trilho"));
								}
							}
							// a fresta só conta na coroa: o ombro fica 4 px abaixo, e a laje passa 0,5 px por cima dele, com a face de lado
							// da vizinha da coroa logo atrás (um recesso de 0,5 px, como antes)
							if (c.faixa() == Faixa.COROA && aqui < base - 1e-6) {
								// perto de outro trilho (a agulha, a saída do pátio: a beira desce pela laje do outro, até QUEDA px) ou da laje
								// de outro trilho: contadas à parte
								boolean outro = d.trilho() != c.trilho() || pertoDeOutro(planos, c);
								m.frestas += outro ? 0 : 1;
								m.frestasDeOutro += outro ? 1 : 0;
								m.maiorFresta = Math.max(m.maiorFresta, outro ? 0 : base - aqui);
								m.maiorFrestaDeOutro = Math.max(m.maiorFrestaDeOutro, outro ? base - aqui : 0);
								if (!outro && m.exemplos.size() < 8) {
									m.exemplos.add(String.format(Locale.ROOT, "a beira %s %d,%d (cantos %s) %.2f px abaixo da base da laje do dono %d,%d (nível %d, rampa %d)",
											c.papel(), c.x(), c.z(), Arrays.toString(c.cantosNoMundo()), base - aqui, d.x(), d.z(), d.nivel(), d.rampa()));
								}
								if (outro && m.exemplosDeOutro.size() < 4) {
									m.exemplosDeOutro.add(String.format(Locale.ROOT, "a beira %s %d,%d (cantos %s) %.2f px abaixo da base da laje do dono %s %d,%d",
											c.papel(), c.x(), c.z(), Arrays.toString(c.cantosNoMundo()), base - aqui, d.papel(), d.x(), d.z()));
								}
							}
						}
					}
				}
			}
		}
	}

	/** Alguma coluna de outro trilho a até OUTRA_VIA + SUAVE + 1 colunas (onde o outro trilho pode baixar a beira)? */
	private static boolean pertoDeOutro(Planos planos, Coluna c) {
		int r = (int) Math.ceil(PlanoDaFerrovia.OUTRA_VIA) + PlanoDaFerrovia.SUAVE + 1;
		for (int dz = -r; dz <= r; dz++) {
			for (int dx = -r; dx <= r; dx++) {
				Coluna n = planos.em(c.x() + dx, c.z() + dz);
				if (n != null && n.trilho() != c.trilho()) {
					return true;
				}
			}
		}
		return false;
	}

	/** Os chunks a até 5 blocos de cada trilho (de 6 em 6 blocos ao longo dele): os da seção inteira. */
	private static List<long[]> chunksDosTrilhos(List<Trilho> trilhos, double s0, double s1) {
		Map<Long, long[]> l = new LinkedHashMap<>();
		for (Trilho t : trilhos) {
			for (double s = Math.max(0, s0); s <= Math.min(t.trecho().comprimento(), s1); s += 6) {
				double[] p = Povoados.pontoNaEstacao(t.trecho(), s);
				for (int ox = -5; ox <= 5; ox += 5) {
					for (int oz = -5; oz <= 5; oz += 5) {
						int cx = Math.floorDiv((int) Math.floor(p[0]) + ox, 16), cz = Math.floorDiv((int) Math.floor(p[1]) + oz, 16);
						l.putIfAbsent(Desenho.chave(cx, cz), new long[] {cx, cz});
					}
				}
			}
		}
		return new ArrayList<>(l.values());
	}

	private static String resumo(String nome, Medida m) {
		return String.format(Locale.ROOT, "%s: %d colunas da beira (%d inclinadas), %d pares (coroa %d, ombro %d, berma %d; reta %d, diagonal %d, curva %d, sem dono"
				+ " perto %d; na divisa dos blocos %d, na borda do chunk %d, no pátio %d, no só o lastro %d, no túnel %d, na ponte %d), %d com degrau (o maior %.0f px),"
				+ " %d invertidas; debaixo da laje %d pontos, a menor folga %.2f px, %d a menos de 0,5 px, %d com fresta (a maior %.2f px), %d com fresta perto de outro"
				+ " trilho (a agulha, a saída do pátio; a maior %.2f px)", nome, m.colunas, m.inclinadas, m.pares, m.porFaixa[0], m.porFaixa[1], m.porFaixa[2], m.naReta,
				m.naDiagonal, m.naCurva, m.semDono, m.naDivisa, m.naBordaDoChunk, m.noPatio, m.noSoLastro, m.noTunel, m.naPonte, m.degraus, m.maior, m.invertidas,
				m.pontosSobALaje, m.menorFolga, m.furam, m.frestas, m.maiorFresta, m.frestasDeOutro, m.maiorFrestaDeOutro);
	}

	/** O que vale para a beira lisa (agora) e o que a de antes tinha (o teste separa os dois). */
	private static void conferir(String nome, Medida agora, Medida antes) {
		System.out.println("[medida] " + resumo(nome + ", agora", agora) + " " + agora.exemplos + " " + agora.exemplosDeOutro);
		System.out.println("[medida] " + resumo(nome + ", antes", antes) + " " + antes.exemplos.subList(0, Math.min(3, antes.exemplos.size())));
		System.out.printf(Locale.ROOT, "[medida] %s, a coroa na ponte: %d colunas inclinadas (%d na treliça), %d fora do lugar do plano (pela pilha de antes, %d;"
				+ " %d na treliça), %d com o tabuleiro um bloco abaixo (%d mais), %d sem lastro em cima do tabuleiro %s; os trilhos soltos: %d (%d no cascalho"
				+ " inclinado, %d no de 16 px), %d afundados um bloco (o mais fundo %d px; antes, %d)%n", nome, agora.coroaNaPonte, agora.coroaNaPonteNaTrelica,
				agora.foraDoLugar, agora.foraDoLugarAntes, agora.foraDoLugarAntesNaTrelica, agora.tabuleiroDesce, agora.tabuleiroDesceMais, agora.semLastroNaPonte,
				agora.exemplosDaPonte, agora.soltos, agora.soltosNoInclinado, agora.soltosNo16, agora.soltosFundos, agora.maiorFundo, agora.soltosFundosAntes);
		assertEquals(0, agora.foraDoLugar, nome + ": a coroa na ponte fora do lugar do plano: " + agora.exemplosDaPonte);
		assertEquals(0, agora.tabuleiroDesceMais, nome + ": o tabuleiro desce mais de um bloco: " + agora.exemplosDaPonte);
		assertEquals(0, agora.semLastroNaPonte, nome + ": o topo da coroa encosta no tabuleiro: " + agora.exemplosDaPonte);
		assertEquals(0, agora.soltosFundos, nome + ": trilho solto afundado um bloco na berma");
		assertEquals(agora.colunas, antes.colunas, nome + ": as colunas da beira mudaram");
		assertEquals(agora.colunas, agora.inclinadas, nome + ": coluna da beira sem o inclinado");
		assertEquals(0, antes.inclinadas);
		assertEquals(0, agora.degraus, nome + ": degrau na beira: " + agora.exemplos);
		assertEquals(0, agora.invertidas, nome + ": a seção inverte");
		assertEquals(0, agora.furam, nome + ": a beira encosta na laje: " + agora.exemplos);
		assertEquals(0, agora.frestas, nome + ": fresta debaixo da laje (a maior " + agora.maiorFresta + " px): " + agora.exemplos);
		// perto de outro trilho a beira desce até QUEDA px pela laje dele: a fresta debaixo da própria laje fica abaixo disso
		assertTrue(agora.maiorFrestaDeOutro <= PlanoDaFerrovia.QUEDA, nome + ": a fresta perto de outro trilho passa da QUEDA: " + agora.maiorFrestaDeOutro);
		assertTrue(antes.degraus > 0 && antes.maior >= 2, nome + ": a beira de antes não tinha degrau: o teste não separa nada");
	}

	/**
	 * Na malha do FerroviaNoMundoTest (40 × 40 km: as linhas, os pátios e os ramais, com as obras, os pedaços arrancados e as
	 * passagens): toda coluna da beira de todo trilho, ao longo dele inteiro.
	 */
	@Test
	void naMalhaABeiraNaoTemDegrau() {
		LastroContinuoTest.Mundo w = LastroContinuoTest.malha();
		ColunasDaRodovia rods = (x0, z0) -> PlanoDaFerrovia.rodovias(w.povoados(), w.greide(), x0, z0);
		List<Trilho> todos = w.ferrovias().trilhosPerto(0, 0, LADO, LADO, 0);
		Map<Long, Trilho> trilhos = new HashMap<>();
		for (Trilho t : todos) {
			trilhos.put(t.semente(), t);
		}
		List<long[]> chunks = chunksDosTrilhos(todos, 0, Double.MAX_VALUE);
		long t0 = System.nanoTime();
		Medida agora = new Medida(), antes = new Medida();
		medir(new Planos(w.noChao(), rods, true), chunks, trilhos, agora);
		medir(new Planos(w.noChao(), rods, false), chunks, trilhos, antes);
		System.out.printf(Locale.ROOT, "[medida] a malha: %d trilhos, %d chunks, %.1f s%n", todos.size(), chunks.size(), (System.nanoTime() - t0) / 1e9);
		conferir("a malha", agora, antes);
		assertTrue(agora.naReta > 1000 && agora.naDiagonal > 100 && agora.naCurva > 1000 && agora.naDivisa > 100 && agora.noPatio > 1000
				&& agora.noSoLastro > 100 && agora.naBordaDoChunk > 1000, "a malha não cobre a beira: " + resumo("agora", agora));
		// a pilha de antes e o trilho solto de antes tinham o defeito na malha: o teste separa os dois
		assertTrue(agora.coroaNaPonte > 1000 && agora.coroaNaPonteNaTrelica > 0 && agora.foraDoLugarAntes > 0 && agora.tabuleiroDesce == agora.foraDoLugarAntes,
				"a coroa na ponte não separa a pilha de antes: " + agora.coroaNaPonte + " " + agora.foraDoLugarAntes + " " + agora.tabuleiroDesce);
		assertTrue(agora.soltosNo16 > 0 && agora.soltosFundosAntes > 0, "o trilho solto não separa a regra de antes: " + agora.soltosNo16);
	}

	/**
	 * Em rampa (o chão sobe 1 bloco a cada 45 na diagonal do mundo): uma reta, uma diagonal e uma curva, como o
	 * nenhumDormenteVoaNaRetaNaDiagonalENaCurva do PlanoDaFerroviaTest.
	 */
	@Test
	void naRetaNaDiagonalENaCurvaEmRampa() {
		Greide.Chao chao = (x, z) -> 64 + Math.floorDiv(x + z, 45);
		Greide g = new Greide(chao);
		List<Object[]> casos = new ArrayList<>();
		casos.add(new Object[] {"a reta", PerfilDoTrilhoTest.reta(g.chaoEm(0, 0) + 1, g.chaoEm(6000, 0) + 1), 1000.0, 1400.0, g});
		Greide g2 = new Greide(chao);
		casos.add(new Object[] {"a diagonal", PerfilDoTrilhoTest.trilho(931, Papel.LINHA, null, 0, g2.chaoEm(0, 0) + 1, g2.chaoEm(3000, 3000) + 1, null, 0, 0, 3000,
				3000), 1000.0, 1400.0, g2});
		Greide g3 = new Greide(chao);
		casos.add(new Object[] {"a curva", PerfilDoTrilhoTest.trilho(932, Papel.LINHA, null, 0, g3.chaoEm(0, 0) + 1, g3.chaoEm(3500, 4000) + 1, null, 0, 0, 2000, 0,
				3500, 1500, 3500, 4000), 1700.0, 2600.0, g3});
		for (Object[] caso : casos) {
			String nome = (String) caso[0];
			Trilho t = (Trilho) caso[1];
			FerroviaNoChao f = PlanoDaFerroviaTest.noChao((Greide) caso[4], List.of(t), List.of());
			List<long[]> chunks = chunksDosTrilhos(List.of(t), (double) caso[2], (double) caso[3]);
			Medida agora = new Medida(), antes = new Medida();
			medir(new Planos(f, (x0, z0) -> null, true), chunks, Map.of(t.semente(), t), agora);
			medir(new Planos(f, (x0, z0) -> null, false), chunks, Map.of(t.semente(), t), antes);
			conferir(nome, agora, antes);
			assertTrue(agora.pares > 500, nome + ": poucos pares");
		}
	}

	/**
	 * A vitrine (o /dd ferrovia vitrine): a beira das rampas (VitrineDoTrilho.beira) emenda canto a canto na mesma rampa e na
	 * mesma faixa, com a coroa, o ombro e a berma.
	 */
	@Test
	void aBeiraDaVitrineNaoTemDegrau() {
		List<VitrineDoTrilho.Beira> beira = VitrineDoTrilho.beira();
		Map<Long, VitrineDoTrilho.Beira> porColuna = new HashMap<>();
		int[] porFaixa = new int[3];
		for (VitrineDoTrilho.Beira b : beira) {
			assertTrue(porColuna.put(Desenho.chave(b.x(), b.z()), b) == null, "a coluna " + b.x() + ", " + b.z() + " duas vezes");
			porFaixa[b.faixa().ordinal()]++;
		}
		int pares = 0, degraus = 0, naRampa = 0;
		for (VitrineDoTrilho.Beira b : beira) {
			int[] a = b.cantosNoChao();
			naRampa += a[0] != a[2] || a[1] != a[3] ? 1 : 0;
			for (int dz = 0; dz <= 1; dz++) {
				for (int dx = -1; dx <= 1; dx++) {
					if (dz == 0 && dx <= 0) {
						continue;
					}
					VitrineDoTrilho.Beira n = porColuna.get(Desenho.chave(b.x() + dx, b.z() + dz));
					if (n == null || n.trecho() != b.trecho() || n.faixa() != b.faixa()) {
						continue;
					}
					int[] c = n.cantosNoChao();
					for (int k = 0; k < 4; k++) {
						int kn = indice((k == 1 || k == 2 ? 1 : 0) - dx, (k >= 2 ? 1 : 0) - dz);
						if (kn >= 0 && a[k] != c[kn]) {
							degraus++;
						}
					}
					pares++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a beira da vitrine: %d colunas (coroa %d, ombro %d, berma %d; %d na rampa), %d pares, %d degraus%n", beira.size(),
				porFaixa[0], porFaixa[1], porFaixa[2], naRampa, pares, degraus);
		assertEquals(0, degraus, "degrau na beira da vitrine");
		assertTrue(pares > 500 && naRampa > 200 && porFaixa[0] > 100 && porFaixa[1] > 100 && porFaixa[2] > 100, pares + " " + naRampa);
	}

	/**
	 * A passagem cortada numa rampa (o cenário do LastroContinuoTest: a rodovia a 12° e a 20°, o chão subindo 1 bloco a cada 40
	 * ao longo do trilho): a beira do só o lastro até a rodovia, e o dono da beira da rodovia sem o bloco (a laje dele passaria
	 * por cima do talude), que agora leva o inclinado da coroa: sem degrau nas vizinhas.
	 */
	@Test
	void naPassagemCortadaNumaRampa() {
		for (int graus : new int[] {12, 20}) {
			double ang = Math.toRadians(graus);
			Greide g = new Greide((x, z) -> 64 + Math.floorDiv(x, 40));
			Trecho rodovia = PerfilDoTrilhoTest.rodovia(51, 3000 - 2000 * Math.cos(ang), -2000 * Math.sin(ang), 3000 + 2000 * Math.cos(ang),
					2000 * Math.sin(ang));
			Trilho t = PerfilDoTrilhoTest.reta(g.chaoEm(0, 0) + 1, g.chaoEm(6000, 0) + 1);
			List<Trecho> rods = List.of(rodovia);
			FerroviaNoChao f = PlanoDaFerroviaTest.noChao(g, List.of(t), rods);
			ObrasDoTrilho o = f.obras(t);
			assertEquals(PerfilDoTrilho.Tipo.CORTADA, o.zonas().get(0).tipo(), graus + "°");
			ColunasDaRodovia rs = (x0, z0) -> PlanoDaFerrovia.rodovias(rods, g, x0, z0);
			double sz = o.zonas().get(0).sTrilho(), alem = o.zonas().get(0).zona() + PlanoDaFerrovia.CORTADA_DORMENTES + 12;
			List<long[]> chunks = chunksDosTrilhos(List.of(t), sz - alem, sz + alem);
			Medida agora = new Medida(), antes = new Medida();
			medir(new Planos(f, rs, true), chunks, Map.of(t.semente(), t), agora);
			medir(new Planos(f, rs, false), chunks, Map.of(t.semente(), t), antes);
			conferir("a passagem cortada a " + graus + "°", agora, antes);
			assertTrue(agora.noSoLastro > 20, graus + "°: o só o lastro não entrou na conta");
		}
	}
}
