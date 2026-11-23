package com.devilsden.ruinas.estrada;

/**
 * A FICHA DA DEFENSA (a frente B3 dos ajustes da Alpha, 22/11/2026; o pedido do dono: os guard rails que se emendam como os trilhos; a opção
 * B do escopo): o pedaço da linha que o bloco dono desenha, guardado no block entity dele (o DefensaBlockEntity) e desenhado pelo cliente (o
 * DefensaRenderer, pelo DesenhoDaDefensa), como a lança da cancela e o arame da cerca. Sai da conta pura (Defensas e TracadoDaDefensa).
 * <ul>
 * <li>A ENTRADA (a), o MEIO (m: o ponto do poste) e a SAÍDA (b), em blocos, relativos ao canto do bloco dono (o y relativo ao pé dele). O y é
 * o NÍVEL da lâmina, a altura contínua do greide (a lâmina sobe sem degrau): a entrada de um é a saída do vizinho, no mesmo número.</li>
 * <li>A NORMAL para a pista na entrada e na saída (unitária, no chão): a da linha na junta, a mesma dos dois vizinhos (a meia-esquadria).</li>
 * <li>O AMASSADO (px para fora e para baixo) na entrada, no meio e na saída: a amassada e o poste torto como um afundamento contínuo.</li>
 * <li>O FIM de cada ponta: CONTINUA (o vizinho de pé), PONTA (o trecho acaba pelo projeto: a lâmina desce até o chão) ou CORTE (o vizinho
 * estragado: a lâmina acaba seca).</li>
 * <li>O VIZINHO de cada ponta (dx, dy, dz do bloco dono dele; o "faltou" do cliente: o vizinho quebrado vira o CORTE), ou {@link #SEM}.</li>
 * <li>O POSTE: um a cada 2 pedaços (as defensas de verdade).</li>
 * </ul>
 */
public record FichaDaDefensa(float ax, float ay, float az, float mx, float my, float mz, float bx, float by, float bz, float nax, float naz,
		float nbx, float nbz, float foraA, float baixoA, float foraM, float baixoM, float foraB, float baixoB, int fimA, int fimB, int vizA,
		int vizB, boolean poste) {
	/** Os fins de uma ponta. */
	public static final int CONTINUA = 0, PONTA = 1, CORTE = 2;
	/** O vizinho que não tem bloco. */
	public static final int SEM = Integer.MIN_VALUE;
	/** A versão da codificação (a 1ª posição do int[]). */
	static final int VERSAO = 1;
	static final int TAMANHO = 25;

	/** O vizinho (dx, dy, dz, cada um de −127 a 127) num int. */
	public static int vizinho(int dx, int dy, int dz) {
		return (dx + 128) << 16 | (dy + 128) << 8 | dz + 128;
	}

	/** O dx, o dy e o dz do vizinho, ou null para o {@link #SEM}. */
	public static int[] doVizinho(int v) {
		if (v == SEM) {
			return null;
		}
		return new int[] {(v >> 16 & 0xFF) - 128, (v >> 8 & 0xFF) - 128, (v & 0xFF) - 128};
	}

	/** O fim da ponta 0 (a entrada) ou 1 (a saída). */
	public int fim(int ponta) {
		return ponta == 0 ? this.fimA : this.fimB;
	}

	/** A mesma ficha com outros fins (o "faltou" do cliente). */
	public FichaDaDefensa comFins(int a, int b) {
		return a == this.fimA && b == this.fimB ? this
				: new FichaDaDefensa(this.ax, this.ay, this.az, this.mx, this.my, this.mz, this.bx, this.by, this.bz, this.nax, this.naz, this.nbx,
						this.nbz, this.foraA, this.baixoA, this.foraM, this.baixoM, this.foraB, this.baixoB, a, b, this.vizA, this.vizB, this.poste);
	}

	/** A ficha num int[] (o NBT do block entity): a versão, os floats pelos bits, os ints. */
	public int[] codificar() {
		float[] f = {this.ax, this.ay, this.az, this.mx, this.my, this.mz, this.bx, this.by, this.bz, this.nax, this.naz, this.nbx, this.nbz, this.foraA,
				this.baixoA, this.foraM, this.baixoM, this.foraB, this.baixoB};
		int[] r = new int[TAMANHO];
		r[0] = VERSAO;
		for (int i = 0; i < f.length; i++) {
			r[1 + i] = Float.floatToIntBits(f[i]);
		}
		r[20] = this.fimA;
		r[21] = this.fimB;
		r[22] = this.vizA;
		r[23] = this.vizB;
		r[24] = this.poste ? 1 : 0;
		return r;
	}

	/** A ficha do int[], ou null (o tamanho ou a versão de outro jeito, um número que não é número). */
	public static FichaDaDefensa decodificar(int[] r) {
		if (r == null || r.length != TAMANHO || r[0] != VERSAO) {
			return null;
		}
		float[] f = new float[19];
		for (int i = 0; i < f.length; i++) {
			f[i] = Float.intBitsToFloat(r[1 + i]);
			if (!Float.isFinite(f[i])) {
				return null;
			}
		}
		if (r[20] < CONTINUA || r[20] > CORTE || r[21] < CONTINUA || r[21] > CORTE) {
			return null;
		}
		return new FichaDaDefensa(f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8], f[9], f[10], f[11], f[12], f[13], f[14], f[15], f[16], f[17],
				f[18], r[20], r[21], r[22], r[23], r[24] != 0);
	}
}
