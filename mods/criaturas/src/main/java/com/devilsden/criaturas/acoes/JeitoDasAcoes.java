package com.devilsden.criaturas.acoes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * O JEITO DE CADA CRIATURA nas ações (a V3; o conserto da revisão independente, 21/11/2026): o LADO e a AMPLITUDE DO TREMOR pela semente
 * (a lista da V3, §1: "nada com cara de padrão").
 * <p>
 * <b>O lado</b> ({@link #canhota}): uma decisão FIXA da criatura (um sal, sem o tique), a mesma em TODA ação espelhável
 * ({@link #espelhoDoLado}): as presas à fase (o sair da terra, o enterrar, o atordoado, o levantar), as de evento (o bote, o aviso...), o de
 * pé, a base (o rastejar e as esperas) e o debater. Toda ação sai da base e volta a ela do mesmo lado: a emenda não abre o espelho (a cabeça
 * de −25° a +25° em Y, o broto_1 62°). A revisão achou: as ações presas à fase nunca espelhavam, e toda criatura desabava com a cabeça e os
 * braços do mesmo lado; a 2ª onda (o N12, 21/11/2026) achou a emenda aberta no fim do sair da terra e no começo do enterrar das canhotas
 * (eles não espelhavam e a base, sim). As de evento espelhavam por evento, e a emenda abria em metade dos eventos: agora seguem o lado.
 * <p>
 * <b>A amplitude do tremor</b> ({@link #amplitudeDoTremor}, × 0,7 a 1,3): só o DESVIO da parte do tremor em torno do FUNDO dela escala
 * ({@link #media}: a reta entre as pontas da parte mais a média do resto; a média, na parte que fecha nas pontas, como o atordoado e o
 * recuo; numa parte com deriva, a reta a segue); a pose da queda e a deriva ficam inteiras (o peso do {@code animate} escalaria a pose
 * toda: a criatura cairia menos). No jogo, pela soma do {@code KeyframeAnimations}: o fundo × (1 − f) mais a ação × f, no mesmo tempo ({@link #fatorDoTremor}).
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

	/**
	 * A criatura é "canhota": TODA ação espelhável toca espelhada (as 16: as presas à fase, as de evento, o de pé, a base e o debater; o
	 * {@link #espelhoDoLado}). Metade das sementes, fixo por criatura.
	 */
	public static boolean canhota(long semente) {
		return (Passada.mistura(semente ^ SAL_LADO) & 1L) == 1L;
	}

	/**
	 * O espelho da ação: o lado da criatura, se a ação espelha. Vale para TODA ação (as presas à fase, as de evento, o de pé, a base, o
	 * debater): todas saem da base e voltam a ela do mesmo lado.
	 */
	public static boolean espelhoDoLado(long semente, Acao acao) {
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
	 * O FUNDO da parte do tremor, em volta do qual o tremor desvia: em cada canal (e cada alvo), a RETA entre as pontas da parte
	 * ({@code tremorDe} e {@code tremorAte}) mais a média do que sobra, amostrada a {@link #QPS} nos tempos da própria ação (o jogo toca o
	 * fundo no tempo dela). Na parte que fecha nas pontas (o atordoado e o recuo: o fim igual ao começo), a reta é plana e o fundo é a média;
	 * numa parte com deriva, a reta a segue, e a deriva fica inteira. Nas pontas, o fundo pula o mesmo que a ação: na volta do laço, o
	 * escalado pula só o que a ação assada pula. Os valores são o Euler desenrolado do assado (perto um do outro: a reta e a média valem).
	 * Null sem a parte do tremor.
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
		return new Acao(a.nome() + "#fundo", a.tremorAte(), false, -1.0F, -1.0F, List.of(), 0.0F, 0.0F, a.cabecaLivre(), a.apoios(), false, a.soma(),
				ossos, alvos, a.ikDosAlvos(), -1.0F, -1.0F);
	}

	private static float[][] mediaDe(float[][] chaves, Acao a, int n) {
		if (chaves == null) {
			return null;
		}
		float de = a.tremorDe();
		float ate = a.tremorAte();
		float[] v0 = new float[3];
		float[] v1 = new float[3];
		float[] v = new float[3];
		LeitorDeAcoes.avaliar(chaves, de, v0);
		LeitorDeAcoes.avaliar(chaves, ate, v1);
		double[] resto = new double[3];
		for (int i = 0; i < n; i++) {
			float u = (float) i / (n - 1);
			LeitorDeAcoes.avaliar(chaves, i == n - 1 ? ate : de + (ate - de) * u, v);
			for (int k = 0; k < 3; k++) {
				resto[k] += v[k] - (v0[k] + (v1[k] - v0[k]) * u);
			}
		}
		float[][] saida = new float[n][4];
		for (int i = 0; i < n; i++) {
			float u = (float) i / (n - 1);
			saida[i][0] = i == n - 1 ? ate : de + (ate - de) * u;
			for (int k = 0; k < 3; k++) {
				saida[i][k + 1] = (float) (v0[k] + (v1[k] - v0[k]) * u + resto[k] / n);
			}
		}
		return saida;
	}
}
