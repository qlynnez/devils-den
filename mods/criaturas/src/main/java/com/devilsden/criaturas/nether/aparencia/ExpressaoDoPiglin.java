package com.devilsden.criaturas.nether.aparencia;

import com.devilsden.terra.NoiteDoNether;

/**
 * AS EXPRESSÕES DO PIGLIN (a retexturização, 03/12/2026; a especificação 06, seção 4.1, com as correções 6 e 7 dos críticos). A conta pura:
 * o estado, os ângulos-alvo da mandíbula (o {@code xRot}) e das sobrancelhas (o {@code zRot} a mais, para dentro +) e a suavização pelo
 * TEMPO (não pelo quadro: o mesmo em qualquer FPS).
 * <ul>
 * <li><b>calmo</b>: o padrão; a mandíbula no repouso do indivíduo + 0,03 · sen(t · 0,08), as sobrancelhas na base dele;
 * <li><b>agressivo</b>: o {@code isAggressive()} ou a pose de ataque/besta; a mandíbula escancarada 0,45 + 0,05 · sen(t · 0,9) (o tremor),
 * as sobrancelhas franzidas (+0,30). Vence o pânico;
 * <li><b>pânico</b>: a MESMA conta do servidor, {@code NoiteDoNether.emPanico(uuid.hashCode(), dayTime)} (o {@code FugaDoNether} das
 * Ruínas), só no mundo do ermo; vale também parado (o piglin escondido no abrigo continua com medo no rosto). A mandíbula 0,35 parado e
 * 0,45 correndo (o {@code walkAnimation.speed} ≥ 0,45, PROPOSTA); as sobrancelhas para cima (−0,35).
 * </ul>
 */
public final class ExpressaoDoPiglin {
	public enum Estado {
		CALMO, AGRESSIVO, PANICO
	}

	public static final float MANDIBULA_AGRESSIVO = 0.45F;
	public static final float MANDIBULA_PANICO = 0.35F;
	public static final float MANDIBULA_PANICO_CORRENDO = 0.45F;
	public static final float SOBRANCELHA_AGRESSIVO = 0.30F;
	public static final float SOBRANCELHA_PANICO = -0.35F;
	public static final float CORRENDO = 0.45F;
	/** A constante de tempo da suavização (em tiques): 1 − e^(−6/2) = 95% em 6 tiques. */
	public static final float TAU = 2.0F;
	public static final float MANDIBULA_MAX = 0.55F;
	public static final float SOBRANCELHA_MAX = 0.65F;

	private ExpressaoDoPiglin() {
	}

	public static Estado estado(boolean agressivo, boolean poseDeAtaque, boolean panico) {
		if (agressivo || poseDeAtaque) {
			return Estado.AGRESSIVO;
		}
		return panico ? Estado.PANICO : Estado.CALMO;
	}

	/** O pânico do rosto: só no ermo, e pela mesma conta do servidor. */
	public static boolean panico(int hashDoUuid, long dayTime, boolean ermo) {
		return ermo && NoiteDoNether.emPanico(hashDoUuid, dayTime);
	}

	public static float mandibula(Estado e, float repouso, float velocidade, float t) {
		float m = switch (e) {
			case CALMO -> repouso + 0.03F * (float) Math.sin(t * 0.08F);
			case AGRESSIVO -> MANDIBULA_AGRESSIVO + 0.05F * (float) Math.sin(t * 0.9F);
			case PANICO -> velocidade >= CORRENDO ? MANDIBULA_PANICO_CORRENDO : MANDIBULA_PANICO;
		};
		return Math.max(0F, Math.min(MANDIBULA_MAX, m));
	}

	/** O ângulo da sobrancelha (a base do indivíduo + o do estado), para dentro +. */
	public static float sobrancelha(Estado e, float base) {
		float s = base + switch (e) {
			case CALMO -> 0F;
			case AGRESSIVO -> SOBRANCELHA_AGRESSIVO;
			case PANICO -> SOBRANCELHA_PANICO;
		};
		return Math.max(-SOBRANCELHA_MAX, Math.min(SOBRANCELHA_MAX, s));
	}

	/** A suavização pelo tempo de um piglin (guardada pelo cliente, uma por entidade). */
	public static final class Suave {
		public float mandibula;
		public float sobrancelhaE;
		public float sobrancelhaD;
		public float ultimoT = Float.NaN;
		public Estado estado = Estado.CALMO;

		/** Anda em direção ao alvo: a fração 1 − e^(−Δt/τ), com Δt em tiques desde o último desenho. */
		public void seguir(float alvoM, float alvoE, float alvoD, float t) {
			if (Float.isNaN(this.ultimoT) || t < this.ultimoT || t - this.ultimoT > 200F) {
				this.mandibula = alvoM;
				this.sobrancelhaE = alvoE;
				this.sobrancelhaD = alvoD;
			} else {
				float a = fracao(t - this.ultimoT);
				this.mandibula += (alvoM - this.mandibula) * a;
				this.sobrancelhaE += (alvoE - this.sobrancelhaE) * a;
				this.sobrancelhaD += (alvoD - this.sobrancelhaD) * a;
			}
			this.ultimoT = t;
		}
	}

	public static float fracao(float dtTiques) {
		return dtTiques <= 0F ? 0F : 1F - (float) Math.exp(-dtTiques / TAU);
	}
}
