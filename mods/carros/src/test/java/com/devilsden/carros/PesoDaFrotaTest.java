package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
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
 * cada rua), cheios no mapa do jogo (o sal 11) pelas ruas das metrópoles e das vilas das primeiras células, contra o MEDIDO (o heap depois
 * de um GC completo, com o guardado cheio e vazio). A razão estimado ÷ medido de cada um fica entre 0,5 e 2, e cada um passa de 0,5 MB
 * medido (os orçamentos são de 16 MB e 1 MB). Nenhuma checagem é de tempo nem de digital.
 */
class PesoDaFrotaTest {
	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	@Test
	void oPesoDaFrotaBateComOMedido() {
		DevilsDenCarros.esquecerOMundo();
		Rodovias r = ArticuladosNoMapaDoJogoTest.mundoDoJogo(11);
		Povoados p = r.povoados();
		List<Planta> plantas = new ArrayList<>();
		for (int cx = 0; cx < 8; cx++) {
			for (int cz = 0; cz < 8 && plantas.size() < 10; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null) {
					plantas.add(r.plantaDaMetropole(m));
				}
			}
		}
		for (int cx = 0; cx < 30; cx++) {
			for (int cz = 0; cz < 30 && plantas.size() < 50; cz++) {
				Povoado v = p.noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA) {
					plantas.add(r.planta(v));
				}
			}
		}
		int ruas = 0;
		for (Planta planta : plantas) {
			List<Trecho> l = planta instanceof PlantaDaMetropole m ? m.ruas() : ((PlantaDaVila) planta).ruas();
			for (Trecho t : l) {
				Frota.cidade(r, t);
				if (ruas++ % 3 == 0) {
					Frota.daEstrada(r, t);
				}
			}
		}
		List<GuardadoPorBytes<Long, ?>> gs = Frota.guardados();
		assertEquals(2, gs.size());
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
			assertTrue(medido >= 512 << 10 && razao >= 0.5 && razao <= 2, linha);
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
