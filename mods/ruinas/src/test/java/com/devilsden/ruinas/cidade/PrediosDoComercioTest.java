package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * O DESENHO DO COMÉRCIO (a ressalva 5 do dono, 16/10/2026): em centenas de lotes sorteados (os tamanhos da vila e da metrópole, as quatro
 * frentes), o BANCO tem os caixas eletrônicos inteiros na fachada (as duas metades), o cofre com a porta redonda de 2 × 2 (ou nenhuma, se o
 * estrago a levou: nunca pela metade), as gavetas e o chão de concreto dele, o balcão com o vidro, a portinha e a porta da rua livre; a
 * OFICINA tem os portões, o fosso (com o degrau na ponta) ou o elevador (as duas colunas, os braços para dentro), o telhado de chapa e o
 * chão de concreto; a FEIRA tem as barracas (os canos, as bancas viradas para o corredor, a lona, a aba debaixo da lona), os corredores
 * livres. Em todos, a mesma ficha dá o mesmo desenho, e nada fica voando depois do projetar (com o estrago e as explosões).
 */
class PrediosDoComercioTest {
	static Predio predio(Tipo tipo, SplittableRandom r, Frente frente, double estado) {
		int w;
		int d;
		int andares;
		switch (tipo) {
			case BANCO -> {
				w = 10 + r.nextInt(13);
				d = 9 + r.nextInt(12);
				andares = d >= 11 && r.nextDouble() < 0.5 ? 2 : 1;
			}
			case OFICINA -> {
				w = 10 + r.nextInt(13);
				d = 9 + r.nextInt(12);
				andares = 1;
			}
			default -> {
				w = 15 + r.nextInt(14);
				d = 15 + r.nextInt(14);
				andares = 0;
			}
		}
		boolean troca = frente == Frente.LESTE || frente == Frente.OESTE;
		int lx = troca ? d : w;
		int lz = troca ? w : d;
		return new Predio(tipo, 1000, 2000, 1000 + lx - 1, 2000 + lz - 1, andares, 70, Estilo.CONCRETO, frente, estado, r.nextLong());
	}

	/** O desenho cru, de frente para o norte (sem o estrago). */
	static Volume cru(Predio p) {
		boolean troca = p.frente() == Frente.LESTE || p.frente() == Frente.OESTE;
		int w = troca ? p.profundidade() : p.largura();
		int d = troca ? p.largura() : p.profundidade();
		return PrediosDoComercio.desenhar(p.tipo(), w, d, p.andares(), p.estado(), new SplittableRandom(p.semente())).volume();
	}

	private static int contar(Volume v, Peca... pecas) {
		int n = 0;
		for (Peca p : pecas) {
			n += v.contar(p);
		}
		return n;
	}

	/** Nada sólido sem ligação com o chão (y 0), pelas seis faces (a regra do desabar). */
	static int soltos(Volume v) {
		int w = v.largura;
		int h = v.altura;
		int d = v.profundidade;
		boolean[] preso = new boolean[w * h * d];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				if (v.em(x, 0, z).solida()) {
					preso[z * w + x] = true;
					fila.add(new int[] {x, 0, z});
				}
			}
		}
		int[][] viz = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] n : viz) {
				int x = c[0] + n[0];
				int y = c[1] + n[1];
				int z = c[2] + n[2];
				if (v.dentro(x, y, z) && !preso[(y * d + z) * w + x] && v.em(x, y, z).solida()) {
					preso[(y * d + z) * w + x] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		int soltos = 0;
		for (int y = 0; y < h; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					soltos += v.em(x, y, z).solida() && !preso[(y * d + z) * w + x] ? 1 : 0;
				}
			}
		}
		return soltos;
	}

	/** Cada parte da porta do cofre está num 2 × 2 inteiro e cada metade do caixa tem a outra (a regra do consertar). */
	static void inteiros(Volume v, String quem) {
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					Peca p = v.em(x, y, z);
					if (p == Peca.CAIXA_ELETRONICO) {
						boolean par = v.em(x, y + 1, z) == Peca.CAIXA_ELETRONICO ^ v.em(x, y - 1, z) == Peca.CAIXA_ELETRONICO;
						assertTrue(par, quem + ": o caixa eletrônico sem a outra metade em " + x + "," + y + "," + z);
					}
				}
			}
		}
		int partes = v.contar(Peca.PORTA_DO_COFRE);
		assertTrue(partes == 0 || partes == 4, quem + ": a porta do cofre com " + partes + " partes");
		if (partes == 4) {
			// as quatro partes do quarteirão de 2 × 2 dão as partes 0, 1, 2 e 3 (a vizinhança da Construcao)
			boolean[] vistas = new boolean[4];
			for (int y = 0; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int x = 0; x < v.largura; x++) {
						if (v.em(x, y, z) == Peca.PORTA_DO_COFRE) {
							vistas[ComercioNaConstrucao.parteDoCofre(v, x, y, z)] = true;
						}
					}
				}
			}
			assertTrue(vistas[0] && vistas[1] && vistas[2] && vistas[3], quem + ": as partes da porta do cofre não fecham o disco");
		}
	}

	@Test
	void oBancoTemOsCaixasOCofreEOBalcao() {
		SplittableRandom r = new SplittableRandom(51701);
		int dePe = 0;
		for (int i = 0; i < 300; i++) {
			Predio p = predio(Tipo.BANCO, r, Frente.NORTE, 0.4 + 0.5 * r.nextDouble());
			Volume v = cru(p);
			String quem = "banco " + i + " (" + v.largura + " x " + v.profundidade + ")";
			// os caixas eletrônicos: 2 ou 3, as duas metades, a tela para a rua (o norte), na fachada (z = 1)
			int caixas = v.contar(Peca.CAIXA_ELETRONICO);
			assertTrue(caixas == 4 || caixas == 6, quem + ": " + caixas + " metades de caixa eletrônico");
			for (int x = 0; x < v.largura; x++) {
				if (v.em(x, 1, 1) == Peca.CAIXA_ELETRONICO) {
					assertEquals(Peca.CAIXA_ELETRONICO, v.em(x, 2, 1), quem);
					assertEquals(Estabelecimentos.N, v.rumo(x, 1, 1), quem + ": o caixa não olha para a rua");
				}
			}
			inteiros(v, quem);
			assertEquals(4, v.contar(Peca.PORTA_DO_COFRE), quem + ": sem a porta do cofre");
			assertTrue(v.contar(Peca.GAVETAS_DO_COFRE) >= 4, quem + ": o cofre sem as gavetas");
			// o balcão: o vidro (inteiro, quebrado ou o vão vazio) sobre o concreto, e a portinha
			assertTrue(contar(v, Peca.VIDRO_X, Peca.VIDRO_QUEBRADO_X) + v.contar(Peca.CONCRETO) > 4, quem + ": sem o balcão");
			// a porta da rua: o vão de 2 de alto em pelo menos uma folha
			boolean porta = false;
			for (int x = 0; x < v.largura; x++) {
				porta |= v.em(x, 0, 1).solida() && !v.em(x, 1, 1).solida() && !v.em(x, 2, 1).solida() && v.em(x, 1, 0) == Peca.NADA;
			}
			assertTrue(porta, quem + ": sem a porta da rua");
			// a porta do cofre fica em pé no chão (a fileira de baixo em cima do piso)
			for (int y = 0; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int x = 0; x < v.largura; x++) {
						if (v.em(x, y, z) == Peca.PORTA_DO_COFRE && v.em(x, y - 1, z) != Peca.PORTA_DO_COFRE) {
							assertEquals(1, y, quem + ": a porta do cofre fora do chão");
						}
					}
				}
			}
			assertEquals(0, soltos(v), quem + ": peça solta no desenho");
			// o projetar inteiro (o estrago, sem explosão: a porta do cofre fica de pé); e com uma explosão dentro do prédio: as peças de
			// várias partes saem inteiras ou não saem, nada voando
			Volume pronto = Arquiteto.projetar(p, List.of());
			inteiros(pronto, quem + " (pronto)");
			assertEquals(0, soltos(pronto), quem + ": peça voando depois do estrago");
			dePe += pronto.contar(Peca.PORTA_DO_COFRE) == 4 ? 1 : 0;
			Volume explodido = Arquiteto.projetar(p, List.of(new Explosao(1003 + r.nextInt(8), 72, 2004 + r.nextInt(8), 4 + 5 * r.nextDouble())));
			inteiros(explodido, quem + " (explodido)");
			assertEquals(0, soltos(explodido), quem + ": peça voando depois da explosão");
		}
		System.out.printf(Locale.ROOT, "[medida] o banco: 300 desenhos com os caixas, o cofre e o balcão; a porta do cofre de pé depois do estrago em %d%n",
				dePe);
		assertEquals(300, dePe, "a porta do cofre sumiu sem explosão");
	}

	@Test
	void aOficinaTemOsPortoesOFossoEOElevador() {
		SplittableRandom r = new SplittableRandom(51702);
		int comFosso = 0;
		int comElevador = 0;
		int comEscritorio = 0;
		for (int i = 0; i < 300; i++) {
			Predio p = predio(Tipo.OFICINA, r, Frente.NORTE, 0.3 + 0.6 * r.nextDouble());
			Volume v = cru(p);
			String quem = "oficina " + i + " (" + v.largura + " x " + v.profundidade + ")";
			assertTrue(contar(v, Peca.PORTAO, Peca.PORTAO_AMASSADO) > 0 || contar(v, Peca.AR) > 0, quem);
			int fosso = v.contar(Peca.FOSSO);
			int degrau = v.contar(Peca.FOSSO_DEGRAU);
			int colunas = v.contar(Peca.ELEVADOR);
			assertTrue(fosso > 0 || colunas > 0, quem + ": sem o fosso e sem o elevador");
			if (fosso > 0) {
				comFosso++;
				assertEquals(1, degrau, quem + ": o fosso sem o degrau da ponta");
				assertTrue(fosso >= 2 && fosso <= 4, quem + ": o fosso de " + fosso);
			}
			if (colunas > 0) {
				comElevador++;
				assertEquals(6, colunas, quem + ": o elevador sem as duas colunas de 3");
				// as colunas apontam os braços uma para a outra (a de oeste para leste e a de leste para oeste)
				for (int y = 1; y <= 3; y++) {
					for (int z = 0; z < v.profundidade; z++) {
						for (int x = 0; x < v.largura; x++) {
							if (v.em(x, y, z) == Peca.ELEVADOR) {
								int rumo = v.rumo(x, y, z);
								int outra = x + (rumo == Estabelecimentos.L ? 3 : -3);
								assertEquals(Peca.ELEVADOR, v.em(outra, y, z), quem + ": a coluna do elevador sem o par");
							}
						}
					}
				}
			}
			comEscritorio += v.contar(Peca.LAJE) > 0 ? 1 : 0;
			// o telhado de chapa e o chão de concreto do galpão
			assertTrue(v.contar(Peca.CHAPA) > v.largura * 4, quem + ": sem o telhado de chapa");
			assertEquals(0, soltos(v), quem + ": peça solta no desenho");
			Volume pronto = Arquiteto.projetar(p, List.of());
			assertEquals(0, soltos(pronto), quem + ": peça voando depois do estrago");
			assertEquals(fosso, pronto.contar(Peca.FOSSO), quem + ": o estrago mexeu no fosso");
		}
		System.out.printf(Locale.ROOT, "[medida] a oficina: 300 desenhos; com o fosso %d, com o elevador %d, com o escritório %d%n", comFosso,
				comElevador, comEscritorio);
		assertTrue(comFosso >= 120 && comElevador >= 120, "fosso " + comFosso + ", elevador " + comElevador);
	}

	@Test
	void aFeiraTemAsBarracasEOsCorredores() {
		SplittableRandom r = new SplittableRandom(51703);
		int barracas = 0;
		int caidas = 0;
		for (int i = 0; i < 200; i++) {
			Predio p = predio(Tipo.FEIRA, r, Frente.values()[r.nextInt(4)], 0.3 + 0.6 * r.nextDouble());
			Volume v = cru(p);
			String quem = "feira " + i + " (" + v.largura + " x " + v.profundidade + ")";
			int lonasNoAlto = 0;
			int lonasNoChao = 0;
			int abas = 0;
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					for (int y = 1; y < v.altura; y++) {
						Peca pc = v.em(x, y, z);
						if (!pc.lona()) {
							continue;
						}
						if (y == 3) {
							lonasNoAlto++;
						} else if (y == 1) {
							lonasNoChao++;
						} else {
							abas++;
							// a aba pendurada fica debaixo de outra lona (a Construcao a faz CAIDA)
							assertTrue(v.em(x, y + 1, z).lona(), quem + ": a aba solta no ar");
						}
					}
				}
			}
			int bancas = contar(v, Peca.BANCA, Peca.BANCA_TOMBADA);
			assertTrue(lonasNoAlto + lonasNoChao >= 8 && bancas >= 2, quem + ": " + lonasNoAlto + " lonas no alto, " + lonasNoChao + " no chão e "
					+ bancas + " bancas");
			assertTrue(v.contar(Peca.POSTE) >= 8, quem + ": poucos canos");
			// as bancas de pé olham para o corredor: a da frente tem a célula da frente livre (a de trás, a banca da frente)
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, 1, z) == Peca.BANCA) {
						int rumo = v.rumo(x, 1, z);
						int fx = x + Estabelecimentos.dx(rumo);
						int fz = z + Estabelecimentos.dz(rumo);
						Peca frente = v.em(fx, 1, fz);
						if (frente == Peca.BANCA || frente == Peca.BANCA_TOMBADA) {
							frente = v.em(fx + Estabelecimentos.dx(rumo), 1, fz + Estabelecimentos.dz(rumo));
						}
						assertTrue(!frente.solida() || frente.lona() || frente == Peca.CAIXOTES, quem + ": a banca de frente para " + frente);
					}
				}
			}
			barracas += lonasNoAlto;
			caidas += lonasNoChao;
			assertEquals(0, soltos(v), quem + ": peça solta no desenho");
			assertEquals(0, soltos(Arquiteto.projetar(p, List.of())), quem + ": peça voando depois do estrago");
		}
		System.out.printf(Locale.ROOT, "[medida] a feira: 200 desenhos, %d lonas no alto e %d no chão%n", barracas, caidas);
		assertTrue(caidas > 0, "nenhuma barraca caída");
		assertTrue(barracas > 4 * caidas, "barracas caídas demais: " + caidas + " lonas no chão para " + barracas + " no alto");
	}

	@Test
	void aMesmaFichaDaOMesmoDesenho() {
		SplittableRandom r = new SplittableRandom(51704);
		for (Tipo t : new Tipo[] {Tipo.BANCO, Tipo.OFICINA, Tipo.FEIRA}) {
			for (int i = 0; i < 30; i++) {
				Predio p = predio(t, r, Frente.values()[i % 4], 0.5);
				Volume a = Arquiteto.projetar(p, List.of());
				Volume b = Arquiteto.projetar(p, List.of());
				assertEquals(HashDeAntes.hash(a), HashDeAntes.hash(b), t + " " + i);
			}
		}
	}

	@Test
	void osTamanhosQueCabem() {
		assertTrue(PrediosDoComercio.cabe(Tipo.BANCO, 10, 9));
		assertTrue(!PrediosDoComercio.cabe(Tipo.BANCO, 9, 11) && !PrediosDoComercio.cabe(Tipo.BANCO, 11, 8));
		assertTrue(PrediosDoComercio.cabe(Tipo.OFICINA, 10, 9) && !PrediosDoComercio.cabe(Tipo.OFICINA, 9, 9));
		assertTrue(PrediosDoComercio.cabe(Tipo.FEIRA, 15, 15) && !PrediosDoComercio.cabe(Tipo.FEIRA, 14, 20));
		// o loot: a agência como o escritório, a oficina como o galpão, a feira não guarda
		assertEquals("escritorio", Arquiteto.categoriaDoLoot(Tipo.BANCO));
		assertEquals("galpao", Arquiteto.categoriaDoLoot(Tipo.OFICINA));
		assertEquals(null, Arquiteto.categoriaDoLoot(Tipo.FEIRA));
		assertTrue(Tipo.BANCO.estabelecimento() && Tipo.OFICINA.estabelecimento() && Tipo.FEIRA.estabelecimento());
	}
}
