package com.devilsden.carros;

/**
 * O QUE AS PROVAS DO DEV USAM DOS TESTES DO CARROS (a autoauditoria final da decoração parte 3, a volta do integrador, 13/11/2026): o
 * dev/build.gradle põe a saída de teste do Carros no classpath de teste do dev, e a prova do batido na defensa sem rodas (o
 * Veiculos3CNasBuscasTest: a defensa só sai no mundo de relevo da semente 20261003) usa a conta do desenho do LixaoDaVila4C2Test e o
 * esquecer das contas guardadas entre a regra de antes e a de hoje.
 */
public final class ParaOsTestesDoDev {
	private ParaOsTestesDoDev() {
	}

	/** O ponto mais baixo do desenho do veículo (px, no modelo: o LixaoDaVila4C2Test.maisBaixoDesenhado). */
	public static double maisBaixoDesenhado(Carro c) {
		return LixaoDaVila4C2Test.maisBaixoDesenhado(c);
	}

	/** Esquece as contas guardadas do Carros (o DevilsDenCarros.esquecerOMundo). */
	public static void esquecerOMundo() {
		DevilsDenCarros.esquecerOMundo();
	}
}
