package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * O LAMPIÃO SÓ NO PIGLIN (o Topo do Nether, etapa 3, 02/12/2026; a especificação, 7.1): nenhum lampião gerado no mundo ("nada gerado aceso"
 * é a regra da GERAÇÃO; o drop do piglin não é geração). Varre os {@code src/main/resources/data} de TODOS os mods: o id do lampião aceso
 * ({@code "devilsden_criaturas:lampiao"}) só pode aparecer no {@code entities/piglin.json} e na tabela do próprio bloco; o apagado, só no
 * {@code piglin.json} (a troca de uma linha, a alternativa da decisão 1) e na tabela dele. Nenhuma estrutura, móvel, carro ou outra tabela
 * os cita.
 */
class LampiaoSoNoPiglinTest {
	private static final Path MODS = Path.of("..");
	private static final String ACESO = "\"devilsden_criaturas:lampiao\"";
	private static final String APAGADO = "\"devilsden_criaturas:lampiao_apagado\"";
	private static final Set<String> PODE_O_ACESO = Set.of("criaturas/src/main/resources/data/minecraft/loot_tables/entities/piglin.json",
			"criaturas/src/main/resources/data/devilsden_criaturas/loot_tables/blocks/lampiao.json",
			// a tag da picareta (o quebrar mais rápido) não põe nada no mundo
			"criaturas/src/main/resources/data/minecraft/tags/blocks/mineable/pickaxe.json");
	private static final Set<String> PODE_O_APAGADO = Set.of("criaturas/src/main/resources/data/minecraft/loot_tables/entities/piglin.json",
			"criaturas/src/main/resources/data/devilsden_criaturas/loot_tables/blocks/lampiao_apagado.json",
			// a tag da picareta (o quebrar mais rápido) não põe nada no mundo
			"criaturas/src/main/resources/data/minecraft/tags/blocks/mineable/pickaxe.json");

	@Test
	void nenhumLampiaoForaDoPiglinEDasTabelasDele() throws IOException {
		List<String> achados = new ArrayList<>();
		int lidos = 0;
		try (Stream<Path> mods = Files.list(MODS)) {
			for (Path mod : mods.toList()) {
				Path dados = mod.resolve("src/main/resources/data");
				if (!Files.isDirectory(dados)) {
					continue;
				}
				try (Stream<Path> arquivos = Files.walk(dados)) {
					for (Path a : arquivos.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".json")).toList()) {
						lidos++;
						String texto = Files.readString(a, StandardCharsets.UTF_8);
						String rel = MODS.relativize(a).toString().replace('\\', '/');
						if (texto.contains(ACESO) && !PODE_O_ACESO.contains(rel)) {
							achados.add("o aceso em " + rel);
						}
						if (texto.contains(APAGADO) && !PODE_O_APAGADO.contains(rel)) {
							achados.add("o apagado em " + rel);
						}
					}
				}
			}
		}
		assertTrue(lidos > 100, "leu só " + lidos + " JSON: a pasta dos mods não é a esperada");
		assertTrue(achados.isEmpty(), "o lampião fora do piglin (nada gerado): " + achados);
		// e o piglin.json cita o lampião (o drop existe)
		String piglin = Files.readString(MODS.resolve("criaturas/src/main/resources/data/minecraft/loot_tables/entities/piglin.json"),
				StandardCharsets.UTF_8);
		assertTrue(piglin.contains(ACESO) || piglin.contains(APAGADO), "o piglin não dropa o lampião");
	}
}
