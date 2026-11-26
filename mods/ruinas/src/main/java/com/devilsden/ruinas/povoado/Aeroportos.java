package com.devilsden.ruinas.povoado;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLongArray;

import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * ONDE FICAM OS AEROPORTOS (M4A1d). O pedido do dono, de 06/10/2026 ([[transportes-m4a1]]): "Aeroportos: só nas maiores
 * megalópoles, uma taxa baixa, cerca de 20% (uma em cada cinco cidades)", "nem toda cidade tem aeroporto"; os aviões e a
 * revisão da taxa ficam para o M4A2. O desenho é o do estudo de 06/10/2026 (o aeroporto.md do M4A1); os números são
 * proposta do agente.
 *
 * - QUEM TEM: a metrópole de raio RAIO_MINIMO (492) ou mais, só pela ficha dela (local e determinística). O raio é
 *   sorteado de 380 a 520, então ~20,4% têm aeroporto, as maiores. Duas classes pelo raio: REGIONAL (492 a 505) e
 *   INTERNACIONAL (506 a 520). Desde a J2 (26/11/2026), o raio SORTEADO (o de antes da escala dos 30% na área); a cerca fica
 *   a raio + folga do DISCO, o maior.
 * - ONDE (o SÍTIO): fora da cidade, a cerca a uma FOLGA de 160 a 560 da borda (a preferida sorteada, depois as vizinhas
 *   dela), num dos 16 rumos (a partir de um giro sorteado), com a pista de lado para a cidade (leste-oeste se a cidade
 *   fica ao norte ou ao sul). Vale o primeiro candidato que passa nos testes: longe dos vulcões, das outras metrópoles e
 *   das vilas, do lado certo do Voronoi das metrópoles (com margem), longe das rodovias da rede e dos trilhos (o nível 1
 *   da ferrovia: as linhas, os pátios com o tronco e os ramais), e com o ACESSO livre (a estrada da porta da cerca até o
 *   centro da metrópole: sem cruzar rodovia nem trilho, longe das vilas, saindo da cidade longe das outras rodovias).
 *
 * A ORDEM DE LEITURA (plano §3.4, crítica 2.6): Povoados → Ferrovias → Aeroportos.sitio → as plantas. O sítio lê os
 * povoados, as rodovias da rede (Povoados.trechosPerto) e os trilhos (Ferrovias.trilhosPerto); ninguém antes dele o lê
 * (a ferrovia não sabe do aeroporto). É só geometria: o chão (a altura H) é da PlantaDoAeroporto. Os sorteios usam a
 * semente da metrópole com o sal próprio (SAL_AEROPORTO), nos canais 1300 a 1399 (a tabela CANAIS).
 *
 * As coordenadas da planta: u ao longo da pista, v de través, positivo para o lado da cidade (sv diz o sinal no mundo).
 * Com a pista em X: x = cx + u, z = cz + sv·v; com a pista em Z: z = cz + u, x = cx + sv·v. Tudo inteiro: o eixo da
 * pista fica numa coluna, e as larguras ímpares saem centradas.
 *
 * Conta pura, sem nada do Minecraft (AeroportosTest). Os caches seguem "get, calcular fora, putIfAbsent".
 */
public final class Aeroportos {
	/** O tamanho do aeroporto, pelo raio da metrópole (proposta do agente). */
	public enum Classe { REGIONAL, INTERNACIONAL }

	// ------------------------------------------------------------------------------------- quem tem (proposta do agente)
	/**
	 * A metrópole de raio a partir disto tem aeroporto: (520,5 − 492)/140 = 20,4% (o pedido: "cerca de 20%"). Uma constante
	 * só, porque o M4A2 vai rever a taxa (506 dá 10,4%; 499, 15,4%; 485, 25,4%).
	 */
	public static final int RAIO_MINIMO = 492;
	/** A partir deste raio, o aeroporto é INTERNACIONAL (~metade dos aeroportos). */
	public static final int RAIO_INTERNACIONAL = 506;

	// ------------------------------------------------------------------------------------ o sítio (proposta do agente)
	/** Fora da cerca, o chão volta ao natural em MISTURA blocos (ChaoDoAeroporto). */
	public static final int MISTURA = 48;
	/** As distâncias da borda da cidade até a cerca, na ordem da busca (a preferida sorteada primeiro). */
	static final int[] FOLGAS = {160, 240, 320, 400, 480, 560};
	/** A cerca fica a pelo menos isto do centro de cada vulcão (a região vai até 577; com a MISTURA, 592). */
	static final double LONGE_DO_VULCAO = 640;
	/** A cerca fica a raio + isto do centro de outra metrópole e de cada vila (100 de folga e a MISTURA). */
	static final double LONGE_DO_POVOADO = 148;
	/** Os cantos da cerca (mais a MISTURA) ficam ao menos isto mais perto da própria metrópole que de qualquer outra. */
	static final double VORONOI = 200;
	/** Nenhum ponto de rodovia da rede a menos disto da cerca (a MISTURA, o talude da rodovia e o posto). */
	static final double LONGE_DA_RODOVIA = 112;
	/** Nenhum ponto de trilho a menos disto (mais a meia largura dele) da cerca. */
	static final double LONGE_DO_TRILHO = 80;
	/**
	 * Nenhuma reserva do terminal de carga nem das estações (M4A1b, Ferrovias.reservasPerto: os lotes, as ruas e o acesso
	 * deles) a menos disto da cerca: a MISTURA do chão e 16 de folga (proposta do agente, 07/10/2026).
	 */
	static final double LONGE_DA_RESERVA = MISTURA + 16;
	/** O acesso: longe das rodovias da rede fora da cidade, a 20° delas na borda da cidade, longe das vilas e dos trilhos. */
	static final double ACESSO_LONGE_DA_RODOVIA = 64;
	static final double ACESSO_ANGULO = 20;
	static final double ACESSO_LONGE_DA_VILA = 64;
	static final double ACESSO_LONGE_DO_TRILHO = 30;
	/** Depois dos primeiros ACESSO_SAIDA blocos, o acesso fica a pelo menos ACESSO_LONGE_DA_CERCA da cerca. */
	static final double ACESSO_SAIDA = 64;
	static final double ACESSO_LONGE_DA_CERCA = 16;
	/** O arco e o "S" do acesso (a rodovia da rede: 6% e 3%). */
	public static final double ARCO_DO_ACESSO = 0.02;
	public static final double ESSE_DO_ACESSO = 0.01;
	/**
	 * Nenhuma parte do aeroporto (a cerca, a MISTURA, as luzes de aproximação) fica a mais disto do centro da metrópole:
	 * 520 + 560 até a cerca, mais a diagonal da maior cerca (1.252), mais as luzes (204) e a MISTURA: 2.584.
	 */
	public static final int ALCANCE = 2700;
	/** O terminal fica onde o centro da cidade se projeta na pista, deslocado até isto de meiaU, e longe das pontas. */
	static final double DESVIO_DO_TERMINAL = 0.25;
	static final int MARGEM_DO_TERMINAL = 140;

	// ------------------------------------------------------------------------------- os sorteios (plano §3.1)
	public static final long SAL_AEROPORTO = 0xAE7090A7031L;
	static final long SAL_ACESSO = 0xACE55070AEL;
	static final long SAL_PORTAO = 0x7047A0AE71L;
	public static final long C_GIRO = 1300;
	public static final long C_FOLGA = 1301;
	public static final long C_ORIENTACAO = 1302;
	public static final long C_COMPRIMENTO = 1303;
	public static final long C_POSICOES = 1304;
	public static final long C_TERMINAL = 1305;
	public static final long C_PORTAO = 1306;
	public static final long C_MATERIAL = 1307;
	public static final long C_MATERIAL_TAXI = 1308;
	public static final long C_DECLINACAO = 1309;
	public static final long C_TAXI_INTEIRA = 1310;
	public static final long C_SAIDAS = 1311;
	public static final long C_ESTADO = 1312;
	public static final long C_TORRE = 1313;
	public static final long C_HANGARES = 1315;
	public static final long C_HANGARZINHOS = 1316;
	public static final long C_CARGA = 1317;
	public static final long C_BOMBEIROS = 1318;
	public static final long C_TANQUES = 1319;
	public static final long C_LADO_DOS_PREDIOS = 1320;
	public static final long C_PONTES = 1321;
	public static final long C_ESTADO_PREDIO = 1322;
	public static final long C_TAMANHO_PREDIO = 1323;
	public static final long C_APROXIMACAO = 1324;
	public static final long C_BIRUTA = 1325;
	public static final long C_VENTO = 1326;
	public static final long C_ROMBOS = 1327;
	public static final long C_CERCA_ALTURA = 1328;
	public static final long C_CERCA_TRECHO = 1329;
	public static final long C_BOMBARDEIO = 1330;
	public static final long C_FILEIRA = 1331;
	public static final long C_AVULSAS = 1333;
	public static final long C_GRANDE = 1334;
	public static final long C_EXPLOSAO = 1335;
	public static final long C_HANGAR_DESABADO = 1336;
	public static final long C_TORRE_PARTIDA = 1337;
	public static final long C_EQUIPAMENTO = 1339;
	/** Os ruídos de coluna (Desgaste.ruido, o dado nas coordenadas, como os da Estrada): sem sal, só o canal. */
	public static final long R_RACHADO = 1340;
	public static final long R_TINTA = 1341;
	public static final long R_BURACO = 1342;
	public static final long R_DUNA = 1343;
	public static final long R_MONTE = 1344;
	public static final long R_ARBUSTO = 1345;
	public static final long R_CRATERA = 1346;
	public static final long R_FUNDO = 1347;
	public static final long C_DUNA = 1350;
	public static final long C_DUNA_COBERTURA = 1351;
	public static final long C_DUNA_LARGURA = 1352;
	public static final long C_MASTRO = 1353;
	public static final long C_LUZ = 1354;
	public static final long C_ESTILO = 1355;
	/** As juntas em toda parte (07/10/2026): a coroa do mastro inteiro (as barras, as luminárias caídas) e as lascas dos tocos. */
	public static final long C_COROA = 1356;
	public static final long C_LASCAS = 1357;
	/**
	 * Os aviões, a planta (M4A2e1, 08/10/2026; o plano do M4A2, 6.4): o ACIDENTE (se tem, o tipo, a ponta, o porte, a cratera de
	 * onde começa, o rasgo da cerca), o primeiro TOQUE (o lugar, o lado, o ângulo), o CAMINHO (o comprimento, o sulco), o FOGO (se
	 * tem, o raio, onde), o estado das LUZES no caminho e o nariz do avião da AVIAÇÃO GERAL; e os ruídos de coluna do sulco (a
	 * beira, a terra jogada) e da fuligem (a mancha, o risco no pavimento).
	 */
	public static final long C_ACIDENTE = 1358;
	public static final long C_TOQUE = 1359;
	public static final long C_CAMINHO = 1360;
	public static final long C_FOGO = 1361;
	public static final long C_LUZES_DO_ACIDENTE = 1362;
	public static final long C_AVIACAO_GERAL = 1363;
	public static final long R_SULCO = 1364;
	public static final long R_FULIGEM = 1365;
	/** Os pares (sal, canal) dos sorteios do aeroporto (o sal 0: os ruídos de coluna). Nenhum se repete (AeroportosTest). */
	public static final long[][] CANAIS = {{SAL_AEROPORTO, C_GIRO}, {SAL_AEROPORTO, C_FOLGA}, {SAL_AEROPORTO, C_ORIENTACAO},
			{SAL_AEROPORTO, C_COMPRIMENTO}, {SAL_AEROPORTO, C_POSICOES}, {SAL_AEROPORTO, C_TERMINAL}, {SAL_AEROPORTO, C_PORTAO},
			{SAL_AEROPORTO, C_MATERIAL}, {SAL_AEROPORTO, C_MATERIAL_TAXI}, {SAL_AEROPORTO, C_DECLINACAO}, {SAL_AEROPORTO, C_TAXI_INTEIRA},
			{SAL_AEROPORTO, C_SAIDAS}, {SAL_AEROPORTO, C_ESTADO}, {SAL_AEROPORTO, C_TORRE},
			{SAL_AEROPORTO, C_HANGARES}, {SAL_AEROPORTO, C_HANGARZINHOS}, {SAL_AEROPORTO, C_CARGA}, {SAL_AEROPORTO, C_BOMBEIROS},
			{SAL_AEROPORTO, C_TANQUES}, {SAL_AEROPORTO, C_LADO_DOS_PREDIOS}, {SAL_AEROPORTO, C_PONTES}, {SAL_AEROPORTO, C_ESTADO_PREDIO},
			{SAL_AEROPORTO, C_TAMANHO_PREDIO}, {SAL_AEROPORTO, C_APROXIMACAO}, {SAL_AEROPORTO, C_BIRUTA}, {SAL_AEROPORTO, C_VENTO},
			{SAL_AEROPORTO, C_ROMBOS}, {SAL_AEROPORTO, C_CERCA_ALTURA}, {SAL_AEROPORTO, C_CERCA_TRECHO}, {SAL_AEROPORTO, C_BOMBARDEIO},
			{SAL_AEROPORTO, C_FILEIRA}, {SAL_AEROPORTO, C_AVULSAS}, {SAL_AEROPORTO, C_GRANDE},
			{SAL_AEROPORTO, C_EXPLOSAO}, {SAL_AEROPORTO, C_HANGAR_DESABADO}, {SAL_AEROPORTO, C_TORRE_PARTIDA},
			{SAL_AEROPORTO, C_EQUIPAMENTO}, {0, R_RACHADO}, {0, R_TINTA}, {0, R_BURACO}, {0, R_DUNA}, {0, R_MONTE}, {0, R_ARBUSTO}, {0, R_CRATERA}, {0, R_FUNDO},
			{SAL_AEROPORTO, C_DUNA}, {SAL_AEROPORTO, C_DUNA_COBERTURA}, {SAL_AEROPORTO, C_DUNA_LARGURA}, {SAL_AEROPORTO, C_MASTRO},
			{SAL_AEROPORTO, C_LUZ}, {SAL_AEROPORTO, C_ESTILO}, {SAL_AEROPORTO, C_COROA}, {SAL_AEROPORTO, C_LASCAS},
			{SAL_AEROPORTO, C_ACIDENTE}, {SAL_AEROPORTO, C_TOQUE}, {SAL_AEROPORTO, C_CAMINHO}, {SAL_AEROPORTO, C_FOGO},
			{SAL_AEROPORTO, C_LUZES_DO_ACIDENTE}, {SAL_AEROPORTO, C_AVIACAO_GERAL}, {0, R_SULCO}, {0, R_FULIGEM}};

	/** Os motivos de cada candidato recusado, somados no jogo todo (o /dd aeroporto contar). */
	private static final String[] MOTIVOS = {"candidatos", "vulcao", "povoado", "voronoi", "rodovia", "trilho", "acesso_vulcao", "acesso_vila",
			"acesso_cerca", "acesso_trilho", "acesso_rodovia", "acesso_angulo", "aeroportos", "sem_lugar"};
	private static final int M_CANDIDATO = 0;
	private static final int M_VULCAO = 1;
	private static final int M_POVOADO = 2;
	private static final int M_VORONOI = 3;
	private static final int M_RODOVIA = 4;
	private static final int M_TRILHO = 5;
	private static final int M_ACESSO_VULCAO = 6;
	private static final int M_ACESSO_VILA = 7;
	private static final int M_ACESSO_CERCA = 8;
	private static final int M_ACESSO_TRILHO = 9;
	private static final int M_ACESSO_RODOVIA = 10;
	private static final int M_ACESSO_ANGULO = 11;
	private static final int M_ACHADO = 12;
	private static final int M_SEM_LUGAR = 13;
	private static final AtomicLongArray CONTAGEM = new AtomicLongArray(MOTIVOS.length);

	/**
	 * As MEDIDAS do aeroporto (blocos; u de −meiaU a meiaU, v positivo para a cidade; proposta do agente, do estudo): o
	 * comprimento ~1:3 da vida real e a largura real (o avião 1:1 do M4A2).
	 * - a pista: lp de comprimento e 2·meia + 1 de largura, o acostamento de asfalto, a área de parada (os chevrons) e a
	 *   faixa de terra depois dela em cada ponta (até a cerca);
	 * - a cerca: u de −meiaU a meiaU, v de vFundo (o lado de fora) a vFrente (o lado da cidade);
	 * - a taxiway paralela (o eixo em vTaxi, 2·meiaTaxi + 1 de largura e o acostamento);
	 * - o pátio (os prédios de frente para a taxiway começam em vPatio0) com as posições de estacionamento de avião (posicoes ×
	 *   larguraPosicao); la, o comprimento do pátio ao longo de u;
	 * - o terminal de vTerminal0 a vTerminal1, a rua do meio-fio em vRua, os estacionamentos de vEstacionamento0 a
	 *   vEstacionamento1;
	 * - as luzes de aproximação vão até 'aproximacao' além da ponta da pista.
	 */
	public record Medidas(int lp, int meia, int acostamento, int parada, int meiaU, int vFundo, int vTaxi, int meiaTaxi, int acostamentoTaxi,
			int vPatio0, int posicoes, int larguraPosicao, int la, int vTerminal0, int vTerminal1, int vRua, int vEstacionamento0,
			int vEstacionamento1, int vFrente, int aproximacao) {
		/** As medidas da classe: 'comprimento' (de 0 a 1) sorteia a pista, de 32 em 32; 'posicoes', quantas posições de avião. */
		public static Medidas de(Classe c, double comprimento, double posicoes) {
			if (c == Classe.REGIONAL) {
				int lp = 576 + 32 * Math.min(4, (int) (comprimento * 5));
				int n = 3 + Math.min(2, (int) (posicoes * 3));
				return new Medidas(lp, 15, 4, 32, lp / 2 + 64, -59, 72, 7, 3, 90, n, 36, n * 36 + 32, 154, 182, 188, 194, 234, 244, 150);
			}
			int lp = 832 + 32 * Math.min(5, (int) (comprimento * 6));
			int n = 5 + Math.min(3, (int) (posicoes * 4));
			return new Medidas(lp, 22, 6, 48, lp / 2 + 96, -76, 104, 10, 4, 126, n, 48, n * 48 + 32, 222, 258, 264, 270, 318, 330, 300);
		}
	}

	/**
	 * O SÍTIO de um aeroporto: a metrópole, a classe, as medidas, o centro (cx, cz) da planta, se a pista corre em X
	 * (emX), o sinal sv do v no mundo, a folga até a cidade, o rumo (graus, da cidade para o aeroporto), o meio do terminal
	 * e a porta da cerca ao longo de u (uT, uG), quantos candidatos foram recusados antes e a semente (com o sal do
	 * aeroporto).
	 */
	public record Sitio(Povoado metropole, Classe classe, Medidas medidas, int cx, int cz, boolean emX, int sv, int folga, double rumo,
			int uT, int uG, int recusados, long semente) {
		public int x(int u, int v) {
			return this.emX ? this.cx + u : this.cx + this.sv * v;
		}

		public int z(int u, int v) {
			return this.emX ? this.cz + this.sv * v : this.cz + u;
		}

		public int u(int x, int z) {
			return this.emX ? x - this.cx : z - this.cz;
		}

		public int v(int x, int z) {
			return this.emX ? this.sv * (z - this.cz) : this.sv * (x - this.cx);
		}

		/** O passo (du, dv) da planta no mundo: {dx, dz}. */
		public int[] noMundo(int du, int dv) {
			return this.emX ? new int[] {du, this.sv * dv} : new int[] {this.sv * dv, du};
		}

		/** O retângulo do mundo {x0, z0, x1, z1} (colunas, inclusive) das colunas de u0..u1 × v0..v1. */
		public int[] caixa(int u0, int v0, int u1, int v1) {
			int xa = this.x(u0, v0);
			int xb = this.x(u1, v1);
			int za = this.z(u0, v0);
			int zb = this.z(u1, v1);
			return new int[] {Math.min(xa, xb), Math.min(za, zb), Math.max(xa, xb), Math.max(za, zb)};
		}

		/** O retângulo da cerca (colunas, inclusive). */
		public int[] cerca() {
			Medidas m = this.medidas;
			return this.caixa(-m.meiaU(), m.vFundo(), m.meiaU(), m.vFrente());
		}

		/** A coluna (x, z) fica dentro da cerca (ou nela)? */
		public boolean dentro(int x, int z) {
			int u = this.u(x, z);
			int v = this.v(x, z);
			return u >= -this.medidas.meiaU() && u <= this.medidas.meiaU() && v >= this.medidas.vFundo() && v <= this.medidas.vFrente();
		}

		/** A distância do ponto (px, pz) até a área das colunas da cerca (0 dentro). */
		public double distanciaACerca(double px, double pz) {
			return distancia(this.cerca(), px, pz);
		}

		/**
		 * Tudo o que o aeroporto mexe no mundo {x0, z0, x1, z1}: a cerca mais a MISTURA, com as luzes de aproximação além das
		 * pontas da pista (o acesso fica de fora: é um Trecho).
		 */
		public int[] alcance() {
			Medidas m = this.medidas;
			int ponta = Math.max(m.meiaU(), m.lp() / 2 + m.aproximacao() + 2);
			int[] c = this.caixa(-ponta, m.vFundo(), ponta, m.vFrente());
			return new int[] {c[0] - MISTURA, c[1] - MISTURA, c[2] + MISTURA, c[3] + MISTURA};
		}

		/** O nó da porta da cerca (um CRUZAMENTO, com a altura presa em H pela planta), onde o acesso começa. */
		public Povoado portao() {
			return new Povoado(Tipo.CRUZAMENTO, this.x(this.uG, this.medidas.vFrente()), this.z(this.uG, this.medidas.vFrente()), 0,
					Povoados.mistura(this.semente ^ SAL_PORTAO));
		}

		/**
		 * O ACESSO: a rodovia da porta até o centro da metrópole (uma curva suave, de semente própria: nunca a de uma rodovia
		 * da rede). Termina na primeira rua da cidade, como as outras (a planta da metrópole acha o encontro). ⚠ A altura do
		 * nó da porta só sai da PlantaDoAeroporto (que a prende em H antes de devolver o trecho): o perfil deste trecho não
		 * pode ser pedido antes dela (crítica 3.2).
		 */
		public Trecho acesso() {
			return Povoados.curva(this.portao(), this.metropole, Povoados.mistura(this.semente ^ SAL_ACESSO), ARCO_DO_ACESSO, ESSE_DO_ACESSO,
					Via.RODOVIA);
		}
	}

	/** O que o sítio de uma metrópole evita, lido uma vez: as outras metrópoles, as vilas, as rodovias, os trilhos e os vulcões. */
	private record Obstaculos(List<Povoado> metropoles, List<Povoado> vilas, List<Trecho> rodovias, List<Trilho> trilhos,
			List<Terminais.Reserva> reservas, List<double[]> vulcoes) {
	}

	private final Povoados povoados;
	private final Ferrovias ferrovias;
	private final Ferrovias.Vulcoes vulcoes;
	private final Ferrovias.Guardados<Long, Optional<Sitio>> sitios = new Ferrovias.Guardados<>(256);

	/** Lê os povoados e a ferrovia (o nível 1: as linhas, os pátios e os ramais); 'vulcoes', os centros dos vulcões. */
	public Aeroportos(Povoados povoados, Ferrovias ferrovias, Ferrovias.Vulcoes vulcoes) {
		this.povoados = povoados;
		this.ferrovias = ferrovias;
		this.vulcoes = vulcoes;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/**
	 * A metrópole tem aeroporto? (só as maiores: o raio SORTEADO, nada mais). Pelo sorteado, e não pelo disco (a J2, 26/11/2026: os
	 * povoados 30% maiores na área): no disco de 433 a 593, quase toda metrópole passaria dos 492; assim a fração fica a aprovada, ~20%.
	 */
	public static boolean tem(Povoado m) {
		return m.tipo() == Tipo.METROPOLE && m.raioSorteado() >= RAIO_MINIMO;
	}

	/** A classe pelo raio SORTEADO (a J2: a metade internacional de antes). */
	public static Classe classe(Povoado m) {
		return m.raioSorteado() >= RAIO_INTERNACIONAL ? Classe.INTERNACIONAL : Classe.REGIONAL;
	}

	/** A semente do aeroporto da metrópole (com o sal próprio: nunca a semente crua do povoado). */
	public static long semente(Povoado m) {
		return Povoados.mistura(m.semente() ^ SAL_AEROPORTO);
	}

	/** O dado do aeroporto de semente 's' (o Povoados.dado). */
	public double dado(long s, long k, long canal) {
		return this.povoados.dado(s, k, canal);
	}

	/** "candidatos 40, vulcao 3, ...": o que aconteceu com os candidatos a sítio até agora, neste jogo. */
	public static String motivos() {
		StringBuilder texto = new StringBuilder();
		for (int i = 0; i < MOTIVOS.length; i++) {
			texto.append(i == 0 ? "" : ", ").append(MOTIVOS[i]).append(' ').append(CONTAGEM.get(i));
		}
		return texto.toString();
	}

	// ==================================================================================================== o sítio
	/** O sítio do aeroporto da metrópole (null se ela não tem aeroporto ou se ele não coube), guardado. */
	public Sitio sitio(Povoado m) {
		if (!tem(m)) {
			return null;
		}
		Optional<Sitio> guardado = this.sitios.get(m.semente());
		if (guardado != null) {
			return guardado.orElse(null);
		}
		Sitio s = this.calcular(m);
		return this.sitios.guardar(m.semente(), Optional.ofNullable(s)).orElse(null);
	}

	/**
	 * Os sítios cujo alcance (a cerca, a MISTURA e as luzes de aproximação), alargado de 'folga', encosta no retângulo; com
	 * 'comAcesso', também os que têm o acesso (a caixa da porta ao centro da metrópole) perto dele.
	 */
	public List<Sitio> sitiosPerto(int x0, int z0, int x1, int z1, double folga, boolean comAcesso) {
		List<Sitio> perto = new ArrayList<>();
		int cel = Povoados.CELULA_METROPOLE;
		double busca = ALCANCE + folga;
		for (int cx = (int) Math.floor((x0 - busca) / cel); cx <= (int) Math.floor((x1 + busca) / cel); cx++) {
			for (int cz = (int) Math.floor((z0 - busca) / cel); cz <= (int) Math.floor((z1 + busca) / cel); cz++) {
				Povoado m = this.povoados.metropoleDaCelula(cx, cz);
				if (m == null || !tem(m) || distancia(new int[] {x0, z0, x1, z1}, m.x(), m.z()) > busca) {
					continue;
				}
				Sitio s = this.sitio(m);
				if (s == null) {
					continue;
				}
				int[] a = s.alcance();
				boolean encosta = a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0;
				if (!encosta && comAcesso) {
					Povoado g = s.portao();
					// a curva do acesso se afasta da reta no máximo 3% do comprimento
					double desvio = (ARCO_DO_ACESSO + ESSE_DO_ACESSO) * m.distancia(g.x(), g.z()) + 8;
					encosta = Math.min(g.x(), m.x()) - desvio - folga <= x1 && Math.max(g.x(), m.x()) + desvio + folga >= x0
							&& Math.min(g.z(), m.z()) - desvio - folga <= z1 && Math.max(g.z(), m.z()) + desvio + folga >= z0;
				}
				if (encosta) {
					perto.add(s);
				}
			}
		}
		return perto;
	}

	private Sitio calcular(Povoado m) {
		long s = semente(m);
		Obstaculos ob = this.obstaculos(m);
		Classe c = classe(m);
		Sitio achado = this.buscar(m, c, s, ob);
		if (achado == null && c == Classe.INTERNACIONAL) {
			achado = this.buscar(m, Classe.REGIONAL, s, ob);
		}
		CONTAGEM.incrementAndGet(achado == null ? M_SEM_LUGAR : M_ACHADO);
		return achado;
	}

	private Obstaculos obstaculos(Povoado m) {
		int r = ALCANCE + (int) LONGE_DA_RODOVIA;
		List<Povoado> metropoles = new ArrayList<>();
		int cx = Math.floorDiv(m.x(), Povoados.CELULA_METROPOLE);
		int cz = Math.floorDiv(m.z(), Povoados.CELULA_METROPOLE);
		for (int i = -2; i <= 2; i++) {
			for (int j = -2; j <= 2; j++) {
				Povoado o = this.povoados.metropoleDaCelula(cx + i, cz + j);
				if (o != null && !o.equals(m)) {
					metropoles.add(o);
				}
			}
		}
		List<Povoado> vilas = new ArrayList<>();
		for (Povoado no : this.povoados.nosPerto(m.x(), m.z(), 2)) {
			if (no.tipo() == Tipo.VILA) {
				vilas.add(no);
			}
		}
		List<Trecho> rodovias = this.povoados.trechosPerto(m.x() - r, m.z() - r, m.x() + r, m.z() + r, 0);
		List<Trilho> trilhos = this.ferrovias.trilhosPerto(m.x() - r, m.z() - r, m.x() + r, m.z() + r, 0);
		// as reservas do terminal de carga e das estações (M4A1b): também nível 1 (a rota das linhas não lê o aeroporto)
		List<Terminais.Reserva> reservas = this.ferrovias.reservasPerto(m.x() - r, m.z() - r, m.x() + r, m.z() + r, 0);
		List<double[]> vulcoes = this.vulcoes.centros(m.x() - r - LONGE_DO_VULCAO, m.z() - r - LONGE_DO_VULCAO, m.x() + r + LONGE_DO_VULCAO,
				m.z() + r + LONGE_DO_VULCAO);
		return new Obstaculos(metropoles, vilas, rodovias, trilhos, reservas, vulcoes);
	}

	/** A busca em ordem fixa: as folgas a partir da preferida, os 16 rumos a partir do giro, as orientações. */
	private Sitio buscar(Povoado m, Classe c, long s, Obstaculos ob) {
		Medidas md = Medidas.de(c, this.dado(s, 0, C_COMPRIMENTO), this.dado(s, 0, C_POSICOES));
		int giro = (int) (this.dado(s, 0, C_GIRO) * 16);
		int preferida = (int) (this.dado(s, 0, C_FOLGA) * FOLGAS.length);
		boolean xPrimeiro = this.dado(s, 0, C_ORIENTACAO) < 0.5;
		int recusados = 0;
		for (int f : ordemPelaPreferida(preferida, FOLGAS.length)) {
			for (int k = 0; k < 16; k++) {
				int rumo = (k + giro) & 15;
				for (boolean emX : orientacoes(rumo, xPrimeiro)) {
					Sitio cand = this.posicionar(m, c, md, FOLGAS[f], rumo, emX, s, recusados);
					CONTAGEM.incrementAndGet(M_CANDIDATO);
					int motivo = this.motivo(cand, ob);
					if (motivo < 0) {
						return cand;
					}
					CONTAGEM.incrementAndGet(motivo);
					recusados++;
				}
			}
		}
		return null;
	}

	/** A ordem das folgas: a preferida, depois as vizinhas alternando (a de baixo primeiro). */
	static int[] ordemPelaPreferida(int preferida, int n) {
		int[] ordem = new int[n];
		int k = 0;
		ordem[k++] = preferida;
		for (int d = 1; k < n; d++) {
			if (preferida - d >= 0) {
				ordem[k++] = preferida - d;
			}
			if (preferida + d < n && k < n) {
				ordem[k++] = preferida + d;
			}
		}
		return ordem;
	}

	/**
	 * A orientação da pista no rumo (de 0 a 15, de 22,5 em 22,5°): de lado para a cidade (em X se a cidade fica ao norte
	 * ou ao sul do aeroporto); nos rumos diagonais, as duas, na ordem sorteada.
	 */
	static boolean[] orientacoes(int rumo, boolean xPrimeiro) {
		if (rumo % 4 == 2) {
			return new boolean[] {xPrimeiro, !xPrimeiro};
		}
		double th = rumo * Math.PI / 8;
		return new boolean[] {Math.abs(Math.sin(th)) > Math.abs(Math.cos(th))};
	}

	/**
	 * O candidato no rumo: o centro empurrado da cidade até a cerca ficar a raio + folga dela (busca binária de 40 passos),
	 * arredondado para o inteiro; o terminal no ponto de u mais perto da cidade (deslocado e longe das pontas) e a porta
	 * na frente da cerca, a um quarto do pátio dele.
	 */
	private Sitio posicionar(Povoado m, Classe c, Medidas md, int folga, int rumo, boolean emX, long s, int recusados) {
		double th = rumo * Math.PI / 8;
		double ux = Math.cos(th);
		double uz = Math.sin(th);
		double lo = 0;
		double hi = 6000;
		for (int passo = 0; passo < 40; passo++) {
			double meio = (lo + hi) / 2;
			double cx = m.x() + ux * meio;
			double cz = m.z() + uz * meio;
			int sv = sinal(m, cx, cz, emX, ux, uz);
			if (distancia(retangulo(md, cx, cz, emX, sv), m.x(), m.z()) < m.raio() + folga) {
				lo = meio;
			} else {
				hi = meio;
			}
		}
		int cx = (int) Math.round(m.x() + ux * hi);
		int cz = (int) Math.round(m.z() + uz * hi);
		int sv = sinal(m, cx, cz, emX, ux, uz);
		double projecao = emX ? m.x() - cx : m.z() - cz;
		int limite = md.meiaU() - md.la() / 2 - MARGEM_DO_TERMINAL;
		double desvio = (this.dado(s, 0, C_TERMINAL) - 0.5) * 2 * DESVIO_DO_TERMINAL * md.meiaU();
		int uT = (int) Math.max(-limite, Math.min(limite, Math.round(projecao + desvio)));
		int uG = uT + (this.dado(s, 0, C_PORTAO) < 0.5 ? -1 : 1) * (md.la() / 4);
		return new Sitio(m, c, md, cx, cz, emX, sv, folga, rumo * 22.5, uT, uG, recusados, s);
	}

	/** O sinal do v (positivo para a cidade): pela posição da cidade em relação ao centro, no eixo de través. */
	private static int sinal(Povoado m, double cx, double cz, boolean emX, double ux, double uz) {
		double d = emX ? m.z() - cz : m.x() - cx;
		if (Math.abs(d) < 1e-9) {
			d = emX ? -uz : -ux;
		}
		return d > 0 ? 1 : -1;
	}

	/** O retângulo da cerca (contínuo, {x0, z0, x1, z1}) com o centro em (cx, cz). */
	private static double[] retangulo(Medidas md, double cx, double cz, boolean emX, int sv) {
		double a = cx - md.meiaU();
		double b = cx + md.meiaU() + 1;
		double v0 = sv > 0 ? md.vFundo() : -md.vFrente();
		double v1 = sv > 0 ? md.vFrente() + 1 : -md.vFundo() + 1;
		if (emX) {
			return new double[] {a, cz + v0, b, cz + v1};
		}
		return new double[] {cx + v0, cz - md.meiaU(), cx + v1, cz + md.meiaU() + 1};
	}

	/** A distância de (px, pz) ao retângulo contínuo {x0, z0, x1, z1} (0 dentro). */
	static double distancia(double[] r, double px, double pz) {
		double dx = Math.max(0, Math.max(r[0] - px, px - r[2]));
		double dz = Math.max(0, Math.max(r[1] - pz, pz - r[3]));
		return Math.sqrt(dx * dx + dz * dz);
	}

	/** A distância de (px, pz) à área das colunas {x0, z0, x1, z1} (inclusive; 0 dentro). */
	public static double distancia(int[] colunas, double px, double pz) {
		return distancia(new double[] {colunas[0], colunas[1], colunas[2] + 1.0, colunas[3] + 1.0}, px, pz);
	}

	// ============================================================================================ os testes
	/** Por que o candidato não serve (o índice em MOTIVOS), ou −1 se serve. */
	private int motivo(Sitio cand, Obstaculos ob) {
		Povoado m = cand.metropole();
		int[] cerca = cand.cerca();
		for (double[] v : ob.vulcoes()) {
			if (distancia(cerca, v[0], v[1]) < LONGE_DO_VULCAO) {
				return M_VULCAO;
			}
		}
		for (Povoado o : ob.metropoles()) {
			if (distancia(cerca, o.x(), o.z()) < o.raio() + LONGE_DO_POVOADO) {
				return M_POVOADO;
			}
		}
		for (Povoado v : ob.vilas()) {
			if (distancia(cerca, v.x(), v.z()) < v.raio() + LONGE_DO_POVOADO) {
				return M_POVOADO;
			}
		}
		// o Voronoi com margem: cada canto da cerca + MISTURA fica VORONOI mais perto da própria metrópole
		int[][] cantos = {{cerca[0] - MISTURA, cerca[1] - MISTURA}, {cerca[2] + 1 + MISTURA, cerca[1] - MISTURA},
				{cerca[0] - MISTURA, cerca[3] + 1 + MISTURA}, {cerca[2] + 1 + MISTURA, cerca[3] + 1 + MISTURA}};
		for (Povoado o : ob.metropoles()) {
			for (int[] p : cantos) {
				if (m.distancia(p[0], p[1]) + VORONOI > o.distancia(p[0], p[1])) {
					return M_VORONOI;
				}
			}
		}
		for (Trecho t : ob.rodovias()) {
			if (Povoados.indicesPerto(t, cerca[0], cerca[1], cerca[2], cerca[3], LONGE_DA_RODOVIA) != null) {
				return M_RODOVIA;
			}
		}
		for (Trilho t : ob.trilhos()) {
			if (Povoados.indicesPerto(t.trecho(), cerca[0], cerca[1], cerca[2], cerca[3], LONGE_DO_TRILHO + Math.max(t.meiaEsquerda(), t.meiaDireita()))
					!= null) {
				return M_TRILHO;
			}
		}
		for (Terminais.Reserva q : ob.reservas()) {
			if (q.encosta(cerca[0], cerca[1], cerca[2], cerca[3], LONGE_DA_RESERVA)) {
				return M_TRILHO;
			}
		}
		return this.motivoDoAcesso(cand, ob);
	}

	/** Os testes do acesso (o estudo, seção 2): (f) vulcão, (d) vila, (g) cerca, (e) trilho, (a, b) rodovia e (c) o ângulo. */
	private int motivoDoAcesso(Sitio cand, Obstaculos ob) {
		Povoado m = cand.metropole();
		Trecho a = cand.acesso();
		double[] xs = a.xs();
		double[] zs = a.zs();
		double[] ss = a.s();
		int n = xs.length;
		double limite = m.raio() + 8;
		for (int i = 0; i < n; i += 2) {
			if (this.povoados.proibido((int) Math.floor(xs[i]), (int) Math.floor(zs[i]))) {
				return M_ACESSO_VULCAO;
			}
		}
		double[] caixa = caixa(a);
		for (Povoado v : ob.vilas()) {
			if (distancia(caixa, v.x(), v.z()) > v.raio() + ACESSO_LONGE_DA_VILA) {
				continue;
			}
			for (int i = 0; i < n; i++) {
				if (v.distancia(xs[i], zs[i]) < v.raio() + ACESSO_LONGE_DA_VILA) {
					return M_ACESSO_VILA;
				}
			}
		}
		for (int i = 0; i < n; i++) {
			if (ss[i] > ACESSO_SAIDA && cand.distanciaACerca(xs[i], zs[i]) < ACESSO_LONGE_DA_CERCA) {
				return M_ACESSO_CERCA;
			}
		}
		for (Trilho t : ob.trilhos()) {
			double folga = ACESSO_LONGE_DO_TRILHO + Math.max(t.meiaEsquerda(), t.meiaDireita());
			int[] perto = Povoados.indicesPerto(t.trecho(), caixa[0], caixa[1], caixa[2], caixa[3], folga);
			if (perto != null && (cruza(a, 0, n - 1, t.trecho(), perto[0], perto[1]) || pertoDe(a, 0, n - 1, t.trecho(), perto[0], perto[1], folga))) {
				return M_ACESSO_TRILHO;
			}
		}
		for (Terminais.Reserva q : ob.reservas()) {
			if (!q.encosta((int) Math.floor(caixa[0]), (int) Math.floor(caixa[1]), (int) Math.ceil(caixa[2]), (int) Math.ceil(caixa[3]),
					ACESSO_LONGE_DO_TRILHO)) {
				continue;
			}
			for (int i = 0; i < n; i++) {
				if (q.distancia(xs[i], zs[i]) < ACESSO_LONGE_DO_TRILHO) {
					return M_ACESSO_TRILHO;
				}
			}
		}
		// fora do círculo da cidade (raio + 8): nem cruza rodovia da rede, nem passa a menos de 64 dela
		int fora = n - 1;
		while (fora > 0 && m.distancia(xs[fora], zs[fora]) <= limite) {
			fora--;
		}
		double anguloDoAcesso = Math.atan2(zs[Math.min(n - 1, fora + 1)] - m.z(), xs[Math.min(n - 1, fora + 1)] - m.x());
		for (Trecho t : ob.rodovias()) {
			int[] perto = Povoados.indicesPerto(t, caixa[0], caixa[1], caixa[2], caixa[3], ACESSO_LONGE_DA_RODOVIA);
			if (perto != null) {
				int j0 = perto[0];
				int j1 = perto[1];
				for (int j = j0; j <= j1; j++) {
					if (m.distancia(t.xs()[j], t.zs()[j]) <= limite) {
						continue;
					}
					for (int i = 0; i <= fora; i++) {
						double dx = t.xs()[j] - xs[i];
						double dz = t.zs()[j] - zs[i];
						if (dx * dx + dz * dz < ACESSO_LONGE_DA_RODOVIA * ACESSO_LONGE_DA_RODOVIA) {
							return M_ACESSO_RODOVIA;
						}
					}
				}
				if (cruza(a, 0, fora, t, j0, j1)) {
					return M_ACESSO_RODOVIA;
				}
			}
			// na borda da cidade, a 20° ou mais de cada rodovia que chega nela (o encontro não prende a mesma rua)
			boolean chegaAqui = t.a().equals(m) || t.b().equals(m);
			if (chegaAqui) {
				double anguloDaRodovia = anguloNaBorda(t, m, limite);
				double dif = Math.abs(Math.IEEEremainder(anguloDoAcesso - anguloDaRodovia, 2 * Math.PI));
				if (dif < Math.toRadians(ACESSO_ANGULO)) {
					return M_ACESSO_ANGULO;
				}
			}
		}
		return -1;
	}

	/** O ângulo (do centro de m) onde o trecho que chega em m cruza o círculo de raio 'limite'. */
	static double anguloNaBorda(Trecho t, Povoado m, double limite) {
		boolean emB = t.b().equals(m);
		int n = t.xs().length;
		for (int k = 0; k < n; k++) {
			int i = emB ? n - 1 - k : k;
			if (m.distancia(t.xs()[i], t.zs()[i]) > limite) {
				return Math.atan2(t.zs()[i] - m.z(), t.xs()[i] - m.x());
			}
		}
		int i = emB ? 0 : n - 1;
		return Math.atan2(t.zs()[i] - m.z(), t.xs()[i] - m.x());
	}

	/** A caixa contínua {x0, z0, x1, z1} dos pontos do trecho. */
	static double[] caixa(Trecho t) {
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (int i = 0; i < t.xs().length; i++) {
			c[0] = Math.min(c[0], t.xs()[i]);
			c[1] = Math.min(c[1], t.zs()[i]);
			c[2] = Math.max(c[2], t.xs()[i]);
			c[3] = Math.max(c[3], t.zs()[i]);
		}
		return c;
	}

	/** Os segmentos de a (de i0 a i1) cortam os de b (de j0 a j1)? */
	static boolean cruza(Trecho a, int i0, int i1, Trecho b, int j0, int j1) {
		for (int i = Math.max(0, i0); i < Math.min(i1, a.xs().length - 1); i++) {
			double ax0 = Math.min(a.xs()[i], a.xs()[i + 1]);
			double ax1 = Math.max(a.xs()[i], a.xs()[i + 1]);
			double az0 = Math.min(a.zs()[i], a.zs()[i + 1]);
			double az1 = Math.max(a.zs()[i], a.zs()[i + 1]);
			for (int j = Math.max(0, j0); j < Math.min(j1, b.xs().length - 1); j++) {
				if (Math.max(b.xs()[j], b.xs()[j + 1]) < ax0 || Math.min(b.xs()[j], b.xs()[j + 1]) > ax1
						|| Math.max(b.zs()[j], b.zs()[j + 1]) < az0 || Math.min(b.zs()[j], b.zs()[j + 1]) > az1) {
					continue;
				}
				if (Ferrovias.corte(a.xs()[i], a.zs()[i], a.xs()[i + 1], a.zs()[i + 1], b.xs()[j], b.zs()[j], b.xs()[j + 1], b.zs()[j + 1]) != null) {
					return true;
				}
			}
		}
		return false;
	}

	/** Algum ponto de a (de i0 a i1) fica a menos de 'folga' de um segmento de b (de j0 a j1)? */
	static boolean pertoDe(Trecho a, int i0, int i1, Trecho b, int j0, int j1, double folga) {
		for (int i = Math.max(0, i0); i <= Math.min(i1, a.xs().length - 1); i++) {
			for (int j = Math.max(0, j0); j < Math.min(j1, b.xs().length - 1); j++) {
				if (Roteador.distanciaAoSegmento(a.xs()[i], a.zs()[i], b.xs()[j], b.zs()[j], b.xs()[j + 1], b.zs()[j + 1]) < folga) {
					return true;
				}
			}
		}
		return false;
	}
}
