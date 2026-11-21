package com.devilsden.graficos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A ESCOLHA GUARDADA (a G3, 21/11/2026): o graficos.json vai e volta; sem ele ou ilegível, "sem escolha" (a 1ª abertura pergunta). */
class PreferenciasTest {
	@TempDir
	Path config;

	@Test
	void vaiEVolta() throws IOException {
		assertFalse(Preferencias.existe(this.config));
		assertEquals(Optional.empty(), Preferencias.ler(this.config));
		Preferencias p = new Preferencias(Degrau.ALTO, Map.of("SHADOW_COLOR", "true", "TAAU", "false"), "21/11/2026 03:00");
		p.gravar(this.config);
		assertTrue(Preferencias.existe(this.config));
		assertTrue(Files.isRegularFile(this.config.resolve("devilsden/graficos.json")));
		assertEquals(Optional.of(p), Preferencias.ler(this.config));
		assertFalse(Files.exists(this.config.resolve("devilsden/graficos.json.novo")));
	}

	@Test
	void oIlegivelContaComoSemEscolha() throws IOException {
		Files.createDirectories(this.config.resolve("devilsden"));
		for (String texto : new String[] {"{", "[]", "{\"degrau\":\"épico\"}", "{\"versao\":1}"}) {
			Files.writeString(this.config.resolve("devilsden/graficos.json"), texto, StandardCharsets.UTF_8);
			assertEquals(Optional.empty(), Preferencias.ler(this.config), texto);
		}
		Files.writeString(this.config.resolve("devilsden/graficos.json"), "{\"degrau\":\"Médio\"}", StandardCharsets.UTF_8);
		assertEquals(Degrau.MEDIO, Preferencias.ler(this.config).orElseThrow().degrau());
	}
}
