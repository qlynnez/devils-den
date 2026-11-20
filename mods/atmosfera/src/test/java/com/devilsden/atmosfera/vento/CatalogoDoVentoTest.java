package com.devilsden.atmosfera.vento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.atmosfera.vento.CatalogoDoVento.Laco;
import com.devilsden.atmosfera.vento.CatalogoDoVento.Rajada;
import com.devilsden.atmosfera.vento.CatalogoDoVento.Segmento;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** O motor lê o manifesto de verdade (o do pacote 1) e cada evento que ele vai tocar existe no sounds.json. */
class CatalogoDoVentoTest {
	static final String MANIFESTO = "/assets/devilsden_atmosfera/sounds/vento/manifesto.json";

	static CatalogoDoVento catalogo() {
		try (InputStream in = CatalogoDoVentoTest.class.getResourceAsStream(MANIFESTO)) {
			assertNotNull(in, "o manifesto do vento no classpath: " + MANIFESTO);
			return CatalogoDoVento.ler(new InputStreamReader(in, StandardCharsets.UTF_8));
		} catch (java.io.IOException ex) {
			throw new AssertionError(ex);
		}
	}

	static JsonObject json(String caminho) {
		try (InputStream in = CatalogoDoVentoTest.class.getResourceAsStream(caminho)) {
			assertNotNull(in, caminho);
			try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
				return JsonParser.parseReader(r).getAsJsonObject();
			}
		} catch (java.io.IOException ex) {
			throw new AssertionError(ex);
		}
	}

	@Test
	void asContagensDoPacote1() {
		CatalogoDoVento c = catalogo();
		assertEquals(24, c.cama().size(), "a cama: 24 segmentos");
		assertEquals(3, c.assobio().size(), "o assobio: 3 laços");
		assertEquals(36, c.rajadas().size(), "as rajadas: 36");
		assertEquals(80, c.cruzamentoTiques(), "o cruzamento: 80 tiques (4 s)");
		assertEquals(0.5, c.volumeDeHoje(), 1e-9);
	}

	@Test
	void cadaEventoExisteNoSoundsJson() {
		CatalogoDoVento c = catalogo();
		JsonObject sons = json("/assets/devilsden_atmosfera/sounds.json");
		Set<String> ids = new HashSet<>();
		for (Segmento s : c.cama()) {
			assertTrue(sons.has(s.evento()), "a cama " + s.evento());
			assertTrue(sons.has(s.eventoDaGemea()), "a gêmea " + s.eventoDaGemea());
			assertTrue(s.evento().startsWith("ambient."), "o Sound Physics pula o ambient.: " + s.evento());
			assertTrue(s.tiques() >= 400 && s.tiques() <= 800, s.id() + " " + s.tiques());
			assertTrue(ids.add(s.id()), "repetido: " + s.id());
		}
		for (Laco l : c.assobio()) {
			assertTrue(sons.has(l.evento()), "o assobio " + l.evento());
		}
		for (Rajada r : c.rajadas()) {
			assertTrue(sons.has(r.evento()), "a rajada " + r.evento());
			assertTrue(r.tiques() > 0, r.id());
		}
	}

	@Test
	void aPaletaCobreATagVento() {
		CatalogoDoVento c = catalogo();
		JsonObject tag = json("/data/devilsden_atmosfera/tags/worldgen/biome/vento.json");
		for (JsonElement el : tag.getAsJsonArray("values")) {
			String bioma = el.isJsonObject() ? el.getAsJsonObject().get("id").getAsString() : el.getAsString();
			assertTrue(c.paleta().containsKey(bioma), "a paleta do bioma " + bioma);
			Map<String, Double> pesos = c.pesos(bioma, false);
			assertEquals(24, pesos.size());
			assertTrue(pesos.values().stream().allMatch(p -> p > 0), "no normal, todo segmento pode sair em " + bioma);
		}
	}

	@Test
	void naTempestadeOCalmoSai() {
		CatalogoDoVento c = catalogo();
		Map<String, Double> pesos = c.pesos("devilsden_terra:ermo_de_pedra", true);
		int calmos = 0;
		for (Segmento s : c.cama()) {
			if (s.forca().equals("calmo")) {
				calmos++;
				assertEquals(0.0, pesos.get(s.id()), 1e-9, s.id());
			} else {
				assertTrue(pesos.get(s.id()) > 0, s.id());
			}
		}
		assertTrue(calmos > 0);
	}

	@Test
	void oBiomaSemLinhaNaPaletaNaoEncolhe() {
		Map<String, Double> pesos = catalogo().pesos("devilsden_terra:um_bioma_novo", false);
		assertTrue(pesos.values().stream().allMatch(p -> p > 0));
	}

	@Test
	void oManifestoQuebradoAvisa() {
		assertThrows(IllegalArgumentException.class, () -> CatalogoDoVento.ler(new StringReader("{\"cama\": []}")));
	}
}
