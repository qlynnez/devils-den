package com.devilsden.ruinas.estrada;

/**
 * A FICHA DA CANCELA (o M4A1a, a passagem de nível): tudo o que o desenho precisa para pôr a lança, o pedaço que
 * caiu e o mastro deitado em volta do pé (o bloco cancela). Sai da sinalização da passagem (SinalizacaoDaPassagem),
 * na geração, e fica guardada no pé (CancelaBlockEntity); o cliente desenha a partir dela (CancelaRenderer, pela
 * PoseDaCancela). Conta pura. A decisão do dono de 07/10/2026 (D5): "A lança pode ser desenhada em qualquer
 * ângulo, pois fica mais bonita assim".
 *
 * Os ângulos são em graus. Os rumos seguem a convenção do Carro.rumo (o "yaw" do jogo): 0 sul, 90 oeste, 180
 * norte, 270 leste; o vetor do rumo r é (-sen r, cos r). As posições (o pedaço, o mastro deitado) são relativas ao
 * canto do pé (o x, y, z do bloco), em blocos; o y 0 é o chão do pé (o topo do acostamento).
 *
 * @param lanca como ficou a lança
 * @param rumo para onde a lança aponta, do pivô para a ponta (ABAIXADA, LEVANTADA, QUEBRADA)
 * @param erguida o quanto a lança sobe acima da horizontal, no pivô (negativa: pende, no toco da QUEBRADA)
 * @param comprimento o comprimento da lança presa, em blocos (na QUEBRADA, o do toco)
 * @param desbotada a tinta da lança desbotada (a outra textura)
 * @param pedacoX onde começa o pedaço no chão (na QUEBRADA, a parte que caiu, com a ponta partida no começo; na
 *        NO_CHAO, a lança inteira): x relativo ao pé
 * @param pedacoY o chão debaixo do pedaço, relativo ao chão do pé (0, ou 0,5 na laje da pista)
 * @param pedacoZ z relativo ao pé
 * @param pedacoRumo para onde o pedaço se estende, do começo para a ponta
 * @param pedacoInclinacao a subida do pedaço ao longo dele (a da rua ali)
 * @param pedacoComprimento o comprimento do pedaço (0: nenhum)
 * @param mastro como ficou o mastro
 * @param mastroX onde começa a parte deitada do mastro (SEM_TOPO, DERRUBADO): x relativo ao pé
 * @param mastroY o chão debaixo dela, relativo ao chão do pé
 * @param mastroZ z relativo ao pé
 * @param mastroRumo para onde ela se estende, da base para a cruz
 * @param mastroInclinacao a subida dela ao longo do comprimento
 * @param postesDeitados quantos pedaços de poste vão na parte deitada, antes do sinal e da cruz
 * @param sinal o sinal das duas luzes (o deitado; o de pé é o bloco sinal_da_ferrovia)
 * @param cruz a cruz (a deitada; a de pé é o bloco cruz_da_ferrovia)
 */
public record FichaDaCancela(Lanca lanca, float rumo, float erguida, float comprimento, boolean desbotada, float pedacoX, float pedacoY,
		float pedacoZ, float pedacoRumo, float pedacoInclinacao, float pedacoComprimento, Mastro mastro, float mastroX, float mastroY,
		float mastroZ, float mastroRumo, float mastroInclinacao, int postesDeitados, Sinal sinal, Cruz cruz) {

	/** Como ficou a lança (a barra listrada). */
	public enum Lanca {
		/** Fechando a faixa de quem chega. */
		ABAIXADA,
		/** Aberta, quase de pé. */
		LEVANTADA,
		/** Partida: o toco preso pende, e o resto caiu no asfalto debaixo da quebra. */
		QUEBRADA,
		/** Inteira, caída no chão (no acostamento, ou atravessada na pista). */
		NO_CHAO,
		/** Sumiu (ficou só a caixa com o contrapeso). */
		SEM_LANCA
	}

	/** Como ficou o mastro (o poste com o sinal e a cruz em cima). */
	public enum Mastro {
		/** De pé, inteiro (os blocos em cima do pé). */
		INTEIRO,
		/** O alto (o sinal e a cruz) caiu e ficou deitado no chão; o resto do poste, de pé. */
		SEM_TOPO,
		/** Derrubado pela base: o pé ficou um toco, e o mastro inteiro deitado no chão. */
		DERRUBADO,
		/** Sumiu: ficou só o pé (com a caixa e a lança). */
		AUSENTE
	}

	/** O sinal das duas luzes vermelhas, sempre apagado (o mesmo nome do estado do bloco sinal_da_ferrovia). */
	public enum Sinal { APAGADO, QUEBRADO, FALTA_UMA }

	/** A cruz da ferrovia (o mesmo nome do estado do bloco cruz_da_ferrovia). */
	public enum Cruz { INTEIRA, DESBOTADA, MEIA }

	/** A ficha de quem põe a cancela com a mão: a lança abaixada, para a direita de quem olha (o rumo dela). */
	public static FichaDaCancela abaixada(float rumo, float comprimento) {
		return new FichaDaCancela(Lanca.ABAIXADA, rumo, 1, comprimento, false, 0, 0, 0, 0, 0, 0, Mastro.INTEIRO, 0, 0, 0, 0, 0, 0, Sinal.APAGADO,
				Cruz.INTEIRA);
	}

	/** A ficha da cancela sem ficha guardada (a do bloco recém-posto, antes do guardar). */
	public static final FichaDaCancela PADRAO = abaixada(0, 3.5F);

	/** A lança está presa na caixa (desenhada a partir do pivô)? */
	public boolean lancaNaCaixa() {
		return this.lanca == Lanca.ABAIXADA || this.lanca == Lanca.LEVANTADA || this.lanca == Lanca.QUEBRADA;
	}

	/** Há um pedaço de lança no chão? */
	public boolean temPedaco() {
		return this.pedacoComprimento > 0 && (this.lanca == Lanca.QUEBRADA || this.lanca == Lanca.NO_CHAO);
	}

	/** Há uma parte do mastro deitada no chão? */
	public boolean mastroDeitado() {
		return this.mastro == Mastro.SEM_TOPO || this.mastro == Mastro.DERRUBADO;
	}

	/** O comprimento da parte deitada do mastro: os postes, o sinal (1) e a cruz (1,25, a placa passa do bloco). */
	public double comprimentoDoMastroDeitado() {
		return this.postesDeitados + 2.25;
	}

	/**
	 * Até onde o desenho chega, na horizontal, a partir do meio do pé (em blocos): a caixa do frustum e a distância
	 * de desenho saem daqui.
	 */
	public double alcance() {
		double a = 1;
		if (this.lancaNaCaixa()) {
			a = Math.max(a, this.comprimento + 1);
		}
		if (this.temPedaco()) {
			a = Math.max(a, Math.hypot(this.pedacoX - 0.5, this.pedacoZ - 0.5) + this.pedacoComprimento + 0.5);
		}
		if (this.mastroDeitado()) {
			a = Math.max(a, Math.hypot(this.mastroX - 0.5, this.mastroZ - 0.5) + this.comprimentoDoMastroDeitado() + 0.5);
		}
		return a;
	}
}
