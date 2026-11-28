package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * O TESTE DO ALCANCE (a regra 13 do plano da rota nova, seção 3.0, "Os tipos novos do Carros"; era da R0 e veio com a F6, a dona do enum,
 * 28/11/2026). O ALCANCE_DA_RUA sai do enum (a meia diagonal do maior tipo da rua, mais 1: TipoDeCarro.alcanceDoEnum) e é a margem da Frota e do
 * Estacionar: um tipo da rua mais comprido que o ônibus a mudaria e, com ela, a janela de todo chunk. A Mistura lê os pesos pela ordem do enum
 * numa tabela só dos tipos da rua: um tipo da rua novo no fim do enum, sem a linha dele, estoura em todo sorteio. Daí a trava:
 * <ul>
 * <li>o ALCANCE_DA_RUA fica em 7 (o ônibus) e o ALCANCE em 11 (a locomotiva);</li>
 * <li>a Mistura lê o peso de todo tipo, em todo lugar, sem estourar (o tipo que ela sorteia tem a linha dele);</li>
 * <li>os tipos compridos do articulado (as caixas da frente, de trás e do meio) ficam fora das categorias da rua (MAQUINA), e cabem no alcance
 * da rua (o noChunk do Articulados põe as caixas pela margem dele).</li>
 * </ul>
 * O MilitaresTest já conferia os dois números (desde o M4A4); este teste é o da regra, com o porquê.
 */
class AlcanceDoEnumTest {
	@Test
	void oAlcanceDaRuaEODoEnumNaoMudam() {
		assertEquals(7, TipoDeCarro.ALCANCE_DA_RUA, "o alcance da rua mudou: um tipo da rua mais comprido que o ônibus (a regra 13 do plano da rota nova)");
		assertEquals(11, TipoDeCarro.ALCANCE, "o alcance do enum mudou: um tipo mais comprido que a locomotiva");
	}

	@Test
	void aMisturaLeOPesoDeTodoTipoSemEstourar() {
		for (Mistura.Lugar l : Mistura.Lugar.values()) {
			int total = 0;
			for (TipoDeCarro t : TipoDeCarro.values()) {
				int p = Mistura.peso(t, l);
				assertTrue(p >= 0, t + " em " + l + ": o peso negativo");
				assertTrue(t.categoria.daRua() || p == 0, t + " em " + l + ": fora da rua com peso");
				total += p;
			}
			assertEquals(1000, total, l + ": os pesos não somam 1000");
			// os sorteios de ponta a ponta (o u de 0 a quase 1) dão só os tipos da rua
			for (int i = 0; i <= 1000; i++) {
				assertTrue(Mistura.sortear(l, i / 1000.0 * 0.999999).categoria.daRua(), l + ": o sorteio deu um tipo fora da rua");
			}
		}
	}

	@Test
	void osTiposDoArticuladoFicamForaDaRuaECabemNoAlcanceDela() {
		for (TipoDeCarro t : List.of(TipoDeCarro.ONIBUS_ARTICULADO, TipoDeCarro.ONIBUS_ARTICULADO_TRAS, TipoDeCarro.ONIBUS_ARTICULADO_MEIO)) {
			assertEquals(TipoDeCarro.Categoria.MAQUINA, t.categoria, t + ": a categoria");
			assertFalse(t.categoria.daRua(), t + ": na Mistura");
			double meiaDiagonal = Math.hypot(t.comprimento / 32.0, t.largura / 32.0);
			assertTrue(meiaDiagonal < TipoDeCarro.ALCANCE_DA_RUA - 1, t + ": a meia diagonal " + meiaDiagonal + " fora do alcance da rua");
		}
		// a margem do perto do articulado cobre o meio de caixa mais longe do meio do ônibus (o de 3 partes: ~13 blocos), mais o alcance
		assertTrue(Articulados.MARGEM_DO_PERTO >= TipoDeCarro.ALCANCE_DA_RUA + 13, "a margem do Articulados.perto não cobre o de 3 partes");
	}
}
