package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.carros.Frota;
import com.devilsden.ruinas.estrada.GuardadoPorBytes;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * O ORÇAMENTO DOS GUARDADOS (a revisão da B1 da rota nova, 28/11/2026): a soma dos orçamentos de todos os guardados por bytes do jogo (os 8
 * de um Rodovias, os 3 do Mobiliar e os 2 da Frota), lida das instâncias, fica abaixo do teto proposto: 10% do heap do jogo (PROPOSTA; o
 * heap é o que a P1 medir, hoje 6 GB numa constante). Um orçamento maior, ou um guardado novo, entra na conta sozinho. O peso de cada valor
 * se confere nos testes de peso (o PesoDosGuardadosTest, o PesoDoMobiliadoTest e o PesoDaFrotaTest), e o LRU que solta pelo peso, no
 * GuardadoPorBytesTest.
 */
class OrcamentoDosGuardadosTest {
	/** O heap do jogo (PROPOSTA até a P1 medir a RAM do pacote). */
	static final long HEAP_DO_JOGO = 6L << 30;
	/** O teto dos guardados por bytes: 10% do heap do jogo. */
	static final long TETO = HEAP_DO_JOGO / 10;

	@Test
	void aSomaDosOrcamentosFicaAbaixoDoTeto() {
		Rodovias r = new Rodovias(new Povoados(11, (x, z) -> false), (x, z) -> 64, (x0, z0, x1, z1) -> List.of(),
				(x, z) -> new double[] {0.35, 0.3, 0.2, 0.15});
		List<GuardadoPorBytes<Long, ?>> todos = new ArrayList<>(r.guardadosPorBytes());
		todos.addAll(Mobiliar.guardados());
		todos.addAll(Frota.guardados());
		assertEquals(13, todos.size(), "os guardados por bytes do jogo (um novo entra na soma e nesta conta)");
		Set<String> nomes = new HashSet<>();
		long soma = 0;
		StringBuilder lista = new StringBuilder();
		for (GuardadoPorBytes<Long, ?> g : todos) {
			assertTrue(nomes.add(g.nome()), "o nome repetido: " + g.nome());
			assertTrue(g.orcamento() > 0, g.nome());
			soma += g.orcamento();
			lista.append(String.format(Locale.ROOT, "; %s %d MB", g.nome(), g.orcamento() >> 20));
		}
		String linha = String.format(Locale.ROOT, "os %d guardados por bytes do jogo somam %d MB, o teto %d MB (10%% de %d GB)%s", todos.size(),
				soma >> 20, TETO >> 20, HEAP_DO_JOGO >> 30, lista);
		System.out.println("[medida] " + linha);
		assertTrue(soma <= TETO, linha);
	}
}
