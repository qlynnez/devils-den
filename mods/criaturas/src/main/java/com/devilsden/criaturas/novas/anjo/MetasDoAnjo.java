package com.devilsden.criaturas.novas.anjo;

/**
 * As metas do anjo adormecido (a especificação 08, 4.1: o andar e o golpe; o alvo). VAZIO na base; a frente do anjo ({@code novo-anjo}) o
 * preenche, com o {@code OlharSobreOAnjo} e o {@code OrcamentoDoOlhar}.
 */
public final class MetasDoAnjo {
	private MetasDoAnjo() {
	}

	public static void registrar(AnjoAdormecido anjo) {
	}

	/** O relatório do {@code /dd novas olhar} (o orçamento e o relógio do olhar); a frente do anjo preenche. */
	public static String relatorioDoOlhar() {
		return "o olhar dos anjos ainda não existe (a frente do anjo, novo-anjo, preenche)";
	}
}
