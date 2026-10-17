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
 * <p>
 * ⛑ 17/10/2026 (a atualização de variação, a frente 1V; o plano da variação §5.2 A e §10; a crítica, ponto 5): a RODA DE AVIÃO e a PERNA DE UM
 * EIXO, que ficavam de pé em 35% e em 25% dos destroços, DEITAM (CenasDosAvioes.pedido; o padrão da pergunta 3: "deitada como a do carro; o
 * trem de 4 rodas pode ficar de pé"). Os três números mudam de propósito, e só por isso: a PROVA DO LIMITE (aRodaDePeDaOsNumerosDeAntes) liga
 * a rolagem de antes (CenasDosAvioes.rodaDePeDeAntes) e reproduz os três números do M4A2h e o hash das 940 quedas do ermo do QuedasTest (que
 * pedem as peças ao mesmo CenasDosAvioes.pedido: CenasDasQuedas.java:245).
 */
class AvioesDeAntesTest {
	/** Tirados no main (6dee75c) em 10/10/2026: 183 aviões nos 20 + 40 + 6 planos, 12,2 s (a roda de avião de pé: a prova os reproduz). */
	static final long HASH_DOS_AEROPORTOS_DO_M4A2H = 0xCDF23C8C60D76895L;
	static final long HASH_DAS_PISTAS_DO_M4A2H = 0xA1EA93564FB21CE7L;
	static final long HASH_DO_MUNDO_DO_M4A2H = 0xCFD58D4BCC2BFBFCL;
	/** O hash das 940 quedas do ermo do QuedasTest com a roda de pé (o QuedasTest.HASH_DOS_PLANOS_DE_ANTES até 17/10/2026). */
	static final long HASH_DAS_QUEDAS_DO_M4A2H = 0xC8EF658C126AC1E1L;
	/**
	 * Desde 17/10/2026 (a roda de avião e a perna de um eixo deitadas; a frente 1V): os mesmos planos, tirados com a mesma conta. As pistas de terra
	 * não mudaram (os teco-tecos não têm peças); os aeroportos e o mundo 11, só pela rolagem (a prova: aRodaDePeDaOsNumerosDeAntes).
	 */
	static final long HASH_DOS_AEROPORTOS_DE_ANTES = 0x37CBD0E5BFE0CD68L;
	static final long HASH_DAS_PISTAS_DE_ANTES = 0xA1EA93564FB21CE7L;
	static final long HASH_DO_MUNDO_DE_ANTES = 0xABCD47B2CF4414B8L;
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
		long[] h = calcular();
		System.out.printf(Locale.ROOT, "[medida] o hash de antes dos aviões (a roda deitada, 17/10/2026): %d aeroportos sintéticos 0x%016XL (o de antes "
				+ "0x%016XL), %d pistas sintéticas 0x%016XL (0x%016XL), o mundo 11 0x%016XL (0x%016XL); %d aviões, %.1f s%n", AEROPORTOS, h[0],
				HASH_DOS_AEROPORTOS_DE_ANTES, PISTAS, h[1], HASH_DAS_PISTAS_DE_ANTES, h[2], HASH_DO_MUNDO_DE_ANTES, h[3], (System.nanoTime() - t0) / 1e9);
		assertTrue(h[3] > 100, "poucos aviões: " + h[3]);
		assertEquals(HASH_DOS_AEROPORTOS_DE_ANTES, h[0], "os aviões dos aeroportos sintéticos mudaram");
		assertEquals(HASH_DAS_PISTAS_DE_ANTES, h[1], "os teco-tecos das pistas sintéticas mudaram");
		assertEquals(HASH_DO_MUNDO_DE_ANTES, h[2], "os aviões dos aeroportos e das pistas do mundo 11 mudaram");
	}

	/**
	 * A PROVA DO LIMITE da roda deitada (17/10/2026; o plano da variação §10, a crítica, ponto 5): com a rolagem de antes (a roda de pé em 35%, a
	 * perna de um eixo em 25%: CenasDosAvioes.rodaDePeDeAntes), os três números do M4A2h e o hash das 940 quedas do ermo do QuedasTest saem os de
	 * antes: a roda e a perna são a única mudança nos aviões. As contas guardadas são esquecidas antes e depois.
	 */
	@Test
	void aRodaDePeDaOsNumerosDeAntes() {
		long t0 = System.nanoTime();
		long[] h;
		long quedas;
		try {
			CenasDosAvioes.rodaDePeDeAntes = true;
			soltar();
			Quedas.esquecer();
			h = calcular();
			quedas = QuedasTest.hashDosPlanos(planosDoErmo());
		} finally {
			CenasDosAvioes.rodaDePeDeAntes = false;
			soltar();
			Quedas.esquecer();
		}
		System.out.printf(Locale.ROOT, "[medida] a prova da roda deitada (com a roda de pé de antes): os aeroportos 0x%016XL (o do M4A2h 0x%016XL), as "
				+ "pistas 0x%016XL (0x%016XL), o mundo 11 0x%016XL (0x%016XL), as quedas do ermo 0x%016XL (0x%016XL); %.1f s%n", h[0],
				HASH_DOS_AEROPORTOS_DO_M4A2H, h[1], HASH_DAS_PISTAS_DO_M4A2H, h[2], HASH_DO_MUNDO_DO_M4A2H, quedas, HASH_DAS_QUEDAS_DO_M4A2H,
				(System.nanoTime() - t0) / 1e9);
		assertEquals(HASH_DOS_AEROPORTOS_DO_M4A2H, h[0], "a prova: os aeroportos com a roda de pé");
		assertEquals(HASH_DAS_PISTAS_DO_M4A2H, h[1], "a prova: as pistas com a roda de pé");
		assertEquals(HASH_DO_MUNDO_DO_M4A2H, h[2], "a prova: o mundo 11 com a roda de pé");
		assertEquals(HASH_DAS_QUEDAS_DO_M4A2H, quedas, "a prova: as quedas do ermo com a roda de pé");
	}

	/** Os planos das 940 quedas do ermo do QuedasTest (as do mundo 11 e as do mundo vazio no relevo, no suave e no serrilhado), na ordem dele. */
	static List<Quedas.Plano> planosDoErmo() {
		Rodovias w = ComposicoesTest.mundo(11);
		List<Quedas.Plano> planos = new ArrayList<>();
		for (com.devilsden.ruinas.estrada.QuedasDoMundo.Queda q : QuedasTest.doMundo(w)) {
			planos.add(Quedas.calcular(q, Avioes.mundo(w)));
		}
		for (String chao : List.of("relevo", "suave", "serrilhado")) {
			Greide.Chao g = chao.equals("relevo") ? com.devilsden.ruinas.estrada.RelevoDeMentira::chao
					: chao.equals("serrilhado") ? com.devilsden.ruinas.estrada.RelevoDeMentira::serrilhado : ComposicoesTest::chao;
			for (com.devilsden.ruinas.estrada.QuedasDoMundo.Queda q : QuedasTest.doMundoVazio(g, 25, 300)) {
				planos.add(Quedas.calcular(q, MUNDO));
			}
		}
		return planos;
	}

	/** Os três hashes (os aeroportos sintéticos, as pistas sintéticas, o mundo 11) e o número de aviões. */
	private static long[] calcular() {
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
		assertEquals(3, nAeroportos, "o mundo 11 sem 3 aeroportos");
		assertEquals(3, nPistas, "o mundo 11 sem 3 pistas de terra");
		// a prova: os mesmos planos sem o último dão outro hash
		assertTrue(HashDeAntes.hash(java.util.Arrays.copyOf(aeroportos, AEROPORTOS - 1)) != ha);
		assertTrue(HashDeAntes.hash(doMundo.subList(0, doMundo.size() - 1)) != hm);
		return new long[] {ha, hp, hm, avioes};
	}
}
