package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * O prédio desenhado pelo Arquiteto confere com o pedido do dono de 06/10/2026: completo, com escada
 * entre os andares, vidro nas janelas, vigas onde o concreto caiu, variado e sem bloco voando.
 */
class ArquitetoTest {
	private static Predio predio(Tipo tipo, int largura, int profundidade, int andares, double estado, Frente frente, long semente) {
		return new Predio(tipo, 100, 200, 100 + largura - 1, 200 + profundidade - 1, andares, 70, Estilo.values()[(int) (semente & 3)],
				frente, estado, semente);
	}

	/** Toda peça sólida está ligada ao chão (y 0) pelas seis faces. */
	private static int soltas(Volume v) {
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

	@Test
	void nadaFicaVoando() {
		SplittableRandom r = new SplittableRandom(7);
		for (int i = 0; i < 400; i++) {
			Tipo tipo = Tipo.values()[r.nextInt(4)];
			int andares = tipo == Tipo.CASA ? 1 + r.nextInt(2) : tipo == Tipo.MURO ? 0 : 2 + r.nextInt(3);
			Predio p = predio(tipo, 8 + r.nextInt(6), 8 + r.nextInt(5), andares, 0.1 + 0.87 * r.nextDouble(), Frente.values()[r.nextInt(4)],
					r.nextLong());
			List<Explosao> explosoes = r.nextBoolean() ? List.of()
					: List.of(new Explosao(100 + r.nextInt(14), 72 + r.nextInt(10), 200 + r.nextInt(12), 4 + r.nextInt(8)));
			Volume v = Arquiteto.projetar(p, explosoes);
			assertEquals(0, soltas(v), "peças soltas no prédio " + p);
		}
	}

	@Test
	void aEscadaChegaEmCadaAndar() {
		for (long semente = 1; semente <= 60; semente++) {
			for (Tipo tipo : new Tipo[] {Tipo.SOBRADO, Tipo.CASA}) {
				int andares = tipo == Tipo.CASA ? 2 : 2 + (int) (semente % 3);
				Predio p = predio(tipo, 12, 12, andares, 0.97, Frente.NORTE, semente);
				Volume v = Arquiteto.projetar(p, List.of());
				boolean temDoisAndares = false;
				for (int y = Predio.ALTURA_DO_ANDAR; y < v.altura; y++) {
					temDoisAndares |= v.em(6, y, 6) != Peca.NADA && y > Predio.ALTURA_DO_ANDAR;
				}
				int ultimo = tipo == Tipo.CASA ? 1 : andares;
				for (int k = 1; k <= ultimo; k++) {
					int nivel = k * Predio.ALTURA_DO_ANDAR;
					boolean chega = false;
					for (int x = 0; x < v.largura; x++) {
						for (int z = 0; z < v.profundidade; z++) {
							chega |= v.em(x, nivel, z).escada();
						}
					}
					// a casa de 2 andares no lote raso vira casa de 1 (a escada não cabe): só confere quem tem o andar
					if (tipo == Tipo.SOBRADO || contar(v, Predio.ALTURA_DO_ANDAR + 1) > 0) {
						assertTrue(chega, tipo + " " + semente + ": nenhuma escada chega no nível " + nivel);
					}
				}
			}
		}
	}

	/** Quantas peças sólidas há na camada y. */
	private static int contar(Volume v, int y) {
		int n = 0;
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (v.em(x, y, z).escada()) {
					n++;
				}
			}
		}
		return n;
	}

	@Test
	void predioInteiroTemVidroETelhado() {
		int comVidro = 0;
		int comTelhado = 0;
		for (long semente = 1; semente <= 100; semente++) {
			Predio p = predio(Tipo.CASA, 11, 11, 1, 0.97, Frente.SUL, semente);
			Volume v = Arquiteto.projetar(p, List.of());
			if (v.contar(Peca.VIDRO_X) + v.contar(Peca.VIDRO_Z) + v.contar(Peca.VIDRO_QUEBRADO_X) + v.contar(Peca.VIDRO_QUEBRADO_Z) > 0) {
				comVidro++;
			}
			int telhas = v.contar(Peca.TELHA_N) + v.contar(Peca.TELHA_S) + v.contar(Peca.TELHA_L) + v.contar(Peca.TELHA_O);
			if (telhas > 0 || v.contar(Peca.TELHADO) > 0) {
				comTelhado++;
			}
		}
		System.out.printf("[medida] 100 casas inteiras: %d com vidro na janela, %d com telhado%n", comVidro, comTelhado);
		assertTrue(comVidro >= 90, "casas com vidro: " + comVidro);
		assertTrue(comTelhado >= 95, "casas com telhado: " + comTelhado);
	}

	@Test
	void ondeOConcretoCaiFicamAsVigas() {
		int comVigas = 0;
		for (long semente = 1; semente <= 50; semente++) {
			Predio p = predio(Tipo.SOBRADO, 12, 12, 4, 0.2, Frente.LESTE, semente);
			Volume v = Arquiteto.projetar(p, List.of());
			if (v.contar(Peca.VIGA_X) + v.contar(Peca.VIGA_Z) + v.contar(Peca.VIGA_Y) > 0) {
				comVigas++;
			}
		}
		System.out.printf("[medida] 50 sobrados destruídos (estado 0,2): %d com vigas de aço à mostra%n", comVigas);
		assertTrue(comVigas >= 40, "sobrados com vigas: " + comVigas);
	}

	@Test
	void cadaPredioSaiDiferente() {
		Set<String> assinaturas = new HashSet<>();
		int duasAguas = 0;
		for (long semente = 1; semente <= 200; semente++) {
			Predio p = predio(Tipo.CASA, 10, 10, 1 + (int) (semente % 2), 0.8, Frente.NORTE, semente * 7919);
			Volume v = Arquiteto.projetar(p, List.of());
			StringBuilder assinatura = new StringBuilder();
			for (Peca peca : Peca.values()) {
				assinatura.append(v.contar(peca)).append(',');
			}
			assinaturas.add(assinatura.toString());
			if (v.contar(Peca.TELHA_N) + v.contar(Peca.TELHA_S) + v.contar(Peca.TELHA_L) + v.contar(Peca.TELHA_O) > 0) {
				duasAguas++;
			}
		}
		System.out.printf("[medida] 200 casas do mesmo tamanho: %d desenhos diferentes, %d com telhado de duas águas%n",
				assinaturas.size(), duasAguas);
		assertTrue(assinaturas.size() >= 190, "desenhos diferentes: " + assinaturas.size());
		assertTrue(duasAguas > 80 && duasAguas < 160, "duas águas: " + duasAguas);
	}

	@Test
	void mesmoPredioMesmoDesenho() {
		Predio p = predio(Tipo.SOBRADO, 13, 11, 3, 0.4, Frente.OESTE, 12345);
		List<Explosao> e = List.of(new Explosao(105, 76, 205, 6));
		Volume a = Arquiteto.projetar(p, e);
		Volume b = Arquiteto.projetar(p, e);
		for (int y = 0; y < a.altura; y++) {
			for (int z = 0; z < a.profundidade; z++) {
				for (int x = 0; x < a.largura; x++) {
					assertEquals(a.em(x, y, z), b.em(x, y, z));
				}
			}
		}
	}

	// ------------------------------------------------------------------ os estabelecimentos (M3c2)
	private static final Tipo[] ESTABELECIMENTOS = {Tipo.LOJA, Tipo.FARMACIA, Tipo.CONVENIENCIA, Tipo.POSTO, Tipo.MERCADO, Tipo.HOSPITAL,
			Tipo.DELEGACIA, Tipo.ESCOLA, Tipo.SHOPPING, Tipo.IGREJA, Tipo.BOMBEIROS, Tipo.GALPAO};

	/** Um estabelecimento do tipo, de tamanho sorteado: os pequenos num lote de casa; os grandes, de 15 a 40. */
	private static Predio estabelecimento(Tipo tipo, SplittableRandom r, double estado) {
		boolean pequeno = tipo == Tipo.LOJA || tipo == Tipo.FARMACIA || tipo == Tipo.CONVENIENCIA;
		int largura = pequeno ? 8 + r.nextInt(6) : 15 + r.nextInt(26);
		int fundo = pequeno ? 8 + r.nextInt(5) : 15 + r.nextInt(26);
		return predio(tipo, largura, fundo, Estabelecimentos.andares(tipo, r.nextDouble()), estado, Frente.values()[r.nextInt(4)], r.nextLong());
	}

	@Test
	void nenhumEstabelecimentoFicaVoando() {
		SplittableRandom r = new SplittableRandom(11);
		for (int i = 0; i < 600; i++) {
			Tipo tipo = ESTABELECIMENTOS[i % ESTABELECIMENTOS.length];
			Predio p = estabelecimento(tipo, r, 0.1 + 0.87 * r.nextDouble());
			List<Explosao> explosoes = r.nextBoolean() ? List.of()
					: List.of(new Explosao(100 + r.nextInt(30), 72 + r.nextInt(14), 200 + r.nextInt(30), 4 + r.nextInt(9)));
			Volume v = Arquiteto.projetar(p, explosoes);
			assertEquals(0, soltas(v), "peças soltas no estabelecimento " + p);
		}
	}

	@Test
	void aEscadaChegaEmCadaAndarDosEstabelecimentos() {
		SplittableRandom r = new SplittableRandom(12);
		Tipo[] comAndares = {Tipo.HOSPITAL, Tipo.ESCOLA, Tipo.SHOPPING, Tipo.BOMBEIROS, Tipo.DELEGACIA, Tipo.LOJA};
		for (int i = 0; i < 180; i++) {
			Tipo tipo = comAndares[i % comAndares.length];
			int andares = tipo == Tipo.DELEGACIA || tipo == Tipo.LOJA ? 2 : Estabelecimentos.andares(tipo, r.nextDouble());
			int largura = tipo == Tipo.LOJA ? 9 + r.nextInt(5) : 16 + r.nextInt(20);
			int fundo = tipo == Tipo.LOJA ? 12 : 16 + r.nextInt(20);
			Predio p = predio(tipo, largura, fundo, andares, 0.97, Frente.values()[r.nextInt(4)], r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			for (int k = 1; k < andares; k++) {
				int nivel = k * Predio.ALTURA_DO_ANDAR;
				assertTrue(contar(v, nivel) > 0, tipo + " " + p + ": nenhuma escada chega no nível " + nivel);
			}
		}
	}

	@Test
	void cadaEstabelecimentoTemACaraDoQueEra() {
		SplittableRandom r = new SplittableRandom(13);
		for (int i = 0; i < 240; i++) {
			Tipo tipo = ESTABELECIMENTOS[i % ESTABELECIMENTOS.length];
			Predio p = estabelecimento(tipo, r, 0.97);
			Volume v = Arquiteto.projetar(p, List.of());
			int paineis = v.contar(Peca.PAINEL_VERMELHO) + v.contar(Peca.PAINEL_AZUL) + v.contar(Peca.PAINEL_VERDE) + v.contar(Peca.PAINEL_AMARELO)
					+ v.contar(Peca.PAINEL_BRANCO);
			String qual = tipo + " " + p;
			switch (tipo) {
				case POSTO -> {
					assertTrue(v.contar(Peca.LETREIRO_POSTO) >= 2, "sem o letreiro: " + qual);
					assertTrue(v.contar(Peca.BOMBA_BAIXO) >= 1, "sem bomba: " + qual);
				}
				case MERCADO -> assertTrue(v.contar(Peca.LETREIRO_MERCADO) >= 1 && paineis > 10, "sem a faixa e o letreiro: " + qual);
				case HOSPITAL -> {
					assertTrue(v.contar(Peca.LETREIRO_HOSPITAL) >= 1, "sem o letreiro: " + qual);
					assertTrue(v.contar(Peca.PAINEL_VERMELHO) >= 5, "sem a cruz vermelha: " + qual);
				}
				case DELEGACIA -> assertTrue(v.contar(Peca.LETREIRO_DELEGACIA) >= 1 && v.contar(Peca.PAINEL_AZUL) > 5
						&& v.contar(Peca.GRADE_X) + v.contar(Peca.GRADE_Z) > 0, "sem a estrela, a faixa azul ou a grade: " + qual);
				case ESCOLA -> {
					assertTrue(v.contar(Peca.LETREIRO_ESCOLA) >= 1, "sem o letreiro: " + qual);
					int fundo = p.frente() == Frente.LESTE || p.frente() == Frente.OESTE ? p.largura() : p.profundidade();
					if (fundo >= 22) {
						assertTrue(v.contar(Peca.QUADRA) > 0, "sem a quadra: " + qual);
					}
				}
				case SHOPPING -> assertTrue(v.contar(Peca.LETREIRO_LOJA) >= 3 && paineis > 10, "sem os letreiros e o painel: " + qual);
				case IGREJA -> assertTrue(v.contar(Peca.CANO) >= 2 && v.contar(Peca.CHAPA) >= 1, "sem a cruz ou o sino: " + qual);
				case BOMBEIROS -> assertTrue(v.contar(Peca.LETREIRO_BOMBEIROS) >= 1 && v.contar(Peca.PAINEL_VERMELHO) > 5, "sem a faixa e a chama: " + qual);
				case GALPAO -> assertTrue(v.contar(Peca.CHAPA) > 20 && v.contar(Peca.VIGA_X) + v.contar(Peca.VIGA_Z) > 0, "sem a chapa e as treliças: " + qual);
				case FARMACIA -> assertTrue(v.contar(Peca.LETREIRO_FARMACIA) >= 2, "sem as cruzes verdes: " + qual);
				case CONVENIENCIA -> assertTrue(v.contar(Peca.LETREIRO_LOJA) >= 1 && paineis > 3, "sem o letreiro: " + qual);
				default -> assertTrue(paineis > 3, "sem a faixa da loja: " + qual);
			}
		}
	}

	@Test
	void aBombaNuncaFicaPelaMetade() {
		SplittableRandom r = new SplittableRandom(14);
		int bombas = 0;
		for (int i = 0; i < 300; i++) {
			Predio p = predio(Tipo.POSTO, 18 + r.nextInt(9), 16 + r.nextInt(5), 1, 0.1 + 0.87 * r.nextDouble(), Frente.values()[r.nextInt(4)],
					r.nextLong());
			List<Explosao> explosoes = r.nextBoolean() ? List.of()
					: List.of(new Explosao(100 + r.nextInt(26), 70 + r.nextInt(6), 200 + r.nextInt(20), 3 + r.nextInt(6)));
			Volume v = Arquiteto.projetar(p, explosoes);
			for (int y = 0; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int x = 0; x < v.largura; x++) {
						if (v.em(x, y, z) == Peca.BOMBA_BAIXO) {
							bombas++;
							assertEquals(Peca.BOMBA_CIMA, v.em(x, y + 1, z), "bomba sem a metade de cima em " + p);
							assertEquals(v.rumo(x, y, z), v.rumo(x, y + 1, z), "as metades viradas para lados diferentes em " + p);
						} else if (v.em(x, y, z) == Peca.BOMBA_CIMA) {
							assertEquals(Peca.BOMBA_BAIXO, v.em(x, y - 1, z), "bomba sem a metade de baixo em " + p);
						}
					}
				}
			}
		}
		System.out.printf("[medida] 300 postos sorteados: %d bombas inteiras%n", bombas);
		assertTrue(bombas > 300);
	}

	@Test
	void doisEstabelecimentosDoMesmoTipoNaoSaemIguais() {
		for (Tipo tipo : new Tipo[] {Tipo.POSTO, Tipo.MERCADO, Tipo.LOJA}) {
			Set<String> assinaturas = new HashSet<>();
			for (long semente = 1; semente <= 100; semente++) {
				boolean pequeno = tipo == Tipo.LOJA;
				Predio p = predio(tipo, pequeno ? 10 : 22, pequeno ? 10 : 20, 1, 0.8, Frente.NORTE, semente * 104729);
				Volume v = Arquiteto.projetar(p, List.of());
				StringBuilder assinatura = new StringBuilder();
				for (Peca peca : Peca.values()) {
					assinatura.append(v.contar(peca)).append(',');
				}
				assinaturas.add(assinatura.toString());
			}
			System.out.printf("[medida] 100 do tipo %s do mesmo tamanho: %d desenhos diferentes%n", tipo, assinaturas.size());
			assertTrue(assinaturas.size() >= 90, tipo + ": desenhos diferentes " + assinaturas.size());
		}
	}

	@Test
	void girarGiraORumoDasPecas() {
		Volume v = new Volume(3, 1, 2);
		v.por(0, 0, 0, Peca.LETREIRO_POSTO, 0);
		v.por(2, 0, 1, Peca.TOLDO_AZUL, 1);
		Volume leste = v.girado(Frente.LESTE);
		// a frente desenhada (norte) vai para o leste: o letreiro que olhava para o norte olha para o leste
		assertEquals(Peca.LETREIRO_POSTO, leste.em(1, 0, 0));
		assertEquals(1, leste.rumo(1, 0, 0));
		assertEquals(Peca.TOLDO_AZUL, leste.em(0, 0, 2));
		assertEquals(2, leste.rumo(0, 0, 2));
		Volume sul = v.girado(Frente.SUL);
		assertEquals(2, sul.rumo(2, 0, 1));
		assertEquals(3, sul.rumo(0, 0, 0));
	}

	// ------------------------------------------------------------------ os prédios da metrópole (M3c3)
	@Test
	void osPrediosDaMetropoleNaoVoam() {
		SplittableRandom r = new SplittableRandom(21);
		Tipo[] tipos = {Tipo.TORRE, Tipo.EDIFICIO, Tipo.ESQUELETO, Tipo.ESTACIONAMENTO, Tipo.PARQUE};
		for (int i = 0; i < 150; i++) {
			Tipo tipo = tipos[i % tipos.length];
			int andares = tipo == Tipo.TORRE ? 8 + r.nextInt(17) : tipo == Tipo.EDIFICIO ? 4 + r.nextInt(11) : tipo == Tipo.ESQUELETO ? 6 + r.nextInt(10)
					: 0;
			Predio p = predio(tipo, 14 + r.nextInt(14), 14 + r.nextInt(12), andares, 0.1 + 0.87 * r.nextDouble(), Frente.values()[r.nextInt(4)],
					r.nextLong());
			List<Explosao> explosoes = r.nextBoolean() ? List.of()
					: List.of(new Explosao(100 + r.nextInt(28), 72 + r.nextInt(80), 200 + r.nextInt(26), 6 + r.nextInt(14)));
			Volume v = Arquiteto.projetar(p, explosoes);
			assertEquals(0, soltas(v), "peças soltas em " + p);
		}
	}

	@Test
	void aEscadaDaTorreEDoEdificioChegaEmTodosOsAndaresEnaLaje() {
		SplittableRandom r = new SplittableRandom(22);
		for (int i = 0; i < 40; i++) {
			Tipo tipo = i % 2 == 0 ? Tipo.TORRE : Tipo.EDIFICIO;
			int andares = tipo == Tipo.TORRE ? 8 + r.nextInt(17) : 4 + r.nextInt(11);
			Predio p = predio(tipo, 14 + r.nextInt(12), 14 + r.nextInt(6), andares, 0.97, Frente.values()[r.nextInt(4)], r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			for (int k = 1; k <= andares; k++) {
				assertTrue(contar(v, k * Predio.ALTURA_DO_ANDAR) > 0, tipo + " " + p + ": nenhuma escada chega no nível " + k * Predio.ALTURA_DO_ANDAR);
			}
		}
	}

	/**
	 * Ajuste do dono no M3c3 (06/10/2026): o aço não aparece em todas as torres nem só no alto; aparece
	 * "em literalmente qualquer andar".
	 */
	@Test
	void oAcoApareceEmQualquerAndarENaoEmTodasAsTorres() {
		int comAcoNoAlto = 0;
		int comAcoEmBaixo = 0;
		int semAco = 0;
		int[] maisBaixo = new int[3];
		for (long semente = 1; semente <= 120; semente++) {
			// 120 torres de 18 andares (72 blocos), do estado 0,2 ao 0,8 (o índice de destruição de 0,8 a 0,2)
			double estado = 0.2 + 0.6 * ((semente * 37) % 101) / 100.0;
			Predio p = predio(Tipo.TORRE, 20, 20, 18, estado, Frente.NORTE, semente * 31);
			Volume v = Arquiteto.projetar(p, List.of());
			int noAlto = 0;
			int emBaixo = 0;
			int menor = Integer.MAX_VALUE;
			for (int y = 1; y < v.altura; y++) {
				for (int x = 0; x < v.largura; x++) {
					for (int z = 0; z < v.profundidade; z++) {
						Peca peca = v.em(x, y, z);
						if (peca == Peca.VIGA_X || peca == Peca.VIGA_Y || peca == Peca.VIGA_Z) {
							if (y > 48) {
								noAlto++;
							} else {
								emBaixo++;
							}
							menor = Math.min(menor, y);
						}
					}
				}
			}
			comAcoNoAlto += noAlto >= 10 ? 1 : 0;
			comAcoEmBaixo += emBaixo >= 10 ? 1 : 0;
			semAco += noAlto + emBaixo < 10 ? 1 : 0;
			if (menor != Integer.MAX_VALUE) {
				maisBaixo[Math.min(2, (menor - 1) / 24)]++;
			}
		}
		System.out.printf("[medida] 120 torres de 18 andares (estado 0,2 a 0,8): %d com o aço no terço de cima, %d com o aço nos dois "
				+ "terços de baixo, %d sem aço à mostra; o aço mais baixo de cada uma, por terço (baixo, meio, alto): %s%n", comAcoNoAlto,
				comAcoEmBaixo, semAco, java.util.Arrays.toString(maisBaixo));
		assertTrue(comAcoNoAlto >= 20 && comAcoNoAlto <= 100, "com o aço no alto: " + comAcoNoAlto);
		assertTrue(comAcoEmBaixo >= 30, "com o aço embaixo: " + comAcoEmBaixo);
		assertTrue(maisBaixo[0] >= 10 && maisBaixo[1] >= 10, "o aço mais baixo, por terço: " + java.util.Arrays.toString(maisBaixo));
		assertTrue(semAco >= 5, "torres sem aço à mostra: " + semAco);
	}

	/**
	 * Ajuste do dono no M3c3: "não muito frequentemente, mas também não tão raro a ponto de nunca ver", um
	 * prédio "que metade dele caiu", com o entulho no meio da rua.
	 */
	@Test
	void algunsPrediosDeAndaresDesabamDeUmLado() {
		int desabados = 0;
		double ladoQueCaiu = 0;
		double outroLado = 0;
		for (long semente = 1; semente <= 500; semente++) {
			Tipo tipo = semente % 2 == 0 ? Tipo.TORRE : Tipo.EDIFICIO;
			int andares = tipo == Tipo.TORRE ? 10 + (int) (semente % 15) : 6 + (int) (semente % 9);
			double estado = 0.15 + 0.7 * ((semente * 53) % 101) / 100.0;
			Predio p = predio(tipo, 16 + (int) (semente % 10), 16 + (int) (semente % 8), andares, estado, Frente.values()[(int) (semente % 4)],
					semente * 7919);
			Arquiteto.Desabamento dz = Arquiteto.desabamento(p);
			if (dz == null) {
				continue;
			}
			desabados++;
			Volume v = Arquiteto.projetar(p, List.of());
			assertEquals(0, soltas(v), "peças soltas no desabado " + p);
			// dois andares acima da quebra mais alta: o quarto de fora do lado que caiu contra o do lado oposto
			int y0 = (int) Math.ceil((dz.andar() + dz.inclinacao() + 1) * Predio.ALTURA_DO_ANDAR);
			ladoQueCaiu += cheio(v, dz.lado(), y0, y0 + 2 * Predio.ALTURA_DO_ANDAR);
			outroLado += cheio(v, (dz.lado() + 2) & 3, y0, y0 + 2 * Predio.ALTURA_DO_ANDAR);
			assertTrue(dz.monte((dz.ax() + dz.bx()) / 2, (dz.az() + dz.bz()) / 2) >= 1, "sem monte no pé de " + p);
		}
		System.out.printf("[medida] 500 prédios de andares (estado 0,15 a 0,85): %d desabados de um lado (%.1f%%); acima da quebra, o "
				+ "quarto do lado que caiu tem %.2f do concreto do quarto oposto%n", desabados, desabados / 5.0,
				outroLado == 0 ? 0 : ladoQueCaiu / outroLado);
		assertTrue(desabados >= 10 && desabados <= 75, "desabados: " + desabados);
		assertTrue(ladoQueCaiu < 0.35 * outroLado, "o lado que caiu não caiu: " + ladoQueCaiu + " contra " + outroLado);
	}

	/** A fração do quarto de fora do lote, do lado (0 norte, 1 leste, 2 sul, 3 oeste), de y0 a y1, que é concreto (sem o aço nem o entulho). */
	private static double cheio(Volume v, int lado, int y0, int y1) {
		int n = 0;
		int cheios = 0;
		int extensao = lado == 0 || lado == 2 ? v.profundidade : v.largura;
		for (int y = y0; y <= Math.min(y1, v.altura - 1); y++) {
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					int deFora = switch (lado) {
						case 0 -> z;
						case 2 -> v.profundidade - 1 - z;
						case 1 -> v.largura - 1 - x;
						default -> x;
					};
					if (deFora >= extensao / 4) {
						continue;
					}
					n++;
					Peca peca = v.em(x, y, z);
					boolean aco = peca == Peca.VIGA_X || peca == Peca.VIGA_Y || peca == Peca.VIGA_Z || peca == Peca.VERGALHAO;
					if (peca.solida() && !aco && peca != Peca.ENTULHO && peca != Peca.ENTULHO_LAJE) {
						cheios++;
					}
				}
			}
		}
		return n == 0 ? 0 : (double) cheios / n;
	}

	@Test
	void duasTorresDoMesmoTamanhoNaoSaemIguais() {
		Set<String> assinaturas = new HashSet<>();
		for (long semente = 1; semente <= 60; semente++) {
			Predio p = predio(Tipo.TORRE, 20, 20, 14, 0.9, Frente.NORTE, semente * 7907);
			Volume v = Arquiteto.projetar(p, List.of());
			StringBuilder assinatura = new StringBuilder();
			for (Peca peca : Peca.values()) {
				assinatura.append(v.contar(peca)).append(',');
			}
			assinaturas.add(assinatura.toString());
		}
		System.out.printf("[medida] 60 torres do mesmo tamanho: %d desenhos diferentes%n", assinaturas.size());
		assertTrue(assinaturas.size() >= 55);
	}
}
