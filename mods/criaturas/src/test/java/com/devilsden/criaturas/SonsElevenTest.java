package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import org.junit.jupiter.api.Test;

/**
 * OS SONS DO ELEVENLABS DE 05/12/2026 (os pedidos 1 a 31 do {@code 07-sons-das-criaturas-do-nether.md}; a lista
 * {@code lab/criaturas/sons_eleven.json}, os cortes {@code sons_eleven_cortes.json}, o script {@code lab/sons_eleven.py}): os sons do jogo
 * que os 4 mobs do Nether retexturizados trocam (o {@code assets/minecraft/sounds.json} do mod, com o {@code "replace": true}, a legenda
 * do jogo e as variações de cada pedido) apontam .ogg que existem; todo .ogg fora da {@code criatura/} é de um pedido, mono, 44,1 kHz,
 * de 0,10 a 5,0 s, com a linha de crédito do ElevenLabs (a data do pedido: a da lista, ou a própria do pedido gerado depois, o 31 de
 * 06/12/2026); o piglin zumbificado e o zoglin não mudam; nenhum pedido pendente (o 31, a morte do anjo, veio em 06/12/2026).
 */
class SonsElevenTest {
	static final Path ASSETS_DO_JOGO = SonsDaCriaturaTest.ASSETS.resolveSibling("minecraft");
	static final Path ELEVEN = SonsDaCriaturaTest.LISTA.resolveSibling("sons_eleven.json");
	static final Path CORTES = SonsDaCriaturaTest.LISTA.resolveSibling("sons_eleven_cortes.json");
	/** Os mobs retexturizados cujos sons o mod troca (o bruto é o piglin retexturizado: o {@code RegistroDoPiglin}). */
	static final Set<String> MOBS = Set.of("piglin", "piglin_brute", "ghast", "hoglin", "wither_skeleton");

	/** O pedido → os arquivos dele (relativos à pasta sounds), na ordem das variações. */
	static Map<String, String[]> arquivosDosPedidos() throws IOException {
		Map<String, String[]> m = new HashMap<>();
		for (Map.Entry<String, JsonElement> e : SonsDaCriaturaTest.json(ELEVEN).getAsJsonObject("pedidos").entrySet()) {
			JsonObject p = e.getValue().getAsJsonObject();
			if (p.has("pendente")) {
				continue;
			}
			String[] a = new String[p.get("variacoes").getAsInt()];
			for (int k = 0; k < a.length; k++) {
				a[k] = p.get("destino").getAsString() + (k + 1) + ".ogg";
			}
			m.put(e.getKey(), a);
		}
		return m;
	}

	@Test
	void osSonsDoJogoTrocadosApontamOsPedidos() throws IOException {
		JsonObject trocados = SonsDaCriaturaTest.json(ASSETS_DO_JOGO.resolve("sounds.json"));
		JsonObject eventos = SonsDaCriaturaTest.json(ELEVEN).getAsJsonObject("eventos");
		Set<String> esperados = new TreeSet<>();
		for (String ev : eventos.keySet()) {
			esperados.add(ev.substring("minecraft:".length()));
		}
		assertEquals(esperados, new TreeSet<>(trocados.keySet()), "os eventos da lista do lab e os do sounds.json do jogo");
		Map<String, String[]> pedidos = arquivosDosPedidos();
		for (String nome : trocados.keySet()) {
			String mob = nome.substring("entity.".length(), nome.lastIndexOf('.'));
			assertTrue(nome.startsWith("entity.") && MOBS.contains(mob), nome + ": só os 4 mobs do Nether retexturizados (e o bruto)");
			JsonObject ev = trocados.getAsJsonObject(nome);
			JsonObject doLab = eventos.getAsJsonObject("minecraft:" + nome);
			assertTrue(ev.get("replace").getAsBoolean(), nome + ": sem o replace, o jogo SOMA os nossos aos dele");
			assertEquals(doLab.get("legenda").getAsString(), ev.get("subtitle").getAsString(), nome + ": a legenda do jogo");
			assertTrue(ev.get("subtitle").getAsString().startsWith("subtitles.entity."), nome);
			String[] arquivos = pedidos.get(doLab.get("pedido").getAsString());
			assertNotNull(arquivos, nome + ": o pedido " + doLab.get("pedido") + " pendente ou inexistente");
			JsonArray sons = ev.getAsJsonArray("sounds");
			assertEquals(arquivos.length, sons.size(), nome + ": as variações do pedido");
			float volume = doLab.has("volume") ? doLab.get("volume").getAsFloat() : 1.0F;
			for (int k = 0; k < sons.size(); k++) {
				JsonObject e = sons.get(k).getAsJsonObject();
				assertFalse(e.has("type"), nome + ": arquivo, não referência");
				String alvo = e.get("name").getAsString();
				assertEquals("devilsden_criaturas:" + arquivos[k].replace(".ogg", ""), alvo, nome);
				assertTrue(Files.isRegularFile(SonsDaCriaturaTest.SONS.resolve(arquivos[k])), nome + ": falta " + arquivos[k]);
				assertEquals(volume, e.has("volume") ? e.get("volume").getAsFloat() : 1.0F, 1e-6, nome + ": o volume do jogo");
			}
		}
		// as falas que mais aparecem (o parado, o bravo, a ferida, a morte, o pânico, o aviso) e os mobs que NÃO mudam
		for (String n : new String[] {"entity.piglin.ambient", "entity.piglin.retreat", "entity.ghast.warn", "entity.hoglin.angry",
				"entity.wither_skeleton.death"}) {
			assertTrue(trocados.has(n), "falta " + n);
		}
		for (String n : trocados.keySet()) {
			assertFalse(n.contains("zombified") || n.contains("zoglin") || n.endsWith(".step"), n + ": fora do pedido");
		}
	}

	@Test
	void todoOggDoElevenEDeUmPedidoComOCredito() throws IOException {
		Map<String, String[]> pedidos = arquivosDosPedidos();
		Map<String, String> donos = new HashMap<>();
		for (Map.Entry<String, String[]> e : pedidos.entrySet()) {
			for (String a : e.getValue()) {
				assertEquals(null, donos.put(a, e.getKey()), a + ": dois pedidos no mesmo arquivo");
			}
		}
		JsonObject cortes = SonsDaCriaturaTest.json(CORTES).getAsJsonObject("arquivos");
		assertEquals(new TreeSet<>(donos.keySet()), new TreeSet<>(cortes.keySet()), "os cortes do lab e os pedidos");
		Map<String, String> creditos = SonsDaCriaturaTest.creditos();
		JsonObject lista = SonsDaCriaturaTest.json(ELEVEN);
		Set<String> achados = new HashSet<>();
		Set<String> fontes = new HashSet<>();
		for (Path p : SonsDaCriaturaTest.oggs()) {
			String r = SonsDaCriaturaTest.relativo(p);
			if (r.startsWith("criatura/")) {
				continue;
			}
			achados.add(r);
			assertTrue(donos.containsKey(r), r + ": nenhum pedido o faz");
			SonsDaCriaturaTest.Ogg o = SonsDaCriaturaTest.ler(p);
			assertEquals(1, o.canais(), r + ": o som com posição é MONO");
			assertEquals(44100, o.taxa(), r);
			assertTrue(o.duracao() >= SonsDaCriaturaTest.MINIMO && o.duracao() <= SonsDaCriaturaTest.ELEVEN_MAXIMO,
					String.format(Locale.ROOT, "%s: %.2f s", r, o.duracao()));
			String linha = creditos.get(r);
			assertNotNull(linha, r + ": sem a linha de crédito");
			JsonObject doPedido = lista.getAsJsonObject("pedidos").getAsJsonObject(donos.get(r));
			String data = doPedido.has("data") ? doPedido.get("data").getAsString() : lista.get("data").getAsString();
			assertTrue(linha.contains("crédito: elevenlabs.io") && linha.contains("data: " + data + " (gerado"), r + ": a linha de crédito: " + linha);
			JsonObject c = cortes.getAsJsonObject(r);
			assertTrue(linha.contains(c.get("fonte").getAsString()), r + ": o crédito cita a fonte");
			assertEquals(donos.get(r), c.get("pedido").getAsString(), r);
			assertTrue(fontes.add(c.get("sha256_da_fonte").getAsString()), r + ": a mesma gravação em dois arquivos");
		}
		assertEquals(donos.keySet(), achados, "os arquivos dos pedidos e os da pasta");
		// 31 pedidos de 4 variações, o 9 (a morte do ghast) com 8: 128 .ogg (os 124 do zip de 05/12/2026 e os 4 do pedido 31, de 06/12/2026)
		assertEquals(31, pedidos.size(), "os pedidos que vieram");
		assertEquals(31, lista.getAsJsonObject("pedidos").size(), "os pedidos da lista: nenhum pendente");
		assertEquals(128, achados.size(), "os .ogg do ElevenLabs");
		JsonObject p31 = lista.getAsJsonObject("pedidos").getAsJsonObject("31");
		assertFalse(p31.has("pendente"), "o pedido 31 (o anjo.morte) veio em 06/12/2026");
		assertEquals("anjo/morte", p31.get("destino").getAsString(), "o pedido 31 é a morte do anjo");
		assertEquals("06/12/2026", p31.get("data").getAsString(), "o pedido 31: a data própria (gerado depois do zip)");
	}
}
