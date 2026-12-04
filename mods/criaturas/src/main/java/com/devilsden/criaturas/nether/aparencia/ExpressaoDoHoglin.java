package com.devilsden.criaturas.nether.aparencia;

/**
 * A BOCA DO HOGLIN (a retexturização, 03/12/2026; a especificação 06, seção 2.3). A conta pura: o estado e o ângulo da mandíbula (o
 * {@code xRot}: + abre para baixo).
 * <ul>
 * <li><b>calmo</b>: o padrão; a mandíbula no repouso do indivíduo (entreaberta: os dentes da frente aparecem) + 0,03 · sen(t · 0,07), a
 * respiração;
 * <li><b>agressivo</b>: o {@code isAggressive()}; a boca rosnando a 0,30 + 0,06 · sen(t · 0,8) (o tremor);
 * <li><b>golpe</b>: o golpe do jogo, pela MESMA conta do {@code HoglinModel} ({@code l = 1 − |10 − 2k| / 10}, com o k do
 * {@code getAttackAnimationRemainingTicks()}): a cabeça sobe (a do jogo) e a mandíbula escancara junto, até + 0,60 rad no meio do golpe.
 * Vence os outros dois.
 * </ul>
 * A troca entre o calmo e o agressivo se suaviza pelo tempo (a {@code ExpressaoDoPiglin.Suave}, τ = 2 tiques); o golpe soma por cima, sem
 * atraso (ele já é a curva do jogo, 10 tiques).
 */
public final class ExpressaoDoHoglin {
	public enum Estado {
		CALMO, AGRESSIVO, GOLPE
	}

	public static final float MANDIBULA_AGRESSIVO = 0.30F;
	public static final float GOLPE_EXTRA = 0.60F;
	public static final float MANDIBULA_MAX = 0.85F;

	private ExpressaoDoHoglin() {
	}

	/** A fração do golpe (0 a 1), a mesma do {@code HoglinModel.setupAnim}: o pico no tique 5 dos 10. */
	public static float golpe(int tiquesRestantes) {
		if (tiquesRestantes <= 0) {
			return 0F;
		}
		return Math.max(0F, 1.0F - Math.abs(10 - 2 * tiquesRestantes) / 10.0F);
	}

	public static Estado estado(boolean agressivo, float golpe) {
		if (golpe > 0F) {
			return Estado.GOLPE;
		}
		return agressivo ? Estado.AGRESSIVO : Estado.CALMO;
	}

	/** O alvo que se suaviza (sem o golpe): o calmo ou o agressivo. */
	public static float base(boolean agressivo, float repouso, float t) {
		return agressivo ? MANDIBULA_AGRESSIVO + 0.06F * (float) Math.sin(t * 0.8F) : repouso + 0.03F * (float) Math.sin(t * 0.07F);
	}

	/** O ângulo final: a base suavizada + o golpe, dentro de 0 a 0,85 rad. */
	public static float mandibula(float baseSuavizada, float golpe) {
		return Math.max(0F, Math.min(MANDIBULA_MAX, baseSuavizada + GOLPE_EXTRA * golpe));
	}
}
