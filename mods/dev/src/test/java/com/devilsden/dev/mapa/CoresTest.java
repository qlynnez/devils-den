package com.devilsden.dev.mapa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CoresTest {
	@Test
	void maisAltoQueONorteNaoEscurece() {
		assertEquals(0x806040, Cores.sombrear(0x806040, 70, 69));
	}

	@Test
	void maisBaixoEscureceMaisQueIgual() {
		int igual = Cores.sombrear(0xFFFFFF, 70, 70);
		int baixo = Cores.sombrear(0xFFFFFF, 69, 70);
		assertTrue((baixo & 0xFF) < (igual & 0xFF));
		assertTrue((igual & 0xFF) < 0xFF);
	}

	@Test
	void nossosBiomasTemCorFixaQualquerQueSejaAOrdem() {
		assertEquals(Cores.deBioma("devilsden_terra:deserto_queimado", 0), Cores.deBioma("devilsden_terra:deserto_queimado", 7));
		assertNotEquals(Cores.deBioma("devilsden_terra:deserto_queimado", 0), Cores.deBioma("devilsden_terra:ermo_de_pedra", 0));
	}

	@Test
	void outrosBiomasSeguidosTemCoresDiferentes() {
		for (int i = 0; i < 19; i++) {
			assertNotEquals(Cores.deBioma("minecraft:x", i), Cores.deBioma("minecraft:y", i + 1));
		}
		assertEquals(0, Cores.deBioma("qualquer:coisa", 3) >>> 24, "sem canal alfa");
	}

	@Test
	void alturaVaiDePretoABranco() {
		assertEquals(0x000000, Cores.deAltura(0, 0, 100));
		assertEquals(0xFFFFFF, Cores.deAltura(100, 0, 100));
		assertEquals(0x808080, Cores.deAltura(5, 5, 5));
	}

	@Test
	void hexComSeisDigitos() {
		assertEquals("#00AB0C", Cores.hex(0x00AB0C));
	}
}
