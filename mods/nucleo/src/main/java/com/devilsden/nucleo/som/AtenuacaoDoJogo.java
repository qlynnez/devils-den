package com.devilsden.nucleo.som;

/**
 * A ATENUAÇÃO DO JOGO PELA DISTÂNCIA, com e sem o Sound Physics Remastered (a revisão independente da Alpha, 21/11/2026: levado da V6 para
 * o núcleo, para a V5 e a S2 usarem a mesma conta; a família N-som). Conta pura, sem o jogo.
 * <p>
 * O som com posição e o volume ≤ 1 vai do ganho 1 no lugar a 0 no alcance M (o {@code attenuation_distance} do {@code sounds.json}; com o
 * volume acima de 1, M = o volume × a atenuação, e o ganho do canal fica em 1):
 * <ul>
 * <li><b>o jogo puro</b> ({@code Channel.linearAttenuation} do 1.20.1: o modelo linear, a referência 0, o rolloff 1): 1 − d/M;</li>
 * <li><b>com o Sound Physics Remastered</b> (1.4.10 e 1.5.1, conferido no javap do {@code SourceMixin}): o mod divide o M pelo
 * {@code attenuation_factor} (só com o {@code enabled}) e põe a distância de referência em M'/2 (sempre: a injeção no fim do
 * {@code linearAttenuation} não confere o {@code enabled}). O fator da distância vira 2·(1 − d/M'): +6 dB do jogo puro em toda distância, e
 * acima de 1 antes de M'/2 (até 2 no lugar). O modelo do jogo é o linear SEM trava (o {@code AL_LINEAR_DISTANCE}), e o AL_MAX_GAIN (1) corta
 * o PRODUTO, o volume × o fator, não o fator sozinho: MEDIDO no WAV do jogo em 21/11/2026 (o volume pela trava errada saiu +2,5 dB a 8, 16
 * e 32 blocos, onde o fator é 1,33, e igual a 64, onde é 0,67).</li>
 * </ul>
 * Quem toca um som e quer um nível pela distância divide o nível pedido pelo {@link #ganhoDoJogo} ({@link #volumePara}). O lado do cliente do
 * núcleo ({@code SoundPhysicsNoCliente}) liga a chave no início, pelo {@code FabricLoader} e pela configuração do mod.
 */
public final class AtenuacaoDoJogo {
	/** Abaixo deste ganho, o toque não sai (o fim do alcance). */
	public static final double GANHO_MINIMO = 0.02;

	private static volatile boolean soundPhysics;
	private static volatile double fatorDoSoundPhysics = 1.0;

	private AtenuacaoDoJogo() {
	}

	/** O cliente diz se o Sound Physics Remastered está no jogo e o fator dele (o {@code attenuation_factor} com o {@code enabled}; 1 sem). */
	public static void usarSoundPhysics(boolean ligado, double fator) {
		soundPhysics = ligado;
		fatorDoSoundPhysics = fator > 0.0 ? fator : 1.0;
	}

	/** O Sound Physics Remastered está no jogo (a lei do ganho é a dele)? */
	public static boolean comSoundPhysics() {
		return soundPhysics;
	}

	/** O fator de atenuação do Sound Physics em uso (1 sem o mod). */
	public static double fatorDoSoundPhysics() {
		return soundPhysics ? fatorDoSoundPhysics : 1.0;
	}

	/** O ganho do jogo puro na distância, com o alcance {@code atenuacao}: 1 − d/M (negativo além do alcance: o OpenAL corta em 0). */
	public static double ganhoSemSoundPhysics(double distancia, double atenuacao) {
		return 1.0 - distancia / atenuacao;
	}

	/**
	 * O fator da distância com o Sound Physics: 2·(1 − d/M'), M' = M / o fator, cortado só em 0 (acima de 1 antes de M'/2: quem corta em 1
	 * é o AL_MAX_GAIN, no produto com o volume; o {@link #nivelQueSai}).
	 */
	public static double ganhoComSoundPhysics(double distancia, double atenuacao, double fator) {
		double m = atenuacao / (fator > 0.0 ? fator : 1.0);
		return Math.max(0.0, 2.0 * (1.0 - distancia / m));
	}

	/** O nível que sai de um toque com o volume {@code volume} (0 a 1) na distância: o volume × o fator da distância, cortado em 1. */
	public static double nivelQueSai(double volume, double distancia, double atenuacao) {
		return Math.max(0.0, Math.min(1.0, volume * ganhoDoJogo(distancia, atenuacao)));
	}

	/** O fator da distância que o OpenAL dá agora a um som com posição (pela chave do {@link #usarSoundPhysics}; com o mod, pode passar de 1). */
	public static double ganhoDoJogo(double distancia, double atenuacao) {
		return soundPhysics ? ganhoComSoundPhysics(distancia, atenuacao, fatorDoSoundPhysics) : ganhoSemSoundPhysics(distancia, atenuacao);
	}

	/**
	 * O volume do toque (0 a 1) para o nível sair o {@code nivel} pedido (1 = o cheio) depois da atenuação do jogo; 0 quando o ganho do jogo
	 * já é menor que {@link #GANHO_MINIMO} (o toque não sai). O volume ≤ 1 deixa o alcance em M.
	 */
	public static float volumePara(double nivel, double distancia, double atenuacao) {
		double ganho = ganhoDoJogo(distancia, atenuacao);
		if (ganho <= GANHO_MINIMO) {
			return 0.0F;
		}
		return (float) Math.min(1.0, nivel / ganho);
	}
}
