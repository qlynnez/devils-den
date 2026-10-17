package com.devilsden.dev.variedade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeSet;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS CAMINHADAS do medidor de repetição (a atualização de variação, frente 2P, 17/10/2026; portadas da sonda da repetição da fase 0,
 * docs/design/estudos/variacao/sondas/SondaDaRepeticaoTest.java.txt; o estudo, ER §1): a caminhada começa numa vila e segue de rodovia em
 * rodovia (a próxima sorteada entre as que saem do povoado, sem repetir trecho) até somar o comprimento pedido, os pontos de 8 em 8 blocos;
 * a vista diz o que fica a até VISTA (as estruturas), VISTA_PERTO (os veículos, os cômodos e o lixo) e VISTA_LONGE (as raras, de longe) do
 * caminho; os centros dos círculos de 5 km do censo. Conta pura.
 */
public final class Caminhadas {
	/** A vista das estruturas, a dos veículos e dos cômodos, e a das raras de longe (ER §1). */
	public static final int VISTA = 160;
	public static final int VISTA_PERTO = 64;
	public static final int VISTA_LONGE = 512;
	/** A caminhada de 10 km e a parte dela que basta (a caminhada que para antes de 95% fica de fora). */
	public static final double CAMINHO = 10_000;
	public static final double BASTA = 0.95;

	private Caminhadas() {
	}

	/** Um caminho: os trechos andados, os pontos de 8 em 8, os povoados por onde passou e o comprimento. */
	public record Caminho(List<Trecho> trechos, List<double[]> pontos, List<Povoado> nos, double comprimento) {
	}

	/** As rodovias que saem do povoado (sem as ruas, as ferrovias e os cruzamentos), na ordem da semente. */
	public static List<Trecho> saidas(Povoados pv, Povoado n) {
		List<Trecho> l = new ArrayList<>();
		for (Trecho t : pv.trechosPerto(n.x() - 2, n.z() - 2, n.x() + 2, n.z() + 2, 0)) {
			if (t.rua() || t.ferrovia() || t.a().tipo() == Povoados.Tipo.CRUZAMENTO || t.b().tipo() == Povoados.Tipo.CRUZAMENTO) {
				continue;
			}
			if (t.a().equals(n) || t.b().equals(n)) {
				l.add(t);
			}
		}
		l.sort(Comparator.comparingLong(Trecho::semente));
		return l;
	}

	/** A caminhada de 'metros' a partir do povoado, pelo sorteio q (o mesmo da sonda). */
	public static Caminho andar(Povoados pv, Povoado inicio, SplittableRandom q, double metros) {
		List<Trecho> usados = new ArrayList<>();
		Set<Long> vistos = new HashSet<>();
		List<double[]> pontos = new ArrayList<>();
		List<Povoado> nos = new ArrayList<>();
		nos.add(inicio);
		Povoado aqui = inicio;
		double feito = 0;
		while (feito < metros) {
			List<Trecho> s = saidas(pv, aqui);
			s.removeIf(t -> vistos.contains(t.semente()));
			if (s.isEmpty()) {
				break;
			}
			Trecho t = s.get(q.nextInt(s.size()));
			vistos.add(t.semente());
			usados.add(t);
			boolean ida = t.a().equals(aqui);
			double l = t.comprimento();
			double ate = Math.min(l, metros - feito);
			for (double d = 0; d <= ate; d += 8) {
				pontos.add(Povoados.pontoNaEstacao(t, ida ? d : l - d));
			}
			feito += ate;
			aqui = ida ? t.b() : t.a();
			if (ate < l) {
				break;
			}
			nos.add(aqui);
		}
		return new Caminho(usados, pontos, nos, feito);
	}

	/** As vilas das células de vila do quadrado (x0, z0)-(x1, z1), embaralhadas pela semente (o jeito da sonda: o Random da semente). */
	public static List<Povoado> vilas(Povoados pv, int x0, int z0, int x1, int z1, long semente) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = Math.floorDiv(x0, Povoados.CELULA_VILA); cx < Math.floorDiv(x1, Povoados.CELULA_VILA); cx++) {
			for (int cz = Math.floorDiv(z0, Povoados.CELULA_VILA); cz < Math.floorDiv(z1, Povoados.CELULA_VILA); cz++) {
				Povoado no = pv.noDaCelula(cx, cz);
				if (no != null && no.tipo() == Povoados.Tipo.VILA) {
					l.add(no);
				}
			}
		}
		Collections.shuffle(l, new Random(semente));
		return l;
	}

	/**
	 * As caminhadas: de cada vila, na ordem, uma caminhada de 'metros' pelo sorteio da semente (o da sonda: semente × 7777), até 'quantas'
	 * (as que não chegam a BASTA do comprimento ficam de fora).
	 */
	public static List<Caminho> caminhadas(Povoados pv, List<Povoado> inicios, int quantas, double metros, long semente) {
		SplittableRandom q = new SplittableRandom(semente * 7777);
		List<Caminho> l = new ArrayList<>();
		for (Povoado inicio : inicios) {
			if (l.size() >= quantas) {
				break;
			}
			Caminho c = andar(pv, inicio, q, metros);
			if (c.comprimento() >= metros * BASTA) {
				l.add(c);
			}
		}
		return l;
	}

	/** Os centros dos círculos de 'passo' em 'passo', inteiros dentro do quadrado com a margem (a sonda: de 5 em 5 km, a 8 km da borda). */
	public static List<double[]> centros(double x0, double z0, double x1, double z1, double margem, double passo) {
		List<double[]> l = new ArrayList<>();
		for (double x = x0 + margem; x <= x1 - margem; x += passo) {
			for (double z = z0 + margem; z <= z1 - margem; z += passo) {
				l.add(new double[] {x, z});
			}
		}
		return l;
	}

	static long chave(int a, int b) {
		return ((long) a << 32) ^ (b & 0xFFFFFFFFL);
	}

	/**
	 * O que fica a até VISTA do caminho: a distância do retângulo ao ponto mais perto do caminho (pela grade de 128); os ladrilhos de 256
	 * a até ~VISTA (os vizinhos) e a até ~VISTA_LONGE (3 para cada lado); as raras de longe pelos pontos de 64 em 64.
	 */
	public static final class Vista {
		static final int CEL = 128;
		final List<double[]> pontos;
		final Map<Long, List<double[]>> grade = new HashMap<>();
		/** Os ladrilhos de 256 perto e de longe (a chave: chave(tx, tz)). */
		public final Set<Long> ladrilhos = new TreeSet<>();
		public final Set<Long> ladrilhosLonge = new TreeSet<>();
		/** Os chunks a até VISTA_PERTO do caminho (a chave: chave(cx, cz)). */
		public final Set<Long> chunks = new TreeSet<>();

		public Vista(List<double[]> pontos) {
			this.pontos = pontos;
			for (double[] p : pontos) {
				int x = (int) Math.floor(p[0]);
				int z = (int) Math.floor(p[1]);
				this.grade.computeIfAbsent(chave(Math.floorDiv(x, CEL), Math.floorDiv(z, CEL)), k -> new ArrayList<>()).add(p);
				int tx = Math.floorDiv(x, 256);
				int tz = Math.floorDiv(z, 256);
				for (int i = -1; i <= 1; i++) {
					for (int j = -1; j <= 1; j++) {
						this.ladrilhos.add(chave(tx + i, tz + j));
					}
				}
				for (int i = -3; i <= 3; i++) {
					for (int j = -3; j <= 3; j++) {
						this.ladrilhosLonge.add(chave(tx + i, tz + j));
					}
				}
				for (int i = -VISTA_PERTO; i <= VISTA_PERTO; i += 16) {
					for (int j = -VISTA_PERTO; j <= VISTA_PERTO; j += 16) {
						this.chunks.add(chave(Math.floorDiv(x + i, 16), Math.floorDiv(z + j, 16)));
					}
				}
			}
		}

		/** A distância do retângulo (x0, z0)-(x1, z1) ao caminho (até VISTA_LONGE de procura na grade). */
		public double distancia(double x0, double z0, double x1, double z1) {
			double melhor = Double.MAX_VALUE;
			int c0 = Math.floorDiv((int) Math.floor(x0) - VISTA, CEL);
			int c1 = Math.floorDiv((int) Math.floor(x1) + VISTA, CEL);
			int d0 = Math.floorDiv((int) Math.floor(z0) - VISTA, CEL);
			int d1 = Math.floorDiv((int) Math.floor(z1) + VISTA, CEL);
			for (int cx = c0; cx <= c1; cx++) {
				for (int cz = d0; cz <= d1; cz++) {
					List<double[]> l = this.grade.get(chave(cx, cz));
					if (l == null) {
						continue;
					}
					for (double[] p : l) {
						double dx = Math.max(0, Math.max(x0 - p[0], p[0] - x1));
						double dz = Math.max(0, Math.max(z0 - p[1], p[1] - z1));
						melhor = Math.min(melhor, Math.hypot(dx, dz));
					}
				}
			}
			return melhor;
		}

		public boolean ve(double x0, double z0, double x1, double z1) {
			return this.distancia(x0, z0, x1, z1) <= VISTA;
		}

		public boolean vePerto(double x, double z) {
			return this.distancia(x, z, x, z) <= VISTA_PERTO;
		}

		public boolean vePerto(double x0, double z0, double x1, double z1) {
			return this.distancia(x0, z0, x1, z1) <= VISTA_PERTO;
		}

		public boolean veCirculo(double x, double z, double raio) {
			return this.distancia(x, z, x, z) <= VISTA + raio;
		}

		/** A distância sem a grade, pelos pontos de 64 em 64 (as raras, de longe). */
		public double distanciaLonge(double x0, double z0, double x1, double z1) {
			double melhor = Double.MAX_VALUE;
			for (int i = 0; i < this.pontos.size(); i += 8) {
				double[] p = this.pontos.get(i);
				double dx = Math.max(0, Math.max(x0 - p[0], p[0] - x1));
				double dz = Math.max(0, Math.max(z0 - p[1], p[1] - z1));
				melhor = Math.min(melhor, Math.hypot(dx, dz));
			}
			return melhor;
		}

		public boolean veDeLonge(double x0, double z0, double x1, double z1) {
			return this.distanciaLonge(x0, z0, x1, z1) <= VISTA_LONGE;
		}
	}
}
