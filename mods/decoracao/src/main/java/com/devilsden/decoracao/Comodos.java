package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Volume;

/**
 * Os CÔMODOS de um prédio desenhado (o Volume pronto das Ruínas, já com o estrago e a queda), sem o jogo (a 1ª leva da decoração,
 * 15/10/2026; o plano, seção 3). A regra é a do lugar de guardar das Ruínas (Arquiteto.lugarDeGuardar): a célula do cômodo tem o piso
 * firme embaixo (PISO, LAJE, as lajes com viga), o AR nela e nada sólido em cima, e um teto até 3 andares acima. As células vizinhas
 * (em cruz, no mesmo y) formam o cômodo; a parede, o vidro e a grade separam.
 *
 * A PORTA é o GARGALO: a célula boa com sólido dos dois lados num eixo e livre dos dois lados no outro (o vão da porta na parede, o
 * corredor de 1). Ela fica fora dos cômodos (nada se põe nela) e separa uma sala da outra. As ENTRADAS do cômodo são as células dele
 * coladas numa porta ou num vão que não é cômodo (o buraco do estrago, a beira do lote, o vão da escada): nada se põe nelas, e o caminho
 * dos móveis parte delas.
 *
 * O cômodo A CÉU ABERTO (a praça e o parque): o piso é a calçada, o chão, o piso ou o concreto, só no y 1, sem teto.
 */
public final class Comodos {
	private Comodos() {
	}

	/** Um cômodo: o y (a partir do piso do térreo), as células (x + z * largura do Volume), as entradas e as reservadas. */
	public static final class Comodo {
		public final int y;
		public final int largura;
		public final int[] celulas;
		/** As células do cômodo coladas numa porta ou num vão. */
		public final boolean[] entrada;
		/** As que não recebem móvel: as entradas e as perto da escada (a 1, como o pertoDeEscada das Ruínas). */
		public final boolean[] reservada;
		/** Os lados (bits: 1 norte, 2 leste, 4 sul, 8 oeste) com uma parede de encostar, por célula do Volume. */
		public final byte[] paredes;
		/** Os lados com um VIDRO (a vitrine, a janela; os mesmos bits): as prateleiras e a vitrine da loja encostam nele (a 2ª leva). */
		public final byte[] vidros;
		/** A peça embaixo de cada célula (a praça: a calçada ou o chão). */
		public final Peca[] piso;
		final boolean[] dele;

		Comodo(int y, int largura, int profundidade, List<Integer> celulas) {
			this.y = y;
			this.largura = largura;
			this.celulas = celulas.stream().mapToInt(Integer::intValue).toArray();
			int n = largura * profundidade;
			this.entrada = new boolean[n];
			this.reservada = new boolean[n];
			this.paredes = new byte[n];
			this.vidros = new byte[n];
			this.piso = new Peca[n];
			this.dele = new boolean[n];
			for (int c : this.celulas) {
				this.dele[c] = true;
			}
		}

		public boolean contem(int x, int z) {
			return x >= 0 && z >= 0 && x < this.largura && z * this.largura + x < this.dele.length && this.dele[z * this.largura + x];
		}

		public int tamanho() {
			return this.celulas.length;
		}

		public int quantasEntradas() {
			int n = 0;
			for (int c : this.celulas) {
				n += this.entrada[c] ? 1 : 0;
			}
			return n;
		}
	}

	public static final int[] DX = {0, 1, 0, -1};
	public static final int[] DZ = {-1, 0, 1, 0};

	/** Os cômodos de dentro do prédio, andar por andar (o y crescente), cada um na ordem da busca. */
	public static List<Comodo> de(Volume v) {
		return buscar(v, false);
	}

	/** Os pedaços a céu aberto (a praça, o parque): só no y 1. */
	public static List<Comodo> aoAr(Volume v) {
		return buscar(v, true);
	}

	private static List<Comodo> buscar(Volume v, boolean aoAr) {
		int w = v.largura;
		int d = v.profundidade;
		List<Comodo> saida = new ArrayList<>();
		int yMax = aoAr ? 1 : v.altura - 2;
		for (int y = 1; y <= yMax; y++) {
			boolean[] boa = new boolean[w * d];
			boolean[] porta = new boolean[w * d];
			boolean alguma = false;
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					if (aoAr ? boaAoAr(v, x, y, z) : boa(v, x, y, z)) {
						boa[z * w + x] = true;
						alguma = true;
						porta[z * w + x] = !aoAr && gargalo(v, x, y, z);
					}
				}
			}
			if (!alguma) {
				continue;
			}
			boolean[] visto = new boolean[w * d];
			for (int i = 0; i < w * d; i++) {
				if (!boa[i] || porta[i] || visto[i]) {
					continue;
				}
				List<Integer> celulas = new ArrayList<>();
				int[] fila = new int[w * d];
				int ini = 0;
				int fim = 0;
				fila[fim++] = i;
				visto[i] = true;
				while (ini < fim) {
					int c = fila[ini++];
					celulas.add(c);
					int cx = c % w;
					int cz = c / w;
					for (int k = 0; k < 4; k++) {
						int nx = cx + DX[k];
						int nz = cz + DZ[k];
						if (nx < 0 || nz < 0 || nx >= w || nz >= d) {
							continue;
						}
						int ni = nz * w + nx;
						if (boa[ni] && !porta[ni] && !visto[ni]) {
							visto[ni] = true;
							fila[fim++] = ni;
						}
					}
				}
				Comodo cm = new Comodo(y, w, d, celulas);
				for (int c : cm.celulas) {
					int cx = c % w;
					int cz = c / w;
					cm.piso[c] = v.em(cx, y - 1, cz);
					byte p = 0;
					byte vd = 0;
					for (int k = 0; k < 4; k++) {
						int nx = cx + DX[k];
						int nz = cz + DZ[k];
						Peca vizinha = v.em(nx, y, nz);
						if (encostavel(vizinha)) {
							p |= (byte) (1 << k);
						} else if (vidro(vizinha)) {
							vd |= (byte) (1 << k);
						}
						boolean dentroDoLote = nx >= 0 && nz >= 0 && nx < w && nz < d;
						boolean vao = !vizinha.solida() && (!dentroDoLote || !boa[nz * w + nx] || porta[nz * w + nx]);
						if (vao) {
							cm.entrada[c] = true;
						}
					}
					cm.paredes[c] = p;
					cm.vidros[c] = vd;
					cm.reservada[c] = cm.entrada[c] || (!aoAr && pertoDeEscada(v, cx, y, cz));
				}
				saida.add(cm);
			}
		}
		return saida;
	}

	/** A célula de dentro: o piso firme embaixo, o ar nela, nada sólido em cima e um teto até 3 andares acima. */
	static boolean boa(Volume v, int x, int y, int z) {
		Peca chao = v.em(x, y - 1, z);
		boolean piso = chao == Peca.PISO || chao == Peca.LAJE || chao == Peca.LAJE_VIGA_X || chao == Peca.LAJE_VIGA_Z;
		if (!piso || v.em(x, y, z) != Peca.AR || v.em(x, y + 1, z).solida()) {
			return false;
		}
		for (int k = 2; k <= 12; k++) {
			if (v.em(x, y + k, z).solida()) {
				return true;
			}
		}
		return false;
	}

	/** A célula a céu aberto (a praça, o parque): a calçada, o chão, o piso ou o concreto embaixo, e nada sólido nela nem em cima. */
	static boolean boaAoAr(Volume v, int x, int y, int z) {
		Peca chao = v.em(x, y - 1, z);
		boolean piso = chao == Peca.CALCADA || chao == Peca.CHAO || chao == Peca.PISO || chao == Peca.CONCRETO || chao == Peca.ENTULHO;
		return piso && !v.em(x, y, z).solida() && !v.em(x, y + 1, z).solida();
	}

	/** O vão da porta (ou o corredor de 1): sólido dos dois lados num eixo, livre dos dois no outro. */
	static boolean gargalo(Volume v, int x, int y, int z) {
		boolean emX = v.em(x - 1, y, z).solida() && v.em(x + 1, y, z).solida();
		boolean emZ = v.em(x, y, z - 1).solida() && v.em(x, y, z + 1).solida();
		return emX != emZ;
	}

	/** Uma parede de verdade, para encostar (a mesma lista das Ruínas: não o vidro, a grade, o portão nem a escada). */
	static boolean encostavel(Peca peca) {
		return switch (peca) {
			case PAREDE, PAREDE_GASTA, BASE, PILAR, FAIXA, CONCRETO, CHAPA, PAINEL_VERMELHO, PAINEL_AZUL, PAINEL_VERDE, PAINEL_AMARELO,
					PAINEL_BRANCO -> true;
			default -> false;
		};
	}

	/** O vidro (inteiro ou quebrado, o fumê): a vitrine e a janela, onde a prateleira também encosta. */
	static boolean vidro(Peca peca) {
		return switch (peca) {
			case VIDRO_X, VIDRO_Z, VIDRO_QUEBRADO_X, VIDRO_QUEBRADO_Z, VIDRO_FUME -> true;
			default -> false;
		};
	}

	/** A escada a 1 bloco (em cima, embaixo, em volta): o caminho de subir fica livre. */
	static boolean pertoDeEscada(Volume v, int x, int y, int z) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (int dy = -1; dy <= 1; dy++) {
					if (v.em(x + dx, y + dy, z + dz).escada()) {
						return true;
					}
				}
			}
		}
		return false;
	}
}
