package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLongArray;

import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Roteador;
import com.devilsden.ruinas.povoado.Terminais;

/**
 * AS QUEDAS DE AVIÃO FORA DOS AEROPORTOS (M4A2f, 09/10/2026; o plano do M4A2, 5 e 8.3, com a crítica, 7 e 19, e o estudo da destruição,
 * 4.2: H1 e H2). O pedido do dono do M4A2: a "literal destruição deles, onde as partes ficarão espalhadas pelo ambiente"; em 08/10/2026,
 * a pergunta P3 do plano: "Sim, dentro e fora": os destroços na linha de aproximação (em ~15% dos aeroportos) e quedas raras no ermo,
 * longe de tudo. ⚑ Os números são proposta do agente; a palavra final é a foto no jogo e o dono.
 * <ul>
 * <li>H1, A APROXIMAÇÃO ({@link Onde#APROXIMACAO}): em CHANCE_APROXIMACAO dos aeroportos, o destroço principal no prolongamento do eixo
 * da pista, de 400 a 3.000 blocos da cabeceira (mais perto mais vezes) e a até ±150 do eixo; o avião pousando (indo para a pista) ou
 * decolando (saindo dela), até 25 graus torto. TUDO da queda (o núcleo e a borda do chão) fica a LONGE_DA_PROPRIA_PLANTA além do
 * alcance da planta do aeroporto (Sitio.alcance: a cerca, as luzes de aproximação até 150 ou 300 além da cabeceira, + 2, e a MISTURA
 * de 48): a queda nunca derruba uma luz de aproximação nem mexe no chão da planta, e a planta nunca a lê (os acidentes da própria
 * planta ficam no corredor dela, a até 60 da cerca: a crítica, 7). A família é a do aeroporto (os portes do acidente da planta).</li>
 * <li>H2, O ERMO ({@link Onde#ERMO}): numa grade própria de CELULA_ERMO (8.192) com CHANCE_ERMO (13%: ~1 a cada 516 km²), o destroço
 * principal sorteado dentro da célula (a MARGEM_DO_ERMO da borda: duas quedas de células vizinhas nunca se encostam), em qualquer
 * rumo; longe de tudo. A família, qualquer uma, com os jatos grandes mais raros.</li>
 * </ul>
 * OS TIPOS ({@link Tipo}; os quatro do estudo): a QUEDA inteira (o campo de destroços ao longo do caminho, o destroço principal de 75
 * a 95% dele, o sulco só no começo), a BARRIGA (o pouso de barriga: o avião partido em 2 ou 3 no fim do sulco), o NARIZ (a seção do
 * nariz cravada no buraco que ela abriu, inclinada de 20 a 35 graus, o resto espalhado atrás) e a CAUDA (o que caiu do céu: a cauda de pé e de
 * 1 a 2 pedaços sozinhos, cada um na craterinha dele); o fogo pelas chances do estudo (o centro no destroço principal). Os pequenos
 * (o teco-teco e o bimotor) não têm a deriva à parte: a CAUDA deles vira NARIZ.
 * <p>
 * O CHÃO (ChaoDaQueda, o passo do Estrada.place logo depois do ChaoDoAeroporto.aplainar; o estudo, 6.1): o NÚCLEO da queda (o caminho
 * alargado de w0 no começo a w1 no fim, as pontas redondas: tudo o que o mod Carros põe fica nele) fica na SUPERFÍCIE PLANEJADA, o
 * chão cru do gerador (Greide.chaoEm) suavizado: a interpolação dos nós de uma grade de PASSO_DO_CHAO (16) medidos uma vez. Nunca uma
 * terraplenagem grande: a queda só serve onde os nós do núcleo variam até VARIACAO_DO_CHAO (8: a regra do estudo, "o cru numa grade de
 * 16 dentro do corredor variar ≤ 8") e dois vizinhos, um deles a até um passo do núcleo, até DEGRAU_DO_CHAO (6: proposta do agente, o
 * estudo não tem); o que o gerador cavou (as crateras, as ravinas) é tapado, e as árvores saem. Na BORDA (12 blocos), a volta ao chão
 * de antes (smoothstep). O corte e o aterro que sobram (o planejado contra o cru) saem no /dd aviao contar (corteEAterro).
 * Por cima, a MARCA (marca): o SULCO na terra (o fundo de 1 ou 2, a terra jogada dos lados), o BURACO do nariz (o fundo plano, de 2
 * ou 3), as CRATERINHAS da cauda, a terra revirada em volta e o CHÃO QUEIMADO do fogo (BlocosDoAeroporto.CHAO_QUEIMADO). O mod
 * Carros lê o topo de cada coluna do núcleo pela mesma conta (topo).
 * <p>
 * A ORDEM DE LEITURA (o estudo, 7): o nível 2, ao lado da planta do aeroporto, e NUNCA uma planta: lê só os povoados (as vilas, as
 * metrópoles, as ruínas, as rodovias da rede), a ferrovia (os trilhos e as reservas), os sítios dos aeroportos (Aeroportos: a
 * geometria, o alcance e o acesso), os sítios das pistas de terra (Pistas.sitio, o nível 1,5 do M4A2g: o núcleo, a mistura e as
 * trilhas candidatas; desde a integração do M4A2f e g, 09/10/2026) e os vulcões. Quem a lê: o ChaoDaQueda e o mod Carros (as cenas);
 * a pista nunca lê as quedas (ela lê os sítios dos aeroportos, que não leem nem uma nem outra). A H1 de um aeroporto lê as H1 dos
 * aeroportos de semente menor (duas nunca se encostam); a H2 lê as H1 perto (a H1 nunca lê a H2): sem ciclo.
 * <p>
 * OS SORTEIOS: os sais SAL_APROXIMACAO (pela semente do aeroporto) e SAL_ERMO (pela célula), nos canais 1600 a 1649 (a tabela CANAIS;
 * o QuedasDoMundoTest confere os pares e que nenhum canal é do aeroporto nem da ferrovia). Tudo o que é da queda sai antes de
 * conferir, e cada tentativa de lugar tem os dela: a sequência não muda se um lugar não serve. Guardado ("get, calcular fora,
 * putIfAbsent"); conta pura (só o chão cru, pelo Greide).
 */
public final class QuedasDoMundo {
	/** Onde caiu: na linha de aproximação ou de decolagem de um aeroporto (H1), ou no ermo (H2). */
	public enum Onde { APROXIMACAO, ERMO }

	/** O tipo da queda (o estudo da destruição, 4.2). */
	public enum Tipo { QUEDA, BARRIGA, NARIZ, CAUDA }

	/** Um ponto de impacto: o BURACO do nariz (o fundo plano) ou uma CRATERINHA (a tigela), ou SEM nada (a cauda de pé no chão liso). */
	public enum Impacto { BURACO, CRATERINHA, SEM }

	/**
	 * Um PONTO de impacto (no mundo): o centro (no buraco, a parede da frente, onde a ponta do nariz encosta), o tipo, o comprimento
	 * ou o raio, a fundura e a meia largura (o buraco).
	 */
	public record Ponto(double x, double z, Impacto impacto, double raio, double fundura, double meiaLargura) {
	}

	/**
	 * A MARCA da queda numa coluna do núcleo: o quanto o topo fica acima (+1: a terra jogada) ou abaixo (o fundo do sulco, do buraco,
	 * da craterinha) da superfície planejada, se o chão é o QUEIMADO e se o topo (ou o fundo) é a terra REVIRADA (o chão do bioma).
	 */
	public record Marca(int delta, boolean fuligem, boolean revirada) {
	}

	// ------------------------------------------------------------------------------------- proposta do agente
	/** H1: os aeroportos com a queda na linha de aproximação ou de decolagem (o estudo, 4.2: 15%). */
	static final double CHANCE_APROXIMACAO = 0.15;
	/** H2: a grade do ermo e a chance de cada célula (o estudo: 8.192 × 8.192 com 13%, ~1 a cada 516 km²). */
	public static final int CELULA_ERMO = 8192;
	static final double CHANCE_ERMO = 0.13;
	/** O destroço principal do ermo fica a isto da borda da célula (duas quedas de células vizinhas nunca se encostam). */
	static final int MARGEM_DO_ERMO = 800;
	/** Os lugares que cada queda tenta (cada um com os sorteios dele). */
	static final int TENTATIVAS = 8;
	/** H1: o destroço principal de 400 a 3.000 blocos da cabeceira (o quadrado do sorteio: mais perto mais vezes), a até ±150 do eixo. */
	static final double PERTO_DA_CABECEIRA = 400;
	static final double LONGE_DA_CABECEIRA = 3000;
	static final double LATERAL = 150;
	/** H1: o avião pousando (indo para a pista) nesta fração; o resto, decolando. O rumo, até DESVIO graus do eixo. */
	static final double POUSANDO = 0.65;
	static final double DESVIO = 25;
	/** Os tipos, acumulados (QUEDA, BARRIGA, NARIZ; o resto, CAUDA): na aproximação e no ermo. */
	static final double[] TIPOS_DA_APROXIMACAO = {0.50, 0.75, 0.90};
	static final double[] TIPOS_DO_ERMO = {0.45, 0.65, 0.80};
	/** Os portes (o id da família no mod Carros: as Ruínas não leem o mod Carros, só dão o nome). */
	public static final String[] PORTES = {"teco_teco", "bimotor", "turboelice_regional", "jato_regional", "jato_medio", "jato_largo"};
	/**
	 * As chances acumuladas dos portes: H1, a mistura do acidente da planta do aeroporto (o regional: o teco-teco 15%, o turbo-hélice
	 * 34%, o jato regional 25% e o médio 26%; o internacional: o médio e o largo, meio a meio); H2, qualquer um, os jatos grandes mais
	 * raros (o teco-teco 25%, o bimotor 20%, o turbo-hélice 20%, o jato regional 15%, o médio 13% e o largo 7%).
	 */
	static final double[] PORTES_DO_REGIONAL = {0.15, 0.15, 0.49, 0.74, 1.0, 1.0};
	static final double[] PORTES_DO_INTERNACIONAL = {0, 0, 0, 0, 0.5, 1.0};
	static final double[] PORTES_DO_ERMO = {0.25, 0.45, 0.65, 0.80, 0.93, 1.0};
	/** A meia envergadura de cada porte, mais 2 (blocos; a da planta do aeroporto, com o bimotor) e o meio comprimento. */
	static final double[] MEIA_LARGURA = {8, 10, 16, 20, 24, 36};
	static final double[] MEIO_COMPRIMENTO = {4, 6, 14, 17, 19, 30};
	/** O caminho de cada tipo por porte ({de, até}, blocos); a QUEDA no ermo vai até MAIS_NO_ERMO a mais (o estudo: 200 a 500). */
	static final double[][] CAMINHO_DA_QUEDA = {{40, 90}, {50, 110}, {120, 260}, {150, 320}, {200, 450}, {250, 450}};
	static final double MAIS_NO_ERMO = 50;
	static final double[][] CAMINHO_DA_BARRIGA = {{30, 60}, {40, 80}, {80, 150}, {90, 170}, {100, 200}, {120, 200}};
	static final double[] CAMINHO_DO_NARIZ = {20, 50};
	static final double[] CAMINHO_DA_CAUDA = {20, 60};
	/** O fogo de cada tipo (o estudo: 60% das quedas inteiras) e o raio dele. */
	static final double[] FOGO = {0.60, 0.35, 0.50, 0.25};
	/**
	 * O NARIZ: a inclinação da seção cravada (graus), o comprimento do buraco ao longo do caminho por porte (a seção do nariz inteira cabe
	 * nele: do teco-teco, ~4,5 na horizontal; do jato médio, ~7; do largo, ~10) mais até MAIS_NO_BURACO, a fundura (o fundo plano: 2, ou 3
	 * no nariz mais inclinado que ENGOLE_MAIS) e a meia largura do buraco por porte (a seção com folga: a cabine do teco-teco com a hélice e
	 * as rodas tem ~5 de largura). O fundo é PLANO e o buraco cobre a seção toda (⛑ 09/10/2026, medido nas cenas do QuedasTest: com o
	 * fundo em rampa na inclinação do nariz, ou com o buraco mais curto que a seção, a barriga dela, que sobe mais devagar que o eixo, de
	 * 0,2 a 0,4 por bloco, encostava no fim da rampa ou na beira de trás, e o nariz ficava no ar): a ponta encosta no fundo junto da parede
	 * da frente, e a seção sobe para fora do buraco na inclinação dela.
	 */
	static final double[] ANGULO_DO_NARIZ = {20, 35};
	static final double[] COMPRIMENTO_DO_BURACO = {6, 6.5, 8, 9, 9.5, 12};
	static final double MAIS_NO_BURACO = 2;
	static final double[] FUNDURA_DO_BURACO = {2, 3};
	static final double ENGOLE_MAIS = 27.5;
	static final double[] MEIA_LARGURA_DO_BURACO = {3.5, 3.5, 3.5, 4, 4.5, 5};
	/** A CAUDA: as craterinhas dos pedaços sozinhos (o raio e a fundura). */
	static final double[] RAIO_DA_CRATERINHA = {2.5, 4};
	static final double[] FUNDURA_DA_CRATERINHA = {1, 2};
	/** A borda do chão (a volta ao chão de antes, smoothstep), como a do corredor do acidente da planta. */
	public static final int BORDA = 12;
	/**
	 * A grade da superfície planejada e quanto os nós podem variar: os do núcleo, todos juntos (a regra do estudo, 6.1: a grade de 16 e
	 * ≤ 8), e dois vizinhos, um deles a até um passo do núcleo (proposta do agente: segura sobretudo os nós de fora do núcleo, que a
	 * regra do estudo não olha e que entram na conta das colunas da beira dele; um paredão logo fora puxaria a beira para cima). ⛑
	 * 09/10/2026, a revisão do M4A2f: a primeira versão usava a grade de 32 com 12 e 6, mais frouxa que o estudo sem dizer (a grade de 32
	 * não vê um morro de 16 a 32 entre dois nós: no chão de morrotes do QuedasDoMundoTest, o corte ou aterro ia a 6); voltou à regra do
	 * estudo (docs/arquitetura/12-os-aeroportos.md, a medida das duas; o degrau de 4 recusava todo lugar nos morrotes).
	 */
	static final int PASSO_DO_CHAO = 16;
	static final int VARIACAO_DO_CHAO = 8;
	static final int DEGRAU_DO_CHAO = 6;
	/** O núcleo: a meia largura (a seção solta, a busca em volta dela e o espalhamento de lado do campo de destroços). */
	static final double NUCLEO = 24;
	/** Longe de quê (blocos; o estudo, 6.4), na aproximação (H1) e no ermo (H2): a beira do núcleo mais a BORDA até a coisa. */
	static final double RODOVIA_H1 = 64;
	static final double RODOVIA_H2 = 200;
	static final double TRILHO_H1 = 40;
	static final double TRILHO_H2 = 150;
	static final double RESERVA_H1 = 30;
	static final double RESERVA_H2 = 64;
	static final double POVOADO = 200;
	static final double RUINA = 60;
	static final double VULCAO = 640;
	static final double OUTRO_AEROPORTO = 300;
	static final double LONGE_DA_PROPRIA_PLANTA = 16;
	static final double OUTRA_QUEDA_H1 = 64;
	static final double OUTRA_QUEDA_H2 = 300;
	/**
	 * A PISTA DE TERRA (a integração do M4A2f e g, 09/10/2026; proposta do agente): da beira do chão da queda até o chão da pista (o
	 * núcleo dela mais a MISTURA, Pistas.MISTURA) e até cada trilha candidata dela (a reta da porta do pátio até a beira da rodovia),
	 * como a rodovia: 64 na aproximação e 200 no ermo ("longe de tudo": a pista tem os teco-tecos, o hangarzinho e a trilha).
	 */
	static final double PISTA_H1 = 64;
	static final double PISTA_H2 = 200;
	/** Nenhuma parte da queda (o núcleo e a borda) fica a mais disto do destroço principal (a busca das células e das regiões). */
	public static final int ALCANCE_DA_QUEDA = 700;
	/** As quedas perto de cada região de REGIAO blocos (com a folga) ficam guardadas. */
	static final int REGIAO = 256;
	static final int FOLGA_DA_REGIAO = 64;

	// ------------------------------------------------------------------------------- os sorteios
	public static final long SAL_APROXIMACAO = 0xA90D_0A10_A1L;
	public static final long SAL_ERMO = 0xE230_0D0A_10L;
	public static final long C_TEM = 1600;
	public static final long C_TIPO = 1601;
	public static final long C_PORTE = 1602;
	public static final long C_COMPRIMENTO = 1603;
	public static final long C_FOGO = 1604;
	public static final long C_TAMANHO_DO_FOGO = 1605;
	public static final long C_PRINCIPAL = 1606;
	public static final long C_PONTA = 1607;
	public static final long C_DISTANCIA = 1608;
	public static final long C_LATERAL = 1609;
	public static final long C_RUMO = 1610;
	public static final long C_POUSANDO = 1611;
	public static final long C_LUGAR_X = 1612;
	public static final long C_LUGAR_Z = 1613;
	public static final long C_SULCO = 1614;
	public static final long C_NARIZ = 1615;
	public static final long C_CRATERINHAS = 1616;
	public static final long C_SEMENTE = 1617;
	/** Os ruídos de coluna (o dado nas coordenadas, sem sal): a beira do sulco e a terra jogada, a fuligem, a terra revirada. */
	public static final long R_SULCO = 1640;
	public static final long R_FULIGEM = 1641;
	public static final long R_REVIRADA = 1642;
	/** Os pares (sal, canal) dos sorteios das quedas (o sal 0: os ruídos de coluna). Nenhum se repete (QuedasDoMundoTest). */
	public static final long[][] CANAIS = {{SAL_APROXIMACAO, C_TEM}, {SAL_APROXIMACAO, C_TIPO}, {SAL_APROXIMACAO, C_PORTE},
			{SAL_APROXIMACAO, C_COMPRIMENTO}, {SAL_APROXIMACAO, C_FOGO}, {SAL_APROXIMACAO, C_TAMANHO_DO_FOGO}, {SAL_APROXIMACAO, C_PRINCIPAL},
			{SAL_APROXIMACAO, C_PONTA}, {SAL_APROXIMACAO, C_DISTANCIA}, {SAL_APROXIMACAO, C_LATERAL}, {SAL_APROXIMACAO, C_RUMO},
			{SAL_APROXIMACAO, C_POUSANDO}, {SAL_APROXIMACAO, C_SULCO}, {SAL_APROXIMACAO, C_NARIZ}, {SAL_APROXIMACAO, C_CRATERINHAS},
			{SAL_APROXIMACAO, C_SEMENTE}, {SAL_ERMO, C_TEM}, {SAL_ERMO, C_TIPO}, {SAL_ERMO, C_PORTE}, {SAL_ERMO, C_COMPRIMENTO},
			{SAL_ERMO, C_FOGO}, {SAL_ERMO, C_TAMANHO_DO_FOGO}, {SAL_ERMO, C_PRINCIPAL}, {SAL_ERMO, C_RUMO}, {SAL_ERMO, C_LUGAR_X},
			{SAL_ERMO, C_LUGAR_Z}, {SAL_ERMO, C_SULCO}, {SAL_ERMO, C_NARIZ}, {SAL_ERMO, C_CRATERINHAS}, {SAL_ERMO, C_SEMENTE},
			{0, R_SULCO}, {0, R_FULIGEM}, {0, R_REVIRADA}};

	/** Os motivos de cada lugar recusado, somados no jogo todo (o /dd aviao contar). */
	public static final String[] MOTIVOS = {"sorteadas", "achadas", "sem_lugar", "lugares", "vulcao", "povoado", "ruina", "aeroporto", "reserva",
			"rodovia", "trilho", "outra_queda", "chao", "pista"};
	private static final int M_SORTEADA = 0;
	private static final int M_ACHADA = 1;
	private static final int M_SEM_LUGAR = 2;
	private static final int M_LUGAR = 3;
	private static final int M_VULCAO = 4;
	private static final int M_POVOADO = 5;
	private static final int M_RUINA = 6;
	private static final int M_AEROPORTO = 7;
	private static final int M_RESERVA = 8;
	private static final int M_RODOVIA = 9;
	private static final int M_TRILHO = 10;
	private static final int M_OUTRA_QUEDA = 11;
	private static final int M_CHAO = 12;
	private static final int M_PISTA = 13;
	private final AtomicLongArray contagem = new AtomicLongArray(MOTIVOS.length);

	// ================================================================================================== a forma

	/**
	 * A FORMA da queda no chão: o caminho do primeiro toque (sx, sz) na direção (dx, dz) (de tamanho 1) por 'comprimento' blocos, o
	 * NÚCLEO: os discos de raio w0 no começo e w1 no fim e tudo entre eles (o envoltório dos dois: a meia largura cresce ao longo do
	 * caminho). 'fora' é a distância (euclidiana, exata) do ponto até o núcleo: 0 ou menos dentro (a conta da "cápsula desigual").
	 */
	record Forma(double sx, double sz, double dx, double dz, double comprimento, double w0, double w1) {
		double fora(double x, double z) {
			double py = (x - this.sx) * this.dx + (z - this.sz) * this.dz;
			double px = Math.abs((z - this.sz) * this.dx - (x - this.sx) * this.dz);
			double b = (this.w0 - this.w1) / this.comprimento;
			double a = Math.sqrt(1 - b * b);
			double k = -b * px + a * py;
			if (k < 0) {
				return Math.hypot(px, py) - this.w0;
			}
			if (k > a * this.comprimento) {
				return Math.hypot(px, py - this.comprimento) - this.w1;
			}
			return a * px + b * py - this.w0;
		}

		/** A caixa {x0, z0, x1, z1} do núcleo alargado de 'mais'. */
		double[] caixa(double mais) {
			double ex = this.sx + this.dx * this.comprimento;
			double ez = this.sz + this.dz * this.comprimento;
			return new double[] {Math.min(this.sx - this.w0, ex - this.w1) - mais, Math.min(this.sz - this.w0, ez - this.w1) - mais,
					Math.max(this.sx + this.w0, ex + this.w1) + mais, Math.max(this.sz + this.w0, ez + this.w1) + mais};
		}

		/** O ponto do caminho no t (de 0 a 1). */
		double[] em(double t) {
			return new double[] {this.sx + this.dx * this.comprimento * t, this.sz + this.dz * this.comprimento * t};
		}

		/** A meia largura do núcleo no t. */
		double meia(double t) {
			return this.w0 + (this.w1 - this.w0) * Math.max(0, Math.min(1, t));
		}
	}

	// ================================================================================================== a queda

	/**
	 * UMA QUEDA (o que o ChaoDaQueda escreve e o mod Carros lê): onde, o tipo, o porte (o id da família no mod Carros), a classe da
	 * pintura (internacional ou não: a do aeroporto na H1; na H2, pelo porte), a semente das cenas e a da cidade (a metrópole do
	 * aeroporto na H1; 0 no ermo), o caminho (o primeiro toque, a direção, o comprimento) e o núcleo, o DESTROÇO PRINCIPAL (o centro do
	 * fogo, com fogo ou sem: o tonel da asa vai nele), o raio do fogo (0: sem fogo), a inclinação do nariz cravado (graus, no NARIZ), os
	 * pontos de impacto, o sulco, o sítio do aeroporto (na H1) ou a célula (na H2) e a superfície planejada (os nós da grade).
	 */
	public static final class Queda {
		private final Onde onde;
		private final Tipo tipo;
		private final String porte;
		private final boolean internacional;
		private final long semente;
		private final long cidade;
		private final Forma forma;
		private final double tPrincipal;
		private final double raioDoFogo;
		private final double inclinacao;
		private final List<Ponto> pontos;
		private final double sulcoAte;
		private final double meiaDoSulco;
		private final Sitio sitio;
		private final int celulaX;
		private final int celulaZ;
		private final int gx0;
		private final int gz0;
		private final int gnx;
		private final int gnz;
		private final int[] nos;
		private final Desgaste desgaste;

		Queda(Onde onde, Tipo tipo, String porte, boolean internacional, long semente, long cidade, Forma forma, double tPrincipal, double raioDoFogo,
				double inclinacao, List<Ponto> pontos, double sulcoAte, double meiaDoSulco, Sitio sitio, int celulaX, int celulaZ, int[] grade, int[] nos,
				Desgaste desgaste) {
			this.onde = onde;
			this.tipo = tipo;
			this.porte = porte;
			this.internacional = internacional;
			this.semente = semente;
			this.cidade = cidade;
			this.forma = forma;
			this.tPrincipal = tPrincipal;
			this.raioDoFogo = raioDoFogo;
			this.inclinacao = inclinacao;
			this.pontos = List.copyOf(pontos);
			this.sulcoAte = sulcoAte;
			this.meiaDoSulco = meiaDoSulco;
			this.sitio = sitio;
			this.celulaX = celulaX;
			this.celulaZ = celulaZ;
			this.gx0 = grade[0];
			this.gz0 = grade[1];
			this.gnx = grade[2];
			this.gnz = grade[3];
			this.nos = nos;
			this.desgaste = desgaste;
		}

		public Onde onde() {
			return this.onde;
		}

		public Tipo tipo() {
			return this.tipo;
		}

		/** O id da família no mod Carros (o teco_teco, o bimotor, o turboelice_regional, o jato_regional, o jato_medio ou o jato_largo). */
		public String porte() {
			return this.porte;
		}

		/** A pintura de companhia internacional (a do aeroporto na H1; o jato largo no ermo)? */
		public boolean internacional() {
			return this.internacional;
		}

		/** A semente das cenas desta queda (o mod Carros mistura os sais dele). */
		public long semente() {
			return this.semente;
		}

		/** A semente da metrópole do aeroporto (a cor da cidade na pintura; H1), ou 0 (o ermo). */
		public long cidade() {
			return this.cidade;
		}

		/** O primeiro toque {x, z}. */
		public double[] toque() {
			return new double[] {this.forma.sx(), this.forma.sz()};
		}

		/** A direção do movimento {x, z} (de tamanho 1). */
		public double[] direcao() {
			return new double[] {this.forma.dx(), this.forma.dz()};
		}

		/** O comprimento do caminho (o campo de destroços inteiro, do primeiro toque ao fim). */
		public double comprimento() {
			return this.forma.comprimento();
		}

		/** O DESTROÇO PRINCIPAL {x, z}: o centro do fogo (com fogo ou sem); no NARIZ, a ponta do buraco; na CAUDA, a cauda de pé. */
		public double[] principal() {
			return this.forma.em(this.tPrincipal);
		}

		/** A fração do caminho no destroço principal. */
		public double tPrincipal() {
			return this.tPrincipal;
		}

		/** O raio do fogo (0: sem fogo). */
		public double raioDoFogo() {
			return this.raioDoFogo;
		}

		/** A inclinação do nariz cravado (graus, positiva: o nariz para baixo), no NARIZ; 0 nos outros. */
		public double inclinacao() {
			return this.inclinacao;
		}

		/** Os pontos de impacto (o buraco do nariz; a cauda de pé e as craterinhas da cauda). */
		public List<Ponto> pontos() {
			return this.pontos;
		}

		/** O sítio do aeroporto da H1, ou null. */
		public Sitio sitio() {
			return this.sitio;
		}

		/** A célula do ermo {cx, cz} (H2), ou null. */
		public int[] celula() {
			return this.onde == Onde.ERMO ? new int[] {this.celulaX, this.celulaZ} : null;
		}

		/** A meia largura do núcleo no começo e no fim. */
		public double[] meiaLargura() {
			return new double[] {this.forma.w0(), this.forma.w1()};
		}

		/** Quanto a coluna (x, z) fica além do núcleo (0 ou menos dentro). */
		public double fora(int x, int z) {
			return this.forma.fora(x + 0.5, z + 0.5);
		}

		/** A coluna fica no NÚCLEO (o chão que a conta sabe: tudo do mod Carros fica nele)? */
		public boolean noNucleo(int x, int z) {
			return this.fora(x, z) <= 0;
		}

		/** O chão desta coluna é da queda (o núcleo ou a borda)? */
		public boolean noChao(int x, int z) {
			return this.fora(x, z) < BORDA;
		}

		/** A caixa {x0, z0, x1, z1} das colunas da queda (o núcleo e a borda). */
		public int[] caixa() {
			double[] c = this.forma.caixa(BORDA + 1);
			return new int[] {(int) Math.floor(c[0]), (int) Math.floor(c[1]), (int) Math.ceil(c[2]), (int) Math.ceil(c[3])};
		}

		/** A caixa das colunas, alargada de 'folga', encosta no retângulo? */
		public boolean encosta(int x0, int z0, int x1, int z1, double folga) {
			int[] c = this.caixa();
			return c[0] - folga <= x1 && c[2] + folga >= x0 && c[1] - folga <= z1 && c[3] + folga >= z0;
		}

		/**
		 * A SUPERFÍCIE PLANEJADA na coluna: o chão cru suavizado (a interpolação bilinear dos nós da grade em volta do meio da coluna,
		 * arredondada). Só no chão da queda (fora dele, o nó mais perto que foi medido).
		 */
		public int alvoLiso(int x, int z) {
			double gx = (x + 0.5) / PASSO_DO_CHAO - this.gx0;
			double gz = (z + 0.5) / PASSO_DO_CHAO - this.gz0;
			int i = (int) Math.floor(gx);
			int j = (int) Math.floor(gz);
			double fx = gx - i;
			double fz = gz - j;
			double a = this.no(i, j);
			double b = this.no(i + 1, j);
			double c = this.no(i, j + 1);
			double d = this.no(i + 1, j + 1);
			return (int) Math.round((a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz);
		}

		/** O nó medido (i, j) da grade (relativo à origem dela); fora da grade ou sem medida, o mais perto que foi medido. */
		private int no(int i, int j) {
			int ii = Math.max(0, Math.min(this.gnx - 1, i));
			int jj = Math.max(0, Math.min(this.gnz - 1, j));
			int v = this.nos[ii * this.gnz + jj];
			if (v != Integer.MIN_VALUE) {
				return v;
			}
			for (int r = 1; r < Math.max(this.gnx, this.gnz); r++) {
				for (int di = -r; di <= r; di++) {
					for (int dj = -r; dj <= r; dj++) {
						int a = ii + di;
						int b = jj + dj;
						if (a >= 0 && a < this.gnx && b >= 0 && b < this.gnz && this.nos[a * this.gnz + b] != Integer.MIN_VALUE) {
							return this.nos[a * this.gnz + b];
						}
					}
				}
			}
			return 64;
		}

		/**
		 * O topo do chão na coluna (x, z), sendo 'natural' o de agora: no núcleo, a superfície planejada; na borda, a volta ao natural
		 * (smoothstep em BORDA blocos); fora, o natural.
		 */
		public int alvo(int x, int z, int natural) {
			double f = this.fora(x, z);
			if (f <= 0) {
				return this.alvoLiso(x, z);
			}
			if (f >= BORDA) {
				return natural;
			}
			double k = f / BORDA;
			return (int) Math.round(this.alvoLiso(x, z) + (natural - this.alvoLiso(x, z)) * k * k * (3 - 2 * k));
		}

		/**
		 * A MARCA na coluna do núcleo (null sem marca, ou fora do núcleo): o buraco do nariz (o fundo plano, da parede da frente, onde a
		 * ponta do nariz encosta, até o comprimento dele para trás; a terra revirada no fundo e jogada em volta), as craterinhas (a tigela;
		 * a terra jogada na beira), o sulco (do primeiro toque até sulcoAte: o fundo de 2 no meio do largo e de 1 na beira, mais fino no
		 * começo e no fim, a beira irregular; a terra jogada dos dois lados em 70% das colunas da beira) e o chão queimado no círculo do
		 * fogo (a beira de 0,7 a 1,25 do raio, pelo ruído). O buraco e a craterinha mandam no sulco.
		 */
		public Marca marca(int x, int z) {
			if (!this.noNucleo(x, z)) {
				return null;
			}
			double px = x + 0.5;
			double pz = z + 0.5;
			boolean fuligem = false;
			if (this.raioDoFogo > 0) {
				double[] p = this.principal();
				double d = Math.hypot(px - p[0], pz - p[1]);
				fuligem = d < this.raioDoFogo * (0.7 + 0.55 * this.desgaste.ruido(x, z, 3.0, R_FULIGEM));
			}
			for (Ponto q : this.pontos) {
				Marca m = this.noPonto(q, x, z, px, pz, fuligem);
				if (m != null) {
					return m;
				}
			}
			int sulco = this.sulco(x, z, px, pz);
			return sulco != 0 ? new Marca(sulco, fuligem, true) : fuligem ? new Marca(0, true, false) : null;
		}

		/** A marca do ponto de impacto na coluna, ou null se ele não mexe nela. */
		private Marca noPonto(Ponto q, int x, int z, double px, double pz, boolean fuligem) {
			if (q.impacto() == Impacto.BURACO) {
				// o buraco de fundo plano: s para trás da parede da frente, ao longo do movimento; l de lado
				double s = (q.x() - px) * this.forma.dx() + (q.z() - pz) * this.forma.dz();
				double l = Math.abs((pz - q.z()) * this.forma.dx() - (px - q.x()) * this.forma.dz());
				if (s >= -0.5 && s <= q.raio() && l <= q.meiaLargura()) {
					return new Marca(-(int) Math.round(q.fundura()), fuligem, true);
				}
				boolean beira = s >= -2 && s <= q.raio() + 1.5 && l <= q.meiaLargura() + 1.5;
				if (beira && this.desgaste.dado(x, z, R_REVIRADA) < 0.75) {
					return new Marca(1, fuligem, true);
				}
				return null;
			}
			if (q.impacto() == Impacto.CRATERINHA) {
				double d = Math.hypot(px - q.x(), pz - q.z());
				if (d < q.raio()) {
					int fundo = (int) Math.round(q.fundura() * (1 - (d / q.raio()) * (d / q.raio())));
					return fundo > 0 ? new Marca(-fundo, fuligem, true) : new Marca(0, fuligem, true);
				}
				if (d < q.raio() + 1.5 && this.desgaste.dado(x, z, R_REVIRADA) < 0.6) {
					return new Marca(1, fuligem, true);
				}
			}
			return null;
		}

		/** O sulco na coluna (o fundo -1 ou -2, a terra jogada +1, ou 0): a regra do sulco do acidente da planta (PlantaDoAeroporto.marca). */
		private int sulco(int x, int z, double px, double pz) {
			if (this.sulcoAte <= 0) {
				return 0;
			}
			Forma f = this.forma;
			double a = (px - f.sx()) * f.dx() + (pz - f.sz()) * f.dz();
			double t = a / f.comprimento();
			if (t < 0 || t > this.sulcoAte) {
				return 0;
			}
			double w = Math.abs((pz - f.sz()) * f.dx() - (px - f.sx()) * f.dz());
			double comeco = 0.45 + 0.55 * t / (0.12 * this.sulcoAte);
			double fim = 0.2 + (this.sulcoAte - t) / (0.15 * this.sulcoAte);
			double largura = this.meiaDoSulco * Math.min(1, Math.min(comeco, fim));
			double beira = largura + 1.2 * (this.desgaste.ruido(x, z, 2.0, R_SULCO) - 0.5);
			if (w <= beira) {
				return w <= beira - 1.5 && largura >= 2 ? -2 : -1;
			}
			if (w <= beira + 1.5 && this.desgaste.dado(x, z, R_SULCO) < 0.7) {
				return 1;
			}
			return 0;
		}

		/**
		 * O TOPO do chão na coluna do núcleo pela conta (o y do bloco de cima: a superfície planejada mais a marca), o que o ChaoDaQueda
		 * escreve e o mod Carros lê; null fora do núcleo (a borda volta ao chão de antes, que a conta não sabe). O bioma não muda a altura:
		 * só o bloco (a terra revirada, o queimado).
		 */
		public Integer topo(int x, int z) {
			if (!this.noNucleo(x, z)) {
				return null;
			}
			Marca m = this.marca(x, z);
			return this.alvoLiso(x, z) + (m == null ? 0 : m.delta());
		}

		@Override
		public String toString() {
			double[] p = this.principal();
			return String.format(java.util.Locale.ROOT, "queda %s %s %s em (%.0f, %.0f), caminho %.0f%s", this.onde, this.tipo, this.porte, p[0], p[1],
					this.forma.comprimento(), this.raioDoFogo > 0 ? ", com fogo" : "");
		}
	}

	// ================================================================================================== o mundo

	private final Povoados povoados;
	private final Ferrovias ferrovias;
	private final Aeroportos aeroportos;
	private final Pistas pistas;
	private final Ferrovias.Vulcoes vulcoes;
	private final Greide greide;
	private final Desgaste desgaste;
	private final Map<Long, Optional<Queda>> daAproximacao = new ConcurrentHashMap<>();
	private final Map<Long, Optional<Queda>> doErmo = new ConcurrentHashMap<>();
	private final Map<Long, List<Queda>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<Queda>> mais) {
			return this.size() > 2048;
		}
	};
	private static final int GUARDADAS = 1024;

	/**
	 * Lê os povoados, a ferrovia (o nível 1), os sítios dos aeroportos e os das pistas de terra (o nível 1,5: a geometria, nunca a
	 * planta), os vulcões e o chão cru (o Greide: a superfície planejada); o Desgaste dá os ruídos de coluna da marca. 'pistas' é o do
	 * mundo (o do PistasDoMundo, no Rodovias: os sítios guardados uma vez só).
	 */
	public QuedasDoMundo(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, Greide greide, Desgaste desgaste,
			Pistas pistas) {
		this.povoados = povoados;
		this.ferrovias = ferrovias;
		this.aeroportos = aeroportos;
		this.pistas = pistas;
		this.vulcoes = vulcoes;
		this.greide = greide;
		this.desgaste = desgaste;
	}

	/** O mesmo, com as pistas de terra do mesmo mundo calculadas aqui (os testes; o jogo passa o Pistas do Rodovias). */
	public QuedasDoMundo(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, Greide greide, Desgaste desgaste) {
		this(povoados, ferrovias, aeroportos, vulcoes, greide, desgaste, new Pistas(povoados, ferrovias, aeroportos, vulcoes, greide::chaoEm));
	}

	/** "sorteadas 40, achadas 31, ...": o que aconteceu com as quedas sorteadas até agora, neste mundo (o /dd aviao contar). */
	public Map<String, Long> motivos() {
		Map<String, Long> m = new LinkedHashMap<>();
		for (int i = 0; i < MOTIVOS.length; i++) {
			m.put(MOTIVOS[i], this.contagem.get(i));
		}
		return m;
	}

	private double dado(long a, long k, long canal) {
		return this.povoados.dado(a, k, canal);
	}

	/**
	 * As quedas cujo chão (o núcleo e a borda), alargado de 'folga', encosta no retângulo. Até FOLGA_DA_REGIAO e 4 × 4 regiões, pelas
	 * regiões guardadas; mais, direto.
	 */
	public List<Queda> perto(int x0, int z0, int x1, int z1, double folga) {
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		List<Queda> candidatas;
		if (folga <= FOLGA_DA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 16) {
			Map<Long, Queda> vistas = new TreeMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (Queda q : this.daRegiao(rx, rz)) {
						vistas.putIfAbsent(q.semente(), q);
					}
				}
			}
			candidatas = new ArrayList<>(vistas.values());
		} else {
			candidatas = this.calcularPerto(x0, z0, x1, z1, folga);
		}
		List<Queda> saida = new ArrayList<>();
		for (Queda q : candidatas) {
			if (q.encosta(x0, z0, x1, z1, folga)) {
				saida.add(q);
			}
		}
		return saida;
	}

	private List<Queda> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<Queda> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<Queda> lista = List.copyOf(this.calcularPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_DA_REGIAO));
		synchronized (this.porRegiao) {
			List<Queda> antes = this.porRegiao.putIfAbsent(chave, lista);
			return antes != null ? antes : lista;
		}
	}

	/** As quedas (H1 e H2) cujo chão, alargado de 'folga', encosta no retângulo, sem as regiões guardadas, na ordem: H1, depois H2. */
	private List<Queda> calcularPerto(int x0, int z0, int x1, int z1, double folga) {
		List<Queda> saida = new ArrayList<>();
		double busca = LONGE_DA_CABECEIRA + ALCANCE_DA_QUEDA + LATERAL + folga;
		for (Sitio s : this.aeroportos.sitiosPerto(x0, z0, x1, z1, busca, false)) {
			Queda q = this.daAproximacao(s);
			if (q != null && q.encosta(x0, z0, x1, z1, folga)) {
				saida.add(q);
			}
		}
		double alem = ALCANCE_DA_QUEDA + folga;
		for (int cx = (int) Math.floor((x0 - alem) / CELULA_ERMO); cx <= (int) Math.floor((x1 + alem) / CELULA_ERMO); cx++) {
			for (int cz = (int) Math.floor((z0 - alem) / CELULA_ERMO); cz <= (int) Math.floor((z1 + alem) / CELULA_ERMO); cz++) {
				Queda q = this.doErmo(cx, cz);
				if (q != null && q.encosta(x0, z0, x1, z1, folga)) {
					saida.add(q);
				}
			}
		}
		return saida;
	}

	// ================================================================================================== H1: a aproximação

	/** A queda na linha de aproximação ou de decolagem do aeroporto do sítio (null: nenhuma), guardada. */
	public Queda daAproximacao(Sitio s) {
		long chave = s.metropole().semente();
		Optional<Queda> guardada = this.daAproximacao.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		Queda q = this.calcularAproximacao(s);
		if (this.daAproximacao.size() > GUARDADAS) {
			this.daAproximacao.clear();
		}
		Optional<Queda> antes = this.daAproximacao.putIfAbsent(chave, Optional.ofNullable(q));
		return antes != null ? antes.orElse(null) : q;
	}

	private Queda calcularAproximacao(Sitio s) {
		long a = Povoados.mistura(s.semente() ^ SAL_APROXIMACAO);
		if (this.dado(a, 0, C_TEM) >= CHANCE_APROXIMACAO) {
			return null;
		}
		this.contagem.incrementAndGet(M_SORTEADA);
		boolean internacional = s.classe() == Aeroportos.Classe.INTERNACIONAL;
		Sorteio sorteio = this.sortear(a, Onde.APROXIMACAO, internacional ? PORTES_DO_INTERNACIONAL : PORTES_DO_REGIONAL);
		double meioLp = s.medidas().lp() / 2.0;
		for (int k = 1; k <= TENTATIVAS; k++) {
			int ponta = this.dado(a, k, C_PONTA) < 0.5 ? -1 : 1;
			double u = this.dado(a, k, C_DISTANCIA);
			double d = PERTO_DA_CABECEIRA + (LONGE_DA_CABECEIRA - PERTO_DA_CABECEIRA) * u * u;
			double lateral = (this.dado(a, k, C_LATERAL) * 2 - 1) * LATERAL;
			boolean pousando = this.dado(a, k, C_POUSANDO) < POUSANDO;
			double desvio = Math.toRadians((this.dado(a, k, C_RUMO) * 2 - 1) * DESVIO);
			this.contagem.incrementAndGet(M_LUGAR);
			// o destroço principal em (u, v) da planta; a direção ao longo de u (pousando: para a pista; decolando: para fora), torta
			double up = ponta * (meioLp + d);
			double[] p = noMundo(s, up, lateral);
			double sentido = pousando ? -ponta : ponta;
			double[] eixo = s.emX() ? new double[] {sentido, 0} : new double[] {0, sentido};
			double[] dir = {eixo[0] * Math.cos(desvio) - eixo[1] * Math.sin(desvio), eixo[0] * Math.sin(desvio) + eixo[1] * Math.cos(desvio)};
			Queda q = this.montar(sorteio, p, dir, s, 0, 0);
			if (q != null) {
				this.contagem.incrementAndGet(M_ACHADA);
				return q;
			}
		}
		this.contagem.incrementAndGet(M_SEM_LUGAR);
		return null;
	}

	/** O ponto (u, v) da planta do sítio no mundo (contínuo: o meio da coluna (u, v) fica em (u, v) + 0,5). */
	static double[] noMundo(Sitio s, double u, double v) {
		return s.emX() ? new double[] {s.cx() + u + 0.5, s.cz() + s.sv() * v + 0.5} : new double[] {s.cx() + s.sv() * v + 0.5, s.cz() + u + 0.5};
	}

	// ================================================================================================== H2: o ermo

	/** A queda no ermo da célula (cx, cz) da grade CELULA_ERMO (null: nenhuma), guardada. */
	public Queda doErmo(int cx, int cz) {
		long chave = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
		Optional<Queda> guardada = this.doErmo.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		Queda q = this.calcularErmo(cx, cz);
		if (this.doErmo.size() > GUARDADAS) {
			this.doErmo.clear();
		}
		Optional<Queda> antes = this.doErmo.putIfAbsent(chave, Optional.ofNullable(q));
		return antes != null ? antes.orElse(null) : q;
	}

	private Queda calcularErmo(int cx, int cz) {
		long a = Povoados.mistura(SAL_ERMO ^ cx * 0x632BE59BD9B4E019L ^ cz * 0x9E3779B97F4A7C15L);
		if (this.dado(a, 0, C_TEM) >= CHANCE_ERMO) {
			return null;
		}
		this.contagem.incrementAndGet(M_SORTEADA);
		Sorteio sorteio = this.sortear(a, Onde.ERMO, PORTES_DO_ERMO);
		double vao = CELULA_ERMO - 2.0 * MARGEM_DO_ERMO;
		for (int k = 1; k <= TENTATIVAS; k++) {
			double[] p = {cx * (double) CELULA_ERMO + MARGEM_DO_ERMO + this.dado(a, k, C_LUGAR_X) * vao,
					cz * (double) CELULA_ERMO + MARGEM_DO_ERMO + this.dado(a, k, C_LUGAR_Z) * vao};
			double angulo = this.dado(a, k, C_RUMO) * 2 * Math.PI;
			this.contagem.incrementAndGet(M_LUGAR);
			Queda q = this.montar(sorteio, p, new double[] {Math.cos(angulo), Math.sin(angulo)}, null, cx, cz);
			if (q != null) {
				this.contagem.incrementAndGet(M_ACHADA);
				return q;
			}
		}
		this.contagem.incrementAndGet(M_SEM_LUGAR);
		return null;
	}

	// ================================================================================================== a queda montada

	/** O que é da queda, sorteado uma vez (antes dos lugares): o tipo, o porte, o caminho, o fogo, o sulco, o nariz, as craterinhas. */
	private record Sorteio(long a, Onde onde, Tipo tipo, int porte, double comprimento, double tPrincipal, double raioDoFogo, double sulcoAte,
			double meiaDoSulco, double angulo, double maisNoBuraco, double[] craterinhas, long semente) {
	}

	private Sorteio sortear(long a, Onde onde, double[] portes) {
		double qualTipo = this.dado(a, 0, C_TIPO);
		double qualPorte = this.dado(a, 0, C_PORTE);
		double quanto = this.dado(a, 0, C_COMPRIMENTO);
		double comFogo = this.dado(a, 0, C_FOGO);
		double tamanhoDoFogo = this.dado(a, 0, C_TAMANHO_DO_FOGO);
		double onde0 = this.dado(a, 0, C_PRINCIPAL);
		double largoDoSulco = this.dado(a, 0, C_SULCO);
		double longoDoSulco = this.dado(a, 1, C_SULCO);
		double angulo = this.dado(a, 0, C_NARIZ);
		double maisNoBuraco = this.dado(a, 1, C_NARIZ);
		double quantas = this.dado(a, 0, C_CRATERINHAS);
		double[] craterinhas = {this.dado(a, 1, C_CRATERINHAS), this.dado(a, 2, C_CRATERINHAS), this.dado(a, 3, C_CRATERINHAS),
				this.dado(a, 4, C_CRATERINHAS), this.dado(a, 5, C_CRATERINHAS), this.dado(a, 6, C_CRATERINHAS)};
		long semente = Povoados.mistura(a ^ (long) (this.dado(a, 0, C_SEMENTE) * (1L << 53)));
		int porte = 0;
		while (porte < portes.length - 1 && qualPorte >= portes[porte]) {
			porte++;
		}
		double[] tipos = onde == Onde.APROXIMACAO ? TIPOS_DA_APROXIMACAO : TIPOS_DO_ERMO;
		Tipo tipo = qualTipo < tipos[0] ? Tipo.QUEDA : qualTipo < tipos[1] ? Tipo.BARRIGA : qualTipo < tipos[2] ? Tipo.NARIZ : Tipo.CAUDA;
		if (tipo == Tipo.CAUDA && porte <= 1) {
			// os pequenos não têm a deriva à parte: a cauda de pé deles é o nariz cravado (o teco-teco pilonado)
			tipo = Tipo.NARIZ;
		}
		double ml = MEIA_LARGURA[porte];
		double comprimento;
		double tPrincipal;
		switch (tipo) {
			case QUEDA -> {
				double[] c = CAMINHO_DA_QUEDA[porte];
				double ate = c[1] + (onde == Onde.ERMO && porte >= 4 ? MAIS_NO_ERMO : 0);
				comprimento = c[0] + quanto * (ate - c[0]);
				tPrincipal = 0.75 + 0.2 * onde0;
			}
			case BARRIGA -> {
				double[] c = CAMINHO_DA_BARRIGA[porte];
				comprimento = c[0] + quanto * (c[1] - c[0]);
				tPrincipal = 1;
			}
			case NARIZ -> {
				comprimento = CAMINHO_DO_NARIZ[0] + quanto * (CAMINHO_DO_NARIZ[1] - CAMINHO_DO_NARIZ[0]);
				tPrincipal = 1;
			}
			default -> {
				comprimento = CAMINHO_DA_CAUDA[0] + quanto * (CAMINHO_DA_CAUDA[1] - CAMINHO_DA_CAUDA[0]);
				tPrincipal = 0.5;
			}
		}
		boolean fogo = comFogo < FOGO[tipo.ordinal()];
		double raio = 0;
		if (fogo) {
			raio = tipo == Tipo.QUEDA || tipo == Tipo.BARRIGA ? Math.max(5, Math.min(25, ml * (0.5 + 0.5 * tamanhoDoFogo))) : 5 + 5 * tamanhoDoFogo;
		}
		double sulcoAte = tipo == Tipo.QUEDA ? 0.2 + 0.25 * longoDoSulco : tipo == Tipo.BARRIGA ? 0.97 : 0;
		double meiaDoSulco = Math.min(4, Math.max(1, Math.round(ml / 9.0 + largoDoSulco)));
		double[] cr = quantas < 0.5 ? new double[] {craterinhas[0], craterinhas[1], craterinhas[2]} : craterinhas;
		return new Sorteio(a, onde, tipo, porte, comprimento, tPrincipal, raio, sulcoAte, meiaDoSulco,
				ANGULO_DO_NARIZ[0] + angulo * (ANGULO_DO_NARIZ[1] - ANGULO_DO_NARIZ[0]), maisNoBuraco, cr, semente);
	}

	/**
	 * A queda do sorteio com o destroço principal em 'p' e a direção 'dir' (de tamanho 1), se o lugar serve (motivo); senão, null. O
	 * caminho vai do primeiro toque (p menos tPrincipal do caminho) ao fim; o núcleo de cada tipo; os pontos de impacto; a superfície
	 * planejada (a grade medida).
	 */
	private Queda montar(Sorteio so, double[] p, double[] dir, Sitio proprio, int cx, int cz) {
		double c = so.comprimento();
		double sx = p[0] - dir[0] * c * so.tPrincipal();
		double sz = p[1] - dir[1] * c * so.tPrincipal();
		double ml = MEIA_LARGURA[so.porte()];
		Forma forma = switch (so.tipo()) {
			// o campo de destroços: a seção solta (até ~12), a busca em volta dela (10) e o espalhamento de lado (2,5 σ, σ = 3 + 0,08·d)
			case QUEDA -> new Forma(sx, sz, dir[0], dir[1], c, NUCLEO + ml / 4, NUCLEO + ml / 4 + 0.2 * c);
			// o partido: as metades deslizam até 8 e giram; as peças perto; as soltas para trás ao longo do sulco
			case BARRIGA -> {
				double w = Math.max(ml, MEIO_COMPRIMENTO[so.porte()]) + 16;
				yield new Forma(sx, sz, dir[0], dir[1], c, ml + 14, w);
			}
			default -> new Forma(sx, sz, dir[0], dir[1], c, NUCLEO + 2 + ml / 4, NUCLEO + 2 + ml / 4);
		};
		List<Ponto> pontos = new ArrayList<>();
		if (so.tipo() == Tipo.NARIZ) {
			double comprimentoDoBuraco = COMPRIMENTO_DO_BURACO[so.porte()] + so.maisNoBuraco() * MAIS_NO_BURACO;
			double fundura = so.angulo() >= ENGOLE_MAIS ? FUNDURA_DO_BURACO[1] : FUNDURA_DO_BURACO[0];
			pontos.add(new Ponto(p[0], p[1], Impacto.BURACO, comprimentoDoBuraco, fundura, MEIA_LARGURA_DO_BURACO[so.porte()]));
		} else if (so.tipo() == Tipo.CAUDA) {
			pontos.add(new Ponto(p[0], p[1], Impacto.SEM, 0, 0, 0));
			double[] u = so.craterinhas();
			// de 1 a 2 pedaços sozinhos, cada um numa craterinha: um atrás e (às vezes) um à frente da cauda, de lado até 8
			for (int i = 0; i + 2 < u.length; i += 3) {
				double t = i == 0 ? 0.05 + 0.25 * u[i] : 0.7 + 0.25 * u[i];
				double[] q = forma.em(t);
				double lado = (u[i + 1] * 2 - 1) * 8;
				double raio = RAIO_DA_CRATERINHA[0] + u[i + 2] * (RAIO_DA_CRATERINHA[1] - RAIO_DA_CRATERINHA[0]);
				double fundura = FUNDURA_DA_CRATERINHA[0] + Math.round(u[i + 2] * (FUNDURA_DA_CRATERINHA[1] - FUNDURA_DA_CRATERINHA[0]));
				pontos.add(new Ponto(q[0] - dir[1] * lado, q[1] + dir[0] * lado, Impacto.CRATERINHA, raio, fundura, 0));
			}
		}
		int motivo = this.motivo(forma, so.onde(), proprio, so.a());
		if (motivo >= 0) {
			this.contagem.incrementAndGet(motivo);
			return null;
		}
		int[][] grade = new int[1][];
		int[] nos = this.medirChao(forma, grade);
		if (nos == null) {
			this.contagem.incrementAndGet(M_CHAO);
			return null;
		}
		boolean internacional = proprio != null ? proprio.classe() == Aeroportos.Classe.INTERNACIONAL : so.porte() == 5;
		long cidade = proprio != null ? proprio.metropole().semente() : 0;
		double inclinacao = so.tipo() == Tipo.NARIZ ? so.angulo() : 0;
		return new Queda(so.onde(), so.tipo(), PORTES[so.porte()], internacional, so.semente(), cidade, forma, so.tPrincipal(), so.raioDoFogo(),
				inclinacao, pontos, so.sulcoAte(), so.meiaDoSulco(), proprio, cx, cz, grade[0], nos, this.desgaste);
	}

	// ================================================================================================== longe de quê

	/**
	 * Por que o lugar não serve (o índice em MOTIVOS), ou -1 se serve: o núcleo e a borda da queda longe dos vulcões, dos povoados (as
	 * vilas e as metrópoles), das ruínas, dos aeroportos (o alcance da planta: o próprio, na H1, a LONGE_DA_PROPRIA_PLANTA; os outros, a
	 * OUTRO_AEROPORTO), das reservas da ferrovia, das rodovias da rede e dos acessos dos aeroportos, dos trilhos, das outras quedas (a
	 * H1 dos aeroportos de semente menor, na H1; toda H1 perto, na H2) e das pistas de terra (o chão delas e as trilhas: PISTA_H1 e
	 * PISTA_H2; por último, porque o sítio de uma pista ainda não pedido mede o chão cru). As distâncias contam da beira da borda (o
	 * núcleo mais BORDA).
	 */
	private int motivo(Forma f, Onde onde, Sitio proprio, long semente) {
		boolean h1 = onde == Onde.APROXIMACAO;
		double rodovia = h1 ? RODOVIA_H1 : RODOVIA_H2;
		double trilho = h1 ? TRILHO_H1 : TRILHO_H2;
		double reserva = h1 ? RESERVA_H1 : RESERVA_H2;
		double pista = h1 ? PISTA_H1 : PISTA_H2;
		double[] cx = f.caixa(BORDA);
		double maior = Math.max(Math.max(rodovia, OUTRO_AEROPORTO), VULCAO) + 64;
		// os vulcões
		for (double[] v : this.vulcoes.centros(cx[0] - VULCAO, cx[1] - VULCAO, cx[2] + VULCAO, cx[3] + VULCAO)) {
			if (f.fora(v[0], v[1]) < VULCAO + BORDA) {
				return M_VULCAO;
			}
		}
		// as vilas e as metrópoles (nosPerto: os quadrados de vila até 2 em volta, ~4 km: cobre o alcance da queda e o raio + 200)
		double[] meio = f.em(0.5);
		for (Povoado no : this.povoados.nosPerto((int) Math.floor(meio[0]), (int) Math.floor(meio[1]), 2)) {
			if (f.fora(no.x(), no.z()) < no.raio() + POVOADO + BORDA) {
				return M_POVOADO;
			}
		}
		// as ruínas (as células de ruína em volta da caixa)
		double r = 34 + RUINA + BORDA;
		for (int i = (int) Math.floor((cx[0] - r) / Povoados.CELULA_RUINA); i <= (int) Math.floor((cx[2] + r) / Povoados.CELULA_RUINA); i++) {
			for (int j = (int) Math.floor((cx[1] - r) / Povoados.CELULA_RUINA); j <= (int) Math.floor((cx[3] + r) / Povoados.CELULA_RUINA); j++) {
				Povoado ru = this.povoados.ruinaDaCelula(i, j);
				if (ru != null && f.fora(ru.x(), ru.z()) < ru.raio() + RUINA + BORDA) {
					return M_RUINA;
				}
			}
		}
		int x0 = (int) Math.floor(cx[0]);
		int z0 = (int) Math.floor(cx[1]);
		int x1 = (int) Math.ceil(cx[2]);
		int z1 = (int) Math.ceil(cx[3]);
		// os aeroportos: o alcance da planta (o próprio, a LONGE_DA_PROPRIA_PLANTA: as luzes de aproximação ficam todas nele), e o acesso
		// de cada um, como uma rodovia
		List<Sitio> sitios = new ArrayList<>();
		if (proprio != null) {
			sitios.add(proprio);
			if (pertoDoRetangulo(f, proprio.alcance(), LONGE_DA_PROPRIA_PLANTA + BORDA)) {
				return M_AEROPORTO;
			}
		}
		for (Sitio s : this.aeroportos.sitiosPerto(x0, z0, x1, z1, maior, true)) {
			if (proprio != null && s.metropole().equals(proprio.metropole())) {
				continue;
			}
			sitios.add(s);
			if (pertoDoRetangulo(f, s.alcance(), OUTRO_AEROPORTO + BORDA)) {
				return M_AEROPORTO;
			}
		}
		// as reservas da ferrovia (o terminal de carga e as estações)
		for (Terminais.Reserva q : this.ferrovias.reservasPerto(x0, z0, x1, z1, reserva + 8)) {
			if (pertoDoRetangulo(f, new int[] {q.x0(), q.z0(), q.x1(), q.z1()}, reserva + BORDA)) {
				return M_RESERVA;
			}
		}
		// as rodovias da rede e os acessos dos aeroportos (os pontos da curva, a cada 4: 2 de folga)
		for (Trecho t : this.povoados.trechosPerto(x0, z0, x1, z1, rodovia + 8)) {
			if (this.pertoDaLinha(f, t, x0, z0, x1, z1, rodovia + BORDA + 2)) {
				return M_RODOVIA;
			}
		}
		for (Sitio s : sitios) {
			if (this.pertoDaLinha(f, s.acesso(), x0, z0, x1, z1, rodovia + BORDA + 2)) {
				return M_RODOVIA;
			}
		}
		// os trilhos (as linhas, os pátios e os ramais), com a folga de cada um
		for (Ferrovias.Trilho t : this.ferrovias.trilhosPerto(x0, z0, x1, z1, trilho + 40)) {
			if (this.pertoDaLinha(f, t.trecho(), x0, z0, x1, z1, trilho + t.folga() + BORDA + 2)) {
				return M_TRILHO;
			}
		}
		// as outras quedas: a H1 dos aeroportos de semente menor (na H1) ou toda H1 perto (na H2); o ermo nunca encosta no ermo (a margem)
		double outra = h1 ? OUTRA_QUEDA_H1 : OUTRA_QUEDA_H2;
		for (Sitio s : this.aeroportos.sitiosPerto(x0, z0, x1, z1, LONGE_DA_CABECEIRA + ALCANCE_DA_QUEDA + LATERAL + outra, false)) {
			if (proprio != null && (s.metropole().equals(proprio.metropole()) || s.metropole().semente() >= proprio.metropole().semente())) {
				continue;
			}
			Queda q = this.daAproximacao(s);
			if (q != null && pertoDaForma(f, q.forma, outra + 2 * BORDA)) {
				return M_OUTRA_QUEDA;
			}
		}
		// as pistas de terra (o nível 1,5: o sítio, que nunca lê as quedas): o chão delas (o núcleo e a mistura) e as trilhas candidatas
		for (Pistas.Sitio s : this.pistas.sitiosPerto(x0, z0, x1, z1, pista + 2)) {
			if (pertoDaPista(f, s, pista + BORDA)) {
				return M_PISTA;
			}
		}
		return -1;
	}

	/**
	 * O núcleo da queda fica a menos de 'folga' do chão da pista de terra (o núcleo dela mais Pistas.MISTURA) ou de uma das trilhas
	 * candidatas dela (a reta do meio da trilha)? Pelo caminho da queda a cada 2 blocos, com a meia largura do núcleo ali (o núcleo é
	 * a união dos discos de raio meia(t) em volta do caminho: a distância até ele é a do ponto do caminho menos a meia; entre duas
	 * amostras, a distância de verdade fica até 1,2 abaixo, e a conta soma 2) e a distância exata até o núcleo da pista
	 * (Pistas.Sitio.distanciaAoNucleo).
	 */
	static boolean pertoDaPista(Forma f, Pistas.Sitio s, double folga) {
		int n = Math.max(2, (int) Math.ceil(f.comprimento() / 2));
		double a = folga + 2;
		for (int k = 0; k <= n; k++) {
			double t = (double) k / n;
			double[] p = f.em(t);
			double w = f.meia(t);
			if (s.distanciaAoNucleo(p[0], p[1]) - Pistas.MISTURA < w + a) {
				return true;
			}
			for (double[] tr : s.trilhas()) {
				if (Roteador.distanciaAoSegmento(p[0], p[1], tr[0], tr[1], tr[2], tr[3]) < w + a) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * O retângulo de colunas {x0, z0, x1, z1} fica a menos de 'folga' do núcleo? Pela beira do retângulo (a cada 4: entre duas amostras,
	 * a distância de verdade fica até 2 abaixo, e a conta soma 2) e pelo meio do caminho (o núcleo inteiro dentro do retângulo).
	 */
	static boolean pertoDoRetangulo(Forma f, int[] r, double folga) {
		double[] c = f.caixa(folga);
		if (r[0] > c[2] || r[2] + 1 < c[0] || r[1] > c[3] || r[3] + 1 < c[1]) {
			return false;
		}
		double[] meio = f.em(0.5);
		if (meio[0] >= r[0] && meio[0] <= r[2] + 1 && meio[1] >= r[1] && meio[1] <= r[3] + 1) {
			return true;
		}
		double a = folga + 2;
		for (double x = r[0]; x <= r[2] + 1; x += 4) {
			if (f.fora(x, r[1]) < a || f.fora(x, r[3] + 1) < a) {
				return true;
			}
		}
		for (double z = r[1]; z <= r[3] + 1; z += 4) {
			if (f.fora(r[0], z) < a || f.fora(r[2] + 1, z) < a) {
				return true;
			}
		}
		return f.fora(r[2] + 1, r[3] + 1) < a;
	}

	/** Algum ponto da curva (perto do retângulo) fica a menos de 'folga' do núcleo? */
	private boolean pertoDaLinha(Forma f, Trecho t, int x0, int z0, int x1, int z1, double folga) {
		int[] ij = Povoados.indicesPerto(t, x0, z0, x1, z1, folga);
		if (ij == null) {
			return false;
		}
		for (int i = ij[0]; i <= ij[1]; i++) {
			if (f.fora(t.xs()[i], t.zs()[i]) < folga) {
				return true;
			}
		}
		return false;
	}

	/** O núcleo 'g' fica a menos de 'folga' do núcleo 'f'? (o caminho de g a cada 8, com a meia largura dele ali) */
	static boolean pertoDaForma(Forma f, Forma g, double folga) {
		int n = Math.max(2, (int) Math.ceil(g.comprimento() / 8));
		for (int k = 0; k <= n; k++) {
			double t = (double) k / n;
			double[] p = g.em(t);
			if (f.fora(p[0], p[1]) < g.meia(t) + folga) {
				return true;
			}
		}
		return false;
	}

	// ================================================================================================== o chão

	/**
	 * Mede o chão cru nos nós da grade (PASSO_DO_CHAO) em volta do chão da queda (o núcleo e a borda, mais uma célula da grade) e confere
	 * que a queda não pede terraplenagem grande: os nós do núcleo variam até VARIACAO_DO_CHAO, e dois vizinhos (na grade, de lado ou de
	 * frente), quando um deles fica a até um passo do núcleo (os nós que entram na conta das colunas dele), até DEGRAU_DO_CHAO. Devolve os
	 * nós (Integer.MIN_VALUE: não medido) e, em grade[0], {i0, j0, ni, nj}; null se o chão não serve. Primeiro o destroço principal, o
	 * começo e o fim (o que reprova cedo mede pouco).
	 */
	private int[] medirChao(Forma f, int[][] grade) {
		double[] c = f.caixa(BORDA + PASSO_DO_CHAO * 1.5);
		int i0 = (int) Math.floor(c[0] / PASSO_DO_CHAO);
		int j0 = (int) Math.floor(c[1] / PASSO_DO_CHAO);
		int ni = (int) Math.floor(c[2] / PASSO_DO_CHAO) - i0 + 1;
		int nj = (int) Math.floor(c[3] / PASSO_DO_CHAO) - j0 + 1;
		int[] nos = new int[ni * nj];
		java.util.Arrays.fill(nos, Integer.MIN_VALUE);
		// primeiro os nós mais perto do começo, do meio e do fim do caminho
		int menor = Integer.MAX_VALUE;
		int maior = Integer.MIN_VALUE;
		for (double t : new double[] {0, 0.5, 1}) {
			double[] p = f.em(t);
			int x = (int) Math.round(p[0] / PASSO_DO_CHAO);
			int z = (int) Math.round(p[1] / PASSO_DO_CHAO);
			int y = this.greide.chaoEm(x * PASSO_DO_CHAO, z * PASSO_DO_CHAO);
			nos[(x - i0) * nj + (z - j0)] = y;
			menor = Math.min(menor, y);
			maior = Math.max(maior, y);
		}
		if (maior - menor > VARIACAO_DO_CHAO) {
			return null;
		}
		double alcance = BORDA + PASSO_DO_CHAO * 1.5;
		for (int i = 0; i < ni; i++) {
			for (int j = 0; j < nj; j++) {
				int x = (i0 + i) * PASSO_DO_CHAO;
				int z = (j0 + j) * PASSO_DO_CHAO;
				double fo = f.fora(x, z);
				if (fo > alcance || nos[i * nj + j] != Integer.MIN_VALUE) {
					continue;
				}
				int y = this.greide.chaoEm(x, z);
				nos[i * nj + j] = y;
				if (fo <= 0) {
					menor = Math.min(menor, y);
					maior = Math.max(maior, y);
					if (maior - menor > VARIACAO_DO_CHAO) {
						return null;
					}
				}
			}
		}
		// o degrau entre dois vizinhos, um deles a até um passo do núcleo: cada par uma vez (o de cima e o da direita de cada nó), nos dois
		// sentidos (⛑ 09/10/2026, a revisão: o laço partia só do nó perto do núcleo e olhava só os de cima e da direita, e o par com o nó
		// de longe no lado −x ou −z nunca era conferido)
		boolean[] perto = new boolean[ni * nj];
		for (int i = 0; i < ni; i++) {
			for (int j = 0; j < nj; j++) {
				perto[i * nj + j] = nos[i * nj + j] != Integer.MIN_VALUE
						&& f.fora((i0 + i) * PASSO_DO_CHAO, (j0 + j) * PASSO_DO_CHAO) <= PASSO_DO_CHAO;
			}
		}
		if (degrauDemais(nos, perto, ni, nj)) {
			return null;
		}
		grade[0] = new int[] {i0, j0, ni, nj};
		return nos;
	}

	/**
	 * Algum par de nós vizinhos da grade de ni × nj (de lado ou de frente), os dois medidos e um deles 'perto' do núcleo, difere mais que
	 * DEGRAU_DO_CHAO? Cada par uma vez, qualquer que seja o lado do nó perto.
	 */
	static boolean degrauDemais(int[] nos, boolean[] perto, int ni, int nj) {
		for (int i = 0; i < ni; i++) {
			for (int j = 0; j < nj; j++) {
				int k = i * nj + j;
				if (nos[k] != Integer.MIN_VALUE && (i + 1 < ni && degrau(nos, perto, k, k + nj) || j + 1 < nj && degrau(nos, perto, k, k + 1))) {
					return true;
				}
			}
		}
		return false;
	}

	/** Os nós a (medido) e b, os dois medidos e um deles perto do núcleo, diferem mais que DEGRAU_DO_CHAO? */
	private static boolean degrau(int[] nos, boolean[] perto, int a, int b) {
		return nos[b] != Integer.MIN_VALUE && (perto[a] || perto[b]) && Math.abs(nos[a] - nos[b]) > DEGRAU_DO_CHAO;
	}

	/**
	 * O CORTE E O ATERRO de uma queda (a conferência do /dd aviao contar e dos testes): o desvio da superfície planejada até o chão cru do
	 * gerador, |alvoLiso − Greide.chaoEm|, nas colunas do núcleo de 'passo' em 'passo' a partir do canto da caixa (cada medida do chão
	 * cru custa ~2 ms no jogo). O que o gerador cavou (as crateras, as ravinas) não entra: o chão cru não o tem. Devolve {o maior, a
	 * média, as colunas medidas}.
	 */
	public double[] corteEAterro(Queda q, int passo) {
		int[] c = q.caixa();
		int maior = 0;
		long soma = 0;
		int n = 0;
		for (int x = c[0]; x <= c[2]; x += passo) {
			for (int z = c[1]; z <= c[3]; z += passo) {
				if (!q.noNucleo(x, z)) {
					continue;
				}
				int d = Math.abs(q.alvoLiso(x, z) - this.greide.chaoEm(x, z));
				maior = Math.max(maior, d);
				soma += d;
				n++;
			}
		}
		return new double[] {maior, n == 0 ? 0 : (double) soma / n, n};
	}

	/** Esquece o que foi guardado (os testes da ordem dos chunks). */
	void esquecer() {
		this.daAproximacao.clear();
		this.doErmo.clear();
		synchronized (this.porRegiao) {
			this.porRegiao.clear();
		}
	}

	/** As quedas guardadas até agora (para a contagem do /dd: só o que já foi calculado). */
	public List<Queda> guardadas() {
		List<Queda> l = new ArrayList<>();
		for (Optional<Queda> q : this.daAproximacao.values()) {
			q.ifPresent(l::add);
		}
		for (Optional<Queda> q : this.doErmo.values()) {
			q.ifPresent(l::add);
		}
		return Collections.unmodifiableList(l);
	}
}
