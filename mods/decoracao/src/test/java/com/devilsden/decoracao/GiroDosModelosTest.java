package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * O GIRO QUE O JOGO ACEITA (a frente 3I, 05/11/2026: a 1ª rodada de fotos mostrou o cubo roxo e preto do modelo que falta em quatro
 * variantes da porta-pallet e numa da embalagem): o giro de um elemento do modelo de bloco só vale em 0, 22,5 e 45 graus (para os dois
 * lados) e nos eixos x, y e z; com outro ângulo (o de 12 graus do estrado escorregado), o jogo recusa o modelo inteiro, e a variante sai
 * como o cubo do modelo que falta. Nenhum teste da conta via isso: o modelo é lido só no cliente. Todo modelo da decoração passa aqui.
 */
class GiroDosModelosTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_decoracao/models/block");
	private static final Set<Double> ANGULOS = Set.of(-45.0, -22.5, 0.0, 22.5, 45.0);

	@Test
	void todoGiroDeModeloEUmDosQueOJogoAceita() throws IOException {
		Map<String, String> ruins = new TreeMap<>();
		int modelos = 0;
		int giros = 0;
		List<Path> todos;
		try (Stream<Path> s = Files.list(MODELOS)) {
			todos = s.filter(p -> p.toString().endsWith(".json")).toList();
		}
		for (Path p : todos) {
			JsonObject j = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
			modelos++;
			if (!j.has("elements")) {
				continue;
			}
			for (JsonElement e : j.getAsJsonArray("elements")) {
				JsonObject o = e.getAsJsonObject();
				if (!o.has("rotation")) {
					continue;
				}
				giros++;
				JsonObject r = o.getAsJsonObject("rotation");
				double angulo = r.get("angle").getAsDouble();
				String eixo = r.get("axis").getAsString();
				if (!ANGULOS.contains(angulo) || !Set.of("x", "y", "z").contains(eixo)) {
					ruins.put(p.getFileName().toString(), "o giro de " + angulo + " no eixo " + eixo);
				}
			}
		}
		System.out.printf(java.util.Locale.ROOT, "[medida] os giros dos modelos da decoração: %d giros em %d modelos, fora do que o jogo aceita %s%n", giros,
				modelos, ruins);
		assertTrue(modelos > 1000 && giros > 0, "poucos modelos lidos: " + modelos);
		assertTrue(ruins.isEmpty(), "modelos com o giro que o jogo recusa (o cubo do modelo que falta): " + ruins);
	}
}
