package com.devilsden.atmosfera.vento;

/**
 * A força do vento pela altura e pela tempestade (a S2 da Alpha jogável, o pacote 2, 20/11/2026): o volume da cama, de 0,5 (o nível do
 * vento de hoje: a cama nova tem 6 dB de folga no arquivo, −19 LUFS) a 1,0 (+6 dB) no alto dos prédios e na tempestade. Lógica pura.
 */
public final class ClimaDoVento {
	/** Acima do chão em volta, o vento começa a crescer a partir daqui (blocos)... */
	public static final double ALTURA_DE = 8.0;
	/** ...e chega ao cheio aqui (blocos): o alto de um prédio da metrópole, o pico de um morro. */
	public static final double ALTURA_ATE = 40.0;
	/** O quanto a tempestade cheia reforça a cama (0,8: quase o cheio). */
	public static final double PESO_DA_TEMPESTADE = 0.8;
	/** A partir daqui, o sorteio da cama troca o peso da força para o da tempestade (o calmo sai). */
	public static final float TEMPESTADE_NO_SORTEIO = 0.5F;

	private ClimaDoVento() {
	}

	/** O reforço pela altura acima do chão em volta, de 0 a 1. */
	public static float reforcoDaAltura(double alturaAcimaDoChao) {
		double x = (alturaAcimaDoChao - ALTURA_DE) / (ALTURA_ATE - ALTURA_DE);
		return (float) Math.max(0.0, Math.min(1.0, x));
	}

	/** O volume da cama V, de 0,5 a 1,0: 0,5 × (1 + o reforço da altura + 0,8 × a tempestade, até 1). */
	public static float volumeDaCama(double volumeDeHoje, float reforcoDaAltura, float tempestade) {
		double reforco = Math.max(0.0, Math.min(1.0, reforcoDaAltura + PESO_DA_TEMPESTADE * Math.max(0F, tempestade)));
		return (float) (volumeDeHoje * (1.0 + reforco));
	}
}
