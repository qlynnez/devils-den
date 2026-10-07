package com.devilsden.carros;

import java.util.Locale;

/**
 * Os tipos de carro (M4a, proposta do agente): o hatch, o sedã, a picape e a van. As medidas são as dos
 * modelos que lab/gera_carros.py escreve (os .bbmodel em assets/devilsden_carros/models/carro/), em
 * pixels (1/16 de bloco), com a frente em -z: o comprimento de para-choque a para-choque, a largura e o
 * PERFIL, a altura do teto ao longo do carro ({de, até, altura}). O CarrosTest confere que batem com os
 * modelos.
 */
public enum TipoDeCarro {
	HATCH(58, 28, 35, 1.5F, -18, 17, 1.0F, 3, new int[][] {{-29, -9, 13}, {-9, 25, 23}, {25, 29, 13}}),
	SEDA(68, 28, 30, 1.2F, -22, 22, 1.2F, 3, new int[][] {{-34, -11, 13}, {-11, 18, 23}, {18, 34, 14}}),
	PICAPE(74, 30, 20, -1.5F, -24, 23, 1.6F, 3, new int[][] {{-37, -14, 13}, {-14, 6, 24}, {6, 37, 18}}),
	VAN(68, 30, 15, 1.4F, -21, 21, 1.8F, 1, new int[][] {{-34, -28, 12}, {-28, 34, 30}});

	public final int comprimento;
	public final int largura;
	/** O peso no sorteio do tipo. */
	public final int peso;
	/**
	 * Quanto o porta-malas gira para abrir (radianos, em volta da dobradiça, no modelo): a tampa de trás
	 * do hatch e a porta da van sobem (presas no alto), a tampa do sedã levanta (presa na frente dela) e
	 * a da caçamba da picape desce (presa embaixo).
	 */
	public final float abertura;
	/** Os eixos (pixels do meio do carro, a frente em -z): onde as rodas encostam no chão. */
	public final int eixoFrente;
	public final int eixoTras;
	/** O peso relativo (o hatch é 1): na batida da fila, o mais leve amassa mais (Amassado.engavetamento). */
	public final float massa;
	/** Quanto o teto afundado desce (pixels; o que lab/amassados.py faz: 3 nos carros, 1 na van, de teto alto e chato). */
	public final int afundaTeto;
	private final int[][] perfil;

	TipoDeCarro(int comprimento, int largura, int peso, float abertura, int eixoFrente, int eixoTras, float massa, int afundaTeto, int[][] perfil) {
		this.comprimento = comprimento;
		this.largura = largura;
		this.peso = peso;
		this.abertura = abertura;
		this.eixoFrente = eixoFrente;
		this.eixoTras = eixoTras;
		this.massa = massa;
		this.afundaTeto = afundaTeto;
		this.perfil = perfil;
	}

	/** A altura do carro (pixels) no ponto 'z' do comprimento (pixels, a frente em -z); 0 fora dele. */
	public int altura(double z) {
		for (int[] trecho : this.perfil) {
			if (z >= trecho[0] && z <= trecho[1]) {
				return trecho[2];
			}
		}
		return 0;
	}

	/** Quanto o fundo do veículo (o ponto mais baixo, em pixels) fica acima da linha das rodas: com pneus, 0; só os aros, 1,5; sem rodas, 3. */
	public static double fundo(int rodas) {
		return rodas == 1 ? 1.5 : rodas == 2 ? 3 : 0;
	}

	/**
	 * A seção do veículo (o corte de lado a lado, em blocos: x para a direita, y para cima), para o assento da
	 * Postura; o teto amassado desce (o capotado de teto afundado encosta o teto baixo no chão).
	 */
	public double[][] secao(int rodas, int amassado) {
		double w = this.largura / 32.0;
		double b = fundo(rodas) / 16.0;
		double h = (this.alturaMaxima() - Amassado.afundamento(this, amassado)) / 16.0;
		return new double[][] {{-w, b}, {w, b}, {w, h}, {-w, h}};
	}

	/**
	 * As caixas do volume (uma por trecho do perfil), em blocos: {x0, y0, z0, x1, y1, z1}, para a colisão. A
	 * ponta batida recua (o canto que menos recuou: a caixa não fica menor que o desenho) e o teto amassado desce.
	 */
	public double[][] caixas(int rodas, int amassado) {
		double w = this.largura / 32.0;
		double b = fundo(rodas) / 16.0;
		int afunda = Amassado.afundamento(this, amassado);
		int alta = this.alturaMaxima();
		double[][] c = new double[this.perfil.length][];
		for (int i = 0; i < this.perfil.length; i++) {
			int[] p = this.perfil[i];
			double z0 = p[0] / 16.0;
			double z1 = p[1] / 16.0;
			if (i == 0) {
				z0 = Math.min(z1, z0 + Amassado.recuoMinimo(Amassado.Zona.FRENTE, Amassado.forma(amassado, Amassado.Zona.FRENTE)) / 16.0);
			}
			if (i == this.perfil.length - 1) {
				z1 = Math.max(z0, z1 - Amassado.recuoMinimo(Amassado.Zona.TRASEIRA, Amassado.forma(amassado, Amassado.Zona.TRASEIRA)) / 16.0);
			}
			int topo = p[2] == alta ? p[2] - afunda : p[2];
			c[i] = new double[] {-w, b, z0, w, Math.max(b + 1 / 16.0, topo / 16.0), z1};
		}
		return c;
	}

	/** A rolagem a partir da qual o veículo tomba sozinho (graus): o centro de massa no meio da altura. */
	public double tombaEm() {
		return Math.toDegrees(Math.atan2(this.largura / 2.0, this.alturaMaxima() / 2.0));
	}

	/** A altura maior do carro (pixels). */
	public int alturaMaxima() {
		int maior = 0;
		for (int[] trecho : this.perfil) {
			maior = Math.max(maior, trecho[2]);
		}
		return maior;
	}

	/** O nome do arquivo (hatch, seda, picape, van). */
	public String nome() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	/** O tipo sorteado pelo peso de cada um (u de 0 a 1). */
	public static TipoDeCarro sortear(double u) {
		int total = 0;
		for (TipoDeCarro t : values()) {
			total += t.peso;
		}
		double alvo = u * total;
		for (TipoDeCarro t : values()) {
			alvo -= t.peso;
			if (alvo < 0) {
				return t;
			}
		}
		return HATCH;
	}
}
