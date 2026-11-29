package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.GuardadoPorBytes;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.vulcao.Vulcoes;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

/**
 * O PESO DO MOBILIADO (a frente B1 da rota nova, 28/11/2026): o peso estimado do guardado do mobiliado (o Mobiliar.peso) contra o MEDIDO, o
 * heap depois de um GC completo com o guardado cheio menos o heap com ele esvaziado. O mundo de teste 11 no chão de ondas (o do
 * LixoNasRuasTest), os prédios das vilas e das metrópoles das primeiras células, até 1.200 prédios. O guardado é estático: esvazia-se antes
 * (o que as classes de antes deixaram) e no fim. A razão estimado ÷ medido fica entre 0,5 e 2. Nenhuma checagem é de tempo nem de digital.
 */
class PesoDoMobiliadoTest {
	@Test
	void oPesoEstimadoDoMobiliadoBateComOMedido() {
		GuardadoPorBytes<Long, Interiores.Mobiliado> g = Mobiliar.guardadoDoMobiliado();
		g.esquecer();
		Rodovias r = mundo();
		Povoados p = r.povoados();
		List<Povoado> cidades = new ArrayList<>();
		for (int cx = 0; cx < 16 && cidades.size() < 12; cx++) {
			for (int cz = 0; cz < 16 && cidades.size() < 12; cz++) {
				Povoado v = p.noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA) {
					cidades.add(v);
				}
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null && cidades.size() < 12) {
					cidades.add(m);
				}
			}
		}
		int n = 0;
		for (Povoado c : cidades) {
			Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
			for (Predio predio : planta.predios()) {
				if (n >= 1200) {
					break;
				}
				Mobiliar.mobiliadoDoPredio(r, planta, predio);
				n++;
			}
		}
		long cheio = usado();
		long valores = g.tamanho();
		long estimado = g.bytes();
		g.esquecer();
		long medido = cheio - usado();
		double razao = (double) estimado / Math.max(1, medido);
		String linha = String.format(Locale.ROOT, "%d prédios mobiliados, estimado %.1f MB, medido %.1f MB (razão %.2f; %.1f KB medidos por prédio;"
				+ " o orçamento %d MB)", valores, estimado / 1048576.0, medido / 1048576.0, razao, medido / 1024.0 / Math.max(1, valores),
				g.orcamento() >> 20);
		System.out.println("[medida] o peso do mobiliado, " + linha);
		assertTrue(valores > 0 && razao >= 0.5 && razao <= 2, linha);
	}

	/**
	 * Os baús dos prédios (a revisão da B1): o guardado de 2 MB cheio pelos prédios das mesmas cidades (a lista de cada um, vazia na maioria:
	 * o peso é quase todo a entrada do guardado), contra o medido. A razão fica entre 0,5 e 2, com mais de 0,5 MB medido.
	 */
	@Test
	void oPesoDosBausBateComOMedido() {
		GuardadoPorBytes<Long, ?> g = Mobiliar.guardados().get(1);
		g.esquecer();
		Rodovias r = mundo();
		Povoados p = r.povoados();
		int n = 0;
		for (int cx = 0; cx < 24 && n < 9000; cx++) {
			for (int cz = 0; cz < 24 && n < 9000; cz++) {
				Povoado c = p.metropoleDaCelula(cx, cz);
				if (c == null) {
					c = p.noDaCelula(cx, cz);
				}
				if (c == null || c.tipo() != Povoados.Tipo.METROPOLE && c.tipo() != Povoados.Tipo.VILA) {
					continue;
				}
				Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
				for (Predio predio : planta.predios()) {
					if (n++ >= 9000) {
						break;
					}
					Mobiliar.guardadosDoPredio(r, planta, predio);
				}
			}
		}
		long cheio = usado();
		long valores = g.tamanho();
		long estimado = g.bytes();
		g.esquecer();
		long medido = cheio - usado();
		double razao = (double) estimado / Math.max(1, medido);
		String linha = String.format(Locale.ROOT, "%s: %d prédios, estimado %.2f MB, medido %.2f MB (razão %.2f; o orçamento %d MB)", g.nome(), valores,
				estimado / 1048576.0, medido / 1048576.0, razao, g.orcamento() >> 20);
		System.out.println("[medida] o peso dos baús, " + linha);
		assertTrue(medido >= 512 << 10 && razao >= 0.5 && razao <= 2, linha);
	}

	/** O mundo de teste 11 no chão de ondas (o do LixoNasRuasTest.mundo, sem o guardar num campo estático). */
	private static Rodovias mundo() {
		long sal = 11;
		Povoados p = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
		Ferrovias.Vulcoes vulcoes = (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
		return new Rodovias(p, LixoNasRuasTest::chao, vulcoes, (x, z) -> new double[] {25, 25, 25, 25}, false);
	}

	/** O heap usado depois de um GC completo (o System.gc() do G1 é completo). */
	private static long usado() {
		for (int i = 0; i < 3; i++) {
			System.gc();
		}
		return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
	}
}
