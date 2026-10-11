package com.devilsden.ruinas.estrada;

import java.io.IOException;

/**
 * O SAL QUE O JOGO TIRA DA SEMENTE (M4A2h-e, 10/10/2026), aberto para os testes de outros pacotes: é o QuedasDoMundoTest.salDoJogo (o
 * ruído devilsden_terra:vulcao refeito pelo PerlinNoise do jogo, como o SalDosVulcoes), sem cópia. Quem o usa: o QuedaNaMetropoleTest (a
 * caixa do roteiro m4a2h-metropole pela semente do jogo). A prova de que a conta é a do jogo fica onde ela nasceu: o
 * QuedasDoMundoTest.aCaixaDoRoteiroPelaSementeDoJogo (a caldeira do vulcão e as sorteadas que o jogo mediu na semente 20261003).
 */
public final class SementeDoJogo {
	private SementeDoJogo() {
	}

	/** O sal dos vulcões do mundo da semente (o dos povoados sai dele, como no SalDosPovoados). */
	public static long salDosVulcoes(long semente) throws IOException {
		return QuedasDoMundoTest.salDoJogo(semente);
	}
}
