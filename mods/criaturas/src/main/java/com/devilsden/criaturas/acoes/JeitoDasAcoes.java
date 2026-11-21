package com.devilsden.criaturas.acoes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * O JEITO DE CADA CRIATURA nas ações (a V3; o conserto da revisão independente, 21/11/2026): o LADO e a AMPLITUDE DO TREMOR pela semente
 * (a lista da V3, §1: "nada com cara de padrão").
 * <p>
 * <b>O lado</b> ({@link #canhota}): uma decisão FIXA da criatura (um sal, sem o tique), a mesma no atordoado e no levantar (ela cai e levanta
 * do mesmo lado) e na base (o rastejar e as esperas: o fim do levantar emenda no rastejar do mesmo lado). A revisão achou: as ações presas à
 * fase nunca espelhavam, e toda criatura desabava com a cabeça e os braços do mesmo lado. As ações de evento (o bote, o aviso...) seguem
 * espelhando por semente e por evento (a mesma criatura varia o lado do bote).
 * <p>
 * <b>A amplitude do tremor</b> ({@link #amplitudeDoTremor}, × 0,7 a 1,3): só o DESVIO da parte do tremor em torno da MÉDIA dela escala; a
 * pose da queda fica inteira (o peso do {@code animate} escalaria a pose toda: a criatura cairia menos). No jogo, pela soma do
 * {@code KeyframeAnimations}: a média × (1 − f) mais a ação × f ({@link #media}, {@link #fatorDoTremor}).
 */
public final class JeitoDasAcoes {
	public static final long SAL_LADO = 0xA1FA_0309L;
	public static final long SAL_TREMOR = 0xA1FA_030AL;
	public static final float TREMOR_MINIMO = 0.7F;
	public static final float TREMOR_MAXIMO = 1.3F;
	/** A borda (s) em que o fator do tremor vai a 1: na entrada da parte e, na parte que não é laço, na saída (nada pula). */
	public static final float BORDA = 0.08F;
	/** Os quadros por segundo da média (os do assado). */
	public static final float QPS = 24.0F;

	private JeitoDasAcoes() {
	}

	/** A criatura é "canhota": as ações presas à fase e a base tocam espelhadas. Metade das sementes, fixo por criatura. */
	public static boolean canhota(long semente) {
		return (Passada.mistura(semente ^ SAL_LADO) & 1L) == 1L;
	}

	/** O espelho da ação presa à fase (o atordoado, o levantar; a base): o lado da criatura, se a ação espelha. */
	public static boolean espelhoNaFase(long semente, Acao acao) {
		return acao.espelhavel() && canhota(semente);
	}

	/** A amplitude do tremor da criatura: × 0,7 a 1,3. */
	public static float amplitudeDoTremor(long semente) {
		return (float) (TREMOR_MINIMO + (TREMOR_MAXIMO - TREMOR_MINIMO) * Passada.fracao(semente, SAL_TREMOR));
	}

	/**
	 * O fator do desvio do tremor no tempo {@code t} da ação (o já dobrado no laço) e {@code decorrido} segundos depois do começo: 1 fora da
	 * parte do tremor; a amplitude dentro, indo a 1 numa {@link #BORDA} na 1ª entrada e, na parte que não é laço, também na saída. Na parte em
	 * laço a volta não pula: o fim e o começo são a mesma pose, com o mesmo desvio.
	 */
	public static float fatorDoTremor(Acao a, float t, float decorrido, float amplitude) {
		if (!a.temTremor() || t < a.tremorDe() - 1e-6F || t > a.tremorAte() + 1e-6F) {
			return 1.0F;
		}
		float w = Math.min(1.0F, Math.max(0.0F, (decorrido - a.tremorDe()) / BORDA));
		if (!a.tremorEmLaco()) {
			w = Math.min(w, Math.min(1.0F, Math.max(0.0F, (t - a.tremorDe()) / BORDA)));
			w = Math.min(w, Math.min(1.0F, Math.max(0.0F, (a.tremorAte() - t) / BORDA)));
		}
		return 1.0F + (amplitude - 1.0F) * w;
	}

	/**
	 * A POSE MÉDIA da parte do tremor: cada canal (e cada alvo) amostrado a {@link #QPS} de {@code tremorDe} a {@code tremorAte} e a média dos
	 * três números, num quadro-chave só no tempo 0 (os valores do tremor são o Euler desenrolado: perto um do outro, a média é a pose do
	 * meio). Null sem a parte do tremor.
	 */
	public static Acao media(Acao a) {
		if (!a.temTremor()) {
			return null;
		}
		int n = Math.max(2, Math.round((a.tremorAte() - a.tremorDe()) * QPS) + 1);
		Map<String, Acao.Canais> ossos = new LinkedHashMap<>();
		for (Map.Entry<String, Acao.Canais> e : a.ossos().entrySet()) {
			Acao.Canais c = e.getValue();
			ossos.put(e.getKey(), new Acao.Canais(mediaDe(c.rotacao(), a, n), mediaDe(c.posicao(), a, n)));
		}
		Map<String, float[][]> alvos = new LinkedHashMap<>();
		for (Map.Entry<String, float[][]> e : a.alvos().entrySet()) {
			alvos.put(e.getKey(), mediaDe(e.getValue(), a, n));
		}
		return new Acao(a.nome() + "#media", 0.0F, false, -1.0F, -1.0F, List.of(), 0.0F, 0.0F, a.cabecaLivre(), a.apoios(), false, a.soma(), ossos,
				alvos, a.ikDosAlvos(), -1.0F, -1.0F);
	}

	private static float[][] mediaDe(float[][] chaves, Acao a, int n) {
		if (chaves == null) {
			return null;
		}
		float[] v = new float[3];
		double[] soma = new double[3];
		for (int i = 0; i < n; i++) {
			float t = a.tremorDe() + (a.tremorAte() - a.tremorDe()) * i / (n - 1);
			LeitorDeAcoes.avaliar(chaves, t, v);
			soma[0] += v[0];
			soma[1] += v[1];
			soma[2] += v[2];
		}
		return new float[][] {{0.0F, (float) (soma[0] / n), (float) (soma[1] / n), (float) (soma[2] / n)}};
	}
}
