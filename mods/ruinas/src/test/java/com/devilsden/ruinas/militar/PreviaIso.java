package com.devilsden.ruinas.militar;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;

/**
 * A PRÉVIA EM PERSPECTIVA (isométrica) de um pedaço de uma Obra, sem o jogo (17/10/2026; para o agente conferir a forma do acampamento,
 * do hangar e da torre: quem aprova é a foto no jogo). Cada célula é uma caixa do tamanho aproximado do bloco (a lona em RAMPA é a cunha
 * que sobe para o rumo dela; a vara, o pau fino; o catre, a mesa, a caixa, os galões e o lixo, as caixas baixas), as faces de cima,
 * de +u e de +v sombreadas; os veículos pedidos, como caixas de cor (o verde-oliva dos militares). Pintado de trás para a frente.
 */
final class PreviaIso {
	/** Uma caixa extra (um veículo): o canto (u0, v0), o tamanho, a altura e a cor. */
	record Caixa(double u0, double v0, double du, double dv, double h, int cor) {
	}

	private record Peca(double u, double y, double v, Runnable pintar) {
	}

	private PreviaIso() {
	}

	/** A prévia do retângulo [u0, u1] × [v0, v1] da obra, k px por meio bloco, com as caixas dos veículos. */
	static BufferedImage desenhar(Obra.Pronta o, int u0, int v0, int u1, int v1, int k, List<Caixa> caixas) {
		int nu = u1 - u0 + 1;
		int nv = v1 - v0 + 1;
		int alto = Math.max(4, o.la());
		int w = (nu + nv) * k + 4 * k;
		int h = (nu + nv) * k / 2 + alto * k + 6 * k;
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(new Color(0x40, 0x3A, 0x30));
		g.fillRect(0, 0, w, h);
		double ox = nv * k + 2 * k;
		double oy = alto * k + 3 * k;
		List<Peca> pecas = new ArrayList<>();
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				// o chão
				int uu = u - u0;
				int vv = v - v0;
				short[] col = o.coluna(u, v);
				int corDoChao = 0x7A6E58;
				if (col != null) {
					for (int i = 0; i < col.length; i += 2) {
						if (col[i] == 0) {
							corDoChao = PreviaDaBaseTest.corDe(Obra.material(col[i + 1]), Obra.extra(col[i + 1]));
						}
					}
				}
				int cc = corDoChao;
				pecas.add(new Peca(uu, -1, vv, () -> caixa(g, ox, oy, k, uu, 0, vv, 1, 1, 0.0, cc, -1)));
				if (col == null) {
					continue;
				}
				for (int i = 0; i < col.length; i += 2) {
					int y = col[i];
					if (y == 0) {
						continue;
					}
					Material m = Obra.material(col[i + 1]);
					if (!m.solido()) {
						continue;
					}
					int dir = Obra.dir(col[i + 1]);
					int extra = Obra.extra(col[i + 1]);
					int cor = PreviaDaBaseTest.corDe(m, extra);
					// a célula y fica de y − 1 a y acima do topo do chão (a camada y = 0 é o chão)
					pecas.add(new Peca(uu, y, vv, () -> bloco(g, ox, oy, k, uu, y - 1, vv, m, dir, extra, cor)));
				}
			}
		}
		for (Caixa c : caixas) {
			double cu = c.u0() - u0;
			double cv = c.v0() - v0;
			pecas.add(new Peca(cu + c.du() / 2, 1, cv + c.dv() / 2, () -> caixa(g, ox, oy, k, cu, 0, cv, c.du(), c.dv(), c.h(), c.cor(), -1)));
		}
		pecas.sort(Comparator.comparingDouble((Peca p) -> p.u() + p.v()).thenComparingDouble(Peca::y));
		for (Peca p : pecas) {
			p.pintar().run();
		}
		g.dispose();
		return img;
	}

	private static double[] tela(double ox, double oy, int k, double u, double y, double v) {
		return new double[] {ox + (u - v) * k, oy + (u + v) * k / 2.0 - y * k};
	}

	private static void poligono(Graphics2D g, int cor, double f, double[]... pts) {
		int[] xs = new int[pts.length];
		int[] ys = new int[pts.length];
		for (int i = 0; i < pts.length; i++) {
			xs[i] = (int) Math.round(pts[i][0]);
			ys[i] = (int) Math.round(pts[i][1]);
		}
		g.setColor(new Color(PreviaDaBaseTest.escurecer(cor, f)));
		g.fillPolygon(xs, ys, pts.length);
		g.setColor(new Color(PreviaDaBaseTest.escurecer(cor, f * 0.75)));
		g.drawPolygon(xs, ys, pts.length);
	}

	/** A caixa de (u, y, v) com o tamanho (du, dv, h); 'sobe' é o rumo para onde a cunha sobe (−1: a caixa reta). */
	private static void caixa(Graphics2D g, double ox, double oy, int k, double u, double y, double v, double du, double dv, double h, int cor, int sobe) {
		double[] hs = {h, h, h, h};
		if (sobe >= 0) {
			// os cantos (u0v0, u1v0, u1v1, u0v1): o lado alto na altura h, o baixo no chão da célula
			hs = switch (sobe) {
				case 0 -> new double[] {h, h, 0, 0};
				case 1 -> new double[] {0, h, h, 0};
				case 2 -> new double[] {0, 0, h, h};
				default -> new double[] {h, 0, 0, h};
			};
		}
		double[] a = tela(ox, oy, k, u, y + hs[0], v);
		double[] b = tela(ox, oy, k, u + du, y + hs[1], v);
		double[] c = tela(ox, oy, k, u + du, y + hs[2], v + dv);
		double[] d = tela(ox, oy, k, u, y + hs[3], v + dv);
		double[] b0 = tela(ox, oy, k, u + du, y, v);
		double[] c0 = tela(ox, oy, k, u + du, y, v + dv);
		double[] d0 = tela(ox, oy, k, u, y, v + dv);
		if (hs[1] > 0 || hs[2] > 0) {
			poligono(g, cor, 0.72, b0, c0, c, b);
		}
		if (hs[2] > 0 || hs[3] > 0) {
			poligono(g, cor, 0.86, d0, c0, c, d);
		}
		poligono(g, cor, 1.0, a, b, c, d);
	}

	private static void bloco(Graphics2D g, double ox, double oy, int k, int u, int y, int v, Material m, int dir, int extra, int cor) {
		switch (m) {
			case LONA -> {
				int forma = (extra >> 1) & 3;
				if (forma == 2) {
					// a parede de lona: o pano fino de pé, ao longo de u (rumo 0/2) ou de v
					if ((dir & 1) == 0) {
						caixa(g, ox, oy, k, u, y, v + 0.45, 1, 0.1, 1, cor, -1);
					} else {
						caixa(g, ox, oy, k, u + 0.45, y, v, 0.1, 1, 1, cor, -1);
					}
				} else {
					caixa(g, ox, oy, k, u, y, v, 1, 1, 1, forma == 1 ? PreviaDaBaseTest.escurecer(cor, 0.8) : cor, dir);
				}
			}
			case VARA -> caixa(g, ox, oy, k, u + 0.4, y, v + 0.4, 0.2, 0.2, 1, cor, -1);
			case CATRE -> caixa(g, ox, oy, k, u + 0.1, y, v + 0.1, 0.8, 0.8, 0.4, cor, -1);
			case MESA_DOBRAVEL -> caixa(g, ox, oy, k, u, y, v + 0.1, 1, 0.8, 0.85, cor, -1);
			case CAIXA_MILITAR -> caixa(g, ox, oy, k, u + 0.05, y, v + 0.15, 0.9, 0.7, 0.55, cor, -1);
			case GALOES -> caixa(g, ox, oy, k, u + 0.15, y, v + 0.2, 0.7, 0.6, 0.65, cor, -1);
			case LIXO_DE_ACAMPAMENTO -> caixa(g, ox, oy, k, u + 0.1, y, v + 0.1, 0.8, 0.8, 0.12, cor, -1);
			case VARAL -> {
				if ((dir & 1) == 0) {
					caixa(g, ox, oy, k, u, y + 0.8, v + 0.47, 1, 0.06, 0.06, cor, -1);
					caixa(g, ox, oy, k, u + 0.15, y + 0.4, v + 0.48, 0.3, 0.04, 0.4, 0x6A7046, -1);
				} else {
					caixa(g, ox, oy, k, u + 0.47, y + 0.8, v, 0.06, 1, 0.06, cor, -1);
					caixa(g, ox, oy, k, u + 0.48, y + 0.4, v + 0.15, 0.04, 0.3, 0.4, 0x6A7046, -1);
				}
			}
			case ALAMBRADO, CONCERTINA, GRADE, VIDRO, VIDRO_QUEBRADO, PORTAO -> caixa(g, ox, oy, k, u + 0.45, y, v + 0.45, 0.1, 0.1, 1, cor, -1);
			case TUBO, ESCADA_DE_MAO -> caixa(g, ox, oy, k, u + 0.35, y, v + 0.35, 0.3, 0.3, 1, cor, -1);
			default -> caixa(g, ox, oy, k, u, y, v, 1, 1, 1, cor, -1);
		}
	}
}
