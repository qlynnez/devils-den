package com.devilsden.ruinas.estatuas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.UUID;

import com.devilsden.ruinas.estatuas.EstatuasNoChunk.LeitorDoChunk;
import com.devilsden.ruinas.estatuas.EstatuasNoChunk.Tipo;

import org.junit.jupiter.api.Test;

/**
 * O PASSO DAS ESTÁTUAS, a conta pura (as criaturas novas, 04/12/2026; a especificação 08, 9.1, com a correção E1 da crítica). Sobre um chunk
 * de mentira (o {@link LeitorDoChunk}, só leitura: o passo não tem como pôr bloco): cada ponto nasce num chunk só, uma vez; o UUID é
 * determinístico, sem repetição em 10.000 pontos e com a versão 4; a busca fica dentro da faixa do ponto; sem apoio ou sem ar, nada (nada
 * flutuando); a outra entidade perto recusa. A prova de "nenhum bloco muda" no mundo de verdade é o GameTest {@code asEstatuasNaoMudamBloco}
 * do mod dev (o {@code ServerLevel} é um {@code WorldGenLevel}; os testes daqui rodam sem o Bootstrap do jogo).
 */
class EstatuasNoChunkTest {
	/** Um chunk de mentira: os blocos sólidos por (x, y, z), o resto ar; as entidades por posição. */
	static final class ChunkDeMentira implements LeitorDoChunk {
		final Set<Long> solidos = new HashSet<>();
		final Set<Long> entidades = new HashSet<>();
		int leituras;

		static long k(int x, int y, int z) {
			return ((long) x & 0x3FFFFFL) << 42 | ((long) z & 0x3FFFFFL) << 20 | (y & 0xFFFFFL);
		}

		@Override
		public boolean apoioFirme(int x, int y, int z) {
			this.leituras++;
			return this.solidos.contains(k(x, y, z));
		}

		@Override
		public boolean livre(int x, int y, int z) {
			this.leituras++;
			return !this.solidos.contains(k(x, y, z));
		}

		@Override
		public boolean ocupado(int x, int y, int z) {
			return this.entidades.contains(k(x, y, z));
		}
	}

	@Test
	void cadaPontoNumChunkSoUmaVez() {
		ChunkDeMentira c = new ChunkDeMentira();
		SplittableRandom r = new SplittableRandom(20261204L);
		List<PontoDeEstatua> pontos = new ArrayList<>();
		Set<Long> usadas = new HashSet<>();
		while (pontos.size() < 2000) {
			int x = r.nextInt(-200, 200);
			int z = r.nextInt(-200, 200);
			if (!usadas.add(ChunkDeMentira.k(x, 0, z))) {
				continue;
			}
			c.solidos.add(ChunkDeMentira.k(x, 69, z));
			pontos.add(new PontoDeEstatua(x, z, 60, 80, 0.0F));
		}
		Map<UUID, Integer> criadas = new HashMap<>();
		for (int cx = -14; cx < 14; cx++) {
			for (int cz = -14; cz < 14; cz++) {
				EstatuasNoChunk.colocar(1L, cx * 16, cz * 16, Tipo.GARGULA, pontos, c, (t, x, y, z, g, u) -> {
					assertEquals(70, y, "os pés em cima do apoio");
					criadas.merge(u, 1, Integer::sum);
					return true;
				});
			}
		}
		Set<Long> colunas = new HashSet<>();
		for (PontoDeEstatua p : pontos) {
			colunas.add(ChunkDeMentira.k(p.x(), 0, p.z()));
		}
		assertEquals(colunas.size(), criadas.size(), "cada coluna com apoio ganha uma estátua");
		for (int n : criadas.values()) {
			assertEquals(1, n, "a mesma estátua em dois chunks");
		}
	}

	@Test
	void oUuidEDeterministicoEUnico() {
		SplittableRandom r = new SplittableRandom(7L);
		Set<UUID> vistos = new HashSet<>();
		Set<Long> posicoes = new HashSet<>();
		while (posicoes.size() < 10_000) {
			int x = r.nextInt(-30_000, 30_000);
			int y = r.nextInt(-64, 320);
			int z = r.nextInt(-30_000, 30_000);
			if (!posicoes.add(ChunkDeMentira.k(x, y, z))) {
				continue;
			}
			for (Tipo t : Tipo.values()) {
				UUID u = EstatuasNoChunk.uuid(20261003L, x, y, z, t);
				assertEquals(u, EstatuasNoChunk.uuid(20261003L, x, y, z, t), "determinístico");
				assertEquals(4, u.version(), "a versão 4");
				assertEquals(2, u.variant(), "a variante IETF");
				assertTrue(vistos.add(u), "o UUID repetiu em " + x + " " + y + " " + z + " " + t);
			}
		}
		assertFalse(EstatuasNoChunk.uuid(1L, 5, 70, 5, Tipo.ANJO).equals(EstatuasNoChunk.uuid(2L, 5, 70, 5, Tipo.ANJO)), "a semente muda o UUID");
	}

	@Test
	void aBuscaFicaNaFaixaENadaFlutua() {
		ChunkDeMentira c = new ChunkDeMentira();
		// a coluna (3, 3): o apoio em 50 (fora da faixa) e em 90 (dentro); (4, 4): o apoio em 70 com um bloco em 72 (o anjo precisa de 3 de ar)
		c.solidos.add(ChunkDeMentira.k(3, 50, 3));
		c.solidos.add(ChunkDeMentira.k(3, 90, 3));
		c.solidos.add(ChunkDeMentira.k(4, 70, 4));
		c.solidos.add(ChunkDeMentira.k(4, 73, 4));
		assertEquals(91, EstatuasNoChunk.pes(c, new PontoDeEstatua(3, 3, 60, 100, 0F), 2));
		assertEquals(Integer.MIN_VALUE, EstatuasNoChunk.pes(c, new PontoDeEstatua(3, 3, 60, 85, 0F), 2), "abaixo da faixa não desce");
		assertEquals(71, EstatuasNoChunk.pes(c, new PontoDeEstatua(4, 4, 60, 72, 0F), Tipo.GARGULA.ar), "a gárgula cabe em 2 (o bloco de 73 fica acima da faixa)");
		assertEquals(Integer.MIN_VALUE, EstatuasNoChunk.pes(c, new PontoDeEstatua(4, 4, 60, 72, 0F), Tipo.ANJO.ar), "o anjo não cabe em 2");
		assertEquals(Integer.MIN_VALUE, EstatuasNoChunk.pes(c, new PontoDeEstatua(9, 9, 60, 80, 0F), 2), "sem apoio, nada");
		// a entidade perto recusa
		c.entidades.add(ChunkDeMentira.k(3, 91, 3));
		int n = EstatuasNoChunk.colocar(1L, 0, 0, Tipo.GARGULA, List.of(new PontoDeEstatua(3, 3, 60, 100, 0F)), c, (t, x, y, z, g, u) -> true);
		assertEquals(0, n, "a outra entidade perto");
	}

	@Test
	void aMarcaSoLigaNoMundoNovo() {
		assertTrue(MarcaDasEstatuas.ligaAoNascer(true, false), "o mundo novo");
		assertFalse(MarcaDasEstatuas.ligaAoNascer(true, true), "o save de antes desta versão");
		assertFalse(MarcaDasEstatuas.ligaAoNascer(false, false));
		assertFalse(MarcaDasEstatuas.ligaAoNascer(false, true));
	}
}
