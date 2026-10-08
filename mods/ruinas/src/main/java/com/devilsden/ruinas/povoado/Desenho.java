package com.devilsden.ruinas.povoado;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;

/**
 * OS DONOS DAS COLUNAS do trilho (M4A1a, trilho.md seções 3 e 13): em cada passo do eixo, UMA coluna recebe o bloco do
 * trilho (o "bloco dono", cujo modelo desenha a via inteira, os dois trilhos, os dormentes e o lastro de cima); as
 * vizinhas só têm lastro. Aqui só a conta: qual coluna é dona, em que direção a via passa por ela, quanto o eixo fica
 * fora do meio dela (o desvio) e se ali a via dobra. Que bloco e que estado isso vira é da rodada 2 (o Trilhos, com a
 * tabela de formas dos blocos).
 *
 * A conta é INTEIRA, perna a perna (Perna: passos iguais de um rumo32, saindo do meio de um bloco): no passo t do eixo
 * dominante, a coluna do eixo menor é v = floorDiv(2·b·t + q, 2q) (o meio arredonda para cima, para +x ou +z do mundo)
 * e o desvio é 16·(b·t − q·v)/q px, exato porque q ∈ {1, 2, 4}. ⚠ Nunca pelo Povoados.posicao: nas inclinações 1/2 e
 * 1/4 a linha passa exatamente entre duas colunas, e o ponto flutuante daria dois donos ou nenhum. A conta não depende
 * do sentido em que a perna é percorrida (o arredondamento é do mundo, não da perna).
 *
 * Cada perna é dona dos seus passos t de 0 até o fim, sem o último (que é o primeiro da seguinte); a última perna leva
 * o fim. Na coluna disputada por dois trilhos, vale a prioridade LINHA > PATIO > RAMAL, depois a ordem (a via principal
 * antes das laterais) e a semente menor: o desvio perde as primeiras colunas, "a agulha foi arrancada".
 */
public final class Desenho {
	private Desenho() {
	}

	/**
	 * Uma PERNA do trilho: 'passos' passos do vetor primitivo do 'rumo' (rumo32, Roteador.vetor), saindo do meio do bloco
	 * (x0, z0); 's0' é a estação (blocos ao longo do trilho) onde ela começa.
	 */
	public record Perna(int x0, int z0, int rumo, int passos, double s0) {
		public int dx() {
			return Roteador.vetor(this.rumo)[0];
		}

		public int dz() {
			return Roteador.vetor(this.rumo)[1];
		}

		/** O comprimento de um passo, em blocos. */
		public double passo() {
			return Math.hypot(this.dx(), this.dz());
		}

		public double comprimento() {
			return this.passos * this.passo();
		}

		public int x1() {
			return this.x0 + this.dx() * this.passos;
		}

		public int z1() {
			return this.z0 + this.dz() * this.passos;
		}

		/** É reta octilinear (0, 45 ou 90°), e não corda? */
		public boolean octilinear() {
			return (this.rumo & 3) == 0;
		}
	}

	/**
	 * O DONO da coluna (x, z):
	 * - 'direcao': de 0 a 15, as 16 direções mod 180° (rumo32 & 15: 0 é o eixo x, 4 a diagonal (1, 1), 8 o eixo z, 12 a
	 *   (−1, 1); os de permeio, as cordas, Roteador.vetor);
	 * - 'desvio': quanto o eixo da via passa fora do meio da coluna, em px (de −8 a 7), ao longo de z se
	 *   desvioEmZ() (a direção fica mais perto do eixo x) e ao longo de x senão; positivo para +z (ou +x);
	 * - 'dobra': na coluna de um vértice, a direção (0 a 15) da via que SAI dele, e 'direcao' é a da que chega; -1 fora
	 *   dos vértices. 'ladoDaDobra': +1 se a meia via que sai vai para o lado do vetor da 'dobra' (Roteador.vetor(dobra)),
	 *   -1 se vai para o lado oposto (com a direção mod 180°, só assim a forma do vértice fica sem ambiguidade); 0 sem dobra;
	 * - 'estacao': a estação da coluna no trilho; 'papel' e 'trilho' (a semente): de quem é.
	 */
	public record Dono(int x, int z, int direcao, int desvio, int dobra, int ladoDaDobra, double estacao, Papel papel, long trilho) {
		/** O desvio é ao longo de z (a direção fica mais perto do eixo x, ou é a diagonal)? */
		public boolean desvioEmZ() {
			int[] v = Roteador.vetor(this.direcao);
			return Math.abs(v[0]) >= Math.abs(v[1]);
		}

		/** O rumo32 de quem anda saindo do vértice (o vetor da meia via que sai), ou -1 sem dobra. */
		public int rumoQueSai() {
			return this.dobra < 0 ? -1 : this.ladoDaDobra > 0 ? this.dobra : this.dobra + 16;
		}

		/** O rumo32 de quem anda chegando no vértice (a meia via que chega aponta para o lado oposto), ou -1 sem dobra. */
		public int rumoQueChega() {
			if (this.dobra < 0) {
				return -1;
			}
			int sai = this.rumoQueSai();
			// das duas leituras da direção (d e d + 16), a vizinha do rumo que sai: a dobra é sempre de uma direção só
			int d = this.direcao;
			int a = Math.floorMod(sai - d, 32);
			return a == 1 || a == 31 ? d : d + 16;
		}
	}

	/** A chave da coluna (x, z) nos mapas de donos. */
	public static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/**
	 * Os donos do trilho no retângulo [x0, x1] × [z0, z1]: um por passo de cada perna, na ordem do trilho. Só os passos
	 * cujo eixo dominante cai no retângulo são contados (o chunk pede o dele, mais a folga).
	 */
	public static List<Dono> donos(Trilho trilho, int x0, int z0, int x1, int z1) {
		List<Dono> saida = new ArrayList<>();
		List<Perna> pernas = trilho.pernas();
		for (int i = 0; i < pernas.size(); i++) {
			Perna p = pernas.get(i);
			Perna antes = i > 0 ? pernas.get(i - 1) : null;
			int dx = p.dx();
			int dz = p.dz();
			boolean emX = Math.abs(dx) >= Math.abs(dz);
			int q = Math.abs(emX ? dx : dz);
			int sa = Integer.signum(emX ? dx : dz);
			int b = emX ? dz : dx;
			int tMax = p.passos() * q - (i + 1 < pernas.size() ? 1 : 0);
			int a0 = emX ? p.x0() : p.z0();
			int lo = emX ? x0 : z0;
			int hi = emX ? x1 : z1;
			int tLo = sa > 0 ? lo - a0 : a0 - hi;
			int tHi = sa > 0 ? hi - a0 : a0 - lo;
			tLo = Math.max(tLo, 0);
			tHi = Math.min(tHi, tMax);
			double porT = p.passo() / q;
			for (int t = tLo; t <= tHi; t++) {
				long num = (long) b * t;
				long v = Math.floorDiv(2 * num + q, 2L * q);
				int desvio = (int) ((16 / q) * (num - q * v));
				int x = emX ? p.x0() + sa * t : p.x0() + (int) v;
				int z = emX ? p.z0() + (int) v : p.z0() + sa * t;
				if (x < x0 || x > x1 || z < z0 || z > z1) {
					continue;
				}
				int direcao = p.rumo() & 15;
				int dobra = -1;
				int lado = 0;
				if (t == 0 && antes != null && antes.rumo() != p.rumo()) {
					direcao = antes.rumo() & 15;
					dobra = p.rumo() & 15;
					lado = p.rumo() < 16 ? 1 : -1;
				}
				saida.add(new Dono(x, z, direcao, desvio, dobra, lado, p.s0() + t * porT, trilho.papel(), trilho.semente()));
			}
		}
		return saida;
	}

	/**
	 * O PASSO de um dono (a via contínua, 07/10/2026): o pedaço do eixo que o modelo dele desenha, de 'de' a 'ate' em
	 * estações (de < ate), com o rumo32 de quem chega e o de quem sai (diferentes só na dobra). Os passos ladrilham o trilho:
	 * o 'ate' de um dono é o 'de' do seguinte (na dobra, meio passo de cada perna).
	 */
	public record Passo(double de, double ate, int rumoQueChega, int rumoQueSai) {
	}

	/** O comprimento (blocos) de um passo do eixo dominante da perna: o passo primitivo dividido pelo período. */
	private static double porT(Perna p) {
		return p.passo() / Math.max(Math.abs(p.dx()), Math.abs(p.dz()));
	}

	/**
	 * O passo do dono cujo pedaço do eixo contém a estação s do trilho (a conta inteira de {@link #donos}, sem procurar
	 * colunas): na perna i, o dono t fica em s0 + t·porT e o passo dele vai de meio porT antes a meio depois; o primeiro
	 * dono de cada perna (o vértice) começa meio porT da perna de antes. Fora do trilho, o passo da ponta.
	 */
	public static Passo passo(Trilho trilho, double s) {
		List<Perna> pernas = trilho.pernas();
		int lo = 0;
		int hi = pernas.size() - 1;
		while (lo < hi) {
			int m = (lo + hi + 1) >>> 1;
			if (pernas.get(m).s0() <= s) {
				lo = m;
			} else {
				hi = m - 1;
			}
		}
		int i = lo;
		Perna p = pernas.get(i);
		double porT = porT(p);
		long t = Math.max(0, (long) Math.floor((s - p.s0()) / porT + 0.5));
		long tMax = (long) p.passos() * Math.max(Math.abs(p.dx()), Math.abs(p.dz()));
		if (t >= tMax && i + 1 < pernas.size()) {
			i++;
			p = pernas.get(i);
			porT = porT(p);
			t = 0;
		}
		t = Math.min(t, tMax);
		double centro = p.s0() + t * porT;
		double de = centro - porT / 2;
		int chega = p.rumo();
		if (t == 0 && i > 0) {
			Perna a = pernas.get(i - 1);
			de = centro - porT(a) / 2;
			chega = a.rumo();
		}
		return new Passo(de, centro + porT / 2, chega, p.rumo());
	}

	/** A prioridade na coluna disputada: LINHA > PATIO > RAMAL, depois a ordem (a principal antes das laterais), a semente menor. */
	public static final Comparator<Trilho> PRIORIDADE = Comparator.comparingInt((Trilho t) -> t.papel().ordinal())
			.thenComparingInt(Trilho::ordem).thenComparingLong(Trilho::semente);

	/** Os donos de todos os trilhos no retângulo, um por coluna (o de maior prioridade), pela chave da coluna. */
	public static Map<Long, Dono> donos(List<Trilho> trilhos, int x0, int z0, int x1, int z1) {
		List<Trilho> ordem = new ArrayList<>(trilhos);
		ordem.sort(PRIORIDADE);
		Map<Long, Dono> saida = new LinkedHashMap<>();
		for (Trilho t : ordem) {
			for (Dono d : donos(t, x0, z0, x1, z1)) {
				saida.putIfAbsent(chave(d.x(), d.z()), d);
			}
		}
		return saida;
	}
}
