package com.devilsden.criaturas.genoma;

/**
 * O GENOMA de uma criatura: o que a semente decide sobre o corpo e o jeito dela (a Alpha jogável; o plano da Alpha, 2.1 "O genoma").
 * <p>
 * O CONTRATO da V0 (19/11/2026): os campos de hoje são PROVISÓRIOS, e a V2 (a família V-g) os completa (o fenótipo, a assinatura grossa, os
 * temperamentos, o crescer pelas noites, o timbre). O que não muda: o genoma sai SÓ da semente ({@link Genomas#sortear(long)}, conta pura,
 * no lado comum), a semente é {@code long} (nunca {@code double}: a lição a-semente-no-double-perde-os-bits) e a entidade o aplica DEPOIS
 * do construtor ({@code CriaturaDoVirus.aplicarGenoma()}).
 *
 * @param semente    a semente de onde tudo sai
 * @param forma      a forma do corpo do trailer: 0 = A, 1 = B, 2 = C (as formas da biblioteca de peças da V1)
 * @param escala     o tamanho, × a caixa e × o desenho (de {@link Genomas#ESCALA_MIN} a {@link Genomas#ESCALA_MAX}: a largura fica abaixo
 *                   de 1 bloco, e ela passa na porta)
 * @param velocidade × a velocidade de partida (o modificador do atributo)
 * @param alcance    quanto o corpo desenhado passa da caixa, em blocos, para cada lado (a caixa de recorte do desenho)
 * @param escalador  se a navegação é a de quem escala (a da aranha; a V4 a faz, a V2 dá a chance); falso na V0
 */
public record Genoma(long semente, int forma, float escala, float velocidade, float alcance, boolean escalador) {
	/** As formas do corpo do trailer (A, B, C). */
	public static final int FORMAS = 3;
	/** A caixa de partida (o plano da Alpha, 2.1): 0,9 de largura; 1,25 de altura rastejando e 2,2 de pé. */
	public static final float LARGURA = 0.9F;
	public static final float ALTURA_RASTEJANDO = 1.25F;
	public static final float ALTURA_DE_PE = 2.2F;

	/** A largura da caixa (rastejando e de pé). */
	public float largura() {
		return LARGURA * this.escala;
	}

	/** A altura da caixa: de pé ou rastejando (a postura é a marca {@link Marcas#DE_PE}). */
	public float altura(boolean dePe) {
		return (dePe ? ALTURA_DE_PE : ALTURA_RASTEJANDO) * this.escala;
	}

	/** A letra da forma, como a biblioteca de peças a chama ({@code forma_a}, {@code forma_b}, {@code forma_c}). */
	public char letraDaForma() {
		return (char) ('a' + this.forma);
	}
}
