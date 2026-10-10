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
 *    e mais de 16 de alto: a crítica, 5c) e nenhuma parede sozinha mais alta que 12; a prova, o Balanco desligado;
 * 3. o golpe acha o prédio: a fração dos golpes no ar, medida contra o desenho DEPOIS do estrago (a crítica, 18), e o alto de cada alto
 *    cortado no fundo da faixa (±1); a prova, o alto do sorteio ligado nos golpeados;
 * 4. o mesmo prédio por qualquer caminho: o Rodovias.volume pedido pelo caminho dos Carros (os estacionamentos primeiro) e pelo da
 *    Construcao dá o mesmo Volume; a prova, o corte passado por quem chama (o caminho dos Carros não o conhece);
 * 5. sem corte, o de hoje: os 300 desenhos do hash de antes, pelo projetar e pelo Rodovias.volume; a prova, o sorteio próprio desligado;
 * 6. o núcleo vazio, sem poço (a crítica, 2): nenhuma peça sólida nas colunas do núcleo, e nenhuma coluna esvaziada dentro do corpo de um
 *    prédio que o corte não arrasa ali; as provas, o núcleo vazio desligado e o núcleo do plano de antes da crítica (o motor a 15 de lado);
 * 7. nenhum baú no ar: todo guardado em cima de um piso firme; a prova, os guardados antes do corte;
 * 8. o fogo sobe: o queimado dos 3 blocos acima das aberturas contra os 3 de baixo, 5 para 1 ou mais, e a maior mancha queimada ligada de
 *    cada fachada abaixo do teto (sem parede inteira preta); a prova, a esfera do PrediosDoAeroporto.queimar;
 * 9. o custo: o desenho dos golpeados de uma cidade contra o teto do plano (4.9: 0,3 s); a prova, um teto de 1 ms reprova;
 * e a crítica, 1: os rasgos com os andares de cima de pé, por tipo; a prova, a asa como miolo.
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
			int blocosTirados, double ms) {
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
		for (long sal : QuedaNaMetropoleTest.SAIS) {
			if (quedas >= QUEDAS) {
				break;
			}
			Rodovias r = QuedaNaMetropoleTest.mundo(sal);
			for (Povoado m : QuedaNaMetropoleTest.metropoles(r)) {
				if (quedas >= QUEDAS) {
					break;
				}
				PlantaDaMetropole pl = QuedaNaMetropoleTest.planta(r, m, todas);
				Plano q = pl.queda();
				if (q == null) {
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
		System.out.printf(Locale.ROOT, "[medida] os prédios cortados: %d golpeados em %d quedas, %.1f s%n", MEDIDAS.size(), quedas,
				(System.nanoTime() - t0) / 1e9);
	}

	@AfterAll
	static void soltar() {
		MEDIDAS.clear();
		GUARDADAS.clear();
		POR_CIDADE.clear();
	}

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
		return new Medida(indice, co.classe(), p.tipo(), co.armacao(), soltas(v), Balanco.pendurados(v, antes), finos[0], finos[1],
				noAr(co, antes), alto[0], alto[1], nucleo[0], nucleo[1], bausNoAr(v, antes, p.tipo() != Predio.Tipo.MURO),
				co.classe() == Classe.RASGO && rasgoDePe(co, antes, v), solidos(antes), solidos(antes) - solidos(v), ms);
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
		assertEquals(0, pendurados + colunas + paredes, exemplos.toString());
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
		Rodovias r = HashDeAntes.mundo();
		List<Povoado> cidades = HashDeAntes.cidades(r);
		List<Volume> desenhos = HashDeAntes.desenhos(r, cidades);
		assertEquals(QuedaNaMetropoleTest.HASH_DOS_DESENHOS, HashDeAntes.hash(desenhos), "os 300 desenhos mudaram");
		// pelo Rodovias.volume (o caminho do jogo, que procura a queda): os mesmos prédios, o mesmo hash
		List<Volume> peloRodovias = new ArrayList<>();
		List<Predio> mesmos = new ArrayList<>();
		List<List<Explosao>> explosoes = new ArrayList<>();
		HashDeAntesPredios.predios(r, cidades, mesmos, explosoes);
		for (int i = 0; i < mesmos.size(); i++) {
			peloRodovias.add(r.volume(mesmos.get(i), explosoes.get(i)));
		}
		assertEquals(QuedaNaMetropoleTest.HASH_DOS_DESENHOS, HashDeAntes.hash(peloRodovias), "os 300 desenhos pelo Rodovias.volume mudaram");
		// a prova: o sorteio próprio desligado (a semente da queda tirada do sorteio do prédio, sempre) muda os desenhos sem a queda
		List<Volume> comSorteio = new ArrayList<>();
		for (int i = 0; i < mesmos.size(); i++) {
			comSorteio.add(Arquiteto.projetar(mesmos.get(i), explosoes.get(i), null, EnumSet.of(RegraDoCorte.SORTEIO_PROPRIO), null));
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
	 * aberturas, a de baixo, a maior mancha sobre a fachada, os prédios, as fachadas, as paredes acima, as de baixo}.
	 */
	static double[] fogo(Set<RegraDoCorte> desligadas, int quantas) {
		long acima = 0;
		long paredesAcima = 0;
		long abaixo = 0;
		long paredesAbaixo = 0;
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
				Volume v = Arquiteto.projetar(p, pl.explosoes(), nq, desligadas, null);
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
			}
		}
		return new double[] {(double) acima / Math.max(1, paredesAcima), (double) abaixo / Math.max(1, paredesAbaixo), maiorFracao, predios, fachadas,
				paredesAcima, paredesAbaixo};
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
	}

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
