package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Rodovia;
import com.devilsden.ruinas.estrada.TerraplenagemDoTerminal.Coluna;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A TERRAPLENAGEM DO TERMINAL (07/10/2026: TerraplenagemDoTerminal, a conta que o ChaoDoTerminal põe no mundo), no CHÃO DE
 * RELEVO calibrado pelo jogo (RelevoDeMentira) e pelo caminho do jogo (o Rodovias de verdade: as plantas, as rodovias, as
 * ruas, os trilhos, os aeroportos). O "mundo" aqui é o chão cru: o topo de cada coluna depois da obra é o alvo da conta com o
 * chão cru dela. Confere:
 * - todo lote e toda rua do terminal no nível (H − 1), menos as colunas do trilho (o cais e a seguinte, o ombro e a berma da
 *   via de carga), e quanto foi cortado e aterrado;
 * - o talude nunca mais íngreme que 45° (ou que o chão cru), menos na reta do nível ao chão de uma divisa (até
 *   DESNIVEL_DA_DIVISA por bloco), o degrau que sobra na borda dele (a MISTURA) e o degrau que ele cria contra a divisa de chão
 *   cru (o miolo, o aeroporto, o pátio cru: até 1);
 * - o talude fora da seção dos trilhos, das rodovias e ruas de fora, do miolo dos povoados, do chão dos aeroportos e do corpo
 *   do pátio (pela geometria, contada de novo aqui);
 * - o CHÃO FINAL (a cidade, o terminal, as ruas e o trilho do pátio, na ordem do Estrada.place, com as pontes da rua e o
 *   pontilhão do pátio), com e sem a obra: o degrau que a obra cria em cada divisa (a revisão de 07/10/2026: antes, paredões de
 *   até 27 na divisa do pátio em pontilhão, 18 na da cidade e da rua de fora, 31 dentro da obra);
 * - as regras puras (o alvo, a reta, a rua de fora e a ponte dela, o teto perto do pátio);
 * - nada fora do chunk; a ordem dos chunks não muda nada.
 * Os números (impressos como [medida]) ficam em docs/arquitetura/10-a-ferrovia.md.
 */
class TerraplenagemDoTerminalTest {
	private static final long[] SAIS = {11, 22};
	/** A área de cada mundo: CELULAS × CELULAS quadrados de metrópole (os mundos do PlantaDoTerminalTest). */
	private static final int CELULAS = 16;
	private static final double[] PESOS = {0.35, 0.3, 0.2, 0.15};
	private static final List<Rodovias> MUNDOS = new ArrayList<>();
	private static final List<List<PlantaDoTerminal>> PLANTAS = new ArrayList<>();
	/** Os planos de cada terminal: a coluna (a chave do Desenho) e o plano dela; e os chunks (x0, z0) que a cobrem. */
	private static final List<Plano> PLANOS = new ArrayList<>();
	private static final List<List<int[]>> CHUNKS = new ArrayList<>();
	private static double segundos;
	/** O maior degrau que a obra pode criar (além do degrau de antes, contado como pelo menos 1) numa divisa e dentro da obra. */
	private static final int CRIADO_NA_DIVISA = 1;
	private static final int CRIADO_NA_OBRA = 2;

	static Povoados povoados(long sal) {
		return new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
	}

	static Ferrovias.Vulcoes vulcoes(long sal) {
		return (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
	}

	/** Um Rodovias novo no chão de relevo (os estilos direto: o Piso lê os blocos, que pedem o Minecraft). */
	static Rodovias mundo(long sal) {
		return new Rodovias(povoados(sal), RelevoDeMentira::chao, vulcoes(sal), (x, z) -> PESOS);
	}

	/**
	 * As rodovias de cada coluna do chunk, como a Estrada.colunas (a mesma conta: a mais perto, a até a borda dela mais o talude,
	 * só o pedaço de pé da rodovia que chega numa metrópole), na forma do PlanoDaFerrovia. A Estrada é uma Feature do jogo e não
	 * carrega sem o Minecraft iniciado: a conta é copiada aqui.
	 */
	static Rodovia[] colunasDaRodovia(Rodovias r, int x0, int z0) {
		List<Trecho> trechos = r.trechosPerto(x0, z0, x0 + 15, z0 + 15);
		if (trechos.isEmpty()) {
			return null;
		}
		int[][] faixas = new int[trechos.size()][];
		double[][] dePe = new double[trechos.size()][];
		for (int i = 0; i < trechos.size(); i++) {
			faixas[i] = Povoados.indicesPerto(trechos.get(i), x0, z0, x0 + 15, z0 + 15, Rodovias.ALCANCE + Povoados.PASSO);
			dePe[i] = faixas[i] == null ? null : r.faixaConstruida(trechos.get(i), x0, z0, x0 + 15, z0 + 15);
		}
		Rodovia[] saida = new Rodovia[256];
		for (int lz = 0; lz < 16; lz++) {
			for (int lx = 0; lx < 16; lx++) {
				Trecho melhorTrecho = null;
				Posicao melhor = null;
				for (int i = 0; i < trechos.size(); i++) {
					if (faixas[i] == null) {
						continue;
					}
					Posicao p = Povoados.posicao(trechos.get(i), x0 + lx + 0.5, z0 + lz + 0.5, faixas[i][0], faixas[i][1]);
					if (p != null && dePe[i] != null && (p.estacao() < dePe[i][0] || p.estacao() > dePe[i][1])) {
						continue;
					}
					if (p != null && Math.abs(p.lado()) < trechos.get(i).via().borda + Estrada.TALUDE
							&& (melhor == null || Math.abs(p.lado()) < Math.abs(melhor.lado()))) {
						melhor = p;
						melhorTrecho = trechos.get(i);
					}
				}
				if (melhor != null) {
					saida[lz * 16 + lx] = new Rodovia(melhorTrecho, melhor.estacao(), melhor.lado(), r.greide().altura(melhorTrecho, melhor.estacao()));
				}
			}
		}
		return saida;
	}

	/** Os chunks (x0, z0) que o núcleo do terminal, alargado da MISTURA, cobre. */
	static List<int[]> chunks(PlantaDoTerminal p) {
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;
		for (int[] r : p.nucleo()) {
			x0 = Math.min(x0, r[0]);
			z0 = Math.min(z0, r[1]);
			x1 = Math.max(x1, r[2]);
			z1 = Math.max(z1, r[3]);
		}
		int m = TerraplenagemDoTerminal.MISTURA + 1;
		List<int[]> saida = new ArrayList<>();
		for (int cx = Math.floorDiv(x0 - m, 16); cx <= Math.floorDiv(x1 + m, 16); cx++) {
			for (int cz = Math.floorDiv(z0 - m, 16); cz <= Math.floorDiv(z1 + m, 16); cz++) {
				saida.add(new int[] {cx * 16, cz * 16});
			}
		}
		return saida;
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** O plano de um mundo, guardado por chunk (um mapa por coluna não cabe na memória dos testes, que rodam juntos). */
	static final class Plano {
		private final Map<Long, Coluna[]> porChunk = new HashMap<>();

		void guardar(int x0, int z0, Coluna[] cs) {
			this.porChunk.put(chave(x0 >> 4, z0 >> 4), cs);
		}

		Coluna get(int x, int z) {
			Coluna[] cs = this.porChunk.get(chave(x >> 4, z >> 4));
			return cs == null ? null : cs[(z & 15) * 16 + (x & 15)];
		}

		List<Coluna> colunas() {
			List<Coluna> saida = new ArrayList<>();
			for (Coluna[] cs : this.porChunk.values()) {
				for (Coluna c : cs) {
					if (c != null) {
						saida.add(c);
					}
				}
			}
			return saida;
		}
	}

	@BeforeAll
	static void medir() {
		long inicio = System.nanoTime();
		for (long sal : SAIS) {
			Rodovias r = mundo(sal);
			List<PlantaDoTerminal> plantas = new ArrayList<>();
			for (int cx = 0; cx < CELULAS; cx++) {
				for (int cz = 0; cz < CELULAS; cz++) {
					Povoado m = r.povoados().metropoleDaCelula(cx, cz);
					PlantaDoTerminal p = m == null ? null : r.plantaDoTerminal(m);
					if (p != null && !p.nucleo().isEmpty()) {
						plantas.add(p);
					}
				}
			}
			Plano plano = new Plano();
			List<int[]> chunks = new ArrayList<>();
			Set<Long> vistos = new HashSet<>();
			for (PlantaDoTerminal p : plantas) {
				for (int[] c : chunks(p)) {
					if (!vistos.add(chave(c[0], c[1]))) {
						continue;
					}
					chunks.add(c);
					Coluna[] cs = TerraplenagemDoTerminal.plano(r, c[0], c[1], colunasDaRodovia(r, c[0], c[1]));
					if (cs == null) {
						continue;
					}
					for (int i = 0; i < 256; i++) {
						if (cs[i] != null) {
							// nada fora do chunk: a coluna i é a (x0 + i mod 16, z0 + i / 16)
							assertEquals(c[0] + (i & 15), cs[i].x(), "coluna fora do lugar no chunk");
							assertEquals(c[1] + (i >> 4), cs[i].z(), "coluna fora do lugar no chunk");
						}
					}
					plano.guardar(c[0], c[1], cs);
				}
			}
			MUNDOS.add(r);
			PLANTAS.add(plantas);
			PLANOS.add(plano);
			CHUNKS.add(chunks);
		}
		segundos = (System.nanoTime() - inicio) / 1e9;
	}

	/** Os mundos e os planos ocupam centenas de MB: soltos no fim, para as classes de teste seguintes (a mesma JVM). */
	@AfterAll
	static void soltar() {
		MUNDOS.clear();
		PLANTAS.clear();
		PLANOS.clear();
		CHUNKS.clear();
	}

	/**
	 * O chão que a terraplenagem do terminal lê na coluna (o "natural" do mundo, antes dela): o chão cru, ou, na borda da cidade
	 * (até raio + FORA_DO_CHAO), o chão aplainado da metrópole por cima dele (a Terraplenagem vem antes, no mesmo chunk).
	 */
	private static int natural(Rodovias r, Povoado m, int x, int z) {
		int cru = RelevoDeMentira.chao(x, z);
		if (m.distancia(x + 0.5, z + 0.5) >= m.raio() + com.devilsden.ruinas.cidade.PlantaDaMetropole.FORA_DO_CHAO) {
			return cru;
		}
		return r.plantaDaMetropole(m).chaoAplainado(x, z, cru);
	}

	/** O topo do chão depois da obra do terminal (o alvo da conta sobre o natural), ou o natural fora dela. */
	private static int depois(Rodovias r, Plano plano, Povoado m, int x, int z) {
		Coluna c = plano.get(x, z);
		int n = natural(r, m, x, z);
		return c == null ? n : c.alvo(n);
	}

	/**
	 * O topo do chão de uma coluna da rodovia (ou da rua) depois da Estrada: a pista no greide; no talude, a rampa de 45°, menos o
	 * aterro ao lado de uma ponte (o chão a mais de Estrada.VAO_DA_PONTE + 1 abaixo do asfalto: a Estrada não faz a rampa ali).
	 */
	private static int depoisDaRodovia(Rodovia rd, int natural) {
		int h = (int) Math.floor(rd.altura());
		double a = Math.abs(rd.lado());
		if (a < rd.borda()) {
			return h;
		}
		int d = (int) Math.ceil(a - rd.borda() + 1e-6);
		if (h - natural - 1 > Estrada.VAO_DA_PONTE) {
			return natural;
		}
		return natural < h ? Math.max(natural, h - d) : Math.min(natural, h + d);
	}

	/** A coluna fica na seção (|lado| até a berma) de algum dos trilhos? */
	private static boolean naSecao(List<Trilho> trilhos, int x, int z) {
		for (Trilho t : trilhos) {
			Posicao p = Povoados.posicao(t.trecho(), x + 0.5, z + 0.5);
			if (p != null && Math.abs(p.lado()) <= PlanoDaFerrovia.BERMA) {
				return true;
			}
		}
		return false;
	}

	// ------------------------------------------------------------------------------------ os lotes e as ruas no nível
	@Test
	void osLotesEAsRuasFicamNoNivel() {
		int colunas = 0;
		int doTrilho = 0;
		int cortadas = 0;
		int aterradas = 0;
		int maiorCorte = 0;
		int maiorAterro = 0;
		int colunasDeRua = 0;
		int terminais = 0;
		for (int w = 0; w < MUNDOS.size(); w++) {
			Rodovias r = MUNDOS.get(w);
			Plano plano = PLANOS.get(w);
			for (PlantaDoTerminal p : PLANTAS.get(w)) {
				terminais++;
				int nivel = p.nivel();
				assertEquals(p.piso() - 1, nivel, "o nível não é H − 1");
				for (Predio pr : p.predios()) {
					List<Trilho> trilhos = r.ferrovias().trilhosPerto(pr.x0(), pr.z0(), pr.x1(), pr.z1(), PlanoDaFerrovia.BERMA + 2);
					for (int x = pr.x0(); x <= pr.x1(); x++) {
						for (int z = pr.z0(); z <= pr.z1(); z++) {
							Coluna c = plano.get(x, z);
							if (c == null) {
								// só a seção do trilho fica de fora (o trilho e o lote constroem ali)
								assertTrue(naSecao(trilhos, x, z), "coluna do lote fora da terraplenagem em " + x + "," + z + ": " + pr);
								doTrilho++;
								continue;
							}
							colunas++;
							assertTrue(c.nucleo(), "coluna do lote no talude em " + x + "," + z);
							int cru = RelevoDeMentira.chao(x, z);
							assertEquals(nivel, c.alvo(cru), "o lote fora do nível em " + x + "," + z);
							cortadas += cru > nivel ? 1 : 0;
							aterradas += cru < nivel ? 1 : 0;
							maiorCorte = Math.max(maiorCorte, cru - nivel);
							maiorAterro = Math.max(maiorAterro, nivel - cru);
						}
					}
				}
				// as ruas do terminal (a faixa delas: o asfalto e a calçada) no nível
				for (Trecho rua : p.ruas()) {
					int[] caixa = caixa(rua, 5);
					List<Trilho> trilhos = r.ferrovias().trilhosPerto(caixa[0], caixa[1], caixa[2], caixa[3], PlanoDaFerrovia.BERMA + 2);
					for (int x = caixa[0]; x <= caixa[2]; x++) {
						for (int z = caixa[1]; z <= caixa[3]; z++) {
							Posicao pos = Povoados.posicao(rua, x + 0.5, z + 0.5);
							if (pos == null || Math.abs(pos.lado()) >= rua.via().borda || naSecao(trilhos, x, z)) {
								continue;
							}
							colunasDeRua++;
							Coluna c = plano.get(x, z);
							assertNotNull(c, "a rua do terminal fora da terraplenagem em " + x + "," + z);
							assertTrue(c.nucleo() && c.alvo(RelevoDeMentira.chao(x, z)) == nivel, "a rua do terminal fora do nível em " + x + "," + z);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a terraplenagem (%d terminais, %d mundos, %.1f s): %d colunas de lote no nível (%d na seção da via de carga, com o "
				+ "trilho), %.0f%% cortadas (até %d) e %.0f%% aterradas (até %d); %d colunas de rua do terminal no nível%n", terminais, MUNDOS.size(), segundos,
				colunas, doTrilho, 100.0 * cortadas / colunas, maiorCorte, 100.0 * aterradas / colunas, maiorAterro, colunasDeRua);
		assertTrue(terminais > 15, "só " + terminais + " terminais");
		assertTrue(cortadas > 0 && aterradas > 0, "o chão de relevo não pediu corte nem aterro: a conferência não pega nada");
		assertTrue(maiorCorte <= PlantaDoTerminal.DESNIVEL_MAXIMO + 16, "corte de " + maiorCorte + " num lote");
	}

	/** A caixa {x0, z0, x1, z1} dos pontos do trecho, alargada de 'folga'. */
	private static int[] caixa(Trecho t, int folga) {
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;
		for (int i = 0; i < t.xs().length; i++) {
			x0 = Math.min(x0, (int) Math.floor(t.xs()[i]));
			z0 = Math.min(z0, (int) Math.floor(t.zs()[i]));
			x1 = Math.max(x1, (int) Math.floor(t.xs()[i]));
			z1 = Math.max(z1, (int) Math.floor(t.zs()[i]));
		}
		return new int[] {x0 - folga, z0 - folga, x1 + folga, z1 + folga};
	}

	// ------------------------------------------------------------------------------------------- o talude
	/** O alvo desta coluna ficou preso pelo cone de uma rua de fora ou pelo vão da ponte dela (não é o do talude com a divisa)? */
	private static boolean limitada(Coluna c, int natural) {
		return !c.nucleo() && c.alvo(natural) != TerraplenagemDoTerminal.alvo(c.nivel(), c.distancia(), c.divisa(), natural);
	}

	/** A coluna está na reta do nível ao chão (as rampas de 45° do núcleo e da divisa não se encontram)? */
	private static boolean naReta(Coluna c, int natural) {
		if (c.nucleo() || c.divisa() == Double.POSITIVE_INFINITY) {
			return false;
		}
		int folga = (int) Math.floor(c.distancia() * TerraplenagemDoTerminal.INCLINACAO + 1e-9);
		int folgaDaDivisa = (int) Math.floor(c.divisa() * TerraplenagemDoTerminal.INCLINACAO + 1e-9);
		return Math.abs(c.nivel() - natural) > folga + folgaDaDivisa;
	}

	/** A divisa de chão cru em (x, z) (a vizinha de uma coluna da obra que a obra não toca): o miolo, o aeroporto, o pátio cru; ou null. */
	private static String divisa(Rodovias r, PlantaDoTerminal p, int x, int z) {
		List<Povoado> nos = new ArrayList<>(r.povoados().nosPerto(x, z, 1));
		nos.add(p.terminal().metropole());
		for (Povoado no : nos) {
			if (no.distancia(x + 0.5, z + 0.5) < no.raio() + TerraplenagemDoTerminal.LONGE_DO_POVOADO) {
				return "o miolo";
			}
		}
		for (var a : r.aeroportos().perto(x, z, x, z, 0)) {
			if (a.noChao(x, z)) {
				return "o aeroporto";
			}
		}
		if (TerraplenagemDoTerminal.ladoDoPatio(p, x, z) == 0) {
			return "o pátio cru";
		}
		return null;
	}

	/**
	 * O talude: entre duas colunas vizinhas da obra o degrau nunca passa de 1 (45°) nem do que o chão já tinha (falha se o alvo
	 * deixar de prender o chão pela distância), menos na reta do nível ao chão (as duas rampas de 45° não se encontram: o degrau
	 * fica em até DESNIVEL_DA_DIVISA além do do chão); na borda de fora (o fim da MISTURA), o degrau até o chão que fica; contra a
	 * vizinha de uma divisa de chão cru (o miolo, o aeroporto, o pátio cru), o degrau que a obra criou (até 1 além do que o chão
	 * já tinha); contra a vizinha de outra obra (o trilho, a rua, o pátio no talude do trilho), o degrau antes dela (o chão final
	 * ali é o que o oChaoFinalEmVoltaDoTerminal mede).
	 */
	@Test
	void oTaludeNuncaPassaDe45GrausEOQueSobraNaBorda() {
		int pares = 0;
		int violacoes = 0;
		int maiorDoTalude = 0;
		int bordas = 0;
		int degraus = 0;
		int maiorDegrau = 0;
		int maiorCorte = 0;
		int maiorAterro = 0;
		int talude = 0;
		int mexidas = 0;
		int limitadas = 0;
		int maiorLimitada = 0;
		int naRetaPares = 0;
		int maiorNaReta = 0;
		String piorDaReta = "";
		int colunasNaReta = 0;
		Map<Integer, Integer> larguras = new TreeMap<>();
		// contra a vizinha de fora da obra: por divisa, os pares, os com degrau criado (mais de 1 além do de antes), o maior criado
		Map<String, int[]> divisas = new TreeMap<>();
		for (int w = 0; w < MUNDOS.size(); w++) {
			Rodovias r = MUNDOS.get(w);
			Plano plano = PLANOS.get(w);
			for (Coluna c : plano.colunas()) {
				int x = c.x();
				int z = c.z();
				Povoado m = c.planta().terminal().metropole();
				int n = natural(r, m, x, z);
				int g = c.alvo(n);
				if (!c.nucleo()) {
					talude++;
					colunasNaReta += naReta(c, n) ? 1 : 0;
					if (g != n) {
						mexidas++;
						larguras.merge((int) Math.ceil(c.distancia() / 4) * 4, 1, Integer::sum);
					}
					maiorCorte = Math.max(maiorCorte, n - g);
					maiorAterro = Math.max(maiorAterro, g - n);
				}
				for (int[] v : new int[][] {{1, 0}, {0, 1}, {-1, 0}, {0, -1}}) {
					int xv = x + v[0];
					int zv = z + v[1];
					Coluna cv = plano.get(xv, zv);
					int nv = natural(r, m, xv, zv);
					if (cv != null) {
						if (v[0] + v[1] < 0) {
							continue;
						}
						int degrau = Math.abs(g - cv.alvo(nv));
						// a coluna com o alvo preso pelo cone ou pelo vão da ponte de uma rua de fora: o degrau dela é o da rampa da rua
						if (limitada(c, n) || limitada(cv, nv)) {
							limitadas++;
							maiorLimitada = Math.max(maiorLimitada, degrau - Math.abs(n - nv));
							continue;
						}
						// na reta do nível ao chão (as duas rampas de 45° não se encontram): mais íngreme, até DESNIVEL_DA_DIVISA
						if (naReta(c, n) || naReta(cv, nv)) {
							naRetaPares++;
							if (degrau - Math.abs(n - nv) > maiorNaReta) {
								maiorNaReta = degrau - Math.abs(n - nv);
								piorDaReta = String.format(Locale.ROOT, "%d,%d (n %d, d %.1f, e %.1f, alvo %d) contra %d,%d (n %d, d %.1f, e %.1f, alvo %d), nível %d", x, z, n,
										c.distancia(), c.divisa(), g, xv, zv, nv, cv.distancia(), cv.divisa(), cv.alvo(nv), c.nivel());
							}
							continue;
						}
						pares++;
						if (degrau > Math.max(1, Math.abs(n - nv))) {
							violacoes++;
						}
						if (Math.abs(n - nv) <= 1) {
							maiorDoTalude = Math.max(maiorDoTalude, degrau);
						}
						continue;
					}
					if (c.planta().distanciaAoNucleo(xv, zv) > TerraplenagemDoTerminal.MISTURA) {
						// a borda de fora do talude (o fim da MISTURA): o degrau que sobra até o chão
						bordas++;
						int degrau = Math.abs(g - nv);
						degraus += degrau > 1 ? 1 : 0;
						maiorDegrau = Math.max(maiorDegrau, degrau);
						continue;
					}
					// a vizinha de fora da obra: numa divisa de chão cru, o chão dela fica; noutra obra, o chão antes da obra dela
					String qual = divisa(r, c.planta(), xv, zv);
					int[] conta = divisas.computeIfAbsent(qual == null ? "outra obra (antes dela)" : qual, k -> new int[3]);
					int criado = Math.abs(g - nv) - Math.max(1, Math.abs(n - nv));
					conta[0]++;
					conta[1] += criado > 0 ? 1 : 0;
					conta[2] = Math.max(conta[2], criado);
				}
			}
		}
		StringBuilder s = new StringBuilder();
		divisas.forEach((k, v) -> s.append(String.format(Locale.ROOT, "%s: %d vizinhas, %d com degrau criado, o maior %d; ", k, v[0], v[1], v[2])));
		System.out.printf(Locale.ROOT, "[medida] o talude: %d colunas (%d mexidas; a distância até o núcleo das mexidas, de 4 em 4: %s); corte até %d e aterro até %d; "
				+ "%d pares vizinhos no talude de 45°, o maior degrau onde o chão tinha até 1: %d; %d violações de 45°; %d colunas na reta do nível ao chão (%d pares, "
				+ "o maior degrau além do do chão %d); %d pares com o alvo preso pela rua de fora (o maior além do do chão %d); na borda da MISTURA, %d vizinhas, %d "
				+ "com degrau de mais de 1 (o maior, %d); contra a vizinha de fora da obra: %s%n", talude, mexidas, larguras, maiorCorte, maiorAterro, pares,
				maiorDoTalude, violacoes, colunasNaReta, naRetaPares, maiorNaReta, limitadas, maiorLimitada, bordas, degraus, maiorDegrau, s);
		assertEquals(0, violacoes, "o talude passou de 45° (ou do chão)");
		assertTrue(maiorDoTalude <= 1, "o talude subiu " + maiorDoTalude + " num bloco");
		assertTrue(maiorNaReta <= PlantaDoTerminal.DESNIVEL_DA_DIVISA, "a reta do nível ao chão subiu " + maiorNaReta + " além do chão num bloco: " + piorDaReta);
		assertTrue(mexidas > 100, "o talude quase não mexeu: a conferência não pega nada");
		assertTrue(degraus <= 0.01 * Math.max(1, bordas), degraus + " degraus de mais de 1 na borda do talude, em " + bordas);
		for (Map.Entry<String, int[]> e : divisas.entrySet()) {
			if (!e.getKey().startsWith("outra obra")) {
				assertTrue(e.getValue()[2] <= 1, "um paredão na divisa de " + e.getKey() + ": " + e.getValue()[2] + " além do degrau do chão");
			}
		}
		assertTrue(divisas.containsKey("o miolo") && divisas.containsKey("o pátio cru"), "nenhuma vizinha no miolo ou no pátio cru: a conferência não pega nada");
	}

	/** O chão final de cada coluna em volta de um terminal (o topo, pela chave) e o que fica nela (o tipo). */
	private record ChaoFinal(Map<Long, Integer> chao, Map<Long, String> tipo) {
	}

	/**
	 * O CHÃO FINAL em volta do terminal p, na ordem do Estrada.place, coluna a coluna: o chão cru; o chão aplainado da cidade
	 * (até raio + 16); a terraplenagem do terminal (só com 'comObra': sem ela, o chão de antes desta obra); a rodovia ou a rua (a
	 * pista no greide, a rampa de 45° até 8 da borda); o trilho do pátio, como o Trilhos.leito: na coroa e no ombro, a cama (ou o
	 * tabuleiro do pontilhão) em H − 1; na berma, a cama, ou nada no pontilhão (o chão a mais de ATERRO_MAXIMO abaixo de H − 2); a
	 * rampa de 45° até 16 além da berma, fora do talude das rodovias e sem aterro num vão de mais de 10. O tipo é o que fica do
	 * outro lado de uma divisa: a obra (o núcleo e o talude), a pista, a rua, o trilho, o talude do trilho, o pátio (do lado do
	 * pátio, s ≥ 0, fora do lado com fila), a cidade (o miolo), o lote e o resto (o chão).
	 */
	private static ChaoFinal chaoFinal(Rodovias r, Plano plano, PlantaDoTerminal p, boolean comObra) {
		Povoado m = p.terminal().metropole();
		List<Trilho> patio = r.ferrovias().patio(m).trilhos();
		Map<Long, Integer> chao = new HashMap<>();
		Map<Long, String> tipo = new HashMap<>();
		Set<Long> lotes = new HashSet<>();
		for (Predio pr : p.predios()) {
			for (int x = pr.x0(); x <= pr.x1(); x++) {
				for (int z = pr.z0(); z <= pr.z1(); z++) {
					lotes.add(chave(x, z));
				}
			}
		}
		int nivel = p.nivel();
		for (int[] ch : chunks(p)) {
			Rodovia[] rods = colunasDaRodovia(r, ch[0], ch[1]);
			int[][] janelas = new int[patio.size()][];
			for (int k = 0; k < patio.size(); k++) {
				janelas[k] = Povoados.indicesPerto(patio.get(k).trecho(), ch[0], ch[1], ch[0] + 15, ch[1] + 15, PlanoDaFerrovia.ALCANCE + Povoados.PASSO);
			}
			for (int i = 0; i < 256; i++) {
				int x = ch[0] + (i & 15);
				int z = ch[1] + (i >> 4);
				Coluna c = plano.get(x, z);
				int n = natural(r, m, x, z);
				int g = comObra && c != null ? c.alvo(n) : n;
				String t = c != null && c.planta() == p ? (c.nucleo() ? "nucleo" : "talude") : c != null ? "outro terminal" : "chao";
				Rodovia rd = rods == null ? null : rods[i];
				if (rd != null && Math.abs(rd.lado()) < rd.borda()) {
					g = (int) Math.floor(rd.altura());
					t = "pista";
				} else if (rd != null) {
					g = depoisDaRodovia(rd, g);
					t = c != null ? t : "rua";
				}
				double a = Double.MAX_VALUE;
				for (int k = 0; k < patio.size(); k++) {
					if (janelas[k] != null) {
						Posicao pos = Povoados.posicao(patio.get(k).trecho(), x + 0.5, z + 0.5, janelas[k][0], janelas[k][1]);
						a = pos == null ? a : Math.min(a, Math.abs(pos.lado()));
					}
				}
				if (a <= PlanoDaFerrovia.OMBRO) {
					g = nivel;
					t = "trilho";
				} else if (a <= PlanoDaFerrovia.BERMA) {
					g = nivel - 1 - g > PlanoDaFerrovia.ATERRO_MAXIMO ? g : nivel;
					t = "trilho";
				} else if (a <= PlanoDaFerrovia.ALCANCE && rd == null) {
					int d = (int) Math.ceil(a - PlanoDaFerrovia.BERMA - 1e-6);
					if (nivel - 1 - g <= PlanoDaFerrovia.ATERRO_MAXIMO) {
						g = Math.max(nivel - d, Math.min(nivel + d, g));
					}
					t = c != null ? t : "talude do trilho";
				}
				if (t.equals("chao") && !p.podeTalude(x, z)) {
					t = "patio";
				}
				if (t.equals("chao") && m.distancia(x + 0.5, z + 0.5) < m.raio() + TerraplenagemDoTerminal.LONGE_DO_POVOADO) {
					t = "cidade";
				}
				if (lotes.contains(chave(x, z))) {
					t = "lote";
				}
				chao.put(chave(x, z), g);
				tipo.put(chave(x, z), t);
			}
		}
		return new ChaoFinal(chao, tipo);
	}

	/**
	 * O CHÃO FINAL em volta de cada terminal (chaoFinal), com e sem a obra: mede, entre vizinhas em volta da obra (uma das duas
	 * nela), o degrau e o DEGRAU CRIADO pela obra (o degrau com ela menos o de antes dela, este contado como pelo menos 1), pelo
	 * que fica do outro lado (a divisa): a obra, a rua, o trilho, o talude do trilho, o pátio, a cidade e o resto. Os lotes (em H,
	 * um acima do núcleo: a fundação deles enche do chão ao piso) e a pista ficam fora da conta: o degrau deles é o do desenho.
	 * Nenhuma divisa pode ganhar um paredão: o maior degrau criado fica em 1 e a fração de pares com degrau criado, em 0,5%. O
	 * degrau de antes que fica (o barranco de uma rua, o lado do pontilhão) é impresso.
	 */
	@Test
	void oChaoFinalEmVoltaDoTerminal() {
		// por divisa: os pares, os com degrau de mais de 1, o maior degrau, os com degrau criado, o maior criado
		Map<String, int[]> porLado = new TreeMap<>();
		Map<String, String> piorPorLado = new TreeMap<>();
		int colunas = 0;
		for (int w = 0; w < MUNDOS.size(); w++) {
			Rodovias r = MUNDOS.get(w);
			Plano plano = PLANOS.get(w);
			for (PlantaDoTerminal p : PLANTAS.get(w)) {
				boolean comAcesso = r.acessoDoTerminal(p.terminal().metropole()) != null;
				ChaoFinal com = chaoFinal(r, plano, p, true);
				ChaoFinal sem = chaoFinal(r, plano, p, false);
				for (Map.Entry<Long, Integer> e : com.chao().entrySet()) {
					String ta = com.tipo().get(e.getKey());
					if (!ta.equals("nucleo") && !ta.equals("talude")) {
						continue;
					}
					colunas++;
					int x = (int) (e.getKey() >> 32);
					int z = (int) (long) e.getKey();
					for (int[] v : new int[][] {{1, 0}, {0, 1}, {-1, 0}, {0, -1}}) {
						Long kv = chave(x + v[0], z + v[1]);
						Integer gv = com.chao().get(kv);
						String tv = com.tipo().get(kv);
						if (gv == null || tv.equals("lote") || tv.equals("pista")) {
							continue;
						}
						boolean daObra = tv.equals("nucleo") || tv.equals("talude");
						if (daObra && v[0] + v[1] < 0) {
							continue;
						}
						String lado = daObra ? "a obra" : tv.equals("rua") ? (comAcesso ? "rua (com a rua da cidade)" : "rua (sem ela)") : tv;
						int[] conta = porLado.computeIfAbsent(lado, k -> new int[5]);
						int degrau = Math.abs(e.getValue() - gv);
						int antes = Math.abs(sem.chao().get(e.getKey()) - sem.chao().get(kv));
						int criado = degrau - Math.max(1, antes);
						conta[0]++;
						conta[1] += degrau > 1 ? 1 : 0;
						conta[2] = Math.max(conta[2], degrau);
						conta[3] += criado > 0 ? 1 : 0;
						if (criado > conta[4]) {
							conta[4] = criado;
							piorPorLado.put(lado, String.format(Locale.ROOT, "%d,%d (%s, nível %d) contra %d,%d: %d e %d (antes %d e %d)", x, z, ta, p.nivel(),
									x + v[0], z + v[1], e.getValue(), gv, sem.chao().get(e.getKey()), sem.chao().get(kv)));
						}
					}
				}
			}
		}
		StringBuilder s = new StringBuilder();
		porLado.forEach((k, v) -> s.append(String.format(Locale.ROOT, "%s: %d pares, %d com degrau de mais de 1 (%.1f%%), o maior %d; %d com degrau criado pela obra "
				+ "(%.2f%%), o maior %d%s; ", k, v[0], v[1], 100.0 * v[1] / v[0], v[2], v[3], 100.0 * v[3] / v[0], v[4],
				piorPorLado.containsKey(k) ? " [" + piorPorLado.get(k) + "]" : "")));
		System.out.printf(Locale.ROOT, "[medida] o chão final em volta dos terminais (%d colunas da obra): %s%n", colunas, s);
		assertNotNull(porLado.get("a obra"));
		for (String divisa : new String[] {"cidade", "patio", "trilho", "talude do trilho", "rua (com a rua da cidade)", "rua (sem ela)"}) {
			assertTrue(porLado.containsKey(divisa) && porLado.get(divisa)[0] > 100, "poucos pares na divisa '" + divisa + "': a conferência não pega nada");
		}
		for (Map.Entry<String, int[]> e : porLado.entrySet()) {
			int[] v = e.getValue();
			// dentro da obra, a reta do nível ao chão e o teto perto do pátio sobem até 2 além do chão de antes; nas divisas, até 1
			boolean daObra = e.getKey().equals("a obra");
			int maximo = daObra ? CRIADO_NA_OBRA : CRIADO_NA_DIVISA;
			assertTrue(v[4] <= maximo, "um paredão criado pela obra na divisa '" + e.getKey() + "': " + v[4] + " além do degrau de antes ["
					+ piorPorLado.get(e.getKey()) + "]");
			assertTrue(v[3] <= (daObra ? 0.0005 : 0.005) * v[0], "degraus criados pela obra na divisa '" + e.getKey() + "': " + v[3] + " em " + v[0]);
		}
	}

	@Test
	void oTaludeFicaForaDosTrilhosDasRuasDosPovoadosEDoPatio() {
		int talude = 0;
		int pulos = 0;
		int deFora = 0;
		for (int w = 0; w < MUNDOS.size(); w++) {
			Rodovias r = MUNDOS.get(w);
			Plano plano = PLANOS.get(w);
			// o chunk de cada coluna, para pedir as coisas perto uma vez por chunk
			Map<Long, List<Coluna>> porChunk = new HashMap<>();
			for (Coluna c : plano.colunas()) {
				porChunk.computeIfAbsent(chave(Math.floorDiv(c.x(), 16), Math.floorDiv(c.z(), 16)), k -> new ArrayList<>()).add(c);
			}
			for (List<Coluna> doChunk : porChunk.values()) {
				int x0 = Math.floorDiv(doChunk.get(0).x(), 16) * 16;
				int z0 = Math.floorDiv(doChunk.get(0).z(), 16) * 16;
				List<Trilho> trilhos = r.ferrovias().trilhosPerto(x0, z0, x0 + 15, z0 + 15, PlanoDaFerrovia.BERMA + 2);
				Rodovia[] rodovias = colunasDaRodovia(r, x0, z0);
				List<Povoado> nos = r.povoados().nosPerto(x0 + 8, z0 + 8, 1);
				for (Coluna c : doChunk) {
					// nunca na seção de um trilho (nem no núcleo)
					assertTrue(!naSecao(trilhos, c.x(), c.z()), "a terraplenagem na seção de um trilho em " + c.x() + "," + c.z());
					if (c.nucleo()) {
						continue;
					}
					talude++;
					Rodovia rd = rodovias == null ? null : rodovias[(c.z() - z0) * 16 + (c.x() - x0)];
					if (rd != null) {
						boolean propria = c.planta().ruas().stream().anyMatch(t -> t.semente() == rd.trecho().semente());
						if (propria) {
							pulos++;
						} else {
							// a rua de fora: nunca na faixa dela (a pista, a calçada); no talude dela, sim, sem cortar abaixo do vão da ponte
							assertTrue(Math.abs(rd.lado()) >= rd.borda(), "o talude na faixa de uma rodovia ou rua de fora em " + c.x() + "," + c.z());
							assertEquals((int) Math.floor(rd.altura()) - Estrada.VAO_DA_PONTE - 1, c.naoAbaixoDe(), "o limite do corte no talude da rua");
							deFora++;
						}
					} else {
						assertEquals(Integer.MIN_VALUE, c.naoAbaixoDe(), "limite de corte fora do talude de uma rua");
					}
					Povoado m = c.planta().terminal().metropole();
					assertTrue(m.distancia(c.x() + 0.5, c.z() + 0.5) >= m.raio() + TerraplenagemDoTerminal.LONGE_DO_POVOADO, "o talude na cidade");
					for (Povoado no : nos) {
						assertTrue(no.distancia(c.x() + 0.5, c.z() + 0.5) >= no.raio() + TerraplenagemDoTerminal.LONGE_DO_POVOADO, "o talude num povoado");
					}
					for (var a : r.aeroportos().perto(c.x(), c.z(), c.x(), c.z(), 0)) {
						assertTrue(!a.noChao(c.x(), c.z()), "o talude no chão de um aeroporto");
					}
					// o corpo do pátio e o lado sem carga ficam com o trilho: do lado do pátio (s ≥ 0), só além do cais de um lado com fila
					int[] st = c.planta().terminal().local(c.x(), c.z());
					if (st[0] >= 0) {
						boolean doLado = false;
						for (int i = 0; i < c.planta().terminal().lados().size(); i++) {
							var l = c.planta().terminal().lados().get(i);
							doLado |= !c.planta().fila(i).isEmpty() && l.sigma() * st[1] >= l.tCais();
						}
						assertTrue(doLado, "o talude no corpo do pátio em " + c.x() + "," + c.z());
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d colunas de talude conferidas (fora da seção dos trilhos, da faixa das rodovias e ruas de fora, dos povoados, dos "
				+ "aeroportos e do pátio); %d delas no talude das ruas do próprio terminal e %d no talude de uma rua de fora (com o limite do corte)%n", talude,
				pulos, deFora);
		assertTrue(talude > 1000, "só " + talude + " colunas de talude");
		assertTrue(deFora > 0, "nenhuma coluna no talude de uma rua de fora: a conferência não pega nada");
	}

	// --------------------------------------------------------------------------------- a ordem dos chunks
	@Test
	void aOrdemDosChunksNaoImporta() {
		Rodovias r = mundo(SAIS[0]);
		// uma instância nova, depois de pedir umas regiões soltas, e os chunks em outra ordem
		Random rnd = new Random(9);
		for (int k = 0; k < 30; k++) {
			int x = rnd.nextInt(CELULAS * Povoados.CELULA_METROPOLE);
			int z = rnd.nextInt(CELULAS * Povoados.CELULA_METROPOLE);
			r.ferrovias().trilhosPerto(x, z, x + 15, z + 15, 21.5);
			r.trechosPerto(x, z, x + 15, z + 15);
		}
		List<int[]> chunks = new ArrayList<>(CHUNKS.get(0));
		Collections.shuffle(chunks, new Random(4));
		chunks = chunks.subList(0, Math.min(1500, chunks.size()));
		int conferidas = 0;
		Plano antes = PLANOS.get(0);
		for (int[] c : chunks) {
			Coluna[] cs = TerraplenagemDoTerminal.plano(r, c[0], c[1], colunasDaRodovia(r, c[0], c[1]));
			for (int i = 0; i < 256; i++) {
				int x = c[0] + (i & 15);
				int z = c[1] + (i >> 4);
				Coluna a = antes.get(x, z);
				Coluna b = cs == null ? null : cs[i];
				assertEquals(a == null, b == null, "a coluna " + x + "," + z + " mudou com a ordem");
				if (a != null) {
					assertEquals(a.nivel(), b.nivel());
					assertEquals(a.nucleo(), b.nucleo());
					assertEquals(a.distancia(), b.distancia(), 1e-12);
					assertEquals(a.naoAbaixoDe(), b.naoAbaixoDe());
					assertEquals(a.divisa(), b.divisa(), 1e-12);
					assertEquals(a.patio(), b.patio(), 1e-12);
					assertTrue(java.util.Arrays.equals(a.ruas(), b.ruas()), "os cones das ruas de fora mudaram com a ordem em " + x + "," + z);
					assertEquals(a.planta().terminal().metropole().semente(), b.planta().terminal().metropole().semente());
					conferidas++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a ordem dos chunks: %d colunas da obra conferidas em %d chunks, noutra instância e noutra ordem%n", conferidas,
				chunks.size());
		assertTrue(conferidas > 1000);
	}

	// ----------------------------------------------------------------------------------------- a regra do talude
	@Test
	void oAlvoDoTalude() {
		// no núcleo, o nível; no talude, o chão cru preso a ⌊d⌋ do nível; longe, o chão cru
		assertEquals(70, TerraplenagemDoTerminal.alvo(70, 0, 90));
		assertEquals(71, TerraplenagemDoTerminal.alvo(70, 1, 90));
		assertEquals(69, TerraplenagemDoTerminal.alvo(70, 1.9, 50));
		assertEquals(80, TerraplenagemDoTerminal.alvo(70, 10, 80));
		assertEquals(75, TerraplenagemDoTerminal.alvo(70, 5.5, 80));
		assertEquals(73, TerraplenagemDoTerminal.alvo(70, 20, 73));
		// no talude de uma rua de fora, o corte não desce do limite (o vão da ponte dela); o aterro não muda
		Coluna c = new Coluna(0, 0, null, 70, false, 2, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, null, 80);
		assertEquals(80, c.alvo(90));
		assertEquals(79, c.alvo(79));
		assertEquals(68, c.alvo(50));
		assertEquals(70, new Coluna(0, 0, null, 70, true, 0, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, null, 80).alvo(90));
		// a divisa de chão cru: longe dela, o talude; perto, a até ⌊e⌋ do chão; sem lugar para as duas rampas, a reta
		assertEquals(72, TerraplenagemDoTerminal.alvo(70, 2, 30, 90));
		assertEquals(90, TerraplenagemDoTerminal.alvo(70, 2, 0, 90));
		assertEquals(78, TerraplenagemDoTerminal.alvo(70, 2, 3, 90), "a reta: 90 + (70 − 90) · 3 / 5");
		assertEquals(54, TerraplenagemDoTerminal.alvo(70, 4, 1, 50), "a reta no aterro: 50 + 20 · 1 / 5");
		// a rua de fora: o cone de 45° do asfalto; além da rampa da Estrada, a reta do nível à beira dela; perto da ponte, o teto
		assertEquals(64, TerraplenagemDoTerminal.rua(80, 60, 82, 2, 60, 4), "no talude da rua, o cone");
		assertEquals(77, TerraplenagemDoTerminal.rua(80, 60, 82, 2, 60, 12), "a reta: 82 + (68 − 82) · 2 / 6");
		assertEquals(66, TerraplenagemDoTerminal.rua(66, 60, 82, 8, 60, 12), "dentro do cone, nada");
		assertEquals(64, TerraplenagemDoTerminal.rua(70, 60, 75, 3, 70, 2), "perto da ponte, o aterro não acorda a rampa");
		assertEquals(66, TerraplenagemDoTerminal.rua(70, 60, 75, 3, 70, 6), "e o teto sobe a 45° depois");
		// o teto perto do pátio: o chão fundo fica fundo (e encontra o da berma); o quase fundo sobe aos poucos; fora da faixa, a 45°
		assertEquals(61, TerraplenagemDoTerminal.tetoPertoDoPatio(80, 60, 5.0));
		assertEquals(75, TerraplenagemDoTerminal.tetoPertoDoPatio(80, 60, 20.5));
		assertEquals(68, TerraplenagemDoTerminal.tetoPertoDoPatio(80, 68, 12.0));
		assertEquals(70, TerraplenagemDoTerminal.tetoPertoDoPatio(80, 69, 12.0), "o quase fundo: 2 acima do fundo por bloco de chão");
		Coluna perto = new Coluna(0, 0, null, 80, false, 1, Double.POSITIVE_INFINITY, 5.0, null, Integer.MIN_VALUE);
		assertEquals(61, perto.alvo(60), "o chão fundo perto do pátio não acorda a rampa do trilho");
		assertEquals(79, perto.alvo(75), "o chão raso perto do pátio: o talude");
	}
}
