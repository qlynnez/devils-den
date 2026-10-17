package com.devilsden.dev.variedade;

import java.util.List;

import com.devilsden.ruinas.estrada.Rodovias;

/**
 * UMA FONTE do medidor de repetição (a atualização de variação, frente 2P, 17/10/2026; o contrato 8 do plano da variação): uma família de
 * coisas que o medidor ainda não vê sozinho (o lixo, o aterro, os postes, a rede, o vidro, a decoração 2, os veículos raros, a integração).
 * Conta pura, a mesma em qualquer ordem dos chunks: num retângulo, o que existe, com o lugar, o rótulo (o que o jogador reconhece: o
 * modelo, o estado, a forma) e a assinatura (o que torna duas coisas iguais para o medidor). A 2A escreve as oito (o pacote
 * variedade.fontes); a lista é a Fontes.
 */
public interface Fonte {
	/** Uma coisa da fonte: a família (o nome da conta), o lugar, o rótulo e a assinatura. */
	record Coisa(String familia, double x, double z, String rotulo, long assinatura) {
	}

	/** O nome reservado da fonte (o plano da variação, §9.6). */
	String nome();

	/** As coisas da fonte cujo lugar cai no retângulo (x0, z0)-(x1, z1). */
	List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1);
}
