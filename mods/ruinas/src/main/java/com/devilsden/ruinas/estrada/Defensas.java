package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.BlocosDaRua3R;
import com.devilsden.ruinas.cidade.RegraDa3R;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A DEFENSA METÁLICA (o guard-rail; a decoração parte 3, a onda 3, a frente 3R, 31/10/2026; a lista §3.17, LA 17; ⚑ os números são proposta
 * do agente, para o dono julgar nas fotos): na coluna de fora do acostamento da rodovia, um bloco acima dele, onde a rodovia é PONTE (no
 * lugar da mureta: 80% das pontes), ATERRO ALTO (o asfalto a 3 ou mais do chão: 60%) ou CURVA fechada (a direção virando mais de 25 graus
 * em 40 blocos: 15%). Decidida coluna a coluna na Estrada, com o chão que a Estrada lê (o mesmo que decide o aterro e a ponte), em pedaços
 * de 64 ao longo da estação (o sal próprio, os canais 2460 a 2469); nenhum bloco da pista muda, e nenhum laço pergunta a outros trechos.
 * O estado em pedaços de 8: inteira; AMASSADA para fora (8%: a cena do carro batido nela é do Carros, pelo contrato amassadas); ARRANCADA
 * (6%: de 2 a 6 faltando, os postes que sobraram e um pedaço pendurado na encosta); a LÂMINA NO CHÃO com os postes de pé (5%); os POSTES
 * TORTOS (5%); a ferrugem forte em 25% dos pedaços de 64. A lâmina olha para a pista, no ângulo dela (de 22,5 em 22,5 graus).
 */
public final class Defensas {
	/** O sal da defensa (os canais 2460 a 2469). */
	public static final long SAL_DA_DEFENSA = 0xDEFE_45A0_0003_2460L;
	static final long C_TEM = 2460, C_ESTADO = 2461, C_ARRANCADA = 2462, C_FERRUGEM = 2463;
	public static final double NA_PONTE = 0.80, NO_ATERRO = 0.60, NA_CURVA = 0.15;
	/** O aterro alto: o asfalto a isto ou mais acima do chão. */
	public static final int ATERRO_ALTO = 3;

	public enum Onde { PONTE, ATERRO, CURVA }

	/** As amassadas de cada trecho, guardadas no Rodovias (o sitioDaVariacao), e não num mapa estático que só cresce. */
	static final class Amassadas {
		final Map<Long, List<double[]>> porTrecho = new ConcurrentHashMap<>();
	}

	private Defensas() {
	}

	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DA_DEFENSA ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	/** A rodovia faz curva fechada na estação s (a direção a 20 para trás e a 20 para a frente, mais de 25 graus)? */
	static boolean curva(Trecho t, double s) {
		double[] a = Povoados.direcaoNaEstacao(t, Math.max(0, s - 20));
		double[] b = Povoados.direcaoNaEstacao(t, Math.min(t.comprimento(), s + 20));
		return a[0] * b[0] + a[1] * b[1] < Math.cos(Math.toRadians(25));
	}

	/** Onde (a ponte, o aterro, a curva) a rodovia pede a defensa nesta coluna (o asfalto h e o chão), ou null. */
	public static Onde onde(Trecho t, double s, int h, int chao, boolean ponte) {
		if (ponte) {
			return Onde.PONTE;
		}
		if (h - chao >= ATERRO_ALTO) {
			return Onde.ATERRO;
		}
		return curva(t, s) ? Onde.CURVA : null;
	}

	/** O pedaço de 64 (o lado conta) tem a defensa, pelo onde? */
	public static boolean temNoPedaco(Trecho t, double s, int lado, Onde onde) {
		long seg = (long) Math.floor(s / 64);
		double chance = onde == Onde.PONTE ? NA_PONTE : onde == Onde.ATERRO ? NO_ATERRO : NA_CURVA;
		return dado(t.semente(), seg * 2 + (lado > 0 ? 1 : 0), C_TEM) < chance;
	}

	/** A forma da defensa na estação s do lado (o estado do pedaço de 8); -1: falta (a arrancada). */
	public static int forma(Trecho t, double s, int lado) {
		long sub = (long) Math.floor(s / 8);
		long k = sub * 2 + (lado > 0 ? 1 : 0);
		double u = dado(t.semente(), k, C_ESTADO);
		if (u < 0.08) {
			return BlocosDaRua3R.DEFENSA_AMASSADA;
		}
		if (u < 0.14) {
			int n = 2 + (int) (dado(t.semente(), k, C_ARRANCADA) * 5);
			int o = (int) (dado(t.semente(), k, C_ARRANCADA + 100) * (8 - n + 1));
			int st = (int) Math.floor(s) - (int) (sub * 8);
			if (st >= o && st < o + n) {
				if (st == o + n / 2) {
					return BlocosDaRua3R.PENDURADA;
				}
				return dado(t.semente(), (long) Math.floor(s) * 2 + (lado > 0 ? 1 : 0), C_ARRANCADA + 200) < 0.45 ? BlocosDaRua3R.SO_O_POSTE : -1;
			}
			return BlocosDaRua3R.DEFENSA_INTEIRA;
		}
		if (u < 0.19) {
			return BlocosDaRua3R.LAMINA_NO_CHAO;
		}
		if (u < 0.24) {
			return BlocosDaRua3R.POSTE_TORTO;
		}
		return BlocosDaRua3R.DEFENSA_INTEIRA;
	}

	/**
	 * A defensa da coluna da Estrada (o trecho, a estação, o lado; o asfalto h, o chão do mundo, a ponte), ou null: só na rodovia, só na coluna
	 * de fora do acostamento, só onde a rodovia pede e o pedaço tem.
	 */
	public static BlockState naColuna(Estrada.Coluna c, int h, int chao, boolean ponte, Desgaste d) {
		if (!RegraDa3R.ativa()) {
			return null;
		}
		Trecho t = c.trecho();
		if (t.rua() || t.ferrovia()) {
			return null;
		}
		double a = Math.abs(c.lado());
		if (a < t.via().borda - 1 || a >= t.via().borda) {
			return null;
		}
		double s = c.estacao();
		if (s < 8 || s > t.comprimento() - 8 || d.destruido(t, s)) {
			return null;
		}
		int lado = c.lado() >= 0 ? 1 : -1;
		Onde onde = onde(t, s, h, chao, ponte);
		if (onde == null || !temNoPedaco(t, s, lado, onde)) {
			return null;
		}
		int forma = forma(t, s, lado);
		if (forma < 0) {
			return null;
		}
		return estado(t, s, lado, forma);
	}

	/** O estado do bloco: a frente e o ângulo fino para a pista, a forma, a ferrugem do pedaço de 64. */
	public static BlockState estado(Trecho t, double s, int lado, int forma) {
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		// para a pista: o oposto da normal do lado (a normal é (-dirZ, dirX) do lado positivo)
		double vx = dir[1] * lado;
		double vz = -dir[0] * lado;
		double graus = Math.toDegrees(Math.atan2(vx, -vz));
		int k = Math.floorMod((int) Math.round(graus / 22.5), 16);
		int f = ((k + 2) / 4) & 3;
		int j = k - 4 * ((k + 2) / 4) + 2;
		Direction frente = switch (f) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		long seg = (long) Math.floor(s / 64);
		boolean ferrugem = dado(t.semente(), seg * 2 + (lado > 0 ? 1 : 0), C_FERRUGEM) < 0.25;
		return BlocosDaRua3R.DEFENSA_METALICA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
				.setValue(BlocosDaRua3R.ANGULO, Math.max(0, Math.min(3, j))).setValue(BlocosDaRua3R.FORMA_7, forma)
				.setValue(BlocosDaRua3R.FERRUGEM_FORTE, ferrugem);
	}

	/**
	 * O ponto está dentro de uma das cidades das pontas do trecho (o raio e mais 40)? Lá o chão é o da terraplenagem e a coluna é da rua
	 * (a 7ª rodada de fotos achou a amassada da conta numa rua da metrópole, a 335 do centro): nem a defensa nem a cruz nascem.
	 */
	public static boolean naCidadeDaPonta(Trecho t, double x, double z) {
		return Math.hypot(x - t.a().x(), z - t.a().z()) < t.a().raio() + 40 || Math.hypot(x - t.b().x(), z - t.b().z()) < t.b().raio() + 40;
	}

	/**
	 * O CONTRATO amassadas (a 3R expõe, a 3C chama: o carro batido na defensa amassada, no molde do NoPoste): os pedaços amassados do trecho
	 * ({estação do meio, lado}) onde a defensa existe pela conta (o chão cru do greide no meio do pedaço: a ponte ou o aterro alto, ou a
	 * curva); guardados por trecho. O custo: uma medida do chão cru por pedaço amassado candidato (~8% dos pedaços de 8).
	 */
	public static List<double[]> amassadas(Rodovias r, Trecho t) {
		if (!RegraDa3R.ativa() || t.rua() || t.ferrovia()) {
			return List.of();
		}
		return r.sitioDaVariacao(Amassadas.class, x -> new Amassadas()).porTrecho.computeIfAbsent(t.semente(), k -> {
			List<double[]> l = new ArrayList<>();
			for (long sub = 1; (sub + 1) * 8 < t.comprimento() - 8; sub++) {
				for (int lado : new int[] {-1, 1}) {
					double s = sub * 8 + 4;
					if (forma(t, s, lado) != BlocosDaRua3R.DEFENSA_AMASSADA || r.desgaste().destruido(t, s)) {
						continue;
					}
					double[] w = Bloqueios.ponto(t, s, lado * (t.via().borda - 0.5));
					if (naCidadeDaPonta(t, w[0], w[1])) {
						continue;
					}
					int h = (int) Math.floor(r.greide().altura(t, s));
					int chao = (int) Math.floor(r.greide().chaoEm((int) Math.floor(w[0]), (int) Math.floor(w[1])));
					Onde onde = onde(t, s, h, chao, Leito.ponte(h, chao));
					if (onde != null && temNoPedaco(t, s, lado, onde)) {
						l.add(new double[] {s, lado});
					}
				}
			}
			return List.copyOf(l);
		});
	}
}
