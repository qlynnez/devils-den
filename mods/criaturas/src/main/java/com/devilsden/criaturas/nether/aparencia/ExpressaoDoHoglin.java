package com.devilsden.criaturas.nether.aparencia;

/**
 * A BOCA DO HOGLIN (a retexturização, 03/12/2026; a especificação 06, seção 2.3). A conta pura: o estado e o ângulo da mandíbula (o
 * {@code xRot}: + abre para baixo).
 * <ul>
 * <li><b>calmo</b>: o padrão; a mandíbula no repouso do indivíduo (entreaberta: os dentes da frente aparecem) + 0,03 · sen(t · 0,07), a
 * respiração;
 * <li><b>agressivo</b>: o {@code isAggressive()}; a boca escancarada, rosnando, a 0,52 + 0,06 · sen(t · 0,8) (o tremor). Era 0,30 até
 * 04/12/2026: contra os 0,06 a 0,22 do repouso, a foto do agressivo saía igual à do calmo (a correção 1 do crítico de arte); o hoglin que
 * carrega contra o jogador é o que ele mais vê;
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

	public static final float MANDIBULA_AGRESSIVO = 0.52F;
	/** A cabeça do jogo em repouso ({@code HoglinModel.DEFAULT_HEAD_X_ROT}, 0,87 rad: o focinho 50° para baixo). */
	public static final float CABECA_REPOUSO = 0.87266463F;
	/**
	 * A cabeça do agressivo (04/12/2026): com a cabeça baixa do jogo, a mandíbula abre para trás, para o peito, e o focinho a esconde de
	 * quem está na frente (medido nas fotos: o calmo e o agressivo saíam iguais de frente, com 0,30 e com 0,52). No agressivo a cabeça sobe
	 * para 0,45 rad (o focinho 26° para baixo) e a boca aberta fica de frente para o jogador. O golpe do jogo continua por cima.
	 */
	public static final float CABECA_AGRESSIVO = 0.45F;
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

	/** A cabeça (o {@code xRot}): a do repouso ou a do agressivo (levanta de 0 a 1, suavizado), e o golpe do jogo por cima (l de 0 a 1). */
	public static float cabeca(float levanta, float l) {
		float base = CABECA_REPOUSO + (CABECA_AGRESSIVO - CABECA_REPOUSO) * levanta;
		return base + ((float) (-Math.PI / 9) - base) * l;
	}

	/** O ângulo final: a base suavizada + o golpe, dentro de 0 a 0,85 rad. */
	public static float mandibula(float baseSuavizada, float golpe) {
		return Math.max(0F, Math.min(MANDIBULA_MAX, baseSuavizada + GOLPE_EXTRA * golpe));
	}
}
