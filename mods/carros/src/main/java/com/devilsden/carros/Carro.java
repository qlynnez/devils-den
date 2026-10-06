package com.devilsden.carros;

/**
 * A ficha de um carro abandonado (M4a): onde fica, para onde aponta e como está. Conta pura: sai da
 * Frota (da estrada e da semente do mundo), e o bloco do meio do carro (CarroBlockEntity) guarda uma
 * cópia para o desenho.
 *
 * @param tipo o modelo (hatch, sedã, picape, van...)
 * @param x o meio do carro, em blocos
 * @param z o meio do carro, em blocos
 * @param chao a altura do chão debaixo do meio do carro, já assentado: o veículo desce ou sobe até
 *        encostar no asfalto de verdade (os degraus de meio bloco) ou no que o apoia (Frota.assentar)
 * @param rumo para onde a frente aponta, como o "yaw" do jogo (0 sul, 90 oeste, 180 norte, 270 leste)
 * @param inclinacao a subida da estrada ao longo do carro, em graus (a frente mais alta: positiva)
 * @param rolagem o giro em volta do comprimento, em graus: positiva desce o lado direito; 0 de rodas, ±90
 *        de lado, 180 capotado, o resto na diagonal (Postura); a rolagem pequena do carro torto na subida
 * @param apoio onde o veículo se apoia (o chão, ou, na diagonal, o barranco, a areia, o poste...)
 * @param cor a cor da pintura (RGB), desbotada
 * @param ferrugem de 0 (nada) a 3 (muita)
 * @param vidro 0 inteiro, 1 trincado, 2 sem vidro
 * @param rodas 0 com os pneus, 1 só os aros (o carro desce 1,5 pixel), 2 sem as rodas (a lataria no chão)
 * @param portaAberta -1 nenhuma, 0 a da esquerda, 1 a da direita, 2 o porta-malas
 * @param portaFaltando -1 nenhuma, 0 a da esquerda, 1 a da direita
 * @param fila quantos carros tem o engarrafamento dele (0: sozinho)
 * @param semente o sorteio do carro
 */
public record Carro(TipoDeCarro tipo, double x, double z, double chao, float rumo, float inclinacao, float rolagem, Postura.Apoio apoio, int cor,
		int ferrugem, int vidro, int rodas, int portaAberta, int portaFaltando, int fila, long semente) {
	/** O jeito do veículo pela rolagem: de rodas, na diagonal, de lado, tombado ou capotado. */
	public Postura.Jeito postura() {
		return Postura.Jeito.de(this.rolagem);
	}

	/** De rodas no chão (mesmo com a rolagem pequena do carro torto na subida). */
	public boolean deRodas() {
		return this.postura() == Postura.Jeito.RODAS;
	}

	/** De rodas para cima. */
	public boolean capotado() {
		return this.postura() == Postura.Jeito.CAPOTADO;
	}

	/** O mesmo carro, noutro chão (o assentar). */
	public Carro comChao(double novo) {
		return new Carro(this.tipo, this.x, this.z, novo, this.rumo, this.inclinacao, this.rolagem, this.apoio, this.cor, this.ferrugem, this.vidro,
				this.rodas, this.portaAberta, this.portaFaltando, this.fila, this.semente);
	}

	/** O bloco do meio do carro (onde fica o CarroBlockEntity): a coluna do meio, a célula mais baixa dela (Pegada). */
	public int mestreX() {
		return (int) Math.floor(this.x);
	}

	public int mestreY() {
		return Pegada.mestreY(this);
	}

	public int mestreZ() {
		return (int) Math.floor(this.z);
	}
}
