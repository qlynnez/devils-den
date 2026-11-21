package com.devilsden.graficos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * O TERROR IGUAL PARA TODOS (a regra do dono, Q44 e Q49; a G3, 21/11/2026): nenhum degrau mexe na distância de simulação (o nascer e o andar
 * das criaturas, ServerLevel.java:1543-1545 e IntegratedServer.java:102-107), na distância das entidades nem no brilho (o escuro da noite sem
 * shader, LightTexture.java:157-159). O teste lê o código do cliente do mod: nenhuma escrita nessas três opções.
 */
class TerrorIgualTest {
	private static final Path CLIENTE = Path.of("src/client/java/com/devilsden/graficos/client");

	private static String codigo(Path p) {
		try {
			return Files.readString(p, StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
	}

	@Test
	void nenhumaEscritaNaSimulacaoNasEntidadesNemNoBrilho() throws IOException {
		List<Path> arquivos;
		try (Stream<Path> s = Files.walk(CLIENTE)) {
			arquivos = s.filter(p -> p.toString().endsWith(".java")).toList();
		}
		assertTrue(arquivos.size() >= 10, "o cliente do mod lido inteiro");
		for (Path p : arquivos) {
			String c = codigo(p).replaceAll("\\s+", "");
			for (String proibido : new String[] {"simulationDistance().set(", "entityDistanceScaling().set(", "gamma().set("}) {
				assertFalse(c.contains(proibido), p.getFileName() + " escreve " + proibido);
			}
		}
	}

	@Test
	void oAplicarSoEscreveAsOpcoesDoDegrau() {
		String c = codigo(CLIENTE.resolve("AplicaDegrau.java")).replaceAll("\\s+", "");
		for (String esperado : new String[] {"renderDistance().set(", "graphicsMode().set(", "particles().set(", "cloudStatus().set(",
				"entityShadows().set(", "biomeBlendRadius().set(", "levelRenderer.allChanged()", "o.save()"}) {
			assertTrue(c.contains(esperado), "o AplicaDegrau chama " + esperado);
		}
		// o mipmap fica de fora (o jogo só o aplica ao sair da tela de vídeo); o Fabuloso nunca (o Iris o recusa com shader)
		assertFalse(c.contains("mipmapLevels().set("));
		assertFalse(c.contains("FABULOUS"));
	}
}
