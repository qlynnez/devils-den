package com.devilsden.ruinas.cidade;

/**
 * Uma peça do prédio desenhado (Volume): o que vai em cada bloco, sem dizer ainda de que bloco do
 * jogo (a Construcao escolhe pelo estilo e pelo bioma). As que têm direção ou eixo giram junto com
 * o prédio (girada): _N, _S, _L e _O são norte, sul, leste e oeste; _X, _Y e _Z, o eixo.
 *
 * As LAJE_VIGA são lajes com uma viga de aço dentro: inteiras, parecem laje; quando o concreto cai
 * (o estrago), sobra a viga (pedido do dono, 06/10/2026: "como se fossem partes de concreto que
 * caíram, deixando apenas as vigas de sustentação").
 */
public enum Peca {
	/** Fora do prédio: a Construcao não mexe. */
	NADA,
	/** Vazio de propósito (dentro do prédio, a porta, a janela sem vidro). */
	AR,
	/** O chão do quintal, nivelado: o chão do bioma. */
	CHAO,
	PISO, LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, TELHADO,
	PAREDE, PAREDE_GASTA, BASE, PILAR, FAIXA, CALCADA,
	VIDRO_X, VIDRO_Z, VIDRO_QUEBRADO_X, VIDRO_QUEBRADO_Z, GRADE_X, GRADE_Z,
	VIGA_X, VIGA_Y, VIGA_Z, VERGALHAO,
	ESCADA_N, ESCADA_L, ESCADA_S, ESCADA_O,
	TELHA, TELHA_N, TELHA_L, TELHA_S, TELHA_O, TELHA_LAJE,
	ENTULHO, ENTULHO_LAJE, CHAPA, AR_CONDICIONADO, CHAMINE, POSTE, LUMINARIA, TRONCO;

	public boolean solida() {
		return this != NADA && this != AR;
	}

	/** É escada (por onde se sobe)? */
	public boolean escada() {
		return this == ESCADA_N || this == ESCADA_L || this == ESCADA_S || this == ESCADA_O;
	}

	/** A peça depois de girar o prédio: a frente desenhada (norte) vira a 'frente' de verdade. */
	public Peca girada(Predio.Frente frente) {
		int voltas = switch (frente) {
			case NORTE -> 0;
			case LESTE -> 1;
			case SUL -> 2;
			case OESTE -> 3;
		};
		if (voltas == 0) {
			return this;
		}
		boolean trocaEixo = voltas % 2 == 1;
		return switch (this) {
			case ESCADA_N, ESCADA_L, ESCADA_S, ESCADA_O -> direcao(new Peca[] {ESCADA_N, ESCADA_L, ESCADA_S, ESCADA_O}, voltas);
			case TELHA_N, TELHA_L, TELHA_S, TELHA_O -> direcao(new Peca[] {TELHA_N, TELHA_L, TELHA_S, TELHA_O}, voltas);
			case VIDRO_X -> trocaEixo ? VIDRO_Z : this;
			case VIDRO_Z -> trocaEixo ? VIDRO_X : this;
			case VIDRO_QUEBRADO_X -> trocaEixo ? VIDRO_QUEBRADO_Z : this;
			case VIDRO_QUEBRADO_Z -> trocaEixo ? VIDRO_QUEBRADO_X : this;
			case GRADE_X -> trocaEixo ? GRADE_Z : this;
			case GRADE_Z -> trocaEixo ? GRADE_X : this;
			case VIGA_X -> trocaEixo ? VIGA_Z : this;
			case VIGA_Z -> trocaEixo ? VIGA_X : this;
			case LAJE_VIGA_X -> trocaEixo ? LAJE_VIGA_Z : this;
			case LAJE_VIGA_Z -> trocaEixo ? LAJE_VIGA_X : this;
			default -> this;
		};
	}

	/** Gira uma das quatro direções (na ordem norte, leste, sul, oeste) 'voltas' quartos de volta no sentido do relógio. */
	private Peca direcao(Peca[] ordem, int voltas) {
		for (int i = 0; i < 4; i++) {
			if (ordem[i] == this) {
				return ordem[(i + voltas) % 4];
			}
		}
		return this;
	}
}
