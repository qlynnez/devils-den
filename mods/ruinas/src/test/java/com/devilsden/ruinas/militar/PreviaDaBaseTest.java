package com.devilsden.ruinas.militar;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.Bases.Porte;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * AS PRÉVIAS DAS BASES E DOS BLOQUEIOS MILITARES sem o jogo (16/10/2026; para o agente conferir se lê como base militar: quem aprova é a
 * foto no jogo): de CIMA (2 × 2 px por bloco: o chão pelo que a coluna é, o topo de cada obra sombreado pela altura, os veículos como a
 * pegada deles: o verde-oliva dos militares, o escuro do destruído, o rotor do helicóptero e as asas em contorno) de uma base de cada porte
 * dos mundos de teste, e de cima (6 px por bloco) de dois bloqueios das entradas e de um do acesso. Os PNG vão para a pasta da variável
 * DEVILSDEN_PREVIAS, ou para java.io.tmpdir/devilsden-previas-militar.
 */
class PreviaDaBaseTest {
	static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path pasta = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-militar");
		Files.createDirectories(pasta);
		return pasta;
	}

	@Test
	void desenhaUmaBaseDeCadaPorteEOsBloqueios() throws IOException {
		Path pasta = pasta();
		Set<Porte> feitos = EnumSet.noneOf(Porte.class);
		int bloqueios = 0;
		for (long sal : BasesTest.SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (PlantaDaBase p : w.plantas()) {
				if (feitos.add(p.sitio().porte())) {
					File f = pasta.resolve("base_cima_" + p.sitio().porte().name().toLowerCase(Locale.ROOT) + ".png").toFile();
					ImageIO.write(cima(p), "png", f);
					System.out.println("[medida] prévia: " + f + " (" + p + ")");
					assertTrue(f.length() > 0);
					if (p.bloqueio() != null) {
						File g = pasta.resolve("bloqueio_acesso_" + p.sitio().porte().name().toLowerCase(Locale.ROOT) + ".png").toFile();
						ImageIO.write(bloqueio(p.bloqueio(), p), "png", g);
						System.out.println("[medida] prévia: " + g);
					}
				}
			}
			for (Povoado m : w.metropoles) {
				for (BloqueiosMilitares.Bloqueio b : w.mundo.bloqueios(m).lista()) {
					if (bloqueios < 2) {
						File g = pasta.resolve("bloqueio_entrada_" + bloqueios + ".png").toFile();
						ImageIO.write(bloqueio(b, null), "png", g);
						System.out.println("[medida] prévia: " + g + " (" + b.pecas().size() + " peças, " + b.veiculos().size() + " veículos)");
						bloqueios++;
					}
				}
			}
		}
		assertTrue(feitos.size() == 3, "faltou um porte: " + feitos);
		assertTrue(bloqueios == 2);
	}

	static int cor(Material m) {
		return switch (m) {
			case CONCRETO, LAJE_CONCRETO, ESCADA_CONCRETO, PLACA_DE_CONCRETO -> 0xA8A49C;
			case CONCRETO_RACHADO -> 0x8E8A82;
			case REBOCO -> 0xC9B99A;
			case REBOCO_RACHADO -> 0xB0A080;
			case TIJOLO -> 0x8A4B38;
			case ENTULHO, LAJE_ENTULHO -> 0x7A746A;
			case CHAPA -> 0x6E5A40;
			case TELHA, LAJE_TELHA, ESCADA_TELHA -> 0x9A5040;
			case ASFALTO -> 0x2E2E30;
			case CASCALHO -> 0x7C7872;
			case PINTURA_AMARELA -> 0xD8B020;
			case PINTURA_BRANCA -> 0xEEEEEA;
			case CHAO_QUEIMADO -> 0x161412;
			case TAMBOR -> 0x3F6A8A;
			case TABUAS, ESCADA_DE_MAO -> 0x6A5A48;
			case GRADE_DE_PISO -> 0x6A6A6A;
			case VIGA, TRELICA_SOBE, TRELICA_DESCE, TRELICA_CRUZ -> 0x4E5256;
			case TUBO -> 0x8A8E92;
			case VIDRO -> 0x9AB0B8;
			case VIDRO_QUEBRADO -> 0x7A9098;
			case ALAMBRADO -> 0xB8B8B8;
			case CONCERTINA -> 0xD0D0D8;
			case PORTAO -> 0x6A6E72;
			case SACOS_DE_AREIA -> 0xB09A6A;
			case HOLOFOTE -> 0xE0E040;
			case BARREIRA -> 0xC8C4BC;
			// o acampamento (17/10/2026); a lona pela cor do extra (corDe)
			case LONA -> 0x56603A;
			case VARA -> 0x8A7458;
			case CATRE -> 0x4E5A34;
			case MESA_DOBRAVEL -> 0x7A7058;
			case GALOES -> 0x46502E;
			case CAIXA_MILITAR -> 0x5A6236;
			case VARAL -> 0xB8A880;
			case LIXO_DE_ACAMPAMENTO -> 0x8A6A4A;
			case PALLET -> 0x9A7A50;
			case PNEUS -> 0x222222;
			default -> 0xFF00FF;
		};
	}

	/** A cor do material com o extra (a lona verde ou areia). */
	static int corDe(Material m, int extra) {
		return m == Material.LONA && (extra & 1) == 1 ? 0xA89470 : cor(m);
	}

	static int escurecer(int cor, double f) {
		int r = (int) Math.min(255, ((cor >> 16) & 255) * f);
		int g = (int) Math.min(255, ((cor >> 8) & 255) * f);
		int b = (int) Math.min(255, (cor & 255) * f);
		return r << 16 | g << 8 | b;
	}

	/** A pegada aproximada de cada tipo (o comprimento e a largura, em blocos). */
	static double[] tamanho(String tipo) {
		return switch (tipo) {
			case "JIPE" -> new double[] {4.1, 1.9};
			case "CAMINHAO_MILITAR" -> new double[] {8, 2.5};
			case "BLINDADO" -> new double[] {7, 2.6};
			case "HELICOPTERO" -> new double[] {6.3, 2.1};
			case "CACA" -> new double[] {14.5, 1.6};
			case "TRANSPORTE" -> new double[] {24, 2.6};
			default -> new double[] {4.4, 1.9};
		};
	}

	/** Pinta o retângulo girado (o meio, o rumo do jogo: 0 sul, 90 oeste) na imagem de canto (x0, z0), 'px' pixels por bloco. */
	static void pintar(BufferedImage img, int x0, int z0, int px, double cx, double cz, float rumo, double comp, double larg, int cor, boolean contorno) {
		double fx = -Math.sin(Math.toRadians(rumo));
		double fz = Math.cos(Math.toRadians(rumo));
		double r = Math.hypot(comp, larg) / 2 + 1;
		for (int ix = (int) Math.floor((cx - r - x0) * px); ix <= (int) Math.ceil((cx + r - x0) * px); ix++) {
			for (int iz = (int) Math.floor((cz - r - z0) * px); iz <= (int) Math.ceil((cz + r - z0) * px); iz++) {
				if (ix < 0 || iz < 0 || ix >= img.getWidth() || iz >= img.getHeight()) {
					continue;
				}
				double x = x0 + (ix + 0.5) / px - cx;
				double z = z0 + (iz + 0.5) / px - cz;
				double a = x * fx + z * fz;
				double b = -x * fz + z * fx;
				boolean dentro = Math.abs(a) <= comp / 2 && Math.abs(b) <= larg / 2;
				boolean borda = dentro && (Math.abs(a) > comp / 2 - 1.0 / px * 1.5 || Math.abs(b) > larg / 2 - 1.0 / px * 1.5);
				if (contorno ? borda : dentro) {
					img.setRGB(ix, iz, cor);
				}
			}
		}
	}

	static void veiculo(BufferedImage img, int x0, int z0, int px, String tipo, double x, double z, float rumo, int grau, boolean civil) {
		double[] t = tamanho(tipo);
		int cor = civil ? 0x4A6A9A : grau == 2 ? 0x2A2E1E : grau == 1 ? 0x6B7040 : 0x556B2F;
		pintar(img, x0, z0, px, x, z, rumo, t[0], t[1], cor, false);
		if (tipo.equals("HELICOPTERO")) {
			pintar(img, x0, z0, px, x, z, rumo, 17.6, 0.4, 0x30301E, false);
			pintar(img, x0, z0, px, x, z, rumo + 90, 17.6, 0.4, 0x30301E, false);
		}
		if (tipo.equals("CACA")) {
			pintar(img, x0, z0, px, x, z, rumo + 90, 9.5, 3, cor, false);
		}
		if (tipo.equals("TRANSPORTE")) {
			pintar(img, x0, z0, px, x, z, rumo + 90, 27, 2.4, cor, false);
		}
	}

	/** A base de cima: o alcance, 2 × 2 px por bloco. */
	static BufferedImage cima(PlantaDaBase p) {
		int[] a = p.alcance();
		int w = a[2] - a[0] + 1;
		int h = a[3] - a[1] + 1;
		int px = 2;
		BufferedImage img = new BufferedImage(px * w, px * h, BufferedImage.TYPE_INT_RGB);
		Colocada c = p.obra();
		for (int x = a[0]; x <= a[2]; x++) {
			for (int z = a[1]; z <= a[3]; z++) {
				PlantaDaBase.Chao ch = p.chao(x, z);
				int natural = RelevoDeMentira.chao(x, z);
				int cor = switch (ch) {
					case NUCLEO -> 0x7E7466;
					case ACESSO -> 0x333335;
					case TALUDE, MISTURA -> 0x6A5E4C;
					case FORA -> 0x50483C;
				};
				int y = ch == PlantaDaBase.Chao.FORA ? natural : p.alvo(x, z, natural);
				if (c.obra() != null && p.sitio().noNucleo(x, z)) {
					int[] uv = c.local(x, z);
					short[] col = c.obra().coluna(uv[0], uv[1]);
					if (col != null) {
						for (int i = 0; i < col.length; i += 2) {
							Material m = Obra.material(col[i + 1]);
							if (m.solido()) {
								y = c.y0() + col[i];
								cor = corDe(m, Obra.extra(col[i + 1]));
							}
						}
					}
				}
				double f = 0.8 + Math.min(0.5, Math.max(0, y - p.altura()) / 20.0);
				int k = escurecer(cor, f);
				for (int dx = 0; dx < px; dx++) {
					for (int dz = 0; dz < px; dz++) {
						img.setRGB(px * (x - a[0]) + dx, px * (z - a[1]) + dz, k);
					}
				}
			}
		}
		for (PlantaDaBase.Veiculo v : p.veiculos()) {
			veiculo(img, a[0], a[1], px, v.tipo(), v.x(), v.z(), v.rumo(), v.grau(), false);
		}
		if (p.bloqueio() != null) {
			pecasEVeiculos(img, a[0], a[1], px, p.bloqueio());
		}
		return img;
	}

	static void pecasEVeiculos(BufferedImage img, int x0, int z0, int px, BloqueiosMilitares.Bloqueio b) {
		// o acampamento ao lado da via (17/10/2026): o topo de cada coluna da obra dele, sombreado pela altura
		for (Colocada a : b.acampamentos()) {
			int[] r = a.retangulo();
			for (int x = r[0]; x <= r[2]; x++) {
				for (int z = r[1]; z <= r[3]; z++) {
					int[] uv = a.local(x, z);
					short[] col = a.obra().coluna(uv[0], uv[1]);
					int cor = 0x7A6E58;
					int y = 0;
					if (col != null) {
						for (int i = 0; i < col.length; i += 2) {
							Material m = Obra.material(col[i + 1]);
							if (m.solido()) {
								y = col[i];
								cor = corDe(m, Obra.extra(col[i + 1]));
							}
						}
					}
					int k = escurecer(cor, 0.85 + 0.12 * y);
					for (int dx = 0; dx < px; dx++) {
						for (int dz = 0; dz < px; dz++) {
							int ix = px * (x - x0) + dx;
							int iz = px * (z - z0) + dz;
							if (ix >= 0 && iz >= 0 && ix < img.getWidth() && iz < img.getHeight()) {
								img.setRGB(ix, iz, k);
							}
						}
					}
				}
			}
		}
		for (BloqueiosMilitares.Peca q : b.pecas()) {
			for (int dx = 0; dx < px; dx++) {
				for (int dz = 0; dz < px; dz++) {
					int ix = px * (q.x() - x0) + dx;
					int iz = px * (q.z() - z0) + dz;
					if (ix >= 0 && iz >= 0 && ix < img.getWidth() && iz < img.getHeight()) {
						img.setRGB(ix, iz, cor(q.m()));
					}
				}
			}
		}
		for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
			double x = v.x();
			double z = v.z();
			float rumo = v.rumo();
			if (v.naRodovia()) {
				double[] q = BloqueiosMilitares.ponto(v.t(), v.s(), v.lado());
				double[] d = Povoados.direcaoNaEstacao(v.t(), v.s());
				x = q[0];
				z = q[1];
				rumo = (float) Math.toDegrees(Math.atan2(-d[0] * v.sentido(), d[1] * v.sentido())) + v.giro();
			}
			veiculo(img, x0, z0, px, v.civil() ? "CIVIL" : v.tipo(), x, z, rumo, v.grau(), v.civil());
		}
	}

	/** O bloqueio de cima, 6 px por bloco, numa janela de 90 × 90 em volta do meio (a pista pelo trecho; no acesso, pela planta). */
	static BufferedImage bloqueio(BloqueiosMilitares.Bloqueio b, PlantaDaBase p) {
		int px = 6;
		int lado = 90;
		int x0 = b.x() - lado / 2;
		int z0 = b.z() - lado / 2;
		BufferedImage img = new BufferedImage(px * lado, px * lado, BufferedImage.TYPE_INT_RGB);
		for (int x = x0; x < x0 + lado; x++) {
			for (int z = z0; z < z0 + lado; z++) {
				int cor = 0x6A5E4C;
				if (b.t() != null) {
					Povoados.Posicao pos = Povoados.posicao(b.t(), x + 0.5, z + 0.5);
					if (pos != null && Math.abs(pos.lado()) <= BloqueiosMilitares.MEIA) {
						cor = Math.abs(pos.lado()) < 0.5 && ((int) pos.estacao()) % 6 < 3 ? 0xD8D8C8 : 0x333335;
					} else if (pos != null && Math.abs(pos.lado()) <= BloqueiosMilitares.BORDA) {
						cor = 0x5A5A58;
					}
				} else if (p != null) {
					PlantaDaBase.Chao ch = p.chao(x, z);
					cor = ch == PlantaDaBase.Chao.ACESSO ? 0x333335 : ch == PlantaDaBase.Chao.NUCLEO ? 0x7E7466 : cor;
				}
				for (int dx = 0; dx < px; dx++) {
					for (int dz = 0; dz < px; dz++) {
						img.setRGB(px * (x - x0) + dx, px * (z - z0) + dz, cor);
					}
				}
			}
		}
		pecasEVeiculos(img, x0, z0, px, b);
		return img;
	}
}
