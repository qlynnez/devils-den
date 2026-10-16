package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.function.IntBinaryOperator;

import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;
import com.devilsden.ruinas.povoado.Terminais;

/**
 * ONDE FICAM AS BASES MILITARES (16/10/2026; o pedido do dono de 08/10/2026, docs/design/01: "bases militares e os veículos associados";
 * o plano em docs/design/estudos/expansao/militares.md, 1.1; os números são proposta do agente). Conta pura, no molde do sítio dos
 * distritos industriais (Industrias), de que copia a busca:
 * <ul>
 * <li>QUEM TEM: a metrópole, pelo dado da semente dela com o sal próprio (CHANCE; uma parte não acha lugar: ~15% das metrópoles com base,
 * medido no BasesTest); o PORTE: a BASE AÉREA primeiro, em TENTA_A_BASE_AEREA das sorteadas, em qualquer metrópole (⛑ 16/10/2026, a
 * ressalva do dono, "seria legal ter uma base militar das forças aéreas, onde a presença de tais veículos seria mais marcante"; antes,
 * 15% e só nas metrópoles de raio 465 ou mais, 3 de 34 bases nos mundos de teste); sem lugar para ela, a busca de novo com o porte
 * sorteado: o POSTO (60%) ou o BATALHÃO (40%);</li>
 * <li>O QUE É (o SÍTIO): um retângulo alinhado ao mundo (o NÚCLEO, aplainado em H), com a PORTARIA no meio de uma ponta, virada para a
 * cidade; o chão volta ao natural em MISTURA; o ACESSO de asfalto da portaria até a beira da rodovia mais perto;</li>
 * <li>ONDE: a raio + folga do centro, num dos 16 rumos (a partir do giro sorteado); o primeiro candidato que passa: longe dos vulcões, das
 * outras cidades (e do lado certo do Voronoi), das rodovias, dos trilhos e das reservas da ferrovia, das ruínas, dos aeroportos (o
 * alcance e o acesso), das PISTAS DE TERRA, das QUEDAS de avião, dos DISTRITOS INDUSTRIAIS e dos postos das rodovias (as caixas deles,
 * lidas por fora), com o acesso livre e o chão cru plano o bastante (DESNIVEL).</li>
 * </ul>
 * A ORDEM DE LEITURA (o nível 3): lê os povoados, a ferrovia, os sítios dos aeroportos, os das pistas de terra, das quedas, dos distritos
 * industriais e dos postos e o chão cru. Ninguém lê as bases (só as obras do chunk, os veículos, o terreno reservado, os bloqueios das
 * rodovias, a Frota pelas reservas dos bloqueios e o dev): um mundo sem base num lugar fica igual ao de antes ali. Os sorteios: a semente
 * da cidade com SAL_BASE, nos canais 1750 a 1769 (CANAIS).
 */
public final class Bases {
	// ------------------------------------------------------------------------------------------- quem tem (proposta do agente)
	/** A metrópole com base sorteada (uma parte não acha lugar: ~15% das metrópoles ficam com ela). */
	public static final double CHANCE = 0.30;
	/**
	 * O porte da base: o comprimento (ao longo do eixo da portaria) e a largura do núcleo. A base aérea, desde 16/10/2026: de 196 × 128 para
	 * 236 × 184 (a pista de ~210 blocos, a pista de taxiamento, a linha de voo, os hangares dos caças, a torre e o pátio do transporte).
	 */
	public enum Porte {
		POSTO(76, 80), BATALHAO(120, 96), BASE_AEREA(236, 184);

		public final int comprimento;
		public final int largura;

		Porte(int comprimento, int largura) {
			this.comprimento = comprimento;
			this.largura = largura;
		}
	}

	/**
	 * O peso de cada porte no sorteio (o posto, o batalhão, a base aérea). ⛑ 16/10/2026: a base aérea saiu do sorteio (o peso 0): a
	 * metrópole sorteada TENTA a base aérea primeiro (TENTA_A_BASE_AEREA) e, sem lugar para ela, o posto ou o batalhão destes pesos (antes,
	 * {50, 35, 15}: a base aérea só nas metrópoles de raio 465 ou mais, 3 de 34 bases nos mundos de teste).
	 */
	static final double[] PESOS_DO_PORTE = {60, 40, 0};
	/**
	 * A chance de a metrópole sorteada tentar a base aérea primeiro (16/10/2026, a ressalva do dono: "seria legal ter uma base militar das
	 * forças aéreas, onde a presença de tais veículos seria mais marcante"; a meta, proposta do agente: ~1/3 das bases). A base aérea, a
	 * maior, acha lugar menos vezes (medido no BasesTest); quem não acha fica com o porte sorteado.
	 */
	public static final double TENTA_A_BASE_AEREA = 0.9;

	/** O chão volta ao natural em MISTURA blocos fora do núcleo. */
	public static final int MISTURA = 16;

	// ------------------------------------------------------------------------------------------ o sítio (proposta do agente)
	/** Da borda da cidade até o meio do núcleo (mais a meia diagonal dele), na ordem da busca (a preferida primeiro). */
	static final int[] FOLGAS = {150, 230, 330, 450};
	static final double LONGE_DO_POVOADO = 140;
	static final double VORONOI = 20;
	static final double LONGE_DA_RODOVIA = 48;
	static final double LONGE_DO_TRILHO = 80;
	static final double LONGE_DA_RESERVA = 64;
	static final double LONGE_DA_RUINA = 36;
	static final double LONGE_DO_AEROPORTO = 160;
	static final double LONGE_DO_ACESSO = 64;
	static final double LONGE_DA_PISTA = 64;
	static final double LONGE_DA_QUEDA = 56;
	/** Os distritos industriais (o alcance deles: o núcleo, a mistura e os acessos candidatos) ficam a isto do núcleo. */
	static final double LONGE_DO_DISTRITO = 48;
	static final double LONGE_DO_POSTO = 32;
	static final double LONGE_DO_VULCAO = 640;

	// --------------------------------------------------------------------------------------- o acesso (proposta do agente)
	static final double ACESSO_MAXIMO = 260;
	/** O acesso é comprido o bastante para o bloqueio dele (o ponto do bloqueio, as peças e a fila). */
	static final double ACESSO_MINIMO = 56;
	static final double ACESSO_LONGE_DO_TRILHO = 30;
	static final double ACESSO_LONGE_DA_RODOVIA = 16;
	static final double ACESSO_LONGE_DO_POVOADO = 24;
	static final double ACESSO_LONGE_DA_RUINA = 12;
	static final double[] DESVIOS_DA_JUNCAO = {0, 16, -16, 32, -32, 48, -48};

	// -------------------------------------------------------------------------------------------------- o chão
	static final int DESNIVEL = 16;
	static final int GRADE_DO_CHAO = 24;
	static final int TENTATIVAS_DO_CHAO = 40;

	/** Nenhuma parte da base (o núcleo, a mistura e o acesso) fica a mais disto do centro da cidade. */
	public static final int ALCANCE = 1750;

	// ----------------------------------------------------------------------------------------- os sorteios (canais 1750 a 1769)
	public static final long SAL_BASE = 0xBA5E_0F_A11E_DL;
	public static final long C_TEM = 1750;
	public static final long C_PORTE = 1751;
	public static final long C_FOLGA = 1752;
	public static final long C_GIRO = 1753;
	/** A planta (PlantaDaBase): o estado, o arranjo, os veículos, o estrago e o bloqueio do acesso. */
	public static final long C_ESTADO = 1754;
	public static final long C_ARRANJO = 1755;
	public static final long C_VEICULOS = 1756;
	public static final long C_ESTRAGO = 1757;
	public static final long C_BLOQUEIO = 1758;
	/** A tentativa da base aérea primeiro (16/10/2026). */
	public static final long C_AEREA = 1759;
	/** Os ruídos de coluna (o dado nas coordenadas, sem sal): as manchas do chão, as rachaduras, o mato, os rasgos da cerca. */
	public static final long R_MANCHA = 1760;
	public static final long R_RACHADO = 1761;
	public static final long R_MATO = 1762;
	public static final long R_RASGO = 1763;
	/** Os pares (sal, canal); nenhum se repete com os de outra conta (BasesTest). */
	public static final long[][] CANAIS = {{SAL_BASE, C_TEM}, {SAL_BASE, C_PORTE}, {SAL_BASE, C_FOLGA}, {SAL_BASE, C_GIRO}, {SAL_BASE, C_ESTADO},
			{SAL_BASE, C_ARRANJO}, {SAL_BASE, C_VEICULOS}, {SAL_BASE, C_ESTRAGO}, {SAL_BASE, C_BLOQUEIO}, {SAL_BASE, C_AEREA}, {0, R_MANCHA}, {0, R_RACHADO}, {0, R_MATO},
			{0, R_RASGO}};

	private static final String[] MOTIVOS = {"candidatos", "vulcao", "povoado", "voronoi", "rodovia", "trilho", "ruina", "aeroporto", "pista",
			"queda", "distrito", "acesso", "chao", "chao_demais", "achadas", "sem_lugar", "posto"};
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
	private static final int M_DISTRITO = 10;
	private static final int M_ACESSO = 11;
	private static final int M_CHAO = 12;
	private static final int M_CHAO_DEMAIS = 13;
	private static final int M_ACHADA = 14;
	private static final int M_SEM_LUGAR = 15;
	private static final int M_POSTO = 16;
	private static final AtomicLongArray CONTAGEM = new AtomicLongArray(MOTIVOS.length);

	/**
	 * O SÍTIO de uma base: a cidade, o porte, o núcleo (colunas inclusivas), o eixo (a ao longo de X ou de Z), a portaria na ponta menor
	 * ou maior, o meio de través (a coluna b = 0, por onde passa a rua da portaria), os ACESSOS candidatos ({o x e o z da portaria, o x e
	 * o z da junção na beira da rodovia, a semente do trecho, a estação}), a altura H, a folga, os recusados, as medidas e a semente.
	 */
	public record Sitio(Povoado cidade, Porte porte, int x0, int z0, int x1, int z1, boolean emX, boolean portariaNoMenor, int meio,
			List<double[]> acessos, int altura, int folga, int recusados, int medidas, long semente) {
		public int comprimento() {
			return this.porte.comprimento;
		}

		/** O b da borda do lado −1 (negativo) e do lado +1 (o núcleo vai de bMenos a bMais). */
		public int bMenos() {
			return -(this.porte.largura / 2);
		}

		public int bMais() {
			return this.porte.largura - 1 - this.porte.largura / 2;
		}

		/** A coluna do mundo {x, z} do ponto local (a, b). */
		public int[] noMundo(int a, int b) {
			int ao = this.portariaNoMenor ? (this.emX ? this.x0 : this.z0) + a : (this.emX ? this.x1 : this.z1) - a;
			int tr = this.meio + b;
			return this.emX ? new int[] {ao, tr} : new int[] {tr, ao};
		}

		/** O ponto local {a, b} da coluna do mundo. */
		public int[] local(int x, int z) {
			int ao = this.emX ? x : z;
			int tr = this.emX ? z : x;
			int a = this.portariaNoMenor ? ao - (this.emX ? this.x0 : this.z0) : (this.emX ? this.x1 : this.z1) - ao;
			return new int[] {a, tr - this.meio};
		}

		public boolean noNucleo(int x, int z) {
			return x >= this.x0 && x <= this.x1 && z >= this.z0 && z <= this.z1;
		}

		public double distanciaAoNucleo(double px, double pz) {
			return Industrias.distancia(this.x0, this.z0, this.x1, this.z1, px, pz);
		}

		/** A portaria: o ponto contínuo {x, z} no meio da ponta, na borda do núcleo. */
		public double[] portaria() {
			int[] p = this.noMundo(0, 0);
			double ao = this.portariaNoMenor ? (this.emX ? p[0] : p[1]) : (this.emX ? p[0] : p[1]) + 1;
			return this.emX ? new double[] {ao, p[1] + 0.5} : new double[] {p[0] + 0.5, ao};
		}

		/** O que a base mexe {x0, z0, x1, z1}: o núcleo com a mistura e os acessos candidatos (com a folga deles). */
		public int[] alcance() {
			int[] a = {this.x0 - MISTURA, this.z0 - MISTURA, this.x1 + MISTURA, this.z1 + MISTURA};
			int f = PlantaDaBase.FOLGA_DO_ACESSO;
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
			StringBuilder t = new StringBuilder(String.format(Locale.ROOT, "%d,%d %s [%d %d %d %d] %s %s %d H%d f%d", this.cidade.x(), this.cidade.z(),
					this.porte, this.x0, this.z0, this.x1, this.z1, this.emX, this.portariaNoMenor, this.meio, this.altura, this.folga));
			for (double[] d : this.acessos) {
				t.append(' ').append(java.util.Arrays.toString(d));
			}
			return t.toString();
		}

		@Override
		public String toString() {
			return String.format(Locale.ROOT, "Base[%s da metrópole (%d, %d) r %d: o núcleo (%d, %d)-(%d, %d), H %d, %d acessos]", this.porte, this.cidade.x(),
					this.cidade.z(), this.cidade.raio(), this.x0, this.z0, this.x1, this.z1, this.altura, this.acessos.size());
		}
	}

	private record Obstaculos(List<Povoado> cidades, List<Trecho> rodovias, List<double[]> caixasDasRodovias, List<Trilho> trilhos,
			List<Terminais.Reserva> reservas, List<Povoado> ruinas, List<double[]> vulcoes, List<int[]> aeroportos, List<Trecho> acessos,
			List<int[]> pistas, List<int[]> quedas, List<int[]> distritos) {
	}

	private final Povoados povoados;
	private final Ferrovias ferrovias;
	private final Aeroportos aeroportos;
	private final Ferrovias.Vulcoes vulcoes;
	private final IntBinaryOperator chao;
	private final Industrias.Caixas pistas;
	private final Industrias.Caixas quedas;
	private final Industrias.Caixas distritos;
	private final Industrias.Caixas postos;
	private final Map<Long, Optional<Sitio>> sitios = new ConcurrentHashMap<>();
	private static final int GUARDADOS = 512;

	/**
	 * Lê os povoados, a ferrovia, os sítios dos aeroportos, as caixas das pistas de terra, das quedas de avião, dos distritos industriais
	 * e dos postos das rodovias, os centros dos vulcões e o chão cru ('chao': o y do topo do chão do gerador em (x, z)).
	 */
	public Bases(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, IntBinaryOperator chao, Industrias.Caixas pistas,
			Industrias.Caixas quedas, Industrias.Caixas distritos, Industrias.Caixas postos) {
		this.povoados = povoados;
		this.ferrovias = ferrovias;
		this.aeroportos = aeroportos;
		this.vulcoes = vulcoes;
		this.chao = chao;
		this.pistas = pistas;
		this.quedas = quedas;
		this.distritos = distritos;
		this.postos = postos;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/** A semente da base da cidade (com o sal próprio). */
	public static long semente(Povoado c) {
		return Povoados.mistura(c.semente() ^ SAL_BASE);
	}

	public double dado(long s, long k, long canal) {
		return this.povoados.dado(s, k, canal);
	}

	/** O dado da cidade sorteou a base (só a metrópole)? */
	public boolean sorteada(Povoado c) {
		return c.tipo() == Tipo.METROPOLE && this.dado(semente(c), 0, C_TEM) < CHANCE;
	}

	/** O porte sorteado da base da cidade quando ela não fica com a base aérea (o posto ou o batalhão). */
	public Porte porte(Povoado c) {
		return Porte.values()[Industrias.pesado(PESOS_DO_PORTE, this.dado(semente(c), 0, C_PORTE))];
	}

	/** A cidade tenta a base aérea primeiro (desde 16/10/2026, em qualquer metrópole)? */
	public boolean tentaABaseAerea(Povoado c) {
		return this.dado(semente(c), 0, C_AEREA) < TENTA_A_BASE_AEREA;
	}

	/** "candidatos 40, vulcao 3, ...": o que aconteceu com os candidatos até agora, neste jogo. */
	public static String motivos() {
		StringBuilder texto = new StringBuilder();
		for (int i = 0; i < MOTIVOS.length; i++) {
			texto.append(i == 0 ? "" : ", ").append(MOTIVOS[i]).append(' ').append(CONTAGEM.get(i));
		}
		return texto.toString();
	}

	// ======================================================================================================= o sítio
	/** O sítio da base da cidade (null se ela não tem: não sorteou ou não coube), guardado. */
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
			if (c.tipo() != Tipo.METROPOLE || Industrias.distancia(x0, z0, x1, z1, c.x(), c.z()) > busca) {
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
		// a base aérea primeiro (16/10/2026); sem lugar para ela, o porte sorteado (o posto ou o batalhão), a busca de novo
		Sitio achado = this.tentaABaseAerea(c) ? this.buscar(c, s, ob, Porte.BASE_AEREA) : null;
		if (achado == null) {
			achado = this.buscar(c, s, ob, this.porte(c));
		}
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
		List<int[]> distritos = new ArrayList<>(this.distritos.perto(x0, z0, x1, z1, LONGE_DO_DISTRITO));
		return new Obstaculos(cidades, rodovias, caixas, trilhos, reservas, ruinas, vulcoes, aeroportos, acessos, pistas, quedas, distritos);
	}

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

	/**
	 * A busca em ordem fixa: as folgas a partir da preferida (as maiores, depois as menores) e, em cada uma, os 16 rumos a partir do
	 * giro. Os sorteios saem todos antes; o chão só é medido no candidato que passou no resto, e no máximo em TENTATIVAS_DO_CHAO deles.
	 */
	private Sitio buscar(Povoado c, long s, Obstaculos ob, Porte porte) {
		double giro = this.dado(s, 0, C_GIRO) * 2 * Math.PI;
		int preferida = Math.min(FOLGAS.length - 1, (int) (this.dado(s, 0, C_FOLGA) * FOLGAS.length));
		int recusados = 0;
		int[] medidas = {0};
		int noChao = 0;
		for (int f : ordem(preferida, FOLGAS.length)) {
			for (int k = 0; k < 16; k++) {
				CONTAGEM.incrementAndGet(M_CANDIDATO);
				double rumo = giro + Math.PI / 8 * k;
				Sitio sitio = this.posicionar(c, s, porte, Math.cos(rumo), Math.sin(rumo), FOLGAS[f], recusados, ob);
				int motivo = this.motivo(sitio, ob);
				if (motivo < 0) {
					if (noChao >= TENTATIVAS_DO_CHAO) {
						CONTAGEM.incrementAndGet(M_CHAO_DEMAIS);
						return null;
					}
					noChao++;
					int h = this.medirChao(sitio, medidas);
					if (h != Integer.MIN_VALUE) {
						return new Sitio(c, porte, sitio.x0(), sitio.z0(), sitio.x1(), sitio.z1(), sitio.emX(), sitio.portariaNoMenor(), sitio.meio(),
								sitio.acessos(), h, sitio.folga(), recusados, medidas[0], s);
					}
					motivo = M_CHAO;
				}
				CONTAGEM.incrementAndGet(motivo);
				recusados++;
			}
		}
		return null;
	}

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
	 * O candidato no rumo (nx, nz) a raio + folga do centro (o meio do núcleo mais longe a meia extensão dele no rumo): o eixo do mundo
	 * mais perto do rumo e a portaria na ponta de perto da cidade; os acessos da portaria até a rodovia mais perto dela.
	 */
	private Sitio posicionar(Povoado c, long s, Porte porte, double nx, double nz, int folga, int recusados, Obstaculos ob) {
		boolean emX = Math.abs(nx) >= Math.abs(nz);
		boolean noMenor = emX ? nx > 0 : nz > 0;
		int lx = emX ? porte.comprimento : porte.largura;
		int lz = emX ? porte.largura : porte.comprimento;
		double meia = lx / 2.0 * Math.abs(nx) + lz / 2.0 * Math.abs(nz);
		double dist = c.raio() + folga + meia;
		double cx = c.x() + 0.5 + nx * dist;
		double cz = c.z() + 0.5 + nz * dist;
		int x0 = (int) Math.round(cx - lx / 2.0);
		int z0 = (int) Math.round(cz - lz / 2.0);
		int x1 = x0 + lx - 1;
		int z1 = z0 + lz - 1;
		int meio = (emX ? z0 : x0) + porte.largura / 2;
		Sitio base = new Sitio(c, porte, x0, z0, x1, z1, emX, noMenor, meio, List.of(), 0, folga, recusados, 0, s);
		List<double[]> acessos = this.acessos(base, ob);
		return new Sitio(c, porte, x0, z0, x1, z1, emX, noMenor, meio, acessos, 0, folga, recusados, 0, s);
	}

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

	/** Os ACESSOS candidatos da portaria até a beira da rodovia mais perto dela ({px, pz, jx, jz, semente do trecho, estação}), na ordem. */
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

	private boolean acessoServe(Sitio s, double[] a, double[] b, Trecho daJuncao, Obstaculos ob) {
		double comprimento = Math.hypot(b[0] - a[0], b[1] - a[1]);
		if (comprimento > ACESSO_MAXIMO || comprimento < ACESSO_MINIMO) {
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
				if (Industrias.distancia(al[0], al[1], al[2], al[3], x, z) < 16) {
					return false;
				}
			}
			for (List<int[]> caixas : List.of(ob.pistas(), ob.quedas(), ob.distritos())) {
				for (int[] al : caixas) {
					if (Industrias.distancia(al[0], al[1], al[2], al[3], x, z) < 8) {
						return false;
					}
				}
			}
		}
		double[] caixa = {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1])};
		for (int i = 0; i < ob.rodovias().size(); i++) {
			Trecho t = ob.rodovias().get(i);
			if (t != daJuncao && perto(ob.caixasDasRodovias().get(i), caixa, ACESSO_LONGE_DA_RODOVIA)
					&& Industrias.pertoDaReta(t, a, b, ACESSO_LONGE_DA_RODOVIA)) {
				return false;
			}
		}
		for (Trilho t : ob.trilhos()) {
			double folga = ACESSO_LONGE_DO_TRILHO + Math.max(t.meiaEsquerda(), t.meiaDireita());
			if (perto(caixa(t.trecho()), caixa, folga) && Industrias.pertoDaReta(t.trecho(), a, b, folga)) {
				return false;
			}
		}
		for (Trecho t : ob.acessos()) {
			if (perto(caixa(t), caixa, LONGE_DO_ACESSO / 2) && Industrias.pertoDaReta(t, a, b, LONGE_DO_ACESSO / 2)) {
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
			if (Industrias.distancia(n, new int[] {q.x0(), q.z0(), q.x1(), q.z1()}) < LONGE_DA_RESERVA) {
				return M_TRILHO;
			}
		}
		for (Povoado r : ob.ruinas()) {
			if (s.distanciaAoNucleo(r.x() + 0.5, r.z() + 0.5) < r.raio() + LONGE_DA_RUINA) {
				return M_RUINA;
			}
		}
		for (int[] al : ob.aeroportos()) {
			if (Industrias.distancia(n, al) < LONGE_DO_AEROPORTO) {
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
			if (Industrias.distancia(n, al) < LONGE_DA_PISTA) {
				return M_PISTA;
			}
		}
		for (int[] al : ob.quedas()) {
			if (Industrias.distancia(n, al) < LONGE_DA_QUEDA) {
				return M_QUEDA;
			}
		}
		for (int[] al : ob.distritos()) {
			if (Industrias.distancia(n, al) < LONGE_DO_DISTRITO) {
				return M_DISTRITO;
			}
		}
		if (s.acessos().isEmpty()) {
			return M_ACESSO;
		}
		for (int[] al : this.postos.perto(n[0], n[1], n[2], n[3], LONGE_DO_POSTO)) {
			if (Industrias.distancia(n, al) < LONGE_DO_POSTO) {
				return M_POSTO;
			}
		}
		return -1;
	}

	/** O CHÃO: o chão cru no núcleo, de GRADE_DO_CHAO em GRADE_DO_CHAO; H é a mediana; com mais de DESNIVEL de diferença, MIN_VALUE. */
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
