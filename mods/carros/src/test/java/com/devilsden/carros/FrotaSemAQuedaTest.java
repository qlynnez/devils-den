package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A FROTA DE UMA METRÓPOLE SEM A QUEDA (M4A2h, 10/10/2026; o plano, 5.1 e a parte d, teste 9): o hash de antes, tirado no main antes de
 * qualquer mudança da queda na metrópole (HashDeAntes, das Ruínas). A primeira metrópole sem a queda do mundo 11 do ComposicoesTest, na
 * ordem das células: os carros de todas as ruas e avenidas dela (a Frota, com o batido no poste e as motos e bicicletas da calçada). As 19
 * de cada 20 cidades não podem mudar.
 */
class FrotaSemAQuedaTest {
	/** O hash de antes do M4A2h (e de antes do M4A3): o mundo sem o M4A3 (Rodovias.semM4A3) ainda dá este, bloco a bloco. */
	static final long HASH_DA_FROTA_DE_ANTES = 0xF54BC525D04C2FB0L;
	/**
	 * O hash regravado no M4A3 (16/10/2026): os bloqueios policiais (as reservas deles na Frota: o carro sorteado ali sai) e o presídio
	 * mudam a Frota desta cidade DE PROPÓSITO. O limite da mudança é a prova abaixo: só mudam as ruas com bloqueio ou perto do presídio.
	 */
	static final long HASH_DA_FROTA_COM_O_M4A3 = 0x1B69706862CF807BL;
	/**
	 * A Frota com a 2R (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026): o poço da tampa de bueiro sumida entra nas reservas da rua
	 * (o carro sorteado em cima dele sai) e muda a Frota DE PROPÓSITO, só nas ruas com o poço (a prova: comA2RSoMudamAsRuasDosPocos). Na regra
	 * de antes da 2R, os dois hashes de antes, exatos.
	 */
	static final long HASH_DA_FROTA_COM_A_2R = 0x11E46DBAC4C3BB73L;

	private static Povoado cidade(Rodovias r) {
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m != null && !HashDeAntes.temQueda(r.povoados(), m)) {
					return m;
				}
			}
		}
		return null;
	}

	private static List<List<Carro>> frota(Rodovias r, Povoado cidade) {
		Frota.esquecer();
		NaCalcada.esquecer();
		NoBloqueio.esquecer();
		List<List<Carro>> carros = new ArrayList<>();
		for (Trecho rua : r.plantaDaMetropole(cidade).ruas()) {
			carros.add(Frota.daEstrada(r, rua));
		}
		return carros;
	}

	@Test
	void aFrotaDeUmaMetropoleSemAQuedaEADeAntes() {
		long t0 = System.nanoTime();
		Rodovias antes = ComposicoesTest.mundo(11).semM4A3().semComercio();
		Povoado cidade = cidade(antes);
		assertNotNull(cidade);
		List<List<Carro>> deAntes = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> frota(antes, cidade));
		int n = deAntes.stream().mapToInt(List::size).sum();
		long h = HashDeAntes.hash(new ArrayList<Object>(deAntes));
		System.out.printf(Locale.ROOT, "[medida] a Frota da metrópole %s (sem a queda, sem o M4A3): %d carros em %d ruas, o hash 0x%016XL (o de antes "
				+ "do M4A2h: 0x%016XL), %.1f s%n", cidade, n, deAntes.size(), h, HASH_DA_FROTA_DE_ANTES, (System.nanoTime() - t0) / 1e9);
		assertTrue(n > 100, "poucos carros: " + n);
		assertEquals(HASH_DA_FROTA_DE_ANTES, h, "a Frota de uma cidade sem a queda (e sem o M4A3) mudou");
		// a prova: a Frota sem a última rua dá outro hash
		assertFalse(HashDeAntes.hash(new ArrayList<Object>(deAntes.subList(0, deAntes.size() - 1))) == h);
	}

	/**
	 * Com o M4A3 só mudam as ruas com bloqueio policial. Desde 16/10/2026 o presídio fica fora da cidade: a planta é a de antes, e nenhuma rua
	 * muda por ele (antes, as ruas perto dele também podiam mudar).
	 */
	@Test
	void comOM4A3SoMudamAsRuasDosBloqueios() {
		// sem o comércio (16/10/2026: o banco e a oficina têm a prova própria, o ComercioNaFrotaTest)
		Rodovias r = ComposicoesTest.mundo(11).semComercio();
		Povoado cidade = cidade(r);
		// a 2R (os poços nas reservas) tem a prova própria: aqui, na regra de antes dela
		List<List<Carro>> agora = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> frota(r, cidade));
		List<List<Carro>> deAntes = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> frota(ComposicoesTest.mundo(11).semM4A3().semComercio(),
				cidade));
		Frota.esquecer();
		NaCalcada.esquecer();
		NoBloqueio.esquecer();
		PlantaDaMetropole pl = r.plantaDaMetropole(cidade);
		int mudaram = 0;
		int comBloqueio = 0;
		for (int k = 0; k < pl.ruas().size(); k++) {
			Trecho rua = pl.ruas().get(k);
			boolean bloqueio = !r.reservasDosBloqueios(rua).isEmpty();
			comBloqueio += bloqueio ? 1 : 0;
			if (agora.get(k).equals(deAntes.get(k))) {
				continue;
			}
			mudaram++;
			assertTrue(bloqueio, "a rua " + k + " mudou sem bloqueio");
		}
		long h = HashDeAntes.hash(new ArrayList<Object>(agora));
		System.out.printf(Locale.ROOT, "[medida] com o M4A3: %d de %d ruas mudaram (%d com bloqueio; o presídio sorteado: %s, fora da cidade), o hash "
				+ "0x%016XL%n", mudaram, pl.ruas().size(), comBloqueio, com.devilsden.ruinas.presidio.Presidios.sorteada(r.povoados(), cidade), h);
		assertEquals(HASH_DA_FROTA_COM_O_M4A3, h, "a Frota com o M4A3 mudou");
	}

	/** Com a 2R só mudam as ruas com o poço da tampa sumida nas reservas (as reservas de antes e mais o poço, no fim da lista da rua). */
	@Test
	void comA2RSoMudamAsRuasDosPocos() {
		Rodovias antes = ComposicoesTest.mundo(11).semM4A3().semComercio();
		Povoado cidade = cidade(antes);
		List<List<Carro>> deAntes = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> frota(antes, cidade));
		List<Integer> reservasDeAntes = new ArrayList<>();
		for (Trecho rua : antes.plantaDaMetropole(cidade).ruas()) {
			reservasDeAntes.add(com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> antes.sinalizacaoDe(rua).reservas(rua).size()));
		}
		Rodovias r = ComposicoesTest.mundo(11).semM4A3().semComercio();
		List<List<Carro>> agora = frota(r, cidade);
		Frota.esquecer();
		NaCalcada.esquecer();
		NoBloqueio.esquecer();
		List<Trecho> ruas = r.plantaDaMetropole(cidade).ruas();
		int mudaram = 0;
		int comPoco = 0;
		for (int k = 0; k < ruas.size(); k++) {
			boolean poco = r.sinalizacaoDe(ruas.get(k)).reservas(ruas.get(k)).size() > reservasDeAntes.get(k);
			comPoco += poco ? 1 : 0;
			if (agora.get(k).equals(deAntes.get(k))) {
				continue;
			}
			mudaram++;
			assertTrue(poco, "a rua " + k + " mudou sem o poço");
		}
		long h = HashDeAntes.hash(new ArrayList<Object>(agora));
		System.out.printf(Locale.ROOT, "[medida] com a 2R: %d de %d ruas mudaram (%d com o poço da tampa), o hash 0x%016XL%n", mudaram, ruas.size(), comPoco, h);
		assertTrue(comPoco > 0, "nenhum poço nas ruas da cidade: a prova não prova nada");
		assertEquals(HASH_DA_FROTA_COM_A_2R, h, "a Frota com a 2R mudou");
	}

	/**
	 * A 4R (a obra parada, 12/11/2026): as RESERVAS da vala (Rua4R.reservas, o retângulo de cada uma das 8 tentativas da vala da rua sorteada)
	 * tiram o carro sorteado em cima delas e mudam a Frota DE PROPÓSITO, só nas ruas sorteadas para a vala. As provas de antes do Carros
	 * (VariacoesTest) rodam na regra de antes da 4R.
	 */
	@Test
	void comA4RSoMudamAsRuasDasValas() {
		Rodovias antes = ComposicoesTest.mundo(11).semM4A3().semComercio();
		Povoado cidade = cidade(antes);
		List<List<Carro>> deAntes = com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> frota(antes, cidade));
		Rodovias r = ComposicoesTest.mundo(11).semM4A3().semComercio();
		List<List<Carro>> agora = frota(r, cidade);
		Frota.esquecer();
		NaCalcada.esquecer();
		NoBloqueio.esquecer();
		List<Trecho> ruas = r.plantaDaMetropole(cidade).ruas();
		int mudaram = 0;
		int comVala = 0;
		for (int k = 0; k < ruas.size(); k++) {
			boolean vala = !com.devilsden.ruinas.estrada.Rua4R.reservas(r, ruas.get(k)).isEmpty();
			comVala += vala ? 1 : 0;
			if (agora.get(k).equals(deAntes.get(k))) {
				continue;
			}
			mudaram++;
			assertTrue(vala, "a rua " + k + " mudou sem a reserva da vala");
		}
		System.out.printf(Locale.ROOT, "[medida] com a 4R: %d de %d ruas mudaram (%d sorteadas para a vala)%n", mudaram, ruas.size(), comVala);
		assertTrue(comVala > 0, "nenhuma rua sorteada para a vala na cidade: a prova não prova nada");
	}
}
