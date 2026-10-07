package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.carros.Composicoes.Ficha;
import com.devilsden.carros.Composicoes.Lugar;
import com.devilsden.carros.Composicoes.Membro;
import com.devilsden.carros.Composicoes.NaLinha;
import com.devilsden.carros.NaFerrovia.Cena;
import com.devilsden.carros.Trens.Caixa;
import com.devilsden.carros.Trens.NaVia;
import com.devilsden.ruinas.estrada.ObrasDoTrilho;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A SANFONA (M4A1b, parte 2; o estudo dos trens, 4.3, proposta do agente): o comboio quebrado numa linha, uma corrente 2D de
 * corpos rígidos presos nos engates, em zigue-zague para fora do trilho. O passo a passo está em Lugar.sanfona; aqui, a conta:
 * <ul>
 * <li>o trilho no lugar: P(s), a frente de quem anda F(s) (a direção do trecho vezes o sentido do trem) e a direita dela
 * N(s) = (−F.z, F.x); o lado de fora da curva (ε) pela virada da frente entre s − 40 e s + 40 (na reta, sorteado);</li>
 * <li>cada veículo fora do trilho: o meio, a frente (girada de F pelo giro, positivo para a direita), o jeito (de rodas, de
 * lado, tombado no pé do aterro, capotado) e o chão debaixo dele (Trens.Chao: o mais alto das amostras; o chão com mais de
 * VARIACAO de degrau debaixo dele não serve). A rolagem cai para o lado em que ele saiu;</li>
 * <li>o encaixe (o teste dos eixos separados, Trens.Caixa, com a FOLGA, contra o que já está posto no lugar e na sanfona, e os
 * cantos a até NO_EIXO do eixo): o giro inteiro, 0,7, 0,5, o outro lado (−0,5), 0,5 recuado 3, e por fim reto no eixo,
 * recuado de 0 a 30.</li>
 * </ul>
 */
final class Sanfona {
	private final Lugar l;
	private final NaLinha nl;
	private final List<Membro> comp;
	private final int g;
	private final SplittableRandom r;
	private final Trilho t;
	private final Trecho tr;
	private final int sentido;
	private final Trens.Chao chao;
	private final List<NaFerrovia> saida = new ArrayList<>();
	private final List<Caixa> minhas = new ArrayList<>();
	private double sMin = Double.MAX_VALUE;
	private double sMax = -Double.MAX_VALUE;

	Sanfona(Lugar l, NaLinha nl, List<Membro> comp, int g, SplittableRandom r) {
		this.l = l;
		this.nl = nl;
		this.comp = comp;
		this.g = g;
		this.r = r;
		this.t = nl.linha().trilho();
		this.tr = this.t.trecho();
		this.sentido = nl.sentido();
		this.chao = new Trens.Chao(l.f, List.of(this.t));
	}

	/** As estações que a sanfona ocupa (os meios dos veículos, mais a folga). */
	double[] faixa() {
		return new double[] {this.sMin - 12, this.sMax + 12};
	}

	// ------------------------------------------------------------------------------------------ o trilho
	private double[] ponto(double s) {
		return Povoados.pontoNaEstacao(this.tr, clamp(s));
	}

	private double[] frente(double s) {
		double[] d = Povoados.direcaoNaEstacao(this.tr, clamp(s));
		return new double[] {d[0] * this.sentido, d[1] * this.sentido};
	}

	private double clamp(double s) {
		return Math.max(0, Math.min(this.tr.comprimento(), s));
	}

	/** O vetor f girado de 'graus' para a direita. */
	private static double[] girar(double[] f, double graus) {
		double a = Math.toRadians(graus);
		double[] n = Trens.direita(f);
		return new double[] {f[0] * Math.cos(a) + n[0] * Math.sin(a), f[1] * Math.cos(a) + n[1] * Math.sin(a)};
	}

	/** O lado de fora da curva (+1: a direita de quem anda), ou sorteado na reta. */
	private int ladoDeFora(double sd) {
		double[] a = this.frente(sd - this.sentido * 40);
		double[] b = this.frente(sd + this.sentido * 40);
		double vira = a[0] * b[1] - a[1] * b[0];
		boolean sorteio = this.r.nextBoolean();
		if (Math.abs(vira) < 0.05) {
			return sorteio ? 1 : -1;
		}
		// vira > 0: a frente gira para a direita (a curva para a direita): o lado de fora é a esquerda
		return vira > 0 ? -1 : 1;
	}

	// ------------------------------------------------------------------------------------- um veículo fora
	/** O jeito de quem saiu do trilho. */
	private enum Jeito { RODAS, DE_LADO, TOMBADO, CAPOTADO }

	/** Os sorteios de um veículo fora do trilho, feitos antes de procurar o lugar (a sequência não muda se ele não couber). */
	private record Sorte(Jeito jeito, double rolagem, boolean arrancou, int qualTruque, float giro0, float giro1, double daQueda, long semente) {
	}

	private Sorte sortear(Membro mb, double chanceDeLado) {
		double u = this.r.nextDouble();
		Jeito jeito = u < 0.03 ? Jeito.CAPOTADO : u < 0.03 + chanceDeLado ? Jeito.DE_LADO : Jeito.RODAS;
		double rolagem = this.r.nextDouble();
		boolean arrancou = mb.tipo().categoria == TipoDeCarro.Categoria.TREM && this.r.nextDouble() < 0.25;
		int qual = this.r.nextInt(2);
		float g0 = (float) ((this.r.nextBoolean() ? 1 : -1) * (5 + 30 * this.r.nextDouble()));
		float g1 = (float) ((this.r.nextBoolean() ? 1 : -1) * (5 + 30 * this.r.nextDouble()));
		return new Sorte(jeito, rolagem, arrancou, qual, g0, g1, this.r.nextDouble(), this.r.nextLong());
	}

	/**
	 * O veículo fora do trilho com o meio em (x, z), a frente 'h' e o jeito: a rolagem para o lado 'queda' (pela direita de quem
	 * anda no trilho), o chão debaixo dele; null se o chão tem degrau.
	 */
	private NaFerrovia fora(Membro mb, Sorte so, Jeito jeito, double x, double z, double[] h, int queda, boolean cabeca) {
		TipoDeCarro tipo = mb.tipo();
		Ficha fi = Composicoes.ficha(tipo, mb.semente(), this.l.companhia);
		float rumo = Trens.rumo(h[0], h[1]);
		// a queda para a direita do veículo?
		double[] n = Trens.direita(this.frente(Composicoes.estacao(this.t, x, z)));
		double[] dv = Trens.direita(h);
		int ladoDoVeiculo = (n[0] * queda) * dv[0] + (n[1] * queda) * dv[1] >= 0 ? 1 : -1;
		float rolagem = switch (jeito) {
			case DE_LADO -> ladoDoVeiculo * 90;
			case TOMBADO -> (float) (ladoDoVeiculo * (110 + 50 * so.rolagem()));
			case CAPOTADO -> 180;
			default -> tipo == TipoDeCarro.PLATAFORMA ? 0 : (float) (ladoDoVeiculo * 8 * so.rolagem());
		};
		boolean deRodas = jeito == Jeito.RODAS;
		// sem os dois truques, o estrado no chão (a plataforma não: sem eles ela ficaria com um bloco de altura só)
		int rodas = so.arrancou() && deRodas && tipo != TipoDeCarro.PLATAFORMA ? 2 : 0;
		int soltos = so.arrancou() && !deRodas ? 1 << so.qualTruque() : 0;
		SplittableRandom q = new SplittableRandom(so.semente());
		int amassado = Amassado.daPostura(fi.amassado(), rolagem, Postura.Apoio.CHAO, q);
		// o lado que bateu no vizinho (o zigue-zague) e a frente da locomotiva da cabeça
		amassado = Amassado.mais(amassado, ladoDoVeiculo > 0 ? Amassado.Zona.LADO_D : Amassado.Zona.LADO_E,
				q.nextDouble() < 0.5 ? Amassado.LEVE : q.nextBoolean() ? Amassado.PESADA_FRENTE : Amassado.PESADA_TRAS);
		if (cabeca && tipo == TipoDeCarro.LOCOMOTIVA) {
			double ub = q.nextDouble();
			amassado = Amassado.mais(amassado, Amassado.Zona.FRENTE, ub < 0.6 ? Amassado.PAREDE : ub < 0.85 ? Amassado.LEVE : 0);
		}
		Carro c = Composicoes.carro(tipo, fi, x, z, 0, rumo, 0, rolagem, Postura.Apoio.CHAO, rodas, amassado);
		// deitado no chão: inclinado pelo plano dele (a plataforma só pela frente: os contêineres) e apoiado no ponto mais alto
		Carro apoiado = this.chao.apoiar(c, Composicoes.VARIACAO, tipo == TipoDeCarro.PLATAFORMA);
		if (apoiado == null) {
			return null;
		}
		Mecanismo mec = Composicoes.mecanismo(tipo, fi, so.giro0(), so.giro1(), soltos);
		return new NaFerrovia(apoiado, mec, Cena.SANFONA, this.g, null, Double.NaN, 0);
	}

	/** O veículo cabe: longe dos postos e dos lotes, os cantos a até 'eixo' do eixo do trilho. */
	private boolean cabe(NaFerrovia v, double eixo) {
		Caixa cx = Trens.caixa(v.carro());
		for (double[] c : cx.cantos()) {
			Posicao p = Trens.posicao(this.tr, c[0], c[1]);
			if (p == null || Math.abs(p.lado()) > eixo) {
				return false;
			}
		}
		return !this.l.encosta(cx, this.minhas, true);
	}

	/** O que foi jogado ao lado (o truque, o contêiner) fica na faixa da sanfona: os cantos a até ROLOU do eixo. */
	private boolean naFaixa(NaFerrovia v) {
		for (double[] c : Trens.caixa(v.carro()).cantos()) {
			Posicao p = Trens.posicao(this.tr, c[0], c[1]);
			if (p == null || Math.abs(p.lado()) > Composicoes.ROLOU) {
				return false;
			}
		}
		return true;
	}

	private void por(NaFerrovia v) {
		this.saida.add(v);
		Caixa cx = Trens.caixa(v.carro());
		this.minhas.add(cx);
		for (double[] c : cx.cantos()) {
			double s = Composicoes.estacao(this.t, c[0], c[1]);
			this.sMin = Math.min(this.sMin, s);
			this.sMax = Math.max(this.sMax, s);
		}
	}

	/** Os de cima e de perto: o contêiner da plataforma (de rodas: em cima; deitada: caído ao lado) e o truque arrancado. */
	private void junto(NaFerrovia v, Membro mb, Sorte so, int queda) {
		Carro c = v.carro();
		Ficha fi = Composicoes.ficha(mb.tipo(), mb.semente(), this.l.companhia);
		if (c.tipo() == TipoDeCarro.PLATAFORMA && fi.carga() != 0) {
			if (c.deRodas()) {
				for (NaFerrovia ct : Composicoes.carga(c, fi, Cena.SANFONA, this.g)) {
					this.saida.add(ct);
				}
			} else {
				int quantos = fi.carga() == 1 ? 2 : 1;
				for (int k = 0; k < quantos; k++) {
					TipoDeCarro tc = fi.carga() == 2 ? TipoDeCarro.CONTEINER_40 : TipoDeCarro.CONTEINER_20;
					boolean deLado = this.r.nextDouble() < 0.4;
					NaFerrovia caido = this.l.aoLado(c, tc, Povoados.mistura(fi.semente() ^ (k + 7) * 0xC0_7E1L), 0, deLado,
							(float) (c.rumo() + (this.r.nextDouble() - 0.5) * 60), this.chao, Cena.SANFONA, this.g, this.minhas, this.r);
					if (caido != null && this.naFaixa(caido)) {
						this.por(caido);
					}
				}
			}
		}
		if (so.arrancou()) {
			int truques = c.rodas() == 2 ? 2 : 1;
			for (int k = 0; k < truques; k++) {
				NaFerrovia solto = this.l.truqueSolto(c, k == 0 ? queda : 0, this.chao, Cena.SANFONA, this.g, this.minhas, this.r);
				if (solto != null && this.naFaixa(solto)) {
					this.por(solto);
				}
			}
		}
	}

	/** O ponto de trás (o engate) do veículo de frente 'h' com o meio em (x, z). */
	private static double[] traseira(double x, double z, double[] h, Membro mb) {
		double meio = mb.passo() / 2;
		return new double[] {x - h[0] * meio, z - h[1] * meio};
	}

	// ------------------------------------------------------------------------------------------------ montar
	/** A sanfona inteira (a cabeça, o zigue-zague e a cauda nos trilhos), ou null se a cabeça não cabe. */
	List<NaFerrovia> montar() {
		double sd = this.nl.estacao();
		int fora = this.ladoDeFora(sd);
		// a cabeça: correu além do ponto e saiu para fora, o nariz para fora
		Membro cabeca = this.comp.get(0);
		double corre = 5 + 20 * this.r.nextDouble();
		double afasta = 2.5 + 4.5 * this.r.nextDouble();
		double nariz = 8 + 22 * this.r.nextDouble();
		Sorte s0 = this.sortear(cabeca, 0.45);
		double s = sd + this.sentido * corre;
		NaFerrovia v0 = null;
		double[] h = null;
		for (double fator : new double[] {1, 0.7, 0.45, 0.3}) {
			double[] p = this.ponto(s);
			double[] f = this.frente(s);
			double[] n = Trens.direita(f);
			h = girar(f, fora * nariz * fator);
			double x = p[0] + n[0] * fora * afasta * fator;
			double z = p[1] + n[1] * fora * afasta * fator;
			v0 = this.fora(cabeca, s0, s0.jeito(), x, z, h, fora, true);
			if (v0 != null && this.cabe(v0, Composicoes.NO_EIXO)) {
				break;
			}
			v0 = null;
		}
		if (v0 == null) {
			return null;
		}
		this.por(v0);
		this.junto(v0, cabeca, s0, fora);
		// o zigue-zague
		double amplitude = 20 + 45 * this.r.nextDouble();
		int k = 2 + this.r.nextInt(6);
		Membro anterior = cabeca;
		NaFerrovia ultimo = v0;
		double[] hAnterior = h;
		int i = 1;
		for (; i < this.comp.size() && i <= k; i++) {
			Membro mb = this.comp.get(i);
			Sorte so = this.sortear(mb, 0.30);
			boolean quebrou = this.r.nextDouble() < 0.35;
			double vao = quebrou ? 1 + 4 * this.r.nextDouble() : 0;
			boolean rolarSorteio = this.r.nextDouble() < 0.5;
			double[] rr = traseira(ultimo.carro().x(), ultimo.carro().z(), hAnterior, anterior);
			double sR = Composicoes.estacao(this.t, rr[0], rr[1]);
			double[] f = this.frente(sR);
			double giro = (i % 2 == 1 ? -1 : 1) * fora * amplitude * Math.max(0.2, 1 - 0.12 * i);
			NaFerrovia v = null;
			double[] hv = null;
			double[][] tentativas = {{1, 0}, {0.7, 0}, {0.5, 0}, {-0.5, 0}, {0.5, 3}};
			for (int a = 0; a < tentativas.length + 16 && v == null; a++) {
				double fator = a < tentativas.length ? tentativas[a][0] : 0;
				double recuo = a < tentativas.length ? tentativas[a][1] : 2 * (a - tentativas.length);
				hv = girar(f, giro * fator);
				double fx = rr[0] - f[0] * (vao + recuo);
				double fz = rr[1] - f[1] * (vao + recuo);
				double meio = mb.passo() / 2;
				double x = fx - hv[0] * meio;
				double z = fz - hv[1] * meio;
				int queda = giro * fator >= 0 ? 1 : -1;
				Jeito jeito = fator == 0 && so.jeito() == Jeito.RODAS ? Jeito.RODAS : so.jeito();
				NaFerrovia tentativa = this.fora(mb, so, jeito, x, z, hv, queda, false);
				if (tentativa != null && this.cabe(tentativa, Composicoes.NO_EIXO)) {
					v = tentativa;
					// o que rolou o aterro: o aterro alto (3 ou mais) do lado em que ele saiu, tombado ou capotado no pé dele
					if (rolarSorteio && fator != 0) {
						NaFerrovia rolou = this.rolou(mb, so, x, z, hv, queda);
						if (rolou != null) {
							v = rolou;
						}
					}
				}
			}
			if (v == null) {
				break;
			}
			this.por(v);
			this.junto(v, mb, so, giro >= 0 ? 1 : -1);
			anterior = mb;
			ultimo = v;
			hAnterior = hv;
		}
		// a cauda: o resto nos trilhos atrás, desengatado de 1 a 4, o primeiro com o truque da frente fora
		if (i < this.comp.size()) {
			double[] rr = traseira(ultimo.carro().x(), ultimo.carro().z(), hAnterior, anterior);
			double cabecaDaCauda = Composicoes.estacao(this.t, rr[0], rr[1]) - this.sentido * (1 + 3 * this.r.nextDouble());
			this.cauda(this.comp.subList(i, this.comp.size()), cabecaDaCauda, fora);
		}
		return this.saida;
	}

	/** O veículo que rolou o aterro: mais para fora, no pé dele, tombado ou capotado; null se o aterro é baixo ou não cabe. */
	private NaFerrovia rolou(Membro mb, Sorte so, double x, double z, double[] h, int queda) {
		Posicao p = Trens.posicao(this.tr, x, z);
		if (p == null) {
			return null;
		}
		double sp = p.estacao();
		double[] base = this.ponto(sp);
		double[] n = Trens.direita(this.frente(sp));
		ObrasDoTrilho o = this.l.f.obras(this.t);
		double berma = PlanoDaFerrovia.topo(PlanoDaFerrovia.Faixa.BERMA, o.topo(sp)) / 16.0;
		double[] longe = {base[0] + n[0] * queda * 9, base[1] + n[1] * queda * 9};
		double aterro = berma - this.chao.em(longe[0], longe[1]);
		if (aterro < 3) {
			return null;
		}
		double lado = PlanoDaFerrovia.BERMA + aterro + 2 + mb.tipo().alturaMaxima() / 32.0;
		double rx = base[0] + n[0] * queda * lado;
		double rz = base[1] + n[1] * queda * lado;
		Jeito jeito = so.rolagem() < 0.6 ? Jeito.TOMBADO : Jeito.CAPOTADO;
		NaFerrovia v = this.fora(mb, so, jeito, rx, rz, h, queda, false);
		return v != null && this.cabe(v, Composicoes.ROLOU) ? v : null;
	}

	/**
	 * A cauda da sanfona nos trilhos (o engate da frente do primeiro na estação 'cabeca'): o primeiro com o truque da frente fora
	 * (para o lado de fora), os outros nos trilhos; onde o trilho falta debaixo de um truque (o pedaço arrancado que derrubou o
	 * trem), no lastro, ao longo do eixo e um pouco torto. Para na ponta da linha ou onde algo encosta.
	 */
	private void cauda(List<Membro> resto, double cabeca, int fora) {
		ObrasDoTrilho o = this.l.f.obras(this.t);
		double s = cabeca;
		double desvio = fora * this.sentido * (0.4 + 0.5 * this.r.nextDouble());
		for (int j = 0; j < resto.size(); j++) {
			Membro mb = resto.get(j);
			double meio = s - this.sentido * mb.passo() / 2;
			int sv = mb.deCostas() ? -this.sentido : this.sentido;
			double b = mb.tipo().truque / 16.0;
			if (meio - b < 0 || meio + b > this.tr.comprimento()) {
				return;
			}
			boolean temTrilho = Composicoes.inteiro(o, meio - b) && Composicoes.inteiro(o, meio + b);
			float torto = (float) ((this.r.nextBoolean() ? 1 : -1) * (5 + 15 * this.r.nextDouble()));
			float giro = (float) ((this.r.nextDouble() - 0.5) * 10);
			Ficha fi = Composicoes.ficha(mb.tipo(), mb.semente(), this.l.companhia);
			NaVia nv = j == 0 && temTrilho ? Trens.comAFrenteFora(this.l.f, this.t, mb.tipo(), meio, sv, desvio, false, torto)
					: Trens.naVia(this.l.f, this.t, mb.tipo(), meio, sv);
			NaFerrovia v;
			if (temTrilho) {
				Carro c = Composicoes.carro(mb.tipo(), fi, nv.x(), nv.z(), nv.chao(), nv.rumo(), nv.inclinacao(), 0, Postura.Apoio.CHAO, 0,
						fi.amassado());
				v = new NaFerrovia(c, Composicoes.mecanismo(mb.tipo(), fi, nv.giroDaFrente(), nv.giroDeTras(), 0), Cena.SANFONA, this.g,
						j == 0 ? null : this.t, j == 0 ? Double.NaN : meio, j == 0 ? 0 : sv);
			} else {
				Carro c = this.chao.apoiar(Composicoes.carro(mb.tipo(), fi, nv.x(), nv.z(), 0, (nv.rumo() + giro + 360) % 360, 0, 0, Postura.Apoio.CHAO,
						0, fi.amassado()), Composicoes.VARIACAO, mb.tipo() == TipoDeCarro.PLATAFORMA);
				if (c == null) {
					return;
				}
				v = new NaFerrovia(c, Composicoes.mecanismo(mb.tipo(), fi, torto, -torto / 2, 0), Cena.SANFONA, this.g, null, Double.NaN, 0);
			}
			if (this.l.encosta(Trens.caixa(v.carro()), this.minhas, true)) {
				return;
			}
			this.por(v);
			for (NaFerrovia ct : Composicoes.carga(v.carro(), fi, Cena.SANFONA, this.g)) {
				this.saida.add(ct);
			}
			s -= this.sentido * mb.passo();
		}
	}
}
