package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.devilsden.criaturas.acoes.Acao;
import com.devilsden.criaturas.acoes.JeitoDasAcoes;
import com.devilsden.criaturas.acoes.LeitorDeAcoes;

/**
 * O JEITO DE CADA CRIATURA nas ações presas à fase (a V3; o conserto da revisão independente, 21/11/2026): o atordoado e o levantar espelham
 * pela semente, os dois do MESMO lado, e a amplitude do tremor varia pela semente (a lista da V3, §1: "nada com cara de padrão").
 */
class JeitoDasAcoesTest {
	@Test
	void oAtordoadoEOLevantarEspelhamPelaSementeDoMesmoLado() throws Exception {
		Map<String, Acao> acoes = EsqueletoDoPlano.acoes(null);
		Acao atordoado = acoes.get("atordoado");
		Acao levantar = acoes.get("levantar");
		assertNotNull(atordoado);
		assertNotNull(levantar);
		int espelhadas = 0;
		int n = 2000;
		for (long s = 1; s <= n; s++) {
			long semente = s * 0x9E3779B97F4A7C15L;
			boolean a = JeitoDasAcoes.espelhoNaFase(semente, atordoado);
			boolean l = JeitoDasAcoes.espelhoNaFase(semente, levantar);
			assertEquals(a, l, "a criatura cai e levanta do mesmo lado");
			assertEquals(a, JeitoDasAcoes.espelhoNaFase(semente, atordoado), "a mesma semente, o mesmo lado");
			if (a) {
				espelhadas++;
			}
		}
		System.out.printf(Locale.ROOT, "[V3] o atordoado e o levantar espelhados em %d de %d sementes (%.1f%%)%n", espelhadas, n, 100.0 * espelhadas / n);
		assertTrue(espelhadas > 0.35 * n && espelhadas < 0.65 * n, "os dois lados, cada um em ~1/2 das sementes: " + espelhadas);
	}

	@Test
	void aBaseEspelhaDoMesmoLadoQueAFase() throws Exception {
		Map<String, Acao> acoes = EsqueletoDoPlano.acoes(null);
		for (String nome : new String[] {"rastejar", "espera", "espera_baixa"}) {
			assertTrue(acoes.get(nome).espelhavel(), nome + " espelha: o fim do levantar emenda no rastejar do mesmo lado");
		}
		for (long s = 1; s <= 500; s++) {
			long semente = s * 0x9E3779B97F4A7C15L;
			assertEquals(JeitoDasAcoes.espelhoNaFase(semente, acoes.get("levantar")), JeitoDasAcoes.espelhoNaFase(semente, acoes.get("rastejar")));
		}
	}

	/** Só o desvio do tremor em torno da média escala: a queda fica inteira, a volta do laço não pula e a borda do levantar vai a 1. */
	@Test
	void soODesvioDoTremorEscalaEmVoltaDaMedia() throws Exception {
		Map<String, Acao> acoes = EsqueletoDoPlano.acoes(null);
		Acao at = acoes.get("atordoado");
		Acao lev = acoes.get("levantar");
		assertTrue(at.temTremor() && at.tremorEmLaco(), "o tremor do atordoado é a parte em laço");
		assertTrue(lev.temTremor() && !lev.tremorEmLaco(), "o do levantar é o começo");
		assertTrue(acoes.get("recuo").tremorEmLaco(), "o do recuo é a parte em laço");
		Acao media = JeitoDasAcoes.media(at);
		assertNotNull(media);
		float[] v = new float[3];
		for (float amp : new float[] {0.7F, 1.3F}) {
			// a queda (antes do tremor): fator 1
			assertEquals(1.0F, JeitoDasAcoes.fatorDoTremor(at, 0.2F, 0.2F, amp), 1e-6F);
			// o laço, depois da borda da entrada: o fator é a amplitude; o desvio de cada canal escala por ela, em volta da média
			double pior = 0.0;
			for (Map.Entry<String, Acao.Canais> e : at.ossos().entrySet()) {
				float[][] r = e.getValue().rotacao();
				if (r == null) {
					continue;
				}
				float[] m = media.ossos().get(e.getKey()).rotacao()[0];
				for (int i = 0; i <= 36; i++) {
					float t = at.tremorDe() + (at.tremorAte() - at.tremorDe()) * i / 36.0F;
					float f = JeitoDasAcoes.fatorDoTremor(at, t, t + 2.0F, amp);
					assertEquals(amp, f, 1e-6F);
					LeitorDeAcoes.avaliar(r, t, v);
					for (int k = 0; k < 3; k++) {
						double escalado = m[k + 1] * (1.0 - f) + v[k] * f;
						pior = Math.max(pior, Math.abs((escalado - m[k + 1]) - amp * (v[k] - m[k + 1])));
					}
				}
				// a volta do laço: o fim e o começo, escalados, são a mesma pose
				float[] a0 = new float[3];
				float[] a1 = new float[3];
				LeitorDeAcoes.avaliar(r, at.tremorDe(), a0);
				LeitorDeAcoes.avaliar(r, at.tremorAte(), a1);
				for (int k = 0; k < 3; k++) {
					assertEquals(m[k + 1] + amp * (a0[k] - m[k + 1]), m[k + 1] + amp * (a1[k] - m[k + 1]), 0.05F, "a volta do laço do " + e.getKey());
				}
			}
			assertTrue(pior < 1e-3, "o desvio escala pela amplitude: " + pior);
			// o levantar: a borda vai a 1 nas duas pontas do tremor (nada pula na entrada do empurrão)
			assertEquals(1.0F, JeitoDasAcoes.fatorDoTremor(lev, 0.0F, 0.0F, amp), 1e-6F);
			assertEquals(1.0F, JeitoDasAcoes.fatorDoTremor(lev, lev.tremorAte(), lev.tremorAte(), amp), 1e-6F);
			assertEquals(amp, JeitoDasAcoes.fatorDoTremor(lev, lev.tremorAte() / 2.0F, lev.tremorAte() / 2.0F, amp), 1e-6F);
			assertEquals(1.0F, JeitoDasAcoes.fatorDoTremor(lev, lev.tremorAte() + 0.1F, lev.tremorAte() + 0.1F, amp), 1e-6F);
		}
	}

	@Test
	void aAmplitudeDoTremorVariaPelaSemente() {
		float menor = Float.MAX_VALUE;
		float maior = -Float.MAX_VALUE;
		for (long s = 1; s <= 2000; s++) {
			float a = JeitoDasAcoes.amplitudeDoTremor(s * 0x9E3779B97F4A7C15L);
			menor = Math.min(menor, a);
			maior = Math.max(maior, a);
		}
		System.out.printf(Locale.ROOT, "[V3] a amplitude do tremor em 2.000 sementes: de %.3f a %.3f%n", menor, maior);
		assertTrue(menor >= 0.7F - 1e-6F && maior <= 1.3F + 1e-6F, "a faixa de 0,7 a 1,3");
		assertTrue(maior - menor > 0.5F, "a amplitude varia de verdade: de " + menor + " a " + maior);
	}
}
