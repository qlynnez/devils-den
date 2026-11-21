package com.devilsden.graficos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.Test;

/**
 * Os PADRÕES PELO YOSBR (a G3, 21/11/2026): o {@code pack/config/yosbr/options.txt} e o {@code pack/config/yosbr/config/iris.properties}, que o
 * YOSBR 0.1.2 copia para a pasta do jogo só se o destino não existe. O options.txt precisa da {@code version:3465} (a versão de dados do
 * 1.20.1, SharedConstants.java:18; sem ela, o conversor do jogo roda desde a versão 0), traz as opções do jogo do degrau padrão (o Baixo) e o
 * áudio direcional ligado ("use fones"); nada da simulação, e o brilho, se vier, nunca acima de 1. O iris.properties aponta o nosso pacote,
 * desligado até a escolha.
 */
class PadroesDoYosbrTest {
	private static final Path YOSBR = Path.of("../../pack/config/yosbr");

	private static Map<String, String> opcoes() throws IOException {
		Map<String, String> m = new LinkedHashMap<>();
		for (String l : Files.readAllLines(YOSBR.resolve("options.txt"), StandardCharsets.UTF_8)) {
			if (l.isBlank()) {
				continue;
			}
			int i = l.indexOf(':');
			assertTrue(i > 0, "a linha do options.txt é chave:valor: " + l);
			assertFalse(m.containsKey(l.substring(0, i)), "a chave repetida: " + l);
			m.put(l.substring(0, i), l.substring(i + 1));
		}
		return m;
	}

	@Test
	void oOptionsTxt() throws IOException {
		Map<String, String> o = opcoes();
		assertEquals("3465", o.get("version"), "a versão de dados do 1.20.1");
		assertEquals("true", o.get("directionalAudio"), "o áudio direcional ligado (use fones)");
		Degrau d = Degrau.PADRAO;
		assertEquals(String.valueOf(d.chunks), o.get("renderDistance"));
		assertEquals(d.graficos == Degrau.Graficos.RAPIDOS ? "0" : "1", o.get("graphicsMode"));
		assertEquals(String.valueOf(switch (d.particulas) {
			case TODAS -> 0;
			case REDUZIDAS -> 1;
			case MINIMAS -> 2;
		}), o.get("particles"));
		assertEquals(switch (d.nuvens) {
			case NAO -> "\"false\"";
			case RAPIDAS -> "\"fast\"";
			case DETALHADAS -> "\"true\"";
		}, o.get("renderClouds"));
		assertEquals(String.valueOf(d.sombrasDasEntidades), o.get("entityShadows"));
		assertEquals(String.valueOf(d.transicaoDeBiomas), o.get("biomeBlendRadius"));
		assertFalse(o.containsKey("simulationDistance"), "a simulação não é do degrau (o terror igual)");
		assertFalse(o.containsKey("entityDistanceScaling"), "a distância das entidades não é do degrau");
		assertFalse(o.containsKey("graphicsMode") && o.get("graphicsMode").equals("2"), "nunca o Fabuloso");
		if (o.containsKey("gamma")) {
			double brilho = Double.parseDouble(o.get("gamma"));
			assertTrue(brilho >= 0.0 && brilho <= 1.0, "o brilho entre 0 e 1");
		}
	}

	@Test
	void oIrisProperties() throws IOException {
		Properties p = new Properties();
		try (var r = Files.newBufferedReader(YOSBR.resolve("config/iris.properties"), StandardCharsets.ISO_8859_1)) {
			p.load(r);
		}
		assertEquals(EntregaDoShader.NOME, p.getProperty("shaderPack"));
		assertEquals("false", p.getProperty("enableShaders"), "até a escolha, sem shader");
		assertEquals("true", p.getProperty("disableUpdateMessage"));
	}

	@Test
	void aConfiguracaoDoSomContinuaLa() {
		// a S1 (o eco) tem a dela na mesma pasta: a G3 não a toca
		assertTrue(Files.isDirectory(YOSBR.resolve("config/sound_physics_remastered")));
	}
}
