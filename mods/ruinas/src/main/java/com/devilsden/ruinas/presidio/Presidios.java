package com.devilsden.ruinas.presidio;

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
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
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
 * ONDE FICA O PRESÍDIO (16/10/2026; a ressalva do dono depois da corrida, docs/design/01: "bem como uma base militar, seria interessante que
 * o presídio ficasse periférico à cidade, porque obviamente na vida real jamais seria construído um presídio no meio de prédios
 * comerciais"). Desde o M4A3 (16/10/2026) o presídio ocupava um quarteirão do anel de fora da metrópole; agora ele fica FORA do tecido
 * urbano, na franja da cidade, com o terreno aberto em volta e um acesso asfaltado próprio até a rodovia. Conta pura, no molde do sítio das
 * bases militares (Bases), de que copia a busca:
 * <ul>
 * <li>QUEM TEM: a metrópole, pelo MESMO dado do M4A3 (o sal SAL_PRESIDIO, o canal 1700, a CHANCE de 50%): as mesmas metrópoles de antes
 * sorteiam; uma parte não acha lugar;</li>
 * <li>O QUE É (o SÍTIO): o NÚCLEO, um retângulo alinhado ao mundo (o lote do prédio PRESIDIO: a cerca de fora, a faixa de segurança, a
 * esplanada da frente e o presídio murado de sempre, PrediosDoPresidio), aplainado em H, com a FRENTE (a portaria de fora) virada para a
 * cidade; o chão volta ao natural em MISTURA; o ACESSO de asfalto da portaria de fora até a beira da rodovia mais perto;</li>
 * <li>ONDE: a raio + folga do centro (as folgas pequenas: a franja da cidade ou logo além), num dos 16 rumos a partir do giro; o primeiro
 * candidato que passa: longe dos vulcões, das outras cidades (e do lado certo do Voronoi), das rodovias, dos trilhos e das reservas da
 * ferrovia, das ruínas, dos aeroportos (o alcance e o acesso), das pistas de terra, das quedas de avião, dos distritos industriais, das
 * BASES MILITARES e dos postos das rodovias, com o acesso livre (a junção longe dos BLOQUEIOS MILITARES das entradas: o núcleo já fica a
 * LONGE_DA_RODOVIA de qualquer rodovia), a rampa dele suave e o chão cru plano o bastante (DESNIVEL).</li>
 * </ul>
 * A ORDEM DE LEITURA (o nível 4): lê os povoados, a ferrovia, os aeroportos, as caixas das pistas de terra, das quedas, dos distritos
 * industriais, das bases militares (o alcance), dos postos e dos bloqueios militares, o chão cru e a altura da rodovia na junção. Ninguém
 * lê os presídios (só as obras do chunk, a Construcao e o mod Carros pelo Rodovias.plantasPerto, o terreno reservado e o dev): um mundo sem
 * presídio num lugar fica igual ao de antes ali. Os sorteios: a semente da cidade com SAL_PRESIDIO, nos canais 1700 a 1709 (CANAIS). Todos
 * os números são proposta do agente.
 */
public final class Presidios {
	// ------------------------------------------------------------------------------------------- quem tem (o mesmo dado do M4A3)
	/** O sal do dado do presídio (M4A3, 15/10/2026): o mesmo de antes, para as mesmas metrópoles sortearem. */
	public static final long SAL_PRESIDIO = 0x0E7A_9E51_D10A_1700L;
	/** A chance de uma metrópole sortear o presídio (proposta do agente, a mesma do M4A3). */
	public static final double CHANCE = 0.5;

	// ------------------------------------------------------------------------------------- o tamanho (proposta do agente)
	/** O presídio murado (o miolo, PrediosDoPresidio.miolo): a fachada de LARGURA_DO_MIOLO[0] a [1], de 2 em 2; o fundo, idem. */
	static final int[] LARGURA_DO_MIOLO = {34, 50};
	static final int[] FUNDO_DO_MIOLO = {38, 52};
	/** O chão volta ao natural em MISTURA blocos fora do núcleo. */
	public static final int MISTURA = 12;

	// ------------------------------------------------------------------------------------------ o sítio (proposta do agente)
	/** Da borda da cidade até a cerca de fora, na ordem da busca (a preferida primeiro): a franja da cidade, ou logo além. */
	static final int[] FOLGAS = {40, 64, 96, 140};
	static final double LONGE_DO_POVOADO = 100;
	static final double VORONOI = 20;
	static final double LONGE_DA_RODOVIA = 40;
	static final double LONGE_DO_TRILHO = 64;
	static final double LONGE_DA_RESERVA = 48;
	static final double LONGE_DA_RUINA = 36;
	static final double LONGE_DO_AEROPORTO = 96;
	static final double LONGE_DO_ACESSO = 48;
	static final double LONGE_DA_PISTA = 48;
	static final double LONGE_DA_QUEDA = 48;
	static final double LONGE_DO_DISTRITO = 48;
	static final double LONGE_DA_BASE = 48;
	static final double LONGE_DO_POSTO = 32;
	static final double LONGE_DO_VULCAO = 640;

	// --------------------------------------------------------------------------------------- o acesso (proposta do agente)
	static final double ACESSO_MAXIMO = 300;
	static final double ACESSO_MINIMO = 16;
	static final double ACESSO_LONGE_DO_TRILHO = 30;
	static final double ACESSO_LONGE_DA_RODOVIA = 16;
	/** O acesso fica a isto do círculo das cidades: o talude dele não entra no chão aplainado (PlantaDaMetropole.FORA_DO_CHAO). */
	static final double ACESSO_LONGE_DO_POVOADO = 32;
	static final double ACESSO_LONGE_DA_RUINA = 12;
	static final double ACESSO_LONGE_DO_BLOQUEIO = 16;
	/** O acesso (o asfalto e o talude) não passa nos postos da beira da rodovia. */
	static final double ACESSO_LONGE_DO_POSTO = 11;
	static final double[] DESVIOS_DA_JUNCAO = {0, 16, -16, 32, -32, 48, -48};
	/** O trecho reto da portaria para fora (de frente para a cidade) antes da curva para a rodovia; 0 é a reta direta. */
	static final int[] SAIDAS = {0, 14, 28};
	/** Quantas rodovias (as mais perto da curva) cada saída tenta. */
	static final int RODOVIAS_POR_SAIDA = 3;
	/** A rampa do acesso: no máximo 1 bloco de subida a cada RAMPA de comprimento (a rodovia sobe até 1 em 3), e RAMPA_MAXIMA no todo. */
	static final double RAMPA = 4;
	static final double RAMPA_MAXIMA = 14;
	/** A altura da junção que diz "este acesso não serve" (o trecho não achado, a rodovia destruída ali: PresidiosDoMundo.alturaDaJuncao). */
	public static final int SEM_JUNCAO = Integer.MIN_VALUE;
	/**
	 * O acesso se afasta do lote (a revisão, 16/10/2026: o acesso direto da portaria saía quase rente à cerca da frente, o asfalto colado nela
	 * por até 30 blocos, subindo ou descendo ao lado do lote em H): da portaria, no mínimo SAIDA_DO_LOTE de afastamento por bloco andado
	 * (uns 30°), até LONGE_DO_LOTE (o asfalto e o talude inteiros fora do lote); o resto do acesso, sempre a LONGE_DO_LOTE.
	 */
	static final double SAIDA_DO_LOTE = 0.5;
	static final double LONGE_DO_LOTE = PlantaDoPresidio.MEIO_ACESSO + PlantaDoPresidio.TALUDE_DO_ACESSO;

	// -------------------------------------------------------------------------------------------------- o chão
	static final int DESNIVEL = 16;
	static final int GRADE_DO_CHAO = 16;
	static final int TENTATIVAS_DO_CHAO = 40;

	/**
	 * Nenhuma parte do presídio (o núcleo, a mistura e o acesso) fica a mais disto da BORDA da cidade (o círculo): a folga maior, a
	 * diagonal do maior lote, o acesso maior e o talude dele cabem.
	 */
	public static final int ALCANCE = 640;

	// ----------------------------------------------------------------------------------------- os sorteios (canais 1700 a 1709)
	public static final long C_TEM = 1700;
	public static final long C_FOLGA = 1701;
	public static final long C_ANDARES = 1702;
	public static final long C_GIRO = 1703;
	public static final long C_LARGURA = 1704;
	public static final long C_FUNDO = 1705;
	public static final long C_ESTADO = 1706;
	/** Os ruídos de coluna do chão (o dado nas coordenadas, sem sal): as manchas, as rachaduras do asfalto, o mato. */
	public static final long R_MANCHA = 1707;
	public static final long R_RACHADO = 1708;
	public static final long R_MATO = 1709;
	/** Os pares (sal, canal); nenhum se repete com os de outra conta (PresidiosTest). O "tem" é o dado(semente, 1700, 0) de antes. */
	public static final long[][] CANAIS = {{SAL_PRESIDIO, C_FOLGA}, {SAL_PRESIDIO, C_ANDARES}, {SAL_PRESIDIO, C_GIRO}, {SAL_PRESIDIO, C_LARGURA},
			{SAL_PRESIDIO, C_FUNDO}, {SAL_PRESIDIO, C_ESTADO}, {0, R_MANCHA}, {0, R_RACHADO}, {0, R_MATO}};

	private static final String[] MOTIVOS = {"candidatos", "vulcao", "povoado", "voronoi", "rodovia", "trilho", "ruina", "aeroporto", "pista",
			"queda", "distrito", "base", "posto", "acesso", "rampa", "chao", "chao_demais", "achados", "sem_lugar"};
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
	private static final int M_POSTO = 12;
	private static final int M_ACESSO = 13;
	private static final int M_RAMPA = 14;
	private static final int M_CHAO = 15;
	private static final int M_CHAO_DEMAIS = 16;
	private static final int M_ACHADO = 17;
	private static final int M_SEM_LUGAR = 18;
	private static final AtomicLongArray CONTAGEM = new AtomicLongArray(MOTIVOS.length);

	/**
	 * O SÍTIO de um presídio: a cidade, o núcleo (colunas inclusivas: o lote do prédio), a FRENTE do prédio (a portaria de fora, virada para a
	 * cidade), o miolo (a fachada e o fundo do presídio murado), os andares, o estado, os ACESSOS candidatos ({o x e o z da portaria, o x e o z
	 * da curva, o x e o z da junção na beira da rodovia, a semente do trecho, a estação, a altura da junção}: PlantaDoPresidio lê), a altura
	 * H, a folga, os recusados, as medidas do chão e a semente.
	 */
	public record Sitio(Povoado cidade, int x0, int z0, int x1, int z1, Frente frente, int larguraDoMiolo, int fundoDoMiolo, int andares, double estado,
			List<double[]> acessos, int altura, int folga, int recusados, int medidas, long semente) {
		public boolean noNucleo(int x, int z) {
			return x >= this.x0 && x <= this.x1 && z >= this.z0 && z <= this.z1;
		}

		public double distanciaAoNucleo(double px, double pz) {
			return Industrias.distancia(this.x0, this.z0, this.x1, this.z1, px, pz);
		}

		/** A fachada do lote (o w do desenho: de través da frente) e o fundo (o d). */
		public int largura() {
			return PrediosDoPresidio.largura(this.larguraDoMiolo);
		}

		public int fundo() {
			return PrediosDoPresidio.fundo(this.fundoDoMiolo);
		}

		/** A portaria de fora: o ponto contínuo {x, z} no meio da frente, na borda do núcleo (o meio do asfalto do desenho). */
		public double[] portaria() {
			return PrediosDoPresidio.noMundo(this.frente, this.x0, this.z0, this.largura(), this.fundo(), this.largura() / 2 + 0.5, 0);
		}

		/** O que o presídio mexe {x0, z0, x1, z1}: o núcleo com a mistura e os acessos candidatos (com a folga deles). */
		public int[] alcance() {
			int[] a = {this.x0 - MISTURA, this.z0 - MISTURA, this.x1 + MISTURA, this.z1 + MISTURA};
			for (double[] t : this.acessos) {
				PlantaDoPresidio.somarAoAlcance(a, t);
			}
			return a;
		}

		/** A assinatura (o que a ordem dos pedidos não pode mudar). */
		public String assinatura() {
			StringBuilder t = new StringBuilder(String.format(Locale.ROOT, "%d,%d [%d %d %d %d] %s %dx%d a%d e%.4f H%d f%d", this.cidade.x(), this.cidade.z(),
					this.x0, this.z0, this.x1, this.z1, this.frente, this.larguraDoMiolo, this.fundoDoMiolo, this.andares, this.estado, this.altura,
					this.folga));
			for (double[] d : this.acessos) {
				t.append(' ').append(java.util.Arrays.toString(d));
			}
			return t.toString();
		}

		@Override
		public String toString() {
			return String.format(Locale.ROOT, "Presidio[da metrópole (%d, %d) r %d: o núcleo (%d, %d)-(%d, %d) de frente para o %s, H %d, %d acessos]",
					this.cidade.x(), this.cidade.z(), this.cidade.raio(), this.x0, this.z0, this.x1, this.z1, this.frente, this.altura, this.acessos.size());
		}
	}

	private record Obstaculos(List<Povoado> cidades, List<Trecho> rodovias, List<double[]> caixasDasRodovias, List<Trilho> trilhos,
			List<Terminais.Reserva> reservas, List<Povoado> ruinas, List<double[]> vulcoes, List<int[]> aeroportos, List<Trecho> acessos,
			List<int[]> pistas, List<int[]> quedas, List<int[]> distritos, List<int[]> bases) {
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
	private final Industrias.Caixas postos;
	private final Industrias.Caixas bloqueios;
	private final Map<Long, Optional<Sitio>> sitios = new ConcurrentHashMap<>();
	private static final int GUARDADOS = 512;

	/**
	 * Lê os povoados, a ferrovia, os sítios dos aeroportos, os centros dos vulcões, o chão cru ('chao': o y do topo do chão do gerador em
	 * (x, z)), a altura do asfalto na junção do acesso ('alturaDaJuncao', do acesso candidato: {px, pz, jx, jz, semente do trecho, estação}) e
	 * as caixas das pistas de terra, das quedas de avião, dos distritos industriais, das bases militares, dos postos das rodovias e dos
	 * bloqueios militares.
	 */
	public Presidios(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, IntBinaryOperator chao,
			ToIntFunction<double[]> alturaDaJuncao, Industrias.Caixas pistas, Industrias.Caixas quedas, Industrias.Caixas distritos, Industrias.Caixas bases,
			Industrias.Caixas postos, Industrias.Caixas bloqueios) {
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
		this.postos = postos;
		this.bloqueios = bloqueios;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/** A semente do presídio da cidade (com o sal próprio). */
	public static long semente(Povoado c) {
		return Povoados.mistura(c.semente() ^ SAL_PRESIDIO);
	}

	public double dado(long s, long k, long canal) {
		return this.povoados.dado(s, k, canal);
	}

	/** O dado da metrópole sorteou o presídio? O mesmo dado do M4A3 (o canal 1700 na posição de antes): as mesmas metrópoles. */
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
	/** O sítio do presídio da cidade (null se ela não tem: não sorteou ou não coube), guardado. */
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
		// as caixas de fora, pedidas uma vez pela cidade inteira (o círculo com o alcance): a busca só filtra
		int cx0 = c.x() - c.raio() - ALCANCE;
		int cz0 = c.z() - c.raio() - ALCANCE;
		int cx1 = c.x() + c.raio() + ALCANCE;
		int cz1 = c.z() + c.raio() + ALCANCE;
		List<int[]> pistas = new ArrayList<>(this.pistas.perto(cx0, cz0, cx1, cz1, LONGE_DA_PISTA));
		List<int[]> quedas = new ArrayList<>(this.quedas.perto(cx0, cz0, cx1, cz1, LONGE_DA_QUEDA));
		List<int[]> distritos = new ArrayList<>(this.distritos.perto(cx0, cz0, cx1, cz1, LONGE_DO_DISTRITO));
		List<int[]> bases = new ArrayList<>(this.bases.perto(cx0, cz0, cx1, cz1, LONGE_DA_BASE));
		return new Obstaculos(cidades, rodovias, caixas, trilhos, reservas, ruinas, vulcoes, aeroportos, acessos, pistas, quedas, distritos, bases);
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
		int larguraDoMiolo = LARGURA_DO_MIOLO[0] + 2 * (int) (this.dado(s, 0, C_LARGURA) * ((LARGURA_DO_MIOLO[1] - LARGURA_DO_MIOLO[0]) / 2 + 1));
		int fundoDoMiolo = FUNDO_DO_MIOLO[0] + 2 * (int) (this.dado(s, 0, C_FUNDO) * ((FUNDO_DO_MIOLO[1] - FUNDO_DO_MIOLO[0]) / 2 + 1));
		int andares = this.dado(s, 0, C_ANDARES) < 0.4 ? 3 : 2;
		double estado = 0.3 + 0.6 * this.dado(s, 0, C_ESTADO);
		int recusados = 0;
		int[] medidas = {0};
		int noChao = 0;
		for (int f : ordem(preferida, FOLGAS.length)) {
			for (int k = 0; k < 16; k++) {
				CONTAGEM.incrementAndGet(M_CANDIDATO);
				double rumo = giro + Math.PI / 8 * k;
				Sitio sitio = this.posicionar(c, s, larguraDoMiolo, fundoDoMiolo, andares, estado, Math.cos(rumo), Math.sin(rumo), FOLGAS[f], recusados, ob);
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
							return new Sitio(c, sitio.x0(), sitio.z0(), sitio.x1(), sitio.z1(), sitio.frente(), larguraDoMiolo, fundoDoMiolo, andares, estado,
									suaves, h, sitio.folga(), recusados, medidas[0], s);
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

	/**
	 * Os acessos (na ordem) cuja rampa, da portaria em H até a altura da junção, sobe no máximo 1 a cada RAMPA blocos e no máximo
	 * RAMPA_MAXIMA no todo, com a rodovia no chão na junção (nem ponte nem corte fundo: o greide a até 4 do chão cru); com a altura.
	 */
	private List<double[]> suaves(List<double[]> acessos, int h) {
		List<double[]> saida = new ArrayList<>();
		for (double[] a : acessos) {
			int yj = this.alturaDaJuncao.applyAsInt(a);
			if (yj == SEM_JUNCAO) {
				continue;
			}
			int chao = this.chao.applyAsInt((int) Math.floor(a[4]), (int) Math.floor(a[5]));
			if (Math.abs(yj - h) <= Math.min(RAMPA_MAXIMA, PlantaDoPresidio.comprimento(a) / RAMPA) && Math.abs(yj - chao) <= 4) {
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

	/** A frente do prédio para o rumo (nx, nz) da cidade até o presídio: a portaria de fora virada para a cidade. */
	static Frente frente(double nx, double nz) {
		if (Math.abs(nx) >= Math.abs(nz)) {
			return nx > 0 ? Frente.OESTE : Frente.LESTE;
		}
		return nz > 0 ? Frente.NORTE : Frente.SUL;
	}

	/**
	 * O candidato no rumo (nx, nz) a raio + folga do centro (o meio do núcleo mais longe a meia extensão dele no rumo): a frente virada para
	 * a cidade; os acessos da portaria até a rodovia mais perto dela.
	 */
	private Sitio posicionar(Povoado c, long s, int larguraDoMiolo, int fundoDoMiolo, int andares, double estado, double nx, double nz, int folga,
			int recusados, Obstaculos ob) {
		Frente frente = frente(nx, nz);
		int w = PrediosDoPresidio.largura(larguraDoMiolo);
		int d = PrediosDoPresidio.fundo(fundoDoMiolo);
		boolean deLado = frente == Frente.LESTE || frente == Frente.OESTE;
		int lx = deLado ? d : w;
		int lz = deLado ? w : d;
		double meia = lx / 2.0 * Math.abs(nx) + lz / 2.0 * Math.abs(nz);
		double dist = c.raio() + folga + meia;
		double cx = c.x() + 0.5 + nx * dist;
		double cz = c.z() + 0.5 + nz * dist;
		int x0 = (int) Math.round(cx - lx / 2.0);
		int z0 = (int) Math.round(cz - lz / 2.0);
		int x1 = x0 + lx - 1;
		int z1 = z0 + lz - 1;
		Sitio base = new Sitio(c, x0, z0, x1, z1, frente, larguraDoMiolo, fundoDoMiolo, andares, estado, List.of(), 0, folga, recusados, 0, s);
		return new Sitio(c, x0, z0, x1, z1, frente, larguraDoMiolo, fundoDoMiolo, andares, estado, this.acessos(base, ob), 0, folga, recusados, 0, s);
	}

	/**
	 * As junções candidatas nas RODOVIAS_POR_SAIDA rodovias mais perto do ponto (a até 'raio'): de cada uma, o ponto mais perto fora das
	 * cidades (o círculo + 40) e, se é outro, o mais perto entre os que ficam tão longe do centro da cidade quanto o ponto (menos 8: o acesso
	 * não mergulha para dentro da cidade); {x, z, o índice da rodovia, o índice do ponto, a distância}, da mais perto para a mais longe.
	 */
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
	 * ordem: para cada SAIDA (o trecho reto da portaria para fora, de frente para a cidade, antes da curva; 0 é a reta direta), as rodovias
	 * mais perto da curva e, em cada uma, os desvios da junção.
	 */
	private List<double[]> acessos(Sitio s, Obstaculos ob) {
		List<double[]> saida = new ArrayList<>();
		double[] porta = s.portaria();
		double[] fora = PrediosDoPresidio.paraOMundo(s.frente(), 0, -1);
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

	/**
	 * O trecho reto do acesso de a até b serve? 'daPortaria': começa na portaria (os 2 primeiros blocos podem encostar no núcleo; depois,
	 * o acesso se afasta do lote, SAIDA_DO_LOTE por bloco andado, até LONGE_DO_LOTE); fora da portaria, a LONGE_DO_LOTE do núcleo inteiro;
	 * 'daJuncao': a rodovia onde ele termina (null: o trecho da saída, que não chega em rodovia nenhuma).
	 */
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
			// a largura do acesso com o talude (a revisão, 16/10/2026: com 8, o talude de 9,5 entrava até 1,5 bloco no alcance de quem já
			// fez o chão antes, a borda da queda, a mistura da base e do distrito)
			for (List<int[]> caixas : List.of(ob.pistas(), ob.quedas(), ob.distritos(), ob.bases())) {
				for (int[] al : caixas) {
					if (Industrias.distancia(al[0], al[1], al[2], al[3], x, z) < PlantaDoPresidio.FOLGA_DO_ACESSO) {
						return false;
					}
				}
			}
		}
		double[] caixa = {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1])};
		// os bloqueios militares (a junção na rodovia não cai num deles) e os postos da beira da rodovia: pedidos só em volta deste trecho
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
