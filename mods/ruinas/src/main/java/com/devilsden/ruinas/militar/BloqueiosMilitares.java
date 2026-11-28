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
 * num deles), o ACAMPAMENTO dos soldados ao lado da pista, atrás dos sacos (desde 16/10/2026, a ressalva do dono: "senti a falta da adição
 * de algumas tendas improvisadas dos soldados"; acampamento: as barracas, o ninho de metralhadora vazio, a mesa, as caixas, os galões, o
 * varal, o lixo) e a FILA de carros civis parados antes, na mão de quem chegava (de 3 a 8 na rodovia). As peças são postas no chão firme
 * da própria coluna (ObrasDaBase.pecas; desde 17/10/2026, os sacos dos ninhos no nível da parede: nivelarOsNinhos); os veículos, pelo mod
 * Carros (NaBase). As RESERVAS ({estação de, até, lado de, até}) vão para a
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
	/** O acampamento dos soldados ao lado da via (16/10/2026): o sorteio dele sai da semente da composição com este canal. */
	public static final long C_ACAMPAMENTO = 1793;
	public static final long[][] CANAIS = {{SAL, C_ENTRADA}, {SAL, C_LUGAR}, {SAL, C_COMPOSICAO}, {SAL, C_ACAMPAMENTO}};
	/**
	 * O ACAMPAMENTO (16/10/2026, proposta do agente): a beira dele fica a isto do eixo da via (os sacos de areia vão até MEIA + 3; a reserva
	 * da Frota, até MEIA + 4,1), no máximo ACAMPAMENTO_MAIS mais longe; a via torta (mais de 20 graus fora do eixo do mundo) só leva uma
	 * barraca; sem lugar para as duas, uma.
	 * <p>
	 * ⛑ 17/10/2026 (a atualização de variação, frente 1C; o dono, na foto do bloqueio: "a tenda aparece literalmente enfincada dentro dos
	 * blocos de areia"): o chão do acampamento era o nível do ASFALTO, e na rodovia num corte ele ficava num buraco de paredes retas de até 3.
	 * Agora o nível dele é o do TERRENO onde ele está (a mediana do chão da conta no retângulo, o chão depois da rodovia: o talude dela já
	 * conta), a até DESNIVEL_DO_ACAMPAMENTO do asfalto (a frente é que precisa vencer o desnível: as duas fileiras dela a até 1 e 2 do nível);
	 * o lugar só serve se o chão varia até VARIACAO_DO_ACAMPAMENTO dentro dele; os lados e o
	 * fundo descem (ou sobem) em talude de 1 para 1 por TALUDE_DO_ACAMPAMENTO colunas (o anel da obra), e a frente é o talude da própria via
	 * (as duas fileiras da frente a até 1 e 2 do nível). Mais alto que o asfalto, a RAMPA da pista até ele.
	 */
	static final double BEIRA_DO_ACAMPAMENTO = 8.5;
	static final int ACAMPAMENTO_MAIS = 5;
	static final int DESNIVEL_DO_ACAMPAMENTO = 5;
	static final int VARIACAO_DO_ACAMPAMENTO = 1;
	/**
	 * Sem lugar no meio do bloqueio (t = 0), o acampamento vai para o lado, deslocado isto ao longo da via (17/10/2026: o chão que varia até
	 * 1 é mais difícil de achar; os dois lados e as distâncias de novo, primeiro para o lado de quem sai).
	 */
	static final int[] DESLOCADOS = {0, 6, -6};
	/** O anel do talude em volta do acampamento (os lados e o fundo): a coluna a d dele fica a até d do nível (1 para 1). */
	public static final int TALUDE_DO_ACAMPAMENTO = 3;
	/** O anel nunca chega mais perto que isto do eixo da via (os sacos dos ninhos vão até MEIA + 3, com o arredondamento da célula). */
	static final double ANEL_LONGE_DA_VIA = 7.0;
	static final double DUAS_BARRACAS = 0.75;
	static final double LONA_VERDE = 0.6;
	/**
	 * Os SACOS DOS NINHOS DOS ACOSTAMENTOS (⛑ 17/10/2026, a frente 1C; "mais inteligência na geração para evitar resultados
	 * bizarros/antinaturais"): cada saco ficava no chão da própria coluna, já no talude da via, e a parede saía em escada. Agora a parede tem
	 * um NÍVEL SÓ, o do acostamento no meio do bloqueio (o topo de todos os sacos igual: as duas pontas também de 2); onde o talude sobe, o
	 * chunk corta o NICHO atrás dela; onde desce, o CALÇO debaixo; o saco cujo chão da conta fica a mais de PILHA_DO_NINHO do nível não cabe e
	 * não sai, e o que sobra sozinho (sem outro saco encostado) também não.
	 */
	static final int PILHA_DO_NINHO = 2;
	/** O nível da peça que vai no chão firme da coluna (a concertina, a barreira, o holofote: o jeito de antes). */
	public static final int NO_CHAO = Integer.MIN_VALUE;
	/**
	 * O acampamento fica a isto (mais a meia largura do trilho) de um trilho: fora do talude dele (PlanoDaFerrovia.TALUDE, 16 além da berma;
	 * ⛑ 16/10/2026, a revisão: com 12, o acampamento podia aplainar o pé do aterro ou do corte da ferrovia).
	 */
	static final double LONGE_DO_TRILHO = com.devilsden.ruinas.estrada.PlanoDaFerrovia.TALUDE + 1;
	/** A rodovia é estreita (Via.RODOVIA: 3,5 de meia pista, 4,5 até o acostamento). */
	static final double MEIA = Via.RODOVIA.meiaPista;
	static final double BORDA = Via.RODOVIA.borda;

	/**
	 * Uma peça: o material (as da base), a frente (o rumo do mundo, 0 norte; a parede fica de través), a pilha e o NÍVEL (o y do topo do
	 * chão debaixo dela: os sacos dos ninhos, desde 17/10/2026; NO_CHAO, o chão firme da coluna).
	 */
	public record Peca(int x, int z, Material m, int rumo, int pilha, int nivel, int extra, int desde) {
		public Peca(int x, int z, Material m, int rumo, int pilha) {
			this(x, z, m, rumo, pilha, NO_CHAO);
		}

		public Peca(int x, int z, Material m, int rumo, int pilha, int nivel) {
			this(x, z, m, rumo, pilha, nivel, 0, 1);
		}

		/** A mesma peça com a FORMA (o extra; a frente 2B da decoração parte 3, 30/10/2026). */
		public Peca comExtra(int e) {
			return new Peca(this.x, this.z, this.m, this.rumo, this.pilha, this.nivel, e, this.desde);
		}
	}

	/**
	 * Um veículo do bloqueio: o tipo (o nome do TipoDeCarro), o grau (o militar: 0 a 2), a semente e se é da fila civil. Na rodovia, o
	 * lugar na pista (o trecho, a estação, o lado, o sentido e o giro: a Frota acha o chão e a pose); no acesso da base, o lugar no mundo
	 * (x, z, o chão e o rumo do jogo).
	 */
	public record Veiculo(String tipo, int grau, long semente, boolean civil, Trecho t, double s, double lado, int sentido, float giro, double x, double z,
			double chao, float rumo, boolean batido) {
		public Veiculo(String tipo, int grau, long semente, boolean civil, Trecho t, double s, double lado, int sentido, float giro, double x, double z,
				double chao, float rumo) {
			this(tipo, grau, semente, civil, t, s, lado, sentido, giro, x, z, chao, rumo, false);
		}

		public boolean naRodovia() {
			return this.t != null;
		}
	}

	/**
	 * Um bloqueio militar: onde ("entrada" ou "base"), a cidade, o trecho (null no acesso da base), as peças, os veículos, as reservas, o
	 * meio e, desde 16/10/2026, os ACAMPAMENTOS ao lado da via (a obra de cada um, com o y0 no nível do chão dele: o chunk aplaina o chão e
	 * põe a obra, ObrasDaBase.pecas; nenhum quando o lado não serve). Desde 17/10/2026, a obra do acampamento tem o anel do talude
	 * (TALUDE_DO_ACAMPAMENTO dos lados e do fundo, sem célula: o chunk só leva o chão de 1 para 1) e a RAMPA da pista até ele ({x, z, y} de
	 * cada coluna: o chunk põe o chão dela no y; vazia quando o acampamento não fica mais alto que a via).
	 */
	public record Bloqueio(String onde, Povoado cidade, Trecho t, double estacao, List<Peca> pecas, List<Veiculo> veiculos, List<double[]> reservas, int x,
			int z, int y, List<Colocada> acampamentos, List<int[]> rampa, boolean rompido) {
		public Bloqueio(String onde, Povoado cidade, Trecho t, double estacao, List<Peca> pecas, List<Veiculo> veiculos, List<double[]> reservas, int x,
				int z, int y, List<Colocada> acampamentos, List<int[]> rampa) {
			this(onde, cidade, t, estacao, pecas, veiculos, reservas, x, z, y, acampamentos, rampa, false);
		}

		/** O retângulo {x0, z0, x1, z1} das peças, dos acampamentos (com o anel), da rampa e dos veículos (com 6 de folga para o comprimento deles). */
		public int[] caixa() {
			int[] c = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
			for (Peca p : this.pecas) {
				c[0] = Math.min(c[0], p.x());
				c[1] = Math.min(c[1], p.z());
				c[2] = Math.max(c[2], p.x());
				c[3] = Math.max(c[3], p.z());
			}
			for (int[] r : this.rampa) {
				c[0] = Math.min(c[0], r[0]);
				c[1] = Math.min(c[1], r[1]);
				c[2] = Math.max(c[2], r[0]);
				c[3] = Math.max(c[3], r[1]);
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

	/** O motivo nas recusas do bloqueio que a regra da J2 não deixa nascer (BasesDoMundo, 28/11/2026). */
	public static final String RECUSA_DA_J2 = "a regra da J2 (o 3º a até 512)";

	/**
	 * Os mesmos bloqueios sem os que a REGRA DA J2 não deixa nascer (BasesDoMundo.nasce, 28/11/2026): a lista na mesma ordem, e as recusas
	 * com o motivo RECUSA_DA_J2 (quantos saíram). Nenhum saiu: este mesmo.
	 */
	BloqueiosMilitares semOs(java.util.function.Predicate<Bloqueio> naoNasce) {
		List<Bloqueio> ficam = new ArrayList<>();
		for (Bloqueio b : this.lista) {
			if (!naoNasce.test(b)) {
				ficam.add(b);
			}
		}
		if (ficam.size() == this.lista.size()) {
			return this;
		}
		Map<String, Integer> recusas = new TreeMap<>(this.recusas);
		recusas.merge(RECUSA_DA_J2, this.lista.size() - ficam.size(), Integer::sum);
		return new BloqueiosMilitares(ficam, recusas);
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
		// o BLOQUEIO ROMPIDO (a frente 2B da decoração parte 3, 30/10/2026): no máximo um por metrópole, pelo sorteio próprio da cidade
		if (!feitos.isEmpty() && !Campanha.deAntes()) {
			SplittableRandom r = new SplittableRandom(Povoados.mistura(sem ^ Campanha.SAL ^ Campanha.C_ROMPIDO * 0x9E37_79B9_7F4A_7C15L));
			if (r.nextDouble() < Campanha.ROMPIDO) {
				int i = r.nextInt(feitos.size());
				feitos.set(i, Campanha.romper(feitos.get(i), r));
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
		// os ninhos de sacos de areia nos dois acostamentos (a parede ao longo da via) e as pontas dobradas; desde 17/10/2026 as duas pontas
		// com a altura da parede (o topo de todos os sacos igual: PILHA_DO_NINHO)
		int deLado = (rumoDaVia + 1) & 3;
		for (int lado : new int[] {-1, 1}) {
			double l = lado * (meia + 2);
			for (int k = -3; k <= 3; k++) {
				peca(pecas, onde.em(k, l), Material.SACOS_DE_AREIA, deLado, PILHA_DO_NINHO);
			}
			peca(pecas, onde.em(-4, l + lado), Material.SACOS_DE_AREIA, rumoDaVia, PILHA_DO_NINHO);
			peca(pecas, onde.em(4, l + lado), Material.SACOS_DE_AREIA, rumoDaVia, PILHA_DO_NINHO);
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
		// o chão da conta ao lado: o chão cru com o talude da rodovia (17/10/2026); os sacos dos ninhos num nível só, o do acostamento
		Terreno terreno = lembrando(terrenoDaRodovia(t, x0, z0, x1, z1, ler));
		List<Peca> pecas = nivelarOsNinhos(f.pecas(), nivel, terreno);
		// o acampamento dos soldados ao lado da pista, atrás dos sacos de areia (16/10/2026), no nível do terreno (17/10/2026)
		Lugar acampamento = acampamento((tt, l) -> ponto(t, s + d * tt, d * l), nivel, comp.semente(), terreno, pecas, recusas);
		Bloqueio feito = new Bloqueio("entrada", c, t, s, List.copyOf(pecas), List.copyOf(veiculos), reservas, (int) Math.floor(meio[0]),
				(int) Math.floor(meio[1]), nivel, acampamento == null ? List.of() : List.of(acampamento.obra()),
				acampamento == null ? List.of() : acampamento.rampa());
		// a frente 2B da decoração parte 3 (30/10/2026; depois do acampamento, dentro da caixa de antes): os ouriços, os sacos, a rede, os miúdos
		return Campanha.noBloqueio(feito, (tt, l) -> ponto(t, s + d * tt, d * l), rumoDaVia, comp.semente(), MEIA);
	}

	/**
	 * Os SACOS DOS NINHOS num nível só (⛑ 17/10/2026, a frente 1C): cada saco de areia da lista ganha o nível 'nivel' (o y do topo do
	 * acostamento no meio do bloqueio) quando o chão da conta da coluna dele fica a até PILHA_DO_NINHO dele (o nicho ou o calço que o chunk
	 * faz não passam da altura da parede); senão ele sai, e sai também o que ficou sozinho (nenhum outro saco nas 8 colunas em volta: um saco
	 * só não é parede). As outras peças, na mesma ordem. Sem o terreno (o acesso da base sem a leitura do mundo), a lista de antes.
	 */
	static List<Peca> nivelarOsNinhos(List<Peca> pecas, int nivel, Terreno terreno) {
		if (terreno == null) {
			return pecas;
		}
		java.util.Set<Long> cabem = new java.util.HashSet<>();
		for (Peca p : pecas) {
			if (p.m() == Material.SACOS_DE_AREIA && Math.abs(terreno.chao(p.x(), p.z()) - nivel) <= PILHA_DO_NINHO) {
				cabem.add(chave(p.x(), p.z()));
			}
		}
		List<Peca> saida = new ArrayList<>();
		for (Peca p : pecas) {
			if (p.m() != Material.SACOS_DE_AREIA) {
				saida.add(p);
				continue;
			}
			if (!cabem.contains(chave(p.x(), p.z()))) {
				continue;
			}
			boolean encostado = false;
			for (int dx = -1; dx <= 1 && !encostado; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					if ((dx != 0 || dz != 0) && cabem.contains(chave(p.x() + dx, p.z() + dz))) {
						encostado = true;
						break;
					}
				}
			}
			if (encostado) {
				saida.add(new Peca(p.x(), p.z(), p.m(), p.rumo(), p.pilha(), nivel, p.extra(), p.desde()));
			}
		}
		return saida;
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	// ================================================================================================ o acampamento (16/10/2026)
	/** O chão da conta e o que há perto de cada coluna, para o acampamento ao lado da via. */
	public interface Terreno {
		/**
		 * O y do topo do chão da coluna antes do acampamento: na rodovia, o chão cru com o talude dela (desde 17/10/2026: o que o chunk acha
		 * quando põe o acampamento, depois da rodovia); no acesso da base, o chão da planta.
		 */
		int chao(int x, int z);

		/** A coluna serve (longe das outras rodovias, dos postos, dos trilhos, das cidades e do que o bloqueio evita)? A própria via: daVia. */
		boolean serve(int x, int z);

		/** A distância do meio da coluna ao eixo da própria via (17/10/2026: o retângulo do acampamento e o anel do talude ficam longe dela). */
		double daVia(int x, int z);
	}

	/**
	 * O chão da coluna depois da rodovia t (17/10/2026, a conta do Estrada.construir e do Estrada.talude): na pista e no acostamento, o y do
	 * asfalto; no talude (até Estrada.TALUDE além da borda), o chão cru preso a 1 para 1 do asfalto (o corte e o aterro); fora, o chão cru.
	 * ⛑ 17/10/2026 (a revisão da 1C): ao lado da ponte (o chão cru fundo demais, Leito.ponte) o Estrada.talude não aterra, e o chão fica o
	 * cru; sem isto, a conta via um talude que o chunk não faz (o saco e a frente do acampamento num chão que não existe).
	 */
	static int chaoDepoisDaRodovia(Trecho t, int x, int z, Leitura ler) {
		int cru = ler.chao(x, z);
		Povoados.Posicao pos = Povoados.posicao(t, x + 0.5, z + 0.5);
		if (pos == null) {
			return cru;
		}
		double a = Math.abs(pos.lado());
		if (a >= BORDA + com.devilsden.ruinas.estrada.Estrada.TALUDE) {
			return cru;
		}
		int h = (int) Math.floor(ler.altura(t, pos.estacao()));
		if (a <= BORDA) {
			return h;
		}
		if (cru < h && com.devilsden.ruinas.estrada.Leito.ponte(h, cru)) {
			return cru;
		}
		int d = (int) Math.ceil(a - BORDA + 1e-6);
		return Math.max(h - d, Math.min(h + d, cru));
	}

	/**
	 * O terreno que guarda o que já leu (17/10/2026): o acampamento procura até 72 lugares, um ao lado do outro, e cada um lê o chão, a
	 * distância da via e o lugar de cada coluna; as colunas se repetem de um lugar para o seguinte. Um por bloqueio (a conta é de uma vez).
	 */
	static Terreno lembrando(Terreno t) {
		if (t == null) {
			return null;
		}
		Map<Long, Integer> chaos = new java.util.HashMap<>();
		Map<Long, Double> vias = new java.util.HashMap<>();
		Map<Long, Boolean> lugares = new java.util.HashMap<>();
		return new Terreno() {
			@Override
			public int chao(int x, int z) {
				return chaos.computeIfAbsent(chave(x, z), k -> t.chao(x, z));
			}

			@Override
			public boolean serve(int x, int z) {
				return lugares.computeIfAbsent(chave(x, z), k -> t.serve(x, z));
			}

			@Override
			public double daVia(int x, int z) {
				return vias.computeIfAbsent(chave(x, z), k -> t.daVia(x, z));
			}
		};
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
				return chaoDepoisDaRodovia(t, x, z, ler);
			}

			@Override
			public double daVia(int x, int z) {
				Povoados.Posicao pos = Povoados.posicao(t, x + 0.5, z + 0.5);
				return pos == null ? Double.MAX_VALUE : Math.abs(pos.lado());
			}

			@Override
			public boolean serve(int x, int z) {
				double px = x + 0.5;
				double pz = z + 0.5;
				for (Trecho o : rodovias) {
					if (o.semente() == t.semente()) {
						continue;
					}
					Povoados.Posicao pos = Povoados.posicao(o, px, pz);
					if (pos != null && Math.abs(pos.lado()) < longeDeOutra) {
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

	/** O acampamento posto (17/10/2026): a obra (o desenho com o anel do talude dos lados e do fundo) e a rampa da pista até ele ({x, z, y}). */
	record Lugar(Colocada obra, List<int[]> rampa) {
	}

	/** A coluna do mundo {x, z} da célula local (u, v) da colocada c (u e v podem sair da obra: a coluna de depois do anel e a frente). */
	static int[] celula(Colocada c, int u, int v) {
		double[] m = c.mundo(u + 0.5, v + 0.5);
		return new int[] {(int) Math.floor(m[0]), (int) Math.floor(m[1])};
	}

	/**
	 * A distância da célula local (u, v) da obra do acampamento (lu × lv, com o anel) ao retângulo do desenho (de u = anel a lu − 1 − anel,
	 * de v = 0 a lv − 1 − anel): 0 dentro; de 1 ao anel, o talude dos lados e do fundo (a frente, v = 0, é a da via e não tem anel).
	 */
	public static int noAnel(int u, int v, int lu, int lv, int anel) {
		int du = u < anel ? anel - u : u > lu - 1 - anel ? u - (lu - 1 - anel) : 0;
		int dv = v > lv - 1 - anel ? v - (lv - 1 - anel) : 0;
		return Math.max(du, dv);
	}

	/**
	 * A colocada vazia de lu × lv (o desenho com o anel) com a frente fr e o canto do DESENHO (a célula local (anel, 0) e a oposta) no
	 * retângulo do mundo que começa em (x0, z0): a mesma conta da Colocada.local, em qualquer frente.
	 */
	static Colocada ondeFica(Frente fr, int lu, int lv, int anel, int luDoDesenho, int lvDoDesenho, int x0, int z0) {
		Colocada prova = new Colocada(new Obra.Pronta(lu, 1, lv, new short[lu * lv][]), 0, 0, 0, fr);
		int[] a = celula(prova, anel, 0);
		int[] b = celula(prova, anel + luDoDesenho - 1, lvDoDesenho - 1);
		return new Colocada(prova.obra(), x0 - Math.min(a[0], b[0]), z0 - Math.min(a[1], b[1]), 0, fr);
	}

	/**
	 * O ACAMPAMENTO DOS SOLDADOS ao lado do bloqueio (16/10/2026; a ressalva do dono: "senti a falta da adição de algumas tendas
	 * improvisadas dos soldados"; os números são PROPOSTA do agente): a obra do Acampamento (uma ou duas barracas, o ninho de metralhadora
	 * vazio na ponta de quem chega, a mesa, as caixas, os galões, o varal e o lixo), alinhada ao mundo pelo rumo da via mais perto, de
	 * frente para ela, atrás dos sacos de areia (a beira a BEIRA_DO_ACAMPAMENTO do eixo ou mais longe, até ACAMPAMENTO_MAIS) e no meio do
	 * bloqueio (t = 0). A via torta (mais de 20 graus fora do eixo do mundo) só leva uma barraca. Null: nenhum lugar serviu (o motivo vai
	 * para as recusas).
	 * <p>
	 * ⛑ 17/10/2026 (a frente 1C; o dono: "mais inteligência na geração para evitar resultados bizarros/antinaturais"): o NÍVEL é o do
	 * terreno, a mediana do chão da conta no desenho (o 'nivel' é o do asfalto: o nível do acampamento fica a até DESNIVEL_DO_ACAMPAMENTO
	 * dele), e o lugar só serve se o chão do desenho varia até VARIACAO_DO_ACAMPAMENTO desse nível; os lados e o fundo levam o anel do
	 * talude (TALUDE_DO_ACAMPAMENTO, 1 para 1, ObrasDaBase.acampamento), e a coluna de depois dele fica a até o anel + 1 do nível (o barranco
	 * que o talude não vence fica fora); a frente é o talude da via (as duas fileiras a até 1 e 2 do nível). O tamanho de duas barracas
	 * primeiro, depois o de uma; em cada um, os dois lados (o sorteado primeiro) a cada distância, de BEIRA_DO_ACAMPAMENTO a
	 * ACAMPAMENTO_MAIS mais longe. Mais alto que o asfalto, a RAMPA (rampa) e o acampamento sem o segundo ninho (a ponta de quem sai é a
	 * entrada).
	 */
	static Lugar acampamento(Onde onde, int nivel, long semente, Terreno terreno, List<Peca> pecas, Map<String, Integer> recusas) {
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
		int anel = TALUDE_DO_ACAMPAMENTO;
		java.util.Set<Long> dasPecas = new java.util.HashSet<>();
		for (Peca p : pecas) {
			dasPecas.add(chave(p.x(), p.z()));
		}
		String motivo = "acampamento perto da via";
		// o de duas barracas; sem lugar, o de uma (mais curto ao longo da via); em cada um, os dois lados a cada distância
		for (int lu : duas ? new int[] {Acampamento.COM_DUAS, Acampamento.COM_UMA} : new int[] {Acampamento.COM_UMA}) {
			int luComAnel = lu + 2 * anel;
			int lvComAnel = lv + anel;
			for (int mais = 0; mais < (ACAMPAMENTO_MAIS + 1) * DESLOCADOS.length; mais++) {
				int deslocado = DESLOCADOS[mais / (ACAMPAMENTO_MAIS + 1)];
				for (int s : new int[] {primeiro, -primeiro}) {
					Frente fr = frente(rumo(-s * lx, -s * lz));
					boolean troca = fr == Frente.LESTE || fr == Frente.OESTE;
					int wx = troca ? lv : lu;
					int wz = troca ? lu : lv;
					int[] du = passoDoU(fr);
					boolean chegaPeloInicio = du[0] * tx + du[1] * tz > 0;
					double[] p = onde.em(deslocado, s * (BEIRA_DO_ACAMPAMENTO + lv / 2.0 + mais % (ACAMPAMENTO_MAIS + 1)));
					int x0 = (int) Math.round(p[0] - wx / 2.0);
					int z0 = (int) Math.round(p[1] - wz / 2.0);
					// a beira: toda coluna do desenho do lado certo, longe do eixo (a conta da reta local e a distância de verdade à via)
					boolean longe = true;
					for (int x = x0; x < x0 + wx && longe; x++) {
						for (int z = z0; z < z0 + wz; z++) {
							double l = (x + 0.5 - p0[0]) * lx + (z + 0.5 - p0[1]) * lz;
							if (l * s < BEIRA_DO_ACAMPAMENTO - 0.5 || terreno.daVia(x, z) < BEIRA_DO_ACAMPAMENTO - 0.5) {
								longe = false;
								break;
							}
						}
					}
					if (!longe) {
						motivo = "acampamento perto da via";
						continue;
					}
					Colocada g = ondeFica(fr, luComAnel, lvComAnel, anel, lu, lv, x0, z0);
					// o nível: a mediana do chão da conta no desenho; o desenho a até VARIACAO dele, e ele a até DESNIVEL do asfalto
					int[] chaos = new int[lu * lv];
					int k = 0;
					int menor = Integer.MAX_VALUE;
					int maior = Integer.MIN_VALUE;
					for (int u = anel; u < anel + lu && maior - menor <= 2 * VARIACAO_DO_ACAMPAMENTO; u++) {
						for (int v = 0; v < lv; v++) {
							int[] c = celula(g, u, v);
							chaos[k] = terreno.chao(c[0], c[1]);
							menor = Math.min(menor, chaos[k]);
							maior = Math.max(maior, chaos[k++]);
						}
					}
					if (maior - menor > 2 * VARIACAO_DO_ACAMPAMENTO) {
						// nenhuma mediana deixa o desenho a até VARIACAO dela (a conta para no meio)
						motivo = "acampamento no chão torto";
						continue;
					}
					java.util.Arrays.sort(chaos);
					int nv = chaos[chaos.length / 2];
					if (Math.abs(nv - nivel) > DESNIVEL_DO_ACAMPAMENTO) {
						motivo = "acampamento longe do nível da via";
						continue;
					}
					if (nv - chaos[0] > VARIACAO_DO_ACAMPAMENTO || chaos[chaos.length - 1] - nv > VARIACAO_DO_ACAMPAMENTO) {
						motivo = "acampamento no chão torto";
						continue;
					}
					String falhou = lugarDoAnel(g, luComAnel, lvComAnel, anel, nv, terreno, dasPecas);
					if (falhou != null) {
						motivo = falhou;
						continue;
					}
					List<int[]> rampa = nv > nivel ? rampa(g, anel, lu, chegaPeloInicio, nv, terreno, dasPecas) : List.of();
					Obra o = new Obra(luComAnel, Acampamento.ALTURA, lvComAnel, sd);
					Acampamento.desenhar(o, anel, 0, lu, lv, lu == Acampamento.COM_DUAS ? 2 : 1, chegaPeloInicio, cor, falta, rampa.isEmpty(),
							new SplittableRandom(sd));
					o.suporte();
					return new Lugar(new Colocada(o.compactar(), g.x0(), g.z0(), nv, fr), rampa);
				}
			}
		}
		if (recusas != null) {
			recusar(recusas, motivo);
		}
		return null;
	}

	/**
	 * O ANEL DO TALUDE e a FRENTE do acampamento (17/10/2026): toda coluna do desenho e do anel serve (Terreno.serve) e não tem peça do
	 * bloqueio, a do anel a ANEL_LONGE_DA_VIA da via ou mais; a coluna de depois do anel (os lados e o fundo) a até o anel + 1 do nível 'nv'
	 * (o talude de 1 para 1 vence o desnível sem deixar parede); as duas fileiras da frente do desenho (o talude da via) a até 1 e 2 dele.
	 * Null: serve; senão, o motivo.
	 */
	static String lugarDoAnel(Colocada g, int lu, int lv, int anel, int nv, Terreno terreno, java.util.Set<Long> dasPecas) {
		for (int u = -1; u <= lu; u++) {
			for (int v = -2; v <= lv; v++) {
				boolean fora = u < 0 || u >= lu || v >= lv;
				if (v < 0) {
					if (u < anel || u > lu - 1 - anel) {
						continue;
					}
					int[] c = celula(g, u, v);
					if (Math.abs(terreno.chao(c[0], c[1]) - nv) > -v) {
						return "acampamento com degrau na frente";
					}
					continue;
				}
				int[] c = celula(g, u, v);
				if (fora) {
					if (Math.abs(terreno.chao(c[0], c[1]) - nv) > anel + 1) {
						return "acampamento na beira de um barranco";
					}
					continue;
				}
				if (!terreno.serve(c[0], c[1]) || dasPecas.contains(chave(c[0], c[1]))) {
					return "acampamento sem lugar";
				}
				if (noAnel(u, v, lu, lv, anel) > 0 && terreno.daVia(c[0], c[1]) < ANEL_LONGE_DA_VIA) {
					return "acampamento perto da via";
				}
			}
		}
		return null;
	}

	/**
	 * A RAMPA da pista até o acampamento mais alto que ela (17/10/2026; 'nv' o nível do acampamento): duas colunas de largura na ponta de
	 * quem sai (a de quem chega tem o ninho), da beira do acostamento até a frente do desenho. O chão dela é o do terreno (o talude da
	 * via), alisado para os degraus de 1 no máximo, da coluna do acostamento à da frente do acampamento (as duas pontas presas), e a terra
	 * batida por cima (o caminho). Cada coluna sai a até 1 do chão dela, e o degrau com a vizinha de fora da rampa não passa de 1 nem do que
	 * o chão já tinha (a rampa não abre parede de lado). Com uma peça do bloqueio no caminho (a ponta da parede dos sacos) ou o chão que
	 * não se alisa assim, um passo para fora, até duas vezes; sem lugar, nenhuma. {x, z, y} de cada coluna.
	 */
	static List<int[]> rampa(Colocada g, int anel, int lu, boolean chegaPeloInicio, int nv, Terreno terreno, java.util.Set<Long> dasPecas) {
		int fim = chegaPeloInicio ? anel + lu - 1 : anel;
		int passo = chegaPeloInicio ? 1 : -1;
		tentativas: for (int tentativa = 0; tentativa < 3; tentativa++) {
			int ua = fim - passo + tentativa * passo;
			Map<Long, Integer> feitas = new java.util.HashMap<>();
			Map<Long, Integer> chaoDe = new java.util.HashMap<>();
			for (int u : new int[] {ua, ua + passo}) {
				List<int[]> coluna = new ArrayList<>();
				int[] beira = null;
				for (int v = -1; v >= -16; v--) {
					int[] c = celula(g, u, v);
					if (terreno.daVia(c[0], c[1]) <= BORDA) {
						beira = c;
						break;
					}
					if (dasPecas.contains(chave(c[0], c[1]))) {
						continue tentativas;
					}
					coluna.add(c);
				}
				if (beira == null || coluna.isEmpty()) {
					continue tentativas;
				}
				int n = coluna.size();
				int[] chao = new int[n];
				for (int i = 0; i < n; i++) {
					chao[i] = terreno.chao(coluna.get(i)[0], coluna.get(i)[1]);
				}
				// as pontas: o acostamento e a frente do acampamento (o nível no desenho; no anel, o chão preso a d dele)
				int naBeira = terreno.chao(beira[0], beira[1]);
				int[] f = celula(g, u, 0);
				int d = noAnel(u, 0, g.obra().lu(), g.obra().lv(), anel);
				int naFrente = Math.max(nv - d, Math.min(nv + d, terreno.chao(f[0], f[1])));
				int[] y = chao.clone();
				// alisado da beira para o acampamento (i = n − 1 encosta no acostamento; i = 0, na frente) e de volta
				y[n - 1] = Math.max(naBeira - 1, Math.min(naBeira + 1, y[n - 1]));
				for (int i = n - 2; i >= 0; i--) {
					y[i] = Math.max(y[i + 1] - 1, Math.min(y[i + 1] + 1, y[i]));
				}
				y[0] = Math.max(naFrente - 1, Math.min(naFrente + 1, y[0]));
				for (int i = 1; i < n; i++) {
					y[i] = Math.max(y[i - 1] - 1, Math.min(y[i - 1] + 1, y[i]));
				}
				if (Math.abs(y[n - 1] - naBeira) > 1) {
					continue tentativas;
				}
				for (int i = 0; i < n; i++) {
					if (Math.abs(y[i] - chao[i]) > 1) {
						continue tentativas;
					}
					feitas.put(chave(coluna.get(i)[0], coluna.get(i)[1]), y[i]);
					chaoDe.put(chave(coluna.get(i)[0], coluna.get(i)[1]), chao[i]);
				}
			}
			// nenhuma parede de lado: com a vizinha de fora da rampa, o degrau de até 1 ou do que o chão já tinha
			List<int[]> celulas = new ArrayList<>();
			for (Map.Entry<Long, Integer> e : feitas.entrySet()) {
				int x = (int) (e.getKey() >> 32);
				int z = (int) e.getKey().longValue();
				int y = e.getValue();
				int antes = chaoDe.get(e.getKey());
				for (int[] dd : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
					long k = chave(x + dd[0], z + dd[1]);
					Integer outra = feitas.get(k);
					int cru = terreno.chao(x + dd[0], z + dd[1]);
					int fica = outra != null ? outra : depoisDoAcampamento(g, anel, nv, x + dd[0], z + dd[1], cru);
					int natural = Math.abs(antes - (outra != null ? chaoDe.get(k) : cru));
					if (Math.abs(y - fica) > Math.max(1, natural)) {
						continue tentativas;
					}
				}
				celulas.add(new int[] {x, z, y});
			}
			celulas.sort(java.util.Comparator.<int[]>comparingInt(c -> c[0]).thenComparingInt(c -> c[1]));
			return List.copyOf(celulas);
		}
		return List.of();
	}

	/** O chão da coluna (x, z) depois do acampamento da colocada g (o chão 'cru' dela antes): o nível no desenho, o talude no anel, fora o cru. */
	static int depoisDoAcampamento(Colocada g, int anel, int nv, int x, int z, int cru) {
		int[] r = g.retangulo();
		if (x < r[0] || x > r[2] || z < r[1] || z > r[3]) {
			return cru;
		}
		int[] uv = g.local(x, z);
		int d = noAnel(uv[0], uv[1], g.obra().lu(), g.obra().lv(), anel);
		return d == 0 ? nv : Math.max(nv - d, Math.min(nv + d, cru));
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
		// os sacos dos ninhos num nível só, o do asfalto do acesso no meio (17/10/2026); o acampamento no nível do terreno
		Terreno lembrado = lembrando(terreno);
		List<Peca> pecas = nivelarOsNinhos(f.pecas(), nivel, lembrado);
		Lugar acampamento = lembrado == null ? null : acampamento(onde, nivel, comp.semente(), lembrado, pecas, null);
		Bloqueio b = new Bloqueio("base", c, null, distancia, List.copyOf(pecas), List.copyOf(veiculos), List.of(), (int) Math.floor(meio[0]),
				(int) Math.floor(meio[1]), nivel, acampamento == null ? List.of() : List.of(acampamento.obra()),
				acampamento == null ? List.of() : acampamento.rampa());
		// a frente 2B da decoração parte 3 (30/10/2026): o mesmo do bloqueio da entrada (o rompido, não: só nas entradas das metrópoles)
		return Campanha.noBloqueio(b, onde, rumoDaVia, comp.semente(), PlantaDaBase.MEIO_ACESSO);
	}

	@Override
	public String toString() {
		return String.format(Locale.ROOT, "%d bloqueios militares, recusas %s", this.lista.size(), this.recusas);
	}
}
