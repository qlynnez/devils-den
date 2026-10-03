package com.devilsden.atmosfera.evento;

/**
 * Os eventos do clima (pedido do dono, 03/10/2026), com quanto duram e de quanto em quanto voltam.
 * ⚑ Os tempos são proposta do agente, para o dono ajustar: em minutos de jogo real (um dia do
 * Minecraft = 20 min). Cada evento sorteia a duração e o intervalo dentro das faixas.
 *
 * Onde cada um vale: a tempestade de areia só no deserto, a de poeira só no ermo, a grande erupção
 * só na região vulcânica (tags de bioma, TagsAtmosfera); raios secos e terremoto em qualquer bioma.
 */
public enum TipoDeEvento {
	TEMPESTADE_DE_AREIA("tempestade_de_areia", 120, 240, 20, 40),
	TEMPESTADE_DE_POEIRA("tempestade_de_poeira", 120, 240, 20, 40),
	RAIOS_SECOS("raios_secos", 60, 120, 25, 50),
	TERREMOTO("terremoto", 15, 30, 40, 80),
	GRANDE_ERUPCAO("grande_erupcao", 60, 90, 60, 120);

	public static final int TICKS_POR_SEGUNDO = 20;

	private final String nome;
	private final int duracaoMinima;
	private final int duracaoMaxima;
	private final int intervaloMinimo;
	private final int intervaloMaximo;

	/** Duração em segundos; intervalo até o próximo, em minutos. */
	TipoDeEvento(String nome, int duracaoMinimaS, int duracaoMaximaS, int intervaloMinimoMin, int intervaloMaximoMin) {
		this.nome = nome;
		this.duracaoMinima = duracaoMinimaS * TICKS_POR_SEGUNDO;
		this.duracaoMaxima = duracaoMaximaS * TICKS_POR_SEGUNDO;
		this.intervaloMinimo = intervaloMinimoMin * 60 * TICKS_POR_SEGUNDO;
		this.intervaloMaximo = intervaloMaximoMin * 60 * TICKS_POR_SEGUNDO;
	}

	public String nome() {
		return this.nome;
	}

	/** Uma duração sorteada, em ticks. 'sorteio' vai de 0 a 1. */
	public long duracao(double sorteio) {
		return this.duracaoMinima + Math.round(sorteio * (this.duracaoMaxima - this.duracaoMinima));
	}

	/** Um intervalo sorteado até a próxima vez, em ticks. */
	public long intervalo(double sorteio) {
		return this.intervaloMinimo + Math.round(sorteio * (this.intervaloMaximo - this.intervaloMinimo));
	}

	public static TipoDeEvento peloNome(String nome) {
		for (TipoDeEvento tipo : values()) {
			if (tipo.nome.equals(nome)) {
				return tipo;
			}
		}
		return null;
	}
}
