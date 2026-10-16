package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * O DESENHO DO PRESÍDIO (M4A3, 15/10/2026): em 200 sementes e lotes de 30 a 46 de fachada e de 34 a 46 de fundo, a muralha fecha o lote
 * (menos a portaria e os rombos), toda cela tem a porta (de grade ou arrombada) para o corredor livre, a escada chega em todos os andares
 * dos pavilhões, o pátio dos veículos sai livre, nada fica voando depois do projetar (com o estrago e as explosões) e a guarita cabe no
 * canto em todo tamanho.
 */
class PrediosDoPresidioTest {
	static Predio presidio(SplittableRandom r, Frente frente, double estado) {
		int w = PrediosDoPresidio.MINIMO_LARGURA + r.nextInt(17);
		int d = PrediosDoPresidio.MINIMO_FUNDO + r.nextInt(13);
		boolean troca = frente == Frente.LESTE || frente == Frente.OESTE;
		int lx = troca ? d : w;
		int lz = troca ? w : d;
		return new Predio(Tipo.PRESIDIO, 1000, 2000, 1000 + lx - 1, 2000 + lz - 1, 2 + r.nextInt(2), 70, Estilo.CONCRETO, frente, estado,
				r.nextLong());
	}

	@Test
	void aMuralhaFechaOLoteMenosAPortariaEOsRombos() {
		SplittableRandom r = new SplittableRandom(1700);
		int comRombo = 0;
		for (int i = 0; i < 200; i++) {
			int w = PrediosDoPresidio.MINIMO_LARGURA + r.nextInt(17);
			int d = PrediosDoPresidio.MINIMO_FUNDO + r.nextInt(13);
			Volume v = PrediosDoPresidio.desenhar(w, d, 2, 0.5, r.nextLong(), new SplittableRandom(r.nextLong())).volume();
			int m = w / 2;
			List<Integer> buracos = new ArrayList<>();
			int n = 0;
			// o contorno, em ordem: a frente (da esquerda para a direita), o lado direito, o fundo (de volta) e o lado esquerdo
			List<int[]> contorno = new ArrayList<>();
			for (int x = 0; x < w; x++) {
				contorno.add(new int[] {x, PrediosDoPresidio.FRENTE});
			}
			for (int z = PrediosDoPresidio.FRENTE + 1; z < d; z++) {
				contorno.add(new int[] {w - 1, z});
			}
			for (int x = w - 2; x >= 0; x--) {
				contorno.add(new int[] {x, d - 1});
			}
			for (int z = d - 2; z > PrediosDoPresidio.FRENTE; z--) {
				contorno.add(new int[] {0, z});
			}
			for (int[] c : contorno) {
				boolean portaria = c[1] == PrediosDoPresidio.FRENTE && c[0] >= m - 2 && c[0] <= m + 1;
				boolean aberto = !v.em(c[0], 3, c[1]).solida();
				if (aberto && !portaria) {
					assertTrue(c[1] > PrediosDoPresidio.FRENTE, "a frente da muralha aberta fora da portaria em " + c[0] + " (w " + w + ")");
					n++;
				} else if (n > 0) {
					buracos.add(n);
					n = 0;
				}
			}
			if (n > 0) {
				buracos.add(n);
			}
			assertTrue(buracos.size() <= 2, "mais de dois rombos: " + buracos);
			// dois rombos podem cair lado a lado: no máximo 2 x 5 abertos
			assertTrue(buracos.stream().mapToInt(Integer::intValue).sum() <= 10, "rombos demais: " + buracos);
			comRombo += buracos.isEmpty() ? 0 : 1;
		}
		System.out.printf("[medida] presídios com rombo: %d de 200%n", comRombo);
		assertTrue(comRombo > 40 && comRombo < 120, "rombos: " + comRombo);
	}

	@Test
	void todaCelaTemAPortaParaOCorredorEAEscadaChegaEmTodoAndar() {
		SplittableRandom r = new SplittableRandom(1701);
		int celas = 0;
		int arrombadas = 0;
		for (int i = 0; i < 200; i++) {
			int d = PrediosDoPresidio.MINIMO_FUNDO + r.nextInt(13);
			int andares = 2 + r.nextInt(2);
			int z0 = PrediosDoPresidio.PAVILHOES_Z0;
			int z1 = d - 2;
			Volume v = new Volume(16, andares * Predio.ALTURA_DO_ANDAR + 4, d);
			PrediosDoPresidio.pavilhao(v, 1, z0, z1, andares, 0.3, new SplittableRandom(r.nextLong()));
			int x0 = 1;
			for (int f = 0; f < andares; f++) {
				int base = f * Predio.ALTURA_DO_ANDAR;
				for (int z = z0 + 2; z + 2 <= z1 - 5; z += 4) {
					for (int grade : new int[] {x0 + 4, x0 + 8}) {
						Peca porta = v.em(grade, base + 1, z);
						assertTrue(porta == Peca.AR || porta == Peca.GRADE_Z, "a porta da cela em z " + z + " é " + porta);
						int corredor = grade == x0 + 4 ? x0 + 5 : x0 + 7;
						assertTrue(!v.em(corredor, base + 1, z).solida() || v.em(corredor, base + 1, z).escada(), "o corredor fechado em z " + z);
						int dentro = grade == x0 + 4 ? x0 + 2 : x0 + 10;
						assertEquals(Peca.AR, v.em(dentro, base + 1, z), "a cela cheia em z " + z);
						celas++;
						arrombadas += porta == Peca.AR ? 1 : 0;
					}
				}
			}
			assertTrue(celas > 0);
			for (int k = 1; k < andares; k++) {
				int nivel = k * Predio.ALTURA_DO_ANDAR;
				boolean chega = false;
				for (int x = 0; x < v.largura; x++) {
					for (int z = 0; z < v.profundidade; z++) {
						chega |= v.em(x, nivel, z).escada();
					}
				}
				assertTrue(chega, "a escada não chega no nível " + nivel + " (fundo " + d + ")");
			}
		}
		System.out.printf("[medida] celas: %d, arrombadas: %d (%.0f%%)%n", celas, arrombadas, 100.0 * arrombadas / celas);
		assertTrue(arrombadas > 0.1 * celas && arrombadas < 0.5 * celas);
	}

	@Test
	void oPatioDosVeiculosSaiLivreEAGuaritaCabe() {
		SplittableRandom r = new SplittableRandom(1702);
		for (int i = 0; i < 200; i++) {
			int w = PrediosDoPresidio.MINIMO_LARGURA + r.nextInt(17);
			int d = PrediosDoPresidio.MINIMO_FUNDO + r.nextInt(13);
			Volume v = PrediosDoPresidio.desenhar(w, d, 3, r.nextDouble(), r.nextLong(), new SplittableRandom(r.nextLong())).volume();
			for (int x = 2; x <= w - 3; x++) {
				for (int z = PrediosDoPresidio.PATIO_Z0; z <= PrediosDoPresidio.PATIO_Z1; z++) {
					assertTrue(v.em(x, 0, z).solida(), "o pátio sem chão em " + x + ", " + z);
					for (int y = 1; y < v.altura; y++) {
						assertTrue(!v.em(x, y, z).solida(), "uma peça no pátio dos veículos: " + v.em(x, y, z) + " em " + x + ", " + y + ", " + z);
					}
				}
			}
			// as guaritas: o holofote (ou o toco) só nos cantos, dentro do lote
			for (int x = 0; x < w; x++) {
				for (int z = 0; z < d; z++) {
					for (int y = 0; y < v.altura; y++) {
						if (v.em(x, y, z) == Peca.HOLOFOTE) {
							boolean canto = (x < PrediosDoPresidio.GUARITA || x >= w - PrediosDoPresidio.GUARITA)
									&& (z >= d - PrediosDoPresidio.GUARITA || z < PrediosDoPresidio.FRENTE + PrediosDoPresidio.GUARITA);
							assertTrue(canto, "o holofote fora do canto em " + x + ", " + z);
						}
					}
				}
			}
		}
	}

	@Test
	void nadaFicaVoandoDepoisDoProjetar() {
		SplittableRandom r = new SplittableRandom(1703);
		for (int i = 0; i < 120; i++) {
			Predio p = presidio(r, Frente.values()[i % 4], 0.1 + 0.85 * r.nextDouble());
			List<Explosao> explosoes = r.nextBoolean() ? List.of()
					: List.of(new Explosao(p.x0() + r.nextInt(30), 72 + r.nextInt(10), p.z0() + r.nextInt(30), 6 + r.nextInt(8)));
			Volume v = Arquiteto.projetar(p, explosoes);
			assertEquals(0, soltas(v), "peças soltas no presídio " + p);
		}
	}

	@Test
	void oPatioNoMundoCaiNoAsfaltoDoDesenho() {
		SplittableRandom r = new SplittableRandom(1704);
		for (int i = 0; i < 80; i++) {
			Predio p = presidio(r, Frente.values()[i % 4], 0.97);
			Volume v = Arquiteto.desenhoCru(p).volume();
			int[] patio = PrediosDoPresidio.patioDosVeiculos(p);
			assertTrue(p.contem(patio[0], patio[1]) && p.contem(patio[2], patio[3]), "o pátio fora do lote");
			for (int x = patio[0]; x <= patio[2]; x++) {
				for (int z = patio[1]; z <= patio[3]; z++) {
					Peca chao = v.em(x - p.x0(), 0, z - p.z0());
					assertTrue(chao == Peca.ASFALTO || chao == Peca.CHAO, "o pátio no mundo cai em " + chao + " (" + p.frente() + ")");
					assertTrue(!v.em(x - p.x0(), 1, z - p.z0()).solida(), "o pátio no mundo com peça (" + p.frente() + ")");
				}
			}
			int comprido = patio[4] == 0 ? patio[2] - patio[0] : patio[3] - patio[1];
			int curto = patio[4] == 0 ? patio[3] - patio[1] : patio[2] - patio[0];
			assertTrue(comprido > curto, "o eixo do pátio trocado");
		}
	}

	/** Toda peça sólida está ligada ao chão (y 0) pelas seis faces (o mesmo do ArquitetoTest). */
	static int soltas(Volume v) {
		boolean[] preso = new boolean[v.largura * v.altura * v.profundidade];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (v.em(x, 0, z).solida()) {
					preso[z * v.largura + x] = true;
					fila.add(new int[] {x, 0, z});
				}
			}
		}
		int[][] vizinhos = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] n : vizinhos) {
				int x = c[0] + n[0];
				int y = c[1] + n[1];
				int z = c[2] + n[2];
				if (v.dentro(x, y, z) && v.em(x, y, z).solida() && !preso[(y * v.profundidade + z) * v.largura + x]) {
					preso[(y * v.profundidade + z) * v.largura + x] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		int soltas = 0;
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z).solida() && !preso[(y * v.profundidade + z) * v.largura + x]) {
						soltas++;
					}
				}
			}
		}
		return soltas;
	}
}
