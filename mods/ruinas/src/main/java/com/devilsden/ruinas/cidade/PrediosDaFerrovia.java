package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Arquiteto.Desenho;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS PRÉDIOS DA FERROVIA (M4A1b, proposta do agente; os pedidos do dono de 06/10/2026: "Galpões junto às ferrovias, como
 * destino final da mercadoria", "estações de passageiros [...] raras", "Todas as estruturas devem apresentar efeitos de
 * decadência e destruição"). O desenho sai de frente para o norte (z = 0, a rua de carga ou a vila; o fundo, z = d − 1, é o
 * trilho), como no Arquiteto, que depois gira e estraga (o alto que cai, as explosões, os buracos, o desabar):
 * - ARMAZEM: o pátio de manobra na frente (o asfalto com as vagas dos caminhões e as portas de carga), o corpo de tijolo ou
 *   de concreto (às vezes a chapa ondulada em cima), as treliças, o telhado de chapa (reto, de duas águas ou em dente de
 *   serra), as portas para o trilho e o CAIS no fundo: o deque de concreto de 3 de fundo com a laje em cima, o topo a 1,5 do
 *   piso (o piso do vagão, no pátio plano em H, fica 1,44 acima do topo do lastro). Às vezes o beiral sobre o cais, o
 *   mezanino, o vão desabado com o entulho; em 15%, só o telheiro sobre pilares;
 * - PATIO_DE_CARGA: o asfalto rachado com as faixas de concreto, os montes de sucata, os tambores e os pneus, às vezes as
 *   pilhas de contêineres (blocos: PlantaDoTerminal.Pilha, escritos pela Construcao), a guarita, o poste, as vagas de
 *   caminhão e o cais ou a rampa no fundo;
 * - desde o ajuste do M4A1 (07/10/2026), os PALLETS do armazém e do pátio de carga (Logistica: o cais, as portas, o estoque,
 *   a beira dos corredores), com o sorteio próprio;
 * - PORTICO: o pátio de contêineres grande com o pórtico de vigas por cima (as pernas, as vigas de 12 a 16 de altura, o
 *   carrinho de chapa e a corrente pendurada; às vezes uma perna caída). Conta como um maquinário (PlantaDoTerminal);
 * - ESTACAO: o largo na frente (a calçada, os bancos, o poste), o prédio de tijolo, reboco ou madeira, de 1 andar (ou 2, a
 *   casa do agente em cima), com o telhado de duas águas (telha) ou a laje com mureta, a bilheteria com a grade, a sala de
 *   espera com os bancos, a marquise no fundo (o lado do trilho), o relógio parado e o letreiro com a locomotiva (sem
 *   palavra); às vezes a caixa d'água;
 * - PLATAFORMA: o deque de concreto ao longo do trilho (a borda amarela em 70%), os abrigos com os bancos, os postes, o
 *   tambor de lixo e o letreiro da estação num poste.
 * O que os carros e os trens leem (o cais, o pátio de manobra, as pilhas, os corredores) sai das mesmas contas daqui
 * (planoDoArmazem, pilhas), com sorteios próprios: nunca da sequência do desenho.
 */
final class PrediosDaFerrovia {
	static final int A = Predio.ALTURA_DO_ANDAR;
	static final int N = Estabelecimentos.N;
	static final int L = Estabelecimentos.L;
	static final int S = Estabelecimentos.S;
	static final int O = Estabelecimentos.O;
	/** O fundo do cais (o deque de concreto no fundo do armazém, junto do trilho). */
	static final int CAIS = 3;
	/** Os sais dos sorteios de fora do desenho (o plano do armazém, as pilhas): o desenho e a planta leem os mesmos. */
	static final long SAL_ARMAZEM = 0xA2AA_2E30_1170L;
	static final long SAL_PILHAS = 0xC0_7E1_2E50_1171L;
	static final long SAL_VAGAS = 0x7A6A_5CA2_1172L;
	/**
	 * As vagas de caminhão do pátio de carga (40%, temVagas): as faixas de z = 2 a VAGAS_ATE, como no pátio de manobra do armazém
	 * de 12 (o caminhão de 9,5 da Mistura.DOCA cabe, de z = 1 a 11); as pilhas, nesse lote, só de FRENTE_COM_VAGAS em diante.
	 * ⛑ 07/10/2026, a revisão: com as faixas de 1 a 5 e as pilhas em z = 6, 5 caminhões em 355 veículos (1,4%), e 4,9% dos
	 * veículos dentro de uma pilha (a pilha é bloco da Construcao, fora do Volume que o Vagas olha).
	 */
	static final int VAGAS_ATE = 10;
	static final int FRENTE_COM_VAGAS = 13;
	/** A frente do pátio de carga sem vagas (o corredor da frente, onde a máquina anda): as pilhas começam aqui. */
	static final int FRENTE_SEM_VAGAS = 6;
	/** As cores dos contêineres (Conteiner.Cor, na mesma ordem): azul, vermelho, verde, laranja, cinza, marrom. */
	static final double[] PESOS_DAS_CORES = {22, 18, 14, 14, 18, 14};

	private PrediosDaFerrovia() {
	}

	// ================================================================================ os planos (puros)
	/** O plano do armazém: a fundura do pátio de manobra (zb0, onde começa o corpo), as portas e o que tem. */
	record PlanoDoArmazem(int patio, boolean telheiro, boolean beiral, boolean mezanino, int telhado, int altura, int portasNaFrente,
			int portasNoCais, boolean chapaEmCima, int desabado0, int desabado1) {
	}

	/** O plano do armazém de w por d (o desenho de frente para o norte), pela semente do prédio (sorteio próprio). */
	static PlanoDoArmazem planoDoArmazem(int w, int d, long semente, double estado) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL_ARMAZEM));
		// o pátio de manobra: 12 ou 13 (o caminhão-baú de 9,5 cabe de ré para a porta), com o corpo de 8 de fundo ou mais
		int patio = Math.max(8, Math.min(d - CAIS - 8, 12 + q.nextInt(2)));
		boolean telheiro = q.nextDouble() < 0.15;
		boolean beiral = q.nextDouble() < 0.7;
		boolean mezanino = !telheiro && q.nextDouble() < 0.3;
		double t = q.nextDouble();
		int telhado = telheiro ? 0 : t < 0.3 ? 2 : t < 0.55 ? 1 : 0;
		int altura = 6 + q.nextInt(3);
		int frente = 2 + q.nextInt(Math.max(1, Math.min(3, (w - 4) / 10)));
		int cais = 2 + q.nextInt(Math.max(1, Math.min(4, (w - 4) / 9)));
		boolean chapa = q.nextDouble() < 0.5;
		int d0 = -1;
		int d1 = -1;
		if (estado < 0.75 && q.nextDouble() < 0.35 && w >= 20) {
			int largura = 5 + q.nextInt(Math.min(8, w / 3));
			d0 = 2 + q.nextInt(Math.max(1, w - largura - 4));
			d1 = d0 + largura - 1;
		}
		return new PlanoDoArmazem(patio, telheiro, beiral, mezanino, telhado, altura, frente, cais, chapa, d0, d1);
	}

	/** O pátio de carga tem as vagas de caminhão na frente (40%; o pórtico, nunca)? Sorteio próprio: o desenho e as pilhas leem o mesmo. */
	static boolean temVagas(Predio.Tipo tipo, long semente) {
		return tipo == Predio.Tipo.PATIO_DE_CARGA && new SplittableRandom(Povoados.mistura(semente ^ SAL_VAGAS)).nextDouble() < 0.4;
	}

	/** Um contêiner em pé (no desenho): o retângulo da pilha, o rumo da porta, a cor e a porta aberta de cada um, de baixo para cima. */
	record PilhaNoDesenho(int x0, int z0, int x1, int z1, int portas, int[] cores, boolean[] abertas, boolean caido) {
	}

	/**
	 * As pilhas de contêineres do pátio de carga (45% deles) e do pórtico (sempre), no desenho (de frente para o norte): fileiras
	 * ao longo de x de contêineres de 6 ou 12 (2 de largura e 2 de altura cada), de 1 a 4 de altura, em blocos de duas fileiras
	 * com um corredor de 6 entre os blocos; às vezes um caído no corredor, atravessado. Os corredores (onde a máquina anda)
	 * saem em 'corredores', {x0, z0, x1, z1}. Sorteio próprio do prédio.
	 */
	static List<PilhaNoDesenho> pilhas(Predio.Tipo tipo, int w, int d, long semente, List<int[]> corredores) {
		List<PilhaNoDesenho> saida = new ArrayList<>();
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL_PILHAS));
		boolean tem = tipo == Predio.Tipo.PORTICO || tipo == Predio.Tipo.PATIO_DE_CARGA && q.nextDouble() < 0.45;
		if (!tem || w < 8) {
			return saida;
		}
		// a faixa das pilhas: depois da frente (o corredor da frente, 6; com as vagas de caminhão, FRENTE_COM_VAGAS: o caminhão
		// cabe na vaga sem encostar na pilha) e antes do fundo (o cais, CAIS + 1)
		boolean vagas = temVagas(tipo, semente);
		int z0 = vagas ? FRENTE_COM_VAGAS : FRENTE_SEM_VAGAS;
		int z1 = d - CAIS - 2;
		int z = z0;
		boolean primeiro = true;
		while (z + 3 <= z1) {
			if (!primeiro) {
				corredores.add(new int[] {1, z - 6, w - 2, z - 1});
			}
			for (int fileira = 0; fileira < 2 && z + 1 <= z1; fileira++, z += 2) {
				int x = 1 + q.nextInt(2);
				while (x + 5 <= w - 2) {
					boolean grande = x + 11 <= w - 2 && q.nextDouble() < 0.4;
					int comprimento = grande ? 12 : 6;
					double vazio = q.nextDouble();
					if (vazio < 0.12) {
						x += comprimento + 1;
						continue;
					}
					int alto = 1 + q.nextInt(tipo == Predio.Tipo.PORTICO ? 4 : 3);
					int[] cores = new int[alto];
					boolean[] abertas = new boolean[alto];
					int base = cor(q);
					for (int k = 0; k < alto; k++) {
						cores[k] = q.nextDouble() < 0.35 ? base : cor(q);
						abertas[k] = q.nextDouble() < 0.18;
					}
					saida.add(new PilhaNoDesenho(x, z, x + comprimento - 1, z + 1, q.nextBoolean() ? L : O, cores, abertas, false));
					x += comprimento + 1;
				}
			}
			primeiro = false;
			z += 6;
		}
		// o corredor de trás (entre o último bloco e o cais) e o da frente (as vagas)
		if (z - 6 <= z1) {
			corredores.add(new int[] {1, Math.max(z0, z - 6), w - 2, Math.min(d - CAIS - 2, z - 1)});
		}
		corredores.add(new int[] {1, 1, w - 2, z0 - 1});
		// o caído: atravessado num corredor, de 6, deitado no chão (de pé não cabe); nunca no da frente quando ali são as vagas (o
		// último da lista)
		int escolhas = corredores.size() - (vagas ? 1 : 0);
		if (escolhas > 0 && q.nextDouble() < 0.3) {
			int[] c = corredores.get(q.nextInt(escolhas));
			if (c[3] - c[1] + 1 >= 6 && c[2] - c[0] + 1 >= 8) {
				int x = c[0] + 1 + q.nextInt(c[2] - c[0] - 3);
				saida.add(new PilhaNoDesenho(x, c[1], x + 1, c[1] + 5, q.nextBoolean() ? N : S, new int[] {cor(q)}, new boolean[] {q.nextDouble() < 0.5},
						true));
			}
		}
		return saida;
	}

	private static int cor(SplittableRandom q) {
		double total = 0;
		for (double p : PESOS_DAS_CORES) {
			total += p;
		}
		double u = q.nextDouble() * total;
		for (int i = 0; i < PESOS_DAS_CORES.length; i++) {
			u -= PESOS_DAS_CORES[i];
			if (u < 0) {
				return i;
			}
		}
		return 0;
	}

	/** A coluna (x, z) do desenho de w por d (de frente para o norte) no mundo, girada para a frente do prédio: {x, z}. */
	static int[] noMundo(Predio p, int w, int d, int x, int z) {
		int lx;
		int lz;
		switch (p.frente()) {
			case LESTE -> {
				lx = d - 1 - z;
				lz = x;
			}
			case SUL -> {
				lx = w - 1 - x;
				lz = d - 1 - z;
			}
			case OESTE -> {
				lx = z;
				lz = w - 1 - x;
			}
			default -> {
				lx = x;
				lz = z;
			}
		}
		return new int[] {p.x0() + lx, p.z0() + lz};
	}

	/** O retângulo {x0, z0, x1, z1} do desenho no mundo. */
	static int[] noMundo(Predio p, int w, int d, int[] r) {
		int[] a = noMundo(p, w, d, r[0], r[1]);
		int[] b = noMundo(p, w, d, r[2], r[3]);
		return new int[] {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1])};
	}

	/** O tamanho do desenho {w, d} do prédio (o lote, desvirado: a frente é o norte). */
	static int[] tamanho(Predio p) {
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		return new int[] {troca ? p.profundidade() : p.largura(), troca ? p.largura() : p.profundidade()};
	}

	/** Quantos quartos de volta (no sentido do relógio) o desenho gira para a frente do prédio. */
	static int voltas(Predio p) {
		return switch (p.frente()) {
			case NORTE -> 0;
			case LESTE -> 1;
			case SUL -> 2;
			case OESTE -> 3;
		};
	}

	// ================================================================================== os desenhos
	static Desenho desenhar(Predio.Tipo tipo, int w, int d, int andares, double estado, long semente, SplittableRandom r) {
		return switch (tipo) {
			case ARMAZEM -> armazem(w, d, estado, semente, r);
			case PATIO_DE_CARGA, PORTICO -> patioDeCarga(tipo, w, d, estado, semente, r);
			case ESTACAO -> estacao(w, d, andares, estado, r);
			case PLATAFORMA -> plataforma(w, d, estado, r);
			default -> throw new IllegalArgumentException("não é da ferrovia: " + tipo);
		};
	}

	// --------------------------------------------------------------------------------------- o armazém
	private static Desenho armazem(int w, int d, double estado, long semente, SplittableRandom r) {
		PlanoDoArmazem pl = planoDoArmazem(w, d, semente, estado);
		int bx0 = 1;
		int bx1 = w - 2;
		int bz0 = pl.patio();
		int bz1 = d - CAIS - 1;
		int h = pl.altura();
		Volume v = new Volume(w, h + 14, d);
		// o pátio de manobra: o asfalto rachado, as vagas dos caminhões (de 3 em 3, de frente para as portas)
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < bz0; z++) {
				v.por(x, 0, z, r.nextDouble() < 0.07 ? Peca.CHAO : Peca.ASFALTO);
			}
		}
		// o cais: o deque de concreto de CAIS de fundo, a laje em cima (o topo a 1,5 do piso)
		for (int x = 0; x < w; x++) {
			for (int z = bz1 + 1; z < d; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
				if (r.nextDouble() > 0.04 * (1 - estado)) {
					v.por(x, 1, z, Peca.LAJE_DE_CONCRETO);
				}
			}
		}
		// as pontas do lote, entre o pátio e o cais: chão de concreto (a passagem entre dois armazéns)
		for (int z = bz0; z <= bz1; z++) {
			v.por(0, 0, z, Peca.CONCRETO);
			v.por(w - 1, 0, z, Peca.CONCRETO);
		}
		if (pl.telheiro()) {
			telheiro(v, bx0, bz0, bx1, bz1, h, r);
		} else {
			Arquiteto.corpo(v, bx0, bz0, bx1, bz1, h, true);
			int baixa = 2 + r.nextInt(2);
			for (int x = bx0; x <= bx1; x++) {
				for (int z = bz0; z <= bz1; z++) {
					boolean pilar = (x == bx0 || x == bx1) && (z - bz0) % 5 == 0 || (z == bz0 || z == bz1) && (x - bx0) % 6 == 0;
					for (int y = 1; y <= h; y++) {
						if (pilar && (x == bx0 || x == bx1 || z == bz0 || z == bz1)) {
							v.por(x, y, z, Peca.PILAR);
						} else if (pl.chapaEmCima() && y > baixa && v.em(x, y, z) == Peca.PAREDE) {
							v.por(x, y, z, Peca.CHAPA);
						}
					}
				}
			}
			telhado(v, pl.telhado(), bx0, bz0, bx1, bz1, h, estado, r);
			// as portas de carga: na frente (para os caminhões) e no fundo (para o cais)
			portas(v, pl.portasNaFrente(), bx0, bx1, bz0, Math.min(h - 1, 4), r);
			portas(v, pl.portasNoCais(), bx0, bx1, bz1, Math.min(h - 1, 4), r);
			// a porta pequena e as janelas altas nos lados
			v.por(bx0, 1, bz0 + 2, Peca.AR);
			v.por(bx0, 2, bz0 + 2, Peca.AR);
			for (int z = bz0 + 3; z < bz1 - 1; z += 3) {
				if ((z - bz0) % 5 != 0) {
					Estabelecimentos.vidraca(v, bx0, h - 2, z, false, false, estado, r);
					Estabelecimentos.vidraca(v, bx1, h - 2, z, false, false, estado, r);
				}
			}
			if (pl.mezanino() && bz1 - bz0 >= 10) {
				int mz0 = bz1 - 4;
				for (int x = bx0 + 1; x < bx1; x++) {
					for (int z = mz0; z < bz1; z++) {
						v.por(x, A, z, Peca.LAJE);
					}
				}
				int sx = bx1 - 2;
				Arquiteto.lance(v, sx, mz0 - 3, 0, 1, 0);
				for (int x = bx0 + 1; x < bx1; x++) {
					if (x != sx) {
						v.porSeVazio(x, A + 1, mz0, Peca.GRADE_X);
					}
				}
			}
		}
		// o beiral sobre o cais (preso na parede do fundo), de chapa
		if (pl.beiral()) {
			int y = Math.min(h, 5);
			for (int x = bx0; x <= bx1; x++) {
				for (int z = bz1 + 1; z < d; z++) {
					if (r.nextDouble() > 0.15 * (1 - estado)) {
						v.por(x, y, z, Peca.CHAPA);
					}
				}
			}
			if (pl.telheiro()) {
				for (int x = bx0; x <= bx1; x += 6) {
					for (int yy = 1; yy < y; yy++) {
						v.por(x, yy, bz1, Peca.PILAR);
					}
				}
			}
		}
		// o vão que desabou: o telhado e o alto das paredes caem, e o entulho fica no piso
		if (pl.desabado0() >= 0) {
			for (int x = Math.max(bx0, pl.desabado0()); x <= Math.min(bx1, pl.desabado1()); x++) {
				int resto = 1 + r.nextInt(3);
				for (int z = bz0; z <= bz1; z++) {
					for (int y = resto + 1; y < v.altura; y++) {
						if (v.em(x, y, z).solida()) {
							v.por(x, y, z, Peca.AR);
						}
					}
					if (z > bz0 && z < bz1 && r.nextDouble() < 0.55) {
						v.porSeVazio(x, 1, z, r.nextDouble() < 0.7 ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
						if (r.nextDouble() < 0.25) {
							v.porSeVazio(x, 2, z, Peca.ENTULHO_LAJE);
						}
					}
				}
			}
		}
		// as vagas dos caminhões no pátio de manobra (as faixas correm em z, de 3 em 3), e o que sobrou
		for (int x = 3; x + 3 <= w - 3; x += 3) {
			for (int z = 2; z < bz0 - 1; z++) {
				if (v.em(x, 0, z) == Peca.ASFALTO && r.nextDouble() < 0.85) {
					v.por(x, 0, z, Peca.VAGA, N);
				}
			}
		}
		espalhar(v, Peca.TAMBOR, 3 + r.nextInt(6), bx0 + 1, bz0 + 1, bx1 - 1, bz1 - 1, 2, r);
		espalhar(v, Peca.PNEUS, 1 + r.nextInt(3), 0, 0, w - 1, 1, 2, r);
		// os pallets (o ajuste do M4A1, 07/10/2026): no cais, junto das portas, no estoque e no pátio de manobra (sorteio próprio)
		Logistica.noArmazem(v, w, d, bx0, bx1, bz0, bz1, pl.portasNaFrente(), pl.portasNoCais(), semente);
		return new Desenho(v, true);
	}

	/** O telheiro: só a cobertura de chapa sobre os pilares, sem paredes (o piso de concreto). */
	private static void telheiro(Volume v, int bx0, int bz0, int bx1, int bz1, int h, SplittableRandom r) {
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
				boolean pilar = (x == bx0 || x == bx1 || (x - bx0) % 6 == 0) && (z == bz0 || z == bz1 || (z - bz0) % 6 == 0);
				if (pilar) {
					for (int y = 1; y < h; y++) {
						v.por(x, y, z, Peca.PILAR);
					}
				}
				v.por(x, h, z, Peca.CHAPA);
			}
		}
		for (int x = bx0; x <= bx1; x++) {
			if ((x - bx0) % 6 == 0) {
				for (int z = bz0; z <= bz1; z++) {
					v.por(x, h - 1, z, Peca.VIGA_Z);
				}
			}
		}
	}

	/** O telhado do armazém: 0 a chapa reta sobre as treliças, 1 as duas águas de telha, 2 o dente de serra (a chapa e o vidro). */
	private static void telhado(Volume v, int tipo, int bx0, int bz0, int bx1, int bz1, int h, double estado, SplittableRandom r) {
		if (tipo == 1 && bz1 - bz0 <= 20) {
			Arquiteto.duasAguas(v, bx0, bz0, bx1, bz1, h, true);
			return;
		}
		for (int x = bx0 + 1; x < bx1; x++) {
			for (int z = bz0 + 1; z < bz1; z++) {
				v.por(x, h, z, Peca.CHAPA);
			}
		}
		// as treliças de aço no vão menor
		for (int x = bx0 + 5; x < bx1; x += 5) {
			for (int z = bz0 + 1; z < bz1; z++) {
				v.por(x, h - 1, z, Peca.VIGA_Z);
			}
		}
		if (tipo == 2) {
			// o dente de serra: a cada 5 em z, a chapa sobe em degraus até 2 acima e desce no vidro de pé (a luz)
			for (int z = bz0 + 1; z < bz1; z++) {
				int k = (z - bz0 - 1) % 5;
				for (int x = bx0 + 1; x < bx1; x++) {
					if (k >= 2) {
						v.por(x, h + (k >= 4 ? 2 : 1), z, Peca.CHAPA);
					}
					if (k == 0 && z > bz0 + 1) {
						v.por(x, h + 1, z, Arquiteto.vidro(r, true, estado));
						v.por(x, h + 2, z, Arquiteto.vidro(r, true, estado));
					}
				}
			}
		}
	}

	/** 'quantas' portas de carga (de 3 de largura) na parede z, espalhadas entre bx0 e bx1: a porta de aço ou o vão. */
	private static void portas(Volume v, int quantas, int bx0, int bx1, int z, int alto, SplittableRandom r) {
		int vao = (bx1 - bx0) / (quantas + 1);
		for (int k = 1; k <= quantas; k++) {
			int meio = bx0 + k * vao;
			int a0 = meio - 1;
			int a1 = meio + 1;
			if (a0 <= bx0 || a1 >= bx1) {
				continue;
			}
			Estabelecimentos.portaDeAco(v, a0, a1, z, alto, true, r);
		}
	}

	// ----------------------------------------------------------------------- o pátio de carga e o pórtico
	private static Desenho patioDeCarga(Predio.Tipo tipo, int w, int d, double estado, long semente, SplittableRandom r) {
		boolean portico = tipo == Predio.Tipo.PORTICO;
		int alturaDoPortico = portico ? 12 + r.nextInt(5) : 0;
		Volume v = new Volume(w, Math.max(8, alturaDoPortico + 4), d);
		List<int[]> corredores = new ArrayList<>();
		List<PilhaNoDesenho> pilhas = pilhas(tipo, w, d, semente, corredores);
		boolean[][] ocupado = new boolean[w][d];
		for (PilhaNoDesenho p : pilhas) {
			for (int x = p.x0(); x <= p.x1(); x++) {
				for (int z = p.z0(); z <= p.z1(); z++) {
					ocupado[x][z] = true;
				}
			}
		}
		// o chão: o asfalto rachado (o chão aparece) e as faixas de concreto a cada 7
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				double s = r.nextDouble();
				v.por(x, 0, z, (x % 7 == 3 && !portico) ? Peca.CONCRETO : s < 0.06 + 0.06 * (1 - estado) ? Peca.CHAO : Peca.ASFALTO);
			}
		}
		// o fundo, junto do trilho: o cais (60%) ou a rampa de concreto
		boolean cais = r.nextDouble() < 0.6;
		for (int x = 0; x < w; x++) {
			for (int z = d - CAIS; z < d; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
				if (cais && r.nextDouble() > 0.05) {
					v.por(x, 1, z, Peca.LAJE_DE_CONCRETO);
				}
			}
		}
		// as vagas de caminhão na frente (40%, temVagas: o sorteio que as pilhas também leem), as faixas em z de 3 em 3, de 2 a
		// VAGAS_ATE (o caminhão de 9,5 cabe; as pilhas desse lote começam em FRENTE_COM_VAGAS)
		if (temVagas(tipo, semente)) {
			for (int x = 3; x + 3 <= w - 3; x += 3) {
				for (int z = 2; z <= VAGAS_ATE; z++) {
					if (v.em(x, 0, z) == Peca.ASFALTO) {
						v.por(x, 0, z, Peca.VAGA, N);
					}
				}
			}
			// a sucata, os tambores e os pneus ficam fora das vagas (o pátio de manobra, como no armazém)
			for (int x = 1; x < w - 1; x++) {
				for (int z = 1; z <= VAGAS_ATE + 1; z++) {
					ocupado[x][z] = true;
				}
			}
		}
		// a guarita no canto da frente (25%)
		if (!portico && w >= 10 && r.nextDouble() < 0.25) {
			int gx = r.nextBoolean() ? 1 : w - 4;
			for (int x = gx; x <= gx + 2; x++) {
				for (int z = 1; z <= 3; z++) {
					ocupado[x][z] = true;
					boolean borda = x == gx || x == gx + 2 || z == 1 || z == 3;
					for (int y = 1; y <= 3; y++) {
						Peca peca = Peca.AR;
						if (borda) {
							boolean janela = y == 2 && (x == gx + 1 || z == 2);
							peca = !janela ? Peca.PAREDE : z == 1 || z == 3 ? Arquiteto.vidro(r, true, estado) : Arquiteto.vidro(r, false, estado);
						}
						v.por(x, y, z, peca);
					}
					v.por(x, 4, z, Peca.LAJE);
				}
			}
			v.por(gx + 1, 1, 3, Peca.AR);
			v.por(gx + 1, 2, 3, Peca.AR);
		}
		// o pórtico: dois quadros de vigas atravessando o lote (as pernas na frente e no fundo), as vigas ao longo e o carrinho
		if (portico) {
			portico(v, w, d, alturaDoPortico, estado, ocupado, r);
		}
		// os montes de sucata (fora das pilhas e dos corredores), os tambores, os pneus e o poste
		int montes = 1 + r.nextInt(Math.max(1, w / 8));
		for (int k = 0; k < montes; k++) {
			int x = 1 + r.nextInt(Math.max(1, w - 2));
			int z = 1 + r.nextInt(Math.max(1, d - CAIS - 2));
			if (livre(ocupado, corredores, x, z)) {
				monte(v, x, z, ocupado, corredores, r);
			}
		}
		for (int k = 0; k < 3 + r.nextInt(5); k++) {
			int x = r.nextInt(w);
			int z = r.nextInt(d - CAIS);
			if (livre(ocupado, corredores, x, z) && !v.em(x, 1, z).solida()) {
				v.por(x, 1, z, r.nextDouble() < 0.6 ? Peca.TAMBOR : Peca.PNEUS);
			}
		}
		if (r.nextDouble() < 0.6) {
			int x = r.nextBoolean() ? 0 : w - 1;
			int z = d - CAIS - 1;
			if (!ocupado[x][z]) {
				for (int y = 1; y <= 5; y++) {
					v.por(x, y, z, Peca.POSTE);
				}
				v.porSeVazio(x, 5, z - 1, Peca.CANO, N);
				v.porSeVazio(x, 4, z - 1, Peca.LUMINARIA);
			}
		}
		// os pallets (o ajuste do M4A1, 07/10/2026): na beira dos corredores, fora das pilhas e das vagas, e no cais
		Logistica.noPatioDeCarga(v, w, d, cais, ocupado, corredores, temVagas(tipo, semente), semente);
		return new Desenho(v, true);
	}

	/** Livre para a sucata: fora das pilhas, da guarita e dos corredores (onde a máquina anda). */
	private static boolean livre(boolean[][] ocupado, List<int[]> corredores, int x, int z) {
		if (x < 0 || z < 0 || x >= ocupado.length || z >= ocupado[0].length || ocupado[x][z]) {
			return false;
		}
		for (int[] c : corredores) {
			if (x >= c[0] && x <= c[2] && z >= c[1] && z <= c[3]) {
				return false;
			}
		}
		return true;
	}

	/** Um monte de sucata: o entulho, a chapa e a viga caída, de 1 a 3 de altura. */
	private static void monte(Volume v, int cx, int cz, boolean[][] ocupado, List<int[]> corredores, SplittableRandom r) {
		int raio = 1 + r.nextInt(2);
		for (int dx = -raio; dx <= raio; dx++) {
			for (int dz = -raio; dz <= raio; dz++) {
				int x = cx + dx;
				int z = cz + dz;
				double dist = Math.hypot(dx, dz);
				if (dist > raio + 0.3 || !livre(ocupado, corredores, x, z) || r.nextDouble() > 0.85 - 0.25 * dist) {
					continue;
				}
				int alto = dist < 0.5 ? 2 + r.nextInt(2) : 1;
				for (int y = 1; y <= alto; y++) {
					double s = r.nextDouble();
					v.porSeVazio(x, y, z, s < 0.5 ? Peca.ENTULHO : s < 0.75 ? Peca.CHAPA : s < 0.9 ? Peca.VIGA_X : Peca.PNEUS);
				}
			}
		}
	}

	/**
	 * O pórtico: dois quadros (em x0 e x0 + 6 a 9), cada um com as pernas na frente (z = 1) e no fundo (z = d − CAIS − 1) e a
	 * viga atravessada no alto; as vigas ao longo de x ligando os quadros nas duas pontas; o carrinho de chapa sobre a viga e a
	 * corrente pendurada. Às vezes uma perna caiu (a parte de baixo dela), e o quadro fica preso na outra.
	 */
	private static void portico(Volume v, int w, int d, int alto, double estado, boolean[][] ocupado, SplittableRandom r) {
		int x0 = 1 + r.nextInt(Math.max(1, w / 3));
		int x1 = Math.min(w - 2, x0 + 6 + r.nextInt(4));
		int za = 0;
		int zb = d - CAIS - 1;
		int perdida = estado < 0.6 && r.nextDouble() < 0.4 ? r.nextInt(4) : -1;
		int k = 0;
		for (int x : new int[] {x0, x1}) {
			for (int z : new int[] {za, zb}) {
				// a perna que caiu: só o alto dela fica, preso nas vigas; o resto fica deitado no chão, ao longo de x
				int corte = k == perdida ? alto - 2 - r.nextInt(3) : 0;
				for (int y = corte + 1; y < alto; y++) {
					v.por(x, y, z, Peca.VIGA_Y);
				}
				for (int dx = 1; dx <= Math.min(corte, 5); dx++) {
					if (x + dx < w && !ocupado[x + dx][z]) {
						v.porSeVazio(x + dx, 1, z, Peca.VIGA_X);
					}
				}
				ocupado[x][z] = true;
				k++;
			}
			for (int z = za; z <= zb; z++) {
				v.por(x, alto, z, Peca.VIGA_Z);
			}
		}
		for (int x = x0; x <= x1; x++) {
			v.por(x, alto, za, Peca.VIGA_X);
			v.por(x, alto, zb, Peca.VIGA_X);
		}
		// o carrinho (a caixa de chapa em cima das vigas) e a corrente pendurada
		int cz = za + 2 + r.nextInt(Math.max(1, zb - za - 4));
		for (int x = x0; x <= x1; x++) {
			for (int z = cz; z <= cz + 1 && z < zb; z++) {
				v.por(x, alto + 1, z, Peca.CHAPA);
			}
		}
		int xc = (x0 + x1) / 2;
		// a corrente para acima da pilha mais alta (4 contêineres de 2): nunca corta uma pilha
		int desce = 2 + r.nextInt(Math.max(1, alto / 2));
		for (int y = alto - 1; y >= alto - desce && y > 2 * 4 + 1; y--) {
			v.por(xc, y, cz, Peca.CORRENTE);
		}
	}

	// ----------------------------------------------------------------------------------- a estação
	private static Desenho estacao(int w, int d, int andares, double estado, SplittableRandom r) {
		Volume v = new Volume(w, andares * A + 10, d);
		// o largo na frente: a calçada (com falhas), os bancos e o poste
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, r.nextDouble() < 0.88 ? Peca.CALCADA : Peca.CHAO);
			}
		}
		int db = Math.max(6, Math.min(12, d - 5));
		int wb = Math.max(8, Math.min(w - 2, 12 + r.nextInt(Math.max(1, Math.min(11, w - 11)))));
		int bx0 = (w - wb) / 2;
		int bx1 = bx0 + wb - 1;
		int bz1 = d - 3;
		int bz0 = bz1 - db + 1;
		int topo = andares * A;
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, true);
		if (andares > 1) {
			Arquiteto.laje(v, bx0, bz0, bx1, bz1, A, null);
			Arquiteto.lance(v, bx1 - 2, bz0 + 1, 0, 1, 0);
		}
		// o telhado: duas águas de telha (60%) ou a laje com mureta
		if (r.nextDouble() < 0.6 && wb <= 24) {
			Arquiteto.duasAguas(v, bx0, bz0, bx1, bz1, topo, true);
		} else {
			Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		}
		// a porta da frente (larga) e a de trás (para a plataforma), as janelas
		int meio = (bx0 + bx1) / 2;
		Arquiteto.porta(v, meio, bz0, true);
		Arquiteto.porta(v, meio - 3, bz1, true);
		Arquiteto.janelas(v, r, bx0, bz0, bx1, bz1, andares, 1, estado);
		// por dentro: a bilheteria (a parede com a grade) e os bancos da sala de espera
		int bil = bx0 + Math.max(3, wb / 3);
		for (int z = bz0 + 1; z < bz1; z++) {
			for (int y = 1; y <= 3; y++) {
				if (v.em(bil, y, z) == Peca.AR) {
					v.por(bil, y, z, y == 2 && z % 2 == 0 ? Peca.GRADE_Z : Peca.PAREDE);
				}
			}
		}
		v.por(bil, 1, bz0 + 2, Peca.AR);
		v.por(bil, 2, bz0 + 2, Peca.AR);
		for (int x = bil + 2; x < bx1 - 1; x += 2) {
			if (r.nextDouble() < 0.75) {
				v.porSeVazio(x, 1, (bz0 + bz1) / 2, Peca.ESCADA_S);
			}
		}
		// a marquise no fundo (o lado do trilho), em pilares de viga, a 4
		if (r.nextDouble() < 0.8) {
			for (int x = bx0; x <= bx1; x++) {
				for (int z = bz1 + 1; z < d; z++) {
					if (r.nextDouble() > 0.12 * (1 - estado)) {
						v.por(x, A, z, Peca.CHAPA);
					}
				}
				if ((x - bx0) % 5 == 0 || x == bx1) {
					for (int y = 1; y < A; y++) {
						v.por(x, y, d - 1, Peca.VIGA_Y);
					}
				}
			}
		}
		// o relógio parado: na fachada (50%) ou debaixo da marquise (30%); o letreiro com a locomotiva na fachada (60%)
		double s = r.nextDouble();
		if (s < 0.5) {
			v.por(meio, Math.min(topo - 1, 3), bz0 - 1, Peca.RELOGIO, N);
		} else if (s < 0.8 && v.em(meio, A, d - 1) == Peca.CHAPA) {
			v.por(meio, A - 1, d - 1, Peca.RELOGIO, S);
		}
		if (r.nextDouble() < 0.6) {
			v.por(meio - 2, 3, bz0 - 1, Peca.LETREIRO_ESTACAO, N);
		}
		// a caixa d'água de chapa em quatro pernas de viga, do lado (25%)
		if (r.nextDouble() < 0.25 && bx0 >= 4) {
			int cx = 1;
			int cz = bz0 + 1;
			for (int[] p : new int[][] {{cx, cz}, {cx + 1, cz}, {cx, cz + 1}, {cx + 1, cz + 1}}) {
				for (int y = 1; y <= 5; y++) {
					v.por(p[0], y, p[1], Peca.VIGA_Y);
				}
				v.por(p[0], 6, p[1], Peca.CHAPA);
				v.por(p[0], 7, p[1], Peca.CHAPA);
			}
		}
		// os bancos e o poste do largo
		for (int x = 2; x < w - 2; x += 4) {
			if (r.nextDouble() < 0.5) {
				v.porSeVazio(x, 1, 1, Peca.ESCADA_N);
			}
		}
		if (r.nextDouble() < 0.7) {
			for (int y = 1; y <= 5; y++) {
				v.por(0, y, 0, Peca.POSTE);
			}
			v.porSeVazio(1, 5, 0, Peca.CANO, L);
			v.porSeVazio(1, 4, 0, Peca.LUMINARIA);
		}
		return new Desenho(v, false);
	}

	// ---------------------------------------------------------------------------------- a plataforma
	private static Desenho plataforma(int w, int d, double estado, SplittableRandom r) {
		Volume v = new Volume(w, 8, d);
		// o deque de concreto (com falhas onde o chão aparece) e a borda amarela junto do trilho (a frente, z = 0)
		boolean faixa = r.nextDouble() < 0.7;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				Peca chao = r.nextDouble() < 0.05 + 0.08 * (1 - estado) ? Peca.CHAO : Peca.CONCRETO;
				v.por(x, 0, z, z == 0 && faixa && chao == Peca.CONCRETO && r.nextDouble() > 0.15 ? Peca.PAINEL_AMARELO : chao);
			}
		}
		// os abrigos: 1 ou 2, de 6 a 16, os pilares no fundo, o telhado de chapa ou de telha em laje a 4, os bancos virados para o trilho
		int abrigos = w >= 30 && r.nextDouble() < 0.5 ? 2 : 1;
		for (int k = 0; k < abrigos; k++) {
			int comprimento = Math.min(w - 2, 6 + r.nextInt(11));
			int x0 = abrigos == 1 ? (w - comprimento) / 2 : k == 0 ? 2 : Math.max(2, w - comprimento - 2);
			Peca telhado = r.nextDouble() < 0.5 ? Peca.CHAPA : Peca.TELHA_LAJE;
			for (int x = x0; x < x0 + comprimento; x++) {
				if ((x - x0) % 4 == 0 || x == x0 + comprimento - 1) {
					for (int y = 1; y <= 3; y++) {
						v.por(x, y, d - 1, Peca.POSTE);
					}
				}
				for (int z = 0; z < d; z++) {
					if (r.nextDouble() > 0.2 * (1 - estado)) {
						v.por(x, 4, z, telhado);
					}
				}
				if ((x - x0) % 3 == 1 && r.nextDouble() < 0.7) {
					v.porSeVazio(x, 1, d - 2, Peca.ESCADA_S);
				}
			}
			// o abrigo que caiu de um lado: o telhado no chão
			if (estado < 0.5 && r.nextDouble() < 0.4) {
				for (int x = x0; x < x0 + comprimento / 2; x++) {
					for (int z = 0; z < d; z++) {
						if (v.em(x, 4, z) != Peca.AR) {
							v.por(x, 4, z, Peca.AR);
							v.porSeVazio(x, 1, z, r.nextDouble() < 0.5 ? Peca.ENTULHO_LAJE : Peca.TELHA_LAJE);
						}
					}
				}
			}
		}
		// os postes ao longo do fundo, a cada 15 a 20; o tambor de lixo; o letreiro da estação num poste da ponta (60%)
		int passo = 15 + r.nextInt(6);
		for (int x = 1; x < w - 1; x += passo) {
			if (v.em(x, 1, d - 1).solida()) {
				continue;
			}
			int alto = r.nextDouble() < 0.75 ? 5 : 2 + r.nextInt(2);
			if (alto < 5) {
				// o partido: o alto rasgado, com as lascas para o lado do braço que se foi (as juntas do poste, 07/10/2026)
				Estabelecimentos.postePartido(v, x, d - 1, alto, N);
				continue;
			}
			for (int y = 1; y <= alto; y++) {
				v.por(x, y, d - 1, Peca.POSTE);
			}
			if (alto == 5) {
				v.porSeVazio(x, 5, d - 2, Peca.CANO, N);
				v.porSeVazio(x, 4, d - 2, Peca.LUMINARIA);
			}
		}
		if (r.nextDouble() < 0.7) {
			int x = 1 + r.nextInt(Math.max(1, w - 2));
			v.porSeVazio(x, 1, d - 1, Peca.TAMBOR);
		}
		if (r.nextDouble() < 0.6) {
			int x = r.nextBoolean() ? 0 : w - 1;
			if (!v.em(x, 1, d - 1).solida()) {
				for (int y = 1; y <= 3; y++) {
					v.por(x, y, d - 1, Peca.POSTE);
				}
				v.por(x, 4, d - 1, Peca.LETREIRO_ESTACAO, N);
			}
		}
		return new Desenho(v, false);
	}

	/** Espalha 'quantos' montes da peça (até 'pilha' de altura) em cima do chão, do concreto ou do piso do retângulo. */
	private static void espalhar(Volume v, Peca peca, int quantos, int x0, int z0, int x1, int z1, int pilha, SplittableRandom r) {
		if (x1 < x0 || z1 < z0) {
			return;
		}
		for (int n = 0; n < quantos; n++) {
			int x = x0 + r.nextInt(x1 - x0 + 1);
			int z = z0 + r.nextInt(z1 - z0 + 1);
			Peca chao = v.em(x, 0, z);
			if (!(chao == Peca.CHAO || chao == Peca.CONCRETO || chao == Peca.PISO || chao == Peca.ASFALTO) || v.em(x, 1, z).solida()) {
				continue;
			}
			int altura = 1 + r.nextInt(pilha);
			for (int y = 1; y <= altura && !v.em(x, y, z).solida(); y++) {
				v.por(x, y, z, peca);
			}
		}
	}
}
