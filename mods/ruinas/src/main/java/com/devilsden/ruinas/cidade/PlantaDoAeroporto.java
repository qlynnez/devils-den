package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.JuntasDoPoste;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Classe;
import com.devilsden.ruinas.povoado.Aeroportos.Medidas;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais;

/**
 * A PLANTA DO AEROPORTO (M4A1d; o desenho do estudo de 06/10/2026, proposta do agente; o pedido do dono em
 * [[transportes-m4a1]]): tudo o que fica dentro da cerca, numa conta pura feita uma vez por aeroporto e guardada
 * (Rodovias, AeroportosDoMundo). O sítio (Aeroportos) diz onde; aqui:
 * - o CHÃO num nível só, H (a mediana do chão cru numa grade de 64 dentro da cerca), que volta ao natural em MISTURA blocos
 *   fora dela (alvo); a superfície de cada coluna (superficie): a pista com as pinturas (a borda, o "piano" da cabeceira,
 *   os dois dígitos do rumo, o eixo tracejado, o ponto de mira; só números, nenhuma letra), o acostamento, a área de
 *   parada com os chevrons, as saídas com a marca de espera, a taxiway com o eixo amarelo, o pátio com as posições (a
 *   linha de entrada, a barra de parada, o número da posição) e a faixa de serviço, os pátios dos hangares e a terra; as
 *   juntas das placas de concreto a cada 5 blocos; o estrago (o rachado, a tinta apagada, os buracos; as DUNAS de areia
 *   que atravessam a pista, mais no deserto) e as CRATERAS (a fileira do bombardeio na pista, as avulsas, a grande);
 * - os PRÉDIOS (a Construcao de sempre): o terminal, a torre de controle, os hangares (e os hangarzinhos), a carga (o
 *   galpão), os bombeiros, os tanques e os estacionamentos (os carros entram pela Vagas), e as EXPLOSÕES deles (o terminal
 *   bombardeado, o hangar desabado, a torre partida);
 * - as RUAS do lado da cidade (a entrada, o meio-fio do terminal e a rua de serviço: RUAs entre nós com a altura presa
 *   em H, como as da vila) e o ACESSO (a rodovia da porta até a cidade: o nó da porta fica preso em H aqui, antes de o
 *   trecho sair desta planta; crítica 3.2);
 * - a CERCA de alambrado (com os trechos sem painel, os tocos e os rombos) e a MOBÍLIA: os mastros de luz do pátio, as
 *   luzes de borda da pista, as birutas, as luzes de aproximação (dentro e fora da cerca) e os tambores do pátio (os
 *   equipamentos de solo, o caminhão da escada, o trator e as carretas de bagagem, são veículos do mod Carros desde o ajuste
 *   do M4A1, 07/10/2026: ele lê as posições, patio e chaoLivre daqui); as PEÇAS dos postes dela (pecas: a coroa do mastro
 *   com as luminárias penduradas nos braços, o toco com as lascas, o caído no chão; as juntas em toda parte, 07/10/2026);
 * - os LUGARES DE AVIÃO para o M4A2 (as posições, os hangares, a pista, a taxiway, fora da pista e, desde o M4A2e1, a aviação
 *   geral na frente de cada hangarzinho), e onde para o nariz do avião da posição (paradaDoNariz: a planta, e não o mod Carros,
 *   faz a conta; a crítica do M4A2, 21);
 * - o ACIDENTE de avião (M4A2e1, 08/10/2026; o plano do M4A2, 5 e 8.3, com a crítica, 6, 7, 8 e 14): em 30% dos regionais e 40%
 *   dos internacionais, a saída pelo fim da pista, a queda antes dela ou o acidente na pista; o CORREDOR dele (o caminho alargado
 *   da meia largura do porte), o fogo (o centro e o raio: o fogo do acidente é daqui; o das outras cenas, do mod Carros), as
 *   luzes do caminho quebradas, sumidas ou caídas, o rombo na cerca, o SULCO na terra, o risco e a FULIGEM no pavimento, o
 *   chão queimado (marca), o corredor fora da cerca aplainado em H até no máximo 60 dela (alvo, noChao), e o chão que os
 *   destroços podem usar nas duas hipóteses de bioma (chaoDoDestroco, firmeParaDestroco).
 *
 * As coordenadas da planta são as do sítio: u ao longo da pista, v positivo para a cidade. Tudo sai da semente do
 * aeroporto (Aeroportos.semente) nos canais de Aeroportos.CANAIS, e dos ruídos de coluna (o dado nas coordenadas): o
 * mesmo aeroporto em qualquer chunk, gere-se primeiro o que for (PlantaDoAeroportoTest).
 */
public final class PlantaDoAeroporto implements Planta {
	/** O material de baixo da coluna. */
	public enum Base { TERRA, ASFALTO, PLACA }

	/** A pintura da coluna: a tinta inteira (o bloco pintado) ou a faixa fina do eixo, ao longo de X ou de Z. */
	public enum Tinta { NENHUMA, BRANCA, AMARELA, FAIXA_EM_X, FAIXA_EM_Z }

	/**
	 * O que vai no topo de uma coluna de dentro da cerca: a base, a tinta (já sem a apagada), as juntas, o estrago e, desde o
	 * M4A2e1, a fuligem do acidente (o chão queimado: o concreto_queimado no pavimento, o chao_queimado na terra; sem tinta nem
	 * buraco).
	 */
	public record Superficie(Base base, Tinta tinta, int junta, boolean rachado, boolean buraco, boolean fuligem) {
		/** A junta da placa ao longo de X (uma linha de z constante) e ao longo de Z. */
		public static final int JUNTA_X = 1;
		public static final int JUNTA_Z = 2;

		/** A superfície sem a fuligem (a de antes do M4A2e1). */
		public Superficie(Base base, Tinta tinta, int junta, boolean rachado, boolean buraco) {
			this(base, tinta, junta, rachado, buraco, false);
		}

		public boolean pavimento() {
			return this.base != Base.TERRA;
		}
	}

	/**
	 * A mobília: os mastros de luz do pátio, os de aproximação, as luzes de borda, as birutas e os tambores. (A carreta de bagagem
	 * e a escada de embarque de 1 bloco saíram no ajuste do M4A1, 07/10/2026: são veículos do mod Carros, NoAeroporto.)
	 */
	public enum Coisa { MASTRO, APROXIMACAO, LUZ, BIRUTA, TAMBOR, PNEUS }

	/**
	 * Um objeto da mobília na coluna (x, z): a altura (do mastro), o estado (0 inteiro; o mastro 1 toco e 2 caído; a luz 1
	 * quebrada; a biruta 1 rasgada, 2 sem o pano e 3 caída; o tambor 1 virado; a de aproximação 1 quebrada e, no caminho do
	 * acidente (M4A2e1), 2 caída, só dentro da cerca), o rumo (0 norte,
	 * 1 leste, 2 sul, 3 oeste: para onde a biruta aponta, para onde o mastro caiu; no mastro inteiro, o eixo da barra de cima
	 * da coroa; no partido, para onde as lascas do toco olham), se fica fora da cerca (no chão natural), no caído (o mastro e
	 * a biruta), quantas colunas ele ocupa deitado além do toco (contando a luminária na ponta do mastro; 0 no resto): a planta
	 * decide (deitar), e não o chunk que constrói cada pedaço; e o jeito (desde as juntas em toda parte, 07/10/2026; 0 no
	 * resto): no mastro inteiro, a coroa (o bit 0: as duas barras; os bits 1 a 4: a luminária k caiu, a abraçadeira vazia).
	 */
	public record Objeto(Coisa coisa, int x, int z, int altura, int estado, int rumo, boolean fora, int deitado, int jeito) {
		/**
		 * Quantas colunas o caído ocuparia deitado inteiro: o mastro, a altura (a última é a luminária); a biruta e a de aproximação
		 * caída (o acidente, M4A2e1), o poste sem o toco.
		 */
		public int inteiro() {
			if (this.coisa == Coisa.MASTRO && this.estado == 2) {
				return this.altura;
			}
			if (this.coisa == Coisa.APROXIMACAO && this.estado == 2) {
				return this.altura - 1;
			}
			return this.coisa == Coisa.BIRUTA && this.estado == 3 ? this.altura - 1 : 0;
		}
	}

	/**
	 * Uma coluna da cerca: a altura do poste (0: nenhum), a do painel de alambrado (0: nenhum), se o painel corre em X e, no
	 * trecho só com os tocos, o rumo das lascas do toco (de 0 a 3; -1 no poste inteiro: as juntas em toda parte, 07/10/2026,
	 * o poste partido com as lascas, e não cortado reto).
	 */
	public record Cerca(int poste, int painel, boolean emX, int lascas) {
		public Cerca(int poste, int painel, boolean emX) {
			this(poste, painel, emX, -1);
		}

		/** O poste é o toco partido (o trecho só com os tocos)? */
		public boolean toco() {
			return this.lascas >= 0;
		}
	}

	/** Uma cratera (no mundo): o centro, o raio, a fundura e o tipo (0 a fileira do bombardeio, 1 avulsa, 2 a grande). */
	public record Cratera(double x, double z, double raio, double fundura, int tipo) {
	}

	/**
	 * Onde fica um lugar de avião (o M4A2). AVIACAO_GERAL (M4A2a, 08/10/2026; o plano do M4A2, 6.4): o lugar novo na frente de cada
	 * hangarzinho (o teco-teco amarrado), no fim (o NoAeroporto só lê a POSICAO); quem o põe na lista é a parte e1 (planejarLugares).
	 */
	public enum Onde { POSICAO, HANGAR, PISTA, TAXIWAY, FORA_DA_PISTA, AVIACAO_GERAL }

	/**
	 * Um ACIDENTE de avião (M4A2a: o registro do plano do M4A2, 6.4; quem o planeja é a parte e1, o planejarAcidente): o tipo (a
	 * saída pelo fim da pista, a queda antes dela, o acidente na pista), o primeiro toque (x, z, no mundo), a direção (o vetor de
	 * tamanho 1, no mundo), o comprimento do caminho (o CAMPO DE DESTROÇOS inteiro, do primeiro toque ao fim: o t de 0 a 1 do
	 * estudo da destruição, 5.2), a meia largura do CORREDOR (o caminho alargado dela para todo lado, a ponta redonda incluída: tudo
	 * do avião cabe nele), o centro e o raio do fogo (raio 0: sem fogo; o centro é, com fogo ou sem, o meio do DESTROÇO PRINCIPAL:
	 * o tonel da asa vai nele; na saída, o fim do caminho; na queda e na pista, de 75 a 95% dele, e o nariz mais à frente; no
	 * acidente na pista, na terra fora da pista, menos quando nenhum lado serve e o caminho fica reto nela), o porte do avião (o
	 * id da família no mod Carros: teco_teco, turboelice_regional, jato_regional, jato_medio ou jato_largo) e a cratera de onde
	 * começa (o índice nas crateras(), ou -1). (A definição do destroço principal ficou só esta na revisão de 08/10/2026: antes, o
	 * javadoc dizia também que o caminho ia só até o meio dele.)
	 */
	public record Acidente(TipoDeAcidente tipo, double x, double z, double dx, double dz, double comprimento, double meiaLargura, double fogoX,
			double fogoZ, double raioDoFogo, String porte, int cratera) {
	}

	/** O tipo do acidente (o plano do M4A2, 5): a saída pelo fim da pista, a queda antes da pista, o acidente na pista. */
	public enum TipoDeAcidente { SAIDA_DE_PISTA, QUEDA_ANTES, NA_PISTA }

	/**
	 * Um lugar de avião para o M4A2: o meio, o rumo do nariz (a convenção do Carro.rumo: 0 sul, 90 oeste; o vetor
	 * (−sen, cos)), o tamanho (o vão de asa que cabe, em blocos) e onde.
	 */
	public record Lugar(double x, double z, double rumo, int tamanho, Onde onde) {
	}

	/**
	 * A MARCA do acidente numa coluna (M4A2e1): o SULCO na terra (−1 ou −2: o fundo dele, tantos blocos abaixo do chão; +1: a terra
	 * jogada do lado, um bloco em cima do chão; 0: nada), a FULIGEM (o chão queimado: o concreto_queimado no pavimento e o
	 * chao_queimado na terra) e o RISCO no pavimento (o rachado do avião arrastado).
	 */
	public record Marca(int sulco, boolean fuligem, boolean riscado) {
	}

	/**
	 * O caminho do acidente na planta (u e v contínuos, com o meio da coluna (u, v) em (u, v)): do primeiro toque (u0, v0), na
	 * direção (du, dv) de tamanho 1, por 'comprimento' blocos; o CORREDOR é o caminho alargado de 'meiaLargura' para todo lado.
	 */
	record Caminho(double u0, double v0, double du, double dv, double comprimento, double meiaLargura) {
		/** A fração do caminho (sem limitar a 0..1) no pé da perpendicular de (u, v). */
		double t(double u, double v) {
			return ((u - this.u0) * this.du + (v - this.v0) * this.dv) / this.comprimento;
		}

		/** A distância (com sinal) de (u, v) até a reta do caminho. */
		double lado(double u, double v) {
			return (v - this.v0) * this.du - (u - this.u0) * this.dv;
		}

		/** A distância de (u, v) até o caminho (o segmento). */
		double distancia(double u, double v) {
			double t = Math.max(0, Math.min(1, this.t(u, v)));
			return Math.hypot(u - this.u(t), v - this.v(t));
		}

		double u(double t) {
			return this.u0 + this.du * this.comprimento * t;
		}

		double v(double t) {
			return this.v0 + this.dv * this.comprimento * t;
		}
	}

	// ------------------------------------------------------------------------------------- proposta do agente
	/** O estado do aeroporto (de 0 a 1) sai de ESTADO_MINIMO a ESTADO_MAXIMO; cada prédio varia ± VARIACAO em volta. */
	static final double ESTADO_MINIMO = 0.2;
	static final double ESTADO_MAXIMO = 0.7;
	static final double VARIACAO = 0.3;
	/** A pista de placas de concreto (o resto, de asfalto do bioma); a taxiway segue o material da pista nesta fração. */
	static final double CHANCE_PISTA_DE_PLACA = 0.6;
	static final double CHANCE_TAXI_IGUAL = 0.7;
	/** A taxiway inteira (o regional; o internacional, sempre). */
	static final double CHANCE_TAXI_INTEIRA = 0.6;
	/** A torre no regional (o internacional sempre tem). */
	static final double CHANCE_TORRE = 0.75;
	static final double CHANCE_HANGARZINHOS = 0.4;
	static final double CHANCE_CARGA_REGIONAL = 0.2;
	static final double CHANCE_CARGA_INTERNACIONAL = 0.7;
	static final double CHANCE_BOMBEIROS = 0.8;
	static final double CHANCE_TANQUES = 0.6;
	/** As pontes de embarque: o regional tem em 40%; o internacional, sempre (de 1 a 4, o desenho do terminal sorteia). */
	static final double CHANCE_PONTES_REGIONAL = 0.4;
	/** O estrago (por objeto): o hangar desabado, a torre partida, a fileira de crateras, a cratera grande. */
	static final double CHANCE_HANGAR_DESABADO = 0.3;
	static final double CHANCE_TORRE_PARTIDA = 0.12;
	static final double CHANCE_BOMBARDEIO = 0.7;
	static final double CHANCE_GRANDE = 0.2;
	/** As dunas: por faixa de 64 blocos ao longo da pista, no deserto e nos outros biomas. */
	static final double CHANCE_DUNA_NO_DESERTO = 0.5;
	static final double CHANCE_DUNA = 0.2;
	static final int FAIXA_DA_DUNA = 64;
	/** A cerca: os trechos de 8 sem painel e só com os tocos; os rombos. */
	static final double SEM_PAINEL = 0.15;
	static final double SO_TOCOS = 0.10;
	/** Os estados dos mastros (como os postes da Estrada): 35% inteiro, 25% toco, 20% caído, 20% sumido. */
	static final double[] ESTADOS_DO_MASTRO = {0.35, 0.6, 0.8};
	/**
	 * A coroa do mastro inteiro (as juntas em toda parte, 07/10/2026): as duas barras em cruz (4 luminárias), senão uma (2); e
	 * cada luminária caída (a abraçadeira fica vazia). Antes eram 3 luminárias soltas em volta do alto (uma sempre faltando).
	 */
	static final double CHANCE_DUAS_BARRAS = 0.55;
	static final double CHANCE_LUMINARIA_CAIDA = 0.25;
	/** A grade da altura H: o chão cru medido a cada GRADE blocos dentro da cerca. */
	static final int GRADE = 64;
	/** O nariz do avião da posição para na barra de parada, a tantos blocos antes do terminal (a pintura e a paradaDoNariz). */
	public static final int BARRA_DE_PARADA = 12;

	// --------------------------------------------- o acidente e a aviação geral (M4A2e1, 08/10/2026; proposta do agente)
	/** Os aeroportos com um acidente (o plano do M4A2, 5). */
	static final double CHANCE_ACIDENTE_REGIONAL = 0.3;
	static final double CHANCE_ACIDENTE_INTERNACIONAL = 0.4;
	/** Os tipos, acumulados: a saída pelo fim da pista 35%, a queda antes dela 25%, o acidente na pista 40%. */
	static final double[] TIPOS_DE_ACIDENTE = {0.35, 0.6};
	/** O acidente na pista começa numa cratera da fileira (onde ela existe) nesta fração. */
	static final double CHANCE_NA_CRATERA = 0.5;
	/** O acidente na pista sai dela no desvio de até 30 graus (o seno). */
	static final double MAIOR_DESVIO = 0.5;
	/** O fogo, por tipo (na ordem do TipoDeAcidente: a saída, a queda, na pista). */
	static final double[] FOGO_DO_TIPO = {0.15, 0.6, 0.35};
	/**
	 * Os portes (o id da família no mod Carros; a planta não lê o mod Carros, só dá o nome), a meia largura do corredor de cada
	 * um (a maior das metades da envergadura e do comprimento, mais 2) e o caminho da queda e do acidente na pista (blocos).
	 */
	static final String[] PORTES = {"teco_teco", "turboelice_regional", "jato_regional", "jato_medio", "jato_largo"};
	static final double[] MEIA_LARGURA_DO_PORTE = {8, 16, 20, 24, 36};
	static final double[][] CAMINHO_DO_PORTE = {{30, 70}, {100, 200}, {120, 240}, {120, 260}, {160, 300}};
	/**
	 * As chances acumuladas dos portes: no regional, o teco-teco 15% (a crítica do M4A2, 10), o turbo-hélice 34%, o jato regional
	 * 25% e o médio 26%; no internacional, o médio e o largo, meio a meio (o plano, 5).
	 */
	static final double[] PORTES_NO_REGIONAL = {0.15, 0.49, 0.74, 1.0, 1.0};
	static final double[] PORTES_NO_INTERNACIONAL = {0, 0, 0, 0.5, 1.0};
	/**
	 * O corredor fora da cerca (a crítica do M4A2, 7): o núcleo (o chão em H) e a borda (a volta ao chão de antes, de
	 * BORDA_DO_CORREDOR blocos) ficam a no máximo ALEM_DA_CERCA da cerca. Na ponta de fora do núcleo, o chão cru fica a no máximo
	 * DESNIVEL_DO_CORREDOR de H; senão, o caminho não sai da cerca.
	 */
	public static final int ALEM_DA_CERCA = 60;
	static final int BORDA_DO_CORREDOR = 12;
	static final int DESNIVEL_DO_CORREDOR = 10;
	/** O caminho fica isto aquém dos limites do corredor (a conferência, numa grade de 2, os põe 1 bloco para dentro e alarga o núcleo de 1,5). */
	static final int FOLGA_DO_CORREDOR = 3;
	/** O que fica fora da cerca no corredor (como as luzes de aproximação) fica a pelo menos isto da rodovia, do trilho, da reserva e do povoado. */
	static final int LONGE_DO_CORREDOR = 16;
	/** As luzes no caminho: a de borda some nesta fração (o resto quebra); a de aproximação some, quebra ou cai (acumulados). */
	static final double LUZ_SUMIDA_NO_ACIDENTE = 0.4;
	static final double[] APROXIMACAO_NO_ACIDENTE = {0.35, 0.7};
	/** A aviação geral: o nariz para o hangarzinho nesta fração (o resto, para a taxiway), girado até ± isto (graus). */
	static final double AVIACAO_GERAL_DE_FRENTE = 0.5;
	static final double GIRO_DA_AVIACAO_GERAL = 12;
	/** O meio do lugar da aviação geral tem as colunas a até isto (em u e em v: 5 x 5) em chão firme e livre: o trem do teco-teco. */
	static final int MEIO_DA_AVIACAO = 2;
	/** O lugar de avião da pista, da taxiway e de fora da pista sai da lista se o avião dele (esta meia envergadura, ao menos) encosta no corredor. */
	static final double LONGE_DO_ACIDENTE = 20;
	/** O espaço entre os prédios das alas, ao longo de u. */
	static final int ENTRE_PREDIOS = 8;

	/** Os dígitos de 5 × 9 dos números da cabeceira (a linha 0 é o topo, longe da cabeceira). */
	static final String[][] DIGITO = {
			{".###.", "#...#", "#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."},
			{"..#..", ".##..", "#.#..", "..#..", "..#..", "..#..", "..#..", "..#..", "#####"},
			{".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#....", "#....", "#####"},
			{".###.", "#...#", "....#", "....#", "..##.", "....#", "....#", "#...#", ".###."},
			{"...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#.", "...#.", "...#."},
			{"#####", "#....", "#....", "####.", "....#", "....#", "....#", "#...#", ".###."},
			{".###.", "#....", "#....", "####.", "#...#", "#...#", "#...#", "#...#", ".###."},
			{"#####", "....#", "...#.", "...#.", "..#..", "..#..", ".#...", ".#...", ".#..."},
			{".###.", "#...#", "#...#", ".###.", "#...#", "#...#", "#...#", "#...#", ".###."},
			{".###.", "#...#", "#...#", "#...#", ".####", "....#", "....#", "....#", ".###."}};
	/** Os dígitos de 3 × 5 dos números das posições do pátio. */
	static final String[][] DIGITO_PEQUENO = {
			{"###", "#.#", "#.#", "#.#", "###"}, {".#.", "##.", ".#.", ".#.", "###"}, {"###", "..#", "###", "#..", "###"},
			{"###", "..#", "###", "..#", "###"}, {"#.#", "#.#", "###", "..#", "..#"}, {"###", "#..", "###", "..#", "###"},
			{"###", "#..", "###", "#.#", "###"}, {"###", "..#", "..#", "..#", "..#"}, {"###", "#.#", "###", "#.#", "###"},
			{"###", "#.#", "###", "..#", "###"}};

	private final Sitio sitio;
	private final Medidas md;
	private final Povoados povoados;
	private final Desgaste desgaste;
	private final int h;
	private final double estado;
	private final boolean pistaDePlaca;
	private final boolean taxiDePlaca;
	/** O número pintado na cabeceira de quem pousa para +u (no lado −u) e para −u. */
	private final int numeroMais;
	private final int numeroMenos;
	private final boolean taxiInteira;
	private int taxiU0;
	private int taxiU1;
	private int[] saidas;
	private int[] posicoes;
	private final List<int[]> patiosDosPredios = new ArrayList<>();
	private final List<int[]> lotes = new ArrayList<>();
	private final List<Predio> predios = new ArrayList<>();
	private final List<Explosao> explosoes = new ArrayList<>();
	private final List<Trecho> ruas = new ArrayList<>();
	/** A caixa {x0, z0, x1, z1} dos pontos de cada rua de dentro, na ordem das ruas (o pertoDeRua pula a rua longe). */
	private final List<double[]> caixasDasRuas = new ArrayList<>();
	private final Trecho acesso;
	private final List<Cratera> crateras = new ArrayList<>();
	private final List<Objeto> objetos = new ArrayList<>();
	private final List<Lugar> lugares = new ArrayList<>();
	private final int alturaDaCerca;
	private final int[][] rombos;
	private final int perimetro;
	/** Quantas medidas do chão cru a planta pediu (o custo, para o /dd aeroporto contar e o teste). */
	private int medidas;
	/**
	 * O acidente (M4A2e1; null: nenhum), o caminho dele na planta, o centro (u, v) e o raio do fogo, até onde vão o sulco e o risco
	 * (a fração do caminho), as meias larguras do sulco e do risco, onde o núcleo do corredor cruza a linha da cerca de uma ponta
	 * ({o u da linha, o menor v, o maior v}; null se não chega nela), o rasgo da cerca além disso (o teste o lê), e se o acidente
	 * sorteado não coube em lugar nenhum (o teste conta).
	 */
	private Acidente acidente;
	private Caminho caminho;
	private double fogoU;
	private double fogoV;
	private double raioDoFogo;
	private double sulcoAte;
	private double riscoAte;
	private double meiaDoSulco;
	private double meiaDoRisco;
	private int[] travessia;
	int rasgo;
	boolean acidenteRecusado;

	private PlantaDoAeroporto(Sitio sitio, Povoados povoados, Desgaste desgaste, int h) {
		this.sitio = sitio;
		this.md = sitio.medidas();
		this.povoados = povoados;
		this.desgaste = desgaste;
		this.h = h;
		this.estado = ESTADO_MINIMO + (ESTADO_MAXIMO - ESTADO_MINIMO) * this.dado(0, Aeroportos.C_ESTADO);
		this.pistaDePlaca = this.dado(0, Aeroportos.C_MATERIAL) < CHANCE_PISTA_DE_PLACA;
		boolean igual = this.dado(0, Aeroportos.C_MATERIAL_TAXI) < CHANCE_TAXI_IGUAL;
		this.taxiDePlaca = igual ? this.pistaDePlaca : !this.pistaDePlaca;
		this.taxiInteira = sitio.classe() == Classe.INTERNACIONAL || this.dado(0, Aeroportos.C_TAXI_INTEIRA) < CHANCE_TAXI_INTEIRA;
		double dec = this.dado(0, Aeroportos.C_DECLINACAO);
		int declinacao = dec < 0.25 ? -1 : dec < 0.75 ? 0 : 1;
		this.numeroMais = rumo(sitio.emX() ? 9 + declinacao : 18 + declinacao);
		this.numeroMenos = rumo(this.numeroMais + 18);
		this.alturaDaCerca = this.dado(0, Aeroportos.C_CERCA_ALTURA) < 0.5 ? 2 : 3;
		int profundidade = this.md.vFrente() - this.md.vFundo();
		this.perimetro = 4 * this.md.meiaU() + 2 * profundidade;
		int quantos = 1 + (int) (this.dado(0, Aeroportos.C_ROMBOS) * 3);
		this.rombos = new int[quantos][];
		for (int k = 0; k < quantos; k++) {
			int p0 = (int) (this.dado(k + 1, Aeroportos.C_ROMBOS) * this.perimetro);
			this.rombos[k] = new int[] {p0, p0 + 12 + (int) (this.dado(k + 11, Aeroportos.C_ROMBOS) * 19)};
		}
		this.acesso = sitio.acesso();
	}

	/** O rumo de 1 a 36 (o 0 vira 36). */
	static int rumo(int n) {
		return Math.floorMod(n - 1, 36) + 1;
	}

	private double dado(long k, long canal) {
		return this.povoados.dado(this.sitio.semente(), k, canal);
	}

	/**
	 * A planta do aeroporto do sítio. Mede o chão cru (o 'greide') para a altura H e PRENDE em H a altura do nó da porta e
	 * dos nós das ruas de dentro (Greide.fixarAltura) antes de devolver: o acesso só sai daqui (crítica 3.2). Lê os trilhos
	 * e as rodovias perto (as luzes de aproximação não nascem em cima deles); nunca uma planta de metrópole (crítica 3.3).
	 */
	public static PlantaDoAeroporto de(Sitio sitio, Povoados povoados, Ferrovias ferrovias, Greide greide, Desgaste desgaste, double[] pesos) {
		return de(sitio, povoados, ferrovias, greide, desgaste, pesos, true);
	}

	/**
	 * A planta; 'comAcidente' falso só nos testes (a mesma planta sem o acidente: o resto dos sorteios não muda, só as luzes e a
	 * cerca do caminho, o sulco e a fuligem).
	 */
	static PlantaDoAeroporto de(Sitio sitio, Povoados povoados, Ferrovias ferrovias, Greide greide, Desgaste desgaste, double[] pesos,
			boolean comAcidente) {
		Medidas md = sitio.medidas();
		List<Integer> chao = new ArrayList<>();
		for (int u = -md.meiaU(); u <= md.meiaU(); u += GRADE) {
			for (int v = md.vFundo(); v <= md.vFrente(); v += GRADE) {
				chao.add(greide.chaoEm(sitio.x(u, v), sitio.z(u, v)));
			}
		}
		Collections.sort(chao);
		int h = chao.get(chao.size() / 2);
		PlantaDoAeroporto p = new PlantaDoAeroporto(sitio, povoados, desgaste, h);
		p.medidas = chao.size();
		p.pistaETaxi();
		p.predios(pesos);
		p.ruas(greide);
		p.planejarCrateras();
		// o que fica fora da cerca e a planta evita (as luzes de aproximação, o corredor do acidente): lido uma vez
		int[] a = sitio.alcance();
		List<Trecho> rodovias = povoados.trechosPerto(a[0], a[1], a[2], a[3], 16);
		List<Ferrovias.Trilho> trilhos = ferrovias.trilhosPerto(a[0], a[1], a[2], a[3], 0);
		List<Terminais.Reserva> reservas = ferrovias.reservasPerto(a[0], a[1], a[2], a[3], 0);
		if (comAcidente) {
			p.planejarAcidente(greide, rodovias, trilhos, reservas);
		}
		p.mobilia(rodovias, trilhos, reservas);
		p.deitar();
		p.planejarLugares();
		return p;
	}

	// ============================================================================================== o que entrega
	public Sitio sitio() {
		return this.sitio;
	}

	/** A altura H: o y do topo do chão (o pavimento) em toda a área da cerca. */
	public int altura() {
		return this.h;
	}

	/** O estado do aeroporto (de 0 a 1). */
	public double estado() {
		return this.estado;
	}

	@Override
	public List<Predio> predios() {
		return Collections.unmodifiableList(this.predios);
	}

	@Override
	public List<Explosao> explosoes() {
		return Collections.unmodifiableList(this.explosoes);
	}

	/** As ruas de dentro da cerca (RUAs com a altura em H): a entrada, o meio-fio do terminal e a rua de serviço. */
	public List<Trecho> ruas() {
		return Collections.unmodifiableList(this.ruas);
	}

	/** O acesso (a rodovia da porta até a cidade), com a altura do nó da porta já presa em H. */
	public Trecho acesso() {
		return this.acesso;
	}

	public List<Cratera> crateras() {
		return Collections.unmodifiableList(this.crateras);
	}

	public List<Objeto> objetos() {
		return Collections.unmodifiableList(this.objetos);
	}

	/** Os lugares de avião, para o M4A2 (que só lê a lista). */
	public List<Lugar> lugaresDeAviao() {
		return Collections.unmodifiableList(this.lugares);
	}

	/**
	 * Os acidentes de avião do aeroporto (M4A2a: o ponto de integração; o M4A2e1 os planeja, no planejarAcidente, entre as crateras
	 * e a mobília): nenhum ou um.
	 */
	public List<Acidente> acidentes() {
		return this.acidente == null ? Collections.emptyList() : List.of(this.acidente);
	}

	/**
	 * Onde para o nariz do avião da POSICAO (a crítica do M4A2, 21: a conta é da planta, e o avião e os veículos do pátio a leem
	 * daqui): a distância, ao longo do rumo do lugar, do meio dele até o nariz; na barra de parada (BARRA_DE_PARADA antes do
	 * terminal) ou, onde a faixa das pontes de embarque (o lote do terminal) avança sobre o pátio, 4 blocos antes dela (a posição
	 * remota, a da escada). NaN nos outros lugares. A mesma conta do NoAeroporto.nariz de antes (a integração passa a usar esta).
	 */
	public double paradaDoNariz(Lugar l) {
		if (l.onde() != Onde.POSICAO) {
			return Double.NaN;
		}
		Medidas m = this.md;
		int vMeio = (m.vPatio0() + m.vTerminal0()) / 2;
		int ui = this.sitio.u((int) Math.floor(l.x()), (int) Math.floor(l.z()));
		double nariz = m.vTerminal0() - BARRA_DE_PARADA - vMeio;
		for (int[] lote : this.lotes) {
			if (lote[0] <= ui + 4 && lote[2] >= ui - 4 && lote[1] > vMeio) {
				nariz = Math.min(nariz, lote[1] - 4 - vMeio);
			}
		}
		return nariz;
	}

	/** Os números pintados nas duas cabeceiras: {o de quem pousa para +u (na ponta −u), o de quem pousa para −u}. */
	public int[] numeros() {
		return new int[] {this.numeroMais, this.numeroMenos};
	}

	/** Quantas vezes a planta mediu o chão cru (o custo da primeira visita). */
	public int medidasDoChao() {
		return this.medidas;
	}

	/** As posições de avião do pátio (o u do meio de cada uma). */
	public int[] posicoes() {
		return this.posicoes.clone();
	}

	/** As saídas da pista (o u do eixo de cada uma). */
	public int[] saidas() {
		return this.saidas.clone();
	}

	/** O pedaço de u que a taxiway paralela cobre, e se ela é inteira. */
	public int[] taxiway() {
		return new int[] {this.taxiU0, this.taxiU1, this.taxiInteira ? 1 : 0};
	}

	/** A coluna fica dentro da cerca (ou nela)? */
	public boolean dentro(int x, int z) {
		return this.sitio.dentro(x, z);
	}

	/** A coluna (x, z) do mundo fica no pátio do terminal (das posições de avião, entre a taxiway e o terminal)? */
	public boolean patio(int x, int z) {
		return this.noPatio(this.sitio.u(x, z), this.sitio.v(x, z));
	}

	/**
	 * Um veículo pode ficar na coluna (x, z), em cima do pavimento em H (o ajuste do M4A1, 07/10/2026: o caminhão da escada, o
	 * trator e as carretas de bagagem do mod Carros, NoAeroporto)? O chão firme e livre em H pela conta (deitavel: dentro da
	 * cerca, longe das ruas e dos lotes, fora das crateras, dos buracos, das dunas e, desde o M4A2e1, do sulco do acidente) e
	 * nenhum objeto da mobília na coluna
	 * (objetoNa).
	 */
	public boolean chaoLivre(int x, int z) {
		return this.deitavel(x, z) && !this.objetoNa(x, z);
	}

	/**
	 * Algum objeto da mobília ocupa a coluna (x, z)? A coluna dele, o comprimento deitado do caído (o mastro, a biruta) e a
	 * coluna do pano da biruta de pé.
	 */
	public boolean objetoNa(int x, int z) {
		for (Objeto o : this.objetos) {
			if (o.x() == x && o.z() == z) {
				return true;
			}
			int n = o.coisa() == Coisa.BIRUTA && o.estado() != 3 ? 1 : o.deitado();
			if (n == 0) {
				continue;
			}
			int[] d = passo(o.rumo());
			for (int k = 1; k <= n; k++) {
				if (o.x() + d[0] * k == x && o.z() + d[1] * k == z) {
					return true;
				}
			}
		}
		return false;
	}

	// =========================================================================================== o chão
	/**
	 * O topo do chão em (x, z), sendo 'natural' o de agora: H dentro da cerca; fora dela, a soma da diferença sumindo em
	 * MISTURA blocos (smoothstep, como o chão aplainado da metrópole); depois, o natural. Desde o M4A2e1, o corredor do acidente
	 * fora da cerca: H no núcleo (o chão que a conta sabe, para os destroços) e, na borda dele (BORDA_DO_CORREDOR), a volta ao chão
	 * de antes (smoothstep); tudo a no máximo ALEM_DA_CERCA da cerca.
	 */
	public int alvo(int x, int z, int natural) {
		double d = this.sitio.distanciaACerca(x + 0.5, z + 0.5);
		if (d <= 0) {
			return this.h;
		}
		int normal;
		if (d >= Aeroportos.MISTURA) {
			normal = natural;
		} else {
			double u = d / Aeroportos.MISTURA;
			double volta = u * u * (3 - 2 * u);
			normal = (int) Math.round(this.h + (natural - this.h) * volta);
		}
		double c = this.foraDoNucleo(x, z);
		if (c >= BORDA_DO_CORREDOR) {
			return normal;
		}
		if (c <= 0) {
			return this.h;
		}
		double k = c / BORDA_DO_CORREDOR;
		return (int) Math.round(this.h + (normal - this.h) * k * k * (3 - 2 * k));
	}

	/** O chão desta coluna é do aeroporto (dentro da cerca ou na mistura; desde o M4A2e1, também o corredor do acidente fora dela)? */
	public boolean noChao(int x, int z) {
		return this.sitio.distanciaACerca(x + 0.5, z + 0.5) < Aeroportos.MISTURA || this.foraDoNucleo(x, z) < BORDA_DO_CORREDOR;
	}

	/**
	 * Fora da cerca, além de uma das pontas (o corredor só sai da cerca por elas), quanto a coluna fica além do núcleo do corredor
	 * do acidente (0 dentro dele); infinito sem acidente, dentro da cerca, do lado dela e a mais de ALEM_DA_CERCA dela.
	 */
	private double foraDoNucleo(int x, int z) {
		if (this.caminho == null || Math.abs(this.sitio.u(x, z)) <= this.md.meiaU()
				|| this.sitio.distanciaACerca(x + 0.5, z + 0.5) > ALEM_DA_CERCA) {
			return Double.POSITIVE_INFINITY;
		}
		return Math.max(0, this.caminho.distancia(this.sitio.u(x, z), this.sitio.v(x, z)) - this.caminho.meiaLargura());
	}

	/** A coluna (x, z) fica no CORREDOR do acidente (o caminho alargado da meia largura), dentro ou fora da cerca? */
	public boolean noCorredor(int x, int z) {
		return this.noCorredorLocal(this.sitio.u(x, z), this.sitio.v(x, z));
	}

	private boolean noCorredorLocal(double u, double v) {
		return this.caminho != null && this.caminho.distancia(u, v) <= this.caminho.meiaLargura();
	}

	/** O que vai no topo da coluna (x, z) de dentro da cerca; null fora dela. */
	public Superficie superficie(int x, int z) {
		if (!this.sitio.dentro(x, z)) {
			return null;
		}
		int u = this.sitio.u(x, z);
		int v = this.sitio.v(x, z);
		Superficie s = this.superficieSemMarca(x, z, u, v);
		// o acidente (M4A2e1): o risco e a fuligem no pavimento, o chão queimado na terra (a fuligem tira a tinta e o buraco; o
		// risco, a tinta)
		Marca mk = this.marcaEm(x, z, u, v, s.pavimento());
		if (mk == null || !mk.fuligem() && !mk.riscado()) {
			return s;
		}
		if (mk.fuligem()) {
			return new Superficie(s.base(), Tinta.NENHUMA, s.junta(), s.rachado() || mk.riscado(), false, true);
		}
		return new Superficie(s.base(), Tinta.NENHUMA, s.junta(), true, s.buraco(), false);
	}

	/** A superfície da coluna de dentro da cerca, sem a marca do acidente. */
	private Superficie superficieSemMarca(int x, int z, int u, int v) {
		Base base = Base.TERRA;
		Tinta tinta = Tinta.NENHUMA;
		int meioLp = this.md.lp() / 2;
		int au = Math.abs(u);
		int av = Math.abs(v);
		int borda = this.md.meia() + this.md.acostamento();
		Base daPista = this.pistaDePlaca ? Base.PLACA : Base.ASFALTO;
		Base daTaxi = this.taxiDePlaca ? Base.PLACA : Base.ASFALTO;
		int saida = this.saidaEm(u);
		if (au <= meioLp && av <= this.md.meia()) {
			base = daPista;
			tinta = this.tintaDaPista(u, v);
		} else if (au <= meioLp && av <= borda) {
			base = Base.ASFALTO;
		} else if (au > meioLp && au <= meioLp + this.md.parada() && av <= borda) {
			// a área de parada: o chevron amarelo com o V apontando para a pista
			base = Base.ASFALTO;
			if (Math.floorMod(au - meioLp - av, 15) < 2) {
				tinta = Tinta.AMARELA;
			}
		} else if (saida != Integer.MIN_VALUE && v > borda && v <= this.md.vTaxi()) {
			base = daTaxi;
			tinta = this.tintaDaSaida(u - saida, v);
		} else if (!this.taxiInteira && au > meioLp - 30 && au <= meioLp && v > borda && v <= borda + 14) {
			// sem a taxiway inteira, o alargamento de manobra nas pontas da pista
			base = Base.ASFALTO;
		} else if (u >= this.taxiU0 && u <= this.taxiU1 && Math.abs(v - this.md.vTaxi()) <= this.md.meiaTaxi()) {
			base = daTaxi;
			if (v == this.md.vTaxi()) {
				tinta = this.eixo(true);
			}
		} else if (this.noPatio(u, v)) {
			base = Base.PLACA;
			tinta = this.tintaDoPatio(u, v);
		} else if (this.noPatioDePredio(u, v)) {
			base = daTaxi;
		} else if (u >= this.taxiU0 && u <= this.taxiU1 && Math.abs(v - this.md.vTaxi()) <= this.md.meiaTaxi() + this.md.acostamentoTaxi()) {
			base = Base.ASFALTO;
		}
		if (base == Base.TERRA) {
			return new Superficie(base, Tinta.NENHUMA, 0, false, false);
		}
		int junta = 0;
		if (base == Base.PLACA) {
			boolean emV = Math.floorMod(v, 5) == 0;
			boolean emU = Math.floorMod(u, 5) == 0;
			if (this.sitio.emX()) {
				junta = (emV ? Superficie.JUNTA_X : 0) | (emU ? Superficie.JUNTA_Z : 0);
			} else {
				junta = (emU ? Superficie.JUNTA_X : 0) | (emV ? Superficie.JUNTA_Z : 0);
			}
		}
		double e = this.estado;
		boolean rachado = this.desgaste.ruido(x, z, 3.0, Aeroportos.R_RACHADO) < 0.08 + 0.22 * (1 - e);
		if (tinta != Tinta.NENHUMA && this.desgaste.ruido(x, z, 4.0, Aeroportos.R_TINTA) < 0.15 + 0.2 * (1 - e)) {
			tinta = Tinta.NENHUMA;
		}
		boolean buraco = this.desgaste.ruido(x, z, 2.5, Aeroportos.R_BURACO) < 0.1;
		return new Superficie(base, tinta, junta, rachado, buraco);
	}

	/** A faixa fina do eixo: ao longo de u (ou de v), no eixo do mundo. */
	private Tinta eixo(boolean aoLongoDeU) {
		return aoLongoDeU == this.sitio.emX() ? Tinta.FAIXA_EM_X : Tinta.FAIXA_EM_Z;
	}

	/**
	 * As pinturas da pista (só números, nenhuma letra): a borda, o "piano" da cabeceira, os dois dígitos do rumo (o pé
	 * para o lado da cabeceira, lidos por quem pousa), o eixo tracejado e o ponto de mira.
	 */
	Tinta tintaDaPista(int u, int v) {
		int meia = this.md.meia();
		int a = this.md.lp() / 2 - Math.abs(u);
		int av = Math.abs(v);
		if (av == meia) {
			return Tinta.BRANCA;
		}
		if (a >= 6 && a <= 36) {
			int k = av - 2;
			return av >= 2 && av <= meia - 3 && k % 3 != 2 ? Tinta.BRANCA : Tinta.NENHUMA;
		}
		if (this.digito(u, v)) {
			return Tinta.BRANCA;
		}
		if (v == 0 && a >= 69 && Math.floorMod(u + this.md.lp() / 2 - 69, 50) < 30) {
			return Tinta.BRANCA;
		}
		boolean grande = this.sitio.classe() == Classe.INTERNACIONAL;
		if (a >= 150 && a <= 180 && av >= (grande ? 6 : 4) && av <= (grande ? 10 : 7)) {
			return Tinta.BRANCA;
		}
		return Tinta.NENHUMA;
	}

	/** O lado esquerdo (o sinal de v) de quem anda para +u na planta. */
	int esquerdaDeMaisU() {
		return this.sitio.emX() ? -this.sitio.sv() : this.sitio.sv();
	}

	/** A coluna (u, v) é de um dígito pintado do número da cabeceira mais perto? */
	boolean digito(int u, int v) {
		boolean grande = this.sitio.classe() == Classe.INTERNACIONAL;
		int a = this.md.lp() / 2 - Math.abs(u);
		int topo = grande ? 61 : 56;
		int linhas = topo - 48 + 1;
		if (a < 48 || a > topo) {
			return false;
		}
		int linha = (topo - a) * 9 / linhas;
		// quem pousa na ponta −u anda para +u; na ponta +u, para −u (a esquerda dele é a outra)
		int esquerda = u < 0 ? this.esquerdaDeMaisU() : -this.esquerdaDeMaisU();
		int numero = u < 0 ? this.numeroMais : this.numeroMenos;
		int p = esquerda * v;
		int largura = grande ? 8 : 5;
		int perto = grande ? 4 : 3;
		int d;
		int c;
		if (p >= perto && p < perto + largura) {
			d = numero / 10;
			c = (perto + largura - 1 - p) * 5 / largura;
		} else if (p <= -perto && p > -perto - largura) {
			d = numero % 10;
			c = (-perto - p) * 5 / largura;
		} else {
			return false;
		}
		return DIGITO[d][linha].charAt(c) == '#';
	}

	/** A saída da pista que cobre o u (o eixo dela), ou Integer.MIN_VALUE. */
	private int saidaEm(int u) {
		int meia = this.md.meiaTaxi() + this.md.acostamentoTaxi();
		for (int s : this.saidas) {
			if (Math.abs(u - s) <= meia) {
				return s;
			}
		}
		return Integer.MIN_VALUE;
	}

	/**
	 * A pintura da saída: o eixo amarelo ao longo de v e a marca de espera (tracejadas em vH e vH + 2, contínuas em vH + 4
	 * e vH + 6: as contínuas do lado de quem espera, a taxiway). No acostamento da saída, nada.
	 */
	private Tinta tintaDaSaida(int du, int v) {
		if (Math.abs(du) > this.md.meiaTaxi()) {
			return Tinta.NENHUMA;
		}
		int vH = this.md.meia() + this.md.acostamento() + 12;
		if (v == vH || v == vH + 2) {
			return Math.floorMod(du, 3) != 2 ? Tinta.AMARELA : Tinta.NENHUMA;
		}
		if (v == vH + 4 || v == vH + 6) {
			return Tinta.AMARELA;
		}
		return du == 0 ? this.eixo(false) : Tinta.NENHUMA;
	}

	/** O pátio do terminal (do fim da taxiway ao terminal, no u do pátio). */
	private boolean noPatio(int u, int v) {
		int u0 = this.sitio.uT() - this.md.la() / 2;
		return u >= u0 && u < u0 + this.md.la() && v > this.md.vTaxi() + this.md.meiaTaxi() && v < this.md.vTerminal0();
	}

	private boolean noPatioDePredio(int u, int v) {
		for (int[] p : this.patiosDosPredios) {
			if (u >= p[0] && u <= p[2] && v >= p[1] && v <= p[3]) {
				return true;
			}
		}
		return false;
	}

	/**
	 * As pinturas do pátio: a linha de rolagem ao longo de u, em cada posição a linha de entrada ao longo de v, a barra de
	 * parada e o número da posição (3 × 5, amarelo, à esquerda de quem entra); e a faixa de serviço (duas linhas brancas
	 * tracejadas) junto do terminal.
	 */
	private Tinta tintaDoPatio(int u, int v) {
		int vLinha = this.md.vPatio0() - 2;
		int vParada = this.md.vTerminal0() - BARRA_DE_PARADA;
		if (v == this.md.vTerminal0() - 9 || v == this.md.vTerminal0() - 3) {
			return Math.floorMod(u, 6) < 3 ? Tinta.BRANCA : Tinta.NENHUMA;
		}
		if (v == vLinha) {
			return this.eixo(true);
		}
		int esquerda = this.sitio.emX() ? this.sitio.sv() : -this.sitio.sv();
		for (int i = 0; i < this.posicoes.length; i++) {
			int ui = this.posicoes[i];
			if (u == ui && v > vLinha && v < vParada) {
				return this.eixo(false);
			}
			if (v == vParada && Math.abs(u - ui) <= 3) {
				return Tinta.AMARELA;
			}
			// o número da posição: do pé (perto da linha de rolagem) para cima, à esquerda de quem entra para +v
			String texto = Integer.toString(i + 1);
			int largura = texto.length() * 4 - 1;
			int linha = vLinha + 7 - v;
			int c = largura + 1 - esquerda * (u - ui);
			if (linha >= 0 && linha < 5 && c >= 0 && c < largura) {
				int qual = c / 4;
				int coluna = c % 4;
				if (coluna < 3 && DIGITO_PEQUENO[texto.charAt(qual) - '0'][linha].charAt(coluna) == '#') {
					return Tinta.AMARELA;
				}
			}
		}
		return Tinta.NENHUMA;
	}

	/**
	 * A duna em (x, z): a cobertura (de 0 a 1) da faixa de 64 blocos ao longo de u onde a coluna fica, maior no meio da
	 * faixa; 0 sem duna. 'arenoso': o bioma da coluna é o deserto (mais dunas). A duna atravessa a pista.
	 */
	public double duna(int x, int z, boolean arenoso) {
		if (!this.sitio.dentro(x, z)) {
			return 0;
		}
		int uu = this.sitio.u(x, z) + 100_000;
		long k = Math.floorDiv(uu, FAIXA_DA_DUNA);
		if (this.dado(k, Aeroportos.C_DUNA) >= (arenoso ? CHANCE_DUNA_NO_DESERTO : CHANCE_DUNA)) {
			return 0;
		}
		double cobertura = 0.2 + 0.6 * this.dado(k, Aeroportos.C_DUNA_COBERTURA);
		double meia = 12 + 20 * this.dado(k, Aeroportos.C_DUNA_LARGURA);
		double centro = k * FAIXA_DA_DUNA + FAIXA_DA_DUNA / 2.0;
		return cobertura * Math.max(0, 1 - Math.abs(uu + 0.5 - centro) / meia);
	}

	// ========================================================================================== a pista e a taxi
	private void pistaETaxi() {
		Medidas m = this.md;
		int meioLp = m.lp() / 2;
		int ponta = meioLp - m.meiaTaxi() - m.acostamentoTaxi() - 2;
		// as posições do pátio
		int u0 = this.sitio.uT() - m.la() / 2;
		this.posicoes = new int[m.posicoes()];
		for (int i = 0; i < m.posicoes(); i++) {
			this.posicoes[i] = u0 + 16 + m.larguraPosicao() * i + m.larguraPosicao() / 2;
		}
		List<Integer> s = new ArrayList<>();
		if (this.taxiInteira) {
			this.taxiU0 = -ponta - m.meiaTaxi();
			this.taxiU1 = ponta + m.meiaTaxi();
			s.add(-ponta);
			s.add(ponta);
			int meio = this.sitio.classe() == Classe.INTERNACIONAL ? 1 + (int) (this.dado(0, Aeroportos.C_SAIDAS) * 3)
					: (int) (this.dado(0, Aeroportos.C_SAIDAS) * 2);
			for (int k = 0; k < meio; k++) {
				// espalhadas entre as pontas, nunca coladas numa outra
				int u = (int) Math.round(-ponta + 2.0 * ponta * (k + 0.3 + 0.4 * this.dado(k + 1, Aeroportos.C_SAIDAS)) / meio);
				boolean longe = true;
				for (int o : s) {
					longe &= Math.abs(o - u) > 3 * m.meiaTaxi() + 8;
				}
				if (longe) {
					s.add(u);
				}
			}
		} else {
			// a parcial: só na frente do pátio (os prédios das alas a alargam depois, até o pátio de cada um), com uma saída
			// no meio e o alargamento de manobra nas pontas da pista (o avião volta pela pista)
			this.taxiU0 = u0 - 20;
			this.taxiU1 = u0 + m.la() + 20;
			s.add(Math.max(-ponta + m.meiaTaxi(), Math.min(ponta - m.meiaTaxi(), this.sitio.uT())));
		}
		this.saidas = s.stream().mapToInt(Integer::intValue).sorted().toArray();
	}

	// ============================================================================================== os prédios
	/** Uma ficha de prédio a pôr numa ala: o tipo, a largura em u, o fundo em v e onde (true: no fundo da ala, junto da rua). */
	private record Pedido(Tipo tipo, int largura, int fundo, boolean atras) {
	}

	private void predios(double[] pesos) {
		Medidas m = this.md;
		Sitio st = this.sitio;
		boolean grande = st.classe() == Classe.INTERNACIONAL;
		int k = 0;
		// o terminal: no meio do pátio, com a faixa das pontes de embarque sobre ele
		int lt = grande ? Math.min(256, m.la() - 32 - (int) (this.dado(0, Aeroportos.C_TAMANHO_PREDIO) * 33))
				: Math.max(60, m.la() - 32 - (int) (this.dado(0, Aeroportos.C_TAMANHO_PREDIO) * 33));
		boolean pontes = grande || this.dado(0, Aeroportos.C_PONTES) < CHANCE_PONTES_REGIONAL;
		int corpo = grande ? PrediosDoAeroporto.CORPO_INTERNACIONAL : PrediosDoAeroporto.CORPO_REGIONAL;
		int tu0 = st.uT() - lt / 2;
		int tv0 = pontes ? m.vTerminal1() - corpo + 1 - 20 : m.vTerminal1() - corpo + 1;
		Predio terminal = this.predio(Tipo.TERMINAL, tu0, tv0, tu0 + lt - 1, m.vTerminal1(), grande ? 3 : 2, 1, k++,
				this.dado(0, Aeroportos.C_ESTILO) < 0.5 ? Estilo.CONCRETO : Estilo.REBOCO);
		int nExplosoes = 1 + (int) (this.dado(0, Aeroportos.C_EXPLOSAO) * 3);
		for (int e = 0; e < nExplosoes; e++) {
			int eu = tu0 + (int) (this.dado(e + 1, Aeroportos.C_EXPLOSAO) * lt);
			int ev = m.vTerminal0() + (int) (this.dado(e + 11, Aeroportos.C_EXPLOSAO) * (m.vTerminal1() - m.vTerminal0()));
			this.explosao(eu, ev, this.h + 3 + this.dado(e + 21, Aeroportos.C_EXPLOSAO) * (grande ? 10 : 6),
					6 + this.dado(e + 31, Aeroportos.C_EXPLOSAO) * 6);
		}
		// os estacionamentos dos dois lados da entrada, de frente para o meio-fio
		int pa = st.uT() - m.la() / 2;
		int pb = st.uT() + m.la() / 2;
		for (int[] faixa : new int[][] {{pa, st.uG() - 7}, {st.uG() + 7, pb}}) {
			if (faixa[1] - faixa[0] + 1 >= 16) {
				this.predio(Tipo.ESTACIONAMENTO, faixa[0], m.vEstacionamento0(), faixa[1], m.vEstacionamento1(), 1, -1, k++, Estilo.CONCRETO);
			}
		}
		// as alas: dos dois lados do pátio, até a cerca (o + e o −)
		int[] mais = {pb + 12, m.meiaU() - 16};
		int[] menos = {-m.meiaU() + 16, pa - 12};
		boolean dosDois = this.dado(0, Aeroportos.C_LADO_DOS_PREDIOS) < 0.5;
		boolean maisPrimeiro = mais[1] - mais[0] >= menos[1] - menos[0];
		int[] cursorMais = {mais[0]};
		int[] cursorMenos = {menos[1]};
		int[] cursorAtrasMais = {mais[0]};
		int[] cursorAtrasMenos = {menos[1]};
		List<Pedido> pedidos = new ArrayList<>();
		boolean torre = grande || this.dado(0, Aeroportos.C_TORRE) < CHANCE_TORRE;
		if (torre) {
			int lado = grande ? 16 : PrediosDoAeroporto.TORRE_REGIONAL;
			pedidos.add(new Pedido(Tipo.TORRE_DE_CONTROLE, lado, lado, true));
		}
		int hangares = grande ? 2 + (int) (this.dado(0, Aeroportos.C_HANGARES) * 3) : 1 + (int) (this.dado(0, Aeroportos.C_HANGARES) * 2);
		for (int i = 0; i < hangares; i++) {
			int w = grande ? 48 + 4 * (int) (this.dado(i + 1, Aeroportos.C_HANGARES) * 5) : 40;
			int d = grande ? 40 + 4 * (int) (this.dado(i + 11, Aeroportos.C_HANGARES) * 3) : 32;
			pedidos.add(new Pedido(Tipo.HANGAR, w, d, false));
		}
		if (this.dado(0, Aeroportos.C_CARGA) < (grande ? CHANCE_CARGA_INTERNACIONAL : CHANCE_CARGA_REGIONAL)) {
			pedidos.add(new Pedido(Tipo.GALPAO, 48, 32, false));
		}
		if (this.dado(0, Aeroportos.C_BOMBEIROS) < CHANCE_BOMBEIROS) {
			pedidos.add(new Pedido(Tipo.BOMBEIROS, 20 + (int) (this.dado(1, Aeroportos.C_BOMBEIROS) * 6), 18 + (int) (this.dado(2, Aeroportos.C_BOMBEIROS) * 6),
					false));
		}
		if (!grande && this.dado(0, Aeroportos.C_HANGARZINHOS) < CHANCE_HANGARZINHOS) {
			int n = 4 + (int) (this.dado(1, Aeroportos.C_HANGARZINHOS) * 5);
			for (int i = 0; i < n; i++) {
				pedidos.add(new Pedido(Tipo.HANGAR, 12, 12, false));
			}
		}
		if (this.dado(0, Aeroportos.C_TANQUES) < CHANCE_TANQUES) {
			pedidos.add(new Pedido(Tipo.TANQUES, 28 + (int) (this.dado(1, Aeroportos.C_TANQUES) * 17), 14, true));
		}
		int vez = 0;
		for (Pedido pd : pedidos) {
			// a torre e os tanques ficam no fundo da ala (junto da rua); o resto, de frente para a taxiway
			boolean noMais = dosDois ? (vez++ % 2 == 0) == maisPrimeiro : maisPrimeiro;
			int[] cursor = pd.atras() ? noMais ? cursorAtrasMais : cursorAtrasMenos : noMais ? cursorMais : cursorMenos;
			int[] ala = noMais ? mais : menos;
			int a;
			int b;
			if (noMais) {
				a = cursor[0];
				b = a + pd.largura() - 1;
				if (b > ala[1]) {
					continue;
				}
				cursor[0] = b + 1 + ENTRE_PREDIOS;
			} else {
				b = cursor[0];
				a = b - pd.largura() + 1;
				if (a < ala[0]) {
					continue;
				}
				cursor[0] = a - 1 - ENTRE_PREDIOS;
			}
			int v0;
			int v1;
			if (pd.tipo() == Tipo.TORRE_DE_CONTROLE) {
				v0 = m.vTerminal0() - 6;
				v1 = v0 + pd.fundo() - 1;
			} else if (pd.atras()) {
				v1 = m.vRua() - 7;
				v0 = v1 - pd.fundo() + 1;
			} else {
				v0 = m.vPatio0();
				v1 = v0 + pd.fundo() - 1;
			}
			Estilo estilo = switch (pd.tipo()) {
				case BOMBEIROS -> Estabelecimentos.estilo(Tipo.BOMBEIROS, Estilo.CONCRETO, this.dado(k, Aeroportos.C_ESTILO));
				case TORRE_DE_CONTROLE -> this.dado(k, Aeroportos.C_ESTILO) < 0.5 ? Estilo.CONCRETO : Estilo.REBOCO;
				default -> Estilo.CONCRETO;
			};
			int andares = pd.tipo() == Tipo.BOMBEIROS ? 2 : 1;
			int frente = pd.tipo() == Tipo.TORRE_DE_CONTROLE || pd.tipo() == Tipo.TANQUES ? 1 : -1;
			Predio p = this.predio(pd.tipo(), a, v0, b, v1, andares, frente, k, estilo);
			// o pátio do prédio de frente para a taxiway: da taxiway até a fachada
			if (!pd.atras() && pd.tipo() != Tipo.TORRE_DE_CONTROLE) {
				this.patiosDosPredios.add(new int[] {a, m.vTaxi() + m.meiaTaxi() + 1, b, v0 - 1});
				if (!this.taxiInteira) {
					this.taxiU0 = Math.min(this.taxiU0, a - 20);
					this.taxiU1 = Math.max(this.taxiU1, b + 20);
				}
			}
			if (pd.tipo() == Tipo.HANGAR && pd.largura() >= 24 && this.dado(k, Aeroportos.C_HANGAR_DESABADO) < CHANCE_HANGAR_DESABADO) {
				// o hangar desabado: a explosão no meio do teto, de raio 0,6 × o vão; o desabar do Arquiteto derruba o resto
				int vao = Math.min(pd.largura(), pd.fundo());
				this.explosao((a + b) / 2, (v0 + v1) / 2, this.h + 1 + Math.round(vao * 0.35), 0.6 * vao);
			}
			if (pd.tipo() == Tipo.TORRE_DE_CONTROLE && this.dado(0, Aeroportos.C_TORRE_PARTIDA) < CHANCE_TORRE_PARTIDA) {
				// a torre partida: a explosão no fuste, de 40% a 70% da altura até a cabine mais baixa; o topo solto cai
				int cabine = grande ? 24 : 16;
				double y = this.h + 1 + Predio.ALTURA_DO_ANDAR + (cabine - Predio.ALTURA_DO_ANDAR) * (0.4 + 0.3 * this.dado(1, Aeroportos.C_TORRE_PARTIDA));
				this.explosao((a + b) / 2, (v0 + v1) / 2, y, 4);
			}
			k++;
		}
		// a taxiway parcial não passa das pontas da pista
		int ponta = m.lp() / 2 - m.meiaTaxi() - m.acostamentoTaxi() - 2;
		this.taxiU0 = Math.max(this.taxiU0, -ponta - m.meiaTaxi());
		this.taxiU1 = Math.min(this.taxiU1, ponta + m.meiaTaxi());
	}

	/**
	 * Põe o prédio da planta nas colunas de u0..u1 × v0..v1, com a fachada para +v (frente 1) ou −v (frente −1), o piso em
	 * H (o pavimento do pátio fica intacto debaixo das células vazias do desenho: a ponte de embarque), o estado em volta do
	 * do aeroporto e a semente própria.
	 */
	private Predio predio(Tipo tipo, int u0, int v0, int u1, int v1, int andares, int frente, int k, Estilo estilo) {
		int[] c = this.sitio.caixa(u0, v0, u1, v1);
		int[] d = this.sitio.noMundo(0, frente);
		Frente f = d[0] > 0 ? Frente.LESTE : d[0] < 0 ? Frente.OESTE : d[1] > 0 ? Frente.SUL : Frente.NORTE;
		double e = Math.max(0.05, Math.min(0.98, this.estado + (this.dado(k, Aeroportos.C_ESTADO_PREDIO) - 0.5) * 2 * VARIACAO));
		long semente = Povoados.mistura(this.sitio.semente() ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L + 0xAE70L));
		Predio p = new Predio(tipo, c[0], c[1], c[2], c[3], andares, this.h, estilo, f, e, semente);
		this.predios.add(p);
		this.lotes.add(new int[] {u0, v0, u1, v1});
		return p;
	}

	private void explosao(int u, int v, double y, double raio) {
		this.explosoes.add(new Explosao(this.sitio.x(u, v) + 0.5, y, this.sitio.z(u, v) + 0.5, raio));
	}

	/** Os lotes dos prédios na planta: {u0, v0, u1, v1}. */
	public List<int[]> lotes() {
		List<int[]> c = new ArrayList<>();
		for (int[] l : this.lotes) {
			c.add(l.clone());
		}
		return c;
	}

	// ================================================================================================= as ruas
	/**
	 * As ruas de dentro (RUAs entre nós CRUZAMENTO com a altura presa em H, como a vila): a entrada (da porta G até o
	 * meio-fio K), o meio-fio do terminal (de C1 a C2, passando por K) e a rua de serviço (de C1 e de C2 até perto das
	 * pontas da cerca, pelas alas).
	 */
	private void ruas(Greide greide) {
		Medidas m = this.md;
		Sitio st = this.sitio;
		Povoado g = st.portao();
		Povoado kk = this.no(st.uG(), m.vRua(), 1);
		Povoado c1 = this.no(st.uT() - m.la() / 2, m.vRua(), 2);
		Povoado c2 = this.no(st.uT() + m.la() / 2, m.vRua(), 3);
		Povoado s1 = this.no(-m.meiaU() + 20, m.vRua(), 4);
		Povoado s2 = this.no(m.meiaU() - 20, m.vRua(), 5);
		for (Povoado no : new Povoado[] {g, kk, c1, c2, s1, s2}) {
			greide.fixarAltura(no, this.h);
		}
		this.ruas.add(Povoados.rua(g, kk));
		this.ruas.add(Povoados.rua(c1, kk));
		this.ruas.add(Povoados.rua(kk, c2));
		if (c1.x() != s1.x() || c1.z() != s1.z()) {
			this.ruas.add(Povoados.rua(s1, c1));
		}
		if (c2.x() != s2.x() || c2.z() != s2.z()) {
			this.ruas.add(Povoados.rua(c2, s2));
		}
		for (Trecho t : this.ruas) {
			double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (int i = 0; i < t.xs().length; i++) {
				c[0] = Math.min(c[0], t.xs()[i]);
				c[1] = Math.min(c[1], t.zs()[i]);
				c[2] = Math.max(c[2], t.xs()[i]);
				c[3] = Math.max(c[3], t.zs()[i]);
			}
			this.caixasDasRuas.add(c);
		}
	}

	private Povoado no(int u, int v, long k) {
		return new Povoado(Povoados.Tipo.CRUZAMENTO, this.sitio.x(u, v), this.sitio.z(u, v), 0,
				Povoados.mistura(this.sitio.semente() ^ Povoados.mistura(k * 0x632BE59BD9B4E019L + 0x5A1A5L)));
	}

	/**
	 * A coluna (u, v) fica a menos de 'folga' da faixa de uma rua de dentro (a calçada vai a 4,5 do eixo)? A rua cuja caixa dos
	 * pontos, alargada disso, não pega a coluna fica de fora sem a conta da curva (a mesma resposta: a curva fica dentro da caixa;
	 * a revisão do M4A2e1, 08/10/2026: a conferência do corredor do acidente pedia a curva inteira de cada rua em cada ponto, ~4/5
	 * do custo dele).
	 */
	boolean pertoDeRua(int u, int v, double folga) {
		double x = this.sitio.x(u, v) + 0.5;
		double z = this.sitio.z(u, v) + 0.5;
		double r = 4.5 + folga;
		for (int i = 0; i < this.ruas.size(); i++) {
			double[] c = this.caixasDasRuas.get(i);
			if (x < c[0] - r || x > c[2] + r || z < c[1] - r || z > c[3] + r) {
				continue;
			}
			Povoados.Posicao p = Povoados.posicao(this.ruas.get(i), x, z);
			if (p != null && Math.abs(p.lado()) < r) {
				return true;
			}
		}
		return false;
	}

	/** A coluna (u, v) fica a menos de 'folga' de um lote? */
	boolean pertoDeLote(int u, int v, int folga) {
		for (int[] l : this.lotes) {
			if (u >= l[0] - folga && u <= l[2] + folga && v >= l[1] - folga && v <= l[3] + folga) {
				return true;
			}
		}
		return false;
	}

	// ============================================================================================= as crateras
	/**
	 * As crateras (cada uma uma chance por aeroporto, com lugar e tamanho sorteados): a FILEIRA do bombardeio na pista
	 * (70%: de 3 a 8 crateras numa reta a 20-70° do eixo, o meio a |u| < Lp/3, a cada 18 a 30 blocos; raio de 3,5 a 7, fundura
	 * de 2 a 4); de 0 a 3 AVULSAS (raio 3 a 5); a GRANDE (20%: raio 10 a 16, fundura 5 a 8, do lado das pistas). A cratera
	 * que encosta num lote (+3), numa rua (+6) ou na cerca (+8) não nasce.
	 */
	private void planejarCrateras() {
		Medidas m = this.md;
		double terco = m.lp() / 3.0;
		if (this.dado(0, Aeroportos.C_BOMBARDEIO) < CHANCE_BOMBARDEIO) {
			int n = 3 + (int) (this.dado(1, Aeroportos.C_BOMBARDEIO) * 6);
			double angulo = Math.toRadians(20 + 50 * this.dado(2, Aeroportos.C_BOMBARDEIO)) * (this.dado(3, Aeroportos.C_BOMBARDEIO) < 0.5 ? 1 : -1);
			double cu = (this.dado(4, Aeroportos.C_BOMBARDEIO) * 2 - 1) * terco;
			double cv = (this.dado(5, Aeroportos.C_BOMBARDEIO) - 0.5) * m.meia();
			double passo = 18 + 12 * this.dado(6, Aeroportos.C_BOMBARDEIO);
			for (int i = 0; i < n; i++) {
				double t = (i - (n - 1) / 2.0) * passo;
				double u = cu + Math.cos(angulo) * t;
				double v = cv + Math.sin(angulo) * t;
				this.cratera(u, v, 3.5 + 3.5 * this.dado(i, Aeroportos.C_FILEIRA), 2 + 2 * this.dado(i + 20, Aeroportos.C_FILEIRA), 0);
			}
		}
		int avulsas = (int) (this.dado(0, Aeroportos.C_AVULSAS) * 4);
		for (int i = 0; i < avulsas; i++) {
			double u = (this.dado(i + 1, Aeroportos.C_AVULSAS) * 2 - 1) * (m.meiaU() - 30);
			double v = m.vFundo() + 20 + this.dado(i + 11, Aeroportos.C_AVULSAS) * (m.vFrente() - m.vFundo() - 40);
			this.cratera(u, v, 3 + 2 * this.dado(i + 21, Aeroportos.C_AVULSAS), 1.5 + 1.5 * this.dado(i + 31, Aeroportos.C_AVULSAS), 1);
		}
		if (this.dado(0, Aeroportos.C_GRANDE) < CHANCE_GRANDE) {
			double u = (this.dado(1, Aeroportos.C_GRANDE) * 2 - 1) * terco;
			double v = -m.meia() - 30 + this.dado(2, Aeroportos.C_GRANDE) * (m.vTaxi() + m.meia() + 30);
			this.cratera(u, v, 10 + 6 * this.dado(3, Aeroportos.C_GRANDE), 5 + 3 * this.dado(4, Aeroportos.C_GRANDE), 2);
		}
	}

	private void cratera(double u, double v, double raio, double fundura, int tipo) {
		Medidas m = this.md;
		// dentro da cerca, a 8 ou mais dela
		if (u - raio < -m.meiaU() + 8 || u + raio > m.meiaU() - 8 || v - raio < m.vFundo() + 8 || v + raio > m.vFrente() - 8) {
			return;
		}
		int iu = (int) Math.round(u);
		int iv = (int) Math.round(v);
		int alcance = (int) Math.ceil(raio);
		if (this.pertoDeLote(iu, iv, alcance + 3)) {
			return;
		}
		for (int du = -alcance; du <= alcance; du += Math.max(1, alcance / 3)) {
			for (int dv = -alcance; dv <= alcance; dv += Math.max(1, alcance / 3)) {
				if (du * du + dv * dv <= raio * raio && this.pertoDeRua(iu + du, iv + dv, 6)) {
					return;
				}
			}
		}
		double x = this.sitio.emX() ? this.sitio.cx() + u + 0.5 : this.sitio.cx() + this.sitio.sv() * v + 0.5;
		double z = this.sitio.emX() ? this.sitio.cz() + this.sitio.sv() * v + 0.5 : this.sitio.cz() + u + 0.5;
		this.crateras.add(new Cratera(x, z, raio, fundura, tipo));
	}

	/**
	 * A cratera na coluna (x, z): {o fundo (quantos blocos abaixo de H fica o chão; 0: nenhuma), a borda (0 nada, 1 o
	 * pavimento rachado, 2 rachado com a laje de entulho em cima), o pedaço arremessado (1: um bloco de concreto rachado em
	 * cima do chão)}; null longe de todas.
	 */
	public int[] crateraEm(int x, int z) {
		int[] saida = null;
		for (Cratera c : this.crateras) {
			double d = Math.hypot(x + 0.5 - c.x(), z + 0.5 - c.z());
			if (d >= 2.5 * c.raio()) {
				continue;
			}
			if (saida == null) {
				saida = new int[3];
			}
			if (d < c.raio()) {
				saida[0] = Math.max(saida[0], Math.max(1, (int) Math.round(c.fundura() * (1 - (d / c.raio()) * (d / c.raio())))));
			} else if (d < c.raio() + 2) {
				saida[1] = Math.max(saida[1], this.desgaste.dado(x, z, Aeroportos.R_CRATERA) < 0.4 ? 2 : 1);
			} else if (this.desgaste.dado(x * 31L + 7, z, Aeroportos.R_CRATERA) < 0.06) {
				saida[2] = 1;
			}
		}
		return saida;
	}

	// ================================================================================================ a cerca
	/**
	 * A cerca na coluna (x, z): o poste a cada 4 (2 ou 3 de painel, mais um de poste), o painel de alambrado ligado ao longo
	 * da cerca; por trecho de 8, 15% sem painéis e 10% só os tocos; os rombos (de 12 a 30 blocos sem nada); a porta (sem
	 * cerca a menos de 7 do meio dela, com os dois postes do portão). Null: a coluna não é da cerca, ou ali não sobrou nada.
	 */
	public Cerca cerca(int x, int z) {
		if (!this.sitio.dentro(x, z)) {
			return null;
		}
		Medidas m = this.md;
		int u = this.sitio.u(x, z);
		int v = this.sitio.v(x, z);
		int p;
		boolean aoLongoDeU;
		if (v == m.vFundo()) {
			p = u + m.meiaU();
			aoLongoDeU = true;
		} else if (u == m.meiaU()) {
			p = 2 * m.meiaU() + (v - m.vFundo());
			aoLongoDeU = false;
		} else if (v == m.vFrente()) {
			p = 2 * m.meiaU() + (m.vFrente() - m.vFundo()) + (m.meiaU() - u);
			aoLongoDeU = true;
		} else if (u == -m.meiaU()) {
			p = 4 * m.meiaU() + (m.vFrente() - m.vFundo()) + (m.vFrente() - v);
			aoLongoDeU = false;
		} else {
			return null;
		}
		boolean emX = aoLongoDeU == this.sitio.emX();
		if (v == m.vFrente()) {
			int du = Math.abs(u - this.sitio.uG());
			if (du < 7) {
				return null;
			}
			if (du == 7) {
				return new Cerca(this.alturaDaCerca + 1, 0, emX);
			}
		}
		for (int[] r : this.rombos) {
			if (Math.floorMod(p - r[0], this.perimetro) < r[1] - r[0]) {
				return null;
			}
		}
		// o rombo do acidente (M4A2e1): onde o núcleo do corredor cruza a cerca de uma ponta, mais o rasgo dos dois lados, ao longo
		// dela (o caminho que para antes da cerca, ou o toque dentro dela, não abre rombo: a revisão de 08/10/2026)
		if (this.travessia != null && u == this.travessia[0] && v >= this.travessia[1] - this.rasgo && v <= this.travessia[2] + this.rasgo) {
			return null;
		}
		boolean canto = (u == m.meiaU() || u == -m.meiaU()) && (v == m.vFundo() || v == m.vFrente());
		boolean poste = canto || p % 4 == 0;
		double trecho = this.dado(p / 8, Aeroportos.C_CERCA_TRECHO);
		if (trecho < SO_TOCOS) {
			// o toco do poste da cerca, partido: as lascas para um lado sorteado (as juntas em toda parte, 07/10/2026)
			return poste ? new Cerca(1, 0, emX, (int) (this.dado(p, Aeroportos.C_LASCAS) * 4)) : null;
		}
		if (trecho < SO_TOCOS + SEM_PAINEL) {
			return poste ? new Cerca(this.alturaDaCerca + 1, 0, emX) : null;
		}
		return poste ? new Cerca(this.alturaDaCerca + 1, 0, emX) : new Cerca(0, this.alturaDaCerca, emX);
	}

	// ================================================================================================ a mobília
	/**
	 * A mobília (as luzes de aproximação não nascem perto das rodovias, dos trilhos e das reservas de fora). No caminho do
	 * acidente (M4A2e1; o corredor), o estado é forçado depois dos sorteios de sempre (a sequência não muda): a luz de borda
	 * some ou quebra, a de aproximação some, quebra ou cai (a caída só dentro da cerca, em H), a biruta cai.
	 */
	private void mobilia(List<Trecho> rodovias, List<Ferrovias.Trilho> trilhos, List<Terminais.Reserva> reservas) {
		Medidas m = this.md;
		Sitio st = this.sitio;
		int meioLp = m.lp() / 2;
		int borda = m.meia() + m.acostamento();
		// os mastros de luz do pátio: entre as posições, antes da faixa das pontes de embarque, e nas duas pontas do pátio, a
		// cada 24 ao longo de v
		int u0 = st.uT() - m.la() / 2;
		int k = 0;
		List<int[]> mastros = new ArrayList<>();
		for (int i = 0; i + 1 < this.posicoes.length; i++) {
			mastros.add(new int[] {(this.posicoes[i] + this.posicoes[i + 1]) / 2, m.vTerminal0() - 22});
		}
		for (int v = m.vPatio0() + 4; v < m.vTerminal0() - 22; v += 24) {
			mastros.add(new int[] {u0 + 3, v});
			mastros.add(new int[] {u0 + m.la() - 4, v});
		}
		for (int[] c : mastros) {
			if (!this.pertoDeLote(c[0], c[1], 1)) {
				this.mastro(Coisa.MASTRO, c[0], c[1], 14 + (int) (this.dado(k, Aeroportos.C_MASTRO) * 5), k);
			}
			k++;
		}
		// as luzes de borda da pista, na beira do acostamento, a cada 20
		int kl = 0;
		for (int u = -meioLp + 2; u <= meioLp - 2; u += 20) {
			for (int lado : new int[] {-1, 1}) {
				int v = lado * borda;
				if (this.saidaEm(u) != Integer.MIN_VALUE && lado > 0) {
					continue;
				}
				int indice = kl++;
				double s = this.dado(indice, Aeroportos.C_LUZ);
				if (s < 0.25) {
					continue;
				}
				int estado = s < 0.55 ? 1 : 0;
				if (this.noCorredorLocal(u, v)) {
					// o acidente passou por cima: some ou quebra
					if (this.dado(indice, Aeroportos.C_LUZES_DO_ACIDENTE) < LUZ_SUMIDA_NO_ACIDENTE) {
						continue;
					}
					estado = 1;
				}
				this.objeto(Coisa.LUZ, u, v, 1, estado, 0, false);
			}
		}
		// as birutas: 1 ou 2, no fundo, perto das cabeceiras, viradas para o "vento"
		int birutas = 1 + (this.dado(0, Aeroportos.C_BIRUTA) < 0.5 ? 1 : 0);
		int vento = (int) (this.dado(0, Aeroportos.C_VENTO) * 4);
		for (int b = 0; b < birutas; b++) {
			int u = (b == 0 ? -1 : 1) * (meioLp - 60 - (int) (this.dado(b + 1, Aeroportos.C_BIRUTA) * 60));
			int v = -borda - 14;
			double s = this.dado(b + 11, Aeroportos.C_BIRUTA);
			int estadoDaBiruta = s < 0.45 ? 0 : s < 0.75 ? 1 : s < 0.9 ? 2 : 3;
			if (this.noCorredorLocal(u, v)) {
				// no caminho do acidente, a biruta caiu
				estadoDaBiruta = 3;
			}
			this.objeto(Coisa.BIRUTA, u, v, 5, estadoDaBiruta, (vento + (this.dado(b + 21, Aeroportos.C_VENTO) < 0.3 ? 1 : 0)) & 3, false);
		}
		// as luzes de aproximação: em 0, 1 ou 2 cabeceiras, no prolongamento do eixo a cada 30, e a barra a 150
		double ap = this.dado(0, Aeroportos.C_APROXIMACAO);
		int cabeceiras = ap < 0.25 ? 0 : ap < 0.7 ? 1 : 2;
		int primeira = this.dado(1, Aeroportos.C_APROXIMACAO) < 0.5 ? -1 : 1;
		for (int c = 0; c < cabeceiras; c++) {
			int sinal = c == 0 ? primeira : -primeira;
			for (int dist = 30; dist <= m.aproximacao(); dist += 30) {
				int u = sinal * (meioLp + dist);
				int[] vs = dist == 150 ? new int[] {-8, -4, 0, 4, 8} : new int[] {0};
				for (int v : vs) {
					if (Math.abs(u) == m.meiaU() || this.mastroDeAproximacaoBloqueado(u, v, rodovias, trilhos, reservas)) {
						continue;
					}
					int indice = k;
					double s = this.dado(k, Aeroportos.C_MASTRO);
					k++;
					if (s >= 0.8) {
						continue;
					}
					boolean fora = Math.abs(u) > m.meiaU();
					int estado = s < 0.6 ? 0 : 1;
					if (this.noCorredorLocal(u, v)) {
						// o acidente passou por cima: some, quebra ou cai (a caída só dentro da cerca, no chão em H)
						double f = this.dado(1000 + indice, Aeroportos.C_LUZES_DO_ACIDENTE);
						if (f < APROXIMACAO_NO_ACIDENTE[0]) {
							continue;
						}
						estado = f < APROXIMACAO_NO_ACIDENTE[1] || fora ? 1 : 2;
					}
					// o rumo: o das lascas do quebrado (as juntas em toda parte, 07/10/2026) e o lado da queda da caída
					this.objeto(Coisa.APROXIMACAO, u, v, 3, estado, (int) (this.dado(k, Aeroportos.C_LASCAS) * 4), fora);
				}
			}
		}
		// os tambores largados no pátio (os equipamentos de solo, o caminhão da escada, o trator e as carretas de bagagem, são
		// veículos do mod Carros desde o ajuste do M4A1, 07/10/2026: NoAeroporto, que foge deles pela chaoLivre)
		int ke = 0;
		for (int i = 0; i < this.posicoes.length; i++) {
			if (this.dado(i, Aeroportos.C_EQUIPAMENTO) >= 0.6) {
				continue;
			}
			int ui = this.posicoes[i];
			int vMeio = (m.vPatio0() + m.vTerminal0() - 22) / 2;
			if (this.dado(i + 400, Aeroportos.C_EQUIPAMENTO) < 0.5) {
				this.equipamento(Coisa.TAMBOR, ui + 11, vMeio + 3, 0, ke++);
			}
		}
	}

	/** O mastro (de luz do pátio) na coluna: 35% inteiro, 25% toco, 20% caído, 20% sumido (a regra do poste da Estrada). */
	private void mastro(Coisa coisa, int u, int v, int altura, int k) {
		double s = this.dado(k + 1000, Aeroportos.C_MASTRO);
		if (s >= ESTADOS_DO_MASTRO[2]) {
			return;
		}
		int estado = s < ESTADOS_DO_MASTRO[0] ? 0 : s < ESTADOS_DO_MASTRO[1] ? 1 : 2;
		int rumo = (int) (this.dado(k + 2000, Aeroportos.C_MASTRO) * 4);
		int alt = estado == 1 ? 1 + (int) (this.dado(k + 3000, Aeroportos.C_MASTRO) * 3) : altura;
		if (estado == 2) {
			// o caído deita no pátio: só onde o comprimento dele fica longe dos lotes e das ruas
			int[] d = this.passoLocal(rumo);
			if (this.pertoDeLote(u + d[0] * altura, v + d[1] * altura, 1) || this.pertoDeRua(u + d[0] * altura, v + d[1] * altura, 1)) {
				estado = 1;
				alt = 2;
			}
		}
		int jeito = 0;
		if (estado == 0) {
			// a coroa: as duas barras ou uma, e as luminárias que caíram (a abraçadeira vazia)
			jeito = this.dado(k * 8L, Aeroportos.C_COROA) < CHANCE_DUAS_BARRAS ? 1 : 0;
			for (int l = 0; l < 4; l++) {
				jeito |= this.dado(k * 8L + l + 1, Aeroportos.C_COROA) < CHANCE_LUMINARIA_CAIDA ? 2 << l : 0;
			}
		}
		this.objetos.add(new Objeto(coisa, this.sitio.x(u, v), this.sitio.z(u, v), alt, estado, rumo, false, 0, jeito));
	}

	/** O passo (du, dv) da planta que vai para o rumo do mundo (0 norte, 1 leste, 2 sul, 3 oeste). */
	private int[] passoLocal(int rumo) {
		int dx = rumo == 1 ? 1 : rumo == 3 ? -1 : 0;
		int dz = rumo == 2 ? 1 : rumo == 0 ? -1 : 0;
		return this.sitio.emX() ? new int[] {dx, this.sitio.sv() * dz} : new int[] {dz, this.sitio.sv() * dx};
	}

	private void equipamento(Coisa coisa, int u, int v, int rumo, int k) {
		if (!this.noPatio(u, v) || this.pertoDeLote(u, v, 1)) {
			return;
		}
		int estado = this.dado(k, Aeroportos.C_EQUIPAMENTO) < 0.15 ? 1 : 0;
		this.objeto(coisa, u, v, 1, estado, rumo & 3, false);
	}

	private void objeto(Coisa coisa, int u, int v, int altura, int estado, int rumo, boolean fora) {
		this.objetos.add(new Objeto(coisa, this.sitio.x(u, v), this.sitio.z(u, v), altura, estado, rumo, fora, 0, 0));
	}

	/** O passo {dx, dz} no mundo para o rumo (0 norte, 1 leste, 2 sul, 3 oeste). */
	public static int[] passo(int rumo) {
		return new int[] {rumo == 1 ? 1 : rumo == 3 ? -1 : 0, rumo == 2 ? 1 : rumo == 0 ? -1 : 0};
	}

	/**
	 * AS PEÇAS DO POSTE de um objeto da mobília (as juntas em toda parte, o pedido do dono de 07/10/2026: "O bloco de poste
	 * horizontal não se liga ao vertical... deveriam se unir de forma semelhante aos trilhos"), do pé (0, 0, 0: a coluna do
	 * objeto, um bloco acima do chão) para cima e para a ponta, com as peças e a regra única dos postes da rua (PostesDeLuz.Peca,
	 * JuntasDoPoste). 'alto' é quantos blocos de cano em pé: no mastro e na biruta, a altura do objeto; no de aproximação, do
	 * chão até a luz (o ChaoDoAeroporto mede o chão natural, fora da cerca). O que vai em cima do cano (a biruta, a luz de
	 * pista) não é peça: o ChaoDoAeroporto põe quando o cano chega inteiro.
	 * - o MASTRO inteiro: o cano e a COROA no alto: a barra de cima (a CRUZ, no eixo do rumo) com a PONTA dos dois lados e a
	 *   luminária pendurada em cada ponta pelo pescoço; nas duas barras (o bit 0 do jeito), a outra logo abaixo, no outro eixo.
	 *   A luminária que caiu (os bits 1 a 4) deixa a abraçadeira vazia. Antes: as luminárias do teto soltas em volta do alto,
	 *   10 px longe do cano;
	 * - o mastro toco, a biruta e o de aproximação quebrados: o cano com o TOCO no alto (as lascas para o rumo). Antes: o cano
	 *   cortado reto;
	 * - o mastro e a biruta caídos (e, desde o M4A2e1, a de aproximação caída no caminho do acidente): o TOCO no pé (as lascas
	 *   para o lado da queda), o pé partido encostado nele e o cano NO
	 *   CHÃO (o comprimento que a planta decidiu, deitar); na ponta do mastro deitado inteiro, a luminária caída. Antes: o
	 *   POSTE deitado na meia altura (6 px no ar) e a luminária do teto na ponta (11 px no ar).
	 */
	public static List<PostesDeLuz.Peca> pecas(Objeto o, int alto) {
		List<PostesDeLuz.Peca> pecas = new ArrayList<>();
		boolean caido = o.coisa() == Coisa.MASTRO && o.estado() == 2 || o.coisa() == Coisa.BIRUTA && o.estado() == 3
				|| o.coisa() == Coisa.APROXIMACAO && o.estado() == 2;
		boolean partido = o.coisa() == Coisa.MASTRO && o.estado() == 1 || o.coisa() == Coisa.APROXIMACAO && o.estado() == 1;
		boolean deCano = o.coisa() == Coisa.MASTRO || o.coisa() == Coisa.BIRUTA || o.coisa() == Coisa.APROXIMACAO;
		if (!deCano || alto <= 0) {
			return pecas;
		}
		int rumo = o.rumo() & 3;
		if (caido) {
			int[] d = passo(rumo);
			pecas.add(new PostesDeLuz.Peca(0, 0, 0, PostesDeLuz.Parte.POSTE, JuntasDoPoste.Forma.TOCO, rumo, false));
			for (int i = 1; i <= o.deitado(); i++) {
				boolean luminaria = o.coisa() == Coisa.MASTRO && i == o.inteiro();
				pecas.add(new PostesDeLuz.Peca(d[0] * i, 0, d[1] * i, luminaria ? PostesDeLuz.Parte.LUMINARIA_CAIDA : PostesDeLuz.Parte.DEITADO,
						i == 1 && !luminaria ? JuntasDoPoste.Forma.CAIDO_PARTIDO : JuntasDoPoste.Forma.RETO, rumo, false));
			}
			return pecas;
		}
		if (partido || o.coisa() != Coisa.MASTRO) {
			for (int y = 0; y < alto; y++) {
				boolean toco = partido && y == alto - 1;
				pecas.add(new PostesDeLuz.Peca(0, y, 0, PostesDeLuz.Parte.POSTE, toco ? JuntasDoPoste.Forma.TOCO : JuntasDoPoste.Forma.RETO, toco ? rumo : 0,
						false));
			}
			return pecas;
		}
		// o mastro inteiro: a coroa, pela regra das juntas numa grade com o cano, as barras e as luminárias (as que caíram
		// também: a abraçadeira fica, vazia)
		int topo = alto - 1;
		Map<Long, JuntasDoPoste.Tipo> grade = new HashMap<>();
		for (int y = 0; y <= topo; y++) {
			grade.put(chave3(0, y, 0), JuntasDoPoste.Tipo.POSTE);
		}
		int barras = (o.jeito() & 1) != 0 && topo >= 3 ? 2 : 1;
		List<int[]> lampadas = new ArrayList<>();
		for (int b = 0; b < barras; b++) {
			int eixo = (rumo + b) & 1;
			int y = topo - b;
			for (int lado = 0; lado < 2; lado++) {
				int[] d = passo(eixo + 2 * lado);
				grade.put(chave3(d[0], y, d[1]), eixo == 1 ? JuntasDoPoste.Tipo.BRACO_X : JuntasDoPoste.Tipo.BRACO_Z);
				grade.put(chave3(d[0], y - 1, d[1]), JuntasDoPoste.Tipo.PENDURADO);
				lampadas.add(new int[] {d[0], y - 1, d[1], b * 2 + lado, eixo});
			}
		}
		JuntasDoPoste.Grade g = (x, y, z) -> grade.getOrDefault(chave3(x, y, z), JuntasDoPoste.Tipo.NADA);
		for (int y = 0; y <= topo; y++) {
			JuntasDoPoste.Junta j = JuntasDoPoste.junta(g, 0, y, 0);
			pecas.add(new PostesDeLuz.Peca(0, y, 0, PostesDeLuz.Parte.POSTE, j.forma(), j.rumo(), false));
		}
		for (int[] l : lampadas) {
			JuntasDoPoste.Junta j = JuntasDoPoste.junta(g, l[0], l[1] + 1, l[2]);
			pecas.add(new PostesDeLuz.Peca(l[0], l[1] + 1, l[2], PostesDeLuz.Parte.BRACO, j.forma(), j.forma() == JuntasDoPoste.Forma.RETO ? l[4] : j.rumo(),
					false));
		}
		for (int[] l : lampadas) {
			if ((o.jeito() & 2 << l[3]) == 0) {
				pecas.add(new PostesDeLuz.Peca(l[0], l[1], l[2], PostesDeLuz.Parte.LUMINARIA, JuntasDoPoste.Forma.RETO, 0,
						JuntasDoPoste.debaixoDoBraco(g, l[0], l[1], l[2])));
			}
		}
		return pecas;
	}

	private static long chave3(int x, int y, int z) {
		return ((long) (x & 0xFFFFF) << 40) | ((long) (y & 0xFFFFF) << 20) | (z & 0xFFFFF);
	}

	/**
	 * O comprimento de cada caído (o mastro de luz e o poste da biruta), decidido aqui, depois de toda a mobília. No mundo,
	 * cada chunk põe só o pedaço dele, e não vê se o caminho falhou antes, no chunk vizinho: com a parada pelo mundo, 7,6%
	 * dos mastros caídos ficavam com a ponta solta, longe do toco (a revisão de 07/10/2026). Anda as colunas a partir do toco
	 * e para na primeira que não seria chão firme e livre em H (deitavel); as colunas do caminho ficam tomadas para os
	 * caídos seguintes.
	 */
	private void deitar() {
		Set<Long> tomadas = new HashSet<>();
		for (Objeto o : this.objetos) {
			tomadas.add(chave(o.x(), o.z()));
		}
		for (int i = 0; i < this.objetos.size(); i++) {
			Objeto o = this.objetos.get(i);
			int inteiro = o.inteiro();
			if (inteiro == 0) {
				continue;
			}
			int[] d = passo(o.rumo());
			int n = 0;
			while (n < inteiro) {
				int x = o.x() + d[0] * (n + 1);
				int z = o.z() + d[1] * (n + 1);
				if (tomadas.contains(chave(x, z)) || !this.deitavel(x, z)) {
					break;
				}
				n++;
			}
			for (int k = 1; k <= n; k++) {
				tomadas.add(chave(o.x() + d[0] * k, o.z() + d[1] * k));
			}
			this.objetos.set(i, new Objeto(o.coisa(), o.x(), o.z(), o.altura(), o.estado(), o.rumo(), o.fora(), n, o.jeito()));
		}
	}

	/**
	 * Na coluna (x, z), o caído fica no chão firme e livre em H? Não: fora da cerca (a mistura), na cerca, perto de uma rua
	 * (o meio-fio, os postes) ou de um lote, na cratera (o miolo, a borda com a laje de entulho, o pedaço arremessado), no
	 * buraco do asfalto (o ar, fora do deserto) e onde pode haver o monte da duna (em qualquer bioma: a planta não sabe o
	 * bioma da coluna, e por isso erra para o lado de deitar menos).
	 */
	boolean deitavel(int x, int z) {
		return this.firmeEmH(x, z) && !this.pertoDeRua(this.sitio.u(x, z), this.sitio.v(x, z), 1)
				&& !this.pertoDeLote(this.sitio.u(x, z), this.sitio.v(x, z), 1);
	}

	/**
	 * Na coluna (x, z), o chão é firme e livre em H pela conta (dentro da cerca, fora da linha dela, sem a cratera, o buraco e o monte
	 * da duna em qualquer bioma; desde o M4A2e1, sem o sulco do acidente)? O mastro inteiro só fica de pé onde a conta diz que sim
	 * (as juntas em toda parte, 07/10/2026): a coroa passa para as colunas vizinhas, e o chunk vizinho, que não vê o pé, põe a parte
	 * dele pela conta.
	 */
	public boolean firmeEmH(int x, int z) {
		if (!this.sitio.dentro(x, z) || this.cerca(x, z) != null) {
			return false;
		}
		if (this.caminho != null) {
			Marca mk = this.marca(x, z);
			if (mk != null && mk.sulco() != 0) {
				return false;
			}
		}
		int[] c = this.crateraEm(x, z);
		if (c != null && (c[0] > 0 || c[1] == 2 || c[2] > 0)) {
			return false;
		}
		Superficie s = this.superficie(x, z);
		if (s.pavimento() && s.tinta() == Tinta.NENHUMA && s.buraco()) {
			return false;
		}
		for (boolean arenoso : new boolean[] {false, true}) {
			double duna = this.duna(x, z, arenoso);
			if (duna > 0.5 && this.desgaste.ruido(x, z, 2.0, Aeroportos.R_DUNA) < duna && this.desgaste.ruido(x, z, 3.0, Aeroportos.R_MONTE) < duna - 0.35) {
				return false;
			}
		}
		return true;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/**
	 * O mastro de aproximação não nasce a menos de 16 de uma rodovia, de um trilho ou do acesso, nem dentro de uma vila ou
	 * metrópole (mais 16), nem numa cratera ou num lote.
	 */
	private boolean mastroDeAproximacaoBloqueado(int u, int v, List<Trecho> rodovias, List<Ferrovias.Trilho> trilhos,
			List<Terminais.Reserva> reservas) {
		int x = this.sitio.x(u, v);
		int z = this.sitio.z(u, v);
		return this.pertoDoQueFicaFora(x, z, 16, rodovias, trilhos, reservas) || this.pertoDeLote(u, v, 2)
				|| this.crateraEm(x, z) != null && this.crateraEm(x, z)[0] > 0;
	}

	/**
	 * A coluna (x, z) fica a menos de 'folga' de uma rodovia (com a borda dela), do acesso, de um trilho (com a folga dele), de uma
	 * reserva da ferrovia, ou dentro de uma vila ou metrópole (o raio mais a folga)? O que fica fora da cerca (as luzes de
	 * aproximação, o corredor do acidente) foge disso.
	 */
	private boolean pertoDoQueFicaFora(int x, int z, int folga, List<Trecho> rodovias, List<Ferrovias.Trilho> trilhos,
			List<Terminais.Reserva> reservas) {
		List<Trecho> todos = new ArrayList<>(rodovias);
		todos.add(this.acesso);
		for (Trecho t : todos) {
			if (Povoados.indicesPerto(t, x, z, x, z, folga + t.via().borda) != null) {
				Povoados.Posicao p = Povoados.posicao(t, x + 0.5, z + 0.5);
				if (p != null && Math.abs(p.lado()) < folga + t.via().borda) {
					return true;
				}
			}
		}
		for (Ferrovias.Trilho t : trilhos) {
			if (Povoados.indicesPerto(t.trecho(), x, z, x, z, folga + t.folga()) != null) {
				return true;
			}
		}
		for (Terminais.Reserva q : reservas) {
			if (q.distancia(x + 0.5, z + 0.5) < folga) {
				return true;
			}
		}
		for (Povoado no : this.povoados.nosPerto(x, z, 1)) {
			if (no.distancia(x, z) < no.raio() + folga) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Os objetos cuja coluna (ou o comprimento deitado, no caído) encosta no retângulo [x0, x1] × [z0, z1].
	 */
	public List<Objeto> objetosEm(int x0, int z0, int x1, int z1) {
		List<Objeto> perto = new ArrayList<>();
		for (Objeto o : this.objetos) {
			// a coroa do mastro inteiro passa 1 bloco para cada lado (as juntas em toda parte, 07/10/2026)
			int alcance = Math.max(o.deitado(), o.coisa() == Coisa.BIRUTA ? 5 : o.coisa() == Coisa.MASTRO && o.estado() == 0 ? 1 : 0);
			if (o.x() + alcance >= x0 && o.x() - alcance <= x1 && o.z() + alcance >= z0 && o.z() - alcance <= z1) {
				perto.add(o);
			}
		}
		return perto;
	}

	// ========================================================================================= o acidente (M4A2e1)
	/**
	 * O ACIDENTE de avião (M4A2e1, 08/10/2026; o plano do M4A2, 5 e 8.3; o estudo da destruição, 4.1 G e 5.2; a crítica, 7 e 8;
	 * proposta do agente): em CHANCE_ACIDENTE_REGIONAL ou CHANCE_ACIDENTE_INTERNACIONAL dos aeroportos, um de três tipos, numa ponta
	 * sorteada (s):
	 * - a SAÍDA pelo fim da pista: o avião deixa a pista de 40 a 120 antes da ponta, passa a área de parada e a terra, rompe a
	 *   cerca e para (o meio dele) até ALEM_DA_CERCA − BORDA_DO_CORREDOR − a meia largura além dela; o sulco na terra do caminho
	 *   todo, o risco e a fuligem do freio no pavimento;
	 * - a QUEDA antes da pista: o primeiro toque fica entre a cerca e o mesmo limite além dela (a crítica, 7: o corredor, com a
	 *   borda, nunca passa de 60 além da cerca), e o campo de destroços corre para a pista pela cerca rompida (o caminho do porte,
	 *   de 30 a 300 blocos); o sulco só no começo (de 20 a 45% do caminho);
	 * - NA PISTA: o caminho do porte ao longo dela, e o destroço principal (o centro do fogo) e o fim saem da pista para a terra, do
	 *   lado da taxiway ou do lado de fora (nunca na taxiway paralela; o destroço principal e as colunas a 3 dele, em cruz, fora do
	 *   pavimento, também das saídas da pista); se nenhum lado serve, o caminho fica reto na pista, com o destroço principal nela;
	 *   em metade dos aeroportos com a fileira de crateras, o toque é numa delas.
	 * O porte, o fogo (o centro no destroço principal, o mesmo ponto com fogo ou sem: o fim do caminho na saída, de 75 a 95% dele
	 * nos outros; o raio, de meia a uma meia largura, entre 5 e 25) e o sulco (a meia largura de 1 a 4) também sorteados. Todos os
	 * sorteios antes de conferir: a sequência não muda se algo não couber. O corredor confere (serve); se não serve, o ângulo
	 * zera; depois o caminho fica dentro da cerca; depois, nenhum acidente (acidenteRecusado). O rombo na cerca só se abre onde o
	 * núcleo do corredor cruza a linha dela (travessia).
	 */
	private void planejarAcidente(Greide greide, List<Trecho> rodovias, List<Ferrovias.Trilho> trilhos, List<Terminais.Reserva> reservas) {
		Medidas m = this.md;
		boolean grande = this.sitio.classe() == Classe.INTERNACIONAL;
		double tem = this.dado(0, Aeroportos.C_ACIDENTE);
		double qualTipo = this.dado(1, Aeroportos.C_ACIDENTE);
		int s = this.dado(2, Aeroportos.C_ACIDENTE) < 0.5 ? 1 : -1;
		double qualPorte = this.dado(3, Aeroportos.C_ACIDENTE);
		boolean naCratera = this.dado(4, Aeroportos.C_ACIDENTE) < CHANCE_NA_CRATERA;
		double qualCratera = this.dado(5, Aeroportos.C_ACIDENTE);
		int rasgoSorteado = 2 + (int) (this.dado(6, Aeroportos.C_ACIDENTE) * 5);
		double aoLongo = this.dado(0, Aeroportos.C_TOQUE);
		double lateral = this.dado(1, Aeroportos.C_TOQUE) * 2 - 1;
		double torto = this.dado(2, Aeroportos.C_TOQUE) * 2 - 1;
		boolean praTaxiway = this.dado(3, Aeroportos.C_TOQUE) < 0.5;
		double onde = this.dado(4, Aeroportos.C_TOQUE);
		double quanto = this.dado(0, Aeroportos.C_CAMINHO);
		double largoDoSulco = this.dado(1, Aeroportos.C_CAMINHO);
		double longoDoSulco = this.dado(2, Aeroportos.C_CAMINHO);
		double comFogo = this.dado(0, Aeroportos.C_FOGO);
		double tamanhoDoFogo = this.dado(1, Aeroportos.C_FOGO);
		double ondeDoFogo = this.dado(2, Aeroportos.C_FOGO);
		if (tem >= (grande ? CHANCE_ACIDENTE_INTERNACIONAL : CHANCE_ACIDENTE_REGIONAL)) {
			return;
		}
		TipoDeAcidente tipo = qualTipo < TIPOS_DE_ACIDENTE[0] ? TipoDeAcidente.SAIDA_DE_PISTA
				: qualTipo < TIPOS_DE_ACIDENTE[1] ? TipoDeAcidente.QUEDA_ANTES : TipoDeAcidente.NA_PISTA;
		double[] chances = grande ? PORTES_NO_INTERNACIONAL : PORTES_NO_REGIONAL;
		int porte = 0;
		while (porte < chances.length - 1 && qualPorte >= chances[porte]) {
			porte++;
		}
		double ml = MEIA_LARGURA_DO_PORTE[porte];
		double comprimento = CAMINHO_DO_PORTE[porte][0] + quanto * (CAMINHO_DO_PORTE[porte][1] - CAMINHO_DO_PORTE[porte][0]);
		double meioLp = m.lp() / 2.0;
		// o destroço principal (o centro do fogo, com fogo ou sem): o fim do caminho na saída, de 75 a 95% dele nos outros
		double tFogo = tipo == TipoDeAcidente.SAIDA_DE_PISTA ? 1 : 0.75 + 0.2 * ondeDoFogo;
		// até onde, além da cerca, o caminho pode ir: o núcleo (a meia largura) e a borda cabem nos 60, com a FOLGA_DO_CORREDOR
		double alem = Math.max(0, ALEM_DA_CERCA - BORDA_DO_CORREDOR - ml - FOLGA_DO_CORREDOR);
		int cratera = -1;
		List<Caminho> tentativas = new ArrayList<>();
		switch (tipo) {
			case SAIDA_DE_PISTA -> {
				double u0 = s * (meioLp - 40 - 80 * aoLongo);
				double v0 = lateral * 0.5 * m.meia();
				tentativas.add(saida(s, u0, v0, m.meiaU() + alem * onde, torto * 8, ml));
				tentativas.add(saida(s, u0, v0, m.meiaU() + alem * onde, 0, ml));
				tentativas.add(saida(s, u0, v0, m.meiaU() - ml - 2, 0, ml));
			}
			case QUEDA_ANTES -> {
				double v0 = lateral * 0.7 * m.meia();
				tentativas.add(queda(s, m.meiaU() + alem * onde, v0, torto * 6, comprimento, ml));
				tentativas.add(queda(s, m.meiaU() + alem * onde, v0, 0, comprimento, ml));
				tentativas.add(queda(s, m.meiaU() - ml - 2, v0, 0, comprimento, ml));
			}
			default -> {
				List<Integer> fileira = new ArrayList<>();
				for (int i = 0; i < this.crateras.size(); i++) {
					if (this.crateras.get(i).tipo() == 0) {
						fileira.add(i);
					}
				}
				int sentido = s;
				double u0;
				double v0;
				if (naCratera && !fileira.isEmpty()) {
					cratera = fileira.get(Math.min(fileira.size() - 1, (int) (qualCratera * fileira.size())));
					double[] c = this.naPlanta(this.crateras.get(cratera).x(), this.crateras.get(cratera).z());
					u0 = c[0];
					v0 = c[1];
					// cabe no sentido sorteado? senão, no outro; senão, mais curto
					if (sentido * u0 + comprimento > meioLp - 30) {
						sentido = -sentido;
					}
					comprimento = Math.min(comprimento, meioLp - 30 - sentido * u0);
				} else {
					u0 = sentido * (-meioLp + 30 + aoLongo * (m.lp() - 60 - comprimento));
					v0 = lateral * 0.5 * m.meia();
				}
				int borda = m.meia() + m.acostamento();
				// o destroço principal (em tFogo) e o fim na terra, do lado da taxiway (sem entrar nela) ou do lado de fora (sem
				// encostar na cerca do fundo): o caminho é reto, o v anda na proporção de t, e o v do fim sai da faixa em que os dois
				// ficam nela, com o desvio de até 30 graus (antes, só o fim: o destroço principal caía no pavimento em ~1 de 6, a
				// revisão de 08/10/2026)
				double[][] lados = {{borda + 4, this.vLimiteDoCorredor() - ml - FOLGA_DO_CORREDOR},
						{m.vFundo() + 1 + ml + FOLGA_DO_CORREDOR, -borda - 4}};
				int primeiro = praTaxiway ? 0 : 1;
				for (int i = 0; i < 2; i++) {
					double[] faixa = lados[(primeiro + i) % 2];
					double baixo = Math.max(Math.max(faixa[0], v0 + (faixa[0] - v0) / tFogo), v0 - MAIOR_DESVIO * comprimento);
					double alto = Math.min(Math.min(faixa[1], v0 + (faixa[1] - v0) / tFogo), v0 + MAIOR_DESVIO * comprimento);
					if (alto >= baixo) {
						tentativas.add(naPista(sentido, u0, v0, baixo + onde * (alto - baixo), comprimento, ml));
					}
				}
				tentativas.add(naPista(sentido, u0, v0, v0, comprimento, ml));
			}
		}
		Caminho escolhido = null;
		for (Caminho c : tentativas) {
			if (c == null) {
				continue;
			}
			// na pista, quem sai dela tem o destroço principal na terra (uma saída da pista, no caminho, também é pavimento)
			if (tipo == TipoDeAcidente.NA_PISTA && c.dv() != 0 && !this.naTerra(c.u(tFogo), c.v(tFogo))) {
				continue;
			}
			if (this.serve(c, greide, rodovias, trilhos, reservas)) {
				escolhido = c;
				break;
			}
		}
		if (escolhido == null) {
			this.acidenteRecusado = true;
			return;
		}
		this.caminho = escolhido;
		this.rasgo = rasgoSorteado;
		this.travessia = this.travessia(escolhido);
		this.fogoU = escolhido.u(tFogo);
		this.fogoV = escolhido.v(tFogo);
		this.raioDoFogo = comFogo < FOGO_DO_TIPO[tipo.ordinal()] ? Math.max(5, Math.min(25, ml * (0.5 + 0.5 * tamanhoDoFogo))) : 0;
		this.meiaDoSulco = Math.min(4, Math.max(1, Math.round(ml / 9.0 + largoDoSulco)));
		this.sulcoAte = tipo == TipoDeAcidente.QUEDA_ANTES ? 0.2 + 0.25 * longoDoSulco : 1;
		this.riscoAte = tipo == TipoDeAcidente.QUEDA_ANTES ? 0.6 : tipo == TipoDeAcidente.SAIDA_DE_PISTA ? 1 : 0.9;
		this.meiaDoRisco = 1.5 + ml / 12;
		double[] toque = this.noMundo(escolhido.u0(), escolhido.v0());
		double[] direcao = this.direcaoNoMundo(escolhido.du(), escolhido.dv());
		double[] fogo = this.noMundo(this.fogoU, this.fogoV);
		this.acidente = new Acidente(tipo, toque[0], toque[1], direcao[0], direcao[1], escolhido.comprimento(), ml, fogo[0], fogo[1], this.raioDoFogo,
				PORTES[porte], cratera);
	}

	/** A saída pelo fim da pista: de (u0, v0) para a ponta s, até o meio do avião em |u| = fim, no ângulo (graus); null se não anda. */
	private static Caminho saida(int s, double u0, double v0, double fim, double angulo, double meiaLargura) {
		double a = Math.toRadians(angulo);
		double comprimento = (fim - Math.abs(u0)) / Math.cos(a);
		return comprimento < 4 ? null : new Caminho(u0, v0, s * Math.cos(a), Math.sin(a), comprimento, meiaLargura);
	}

	/** A queda antes da pista: o primeiro toque em |u| = toque, na ponta s, e o caminho para a pista, no ângulo (graus). */
	private static Caminho queda(int s, double toque, double v0, double angulo, double comprimento, double meiaLargura) {
		double a = Math.toRadians(angulo);
		return new Caminho(s * toque, v0, -s * Math.cos(a), Math.sin(a), comprimento, meiaLargura);
	}

	/** Na pista: de (u0, v0) para o sentido, até o fim do caminho em v = vFim; null se o desvio passa de 30 graus (MAIOR_DESVIO). */
	private static Caminho naPista(int sentido, double u0, double v0, double vFim, double comprimento, double meiaLargura) {
		double seno = Math.max(-MAIOR_DESVIO, Math.min(MAIOR_DESVIO, (vFim - v0) / comprimento));
		if (Math.abs(vFim - v0) > MAIOR_DESVIO * comprimento + 1e-9) {
			return null;
		}
		return new Caminho(u0, v0, sentido * Math.sqrt(1 - seno * seno), seno, comprimento, meiaLargura);
	}

	/** O maior v do corredor: antes do acostamento da taxiway paralela. */
	private int vLimiteDoCorredor() {
		return this.md.vTaxi() - this.md.meiaTaxi() - this.md.acostamentoTaxi() - 1;
	}

	/**
	 * O ponto (u, v) da planta (o destroço principal do acidente na pista) fica na terra? A coluna dele e as a 3 dela, em cruz,
	 * dentro da cerca e fora do pavimento (a pista, o acostamento, as saídas, a taxiway).
	 */
	private boolean naTerra(double u, double v) {
		int uc = (int) Math.round(u);
		int vc = (int) Math.round(v);
		for (int[] d : new int[][] {{0, 0}, {3, 0}, {-3, 0}, {0, 3}, {0, -3}}) {
			int x = this.sitio.x(uc + d[0], vc + d[1]);
			int z = this.sitio.z(uc + d[0], vc + d[1]);
			if (!this.sitio.dentro(x, z) || this.superficieSemMarca(x, z, uc + d[0], vc + d[1]).pavimento()) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Onde o NÚCLEO do caminho cruza a linha da cerca de uma ponta (|u| = meiaU): {o u da linha, o menor v, o maior v} das colunas
	 * da linha no núcleo (as mesmas do noCorredor); null se o núcleo não chega a nenhuma das duas (o caminho que para antes da
	 * cerca, ou o toque dentro dela). O rombo da cerca é isto mais o rasgo, ao longo dela.
	 */
	private int[] travessia(Caminho c) {
		Medidas m = this.md;
		for (int u : new int[] {-m.meiaU(), m.meiaU()}) {
			int menor = Integer.MAX_VALUE;
			int maior = Integer.MIN_VALUE;
			for (int v = m.vFundo(); v <= m.vFrente(); v++) {
				if (c.distancia(u, v) <= c.meiaLargura()) {
					menor = Math.min(menor, v);
					maior = Math.max(maior, v);
				}
			}
			if (menor <= maior) {
				return new int[] {u, menor, maior};
			}
		}
		return null;
	}

	/**
	 * O corredor do caminho serve? O núcleo (e, fora da cerca, a borda) fica de vFundo + 1 até antes da taxiway (vLimiteDoCorredor),
	 * fora dos lotes e das ruas; fora da cerca, só além das pontas, a no máximo ALEM_DA_CERCA dela, a LONGE_DO_CORREDOR das
	 * rodovias, do acesso, dos trilhos, das reservas e dos povoados; e o chão cru na ponta de fora do núcleo (até 3 medidas por
	 * tentativa que sai da cerca, que contam no custo: a saída e a queda conferem até duas assim, de 0 a 6 medidas no todo) a até
	 * DESNIVEL_DO_CORREDOR de H. A grade é de 2 blocos (de 4 nas ruas e no que fica fora): cada ponto vale pelo
	 * corredor alargado de 1,5 e os limites ficam 1 bloco para dentro (a coluna mais perto de um ponto fica a até 1 dele em cada
	 * eixo); os lotes e as ruas, com 2 e 4 de folga.
	 */
	private boolean serve(Caminho c, Greide greide, List<Trecho> rodovias, List<Ferrovias.Trilho> trilhos, List<Terminais.Reserva> reservas) {
		Medidas m = this.md;
		double alcance = c.meiaLargura() + BORDA_DO_CORREDOR + 1.5;
		int u0 = (int) Math.floor(Math.min(c.u(0), c.u(1)) - alcance);
		int u1 = (int) Math.ceil(Math.max(c.u(0), c.u(1)) + alcance);
		int v0 = (int) Math.floor(Math.min(c.v(0), c.v(1)) - alcance);
		int v1 = (int) Math.ceil(Math.max(c.v(0), c.v(1)) + alcance);
		int vMinimo = m.vFundo() + 2;
		int vMaximo = this.vLimiteDoCorredor() - 1;
		boolean sai = false;
		for (int u = u0, iu = 0; u <= u1; u += 2, iu++) {
			for (int v = v0, iv = 0; v <= v1; v += 2, iv++) {
				double d = c.distancia(u, v);
				if (d > alcance) {
					continue;
				}
				boolean nucleo = d <= c.meiaLargura() + 1.5;
				boolean dentro = Math.abs(u) <= m.meiaU();
				if (!nucleo && dentro) {
					// dentro da cerca, o chão é H com ou sem o acidente: a borda não conta
					continue;
				}
				if (v < vMinimo || v > vMaximo) {
					return false;
				}
				boolean deQuatro = (iu & 1) == 0 && (iv & 1) == 0;
				if (!dentro) {
					sai |= nucleo;
					if (Math.abs(u) - m.meiaU() > ALEM_DA_CERCA - 1) {
						return false;
					}
					if (deQuatro && this.pertoDoQueFicaFora(this.sitio.x(u, v), this.sitio.z(u, v), LONGE_DO_CORREDOR + 3, rodovias, trilhos, reservas)) {
						return false;
					}
				} else if (this.pertoDeLote(u, v, 2) || deQuatro && this.pertoDeRua(u, v, 4)) {
					return false;
				}
			}
		}
		if (!sai) {
			return true;
		}
		// a ponta de fora: o chão cru ali perto de H (senão, o corte ou o aterro do corredor ficaria fundo demais)
		boolean noFim = Math.abs(c.u(1)) >= Math.abs(c.u(0));
		double t = noFim ? 1 : 0;
		double sinal = noFim ? 1 : -1;
		double pu = c.u(t);
		double pv = c.v(t);
		double[][] pontos = {{pu + sinal * c.du() * c.meiaLargura() * 0.8, pv + sinal * c.dv() * c.meiaLargura() * 0.8},
				{pu - c.dv() * c.meiaLargura() * 0.8, pv + c.du() * c.meiaLargura() * 0.8}, {pu + c.dv() * c.meiaLargura() * 0.8, pv - c.du() * c.meiaLargura() * 0.8}};
		for (double[] q : pontos) {
			int u = (int) Math.round(q[0]);
			int v = (int) Math.round(q[1]);
			if (Math.abs(u) <= m.meiaU()) {
				continue;
			}
			this.medidas++;
			if (Math.abs(greide.chaoEm(this.sitio.x(u, v), this.sitio.z(u, v)) - this.h) > DESNIVEL_DO_CORREDOR) {
				return false;
			}
		}
		return true;
	}

	/**
	 * A MARCA do acidente na coluna (x, z) do mundo (no corredor, dentro ou fora da cerca); null sem marca. Fora da cerca, a
	 * coluna conta como terra (o chão natural).
	 */
	public Marca marca(int x, int z) {
		if (this.caminho == null) {
			return null;
		}
		int u = this.sitio.u(x, z);
		int v = this.sitio.v(x, z);
		if (!this.noCorredorLocal(u, v)) {
			return null;
		}
		boolean pavimento = this.sitio.dentro(x, z) && this.superficieSemMarca(x, z, u, v).pavimento();
		return this.marcaEm(x, z, u, v, pavimento);
	}

	/**
	 * A marca, só no corredor (o núcleo): a FULIGEM no círculo do fogo (a beira irregular: de 0,7 a 1,25 do raio, pelo ruído); no
	 * pavimento, do toque até riscoAte, o RISCO (a meia largura do risco, onde o ruído deixa: o rachado) e a fuligem do arrasto
	 * (mais no começo); na terra, do toque até sulcoAte e longe das crateras, o SULCO (a meia largura do sulco, mais fina no primeiro
	 * toque e no fim; a beira irregular; 2 de fundo no meio do largo, 1 na beira) e a terra jogada dos dois lados (em 70% das
	 * colunas da beira).
	 */
	private Marca marcaEm(int x, int z, int u, int v, boolean pavimento) {
		Caminho c = this.caminho;
		if (c == null || c.distancia(u, v) > c.meiaLargura()) {
			return null;
		}
		boolean fuligem = false;
		if (this.raioDoFogo > 0) {
			double d = Math.hypot(u - this.fogoU, v - this.fogoV);
			fuligem = d < this.raioDoFogo * (0.7 + 0.55 * this.desgaste.ruido(x, z, 3.0, Aeroportos.R_FULIGEM));
		}
		boolean riscado = false;
		int sulco = 0;
		double t = c.t(u, v);
		double w = Math.abs(c.lado(u, v));
		if (t >= 0 && t <= 1) {
			if (pavimento) {
				if (t <= this.riscoAte && w <= this.meiaDoRisco + 1) {
					riscado = w <= this.meiaDoRisco && this.desgaste.ruido(x, z, 2.0, Aeroportos.R_SULCO) < 0.62;
					fuligem |= this.desgaste.ruido(x, z, 4.0, Aeroportos.R_FULIGEM) < 0.22 + 0.25 * (1 - t / this.riscoAte);
				}
			} else if (t <= this.sulcoAte && this.semCratera(x, z)) {
				// o sulco afina no primeiro toque e no fim (sem a ponta cortada reta), com a beira irregular
				double comeco = 0.45 + 0.55 * t / (0.12 * this.sulcoAte);
				double fim = 0.2 + (this.sulcoAte - t) / (0.15 * this.sulcoAte);
				double largura = this.meiaDoSulco * Math.min(1, Math.min(comeco, fim));
				double beira = largura + 1.2 * (this.desgaste.ruido(x, z, 2.0, Aeroportos.R_SULCO) - 0.5);
				if (w <= beira) {
					sulco = w <= beira - 1.5 && largura >= 2 ? -2 : -1;
				} else if (w <= beira + 1.5 && this.desgaste.dado(x, z, Aeroportos.R_SULCO) < 0.7) {
					sulco = 1;
				}
			}
		}
		return fuligem || riscado || sulco != 0 ? new Marca(sulco, fuligem, riscado) : null;
	}

	/** Nenhuma cratera mexe no chão da coluna (o miolo, a borda, o pedaço arremessado)? */
	private boolean semCratera(int x, int z) {
		int[] c = this.crateraEm(x, z);
		return c == null || c[0] == 0 && c[1] == 0 && c[2] == 0;
	}

	/**
	 * O CHÃO PARA OS DESTROÇOS (a crítica do M4A2, 2 e 6): o topo do chão da coluna (x, z) pela conta, {o mais baixo, o mais alto}
	 * nas duas hipóteses de bioma (a planta não sabe o bioma da coluna: no deserto, o buraco do asfalto é de areia e o monte da duna
	 * é de areia; fora dele, o buraco é ar e o monte é de pedregulho, um arbusto ou nada). Dentro da cerca: H, o fundo do miolo da
	 * cratera, o sulco (o fundo, ou a terra jogada em H + 1), o buraco (H − 1) e o monte da duna (H + 1), a laje de entulho e o
	 * pedaço arremessado da borda da cratera (o alto vai a H + 1). Fora da cerca, só no núcleo do corredor do acidente (H, com o
	 * sulco); null no resto (a mistura e a borda do corredor voltam ao chão de antes, que a conta não sabe). O ChaoDoAeroporto
	 * escreve o mesmo (o que conferir antes de mexer, no doc 12).
	 */
	public int[] chaoDoDestroco(int x, int z) {
		int u = this.sitio.u(x, z);
		int v = this.sitio.v(x, z);
		if (!this.sitio.dentro(x, z)) {
			if (this.foraDoNucleo(x, z) > 0) {
				return null;
			}
			Marca mk = this.marcaEm(x, z, u, v, false);
			int y = this.h + (mk == null ? 0 : mk.sulco());
			return new int[] {y, y};
		}
		int[] c = this.crateraEm(x, z);
		if (c != null && c[0] > 0) {
			return new int[] {this.h - c[0], this.h - c[0]};
		}
		Superficie s = this.superficie(x, z);
		Marca mk = this.marcaEm(x, z, u, v, s.pavimento());
		if (mk != null && mk.sulco() != 0) {
			return new int[] {this.h + mk.sulco(), this.h + mk.sulco()};
		}
		boolean buraco = s.pavimento() && s.tinta() == Tinta.NENHUMA && s.buraco();
		int baixo = Integer.MAX_VALUE;
		int alto = Integer.MIN_VALUE;
		for (boolean arenoso : new boolean[] {false, true}) {
			double duna = this.duna(x, z, arenoso);
			boolean coberta = duna > 0 && this.desgaste.ruido(x, z, 2.0, Aeroportos.R_DUNA) < duna;
			int topo = buraco && !arenoso && !coberta ? this.h - 1 : this.h;
			boolean monte = coberta && duna > 0.5 && this.desgaste.ruido(x, z, 3.0, Aeroportos.R_MONTE) < duna - 0.35;
			baixo = Math.min(baixo, topo);
			alto = Math.max(alto, monte ? this.h + 1 : topo);
		}
		if (c != null && (c[1] == 2 || c[2] > 0)) {
			alto = Math.max(alto, this.h + 1);
		}
		return new int[] {baixo, alto};
	}

	/**
	 * A coluna (x, z) é chão firme para um destroço (a crítica do M4A2, 6)? A conta sabe o topo, ele é o mesmo nas duas hipóteses de
	 * bioma (sem o monte da duna, o buraco, a laje e o pedaço da cratera) e não é a linha da cerca. A mobília (objetoNa), os lotes e
	 * as ruas ficam por conta de quem põe.
	 */
	public boolean firmeParaDestroco(int x, int z) {
		int[] c = this.chaoDoDestroco(x, z);
		return c != null && c[0] == c[1] && (!this.sitio.dentro(x, z) || this.cerca(x, z) == null);
	}

	/**
	 * A DUNA cobre o topo da coluna (x, z) em alguma das duas hipóteses de bioma (a areia no deserto, a cobertura fora dele: o
	 * ChaoDoAeroporto.superficie põe a duna por cima do chão, também do queimado)? Fora do miolo da cratera e do sulco do acidente
	 * (o ChaoDoAeroporto não põe a duna neles), a mesma conta do chaoDoDestroco. M4A2e2 (08/10/2026, a revisão; proposta do agente): o
	 * mod Carros não queima o chão das cenas dele onde a duna cobre (o concreto queimado saía no meio da areia); a coluna coberta sem o
	 * monte dá o mesmo topo nas duas hipóteses e passava como firme.
	 */
	public boolean cobertaPelaDuna(int x, int z) {
		if (!this.sitio.dentro(x, z)) {
			return false;
		}
		int[] c = this.crateraEm(x, z);
		if (c != null && c[0] > 0) {
			return false;
		}
		Superficie s = this.superficie(x, z);
		Marca mk = s.base() == Base.TERRA ? this.marca(x, z) : null;
		if (mk != null && mk.sulco() != 0) {
			return false;
		}
		for (boolean arenoso : new boolean[] {false, true}) {
			double duna = this.duna(x, z, arenoso);
			if (duna > 0 && this.desgaste.ruido(x, z, 2.0, Aeroportos.R_DUNA) < duna) {
				return true;
			}
		}
		return false;
	}

	// ======================================================================================= os lugares de avião
	private void planejarLugares() {
		Medidas m = this.md;
		int vMeio = (m.vPatio0() + m.vTerminal0()) / 2;
		for (int ui : this.posicoes) {
			this.lugar(ui, vMeio, 0, 1, m.larguraPosicao(), Onde.POSICAO);
		}
		for (Predio p : this.predios) {
			if (p.tipo() == Tipo.HANGAR && p.largura() >= 24 && p.profundidade() >= 24) {
				int u = this.sitio.u((p.x0() + p.x1()) / 2, (p.z0() + p.z1()) / 2);
				int v = this.sitio.v((p.x0() + p.x1()) / 2, (p.z0() + p.z1()) / 2);
				this.lugar(u, v, 0, -1, Math.min(p.largura(), p.profundidade()) - 4, Onde.HANGAR);
			}
		}
		double terco = m.lp() / 3.0;
		int sentido = this.dado(7, Aeroportos.C_EQUIPAMENTO) < 0.5 ? 1 : -1;
		// a pista, a taxiway e fora da pista: o lugar que cai no caminho do acidente (M4A2e1) sai da lista (os sorteios ficam)
		int up = (int) ((this.dado(8, Aeroportos.C_EQUIPAMENTO) * 2 - 1) * terco);
		if (this.livreDoAcidente(up, 0, 2 * m.meia() + 1)) {
			this.lugar(up, 0, sentido, 0, 2 * m.meia() + 1, Onde.PISTA);
		}
		int ut = (int) ((this.dado(9, Aeroportos.C_EQUIPAMENTO) * 2 - 1) * (this.taxiU1 - this.taxiU0) / 2.0 + (this.taxiU0 + this.taxiU1) / 2.0);
		if (this.livreDoAcidente(ut, m.vTaxi(), 2 * m.meiaTaxi() + 1)) {
			this.lugar(ut, m.vTaxi(), -sentido, 0, 2 * m.meiaTaxi() + 1, Onde.TAXIWAY);
		}
		int uf = (int) ((this.dado(10, Aeroportos.C_EQUIPAMENTO) * 2 - 1) * terco);
		int vf = -(m.meia() + m.acostamento() + 22);
		if (this.livreDoAcidente(uf, vf, 30)) {
			this.lugar(uf, vf, sentido, 1, 30, Onde.FORA_DA_PISTA);
		}
		this.aviacaoGeral();
	}

	/**
	 * O lugar de avião em (u, v), de 'tamanho' de vão, fica longe do corredor do acidente? O avião dele (até LONGE_DO_ACIDENTE de
	 * meia envergadura) não encosta no corredor.
	 */
	private boolean livreDoAcidente(int u, int v, int tamanho) {
		return this.caminho == null || this.caminho.distancia(u, v) > this.caminho.meiaLargura() + Math.max(tamanho / 2.0, LONGE_DO_ACIDENTE);
	}

	/**
	 * A AVIAÇÃO GERAL (M4A2e1; o plano do M4A2, 5: o lugar novo, um na frente de cada hangarzinho, que tem 10 x 10 por dentro e
	 * não cabe o avião): no pátio dele (da taxiway até a fachada), o ponto mais perto do meio com as colunas a até MEIO_DA_AVIACAO
	 * em chão firme e livre (chaoLivre: fora das crateras, dos buracos, das dunas e da mobília; sem nenhum, o hangarzinho fica sem o
	 * lugar), o nariz para o hangarzinho ou para a taxiway, girado um pouco. O tamanho (12, a largura do pátio) vale só como dica (a
	 * crítica, 21): quem põe o avião confere o chão dele. Vem no fim da lista: o NoAeroporto só lê a POSICAO.
	 */
	private void aviacaoGeral() {
		Medidas m = this.md;
		int k = 0;
		for (int i = 0; i < this.predios.size(); i++) {
			Predio p = this.predios.get(i);
			if (p.tipo() != Tipo.HANGAR || Math.min(p.largura(), p.profundidade()) >= 24) {
				continue;
			}
			int[] l = this.lotes.get(i);
			double frente = this.dado(2L * k, Aeroportos.C_AVIACAO_GERAL);
			double giro = this.dado(2L * k + 1, Aeroportos.C_AVIACAO_GERAL);
			k++;
			int v0 = m.vTaxi() + m.meiaTaxi() + 1;
			int v1 = l[1] - 1;
			double[] meio = this.meioLivre((l[0] + l[2]) / 2.0, (v0 + v1) / 2.0, l[0] + MEIO_DA_AVIACAO, l[2] - MEIO_DA_AVIACAO,
					v0 + MEIO_DA_AVIACAO, v1 - MEIO_DA_AVIACAO);
			if (meio == null) {
				continue;
			}
			double uc = meio[0];
			double vc = meio[1];
			double angulo = Math.toRadians((frente < AVIACAO_GERAL_DE_FRENTE ? 90 : -90) + (giro * 2 - 1) * GIRO_DA_AVIACAO_GERAL);
			double[] d = this.direcaoNoMundo(Math.cos(angulo), Math.sin(angulo));
			double rumo = Math.toDegrees(Math.atan2(-d[0], d[1]));
			double[] c = this.noMundo(uc, vc);
			this.lugares.add(new Lugar(c[0], c[1], (rumo + 360) % 360, l[2] - l[0] + 1, Onde.AVIACAO_GERAL));
		}
	}

	/**
	 * A coluna (u, v) de u0..u1 × v0..v1 mais perto de (uc, vc) (no empate, a de u e depois v menor) com todas as colunas a até
	 * MEIO_DA_AVIACAO em chão firme e livre (chaoLivre); null se nenhuma.
	 */
	private double[] meioLivre(double uc, double vc, int u0, int u1, int v0, int v1) {
		List<int[]> candidatas = new ArrayList<>();
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				candidatas.add(new int[] {u, v});
			}
		}
		candidatas.sort((a, b) -> {
			int d = Double.compare(Math.hypot(a[0] - uc, a[1] - vc), Math.hypot(b[0] - uc, b[1] - vc));
			return d != 0 ? d : a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]);
		});
		for (int[] c : candidatas) {
			if (this.patioLivre(c[0], c[1], MEIO_DA_AVIACAO)) {
				return new double[] {c[0], c[1]};
			}
		}
		return null;
	}

	/** As colunas a até 'meio' (em u e em v) da coluna (u, v) da planta são todas chão firme e livre em H (chaoLivre)? */
	boolean patioLivre(int u, int v, int meio) {
		for (int du = -meio; du <= meio; du++) {
			for (int dv = -meio; dv <= meio; dv++) {
				if (!this.chaoLivre(this.sitio.x(u + du, v + dv), this.sitio.z(u + du, v + dv))) {
					return false;
				}
			}
		}
		return true;
	}

	/** O ponto (u, v) contínuo da planta (o meio da coluna (u, v) em (u, v)) no mundo: {x, z}. */
	double[] noMundo(double u, double v) {
		Sitio s = this.sitio;
		return s.emX() ? new double[] {s.cx() + u + 0.5, s.cz() + s.sv() * v + 0.5} : new double[] {s.cx() + s.sv() * v + 0.5, s.cz() + u + 0.5};
	}

	/** O ponto (x, z) contínuo do mundo na planta: {u, v} (a volta do noMundo). */
	double[] naPlanta(double x, double z) {
		Sitio s = this.sitio;
		return s.emX() ? new double[] {x - 0.5 - s.cx(), s.sv() * (z - 0.5 - s.cz())} : new double[] {z - 0.5 - s.cz(), s.sv() * (x - 0.5 - s.cx())};
	}

	/** O vetor (du, dv) da planta no mundo: {dx, dz}. */
	double[] direcaoNoMundo(double du, double dv) {
		Sitio s = this.sitio;
		return s.emX() ? new double[] {du, s.sv() * dv} : new double[] {s.sv() * dv, du};
	}

	/** Um lugar de avião em (u, v), com o nariz para (du, dv) da planta. */
	private void lugar(int u, int v, int du, int dv, int tamanho, Onde onde) {
		int[] d = this.sitio.noMundo(du, dv);
		double rumo = Math.toDegrees(Math.atan2(-d[0], d[1]));
		this.lugares.add(new Lugar(this.sitio.x(u, v) + 0.5, this.sitio.z(u, v) + 0.5, (rumo + 360) % 360, tamanho, onde));
	}

	@Override
	public String toString() {
		return "PlantaDoAeroporto[" + this.sitio.classe() + " em (" + this.sitio.cx() + ", " + this.sitio.cz() + "), H " + this.h + ", pista "
				+ this.md.lp() + ", " + this.predios.size() + " prédios, " + this.crateras.size() + " crateras, " + this.objetos.size()
				+ " objetos, números " + Arrays.toString(this.numeros())
				+ (this.acidente == null ? "" : ", acidente " + this.acidente.tipo() + " (" + this.acidente.porte() + ")") + "]";
	}
}
