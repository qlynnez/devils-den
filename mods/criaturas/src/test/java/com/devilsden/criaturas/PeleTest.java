package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayDeque;

import javax.imageio.ImageIO;

import com.devilsden.criaturas.corpo.Pele;
import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Genomas;

import org.junit.jupiter.api.Test;

/**
 * A pele (a V1, pacote 2; a lista da V1, V1.22 e V1.23): a escolha pela semente (nenhuma textura em 100%, a tinta na faixa) e as texturas do
 * mod (128 × 128, cinza; a mancha úmida é o tom mais escuro; a maior mancha ligada pequena: a lição a-mancha-grande-vira-pele-de-onca).
 */
class PeleTest {
	static final String PASTA = "/assets/devilsden_criaturas/textures/entity/criatura/";
	/** O molhado da base (o cinza de 72 a 90: o tom mais escuro) e o teto da maior mancha ligada (4 vizinhos). */
	static final int UMIDO_MAX = 90;
	static final int MANCHA_MAX = 64;

	@Test
	void aEscolhaPelosGenes() {
		int n = 10_000;
		int[] bases = new int[Pele.BASES + 1];
		int[] umidas = new int[Pele.UMIDAS + 1];
		float min = Float.MAX_VALUE;
		float max = 0;
		for (long s = 0; s < n; s++) {
			long semente = s * 0x9E37_79B9_7F4A_7C15L + 20261120L;
			Pele p = Pele.doFenotipo(Fenotipo.de(Genomas.sortear(semente)));
			assertEquals(p, Pele.doFenotipo(Fenotipo.de(Genomas.sortear(semente))), "a mesma semente, a mesma pele");
			bases[p.base()]++;
			umidas[p.umida()]++;
			// o sRGB final: o cinza da base × a tinta de cada canal
			for (float t : new float[] {p.r(), p.g(), p.b()}) {
				min = Math.min(min, Pele.CINZA_MIN * t);
				max = Math.max(max, Pele.CINZA_MAX * t);
			}
			assertTrue(p.r() >= p.g() && p.g() >= p.b(), "o preto quente do trailer (o vermelho acima do azul)");
		}
		for (int k = 1; k <= Pele.BASES; k++) {
			double f = bases[k] / (double) n;
			assertTrue(f >= 0.05 && f <= 0.80, "a base " + k + " em " + f + " (nenhum traço em 100%)");
		}
		for (int k = 0; k <= Pele.UMIDAS; k++) {
			double f = umidas[k] / (double) n;
			assertTrue(f >= 0.05 && f <= 0.80, "a úmida " + k + " em " + f + " (0: sem a camada)");
		}
		System.out.printf("[V1-p2] a pele de %d genomas: o sRGB final de %.1f a %.1f; as bases %s; as úmidas (0 a 4) %s%n", n, min, max,
				java.util.Arrays.toString(bases), java.util.Arrays.toString(umidas));
		assertTrue(min >= 13.0F && max <= 48.0F, "o preto da pele: " + min + " a " + max);
		Pele nominal = new Pele(1, 1, Pele.TINTA_NOMINAL, Pele.TINTA_NOMINAL, Pele.TINTA_NOMINAL);
		assertEquals(18.0F, Pele.CINZA_MIN * nominal.g(), 0.01F, "a tinta nominal dá o sRGB 18 (o molhado do trailer, (20, 19, 18))");
		assertEquals(39.0F, Pele.CINZA_MAX * nominal.g(), 0.01F, "e 39 (o fosco, (39, 36, 35))");
		// os genes nas pontas: o preto 0 é o mais fundo, a umidade baixa não tem a camada, a textura vai pelo resto
		assertEquals(Pele.TINTA_MIN, Pele.de(1L, 0, 0.0F, 0.1F).g(), 1e-6F);
		assertEquals(Pele.TINTA_MAX, Pele.de(1L, 0, 1.0F, 0.1F).g(), 1e-6F);
		assertFalse(Pele.de(1L, 0, 0.5F, 0.1F).temUmida());
		assertEquals(Pele.UMIDAS, Pele.de(1L, 0, 0.5F, 1.0F).umida());
		assertEquals(Pele.de(1L, 2, 0.5F, 0.5F).base(), Pele.de(1L, 6, 0.5F, 0.5F).base(), "a textura 2 e a 6 dão a mesma base (o resto por 4)");
	}

	static BufferedImage imagem(String nome) throws Exception {
		try (InputStream in = PeleTest.class.getResourceAsStream(PASTA + nome)) {
			assertNotNull(in, "não achei a textura " + nome);
			return ImageIO.read(in);
		}
	}

	@Test
	void asTexturasDeBase() throws Exception {
		for (int k = 1; k <= Pele.BASES; k++) {
			BufferedImage img = imagem("pele_" + k + ".png");
			assertEquals(128, img.getWidth());
			assertEquals(128, img.getHeight());
			boolean[][] umido = new boolean[128][128];
			int molhados = 0;
			for (int y = 0; y < 128; y++) {
				for (int x = 0; x < 128; x++) {
					int argb = img.getRGB(x, y);
					int a = argb >>> 24;
					int r = argb >> 16 & 255;
					int g = argb >> 8 & 255;
					int b = argb & 255;
					assertEquals(255, a, "a base é opaca");
					assertTrue(r == g && g == b, "a base é cinza (a cor sai da tinta)");
					assertTrue(g >= Pele.CINZA_MIN && g <= Pele.CINZA_MAX, "o cinza " + g + " fora da faixa, pele_" + k);
					if (g <= UMIDO_MAX) {
						umido[y][x] = true;
						molhados++;
					}
				}
			}
			double f = molhados / (128.0 * 128.0);
			int mancha = maiorMancha(umido);
			System.out.printf("[V1-p2] pele_%d: o molhado %.3f, a maior mancha %d texels%n", k, f, mancha);
			assertTrue(f >= 0.06 && f <= 0.32, "a proporção do molhado " + f + ", pele_" + k);
			assertTrue(mancha <= MANCHA_MAX, "a mancha grande vira pele de onça: " + mancha + " texels, pele_" + k);
		}
	}

	@Test
	void asCamadasUmidas() throws Exception {
		for (int k = 1; k <= Pele.UMIDAS; k++) {
			BufferedImage img = imagem("umida_" + k + ".png");
			assertEquals(128, img.getWidth());
			assertEquals(128, img.getHeight());
			boolean[][] cobre = new boolean[128][128];
			int n = 0;
			int escuros = 0;
			int brilhos = 0;
			for (int y = 0; y < 128; y++) {
				for (int x = 0; x < 128; x++) {
					int argb = img.getRGB(x, y);
					if (argb >>> 24 == 0) {
						continue;
					}
					assertEquals(255, argb >>> 24, "a camada é recortada: o texel é todo ou nada");
					int g = argb >> 8 & 255;
					cobre[y][x] = true;
					n++;
					if (g < Pele.CINZA_MIN) {
						escuros++;
					} else if (g >= 170) {
						brilhos++;
					} else {
						throw new AssertionError("o texel da úmida nem é o escorrido nem o brilho: " + g);
					}
				}
			}
			double f = n / (128.0 * 128.0);
			double fb = brilhos / (128.0 * 128.0);
			System.out.printf("[V1-p2] umida_%d: cobre %.3f, o brilho %.4f, a maior mancha %d%n", k, f, fb, maiorMancha(cobre));
			assertTrue(f >= 0.02 && f <= 0.12, "a camada úmida cobre " + f);
			assertTrue(escuros > brilhos, "o escorrido é o tom mais escuro e domina");
			assertTrue(fb > 0 && fb <= 0.01, "o brilho é ponto: " + fb);
			assertTrue(maiorMancha(cobre) <= MANCHA_MAX, "a maior mancha da úmida");
		}
	}

	/** A maior região ligada (4 vizinhos). */
	static int maiorMancha(boolean[][] m) {
		boolean[][] vista = new boolean[128][128];
		int maior = 0;
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int y0 = 0; y0 < 128; y0++) {
			for (int x0 = 0; x0 < 128; x0++) {
				if (!m[y0][x0] || vista[y0][x0]) {
					continue;
				}
				int n = 0;
				vista[y0][x0] = true;
				fila.add(new int[] {y0, x0});
				while (!fila.isEmpty()) {
					int[] p = fila.poll();
					n++;
					for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
						int y = p[0] + d[0];
						int x = p[1] + d[1];
						if (y >= 0 && y < 128 && x >= 0 && x < 128 && m[y][x] && !vista[y][x]) {
							vista[y][x] = true;
							fila.add(new int[] {y, x});
						}
					}
				}
				maior = Math.max(maior, n);
			}
		}
		return maior;
	}
}
