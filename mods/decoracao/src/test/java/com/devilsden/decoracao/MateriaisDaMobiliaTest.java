package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.bloco.BlocoMovelComVariante;
import com.devilsden.nucleo.som.Material;

/**
 * O MATERIAL DE CADA MÓVEL (a S0, o pacote 2, 20/11/2026; o teste da R-A2 trocado pelo da tabela, como o contrato pedia): o
 * MateriaisDaMobilia dá, em cada móvel e em cada variante desenhada, o material da tabela gerada (lab/materiais_da_decoracao.tsv, a estimativa
 * do pacote 1 com os ajustes do agente e o padrão das dúvidas do dono). Nenhum móvel fica no METAL_AGUDO (o METAL de antes); a variante de
 * fora (a -1, a além do fim) cai no material do móvel (o mais comum das variantes). A regra de antes (o deHoje) segue só para o móvel novo
 * fora da tabela. O som de cada material (o SoundType) não se testa aqui: o teste de lógica pura não carrega o jogo.
 */
class MateriaisDaMobiliaTest {
	private static final Path TSV = Path.of("../../lab/materiais_da_decoracao.tsv");

	/** As linhas da decoração na tabela: o enum e o material de cada variante, na ordem. */
	private static Map<Mobilia, List<Material>> tabela() throws IOException {
		Map<Mobilia, List<Material>> saida = new LinkedHashMap<>();
		List<String> linhas = Files.readAllLines(TSV, StandardCharsets.UTF_8);
		List<String> colunas = List.of(linhas.get(1).split("\t"));
		int mod = colunas.indexOf("mod");
		int java = colunas.indexOf("java");
		int variante = colunas.indexOf("variante");
		int material = colunas.indexOf("material");
		for (String linha : linhas.subList(2, linhas.size())) {
			String[] c = linha.split("\t", -1);
			if (!c[mod].equals("decoracao")) {
				continue;
			}
			List<Material> lista = saida.computeIfAbsent(Mobilia.valueOf(c[java]), k -> new ArrayList<>());
			assertEquals(lista.size(), Integer.parseInt(c[variante]), c[java] + ": as variantes na ordem, sem buraco");
			lista.add(Material.valueOf(c[material]));
		}
		return saida;
	}

	/** O material do móvel como o gerador o escolhe: o mais comum; no empate, o da variante 0, senão o que aparece primeiro. */
	private static Material maisComum(List<Material> lista) {
		Map<Material, Integer> conta = new LinkedHashMap<>();
		for (Material m : lista) {
			conta.merge(m, 1, Integer::sum);
		}
		int maior = conta.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		if (conta.get(lista.get(0)) == maior) {
			return lista.get(0);
		}
		return conta.entrySet().stream().filter(e -> e.getValue() == maior).findFirst().orElseThrow().getKey();
	}

	@Test
	void todoMovelTemOMaterialDaTabelaEmTodaVariante() throws IOException {
		Map<Mobilia, List<Material>> tabela = tabela();
		assertEquals(Mobilia.values().length, tabela.size(), "um móvel por linha do enum na tabela (o móvel novo pede rodar o lab)");
		int variantes = 0;
		int mudam = 0;
		Map<Material, Integer> porMaterial = new EnumMap<>(Material.class);
		for (Mobilia m : Mobilia.values()) {
			List<Material> esperado = tabela.get(m);
			assertNotNull(esperado, m + ": fora da tabela");
			assertEquals(Math.max(1, m.variantes()), esperado.size(), m + ": a tabela tem as variantes desenhadas do Mobilia");
			for (int v = 0; v < esperado.size(); v++) {
				Material mat = MateriaisDaMobilia.material(m, v);
				assertEquals(esperado.get(v), mat, m + ": o material da variante " + v);
				assertNotEquals(Material.METAL_AGUDO, mat, m + ": o METAL de antes não volta");
			}
			assertEquals(esperado.get(0), MateriaisDaMobilia.material(m), m + ": o material do móvel é o da variante 0 (o do item)");
			// as variantes de fora (o -1 e além do MAXIMO) caem no material do móvel: o mais comum (no empate, o da 0)
			Material doMovel = maisComum(esperado);
			assertEquals(doMovel, MateriaisDaMobilia.material(m, -1), m + ": a variante -1");
			assertEquals(doMovel, MateriaisDaMobilia.material(m, BlocoMovelComVariante.MAXIMO + 1), m + ": a variante além do MAXIMO");
			// a regra de antes segue para o móvel fora da tabela
			assertEquals(m.madeira() ? Material.MADEIRA : Material.METAL_AGUDO, MateriaisDaMobilia.deHoje(m), m + ": a regra de antes");
			variantes += esperado.size();
			if (esperado.stream().distinct().count() > 1) {
				mudam++;
			}
			porMaterial.merge(esperado.get(0), 1, Integer::sum);
		}
		// todo material do núcleo (menos o METAL_AGUDO) tem ao menos um móvel na tabela inteira (um zero na medida é defeito)
		for (Material mat : Material.values()) {
			boolean tem = tabela.values().stream().anyMatch(l -> l.contains(mat));
			assertTrue(mat == Material.METAL_AGUDO ? !tem : tem, "o material " + mat + (tem ? " na tabela" : " sem móvel"));
		}
		System.out.println("[MateriaisDaMobiliaTest] " + tabela.size() + " móveis, " + variantes + " variantes, " + mudam
				+ " mudam de material com a variante; pela variante 0: " + porMaterial);
	}
}
