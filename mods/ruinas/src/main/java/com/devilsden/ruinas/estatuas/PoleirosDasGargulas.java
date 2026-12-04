package com.devilsden.ruinas.estatuas;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * ONDE FICAM AS GÁRGULAS (as criaturas novas, 04/12/2026; a especificação 08, seção 7.2, com a correção B3 da crítica). A conta pura, testada
 * sem o jogo ({@code PoleirosDasGargulasTest}): os pontos de um prédio pelo tipo, pelo estado (o telhado de pé) e pelo {@link Volume} (o do
 * {@code rodovias.volume(p, planta.explosoes())}), sorteados pela {@code semente} do prédio com o sal {@value #SAL}, num sorteio só dela
 * (um {@code SplittableRandom} novo): o da planta não é tocado, e nada do que o gerador sorteia hoje muda.
 * <ul>
 * <li>só com o estado ≥ {@value #ESTADO_MINIMO} (o telhado de pé);</li>
 * <li>as chances ({@link #chance}): a IGREJA 70%, a TORRE 30%, o EDIFICIO 25%, o HOSPITAL, a ESCOLA, o BANCO, a DELEGACIA, a ESTACAO e o
 * SHOPPING 20%, o SOBRADO 10%; os outros, nada;</li>
 * <li>de 1 a 2 por prédio (a igreja, até 3); cada uma num CANTO da borda do telhado (50%), no MEIO de uma borda (30%) ou no DEGRAU da torre
 * escalonada (20%; sem degrau, um canto): a coluna pelo {@code Volume} (a altura de cada coluna é a do bloco sólido mais alto), nunca o
 * canto do lote; a coluna repetida sai;</li>
 * <li>a faixa da busca: do topo do {@code Volume} + 1 até o piso + 4 (nunca o chão do lote): o {@code EstatuasNoChunk.pes} acha o 1º apoio
 * firme de cima para baixo;</li>
 * <li>o giro para fora do prédio (do centro do volume à coluna), com ±15° sorteados.</li>
 * </ul>
 */
public final class PoleirosDasGargulas {
	/** O sal do sorteio das gárgulas (o {@code SaisDasNovasTest} confere que nenhum sal repete). */
	public static final String SAL = "estatua/gargula";
	public static final double ESTADO_MINIMO = 0.4;
	/** As chances do lugar no poleiro: o canto, o meio da borda (o resto, o degrau). */
	public static final double CANTO = 0.5, MEIO = 0.3;
	/** A faixa da busca nunca desce abaixo do piso + isto. */
	public static final int ACIMA_DO_PISO = 4;
	public static final float GIRO_SORTEADO = 15.0F;
	/** O degrau: a parede da torre a até tantas colunas da beira do terraço. */
	static final int PERTO_DA_TORRE = 4;

	private PoleirosDasGargulas() {
	}

	/** A chance do tipo (0 a 1). */
	public static double chance(Predio.Tipo tipo) {
		return switch (tipo) {
			case IGREJA -> 0.70;
			case TORRE -> 0.30;
			case EDIFICIO -> 0.25;
			case HOSPITAL, ESCOLA, BANCO, DELEGACIA, ESTACAO, SHOPPING -> 0.20;
			case SOBRADO -> 0.10;
			default -> 0.0;
		};
	}

	/** O prédio pode ter estátua (o passo só lê o volume deste)? O tipo com chance e o telhado de pé. */
	public static boolean podeTer(Predio predio) {
		return predio.estado() >= ESTADO_MINIMO && chance(predio.tipo()) > 0.0;
	}

	/** O sorteio das gárgulas deste prédio: só dele, pela semente e pelo sal. */
	static SplittableRandom sorteio(Predio predio) {
		return new SplittableRandom(EstatuasNoChunk.misturar(predio.semente() ^ (long) SAL.hashCode() * 0x9E3779B97F4A7C15L));
	}

	/** O prédio sorteou ter gárgulas (a chance do tipo)? A 1ª conta do sorteio dele. */
	public static boolean sorteado(Predio predio) {
		return podeTer(predio) && sorteio(predio).nextDouble() < chance(predio.tipo());
	}

	/** Os pontos das gárgulas deste prédio. */
	public static List<PontoDeEstatua> pontos(Predio predio, Volume volume) {
		if (!podeTer(predio)) {
			return List.of();
		}
		SplittableRandom r = sorteio(predio);
		if (r.nextDouble() >= chance(predio.tipo())) {
			return List.of();
		}
		int w = volume.largura, d = volume.profundidade;
		int[][] h = new int[w][d];
		int topo = -1;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				h[x][z] = altura(volume, x, z);
				topo = Math.max(topo, h[x][z]);
			}
		}
		if (topo < ACIMA_DO_PISO) {
			return List.of();
		}
		int n = 1 + r.nextInt(predio.tipo() == Predio.Tipo.IGREJA ? 3 : 2);
		List<PontoDeEstatua> pontos = new ArrayList<>();
		List<Long> usadas = new ArrayList<>();
		double cx = (w - 1) / 2.0, cz = (d - 1) / 2.0;
		for (int i = 0; i < n; i++) {
			double lugar = r.nextDouble();
			int sx = r.nextBoolean() ? 1 : -1;
			int sz = r.nextBoolean() ? 1 : -1;
			int lado = r.nextInt(4);
			double giro = (r.nextDouble() * 2.0 - 1.0) * GIRO_SORTEADO;
			int[] c = null;
			if (lugar >= CANTO + MEIO) {
				c = degrau(h, topo, r);
			} else if (lugar >= CANTO) {
				c = meio(h, lado);
			}
			if (c == null) {
				c = canto(h, sx, sz);
			}
			if (c == null || canteDoLote(c[0], c[1], w, d)) {
				continue;
			}
			long chave = (long) c[0] << 32 | c[1] & 0xFFFFFFFFL;
			if (usadas.contains(chave)) {
				continue;
			}
			usadas.add(chave);
			double dx = c[0] - cx, dz = c[1] - cz;
			float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)) + (float) giro;
			pontos.add(new PontoDeEstatua(predio.x0() + c[0], predio.z0() + c[1], predio.piso() + ACIMA_DO_PISO, predio.piso() + topo + 1,
					yaw));
		}
		return pontos;
	}

	/** A altura da coluna: o y local do bloco sólido mais alto (−1 sem nenhum). */
	static int altura(Volume v, int x, int z) {
		for (int y = v.altura - 1; y >= 0; y--) {
			if (v.em(x, y, z).solida()) {
				return y;
			}
		}
		return -1;
	}

	static boolean canteDoLote(int x, int z, int w, int d) {
		return (x == 0 || x == w - 1) && (z == 0 || z == d - 1);
	}

	/** O canto (sx, sz) do telhado: no quadrante do canto, a coluna mais alta; no empate, a mais para o canto; fora o canto do lote. */
	static int[] canto(int[][] h, int sx, int sz) {
		int w = h.length, d = h[0].length;
		int[] melhor = null;
		long nota = Long.MIN_VALUE;
		for (int x = 0; x < w; x++) {
			if (sx > 0 ? x < w / 2 : x > (w - 1) / 2) {
				continue;
			}
			for (int z = 0; z < d; z++) {
				if (sz > 0 ? z < d / 2 : z > (d - 1) / 2) {
					continue;
				}
				if (h[x][z] < ACIMA_DO_PISO || canteDoLote(x, z, w, d)) {
					continue;
				}
				long n = (long) h[x][z] * 4096L + (long) sx * x + (long) sz * z;
				if (n > nota) {
					nota = n;
					melhor = new int[] {x, z};
				}
			}
		}
		return melhor;
	}

	/** O meio de uma borda (0 o norte, 1 o leste, 2 o sul, 3 o oeste): na linha do meio, de fora para dentro, a 1ª coluna do telhado. */
	static int[] meio(int[][] h, int lado) {
		int w = h.length, d = h[0].length;
		int n = lado % 2 == 0 ? w : d;
		int fundo = lado % 2 == 0 ? d : w;
		int meio = (n - 1) / 2;
		int alto = -1;
		for (int k = 0; k < fundo; k++) {
			int x = lado % 2 == 0 ? meio : k, z = lado % 2 == 0 ? k : meio;
			alto = Math.max(alto, h[x][z]);
		}
		if (alto < ACIMA_DO_PISO) {
			return null;
		}
		for (int k = 0; k < fundo; k++) {
			int p = lado == 0 || lado == 3 ? k : fundo - 1 - k;
			int x = lado % 2 == 0 ? meio : p, z = lado % 2 == 0 ? p : meio;
			// a borda: a 1ª coluna, de fora para dentro, na altura do telhado da linha (a 2 do mais alto)
			if (h[x][z] >= alto - 2) {
				return new int[] {x, z};
			}
		}
		return null;
	}

	/** O degrau da torre escalonada: a beira do telhado de baixo com a parede da torre (3 ou mais acima) a até 4 colunas; null sem degrau. */
	static int[] degrau(int[][] h, int topo, SplittableRandom r) {
		int w = h.length, d = h[0].length;
		List<int[]> todos = new ArrayList<>();
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				int a = h[x][z];
				if (a < ACIMA_DO_PISO || a > topo - 3 || canteDoLote(x, z, w, d)) {
					continue;
				}
				// a beira do terraço (um vizinho mais baixo: ela olha a rua) com a parede da torre que sobe 3 ou mais a até 4 colunas
				boolean beira = false, parede = false;
				int[][] viz = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
				for (int[] v : viz) {
					int nx = x + v[0], nz = z + v[1];
					int b = nx < 0 || nz < 0 || nx >= w || nz >= d ? -1 : h[nx][nz];
					beira |= b < a;
				}
				for (int ox = -PERTO_DA_TORRE; ox <= PERTO_DA_TORRE && beira && !parede; ox++) {
					for (int oz = -PERTO_DA_TORRE; oz <= PERTO_DA_TORRE && !parede; oz++) {
						int nx = x + ox, nz = z + oz;
						parede = nx >= 0 && nz >= 0 && nx < w && nz < d && h[nx][nz] >= a + 3;
					}
				}
				if (parede && beira) {
					todos.add(new int[] {x, z});
				}
			}
		}
		return todos.isEmpty() ? null : todos.get(r.nextInt(todos.size()));
	}
}
