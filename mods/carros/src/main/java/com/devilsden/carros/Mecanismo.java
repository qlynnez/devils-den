package com.devilsden.carros;

/**
 * As PEÇAS QUE SE MEXEM dos trens e das máquinas (M4A1b), além das portas dos carros: o que o bloco do meio guarda a mais
 * (CarroBlockEntity, a tag "mecanismo") e o desenho aplica (CarroRenderer, com as partes do modelo achadas pelo nome:
 * ModeloDoCarro). A ficha sem a tag fica no REPOUSO: os truques retos e no lugar, a porta que corre toda aberta (quando a
 * porta está aberta), o garfo embaixo e a lança abaixada. Conta pura. Os números de cada veículo saem da geração (o lugar
 * dos trens é outra rodada); estes são só os limites.
 *
 * @param giroTruque0 o giro do truque da frente ("truque_0"), em graus, em volta do pivô dele (o truque torto do
 *        descarrilado: até uns 35 graus; o jogo põe no yRot do modelo)
 * @param giroTruque1 o giro do truque de trás ("truque_1")
 * @param soltos os truques que FALTAM (o bit k: o truque k; ele vira um veículo TRUQUE jogado ao lado)
 * @param corrida quanto a porta que corre anda, de 0 (fechada) a 1 (toda aberta: TipoDeCarro.corre), quando a porta está
 *        aberta (Carro.portaAberta)
 * @param garfo a altura do garfo da empilhadeira (px, de 0 a GARFO_MAXIMO)
 * @param lanca o quanto a lança do reach stacker sobe acima da abaixada (graus, de 0 a LANCA_MAXIMA; a garra fica de nível)
 */
public record Mecanismo(float giroTruque0, float giroTruque1, int soltos, float corrida, float garfo, float lanca) {
	/** Os truques retos e no lugar, a porta toda aberta (se aberta), o garfo embaixo, a lança abaixada. */
	public static final Mecanismo REPOUSO = new Mecanismo(0, 0, 0, 1, 0, 0);
	/** O quanto o garfo sobe pela torre (px; lab/veiculos/empilhadeira.py). */
	public static final float GARFO_MAXIMO = 24;
	/** O quanto a lança sobe (graus; o reach stacker empilha até o 4º contêiner com uns 40). */
	public static final float LANCA_MAXIMA = 45;
	/** O giro maior de um truque torto (graus). */
	public static final float GIRO_MAXIMO = 40;

	public Mecanismo {
		giroTruque0 = limitar(giroTruque0, -GIRO_MAXIMO, GIRO_MAXIMO);
		giroTruque1 = limitar(giroTruque1, -GIRO_MAXIMO, GIRO_MAXIMO);
		soltos &= 3;
		corrida = limitar(corrida, 0, 1);
		garfo = limitar(garfo, 0, GARFO_MAXIMO);
		lanca = limitar(lanca, 0, LANCA_MAXIMA);
	}

	/** O giro do truque k (graus). */
	public float giro(int k) {
		return k == 0 ? this.giroTruque0 : this.giroTruque1;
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
