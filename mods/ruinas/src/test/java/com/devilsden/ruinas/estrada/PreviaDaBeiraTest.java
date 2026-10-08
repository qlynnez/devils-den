package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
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

import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Caixa;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Peca;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Variante;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Coluna;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Estado;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Faixa;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;

/**
 * A PRÉVIA DA BEIRA DA VIA (08/10/2026, o pendente das fotos finais do teste_m4n), sem jogo: o plano de uma rampa (a reta no
 * chão subindo 1 bloco a cada 40, a diagonal no chão subindo 1 a cada 45 na diagonal do mundo), com a beira de antes (as camadas
 * de 2 em 2 px) e a de agora (o lastro e o cascalho inclinados).
 * - De cima: o topo visível de cada ponto (a laje, os dormentes e os trilhos dos donos; a beira; o talude), com as texturas de
 *   verdade e um sombreado de relevo com a luz rasante ao longo da via: o degrau de 2 px vira uma linha escura atravessando a
 *   beira (as marcas das fotos tr_so_lastro.png e tr_rampa.png); o liso, nenhuma.
 * - De lado: o perfil do topo ao longo da reta em cada faixa (a laje no eixo, a vizinha da coroa, o ombro, a berma), de trás
 *   para a frente, a altura exagerada 6 vezes.
 * Não é o jogo (sem a luz do jogo nem as faces de lado de cada coluna): quem aprova é a foto no jogo. Os PNG vão para a pasta
 * da variável DEVILSDEN_PREVIAS, ou para java.io.tmpdir/devilsden-previas-trilho.
 */
class PreviaDaBeiraTest {
	private static final Path TEXTURAS = Path.of("src", "main", "resources", "assets", "devilsden_ruinas", "textures", "block");
	private static final Path CHAO = Path.of("..", "terra", "src", "main", "resources", "assets", "devilsden_terra", "textures", "block",
			"areia_queimada.png");
	private static final Map<String, BufferedImage> CACHE = new HashMap<>();

	private static BufferedImage textura(String nome) {
		return CACHE.computeIfAbsent(nome, n -> {
			try {
				return ImageIO.read(n.equals("chao") ? CHAO.toFile() : TEXTURAS.resolve(n + ".png").toFile());
			} catch (IOException e) {
				throw new IllegalStateException(n, e);
			}
		});
	}

	private static Path destino() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-trilho");
		Files.createDirectories(p);
		return p;
	}

	private static void salvar(BufferedImage img, String nome) throws IOException {
		File f = destino().resolve(nome).toFile();
		ImageIO.write(img, "png", f);
		System.out.println("[medida] prévia: " + f.getAbsolutePath() + " (" + img.getWidth() + " x " + img.getHeight() + ")");
	}

	/** As colunas do plano num retângulo de chunks, num jeito (a beira lisa ou a de antes). */
	private static Map<Long, Coluna> colunas(FerroviaNoChao f, int x0, int z0, int x1, int z1, boolean beiraLisa) {
		Map<Long, Coluna> m = new HashMap<>();
		for (int cx = Math.floorDiv(x0, 16) - 1; cx <= Math.floorDiv(x1, 16) + 1; cx++) {
			for (int cz = Math.floorDiv(z0, 16) - 1; cz <= Math.floorDiv(z1, 16) + 1; cz++) {
				for (Coluna c : PlanoDaFerrovia.doChunk(f, cx * 16, cz * 16, null, true, beiraLisa).colunas()) {
					m.put(Desenho.chave(c.x(), c.z()), c);
				}
			}
		}
		return m;
	}

	/** Um ponto do topo: a altura (px absolutos) e a cor da textura ali. */
	private record Ponto(double h, int cor) {
	}

	private static final Map<String, List<Caixa>> CAIXAS = new HashMap<>();

	private static List<Caixa> caixas(Coluna d) {
		return CAIXAS.computeIfAbsent(d.forma() + " " + d.nivel() + " " + d.rampa() + " " + d.estado(), k -> d.estado() == Estado.SO_LASTRO
				? GeometriaDoTrilho.soOLastro(d.forma(), d.nivel(), d.rampa())
				: GeometriaDoTrilho.doDono(d.forma(), d.nivel(), d.rampa(), d.estado() != Estado.SO_DORMENTES, Variante.NORMAL));
	}

	/** O topo visível no ponto (x, z) do mundo: o mais alto das caixas dos donos perto que cobrem o ponto, ou o da coluna. */
	private static Ponto topo(Map<Long, Coluna> m, Greide g, double x, double z) {
		int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
		double melhor = -Double.MAX_VALUE;
		int cor = 0;
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				Coluna d = m.get(Desenho.chave(bx + dx, bz + dz));
				if (d == null || !d.desenha() || d.estado() == Estado.PARA_CHOQUE) {
					continue;
				}
				double lx = 16 * (x - d.x()), lz = 16 * (z - d.z());
				for (Caixa k : caixas(d)) {
					double ao = (lx - k.cx()) * k.ux() + (lz - k.cz()) * k.uz(), lado = -(lx - k.cx()) * k.uz() + (lz - k.cz()) * k.ux();
					if (Math.abs(ao) > k.comprimento() / 2 || Math.abs(lado) > k.largura() / 2) {
						continue;
					}
					double h = 16 * d.y() + k.topoEm(lx, lz);
					if (h > melhor) {
						melhor = h;
						String t = k.peca() == Peca.LAJE ? "lastro" : k.peca() == Peca.TRILHO ? "trilho" : "dormente_madeira";
						BufferedImage img = textura(t);
						int u = (int) Math.floorMod((long) Math.floor(ao + k.comprimento() / 2), 16L), v = (int) Math.floorMod((long) Math.floor(lado + 8), 16L);
						cor = k.peca() == Peca.LAJE ? img.getRGB(Math.floorMod((int) Math.floor(lx), 16), Math.floorMod((int) Math.floor(lz), 16))
								: img.getRGB(u, k.peca() == Peca.TRILHO ? 0 : Math.min(3, v % 4));
					}
				}
			}
		}
		Coluna c = m.get(Desenho.chave(bx, bz));
		double h;
		String t;
		if (c == null) {
			h = 16 * (g.chaoEm(bx, bz) + 1);
			t = "chao";
		} else if (c.desenha()) {
			h = 16 * c.y();
			t = "lastro";
		} else if (c.faixa() == Faixa.TALUDE) {
			h = 16 * (Math.floorDiv(c.topo() - 1, 16) + 1);
			t = "chao";
		} else {
			h = c.topoEm(x, z);
			t = c.faixa() == Faixa.BERMA ? "cascalho" : "lastro";
		}
		if (h >= melhor) {
			melhor = h;
			cor = textura(t).getRGB(Math.floorMod((int) Math.floor(16 * x), 16), Math.floorMod((int) Math.floor(16 * z), 16));
		}
		return new Ponto(melhor, cor);
	}

	/**
	 * A vista de cima de um retângulo (blocos), 'escala' px de imagem por px do jogo: a cor da textura vezes o relevo (a luz
	 * rasante vinda de (lx, lz), a subida em px por px) e, onde o topo salta 1 px ou mais de uma amostra à vizinha (a face de
	 * lado de um degrau, que o jogo pinta mais escura), uma linha escura.
	 */
	private static BufferedImage deCima(Map<Long, Coluna> m, Greide g, int x0, int z0, int x1, int z1, int escala, double lx, double lz) {
		int w = (x1 - x0) * 16, hh = (z1 - z0) * 16;
		double[][] h = new double[w + 1][hh + 1];
		int[][] cor = new int[w + 1][hh + 1];
		for (int i = 0; i <= w; i++) {
			for (int j = 0; j <= hh; j++) {
				Ponto p = topo(m, g, x0 + (i + 0.5) / 16, z0 + (j + 0.5) / 16);
				h[i][j] = p.h();
				cor[i][j] = p.cor();
			}
		}
		BufferedImage img = new BufferedImage(w * escala, hh * escala, BufferedImage.TYPE_INT_RGB);
		for (int i = 0; i < w; i++) {
			for (int j = 0; j < hh; j++) {
				double gx = h[i + 1][j] - h[i][j], gz = h[i][j + 1] - h[i][j];
				double luz = Math.max(0.3, Math.min(1.2, 0.95 - 0.35 * (gx * lx + gz * lz)));
				if (Math.abs(gx) >= 0.99 || Math.abs(gz) >= 0.99) {
					luz = 0.35;
				}
				int c = cor[i][j];
				int r = (int) Math.min(255, (c >> 16 & 255) * luz), gg = (int) Math.min(255, (c >> 8 & 255) * luz), b = (int) Math.min(255, (c & 255) * luz);
				int rgb = r << 16 | gg << 8 | b;
				for (int a = 0; a < escala; a++) {
					for (int e = 0; e < escala; e++) {
						img.setRGB(i * escala + a, j * escala + e, rgb);
					}
				}
			}
		}
		return img;
	}

	/** Duas imagens uma em cima da outra, com o título de cada uma. */
	private static BufferedImage juntar(String a, BufferedImage ia, String b, BufferedImage ib) {
		int titulo = 22;
		BufferedImage img = new BufferedImage(Math.max(ia.getWidth(), ib.getWidth()), ia.getHeight() + ib.getHeight() + 2 * titulo, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setColor(new Color(230, 222, 205));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.setColor(Color.BLACK);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
		g.drawString(a, 6, 16);
		g.drawImage(ia, 0, titulo, null);
		g.drawString(b, 6, ia.getHeight() + titulo + 16);
		g.drawImage(ib, 0, ia.getHeight() + 2 * titulo, null);
		g.dispose();
		return img;
	}

	/** A reta no chão que sobe 1 bloco a cada 40 (a rampa de 1 em 40 da linha: o degrau de 2 px das camadas a cada 5 blocos). */
	private static Object[] reta() {
		Greide g = new Greide((x, z) -> 64 + Math.floorDiv(x, 40));
		Trilho t = PerfilDoTrilhoTest.reta(g.chaoEm(0, 0) + 1, g.chaoEm(6000, 0) + 1);
		return new Object[] {g, PlanoDaFerroviaTest.noChao(g, List.of(t), List.of()), t};
	}

	/** O eixo (z) da reta: a coluna do dono em x. */
	private static int eixoEmZ(Map<Long, Coluna> m, int x) {
		for (int z = -8; z <= 8; z++) {
			Coluna c = m.get(Desenho.chave(x, z));
			if (c != null && c.desenha()) {
				return z;
			}
		}
		throw new AssertionError("sem o dono em x = " + x);
	}

	@Test
	void aBeiraVistaDeCima() throws IOException {
		// a reta: 28 blocos ao longo, 9 de través
		Object[] r = reta();
		Greide g = (Greide) r[0];
		FerroviaNoChao f = (FerroviaNoChao) r[1];
		int x0 = 1000, x1 = 1018;
		Map<Long, Coluna> agora = colunas(f, x0, -10, x1, 10, true), antes = colunas(f, x0, -10, x1, 10, false);
		int z = eixoEmZ(agora, 1010);
		BufferedImage ia = deCima(antes, g, x0, z - 4, x1, z + 5, 3, 1, 0), ib = deCima(agora, g, x0, z - 4, x1, z + 5, 3, 1, 0);
		salvar(juntar("antes: a beira em camadas de 2 px (a reta, 1 em 40)", ia, "agora: o lastro e o cascalho inclinados", ib), "previa_beira_de_cima.png");

		// a diagonal no chão que sobe na diagonal do mundo
		Greide.Chao chao = (x, zz) -> 64 + Math.floorDiv(x + zz, 45);
		Greide g2 = new Greide(chao);
		Trilho d = PerfilDoTrilhoTest.trilho(931, Papel.LINHA, null, 0, g2.chaoEm(0, 0) + 1, g2.chaoEm(3000, 3000) + 1, null, 0, 0, 3000, 3000);
		FerroviaNoChao f2 = PlanoDaFerroviaTest.noChao(g2, List.of(d), List.of());
		Map<Long, Coluna> agora2 = colunas(f2, 1000, 1000, 1024, 1024, true), antes2 = colunas(f2, 1000, 1000, 1024, 1024, false);
		BufferedImage da = deCima(antes2, g2, 1000, 1000, 1020, 1020, 2, 0.7, 0.7), db = deCima(agora2, g2, 1000, 1000, 1020, 1020, 2, 0.7, 0.7);
		salvar(juntar("antes: a diagonal em camadas", da, "agora: a diagonal inclinada", db), "previa_beira_diagonal_de_cima.png");
		assertTrue(Files.exists(destino().resolve("previa_beira_de_cima.png")));
	}

	/**
	 * A RETA VISTA DE LADO: o perfil do topo de cada faixa ao longo de 40 blocos da rampa (no meio de cada coluna), de trás (a
	 * laje no eixo) para a frente (a berma), cada faixa pintada da cor da textura até embaixo; a altura exagerada 6 vezes, as
	 * divisas dos blocos em linhas finas. Em cima a beira de antes (o serrilhado de 2 px), embaixo a de agora.
	 */
	@Test
	void aBeiraVistaDeLado() throws IOException {
		Object[] r = reta();
		Greide g = (Greide) r[0];
		FerroviaNoChao f = (FerroviaNoChao) r[1];
		int x0 = 1000, n = 40;
		Map<Long, Coluna> agora = colunas(f, x0, -10, x0 + n, 10, true), antes = colunas(f, x0, -10, x0 + n, 10, false);
		int z = eixoEmZ(agora, x0 + 5);
		double escala = 3, alto = 6;
		int largura = (int) (n * 16 * escala) + 40, faixa = 300;
		BufferedImage img = new BufferedImage(largura, 2 * faixa, BufferedImage.TYPE_INT_RGB);
		Graphics2D gr = img.createGraphics();
		gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		gr.setColor(new Color(214, 206, 190));
		gr.fillRect(0, 0, img.getWidth(), img.getHeight());
		Color[] cores = {new Color(178, 172, 162), new Color(150, 144, 135), new Color(112, 107, 100), new Color(132, 104, 76)};
		String[] nomes = {"a laje do dono", "a vizinha da coroa (debaixo da laje, na reta)", "o ombro", "a berma"};
		double base = Double.MAX_VALUE;
		for (int k = 0; k <= 16 * n; k++) {
			base = Math.min(base, topo(agora, g, x0 + k / 16.0, z - 3 + 0.5).h());
		}
		base -= 6;
		for (int linha = 0; linha < 2; linha++) {
			Map<Long, Coluna> m = linha == 0 ? antes : agora;
			int y0 = linha * faixa + faixa - 20;
			final double b = base;
			java.util.function.DoubleUnaryOperator px = x -> 20 + (x - x0) * 16 * escala;
			java.util.function.DoubleUnaryOperator py = h -> y0 - (h - b) * escala * alto / 16 * 4;
			for (int d = 0; d <= 3; d++) {
				Path2D.Double p = new Path2D.Double();
				p.moveTo(px.applyAsDouble(x0), y0 + 20);
				for (int k = 0; k <= 16 * n; k++) {
					double x = x0 + (k + 0.5) / 16.0;
					// a coluna do lado de cá (z menor) da faixa d, no meio dela
					p.lineTo(px.applyAsDouble(x), py.applyAsDouble(topo(m, g, x, z - d + 0.5).h()));
				}
				p.lineTo(px.applyAsDouble(x0 + n), y0 + 20);
				p.closePath();
				gr.setColor(cores[d]);
				gr.fill(p);
				gr.setColor(new Color(20, 15, 10, 120));
				gr.setStroke(new BasicStroke(1));
				gr.draw(p);
			}
			gr.setColor(new Color(0, 0, 0, 40));
			for (int x = 0; x <= n; x++) {
				gr.drawLine((int) px.applyAsDouble(x0 + x), linha * faixa, (int) px.applyAsDouble(x0 + x), linha * faixa + faixa);
			}
			gr.setColor(Color.BLACK);
			gr.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
			gr.drawString(linha == 0 ? "antes: as camadas de 2 em 2 px fora do dono" : "agora: o lastro e o cascalho inclinados (a altura exagerada 6 vezes)", 8,
					linha * faixa + 18);
			for (int d = 0; d < 4; d++) {
				gr.setColor(cores[d]);
				gr.fillRect(8, linha * faixa + 28 + 16 * d, 12, 12);
				gr.setColor(Color.BLACK);
				gr.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
				gr.drawString(nomes[d], 26, linha * faixa + 39 + 16 * d);
			}
		}
		gr.dispose();
		salvar(img, "previa_beira_de_lado.png");
	}

	private static Color media(String textura) {
		BufferedImage t = textura(textura);
		long r = 0, g = 0, b = 0;
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				int c = t.getRGB(x, y);
				r += c >> 16 & 255;
				g += c >> 8 & 255;
				b += c & 255;
			}
		}
		return new Color((int) (r / 256), (int) (g / 256), (int) (b / 256));
	}

}
