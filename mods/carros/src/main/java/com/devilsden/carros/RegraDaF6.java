package com.devilsden.carros;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da frente F6 da rota nova (28/11/2026; o molde é a RegraDa4C2), só para as provas: dentro do naRegraDeAntes, o Carros sai
 * como no main de antes dela (9f36fc1f): o articulado só reto ou dobrado, a sanfona inteira. Fora dela, as VARIAÇÕES DO ARTICULADO (o C5 da
 * decoração 3: o canivete, a sanfona rasgada, a caixa de trás desengatada e a de trás tombada; Articulados). No jogo, nunca.
 * <p>
 * OS 8,7% DO ARTICULADO FICAM (a divergência da 4C2 que o dono mandou manter, 14/11/2026: "Divergências levantadas: manter como estão"; a F0 da
 * rota nova, cortes-final.md, seção 5): o canivete, a sanfona rasgada, a desengatada e a tombada só saem ENTRE OS ARTICULADOS QUE JÁ CABEM (o
 * articulado de antes, reto ou dobrado), por um sorteio à parte, sem tirar do mesmo sorteio: o ônibus que vira articulado é o mesmo com e sem
 * esta regra, e a variação que não cabe volta à pose de antes. A margem do Articulados.perto decide só os pares que um chunk enxerga (ela
 * cresceu para caber as caixas das variações: os pares saem os mesmos).
 * <p>
 * O VALOR DE PARTIDA: DE_PARTIDA é false (a regra nova ligada). A rodada de fotos de ANTES o troca para true e desfaz depois (o mundo sai como o
 * do main); se o desfazer faltar, o ValorDePartidaDasRegrasTest (na decoração) reprova.
 */
public final class RegraDaF6 {
	/** O valor de partida do "na regra de antes" (false: a F6 ligada; só a rodada de fotos de ANTES o troca, e desfaz). */
	static final boolean DE_PARTIDA = false;
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> DE_PARTIDA);

	private RegraDaF6() {
	}

	/** A conta feita na regra de antes da F6 (as contas guardadas têm de ser esquecidas antes: DevilsDenCarros.esquecerOMundo). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/**
	 * A conta feita COM a F6 ligada (a busca das variações da câmera, Articulados.achados: na rodada de fotos de ANTES, com o DE_PARTIDA trocado,
	 * a busca sorteia as variações do mesmo jeito, e a câmera vai ao mesmo lugar nas duas rodadas).
	 */
	public static <T> T naRegraDeHoje(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(false);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A F6 vale nesta conta: nem a regra de antes dela, nem fora da 2ª parte da 4C (o articulado é dela). */
	public static boolean ativa() {
		return !ANTES.get() && RegraDa4C2.ativa();
	}
}
