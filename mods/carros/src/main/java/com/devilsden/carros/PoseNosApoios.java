package com.devilsden.carros;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * A POSE PELOS 3 APOIOS (M4A2a, 08/10/2026; o plano do M4A2, 4.3; o estudo da destruição, 2.5): o avião (ou um grupo rígido dele) em
 * cima do chão, apoiado em 3 dos pontos que a família lista (FamiliaDeAviao.apoios: as rodas, o radome, a barriga, o fundo das
 * naceles, as pontas das asas, o cone de cauda). A conta acha a inclinação e a rolagem que deixam o triângulo dos 3 apoios paralelo
 * ao chão debaixo deles e a altura que encosta os três (a posição de cada apoio muda com o giro: umas voltas até parar). Se outro apoio
 * da família fica abaixo do chão (a nacele encosta antes da ponta da asa), ele entra no lugar de um dos três. O pneu murcho sobe o
 * apoio da roda no avião (o avião desce). Conta pura; o chão é uma função (no aeroporto, a da planta: a parte e2).
 * <p>
 * As FAIXAS de ângulo: PARADO (o inteiro e o avariado: a inclinação de -8 a +15 graus, a rolagem de ±12), CAPOTADO (de rodas para
 * cima: a rolagem em volta de 180) e PILONADO (de nariz no chão e a cauda para o alto: a inclinação de -90 a -40). As duas últimas
 * servem às famílias pequenas (o teco-teco virado pelo vento, o capotado de nariz: a crítica, 10); a pose não decompõe ângulo, então
 * qualquer faixa serve.
 */
public final class PoseNosApoios {
	/** O chão (a altura do topo, em blocos, na coluna do ponto). */
	public interface Chao {
		double altura(double x, double z);
	}

	/** Os limites dos ângulos (graus) de uma pose. */
	public record Faixa(float inclinacaoMin, float inclinacaoMax, float rolagemMin, float rolagemMax) {
		public static final Faixa PARADO = new Faixa(-8, 15, -12, 12);
		public static final Faixa CAPOTADO = new Faixa(-15, 15, 160, 200);
		public static final Faixa PILONADO = new Faixa(-90, -40, -25, 25);

		boolean aceita(float incl, float rol) {
			float r = rol;
			while (r < this.rolagemMin - 180) {
				r += 360;
			}
			while (r > this.rolagemMax + 180) {
				r -= 360;
			}
			return incl >= this.inclinacaoMin - 1e-3 && incl <= this.inclinacaoMax + 1e-3 && r >= this.rolagemMin - 1e-3 && r <= this.rolagemMax + 1e-3;
		}

		float rolagemDoMeio() {
			return (this.rolagemMin + this.rolagemMax) / 2;
		}
	}

	/**
	 * O resultado: a pose do grupo, os 3 apoios que ficaram, o maior vão entre um deles e o chão (blocos), o ponto mais baixo dos
	 * outros apoios em relação ao chão (negativo: entra no chão) e se ficou dentro da faixa.
	 */
	public record Resultado(Montagem.Pose pose, List<String> apoios, double vao, double folgaDosOutros, boolean naFaixa) {
	}

	private PoseNosApoios() {
	}

	/**
	 * A pose do avião de 'toneis' tonéis no ponto (x, z), no rumo dado, apoiado nos 3 'apoios' (os nomes da família). 'baixar': o
	 * quanto cada apoio sobe no avião (px: o pneu murcho), ou null.
	 */
	public static Resultado resolver(FamiliaDeAviao f, int toneis, List<String> apoios, double[] baixar, Chao chao, double x, double z, float rumo,
			Faixa faixa) {
		return resolver(f, toneis, apoios, List.of(), baixar, chao, x, z, rumo, faixa);
	}

	/**
	 * O mesmo, sem os apoios 'ausentes' (os que o avião não tem: a perna do trem quebrada, a ponta da asa arrancada, a metade de trás
	 * do avião partido): eles não entram no chão e nem na troca. ⛑ 08/10/2026 (o AvioesBaseTest): sem eles, o de nariz no chão
	 * achava a roda do nariz (que não está mais lá) dentro do chão e voltava para a pose de rodas.
	 */
	public static Resultado resolver(FamiliaDeAviao f, int toneis, List<String> apoios, Collection<String> ausentes, double[] baixar, Chao chao,
			double x, double z, float rumo, Faixa faixa) {
		Resultado r = conta(f, toneis, apoios, ausentes, baixar, chao, x, z, rumo, faixa);
		if (r == null) {
			return null;
		}
		// outro apoio abaixo do chão: troca um dos três por ele (a primeira troca que deixa todos em cima)
		if (r.folgaDosOutros() < -0.05) {
			String pior = maisFundo(f, toneis, apoios, ausentes, r.pose(), chao);
			for (int i = 0; i < 3 && pior != null; i++) {
				List<String> novos = new ArrayList<>(apoios);
				novos.set(i, pior);
				Resultado t = conta(f, toneis, novos, ausentes, baixar, chao, x, z, rumo, faixa);
				if (t != null && t.folgaDosOutros() >= -0.05) {
					return t;
				}
			}
		}
		return r;
	}

	private static double[] ponto(FamiliaDeAviao f, int toneis, String nome, List<String> apoios, double[] baixar) {
		FamiliaDeAviao.Apoio a = f.apoio(toneis, nome);
		if (a == null) {
			throw new IllegalArgumentException(f.id() + ": não tem o apoio " + nome);
		}
		int i = apoios.indexOf(nome);
		double sobe = baixar != null && i >= 0 && i < baixar.length ? baixar[i] : 0;
		return new double[] {a.x() / 16.0, (a.y() + sobe) / 16.0, a.z() / 16.0};
	}

	private static Resultado conta(FamiliaDeAviao f, int toneis, List<String> apoios, Collection<String> ausentes, double[] baixar, Chao chao,
			double x, double z, float rumo, Faixa faixa) {
		double[][] s = new double[3][];
		for (int k = 0; k < 3; k++) {
			s[k] = ponto(f, toneis, apoios.get(k), apoios, baixar);
		}
		double[] c = f.centro(toneis);
		List<double[]> outros = new ArrayList<>();
		for (FamiliaDeAviao.Apoio a : f.apoios(toneis)) {
			if (!apoios.contains(a.nome()) && !ausentes.contains(a.nome())) {
				outros.add(new double[] {a.x(), a.y(), a.z()});
			}
		}
		return conta(apoios, s, c, outros, chao, x, z, rumo, faixa);
	}

	/**
	 * A pose de um GRUPO RÍGIDO (a metade do avião partido, uma seção solta) nos 3 pontos dados ('pontos': px, no espaço do avião; o
	 * 'corpo': um ponto do lado de dentro, px, para o lado de cima do triângulo; 'outros': os pontos que não podem entrar no chão).
	 */
	public static Resultado resolverPontos(List<String> nomes, double[][] pontos, double[] corpo, List<double[]> outros, Chao chao, double x, double z,
			float rumo, Faixa faixa) {
		double[][] s = new double[3][];
		for (int k = 0; k < 3; k++) {
			s[k] = new double[] {pontos[k][0] / 16.0, pontos[k][1] / 16.0, pontos[k][2] / 16.0};
		}
		return conta(nomes, s, corpo, outros == null ? List.of() : outros, chao, x, z, rumo, faixa);
	}

	private static Resultado conta(List<String> apoios, double[][] s, double[] c, List<double[]> outros, Chao chao, double x, double z, float rumo,
			Faixa faixa) {
		// a normal do triângulo dos apoios, para o lado do meio do avião (o corpo fica "em cima" dos apoios)
		double[] n = cruz(sub(s[1], s[0]), sub(s[2], s[0]));
		double tam = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
		if (tam < 1e-9) {
			return null;
		}
		double[] meio = {c[0] / 16.0, c[1] / 16.0, c[2] / 16.0};
		double[] centroide = {(s[0][0] + s[1][0] + s[2][0]) / 3, (s[0][1] + s[1][1] + s[2][1]) / 3, (s[0][2] + s[1][2] + s[2][2]) / 3};
		double lado = (meio[0] - centroide[0]) * n[0] + (meio[1] - centroide[1]) * n[1] + (meio[2] - centroide[2]) * n[2];
		for (int i = 0; i < 3; i++) {
			n[i] = n[i] / tam * (lado < 0 ? -1 : 1);
		}
		float incl = 0;
		float rol = faixa.rolagemDoMeio();
		double py = 0;
		for (int volta = 0; volta < 12; volta++) {
			Montagem.Pose pose = new Montagem.Pose(x, 0, z, rumo, incl, rol);
			Postura.Matriz m = pose.matriz();
			double[][] alvo = new double[3][];
			for (int k = 0; k < 3; k++) {
				double[] w = m.noMundo(s[k][0], s[k][1], s[k][2]);
				alvo[k] = new double[] {x + w[0], chao.altura(x + w[0], z + w[2]), z + w[2]};
			}
			double[] g = cruz(sub(alvo[1], alvo[0]), sub(alvo[2], alvo[0]));
			if (g[1] < 0) {
				g = new double[] {-g[0], -g[1], -g[2]};
			}
			double gt = Math.sqrt(g[0] * g[0] + g[1] * g[1] + g[2] * g[2]);
			for (int i = 0; i < 3; i++) {
				g[i] /= gt;
			}
			float[] ang = alinhar(n, g, rumo, rol);
			if (ang == null) {
				return null;
			}
			float novaIncl = ang[0];
			float novaRol = ang[1];
			Postura.Matriz m2 = new Montagem.Pose(x, 0, z, rumo, novaIncl, novaRol).matriz();
			double soma = 0;
			for (int k = 0; k < 3; k++) {
				double[] w = m2.noMundo(s[k][0], s[k][1], s[k][2]);
				soma += chao.altura(x + w[0], z + w[2]) - w[1];
			}
			double novoPy = soma / 3;
			boolean parou = Math.abs(novaIncl - incl) < 1e-4 && Math.abs(novaRol - rol) < 1e-4 && Math.abs(novoPy - py) < 1e-5;
			incl = novaIncl;
			rol = novaRol;
			py = novoPy;
			if (parou) {
				break;
			}
		}
		Montagem.Pose pose = new Montagem.Pose(x, py, z, rumo, incl, rol);
		Postura.Matriz m = pose.matriz();
		double vao = 0;
		for (int k = 0; k < 3; k++) {
			double[] w = m.noMundo(s[k][0], s[k][1], s[k][2]);
			vao = Math.max(vao, Math.abs(py + w[1] - chao.altura(x + w[0], z + w[2])));
		}
		double folga = Double.MAX_VALUE;
		for (double[] a : outros) {
			double[] w = m.noMundo(a[0] / 16.0, a[1] / 16.0, a[2] / 16.0);
			folga = Math.min(folga, py + w[1] - chao.altura(x + w[0], z + w[2]));
		}
		return new Resultado(pose, List.copyOf(apoios), vao, folga, faixa.aceita(incl, rol));
	}

	/** O apoio (fora dos 3 e dos ausentes) que mais entra no chão, ou null. */
	private static String maisFundo(FamiliaDeAviao f, int toneis, List<String> apoios, Collection<String> ausentes, Montagem.Pose pose, Chao chao) {
		Postura.Matriz m = pose.matriz();
		String pior = null;
		double menor = -0.05;
		for (FamiliaDeAviao.Apoio a : f.apoios(toneis)) {
			if (apoios.contains(a.nome()) || ausentes.contains(a.nome())) {
				continue;
			}
			double[] w = m.noMundo(a.x() / 16.0, a.y() / 16.0, a.z() / 16.0);
			double folga = pose.y() + w[1] - chao.altura(pose.x() + w[0], pose.z() + w[2]);
			if (folga < menor) {
				menor = folga;
				pior = a.nome();
			}
		}
		return pior;
	}

	/**
	 * A inclinação e a rolagem (graus) que levam a normal 'n' do avião à normal 'g' do chão, no rumo dado: Ry(180 - rumo)·Rx(i)·Rz(-r)·n
	 * = g. Das duas rolagens, a mais perto de 'rolPerto'.
	 */
	static float[] alinhar(double[] n, double[] g, float rumo, float rolPerto) {
		double a = Math.toRadians(180 - rumo);
		// desfaz o rumo: h = Ry(a)ᵀ·g
		double hx = Math.cos(a) * g[0] - Math.sin(a) * g[2];
		double hy = g[1];
		double hz = Math.sin(a) * g[0] + Math.cos(a) * g[2];
		// Rz(θ)·n: o x é n.x·cos θ - n.y·sen θ (o Rx não muda o x): igual a hx
		double A = n[0];
		double B = -n[1];
		double R = Math.hypot(A, B);
		if (R < 1e-9) {
			return null;
		}
		double cosArg = Math.max(-1, Math.min(1, hx / R));
		double phi = Math.atan2(B, A);
		double melhorTheta = 0;
		double melhorDist = Double.MAX_VALUE;
		for (double sinal : new double[] {1, -1}) {
			double theta = phi + sinal * Math.acos(cosArg);
			double rol = Math.toDegrees(-theta);
			double dist = Math.abs(((rol - rolPerto) % 360 + 540) % 360 - 180);
			if (dist < melhorDist) {
				melhorDist = dist;
				melhorTheta = theta;
			}
		}
		double vx = n[0] * Math.cos(melhorTheta) - n[1] * Math.sin(melhorTheta);
		double vy = n[0] * Math.sin(melhorTheta) + n[1] * Math.cos(melhorTheta);
		double vz = n[2];
		// Rx(i)·(vx, vy, vz) = (hx, hy, hz): o ângulo no plano y-z
		double i = Math.atan2(hz, hy) - Math.atan2(vz, vy);
		double incl = Math.toDegrees(i);
		incl = ((incl % 360) + 540) % 360 - 180;
		double rol = Math.toDegrees(-melhorTheta);
		double r = rol;
		while (r - rolPerto > 180) {
			r -= 360;
		}
		while (r - rolPerto < -180) {
			r += 360;
		}
		return new float[] {(float) incl, (float) r};
	}

	private static double[] sub(double[] a, double[] b) {
		return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
	}

	private static double[] cruz(double[] a, double[] b) {
		return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
	}
}
