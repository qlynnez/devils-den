package com.devilsden.carros;

/**
 * A ficha de um carro abandonado (M4a): onde fica, para onde aponta e como está. Conta pura: sai da
 * Frota (da estrada e da semente do mundo), e o bloco do meio do carro (CarroBlockEntity) guarda uma
 * cópia para o desenho.
 *
 * @param tipo o modelo (hatch, sedã, picape, van)
 * @param x o meio do carro, em blocos
 * @param z o meio do carro, em blocos
 * @param chao a altura do chão debaixo dele (o topo do asfalto, ou o da laje: x,5)
 * @param rumo para onde a frente aponta, como o "yaw" do jogo (0 sul, 90 oeste, 180 norte, 270 leste)
 * @param inclinacao a subida da estrada ao longo do carro, em graus (a frente mais alta: positiva)
 * @param cor a cor da pintura (RGB), desbotada
 * @param ferrugem de 0 (nada) a 3 (muita)
 * @param vidro 0 inteiro, 1 trincado, 2 sem vidro
 * @param rodas 0 com os pneus, 1 só os aros (sem os pneus, 1,5 pixel mais baixo), 2 sem as rodas (a lataria no chão)
 * @param portaAberta -1 nenhuma, 0 a da esquerda, 1 a da direita, 2 o porta-malas
 * @param portaFaltando -1 nenhuma, 0 a da esquerda, 1 a da direita
 * @param capotado de rodas para cima
 * @param fila quantos carros tem o engarrafamento dele (0: sozinho)
 * @param semente o sorteio do carro
 */
public record Carro(TipoDeCarro tipo, double x, double z, double chao, float rumo, float inclinacao, int cor, int ferrugem, int vidro,
		int rodas, int portaAberta, int portaFaltando, boolean capotado, int fila, long semente) {
	/** Quanto o carro desce (blocos) sem os pneus (só os aros) ou sem as rodas; o capotado fica de teto no chão. */
	public double baixar() {
		return this.capotado ? 0 : this.rodas == 1 ? 1.5 / 16 : this.rodas == 2 ? 3 / 16.0 : 0;
	}

	/** O bloco do meio do carro (onde fica o CarroBlockEntity): a coluna do meio, a primeira camada acima do chão. */
	public int mestreX() {
		return (int) Math.floor(this.x);
	}

	public int mestreY() {
		return (int) Math.ceil(this.chao - 1e-9);
	}

	public int mestreZ() {
		return (int) Math.floor(this.z);
	}
}
