package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Frente;

/**
 * A PRÉVIA DO PRESÍDIO (M4A3, 15/10/2026; o sítio fora da cidade desde 17/10/2026), sem jogo: para cada um de 4 presídios (o projetar
 * inteiro do lote do sítio, com o estrago), a PLANTA DE CIMA (a peça mais alta de cada coluna, mais clara quanto mais alta: a cerca de fora,
 * a faixa, a esplanada e o miolo), a FACHADA (do portão de fora) e o CORTE atravessado no meio do primeiro pavilhão. O sítio com a cidade
 * ao lado é a PreviaDosPresidiosTest (no pacote presidio).
 * É para o agente conferir a geometria; quem aprova é a foto no jogo. Os PNG vão para DEVILSDEN_PREVIAS (ou java.io.tmpdir/devilsden-
 * previas-presidio).
 */
class PreviaDoPresidioTest {
	private static final Map<Peca, Color> CORES = new EnumMap<>(Peca.class);

	static {
		for (Peca p : Peca.values()) {
			CORES.put(p, new Color(0x9A9A9A));
		}
		CORES.put(Peca.CHAO, new Color(0xB08A5A));
		CORES.put(Peca.ASFALTO, new Color(0x3C3C40));
		CORES.put(Peca.CONCRETO, new Color(0xA0A0A0));
		CORES.put(Peca.PAREDE, new Color(0xC8B8A0));
		CORES.put(Peca.BASE, new Color(0x808080));
		CORES.put(Peca.PILAR, new Color(0x707070));
		CORES.put(Peca.LAJE, new Color(0xB0B0B0));
		CORES.put(Peca.TELHADO, new Color(0x8A8A8A));
		CORES.put(Peca.GRADE_X, new Color(0x6A3A20));
		CORES.put(Peca.GRADE_Z, new Color(0x6A3A20));
		CORES.put(Peca.ALAMBRADO, new Color(0x5A6A5A));
		CORES.put(Peca.CONCERTINA, new Color(0xD8D8E8));
		CORES.put(Peca.HOLOFOTE, new Color(0xF0E040));
		CORES.put(Peca.QUADRA, new Color(0x4A7A8A));
		CORES.put(Peca.QUADRA_FAIXA, new Color(0xE8E8E8));
		CORES.put(Peca.PORTAO, new Color(0x4A5A7A));
		CORES.put(Peca.ENTULHO, new Color(0x7A6A5A));
		CORES.put(Peca.ENTULHO_LAJE, new Color(0x8A7A6A));
		CORES.put(Peca.PAINEL_AZUL, new Color(0x2C3E66));
		CORES.put(Peca.POSTE, new Color(0x3A3A70));
		CORES.put(Peca.BANDEIRA, new Color(0xC04040));
		CORES.put(Peca.VIDRO_X, new Color(0x9AC8D8));
		CORES.put(Peca.VIDRO_Z, new Color(0x9AC8D8));
		CORES.put(Peca.BAU, new Color(0xC08020));
		CORES.put(Peca.BARRIL, new Color(0xA06020));
		CORES.put(Peca.VIGA_X, new Color(0x5A5A6A));
		CORES.put(Peca.VIGA_Y, new Color(0x5A5A6A));
		CORES.put(Peca.VIGA_Z, new Color(0x5A5A6A));
		CORES.put(Peca.VAGA, new Color(0xD8D8D0));
		CORES.put(Peca.CANO, new Color(0x3A3A70));
		CORES.put(Peca.LUMINARIA, new Color(0xE8E0A0));
		CORES.put(Peca.TOCO_DO_POSTE, new Color(0x3A3A70));
		CORES.put(Peca.VIDRO_QUEBRADO_X, new Color(0x7A9AA8));
		CORES.put(Peca.VIDRO_QUEBRADO_Z, new Color(0x7A9AA8));
		CORES.put(Peca.PISO, new Color(0xB8B0A0));
		CORES.put(Peca.LAJE_VIGA_X, new Color(0xB0B0B0));
		CORES.put(Peca.LAJE_VIGA_Z, new Color(0xB0B0B0));
	}

	private static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-presidio");
		Files.createDirectories(p);
		return p;
	}

	private static Color cor(Peca p, double luz) {
		Color c = CORES.get(p);
		if (p.escada()) {
			c = new Color(0xE07020);
		}
		return new Color(Math.min(255, (int) (c.getRed() * luz)), Math.min(255, (int) (c.getGreen() * luz)), Math.min(255, (int) (c.getBlue() * luz)));
	}

	/** O retângulo girado do veículo (o meio local, o rumo do jogo: 0 sul, 90 oeste), 'escala' pixels por bloco. */
	static void retangulo(BufferedImage img, int escala, double cx, double cz, float rumo, double comp, double larg, Color c) {
		double fx = -Math.sin(Math.toRadians(rumo));
		double fz = Math.cos(Math.toRadians(rumo));
		double r = Math.hypot(comp, larg) / 2 + 1;
		for (int ix = (int) Math.floor((cx - r) * escala); ix <= (int) Math.ceil((cx + r) * escala); ix++) {
			for (int iz = (int) Math.floor((cz - r) * escala); iz <= (int) Math.ceil((cz + r) * escala); iz++) {
				if (ix < 0 || iz < 0 || ix >= img.getWidth() || iz >= img.getHeight()) {
					continue;
				}
				double x = (ix + 0.5) / escala - cx;
				double z = (iz + 0.5) / escala - cz;
				double a = x * fx + z * fz;
				double b = -x * fz + z * fx;
				if (Math.abs(a) <= comp / 2 && Math.abs(b) <= larg / 2) {
					boolean borda = Math.abs(a) > comp / 2 - 1.0 / escala || Math.abs(b) > larg / 2 - 1.0 / escala;
					img.setRGB(ix, iz, (borda ? Color.WHITE : c).getRGB());
				}
			}
		}
	}

	private static void pintar(BufferedImage img, int u, int v, int escala, Color c) {
		for (int a = 0; a < escala; a++) {
			for (int b = 0; b < escala; b++) {
				img.setRGB(u * escala + a, v * escala + b, c.getRGB());
			}
		}
	}

	@Test
	void aPlantaAFachadaEOCorte() throws IOException {
		SplittableRandom r = new SplittableRandom(17030);
		int feitas = 0;
		for (int i = 0; i < 4; i++) {
			Predio p = PrediosDoPresidioTest.presidio(r, Frente.NORTE, 0.35 + 0.15 * i);
			Volume v = Arquiteto.projetar(p, List.of());
			int e = 8;
			// a planta de cima: a peça mais alta, mais clara quanto mais alta
			BufferedImage cima = new BufferedImage(v.largura * e, v.profundidade * e, BufferedImage.TYPE_INT_RGB);
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					Color c = Color.BLACK;
					for (int y = v.altura - 1; y >= 0; y--) {
						if (v.em(x, y, z).solida()) {
							c = cor(v.em(x, y, z), 0.6 + 0.6 * y / v.altura);
							break;
						}
					}
					pintar(cima, x, z, e, c);
				}
			}
			// o bloqueio policial da esplanada (as peças: o cone laranja, o cavalete listrado, a barreira cinza) e as viaturas (o azul da farda,
			// com o contorno), e os carros largados no estacionamento (o vermelho), por cima (o lote de frente para o norte: local = mundo - canto)
			PrediosDoPresidio.Bloqueio b = PrediosDoPresidio.bloqueio(p);
			for (com.devilsden.ruinas.estrada.Sinalizacao.Bloco k : b.pecas()) {
				Color c = switch (k.coisa()) {
					case CONE -> new Color(0xF07A20);
					case CAVALETE -> new Color(0xF0F0F0);
					default -> new Color(0xB0ACA4);
				};
				pintar(cima, k.x() - p.x0(), k.z() - p.z0(), e, c);
			}
			for (PrediosDoPresidio.Veiculo q : b.viaturas()) {
				retangulo(cima, e, q.x() - p.x0(), q.z() - p.z0(), q.rumo(), 4.4, 1.9, new Color(0x203A80));
			}
			for (PrediosDoPresidio.Veiculo q : PrediosDoPresidio.estacionados(p)) {
				retangulo(cima, e, q.x() - p.x0(), q.z() - p.z0(), q.rumo(), 4.1, 1.8, new Color(0x9A3030));
			}
			ImageIO.write(cima, "png", pasta().resolve("presidio_" + i + "_cima.png").toFile());
			// a fachada: de frente (da rua), a primeira peça sólida de cada (x, y), mais escura quanto mais funda
			BufferedImage frente = new BufferedImage(v.largura * e, v.altura * e, BufferedImage.TYPE_INT_RGB);
			for (int x = 0; x < v.largura; x++) {
				for (int y = 0; y < v.altura; y++) {
					Color c = new Color(0xB8D0E8);
					for (int z = 0; z < v.profundidade; z++) {
						if (v.em(x, y, z).solida()) {
							c = cor(v.em(x, y, z), 1.1 - 0.7 * z / v.profundidade);
							break;
						}
					}
					pintar(frente, x, v.altura - 1 - y, e, c);
				}
			}
			ImageIO.write(frente, "png", pasta().resolve("presidio_" + i + "_fachada.png").toFile());
			// o corte atravessado (em z) no meio da área dos pavilhões do miolo, visto de frente
			int zc = PrediosDoPresidio.ESPLANADA + (PrediosDoPresidio.PAVILHOES_Z0 + v.profundidade - PrediosDoPresidio.ESPLANADA - PrediosDoPresidio.FAIXA - 2) / 2;
			BufferedImage corte = new BufferedImage(v.largura * e, v.altura * e, BufferedImage.TYPE_INT_RGB);
			for (int x = 0; x < v.largura; x++) {
				for (int y = 0; y < v.altura; y++) {
					Peca pc = v.em(x, y, zc);
					pintar(corte, x, v.altura - 1 - y, e, pc.solida() ? cor(pc, 1) : new Color(0x202830));
				}
			}
			ImageIO.write(corte, "png", pasta().resolve("presidio_" + i + "_corte.png").toFile());
			feitas++;
		}
		System.out.println("[medida] prévias do presídio em " + pasta());
		assertTrue(feitas == 4);
	}
}
