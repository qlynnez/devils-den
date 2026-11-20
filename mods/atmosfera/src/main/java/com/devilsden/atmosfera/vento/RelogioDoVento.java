package com.devilsden.atmosfera.vento;

/**
 * O relógio do motor do vento (a S2 da Alpha jogável, o pacote 2, 20/11/2026): o tempo REAL, em tiques de 50 ms, somado só com o jogo
 * rodando.
 * <ul>
 * <li><b>Por que o tempo real:</b> o áudio do OpenAL anda no tempo real, numa linha própria. O tique do cliente pode atrasar (o jogo que
 * engasga perde tiques: o {@code Minecraft.runTick} roda no máximo 10 por quadro), e o relógio pelo tique sairia do compasso do arquivo
 * que toca: o próximo segmento entraria tarde, com um buraco.</li>
 * <li><b>Por que para na pausa:</b> com o menu de pausa (o jogo de um jogador), o jogo pausa os canais de som
 * ({@code Minecraft.pauseGame} → {@code SoundManager.pause}), mas o tique do cliente segue rodando. O motor que contasse a pausa trocaria
 * o segmento no meio do menu e, na volta, tocaria fora de hora; e um {@code play} com o jogo pausado tocaria por cima da pausa. Parado,
 * o relógio devolve 0 e o motor não faz nada.</li>
 * </ul>
 */
public final class RelogioDoVento {
	/** 50 ms: um tique do jogo. */
	public static final double NANOS_POR_TIQUE = 50_000_000.0;

	private boolean comecou;
	private long ultimo;
	private double tiques;

	/**
	 * Anda até {@code agoraNanos}; devolve os tiques andados agora (0 na 1ª chamada, com o jogo pausado e se o tempo voltou). O tempo
	 * da pausa nunca entra: na volta, o relógio continua de onde parou.
	 */
	public double avancar(long agoraNanos, boolean pausado) {
		if (!this.comecou) {
			this.comecou = true;
			this.ultimo = agoraNanos;
			return 0;
		}
		long passou = agoraNanos - this.ultimo;
		this.ultimo = agoraNanos;
		if (pausado || passou <= 0) {
			return 0;
		}
		double dt = passou / NANOS_POR_TIQUE;
		this.tiques += dt;
		return dt;
	}

	/** Os tiques andados desde o começo (sem as pausas). */
	public double tiques() {
		return this.tiques;
	}

	/** Recomeça do zero (o mundo novo); a próxima chamada não pula. */
	public void zerar() {
		this.comecou = false;
		this.tiques = 0;
	}
}
