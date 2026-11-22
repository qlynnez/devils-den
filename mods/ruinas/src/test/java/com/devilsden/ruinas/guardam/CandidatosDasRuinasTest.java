package com.devilsden.ruinas.guardam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.guardam.CandidatosDasRuinas.Candidato;
import com.devilsden.ruinas.guardam.CandidatosDasRuinas.Forma;
import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * AS RUÍNAS GUARDAM (a frente L3 da Alpha, 20/11/2026), sem o jogo: os 23 candidatos da lista (lista-l3.md), cada um com a decisão e a razão;
 * as formas que guardam com a tabela que existe, a chance entre 0 e 1 e as propriedades e os valores que o bloco tem de verdade (o
 * blockstate do bloco); a tag dos vasculháveis é a lista dos que guardam; a tabela da lista bate com a classe. O clique no jogo é o
 * GameTestsL3 (o trem) e a rodada alpha-l3.
 */
class CandidatosDasRuinasTest {
	/** Os ~23 do levantamento (levantamento-loot.md 2.4; o pedido da L3, a seção 3). */
	private static final List<String> OS_23 = List.of("conteiner", "caixa_militar", "cunhetes_vazios", "equipamento_de_soldado", "galoes",
			"gavetas_do_cofre", "porta_do_cofre", "caixa_eletronico", "porta_objetos", "gaiola_de_botijoes", "lixeira_suspensa", "lixeira_de_grade",
			"lixeira_com_tampa", "cacamba_de_lixo", "cacamba_de_entulho", "tambor", "contentor_ibc", "bombona", "latao_de_leite", "banca_de_jornal",
			"banca_da_feira", "maquina_de_bilhetes", "guiche");
	private static final Path RECURSOS = Path.of("src/main/resources");
	private static final Path TAG = RECURSOS.resolve("data/devilsden_ruinas/tags/blocks/vasculhaveis.json");
	private static final Path ESTADOS = RECURSOS.resolve("assets/devilsden_ruinas/blockstates");
	private static final Path LISTA = Path.of("../../docs/design/estudos/alpha-jogavel/lista-l3.md");
	private static final Path LINGUAS = RECURSOS.resolve("assets/devilsden_ruinas/lang");

	@Test
	void todoCandidatoTemADecisaoEARazao() {
		Set<String> ids = new LinkedHashSet<>();
		for (Candidato c : CandidatosDasRuinas.TODOS) {
			assertTrue(ids.add(c.id()), "o candidato repetido: " + c.id());
			assertNotNull(c.razao());
			assertTrue(c.razao().strip().length() >= 20, c.id() + ": a razão vazia ou curta demais");
			if (c.guarda()) {
				assertFalse(c.formas().isEmpty(), c.id() + " guarda sem nenhuma forma");
			} else {
				assertTrue(c.formas().isEmpty(), c.id() + " não guarda e tem forma");
			}
		}
		assertEquals(new TreeSet<>(OS_23), new TreeSet<>(ids), "os 23 do levantamento");
		assertEquals(OS_23, List.copyOf(ids), "na ordem da lista");
		System.out.printf(Locale.ROOT, "[medida] %d candidatos: %d guardam, %d não%n", ids.size(), CandidatosDasRuinas.queGuardam().size(),
				ids.size() - CandidatosDasRuinas.queGuardam().size());
	}

	@Test
	void cadaFormaTemATabelaEAChance() {
		Map<String, Integer> todas = new HashMap<>();
		TabelasDoLoot.todas().forEach((id, menor) -> todas.put(id.toString(), menor));
		for (Candidato c : CandidatosDasRuinas.queGuardam()) {
			for (Forma f : c.formas()) {
				String t = f.tabela().toString();
				assertTrue(todas.containsKey(t), c.id() + ": a tabela " + t + " não é da TabelasDoLoot");
				assertTrue(todas.get(t) == TabelasDoLoot.MENOR_DO_VASCULHAR || f.tabela().equals(TabelasDoLoot.CARGA),
						c.id() + ": a tabela " + t + " não é do vasculhar (o menor 3) nem a carga");
				assertTrue(f.chance() > 0.0 && f.chance() <= 1.0, c.id() + ": a chance " + f.chance());
				if (f.propriedade() != null) {
					assertFalse(f.valores().isEmpty(), c.id() + ": a propriedade " + f.propriedade() + " sem valor");
				}
				if (f.aberta() != null) {
					assertNotNull(f.propriedade(), c.id() + ": a forma aberta sem a propriedade");
					assertFalse(f.valores().contains(f.aberta()), c.id() + ": a forma aberta também guarda (soltaria de novo)");
				}
			}
		}
	}

	/** As propriedades e os valores de cada forma existem no bloco de verdade: o blockstate (as variantes "prop=valor,...") do bloco. */
	@Test
	void asFormasExistemNoBlocoDeVerdade() throws IOException {
		for (Candidato c : CandidatosDasRuinas.queGuardam()) {
			Map<String, Set<String>> props = propriedades(c.id());
			for (Forma f : c.formas()) {
				if (f.propriedade() == null) {
					continue;
				}
				Set<String> valores = props.get(f.propriedade());
				assertNotNull(valores, c.id() + " não tem a propriedade " + f.propriedade() + " (tem " + props.keySet() + ")");
				for (String v : f.valores()) {
					assertTrue(valores.contains(v), c.id() + ": " + f.propriedade() + "=" + v + " não existe (" + valores + ")");
				}
				if (f.aberta() != null) {
					assertTrue(valores.contains(f.aberta()), c.id() + ": a aberta " + f.propriedade() + "=" + f.aberta() + " não existe");
				}
			}
			Map<String, Set<String>> exigidas = switch (c.grupo()) {
				case PORTA_DO_CONTEINER -> Map.of("facing", Set.of("north"), "parte", Set.of("porta", "aberta", "lado"));
				case GRADE_3X2 -> Map.of("facing", Set.of("north"), "parte", Set.of("0", "1", "2", "3", "4", "5"));
				case DUAS_ALTURAS -> Map.of("cima", Set.of("true", "false"));
				case UM -> Map.of();
			};
			exigidas.forEach((p, vs) -> {
				assertNotNull(props.get(p), c.id() + ": o grupo " + c.grupo() + " pede a propriedade " + p);
				assertTrue(props.get(p).containsAll(vs), c.id() + ": o grupo " + c.grupo() + " pede " + p + " em " + vs);
			});
		}
	}

	@Test
	void aTagEhAListaDosQueGuardam() throws IOException {
		JsonObject tag = JsonParser.parseString(Files.readString(TAG, StandardCharsets.UTF_8)).getAsJsonObject();
		assertFalse(tag.get("replace").getAsBoolean(), "a tag não substitui a de outro mod (a decoração e o Carros põem as deles)");
		Set<String> naTag = new TreeSet<>();
		for (JsonElement e : tag.getAsJsonArray("values")) {
			assertTrue(naTag.add(e.getAsString()), "repetido na tag: " + e);
		}
		Set<String> queGuardam = new TreeSet<>();
		CandidatosDasRuinas.queGuardam().forEach(c -> queGuardam.add("devilsden_ruinas:" + c.id()));
		assertEquals(queGuardam, naTag, "a tag devilsden_ruinas:vasculhaveis (o censo da L0 a conta) é a lista dos que guardam");
	}

	/** A tabela da seção 2 da lista-l3.md: cada um dos 23 numa linha, com a decisão da classe ("**guarda**" ou "**não guarda"). */
	@Test
	void aListaBateComAClasse() throws IOException {
		String lista = Files.readString(LISTA, StandardCharsets.UTF_8);
		Pattern linha = Pattern.compile("^\\| (\\d+) \\| `([a-z_]+)` \\|.*?\\| \\*\\*(guarda|não guarda)", Pattern.MULTILINE);
		Matcher m = linha.matcher(lista);
		Map<String, Boolean> naLista = new HashMap<>();
		while (m.find()) {
			assertTrue(naLista.put(m.group(2), m.group(3).equals("guarda")) == null, "repetido na lista: " + m.group(2));
		}
		for (Candidato c : CandidatosDasRuinas.TODOS) {
			assertTrue(naLista.containsKey(c.id()), c.id() + " fora da tabela da lista-l3.md");
			assertEquals(c.guarda(), naLista.get(c.id()), c.id() + ": a decisão da lista e a da classe");
		}
		assertEquals(CandidatosDasRuinas.TODOS.size(), naLista.size(), "a lista e a classe têm os mesmos");
	}

	/**
	 * As mensagens ao jogador (a revisão independente de 21/11/2026: nada fixo em português): as chaves que o clique usa existem nas duas
	 * línguas das Ruínas, com o texto não vazio (as chaves e os textos são da L0, a decisão do integrador).
	 */
	@Test
	void asMensagensTemAChaveNasDuasLinguas() throws IOException {
		for (String lingua : List.of("en_us.json", "pt_br.json")) {
			JsonObject textos = JsonParser.parseString(Files.readString(LINGUAS.resolve(lingua), StandardCharsets.UTF_8)).getAsJsonObject();
			for (String chave : List.of(RuinasQueGuardam.MENSAGEM_NADA, RuinasQueGuardam.MENSAGEM_JA_REVIRADO)) {
				assertTrue(textos.has(chave), "a chave " + chave + " falta no " + lingua);
				assertFalse(textos.get(chave).getAsString().isBlank(), "a chave " + chave + " vazia no " + lingua);
			}
		}
	}

	/** As propriedades do bloco pelas variantes do blockstate: {propriedade: os valores}. */
	private static Map<String, Set<String>> propriedades(String id) throws IOException {
		JsonObject estados = JsonParser.parseString(Files.readString(ESTADOS.resolve(id + ".json"), StandardCharsets.UTF_8)).getAsJsonObject();
		assertTrue(estados.has("variants"), id + ": o blockstate sem as variantes");
		Map<String, Set<String>> props = new HashMap<>();
		for (String chave : estados.getAsJsonObject("variants").keySet()) {
			if (chave.isEmpty()) {
				continue;
			}
			for (String par : chave.split(",")) {
				String[] pv = par.split("=");
				props.computeIfAbsent(pv[0], k -> new HashSet<>()).add(pv[1]);
			}
		}
		return props;
	}
}
