package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.GuardaDaMobilia.Guarda;
import com.devilsden.decoracao.GuardaDaMobilia.Jeito;
import com.devilsden.decoracao.GuardaDaMobilia.Papel;

/**
 * A GUARDA DE CADA MÓVEL (a R-A2 da Alpha, 19/11/2026): o gancho começa com o comportamento de hoje. Os 19 guardados de antes (a lista do
 * Mobilia) com a ficha de 27, o resto NADA; nenhum de dois blocos guarda; o Mobilia.guardado() segue o GuardaDaMobilia. ⚑ Quando a L1 mudar a
 * tabela (os novos guardados, o vasculhar, as camas), muda este teste junto: ele é a prova do "hoje".
 */
class GuardaDaMobiliaTest {
	@Test
	void hojeOsDezenoveGuardadosDeAntesComAFichaDeVinteESete() {
		int guardados = 0;
		for (Mobilia m : Mobilia.values()) {
			Guarda g = GuardaDaMobilia.de(m);
			if (m.naListaDosGuardados()) {
				guardados++;
				assertEquals(Jeito.GUARDADO, g.jeito(), m + ": o guardado de antes sem a ficha");
				assertEquals(27, g.lugares(), m + ": os lugares de hoje são 27");
				assertTrue(GuardaDaMobilia.temFicha(m), m.toString());
			} else {
				assertEquals(Jeito.NADA, g.jeito(), m + ": o móvel de antes sem inventário ganhou um jeito");
				assertEquals(0, GuardaDaMobilia.lugares(m), m.toString());
				assertFalse(GuardaDaMobilia.temFicha(m), m.toString());
			}
			// o Mobilia.guardado() (o GuardadosTest e quem mais o lê) segue a tabela, e hoje dá o de antes
			assertEquals(m.naListaDosGuardados(), m.guardado(), m + ": o guardado() e a lista de antes divergem");
		}
		assertEquals(19, guardados, "os guardados de hoje: os 14 da 3ª leva e os 5 das frentes (2S, 3D, 4A, 4S, 4D)");
	}

	/** Hoje nenhum móvel de dois blocos guarda: o registro escolhe as mesmas classes de antes (o duplo vinha antes do guardado). */
	@Test
	void nenhumDeDoisBlocosGuardaHoje() {
		for (Mobilia m : Mobilia.values()) {
			assertFalse(m.duplo() && GuardaDaMobilia.temFicha(m), m + ": de dois blocos e guardado (o registro escolheria outra classe)");
		}
	}

	/** O papel dos 19 é o da pesquisa do loot (§4.6, PROPOSTA); o NADA fica com o GERAL. */
	@Test
	void oPapelDosGuardadosEODaPesquisaDoLoot() {
		Map<Mobilia, Papel> esperado = new EnumMap<>(Mobilia.class);
		for (Mobilia m : new Mobilia[] {Mobilia.GELADEIRA, Mobilia.ARMARIO_DE_COZINHA, Mobilia.GELADEIRA_DE_BEBIDAS}) {
			esperado.put(m, Papel.COMIDA);
		}
		for (Mobilia m : new Mobilia[] {Mobilia.GUARDA_ROUPA, Mobilia.ARMARIO_DE_ACO, Mobilia.ARMARIO_DE_BOMBEIRO, Mobilia.BAU_DE_PE_DE_CAMA,
				Mobilia.GUARDA_VOLUMES}) {
			esperado.put(m, Papel.ROUPA);
		}
		for (Mobilia m : new Mobilia[] {Mobilia.ARMARIO_DE_ARMAS, Mobilia.COFRE_ARROMBADO}) {
			esperado.put(m, Papel.ARMA);
		}
		for (Mobilia m : new Mobilia[] {Mobilia.GAVETEIRO, Mobilia.CRIADO_MUDO, Mobilia.ARQUIVO_DE_ACO, Mobilia.BAU_DE_BRINQUEDOS,
				Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.TAMBOR}) {
			esperado.put(m, Papel.GERAL);
		}
		for (Mobilia m : new Mobilia[] {Mobilia.ARMARIO_DE_REMEDIOS, Mobilia.CARRINHO_DE_EMERGENCIA, Mobilia.GELADEIRA_DE_VACINAS}) {
			esperado.put(m, Papel.REMEDIO);
		}
		assertEquals(19, esperado.size(), "a tabela da pesquisa tem os 19");
		for (Mobilia m : Mobilia.values()) {
			if (esperado.containsKey(m)) {
				assertTrue(GuardaDaMobilia.temFicha(m), m + ": o papel da pesquisa num móvel que não guarda");
			}
			assertEquals(esperado.getOrDefault(m, Papel.GERAL), GuardaDaMobilia.papel(m), m + ": o papel");
		}
	}

	/** A guarda recusa os lugares errados: o GUARDADO de 1 a 54, os outros 0. */
	@Test
	void aGuardaRecusaOsLugaresErrados() {
		assertThrows(IllegalArgumentException.class, () -> new Guarda(Jeito.GUARDADO, 0, Papel.GERAL));
		assertThrows(IllegalArgumentException.class, () -> new Guarda(Jeito.GUARDADO, 55, Papel.GERAL));
		assertThrows(IllegalArgumentException.class, () -> new Guarda(Jeito.NADA, 27, Papel.GERAL));
		assertThrows(IllegalArgumentException.class, () -> new Guarda(Jeito.VASCULHAR, 9, Papel.COMIDA));
		assertThrows(NullPointerException.class, () -> new Guarda(null, 0, Papel.GERAL));
		assertTrue(new Guarda(Jeito.GUARDADO, 5, Papel.COMIDA).temFicha());
		assertFalse(new Guarda(Jeito.CAMA, 0, Papel.GERAL).temFicha());
		assertFalse(new Guarda(Jeito.VASCULHAR, 0, Papel.GERAL).temFicha());
	}
}
