package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.ruinas.estrada.GuardadoPorBytes;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

/**
 * O PESO DA FROTA (a revisão da B1 da rota nova, 28/11/2026): os dois guardados por bytes da Frota (os carros de cada trecho e a cidade de
 * cada rua) contra o MEDIDO (o heap depois de um GC completo, com o guardado cheio e vazio). O teste monta o estado do zero (o Carros
 * esquecido, um mundo novo do mapa do jogo, o sal 11) e enche os carros de cada trecho até um tamanho FIXO, o ALVO_CARROS estimado, pelas
 * ruas das metrópoles e das vilas das primeiras células, sempre na mesma ordem; a cidade de cada rua enche junto, até o orçamento dela (1 MB,
 * o LRU guarda as últimas). Só então mede: o medido de cada um passa da metade do alvo, e a razão estimado ÷ medido fica entre 0,5 e 2.
 * ⛑ O 36º expresso (29/11/2026): com o enchimento de antes (um terço das ruas de 50 cidades, ~0,6 MB estimados), o medido dos carros deu
 * 0,46 MB no trem e 0,73 MB sozinho, e o piso de 0,5 MB reprovou: perto do ruído, o medido dependia do que rodou antes. Nenhuma checagem é
 * de tempo nem de digital.
 */
class PesoDaFrotaTest {
	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	/** O tamanho fixo dos carros de cada trecho antes da medida (estimado), e o mínimo da cidade de cada rua (o orçamento dela é 1 MB). */
	static final long ALVO_CARROS = 2L << 20;
	static final long ALVO_CIDADES = 768L << 10;

	@Test
	void oPesoDaFrotaBateComOMedido() {
		DevilsDenCarros.esquecerOMundo();
		List<GuardadoPorBytes<Long, ?>> gs = Frota.guardados();
		assertEquals(2, gs.size());
		GuardadoPorBytes<Long, ?> carros = gs.get(0);
		GuardadoPorBytes<Long, ?> cidades = gs.get(1);
		assertEquals(0, carros.tamanho() + cidades.tamanho(), "o estado do zero");
		Rodovias r = ArticuladosNoMapaDoJogoTest.mundoDoJogo(11);
		Povoados p = r.povoados();
		int ruas = 0;
		celulas:
		for (int cx = 0; cx < 40; cx++) {
			for (int cz = 0; cz < 40; cz++) {
				for (Povoado c : new Povoado[] {cx < 16 && cz < 16 ? p.metropoleDaCelula(cx, cz) : null, p.noDaCelula(cx, cz)}) {
					if (c == null || c.tipo() != Povoados.Tipo.METROPOLE && c.tipo() != Povoados.Tipo.VILA) {
						continue;
					}
					List<Trecho> l = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
					for (Trecho t : l) {
						if (ruas % 64 == 0 && carros.bytes() >= ALVO_CARROS) {
							break celulas;
						}
						Frota.daEstrada(r, t);
						ruas++;
					}
				}
			}
		}
		assertTrue(carros.bytes() >= ALVO_CARROS && cidades.bytes() >= ALVO_CIDADES, "a amostra não chegou ao tamanho fixo: " + carros.bytes()
				+ " e " + cidades.bytes() + " bytes estimados");
		List<String> linhas = new ArrayList<>();
		long antes = usado();
		for (GuardadoPorBytes<Long, ?> g : gs) {
			long n = g.tamanho();
			long estimado = g.bytes();
			g.esquecer();
			long depois = usado();
			long medido = antes - depois;
			antes = depois;
			double razao = medido > 0 ? (double) estimado / medido : Double.NaN;
			String linha = String.format(Locale.ROOT, "%s: %d valores, estimado %.2f MB, medido %.2f MB (razão %.2f; o orçamento %d MB)", g.nome(), n,
					estimado / 1048576.0, medido / 1048576.0, razao, g.orcamento() >> 20);
			System.out.println("[medida] o peso da Frota no mapa do jogo (" + ruas + " ruas), " + linha);
			linhas.add(linha);
			assertTrue(medido >= (g == carros ? ALVO_CARROS : ALVO_CIDADES) / 2 && razao >= 0.5 && razao <= 2, linha);
		}
	}

	/** O heap usado depois de um GC completo (o System.gc() do G1 é completo). */
	private static long usado() {
		for (int i = 0; i < 3; i++) {
			System.gc();
		}
		return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
	}
}
