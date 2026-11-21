package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.devilsden.criaturas.acoes.Acao;
import com.devilsden.criaturas.acoes.JeitoDasAcoes;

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
