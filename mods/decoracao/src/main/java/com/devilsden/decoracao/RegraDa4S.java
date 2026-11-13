package com.devilsden.decoracao;

import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.RegraDaParte3;

/**
 * A REGRA DE ANTES da frente 4S da decoração parte 3 (a onda 4, 12/11/2026; o molde é a RegraDa4A), só para as provas das digitais: dentro
 * do naRegraDeAntes, a decoração sai como no main de antes da 4S (a5e4e3a6, com as ondas 1 a 3 inteiras e a 4A): o hospital com os setores
 * da 2S (sem o RAIO_X, a LAVANDERIA_HOSPITALAR e o NECROTERIO), sem os itens novos da saúde (a cadeira de pressão, a geladeira de vacinas,
 * o expositor, o corrimão, o porta-prontuários, o carro de medicação, o respirador, o carrinho de curativo, o negatoscópio, a cadeira de
 * coleta, o carro de anestesia, o lavabo, a balança, a lixeira de pedal) e sem as variantes novas da cama, do soro, do carrinho e da cadeira
 * de rodas; a delegacia sem a SALA_DE_PROVAS e o CARTORIO, sem o espelho, a régua e o tripé, sem a máquina de escrever; a cela sem a
 * bandeja e com a grade de hoje; o presídio sem a OFICINA_DE_COSTURA e a LAVANDERIA_DO_PRESIDIO; o quartel sem o suporte de EPR e a
 * mangueira; nenhum abrigo de mangueira. No mundo sem a parte 3 (o RegraDaParte3.antes das Ruínas), a 4S também fica de fora: ela é da
 * parte 3. No jogo, nunca.
 */
public final class RegraDa4S {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa4S() {
	}

	/** A conta feita na regra de antes da 4S (as contas guardadas têm de ser feitas de novo: o Mobiliar guarda). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 4S vale nesta conta: nem a regra de antes dela, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}

	/**
	 * Liga ou desliga a regra de antes da 4S na linha do teste (o @BeforeEach e o @AfterEach das provas das frentes de antes: elas medem o
	 * mundo delas, sem a 4S; a prova da 4S é o Frente4STest). Só os testes chamam.
	 */
	public static void naLinhaDoTeste(boolean antes) {
		ANTES.set(antes);
	}
}
