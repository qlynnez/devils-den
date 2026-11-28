package com.devilsden.terra.agua;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.terra.vulcao.Vulcoes;

/**
 * AS LAGOAS SECAS (a B4 da rota nova, 28/11/2026; o pedido do dono de 14/11/2026: "rios, riachos, lagos, mares e oceanos secos"). O jogo
 * não tem lago grande, então a lagoa sai por geometria, no molde do Vulcoes: o mundo em quadrados de CELULA × CELULA blocos, uma lagoa
 * sorteada em CHANCE deles, num ponto, com um raio e uma fundura sorteados pelo sal do mundo, e a borda ondulada (4 ondas de fase sorteada,
 * como a região do vulcão):
 * <ul>
 * <li>a BACIA: o disco ondulado de raio R(ângulo), de RAIO_MINIMO a RAIO_MAXIMO, vezes 1 ± ONDAS; fora dela, a terra de hoje;</li>
 * <li>o MIOLO: até MIOLO × R(ângulo), o fundo chato; é o que a 8.1b põe no 'proibido' dos povoados do mundo novo;</li>
 * <li>a FUNDURA (para o relevo da 10.1): o fundo da lagoa, de FUNDO_MINIMO a FUNDO_MAXIMO blocos no miolo, subindo suave até 0 na borda.</li>
 * </ul>
 * NUNCA numa região vulcânica (o disco inteiro a mais de FOLGA_DO_VULCAO da maior região do vulcão mais perto) NEM NO MAR (uma grade de
 * PASSO_DO_MAR no disco até FOLGA_DO_MAR além da bacia, em terra, pelo Mar dado: com outro limite do mar, as lagoas da costa mudam junto). A bacia nunca sai do quadrado
 * dela, então duas lagoas nunca se tocam.
 * <p>
 * Tudo é conta pura, sem nada do Minecraft: o mesmo número decide o relevo (a 10.1), os planejadores (a 8.1b) e os testes. O sal sai do sal
 * dos vulcões do mundo (SalDosVulcoes), misturado com o SAL das lagoas (a faixa 0xA1FA_84NN da B4, o SaisTest). Os números são PROPOSTA
 * (o levantamento do terreno, §2.3: ~1 a cada 24 km² antes do mar e do vulcão, de raio 60 a 260, o fundo de 6 a 15; o medido, na CELULA).
 * Hoje ninguém lê as lagoas: o mundo fica igual.
 */
public final class Lagoas {
	/**
	 * Um quadrado de lagoa. Com a CHANCE, 40% dos quadrados sorteiam: uma lagoa a cada ~23,6 km² (3.072² ÷ 0,40) ANTES do mar e do vulcão.
	 * No mundo da semente 20261003, o mar em manchas e o vulcão recusam ~2/3 dos sorteios: uma a cada ~75 km² com o mar de −0,19 e ~49 com
	 * o de −0,30 (o AguasNoMundoTest e o /dd aguas mapa, 28/11/2026). A CHANCE em 1 para em ~29 km² com −0,19: para mais, sortear de novo
	 * dentro do quadrado ou quadrados menores (a escolha vai ao dono com a P21).
	 */
	public static final int CELULA = 3072;
	public static final double CHANCE = 0.40;
	/** O raio médio da bacia (antes das ondas), sorteado por igual. */
	public static final double RAIO_MINIMO = 60;
	public static final double RAIO_MAXIMO = 260;
	/** As ondas da borda somam no máximo esta fração do raio: a bacia vai de 0,85 a 1,15 × o raio (PROPOSTA). */
	public static final double ONDAS = 0.15;
	/** O miolo, o fundo chato: até esta fração do raio da direção (PROPOSTA). */
	public static final double MIOLO = 0.6;
	/** O fundo no miolo, em blocos abaixo do chão de hoje (para a 10.1), sorteado por igual (PROPOSTA). */
	public static final double FUNDO_MINIMO = 6;
	public static final double FUNDO_MAXIMO = 15;
	/** O maior alcance de uma bacia a partir do centro. */
	public static final double ALCANCE = RAIO_MAXIMO * (1 + ONDAS);
	/** O centro fica a pelo menos isto da borda do quadrado: a bacia (até ALCANCE) nunca sai dele. */
	static final int MARGEM = 300;
	/**
	 * A maior região vulcânica: o Vulcoes.RAIO_REGIAO vezes 1 + 0,11 (o Vulcoes.ONDAS, que é do pacote dele; o AguasTest confere o raio da
	 * região de muitos vulcões contra este número).
	 */
	static final double REGIAO_DO_VULCAO = Vulcoes.RAIO_REGIAO * 1.11;
	/** A folga entre a bacia e a maior região do vulcão, e entre a bacia e o mar (PROPOSTA). */
	static final double FOLGA_DO_VULCAO = 64;
	static final double FOLGA_DO_MAR = 32;
	/**
	 * O passo da grade conferida no mar, no disco até FOLGA_DO_MAR além da bacia (a 1ª versão olhava 16 pontos de um anel e deixou passar um
	 * dedo de mar entre dois deles: a costa do jogo tem ~50 blocos, o AguasNoMundoTest de 28/11/2026). A continentalidade é lisa nessa
	 * escala (a oitava mais fina pesa 1/256).
	 */
	static final int PASSO_DO_MAR = 16;
	/** O sal das lagoas (a faixa 0xA1FA_84NN da B4 da rota nova, livre no grep de 28/11/2026; o SaisTest). */
	static final long SAL_DAS_LAGOAS = 0xA1FA_8401L;

	/** Uma lagoa: o centro, o raio médio da bacia, o fundo do miolo e a semente das ondas da borda. */
	public record Lagoa(int x, int z, double raio, double fundo, long semente) {
		public double distancia(double px, double pz) {
			double dx = px - this.x;
			double dz = pz - this.z;
			return Math.sqrt(dx * dx + dz * dz);
		}

		/** O raio da bacia na direção 'angulo' (radianos): 4 ondas de fase sorteada, no molde do Vulcoes.raioDaRegiao. */
		public double raioNaDirecao(double angulo) {
			double soma = 0;
			long h = this.semente;
			for (int k = 2; k <= 5; k++) {
				h = mistura(h);
				double fase = (h >>> 11) * 0x1.0p-53 * 2 * Math.PI;
				soma += ONDAS / 4 * Math.sin(k * angulo + fase);
			}
			return this.raio * (1 + soma);
		}

		/** O raio da bacia na direção de (px, pz). */
		double raioAte(int px, int pz) {
			return this.raioNaDirecao(Math.atan2(pz - this.z, px - this.x));
		}

		/** (px, pz) está na bacia? */
		public boolean naBacia(int px, int pz) {
			double d = this.distancia(px, pz);
			if (d >= this.raio * (1 + ONDAS)) {
				return false;
			}
			return d < this.raio * (1 - ONDAS) || d < this.raioAte(px, pz);
		}

		/** (px, pz) está no miolo, o fundo chato? */
		public boolean noMiolo(int px, int pz) {
			double d = this.distancia(px, pz);
			if (d >= MIOLO * this.raio * (1 + ONDAS)) {
				return false;
			}
			return d < MIOLO * this.raio * (1 - ONDAS) || d < MIOLO * this.raioAte(px, pz);
		}

		/** Quantos blocos o fundo desce em (px, pz), para a 10.1: o fundo no miolo, subindo suave (o smoothstep) até 0 na borda. */
		public double fundura(int px, int pz) {
			double d = this.distancia(px, pz);
			if (d >= this.raio * (1 + ONDAS)) {
				return 0;
			}
			double r = this.raioAte(px, pz);
			if (d >= r) {
				return 0;
			}
			if (d <= MIOLO * r) {
				return this.fundo;
			}
			double t = (r - d) / ((1 - MIOLO) * r);
			return this.fundo * t * t * (3 - 2 * t);
		}
	}

	private final long sal;
	private final long salDosVulcoes;
	private final Mar mar;
	/**
	 * As lagoas já sorteadas, por quadrado: o mar custa até ~1.400 amostras da continentalidade por quadrado sorteado (a grade de
	 * PASSO_DO_MAR no disco de ~331 blocos, ~2 ms), e o planejador (e, na 10.1, o relevo) pergunta muitas vezes no mesmo quadrado.
	 */
	private final Map<Long, Optional<Lagoa>> porCelula = new ConcurrentHashMap<>();

	/** As lagoas do mundo cujo sal dos vulcões é 'salDosVulcoes', fora do 'mar' e das regiões vulcânicas. */
	public Lagoas(long salDosVulcoes, Mar mar) {
		this.sal = mistura(salDosVulcoes ^ SAL_DAS_LAGOAS);
		this.salDosVulcoes = salDosVulcoes;
		this.mar = mar;
	}

	public Mar mar() {
		return this.mar;
	}

	/** As lagoas do mesmo mundo com outro mar (as fotos da P21): as da costa mudam junto. */
	public Lagoas comMar(Mar outro) {
		return new Lagoas(this.salDosVulcoes, outro);
	}

	/** A lagoa do quadrado (cx, cz), ou null se não houver. */
	public Lagoa daCelula(int cx, int cz) {
		long chave = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
		if (this.porCelula.size() > 65536) {
			this.porCelula.clear();
		}
		return this.porCelula.computeIfAbsent(chave, k -> Optional.ofNullable(this.sortear(cx, cz))).orElse(null);
	}

	/** O sorteio puro de um quadrado: a chance, o lugar, o raio, o fundo e as duas proibições. */
	Lagoa sortear(int cx, int cz) {
		long h = mistura(this.sal ^ mistura(cx * 0x632BE59BD9B4E019L + cz));
		if (unidade(mistura(h ^ 1L)) >= CHANCE) {
			return null;
		}
		long vao = CELULA - 2L * MARGEM;
		int x = cx * CELULA + MARGEM + (int) Math.floorMod(mistura(h ^ 2L), vao);
		int z = cz * CELULA + MARGEM + (int) Math.floorMod(mistura(h ^ 3L), vao);
		double raio = RAIO_MINIMO + (RAIO_MAXIMO - RAIO_MINIMO) * unidade(mistura(h ^ 4L));
		double fundo = FUNDO_MINIMO + (FUNDO_MAXIMO - FUNDO_MINIMO) * unidade(mistura(h ^ 5L));
		Lagoa l = new Lagoa(x, z, raio, fundo, mistura(h ^ 6L));
		double fora = raio * (1 + ONDAS);
		Vulcoes.Centro v = Vulcoes.maisPerto(this.salDosVulcoes, x, z);
		if (v.distancia(x, z) < REGIAO_DO_VULCAO + fora + FOLGA_DO_VULCAO) {
			return null;
		}
		if (this.mar.noMar(x, z)) {
			return null;
		}
		int r = (int) Math.ceil(fora + FOLGA_DO_MAR);
		for (int dx = -r; dx <= r; dx += PASSO_DO_MAR) {
			for (int dz = -r; dz <= r; dz += PASSO_DO_MAR) {
				if (dx * dx + dz * dz <= r * r && this.mar.noMar(x + dx, z + dz)) {
					return null;
				}
			}
		}
		return l;
	}

	/** A lagoa cuja bacia tem (x, z), ou null. A bacia nunca sai do quadrado: basta o quadrado de (x, z). */
	public Lagoa em(int x, int z) {
		Lagoa l = this.daCelula(Math.floorDiv(x, CELULA), Math.floorDiv(z, CELULA));
		return l != null && l.naBacia(x, z) ? l : null;
	}

	/** (x, z) está na bacia de uma lagoa? */
	public boolean naBacia(int x, int z) {
		return this.em(x, z) != null;
	}

	/** (x, z) está no miolo de uma lagoa (o que a 8.1b põe no 'proibido')? */
	public boolean noMiolo(int x, int z) {
		Lagoa l = this.daCelula(Math.floorDiv(x, CELULA), Math.floorDiv(z, CELULA));
		return l != null && l.noMiolo(x, z);
	}

	/** Quantos blocos o fundo de lagoa desce em (x, z) (0 fora das lagoas), para a 10.1. */
	public double fundura(int x, int z) {
		Lagoa l = this.daCelula(Math.floorDiv(x, CELULA), Math.floorDiv(z, CELULA));
		return l == null ? 0 : l.fundura(x, z);
	}

	/** As lagoas cuja bacia pode encostar no retângulo [x0, x1] × [z0, z1]. */
	public List<Lagoa> perto(int x0, int z0, int x1, int z1) {
		List<Lagoa> achadas = new ArrayList<>();
		for (int cx = Math.floorDiv(x0, CELULA); cx <= Math.floorDiv(x1, CELULA); cx++) {
			for (int cz = Math.floorDiv(z0, CELULA); cz <= Math.floorDiv(z1, CELULA); cz++) {
				Lagoa l = this.daCelula(cx, cz);
				if (l != null && l.x() + ALCANCE >= x0 && l.x() - ALCANCE <= x1 && l.z() + ALCANCE >= z0 && l.z() - ALCANCE <= z1) {
					achadas.add(l);
				}
			}
		}
		return achadas;
	}

	/** Um número de 0 (inclusive) a 1 (exclusive) a partir dos bits de cima. */
	static double unidade(long h) {
		return (h >>> 11) * 0x1.0p-53;
	}

	/** splitmix64 (o mesmo do Vulcoes): espalha os bits, para números vizinhos darem resultados sem relação. */
	static long mistura(long z) {
		z += 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}
}
