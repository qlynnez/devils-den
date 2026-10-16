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
		List<List<Carro>> deAntes = frota(antes, cidade);
		int n = deAntes.stream().mapToInt(List::size).sum();
		long h = HashDeAntes.hash(new ArrayList<Object>(deAntes));
		System.out.printf(Locale.ROOT, "[medida] a Frota da metrópole %s (sem a queda, sem o M4A3): %d carros em %d ruas, o hash 0x%016XL (o de antes "
				+ "do M4A2h: 0x%016XL), %.1f s%n", cidade, n, deAntes.size(), h, HASH_DA_FROTA_DE_ANTES, (System.nanoTime() - t0) / 1e9);
		assertTrue(n > 100, "poucos carros: " + n);
		assertEquals(HASH_DA_FROTA_DE_ANTES, h, "a Frota de uma cidade sem a queda (e sem o M4A3) mudou");
		// a prova: a Frota sem a última rua dá outro hash
		assertFalse(HashDeAntes.hash(new ArrayList<Object>(deAntes.subList(0, deAntes.size() - 1))) == h);
	}

	@Test
	void comOM4A3SoMudamAsRuasDosBloqueiosEDoPresidio() {
		// sem o comércio (17/10/2026: o banco e a oficina têm a prova própria, o ComercioNaFrotaTest)
		Rodovias r = ComposicoesTest.mundo(11).semComercio();
		Povoado cidade = cidade(r);
		List<List<Carro>> agora = frota(r, cidade);
		List<List<Carro>> deAntes = frota(ComposicoesTest.mundo(11).semM4A3().semComercio(), cidade);
		Frota.esquecer();
		NaCalcada.esquecer();
		NoBloqueio.esquecer();
		PlantaDaMetropole pl = r.plantaDaMetropole(cidade);
		com.devilsden.ruinas.cidade.Predio presidio = pl.presidio();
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
			boolean pertoDoPresidio = presidio != null && presidio.encosta(Math.min(rua.a().x(), rua.b().x()), Math.min(rua.a().z(), rua.b().z()),
					Math.max(rua.a().x(), rua.b().x()), Math.max(rua.a().z(), rua.b().z()), 20);
			assertTrue(bloqueio || pertoDoPresidio, "a rua " + k + " mudou sem bloqueio nem presídio perto");
		}
		long h = HashDeAntes.hash(new ArrayList<Object>(agora));
		System.out.printf(Locale.ROOT, "[medida] com o M4A3: %d de %d ruas mudaram (%d com bloqueio; presídio: %s), o hash 0x%016XL%n", mudaram,
				pl.ruas().size(), comBloqueio, presidio != null, h);
		assertEquals(HASH_DA_FROTA_COM_O_M4A3, h, "a Frota com o M4A3 mudou");
	}
}
