package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.povoado.Povoados;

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
	}

	/**
	 * A MARGEM DO PERTO PELAS CONSTANTES (a revisão da F6, 28/11/2026; a conta do javadoc do Articulados.MARGEM_DO_PERTO, refeita com os
	 * escorregões): o chunk tem de enxergar todo ônibus cuja variação põe uma caixa na lista dele ou tira dela um carro. Por eixo (a rua da
	 * metrópole segue os eixos):
	 * <ul>
	 * <li>ao longo da rua, a quina mais longe de uma caixa: a de trás solta (a desengatada e a tombada: o pivô de antes a |DO_MEIO - PIVO_NA_FRENTE|
	 * do meio do ônibus, recuado até RECUO_LIMITE no rumo da de trás de antes, que fica até GIRO_MAXIMO da rua, e girada até GIRO_DA_TOMBADA; de
	 * rodas, de nariz no chão e de lado com a queda maior) e as duas do canivete (até CANIVETE_MAXIMO em volta do pivô); o escorregão é de lado;</li>
	 * <li>de lado, a pista em que as caixas ficam (a rua inteira; na avenida, o lado do canteiro do ônibus);</li>
	 * <li>o carro tirado divide uma coluna com a caixa (até √2) e tem o meio a até a meia diagonal do maior tipo da rua.</li>
	 * </ul>
	 * A margem menos o alcance da rua (o chunk põe na lista o carro a até ele) cobre a maior das duas, mais a do carro. Cobre o de 2 partes; o de
	 * 3 partes com carro tirado (a 8.18b) pede a conta dele.
	 */
	@Test
	void aMargemDoPertoCobreACaixaEOCarroTiradoMaisLonge() {
		TipoDeCarro tf = TipoDeCarro.ONIBUS_ARTICULADO;
		TipoDeCarro tt = TipoDeCarro.ONIBUS_ARTICULADO_TRAS;
		int ex = tt.bit("ar") | tt.bit("sanfona_rasgada");
		double pivo = Math.abs(Articulados.DO_MEIO - Articulados.PIVO_NA_FRENTE);
		double queda = Articulados.QUEDA_DA_TOMBADA * 1.15;
		double aoLongo = 0;
		// a de trás solta: o ônibus no meio (0, 0), a rua ao longo de z, a frente para +z (o rumo 0)
		for (double antes = -Articulados.GIRO_MAXIMO; antes <= Articulados.GIRO_MAXIMO + 1e-9; antes += 1) {
			double px = Math.sin(Math.toRadians(antes)) * Articulados.RECUO_LIMITE;
			double pz = -pivo - Math.cos(Math.toRadians(antes)) * Articulados.RECUO_LIMITE;
			for (double g = -Articulados.GIRO_DA_TOMBADA; g <= Articulados.GIRO_DA_TOMBADA + 1e-9; g += 1) {
				float r = (float) (antes + g);
				double rr = Math.toRadians(r);
				Carro c = new Carro(tt, px + Math.sin(rr) * Articulados.PIVO_NA_TRAS, pz - Math.cos(rr) * Articulados.PIVO_NA_TRAS, 0, r, 0, 0,
						Postura.Apoio.CHAO, 0, 0, 0, 0, 0, -1, -1, 0, ex, 0, 1);
				// de rodas e de nariz no chão na rampa de 1/12 (a arfagem do ônibus, até 4,76 graus); de lado, com a arfagem dos degraus (até a
				// ARFAGEM_DA_TOMBADA)
				for (float i : new float[] {-RAMPA, 0, RAMPA}) {
					Carro ci = c.comGiro(c.rumo(), i, 0);
					aoLongo = Math.max(aoLongo, Math.max(quinaMaisLonge(ci), quinaMaisLonge(Articulados.narizNoChao(ci))));
				}
				for (int lado : new int[] {1, -1}) {
					Carro d = Articulados.deLado(c, lado, queda);
					for (double i = -Articulados.ARFAGEM_DA_TOMBADA; i <= Articulados.ARFAGEM_DA_TOMBADA + 1e-9; i += 1) {
						aoLongo = Math.max(aoLongo, quinaMaisLonge(d.comGiro(d.rumo(), (float) i, d.rolagem())));
					}
				}
			}
		}
		// o canivete: as duas caixas em volta do pivô de antes, cada uma até o ângulo maior
		for (double a = -Articulados.CANIVETE_MAXIMO; a <= Articulados.CANIVETE_MAXIMO + 1e-9; a += 1) {
			double ra = Math.toRadians(a);
			Carro f = new Carro(tf, -Math.sin(ra) * Articulados.PIVO_NA_FRENTE, -pivo + Math.cos(ra) * Articulados.PIVO_NA_FRENTE, 0, (float) a, 0, 0,
					Postura.Apoio.CHAO, 0, 0, 0, 0, 0, -1, -1, 0, 0, 0, 1);
			Carro t = new Carro(tt, Math.sin(ra) * Articulados.PIVO_NA_TRAS, -pivo - Math.cos(ra) * Articulados.PIVO_NA_TRAS, 0, (float) a, 0, 0,
					Postura.Apoio.CHAO, 0, 0, 0, 0, 0, -1, -1, 0, ex, 0, 1);
			// a da frente na rampa de 1/12; a de trás pendurada no pivô, com a arfagem até 15 graus (o penduradaNoPivo)
			for (float i : new float[] {-15, -RAMPA, 0, RAMPA, 15}) {
				aoLongo = Math.max(aoLongo, Math.max(quinaMaisLonge(f.comGiro(f.rumo(), Math.max(-RAMPA, Math.min(RAMPA, i)), 0)),
						quinaMaisLonge(t.comGiro(t.rumo(), i, 0))));
			}
		}
		// de lado: a largura da pista das caixas (a da rua inteira; a do lado do canteiro, na avenida)
		double deLado = Math.max(2 * (Povoados.Via.RUA.meiaPista + 0.1), Povoados.Via.AVENIDA.meiaPista - Estrada.CANTEIRO + 0.2);
		// o carro tirado: a coluna em comum e, do meio dele à quina mais longe, por eixo, em qualquer pose da Frota (de rodas, batido na
		// diagonal até 35 graus de rolagem, virado de lado, capotado; a arfagem até 10)
		double carro = 0;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (!t.categoria.daRua()) {
				continue;
			}
			for (float rol : new float[] {0, 20, -20, 35, -35, 90, -90, 180}) {
				for (float inc : new float[] {-10, 0, 10}) {
					for (float r : new float[] {0, 30, 45, 60, 90}) {
						Carro c = new Carro(t, 0, 0, 0, r, inc, rol, Postura.Apoio.CHAO, 0, 0, 0, 0, 0, -1, -1, 0, 0, 0, 1);
						carro = Math.max(carro, quinaPorEixo(c));
					}
				}
			}
		}
		// a coluna em comum: por eixo, 1 bloco
		double precisa = Math.max(aoLongo, deLado) + 1 + carro;
		System.out.printf(java.util.Locale.ROOT, "[medida] a margem do perto pelas constantes, o pior caso parcela por parcela: a quina mais longe ao longo "
				+ "da rua %.2f blocos, a pista de lado %.2f, a coluna em comum 1, o carro tirado %.2f (do meio à quina, por eixo, em qualquer pose); "
				+ "precisa de %.2f mais o alcance da rua (%d): %.2f; a margem %d%n", aoLongo, deLado, carro, precisa, TipoDeCarro.ALCANCE_DA_RUA,
				precisa + TipoDeCarro.ALCANCE_DA_RUA, Articulados.MARGEM_DO_PERTO);
		assertTrue(Articulados.MARGEM_DO_PERTO - TipoDeCarro.ALCANCE_DA_RUA >= precisa, "a margem do Articulados.perto não cobre o carro tirado mais longe");
	}

	/** A distância ao longo da rua (|z|, do meio do ônibus em 0) da quina mais longe das caixas da colisão do carro. */
	/** A rampa maior da rua da metrópole (graus: 1/12, a arfagem do ônibus nela). */
	private static final float RAMPA = (float) Math.toDegrees(Math.atan(1 / 12.0));

	/** A distância por eixo (a maior de |x| e |z|, do meio do carro em 0) da quina mais longe das caixas da colisão. */
	private static double quinaPorEixo(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double max = 0;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				max = Math.max(max, Math.max(Math.abs(w[0]), Math.abs(w[2])));
			}
		}
		return max;
	}

	private static double quinaMaisLonge(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double max = 0;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				max = Math.max(max, Math.abs(c.z() + w[2]));
			}
		}
		return max;
	}
}
