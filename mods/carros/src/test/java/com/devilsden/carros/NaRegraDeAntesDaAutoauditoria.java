package com.devilsden.carros;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * AS PROVAS DE ANTES DO CARROS NA REGRA DE ANTES DA AUTOAUDITORIA FINAL (13/11/2026; registrada sozinha: o junit-platform.properties e o
 * META-INF/services dos testes): as classes de teste do Carros afirmam as digitais e as frotas do main de antes dos consertos da parte B (o
 * carro-forte fora da faixa, a junta da carroça, a ponta do sem rodas, a fita debaixo do carro); elas rodam na regra de antes, da 1ª conta
 * da classe (o BeforeAll) à última. O AutoauditoriaCarrosTest, a prova dos consertos, roda com eles.
 */
public class NaRegraDeAntesDaAutoauditoria implements BeforeAllCallback, BeforeEachCallback, AfterEachCallback, AfterAllCallback {
	private static boolean daProva(ExtensionContext c) {
		return c.getTestClass().map(k -> k == AutoauditoriaCarrosTest.class).orElse(false);
	}

	@Override
	public void beforeAll(ExtensionContext c) {
		RegraDaAutoauditoria.naLinhaDoTeste(!daProva(c));
	}

	@Override
	public void beforeEach(ExtensionContext c) {
		RegraDaAutoauditoria.naLinhaDoTeste(!daProva(c));
	}

	@Override
	public void afterEach(ExtensionContext c) {
		RegraDaAutoauditoria.naLinhaDoTeste(!daProva(c));
	}

	@Override
	public void afterAll(ExtensionContext c) {
		RegraDaAutoauditoria.naLinhaDoTeste(false);
	}
}
