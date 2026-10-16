package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Sinalizacao;

/**
 * O DESENHO DO PRESÍDIO (M4A3, 15/10/2026; o sítio fora da cidade desde 16/10/2026): em 200 sementes, o MIOLO (o presídio murado de
 * antes) sai igual, bloco a bloco, ao desenho do M4A3 com o mesmo sorteio, e o sorteio do prédio segue igual para o estrago; a muralha
 * fecha o miolo (menos a portaria e os rombos), toda cela tem a porta (de grade ou arrombada) para o corredor livre, a escada chega em todos
 * os andares dos pavilhões, o pátio dos veículos sai livre, a guarita cabe no canto em todo tamanho; a CERCA DE FORA fecha o lote menos o
 * portão e os rasgos (que ficam na frente dos rombos); a FAIXA DE SEGURANÇA e a pista da ESPLANADA ficam livres; o BLOQUEIO POLICIAL e os
 * carros da esplanada caem no asfalto livre do desenho; e nada fica voando depois do projetar (com o estrago e as explosões).
 */
class PrediosDoPresidioTest {
	/** Um presídio (o lote do sítio inteiro) com o miolo sorteado no tamanho do Presidios (34 a 50 de fachada, 38 a 52 de fundo). */
	static Predio presidio(SplittableRandom r, Frente frente, double estado) {
		int w = PrediosDoPresidio.largura(34 + 2 * r.nextInt(9));
		int d = PrediosDoPresidio.fundo(38 + 2 * r.nextInt(8));
		boolean troca = frente == Frente.LESTE || frente == Frente.OESTE;
		int lx = troca ? d : w;
		int lz = troca ? w : d;
		return new Predio(Tipo.PRESIDIO, 1000, 2000, 1000 + lx - 1, 2000 + lz - 1, 2 + r.nextInt(2), 70, Estilo.CONCRETO, frente, estado,
				r.nextLong());
	}

	@Test
	void oMioloEODesenhoDeAntesEOSorteioSegueIgual() {
		SplittableRandom r = new SplittableRandom(1705);
		int celulas = 0;
		for (int i = 0; i < 200; i++) {
			int wm = 34 + 2 * r.nextInt(9);
			int dm = 38 + 2 * r.nextInt(8);
			int andares = 2 + r.nextInt(2);
			double estado = r.nextDouble();
			long semente = r.nextLong();
			long sorteio = r.nextLong();
			SplittableRandom a = new SplittableRandom(sorteio);
			SplittableRandom b = new SplittableRandom(sorteio);
			Volume todo = PrediosDoPresidio.desenhar(PrediosDoPresidio.largura(wm), PrediosDoPresidio.fundo(dm), andares, estado, semente, a).volume();
			Volume antes = PrediosDoPresidio.miolo(wm, dm, andares, estado, semente, b).volume();
			for (int y = 0; y < antes.altura; y++) {
				for (int z = 0; z < dm; z++) {
					for (int x = 0; x < wm; x++) {
						int fx = PrediosDoPresidio.FAIXA + x;
						int fz = PrediosDoPresidio.ESPLANADA + z;
						assertEquals(antes.em(x, y, z), todo.em(fx, y, fz), "o miolo mudou em " + x + ", " + y + ", " + z);
						assertEquals(antes.rumo(x, y, z), todo.rumo(fx, y, fz), "o rumo do miolo mudou em " + x + ", " + y + ", " + z);
						celulas++;
					}
				}
			}
			assertEquals(b.nextLong(), a.nextLong(), "o sorteio do prédio não segue igual para o estrago");
		}
		System.out.printf("[medida] o miolo igual ao desenho de antes em 200 presídios (%d células)%n", celulas);
	}

	@Test
	void aMuralhaFechaOMioloMenosAPortariaEOsRombos() {
		SplittableRandom r = new SplittableRandom(1700);
		int comRombo = 0;
		for (int i = 0; i < 200; i++) {
			int w = PrediosDoPresidio.MINIMO_LARGURA + r.nextInt(21);
			int d = PrediosDoPresidio.MINIMO_FUNDO + r.nextInt(19);
			Volume v = PrediosDoPresidio.miolo(w, d, 2, 0.5, r.nextLong(), new SplittableRandom(r.nextLong())).volume();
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
			int d = PrediosDoPresidio.MINIMO_FUNDO + r.nextInt(19);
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
			int w = PrediosDoPresidio.MINIMO_LARGURA + r.nextInt(21);
			int d = PrediosDoPresidio.MINIMO_FUNDO + r.nextInt(19);
			Volume v = PrediosDoPresidio.miolo(w, d, 3, r.nextDouble(), r.nextLong(), new SplittableRandom(r.nextLong())).volume();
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

	// ============================================================================================== o sítio de fora (16/10/2026)
	@Test
	void aCercaDeForaFechaOLoteMenosOPortaoEOsRasgos() {
		SplittableRandom r = new SplittableRandom(1706);
		int comRasgo = 0;
		int comRombo = 0;
		int rombosComRasgo = 0;
		int rombosTodos = 0;
		for (int i = 0; i < 200; i++) {
			int wm = 34 + 2 * r.nextInt(9);
			int dm = 38 + 2 * r.nextInt(8);
			int w = PrediosDoPresidio.largura(wm);
			int d = PrediosDoPresidio.fundo(dm);
			long semente = r.nextLong();
			long sorteio = r.nextLong();
			Volume v = PrediosDoPresidio.desenhar(w, d, 2, 0.5, semente, new SplittableRandom(sorteio)).volume();
			Volume miolo = PrediosDoPresidio.miolo(wm, dm, 2, 0.5, semente, new SplittableRandom(sorteio)).volume();
			List<int[]> rombos = PrediosDoPresidio.rombos(miolo, wm, dm);
			comRombo += rombos.isEmpty() ? 0 : 1;
			int m = w / 2;
			int rasgos = 0;
			for (int x = 0; x < w; x++) {
				for (int z = 0; z < d; z++) {
					boolean borda = x == 0 || x == w - 1 || z == 0 || z == d - 1;
					if (!borda) {
						continue;
					}
					boolean portao = z == 0 && x >= m - PrediosDoPresidio.MEIO_ACESSO && x <= m + PrediosDoPresidio.MEIO_ACESSO;
					Peca p = v.em(x, 2, z);
					if (portao) {
						assertTrue(!p.solida(), "o portão de fora fechado em " + x);
						continue;
					}
					if (p.solida()) {
						assertTrue(p == Peca.ALAMBRADO || p == Peca.POSTE, "a cerca de fora com " + p);
						continue;
					}
					// o rasgo: nunca na frente, na esplanada nem nos cantos (os postes ficam)
					assertTrue(z > PrediosDoPresidio.ESPLANADA && z < d - 1 || z == d - 1 && x > 0 && x < w - 1,
							"a cerca rasgada na frente, na esplanada ou no canto em " + x + ", " + z);
					rasgos++;
				}
			}
			// a fuga atravessou a cerca: cada rombo da muralha tem o rasgo na frente dele, a até 3 blocos
			for (int[] rb : rombos) {
				rombosTodos++;
				int ao = rb[0] == 0 ? rb[1] + PrediosDoPresidio.FAIXA : rb[1] + PrediosDoPresidio.ESPLANADA;
				boolean achou = false;
				for (int k = -3; k <= 3; k++) {
					int x = rb[0] == 0 ? ao + k : rb[0] == 1 ? 0 : w - 1;
					int z = rb[0] == 0 ? d - 1 : ao + k;
					achou |= v.dentro(x, 2, z) && !v.em(x, 2, z).solida();
				}
				rombosComRasgo += achou ? 1 : 0;
			}
			comRasgo += rasgos > 0 ? 1 : 0;
		}
		System.out.printf("[medida] a cerca de fora: rasgada em %d de 200 (com rombo na muralha: %d); rombos com o rasgo da cerca na frente: %d de %d%n",
				comRasgo, comRombo, rombosComRasgo, rombosTodos);
		assertEquals(rombosTodos, rombosComRasgo, "um rombo da muralha sem o rasgo da cerca na frente");
		assertTrue(comRasgo >= comRombo && comRasgo < 200, "rasgos: " + comRasgo);
	}

	@Test
	void aFaixaEAPistaDaEsplanadaFicamLivres() {
		SplittableRandom r = new SplittableRandom(1707);
		for (int i = 0; i < 200; i++) {
			int w = PrediosDoPresidio.largura(34 + 2 * r.nextInt(9));
			int d = PrediosDoPresidio.fundo(38 + 2 * r.nextInt(8));
			Volume v = PrediosDoPresidio.desenhar(w, d, 3, r.nextDouble(), r.nextLong(), new SplittableRandom(r.nextLong())).volume();
			int m = w / 2;
			Set<Long> torres = new HashSet<>();
			for (int[] t : new int[][] {{2, 2}, {w - 3, 2}, {2, d - 3}, {w - 3, d - 3}}) {
				torres.add(((long) t[0] << 32) | t[1]);
			}
			for (int x = 1; x < w - 1; x++) {
				for (int z = 1; z < d - 1; z++) {
					boolean faixa = x < PrediosDoPresidio.FAIXA || x >= w - PrediosDoPresidio.FAIXA || z >= d - PrediosDoPresidio.FAIXA;
					boolean pista = z < PrediosDoPresidio.ESPLANADA && x >= m - PrediosDoPresidio.MEIO_ACESSO && x <= m + PrediosDoPresidio.MEIO_ACESSO;
					if (!(faixa && z >= PrediosDoPresidio.ESPLANADA || pista) || torres.contains(((long) x << 32) | z)) {
						continue;
					}
					for (int y = 1; y < v.altura; y++) {
						Peca p = v.em(x, y, z);
						// na pista, só o braço do poste de luz da beira (o cano e a luminária, no alto)
						boolean braco = pista && (p == Peca.CANO || p == Peca.LUMINARIA) && y >= 4;
						assertTrue(!p.solida() || braco, (pista ? "a pista" : "a faixa") + " com " + p + " em " + x + ", " + y + ", " + z);
					}
					assertTrue(v.em(x, 0, z).solida(), "sem chão em " + x + ", " + z);
				}
			}
		}
	}

	@Test
	void oBloqueioEOsCarrosDaEsplanadaCaemNoAsfaltoLivre() {
		SplittableRandom r = new SplittableRandom(1708);
		int pecas = 0;
		int cones = 0;
		int cavaletes = 0;
		int comBarreira = 0;
		int viaturas = 0;
		int estacionados = 0;
		int n = 160;
		for (int i = 0; i < n; i++) {
			Predio p = presidio(r, Frente.values()[i % 4], 0.97);
			Volume v = Arquiteto.desenhoCru(p).volume();
			PrediosDoPresidio.Bloqueio b = PrediosDoPresidio.bloqueio(p);
			Set<Long> colunas = new HashSet<>();
			boolean barreira = false;
			for (Sinalizacao.Bloco k : b.pecas()) {
				assertTrue(colunas.add(((long) k.x() << 32) ^ (k.z() & 0xFFFFFFFFL)), "duas peças na mesma coluna");
				assertTrue(p.contem(k.x(), k.z()), "a peça fora do lote");
				Peca chao = v.em(k.x() - p.x0(), 0, k.z() - p.z0());
				assertTrue(chao == Peca.ASFALTO || chao == Peca.CHAO, "a peça do bloqueio fora da pista: " + chao + " (" + p.frente() + ")");
				assertTrue(!v.em(k.x() - p.x0(), 1, k.z() - p.z0()).solida(), "a peça do bloqueio em cima de algo");
				assertEquals(Sinalizacao.NO_CHAO, k.y());
				pecas++;
				cones += k.coisa() == Sinalizacao.Coisa.CONE ? 1 : 0;
				cavaletes += k.coisa() == Sinalizacao.Coisa.CAVALETE ? 1 : 0;
				barreira |= k.coisa() == Sinalizacao.Coisa.BARREIRA;
			}
			comBarreira += barreira ? 1 : 0;
			assertEquals(2, b.viaturas().size());
			for (PrediosDoPresidio.Veiculo q : b.viaturas()) {
				int x = (int) Math.floor(q.x());
				int z = (int) Math.floor(q.z());
				assertTrue(p.contem(x, z), "a viatura fora do lote");
				assertEquals(Peca.ASFALTO, chaoDaPista(v, p, x, z), "a viatura fora da pista (" + p.frente() + ")");
				assertTrue(!colunas.contains(((long) x << 32) ^ (z & 0xFFFFFFFFL)), "a viatura em cima de uma peça");
				viaturas++;
			}
			for (PrediosDoPresidio.Veiculo q : PrediosDoPresidio.estacionados(p)) {
				int x = (int) Math.floor(q.x());
				int z = (int) Math.floor(q.z());
				Peca chao = v.em(x - p.x0(), 0, z - p.z0());
				assertTrue(chao == Peca.ASFALTO || chao == Peca.CHAO || chao == Peca.VAGA, "o carro do estacionamento fora dele: " + chao);
				assertTrue(!v.em(x - p.x0(), 1, z - p.z0()).solida(), "o carro do estacionamento em cima de algo");
				estacionados++;
			}
		}
		System.out.printf("[medida] o bloqueio da esplanada em %d presídios: %d peças (%d cones, %d cavaletes), a barreira em %d, %d viaturas; %d carros "
				+ "no estacionamento%n", n, pecas, cones, cavaletes, comBarreira, viaturas, estacionados);
		assertTrue(cones >= 4 * n && cones <= 6 * n);
		assertTrue(cavaletes >= 2 * n && cavaletes <= 3 * n);
		assertTrue(comBarreira > 0.2 * n && comBarreira < 0.5 * n, "a barreira: " + comBarreira);
		assertTrue(estacionados > 0.2 * 6 * n && estacionados < 0.5 * 6 * n, "os carros do estacionamento: " + estacionados);
	}

	/** O chão do desenho na coluna (x, z) do mundo, com a rachadura (o CHAO) contada como asfalto. */
	private static Peca chaoDaPista(Volume v, Predio p, int x, int z) {
		Peca c = v.em(x - p.x0(), 0, z - p.z0());
		return c == Peca.CHAO ? Peca.ASFALTO : c;
	}

	@Test
	void nadaFicaVoandoDepoisDoProjetar() {
		SplittableRandom r = new SplittableRandom(1703);
		for (int i = 0; i < 120; i++) {
			Predio p = presidio(r, Frente.values()[i % 4], 0.1 + 0.85 * r.nextDouble());
			List<Explosao> explosoes = r.nextBoolean() ? List.of()
					: List.of(new Explosao(p.x0() + 9 + r.nextInt(40), 72 + r.nextInt(10), p.z0() + 9 + r.nextInt(40), 6 + r.nextInt(8)));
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
