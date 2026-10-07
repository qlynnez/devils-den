package com.devilsden.ruinas.cidade;

import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS PALLETS (o ajuste do M4A1, 07/10/2026; o dono: "gostaria de inserir nas áreas de terminais de trem – e, em menor escala,
 * nos mercados das cidades – as paleteiras e os blocos de pallet, já que ambos estão ligados à logística"). Conta pura, no
 * desenho de cada prédio (de frente para o norte, antes do Arquiteto girar e estragar), com o sorteio próprio (SAL_PALLETS, pela
 * semente do prédio: a sequência do desenho não muda). Onde (proposta do agente; os números são de amostra, para as fotos dizerem):
 * <ul>
 * <li>o ARMAZEM do terminal de carga: no cais (o deque: só as duas fileiras de dentro, a de fora fica junto do vagão), dentro do
 * galpão junto das portas do cais e da frente e em fileiras de estoque ao longo das paredes dos lados, e no pátio de manobra, na
 * fileira junto da parede, do lado das portas da frente (nunca na frente delas nem nas vagas dos caminhões);</li>
 * <li>o PATIO_DE_CARGA (e o PORTICO): na beira dos corredores (a fileira junto das pilhas de contêineres; o meio fica para a
 * máquina), nunca numa pilha (o 'ocupado' do desenho), nas vagas dos caminhões nem nos montes de sucata; sem pilhas, em qualquer
 * canto livre; no cais, como no armazém;</li>
 * <li>o MERCADO (menos: de 0 a 2 grupos pequenos): no estoque do fundo (longe da porta de carga e da porta do estoque, que ficam
 * livres), no pátio de concreto do lado de fora da porta de carga e, às vezes, no canto do estacionamento junto da fachada.</li>
 * </ul>
 * Cada lugar põe GRUPOS de 1 a 4 pallets lado a lado (ou de 2 x 2), cada um com a peça do lugar (o vazio, a pilha, o
 * carregado; no cais, o PALLET_NA_LAJE, no lugar da laje de concreto) e o rumo sorteado. A forma de cada um (Forma) sai da
 * posição no mundo e da semente do prédio (forma: a Construcao chama, e a mesma conta serve ao /dd): dois grupos não ficam
 * iguais ([[nada-com-cara-de-padrao]]). Os veículos (os caminhões das docas, as máquinas, as paleteiras) leem o desenho (o
 * Volume) e nunca ficam em cima de um pallet; os trens ficam no trilho, fora do lote.
 */
public final class Logistica {
	/** A forma do pallet no mundo (o bloco Pallet tem a mesma lista, na mesma ordem). */
	public enum Forma {
		VAZIO, QUEBRADO, PILHA_2, PILHA_3, PILHA_4, PILHA_5, PILHA_6, CAIXAS, SACOS, FARDO, CAIXAS_CAIDAS;

		/** Quantos pallets empilhados (1 no vazio, no quebrado e no carregado). */
		public int pallets() {
			return this.ordinal() >= PILHA_2.ordinal() && this.ordinal() <= PILHA_6.ordinal() ? this.ordinal() - PILHA_2.ordinal() + 2 : 1;
		}

		/** Tem carga em cima? */
		public boolean carregado() {
			return this.ordinal() >= CAIXAS.ordinal();
		}
	}

	static final long SAL_PALLETS = 0x9A11_E7E5_1173L;
	static final long SAL_FORMA = 0x9A11_E7E5_F0A3L;
	// ------------------------------------------------------------------------------ quantos (proposta do agente)
	/** O cais do armazém: um grupo a cada tantos blocos de cais (mais o sorteio de 0 a 1). */
	static final int CAIS_POR_GRUPO = 16;
	/** Dentro do armazém: a chance de um grupo junto de cada porta, e de uma fileira de estoque em cada parede dos lados. */
	static final double JUNTO_DA_PORTA = 0.55;
	static final double ESTOQUE = 0.6;
	/** No pátio de manobra: a chance de um grupo do lado de cada porta da frente. */
	static final double NA_FRENTE = 0.35;
	/** No pátio de carga: a chance de um grupo em cada corredor; sem corredores, de 1 a 3 grupos. */
	static final double NO_CORREDOR = 0.6;
	/** No mercado (menos que no terminal): os grupos do estoque (de 0 a 2), o do pátio da porta de carga e o do estacionamento. */
	static final double NO_PATIO_DA_DOCA = 0.4;
	static final double NO_ESTACIONAMENTO = 0.2;
	/** As peças de cada lugar: {vazio, pilha, carregado}, em pesos. */
	static final double[] DENTRO = {0.2, 0.35, 0.45};
	static final double[] FORA = {0.5, 0.5, 0};
	static final double[] NO_PATIO = {0.4, 0.35, 0.25};
	static final double[] NO_ESTOQUE = {0.15, 0.25, 0.6};

	private Logistica() {
	}

	/** É uma peça de pallet? */
	public static boolean pallet(Peca p) {
		return p == Peca.PALLET_VAZIO || p == Peca.PALLET_PILHA || p == Peca.PALLET_CARGA || p == Peca.PALLET_NA_LAJE;
	}

	/**
	 * A forma do pallet da peça em (x, y, z) do mundo, pela semente do prédio: o VAZIO inteiro (60%) ou QUEBRADO; a PILHA de 2 a 6;
	 * o CARREGADO com as caixas (35%), os sacos (25%), o fardo embrulhado (20%) ou as caixas caídas (20%); o do cais, qualquer um
	 * (o carregado 50%, a pilha 25%, o vazio 15%, o quebrado 10%). Proposta do agente.
	 */
	public static Forma forma(Peca peca, long semente, int x, int y, int z) {
		long h = Povoados.mistura(semente ^ SAL_FORMA ^ x * 0x632B_E59B_D9B4_E019L ^ y * 0x9E37_79B9_7F4A_7C15L ^ z * 0xBF58_476D_1CE4_E5B9L);
		double u = (h >>> 11) * 0x1.0p-53;
		double v = ((Povoados.mistura(h) >>> 11) * 0x1.0p-53);
		Peca qual = peca;
		if (peca == Peca.PALLET_NA_LAJE) {
			qual = u < 0.5 ? Peca.PALLET_CARGA : u < 0.75 ? Peca.PALLET_PILHA : Peca.PALLET_VAZIO;
			u = v;
			v = (Povoados.mistura(h ^ 0x51A7L) >>> 11) * 0x1.0p-53;
			if (qual == Peca.PALLET_VAZIO) {
				// o do cais: o quebrado 10% do total (dos 25% de vazios, 40%)
				return u < 0.6 ? Forma.VAZIO : Forma.QUEBRADO;
			}
		}
		return switch (qual) {
			case PALLET_PILHA -> Forma.values()[Forma.PILHA_2.ordinal() + Math.min(4, (int) (u * 5))];
			case PALLET_CARGA -> u < 0.35 ? Forma.CAIXAS : u < 0.6 ? Forma.SACOS : u < 0.8 ? Forma.FARDO : Forma.CAIXAS_CAIDAS;
			default -> u < 0.6 ? Forma.VAZIO : Forma.QUEBRADO;
		};
	}

	// ============================================================================================ os lugares
	/**
	 * Os pallets do armazém (o desenho de w por d, de frente para o norte: o pátio de manobra de z = 0 a bz0 - 1, o corpo de bz0
	 * a bz1, o cais de bz1 + 1 a d - 1, a laje em y = 1), com as portas da frente e do cais como o desenho as pôs
	 * (PrediosDaFerrovia.portas: o vão a cada (bx1 - bx0) / (n + 1)).
	 */
	static void noArmazem(Volume v, int w, int d, int bx0, int bx1, int bz0, int bz1, int portasNaFrente, int portasNoCais, long semente) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL_PALLETS));
		// o cais: as duas fileiras de dentro (a de fora fica junto do vagão)
		cais(v, w, d, r);
		// dentro, junto de cada porta do cais e da frente (do lado do vão, para a porta ficar livre)
		Pode noGalpao = (x, z) -> x > bx0 && x < bx1 && z > bz0 && z < bz1;
		for (int[] porta : portas(portasNoCais, bx0, bx1, bz1, -1)) {
			if (r.nextDouble() < JUNTO_DA_PORTA) {
				int lado = r.nextBoolean() ? 1 : -1;
				grupo(v, porta[0] + lado * (2 + r.nextInt(2)), 1, porta[1], lado, 0, 1 + r.nextInt(3), r.nextBoolean(), DENTRO, r,
						foraDaPorta(noGalpao, porta));
			}
		}
		for (int[] porta : portas(portasNaFrente, bx0, bx1, bz0, 1)) {
			if (r.nextDouble() < JUNTO_DA_PORTA) {
				int lado = r.nextBoolean() ? 1 : -1;
				grupo(v, porta[0] + lado * (2 + r.nextInt(2)), 1, porta[1], lado, 0, 1 + r.nextInt(3), r.nextBoolean(), DENTRO, r,
						foraDaPorta(noGalpao, porta));
			}
		}
		// as fileiras de estoque ao longo das paredes dos lados
		for (int x : new int[] {bx0 + 1, bx1 - 1}) {
			if (r.nextDouble() < ESTOQUE && bz1 - bz0 > 6) {
				int z = bz0 + 3 + r.nextInt(Math.max(1, bz1 - bz0 - 6));
				grupo(v, x, 1, z, 0, r.nextBoolean() ? 1 : -1, 2 + r.nextInt(5), false, DENTRO, r, noGalpao);
			}
		}
		// o pátio de manobra: na fileira junto da parede (fora das vagas), do lado de uma porta da frente
		for (int[] porta : portas(portasNaFrente, bx0, bx1, bz0, -1)) {
			if (r.nextDouble() < NA_FRENTE) {
				int lado = r.nextBoolean() ? 1 : -1;
				grupo(v, porta[0] + lado * (2 + r.nextInt(2)), 1, porta[1], lado, 0, 1 + r.nextInt(2), false, FORA, r,
						foraDaPorta((x, z) -> z == bz0 - 1, porta));
			}
		}
	}

	/**
	 * Os pallets do pátio de carga e do pórtico (de w por d): na beira dos corredores (a fileira de cima ou a de baixo de cada um,
	 * menos o da frente quando ali são as vagas), fora das pilhas ('ocupado'); sem corredores, de 1 a 3 grupos onde houver lugar
	 * (fora da faixa das vagas); no cais (se tem), como no armazém.
	 */
	static void noPatioDeCarga(Volume v, int w, int d, boolean cais, boolean[][] ocupado, List<int[]> corredores, boolean vagas, long semente) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL_PALLETS));
		if (cais) {
			cais(v, w, d, r);
		}
		int fimDasVagas = vagas ? PrediosDaFerrovia.VAGAS_ATE + 1 : 0;
		if (corredores.isEmpty()) {
			int grupos = 1 + r.nextInt(3);
			for (int k = 0; k < grupos; k++) {
				int x = 1 + r.nextInt(Math.max(1, w - 2));
				int z = fimDasVagas + 1 + r.nextInt(Math.max(1, d - PrediosDaFerrovia.CAIS - 2 - fimDasVagas));
				grupo(v, x, 1, z, r.nextBoolean() ? 1 : -1, 0, 1 + r.nextInt(3), r.nextBoolean(), NO_PATIO, r,
						(a, b) -> livre(ocupado, a, b) && b > fimDasVagas && b < d - PrediosDaFerrovia.CAIS);
			}
			return;
		}
		for (int[] c : corredores) {
			if (vagas && c[1] <= 1 || r.nextDouble() >= NO_CORREDOR) {
				continue;
			}
			int z = r.nextBoolean() ? c[1] : c[3];
			int x = c[0] + r.nextInt(Math.max(1, c[2] - c[0] + 1));
			grupo(v, x, 1, z, r.nextBoolean() ? 1 : -1, 0, 1 + r.nextInt(4), false, NO_PATIO, r,
					(a, b) -> livre(ocupado, a, b) && a >= c[0] && a <= c[2] && b >= c[1] && b <= c[3]);
		}
	}

	/**
	 * Os pallets do mercado (de w por d): o corpo de bx0..bx1 × bz0..bz1, a parede do estoque em pz (ou -1, sem estoque), a porta de
	 * carga na parede do lado 'doca' (de bz1 - 3 a bz1 - 1) com o pátio de concreto na coluna 'fora', e o estacionamento de z = 0 a
	 * pk - 1 (pk = 0: sem).
	 */
	static void noMercado(Volume v, int w, int d, int bx0, int bx1, int bz0, int bz1, int pz, int doca, int fora, int pk, long semente) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL_PALLETS));
		// o estoque do fundo (ou o salão perto da porta de carga, sem ele): longe das colunas da porta (a passagem fica livre)
		int z0 = pz > 0 ? pz + 1 : Math.max(bz0 + 2, bz1 - 6);
		int grupos = r.nextInt(3);
		int dentro = doca == bx1 ? bx1 - 1 : bx0 + 1;
		int meio = (bx0 + bx1) / 2;
		Pode noEstoque = (x, z) -> x > bx0 && x < bx1 && z >= z0 && z < bz1 && !(Math.abs(x - dentro) <= 1 && z >= bz1 - 4)
				&& !(pz > 0 && Math.abs(x - meio) <= 1 && z == pz + 1);
		for (int k = 0; k < grupos; k++) {
			int x = bx0 + 1 + r.nextInt(Math.max(1, bx1 - bx0 - 1));
			int z = z0 + r.nextInt(Math.max(1, bz1 - z0));
			grupo(v, x, 1, z, r.nextBoolean() ? 1 : -1, 0, 1 + r.nextInt(2), r.nextDouble() < 0.3, NO_ESTOQUE, r, noEstoque);
		}
		// o pátio de concreto da porta de carga: nas pontas dele (a frente da porta fica livre)
		if (r.nextDouble() < NO_PATIO_DA_DOCA) {
			grupo(v, fora, 1, r.nextBoolean() ? bz1 - 4 : bz1, 0, 0, 1, false, FORA, r, (x, z) -> z < bz1 - 3 || z > bz1 - 1);
		}
		// o canto do estacionamento junto da fachada
		if (pk >= 5 && r.nextDouble() < NO_ESTACIONAMENTO) {
			int x = r.nextBoolean() ? 0 : w - 1;
			grupo(v, x, 1, pk - 1 - r.nextInt(2), 0, -1, 1 + r.nextInt(2), false, FORA, r, (a, b) -> a == x && b < pk);
		}
	}

	// ============================================================================================ as contas
	/** O cais: os grupos nas duas fileiras de dentro do deque (z = d - 3 e d - 2), no lugar da laje (PALLET_NA_LAJE). */
	private static void cais(Volume v, int w, int d, SplittableRandom r) {
		int grupos = (int) (r.nextDouble() + (w - 2) / (double) CAIS_POR_GRUPO);
		for (int k = 0; k < grupos; k++) {
			int x = 1 + r.nextInt(Math.max(1, w - 2));
			int z = d - 3 + r.nextInt(2);
			int n = 1 + r.nextInt(3);
			boolean largo = r.nextDouble() < 0.3;
			int rumo = r.nextInt(4);
			for (int i = 0; i < n; i++) {
				for (int j = 0; j < (largo ? 2 : 1); j++) {
					int zz = z == d - 3 ? z + j : z - j;
					if (v.em(x + i, 1, zz) == Peca.LAJE_DE_CONCRETO && !v.em(x + i, 2, zz).solida()) {
						v.por(x + i, 1, zz, Peca.PALLET_NA_LAJE, rumo + (r.nextDouble() < 0.25 ? 1 : 0));
					}
				}
			}
		}
	}

	/**
	 * As portas de carga de uma parede (os meios dos vãos, como PrediosDaFerrovia.portas) e a fileira de dentro ou de fora dela
	 * ('lado': +1 para +z, -1 para -z): {x do meio, z da fileira}.
	 */
	private static int[][] portas(int quantas, int bx0, int bx1, int z, int lado) {
		int vao = (bx1 - bx0) / (quantas + 1);
		int[][] saida = new int[quantas][];
		int n = 0;
		for (int k = 1; k <= quantas; k++) {
			int meio = bx0 + k * vao;
			if (meio - 1 <= bx0 || meio + 1 >= bx1) {
				continue;
			}
			saida[n++] = new int[] {meio, z + lado};
		}
		return java.util.Arrays.copyOf(saida, n);
	}

	/** Onde um grupo pode pôr pallet (as colunas do desenho): o pedaço do lugar, fora das portas e das pilhas. */
	@FunctionalInterface
	interface Pode {
		boolean em(int x, int z);
	}

	/** O pedaço 'pode', menos a frente da porta (o vão de 3 e um de cada lado). */
	private static Pode foraDaPorta(Pode pode, int[] porta) {
		return (x, z) -> pode.em(x, z) && Math.abs(x - porta[0]) > 2;
	}

	/** A coluna (x, z) do desenho está fora do 'ocupado' (as pilhas de contêineres, a guarita, as vagas)? */
	private static boolean livre(boolean[][] ocupado, int x, int z) {
		return x >= 0 && z >= 0 && x < ocupado.length && z < ocupado[0].length && !ocupado[x][z];
	}

	/**
	 * Um grupo de 'n' pallets a partir de (x, z), na direção (dx, dz) (sem direção: um só), em duas fileiras se 'largo'; cada um só
	 * onde o lugar deixa ('pode': o pedaço dele, fora das portas e das pilhas), há chão firme embaixo (o piso, o concreto, o
	 * asfalto, o chão) e a célula e a de cima estão livres. A peça de cada um pelos pesos do lugar; o rumo do grupo (às vezes um
	 * torto).
	 */
	private static void grupo(Volume v, int x, int y, int z, int dx, int dz, int n, boolean largo, double[] pesos, SplittableRandom r, Pode pode) {
		int rumo = r.nextInt(4);
		int ox = dz != 0 ? 1 : 0;
		int oz = dx != 0 ? 1 : 0;
		if (dx == 0 && dz == 0) {
			n = 1;
			largo = false;
		}
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < (largo ? 2 : 1); j++) {
				int px = x + dx * i + ox * j;
				int pz = z + dz * i + oz * j;
				if (!pode.em(px, pz) || !cabe(v, px, y, pz)) {
					continue;
				}
				double u = r.nextDouble() * (pesos[0] + pesos[1] + pesos[2]);
				Peca peca = u < pesos[0] ? Peca.PALLET_VAZIO : u < pesos[0] + pesos[1] ? Peca.PALLET_PILHA : Peca.PALLET_CARGA;
				v.por(px, y, pz, peca, rumo + (r.nextDouble() < 0.2 ? 1 : 0));
			}
		}
	}

	/** O pallet cabe em (x, y, z)? O chão firme embaixo (as faixas das vagas não são chão firme), a célula e a de cima livres. */
	static boolean cabe(Volume v, int x, int y, int z) {
		if (!v.dentro(x, y, z)) {
			return false;
		}
		Peca chao = v.em(x, y - 1, z);
		boolean firme = chao == Peca.PISO || chao == Peca.CONCRETO || chao == Peca.ASFALTO || chao == Peca.CHAO || chao == Peca.CALCADA;
		return firme && !v.em(x, y, z).solida() && !v.em(x, y + 1, z).solida();
	}
}
