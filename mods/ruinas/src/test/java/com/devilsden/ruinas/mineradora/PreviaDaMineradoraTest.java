package com.devilsden.ruinas.mineradora;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.LugarDoCaminhao;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.BlocoDeCorreia;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Chao;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Monte;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A PRÉVIA DA MINERADORA (a decoração parte 3, a frente 1M, 18/10/2026), sem o jogo, para o agente conferir a forma: (1) DE CIMA, cada coluna
 * pela cor do que ela é (o pátio, a pista, o estacionamento, o deck, as pilhas pelo material, a cava sombreada pela altura, a rampa, a face com
 * o minério, as leiras, os matacões), com as obras, as correias e os caminhões por cima; e (2) EM PERSPECTIVA (de 3/4, da portaria), as colunas
 * como caixas da altura do chão, com as obras, as correias e os cavaletes. A pequena e a grande. Quem aprova é a foto no jogo. Os PNG vão para
 * DEVILSDEN_PREVIAS (ou java.io.tmpdir/devilsden-previas-mina).
 */
class PreviaDaMineradoraTest {
	static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-mina");
		Files.createDirectories(p);
		return p;
	}

	static int cor(PlantaDaMineradora p, Povoados povo, Chao c, int x, int z, int y) {
		int base = switch (c) {
			case PATIO, CERCA -> 0xA49A86;
			case PISTA, ACESSO -> 0x3C3C40;
			case ESTACIONAMENTO -> 0x8E8676;
			case ESTRADA, RAMPA, RAMPA_DO_DECK -> 0x8C847A;
			case DECK -> 0xB8B4AC;
			case TALUDE -> 0x7C8460;
			case MISTURA -> 0x6E7A54;
			case BANCADA -> 0x9A968E;
			case CAVA -> 0x8E8C88;
			case PILHA -> {
				Object[] pl = p.topoDaPilha(x, z);
				Monte m = pl == null ? Monte.BRITA : (Monte) pl[0];
				yield switch (m) {
					case BRITA -> 0x7E7A74;
					case PO_DE_PEDRA -> 0xC8BCA4;
					case RACHAO -> 0x6A6A68;
					case MINERIO -> 0x9A6040;
				};
			}
			default -> 0x4A5A36;
		};
		if (p.desabado(x, z)) {
			base = 0x6E5A48;
		}
		if (p.bacia(x, z)) {
			base = 0x5A524A;
		}
		int[] f = p.face(x, z);
		if (f != null) {
			base = p.minerioNaFace(f[0], f[1]) ? 0xA05A30 : 0x5E5C58;
		}
		if (p.leira(x, z, povo) > 0) {
			base = 0x7A6650;
		}
		if (p.matacao(x, z, povo)) {
			base = 0x303030;
		}
		return base;
	}

	static int sombra(int cor, double f) {
		int r = (int) Math.max(0, Math.min(255, (cor >> 16 & 255) * f));
		int g = (int) Math.max(0, Math.min(255, (cor >> 8 & 255) * f));
		int b = (int) Math.max(0, Math.min(255, (cor & 255) * f));
		return r << 16 | g << 8 | b;
	}

	@Test
	void desenharDeCimaEEmPerspectiva() throws IOException {
		MineradorasTest.Mundo w = MineradorasTest.mundo(MineradorasTest.SAIS[0]);
		List<PlantaDaMineradora> plantas = w.plantas();
		assertTrue(!plantas.isEmpty());
		Povoados povo = w.rodovias.povoados();
		PlantaDaMineradora pequena = null;
		PlantaDaMineradora grande = null;
		// o arranjo (o conserto da onda 1, 25/10/2026): também a primeira pequena e a primeira grande com a cava girada
		PlantaDaMineradora pequenaGirada = null;
		PlantaDaMineradora grandeGirada = null;
		for (PlantaDaMineradora p : plantas) {
			if (p.sitio().grande() && grande == null) {
				grande = p;
			} else if (!p.sitio().grande() && pequena == null) {
				pequena = p;
			}
			if (p.girada() && p.sitio().grande() && grandeGirada == null) {
				grandeGirada = p;
			} else if (p.girada() && !p.sitio().grande() && pequenaGirada == null) {
				pequenaGirada = p;
			}
		}
		int feitas = 0;
		PlantaDaMineradora[] desenhar = {pequena, grande, pequenaGirada, grandeGirada};
		String[] nomes = {"pequena", "grande", "pequena_girada", "grande_girada"};
		for (int i = 0; i < desenhar.length; i++) {
			PlantaDaMineradora p = desenhar[i];
			if (p == null) {
				continue;
			}
			String nome = nomes[i];
			int[] a = p.alcance();
			int[] n = {p.sitio().x0() - 20, p.sitio().z0() - 20, p.sitio().x1() + 20, p.sitio().z1() + 20};
			int k = 3;
			int lx = n[2] - n[0] + 1;
			int lz = n[3] - n[1] + 1;
			BufferedImage img = new BufferedImage(lx * k, lz * k, BufferedImage.TYPE_INT_RGB);
			int h = p.altura();
			for (int x = n[0]; x <= n[2]; x++) {
				for (int z = n[1]; z <= n[3]; z++) {
					int natural = RelevoDeMentira.chao(x, z);
					Chao c = p.chao(x, z);
					int y = p.alvo(x, z, natural);
					int base = c == Chao.FORA ? 0x4A5A36 : cor(p, povo, c, x, z, y);
					int corFinal = sombra(base, 0.8 + 0.025 * (y - h));
					pintar(img, x - n[0], z - n[1], k, corFinal);
				}
			}
			for (Colocada c : p.obras()) {
				int[] r = c.retangulo();
				for (int x = r[0]; x <= r[2]; x++) {
					for (int z = r[1]; z <= r[3]; z++) {
						int[] uv = c.local(x, z);
						short[] col = c.obra().coluna(uv[0], uv[1]);
						if (col != null && col.length > 2) {
							pintar(img, x - n[0], z - n[1], k, 0xD8D0C0);
						}
					}
				}
			}
			for (BlocoDeCorreia b : p.correias()) {
				pintar(img, b.x() - n[0], b.z() - n[1], k, b.estado() == TrechoDeCorreia.Estado.ESQUELETO ? 0x50786A : 0x1A1A1C);
			}
			for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
				double rad = Math.toRadians(l.rumo());
				double fx = -Math.sin(rad);
				double fz = Math.cos(rad);
				for (double s = -5; s <= 5; s += 0.5) {
					for (double t = -2.5; t <= 2.5; t += 0.5) {
						pintar(img, (int) Math.floor(l.x() + fx * s - fz * t) - n[0], (int) Math.floor(l.z() + fz * s + fx * t) - n[1], k,
								l.cena() == MineradorasDoMundo.Cena.TOMBADO ? 0xC04020 : 0xE0B020);
					}
				}
			}
			File f = pasta().resolve("mina_cima_" + nome + ".png").toFile();
			ImageIO.write(img, "png", f);
			File iso = pasta().resolve("mina_3_4_" + nome + ".png").toFile();
			ImageIO.write(perspectiva(p, povo), "png", iso);
			System.out.println("[previa] " + f + " e " + iso + ": " + p + " (o alcance " + java.util.Arrays.toString(a) + ")");
			feitas++;
		}
		assertTrue(feitas > 0);
	}

	private static void pintar(BufferedImage img, int px, int pz, int k, int cor) {
		for (int i = 0; i < k; i++) {
			for (int j = 0; j < k; j++) {
				int x = px * k + i;
				int y = pz * k + j;
				if (x >= 0 && y >= 0 && x < img.getWidth() && y < img.getHeight()) {
					img.setRGB(x, y, cor);
				}
			}
		}
	}

	/** A perspectiva de 3/4 do núcleo, vista da portaria: as colunas como caixas, de trás para a frente; as obras, as correias e os cavaletes. */
	static BufferedImage perspectiva(PlantaDaMineradora p, Povoados povo) {
		Mineradoras.Sitio s = p.sitio();
		int m = 6;
		int w = s.largura() + 2 * m;
		int d = s.fundo() + 2 * m;
		int k = 3;
		int alto = 60;
		BufferedImage img = new BufferedImage((w + d) * k + 40, (w + d) * k / 2 + alto * k + 40, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new Color(0xD6CDBE));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		double ox = d * k + 20;
		double oy = alto * k + 20;
		int h = p.altura();
		Map<Long, int[]> extra = new HashMap<>();
		for (Colocada c : p.obras()) {
			int[] r = c.retangulo();
			for (int x = r[0]; x <= r[2]; x++) {
				for (int z = r[1]; z <= r[3]; z++) {
					int[] uv = c.local(x, z);
					short[] col = c.obra().coluna(uv[0], uv[1]);
					int topo = -1;
					for (int i = 0; col != null && i < col.length; i += 2) {
						Material mat = Obra.material(col[i + 1]);
						if (mat.solido()) {
							topo = Math.max(topo, c.y0() + col[i]);
						}
					}
					if (topo >= 0) {
						extra.put(chave(x, z), new int[] {topo, 0xD8D0C0});
					}
				}
			}
		}
		for (BlocoDeCorreia b : p.correias()) {
			int[] e = extra.get(chave(b.x(), b.z()));
			if (e == null || e[0] < b.y()) {
				extra.put(chave(b.x(), b.z()), new int[] {b.y(), 0x26262A});
			}
		}
		for (PlantaDaMineradora.Cavalete cv : p.cavaletes()) {
			extra.putIfAbsent(chave(cv.x(), cv.z()), new int[] {cv.y1(), 0x5A6A60});
		}
		for (int v = d - 1 - m; v >= -m; v--) {
			int vv = d - 1 - m - v;
			for (int u = -m; u <= w - 1 - m; u++) {
				int[] c = p.mundoLocal(u, v);
				int natural = RelevoDeMentira.chao(c[0], c[1]);
				Chao ch = p.chao(c[0], c[1]);
				int y = p.alvo(c[0], c[1], natural);
				int cor = ch == Chao.FORA ? 0x4A5A36 : cor(p, povo, ch, c[0], c[1], y);
				coluna(g, ox, oy, k, u + m, vv, y - h, cor);
				int[] e = extra.get(chave(c[0], c[1]));
				if (e != null) {
					coluna(g, ox, oy, k, u + m, vv, e[0] - h, e[1]);
				}
			}
		}
		return img;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	private static void coluna(Graphics2D g, double ox, double oy, int k, int u, int v, int y, int cor) {
		double[] a = tela(ox, oy, k, u, y, v);
		double[] b = tela(ox, oy, k, u + 1, y, v);
		double[] c = tela(ox, oy, k, u + 1, y, v + 1);
		double[] dd = tela(ox, oy, k, u, y, v + 1);
		double[] e = tela(ox, oy, k, u, -40, v);
		double[] f = tela(ox, oy, k, u + 1, -40, v);
		double[] gg = tela(ox, oy, k, u, -40, v + 1);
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
