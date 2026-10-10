package com.devilsden.terra.vulcao;

/**
 * ONDE FICAM OS VULCÕES de um mundo. Pedido do dono (03/10/2026): o bioma vulcânico é o mais raro do
 * jogo (5% do mapa), cada um com cerca de 1 km e um vulcão de ~100 blocos no centro.
 *
 * O mundo é dividido em quadrados de CELULA × CELULA blocos, e cada quadrado tem UM vulcão, num
 * ponto sorteado pela semente do mundo. Em volta do centro:
 * - a REGIÃO vulcânica (o bioma): um disco de raio ~RAIO_REGIAO, com a borda ondulada;
 * - o CONE: ALTURA blocos acima do chão no centro (um platô de RAIO_TOPO, onde fica a caldeira),
 *   descendo até o chão em RAIO_CONE, mais íngreme perto do topo.
 *
 * Tudo aqui é conta pura, sem nada do Minecraft: o mesmo número decide o relevo e o bioma
 * (DensidadeVulcao) e as features (Caldeira, CrateraDeLava). Os testes conferem a geometria. O
 * "sal" que muda com a semente do mundo vem de SalDosVulcoes.
 */
public final class Vulcoes {
	/** Um vulcão por quadrado deste lado: a região ocupa ~5% do quadrado (π·520² / 4096²). */
	public static final int CELULA = 4096;
	/** Raio médio da região vulcânica: ~1 km de diâmetro. */
	public static final double RAIO_REGIAO = 520;
	/** As ondas da borda somam no máximo esta fração do raio: a região vai de 0,89 a 1,11 × o raio. */
	static final double ONDAS = 0.11;
	/** O centro fica a pelo menos isto da borda do quadrado: a região (até 578) nunca sai dele. */
	static final int MARGEM = 660;
	/** O cone: ALTURA blocos no platô do topo (raio RAIO_TOPO), chegando ao chão em RAIO_CONE. */
	public static final double ALTURA = 100;
	public static final double RAIO_TOPO = 20;
	public static final double RAIO_CONE = 300;
	/** Acima de 1, a encosta é côncava: íngreme no alto, suave no pé. */
	static final double CURVA = 1.7;

	/** O centro de um vulcão, com uma semente própria (a borda e as ondas dele). */
	public record Centro(int x, int z, long semente) {
		public double distancia(double px, double pz) {
			double dx = px - this.x;
			double dz = pz - this.z;
			return Math.sqrt(dx * dx + dz * dz);
		}
	}

	private Vulcoes() {
	}

	/** Um ruído amostrado em (x, y, z): o NormalNoise.getValue do jogo (SalDosVulcoes) ou o mesmo ruído refeito num teste. */
	@FunctionalInterface
	public interface Ruido {
		double em(double x, double y, double z);
	}

	/**
	 * O "sal" do mundo pelo ruído dos vulcões: as três amostras, longe uma da outra (o lugar delas fica só aqui: o jogo, pelo
	 * SalDosVulcoes, e os testes que refazem o ruído de uma semente, 10/10/2026, a caixa do roteiro m4a2-fg, usam a mesma conta).
	 */
	public static long salDoRuido(Ruido ruido) {
		return salDeAmostras(ruido.em(0.5, 0.0, 0.5), ruido.em(10000.25, 0.0, -30000.75), ruido.em(-77777.5, 0.0, 55555.5));
	}

	/** Junta três amostras de ruído num só número (o "sal" do mundo, ver SalDosVulcoes). */
	public static long salDeAmostras(double a, double b, double c) {
		return mistura(Double.doubleToLongBits(a) ^ mistura(Double.doubleToLongBits(b) ^ mistura(Double.doubleToLongBits(c))));
	}

	/** splitmix64: espalha os bits, para números vizinhos darem resultados sem relação. */
	static long mistura(long z) {
		z += 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	/** O vulcão do quadrado (cx, cz). */
	public static Centro centroDaCelula(long sal, int cx, int cz) {
		long h = mistura(sal ^ mistura(cx * 0x632BE59BD9B4E019L + cz));
		long vao = CELULA - 2L * MARGEM;
		int x = cx * CELULA + MARGEM + (int) Math.floorMod(mistura(h ^ 1L), vao);
		int z = cz * CELULA + MARGEM + (int) Math.floorMod(mistura(h ^ 2L), vao);
		return new Centro(x, z, mistura(h ^ 3L));
	}

	/** O vulcão do quadrado onde (x, z) está. A região dele nunca sai do próprio quadrado. */
	public static Centro centro(long sal, int x, int z) {
		return centroDaCelula(sal, Math.floorDiv(x, CELULA), Math.floorDiv(z, CELULA));
	}

	/** O vulcão mais perto de (x, z), olhando o quadrado e os 8 vizinhos (câmera, fumaça). */
	public static Centro maisPerto(long sal, int x, int z) {
		int cx = Math.floorDiv(x, CELULA);
		int cz = Math.floorDiv(z, CELULA);
		Centro melhor = null;
		double menor = Double.MAX_VALUE;
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				Centro c = centroDaCelula(sal, cx + i, cz + j);
				double d = c.distancia(x, z);
				if (d < menor) {
					menor = d;
					melhor = c;
				}
			}
		}
		return melhor;
	}

	/** O raio da região na direção 'angulo' (radianos): 4 ondas de fase sorteada fazem a borda. */
	public static double raioDaRegiao(Centro c, double angulo) {
		double soma = 0;
		long h = c.semente();
		for (int k = 2; k <= 5; k++) {
			h = mistura(h);
			double fase = (h >>> 11) * 0x1.0p-53 * 2 * Math.PI;
			soma += ONDAS / 4 * Math.sin(k * angulo + fase);
		}
		return RAIO_REGIAO * (1 + soma);
	}

	/** (x, z) está dentro da região vulcânica? */
	public static boolean naRegiao(long sal, int x, int z) {
		Centro c = centro(sal, x, z);
		double dx = x - c.x();
		double dz = z - c.z();
		double d2 = dx * dx + dz * dz;
		double maximo = RAIO_REGIAO * (1 + ONDAS);
		if (d2 > maximo * maximo) {
			return false;
		}
		double minimo = RAIO_REGIAO * (1 - ONDAS);
		if (d2 < minimo * minimo) {
			return true;
		}
		return Math.sqrt(d2) < raioDaRegiao(c, Math.atan2(dz, dx));
	}

	/** Quantos blocos o cone sobe acima do chão em volta, a 'd' blocos do centro. */
	public static double alturaDoCone(double d) {
		if (d <= RAIO_TOPO) {
			return ALTURA;
		}
		if (d >= RAIO_CONE) {
			return 0;
		}
		double s = (d - RAIO_TOPO) / (RAIO_CONE - RAIO_TOPO);
		return ALTURA * Math.pow(1 - s, CURVA);
	}

	/** A altura do cone em (x, z), contando o vulcão do quadrado. */
	public static double alturaDoCone(long sal, int x, int z) {
		Centro c = centro(sal, x, z);
		double dx = x - c.x();
		double dz = z - c.z();
		double d2 = dx * dx + dz * dz;
		if (d2 >= RAIO_CONE * RAIO_CONE) {
			return 0;
		}
		return alturaDoCone(Math.sqrt(d2));
	}
}
