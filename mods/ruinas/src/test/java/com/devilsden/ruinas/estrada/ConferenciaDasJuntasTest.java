package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.ConferenciaDasJuntas.Tipo;
import com.devilsden.ruinas.estrada.JuntasDoPoste.Forma;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A conferência das juntas em toda parte (07/10/2026) confere a si mesma: ela REPROVA os postes de antes (o controle, a
 * prova de que os testes dos escritores podem falhar: o poste da rotatória com o braço solto e a luminária no teto, o toco
 * cortado reto, o caído flutuando na meia altura, o mastro do aeroporto com as luminárias soltas em volta do alto e o
 * caído com a luminária do teto na ponta) e APROVA os postes da rua (PostesDeLuz.pecas, a regra das juntas que os outros
 * escritores passaram a usar). E a luminária caída no chão (o modelo novo do lab/gera_mobiliario.py) encosta no chão em
 * todos os giros.
 */
class ConferenciaDasJuntasTest {
	private static final Path RECURSOS = Path.of("src/main/resources/assets/devilsden_ruinas");

	/** O chão debaixo das colunas de x0 a x1 (em z 0), em y -1. */
	private static void chao(ConferenciaDasJuntas g, int x0, int x1) {
		for (int x = x0; x <= x1; x++) {
			g.por(x, -1, 0, Tipo.CHAO);
		}
	}

	@Test
	void reprovaOsPostesDeAntes() {
		// o poste da rotatória (e da rua) de antes: o POSTE até o alto, o braço deitado no vizinho e a luminária no teto
		ConferenciaDasJuntas inteiro = new ConferenciaDasJuntas();
		for (int y = 0; y <= 5; y++) {
			inteiro.por(0, y, 0, Tipo.POSTE);
		}
		inteiro.por(-1, 5, 0, Tipo.BRACO, Forma.RETO, 1, 0);
		inteiro.por(-2, 5, 0, Tipo.BRACO, Forma.RETO, 1, 0);
		inteiro.por(-2, 4, 0, Tipo.LUMINARIA, Forma.RETO, 0, 0);
		List<String> d = inteiro.defeitos();
		System.out.println("[medida] o controle, o poste inteiro de antes: " + d);
		assertTrue(d.stream().anyMatch(s -> s.startsWith("o braço solto")), d.toString());
		assertTrue(d.stream().anyMatch(s -> s.startsWith("o braço acaba cortado reto")), d.toString());
		assertTrue(d.stream().anyMatch(s -> s.startsWith("a luminária solta")), d.toString());
		assertTrue(d.stream().anyMatch(s -> s.startsWith("o cano em pé cortado reto")), d.toString());
		// o toco de antes: o cano cortado reto
		ConferenciaDasJuntas toco = new ConferenciaDasJuntas();
		toco.por(0, 0, 0, Tipo.POSTE);
		toco.por(0, 1, 0, Tipo.POSTE);
		assertEquals(1, toco.defeitos().size(), toco.defeitos().toString());
		// o caído de antes: o pé reto e o POSTE deitado na meia altura (o braço que não chega em cotovelo nenhum)
		ConferenciaDasJuntas caido = new ConferenciaDasJuntas();
		chao(caido, 0, 4);
		caido.por(0, 0, 0, Tipo.POSTE);
		for (int x = 1; x <= 4; x++) {
			caido.por(x, 0, 0, Tipo.BRACO, Forma.RETO, 1, 0);
		}
		d = caido.defeitos();
		assertTrue(d.stream().anyMatch(s -> s.startsWith("o braço solto")) && d.stream().anyMatch(s -> s.startsWith("o cano em pé cortado reto")),
				d.toString());
		// o mastro do aeroporto de antes: o cano reto até o alto e as luminárias do teto soltas dos lados
		ConferenciaDasJuntas mastro = new ConferenciaDasJuntas();
		for (int y = 0; y < 14; y++) {
			mastro.por(0, y, 0, Tipo.POSTE);
		}
		mastro.por(1, 13, 0, Tipo.LUMINARIA, Forma.RETO, 0, 0);
		mastro.por(-1, 13, 0, Tipo.LUMINARIA, Forma.RETO, 0, 0);
		mastro.por(0, 13, 1, Tipo.LUMINARIA, Forma.RETO, 0, 0);
		d = mastro.defeitos();
		assertEquals(3, d.stream().filter(s -> s.startsWith("a luminária solta")).count(), d.toString());
		assertTrue(d.stream().anyMatch(s -> s.startsWith("o cano em pé cortado reto")), d.toString());
		// o mastro caído de antes: o pé reto, o POSTE deitado no ar e a luminária do teto na ponta
		ConferenciaDasJuntas mastroCaido = new ConferenciaDasJuntas();
		chao(mastroCaido, 0, 5);
		mastroCaido.por(0, 0, 0, Tipo.POSTE);
		for (int x = 1; x <= 4; x++) {
			mastroCaido.por(x, 0, 0, Tipo.BRACO, Forma.RETO, 1, 0);
		}
		mastroCaido.por(5, 0, 0, Tipo.LUMINARIA, Forma.RETO, 0, 0);
		d = mastroCaido.defeitos();
		assertTrue(d.stream().anyMatch(s -> s.startsWith("a luminária solta")) && d.stream().anyMatch(s -> s.startsWith("o braço solto")), d.toString());
		// o toco partido certo, o caído certo (o toco, o pé partido e o cano no chão) e o cano caído sem o pé
		ConferenciaDasJuntas certo = new ConferenciaDasJuntas();
		chao(certo, 0, 4);
		certo.por(0, 0, 0, Tipo.PECA, Forma.TOCO, 1, 0);
		certo.por(1, 0, 0, Tipo.PECA, Forma.CAIDO_PARTIDO, 1, 0);
		for (int x = 2; x <= 4; x++) {
			certo.por(x, 0, 0, Tipo.CAIDO, Forma.RETO, 1, 0);
		}
		assertEquals(List.of(), certo.defeitos());
		certo.por(0, 0, 0, Tipo.PECA, Forma.TOCO, 3, 0);
		assertTrue(certo.defeitos().stream().anyMatch(s -> s.startsWith("as lascas do toco")), certo.defeitos().toString());
		ConferenciaDasJuntas solto = new ConferenciaDasJuntas();
		chao(solto, 0, 2);
		solto.por(1, 0, 0, Tipo.CAIDO, Forma.RETO, 1, 0);
		assertTrue(solto.defeitos().stream().anyMatch(s -> s.startsWith("o cano caído solto")), solto.defeitos().toString());
	}

	@Test
	void aprovaOsPostesDaRua() {
		// as peças dos postes da rua, nos cinco estados e nos quatro rumos (a regra que a rotatória e o aeroporto passaram a usar)
		int conferidos = 0;
		for (PostesDeLuz.Estado estado : PostesDeLuz.Estado.values()) {
			for (int fora = 0; fora < 4; fora++) {
				for (int ao = 0; ao < 4; ao++) {
					if ((ao & 1) == (fora & 1)) {
						continue;
					}
					int altura = estado == PostesDeLuz.Estado.INTEIRO ? PostesDeLuz.ALTURA : 2;
					ConferenciaDasJuntas g = new ConferenciaDasJuntas();
					for (int x = -6; x <= 6; x++) {
						for (int z = -6; z <= 6; z++) {
							g.por(x, -1, z, Tipo.CHAO);
						}
					}
					for (PostesDeLuz.Peca c : PostesDeLuz.pecas(estado, altura, fora, ao)) {
						g.por(0, 0, 0, c);
					}
					assertEquals(List.of(), g.defeitos(), estado + " fora " + fora + " ao " + ao);
					conferidos++;
				}
			}
		}
		System.out.printf("[medida] %d postes da rua aprovados pela conferência (5 estados, os rumos)%n", conferidos);
	}

	private static JsonObject ler(Path arquivo) {
		try (Reader r = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(r).getAsJsonObject();
		} catch (IOException e) {
			throw new AssertionError("não leu " + arquivo, e);
		}
	}

	@Test
	void aLuminariaCaidaEncostaNoChao() {
		JsonElement v = ler(RECURSOS.resolve("blockstates/luminaria.json")).getAsJsonObject("variants").get("presa=chao");
		assertTrue(v != null && v.isJsonArray() && v.getAsJsonArray().size() >= 4, "a luminária caída sem os giros: " + v);
		for (JsonElement e : v.getAsJsonArray()) {
			String m = e.getAsJsonObject().get("model").getAsString();
			JsonObject modelo = ler(RECURSOS.resolve("models/block/" + m.substring(m.indexOf("block/") + 6) + ".json"));
			double menor = Double.MAX_VALUE;
			double maior = -Double.MAX_VALUE;
			for (JsonElement el : modelo.getAsJsonArray("elements")) {
				menor = Math.min(menor, el.getAsJsonObject().getAsJsonArray("from").get(1).getAsDouble());
				maior = Math.max(maior, el.getAsJsonObject().getAsJsonArray("to").get(1).getAsDouble());
				// o giro, quando há, é em volta do eixo Y (a caixa não sai do chão)
				JsonObject rot = el.getAsJsonObject().getAsJsonObject("rotation");
				assertFalse(rot != null && !rot.get("axis").getAsString().equals("y"), m + ": a caixa caída gira fora do chão");
			}
			assertEquals(0.0, menor, 1e-6, m + ": a luminária caída não encosta no chão");
			assertTrue(maior <= 8 + 1e-6, m + ": a luminária caída alta demais (" + maior + ")");
		}
	}
}
