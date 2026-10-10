package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.PlantaDaPista;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O HASH DE ANTES DOS AVIÕES DOS AEROPORTOS E DOS TECO-TECOS DAS PISTAS DE TERRA (M4A2h, 10/10/2026; a crítica do plano, 8, que muda o
 * 5.1: o CenasDosAvioes.destrocado e o Contexto servem aos três donos, o aeroporto, o ermo e a pista de terra, e a parte d vai mexer neles).
 * Tirado no main, com o código do mod Carros ainda sem nenhuma mudança da queda na metrópole (o main de 10/10/2026, o 6dee75c, exportado
 * pelo git archive; esta classe e o HashDeAntes das Ruínas copiados nele), e guardado aqui como constante: a queda na metrópole não pode
 * mudar os aviões de antes. Ao lado do QuedasTest (as 940 quedas do ermo) e do FrotaSemAQuedaTest (a Frota de uma cidade sem a queda).
 * Os planos inteiros (HashDeAntes, por reflexão: os aviões, as seções, as peças, os miúdos, os fogos, as células, as caixas, as recusas e
 * os sorteados; sem os tempos):
 * - de 20 aeroportos sintéticos (o sítio do AvioesTest, a semente 23: todas as cenas, o acidente, a pista, a taxiway, fora da pista, os
 *   hangares e a aviação geral, com o desenho de verdade dos hangares);
 * - de 40 pistas de terra sintéticas (a do NasPistasDeTerraTest, a semente 31);
 * - dos 3 primeiros aeroportos e das 3 primeiras pistas de terra do mundo 11 do ComposicoesTest (o Rodovias de verdade: a planta pelo
 *   mundo, os desenhos pelo Rodovias.volume), na ordem das células.
 */
class AvioesDeAntesTest {
	/** Tirados no main (6dee75c) em 10/10/2026: 183 aviões nos 20 + 40 + 6 planos, 12,2 s. */
	static final long HASH_DOS_AEROPORTOS_DE_ANTES = 0xCDF23C8C60D76895L;
	static final long HASH_DAS_PISTAS_DE_ANTES = 0xA1EA93564FB21CE7L;
	static final long HASH_DO_MUNDO_DE_ANTES = 0xCFD58D4BCC2BFBFCL;
	static final int AEROPORTOS = 20;
	static final int PISTAS = 40;
	static final long MUNDO = 12345;

	@AfterAll
	static void soltar() {
		Avioes.esquecer();
		NasPistasDeTerra.esquecer();
		CenasDosAvioes.soltar();
		DesenhoDoModelo.soltar();
	}

	/** O hash de um plano de aviões (sem a planta, que não é record, e sem os tempos). */
	static long hash(Avioes.Plano pl) {
		return HashDeAntes.hash(pl.avioes(), pl.secoes(), pl.pecas(), pl.miudos(), pl.fogos(), pl.celulas(), pl.caixas(), pl.recusas(), pl.sorteados());
	}

	/** Os desenhos dos prédios (o Arquiteto com as explosões da planta), guardados só durante a conta de um plano. */
	static Function<Predio, Volume> volumes(List<com.devilsden.ruinas.cidade.Explosao> explosoes) {
		Map<Predio, Volume> guardados = new IdentityHashMap<>();
		return q -> guardados.computeIfAbsent(q, k -> Arquiteto.projetar(k, explosoes));
	}

	@Test
	void osAvioesDosAeroportosEDasPistasSaoOsDeAntes() {
		long t0 = System.nanoTime();
		// os aeroportos sintéticos (o AvioesTest.medir, com menos aeroportos)
		Povoados vazio = new Povoados(77, (x, z) -> true);
		Ferrovias semTrem = new Ferrovias(vazio, (x, z) -> 64, Ferrovias.SEM_VULCOES);
		Greide greide = new Greide((x, z) -> 64);
		Desgaste desgaste = new Desgaste(vazio);
		Random r = new Random(23);
		long[] aeroportos = new long[AEROPORTOS];
		int avioes = 0;
		for (int k = 0; k < AEROPORTOS; k++) {
			PlantaDoAeroporto p = PlantaDoAeroporto.de(AvioesTest.sintetico(r), vazio, semTrem, greide, desgaste, new double[] {25, 25, 25, 25});
			Avioes.Plano pl = Avioes.calcular(p, MUNDO, volumes(p.explosoes()), false);
			aeroportos[k] = hash(pl);
			avioes += pl.avioes().size();
		}
		// as pistas de terra sintéticas (o NasPistasDeTerraTest.medir, com menos pistas)
		Random rp = new Random(31);
		long[] pistas = new long[PISTAS];
		for (int k = 0; k < PISTAS; k++) {
			PlantaDaPista p = PlantaDaPista.de(NasPistasDeTerraTest.sintetica(rp), vazio, desgaste, List.of());
			Avioes.Plano pl = NasPistasDeTerra.calcular(p, MUNDO, volumes(p.explosoes()));
			pistas[k] = hash(pl);
			avioes += pl.avioes().size();
		}
		// o mundo 11: os 3 primeiros aeroportos e as 3 primeiras pistas de terra, na ordem das células
		Rodovias w = ComposicoesTest.mundo(11);
		List<Long> doMundo = new ArrayList<>();
		int nAeroportos = 0;
		for (int cx = 0; cx < 24 && nAeroportos < 3; cx++) {
			for (int cz = 0; cz < 24 && nAeroportos < 3; cz++) {
				Povoado m = w.povoados().metropoleDaCelula(cx, cz);
				PlantaDoAeroporto p = m == null ? null : w.aeroportos().planta(m);
				if (p != null) {
					Avioes.Plano pl = Avioes.doAeroporto(p, w);
					doMundo.add(hash(pl));
					avioes += pl.avioes().size();
					nAeroportos++;
				}
			}
		}
		int nPistas = 0;
		for (int cx = 0; cx < 24 && nPistas < 3; cx++) {
			for (int cz = 0; cz < 24 && nPistas < 3; cz++) {
				Povoado c = w.povoados().noDaCelula(cx, cz);
				PlantaDaPista p = c == null ? null : w.pistas().planta(c);
				if (p != null) {
					Avioes.Plano pl = NasPistasDeTerra.daPista(p, w);
					doMundo.add(hash(pl));
					avioes += pl.avioes().size();
					nPistas++;
				}
			}
		}
		long ha = HashDeAntes.hash(aeroportos);
		long hp = HashDeAntes.hash(pistas);
		long hm = HashDeAntes.hash(doMundo);
		System.out.printf(Locale.ROOT, "[medida] o hash de antes dos aviões (o M4A2h): %d aeroportos sintéticos 0x%016XL (o de antes 0x%016XL), %d pistas "
				+ "sintéticas 0x%016XL (0x%016XL), o mundo 11 (%d aeroportos, %d pistas) 0x%016XL (0x%016XL); %d aviões, %.1f s%n", AEROPORTOS, ha,
				HASH_DOS_AEROPORTOS_DE_ANTES, PISTAS, hp, HASH_DAS_PISTAS_DE_ANTES, nAeroportos, nPistas, hm, HASH_DO_MUNDO_DE_ANTES, avioes,
				(System.nanoTime() - t0) / 1e9);
		assertEquals(3, nAeroportos, "o mundo 11 sem 3 aeroportos");
		assertEquals(3, nPistas, "o mundo 11 sem 3 pistas de terra");
		assertTrue(avioes > 100, "poucos aviões: " + avioes);
		assertEquals(HASH_DOS_AEROPORTOS_DE_ANTES, ha, "os aviões dos aeroportos sintéticos mudaram");
		assertEquals(HASH_DAS_PISTAS_DE_ANTES, hp, "os teco-tecos das pistas sintéticas mudaram");
		assertEquals(HASH_DO_MUNDO_DE_ANTES, hm, "os aviões dos aeroportos e das pistas do mundo 11 mudaram");
		// a prova: os mesmos planos sem o último dão outro hash
		assertTrue(HashDeAntes.hash(java.util.Arrays.copyOf(aeroportos, AEROPORTOS - 1)) != ha);
		assertTrue(HashDeAntes.hash(doMundo.subList(0, doMundo.size() - 1)) != hm);
	}
}
