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
	static final long HASH_DA_FROTA_DE_ANTES = 0xF54BC525D04C2FB0L;

	@Test
	void aFrotaDeUmaMetropoleSemAQuedaEADeAntes() {
		long t0 = System.nanoTime();
		Rodovias r = ComposicoesTest.mundo(11);
		Povoado cidade = null;
		for (int cx = 0; cx < 16 && cidade == null; cx++) {
			for (int cz = 0; cz < 16 && cidade == null; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m != null && !HashDeAntes.temQueda(r.povoados(), m)) {
					cidade = m;
				}
			}
		}
		assertNotNull(cidade);
		PlantaDaMetropole pl = r.plantaDaMetropole(cidade);
		List<Object> carros = new ArrayList<>();
		int n = 0;
		for (Trecho rua : pl.ruas()) {
			List<Carro> daRua = Frota.daEstrada(r, rua);
			carros.add(daRua);
			n += daRua.size();
		}
		long h = HashDeAntes.hash(carros);
		System.out.printf(Locale.ROOT, "[medida] a Frota da metrópole %s (sem a queda): %d carros em %d ruas, o hash 0x%016XL (o de antes do M4A2h: "
				+ "0x%016XL), %.1f s%n", cidade, n, pl.ruas().size(), h, HASH_DA_FROTA_DE_ANTES, (System.nanoTime() - t0) / 1e9);
		assertTrue(n > 100, "poucos carros: " + n);
		assertEquals(HASH_DA_FROTA_DE_ANTES, h, "a Frota de uma cidade sem a queda mudou");
		// a prova: a Frota sem a última rua dá outro hash
		assertFalse(HashDeAntes.hash(carros.subList(0, carros.size() - 1)) == h);
	}
}
