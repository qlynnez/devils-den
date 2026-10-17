package com.devilsden.ruinas.residuos;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario.Chao;

/**
 * A PRÉVIA DO ATERRO SANITÁRIO (a atualização de variação, a frente 1L, 17/10/2026), sem o jogo, para o agente conferir a forma: (1) DE CIMA,
 * cada coluna pela cor do que ela é (o pátio, a pista, a balança, o maciço sombreado pela altura, a rampa, a frente de trabalho, as lagoas,
 * a cerca, o acesso, a mistura, os drenos, as árvores do cinturão) e (2) EM PERSPECTIVA (de 3/4, a partir da portaria), as colunas como
 * caixas da altura do chão, com as obras pequenas por cima. Quem aprova é a foto no jogo. Os PNG vão para DEVILSDEN_PREVIAS (ou
 * java.io.tmpdir/devilsden-previas-aterro).
 */
class PreviaDoAterroSanitarioTest {
	static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-aterro");
		Files.createDirectories(p);
		return p;
	}

	static int cor(Chao c, int topo, int h) {
		return switch (c) {
			case PATIO -> 0x9A8E74;
			case PISTA, ACESSO -> 0x3C3C40;
			case BALANCA -> 0x7A4A2C;
			case RAMPA -> 0xA49C90;
			case FRENTE -> 0x6A5644;
			case LAGOA -> topo < h - 2 ? 0x5A524A : 0x1E1E22;
			case CERCA -> 0x8C8C90;
			case TALUDE -> 0x7C8460;
			case MISTURA -> 0x6E7A54;
			case MACICO -> 0x5E7A3E;
			default -> 0x4A5A36;
		};
	}

	static int sombra(int cor, double f) {
		int r = (int) Math.max(0, Math.min(255, (cor >> 16 & 255) * f));
		int g = (int) Math.max(0, Math.min(255, (cor >> 8 & 255) * f));
		int b = (int) Math.max(0, Math.min(255, (cor & 255) * f));
		return r << 16 | g << 8 | b;
	}

	@Test
	void desenharDeCimaEEmPerspectiva() throws IOException {
		AterrosSanitariosTest.Mundo w = AterrosSanitariosTest.mundo(AterrosSanitariosTest.SAIS[0]);
		List<PlantaDoAterroSanitario> plantas = w.plantas();
		assertTrue(!plantas.isEmpty());
		Povoados povo = w.rodovias.povoados();
		int feitas = 0;
		for (PlantaDoAterroSanitario p : plantas.subList(0, Math.min(2, plantas.size()))) {
			int[] a = p.alcance();
			int k = 3;
			int lx = a[2] - a[0] + 1;
			int lz = a[3] - a[1] + 1;
			BufferedImage img = new BufferedImage(lx * k, lz * k, BufferedImage.TYPE_INT_RGB);
			int h = p.altura();
			for (int x = a[0]; x <= a[2]; x++) {
				for (int z = a[1]; z <= a[3]; z++) {
					int natural = RelevoDeMentira.chao(x, z);
					Chao c = p.chao(x, z);
					int y = p.alvo(x, z, natural);
					int base = c == Chao.FORA ? 0x4A5A36 : cor(c, y, h);
					if (p.canaleta(x, z)) {
						base = 0xB0AEA8;
					}
					if (p.coroa(x, z)) {
						base = 0x8A8A88;
					}
					if (p.dreno(x, z) != null) {
						base = p.dreno(x, z).caido() ? 0xC04040 : 0xF0F0F0;
					}
					if (p.arvore(x, z, povo) > 0) {
						base = 0x2A1A0E;
					}
					int corFinal = sombra(base, 0.75 + 0.04 * (y - h));
					for (int i = 0; i < k; i++) {
						for (int j = 0; j < k; j++) {
							img.setRGB((x - a[0]) * k + i, (z - a[1]) * k + j, corFinal);
						}
					}
				}
			}
			for (Colocada c : p.obras()) {
				int[] r = c.retangulo();
				for (int x = r[0]; x <= r[2]; x++) {
					for (int z = r[1]; z <= r[3]; z++) {
						int[] uv = c.local(x, z);
						short[] col = c.obra().coluna(uv[0], uv[1]);
						if (col != null && col.length > 2) {
							for (int i = 0; i < k; i++) {
								for (int j = 0; j < k; j++) {
									img.setRGB((x - a[0]) * k + i, (z - a[1]) * k + j, 0xD8D0C0);
								}
							}
						}
					}
				}
			}
			File f = pasta().resolve("aterro_cima_" + feitas + ".png").toFile();
			ImageIO.write(img, "png", f);
			File iso = pasta().resolve("aterro_3_4_" + feitas + ".png").toFile();
			ImageIO.write(perspectiva(p, povo), "png", iso);
			System.out.println("[previa] " + f + " e " + iso + ": " + p);
			feitas++;
		}
	}

	/** A perspectiva de 3/4 do núcleo (e da mistura), vista da portaria: as colunas como caixas, de trás para a frente; as obras por cima. */
	static BufferedImage perspectiva(PlantaDoAterroSanitario p, Povoados povo) {
		AterrosSanitarios.Sitio s = p.sitio();
		int m = 6;
		int w = s.largura() + 2 * m;
		int d = s.fundo() + 2 * m;
		int k = 4;
		int alto = 40;
		BufferedImage img = new BufferedImage((w + d) * k + 40, (w + d) * k / 2 + alto * k + 40, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new Color(0xD6CDBE));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		double ox = d * k + 20;
		double oy = alto * k + 20;
		int h = p.altura();
		// as obras pequenas: a altura extra em cada coluna
		java.util.Map<Long, int[]> obras = new java.util.HashMap<>();
		for (Colocada c : p.obras()) {
			int[] r = c.retangulo();
			for (int x = r[0]; x <= r[2]; x++) {
				for (int z = r[1]; z <= r[3]; z++) {
					int[] uv = c.local(x, z);
					short[] col = c.obra().coluna(uv[0], uv[1]);
					int topo = 0;
					for (int i = 0; col != null && i < col.length; i += 2) {
						Material mat = Obra.material(col[i + 1]);
						if (mat.solido() && mat != Material.AR) {
							topo = Math.max(topo, col[i]);
						}
					}
					obras.put(((long) x << 32) ^ (z & 0xFFFFFFFFL), new int[] {topo});
				}
			}
		}
		// u ao longo da frente, v para dentro: a portaria embaixo (perto de quem olha); pintado de trás (v grande) para a frente
		for (int v = d - 1 - m; v >= -m; v--) {
			int vv = d - 1 - m - v;
			for (int u = -m; u <= w - 1 - m; u++) {
				int[] c = PlantaDoAterroSanitario.mundoDaColuna(s.frente(), s.x0(), s.z0(), s.largura(), s.fundo(), u, v);
				int natural = RelevoDeMentira.chao(c[0], c[1]);
				Chao ch = p.chao(c[0], c[1]);
				int y = p.alvo(c[0], c[1], natural) - h;
				int cor = ch == Chao.FORA ? 0x4A5A36 : cor(ch, y + h, h);
				if (p.canaleta(c[0], c[1])) {
					cor = 0xB0AEA8;
				}
				int extra = 0;
				PlantaDoAterroSanitario.Dreno dr = p.dreno(c[0], c[1]);
				if (dr != null) {
					extra = dr.caido() ? 1 : dr.altura() + 1;
				}
				int arv = p.arvore(c[0], c[1], povo);
				int[] ob = obras.get(((long) c[0] << 32) ^ (c[1] & 0xFFFFFFFFL));
				coluna(g, ox, oy, k, u + m, vv, y, cor);
				if (extra > 0) {
					coluna(g, ox, oy, k, u + m, vv, y + extra, 0xC8C8CC);
				}
				if (arv > 0) {
					coluna(g, ox, oy, k, u + m, vv, y + arv, 0x3A2A1A);
				}
				if (ob != null && ob[0] > 0) {
					coluna(g, ox, oy, k, u + m, vv, y + ob[0], 0xD8D0C0);
				}
			}
		}
		return img;
	}

	/** Uma coluna (u, v) da altura y, como a caixa de cima e os dois lados da frente (sombreados). */
	private static void coluna(Graphics2D g, double ox, double oy, int k, int u, int v, int y, int cor) {
		double[] a = tela(ox, oy, k, u, y, v);
		double[] b = tela(ox, oy, k, u + 1, y, v);
		double[] c = tela(ox, oy, k, u + 1, y, v + 1);
		double[] dd = tela(ox, oy, k, u, y, v + 1);
		double[] e = tela(ox, oy, k, u, -3, v);
		double[] f = tela(ox, oy, k, u + 1, -3, v);
		double[] gg = tela(ox, oy, k, u, -3, v + 1);
		g.setColor(new Color(sombra(cor, 0.62)));
		g.fillPolygon(poligono(a, b, f, e));
		g.setColor(new Color(sombra(cor, 0.8)));
		g.fillPolygon(poligono(a, dd, gg, e));
		g.setColor(new Color(cor));
		g.fillPolygon(poligono(a, b, c, dd));
	}

	private static double[] tela(double ox, double oy, int k, double u, double y, double v) {
		return new double[] {ox + (u - v) * k, oy + (u + v) * k / 2.0 - y * k};
	}

	private static Polygon poligono(double[]... pts) {
		Polygon p = new Polygon();
		for (double[] q : pts) {
			p.addPoint((int) Math.round(q[0]), (int) Math.round(q[1]));
		}
		return p;
	}
}
