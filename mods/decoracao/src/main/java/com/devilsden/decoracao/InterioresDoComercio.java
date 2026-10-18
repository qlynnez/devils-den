package com.devilsden.decoracao;

import java.util.Map;
import java.util.Set;

/**
 * OS INTERIORES DO COMÉRCIO: o mercado quebrado e saqueado, o bar da última rodada (a decoração parte 3, a frente 1D; o esboço do commit de reserva da onda 1, 18/10/2026: compila e não faz nada). A receita
 * de cada ambiente da família (nenhum ambiente novo na onda 1: o MERCADO, a VENDINHA, o DEPOSITO e o BAR de hoje, pelo pós-passe), chamada pelo Interiores.mobiliar, e a tabela da complementaridade dela (o ONDE: os ambientes
 * de cada móvel novo; o Interiores.ONDE_DA_PARTE_3 junta as das famílias). Só a 1D mexe aqui; o plano: docs/design/estudos/decoracao3/plano-onda1.md.
 */
public final class InterioresDoComercio {
	/** Os ambientes de cada móvel novo da família (o teste da 1D reprova o móvel fora da lista dele). Por enquanto, nenhum. */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of();

	private InterioresDoComercio() {
	}

	/** A receita do cômodo do ambiente (o Arranjo de hoje, n células). Por enquanto, nada: o cômodo fica vazio. */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
	}
}
