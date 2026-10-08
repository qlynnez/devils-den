package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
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
 * dos dois lados, 0 px; a função dos trens (ObrasDoTrilho.topoDoLastro) é o que o modelo desenha; a rampa cabe no bloco; e
 * o greide linear não tem lombada curta (o "63, 64, 63" do dono), medido contra o greide de antes.
 */
class ViaContinuaTest {
	private static final long SAL = 11;
	private static final int LADO = 40000;

	private record Mundo(Povoados povoados, Greide greide, Ferrovias ferrovias, FerroviaNoChao noChao, PerfilDoTrilho perfil, int lado) {
	}

	/** Um mundo do PerfilDoTrilhoTest (a malha de 49 × 49 km, sem vulcões, o chão suave); 'linear' falso dá o greide de antes. */
	private static Mundo suave(long sal, boolean linear) {
		Povoados p = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> false);
		Greide g = new Greide(PerfilDoTrilhoTest::suave);
		Ferrovias f = new Ferrovias(p, (x, z) -> g.chaoEm(x, z), Ferrovias.SEM_VULCOES);
		PerfilDoTrilho perfil = new PerfilDoTrilho(g, p, f);
		perfil.linear = linear;
		return new Mundo(p, g, f, new FerroviaNoChao(p, g, new Desgaste(p), f::trilhosPerto, perfil), perfil, 49152);
	}

	/** O mundo do FerroviaNoMundoTest; 'linear' falso dá o greide de antes (só para a medida). */
	private static Mundo mundo(boolean linear) {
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
		perfil.linear = linear;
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
		Mundo m = mundo(true);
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
	 * O greide linear (o "63, 64, 63" do dono): na malha, nenhuma lombada (o trecho monótono entre duas viradas, no topo do
	 * lastro de borda a borda, em px inteiros) mais curta que PerfilDoTrilho.LOMBADA_MINIMA, a não ser presa entre duas
	 * passagens ou pontas; a subida máxima continua valendo. Medido também contra o greide de antes (o mesmo mundo, sem o fio
	 * esticado). Na malha do FerroviaNoMundoTest e em 3 mundos do PerfilDoTrilhoTest (49 × 49 km, o chão suave).
	 */
	@Test
	void oGreideLinearNaoTemLombadaCurta() {
		double[] menorAntes = {Double.POSITIVE_INFINITY};
		double[] menor = {Double.POSITIVE_INFINITY};
		int[] curtasAntes = new int[4];
		int[] curtas = new int[4];
		for (int k = 0; k < 4; k++) {
			double[] m0 = new double[1];
			double[] m1 = new double[1];
			int[] a = medirLombadas(k == 0 ? mundo(false) : suave(11 * k, false), m0, false);
			int[] b = medirLombadas(k == 0 ? mundo(true) : suave(11 * k, true), m1, true);
			for (int i = 0; i < 4; i++) {
				curtasAntes[i] += a[i];
				curtas[i] += b[i];
			}
			menorAntes[0] = Math.min(menorAntes[0], m0[0]);
			menor[0] = Math.min(menor[0], m1[0]);
		}
		System.out.printf(Locale.ROOT, "[medida] as lombadas (o topo do lastro de borda a borda, em px): antes %d curtas (< %.0f blocos; %d presas "
				+ "entre passagens), a mais curta %.0f blocos; agora %d curtas (%d presas), a mais curta solta %.0f blocos; %d trilhos, %d viradas%n",
				curtasAntes[0], PerfilDoTrilho.LOMBADA_MINIMA, curtasAntes[1], menorAntes[0], curtas[0], curtas[1], menor[0], curtas[2], curtas[3]);
		assertTrue(curtasAntes[0] - curtasAntes[1] > 0, "o greide de antes não tinha lombada curta: o teste não separa nada");
		assertEquals(0, curtas[0] - curtas[1], "lombada curta solta no greide linear");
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
