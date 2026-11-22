package com.devilsden.graficos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * A SUGESTÃO PELA PLACA (a G3, 21/11/2026): a integrada o Baixo, a dedicada o Alto, a de software o Mínimo, na dúvida o Baixo. O 1º caso é o
 * MEDIDO: a Radeon 680M da máquina do dono diz "AMD Radeon(TM) Graphics" (o latest.log das rodadas da G0, 20/11/2026).
 */
class SugestaoDaPlacaTest {
	private static void caso(String renderer, String vendor, SugestaoDaPlaca.Tipo tipo, Degrau degrau) {
		assertEquals(tipo, SugestaoDaPlaca.tipo(renderer, vendor), renderer);
		assertEquals(degrau, SugestaoDaPlaca.sugestao(renderer, vendor), renderer);
	}

	@Test
	void aPlacaDoDonoMedida() {
		caso("AMD Radeon(TM) Graphics", "ATI Technologies Inc.", SugestaoDaPlaca.Tipo.INTEGRADA, Degrau.BAIXO);
	}

	@Test
	void asIntegradas() {
		caso("AMD Radeon(TM) 780M Graphics", "ATI Technologies Inc.", SugestaoDaPlaca.Tipo.INTEGRADA, Degrau.BAIXO);
		caso("AMD Radeon(TM) Vega 8 Graphics", "ATI Technologies Inc.", SugestaoDaPlaca.Tipo.INTEGRADA, Degrau.BAIXO);
		caso("AMD Radeon R7 Graphics", "ATI Technologies Inc.", SugestaoDaPlaca.Tipo.INTEGRADA, Degrau.BAIXO);
		caso("Intel(R) UHD Graphics 620", "Intel", SugestaoDaPlaca.Tipo.INTEGRADA, Degrau.BAIXO);
		caso("Intel(R) Iris(R) Xe Graphics", "Intel", SugestaoDaPlaca.Tipo.INTEGRADA, Degrau.BAIXO);
		caso("Intel(R) Arc(TM) Graphics", "Intel", SugestaoDaPlaca.Tipo.INTEGRADA, Degrau.BAIXO);
		caso("Apple M1", "Apple", SugestaoDaPlaca.Tipo.INTEGRADA, Degrau.BAIXO);
	}

	@Test
	void asDedicadas() {
		caso("NVIDIA GeForce RTX 3060/PCIe/SSE2", "NVIDIA Corporation", SugestaoDaPlaca.Tipo.DEDICADA, Degrau.ALTO);
		caso("NVIDIA GeForce MX450/PCIe/SSE2", "NVIDIA Corporation", SugestaoDaPlaca.Tipo.DEDICADA, Degrau.ALTO);
		caso("AMD Radeon RX 6600", "ATI Technologies Inc.", SugestaoDaPlaca.Tipo.DEDICADA, Degrau.ALTO);
		caso("AMD Radeon RX 6800M", "ATI Technologies Inc.", SugestaoDaPlaca.Tipo.DEDICADA, Degrau.ALTO);
		caso("Radeon RX 580 Series", "ATI Technologies Inc.", SugestaoDaPlaca.Tipo.DEDICADA, Degrau.ALTO);
		caso("AMD Radeon Pro W6600", "ATI Technologies Inc.", SugestaoDaPlaca.Tipo.DEDICADA, Degrau.ALTO);
		caso("AMD Radeon R9 290", "ATI Technologies Inc.", SugestaoDaPlaca.Tipo.DEDICADA, Degrau.ALTO);
		caso("Intel(R) Arc(TM) A770 Graphics", "Intel", SugestaoDaPlaca.Tipo.DEDICADA, Degrau.ALTO);
	}

	@Test
	void aDeSoftwareEADesconhecida() {
		caso("llvmpipe (LLVM 15.0.7, 256 bits)", "Mesa", SugestaoDaPlaca.Tipo.SOFTWARE, Degrau.MINIMO);
		caso("GDI Generic", "Microsoft Corporation", SugestaoDaPlaca.Tipo.SOFTWARE, Degrau.MINIMO);
		caso("", "", SugestaoDaPlaca.Tipo.DESCONHECIDA, Degrau.BAIXO);
		caso(null, null, SugestaoDaPlaca.Tipo.DESCONHECIDA, Degrau.BAIXO);
		caso("Placa Misteriosa 9000", "Fulano", SugestaoDaPlaca.Tipo.DESCONHECIDA, Degrau.BAIXO);
	}
}
