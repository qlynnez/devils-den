package com.devilsden.atmosfera;

/**
 * A neblina densa "visível apenas pela manhã e dissipando ao longo do dia" (pedido do dono,
 * 03/10/2026). Devolve de 0 (sem neblina) a 1 (neblina cheia) para a hora do dia do Minecraft
 * (0 = 6h, nascer do sol; 6000 = meio-dia; 12000 = 18h; 18000 = meia-noite).
 *
 * - de 21500 (3h30) a 23000 (5h): a neblina se forma;
 * - de 23000 (5h) a 1000 (7h): cheia, no amanhecer;
 * - de 1000 (7h) a 6000 (meio-dia): dissipa devagar;
 * - da tarde até a madrugada: nada.
 *
 * Lógica pura, sem Minecraft: testada por NeblinaDaManhaTest.
 */
public final class NeblinaDaManha {
	static final long FORMA = 21500;
	static final long CHEIA = 23000;
	static final long COMECA_A_SUMIR = 1000;
	static final long SUMIU = 6000;

	private NeblinaDaManha() {
	}

	public static double fator(long tempoDoDia) {
		long t = Math.floorMod(tempoDoDia, 24000L);
		if (t >= CHEIA || t < COMECA_A_SUMIR) {
			return 1.0;
		}
		if (t >= FORMA) {
			return suave((double) (t - FORMA) / (CHEIA - FORMA));
		}
		if (t < SUMIU) {
			return 1.0 - suave((double) (t - COMECA_A_SUMIR) / (SUMIU - COMECA_A_SUMIR));
		}
		return 0.0;
	}

	/** Começa e termina devagar (smoothstep). */
	static double suave(double x) {
		double c = Math.max(0.0, Math.min(1.0, x));
		return c * c * (3 - 2 * c);
	}
}
