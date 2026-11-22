package com.devilsden.criaturas.noite;

import com.devilsden.nucleo.som.AtenuacaoDoJogo;

/**
 * O VOLUME DOS SONS DO DIRETOR pela distância (a V5, o pedido do integrador, 21/11/2026; a V6 achou ao consertar os sons dela: com o Sound
 * Physics Remastered, os sons do diretor subiam 6 dB além de ~9 blocos). Conta pura, sem o jogo, sobre a lei do jogo que mora no núcleo
 * ({@link AtenuacaoDoJogo}, a mesma da V6 e da S2).
 * <p>
 * O diretor desenha cada som pelo volume NO JOGO PURO (o chamado 3,5, o aviso 3,0, o presságio 4,0, o som longe dos sinais 2,5: o volume
 * acima de 1 estende o alcance a 16 × o volume, e o canal fica no ganho 1). No 1.20.1, o som com o volume {@code v} toca no canal com o
 * ganho min(v, 1) e o alcance max(v, 1) × 16 (o {@code attenuation_distance} dos sons do diretor no {@code sounds.json} da V6); o nível
 * na distância d é o PRODUTO min(v, 1) × o fator da distância, cortado em 1 pelo AL_MAX_GAIN (o {@code AtenuacaoDoJogo.nivelQueSai}). Com o
 * Sound Physics, o alcance cai pelo fator dele e a referência vai a M'/2: o fator chega a 2 perto do som, e o mesmo volume sai mais alto (a
 * medida do WAV da V6, 21/11/2026: o corte é no produto, não no fator sozinho). Aqui, o volume que dá, pela lei de agora, o MESMO nível que o volume do desenho dá no jogo puro: sem o mod, o
 * mesmo volume; com ele, um volume menor.
 * <p>
 * A chave da lei é a do núcleo, que o cliente liga no início: vale no mundo de um jogador (o servidor integrado lê a chave do cliente). No
 * servidor dedicado, o lado do servidor não sabe do mod de cada cliente, e fica a lei do jogo puro (o multijogador é da integração final).
 */
public final class VolumeDoDiretor {
	/** O alcance dos sons do diretor no {@code sounds.json} da V6 (o {@code attenuation_distance}: o padrão do jogo). */
	public static final double ATENUACAO = 16.0;
	/**
	 * O maior volume que o diretor manda (o alcance de 1.024 blocos; o pacote vai só ao jogador, e o canal fica no ganho 1). O sussurro da
	 * madeira que quebra (o arquivo baixo, o nível 0,897 no ouvido) pede o volume ~39 a 64 blocos no jogo puro: a atenuação linear só deixa o
	 * nível quase cheio longe com o alcance enorme.
	 */
	public static final double VOLUME_MAX = 64.0;

	private VolumeDoDiretor() {
	}

	/**
	 * O nível (0 a 1) que o volume dá na distância, pela lei do jogo de agora (o núcleo): o canal em min(v, 1) vezes o fator da distância no
	 * alcance max(v, 1) × 16, o PRODUTO cortado em 1 ({@code AtenuacaoDoJogo.nivelQueSai}; o fator passa de 1 com o Sound Physics antes da
	 * metade do alcance).
	 */
	public static double nivel(double volume, double distancia) {
		return AtenuacaoDoJogo.nivelQueSai(Math.min(volume, 1.0), distancia, Math.max(volume, 1.0) * ATENUACAO);
	}

	/** O nível (0 a 1) que o volume dá na distância no jogo puro (o desenho do diretor): o produto cortado em 1, como no {@link #nivel}. */
	public static double nivelNoJogoPuro(double volume, double distancia) {
		double fator = AtenuacaoDoJogo.ganhoSemSoundPhysics(distancia, Math.max(volume, 1.0) * ATENUACAO);
		return Math.max(0.0, Math.min(1.0, Math.min(volume, 1.0) * fator));
	}

	/**
	 * O volume que, na distância, dá pela lei de agora o nível que o {@code volumeNoJogoPuro} dá no jogo puro. Sem o Sound Physics, o mesmo
	 * volume. Com ele, além do alcance do desenho (o nível 0 no jogo puro), o volume 0: o som não sai (o jogo pula o toque de volume 0). Com o
	 * {@code attenuation_factor} abaixo de 1 (o mod aceita de 0,1 a 1), o alcance dele passa do desenho, e o volume do desenho entregaria de
	 * longe a criatura que o desenho deixa muda (a reverificação, 21/11/2026, N28: o som longe de 2,5 a 40,1 blocos saía 0,496 no fator 0,75 e
	 * 0,998 no 0,5).
	 */
	public static float naDistancia(float volumeNoJogoPuro, double distancia) {
		if (!AtenuacaoDoJogo.comSoundPhysics()) {
			return volumeNoJogoPuro;
		}
		double alvo = nivelNoJogoPuro(volumeNoJogoPuro, distancia);
		if (alvo <= 0.0) {
			return 0.0F;
		}
		return (float) volumePara(alvo, distancia);
	}

	/**
	 * O volume do sinal do mundo (o som do bloco, mandado SÓ ao jogador) para ele chegar no nível {@code nivel} do sussurro na distância, pela
	 * lei de agora, com e sem o Sound Physics (o {@code ParametrosDaNoite.SUSSURRO_*}; o integrador, 21/11/2026: o volume de antes, 0,25 a 0,8
	 * × (d/16 + 0,3), não cobria a distância, e o sinal além de ~16 a 28 blocos nem chegava).
	 */
	public static float doSinal(double nivel, double distancia) {
		return (float) volumePara(nivel, distancia);
	}

	/**
	 * O volume que dá o nível {@code alvo} na distância pela lei de agora (o nível cresce com o volume: a busca pela metade, 40 passos);
	 * {@link #VOLUME_MAX} se nem ele chega.
	 */
	public static double volumePara(double alvo, double distancia) {
		double baixo = 0.0;
		double alto = VOLUME_MAX;
		if (nivel(alto, distancia) < alvo) {
			return alto;
		}
		for (int i = 0; i < 40; i++) {
			double meio = 0.5 * (baixo + alto);
			if (nivel(meio, distancia) < alvo) {
				baixo = meio;
			} else {
				alto = meio;
			}
		}
		return alto;
	}
}
