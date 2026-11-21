package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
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

	/**
	 * Só o desvio do tremor em torno do FUNDO escala: a queda fica inteira; na volta do laço, o escalado pula só o que a ação assada pula
	 * (nenhum pulo próprio); a deriva do recuo (o corpo que se afasta das mãos plantadas: os alvos, sem tremor) fica inteira; o tremor muda de
	 * verdade; e a borda do levantar vai a 1.
	 */
	@Test
	void soODesvioDoTremorEscalaEmVoltaDoFundo() throws Exception {
		Map<String, Acao> acoes = EsqueletoDoPlano.acoes(null);
		Acao at = acoes.get("atordoado");
		Acao lev = acoes.get("levantar");
		Acao rec = acoes.get("recuo");
		assertTrue(at.temTremor() && at.tremorEmLaco(), "o tremor do atordoado é a parte em laço");
		assertTrue(lev.temTremor() && !lev.tremorEmLaco(), "o do levantar é o começo");
		assertTrue(rec.temTremor() && rec.tremorEmLaco(), "o do recuo é a parte em laço");
		for (float amp : new float[] {0.7F, 1.3F}) {
			// a queda (antes do tremor): fator 1
			assertEquals(1.0F, JeitoDasAcoes.fatorDoTremor(at, 0.2F, 0.2F, amp), 1e-6F);
			for (Acao a : new Acao[] {at, rec}) {
				Acao fundo = JeitoDasAcoes.media(a);
				assertNotNull(fundo);
				// a parte em laço, depois da borda da entrada: o fator é a amplitude, nas pontas também (a volta não muda o fator)
				for (int i = 0; i <= 36; i++) {
					float t = a.tremorDe() + (a.tremorAte() - a.tremorDe()) * i / 36.0F;
					assertEquals(amp, JeitoDasAcoes.fatorDoTremor(a, t, t + 2.0F, amp), 1e-6F);
				}
				double efeito = 0.0;
				for (Map.Entry<String, float[][][]> e : canais(a, fundo).entrySet()) {
					float[][] canal = e.getValue()[0];
					float[][] doFundo = e.getValue()[1];
					boolean alvo = e.getKey().startsWith("alvo ");
					// a volta do laço: o escalado pula o mesmo que a ação assada (o fundo pula junto)
					float[] cru0 = new float[3];
					float[] cru1 = new float[3];
					LeitorDeAcoes.avaliar(canal, a.tremorDe(), cru0);
					LeitorDeAcoes.avaliar(canal, a.tremorAte(), cru1);
					float[] e0 = escalado(canal, doFundo, a.tremorDe(), amp);
					float[] e1 = escalado(canal, doFundo, a.tremorAte(), amp);
					for (int k = 0; k < 3; k++) {
						assertEquals(cru1[k] - cru0[k], e1[k] - e0[k], 2e-3F, "a volta do laço de " + a.nome() + ", " + e.getKey());
					}
					float[] cru = new float[3];
					for (int i = 0; i <= 48; i++) {
						float t = a.tremorDe() + (a.tremorAte() - a.tremorDe()) * i / 48.0F;
						LeitorDeAcoes.avaliar(canal, t, cru);
						float[] es = escalado(canal, doFundo, t, amp);
						for (int k = 0; k < 3; k++) {
							double d = Math.abs(es[k] - cru[k]);
							if (alvo && a == rec) {
								assertTrue(d < 0.1, "a deriva do recuo fica inteira: " + e.getKey() + " " + d + " px");
							} else if (!alvo) {
								efeito = Math.max(efeito, d);
							}
						}
					}
				}
				System.out.printf(Locale.ROOT, "[V3] %s, a amplitude %.1f: o tremor muda até %.2f° em volta do fundo%n", a.nome(), amp, efeito);
				assertTrue(efeito > 1.0, "o tremor de " + a.nome() + " muda de verdade: " + efeito);
			}
			// o levantar: a borda vai a 1 nas duas pontas do tremor (nada pula na entrada do empurrão)
			assertEquals(1.0F, JeitoDasAcoes.fatorDoTremor(lev, 0.0F, 0.0F, amp), 1e-6F);
			assertEquals(1.0F, JeitoDasAcoes.fatorDoTremor(lev, lev.tremorAte(), lev.tremorAte(), amp), 1e-6F);
			assertEquals(amp, JeitoDasAcoes.fatorDoTremor(lev, lev.tremorAte() / 2.0F, lev.tremorAte() / 2.0F, amp), 1e-6F);
			assertEquals(1.0F, JeitoDasAcoes.fatorDoTremor(lev, lev.tremorAte() + 0.1F, lev.tremorAte() + 0.1F, amp), 1e-6F);
		}
	}

	/**
	 * O LAÇO QUE FECHA NAS PONTAS (o pedido do integrador, 21/11/2026): na parte em laço (o recuo e o atordoado), cada canal e cada alvo
	 * acaba igual ao começo, e a volta não pula; no recuo, as mãos e os pés ficam parados no laço (antes andavam ~6 px em relação à raiz e
	 * pulavam ~6 px na volta e, outra vez, quando a marca acabava depois de uma volta e o tempo ia ao fim da ação).
	 */
	@Test
	void oLacoDoRecuoFechaNasPontas() throws Exception {
		Map<String, Acao> acoes = EsqueletoDoPlano.acoes(null);
		for (String nome : new String[] {"recuo", "atordoado"}) {
			Acao a = acoes.get(nome);
			assertTrue(a.temLacoNoFim(), nome + " tem a parte em laço no fim");
			double pior = 0.0;
			String onde = "";
			float[] v0 = new float[3];
			float[] v1 = new float[3];
			for (Map.Entry<String, float[][]> e : canaisDe(a).entrySet()) {
				LeitorDeAcoes.avaliar(e.getValue(), a.lacoDe(), v0);
				LeitorDeAcoes.avaliar(e.getValue(), a.lacoAte(), v1);
				for (int k = 0; k < 3; k++) {
					if (Math.abs(v1[k] - v0[k]) > pior) {
						pior = Math.abs(v1[k] - v0[k]);
						onde = e.getKey();
					}
				}
			}
			System.out.printf(Locale.ROOT, "[V3] a volta do laço de %s: o maior pulo %.3f (%s)%n", nome, pior, onde);
			assertTrue(pior <= 0.01, "a volta do laço de " + nome + " pula " + pior + " em " + onde);
		}
		// o recuo: as mãos e os pés parados no laço (a marca que acaba depois de uma volta leva o tempo ao fim da ação: nada pula)
		Acao rec = acoes.get("recuo");
		double anda = 0.0;
		float[] fim = new float[3];
		float[] v = new float[3];
		for (Map.Entry<String, float[][]> e : rec.alvos().entrySet()) {
			LeitorDeAcoes.avaliar(e.getValue(), rec.lacoAte(), fim);
			for (int i = 0; i <= 56; i++) {
				LeitorDeAcoes.avaliar(e.getValue(), rec.lacoDe() + (rec.lacoAte() - rec.lacoDe()) * i / 56.0F, v);
				for (int k = 0; k < 3; k++) {
					anda = Math.max(anda, Math.abs(v[k] - fim[k]));
				}
			}
		}
		System.out.printf(Locale.ROOT, "[V3] as mãos e os pés no laço do recuo: no máximo %.3f px do fim%n", anda);
		assertTrue(anda <= 0.5, "as mãos e os pés do recuo andam " + anda + " px dentro do laço");
	}

	/** Os canais da ação: a rotação e a posição de cada osso, e cada alvo. */
	private static Map<String, float[][]> canaisDe(Acao a) {
		Map<String, float[][]> m = new LinkedHashMap<>();
		for (Map.Entry<String, Acao.Canais> e : a.ossos().entrySet()) {
			if (e.getValue().rotacao() != null) {
				m.put(e.getKey() + "/rotacao", e.getValue().rotacao());
			}
			if (e.getValue().posicao() != null) {
				m.put(e.getKey() + "/posicao", e.getValue().posicao());
			}
		}
		for (Map.Entry<String, float[][]> e : a.alvos().entrySet()) {
			m.put("alvo " + e.getKey(), e.getValue());
		}
		return m;
	}

	/** Os canais da ação com os do fundo: a rotação e a posição de cada osso, e cada alvo. */
	private static Map<String, float[][][]> canais(Acao a, Acao fundo) {
		Map<String, float[][][]> m = new LinkedHashMap<>();
		for (Map.Entry<String, Acao.Canais> e : a.ossos().entrySet()) {
			Acao.Canais f = fundo.ossos().get(e.getKey());
			if (e.getValue().rotacao() != null) {
				m.put(e.getKey() + "/rotacao", new float[][][] {e.getValue().rotacao(), f.rotacao()});
			}
			if (e.getValue().posicao() != null) {
				m.put(e.getKey() + "/posicao", new float[][][] {e.getValue().posicao(), f.posicao()});
			}
		}
		for (Map.Entry<String, float[][]> e : a.alvos().entrySet()) {
			m.put("alvo " + e.getKey(), new float[][][] {e.getValue(), fundo.alvos().get(e.getKey())});
		}
		return m;
	}

	/** O escalado no tempo t: o fundo mais o desvio × f (o que o jogo soma). */
	private static float[] escalado(float[][] canal, float[][] doFundo, float t, float f) {
		float[] v = new float[3];
		float[] m = new float[3];
		LeitorDeAcoes.avaliar(canal, t, v);
		LeitorDeAcoes.avaliar(doFundo, t, m);
		return new float[] {m[0] + f * (v[0] - m[0]), m[1] + f * (v[1] - m[1]), m[2] + f * (v[2] - m[2])};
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
