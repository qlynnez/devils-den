package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * A FRENTE 4D (a decoração parte 3, a onda 4, 13/11/2026): o comércio, o escritório e o banco, a casa, a praça, a escola, a igreja e a
 * estação por dentro, as partes da 4D da garagem, da obra parada e da pista de skate, e os cortes das frentes de antes.
 * <ul>
 * <li>NA REGRA DE ANTES (RegraDa4D.naRegraDeAntes): os 20 tipos da amostra do InterioresTest, o terminal, o presídio, o esqueleto, o muro, a
 * estação, a plataforma e o armazém, as bases e as obras da indústria saem com as digitais do main 4064f4c2 (com a 4A, a 4R, a 4S e a 2ª
 * parte da 4C: medidas no WIP 1, que não põe nenhum móvel).</li>
 * </ul>
 */
class Frente4DTest {
	/** As digitais do main 4064f4c2 (a régua da regra de antes da 4D; medidas no WIP 1 da 4D, 13/11/2026). */
	static final Map<String, Long> DO_MAIN = Map.ofEntries(Map.entry("ARMAZEM", 0x6FF277AD9C27DF21L), Map.entry("BANCO", 0x3091633070428AE9L),
			Map.entry("BASES", 0x544CE2555D5215CAL), Map.entry("BOMBEIROS", 0xEB976B88F92A87B9L), Map.entry("CASA", 0x88793DB0BCE2AB8DL),
			Map.entry("CONVENIENCIA", 0x6FFC3DD414B75786L), Map.entry("DELEGACIA", 0x84B58B0E0E13A413L), Map.entry("EDIFICIO", 0x80C3B9B943A6F762L),
			Map.entry("ESCOLA", 0x263D59091A75AA92L), Map.entry("ESQUELETO", 0xDFD0FA78CC829188L), Map.entry("ESTACAO", 0x6E0B813A7A3A8265L),
			Map.entry("FARMACIA", 0x4C81F4946A9E1E9AL), Map.entry("FEIRA", 0xF19A08ADCF3CBAD5L), Map.entry("HOSPITAL", 0x5A0162E980ACF380L),
			Map.entry("IGREJA", 0x88D7EC2BC66A5C42L), Map.entry("INDUSTRIA_ARMAZEM", 0x3F94851548446EA7L),
			Map.entry("INDUSTRIA_ENTRADA", 0xDB7D9C9AA8CCFD3FL), Map.entry("INDUSTRIA_METALURGICA", 0xD7D05A0A1FFD3038L),
			Map.entry("INDUSTRIA_QUIMICA", 0xF8861C3A46188417L), Map.entry("INDUSTRIA_SILOS", 0x6934949E0887497AL),
			Map.entry("INDUSTRIA_SUBESTACAO", 0xAEFDB5948E6E0D11L), Map.entry("LOJA", 0x02A527DE84A93B6EL), Map.entry("MERCADO", 0xD6C14AA26AB32A94L),
			Map.entry("MURO", 0xBFB326E00D161706L), Map.entry("OFICINA", 0x03A43B063A50862FL), Map.entry("PARQUE", 0xF96DFE98E7D87751L),
			Map.entry("PLATAFORMA", 0x6FF277AD9C27DF21L), Map.entry("POSTO", 0x6F0D54D6AB13DBDEL), Map.entry("PRACA", 0x059B17CF1521F9D6L),
			Map.entry("PRESIDIO", 0x06E4B63669D7AB9FL), Map.entry("SHOPPING", 0x4DCFD0046AB79428L), Map.entry("SOBRADO", 0x64D7799108931063L),
			Map.entry("TERMINAL", 0xF29D14F95101DC1DL), Map.entry("TORRE", 0x2CB3D70F696D7FFAL));

	/** Os tipos de fora da amostra do InterioresTest (o terminal e o presídio pelo Frente2ATest; os outros pelo Frente3DTest.digitalDoTipo). */
	static final Tipo[] OUTROS = {Tipo.TERMINAL, Tipo.PRESIDIO, Tipo.ESQUELETO, Tipo.MURO, Tipo.ESTACAO, Tipo.PLATAFORMA, Tipo.ARMAZEM};

	/** As digitais de agora (os 20 tipos, os outros, as bases e as obras da indústria). */
	static Map<String, Long> digitais() {
		Map<String, Long> d = new java.util.TreeMap<>();
		for (Map.Entry<Tipo, Long> e : DigitaisDa2STest.digitaisDosPredios(DigitaisDa2STest.amostra()).entrySet()) {
			d.put(e.getKey().name(), e.getValue());
		}
		for (Tipo t : OUTROS) {
			d.put(t.name(), t == Tipo.TERMINAL ? Frente2ATest.digital(Frente2ATest.amostra(Tipo.TERMINAL, 24, 1))
					: t == Tipo.PRESIDIO ? Frente2ATest.digital(Frente2ATest.amostra(Tipo.PRESIDIO, 24, 2)) : Frente3DTest.digitalDoTipo(t));
		}
		d.put("BASES", DigitaisDa2STest.digitalDasBases());
		InterioresDaIndustriaTest.digitais(new java.util.TreeMap<>()).forEach((k, v) -> d.put("INDUSTRIA_" + k, v));
		return d;
	}

	static String texto(Map<String, Long> d) {
		StringBuilder s = new StringBuilder();
		d.forEach((k, v) -> s.append(String.format(Locale.ROOT, "%s 0x%016XL ", k, v)));
		return s.toString();
	}

	// ================================================================================================= as digitais e o limite

	@Test
	void naRegraDeAntesAsDigitaisDoMain() {
		Map<String, Long> antes = RegraDa4D.naRegraDeAntes(Frente4DTest::digitais);
		System.out.println("[medida] na regra de antes da 4D: " + texto(antes));
		assertEquals(new java.util.TreeMap<>(DO_MAIN), antes, "na regra de antes da 4D, as digitais do main 4064f4c2");
	}
}
