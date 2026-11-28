package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A F6 NO MAPA DO JOGO (a junção 35, 28/11/2026: a revisão da F6 pediu a prova no mapa que o jogo usa). O ArticuladosTest monta os mundos 11 e
 * 22 pelo ComposicoesTest.mundo, o mapa de antes (o new Povoados); o jogo usa o Povoados.doJogo da J2 (os povoados 30% maiores na área), que
 * muda o disco e as contagens pela área (os quarteirões, as explosões, os bloqueios, as estações dos compartilhados, os caminhões de lixo),
 * lidos pelo articulado nas reservas e nas listas dos chunks. Aqui, nos mesmos sais no mapa do jogo, as mesmas provas do ArticuladosTest: as
 * variações só entre os que já cabem (cada uma com a prova dela e mais de 0), a prova do limite e o carro tirado fora de toda lista com a
 * caixa em toda lista. Os números vão no doc 09, ao lado dos do mapa de antes.
 * <p>
 * Os dois mapas do mesmo sal NUNCA na mesma classe (o doc 05, a armadilha da J2): o Carros guarda contas em mapas estáticos pela semente, e as
 * cidades dos dois mapas têm as mesmas sementes; o EsquecerDepoisDaClasse solta tudo depois de cada classe, e esta esquece antes e depois.
 */
class ArticuladosNoMapaDoJogoTest {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	/**
	 * Solta os dois mundos do mapa do jogo no fim da classe (a B1 da rota nova, 28/11/2026: o campo estático segurava os mundos 11 e 22 até o
	 * fim do executor, 31% das amostras do JFR no 1º executor do Carros; o doc 05).
	 */
	@AfterAll
	static void soltar() {
		mundos = null;
		DevilsDenCarros.esquecerOMundo();
	}

	/** Os pesos das ferrovias dos mundos de teste (os do ComposicoesTest). */
	private static final double[] PESOS = {0.35, 0.3, 0.2, 0.15};

	/**
	 * O MUNDO DO JOGO do sal: o do ComposicoesTest.mundo (o mesmo sal dos povoados, o mesmo chão e os mesmos vulcões), com os povoados do
	 * Povoados.doJogo (o molde: o VariedadeTest.mundoDoJogo da J2).
	 */
	static Rodovias mundoDoJogo(long sal) {
		Povoados pv = Povoados.doJogo(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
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
		return new Rodovias(pv, ComposicoesTest::chao, vulcoes, (x, z) -> PESOS);
	}

	private static List<Rodovias> mundos;

	private static List<Rodovias> mundos() {
		if (mundos == null) {
			mundos = List.of(mundoDoJogo(11), mundoDoJogo(22));
		}
		return mundos;
	}

	@Test
	void asVariacoesSaemSoEntreOsQueJaCabemNoMapaDoJogo() {
		ArticuladosTest.Medida m = ArticuladosTest.medirAsVariacoes(mundos(), "nos mundos 11 e 22 do mapa do jogo");
		System.out.printf(Locale.ROOT, "[medida] as digitais do articulado nos mundos 11 e 22 do mapa do jogo: o de antes da F6 0x%016XL; com a F6 0x%016XL%n",
				m.digitalDeAntes(), m.digitalDaF6());
		assertTrue(m.n().getOrDefault("articulados", 0) > 0, "nenhum articulado no mapa do jogo");
	}

	@Test
	void aProvaDoLimiteNoMapaDoJogo() {
		Map<String, Integer> n = ArticuladosTest.provaDoLimite(mundos().get(0), "do mundo 11 do mapa do jogo");
		assertTrue(n.getOrDefault("chunks", 0) > 0, "a prova do limite sem chunks");
	}

	@Test
	void oCarroTiradoSaiDeTodaListaEACaixaEntraEmTodasNoMapaDoJogo() {
		ArticuladosTest.naLista(mundos(), "nos mundos 11 e 22 do mapa do jogo");
	}
}
