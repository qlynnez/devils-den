package com.devilsden.atmosfera.ciclo;

/**
 * O CICLO 50/50 DO TOPO DO NETHER (a etapa 1, 02/12/2026; docs/design/estudos/topo-do-nether/01-etapa1-especificacao.md, seção 3).
 * Conta pura, sem o jogo: o {@code CicloMeioAMeioMixin} a usa no {@code getTimeOfDay} dos níveis do tipo do ermo, no servidor e no cliente.
 * <p>
 * O jogo: {@code tod = (2d + 0,5 − cos(πd)/2) / 3}, com {@code d = frac(dayTime/24000 − 0,25)} (DimensionType.timeOfDay). A nova:
 * {@code tod = frac(d − A·sin(2πd))}, com {@code A = 0,25 − acos(0,15)/(2π)}. O meio-dia (6.000) e a meia-noite (18.000) não mudam; a
 * claridade da tela (o getSkyDarken) passa de 0,6 exatamente nos tiques 0 e 12.000: o claro de 0 a 11.999 e o escuro de 12.000 a 23.999.
 * A curva é crescente porque A é menor que 1/(2π).
 * <p>
 * O dia é "a claridade da tela acima da metade" (a decisão 1 de 02/12/2026; a medida de hoje é 52% de dia, não 3/4).
 */
public final class Ciclo {
	/** A amplitude da curva: o tod = ±0,22603 (a claridade 0,6) cai nos tiques 0 e 12.000. */
	public static final double A = 0.25 - Math.acos(0.15) / (2 * Math.PI);
	/** O piso da noite: o céu do ermo nunca fica preto (seção 2.4); o mesmo piso que o jogo já dá à neblina. */
	public static final float PISO_DA_NOITE = 0.06F;
	public static final int DIA = 24000;

	private Ciclo() {
	}

	/** O tempo do dia (o tod do jogo, de 0 a 1; 0 é o meio-dia) no tique {@code dayTime}, pela curva 50/50. */
	public static float tempoDoDia(long dayTime) {
		double d = frac(Math.floorMod(dayTime, (long) DIA) / (double) DIA - 0.25);
		return (float) frac(d - A * Math.sin(2 * Math.PI * d));
	}

	/** A claridade da tela sem chuva (a cópia do ClientLevel.getSkyDarken), de 0,2 a 1,0. Só para os testes e as medidas. */
	public static float claridade(float tod) {
		double h = Math.cos(tod * 2 * Math.PI) * 2 + 0.2;
		h = Math.max(0, Math.min(1, h));
		return (float) (h * 0.8 + 0.2);
	}

	/** O tod da curva do jogo (DimensionType.timeOfDay), para comparar. */
	public static float tempoDoDiaDoJogo(long dayTime) {
		double d = frac(dayTime / 24000.0 - 0.25);
		double e = 0.5 - Math.cos(d * Math.PI) / 2.0;
		return (float) ((d * 2.0 + e) / 3.0);
	}

	/**
	 * O escuro do céu no servidor (Level.updateSkyBrightness: o skyDarken inteiro, 0 a 11), sem chuva. A luz do céu num bloco aberto é
	 * 15 menos ele.
	 */
	public static int escuroDoServidor(float tod) {
		double c = Math.max(-0.25, Math.min(0.25, Math.cos(tod * 2 * Math.PI)));
		double f = 0.5 + 2.0 * c;
		return (int) ((1.0 - f) * 11.0);
	}

	/** A luz do céu num bloco aberto (15 menos o escuro do servidor). */
	public static int luzDoCeu(float tod) {
		return 15 - escuroDoServidor(tod);
	}

	/** O isDay do servidor: o skyDarken inteiro abaixo de 4. */
	public static boolean ehDia(float tod) {
		return escuroDoServidor(tod) < 4;
	}

	private static double frac(double x) {
		return x - Math.floor(x);
	}
}
