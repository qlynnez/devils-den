package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.criaturas.noite.JanelaDaNoite;
import com.devilsden.terra.NoiteDoNether;

import org.junit.jupiter.api.Test;

/**
 * AS DUAS NOITES NÃO SE SEPARAM (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, 2 e 8.1): a noite dos mobs do Nether (o
 * terra, que não enxerga as criaturas) acaba junto da noite dos pesadelos e começa antes da revelação deles.
 */
class AsDuasNoitesTest {
	@Test
	void asJanelasBatem() {
		assertEquals(JanelaDaNoite.FIM, NoiteDoNether.FIM, "o fim da noite");
		assertEquals(JanelaDaNoite.DIA, NoiteDoNether.DIA);
		assertTrue(NoiteDoNether.PANICO_INICIO <= JanelaDaNoite.REVELACAO_INICIO, "a fuga começa antes de os pesadelos aparecerem");
		assertTrue(NoiteDoNether.PANICO_INICIO + NoiteDoNether.PANICO_RAMPA <= JanelaDaNoite.REVELACAO_INICIO,
				"todos já fogem quando a revelação começa");
		for (long t = 0; t < 24_000; t += 50) {
			if (JanelaDaNoite.podeHaver(t)) {
				assertTrue(NoiteDoNether.noite(t), "pesadelo possível fora da noite do Nether em " + t);
			}
		}
	}
}
