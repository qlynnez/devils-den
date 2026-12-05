package com.devilsden.ruinas.nether;

import static com.devilsden.ruinas.nether.ParametrosDoNether.*;

import java.util.List;
import java.util.UUID;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A POPULAÇÃO DO NETHER: OS ALVOS POR JOGADOR (o Topo do Nether, etapa 2, 02/12/2026; a especificação, seção 3). Conta pura, sem
 * {@code Level}: o JUnit a alcança. Os discos vêm do {@code Povoados} (as vilas e as metrópoles do {@code nosPerto(x, z, 1)}, cacheadas, e as
 * ruínas do {@code ruinaDaCelula}, um sorteio sem planta); os biomas, de uma função (x, z) para o bioma.
 * <ul>
 * <li><b>os piglins</b>: {@code round(soma de fração(disco) x CHEIO(tipo))}, limitado ao {@link ParametrosDoNether#TETO_PIGLINS}. A fração é a
 * área do círculo de presença (raio 128) que cai no disco, dividida pela menor das duas áreas: o círculo, nas metrópoles e nas vilas maiores
 * que ele (a "parte do círculo dentro da cidade" da especificação), e o disco, na ruína e na vila menor (a "parte da cidade perto do
 * jogador": a ruína toda perto dá os 2 da decisão 2). A área é a da lente de dois círculos, exata (a especificação contava 64 amostras: o
 * mesmo número no limite, sem o serrilhado na ruína pequena);</li>
 * <li><b>os hoglins</b>: 4 vezes a parte do círculo fora dos discos mais a folga de 16;</li>
 * <li><b>os wither skeletons</b>: das 64 amostras fixas do círculo (o girassol), {@code round(4 x fração no vulcão + 2 x fração nos
 * arredores)}, no mínimo 1 se alguma amostra cair num dos dois, no máximo 4. Os arredores: fora do vulcão, com o vulcão numa das 4 amostras
 * a 32 blocos (N, S, L, O);</li>
 * <li><b>os ghasts</b>: {@code round(3 x fração no deserto + 1 x o resto)}; nenhum no Pacífico (o jogo os apaga lá, como o wither).</li>
 * <li><b>os dragões deformados</b> (as criaturas novas, 04/12/2026; a especificação 08, seção 2.6, com a correção A2 da crítica):
 * {@code floor(ghasts / 3 + u)}, com {@code u} em [0, 1) de um SplitMix64 local sobre o UUID do jogador e a janela de 5 min de jogo
 * ({@link ParametrosDoNether#DRAGAO_JANELA}): a média é exatamente 1/3 do alvo de ghasts que vale, estável dentro da janela; no deserto
 * inteiro (3 ghasts) dá 1 sempre; nenhum no Pacífico. As Ruínas não importam nada do criaturas: a conta é daqui.</li>
 * </ul>
 */
public final class PopulacaoDoNether {
	/** O bioma de uma amostra, como o diretor o lê. */
	public enum Bioma { VULCAO, DESERTO, OUTRO }

	/** Os 4 mobs do Nether e o dragão deformado (o 5º tipo do diretor, as criaturas novas de 04/12/2026; o tipo é do mod criaturas). */
	public enum Mob { PIGLIN, HOGLIN, WITHER, GHAST, DRAGAO }

	/** O bioma em (x, z) (no jogo, o {@code getNoiseBiome}; nos testes, um mapa de mentira). */
	@FunctionalInterface
	public interface Biomas {
		Bioma em(int x, int z);
	}

	/** Os alvos de um jogador, na ordem do {@link Mob}. */
	public record Alvos(int piglins, int hoglins, int withers, int ghasts, int dragoes) {
		public int de(Mob m) {
			return switch (m) {
				case PIGLIN -> this.piglins;
				case HOGLIN -> this.hoglins;
				case WITHER -> this.withers;
				case GHAST -> this.ghasts;
				case DRAGAO -> this.dragoes;
			};
		}
	}

	/** As 64 amostras fixas do círculo unitário (o girassol: a mesma área para cada uma). */
	public static final int AMOSTRAS = 64;
	static final double[] AX = new double[AMOSTRAS];
	static final double[] AZ = new double[AMOSTRAS];

	static {
		double ouro = Math.PI * (3.0 - Math.sqrt(5.0));
		for (int i = 0; i < AMOSTRAS; i++) {
			double r = Math.sqrt((i + 0.5) / AMOSTRAS);
			AX[i] = r * Math.cos(i * ouro);
			AZ[i] = r * Math.sin(i * ouro);
		}
	}

	private PopulacaoDoNether() {
	}

	/** O CHEIO de cada tipo de povoado (0 no cruzamento). */
	public static int cheio(Povoados.Tipo tipo) {
		return switch (tipo) {
			case METROPOLE -> CHEIO_METROPOLE;
			case VILA -> CHEIO_VILA;
			case RUINA -> CHEIO_RUINA;
			default -> 0;
		};
	}

	/** A área da lente de dois círculos (os raios r1 e r2, os centros a d). */
	public static double areaDaLente(double d, double r1, double r2) {
		if (r1 <= 0 || r2 <= 0 || d >= r1 + r2) {
			return 0.0;
		}
		if (d <= Math.abs(r1 - r2)) {
			double r = Math.min(r1, r2);
			return Math.PI * r * r;
		}
		double a1 = r1 * r1 * Math.acos(Math.max(-1.0, Math.min(1.0, (d * d + r1 * r1 - r2 * r2) / (2.0 * d * r1))));
		double a2 = r2 * r2 * Math.acos(Math.max(-1.0, Math.min(1.0, (d * d + r2 * r2 - r1 * r1) / (2.0 * d * r2))));
		double k = (-d + r1 + r2) * (d + r1 - r2) * (d - r1 + r2) * (d + r1 + r2);
		return a1 + a2 - 0.5 * Math.sqrt(Math.max(0.0, k));
	}

	/** A fração do disco para os piglins: a lente dividida pela menor das duas áreas (o círculo de presença ou o disco). */
	public static double fracao(double px, double pz, Povoado disco) {
		double d = disco.distancia(px, pz);
		double menor = Math.min(RAIO_DE_PRESENCA, disco.raio());
		return Math.min(1.0, areaDaLente(d, RAIO_DE_PRESENCA, disco.raio()) / (Math.PI * menor * menor));
	}

	/** O alvo de piglins perto do jogador em (px, pz). */
	public static int piglins(double px, double pz, List<Povoado> discos) {
		double soma = 0.0;
		for (Povoado p : discos) {
			int cheio = cheio(p.tipo());
			if (cheio > 0) {
				soma += fracao(px, pz, p) * cheio;
			}
		}
		return Math.min(TETO_PIGLINS, (int) Math.round(soma));
	}

	/** A parte do círculo de presença fora dos discos (mais a folga do hoglin). */
	public static double foraDasCidades(double px, double pz, List<Povoado> discos) {
		double dentro = 0.0;
		for (Povoado p : discos) {
			if (cheio(p.tipo()) > 0) {
				dentro += areaDaLente(p.distancia(px, pz), RAIO_DE_PRESENCA, p.raio() + FOLGA_DO_HOGLIN);
			}
		}
		return Math.max(0.0, 1.0 - dentro / (Math.PI * RAIO_DE_PRESENCA * RAIO_DE_PRESENCA));
	}

	public static int hoglins(double px, double pz, List<Povoado> discos) {
		return (int) Math.round(HOGLINS * foraDasCidades(px, pz, discos));
	}

	/** Os arredores do vulcão em (x, z): fora dele, com o vulcão numa das 4 amostras a 32 blocos (N, S, L, O). */
	public static boolean arredoresDoVulcao(Biomas biomas, int x, int z) {
		return biomas.em(x, z) != Bioma.VULCAO && (biomas.em(x, z - ARREDORES) == Bioma.VULCAO || biomas.em(x, z + ARREDORES) == Bioma.VULCAO
				|| biomas.em(x + ARREDORES, z) == Bioma.VULCAO || biomas.em(x - ARREDORES, z) == Bioma.VULCAO);
	}

	/**
	 * O {@code u} do dragão: um número em [0, 1) do SplitMix64 sobre o UUID do jogador e a janela de jogo ({@code gameTime / DRAGAO_JANELA}),
	 * estável por 5 minutos (o alvo não pisca a cada segundo). Sem jogador (null), 0.
	 */
	public static double unidadeDoDragao(UUID jogador, long gameTime) {
		if (jogador == null) {
			return 0.0;
		}
		long janela = Math.floorDiv(gameTime, (long) DRAGAO_JANELA);
		long z = jogador.getMostSignificantBits() ^ Long.rotateLeft(jogador.getLeastSignificantBits(), 29) ^ (janela * 0x9E3779B97F4A7C15L)
				^ 0xD4A60L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		z ^= z >>> 31;
		return (z >>> 11) * 0x1.0p-53;
	}

	/** Os dragões de um alvo de ghasts com o {@code u} da janela: {@code floor(ghasts / 3 + u)} (a média é ghasts / 3). */
	public static int dragoes(int ghasts, double u) {
		return (int) Math.floor(ghasts / (double) GHASTS_POR_DRAGAO + u);
	}

	/** Os alvos de um jogador em (px, pz) (o {@code jogador} e o {@code gameTime} só servem ao dragão: a janela de 5 min). */
	public static Alvos alvos(double px, double pz, List<Povoado> discos, Biomas biomas, boolean pacifico, UUID jogador, long gameTime) {
		int vulcao = 0;
		int arredores = 0;
		int deserto = 0;
		Bioma[] b = new Bioma[AMOSTRAS];
		for (int i = 0; i < AMOSTRAS; i++) {
			b[i] = biomas.em(xDaAmostra(px, i), zDaAmostra(pz, i));
			if (b[i] == Bioma.VULCAO) {
				vulcao++;
			} else if (b[i] == Bioma.DESERTO) {
				deserto++;
			}
		}
		if (vulcao > 0) {
			// os arredores só perto de algum vulcão (as amostras ficam a ~28 blocos umas das outras: sem vulcão nelas, quase nunca há borda)
			for (int i = 0; i < AMOSTRAS; i++) {
				if (b[i] != Bioma.VULCAO && arredoresDoVulcao(biomas, xDaAmostra(px, i), zDaAmostra(pz, i))) {
					arredores++;
				}
			}
		}
		int withers = 0;
		int ghasts = 0;
		if (!pacifico) {
			double fv = (double) vulcao / AMOSTRAS;
			double fa = (double) arredores / AMOSTRAS;
			withers = Math.min(WITHERS_NO_VULCAO, (int) Math.round(WITHERS_NO_VULCAO * fv + WITHERS_NOS_ARREDORES * fa));
			if (vulcao + arredores > 0) {
				withers = Math.max(1, withers);
			}
			double fd = (double) deserto / AMOSTRAS;
			ghasts = (int) Math.round(GHASTS_NO_DESERTO * fd + GHASTS_FORA * (1.0 - fd));
		}
		int dragoes = pacifico ? 0 : dragoes(ghasts, unidadeDoDragao(jogador, gameTime));
		return new Alvos(piglins(px, pz, discos), hoglins(px, pz, discos), withers, ghasts, dragoes);
	}

	static int xDaAmostra(double px, int i) {
		return (int) Math.floor(px + AX[i] * RAIO_DE_PRESENCA);
	}

	static int zDaAmostra(double pz, int i) {
		return (int) Math.floor(pz + AZ[i] * RAIO_DE_PRESENCA);
	}

	/** O disco de cidade que contém (x, z) para os piglins (o tipo com CHEIO maior que 0), ou null. */
	public static Povoado cidadeEm(double x, double z, List<Povoado> discos) {
		for (Povoado p : discos) {
			if (cheio(p.tipo()) > 0 && p.distancia(x, z) < p.raio()) {
				return p;
			}
		}
		return null;
	}

	/** O hoglin pode nascer em (x, z)? Fora de todo disco mais a folga de 16. */
	public static boolean zonaDoHoglin(double x, double z, List<Povoado> discos) {
		for (Povoado p : discos) {
			if (cheio(p.tipo()) > 0 && p.distancia(x, z) < p.raio() + FOLGA_DO_HOGLIN) {
				return false;
			}
		}
		return true;
	}

	/** O wither skeleton pode nascer em (x, z)? No vulcão ou nos arredores dele. */
	public static boolean zonaDoWither(Biomas biomas, int x, int z) {
		return biomas.em(x, z) == Bioma.VULCAO || arredoresDoVulcao(biomas, x, z);
	}

	/** A conta pura: o pé a {@code d2} (ao quadrado, em 3D) do jogador mais perto fica a até {@link ParametrosDoNether#LONGE_EM_3D}? */
	public static boolean cabeNoDespawn(double d2) {
		return d2 <= ParametrosDoNether.LONGE_EM_3D * ParametrosDoNether.LONGE_EM_3D;
	}
}
