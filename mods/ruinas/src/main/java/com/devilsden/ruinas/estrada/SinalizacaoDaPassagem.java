package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.estrada.FichaDaCancela.Cruz;
import com.devilsden.ruinas.estrada.FichaDaCancela.Lanca;
import com.devilsden.ruinas.estrada.FichaDaCancela.Mastro;
import com.devilsden.ruinas.estrada.FichaDaCancela.Sinal;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A SINALIZAÇÃO DA PASSAGEM DE NÍVEL (o M4A1a; o pedido do dono de 06/10/2026: "a clássica cancela para o trem
 * passar"; a decisão D5 de 07/10/2026: "A lança pode ser desenhada em qualquer ângulo, pois fica mais bonita
 * assim"). Para um cruzamento em nível do trilho com uma rodovia, planeja um conjunto por mão, à direita de quem
 * chega, no acostamento, antes do trilho:
 * - de baixo para cima: o pé (a cancela, com a caixa e a lança desenhadas em volta dele), 1 ou 2 postes, o sinal
 *   das duas luzes vermelhas (apagado) e a cruz da ferrovia, virados para quem chega;
 * - a lança (a ficha do pé, FichaDaCancela) no rumo da normal da rodovia, ±4°, do acostamento até o meio da pista:
 *   abaixada, levantada, quebrada (o toco pende e o resto fica no asfalto), no chão ou sumida;
 * - a placa de aviso (o losango amarelo com a cancela, sem palavra) de 40 a 70 blocos antes, em 45% das mãos.
 * Variação por passagem e por mão (nada com cara de padrão, [[nada-com-cara-de-padrao]]): a cena (fechada,
 * aberta, abandonada, arrasada, sem cancela), o estado de cada lança, do mastro, do sinal e da cruz, a altura do
 * mastro, o giro da cruz e a placa de aviso.
 *
 * Conta pura, sem nada do Minecraft: diz QUAL bloco vai em QUAL lugar (quem escreve é o EscritorDaPassagem) e
 * devolve as RESERVAS no formato da Sinalizacao ({estação de, estação até, lado de, lado até} na rodovia), para os
 * carros e os postes desviarem. Tudo sai da geometria, do greide da rodovia e do dado (sobre a semente da passagem
 * com o sal próprio, canais 1100 a 1149, plano do M4A1a 3.1): não depende da ordem dos chunks. Não lê o perfil do
 * trilho. As peças deitadas (o pedaço da lança, o mastro caído) são desenho, não bloco: só entram onde o chão da
 * estrada é plano debaixo delas (a mesma regra da Estrada: a laje, o buraco, a areia, a borda esfarelada), e as abas
 * do mastro deitado (o sinal e a cruz) nunca sobre chão mais alto nem fora da faixa. A lança presa (a abaixada e o
 * toco) passa por cima do chão mais alto debaixo dela (a laje, no máximo).
 * ⚑ Todos os números são proposta do agente (o estudo cancela.md, seção 6), para o dono ajustar pelas fotos.
 */
public final class SinalizacaoDaPassagem {
	/** O sal da passagem (plano do M4A1a, 3.1): a semente da passagem nunca é a crua do trilho nem a da rodovia. */
	public static final long SAL_PASSAGEM = 0x5A55_A6E3_CA4C_E1A1L;

	// os canais do dado (a faixa 1100-1149 da passagem e da cancela, plano do M4A1a 3.1)
	static final long C_CENA = 1100;
	static final long C_MAO_A = 1101;
	static final long C_VARIA = 1102;
	static final long C_LANCA = 1103;
	static final long C_RUMO = 1104;
	static final long C_ERGUIDA = 1105;
	static final long C_DESBOTADA = 1106;
	static final long C_TOCO = 1107;
	static final long C_PENDE = 1108;
	static final long C_SOBRA = 1109;
	static final long C_GIRO_PEDACO = 1110;
	static final long C_MASTRO = 1111;
	static final long C_POSTES = 1112;
	static final long C_SINAL = 1113;
	static final long C_CRUZ = 1114;
	static final long C_TORTA = 1115;
	static final long C_AVISO = 1116;
	static final long C_AVISO_LONGE = 1117;
	static final long C_AVISO_ESTADO = 1118;
	static final long C_AVISO_FURO = 1119;
	/** A ferrugem da placa de aviso (o dono, 07/10/2026: a dos veículos em todas as placas; Sinalizacao.grauDaFerrugem). */
	static final long C_AVISO_FERRUGEM = 1120;

	/** A chance de cada cena, na ordem de Cena: fechada, aberta, abandonada, arrasada, sem cancela. */
	static final double[] PESOS_DA_CENA = {30, 20, 33, 10, 7};
	/** Na cena abandonada, cada lança por si, na ordem de Lanca. */
	static final double[] PESOS_DA_LANCA = {20, 20, 25, 20, 15};
	/** O mastro fora da cena arrasada, na ordem de Mastro (inteiro, sem topo, derrubado, ausente). */
	static final double[] PESOS_DO_MASTRO = {85, 10, 0, 5};
	static final double[] PESOS_DO_SINAL = {55, 30, 15};
	static final double[] PESOS_DA_CRUZ = {45, 35, 20};
	/** A placa de aviso: a chance por mão e a distância antes do cruzamento (de LONGE a LONGE + MAIS_LONGE). */
	static final double CHANCE_DO_AVISO = 0.45;
	static final double LONGE = 40;
	static final double MAIS_LONGE = 30;
	/** Se o lugar sorteado não serve (o trecho destruído, a ponte, o poste de luz), a placa procura até isto mais longe. */
	static final double PROCURA_DO_AVISO = 20;
	/** O mastro: até onde procurar o lugar (antes do cruzamento) e o quanto fica longe do eixo do trilho. */
	static final double RECUO_MAXIMO = 40;
	static final double LONGE_DO_TRILHO = 4.5;
	/** A ponta da lança abaixada fica a isto do eixo do trilho (o vagão passa); as peças deitadas, a isto. */
	static final double PONTA_LONGE_DO_TRILHO = 3.0;
	static final double DEITADO_LONGE_DO_TRILHO = 2.5;
	/** A ponta da lança abaixada para antes do meio da pista. */
	static final double FOLGA_DO_MEIO = 0.3;
	/** A folga das reservas em volta de cada peça (blocos). */
	static final double FOLGA_DA_RESERVA = 0.6;
	/**
	 * As meias larguras das peças, com folga, para achar as colunas debaixo delas: a lança (0,05; o refletor da ponta,
	 * 0,08), o cano do mastro (0,125) e as abas do mastro deitado, o sinal e a cruz (até 0,69 do eixo, de 11 px).
	 */
	static final double LARGURA_DA_LANCA = 0.1;
	static final double LARGURA_DO_CANO = 0.15;
	static final double LARGURA_DAS_ABAS = 0.7;
	/** O chão debaixo da lança abaixada fica no máximo isto acima do pé (a laje da pista): a lança passa a 0,9 do pé. */
	static final double CHAO_DEBAIXO_DA_LANCA = 0.5;

	private SinalizacaoDaPassagem() {
	}

	/** A cena da passagem inteira. */
	public enum Cena { FECHADA, ABERTA, ABANDONADA, ARRASADA, SEM_CANCELA }

	/** O que vai em cada bloco (o EscritorDaPassagem traduz em bloco do jogo). */
	public enum Coisa {
		/** Tira o entulho e a planta do lugar (o pé da placa, por onde passa a haste do modelo). */
		LIVRE,
		/** O pé da cancela: o estado 0 é o inteiro (com a caixa e a lança, que vêm da ficha), 1 o toco. */
		CANCELA,
		/**
		 * O poste em pé (o mastro, ou o pé da passagem sem cancela). O estado 1 é o alto partido do mastro sem o topo (o TOCO
		 * do PecaDoPoste, com as lascas; as juntas em toda parte, 07/10/2026), e o giro o rumo de 4 das lascas (para onde o topo
		 * caiu); o 0, o cano inteiro.
		 */
		POSTE,
		/** O sinal das duas luzes: o estado é o ordinal de FichaDaCancela.Sinal, o giro o ROTATION_16. */
		SINAL,
		/** A cruz da ferrovia: o estado é o ordinal de FichaDaCancela.Cruz, o giro o ROTATION_16. */
		CRUZ,
		/** A placa de aviso: o estado é o da Placa (0 inteira, 1 torta, 2 caída, 3 toco), o giro o rumo de 4 (0 norte, 1 leste, 2 sul, 3 oeste) e a marca, furada. */
		PLACA_PASSAGEM
	}

	/** Um bloco planejado. */
	public record Bloco(int x, int y, int z, Coisa coisa, int estado, int giro, boolean marca, int ferrugem) {
		/** A peça sem ferrugem (só a placa de aviso a tem: 1 a 3). */
		public Bloco(int x, int y, int z, Coisa coisa, int estado, int giro, boolean marca) {
			this(x, y, z, coisa, estado, giro, marca, 0);
		}

	}

	/**
	 * O conjunto de uma mão: o sentido (sigma +1 para quem anda no sentido do trecho da rodovia, -1 o contrário), a
	 * estação e o lado do pé na rodovia, o pé (x, y, z), a ficha da cancela (null na passagem sem cancela) e os
	 * blocos, de baixo para cima.
	 */
	public record Mao(int sigma, double estacao, double lado, int x, int y, int z, FichaDaCancela ficha, List<Bloco> blocos) {
	}

	/** A placa de aviso de uma mão: o sentido, a estação, o pé, o estado (o nome, para as contagens) e os blocos. */
	public record Aviso(int sigma, double estacao, int x, int y, int z, String estado, List<Bloco> blocos) {
	}

	/** O plano da passagem: a cena, as mãos (0, 1 ou 2), as placas de aviso e as reservas na rodovia. */
	public record Plano(CruzamentoDeNivel cruzamento, long semente, Cena cena, List<Mao> maos, List<Aviso> avisos, List<double[]> reservas) {
		/** Todos os blocos, das mãos e das placas. */
		public List<Bloco> blocos() {
			List<Bloco> todos = new ArrayList<>();
			for (Mao m : this.maos) {
				todos.addAll(m.blocos());
			}
			for (Aviso a : this.avisos) {
				todos.addAll(a.blocos());
			}
			return todos;
		}
	}

	/** A semente da passagem: do trilho, da rodovia e do ponto, com o sal próprio. */
	public static long semente(CruzamentoDeNivel c) {
		long base = Povoados.mistura(c.trilho().semente() ^ Povoados.mistura(c.rodovia().semente()) ^ Math.round(c.sRodovia() * 4));
		return Povoados.mistura(base ^ SAL_PASSAGEM);
	}

	/** O plano da passagem (a cena pelo dado). */
	public static Plano planejar(CruzamentoDeNivel c, Povoados povoados, Greide greide, Desgaste desgaste) {
		return new Planejador(c, povoados, greide, desgaste).plano(null, false);
	}

	/** O plano com a cena forçada e, se 'avisos', a placa de aviso nas duas mãos (para a vitrine, /dd cancela vitrine). */
	public static Plano planejar(CruzamentoDeNivel c, Povoados povoados, Greide greide, Desgaste desgaste, Cena cena, boolean avisos) {
		return new Planejador(c, povoados, greide, desgaste).plano(cena, avisos);
	}

	/** O índice sorteado pelos pesos (u de 0 a 1). */
	static int escolher(double u, double[] pesos) {
		double soma = 0;
		for (double p : pesos) {
			soma += p;
		}
		double acumulado = 0;
		for (int i = 0; i < pesos.length; i++) {
			acumulado += pesos[i] / soma;
			if (u < acumulado && pesos[i] > 0) {
				return i;
			}
		}
		for (int i = pesos.length - 1; i >= 0; i--) {
			if (pesos[i] > 0) {
				return i;
			}
		}
		return 0;
	}

	/** O rumo de 4 (0 norte, 1 leste, 2 sul, 3 oeste) do vetor (dx, dz), como a Sinalizacao.rumo. */
	static int rumo4(double dx, double dz) {
		return Sinalizacao.rumo(dx, dz);
	}

	/** A distância entre os segmentos AB e CD (no plano x, z). */
	static double distancia(double ax, double az, double bx, double bz, double cx, double cz, double dx, double dz) {
		if (seCortam(ax, az, bx, bz, cx, cz, dx, dz)) {
			return 0;
		}
		return Math.min(Math.min(aoSegmento(ax, az, cx, cz, dx, dz), aoSegmento(bx, bz, cx, cz, dx, dz)),
				Math.min(aoSegmento(cx, cz, ax, az, bx, bz), aoSegmento(dx, dz, ax, az, bx, bz)));
	}

	private static boolean seCortam(double ax, double az, double bx, double bz, double cx, double cz, double dx, double dz) {
		double d1 = (bx - ax) * (cz - az) - (bz - az) * (cx - ax);
		double d2 = (bx - ax) * (dz - az) - (bz - az) * (dx - ax);
		double d3 = (dx - cx) * (az - cz) - (dz - cz) * (ax - cx);
		double d4 = (dx - cx) * (bz - cz) - (dz - cz) * (bx - cx);
		return d1 * d2 < 0 && d3 * d4 < 0;
	}

	private static double aoSegmento(double px, double pz, double ax, double az, double bx, double bz) {
		double vx = bx - ax;
		double vz = bz - az;
		double len2 = vx * vx + vz * vz;
		double u = len2 < 1e-12 ? 0 : Math.max(0, Math.min(1, ((px - ax) * vx + (pz - az) * vz) / len2));
		return Math.hypot(px - ax - vx * u, pz - az - vz * u);
	}

	/**
	 * As colunas (x, z) cujo quadrado fica a menos de 'w' do segmento de (ax, az) a (bx, bz), no plano: as que uma peça
	 * de meia largura 'w' ao longo dele cobre (deitada ou suspensa). Conta exata: a distância do segmento a cada lado do
	 * quadrado, e não pontos de tanto em tanto (o canto de uma coluna escapava entre dois pontos).
	 */
	static List<int[]> colunasDebaixo(double ax, double az, double bx, double bz, double w) {
		List<int[]> colunas = new ArrayList<>();
		int x0 = (int) Math.floor(Math.min(ax, bx) - w);
		int x1 = (int) Math.floor(Math.max(ax, bx) + w);
		int z0 = (int) Math.floor(Math.min(az, bz) - w);
		int z1 = (int) Math.floor(Math.max(az, bz) + w);
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean dentro = ax >= x && ax <= x + 1 && az >= z && az <= z + 1;
				if (dentro || Math.min(Math.min(distancia(ax, az, bx, bz, x, z, x + 1, z), distancia(ax, az, bx, bz, x + 1, z, x + 1, z + 1)),
						Math.min(distancia(ax, az, bx, bz, x + 1, z + 1, x, z + 1), distancia(ax, az, bx, bz, x, z + 1, x, z))) < w) {
					colunas.add(new int[] {x, z});
				}
			}
		}
		return colunas;
	}

	/**
	 * O mais alto que o chão da coluna (x, z) da rodovia r pode ficar (o y absoluto), para o que fica suspenso por
	 * cima dele (a lança abaixada, o toco): o acostamento no bloco inteiro; a pista na laje, se o greide pedir, ou no
	 * monte de areia da pista coberta; o entulho do trecho destruído (a regra da Estrada.pista: o buraco, a areia rasa e
	 * a borda esfarelada só abaixam). NaN fora da faixa (o talude: no corte, sobe).
	 */
	static double teto(Trecho r, Posicao p, Greide greide, Desgaste desgaste, int x, int z) {
		if (p == null) {
			return Double.NaN;
		}
		double a = Math.abs(p.lado());
		if (a >= r.via().borda) {
			return Double.NaN;
		}
		double h = greide.altura(r, p.estacao());
		int y = (int) Math.floor(h);
		if (desgaste.destruido(r, p.estacao())) {
			return y + 2;
		}
		if (a >= r.via().meiaPista) {
			return y + 1;
		}
		double cobre = desgaste.cobertura(r, p.estacao());
		if (cobre > 0.5 && desgaste.ruido(x, z, 2.0, 7) < cobre && desgaste.ruido(x, z, 3.0, 8) < cobre - 0.35) {
			return y + 2;
		}
		return h - y >= 0.5 ? y + 1.5 : y + 1;
	}

	/**
	 * O topo do que a Estrada pôs na coluna (x, z) da rodovia r, onde 'p' é a posição do meio da coluna nela (o y
	 * absoluto do chão em cima dela): a pista com a laje no meio bloco, o acostamento em bloco inteiro. NaN onde o chão
	 * não é previsível pela conta: fora da faixa (o talude, que no corte fica acima), no trecho destruído, no buraco e na
	 * pista coberta de areia (Estrada.pista). Para o que fica deitado no chão.
	 */
	static double topo(Trecho r, Posicao p, Greide greide, Desgaste desgaste, int x, int z) {
		if (p == null) {
			return Double.NaN;
		}
		double a = Math.abs(p.lado());
		if (a >= r.via().borda || desgaste.destruido(r, p.estacao())) {
			return Double.NaN;
		}
		double h = greide.altura(r, p.estacao());
		int y = (int) Math.floor(h);
		if (a >= r.via().meiaPista) {
			return y + 1;
		}
		double cobre = desgaste.cobertura(r, p.estacao());
		if (cobre > 0 && desgaste.ruido(x, z, 2.0, 7) < cobre || desgaste.buraco(x, z)) {
			return Double.NaN;
		}
		if (a > r.via().meiaPista - 0.9 && desgaste.ruido(x, z, 3.0, 9) < 0.3) {
			return y + 1;
		}
		return h - y >= 0.5 ? y + 1.5 : y + 1;
	}

	// ------------------------------------------------------------------------------------- o planejador
	/** Um lugar no acostamento: a coluna, a estação e o lado dela na rodovia. */
	private record Lugar(int x, int z, double estacao, double lado) {
	}

	private static final class Planejador {
		private final CruzamentoDeNivel c;
		private final Trecho r;
		private final Trecho trilho;
		private final Povoados povoados;
		private final Greide greide;
		private final Desgaste desgaste;
		private final long semente;
		private final int[] janelaR;
		private final int[] janelaT;
		/** Os eixos das peças deitadas desta mão ({x0, z0, x1, z1}): duas peças não se encostam. */
		private final List<double[]> ocupados = new ArrayList<>();
		private final List<double[]> reservas = new ArrayList<>();

		Planejador(CruzamentoDeNivel c, Povoados povoados, Greide greide, Desgaste desgaste) {
			this.c = c;
			this.r = c.rodovia();
			this.trilho = c.trilho();
			this.povoados = povoados;
			this.greide = greide;
			this.desgaste = desgaste;
			this.semente = semente(c);
			double[] p = Povoados.pontoNaEstacao(this.r, c.sRodovia());
			double raio = LONGE + MAIS_LONGE + 40;
			int[] jr = Povoados.indicesPerto(this.r, p[0] - raio, p[1] - raio, p[0] + raio, p[1] + raio, Povoados.PASSO);
			int[] jt = Povoados.indicesPerto(this.trilho, p[0] - raio, p[1] - raio, p[0] + raio, p[1] + raio, Povoados.PASSO);
			this.janelaR = jr != null ? jr : new int[] {0, this.r.xs().length - 1};
			this.janelaT = jt != null ? jt : new int[] {0, this.trilho.xs().length - 1};
		}

		private double dado(long b, long canal) {
			return this.povoados.dado(this.semente, b, canal);
		}

		private Posicao naRodovia(double x, double z) {
			return Povoados.posicao(this.r, x, z, this.janelaR[0], this.janelaR[1]);
		}

		private double ladoNoTrilho(double x, double z) {
			Posicao p = Povoados.posicao(this.trilho, x, z, this.janelaT[0], this.janelaT[1]);
			return p == null ? Double.NaN : p.lado();
		}

		Plano plano(Cena forcada, boolean avisosForcados) {
			Cena cena = forcada != null ? forcada : Cena.values()[escolher(this.dado(0, C_CENA), PESOS_DA_CENA)];
			int maoA = this.dado(0, C_MAO_A) < 0.5 ? 1 : -1;
			List<Mao> maos = new ArrayList<>();
			List<Aviso> avisos = new ArrayList<>();
			for (int sigma : new int[] {1, -1}) {
				this.ocupados.clear();
				Mao m = this.mao(cena, sigma, sigma == maoA);
				if (m != null) {
					maos.add(m);
				}
				if (avisosForcados || this.dado(sigma, C_AVISO) < CHANCE_DO_AVISO) {
					Aviso a = this.aviso(sigma);
					if (a != null) {
						avisos.add(a);
					}
				}
			}
			return new Plano(this.c, this.semente, cena, List.copyOf(maos), List.copyOf(avisos), List.copyOf(this.reservas));
		}

		// ----------------------------------------------------------------------------- o lugar
		/** Outra rodovia fica com a coluna (x, z), ou passa perto dela? (a Estrada dá a coluna à rodovia mais perto) */
		private boolean daOutraRodovia(int x, int z, double lado) {
			for (Trecho t : this.povoados.trechosPerto(x, z, x, z, Povoados.Via.RODOVIA.borda + Estrada.TALUDE)) {
				if (t.semente() == this.r.semente()) {
					continue;
				}
				int[] j = Povoados.indicesPerto(t, x, z, x, z, Povoados.PASSO + t.via().borda + Estrada.TALUDE);
				if (j == null) {
					continue;
				}
				Posicao p = Povoados.posicao(t, x + 0.5, z + 0.5, j[0], j[1]);
				if (p != null && (Math.abs(p.lado()) < Math.abs(lado) || Math.abs(p.lado()) < t.via().borda + 1)) {
					return true;
				}
			}
			return false;
		}

		/** A coluna do acostamento da direita de quem anda no sentido sigma, na estação s (null se não cair no acostamento). */
		private Lugar acostamento(double s, int sigma) {
			if (s < 5 || s > this.r.comprimento() - 5) {
				return null;
			}
			double[] p = Povoados.pontoNaEstacao(this.r, s);
			double[] d = Povoados.direcaoNaEstacao(this.r, s);
			double borda = this.r.via().borda;
			int x = (int) Math.floor(p[0] - d[1] * sigma * (borda - 0.5));
			int z = (int) Math.floor(p[1] + d[0] * sigma * (borda - 0.5));
			Posicao q = this.naRodovia(x + 0.5, z + 0.5);
			if (q == null || Math.signum(q.lado()) != sigma || Math.abs(q.lado()) < this.r.via().meiaPista || Math.abs(q.lado()) >= borda) {
				return null;
			}
			return new Lugar(x, z, q.estacao(), q.lado());
		}

		/** O trecho em volta da estação está inteiro (sem pedaço destruído) e a coluna não é de ponte? */
		private boolean firme(Lugar l, double folga) {
			for (double ds = -folga; ds <= folga; ds += 1) {
				if (this.desgaste.destruido(this.r, l.estacao() + ds)) {
					return false;
				}
			}
			double h = this.greide.altura(this.r, l.estacao());
			return h - this.greide.chaoEm(l.x(), l.z()) - 1 <= Estrada.VAO_DA_PONTE;
		}

		/** A lança presa de uma mão, planejada: o rumo, o pivô (relativo ao canto do pé) e o comprimento abaixada. */
		private record Braco(float rumo, double[] pivo, double total) {
		}

		/**
		 * A lança presa da mão sigma no lugar l: o rumo da normal da rodovia (do acostamento para o meio da pista),
		 * ±4°; o pivô (PoseDaCancela, atrás do mastro); o comprimento, do pivô até FOLGA_DO_MEIO antes do meio da
		 * pista (de 2 a 5). Null se o pivô cair fora da rodovia.
		 */
		private Braco braco(Lugar l, int sigma) {
			double[] d = Povoados.direcaoNaEstacao(this.r, l.estacao());
			double rumoNormal = PoseDaCancela.rumoDoVetor(sigma * d[1], -sigma * d[0]);
			float rumo = (float) (rumoNormal + this.dado(sigma, C_RUMO) * 8 - 4);
			double[] pv = PoseDaCancela.pivo(FichaDaCancela.abaixada(rumo, 1));
			Posicao ondePivo = this.naRodovia(l.x() + pv[0], l.z() + pv[2]);
			if (ondePivo == null) {
				return null;
			}
			return new Braco(rumo, pv, Math.max(2.0, Math.min(5.0, Math.abs(ondePivo.lado()) - FOLGA_DO_MEIO)));
		}

		/** O chão mais alto (relativo ao pé, y0) debaixo da lança presa até 'comprimento' do pivô, na horizontal; NaN fora da faixa. */
		private double chaoDebaixo(Lugar l, Braco b, double comprimento, int y0) {
			double[] v = PoseDaCancela.vetorDoRumo(b.rumo());
			double ax = l.x() + b.pivo()[0];
			double az = l.z() + b.pivo()[2];
			double maior = Double.NEGATIVE_INFINITY;
			for (int[] c : colunasDebaixo(ax, az, ax + v[0] * comprimento, az + v[1] * comprimento, LARGURA_DA_LANCA)) {
				double t = teto(this.r, this.naRodovia(c[0] + 0.5, c[1] + 0.5), this.greide, this.desgaste, c[0], c[1]);
				if (Double.isNaN(t)) {
					return Double.NaN;
				}
				maior = Math.max(maior, t - y0);
			}
			return maior;
		}

		/**
		 * O lugar do mastro da mão sigma: o primeiro acostamento antes do cruzamento (de 2 a RECUO_MAXIMO blocos)
		 * do lado do trilho de onde vem quem chega, a LONGE_DO_TRILHO do eixo, com a ponta da lança abaixada (a
		 * de verdade: o rumo com o desvio, o pivô atrás do mastro) a PONTA_LONGE_DO_TRILHO (cancela.md, 6.1), e o
		 * chão debaixo dela no máximo na laje (⛑ 07/10/2026, a revisão: no degrau do greide, a pista do lado fica um
		 * bloco acima e enterrava a ponta da lança; no monte de areia, também).
		 */
		private Lugar lugarDoMastro(int sigma) {
			double[] longe = Povoados.pontoNaEstacao(this.r, this.c.sRodovia() - sigma * 60.0);
			double ref = Math.signum(this.ladoNoTrilho(longe[0], longe[1]));
			if (ref == 0 || Double.isNaN(ref)) {
				return null;
			}
			for (double e = 2; e <= RECUO_MAXIMO; e += 0.5) {
				double s = this.c.sRodovia() - sigma * e;
				Lugar l = this.acostamento(s, sigma);
				if (l == null) {
					continue;
				}
				double lm = this.ladoNoTrilho(l.x() + 0.5, l.z() + 0.5);
				if (Math.signum(lm) != ref || Math.abs(lm) < LONGE_DO_TRILHO) {
					continue;
				}
				Braco b = this.braco(l, sigma);
				if (b == null) {
					continue;
				}
				double[] v = PoseDaCancela.vetorDoRumo(b.rumo());
				double lp = this.ladoNoTrilho(l.x() + b.pivo()[0] + v[0] * b.total(), l.z() + b.pivo()[2] + v[1] * b.total());
				if (Math.signum(lp) != ref || Math.abs(lp) < PONTA_LONGE_DO_TRILHO) {
					continue;
				}
				int y0 = (int) Math.floor(this.greide.altura(this.r, l.estacao())) + 1;
				if (!(this.chaoDebaixo(l, b, b.total(), y0) <= CHAO_DEBAIXO_DA_LANCA)) {
					continue;
				}
				if (this.daOutraRodovia(l.x(), l.z(), l.lado()) || !this.firme(l, 2)) {
					continue;
				}
				return l;
			}
			return null;
		}

		// ----------------------------------------------------------------------------- o chão das peças deitadas
		private double topo(int x, int z) {
			return SinalizacaoDaPassagem.topo(this.r, this.naRodovia(x + 0.5, z + 0.5), this.greide, this.desgaste, x, z);
		}

		/**
		 * Cabe uma peça deitada de 'comprimento' blocos, de (ax, az) no rumo dado? O chão debaixo do corpo dela (as
		 * colunas a até 'corpo' do eixo: o gomo da lança, o cano do mastro) tem de ser plano, o mesmo topo em todas;
		 * as abas (as colunas a até 'aba' do eixo, de 'desde' blocos até o fim: o sinal e a cruz do mastro deitado, de
		 * frente para cima, de 0,25 a 0,56 acima do chão) não podem cair em chão mais alto nem fora da faixa, onde o
		 * talude do corte fica um bloco acima (⛑ 07/10/2026, a revisão: só o eixo era conferido, de 0,5 em 0,5, e a aba
		 * entrava na laje da pista ou no talude). E longe do trilho (do lado de quem chega) e das outras peças desta mão.
		 * Devolve o chão relativo ao pé (y0), ou NaN.
		 */
		private double deitar(double ax, double az, double rumo, double comprimento, double corpo, double desde, double aba, int y0, double ref) {
			double[] v = PoseDaCancela.vetorDoRumo(rumo);
			double bx = ax + v[0] * comprimento;
			double bz = az + v[1] * comprimento;
			double topo = Double.NaN;
			for (int[] k : colunasDebaixo(ax, az, bx, bz, corpo)) {
				double t = this.topo(k[0], k[1]);
				if (Double.isNaN(t) || !Double.isNaN(topo) && t != topo) {
					return Double.NaN;
				}
				topo = t;
			}
			if (aba > corpo) {
				for (int[] k : colunasDebaixo(ax + v[0] * desde, az + v[1] * desde, bx, bz, aba)) {
					double t = this.topo(k[0], k[1]);
					if (Double.isNaN(t) || t > topo) {
						return Double.NaN;
					}
				}
			}
			int n = (int) Math.ceil(comprimento / 0.5);
			for (int i = 0; i <= n; i++) {
				double u = Math.min(comprimento, i * 0.5);
				double lt = this.ladoNoTrilho(ax + v[0] * u, az + v[1] * u);
				if (Math.signum(lt) != ref || Math.abs(lt) < DEITADO_LONGE_DO_TRILHO) {
					return Double.NaN;
				}
			}
			for (double[] o : this.ocupados) {
				if (distancia(ax, az, bx, bz, o[0], o[1], o[2], o[3]) < 0.45) {
					return Double.NaN;
				}
			}
			return topo - y0;
		}

		private void ocupar(double ax, double az, double rumo, double comprimento) {
			double[] v = PoseDaCancela.vetorDoRumo(rumo);
			this.ocupados.add(new double[] {ax, az, ax + v[0] * comprimento, az + v[1] * comprimento});
		}

		/** Uma peça deitada que coube: o começo, o rumo e o chão relativo ao pé. */
		private record Deitada(double x, double z, double rumo, double y) {
		}

		/**
		 * Procura onde deitar uma peça de 'comprimento' blocos perto do pé: primeiro no acostamento, para longe do
		 * trilho (começando 'recuo' blocos depois do meio da coluna), girada de 0 a ±10°; depois atravessada na pista
		 * da mão, saindo do pé, a ±20 a ±50° da normal; depois no acostamento para o lado do trilho; por fim,
		 * atravessada na pista começando já no asfalto (1,5 depois do meio do pé). Null se não couber em nenhum (o chão
		 * debaixo dela tem de ser plano: no morro, com o degrau no meio, não cabe). O mastro deitado, com as abas de
		 * 0,7, não cabe no acostamento de 1 bloco (a aba de fora cai no talude): fica atravessado na pista.
		 */
		private Deitada procurar(Lugar l, int sigma, double comprimento, double recuo, double corpo, double desde, double aba, int y0, double ref) {
			double[] d = Povoados.direcaoNaEstacao(this.r, l.estacao());
			double cx = l.x() + 0.5;
			double cz = l.z() + 0.5;
			// para longe do trilho: contra o sentido de quem chega (-sigma · direção)
			double ux = -sigma * d[0];
			double uz = -sigma * d[1];
			double rumoLonge = PoseDaCancela.rumoDoVetor(ux, uz);
			for (double giro : new double[] {0, 5, -5, 10, -10}) {
				double ax = cx + ux * recuo;
				double az = cz + uz * recuo;
				double y = this.deitar(ax, az, rumoLonge + giro, comprimento, corpo, desde, aba, y0, ref);
				if (!Double.isNaN(y)) {
					return new Deitada(ax, az, rumoLonge + giro, y);
				}
			}
			double rumoPista = PoseDaCancela.rumoDoVetor(sigma * d[1], -sigma * d[0]);
			double[] v = PoseDaCancela.vetorDoRumo(rumoPista);
			for (double giro : new double[] {35, -35, 50, -50, 20, -20}) {
				double ax = cx + v[0] * 0.6;
				double az = cz + v[1] * 0.6;
				double y = this.deitar(ax, az, rumoPista + giro, comprimento, corpo, desde, aba, y0, ref);
				if (!Double.isNaN(y)) {
					return new Deitada(ax, az, rumoPista + giro, y);
				}
			}
			// por último, no acostamento para o lado do trilho (se ficar longe dele: o deitar confere)
			for (double giro : new double[] {0, 5, -5, 10, -10}) {
				double ax = cx - ux * recuo;
				double az = cz - uz * recuo;
				double y = this.deitar(ax, az, rumoLonge + 180 + giro, comprimento, corpo, desde, aba, y0, ref);
				if (!Double.isNaN(y)) {
					return new Deitada(ax, az, rumoLonge + 180 + giro, y);
				}
			}
			// atravessada na pista, já no asfalto: no trecho com a laje (o asfalto meio bloco acima do acostamento), a
			// peça que sai do pé fica com o degrau no meio (⛑ 07/10/2026: com as abas conferidas, o mastro deitado só
			// cabia na pista sem laje, e 60% dos mastros caídos viravam "ausente")
			for (double giro : new double[] {35, -35, 50, -50, 20, -20}) {
				double ax = cx + v[0] * 1.5;
				double az = cz + v[1] * 1.5;
				double y = this.deitar(ax, az, rumoPista + giro, comprimento, corpo, desde, aba, y0, ref);
				if (!Double.isNaN(y)) {
					return new Deitada(ax, az, rumoPista + giro, y);
				}
			}
			return null;
		}

		// ----------------------------------------------------------------------------- uma mão
		private Mao mao(Cena cena, int sigma, boolean maoA) {
			Lugar l = this.lugarDoMastro(sigma);
			if (l == null) {
				return null;
			}
			double[] longe = Povoados.pontoNaEstacao(this.r, this.c.sRodovia() - sigma * 60.0);
			double ref = Math.signum(this.ladoNoTrilho(longe[0], longe[1]));
			int y0 = (int) Math.floor(this.greide.altura(this.r, l.estacao())) + 1;
			double[] d = Povoados.direcaoNaEstacao(this.r, l.estacao());

			// os estados (cancela.md, 6.3)
			Lanca lanca = switch (cena) {
				case FECHADA -> maoA || this.dado(sigma, C_VARIA) >= 0.25 ? Lanca.ABAIXADA : Lanca.QUEBRADA;
				case ABERTA -> maoA || this.dado(sigma, C_VARIA) >= 0.30 ? Lanca.LEVANTADA : Lanca.SEM_LANCA;
				case ABANDONADA -> Lanca.values()[escolher(this.dado(sigma, C_LANCA), PESOS_DA_LANCA)];
				case ARRASADA -> this.dado(sigma, C_LANCA) < 0.5 ? Lanca.NO_CHAO : Lanca.SEM_LANCA;
				case SEM_CANCELA -> Lanca.SEM_LANCA;
			};
			Mastro mastro = cena == Cena.ARRASADA ? this.dado(sigma, C_MASTRO) < 0.6 ? Mastro.DERRUBADO : Mastro.SEM_TOPO
					: cena == Cena.SEM_CANCELA ? Mastro.INTEIRO : Mastro.values()[escolher(this.dado(sigma, C_MASTRO), PESOS_DO_MASTRO)];
			Sinal sinal = Sinal.values()[escolher(this.dado(sigma, C_SINAL), PESOS_DO_SINAL)];
			Cruz cruz = Cruz.values()[escolher(this.dado(sigma, C_CRUZ), PESOS_DA_CRUZ)];
			double torta = this.dado(sigma, C_TORTA);
			int giroDaCruz = torta < 0.1 ? -1 : torta < 0.2 ? 1 : 0;
			int postes = this.dado(sigma, C_POSTES) < 0.4 ? 2 : 1;
			boolean desbotada = this.dado(sigma, C_DESBOTADA) < 0.35;

			// a lança: no rumo da normal (do acostamento para o meio da pista), ±4° (a mesma conta do lugarDoMastro)
			Braco braco = this.braco(l, sigma);
			float rumo = braco.rumo();
			double total = braco.total();
			float erguida = 0;
			float comprimento = 0;
			Deitada pedaco = null;
			double pedacoComprimento = 0;
			switch (lanca) {
				case ABAIXADA -> {
					erguida = (float) (this.dado(sigma, C_ERGUIDA) * 3);
					comprimento = (float) total;
				}
				case LEVANTADA -> {
					erguida = (float) (72 + this.dado(sigma, C_ERGUIDA) * 16);
					comprimento = (float) total;
				}
				case QUEBRADA -> {
					erguida = (float) -(5 + this.dado(sigma, C_PENDE) * 20);
					comprimento = (float) Math.min(total - 0.8, 0.6 + this.dado(sigma, C_TOCO) * 1.2);
					// o toco pende só até a ponta (o ponto mais baixo dele) encostar no chão mais alto debaixo dele: a laje da
					// pista fica meio bloco acima do pé (⛑ 07/10/2026, a revisão: 1,8 bloco pendendo 25° descia a ponta a 0,15
					// do pé, e 142 de 699 tocos entravam no asfalto). O lugarDoMastro garante o chão na laje, no máximo.
					double folga = PoseDaCancela.PIVO_Y - PoseDaCancela.MEIA_ALTURA_DA_LANCA - this.chaoDebaixo(l, braco, comprimento, y0);
					erguida = (float) -Math.min(-erguida, Math.toDegrees(Math.asin(Math.max(0, Math.min(1, folga / comprimento)))));
					pedacoComprimento = total - comprimento - this.dado(sigma, C_SOBRA) * 0.2;
					FichaDaCancela toco = new FichaDaCancela(Lanca.QUEBRADA, rumo, erguida, comprimento, desbotada, 0, 0, 0, 0, 0, 0, mastro, 0, 0, 0,
							0, 0, 0, sinal, cruz);
					double[] quebra = PoseDaCancela.pontaDaLanca(toco);
					double ax = l.x() + quebra[0];
					double az = l.z() + quebra[2];
					double g0 = (this.dado(sigma, C_GIRO_PEDACO) * 2 - 1) * 35;
					for (double giro : new double[] {g0, -g0, g0 / 2, -g0 / 2, 0}) {
						double y = this.deitar(ax, az, rumo + giro, pedacoComprimento, LARGURA_DA_LANCA, 0, 0, y0, ref);
						if (!Double.isNaN(y)) {
							pedaco = new Deitada(ax, az, rumo + giro, y);
							this.ocupar(ax, az, rumo + giro, pedacoComprimento);
							break;
						}
					}
				}
				default -> {
				}
			}

			// o mastro deitado (o alto que caiu, ou o mastro inteiro derrubado)
			Deitada deitado = null;
			int postesDeitados = 0;
			if (mastro == Mastro.SEM_TOPO || mastro == Mastro.DERRUBADO) {
				postesDeitados = mastro == Mastro.DERRUBADO ? postes + 1 : 0;
				double comp = postesDeitados + 2.25;
				deitado = this.procurar(l, sigma, comp, mastro == Mastro.DERRUBADO ? 0.3 : 1.0, LARGURA_DO_CANO, postesDeitados, LARGURA_DAS_ABAS, y0, ref);
				if (deitado != null) {
					this.ocupar(deitado.x(), deitado.z(), deitado.rumo(), comp);
				}
			}
			// a lança inteira no chão
			if (lanca == Lanca.NO_CHAO) {
				pedacoComprimento = total;
				pedaco = this.procurar(l, sigma, total, 0.6, LARGURA_DA_LANCA, 0, 0, y0, ref);
				if (pedaco != null) {
					this.ocupar(pedaco.x(), pedaco.z(), pedaco.rumo(), total);
				} else {
					lanca = Lanca.SEM_LANCA;
				}
			}
			if (pedaco == null) {
				pedacoComprimento = 0;
			}
			Mastro naFicha = (mastro == Mastro.SEM_TOPO || mastro == Mastro.DERRUBADO) && deitado == null ? Mastro.AUSENTE : mastro;
			FichaDaCancela ficha = cena == Cena.SEM_CANCELA ? null
					: new FichaDaCancela(lanca, rumo, erguida, comprimento, desbotada, pedaco == null ? 0 : (float) (pedaco.x() - l.x()),
							pedaco == null ? 0 : (float) pedaco.y(), pedaco == null ? 0 : (float) (pedaco.z() - l.z()),
							pedaco == null ? 0 : (float) pedaco.rumo(), 0, (float) pedacoComprimento, naFicha,
							deitado == null ? 0 : (float) (deitado.x() - l.x()), deitado == null ? 0 : (float) deitado.y(),
							deitado == null ? 0 : (float) (deitado.z() - l.z()), deitado == null ? 0 : (float) deitado.rumo(), 0, postesDeitados, sinal, cruz);

			// os blocos, de baixo para cima
			List<Bloco> blocos = new ArrayList<>();
			int y = y0;
			if (cena == Cena.SEM_CANCELA) {
				blocos.add(new Bloco(l.x(), y++, l.z(), Coisa.POSTE, 0, 0, false));
			} else {
				blocos.add(new Bloco(l.x(), y++, l.z(), Coisa.CANCELA, mastro == Mastro.DERRUBADO ? 1 : 0, 0, false));
			}
			if (mastro == Mastro.INTEIRO || mastro == Mastro.SEM_TOPO) {
				// sem o topo, o alto do mastro é o toco partido, com as lascas para o lado em que o topo caiu (ou para longe do
				// trilho, se ele sumiu): as juntas em toda parte, 07/10/2026; antes, o cano cortado reto
				double[] caiu = deitado != null ? PoseDaCancela.vetorDoRumo(deitado.rumo()) : new double[] {-sigma * d[0], -sigma * d[1]};
				int lascas = Sinalizacao.rumo(caiu[0], caiu[1]);
				for (int i = 0; i < postes; i++) {
					boolean partido = mastro == Mastro.SEM_TOPO && i == postes - 1;
					blocos.add(new Bloco(l.x(), y++, l.z(), Coisa.POSTE, partido ? 1 : 0, partido ? lascas : 0, false));
				}
			}
			if (mastro == Mastro.INTEIRO) {
				// virados para quem chega
				int giro = PoseDaCancela.rotacao16(PoseDaCancela.rumoDoVetor(-sigma * d[0], -sigma * d[1]));
				blocos.add(new Bloco(l.x(), y++, l.z(), Coisa.SINAL, sinal.ordinal(), giro, false));
				blocos.add(new Bloco(l.x(), y, l.z(), Coisa.CRUZ, cruz.ordinal(), Math.floorMod(giro + giroDaCruz, 16), false));
			}
			this.reservar(l, ficha);
			return new Mao(sigma, l.estacao(), l.lado(), l.x(), y0, l.z(), ficha, List.copyOf(blocos));
		}

		/** A reserva da mão: o retângulo (estação, lado) que cobre o pé, a caixa, a lança e as peças deitadas, com folga. */
		private void reservar(Lugar l, FichaDaCancela f) {
			List<double[]> pontos = new ArrayList<>();
			pontos.add(new double[] {l.x() - 0.25, l.z() - 0.25});
			pontos.add(new double[] {l.x() + 1.25, l.z() - 0.25});
			pontos.add(new double[] {l.x() - 0.25, l.z() + 1.25});
			pontos.add(new double[] {l.x() + 1.25, l.z() + 1.25});
			if (f != null) {
				double[] pv = PoseDaCancela.pivo(f);
				pontos.add(new double[] {l.x() + pv[0], l.z() + pv[2]});
				if (f.lancaNaCaixa()) {
					double[] pt = PoseDaCancela.pontaDaLanca(f);
					pontos.add(new double[] {l.x() + pt[0], l.z() + pt[2]});
				}
				if (f.temPedaco()) {
					double[] e = PoseDaCancela.eixoDoPedaco(f);
					pontos.add(new double[] {l.x() + e[0], l.z() + e[2]});
					pontos.add(new double[] {l.x() + e[3], l.z() + e[5]});
				}
				if (f.mastroDeitado()) {
					double[] e = PoseDaCancela.eixoDoMastro(f);
					pontos.add(new double[] {l.x() + e[0], l.z() + e[2]});
					pontos.add(new double[] {l.x() + e[3], l.z() + e[5]});
				}
			}
			this.reservas.add(this.caixa(pontos, FOLGA_DA_RESERVA));
		}

		/** O retângulo {s0, s1, l0, l1} na rodovia que cobre os pontos, com folga. */
		private double[] caixa(List<double[]> pontos, double folga) {
			double s0 = Double.MAX_VALUE;
			double s1 = -Double.MAX_VALUE;
			double l0 = Double.MAX_VALUE;
			double l1 = -Double.MAX_VALUE;
			for (double[] p : pontos) {
				Posicao q = this.naRodovia(p[0], p[1]);
				s0 = Math.min(s0, q.estacao());
				s1 = Math.max(s1, q.estacao());
				l0 = Math.min(l0, q.lado());
				l1 = Math.max(l1, q.lado());
			}
			return new double[] {s0 - folga, s1 + folga, l0 - folga, l1 + folga};
		}

		// ----------------------------------------------------------------------------- a placa de aviso
		/** Há um poste de luz (Estrada.postes) do lado 'lado' a menos de 'folga' da estação s? (a mesma conta da Sinalizacao) */
		private boolean posteDeLuz(double s, int lado, double folga) {
			double espaco = Estrada.ESPACO_POSTE;
			for (long k = (long) Math.floor((s - folga) / espaco) - 1; k <= (long) Math.ceil((s + folga) / espaco); k++) {
				double sk = k * espaco + espaco / 2;
				int ladoK = (k & 1) == 0 ? 1 : -1;
				if (ladoK == lado && Math.abs(sk - s) < folga && sk >= Desgaste.INTEIRA_PERTO_DO_POVOADO
						&& sk <= this.r.comprimento() - Desgaste.INTEIRA_PERTO_DO_POVOADO && !this.desgaste.destruido(this.r, sk)) {
					return true;
				}
			}
			return false;
		}

		/**
		 * A placa de aviso da mão sigma: o losango amarelo com a cancela, no acostamento da direita, de 40 a 70 blocos
		 * antes do cruzamento, virada para quem chega. Fora do trecho destruído, da ponte, de outra rodovia e dos postes
		 * de luz. Inteira 45%, torta 22%, caída 15% (atrás do pé, se o chão for plano; senão, o toco), toco 12%, sumida
		 * 6%; furada 30% (os mesmos números das placas da Sinalizacao).
		 */
		private Aviso aviso(int sigma) {
			double alvo = LONGE + this.dado(sigma, C_AVISO_LONGE) * MAIS_LONGE;
			Lugar l = null;
			for (double e = alvo; e <= alvo + PROCURA_DO_AVISO && l == null; e += 0.5) {
				Lugar q = this.acostamento(this.c.sRodovia() - sigma * e, sigma);
				if (q != null && !this.posteDeLuz(q.estacao(), sigma, 4) && !this.daOutraRodovia(q.x(), q.z(), q.lado()) && this.firme(q, 5)) {
					l = q;
				}
			}
			if (l == null) {
				return null;
			}
			double[] d = Povoados.direcaoNaEstacao(this.r, l.estacao());
			int facing = rumo4(-sigma * d[0], -sigma * d[1]);
			int y = (int) Math.floor(this.greide.altura(this.r, l.estacao())) + 1;
			double sorteio = this.dado(sigma, C_AVISO_ESTADO);
			boolean furada = this.dado(sigma, C_AVISO_FURO) < 0.3;
			int ferrugem = Sinalizacao.grauDaFerrugem(this.dado(sigma, C_AVISO_FERRUGEM));
			List<Bloco> bl = new ArrayList<>();
			List<double[]> pontos = new ArrayList<>();
			pontos.add(new double[] {l.x() - 0.5, l.z() - 0.5});
			pontos.add(new double[] {l.x() + 1.5, l.z() + 1.5});
			String estado;
			if (sorteio < 0.67) {
				estado = sorteio < 0.45 ? "inteira" : "torta";
				bl.add(new Bloco(l.x(), y, l.z(), Coisa.LIVRE, 0, 0, false));
				bl.add(new Bloco(l.x(), y + 1, l.z(), Coisa.PLACA_PASSAGEM, sorteio < 0.45 ? 0 : 1, facing, furada, ferrugem));
			} else if (sorteio < 0.82) {
				// caída de costas, um bloco atrás do pé (para o lado do cruzamento), se o chão de lá for o mesmo
				int[] frente = Sinalizacao.passo(facing);
				int cx = l.x() - frente[0];
				int cz = l.z() - frente[1];
				double t = this.topo(cx, cz);
				if (!Double.isNaN(t) && t == Math.floor(t)) {
					estado = "caida";
					bl.add(new Bloco(l.x(), y, l.z(), Coisa.PLACA_PASSAGEM, 3, facing, false, ferrugem));
					bl.add(new Bloco(cx, (int) t, cz, Coisa.PLACA_PASSAGEM, 2, facing, furada, ferrugem));
					pontos.add(new double[] {cx - 0.5, cz - 0.5});
					pontos.add(new double[] {cx + 1.5, cz + 1.5});
				} else {
					estado = "toco";
					bl.add(new Bloco(l.x(), y, l.z(), Coisa.PLACA_PASSAGEM, 3, facing, false, ferrugem));
				}
			} else if (sorteio < 0.94) {
				estado = "toco";
				bl.add(new Bloco(l.x(), y, l.z(), Coisa.PLACA_PASSAGEM, 3, facing, false, ferrugem));
			} else {
				return null;
			}
			this.reservas.add(this.caixa(pontos, 0));
			return new Aviso(sigma, l.estacao(), l.x(), y, l.z(), estado + (furada && !estado.equals("toco") ? ", furada" : ""), List.copyOf(bl));
		}
	}
}
