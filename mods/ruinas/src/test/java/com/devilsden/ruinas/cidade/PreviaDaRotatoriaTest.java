package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.SplittableRandom;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Rotatoria.Centro;
import com.devilsden.ruinas.cidade.Rotatoria.Coluna;
import com.devilsden.ruinas.cidade.Rotatoria.Faixa;
import com.devilsden.ruinas.cidade.Rotatoria.Material;

/**
 * A PRÉVIA da rotatória (07/10/2026), sem jogo: a planta vista de cima (cada coluna pintada pelo material do topo do plano, o
 * centro pela peça mais alta do desenho) e a fachada de cada centro (os seis tipos, nos três estragos). É para o agente conferir
 * a geometria e o desenho; quem aprova é a foto no jogo. Os PNG vão para a pasta da variável DEVILSDEN_PREVIAS, ou para
 * java.io.tmpdir/devilsden-previas-rotatoria.
 */
class PreviaDaRotatoriaTest {
	private static final Map<Material, Color> CORES = new EnumMap<>(Material.class);
	private static final Map<Peca, Color> PECAS = new EnumMap<>(Peca.class);

	static {
		CORES.put(Material.ATERRO, new Color(0x8A6A4A));
		CORES.put(Material.SOLO, new Color(0xB08A5A));
		CORES.put(Material.COBERTURA, new Color(0xC9A56A));
		CORES.put(Material.MONTE, new Color(0xD9B57A));
		CORES.put(Material.BURACO, new Color(0x1A1A1A));
		CORES.put(Material.ASFALTO, new Color(0x3C3C40));
		CORES.put(Material.LAJE_DE_ASFALTO, new Color(0x4A4A50));
		CORES.put(Material.TINTA, new Color(0xE8E8E0));
		CORES.put(Material.FAIXA_AMARELA, new Color(0xD8B840));
		CORES.put(Material.CALCADA, new Color(0xA8A8A0));
		CORES.put(Material.LAJE_DE_CALCADA, new Color(0xB8B8B0));
		CORES.put(Material.CONCRETO, new Color(0x909090));
		CORES.put(Material.CONCRETO_RACHADO, new Color(0x808080));
		CORES.put(Material.ENTULHO, new Color(0x7A6A5A));
		CORES.put(Material.LAJE_DE_ENTULHO, new Color(0x8A7A6A));
		CORES.put(Material.TRONCO, new Color(0x5A4A3A));
		CORES.put(Material.POSTE, new Color(0x2A2A60));
		CORES.put(Material.POSTE_TORTO, new Color(0x3A3A80));
		CORES.put(Material.LUMINARIA, new Color(0xF0F060));
		CORES.put(Material.BANCO, new Color(0x6A3A2A));
		// as juntas em toda parte (07/10/2026): o cotovelo, a ponta e o toco no alto do poste; o cano deitado do caído
		CORES.put(Material.PECA_DO_POSTE, new Color(0x32326C));
		CORES.put(Material.POSTE_CAIDO, new Color(0x24244E));
		for (Peca p : Peca.values()) {
			PECAS.put(p, new Color(0x9A9A9A));
		}
		PECAS.put(Peca.CALCADA, new Color(0xB0B0A8));
		PECAS.put(Peca.CHAO, new Color(0xB08A5A));
		PECAS.put(Peca.PEDRA, new Color(0x7E7E7E));
		PECAS.put(Peca.PEDRA_RACHADA, new Color(0x6E6E6E));
		PECAS.put(Peca.PEDRA_LISA, new Color(0xA6A6A6));
		PECAS.put(Peca.PEDRA_LAJE, new Color(0x8E8E8E));
		PECAS.put(Peca.PEDRA_MURO, new Color(0x5E5E5E));
		PECAS.put(Peca.ENTULHO, new Color(0x7A6A5A));
		PECAS.put(Peca.ENTULHO_LAJE, new Color(0x8A7A6A));
		PECAS.put(Peca.CHAPA, new Color(0x8A4A2A));
		PECAS.put(Peca.VIGA_X, new Color(0x5A5A6A));
		PECAS.put(Peca.VIGA_Y, new Color(0x5A5A6A));
		PECAS.put(Peca.VIGA_Z, new Color(0x5A5A6A));
		PECAS.put(Peca.VERGALHAO, new Color(0x9A5A2A));
		PECAS.put(Peca.CANO, new Color(0x3A3A70));
		PECAS.put(Peca.POSTE, new Color(0x3A3A70));
		PECAS.put(Peca.RELOGIO, new Color(0xF0F0E0));
		PECAS.put(Peca.PAREDE, new Color(0xA05A3A));
		PECAS.put(Peca.PILAR, new Color(0x909090));
		PECAS.put(Peca.TELHA, new Color(0xA04A3A));
		PECAS.put(Peca.CONCRETO, new Color(0x909090));
		PECAS.put(Peca.BASE, new Color(0x808080));
	}

	private static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-rotatoria");
		Files.createDirectories(p);
		return p;
	}

	/** Cada material do plano tem a sua cor: o material novo sem cor reprova aqui, em vez de sair calado no MAGENTA da prévia. */
	@Test
	void cadaMaterialDoPlanoTemCor() {
		for (Material m : Material.values()) {
			assertTrue(CORES.containsKey(m), "o material " + m + " sem cor na prévia da rotatória");
		}
	}

	@Test
	void aPlantaDeCimaEAsFachadasDosCentros() throws IOException {
		int feitas = 0;
		for (int i = 0; i < 3; i++) {
			PlantaDaMetropole p = RotatoriaTest.cidades().get(i * 7);
			Rotatoria r = p.rotatoria();
			int q = PlantaDaMetropole.PRACA + 4;
			int escala = 10;
			BufferedImage img = new BufferedImage((2 * q + 1) * escala, (2 * q + 1) * escala, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = img.createGraphics();
			Volume v = Arquiteto.projetar(r.centro(), java.util.List.of());
			for (int u = -q; u <= q; u++) {
				for (int w = -q; w <= q; w++) {
					int x = r.cx() + u;
					int z = r.cz() + w;
					Color cor = new Color(0x6A8A4A);
					Coluna c = r.coluna(x, z);
					if (c != null) {
						Faixa topo = null;
						for (Faixa f : c.faixas()) {
							if (topo == null || f.y1() >= topo.y1()) {
								topo = f;
							}
						}
						cor = CORES.getOrDefault(topo.material(), Color.MAGENTA);
					} else if (Math.abs(u) <= 7 || Math.abs(w) <= 7) {
						int l = Math.abs(u) <= 7 ? Math.abs(u) : Math.abs(w);
						cor = l < 1.5 ? new Color(0xA8A8A0) : l < 5.5 ? new Color(0x3C3C40) : new Color(0xB8B8B0);
					}
					if (r.centro().contem(x, z)) {
						int lx = x - r.centro().x0();
						int lz = z - r.centro().z0();
						for (int y = v.altura - 1; y >= 0; y--) {
							Peca pc = v.em(lx, y, lz);
							if (pc.solida()) {
								cor = PECAS.get(pc);
								break;
							}
						}
					}
					g.setColor(cor);
					g.fillRect((u + q) * escala, (w + q) * escala, escala, escala);
				}
			}
			g.dispose();
			ImageIO.write(img, "png", pasta().resolve("rotatoria_de_cima_" + i + "_" + r.tipoDoCentro().name().toLowerCase() + ".png").toFile());
			feitas++;
		}
		// as fachadas: cada centro nos três estragos, de frente (x, y), a peça mais perto de quem olha do sul
		int escala = 8;
		int lado = 15;
		BufferedImage img = new BufferedImage(3 * (lado + 2) * escala, Centro.values().length * (Monumentos.ALTURA + 2) * escala, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new Color(0xC8D8E8));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		for (Centro centro : Centro.values()) {
			for (int e = 0; e < 3; e++) {
				double estado = new double[] {0.85, 0.55, 0.25}[e];
				Volume v = Monumentos.desenhar(centro, lado, lado, estado, new SplittableRandom(11 + centro.ordinal())).volume();
				int ox = e * (lado + 2) * escala;
				int oy = centro.ordinal() * (Monumentos.ALTURA + 2) * escala;
				for (int x = 0; x < lado; x++) {
					for (int y = 0; y < v.altura; y++) {
						for (int z = lado - 1; z >= 0; z--) {
							Peca pc = v.em(x, y, z);
							if (pc.solida()) {
								g.setColor(PECAS.get(pc));
								g.fillRect(ox + x * escala, oy + (v.altura - 1 - y) * escala, escala, escala);
								break;
							}
						}
					}
				}
			}
		}
		g.dispose();
		ImageIO.write(img, "png", pasta().resolve("rotatoria_centros_de_frente.png").toFile());
		feitas++;
		System.out.printf("[medida] prévias da rotatória em %s%n", pasta());
		assertTrue(feitas == 4);
	}
}
