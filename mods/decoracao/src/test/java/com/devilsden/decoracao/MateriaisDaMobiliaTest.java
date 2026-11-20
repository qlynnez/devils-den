package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.devilsden.nucleo.som.Material;

/**
 * O MATERIAL DE CADA MÓVEL (a R-A2 da Alpha, 19/11/2026): o gancho começa com o comportamento de hoje. Todo móvel, em toda variante, tem o
 * material da regra de antes (a madeira é MADEIRA, o resto METAL_AGUDO), e o SonsDosMateriais de hoje dá a eles o WOOD e o METAL de antes: o
 * mesmo som em cada bloco. ⚑ Quando a S0 gerar a tabela, ela troca este teste pelo dela (a tabela gerada é a nova verdade).
 */
class MateriaisDaMobiliaTest {
	@Test
	void hojeOMaterialEODeAntesEmTodaVariante() {
		int madeira = 0;
		int metal = 0;
		for (Mobilia m : Mobilia.values()) {
			Material deAntes = m.madeira() ? Material.MADEIRA : Material.METAL_AGUDO;
			assertEquals(deAntes, MateriaisDaMobilia.deHoje(m), m.toString());
			assertEquals(deAntes, MateriaisDaMobilia.material(m), m + ": o material do móvel (a variante 0)");
			// toda variante que o estado pode ter (de 0 ao MAXIMO), e as de fora (o -1 e além do MAXIMO) caem no do móvel
			for (int v = -1; v <= com.devilsden.decoracao.bloco.BlocoMovelComVariante.MAXIMO + 1; v++) {
				assertEquals(deAntes, MateriaisDaMobilia.material(m, v), m + ": o material da variante " + v);
			}
			if (deAntes == Material.MADEIRA) {
				madeira++;
			} else {
				metal++;
			}
		}
		assertEquals(Mobilia.values().length, madeira + metal);
		System.out.println("[MateriaisDaMobiliaTest] " + Mobilia.values().length + " móveis: " + madeira + " de MADEIRA (o WOOD) e " + metal
				+ " de METAL_AGUDO (o METAL)");
	}
}
