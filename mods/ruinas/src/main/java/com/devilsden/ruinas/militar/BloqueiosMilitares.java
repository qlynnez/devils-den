package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;

import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * OS BLOQUEIOS MILITARES (16/10/2026; o pedido do dono de 08/10/2026: "essas aparições de bloqueios militares devem ser bem menos
 * frequentes que as da polícia nas cidades e as vamos incluir nas rodovias em pontos específicos"; o resto é proposta do agente). Conta
 * pura, À PARTE dos bloqueios policiais (Bloqueios): nada de antes muda. Os PONTOS ESPECÍFICOS:
 * <ul>
 * <li>na ENTRADA DAS METRÓPOLES: na rodovia que chega, de 80 a 220 blocos antes da borda, em CHANCE_NA_ENTRADA das pontas que chegam numa
 * metrópole (a meta do plano: ~1 militar para cada 8 bloqueios da polícia; medido no BloqueiosMilitaresTest);</li>
 * <li>no ACESSO DE CADA BASE (sempre: a PlantaDaBase pede o deste, na estrada dela, perto da rodovia).</li>
 * </ul>
 * O que tem: a linha de CONCERTINA atravessada antes, as BARREIRAS de concreto em chicana (uma de cada lado, desencontradas), o CAMINHÃO
 * militar atravessado na pista, o JIPE de lado e às vezes o BLINDADO, os ninhos de SACOS DE AREIA nos dois acostamentos (o holofote apagado
 * num deles), o ACAMPAMENTO dos soldados ao lado da pista, atrás dos sacos (desde 17/10/2026, a ressalva do dono: "senti a falta da adição
 * de algumas tendas improvisadas dos soldados"; acampamento: as barracas, o ninho de metralhadora vazio, a mesa, as caixas, os galões, o
 * varal, o lixo) e a FILA de carros civis parados antes, na mão de quem chegava (de 3 a 8 na rodovia). As peças são postas no chão firme
 * da própria coluna (ObrasDaBase.pecas); os veículos, pelo mod Carros (NaBase). As RESERVAS ({estação de, até, lado de, até}) vão para a
 * Frota da rodovia: o carro sorteado ali é descartado (o sorteio não muda).
 * <p>
 * Onde não: num trecho destruído (Desgaste), na ponte ou no corte fundo (o greide longe do chão cru), perto de outra rodovia (a junção),
 * de um trilho, de um posto da beira, de uma reserva da sinalização da rodovia, de outra cidade, nem no alcance das pistas de terra, das
 * quedas, dos distritos industriais e das bases (o acesso deles chega na rodovia). O sorteio é próprio (o sal SAL), nos canais 1790 a 1799.
 */
public final class BloqueiosMilitares {
	public static final long SAL = 0xB10C_0A11_17A2_1790L;
	/** A chance de uma ponta de rodovia que chega numa metrópole ter o bloqueio (calibrada para ~1/8 dos policiais). */
	public static final double CHANCE_NA_ENTRADA = 0.42;
	/** A distância da borda da metrópole até o meio do bloqueio, de DE a ATE. */
	public static final double DE = 80;
	public static final double ATE = 220;
	public static final long C_ENTRADA = 1790;
	public static final long C_LUGAR = 1791;
	public static final long C_COMPOSICAO = 1792;
	/** O acampamento dos soldados ao lado da via (17/10/2026): o sorteio dele sai da semente da composição com este canal. */
	public static final long C_ACAMPAMENTO = 1793;
	public static final long[][] CANAIS = {{SAL, C_ENTRADA}, {SAL, C_LUGAR}, {SAL, C_COMPOSICAO}, {SAL, C_ACAMPAMENTO}};
	/**
	 * O ACAMPAMENTO (17/10/2026, proposta do agente): a beira dele fica a isto do eixo da via (os sacos de areia vão até MEIA + 3; a reserva
	 * da Frota, até MEIA + 4,1), no máximo ACAMPAMENTO_MAIS mais longe; o chão da conta de cada coluna a até DESNIVEL_DO_ACAMPAMENTO do nível
	 * dele (o chunk aplaina o resto, até ObrasDaBase.APLAINA); a via torta (mais de 20 graus fora do eixo do mundo) só leva uma barraca; sem
	 * lugar para as duas, uma.
	 */
	static final double BEIRA_DO_ACAMPAMENTO = 8.5;
	static final int ACAMPAMENTO_MAIS = 5;
	static final int DESNIVEL_DO_ACAMPAMENTO = 3;
	static final double DUAS_BARRACAS = 0.75;
	static final double LONA_VERDE = 0.6;
	/**
	 * O acampamento fica a isto (mais a meia largura do trilho) de um trilho: fora do talude dele (PlanoDaFerrovia.TALUDE, 16 além da berma;
	 * ⛑ 17/10/2026, a revisão: com 12, o acampamento podia aplainar o pé do aterro ou do corte da ferrovia).
	 */
	static final double LONGE_DO_TRILHO = com.devilsden.ruinas.estrada.PlanoDaFerrovia.TALUDE + 1;
	/** A rodovia é estreita (Via.RODOVIA: 3,5 de meia pista, 4,5 até o acostamento). */
	static final double MEIA = Via.RODOVIA.meiaPista;
	static final double BORDA = Via.RODOVIA.borda;

	/** Uma peça no chão firme da coluna: o material (as da base), a frente (o rumo do mundo, 0 norte; a parede fica de través) e a pilha. */
	public record Peca(int x, int z, Material m, int rumo, int pilha) {
	}

	/**
	 * Um veículo do bloqueio: o tipo (o nome do TipoDeCarro), o grau (o militar: 0 a 2), a semente e se é da fila civil. Na rodovia, o
	 * lugar na pista (o trecho, a estação, o lado, o sentido e o giro: a Frota acha o chão e a pose); no acesso da base, o lugar no mundo
	 * (x, z, o chão e o rumo do jogo).
	 */
	public record Veiculo(String tipo, int grau, long semente, boolean civil, Trecho t, double s, double lado, int sentido, float giro, double x, double z,
			double chao, float rumo) {
		public boolean naRodovia() {
			return this.t != null;
		}
	}

	/**
	 * Um bloqueio militar: onde ("entrada" ou "base"), a cidade, o trecho (null no acesso da base), as peças, os veículos, as reservas, o
	 * meio e, desde 17/10/2026, os ACAMPAMENTOS ao lado da via (a obra de cada um, com o y0 no nível do chão dele: o chunk aplaina o chão e
	 * põe a obra, ObrasDaBase.pecas; nenhum quando o lado não serve).
	 */
	public record Bloqueio(String onde, Povoado cidade, Trecho t, double estacao, List<Peca> pecas, List<Veiculo> veiculos, List<double[]> reservas, int x,
			int z, int y, List<Colocada> acampamentos) {
		/** O retângulo {x0, z0, x1, z1} das peças, dos acampamentos e dos veículos (com 6 de folga para o comprimento deles). */
		public int[] caixa() {
			int[] c = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
			for (Peca p : this.pecas) {
				c[0] = Math.min(c[0], p.x());
				c[1] = Math.min(c[1], p.z());
				c[2] = Math.max(c[2], p.x());
				c[3] = Math.max(c[3], p.z());
			}
			for (Colocada a : this.acampamentos) {
				int[] r = a.retangulo();
				c[0] = Math.min(c[0], r[0]);
				c[1] = Math.min(c[1], r[1]);
				c[2] = Math.max(c[2], r[2]);
				c[3] = Math.max(c[3], r[3]);
			}
			for (Veiculo v : this.veiculos) {
				double[] q = v.naRodovia() ? ponto(v.t(), v.s(), v.lado()) : new double[] {v.x(), v.z()};
				c[0] = Math.min(c[0], (int) Math.floor(q[0]) - 6);
				c[1] = Math.min(c[1], (int) Math.floor(q[1]) - 6);
				c[2] = Math.max(c[2], (int) Math.floor(q[0]) + 6);
				c[3] = Math.max(c[3], (int) Math.floor(q[1]) + 6);
			}
			return c;
		}
	}

	/** O que a conta lê do mundo (o Rodovias e as outras contas, no jogo; os testes passam o mundo de teste). */
	public interface Leitura {
		/** As rodovias (nem rua nem ferrovia) a até 'folga' do retângulo. */
		List<Trecho> rodoviasPerto(int x0, int z0, int x1, int z1, double folga);

		double altura(Trecho t, double s);

		int chao(int x, int z);

		boolean destruido(Trecho t, double s);

		/** As caixas dos prédios da beira da rodovia (os postos). */
		List<int[]> postos(Trecho t);

		/** As reservas da sinalização da rodovia ({estação de, até, lado de, até}). */
		List<double[]> reservasDaSinalizacao(Trecho t);

		/** As caixas do que o bloqueio evita a até 'folga' do retângulo: as pistas de terra, as quedas, os distritos e as bases (o alcance). */
		List<int[]> evitar(int x0, int z0, int x1, int z1, double folga);

		/** Algum trilho a menos de 'folga' do ponto? */
		boolean trilhoPerto(double x, double z, double folga);

		/** As outras cidades (vilas e metrópoles) perto do ponto. */
		List<Povoado> cidadesPerto(double x, double z);
	}

	private final List<Bloqueio> lista;
	private final Map<String, Integer> recusas;

	private BloqueiosMilitares(List<Bloqueio> lista, Map<String, Integer> recusas) {
		this.lista = List.copyOf(lista);
		this.recusas = Map.copyOf(recusas);
	}

	public static final BloqueiosMilitares NENHUM = new BloqueiosMilitares(List.of(), Map.of());

	public List<Bloqueio> lista() {
		return this.lista;
	}

	public Map<String, Integer> recusas() {
		return this.recusas;
	}

	/** As reservas dos bloqueios no trecho. */
	public List<double[]> reservas(Trecho t) {
		List<double[]> r = new ArrayList<>();
		for (Bloqueio b : this.lista) {
			if (b.t() != null && b.t().semente() == t.semente()) {
				r.addAll(b.reservas());
			}
		}
		return r;
	}

	/** A semente dos bloqueios da cidade. */
	static long semente(Povoado c) {
		return Povoados.mistura(c.semente() ^ SAL);
	}

	/** As rodovias que chegam na metrópole (uma das pontas é ela), na ordem da semente. */
	static List<Trecho> chegando(Povoado c, Leitura ler) {
		int r = c.raio() + (int) ATE + 120;
		List<Trecho> saida = new ArrayList<>();
		for (Trecho t : ler.rodoviasPerto(c.x() - r, c.z() - r, c.x() + r, c.z() + r, 0)) {
			if (!t.rua() && !t.ferrovia() && (t.a().equals(c) || t.b().equals(c))) {
				saida.add(t);
			}
		}
		saida.sort(Comparator.comparingLong(Trecho::semente));
		return saida;
	}

	/** Os bloqueios das entradas da metrópole (nenhum fora da metrópole). */
	public static BloqueiosMilitares daMetropole(Povoado c, Povoados povoados, Leitura ler) {
		if (c.tipo() != Povoados.Tipo.METROPOLE) {
			return NENHUM;
		}
		List<Bloqueio> feitos = new ArrayList<>();
		Map<String, Integer> recusas = new TreeMap<>();
		long sem = semente(c);
		for (Trecho t : chegando(c, ler)) {
			if (povoados.dado(sem, t.semente(), C_ENTRADA) >= CHANCE_NA_ENTRADA) {
				continue;
			}
			Bloqueio b = naEntrada(c, t, povoados, ler, recusas);
			if (b != null) {
				feitos.add(b);
			}
		}
		return new BloqueiosMilitares(feitos, recusas);
	}

	/** As pontas sorteadas da metrópole (as que pediram o bloqueio, antes de conferir o lugar). */
	public static int pedidos(Povoado c, Povoados povoados, Leitura ler) {
		if (c.tipo() != Povoados.Tipo.METROPOLE) {
			return 0;
		}
		int n = 0;
		for (Trecho t : chegando(c, ler)) {
			n += povoados.dado(semente(c), t.semente(), C_ENTRADA) < CHANCE_NA_ENTRADA ? 1 : 0;
		}
		return n;
	}

	/**
	 * O bloqueio na rodovia t que chega na metrópole c: a estação a borda + D (de DE a ATE, a sorteada primeiro, depois de 20 em 20 para os
	 * dois lados), o primeiro lugar que serve; null se nenhum.
	 */
	static Bloqueio naEntrada(Povoado c, Trecho t, Povoados povoados, Leitura ler, Map<String, Integer> recusas) {
		long sem = Povoados.mistura(semente(c) ^ t.semente());
		SplittableRandom q = new SplittableRandom(sem ^ C_COMPOSICAO);
		double alvo = DE + povoados.dado(sem, 0, C_LUGAR) * (ATE - DE);
		boolean chegaEmB = t.b().equals(c);
		int d = chegaEmB ? 1 : -1;
		// a composição sorteada antes (o mesmo bloqueio em qualquer ordem)
		Composicao comp = Composicao.sortear(q, 3, 8);
		List<Double> tentativas = new ArrayList<>();
		tentativas.add(alvo);
		for (double k = 20; k <= ATE - DE; k += 20) {
			if (alvo + k <= ATE) {
				tentativas.add(alvo + k);
			}
			if (alvo - k >= DE) {
				tentativas.add(alvo - k);
			}
		}
		for (double dist : tentativas) {
			Double s = estacaoNaDistancia(c, t, c.raio() + dist, chegaEmB);
			if (s == null) {
				recusar(recusas, "curta");
				continue;
			}
			Bloqueio b = montarNaRodovia(c, t, s, d, comp, ler, recusas);
			if (b != null) {
				return b;
			}
		}
		return null;
	}

	/** A estação do trecho em que a distância ao centro da cidade passa 'alvo', andando da ponta da cidade para fora. */
	static Double estacaoNaDistancia(Povoado c, Trecho t, double alvo, boolean chegaEmB) {
		double l = t.comprimento();
		for (double k = 0; k <= l; k += 2) {
			double s = chegaEmB ? l - k : k;
			double[] p = Povoados.pontoNaEstacao(t, s);
			if (c.distancia(p[0], p[1]) >= alvo) {
				return s;
			}
		}
		return null;
	}

	private static void recusar(Map<String, Integer> recusas, String motivo) {
		recusas.merge(motivo, 1, Integer::sum);
	}

	/** O que o bloqueio tem, sorteado antes de conferir o lugar. */
	record Composicao(boolean blindado, boolean jipeEmPe, int fila, int grauDoCaminhao, int grauDoJipe, int grauDoBlindado, double giroDoCaminhao,
			double giroDoJipe, int ladoDoHolofote, long semente) {
		static Composicao sortear(SplittableRandom q, int filaMin, int filaMax) {
			boolean blindado = q.nextDouble() < 0.4;
			boolean jipe = q.nextDouble() < 0.85;
			int fila = filaMin + q.nextInt(filaMax - filaMin + 1);
			int g1 = grau(q);
			int g2 = grau(q);
			int g3 = grau(q);
			double giro1 = 80 + q.nextDouble() * 20;
			double giro2 = (q.nextBoolean() ? 1 : -1) * (25 + q.nextDouble() * 30);
			return new Composicao(blindado, jipe, fila, g1, g2, g3, giro1, giro2, q.nextBoolean() ? 1 : -1, q.nextLong());
		}

		static int grau(SplittableRandom q) {
			double u = q.nextDouble();
			return u < 0.6 ? 0 : u < 0.88 ? 1 : 2;
		}
	}

	/** O ponto do mundo na estação s, a 'lado' do meio (positivo do lado da normal (-dirZ, dirX)), como o do bloqueio policial. */
	public static double[] ponto(Trecho t, double s, double lado) {
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		return new double[] {p[0] - dir[1] * lado, p[1] + dir[0] * lado};
	}

	/** O rumo (0 norte, 1 leste, 2 sul, 3 oeste) do passo (dx, dz); na diagonal, o eixo maior. */
	static int rumo(double dx, double dz) {
		if (Math.abs(dx) > Math.abs(dz)) {
			return dx > 0 ? 1 : 3;
		}
		return dz > 0 ? 2 : 0;
	}

	/**
	 * A FORMA do bloqueio, num lugar qualquer (a rodovia ou o acesso da base): 'onde' dá o ponto do mundo de (t, l) (t ao longo, crescendo
	 * no sentido de quem chega; l de través, positivo na mão de quem chega), 'rumoDaVia' o rumo do mundo no sentido de quem chega. As peças
	 * e os lugares dos veículos (t, l, giro), relativos ao meio (t = 0).
	 */
	interface Onde {
		double[] em(double t, double l);
	}

	record Forma(List<Peca> pecas, List<double[]> veiculos, List<String> tipos, List<Integer> graus, List<Boolean> civis) {
	}

	static Forma forma(Onde onde, int rumoDaVia, Composicao comp, double meia, int fila, double passoDaFila) {
		List<Peca> pecas = new ArrayList<>();
		List<double[]> lugares = new ArrayList<>();
		List<String> tipos = new ArrayList<>();
		List<Integer> graus = new ArrayList<>();
		List<Boolean> civis = new ArrayList<>();
		SplittableRandom q = new SplittableRandom(comp.semente());
		// a concertina atravessada antes de tudo (com os vãos)
		for (double l = -meia + 0.5; l <= meia - 0.4; l += 1) {
			if (q.nextDouble() < 0.78) {
				peca(pecas, onde.em(-8, l), Material.CONCERTINA, rumoDaVia, 1);
			}
		}
		// as barreiras de concreto em chicana: a da mão de quem chega antes, a da outra mão depois
		for (double l = 0.5; l <= meia - 0.4; l += 1) {
			peca(pecas, onde.em(-4, l), Material.BARREIRA, rumoDaVia, 1);
			peca(pecas, onde.em(0, -l), Material.BARREIRA, rumoDaVia, 1);
		}
		// os ninhos de sacos de areia nos dois acostamentos (a parede ao longo da via) e as pontas dobradas
		int deLado = (rumoDaVia + 1) & 3;
		for (int lado : new int[] {-1, 1}) {
			double l = lado * (meia + 2);
			for (int k = -3; k <= 3; k++) {
				peca(pecas, onde.em(k, l), Material.SACOS_DE_AREIA, deLado, 2);
			}
			peca(pecas, onde.em(-4, l + lado), Material.SACOS_DE_AREIA, rumoDaVia, 2);
			peca(pecas, onde.em(4, l + lado), Material.SACOS_DE_AREIA, rumoDaVia, 1);
			if (lado == comp.ladoDoHolofote()) {
				peca(pecas, onde.em(0, l), Material.HOLOFOTE, (rumoDaVia + 2) & 3, 1);
			}
		}
		// os veículos militares: o caminhão atravessado, o jipe de lado, às vezes o blindado
		lugares.add(new double[] {8, 0, comp.giroDoCaminhao()});
		tipos.add("CAMINHAO_MILITAR");
		graus.add(comp.grauDoCaminhao());
		civis.add(false);
		if (comp.jipeEmPe()) {
			lugares.add(new double[] {15, -meia / 2, comp.giroDoJipe()});
			tipos.add("JIPE");
			graus.add(comp.grauDoJipe());
			civis.add(false);
		}
		if (comp.blindado()) {
			lugares.add(new double[] {22, meia / 2, q.nextDouble() * 16 - 8});
			tipos.add("BLINDADO");
			graus.add(comp.grauDoBlindado());
			civis.add(false);
		}
		// a fila de carros civis parados antes, na mão de quem chegava
		for (int k = 0; k < fila; k++) {
			lugares.add(new double[] {-14 - passoDaFila * k, meia / 2, q.nextInt(9) - 4});
			tipos.add("CIVIL");
			graus.add(0);
			civis.add(true);
		}
		return new Forma(pecas, lugares, tipos, graus, civis);
	}

	private static void peca(List<Peca> pecas, double[] p, Material m, int rumo, int pilha) {
		int x = (int) Math.floor(p[0]);
		int z = (int) Math.floor(p[1]);
		for (Peca o : pecas) {
			if (o.x() == x && o.z() == z && m != Material.HOLOFOTE) {
				return;
			}
		}
		pecas.add(new Peca(x, z, m, rumo, pilha));
	}

	/** O bloqueio na rodovia, no meio s (o sentido de quem chega 'd'); null se o lugar não serve (o motivo vai para as recusas). */
	static Bloqueio montarNaRodovia(Povoado c, Trecho t, double s, int d, Composicao comp, Leitura ler, Map<String, Integer> recusas) {
		// de t = -14 - 7·(fila - 1) (o último da fila) a t = 26 (o blindado), mais as folgas
		double tMin = -14 - 7.0 * (comp.fila() - 1) - 6;
		double tMax = 30;
		double sDe = Math.min(s + d * tMin, s + d * tMax);
		double sAte = Math.max(s + d * tMin, s + d * tMax);
		if (sDe < 20 || sAte > t.comprimento() - 20) {
			recusar(recusas, "ponta");
			return null;
		}
		// o trecho destruído só no miolo (as peças e os militares); o carro da fila que cair num pedaço destruído fica sem (a Frota)
		double mDe = Math.min(s - d * 10, s + d * tMax);
		double mAte = Math.max(s - d * 10, s + d * tMax);
		for (double si = mDe; si <= mAte; si += 2) {
			if (ler.destruido(t, si)) {
				recusar(recusas, "destruído");
				return null;
			}
		}
		for (double si = sDe; si <= sAte; si += 4) {
			double[] p = Povoados.pontoNaEstacao(t, si);
			if (Math.abs(ler.altura(t, si) - ler.chao((int) Math.floor(p[0]), (int) Math.floor(p[1]))) > 3) {
				recusar(recusas, "ponte ou corte");
				return null;
			}
			if (ler.trilhoPerto(p[0], p[1], 36)) {
				recusar(recusas, "trilho");
				return null;
			}
			for (Povoado o : ler.cidadesPerto(p[0], p[1])) {
				if (o.distancia(p[0], p[1]) < o.raio() + 40) {
					recusar(recusas, "cidade");
					return null;
				}
			}
		}
		double[] a = ponto(t, sDe, 0);
		double[] b = ponto(t, sAte, 0);
		int x0 = (int) Math.floor(Math.min(a[0], b[0])) - 12;
		int z0 = (int) Math.floor(Math.min(a[1], b[1])) - 12;
		int x1 = (int) Math.ceil(Math.max(a[0], b[0])) + 12;
		int z1 = (int) Math.ceil(Math.max(a[1], b[1])) + 12;
		for (Trecho o : ler.rodoviasPerto(x0, z0, x1, z1, 24)) {
			if (o.semente() == t.semente()) {
				continue;
			}
			for (double si = sDe; si <= sAte; si += 4) {
				double[] p = ponto(t, si, 0);
				Povoados.Posicao pos = Povoados.posicao(o, p[0], p[1]);
				if (pos != null && Math.abs(pos.lado()) < 30) {
					recusar(recusas, "junção");
					return null;
				}
			}
		}
		for (int[] caixa : ler.postos(t)) {
			for (double si = sDe; si <= sAte; si += 4) {
				double[] p = ponto(t, si, 0);
				if (Industrias.distancia(caixa[0], caixa[1], caixa[2], caixa[3], p[0], p[1]) < 24) {
					recusar(recusas, "posto");
					return null;
				}
			}
		}
		for (double[] r : ler.reservasDaSinalizacao(t)) {
			if (r[0] < sAte && r[1] > sDe) {
				recusar(recusas, "sinalização");
				return null;
			}
		}
		for (int[] caixa : ler.evitar(x0, z0, x1, z1, 16)) {
			for (double si = sDe; si <= sAte; si += 4) {
				double[] p = ponto(t, si, 0);
				if (Industrias.distancia(caixa[0], caixa[1], caixa[2], caixa[3], p[0], p[1]) < 16) {
					recusar(recusas, "acesso de outro");
					return null;
				}
			}
		}
		// a forma: t ao longo no sentido de quem chega (d), l na mão dele (o lado positivo de quem anda no sentido +1)
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		int rumoDaVia = rumo(dir[0] * d, dir[1] * d);
		Forma f = forma((tt, l) -> ponto(t, s + d * tt, d * l), rumoDaVia, comp, MEIA, comp.fila(), 7);
		List<Veiculo> veiculos = new ArrayList<>();
		SplittableRandom q = new SplittableRandom(comp.semente() ^ 0x5EED_0F_CA77L);
		for (int i = 0; i < f.veiculos().size(); i++) {
			double[] v = f.veiculos().get(i);
			boolean civil = f.civis().get(i);
			veiculos.add(new Veiculo(f.tipos().get(i), f.graus().get(i), q.nextLong(), civil, t, s + d * v[0], d * v[1], d, (float) v[2], 0, 0, 0, 0));
		}
		// a reserva cobre também os ninhos de sacos de areia dos acostamentos (até MEIA + 3, a revisão de 16/10/2026): o carro da Frota largado
		// na beira não fica atravessado neles (o Estacionar não apaga os sacos)
		List<double[]> reservas = List.of(new double[] {sDe, sAte, -MEIA - 4.1, MEIA + 4.1});
		double[] meio = ponto(t, s, 0);
		int nivel = (int) Math.floor(ler.altura(t, s));
		// o acampamento dos soldados ao lado da pista, atrás dos sacos de areia (17/10/2026)
		Colocada acampamento = acampamento((tt, l) -> ponto(t, s + d * tt, d * l), nivel, comp.semente(), terrenoDaRodovia(t, x0, z0, x1, z1, ler), recusas);
		return new Bloqueio("entrada", c, t, s, List.copyOf(f.pecas()), List.copyOf(veiculos), reservas, (int) Math.floor(meio[0]),
				(int) Math.floor(meio[1]), nivel, acampamento == null ? List.of() : List.of(acampamento));
	}

	// ================================================================================================ o acampamento (17/10/2026)
	/** O chão da conta e o que há perto de cada coluna, para o acampamento ao lado da via. */
	public interface Terreno {
		/** O y do topo do chão da coluna antes do acampamento (o chão cru; no acesso da base, o chão da planta). */
		int chao(int x, int z);

		/** A coluna serve (longe da própria via, das outras rodovias, dos postos, dos trilhos, das cidades e do que o bloqueio evita)? */
		boolean serve(int x, int z);
	}

	/** O terreno ao lado do bloqueio na rodovia t (a caixa dele, x0..x1, z0..z1, alargada), pela leitura do mundo. */
	static Terreno terrenoDaRodovia(Trecho t, int x0, int z0, int x1, int z1, Leitura ler) {
		int f = 32;
		List<Trecho> rodovias = ler.rodoviasPerto(x0 - f, z0 - f, x1 + f, z1 + f, 16);
		List<int[]> postos = ler.postos(t);
		List<int[]> evitar = ler.evitar(x0 - f, z0 - f, x1 + f, z1 + f, 8);
		double longeDeOutra = BORDA + com.devilsden.ruinas.estrada.Estrada.TALUDE + 1;
		return new Terreno() {
			@Override
			public int chao(int x, int z) {
				return ler.chao(x, z);
			}

			@Override
			public boolean serve(int x, int z) {
				double px = x + 0.5;
				double pz = z + 0.5;
				for (Trecho o : rodovias) {
					Povoados.Posicao pos = Povoados.posicao(o, px, pz);
					double minimo = o.semente() == t.semente() ? BEIRA_DO_ACAMPAMENTO - 0.5 : longeDeOutra;
					if (pos != null && Math.abs(pos.lado()) < minimo) {
						return false;
					}
				}
				for (int[] q : postos) {
					if (Industrias.distancia(q[0], q[1], q[2], q[3], px, pz) < 4) {
						return false;
					}
				}
				for (int[] q : evitar) {
					if (Industrias.distancia(q[0], q[1], q[2], q[3], px, pz) < 3) {
						return false;
					}
				}
				for (Povoado o : ler.cidadesPerto(px, pz)) {
					if (o.distancia(px, pz) < o.raio() + 30) {
						return false;
					}
				}
				return !ler.trilhoPerto(px, pz, LONGE_DO_TRILHO);
			}
		};
	}

	/** De 'de' a 'de' + n − 1, de 2 em 2, com a última sempre. */
	static int[] deDoisEmDois(int de, int n) {
		int k = (n + 1) / 2 + (n % 2 == 0 ? 1 : 0);
		int[] s = new int[k];
		for (int i = 0; i < k; i++) {
			s[i] = Math.min(de + 2 * i, de + n - 1);
		}
		return s;
	}

	/** A Frente (para onde a obra olha) do rumo do mundo (0 norte, 1 leste, 2 sul, 3 oeste). */
	static Frente frente(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Frente.LESTE;
			case 2 -> Frente.SUL;
			case 3 -> Frente.OESTE;
			default -> Frente.NORTE;
		};
	}

	/** O passo do mundo {dx, dz} do u da obra colocada com a frente f (Colocada.mundo). */
	static int[] passoDoU(Frente f) {
		return switch (f) {
			case NORTE -> new int[] {1, 0};
			case LESTE -> new int[] {0, 1};
			case SUL -> new int[] {-1, 0};
			case OESTE -> new int[] {0, -1};
		};
	}

	/**
	 * O ACAMPAMENTO DOS SOLDADOS ao lado do bloqueio (17/10/2026; a ressalva do dono: "senti a falta da adição de algumas tendas
	 * improvisadas dos soldados"; os números são PROPOSTA do agente): a obra do Acampamento (uma ou duas barracas, o ninho de metralhadora
	 * vazio na ponta de quem chega, a mesa, as caixas, os galões, o varal e o lixo), alinhada ao mundo pelo rumo da via mais perto, de
	 * frente para ela, atrás dos sacos de areia (a beira a BEIRA_DO_ACAMPAMENTO do eixo ou mais longe, até ACAMPAMENTO_MAIS) e no meio do
	 * bloqueio (t = 0). Um lado primeiro (sorteado), depois o outro; o lado serve se toda coluna fica longe da via, o chão da conta a até
	 * DESNIVEL_DO_ACAMPAMENTO do 'nivel' (o y do topo do chão do acampamento: o asfalto do bloqueio) e o terreno 'serve'. A via torta (mais de
	 * 20 graus fora do eixo do mundo) só leva uma barraca. Null: nenhum lado serviu (o motivo vai para as recusas).
	 */
	static Colocada acampamento(Onde onde, int nivel, long semente, Terreno terreno, Map<String, Integer> recusas) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ C_ACAMPAMENTO * 0x9E37_79B9_7F4A_7C15L));
		double uDuas = q.nextDouble();
		int cor = q.nextDouble() < LONA_VERDE ? 0 : 1;
		double falta = 0.2 + 0.6 * q.nextDouble();
		long sd = q.nextLong();
		int primeiro = q.nextBoolean() ? 1 : -1;
		double[] p0 = onde.em(0, 0);
		double[] pt = onde.em(1, 0);
		double[] pl = onde.em(0, 1);
		double tx = pt[0] - p0[0];
		double tz = pt[1] - p0[1];
		double nt = Math.hypot(tx, tz);
		tx /= nt;
		tz /= nt;
		double lx = pl[0] - p0[0];
		double lz = pl[1] - p0[1];
		double nl = Math.hypot(lx, lz);
		lx /= nl;
		lz /= nl;
		double angulo = Math.toDegrees(Math.atan2(Math.abs(tz), Math.abs(tx)));
		boolean torta = Math.min(angulo, 90 - angulo) > 20;
		boolean duas = !torta && uDuas < DUAS_BARRACAS;
		int lv = Acampamento.FUNDO;
		String motivo = "acampamento perto da via";
		// o de duas barracas nos dois lados; sem lugar, o de uma (mais curto ao longo da via) nos dois lados
		for (int lu : duas ? new int[] {Acampamento.COM_DUAS, Acampamento.COM_UMA} : new int[] {Acampamento.COM_UMA}) {
			for (int s : new int[] {primeiro, -primeiro}) {
				Frente fr = frente(rumo(-s * lx, -s * lz));
				boolean troca = fr == Frente.LESTE || fr == Frente.OESTE;
				int wx = troca ? lv : lu;
				int wz = troca ? lu : lv;
				int[] du = passoDoU(fr);
				boolean chegaPeloInicio = du[0] * tx + du[1] * tz > 0;
				lados: for (int mais = 0; mais <= ACAMPAMENTO_MAIS; mais++) {
					double[] p = onde.em(0, s * (BEIRA_DO_ACAMPAMENTO + lv / 2.0 + mais));
					int x0 = (int) Math.round(p[0] - wx / 2.0);
					int z0 = (int) Math.round(p[1] - wz / 2.0);
					// a beira: toda coluna do retângulo do lado certo, longe do eixo (a conta da reta local)
					for (int x = x0; x < x0 + wx; x++) {
						for (int z = z0; z < z0 + wz; z++) {
							double l = (x + 0.5 - p0[0]) * lx + (z + 0.5 - p0[1]) * lz;
							if (l * s < BEIRA_DO_ACAMPAMENTO - 0.5) {
								continue lados;
							}
						}
					}
					// o chão e o lugar, de 2 em 2 (com as bordas)
					boolean serve = true;
					for (int x : deDoisEmDois(x0, wx)) {
						if (!serve) {
							break;
						}
						for (int z : deDoisEmDois(z0, wz)) {
							if (Math.abs(terreno.chao(x, z) - nivel) > DESNIVEL_DO_ACAMPAMENTO) {
								motivo = "acampamento no chão torto";
								serve = false;
								break;
							}
							if (!terreno.serve(x, z)) {
								motivo = "acampamento sem lugar";
								serve = false;
								break;
							}
						}
					}
					if (!serve) {
						break;
					}
					Obra o = new Obra(lu, Acampamento.ALTURA, lv, sd);
					Acampamento.desenhar(o, 0, 0, lu, lv, lu == Acampamento.COM_DUAS ? 2 : 1, chegaPeloInicio, cor, falta, new SplittableRandom(sd));
					o.suporte();
					return new Colocada(o.compactar(), x0, z0, nivel, fr);
				}
			}
		}
		if (recusas != null) {
			recusar(recusas, motivo);
		}
		return null;
	}

	/**
	 * O bloqueio do ACESSO DA BASE: na estrada dela (a reta da junção J até a portaria P), a 'distancia' da junção; a altura do asfalto
	 * pela da planta ('altura': o y do topo do asfalto no ponto). A fila civil é curta (o acesso é curto: de 0 a 2). O acampamento ao lado
	 * da estrada pelo 'terreno' da planta (null: sem acampamento).
	 */
	static Bloqueio noAcesso(Povoado c, double[] juncao, double[] portaria, double distancia, long semente, java.util.function.ToIntBiFunction<Double, Double> altura,
			Terreno terreno) {
		double dx = portaria[0] - juncao[0];
		double dz = portaria[1] - juncao[1];
		double l = Math.hypot(dx, dz);
		double ux = dx / l;
		double uz = dz / l;
		Composicao comp = Composicao.sortear(new SplittableRandom(semente ^ C_COMPOSICAO), 0, 1);
		Onde onde = (t, lado) -> new double[] {juncao[0] + ux * (distancia + t) - uz * lado, juncao[1] + uz * (distancia + t) + ux * lado};
		int rumoDaVia = rumo(ux, uz);
		int fila = Math.min(comp.fila(), (int) Math.max(0, Math.floor((distancia - 14 - 4) / 7) + 1));
		Forma f = forma(onde, rumoDaVia, comp, PlantaDaBase.MEIO_ACESSO, fila, 7);
		List<Veiculo> veiculos = new ArrayList<>();
		SplittableRandom q = new SplittableRandom(comp.semente() ^ 0x5EED_0F_CA78L);
		float rumoDoJogo = (float) Math.toDegrees(Math.atan2(-ux, uz));
		for (int i = 0; i < f.veiculos().size(); i++) {
			double[] v = f.veiculos().get(i);
			double[] p = onde.em(v[0], v[1]);
			int y = altura.applyAsInt(p[0], p[1]);
			veiculos.add(new Veiculo(f.tipos().get(i), f.graus().get(i), q.nextLong(), f.civis().get(i), null, 0, 0, 0, (float) v[2], p[0], p[1], y + 1,
					rumoDoJogo + (float) v[2]));
		}
		double[] meio = onde.em(0, 0);
		int nivel = altura.applyAsInt(meio[0], meio[1]);
		Colocada acampamento = terreno == null ? null : acampamento(onde, nivel, comp.semente(), terreno, null);
		return new Bloqueio("base", c, null, distancia, List.copyOf(f.pecas()), List.copyOf(veiculos), List.of(), (int) Math.floor(meio[0]),
				(int) Math.floor(meio[1]), nivel, acampamento == null ? List.of() : List.of(acampamento));
	}

	@Override
	public String toString() {
		return String.format(Locale.ROOT, "%d bloqueios militares, recusas %s", this.lista.size(), this.recusas);
	}
}
