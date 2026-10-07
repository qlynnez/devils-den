package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia;
import com.devilsden.ruinas.estrada.TerraplenagemDoTerminal;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Patio;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais;
import com.devilsden.ruinas.povoado.Terminais.Lado;
import com.devilsden.ruinas.povoado.Terminais.Terminal;

/**
 * A PLANTA DO TERMINAL DE CARGA (M4A1b, nível 2: lê o nível 1, Terminais, o chão cru e o nó E da cidade; nunca as
 * linhas). Os pedidos do dono (06/10/2026): "Galpões junto às ferrovias, como destino final da mercadoria"; "a cada 10
 * galpões de estoque, 2 trens e 2 maquinários"; D4 (07/10/2026): o pátio dos galpões na borda da metrópole, perto do trem.
 * O resto é proposta do agente (patios.md §3 e §5; critica 1.6 e 2.7), com os números medidos no PlantaDoTerminalTest:
 *
 * - A FILA de cada lado de carga, de s = −18 (ou do recuo, sem a frente) até no máximo o fim da reta da via de carga,
 *   CONTÍNUA (o lote seguinte começa onde o anterior acaba): ARMAZEM (28 a 60 ao longo) e PATIO_DE_CARGA (8 a 20; em 25%, o
 *   grande, de 24 a 36), o primeiro
 *   sorteado (55% o armazém), às vezes dois armazéns seguidos (25%), nunca dois pátios. A fila para na cota (o porte da
 *   metrópole, Terminais.cota; os lados na ordem do nível 1), no fim da reta, ou no PRIMEIRO lote cujo chão cru passa de
 *   DESNIVEL_MAXIMO do chão do terminal (H − 1) em alguma das medidas que o cercam: ali acaba a rua de carga também. O
 *   último lote nunca é um pátio de carga curto; depois da cota, 50% mais um pátio (a fila nem sempre acaba num armazém).
 *   O porquê de cada fila parar fica em fim(i) (Fim).
 * - A TERRAPLENAGEM (07/10/2026: no jogo, a regra antiga, o chão cru a ±4 do piso, deixava 12 de 19 terminais sem galpão): o
 *   NÚCLEO (os lotes, a rua de carga, a testa, a rua J→K, até a via de carga) fica num nível só, nivel() = H − 1 (o topo do
 *   chão no topo do lastro, debaixo do piso dos lotes e no nível do asfalto das ruas), e fora dele o talude volta ao chão
 *   cru (estrada/TerraplenagemDoTerminal, a conta; estrada/ChaoDoTerminal, o mundo). Aqui só a geometria: nucleo(),
 *   distanciaAoNucleo e podeTalude (o pátio e o lado sem carga ficam com a obra do trilho). As medidas do chão cru são
 *   guardadas (medidasDoChao(): o custo da primeira visita).
 * - A FRENTE E O RECUO (a revisão de 07/10/2026: o núcleo aterrado encostado no que a terraplenagem não toca deixava paredões
 *   de até 27 blocos, medidos no chão de relevo). A frente (a testa, J e a rua J→K, que recebem a rua da cidade) só existe se:
 *   a rua da cidade chega (o nó E da planta da metrópole, a ponta da avenida da cruz, a até SUBIDA_DA_RUA_DA_CIDADE de H − 1,
 *   a conta do Rodovias.acessoDoTerminal); o pátio não está no PONTILHÃO nos para-choques (o chão cru a mais de FUNDO abaixo
 *   do nível: lá o trilho não aterra a berma nem faz a rampa; medidasDaFrente); a rua da cidade não sai da frente numa ponte
 *   (ruaDaCidadeEmPonte: a Estrada não faz a rampa no chão a mais de VAO_DA_PONTE + 1 abaixo do asfalto); e o chão logo fora do
 *   miolo da cidade fica a até DESNIVEL_DA_DIVISA por bloco do nível (frenteLongeDaCidade). Sem a frente, cada fila RECUA: começa
 *   no primeiro s (de 16 em 16 depois de TESTA_DE) com o cais fora do pontilhão de ANTES_DO_INICIO antes dele (recuo), com a rua
 *   de carga de K (6 antes do primeiro lote) a L, sem testa, sem J e sem a rua da cidade (o terminal atrás do barranco); se não
 *   há esse s na reta, a fila nem começa (Fim.PONTILHAO). Os lotes ao lado de um pontilhão da via de carga ficam: a fundação
 *   deles enche do chão ao piso (o muro de arrimo da Construcao).
 * - Os lotes têm o piso em H (o topo do lastro do pátio: o piso do armazém no H + 1, o cais em H + 1,5, a altura do piso do
 *   vagão), a frente para a rua de carga e o fundo no cais (a 2 colunas do eixo da via de carga: o vagão de meia largura até
 *   1,5 passa). O estado de 0,3 a 0,9 (10% quase inteiros); o armazém de concreto (70%) ou de tijolo.
 * - A TESTA (na frente dos para-choques): o ESTACIONAMENTO (60%) ou um PATIO_DE_CARGA, e em 40% o escritório (o SOBRADO de
 *   2 ou 3 andares) numa ponta.
 * - As RUAS (Via.RUA): J→K (na frente da testa, s = −24; só com a frente) e K→L (a rua de carga, até o fim da fila), com as alturas dos nós
 *   FIXADAS em H − 1 aqui, antes de qualquer rua sair desta planta (critica 3.2): o asfalto fica no topo do lastro. A rua da
 *   cidade até J (E→J) é do Rodovias.acessoDoTerminal (pede a planta da metrópole, pela altura de E).
 * - A PROPORÇÃO DO DONO, por lugar (patios.md §5.1): G = os ARMAZEM; trens = ⌊0,2·G + u⌋ e maquinários = ⌊0,2·G + u'⌋, com u
 *   e u' sorteados no terminal (o sal próprio). A esperança é exatamente 0,2 por galpão (⌊a + U⌋ = ⌊a⌋ + [U ≥ 1 − frac a]) e o
 *   número de um lugar nunca erra por 1 ou mais. A estação não tem galpão (D4): G = 0, nenhum trem nem maquinário.
 * - O PÓRTICO conta como um maquinário: só com maquinários ≥ 1, com CHANCE_PORTICO, o primeiro PATIO_DE_CARGA grande (24 ou
 *   mais) da fila vira PORTICO; os outros maquinários (maquinasSoltas) são do mod Carros. Depois de G: não muda G.
 * - Para os trens e as máquinas (mod Carros), conta pura: as DOCAS (o deque do cais e o pátio de manobra de cada armazém), as
 *   PILHAS de contêineres (só onde há: a reach stacker), os CORREDORES dos pátios de carga (onde a máquina anda) e as VIAS
 *   LIVRES do pátio (a reta de cada via, onde uma composição pode parar).
 */
public final class PlantaDoTerminal implements Planta {
	static final int ARMAZEM_DE = 28;
	static final int ARMAZEM_SORTEIO = 33;
	static final int PATIO_DE = 8;
	static final int PATIO_SORTEIO = 13;
	static final int GRANDE_DE = 24;
	static final int GRANDE_SORTEIO = 13;
	static final double CHANCE_GRANDE = 0.25;
	static final double PRIMEIRO_ARMAZEM = 0.55;
	static final double DOIS_ARMAZENS = 0.25;
	static final double FIM_COM_PATIO = 0.5;
	/** O pátio de carga mais curto que isto não fica no fim da fila (a sobra). */
	static final int CURTO = 12;
	/**
	 * O chão cru dos cantos e do meio do lote fica a até isto do bloco debaixo do piso (o critério do posto). É a regra da estação
	 * (PlantaDaEstacao) e era a do terminal até 07/10/2026 (Regra.CHAO_CRU, que só a medida usa).
	 */
	public static final int DESNIVEL = 4;
	/**
	 * A TERRAPLENAGEM aceita o lote se o chão cru, em cada medida que o cerca, fica a até isto do chão do terminal (H − 1): mais,
	 * e a fila acaba ali (o desnível de verdade, um morro ou um vale que a obra não cobre). Proposta do agente (07/10/2026),
	 * medida no PlantaDoTerminalTest com o chão de relevo calibrado pelo jogo: com 24, 9 de 145 terminais (6%) ficam sem galpão,
	 * todos no desnível; na calibração (3 mundos), 16 deixava 18%, 20 deixava 13% e 28, 4%.
	 */
	public static final int DESNIVEL_MAXIMO = 24;
	/**
	 * A reta do nível ao chão de uma divisa (TerraplenagemDoTerminal: onde as rampas de 45° do núcleo e da divisa não se encontram)
	 * sobe até isto por bloco: a frente que pediria mais, perto da cidade, não é feita (frenteLongeDaCidade). Proposta do agente.
	 */
	public static final int DESNIVEL_DA_DIVISA = 2;
	/** As medidas do chão logo fora do miolo da cidade, de tanto em tanto em t (frenteLongeDaCidade). */
	static final int PASSO_DA_DIVISA = 8;
	/** O chão cru a mais disto abaixo do nível (H − 1) é o do pontilhão do pátio: o trilho não aterra a berma nem faz a rampa. */
	static final int FUNDO = PlanoDaFerrovia.ATERRO_MAXIMO + 1;
	/**
	 * Sem a frente, o cais fica fora do pontilhão até isto antes do primeiro lote: o começo do núcleo (TESTA_DE − NUCLEO_DE, K e a
	 * borda da rua de carga) e a faixa do teto perto do pátio fundo (TerraplenagemDoTerminal.tetoPertoDoPatio: até 2·ATERRO_MAXIMO
	 * + 2 além da berma).
	 */
	static final int ANTES_DO_INICIO = Terminais.TESTA_DE - (Terminais.RUA_DA_TESTA - 5 - Estrada.VAO_DA_PONTE) + 2 * PlanoDaFerrovia.ATERRO_MAXIMO + 2;
	/** As medidas do chão cru de cada lado: uma linha a cada PASSO_DA_MEDIDA de s, a partir da rua da testa (s = −24). */
	static final int PASSO_DA_MEDIDA = 16;
	/**
	 * O núcleo vai até isto além do eixo das ruas do terminal: a meia largura delas (4,5) e a faixa da rampa da Estrada em que ela
	 * não aterra o chão a mais de Estrada.VAO_DA_PONTE + 1 abaixo do asfalto (perto da ponte): no núcleo o chão fica no nível, e a
	 * rampa nunca acorda num pedaço e dorme no vizinho (a revisão de 07/10/2026: o degrau de até 5 na frente).
	 */
	static final int BORDA_DA_RUA = 5 + Estrada.VAO_DA_PONTE;
	/** O núcleo da terraplenagem começa em s = NUCLEO_DE (BORDA_DA_RUA antes do eixo da rua J→K). */
	public static final int NUCLEO_DE = Terminais.RUA_DA_TESTA - BORDA_DA_RUA;
	/** E vai até NUCLEO_ALEM depois do eixo da rua de carga e do fim dela (o L, 2 depois do último lote). */
	static final int NUCLEO_ALEM = BORDA_DA_RUA;
	/**
	 * A rua da cidade (E→J, Rodovias.acessoDoTerminal) só existe se a altura de E fica a até isto da de J (H − 1): 1 em 3 nos 24
	 * blocos de E (s = −PORTA) a J (s = RUA_DA_TESTA).
	 */
	public static final double SUBIDA_DA_RUA_DA_CIDADE = (Ferrovias.PORTA + Terminais.RUA_DA_TESTA) * Greide.INCLINACAO_MAXIMA;
	/** Na frente, o núcleo cobre de t = −MEIO_DA_FRENTE a +MEIO_DA_FRENTE pelo menos (a ponta da rua J→K em J). */
	static final int MEIO_DA_FRENTE = 5;
	static final double CHANCE_PORTICO = 0.6;
	/** A testa: o escritório (40%, de 12 a 16 ao longo de t), o estacionamento (60%) ou o pátio de carga. */
	static final double CHANCE_ESCRITORIO = 0.4;
	static final double CHANCE_ESTACIONAMENTO = 0.6;
	/** A proporção do dono: 2 trens e 2 maquinários a cada 10 galpões. */
	public static final double POR_GALPAO = 0.2;

	static final long SAL_LOTES = 0x10_7E5_0CA2_1160L;
	static final long SAL_PROPORCAO = 0x2A10_DE10_2E05_1170L;
	static final long C_PRIMEIRO = 1160;
	static final long C_SEGUINTE = 1161;
	static final long C_COMPRIMENTO = 1162;
	static final long C_GRANDE = 1163;
	static final long C_ESTILO = 1164;
	static final long C_ESTADO = 1165;
	static final long C_TESTA = 1166;
	static final long C_EXPLOSAO = 1167;
	static final long C_PORTICO = 1168;
	static final long C_FIM = 1169;
	static final long C_TRENS = 1170;
	static final long C_MAQUINAS = 1171;
	/** Os pares (sal, canal) do nível 2 do terminal (os canais 1160 a 1179). */
	public static final long[][] CANAIS = {{SAL_LOTES, C_PRIMEIRO}, {SAL_LOTES, C_SEGUINTE}, {SAL_LOTES, C_COMPRIMENTO}, {SAL_LOTES, C_GRANDE},
			{SAL_LOTES, C_ESTILO}, {SAL_LOTES, C_ESTADO}, {SAL_LOTES, C_TESTA}, {SAL_LOTES, C_EXPLOSAO}, {SAL_LOTES, C_PORTICO}, {SAL_LOTES, C_FIM},
			{SAL_PROPORCAO, C_TRENS}, {SAL_PROPORCAO, C_MAQUINAS}};

	/** Por que a fila de um lado parou. */
	public enum Fim {
		/** A cota cheia (o porte da metrópole). */
		COTA,
		/** O fim da reta da via de carga (sFim): o próximo lote não cabe. */
		RETA,
		/** O desnível de verdade: o chão cru do próximo lote passa de DESNIVEL_MAXIMO (ou de DESNIVEL, na regra antiga). */
		DESNIVEL,
		/** O lado nem começou: a cota já estava cheia pelos lados de antes. */
		NAO_ABERTO,
		/** O pontilhão do pátio: sem a frente, nenhum começo da fila na reta com o cais fora do pontilhão (recuo). */
		PONTILHAO
	}

	/** Como a planta decide se um lote cabe: a terraplenagem (o jogo) ou o chão cru a ±DESNIVEL (a regra antiga; só a medida). */
	enum Regra {
		TERRAPLENAGEM,
		CHAO_CRU
	}

	/**
	 * A DOCA de um armazém: o lado de carga, o deque do cais ({x0, z0, x1, z1} do mundo, o topo em 'topoDoDeque', H + 1,5) e o
	 * pátio de manobra na frente (o topo em H + 1, o chão do lote), e o rumo (0 norte, 1 leste, 2 sul, 3 oeste) do deque para o
	 * trilho. É onde a EMPILHADEIRA fica: no deque, ao longo dele, ou no pátio, de frente para uma porta.
	 */
	public record Doca(Predio armazem, int sigma, int[] deque, double topoDoDeque, int[] patio, double topoDoPatio, int rumoDoTrilho) {
	}

	/**
	 * Uma PILHA de contêineres (blocos: a Construcao escreve): o retângulo do mundo (6 ou 12 ao longo do eixo, 2 de largura),
	 * a base (o y do primeiro bloco, em cima do piso), se o eixo corre em x, o rumo da ponta da porta (0 norte, 1 leste, 2 sul,
	 * 3 oeste), a cor e a porta aberta de cada contêiner de baixo para cima (2 blocos de altura cada; a cor é o índice do
	 * Conteiner.Cor), se é o caído (no chão, atravessado num corredor) e o lote.
	 */
	public record Pilha(int x0, int z0, int x1, int z1, int base, boolean emX, int portas, int[] cores, boolean[] abertas, boolean caido, Predio lote) {
		/** A altura da pilha, em blocos. */
		public int altura() {
			return 2 * this.cores.length;
		}
	}

	/** Um CORREDOR de um pátio de carga (onde a máquina anda; a reach stacker, junto das pilhas): {x0, z0, x1, z1} e o topo do chão. */
	public record Corredor(int x0, int z0, int x1, int z1, double topo, Predio lote) {
	}

	/** A reta livre de uma via do pátio (a principal, as laterais, as de carga), em estações do trilho: onde uma composição pode parar. */
	public record ViaLivre(Trilho trilho, double s0, double s1) {
	}

	private final Terminal terminal;
	private final List<Predio> predios = new ArrayList<>();
	private final List<Trecho> ruas = new ArrayList<>();
	private final List<Explosao> explosoes = new ArrayList<>();
	private final List<Doca> docas = new ArrayList<>();
	private final List<Pilha> pilhas = new ArrayList<>();
	private final List<Corredor> corredores = new ArrayList<>();
	private final List<ViaLivre> vias = new ArrayList<>();
	/** Os lotes da fila de cada lado de carga, na ordem (o índice é o da lista de lados do terminal). */
	private final List<List<Predio>> filas = new ArrayList<>();
	/** Por que cada fila parou (o índice é o da lista de lados). */
	private final List<Fim> fins = new ArrayList<>();
	/** O núcleo da terraplenagem: retângulos do mundo {x0, z0, x1, z1} (o terminal é cardinal: o retângulo de (s, t) é do mundo). */
	private final List<int[]> nucleo = new ArrayList<>();
	/** As medidas do chão cru, guardadas pela coluna (a planta é feita numa thread só). */
	private final Map<Long, Integer> chaoCru = new HashMap<>();
	private final Regra regra;
	/** O s do primeiro lote de cada lado (TESTA_DE com a frente; mais longe sem ela: recuo). */
	private final List<Integer> inicios = new ArrayList<>();
	/** O terminal tem a frente (a testa, a rua J→K e o nó J, onde chega a rua da cidade)? */
	private boolean frente = true;
	private Povoado noJ;
	private int galpoes;
	private int trens;
	private int maquinas;
	private Predio portico;

	private PlantaDoTerminal(Terminal terminal, Regra regra) {
		this.terminal = terminal;
		this.regra = regra;
	}

	public Terminal terminal() {
		return this.terminal;
	}

	@Override
	public List<Predio> predios() {
		return Collections.unmodifiableList(this.predios);
	}

	@Override
	public List<Explosao> explosoes() {
		return Collections.unmodifiableList(this.explosoes);
	}

	/** As ruas do terminal (J→K e K→L), com os nós já fixados em H − 1. */
	public List<Trecho> ruas() {
		return Collections.unmodifiableList(this.ruas);
	}

	/** O nó J (no eixo do pátio, na frente da testa), onde chega a rua da cidade (E→J); null sem fila. */
	public Povoado noJ() {
		return this.noJ;
	}

	/** Os lotes da fila do lado de índice i (na ordem dos lados do terminal), do início (inicio(i)) para fora. */
	public List<Predio> fila(int i) {
		return Collections.unmodifiableList(this.filas.get(i));
	}

	/**
	 * O s do primeiro lote do lado de índice i: TESTA_DE (−18) com a frente; sem ela, onde o cais sai do pontilhão (recuo), ou
	 * Integer.MIN_VALUE se em nenhum lugar.
	 */
	public int inicio(int i) {
		return this.inicios.get(i);
	}

	/**
	 * O terminal tem a FRENTE (a testa, a rua J→K, o nó J e o núcleo na frente dos para-choques)? Só com a rua da cidade, fora
	 * do pontilhão do pátio, com a rua da cidade fora da ponte e perto do chão da cidade; sem ela, as filas recuam (recuo).
	 */
	public boolean frente() {
		return this.frente;
	}

	/** G: os galpões de estoque (os ARMAZEM) do terminal. */
	public int galpoes() {
		return this.galpoes;
	}

	/** Quantos trens a metrópole tem (⌊0,2·G + u⌋, a proporção do dono por lugar). */
	public int trens() {
		return this.trens;
	}

	/** Quantos maquinários a metrópole tem (⌊0,2·G + u'⌋), o pórtico contado. */
	public int maquinas() {
		return this.maquinas;
	}

	/** O pórtico (um PORTICO da fila), ou null: conta como um dos maquinários. */
	public Predio portico() {
		return this.portico;
	}

	/** Os maquinários que o mod Carros põe (os do terminal menos o pórtico). */
	public int maquinasSoltas() {
		return this.maquinas - (this.portico != null ? 1 : 0);
	}

	public List<Doca> docas() {
		return Collections.unmodifiableList(this.docas);
	}

	public List<Pilha> pilhas() {
		return Collections.unmodifiableList(this.pilhas);
	}

	public List<Corredor> corredores() {
		return Collections.unmodifiableList(this.corredores);
	}

	public List<ViaLivre> vias() {
		return Collections.unmodifiableList(this.vias);
	}

	/** A altura do piso dos lotes (H, o topo do lastro do pátio). */
	public int piso() {
		return this.terminal.altura();
	}

	/** Por que a fila do lado de índice i parou. */
	public Fim fim(int i) {
		return this.fins.get(i);
	}

	/** O nível da terraplenagem: o y do bloco do topo do chão no núcleo (H − 1: debaixo do piso dos lotes, no nível das ruas). */
	public int nivel() {
		return this.terminal.altura() - 1;
	}

	/** O núcleo da terraplenagem: retângulos do mundo {x0, z0, x1, z1}, inclusivos (vazio se nenhuma fila tem lote). */
	public List<int[]> nucleo() {
		List<int[]> saida = new ArrayList<>();
		this.nucleo.forEach(r -> saida.add(r.clone()));
		return saida;
	}

	/** Quantas vezes a planta mediu o chão cru (o custo da primeira visita; cada medida, ~2 ms no jogo). */
	public int medidasDoChao() {
		return this.chaoCru.size();
	}

	/** A distância (blocos) da coluna (x, z) ao núcleo da terraplenagem: 0 dentro dele; infinita sem núcleo. */
	public double distanciaAoNucleo(int x, int z) {
		double menor = Double.POSITIVE_INFINITY;
		for (int[] r : this.nucleo) {
			int dx = Math.max(0, Math.max(r[0] - x, x - r[2]));
			int dz = Math.max(0, Math.max(r[1] - z, z - r[3]));
			menor = Math.min(menor, Math.hypot(dx, dz));
		}
		return menor;
	}

	/**
	 * A coluna (x, z) pode receber o talude da terraplenagem? Na frente dos para-choques (s < 0), sim; do lado do pátio (s ≥ 0),
	 * só num lado de carga com fila, do cais para fora: o corpo do pátio e o lado sem carga ficam com a obra do trilho.
	 */
	public boolean podeTalude(int x, int z) {
		int[] st = this.terminal.local(x, z);
		if (st[0] < 0) {
			return true;
		}
		for (int i = 0; i < this.filas.size(); i++) {
			Lado l = this.terminal.lados().get(i);
			if (!this.filas.get(i).isEmpty() && l.sigma() * st[1] >= l.tCais()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A planta do terminal (o do pátio final: Ferrovias.terminal), com a terraplenagem. 'noE' é o nó E da planta da metrópole (a
	 * ponta da avenida da cruz no rumo do pátio: PlantaDaMetropole.esquina em Terminal.pontaDaCruz), ou null: a altura dele decide
	 * se a rua da cidade (E→J) chega (a mesma conta do Rodovias.acessoDoTerminal), como a estação lê o nó E da vila.
	 */
	public static PlantaDoTerminal de(Terminal t, Povoados pv, Greide g, Povoado noE) {
		return de(t, pv, g, noE, Regra.TERRAPLENAGEM);
	}

	/** A planta com a regra dada (a CHAO_CRU é a de antes de 07/10/2026: só o PlantaDoTerminalTest a pede, para comparar). */
	static PlantaDoTerminal de(Terminal t, Povoados pv, Greide g, Povoado noE, Regra regra) {
		PlantaDoTerminal planta = new PlantaDoTerminal(t, regra);
		long sl = Povoados.mistura(t.semente() ^ SAL_LOTES);
		int h = t.altura();
		// 1. as filas, lado a lado, até a cota. A FRENTE (a testa e a rua J→K, que recebem a rua da cidade) só existe com a rua da
		// cidade (a subida de E a J cabe), fora do pontilhão do pátio e perto do chão da cidade; sem ela, cada fila recua até o cais
		// sair do pontilhão (recuo), e não há testa, nem J, nem rua J→K (o terminal atrás do barranco)
		boolean comRuaDaCidade = noE != null && Math.abs(g.alturaDoNo(noE) - (h - 1)) <= SUBIDA_DA_RUA_DA_CIDADE;
		planta.frente = regra != Regra.TERRAPLENAGEM
				|| comRuaDaCidade && !planta.frenteNoPontilhao(t, g) && !planta.frenteLongeDaCidade(t, g) && !planta.ruaDaCidadeEmPonte(t, g);
		for (int i = 0; i < t.lados().size(); i++) {
			Lado l = t.lados().get(i);
			List<Predio> fila = new ArrayList<>();
			int inicio = planta.frente ? Terminais.TESTA_DE : planta.galpoes < t.cota() ? planta.recuo(t, l, g) : Integer.MIN_VALUE;
			planta.inicios.add(inicio);
			if (planta.galpoes >= t.cota()) {
				planta.fins.add(Fim.NAO_ABERTO);
			} else if (inicio == Integer.MIN_VALUE) {
				planta.fins.add(Fim.PONTILHAO);
			} else {
				planta.galpoes += planta.encher(t, l, i, fila, t.cota() - planta.galpoes, pv, g, sl, inicio);
			}
			planta.filas.add(fila);
		}
		// 2. as ruas e a testa (só se alguma fila tem lote), e o núcleo da terraplenagem
		boolean temFila = false;
		for (List<Predio> f : planta.filas) {
			temFila |= !f.isEmpty();
		}
		if (temFila) {
			planta.ruasETesta(t, pv, g, sl);
			planta.nucleo(t);
		}
		// 3. a proporção do dono (por lugar) e o pórtico (depois de G: o pátio que vira pórtico não muda G)
		long sp = Povoados.mistura(t.semente() ^ SAL_PROPORCAO);
		planta.trens = quantos(planta.galpoes, pv.dado(sp, 0, C_TRENS));
		planta.maquinas = quantos(planta.galpoes, pv.dado(sp, 0, C_MAQUINAS));
		if (planta.maquinas >= 1 && pv.dado(sl, 0, C_PORTICO) < CHANCE_PORTICO) {
			for (int i = 0; i < planta.predios.size() && planta.portico == null; i++) {
				Predio p = planta.predios.get(i);
				if (p.tipo() == Tipo.PATIO_DE_CARGA && planta.naFila(p) && comprimento(t, p) >= GRANDE_DE) {
					Predio novo = new Predio(Tipo.PORTICO, p.x0(), p.z0(), p.x1(), p.z1(), 0, p.piso(), p.estilo(), p.frente(), p.estado(), p.semente());
					planta.trocar(p, novo);
					planta.portico = novo;
				}
			}
		}
		// 4. as explosões (0 a 2, nos lotes), e o que os trens e as máquinas leem
		int quantas = (int) (pv.dado(sl, 0, C_EXPLOSAO) * 3);
		for (int e = 0; e < quantas && !planta.predios.isEmpty(); e++) {
			Predio p = planta.predios.get((int) (pv.dado(sl, 1 + e, C_EXPLOSAO) * planta.predios.size()));
			planta.explosoes.add(new Explosao((p.x0() + p.x1()) / 2.0 + 0.5, h + 2 + pv.dado(sl, 10 + e, C_EXPLOSAO) * 6, (p.z0() + p.z1()) / 2.0 + 0.5,
					6 + pv.dado(sl, 20 + e, C_EXPLOSAO) * 6));
		}
		planta.publicar();
		return planta;
	}

	/** A regra do dono, por lugar: ⌊0,2·G + u⌋, com u uniforme em [0, 1). A esperança é 0,2·G; o erro num lugar, menor que 1. */
	public static int quantos(int galpoes, double u) {
		return (int) Math.floor(POR_GALPAO * galpoes + u);
	}

	/** Enche a fila do lado l (índice i) até 'falta' armazéns; devolve quantos pôs. Contínua: cada lote começa onde o anterior acaba. */
	private int encher(Terminal t, Lado l, int i, List<Predio> fila, int falta, Povoados pv, Greide g, long sl, int inicio) {
		int h = t.altura();
		int s = inicio;
		int feitos = 0;
		boolean armazem = pv.dado(sl, l.sigma(), C_PRIMEIRO) < PRIMEIRO_ARMAZEM;
		boolean depoisDaCota = false;
		Fim fim = Fim.RETA;
		for (int k = 0; k < 64; k++) {
			long sk = Povoados.mistura(sl ^ (l.sigma() * 7919L + k * 104729L));
			int comprimento = armazem ? ARMAZEM_DE + (int) (pv.dado(sk, 0, C_COMPRIMENTO) * ARMAZEM_SORTEIO)
					: pv.dado(sk, 0, C_GRANDE) < CHANCE_GRANDE ? GRANDE_DE + (int) (pv.dado(sk, 1, C_COMPRIMENTO) * GRANDE_SORTEIO)
					: PATIO_DE + (int) (pv.dado(sk, 2, C_COMPRIMENTO) * PATIO_SORTEIO);
			int s1 = s + comprimento - 1;
			if (s1 > l.sFim()) {
				// o armazém que não cabe inteiro encolhe até o mínimo; senão, a fila acaba
				if (armazem && l.sFim() - s + 1 >= ARMAZEM_DE) {
					s1 = l.sFim();
				} else {
					fim = Fim.RETA;
					break;
				}
			}
			int[] r = t.retangulo(s, s1, l.t(l.tCais()), l.t(l.tCais() + l.fundura() - 1));
			if (!this.cabe(t, l, s, s1, r, g)) {
				fim = Fim.DESNIVEL;
				break;
			}
			double estado = pv.dado(sk, 0, C_ESTADO) < 0.1 ? 0.9 + 0.07 * pv.dado(sk, 1, C_ESTADO) : 0.3 + 0.6 * pv.dado(sk, 2, C_ESTADO);
			Estilo estilo = armazem && pv.dado(sk, 0, C_ESTILO) < 0.3 ? Estilo.TIJOLO : Estilo.CONCRETO;
			Predio p = new Predio(armazem ? Tipo.ARMAZEM : Tipo.PATIO_DE_CARGA, r[0], r[1], r[2], r[3], armazem ? 1 : 0, h, estilo,
					frente(t.rumoDoLado(l.sigma())), estado, sk);
			fila.add(p);
			this.predios.add(p);
			feitos += armazem ? 1 : 0;
			s = s1 + 1;
			if (depoisDaCota || feitos >= falta && !armazem) {
				break;
			}
			if (feitos >= falta) {
				// a cota cheia: às vezes mais um pátio de carga (a fila nem sempre acaba num armazém)
				if (pv.dado(sk, 0, C_FIM) >= FIM_COM_PATIO) {
					break;
				}
				depoisDaCota = true;
				armazem = false;
				continue;
			}
			armazem = !armazem || pv.dado(sk, 0, C_SEGUINTE) < DOIS_ARMAZENS;
		}
		// a cota cheia vale mesmo que o pátio de depois dela não caiba
		this.fins.add(feitos >= falta ? Fim.COTA : fim);
		// o último lote nunca é um pátio de carga curto (a sobra de fila)
		while (!fila.isEmpty()) {
			Predio ultimo = fila.get(fila.size() - 1);
			if (ultimo.tipo() != Tipo.PATIO_DE_CARGA || comprimento(t, ultimo) >= CURTO) {
				break;
			}
			fila.remove(fila.size() - 1);
			this.predios.remove(ultimo);
		}
		return feitos;
	}

	/**
	 * A frente do terminal fica no pontilhão do pátio? O chão cru (medidasDaFrente) a mais de FUNDO abaixo do nível: nos
	 * para-choques (s = −1, nas duas vias de fora e no eixo) e, do lado sem via de carga, nas pontas da frente, perto do talude
	 * do trilho de fora (onde o talude do terminal, perto do pátio fundo, ficaria fundo, encostado no núcleo).
	 */
	private boolean frenteNoPontilhao(Terminal t, Greide g) {
		int nivel = t.altura() - 1;
		for (int[] st : medidasDaFrente(t)) {
			int[] b = t.bloco(st[0], st[1]);
			if (nivel - this.chao(g, b[0], b[1]) > FUNDO) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Os pontos (s, t) das medidas da frente (frenteNoPontilhao): na frente dos para-choques (s = −1 e −3), de 4 em 4 de um lado
	 * do pátio ao outro (as pontas das vias: o pátio tem uma via a cada 4); e, do lado sem via de carga, as pontas da frente,
	 * na faixa do talude do trilho de fora (até ATERRO_MAXIMO além da berma, a faixa em que a rampa dele acorda).
	 */
	static List<int[]> medidasDaFrente(Terminal t) {
		List<int[]> saida = new ArrayList<>();
		for (int tt = t.testaDe() + 3; tt <= t.testaAte() - 3; tt += 4) {
			saida.add(new int[] {-1, tt});
			saida.add(new int[] {-3, tt});
		}
		for (int sigma : new int[] {1, -1}) {
			boolean comLado = false;
			for (Lado l : t.lados()) {
				comLado |= l.sigma() == sigma;
			}
			if (!comLado) {
				int borda = sigma > 0 ? t.testaAte() : t.testaDe();
				for (int[] st : new int[][] {{-2, 2}, {-2, 7}, {-2, 12}, {-8, 4}, {-8, 10}, {-14, 6}}) {
					saida.add(new int[] {st[0], borda + sigma * st[1]});
				}
			}
		}
		return saida;
	}

	/**
	 * O cais do lado l cai no pontilhão em algum lugar de s0 a s1? As linhas da grade de PASSO_DA_MEDIDA (as mesmas do cabe) nesse
	 * trecho, no cais: o chão cru a mais de FUNDO abaixo do nível.
	 */
	private boolean fundoNoCais(Terminal t, Lado l, int s0, int s1, Greide g) {
		int nivel = t.altura() - 1;
		int k0 = -Math.floorDiv(-(s0 - Terminais.RUA_DA_TESTA), PASSO_DA_MEDIDA);
		int k1 = Math.floorDiv(s1 - Terminais.RUA_DA_TESTA, PASSO_DA_MEDIDA);
		for (int k = k0; k <= k1; k++) {
			int[] b = t.bloco(Terminais.RUA_DA_TESTA + k * PASSO_DA_MEDIDA, l.t(l.tCais()));
			if (nivel - this.chao(g, b[0], b[1]) > FUNDO) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Sem a frente, onde a fila do lado l começa: o primeiro s, de PASSO_DA_MEDIDA em PASSO_DA_MEDIDA depois de TESTA_DE, com o
	 * cais fora do pontilhão de ANTES_DO_INICIO antes dele (o começo do núcleo, com a rua de carga, e a faixa do talude fundo
	 * perto do pátio) até a linha de depois dele, e onde ainda cabe um armazém na reta; Integer.MIN_VALUE se nenhum.
	 */
	private int recuo(Terminal t, Lado l, Greide g) {
		for (int s0 = Terminais.TESTA_DE + PASSO_DA_MEDIDA; s0 + ARMAZEM_DE - 1 <= l.sFim(); s0 += PASSO_DA_MEDIDA) {
			if (!this.fundoNoCais(t, l, s0 - ANTES_DO_INICIO, s0 + PASSO_DA_MEDIDA, g)) {
				return s0;
			}
		}
		return Integer.MIN_VALUE;
	}

	/**
	 * A rua da cidade sairia da frente numa ponte? O chão cru dela logo fora do núcleo (s de NUCLEO_DE − 3 a NUCLEO_DE − 7, no
	 * eixo e a 6 dele: a pista e a rampa) a mais de Estrada.VAO_DA_PONTE + 1 abaixo do nível: a Estrada faria ali a ponte (sem a
	 * rampa), e a frente aterrada ficaria encostada nela, com o degrau da rampa que dorme num lado e acorda no outro.
	 */
	private boolean ruaDaCidadeEmPonte(Terminal t, Greide g) {
		int nivel = t.altura() - 1;
		for (int s : new int[] {NUCLEO_DE - 3, NUCLEO_DE - 7}) {
			for (int tt : new int[] {-6, 0, 6}) {
				int[] b = t.bloco(s, tt);
				if (nivel - this.chao(g, b[0], b[1]) - 1 > Estrada.VAO_DA_PONTE) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * A frente ficaria longe demais do chão da cidade? Em toda a largura do núcleo com a frente (a frente e os lados de carga, de
	 * 8 em 8 em t), o chão cru logo fora do miolo da cidade (a 1 do círculo raio + LONGE_DO_POVOADO, na reta da borda da frente,
	 * s = NUCLEO_DE, ao centro) a mais de DESNIVEL_DA_DIVISA por bloco do nível, na distância dessa borda ao miolo: ali a reta do
	 * nível ao chão da divisa (TerraplenagemDoTerminal) ficaria mais íngreme que isso.
	 */
	private boolean frenteLongeDaCidade(Terminal t, Greide g) {
		int nivel = t.altura() - 1;
		double centro = -(t.metropole().raio() + Ferrovias.PORTA);
		double miolo = t.metropole().raio() + TerraplenagemDoTerminal.LONGE_DO_POVOADO;
		int t0 = Math.min(t.testaDe(), -MEIO_DA_FRENTE);
		int t1 = Math.max(t.testaAte(), MEIO_DA_FRENTE);
		for (Lado l : t.lados()) {
			t0 = Math.min(t0, l.t(l.tRua() + NUCLEO_ALEM));
			t1 = Math.max(t1, l.t(l.tRua() + NUCLEO_ALEM));
		}
		for (int k = t0; k < t1 + PASSO_DA_DIVISA; k += PASSO_DA_DIVISA) {
			int tt = Math.min(k, t1);
			double ds = NUCLEO_DE - centro;
			double distancia = Math.hypot(ds, tt);
			double fator = (miolo + 1) / distancia;
			int[] b = t.bloco((int) Math.round(centro + ds * fator), (int) Math.round(tt * fator));
			if (Math.abs(this.chao(g, b[0], b[1]) - nivel) > DESNIVEL_DA_DIVISA * (distancia - miolo)) {
				return true;
			}
		}
		return false;
	}

	/** O comprimento do lote ao longo da fila (em s). */
	static int comprimento(Terminal t, Predio p) {
		int[] a = t.local(p.x0(), p.z0());
		int[] b = t.local(p.x1(), p.z1());
		return Math.abs(b[0] - a[0]) + 1;
	}

	/**
	 * O lote [s0, s1] do lado l (o retângulo r no mundo) cabe? Na TERRAPLENAGEM, o chão cru fica a até DESNIVEL_MAXIMO do chão do
	 * terminal (H − 1) nas medidas que cercam o lote: as linhas de s da grade de PASSO_DA_MEDIDA (a partir da rua da testa) de
	 * antes do começo até depois do fim, cada uma em três t (o cais, o meio do lote e o eixo da rua de carga). A grade é a mesma
	 * para os lotes vizinhos (as medidas são guardadas: um lado de 300 blocos custa ~60). Na regra antiga (CHAO_CRU), os quatro
	 * cantos e o meio a até DESNIVEL (plano).
	 */
	private boolean cabe(Terminal t, Lado l, int s0, int s1, int[] r, Greide g) {
		int nivel = t.altura() - 1;
		if (this.regra == Regra.CHAO_CRU) {
			return this.ate(g, cincoPontos(r), nivel, DESNIVEL);
		}
		int k0 = Math.floorDiv(s0 - Terminais.RUA_DA_TESTA, PASSO_DA_MEDIDA);
		int k1 = -Math.floorDiv(-(s1 - Terminais.RUA_DA_TESTA), PASSO_DA_MEDIDA);
		int[] ts = {l.tCais(), l.tCais() + l.fundura() / 2, l.tRua()};
		for (int k = k0; k <= k1; k++) {
			int s = Terminais.RUA_DA_TESTA + k * PASSO_DA_MEDIDA;
			for (int tt : ts) {
				int[] b = t.bloco(s, l.t(tt));
				if (Math.abs(this.chao(g, b[0], b[1]) - nivel) > DESNIVEL_MAXIMO) {
					return false;
				}
			}
		}
		return true;
	}

	/** O lote da testa (o retângulo r) cabe: os quatro cantos e o meio a até o desnível da regra (DESNIVEL_MAXIMO ou DESNIVEL). */
	private boolean cabeNaTesta(int[] r, int piso, Greide g) {
		return this.ate(g, cincoPontos(r), piso - 1, this.regra == Regra.CHAO_CRU ? DESNIVEL : DESNIVEL_MAXIMO);
	}

	/** O meio e os quatro cantos do retângulo {x0, z0, x1, z1}. */
	private static int[][] cincoPontos(int[] r) {
		return new int[][] {{(r[0] + r[2]) / 2, (r[1] + r[3]) / 2}, {r[0], r[1]}, {r[2], r[1]}, {r[0], r[3]}, {r[2], r[3]}};
	}

	/** Todos os pontos com o chão cru a até 'desnivel' de 'nivel'? (as medidas guardadas) */
	private boolean ate(Greide g, int[][] pontos, int nivel, int desnivel) {
		for (int[] c : pontos) {
			if (Math.abs(this.chao(g, c[0], c[1]) - nivel) > desnivel) {
				return false;
			}
		}
		return true;
	}

	/** O chão cru em (x, z), medido uma vez por planta. */
	private int chao(Greide g, int x, int z) {
		long chave = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
		Integer guardado = this.chaoCru.get(chave);
		if (guardado != null) {
			return guardado;
		}
		int y = g.chaoEm(x, z);
		this.chaoCru.put(chave, y);
		return y;
	}

	/** O lote cabe no chão cru: os quatro cantos e o meio a até DESNIVEL do bloco debaixo do piso (a regra da estação). */
	static boolean plano(Greide g, int[] r, int piso) {
		for (int[] c : new int[][] {{(r[0] + r[2]) / 2, (r[1] + r[3]) / 2}, {r[0], r[1]}, {r[2], r[1]}, {r[0], r[3]}, {r[2], r[3]}}) {
			if (Math.abs(g.chaoEm(c[0], c[1]) - (piso - 1)) > DESNIVEL) {
				return false;
			}
		}
		return true;
	}

	/** A frente do lote pelo rumo (0 norte, 1 leste, 2 sul, 3 oeste). */
	static Frente frente(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Frente.LESTE;
			case 2 -> Frente.SUL;
			case 3 -> Frente.OESTE;
			default -> Frente.NORTE;
		};
	}

	/**
	 * As ruas J→K e K→L (os nós fixados em H − 1) e a testa. Sem a frente, só a rua de carga K→L de cada lado, com K a 6 antes do
	 * primeiro lote (como o K da frente, na rua da testa, fica 6 antes do TESTA_DE), sem J, sem testa e sem a rua da cidade.
	 */
	private void ruasETesta(Terminal t, Povoados pv, Greide g, long sl) {
		int h = t.altura();
		long sn = Povoados.mistura(t.semente() ^ 0x40_5DA_2E1AL);
		if (this.frente) {
			int[] j = t.bloco(Terminais.RUA_DA_TESTA, 0);
			this.noJ = new Povoado(Povoados.Tipo.CRUZAMENTO, j[0], j[1], 0, Povoados.mistura(sn ^ 1));
			g.fixarAltura(this.noJ, h - 1);
		}
		for (int i = 0; i < t.lados().size(); i++) {
			List<Predio> fila = this.filas.get(i);
			if (fila.isEmpty()) {
				continue;
			}
			Lado l = t.lados().get(i);
			int sFim = Terminais.TESTA_DE;
			for (Predio p : fila) {
				int[] a = t.local(p.x0(), p.z0());
				int[] b = t.local(p.x1(), p.z1());
				sFim = Math.max(sFim, Math.max(a[0], b[0]));
			}
			int[] k = t.bloco(this.inicios.get(i) - (Terminais.TESTA_DE - Terminais.RUA_DA_TESTA), l.t(l.tRua()));
			int[] fim = t.bloco(sFim + 2, l.t(l.tRua()));
			Povoado noK = new Povoado(Povoados.Tipo.CRUZAMENTO, k[0], k[1], 0, Povoados.mistura(sn ^ (10L + l.sigma())));
			Povoado noL = new Povoado(Povoados.Tipo.CRUZAMENTO, fim[0], fim[1], 0, Povoados.mistura(sn ^ (20L + l.sigma())));
			g.fixarAltura(noK, h - 1);
			g.fixarAltura(noL, h - 1);
			if (this.frente) {
				this.ruas.add(Povoados.rua(this.noJ, noK));
			}
			this.ruas.add(Povoados.rua(noK, noL));
		}
		if (!this.frente) {
			return;
		}
		// a testa: de testaDe a testaAte em t, de TESTA_DE a TESTA_ATE em s, de frente para a rua J→K
		Frente frente = frente(Terminal.cardeal(-t.ux(), -t.uz()));
		int ta = t.testaDe();
		int tb = t.testaAte();
		if (pv.dado(sl, 0, C_TESTA) < CHANCE_ESCRITORIO && tb - ta + 1 >= 12 + 12) {
			int largura = 12 + (int) (pv.dado(sl, 1, C_TESTA) * 5);
			boolean noComeco = pv.dado(sl, 2, C_TESTA) < 0.5;
			int e0 = noComeco ? ta : tb - largura + 1;
			int e1 = noComeco ? ta + largura - 1 : tb;
			int[] r = t.retangulo(Terminais.TESTA_DE, Terminais.TESTA_ATE, e0, e1);
			long se = Povoados.mistura(sl ^ 0x5C2170L);
			if (this.cabeNaTesta(r, h, g)) {
				this.predios.add(new Predio(Tipo.SOBRADO, r[0], r[1], r[2], r[3], 2 + (int) (pv.dado(se, 0, C_TESTA) * 2), h,
						pv.dado(se, 1, C_TESTA) < 0.5 ? Estilo.REBOCO : Estilo.TIJOLO, frente, 0.3 + 0.5 * pv.dado(se, 2, C_TESTA), se));
			}
			if (noComeco) {
				ta = e1 + 1;
			} else {
				tb = e0 - 1;
			}
		}
		if (tb - ta + 1 >= 12) {
			int[] r = t.retangulo(Terminais.TESTA_DE, Terminais.TESTA_ATE, ta, tb);
			long st = Povoados.mistura(sl ^ 0x7E57AL);
			if (this.cabeNaTesta(r, h, g)) {
				boolean estacionamento = pv.dado(st, 0, C_TESTA) < CHANCE_ESTACIONAMENTO;
				this.predios.add(new Predio(estacionamento ? Tipo.ESTACIONAMENTO : Tipo.PATIO_DE_CARGA, r[0], r[1], r[2], r[3], 0, h, Estilo.CONCRETO,
						frente, 0.3 + 0.6 * pv.dado(st, 1, C_TESTA), st));
			}
		}
	}

	/**
	 * O NÚCLEO da terraplenagem (depois das filas e das ruas): a frente (de s = NUCLEO_DE até antes dos para-choques, de um lado
	 * do pátio ao outro: a testa, a rua J→K e a ponta dela em J) e, em cada lado com fila, os lotes (do cais ao fim do lote; com a
	 * frente, desde NUCLEO_DE: a rua J→K passa na frente do primeiro lote) e a faixa da rua de carga (do fim do lote até
	 * NUCLEO_ALEM além do eixo dela, de NUCLEO_ALEM antes de K até NUCLEO_ALEM depois de L). Depois do último lote (e antes do
	 * primeiro, no recuo), o núcleo é só a faixa da rua: a faixa da via de carga ali fica com o talude (e o teto perto do pátio). As
	 * colunas do trilho (o cais e a seguinte são o ombro e a berma da via de carga) ficam com o trilho: quem as pula é a
	 * TerraplenagemDoTerminal.
	 */
	private void nucleo(Terminal t) {
		if (this.frente) {
			this.nucleo.add(t.retangulo(NUCLEO_DE, -1, Math.min(t.testaDe(), -MEIO_DA_FRENTE), Math.max(t.testaAte(), MEIO_DA_FRENTE)));
		}
		for (int i = 0; i < t.lados().size(); i++) {
			List<Predio> fila = this.filas.get(i);
			if (fila.isEmpty()) {
				continue;
			}
			Lado l = t.lados().get(i);
			int sFila = Terminais.TESTA_DE;
			for (Predio p : fila) {
				sFila = Math.max(sFila, Math.max(t.local(p.x0(), p.z0())[0], t.local(p.x1(), p.z1())[0]));
			}
			int inicio = this.inicios.get(i);
			int rua = l.tCais() + l.fundura();
			// os lotes (com a frente, desde a borda de fora da rua J→K: a rua passa na frente do primeiro lote) e a rua de carga, de
			// antes de K a depois de L
			this.nucleo.add(t.retangulo(this.frente ? NUCLEO_DE : inicio, sFila, l.t(l.tCais()), l.t(rua - 1)));
			this.nucleo.add(t.retangulo(inicio - (Terminais.TESTA_DE - NUCLEO_DE), sFila + 2 + NUCLEO_ALEM, l.t(rua), l.t(l.tRua() + NUCLEO_ALEM)));
		}
	}

	private boolean naFila(Predio p) {
		for (List<Predio> f : this.filas) {
			if (f.contains(p)) {
				return true;
			}
		}
		return false;
	}

	private void trocar(Predio velho, Predio novo) {
		this.predios.set(this.predios.indexOf(velho), novo);
		for (List<Predio> f : this.filas) {
			int i = f.indexOf(velho);
			if (i >= 0) {
				f.set(i, novo);
			}
		}
	}

	/**
	 * As PILHAS de contêineres de um lote, no mundo (só o PATIO_DE_CARGA e o PORTICO têm; nos outros, nenhuma): conta pura do
	 * lote (o tipo, o tamanho, a frente, o piso e a semente; o sorteio próprio de PrediosDaFerrovia.pilhas). Os corredores do
	 * lote, no mundo, vão para 'corredores' (se não for null). As pilhas são blocos que a Construcao escreve fora do Volume do
	 * desenho: quem põe algo no lote (as vagas dos carros, as máquinas) as lê daqui.
	 */
	public static List<Pilha> pilhasDoLote(Predio p, List<Corredor> corredores) {
		if (p.tipo() != Tipo.PATIO_DE_CARGA && p.tipo() != Tipo.PORTICO) {
			return List.of();
		}
		int[] wd = PrediosDaFerrovia.tamanho(p);
		int w = wd[0];
		int d = wd[1];
		int voltas = PrediosDaFerrovia.voltas(p);
		List<int[]> corr = new ArrayList<>();
		List<Pilha> saida = new ArrayList<>();
		for (PrediosDaFerrovia.PilhaNoDesenho pd : PrediosDaFerrovia.pilhas(p.tipo(), w, d, p.semente(), corr)) {
			int[] r = PrediosDaFerrovia.noMundo(p, w, d, new int[] {pd.x0(), pd.z0(), pd.x1(), pd.z1()});
			boolean emXNoDesenho = pd.x1() - pd.x0() > pd.z1() - pd.z0();
			boolean emX = emXNoDesenho != ((voltas & 1) == 1);
			saida.add(new Pilha(r[0], r[1], r[2], r[3], p.piso() + 1, emX, (pd.portas() + voltas) & 3, pd.cores().clone(), pd.abertas().clone(),
					pd.caido(), p));
		}
		if (corredores != null) {
			for (int[] c : corr) {
				int[] r = PrediosDaFerrovia.noMundo(p, w, d, c);
				corredores.add(new Corredor(r[0], r[1], r[2], r[3], p.piso() + 1, p));
			}
		}
		return saida;
	}

	/** O que os trens e as máquinas leem: as docas, as pilhas, os corredores e as vias livres do pátio. */
	private void publicar() {
		Terminal t = this.terminal;
		for (int i = 0; i < this.filas.size(); i++) {
			Lado l = t.lados().get(i);
			int rumoDoTrilho = Terminal.cardeal(-l.sigma() * t.uz(), l.sigma() * t.ux());
			for (Predio p : this.filas.get(i)) {
				int[] wd = PrediosDaFerrovia.tamanho(p);
				int w = wd[0];
				int d = wd[1];
				if (p.tipo() == Tipo.ARMAZEM) {
					PrediosDaFerrovia.PlanoDoArmazem pl = PrediosDaFerrovia.planoDoArmazem(w, d, p.semente(), p.estado());
					int[] deque = PrediosDaFerrovia.noMundo(p, w, d, new int[] {0, d - PrediosDaFerrovia.CAIS, w - 1, d - 1});
					int[] patio = PrediosDaFerrovia.noMundo(p, w, d, new int[] {1, 1, w - 2, Math.max(1, pl.patio() - 2)});
					this.docas.add(new Doca(p, l.sigma(), deque, p.piso() + 1.5, patio, p.piso() + 1, rumoDoTrilho));
				}
			}
		}
		for (Predio p : this.predios) {
			this.pilhas.addAll(pilhasDoLote(p, this.corredores));
		}
		// as vias livres do pátio: a reta de cada uma (a principal depois da primeira agulha), até 2 antes do para-choque
		Patio pt = t.patio();
		double comprimento = pt.principal().trecho().comprimento();
		this.vias.add(new ViaLivre(pt.principal(), Terminais.AGULHA_DA_PRINCIPAL, comprimento - 2));
		List<Trilho> outras = new ArrayList<>(pt.vias());
		outras.addAll(pt.cargas());
		for (Trilho v : outras) {
			double l = v.trecho().comprimento();
			this.vias.add(new ViaLivre(v, v.pernas().get(0).comprimento() + 1, l - 2));
		}
	}
}
