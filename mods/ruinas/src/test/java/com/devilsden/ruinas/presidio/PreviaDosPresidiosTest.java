package com.devilsden.ruinas.presidio;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A PRÉVIA DO PRESÍDIO FORA DA CIDADE (17/10/2026), sem o jogo: de CIMA, 2 px por bloco, uma janela de LADO blocos em volta de 3 presídios
 * do mundo de teste 11: o chão natural (o relevo de mentira, sombreado pela altura), a CIDADE (o círculo, as ruas e os lotes da planta dela),
 * as RODOVIAS, o CHÃO do presídio (a mistura, o talude e o acesso de asfalto até a rodovia) e o PRÉDIO do sítio (o projetar inteiro: a cerca de
 * fora, a faixa, a esplanada, o miolo), com as peças do bloqueio e as viaturas dele por cima. É para o agente conferir se o presídio lê
 * como isolado, na franja da cidade; quem aprova é a foto no jogo. Os PNG vão para DEVILSDEN_PREVIAS (ou java.io.tmpdir/devilsden-previas-
 * presidio).
 */
class PreviaDosPresidiosTest {
	static final int LADO = 640;
	static final int PX = 2;

	static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-presidio");
		Files.createDirectories(p);
		return p;
	}

	@Test
	void oPresidioNaFranjaDaCidadeVistoDeCima() throws IOException {
		MundoDoPresidio w = MundoDoPresidio.de(PresidiosTest.SAIS[0]);
		List<PlantaDoPresidio> plantas = w.plantas();
		int feitas = 0;
		for (int i = 0; i < plantas.size() && feitas < 3; i += Math.max(1, plantas.size() / 3)) {
			PlantaDoPresidio p = plantas.get(i);
			File f = pasta().resolve("presidio_sitio_" + feitas + ".png").toFile();
			ImageIO.write(cima(w, p), "png", f);
			System.out.println("[medida] prévia: " + f + " (" + p + ")");
			assertTrue(f.length() > 0);
			feitas++;
		}
		assertTrue(feitas == 3);
	}

	static BufferedImage cima(MundoDoPresidio w, PlantaDoPresidio p) {
		Predio pr = p.predio();
		Povoado c = p.cidade();
		// a janela: o meio entre o presídio e a borda da cidade mais perto dele
		double mx = (pr.x0() + pr.x1() + 1) / 2.0;
		double mz = (pr.z0() + pr.z1() + 1) / 2.0;
		double dx = c.x() - mx;
		double dz = c.z() - mz;
		double d = Math.hypot(dx, dz);
		int x0 = (int) Math.floor(mx + dx / d * 120 - LADO / 2.0);
		int z0 = (int) Math.floor(mz + dz / d * 120 - LADO / 2.0);
		BufferedImage img = new BufferedImage(LADO * PX, LADO * PX, BufferedImage.TYPE_INT_RGB);
		PlantaDaMetropole cidade = w.rodovias.plantaDaMetropole(c);
		Volume v = w.rodovias.volume(pr, List.of());
		List<Trecho> rodovias = w.rodovias.povoados().trechosPerto(x0, z0, x0 + LADO, z0 + LADO, 16);
		for (int ix = 0; ix < LADO; ix++) {
			for (int iz = 0; iz < LADO; iz++) {
				int x = x0 + ix;
				int z = z0 + iz;
				int cor = chao(RelevoDeMentira.chao(x, z));
				if (c.distancia(x + 0.5, z + 0.5) <= c.raio() + PlantaDaMetropole.FORA_DO_CHAO) {
					cor = 0xB8B4AA;
				}
				PlantaDoPresidio.Chao ch = p.chao(x, z);
				if (ch == PlantaDoPresidio.Chao.MISTURA || ch == PlantaDoPresidio.Chao.TALUDE) {
					cor = escurecer(cor, 1.08);
				} else if (ch == PlantaDoPresidio.Chao.ACESSO) {
					cor = 0x34343A;
				}
				pintar(img, ix, iz, cor);
			}
		}
		// a cidade: os lotes e as ruas; as rodovias
		for (Predio o : cidade.predios()) {
			retanguloCheio(img, x0, z0, o.x0(), o.z0(), o.x1(), o.z1(), o.andares() >= 8 ? 0x8A7F70 : 0xC9B99A);
		}
		for (Trecho t : cidade.ruas()) {
			linha(img, x0, z0, t, t.via().meiaPista, 0x4A4A50);
		}
		for (Trecho t : rodovias) {
			if (!t.rua() && !t.ferrovia()) {
				linha(img, x0, z0, t, Povoados.Via.RODOVIA.meiaPista, 0x2A2A2E);
			}
		}
		// o prédio do sítio: a peça mais alta de cada coluna, mais clara quanto mais alta
		for (int lx = 0; lx < v.largura; lx++) {
			for (int lz = 0; lz < v.profundidade; lz++) {
				for (int y = v.altura - 1; y >= 0; y--) {
					Peca pc = v.em(lx, y, lz);
					if (pc.solida()) {
						pintar(img, pr.x0() + lx - x0, pr.z0() + lz - z0, escurecer(cor(pc), 0.7 + 0.6 * y / v.altura));
						break;
					}
				}
			}
		}
		PrediosDoPresidio.Bloqueio b = PrediosDoPresidio.bloqueio(pr);
		for (Sinalizacao.Bloco k : b.pecas()) {
			pintar(img, k.x() - x0, k.z() - z0, k.coisa() == Sinalizacao.Coisa.CONE ? 0xF07A20 : 0xF0F0F0);
		}
		for (PrediosDoPresidio.Veiculo q : b.viaturas()) {
			pintar(img, (int) Math.floor(q.x()) - x0, (int) Math.floor(q.z()) - z0, 0x2040A0);
		}
		return img;
	}

	static int chao(int y) {
		double f = Math.max(0.5, Math.min(1.3, 0.75 + (y - 64) * 0.02));
		return escurecer(0x9A8A6A, f);
	}

	static int cor(Peca p) {
		return switch (p) {
			case CHAO -> 0xA89670;
			case ASFALTO -> 0x3C3C40;
			case VAGA -> 0xD8D8D0;
			case CONCRETO, LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, PISO -> 0xA8A8A8;
			case PAREDE, BASE, PILAR -> 0xC8B8A0;
			case ALAMBRADO -> 0x6A7A6A;
			case POSTE, CANO, TOCO_DO_POSTE -> 0x3A3A70;
			case CONCERTINA -> 0xE0E0F0;
			case HOLOFOTE -> 0xF0E040;
			case QUADRA, QUADRA_FAIXA -> 0x4A7A8A;
			case ENTULHO, ENTULHO_LAJE -> 0x7A6A5A;
			case GRADE_X, GRADE_Z -> 0x6A3A20;
			default -> 0x9A9A9A;
		};
	}

	static int escurecer(int cor, double f) {
		int r = (int) Math.min(255, ((cor >> 16) & 255) * f);
		int g = (int) Math.min(255, ((cor >> 8) & 255) * f);
		int b = (int) Math.min(255, (cor & 255) * f);
		return r << 16 | g << 8 | b;
	}

	static void pintar(BufferedImage img, int ix, int iz, int cor) {
		if (ix < 0 || iz < 0 || ix >= LADO || iz >= LADO) {
			return;
		}
		for (int a = 0; a < PX; a++) {
			for (int b = 0; b < PX; b++) {
				img.setRGB(ix * PX + a, iz * PX + b, cor);
			}
		}
	}

	static void retanguloCheio(BufferedImage img, int x0, int z0, int ax0, int az0, int ax1, int az1, int cor) {
		for (int x = Math.max(ax0, x0); x <= Math.min(ax1, x0 + LADO - 1); x++) {
			for (int z = Math.max(az0, z0); z <= Math.min(az1, z0 + LADO - 1); z++) {
				pintar(img, x - x0, z - z0, cor);
			}
		}
	}

	/** O trecho com a meia largura, pintado a cada meio bloco. */
	static void linha(BufferedImage img, int x0, int z0, Trecho t, double meia, int cor) {
		for (double s = 0; s <= t.comprimento(); s += 0.5) {
			double[] m = Povoados.pontoNaEstacao(t, s);
			double[] dir = Povoados.direcaoNaEstacao(t, s);
			for (double l = -meia; l <= meia; l += 0.5) {
				int x = (int) Math.floor(m[0] - dir[1] * l);
				int z = (int) Math.floor(m[1] + dir[0] * l);
				pintar(img, x - x0, z - z0, cor);
			}
		}
	}

	@Test
	void aMedidaDaFranja() {
		MundoDoPresidio w = MundoDoPresidio.de(PresidiosTest.SAIS[0]);
		int n = 0;
		double soma = 0;
		for (PlantaDoPresidio p : w.plantas()) {
			Povoado c = p.cidade();
			soma += p.sitio().distanciaAoNucleo(c.x() + 0.5, c.z() + 0.5) - c.raio();
			n++;
		}
		System.out.printf(Locale.ROOT, "[medida] da borda da cidade até a cerca de fora: %.0f blocos em média em %d presídios%n", soma / Math.max(1, n), n);
		assertTrue(n > 0);
	}
}
