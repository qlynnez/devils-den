package com.devilsden.decoracao;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES DA J2 na decoração (os ajustes da Alpha, 28/11/2026: a decisão do integrador sobre o medidor no mapa do jogo). O que a
 * J2 conserta aqui: o CORRIMÃO DE PAREDE do corredor do hospital (Saude4S.CORRIMAO_NO_CORREDOR) estava em 65% dos corredores, acima do teto
 * de 60% da regra do dono ("cada item em 20 a 60% dos cômodos do ambiente dele, até 80% só o que define o cômodo"; o corrimão não define o
 * corredor: o Relatorio.DEFINEM); no mapa do jogo, o medidor cheio o viu em 0,707 (130 de 184 corredores), acima do teto com a folga
 * (0,672). As provas que afirmam as digitais de antes rodam nesta regra de antes (o @BeforeEach delas); a prova da J2 é o medidor.
 */
public final class RegraDaJ2 {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDaJ2() {
	}

	/** A conta feita na regra de antes da J2 (as contas guardadas têm de ser feitas de novo: o Mobiliar guarda). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** O conserto da J2 vale nesta conta? */
	public static boolean ativa() {
		return !ANTES.get();
	}

	/** Liga ou desliga a regra de antes da J2 na linha do teste (o @BeforeEach e o @AfterEach das provas das digitais de antes). Só os testes chamam. */
	public static void naLinhaDoTeste(boolean antes) {
		ANTES.set(antes);
	}
}
