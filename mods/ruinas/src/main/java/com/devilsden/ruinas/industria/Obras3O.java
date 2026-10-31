package com.devilsden.ruinas.industria;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.industria.Desenhos.Marco;
import com.devilsden.ruinas.industria.Desenhos.Veiculo;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;

/**
 * A INDÚSTRIA E A ENERGIA POR FORA (a decoração parte 3, a onda 3, a frente 3O, 31/10/2026; a lista 3.6; tudo proposta do agente): o que a
 * frente põe nas obras de antes, DEPOIS do suporte delas e num sorteio PRÓPRIO (a semente do lote com o SAL: o r do desenho não anda, e o
 * resto do lote sai igual), só onde está vazio (de y = 1 para cima; o chão de y = 0 fica), longe dos veículos pedidos pelo desenho (o Carros
 * os põe só onde está livre) e fora do que a decoração mobília (o daDecoracao: os cômodos com teto, o buraco no teto, as células
 * encostadas neles e o caminho do buraco; o pátio de fora é das Ruínas):
 * <ul>
 * <li>a BOBINA DE AÇO nas filas de 2 a 5 no pátio da metalúrgica (50% delas, de 3 a 8) e do armazém (20%); o MOITÃO na corrente da ponte
 * rolante do dente de serra (40%) e a BOBINA PENDURADA nele (8%);</li>
 * <li>a BOMBA CENTRÍFUGA em fila de 2 a 6 perto dos tanques da química (60%); o CONTENTOR IBC e a BOMBONA em fila de 3 a 10 (a química 60%,
 * os silos e o armazém 30%);</li>
 * <li>o CARRETEL DE CABO de 1 a 3 (25% dos lotes de planta, 40% dos pátios de subestação), às vezes deitado como mesa com as CADEIRAS;</li>
 * <li>a PLACA DE SEGURANÇA nas paredes de fora (a fileira dos EPIs perto das portas em 50% delas, a seta, a mão) e a do raio no alambrado
 * e na casa de comando das subestações;</li>
 * <li>a CHAVE SECCIONADORA na base de viga entre o transformador e o pórtico (o lote SUBESTACAO e a subestação da metrópole, 85% dos
 * transformadores) e no pórtico do pátio pequeno (40%);</li>
 * <li>o SAQUE DO COBRE (a cena rara, no máximo uma por distrito: PlantaDaIndustria): a canaleta aberta com os tocos de cabo e as tampas
 * arrancadas (60% só ela; 40% o pátio inteiro: as lâminas das seccionadoras levadas, as aletas dos transformadores encostadas no alambrado,
 * os carretéis vazios), o rombo no alambrado (50%) e o lugar da picape dos ladrões (10%, o marco "picape_do_saque": a picape com o cabo na
 * caçamba é um extra do Carros, a frente 3C).</li>
 * </ul>
 * Os marcos novos (no fim da lista: os de antes ficam na mesma ordem) levam a câmera do /dd obras3o. Na RegraDa3O de antes, nada disto.
 */
public final class Obras3O {
	/** O sal do sorteio da 3O nas obras (a semente do lote, ou da subestação, com ele). */
	public static final long SAL = 0x3D30_0B5A_C0B4_2250L;
	/** A chance do saque do cobre num distrito (um no máximo; ~1 em 3, a ficha). */
	public static final double CHANCE_DO_SAQUE = 0.5;
	/** Os rumos de cada placa (0 norte = −v, 1 leste = +u, 2 sul = +v, 3 oeste = −u): o passo {du, dv}. */
	static final int[][] PASSO = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
	/** Até onde a decoração procura a célula com teto em volta da sem teto (o Comodos.ALCANCE_DO_BURACO dela). */
	static final int BURACO = 16;
	/** O teto que a decoração procura: de y 3 a y 13 (de 2 a 12 acima do piso de y 1: o Comodos.ALCANCE_DO_TETO dela). */
	static final int TETO_ATE = 13;

	/** As células proibidas da obra em curso (no noLote; fora dele, nenhuma: a subestação da cidade não é mobiliada). */
	record Proibidas(Obra obra, boolean[] celulas) {
	}

	private static final ThreadLocal<Proibidas> PROIBIDAS = new ThreadLocal<>();

	private Obras3O() {
	}

	// ============================================================================================ os lotes da indústria
	/** O que a 3O põe no lote do tipo (depois do suporte); 'saque': este lote é o do saque do cobre do distrito. */
	public static void noLote(Obra o, TipoDePlanta tipo, long semente, double estado, List<Veiculo> veiculos, List<Marco> marcos, boolean saque) {
		PROIBIDAS.set(new Proibidas(o, daDecoracao(o)));
		try {
			porNoLote(o, tipo, semente, estado, veiculos, marcos, saque);
		} finally {
			PROIBIDAS.remove();
		}
	}

	private static void porNoLote(Obra o, TipoDePlanta tipo, long semente, double estado, List<Veiculo> veiculos, List<Marco> marcos, boolean saque) {
		SplittableRandom r = new SplittableRandom(semente ^ SAL);
		switch (tipo) {
			case METALURGICA -> {
				ponteRolante(o, r, marcos);
				if (r.nextDouble() < 0.5) {
					bobinas(o, r, veiculos, marcos, 3 + r.nextInt(6));
				}
			}
			case QUIMICA -> {
				if (r.nextDouble() < 0.6) {
					bombas(o, r, veiculos, marcos, perto(marcos, "tanques"));
				}
				if (r.nextDouble() < 0.6) {
					recipientes(o, r, veiculos, marcos, 4, 10);
				}
			}
			case SILOS -> {
				if (r.nextDouble() < 0.3) {
					recipientes(o, r, veiculos, marcos, 2, 4);
				}
			}
			case ARMAZEM -> {
				if (r.nextDouble() < 0.2) {
					bobinas(o, r, veiculos, marcos, 2 + r.nextInt(3));
				}
				if (r.nextDouble() < 0.3) {
					recipientes(o, r, veiculos, marcos, 2, 4);
				}
			}
			case SUBESTACAO -> subestacaoDoLote(o, r, veiculos, marcos, saque);
		}
		if (tipo != TipoDePlanta.SUBESTACAO && r.nextDouble() < 0.25) {
			carreteis(o, r, veiculos, marcos, 3, false);
		}
		if (tipo != TipoDePlanta.SUBESTACAO) {
			// o lote da subestação tem as placas dele (o alambrado e a casa de comando): com as de parede, passava de 80% dos lotes
			placasNasParedes(o, r, veiculos, marcos);
		}
		if (tipo == TipoDePlanta.METALURGICA || tipo == TipoDePlanta.QUIMICA || tipo == TipoDePlanta.SILOS) {
			for (Marco m : List.copyOf(marcos)) {
				if (m.nome().startsWith("subestacao_da_planta_")) {
					Desenhos.FormaDaSubestacao f = Desenhos.FormaDaSubestacao.valueOf(m.nome().substring(21).toUpperCase(java.util.Locale.ROOT));
					int[] t = Desenhos.tamanho(f, 0);
					int u0 = (int) Math.round(m.u() - t[0] / 2.0);
					int v0 = (int) Math.round(m.v() - t[1] / 2.0);
					subestacaoPequena(o, r, veiculos, marcos, u0, v0, f, 0, saque);
				}
			}
		}
	}

	// ============================================================================================ o que a decoração mobilia
	/**
	 * AS CÉLULAS QUE A 3O NÃO MEXE no lote (a conta dos cômodos da decoração, o Comodos dela, no andar de baixo, na obra de antes da 3O): a
	 * célula BOA tem o chão firme em y 0, o ar em y 1 e 2 e um teto de y 3 a TETO_ATE; a do BURACO NO TETO, o chão e o ar sem teto, acha a
	 * boa andando pelo chão a até BURACO nos dois rumos de um eixo. Proibidas: as de dentro (a boa e a do buraco), as encostadas nelas (a
	 * parede, a porta e a entrada do cômodo vêm dos vizinhos) e as do CAMINHO de um buraco (a boa a até BURACO de um lado e a até 2 × BURACO
	 * do outro, no mesmo eixo: a peça ali cortaria o caminho de uma célula do buraco). Com a 3O nelas, os cômodos da decoração mudariam de
	 * forma, e os móveis com eles; fora delas, a 3O só tira chão do pátio (a peça a y 1 ou 2), e o InterioresDaIndustriaTest prova que os
	 * móveis saem os mesmos. As da 3O que tiram peças (o saque) passam pelo podeAbrir.
	 */
	static boolean[] daDecoracao(Obra o) {
		int lu = o.lu;
		int lv = o.lv;
		boolean[] chao = new boolean[lu * lv];
		boolean[] boa = new boolean[lu * lv];
		for (int v = 0; v < lv; v++) {
			for (int u = 0; u < lu; u++) {
				if (o.em(u, 0, v).solido() && !o.em(u, 1, v).solido() && !o.em(u, 2, v).solido()) {
					chao[v * lu + u] = true;
					boa[v * lu + u] = comTeto(o, u, v, null, 0, 0);
				}
			}
		}
		// a distância até a primeira boa em cada rumo, andando pelo chão a partir do vizinho (0: não acha)
		int[][] dist = new int[4][lu * lv];
		for (int v = 0; v < lv; v++) {
			for (int u = lu - 1; u >= 0; u--) {
				dist[1][v * lu + u] = passo(chao, boa, dist[1], lu, lv, u + 1, v);
			}
			for (int u = 0; u < lu; u++) {
				dist[3][v * lu + u] = passo(chao, boa, dist[3], lu, lv, u - 1, v);
			}
		}
		for (int u = 0; u < lu; u++) {
			for (int v = lv - 1; v >= 0; v--) {
				dist[2][v * lu + u] = passo(chao, boa, dist[2], lu, lv, u, v + 1);
			}
			for (int v = 0; v < lv; v++) {
				dist[0][v * lu + u] = passo(chao, boa, dist[0], lu, lv, u, v - 1);
			}
		}
		boolean[] dentro = new boolean[lu * lv];
		boolean[] proibida = new boolean[lu * lv];
		for (int i = 0; i < lu * lv; i++) {
			boolean buraco = chao[i] && (perto(dist[0][i], BURACO) && perto(dist[2][i], BURACO) || perto(dist[1][i], BURACO) && perto(dist[3][i], BURACO));
			dentro[i] = boa[i] || buraco;
			proibida[i] = dentro[i] || caminho(dist[0][i], dist[2][i]) || caminho(dist[1][i], dist[3][i]);
		}
		for (int v = 0; v < lv; v++) {
			for (int u = 0; u < lu; u++) {
				for (int[] d : PASSO) {
					int nu = u + d[0];
					int nv = v + d[1];
					if (nu >= 0 && nv >= 0 && nu < lu && nv < lv && dentro[nv * lu + nu]) {
						proibida[v * lu + u] = true;
					}
				}
			}
		}
		return proibida;
	}

	/** A distância da célula (u, v) do rumo até a boa: 1 se ela é boa, 1 + a dela se ela é só chão, 0 fora do chão ou do lote. */
	private static int passo(boolean[] chao, boolean[] boa, int[] dist, int lu, int lv, int u, int v) {
		if (u < 0 || v < 0 || u >= lu || v >= lv || !chao[v * lu + u]) {
			return 0;
		}
		int i = v * lu + u;
		return boa[i] ? 1 : dist[i] > 0 ? dist[i] + 1 : 0;
	}

	private static boolean perto(int d, int ate) {
		return d > 0 && d <= ate;
	}

	/** A célula no caminho de um buraco no teto (a boa a até BURACO de um lado e a até 2 × BURACO do outro)? */
	private static boolean caminho(int a, int b) {
		return a > 0 && b > 0 && Math.min(a, b) <= BURACO && Math.max(a, b) <= 2 * BURACO;
	}

	/** A coluna (u, v) tem um teto da decoração (o sólido de y 3 a TETO_ATE), sem as peças de 'tirando' de y0 a y1 (null: nenhuma)? */
	private static boolean comTeto(Obra o, int u, int v, Material tirando, int y0, int y1) {
		for (int y = 3; y <= TETO_ATE; y++) {
			Material m = o.em(u, y, v);
			if (m.solido() && !(y >= y0 && y <= y1 && (tirando == Material.NADA || m == tirando))) {
				return true;
			}
		}
		return false;
	}

	/** A 3O não mexe na célula (u, v) do lote em curso (a conta da decoração; fora do lote, também não)? */
	static boolean proibida(Obra o, int u, int v) {
		Proibidas p = PROIBIDAS.get();
		if (p == null || p.obra() != o) {
			return false;
		}
		return u < 0 || v < 0 || u >= o.lu || v >= o.lv || p.celulas()[v * o.lu + u];
	}

	/**
	 * O saque pode TIRAR as peças de y0 a y1 da coluna (u, v) (só as de 'tirando'; NADA: todas)? A célula não é proibida, e a coluna aberta
	 * não ganha o chão de uma célula boa (o teto que ficasse em cima dela faria um cômodo novo da decoração).
	 */
	static boolean podeAbrir(Obra o, int u, int v, Material tirando, int y0, int y1) {
		if (proibida(o, u, v)) {
			return false;
		}
		if (PROIBIDAS.get() == null || !o.em(u, 0, v).solido()) {
			return true;
		}
		for (int y = 1; y <= 2; y++) {
			Material m = o.em(u, y, v);
			if (m.solido() && !(y >= y0 && y <= y1 && (tirando == Material.NADA || m == tirando))) {
				return true;
			}
		}
		return !comTeto(o, u, v, tirando, y0, y1);
	}

	/** O meio do primeiro marco do nome, ou null. */
	static double[] perto(List<Marco> marcos, String nome) {
		for (Marco m : marcos) {
			if (m.nome().equals(nome)) {
				return new double[] {m.u(), m.v()};
			}
		}
		return null;
	}

	// ============================================================================================ o espaço livre
	/**
	 * As células de [u0, u1] × [v0, v1] estão vazias de y = 1 para cima, AO AR (nada até o alto da obra: fora de todo cômodo com teto e da
	 * cobertura do carregamento, que são da decoração), e o chão de y = 0 não é o ar de propósito? ('y1' fica como o mínimo da conta antiga.)
	 */
	static boolean livre(Obra o, int u0, int v0, int u1, int v1, int y1) {
		if (u0 < 1 || v0 < 1 || u1 > o.lu - 2 || v1 > o.lv - 2) {
			return false;
		}
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				if (o.em(u, 0, v) == Material.AR || !aoAr(o, u, v, 1) || proibida(o, u, v)) {
					return false;
				}
			}
		}
		return true;
	}

	/** A coluna (u, v) não tem nada de y0 até o alto da obra (o céu aberto)? */
	static boolean aoAr(Obra o, int u, int v, int y0) {
		for (int y = y0; y < o.la; y++) {
			if (o.em(u, y, v) != Material.NADA) {
				return false;
			}
		}
		return true;
	}

	/** O retângulo de w × d (com 1 de folga em volta) longe dos veículos do desenho (6 do meio de cada um)? */
	static boolean longe(List<Veiculo> veiculos, int u0, int v0, int w, int d) {
		for (Veiculo x : veiculos) {
			double du = Math.max(0, Math.max(u0 - 1 - x.u(), x.u() - (u0 + w + 1)));
			double dv = Math.max(0, Math.max(v0 - 1 - x.v(), x.v() - (v0 + d + 1)));
			if (du * du + dv * dv < 36) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Um lugar vazio de w × d (com 1 de folga) para um grupo: a grade de 2 em 2, começando num ponto sorteado (ou do mais perto de 'perto'
	 * para o mais longe); null se não houver.
	 */
	static int[] achar(Obra o, SplittableRandom r, List<Veiculo> veiculos, int w, int d, int y1, double[] perto) {
		List<int[]> grade = new ArrayList<>();
		for (int v = 2; v + d + 1 < o.lv - 1; v += 2) {
			for (int u = 2; u + w + 1 < o.lu - 1; u += 2) {
				grade.add(new int[] {u, v});
			}
		}
		if (grade.isEmpty()) {
			return null;
		}
		if (perto != null) {
			grade.sort((a, b) -> Double.compare(Math.hypot(a[0] - perto[0], a[1] - perto[1]), Math.hypot(b[0] - perto[0], b[1] - perto[1])));
		}
		int inicio = perto != null ? 0 : r.nextInt(grade.size());
		for (int k = 0; k < grade.size(); k++) {
			int[] l = grade.get((inicio + k) % grade.size());
			if (livre(o, l[0] - 1, l[1] - 1, l[0] + w, l[1] + d, y1) && longe(veiculos, l[0], l[1], w, d)) {
				return l;
			}
		}
		return null;
	}

	// ============================================================================================ a bobina e o moitão
	/** As filas de 2 a 5 bobinas ao longo de u (de lado: o eixo em v), até 'quantas'. */
	static int bobinas(Obra o, SplittableRandom r, List<Veiculo> veiculos, List<Marco> marcos, int quantas) {
		int postas = 0;
		while (postas < quantas) {
			int n = Math.min(quantas - postas, 2 + r.nextInt(4));
			int[] l = achar(o, r, veiculos, n, 1, 3, null);
			if (l == null) {
				break;
			}
			int ferrugem = r.nextInt(3);
			for (int i = 0; i < n; i++) {
				double f = r.nextDouble();
				int forma;
				int dir = 1;
				if (f < 0.60) {
					double c = r.nextDouble();
					forma = c < 0.55 ? 0 : c < 0.80 ? 1 : 2;
					if (forma == 2) {
						// a língua de chapa sai pela frente do modelo: para a folga da fila (−v), e não para a bobina vizinha
						dir = 0;
					}
				} else if (f < 0.85) {
					forma = r.nextDouble() < 0.6 ? 3 : 4;
				} else {
					forma = 5;
					dir = r.nextInt(4);
				}
				int fe = Math.max(0, Math.min(2, ferrugem + r.nextInt(3) - 1));
				o.por(l[0] + i, 1, l[1], fe >= 2 ? Material.BOBINA_2 : Material.BOBINA, dir, Material.extra3O(forma, fe));
				postas++;
			}
			marcos.add(new Marco("bobina", l[0] + n / 2.0, l[1] + 0.5, 1));
		}
		return postas;
	}

	/**
	 * O gancho da ponte rolante do dente de serra (a chapa na ponta da corrente): o MOITÃO sozinho na corrente (40%) ou com a BOBINA
	 * PENDURADA pelo olho (8%: o moitão sobe uma célula, no lugar do último elo, e a bobina fica no lugar da chapa); as células cheias são as
	 * de antes (a decoração do galpão não perde lugar).
	 */
	static void ponteRolante(Obra o, SplittableRandom r, List<Marco> marcos) {
		for (int v = 1; v < o.lv - 1; v++) {
			for (int u = 1; u < o.lu - 1; u++) {
				for (int y = 1; y < o.la - 2; y++) {
					if (o.em(u, y, v) != Material.CHAPA || o.em(u, y + 1, v) != Material.CORRENTE || o.em(u, y + 2, v) != Material.CORRENTE
							|| o.em(u, y - 1, v) != Material.NADA) {
						continue;
					}
					double d = r.nextDouble();
					int fe = r.nextInt(3);
					if (d < 0.08) {
						o.por(u, y + 1, v, Material.MOITAO, 0, Material.extra3O(1, 0));
						o.por(u, y, v, fe >= 2 ? Material.BOBINA_2 : Material.BOBINA, 1, Material.extra3O(6, fe));
						marcos.add(new Marco("bobina_pendurada", u + 0.5, v + 0.5, y));
					} else if (d < 0.48) {
						o.por(u, y, v, Material.MOITAO, 0, Material.extra3O(0, 0));
						marcos.add(new Marco("moitao", u + 0.5, v + 0.5, y));
					}
				}
			}
		}
	}

	// ============================================================================================ a bomba, o contentor e a bombona
	/** A fila de 2 a 6 bombas (de lado: o eixo em v), perto dos tanques; uma sem o motor às vezes com ele solto na frente. */
	static void bombas(Obra o, SplittableRandom r, List<Veiculo> veiculos, List<Marco> marcos, double[] perto) {
		int n = 2 + r.nextInt(5);
		int[] l = achar(o, r, veiculos, n, 2, 3, perto);
		if (l == null) {
			return;
		}
		int cor = r.nextInt(3);
		Material m = cor >= 2 ? Material.BOMBA_2 : Material.BOMBA;
		boolean par = r.nextDouble() < 0.25;
		for (int i = 0; i < n; i++) {
			double f = r.nextDouble();
			int forma = f < 0.25 ? 2 : f < 0.55 ? 1 : 0;
			if (par && i == 0) {
				forma = 4;
			}
			o.por(l[0] + i, 1, l[1] + 1, m, 1, Material.extra3O(forma, cor));
			if (forma == 2 && r.nextDouble() < 0.4) {
				o.por(l[0] + i, 1, l[1], m, r.nextInt(4), Material.extra3O(3, cor));
			}
		}
		marcos.add(new Marco("bomba", l[0] + n / 2.0, l[1] + 1.5, 1));
	}

	/** A fila de min a max contentores e bombonas, vazios, com um tombado (a ficha: a fila de 3 a 6 com uma tombada). */
	static void recipientes(Obra o, SplittableRandom r, List<Veiculo> veiculos, List<Marco> marcos, int min, int max) {
		int n = min + r.nextInt(max - min + 1);
		int[] l = achar(o, r, veiculos, n, 1, 3, null);
		if (l == null) {
			return;
		}
		int tombado = r.nextInt(n);
		for (int i = 0; i < n; i++) {
			int u = l[0] + i;
			int v = l[1];
			if (r.nextDouble() < 0.5) {
				double f = r.nextDouble();
				int forma = f < 0.2 ? 2 : f < 0.45 ? 1 : 0;
				if (i == tombado) {
					forma = forma == 1 ? 4 : 3;
				}
				o.por(u, 1, v, Material.CONTENTOR, r.nextInt(4), Material.extra3O(forma, 0));
				if (forma <= 1 && i != tombado && r.nextDouble() < 0.3) {
					o.por(u, 2, v, Material.CONTENTOR, r.nextInt(4), Material.extra3O(r.nextDouble() < 0.6 ? 0 : 2, 0));
				}
			} else {
				double c = r.nextDouble();
				int cor = c < 0.55 ? 0 : c < 0.85 ? 1 : 2;
				double f = r.nextDouble();
				int forma = i == tombado ? 1 : f < 0.5 ? 0 : f < 0.8 ? 3 : 2;
				o.por(u, 1, v, cor >= 2 ? Material.BOMBONA_2 : Material.BOMBONA, r.nextInt(4), Material.extra3O(forma, cor));
			}
		}
		marcos.add(new Marco("recipientes", l[0] + n / 2.0, l[1] + 0.5, 1));
	}

	// ============================================================================================ o carretel
	/**
	 * De 1 a 'ate' carretéis juntos (um deitado às vezes; o grande ou o pequeno); 'vazios' (o saque: o cabo levado). Em 15% dos grupos, o
	 * último é a MESA (deitado, vazio) com 1 ou 2 cadeiras de plástico viradas para ela.
	 */
	static void carreteis(Obra o, SplittableRandom r, List<Veiculo> veiculos, List<Marco> marcos, int ate, boolean vazios) {
		int n = 1 + r.nextInt(ate);
		boolean mesa = !vazios && r.nextDouble() < 0.15;
		int[] l = achar(o, r, veiculos, n + 1, 3, 3, null);
		if (l == null) {
			return;
		}
		int v = l[1] + 1;
		for (int i = 0; i < n; i++) {
			int u = l[0] + i;
			double f = r.nextDouble();
			double c = r.nextDouble();
			int forma;
			if (mesa && i == n - 1) {
				forma = 4;
			} else if (f < 0.55) {
				forma = vazios || c >= 0.7 ? 2 : c < 0.4 ? 0 : 1;
			} else if (f < 0.90) {
				forma = vazios || c >= 0.4 ? 4 : 3;
			} else {
				forma = 5;
			}
			int porte = r.nextDouble() < 0.35 ? 1 : 0;
			o.por(u, 1, v, Material.CARRETEL, r.nextInt(4), Material.extra3O(forma, porte));
		}
		if (mesa) {
			int um = l[0] + n - 1;
			// a cadeira ao sul olha para o norte (a mesa); a do leste, para o oeste
			o.por(um, 1, v + 1, Material.CADEIRA, 0, Material.extra3O(r.nextDouble() < 0.2 ? 1 : 0, r.nextDouble() < 0.7 ? 0 : 1));
			if (r.nextBoolean()) {
				o.por(um + 1, 1, v, Material.CADEIRA, 3, Material.extra3O(r.nextDouble() < 0.2 ? 1 : 0, r.nextDouble() < 0.7 ? 0 : 1));
			}
			marcos.add(new Marco("carretel_mesa", um + 0.5, v + 0.5, 1));
		}
		marcos.add(new Marco(vazios ? "carretel_vazio" : "carretel", l[0] + n / 2.0, v + 0.5, 1));
	}

	// ============================================================================================ a placa de segurança
	/** O material da placa pelo suporte e pelo estado (0 inteira, 1 desbotada, 2 furada, 3 torta). */
	public static Material placa(boolean alambrado, int estado) {
		if (alambrado) {
			return estado >= 2 ? Material.PLACA_NO_ALAMBRADO_2 : Material.PLACA_NO_ALAMBRADO;
		}
		return estado >= 2 ? Material.PLACA_2 : Material.PLACA;
	}

	/** O estado sorteado de uma placa: desbotada 30%, furada de bala 10%, torta 12%, inteira o resto. */
	public static int estadoDaPlaca(SplittableRandom r) {
		double d = r.nextDouble();
		return d < 0.30 ? 1 : d < 0.40 ? 2 : d < 0.52 ? 3 : 0;
	}

	/** A célula é de parede de verdade (o que segura uma placa)? */
	static boolean parede(Material m) {
		return m == Material.CHAPA || m == Material.CONCRETO || m == Material.CONCRETO_RACHADO || m == Material.TIJOLO || m == Material.REBOCO
				|| m == Material.REBOCO_RACHADO;
	}

	/** A placa cabe em (u, 2, v) virada para o rumo k (a parede de três de alto atrás, o vão livre de 1 a 3, o chão)? */
	static boolean cabePlaca(Obra o, int u, int v, int k) {
		int wu = u - PASSO[k][0];
		int wv = v - PASSO[k][1];
		if (u < 1 || v < 1 || u > o.lu - 2 || v > o.lv - 2 || o.em(u, 0, v) == Material.AR || !aoAr(o, u, v, 1) || proibida(o, u, v)) {
			return false;
		}
		for (int y = 1; y <= 3; y++) {
			if (!parede(o.em(wu, y, wv))) {
				return false;
			}
		}
		return true;
	}

	/** Há uma porta (o portão, ou o vão na parede) a até 2 da célula da parede, ao longo dela? */
	static boolean pertoDaPorta(Obra o, int wu, int wv, int k) {
		int au = PASSO[(k + 1) & 3][0];
		int av = PASSO[(k + 1) & 3][1];
		for (int s = -3; s <= 3; s++) {
			Material m1 = o.em(wu + au * s, 1, wv + av * s);
			Material m3 = o.em(wu + au * s, 3, wv + av * s);
			if (m1 == Material.PORTAO || m1 == Material.NADA && parede(m3)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * As placas nas paredes de fora: perto de cada porta (50%), a fileira de 1 a 3 EPIs (o capacete, a bota, a luva, o protetor); e, num
	 * lugar sorteado, a seta (25% dos lotes) e a mão com a barra (20%). Nenhuma a menos de 5 de outra placa; 10% caídas no chão.
	 */
	static void placasNasParedes(Obra o, SplittableRandom r, List<Veiculo> veiculos, List<Marco> marcos) {
		List<int[]> portas = new ArrayList<>();
		List<int[]> outras = new ArrayList<>();
		for (int v = 1; v < o.lv - 1; v++) {
			for (int u = 1; u < o.lu - 1; u++) {
				for (int k = 0; k < 4; k++) {
					if (cabePlaca(o, u, v, k) && longe(veiculos, u, v, 1, 1)) {
						(pertoDaPorta(o, u - PASSO[k][0], v - PASSO[k][1], k) ? portas : outras).add(new int[] {u, v, k});
					}
				}
			}
		}
		List<int[]> postas = new ArrayList<>();
		embaralhar(portas, r);
		boolean comPlacas = r.nextDouble() < 0.6;
		for (int[] c : portas) {
			if (!comPlacas || perto(postas, c, 5) || r.nextDouble() >= 0.4) {
				continue;
			}
			int n = 1 + r.nextInt(3);
			int au = PASSO[(c[2] + 1) & 3][0];
			int av = PASSO[(c[2] + 1) & 3][1];
			for (int i = 0; i < n; i++) {
				int u = c[0] + au * i;
				int v = c[1] + av * i;
				if (!cabePlaca(o, u, v, c[2])) {
					break;
				}
				porPlaca(o, r, u, v, c[2], 1 + r.nextInt(4), false);
			}
			postas.add(c);
			marcos.add(new Marco("placa_epi", c[0] + 0.5, c[1] + 0.5, 2));
		}
		embaralhar(outras, r);
		int[] pictos = {5, 6};
		double[] chances = {0.25, 0.20};
		for (int p = 0; p < 2; p++) {
			if (r.nextDouble() >= chances[p] || !comPlacas) {
				continue;
			}
			for (int[] c : outras) {
				if (!perto(postas, c, 5)) {
					porPlaca(o, r, c[0], c[1], c[2], pictos[p], false);
					postas.add(c);
					marcos.add(new Marco(p == 0 ? "placa_seta" : "placa_mao", c[0] + 0.5, c[1] + 0.5, 2));
					break;
				}
			}
		}
	}

	/** A placa do pictograma em (u, 2, v), virada para k (ou caída no chão em 10%; a do alambrado não cai). */
	static void porPlaca(Obra o, SplittableRandom r, int u, int v, int k, int picto, boolean alambrado) {
		int estado = estadoDaPlaca(r);
		if (!alambrado && r.nextDouble() < 0.10) {
			o.por(u, 1, v, Material.PLACA_CAIDA, r.nextInt(4), Material.extra3O(picto, 0));
			return;
		}
		o.por(u, 2, v, placa(alambrado, estado), k, Material.extra3O(picto, estado));
	}

	static boolean perto(List<int[]> postas, int[] c, int raio) {
		for (int[] p : postas) {
			if (Math.abs(p[0] - c[0]) < raio && Math.abs(p[1] - c[1]) < raio) {
				return true;
			}
		}
		return false;
	}

	static <T> void embaralhar(List<T> l, SplittableRandom r) {
		for (int i = l.size() - 1; i > 0; i--) {
			int j = r.nextInt(i + 1);
			T t = l.get(i);
			l.set(i, l.get(j));
			l.set(j, t);
		}
	}

	// ============================================================================================ a seccionadora
	/**
	 * A fileira de 3 seccionadoras (as fases) de u0 a u0 + 2 no v, cada uma na base de viga de 2 (a lâmina ao longo de v: do transformador
	 * ao pórtico); o estado da fileira: as 3 abertas (60%), fechadas (25%), desencontradas (10%), uma lâmina caída no cascalho (5%); um
	 * isolador quebrado em 8%; 'semLamina' (o saque): as três sem a lâmina. O comando de manivela no pé em metade das fileiras. Devolve
	 * quantas pôs.
	 */
	static int fileiraDeSeccionadoras(Obra o, SplittableRandom r, int u0, int v, boolean semLamina, boolean noPortico, int y0) {
		double e = r.nextDouble();
		int estado = e < 0.60 ? 0 : e < 0.85 ? 1 : e < 0.95 ? 2 : 3;
		int quebrado = r.nextDouble() < 0.08 ? r.nextInt(3) : -1;
		int oxido = r.nextDouble() < 0.7 ? 0 : 1;
		int postas = 0;
		for (int i = 0; i < 3; i++) {
			int u = u0 + i;
			int forma = semLamina ? 3 : estado == 0 ? 0 : estado == 1 ? 1 : estado == 2 ? new int[] {0, 2, 1}[(i + r.nextInt(3)) % 3] : i == 1 ? 3 : 0;
			if (i == quebrado && !semLamina) {
				forma = 4;
			}
			if (noPortico) {
				if (o.em(u, y0, v) != Material.NADA || !o.em(u, y0 - 1, v).solido()) {
					continue;
				}
				o.por(u, y0, v, Material.SECCIONADORA, 1, Material.extra3O(forma, oxido));
			} else {
				if (!livre(o, u, v, u, v, 3)) {
					continue;
				}
				o.por(u, 1, v, Material.VIGA, 1);
				o.por(u, 2, v, Material.VIGA, 1);
				o.por(u, 3, v, Material.SECCIONADORA, 1, Material.extra3O(forma, oxido));
				if (estado == 3 && i == 1 && !semLamina && livre(o, u, v + 1, u, v + 1, 1)) {
					o.por(u, 1, v + 1, Material.SECCIONADORA, r.nextInt(4), Material.extra3O(5, oxido));
				}
			}
			postas++;
		}
		if (!noPortico && postas > 0 && r.nextBoolean() && livre(o, u0 + 1, v - 1, u0 + 1, v - 1, 1)) {
			o.por(u0 + 1, 1, v - 1, Material.SECCIONADORA, 2, Material.extra3O(6, 0));
		}
		return postas;
	}

	// ============================================================================================ as subestações
	/** O lote SUBESTACAO (o desenho Desenhos.subestacao): as seccionadoras na frente de cada transformador, os carretéis, as placas, o saque. */
	static void subestacaoDoLote(Obra o, SplittableRandom r, List<Veiculo> veiculos, List<Marco> marcos, boolean saque) {
		int lu = o.lu;
		int lv = o.lv;
		int va = lv / 2 - 6;
		boolean patioInteiro = saque && r.nextDouble() < 0.4;
		boolean rombo = saque && r.nextDouble() < 0.5;
		boolean picape = saque && r.nextDouble() < 0.10;
		int n = Math.max(2, Math.min(4, (lu - 12) / 9));
		List<Integer> transformadores = new ArrayList<>();
		for (int k = 0; k < n; k++) {
			transformadores.add(6 + k * ((lu - 12) / n));
		}
		seccionadorasNaFrente(o, r, transformadores, va - 2, patioInteiro, marcos);
		if (r.nextDouble() < 0.4 || patioInteiro) {
			carreteis(o, r, veiculos, marcos, patioInteiro ? 3 : 2, patioInteiro);
		}
		placasNoAlambrado(o, r, 1, lv - 2, 1, lu - 2, 0.5, marcos);
		if (r.nextDouble() < 0.4) {
			// a do raio (ou a da alta tensão) numa parede da casa de comando (u de lu − 13 a lu − 6, v de 4 a 9)
			List<int[]> lugares = new ArrayList<>();
			for (int v = 5; v <= 8; v++) {
				lugares.add(new int[] {lu - 5, v, 1});
				lugares.add(new int[] {lu - 14, v, 3});
			}
			for (int u = lu - 12; u <= lu - 7; u++) {
				lugares.add(new int[] {u, 10, 2});
			}
			embaralhar(lugares, r);
			for (int[] c : lugares) {
				if (cabePlaca(o, c[0], c[1], c[2])) {
					int estado = estadoDaPlaca(r);
					o.por(c[0], 2, c[1], placa(false, estado), c[2], Material.extra3O(r.nextDouble() < 0.6 ? 0 : 7, estado));
					marcos.add(new Marco("placa_raio", c[0] + 0.5, c[1] + 0.5, 2));
					break;
				}
			}
		}
		if (saque) {
			// a canaleta: do fundo da casa de comando (u = lu − 9, v = 10) até a frente dos pórticos, e por ela até o primeiro transformador
			List<int[]> caminho = new ArrayList<>();
			for (int v = 10; v <= va - 1; v++) {
				caminho.add(new int[] {lu - 9, v});
			}
			for (int u = lu - 10; u >= 6; u--) {
				caminho.add(new int[] {u, va - 1});
			}
			saque(o, r, marcos, caminho, patioInteiro, rombo, picape, new int[] {1, 1, lu - 2, lv - 2}, transformadores, va - 8);
		}
	}

	/** As fileiras de seccionadoras na frente dos transformadores (85% deles) no v dado. */
	static void seccionadorasNaFrente(Obra o, SplittableRandom r, List<Integer> transformadores, int v, boolean semLamina, List<Marco> marcos) {
		// a subestação com as seccionadoras: 70% (o saque do pátio inteiro sempre: as lâminas levadas contam a cena; o teto é 80%)
		if (r.nextDouble() >= 0.70 && !semLamina) {
			return;
		}
		boolean marcou = false;
		for (int tu : transformadores) {
			if (r.nextDouble() >= 0.85 && !semLamina) {
				continue;
			}
			if (fileiraDeSeccionadoras(o, r, tu, v, semLamina, false, 0) > 0 && !marcou) {
				marcos.add(new Marco("seccionadora", tu + 1.5, v + 0.5, 3));
				marcou = true;
			}
		}
	}

	/** A placa do raio (ou a da alta tensão) no alambrado de fora, na frente (v0) do cercado [u0, u1] × [v0, v1], com a chance. */
	static void placasNoAlambrado(Obra o, SplittableRandom r, int v0, int v1, int u0, int u1, double chance, List<Marco> marcos) {
		if (r.nextDouble() >= chance) {
			return;
		}
		int picto = r.nextDouble() < 0.6 ? 0 : 7;
		int inicio = r.nextInt(Math.max(1, u1 - u0 + 1));
		for (int k = 0; k <= u1 - u0; k++) {
			int u = u0 + (inicio + k) % (u1 - u0 + 1);
			Material cerca = o.em(u, 2, v0);
			if ((cerca == Material.ALAMBRADO || cerca == Material.TUBO) && v0 - 1 >= 0 && o.em(u, 2, v0 - 1) == Material.NADA
					&& o.em(u, 1, v0 - 1) == Material.NADA && !proibida(o, u, v0 - 1)) {
				o.por(u, 2, v0 - 1, placa(true, estadoDaPlaca(r)), 0, Material.extra3O(picto, 0));
				marcos.add(new Marco("placa_raio", u + 0.5, v0 - 0.5, 2));
				return;
			}
		}
	}

	/**
	 * A subestação pequena em (u0, v0) da forma e do porte (a da planta e a da vila: Desenhos.subestacaoPequena): no PÁTIO, as seccionadoras
	 * no pórtico (40%), em cima da travessa de baixo; a placa do raio (60%: no alambrado do pátio, na parede da cabine, no poste do H); o
	 * carretel (25%, fora do H); e o saque (no pátio e na cabine).
	 */
	static void subestacaoPequena(Obra o, SplittableRandom r, List<Veiculo> veiculos, List<Marco> marcos, int u0, int v0, Desenhos.FormaDaSubestacao f,
			int porte, boolean saque) {
		int[] t = Desenhos.tamanho(f, porte);
		int u1 = u0 + t[0] - 1;
		int v1 = v0 + t[1] - 1;
		boolean patioInteiro = saque && r.nextDouble() < 0.4;
		boolean rombo = saque && r.nextDouble() < 0.5;
		boolean picape = saque && r.nextDouble() < 0.10;
		if (f == Desenhos.FormaDaSubestacao.PATIO && (r.nextDouble() < 0.4 || patioInteiro)) {
			int pv = v1 - 2;
			// a travessa de baixo do pórtico (a 6 − 3 do chão): as três fases nas células livres em cima dela
			List<Integer> livres = new ArrayList<>();
			for (int u = u0 + 3; u <= u1 - 2 && livres.size() < 3; u++) {
				if (o.em(u, 4, pv) == Material.NADA && o.em(u, 3, pv) == Material.VIGA) {
					livres.add(u);
				}
			}
			if (livres.size() == 3 && livres.get(2) - livres.get(0) <= 3) {
				int postas = 0;
				for (int u : livres) {
					postas += fileiraUma(o, r, u, pv, patioInteiro);
				}
				if (postas > 0) {
					marcos.add(new Marco("seccionadora_no_portico", livres.get(1) + 0.5, pv + 0.5, 5));
				}
			}
		}
		if (r.nextDouble() < 0.5) {
			int picto = r.nextDouble() < 0.6 ? 0 : 7;
			int estado = estadoDaPlaca(r);
			if (f == Desenhos.FormaDaSubestacao.CABINE) {
				int cw = 5 + porte;
				for (int u = u0 + 1; u < u0 + cw - 1; u++) {
					if (cabePlaca(o, u, v0 - 1, 0)) {
						o.por(u, 2, v0 - 1, placa(false, estado), 0, Material.extra3O(picto, estado));
						marcos.add(new Marco("placa_raio", u + 0.5, v0 - 0.5, 2));
						break;
					}
				}
			} else if (f == Desenhos.FormaDaSubestacao.PATIO) {
				placasNoAlambrado(o, r, v0, v1, u0 + 1, u1 - 1, 1.0, marcos);
			} else {
				for (int u = u0; u <= u1; u++) {
					int pv = v0 + t[1] / 2;
					if (o.em(u, 2, pv) == Material.TUBO && o.em(u, 2, pv - 1) == Material.NADA && o.em(u, 1, pv - 1) == Material.NADA
							&& !proibida(o, u, pv - 1)) {
						o.por(u, 2, pv - 1, placa(true, estado), 0, Material.extra3O(picto, estado));
						marcos.add(new Marco("placa_raio", u + 0.5, pv - 0.5, 2));
						break;
					}
				}
			}
		}
		if (saque && f != Desenhos.FormaDaSubestacao.POSTE_H) {
			// a vala: no pátio, atrás do pórtico (entre ele e a cerca do fundo: o cascalho livre; na frente, a base do transformador é de
			// concreto); na cabine, do fundo dela até a cerca de trás, ao lado do transformador (o lado sem ele)
			List<int[]> caminho = new ArrayList<>();
			if (f == Desenhos.FormaDaSubestacao.PATIO) {
				for (int u = u0 + 1; u <= u1 - 1; u++) {
					caminho.add(new int[] {u, v1 - 1});
				}
			} else {
				int lado = o.em(u0 + 1, 1, v0 + 6) == Material.NADA && o.em(u0 + 2, 1, v0 + 6) == Material.NADA ? u0 + 1 : u1 - 1;
				for (int v = v0 + 4; v <= v1 - 1; v++) {
					caminho.add(new int[] {lado, v});
				}
			}
			saque(o, r, marcos, caminho, patioInteiro, rombo, picape, new int[] {u0, f == Desenhos.FormaDaSubestacao.CABINE ? v0 + 5 : v0, u1, v1}, List.of(),
					0);
		}
	}

	/** Uma seccionadora no pórtico (a fase solta); devolve 1 se pôs. */
	static int fileiraUma(Obra o, SplittableRandom r, int u, int pv, boolean semLamina) {
		double e = r.nextDouble();
		int forma = semLamina ? 3 : e < 0.6 ? 0 : e < 0.85 ? 1 : 2;
		o.por(u, 4, pv, Material.SECCIONADORA, 1, Material.extra3O(forma, r.nextDouble() < 0.7 ? 0 : 1));
		return 1;
	}

	// ============================================================================================ o saque do cobre
	/**
	 * A CENA do saque do cobre (IN 20): a CANALETA aberta pelo 'caminho' (a vala de 1 de largo e 1 de fundo no chão de cascalho, onde ele é
	 * de cascalho e o de cima livre), com os TOCOS de cabo nas paredes e no fundo, as TAMPAS arrancadas (encostadas de pé na beira, caídas
	 * tortas, quebradas); no 'patioInteiro', também as aletas dos transformadores do 'cercado' (em tus, v tv) encostadas no alambrado e os
	 * carretéis vazios; o ROMBO no alambrado do fundo (a tela cortada e dobrada para fora); o lugar da PICAPE (o marco, para o Carros).
	 */
	static void saque(Obra o, SplittableRandom r, List<Marco> marcos, List<int[]> caminho, boolean patioInteiro, boolean rombo, boolean picape,
			int[] cercado, List<Integer> tus, int tv) {
		int abertas = 0;
		int k = 0;
		int[] primeira = null;
		for (int i = 0; i < caminho.size(); i++) {
			int[] c = caminho.get(i);
			int u = c[0];
			int v = c[1];
			// a vala corre ao longo de u ou de v aqui (pelo vizinho no caminho): as tampas vão para os lados dela
			int[] viz = caminho.get(i + 1 < caminho.size() ? i + 1 : Math.max(0, i - 1));
			boolean aoLongoDeU = viz[1] == v;
			Material chao = o.em(u, 0, v);
			if (chao != Material.CASCALHO && chao != Material.NADA || o.em(u, 1, v) != Material.NADA || proibida(o, u, v)) {
				continue;
			}
			k++;
			if (primeira == null) {
				primeira = c;
			}
			// o toco só no fundo de cascalho (onde havia chão: a vala nunca põe um chão novo para a decoração)
			o.por(u, 0, v, k % 4 == 1 && chao == Material.CASCALHO ? Material.TOCO_DE_CABO : Material.AR, r.nextBoolean() ? 0 : 2,
					Material.extra3O(k % 8 == 1 ? 1 : 0, 0));
			abertas++;
			if (k % 3 == 0) {
				// a tampa desta célula: encostada de pé na beira (60%), caída torta (25%), quebrada (15%), num lado livre da vala
				for (int lado : new int[] {1, -1}) {
					int[] d = aoLongoDeU ? new int[] {0, lado} : new int[] {lado, 0};
					int tu = u + d[0];
					int tv2 = v + d[1];
					if (livre(o, tu, tv2, tu, tv2, 2) && o.em(tu, 0, tv2) != Material.AR) {
						double t = r.nextDouble();
						int forma = t < 0.6 ? 1 : t < 0.85 ? 2 : 3;
						int rumo = d[1] > 0 ? 2 : d[1] < 0 ? 0 : d[0] > 0 ? 1 : 3;
						o.por(tu, 1, tv2, Material.TAMPA_DA_CANALETA, (rumo + 2) & 3, Material.extra3O(forma, 0));
						break;
					}
				}
			}
		}
		if (abertas == 0) {
			return;
		}
		marcos.add(new Marco("saque_do_cobre", primeira[0] + 0.5, primeira[1] + 0.5, 0));
		if (patioInteiro) {
			// as aletas de um lado de cada transformador saem e ficam encostadas no alambrado do fundo
			int encostadas = 0;
			for (int tu : tus) {
				for (int v = tv; v <= tv + 4; v++) {
					if (!podeAbrir(o, tu - 1, v, Material.GRADE, 1, 4)) {
						continue;
					}
					for (int y = 1; y <= 4; y++) {
						if (o.em(tu - 1, y, v) == Material.GRADE) {
							o.tirar(tu - 1, y, v);
						}
					}
				}
				for (int i = 0; i < 3; i++) {
					int u = tu - 2 + i * 2;
					int v = cercado[3] - 1;
					if (livre(o, u, v, u, v, 2)) {
						o.por(u, 1, v, Material.GRADE, 0);
						encostadas++;
					}
				}
			}
			marcos.add(new Marco("saque_patio_inteiro", primeira[0] + 0.5, primeira[1] + 0.5, 0));
		}
		int[] lugarDaPicape = null;
		if (rombo) {
			// três células da tela do fundo cortadas; as pontas dobradas para fora (a tela de través, no lado de fora)
			int vf = cercado[3];
			for (int tentativa = 0; tentativa < 12; tentativa++) {
				int u = cercado[0] + 2 + r.nextInt(Math.max(1, cercado[2] - cercado[0] - 6));
				boolean tela = !proibida(o, u, vf + 1) && !proibida(o, u + 2, vf + 1);
				for (int i = 0; i < 3; i++) {
					tela &= o.em(u + i, 2, vf) == Material.ALAMBRADO && podeAbrir(o, u + i, vf, Material.NADA, 1, 3);
				}
				if (!tela || vf + 1 > o.lv - 1) {
					continue;
				}
				for (int i = 0; i < 3; i++) {
					for (int y = 1; y <= 3; y++) {
						o.tirar(u + i, y, vf);
					}
				}
				for (int[] p : new int[][] {{u, vf + 1}, {u + 2, vf + 1}}) {
					for (int y = 1; y <= 2; y++) {
						if (o.em(p[0], y, p[1]) == Material.NADA) {
							o.por(p[0], y, p[1], Material.ALAMBRADO, 2);
						}
					}
				}
				marcos.add(new Marco("rombo", u + 1.5, vf + 0.5, 1));
				lugarDaPicape = new int[] {u + 1, vf + 4};
				break;
			}
		}
		if (picape) {
			// o contrato da 3C: a picape dos ladrões com o cabo enrolado na caçamba, no acesso (no rombo, se houver; senão, na frente)
			double[] p = lugarDaPicape != null ? new double[] {lugarDaPicape[0] + 0.5, lugarDaPicape[1] + 0.5}
					: new double[] {(cercado[0] + cercado[2]) / 2.0 + 0.5, cercado[1] - 3.5};
			marcos.add(new Marco("picape_do_saque", p[0], p[1], 0));
		}
	}

	// ============================================================================================ as subestações das cidades
	/**
	 * A subestação da cidade (o DesenhosDaEnergia, depois do suporte; a semente do desenho com o SAL): na da METRÓPOLE (o desenho do lote
	 * SUBESTACAO em variações), as seccionadoras na frente de cada transformador (v = 12, entre os tanques e o pórtico), o carretel (40%) e a
	 * placa do raio no alambrado (60%); na da VILA, a subestação pequena (o pátio, a cabine, o H).
	 */
	public static void naSubestacaoDaCidade(Obra o, boolean metropole, long semente, Desenhos.FormaDaSubestacao f, int porte) {
		SplittableRandom r = new SplittableRandom(semente ^ SAL ^ 0xC1DADEL);
		List<Marco> marcos = new ArrayList<>();
		if (!metropole) {
			subestacaoPequena(o, r, List.of(), marcos, 2, 2, f, porte, false);
			return;
		}
		List<Integer> transformadores = new ArrayList<>();
		for (int u = 2; u < o.lu - 3; u++) {
			if (o.em(u, 1, 4) == Material.CHAPA && o.em(u + 1, 1, 4) == Material.CHAPA && o.em(u + 2, 1, 4) == Material.CHAPA
					&& o.em(u - 1, 1, 4) != Material.CHAPA) {
				transformadores.add(u);
			}
		}
		seccionadorasNaFrente(o, r, transformadores, 12, false, marcos);
		if (r.nextDouble() < 0.4) {
			carreteis(o, r, List.of(), marcos, 2, false);
		}
		placasNoAlambrado(o, r, 1, o.lv - 2, 1, o.lu - 2, 0.6, marcos);
	}
}
