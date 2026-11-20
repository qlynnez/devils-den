package com.devilsden.carros.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * OS MIÚDOS DO CARROS QUE GUARDAM (a L2 da Alpha jogável, o pacote 2, 20/11/2026; a lista-l2.md, a seção 3): conta pura. Todo BlocoMiudo
 * do BlocosCarros está numa das duas listas (guarda ou fora; nenhum esquecido); a tabela é uma do vasculhar da TabelasDoLoot (até 3 pilhas,
 * o que o Vasculhar solta); a chance de 25 a 45%; a forma fechada (a 0) guarda, e a forma que ele vira depois de vasculhado é uma das
 * vazias pelo desenho (o 2º clique dá "Já foi revirado." pela forma, sem o anexo); a tag vasculhaveis do Carros tem os que guardam.
 */
class MiudosQueGuardamTest {
	static final Path FONTE = Path.of("src/main/java/com/devilsden/carros/BlocosCarros.java");
	static final Path TAG = Path.of("src/main/resources/data/devilsden_ruinas/tags/blocks/vasculhaveis.json");

	/** Os nomes dos BlocoMiudo do BlocosCarros (lidos do código: o registro precisa do jogo). */
	static List<String> miudosDoCodigo() throws IOException {
		String s = Files.readString(FONTE, StandardCharsets.UTF_8);
		Matcher m = Pattern.compile("BlocoMiudo\\s+\\w+\\s*=\\s*Registry\\.register\\(BuiltInRegistries\\.BLOCK,\\s*DevilsDenCarros\\.id\\(\"([a-z_0-9]+)\"\\)")
				.matcher(s);
		List<String> nomes = new ArrayList<>();
		while (m.find()) {
			nomes.add(m.group(1));
		}
		return nomes;
	}

	@Test
	void nenhumMiudoEsquecido() throws IOException {
		List<String> todos = miudosDoCodigo();
		System.out.printf(Locale.ROOT, "[medida] %d miúdos no BlocosCarros: %d guardam, %d fora%n", todos.size(), MiudosQueGuardam.nomes().size(),
				MiudosQueGuardam.FORA.size());
		assertEquals(20, todos.size(), "os miúdos do Carros (a lista-l2.md conta 20)");
		Set<String> classificados = new HashSet<>(MiudosQueGuardam.nomes());
		classificados.addAll(MiudosQueGuardam.FORA);
		assertEquals(new HashSet<>(todos), classificados, "todo miúdo guarda ou fica fora, com a razão");
		for (String f : MiudosQueGuardam.FORA) {
			assertNull(MiudosQueGuardam.de(f), f + " está nas duas listas");
		}
		assertEquals(12, MiudosQueGuardam.nomes().size());
	}

	@Test
	void asRegras() {
		for (String n : MiudosQueGuardam.nomes()) {
			MiudosQueGuardam.Regra r = MiudosQueGuardam.de(n);
			assertEquals(TabelasDoLoot.MENOR_DO_VASCULHAR, TabelasDoLoot.menor(r.tabela()), n + ": " + r.tabela() + " não é uma tabela do vasculhar");
			assertTrue(r.tabela().getPath().startsWith("vasculhar/"), n);
			assertTrue(r.chance() >= 0.25 && r.chance() <= 0.45, n + ": a chance " + r.chance());
			assertFalse(r.vazia(0), n + ": a forma 0 (a fechada, a de pé) guarda");
			assertTrue(r.formaAberta() == -1 || r.formaAberta() >= 1 && r.formaAberta() <= 2, n + ": a forma aberta " + r.formaAberta());
			if (r.formaAberta() >= 0) {
				assertTrue(r.vazia(r.formaAberta()), n + ": a forma que ele vira depois de vasculhado tem de ser vazia pelo desenho");
			}
		}
		assertEquals(TabelasDoLoot.vasculhar(TabelasDoLoot.Papel.COMIDA), MiudosQueGuardam.de("caixa_de_isopor").tabela());
		assertEquals(TabelasDoLoot.vasculhar(TabelasDoLoot.Papel.ROUPA), MiudosQueGuardam.de("mala").tabela());
		assertEquals(TabelasDoLoot.vasculhar(TabelasDoLoot.Papel.REMEDIO), MiudosQueGuardam.de("bolsa_de_resgate").tabela());
		assertTrue(MiudosQueGuardam.de("bolsa_de_viagem").vazia(1), "a bolsa murcha é vazia");
		assertEquals(-1, MiudosQueGuardam.de("mala_de_bordo").formaAberta(), "a mala de bordo não tem forma aberta: o anexo");
	}

	@Test
	void aTagTemOsQueGuardam() throws IOException {
		JsonObject o = JsonParser.parseString(Files.readString(TAG, StandardCharsets.UTF_8)).getAsJsonObject();
		assertFalse(o.get("replace").getAsBoolean(), "a tag junta com a das outras frentes");
		JsonArray v = o.getAsJsonArray("values");
		List<String> nomes = new ArrayList<>();
		v.forEach(e -> nomes.add(e.getAsString()));
		List<String> esperado = new ArrayList<>();
		for (String n : MiudosQueGuardam.nomes()) {
			esperado.add("devilsden_carros:" + n);
		}
		assertEquals(esperado, nomes);
	}
}
