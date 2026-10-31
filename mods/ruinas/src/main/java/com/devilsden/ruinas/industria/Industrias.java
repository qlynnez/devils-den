package com.devilsden.ruinas.industria;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.function.IntBinaryOperator;

import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;
import com.devilsden.ruinas.povoado.Roteador;
import com.devilsden.ruinas.povoado.Terminais;

/**
 * ONDE FICAM OS DISTRITOS INDUSTRIAIS (M4A5, 16/10/2026; o pedido do dono de 08/10/2026, docs/design/01: "ainda faltam as plantas
 * industriais: um local no mapa com fábricas e estruturas tipicamente industriais"; o plano em docs/design/estudos/expansao/industriais.md;
 * os números são proposta do agente). Conta pura, como o sítio das pistas de terra (Pistas), de que copia o esquema:
 * <ul>
 * <li>QUEM TEM: a metrópole, pelo dado da semente dela com o sal próprio (CHANCE; uma parte não acha lugar: ~35% das metrópoles com
 * distrito, medido no IndustriasTest);</li>
 * <li>O QUE É (o SÍTIO): um retângulo alinhado ao mundo (o NÚCLEO, aplainado em H), com a RUA principal (a espinha) de uma ponta à
 * outra, a PORTARIA na ponta virada para a rodovia, a zona da ENTRADA (o estacionamento de um lado, o escritório e o refeitório do
 * outro) e de 2 a 5 LOTES de planta dos dois lados da espinha, cada um de um TIPO sorteado (nenhum vizinho do mesmo lado igual), às
 * vezes com uma rua de través (a CRUZ); o chão volta ao natural em MISTURA;</li>
 * <li>ONDE: do lado de uma RODOVIA DE SAÍDA da cidade (a espinha de frente para ela), a raio + folga do centro; senão, num dos 16 rumos
 * (o resto); o primeiro candidato que passa: longe dos vulcões, das outras cidades (e do lado certo do Voronoi), das rodovias, dos trilhos
 * e das reservas da ferrovia, das ruínas, dos aeroportos (o alcance e o acesso), das PISTAS DE TERRA e das QUEDAS de avião (as caixas
 * delas, lidas por fora: 'pistas' e 'quedas'), com o ACESSO livre (a reta da portaria até a beira da rodovia mais perto) e o chão cru
 * plano o bastante (DESNIVEL).</li>
 * </ul>
 * A ORDEM DE LEITURA (o nível 2,5): lê os povoados, a ferrovia, os sítios dos aeroportos, os das pistas de terra e as quedas (as caixas),
 * os prédios da beira das rodovias (as caixas dos postos, desde a revisão de 16/10/2026) e o chão cru. Ninguém lê os distritos (a planta deles só é lida pelas obras do chunk, pelos veículos e pelo dev): um mundo sem distrito
 * num lugar fica igual ao de antes ali. Os sorteios: a semente da cidade com SAL_INDUSTRIA, nos canais 1800 a 1829 (CANAIS).
 */
public final class Industrias {
	// ------------------------------------------------------------------------------------------- quem tem (proposta do agente)
	/** A metrópole com distrito industrial sorteado (uma parte não acha lugar: ~35% das metrópoles ficam com ele). */
	public static final double CHANCE = 0.6;

	/** Os tipos de planta da 1ª rodada (o plano, 1.1): a metalúrgica, a química, os silos (grãos ou cimento) e a subestação. */
	public enum TipoDePlanta {
		METALURGICA, QUIMICA, SILOS, SUBESTACAO,
		/** O armazém comum (os galpões, a doca, os contêineres): só o lote que sobra do lado mais curto da espinha, nunca sorteado. */
		ARMAZEM;

		/** É uma das plantas (e não o armazém que preenche o lado curto)? */
		public boolean planta() {
			return this != ARMAZEM;
		}
	}

	/** O peso de cada tipo no sorteio (a ordem do TipoDePlanta). */
	static final double[] PESOS_DOS_TIPOS = {32, 30, 24, 14};
	/** O peso do número de plantas (2, 3, 4 e 5). */
	static final double[] PESOS_DO_NUMERO = {25, 35, 25, 15};

	// -------------------------------------------------------------------------------------- as medidas (proposta do agente)
	/** O lote de cada planta: a largura ao longo da espinha (de 4 em 4) e o fundo; a subestação é mais estreita. */
	static final int[] LARGURAS = {64, 100};
	static final int[] LARGURAS_DA_SUBESTACAO = {44, 56};
	static final int[] FUNDOS = {64, 92};
	/** A espinha tem 2·MEIA_RUA + 1 de asfalto (9). */
	public static final int MEIA_RUA = 4;
	/** A zona da entrada (a portaria, o estacionamento, o escritório), ao longo da espinha. */
	public static final int ENTRADA = 44;
	/** A faixa entre a borda do núcleo e os lotes (a cerca fica nela, a 2 da borda). */
	public static final int MARGEM = 6;
	/** A viela entre dois lotes do mesmo lado. */
	public static final int VIELA = 4;
	/** O chão volta ao natural em MISTURA blocos fora do núcleo. */
	public static final int MISTURA = 16;
	/** A rua de través (a cruz), quando os dois lados têm 2 lotes ou mais. */
	static final double CHANCE_DA_CRUZ = 0.5;

	// ------------------------------------------------------------------------------------------ o sítio (proposta do agente)
	/** Da borda da cidade até o ponto da rodovia de saída ao lado do qual fica o distrito, na ordem da busca (a preferida primeiro). */
	static final int[] FOLGAS = {60, 110, 170, 240, 320};
	/** O núcleo fica a isto da rodovia de saída (a mistura, o talude da rodovia, o acesso curto). */
	static final double LONGE_DA_SAIDA = 44;
	static final double LONGE_DO_POVOADO = 120;
	static final double VORONOI = 20;
	/** Nenhum ponto de rodovia da rede a menos disto do núcleo (a mistura e o talude dela). */
	static final double LONGE_DA_RODOVIA = 40;
	static final double LONGE_DO_TRILHO = 80;
	static final double LONGE_DA_RESERVA = 64;
	static final double LONGE_DA_RUINA = 30;
	static final double LONGE_DO_AEROPORTO = 150;
	static final double LONGE_DO_ACESSO = 64;
	/** A caixa da pista de terra (o núcleo, a mistura e a trilha dela) e a da queda de avião (o chão dela) ficam a isto do núcleo. */
	static final double LONGE_DA_PISTA = 60;
	static final double LONGE_DA_QUEDA = 48;
	/**
	 * Os prédios da beira das rodovias (os postos: até ~50 blocos do meio da pista, mais do que os LONGE_DA_RODOVIA do núcleo) ficam a
	 * isto do núcleo: a mistura (16) e uma folga. Sem isto, o posto (construído depois, pela Construcao) caía em cima da cerca, do pátio
	 * ou do chão misturado do distrito (a revisão do M4A5, 16/10/2026).
	 */
	static final double LONGE_DO_POSTO = 28;
	static final double LONGE_DO_VULCAO = 640;

	// --------------------------------------------------------------------------------------- o acesso (proposta do agente)
	/** O acesso asfaltado, da portaria até a beira da rodovia: no máximo isto. */
	static final double ACESSO_MAXIMO = 200;
	static final double ACESSO_LONGE_DO_TRILHO = 30;
	static final double ACESSO_LONGE_DA_RODOVIA = 16;
	static final double ACESSO_LONGE_DO_POVOADO = 24;
	static final double ACESSO_LONGE_DA_RUINA = 12;
	static final double[] DESVIOS_DA_JUNCAO = {0, 16, -16, 32, -32, 48, -48};

	// -------------------------------------------------------------------------------------------------- o chão
	/** O chão cru medido na grade de GRADE_DO_CHAO no núcleo varia no máximo DESNIVEL. */
	static final int DESNIVEL = 20;
	static final int GRADE_DO_CHAO = 24;
	static final int TENTATIVAS_DO_CHAO = 40;

	/**
	 * Nenhuma parte do distrito (o núcleo, a mistura e o acesso) fica a mais disto do centro da cidade: o raio (até ~600), a folga (240),
	 * o ponto na rodovia, a saída (44), o núcleo inteiro (a diagonal: ~360), a mistura (16) e o acesso (200).
	 */
	public static final int ALCANCE = 1700;

	// ----------------------------------------------------------------------------------------- os sorteios (canais 1800 a 1829)
	public static final long SAL_INDUSTRIA = 0x1D057A1A_15E5L;
	/** Se a cidade tem; o número de plantas, os tipos, as larguras, os fundos, a cruz, a folga preferida, o giro, o lado preferido. */
	public static final long C_TEM = 1800;
	public static final long C_NUMERO = 1801;
	public static final long C_TIPO = 1802;
	public static final long C_LARGURA = 1803;
	public static final long C_FUNDO = 1804;
	public static final long C_CRUZ = 1805;
	public static final long C_FOLGA = 1806;
	public static final long C_GIRO = 1807;
	public static final long C_LADO = 1808;
	/** A planta (PlantaDaIndustria): o estado de cada lote, a cerca, a variante de cada tipo, os arranjos, o estrago e os veículos. */
	public static final long C_ESTADO = 1809;
	public static final long C_CERCA = 1810;
	public static final long C_VARIANTE = 1811;
	public static final long C_ARRANJO = 1812;
	public static final long C_ESTRAGO = 1813;
	public static final long C_VEICULOS = 1814;
	public static final long C_MEDIDAS = 1815;
	/** Os ruídos de coluna (o dado nas coordenadas, sem sal): as rachaduras, as manchas do chão, o mato. */
	public static final long R_RACHADO = 1816;
	public static final long R_MANCHA = 1817;
	public static final long R_MATO = 1818;
	public static final long R_PO = 1819;
	/** O saque do cobre da 3O (a decoração parte 3, 31/10/2026): se o distrito tem a cena (no máximo uma) e em que lote ela fica. */
	public static final long C_SAQUE_3O = 1830;
	/** Os pares (sal, canal); nenhum se repete com os de outra conta (IndustriasTest). */
	public static final long[][] CANAIS = {{SAL_INDUSTRIA, C_TEM}, {SAL_INDUSTRIA, C_NUMERO}, {SAL_INDUSTRIA, C_TIPO}, {SAL_INDUSTRIA, C_LARGURA},
			{SAL_INDUSTRIA, C_FUNDO}, {SAL_INDUSTRIA, C_CRUZ}, {SAL_INDUSTRIA, C_FOLGA}, {SAL_INDUSTRIA, C_GIRO}, {SAL_INDUSTRIA, C_LADO},
			{SAL_INDUSTRIA, C_ESTADO}, {SAL_INDUSTRIA, C_CERCA}, {SAL_INDUSTRIA, C_VARIANTE}, {SAL_INDUSTRIA, C_ARRANJO}, {SAL_INDUSTRIA, C_ESTRAGO},
			{SAL_INDUSTRIA, C_VEICULOS}, {SAL_INDUSTRIA, C_MEDIDAS}, {SAL_INDUSTRIA, C_SAQUE_3O}, {0, R_RACHADO}, {0, R_MANCHA}, {0, R_MATO}, {0, R_PO}};

	/** Os motivos de cada candidato recusado, somados no jogo todo (o /dd industria contar). */
	private static final String[] MOTIVOS = {"candidatos", "vulcao", "povoado", "voronoi", "rodovia", "trilho", "ruina", "aeroporto", "pista",
			"queda", "acesso", "chao", "chao_demais", "achadas", "sem_lugar", "posto"};
	private static final int M_CANDIDATO = 0;
	private static final int M_VULCAO = 1;
	private static final int M_POVOADO = 2;
	private static final int M_VORONOI = 3;
	private static final int M_RODOVIA = 4;
	private static final int M_TRILHO = 5;
	private static final int M_RUINA = 6;
	private static final int M_AEROPORTO = 7;
	private static final int M_PISTA = 8;
	private static final int M_QUEDA = 9;
	private static final int M_ACESSO = 10;
	private static final int M_CHAO = 11;
	private static final int M_CHAO_DEMAIS = 12;
	private static final int M_ACHADA = 13;
	private static final int M_SEM_LUGAR = 14;
	private static final int M_POSTO = 15;
	private static final AtomicLongArray CONTAGEM = new AtomicLongArray(MOTIVOS.length);

	/** As caixas {x0, z0, x1, z1} (colunas) de alguma coisa de fora (as pistas de terra, as quedas) que encostam no retângulo alargado. */
	@FunctionalInterface
	public interface Caixas {
		List<int[]> perto(int x0, int z0, int x1, int z1, double folga);
	}

	/** Nada de fora (os testes sem as pistas e as quedas). */
	public static final Caixas NADA = (x0, z0, x1, z1, folga) -> List.of();

	// ======================================================================================================= o desenho
	/** Um lote de planta no desenho (sem lugar ainda): o tipo, o lado da espinha (+1 ou −1), de a0 a a1 ao longo dela e o fundo. */
	public record LoteLocal(TipoDePlanta tipo, int lado, int a0, int a1, int fundo) {
	}

	/**
	 * O DESENHO do distrito (sorteado uma vez por cidade, antes da busca: não depende do lugar): os lotes, o fundo de cada lado, o
	 * comprimento ao longo da espinha e a cruz (o a0 dela, ou −1). As coordenadas locais: a ao longo da espinha, 0 na borda da portaria;
	 * b de través, 0 no meio da espinha, positivo para o lado +1.
	 */
	public record Desenho(List<LoteLocal> lotes, int fundoMais, int fundoMenos, int comprimento, int cruz) {
		/** A largura de través do núcleo. */
		public int largura() {
			return 2 * MEIA_RUA + 1 + this.fundoMais + this.fundoMenos + 2 * MARGEM;
		}

		/** O b da borda do núcleo do lado −1 (negativo) e do lado +1. */
		public int bMenos() {
			return -(MEIA_RUA + this.fundoMenos + MARGEM);
		}

		public int bMais() {
			return MEIA_RUA + this.fundoMais + MARGEM;
		}
	}

	/**
	 * O SÍTIO de um distrito: a cidade, o núcleo (colunas inclusivas), a espinha em X ou em Z, a portaria na ponta menor ou maior, o
	 * meio da espinha (a coluna de través), o desenho, os ACESSOS candidatos ({o x e o z da portaria, o x e o z da junção na beira da
	 * rodovia, a semente do trecho}, na ordem de preferência: a planta pula o que cai num posto), a altura H, a folga, os recusados, as
	 * medidas do chão cru e a semente (com o sal).
	 */
	public record Sitio(Povoado cidade, int x0, int z0, int x1, int z1, boolean emX, boolean portariaNoMenor, int espinha, Desenho desenho,
			List<double[]> acessos, int altura, int folga, int recusados, int medidas, long semente) {
		/** O comprimento ao longo da espinha. */
		public int comprimento() {
			return this.desenho.comprimento();
		}

		/** A coluna do mundo {x, z} do ponto local (a, b). */
		public int[] noMundo(int a, int b) {
			int ao = this.portariaNoMenor ? (this.emX ? this.x0 : this.z0) + a : (this.emX ? this.x1 : this.z1) - a;
			int tr = this.espinha + b;
			return this.emX ? new int[] {ao, tr} : new int[] {tr, ao};
		}

		/** O ponto local {a, b} da coluna do mundo (x, z). */
		public int[] local(int x, int z) {
			int ao = this.emX ? x : z;
			int tr = this.emX ? z : x;
			int a = this.portariaNoMenor ? ao - (this.emX ? this.x0 : this.z0) : (this.emX ? this.x1 : this.z1) - ao;
			return new int[] {a, tr - this.espinha};
		}

		/** O retângulo do mundo {x0, z0, x1, z1} do retângulo local [a0, a1] × [b0, b1]. */
		public int[] retangulo(int a0, int a1, int b0, int b1) {
			int[] p = this.noMundo(a0, b0);
			int[] q = this.noMundo(a1, b1);
			return new int[] {Math.min(p[0], q[0]), Math.min(p[1], q[1]), Math.max(p[0], q[0]), Math.max(p[1], q[1])};
		}

		/** A coluna fica no núcleo? */
		public boolean noNucleo(int x, int z) {
			return x >= this.x0 && x <= this.x1 && z >= this.z0 && z <= this.z1;
		}

		/** A distância do ponto contínuo ao núcleo (0 dentro). */
		public double distanciaAoNucleo(double px, double pz) {
			return distancia(this.x0, this.z0, this.x1, this.z1, px, pz);
		}

		/** A portaria: o ponto contínuo {x, z} no meio da espinha, na borda do núcleo. */
		public double[] portaria() {
			int[] p = this.noMundo(0, 0);
			double ao = this.portariaNoMenor ? (this.emX ? p[0] : p[1]) : (this.emX ? p[0] : p[1]) + 1;
			return this.emX ? new double[] {ao, p[1] + 0.5} : new double[] {p[0] + 0.5, ao};
		}

		/** O que o distrito mexe {x0, z0, x1, z1}: o núcleo com a mistura e os acessos candidatos (com a meia largura deles). */
		public int[] alcance() {
			int[] a = {this.x0 - MISTURA, this.z0 - MISTURA, this.x1 + MISTURA, this.z1 + MISTURA};
			// a mesma folga do alcance da planta (o asfalto e o talude do acesso: PlantaDaIndustria.alcance); com 6, o talude da ponta do
			// acesso passava até 5 blocos do terreno reservado, e a cratera de fora nascia em cima dele (a revisão do M4A5, 16/10/2026)
			int f = PlantaDaIndustria.FOLGA_DO_ACESSO;
			for (double[] t : this.acessos) {
				a[0] = Math.min(a[0], (int) Math.floor(Math.min(t[0], t[2])) - f);
				a[1] = Math.min(a[1], (int) Math.floor(Math.min(t[1], t[3])) - f);
				a[2] = Math.max(a[2], (int) Math.floor(Math.max(t[0], t[2])) + f);
				a[3] = Math.max(a[3], (int) Math.floor(Math.max(t[1], t[3])) + f);
			}
			return a;
		}

		/** A assinatura (o que a ordem dos pedidos não pode mudar). */
		public String assinatura() {
			StringBuilder t = new StringBuilder(String.format(Locale.ROOT, "%d,%d [%d %d %d %d] %s %s %d H%d f%d %s", this.cidade.x(), this.cidade.z(),
					this.x0, this.z0, this.x1, this.z1, this.emX, this.portariaNoMenor, this.espinha, this.altura, this.folga, this.desenho));
			for (double[] d : this.acessos) {
				t.append(' ').append(java.util.Arrays.toString(d));
			}
			return t.toString();
		}

		@Override
		public String toString() {
			return String.format(Locale.ROOT, "Distrito[metrópole (%d, %d) r %d: o núcleo (%d, %d)-(%d, %d), %d plantas, H %d, %d acessos]", this.cidade.x(),
					this.cidade.z(), this.cidade.raio(), this.x0, this.z0, this.x1, this.z1, this.desenho.lotes().size(), this.altura, this.acessos.size());
		}
	}

	/** A distância do ponto (px, pz) ao retângulo de colunas [x0, x1] × [z0, z1] (as bordas dos blocos; 0 dentro). */
	public static double distancia(double x0, double z0, double x1, double z1, double px, double pz) {
		double dx = Math.max(0, Math.max(x0 - px, px - (x1 + 1)));
		double dz = Math.max(0, Math.max(z0 - pz, pz - (z1 + 1)));
		return Math.hypot(dx, dz);
	}

	/** A distância entre dois retângulos de colunas {x0, z0, x1, z1} (0 se encostam). */
	public static double distancia(int[] a, int[] b) {
		double dx = Math.max(0, Math.max(a[0] - (b[2] + 1), b[0] - (a[2] + 1)));
		double dz = Math.max(0, Math.max(a[1] - (b[3] + 1), b[1] - (a[3] + 1)));
		return Math.hypot(dx, dz);
	}

	/** O que a busca de uma cidade evita, lido uma vez. */
	private record Obstaculos(List<Povoado> cidades, List<Trecho> rodovias, List<double[]> caixasDasRodovias, List<Trilho> trilhos,
			List<Terminais.Reserva> reservas, List<Povoado> ruinas, List<double[]> vulcoes, List<int[]> aeroportos, List<Trecho> acessos,
			List<int[]> pistas, List<int[]> quedas) {
	}

	private final Povoados povoados;
	private final Ferrovias ferrovias;
	private final Aeroportos aeroportos;
	private final Ferrovias.Vulcoes vulcoes;
	private final IntBinaryOperator chao;
	private final Caixas pistas;
	private final Caixas quedas;
	private final Caixas postos;
	private final Map<Long, Optional<Sitio>> sitios = new ConcurrentHashMap<>();
	private static final int GUARDADOS = 512;

	/**
	 * Lê os povoados, a ferrovia, os sítios dos aeroportos, as caixas das pistas de terra e das quedas de avião, os centros dos vulcões e
	 * o chão cru ('chao': o y do topo do chão do gerador em (x, z), o Greide.chaoEm no jogo).
	 */
	public Industrias(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, IntBinaryOperator chao, Caixas pistas,
			Caixas quedas) {
		this(povoados, ferrovias, aeroportos, vulcoes, chao, pistas, quedas, NADA);
	}

	/** Com os prédios da beira das rodovias ('postos': as caixas deles, a PlantaDaRodovia no jogo), que o núcleo evita (LONGE_DO_POSTO). */
	public Industrias(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, IntBinaryOperator chao, Caixas pistas,
			Caixas quedas, Caixas postos) {
		this.postos = postos;
		this.povoados = povoados;
		this.ferrovias = ferrovias;
		this.aeroportos = aeroportos;
		this.vulcoes = vulcoes;
		this.chao = chao;
		this.pistas = pistas;
		this.quedas = quedas;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/** A semente do distrito da cidade (com o sal próprio). */
	public static long semente(Povoado c) {
		return Povoados.mistura(c.semente() ^ SAL_INDUSTRIA);
	}

	public double dado(long s, long k, long canal) {
		return this.povoados.dado(s, k, canal);
	}

	/** O dado da cidade sorteou o distrito (só a metrópole)? */
	public boolean sorteada(Povoado c) {
		return c.tipo() == Tipo.METROPOLE && this.dado(semente(c), 0, C_TEM) < CHANCE;
	}

	/** "candidatos 40, vulcao 3, ...": o que aconteceu com os candidatos até agora, neste jogo. */
	public static String motivos() {
		StringBuilder texto = new StringBuilder();
		for (int i = 0; i < MOTIVOS.length; i++) {
			texto.append(i == 0 ? "" : ", ").append(MOTIVOS[i]).append(' ').append(CONTAGEM.get(i));
		}
		return texto.toString();
	}

	// ====================================================================================================== o desenho
	/** O índice sorteado pelos pesos com o dado u (0 a 1). */
	public static int pesado(double[] pesos, double u) {
		double total = 0;
		for (double p : pesos) {
			total += p;
		}
		double r = u * total;
		for (int i = 0; i < pesos.length; i++) {
			r -= pesos[i];
			if (r < 0) {
				return i;
			}
		}
		return pesos.length - 1;
	}

	/**
	 * O DESENHO do distrito da semente 's': de 2 a 5 plantas (o lado +1 com a metade arredondada para cima), os tipos (nenhum vizinho do
	 * mesmo lado igual; os dois de um distrito de 2 diferentes; uma subestação no máximo), as larguras (a subestação mais estreita) e os
	 * fundos (um por lado) e, com 2 lotes ou mais em cada lado, às vezes a cruz depois do primeiro (os dois primeiros com a mesma largura).
	 */
	public Desenho desenho(long s) {
		int n = 2 + pesado(PESOS_DO_NUMERO, this.dado(s, 0, C_NUMERO));
		int mais = (n + 1) / 2;
		int menos = n / 2;
		List<TipoDePlanta> tipos = new ArrayList<>();
		boolean subestacao = false;
		for (int i = 0; i < n; i++) {
			// o vizinho do mesmo lado: os do lado +1 são 0..mais-1, os do −1, mais..n-1
			TipoDePlanta vizinho = i == 0 || i == mais ? null : tipos.get(i - 1);
			TipoDePlanta outro = n == 2 && i == 1 ? tipos.get(0) : null;
			TipoDePlanta t = null;
			for (int k = 0; k < 16; k++) {
				TipoDePlanta c = TipoDePlanta.values()[pesado(PESOS_DOS_TIPOS, this.dado(s, i * 16 + k, C_TIPO))];
				if (c != vizinho && c != outro && !(c == TipoDePlanta.SUBESTACAO && subestacao)) {
					t = c;
					break;
				}
			}
			if (t == null) {
				for (TipoDePlanta c : TipoDePlanta.values()) {
					if (c != vizinho && c != outro && c != TipoDePlanta.SUBESTACAO) {
						t = c;
						break;
					}
				}
			}
			subestacao |= t == TipoDePlanta.SUBESTACAO;
			tipos.add(t);
		}
		int[] larguras = new int[n];
		for (int i = 0; i < n; i++) {
			int[] faixa = tipos.get(i) == TipoDePlanta.SUBESTACAO ? LARGURAS_DA_SUBESTACAO : LARGURAS;
			larguras[i] = faixa[0] + 4 * (int) (this.dado(s, i, C_LARGURA) * ((faixa[1] - faixa[0]) / 4 + 1));
		}
		int fundoMais = FUNDOS[0] + 4 * (int) (this.dado(s, 0, C_FUNDO) * ((FUNDOS[1] - FUNDOS[0]) / 4 + 1));
		int fundoMenos = FUNDOS[0] + 4 * (int) (this.dado(s, 1, C_FUNDO) * ((FUNDOS[1] - FUNDOS[0]) / 4 + 1));
		boolean cruz = mais >= 2 && menos >= 2 && this.dado(s, 0, C_CRUZ) < CHANCE_DA_CRUZ;
		if (cruz) {
			larguras[mais] = larguras[0] = Math.max(larguras[0], larguras[mais]);
		}
		int inicio = MARGEM + ENTRADA;
		List<LoteLocal> lotes = new ArrayList<>();
		int fimMais = inicio;
		int fimMenos = inicio;
		int aCruz = -1;
		for (int lado : new int[] {1, -1}) {
			int de = lado == 1 ? 0 : mais;
			int ate = lado == 1 ? mais : n;
			int a = inicio;
			for (int i = de; i < ate; i++) {
				int a1 = a + larguras[i] - 1;
				lotes.add(new LoteLocal(tipos.get(i), lado, a, a1, lado == 1 ? fundoMais : fundoMenos));
				boolean depoisDaCruz = cruz && i == de;
				if (depoisDaCruz) {
					aCruz = a1 + 1;
				}
				a = a1 + 1 + (depoisDaCruz ? 2 * MEIA_RUA + 1 : VIELA);
			}
			if (lado == 1) {
				fimMais = a;
			} else {
				fimMenos = a;
			}
		}
		// o lado mais curto ganha o ARMAZÉM no que sobra (de 44 a 100 de largura), para o pátio não ficar vazio
		int sobra = Math.abs(fimMais - fimMenos) - VIELA;
		if (sobra >= 44) {
			int lado = fimMais < fimMenos ? 1 : -1;
			int a0 = Math.min(fimMais, fimMenos);
			lotes.add(new LoteLocal(TipoDePlanta.ARMAZEM, lado, a0, a0 + Math.min(100, sobra) - 1, lado == 1 ? fundoMais : fundoMenos));
		}
		int comprimento = Math.max(fimMais, fimMenos) + MARGEM;
		return new Desenho(List.copyOf(lotes), fundoMais, fundoMenos, comprimento, aCruz);
	}

	// ======================================================================================================= o sítio
	/** O sítio do distrito da cidade (null se ela não tem: não sorteou ou não coube), guardado. */
	public Sitio sitio(Povoado c) {
		if (!this.sorteada(c)) {
			return null;
		}
		Optional<Sitio> guardado = this.sitios.get(c.semente());
		if (guardado != null) {
			return guardado.orElse(null);
		}
		Sitio s = this.calcular(c);
		if (this.sitios.size() > GUARDADOS) {
			this.sitios.clear();
		}
		Optional<Sitio> antes = this.sitios.putIfAbsent(c.semente(), Optional.ofNullable(s));
		return antes != null ? antes.orElse(null) : s;
	}

	/** Os sítios cujo alcance (o núcleo, a mistura e os acessos), alargado de 'folga', encosta no retângulo. */
	public List<Sitio> sitiosPerto(int x0, int z0, int x1, int z1, double folga) {
		List<Sitio> perto = new ArrayList<>();
		double busca = ALCANCE + folga;
		int alcance = (int) Math.ceil((Math.max(x1 - x0, z1 - z0) / 2.0 + busca) / Povoados.CELULA_VILA) + 1;
		for (Povoado c : this.povoados.nosPerto(Math.floorDiv(x0 + x1, 2), Math.floorDiv(z0 + z1, 2), alcance)) {
			if (c.tipo() != Tipo.METROPOLE || distancia(x0, z0, x1, z1, c.x(), c.z()) > busca) {
				continue;
			}
			Sitio s = this.sitio(c);
			if (s == null) {
				continue;
			}
			int[] a = s.alcance();
			if (a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0) {
				perto.add(s);
			}
		}
		return perto;
	}

	private Sitio calcular(Povoado c) {
		long s = semente(c);
		Obstaculos ob = this.obstaculos(c);
		Sitio achado = this.buscar(c, s, ob);
		CONTAGEM.incrementAndGet(achado == null ? M_SEM_LUGAR : M_ACHADA);
		return achado;
	}

	private Obstaculos obstaculos(Povoado c) {
		int r = ALCANCE + (int) LONGE_DA_RODOVIA + 64;
		int x0 = c.x() - r;
		int z0 = c.z() - r;
		int x1 = c.x() + r;
		int z1 = c.z() + r;
		List<Povoado> cidades = new ArrayList<>();
		for (Povoado no : this.povoados.nosPerto(c.x(), c.z(), 2)) {
			if (!no.equals(c)) {
				cidades.add(no);
			}
		}
		List<Trecho> rodovias = new ArrayList<>();
		for (Trecho t : this.povoados.trechosPerto(x0, z0, x1, z1, 0)) {
			if (!t.rua() && !t.ferrovia()) {
				rodovias.add(t);
			}
		}
		List<double[]> caixas = new ArrayList<>();
		for (Trecho t : rodovias) {
			caixas.add(caixa(t));
		}
		List<Trilho> trilhos = this.ferrovias == null ? List.of() : this.ferrovias.trilhosPerto(x0, z0, x1, z1, 0);
		List<Terminais.Reserva> reservas = this.ferrovias == null ? List.of() : this.ferrovias.reservasPerto(x0, z0, x1, z1, 0);
		List<Povoado> ruinas = new ArrayList<>();
		int cel = Povoados.CELULA_RUINA;
		for (int cx = Math.floorDiv(x0, cel); cx <= Math.floorDiv(x1, cel); cx++) {
			for (int cz = Math.floorDiv(z0, cel); cz <= Math.floorDiv(z1, cel); cz++) {
				Povoado ruina = this.povoados.ruinaDaCelula(cx, cz);
				if (ruina != null) {
					ruinas.add(ruina);
				}
			}
		}
		List<double[]> vulcoes = this.vulcoes.centros(x0 - LONGE_DO_VULCAO, z0 - LONGE_DO_VULCAO, x1 + LONGE_DO_VULCAO, z1 + LONGE_DO_VULCAO);
		List<int[]> aeroportos = new ArrayList<>();
		List<Trecho> acessos = new ArrayList<>();
		if (this.aeroportos != null) {
			for (Aeroportos.Sitio a : this.aeroportos.sitiosPerto(x0, z0, x1, z1, LONGE_DO_AEROPORTO, true)) {
				aeroportos.add(a.alcance());
				acessos.add(a.acesso());
			}
		}
		List<int[]> pistas = new ArrayList<>(this.pistas.perto(x0, z0, x1, z1, LONGE_DA_PISTA));
		List<int[]> quedas = new ArrayList<>(this.quedas.perto(x0, z0, x1, z1, LONGE_DA_QUEDA));
		return new Obstaculos(cidades, rodovias, caixas, trilhos, reservas, ruinas, vulcoes, aeroportos, acessos, pistas, quedas);
	}

	/** A caixa {x0, z0, x1, z1} dos pontos do trecho. */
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

	/** A ordem das folgas a partir da preferida (a preferida, depois as maiores, depois as menores). */
	static int[] ordem(int preferida, int n) {
		int[] o = new int[n];
		int k = 0;
		for (int i = preferida; i < n; i++) {
			o[k++] = i;
		}
		for (int i = preferida - 1; i >= 0; i--) {
			o[k++] = i;
		}
		return o;
	}

	/**
	 * A busca em ordem fixa: as folgas a partir da preferida; em cada uma, as RODOVIAS DE SAÍDA da cidade (pelo rumo, a partir do giro)
	 * dos dois lados (o preferido primeiro); depois de todas, os 16 rumos (o distrito sem rodovia de saída ao lado: o acesso até a mais
	 * perto). Os sorteios saem todos antes; o chão só é medido no candidato que passou no resto, e no máximo em TENTATIVAS_DO_CHAO deles.
	 */
	private Sitio buscar(Povoado c, long s, Obstaculos ob) {
		Desenho d = this.desenho(s);
		double giro = this.dado(s, 0, C_GIRO) * 2 * Math.PI;
		int ladoPreferido = this.dado(s, 0, C_LADO) < 0.5 ? 1 : -1;
		int preferida = Math.min(FOLGAS.length - 1, (int) (this.dado(s, 0, C_FOLGA) * FOLGAS.length));
		// as rodovias de saída, pelo rumo da saída a partir do giro
		List<double[]> saidas = new ArrayList<>();
		for (int i = 0; i < ob.rodovias().size(); i++) {
			Trecho t = ob.rodovias().get(i);
			boolean daA = t.a().equals(c);
			if (!daA && !t.b().equals(c)) {
				continue;
			}
			int j = daA ? Math.min(t.xs().length - 1, 8) : Math.max(0, t.xs().length - 9);
			double rumo = Math.atan2(t.zs()[j] - c.z(), t.xs()[j] - c.x());
			double depois = ((rumo - giro) % (2 * Math.PI) + 2 * Math.PI) % (2 * Math.PI);
			saidas.add(new double[] {depois, i, daA ? 1 : 0});
		}
		saidas.sort((p, q) -> Double.compare(p[0], q[0]));
		int recusados = 0;
		int[] medidas = {0};
		int noChao = 0;
		List<double[]> candidatos = new ArrayList<>();
		for (int f : ordem(preferida, FOLGAS.length)) {
			for (double[] sa : saidas) {
				for (int lado : new int[] {ladoPreferido, -ladoPreferido}) {
					double[] p = this.aoLadoDaSaida(c, ob.rodovias().get((int) sa[1]), sa[2] == 1, FOLGAS[f], lado);
					if (p != null) {
						candidatos.add(new double[] {p[0], p[1], p[2], p[3], f, p[4], p[5]});
					}
				}
			}
		}
		for (int f : ordem(preferida, FOLGAS.length)) {
			for (int k = 0; k < 16; k++) {
				double rumo = giro + Math.PI / 8 * k;
				double dist = c.raio() + FOLGAS[f] + LONGE_DA_SAIDA;
				candidatos.add(new double[] {c.x() + 0.5 + Math.cos(rumo) * dist, c.z() + 0.5 + Math.sin(rumo) * dist, Math.cos(rumo), Math.sin(rumo), f, 0, 0});
			}
		}
		for (double[] cand : candidatos) {
			CONTAGEM.incrementAndGet(M_CANDIDATO);
			Sitio sitio = this.posicionar(c, s, d, cand[0], cand[1], cand[2], cand[3], cand[5], cand[6], FOLGAS[(int) cand[4]], recusados, ob);
			int motivo = this.motivo(sitio, ob);
			if (motivo < 0) {
				if (noChao >= TENTATIVAS_DO_CHAO) {
					CONTAGEM.incrementAndGet(M_CHAO_DEMAIS);
					return null;
				}
				noChao++;
				int h = this.medirChao(sitio, medidas);
				if (h != Integer.MIN_VALUE) {
					return new Sitio(c, sitio.x0(), sitio.z0(), sitio.x1(), sitio.z1(), sitio.emX(), sitio.portariaNoMenor(), sitio.espinha(), d,
							sitio.acessos(), h, sitio.folga(), recusados, medidas[0], s);
				}
				motivo = M_CHAO;
			}
			CONTAGEM.incrementAndGet(motivo);
			recusados++;
		}
		return null;
	}

	/**
	 * O ponto da rodovia de saída a raio + folga do centro (andando da cidade para fora) e a normal do lado 'lado': {px, pz, nx, nz}; o
	 * distrito fica do lado da normal, a LONGE_DA_SAIDA dela. Null se a rodovia acaba antes.
	 */
	private double[] aoLadoDaSaida(Povoado c, Trecho t, boolean daA, int folga, int lado) {
		double alvo = c.raio() + folga;
		int n = t.xs().length;
		for (int k = 1; k < n; k++) {
			int j = daA ? k : n - 1 - k;
			int i = daA ? j - 1 : j + 1;
			if (c.distancia(t.xs()[j], t.zs()[j]) >= alvo) {
				double dx = t.xs()[j] - t.xs()[i];
				double dz = t.zs()[j] - t.zs()[i];
				double l = Math.hypot(dx, dz);
				if (l < 1e-6) {
					return null;
				}
				return new double[] {t.xs()[j], t.zs()[j], -dz / l * lado, dx / l * lado, dx / l, dz / l};
			}
		}
		return null;
	}

	/**
	 * O candidato: o núcleo do lado da normal (nx, nz) do ponto (px, pz), a LONGE_DA_SAIDA dele (o núcleo inteiro: a meia extensão dele
	 * ao longo da normal) e para fora ao longo da rodovia (ax, az: o núcleo começa na altura do ponto); a espinha no eixo do mundo mais perto da normal, a portaria na ponta de perto do ponto; os acessos da portaria
	 * até a rodovia mais perto dela.
	 */
	private Sitio posicionar(Povoado c, long s, Desenho d, double px, double pz, double nx, double nz, double ax, double az, int folga, int recusados,
			Obstaculos ob) {
		boolean emX = Math.abs(nx) >= Math.abs(nz);
		boolean noMenor = emX ? nx > 0 : nz > 0;
		int ao = d.comprimento();
		int tr = d.largura();
		int lx = emX ? ao : tr;
		int lz = emX ? tr : ao;
		double meia = lx / 2.0 * Math.abs(nx) + lz / 2.0 * Math.abs(nz);
		// e para fora da cidade ao longo da rodovia (a, o rumo dela): o canto de perto da cidade fica na altura do ponto
		double aoLongo = lx / 2.0 * Math.abs(ax) + lz / 2.0 * Math.abs(az);
		double cx = px + nx * (LONGE_DA_SAIDA + meia) + ax * aoLongo;
		double cz = pz + nz * (LONGE_DA_SAIDA + meia) + az * aoLongo;
		int x0 = (int) Math.round(cx - lx / 2.0);
		int z0 = (int) Math.round(cz - lz / 2.0);
		int x1 = x0 + lx - 1;
		int z1 = z0 + lz - 1;
		// o meio da espinha: a coluna de través a (MEIA_RUA + fundoMenos + MARGEM) da borda do lado −1
		int espinha = (emX ? z0 : x0) + MEIA_RUA + d.fundoMenos() + MARGEM;
		Sitio base = new Sitio(c, x0, z0, x1, z1, emX, noMenor, espinha, d, List.of(), 0, folga, recusados, 0, s);
		List<double[]> acessos = this.acessos(base, ob);
		return new Sitio(c, x0, z0, x1, z1, emX, noMenor, espinha, d, acessos, 0, folga, recusados, 0, s);
	}

	/** O ponto de rodovia da rede mais perto de (px, pz), a até 'raio', fora do círculo das cidades: {x, z, trecho, ponto}; ou null. */
	private double[] rodoviaMaisPerto(Povoado c, double px, double pz, double raio, Obstaculos ob) {
		double melhor = Double.MAX_VALUE;
		double[] achado = null;
		for (int i = 0; i < ob.rodovias().size(); i++) {
			double[] cx = ob.caixasDasRodovias().get(i);
			if (cx[0] > px + raio || cx[2] < px - raio || cx[1] > pz + raio || cx[3] < pz - raio) {
				continue;
			}
			Trecho t = ob.rodovias().get(i);
			for (int j = 0; j < t.xs().length; j++) {
				double x = t.xs()[j];
				double z = t.zs()[j];
				double dd = Math.hypot(x - px, z - pz);
				if (dd >= melhor || dd > raio || this.dentroDeCidade(x, z, c, ob, 40)) {
					continue;
				}
				melhor = dd;
				achado = new double[] {x, z, i, j};
			}
		}
		return achado;
	}

	private boolean dentroDeCidade(double x, double z, Povoado c, Obstaculos ob, double folga) {
		if (c.distancia(x, z) < c.raio() + folga) {
			return true;
		}
		for (Povoado o : ob.cidades()) {
			if (o.distancia(x, z) < o.raio() + folga) {
				return true;
			}
		}
		return false;
	}

	/** Os ACESSOS candidatos da portaria até a beira da rodovia mais perto dela ({px, pz, jx, jz, semente do trecho}), na ordem. */
	private List<double[]> acessos(Sitio s, Obstaculos ob) {
		List<double[]> saida = new ArrayList<>();
		double[] porta = s.portaria();
		double[] perto = this.rodoviaMaisPerto(s.cidade(), porta[0], porta[1], ACESSO_MAXIMO, ob);
		if (perto == null) {
			return saida;
		}
		Trecho t = ob.rodovias().get((int) perto[2]);
		int j = (int) perto[3];
		Povoados.Posicao pos = Povoados.posicao(t, porta[0], porta[1], j - 4, j + 4);
		if (pos == null) {
			return saida;
		}
		for (double dd : DESVIOS_DA_JUNCAO) {
			double e = pos.estacao() + dd;
			if (e < 0 || e > t.comprimento()) {
				continue;
			}
			double[] p = Povoados.pontoNaEstacao(t, e);
			double[] dir = Povoados.direcaoNaEstacao(t, e);
			double nx = -dir[1];
			double nz = dir[0];
			if ((porta[0] - p[0]) * nx + (porta[1] - p[1]) * nz < 0) {
				nx = -nx;
				nz = -nz;
			}
			double[] juncao = {p[0] + nx * Via.RODOVIA.borda, p[1] + nz * Via.RODOVIA.borda};
			if (this.acessoServe(s, porta, juncao, t, ob)) {
				saida.add(new double[] {porta[0], porta[1], juncao[0], juncao[1], t.semente(), e});
			}
		}
		return saida;
	}

	/**
	 * A reta da portaria até a junção serve de acesso? No máximo ACESSO_MAXIMO; depois dos 2 primeiros blocos, fora do núcleo; longe das
	 * outras rodovias, dos trilhos e das reservas, das cidades e das ruínas, fora dos aeroportos, das pistas de terra e das quedas, e sem
	 * cruzar a rodovia da junção.
	 */
	private boolean acessoServe(Sitio s, double[] a, double[] b, Trecho daJuncao, Obstaculos ob) {
		double comprimento = Math.hypot(b[0] - a[0], b[1] - a[1]);
		if (comprimento > ACESSO_MAXIMO || comprimento < 1) {
			return false;
		}
		int n = (int) Math.ceil(comprimento / 2);
		for (int i = 0; i <= n; i++) {
			double t = (double) i / n;
			double x = a[0] + (b[0] - a[0]) * t;
			double z = a[1] + (b[1] - a[1]) * t;
			if (t * comprimento > 2 && s.distanciaAoNucleo(x, z) <= 0) {
				return false;
			}
			if (this.povoados.proibido((int) Math.floor(x), (int) Math.floor(z)) || this.dentroDeCidade(x, z, s.cidade(), ob, ACESSO_LONGE_DO_POVOADO)) {
				return false;
			}
			for (Povoado r : ob.ruinas()) {
				if (r.distancia(x, z) < r.raio() + ACESSO_LONGE_DA_RUINA) {
					return false;
				}
			}
			for (Terminais.Reserva q : ob.reservas()) {
				if (q.distancia(x, z) < ACESSO_LONGE_DO_TRILHO) {
					return false;
				}
			}
			for (int[] al : ob.aeroportos()) {
				if (distancia(al[0], al[1], al[2], al[3], x, z) < 16) {
					return false;
				}
			}
			for (int[] al : ob.pistas()) {
				if (distancia(al[0], al[1], al[2], al[3], x, z) < 8) {
					return false;
				}
			}
			for (int[] al : ob.quedas()) {
				if (distancia(al[0], al[1], al[2], al[3], x, z) < 8) {
					return false;
				}
			}
		}
		double[] caixa = {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1])};
		for (int i = 0; i < ob.rodovias().size(); i++) {
			Trecho t = ob.rodovias().get(i);
			if (t != daJuncao && perto(ob.caixasDasRodovias().get(i), caixa, ACESSO_LONGE_DA_RODOVIA) && pertoDaReta(t, a, b, ACESSO_LONGE_DA_RODOVIA)) {
				return false;
			}
		}
		for (Trilho t : ob.trilhos()) {
			double folga = ACESSO_LONGE_DO_TRILHO + Math.max(t.meiaEsquerda(), t.meiaDireita());
			if (perto(caixa(t.trecho()), caixa, folga) && pertoDaReta(t.trecho(), a, b, folga)) {
				return false;
			}
		}
		for (Trecho t : ob.acessos()) {
			if (perto(caixa(t), caixa, LONGE_DO_ACESSO / 2) && pertoDaReta(t, a, b, LONGE_DO_ACESSO / 2)) {
				return false;
			}
		}
		for (int j = 0; j + 1 < daJuncao.xs().length; j++) {
			if (Math.max(daJuncao.xs()[j], daJuncao.xs()[j + 1]) < caixa[0] - 8 || Math.min(daJuncao.xs()[j], daJuncao.xs()[j + 1]) > caixa[2] + 8
					|| Math.max(daJuncao.zs()[j], daJuncao.zs()[j + 1]) < caixa[1] - 8 || Math.min(daJuncao.zs()[j], daJuncao.zs()[j + 1]) > caixa[3] + 8) {
				continue;
			}
			if (Ferrovias.corte(a[0], a[1], b[0], b[1], daJuncao.xs()[j], daJuncao.zs()[j], daJuncao.xs()[j + 1], daJuncao.zs()[j + 1]) != null) {
				return false;
			}
		}
		return true;
	}

	private static boolean perto(double[] a, double[] b, double folga) {
		return a[0] - folga <= b[2] && a[2] + folga >= b[0] && a[1] - folga <= b[3] && a[3] + folga >= b[1];
	}

	/** Algum ponto do trecho fica a menos de 'folga' do segmento de a até b? */
	public static boolean pertoDaReta(Trecho t, double[] a, double[] b, double folga) {
		double x0 = Math.min(a[0], b[0]) - folga - Povoados.PASSO;
		double x1 = Math.max(a[0], b[0]) + folga + Povoados.PASSO;
		double z0 = Math.min(a[1], b[1]) - folga - Povoados.PASSO;
		double z1 = Math.max(a[1], b[1]) + folga + Povoados.PASSO;
		for (int i = 0; i < t.xs().length; i++) {
			double x = t.xs()[i];
			double z = t.zs()[i];
			if (x < x0 || x > x1 || z < z0 || z > z1) {
				continue;
			}
			if (Roteador.distanciaAoSegmento(x, z, a[0], a[1], b[0], b[1]) < folga) {
				return true;
			}
			if (i + 1 < t.xs().length && Roteador.distanciaAoSegmento((x + t.xs()[i + 1]) / 2, (z + t.zs()[i + 1]) / 2, a[0], a[1], b[0], b[1]) < folga) {
				return true;
			}
		}
		return false;
	}

	/** Por que o candidato não serve (o índice em MOTIVOS), ou −1 se serve (menos o chão, medido depois). */
	private int motivo(Sitio s, Obstaculos ob) {
		int[] n = {s.x0(), s.z0(), s.x1(), s.z1()};
		int[] m = {s.x0() - MISTURA, s.z0() - MISTURA, s.x1() + MISTURA, s.z1() + MISTURA};
		double[][] cantos = {{m[0], m[1]}, {m[2] + 1, m[1]}, {m[0], m[3] + 1}, {m[2] + 1, m[3] + 1}, {(m[0] + m[2]) / 2.0, (m[1] + m[3]) / 2.0}};
		for (double[] p : cantos) {
			if (this.povoados.proibido((int) Math.floor(p[0]), (int) Math.floor(p[1]))) {
				return M_VULCAO;
			}
		}
		for (int x = n[0]; x <= n[2]; x += GRADE_DO_CHAO) {
			for (int z = n[1]; z <= n[3]; z += GRADE_DO_CHAO) {
				if (this.povoados.proibido(x, z)) {
					return M_VULCAO;
				}
			}
		}
		for (double[] v : ob.vulcoes()) {
			if (s.distanciaAoNucleo(v[0], v[1]) < LONGE_DO_VULCAO) {
				return M_VULCAO;
			}
		}
		Povoado c = s.cidade();
		if (s.distanciaAoNucleo(c.x() + 0.5, c.z() + 0.5) < c.raio() + FOLGAS[0] - 1) {
			return M_POVOADO;
		}
		for (Povoado o : ob.cidades()) {
			if (s.distanciaAoNucleo(o.x() + 0.5, o.z() + 0.5) < o.raio() + LONGE_DO_POVOADO) {
				return M_POVOADO;
			}
		}
		for (double[] p : cantos) {
			for (Povoado o : ob.cidades()) {
				if (c.distancia(p[0], p[1]) + VORONOI > o.distancia(p[0], p[1])) {
					return M_VORONOI;
				}
			}
		}
		double[] cx = {n[0], n[1], n[2] + 1, n[3] + 1};
		for (int i = 0; i < ob.rodovias().size(); i++) {
			if (!perto(ob.caixasDasRodovias().get(i), cx, LONGE_DA_RODOVIA)) {
				continue;
			}
			Trecho t = ob.rodovias().get(i);
			for (int j = 0; j < t.xs().length; j++) {
				if (s.distanciaAoNucleo(t.xs()[j], t.zs()[j]) < LONGE_DA_RODOVIA) {
					return M_RODOVIA;
				}
			}
		}
		for (Trilho t : ob.trilhos()) {
			double folga = LONGE_DO_TRILHO + Math.max(t.meiaEsquerda(), t.meiaDireita());
			if (!perto(caixa(t.trecho()), cx, folga)) {
				continue;
			}
			for (int j = 0; j < t.trecho().xs().length; j++) {
				if (s.distanciaAoNucleo(t.trecho().xs()[j], t.trecho().zs()[j]) < folga) {
					return M_TRILHO;
				}
			}
		}
		for (Terminais.Reserva q : ob.reservas()) {
			if (distancia(n, new int[] {q.x0(), q.z0(), q.x1(), q.z1()}) < LONGE_DA_RESERVA) {
				return M_TRILHO;
			}
		}
		for (Povoado r : ob.ruinas()) {
			if (s.distanciaAoNucleo(r.x() + 0.5, r.z() + 0.5) < r.raio() + LONGE_DA_RUINA) {
				return M_RUINA;
			}
		}
		for (int[] al : ob.aeroportos()) {
			if (distancia(n, al) < LONGE_DO_AEROPORTO) {
				return M_AEROPORTO;
			}
		}
		for (Trecho t : ob.acessos()) {
			for (int j = 0; j < t.xs().length; j++) {
				if (s.distanciaAoNucleo(t.xs()[j], t.zs()[j]) < LONGE_DO_ACESSO) {
					return M_AEROPORTO;
				}
			}
		}
		for (int[] al : ob.pistas()) {
			if (distancia(n, al) < LONGE_DA_PISTA) {
				return M_PISTA;
			}
		}
		for (int[] al : ob.quedas()) {
			if (distancia(n, al) < LONGE_DA_QUEDA) {
				return M_QUEDA;
			}
		}
		if (s.acessos().isEmpty()) {
			return M_ACESSO;
		}
		// os postos por último: a PlantaDaRodovia das rodovias perto só é pedida para o candidato que passou em todo o resto
		for (int[] al : this.postos.perto(n[0], n[1], n[2], n[3], LONGE_DO_POSTO)) {
			if (distancia(n, al) < LONGE_DO_POSTO) {
				return M_POSTO;
			}
		}
		return -1;
	}

	/**
	 * O CHÃO: mede o chão cru no núcleo, de GRADE_DO_CHAO em GRADE_DO_CHAO (os cantos e o meio primeiro, para o morro recusar cedo). H é a
	 * mediana; se a maior e a menor medida diferem mais que DESNIVEL, Integer.MIN_VALUE.
	 */
	private int medirChao(Sitio s, int[] medidas) {
		List<int[]> pontos = new ArrayList<>();
		pontos.add(new int[] {(s.x0() + s.x1()) / 2, (s.z0() + s.z1()) / 2});
		pontos.add(new int[] {s.x0(), s.z0()});
		pontos.add(new int[] {s.x1(), s.z0()});
		pontos.add(new int[] {s.x0(), s.z1()});
		pontos.add(new int[] {s.x1(), s.z1()});
		for (int x = s.x0(); x <= s.x1() + GRADE_DO_CHAO - 1; x += GRADE_DO_CHAO) {
			for (int z = s.z0(); z <= s.z1() + GRADE_DO_CHAO - 1; z += GRADE_DO_CHAO) {
				pontos.add(new int[] {Math.min(x, s.x1()), Math.min(z, s.z1())});
			}
		}
		int menor = Integer.MAX_VALUE;
		int maior = Integer.MIN_VALUE;
		List<Integer> alturas = new ArrayList<>();
		for (int[] q : pontos) {
			int y = this.chao.applyAsInt(q[0], q[1]);
			medidas[0]++;
			alturas.add(y);
			menor = Math.min(menor, y);
			maior = Math.max(maior, y);
			if (maior - menor > DESNIVEL) {
				return Integer.MIN_VALUE;
			}
		}
		Collections.sort(alturas);
		return alturas.get(alturas.size() / 2);
	}
}
