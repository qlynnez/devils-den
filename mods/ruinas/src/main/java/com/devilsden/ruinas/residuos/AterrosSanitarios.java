package com.devilsden.ruinas.residuos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.function.IntBinaryOperator;
import java.util.function.ToIntFunction;

import com.devilsden.ruinas.cidade.Predio.Frente;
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
 * ONDE FICA O ATERRO SANITÁRIO (a atualização de variação, a frente 1L, 17/10/2026; o pedido do dono de 16/10/2026: "o aterro sanitário,
 * raro, com a chance calibrada por dados reais (proporção de aterros por número de cidades)"). "Aterro" sozinho é o aterro da estrada: este
 * é sempre o aterro sanitário. O dado real (o SNIS-RS 2020: 652 aterros sanitários para 4.589 municípios, 1 para cada 7,0; 87% dos
 * municípios que dividem unidade mandam o lixo para outro) diz que o aterro é REGIONAL, e o município daqui é a metrópole (a vila de ~72
 * casas é povoado): o aterro fica só nas metrópoles (o plano da variação, §5.3 F; a crítica, ponto 9; o padrão da pergunta 7 ao dono), com
 * a chance calibrada pela medida (o AterrosSanitariosTest: a média por círculo de 5 km na faixa do presídio, de 0,26 a 0,48, e no máximo
 * 0,12 por caminhada de 10 km). Conta pura, no molde do sítio dos presídios (Presidios), de que copia a busca:
 * <ul>
 * <li>QUEM TEM: a metrópole, pelo dado com o SAL_ATERRO_SANITARIO (o canal 1920) abaixo da CHANCE; uma parte não acha lugar;</li>
 * <li>O QUE É (o SÍTIO): o NÚCLEO, um retângulo alinhado ao mundo (a portaria, a balança e a administração na faixa da frente; o maciço em
 * degraus, as lagoas secas e o alambrado: PlantaDoAterroSanitario), aplainado em H, com a FRENTE (a portaria) virada para a cidade; o chão
 * volta ao natural em MISTURA; o ACESSO de asfalto da portaria até a beira da rodovia mais perto;</li>
 * <li>ONDE: a raio + folga do centro (FOLGAS: longe dos bairros, a NBR 13896 recomenda mais de 500 m dos núcleos populacionais), num dos 16
 * rumos a partir do giro; o primeiro candidato que passa: longe dos vulcões, das outras cidades (e do lado certo do Voronoi), das rodovias,
 * dos trilhos e das reservas da ferrovia, das ruínas, dos aeroportos (o alcance e o acesso), das pistas de terra, das quedas de avião, dos
 * distritos industriais, das bases militares, dos PRESÍDIOS e dos postos das rodovias, com o acesso livre, a rampa dele suave e o chão cru
 * plano o bastante (DESNIVEL).</li>
 * </ul>
 * A ORDEM DE LEITURA (o nível 5): lê os povoados, a ferrovia, os aeroportos, as caixas das pistas de terra, das quedas, dos distritos, das
 * bases, dos presídios, dos postos e dos bloqueios militares, o chão cru e a altura da rodovia na junção. Ninguém de antes lê os aterros (só
 * as obras do chunk, a energia da frente 1E, o mod Carros, a decoração, o terreno reservado e o dev): um mundo sem aterro num lugar fica
 * igual ao de antes ali. Os sorteios (este e a PlantaDoAterroSanitario): a semente da cidade com SAL_ATERRO_SANITARIO, nos canais 1920 a
 * 1934 (o sítio, CANAIS) e 1935 a 1959 (o desenho e os ruídos, PlantaDoAterroSanitario.CANAIS), reservados no plano da variação §9.4.
 * Todos os números são proposta do agente.
 */
public final class AterrosSanitarios {
	/** O sal das contas do aterro sanitário (plano §9.4): os canais 1920 a 1934 o sítio, 1935 a 1959 o desenho e os ruídos. */
	public static final long SAL_ATERRO_SANITARIO = 0xA7E2_205A_417A_1920L;
	/**
	 * A chance de uma metrópole sortear o aterro (proposta do agente, calibrada pela medida: o AterrosSanitariosTest). Partida do plano: ~40%
	 * das metrópoles COM aterro; uma parte das sorteadas não acha lugar.
	 */
	public static final double CHANCE = 0.62;

	// ------------------------------------------------------------------------------------- o tamanho (proposta do agente)
	/** O núcleo: a frente (a largura, ao longo da portaria) de LARGURA[0] a [1] e o fundo de FUNDO[0] a [1], de 4 em 4 (o ERE §3.2). */
	static final int[] LARGURA = {180, 260};
	static final int[] FUNDO = {140, 200};
	/** O chão volta ao natural em MISTURA blocos fora do núcleo. */
	public static final int MISTURA = 16;

	// ------------------------------------------------------------------------------------------ o sítio (proposta do agente)
	/** Da borda da cidade até o alambrado, na ordem da busca (a preferida primeiro): longe dos bairros (o ERE §3.3). */
	static final int[] FOLGAS = {300, 420, 560, 720};
	static final double LONGE_DO_POVOADO = 250;
	static final double VORONOI = 20;
	static final double LONGE_DA_RODOVIA = 40;
	static final double LONGE_DO_TRILHO = 80;
	static final double LONGE_DA_RESERVA = 64;
	static final double LONGE_DA_RUINA = 30;
	static final double LONGE_DO_AEROPORTO = 150;
	static final double LONGE_DO_ACESSO = 48;
	static final double LONGE_DA_PISTA = 60;
	static final double LONGE_DA_QUEDA = 48;
	static final double LONGE_DO_DISTRITO = 64;
	static final double LONGE_DA_BASE = 64;
	static final double LONGE_DO_PRESIDIO = 64;
	static final double LONGE_DO_POSTO = 32;
	static final double LONGE_DO_VULCAO = 640;

	// --------------------------------------------------------------------------------------- o acesso (proposta do agente)
	static final double ACESSO_MAXIMO = 400;
	static final double ACESSO_MINIMO = 16;
	static final double ACESSO_LONGE_DO_TRILHO = 30;
	static final double ACESSO_LONGE_DA_RODOVIA = 16;
	static final double ACESSO_LONGE_DO_POVOADO = 32;
	static final double ACESSO_LONGE_DA_RUINA = 12;
	static final double ACESSO_LONGE_DO_BLOQUEIO = 16;
	static final double ACESSO_LONGE_DO_POSTO = 11;
	static final double[] DESVIOS_DA_JUNCAO = {0, 16, -16, 32, -32, 48, -48};
	/** O trecho reto da portaria para fora (de frente para a cidade) antes da curva para a rodovia; 0 é a reta direta. */
	static final int[] SAIDAS = {0, 14, 28};
	static final int RODOVIAS_POR_SAIDA = 3;
	/** A rampa do acesso: no máximo 1 bloco de subida a cada RAMPA de comprimento, e RAMPA_MAXIMA no todo. */
	static final double RAMPA = 4;
	static final double RAMPA_MAXIMA = 16;
	/** A altura da junção que diz "este acesso não serve" (AterrosSanitariosDoMundo.alturaDaJuncao). */
	public static final int SEM_JUNCAO = Integer.MIN_VALUE;
	static final double SAIDA_DO_LOTE = 0.5;
	static final double LONGE_DO_LOTE = PlantaDoAterroSanitario.MEIO_ACESSO + PlantaDoAterroSanitario.TALUDE_DO_ACESSO;

	// -------------------------------------------------------------------------------------------------- o chão
	/** O chão cru no núcleo com até DESNIVEL de diferença, medido na grade de GRADE_DO_CHAO (o ERE §3.3: o aterro de encosta é variação). */
	static final int DESNIVEL = 24;
	static final int GRADE_DO_CHAO = 24;
	static final int TENTATIVAS_DO_CHAO = 40;

	/**
	 * Nenhuma parte do aterro (o núcleo, a mistura e o acesso) fica a mais disto da BORDA da cidade (o círculo): a folga maior, o maior lote
	 * no rumo, a mistura e o acesso maior cabem.
	 */
	public static final int ALCANCE = 1400;

	// ----------------------------------------------------------------------------------------- os sorteios (canais 1920 a 1934)
	public static final long C_TEM = 1920;
	public static final long C_FOLGA = 1921;
	public static final long C_GIRO = 1922;
	public static final long C_LARGURA = 1923;
	public static final long C_FUNDO = 1924;
	public static final long C_NIVEIS = 1925;
	public static final long C_ESTADO = 1926;
	/** Os pares (sal, canal) do sítio; nenhum se repete com os de outra conta (AterrosSanitariosTest). */
	public static final long[][] CANAIS = {{SAL_ATERRO_SANITARIO, C_TEM}, {SAL_ATERRO_SANITARIO, C_FOLGA}, {SAL_ATERRO_SANITARIO, C_GIRO},
			{SAL_ATERRO_SANITARIO, C_LARGURA}, {SAL_ATERRO_SANITARIO, C_FUNDO}, {SAL_ATERRO_SANITARIO, C_NIVEIS}, {SAL_ATERRO_SANITARIO, C_ESTADO}};

	private static final String[] MOTIVOS = {"candidatos", "vulcao", "povoado", "voronoi", "rodovia", "trilho", "ruina", "aeroporto", "pista",
			"queda", "distrito", "base", "presidio", "posto", "acesso", "rampa", "chao", "chao_demais", "achados", "sem_lugar"};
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
	private static final int M_BASE = 11;
	private static final int M_PRESIDIO = 12;
	private static final int M_POSTO = 13;
	private static final int M_ACESSO = 14;
	private static final int M_RAMPA = 15;
	private static final int M_CHAO = 16;
	private static final int M_CHAO_DEMAIS = 17;
	private static final int M_ACHADO = 18;
	private static final int M_SEM_LUGAR = 19;
	private static final AtomicLongArray CONTAGEM = new AtomicLongArray(MOTIVOS.length);

	/**
	 * O SÍTIO de um aterro: a cidade, o núcleo (colunas inclusivas), a FRENTE (o lado da portaria, virado para a cidade), a largura (ao
	 * longo da frente) e o fundo, os níveis do maciço, o estado, os ACESSOS candidatos ({o x e o z da portaria, o x e o z da curva, o x e o
	 * z da junção na beira da rodovia, a semente do trecho, a estação, a altura da junção}), a altura H, a folga, os recusados, as medidas do
	 * chão e a semente.
	 */
	public record Sitio(Povoado cidade, int x0, int z0, int x1, int z1, Frente frente, int largura, int fundo, int niveis, double estado,
			List<double[]> acessos, int altura, int folga, int recusados, int medidas, long semente) {
		public boolean noNucleo(int x, int z) {
			return x >= this.x0 && x <= this.x1 && z >= this.z0 && z <= this.z1;
		}

		public double distanciaAoNucleo(double px, double pz) {
			return Industrias.distancia(this.x0, this.z0, this.x1, this.z1, px, pz);
		}

		/** A portaria: o ponto contínuo {x, z} no meio da frente, na borda do núcleo. */
		public double[] portaria() {
			return PlantaDoAterroSanitario.mundo(this.frente, this.x0, this.z0, this.largura, this.fundo, this.largura / 2.0, 0);
		}

		/** O que o aterro mexe {x0, z0, x1, z1}: o núcleo com a mistura e os acessos candidatos (com a folga deles). */
		public int[] alcance() {
			int[] a = {this.x0 - MISTURA, this.z0 - MISTURA, this.x1 + MISTURA, this.z1 + MISTURA};
			for (double[] t : this.acessos) {
				PlantaDoAterroSanitario.somarAoAlcance(a, t);
			}
			return a;
		}

		/** A assinatura (o que a ordem dos pedidos não pode mudar). */
		public String assinatura() {
			StringBuilder t = new StringBuilder(String.format(Locale.ROOT, "%d,%d [%d %d %d %d] %s %dx%d n%d e%.4f H%d f%d", this.cidade.x(), this.cidade.z(),
					this.x0, this.z0, this.x1, this.z1, this.frente, this.largura, this.fundo, this.niveis, this.estado, this.altura, this.folga));
			for (double[] d : this.acessos) {
				t.append(' ').append(java.util.Arrays.toString(d));
			}
			return t.toString();
		}

		@Override
		public String toString() {
			return String.format(Locale.ROOT,
					"AterroSanitario[da metrópole (%d, %d) r %d: o núcleo (%d, %d)-(%d, %d) de %d x %d, a portaria para o %s, %d níveis, H %d, %d acessos]",
					this.cidade.x(), this.cidade.z(), this.cidade.raio(), this.x0, this.z0, this.x1, this.z1, this.largura, this.fundo, this.frente,
					this.niveis, this.altura, this.acessos.size());
		}
	}

	private record Obstaculos(List<Povoado> cidades, List<Trecho> rodovias, List<double[]> caixasDasRodovias, List<Trilho> trilhos,
			List<Terminais.Reserva> reservas, List<Povoado> ruinas, List<double[]> vulcoes, List<int[]> aeroportos, List<Trecho> acessos,
			List<int[]> pistas, List<int[]> quedas, List<int[]> distritos, List<int[]> bases, List<int[]> presidios) {
	}

	private final Povoados povoados;
	private final Ferrovias ferrovias;
	private final Aeroportos aeroportos;
	private final Ferrovias.Vulcoes vulcoes;
	private final IntBinaryOperator chao;
	private final ToIntFunction<double[]> alturaDaJuncao;
	private final Industrias.Caixas pistas;
	private final Industrias.Caixas quedas;
	private final Industrias.Caixas distritos;
	private final Industrias.Caixas bases;
	private final Industrias.Caixas presidios;
	private final Industrias.Caixas postos;
	private final Industrias.Caixas bloqueios;
	private final Map<Long, Optional<Sitio>> sitios = new ConcurrentHashMap<>();
	private static final int GUARDADOS = 512;

	/**
	 * Lê os povoados, a ferrovia, os sítios dos aeroportos, os centros dos vulcões, o chão cru ('chao': o y do topo do chão do gerador em
	 * (x, z)), a altura do asfalto na junção do acesso ('alturaDaJuncao', do acesso candidato: {px, pz, kx, kz, jx, jz, semente do trecho,
	 * estação}) e as caixas das pistas de terra, das quedas de avião, dos distritos industriais, das bases militares, dos presídios, dos
	 * postos das rodovias e dos bloqueios militares.
	 */
	public AterrosSanitarios(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, IntBinaryOperator chao,
			ToIntFunction<double[]> alturaDaJuncao, Industrias.Caixas pistas, Industrias.Caixas quedas, Industrias.Caixas distritos, Industrias.Caixas bases,
			Industrias.Caixas presidios, Industrias.Caixas postos, Industrias.Caixas bloqueios) {
		this.povoados = povoados;
		this.ferrovias = ferrovias;
		this.aeroportos = aeroportos;
		this.vulcoes = vulcoes;
		this.chao = chao;
		this.alturaDaJuncao = alturaDaJuncao;
		this.pistas = pistas;
		this.quedas = quedas;
		this.distritos = distritos;
		this.bases = bases;
		this.presidios = presidios;
		this.postos = postos;
		this.bloqueios = bloqueios;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/** A semente do aterro da cidade (com o sal próprio). */
	public static long semente(Povoado c) {
		return Povoados.mistura(c.semente() ^ SAL_ATERRO_SANITARIO);
	}

	public double dado(long s, long k, long canal) {
		return this.povoados.dado(s, k, canal);
	}

	/** O dado da metrópole sorteou o aterro? */
	public static boolean sorteada(Povoados povoados, Povoado c) {
		return c.tipo() == Tipo.METROPOLE && povoados.dado(semente(c), C_TEM, 0) < CHANCE;
	}

	public boolean sorteada(Povoado c) {
		return sorteada(this.povoados, c);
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
	/** O sítio do aterro da cidade (null se ela não tem: não sorteou ou não coube), guardado. */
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
			if (c.tipo() != Tipo.METROPOLE || Industrias.distancia(x0, z0, x1, z1, c.x(), c.z()) > busca + c.raio()) {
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
		CONTAGEM.incrementAndGet(achado == null ? M_SEM_LUGAR : M_ACHADO);
		return achado;
	}

	private Obstaculos obstaculos(Povoado c) {
		int r = c.raio() + ALCANCE + (int) LONGE_DA_RODOVIA + 64;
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
		int cx0 = c.x() - c.raio() - ALCANCE;
		int cz0 = c.z() - c.raio() - ALCANCE;
		int cx1 = c.x() + c.raio() + ALCANCE;
		int cz1 = c.z() + c.raio() + ALCANCE;
		List<int[]> pistas = new ArrayList<>(this.pistas.perto(cx0, cz0, cx1, cz1, LONGE_DA_PISTA));
		List<int[]> quedas = new ArrayList<>(this.quedas.perto(cx0, cz0, cx1, cz1, LONGE_DA_QUEDA));
		List<int[]> distritos = new ArrayList<>(this.distritos.perto(cx0, cz0, cx1, cz1, LONGE_DO_DISTRITO));
		List<int[]> bases = new ArrayList<>(this.bases.perto(cx0, cz0, cx1, cz1, LONGE_DA_BASE));
		List<int[]> presidios = new ArrayList<>(this.presidios.perto(cx0, cz0, cx1, cz1, LONGE_DO_PRESIDIO));
		return new Obstaculos(cidades, rodovias, caixas, trilhos, reservas, ruinas, vulcoes, aeroportos, acessos, pistas, quedas, distritos, bases,
				presidios);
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
	 * A busca em ordem fixa: as folgas a partir da preferida (as maiores, depois as menores) e, em cada uma, os 16 rumos a partir do giro.
	 * Os sorteios saem todos antes; o chão só é medido no candidato que passou no resto, e no máximo em TENTATIVAS_DO_CHAO deles.
	 */
	private Sitio buscar(Povoado c, long s, Obstaculos ob) {
		double giro = this.dado(s, 0, C_GIRO) * 2 * Math.PI;
		int preferida = Math.min(FOLGAS.length - 1, (int) (this.dado(s, 0, C_FOLGA) * FOLGAS.length));
		int largura = LARGURA[0] + 4 * (int) (this.dado(s, 0, C_LARGURA) * ((LARGURA[1] - LARGURA[0]) / 4 + 1));
		int fundo = FUNDO[0] + 4 * (int) (this.dado(s, 0, C_FUNDO) * ((FUNDO[1] - FUNDO[0]) / 4 + 1));
		int niveis = this.dado(s, 0, C_NIVEIS) < 0.4 ? 3 : 2;
		double estado = 0.3 + 0.6 * this.dado(s, 0, C_ESTADO);
		int recusados = 0;
		int[] medidas = {0};
		int noChao = 0;
		for (int f : ordem(preferida, FOLGAS.length)) {
			for (int k = 0; k < 16; k++) {
				CONTAGEM.incrementAndGet(M_CANDIDATO);
				double rumo = giro + Math.PI / 8 * k;
				Sitio sitio = this.posicionar(c, s, largura, fundo, niveis, estado, Math.cos(rumo), Math.sin(rumo), FOLGAS[f], recusados, ob);
				int motivo = this.motivo(sitio, ob);
				if (motivo < 0) {
					if (noChao >= TENTATIVAS_DO_CHAO) {
						CONTAGEM.incrementAndGet(M_CHAO_DEMAIS);
						return null;
					}
					noChao++;
					int h = this.medirChao(sitio, medidas);
					if (h != Integer.MIN_VALUE) {
						List<double[]> suaves = this.suaves(sitio.acessos(), h);
						if (!suaves.isEmpty()) {
							return new Sitio(c, sitio.x0(), sitio.z0(), sitio.x1(), sitio.z1(), sitio.frente(), largura, fundo, niveis, estado, suaves, h,
									sitio.folga(), recusados, medidas[0], s);
						}
						motivo = M_RAMPA;
					} else {
						motivo = M_CHAO;
					}
				}
				CONTAGEM.incrementAndGet(motivo);
				recusados++;
			}
		}
		return null;
	}

	private List<double[]> suaves(List<double[]> acessos, int h) {
		List<double[]> saida = new ArrayList<>();
		for (double[] a : acessos) {
			int yj = this.alturaDaJuncao.applyAsInt(a);
			if (yj == SEM_JUNCAO) {
				continue;
			}
			int chao = this.chao.applyAsInt((int) Math.floor(a[4]), (int) Math.floor(a[5]));
			if (Math.abs(yj - h) <= Math.min(RAMPA_MAXIMA, PlantaDoAterroSanitario.comprimento(a) / RAMPA) && Math.abs(yj - chao) <= 4) {
				saida.add(new double[] {a[0], a[1], a[2], a[3], a[4], a[5], a[6], a[7], yj});
			}
		}
		return saida;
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

	/** A frente para o rumo (nx, nz) da cidade até o aterro: a portaria virada para a cidade. */
	static Frente frente(double nx, double nz) {
		if (Math.abs(nx) >= Math.abs(nz)) {
			return nx > 0 ? Frente.OESTE : Frente.LESTE;
		}
		return nz > 0 ? Frente.NORTE : Frente.SUL;
	}

	private Sitio posicionar(Povoado c, long s, int largura, int fundo, int niveis, double estado, double nx, double nz, int folga, int recusados,
			Obstaculos ob) {
		Frente frente = frente(nx, nz);
		boolean deLado = frente == Frente.LESTE || frente == Frente.OESTE;
		int lx = deLado ? fundo : largura;
		int lz = deLado ? largura : fundo;
		double meia = lx / 2.0 * Math.abs(nx) + lz / 2.0 * Math.abs(nz);
		double dist = c.raio() + folga + meia;
		double cx = c.x() + 0.5 + nx * dist;
		double cz = c.z() + 0.5 + nz * dist;
		int x0 = (int) Math.round(cx - lx / 2.0);
		int z0 = (int) Math.round(cz - lz / 2.0);
		int x1 = x0 + lx - 1;
		int z1 = z0 + lz - 1;
		Sitio base = new Sitio(c, x0, z0, x1, z1, frente, largura, fundo, niveis, estado, List.of(), 0, folga, recusados, 0, s);
		return new Sitio(c, x0, z0, x1, z1, frente, largura, fundo, niveis, estado, this.acessos(base, ob), 0, folga, recusados, 0, s);
	}

	private List<double[]> rodoviasPerto(Povoado c, double px, double pz, double raio, Obstaculos ob) {
		List<double[]> achadas = new ArrayList<>();
		double doCentro = c.distancia(px, pz) - 8;
		List<double[]> porRodovia = new ArrayList<>();
		for (int i = 0; i < ob.rodovias().size(); i++) {
			double[] cx = ob.caixasDasRodovias().get(i);
			if (cx[0] > px + raio || cx[2] < px - raio || cx[1] > pz + raio || cx[3] < pz - raio) {
				continue;
			}
			Trecho t = ob.rodovias().get(i);
			double[] melhor = null;
			double[] porFora = null;
			for (int j = 0; j < t.xs().length; j++) {
				double x = t.xs()[j];
				double z = t.zs()[j];
				double dd = Math.hypot(x - px, z - pz);
				if (dd > raio || this.dentroDeCidade(x, z, c, ob, 40)) {
					continue;
				}
				if (melhor == null || dd < melhor[4]) {
					melhor = new double[] {x, z, i, j, dd};
				}
				if (c.distancia(x, z) >= doCentro && (porFora == null || dd < porFora[4])) {
					porFora = new double[] {x, z, i, j, dd};
				}
			}
			if (melhor != null) {
				porRodovia.add(melhor);
				if (porFora != null && porFora[3] != melhor[3]) {
					achadas.add(porFora);
				}
			}
		}
		porRodovia.sort((a, b) -> Double.compare(a[4], b[4]));
		List<Double> rodovias = new ArrayList<>();
		for (double[] m : porRodovia) {
			if (rodovias.size() < RODOVIAS_POR_SAIDA) {
				rodovias.add(m[2]);
			}
		}
		achadas.removeIf(a -> !rodovias.contains(a[2]));
		achadas.addAll(porRodovia.subList(0, rodovias.size()));
		achadas.sort((a, b) -> Double.compare(a[4], b[4]));
		return achadas;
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

	/**
	 * Os ACESSOS candidatos ({px, pz, kx, kz, jx, jz, semente do trecho, estação}: a portaria, a CURVA e a junção na beira da rodovia), na
	 * ordem: para cada SAIDA, as rodovias mais perto da curva e, em cada uma, os desvios da junção (o jeito do presídio).
	 */
	private List<double[]> acessos(Sitio s, Obstaculos ob) {
		List<double[]> saida = new ArrayList<>();
		double[] porta = s.portaria();
		double[] fora = PlantaDoAterroSanitario.direcao(s.frente(), 0, -1);
		for (int k : SAIDAS) {
			double[] curva = {porta[0] + fora[0] * k, porta[1] + fora[1] * k};
			if (k > 0 && !this.trechoServe(s, porta, curva, null, true, ob)) {
				continue;
			}
			for (double[] perto : this.rodoviasPerto(s.cidade(), curva[0], curva[1], ACESSO_MAXIMO - k, ob)) {
				Trecho t = ob.rodovias().get((int) perto[2]);
				int j = (int) perto[3];
				Povoados.Posicao pos = Povoados.posicao(t, curva[0], curva[1], j - 4, j + 4);
				if (pos == null) {
					continue;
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
					if ((curva[0] - p[0]) * nx + (curva[1] - p[1]) * nz < 0) {
						nx = -nx;
						nz = -nz;
					}
					double[] juncao = {p[0] + nx * Via.RODOVIA.borda, p[1] + nz * Via.RODOVIA.borda};
					double comprimento = k + Math.hypot(juncao[0] - curva[0], juncao[1] - curva[1]);
					if (comprimento > ACESSO_MAXIMO || comprimento < ACESSO_MINIMO || Math.hypot(juncao[0] - curva[0], juncao[1] - curva[1]) < 4) {
						continue;
					}
					if (this.trechoServe(s, curva, juncao, t, k == 0, ob)) {
						saida.add(new double[] {porta[0], porta[1], curva[0], curva[1], juncao[0], juncao[1], t.semente(), e});
					}
				}
			}
		}
		return saida;
	}

	private boolean trechoServe(Sitio s, double[] a, double[] b, Trecho daJuncao, boolean daPortaria, Obstaculos ob) {
		double comprimento = Math.hypot(b[0] - a[0], b[1] - a[1]);
		int n = Math.max(1, (int) Math.ceil(comprimento / 2));
		for (int i = 0; i <= n; i++) {
			double t = (double) i / n;
			double x = a[0] + (b[0] - a[0]) * t;
			double z = a[1] + (b[1] - a[1]) * t;
			double andado = t * comprimento;
			if (!daPortaria || andado > 2) {
				double longe = s.distanciaAoNucleo(x, z);
				double minimo = daPortaria ? Math.min(SAIDA_DO_LOTE * (andado - 2), LONGE_DO_LOTE) : LONGE_DO_LOTE;
				if (longe <= 0 || longe < minimo) {
					return false;
				}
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
			for (List<int[]> caixas : List.of(ob.pistas(), ob.quedas(), ob.distritos(), ob.bases(), ob.presidios())) {
				for (int[] al : caixas) {
					if (Industrias.distancia(al[0], al[1], al[2], al[3], x, z) < PlantaDoAterroSanitario.FOLGA_DO_ACESSO) {
						return false;
					}
				}
			}
		}
		double[] caixa = {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1])};
		int[] perto = {(int) Math.floor(caixa[0]), (int) Math.floor(caixa[1]), (int) Math.ceil(caixa[2]), (int) Math.ceil(caixa[3])};
		List<int[]> bloqueios = this.bloqueios.perto(perto[0], perto[1], perto[2], perto[3], ACESSO_LONGE_DO_BLOQUEIO);
		List<int[]> postos = this.postos.perto(perto[0], perto[1], perto[2], perto[3], ACESSO_LONGE_DO_POSTO);
		if (!bloqueios.isEmpty() || !postos.isEmpty()) {
			for (int i = 0; i <= n; i++) {
				double t = (double) i / n;
				double x = a[0] + (b[0] - a[0]) * t;
				double z = a[1] + (b[1] - a[1]) * t;
				for (int[] al : bloqueios) {
					if (Industrias.distancia(al[0], al[1], al[2], al[3], x, z) < ACESSO_LONGE_DO_BLOQUEIO) {
						return false;
					}
				}
				for (int[] al : postos) {
					if (Industrias.distancia(al[0], al[1], al[2], al[3], x, z) < ACESSO_LONGE_DO_POSTO) {
						return false;
					}
				}
			}
		}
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
		for (int j = 0; daJuncao != null && j + 1 < daJuncao.xs().length; j++) {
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

	/** Por que o candidato não serve (o índice em MOTIVOS), ou −1 se serve (menos o chão e a rampa, medidos depois). */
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
		for (int[] al : ob.bases()) {
			if (Industrias.distancia(n, al) < LONGE_DA_BASE) {
				return M_BASE;
			}
		}
		for (int[] al : ob.presidios()) {
			if (Industrias.distancia(n, al) < LONGE_DO_PRESIDIO) {
				return M_PRESIDIO;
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
