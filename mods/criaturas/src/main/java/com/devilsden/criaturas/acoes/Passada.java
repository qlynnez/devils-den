package com.devilsden.criaturas.acoes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Genoma;

/**
 * A PASSADA da criatura (a V3, 20/11/2026): o rastejar procedural, a conta pura dos apoios do trailer ({@code lab/video/criatura.py:478-498},
 * o {@code _apoios}) portada e ligada à velocidade de verdade, com o andar pelo gene da V2 ({@code Genoma.Passo}: a ordem dos apoios, o tempo
 * no chão, o passo, a altura, a cadência, o manco).
 * <p>
 * <b>O pé que não escorrega:</b> no trailer o apoio ia de y − S a y + S em 65% da volta e a cena andava 2S por volta (o apoio deslizava 54%
 * da velocidade). Aqui o corpo anda {@code D = 2S / noChao} por volta e a fase avança pela DISTÂNCIA andada ({@code du = d / D}): no chão, o
 * apoio volta para trás exatamente o que o corpo andou (o {@code PassadaTest} mede).
 * <p>
 * <b>A cadência:</b> o passo S do gene (3 a 12 px) cresce com a velocidade para a volta não passar de {@link #VOLTAS_POR_CADENCIA} × a
 * cadência por segundo (3,2 a 5,0: o levantamento da criatura §6.4, "3 a 5 voltas por segundo"; com o passo de 8 px do trailer, correr como o
 * jogador pediria ~12 voltas por segundo, ilegível).
 * <p>
 * O espaço é o da RAIZ do jogo (X para a esquerda, Y para BAIXO, Z para trás, a origem no pivô da raiz, no chão), em px do modelo. Do trailer
 * (x para a esquerda, y para trás, z para cima): X = x, Y = −z, Z = y.
 */
public final class Passada {
	/** O pixel do modelo em blocos na escala 1 (o 0,9375 do desenhista ÷ 16). */
	public static final double PX = 0.9375 / 16.0;
	/** As voltas por segundo no máximo, por unidade de cadência (× 0,8 a 1,25 = 3,2 a 5,0). */
	public static final double VOLTAS_POR_CADENCIA = 4.0;
	/** A altura da mão e do pé no chão (px; a do trailer, {@code criatura.py:490}). */
	public static final double MAO_NO_CHAO = 0.7;
	public static final double PE_NO_CHAO = 1.2;
	/** O tremido da fase de cada apoio (± da volta), pela semente: nenhuma simetria exata. */
	public static final double TREMIDO = 0.04;
	public static final long SAL_ORDEM = 0xA1FA_0302L;
	public static final long SAL_TREMIDO = 0xA1FA_0303L;

	/** Os 6 apoios do trailer e a casa de cada um (o x e o y do {@code criatura.py:480}, px do trailer). */
	public static final List<String> DO_TRAILER = List.of("a_e", "a_d", "b_e", "b_d", "pe_e", "pe_d");
	private static final double[][] CASA = {{10, -24}, {-10, -23}, {15, -9}, {-15, -10}, {6, 6}, {-6, 5}};

	/** As casas dos encaixes novos da V2 (px do trailer: x para a esquerda, y para trás), pela letra do encaixe. */
	private static final Map<Character, double[]> CASA_DO_ENCAIXE = Map.of('a', new double[] {10, -24}, 'b', new double[] {15, -9}, 'c',
			new double[] {9, -15}, 'd', new double[] {14, -18}, 'e', new double[] {11, 4}, 'f', new double[] {0, -30}, 'g', new double[] {0, -27});

	/**
	 * A escolha dos apoios de uma criatura: os {@code apoios} (as pernas primeiro e depois os braços de apoio, na ordem dos encaixes: a ordem
	 * do gene), os {@code soltos} (os braços inteiros que não pisam: o balanço) e o {@code manco} (o índice nos apoios, ou −1).
	 */
	public record Escolha(List<String> apoios, List<String> soltos, int manco, Map<String, Boolean> doTrailer) {
	}

	/**
	 * Quem pisa: as pernas cuja cadeia existe e se vê; os braços de apoio do fenótipo (inteiros) cuja cadeia existe e se vê; o encaixe do
	 * trailer com a cadeia na árvore e sem braço no fenótipo (a árvore sem a edição da V2) pisa como no trailer; com menos de 2 apoios, os
	 * braços do trailer que existirem. {@code fenotipo} pode ser null (o fenótipo que não se calcula).
	 */
	public static Escolha escolher(Genoma g, Fenotipo fenotipo, Predicate<String> cadeiaVisivel) {
		Map<String, Fenotipo.Braco> bracos = new HashMap<>();
		if (fenotipo != null) {
			for (Fenotipo.Braco b : fenotipo.bracos()) {
				bracos.put(b.encaixe(), b);
			}
		}
		List<String> ap = new ArrayList<>();
		List<String> so = new ArrayList<>();
		Map<String, Boolean> doTrailer = new HashMap<>();
		for (String lado : new String[] {"e", "d"}) {
			if (cadeiaVisivel.test("pe_" + lado)) {
				ap.add("pe_" + lado);
				doTrailer.put("pe_" + lado, true);
			}
		}
		for (String enc : Genoma.ENCAIXES) {
			if (!cadeiaVisivel.test(enc)) {
				continue;
			}
			Fenotipo.Braco b = bracos.get(enc);
			boolean apoio = b != null ? b.apoio() && b.estado() == Fenotipo.Estado.INTEIRO : DO_TRAILER.contains(enc);
			(apoio ? ap : so).add(enc);
			doTrailer.put(enc, b == null || b.doTrailer());
		}
		if (ap.size() < 2) {
			for (String enc : DO_TRAILER) {
				if (so.remove(enc)) {
					ap.add(enc);
				}
			}
		}
		int manco = g.passo().manco() < ap.size() ? g.passo().manco() : -1;
		return new Escolha(List.copyOf(ap), List.copyOf(so), manco, Map.copyOf(doTrailer));
	}

	/**
	 * A casa do apoio no espaço da raiz: a do trailer (o {@code criatura.py:480}) para as pernas e para a cadeia do trailer; senão a da letra
	 * do encaixe ({@code _e} à esquerda, {@code _d} à direita, os do meio no meio).
	 */
	public static double[] casa(String encaixe, boolean doTrailer) {
		double[] c = doTrailer ? casaDoTrailer(encaixe) : null;
		if (c != null) {
			return c;
		}
		double[] t = CASA_DO_ENCAIXE.getOrDefault(encaixe.charAt(0), new double[] {10, -15});
		double lado = encaixe.endsWith("_e") ? 1.0 : encaixe.endsWith("_d") ? -1.0 : 0.0;
		return new double[] {lado * t[0], -MAO_NO_CHAO, t[1]};
	}

	/**
	 * O polo (para onde o cotovelo dobra) no espaço da raiz, unitário: o braço sobretudo para FORA, um pouco para cima e para trás (a aranha);
	 * os do meio para trás e para cima; o joelho da perna esquerda para trás e o da direita para a frente (o trailer: {@code criatura.py:55}).
	 */
	public static double[] polo(String encaixe, double[] casa) {
		double[] p;
		if (encaixe.equals("pe_e")) {
			p = new double[] {0.0, -0.25, 1.0};
		} else if (encaixe.equals("pe_d")) {
			p = new double[] {0.0, -0.25, -1.0};
		} else if (Math.abs(casa[0]) < 1.5) {
			p = new double[] {0.0, -0.6, 1.0};
		} else {
			// sobretudo para FORA (o polo para cima ficava paralelo ao alvo que sobe, no bote, e o cotovelo virava)
			p = new double[] {Math.signum(casa[0]), -0.45, 0.25};
		}
		double l = Math.sqrt(p[0] * p[0] + p[1] * p[1] + p[2] * p[2]);
		return new double[] {p[0] / l, p[1] / l, p[2] / l};
	}

	/** Um apoio: o encaixe ({@code a_e}; a perna {@code pe_e}), se é perna, a fase na volta (0 a 1) e o manco (nunca pisa). */
	public record Apoio(String encaixe, boolean perna, double fase, boolean manco) {
	}

	private Passada() {
	}

	/**
	 * As fases dos apoios (na ordem do gene: as pernas primeiro e depois os braços de apoio, na ordem dos encaixes): a permutação semeada pela
	 * {@code ordem} do gene e pela semente (o Fisher-Yates) espalha os apoios na volta (o k-ésimo da permutação em k/n), mais o tremido.
	 */
	public static List<Apoio> fases(List<String> encaixes, int ordem, int manco, long semente) {
		int n = encaixes.size();
		int[] perm = new int[n];
		for (int i = 0; i < n; i++) {
			perm[i] = i;
		}
		long s = mistura(semente ^ SAL_ORDEM ^ ((long) ordem << 20));
		for (int i = n - 1; i > 0; i--) {
			s = mistura(s);
			int j = (int) Long.remainderUnsigned(s, i + 1);
			int t = perm[i];
			perm[i] = perm[j];
			perm[j] = t;
		}
		List<Apoio> l = new ArrayList<>();
		long st = mistura(semente ^ SAL_TREMIDO);
		for (int i = 0; i < n; i++) {
			st = mistura(st);
			double tremido = TREMIDO * (2.0 * ((st >>> 11) * 0x1.0p-53) - 1.0);
			double fase = ((double) perm[i] / n + tremido + 1.0) % 1.0;
			String e = encaixes.get(i);
			l.add(new Apoio(e, e.startsWith("pe_"), fase, i == manco));
		}
		return l;
	}

	/** A casa do apoio do trailer no espaço da raiz (X, Y, Z), ou null se o encaixe não é um dos 6. */
	public static double[] casaDoTrailer(String encaixe) {
		int i = DO_TRAILER.indexOf(encaixe);
		if (i < 0) {
			return null;
		}
		double z0 = encaixe.startsWith("pe_") ? PE_NO_CHAO : MAO_NO_CHAO;
		return new double[] {CASA[i][0], -z0, CASA[i][1]};
	}

	/** As voltas por segundo no máximo para a cadência do gene. */
	public static double voltasMaximas(double cadencia) {
		return VOLTAS_POR_CADENCIA * cadencia;
	}

	/**
	 * O meio passo efetivo S (px do modelo) na velocidade v (px do modelo por segundo): o do gene, ou maior, para a volta (v / D, com
	 * D = 2S / noChao) não passar de {@code voltasMax}.
	 */
	public static double passoEfetivo(double sGene, double vPx, double noChao, double voltasMax) {
		return Math.max(sGene, Math.abs(vPx) * noChao / (2.0 * voltasMax));
	}

	/** O quanto o corpo anda numa volta (px): D = 2S / noChao. */
	public static double porVolta(double s, double noChao) {
		return 2.0 * s / noChao;
	}

	/** O teto do meio passo de um apoio: a fração do comprimento da cadeia (o ombro ao punho esticado), para os dois extremos alcançarem. */
	public static final double ALCANCE_DO_PASSO = 0.3;

	/**
	 * O meio passo de UM apoio: o da criatura, preso ao alcance da cadeia dele ({@link #ALCANCE_DO_PASSO} × o comprimento). O apoio de passo
	 * menor fica menos tempo no chão ({@link #noChaoDoApoio}): todos voltam, no chão, na velocidade do corpo (nenhum escorrega), e o curto pisa
	 * mais rápido (as pernas curtas do trailer: ~4 px).
	 */
	public static double passoDoApoio(double sEf, double comprimento) {
		return Math.max(0.5, Math.min(sEf, ALCANCE_DO_PASSO * comprimento));
	}

	/** O alcance usado da cadeia: a casa fica a até {@link #CASA_NO_ALCANCE} do comprimento, os extremos do passo a até {@link #PASSO_NO_ALCANCE}. */
	public static final double CASA_NO_ALCANCE = 0.88;
	/**
	 * O chão mais longe (na vertical, × o comprimento da cadeia) que um apoio ainda pisa: a conta é UMA vez por árvore, no rastejar parado
	 * ({@link #pisa}); o ombro balança com a bacia, e a conta por quadro trocava o apoio entre pisar e não pisar.
	 */
	public static final double CHAO_NO_ALCANCE = 0.9;

	/** O apoio pisa: o chão (a casa) a até {@link #CHAO_NO_ALCANCE} do comprimento da cadeia, na vertical, do ombro no rastejar parado. */
	public static boolean pisa(double[] casa, double[] ombro, double comprimento) {
		return Math.abs(casa[1] - ombro[1]) <= CHAO_NO_ALCANCE * comprimento;
	}
	public static final double PASSO_NO_ALCANCE = 0.97;

	/**
	 * A casa e o passo AO ALCANCE da cadeia (o ombro no espaço da raiz, como o quadro o pôs; o comprimento da cadeia): a casa que passa de
	 * {@link #CASA_NO_ALCANCE} do comprimento vem para o ombro, no chão (o X e o Z na direção dela; o Y fica); e o meio passo é o que os dois
	 * extremos (Z ± S) alcançam a {@link #PASSO_NO_ALCANCE}, preso entre 0,5 e {@code sEf}. As casas do trailer ({@code criatura.py:480})
	 * passam do alcance de alguns braços no rastejar (o Blender esticava a cadeia): aqui o apoio pisa onde o braço chega.
	 *
	 * @param saida a casa ajustada (X, Y, Z)
	 * @return o meio passo do apoio (quem não pisa já saiu antes, pelo {@link #pisa})
	 */
	public static double aoAlcance(double[] casa, double[] ombro, double comprimento, double sEf, double[] saida) {
		double dx = casa[0] - ombro[0];
		double dy = casa[1] - ombro[1];
		double dz = casa[2] - ombro[2];
		saida[0] = casa[0];
		saida[1] = casa[1];
		saida[2] = casa[2];
		double alvo = CASA_NO_ALCANCE * comprimento;
		if (dx * dx + dy * dy + dz * dz > alvo * alvo) {
			// contínuo: o chão longe demais na vertical põe a casa embaixo do ombro (o raio 0), sem pular de volta para a casa crua
			double h2 = alvo * alvo - dy * dy;
			double h = Math.sqrt(dx * dx + dz * dz);
			if (h > 1e-6) {
				double k = Math.min(1.0, Math.sqrt(Math.max(0.0, h2)) / h);
				saida[0] = ombro[0] + dx * k;
				saida[2] = ombro[2] + dz * k;
			}
		}
		double ex = saida[0] - ombro[0];
		double ey = saida[1] - ombro[1];
		double ez = saida[2] - ombro[2];
		double r = PASSO_NO_ALCANCE * comprimento;
		double m2 = r * r - ex * ex - ey * ey;
		double margem = m2 > 0.0 ? Math.sqrt(m2) - Math.abs(ez) : 0.0;
		return Math.max(0.5, Math.min(sEf, margem));
	}

	/** O tempo no chão do apoio de passo {@code sK}: noChao × sK / sEf (a mesma volta D para todos). */
	public static double noChaoDoApoio(double noChao, double sEf, double sK) {
		return sEf <= 1e-9 ? noChao : noChao * sK / sEf;
	}

	/** A distância andada no mundo (blocos) em px do modelo, na escala do genoma. */
	public static double emPx(double blocos, double escala) {
		return blocos / (PX * escala);
	}

	/**
	 * O alvo do apoio na volta {@code u}: a casa mais o passo (no chão, de Z − S a Z + S: o apoio volta enquanto o corpo anda para a frente,
	 * −Z) e, no ar, o arco de volta (o cosseno do trailer) com a altura num meio seno. {@code saida}: X, Y, Z e o quanto está no ar (0 no chão,
	 * 1 no alto do arco: a mão gira de −85° a −40°, o pé de 0 a 25°).
	 */
	public static void alvo(double u, double fase, double noChao, double s, double altura, double[] casa, double[] saida) {
		double w = ((u + fase) % 1.0 + 1.0) % 1.0;
		double z;
		double y;
		double ar;
		if (w < noChao) {
			z = casa[2] - s + 2.0 * s * (w / noChao);
			y = casa[1];
			ar = 0.0;
		} else {
			double v = (w - noChao) / (1.0 - noChao);
			z = casa[2] + s - 2.0 * s * (1.0 - Math.cos(Math.PI * v)) / 2.0;
			ar = Math.sin(Math.PI * v);
			y = casa[1] - altura * ar;
		}
		saida[0] = casa[0];
		saida[1] = y;
		saida[2] = z;
		saida[3] = ar;
	}

	/** O SplitMix64 (o embaralhador das sementes). */
	public static long mistura(long z) {
		z += 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	/** Um número de 0 a 1 da semente e do sal. */
	public static double fracao(long semente, long sal) {
		return (mistura(semente ^ sal) >>> 11) * 0x1.0p-53;
	}
}
