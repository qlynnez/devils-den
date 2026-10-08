package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/**
 * O FIO ESTICADO (o ajuste do dono de 07/10/2026, antes do M4A2: "se um trilho está no nível 63, o próximo no nível 64 e o
 * seguinte volta ao nível 63, há um bloco isolado. Ao ajustar os trilhos, poderíamos tornar a linha mais linear"): o greide
 * mais reto que cabe num corredor. Conta pura, sem nada do Minecraft; o perfil do trilho (PerfilDoTrilho) e o do metrô
 * (PlantaDoMetro) usam.
 *
 * <b>O corredor</b> é uma fila de estações s[i] (crescentes) com a faixa de altura permitida [lo[i], hi[i]], em linha reta
 * de uma estação à seguinte. <b>O fio</b> é o caminho mais curto de uma ponta à outra dentro dele (o "taut string"): reto
 * onde pode, e só dobra encostado numa borda (sobe a rampa encostado no teto de um vale, desce encostado no piso de um
 * morro). Ele é, ao mesmo tempo, o caminho de menor subida máxima e de menor variação total: se algum caminho do corredor
 * respeita a subida máxima, o fio também respeita (a prova: o pedaço mais íngreme do fio começa num ponto do teto e acaba
 * num do piso, ou nas pontas; todo caminho do corredor sobe pelo menos aquilo entre os dois). E não faz lombada: entre uma
 * dobra para cima (encostada no teto) e a seguinte para baixo (no piso), o chão de referência sobe ou desce pelo menos a
 * largura do corredor, então a distância entre elas passa da largura dividida pela subida máxima (o PerfilDoTrilho põe o
 * corredor de ±2 blocos em volta do greide antigo: lombada nenhuma com menos de 160 blocos na linha, a não ser presa por
 * duas passagens).
 *
 * <b>As curvas verticais</b> ({@link #curvas}): cada dobra do fio vira uma parábola tangente às duas retas, de comprimento
 * raio·|Δg| (o raio vertical), encurtada até caber nas restrições duras ('cabe') e na metade das duas retas vizinhas. A
 * parábola fica dentro das duas inclinações: a subida máxima continua valendo.
 */
public final class FioEsticado {
	/** Abaixo disto (blocos) duas estações viram uma (a faixa mais apertada das duas). */
	static final double JUNTAR = 1e-6;

	/** Quem diz se a curva de s0 a s1 (as alturas pela função h) cabe nas restrições duras. */
	@FunctionalInterface
	public interface Cabe {
		boolean cabe(double s0, double s1, java.util.function.DoubleUnaryOperator h);
	}

	private FioEsticado() {
	}

	/**
	 * O fio esticado de (s[0], y0) a (s[n−1], y1) dentro do corredor: os vértices {estações, alturas}, com as pontas. O
	 * corredor tem de conter algum caminho (lo ≤ hi, e as pontas dentro das faixas delas); o fio passa exatamente pelas
	 * estações de faixa fechada (lo = hi) até o arredondamento do double.
	 */
	public static double[][] esticar(double[] s, double[] lo, double[] hi, double y0, double y1) {
		// as estações quase iguais viram uma, com a faixa mais apertada (a ponta de uma restrição sobre a estação regular)
		TreeMap<Double, double[]> juntas = new TreeMap<>();
		for (int i = 0; i < s.length; i++) {
			Double perto = juntas.floorKey(s[i] + JUNTAR);
			if (perto != null && Math.abs(perto - s[i]) <= JUNTAR) {
				double[] f = juntas.get(perto);
				f[0] = Math.max(f[0], lo[i]);
				f[1] = Math.min(f[1], hi[i]);
			} else {
				juntas.put(s[i], new double[] {lo[i], hi[i]});
			}
		}
		int n = juntas.size();
		double[] xs = new double[n];
		double[] los = new double[n];
		double[] his = new double[n];
		int k = 0;
		for (var e : juntas.entrySet()) {
			xs[k] = e.getKey();
			los[k] = e.getValue()[0];
			his[k] = e.getValue()[1];
			k++;
		}
		los[0] = his[0] = y0;
		los[n - 1] = his[n - 1] = y1;
		List<double[]> v = new ArrayList<>();
		v.add(new double[] {xs[0], y0});
		int i0 = 0;
		double ax = xs[0];
		double ay = y0;
		while (i0 < n - 1) {
			double smin = Double.NEGATIVE_INFINITY;
			double smax = Double.POSITIVE_INFINITY;
			int imin = -1;
			int imax = -1;
			int dobra = -1;
			double dy = 0;
			for (int i = i0 + 1; i < n; i++) {
				double dx = xs[i] - ax;
				double a = (los[i] - ay) / dx;
				double b = (his[i] - ay) / dx;
				double tol = 1e-12 * (1 + Math.abs(a) + Math.abs(b));
				if (a > smax + tol) {
					// a faixa daqui fica toda acima do cone: o fio dobra para cima no teto que fechou o cone
					dobra = imax;
					dy = his[imax];
					break;
				}
				if (b < smin - tol) {
					// toda abaixo: o fio dobra para baixo no piso que fechou o cone
					dobra = imin;
					dy = los[imin];
					break;
				}
				if (a > smin) {
					smin = a;
					imin = i;
				}
				if (b < smax) {
					smax = b;
					imax = i;
				}
			}
			if (dobra < 0) {
				v.add(new double[] {xs[n - 1], y1});
				break;
			}
			v.add(new double[] {xs[dobra], dy});
			i0 = dobra;
			ax = xs[dobra];
			ay = dy;
		}
		double[][] saida = new double[2][v.size()];
		for (int j = 0; j < v.size(); j++) {
			saida[0][j] = v.get(j)[0];
			saida[1][j] = v.get(j)[1];
		}
		return saida;
	}

	/**
	 * As curvas verticais nas dobras do fio (vértices {vs, vh}): a parábola de comprimento L = raio·|Δg| (no máximo a
	 * metade de cada reta vizinha e o que dá 'desvioMaximo' no vértice, Δg·L/8), encurtada à metade até caber ('cabe') ou
	 * ficar menor que 'minima' (então a dobra fica reta). Devolve {estações, alturas}: os vértices sem curva, as pontas de
	 * cada curva e pontos a cada 'passo' dentro dela.
	 */
	public static double[][] curvas(double[] vs, double[] vh, double raio, double desvioMaximo, double minima, double passo, Cabe cabe) {
		int n = vs.length;
		double[] meio = new double[n];
		for (int k = 1; k + 1 < n; k++) {
			double g1 = (vh[k] - vh[k - 1]) / (vs[k] - vs[k - 1]);
			double g2 = (vh[k + 1] - vh[k]) / (vs[k + 1] - vs[k]);
			double dg = g2 - g1;
			if (Math.abs(dg) < 1e-9) {
				continue;
			}
			double l = Math.min(raio * Math.abs(dg), 8 * desvioMaximo / Math.abs(dg));
			l = Math.min(l, Math.min(vs[k] - vs[k - 1], vs[k + 1] - vs[k]));
			while (l >= minima) {
				double sv = vs[k];
				double hv = vh[k];
				double a = sv - l / 2;
				double comprimento = l;
				java.util.function.DoubleUnaryOperator h = s -> parabola(s, sv, hv, g1, dg, a, comprimento);
				if (cabe.cabe(a, sv + l / 2, h)) {
					break;
				}
				l /= 2;
			}
			meio[k] = l >= minima ? l / 2 : 0;
		}
		List<double[]> saida = new ArrayList<>();
		saida.add(new double[] {vs[0], vh[0]});
		for (int k = 1; k + 1 < n; k++) {
			if (meio[k] == 0) {
				saida.add(new double[] {vs[k], vh[k]});
				continue;
			}
			double g1 = (vh[k] - vh[k - 1]) / (vs[k] - vs[k - 1]);
			double g2 = (vh[k + 1] - vh[k]) / (vs[k + 1] - vs[k]);
			double a = vs[k] - meio[k];
			double b = vs[k] + meio[k];
			int partes = Math.max(2, (int) Math.ceil((b - a) / passo));
			for (int j = 0; j <= partes; j++) {
				double s = a + (b - a) * j / partes;
				if (s > saida.get(saida.size() - 1)[0] + JUNTAR) {
					saida.add(new double[] {s, parabola(s, vs[k], vh[k], g1, g2 - g1, a, b - a)});
				}
			}
		}
		if (vs[n - 1] > saida.get(saida.size() - 1)[0] + JUNTAR) {
			saida.add(new double[] {vs[n - 1], vh[n - 1]});
		}
		double[][] r = new double[2][saida.size()];
		for (int j = 0; j < saida.size(); j++) {
			r[0][j] = saida.get(j)[0];
			r[1][j] = saida.get(j)[1];
		}
		return r;
	}

	/** A parábola da curva vertical em s: a reta que chega (inclinação g1 pelo vértice) mais Δg·(s − a)²/(2L) dentro dela. */
	static double parabola(double s, double sv, double hv, double g1, double dg, double a, double l) {
		double u = Math.max(0, Math.min(l, s - a));
		return hv + g1 * (s - sv) + dg * u * u / (2 * l) + (s > a + l ? dg * (s - a - l) : 0);
	}

	/**
	 * As VIRADAS de um perfil amostrado {s, h} (o topo de uma lombada ou o fundo de um vale): a estação do meio do patamar
	 * do extremo, quando a altura volta mais que 'tolerancia' dele (a subida que vira descida, ou o contrário). Entre duas
	 * viradas seguidas fica um trecho monótono; a "lombada curta" do dono (63, 64, 63) é um trecho desses curto. Para os
	 * testes e as medidas.
	 */
	public static List<Double> viradas(double[] s, double[] h, double tolerancia) {
		List<Double> viradas = new ArrayList<>();
		int sentido = 0;
		double extremo = h[0];
		double de = s[0];
		double ate = s[0];
		for (int i = 1; i < s.length; i++) {
			double d = h[i] - extremo;
			if (sentido == 0) {
				if (Math.abs(d) > tolerancia) {
					sentido = d > 0 ? 1 : -1;
					extremo = h[i];
					de = ate = s[i];
				}
				continue;
			}
			if (sentido * d > 1e-12) {
				extremo = h[i];
				de = ate = s[i];
			} else if (Math.abs(d) <= 1e-12) {
				ate = s[i];
			} else if (-sentido * d > tolerancia) {
				viradas.add((de + ate) / 2);
				sentido = -sentido;
				extremo = h[i];
				de = ate = s[i];
			}
		}
		return viradas;
	}

	/** O trecho monótono mais curto entre duas viradas seguidas (blocos), ou infinito se há menos de duas. */
	public static double menorTrechoEntreViradas(List<Double> viradas) {
		double menor = Double.POSITIVE_INFINITY;
		for (int i = 0; i + 1 < viradas.size(); i++) {
			menor = Math.min(menor, viradas.get(i + 1) - viradas.get(i));
		}
		return menor;
	}
}
