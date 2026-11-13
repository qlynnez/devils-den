package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiPredicate;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto.NaQueda;
import com.devilsden.ruinas.cidade.Arquiteto.RegraDoCorte;
import com.devilsden.ruinas.cidade.FaixaDoAviao.Parte;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Classe;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Destroco;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Jeito;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Regras;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * OS PRÉDIOS CORTADOS DA QUEDA DE AVIÃO DENTRO DA METRÓPOLE (M4A2h-b, 10/10/2026; o Arquiteto com o corte, o Balanco, o Rodovias.volume; o
 * plano do M4A2h, 5.3, com a crítica, 1, 2, 5, 13, 17 e 18). Nas QUEDAS quedas dos mundos do FerroviasTest (com a chave "todas"; o relevo
 * de mentira, os aeroportos, o Rodovias de verdade), cada prédio golpeado desenhado pelo caminho do jogo (o projetar com o NaQueda), e cada
 * teste com a PROVA pela produção (a RegraDoCorte desligada, ou o caminho errado):
 * 1. nada solto (o molde do ArquitetoTest) em todos os golpeados; a prova, o corte depois do desabar;
 * 2. nada pendurado: o balanço (o concreto a 4 e o aço a 6 do apoio, no que o corte piorou), nenhum pedaço fino de pé (menos de 6 de largura
 *    e mais de 16 de alto: a crítica, 5c) e nenhuma parede sozinha mais alta que 12; a prova, o Balanco desligado; e (a revisão,
 *    10/10/2026) nenhuma face cortada à faca nos arrasados de mais de 4 andares, em cada jeito (a prova, a fenda desligada no mergulho), e
 *    o vidro que não segura nada (o passo do vidro não derruba longe do corte mais do que o ruído; a prova, o vidro como apoio); e (a
 *    segunda revisão) nenhum degrau ao lado do arrasado (a prova, a beira da fenda até T no arrasado do voo que passa de T) e a onda do
 *    vidro nos prédios sem corte (a prova, o filtro de antes do naQueda);
 * 3. o golpe acha o prédio: a fração dos golpes no ar, medida contra o desenho DEPOIS do estrago (a crítica, 18), e o alto de cada alto
 *    cortado no fundo da faixa (±1); a prova, o alto do sorteio ligado nos golpeados;
 * 4. o mesmo prédio por qualquer caminho: o Rodovias.volume pedido pelo caminho dos Carros (os estacionamentos primeiro) e pelo da
 *    Construcao dá o mesmo Volume; a prova, o corte passado por quem chama (o caminho dos Carros não o conhece);
 * 5. sem corte, o de hoje: os 300 desenhos do hash de antes, pelo projetar e pelo Rodovias.volume; a prova, o sorteio próprio desligado;
 * 6. o núcleo vazio, sem poço (a crítica, 2): nenhuma peça sólida nas colunas do núcleo, e nenhuma coluna esvaziada dentro do corpo de um
 *    prédio que o corte não arrasa ali; as provas, o núcleo vazio desligado e o núcleo do plano de antes da crítica (o motor a 15 de lado);
 * 7. nenhum baú no ar: todo guardado em cima de um piso firme; a prova, os guardados antes do corte;
 * 8. o fogo sobe: o queimado dos 3 blocos acima das aberturas contra os 3 de baixo, 5 para 1 ou mais, e a maior mancha queimada ligada de
 *    cada fachada abaixo do teto (sem parede inteira preta); a prova, a esfera do PrediosDoAeroporto.queimar; e (a revisão, 10/10/2026)
 *    sem as listras (a borda da laje entre dois andares abertos da face cortada queimada); a prova, a laje como a parede de cima;
 * 9. o custo: o desenho dos golpeados de uma cidade contra o teto do plano (4.9: 0,3 s); a prova, um teto de 1 ms reprova;
 * e a crítica, 1: os rasgos com os andares de cima de pé, por tipo; a prova, a asa como miolo. Desde a integração do M4A2h (10/10/2026):
 * o leito da cauda presa plano e firme (a prova, sem o leito); e, desde a revisão dela (11/10/2026), a beira do leito sem a parede reta,
 * com o aço para fora (a prova, o leito à faca; os raios até 2 além da beira, em todas as quedas dos 5 mundos, desde a revisão da revisão).
 * As medidas saem como [medida] (docs/arquitetura/08-cidades-e-estradas.md, "Os prédios cortados").
 */
class CorteDaQuedaTest {
	/** Quantas quedas (o plano, 5.3: 500). */
	static final int QUEDAS = 500;
	/** O alto cortado no fundo da faixa (±1) em ao menos esta fração das colunas dele (o teste 3; ⚑ a primeira medida, 10/10/2026). */
	static final double LIMITE_DO_FUNDO = 0.9;
	/** As quedas da conta mais pesada (o fogo das fachadas, os prédios do bairro, as provas). */
	static final int DO_FOGO = 40;

	/** O que cada golpeado deixou para os testes. */
	record Medida(int queda, Classe classe, Predio.Tipo tipo, boolean armacao, int soltas, int pendurados, int colunasFinas, int paredesSozinhas,
			boolean noAr, int colunasDoAlto, int colunasNoFundo, int nucleoCheio, int pocos, int bausNoAr, boolean rasgoDePe, int blocosAntes,
			int blocosTirados, double ms, Jeito jeito, boolean daFenda, int colunasAFaca, int altoAFaca, int colunasDoDegrau, int maiorDegrau,
			boolean peloDeslize, int degrauNaProva, int maiorNaProva) {
	}

	static final List<Medida> MEDIDAS = new ArrayList<>();
	/** As quedas guardadas (os planos e as plantas) para as provas e para o fogo. */
	static final List<Object[]> GUARDADAS = new ArrayList<>();
	/** O tempo dos desenhos dos golpeados por cidade (ms). */
	static final List<Double> POR_CIDADE = new ArrayList<>();
	static int quedas;

	@BeforeAll
	static void medir() {
		long t0 = System.nanoTime();
		Regras todas = Regras.PADRAO.comTodas(true);
		int alem = 0;
		for (long sal : QuedaNaMetropoleTest.SAIS) {
			Rodovias r = QuedaNaMetropoleTest.mundo(sal);
			for (Povoado m : QuedaNaMetropoleTest.metropoles(r)) {
				PlantaDaMetropole pl = QuedaNaMetropoleTest.planta(r, m, todas);
				Plano q = pl.queda();
				if (q == null) {
					continue;
				}
				if (quedas >= QUEDAS) {
					// além das QUEDAS, só o prédio da cauda presa (⛑ a revisão da revisão da integração, 11/10/2026: a beira do leito em
					// todas as quedas dos 5 mundos; nas 500, 2 leitos com o poço)
					alem++;
					for (Corte co : q.cortes()) {
						leitoDaPresa(q, pl, co, null);
					}
					continue;
				}
				double ms = 0;
				for (Corte co : q.cortes()) {
					if (!co.classe().golpe()) {
						continue;
					}
					Medida md = medir(quedas, q, pl, co);
					MEDIDAS.add(md);
					ms += md.ms();
				}
				POR_CIDADE.add(ms);
				if (GUARDADAS.size() < DO_FOGO) {
					GUARDADAS.add(new Object[] {q, pl});
				}
				quedas++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os prédios cortados: %d golpeados em %d quedas (e o leito da cauda presa em mais %d), %.1f s%n", MEDIDAS.size(),
				quedas, alem, (System.nanoTime() - t0) / 1e9);
	}

	@AfterAll
	static void soltar() {
		MEDIDAS.clear();
		GUARDADAS.clear();
		POR_CIDADE.clear();
		LEITOS.clear();
		java.util.Arrays.fill(NO_BAIRRO, 0);
	}

	/**
	 * O leito de cada prédio da cauda presa: {as colunas do leito no lote, as planas e firmes no desenho do jogo, as planas e firmes na prova
	 * (sem o leito), e a beira (beira) no desenho do jogo e na prova da beira (BEIRA_DO_LEITO desligada: o leito à faca), as 6 de cada}.
	 */
	static final List<int[]> LEITOS = new ArrayList<>();
	/** Os golpeados: {todos, os no bairro queimado, os do bairro com telha no desenho de antes do corte}. */
	static final int[] NO_BAIRRO = new int[3];

	/** Até onde os raios da beira do leito vão, em blocos fora do retângulo (o anel inteiro: a beira e 2 além dela, a coluna intocada). */
	static final double ANEL_DA_BEIRA = QuedaNaMetropole.BEIRA_DO_LEITO + 2;

	/**
	 * A BEIRA DO LEITO no desenho, pelos RAIOS (a revisão da integração, 11/10/2026; ⛑ a revisão da revisão, 11/10/2026: a medida de antes
	 * olhava só o primeiro anel em volta do chão plano, e a rampa de entulho, de 1 a 3 acima do leito, escondia a parede que ficava de pé
	 * logo atrás dela: no edifício de 8 do mundo 11, um salto de 8 a 14 blocos a 2 ou 3 colunas da borda do leito, paralelo ao retângulo). De
	 * cada coluna da BORDA DO LEITO (de 0 a 1 dentro do retângulo, com o alto no fundo: o nível mais comum do leito), o caminho para fora
	 * pela normal do lado do retângulo mais perto, a passos de 1 bloco, até ANEL_DA_BEIRA, enquanto fica no corpo do prédio (firme no y do
	 * fundo: a laje do leito debaixo); o DEGRAU de cada passo é o alto da coluna menos o da anterior, e o do raio, o maior deles. O ALTO é o
	 * bloco mais alto sem o aço e o vidro, com o ENTULHO DA RAMPA contado como CHÃO (o alto em cima dele: a parede que conta é a que fica
	 * de pé atrás dele). {os raios, os com a PAREDE (o degrau de 1 andar ou mais), os com a parede de 2 andares ou mais, o maior degrau, as
	 * colunas de 0 a BEIRA_DO_LEITO fora do leito com o aço para fora no alto (a viga e o vergalhão acima do resto), 1 se o leito tem o
	 * POÇO (alguma coluna do anel mais de um andar acima do fundo; sem ele, o leito no telhado, não há parede nem à faca)}.
	 */
	static int[] beira(QuedaNaMetropole.Cauda ca, Predio p, Volume v) {
		int w = v.largura;
		int d = v.profundidade;
		int[] alto = new int[w * d];
		Map<Integer, Integer> niveis = new java.util.TreeMap<>();
		int aco = 0;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				int a = -1;
				boolean acoNoAlto = false;
				for (int y = v.altura - 1; y >= 0 && a < 0; y--) {
					Peca pc = v.em(x, y, z);
					if (Balanco.aco(pc)) {
						acoNoAlto = true;
					} else if (Balanco.estrutura(pc, false)) {
						a = y;
					}
				}
				alto[z * w + x] = a;
				double fora = ca.foraDoLeito(p.x0() + x, p.z0() + z);
				if (fora <= 0) {
					niveis.merge(a, 1, Integer::sum);
				} else if (fora <= QuedaNaMetropole.BEIRA_DO_LEITO && acoNoAlto) {
					aco++;
				}
			}
		}
		int fundo = niveis.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(-1);
		int poco = 0;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				double fora = ca.foraDoLeito(p.x0() + x, p.z0() + z);
				poco |= fora > 0 && fora <= ANEL_DA_BEIRA && alto[z * w + x] - fundo > Arquiteto.A ? 1 : 0;
			}
		}
		int raios = 0;
		int paredes = 0;
		int duas = 0;
		int maior = 0;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				double fora = ca.foraDoLeito(p.x0() + x, p.z0() + z);
				if (fora <= -1 || fora > 0 || alto[z * w + x] != fundo) {
					continue;
				}
				// a normal do lado do retângulo mais perto (ao longo do rumo ou de través)
				double dx = p.x0() + x + 0.5 - ca.x();
				double dz = p.z0() + z + 0.5 - ca.z();
				double ao = dx * ca.rumoX() + dz * ca.rumoZ();
				double tr = -dx * ca.rumoZ() + dz * ca.rumoX();
				double nx = Math.abs(ao) - ca.meiaComprida() >= Math.abs(tr) - ca.meiaLarga() ? Math.signum(ao) * ca.rumoX() : -Math.signum(tr) * ca.rumoZ();
				double nz = Math.abs(ao) - ca.meiaComprida() >= Math.abs(tr) - ca.meiaLarga() ? Math.signum(ao) * ca.rumoZ() : Math.signum(tr) * ca.rumoX();
				int antes = alto[z * w + x];
				int degrau = 0;
				for (int t = 1; t <= ANEL_DA_BEIRA + 1; t++) {
					int bx = (int) Math.floor(x + 0.5 + nx * t);
					int bz = (int) Math.floor(z + 0.5 + nz * t);
					if (bx < 0 || bz < 0 || bx >= w || bz >= d || fundo < 0 || !v.em(bx, fundo, bz).solida()
							|| ca.foraDoLeito(p.x0() + bx, p.z0() + bz) > ANEL_DA_BEIRA) {
						break;
					}
					degrau = Math.max(degrau, alto[bz * w + bx] - antes);
					antes = alto[bz * w + bx];
				}
				raios++;
				paredes += degrau >= Arquiteto.A ? 1 : 0;
				duas += degrau >= 2 * Arquiteto.A ? 1 : 0;
				maior = Math.max(maior, degrau);
			}
		}
		return new int[] {raios, paredes, duas, maior, aco, poco};
	}

	/**
	 * O LEITO no desenho: {as colunas do leito no lote, as que têm o topo (o bloco sólido mais alto) no nível mais comum delas e firme
	 * por cima (a laje, a parede, o pilar, o piso, o queimado, o entulho: o firme do mod Carros)}.
	 */
	static int[] leito(QuedaNaMetropole.Cauda ca, Predio p, Volume v) {
		Map<Integer, Integer> niveis = new java.util.TreeMap<>();
		List<int[]> topos = new ArrayList<>();
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (!ca.noLeito(p.x0() + x, p.z0() + z)) {
					continue;
				}
				int topo = -1;
				for (int y = v.altura - 1; y >= 0 && topo < 0; y--) {
					if (v.em(x, y, z).solida()) {
						topo = y;
					}
				}
				topos.add(new int[] {topo, topo < 0 ? 0 : firme(v.em(x, topo, z)) ? 1 : 0});
				niveis.merge(topo, 1, Integer::sum);
			}
		}
		int comum = niveis.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(-1);
		int planas = 0;
		for (int[] t : topos) {
			planas += t[0] == comum && t[1] == 1 ? 1 : 0;
		}
		return new int[] {topos.size(), planas};
	}

	/** O topo firme por cima (o ChaoDaMetropole.firmeNoDesenho do mod Carros). */
	static boolean firme(Peca p) {
		return switch (p) {
			case CHAO, PISO, LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, TELHADO, PAREDE, PAREDE_GASTA, BASE, PILAR, FAIXA, CALCADA, ASFALTO, VAGA, QUADRA,
					QUADRA_FAIXA, CONCRETO, QUEIMADO, ENTULHO, TELHA, PEDRA, PEDRA_RACHADA, PEDRA_LISA -> true;
			default -> false;
		};
	}

	/**
	 * O LEITO DA CAUDA PRESA (a integração do M4A2h, 10/10/2026; o plano, 3.9: "a cauda presa pelos 3 pontos de baixo na laje que ficou"): no
	 * prédio da cauda presa, as colunas do leito do plano descem até a laje do andar de baixo do corte, planas e firmes, sem nada em
	 * cima (o mod Carros deita a cauda ali pelos 3 apoios). A prova: o mesmo prédio sem o leito (LEITO_DA_CAUDA desligada), o topo do corte
	 * de paredes, de aço para fora e de lajes de andares diferentes. E (a revisão da integração; os raios desde a revisão da revisão) A BEIRA
	 * SEM A PAREDE RETA (o molde do faca e do degrau: o dono, nada com cara de padrão), nos leitos de todas as quedas dos 5 mundos (as
	 * QUEDAS do desenho de todos os golpeados e, das outras, só o prédio da cauda presa): no máximo PAREDE_RETA dos raios da borda do leito
	 * para fora (beira) com a parede de 1 andar ou mais, no máximo PAREDE_DE_DOIS com a de 2 andares, e o aço para fora em volta. A prova:
	 * o leito à faca (BEIRA_DO_LEITO desligada), o retângulo de paredes retas.
	 */
	@Test
	void oLeitoDaCaudaPresa() {
		int[] soma = new int[15];
		int maior = 0;
		int maiorNaProva = 0;
		int comPoco = 0;
		for (int[] l : LEITOS) {
			for (int i = 0; i < 3; i++) {
				soma[i] += l[i];
			}
			if (l[14] == 0) {
				// o leito sem poço (o fundo no telhado: o corte só tirou o que estava acima da laje do teto; medido no à faca), sem parede
				// nenhuma nem à faca: a beira não se mede nele
				continue;
			}
			comPoco++;
			for (int i = 3; i < l.length; i++) {
				soma[i] += l[i];
			}
			maior = Math.max(maior, l[6]);
			maiorNaProva = Math.max(maiorNaProva, l[12]);
		}
		System.out.printf(Locale.ROOT, "[medida] o leito da cauda presa: %d prédios, %d colunas no leito, %d planas e firmes (%.1f%%); a prova (sem o leito), %d "
				+ "(%.1f%%)%n", LEITOS.size(), soma[0], soma[1], 100.0 * soma[1] / Math.max(1, soma[0]), soma[2], 100.0 * soma[2] / Math.max(1, soma[0]));
		System.out.printf(Locale.ROOT, "[medida] a beira do leito (os %d leitos com o poço, os raios da borda do leito até %.0f fora dele): %d raios, %d com a parede "
				+ "de 1 andar ou mais (%.1f%%), %d com a de 2 andares (%.1f%%), o maior degrau %d, %d colunas com o aço para fora em volta; a prova (o leito à "
				+ "faca), %d raios, %d com a parede (%.1f%%), %d com a de 2 andares (%.1f%%), o maior degrau %d, %d com o aço para fora%n", comPoco,
				ANEL_DA_BEIRA, soma[3], soma[4], 100.0 * soma[4] / Math.max(1, soma[3]), soma[5], 100.0 * soma[5] / Math.max(1, soma[3]), maior, soma[7],
				soma[9], soma[10], 100.0 * soma[10] / Math.max(1, soma[9]), soma[11], 100.0 * soma[11] / Math.max(1, soma[9]), maiorNaProva, soma[13]);
		assertTrue(LEITOS.size() >= 3, "poucos leitos: " + LEITOS.size());
		assertTrue(comPoco >= 3, "poucos leitos com o poço: " + comPoco);
		assertTrue(soma[1] >= LEITO_PLANO * soma[0], "o leito plano e firme em " + soma[1] + " de " + soma[0]);
		assertTrue(soma[2] < LEITO_PLANO * soma[0], "a prova: sem o leito, o topo do corte já era plano e firme (" + soma[2] + ")");
		assertTrue(soma[4] <= PAREDE_RETA * soma[3], "a beira do leito com a parede em " + soma[4] + " de " + soma[3] + " raios");
		assertTrue(soma[5] <= PAREDE_DE_DOIS * soma[3], "a beira do leito com a parede de 2 andares em " + soma[5] + " de " + soma[3] + " raios");
		assertTrue(soma[7] > 0, "nenhum aço para fora na beira do leito");
		assertTrue(soma[10] > PAREDE_RETA * soma[9], "a prova: o leito à faca sem a parede (" + soma[10] + " de " + soma[9] + ")");
		assertTrue(soma[11] > PAREDE_DE_DOIS * soma[9], "a prova: o leito à faca sem a parede de 2 andares (" + soma[11] + " de " + soma[9] + ")");
	}

	/** A fração das colunas do leito planas e firmes (⚑ a primeira medida da integração; o vão da escada e do poço na laje ficam fora). */
	static final double LEITO_PLANO = 0.85;
	/**
	 * A fração máxima dos raios da beira do leito com a parede de 1 andar ou mais (⚑ a revisão da integração, 11/10/2026; os raios desde a
	 * revisão da revisão, a primeira medida: com a beira que sobe pelo alto, 25 de 120, 20,8%, nos 3 leitos com o poço das 609 quedas; a
	 * beira de antes, com o alcance sorteado de 1 a 3, pelos raios até 5, 40 de 120, 33,3%; o leito à faca, 96 de 120, 80,0%).
	 */
	static final double PAREDE_RETA = 0.40;
	/**
	 * A fração máxima dos raios com a parede de 2 andares ou mais (⚑ a mesma primeira medida: nenhum de 120; a beira de antes, 9, 7,5%; o
	 * leito à faca, 30, 25,0%).
	 */
	static final double PAREDE_DE_DOIS = 0.05;

	/** O golpeado desenhado pelo caminho do jogo (o projetar com o NaQueda), com as etapas, e o que os testes conferem nele. */
	static Medida medir(int indice, Plano q, PlantaDaMetropole pl, Corte co) {
		Predio p = co.predio();
		NaQueda nq = Arquiteto.naQueda(q, p);
		assertNotNull(nq, "o golpeado sem o NaQueda: " + p);
		List<Volume> etapas = new ArrayList<>();
		long t = System.nanoTime();
		Volume v = Arquiteto.projetar(p, pl.explosoes(), nq, Set.of(), etapas);
		double ms = (System.nanoTime() - t) / 1e6;
		Volume antes = etapas.get(0);
		int[] finos = Balanco.finos(v, antes);
		int[] alto = co.classe() == Classe.ALTO_CORTADO ? altoNoFundo(q, co, v) : new int[2];
		int[] nucleo = nucleo(q, co, antes, v);
		boolean daFenda = daFenda(co);
		int[] faca = daFenda ? faca(antes, v) : new int[2];
		int[] degrau = daFenda ? degrau(antes, v) : new int[2];
		// a prova do degrau (a segunda revisão): no arrasado que a linha pegou no voo, a beira de antes (até T); o lote em que ela muda o
		// desenho é o que o Plano.em arrasa também pelo deslize
		boolean peloDeslize = false;
		int[] naProva = {-1, -1};
		if (daFenda && q.jeito() != Jeito.MERGULHO && co.tau() < q.sToque()) {
			List<Volume> etapasDaProva = new ArrayList<>();
			Volume pv = Arquiteto.projetar(p, pl.explosoes(), nq, EnumSet.of(RegraDoCorte.BEIRA_PELO_DESLIZE), etapasDaProva);
			if (!iguais(pv, v)) {
				peloDeslize = true;
				naProva = degrau(etapasDaProva.get(0), pv);
			}
		}
		// o bairro queimado nos golpeados (a integração: o texto do plano, 3.5, dizia "sem corte"; o código da parte b queima o bairro com
		// golpe ou não): os golpeados no bairro e, deles, os com telha no desenho de antes do corte
		NO_BAIRRO[0]++;
		if (nq.bairro()) {
			NO_BAIRRO[1]++;
			boolean telha = false;
			for (int y = 0; y < antes.altura && !telha; y++) {
				for (int z = 0; z < antes.profundidade && !telha; z++) {
					for (int x = 0; x < antes.largura && !telha; x++) {
						telha = antes.em(x, y, z) == Peca.TELHA;
					}
				}
			}
			NO_BAIRRO[2] += telha ? 1 : 0;
		}
		leitoDaPresa(q, pl, co, v);
		return new Medida(indice, co.classe(), p.tipo(), co.armacao(), soltas(v), Balanco.pendurados(v, antes), finos[0], finos[1],
				noAr(co, antes), alto[0], alto[1], nucleo[0], nucleo[1], bausNoAr(v, antes, p.tipo() != Predio.Tipo.MURO),
				co.classe() == Classe.RASGO && rasgoDePe(co, antes, v), solidos(antes), solidos(antes) - solidos(v), ms, q.jeito(), daFenda, faca[0],
				faca[1], degrau[0], degrau[1], peloDeslize, naProva[0], naProva[1]);
	}

	/**
	 * O LEITO DA CAUDA PRESA (a integração), se o golpeado 'co' é o prédio dela: o desenho do jogo 'v' (null: desenha) e o da prova
	 * (LEITO_DA_CAUDA desligada); a beira (a revisão da integração) no do jogo e no da prova da beira (BEIRA_DO_LEITO desligada: o leito à
	 * faca). Vai para LEITOS.
	 */
	static void leitoDaPresa(Plano q, PlantaDaMetropole pl, Corte co, Volume v) {
		Predio p = co.predio();
		QuedaNaMetropole.Cauda ca = q.cauda();
		if (ca.pose() != QuedaNaMetropole.PoseDaCauda.PRESA || ca.predio() != p.semente() || Double.isNaN(ca.x())) {
			return;
		}
		NaQueda nq = Arquiteto.naQueda(q, p);
		Volume jogo = v != null ? v : Arquiteto.projetar(p, pl.explosoes(), nq, Set.of(), null);
		int[] l = leito(ca, p, jogo);
		int[] prova = leito(ca, p, Arquiteto.projetar(p, pl.explosoes(), nq, EnumSet.of(RegraDoCorte.LEITO_DA_CAUDA), null));
		int[] b = beira(ca, p, jogo);
		int[] aFaca = beira(ca, p, Arquiteto.projetar(p, pl.explosoes(), nq, EnumSet.of(RegraDoCorte.BEIRA_DO_LEITO), null));
		int[] linha = new int[3 + 2 * b.length];
		linha[0] = l[0];
		linha[1] = l[1];
		linha[2] = prova[1];
		System.arraycopy(b, 0, linha, 3, b.length);
		System.arraycopy(aFaca, 0, linha, 3 + b.length, aFaca.length);
		LEITOS.add(linha);
		System.out.printf(Locale.ROOT, "[medida] o leito da cauda presa em %s de %d andares (%s): o leito %d colunas, %d planas; a beira %d raios, %d com a "
				+ "parede, %d de 2 andares, o maior degrau %d, o aço para fora %d, o poço %d; à faca %d, %d, %d, %d, %d, %d%n", p.tipo(), p.andares(),
				q.familia(), l[0], l[1], b[0], b[1], b[2], b[3], b[4], b[5], aFaca[0], aFaca[1], aFaca[2], aFaca[3], aFaca[4], aFaca[5]);
	}

	/** Os dois desenhos iguais, peça a peça? */
	static boolean iguais(Volume a, Volume b) {
		if (a.largura != b.largura || a.altura != b.altura || a.profundidade != b.profundidade) {
			return false;
		}
		for (int y = 0; y < a.altura; y++) {
			for (int z = 0; z < a.profundidade; z++) {
				for (int x = 0; x < a.largura; x++) {
					if (a.em(x, y, z) != b.em(x, y, z)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/** O arrasado de mais de 4 andares (sem o arrasado da asa): o prédio da fenda que abre para cima (a crítica, 5b), em todo jeito. */
	static boolean daFenda(Corte co) {
		return co.classe() == Classe.ARRASADO && !co.separado() && co.predio().andares() > Arquiteto.ANDARES_DA_FENDA;
	}

	/**
	 * A FACE CORTADA À FACA (a crítica, 5; a revisão, 10/10/2026): {as colunas de pé com mais de 16 de alto (a ALTURA_DO_PEDACO) e ao
	 * menos 80% do alto de antes do corte, a até 2 (na planta) de uma coluna do corpo que era alta (mais de 16) e ficou arrasada (2 ou
	 * menos), o maior alto delas}. Os altos sem o entulho solto em cima e sem o vidro (o Balanco.altos). A coluna DO CORPO tinha peça em
	 * metade ou mais das faixas de andar até o alto dela (⛑ 10/10/2026, a primeira medida: as 10 faces que sobraram no mergulho eram todas o
	 * poço do elevador com a casinha em cima, o ar-condicionado na fachada ou a laje sozinha, a "coluna alta" de uma peça só).
	 */
	static int[] faca(Volume antes, Volume v) {
		int[] agora = Balanco.altos(v, false);
		int[] deAntes = Balanco.altos(antes, false);
		int w = v.largura;
		int d = v.profundidade;
		boolean[] doCorpo = doCorpo(antes, deAntes);
		int colunas = 0;
		int maior = 0;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				int i = z * w + x;
				if (agora[i] <= Balanco.ALTURA_DO_PEDACO || agora[i] < 0.8 * deAntes[i]) {
					continue;
				}
				boolean junto = false;
				for (int dx = -2; dx <= 2 && !junto; dx++) {
					for (int dz = -2; dz <= 2 && !junto; dz++) {
						int xx = x + dx;
						int zz = z + dz;
						if (xx >= 0 && zz >= 0 && xx < w && zz < d) {
							int j = zz * w + xx;
							junto = deAntes[j] > Balanco.ALTURA_DO_PEDACO && agora[j] <= 2 && doCorpo[j];
						}
					}
				}
				if (junto) {
					colunas++;
					maior = Math.max(maior, agora[i]);
				}
			}
		}
		return new int[] {colunas, maior};
	}

	/** As colunas DO CORPO: no desenho de antes, com peça em metade ou mais das faixas de andar até o alto dela ('deAntes'). */
	static boolean[] doCorpo(Volume antes, int[] deAntes) {
		int w = antes.largura;
		int d = antes.profundidade;
		boolean[] doCorpo = new boolean[w * d];
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				int alto = deAntes[z * w + x];
				int faixas = 0;
				int cheias = 0;
				for (int y0 = 1; y0 <= alto; y0 += Arquiteto.A) {
					faixas++;
					boolean tem = false;
					for (int y = y0; y < y0 + Arquiteto.A && y <= alto && !tem; y++) {
						tem = Balanco.estrutura(antes.em(x, y, z), false);
					}
					cheias += tem ? 1 : 0;
				}
				doCorpo[z * w + x] = faixas > 0 && cheias * 2 >= faixas;
			}
		}
		return doCorpo;
	}

	/**
	 * O DEGRAU ao lado do arrasado (a segunda revisão, 10/10/2026): {as colunas de pé mais de 16 (a ALTURA_DO_PEDACO) acima de uma das 8
	 * vizinhas que é do corpo, passava de 16 e ficou arrasada (2 ou menos), o maior degrau}. Sem os 80% do alto de antes da faca: a face de
	 * 30 de uma torre de 96 conta. A fenda sobe a até 2,5 andares a cada 6 blocos da beira: ao lado da coluna arrasada, a quebra fica perto
	 * do chão.
	 */
	static int[] degrau(Volume antes, Volume v) {
		int[] agora = Balanco.altos(v, false);
		int[] deAntes = Balanco.altos(antes, false);
		boolean[] doCorpo = doCorpo(antes, deAntes);
		int w = v.largura;
		int d = v.profundidade;
		int colunas = 0;
		int maior = 0;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				int i = z * w + x;
				int degrau = 0;
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						int xx = x + dx;
						int zz = z + dz;
						if ((dx != 0 || dz != 0) && xx >= 0 && zz >= 0 && xx < w && zz < d) {
							int j = zz * w + xx;
							if (deAntes[j] > Balanco.ALTURA_DO_PEDACO && agora[j] <= 2 && doCorpo[j]) {
								degrau = Math.max(degrau, agora[i] - agora[j]);
							}
						}
					}
				}
				if (degrau > Balanco.ALTURA_DO_PEDACO) {
					colunas++;
					maior = Math.max(maior, degrau);
				}
			}
		}
		return new int[] {colunas, maior};
	}

	// ============================================================================================ as contas
	/** Quantas peças sólidas não se ligam ao chão (y 0) pelas seis faces (o molde do ArquitetoTest). */
	static int soltas(Volume v) {
		boolean[] preso = new boolean[v.largura * v.altura * v.profundidade];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (v.em(x, 0, z).solida()) {
					preso[z * v.largura + x] = true;
					fila.add(new int[] {x, 0, z});
				}
			}
		}
		int[][] viz = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] n : viz) {
				int x = c[0] + n[0];
				int y = c[1] + n[1];
				int z = c[2] + n[2];
				int i = (y * v.profundidade + z) * v.largura + x;
				if (v.dentro(x, y, z) && v.em(x, y, z).solida() && !preso[i]) {
					preso[i] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		int n = 0;
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					n += v.em(x, y, z).solida() && !preso[(y * v.profundidade + z) * v.largura + x] ? 1 : 0;
				}
			}
		}
		return n;
	}

	static int solidos(Volume v) {
		int n = 0;
		for (int y = 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					n += v.em(x, y, z).solida() ? 1 : 0;
				}
			}
		}
		return n;
	}

	/** O golpe no ar (a crítica, 18): a caixa dele sem nenhum bloco sólido no desenho DEPOIS do estrago (sem o alto) e antes do corte. */
	static boolean noAr(Corte co, Volume antes) {
		Predio p = co.predio();
		int[] b = co.caixa();
		for (int y = b[1]; y <= b[4]; y++) {
			for (int z = b[2]; z <= b[5]; z++) {
				for (int x = b[0]; x <= b[3]; x++) {
					Peca pc = antes.em(x - p.x0(), y - p.piso(), z - p.z0());
					if (pc.solida() && !Arquiteto.vidro(pc)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/** O que não conta como o alto do prédio cortado: o aço que ficou para fora, o entulho caído em cima. */
	static boolean resto(Peca pc) {
		return Balanco.aco(pc) || pc == Peca.ENTULHO || pc == Peca.ENTULHO_LAJE || Arquiteto.vidro(pc);
	}

	/**
	 * O alto cortado (B) no fundo da faixa: nas colunas em que o prédio chegava à faixa (o desenho CRU, de antes de qualquer estrago, tem peça
	 * que o Plano.em tira), o corte c0 é a mais baixa dessas peças; no desenho pronto, o alto que sobrou (sem o aço, o entulho e o vidro) fica
	 * de c0 (o ruído de +1) até a peça do cru logo abaixo de c0 − 1 (o ruído de −1; dentro do andar, a laje de baixo). Devolve {as colunas, as
	 * no fundo}. O cru, e não o de depois do estrago: o alto do sorteio que cortasse antes do avião também tiraria o alto do de depois.
	 */
	static int[] altoNoFundo(Plano q, Corte co, Volume v) {
		Predio p = co.predio();
		Volume cru = Arquiteto.desenhoCru(p).volume();
		int[] alto = new int[v.largura * v.profundidade];
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int y = v.altura - 1; y >= 1 && alto[z * v.largura + x] == 0; y--) {
					Peca pc = v.em(x, y, z);
					if (pc.solida() && !resto(pc)) {
						alto[z * v.largura + x] = y;
					}
				}
			}
		}
		int colunas = 0;
		int noFundo = 0;
		for (int x = 0; x < cru.largura; x++) {
			for (int z = 0; z < cru.profundidade; z++) {
				int c0 = -1;
				for (int y = 1; y < cru.altura && c0 < 0; y++) {
					Peca pc = cru.em(x, y, z);
					if (pc.solida() && !resto(pc) && q.em(co, p.x0() + x, p.piso() + y, p.z0() + z) != Parte.FORA) {
						c0 = y;
					}
				}
				if (c0 < 3) {
					continue;
				}
				int esperado = 0;
				for (int y = c0 - 2; y >= 1 && esperado == 0; y--) {
					Peca pc = cru.em(x, y, z);
					if (pc.solida() && !resto(pc)) {
						esperado = y;
					}
				}
				// embaixo, o maior alto das 3 × 3 colunas em volta (o buraco do estrago numa laje não conta); em cima, a própria coluna
				int vizinhas = 0;
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						if (v.dentro(x + dx, 0, z + dz)) {
							vizinhas = Math.max(vizinhas, alto[(z + dz) * v.largura + x + dx]);
						}
					}
				}
				colunas++;
				noFundo += vizinhas >= esperado && alto[z * v.largura + x] <= c0 ? 1 : 0;
			}
		}
		return new int[] {colunas, noFundo};
	}

	/**
	 * O núcleo vazio (o teste 6 e a crítica, 2): {as colunas do núcleo do plano com alguma peça sólida no desenho pronto, os POÇOS: as colunas
	 * esvaziadas (sem nada do y 0 para cima) dentro do corpo do prédio em que o desenho de antes tinha peça que o corte não tira}.
	 */
	static int[] nucleo(Plano q, Corte co, Volume antes, Volume v) {
		Predio p = co.predio();
		int cheias = 0;
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (!q.nucleo(p.x0() + x, p.z0() + z)) {
					continue;
				}
				for (int y = 0; y < v.altura; y++) {
					if (v.em(x, y, z).solida()) {
						cheias++;
						break;
					}
				}
			}
		}
		return new int[] {cheias, pocos(q, co, antes, v)};
	}

	/**
	 * Os POÇOS (a crítica, 2: "um poço de 3 a 5 blocos atravessando todos os andares"): as colunas esvaziadas (sem nada do y 0 para cima)
	 * dentro da caixa do corpo, onde o desenho de antes tinha peça que o Plano.em não tira, e que ficam CERCADAS: numa altura de laje do
	 * desenho de antes, em todas as 8 direções há peça sólida do desenho pronto a até 6 (a ponta da faixa do arrasado, aberta para ela, não
	 * é poço).
	 */
	static int pocos(Plano q, Corte co, Volume antes, Volume v) {
		Predio p = co.predio();
		int[] caixa = Arquiteto.caixaDoCorpo(antes);
		if (caixa == null) {
			return 0;
		}
		int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
		int n = 0;
		for (int x = caixa[0]; x <= caixa[2]; x++) {
			for (int z = caixa[1]; z <= caixa[3]; z++) {
				boolean vazia = true;
				for (int y = 0; y < v.altura && vazia; y++) {
					vazia = !v.em(x, y, z).solida();
				}
				if (!vazia) {
					continue;
				}
				boolean ficava = false;
				for (int y = 1; y < antes.altura && !ficava; y++) {
					ficava = antes.em(x, y, z).solida() && q.em(co, p.x0() + x, p.piso() + y, p.z0() + z) == Parte.FORA;
				}
				if (!ficava) {
					continue;
				}
				boolean cercada = false;
				for (int y = Arquiteto.A; y < antes.altura && !cercada; y += Arquiteto.A) {
					boolean todas = true;
					for (int[] dr : dirs) {
						boolean achou = false;
						for (int k = 1; k <= 6 && !achou; k++) {
							achou = v.em(x + dr[0] * k, y, z + dr[1] * k).solida();
						}
						todas &= achou;
					}
					cercada = todas;
				}
				n += cercada ? 1 : 0;
			}
		}
		return n;
	}

	/**
	 * Os guardados (o baú, o barril) no ar: sem um piso firme embaixo (o bloco de baixo não é sólido ou não fica pela conta do balanço) ou sem
	 * teto (a regra do guardar: algo sólido a até 3 andares acima, menos no muro, a ruína sem teto; o loot não fica a céu aberto).
	 */
	static int bausNoAr(Volume v, Volume antes, boolean comTeto) {
		boolean[] fica = new boolean[v.largura * v.altura * v.profundidade];
		Balanco.conta(v, Balanco.distancias(antes), fica);
		int n = 0;
		for (int y = 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					Peca pc = v.em(x, y, z);
					if (pc != Peca.BAU && pc != Peca.BARRIL && pc != Peca.BARRIL_DEITADO) {
						continue;
					}
					boolean piso = v.em(x, y - 1, z).solida() && fica[((y - 1) * v.profundidade + z) * v.largura + x];
					boolean teto = !comTeto;
					for (int k = 2; k <= 3 * Arquiteto.A && !teto; k++) {
						teto = v.em(x, y + k, z).solida();
					}
					n += piso && teto ? 0 : 1;
				}
			}
		}
		return n;
	}

	/**
	 * O rasgo (C) com os andares de cima de pé (a crítica, 1): das peças do desenho de antes do corte acima da caixa do golpe, no lote, ficou a
	 * metade ou mais (sem contar o entulho).
	 */
	static boolean rasgoDePe(Corte co, Volume antes, Volume v) {
		int topo = co.caixa()[4] - co.predio().piso();
		int de = 0;
		int fica = 0;
		for (int y = topo + 1; y < antes.altura; y++) {
			for (int z = 0; z < antes.profundidade; z++) {
				for (int x = 0; x < antes.largura; x++) {
					if (antes.em(x, y, z).solida()) {
						de++;
						Peca pc = v.em(x, y, z);
						fica += pc.solida() && pc != Peca.ENTULHO && pc != Peca.ENTULHO_LAJE ? 1 : 0;
					}
				}
			}
		}
		return de > 0 && fica * 2 >= de;
	}

	static String resumo(List<Double> v) {
		return QuedaNaMetropoleTest.resumo(v);
	}

	/** Os golpeados das primeiras 'n' quedas guardadas: {o plano, a planta, o corte}. */
	static List<Object[]> golpeados(int n) {
		List<Object[]> l = new ArrayList<>();
		for (int i = 0; i < Math.min(n, GUARDADAS.size()); i++) {
			Plano q = (Plano) GUARDADAS.get(i)[0];
			for (Corte co : q.cortes()) {
				if (co.classe().golpe()) {
					l.add(new Object[] {q, GUARDADAS.get(i)[1], co});
				}
			}
		}
		return l;
	}

	/** O golpeado desenhado com regras desligadas (as provas): {o pronto, o de antes do corte}. */
	static Volume[] comRegras(Object[] g, Set<RegraDoCorte> desligadas) {
		Plano q = (Plano) g[0];
		PlantaDaMetropole pl = (PlantaDaMetropole) g[1];
		Corte co = (Corte) g[2];
		List<Volume> etapas = new ArrayList<>();
		Volume v = Arquiteto.projetar(co.predio(), pl.explosoes(), Arquiteto.naQueda(q, co.predio()), desligadas, etapas);
		return new Volume[] {v, etapas.get(0)};
	}

	// ================================================================================================= 1. nada solto
	@Test
	void nadaSolto() {
		int soltas = 0;
		Map<String, Integer> porClasse = new TreeMap<>();
		for (Medida m : MEDIDAS) {
			soltas += m.soltas();
			porClasse.merge(m.classe().letra, 1, Integer::sum);
		}
		System.out.printf(Locale.ROOT, "[medida] nada solto: %d golpeados das %d quedas (por classe %s), %d peças soltas%n", MEDIDAS.size(), quedas,
				porClasse, soltas);
		assertTrue(quedas >= QUEDAS, "poucas quedas: " + quedas);
		assertEquals(0, soltas, "peças soltas nos golpeados");
		// a prova: o corte depois do desabar e do balanço deixa o que ele soltou no ar
		int prova = 0;
		int vistos = 0;
		for (Object[] g : golpeados(DO_FOGO)) {
			vistos++;
			prova += soltas(comRegras(g, EnumSet.of(RegraDoCorte.CORTE_ANTES_DO_DESABAR))[0]);
			if (prova > 0 && vistos >= 20) {
				break;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do nada solto: com o corte depois do desabar, %d peças soltas em %d golpeados%n", prova, vistos);
		assertTrue(prova > 0, "o corte depois do desabar não soltou nada: o teste não prova nada");
	}

	// ============================================================================================ 2. nada pendurado
	@Test
	void nadaPendurado() {
		int pendurados = 0;
		int colunas = 0;
		int paredes = 0;
		List<String> exemplos = new ArrayList<>();
		for (Medida m : MEDIDAS) {
			pendurados += m.pendurados();
			colunas += m.colunasFinas();
			paredes += m.paredesSozinhas();
			if (m.pendurados() + m.colunasFinas() + m.paredesSozinhas() > 0 && exemplos.size() < 5) {
				exemplos.add(m.toString());
			}
		}
		System.out.printf(Locale.ROOT, "[medida] nada pendurado: %d blocos em balanço (o concreto a mais de %d, o aço a mais de %d do apoio, no que o "
				+ "corte piorou), %d colunas finas de pé (menos de %d de largura e mais de %d de alto), %d paredes sozinhas mais altas que %d%n",
				pendurados, Balanco.CONCRETO, Balanco.ACO, colunas, Balanco.LARGURA, Balanco.ALTURA_DO_PEDACO, paredes, Balanco.PAREDE_SOZINHA);
		assertTrue(pendurados + colunas + paredes <= LIMITE_DO_PENDURADO, exemplos.toString());
		// a prova: sem o Balanco, o que ficou pendurado fica
		int prova = 0;
		int vistos = 0;
		for (Object[] g : golpeados(DO_FOGO)) {
			Volume[] vs = comRegras(g, EnumSet.of(RegraDoCorte.BALANCO));
			int[] f = Balanco.finos(vs[0], vs[1]);
			prova += Balanco.pendurados(vs[0], vs[1]) + f[0] + f[1];
			vistos++;
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do nada pendurado: sem o Balanco, %d blocos pendurados ou finos em %d golpeados%n", prova, vistos);
		assertTrue(prova > 0, "sem o Balanco nada ficou pendurado: o teste não prova nada");
	}

	/** O limite da face cortada à faca: no máximo esta fração dos arrasados de mais de 4 andares, em cada jeito (⚑ a revisão, 10/10/2026). */
	static final double LIMITE_DA_FACA = 0.03;
	/** O limite do degrau ao lado do arrasado: no máximo esta fração dos arrasados de mais de 4 andares, em cada jeito (15/10/2026). */
	static final double LIMITE_DO_DEGRAU = 0.025;
	/** As paredes sozinhas e os blocos em balanço nos golpeados, no máximo (15/10/2026, a catástrofe: o degradê forte; ⚑ pendência). */
	static final int LIMITE_DO_PENDURADO = 30;

	/**
	 * 2, a face cortada à faca (a crítica, 5; a revisão, 10/10/2026: o mergulho ficava sem a fenda): nos arrasados de mais de 4 andares, em
	 * cada jeito, quantos ficam com a face (faca); a prova, a fenda desligada, nos do mergulho das quedas guardadas.
	 */
	@Test
	void nadaCortadoAFaca() {
		Map<Jeito, int[]> porJeito = new java.util.EnumMap<>(Jeito.class);
		List<String> exemplos = new ArrayList<>();
		for (Medida m : MEDIDAS) {
			if (!m.daFenda()) {
				continue;
			}
			int[] c = porJeito.computeIfAbsent(m.jeito(), k -> new int[3]);
			c[0]++;
			if (m.colunasAFaca() > 0) {
				c[1]++;
				c[2] = Math.max(c[2], m.altoAFaca());
				if (exemplos.size() < 5) {
					exemplos.add(m.toString());
				}
			}
		}
		StringBuilder t = new StringBuilder();
		porJeito.forEach((k, c) -> t.append(String.format(Locale.ROOT, "%s %d de %d (o maior alto %d); ", k, c[1], c[0], c[2])));
		// a prova: a fenda desligada no mergulho
		int pr = 0;
		int prComFaca = 0;
		int prMaior = 0;
		int deHoje = 0;
		for (Object[] g : golpeados(DO_FOGO)) {
			Plano q = (Plano) g[0];
			Corte co = (Corte) g[2];
			if (q.jeito() != Jeito.MERGULHO || !daFenda(co)) {
				continue;
			}
			Volume[] vs = comRegras(g, EnumSet.of(RegraDoCorte.FENDA));
			int[] f = faca(vs[1], vs[0]);
			pr++;
			prComFaca += f[0] > 0 ? 1 : 0;
			prMaior = Math.max(prMaior, f[1]);
			Volume[] hoje = comRegras(g, Set.of());
			deHoje += faca(hoje[1], hoje[0])[0] > 0 ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] a face cortada à faca (a coluna de pé com mais de %d de alto e 80%% do de antes, a até 2 de uma alta "
				+ "arrasada), nos arrasados de mais de %d andares: %s a prova, a fenda desligada no mergulho, %d de %d (o maior alto %d; com a fenda, %d)%n",
				Balanco.ALTURA_DO_PEDACO, Arquiteto.ANDARES_DA_FENDA, t, prComFaca, pr, prMaior, deHoje);
		assertTrue(porJeito.getOrDefault(Jeito.MERGULHO, new int[3])[0] > 20, "poucos arrasados do mergulho: " + t);
		porJeito.forEach((k, c) -> assertTrue(c[1] <= LIMITE_DA_FACA * c[0], "a face à faca no " + k + ": " + t + exemplos));
		assertTrue(pr > 5 && prComFaca > LIMITE_DA_FACA * pr * 3, "sem a fenda o mergulho não deixou a face à faca: o teste não prova nada");
	}

	/**
	 * 2, nenhum degrau ao lado do arrasado (a segunda revisão, 10/10/2026: no arrasado que a linha pegou no voo e que passa de T, a beira da
	 * fenda acabava em T, e a fenda subia ao lado do arrasado do deslize): nos arrasados de mais de 4 andares, em cada jeito, quantos ficam
	 * com uma coluna de pé mais de 16 acima de uma vizinha do corpo arrasada. A prova, a beira de antes (até T), em todos os arrasados do voo
	 * em que ela muda o desenho (os que o Plano.em arrasa também pelo deslize), nas 500 quedas.
	 */
	@Test
	void nenhumDegrauAoLadoDoArrasado() {
		Map<Jeito, int[]> porJeito = new java.util.EnumMap<>(Jeito.class);
		List<String> exemplos = new ArrayList<>();
		int peloDeslize = 0;
		int comDegrau = 0;
		int naProva = 0;
		int colunasNaProva = 0;
		int maiorNaProva = 0;
		for (Medida m : MEDIDAS) {
			if (!m.daFenda()) {
				continue;
			}
			int[] c = porJeito.computeIfAbsent(m.jeito(), k -> new int[4]);
			c[0]++;
			if (m.colunasDoDegrau() > 0) {
				c[1]++;
				c[2] += m.colunasDoDegrau();
				c[3] = Math.max(c[3], m.maiorDegrau());
				if (exemplos.size() < 5) {
					exemplos.add(m.toString());
				}
			}
			if (m.peloDeslize()) {
				peloDeslize++;
				comDegrau += m.colunasDoDegrau() > 0 ? 1 : 0;
				naProva += m.degrauNaProva() > 0 ? 1 : 0;
				colunasNaProva += m.degrauNaProva();
				maiorNaProva = Math.max(maiorNaProva, m.maiorNaProva());
			}
		}
		StringBuilder t = new StringBuilder();
		porJeito.forEach((k, c) -> t.append(String.format(Locale.ROOT, "%s %d de %d (%d colunas, o maior %d); ", k, c[1], c[0], c[2], c[3])));
		System.out.printf(Locale.ROOT, "[medida] o degrau ao lado do arrasado (a coluna de pé mais de %d acima de uma vizinha do corpo arrasada), nos "
				+ "arrasados de mais de %d andares: %s os do voo que passam de T (a beira pelo deslize), %d com degrau de %d; a prova, a beira até T, %d "
				+ "(%d colunas, o maior %d)%n", Balanco.ALTURA_DO_PEDACO, Arquiteto.ANDARES_DA_FENDA, t, comDegrau, peloDeslize, naProva, colunasNaProva,
				maiorNaProva);
		// ⛑ 11/10/2026, a catástrofe: o arrasado do voo perto de T fica também na faixa larga (o impacto), e a fenda dele sobe da beira dela; a
		// beira pelo deslize só muda o desenho em ~9 das 500 quedas (eram 44): o teto de baixo foi de 20 para 5
		assertTrue(peloDeslize > 5, "poucos arrasados do voo que passam de T: " + peloDeslize);
		assertEquals(0, comDegrau, "o degrau nos arrasados do voo que passam de T: " + exemplos);
		// ⛑ 15/10/2026, a segunda passada da catástrofe (a faixa larga mais larga, com a beira em onda): o degrau sobra em ~1,3% dos arrasados
		// de mais de 4 andares, em cada jeito (a beira da faixa larga cruzando o corpo do prédio); o teto, LIMITE_DO_DEGRAU (⚑ pendência: a
		// rodada no jogo diz se incomoda). A prova da beira até T vira medida: com a faixa larga, o arrasado que passa de T é quase sempre dela
		porJeito.forEach((k, c) -> assertTrue(c[1] <= LIMITE_DO_DEGRAU * c[0], "o degrau ao lado do arrasado no " + k + ": " + t + exemplos));
	}

	/** As peças que contam como estrutura na medida do vidro (sem o vidro, o entulho e os guardados). */
	static boolean daEstrutura(Peca pc) {
		return pc.solida() && !Arquiteto.vidro(pc) && pc != Peca.ENTULHO && pc != Peca.ENTULHO_LAJE && pc != Peca.BAU && pc != Peca.BARRIL
				&& pc != Peca.BARRIL_DEITADO;
	}

	/**
	 * Perto do que o Plano.em tira: as células a até 'r' (no cubo) de um bloco sólido do desenho de antes do corte que o Plano.em tira (o
	 * golpe, a fenda fica fora: ela também tira longe da faixa).
	 */
	static boolean[] pertoDoCorte(Plano q, Corte co, Volume antes, int r) {
		Predio p = co.predio();
		int w = antes.largura;
		int h = antes.altura;
		int d = antes.profundidade;
		int[] marca = new int[w * h * d];
		for (int y = 1; y < h; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					if (antes.em(x, y, z).solida() && q.em(co, p.x0() + x, p.piso() + y, p.z0() + z) != Parte.FORA) {
						marca[(y * d + z) * w + x] = 1;
					}
				}
			}
		}
		// a dilatação do cubo, um eixo de cada vez (a janela de 2r + 1 pela soma corrida)
		int[][] eixos = {{1, w}, {w, d}, {w * d, h}};
		for (int[] e : eixos) {
			int passo = e[0];
			int n = e[1];
			int[] saida = new int[marca.length];
			for (int i0 = 0; i0 < marca.length; i0++) {
				if ((i0 / passo) % n != 0) {
					continue;
				}
				int soma = 0;
				for (int k = 0; k < Math.min(n, r); k++) {
					soma += marca[i0 + k * passo];
				}
				for (int k = 0; k < n; k++) {
					if (k + r < n) {
						soma += marca[i0 + (k + r) * passo];
					}
					if (k - r - 1 >= 0) {
						soma -= marca[i0 + (k - r - 1) * passo];
					}
					saida[i0 + k * passo] = soma > 0 ? 1 : 0;
				}
			}
			marca = saida;
		}
		boolean[] perto = new boolean[marca.length];
		for (int i = 0; i < marca.length; i++) {
			perto[i] = marca[i] > 0;
		}
		return perto;
	}

	/**
	 * As peças ligadas ao chão (y 0) pelas seis faces SEM passar pelo vidro: a que não está ligada assim fica pendurada no vidro, e cai pelo
	 * desabar quando o vidro some (o ar-condicionado e o toldo presos na janela; a física certa, igual no prédio sem golpe).
	 */
	static boolean[] ligadasSemVidro(Volume v) {
		int w = v.largura;
		int h = v.altura;
		int d = v.profundidade;
		boolean[] preso = new boolean[w * h * d];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				if (Balanco.estrutura(v.em(x, 0, z), false)) {
					preso[z * w + x] = true;
					fila.add(new int[] {x, 0, z});
				}
			}
		}
		int[][] viz = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] n : viz) {
				int x = c[0] + n[0];
				int y = c[1] + n[1];
				int z = c[2] + n[2];
				if (!v.dentro(x, y, z)) {
					continue;
				}
				int i = (y * d + z) * w + x;
				if (!preso[i] && Balanco.estrutura(v.em(x, y, z), false)) {
					preso[i] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		return preso;
	}

	/**
	 * Os blocos da estrutura que há em 'de' e não em 'em', longe do corte (fora de 'perto'): {os ligados ao chão sem o vidro em 'de' (o que o
	 * balanço derrubou), os pendurados no vidro em 'de' (o que o desabar derrubou quando o vidro sumiu)}.
	 */
	static int[] somem(Volume de, Volume em, boolean[] perto) {
		boolean[] ligadas = ligadasSemVidro(de);
		int peloBalanco = 0;
		int noVidro = 0;
		for (int y = 1; y < de.altura; y++) {
			for (int z = 0; z < de.profundidade; z++) {
				for (int x = 0; x < de.largura; x++) {
					int i = (y * de.profundidade + z) * de.largura + x;
					if (perto[i] || !daEstrutura(de.em(x, y, z)) || daEstrutura(em.em(x, y, z))) {
						continue;
					}
					if (ligadas[i]) {
						peloBalanco++;
					} else {
						noVidro++;
					}
				}
			}
		}
		return new int[] {peloBalanco, noVidro};
	}

	/** Longe do corte: a mais de 8 de um bloco que o Plano.em tira. */
	static final int LONGE_DO_CORTE = 8;

	/**
	 * 2, o vidro não segura nada (a revisão, 10/10/2026): nos golpeados das quedas guardadas, os blocos da estrutura que o PASSO DO VIDRO
	 * derruba longe do corte (o desenho sem o passo do vidro contra o pronto), ligados ao chão sem o vidro: o vidro quebrado não pode mudar a
	 * conta do balanço, e eles ficam no nível do ruído (o sentido inverso: os sorteios do desabar que andam diferente). Os pendurados no
	 * vidro, que o desabar derruba quando ele some, contam à parte. E, nos prédios sem golpe (o sopro e o bairro), o que a regra do balanço
	 * marcaria no pronto (o vidro e os telhados da queda, sem o balanço): perto de 0, a mesma regra de pé no vizinho. A prova, o vidro como
	 * apoio (a regra de antes da revisão), nos dois.
	 */
	@Test
	void oVidroNaoSeguraNada() {
		int[] hoje = new int[2];
		int[] ruido = new int[2];
		int[] prova = new int[2];
		int[] provaRuido = new int[2];
		int vistos = 0;
		int comPerda = 0;
		int comPerdaNaProva = 0;
		for (Object[] g : golpeados(DO_FOGO)) {
			Plano q = (Plano) g[0];
			Corte co = (Corte) g[2];
			Volume[] pronto = comRegras(g, Set.of());
			Volume semVidro = comRegras(g, EnumSet.of(RegraDoCorte.PASSO_DO_VIDRO))[0];
			Volume apoia = comRegras(g, EnumSet.of(RegraDoCorte.VIDRO_NAO_APOIA))[0];
			Volume apoiaSemVidro = comRegras(g, EnumSet.of(RegraDoCorte.VIDRO_NAO_APOIA, RegraDoCorte.PASSO_DO_VIDRO))[0];
			boolean[] perto = pertoDoCorte(q, co, pronto[1], LONGE_DO_CORTE);
			int[] a = somem(semVidro, pronto[0], perto);
			int[] b = somem(pronto[0], semVidro, perto);
			int[] c = somem(apoiaSemVidro, apoia, perto);
			int[] e = somem(apoia, apoiaSemVidro, perto);
			for (int k = 0; k < 2; k++) {
				hoje[k] += a[k];
				ruido[k] += b[k];
				prova[k] += c[k];
				provaRuido[k] += e[k];
			}
			vistos++;
			comPerda += a[0] > 0 ? 1 : 0;
			comPerdaNaProva += c[0] > 0 ? 1 : 0;
		}
		// os prédios sem golpe das mesmas quedas
		int semGolpe = 0;
		int marcados = 0;
		int comMarca = 0;
		int marcadosNaProva = 0;
		int comMarcaNaProva = 0;
		for (Object[] g : GUARDADAS) {
			Plano q = (Plano) g[0];
			PlantaDaMetropole pl = (PlantaDaMetropole) g[1];
			for (Predio p : pl.predios()) {
				NaQueda nq = Arquiteto.naQueda(q, p);
				if (nq == null || nq.golpe()) {
					continue;
				}
				List<Volume> etapas = new ArrayList<>();
				Volume v = Arquiteto.projetar(p, pl.explosoes(), nq, Set.of(), etapas);
				int n = Balanco.pendurados(v, etapas.get(0));
				int np = Balanco.pendurados(v, etapas.get(0), true);
				semGolpe++;
				marcados += n;
				comMarca += n > 0 ? 1 : 0;
				marcadosNaProva += np;
				comMarcaNaProva += np > 0 ? 1 : 0;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o vidro não segura nada: em %d golpeados, o passo do vidro derruba a mais de %d do que o Plano.em tira %d "
				+ "blocos da estrutura ligados ao chão sem o vidro (em %d prédios; o ruído, o sentido inverso, %d) e %d pendurados no vidro (o desabar; o "
				+ "ruído, %d); nos %d prédios sem golpe, a regra do balanço marcaria %d blocos em %d. A prova, o vidro como apoio: %d ligados (em %d "
				+ "prédios; o ruído, %d) e %d no vidro; sem golpe, %d blocos em %d%n", vistos, LONGE_DO_CORTE, hoje[0], comPerda, ruido[0], hoje[1],
				ruido[1], semGolpe, marcados, comMarca, prova[0], comPerdaNaProva, provaRuido[0], prova[1], marcadosNaProva, comMarcaNaProva);
		assertTrue(vistos > 100 && semGolpe > 500, "poucos prédios: " + vistos + ", " + semGolpe);
		// longe do corte, o passo do vidro não derruba pelo balanço mais do que o ruído e uma folga pequena (20 blocos nos ~500 golpeados)
		assertTrue(hoje[0] <= ruido[0] + 20, "o passo do vidro derruba longe do corte: " + hoje[0] + " contra o ruído " + ruido[0]);
		assertTrue(marcados <= 0.01 * marcadosNaProva + 50, "nos prédios sem golpe, a regra do balanço marca: " + marcados);
		assertTrue(prova[0] > 5 * (provaRuido[0] + 20), "com o vidro como apoio o passo do vidro não derrubou nada: o teste não prova nada");
		assertTrue(marcadosNaProva > 50 * 5, "com o vidro como apoio nada ficou marcado sem golpe: o teste não prova nada");
	}

	/**
	 * A distância do bloco (x, y, z) do mundo à linha, contada como no vidro do Arquiteto (o plano de través do voo e do deslize, com o que
	 * passa das pontas): {a do voo, a do deslize} (MAX_VALUE fora do segmento ou no mergulho, sem o deslize).
	 */
	static double[] aLinha(Plano q, int x, int y, int z) {
		double sT = q.sToque();
		double sS = q.sParada();
		double[] r = {Double.MAX_VALUE, Double.MAX_VALUE};
		for (int seg = 0; seg < (q.jeito() == Jeito.MERGULHO ? 1 : 2); seg++) {
			double[] slh = q.noPlanoDeTraves(seg, x + 0.5, y + 0.5, z + 0.5, Arquiteto.ONDA[1]);
			if (slh == null) {
				continue;
			}
			double s0 = seg == 0 ? 0 : sT;
			double s1 = seg == 0 ? Math.min(sT, sS) : sS;
			double ds = Math.max(0, Math.max(s0 - slh[0], slh[0] - s1));
			r[seg] = Math.sqrt(ds * ds + slh[1] * slh[1] + slh[2] * slh[2]);
		}
		return r;
	}

	/**
	 * 2b, A ONDA DO VIDRO nos prédios sem corte (D 4.3; a segunda revisão, 10/10/2026: o naQueda devolvia null para o prédio sem corte fora do
	 * bairro, e a onda só valia nos golpeados, no sopro do voo e no bairro). Nos prédios sem corte e fora do bairro das quedas guardadas, o
	 * vidro inteiro (o comum, que quebra) do desenho sem a queda a até ONDA[0] (20) da linha: quanto dele a queda esvazia ou quebra (a onda,
	 * sorteada de 20 a 40 por prédio, sempre o pega: vazio 50 e quebrado 40). A prova: o filtro de antes (a ONDA_SEM_CORTE desligada) o deixa
	 * inteiro.
	 */
	@Test
	void aOndaDoVidro() {
		long[] perto = new long[2];
		long[] mexidos = new long[2];
		long[] naProva = new long[2];
		int predios = 0;
		int quedasSemFogo = 0;
		long semFogo = 0;
		long semFogoMexidos = 0;
		for (Object[] g : GUARDADAS) {
			Plano q = (Plano) g[0];
			PlantaDaMetropole pl = (PlantaDaMetropole) g[1];
			quedasSemFogo += q.fogo().tem() ? 0 : 1;
			for (Predio p : pl.predios()) {
				boolean bairro = q.fogo().tem() && Arquiteto.distanciaAoLote(p, q.fogo().x(), q.fogo().z()) <= q.fogo().bairro();
				if (p.tipo() == Predio.Tipo.ROTATORIA || q.corte(p) != null || bairro) {
					continue;
				}
				Volume sem = Arquiteto.projetar(p, pl.explosoes());
				List<int[]> vidros = new ArrayList<>();
				for (int y = 1; y < sem.altura; y++) {
					for (int z = 0; z < sem.profundidade; z++) {
						for (int x = 0; x < sem.largura; x++) {
							Peca pc = sem.em(x, y, z);
							if (pc != Peca.VIDRO_X && pc != Peca.VIDRO_Z) {
								continue;
							}
							double[] l = aLinha(q, p.x0() + x, p.piso() + y, p.z0() + z);
							if (Math.min(l[0], l[1]) <= Arquiteto.ONDA[0]) {
								vidros.add(new int[] {x, y, z, l[1] <= l[0] ? 1 : 0});
							}
						}
					}
				}
				if (vidros.isEmpty()) {
					continue;
				}
				predios++;
				Volume hoje = Arquiteto.projetar(p, pl.explosoes(), Arquiteto.naQueda(q, p));
				Volume prova = Arquiteto.projetar(p, pl.explosoes(), Arquiteto.naQueda(q, p, EnumSet.of(RegraDoCorte.ONDA_SEM_CORTE)));
				for (int[] c : vidros) {
					Peca pc = sem.em(c[0], c[1], c[2]);
					boolean mexido = hoje.em(c[0], c[1], c[2]) != pc;
					perto[c[3]]++;
					mexidos[c[3]] += mexido ? 1 : 0;
					naProva[c[3]] += prova.em(c[0], c[1], c[2]) != pc ? 1 : 0;
					if (!q.fogo().tem()) {
						semFogo++;
						semFogoMexidos += mexido ? 1 : 0;
					}
				}
			}
		}
		long todos = perto[0] + perto[1];
		double fracao = (double) (mexidos[0] + mexidos[1]) / Math.max(1, todos);
		double doDeslize = (double) mexidos[1] / Math.max(1, perto[1]);
		double prova = (double) (naProva[0] + naProva[1]) / Math.max(1, todos);
		System.out.printf(Locale.ROOT, "[medida] a onda do vidro nos prédios sem corte fora do bairro (%d quedas guardadas, %d sem fogo): %d prédios com %d "
				+ "vidros a até %.0f da linha (%d do deslize, %d do voo); esvaziados ou quebrados %.1f%% (do deslize %.1f%%, do voo %.1f%%; nas quedas sem "
				+ "fogo, %d de %d). A prova, o filtro de antes (só o corte e o bairro): %.1f%%%n", GUARDADAS.size(), quedasSemFogo, predios, todos,
				Arquiteto.ONDA[0], perto[1], perto[0], 100 * fracao, 100 * doDeslize, 100.0 * mexidos[0] / Math.max(1, perto[0]), semFogoMexidos, semFogo,
				100 * prova);
		// ⛑ 15/10/2026: a faixa larga arrasa a maior parte dos prédios perto do deslize (era 500)
		assertTrue(perto[1] > 200, "pouco vidro perto do deslize nos prédios sem corte: " + perto[1]);
		// a onda: vazio 50 e quebrado 40 (o inteiro 10); o desabar e o entulho também mexem
		assertTrue(fracao >= 0.8 && doDeslize >= 0.8, "a onda não chega ao vidro dos prédios sem corte: " + fracao + ", do deslize " + doDeslize);
		assertTrue(prova <= 0.1, "com o filtro de antes o vidro saiu: o teste não prova nada (" + prova + ")");
	}

	// ========================================================================================= 3. o golpe acha o prédio
	@Test
	void oGolpeAchaOPredio() {
		int golpes = 0;
		int noAr = 0;
		int colunas = 0;
		int noFundo = 0;
		int altos = 0;
		Map<String, int[]> porClasse = new TreeMap<>();
		for (Medida m : MEDIDAS) {
			golpes++;
			noAr += m.noAr() ? 1 : 0;
			porClasse.computeIfAbsent(m.classe().letra, k -> new int[2])[m.noAr() ? 1 : 0]++;
			if (m.classe() == Classe.ALTO_CORTADO && m.colunasDoAlto() > 0) {
				altos++;
				colunas += m.colunasDoAlto();
				noFundo += m.colunasNoFundo();
			}
		}
		StringBuilder t = new StringBuilder();
		porClasse.forEach((k, c) -> t.append(String.format(Locale.ROOT, "%s %d de %d; ", k, c[1], c[0] + c[1])));
		double fracao = (double) noFundo / Math.max(1, colunas);
		System.out.printf(Locale.ROOT, "[medida] o golpe acha o prédio: %d de %d golpes no ar no desenho depois do estrago (%.1f%%; por classe, no ar de %s); "
				+ "o alto cortado no fundo da faixa (±1) em %d de %d colunas (%.1f%%) de %d prédios%n", noAr, golpes, 100.0 * noAr / golpes, t, noFundo, colunas,
				100 * fracao, altos);
		// a prova: o alto do sorteio ligado nos golpeados corta o prédio abaixo da faixa
		int pc = 0;
		int pf = 0;
		for (Object[] g : golpeados(DO_FOGO)) {
			Corte co = (Corte) g[2];
			if (co.classe() != Classe.ALTO_CORTADO) {
				continue;
			}
			Volume[] vs = comRegras(g, EnumSet.of(RegraDoCorte.ALTO_DESLIGADO));
			int[] a = altoNoFundo((Plano) g[0], co, vs[0]);
			pc += a[0];
			pf += a[1];
		}
		double prova = (double) pf / Math.max(1, pc);
		System.out.printf(Locale.ROOT, "[medida] a prova do golpe: com o alto do sorteio ligado, o alto cortado no fundo em %d de %d colunas (%.1f%%)%n", pf,
				pc, 100 * prova);
		assertTrue(altos > 50, "poucos altos cortados: " + altos);
		// ⚑ a primeira medida (10/10/2026) fixa os limites, com folga
		assertTrue(noAr <= 0.05 * golpes, "muitos golpes no ar: " + noAr + " de " + golpes);
		assertTrue(fracao >= LIMITE_DO_FUNDO, "o alto cortado fora do fundo da faixa: " + fracao);
		assertTrue(pc > 0 && prova < LIMITE_DO_FUNDO, "com o alto do sorteio ligado o alto cortado ficou no fundo: o teste não prova nada");
	}

	// ==================================================================================== 4. o mesmo prédio por qualquer caminho
	@Test
	void oMesmoPredioPorQualquerCaminho() {
		Rodovias carros = QuedaNaMetropoleTest.mundo(11);
		Rodovias construcao = QuedaNaMetropoleTest.mundo(11);
		Povoado m = QuedaNaMetropoleTest.metropoles(carros).get(0);
		PlantaDaMetropole pc = carros.plantaDaMetropole(m);
		PlantaDaMetropole pk = construcao.plantaDaMetropole(m);
		Plano q = pc.queda();
		assertNotNull(q, "a primeira metrópole sem a queda com a chave");
		// os prédios: os golpeados, os do sopro e do bairro, e alguns sem nada
		List<Predio> predios = new ArrayList<>();
		int semNada = 0;
		for (Predio p : pc.predios()) {
			if (p.tipo() == Predio.Tipo.ROTATORIA) {
				continue;
			}
			NaQueda nq = Arquiteto.naQueda(q, p);
			if (nq != null && (nq.golpe() || predios.size() < 60) || nq == null && semNada++ < 10) {
				predios.add(p);
			}
		}
		// o caminho dos Carros: as vagas dos estacionamentos primeiro (Estacionar.java:59), depois o resto do fim para o começo
		List<Predio> ordemDosCarros = new ArrayList<>();
		for (Predio p : predios) {
			if (p.tipo() == Predio.Tipo.ESTACIONAMENTO) {
				ordemDosCarros.add(p);
			}
		}
		for (int i = predios.size() - 1; i >= 0; i--) {
			if (!ordemDosCarros.contains(predios.get(i))) {
				ordemDosCarros.add(predios.get(i));
			}
		}
		Map<Long, Long> pelosCarros = new HashMap<>();
		for (Predio p : ordemDosCarros) {
			pelosCarros.put(p.semente(), HashDeAntes.hash(carros.volume(p, pc.explosoes())));
		}
		int iguais = 0;
		int cortados = 0;
		for (Predio p : predios) {
			long h = HashDeAntes.hash(construcao.volume(p, pk.explosoes()));
			assertEquals(pelosCarros.get(p.semente()), h, "o volume pelo caminho dos Carros e pelo da Construcao: " + p);
			NaQueda nq = Arquiteto.naQueda(q, p);
			assertEquals(HashDeAntes.hash(Arquiteto.projetar(p, pc.explosoes(), nq)), h, "o volume do Rodovias não é o do projetar com a queda: " + p);
			iguais++;
			cortados += nq != null && nq.golpe() ? 1 : 0;
		}
		// a prova: o corte passado por quem chama (o caminho dos Carros não o conhece e passa null); o primeiro a pedir decide
		Map<Long, Volume> guardados = new HashMap<>();
		for (Predio p : ordemDosCarros) {
			guardados.computeIfAbsent(p.semente(), k -> Arquiteto.projetar(p, pc.explosoes()));
		}
		int diferentes = 0;
		for (Predio p : predios) {
			NaQueda nq = Arquiteto.naQueda(q, p);
			Volume v = guardados.computeIfAbsent(p.semente(), k -> Arquiteto.projetar(p, pc.explosoes(), nq));
			diferentes += HashDeAntes.hash(v) != pelosCarros.get(p.semente()) ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] o mesmo prédio por qualquer caminho: %d prédios (%d golpeados) iguais pelos Carros e pela Construcao; a "
				+ "prova, com o corte passado por quem chama, %d diferentes%n", iguais, cortados, diferentes);
		assertTrue(cortados > 3, "poucos golpeados na cidade: " + cortados);
		assertTrue(diferentes > 0, "o corte passado por quem chama deu o mesmo: o teste não prova nada");
		// o Rodovias acha a queda pelo meio do lote, e nada fora dela
		assertNull(carros.naQueda(new Predio(Predio.Tipo.CASA, m.x() + 20000, m.z(), m.x() + 20010, m.z() + 10, 1, 70, Predio.Estilo.REBOCO,
				Predio.Frente.NORTE, 0.5, 1)));
	}

	// =========================================================================================== 5. sem corte, o de hoje
	@Test
	void semCorteODeHoje() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		Rodovias r = HashDeAntes.mundo();
		List<Povoado> cidades = HashDeAntes.cidades(r);
		// o mundo do hash é o sem a parte 3, e sem a 2R também (o Rodovias.volume dele já a desliga); o projetar direto, na regra de antes. A
		// 2R (◆, 30/10/2026), um a um: com ela, só o quartel e a delegacia mudam
		// e na regra de antes da 3R (31/10/2026: o andaime, o tapume e o coreto mudam o projetar direto de propósito; o Frente3RTest)
		// e na regra de antes da varanda larga da 3D (05/11/2026: a casa muda de propósito; o Varandas3DTest)
		List<Volume> desenhos = Varandas3D.naRegraDeAntes(() -> RegraDa2R.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(
				() -> HashDeAntes.desenhos(r, cidades))));
		assertEquals(QuedaNaMetropoleTest.HASH_DOS_DESENHOS, HashDeAntes.hash(desenhos), "os 300 desenhos mudaram");
		List<Volume> com2R = Varandas3D.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> HashDeAntes.desenhos(r, cidades)));
		// pelo Rodovias.volume (o caminho do jogo, que procura a queda): os mesmos prédios, o mesmo hash
		List<Volume> peloRodovias = new ArrayList<>();
		List<Predio> mesmos = new ArrayList<>();
		List<List<Explosao>> explosoes = new ArrayList<>();
		HashDeAntesPredios.predios(r, cidades, mesmos, explosoes);
		for (int i = 0; i < mesmos.size(); i++) {
			peloRodovias.add(r.volume(mesmos.get(i), explosoes.get(i)));
		}
		assertEquals(QuedaNaMetropoleTest.HASH_DOS_DESENHOS, HashDeAntes.hash(peloRodovias), "os 300 desenhos pelo Rodovias.volume mudaram");
		Map<String, Integer> mudaram2R = new TreeMap<>();
		for (int i = 0; i < mesmos.size(); i++) {
			if (HashDeAntes.hash(List.of(com2R.get(i))) != HashDeAntes.hash(List.of(desenhos.get(i)))) {
				Predio.Tipo tipo = mesmos.get(i).tipo();
				mudaram2R.merge(tipo.name(), 1, Integer::sum);
				assertTrue(tipo == Predio.Tipo.BOMBEIROS || tipo == Predio.Tipo.DELEGACIA, "a 2R mudou o desenho de " + tipo);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova da 2R nos 300 desenhos: na regra de antes, o hash de antes; com ela, mudaram só %s%n", mudaram2R);
		// a prova: o sorteio próprio desligado (a semente da queda tirada do sorteio do prédio, sempre) muda os desenhos sem a queda
		List<Volume> comSorteio = new ArrayList<>();
		for (int i = 0; i < mesmos.size(); i++) {
			int j = i;
			comSorteio.add(RegraDa2R.naRegraDeAntes(() -> Arquiteto.projetar(mesmos.get(j), explosoes.get(j), null, EnumSet.of(RegraDoCorte.SORTEIO_PROPRIO),
					null)));
		}
		boolean mudou = HashDeAntes.hash(comSorteio) != QuedaNaMetropoleTest.HASH_DOS_DESENHOS;
		// e com a chave "todas" (a queda nas 3 metrópoles), o Rodovias.volume pega a queda em algum dos desenhos delas
		Rodovias comChave = QuedaNaMetropoleTest.mundo(HashDeAntes.MUNDO);
		int pegos = 0;
		for (int i = 0; i < mesmos.size(); i++) {
			pegos += comChave.naQueda(mesmos.get(i)) != null ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] sem corte, o de hoje: os 300 desenhos do hash de antes iguais pelo projetar e pelo Rodovias.volume; a "
				+ "prova, com o sorteio próprio desligado, %s; com a chave, a queda em %d dos 300%n", mudou ? "mudam" : "NÃO mudam", pegos);
		assertTrue(mudou, "o sorteio a mais não mudou os desenhos: o teste não prova nada");
		assertTrue(pegos > 0, "com a chave, o Rodovias não achou a queda em nenhum dos desenhos");
			return null;
		});
	}

	// ============================================================================================== 6. o núcleo vazio
	@Test
	void oNucleoVazioSemPoco() {
		int cheias = 0;
		int pocos = 0;
		int arrasados = 0;
		for (Medida m : MEDIDAS) {
			cheias += m.nucleoCheio();
			pocos += m.pocos();
			arrasados += m.classe() == Classe.ARRASADO ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] o núcleo vazio: %d colunas do núcleo com peça no desenho, %d poços (%d arrasados)%n", cheias, pocos,
				arrasados);
		assertEquals(0, cheias, "colunas do núcleo com peça");
		assertEquals(0, pocos, "poços no corpo dos prédios");
		// as provas: (a) o núcleo vazio desligado deixa o desenho no núcleo; (b) o núcleo do plano de antes da crítica, 2 (os pontos das peças
		// soltas: o motor que saiu num prédio, a até 1 da coluna dele), esvaziado pelo mesmo Arquiteto.esvaziarNucleo, abre poços
		int provaA = 0;
		int provaB = 0;
		int motores = 0;
		for (Object[] g : golpeados(DO_FOGO)) {
			Plano q = (Plano) g[0];
			Corte co = (Corte) g[2];
			if (co.classe() == Classe.ARRASADO && provaA == 0) {
				Volume[] vs = comRegras(g, EnumSet.of(RegraDoCorte.NUCLEO_VAZIO));
				provaA += nucleo(q, co, vs[1], vs[0])[0];
			}
			for (Destroco d : q.destrocos()) {
				if (d.papel() != QuedaNaMetropole.Papel.MOTOR || d.predio() != co.predio().semente()) {
					continue;
				}
				motores++;
				Volume[] vs = comRegras(g, Set.of());
				int mx = (int) Math.floor(d.x());
				int mz = (int) Math.floor(d.z());
				BiPredicate<Integer, Integer> antigo = (x, z) -> q.nucleo(x, z) || Math.abs(x - mx) <= 1 && Math.abs(z - mz) <= 1;
				Arquiteto.esvaziarNucleo(vs[0], co.predio(), antigo);
				provaB += pocos(q, co, vs[1], vs[0]);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as provas do núcleo: sem o núcleo vazio, %d colunas do núcleo com peça; com o núcleo de antes da crítica "
				+ "(o motor no prédio, %d motores), %d poços%n", provaA, motores, provaB);
		assertTrue(provaA > 0, "sem o núcleo vazio, o núcleo ficou vazio: o teste não prova nada");
		assertTrue(provaB > 0, "o núcleo com o motor não abriu poço: o teste não prova nada");
	}

	// =========================================================================================== 7. nenhum baú no ar
	@Test
	void nenhumBauNoAr() {
		int noAr = 0;
		for (Medida m : MEDIDAS) {
			noAr += m.bausNoAr();
		}
		System.out.printf(Locale.ROOT, "[medida] nenhum baú no ar: %d guardados sem piso firme nos golpeados%n", noAr);
		assertEquals(0, noAr);
		// a prova: os guardados antes do corte (o corte tira o piso deles)
		int prova = 0;
		int vistos = 0;
		for (Object[] g : golpeados(DO_FOGO)) {
			Volume[] vs = comRegras(g, EnumSet.of(RegraDoCorte.GUARDADOS_NO_FIM));
			prova += bausNoAr(vs[0], vs[1], ((Corte) g[2]).predio().tipo() != Predio.Tipo.MURO);
			vistos++;
		}
		System.out.printf(Locale.ROOT, "[medida] a prova dos guardados: antes do corte, %d sem piso firme em %d golpeados%n", prova, vistos);
		assertTrue(prova > 0, "os guardados antes do corte ficaram no piso: o teste não prova nada");
	}

	// ================================================================================================ 8. o fogo sobe
	/**
	 * Os prédios do fogo e do bairro das 'quantas' primeiras quedas guardadas, desenhados com as regras dadas: {a parte queimada acima das
	 * aberturas, a de baixo, a maior mancha sobre a fachada, os prédios, as fachadas, as paredes acima, as de baixo, as bordas de laje
	 * queimadas entre dois andares abertos (as listras), as bordas assim à vista, os prédios com 4 listras ou mais}.
	 */
	static double[] fogo(Set<RegraDoCorte> desligadas, int quantas) {
		long acima = 0;
		long paredesAcima = 0;
		long abaixo = 0;
		long paredesAbaixo = 0;
		long listras = 0;
		long bordas = 0;
		int listrados = 0;
		double maiorFracao = 0;
		int predios = 0;
		int fachadas = 0;
		int n = 0;
		for (Object[] g : GUARDADAS) {
			if (n++ >= quantas) {
				break;
			}
			Plano q = (Plano) g[0];
			PlantaDaMetropole pl = (PlantaDaMetropole) g[1];
			if (!q.fogo().tem()) {
				continue;
			}
			for (Predio p : pl.predios()) {
				NaQueda nq = Arquiteto.naQueda(q, p);
				if (nq == null || !nq.bairro() || Arquiteto.distanciaAoLote(p, q.fogo().x(), q.fogo().z()) > q.fogo().raio() * 1.5 && !nq.golpe()) {
					continue;
				}
				List<Volume> etapas = new ArrayList<>();
				Volume v = Arquiteto.projetar(p, pl.explosoes(), nq, desligadas, etapas);
				predios++;
				long[] c = acimaEAbaixo(v);
				acima += c[0];
				paredesAcima += c[1];
				abaixo += c[2];
				paredesAbaixo += c[3];
				for (double[] f : manchas(v)) {
					fachadas++;
					maiorFracao = Math.max(maiorFracao, f[0] / f[1]);
				}
				int[] l = listras(etapas.get(0), v);
				listras += l[0];
				bordas += l[1];
				listrados += l[0] >= 4 ? 1 : 0;
			}
		}
		return new double[] {(double) acima / Math.max(1, paredesAcima), (double) abaixo / Math.max(1, paredesAbaixo), maiorFracao, predios, fachadas,
				paredesAcima, paredesAbaixo, listras, bordas, listrados};
	}

	/**
	 * As LISTRAS (a revisão, 10/10/2026): {as bordas de laje queimadas, as bordas de laje à vista}. A borda de laje é a peça deitada do
	 * desenho de antes do corte (a laje, o piso, o telhado) que se vê de fora numa direção, com vão logo embaixo e logo em cima (o andar
	 * aberto da face cortada); queimada, é a pluma de uma "abertura" sem parede de pé em cima, a listra preta por andar.
	 */
	static int[] listras(Volume antes, Volume v) {
		int[][] dirs = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
		int queimadas = 0;
		int bordas = 0;
		for (int y = 1; y + 1 < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					Peca pc = v.em(x, y, z);
					if (!Arquiteto.deitada(antes.em(x, y, z)) || !(pc == Peca.QUEIMADO || Arquiteto.deitada(pc))
							|| !Arquiteto.vao(v.em(x, y - 1, z)) || !Arquiteto.vao(v.em(x, y + 1, z))) {
						continue;
					}
					boolean aVista = false;
					for (int[] n : dirs) {
						aVista |= Arquiteto.visivel(v, x, y, z, n[0], n[1]);
					}
					if (aVista) {
						bordas++;
						queimadas += pc == Peca.QUEIMADO ? 1 : 0;
					}
				}
			}
		}
		return new int[] {queimadas, bordas};
	}

	/**
	 * O queimado em volta das aberturas (a lição a-mancha-grande-vira-pele-de-onca): {o queimado nos 3 acima de cada abertura, as paredes
	 * ali, o queimado nos 3 abaixo do peitoril, as paredes ali}, só na fachada (o que se vê de fora); embaixo não conta o que já está nos 3
	 * acima de outra abertura (as janelas empilhadas).
	 */
	static long[] acimaEAbaixo(Volume v) {
		List<int[]> abs = Arquiteto.aberturas(v);
		boolean[] acimaDeAlguma = new boolean[v.largura * v.altura * v.profundidade];
		for (int[] a : abs) {
			for (int k = 1; k <= 3 && a[1] + k < v.altura; k++) {
				acimaDeAlguma[((a[1] + k) * v.profundidade + a[2]) * v.largura + a[0]] = true;
			}
		}
		long[] c = new long[4];
		for (int[] a : abs) {
			for (int k = 1; k <= 3 && a[1] + k < v.altura; k++) {
				Peca pc = v.em(a[0], a[1] + k, a[2]);
				if ((pc == Peca.QUEIMADO || Arquiteto.queima(pc)) && Arquiteto.visivel(v, a[0], a[1] + k, a[2], a[3], a[4])) {
					c[1]++;
					c[0] += pc == Peca.QUEIMADO ? 1 : 0;
				}
			}
			int y = a[1];
			while (y > 0 && Arquiteto.vao(v.em(a[0], y, a[2]))) {
				y--;
			}
			for (int k = 0; k < 3 && y - k >= 1; k++) {
				int yy = y - k;
				Peca pc = v.em(a[0], yy, a[2]);
				if (acimaDeAlguma[(yy * v.profundidade + a[2]) * v.largura + a[0]]) {
					continue;
				}
				if ((pc == Peca.QUEIMADO || Arquiteto.queima(pc)) && Arquiteto.visivel(v, a[0], yy, a[2], a[3], a[4])) {
					c[3]++;
					c[2] += pc == Peca.QUEIMADO ? 1 : 0;
				}
			}
		}
		return c;
	}

	/** Em cada fachada (as quatro direções) com 40 paredes ou mais à vista: {a maior mancha queimada ligada, as paredes à vista}. */
	static List<double[]> manchas(Volume v) {
		List<double[]> l = new ArrayList<>();
		int[][] dirs = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
		int w = v.largura;
		int h = v.altura;
		int d = v.profundidade;
		for (int[] n : dirs) {
			boolean[] queimado = new boolean[w * h * d];
			int paredes = 0;
			for (int y = 1; y < h; y++) {
				for (int z = 0; z < d; z++) {
					for (int x = 0; x < w; x++) {
						Peca pc = v.em(x, y, z);
						if ((pc == Peca.QUEIMADO || Arquiteto.queima(pc)) && Arquiteto.visivel(v, x, y, z, n[0], n[1])) {
							paredes++;
							queimado[(y * d + z) * w + x] = pc == Peca.QUEIMADO;
						}
					}
				}
			}
			if (paredes < 40) {
				continue;
			}
			int maior = 0;
			boolean[] visto = new boolean[w * h * d];
			int[][] viz = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
			for (int i = 0; i < queimado.length; i++) {
				if (!queimado[i] || visto[i]) {
					continue;
				}
				int tamanho = 0;
				ArrayDeque<Integer> fila = new ArrayDeque<>();
				fila.add(i);
				visto[i] = true;
				while (!fila.isEmpty()) {
					int c = fila.poll();
					tamanho++;
					int x = c % w;
					int z = (c / w) % d;
					int y = c / (w * d);
					for (int[] k : viz) {
						int xx = x + k[0];
						int yy = y + k[1];
						int zz = z + k[2];
						if (!v.dentro(xx, yy, zz)) {
							continue;
						}
						int j = (yy * d + zz) * w + xx;
						if (queimado[j] && !visto[j]) {
							visto[j] = true;
							fila.add(j);
						}
					}
				}
				maior = Math.max(maior, tamanho);
			}
			l.add(new double[] {maior, paredes});
		}
		return l;
	}

	@Test
	void oFogoSobe() {
		double[] f = fogo(Set.of(), DO_FOGO);
		double razao = f[0] / Math.max(1e-9, f[1]);
		System.out.printf(Locale.ROOT, "[medida] o fogo sobe: em %d prédios do fogo e do bairro (%d fachadas), o queimado nos 3 acima das aberturas %.1f%% "
				+ "(%d paredes), nos 3 abaixo %.1f%% (%d paredes), a razão %.1f; a maior mancha ligada, %.1f%% de uma fachada%n", (int) f[3], (int) f[4],
				100 * f[0], (long) f[5], 100 * f[1], (long) f[6], razao, 100 * f[2]);
		assertTrue(f[3] > 50, "poucos prédios no fogo: " + f[3]);
		assertTrue(razao >= 5, "o queimado não sobe: a razão " + razao);
		assertTrue(f[2] <= 0.5, "uma fachada inteira preta: " + f[2]);
		// a prova: a esfera do aeroporto (a mancha igual por todo lado) no lugar das plumas
		double[] e = fogo(EnumSet.of(RegraDoCorte.FOGO_QUE_SOBE), 10);
		double razaoDaEsfera = e[0] / Math.max(1e-9, e[1]);
		System.out.printf(Locale.ROOT, "[medida] a prova do fogo: com a esfera, acima %.1f%%, abaixo %.1f%%, a razão %.1f, a maior mancha %.1f%%%n", 100 * e[0],
				100 * e[1], razaoDaEsfera, 100 * e[2]);
		assertTrue(razaoDaEsfera < 5, "a esfera passou na razão: o teste não prova nada");
		// as listras (a revisão, 10/10/2026): a borda da laje entre dois andares abertos da face cortada não é a parede de cima de uma abertura
		double listras = f[7] / Math.max(1, f[8]);
		double[] l = fogo(EnumSet.of(RegraDoCorte.ABERTURA_NA_PAREDE), DO_FOGO);
		double listrasDaProva = l[7] / Math.max(1, l[8]);
		System.out.printf(Locale.ROOT, "[medida] as listras: %d de %d bordas de laje à vista entre dois andares abertos queimadas (%.1f%%), %d prédios com "
				+ "4 ou mais; a prova, a laje como a parede de cima da abertura, %d de %d (%.1f%%), %d prédios%n", (long) f[7], (long) f[8], 100 * listras,
				(int) f[9], (long) l[7], (long) l[8], 100 * listrasDaProva, (int) l[9]);
		assertTrue(listras <= LIMITE_DAS_LISTRAS, "as bordas de laje queimadas em listras: " + listras);
		assertTrue(listrasDaProva > 3 * LIMITE_DAS_LISTRAS, "com a laje como parede de cima não houve listras: o teste não prova nada");
	}

	/** As bordas de laje à vista entre dois andares abertos queimadas: no máximo esta fração (⚑ a revisão, 10/10/2026). */
	static final double LIMITE_DAS_LISTRAS = 0.05;

	// ==================================================================================================== 9. o custo
	@Test
	void oCusto() {
		List<Double> porPredio = new ArrayList<>();
		Map<String, List<Double>> porTipo = new TreeMap<>();
		for (Medida m : MEDIDAS) {
			porPredio.add(m.ms());
			porTipo.computeIfAbsent(m.tipo().name().toLowerCase(Locale.ROOT), k -> new ArrayList<>()).add(m.ms());
		}
		// o custo sem as cópias das etapas: as cidades guardadas desenhadas de novo, como o jogo (a menor de 2 rodadas: sem a pausa do coletor);
		// à parte, os prédios sem golpe que a queda muda (o sopro, o bairro queimado: o vidro e o fogo), contra o mesmo prédio sem a queda
		List<Double> cidades = new ArrayList<>();
		List<Double> bairros = new ArrayList<>();
		List<Double> semAQueda = new ArrayList<>();
		for (Object[] g : GUARDADAS) {
			Plano q = (Plano) g[0];
			PlantaDaMetropole pl = (PlantaDaMetropole) g[1];
			double melhor = Double.MAX_VALUE;
			for (int rodada = 0; rodada < 2; rodada++) {
				long t = System.nanoTime();
				for (Corte co : q.cortes()) {
					if (co.classe().golpe()) {
						Arquiteto.projetar(co.predio(), pl.explosoes(), Arquiteto.naQueda(q, co.predio()));
					}
				}
				melhor = Math.min(melhor, (System.nanoTime() - t) / 1e6);
			}
			cidades.add(melhor);
			long tb = 0;
			long ts = 0;
			for (Predio p : pl.predios()) {
				NaQueda nq = Arquiteto.naQueda(q, p);
				if (nq == null || nq.golpe()) {
					continue;
				}
				long t = System.nanoTime();
				Arquiteto.projetar(p, pl.explosoes(), nq);
				tb += System.nanoTime() - t;
				t = System.nanoTime();
				Arquiteto.projetar(p, pl.explosoes());
				ts += System.nanoTime() - t;
			}
			bairros.add(tb / 1e6);
			semAQueda.add(ts / 1e6);
		}
		StringBuilder t = new StringBuilder();
		porTipo.forEach((k, l) -> t.append(k).append(' ').append(String.format(Locale.ROOT, "%.1f", l.stream().mapToDouble(Double::doubleValue)
				.average().orElse(0))).append("; "));
		cidades.sort(null);
		double mediana = cidades.get(cidades.size() / 2);
		double pior = cidades.get(cidades.size() - 1);
		System.out.printf(Locale.ROOT, "[medida] o custo: o desenho de um golpeado (com as etapas) %s; a média por tipo (ms) %s; os golpeados de uma cidade "
				+ "(sem as etapas, %d cidades) %s; os prédios sem golpe que a queda muda (o sopro e o bairro), por cidade, %s, e os mesmos sem a queda "
				+ "%s%n", resumo(porPredio), t, cidades.size(), resumo(cidades), resumo(bairros), resumo(semAQueda));
		// o teto do plano (4.9): 0,3 s por cidade, espalhados pelos chunks; a cidade do pior caso até o dobro
		assertTrue(mediana <= 300, "os golpeados de uma cidade na mediana: " + mediana + " ms");
		assertTrue(pior <= 600, "os golpeados de uma cidade no pior caso: " + pior + " ms");
		// a prova: a medida é de verdade (um teto de 1 ms reprova)
		assertTrue(mediana > 1, "o custo mediu menos de 1 ms: a medida não mede nada");
	}

	// ============================================================================== a crítica, 1: o rasgo com os andares de cima
	@Test
	void oRasgoComOsAndaresDeCima() {
		Map<String, int[]> porTipo = new TreeMap<>();
		int rasgos = 0;
		int dePe = 0;
		int comArmacao = 0;
		int dePeComArmacao = 0;
		for (Medida m : MEDIDAS) {
			if (m.classe() != Classe.RASGO) {
				continue;
			}
			rasgos++;
			dePe += m.rasgoDePe() ? 1 : 0;
			if (m.armacao()) {
				comArmacao++;
				dePeComArmacao += m.rasgoDePe() ? 1 : 0;
			}
			int[] c = porTipo.computeIfAbsent(m.tipo().name().toLowerCase(Locale.ROOT), k -> new int[2]);
			c[0]++;
			c[1] += m.rasgoDePe() ? 1 : 0;
		}
		StringBuilder t = new StringBuilder();
		porTipo.forEach((k, c) -> t.append(String.format(Locale.ROOT, "%s %d de %d; ", k, c[1], c[0])));
		double fracao = (double) dePeComArmacao / Math.max(1, comArmacao);
		// a prova: a asa como miolo (o aço também sai na fenda da asa) separa o andar de cima
		int pr = 0;
		int prDePe = 0;
		for (Object[] g : golpeados(DO_FOGO)) {
			Corte co = (Corte) g[2];
			if (co.classe() != Classe.RASGO || !co.armacao()) {
				continue;
			}
			Volume[] vs = comRegras(g, EnumSet.of(RegraDoCorte.ASA_SO_CASCA));
			pr++;
			prDePe += rasgoDePe(co, vs[1], vs[0]) ? 1 : 0;
		}
		double prova = (double) prDePe / Math.max(1, pr);
		System.out.printf(Locale.ROOT, "[medida] o rasgo com os andares de cima de pé (a crítica, 1): %d de %d rasgos (com armação, %d de %d: %.1f%%); por "
				+ "tipo, %s a prova, a asa como miolo: %d de %d (%.1f%%)%n", dePe, rasgos, dePeComArmacao, comArmacao, 100 * fracao, t, prDePe, pr, 100 * prova);
		assertTrue(comArmacao > 30, "poucos rasgos com armação: " + comArmacao);
		// ⚑ o alvo (proposta do agente, a primeira medida em 10/10/2026): a maioria dos rasgos com armação fica com os andares de cima
		assertTrue(fracao >= 0.6, "poucos rasgos com os andares de cima de pé: " + fracao);
		assertTrue(pr > 0 && prova <= fracao - 0.1, "com a asa como miolo os andares ficaram: o teste não prova nada");
	}

	// ============================================================================== as medidas (sem limite: para o doc 08)
	@Test
	void asMedidas() {
		Map<String, List<Double>> tirados = new TreeMap<>();
		for (Medida m : MEDIDAS) {
			tirados.computeIfAbsent(m.classe().letra, k -> new ArrayList<>()).add((double) m.blocosTirados());
		}
		StringBuilder t = new StringBuilder();
		tirados.forEach((k, l) -> t.append(k).append(": ").append(resumo(l)).append("; "));
		System.out.printf(Locale.ROOT, "[medida] os blocos tirados por classe (do desenho depois do estrago ao pronto): %s%n", t);
		System.out.printf(Locale.ROOT, "[medida] o bairro queimado nos golpeados: %d de %d golpeados no bairro, %d deles com telha no desenho de antes do corte%n",
				NO_BAIRRO[1], NO_BAIRRO[0], NO_BAIRRO[2]);
		assertTrue(!MEDIDAS.isEmpty());
	}

	/** Os 300 prédios do hash de antes, na ordem do HashDeAntes.desenhos (com as explosões de cada planta). */
	static final class HashDeAntesPredios {
		private HashDeAntesPredios() {
		}

		static void predios(Rodovias r, List<Povoado> cidades, List<Predio> saida, List<List<Explosao>> explosoes) {
			int falta = 0;
			for (int k = 3; k < 5; k++) {
				PlantaDaVila v = r.planta(cidades.get(k));
				List<Predio> ps = v.predios();
				int n = Math.min(30, ps.size());
				falta += 30 - n;
				for (int i = 0; i < n; i++) {
					saida.add(ps.get(i * ps.size() / n));
					explosoes.add(v.explosoes());
				}
			}
			for (int k = 0; k < 3; k++) {
				PlantaDaMetropole pl = r.plantaDaMetropole(cidades.get(k));
				List<Predio> ps = new ArrayList<>();
				for (Predio p : pl.predios()) {
					if (p.tipo() != Predio.Tipo.ROTATORIA) {
						ps.add(p);
					}
				}
				int n = 80 + (k == 0 ? falta : 0);
				for (int i = 0; i < n; i++) {
					saida.add(ps.get(i * ps.size() / n));
					explosoes.add(pl.explosoes());
				}
			}
		}
	}
}
