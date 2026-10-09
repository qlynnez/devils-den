package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * O loot do M3d (pedido do dono de 04/10/2026: "baús com itens comuns do jogo por tipo de prédio"): os
 * guardados ficam em lugar de guardar (no piso, debaixo de um teto, encostados numa parede), variam de
 * prédio para prédio, e as tabelas não trazem minério, diamante, esmeralda nem ouro em barra.
 */
class LootTest {
	private static final Path TABELAS = Path.of("src/main/resources/data/devilsden_ruinas/loot_tables/chests");
	private static final List<String> PROIBIDOS = List.of("diamond", "emerald", "gold_ingot", "netherite", "lapis", "_ore", "raw_",
			"ancient_debris", "redstone", "amethyst", "quartz");

	private static Predio predio(Tipo tipo, int largura, int profundidade, int andares, double estado, Frente frente, long semente) {
		return new Predio(tipo, 100, 200, 100 + largura - 1, 200 + profundidade - 1, andares, 70, Estilo.values()[(int) (semente & 3)],
				frente, estado, semente);
	}

	private static boolean guardado(Peca peca) {
		return peca == Peca.BAU || peca == Peca.BARRIL || peca == Peca.BARRIL_DEITADO;
	}

	@Test
	void osGuardadosFicamEmLugarDeGuardarEVariamPorPredio() {
		SplittableRandom r = new SplittableRandom(31);
		Tipo[] tipos = {Tipo.CASA, Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.TORRE, Tipo.LOJA, Tipo.FARMACIA, Tipo.CONVENIENCIA, Tipo.MERCADO,
				Tipo.HOSPITAL, Tipo.DELEGACIA, Tipo.ESCOLA, Tipo.SHOPPING, Tipo.IGREJA, Tipo.BOMBEIROS, Tipo.GALPAO, Tipo.POSTO, Tipo.ESQUELETO,
				Tipo.MURO};
		Map<Tipo, int[]> porTipo = new TreeMap<>();
		int conferidos = 0;
		for (int i = 0; i < 18 * 40; i++) {
			Tipo tipo = tipos[i % tipos.length];
			int andares = switch (tipo) {
				case CASA -> 1 + r.nextInt(2);
				case SOBRADO -> 2 + r.nextInt(3);
				case EDIFICIO -> 4 + r.nextInt(8);
				case TORRE -> 8 + r.nextInt(12);
				case ESQUELETO -> 2 + r.nextInt(6);
				case MURO -> 0;
				case HOSPITAL -> 4 + r.nextInt(4);
				case ESCOLA, SHOPPING, DELEGACIA, BOMBEIROS -> 1 + r.nextInt(3);
				default -> 1;
			};
			int lado = tipo == Tipo.SHOPPING || tipo == Tipo.ESCOLA || tipo == Tipo.HOSPITAL || tipo == Tipo.MERCADO || tipo == Tipo.GALPAO
					|| tipo == Tipo.TORRE ? 24 + r.nextInt(8) : 12 + r.nextInt(8);
			Predio p = predio(tipo, lado, lado, andares, 0.9, Frente.values()[r.nextInt(4)], r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			int n = 0;
			for (int y = 1; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int x = 0; x < v.largura; x++) {
						Peca peca = v.em(x, y, z);
						if (!guardado(peca)) {
							continue;
						}
						n++;
						conferidos++;
						Peca embaixo = v.em(x, y - 1, z);
						assertTrue(embaixo == Peca.PISO || embaixo == Peca.LAJE || embaixo == Peca.LAJE_VIGA_X || embaixo == Peca.LAJE_VIGA_Z,
								"guardado sem piso embaixo em " + p + ": " + embaixo);
						assertFalse(v.em(x, y + 1, z).solida(), "guardado sem espaço em cima em " + p);
						for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
							assertFalse(guardado(v.em(x + d[0], y, z + d[1])), "dois guardados colados em " + p);
						}
						// a tampa abre para longe da parede: atrás dela (o contrário do rumo) há parede
						int rumo = v.rumo(x, y, z);
						int[][] passo = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
						int[] atras = passo[(rumo + 2) & 3];
						assertTrue(v.em(x + atras[0], y, z + atras[1]).solida(), "guardado de costas para o vazio em " + p);
					}
				}
			}
			int[] conta = porTipo.computeIfAbsent(tipo, k -> new int[] {0, Integer.MAX_VALUE, 0, 0});
			conta[0] += n;
			conta[1] = Math.min(conta[1], n);
			conta[2] = Math.max(conta[2], n);
			conta[3]++;
		}
		StringBuilder medida = new StringBuilder();
		porTipo.forEach((tipo, c) -> medida.append(String.format(java.util.Locale.ROOT, " %s %.1f (%d a %d);", tipo.name().toLowerCase(),
				(double) c[0] / c[3], c[1], c[2])));
		System.out.printf("[medida] guardados por prédio quase inteiro (estado 0,9), a média e de quanto a quanto:%s%n", medida);
		assertTrue(conferidos > 500, "guardados conferidos: " + conferidos);
		// nem todo prédio do mesmo tipo tem o mesmo número; as casas às vezes não têm nenhum
		assertEquals(0, porTipo.get(Tipo.CASA)[1]);
		assertTrue(porTipo.get(Tipo.CASA)[2] >= 1);
		for (Tipo tipo : new Tipo[] {Tipo.EDIFICIO, Tipo.TORRE, Tipo.MERCADO, Tipo.SHOPPING, Tipo.HOSPITAL}) {
			int[] c = porTipo.get(tipo);
			assertTrue(c[2] > c[1], tipo + " sempre com " + c[1]);
			assertTrue((double) c[0] / c[3] >= 1.5, tipo + " com poucos guardados: " + (double) c[0] / c[3]);
		}
	}

	@Test
	void oPredioMaisDestruidoGuardaMenos() {
		int inteiros = 0;
		int destruidos = 0;
		for (long semente = 1; semente <= 80; semente++) {
			inteiros += contar(Arquiteto.projetar(predio(Tipo.EDIFICIO, 16, 16, 10, 0.95, Frente.NORTE, semente * 101), List.of()));
			destruidos += contar(Arquiteto.projetar(predio(Tipo.EDIFICIO, 16, 16, 10, 0.15, Frente.NORTE, semente * 101), List.of()));
		}
		System.out.printf("[medida] 80 edifícios de 10 andares: %d guardados quase inteiros (estado 0,95), %d destruídos (estado 0,15)%n",
				inteiros, destruidos);
		assertTrue(destruidos < inteiros * 0.85, inteiros + " contra " + destruidos);
	}

	private static int contar(Volume v) {
		return v.contar(Peca.BAU) + v.contar(Peca.BARRIL) + v.contar(Peca.BARRIL_DEITADO);
	}

	@Test
	void cadaCategoriaTemATabelaESemMinerio() throws IOException {
		Set<String> categorias = new HashSet<>();
		for (Tipo tipo : Tipo.values()) {
			String c = Arquiteto.categoriaDoLoot(tipo);
			if (c != null) {
				categorias.add(c);
			}
		}
		Set<String> arquivos = new HashSet<>();
		try (var lista = Files.list(TABELAS)) {
			lista.forEach(arquivo -> arquivos.add(arquivo.getFileName().toString().replace(".json", "")));
		}
		assertEquals(categorias, arquivos, "as categorias do Arquiteto e as tabelas geradas (lab/gera_loot.py)");
		Pattern nome = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");
		int itens = 0;
		for (String categoria : arquivos) {
			String json = Files.readString(TABELAS.resolve(categoria + ".json"), StandardCharsets.UTF_8).replace("\r\n", "\n");
			Matcher m = nome.matcher(json);
			while (m.find()) {
				String id = m.group(1);
				itens++;
				assertTrue(id.startsWith("minecraft:"), categoria + ": item que não é do jogo: " + id);
				for (String proibido : PROIBIDOS) {
					assertFalse(id.contains(proibido), categoria + ": " + id);
				}
			}
		}
		System.out.printf("[medida] %d tabelas de loot, %d entradas de itens do jogo%n", arquivos.size(), itens);
	}
}
