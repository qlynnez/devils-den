package com.devilsden.dev.roteiro;

/**
 * As contas do passo {@code gravar} (o pacote 2 da E1 da Alpha, 20/11/2026): a redução do quadro do jogo para o PNG (a média de cada bloco
 * k × k, de cima para baixo, em RGB) e os tiques em que o quadro sai.
 * <p>
 * Lógica pura, sem Minecraft: testada por {@code RoteiroTest}.
 */
public final class Captura {
	/** A largura do quadro gravado: a tela cheia de 1920 vira 960 × 600 (a metade; a foto do roteiro tem 854). */
	public static final int LARGURA_ALVO = 960;

	private Captura() {
	}

	/** O fator inteiro da redução: a largura sobre 960, arredondado (1 até 1.439 pixels; 2 em 1.920; 3 em 2.560). */
	public static int fator(int largura) {
		return Math.max(1, Math.round(largura / (float) LARGURA_ALVO));
	}

	/**
	 * Reduz o quadro do jogo: {@code abgr} é a imagem como o OpenGL a entrega na {@code NativeImage} (cada int com o R no byte de baixo,
	 * depois o G, o B e o A; a 1ª linha é a de BAIXO da tela); a saída tem {@code largura / k} × {@code altura / k} pixels, de cima para
	 * baixo, em RGB ({@code 0xRRGGBB}, o do {@code BufferedImage.TYPE_INT_RGB}), cada um a média do bloco k × k (a sobra da borda fica de fora).
	 */
	public static int[] reduzir(int[] abgr, int largura, int altura, int k) {
		int l2 = largura / k;
		int a2 = altura / k;
		int[] rgb = new int[l2 * a2];
		int n = k * k;
		for (int y = 0; y < a2; y++) {
			for (int x = 0; x < l2; x++) {
				int r = 0;
				int g = 0;
				int b = 0;
				for (int dy = 0; dy < k; dy++) {
					int linha = (altura - 1 - (y * k + dy)) * largura;
					for (int dx = 0; dx < k; dx++) {
						int p = abgr[linha + x * k + dx];
						r += p & 0xFF;
						g += (p >>> 8) & 0xFF;
						b += (p >>> 16) & 0xFF;
					}
				}
				rgb[y * l2 + x] = (r + n / 2) / n << 16 | (g + n / 2) / n << 8 | (b + n / 2) / n;
			}
		}
		return rgb;
	}

	/** Os tiques entre dois quadros: 20 / qps (1 com 20 por segundo: um quadro a cada tique). */
	public static int aCada(int qps) {
		return 20 / qps;
	}

	/**
	 * O quadro sai no tique {@code tique} (o 0 é o 1º do gravar)? Um a cada {@code aCada(qps)} tiques. Pelo tique, não pela hora: o tique do
	 * cliente sai no começo do quadro desenhado depois de cada 50 ms, e a hora dele oscila com o quadro (no ensaio de 20/11/2026, a vaga
	 * pela hora caía duas vezes na mesma janela de 50 ms e o gravar de 20 s saía com 357 a 389 quadros, não 400). A hora de verdade de cada
	 * quadro vai no CSV, e o vídeo junta por ela.
	 */
	public static boolean tiraNoTique(long tique, int qps) {
		return tique >= 0 && tique % aCada(qps) == 0;
	}
}
