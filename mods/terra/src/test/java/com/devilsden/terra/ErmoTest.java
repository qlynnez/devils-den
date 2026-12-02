package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * O TIPO DO ERMO DA ETAPA 2 (o Topo do Nether, 02/12/2026; a especificação da etapa 2, seções 0.2 e 7.1): o {@code ermo.json} gerado tem o
 * {@code piglin_safe} true (o piglin e o hoglin do diretor não viram zumbi/zoglin) e TODO o resto igual ao overworld do jogo
 * ({@code DimensionTypes.java:14-29}, os campos do {@code TIPO_OVERWORLD} do lab/gera_terra.py).
 */
class ErmoTest {
	private static final Map<String, String> OVERWORLD = Map.ofEntries(Map.entry("ultrawarm", "false"), Map.entry("natural", "true"),
			Map.entry("respawn_anchor_works", "false"), Map.entry("bed_works", "true"), Map.entry("has_raids", "true"),
			Map.entry("has_skylight", "true"), Map.entry("has_ceiling", "false"), Map.entry("coordinate_scale", "1.0"),
			Map.entry("ambient_light", "0.0"), Map.entry("logical_height", "384"), Map.entry("effects", "\"minecraft:overworld\""),
			Map.entry("infiniburn", "\"#minecraft:infiniburn_overworld\""), Map.entry("min_y", "-64"), Map.entry("height", "384"),
			Map.entry("monster_spawn_light_level", "{\"type\":\"minecraft:uniform\",\"value\":{\"max_inclusive\":7,\"min_inclusive\":0}}"),
			Map.entry("monster_spawn_block_light_limit", "0"));

	@Test
	void oPiglinSafeLigadoEORestoDoOverworld() throws IOException {
		JsonObject tipo = JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/devilsden_terra/dimension_type/ermo.json"),
				StandardCharsets.UTF_8)).getAsJsonObject();
		assertTrue(tipo.get("piglin_safe").getAsBoolean(), "a etapa 2 liga o piglin_safe");
		TreeSet<String> campos = new TreeSet<>(tipo.keySet());
		campos.remove("piglin_safe");
		assertEquals(new TreeSet<>(OVERWORLD.keySet()), campos, "os campos do overworld, nem um a mais nem a menos");
		for (Map.Entry<String, String> e : OVERWORLD.entrySet()) {
			JsonElement esperado = JsonParser.parseString(e.getValue());
			JsonElement lido = tipo.get(e.getKey());
			if (esperado.isJsonPrimitive() && esperado.getAsJsonPrimitive().isNumber()) {
				assertEquals(esperado.getAsDouble(), lido.getAsDouble(), 0.0, e.getKey());
			} else {
				assertEquals(esperado, lido, e.getKey());
			}
		}
	}
}
