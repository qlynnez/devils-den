package com.devilsden.criaturas.corpo;

import java.util.List;

/**
 * A RECEITA da árvore de um indivíduo (a V1, pacote 2, 20/11/2026): o que a {@link Montagem} junta da biblioteca de peças para uma criatura.
 * Sai do genoma e da volta ({@link Receitas#de}); duas criaturas com a mesma receita têm a mesma árvore.
 *
 * @param pecas   as peças, pelo nome: a 1ª é o CORPO (a raiz da árvore; hoje o {@link Receitas#CORPO}); as outras ENCAIXAM nos ossos que já
 *                existem (o grupo de cima de cada uma tem o nome e o pivô de um osso: o doc 21, 2.4)
 * @param estados os estados de um quadro ASSADOS na árvore (a forma: {@code forma_a}); os outros estados das peças (as poses) ficam para o
 *                quadro ({@code ModeloDaCriatura.aplicarEstado})
 */
public record Receita(List<String> pecas, List<String> estados) {
	public Receita {
		if (pecas.isEmpty()) {
			throw new IllegalArgumentException("a receita sem peça: a 1ª é o corpo");
		}
		pecas = List.copyOf(pecas);
		estados = List.copyOf(estados);
	}
}
