package com.devilsden.atmosfera.vento;

/**
 * A hora no vento (a S2 da Alpha jogável, o pacote 2, 20/11/2026): a noite e o tom da noite (a cama mais grave, sem nenhum arquivo de
 * noite), pelo relógio do dia ({@code level.getDayTime()}). Lógica pura.
 * <p>
 * A noite vale 0 de dia, sobe de 12.000 a 13.000 (o pôr do sol, a curva suave), fica em 1 até 23.000 e desce até 24.000 (o amanhecer).
 * O tom da noite é um por noite, de 0,85 a 0,9 (o pedido): duas noites seguidas não soam no mesmo tom.
 */
public final class HoraDoVento {
	public static final int DIA = 24_000;
	public static final int ANOITECE_DE = 12_000;
	public static final int ANOITECE_ATE = 13_000;
	public static final int AMANHECE_DE = 23_000;
	public static final float TOM_DA_NOITE_MIN = 0.85F;
	public static final float TOM_DA_NOITE_MAX = 0.90F;
	static final long SAL_DO_TOM = 0x7A3D1F5C9E2B4861L;

	private HoraDoVento() {
	}

	/** O relógio do dia, de 0 a 23.999 (o negativo também). */
	public static int relogio(long dayTime) {
		return (int) Math.floorMod(dayTime, (long) DIA);
	}

	/** O número da noite (o dia do relógio): a noite de 12.000 a 24.000 é do mesmo dia. */
	public static long noiteNumero(long dayTime) {
		return Math.floorDiv(dayTime, (long) DIA);
	}

	/** A noite agora, de 0 (o dia) a 1 (a noite), sem pulo. */
	public static float noite(long dayTime) {
		int r = relogio(dayTime);
		if (r < ANOITECE_DE) {
			return 0F;
		}
		if (r < ANOITECE_ATE) {
			return suave((r - ANOITECE_DE) / (float) (ANOITECE_ATE - ANOITECE_DE));
		}
		if (r < AMANHECE_DE) {
			return 1F;
		}
		return 1F - suave((r - AMANHECE_DE) / (float) (DIA - AMANHECE_DE));
	}

	/** O tom da cama na noite cheia desta noite: de 0,85 a 0,9, um por noite. */
	public static float tomDaNoite(long dayTime) {
		double u = RuidoSuave.no(noiteNumero(dayTime), SAL_DO_TOM);
		return (float) (TOM_DA_NOITE_MIN + u * (TOM_DA_NOITE_MAX - TOM_DA_NOITE_MIN));
	}

	/** O tom de fora da cama agora: 1 de dia, o tom da noite à noite, e o caminho suave entre os dois. */
	public static float tomDeFora(long dayTime) {
		float n = noite(dayTime);
		return 1F + n * (tomDaNoite(dayTime) - 1F);
	}

	private static float suave(float x) {
		float t = Math.max(0F, Math.min(1F, x));
		return t * t * (3F - 2F * t);
	}
}
