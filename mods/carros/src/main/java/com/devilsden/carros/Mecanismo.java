package com.devilsden.carros;

/**
 * As PEÇAS QUE SE MEXEM dos trens e das máquinas (M4A1b), além das portas dos carros: o que o bloco do meio guarda a mais
 * (CarroBlockEntity, a tag "mecanismo") e o desenho aplica (CarroRenderer, com as partes do modelo achadas pelo nome:
 * ModeloDoCarro). A ficha sem a tag fica no REPOUSO: os truques retos e no lugar, a porta que corre toda aberta (quando a
 * porta está aberta), o garfo embaixo e a lança abaixada. Conta pura. Os números de cada veículo saem da geração (o lugar
 * dos trens é outra rodada); estes são só os limites.
 * <p>
 * OS SENTIDOS, num lugar só (⛑ 07/10/2026, a revisão do M4A1b; a crítica do M4A1, 3.9), no espaço do veículo (o do gerador e
 * do Blockbench: a frente em -z, a direita em +x, y para cima). O modelo do jogo tem o X e o Y trocados de sinal, e a rotação
 * de uma parte em volta de X e de Y troca de sentido (S·R·S; docs/aprendizados/o-modelo-invertido-inverte-a-rotacao.md): o
 * CarroRenderer põe os números abaixo com o sinal que dá estes sentidos, e o TrensTest confere a conta nos cantos.
 * <ul>
 * <li>o giro POSITIVO do truque leva a ponta da frente dele para a DIREITA do veículo (+x): o sentido horário, visto de
 * cima. Numa curva para a direita, o truque da frente gira positivo e o de trás, negativo (cada um segue o trilho debaixo
 * dele, e o corpo fica na corda). No modelo, yRot = +giro;</li>
 * <li>a lança POSITIVA sobe a ponta (a garra, em -z); no modelo, xRot = a do arquivo - lança, e a garra, filha dela, gira
 * +lança (fica de nível);</li>
 * <li>o garfo positivo sobe (no modelo, y - garfo); a corrida leva a porta para trás (+z, que o modelo não troca).</li>
 * <li>a inclinação POSITIVA do truque (a via contínua, 07/10/2026) sobe a ponta da frente dele (-z), em volta do pivô, depois
 * do corpo: o truque segue o trilho debaixo dele onde a rampa muda, e as rodas ficam nos trilhos. No modelo, xRot =
 * -inclinação (aplicada antes do giro: ModelPart, rotationZYX).</li>
 * </ul>
 *
 * @param giroTruque0 o giro do truque da frente ("truque_0"), em graus, em volta do pivô dele (o truque torto do
 *        descarrilado: até uns 35 graus; o sentido: acima)
 * @param giroTruque1 o giro do truque de trás ("truque_1")
 * @param soltos os truques que FALTAM (o bit k: o truque k; ele vira um veículo TRUQUE jogado ao lado)
 * @param corrida quanto a porta que corre anda, de 0 (fechada) a 1 (toda aberta: TipoDeCarro.corre), quando a porta está
 *        aberta (Carro.portaAberta)
 * @param garfo a altura do garfo da empilhadeira (px, de 0 a GARFO_MAXIMO)
 * @param lanca o quanto a lança do reach stacker sobe acima da abaixada (graus, de 0 a LANCA_MAXIMA; a garra fica de nível)
 * @param inclinaTruque0 a inclinação do truque da frente (graus, em relação ao corpo; positiva sobe a ponta da frente dele)
 * @param inclinaTruque1 a do truque de trás
 */
public record Mecanismo(float giroTruque0, float giroTruque1, int soltos, float corrida, float garfo, float lanca, float inclinaTruque0,
		float inclinaTruque1) {
	/** Os truques retos e no lugar, a porta toda aberta (se aberta), o garfo embaixo, a lança abaixada. */
	public static final Mecanismo REPOUSO = new Mecanismo(0, 0, 0, 1, 0, 0);
	/** O quanto o garfo sobe pela torre (px; lab/veiculos/empilhadeira.py). */
	public static final float GARFO_MAXIMO = 24;
	/** O quanto a lança sobe (graus; o reach stacker empilha até o 4º contêiner com uns 40). */
	public static final float LANCA_MAXIMA = 45;
	/** O giro maior de um truque torto (graus). */
	public static final float GIRO_MAXIMO = 40;
	/** A inclinação maior de um truque (graus): a rampa do metrô (1 em 8) muda até uns 14 graus de uma vez. */
	public static final float INCLINA_MAXIMA = 20;

	public Mecanismo(float giroTruque0, float giroTruque1, int soltos, float corrida, float garfo, float lanca) {
		this(giroTruque0, giroTruque1, soltos, corrida, garfo, lanca, 0, 0);
	}

	public Mecanismo {
		giroTruque0 = limitar(giroTruque0, -GIRO_MAXIMO, GIRO_MAXIMO);
		giroTruque1 = limitar(giroTruque1, -GIRO_MAXIMO, GIRO_MAXIMO);
		inclinaTruque0 = Float.isNaN(inclinaTruque0) ? 0 : limitar(inclinaTruque0, -INCLINA_MAXIMA, INCLINA_MAXIMA);
		inclinaTruque1 = Float.isNaN(inclinaTruque1) ? 0 : limitar(inclinaTruque1, -INCLINA_MAXIMA, INCLINA_MAXIMA);
		soltos &= 3;
		corrida = limitar(corrida, 0, 1);
		garfo = limitar(garfo, 0, GARFO_MAXIMO);
		lanca = limitar(lanca, 0, LANCA_MAXIMA);
	}

	/** O giro do truque k (graus). */
	public float giro(int k) {
		return k == 0 ? this.giroTruque0 : this.giroTruque1;
	}

	/** A inclinação do truque k (graus, em relação ao corpo). */
	public float inclina(int k) {
		return k == 0 ? this.inclinaTruque0 : this.inclinaTruque1;
	}

	/** O mesmo, com as inclinações dos truques. */
	public Mecanismo comInclinacoes(float frente, float tras) {
		return new Mecanismo(this.giroTruque0, this.giroTruque1, this.soltos, this.corrida, this.garfo, this.lanca, frente, tras);
	}

	/** O truque k falta (foi arrancado)? */
	public boolean solto(int k) {
		return (this.soltos >> k & 1) != 0;
	}

	public boolean repouso() {
		return this.equals(REPOUSO);
	}

	private static float limitar(float v, float a, float b) {
		return Float.isNaN(v) ? a : Math.max(a, Math.min(b, v));
	}
}
