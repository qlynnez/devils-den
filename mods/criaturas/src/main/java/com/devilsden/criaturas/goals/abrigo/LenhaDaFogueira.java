package com.devilsden.criaturas.goals.abrigo;

/**
 * A LENHA DE UMA FOGUEIRA (a V4, pacote 2): o que o mixin {@code FogueiraMixin} põe na entidade de bloco da fogueira do jogo (a comum e a
 * das almas, as duas são a {@code CampfireBlockEntity}). Os tiques de fogo que ainda restam; {@link #NOVA} na fogueira que nunca acendeu
 * (a 1ª vez que acende, ela ganha a lenha da receita: 3 a 6 min). A lógica é a de {@link Fogueiras}.
 */
public interface LenhaDaFogueira {
	/** A fogueira que nunca acendeu (a lenha da receita ainda não entrou). */
	int NOVA = -1;
	/** A chave no NBT da fogueira. */
	String CHAVE = "devilsden_lenha";

	/** Os tiques de fogo que restam (ou {@link #NOVA}). */
	int devilsden$lenha();

	void devilsden$definirLenha(int tiques);
}
