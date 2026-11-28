package com.devilsden.ruinas.povoado;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.function.IntBinaryOperator;

import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * ONDE FICAM AS PISTAS DE TERRA (M4A2g, 09/10/2026). O pedido do dono, de 08/10/2026 (as perguntas do plano do M4A2, o texto fiel
 * em docs/design/01-capitulo-1-ambientacao.md): "Sim, pistas de terra": perto de algumas cidades SEM aeroporto, com 1 a 3 teco-tecos e
 * um hangarzinho, para o voo intermunicipal (o teco-teco) chegar a elas. Os números são proposta do agente.
 *
 * - QUEM TEM: a vila (CHANCE_NA_VILA) ou a metrópole sem aeroporto (CHANCE_NA_METROPOLE: a que não chega ao raio do aeroporto, ou a
 *   que chega e não achou sítio), pelo dado da ficha da cidade (local e determinístico).
 * - O QUE É (o SÍTIO, só a geometria e o chão cru): a PISTA de comprimento × (2·meia + 1) num eixo qualquer (não só X e Z: a pista de
 *   fazenda segue o terreno), a FAIXA aplainada em volta dela (o ACOSTAMENTO de cada lado e a CABECEIRA em cada ponta), o PÁTIO de terra
 *   de um lado (o lado da estrada), com o LOTE do hangarzinho (alinhado ao mundo, como todo prédio) e a porta da trilha de terra onde o
 *   ARRANJO sorteado diz ("nada com cara de padrão", 09/10/2026): o hangar num canto do pátio (qualquer um, a recuos sorteados do fundo e
 *   da lateral) ou do outro lado da pista; a porta num ponto sorteado do fundo ou na lateral do pátio (e, se a trilha dela não serve, no
 *   canto do fundo). O NÚCLEO (a faixa, o pátio e o lote) fica em H; o chão volta ao natural em MISTURA.
 * - ONDE: fora da cidade, a faixa a raio + folga + ESPACO_DO_PATIO do centro (a folga sorteada, depois as vizinhas), num dos 16 rumos
 *   (a partir de um giro sorteado), com o eixo apontando para a cidade, de lado para ela ou nas diagonais (EIXOS, mais o desvio
 *   sorteado). Vale o primeiro
 *   candidato que passa: longe dos vulcões, das outras cidades (e do lado certo do Voronoi delas), das rodovias da rede, dos trilhos e
 *   das reservas da ferrovia, das ruínas e dos aeroportos (o alcance e o acesso), com a TRILHA livre até a rodovia mais perto (a reta
 *   da porta do pátio até a beira dela: nunca cruza outra estrada nem trilho, nem entra numa cidade ou ruína) e com o chão cru plano o
 *   bastante (DESNIVEL na grade de GRADE_DO_CHAO).
 *
 * A ORDEM DE LEITURA (nível 1,5, como o sítio do aeroporto): lê os povoados (as cidades, as rodovias da rede, as ruínas, o proibido),
 * a ferrovia (os trilhos e as reservas: o nível 1), os sítios dos aeroportos (Aeroportos.sitio, o alcance e o acesso: o aeroporto
 * nunca lê as pistas) e o chão cru (nível 0). Nunca uma planta. A PlantaDaPista (nível 2) lê o sítio; os postos da rodovia (a planta
 * dela) só a planta lê, para a trilha desviar deles. Os sorteios: a semente da cidade com o sal próprio (SAL_PISTA), nos canais 1400 a
 * 1449 (a tabela CANAIS). Conta pura (PistasTest); os caches seguem "get, calcular fora, putIfAbsent".
 */
public final class Pistas {
	// ------------------------------------------------------------------------------- quem tem (a decisão do dono, 09/10/2026)
	/**
	 * A vila com pista de terra (o resto, sem). O DONO, 09/10/2026 ("Menos pistas", docs/design/01-capitulo-1-ambientacao.md, "As pistas
	 * de terra e as quedas vistas pelo dono"): a metade das chances da proposta do agente (16% e 30%: ~1 em cada 10 cidades sem aeroporto,
	 * ~160 pistas por mundo de 98 × 98 km), ~1 em cada 20 (~80 por mundo). O sítio de uma cidade não lê os das outras: as pistas de agora
	 * são as de antes com o dado abaixo da chance nova (a outra metade sumiu, e nenhuma mudou de lugar). Medido em "Medido" do doc 12.
	 */
	public static final double CHANCE_NA_VILA = 0.08;
	/** A metrópole sem aeroporto com pista de terra (a cidade grande sem aeroporto tem mais avião particular; a metade de 30%, o dono). */
	public static final double CHANCE_NA_METROPOLE = 0.15;

	// -------------------------------------------------------------------------------- as medidas (proposta do agente)
	/** O comprimento da pista: de 320 a 480, de 32 em 32 (abaixo da pista do aeroporto regional, de 576 a 704). */
	static final int COMPRIMENTO_MINIMO = 320;
	static final int PASSO_DO_COMPRIMENTO = 32;
	static final int COMPRIMENTOS = 6;
	/** A meia largura da pista (a largura é 2·meia + 1: 15, 17 ou 19). */
	static final int[] MEIAS = {7, 8, 9};
	/** A faixa aplainada além da pista: o acostamento de cada lado e a cabeceira em cada ponta. */
	public static final int ACOSTAMENTO = 4;
	public static final int CABECEIRA = 8;
	/** O pátio de terra (ao longo da pista × o fundo, além do acostamento). */
	static final int[] LARGURAS_DO_PATIO = {52, 68};
	static final int[] FUNDOS_DO_PATIO = {30, 38};
	/** O lote do hangarzinho ({a frente, o fundo}): por dentro, de 12 × 10 a 16 × 12 (o teco-teco tem 11 m de envergadura e 8,3 de comprimento). */
	static final int[][] HANGARES = {{14, 12}, {16, 12}, {16, 14}, {18, 14}};
	/** O chão volta ao natural em MISTURA blocos fora do núcleo; o lote é aplainado com MARGEM_DO_LOTE em volta. */
	public static final int MISTURA = 16;
	public static final int MARGEM_DO_LOTE = 2;

	// ---------------------------------- o arranjo: onde fica o hangarzinho e de onde sai a trilha (proposta do agente, 09/10/2026)
	/**
	 * "Nada com cara de padrão" (docs/aprendizados/o-detalhe-de-todos-vira-padrao.md): o hangarzinho do outro lado da pista em
	 * CHANCE_DO_OUTRO_LADO (na beira da faixa, num u sorteado perto do pátio); senão, num canto do fundo do pátio, o do lado da rodovia em
	 * CHANCE_DO_LADO_DA_RODOVIA (o resto, o de longe dela), a RECUO_DO_LADO da lateral e a RECUO_DO_FUNDO (até a frente dele ficar a
	 * FRENTE_DO_HANGAR da faixa) do fundo, sorteados. O do outro lado fica a ALEM_DO_PATIO do pátio, no máximo, ao longo da pista.
	 */
	static final double CHANCE_DO_OUTRO_LADO = 0.2;
	static final double CHANCE_DO_LADO_DA_RODOVIA = 0.3;
	static final double[] RECUO_DO_LADO = {3, 16};
	static final double RECUO_DO_FUNDO = 3;
	static final double FRENTE_DO_HANGAR = 5;
	static final double ALEM_DO_PATIO = 30;
	/**
	 * A porta da trilha: na lateral do pátio do outro lado do hangar em CHANCE_PORTA_NA_LATERAL (num v sorteado, de PORTA_NA_LATERAL[0] da
	 * faixa a PORTA_NA_LATERAL[1] do fundo); senão, num ponto sorteado do fundo, a FOLGA_DA_PORTA do canto e do hangar.
	 */
	static final double CHANCE_PORTA_NA_LATERAL = 0.35;
	static final double[] PORTA_NA_LATERAL = {8, 3};
	static final double FOLGA_DA_PORTA = 6;

	// ------------------------------------------------------------------------------------ o sítio (proposta do agente)
	/** Da borda da cidade até a faixa (mais ESPACO_DO_PATIO), na ordem da busca (a preferida sorteada primeiro). */
	static final int[] FOLGAS = {40, 80, 130, 190, 260};
	/** O lugar do pátio do lado da cidade (o pátio vai do lado da estrada, que pode ser o da cidade). */
	static final int ESPACO_DO_PATIO = 48;
	/** O núcleo fica a raio + isto do centro de cada OUTRA cidade, e cada canto dele VORONOI mais perto da própria. */
	static final double LONGE_DO_POVOADO = 100;
	static final double VORONOI = 60;
	/** Nenhum ponto de rodovia da rede a menos disto do núcleo: a MISTURA, o talude da rodovia e o posto da beira dela (até ~50). */
	static final double LONGE_DA_RODOVIA = 64;
	/** Nenhum ponto de trilho a menos disto (mais a meia largura dele) do núcleo; nenhuma reserva da ferrovia a menos de LONGE_DA_RESERVA. */
	static final double LONGE_DO_TRILHO = 80;
	static final double LONGE_DA_RESERVA = 64;
	/** A ruína (o centro) a raio + isto do núcleo; o aeroporto (a caixa do alcance) a isto, e o acesso dele a LONGE_DO_ACESSO. */
	static final double LONGE_DA_RUINA = 40;
	static final double LONGE_DO_AEROPORTO = 150;
	static final double LONGE_DO_ACESSO = 64;
	/** O núcleo a pelo menos isto do centro de cada vulcão (a região vai até 577: o mesmo do aeroporto). */
	static final double LONGE_DO_VULCAO = 640;

	// -------------------------------------------------------------------------------- a trilha (proposta do agente)
	/** A trilha de terra, da porta do pátio até a beira da rodovia: no máximo isto. */
	static final double TRILHA_MAXIMA = 260;
	/** A trilha fica a isto (mais a meia largura) dos trilhos e das reservas, das outras rodovias, da borda das cidades e das ruínas. */
	static final double TRILHA_LONGE_DO_TRILHO = 30;
	static final double TRILHA_LONGE_DA_RODOVIA = 16;
	static final double TRILHA_LONGE_DO_POVOADO = 24;
	static final double TRILHA_LONGE_DA_RUINA = 12;
	/** As junções na rodovia: a estação mais perto da porta e as vizinhas (a planta pula a que cai num posto). */
	static final double[] DESVIOS_DA_JUNCAO = {0, 24, -24, 48, -48, 72, -72};

	// ------------------------------------------------------------------------------------- o chão (proposta do agente)
	/** O chão cru medido na grade de GRADE_DO_CHAO ao longo da faixa (e no pátio) varia no máximo DESNIVEL. */
	static final int DESNIVEL = 14;
	static final int GRADE_DO_CHAO = 32;
	/**
	 * Os eixos tentados em cada rumo (graus a partir do rumo da cidade para a pista: apontando para a cidade, de lado, nas diagonais),
	 * mais o desvio sorteado (até ±15).
	 */
	static final double[] EIXOS = {0, 90, 45, -45};
	/** Quantos candidatos medem o chão (cada medida custa ~2 ms no jogo); depois deles, a cidade fica sem pista. */
	static final int TENTATIVAS_DO_CHAO = 60;

	/**
	 * Nenhuma parte da pista (o núcleo, a mistura e a trilha) fica a mais disto do centro da cidade: o raio (520), a folga (260), o
	 * espaço do pátio (48), a faixa inteira (2 × hypot(248, 13,5): 497), o pátio (38), a mistura (16) e a trilha (260): 1.639.
	 */
	public static final int ALCANCE = 1700;
	/**
	 * A BUSCA dos sítios perto (o sitiosPerto): o ALCANCE com o raio da maior metrópole do mapa do jogo (o Povoados.MAIOR_DISCO, 593, no lugar
	 * dos 520: 1.712 mais a mesma folga de 61; a revisão da J2, 28/11/2026). Só a busca: quem passa é o alcance de cada sítio, e a saída do
	 * mapa de antes não muda.
	 */
	static final int ALCANCE_DA_BUSCA = ALCANCE - 520 + Povoados.MAIOR_DISCO;

	// ------------------------------------------------------------------------------- os sorteios (canais 1400 a 1449)
	public static final long SAL_PISTA = 0x9157ADE7E44AL;
	/** Se a cidade tem pista; o comprimento, a largura, a folga, o giro dos rumos, o desvio do eixo, o pátio e o hangar (o sítio). */
	public static final long C_TEM = 1400;
	public static final long C_COMPRIMENTO = 1401;
	public static final long C_LARGURA = 1402;
	public static final long C_FOLGA = 1403;
	public static final long C_GIRO = 1404;
	public static final long C_ANGULO = 1405;
	public static final long C_PATIO = 1406;
	public static final long C_HANGAR = 1407;
	/** A planta: o estado, a biruta, os tambores, os postes da cerca, os pneus da borda, os lugares de avião e as dunas. */
	public static final long C_ESTADO = 1408;
	public static final long C_BIRUTA = 1409;
	public static final long C_TAMBORES = 1410;
	public static final long C_CERCA = 1411;
	public static final long C_PNEUS = 1412;
	public static final long C_LUGARES = 1413;
	public static final long C_DUNA = 1414;
	/** Os ruídos de coluna (o dado nas coordenadas, sem sal): o leito, as trilhas das rodas, os buracos, a duna, o monte, o mato. */
	public static final long R_LEITO = 1415;
	public static final long R_RODA = 1416;
	public static final long R_BURACO = 1417;
	public static final long R_DUNA = 1418;
	public static final long R_MONTE = 1419;
	public static final long R_MATO = 1420;
	/**
	 * O arranjo do sítio (onde fica o hangarzinho, de onde sai a trilha) e o que cada pista tem na planta (a biruta, os tambores e onde, a
	 * cerca e os trechos dela, os pneus e o espaço deles): "nada com cara de padrão" (09/10/2026).
	 */
	public static final long C_ARRANJO = 1421;
	public static final long C_MOBILIA = 1422;
	/** Os pares (sal, canal) das pistas (o sal 0: os ruídos de coluna). Nenhum se repete, nem com o aeroporto e a ferrovia (PistasTest). */
	public static final long[][] CANAIS = {{SAL_PISTA, C_TEM}, {SAL_PISTA, C_COMPRIMENTO}, {SAL_PISTA, C_LARGURA}, {SAL_PISTA, C_FOLGA},
			{SAL_PISTA, C_GIRO}, {SAL_PISTA, C_ANGULO}, {SAL_PISTA, C_PATIO}, {SAL_PISTA, C_HANGAR}, {SAL_PISTA, C_ESTADO}, {SAL_PISTA, C_BIRUTA},
			{SAL_PISTA, C_TAMBORES}, {SAL_PISTA, C_CERCA}, {SAL_PISTA, C_PNEUS}, {SAL_PISTA, C_LUGARES}, {SAL_PISTA, C_DUNA}, {0, R_LEITO},
			{0, R_RODA}, {0, R_BURACO}, {0, R_DUNA}, {0, R_MONTE}, {0, R_MATO}, {SAL_PISTA, C_ARRANJO}, {SAL_PISTA, C_MOBILIA}};

	/**
	 * O ARRANJO do sítio (sorteado uma vez por cidade, antes da busca; as frações de 0 a 1): o hangarzinho do outro lado da pista
	 * ('outroLado', no u 'ao' perto do pátio) ou num canto do pátio (o do lado da rodovia com 'ladoDaRodovia'; os recuos 'doLado' e
	 * 'doFundo'); a porta da trilha na lateral do pátio ('portaNaLateral') ou no fundo, em 'ondeDaPorta'. CANTO: o arranjo de antes (o
	 * hangar no canto de longe da rodovia, a 3 do fundo e da lateral; a porta no outro canto do fundo), para os testes.
	 */
	public record Arranjo(boolean outroLado, boolean ladoDaRodovia, double ao, double doLado, double doFundo, boolean portaNaLateral,
			double ondeDaPorta) {
		public static final Arranjo CANTO = new Arranjo(false, false, 0.5, 0, 0, false, 0);
	}

	/** Os motivos de cada candidato recusado, somados no jogo todo (o /dd pista contar). */
	private static final String[] MOTIVOS = {"candidatos", "vulcao", "povoado", "voronoi", "rodovia", "trilho", "ruina", "aeroporto",
			"sem_estrada", "trilha", "chao", "chao_demais", "achadas", "sem_lugar"};
	private static final int M_CANDIDATO = 0;
	private static final int M_VULCAO = 1;
	private static final int M_POVOADO = 2;
	private static final int M_VORONOI = 3;
	private static final int M_RODOVIA = 4;
	private static final int M_TRILHO = 5;
	private static final int M_RUINA = 6;
	private static final int M_AEROPORTO = 7;
	private static final int M_SEM_ESTRADA = 8;
	private static final int M_TRILHA = 9;
	private static final int M_CHAO = 10;
	private static final int M_CHAO_DEMAIS = 11;
	private static final int M_ACHADA = 12;
	private static final int M_SEM_LUGAR = 13;
	private static final AtomicLongArray CONTAGEM = new AtomicLongArray(MOTIVOS.length);

	/**
	 * O SÍTIO de uma pista de terra: a cidade, o meio da pista (cx, cz: contínuo), o ângulo do eixo (radianos: +u vai para (cos, sen)),
	 * o lado do pátio (o +v é o lado do pátio: (−sen, cos) vezes o lado), o comprimento e a meia largura da pista, o meio do pátio ao
	 * longo de u, a largura e o fundo dele, o LOTE do hangarzinho ({x0, z0, x1, z1}, colunas inclusivas), a frente dele (a ordem do
	 * Predio.Frente: 0 norte, 1 sul, 2 leste, 3 oeste: a porta olha para a pista), o lado do pátio onde fica o hangar (+1 ou −1 em u; a
	 * porta da trilha sai do outro), o ARRANJO (onde ficam o hangar e a porta), as TRILHAS candidatas ({o x e o z da porta, o x e o z da
	 * junção na beira da rodovia}, na ordem de preferência: a planta pula a que cai num posto), a altura H (a mediana do chão cru medido),
	 * a folga da cidade, os candidatos recusados antes, as medidas do chão cru e a semente (com o sal da pista).
	 * <p>
	 * As coordenadas locais: u ao longo do eixo, v de través, positivo para o pátio; a coluna (x, z) conta pelo meio, (x + 0,5, z + 0,5).
	 */
	public static final class Sitio {
		private final Povoado cidade;
		private final double cx;
		private final double cz;
		private final double angulo;
		private final int lado;
		private final int comprimento;
		private final int meia;
		private final double uPatio;
		private final int larguraDoPatio;
		private final int fundoDoPatio;
		private final int[] lote;
		private final int frente;
		private final int ladoDoHangar;
		private final Arranjo arranjo;
		private final List<double[]> trilhas;
		private final int altura;
		private final int folga;
		private final int recusados;
		private final int medidas;
		private final long semente;
		private final double ax;
		private final double az;
		private final double nx;
		private final double nz;

		public Sitio(Povoado cidade, double cx, double cz, double angulo, int lado, int comprimento, int meia, double uPatio, int larguraDoPatio,
				int fundoDoPatio, int[] lote, int frente, int ladoDoHangar, Arranjo arranjo, List<double[]> trilhas, int altura, int folga,
				int recusados, int medidas, long semente) {
			this.cidade = cidade;
			this.cx = cx;
			this.cz = cz;
			this.angulo = angulo;
			this.lado = lado;
			this.comprimento = comprimento;
			this.meia = meia;
			this.uPatio = uPatio;
			this.larguraDoPatio = larguraDoPatio;
			this.fundoDoPatio = fundoDoPatio;
			this.lote = lote.clone();
			this.frente = frente;
			this.ladoDoHangar = ladoDoHangar;
			this.arranjo = arranjo;
			List<double[]> t = new ArrayList<>();
			for (double[] d : trilhas) {
				t.add(d.clone());
			}
			this.trilhas = Collections.unmodifiableList(t);
			this.altura = altura;
			this.folga = folga;
			this.recusados = recusados;
			this.medidas = medidas;
			this.semente = semente;
			this.ax = Math.cos(angulo);
			this.az = Math.sin(angulo);
			this.nx = -this.az * lado;
			this.nz = this.ax * lado;
		}

		public Povoado cidade() {
			return this.cidade;
		}

		public double cx() {
			return this.cx;
		}

		public double cz() {
			return this.cz;
		}

		/** O ângulo do eixo (radianos, no mundo: +u vai para (cos, sen)). */
		public double angulo() {
			return this.angulo;
		}

		/** O lado do pátio (+1 ou −1: o +v local é o lado do pátio). */
		public int lado() {
			return this.lado;
		}

		public int comprimento() {
			return this.comprimento;
		}

		/** A meia largura da pista (a largura é 2·meia + 1). */
		public int meia() {
			return this.meia;
		}

		public double uPatio() {
			return this.uPatio;
		}

		public int larguraDoPatio() {
			return this.larguraDoPatio;
		}

		public int fundoDoPatio() {
			return this.fundoDoPatio;
		}

		/** O lote do hangarzinho {x0, z0, x1, z1} (colunas inclusivas). */
		public int[] lote() {
			return this.lote.clone();
		}

		/** A frente do hangarzinho (0 norte, 1 sul, 2 leste, 3 oeste: a ordem do Predio.Frente). */
		public int frente() {
			return this.frente;
		}

		/** De que lado do pátio (em u: +1 ou −1) fica o hangar; a porta da trilha fica no outro. */
		public int ladoDoHangar() {
			return this.ladoDoHangar;
		}

		/** O arranjo sorteado (onde ficam o hangar e a porta da trilha). */
		public Arranjo arranjo() {
			return this.arranjo;
		}

		/** O hangarzinho fica do outro lado da pista (e não no pátio)? */
		public boolean hangarDoOutroLado() {
			return this.arranjo.outroLado();
		}

		/** O lote do hangarzinho na conta local: {u0, u1, v0, v1} (a caixa dos quatro cantos dele). */
		public double[] loteLocal() {
			double[] c = {Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE};
			for (double[] q : new double[][] {{this.lote[0], this.lote[1]}, {this.lote[2] + 1, this.lote[1]}, {this.lote[0], this.lote[3] + 1},
					{this.lote[2] + 1, this.lote[3] + 1}}) {
				double u = this.u(q[0], q[1]);
				double v = this.v(q[0], q[1]);
				c[0] = Math.min(c[0], u);
				c[1] = Math.max(c[1], u);
				c[2] = Math.min(c[2], v);
				c[3] = Math.max(c[3], v);
			}
			return c;
		}

		/** As trilhas candidatas {px, pz, jx, jz} (a porta no pátio e a junção na beira da rodovia), na ordem de preferência. */
		public List<double[]> trilhas() {
			return this.trilhas;
		}

		/** H: o y do topo do chão em todo o núcleo. */
		public int altura() {
			return this.altura;
		}

		public int folga() {
			return this.folga;
		}

		public int recusados() {
			return this.recusados;
		}

		/** Quantas vezes a busca mediu o chão cru (o custo da primeira visita). */
		public int medidas() {
			return this.medidas;
		}

		public long semente() {
			return this.semente;
		}

		// ---------------------------------------------------------------------------------------- a conta local
		/** O u (ao longo do eixo) do ponto contínuo (px, pz). */
		public double u(double px, double pz) {
			return (px - this.cx) * this.ax + (pz - this.cz) * this.az;
		}

		/** O v (de través, positivo para o pátio) do ponto contínuo (px, pz). */
		public double v(double px, double pz) {
			return (px - this.cx) * this.nx + (pz - this.cz) * this.nz;
		}

		/** O ponto local (u, v) no mundo: {x, z} contínuos. */
		public double[] noMundo(double u, double v) {
			return new double[] {this.cx + this.ax * u + this.nx * v, this.cz + this.az * u + this.nz * v};
		}

		/** O vetor local (du, dv) no mundo: {dx, dz}. */
		public double[] direcao(double du, double dv) {
			return new double[] {this.ax * du + this.nx * dv, this.az * du + this.nz * dv};
		}

		/** O meio comprimento da pista e a meia largura dela (contínuos: a coluna conta pelo meio). */
		public double meioDaPista() {
			return this.comprimento / 2.0;
		}

		public double meiaDaPista() {
			return this.meia + 0.5;
		}

		/** O meio comprimento e a meia largura da FAIXA aplainada (a pista, o acostamento e a cabeceira). */
		public double meioDaFaixa() {
			return this.comprimento / 2.0 + CABECEIRA;
		}

		public double meiaDaFaixa() {
			return this.meia + 0.5 + ACOSTAMENTO;
		}

		/** O pátio na conta local: {u0, u1, v0, v1} (o v0 encosta na faixa). */
		public double[] patio() {
			double v0 = this.meiaDaFaixa();
			return new double[] {this.uPatio - this.larguraDoPatio / 2.0, this.uPatio + this.larguraDoPatio / 2.0, v0, v0 + this.fundoDoPatio};
		}

		/** A coluna fica na pista (o leito batido)? */
		public boolean naPista(int x, int z) {
			double u = this.u(x + 0.5, z + 0.5);
			double v = this.v(x + 0.5, z + 0.5);
			return Math.abs(u) <= this.meioDaPista() && Math.abs(v) <= this.meiaDaPista();
		}

		/** A coluna fica na faixa aplainada (a pista, o acostamento, a cabeceira)? */
		public boolean naFaixa(int x, int z) {
			double u = this.u(x + 0.5, z + 0.5);
			double v = this.v(x + 0.5, z + 0.5);
			return Math.abs(u) <= this.meioDaFaixa() && Math.abs(v) <= this.meiaDaFaixa();
		}

		/** A coluna fica no pátio (o retângulo local dele, fora da faixa)? */
		public boolean noPatio(int x, int z) {
			double[] p = this.patio();
			double u = this.u(x + 0.5, z + 0.5);
			double v = this.v(x + 0.5, z + 0.5);
			return u >= p[0] && u <= p[1] && v > p[2] && v <= p[3];
		}

		/** A coluna fica no lote do hangarzinho? */
		public boolean noLote(int x, int z) {
			return x >= this.lote[0] && x <= this.lote[2] && z >= this.lote[1] && z <= this.lote[3];
		}

		/** A coluna fica no NÚCLEO (o chão em H: a faixa, o pátio e o lote com a margem)? */
		public boolean noNucleo(int x, int z) {
			return this.distanciaAoNucleo(x + 0.5, z + 0.5) <= 0;
		}

		/** A distância do ponto contínuo (px, pz) ao núcleo (0 dentro). */
		public double distanciaAoNucleo(double px, double pz) {
			double u = this.u(px, pz);
			double v = this.v(px, pz);
			double faixa = fora(u, v, -this.meioDaFaixa(), this.meioDaFaixa(), -this.meiaDaFaixa(), this.meiaDaFaixa());
			double[] p = this.patio();
			double patio = fora(u, v, p[0], p[1], p[2], p[3]);
			int m = MARGEM_DO_LOTE;
			double lote = fora(px, pz, this.lote[0] - m, this.lote[2] + 1 + m, this.lote[1] - m, this.lote[3] + 1 + m);
			return Math.min(faixa, Math.min(patio, lote));
		}

		/** O retângulo do mundo {x0, z0, x1, z1} (colunas) do núcleo. */
		public int[] caixa() {
			double[] p = this.patio();
			double[][] pts = {this.noMundo(-this.meioDaFaixa(), -this.meiaDaFaixa()), this.noMundo(this.meioDaFaixa(), -this.meiaDaFaixa()),
					this.noMundo(-this.meioDaFaixa(), this.meiaDaFaixa()), this.noMundo(this.meioDaFaixa(), this.meiaDaFaixa()),
					this.noMundo(p[0], p[3]), this.noMundo(p[1], p[3]), {this.lote[0] - MARGEM_DO_LOTE, this.lote[1] - MARGEM_DO_LOTE},
					{this.lote[2] + 1 + MARGEM_DO_LOTE, this.lote[3] + 1 + MARGEM_DO_LOTE}};
			double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (double[] q : pts) {
				c[0] = Math.min(c[0], q[0]);
				c[1] = Math.min(c[1], q[1]);
				c[2] = Math.max(c[2], q[0]);
				c[3] = Math.max(c[3], q[1]);
			}
			return new int[] {(int) Math.floor(c[0]) - 1, (int) Math.floor(c[1]) - 1, (int) Math.floor(c[2]) + 1, (int) Math.floor(c[3]) + 1};
		}

		/** Tudo o que a pista mexe no mundo {x0, z0, x1, z1}: o núcleo com a MISTURA e as trilhas candidatas (com a meia largura delas). */
		public int[] alcance() {
			int[] c = this.caixa();
			int[] a = {c[0] - MISTURA, c[1] - MISTURA, c[2] + MISTURA, c[3] + MISTURA};
			for (double[] t : this.trilhas) {
				a[0] = Math.min(a[0], (int) Math.floor(Math.min(t[0], t[2])) - 3);
				a[1] = Math.min(a[1], (int) Math.floor(Math.min(t[1], t[3])) - 3);
				a[2] = Math.max(a[2], (int) Math.floor(Math.max(t[0], t[2])) + 3);
				a[3] = Math.max(a[3], (int) Math.floor(Math.max(t[1], t[3])) + 3);
			}
			return a;
		}

		/** A assinatura do sítio (o que a ordem dos pedidos não pode mudar: o PistasTest compara duas contas). */
		public String assinatura() {
			StringBuilder t = new StringBuilder(String.format(Locale.ROOT, "%d,%d %.6f,%.6f %.6f %d %d %d %.3f %d %d %s %d %d %d %d", this.cidade.x(),
					this.cidade.z(), this.cx, this.cz, this.angulo, this.lado, this.comprimento, this.meia, this.uPatio, this.larguraDoPatio,
					this.fundoDoPatio, Arrays.toString(this.lote), this.frente, this.ladoDoHangar, this.altura, this.folga));
			t.append(' ').append(this.arranjo);
			for (double[] d : this.trilhas) {
				t.append(' ').append(Arrays.toString(d));
			}
			return t.toString();
		}

		@Override
		public String toString() {
			return String.format(Locale.ROOT, "Pista[%s (%d, %d) r %d: o meio (%.1f, %.1f), %d x %d a %.0f graus, H %d, o lote %s, %d trilhas]",
					this.cidade.tipo(), this.cidade.x(), this.cidade.z(), this.cidade.raio(), this.cx, this.cz, this.comprimento, 2 * this.meia + 1,
					Math.toDegrees(this.angulo), this.altura, Arrays.toString(this.lote), this.trilhas.size());
		}
	}

	/** A distância de (u, v) ao retângulo [u0, u1] × [v0, v1] (0 dentro). */
	static double fora(double u, double v, double u0, double u1, double v0, double v1) {
		double du = Math.max(0, Math.max(u0 - u, u - u1));
		double dv = Math.max(0, Math.max(v0 - v, v - v1));
		return Math.hypot(du, dv);
	}

	/** O que a busca de uma cidade evita, lido uma vez. */
	private record Obstaculos(List<Povoado> cidades, List<Trecho> rodovias, List<double[]> caixasDasRodovias, List<Trilho> trilhos,
			List<Terminais.Reserva> reservas, List<Povoado> ruinas, List<double[]> vulcoes, List<Aeroportos.Sitio> aeroportos, List<Trecho> acessos) {
	}

	private final Povoados povoados;
	private final Ferrovias ferrovias;
	private final Aeroportos aeroportos;
	private final Ferrovias.Vulcoes vulcoes;
	private final IntBinaryOperator chao;
	private final Ferrovias.Guardados<Long, Optional<Sitio>> sitios = new Ferrovias.Guardados<>(256);

	/**
	 * Lê os povoados, a ferrovia (o nível 1), os sítios dos aeroportos (o nível 1,5), os centros dos vulcões e o chão cru ('chao': o y do
	 * topo do chão do gerador em (x, z), o Greide.chaoEm no jogo).
	 */
	public Pistas(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, IntBinaryOperator chao) {
		this.povoados = povoados;
		this.ferrovias = ferrovias;
		this.aeroportos = aeroportos;
		this.vulcoes = vulcoes;
		this.chao = chao;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/** A semente da pista da cidade (com o sal próprio: nunca a semente crua do povoado). */
	public static long semente(Povoado c) {
		return Povoados.mistura(c.semente() ^ SAL_PISTA);
	}

	/** O dado da pista de semente 's' (o Povoados.dado). */
	public double dado(long s, long k, long canal) {
		return this.povoados.dado(s, k, canal);
	}

	/** A chance da cidade ter pista (0 para quem não é vila nem metrópole). */
	public static double chance(Povoado c) {
		return c.tipo() == Tipo.VILA ? CHANCE_NA_VILA : c.tipo() == Tipo.METROPOLE ? CHANCE_NA_METROPOLE : 0;
	}

	/** O dado da cidade sorteou a pista (antes de saber se ela é elegível e se cabe)? */
	public boolean sorteada(Povoado c) {
		return this.dado(semente(c), 0, C_TEM) < chance(c);
	}

	/** A cidade pode ter pista de terra: a vila, ou a metrópole sem aeroporto (sem o raio dele, ou sem o sítio dele)? */
	public boolean elegivel(Povoado c) {
		if (c.tipo() == Tipo.VILA) {
			return true;
		}
		return c.tipo() == Tipo.METROPOLE && (!Aeroportos.tem(c) || this.aeroportos.sitio(c) == null);
	}

	/** "candidatos 40, vulcao 3, ...": o que aconteceu com os candidatos a pista até agora, neste jogo. */
	public static String motivos() {
		StringBuilder texto = new StringBuilder();
		for (int i = 0; i < MOTIVOS.length; i++) {
			texto.append(i == 0 ? "" : ", ").append(MOTIVOS[i]).append(' ').append(CONTAGEM.get(i));
		}
		return texto.toString();
	}

	// ==================================================================================================== o sítio
	/** O sítio da pista de terra da cidade (null se ela não tem: não sorteou, não é elegível ou não coube), guardado. */
	public Sitio sitio(Povoado c) {
		if (!this.sorteada(c) || !this.elegivel(c)) {
			return null;
		}
		Optional<Sitio> guardado = this.sitios.get(c.semente());
		if (guardado != null) {
			return guardado.orElse(null);
		}
		Sitio s = this.calcular(c);
		return this.sitios.guardar(c.semente(), Optional.ofNullable(s)).orElse(null);
	}

	/** Os sítios cujo alcance (o núcleo, a mistura e as trilhas), alargado de 'folga', encosta no retângulo. */
	public List<Sitio> sitiosPerto(int x0, int z0, int x1, int z1, double folga) {
		List<Sitio> perto = new ArrayList<>();
		double busca = ALCANCE_DA_BUSCA + folga;
		int alcance = (int) Math.ceil((Math.max(x1 - x0, z1 - z0) / 2.0 + busca) / Povoados.CELULA_VILA) + 1;
		for (Povoado c : this.povoados.nosPerto(Math.floorDiv(x0 + x1, 2), Math.floorDiv(z0 + z1, 2), alcance)) {
			if (Aeroportos.distancia(new int[] {x0, z0, x1, z1}, c.x(), c.z()) > busca) {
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
		List<Trecho> rodovias = this.povoados.trechosPerto(x0, z0, x1, z1, 0);
		List<double[]> caixas = new ArrayList<>();
		for (Trecho t : rodovias) {
			caixas.add(Aeroportos.caixa(t));
		}
		List<Trilho> trilhos = this.ferrovias.trilhosPerto(x0, z0, x1, z1, 0);
		List<Terminais.Reserva> reservas = this.ferrovias.reservasPerto(x0, z0, x1, z1, 0);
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
		List<Aeroportos.Sitio> aeroportos = this.aeroportos.sitiosPerto(x0, z0, x1, z1, LONGE_DO_AEROPORTO, true);
		List<Trecho> acessos = new ArrayList<>();
		for (Aeroportos.Sitio a : aeroportos) {
			acessos.add(a.acesso());
		}
		return new Obstaculos(cidades, rodovias, caixas, trilhos, reservas, ruinas, vulcoes, aeroportos, acessos);
	}

	/**
	 * A busca em ordem fixa: as folgas a partir da preferida, os 16 rumos a partir do giro, os EIXOS (de lado para a cidade, apontando
	 * para ela e nas duas diagonais, mais o desvio sorteado: as rodovias saem da cidade para fora, e a pista de lado as corta). Os
	 * sorteios saem todos antes (a sequência não muda com o que não cabe). O chão só é medido no candidato que passou no resto, e no
	 * máximo em TENTATIVAS_DO_CHAO deles.
	 */
	private Sitio buscar(Povoado c, long s, Obstaculos ob) {
		int comprimento = COMPRIMENTO_MINIMO + PASSO_DO_COMPRIMENTO * Math.min(COMPRIMENTOS - 1, (int) (this.dado(s, 0, C_COMPRIMENTO) * COMPRIMENTOS));
		int meia = MEIAS[Math.min(MEIAS.length - 1, (int) (this.dado(s, 0, C_LARGURA) * MEIAS.length))];
		int largura = LARGURAS_DO_PATIO[0] + (int) (this.dado(s, 0, C_PATIO) * (LARGURAS_DO_PATIO[1] - LARGURAS_DO_PATIO[0] + 1));
		int fundo = FUNDOS_DO_PATIO[0] + (int) (this.dado(s, 1, C_PATIO) * (FUNDOS_DO_PATIO[1] - FUNDOS_DO_PATIO[0] + 1));
		int[] hangar = HANGARES[Math.min(HANGARES.length - 1, (int) (this.dado(s, 0, C_HANGAR) * HANGARES.length))];
		double giro = this.dado(s, 0, C_GIRO) * 22.5;
		double desvio = (this.dado(s, 0, C_ANGULO) * 2 - 1) * 15;
		int preferida = Math.min(FOLGAS.length - 1, (int) (this.dado(s, 0, C_FOLGA) * FOLGAS.length));
		Arranjo arranjo = new Arranjo(this.dado(s, 0, C_ARRANJO) < CHANCE_DO_OUTRO_LADO, this.dado(s, 1, C_ARRANJO) < CHANCE_DO_LADO_DA_RODOVIA,
				this.dado(s, 2, C_ARRANJO), this.dado(s, 3, C_ARRANJO), this.dado(s, 4, C_ARRANJO), this.dado(s, 5, C_ARRANJO) < CHANCE_PORTA_NA_LATERAL,
				this.dado(s, 6, C_ARRANJO));
		int recusados = 0;
		int[] medidas = {0};
		int noChao = 0;
		for (int f : Aeroportos.ordemPelaPreferida(preferida, FOLGAS.length)) {
			for (int k = 0; k < 16; k++) {
				double rumo = giro + 22.5 * k;
				for (double gira : EIXOS) {
					CONTAGEM.incrementAndGet(M_CANDIDATO);
					double angulo = Math.toRadians(rumo + gira + desvio);
					Sitio cand = this.posicionar(c, s, Math.toRadians(rumo), angulo, comprimento, meia, largura, fundo, hangar, arranjo, FOLGAS[f], ob,
							recusados);
					int motivo = cand == null ? M_SEM_ESTRADA : this.motivo(cand, ob);
					if (motivo < 0) {
						if (noChao >= TENTATIVAS_DO_CHAO) {
							CONTAGEM.incrementAndGet(M_CHAO_DEMAIS);
							return null;
						}
						noChao++;
						int h = this.medirChao(cand, medidas);
						if (h != Integer.MIN_VALUE) {
							return montar(c, cand.cx, cand.cz, cand.angulo, cand.lado, comprimento, meia, cand.uPatio, largura, fundo, hangar,
									cand.ladoDoHangar, arranjo, cand.trilhas, h, FOLGAS[f], recusados, medidas[0], s);
						}
						motivo = M_CHAO;
					}
					CONTAGEM.incrementAndGet(motivo);
					recusados++;
				}
			}
		}
		return null;
	}

	/**
	 * O candidato: o meio da pista no rumo (radianos, da cidade para a pista), empurrado até a faixa (alargada de ESPACO_DO_PATIO de
	 * través) ficar a raio + folga do centro (busca binária); o pátio do lado da rodovia mais perto, no u mais perto dela; o hangar no
	 * canto do pátio de longe da rodovia (ao longo de u; o do lado dela, com o arranjo) ou do outro lado da pista, e a porta da trilha do
	 * outro lado do hangar (portas); as trilhas candidatas de cada porta, na ordem (trilhas). Null sem rodovia ao alcance da trilha.
	 */
	private Sitio posicionar(Povoado c, long s, double rumo, double angulo, int comprimento, int meia, int largura, int fundo, int[] hangar,
			Arranjo arranjo, int folga, Obstaculos ob, int recusados) {
		double mf = comprimento / 2.0 + CABECEIRA;
		double hv = meia + 0.5 + ACOSTAMENTO + ESPACO_DO_PATIO;
		double alfa = rumo - angulo;
		double ca = Math.abs(Math.cos(alfa));
		double sa = Math.abs(Math.sin(alfa));
		double alvo = c.raio() + folga;
		double lo = 0;
		double hi = 6000;
		for (int passo = 0; passo < 40; passo++) {
			double d = (lo + hi) / 2;
			if (Math.hypot(Math.max(0, d * ca - mf), Math.max(0, d * sa - hv)) < alvo) {
				lo = d;
			} else {
				hi = d;
			}
		}
		double cx = c.x() + 0.5 + Math.cos(rumo) * hi;
		double cz = c.z() + 0.5 + Math.sin(rumo) * hi;
		// a rodovia mais perto da faixa (fora das cidades): o lado do pátio e o u dele
		Sitio base = new Sitio(c, cx, cz, angulo, 1, comprimento, meia, 0, largura, fundo, new int[] {0, 0, 0, 0}, 0, 1, arranjo, List.of(), 0,
				folga, recusados, 0, s);
		double[] perto = this.rodoviaMaisPerto(base, cx, cz, TRILHA_MAXIMA + fundo, ob, true);
		if (perto == null) {
			return null;
		}
		int lado = base.v(perto[0], perto[1]) >= 0 ? 1 : -1;
		double limiteDoPatio = comprimento / 2.0 - largura / 2.0 - 6;
		double uDaRodovia = base.u(perto[0], perto[1]);
		double uPatio = Math.max(-limiteDoPatio, Math.min(limiteDoPatio, uDaRodovia));
		int ladoDoHangar = (uDaRodovia >= uPatio ? -1 : 1) * (arranjo.ladoDaRodovia() ? -1 : 1);
		Sitio comLote = montar(c, cx, cz, angulo, lado, comprimento, meia, uPatio, largura, fundo, hangar, ladoDoHangar, arranjo, List.of(), 0,
				folga, recusados, 0, s);
		List<double[]> trilhas = new ArrayList<>();
		for (double[] porta : portas(comLote)) {
			trilhas.addAll(this.trilhas(comLote, porta, ob));
		}
		return montar(c, cx, cz, angulo, lado, comprimento, meia, uPatio, largura, fundo, hangar, ladoDoHangar, arranjo, trilhas, 0, folga,
				recusados, 0, s);
	}

	/**
	 * O SÍTIO montado: a conta do lote do hangarzinho ('hangar': {a frente, o fundo} do lote), pelo ARRANJO: no pátio, no canto do fundo
	 * do lado 'ladoDoHangar' (em u), a RECUO_DO_LADO da lateral e a RECUO_DO_FUNDO do fundo (sorteados; a frente do lote a FRENTE_DO_HANGAR
	 * da faixa, no mínimo), a porta para a pista (a direção cardeal mais perto de −v); do outro lado da pista, a caixa dele a 1 da beira da
	 * faixa (com o arredondamento do lote, a margem dele ainda encosta nela: o núcleo segue inteiro até a pista), no u sorteado a até a
	 * largura do pátio / 2 + ALEM_DO_PATIO do meio do pátio, a porta para a pista (+v). Público: os testes montam sítios sintéticos por
	 * aqui (o Arranjo.CANTO dá o arranjo de antes).
	 */
	public static Sitio montar(Povoado c, double cx, double cz, double angulo, int lado, int comprimento, int meia, double uPatio, int largura,
			int fundo, int[] hangar, int ladoDoHangar, Arranjo arranjo, List<double[]> trilhas, int altura, int folga, int recusados, int medidas,
			long s) {
		Sitio semLote = new Sitio(c, cx, cz, angulo, lado, comprimento, meia, uPatio, largura, fundo, new int[] {0, 0, 0, 0}, 0, ladoDoHangar,
				arranjo, List.of(), 0, folga, recusados, 0, s);
		boolean outro = arranjo.outroLado();
		double[] paraAPista = semLote.direcao(0, outro ? 1 : -1);
		int frente = Math.abs(paraAPista[0]) >= Math.abs(paraAPista[1]) ? (paraAPista[0] > 0 ? 2 : 3) : (paraAPista[1] > 0 ? 1 : 0);
		boolean deFrenteEmX = frente == 0 || frente == 1;
		int sx = deFrenteEmX ? hangar[0] : hangar[1];
		int sz = deFrenteEmX ? hangar[1] : hangar[0];
		double[] eu = semLote.direcao(1, 0);
		double[] ev = semLote.direcao(0, 1);
		double extU = sx / 2.0 * Math.abs(eu[0]) + sz / 2.0 * Math.abs(eu[1]);
		double extV = sx / 2.0 * Math.abs(ev[0]) + sz / 2.0 * Math.abs(ev[1]);
		double[] p = semLote.patio();
		double uH;
		double vH;
		if (outro) {
			double limite = comprimento / 2.0 - 10 - extU;
			uH = Math.max(-limite, Math.min(limite, uPatio + (2 * arranjo.ao() - 1) * (largura / 2.0 + ALEM_DO_PATIO)));
			vH = -(semLote.meiaDaFaixa() + 1 + extV);
		} else {
			double doLado = RECUO_DO_LADO[0] + (RECUO_DO_LADO[1] - RECUO_DO_LADO[0]) * arranjo.doLado();
			double maisFundo = Math.max(RECUO_DO_FUNDO, fundo - 2 * extV - FRENTE_DO_HANGAR);
			double doFundo = RECUO_DO_FUNDO + (maisFundo - RECUO_DO_FUNDO) * arranjo.doFundo();
			uH = uPatio + ladoDoHangar * (largura / 2.0 - doLado - extU);
			vH = p[3] - doFundo - extV;
		}
		double[] meioDoLote = semLote.noMundo(uH, vH);
		int lx0 = (int) Math.round(meioDoLote[0] - sx / 2.0);
		int lz0 = (int) Math.round(meioDoLote[1] - sz / 2.0);
		int[] lote = {lx0, lz0, lx0 + sx - 1, lz0 + sz - 1};
		return new Sitio(c, cx, cz, angulo, lado, comprimento, meia, uPatio, largura, fundo, lote, frente, ladoDoHangar, arranjo, trilhas, altura,
				folga, recusados, medidas, s);
	}

	/** A porta do canto (a de antes, e a reserva de toda pista): no canto do fundo do pátio do outro lado do hangar, a FOLGA_DA_PORTA da beira. */
	public static double[] porta(Sitio s) {
		return s.noMundo(s.uPatio() - s.ladoDoHangar() * (s.larguraDoPatio() / 2.0 - FOLGA_DA_PORTA), s.patio()[3]);
	}

	/**
	 * As PORTAS da trilha, na ordem de preferência: a sorteada pelo arranjo (na LATERAL do pátio do outro lado do hangar, num v de
	 * PORTA_NA_LATERAL; ou num ponto do FUNDO, de FOLGA_DA_PORTA do canto até FOLGA_DA_PORTA do hangar, medido pelos cantos do lote) e,
	 * se for outra, a do canto (porta): quando a trilha da sorteada não serve (atravessaria o pátio até a rodovia), a do canto ainda serve.
	 */
	public static List<double[]> portas(Sitio s) {
		Arranjo a = s.arranjo();
		double[] p = s.patio();
		int e = -s.ladoDoHangar();
		double largura = s.larguraDoPatio();
		List<double[]> saida = new ArrayList<>();
		if (a.portaNaLateral()) {
			double v0 = p[2] + PORTA_NA_LATERAL[0];
			double v1 = p[3] - PORTA_NA_LATERAL[1];
			saida.add(s.noMundo(s.uPatio() + e * largura / 2.0, v0 + (v1 - v0) * a.ondeDaPorta()));
		} else {
			// o fundo livre, medido do canto do lado da porta: até o hangar (o canto do lote mais perto daquele canto) menos a folga
			double livre = largura - FOLGA_DA_PORTA;
			if (!a.outroLado()) {
				double[] l = s.loteLocal();
				double perto = e > 0 ? s.uPatio() + largura / 2.0 - l[1] : l[0] - (s.uPatio() - largura / 2.0);
				livre = Math.min(livre, perto - FOLGA_DA_PORTA);
			}
			double d = FOLGA_DA_PORTA + Math.max(0, livre - FOLGA_DA_PORTA) * a.ondeDaPorta();
			saida.add(s.noMundo(s.uPatio() + e * (largura / 2.0 - d), p[3]));
		}
		double[] canto = porta(s);
		if (Math.hypot(canto[0] - saida.get(0)[0], canto[1] - saida.get(0)[1]) > 1) {
			saida.add(canto);
		}
		return saida;
	}

	/**
	 * O ponto de rodovia da rede mais perto de (px, pz) (pela distância à faixa, com 'daFaixa'; senão, ao ponto), a até 'raio', fora do
	 * círculo das cidades (raio + 40: a rodovia de pé): {x, z, o índice do trecho, o índice do ponto}; null se nenhum.
	 */
	private double[] rodoviaMaisPerto(Sitio s, double px, double pz, double raio, Obstaculos ob, boolean daFaixa) {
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
				if (Math.abs(x - px) > raio || Math.abs(z - pz) > raio) {
					continue;
				}
				double d = daFaixa ? fora(s.u(x, z), s.v(x, z), -s.meioDaFaixa(), s.meioDaFaixa(), -s.meiaDaFaixa(), s.meiaDaFaixa())
						: Math.hypot(x - px, z - pz);
				if (d >= melhor || d > raio || this.dentroDeCidade(x, z, s.cidade(), ob, 40)) {
					continue;
				}
				melhor = d;
				achado = new double[] {x, z, i, j};
			}
		}
		return achado;
	}

	/** O ponto (x, z) fica a menos de raio + 'folga' do centro da cidade 'c' ou de outra cidade? */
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
	 * As TRILHAS candidatas da porta (no pátio) até a beira da rodovia mais perto dela (a junção a Via.RODOVIA.borda do eixo, do lado da
	 * porta): a estação mais perto e as vizinhas (DESVIOS_DA_JUNCAO), cada uma uma reta que passa nas regras (trilhaServe).
	 */
	private List<double[]> trilhas(Sitio s, double[] porta, Obstaculos ob) {
		List<double[]> saida = new ArrayList<>();
		double[] perto = this.rodoviaMaisPerto(s, porta[0], porta[1], TRILHA_MAXIMA, ob, false);
		if (perto == null) {
			return saida;
		}
		Trecho t = ob.rodovias().get((int) perto[2]);
		int j = (int) perto[3];
		Povoados.Posicao pos = Povoados.posicao(t, porta[0], porta[1], j - 4, j + 4);
		if (pos == null) {
			return saida;
		}
		for (double d : DESVIOS_DA_JUNCAO) {
			double e = pos.estacao() + d;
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
			if (this.trilhaServe(s, porta, juncao, t, ob)) {
				saida.add(new double[] {porta[0], porta[1], juncao[0], juncao[1]});
			}
		}
		return saida;
	}

	/**
	 * A reta da porta até a junção serve de trilha? No máximo TRILHA_MAXIMA; depois dos 2 primeiros blocos, fora do núcleo; longe das
	 * outras rodovias, dos trilhos e das reservas, do círculo das cidades (também a própria) e das ruínas, fora do alcance dos aeroportos e
	 * do acesso deles, e fora do proibido (os vulcões).
	 */
	private boolean trilhaServe(Sitio s, double[] a, double[] b, Trecho daJuncao, Obstaculos ob) {
		double comprimento = Math.hypot(b[0] - a[0], b[1] - a[1]);
		if (comprimento > TRILHA_MAXIMA || comprimento < 1) {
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
			if (this.povoados.proibido((int) Math.floor(x), (int) Math.floor(z)) || this.dentroDeCidade(x, z, s.cidade(), ob, TRILHA_LONGE_DO_POVOADO)) {
				return false;
			}
			for (Povoado r : ob.ruinas()) {
				if (r.distancia(x, z) < r.raio() + TRILHA_LONGE_DA_RUINA) {
					return false;
				}
			}
			for (Terminais.Reserva q : ob.reservas()) {
				if (q.distancia(x, z) < TRILHA_LONGE_DO_TRILHO) {
					return false;
				}
			}
			for (Aeroportos.Sitio ae : ob.aeroportos()) {
				if (Aeroportos.distancia(ae.alcance(), x, z) < 16) {
					return false;
				}
			}
		}
		double[] caixa = {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1])};
		for (int i = 0; i < ob.rodovias().size(); i++) {
			Trecho t = ob.rodovias().get(i);
			if (t != daJuncao && perto(ob.caixasDasRodovias().get(i), caixa, TRILHA_LONGE_DA_RODOVIA) && pertoDaReta(t, a, b, TRILHA_LONGE_DA_RODOVIA)) {
				return false;
			}
		}
		for (Trilho t : ob.trilhos()) {
			double folga = TRILHA_LONGE_DO_TRILHO + Math.max(t.meiaEsquerda(), t.meiaDireita());
			if (perto(Aeroportos.caixa(t.trecho()), caixa, folga) && pertoDaReta(t.trecho(), a, b, folga)) {
				return false;
			}
		}
		for (Trecho t : ob.acessos()) {
			if (perto(Aeroportos.caixa(t), caixa, LONGE_DO_ACESSO / 2) && pertoDaReta(t, a, b, LONGE_DO_ACESSO / 2)) {
				return false;
			}
		}
		// a própria rodovia da junção: a trilha não a cruza antes de chegar nela (só a ponta encosta na beira)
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

	/** As caixas {x0, z0, x1, z1} encostam com a folga? */
	private static boolean perto(double[] a, double[] b, double folga) {
		return a[0] - folga <= b[2] && a[2] + folga >= b[0] && a[1] - folga <= b[3] && a[3] + folga >= b[1];
	}

	/** Algum ponto do trecho fica a menos de 'folga' do segmento de a até b? */
	static boolean pertoDaReta(Trecho t, double[] a, double[] b, double folga) {
		double x0 = Math.min(a[0], b[0]) - folga;
		double x1 = Math.max(a[0], b[0]) + folga;
		double z0 = Math.min(a[1], b[1]) - folga;
		double z1 = Math.max(a[1], b[1]) + folga;
		for (int i = 0; i < t.xs().length; i++) {
			double x = t.xs()[i];
			double z = t.zs()[i];
			if (x < x0 - Povoados.PASSO || x > x1 + Povoados.PASSO || z < z0 - Povoados.PASSO || z > z1 + Povoados.PASSO) {
				continue;
			}
			if (Roteador.distanciaAoSegmento(x, z, a[0], a[1], b[0], b[1]) < folga) {
				return true;
			}
			// o meio do passo da curva (os pontos ficam a cada 4 blocos)
			if (i + 1 < t.xs().length && Roteador.distanciaAoSegmento((x + t.xs()[i + 1]) / 2, (z + t.zs()[i + 1]) / 2, a[0], a[1], b[0], b[1]) < folga) {
				return true;
			}
		}
		return false;
	}

	// ============================================================================================ os testes
	/** Por que o candidato não serve (o índice em MOTIVOS), ou −1 se serve (menos o chão, medido depois). */
	private int motivo(Sitio s, Obstaculos ob) {
		int[] cx = s.caixa();
		double[][] cantos = {{cx[0], cx[1]}, {cx[2] + 1, cx[1]}, {cx[0], cx[3] + 1}, {cx[2] + 1, cx[3] + 1}, {s.cx(), s.cz()}};
		for (double[] p : cantos) {
			if (this.povoados.proibido((int) Math.floor(p[0]), (int) Math.floor(p[1]))) {
				return M_VULCAO;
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
		// o Voronoi com margem: cada canto do núcleo (com a mistura) fica VORONOI mais perto da própria cidade que das outras
		for (double[] p : cantos) {
			for (Povoado o : ob.cidades()) {
				if (c.distancia(p[0], p[1]) + VORONOI > o.distancia(p[0], p[1])) {
					return M_VORONOI;
				}
			}
		}
		for (int i = 0; i < ob.rodovias().size(); i++) {
			if (!perto(ob.caixasDasRodovias().get(i), new double[] {cx[0], cx[1], cx[2] + 1, cx[3] + 1}, LONGE_DA_RODOVIA)) {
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
			if (!perto(Aeroportos.caixa(t.trecho()), new double[] {cx[0], cx[1], cx[2] + 1, cx[3] + 1}, folga)) {
				continue;
			}
			for (int j = 0; j < t.trecho().xs().length; j++) {
				if (s.distanciaAoNucleo(t.trecho().xs()[j], t.trecho().zs()[j]) < folga) {
					return M_TRILHO;
				}
			}
		}
		for (Terminais.Reserva q : ob.reservas()) {
			if (q.encosta(cx[0], cx[1], cx[2], cx[3], LONGE_DA_RESERVA)) {
				// a borda da reserva, bloco a bloco (a distância do núcleo a um retângulo é a de algum ponto da borda dele)
				for (int x = q.x0(); x <= q.x1() + 1; x++) {
					for (int z : new int[] {q.z0(), q.z1() + 1}) {
						if (s.distanciaAoNucleo(x, z) < LONGE_DA_RESERVA) {
							return M_TRILHO;
						}
					}
				}
				for (int z = q.z0(); z <= q.z1() + 1; z++) {
					for (int x : new int[] {q.x0(), q.x1() + 1}) {
						if (s.distanciaAoNucleo(x, z) < LONGE_DA_RESERVA) {
							return M_TRILHO;
						}
					}
				}
			}
		}
		for (Povoado r : ob.ruinas()) {
			if (s.distanciaAoNucleo(r.x() + 0.5, r.z() + 0.5) < r.raio() + LONGE_DA_RUINA) {
				return M_RUINA;
			}
		}
		for (Aeroportos.Sitio a : ob.aeroportos()) {
			int[] al = a.alcance();
			double dx = Math.max(0, Math.max(al[0] - (cx[2] + 1), cx[0] - (al[2] + 1)));
			double dz = Math.max(0, Math.max(al[1] - (cx[3] + 1), cx[1] - (al[3] + 1)));
			if (Math.hypot(dx, dz) < LONGE_DO_AEROPORTO) {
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
		if (s.trilhas().isEmpty()) {
			return M_TRILHA;
		}
		return -1;
	}

	/**
	 * O CHÃO: mede o chão cru na faixa (de GRADE_DO_CHAO em GRADE_DO_CHAO ao longo do eixo, no meio e nas duas beiras), no pátio e no
	 * lote; os 5 primeiros espalhados (as pontas, o meio, o pátio, o lote), para o morro recusar cedo. H é a mediana; se a maior e a menor
	 * medida diferem mais que DESNIVEL, Integer.MIN_VALUE.
	 */
	private int medirChao(Sitio s, int[] medidas) {
		List<double[]> pontos = new ArrayList<>();
		double mf = s.meioDaFaixa();
		double hf = s.meiaDaFaixa();
		double[] p = s.patio();
		pontos.add(s.noMundo(0, 0));
		pontos.add(s.noMundo(-mf, 0));
		pontos.add(s.noMundo(mf, 0));
		pontos.add(s.noMundo(s.uPatio(), (p[2] + p[3]) / 2));
		int[] l = s.lote();
		pontos.add(new double[] {(l[0] + l[2]) / 2.0 + 0.5, (l[1] + l[3]) / 2.0 + 0.5});
		int n = (int) Math.ceil(2 * mf / GRADE_DO_CHAO);
		for (int i = 0; i <= n; i++) {
			double u = -mf + 2 * mf * i / n;
			for (double v : new double[] {-hf, 0, hf}) {
				if (i == 0 && v == 0 || i == n && v == 0) {
					continue;
				}
				pontos.add(s.noMundo(u, v));
			}
		}
		pontos.add(s.noMundo(p[0], p[3]));
		pontos.add(s.noMundo(p[1], p[3]));
		int menor = Integer.MAX_VALUE;
		int maior = Integer.MIN_VALUE;
		List<Integer> alturas = new ArrayList<>();
		for (double[] q : pontos) {
			int y = this.chao.applyAsInt((int) Math.floor(q[0]), (int) Math.floor(q[1]));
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
