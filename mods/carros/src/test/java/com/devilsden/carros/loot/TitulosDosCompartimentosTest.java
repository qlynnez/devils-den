package com.devilsden.carros.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.devilsden.carros.TipoDeCarro;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * OS TÍTULOS DAS TELAS DOS VEÍCULOS NAS DUAS LÍNGUAS (a revisão independente da Alpha, 21/11/2026: o título ia fixo em português, pelo
 * Component.literal). Toda tela abre com o Component.translatable da chave do título (Compartimento.chave); este teste confere que toda
 * chave que o código pode usar existe no pt_br.json e no en_us.json do Carros, que o pt_br diz o título do código, que nenhum título novo
 * fica sem a chave, que nenhuma chave sobra nos arquivos e que nenhuma mensagem fixa voltou ao pacote do loot.
 */
class TitulosDosCompartimentosTest {
	static final Path LOOT = Path.of("src/main/java/com/devilsden/carros/loot");
	static final Pattern TITULO = Pattern.compile("new Compartimento\\(\"[a-z_]+\", \"([^\"]+)\"");

	static JsonObject lingua(String arquivo) throws IOException {
		try (InputStream in = TitulosDosCompartimentosTest.class.getResourceAsStream("/assets/devilsden_carros/lang/" + arquivo)) {
			assertNotNull(in, "não há o " + arquivo + " do Carros no classpath");
			return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		}
	}

	/** Os títulos escritos no código do pacote loot (todo new Compartimento), na ordem. */
	static List<String> titulosDoCodigo() throws IOException {
		List<String> titulos = new ArrayList<>();
		List<Path> arquivos;
		try (Stream<Path> s = Files.list(LOOT)) {
			arquivos = s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
		}
		for (Path p : arquivos) {
			Matcher m = TITULO.matcher(Files.readString(p, StandardCharsets.UTF_8));
			while (m.find()) {
				if (!titulos.contains(m.group(1))) {
					titulos.add(m.group(1));
				}
			}
		}
		return titulos;
	}

	@Test
	void todaChaveExisteNasDuasLinguas() throws IOException {
		JsonObject pt = lingua("pt_br.json");
		JsonObject en = lingua("en_us.json");
		List<String> titulos = titulosDoCodigo();
		Map<String, String> chaves = new LinkedHashMap<>();
		for (String t : titulos) {
			String k = Compartimento.chaveDoTitulo(t);
			String outro = chaves.put(k, t);
			assertTrue(outro == null, "dois títulos com a mesma chave " + k + ": '" + outro + "' e '" + t + "'");
			assertTrue(pt.has(k), "o pt_br.json não tem " + k + " ('" + t + "')");
			assertTrue(en.has(k), "o en_us.json não tem " + k + " ('" + t + "')");
			assertEquals(t, pt.get(k).getAsString(), "o pt_br.json diz outro título em " + k);
			assertFalse(en.get(k).getAsString().isBlank(), "o en_us.json com o título vazio em " + k);
		}
		// nenhuma chave de compartimento sobra nos arquivos (a que sobra é um título que o código já não usa)
		for (JsonObject l : List.of(pt, en)) {
			for (String k : l.keySet()) {
				if (k.startsWith(Compartimento.PREFIXO_DA_CHAVE)) {
					assertTrue(chaves.containsKey(k), "a chave " + k + " sobra no arquivo de língua");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d títulos de compartimento, cada um nas duas línguas: %s%n", chaves.size(), chaves.keySet());
		assertTrue(chaves.size() >= 27, "poucos títulos achados no código (o caminho mudou?): " + chaves.size());
	}

	@Test
	void todoCompartimentoDoJogoTemOTituloDoCodigo() throws IOException {
		// os compartimentos que o jogo pode abrir (todo tipo, sem acessório, com todos e com cada um), contra os títulos achados no código
		TreeSet<String> doCodigo = new TreeSet<>(titulosDoCodigo());
		TreeSet<String> doJogo = new TreeSet<>();
		for (TipoDeCarro t : TipoDeCarro.values()) {
			List<Integer> extras = new ArrayList<>(List.of(0, -1));
			for (int i = 0; i < t.quantosExtras(); i++) {
				extras.add(1 << i);
			}
			for (int e : extras) {
				for (Compartimento k : CompartimentosDoVeiculo.de(t, e)) {
					doJogo.add(k.titulo());
					assertTrue(k.chave().startsWith(Compartimento.PREFIXO_DA_CHAVE) && k.chave().matches("[a-z0-9_.]+"), "a chave " + k.chave());
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d títulos alcançados pelos tipos e acessórios; %d no código%n", doJogo.size(), doCodigo.size());
		assertTrue(doCodigo.containsAll(doJogo), "título fora do código: " + doJogo);
	}

	@Test
	void nenhumaMensagemFixaNoPacoteDoLoot() throws IOException {
		try (Stream<Path> s = Files.list(LOOT)) {
			for (Path p : s.filter(x -> x.toString().endsWith(".java")).sorted().toList()) {
				String codigo = Files.readString(p, StandardCharsets.UTF_8);
				assertFalse(codigo.contains("Component.literal("), p.getFileName() + " tem um Component.literal: a mensagem ao jogador vai pela chave");
			}
		}
		assertTrue(Files.readString(LOOT.resolve("AbrirVeiculo.java"), StandardCharsets.UTF_8).contains("Component.translatable(k.chave())"),
				"a tela abre com o título traduzido");
	}

	@Test
	void aChaveDoTitulo() {
		assertEquals("devilsden_carros.compartimento.porta_malas", Compartimento.chaveDoTitulo("Porta-malas"));
		assertEquals("devilsden_carros.compartimento.cacamba", Compartimento.chaveDoTitulo("Caçamba"));
		assertEquals("devilsden_carros.compartimento.bau_de_entrega", Compartimento.chaveDoTitulo("Baú de entrega"));
		assertEquals("devilsden_carros.compartimento.conteiner", Compartimento.chaveDoTitulo("Contêiner"));
	}
}
