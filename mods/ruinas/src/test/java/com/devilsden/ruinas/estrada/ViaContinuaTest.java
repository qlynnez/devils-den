package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Caixa;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Peca;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Variante;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Zona;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Passagem;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Perfil;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Tipo;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Desenho.Dono;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A VIA CONTÍNUA na malha de verdade (o ajuste do dono de 07/10/2026, antes do M4A2): a malha do FerroviaNoMundoTest (os
 * povoados, as rodovias, a ferrovia com os vulcões, 40 × 40 km) num chão de mentira ondulado. Confere, dono a dono, em todo
 * trilho (as linhas, os ramais, as vias dos pátios com as chaves, as agulhas e os para-choques): o eixo de um acaba onde o
 * do seguinte começa e o topo do trilho e da laje do modelo (GeometriaDoTrilho, na linha e no nível do estado) é o mesmo
 * dos dois lados, 0 px; a função dos trens (ObrasDoTrilho.topoDoLastro) é o que o modelo desenha; a rampa cabe no bloco; o
 * greide linear não tem lombada curta (o "63, 64, 63" do dono), nem presa entre passagens, medido contra a passagem de nível
 * de antes; e na passagem de nível a rodovia vai até a cota do trilho, sem degrau (o ajuste do dono de 07/10/2026).
 */
class ViaContinuaTest {
	private static final long SAL = 11;
	private static final int LADO = 40000;

	private record Mundo(Povoados povoados, Greide greide, Ferrovias ferrovias, FerroviaNoChao noChao, PerfilDoTrilho perfil, int lado) {
	}

	/**
	 * Um mundo do PerfilDoTrilhoTest (a malha de 49 × 49 km, sem vulcões, o chão suave); 'trilhoManda' falso dá a passagem de
	 * nível de antes (o trilho preso no asfalto da rodovia: só para a medida).
	 */
	private static Mundo suave(long sal, boolean trilhoManda) {
		return malha(sal, PerfilDoTrilhoTest::suave, trilhoManda);
	}

	/**
	 * O chão ÁSPERO (a revisão de 08/10/2026): o suave mais um ondulado de ±7 e ±5 em 47 a 71 blocos (o da revisão, onde a
	 * via contínua ainda deixava uma lombada de 1 px perto de uma passagem de nível).
	 */
	static int aspero(int x, int z) {
		return 64 + (int) Math.round(12 * Math.sin(x / 530.0) + 8 * Math.sin(z / 410.0 + 2) + 4 * Math.sin((x - z) / 170.0) + 2 * Math.sin(x / 41.0)
				+ 7 * Math.sin(x / 63.0) * Math.cos(z / 71.0) + 5 * Math.sin((x + z) / 47.0));
	}

	/** A malha de 49 × 49 km do sal dado, sem vulcões, no chão dado. */
	private static Mundo malha(long sal, Greide.Chao chao, boolean trilhoManda) {
		Povoados p = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> false);
		Greide g = new Greide(chao);
		Ferrovias f = new Ferrovias(p, (x, z) -> g.chaoEm(x, z), Ferrovias.SEM_VULCOES);
		PerfilDoTrilho perfil = new PerfilDoTrilho(g, p, f);
		perfil.trilhoManda = trilhoManda;
		return new Mundo(p, g, f, new FerroviaNoChao(p, g, new Desgaste(p), f::trilhosPerto, perfil), perfil, 49152);
	}

	private static Mundo mundo() {
		return mundo(true);
	}

	/** O mundo do FerroviaNoMundoTest; 'trilhoManda' falso dá a passagem de nível de antes (só para a medida). */
	private static Mundo mundo(boolean trilhoManda) {
		Povoados p = new Povoados(Povoados.mistura(SAL ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(SAL, x, z));
		Greide g = new Greide(FerroviaNoMundoTest::chao);
		Ferrovias.Vulcoes vulcoes = (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(SAL, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
		Ferrovias f = new Ferrovias(p, (x, z) -> g.chaoEm(x, z), vulcoes);
		PerfilDoTrilho perfil = new PerfilDoTrilho(g, p, f);
		perfil.trilhoManda = trilhoManda;
		return new Mundo(p, g, f, new FerroviaNoChao(p, g, new Desgaste(p), f::trilhosPerto, perfil), perfil, LADO);
	}

	/** Os donos do trilho inteiro, na ordem das estações. */
	private static List<Dono> donos(Trilho t) {
		Trecho tr = t.trecho();
		double x0 = Double.MAX_VALUE, z0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, z1 = -Double.MAX_VALUE;
		for (int i = 0; i < tr.xs().length; i++) {
			x0 = Math.min(x0, tr.xs()[i]);
			z0 = Math.min(z0, tr.zs()[i]);
			x1 = Math.max(x1, tr.xs()[i]);
			z1 = Math.max(z1, tr.zs()[i]);
		}
		List<Dono> l = new ArrayList<>(Desenho.donos(t, (int) Math.floor(x0) - 2, (int) Math.floor(z0) - 2, (int) Math.ceil(x1) + 2, (int) Math.ceil(z1) + 2));
		l.sort((a, b) -> Double.compare(a.estacao(), b.estacao()));
		return l;
	}

	/** O modelo de um dono como o PlanoDaFerrovia o põe: a linha, as bordas na orientação da forma e as caixas. */
	private record Modelo(Dono dono, int forma, int linha, int[] bordas, List<Caixa> caixas, boolean coube) {
	}

	private static Modelo modelo(ObrasDoTrilho o, Dono d) {
		int forma = FormaDoDono.forma(d);
		int[] b = o.bordasDoDono(d, forma);
		int menor = Math.min(b[0], b[1]);
		int rampa = b[1] - b[0];
		boolean curva = !FormasDoTrilho.eReta(forma);
		boolean coube = Math.abs(rampa) <= GeometriaDoTrilho.rampaMaxima(curva);
		rampa = Math.max(-GeometriaDoTrilho.rampaMaxima(curva), Math.min(GeometriaDoTrilho.rampaMaxima(curva), rampa));
		return new Modelo(d, forma, GeometriaDoTrilho.linhaDoDono(menor), b,
				GeometriaDoTrilho.doDono(forma, GeometriaDoTrilho.nivelDoDono(menor), rampa, true, Variante.NORMAL), coube);
	}

	/** O topo da laje do modelo (px do mundo) no ponto (x, z) do mundo, ou NaN fora dela. */
	private static double laje(Modelo m, double x, double z) {
		double lx = 16 * (x - m.dono().x()), lz = 16 * (z - m.dono().z());
		for (Caixa c : m.caixas()) {
			if (c.peca() != Peca.LAJE) {
				continue;
			}
			double ao = (lx - c.cx()) * c.ux() + (lz - c.cz()) * c.uz(), lado = -(lx - c.cx()) * c.uz() + (lz - c.cz()) * c.ux();
			if (Math.abs(ao) <= c.comprimento() / 2 + 1e-3 && Math.abs(lado) <= c.largura() / 2 + 1e-3) {
				// a laje da curva fica ABAIXO_DA_LAJE_NA_CURVA abaixo do plano (a agulha): o plano é o que emenda
				return 16 * m.linha() + c.topoEm(lx, lz) + (FormasDoTrilho.eReta(m.forma()) ? 0 : GeometriaDoTrilho.ABAIXO_DA_LAJE_NA_CURVA);
			}
		}
		return Double.NaN;
	}

	/** A estação está na pista de uma passagem de NÍVEL (o dono ali é o embutido, não este modelo)? */
	private static boolean naPista(ObrasDoTrilho o, double s) {
		for (Zona z : o.zonas()) {
			if (z.tipo() == Tipo.NIVEL && !z.deTrilho()) {
				double sen = Math.max(1e-3, Math.sin(Math.toRadians(z.teta())));
				if (Math.abs(s - z.sTrilho()) * sen < Povoados.Via.RODOVIA.borda + 1.5) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Dono a dono, em todo trilho da malha: o eixo emenda (a ponta de um é a do seguinte), o trilho e a laje do modelo têm a
	 * mesma altura dos dois lados da emenda (0 px), a função dos trens é o topo da laje no eixo, e a rampa cabe no bloco.
	 */
	@Test
	void aViaDaMalhaNaoTemDegrau() {
		Mundo m = mundo();
		List<Trilho> trilhos = m.ferrovias().trilhosPerto(0, 0, LADO, LADO, 0);
		assertFalse(trilhos.isEmpty());
		int emendas = 0, trilhosNasEmendas = 0, divisas = 0, naoCoube = 0, paraChoques = 0, amostras = 0;
		int[] porPapel = new int[Papel.values().length];
		List<String> exemplos = new ArrayList<>();
		double pior = 0, piorFuncao = 0;
		for (Trilho t : trilhos) {
			ObrasDoTrilho o = m.noChao().obras(t);
			List<Dono> donos = donos(t);
			Modelo antes = null;
			for (Dono d : donos) {
				Modelo atual = modelo(o, d);
				// o dono na pista é o embutido (o piso da rodovia): no meio dela a rampa de cada lado muda de uma vez, e não conta
				boolean coube = atual.coube() || naPista(o, d.estacao());
				naoCoube += coube ? 0 : 1;
				if (!coube && exemplos.size() < 8) {
					Zona zn = o.zona(d.estacao());
					exemplos.add(t.papel() + " forma " + FormasDoTrilho.forma(atual.forma()).nome() + " em " + d.x() + "," + d.z() + " s=" + d.estacao()
							+ " bordas " + atual.bordas()[0] + "/" + atual.bordas()[1] + (zn == null ? "" : " zona " + zn.tipo() + " a " + (d.estacao() - zn.sTrilho())));
				}
				if (antes != null && !naPista(o, antes.dono().estacao()) && !naPista(o, d.estacao())) {
					// a emenda: a ponta do eixo de 'antes' que coincide com uma de 'atual'
					double[][] pa = GeometriaDoTrilho.pontasDoPasso(antes.forma()), pb = GeometriaDoTrilho.pontasDoPasso(atual.forma());
					double[] emenda = null;
					for (double[] a : pa) {
						for (double[] b : pb) {
							double ax = antes.dono().x() + a[0] / 16, az = antes.dono().z() + a[1] / 16;
							double bx = d.x() + b[0] / 16, bz = d.z() + b[1] / 16;
							if (Math.hypot(ax - bx, az - bz) < 1e-6) {
								emenda = new double[] {ax, az};
							}
						}
					}
					assertTrue(emenda != null, "o eixo não emenda entre " + antes.dono() + " e " + d);
					double la = laje(antes, emenda[0], emenda[1]), lb = laje(atual, emenda[0], emenda[1]);
					assertFalse(Double.isNaN(la) || Double.isNaN(lb), "a emenda fora da laje: " + d);
					pior = Math.max(pior, Math.abs(la - lb));
					assertEquals(la, lb, 1e-6, t.papel() + " " + t.semente() + ": a laje com degrau entre " + antes.dono() + " e " + d);
					// os trilhos: as pontas que coincidem no plano, na mesma altura
					for (Caixa ca : antes.caixas()) {
						if (ca.peca() != Peca.TRILHO) {
							continue;
						}
						for (double[] p : ca.pontas()) {
							double wx = 16 * antes.dono().x() + p[0], wz = 16 * antes.dono().z() + p[1];
							for (Caixa cb : atual.caixas()) {
								if (cb.peca() != Peca.TRILHO) {
									continue;
								}
								for (double[] q : cb.pontas()) {
									double vx = 16 * d.x() + q[0], vz = 16 * d.z() + q[1];
									if (Math.hypot(wx - vx, wz - vz) < 1e-6) {
										double ta = 16 * antes.linha() + ca.topoEm(p[0], p[1]), tb = 16 * atual.linha() + cb.topoEm(q[0], q[1]);
										pior = Math.max(pior, Math.abs(ta - tb));
										assertEquals(ta, tb, 1e-6, "o trilho com degrau entre " + antes.dono() + " e " + d);
										trilhosNasEmendas++;
									}
								}
							}
						}
					}
					divisas += antes.linha() != atual.linha() ? 1 : 0;
					emendas++;
					porPapel[t.papel().ordinal()]++;
				}
				// a função dos trens (o topo do lastro contínuo) é o topo da laje do modelo no eixo, dentro do passo
				if (!naPista(o, d.estacao())) {
					Desenho.Passo passo = Desenho.passo(t, d.estacao());
					for (double f = 0.1; f < 1; f += 0.2) {
						double s = passo.de() + f * (passo.ate() - passo.de());
						if (s < 0 || s > t.trecho().comprimento()) {
							continue;
						}
						double[] p = Povoados.pontoNaEstacao(t.trecho(), s);
						double l = laje(atual, p[0], p[1]);
						if (!Double.isNaN(l)) {
							double dif = Math.abs(l - o.topoDoLastro(s));
							piorFuncao = Math.max(piorFuncao, dif);
							amostras++;
						}
					}
				}
				antes = atual;
			}
			// o para-choque (o último dono da via do pátio e do ramal): plano, de 2 em 2 px, na altura da borda do dono de trás
			if (o.temParaChoque() && donos.size() > 1) {
				Modelo ultimo = modelo(o, donos.get(donos.size() - 1));
				int topo = GeometriaDoTrilho.CAMADA * Math.floorDiv(Math.min(ultimo.bordas()[0], ultimo.bordas()[1]), GeometriaDoTrilho.CAMADA);
				Modelo penultimo = modelo(o, donos.get(donos.size() - 2));
				Desenho.Passo pp = Desenho.passo(t, penultimo.dono().estacao());
				assertEquals(o.topoNaBorda(pp.ate()), topo, t.papel() + ": o para-choque fora da altura da via em " + ultimo.dono());
				assertEquals(ultimo.bordas()[0], ultimo.bordas()[1], t.papel() + ": o fim da via não é plano em " + ultimo.dono());
				paraChoques++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a via contínua na malha: %d emendas de dono a dono (linha %d, pátio %d, ramal %d), %d atravessando a "
				+ "divisa dos blocos, %d pontas de trilho, o maior degrau %.1e px; a função dos trens contra o modelo em %d pontos, %.1e px; %d "
				+ "para-choques na altura da via; %d donos com a rampa maior que o bloco guarda%n", emendas, porPapel[Papel.LINHA.ordinal()],
				porPapel[Papel.PATIO.ordinal()], porPapel[Papel.RAMAL.ordinal()], divisas, trilhosNasEmendas, pior, amostras, piorFuncao, paraChoques,
				naoCoube);
		assertTrue(emendas > 20_000 && divisas > 500 && paraChoques > 5, emendas + " " + divisas + " " + paraChoques);
		assertTrue(trilhosNasEmendas >= 2 * emendas - 10, "pontas de trilho: " + trilhosNasEmendas);
		assertTrue(piorFuncao < 1e-6, "a função dos trens longe do modelo: " + piorFuncao);
		assertEquals(0, naoCoube, "rampa maior que o bloco: " + exemplos);
	}

	/**
	 * O greide linear sem lombada (o "63, 64, 63" do dono): na malha, nenhuma lombada (o trecho monótono entre duas viradas, no
	 * topo do lastro de borda a borda, em px inteiros) mais curta que PerfilDoTrilho.LOMBADA_MINIMA, nem solta nem presa entre
	 * passagens (07/10/2026: a cota do trilho manda na passagem de nível, e a rodovia vai até ele); a subida máxima continua
	 * valendo. Medido contra a passagem de antes (o mesmo mundo, com o greide linear e o trilho preso no asfalto da rodovia: as
	 * 105 lombadas curtas, todas presas entre passagens, que a via contínua deixou; 107 com o corredor da revisão de 08/10/2026,
	 * que vale para as duas). Na malha do FerroviaNoMundoTest e nos 5
	 * mundos do PerfilDoTrilhoTest (49 × 49 km, o chão suave); a conta de antes da via contínua usava os 3 primeiros.
	 */
	@Test
	void oGreideLinearNaoTemLombadaCurta() {
		double[] menorAntes = {Double.POSITIVE_INFINITY};
		int[] curtasAntes = new int[4];
		int[] curtas = new int[4];
		int[] curtasAntesNos4 = new int[4];
		int[] curtasNos4 = new int[4];
		for (int k = 0; k < MUNDOS; k++) {
			double[] m0 = new double[1];
			double[] m1 = new double[1];
			int[] a = medirLombadas(k == 0 ? mundo(false) : suave(11 * k, false), m0, false);
			int[] b = medirLombadas(k == 0 ? mundo(true) : suave(11 * k, true), m1, true);
			for (int i = 0; i < 4; i++) {
				curtasAntes[i] += a[i];
				curtas[i] += b[i];
				curtasAntesNos4[i] += k < 4 ? a[i] : 0;
				curtasNos4[i] += k < 4 ? b[i] : 0;
			}
			menorAntes[0] = Math.min(menorAntes[0], m0[0]);
		}
		System.out.printf(Locale.ROOT, "[medida] as lombadas (o topo do lastro de borda a borda, em px), nos 4 mundos da via contínua: antes (o trilho "
				+ "preso no asfalto) %d curtas (< %.0f blocos; %d presas entre passagens), %d viradas; agora (a cota do trilho) %d curtas, %d viradas; "
				+ "nos %d mundos: antes %d curtas (%d presas; a mais curta solta %.0f blocos), %d viradas; agora %d curtas, %d viradas; %d trilhos%n",
				curtasAntesNos4[0], PerfilDoTrilho.LOMBADA_MINIMA, curtasAntesNos4[1], curtasAntesNos4[3], curtasNos4[0], curtasNos4[3], MUNDOS,
				curtasAntes[0], curtasAntes[1], menorAntes[0], curtasAntes[3], curtas[0], curtas[3], curtas[2]);
		assertTrue(curtasAntes[0] > 0, "a passagem de antes não tinha lombada curta: o teste não separa nada");
		assertEquals(0, curtas[0], "lombada curta no greide linear com a cota do trilho");
	}

	/** A malha do FerroviaNoMundoTest e os 5 mundos do PerfilDoTrilhoTest (os sais 11 a 55). */
	private static final int MUNDOS = 6;

	/**
	 * No chão ÁSPERO também (a revisão de 08/10/2026): 8 mundos de 49 × 49 km (os sais 1011 a 1088), nenhuma lombada curta. Ali
	 * a via contínua com a cota deixava 1, de 1 px em 53 blocos, logo depois do trecho plano de uma passagem de nível: o
	 * natural subia, e a borda de baixo do corredor do greide linear (o greide de cima menos FOLGA_DO_GREIDE) passava 0,08 bloco
	 * acima do trecho plano, e o fio subia até ela e voltava. Desde a revisão, perto de um trecho plano o corredor contém a
	 * altura dele (PerfilDoTrilho.linearizar).
	 */
	@Test
	void noChaoAsperoTambem() {
		int[] curtas = new int[4];
		double[] menor = new double[1];
		for (int k = 1; k <= 8; k++) {
			int[] a = medirLombadas(malha(11 * k + 1000, ViaContinuaTest::aspero, true), menor, true);
			for (int i = 0; i < 4; i++) {
				curtas[i] += a[i];
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as lombadas no chão áspero (8 mundos, %d trilhos): %d curtas (< %.0f blocos), %d viradas%n", curtas[2],
				curtas[0], PerfilDoTrilho.LOMBADA_MINIMA, curtas[3]);
		assertTrue(curtas[2] > 80, "só " + curtas[2] + " trilhos");
		assertEquals(0, curtas[0], "lombada curta no chão áspero");
	}

	/** {curtas, presas, trilhos, viradas}; menor[0]: a lombada solta mais curta (blocos). */
	private static int[] medirLombadas(Mundo m, double[] menor, boolean conferirSubida) {
		menor[0] = Double.POSITIVE_INFINITY;
		int curtas = 0, presas = 0, trilhos = 0, viradas = 0;
		for (Trilho t : m.ferrovias().trilhosPerto(0, 0, m.lado(), m.lado(), 0)) {
			if (t.papel() == Papel.PATIO) {
				continue;
			}
			ObrasDoTrilho o = m.noChao().obras(t);
			Perfil p = o.perfil();
			if (conferirSubida) {
				double sub = t.papel() == Papel.RAMAL ? Ferrovias.SUBIDA_RAMAL : Ferrovias.SUBIDA_LINHA;
				for (double s = 0; s + 1 <= t.trecho().comprimento(); s += 1) {
					assertTrue(Math.abs(p.altura(s + 1) - p.altura(s)) <= sub + 1e-9, "a subida passa do limite em " + s);
				}
			}
			// as bordas dos passos, em px inteiros, na ordem do trilho
			List<Double> ss = new ArrayList<>();
			List<Double> hs = new ArrayList<>();
			double s = 0;
			while (s <= t.trecho().comprimento()) {
				Desenho.Passo passo = Desenho.passo(t, s + 1e-6);
				ss.add(passo.ate());
				hs.add((double) o.topoNaBorda(passo.ate()));
				s = passo.ate();
			}
			double[] sa = new double[ss.size()], ha = new double[ss.size()];
			for (int i = 0; i < sa.length; i++) {
				sa[i] = ss.get(i);
				ha[i] = hs.get(i);
			}
			List<Double> v = FioEsticado.viradas(sa, ha, 0.5);
			viradas += v.size();
			for (int i = 0; i + 1 < v.size(); i++) {
				double l = v.get(i + 1) - v.get(i);
				if (l >= PerfilDoTrilho.LOMBADA_MINIMA) {
					continue;
				}
				curtas++;
				if (presa(o, t, v.get(i)) && presa(o, t, v.get(i + 1))) {
					presas++;
				} else {
					menor[0] = Math.min(menor[0], l);
				}
			}
			trilhos++;
		}
		return new int[] {curtas, presas, trilhos, viradas};
	}

	/**
	 * A passagem de nível com a cota do trilho, na malha (o ajuste do dono de 07/10/2026, "a cota do trilho manda"): em toda
	 * passagem de NÍVEL a cota é inteira, o trilho fica plano nela (cota − EMBUTIDO) no trecho plano dele, a rodovia fica plana
	 * no greide da cota (o topo do asfalto na cota, sem laje) no dela, e em volta (a rampa e mais 16) nenhum degrau de mais de
	 * meio bloco no topo do asfalto nem subida de mais de 1 em 3; a rampa do ObrasDoTrilho (a de antes, até a pista) não sobra;
	 * e no POR_CIMA e no POR_BAIXO o vão continua contra a rodovia final (a rampa de outra passagem perto não o aperta). Na
	 * malha do FerroviaNoMundoTest e nos 5 mundos do PerfilDoTrilhoTest. ⚠ Nesses mundos não há POR_CIMA nem POR_BAIXO (a
	 * medida diz quantos vãos conferiu): o vão perto da cota de outro trilho tem o cenário montado no
	 * PerfilDoTrilhoTest.doisTrilhosNaMesmaRodoviaPerto (a revisão de 08/10/2026).
	 */
	@Test
	void aRodoviaVaiAteOTrilhoNaPassagem() {
		int[] tipos = new int[Tipo.values().length];
		int niveis = 0, naoPlanos = 0, naoAlcancadas = 0, degraus = 0, apertadas = 0, vaos = 0, rampas = 0;
		double maiorSubida = 0, maiorAjuste = 0, maiorRampa = 0, somaAjuste = 0;
		List<String> exemplos = new ArrayList<>();
		for (int k = 0; k < MUNDOS; k++) {
			Mundo m = k == 0 ? mundo() : suave(11 * k, true);
			Greide g = m.greide();
			for (Trilho t : m.ferrovias().trilhosPerto(0, 0, m.lado(), m.lado(), 0)) {
				if (t.papel() == Papel.PATIO) {
					continue;
				}
				ObrasDoTrilho o = m.noChao().obras(t);
				Perfil p = o.perfil();
				double l = t.trecho().comprimento();
				for (Passagem pa : p.passagens()) {
					tipos[pa.tipo().ordinal()]++;
					PerfilDoTrilho.Cruzamento c = pa.cruzamento();
					if (c.trilho()) {
						continue;
					}
					Trecho r = c.outro();
					double borda = r.via().borda;
					if (pa.tipo() == Tipo.NIVEL) {
						niveis++;
						double cota = pa.asfalto();
						assertEquals(Math.rint(cota), cota, 0, "a cota não é inteira");
						double zt = PerfilDoTrilho.planoNoTrilho(c.teta(), borda);
						boolean plano = true;
						for (double s = Math.max(0, c.sTrilho() - zt); s <= Math.min(l, c.sTrilho() + zt); s += 0.5) {
							plano &= Math.abs(p.altura(s) - PerfilDoTrilho.lastroNaCota(cota)) <= 1e-9;
						}
						naoPlanos += plano ? 0 : 1;
						double zr = PerfilDoTrilho.planoNaRodovia(c.teta(), borda);
						boolean alcancou = true;
						for (double s = c.sOutro() - zr; s <= c.sOutro() + zr; s += 0.5) {
							alcancou &= Math.abs(g.altura(r, s) - PerfilDoTrilho.greideNaCota(cota)) <= 1e-9;
						}
						if (!alcancou) {
							naoAlcancadas++;
							if (exemplos.size() < 6) {
								exemplos.add(t.papel() + " " + t.semente() + " em s=" + c.sTrilho() + ": a cota " + cota + ", a rodovia " + g.altura(r, c.sOutro()));
							}
						}
						// a rodovia em volta da passagem: o degrau no topo do asfalto, a subida e quanto ela saiu do greide base
						double ate = zr + Greide.ALCANCE_DA_RAMPA + 16;
						double ajuste = 0;
						for (double s = Math.max(0, c.sOutro() - ate); s + 1 <= Math.min(r.comprimento(), c.sOutro() + ate); s += 1) {
							double a0 = g.altura(r, s);
							double a1 = g.altura(r, s + 1);
							maiorSubida = Math.max(maiorSubida, Math.abs(a1 - a0));
							degraus += Math.abs(PerfilDoTrilho.degrau(a1) - PerfilDoTrilho.degrau(a0)) > 0.5 ? 1 : 0;
							ajuste = Math.max(ajuste, Math.abs(a0 - g.alturaBase(r, s)));
						}
						maiorAjuste = Math.max(maiorAjuste, ajuste);
						somaAjuste += ajuste;
					} else if (pa.tipo() == Tipo.POR_CIMA || pa.tipo() == Tipo.POR_BAIXO) {
						vaos++;
						double largura = PerfilDoTrilho.larguraNaRodovia(c.teta(), borda);
						double maximo = Double.NEGATIVE_INFINITY;
						double minimo = Double.POSITIVE_INFINITY;
						for (double u = -largura; u <= largura + 1e-9; u += 0.25) {
							double a = g.altura(r, Math.max(0, Math.min(r.comprimento(), c.sOutro() + u)));
							maximo = Math.max(maximo, PerfilDoTrilho.degrau(a));
							minimo = Math.min(minimo, a);
						}
						for (double s = Math.max(0, c.sTrilho() - pa.zona()); s <= Math.min(l, c.sTrilho() + pa.zona()); s += 0.5) {
							double h = p.altura(s);
							boolean vao = pa.tipo() == Tipo.POR_CIMA ? h >= maximo + PerfilDoTrilho.VAO_POR_CIMA - 1e-9
									: h <= Math.floor(minimo) - PerfilDoTrilho.VAO_POR_BAIXO + 1e-9;
							if (!vao) {
								apertadas++;
								break;
							}
						}
					}
				}
				// a rampa do ObrasDoTrilho (a de antes, do lastro até a pista): com a cota, a diferença some
				for (Zona z : o.zonas()) {
					if (z.tipo() == Tipo.NIVEL && !z.deTrilho()) {
						double d = Math.max(Math.abs(z.difAntes() - ObrasDoTrilho.EMBUTIDO), Math.abs(z.difDepois() - ObrasDoTrilho.EMBUTIDO));
						maiorRampa = Math.max(maiorRampa, d);
						rampas += d > 1e-6 ? 1 : 0;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a rodovia vai até o trilho: %d passagens (NIVEL %d, POR_CIMA %d, POR_BAIXO %d, CORTADA %d); de %d de "
				+ "NÍVEL, %d sem a rodovia na cota, %d com o trilho fora do plano, %d com a rampa de antes (a maior %.1e blocos); em volta, %d degraus "
				+ "no asfalto, a maior subida %.3f por bloco (o limite, %.3f), o ajuste da rodovia em média %.2f e no máximo %.2f blocos; de %d vãos "
				+ "por cima ou por baixo conferidos contra a rodovia final, %d apertados%n", Arrays.stream(tipos).sum(), tipos[0], tipos[1], tipos[2],
				tipos[3], niveis, naoAlcancadas, naoPlanos, rampas, maiorRampa, degraus, maiorSubida, Greide.INCLINACAO_MAXIMA,
				niveis == 0 ? 0 : somaAjuste / niveis, maiorAjuste, vaos, apertadas);
		assertTrue(niveis > 50, "só " + niveis + " passagens de nível");
		assertEquals(0, naoAlcancadas, "a rodovia não chegou na cota: " + exemplos);
		assertEquals(0, naoPlanos, "o trilho fora do plano da cota");
		assertEquals(0, degraus, "degrau no asfalto perto da passagem");
		assertTrue(maiorSubida <= Greide.INCLINACAO_MAXIMA + 1e-9, "a rodovia sobe " + maiorSubida + " por bloco");
		assertEquals(0, apertadas, "o vão apertado pela rampa de outra passagem");
		assertEquals(0, rampas, "a rampa de antes sobrou");
	}

	/** A virada fica presa numa restrição dura (a passagem de nível, por cima ou por baixo, as pontas planas)? */
	private static boolean presa(ObrasDoTrilho o, Trilho t, double s) {
		double perto = 2 * PerfilDoTrilho.FOLGA_DO_GREIDE / Ferrovias.SUBIDA_RAMAL;
		if (s < Ferrovias.PONTA_PLANA + perto || s > t.trecho().comprimento() - Math.max(Ferrovias.PONTA_PLANA, t.papel() == Papel.RAMAL
				? Ferrovias.PLATAFORMA : 0) - perto) {
			return true;
		}
		for (Passagem pa : o.perfil().passagens()) {
			if (pa.tipo() != Tipo.CORTADA && Math.abs(s - pa.cruzamento().sTrilho()) <= pa.zona() + perto) {
				return true;
			}
		}
		for (double[] pa : o.perfil().paradas()) {
			if (Math.abs(s - pa[0]) <= 200 + perto) {
				return true;
			}
		}
		return false;
	}
}
