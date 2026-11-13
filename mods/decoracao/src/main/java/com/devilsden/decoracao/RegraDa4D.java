package com.devilsden.decoracao;

import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.RegraDaParte3;

/**
 * A REGRA DE ANTES da frente 4D da decoração parte 3 (a onda 4, 13/11/2026; o molde é a RegraDa4S e a RegraDa4A), só para as provas das
 * digitais: dentro do naRegraDeAntes, a decoração sai como no main de antes da 4D (4064f4c2, com as ondas 1 a 3 inteiras, a 4A, a 4R, a 4S e
 * a 2ª parte da 4C): o comércio sem os carrinhos encaixados, o trilho de ganchos, o expositor de pães, o carrinho de assadeiras, as latas de
 * tinta, a bancada de inox, a coifa, a garapeira, a chopeira e a cafeteira e as roupas no chão; o escritório e o banco sem a persiana, as
 * caixas de arquivo, o cofre, o forro e o computador no chão; a casa sem a gaveta e os cacos de louça; a garagem da casa vazia; a praça, a
 * escola e a igreja sem a mesa de pingue-pongue, os pneus pintados, o skate, o confessionário e o velário; a estação, a plataforma e o
 * armazém sem a balança (e a plataforma e o armazém sem a cara); nenhum dos cortes (os miúdos dentro dos cômodos, a lata de conserva, a
 * porta-pallet desabada do estoque, o torno na mecânica, o lixo no térreo aberto, o ambulante do metrô, as bandeirinhas da rua da vila, o
 * material da obra parada, o bota-fora grande, a cabine da polícia); o carrinho de compras, o balcão e a latinha só com as variantes de
 * antes. No mundo sem a parte 3 (o RegraDaParte3.antes das Ruínas), a 4D também fica de fora: ela é da parte 3. No jogo, nunca.
 */
public final class RegraDa4D {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa4D() {
	}

	/** A conta feita na regra de antes da 4D (as contas guardadas têm de ser feitas de novo: o Mobiliar guarda). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 4D vale nesta conta: nem a regra de antes dela, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}

	/**
	 * Liga ou desliga a regra de antes da 4D na linha do teste (o @BeforeEach e o @AfterEach das provas das frentes de antes: elas medem o
	 * mundo delas, sem a 4D; a prova da 4D é o Frente4DTest). Só os testes chamam.
	 */
	public static void naLinhaDoTeste(boolean antes) {
		ANTES.set(antes);
	}
}
