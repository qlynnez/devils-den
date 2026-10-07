package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Cratera;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Objeto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Superficie;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A PRÉVIA DO AEROPORTO vista de cima, um pixel por bloco, sem jogo (para o agente conferir a planta; quem aprova é a foto
 * no jogo): a terra, o asfalto e as placas, as pinturas (os números das cabeceiras, o piano, os chevrons, as marcas do
 * pátio), os lotes dos prédios, as ruas de dentro, o acesso, a cerca, as crateras e a mobília. Um regional e um
 * internacional sintéticos (a cidade ao sul ou a leste). Os PNG vão para a pasta da variável DEVILSDEN_PREVIAS, ou para
 * java.io.tmpdir/devilsden-previas-aeroporto.
 */
class PreviaDoAeroportoTest {
	private static final double[] PESOS = {25, 25, 25, 25};

	@Test
	void desenhaDoisAeroportos() throws IOException {
		Povoados vazio = new Povoados(91, (x, z) -> true);
		Ferrovias semTrem = new Ferrovias(vazio, (x, z) -> 64, Ferrovias.SEM_VULCOES);
		Greide g = new Greide((x, z) -> 64);
		Desgaste d = new Desgaste(vazio);
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path pasta = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-aeroporto");
		Files.createDirectories(pasta);
		Random r = new Random(5);
		for (int k = 0; k < 2; k++) {
			Sitio s;
			do {
				s = PlantaDoAeroportoTest.sintetico(r, vazio);
			} while ((k == 0) != (s.classe() == com.devilsden.ruinas.povoado.Aeroportos.Classe.REGIONAL) || (k == 0) != s.emX());
			PlantaDoAeroporto p = PlantaDoAeroporto.de(s, vazio, semTrem, g, d, PESOS);
			File f = pasta.resolve("aeroporto_" + (k == 0 ? "regional" : "internacional") + ".png").toFile();
			ImageIO.write(desenhar(p), "png", f);
			StringBuilder tipos = new StringBuilder();
			for (Predio q : p.predios()) {
				tipos.append(q.tipo().name().toLowerCase(java.util.Locale.ROOT)).append(' ');
			}
			System.out.println("[medida] prévia: " + f + " (" + p + "; saídas " + java.util.Arrays.toString(p.saidas()) + ", taxiway "
					+ java.util.Arrays.toString(p.taxiway()) + ", prédios: " + tipos + ")");
			assertTrue(f.length() > 0);
		}
	}

	static BufferedImage desenhar(PlantaDoAeroporto p) {
		Sitio s = p.sitio();
		int[] c = s.alcance();
		int w = c[2] - c[0] + 1;
		int h = c[3] - c[1] + 1;
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		for (int x = c[0]; x <= c[2]; x++) {
			for (int z = c[1]; z <= c[3]; z++) {
				int cor = 0x5A5246;
				Superficie f = p.superficie(x, z);
				if (f != null) {
					cor = switch (f.base()) {
						case TERRA -> 0x7A6C55;
						case ASFALTO -> f.rachado() ? 0x4A4A4A : 0x3A3A3C;
						case PLACA -> f.rachado() ? 0x8A877F : 0xA5A29A;
					};
					cor = switch (f.tinta()) {
						case BRANCA -> 0xF0F0EC;
						case AMARELA -> 0xE0B030;
						case FAIXA_EM_X, FAIXA_EM_Z -> 0xC8A040;
						default -> cor;
					};
					if (f.buraco()) {
						cor = 0x202020;
					}
					if (p.duna(x, z, false) > 0.3) {
						cor = 0xB89A6A;
					}
					if (p.cerca(x, z) != null) {
						cor = 0x8EC9F0;
					}
				} else if (p.noChao(x, z)) {
					cor = 0x665C4B;
				}
				int[] cr = p.crateraEm(x, z);
				if (cr != null && cr[0] > 0) {
					cor = 0x151210;
				}
				img.setRGB(x - c[0], z - c[1], cor);
			}
		}
		for (Predio q : p.predios()) {
			int cor = switch (q.tipo()) {
				case TERMINAL -> 0x3070C0;
				case TORRE_DE_CONTROLE -> 0xC03030;
				case HANGAR -> 0x907040;
				case TANQUES -> 0x30A0A0;
				case ESTACIONAMENTO -> 0x505060;
				default -> 0x8040A0;
			};
			for (int x = q.x0(); x <= q.x1(); x++) {
				for (int z = q.z0(); z <= q.z1(); z++) {
					boolean borda = x == q.x0() || x == q.x1() || z == q.z0() || z == q.z1();
					if (borda || (x + z) % 4 == 0) {
						ponto(img, c, x, z, cor);
					}
				}
			}
		}
		for (Trecho t : p.ruas()) {
			linha(img, c, t, 0x202024);
		}
		linha(img, c, p.acesso(), 0x101010);
		for (Objeto o : p.objetos()) {
			ponto(img, c, o.x(), o.z(), switch (o.coisa()) {
				case MASTRO -> 0xFFFF00;
				case LUZ -> 0x00FF00;
				case APROXIMACAO -> 0xFF8000;
				case BIRUTA -> 0xFF0000;
				default -> 0xFF00FF;
			});
		}
		for (Cratera k : p.crateras()) {
			ponto(img, c, (int) Math.floor(k.x()), (int) Math.floor(k.z()), 0xFF3030);
		}
		return img;
	}

	private static void ponto(BufferedImage img, int[] c, int x, int z, int cor) {
		int i = x - c[0];
		int j = z - c[1];
		if (i >= 0 && j >= 0 && i < img.getWidth() && j < img.getHeight()) {
			img.setRGB(i, j, cor);
		}
	}

	private static void linha(BufferedImage img, int[] c, Trecho t, int cor) {
		for (int i = 0; i < t.xs().length; i++) {
			for (int a = -2; a <= 2; a++) {
				ponto(img, c, (int) Math.floor(t.xs()[i]) + a, (int) Math.floor(t.zs()[i]), cor);
				ponto(img, c, (int) Math.floor(t.xs()[i]), (int) Math.floor(t.zs()[i]) + a, cor);
			}
		}
	}
}
