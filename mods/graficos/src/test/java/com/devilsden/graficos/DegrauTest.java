package com.devilsden.graficos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

/**
 * Os 5 degraus válidos (a G3, 21/11/2026): a tabela da 2.4 do plano da Alpha, a ordem do mais básico ao mais realista, a distância de desenho
 * que nunca esconde a criatura (6 chunks = 96 blocos, ChunkMap.java:1390), os fatores do Desenho que dão os blocos da tabela.
 */
class DegrauTest {
	/** As distâncias de hoje dos desenhistas (CarroRenderer.java:56-57; o FiosRenderer nos postes; o CancelaRenderer). */
	private static final int VEICULO = 128;
	private static final int AVIAO = 256;
	private static final int FIOS = 128;
	private static final int CANCELA = 96;

	@Test
	void osCincoNaOrdemDoMaisBasicoAoMaisRealista() {
		assertEquals(List.of(Degrau.MINIMO, Degrau.BAIXO, Degrau.MEDIO, Degrau.ALTO, Degrau.ULTRA), List.of(Degrau.values()));
		int chunks = 0;
		int transicao = -1;
		for (Degrau d : Degrau.values()) {
			assertTrue(d.chunks > chunks, d + ": a distância sobe de degrau em degrau");
			assertTrue(d.transicaoDeBiomas >= transicao, d + ": a transição de biomas não desce");
			assertTrue(d.transicaoDeBiomas >= 0 && d.transicaoDeBiomas <= 7, d + ": a transição de biomas na faixa do jogo (0 a 7)");
			chunks = d.chunks;
			transicao = d.transicaoDeBiomas;
		}
	}

	@Test
	void aDistanciaNuncaEscondeACriatura() {
		// o servidor só manda uma entidade até viewDistance × 16 blocos (ChunkMap.java:1390); a criatura é vista a 96 (Visao.DISTANCIA, a V0)
		assertEquals(6, Degrau.CHUNKS_MINIMOS);
		for (Degrau d : Degrau.values()) {
			assertTrue(d.chunks >= Degrau.CHUNKS_MINIMOS, d + ": nunca abaixo de 6 chunks");
			assertTrue(d.chunks * 16 >= 96, d + ": a criatura vista a 96 blocos");
			assertTrue(d.chunks <= 16, d + ": dentro da faixa de qualquer máquina (16 sem 64 bits, Options.java:1031)");
		}
	}

	@Test
	void aTabelaDa24() {
		int[] chunks = {6, 8, 10, 12, 16};
		String[] perfis = {null, "BAIXO", "MEDIO", "ALTO", "ULTRA"};
		int[] veiculos = {64, 96, 128, 128, 160};
		int[] avioes = {128, 160, 256, 256, 256};
		int[] fios = {64, 96, 128, 128, 256};
		for (Degrau d : Degrau.values()) {
			int i = d.ordinal();
			assertEquals(chunks[i], d.chunks, d + ": os chunks");
			assertEquals(perfis[i], d.perfil, d + ": o perfil do shader");
			assertEquals(veiculos[i], (int) Math.round(VEICULO * d.fatorVeiculo), d + ": os veículos");
			assertEquals(avioes[i], (int) Math.round(AVIAO * d.fatorAviao), d + ": os aviões");
			assertEquals(fios[i], (int) Math.round(FIOS * d.fatorFios), d + ": os fios");
			assertEquals(d.fatorVeiculo, d.fatorCancela, d + ": a cancela segue os veículos");
			for (double f : new double[] {d.fatorVeiculo, d.fatorAviao, d.fatorFios, d.fatorCancela}) {
				assertTrue(f >= 0.25 && f <= 4.0, d + ": o fator dentro dos limites do Desenho (0,25 a 4)");
			}
			assertTrue(CANCELA * d.fatorCancela >= 48, d + ": a cancela a 48 blocos ou mais");
		}
		assertEquals(Degrau.Graficos.RAPIDOS, Degrau.MINIMO.graficos);
		assertEquals(Degrau.Particulas.MINIMAS, Degrau.MINIMO.particulas);
		assertEquals(Degrau.Nuvens.NAO, Degrau.MINIMO.nuvens);
		assertEquals(Degrau.Particulas.REDUZIDAS, Degrau.BAIXO.particulas);
		assertEquals(Degrau.Nuvens.RAPIDAS, Degrau.MEDIO.nuvens);
		assertEquals(Degrau.Nuvens.DETALHADAS, Degrau.ALTO.nuvens);
		assertFalse(Degrau.BAIXO.sombrasDasEntidades);
		assertTrue(Degrau.MEDIO.sombrasDasEntidades);
		assertEquals(Degrau.Qualidade.RAPIDA, Degrau.MINIMO.chuva);
		assertEquals(Degrau.Qualidade.DETALHADA, Degrau.BAIXO.chuva);
		assertEquals(Degrau.Qualidade.RAPIDA, Degrau.BAIXO.folhas);
		assertEquals(Degrau.Qualidade.DETALHADA, Degrau.MEDIO.folhas);
		assertFalse(Degrau.MINIMO.vinheta);
		assertTrue(Degrau.BAIXO.vinheta);
	}

	@Test
	void soOMinimoSemShaderESoOUltraPedePlacaForte() {
		assertFalse(Degrau.MINIMO.comShader());
		assertNull(Degrau.MINIMO.perfil);
		for (Degrau d : Degrau.values()) {
			assertEquals(d != Degrau.MINIMO, d.comShader(), d + ": o shader");
			assertEquals(d == Degrau.ULTRA, d.pedePlacaForte(), d + ": o aviso da placa forte");
		}
		assertEquals(Degrau.BAIXO, Degrau.PADRAO);
	}

	@Test
	void oNomeComOuSemAcento() {
		assertEquals(Optional.of(Degrau.MEDIO), Degrau.porNome("Médio"));
		assertEquals(Optional.of(Degrau.MEDIO), Degrau.porNome("medio"));
		assertEquals(Optional.of(Degrau.MINIMO), Degrau.porNome(" MÍNIMO "));
		assertEquals(Optional.of(Degrau.ULTRA), Degrau.porNome("ultra"));
		assertEquals(Optional.empty(), Degrau.porNome("épico"));
		assertEquals(Optional.empty(), Degrau.porNome(null));
		for (Degrau d : Degrau.values()) {
			assertEquals("devilsden_graficos.degrau." + d.nome, d.chave());
			assertEquals(Optional.of(d), Degrau.porNome(d.nome));
		}
	}
}
