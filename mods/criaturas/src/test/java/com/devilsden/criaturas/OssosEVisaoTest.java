package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.entidade.Visao;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.Test;

/** Os nomes dos ossos (V0-13), o desenho a 96 e o cone do "viu" (V0-05, V0-07) e os eventos de entidade (V0-09). */
class OssosEVisaoTest {
	@Test
	void osNomesDosOssosSaoUnicos() {
		List<String> todos = Ossos.todos();
		assertEquals(44, Ossos.ossos().size(), "os 44 ossos do trailer");
		assertEquals(91, todos.size(), "os 44 ossos e os 47 caroços");
		assertEquals(todos.size(), new HashSet<>(todos).size(), "nomes repetidos: o addOrReplaceChild trocaria em silêncio");
	}

	/** O contrato com a V1: os grupos do corpo_trailer.bbmodel são exatamente os nomes do Ossos. */
	@Test
	void osNomesSaoOsDaBibliotecaDaV1() throws Exception {
		try (InputStream in = getClass().getResourceAsStream("/assets/devilsden_criaturas/models/criatura/corpo_trailer.bbmodel")) {
			assertNotNull(in, "o corpo_trailer.bbmodel da V1 não está nos recursos");
			JsonObject arquivo = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
			Set<String> nomes = new TreeSet<>();
			juntar(arquivo.getAsJsonArray("outliner"), nomes);
			assertEquals(new TreeSet<>(Ossos.todos()), nomes);
		}
	}

	private static void juntar(JsonArray filhos, Set<String> nomes) {
		for (JsonElement e : filhos) {
			if (e.isJsonObject()) {
				JsonObject g = e.getAsJsonObject();
				nomes.add(g.get("name").getAsString());
				if (g.has("children")) {
					juntar(g.getAsJsonArray("children"), nomes);
				}
			}
		}
	}

	@Test
	void oDesenhoAte96Blocos() {
		assertTrue(Visao.desenhaA(95.9 * 95.9));
		assertFalse(Visao.desenhaA(96.1 * 96.1));
		assertTrue(Visao.desenhaA(40.0 * 40.0));
		assertTrue(Visao.desenhaA(64.0 * 64.0));
	}

	@Test
	void oConeDoOlhar() {
		Vec3 olho = new Vec3(0, 64, 0);
		Vec3 frente = new Vec3(0, 0, 1);
		assertTrue(Visao.noCone(olho, frente, new Vec3(0, 64, 10)), "de frente");
		assertTrue(Visao.noCone(olho, frente, new Vec3(5, 64, 10)), "a 27° do centro");
		assertFalse(Visao.noCone(olho, frente, new Vec3(10, 64, 2)), "a 79° do centro");
		assertFalse(Visao.noCone(olho, frente, new Vec3(0, 64, -10)), "atrás");
	}

	@Test
	void osEventosNaoColidemComOsDoJogo() {
		Set<Byte> vistos = new HashSet<>();
		for (byte b : EventosDaCriatura.TODOS) {
			assertTrue(b > EventosDaCriatura.MAIOR_DO_JOGO, "o evento " + b + " colide com os do jogo (até 63)");
			assertTrue(vistos.add(b), "o evento " + b + " repetido");
			assertTrue(EventosDaCriatura.nosso(b));
		}
		assertFalse(EventosDaCriatura.nosso((byte) 3), "o 3 (a morte) é do jogo");
	}
}
