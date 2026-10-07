package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.carros.Composicoes.Ficha;
import com.devilsden.carros.Composicoes.Lugar;
import com.devilsden.carros.Composicoes.NaLinha;
import com.devilsden.carros.NaFerrovia.Cena;
import com.devilsden.carros.Trens.Caixa;
import com.devilsden.carros.Trens.NaVia;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O MAQUINÁRIO NO LUGAR (M4A1b, parte 2; a crítica do M4A1, 2.7: uma lista só, o pórtico contando como um, já em blocos). Os
 * maquinários soltos do lugar (PlantaDoTerminal.maquinasSoltas), cada um sorteado (proposta do agente) e posto onde cabe; o que
 * não cabe vira outro (a empilhadeira sempre tem doca: maquinários ≥ 1 só com um galpão):
 * <ul>
 * <li>a EMPILHADEIRA (40%) no deque de uma doca (PlantaDoTerminal.Doca: o topo em H + 1,5), ao longo dele, o garfo a uma altura
 * qualquer; tombada de lado em 10%;</li>
 * <li>a REACH_STACKER (30%, só onde há pilha de contêineres) num corredor de um pátio de carga com pilhas, ao longo dele: a lança
 * abaixada (50%), erguida segurando um CONTEINER_20 atravessado na garra (30%; a lança sobe até a garra e o contêiner passarem
 * por cima das pilhas) ou tombada de lado com um contêiner caído na frente (20%);</li>
 * <li>o AUTO_DE_LINHA (30%) numa via do pátio (metade) ou na linha perto dele (de 60 a 1.200 blocos da ponta), nos trilhos
 * (70%) ou tombado ao lado deles.</li>
 * </ul>
 * Nada encosta nos veículos já postos, nos caminhões das docas (Vagas) nem no que o desenho do lote tem de pé (o Volume) ou nas
 * pilhas (blocos). O sorteio: SplittableRandom com o SAL_MAQUINA, pela semente do lugar.
 */
final class Maquinas {
	static final long SAL_MAQUINA = 0xCA77_000FL;
	static final double EMPILHADEIRA = 0.40;
	static final double REACH_STACKER = 0.30;
	static final double TOMBADA = 0.10;
	static final double SEGURANDO = 0.30;
	static final double TOMBADO = 0.20;
	static final double AUTO_NO_TRILHO = 0.70;
	static final double AUTO_NO_PATIO = 0.5;
	/** O auto de linha na linha: de AUTO_DE a AUTO_ATE blocos da ponta do pátio. */
	static final double AUTO_DE = 60;
	static final double AUTO_ATE = 1200;
	/**
	 * A lança do reach stacker (px, no espaço do gerador; lab/veiculos/reach_stacker.py, o grupo "lanca" e o "spreader"): o pivô
	 * dela {y, z}, o da garra, o giro do arquivo (a lança abaixada, graus), as travas (o fundo das pontas da garra, abaixo do pivô
	 * dela) e a meia largura da viga. O ReachStackerTest (MaquinasTest) confere no .bbmodel.
	 */
	static final double[] PIVO_DA_LANCA = {56, 52};
	static final double[] PIVO_DA_GARRA = {48, -146};
	static final double LANCA_DO_ARQUIVO = -4;
	static final double TRAVAS = 16;
	static final double MEIA_GARRA = 50;
	/** O contêiner de 20 pés (px): a altura e a meia largura. */
	static final double ALTURA_DO_CONTEINER = 41;
	static final double MEIA_LARGURA_DO_CONTEINER = 20;

	private Maquinas() {
	}

	/** Põe as 'quantas' máquinas do lugar. */
	static void por(Lugar l, int quantas) {
		for (int k = 0; k < quantas; k++) {
			SplittableRandom r = new SplittableRandom(Povoados.mistura(l.semente ^ SAL_MAQUINA ^ (k + 1) * 0x9E37_79B9_7F4A_7C15L));
			double u = r.nextDouble();
			TipoDeCarro t = u < EMPILHADEIRA ? TipoDeCarro.EMPILHADEIRA : u < EMPILHADEIRA + REACH_STACKER ? TipoDeCarro.REACH_STACKER
					: TipoDeCarro.AUTO_DE_LINHA;
			long semente = r.nextLong();
			int g = l.grupo++;
			TipoDeCarro[] ordem = switch (t) {
				case REACH_STACKER -> new TipoDeCarro[] {TipoDeCarro.REACH_STACKER, TipoDeCarro.EMPILHADEIRA, TipoDeCarro.AUTO_DE_LINHA};
				case AUTO_DE_LINHA -> new TipoDeCarro[] {TipoDeCarro.AUTO_DE_LINHA, TipoDeCarro.EMPILHADEIRA, TipoDeCarro.REACH_STACKER};
				default -> new TipoDeCarro[] {TipoDeCarro.EMPILHADEIRA, TipoDeCarro.AUTO_DE_LINHA, TipoDeCarro.REACH_STACKER};
			};
			List<NaFerrovia> feito = null;
			for (int i = 0; i < ordem.length && feito == null; i++) {
				SplittableRandom rc = new SplittableRandom(Povoados.mistura(semente ^ (ordem[i].ordinal() + 1L) * 0x51A7_C0DEL));
				feito = switch (ordem[i]) {
					case REACH_STACKER -> reachStacker(l, rc, g);
					case AUTO_DE_LINHA -> autoDeLinha(l, rc, g, false);
					default -> empilhadeira(l, rc, g);
				};
				l.trocas += feito != null && i > 0 ? 1 : 0;
			}
			if (feito == null) {
				l.trocas++;
				feito = autoDeLinha(l, new SplittableRandom(semente), g, true);
			}
			if (feito != null) {
				l.por(feito);
			}
		}
	}

	// ======================================================================================= a empilhadeira
	/** A EMPILHADEIRA no deque de uma doca (ao longo dele, no meio da fundura), o garfo a uma altura qualquer; null se nenhuma doca serve. */
	static List<NaFerrovia> empilhadeira(Lugar l, SplittableRandom r, int g) {
		List<PlantaDoTerminal.Doca> docas = new ArrayList<>(l.p.docas());
		Composicoes.embaralhar(docas, r);
		boolean tombada = r.nextDouble() < TOMBADA;
		int lado = r.nextBoolean() ? 1 : -1;
		float garfo = (float) (r.nextDouble() * Mecanismo.GARFO_MAXIMO);
		boolean paraTras = r.nextBoolean();
		long semente = r.nextLong();
		TipoDeCarro tipo = TipoDeCarro.EMPILHADEIRA;
		Ficha fi = Composicoes.ficha(tipo, semente, l.companhia);
		for (PlantaDoTerminal.Doca d : docas) {
			int[] q = d.deque();
			boolean emX = q[2] - q[0] >= q[3] - q[1];
			double de = emX ? q[0] : q[1];
			double ate = (emX ? q[2] : q[3]) + 1;
			double curto = emX ? (q[1] + q[3] + 1) / 2.0 : (q[0] + q[2] + 1) / 2.0;
			Volume v = l.r.volume(d.armazem(), l.p.explosoes());
			for (int k = 0; k < 6; k++) {
				double ao = de + 3 + r.nextDouble() * Math.max(0, ate - de - 6);
				double x = emX ? ao : curto;
				double z = emX ? curto : ao;
				float rumo = emX ? (paraTras ? 90 : 270) : (paraTras ? 0 : 180);
				rumo += (float) ((r.nextDouble() - 0.5) * 8);
				float rolagem = tombada ? lado * 90 : 0;
				int amassado = tombada ? Amassado.daPostura(fi.amassado(), rolagem, Postura.Apoio.CHAO, new SplittableRandom(semente)) : fi.amassado();
				Carro c = Composicoes.carro(tipo, fi, x, z, d.topoDoDeque(), (rumo + 360) % 360, 0, rolagem, Postura.Apoio.CHAO, 0, amassado);
				Caixa cx = Trens.caixa(c);
				if (!dentro(cx, q, 0.05) || !noLote(c, d.armazem(), v, true) || l.encosta(cx, List.of(), false)) {
					continue;
				}
				return List.of(new NaFerrovia(c, new Mecanismo(0, 0, 0, 1, garfo, 0), Cena.EMPILHADEIRA, g, null, Double.NaN, 0));
			}
		}
		return null;
	}

	/** A caixa fica dentro do retângulo {x0, z0, x1, z1} (blocos inclusivos), com a folga? */
	static boolean dentro(Caixa c, int[] q, double folga) {
		for (double[] p : c.cantos()) {
			if (p[0] < q[0] + folga || p[0] > q[2] + 1 - folga || p[1] < q[1] + folga || p[1] > q[3] + 1 - folga) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Os blocos do veículo cabem no lote: dentro dele, nada de pé (o Volume) nem pilha de contêiner ('pilhas') nos blocos dele; o
	 * chão inteiro debaixo ('laje': o deque, a laje de concreto em cima do piso).
	 */
	static boolean noLote(Carro c, Predio p, Volume v, boolean laje) {
		return noLote(c, p, v, laje, List.of());
	}

	static boolean noLote(Carro c, Predio p, Volume v, boolean laje, List<PlantaDoTerminal.Pilha> pilhas) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			int x = cel.x() - p.x0();
			int y = cel.y() - p.piso();
			int z = cel.z() - p.z0();
			if (x < 0 || z < 0 || x >= v.largura || z >= v.profundidade || v.em(x, y, z).solida() || !v.em(x, 0, z).solida()) {
				return false;
			}
			if (laje && v.em(x, 1, z) != Peca.LAJE_DE_CONCRETO) {
				return false;
			}
			for (PlantaDoTerminal.Pilha ph : pilhas) {
				if (cel.x() >= ph.x0() && cel.x() <= ph.x1() && cel.z() >= ph.z0() && cel.z() <= ph.z1() && cel.y() >= ph.base()
						&& cel.y() < ph.base() + ph.altura()) {
					return false;
				}
			}
		}
		return true;
	}

	// =================================================================================== o reach stacker
	/** A altura (px) e o z (px) do pivô da garra com a lança 'lanca' (graus acima da abaixada), no espaço do gerador. */
	static double[] garra(double lanca) {
		double a = Math.toRadians(lanca + LANCA_DO_ARQUIVO);
		double dy = PIVO_DA_GARRA[0] - PIVO_DA_LANCA[0];
		double dz = PIVO_DA_GARRA[1] - PIVO_DA_LANCA[1];
		return new double[] {PIVO_DA_LANCA[0] + dy * Math.cos(a) - dz * Math.sin(a), PIVO_DA_LANCA[1] + dy * Math.sin(a) + dz * Math.cos(a)};
	}

	/** O contêiner na garra: o meio do fundo dele no espaço do reach stacker (blocos: {x, y, z}). */
	static double[] naGarra(double lanca) {
		double[] p = garra(lanca);
		return new double[] {0, (p[0] - TRAVAS - ALTURA_DO_CONTEINER) / 16.0, p[1] / 16.0};
	}

	/**
	 * As caixas do que passa do chassi do reach stacker (a garra, e o contêiner nela 'segura') no espaço do gerador (blocos:
	 * {x0, y0, z0, x1, y1, z1}).
	 */
	static List<double[]> doAlto(double lanca, boolean segura) {
		double[] p = garra(lanca);
		List<double[]> c = new ArrayList<>();
		c.add(new double[] {-MEIA_GARRA / 16, (p[0] - TRAVAS) / 16, (p[1] - 6) / 16, MEIA_GARRA / 16, p[0] / 16, (p[1] + 6) / 16});
		if (segura) {
			double fundo = p[0] - TRAVAS - ALTURA_DO_CONTEINER;
			c.add(new double[] {-48 / 16.0, fundo / 16, (p[1] - MEIA_LARGURA_DO_CONTEINER) / 16, 48 / 16.0, (p[0] - TRAVAS) / 16,
				(p[1] + MEIA_LARGURA_DO_CONTEINER) / 16});
		}
		return c;
	}

	/**
	 * O que passa do chassi (a garra e o contêiner nela) fica no lote, sem encostar no que está de pé (o Volume) nem nas pilhas?
	 * As caixas do espaço do gerador vão ao mundo pela pose do veículo (os 8 cantos; o envelope deles).
	 */
	static boolean altoLivre(Carro c, double lanca, boolean segura, Predio p, Volume v, List<PlantaDoTerminal.Pilha> pilhas) {
		for (double[] k : doAlto(lanca, segura)) {
			double[] e = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (int i = 0; i < 8; i++) {
				double[] w = Trens.noMundo(c, k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				for (int a = 0; a < 3; a++) {
					e[a] = Math.min(e[a], w[a]);
					e[a + 3] = Math.max(e[a + 3], w[a]);
				}
			}
			if (e[0] < p.x0() || e[3] > p.x1() + 1 || e[2] < p.z0() || e[5] > p.z1() + 1 || e[1] < p.piso() + 1) {
				return false;
			}
			for (int x = (int) Math.floor(e[0] + 1e-6); x <= (int) Math.floor(e[3] - 1e-6); x++) {
				for (int z = (int) Math.floor(e[2] + 1e-6); z <= (int) Math.floor(e[5] - 1e-6); z++) {
					for (int y = (int) Math.floor(e[1] + 1e-6); y <= (int) Math.floor(e[4] - 1e-6); y++) {
						if (v.em(x - p.x0(), y - p.piso(), z - p.z0()).solida()) {
							return false;
						}
						for (PlantaDoTerminal.Pilha ph : pilhas) {
							if (x >= ph.x0() && x <= ph.x1() && z >= ph.z0() && z <= ph.z1() && y >= ph.base() && y < ph.base() + ph.altura()) {
								return false;
							}
						}
					}
				}
			}
		}
		return true;
	}

	/**
	 * A REACH_STACKER num corredor de um pátio de carga com pilhas, ao longo dele: a lança abaixada, erguida com um contêiner na
	 * garra (a lança sobe até a garra e o contêiner passarem por cima de tudo) ou tombada de lado com um contêiner caído na
	 * frente; null se nenhum corredor serve.
	 */
	static List<NaFerrovia> reachStacker(Lugar l, SplittableRandom r, int g) {
		List<PlantaDoTerminal.Corredor> corredores = new ArrayList<>();
		for (PlantaDoTerminal.Corredor c : l.p.corredores()) {
			for (PlantaDoTerminal.Pilha ph : l.p.pilhas()) {
				if (ph.lote() == c.lote() && !ph.caido()) {
					corredores.add(c);
					break;
				}
			}
		}
		if (corredores.isEmpty()) {
			return null;
		}
		Composicoes.embaralhar(corredores, r);
		double u = r.nextDouble();
		int cena = u < SEGURANDO ? 1 : u < SEGURANDO + TOMBADO ? 2 : 0;
		double lancaBase = cena == 1 ? 25 + 15 * r.nextDouble() : 4 * r.nextDouble();
		int lado = r.nextBoolean() ? 1 : -1;
		boolean paraTras = r.nextBoolean();
		boolean quarenta = r.nextDouble() < 0.4;
		long semente = r.nextLong();
		TipoDeCarro tipo = TipoDeCarro.REACH_STACKER;
		Ficha fi = Composicoes.ficha(tipo, semente, l.companhia);
		for (PlantaDoTerminal.Corredor c : corredores) {
			Predio lote = c.lote();
			boolean emX = c.x1() - c.x0() >= c.z1() - c.z0();
			double largura = (emX ? c.z1() - c.z0() : c.x1() - c.x0()) + 1;
			double comprido = (emX ? c.x1() - c.x0() : c.z1() - c.z0()) + 1;
			if (largura < 5 || comprido < 14) {
				continue;
			}
			Volume v = l.r.volume(lote, l.p.explosoes());
			List<PlantaDoTerminal.Pilha> pilhas = new ArrayList<>();
			for (PlantaDoTerminal.Pilha ph : l.p.pilhas()) {
				if (ph.lote() == lote) {
					pilhas.add(ph);
				}
			}
			List<Caixa> caminhoes = new ArrayList<>();
			for (Carro cm : Vagas.doPredio(lote, () -> v)) {
				caminhoes.add(Trens.caixa(cm));
			}
			double de = emX ? c.x0() : c.z0();
			double curto = emX ? (c.z0() + c.z1() + 1) / 2.0 : (c.x0() + c.x1() + 1) / 2.0;
			int[] q = {c.x0(), c.z0(), c.x1(), c.z1()};
			for (int k = 0; k < 6; k++) {
				double ao = de + 6 + r.nextDouble() * Math.max(0, comprido - 12);
				double x = emX ? ao : curto;
				double z = emX ? curto : ao;
				float rumo = emX ? (paraTras ? 90 : 270) : (paraTras ? 0 : 180);
				float rolagem = cena == 2 ? lado * 90 : 0;
				int amassado = cena == 2 ? Amassado.daPostura(fi.amassado(), rolagem, Postura.Apoio.CHAO, new SplittableRandom(semente)) : fi.amassado();
				Carro rs = Composicoes.carro(tipo, fi, x, z, c.topo(), rumo, 0, rolagem, Postura.Apoio.CHAO, 0, amassado);
				Caixa cx = Trens.caixa(rs);
				if (!dentro(cx, q, 0.05) || !noLote(rs, lote, v, false, pilhas) || encosta(cx, caminhoes) || l.encosta(cx, List.of(), false)) {
					continue;
				}
				// a lança: a mais baixa (a partir da sorteada, de 5 em 5) em que a garra (e o contêiner) passam por cima de tudo
				double lanca = Double.NaN;
				for (double a = lancaBase; a <= Mecanismo.LANCA_MAXIMA + 1e-9; a += 5) {
					if (altoLivre(rs, cena == 2 ? 0 : a, cena == 1, lote, v, pilhas)) {
						lanca = cena == 2 ? 0 : a;
						break;
					}
					if (cena == 2) {
						break;
					}
				}
				if (Double.isNaN(lanca)) {
					continue;
				}
				List<NaFerrovia> saida = new ArrayList<>();
				saida.add(new NaFerrovia(rs, new Mecanismo(0, 0, 0, 1, 0, (float) lanca), Cena.REACH_STACKER, g, null, Double.NaN, 0));
				if (cena == 1) {
					// o contêiner na garra: atravessado (o comprido dele ao longo da viga), o fundo nas travas
					double[] w = Trens.noMundo(rs, naGarra(lanca)[0], naGarra(lanca)[1], naGarra(lanca)[2]);
					Ficha fc = Composicoes.ficha(TipoDeCarro.CONTEINER_20, Povoados.mistura(semente ^ 0xC0_7E1L), 0);
					Carro ct = Composicoes.carro(TipoDeCarro.CONTEINER_20, fc, w[0], w[2], w[1], (rumo + 90) % 360, 0, 0, Postura.Apoio.CHAO, 0,
							fc.amassado());
					saida.add(new NaFerrovia(ct, Mecanismo.REPOUSO, Cena.REACH_STACKER, g, null, Double.NaN, 0));
				} else if (cena == 2) {
					// o contêiner que caiu: na frente dele, ao longo do corredor, de pé ou de lado
					NaFerrovia caido = caido(l, rs, lote, v, pilhas, caminhoes, q, quarenta ? TipoDeCarro.CONTEINER_40 : TipoDeCarro.CONTEINER_20,
							Povoados.mistura(semente ^ 0xCA1D0L), g, r);
					if (caido != null) {
						saida.add(caido);
					}
				}
				return saida;
			}
		}
		return null;
	}

	private static boolean encosta(Caixa c, List<Caixa> outras) {
		for (Caixa o : outras) {
			if (c.cruza(o, Composicoes.FOLGA)) {
				return true;
			}
		}
		return false;
	}

	/** O contêiner caído na frente do reach stacker tombado, no corredor; null se não cabe. */
	private static NaFerrovia caido(Lugar l, Carro rs, Predio lote, Volume v, List<PlantaDoTerminal.Pilha> pilhas, List<Caixa> caminhoes, int[] q,
			TipoDeCarro tipo, long semente, int g, SplittableRandom r) {
		Ficha fc = Composicoes.ficha(tipo, semente, 0);
		double[] f = Trens.frente(rs.rumo());
		Caixa crs = Trens.caixa(rs);
		boolean deLado = r.nextDouble() < 0.4;
		for (int k = 0; k < 5; k++) {
			double afasta = crs.meio() + tipo.comprimento / 32.0 + 0.5 + k;
			double x = crs.x() + f[0] * afasta;
			double z = crs.z() + f[1] * afasta;
			float rumo = (float) ((rs.rumo() + (r.nextDouble() - 0.5) * 30 + 360) % 360);
			Carro ct = Composicoes.carro(tipo, fc, x, z, rs.chao(), rumo, 0, deLado ? 90 : 0, Postura.Apoio.CHAO, 0, fc.amassado());
			Caixa cx = Trens.caixa(ct);
			if (!dentro(cx, q, 0.05) || !noLote(ct, lote, v, false, pilhas) || encosta(cx, caminhoes) || cx.cruza(crs, Composicoes.FOLGA)
					|| l.encosta(cx, List.of(), false)) {
				continue;
			}
			return new NaFerrovia(ct, Mecanismo.REPOUSO, Cena.REACH_STACKER, g, null, Double.NaN, 0);
		}
		return null;
	}

	// ==================================================================================== o auto de linha
	/**
	 * O AUTO_DE_LINHA numa via do pátio ou na linha perto dele, nos trilhos ou tombado ao lado; 'forcar' (a última reserva do
	 * lugar): em qualquer pedaço das vias do pátio, mesmo com o trilho arrancado. Null se não acha lugar.
	 */
	static List<NaFerrovia> autoDeLinha(Lugar l, SplittableRandom r, int g, boolean forcar) {
		boolean noTrilho = forcar || r.nextDouble() < AUTO_NO_TRILHO;
		boolean noPatio = forcar || r.nextDouble() < AUTO_NO_PATIO;
		int sentido = r.nextBoolean() ? 1 : -1;
		int lado = r.nextBoolean() ? 1 : -1;
		double u = r.nextDouble();
		double torto = (r.nextDouble() - 0.5) * 24;
		long semente = r.nextLong();
		TipoDeCarro tipo = TipoDeCarro.AUTO_DE_LINHA;
		double meio = tipo.comprimento / 32.0;
		for (int vez = 0; vez < 2; vez++) {
			boolean patio = noPatio == (vez == 0);
			if (patio) {
				for (PlantaDoTerminal.ViaLivre via : l.vias(r, false)) {
					for (double[] pd : l.pedacos(via, forcar)) {
						double comprido = pd[1] - pd[0];
						if (comprido < 2 * meio + 2) {
							continue;
						}
						double s = pd[0] + meio + 1 + u * (comprido - 2 * meio - 2);
						List<NaFerrovia> feito = noLugar(l, via.trilho(), s, sentido, noTrilho, lado, torto, semente, g, l.chaoDoPatio);
						if (feito != null) {
							l.ocupar(via.trilho(), s - meio - 2, s + meio + 2);
							return feito;
						}
					}
				}
			} else if (!forcar) {
				NaLinha nl = l.procurar(r, 2 * meio + 2, 0, 6, AUTO_DE, AUTO_ATE, true, false);
				if (nl != null) {
					Trilho t = nl.linha().trilho();
					double s = nl.estacao() - nl.sentido() * (meio + 1);
					List<NaFerrovia> feito = noLugar(l, t, s, nl.sentido(), noTrilho, lado, torto, semente, g, new Trens.Chao(l.f, List.of(t)));
					if (feito != null) {
						l.ocupar(t, s - meio - 2, s + meio + 2);
						return feito;
					}
				}
			}
		}
		return null;
	}

	/** O auto de linha com o meio na estação s do trilho: nos trilhos, ou tombado ao lado deles (o lado pela normal do trecho). */
	private static List<NaFerrovia> noLugar(Lugar l, Trilho t, double s, int sentido, boolean noTrilho, int lado, double torto, long semente, int g,
			Trens.Chao chao) {
		TipoDeCarro tipo = TipoDeCarro.AUTO_DE_LINHA;
		Ficha fi = Composicoes.ficha(tipo, semente, l.companhia);
		Carro c;
		if (noTrilho) {
			NaVia nv = Trens.naVia(l.f, t, tipo, s, sentido);
			c = Composicoes.carro(tipo, fi, nv.x(), nv.z(), nv.chao(), nv.rumo(), nv.inclinacao(), 0, Postura.Apoio.CHAO, 0, fi.amassado());
			if (l.encosta(Trens.caixa(c), List.of(), true)) {
				return null;
			}
			return List.of(new NaFerrovia(c, Mecanismo.REPOUSO, Cena.AUTO_DE_LINHA, g, t, s, sentido));
		}
		double[] p = Povoados.pontoNaEstacao(t.trecho(), s);
		double[] d = Povoados.direcaoNaEstacao(t.trecho(), s);
		double[] f = {d[0] * sentido, d[1] * sentido};
		double[] h = {f[0] * Math.cos(Math.toRadians(torto)) - f[1] * Math.sin(Math.toRadians(torto)),
			f[1] * Math.cos(Math.toRadians(torto)) + f[0] * Math.sin(Math.toRadians(torto))};
		for (double afasta : new double[] {2.4, 2.8, 2.0}) {
			double x = p[0] - d[1] * lado * afasta;
			double z = p[1] + d[0] * lado * afasta;
			// tomba para o lado de fora (a rolagem positiva desce o lado direito)
			double[] dv = Trens.direita(h);
			int queda = (-d[1] * lado) * dv[0] + (d[0] * lado) * dv[1] >= 0 ? 1 : -1;
			float rolagem = queda * 90;
			int amassado = Amassado.daPostura(fi.amassado(), rolagem, Postura.Apoio.CHAO, new SplittableRandom(semente));
			c = chao.apoiar(Composicoes.carro(tipo, fi, x, z, 0, Trens.rumo(h[0], h[1]), 0, rolagem, Postura.Apoio.CHAO, 0, amassado),
					Composicoes.VARIACAO, false);
			if (c == null || l.encosta(Trens.caixa(c), List.of(), true)) {
				continue;
			}
			return List.of(new NaFerrovia(c, Mecanismo.REPOUSO, Cena.AUTO_DE_LINHA, g, null, Double.NaN, 0));
		}
		return null;
	}
}
