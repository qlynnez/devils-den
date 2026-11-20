package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.criaturas.acoes.Acao;
import com.devilsden.criaturas.acoes.Esqueleto;
import com.devilsden.criaturas.acoes.Passada;
import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;

/**
 * O RASTEJAR procedural (a V3, 20/11/2026; a lista da V3, R-01 a R-06 e as provas P-03 e P-04): o pé que não escorrega (o passo contra a
 * velocidade, de 0,5 a 7,5 blocos/s), a cadência, o arco, as fases sem simetria, a escolha dos apoios em 2.000 genomas e o IK de 2 ossos no
 * corpo do trailer (o punho no alvo, nenhuma virada de junta, o maior passo de junta por quadro anotado).
 */
class PassadaTest {
	static final double[] VELOCIDADES = {0.5, 1.0, 2.0, 2.8, 4.0, 5.0, 5.8, 7.5};

	/** Uma volta da passada no mundo: a fase pela distância (o animador), o alvo de cada apoio e o deslize no chão. */
	@Test
	void oPeNaoEscorregaEACadencia() {
		double pior = 0.0;
		double maisVoltas = 0.0;
		for (long semente = 1; semente <= 400; semente++) {
			Genoma g = Genomas.sortear(semente * 7919L);
			Genoma.Passo p = g.passo();
			for (double v : VELOCIDADES) {
				double vPx = Passada.emPx(v, g.escala());
				double sEf = Passada.passoEfetivo(p.comprimento(), vPx, p.noChao(), Passada.voltasMaximas(p.cadencia()));
				double dVolta = Passada.porVolta(sEf, p.noChao());
				double voltas = vPx / dVolta;
				maisVoltas = Math.max(maisVoltas, voltas);
				assertTrue(voltas <= Passada.voltasMaximas(p.cadencia()) + 1e-6, "a cadência passou do teto: " + voltas);
				for (double comprimento : new double[] {13.9, 21.1, 30.0}) {
					double sk = Passada.passoDoApoio(sEf, comprimento);
					double nk = Passada.noChaoDoApoio(p.noChao(), sEf, sk);
					double[] casa = {10, -0.7, -20};
					double[] a = new double[4];
					double dt = 1.0 / 120.0;
					double u = 0.0;
					double corpo = 0.0;
					double toque = Double.NaN;
					for (int q = 0; q < 240; q++) {
						corpo -= vPx * dt;
						u += vPx * dt / dVolta;
						Passada.alvo(u, 0.3, nk, sk, p.altura(), casa, a);
						double mundo = corpo + a[2];
						if (a[3] == 0.0) {
							if (Double.isNaN(toque)) {
								toque = mundo;
							}
							pior = Math.max(pior, Math.abs(mundo - toque) / (2.0 * sk));
						} else {
							toque = Double.NaN;
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[V3] o deslize no chão: %.4f%% do passo no pior caso; a cadência no máximo %.2f voltas/s%n", 100.0 * pior,
				maisVoltas);
		assertTrue(pior <= 0.02, "o apoio escorrega " + pior);
	}

	@Test
	void oArcoEAsFasesSemSimetria() {
		double[] a = new double[4];
		double[] casa = {10, -0.7, -20};
		double alto = 0.0;
		for (int i = 0; i <= 1000; i++) {
			Passada.alvo(i / 1000.0, 0.0, 0.65, 8.0, 3.5, casa, a);
			alto = Math.max(alto, casa[1] - a[1]);
		}
		assertEquals(3.5, alto, 1e-3);
		int quase = 0;
		int pares = 0;
		for (long s = 1; s <= 2000; s++) {
			List<Passada.Apoio> l = Passada.fases(Passada.DO_TRAILER, (int) (s % 720), -1, s * 31L);
			for (int i = 0; i < l.size(); i++) {
				for (int j = i + 1; j < l.size(); j++) {
					double d = Math.abs(l.get(i).fase() - l.get(j).fase());
					d = Math.min(d, 1.0 - d);
					assertTrue(d > 0.04, "duas fases quase iguais");
					if (Acao.outroLado(l.get(i).encaixe()).equals(l.get(j).encaixe())) {
						// o par esquerda e direita: nunca a meia volta exata (a simetria do bicho de verdade)
						pares++;
						assertTrue(Math.abs(d - 0.5) > 1e-9, "o par a meia volta exata");
						if (Math.abs(d - 0.5) < 0.005) {
							quase++;
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[V3] os pares esquerda e direita a ±0,005 da meia volta: %d de %d (%.1f%%)%n", quase, pares, 100.0 * quase / pares);
		assertTrue(quase < 0.05 * pares, "simétrico demais");
	}

	@Test
	void osApoiosEm2000Genomas() throws Exception {
		EsqueletoDoPlano ep = new EsqueletoDoPlano(AcoesDaCriaturaTest.plano('b'));
		int[] porNumero = new int[16];
		for (long s = 1; s <= 2000; s++) {
			Genoma g = Genomas.sortear(s * 104729L);
			Passada.Escolha e = Passada.escolher(g, Fenotipo.de(g), enc -> ep.cadeia(enc) != null && ep.visivel(ep.esq.nome(ep.cadeia(enc)[0])));
			assertTrue(e.apoios().size() >= 2, "menos de 2 apoios");
			assertEquals(e.apoios().size(), new java.util.HashSet<>(e.apoios()).size(), "apoio repetido");
			porNumero[e.apoios().size()]++;
			for (String enc : e.apoios()) {
				double[] c = Passada.casa(enc, e.doTrailer().getOrDefault(enc, true));
				assertTrue(c[1] < 0 && Math.abs(c[0]) < 30 && Math.abs(c[2]) < 40);
				assertEquals(1.0, Esqueleto.norma(Passada.polo(enc, c)), 1e-9);
			}
		}
		StringBuilder sb = new StringBuilder();
		for (int n = 0; n < porNumero.length; n++) {
			if (porNumero[n] > 0) {
				sb.append(n).append(" apoios: ").append(porNumero[n]).append("; ");
			}
		}
		System.out.println("[V3] os apoios no corpo do trailer (forma B), 2.000 genomas: " + sb);
	}

	/** O rastejar inteiro no corpo do trailer: o corpo do JSON pela fase e o IK dos apoios, 3 voltas a 60 qps, em 300 genomas e nas 3 formas. */
	@Test
	void oIkDoRastejarAlcancaENaoVira() throws Exception {
		Acao rast = EsqueletoDoPlano.acoes(null).get("rastejar");
		double maior = 0.0;
		double erroMax = 0.0;
		int viradas = 0;
		int alcancaveis = 0;
		String pior = "";
		String ondeMaior = "";
		List<String> relato = new ArrayList<>();
		Map<String, com.devilsden.criaturas.corpo.Peca> bib = PartesDaCriaturaTest.biblioteca();
		for (char forma : new char[] {'a', 'b', 'c', 'V'}) {
			for (long s = 1; s <= (forma == 'V' ? 300 : 100); s++) {
				Genoma g = Genomas.sortear(s * 15485863L + forma);
				net.minecraft.nbt.CompoundTag volta = new net.minecraft.nbt.CompoundTag();
				// 'V': a árvore INTEIRA do indivíduo (o corpo, as famílias e os braços da V2: a MontagemDoFenotipo), a do jogo de agora
				EsqueletoDoPlano ep = new EsqueletoDoPlano(forma == 'V'
						? com.devilsden.criaturas.corpo.Montagem.montar(bib, com.devilsden.criaturas.corpo.Receitas.de(g, volta),
								r -> com.devilsden.criaturas.corpo.MontagemDoFenotipo.montar(r, g, volta))
						: AcoesDaCriaturaTest.plano(forma));
				Genoma.Passo p = g.passo();
				Fenotipo fen = Fenotipo.de(g, volta);
				Map<String, Boolean> dt = new java.util.HashMap<>();
				for (Fenotipo.Braco b : fen.bracos()) {
					dt.put(b.encaixe(), forma != 'V' || b.doTrailer());
				}
				Passada.Escolha esc = Passada.escolher(g, fen, enc -> ep.cadeia(enc) != null && ep.visivel(ep.esq.nome(ep.cadeia(enc)[0])));
				List<Passada.Apoio> ap = Passada.fases(esc.apoios(), p.ordem(), esc.manco(), g.semente());
				double v = 5.0;
				double vPx = Passada.emPx(v, g.escala());
				double sEf = Passada.passoEfetivo(p.comprimento(), vPx, p.noChao(), Passada.voltasMaximas(p.cadencia()));
				double dVolta = Passada.porVolta(sEf, p.noChao());
				int quadros = (int) Math.ceil(3.0 * dVolta / vPx * 60.0);
				Map<String, double[][]> antes = new TreeMap<>();
				Map<String, double[][]> pontosAntes = new TreeMap<>();
				double[] a = new double[4];
				for (int q = 0; q <= quadros; q++) {
					double u = vPx * (q / 60.0) / dVolta;
					ep.reiniciar();
					ep.somar(rast, (float) ((u - Math.floor(u)) * rast.duracao()), 1.0);
					// a cadeia que é apoio não leva o FK da base (o AnimadorDaCriatura: a pose do fenótipo, rígida)
					for (Passada.Apoio apo : ap) {
						int[] cad = ep.cadeia(apo.encaixe());
						for (int k = 0; k <= cad.length; k++) {
							int o = k < cad.length ? cad[k] : ep.punho(apo.encaixe());
							double[] r = ep.repouso[o];
							ep.esq.rx[o] = r[3];
							ep.esq.ry[o] = r[4];
							ep.esq.rz[o] = r[5];
						}
					}
					ep.esq.calcular();
					int raiz = ep.esq.indice("raiz");
					double[] rr = ep.esq.rotacao(raiz).clone();
					double[] pr = ep.esq.pivo(raiz).clone();
					for (Passada.Apoio apo : ap) {
						int[] cad = ep.cadeia(apo.encaixe());
						int punho = ep.punho(apo.encaixe());
						double comp = comprimento(ep.esq, cad, punho);
						double[] o = ep.esq.pivo(cad[0]);
						double[] ombro = Esqueleto.aplicar(Esqueleto.transposta(rr), new double[] {o[0] - pr[0], o[1] - pr[1], o[2] - pr[2]});
						double[] casa = new double[3];
						double sk = Passada.aoAlcance(Passada.casa(apo.encaixe(), dt.getOrDefault(apo.encaixe(), true)), ombro, comp, sEf, casa);
						if (sk < 0.0) {
							continue;
						}
						double nk = Passada.noChaoDoApoio(p.noChao(), sEf, sk);
						if (apo.manco()) {
							a[0] = casa[0];
							a[1] = casa[1] - 2.0 * p.altura();
							a[2] = casa[2];
						} else {
							Passada.alvo(u, apo.fase(), nk, sk, p.altura(), casa, a);
						}
						double[] alvo = mais(pr, Esqueleto.aplicar(rr, new double[] {a[0], a[1], a[2]}));
						double[] polo = Esqueleto.aplicar(rr, Passada.polo(apo.encaixe(), casa));
						double longe = Esqueleto.dist(alvo, ep.esq.pivo(cad[0]));
						double[] l12 = partes(ep.esq, cad, punho);
						double erro = ep.esq.ik(cad, punho, alvo, polo, 1.0);
						// alcançável: nem longe demais (a cadeia esticada) nem perto demais (a parte maior dobrada sobre a menor)
						if (longe <= 0.97 * comp && longe >= Math.abs(l12[0] - l12[1]) + 0.2) {
							alcancaveis++;
							if (erro > erroMax) {
								erroMax = erro;
								pior = String.format(Locale.ROOT, "%c/%d/%s: a %.2f px do ombro, L1 %.2f, L2 %.2f", forma, s, apo.encaixe(), longe, l12[0], l12[1]);
							}
						}
					}
					for (String enc : esc.apoios()) {
						int[] cad = ep.cadeia(enc);
						int punho = ep.punho(enc);
						double[][] n = ep.esq.normais(cad, punho);
						double[][] pts = new double[cad.length + 1][];
						for (int k = 0; k < cad.length; k++) {
							pts[k] = ep.esq.pivo(cad[k]).clone();
						}
						pts[cad.length] = ep.esq.pivo(punho).clone();
						double[][] na = antes.get(enc);
						if (na != null) {
							for (int k = 0; k < n.length; k++) {
								double d = n[k][0] * na[k][0] + n[k][1] * na[k][1] + n[k][2] * na[k][2];
								if (Esqueleto.norma(n[k]) > 0 && Esqueleto.norma(na[k]) > 0 && d < -0.3) {
									viradas++;
									if (relato.size() < 8) {
										relato.add(forma + "/" + s + "/" + enc + "/junta" + (k + 1) + "@" + q);
									}
								}
							}
							double[][] pa = pontosAntes.get(enc);
							for (int k = 0; k < pts.length; k++) {
								double passo = Esqueleto.dist(pts[k], pa[k]);
								if (passo > maior) {
									maior = passo;
									ondeMaior = String.format(Locale.ROOT, "%c/%d/%s/ponto%d@%d (u %.3f, %d apoios, a cadeia de %d)", forma, s, enc, k, q, u,
											esc.apoios().size(), cad.length);
								}
							}
						}
						antes.put(enc, n);
						pontosAntes.put(enc, pts);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[V3] o rastejar a 5 blocos/s (300 genomas no corpo do trailer e 300 na árvore inteira, 3 voltas, 60 qps): o punho a %.3f px do alvo alcançável (%d), "
				+ "o maior passo de junta por quadro %.1f cm (a 24 qps: ~%.1f cm), %d viradas%n", erroMax, alcancaveis, maior * EsqueletoDoPlano.CM,
				maior * EsqueletoDoPlano.CM * 2.5, viradas);
		System.out.println("[V3] o maior passo de junta do rastejar: " + ondeMaior);
		assertTrue(erroMax <= 0.3, "o punho longe do alvo alcançável: " + erroMax + " (" + pior + ")");
		assertEquals(0, viradas, "juntas viradas: " + relato);
	}

	/** O rastro do braço c_d como apoio (a forma c, a semente 54 do teste): o alvo, a distância, o punho e a normal do cotovelo. */
	@Test
	void rastroDoBracoCurto() throws Exception {
		Acao rast = EsqueletoDoPlano.acoes(null).get("rastejar");
		EsqueletoDoPlano ep = new EsqueletoDoPlano(AcoesDaCriaturaTest.plano('c'));
		Genoma g = Genomas.sortear(54 * 15485863L + 'c');
		Genoma.Passo p = g.passo();
		Passada.Escolha esc = Passada.escolher(g, Fenotipo.de(g), enc -> ep.cadeia(enc) != null && ep.visivel(ep.esq.nome(ep.cadeia(enc)[0])));
		List<Passada.Apoio> ap = Passada.fases(esc.apoios(), p.ordem(), esc.manco(), g.semente());
		double vPx = Passada.emPx(5.0, g.escala());
		double sEf = Passada.passoEfetivo(p.comprimento(), vPx, p.noChao(), Passada.voltasMaximas(p.cadencia()));
		double dVolta = Passada.porVolta(sEf, p.noChao());
		double[] a = new double[4];
		for (int q = 0; q <= 16; q++) {
			double u = vPx * (q / 60.0) / dVolta;
			ep.reiniciar();
			ep.somar(rast, (float) ((u - Math.floor(u)) * rast.duracao()), 1.0);
			for (Passada.Apoio apo : ap) {
				int[] cad = ep.cadeia(apo.encaixe());
				for (int k = 0; k <= cad.length; k++) {
					int o = k < cad.length ? cad[k] : ep.punho(apo.encaixe());
					ep.esq.rx[o] = ep.repouso[o][3];
					ep.esq.ry[o] = ep.repouso[o][4];
					ep.esq.rz[o] = ep.repouso[o][5];
				}
			}
			ep.esq.calcular();
			int raiz = ep.esq.indice("raiz");
			double[] rr = ep.esq.rotacao(raiz).clone();
			double[] pr = ep.esq.pivo(raiz).clone();
			for (Passada.Apoio apo : ap) {
				if (!apo.encaixe().equals("c_d")) {
					continue;
				}
				int[] cad = ep.cadeia(apo.encaixe());
				int punho = ep.punho(apo.encaixe());
				double comp = comprimento(ep.esq, cad, punho);
				double[] o = ep.esq.pivo(cad[0]);
				double[] ombro = Esqueleto.aplicar(Esqueleto.transposta(rr), new double[] {o[0] - pr[0], o[1] - pr[1], o[2] - pr[2]});
				double[] casa = new double[3];
				double sk = Passada.aoAlcance(Passada.casa(apo.encaixe(), true), ombro, comp, sEf, casa);
				double nk = Passada.noChaoDoApoio(p.noChao(), sEf, sk);
				Passada.alvo(u, apo.fase(), nk, sk, p.altura(), casa, a);
				double[] alvo = mais(pr, Esqueleto.aplicar(rr, new double[] {a[0], a[1], a[2]}));
				double[] polo = Esqueleto.aplicar(rr, Passada.polo(apo.encaixe(), casa));
				double[] l12 = partes(ep.esq, cad, punho);
				double longe = Esqueleto.dist(alvo, o);
				double erro = ep.esq.ik(cad, punho, alvo, polo, 1.0);
				double[][] n = ep.esq.normais(cad, punho);
				double[] w = ep.esq.pivo(punho);
				System.out.printf(Locale.ROOT, "[V3 rastro] q%2d u %.3f ombro (%.1f, %.1f, %.1f) casa (%.1f, %.1f, %.1f) alvo (%.1f, %.1f, %.1f) longe %.2f L1 %.2f L2 %.2f "
						+ "erro %.2f punho (%.1f, %.1f, %.1f) n1 (%.2f, %.2f, %.2f) n2 (%.2f, %.2f, %.2f)%n", q, u, ombro[0], ombro[1], ombro[2], casa[0], casa[1], casa[2],
						a[0], a[1], a[2], longe, l12[0], l12[1], erro, w[0], w[1], w[2], n[0][0], n[0][1], n[0][2], n[1][0], n[1][1], n[1][2]);
			}
		}
	}

	static double comprimento(Esqueleto q, int[] cad, int punho) {
		if (cad.length == 1) {
			return Esqueleto.dist(q.pivo(punho), q.pivo(cad[0]));
		}
		int m = (cad.length + 1) / 2;
		return Esqueleto.dist(q.pivo(cad[m]), q.pivo(cad[0])) + Esqueleto.dist(q.pivo(punho), q.pivo(cad[m]));
	}

	/** As duas partes do IK (a de cima e a de baixo), px. */
	static double[] partes(Esqueleto q, int[] cad, int punho) {
		if (cad.length == 1) {
			return new double[] {Esqueleto.dist(q.pivo(punho), q.pivo(cad[0])), 0.0};
		}
		int m = (cad.length + 1) / 2;
		return new double[] {Esqueleto.dist(q.pivo(cad[m]), q.pivo(cad[0])), Esqueleto.dist(q.pivo(punho), q.pivo(cad[m]))};
	}

	static double[] mais(double[] a, double[] b) {
		return new double[] {a[0] + b[0], a[1] + b[1], a[2] + b[2]};
	}
}
