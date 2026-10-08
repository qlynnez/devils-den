package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Caixa;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Lado;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Peca;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Variante;
import com.devilsden.ruinas.estrada.ModelosDoTrilho.Chave;
import com.devilsden.ruinas.estrada.ModelosDoTrilho.Peso;
import com.devilsden.ruinas.estrada.VitrineDoTrilho.Dono;

/**
 * A PRÉVIA vista de cima da ferrovia (M4A1a), para o agente conferir a geometria antes da foto do jogo: as caixas de
 * GeometriaDoTrilho com as texturas de verdade do mod (a face de cima, pela UV de cada peça), sobre o lastro e o
 * cascalho das colunas vizinhas. Não é o jogo (sem luz, sem as faces de lado): o dono aprova pela foto dentro dele.
 * Os PNG vão para a pasta da variável DEVILSDEN_PREVIAS, ou para java.io.tmpdir/devilsden-previas-trilho.
 */
class PreviaDoTrilhoTest {
	private static final Path TEXTURAS = Path.of("src", "main", "resources", "assets", "devilsden_ruinas", "textures", "block");
	private static final Path CHAO = Path.of("..", "terra", "src", "main", "resources", "assets", "devilsden_terra", "textures", "block",
			"areia_queimada.png");
	private static final Map<String, BufferedImage> CACHE = new HashMap<>();

	/** Um bloco desenhado: a coluna e a chave do modelo (na passagem, as vizinhas ganham o piso dela em vez do lastro). */
	private record Peca3(int x, int z, Chave chave) {
	}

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

	/** A variante que o jogo sortearia (pela posição): aqui, um sorteio fixo pela coluna, com os mesmos pesos. */
	private static Chave comVariante(Dono d, boolean madeira) {
		List<Peso> v = ModelosDoTrilho.variantes(d.forma(), 2, 0, true, madeira);
		int total = v.stream().mapToInt(Peso::peso).sum();
		long h = (d.x() * 3129871L) ^ (d.z() * 116129781L);
		h = h * h * 42317861L + h * 11L;
		int r = (int) Math.floorMod(h >> 16, (long) total);
		for (Peso p : v) {
			r -= p.peso();
			if (r < 0) {
				return p.chave();
			}
		}
		return v.get(0).chave();
	}

	private static List<Peca3> donos(List<Dono> donos, boolean madeira) {
		List<Peca3> l = new ArrayList<>();
		for (Dono d : donos) {
			l.add(new Peca3(d.x(), d.z(), comVariante(d, madeira)));
		}
		return l;
	}

	/** Desenha as peças na janela [x0, x1) × [z0, z1) (blocos), 'escala' px de imagem por px do jogo. */
	private static BufferedImage desenhar(List<Peca3> pecas, int x0, int z0, int x1, int z1, double escala) {
		int w = (int) Math.round((x1 - x0) * 16 * escala), h = (int) Math.round((z1 - z0) * 16 * escala);
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		for (int x = x0; x < x1; x++) {
			for (int z = z0; z < z1; z++) {
				coluna(g, textura("chao"), x, z, x0, z0, escala, 1);
			}
		}
		// as vizinhas: a berma de cascalho (±3), o ombro (±2, 4 px abaixo: mais escuro) e a coroa (±1); na passagem, o piso
		Map<Long, Integer> pintadas = new HashMap<>();
		for (int raio = 3; raio >= 1; raio--) {
			for (Peca3 p : pecas) {
				boolean pista = p.chave().tipo() == ModelosDoTrilho.Tipo.PASSAGEM;
				if (p.chave().tipo() == ModelosDoTrilho.Tipo.TRILHO_SOLTO) {
					continue;
				}
				for (int dx = -raio; dx <= raio; dx++) {
					for (int dz = -raio; dz <= raio; dz++) {
						long k = ((long) (p.x() + dx) << 32) ^ ((p.z() + dz) & 0xFFFFFFFFL);
						if (pintadas.getOrDefault(k, 9) < raio) {
							continue;
						}
						pintadas.put(k, raio);
						String t = pista ? p.chave().texturas().get("piso") : raio == 3 ? "cascalho" : "lastro";
						coluna(g, textura(t), p.x() + dx, p.z() + dz, x0, z0, escala, pista ? 1 : raio == 2 ? 0.8 : 1);
					}
				}
			}
		}
		g.setColor(new Color(0, 0, 0, 40));
		for (int x = x0; x <= x1; x++) {
			g.drawLine((int) ((x - x0) * 16 * escala), 0, (int) ((x - x0) * 16 * escala), h);
		}
		for (int z = z0; z <= z1; z++) {
			g.drawLine(0, (int) ((z - z0) * 16 * escala), w, (int) ((z - z0) * 16 * escala));
		}
		// as caixas, da mais baixa para a mais alta (o topo de cada uma)
		List<Object[]> caixas = new ArrayList<>();
		for (Peca3 p : pecas) {
			for (Caixa c : p.chave().caixas()) {
				if (c.peca() != Peca.LASTRO && c.peca() != Peca.PISO) {
					caixas.add(new Object[] {p, c});
				}
			}
		}
		caixas.sort(Comparator.comparingDouble(o -> ((Caixa) o[1]).y0() + ((Caixa) o[1]).altura()));
		for (Object[] o : caixas) {
			Peca3 p = (Peca3) o[0];
			Caixa c = (Caixa) o[1];
			Caixa vista = c;
			if (p.chave().tipo() == ModelosDoTrilho.Tipo.TRILHO_SOLTO) {
				vista = giradaPeloRumo(c, p.chave().rumo());
			}
			face(g, textura(p.chave().texturas().get(ModelosDoTrilho.texturaDa(c.peca()))), vista, p.x(), p.z(), x0, z0, escala);
		}
		g.dispose();
		return img;
	}

	/** O trilho solto: o rumo vai no giro do modelo inteiro em volta do meio do bloco (a mesma conta do jogo). */
	private static Caixa giradaPeloRumo(Caixa c, int rumo) {
		double l = c.inclinacao() == 0 ? c.comprimento() : c.comprimento() * Math.cos(Math.toRadians(c.inclinacao()));
		double cx = c.inclinacao() == 0 ? c.cx() : c.cx() - c.comprimento() / 2 + l / 2;
		float a = GeometriaDoTrilho.rumoDoTrilhoSolto(rumo);
		double[] m = GeometriaDoTrilho.girarComoOJogo(cx, c.cz(), 8, 8, a);
		double[] u = GeometriaDoTrilho.girarComoOJogo(1, 0, 0, 0, a);
		return new Caixa(m[0], c.y0(), m[1], u[0], u[1], l, c.largura(), c.altura(), c.peca());
	}

	private static void coluna(Graphics2D g, BufferedImage t, int x, int z, int x0, int z0, double escala, double luz) {
		int px = (int) Math.round((x - x0) * 16 * escala), pz = (int) Math.round((z - z0) * 16 * escala);
		int lado = (int) Math.round(16 * escala);
		g.drawImage(t, px, pz, lado, lado, null);
		if (luz < 1) {
			g.setColor(new Color(0, 0, 0, (int) (255 * (1 - luz))));
			g.fillRect(px, pz, lado, lado);
		}
	}

	/** A face de cima da caixa, com a faixa de UV da textura esticada no retângulo girado, e um contorno de sombra. */
	private static void face(Graphics2D g, BufferedImage t, Caixa c, int bx, int bz, int x0, int z0, double escala) {
		float[] uv = GeometriaDoTrilho.uv(c, Lado.CIMA);
		if (uv == null) {
			return;
		}
		int u0 = (int) Math.floor(uv[0]), v0 = (int) Math.floor(uv[1]);
		int tw = Math.max(1, (int) Math.ceil(uv[2]) - u0), th = Math.max(1, (int) Math.ceil(uv[3]) - v0);
		BufferedImage sub = t.getSubimage(u0, v0, tw, th);
		double ux = c.ux(), uz = c.uz(), nx = -uz, nz = ux, l = c.comprimento(), w = c.largura();
		double cx = 16 * (bx - x0) + c.cx(), cz = 16 * (bz - z0) + c.cz();
		AffineTransform at = new AffineTransform(escala * l / tw * ux, escala * l / tw * uz, escala * w / th * nx, escala * w / th * nz,
				escala * (cx - l / 2 * ux - w / 2 * nx), escala * (cz - l / 2 * uz - w / 2 * nz));
		g.drawImage(sub, at, null);
		Path2D.Double contorno = new Path2D.Double();
		double[][] k = c.cantos();
		for (int i = 0; i < 4; i++) {
			double px = escala * (16 * (bx - x0) + k[i][0]), pz = escala * (16 * (bz - z0) + k[i][1]);
			if (i == 0) {
				contorno.moveTo(px, pz);
			} else {
				contorno.lineTo(px, pz);
			}
		}
		contorno.closePath();
		g.setComposite(AlphaComposite.SrcOver);
		g.setStroke(new BasicStroke((float) Math.max(1, escala * 0.35)));
		g.setColor(new Color(10, 8, 6, 110));
		g.draw(contorno);
	}

	private static void salvar(BufferedImage img, String nome) throws IOException {
		File f = destino().resolve(nome).toFile();
		ImageIO.write(img, "png", f);
		System.out.println("[medida] prévia: " + f.getAbsolutePath() + " (" + img.getWidth() + " x " + img.getHeight() + ")");
	}

	@Test
	void aPreviaVistaDeCima() throws IOException {
		// a reta (madeira, com o para-choque no fim), a reta em z (concreto) e as duas diagonais
		List<Peca3> retas = new ArrayList<>(donos(VitrineDoTrilho.pernas(0, 0, new int[] {1, 0, 11}), true));
		retas.add(new Peca3(12, 0, Chave.paraChoque(0, 0, true)));
		retas.addAll(donos(VitrineDoTrilho.pernas(18, -3, new int[] {0, 1, 12}), false));
		retas.addAll(donos(VitrineDoTrilho.pernas(23, -4, new int[] {1, 1, 10}), true));
		retas.addAll(donos(VitrineDoTrilho.pernas(52, -4, new int[] {-1, 1, 10}), false));
		retas.add(new Peca3(4, 5, Chave.trilhoSolto(false)));
		retas.add(new Peca3(8, 5, new Chave(ModelosDoTrilho.Tipo.TRILHO_SOLTO, 0, 0, true, false, Variante.NORMAL, false, 0, 3, true)));
		salvar(desenhar(retas, -4, -8, 56, 10, 3), "previa_retas_e_diagonais.png");

		// a virada de R = 300 (as cordas de 1/4, 1/2 e 3/4), inteira e de perto na primeira dobra
		List<Dono> virada = VitrineDoTrilho.pernas(0, 0, VitrineDoTrilho.virada(300, 20, 24));
		int xMax = virada.stream().mapToInt(Dono::x).max().orElseThrow(), zMax = virada.stream().mapToInt(Dono::z).max().orElseThrow();
		List<Peca3> v = donos(virada, true);
		salvar(desenhar(v, -4, -6, xMax + 5, zMax + 5, 0.5), "previa_virada_r300.png");
		salvar(desenhar(v, 12, -5, 44, 7, 3), "previa_virada_r300_perto.png");
		salvar(desenhar(v, 126, 32, 160, 56, 3), "previa_virada_r300_perto_3x4.png");

		// a agulha
		salvar(desenhar(donos(VitrineDoTrilho.agulha(0, 0, 36, 6), true), -3, -4, 40, 9, 3), "previa_agulha.png");

		// as 76 formas, isoladas (a grade da vitrine)
		List<Peca3> formas = new ArrayList<>();
		for (int i = 0; i < FormasDoTrilho.TODAS; i++) {
			formas.add(new Peca3((i % 10) * 4, (i / 10) * 4, Chave.trilho(i, 2, 0, true, true, Variante.NORMAL)));
		}
		salvar(desenhar(formas, -3, -3, 40, 32, 2), "previa_formas.png");

		// a passagem de nível: uma linha de retas e de cordas cruzando a pista
		List<Peca3> passagem = new ArrayList<>();
		for (Dono d : VitrineDoTrilho.pernas(0, 0, new int[] {1, 0, 6})) {
			passagem.add(new Peca3(d.x(), d.z(), Chave.passagem(d.forma(), false, 1)));
		}
		for (Dono d : VitrineDoTrilho.pernas(12, -2, new int[] {2, 1, 3})) {
			passagem.add(new Peca3(d.x(), d.z(), Chave.passagem(d.forma(), false, 4)));
		}
		for (Dono d : VitrineDoTrilho.pernas(24, -3, new int[] {1, 1, 6})) {
			passagem.add(new Peca3(d.x(), d.z(), Chave.passagem(d.forma(), true, 2)));
		}
		salvar(desenhar(passagem, -4, -7, 34, 7, 3), "previa_passagem.png");
		assertTrue(Files.exists(destino().resolve("previa_formas.png")));
	}

	/** A cor média de uma faixa da textura (a face de lado das caixas na prévia de lado). */
	private static Color media(String textura, int v0, int v1) {
		BufferedImage t = textura(textura);
		long r = 0, g = 0, b = 0, n = 0;
		for (int y = v0; y < v1; y++) {
			for (int x = 0; x < 16; x++) {
				int c = t.getRGB(x, y);
				if ((c >>> 24) < 128) {
					continue;
				}
				r += c >> 16 & 255;
				g += c >> 8 & 255;
				b += c & 255;
				n++;
			}
		}
		return new Color((int) (r / n), (int) (g / n), (int) (b / n));
	}

	/**
	 * A RAMPA VISTA DE LADO (a via contínua, o ajuste do dono de 07/10/2026): uma reta em x subindo 1 em 40 por 24 blocos,
	 * 1 em 8 (o metrô) por 12 e plana no fim, em cima o jeito de antes (cada bloco plano, o topo de 2 em 2 px: o trilho de um
	 * acaba e o do seguinte começa 2 px acima) e embaixo o de agora (cada dono sobe da borda de entrada à de saída, em px
	 * inteiros: o trilho, os dormentes e a laje sem degrau, também na divisa dos blocos). A face de lado de cada caixa (a
	 * laje, os dormentes, o trilho de perto), com a subida pelo plano; a altura exagerada 3 vezes; as linhas finas são as
	 * divisas dos blocos.
	 */
	@Test
	void aRampaVistaDeLado() throws IOException {
		int n = 40;
		double[] h = new double[n + 1];
		for (int k = 0; k <= n; k++) {
			h[k] = 63.9 + Math.min(k, 24) / 40.0 + Math.max(0, Math.min(k, 36) - 24) / 8.0;
		}
		double escala = 4, alto = 3;
		int largura = (int) (n * 16 * escala) + 40, faixa = 260;
		BufferedImage img = new BufferedImage(largura, 2 * faixa, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(new Color(214, 196, 170));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		Color lastro = media("lastro", 0, 16), dormente = media("dormente_madeira", 0, 4), trilho = media("trilho", 2, 4);
		double base = 16 * 63.5;
		for (int linha = 0; linha < 2; linha++) {
			int y0 = linha * faixa + faixa - 30;
			java.util.function.DoubleUnaryOperator px = x -> 20 + x * escala;
			java.util.function.DoubleUnaryOperator py = y -> y0 - (y - base) * escala * alto;
			// as divisas dos blocos
			g.setColor(new Color(0, 0, 0, 35));
			for (int y = 1016; y <= 1056; y += 16) {
				g.drawLine(0, (int) py.applyAsDouble(y), img.getWidth(), (int) py.applyAsDouble(y));
			}
			for (int x = 0; x <= n; x++) {
				g.drawLine((int) px.applyAsDouble(16 * x), linha * faixa, (int) px.applyAsDouble(16 * x), linha * faixa + faixa);
			}
			for (int k = 0; k < n; k++) {
				List<Caixa> caixas;
				int linhaDoBloco;
				if (linha == 0) {
					// antes: o topo de 2 em 2 px no meio do passo, o bloco plano
					int t = PerfilDoTrilho.topo((h[k] + h[k + 1]) / 2);
					linhaDoBloco = GeometriaDoTrilho.linhaDoDono(t);
					caixas = GeometriaDoTrilho.doDono(0, GeometriaDoTrilho.nivelDoDono(t), 0, true, Variante.NORMAL);
				} else {
					int e = (int) Math.round(16 * h[k]), s = (int) Math.round(16 * h[k + 1]);
					linhaDoBloco = GeometriaDoTrilho.linhaDoDono(Math.min(e, s));
					caixas = GeometriaDoTrilho.doDono(0, GeometriaDoTrilho.nivelDoDono(Math.min(e, s)), s - e, true, Variante.NORMAL);
				}
				for (Peca p : new Peca[] {Peca.LAJE, Peca.DORMENTE, Peca.TRILHO}) {
					for (Caixa c : caixas) {
						if (c.peca() != p || p == Peca.TRILHO && c.cz() > 8 || p == Peca.LAJE && c.cz() > 8 - 8) {
							continue;
						}
						double xa, xb;
						if (c.alinhada() || Math.abs(c.uz()) < 1e-9) {
							xa = c.cx() - c.comprimento() / 2;
							xb = c.cx() + c.comprimento() / 2;
						} else {
							xa = c.cx() - c.largura() / 2;
							xb = c.cx() + c.largura() / 2;
						}
						double z = c.cz();
						double ya = 16 * linhaDoBloco + c.baseEm(xa, z), yb = 16 * linhaDoBloco + c.baseEm(xb, z);
						Path2D.Double f = new Path2D.Double();
						f.moveTo(px.applyAsDouble(16 * k + xa), py.applyAsDouble(ya));
						f.lineTo(px.applyAsDouble(16 * k + xb), py.applyAsDouble(yb));
						f.lineTo(px.applyAsDouble(16 * k + xb), py.applyAsDouble(yb + c.altura()));
						f.lineTo(px.applyAsDouble(16 * k + xa), py.applyAsDouble(ya + c.altura()));
						f.closePath();
						g.setColor(p == Peca.LAJE ? lastro : p == Peca.DORMENTE ? dormente : trilho);
						g.fill(f);
						g.setColor(new Color(20, 15, 10, p == Peca.LAJE ? 40 : 150));
						g.setStroke(new BasicStroke(1));
						g.draw(f);
					}
				}
			}
		}
		g.dispose();
		salvar(img, "previa_rampa_de_lado.png");
	}
}
