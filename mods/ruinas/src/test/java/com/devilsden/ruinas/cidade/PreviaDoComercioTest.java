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
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A PRÉVIA DO COMÉRCIO (a ressalva 5 do dono, 17/10/2026), sem jogo: para 3 bancos, 3 oficinas e 3 feiras (o projetar inteiro, com o
 * estrago), a PLANTA DE CIMA (a peça mais alta de cada coluna, mais clara quanto mais alta), a FACHADA (da rua), o CORTE atravessado no
 * meio e o TÉRREO (a fatia do y 1: o balcão, o cofre, os caixas, o fosso, o elevador, as bancas); e o MAPA de uma vila com a feira, o
 * banco e a oficina (os lotes pintados pelo tipo). É para o agente conferir a geometria; quem aprova é a foto no jogo. Os PNG vão para
 * DEVILSDEN_PREVIAS (ou java.io.tmpdir/devilsden-previas-comercio).
 */
class PreviaDoComercioTest {
	private static final Map<Peca, Color> CORES = new EnumMap<>(Peca.class);

	static {
		for (Peca p : Peca.values()) {
			CORES.put(p, new Color(0x9A9A9A));
		}
		CORES.put(Peca.CHAO, new Color(0xB08A5A));
		CORES.put(Peca.CALCADA, new Color(0xC8C4BC));
		CORES.put(Peca.CONCRETO, new Color(0xA0A0A0));
		CORES.put(Peca.PISO, new Color(0xB8B0A0));
		CORES.put(Peca.PAREDE, new Color(0xD8C8B0));
		CORES.put(Peca.PAREDE_GASTA, new Color(0xC0B098));
		CORES.put(Peca.BASE, new Color(0x808080));
		CORES.put(Peca.PILAR, new Color(0x707070));
		CORES.put(Peca.LAJE, new Color(0xB0B0B0));
		CORES.put(Peca.TELHADO, new Color(0x8A8A8A));
		CORES.put(Peca.CHAPA, new Color(0x7A5A48));
		CORES.put(Peca.PEDRA_LISA, new Color(0xD8D8D0));
		CORES.put(Peca.VIDRO_X, new Color(0x9AC8D8));
		CORES.put(Peca.VIDRO_Z, new Color(0x9AC8D8));
		CORES.put(Peca.VIDRO_QUEBRADO_X, new Color(0x7AA8B8));
		CORES.put(Peca.VIDRO_QUEBRADO_Z, new Color(0x7AA8B8));
		CORES.put(Peca.VIDRO_FUME, new Color(0x4A5A6A));
		CORES.put(Peca.GRADE_Z, new Color(0x6A3A20));
		CORES.put(Peca.GRADE_X, new Color(0x6A3A20));
		CORES.put(Peca.PAINEL_AZUL, new Color(0x2C3E86));
		CORES.put(Peca.PAINEL_VERMELHO, new Color(0xA02A2A));
		CORES.put(Peca.PAINEL_AMARELO, new Color(0xC8A030));
		CORES.put(Peca.PAINEL_VERDE, new Color(0x3A7A4A));
		CORES.put(Peca.PAINEL_BRANCO, new Color(0xE8E8E8));
		CORES.put(Peca.CAIXA_ELETRONICO, new Color(0x303848));
		CORES.put(Peca.PORTA_DO_COFRE, new Color(0xE0E0F0));
		CORES.put(Peca.GAVETAS_DO_COFRE, new Color(0x605848));
		CORES.put(Peca.FOSSO, new Color(0x101010));
		CORES.put(Peca.FOSSO_DEGRAU, new Color(0x303030));
		CORES.put(Peca.ELEVADOR, new Color(0xC03020));
		CORES.put(Peca.PORTAO, new Color(0x4A5A7A));
		CORES.put(Peca.PORTAO_AMASSADO, new Color(0x6A5A5A));
		CORES.put(Peca.BANCA, new Color(0x8A6A40));
		CORES.put(Peca.BANCA_TOMBADA, new Color(0x6A5030));
		CORES.put(Peca.CAIXOTES, new Color(0xB89060));
		CORES.put(Peca.LONA_AZUL, new Color(0x46627F));
		CORES.put(Peca.LONA_LARANJA, new Color(0xB2703C));
		CORES.put(Peca.LONA_VERDE, new Color(0x547650));
		CORES.put(Peca.LONA_AMARELA, new Color(0xBAA054));
		CORES.put(Peca.LONA_VERMELHA, new Color(0x964238));
		CORES.put(Peca.TOLDO_VERMELHO, new Color(0xD04040));
		CORES.put(Peca.TOLDO_VERDE, new Color(0x40A040));
		CORES.put(Peca.TOLDO_AZUL, new Color(0x4060C0));
		CORES.put(Peca.POSTE, new Color(0x3A3A70));
		CORES.put(Peca.TRONCO, new Color(0x5A3A20));
		CORES.put(Peca.PNEUS, new Color(0x202020));
		CORES.put(Peca.TAMBOR, new Color(0x2A6A3A));
		CORES.put(Peca.ENTULHO, new Color(0x7A6A5A));
		CORES.put(Peca.ENTULHO_LAJE, new Color(0x8A7A6A));
		CORES.put(Peca.BAU, new Color(0xC08020));
		CORES.put(Peca.BARRIL, new Color(0xA06020));
		CORES.put(Peca.VIGA_X, new Color(0x5A5A6A));
		CORES.put(Peca.VIGA_Z, new Color(0x5A5A6A));
		CORES.put(Peca.VIGA_Y, new Color(0x5A5A6A));
		CORES.put(Peca.PALLET_PILHA, new Color(0xA08050));
		CORES.put(Peca.PALLET_VAZIO, new Color(0xA08050));
		CORES.put(Peca.LAJE_DE_CONCRETO, new Color(0xB8B8B8));
	}

	private static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-comercio");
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

	private static void pintar(BufferedImage img, int u, int v, int escala, Color c) {
		for (int a = 0; a < escala; a++) {
			for (int b = 0; b < escala; b++) {
				img.setRGB(u * escala + a, v * escala + b, c.getRGB());
			}
		}
	}

	private static void salvar(Volume v, String nome) throws IOException {
		int e = 10;
		BufferedImage cima = new BufferedImage(v.largura * e, v.profundidade * e, BufferedImage.TYPE_INT_RGB);
		BufferedImage terreo = new BufferedImage(v.largura * e, v.profundidade * e, BufferedImage.TYPE_INT_RGB);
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
				Peca t = v.em(x, 1, z);
				Peca chao = v.em(x, 0, z);
				pintar(terreo, x, z, e, t.solida() ? cor(t, 1) : chao.solida() ? cor(chao, 0.55) : new Color(0x101010));
			}
		}
		ImageIO.write(cima, "png", pasta().resolve(nome + "_cima.png").toFile());
		ImageIO.write(terreo, "png", pasta().resolve(nome + "_terreo.png").toFile());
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
		ImageIO.write(frente, "png", pasta().resolve(nome + "_fachada.png").toFile());
		int zc = v.profundidade * 2 / 3;
		BufferedImage corte = new BufferedImage(v.largura * e, v.altura * e, BufferedImage.TYPE_INT_RGB);
		for (int x = 0; x < v.largura; x++) {
			for (int y = 0; y < v.altura; y++) {
				Peca pc = v.em(x, y, zc);
				pintar(corte, x, v.altura - 1 - y, e, pc.solida() ? cor(pc, 1) : new Color(0x202830));
			}
		}
		ImageIO.write(corte, "png", pasta().resolve(nome + "_corte.png").toFile());
	}

	@Test
	void osDesenhosDeCimaDaFachadaEDoTerreo() throws IOException {
		SplittableRandom r = new SplittableRandom(51710);
		int feitas = 0;
		for (Tipo t : new Tipo[] {Tipo.BANCO, Tipo.OFICINA, Tipo.FEIRA}) {
			for (int i = 0; i < 3; i++) {
				Predio p = PrediosDoComercioTest.predio(t, r, Frente.NORTE, 0.45 + 0.2 * i);
				salvar(Arquiteto.projetar(p, List.of()), t.name().toLowerCase(java.util.Locale.ROOT) + "_" + i);
				feitas++;
			}
		}
		System.out.println("[medida] prévias do comércio em " + pasta());
		assertTrue(feitas == 9);
	}

	@Test
	void oMapaDeUmaVilaComAFeira() throws IOException {
		Povoados povoados = new Povoados(77, (x, z) -> false);
		Greide g = new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
		PlantaDaVila achada = null;
		for (int i = 0; i < 400 && achada == null; i++) {
			Povoado v = new Povoado(Povoados.Tipo.VILA, 1000 + (i % 17) * 4096, 2000 + (i / 17) * 4096, 120 + i % 31, 9100L + i * 71L);
			PlantaDaVila p = PlantaDaVila.de(v, povoados, g, List.of(), new double[] {25, 25, 25, 25});
			boolean feira = p.predios().stream().anyMatch(q -> q.tipo() == Tipo.FEIRA);
			boolean banco = p.predios().stream().anyMatch(q -> q.tipo() == Tipo.BANCO);
			boolean oficina = p.predios().stream().anyMatch(q -> q.tipo() == Tipo.OFICINA);
			if (feira && banco && oficina) {
				achada = p;
			}
		}
		assertTrue(achada != null, "nenhuma vila com a feira, o banco e a oficina");
		Povoado v = achada.vila();
		int lado = 2 * v.raio() + 20;
		int e = 3;
		BufferedImage img = new BufferedImage(lado * e, lado * e, BufferedImage.TYPE_INT_RGB);
		for (int x = 0; x < lado; x++) {
			for (int z = 0; z < lado; z++) {
				pintar(img, x, z, e, new Color(0xD8CCB0));
			}
		}
		Map<Tipo, Color> tipos = Map.of(Tipo.BANCO, new Color(0x2040C0), Tipo.OFICINA, new Color(0xC03020), Tipo.FEIRA, new Color(0xE0A020),
				Tipo.PRACA, new Color(0xB0B0B0));
		for (Predio p : achada.predios()) {
			Color c = tipos.getOrDefault(p.tipo(), p.tipo().estabelecimento() ? new Color(0x806080) : new Color(0x907860));
			for (int x = p.x0(); x <= p.x1(); x++) {
				for (int z = p.z0(); z <= p.z1(); z++) {
					int u = x - v.x() + lado / 2;
					int w = z - v.z() + lado / 2;
					if (u >= 0 && w >= 0 && u < lado && w < lado) {
						pintar(img, u, w, e, c);
					}
				}
			}
		}
		ImageIO.write(img, "png", pasta().resolve("vila_com_feira.png").toFile());
		System.out.println("[medida] o mapa da vila " + v + " com a feira, o banco e a oficina em " + pasta());
	}
}
