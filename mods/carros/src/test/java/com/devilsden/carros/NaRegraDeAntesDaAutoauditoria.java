package com.devilsden.carros;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * AS PROVAS DE ANTES DO CARROS NA REGRA DE ANTES DA AUTOAUDITORIA FINAL (13/11/2026; registrada sozinha: o junit-platform.properties e o
 * META-INF/services dos testes): as classes de teste do Carros afirmam as digitais e as frotas do main de antes dos consertos da parte B (o
 * carro-forte fora da faixa, a junta da carroça, a ponta do sem rodas, a fita debaixo do carro, o terceiro trilho do auto de linha); elas
 * rodam na regra de antes do Carros e na das Ruínas (o B.5), da 1ª conta da classe (o BeforeAll) à última. O AutoauditoriaCarrosTest, a prova
 * dos consertos, roda com eles.
 * <p>
 * SÓ AS DO PACOTE com.devilsden.carros (a volta do integrador, 13/11/2026): o dev/build.gradle põe o sourceSets.test.output do Carros no
 * classpath de teste do dev, e essa saída leva os recursos de teste (o junit-platform.properties e o META-INF/services): a extensão corre
 * também nas classes do dev, e o medidor media o Carros com os consertos desligados. As do dev ficam com eles (e o VariedadeTest confere).
 */
public class NaRegraDeAntesDaAutoauditoria implements BeforeAllCallback, BeforeEachCallback, AfterEachCallback, AfterAllCallback {
	/** A classe do teste é uma prova de antes do Carros (do pacote dele, menos a prova dos consertos)? */
	static boolean emAntes(ExtensionContext c) {
		return c.getTestClass().map(k -> k.getPackageName().equals("com.devilsden.carros") && k != AutoauditoriaCarrosTest.class).orElse(false);
	}

	private static void regras(boolean antes) {
		RegraDaAutoauditoria.naLinhaDoTeste(antes);
		com.devilsden.ruinas.RegraDaAutoauditoria.naLinhaDoTeste(antes);
	}

	/** A classe é a prova dos consertos (a única do Carros que roda com eles)? */
	static boolean daProva(ExtensionContext c) {
		return c.getTestClass().map(k -> k == AutoauditoriaCarrosTest.class).orElse(false);
	}

	@Override
	public void beforeAll(ExtensionContext c) {
		regras(emAntes(c));
		// o que as classes de antes guardaram (as contas por semente) foi feito na regra de antes: a prova dos consertos começa e termina com
		// tudo esquecido, e nada de uma regra vaza para a outra
		if (daProva(c)) {
			DevilsDenCarros.esquecerOMundo();
		}
	}

	@Override
	public void beforeEach(ExtensionContext c) {
		regras(emAntes(c));
	}

	@Override
	public void afterEach(ExtensionContext c) {
		regras(emAntes(c));
	}

	@Override
	public void afterAll(ExtensionContext c) {
		regras(false);
		if (daProva(c)) {
			DevilsDenCarros.esquecerOMundo();
		}
	}
}
