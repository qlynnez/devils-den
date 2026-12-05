package com.devilsden.criaturas.novas.dragao;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A ALTURA DO CRUZEIRO: "voando alto sobre as cidades" (a frente {@code novo-dragao}, 04/12/2026; a especificação 08, seção 2.3, com a
 * correção A3). O mais alto de 9 amostras do mapa {@code MOTION_BLOCKING} (o centro do círculo e 8 pontos dele), lidas SÓ nos chunks
 * carregados ({@code getChunkNow}; sem o chunk, a amostra é ignorada), mais 20 a 32 pelo UUID; e o teto: o y do alvo (ou do lugar de
 * nascer) + 72, para o dragão ficar dentro dos 128 do despawn (a A3). Na metrópole ele fica acima da torre mais alta do círculo (até o
 * teto); no ermo, a ~20 a 32 do chão.
 * <p>
 * A conta é pura ({@link #altura}); a leitura ({@link #telhados}) só lê o mapa de alturas de chunks já carregados: nunca carrega nem gera
 * chunk. As amostras se refazem a cada nova âncora (3 a 6 s): no máximo 9 leituras de mapa nesse tempo.
 */
public final class AlturaDoCeu {
	/** O valor de uma amostra sem chunk carregado (ignorada). */
	public static final int SEM_AMOSTRA = Integer.MIN_VALUE;
	/** As amostras: o centro e 8 pontos do círculo. */
	public static final int AMOSTRAS = 9;

	private AlturaDoCeu() {
	}

	/**
	 * A altura do cruzeiro (o y da âncora): {@code min(o telhado mais alto + sobre, yDeReferencia + TETO)}. Sem nenhuma amostra, o
	 * {@code yDeReferencia + sobre}.
	 *
	 * @param telhados o 1º y livre acima do mapa de cada amostra ({@link #SEM_AMOSTRA}: ignorada)
	 * @param sobre    de 20 a 32 (o do indivíduo)
	 * @param yDeReferencia o y do alvo; sem alvo, o do lugar de nascer
	 */
	public static int altura(int[] telhados, int sobre, int yDeReferencia) {
		int max = SEM_AMOSTRA;
		for (int t : telhados) {
			if (t != SEM_AMOSTRA && t > max) {
				max = t;
			}
		}
		int teto = yDeReferencia + ParametrosDoDragao.TETO_SOBRE_O_ALVO;
		if (max == SEM_AMOSTRA) {
			return Math.min(yDeReferencia + sobre, teto);
		}
		return Math.min(max + sobre, teto);
	}

	/** O x e o z da amostra {@code i} (0: o centro; 1 a 8: o círculo de raio r). */
	public static double[] ponto(int i, double cx, double cz, double raio) {
		if (i == 0) {
			return new double[] {cx, cz};
		}
		double a = (i - 1) * Math.PI / 4.0;
		return new double[] {cx + raio * Math.cos(a), cz + raio * Math.sin(a)};
	}

	/** As 9 leituras do mapa {@code MOTION_BLOCKING}, só nos chunks carregados. */
	public static int[] telhados(Level level, double cx, double cz, double raio) {
		int[] t = new int[AMOSTRAS];
		for (int i = 0; i < AMOSTRAS; i++) {
			double[] p = ponto(i, cx, cz, raio);
			int x = (int) Math.floor(p[0]);
			int z = (int) Math.floor(p[1]);
			LevelChunk c = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
			t[i] = c == null ? SEM_AMOSTRA : c.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15) + 1;
		}
		return t;
	}

	/** A altura no mundo: as 9 leituras e a conta. */
	public static int altura(Level level, double cx, double cz, double raio, int sobre, int yDeReferencia) {
		return altura(telhados(level, cx, cz, raio), sobre, yDeReferencia);
	}
}
