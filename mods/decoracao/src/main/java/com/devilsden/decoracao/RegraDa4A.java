package com.devilsden.decoracao;

import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.RegraDaParte3;

/**
 * A REGRA DE ANTES da frente 4A da decoração parte 3 (a onda 4, 06/11/2026; o molde é a RegraDa3I e a RegraDa3D), só para as provas das
 * digitais: dentro do naRegraDeAntes, a decoração sai como no main de antes da 4A (105118e9, com as ondas 1 a 3 inteiras e o conserto das
 * respostas): o terminal sem a imigração, o free shop e a revistaria (as alas de cima inteiras), sem a máquina de embalar, o guarda-volumes,
 * a passarela rolante, o medidor de bagagem, a mochila e a caixa despachada; o hangar sem o macaco e a plataforma; a torre sem o console; as
 * bases sem o caldeirão, a plataforma, o console, o armário do soldado, a central militar e o baú de madeira crua; a indústria sem o reator,
 * a ensacadeira, o banco de baterias, o vestiário, os miúdos dos silos, o laboratório, o extintor, o relógio, os miúdos de verdade e o
 * carrinho de mão; a rua, a praça, a escola, o shopping e o metrô sem a lixeira seletiva; o guardado do terminal sem o guarda-volumes; nenhum
 * dos blocos novos da 4A; o armário de aço, a caixa de papelão, o baú de pé de cama e o armário de bombeiro só com a variante 0. No mundo
 * sem a parte 3 (o RegraDaParte3.antes das Ruínas), a 4A também fica de fora: ela é da parte 3. No jogo, nunca.
 */
public final class RegraDa4A {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa4A() {
	}

	/** A conta feita na regra de antes da 4A (as contas guardadas têm de ser feitas de novo: o Mobiliar e a base guardam). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 4A vale nesta conta: nem a regra de antes dela, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}

	/**
	 * Liga ou desliga a regra de antes da 4A na linha do teste (o @BeforeEach e o @AfterEach das provas das frentes de antes: elas medem o
	 * mundo delas, sem a 4A; a prova da 4A é o Frente4ATest). Só os testes chamam.
	 */
	public static void naLinhaDoTeste(boolean antes) {
		ANTES.set(antes);
	}
}
