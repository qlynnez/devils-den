package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS FIOS DA REDE DA RODOVIA, pela conta (a atualização de variação, a frente 1E, 17/10/2026; o plano da variação §5.4 B; o molde da cancela:
 * a FichaDaCancela vai no BE do pé e o cliente desenha). O fio NÃO é bloco: nenhum chunk o corta. Cada poste de pé que segura fio (o de
 * metal com o isolador, o de madeira com a cruzeta) desenha os DOIS MEIOS-VÃOS dele (do alto dele até o meio do vão, de cada lado: o fio
 * não some inteiro quando um chunk descarrega); quando o vizinho caiu, quebrou ou sumiu, desenha o vão inteiro (o fio ao chão, o pendurado).
 * Por vão (a semente do trecho e o k menor, o mesmo dado dos dois lados): ESTICADO (o metal 74%, a madeira 76%), SEM_FIO (16%) ou um fio
 * PARTIDO pendurado (8%); na madeira sem fio, nenhum. A FLECHA, de 1,5 a 2,5% do vão. Na SEQUÊNCIA DERRUBADA, os fios no chão, puxados
 * para a pista; o toco de cada poste derrubado guarda os do vão da frente.
 * <p>
 * A curva (Fio): a parábola y(t) = (1 − t)·yA + t·yB − 4·f·t·(1 − t), de A a B (no mundo), desenhada de ta a tb; a ponta de cá (t = 0)
 * corrigida de dy (o poste que a Estrada pôs um bloco acima ou abaixo da conta), a correção sumindo até tb: os dois meios-vãos se
 * encontram no meio pela conta. 'conferir' é o bloco do alto do poste da outra ponta: se o chunk dele está carregado e o bloco não é o da
 * rede, o renderizador desenha o fio pendurado (a ponta que faltou).
 */
public final class FichaDosFios {
	/** Como está o vão entre dois postes. */
	public enum Vao { ESTICADO, SEM_FIO, PARTIDO }

	/**
	 * Um pedaço de fio (as coordenadas no mundo; o BE guarda relativas a ele). Sem conferir: 'confere' falso. Desde a base 7 (a decoração
	 * parte 3, a frente 2B, 30/10/2026), o ESTILO (estilo(...)): o material (o cabo de antes, o estai, a fita zebrada vermelha ou amarela, a
	 * linha da pipa), o desbotado, o ENFEITE no vão (a pipa, a armação, o tênis, a sacola) e o ponto dele, a ponta de lá conferida exata (as
	 * pontas fora dos postes: o cone, o cavalete, a âncora) e a variante do enfeite. O estilo 0 é o fio de antes.
	 */
	public record Fio(double ax, double ay, double az, double bx, double by, double bz, double flecha, double ta, double tb, double dy, float grossura,
			boolean confere, int cx, int cy, int cz, int estilo) {
		/** O fio de antes (o estilo 0: o cabo cinza, sem enfeite). */
		public Fio(double ax, double ay, double az, double bx, double by, double bz, double flecha, double ta, double tb, double dy, float grossura,
				boolean confere, int cx, int cy, int cz) {
			this(ax, ay, az, bx, by, bz, flecha, ta, tb, dy, grossura, confere, cx, cy, cz, 0);
		}

		/** O ponto do fio em t (com a correção da ponta de cá). */
		public double[] em(double t) {
			double y = (1 - t) * this.ay + t * this.by - 4 * this.flecha * t * (1 - t) + (this.tb > 0 ? this.dy * Math.max(0, 1 - t / this.tb) : 0);
			return new double[] {this.ax + (this.bx - this.ax) * t, y, this.az + (this.bz - this.az) * t};
		}

		/** O mesmo fio com as coordenadas relativas ao bloco (ox, oy, oz). */
		public Fio relativo(int ox, int oy, int oz) {
			return new Fio(this.ax - ox, this.ay - oy, this.az - oz, this.bx - ox, this.by - oy, this.bz - oz, this.flecha, this.ta, this.tb, this.dy,
					this.grossura, this.confere, this.cx - ox, this.cy - oy, this.cz - oz, this.estilo);
		}

		/** O material do fio (do estilo). */
		public Material material() {
			return FichaDosFios.material(this.estilo);
		}

		/** O enfeite no vão (do estilo). */
		public Enfeite enfeite() {
			return FichaDosFios.enfeite(this.estilo);
		}
	}

	// ============================================================================================ a base 7: os enfeites nos fios
	/**
	 * O MATERIAL do fio (a base 7, 30/10/2026): o CABO de antes (o cinza-escuro da rede; o da torre, mais claro), o ESTAI de aço galvanizado
	 * (o cinza claro do mastro das antenas), a FITA ZEBRADA vermelha e branca ou amarela e preta (as listras de 2 px, a fita chata) e a LINHA
	 * da pipa (o fio fino e claro).
	 */
	public enum Material {
		CABO, ESTAI, FITA_VERMELHA, FITA_AMARELA, LINHA,
		/** O ARAME FARPADO da cerca da rodovia (a decoração parte 3, a frente 3O, 31/10/2026): o fio fino enferrujado com as farpas a cada 2 px. */
		ARAME
	}

	/** O ENFEITE no vão (a base 7): o tipo, desenhado no ponto t do fio (a pipa inteira, só a armação, o par de tênis pelos cadarços, a sacola). */
	public enum Enfeite {
		NENHUM, PIPA, ARMACAO, TENIS, SACOLA
	}

	/** A grossura da fita zebrada (1,5 px: a fita de ~7 cm, quase sem espessura), do estai e da linha da pipa. */
	public static final float GROSSURA_DA_FITA = 1.5F / 16;
	public static final float GROSSURA_DO_ESTAI = 1 / 14F;
	public static final float GROSSURA_DA_LINHA = 0.5F / 16;
	/** A grossura do arame farpado (a frente 3O): 0,6 px; as farpas, o triplo. */
	public static final float GROSSURA_DO_ARAME = 0.6F / 16;

	/**
	 * O ESTILO de um fio (o int do Fio): o material (os bits 0 a 3), o desbotado (4), o enfeite (5 a 8), o ponto t do enfeite (9 a 16: t × 255),
	 * a ponta de lá conferida exata (17: as pontas fora dos postes; a rede confere um bloco acima ou abaixo) e a variante do enfeite (18 a 21:
	 * a cor da pipa, o lado do tênis).
	 */
	public static int estilo(Material m, boolean desbotado, Enfeite e, double t, boolean exato, int variante) {
		int q = (int) Math.round(Math.max(0, Math.min(1, t)) * 255);
		return m.ordinal() | (desbotado ? 1 << 4 : 0) | e.ordinal() << 5 | q << 9 | (exato ? 1 << 17 : 0) | (variante & 15) << 18;
	}

	public static Material material(int estilo) {
		Material[] v = Material.values();
		return v[Math.min(v.length - 1, estilo & 15)];
	}

	public static boolean desbotado(int estilo) {
		return (estilo >> 4 & 1) != 0;
	}

	public static Enfeite enfeite(int estilo) {
		Enfeite[] v = Enfeite.values();
		return v[Math.min(v.length - 1, estilo >> 5 & 15)];
	}

	public static double pontoDoEnfeite(int estilo) {
		return (estilo >> 9 & 255) / 255.0;
	}

	public static boolean exato(int estilo) {
		return (estilo >> 17 & 1) != 0;
	}

	public static int variante(int estilo) {
		return estilo >> 18 & 15;
	}

	/**
	 * As PONTAS FORA DOS POSTES (a base 7): onde a fita ou o cabo prende em cada coisa que não é poste da rede, no bloco (x, y, z) com a frente
	 * 'rumo' (0 norte, 1 leste, 2 sul, 3 oeste: a do bloco) e o lado para onde o fio vai (dx, dz): o CONE (o anel de cima, a 10 px), o CAVALETE
	 * (a ponta da travessa de cima, a 13 px, do lado do fio), o POSTE de luz (amarrado a 1 bloco do pé, na face do lado do fio), a PORTA (o
	 * batente, a 'alto' do pé: o X da fita vai do batente de baixo de um lado ao de cima do outro), a ÂNCORA do estai (o olhal) e o MASTRO
	 * (o meio do bloco de treliça).
	 */
	public enum Ponta {
		CONE, CAVALETE, POSTE, PORTA, ANCORA, MASTRO
	}

	public static double[] pontaEm(Ponta p, int x, int y, int z, int rumo, double dx, double dz, double alto) {
		double hl = Math.max(1e-6, Math.hypot(dx, dz));
		double ux = dx / hl;
		double uz = dz / hl;
		return switch (p) {
			case CONE -> new double[] {x + 0.5 + ux * 0.18, y + 0.64, z + 0.5 + uz * 0.18};
			case CAVALETE -> {
				// a travessa corre de través da frente (ao longo de x quando a frente é o norte): a ponta do lado do fio
				int[] d = JuntasDoPoste.passo((rumo + 1) & 3);
				double s = Math.signum(d[0] * ux + d[1] * uz);
				yield new double[] {x + 0.5 + d[0] * 0.46 * (s == 0 ? 1 : s), y + 0.84, z + 0.5 + d[1] * 0.46 * (s == 0 ? 1 : s)};
			}
			case POSTE -> new double[] {x + 0.5 + ux * 0.2, y + 1.0, z + 0.5 + uz * 0.2};
			case PORTA -> new double[] {x + 0.5 + ux * 0.45, y + alto, z + 0.5 + uz * 0.45};
			case ANCORA -> new double[] {x + 0.5, y + 0.6, z + 0.5};
			case MASTRO -> new double[] {x + 0.5 + ux * 0.26, y + alto, z + 0.5 + uz * 0.26};
		};
	}

	/**
	 * A FITA (ou o cabo) de A a B entre duas pontas fora dos postes (a base 7): a barriga 'frouxa' (a fração do vão: 0,01 a esticada, 0,06 a
	 * 0,10 a frouxa), o material, o desbotado; 'la' é o bloco da ponta de lá (conferido exato: sem ele, a fita cai pendurada) ou null.
	 */
	public static Fio fita(double[] a, double[] b, Material m, double frouxa, boolean desbotada, int[] la) {
		double vao = Math.hypot(b[0] - a[0], b[2] - a[2]);
		float g = m == Material.CABO ? GROSSURA : m == Material.ESTAI ? GROSSURA_DO_ESTAI : m == Material.LINHA ? GROSSURA_DA_LINHA
				: m == Material.ARAME ? GROSSURA_DO_ARAME : GROSSURA_DA_FITA;
		int estilo = estilo(m, desbotada, Enfeite.NENHUM, 0, true, 0);
		return new Fio(a[0], a[1], a[2], b[0], b[1], b[2], vao * frouxa, 0, 1, 0, g, la != null, la == null ? 0 : la[0], la == null ? 0 : la[1],
				la == null ? 0 : la[2], estilo);
	}

	/** O mesmo fio com o ENFEITE no ponto t do vão (a variante: a cor da pipa, o lado do tênis). */
	public static Fio comEnfeite(Fio f, Enfeite e, double t, int variante) {
		int s = f.estilo() & ~(15 << 5 | 255 << 9 | 15 << 18);
		int q = (int) Math.round(Math.max(0, Math.min(1, t)) * 255);
		return new Fio(f.ax(), f.ay(), f.az(), f.bx(), f.by(), f.bz(), f.flecha(), f.ta(), f.tb(), f.dy(), f.grossura(), f.confere(), f.cx(), f.cy(),
				f.cz(), s | e.ordinal() << 5 | q << 9 | (variante & 15) << 18);
	}

	/**
	 * A QUEDA CURTA (a base 7): o pedaço que pende de uma ponta (a fita partida, a ponta do cabo, a linha da pipa, o fio da bucha do
	 * transformador): 'comprimento' para baixo e um pouco para o lado (hx, hz), quase reto, com a barriga pequena pelo 'u' (de 0 a 1).
	 */
	public static Fio queda(double[] a, double hx, double hz, double comprimento, Material m, boolean desbotada, double u) {
		double hl = Math.max(1e-6, Math.hypot(hx, hz));
		double lado = 0.15 + 0.25 * u;
		float g = m == Material.CABO ? GROSSURA : m == Material.ESTAI ? GROSSURA_DO_ESTAI : m == Material.LINHA ? GROSSURA_DA_LINHA
				: m == Material.ARAME ? GROSSURA_DO_ARAME : GROSSURA_DA_FITA;
		return new Fio(a[0], a[1], a[2], a[0] + hx / hl * lado * comprimento, a[1] - comprimento, a[2] + hz / hl * lado * comprimento, 0.04 * comprimento,
				0, 1, 0, g, false, 0, 0, 0, estilo(m, desbotada, Enfeite.NENHUM, 0, false, 0));
	}

	/** O CABO NO CHÃO (a base 7): os pedaços retos de um ponto ao outro, deitados no chão dado (os y já no chão), sem barriga. */
	public static List<Fio> noChao(List<double[]> pontos, Material m) {
		List<Fio> l = new ArrayList<>();
		float g = m == Material.CABO ? GROSSURA * 1.4F : m == Material.ESTAI ? GROSSURA_DO_ESTAI : m == Material.ARAME ? GROSSURA_DO_ARAME : GROSSURA_DA_FITA;
		int estilo = estilo(m, false, Enfeite.NENHUM, 0, false, 0);
		for (int i = 0; i + 1 < pontos.size(); i++) {
			double[] a = pontos.get(i);
			double[] b = pontos.get(i + 1);
			l.add(new Fio(a[0], a[1], a[2], b[0], b[1], b[2], 0, 0, 1, 0, g, false, 0, 0, 0, estilo));
		}
		return l;
	}

	/** A chance do vão esticado (o metal e a madeira); o resto, sem fio até CHANCE_ATE_SEM_FIO e partido depois. ⚑ O plano §5.4 e §1.1. */
	static final double ESTICADO_METAL = 0.74;
	static final double ESTICADO_MADEIRA = 0.76;
	static final double ATE_SEM_FIO = 0.92;
	/** A grossura do fio da rodovia (1/16 de bloco). */
	public static final float GROSSURA = 1 / 16F;
	/** Onde o fio que caiu encosta no chão (a fração do vão a partir do poste de pé). */
	static final double ENCOSTA = 0.4;

	private FichaDosFios() {
	}

	/** O estado do vão de k a k + passo (o k menor), no pedaço. */
	public static Vao vao(Trecho t, Desgaste d, RedeDaRodovia.Pedaco pedaco, long kMenor) {
		if (!pedaco.comFio()) {
			return Vao.SEM_FIO;
		}
		double u = d.dado(t.semente(), kMenor, RedeDaRodovia.C_VAO);
		double esticado = pedaco.regime() == RedeDaRodovia.Regime.ILUMINADA ? ESTICADO_METAL : ESTICADO_MADEIRA;
		return u < esticado ? Vao.ESTICADO : u < ATE_SEM_FIO ? Vao.SEM_FIO : Vao.PARTIDO;
	}

	/** A base do poste pela conta: o bloco acima do acostamento (o acostamento fica na altura da pista: o greide). */
	public static int base(Trecho t, Greide g, PostesDeLuz.Poste p) {
		return (int) Math.floor(g.altura(t, Math.max(0, Math.min(t.comprimento(), p.estacao())))) + 1;
	}

	/** O chão (o topo do acostamento) na estação s do trecho. */
	static double chao(Trecho t, Greide g, double s) {
		return Math.floor(g.altura(t, Math.max(0, Math.min(t.comprimento(), s)))) + 1 + 0.03;
	}

	/** O bloco do alto do poste que segura os fios (o isolador no metal, o meio da cruzeta na madeira), {x, y, z}, pela base dada. */
	public static int[] blocoDoAlto(PostesDeLuz.Poste p, int base) {
		return new int[] {p.x(), base + (p.feitio() == PostesDeLuz.Feitio.MADEIRA ? p.toco() - 1 : p.toco()), p.z()};
	}

	/**
	 * Onde cada fio prende no poste de pé (no mundo), pela base dada: no metal, os 2 isoladores do alto (a 0,25 de cada lado, de través da
	 * pista); na madeira, os 3 isoladores da cruzeta (no meio e nas pontas, a 1 bloco) e o neutro (o 4º), 1 abaixo, do lado da pista.
	 */
	public static List<double[]> pontas(PostesDeLuz.Poste p, int base, int fios) {
		int fora = Sinalizacao.rumo(p.foraX(), p.foraZ());
		int[] d = JuntasDoPoste.passo(fora);
		double cx = p.x() + 0.5;
		double cz = p.z() + 0.5;
		List<double[]> pontas = new ArrayList<>();
		if (p.feitio() == PostesDeLuz.Feitio.MADEIRA) {
			double y = base + p.toco() - 1 + 0.97;
			for (int i = -1; i <= 1; i++) {
				pontas.add(new double[] {cx + d[0] * i, y, cz + d[1] * i});
			}
			if (fios >= 4) {
				pontas.add(new double[] {cx - d[0] * 0.22, base + p.toco() - 2 + 0.55, cz - d[1] * 0.22});
			}
		} else {
			double y = base + p.toco() + 0.55;
			pontas.add(new double[] {cx - d[0] * 0.25, y, cz - d[1] * 0.25});
			pontas.add(new double[] {cx + d[0] * 0.25, y, cz + d[1] * 0.25});
		}
		return pontas;
	}

	/**
	 * Os fios que o poste 'p' (posto pela Estrada com a base 'baseReal') desenha: os meios-vãos para os vizinhos de pé, o vão inteiro para o
	 * vizinho caído (o fio ao chão) ou que falta (o pendurado), e, no poste derrubado, os fios no chão até o próximo derrubado. 'apagado' diz
	 * os postes da conta que o mundo não tem (a passagem de nível, a queda): o vão para eles termina ali (a ponta da linha). O vizinho de fora
	 * do pedaço (outro regime ou o outro lado) também: a linha acaba no último poste.
	 */
	public static List<Fio> doPoste(Trecho t, Desgaste d, Greide g, List<RedeDaRodovia.Pedaco> pedacos, PostesDeLuz.Poste p, int baseReal,
			Predicate<PostesDeLuz.Poste> apagado) {
		List<Fio> fios = new ArrayList<>();
		if (t.rua() || p.feitio() == PostesDeLuz.Feitio.SIMPLES) {
			return fios;
		}
		RedeDaRodovia.Pedaco pedaco = RedeDaRodovia.em(pedacos, p.estacao());
		boolean derrubado = pedaco.derrubado(p.estacao()) && p.estado() == PostesDeLuz.Estado.CAIDO;
		if (!pedaco.comFio() || !p.seguraFio() && !derrubado) {
			return fios;
		}
		int passo = p.feitio() == PostesDeLuz.Feitio.MADEIRA ? 2 : 1;
		int baseP = base(t, g, p);
		double dy = baseReal - baseP;
		for (int sentido : new int[] {-1, 1}) {
			long kN = p.k() + sentido * passo;
			double sN = PostesDeLuz.estacao(t, kN);
			if (!pedaco.tem(sN) || sN < PostesDeLuz.pontas(t) || sN > t.comprimento() - PostesDeLuz.pontas(t)) {
				continue;
			}
			PostesDeLuz.Poste n = PostesDeLuz.daEstacao(t, d, pedacos, kN);
			if (n != null && apagado.test(n)) {
				continue;
			}
			long kMenor = Math.min(p.k(), kN);
			boolean derrubadoN = n != null && pedaco.derrubado(n.estacao()) && n.estado() == PostesDeLuz.Estado.CAIDO;
			if (derrubado) {
				// o poste derrubado: só os fios no chão até o próximo derrubado (o da frente); o de pé do outro lado desenha o dele
				if (sentido > 0 && derrubadoN) {
					noChao(t, g, pedaco, p, n, fios);
				}
				continue;
			}
			Vao vao = derrubadoN ? Vao.ESTICADO : vao(t, d, pedaco, kMenor);
			if (vao == Vao.SEM_FIO) {
				continue;
			}
			List<double[]> deCa = pontas(p, baseP, pedaco.fios());
			int partido = vao == Vao.PARTIDO ? (int) (d.dado(t.semente(), kMenor, RedeDaRodovia.C_FIO_PARTIDO) * deCa.size()) : -1;
			double vaoEmBlocos = Math.abs(sN - p.estacao());
			double flecha = vaoEmBlocos * (0.015 + 0.01 * d.dado(t.semente(), kMenor, RedeDaRodovia.C_FLECHA));
			double hx = (n != null ? n.x() : p.x() + p.dirX() * sentido * vaoEmBlocos) - p.x();
			double hz = (n != null ? n.z() : p.z() + p.dirZ() * sentido * vaoEmBlocos) - p.z();
			double hl = Math.max(1e-6, Math.hypot(hx, hz));
			if (n == null || n.estado() == PostesDeLuz.Estado.SUMIDO) {
				// o vizinho sumiu (ou a estrada sumiu ali): os fios partidos, pendurados daqui
				for (int i = 0; i < deCa.size(); i++) {
					fios.add(pendurado(deCa.get(i), hx / hl, hz / hl, dy, d.dado(t.semente(), kMenor * 8 + i, RedeDaRodovia.C_FIO_PARTIDO)));
				}
				continue;
			}
			if (n.seguraFio()) {
				int baseN = base(t, g, n);
				List<double[]> deLa = pontas(n, baseN, pedaco.fios());
				int[] alto = blocoDoAlto(n, baseN);
				// o preso no fio (a 4R, LA 39): o enfeite no meio-vão do poste de k menor (um só por vão), na rede de madeira perto das vilas
				int enfeitado = sentido > 0 && partido < 0 ? Rua4R.fioEnfeitado(t, p, kMenor, vaoEmBlocos, Math.min(deCa.size(), deLa.size())) : -1;
				for (int i = 0; i < Math.min(deCa.size(), deLa.size()); i++) {
					double[] a = deCa.get(i);
					if (i == partido) {
						fios.add(pendurado(a, hx / hl, hz / hl, dy, d.dado(t.semente(), kMenor * 8 + i, RedeDaRodovia.C_FIO_PARTIDO)));
						continue;
					}
					double[] b = deLa.get(i);
					Fio f = new Fio(a[0], a[1], a[2], b[0], b[1], b[2], flecha, 0, 0.5, dy, GROSSURA, true, alto[0], alto[1], alto[2]);
					if (i == enfeitado) {
						fios.addAll(Rua4R.comOEnfeite(t, g, f, kMenor, p.estacao(), sN));
					} else {
						fios.add(f);
					}
				}
				continue;
			}
			// o vizinho caiu, quebrou ou entortou: os fios daqui até o chão do pé dele
			int[] dl = JuntasDoPoste.passo(Sinalizacao.rumo(n.foraX(), n.foraZ()));
			for (int i = 0; i < deCa.size(); i++) {
				double[] a = deCa.get(i);
				if (i == partido) {
					fios.add(pendurado(a, hx / hl, hz / hl, dy, d.dado(t.semente(), kMenor * 8 + i, RedeDaRodovia.C_FIO_PARTIDO)));
					continue;
				}
				double lado = (i - (deCa.size() - 1) / 2.0) * 0.3;
				double fx = n.x() + 0.5 + dl[0] * lado;
				double fz = n.z() + 0.5 + dl[1] * lado;
				double ex = a[0] + (fx - a[0]) * ENCOSTA;
				double ez = a[2] + (fz - a[2]) * ENCOSTA;
				double ey = chao(t, g, p.estacao() + (sN - p.estacao()) * ENCOSTA);
				double queda = Math.hypot(ex - a[0], ez - a[2]);
				fios.add(new Fio(a[0], a[1], a[2], ex, ey, ez, queda * 0.06, 0, 1, dy, GROSSURA, false, 0, 0, 0));
				fios.add(new Fio(ex, ey, ez, fx, chao(t, g, sN), fz, 0, 0, 1, 0, GROSSURA, false, 0, 0, 0));
			}
		}
		return fios;
	}

	/** O fio partido pendurado da ponta 'a': 1 a 1,5 bloco para o lado do vão e 2,5 a 4,5 para baixo (u de 0 a 1). */
	static Fio pendurado(double[] a, double hx, double hz, double dy, double u) {
		double ate = 1.0 + 0.5 * u;
		double desce = 2.5 + 2 * u;
		return new Fio(a[0], a[1], a[2], a[0] + hx * ate, a[1] - desce, a[2] + hz * ate, 0.12, 0, 1, dy, GROSSURA, false, 0, 0, 0);
	}

	/**
	 * Os fios no chão da sequência derrubada, do pé do poste 'p' ao pé de 'n' (os dois derrubados): cada fio em dois pedaços retos, puxado
	 * para a pista no meio do vão (de 1,5 a 3 blocos do pé do poste para dentro).
	 */
	static void noChao(Trecho t, Greide g, RedeDaRodovia.Pedaco pedaco, PostesDeLuz.Poste p, PostesDeLuz.Poste n, List<Fio> fios) {
		double ix = -p.foraX();
		double iz = -p.foraZ();
		double sm = (p.estacao() + n.estacao()) / 2;
		double[] meio = com.devilsden.ruinas.povoado.Povoados.pontoNaEstacao(t, sm);
		double borda = t.via().borda - 0.5;
		for (int i = 0; i < pedaco.fios(); i++) {
			double puxa = 1.5 + 0.45 * i;
			double ax = p.x() + 0.5 + ix * 0.6;
			double az = p.z() + 0.5 + iz * 0.6;
			double mx = meio[0] + p.foraX() * (borda - puxa);
			double mz = meio[1] + p.foraZ() * (borda - puxa);
			double bx = n.x() + 0.5 + ix * 0.6;
			double bz = n.z() + 0.5 + iz * 0.6;
			double y0 = chao(t, g, p.estacao());
			double ym = chao(t, g, sm);
			double y1 = chao(t, g, n.estacao());
			fios.add(new Fio(ax, y0, az, mx, ym, mz, 0, 0, 1, 0, GROSSURA, false, 0, 0, 0));
			fios.add(new Fio(mx, ym, mz, bx, y1, bz, 0, 0, 1, 0, GROSSURA, false, 0, 0, 0));
		}
	}

	// ------------------------------------------------------------------------------------------ a escrita no BE
	/** Quantos inteiros cada fio ocupa na etiqueta (codificar). */
	static final int POR_FIO = 15;

	/** Os fios (relativos ao BE) num vetor de inteiros (os float pelos bits), para a etiqueta do BE. */
	public static int[] codificar(List<Fio> fios) {
		int[] v = new int[fios.size() * POR_FIO];
		int i = 0;
		for (Fio f : fios) {
			for (double x : new double[] {f.ax(), f.ay(), f.az(), f.bx(), f.by(), f.bz(), f.flecha(), f.ta(), f.tb(), f.dy(), f.grossura()}) {
				v[i++] = Float.floatToIntBits((float) x);
			}
			// o estilo da base 7 nos bits de cima do 'confere' (o fio de antes, estilo 0, sai com o mesmo número)
			v[i++] = (f.confere() ? 1 : 0) | f.estilo() << 1;
			v[i++] = f.cx();
			v[i++] = f.cy();
			v[i++] = f.cz();
		}
		return v;
	}

	/** Os fios de volta do vetor (o que sobrar de um vetor torto é ignorado). */
	public static List<Fio> decodificar(int[] v) {
		List<Fio> fios = new ArrayList<>();
		for (int i = 0; i + POR_FIO <= v.length; i += POR_FIO) {
			float[] f = new float[11];
			for (int j = 0; j < 11; j++) {
				f[j] = Float.intBitsToFloat(v[i + j]);
			}
			fios.add(new Fio(f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8], f[9], f[10], (v[i + 11] & 1) != 0, v[i + 12], v[i + 13], v[i + 14],
					v[i + 11] >>> 1));
		}
		return fios;
	}
}
