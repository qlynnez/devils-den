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
 * @param cor2 a segunda cor (RGB; o teto do ônibus, o baú do caminhão), ou -1 (o veículo de uma cor só)
 * @param ferrugem de 0 (nada) a 3 (muita); nas seções de avião, também 4 (o destroço) e 5 (o queimado: PinturasDeAviao)
 * @param vidro 0 inteiro, 1 trincado, 2 sem vidro
 * @param rodas 0 com os pneus, 1 só os aros (o carro desce 1,5 pixel), 2 sem as rodas (a lataria no chão)
 * @param portaAberta -1 nenhuma, 0 a da esquerda, 1 a da direita, 2 o porta-malas
 * @param portaFaltando -1 nenhuma, 0 a da esquerda, 1 a da direita
 * @param amassado a forma de cada zona e o bit do carro encostado (Amassado)
 * @param extras os acessórios que o veículo tem (os grupos extra_* do modelo, um bit cada; o giroflex, a escada)
 * @param fila quantos carros tem o engarrafamento dele (0: sozinho)
 * @param semente o sorteio do carro
 */
public record Carro(TipoDeCarro tipo, double x, double z, double chao, float rumo, float inclinacao, float rolagem, Postura.Apoio apoio, int cor,
		int cor2, int ferrugem, int vidro, int rodas, int portaAberta, int portaFaltando, int amassado, int extras, int fila, long semente) {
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
		return this.comLugar(this.x, this.z, novo);
	}

	/** O mesmo carro noutro lugar (o da fila que encostou no da frente). */
	public Carro comLugar(double novoX, double novoZ, double novoChao) {
		return new Carro(this.tipo, novoX, novoZ, novoChao, this.rumo, this.inclinacao, this.rolagem, this.apoio, this.cor, this.cor2, this.ferrugem,
				this.vidro, this.rodas, this.portaAberta, this.portaFaltando, this.amassado, this.extras, this.fila, this.semente);
	}

	/** O mesmo carro com outra inclinação e outra rolagem (a suspensão: Frota.apoiarNasRodas). */
	public Carro comAngulos(float novaInclinacao, float novaRolagem) {
		return new Carro(this.tipo, this.x, this.z, this.chao, this.rumo, novaInclinacao, novaRolagem, this.apoio, this.cor, this.cor2, this.ferrugem,
				this.vidro, this.rodas, this.portaAberta, this.portaFaltando, this.amassado, this.extras, this.fila, this.semente);
	}

	/** O mesmo carro com outro rumo, outra inclinação e outra rolagem (a seção solta acomodada: CenasDosAvioes.acomodada). */
	public Carro comGiro(float novoRumo, float novaInclinacao, float novaRolagem) {
		return new Carro(this.tipo, this.x, this.z, this.chao, novoRumo, novaInclinacao, novaRolagem, this.apoio, this.cor, this.cor2, this.ferrugem,
				this.vidro, this.rodas, this.portaAberta, this.portaFaltando, this.amassado, this.extras, this.fila, this.semente);
	}

	/** O mesmo carro com outra pintura e outros acessórios (o escolar da frente da escola). */
	public Carro comPintura(int novaCor, int novaCor2, int novosExtras) {
		return new Carro(this.tipo, this.x, this.z, this.chao, this.rumo, this.inclinacao, this.rolagem, this.apoio, novaCor, novaCor2, this.ferrugem,
				this.vidro, this.rodas, this.portaAberta, this.portaFaltando, this.amassado, novosExtras, this.fila, this.semente);
	}

	/** O mesmo carro com outros amassados. */
	public Carro comAmassado(int novo) {
		return this.comEstado(this.vidro, this.portaAberta, this.portaFaltando, novo);
	}

	/** O mesmo carro com outro vidro, outras portas e outros amassados (Amassado.coerente). */
	public Carro comEstado(int novoVidro, int aberta, int faltando, int novoAmassado) {
		return new Carro(this.tipo, this.x, this.z, this.chao, this.rumo, this.inclinacao, this.rolagem, this.apoio, this.cor, this.cor2, this.ferrugem,
				novoVidro, this.rodas, aberta, faltando, novoAmassado, this.extras, this.fila, this.semente);
	}

	/** A forma da zona (Amassado). */
	public int amassado(Amassado.Zona z) {
		return Amassado.forma(this.amassado, z);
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
