package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Rodovia;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Ferrovias.Patio;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais.Lado;
import com.devilsden.ruinas.povoado.Terminais.Terminal;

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
 *   LONGE_DO_POVOADO: a cidade e o chão aplainado dela até lá), o chão dos aeroportos (a cerca e a mistura) e, do lado do pátio
 *   (s ≥ 0), tudo que não é de um lado com fila (PlantaDoTerminal.podeTalude: o corpo do pátio e o lado sem carga).
 *
 * O TALUDE MORRE NAS DIVISAS (a revisão de 07/10/2026: antes ele só olhava a distância ao núcleo, e na divisa com quem fica de
 * fora sobrava um paredão de até 27 blocos, medido no chão de relevo; agora, nenhuma divisa ganha mais que 1 de degrau):
 * - a DIVISA DE CHÃO CRU (o chão ali fica como está): o miolo dos povoados, o chão dos aeroportos e o lado do pátio sem fila além
 *   do talude do trilho de fora (ALEM_DO_PATIO). A coluna a uma distância e dela fica a até ⌊e⌋ do próprio chão: na divisa, a
 *   obra encontra o chão que fica. Quando as duas rampas de 45° não se encontram (o desnível passa de ⌊d⌋ + ⌊e⌋), a RETA do
 *   nível, no núcleo, ao chão, na divisa (natural + (nível − natural) · e / (d + e)): mais íngreme que 45°, sem paredão (a planta
 *   não faz a frente que pediria mais que PlantaDoTerminal.DESNIVEL_DA_DIVISA por bloco perto da cidade);
 * - a RODOVIA OU RUA DE FORA (rua): a coluna a d_r da borda fica no cone de 45° do asfalto (a até d_r dele), ou onde já estava,
 *   se o chão já passava disso (o barranco da rua fica como era); se o cone do núcleo e o dela não se encontram além da rampa da
 *   Estrada, a reta do nível à beira da rampa. Assim a rampa da Estrada, até 8 da borda, nunca encontra um degrau. No talude
 *   dela, o talude do terminal vem antes e a rampa se assenta em cima; o corte ali nunca desce mais que Estrada.VAO_DA_PONTE + 1
 *   abaixo do asfalto (naoAbaixoDe), e o aterro, perto da ponte (o chão a mais de VAO_DA_PONTE + 1 abaixo: a Estrada não faz a
 *   rampa ali), nunca a acorda numa coluna e a deixa dormindo na vizinha;
 * - o PÁTIO: o corpo e o lado sem fila ficam com o talude do trilho (a mesma rampa de 45° do mesmo nível, H − 1, que se
 *   assenta em cima do talude do terminal: nas pontas dos para-choques e ao longo da via de carga). Mas o trilho não faz a rampa
 *   (nem a berma: o pontilhão) onde o chão está a mais de ATERRO_MAXIMO + 1 abaixo do nível, e uma coluna que a terraplenagem
 *   aterrasse acima disso ganharia a rampa inteira ao lado de uma que não ganhou (um degrau de até 11). Então, perto do pátio, o
 *   TETO DO ATERRO (tetoPertoDoPatio): o chão fundo fica fundo na faixa da rampa e encontra o chão da berma do pontilhão, o quase
 *   fundo sobe aos poucos, e o teto sobe a 45° para fora da faixa. Na frente de um terminal com a frente, nada disso: a planta não
 *   faz a frente no pontilhão (PlantaDoTerminal: a frente e o recuo); e, depois do último lote, o núcleo é só a faixa da rua de
 *   carga, longe da via de carga (o lote, encostado nela, tem a fundação do chão ao piso).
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
	/**
	 * Do lado do pátio sem fila, o chão fica cru a partir de isto além da berma do trilho de fora (o talude do trilho vai até
	 * PlanoDaFerrovia.TALUDE além dela): ali começa a divisa.
	 */
	static final int ALEM_DO_PATIO = PlanoDaFerrovia.TALUDE + 1;
	/** Até onde (além da borda) uma rodovia ou rua de fora prende o talude no cone do asfalto dela. */
	static final int ALCANCE_DA_RUA = MISTURA + Estrada.TALUDE;
	/**
	 * Até onde (além da berma) vale o teto do aterro perto do pátio (tetoPertoDoPatio): o teto do chão mais fundo que o talude
	 * aterra (DESNIVEL_MAXIMO e a MISTURA) chega ao nível antes disso.
	 */
	static final int PERTO_DO_PATIO = 48;
	/** O teto do chão quase fundo sobe isto por bloco de chão acima do fundo (proposta do agente). */
	static final int TETO_POR_BLOCO = 2;

	private TerraplenagemDoTerminal() {
	}

	/**
	 * O plano de uma coluna: o terminal, o nível (o y do topo do chão no núcleo), se é do núcleo e a distância até ele (0 no
	 * núcleo); a distância até a divisa de chão cru mais perto (o miolo de um povoado, o chão de um aeroporto, o lado do pátio
	 * sem fila; infinita se nenhuma); 'patio', o |lado| até o eixo da via do pátio mais perto (infinito longe dele); 'ruas', o
	 * cone de cada rodovia ou rua de fora perto, aos pares {o y do asfalto, a distância da borda arredondada para cima} (ou null);
	 * 'naoAbaixoDe', no talude de uma rodovia ou rua de fora, o corte não desce dali (o y do asfalto dela menos
	 * Estrada.VAO_DA_PONTE + 1: mais fundo, a Estrada veria um vão de ponte e não faria a rampa dela), ou Integer.MIN_VALUE. O
	 * alvo depende do chão que está na coluna (alvo).
	 */
	public record Coluna(int x, int z, PlantaDoTerminal planta, int nivel, boolean nucleo, double distancia, double divisa, double patio, int[] ruas,
			int naoAbaixoDe) {
		/** O y do topo do chão desta coluna, sendo 'natural' o de agora. */
		public int alvo(int natural) {
			if (this.nucleo) {
				return this.nivel;
			}
			int a = TerraplenagemDoTerminal.alvo(this.nivel, this.distancia, this.divisa, natural);
			if (this.ruas != null) {
				for (int i = 0; i < this.ruas.length; i += 2) {
					a = rua(a, natural, this.nivel, this.distancia, this.ruas[i], this.ruas[i + 1]);
				}
			}
			if (a > natural && this.patio - PlanoDaFerrovia.BERMA < PERTO_DO_PATIO) {
				a = Math.min(a, Math.max(natural, tetoPertoDoPatio(this.nivel, natural, this.patio)));
			}
			return a < natural ? Math.max(a, Math.min(natural, this.naoAbaixoDe)) : a;
		}
	}

	/** O topo do chão no talude, sem divisa: o natural, preso a até ⌊d · INCLINACAO⌋ do nível. */
	public static int alvo(int nivel, double distancia, int natural) {
		return alvo(nivel, distancia, Double.POSITIVE_INFINITY, natural);
	}

	/**
	 * O topo do chão no talude a 'distancia' do núcleo e a 'divisa' da divisa de chão cru: o natural preso a até ⌊d⌋ do nível (o
	 * talude de 45°), e a até ⌊e⌋ do próprio natural (o talude morre na divisa). Se as duas não cabem juntas (o desnível passa de
	 * ⌊d⌋ + ⌊e⌋), a reta do nível ao natural: natural + (nível − natural) · e / (d + e), que nunca passa do talude de 45°.
	 */
	public static int alvo(int nivel, double distancia, double divisa, int natural) {
		int folga = (int) Math.floor(distancia * INCLINACAO + 1e-9);
		int talude = Math.max(nivel - folga, Math.min(nivel + folga, natural));
		int falta = nivel - natural;
		if (divisa == Double.POSITIVE_INFINITY || Math.abs(falta) <= folga + (int) Math.floor(divisa * INCLINACAO + 1e-9)) {
			return talude;
		}
		return natural + (int) Math.round(falta * divisa / (distancia + divisa));
	}

	/**
	 * A divisa de uma rodovia ou rua de fora (o asfalto em 'asfalto', a coluna a 'borda' da borda dela, arredondada para cima como
	 * a Estrada): o alvo 'a' (do talude, já entre o natural e o nível) fica no cone de 45° do asfalto (a até 'borda' dele), ou
	 * entre o natural e o cone, se o natural já passava dele (o barranco da rua fica como era). Se o cone do núcleo e o da rua não
	 * se encontram (o desnível do nível ao asfalto passa de ⌊d⌋ + borda) além da rampa da Estrada (até Estrada.TALUDE da borda),
	 * a reta do nível, no núcleo, à beira da rampa, a Estrada.TALUDE do asfalto: mais íngreme que 45°, sem paredão (dentro da
	 * rampa, o cone: a Estrada prende o chão nele de qualquer jeito).
	 */
	static int rua(int a, int natural, int nivel, double distancia, int asfalto, int borda) {
		int baixo = Math.min(natural, asfalto - borda);
		int alto = Math.max(natural, asfalto + borda);
		if (a < baixo || a > alto) {
			int limite = Math.max(baixo, Math.min(alto, a));
			int folga = (int) Math.floor(distancia * INCLINACAO + 1e-9);
			if (borda <= Estrada.TALUDE || Math.abs(nivel - asfalto) <= folga + borda) {
				a = limite;
			} else {
				int beira = nivel > asfalto ? asfalto + Estrada.TALUDE : asfalto - Estrada.TALUDE;
				int reta = (int) Math.round(nivel + (beira - nivel) * distancia / (distancia + borda - Estrada.TALUDE));
				a = Math.max(Math.min(limite, a), Math.min(Math.max(limite, a), reta));
			}
		}
		// perto da ponte (o chão a mais de VAO_DA_PONTE + 1 abaixo do asfalto: a Estrada não faz a rampa ali), o aterro não acorda a
		// rampa: até VAO_DA_PONTE da borda, nunca acima de VAO_DA_PONTE + 2 abaixo do asfalto; depois, subindo a 45° (lá a rampa só
		// chega aonde o chão já está)
		if (asfalto - natural - 1 > Estrada.VAO_DA_PONTE) {
			int teto = asfalto - Estrada.VAO_DA_PONTE - 2 + Math.max(0, borda - Estrada.VAO_DA_PONTE);
			a = Math.min(a, Math.max(natural, teto));
		}
		return a;
	}

	/**
	 * O chão desta coluna é FUNDO perto do pátio? O chão a mais de ATERRO_MAXIMO + 1 abaixo do nível: ali o trilho não faz a rampa
	 * (Trilhos.leito, no talude) e, na seção, não faz a berma (o pontilhão).
	 */
	static boolean fundoPertoDoPatio(int nivel, int natural) {
		return nivel - 1 - natural > PlanoDaFerrovia.ATERRO_MAXIMO;
	}

	/**
	 * O TETO DO ATERRO PERTO DO PÁTIO, a |lado| 'patio' do eixo da via mais perto (d = ⌈|lado| − BERMA⌉): a rampa do trilho só
	 * acorda no chão a até ATERRO_MAXIMO + 1 abaixo do nível, e então sobe a coluna inteira até nível − d; o aterro do terminal que
	 * acordasse a rampa numa coluna e não na vizinha deixaria um degrau de até 11. Então:
	 * - o chão FUNDO fica fundo: até ATERRO_MAXIMO + 2 abaixo do nível na faixa da rampa (d até ATERRO_MAXIMO: a rampa não acorda),
	 *   e a até ⌊|lado| − BERMA⌋ do próprio chão (a berma do pontilhão fica no chão fundo, e a vizinha dela encontra esse chão);
	 * - o chão quase fundo (até 6 acima disso) sobe aos poucos: o teto sobe TETO_POR_BLOCO por bloco de chão acima do fundo, e o
	 *   degrau entre a coluna fundo e a quase funda fica em até TETO_POR_BLOCO;
	 * - além da faixa da rampa, o teto sobe a 45° com d (lá a rampa só chega aonde o chão já está), até o nível.
	 * Na frente de um terminal com a frente (s < 0), nada disso: a planta confere que a frente não fica no pontilhão.
	 */
	static int tetoPertoDoPatio(int nivel, int natural, double patio) {
		int d = (int) Math.ceil(patio - PlanoDaFerrovia.BERMA - 1e-6);
		int fundo = nivel - 2 - PlanoDaFerrovia.ATERRO_MAXIMO;
		int sobe = Math.max(0, d - PlanoDaFerrovia.ATERRO_MAXIMO);
		if (fundoPertoDoPatio(nivel, natural)) {
			return Math.min(fundo, natural + (int) Math.floor(patio - PlanoDaFerrovia.BERMA + 1e-9)) + sobe;
		}
		return fundo + sobe + TETO_POR_BLOCO * (natural - fundo);
	}

	/**
	 * O plano do chunk de canto (x0, z0): para cada coluna (o índice lz · 16 + lx), o que a terraplenagem faz nela, ou null; null
	 * no lugar da lista se nada. 'colunasDaRodovia' é a rodovia (ou a rua) de cada coluna, a mesma da Estrada (Estrada.colunas, na
	 * forma do PlanoDaFerrovia: Trilhos.converter), ou null.
	 */
	public static Coluna[] plano(Rodovias rodovias, int x0, int z0, Rodovia[] colunasDaRodovia) {
		List<PlantaDoTerminal> terminais = new ArrayList<>();
		// o núcleo passa até 9 do fim da faixa reservada (o fim da rua de carga e a borda dela, PlantaDoTerminal.BORDA_DA_RUA): a
		// folga cobre isso e a MISTURA
		for (PlantaDoTerminal p : rodovias.terminaisPerto(x0, z0, x0 + 15, z0 + 15, MISTURA + 12)) {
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
		List<PlantaDoAeroporto> aeroportos = rodovias.aeroportos().perto(x0, z0, x0 + 15, z0 + 15, MISTURA);
		RuasDeFora ruas = new RuasDeFora(rodovias, x0, z0, proprias);
		List<ViasDoPatio> patios = new ArrayList<>();
		for (PlantaDoTerminal p : terminais) {
			patios.add(new ViasDoPatio(p.terminal().patio(), x0, z0));
		}
		Coluna[] saida = new Coluna[256];
		boolean algum = false;
		for (int lz = 0; lz < 16; lz++) {
			for (int lx = 0; lx < 16; lx++) {
				int x = x0 + lx;
				int z = z0 + lz;
				int dono = -1;
				double d = Double.POSITIVE_INFINITY;
				for (int k = 0; k < terminais.size(); k++) {
					double dp = terminais.get(k).distanciaAoNucleo(x, z);
					if (dp < d) {
						d = dp;
						dono = k;
					}
				}
				if (dono < 0 || d > MISTURA || naSecaoDeUmTrilho(trilhos, janelas, x, z)) {
					continue;
				}
				PlantaDoTerminal p = terminais.get(dono);
				boolean nucleo = d == 0;
				int naoAbaixoDe = Integer.MIN_VALUE;
				double divisa = Double.POSITIVE_INFINITY;
				double patio = Double.POSITIVE_INFINITY;
				int[] cones = null;
				if (!nucleo) {
					if (!p.podeTalude(x, z) || noMiolo(povoados, x, z) || noAeroporto(aeroportos, x, z)) {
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
					divisa = Math.min(ladoDoPatio(p, x, z) - 1, Math.min(doMiolo(povoados, x, z), doAeroporto(aeroportos, x, z)));
					// o teto perto do pátio: só fora da frente de um terminal com a frente (lá a planta confere o pontilhão)
					patio = p.frente() && p.terminal().local(x, z)[0] < 0 ? Double.POSITIVE_INFINITY : patios.get(dono).lado(x, z);
					cones = ruas.cones(x, z);
				}
				saida[lz * 16 + lx] = new Coluna(x, z, p, p.nivel(), nucleo, d, divisa, patio, cones, naoAbaixoDe);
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

	/**
	 * A distância (blocos) da coluna, fora do miolo, até a divisa dele (o círculo raio + LONGE_DO_POVOADO): de 0 a 1 na vizinha
	 * de uma coluna do miolo, onde o talude já não mexe no chão.
	 */
	static double doMiolo(List<Povoado> povoados, int x, int z) {
		double e = Double.POSITIVE_INFINITY;
		for (Povoado no : povoados) {
			e = Math.min(e, no.distancia(x + 0.5, z + 0.5) - no.raio() - LONGE_DO_POVOADO);
		}
		return e;
	}

	/** A distância até o chão de um aeroporto (a mistura dele), como a do miolo. */
	static double doAeroporto(List<PlantaDoAeroporto> aeroportos, int x, int z) {
		double e = Double.POSITIVE_INFINITY;
		for (PlantaDoAeroporto a : aeroportos) {
			e = Math.min(e, a.sitio().distanciaACerca(x + 0.5, z + 0.5) - Aeroportos.MISTURA);
		}
		return e;
	}

	/**
	 * A distância (blocos, de centro a centro de coluna) até o lado do pátio sem fila onde o chão fica cru: do lado σ sem fila,
	 * s ≥ 0 e σ·t a partir de ALEM_DO_PATIO além da berma do trilho de fora (a borda da testa: Terminal.testaDe e testaAte). O
	 * canto mais perto do quadrante, em (s, t) (o terminal é cardinal): 0 dentro dele, 1 na vizinha; infinita se os dois lados
	 * têm fila. A divisa fica a meio caminho (a distância menos 1, como a do miolo).
	 */
	public static double ladoDoPatio(PlantaDoTerminal p, int x, int z) {
		Terminal t = p.terminal();
		int[] st = t.local(x, z);
		double e = Double.POSITIVE_INFINITY;
		for (int sigma : new int[] {1, -1}) {
			boolean comFila = false;
			for (int i = 0; i < t.lados().size(); i++) {
				Lado l = t.lados().get(i);
				comFila |= l.sigma() == sigma && !p.fila(i).isEmpty();
			}
			if (comFila) {
				continue;
			}
			int borda = sigma > 0 ? t.testaAte() : -t.testaDe();
			int ds = Math.max(0, -st[0]);
			int dt = Math.max(0, borda + ALEM_DO_PATIO - sigma * st[1]);
			e = Math.min(e, Math.hypot(ds, dt));
		}
		return e;
	}

	/** As vias do pátio do terminal (a principal, as laterais e as de carga, todas em H) perto do chunk: o |lado| até a mais perto. */
	private static final class ViasDoPatio {
		private final List<Trilho> vias = new ArrayList<>();
		private final List<int[]> janelas = new ArrayList<>();

		ViasDoPatio(Patio patio, int x0, int z0) {
			List<Trilho> todas = new ArrayList<>();
			todas.add(patio.principal());
			todas.addAll(patio.vias());
			todas.addAll(patio.cargas());
			for (Trilho t : todas) {
				int[] j = Povoados.indicesPerto(t.trecho(), x0, z0, x0 + 15, z0 + 15, PlanoDaFerrovia.BERMA + PERTO_DO_PATIO + Povoados.PASSO);
				if (j != null) {
					this.vias.add(t);
					this.janelas.add(j);
				}
			}
		}

		/** O menor |lado| da coluna (x, z) até o eixo de uma via do pátio (infinito se nenhuma perto do chunk). */
		double lado(int x, int z) {
			double menor = Double.POSITIVE_INFINITY;
			for (int i = 0; i < this.vias.size(); i++) {
				int[] j = this.janelas.get(i);
				Posicao p = Povoados.posicao(this.vias.get(i).trecho(), x + 0.5, z + 0.5, j[0], j[1]);
				if (p != null) {
					menor = Math.min(menor, Math.abs(p.lado()));
				}
			}
			return menor;
		}
	}

	/**
	 * As rodovias e as ruas de fora perto do chunk (até ALCANCE_DA_RUA além da borda): as do Rodovias.trechosPerto, menos as do
	 * próprio terminal, as ferrovias e as ruas de dentro do miolo de um povoado (as duas pontas nele: a divisa do miolo cuida do
	 * chão em volta delas), cada uma só no pedaço de pé (Rodovias.faixaConstruida, como a Estrada).
	 */
	private static final class RuasDeFora {
		private final List<Trecho> trechos = new ArrayList<>();
		private final List<int[]> janelas = new ArrayList<>();
		private final List<double[]> dePe = new ArrayList<>();
		private final Greide greide;

		RuasDeFora(Rodovias rodovias, int x0, int z0, Set<Long> proprias) {
			this.greide = rodovias.greide();
			int m = ALCANCE_DA_RUA;
			Set<Long> vistos = new HashSet<>();
			for (Trecho t : rodovias.trechosPerto(x0 - m, z0 - m, x0 + 15 + m, z0 + 15 + m)) {
				if (t.ferrovia() || proprias.contains(t.semente()) || !vistos.add(t.semente())) {
					continue;
				}
				int[] j = Povoados.indicesPerto(t, x0, z0, x0 + 15, z0 + 15, m + t.via().borda + Povoados.PASSO);
				if (j == null) {
					continue;
				}
				this.trechos.add(t);
				this.janelas.add(j);
				this.dePe.add(rodovias.faixaConstruida(t, x0, z0, x0 + 15, z0 + 15));
			}
		}

		/** Os cones das ruas de fora na coluna (x, z): {o y do asfalto, a distância da borda} aos pares, ou null se nenhum. */
		int[] cones(int x, int z) {
			int[] saida = null;
			for (int i = 0; i < this.trechos.size(); i++) {
				Trecho t = this.trechos.get(i);
				int[] j = this.janelas.get(i);
				Posicao p = Povoados.posicao(t, x + 0.5, z + 0.5, j[0], j[1]);
				double[] pe = this.dePe.get(i);
				if (p == null || pe != null && (p.estacao() < pe[0] || p.estacao() > pe[1])) {
					continue;
				}
				double a = Math.abs(p.lado());
				if (a < t.via().borda || a > t.via().borda + ALCANCE_DA_RUA) {
					continue;
				}
				int[] par = {(int) Math.floor(this.greide.altura(t, p.estacao())), (int) Math.ceil(a - t.via().borda + 1e-6)};
				if (saida == null) {
					saida = par;
				} else {
					int[] mais = new int[saida.length + 2];
					System.arraycopy(saida, 0, mais, 0, saida.length);
					mais[saida.length] = par[0];
					mais[saida.length + 1] = par[1];
					saida = mais;
				}
			}
			return saida;
		}
	}
}
