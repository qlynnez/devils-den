package com.devilsden.ruinas.cidade;

import java.util.Arrays;

/**
 * O prédio desenhado, bloco a bloco, antes de ir para o mundo: uma caixa de Peca com x (largura), y
 * (altura, a partir do piso do térreo) e z (profundidade). Fora da caixa, é NADA.
 */
public final class Volume {
	public final int largura;
	public final int altura;
	public final int profundidade;
	private final Peca[] celulas;

	public Volume(int largura, int altura, int profundidade) {
		this.largura = largura;
		this.altura = altura;
		this.profundidade = profundidade;
		this.celulas = new Peca[largura * altura * profundidade];
		Arrays.fill(this.celulas, Peca.NADA);
	}

	public boolean dentro(int x, int y, int z) {
		return x >= 0 && y >= 0 && z >= 0 && x < this.largura && y < this.altura && z < this.profundidade;
	}

	public Peca em(int x, int y, int z) {
		return this.dentro(x, y, z) ? this.celulas[(y * this.profundidade + z) * this.largura + x] : Peca.NADA;
	}

	public void por(int x, int y, int z, Peca peca) {
		if (this.dentro(x, y, z)) {
			this.celulas[(y * this.profundidade + z) * this.largura + x] = peca;
		}
	}

	/** Põe a peça só onde ainda não há nada sólido. */
	public void porSeVazio(int x, int y, int z, Peca peca) {
		if (!this.em(x, y, z).solida()) {
			this.por(x, y, z, peca);
		}
	}

	/**
	 * O mesmo prédio girado: a frente desenhada (norte, z = 0) vai para o lado 'frente' do lote. Nas
	 * frentes leste e oeste, a largura e a profundidade trocam de lugar.
	 */
	public Volume girado(Predio.Frente frente) {
		boolean troca = frente == Predio.Frente.LESTE || frente == Predio.Frente.OESTE;
		int w = troca ? this.profundidade : this.largura;
		int d = troca ? this.largura : this.profundidade;
		Volume girado = new Volume(w, this.altura, d);
		for (int y = 0; y < this.altura; y++) {
			for (int z = 0; z < this.profundidade; z++) {
				for (int x = 0; x < this.largura; x++) {
					int lx;
					int lz;
					switch (frente) {
						case LESTE -> {
							lx = w - 1 - z;
							lz = x;
						}
						case SUL -> {
							lx = w - 1 - x;
							lz = d - 1 - z;
						}
						case OESTE -> {
							lx = z;
							lz = d - 1 - x;
						}
						default -> {
							lx = x;
							lz = z;
						}
					}
					girado.por(lx, y, lz, this.em(x, y, z).girada(frente));
				}
			}
		}
		return girado;
	}

	/** Quantas células têm esta peça. */
	public int contar(Peca peca) {
		int n = 0;
		for (Peca p : this.celulas) {
			if (p == peca) {
				n++;
			}
		}
		return n;
	}
}
