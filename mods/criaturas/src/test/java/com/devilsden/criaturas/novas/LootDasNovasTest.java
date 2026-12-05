package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * O DROP DAS CRIATURAS NOVAS (04/12/2026; a especificação 08, seção 1, com a correção B10 da crítica): as 3 tabelas existem
 * ({@code data/devilsden_criaturas/loot_tables/entities/<id>.json}), nenhuma tem obsidiana (só dos bosses) nem a membrana de phantom (o nome
 * de um mob que não existe no mundo do jogo).
 */
class LootDasNovasTest {
	@Test
	void semObsidianaNemMembrana() throws IOException {
		// os ids do RegistroDasNovas (escritos aqui: a classe do registro constrói os tipos, e o teste roda sem o Bootstrap do jogo)
		for (String id : List.of("dragao_deformado", "gargula", "anjo_adormecido")) {
			Path p = Path.of("src/main/resources/data/devilsden_criaturas/loot_tables/entities/" + id + ".json");
			assertTrue(Files.isRegularFile(p), "falta a tabela " + p);
			String t = Files.readString(p, StandardCharsets.UTF_8);
			assertTrue(t.contains("\"minecraft:entity\""), id);
			assertFalse(t.contains("obsidian"), id + ": a obsidiana é só dos bosses");
			assertFalse(t.contains("phantom_membrane"), id + ": a membrana de phantom (a B10)");
		}
	}
}
