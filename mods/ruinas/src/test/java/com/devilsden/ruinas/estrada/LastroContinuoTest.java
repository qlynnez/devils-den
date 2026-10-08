package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Caixa;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Peca;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Variante;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Arrancado;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Zona;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Tipo;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Coluna;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Cruza;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Estado;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Plano;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Rodovia;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Desenho.Dono;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * O LASTRO CONTÍNUO no trecho sem os trilhos (08/10/2026; o pedido do dono de 07/10/2026: "É essencial que a transição entre
 * blocos em níveis diferentes seja fluida"). Nas fotos finais da via contínua (aj_divisa_ao_longo.png, aj_rampa.png e
 * aj_divisa.png, o mundo teste_m4m perto de x −3512, z −8150, y 62), onde a via ficou só com o lastro (o pedaço arrancado sem
 * os dormentes, a curva arrancada, o lastro antes da passagem cortada) o plano não punha o dono, e a coluna ficava com o
 * lastro em camadas de 2 em 2 px: o degrau e a divisa escura a cada borda de camada, ao lado da via lisa. Agora o dono fica,
 * só com a laje (Trilho.Estado.SO_LASTRO na reta, o dormente nenhum na curva), no mesmo plano da via contínua.
 *
 * O teste anda dono a dono por todo trecho que fica sem os trilhos (cada pedaço arrancado e cada zona cortada, com as pontas
 * inteiras em volta) e mede, na emenda de cada dois donos vizinhos, o topo do lastro que se vê dos dois lados: o plano da laje
 * do dono que a coluna desenha, ou o topo das camadas da coluna sem dono. Agora, 0 px em toda emenda; o plano de antes (o
 * mesmo plano com o só o lastro sem o dono, PlanoDaFerrovia.doChunk com 'lastroContinuo' falso, só para a medida) tem os
 * degraus: o teste separa os dois. Na malha do FerroviaNoMundoTest (40 × 40 km, os pedaços arrancados na reta, na diagonal e
 * na curva) e num cenário montado da passagem cortada numa rampa (a malha medida não tem nenhuma). Os trilhos soltos na berma
 * e o só os dormentes ficam como estavam. Na passagem cortada, a BEIRA da rodovia (⛑ 08/10/2026, a revisão: o dono cuja laje
 * passaria por cima da faixa ou do talude da rodovia) fica com as camadas: o teste confere a pegada da laje de todo dono que
 * desenha contra as colunas da rodovia, e mede à parte o degrau que sobra na beira.
 */
class LastroContinuoTest {
	private static final long SAL = 11;
	private static final int LADO = 40000;

	record Mundo(Povoados povoados, Greide greide, FerroviaNoChao noChao, Ferrovias ferrovias) {
	}

	/** A malha do FerroviaNoMundoTest (os povoados, as rodovias e a ferrovia com os vulcões, no chão de mentira ondulado). */
	static Mundo malha() {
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
		return new Mundo(p, g, new FerroviaNoChao(p, g, new Desgaste(p), f::trilhosPerto, perfil), f);
	}

	/** Os planos dos chunks, pedidos uma vez (com e sem o lastro contínuo): as colunas pela posição, e os planos inteiros. */
	private static final class Planos {
		private final FerroviaNoChao f;
		private final ColunasDaRodovia rodovias;
		private final boolean lastroContinuo;
		private final Map<Long, Map<Long, Coluna>> colunas = new HashMap<>();
		private final Map<Long, Plano> planos = new HashMap<>();

		Planos(FerroviaNoChao f, ColunasDaRodovia rodovias, boolean lastroContinuo) {
			this.f = f;
			this.rodovias = rodovias;
			this.lastroContinuo = lastroContinuo;
		}

		Plano plano(int cx, int cz) {
			return this.planos.computeIfAbsent(Desenho.chave(cx, cz),
					k -> PlanoDaFerrovia.doChunk(this.f, cx * 16, cz * 16, this.rodovias.doChunk(cx * 16, cz * 16), this.lastroContinuo));
		}

		Coluna em(int x, int z) {
			int cx = Math.floorDiv(x, 16), cz = Math.floorDiv(z, 16);
			Map<Long, Coluna> m = this.colunas.computeIfAbsent(Desenho.chave(cx, cz), k -> {
				Map<Long, Coluna> n = new HashMap<>();
				for (Coluna c : this.plano(cx, cz).colunas()) {
					n.put(Desenho.chave(c.x(), c.z()), c);
				}
				return n;
			});
			return m.get(Desenho.chave(x, z));
		}
	}

	/** As colunas das rodovias de um chunk (a conta do PlanoDaFerrovia.rodovias). */
	private interface ColunasDaRodovia {
		Rodovia[] doChunk(int x0, int z0);
	}

	/** O que se mediu num jeito (com ou sem o lastro contínuo). */
	private static final class Medida {
		int emendas, noLastro, naCurva, naDivisa, naCortada, degraus, cortadasDeTrilho, soLastro, soDormentes, naBeira, degrausNaBeira;
		double maior, maiorNaBeira;
		final List<String> exemplos = new ArrayList<>();
	}

	/** As pegadas da laje por forma (a conta do teste, à parte da do plano: pegada). */
	private static final Map<Integer, Set<Long>> PEGADAS = new HashMap<>();

	/**
	 * As colunas (dx, dz a partir do dono, pela Desenho.chave) que a laje do dono da forma cobre vista de cima: pontos de 0,5
	 * em 0,5 px dentro de cada caixa da LAJE (a 0,001 px das bordas), entre os 4 cantos dela já levados para a meia-esquadria
	 * da dobra (GeometriaDoTrilho.deformar). A laje do só o lastro é a do dono inteiro, e não muda com o nível nem a rampa.
	 */
	private static Set<Long> pegada(int forma) {
		return PEGADAS.computeIfAbsent(forma, f -> {
			Set<Long> s = new HashSet<>();
			for (Caixa k : GeometriaDoTrilho.soOLastro(f, 8, 0)) {
				if (k.peca() != Peca.LAJE) {
					continue;
				}
				double[][] c = k.cantos();
				for (int i = 0; i < 4; i++) {
					double[] d = GeometriaDoTrilho.deformar(k, c[i][0], 0, c[i][1]);
					c[i] = new double[] {d[0], d[2]};
				}
				int nu = (int) Math.ceil(k.comprimento() / 0.5), nv = (int) Math.ceil(k.largura() / 0.5);
				double eu = 0.001 / k.comprimento(), ev = 0.001 / k.largura();
				for (int i = 0; i <= nu; i++) {
					double u = eu + i * (1 - 2 * eu) / nu;
					for (int j = 0; j <= nv; j++) {
						double v = ev + j * (1 - 2 * ev) / nv;
						// os cantos: trás-direita, frente-direita, frente-esquerda, trás-esquerda (u ao longo, v de través)
						double px = (1 - u) * (1 - v) * c[0][0] + u * (1 - v) * c[1][0] + u * v * c[2][0] + (1 - u) * v * c[3][0];
						double pz = (1 - u) * (1 - v) * c[0][1] + u * (1 - v) * c[1][1] + u * v * c[2][1] + (1 - u) * v * c[3][1];
						s.add(Desenho.chave((int) Math.floor(px / 16), (int) Math.floor(pz / 16)));
					}
				}
			}
			return s;
		});
	}

	/** As colunas das rodovias, pedidas uma vez por chunk. */
	private static final class Rodovias {
		private final ColunasDaRodovia rs;
		private final Map<Long, Rodovia[]> porChunk = new HashMap<>();

		Rodovias(ColunasDaRodovia rs) {
			this.rs = rs;
		}

		/** A coluna (x, z) fica na faixa ou no talude de uma rodovia (|lado| < borda + Estrada.TALUDE: onde a cortada não põe nada)? */
		boolean naRodovia(int x, int z) {
			int cx = Math.floorDiv(x, 16), cz = Math.floorDiv(z, 16);
			Rodovia[] r = this.porChunk.computeIfAbsent(Desenho.chave(cx, cz), k -> this.rs.doChunk(cx * 16, cz * 16));
			Rodovia c = r == null ? null : r[(z - cz * 16) * 16 + (x - cx * 16)];
			return c != null && Math.abs(c.lado()) < c.borda() + Estrada.TALUDE;
		}

		/** Quantas colunas da faixa ou do talude de uma rodovia ficam debaixo da laje do dono da forma em (x, z) (e as põe em 'sob'). */
		int sobADaLaje(int forma, int x, int z, Set<Long> sob) {
			int n = 0;
			for (long k : pegada(forma)) {
				// a Desenho.chave: x nos 32 bits de cima, z nos de baixo
				int cx = x + (int) (k >> 32), cz = z + (int) k;
				if (this.naRodovia(cx, cz)) {
					n++;
					sob.add(Desenho.chave(cx, cz));
				}
			}
			return n;
		}
	}

	/**
	 * O dono do só o lastro na BEIRA da rodovia, na passagem cortada por ela: a laje dele cobriria a faixa ou o talude de uma
	 * rodovia (ali, as camadas: PlanoDaFerrovia.lajeNaRodovia). A conta do teste: a pegada da laje, à parte da do plano.
	 */
	private interface Beira {
		boolean de(ObrasDoTrilho o, Dono d);
	}

	private static Beira beira(Rodovias rodovias) {
		return (o, d) -> estado(o, d) == Estado.SO_LASTRO && naCortadaDaRodovia(o, d.estacao())
				&& rodovias.sobADaLaje(FormaDoDono.forma(d), d.x(), d.z(), new HashSet<>()) > 0;
	}

	/** A estação fica no só o lastro de uma passagem cortada pela rodovia (a zona e até CORTADA_SO_LASTRO além dela)? */
	private static boolean naCortadaDaRodovia(ObrasDoTrilho o, double s) {
		for (Zona z : o.zonas()) {
			if (z.tipo() == Tipo.CORTADA && !z.deTrilho() && Math.abs(s - z.sTrilho()) - z.zona() <= PlanoDaFerrovia.CORTADA_SO_LASTRO) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O topo do lastro que se vê (px do mundo) na coluna c, no ponto (x, z) do mundo: o plano da laje do dono que a coluna
	 * desenha (o que o cliente monta pelo estado: com os dormentes, o dono; sem, só a laje; na curva, o plano que emenda, sem os
	 * 0,2 px que a laje dela desce na agulha), ou o topo das camadas, plano, na coluna sem dono. NaN fora da laje.
	 */
	private static double topoVisto(Coluna c, double x, double z) {
		if (!c.desenha()) {
			// as camadas (plano), ou o lastro inclinado da beira (desde 08/10/2026: o ponto levado para dentro da coluna)
			return c.topoEm(Math.max(c.x(), Math.min(c.x() + 1, x)), Math.max(c.z(), Math.min(c.z() + 1, z)));
		}
		List<Caixa> caixas = c.estado() == Estado.SO_LASTRO ? GeometriaDoTrilho.soOLastro(c.forma(), c.nivel(), c.rampa())
				: GeometriaDoTrilho.doDono(c.forma(), c.nivel(), c.rampa(), c.estado() == Estado.INTEIRA, Variante.NORMAL);
		double lx = 16 * (x - c.x()), lz = 16 * (z - c.z());
		for (Caixa k : caixas) {
			if (k.peca() != Peca.LAJE) {
				continue;
			}
			double ao = (lx - k.cx()) * k.ux() + (lz - k.cz()) * k.uz(), lado = -(lx - k.cx()) * k.uz() + (lz - k.cz()) * k.ux();
			if (Math.abs(ao) <= k.comprimento() / 2 + 1e-3 && Math.abs(lado) <= k.largura() / 2 + 1e-3) {
				return 16 * c.y() + k.topoEm(lx, lz) + (FormasDoTrilho.eReta(c.forma()) ? 0 : GeometriaDoTrilho.ABAIXO_DA_LAJE_NA_CURVA);
			}
		}
		return Double.NaN;
	}

	/** A emenda (x, z do mundo) entre os passos de dois donos vizinhos: a ponta do eixo de um que é a do outro; null se não emendam. */
	private static double[] emenda(Dono a, Dono b) {
		for (double[] pa : GeometriaDoTrilho.pontasDoPasso(FormaDoDono.forma(a))) {
			for (double[] pb : GeometriaDoTrilho.pontasDoPasso(FormaDoDono.forma(b))) {
				double ax = a.x() + pa[0] / 16, az = a.z() + pa[1] / 16;
				double bx = b.x() + pb[0] / 16, bz = b.z() + pb[1] / 16;
				if (Math.hypot(ax - bx, az - bz) < 1e-6) {
					return new double[] {ax, az};
				}
			}
		}
		return null;
	}

	/** O estado da via que o plano dá ao dono da estação s (a curva sem os trilhos fica só com o lastro). */
	private static Estado estado(ObrasDoTrilho o, Dono d) {
		Estado e = PlanoDaFerrovia.estadoDaVia(o, d.estacao());
		return e == Estado.SO_DORMENTES && !FormasDoTrilho.eReta(FormaDoDono.forma(d)) ? Estado.SO_LASTRO : e;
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

	/** Os trechos do trilho que ficam sem os trilhos (cada pedaço arrancado e cada zona cortada), com as pontas inteiras em volta: {s0, s1}. */
	private static List<double[]> trechosSemOsTrilhos(ObrasDoTrilho o) {
		List<double[]> l = new ArrayList<>();
		for (Arrancado a : o.arrancados()) {
			if (o.arrancado((a.s0() + a.s1()) / 2) != null) {
				l.add(new double[] {a.s0() - 4, a.s1() + 4});
			}
		}
		for (Zona z : o.zonas()) {
			if (z.tipo() == Tipo.CORTADA) {
				double alem = z.zona() + PlanoDaFerrovia.CORTADA_DORMENTES + 4;
				l.add(new double[] {z.sTrilho() - alem, z.sTrilho() + alem});
			}
		}
		return l;
	}

	/**
	 * Mede o trilho t num jeito: dono a dono nos trechos sem os trilhos, o degrau do topo do lastro que se vê na emenda. 'vistas'
	 * guarda as emendas já medidas (os trechos se sobrepõem). A emenda com um dono da beira da rodovia ('beira': a laje dele
	 * cobriria o talude dela, e ali ficam as camadas) é contada à parte, com o degrau de antes.
	 */
	private static void medir(Trilho t, ObrasDoTrilho o, List<Dono> donos, Planos planos, Medida m, Set<String> vistas, Beira beira) {
		for (double[] tr : trechosSemOsTrilhos(o)) {
			boolean cortada = false;
			for (Zona z : o.zonas()) {
				cortada |= z.tipo() == Tipo.CORTADA && Math.abs(z.sTrilho() - (tr[0] + tr[1]) / 2) < 1e-6;
			}
			for (int i = 1; i < donos.size(); i++) {
				Dono a = donos.get(i - 1), b = donos.get(i);
				if (b.estacao() < tr[0] || a.estacao() > tr[1] || !vistas.add(t.semente() + " " + a.x() + " " + a.z() + " " + b.x() + " " + b.z())) {
					continue;
				}
				Coluna ca = planos.em(a.x(), a.z()), cb = planos.em(b.x(), b.z());
				if (ca == null || cb == null || ca.trilho() != t.semente() || cb.trilho() != t.semente()) {
					continue; // a faixa e o talude da rodovia na passagem cortada (nada ali), ou a coluna de outro trilho
				}
				if (ca.cruza() == Cruza.PISTA || cb.cruza() == Cruza.PISTA || ca.estado() == Estado.PARA_CHOQUE || cb.estado() == Estado.PARA_CHOQUE
						|| ca.tem(PlanoDaFerrovia.CAIDO | PlanoDaFerrovia.PARTIDO) || cb.tem(PlanoDaFerrovia.CAIDO | PlanoDaFerrovia.PARTIDO)) {
					continue;
				}
				if (PlanoDaFerrovia.naCortadaDeTrilho(o, a.estacao()) || PlanoDaFerrovia.naCortadaDeTrilho(o, b.estacao())) {
					m.cortadasDeTrilho++;
					continue; // o cruzamento com outro trilho fica sem o dono (a exceção; nenhum na malha medida)
				}
				double[] e = emenda(a, b);
				assertTrue(e != null, "os donos " + a + " e " + b + " não emendam");
				double ta = topoVisto(ca, e[0], e[1]), tb = topoVisto(cb, e[0], e[1]);
				assertFalse(Double.isNaN(ta) || Double.isNaN(tb), "a emenda fora da laje entre " + a + " e " + b);
				double d = Math.abs(ta - tb);
				Estado ea = estado(o, a), eb = estado(o, b);
				boolean lastro = ea == Estado.SO_LASTRO || eb == Estado.SO_LASTRO;
				m.emendas++;
				m.noLastro += lastro ? 1 : 0;
				m.naCurva += lastro && (!FormasDoTrilho.eReta(FormaDoDono.forma(a)) || !FormasDoTrilho.eReta(FormaDoDono.forma(b))) ? 1 : 0;
				m.naDivisa += lastro && ca.y() != cb.y() ? 1 : 0;
				m.naCortada += lastro && cortada ? 1 : 0;
				if (beira.de(o, a) || beira.de(o, b)) {
					m.naBeira++;
					m.degrausNaBeira += d > 1e-6 ? 1 : 0;
					m.maiorNaBeira = Math.max(m.maiorNaBeira, d);
					continue;
				}
				m.maior = Math.max(m.maior, d);
				if (d > 1e-6) {
					m.degraus++;
					if (m.exemplos.size() < 5) {
						m.exemplos.add(String.format(Locale.ROOT, "%s s=%.1f (%s, %s): %.2f px", t.papel(), b.estacao(), ea, eb, d));
					}
				}
			}
		}
	}

	/** Conta os donos de cada estado no plano (o só o lastro com o dono, o só os dormentes como estava). */
	private static void contar(Planos planos, Medida m) {
		for (Plano p : planos.planos.values()) {
			for (Coluna c : p.colunas()) {
				m.soLastro += c.dono() && c.estado() == Estado.SO_LASTRO ? 1 : 0;
				m.soDormentes += c.dono() && c.estado() == Estado.SO_DORMENTES ? 1 : 0;
			}
		}
	}

	/**
	 * Na malha: em toda emenda de dono a dono dos trechos sem os trilhos (os pedaços arrancados na reta, na diagonal e na curva,
	 * e as zonas cortadas, se houver), o topo do lastro que se vê é o mesmo dos dois lados (0 px), também na divisa dos blocos;
	 * o plano de antes tinha os degraus de 1 a 3 px (as camadas de 2 em 2 px, e o degrau da laje do dono inteiro para elas). Os
	 * trilhos soltos e o só os dormentes ficam iguais.
	 */
	@Test
	void naMalhaOLastroSemOsTrilhosNaoTemDegrau() {
		Mundo w = malha();
		ColunasDaRodovia rods = (x0, z0) -> PlanoDaFerrovia.rodovias(w.povoados(), w.greide(), x0, z0);
		Planos agora = new Planos(w.noChao(), rods, true), antes = new Planos(w.noChao(), rods, false);
		Medida mAgora = new Medida(), mAntes = new Medida();
		Set<String> vistasAgora = new HashSet<>(), vistasAntes = new HashSet<>();
		Beira beira = beira(new Rodovias(rods));
		int trilhos = 0, pedacos = 0, cortadas = 0;
		for (Trilho t : w.ferrovias().trilhosPerto(0, 0, LADO, LADO, 0)) {
			ObrasDoTrilho o = w.noChao().obras(t);
			List<double[]> trechos = trechosSemOsTrilhos(o);
			if (trechos.isEmpty()) {
				continue;
			}
			for (Zona z : o.zonas()) {
				cortadas += z.tipo() == Tipo.CORTADA ? 1 : 0;
			}
			pedacos += trechos.size();
			trilhos++;
			List<Dono> donos = donos(t);
			medir(t, o, donos, agora, mAgora, vistasAgora, beira);
			medir(t, o, donos, antes, mAntes, vistasAntes, beira);
		}
		contar(agora, mAgora);
		contar(antes, mAntes);
		int soltos = 0;
		for (Map.Entry<Long, Plano> e : agora.planos.entrySet()) {
			Plano velho = antes.planos.get(e.getKey());
			assertEquals(velho.soltos(), e.getValue().soltos(), "os trilhos soltos mudaram");
			soltos += e.getValue().soltos().size();
		}
		System.out.printf(Locale.ROOT, "[medida] o lastro sem os trilhos na malha: %d trilhos, %d trechos (%d zonas cortadas); %d emendas de dono a dono, %d "
				+ "tocando o só o lastro (%d na curva, %d na divisa dos blocos, %d na cortada, %d na beira da rodovia); agora %d degraus, o maior %.1e px (%d "
				+ "donos só com o lastro, %d só com os dormentes, %d trilhos soltos iguais); antes %d degraus, o maior %.2f px (%d donos só com o lastro; %s)%n",
				trilhos, pedacos, cortadas, mAgora.emendas, mAgora.noLastro, mAgora.naCurva, mAgora.naDivisa, mAgora.naCortada, mAgora.naBeira, mAgora.degraus,
				mAgora.maior, mAgora.soLastro, mAgora.soDormentes, soltos, mAntes.degraus, mAntes.maior, mAntes.soLastro, mAntes.exemplos);
		assertTrue(mAgora.noLastro > 500 && mAgora.naCurva > 50 && mAgora.naDivisa > 5, mAgora.noLastro + " " + mAgora.naCurva + " " + mAgora.naDivisa);
		assertEquals(0, mAgora.degraus, "degrau no lastro sem os trilhos: " + mAgora.exemplos);
		assertEquals(0, mAgora.cortadasDeTrilho, "a malha agora tem cruzamento de trilho com trilho: medir a exceção");
		// o teste separa: o plano de antes tinha os degraus, e o só o lastro sem o dono
		assertTrue(mAntes.degraus > 100 && mAntes.maior >= 2, "o plano de antes não tinha degrau: o teste não separa nada");
		assertEquals(0, mAntes.soLastro);
		assertTrue(mAgora.soLastro > 500 && mAgora.soDormentes > 500, mAgora.soLastro + " " + mAgora.soDormentes);
		assertEquals(mAntes.soDormentes, mAgora.soDormentes, "o só os dormentes mudou");
		assertEquals(mAntes.emendas, mAgora.emendas);
	}

	/**
	 * A passagem cortada numa rampa (um cenário montado: a malha medida não tem nenhuma): a rodovia cruza o trilho a 8°, 12°,
	 * 16°, 20° e 24° (a CORTADA quase só aparece abaixo dos 25° do NÍVEL), e o chão sobe 1 bloco a cada 40 ao longo do trilho.
	 * - Nada na faixa nem no talude da rodovia: nenhuma coluna do plano e nenhuma coluna debaixo da LAJE de um dono que desenha
	 *   (a pegada das caixas dela, de 0,5 em 0,5 px). A laje passa até 1,6 bloco para os lados e meio passo para a frente: o dono
	 *   do só o lastro cuja laje cobriria o talude (a BEIRA da rodovia) fica sem o bloco, com as camadas, como antes do lastro
	 *   contínuo (⛑ 08/10/2026, a revisão: o dono ficava, e a laje dele entrava até 1,95 bloco no talude).
	 * - A beira é só a que precisa: todo dono do só o lastro desenha, menos os da beira.
	 * - Fora da beira, o topo do lastro que se vê não tem degrau em emenda nenhuma (antes, sim); na beira, o degrau de antes,
	 *   medido e contado à parte.
	 */
	@Test
	void naPassagemCortadaNumaRampa() {
		int beiras = 0;
		List<String> falhas = new ArrayList<>();
		for (int graus : new int[] {8, 12, 16, 20, 24}) {
			// todos os ângulos medem (e imprimem) antes de o teste reprovar
			try {
				beiras += cortadaNumaRampa(graus);
			} catch (AssertionError e) {
				falhas.add(e.getMessage());
			}
		}
		assertTrue(falhas.isEmpty(), String.join("; ", falhas));
		assertTrue(beiras > 0, "nenhum dono na beira da rodovia: o teste não mede a exceção");
	}

	/** A passagem cortada a 'graus' (o cenário do naPassagemCortadaNumaRampa); devolve quantos donos ficaram na beira da rodovia. */
	private static int cortadaNumaRampa(int graus) {
		double ang = Math.toRadians(graus);
		Greide g = new Greide((x, z) -> 64 + Math.floorDiv(x, 40));
		Trecho rodovia = PerfilDoTrilhoTest.rodovia(51, 3000 - 2000 * Math.cos(ang), -2000 * Math.sin(ang), 3000 + 2000 * Math.cos(ang),
				2000 * Math.sin(ang));
		Trilho t = PerfilDoTrilhoTest.reta(g.chaoEm(0, 0) + 1, g.chaoEm(6000, 0) + 1);
		List<Trecho> rods = List.of(rodovia);
		FerroviaNoChao f = PlanoDaFerroviaTest.noChao(g, List.of(t), rods);
		ObrasDoTrilho o = f.obras(t);
		assertEquals(1, o.zonas().size());
		Zona z = o.zonas().get(0);
		assertEquals(Tipo.CORTADA, z.tipo(), graus + "°");
		ColunasDaRodovia rs = (x0, z0) -> PlanoDaFerrovia.rodovias(rods, g, x0, z0);
		Rodovias rodovias = new Rodovias(rs);
		Beira beira = beira(rodovias);
		Planos agora = new Planos(f, rs, true), antes = new Planos(f, rs, false);
		Medida mAgora = new Medida(), mAntes = new Medida();
		List<Dono> donos = donos(t);
		medir(t, o, donos, agora, mAgora, new HashSet<>(), beira);
		medir(t, o, donos, antes, mAntes, new HashSet<>(), beira);
		// a beira é só a que precisa: nos trechos medidos, todo dono do só o lastro com coluna desenha, menos os da beira
		int naBeira = 0, desenhaNaBeira = 0, semBlocoFora = 0;
		for (Dono d : donos) {
			if (estado(o, d) != Estado.SO_LASTRO || !medido(o, d.estacao())) {
				continue;
			}
			Coluna c = agora.em(d.x(), d.z());
			if (c == null || c.trilho() != t.semente()) {
				continue; // na faixa ou no talude da rodovia: nada
			}
			boolean b = beira.de(o, d);
			naBeira += b ? 1 : 0;
			desenhaNaBeira += b && c.desenha() ? 1 : 0;
			semBlocoFora += !b && !c.desenha() ? 1 : 0;
		}
		// nada na faixa nem no talude da rodovia: as colunas do plano e a pegada da laje de cada dono que desenha
		int[] rAgora = naRodovia(agora, rodovias), rAntes = naRodovia(antes, rodovias);
		contar(agora, mAgora);
		System.out.printf(Locale.ROOT, "[medida] a passagem cortada a %d° (1 em 40): %d emendas, %d tocando o só o lastro; agora %d degraus (o maior %.1e px), "
				+ "%d donos só com o lastro (%d na beira da rodovia, %d deles com o bloco; %d sem o bloco fora dela; na beira, %d emendas, %d com degrau, o "
				+ "maior %.2f px) e %d só com os dormentes, a laje de %d donos sobre %d colunas da rodovia; antes %d degraus, o maior %.2f px (fora da beira), "
				+ "a laje sobre %d; %d colunas, nenhuma na rodovia%n", graus, mAgora.emendas, mAgora.noLastro, mAgora.degraus, mAgora.maior, mAgora.soLastro,
				naBeira, desenhaNaBeira, semBlocoFora, mAgora.naBeira, mAgora.degrausNaBeira, mAgora.maiorNaBeira, mAgora.soDormentes, rAgora[1], rAgora[2],
				mAntes.degraus, mAntes.maior, rAntes[2], rAgora[0]);
		assertEquals(0, rAgora[2], graus + "°: a laje do dono passa por cima da faixa ou do talude da rodovia");
		assertEquals(0, desenhaNaBeira, graus + "°: o dono do só o lastro desenha na beira da rodovia");
		assertEquals(0, semBlocoFora, graus + "°: o dono do só o lastro ficou sem o bloco fora da beira da rodovia");
		assertEquals(0, rAntes[2]);
		assertTrue(mAgora.noLastro >= 6 && mAgora.soLastro >= 6 && mAgora.soDormentes >= 6, mAgora.noLastro + " " + mAgora.soLastro + " " + mAgora.soDormentes);
		assertEquals(0, mAgora.degraus, graus + "°: degrau no lastro antes da passagem cortada: " + mAgora.exemplos);
		assertTrue(mAntes.degraus > 0 && mAntes.maior >= 1, graus + "°: o plano de antes não tinha degrau na cortada: o teste não separa nada");
		return naBeira;
	}

	/**
	 * As colunas da laje que o plano usa na beira da rodovia (GeometriaDoTrilho.colunasDaLaje: os eixos separadores, com a
	 * folga de DENTRO_DA_COLUNA) são as da pegada do teste (os pontos de 0,5 em 0,5 px), em todas as 76 formas.
	 */
	@Test
	void asColunasDaLajeSaoAsDaPegada() {
		int colunas = 0, maior = 0;
		for (int f = 0; f < FormasDoTrilho.TODAS; f++) {
			Set<Long> doPlano = new HashSet<>();
			for (int[] c : GeometriaDoTrilho.colunasDaLaje(f)) {
				assertTrue(doPlano.add(Desenho.chave(c[0], c[1])), "a coluna " + c[0] + ", " + c[1] + " repetida na forma " + f);
			}
			assertEquals(pegada(f), doPlano, "a forma " + f);
			colunas += doPlano.size();
			maior = Math.max(maior, doPlano.size());
		}
		System.out.printf(Locale.ROOT, "[medida] as colunas da laje: %d formas, %d colunas (de %.1f em média a %d), iguais às da pegada%n",
				FormasDoTrilho.TODAS, colunas, colunas / (double) FormasDoTrilho.TODAS, maior);
		assertTrue(colunas >= 5 * FormasDoTrilho.TODAS);
	}

	/** A estação cai num dos trechos sem os trilhos (os que o medir anda)? */
	private static boolean medido(ObrasDoTrilho o, double s) {
		for (double[] tr : trechosSemOsTrilhos(o)) {
			if (s >= tr[0] && s <= tr[1]) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Nos planos pedidos: {colunas, donos que desenham, colunas da faixa ou do talude de uma rodovia debaixo da laje deles (cada
	 * uma uma vez)}; reprova se uma coluna do plano cai na faixa ou no talude de uma rodovia.
	 */
	private static int[] naRodovia(Planos planos, Rodovias rodovias) {
		int colunas = 0, lajes = 0;
		Set<Long> sob = new HashSet<>();
		for (Plano p : planos.planos.values()) {
			for (Coluna c : p.colunas()) {
				assertFalse(rodovias.naRodovia(c.x(), c.z()), "a cortada mexeu na rodovia em " + c.x() + ", " + c.z());
				colunas++;
				if (c.desenha() && rodovias.sobADaLaje(c.forma(), c.x(), c.z(), sob) > 0) {
					lajes++;
				}
			}
		}
		return new int[] {colunas, lajes, sob.size()};
	}
}
