package com.devilsden.decoracao;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da autoauditoria final da decoração parte 3 (13/11/2026; o molde é a RegraDa4D), só para as provas das digitais: dentro
 * do naRegraDeAntes, a decoração sai como no main de antes dela (1932658c, a parte 3 inteira): a mesa do delegado e a cadeira do chefe
 * também no cômodo que outra frente refez (o cartório e a sala de provas da 4S), o forro caído da 4D junto do teto caído da 1D, a maca de
 * exame em 90% dos consultórios, a mesa cirúrgica em todo centro cirúrgico, a régua de gases leito a leito em toda UTI, as bancadas em todo
 * laboratório, a mesa chumbada em todo interrogatório, a maca em 75% das salas de curativo, as estantes em 65% dos coretos, o tanque em
 * 85% das áreas de serviço, os bancos em todo vestiário da indústria, o bota-fora grande em 1% dos lotes vazios e o EPI de prontidão pelos
 * dois sorteios da garagem dos bombeiros (o cabideiro e os kits: até 76% das garagens com baia; a volta do integrador). No jogo, nunca.
 */
public final class RegraDaAutoauditoria {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDaAutoauditoria() {
	}

	/** A conta feita na regra de antes da autoauditoria (as contas guardadas têm de ser feitas de novo: o Mobiliar guarda). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** Os consertos da autoauditoria valem nesta conta? */
	public static boolean ativa() {
		return !ANTES.get();
	}

	/**
	 * Liga ou desliga a regra de antes da autoauditoria na linha do teste (o @BeforeEach e o @AfterEach das provas que afirmam as digitais e
	 * as frações de antes; a prova da autoauditoria é o AutoauditoriaDecoracaoTest). Só os testes chamam.
	 */
	public static void naLinhaDoTeste(boolean antes) {
		ANTES.set(antes);
	}
}
