package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Rodovia;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A TERRAPLENAGEM DO TERMINAL DE CARGA (07/10/2026, a conta pura; quem escreve no mundo é o ChaoDoTerminal). O porquê: no jogo
 * (o /dd ferrovia carga do mundo teste_m4j, 7 centros), a fila de galpões parava no primeiro lote cujo chão cru passava de 4
 * blocos do piso, e 12 de 19 terminais ficaram sem galpão (1,0 galpão por terminal; a cota pede de 1 a 9): sem galpão, a proporção do
 * dono ("a cada 10 galpões de estoque, 2 trens e 2 maquinários") não dava trem nem máquina. Como o chão aplainado da metrópole
 * (Terraplenagem, M3c3) e o chão do aeroporto (ChaoDoAeroporto, M4A1d), o terminal agora corta e aterra o chão:
 * - o NÚCLEO (PlantaDoTerminal.nucleo: os lotes, a rua de carga, a testa e a rua J→K, até o cais) fica no nível do terminal,
 *   H − 1 (o y do bloco do topo do chão: o piso dos lotes em H fica em cima dele e o asfalto das ruas, em H − 1, no lugar dele);
 * - fora dele, o TALUDE: a coluna a uma distância d do núcleo fica a até ⌊d · INCLINACAO⌋ do nível (45°, a rampa da rodovia e
 *   do trilho); onde o chão cru já cabe nisso, nada muda. Até MISTURA blocos do núcleo; depois, o chão cru;
 * - quem tem obra própria fica de fora: a seção de todo trilho (a coroa, o ombro e a berma: o pátio, a via de carga, as
 *   linhas; nunca se cava debaixo do lastro), e, no talude, a faixa das rodovias e das ruas que não são do terminal (a pista, a
 *   calçada, o acostamento: nunca se cava debaixo de uma rua; a rua da cidade, E→J, também), o miolo dos povoados (até raio +
 *   LONGE_DO_POVOADO: a cidade e o chão aplainado dela até lá), o chão dos aeroportos (a cerca e a mistura) e o corpo do pátio e
 *   o lado sem carga (PlantaDoTerminal.podeTalude: o pátio fica com o talude do trilho);
 * - no talude de uma rodovia ou rua de fora (até 8 além da borda dela), o talude do terminal vem antes e a rampa dela se assenta
 *   em cima (a Estrada prende o chão a 45° do asfalto); o corte ali nunca desce mais que Estrada.VAO_DA_PONTE + 1 abaixo do
 *   asfalto (mais fundo, a Estrada veria um vão de ponte e não faria a rampa: a beira da pista viraria um barranco).
 * Tudo sai da planta (que fixa as alturas: a crítica 3.2) e das contas puras do Rodovias; o mundo só entra no ChaoDoTerminal, na
 * própria coluna (o chão de verdade, com as crateras e as ravinas). A ordem dos chunks não muda nada: cada coluna depende só da
 * conta e do que já estava nela.
 */
public final class TerraplenagemDoTerminal {
	/** O talude sobe ou desce isto por bloco andado para fora do núcleo (45°, a rampa da rodovia e do trilho). */
	public static final double INCLINACAO = 1;
	/**
	 * Até onde o talude vai, além do núcleo (blocos). Proposta do agente: o desnível de um lote vai até 24 (DESNIVEL_MAXIMO), e o
	 * chão em volta, mais; medido no chão de relevo (TerraplenagemDoTerminalTest), com 48 nenhum degrau de mais de 1 sobra na
	 * borda do talude (com 32, 130 de 28.491 vizinhas, até 12).
	 */
	public static final int MISTURA = 48;
	/** O miolo de cada povoado (até raio + isto do centro) nunca recebe o talude: a cidade e o chão aplainado dela. */
	public static final int LONGE_DO_POVOADO = 8;

	private TerraplenagemDoTerminal() {
	}

	/**
	 * O plano de uma coluna: o terminal, o nível (o y do topo do chão no núcleo), se é do núcleo e a distância até ele (0 no
	 * núcleo); 'naoAbaixoDe', no talude de uma rodovia ou rua de fora, o corte não desce dali (o y do asfalto dela menos
	 * Estrada.VAO_DA_PONTE + 1: mais fundo, a Estrada veria um vão de ponte e não faria a rampa dela), ou Integer.MIN_VALUE. O alvo
	 * depende do chão que está na coluna (alvo).
	 */
	public record Coluna(int x, int z, PlantaDoTerminal planta, int nivel, boolean nucleo, double distancia, int naoAbaixoDe) {
		/** O y do topo do chão desta coluna, sendo 'natural' o de agora. */
		public int alvo(int natural) {
			if (this.nucleo) {
				return this.nivel;
			}
			int a = TerraplenagemDoTerminal.alvo(this.nivel, this.distancia, natural);
			return a < natural ? Math.max(a, Math.min(natural, this.naoAbaixoDe)) : a;
		}
	}

	/** O topo do chão no talude: o natural, preso a até ⌊d · INCLINACAO⌋ do nível. */
	public static int alvo(int nivel, double distancia, int natural) {
		int folga = (int) Math.floor(distancia * INCLINACAO + 1e-9);
		return Math.max(nivel - folga, Math.min(nivel + folga, natural));
	}

	/**
	 * O plano do chunk de canto (x0, z0): para cada coluna (o índice lz · 16 + lx), o que a terraplenagem faz nela, ou null; null
	 * no lugar da lista se nada. 'colunasDaRodovia' é a rodovia (ou a rua) de cada coluna, a mesma da Estrada (Estrada.colunas, na
	 * forma do PlanoDaFerrovia: Trilhos.converter), ou null.
	 */
	public static Coluna[] plano(Rodovias rodovias, int x0, int z0, Rodovia[] colunasDaRodovia) {
		List<PlantaDoTerminal> terminais = new ArrayList<>();
		// o núcleo passa até 5 do fim da faixa reservada (o fim da rua de carga e a borda dela): a folga cobre isso e a MISTURA
		for (PlantaDoTerminal p : rodovias.terminaisPerto(x0, z0, x0 + 15, z0 + 15, MISTURA + 8)) {
			if (perto(p, x0, z0)) {
				terminais.add(p);
			}
		}
		if (terminais.isEmpty()) {
			return null;
		}
		// as ruas do próprio terminal: o talude passa por elas (estão no nível dele); as outras ficam de fora
		Set<Long> proprias = new HashSet<>();
		for (PlantaDoTerminal p : terminais) {
			for (Trecho r : p.ruas()) {
				proprias.add(r.semente());
			}
		}
		List<Trilho> trilhos = rodovias.ferrovias().trilhosPerto(x0, z0, x0 + 15, z0 + 15, PlanoDaFerrovia.BERMA + 2);
		int[][] janelas = new int[trilhos.size()][];
		for (int i = 0; i < trilhos.size(); i++) {
			janelas[i] = Povoados.indicesPerto(trilhos.get(i).trecho(), x0, z0, x0 + 15, z0 + 15, PlanoDaFerrovia.BERMA + Povoados.PASSO);
		}
		List<Povoado> povoados = new ArrayList<>(rodovias.povoados().nosPerto(x0 + 8, z0 + 8, 1));
		for (PlantaDoTerminal p : terminais) {
			povoados.add(p.terminal().metropole());
		}
		List<PlantaDoAeroporto> aeroportos = rodovias.aeroportos().perto(x0, z0, x0 + 15, z0 + 15, 0);
		Coluna[] saida = new Coluna[256];
		boolean algum = false;
		for (int lz = 0; lz < 16; lz++) {
			for (int lx = 0; lx < 16; lx++) {
				int x = x0 + lx;
				int z = z0 + lz;
				PlantaDoTerminal dono = null;
				double d = Double.POSITIVE_INFINITY;
				for (PlantaDoTerminal p : terminais) {
					double dp = p.distanciaAoNucleo(x, z);
					if (dp < d) {
						d = dp;
						dono = p;
					}
				}
				if (dono == null || d > MISTURA || naSecaoDeUmTrilho(trilhos, janelas, x, z)) {
					continue;
				}
				boolean nucleo = d == 0;
				int naoAbaixoDe = Integer.MIN_VALUE;
				if (!nucleo) {
					if (!dono.podeTalude(x, z) || noMiolo(povoados, x, z) || noAeroporto(aeroportos, x, z)) {
						continue;
					}
					// a rodovia ou a rua de fora: a faixa dela fica; no talude dela, o talude do terminal vem antes e a rampa dela
					// (Estrada.talude) se assenta em cima, sem o corte descer a ponto de ela virar ponte
					Rodovia r = colunasDaRodovia == null ? null : colunasDaRodovia[lz * 16 + lx];
					if (r != null && !proprias.contains(r.trecho().semente())) {
						if (Math.abs(r.lado()) < r.borda()) {
							continue;
						}
						naoAbaixoDe = (int) Math.floor(r.altura()) - Estrada.VAO_DA_PONTE - 1;
					}
				}
				saida[lz * 16 + lx] = new Coluna(x, z, dono, dono.nivel(), nucleo, d, naoAbaixoDe);
				algum = true;
			}
		}
		return algum ? saida : null;
	}

	/** Algum retângulo do núcleo do terminal fica a até MISTURA do chunk? */
	private static boolean perto(PlantaDoTerminal p, int x0, int z0) {
		for (int[] r : p.nucleo()) {
			if (r[0] - MISTURA <= x0 + 15 && r[2] + MISTURA >= x0 && r[1] - MISTURA <= z0 + 15 && r[3] + MISTURA >= z0) {
				return true;
			}
		}
		return false;
	}

	/** A coluna fica na seção de um trilho (a coroa, o ombro ou a berma: |lado| até PlanoDaFerrovia.BERMA)? */
	static boolean naSecaoDeUmTrilho(List<Trilho> trilhos, int[][] janelas, int x, int z) {
		for (int i = 0; i < trilhos.size(); i++) {
			if (janelas[i] == null) {
				continue;
			}
			Posicao p = Povoados.posicao(trilhos.get(i).trecho(), x + 0.5, z + 0.5, janelas[i][0], janelas[i][1]);
			if (p != null && Math.abs(p.lado()) <= PlanoDaFerrovia.BERMA) {
				return true;
			}
		}
		return false;
	}

	/** A coluna fica no miolo de um povoado (a menos de raio + LONGE_DO_POVOADO do centro)? */
	private static boolean noMiolo(List<Povoado> povoados, int x, int z) {
		for (Povoado no : povoados) {
			if (no.distancia(x + 0.5, z + 0.5) < no.raio() + LONGE_DO_POVOADO) {
				return true;
			}
		}
		return false;
	}

	/** A coluna é do chão de um aeroporto (a cerca ou a mistura)? */
	private static boolean noAeroporto(List<PlantaDoAeroporto> aeroportos, int x, int z) {
		for (PlantaDoAeroporto a : aeroportos) {
			if (a.noChao(x, z)) {
				return true;
			}
		}
		return false;
	}
}
