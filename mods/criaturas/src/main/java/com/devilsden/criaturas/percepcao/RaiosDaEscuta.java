package com.devilsden.criaturas.percepcao;

import com.devilsden.nucleo.som.Material;

/**
 * OS RAIOS DA ESCUTA DA CRIATURA (a V4, pacote 1; o plano da Alpha, 2.1 "A noite como jogo", item 2; a crítica do terror, A3; a
 * {@code lista-v4p1.md}, P-04 e P-05): a que distância ela ouve cada tipo de barulho. Conta pura, sem as classes de registro do jogo,
 * testada sem o jogo ({@code RaiosDaEscutaTest}); o {@link OuvidoDaCriatura} traduz cada evento do jogo (os mesmos das vibrações do
 * sculk e do Warden, {@code GameEventTagsProvider.java:14-54}) para um {@link Tipo}.
 * <p>
 * A regra do jogo que o jogador já conhece fica: agachado, os passos, o pouso, o nado e o tiro não contam (a etiqueta
 * {@code ignore_vibrations_sneaking}, {@code :69-70}); a lã tapa. De dia não há criatura: saquear nunca é punido; de noite, abrir o armário
 * de aço às 3 h é uma escolha.
 * <p>
 * Os números são PROPOSTA (o plano, a tabela "Os números PROPOSTOS": andar ~12, correr ~24, agachado 0, pousar 12, pôr ou quebrar bloco 16,
 * contêiner de metal 16 e de madeira ou tecido 6 a 8, comer 6, a luta 24); os outros tipos, desta frente.
 */
public final class RaiosDaEscuta {
	/** O tipo de barulho (cada evento do jogo cai num; o {@code OuvidoDaCriatura} faz a tradução). Tipo novo vai no fim. */
	public enum Tipo {
		/** o passo (andando ou correndo) */
		PASSO,
		/** o pouso de um pulo ou de uma queda */
		POUSO,
		/** o nado, o mergulho, o planar */
		NADO,
		/** pôr ou quebrar um bloco; acender o pavio; o teleporte; a nota */
		BLOCO,
		/** o botão, a alavanca, a placa, o gancho; a entidade posta; o balde */
		MEXER,
		/** abrir ou fechar um contêiner (o material decide) */
		CONTEINER,
		/** abrir ou fechar a porta, o alçapão, o portão (o material decide) */
		PORTA,
		/** comer, beber */
		COMER,
		/** o dano e a morte de quem luta */
		LUTA,
		/** o miúdo: equipar, montar, tosquiar, usar um item */
		MIUDO,
		/** o tiro (o arco, a besta, o tridente, a bola de neve) */
		TIRO,
		/** o projétil que cai */
		FLECHA,
		/** a explosão, a buzina */
		EXPLOSAO
	}

	/** A classe do material para a escuta. */
	public enum Classe {
		/** o aço, a chapa, a grade, o metal miúdo: soa longe */
		METAL,
		/** a madeira, o tecido, o saco: abafa */
		MADEIRA_OU_TECIDO,
		/** o resto (a cerâmica, o vidro, a pedra, o plástico) */
		OUTRO
	}

	public static final double ANDAR = 12.0;
	public static final double CORRER = 24.0;
	public static final double POUSAR = 12.0;
	public static final double NADAR = 12.0;
	public static final double BLOCO = 16.0;
	public static final double MEXER = 8.0;
	public static final double CONTEINER_METAL = 16.0;
	public static final double CONTEINER_MADEIRA = 7.0;
	public static final double CONTEINER_OUTRO = 10.0;
	public static final double PORTA_METAL = 16.0;
	public static final double PORTA_MADEIRA = 8.0;
	public static final double PORTA_OUTRO = 10.0;
	public static final double COMER = 6.0;
	public static final double LUTA = 24.0;
	public static final double MIUDO = 6.0;
	public static final double TIRO = 16.0;
	public static final double FLECHA = 12.0;
	public static final double EXPLOSAO = 48.0;
	/** O maior raio da tabela (a explosão e a buzina). */
	public static final double MAIOR = 48.0;

	private RaiosDaEscuta() {
	}

	/**
	 * O raio do barulho, em blocos. {@code correndo}: quem deu o passo corria; {@code material}: a classe do bloco (só o contêiner e a porta
	 * a usam). Agachado não chega aqui: a regra do jogo o corta antes.
	 */
	public static double raio(Tipo tipo, boolean correndo, Classe material) {
		return switch (tipo) {
			case PASSO -> correndo ? CORRER : ANDAR;
			case POUSO -> POUSAR;
			case NADO -> NADAR;
			case BLOCO -> BLOCO;
			case MEXER -> MEXER;
			case CONTEINER -> switch (material) {
				case METAL -> CONTEINER_METAL;
				case MADEIRA_OU_TECIDO -> CONTEINER_MADEIRA;
				case OUTRO -> CONTEINER_OUTRO;
			};
			case PORTA -> switch (material) {
				case METAL -> PORTA_METAL;
				case MADEIRA_OU_TECIDO -> PORTA_MADEIRA;
				case OUTRO -> PORTA_OUTRO;
			};
			case COMER -> COMER;
			case LUTA -> LUTA;
			case MIUDO -> MIUDO;
			case TIRO -> TIRO;
			case FLECHA -> FLECHA;
			case EXPLOSAO -> EXPLOSAO;
		};
	}

	/** O maior raio que o tipo pode ter (antes do material e da corrida): o corte rápido antes de procurar as criaturas. */
	public static double raioMaximo(Tipo tipo) {
		double maior = 0.0;
		for (Classe c : Classe.values()) {
			maior = Math.max(maior, Math.max(raio(tipo, false, c), raio(tipo, true, c)));
		}
		return maior;
	}

	/** O tipo depende do material do bloco (o contêiner, a porta)? */
	public static boolean peloMaterial(Tipo tipo) {
		return tipo == Tipo.CONTEINER || tipo == Tipo.PORTA;
	}

	/** A classe de um material do núcleo (o que a S0 vai dizer de cada móvel, pelo {@code MateriaisDaMobilia}). */
	public static Classe classe(Material material) {
		return switch (material) {
			case ACO_PESADO, CHAPA, GRADE, METAL_MIUDO, METAL_AGUDO -> Classe.METAL;
			case MADEIRA, MADEIRA_LEVE, MADEIRA_VELHA, TECIDO, SACO -> Classe.MADEIRA_OU_TECIDO;
			default -> Classe.OUTRO;
		};
	}
}
