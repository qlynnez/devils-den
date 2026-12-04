package com.devilsden.criaturas.novas.gargula;

import net.minecraft.world.phys.Vec3;

/**
 * A CONTA DO PLANAR DA GÁRGULA (as criaturas novas, 04/12/2026; a especificação 08, 3.4 com a correção A7), pura e testada sem o jogo
 * ({@code ContaDoPlanarTest}): a velocidade de um tique, do ponto onde ela está ao destino.
 * <ul>
 * <li>a descida de até {@value ParametrosDaGargula#DESCIDA_MAXIMA}°: em linha reta ao destino;</li>
 * <li>a queda maior que a distância × tan 70° (o poleiro alto, o alvo perto do pé do prédio): a ESPIRAL, rente à fachada, no raio do
 * indivíduo (3 a 5) em volta do eixo do alvo, descendo a 70° até a altura do alvo + {@value ParametrosDaGargula#ESPIRAL_ACIMA}; dali, reta;</li>
 * <li>o módulo é sempre a velocidade pedida.</li>
 * </ul>
 */
public final class ContaDoPlanar {
	private ContaDoPlanar() {
	}

	/** A descida (graus) do ponto ao destino: 0 no plano, 90 a prumo; negativa subindo. */
	public static double descida(Vec3 de, Vec3 ate) {
		double h = Math.hypot(ate.x - de.x, ate.z - de.z);
		return Math.toDegrees(Math.atan2(de.y - ate.y, h));
	}

	/** Espiral ou reta? */
	public static boolean emEspiral(Vec3 de, Vec3 ate) {
		return de.y > ate.y + ParametrosDaGargula.ESPIRAL_ACIMA && descida(de, ate) > ParametrosDaGargula.DESCIDA_MAXIMA;
	}

	/** A velocidade de um tique (módulo {@code v}). */
	public static Vec3 passo(Vec3 de, Vec3 ate, double v, double raio, boolean horario) {
		if (!emEspiral(de, ate)) {
			Vec3 d = ate.subtract(de);
			double n = d.length();
			return n < 1.0E-6 ? Vec3.ZERO : d.scale(v / n);
		}
		double rx = de.x - ate.x;
		double rz = de.z - ate.z;
		double h = Math.hypot(rx, rz);
		if (h < 1.0E-3) {
			rx = 1.0;
			rz = 0.0;
			h = 1.0;
		}
		rx /= h;
		rz /= h;
		double s = horario ? 1.0 : -1.0;
		double tx = -rz * s;
		double tz = rx * s;
		// a correção do raio: para fora quando dentro, para dentro quando fora
		double k = Math.max(-1.0, Math.min(1.0, (raio - h) / raio));
		double hx = tx + rx * k;
		double hz = tz + rz * k;
		double hn = Math.hypot(hx, hz);
		double ang = Math.toRadians(ParametrosDaGargula.DESCIDA_MAXIMA);
		double vh = v * Math.cos(ang);
		return new Vec3(hx / hn * vh, -v * Math.sin(ang), hz / hn * vh);
	}

	/** O yaw do jogo (graus) para olhar na direção (dx, dz): o olhar do mob é (−sen yaw, cos yaw). */
	public static float yaw(double dx, double dz) {
		return (float) Math.toDegrees(Math.atan2(-dx, dz));
	}
}
