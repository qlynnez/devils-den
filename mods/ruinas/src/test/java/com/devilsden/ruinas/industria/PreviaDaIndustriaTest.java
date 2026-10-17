package com.devilsden.ruinas.industria;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Chao;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * AS PRÉVIAS DA INDÚSTRIA sem o jogo (M4A5, 16/10/2026; para o agente conferir se lê como indústria: quem aprova é a foto no jogo): de
 * CIMA (um pixel por bloco, 2 × 2: o chão pelo que a coluna é, o topo de cada obra sombreado pela altura) e em ISOMÉTRICA (cada bloco um
 * cubinho de 4 px: o topo claro, os lados escuros) de dois distritos do mundo de teste 11, e a isométrica de um lote de cada tipo (os
 * Desenhos sozinhos, estados alto e baixo) e da entrada. Os PNG vão para a pasta da variável DEVILSDEN_PREVIAS, ou para
 * java.io.tmpdir/devilsden-previas-industria.
 */
public class PreviaDaIndustriaTest {
	/** Uma célula do desenho no mundo: x, y, z e a cor. */
	public record Celula(int x, int y, int z, int cor) {
	}

	public static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path pasta = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-industria");
		Files.createDirectories(pasta);
		return pasta;
	}

	@Test
	void desenhaOsDistritosEOsLotes() throws IOException {
		Path pasta = pasta();
		MundoDaIndustria w = new MundoDaIndustria(11);
		int feitos = 0;
		for (Povoado m : w.metropoles()) {
			PlantaDaIndustria p = w.mundo.planta(m);
			if (p == null) {
				continue;
			}
			List<Celula> cel = celulas(p);
			File cima = pasta.resolve("industria_cima_" + feitos + ".png").toFile();
			ImageIO.write(cima(p, cel), "png", cima);
			File iso = pasta.resolve("industria_iso_" + feitos + ".png").toFile();
			ImageIO.write(iso(cel, 4), "png", iso);
			System.out.println("[medida] prévia: " + cima + " e " + iso + " (" + p + ")");
			assertTrue(cima.length() > 0 && iso.length() > 0);
			if (++feitos == 3) {
				break;
			}
		}
		assertTrue(feitos > 0, "nenhum distrito no mundo 11");
		long semente = 77;
		for (TipoDePlanta t : TipoDePlanta.values()) {
			for (double estado : new double[] {0.85, 0.3}) {
				int lu = t == TipoDePlanta.SUBESTACAO ? 52 : 84;
				Desenhos.Lote l = Desenhos.planta(t, lu, 80, semente++, estado);
				Colocada c = new Colocada(l.obra(), 0, 0, 0, com.devilsden.ruinas.cidade.Predio.Frente.NORTE);
				List<Celula> cel = new ArrayList<>();
				for (int u = 0; u < lu; u++) {
					for (int v = 0; v < 80; v++) {
						cel.add(new Celula(u, 0, v, 0x9A968E));
					}
				}
				somar(cel, c);
				File f = pasta.resolve(String.format(Locale.ROOT, "industria_lote_%s_%02d.png", t.name().toLowerCase(Locale.ROOT), (int) (estado * 100))).toFile();
				ImageIO.write(iso(cel, 6), "png", f);
				System.out.println("[medida] prévia: " + f + " (" + l.descricao() + ")");
			}
		}
		Desenhos.Lote e = Desenhos.entrada(150, 50, 75, 1, 5, 0.6);
		List<Celula> cel = new ArrayList<>();
		somar(cel, new Colocada(e.obra(), 0, 0, 0, com.devilsden.ruinas.cidade.Predio.Frente.NORTE));
		File f = pasta.resolve("industria_entrada.png").toFile();
		ImageIO.write(iso(cel, 6), "png", f);
		System.out.println("[medida] prévia: " + f + " (" + e.descricao() + ")");
	}

	/** As células do distrito: o chão (no alcance, a camada do alvo) e as obras. */
	static List<Celula> celulas(PlantaDaIndustria p) {
		List<Celula> cel = new ArrayList<>();
		int[] a = p.alcance();
		for (int x = a[0]; x <= a[2]; x++) {
			for (int z = a[1]; z <= a[3]; z++) {
				Chao c = p.chao(x, z);
				int natural = RelevoDeMentira.chao(x, z);
				int y = c == Chao.FORA ? natural : p.alvo(x, z, natural);
				cel.add(new Celula(x, y, z, corDoChao(c)));
			}
		}
		for (Colocada c : p.colocadas()) {
			somar(cel, c);
		}
		return cel;
	}

	/** As células de uma obra posta. */
	public static void somar(List<Celula> cel, Colocada c) {
		int[] r = c.retangulo();
		for (int x = r[0]; x <= r[2]; x++) {
			for (int z = r[1]; z <= r[3]; z++) {
				int[] uv = c.local(x, z);
				short[] col = c.obra().coluna(uv[0], uv[1]);
				if (col == null) {
					continue;
				}
				for (int i = 0; i < col.length; i += 2) {
					Material m = Obra.material(col[i + 1]);
					if (m.solido()) {
						cel.add(new Celula(x, c.y0() + col[i], z, cor(m, Obra.extra(col[i + 1]))));
					}
				}
			}
		}
	}

	static int corDoChao(Chao c) {
		return switch (c) {
			case RUA, ACESSO -> 0x333335;
			case LOTE -> 0xA0A098;
			case ENTRADA -> 0x989890;
			case PATIO -> 0x7C7064;
			case BEIRA -> 0x6E6050;
			case CERCA -> 0xC8C8C8;
			case MISTURA, TALUDE -> 0x5E5446;
			case FORA -> 0x50483C;
		};
	}

	public static int cor(Material m, int extra) {
		return switch (m) {
			case CONCRETO, LAJE_CONCRETO, ESCADA_CONCRETO -> 0xA8A49C;
			case CONCRETO_RACHADO -> 0x8E8A82;
			case REBOCO -> 0xC9B99A;
			case REBOCO_RACHADO -> 0xB0A080;
			case TIJOLO -> 0x8A4B38;
			case ENTULHO, LAJE_ENTULHO -> 0x7A746A;
			case CHAPA -> 0x8A5A3A;
			case TELHA, LAJE_TELHA, ESCADA_TELHA -> 0x9A5040;
			case ASFALTO -> 0x2E2E30;
			case CASCALHO -> 0x7C7872;
			case PINTURA_AMARELA -> 0xD8B020;
			case TAMBOR -> 0x3F6A8A;
			case PNEUS -> 0x202020;
			case TABUAS, ESCADA_DE_MAO -> 0x6A5A48;
			case GRADE_DE_PISO -> 0x6A6A6A;
			case VIGA, TRELICA_SOBE, TRELICA_DESCE, TRELICA_CRUZ -> 0x4E5256;
			case TUBO -> 0x8A8E92;
			case CORRENTE -> 0x505050;
			case GRADE -> 0x6A4A3A;
			case VIDRO -> 0x9AB0B8;
			case VIDRO_QUEBRADO -> 0x7A9098;
			case ALAMBRADO -> 0xB0B0B0;
			case PORTAO -> 0x6A6E72;
			case PALLET -> 0xA08050;
			case CONTEINER, CONTEINER_PORTA -> new int[] {0x3F5C80, 0x9A3A2E, 0x4C7A4A, 0xC0702C, 0x6B6E72, 0x6A4A30}[extra % 6];
			// a energia (a atualização de variação, 17/10/2026): a viga diagonal dos braços e a ponta da torre
			case VIGA_DIAGONAL, PONTA_DA_TORRE -> 0x4E5256;
			default -> 0xFF00FF;
		};
	}

	static int escurecer(int cor, double f) {
		int r = (int) Math.min(255, ((cor >> 16) & 255) * f);
		int g = (int) Math.min(255, ((cor >> 8) & 255) * f);
		int b = (int) Math.min(255, (cor & 255) * f);
		return r << 16 | g << 8 | b;
	}

	/** De cima: o topo de cada coluna (2 × 2 px), sombreado pela altura acima do chão do distrito. */
	static BufferedImage cima(PlantaDaIndustria p, List<Celula> cel) {
		int[] a = p.alcance();
		int w = a[2] - a[0] + 1;
		int h = a[3] - a[1] + 1;
		int[] topo = new int[w * h];
		int[] cor = new int[w * h];
		java.util.Arrays.fill(topo, Integer.MIN_VALUE);
		for (Celula c : cel) {
			int i = (c.z() - a[1]) * w + (c.x() - a[0]);
			if (i >= 0 && i < topo.length && c.x() >= a[0] && c.x() <= a[2] && c.y() >= topo[i]) {
				topo[i] = c.y();
				cor[i] = c.cor();
			}
		}
		BufferedImage img = new BufferedImage(2 * w, 2 * h, BufferedImage.TYPE_INT_RGB);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < h; z++) {
				int i = z * w + x;
				double f = 0.75 + Math.min(0.6, Math.max(0, topo[i] - p.altura()) / 50.0);
				int c = escurecer(cor[i], f);
				for (int dx = 0; dx < 2; dx++) {
					for (int dz = 0; dz < 2; dz++) {
						img.setRGB(2 * x + dx, 2 * z + dz, c);
					}
				}
			}
		}
		return img;
	}

	/** Em isométrica: cada bloco um cubinho de 's' px (o topo claro, o lado esquerdo médio, o direito escuro), do fundo para a frente. */
	public static BufferedImage iso(List<Celula> cel, int s) {
		int minSx = Integer.MAX_VALUE;
		int maxSx = Integer.MIN_VALUE;
		int minSy = Integer.MAX_VALUE;
		int maxSy = Integer.MIN_VALUE;
		int meio = s / 2;
		for (Celula c : cel) {
			int sx = (c.x() - c.z()) * meio;
			int sy = (c.x() + c.z()) * meio / 2 - c.y() * meio;
			minSx = Math.min(minSx, sx);
			maxSx = Math.max(maxSx, sx);
			minSy = Math.min(minSy, sy);
			maxSy = Math.max(maxSy, sy);
		}
		int w = Math.min(6000, maxSx - minSx + 2 * s);
		int h = Math.min(6000, maxSy - minSy + 2 * s);
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		for (int x = 0; x < w; x++) {
			for (int y = 0; y < h; y++) {
				img.setRGB(x, y, 0xC8D4DC);
			}
		}
		List<Celula> ordem = new ArrayList<>(cel);
		ordem.sort((p, q) -> p.x() + p.z() != q.x() + q.z() ? Integer.compare(p.x() + p.z(), q.x() + q.z()) : Integer.compare(p.y(), q.y()));
		for (Celula c : ordem) {
			int sx = (c.x() - c.z()) * meio - minSx + s / 2;
			int sy = (c.x() + c.z()) * meio / 2 - c.y() * meio - minSy + s / 2;
			int topo = escurecer(c.cor(), 1.15);
			int esq = escurecer(c.cor(), 0.85);
			int dir = escurecer(c.cor(), 0.62);
			for (int dx = -meio; dx < meio; dx++) {
				for (int dy = -meio / 2; dy < meio; dy++) {
					int px = sx + dx;
					int py = sy + dy;
					if (px < 0 || py < 0 || px >= w || py >= h) {
						continue;
					}
					int k = dy < 0 ? topo : dx < 0 ? esq : dir;
					img.setRGB(px, py, k);
				}
			}
		}
		return img;
	}
}
