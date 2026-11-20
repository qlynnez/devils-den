package com.devilsden.criaturas.navegacao;

/**
 * OS CUSTOS DO CAMINHO dela (a V4, pacote 2; o plano da Alpha, 2.1 "As fraquezas": "o caminho enxerga o calor e a luz"): conta pura, testada
 * sem o jogo ({@code CustosDoCaminhoTest}). Os números são PROPOSTA (a lista `lista-v4-abrigo.md`, A); o medido vale.
 * <ul>
 * <li><b>a fogueira acesa</b> fecha os nós a ≤ R blocos dela; R de {@link #RAIO_MIN} a {@link #RAIO_MAX}, por criatura (a semente). O plano
 * diz "custo muito alto"; fechado, porque com custo ela entraria no raio atrás do jogador que está dentro dele (todo caminho até ele passa
 * pelo raio), e a fogueira não afastaria nada;</li>
 * <li><b>a luz de bloco ≥ 8</b> custa um pouco ({@link #custoDaLuz}): ela prefere o escuro, mas passa;</li>
 * <li><b>a brecha</b> (o caminho que atravessa o que o jogador pôs) custa pelo tempo de roer ({@link #custoDaBrecha}).</li>
 * </ul>
 */
public final class CustosDoCaminho {
	/** O nó fechado (o custo negativo do jogo). */
	public static final float FECHADO = -1.0F;
	/** A luz de bloco a partir da qual o nó custa. */
	public static final int LUZ_QUE_CUSTA = 8;
	/** O custo de um nó na luz de 8 a 11 e na de 12 a 15. */
	public static final float CUSTO_DA_PENUMBRA = 1.5F;
	public static final float CUSTO_DO_CLARO = 3.0F;
	/** O raio da fogueira acesa, em blocos (o plano: 4 a 6). */
	public static final int RAIO_MIN = 4;
	public static final int RAIO_MAX = 6;
	/** O custo da brecha por segundo de roer (meio bloco de volta por segundo: ela anda ~22 blocos para não roer um pedregulho). */
	public static final float CUSTO_POR_SEGUNDO_DE_ROER = 0.5F;
	/** O custo a mais perto de um lugar evitado (a luz na brecha, a troca de lugar da N1). */
	public static final float CUSTO_DO_EVITADO = 100.0F;
	/** O sal do raio da fogueira (a faixa da V4, pacote 2: 0xA1FA_0480 a 04FF). */
	public static final long SAL_DO_RAIO = 0xA1FA_0480L;

	private CustosDoCaminho() {
	}

	/** O custo a mais de um nó pela luz de bloco nele (0 abaixo de 8). */
	public static float custoDaLuz(int luzDeBloco) {
		if (luzDeBloco < LUZ_QUE_CUSTA) {
			return 0.0F;
		}
		return luzDeBloco < 12 ? CUSTO_DA_PENUMBRA : CUSTO_DO_CLARO;
	}

	/** O custo de atravessar uma brecha que leva {@code segundos} de roer (ou de abrir). */
	public static float custoDaBrecha(float segundos) {
		return Math.max(0.0F, segundos) * CUSTO_POR_SEGUNDO_DE_ROER;
	}

	/** O raio da fogueira para esta criatura: 4, 5 ou 6 blocos, sempre o mesmo para a mesma semente. */
	public static int raioDaFogueira(long semente) {
		long m = mistura(semente ^ SAL_DO_RAIO);
		return RAIO_MIN + (int) Long.remainderUnsigned(m, RAIO_MAX - RAIO_MIN + 1);
	}

	/** O nó (o meio da célula) está a ≤ {@code raio} do meio da fogueira? */
	public static boolean dentroDoRaio(int x, int y, int z, int fx, int fy, int fz, int raio) {
		long dx = x - fx;
		long dy = y - fy;
		long dz = z - fz;
		return dx * dx + dy * dy + dz * dz <= (long) raio * raio;
	}

	/** O misturador de 64 bits (o splitmix64): a mesma conta em qualquer máquina. */
	public static long mistura(long z) {
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	/** Um número de 0 (incluso) a 1 (excluso) da semente. */
	public static double unidade(long semente) {
		return (mistura(semente) >>> 11) * 0x1.0p-53;
	}
}
