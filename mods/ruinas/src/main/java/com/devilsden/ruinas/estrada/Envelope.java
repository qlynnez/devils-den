package com.devilsden.ruinas.estrada;

/**
 * O ENVELOPE de um perfil (M4A1c, o metrô; a conta do estudo, `metro.md` seção 3, proposta do agente): uma fila de
 * pontos, cada um com a faixa de altura permitida [lo, hi], e a subida máxima de cada ponto para o seguinte (sub[i], de
 * i para i + 1; 0 dentro de uma estação plana). Conta pura, O(n):
 * - envoltoria: aperta as faixas até ficarem só as alturas que cabem com TODAS as outras (uma ida e uma volta, cada ponto
 *   limitado pelo vizinho mais a subida). Depois dela, qualquer altura dentro da faixa de um ponto tem um perfil inteiro
 *   que passa por ela (a conferência contra a força bruta está no EnvelopeTest);
 * - limitar: o perfil mais perto do alvo que respeita as faixas já apertadas e as subidas (o alvo preso na faixa, depois
 *   uma ida e uma volta limitando a subida pelo vizinho).
 * O metrô usa as duas para o perfil das linhas (PlantaDoMetro): as estações entram uma a uma, como pinos, e a que não cabe
 * é recusada.
 */
public final class Envelope {
	private Envelope() {
	}

	/** Aperta lo e hi (no lugar) pelas subidas. Diz se ainda cabe (em todo ponto, lo ≤ hi). */
	public static boolean envoltoria(double[] lo, double[] hi, double[] sub) {
		int n = lo.length;
		for (int i = 1; i < n; i++) {
			lo[i] = Math.max(lo[i], lo[i - 1] - sub[i - 1]);
			hi[i] = Math.min(hi[i], hi[i - 1] + sub[i - 1]);
		}
		for (int i = n - 2; i >= 0; i--) {
			lo[i] = Math.max(lo[i], lo[i + 1] - sub[i]);
			hi[i] = Math.min(hi[i], hi[i + 1] + sub[i]);
		}
		for (int i = 0; i < n; i++) {
			if (lo[i] > hi[i] + 1e-9) {
				return false;
			}
		}
		return true;
	}

	/** O perfil mais perto do 'alvo' dentro de lo e hi (já apertados pela envoltoria) e com as subidas respeitadas. */
	public static double[] limitar(double[] alvo, double[] lo, double[] hi, double[] sub) {
		double[] h = alvo.clone();
		int n = h.length;
		for (int i = 0; i < n; i++) {
			if (i > 0) {
				h[i] = Math.max(h[i - 1] - sub[i - 1], Math.min(h[i - 1] + sub[i - 1], h[i]));
			}
			h[i] = Math.max(lo[i], Math.min(hi[i], h[i]));
		}
		for (int i = n - 2; i >= 0; i--) {
			h[i] = Math.max(h[i + 1] - sub[i], Math.min(h[i + 1] + sub[i], h[i]));
			h[i] = Math.max(lo[i], Math.min(hi[i], h[i]));
		}
		return h;
	}
}
