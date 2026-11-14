package com.devilsden.carros;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da autoauditoria final da decoração parte 3 no Carros (13/11/2026; o molde é a RegraDa4C2), só para as provas: dentro do
 * naRegraDeAntes, o Carros sai como no main de antes dela (1932658c): o carro-forte arrombado também no pedaço da rodovia que não é
 * construído (B.2), a carroça descansando com a junta de antes (B.3), a frente leve e as quinas do sem rodas dos 7 tipos que baixam o
 * para-choque (B.4), a célula do meio do carro em cima da fita de pregos (B.6) e o auto de linha com as caixas do terceiro trilho de antes
 * (o B.5: o nível 0 e o desenho de antes, o AutoDeLinhaDoMetro.pecasDoTerceiro e o caixasDoTerceiro; o nível e o desenho do mundo são da
 * RegraDaAutoauditoria das Ruínas, e o novo só vale com as duas). As provas de antes do Carros rodam nela e na das Ruínas (a
 * NaRegraDeAntesDaAutoauditoria, registrada sozinha nos testes do pacote); a prova dela é o AutoauditoriaCarrosTest. No jogo, nunca.
 */
public final class RegraDaAutoauditoria {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDaAutoauditoria() {
	}

	/** A conta feita na regra de antes (as contas guardadas têm de ser esquecidas antes: DevilsDenCarros.esquecerOMundo). */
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

	/** Liga ou desliga a regra de antes na linha do teste (a extensão dos testes do Carros). Só os testes chamam. */
	public static void naLinhaDoTeste(boolean antes) {
		ANTES.set(antes);
	}
}
