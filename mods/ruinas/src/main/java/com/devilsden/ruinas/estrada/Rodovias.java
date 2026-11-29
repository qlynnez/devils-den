package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Explosao;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaEstacao;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.PlantaDaRodovia;
import com.devilsden.ruinas.cidade.PlantaDaRuina;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.SalDosPovoados;
import com.devilsden.ruinas.povoado.Terminais;
import com.devilsden.terra.vulcao.SalDosVulcoes;
import com.devilsden.terra.vulcao.Vulcoes;

import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * As rodovias de um mundo: os povoados (onde elas começam e terminam), o greide (a altura do asfalto)
 * e o desgaste. Um objeto por mundo, guardado: a feature Estrada roda em vários chunks ao mesmo
 * tempo (em várias threads), e todos usam o mesmo.
 *
 * O chão do greide é o terreno "cru" dado pelo gerador de chunks (getBaseHeight): sai da semente e
 * da posição, sem gerar o chunk. Por isso o greide de um ponto é o mesmo, gere-se primeiro o chunk
 * da esquerda ou o da direita.
 *
 * Desde o M3b, também as PLANTAS das vilas e das ruínas (as ruas, os prédios, as explosões), feitas
 * uma vez e guardadas. O estilo dos prédios sai do bioma no centro de cada uma (Piso.estilos).
 * Desde o M3c2, também as das rodovias (os postos da beira da estrada); desde o M3c3, as das
 * metrópoles (as ruas, as avenidas e os prédios altos), que também dizem onde a rodovia que chega
 * nelas termina (faixaConstruida) e o chão aplainado (Terraplenagem). Desde o M4A1a, também a malha ferroviária
 * (Ferrovias: as linhas, os pátios e os ramais) e o perfil dos trilhos (PerfilDoTrilho), contas puras guardadas aqui.
 */
public final class Rodovias {
	/** Até quantos blocos do meio da via a estrada mexe no mundo (pista, calçada e taludes), na via mais larga (a avenida). */
	public static final double ALCANCE = Povoados.Via.AVENIDA.borda + Estrada.TALUDE + 1;
	/** As rodovias perto de cada quadrado deste tamanho ficam guardadas. */
	static final int REGIAO = 256;

	/**
	 * O Rodovias de cada mundo aberto. ⛑ A B1 da rota nova (28/11/2026, a revisão): o mapa é fraco pelo ServerLevel, mas o valor lê a chave (o
	 * chão do greide chama o getBaseHeight com o próprio mundo), então a entrada nunca saía sozinha: cada "salvar e sair para o título" deixava
	 * o mundo de antes vivo, com o servidor integrado inteiro e os guardados deste Rodovias. Quem solta é o {@link #esquecerOsMundos()}, no
	 * SERVER_STOPPED (o DevilsDenRuinas), quando nenhuma geração roda mais; a prova no jogo é o roteiro b1-mundos (o doc 05).
	 */
	private static final Map<ServerLevel, Rodovias> POR_MUNDO = new WeakHashMap<>();

	private final Povoados povoados;
	private final Greide greide;
	/** Quantas vezes o chão cru foi medido, e quanto tempo levou: o custo das estradas na geração. */
	private final AtomicLong medidas = new AtomicLong();
	private final AtomicLong nanos = new AtomicLong();
	private final Desgaste desgaste;
	/**
	 * A malha ferroviária (M4A1a) e o perfil dos trilhos: leem os povoados, as rodovias e o greide BASE. O perfil é o dono
	 * das cotas das passagens de nível (07/10/2026): liga-se no greide ao nascer, aqui, antes de qualquer chunk, e o greide
	 * final das rodovias lê dele.
	 */
	private final Ferrovias ferrovias;
	private final PerfilDoTrilho perfilDoTrilho;
	/** A ferrovia do lado do chão (M4A1a, rodada 2): as obras e o estrago de cada trilho, as passagens de cada rodovia. */
	private final FerroviaNoChao ferroviaNoChao;
	/**
	 * Os aeroportos (M4A1d): o sítio lê os povoados e a ferrovia; a planta, o chão e o greide (com a altura da porta presa
	 * em H). O acesso de cada um entra na lista de trechos das regiões e na planta da metrópole dele; ninguém daqui é lido
	 * por eles.
	 */
	private final AeroportosDoMundo aeroportos;
	/**
	 * As quedas de avião fora dos aeroportos (M4A2f, 09/10/2026: o nível 2, lê só os sítios dos aeroportos e das pistas de terra, os
	 * povoados, a ferrovia e os vulcões).
	 */
	private final QuedasDoMundo quedas;
	/** As pistas de terra perto das cidades sem aeroporto (M4A2g): o sítio lê os povoados, a ferrovia, os aeroportos e o chão cru. */
	private final PistasDoMundo pistas;
	/** Os estilos dos prédios em (x, z): os do piso (o bioma), pela fonte de biomas. */
	private final EstilosEm estilosEm;
	/**
	 * As regras da queda de avião dentro das metrópoles (M4A2h): as do jogo, com a chave "todas" do mundo (ChaveDaQuedaNaMetropole: salva no
	 * mundo, lida uma vez aqui; nos testes, um parâmetro). Nunca um estático.
	 */
	private final QuedaNaMetropole.Regras regrasDaQueda;
	/** Os centros dos vulcões (os do construtor), para as contas de fora que precisam deles (as bases militares, 16/10/2026). */
	private final Ferrovias.Vulcoes vulcoes;
	private volatile com.devilsden.ruinas.militar.BasesDoMundo bases;
	/** Os presídios fora das cidades (16/10/2026: o nível 4, lê as bases; ninguém do Rodovias os lê, só o plantasPerto os entrega). */
	private volatile com.devilsden.ruinas.presidio.PresidiosDoMundo presidios;
	/** Os sítios da atualização de variação, pela classe (sitioDaVariacao). */
	private final Map<Class<?>, Object> sitiosDaVariacao = new ConcurrentHashMap<>();
	/**
	 * AS PLANTAS (a B1 da rota nova, 28/11/2026): guardadas pela semente da cidade, da ruína e da rodovia num LRU por bytes (o
	 * GuardadoPorBytes; o peso pelo PesoDosGuardados.planta). Antes não tinham teto: o jogo guardava toda planta pedida até o fim da sessão.
	 * O orçamento (PROPOSTA): as metrópoles ORCAMENTO_METROPOLES, as vilas ORCAMENTO_VILAS, as ruínas e os postos ORCAMENTO_RUINAS cada
	 * (o doc 05, "A memória dos testes e os guardados por bytes"). No mapa do jogo (a J2), pelo peso que o LRU pesa, cabem ~390 a 420
	 * metrópoles e ~1.400 a 1.550 vilas por mundo. ⚑ A planta refeita tem ruas NOVAS (o Trecho compara os double[] pela referência): os
	 * orçamentos das metrópoles e das vilas só descem com as ruas comparadas pela semente em toda conta que guarda uma rua de planta e a
	 * compara com outra (o Frota.cidade e o NaCalcada.bairro desde a revisão da B1, a prova no RuaVelhaDoBloqueioTest do Carros), e nunca
	 * junto com os outros ORCAMENTO_*.
	 */
	private final GuardadoPorBytes<Long, PlantaDaVila> vilas = new GuardadoPorBytes<>("as plantas das vilas", ORCAMENTO_VILAS,
			PesoDosGuardados::planta);
	private final GuardadoPorBytes<Long, PlantaDaRuina> ruinas = new GuardadoPorBytes<>("as plantas das ruínas", ORCAMENTO_RUINAS,
			PesoDosGuardados::planta);
	private final GuardadoPorBytes<Long, PlantaDaRodovia> postos = new GuardadoPorBytes<>("as plantas das rodovias", ORCAMENTO_RUINAS,
			PesoDosGuardados::planta);
	private final GuardadoPorBytes<Long, PlantaDaMetropole> metropoles = new GuardadoPorBytes<>("as plantas das metrópoles",
			ORCAMENTO_METROPOLES, PesoDosGuardados::planta);
	public static final long ORCAMENTO_METROPOLES = 192L << 20;
	public static final long ORCAMENTO_VILAS = 64L << 20;
	public static final long ORCAMENTO_RUINAS = 8L << 20;
	/**
	 * O terminal de carga e as estações (M4A1b, nível 2), pela semente da metrópole e da vila, e a rua da cidade até o terminal
	 * (E→J). "get, calcular fora, putIfAbsent": a planta fixa as alturas dos nós antes de qualquer rua sair dela.
	 */
	private final Map<Long, Optional<PlantaDoTerminal>> terminais = new ConcurrentHashMap<>();
	private final Map<Long, Optional<Trecho>> acessosDosTerminais = new ConcurrentHashMap<>();
	private final Map<Long, Optional<PlantaDaEstacao>> estacoes = new ConcurrentHashMap<>();
	/**
	 * Os prédios já desenhados (com o estrago), pela semente do prédio. Desde a B1 da rota nova (28/11/2026), um LRU por bytes (o peso pelo
	 * PesoDosGuardados.volume): antes, a lista recomeçava inteira ao passar de 4.000 volumes, de ~15 KB (a casa) a ~1,9 MB (a torre de 55
	 * andares). O orçamento (PROPOSTA): ORCAMENTO_VOLUMES.
	 */
	private final GuardadoPorBytes<Long, Volume> volumes = new GuardadoPorBytes<>("os volumes", ORCAMENTO_VOLUMES, PesoDosGuardados::volume);
	public static final long ORCAMENTO_VOLUMES = 128L << 20;
	/**
	 * O mobiliário das ruas (o ajuste do M4a), planejado uma vez por cidade e por rodovia. São dois guardados, e a conta de um nunca pede o
	 * outro nem a si mesmo (o contrato das threads do GuardadoPorBytes: só as plantas, que não pedem nada de volta).
	 */
	private final GuardadoPorBytes<Long, Sinalizacao> sinaisDasCidades = new GuardadoPorBytes<>("as sinalizações das cidades",
			ORCAMENTO_SINAIS_DAS_CIDADES, PesoDosGuardados::sinalizacao);
	private final GuardadoPorBytes<Long, Sinalizacao> sinaisDasRodovias = new GuardadoPorBytes<>("as sinalizações das rodovias",
			ORCAMENTO_SINAIS_DAS_RODOVIAS, PesoDosGuardados::sinalizacao);
	/** Os bloqueios policiais de cada cidade (M4A3, Bloqueios): à parte da sinalização, que eles leem. */
	private final GuardadoPorBytes<Long, Bloqueios> bloqueiosDasCidades = new GuardadoPorBytes<>("os bloqueios das cidades",
			ORCAMENTO_BLOQUEIOS, PesoDosGuardados::bloqueios);
	/**
	 * Os orçamentos das sinalizações e dos bloqueios (a B1 da rota nova, 28/11/2026; PROPOSTA). Antes, cada mapa recomeçava inteiro ao passar
	 * de 2.000 cidades ou rodovias.
	 */
	public static final long ORCAMENTO_SINAIS_DAS_CIDADES = 128L << 20;
	public static final long ORCAMENTO_SINAIS_DAS_RODOVIAS = 8L << 20;
	public static final long ORCAMENTO_BLOQUEIOS = 4L << 20;
	/** O M4A3 ligado (o presídio, fora das cidades desde 16/10/2026, e os bloqueios); desligado só nas provas dos hashes de antes (semM4A3). */
	private boolean m4a3 = true;
	/** O comércio ligado (o banco, a oficina e a feira, 16/10/2026); desligado só nas provas dos hashes de antes (semComercio). */
	private boolean comercio = true;
	/** A parte 3 da cidade (a decoração parte 3, a frente 1R, 18/10/2026): desligada só nas provas dos hashes de antes (semParte3). */
	private boolean parte3 = true;
	private final Map<Long, List<Trecho>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<Trecho>> mais) {
			return this.size() > 4096;
		}
	};

	/** O piso do bioma em (x, z). */
	@FunctionalInterface
	public interface PisoEm {
		Piso em(int x, int z);
	}

	/** Os pesos dos estilos de prédio em (x, z) (os Piso.estilos do bioma): o que as plantas leem do piso. */
	@FunctionalInterface
	public interface EstilosEm {
		double[] em(int x, int z);
	}

	public Rodovias(Povoados povoados, Greide.Chao chao) {
		this(povoados, chao, (x, z) -> Piso.COMUM);
	}

	/** Sem vulcões (os testes): a malha ferroviária não desvia de nada além dos povoados. */
	public Rodovias(Povoados povoados, Greide.Chao chao, PisoEm pisoEm) {
		this(povoados, chao, pisoEm, Ferrovias.SEM_VULCOES);
	}

	/** 'vulcoes': os centros dos vulcões, para a ferrovia contornar (Ferrovias.FOLGA_VULCAO). */
	public Rodovias(Povoados povoados, Greide.Chao chao, PisoEm pisoEm, Ferrovias.Vulcoes vulcoes) {
		this(povoados, chao, vulcoes, (x, z) -> pisoEm.em(x, z).estilos);
	}

	/**
	 * Com os estilos direto, sem o Piso: os testes (o Piso lê os blocos, e os blocos pedem o Minecraft iniciado), como o
	 * PlantaDoAeroportoTest, que pede o acesso pelo trechosPerto antes da planta do aeroporto (crítica 3.2).
	 */
	public Rodovias(Povoados povoados, Greide.Chao chao, Ferrovias.Vulcoes vulcoes, EstilosEm estilosEm) {
		this(povoados, chao, vulcoes, estilosEm, false);
	}

	/**
	 * Com a chave "todas" da queda na metrópole (M4A2h: o mundo de teste em que toda metrópole tem a queda; o jogo a lê do mundo, os testes
	 * passam aqui).
	 */
	public Rodovias(Povoados povoados, Greide.Chao chao, Ferrovias.Vulcoes vulcoes, EstilosEm estilosEm, boolean quedaEmTodaMetropole) {
		this(povoados, chao, vulcoes, estilosEm, QuedaNaMetropole.Regras.PADRAO.comTodas(quedaEmTodaMetropole));
	}

	/**
	 * Com as REGRAS da queda na metrópole dadas (só as provas dos testes: as regras desligadas do plano, para a cidade inteira, os desenhos
	 * dos prédios e o mod Carros seguirem juntos; a catástrofe, 11/10/2026). O jogo passa pelo de cima (as regras de sempre, com a chave).
	 */
	public Rodovias(Povoados povoados, Greide.Chao chao, Ferrovias.Vulcoes vulcoes, EstilosEm estilosEm, QuedaNaMetropole.Regras regras) {
		this.povoados = povoados;
		this.estilosEm = estilosEm;
		this.regrasDaQueda = regras;
		this.vulcoes = vulcoes;
		this.greide = new Greide((x, z) -> {
			long inicio = System.nanoTime();
			int y = chao.em(x, z);
			this.nanos.addAndGet(System.nanoTime() - inicio);
			this.medidas.incrementAndGet();
			return y;
		});
		this.desgaste = new Desgaste(povoados);
		this.ferrovias = new Ferrovias(povoados, (x, z) -> this.greide.chaoEm(x, z), vulcoes);
		this.perfilDoTrilho = new PerfilDoTrilho(this.greide, povoados, this.ferrovias);
		// a fonte dos trilhos das plantas de fora das cidades (o corredor) responde também pelas reservas do M4A1b (Terminais)
		Ferrovias f = this.ferrovias;
		PerfilDoTrilho.FonteDeTrilhos trilhos = new PerfilDoTrilho.FonteDeTrilhos() {
			@Override
			public List<Ferrovias.Trilho> perto(int x0, int z0, int x1, int z1, double folga) {
				return f.trilhosPerto(x0, z0, x1, z1, folga);
			}

			@Override
			public boolean reservado(int x0, int z0, int x1, int z1, double folga) {
				return f.reservado(x0, z0, x1, z1, folga);
			}
		};
		this.ferroviaNoChao = new FerroviaNoChao(povoados, this.greide, this.desgaste, trilhos, this.perfilDoTrilho);
		this.aeroportos = new AeroportosDoMundo(povoados, this.ferrovias, vulcoes, this.greide, this.desgaste, estilosEm);
		this.pistas = new PistasDoMundo(povoados, this.ferrovias, vulcoes, this.greide, this.desgaste, this.aeroportos.aeroportos(),
				t -> this.plantaDaRodovia(t).predios());
		// as quedas leem os sítios das pistas de terra (o nível 1,5, o mesmo Pistas: os sítios guardados uma vez só); a pista nunca lê
		// as quedas (a integração do M4A2f e g, 09/10/2026)
		this.quedas = new QuedasDoMundo(povoados, this.ferrovias, this.aeroportos.aeroportos(), vulcoes, this.greide, this.desgaste,
				this.pistas.pistas());
	}

	/** "N medidas do chão em T ms": o custo das estradas até agora, neste mundo. */
	public String custo() {
		long n = this.medidas.get();
		return String.format(java.util.Locale.ROOT, "%d medidas do chão em %.0f ms (%.3f ms cada)", n, this.nanos.get() / 1e6,
				n == 0 ? 0 : this.nanos.get() / 1e6 / n);
	}

	public static synchronized Rodovias de(ServerLevel level) {
		return POR_MUNDO.computeIfAbsent(level, mundo -> {
			ChunkGenerator gerador = mundo.getChunkSource().getGenerator();
			RandomState estado = mundo.getChunkSource().randomState();
			BiomeSource biomas = gerador.getBiomeSource();
			Climate.Sampler amostrador = estado.sampler();
			long salDosVulcoes = SalDosVulcoes.de(mundo);
			// a chave "todas" da queda na metrópole (M4A2h), salva no mundo: a lida no LOAD (na thread do servidor; daqui, de qualquer
			// thread, só a leitura do que ficou guardado), uma vez, aqui, com a marca do nascimento do Rodovias salva no mundo
			boolean todas = ChaveDaQuedaNaMetropole.aoNascerORodovias(mundo);
			// getBaseHeight devolve o primeiro ar acima do chão; o topo do chão é um abaixo
			Rodovias.PisoEm pisoEm = (x, z) -> Piso.de(biomas.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(64), QuartPos.fromBlock(z),
					amostrador));
			return new Rodovias(SalDosPovoados.de(mundo), (x, z) -> gerador.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, mundo, estado) - 1,
					(x0, z0, x1, z1) -> centrosDosVulcoes(salDosVulcoes, x0, z0, x1, z1), (x, z) -> pisoEm.em(x, z).estilos, todas);
		});
	}

	/**
	 * O Rodovias deste mundo já nasceu NESTA SESSÃO (algum chunk já foi gerado)? Só a memória: o mundo reaberto numa sessão nova não tem
	 * Rodovias até gerar um chunk novo. A ChaveDaQuedaNaMetropole.podeLigar lê também a marca salva no mundo e o level.dat.
	 */
	static synchronized boolean jaNasceu(ServerLevel level) {
		return POR_MUNDO.containsKey(level);
	}

	/**
	 * Esquece os Rodovias de todos os mundos (a B1 da rota nova, 28/11/2026): o ServerLifecycleEvents.SERVER_STOPPED, depois que o servidor
	 * descarregou e salvou os chunks e fechou os mundos (nada gera depois, nada recria a entrada). O mesmo cadeado do {@link #de} e do
	 * {@link #jaNasceu}. O servidor seguinte cria ServerLevel novos, logo Rodovias novos, como já era ao reabrir o jogo.
	 */
	public static synchronized void esquecerOsMundos() {
		POR_MUNDO.clear();
	}

	/** O mapa dos mundos abertos, cru (as provas do RodoviasDoMundoSoltoTest: a chave é qualquer objeto no lugar do ServerLevel). */
	@SuppressWarnings({"unchecked", "rawtypes"})
	static Map<Object, Rodovias> mundosAbertos() {
		return (Map) POR_MUNDO;
	}

	/**
	 * O mundo SEM O M4A3 (o presídio e os bloqueios policiais desligados): só as provas dos hashes de antes (o FrotaSemAQuedaTest, o
	 * QuedaNaMetropoleTest), que mostram que tirando o M4A3 a conta volta a ser a de antes. Chamar antes de qualquer planta.
	 */
	public Rodovias semM4A3() {
		this.m4a3 = false;
		return this;
	}

	/**
	 * O mundo SEM O COMÉRCIO (o banco, a oficina e a feira da ressalva 5 do dono, 16/10/2026, desligados): só as provas dos hashes de antes,
	 * que mostram que tirando o comércio a conta volta a ser a de antes. Chamar antes de qualquer planta.
	 */
	public Rodovias semComercio() {
		this.comercio = false;
		return this;
	}

	/**
	 * O mundo SEM A PARTE 3 da frente 1R (a decoração parte 3, 18/10/2026: a vila sem a vocação, a rua sem os hidrantes e os orelhões, o
	 * terminal sem a esteira e os números; RegraDaParte3): só as provas dos hashes de antes, que mostram que tirando a parte 3 a conta volta
	 * a ser a de antes. Chamar antes de qualquer planta.
	 */
	public Rodovias semParte3() {
		this.parte3 = false;
		return this;
	}

	/** A conta com a parte 3, ou na regra de antes (o mundo semParte3). */
	private <T> T comAParte3(java.util.function.Supplier<T> conta) {
		return this.parte3 ? conta.get() : com.devilsden.ruinas.cidade.RegraDaParte3.naRegraDeAntes(conta);
	}

	/** As regras da queda de avião dentro das metrópoles deste mundo (M4A2h: a chave "todas" lida do mundo). */
	public QuedaNaMetropole.Regras regrasDaQueda() {
		return this.regrasDaQueda;
	}

	/** Os centros dos vulcões (um por quadrado de Vulcoes.CELULA, sempre) cujo quadrado encosta no retângulo: {x, z}. */
	static List<double[]> centrosDosVulcoes(long sal, double x0, double z0, double x1, double z1) {
		List<double[]> centros = new ArrayList<>();
		for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
			for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
				Vulcoes.Centro c = Vulcoes.centroDaCelula(sal, cx, cz);
				centros.add(new double[] {c.x() + 0.5, c.z() + 0.5});
			}
		}
		return centros;
	}

	/**
	 * Os presídios deste mundo (16/10/2026: fora das cidades, na franja delas), feitos uma vez e guardados AQUI, como as bases; no mundo
	 * sem o M4A3, nenhum. O plantasPerto os entrega (o prédio de cada um).
	 */
	public com.devilsden.ruinas.presidio.PresidiosDoMundo presidios() {
		com.devilsden.ruinas.presidio.PresidiosDoMundo p = this.presidios;
		if (p != null) {
			return p;
		}
		if (!this.m4a3) {
			return com.devilsden.ruinas.presidio.PresidiosDoMundo.NENHUM;
		}
		synchronized (this) {
			if (this.presidios == null) {
				this.presidios = com.devilsden.ruinas.presidio.PresidiosDoMundo.criar(this);
			}
			return this.presidios;
		}
	}

	/** Os centros dos vulcões deste mundo (os do construtor; as bases militares, 16/10/2026). */
	public Ferrovias.Vulcoes vulcoes() {
		return this.vulcoes;
	}

	/**
	 * As bases militares e os bloqueios militares deste mundo (16/10/2026), feitos uma vez e guardados AQUI (e não num mapa estático: o
	 * BasesDoMundo lê o Rodovias, e o mapa fraco por Rodovias o prenderia na memória). Ninguém do Rodovias lê as bases.
	 */
	public com.devilsden.ruinas.militar.BasesDoMundo bases() {
		com.devilsden.ruinas.militar.BasesDoMundo b = this.bases;
		if (b != null) {
			return b;
		}
		synchronized (this) {
			if (this.bases == null) {
				this.bases = com.devilsden.ruinas.militar.BasesDoMundo.criar(this);
			}
			return this.bases;
		}
	}

	/**
	 * Os sítios da atualização de variação (os aterros sanitários da 1L, as subestações e as linhas da 1E; 17/10/2026, o complemento do
	 * commit de reserva): cada um feito uma vez e guardado AQUI, pela classe dele, como as bases e os presídios (um mapa fraco por Rodovias
	 * o prenderia na memória). O mesmo cadeado das bases() e dos presidios() (reentrante): o criar de um pode ler o outro. As frentes chamam
	 * isto no de(Rodovias) delas e não mexem no Rodovias.
	 */
	public <T> T sitioDaVariacao(Class<T> tipo, java.util.function.Function<Rodovias, T> criar) {
		Object v = this.sitiosDaVariacao.get(tipo);
		if (v == null) {
			synchronized (this) {
				v = this.sitiosDaVariacao.get(tipo);
				if (v == null) {
					v = criar.apply(this);
					this.sitiosDaVariacao.put(tipo, v);
				}
			}
		}
		return tipo.cast(v);
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/** A malha ferroviária deste mundo (M4A1a). */
	public Ferrovias ferrovias() {
		return this.ferrovias;
	}

	/** O perfil dos trilhos deste mundo (M4A1a): a altura do lastro, as obras e as passagens. */
	public PerfilDoTrilho perfilDoTrilho() {
		return this.perfilDoTrilho;
	}

	/** A ferrovia do lado do chão (M4A1a, rodada 2): o que o chunk constrói e o que os postes, as plantas e os carros desviam. */
	public FerroviaNoChao ferroviaNoChao() {
		return this.ferroviaNoChao;
	}

	public Greide greide() {
		return this.greide;
	}

	/** Os aeroportos deste mundo (M4A1d): o sítio, a planta e o acesso de cada um. */
	public AeroportosDoMundo aeroportos() {
		return this.aeroportos;
	}

	/** As pistas de terra deste mundo (M4A2g): o sítio e a planta de cada uma. */
	public PistasDoMundo pistas() {
		return this.pistas;
	}

	public Desgaste desgaste() {
		return this.desgaste;
	}

	/** As quedas de avião fora dos aeroportos deste mundo (M4A2f): a H1 na aproximação e a H2 no ermo. */
	public QuedasDoMundo quedas() {
		return this.quedas;
	}

	/** As rodovias (e as ruas das vilas) que passam a até ALCANCE blocos do retângulo [x0, x1] × [z0, z1]. */
	public List<Trecho> trechosPerto(int x0, int z0, int x1, int z1) {
		Set<Trecho> vistos = Collections.newSetFromMap(new IdentityHashMap<>());
		List<Trecho> perto = new ArrayList<>();
		for (int rx = Math.floorDiv(x0, REGIAO); rx <= Math.floorDiv(x1, REGIAO); rx++) {
			for (int rz = Math.floorDiv(z0, REGIAO); rz <= Math.floorDiv(z1, REGIAO); rz++) {
				for (Trecho t : this.daRegiao(rx, rz)) {
					if (vistos.add(t) && Povoados.indicesPerto(t, x0, z0, x1, z1, ALCANCE) != null) {
						perto.add(t);
					}
				}
			}
		}
		for (Povoado vila : this.vilasPerto(x0, z0, x1, z1, ALCANCE)) {
			for (Trecho rua : this.planta(vila).ruas()) {
				if (Povoados.indicesPerto(rua, x0, z0, x1, z1, ALCANCE) != null) {
					perto.add(rua);
				}
			}
		}
		for (Povoado metro : this.perto(Povoados.Tipo.METROPOLE, x0, z0, x1, z1, ALCANCE)) {
			for (Trecho rua : this.plantaDaMetropole(metro).ruas()) {
				if (Povoados.indicesPerto(rua, x0, z0, x1, z1, ALCANCE) != null) {
					perto.add(rua);
				}
			}
		}
		// as ruas de dentro dos aeroportos (M4A1d); o acesso vem com as rodovias da região
		for (PlantaDoAeroporto aeroporto : this.aeroportos.perto(x0, z0, x1, z1, ALCANCE)) {
			for (Trecho rua : aeroporto.ruas()) {
				if (Povoados.indicesPerto(rua, x0, z0, x1, z1, ALCANCE) != null) {
					perto.add(rua);
				}
			}
		}
		// as ruas do terminal de carga e das estações (M4A1b): só das plantas, com os nós já fixados
		for (PlantaDoTerminal t : this.terminaisPerto(x0, z0, x1, z1, ALCANCE + 16)) {
			for (Trecho rua : t.ruas()) {
				if (Povoados.indicesPerto(rua, x0, z0, x1, z1, ALCANCE) != null) {
					perto.add(rua);
				}
			}
			int[] a = t.terminal().retangulo(-Ferrovias.PORTA, Terminais.RUA_DA_TESTA, -6, 6);
			if (a[2] + ALCANCE >= x0 && a[0] - ALCANCE <= x1 && a[3] + ALCANCE >= z0 && a[1] - ALCANCE <= z1) {
				Trecho acesso = this.acessoDoTerminal(t.terminal().metropole());
				if (acesso != null && Povoados.indicesPerto(acesso, x0, z0, x1, z1, ALCANCE) != null) {
					perto.add(acesso);
				}
			}
		}
		for (PlantaDaEstacao e : this.estacoesPerto(x0, z0, x1, z1, ALCANCE + 16)) {
			for (Trecho rua : e.ruas()) {
				if (Povoados.indicesPerto(rua, x0, z0, x1, z1, ALCANCE) != null) {
					perto.add(rua);
				}
			}
		}
		return perto;
	}

	// ================================================================ o terminal de carga e as estações (M4A1b)
	/** A planta do terminal de carga de m (nível 2), feita uma vez e guardada; null sem terminal (Ferrovias.terminal). */
	public PlantaDoTerminal plantaDoTerminal(Povoado m) {
		Optional<PlantaDoTerminal> guardada = this.terminais.get(m.semente());
		if (guardada != null) {
			return guardada.orElse(null);
		}
		Terminais.Terminal t = this.ferrovias.terminal(m);
		PlantaDoTerminal p = null;
		if (t != null) {
			// o nó E da cidade (a ponta da avenida da cruz): a altura dele decide se a rua da cidade chega, e com ela a frente
			int[] e = t.pontaDaCruz();
			p = PlantaDoTerminal.de(t, this.povoados, this.greide, this.plantaDaMetropole(m).esquina(e[0], e[1]));
		}
		Optional<PlantaDoTerminal> antes = this.terminais.putIfAbsent(m.semente(), Optional.ofNullable(p));
		return antes != null ? antes.orElse(null) : p;
	}

	/**
	 * A rua da cidade até o terminal (E→J): da ponta da avenida da cruz (E, na altura da planta da metrópole) até J (H − 1), se
	 * a subida cabe (1 em 3 nos 24 blocos); senão, null (o terminal fica atrás do barranco). Pede a planta da metrópole.
	 */
	public Trecho acessoDoTerminal(Povoado m) {
		Optional<Trecho> guardado = this.acessosDosTerminais.get(m.semente());
		if (guardado != null) {
			return guardado.orElse(null);
		}
		Trecho acesso = null;
		PlantaDoTerminal t = this.plantaDoTerminal(m);
		if (t != null && t.noJ() != null) {
			int[] e = t.terminal().pontaDaCruz();
			Povoado noE = this.plantaDaMetropole(m).esquina(e[0], e[1]);
			if (noE != null && Math.abs(this.greide.alturaDoNo(noE) - this.greide.alturaDoNo(t.noJ())) <= PlantaDoTerminal.SUBIDA_DA_RUA_DA_CIDADE) {
				acesso = Povoados.rua(noE, t.noJ());
			}
		}
		Optional<Trecho> antes = this.acessosDosTerminais.putIfAbsent(m.semente(), Optional.ofNullable(acesso));
		return antes != null ? antes.orElse(null) : acesso;
	}

	/** As plantas dos terminais com alguma reserva a até 'folga' do retângulo. */
	public List<PlantaDoTerminal> terminaisPerto(int x0, int z0, int x1, int z1, double folga) {
		List<PlantaDoTerminal> saida = new ArrayList<>();
		for (Terminais.Terminal t : this.ferrovias.terminaisPerto(x0, z0, x1, z1, folga)) {
			PlantaDoTerminal p = this.plantaDoTerminal(t.metropole());
			if (p != null) {
				saida.add(p);
			}
		}
		return saida;
	}

	/** A planta da estação da vila (nível 2), feita uma vez e guardada; null sem estação (ou se ela não coube no chão). */
	public PlantaDaEstacao plantaDaEstacao(Povoado vila) {
		Optional<PlantaDaEstacao> guardada = this.estacoes.get(vila.semente());
		if (guardada != null) {
			return guardada.orElse(null);
		}
		Estacoes.Estacao e = this.ferrovias.estacoes().candidata(vila);
		PlantaDaEstacao p = null;
		if (e != null) {
			int[] ponta = e.bloco(e.sE(), e.tE());
			Povoado noE = this.planta(vila).esquina(ponta[0], ponta[1]);
			p = PlantaDaEstacao.de(e, this.povoados, this.greide, this.perfilDoTrilho, noE);
			if (!p.existe()) {
				p = null;
			}
		}
		Optional<PlantaDaEstacao> antes = this.estacoes.putIfAbsent(vila.semente(), Optional.ofNullable(p));
		return antes != null ? antes.orElse(null) : p;
	}

	/** As plantas das estações com alguma reserva a até 'folga' do retângulo. */
	public List<PlantaDaEstacao> estacoesPerto(int x0, int z0, int x1, int z1, double folga) {
		List<PlantaDaEstacao> saida = new ArrayList<>();
		for (Estacoes.Estacao e : this.ferrovias.estacoes().candidatasPerto(x0, z0, x1, z1, folga)) {
			PlantaDaEstacao p = this.plantaDaEstacao(e.vila());
			if (p != null) {
				saida.add(p);
			}
		}
		return saida;
	}

	/**
	 * O pedaço de pé da rodovia ({de, até}, em estações), para quem está no retângulo: a rodovia que chega
	 * numa metrópole termina na primeira rua dela (M3c3). Null: o trecho inteiro (a rua, ou a rodovia longe
	 * das metrópoles).
	 */
	public double[] faixaConstruida(Trecho t, int x0, int z0, int x1, int z1) {
		if (t.rua()) {
			return null;
		}
		double[] faixa = null;
		for (Povoado ponta : new Povoado[] {t.a(), t.b()}) {
			if (ponta.tipo() != Povoados.Tipo.METROPOLE || !encosta(ponta, x0, z0, x1, z1, ALCANCE + 16)) {
				continue;
			}
			double[] daqui = this.plantaDaMetropole(ponta).rodoviaConstruida(t);
			if (daqui != null) {
				faixa = faixa == null ? daqui : new double[] {Math.max(faixa[0], daqui[0]), Math.min(faixa[1], daqui[1])};
			}
		}
		return faixa;
	}

	/** As plantas das metrópoles cujo círculo (alargado de 'folga') encosta no retângulo. */
	public List<PlantaDaMetropole> metropolesPerto(int x0, int z0, int x1, int z1, double folga) {
		List<PlantaDaMetropole> perto = new ArrayList<>();
		for (Povoado metro : this.perto(Povoados.Tipo.METROPOLE, x0, z0, x1, z1, folga)) {
			perto.add(this.plantaDaMetropole(metro));
		}
		return perto;
	}

	/**
	 * O retângulo [x0, x1] × [z0, z1] encosta no CHÃO APLAINADO de alguma metrópole (o círculo dela mais PlantaDaMetropole.FORA_DO_CHAO: onde
	 * a Terraplenagem mexe, mais 1: ela mede do meio da coluna, e o encosta, do canto)? Só os povoados, sem a planta (barato): o
	 * TerrenoReservado da Terra pergunta em cada cratera e cada espinho do leito seco (11/10/2026).
	 */
	public boolean chaoDeMetropoleEncosta(int x0, int z0, int x1, int z1) {
		return !this.perto(Povoados.Tipo.METROPOLE, x0, z0, x1, z1, PlantaDaMetropole.FORA_DO_CHAO + 1).isEmpty();
	}

	/** O círculo do povoado, alargado de 'folga', encosta no retângulo? */
	private static boolean encosta(Povoado no, int x0, int z0, int x1, int z1, double folga) {
		double dx = Math.max(0, Math.max(x0 - no.x(), no.x() - x1));
		double dz = Math.max(0, Math.max(z0 - no.z(), no.z() - z1));
		return Math.hypot(dx, dz) <= no.raio() + folga;
	}

	/** As vilas cujo círculo (alargado de 'folga') encosta no retângulo. */
	private List<Povoado> vilasPerto(int x0, int z0, int x1, int z1, double folga) {
		return this.perto(Povoados.Tipo.VILA, x0, z0, x1, z1, folga);
	}

	/** Os povoados do tipo (vila ou metrópole) cujo círculo (alargado de 'folga') encosta no retângulo. */
	private List<Povoado> perto(Povoados.Tipo tipo, int x0, int z0, int x1, int z1, double folga) {
		List<Povoado> perto = new ArrayList<>();
		for (Povoado no : this.povoados.nosPerto((x0 + x1) / 2, (z0 + z1) / 2, 1)) {
			if (no.tipo() == tipo && encosta(no, x0, z0, x1, z1, folga)) {
				perto.add(no);
			}
		}
		return perto;
	}

	/** A planta da vila, feita uma vez e guardada. */
	public PlantaDaVila planta(Povoado vila) {
		return this.vilas.guardar(vila.semente(), () -> this.comAParte3(() -> PlantaDaVila.de(vila, this.povoados, this.greide,
				this.rodoviasDaCidade(vila), this.estilosEm.em(vila.x(), vila.z()), this.comercio)));
	}

	/**
	 * A planta da metrópole (M3c3), feita uma vez e guardada. Desde o M4A2h (10/10/2026), com o sítio do aeroporto da cidade e as regras da
	 * queda (a chave do mundo): o sítio e as rodovias são pedidos antes, fora da conta, e a queda é calculada dentro da planta, sem tocar outro
	 * guardado (o contrato das threads do GuardadoPorBytes: a conta de uma planta nunca pede outra planta).
	 */
	public PlantaDaMetropole plantaDaMetropole(Povoado metro) {
		PlantaDaMetropole guardada = this.metropoles.get(metro.semente());
		if (guardada != null) {
			return guardada;
		}
		Aeroportos.Sitio sitio = this.aeroportos.aeroportos().sitio(metro);
		List<Trecho> rodovias = this.rodoviasDaCidade(metro);
		return this.metropoles.guardar(metro.semente(), () -> PlantaDaMetropole.de(metro, this.povoados, this.greide, rodovias,
				this.estilosEm.em(metro.x(), metro.z()), sitio, this.regrasDaQueda, this.comercio));
	}

	/**
	 * As rodovias que passam perto da vila ou da metrópole (até raio + 32 do centro) e, na metrópole com aeroporto, o acesso
	 * dele (M4A1d) por último: termina na primeira rua, como as rodovias (a planta do aeroporto não pede a da metrópole:
	 * crítica 3.3). A mesma lista para a planta, o mobiliário (sinalizacao) e as duas rodas da calçada (o NaCalcada, no mod
	 * dos carros): as três não se desencontram.
	 */
	public List<Trecho> rodoviasDaCidade(Povoado cidade) {
		int r = cidade.raio() + 32;
		List<Trecho> rede = this.povoados.trechosPerto(cidade.x() - r, cidade.z() - r, cidade.x() + r, cidade.z() + r, 0);
		Trecho acesso = cidade.tipo() == Povoados.Tipo.METROPOLE ? this.aeroportos.acesso(cidade) : null;
		if (acesso == null) {
			return rede;
		}
		List<Trecho> juntas = new ArrayList<>(rede);
		juntas.add(acesso);
		return juntas;
	}

	/**
	 * O prédio desenhado inteiro, com o estrago (Arquiteto), feito uma vez e guardado. Desde o M4A2h-b (10/10/2026), com o que a queda de
	 * avião dentro da metrópole fez nele (o corte, o fogo, o bairro queimado): achado AQUI, antes da conta guardada (a crítica do M4A2h, o
	 * risco do "desenho decidido por quem pede primeiro"), e não passado por quem chama: as 13 chamadas (a Construcao, as vagas, as
	 * paleteiras, os aviões, as máquinas, o dev) recebem o mesmo Volume, peça quem pedir primeiro. O guardado refeito depois de a lista
	 * recomeçar sai igual.
	 */
	public Volume volume(Predio p, List<Explosao> explosoes) {
		Volume guardado = this.volumes.get(p.semente());
		if (guardado != null) {
			return guardado;
		}
		// fora da conta dos volumes: a queda lê a planta da metrópole, que é outro guardado (a conta só faz o desenho, puro)
		Arquiteto.NaQueda queda = this.naQueda(p);
		return this.volumes.guardar(p.semente(), () -> this.comAParte3(() -> Arquiteto.projetar(p, explosoes, queda)));
	}

	/**
	 * Os guardados por bytes deste mundo, na ordem em que se esvaziam sem soltar os de depois (os volumes e as sinalizações leem as plantas):
	 * as medidas e as provas da B1 (o PesoDosGuardadosTest, o OrcamentoDosGuardadosTest, o RuaVelhaDoBloqueioTest). Para ler e para os
	 * testes; o jogo nunca esvazia um guardado à mão.
	 */
	public List<GuardadoPorBytes<Long, ?>> guardadosPorBytes() {
		return List.of(this.volumes, this.bloqueiosDasCidades, this.sinaisDasCidades, this.sinaisDasRodovias, this.vilas, this.ruinas,
				this.postos, this.metropoles);
	}

	/**
	 * O que a queda de avião dentro da metrópole faz no prédio (M4A2h-b), ou null: a metrópole cujo círculo tem o meio do lote, o dado "tem
	 * queda" dela (o nível 0, sem pedir a planta), e só então a queda da planta (o queda(): null nas outras 19 de cada 20 e na sem lugar).
	 */
	public Arquiteto.NaQueda naQueda(Predio p) {
		int x = (p.x0() + p.x1()) / 2;
		int z = (p.z0() + p.z1()) / 2;
		for (Povoado m : this.perto(Povoados.Tipo.METROPOLE, x, z, x, z, 0)) {
			if (QuedaNaMetropole.tem(this.povoados, m, this.regrasDaQueda)) {
				Arquiteto.NaQueda q = Arquiteto.naQueda(this.plantaDaMetropole(m).queda(), p);
				if (q != null) {
					return q;
				}
			}
		}
		return null;
	}

	/** A planta da ruína, feita uma vez e guardada. */
	public PlantaDaRuina plantaDaRuina(Povoado ruina) {
		return this.ruinas.guardar(ruina.semente(), () -> {
			int r = ruina.raio() + 32;
			List<Trecho> rodovias = new ArrayList<>(this.povoados.trechosPerto(ruina.x() - r, ruina.z() - r, ruina.x() + r, ruina.z() + r, 0));
			rodovias.addAll(this.aeroportos.acessosPerto(ruina.x() - r, ruina.z() - r, ruina.x() + r, ruina.z() + r, 0));
			return PlantaDaRuina.de(ruina, this.povoados, this.greide, rodovias, this.estilosEm.em(ruina.x(), ruina.z()),
					this.ferroviaNoChao.fonteDeTrilhos());
		});
	}

	/** O mobiliário das ruas de uma vila ou metrópole (Sinalizacao), feito uma vez e guardado. */
	public Sinalizacao sinalizacao(Povoado cidade) {
		return this.sinaisDasCidades.guardar(cidade.semente(), () -> {
			List<Trecho> perto = this.rodoviasDaCidade(cidade);
			return this.comAParte3(() -> cidade.tipo() == Povoados.Tipo.METROPOLE
					? Sinalizacao.daMetropole(this.plantaDaMetropole(cidade), this.povoados, this.greide, this.desgaste, perto)
					: Sinalizacao.daVila(this.planta(cidade), this.povoados, this.greide, this.desgaste, perto));
		});
	}

	/**
	 * Os bloqueios policiais da vila ou da metrópole (M4A3, Bloqueios), feitos uma vez e guardados. A sinalização e a planta são pedidas
	 * antes, fora da conta (o get, a conta e o guardarSeNaoTem: duas threads podem fazer a mesma conta, e as duas recebem o que ficou).
	 */
	public Bloqueios bloqueios(Povoado cidade) {
		if (!this.m4a3) {
			return Bloqueios.NENHUM;
		}
		Bloqueios guardados = this.bloqueiosDasCidades.get(cidade.semente());
		if (guardados != null) {
			return guardados;
		}
		Sinalizacao sinal = this.sinalizacao(cidade);
		Bloqueios novos = cidade.tipo() == Povoados.Tipo.METROPOLE
				? Bloqueios.daMetropole(this.plantaDaMetropole(cidade), sinal, this.povoados, this.greide, this.desgaste)
				: Bloqueios.daVila(this.planta(cidade), sinal, this.povoados, this.greide, this.desgaste);
		return this.bloqueiosDasCidades.guardarSeNaoTem(cidade.semente(), novos);
	}

	/** Os bloqueios das vilas e metrópoles perto do retângulo (o círculo mais 24) com alguma peça nele. */
	public List<Bloqueios.Bloqueio> bloqueiosPerto(int x0, int z0, int x1, int z1) {
		List<Bloqueios.Bloqueio> perto = new ArrayList<>();
		List<Povoado> cidades = new ArrayList<>(this.vilasPerto(x0, z0, x1, z1, 24));
		cidades.addAll(this.perto(Povoados.Tipo.METROPOLE, x0, z0, x1, z1, 24));
		for (Povoado c : cidades) {
			for (Bloqueios.Bloqueio b : this.bloqueios(c).lista()) {
				boolean dentro = false;
				for (Sinalizacao.Bloco k : b.blocos()) {
					dentro |= k.x() >= x0 && k.x() <= x1 && k.z() >= z0 && k.z() <= z1;
				}
				if (dentro) {
					perto.add(b);
				}
			}
		}
		return perto;
	}

	/** Os bloqueios das vilas e metrópoles cujo círculo (mais 'folga') encosta no retângulo (o mod Carros: as viaturas; o /dd). */
	public List<Bloqueios.Bloqueio> bloqueiosDasCidadesPerto(int x0, int z0, int x1, int z1, double folga) {
		List<Bloqueios.Bloqueio> perto = new ArrayList<>();
		List<Povoado> cidades = new ArrayList<>(this.vilasPerto(x0, z0, x1, z1, folga));
		cidades.addAll(this.perto(Povoados.Tipo.METROPOLE, x0, z0, x1, z1, folga));
		for (Povoado c : cidades) {
			perto.addAll(this.bloqueios(c).lista());
		}
		return perto;
	}

	/**
	 * As reservas dos bloqueios no trecho (a rua da cidade dona dele; vazio na rodovia): {estação de, até, lado de, até}, para a Frota
	 * descartar o carro que encostaria nelas.
	 */
	public List<double[]> reservasDosBloqueios(Trecho t) {
		if (!t.rua() || !this.m4a3) {
			return List.of();
		}
		for (Povoado no : this.povoados.nosPerto(t.a().x(), t.a().z(), 1)) {
			if ((no.tipo() == Povoados.Tipo.VILA || no.tipo() == Povoados.Tipo.METROPOLE) && no.distancia(t.a().x(), t.a().z()) <= no.raio() + 8) {
				if (this.sinalizacao(no).temARua(t)) {
					return this.bloqueios(no).reservas(t);
				}
			}
		}
		return List.of();
	}

	/**
	 * As placas da rodovia (Sinalizacao.daRodovia), feitas uma vez e guardadas. Não pede a planta da
	 * metrópole da ponta (seria calculada longe dela, a até 4 km): a PARE do fim da rodovia é da metrópole.
	 */
	public Sinalizacao sinalizacaoDaRodovia(Trecho rodovia) {
		return this.sinaisDasRodovias.guardar(rodovia.semente(), () -> {
			// as placas longe das passagens, e as reservas da cancela junto das do mobiliário (M4A1a: só geometria)
			PassagensDaRodovia p = this.ferroviaNoChao.passagens(rodovia);
			return Sinalizacao.daRodovia(rodovia, this.povoados, this.greide, this.desgaste, this.plantaDaRodovia(rodovia).predios(), p.evitar(),
					p.reservas());
		});
	}

	/**
	 * O mobiliário que pode ter algo no retângulo: o das vilas e metrópoles cujo círculo (mais 24) encosta
	 * nele e o das rodovias de 'trechos' (as que passam perto dele: trechosPerto).
	 */
	public List<Sinalizacao> sinalizacoesPerto(int x0, int z0, int x1, int z1, List<Trecho> trechos) {
		List<Sinalizacao> perto = new ArrayList<>();
		for (Povoado vila : this.vilasPerto(x0, z0, x1, z1, 24)) {
			perto.add(this.sinalizacao(vila));
		}
		for (Povoado metro : this.perto(Povoados.Tipo.METROPOLE, x0, z0, x1, z1, 24)) {
			perto.add(this.sinalizacao(metro));
		}
		for (Trecho t : trechos) {
			if (!t.rua()) {
				perto.add(this.sinalizacaoDaRodovia(t));
			}
		}
		return perto;
	}

	/** Como sinalizacoesPerto, achando as rodovias do retângulo. */
	public List<Sinalizacao> sinalizacoesPerto(int x0, int z0, int x1, int z1) {
		return this.sinalizacoesPerto(x0, z0, x1, z1, this.trechosPerto(x0, z0, x1, z1));
	}

	/**
	 * O mobiliário de onde fica o trecho (para o mod dos carros: os pontos de ônibus e as reservas): o da
	 * rodovia, ou o da cidade que tem a rua; null se a rua não é de nenhuma cidade daqui.
	 */
	public Sinalizacao sinalizacaoDe(Trecho t) {
		if (!t.rua()) {
			return this.sinalizacaoDaRodovia(t);
		}
		for (Povoado no : this.povoados.nosPerto(t.a().x(), t.a().z(), 1)) {
			if ((no.tipo() == Povoados.Tipo.VILA || no.tipo() == Povoados.Tipo.METROPOLE) && no.distancia(t.a().x(), t.a().z()) <= no.raio() + 8) {
				Sinalizacao s = this.sinalizacao(no);
				if (s.temARua(t)) {
					return s;
				}
			}
		}
		return null;
	}

	/** A planta da rodovia (os postos da beira dela), feita uma vez e guardada. */
	public PlantaDaRodovia plantaDaRodovia(Trecho rodovia) {
		return this.postos.guardar(rodovia.semente(),
				() -> PlantaDaRodovia.de(rodovia, this.povoados, this.greide, this.desgaste, this.ferroviaNoChao.fonteDeTrilhos()));
	}

	/**
	 * As plantas (de vila, de ruína e de rodovia) com algo a até 40 blocos do retângulo: os prédios, as
	 * explosões e o entulho que elas espalham (até 1,7 raio, raio de no máximo 16). O posto vai até uns
	 * 50 blocos do meio da pista.
	 */
	public List<Planta> plantasPerto(int x0, int z0, int x1, int z1) {
		List<Planta> perto = new ArrayList<>();
		for (Trecho t : this.trechosPerto(x0 - 45, z0 - 45, x1 + 45, z1 + 45)) {
			if (!t.rua()) {
				PlantaDaRodovia planta = this.plantaDaRodovia(t);
				if (!planta.predios().isEmpty()) {
					perto.add(planta);
				}
			}
		}
		for (Povoado vila : this.vilasPerto(x0, z0, x1, z1, 40)) {
			perto.add(this.planta(vila));
		}
		for (Povoado metro : this.perto(Povoados.Tipo.METROPOLE, x0, z0, x1, z1, 40)) {
			perto.add(this.plantaDaMetropole(metro));
		}
		// os prédios dos aeroportos (M4A1d); a ruína que cairia na cerca (mais a mistura do chão) não nasce
		perto.addAll(this.aeroportos.perto(x0, z0, x1, z1, 40));
		// o terminal de carga e as estações (M4A1b)
		perto.addAll(this.terminaisPerto(x0, z0, x1, z1, 40));
		perto.addAll(this.estacoesPerto(x0, z0, x1, z1, 40));
		// o hangarzinho das pistas de terra (M4A2g)
		perto.addAll(this.pistas.perto(x0, z0, x1, z1, 40));
		// o presídio fora da cidade (16/10/2026): o prédio do sítio inteiro; ninguém nasce em cima dele (o sítio lê todos)
		perto.addAll(this.presidios().perto(x0, z0, x1, z1, 40));
		int folga = 34 + 40;
		for (int cx = Math.floorDiv(x0 - folga, Povoados.CELULA_RUINA); cx <= Math.floorDiv(x1 + folga, Povoados.CELULA_RUINA); cx++) {
			for (int cz = Math.floorDiv(z0 - folga, Povoados.CELULA_RUINA); cz <= Math.floorDiv(z1 + folga, Povoados.CELULA_RUINA); cz++) {
				Povoado ruina = this.povoados.ruinaDaCelula(cx, cz);
				if (ruina == null) {
					continue;
				}
				double dx = Math.max(0, Math.max(x0 - ruina.x(), ruina.x() - x1));
				double dz = Math.max(0, Math.max(z0 - ruina.z(), ruina.z() - z1));
				if (Math.hypot(dx, dz) <= ruina.raio() + 40 && !this.aeroportos.cobre(ruina.x(), ruina.z(), ruina.raio() + 45, Aeroportos.MISTURA)) {
					perto.add(this.plantaDaRuina(ruina));
				}
			}
		}
		return perto;
	}

	private List<Trecho> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<Trecho> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<Trecho> rede = this.povoados.trechosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, ALCANCE + Povoados.PASSO);
		// os acessos dos aeroportos (M4A1d): rodovias como as da rede, com a altura da porta presa pela planta do aeroporto
		List<Trecho> acessos = this.aeroportos.acessosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, ALCANCE + Povoados.PASSO);
		List<Trecho> lista;
		if (acessos.isEmpty()) {
			lista = List.copyOf(rede);
		} else {
			List<Trecho> juntas = new ArrayList<>(rede);
			juntas.addAll(acessos);
			lista = List.copyOf(juntas);
		}
		synchronized (this.porRegiao) {
			this.porRegiao.put(chave, lista);
		}
		return lista;
	}
}
