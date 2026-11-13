package com.devilsden.ruinas.mineradora;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;

/**
 * A FRENTE 4R NA OFICINA DA MINERADORA (a decoração parte 3, a onda 4, 10/11/2026): a caçamba de escavadeira solta (de boca para cima, para
 * baixo, de lado; com os dentes, com alguns, sem) e os dentes soltos na porta, com o mínimo de cada um; na regra de antes, nada; com a 4R, só
 * as células da caçamba e dos dentes mudam (o vazio de dentro da oficina). Nenhuma checagem é de tempo.
 */
class Mina4RTest {
	@Test
	void aCacambaEOsDentesNaOficina() {
		Map<String, Integer> conta = new TreeMap<>();
		int oficinas = 0;
		for (int k = 0; k < 200; k++) {
			long s = 77000L + k * 104729L;
			double e = 0.3 + (k % 7) * 0.1;
			boolean esp = k % 2 == 0;
			Obra.Pronta antes = RegraDa4R.naRegraDeAntes(() -> DesenhosDaMineradora.oficina(s, e, esp));
			Obra.Pronta depois = DesenhosDaMineradora.oficina(s, e, esp);
			oficinas++;
			boolean cacamba = false;
			boolean dentes = false;
			for (int v = 0; v < depois.lv(); v++) {
				for (int u = 0; u < depois.lu(); u++) {
					for (int y = 0; y < depois.la(); y++) {
						Material a = antes.em(u, y, v);
						Material b = depois.em(u, y, v);
						assertTrue(a != Material.CACAMBA && a != Material.CACAMBA_GASTA && a != Material.CACAMBA_SEM_DENTES && a != Material.DENTES,
								"a 4R na regra de antes");
						if (a != b) {
							assertTrue((a == Material.NADA || a == Material.AR) && (b == Material.CACAMBA || b == Material.CACAMBA_GASTA
									|| b == Material.CACAMBA_SEM_DENTES || b == Material.DENTES), "mudou fora da 4R: " + a + " -> " + b);
						}
						cacamba |= b == Material.CACAMBA || b == Material.CACAMBA_GASTA || b == Material.CACAMBA_SEM_DENTES;
						dentes |= b == Material.DENTES;
						if (b == Material.CACAMBA || b == Material.CACAMBA_GASTA || b == Material.CACAMBA_SEM_DENTES || b == Material.DENTES) {
							short[] col = depois.coluna(u, v);
							for (int i = 0; i + 1 < col.length; i += 2) {
								if (col[i] == y) {
									int extra = Obra.extra(col[i + 1] & 0xFFFF);
									String nome = b == Material.DENTES ? "dentes " + (extra & 3) : b.name() + " forma " + (extra >> 2 & 3);
									conta.merge(nome, 1, Integer::sum);
								}
							}
						}
					}
				}
			}
			conta.merge(cacamba ? "oficina com caçamba" : "oficina sem caçamba", 1, Integer::sum);
			conta.merge(dentes ? "oficina com dentes" : "oficina sem dentes", 1, Integer::sum);
		}
		System.out.println("[4R mina] " + oficinas + " oficinas: " + conta);
		for (String onde : List.of("CACAMBA forma 0", "CACAMBA forma 1", "CACAMBA forma 2", "CACAMBA_GASTA forma 0", "CACAMBA_SEM_DENTES forma 0", "dentes 0",
				"dentes 1", "dentes 2")) {
			assertTrue(conta.getOrDefault(onde, 0) >= 1, "nenhum: " + onde);
		}
		double fracao = conta.getOrDefault("oficina com caçamba", 0) / (double) oficinas;
		assertTrue(fracao > 0.55 && fracao < 0.85, "a caçamba em " + fracao + " das oficinas");
	}
}
