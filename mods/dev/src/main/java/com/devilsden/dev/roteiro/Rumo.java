package com.devilsden.dev.roteiro;

import java.util.List;
import java.util.function.ToIntFunction;

/**
 * As contas de direção dos passos de movimento ({@code andar}, {@code correr}, {@code olhar}) e do jogador de teste (a E1 da Alpha,
 * 19/11/2026). Os ângulos são os do jogo, os mesmos do {@code /tp} e do {@code /dd ir}: yaw 0 é o sul (+Z), 90 o oeste (-X), -90 o leste
 * (+X), 180 o norte (-Z); pitch -90 é o céu, 90 o chão. Lógica pura, sem Minecraft: testada pelo {@code RoteiroTest}.
 */
public final class Rumo {
	/** As direções do passo andar/correr: a tecla segurada em relação a onde o jogador olha (W, S, A, D). */
	public static final List<String> DIRECOES = List.of("frente", "tras", "esquerda", "direita");
	/** Os desvios da fuga, do "para longe" para os lados: o jogador de teste tenta nesta ordem. */
	private static final float[] DESVIOS_DA_FUGA = {0, 30, -30, 60, -60, 90, -90, 120, -120};
	/** A teima da fuga: a direção de antes vale enquanto fica a até isto do "para longe" (graus; o maior desvio da lista). */
	public static final float TEIMA = 120;

	private Rumo() {
	}

	/** O yaw de quem olha na direção (dx, dz): a conta do {@code Entity.lookAt} do jogo. */
	public static float yawPara(double dx, double dz) {
		return embrulhar((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
	}

	/** O pitch de quem olha na direção (dx, dy, dz): para cima é negativo. */
	public static float pitchPara(double dx, double dy, double dz) {
		return (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
	}

	/** O ângulo entre -180 (incluído) e 180 (excluído), como o {@code Mth.wrapDegrees}. */
	public static float embrulhar(float graus) {
		float g = graus % 360.0F;
		if (g >= 180.0F) {
			g -= 360.0F;
		}
		if (g < -180.0F) {
			g += 360.0F;
		}
		return g;
	}

	/** O yaw na fração {@code f} (0 a 1) do giro de {@code de} até {@code para}, pelo caminho mais curto. */
	public static float girarYaw(float de, float para, float f) {
		return embrulhar(de + embrulhar(para - de) * f);
	}

	/** O pitch na fração {@code f} (0 a 1) do giro (o pitch não dá a volta: vai em linha reta de -90 a 90). */
	public static float girarPitch(float de, float para, float f) {
		return de + (para - de) * f;
	}

	/** O pitch dentro do que o jogo aceita, de -90 a 90. */
	public static float pitchValido(float pitch) {
		return Math.max(-90.0F, Math.min(90.0F, pitch));
	}

	/**
	 * A tecla de cada direção: {frente, lado}, como o {@code forwardImpulse} e o {@code leftImpulse} do jogo (o lado positivo é a
	 * esquerda).
	 */
	public static float[] tecla(String direcao) {
		return switch (direcao) {
			case "frente" -> new float[] {1, 0};
			case "tras" -> new float[] {-1, 0};
			case "esquerda" -> new float[] {0, 1};
			case "direita" -> new float[] {0, -1};
			default -> throw new IllegalArgumentException("direção desconhecida '" + direcao + "' (as direções: " + String.join(", ", DIRECOES)
					+ ")");
		};
	}

	/** Os yaws que a fuga tenta, na ordem: o "para longe" de quem foge de (dx, dz) (a hostil menos o jogador), depois ±30, ±60, ±90, ±120. */
	public static float[] fuga(double dxAteAHostil, double dzAteAHostil) {
		float longe = yawPara(-dxAteAHostil, -dzAteAHostil);
		float[] yaws = new float[DESVIOS_DA_FUGA.length];
		for (int i = 0; i < yaws.length; i++) {
			yaws[i] = embrulhar(longe + DESVIOS_DA_FUGA[i]);
		}
		return yaws;
	}

	/**
	 * A direção da fuga, de uma lista na ordem do {@link #fuga}, pelas casas livres em linha de cada direção (de 0 a {@code casas}):
	 * (1) a TEIMA: segue a direção de antes se ela ainda tem as {@code casas} livres, está a até {@link #TEIMA} graus do "para longe" e o
	 * jogador não está preso; (2) a primeira da lista com as {@code casas} livres, ou, se nenhuma tem, a de mais casas livres (no empate,
	 * a primeira); preso, nenhuma a menos de 45 graus da de antes (a que o prendeu); (3) nenhuma casa livre: o "para longe" (o pulo tenta o
	 * obstáculo). {@code antes} NaN: sem direção.
	 * <p>
	 * ⛑ Os ensaios de 19 e 20/11/2026: no canto da arena, a fuga que olhava só 2 casas alternava a cada 8 tiques entre as duas diagonais
	 * (o "para longe" ±90 graus, cada uma livre por 2 casas antes da parede) e ficava ~10 s parada; a saída (quase ao longo da parede, a
	 * 120 graus) estava na lista. Contar as casas e preferir o caminho mais longo a acha.
	 */
	public static float escolherFuga(float[] ordem, float antes, boolean preso, ToIntFunction<Float> casasLivres, int casas) {
		float longe = ordem[0];
		boolean temAntes = !Float.isNaN(antes);
		if (temAntes && !preso && Math.abs(embrulhar(antes - longe)) <= TEIMA && casasLivres.applyAsInt(antes) >= casas) {
			return antes;
		}
		float melhor = longe;
		int melhorCasas = 0;
		for (float y : ordem) {
			if (preso && temAntes && Math.abs(embrulhar(y - antes)) < 45) {
				continue;
			}
			int c = casasLivres.applyAsInt(y);
			if (c > melhorCasas) {
				melhor = y;
				melhorCasas = c;
				if (c >= casas) {
					break;
				}
			}
		}
		return melhor;
	}

	/** O passo de um bloco na direção do yaw: {dx, dz} (o vetor unitário de quem anda para a frente). */
	public static double[] adiante(float yaw) {
		double r = Math.toRadians(yaw);
		return new double[] {-Math.sin(r), Math.cos(r)};
	}
}
