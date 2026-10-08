package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.JuntasDoPoste;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A ROTATÓRIA do centro da metrópole (07/10/2026). O pedido do dono: "Em toda metrópole que você mostrou até agora, há um
 * grande quadrado de pedra no centro ao qual todas as ruas convergem, mas ele parece desconectado. Em vez de um bloco de
 * cimento sem contexto, proponho substituir por uma rotatória que pode ter variações de apresentar uma fonte ao centro ou um
 * monumento, variando de cidade para cidade". Conta pura, sem nada do Minecraft: feita uma vez, dentro da planta da metrópole
 * (PlantaDaMetropole), depois das alturas das esquinas; quem escreve no mundo é o ObrasDaRotatoria (as colunas, no passo das
 * ruas do Estrada.place) e a Construcao (o centro, um Predio ROTATORIA desenhado pelos Monumentos).
 *
 * Do centro para fora (as distâncias são do meio da coluna até o meio da coluna do centro, onde as duas avenidas se cruzam):
 * - a ILHA (raio de ILHA_MENOR a ILHA_MAIOR, sorteado por cidade): o meio-fio de concreto (um bloco acima do asfalto), o chão
 *   seco do bioma com o anel de árvores mortas (algumas caídas, outras só o toco), o calçamento em volta do centro e, no meio,
 *   a plataforma com a FONTE SECA ou um MONUMENTO (Monumentos: o obelisco, a coluna com a estátua quebrada, a estátua
 *   equestre, a torre do relógio parado ou a escultura de aço enferrujada), de cidade para cidade;
 * - o ANEL de asfalto, de PISTA blocos (duas faixas de 4, como as da avenida), com a tinta tracejada entre as faixas, os
 *   buracos, a borda esfarelada, o chão do bioma tomando parte da pista e o entulho solto;
 * - a CALÇADA de fora (CALCADA blocos), com os postes de luz (a maioria quebrada), cortada pelas BOCAS: as quatro avenidas
 *   chegam no anel atravessando a calçada, com a ilha DIVISORA (o canteiro da avenida, alargando até o anel) no meio e a
 *   linha tracejada de dê a preferência (a tinta branca da faixa de pedestre, sem palavra) na entrada de quem chega;
 * - os CANTOS: o resto do quadrado da praça (o meio lado PlantaDaMetropole.PRACA), fora das avenidas: o calçamento quebrado,
 *   o canteiro seco com a árvore morta, os bancos e o poste; é aqui que sobe a escada do metrô da estação da praça.
 * Mão de direção: o anel gira no sentido anti-horário visto de cima (a mão direita, como no Brasil); entra-se pela faixa da
 * direita de quem chega.
 *
 * A ALTURA: o anel segue o chão aplainado (as avenidas), sem degrau: em cada coluna, a altura de cada uma das quatro
 * avenidas na projeção da coluna nela, com pesos pelo ângulo (1 até 25° da avenida, 0 a partir de 65°). Na boca, só a avenida
 * dela pesa: o anel encontra o asfalto da avenida na mesma altura. A tinta só na pista de bloco inteiro (como a da estrada).
 * O canto, calçado como a calçada, vai da altura do anel junto do círculo à do chão aplainado na borda do quadrado
 * (alturaDoCanto), sem degrau para a calçada de fora nem para a da avenida.
 *
 * Os sorteios: a semente da metrópole com o SAL, nos canais 1500 a 1549 (a tabela CANAIS; o RotatoriaTest confere). ⚑ Todos
 * os números são proposta do agente, para o dono ajustar pelas fotos. Nada de água: a fonte é seca ([[agua-nao-gerada]]).
 */
public final class Rotatoria {
	/** O anel de asfalto: duas faixas de 4, como as da avenida. */
	public static final int PISTA = 8;
	/** A calçada de fora do anel. */
	public static final int CALCADA = 3;
	/** O raio da ilha (o meio-fio) vai de ILHA_MENOR a ILHA_MAIOR, sorteado por cidade. */
	public static final int ILHA_MENOR = 10;
	public static final int ILHA_MAIOR = 12;
	/** Os pesos pelo ângulo: até PESO_CHEIO graus de uma avenida, só ela; de PESO_ZERO em diante, nada dela. */
	static final double PESO_CHEIO = 25;
	static final double PESO_ZERO = 65;
	/** O sal da rotatória (a semente da metrópole misturada com ele; nunca a semente crua). */
	static final long SAL = 0x524F_5441_544F_5249L;

	// ------------------------------------------------------------------------------------------- os canais
	static final int C_ILHA = 1500, C_CENTRO = 1501, C_ESTADO = 1502, C_FRENTE = 1503, C_ESTILO = 1504, C_ARVORE = 1505, C_ARVORE_ALTURA = 1506,
			C_ARVORE_JEITO = 1507, C_ARVORE_GIRO = 1508, C_POSTE = 1509, C_POSTE_ESTADO = 1510, C_POSTE_ALTURA = 1511, C_BANCO = 1512,
			C_CANTEIRO = 1513, C_POSTE_DO_CANTO = 1514, C_COBERTO = 1515, C_ENTULHO = 1516, C_TINTA = 1517, C_BANCO_QUEBRADO = 1518,
			C_CANTEIRO_ARVORE = 1519, C_CANTEIRO_FALHA = 1520, C_POSTE_DOBRA = 1521, C_COM_POSTE_NO_CANTO = 1522, C_ARVORE_DO_CANTO = 1523,
			C_ARVORE_DO_CANTO_ALTURA = 1524;
	/** Os ruídos de coluna (Desgaste.ruido) e os dados de coluna. */
	static final int R_COBERTO = 1530, R_MONTE = 1531, R_BORDA = 1532, R_MEIO_FIO = 1533, R_CANTO = 1534, R_ILHA = 1535, R_ENTULHO = 1536,
			R_TINTA = 1537;
	/** O mobiliário das bocas (a Sinalizacao): a placa de dê a preferência, a da ilha divisora e a faixa de pedestre. */
	public static final int C_PLACA = 1540, C_PLACA_ESTADO = 1541, C_PLACA_FURO = 1542, C_PLACA_NA_ILHA = 1543, C_FAIXA = 1544,
			C_FAIXA_GASTO = 1545;
	/** Todos os canais (o RotatoriaTest confere que não se repetem e ficam na faixa 1500-1549 da rotatória). */
	public static final int[] CANAIS = {C_ILHA, C_CENTRO, C_ESTADO, C_FRENTE, C_ESTILO, C_ARVORE, C_ARVORE_ALTURA, C_ARVORE_JEITO, C_ARVORE_GIRO,
			C_POSTE, C_POSTE_ESTADO, C_POSTE_ALTURA, C_BANCO, C_CANTEIRO, C_POSTE_DO_CANTO, C_COBERTO, C_ENTULHO, C_TINTA, C_BANCO_QUEBRADO,
			C_CANTEIRO_ARVORE, C_CANTEIRO_FALHA, C_POSTE_DOBRA, C_COM_POSTE_NO_CANTO, C_ARVORE_DO_CANTO, C_ARVORE_DO_CANTO_ALTURA, R_COBERTO, R_MONTE, R_BORDA, R_MEIO_FIO, R_CANTO, R_ILHA,
			R_ENTULHO, R_TINTA, C_PLACA, C_PLACA_ESTADO, C_PLACA_FURO, C_PLACA_NA_ILHA, C_FAIXA, C_FAIXA_GASTO};

	// --------------------------------------------------------------------------------------------- os tipos
	/** O que vai no meio da ilha (Monumentos), de cidade para cidade. */
	public enum Centro { FONTE, OBELISCO, COLUNA, EQUESTRE, RELOGIO, ESCULTURA }

	/** A parte da rotatória numa coluna. FORA: a avenida (o Estrada a constrói) ou fora do quadrado da praça. */
	public enum Zona { ILHA, MEIO_FIO, ANEL, BOCA, DIVISOR, CALCADA, CANTO, FORA }

	/**
	 * O que vai em cada faixa da coluna (o ObrasDaRotatoria traduz pelo bioma: o asfalto, o chão, a cobertura, o aterro). Nada
	 * de água, de propósito. O 'v' de cada faixa: na TINTA, o eixo (0 x, 1 z) mais 2 se é a laje; no TRONCO e no POSTE, o eixo
	 * (0 x, 1 y, 2 z); no BANCO, o rumo da frente (0 norte, 1 leste, 2 sul, 3 oeste) mais 4 se quebrado; no POSTE_TORTO, o rumo
	 * mais 4 se a dobra é forte; na FAIXA_AMARELA, o eixo (0 x, 1 z). Desde as juntas em toda parte (07/10/2026): na
	 * PECA_DO_POSTE (o cotovelo, a ponta do braço, o toco com as lascas, o pé do caído; JuntasDoPoste.Forma), a forma × 4 mais o
	 * rumo; no POSTE_CAIDO (o cano no chão), o eixo (0 x, 2 z); na LUMINARIA, onde ela está presa (0 no teto, 1 no braço).
	 */
	public enum Material {
		ATERRO, SOLO, COBERTURA, MONTE, BURACO, ASFALTO, LAJE_DE_ASFALTO, TINTA, FAIXA_AMARELA, CALCADA, LAJE_DE_CALCADA, CONCRETO,
		CONCRETO_RACHADO, ENTULHO, LAJE_DE_ENTULHO, TRONCO, POSTE, POSTE_TORTO, LUMINARIA, BANCO, PECA_DO_POSTE, POSTE_CAIDO;

		/** O bloco desta faixa é meia altura (a laje)? */
		boolean laje(int v) {
			return this == LAJE_DE_ASFALTO || this == LAJE_DE_CALCADA || this == LAJE_DE_ENTULHO || this == TINTA && (v & 2) != 0;
		}
	}

	/** Uma faixa da coluna: de y0 a y1, o material e a variante. */
	public record Faixa(int y0, int y1, Material material, int v) {
	}

	/**
	 * O plano de uma coluna: a zona, a base (o escritor enche com o aterro do bioma do chão até base − 1 e limpa de base para
	 * cima) e as faixas, na ordem em que vão para o mundo (a de depois vence). 'topo' é o topo do chão (sem o entulho solto nem
	 * os objetos): o y de cima do último bloco do chão, com o meio bloco da laje. 'limpo': nada em cima do chão (nem entulho,
	 * nem objeto): os carros do anel só ficam em cima de coluna limpa.
	 */
	public record Coluna(int x, int z, Zona zona, int base, List<Faixa> faixas, double topo, boolean limpo) {
	}

	/** Um objeto da rotatória, para as contagens e as fotos: o tipo, o estado e o pé (o primeiro bloco acima do chão). */
	public record Objeto(String tipo, String estado, int x, int y, int z) {
	}

	// ---------------------------------------------------------------------------------------------- o estado
	private final PlantaDaMetropole planta;
	private final Desgaste desgaste;
	private final long semente;
	private final int cx;
	private final int cz;
	private final int ilha;
	private final int pista;
	private final int calcada;
	/** O meio lado da plataforma do centro (o Predio ROTATORIA): cabe dentro do chão da ilha. */
	private final int plataforma;
	/** A altura de cada avenida (0 leste, 1 sul, 2 oeste, 3 norte) a d blocos do centro, d de 0 a PRACA + 4. */
	private final double[][] bracos;
	/** Quanto do anel o bioma tomou (de 0 a 0,32) e quanto entulho solto ele tem: pelo estado da cidade. */
	private final double coberto;
	private final double entulho;
	private final Predio centro;
	private final Map<Long, List<Faixa>> pecas = new HashMap<>();
	private final List<Objeto> objetos = new ArrayList<>();

	private Rotatoria(PlantaDaMetropole planta, Povoados povoados, double estadoDaCidade) {
		Povoado m = planta.metropole();
		this.planta = planta;
		this.desgaste = new Desgaste(povoados);
		this.semente = Povoados.mistura(m.semente() ^ SAL);
		this.cx = m.x();
		this.cz = m.z();
		this.ilha = ILHA_MENOR + (int) (povoados.dado(this.semente, 0, C_ILHA) * (ILHA_MAIOR - ILHA_MENOR + 1));
		this.pista = this.ilha + PISTA;
		this.calcada = this.pista + CALCADA;
		this.plataforma = (int) Math.floor((this.ilha - 2) / Math.sqrt(2));
		int n = PlantaDaMetropole.PRACA + 5;
		this.bracos = new double[4][n];
		for (int d = 0; d < n; d++) {
			this.bracos[0][d] = planta.alturaNaLinha(false, 0, this.cx + d + 0.5);
			this.bracos[1][d] = planta.alturaNaLinha(true, 0, this.cz + d + 0.5);
			this.bracos[2][d] = planta.alturaNaLinha(false, 0, this.cx - d + 0.5);
			this.bracos[3][d] = planta.alturaNaLinha(true, 0, this.cz - d + 0.5);
		}
		this.coberto = Math.max(0, 0.32 * (0.6 - estadoDaCidade) / 0.35);
		this.entulho = 0.006 + 0.03 * (0.65 - estadoDaCidade);
		// o centro: o desenho sai da semente do Predio (Monumentos); o tipo vai no campo dos andares (Monumentos.centro)
		long sc = Povoados.mistura(this.semente ^ 0x0C3E_7120L);
		Centro qual = Monumentos.sortear(povoados.dado(this.semente, 0, C_CENTRO));
		double u = povoados.dado(this.semente, 0, C_ESTADO);
		// o estado do centro: inteiro, danificado ou arruinado, mais destruído na cidade mais destruída
		double ruim = 0.2 + 0.5 * (0.65 - estadoDaCidade) / 0.4;
		double estado = u < ruim * 0.5 ? 0.25 : u < ruim + 0.25 ? 0.55 : 0.85;
		Frente frente = Frente.values()[(int) (povoados.dado(this.semente, 0, C_FRENTE) * 4)];
		Estilo estilo = qual == Centro.RELOGIO && povoados.dado(this.semente, 0, C_ESTILO) < 0.6 ? Estilo.TIJOLO : Estilo.CONCRETO;
		int piso = Integer.MIN_VALUE;
		for (int a = -this.plataforma; a <= this.plataforma; a++) {
			for (int b = -this.plataforma; b <= this.plataforma; b++) {
				piso = Math.max(piso, (int) Math.floor(this.alturaRelativa(a, b)) + 1);
			}
		}
		this.centro = new Predio(Tipo.ROTATORIA, this.cx - this.plataforma, this.cz - this.plataforma, this.cx + this.plataforma,
				this.cz + this.plataforma, qual.ordinal(), piso, estilo, frente, estado, sc);
	}

	/** A rotatória da metrópole (as alturas das esquinas já fixadas). O mobiliário dos cantos vem depois do metrô (mobiliar). */
	static Rotatoria de(PlantaDaMetropole planta, Povoados povoados, double estadoDaCidade) {
		Rotatoria r = new Rotatoria(planta, povoados, estadoDaCidade);
		r.mobiliarIlhaEAnel(povoados);
		return r;
	}

	public int cx() {
		return this.cx;
	}

	public int cz() {
		return this.cz;
	}

	/** O raio do meio-fio da ilha (o meio da coluna dele). */
	public int ilha() {
		return this.ilha;
	}

	/** O raio da última coluna do anel de asfalto. */
	public int pista() {
		return this.pista;
	}

	/** O raio da última coluna da calçada de fora. */
	public int calcada() {
		return this.calcada;
	}

	public long semente() {
		return this.semente;
	}

	/** O centro: o Predio ROTATORIA (a plataforma com a fonte ou o monumento). */
	public Predio centro() {
		return this.centro;
	}

	/** O que vai no meio da ilha. */
	public Centro tipoDoCentro() {
		return Monumentos.centro(this.centro);
	}

	public List<Objeto> objetos() {
		return Collections.unmodifiableList(this.objetos);
	}

	/** A rotatória (o quadrado da praça) encosta no retângulo? */
	public boolean encosta(int x0, int z0, int x1, int z1) {
		int p = PlantaDaMetropole.PRACA;
		return x1 >= this.cx - p && x0 <= this.cx + p && z1 >= this.cz - p && z0 <= this.cz + p;
	}

	// ------------------------------------------------------------------------------------------------ a altura
	/** A altura do asfalto (o y com fração, como o do Greide) na coluna (x, z) da rotatória. */
	public double altura(int x, int z) {
		return this.alturaRelativa(x - this.cx, z - this.cz);
	}

	private double alturaRelativa(int u, int v) {
		double rho = Math.hypot(u, v);
		if (rho < 1e-9) {
			return this.bracos[0][0];
		}
		double angulo = Math.toDegrees(Math.atan2(v, u));
		double soma = 0;
		double pesos = 0;
		for (int k = 0; k < 4; k++) {
			double delta = Math.abs(((angulo - 90 * k) % 360 + 540) % 360 - 180);
			double t = Math.max(0, Math.min(1, (PESO_ZERO - delta) / (PESO_ZERO - PESO_CHEIO)));
			double peso = t * t * (3 - 2 * t);
			if (peso <= 0) {
				continue;
			}
			int[] dir = direcao(k);
			double proj = Math.max(0, u * dir[0] + v * dir[1]);
			soma += peso * this.noBraco(k, proj);
			pesos += peso;
		}
		return pesos > 0 ? soma / pesos : this.bracos[0][0];
	}

	private double noBraco(int k, double d) {
		double[] h = this.bracos[k];
		double c = Math.max(0, Math.min(h.length - 1, d));
		int i = Math.min(h.length - 2, (int) Math.floor(c));
		return h[i] + (h[i + 1] - h[i]) * (c - i);
	}

	/**
	 * A altura de referência do canto da praça na coluna (x, z) (o y com fração, como a do asfalto: o calçamento do canto é o
	 * da calçada, o bloco nela e a laje de cima, meio bloco acima do asfalto). ⛑ 07/10/2026, a revisão: o canto ficava no chão
	 * aplainado (PlantaDaMetropole.chaoDaPlanta, a média das quatro linhas da grade em volta, com as ruas de longe) e a
	 * calçada de fora na altura do anel (só as duas avenidas da cruz); perto das diagonais, o canto subia até 2 blocos acima da
	 * calçada, um platô com uma parede de aterro em volta da rotatória. Agora: junto do círculo, a do anel (alturaRelativa, a
	 * mesma da calçada de fora e, ao longo da avenida, a do greide dela); na última coluna do quadrado, a do chão aplainado (a
	 * dos quintais de fora); no meio, a mistura suave (smoothstep) pela distância ao longo do raio, do círculo até a borda do
	 * quadrado. O RotatoriaTest mede: do canto para a calçada de fora, para a calçada da avenida e de canto para canto, nunca
	 * mais que meio bloco. Fora do canto, NaN.
	 */
	public double alturaDoCanto(int x, int z) {
		int u = x - this.cx;
		int v = z - this.cz;
		return this.zonaRelativa(u, v) == Zona.CANTO ? this.alturaDoCantoRelativa(u, v) : Double.NaN;
	}

	private double alturaDoCantoRelativa(int u, int v) {
		double a = this.alturaRelativa(u, v);
		double e = this.planta.asfaltoEm(this.cx + u + 0.5, this.cz + v + 0.5);
		if (Double.isNaN(e)) {
			return a;
		}
		double rho = Math.hypot(u, v);
		double r0 = this.calcada + 0.5;
		// onde o raio do centro por (u, v) passa pela última coluna do quadrado (o meio lado PRACA, em u ou em v)
		double r1 = PlantaDaMetropole.PRACA * rho / Math.max(Math.abs(u), Math.abs(v));
		double t = Math.max(0, Math.min(1, (rho - r0) / (r1 - r0)));
		return a + (e - a) * t * t * (3 - 2 * t);
	}

	/**
	 * A coluna (x, z) do braço k (a avenida: 0 leste, 1 sul, 2 oeste, 3 norte) a 's' blocos do centro e na lateral 'l' (positiva
	 * à direita de quem sai, à esquerda de quem chega: no braço leste, l = z − cz, e o sul, +z, é a direita de quem vai para
	 * leste; a entrada, a mão direita de quem chega, é a negativa).
	 */
	public int[] noBraco(int k, int s, int l) {
		int[] d = direcao(k);
		return new int[] {this.cx + s * d[0] - l * d[1], this.cz + s * d[1] + l * d[0]};
	}

	/** A coluna (x, z) está livre de objeto da rotatória (o poste, a árvore, o banco, o canteiro)? */
	public boolean livre(int x, int z) {
		return !this.ocupada(x, z);
	}

	/** A direção para fora da avenida k: 0 leste (+x), 1 sul (+z), 2 oeste, 3 norte. */
	public static int[] direcao(int k) {
		return switch (k & 3) {
			case 0 -> new int[] {1, 0};
			case 1 -> new int[] {0, 1};
			case 2 -> new int[] {-1, 0};
			default -> new int[] {0, -1};
		};
	}

	/**
	 * A avenida (o braço) da coluna relativa (u, v): o de |lateral| menor; {k, estação, lateral}; a lateral cresce à direita de
	 * quem sai (à esquerda de quem chega; a entrada, a mão direita de quem chega, é a negativa: entrada).
	 */
	static int[] braco(int u, int v) {
		int k;
		if (Math.abs(v) <= Math.abs(u)) {
			k = u >= 0 ? 0 : 2;
		} else {
			k = v >= 0 ? 1 : 3;
		}
		int[] d = direcao(k);
		int s = u * d[0] + v * d[1];
		int l = -u * d[1] + v * d[0];
		return new int[] {k, s, l};
	}

	/** A lateral 'l' (do braço) é a da entrada (a mão direita de quem chega no anel)? */
	static boolean entrada(int l) {
		return l < 0;
	}

	// ------------------------------------------------------------------------------------------------ as zonas
	/** A zona da coluna (x, z). */
	public Zona zona(int x, int z) {
		return this.zonaRelativa(x - this.cx, z - this.cz);
	}

	private Zona zonaRelativa(int u, int v) {
		int p = PlantaDaMetropole.PRACA;
		if (Math.abs(u) > p || Math.abs(v) > p) {
			return Zona.FORA;
		}
		double rho = Math.hypot(u, v);
		if (rho < this.ilha - 0.5) {
			return Zona.ILHA;
		}
		if (rho < this.ilha + 0.5) {
			return Zona.MEIO_FIO;
		}
		if (rho < this.pista + 0.5) {
			return Zona.ANEL;
		}
		int[] b = braco(u, v);
		int l = Math.abs(b[2]);
		if (rho < this.calcada + 0.5) {
			if (l < Povoados.Via.AVENIDA.meiaPista) {
				return l < this.meioDoDivisor(b[1]) ? Zona.DIVISOR : Zona.BOCA;
			}
			return Zona.CALCADA;
		}
		// fora do círculo: a avenida é do Estrada; o resto do quadrado é o canto da praça
		return Math.abs(u) <= 7 || Math.abs(v) <= 7 ? Zona.FORA : Zona.CANTO;
	}

	/** A meia largura da ilha divisora na estação s do braço: o canteiro da avenida (1,5), alargando até 2,5 no anel. */
	private double meioDoDivisor(int s) {
		double t = Math.max(0, Math.min(1, (this.calcada + 0.5 - s) / (double) CALCADA));
		return 1.5 + t;
	}

	/** A coluna fica dentro do círculo da rotatória (até a calçada de fora)? */
	public boolean naRoda(int x, int z) {
		return Math.hypot(x - this.cx, z - this.cz) < this.calcada + 0.5;
	}

	/** Alguma coluna do retângulo fica dentro do círculo (naRoda)? A coluna dele mais perto do centro decide. */
	public boolean encostaNaRoda(int x0, int z0, int x1, int z1) {
		return this.naRoda(Math.max(x0, Math.min(x1, this.cx)), Math.max(z0, Math.min(z1, this.cz)));
	}

	/**
	 * O chão para o acesso do metrô (PlantaDoMetro) na coluna: dentro do círculo, um abaixo do bloco do asfalto (a casca da
	 * escada fica debaixo do anel e da calçada, que não abrem); fora dele, o chaoDaPraca (o canto na altura dele).
	 */
	public int chaoParaOMetro(int x, int z) {
		if (this.naRoda(x, z)) {
			return (int) Math.floor(this.altura(x, z)) - 1;
		}
		return this.chaoDaPraca(x, z);
	}

	/**
	 * O y do bloco de cima do chão numa coluna fora do círculo: no canto da praça, o do calçamento dele (a laje ou o bloco
	 * inteiro de cima, um acima do ⌊alturaDoCanto⌋); fora do canto (a avenida, além do quadrado), o chão aplainado
	 * (PlantaDaMetropole.chaoDaPlanta). É o chão da escada do metrô fora do círculo (chaoParaOMetro): o patamar de cima fica
	 * no mesmo chão do calçamento em volta.
	 */
	public int chaoDaPraca(int x, int z) {
		double h = this.alturaDoCanto(x, z);
		return Double.isNaN(h) ? this.planta.chaoDaPlanta(x, z) : (int) Math.floor(h) + 1;
	}

	// ------------------------------------------------------------------------------------------- o plano da coluna
	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** O plano da coluna (x, z), ou null se ela é da avenida (o Estrada) ou fica fora do quadrado da praça. */
	public Coluna coluna(int x, int z) {
		int u = x - this.cx;
		int v = z - this.cz;
		Zona zona = this.zonaRelativa(u, v);
		if (zona == Zona.FORA) {
			return null;
		}
		Desgaste d = this.desgaste;
		double alt = this.alturaRelativa(u, v);
		int h = (int) Math.floor(alt);
		boolean meio = alt - h >= 0.5;
		double rho = Math.hypot(u, v);
		List<Faixa> f = new ArrayList<>();
		List<Faixa> solto = new ArrayList<>();
		List<Faixa> objeto = this.pecas.get(chave(x, z));
		switch (zona) {
			case ANEL, BOCA -> this.pista(f, solto, x, z, u, v, rho, h, meio, zona, objeto != null);
			case DIVISOR -> {
				f.add(new Faixa(h, h, Material.CALCADA, 0));
				f.add(new Faixa(h + 1, h + 1, meio ? Material.CALCADA : Material.LAJE_DE_CALCADA, 0));
			}
			case CALCADA -> {
				// a regra da calçada da rua (Estrada.calcada, o mesmo ruído): sem a placa de cima, ou sem nada
				double r = d.ruido(x, z, 2.0, 14);
				if (r < Leito.SEM_CALCADA) {
					f.add(new Faixa(h, h, Material.COBERTURA, 0));
				} else {
					f.add(new Faixa(h, h, Material.CALCADA, 0));
					if (r >= Leito.SEM_LAJE) {
						f.add(new Faixa(h + 1, h + 1, meio ? Material.CALCADA : Material.LAJE_DE_CALCADA, 0));
					}
				}
			}
			case MEIO_FIO -> {
				// o meio-fio da ilha, um bloco acima do asfalto; rachado e, aqui e ali, sem o de cima
				double r = d.ruido(x, z, 2.0, R_MEIO_FIO);
				f.add(new Faixa(h, h, r < 0.3 ? Material.CONCRETO_RACHADO : Material.CONCRETO, 0));
				if (d.dado(x, z, R_MEIO_FIO) >= 0.06) {
					f.add(new Faixa(h + 1, h + 1, r > 0.65 ? Material.CONCRETO_RACHADO : Material.CONCRETO, 0));
				}
			}
			case ILHA -> {
				// o chão seco do bioma, rente ao meio-fio; em volta do centro, o calçamento (as placas que faltam deixam o chão)
				f.add(new Faixa(h, h, Material.ATERRO, 0));
				boolean calcamento = rho <= this.plataforma + 1.5;
				boolean falha = d.ruido(x, z, 2.0, R_ILHA) < 0.16;
				f.add(new Faixa(h + 1, h + 1, calcamento && !falha ? Material.CALCADA : Material.SOLO, 0));
				if (objeto == null && !this.centro.contem(x, z) && d.dado(x, z, R_ENTULHO) < this.entulho * 2) {
					solto.add(new Faixa(h + 2, h + 2, Material.LAJE_DE_ENTULHO, 0));
				}
			}
			case CANTO -> {
				// o calçamento quebrado do canto, feito como a calçada (o bloco e, em cima, a laje ou o bloco inteiro) na altura do
				// canto (alturaDoCanto: a do anel junto do círculo, a do chão aplainado na borda do quadrado; ⛑ 07/10/2026, a
				// revisão). Onde a placa falta, o chão do bioma ou o concreto rachado só no bloco de baixo (meio bloco abaixo de onde
				// ficaria a laje); debaixo de um objeto, o bloco inteiro em cima (a laje não segura o pé, como na sapata do poste)
				double ac = this.alturaDoCantoRelativa(u, v);
				int hc = (int) Math.floor(ac);
				boolean inteiro = ac - hc >= 0.5 || objeto != null;
				double r = d.ruido(x, z, 2.5, R_CANTO);
				Material m = r < 0.1 ? Material.SOLO : r > 0.86 ? Material.CONCRETO_RACHADO : Material.CALCADA;
				f.add(new Faixa(hc, hc, m, 0));
				if (m == Material.CALCADA) {
					f.add(new Faixa(hc + 1, hc + 1, inteiro ? Material.CALCADA : Material.LAJE_DE_CALCADA, 0));
				} else if (inteiro) {
					f.add(new Faixa(hc + 1, hc + 1, m, 0));
				}
				if (objeto == null && d.dado(x, z, R_ENTULHO) < this.entulho * 3) {
					// o entulho solto: em cima do bloco inteiro (o topo inteiro) ou no lugar da laje (o topo e meio)
					int ys = (int) Math.floor(topo(f) + 1e-9);
					solto.add(new Faixa(ys, ys, d.dado(x, z, R_COBERTO) < 0.3 ? Material.ENTULHO : Material.LAJE_DE_ENTULHO, 0));
				}
			}
			default -> {
			}
		}
		double topo = topo(f);
		boolean limpo = solto.isEmpty() && objeto == null;
		f.addAll(solto);
		if (objeto != null) {
			f.addAll(objeto);
		}
		int base = Integer.MAX_VALUE;
		for (Faixa a : f) {
			base = Math.min(base, a.y0());
		}
		return new Coluna(x, z, zona, base, List.copyOf(f), topo, limpo);
	}

	/** O topo das faixas do chão: o y de cima do bloco mais alto (a laje, meio bloco); o buraco deixa o de baixo. */
	private static double topo(List<Faixa> f) {
		double topo = -Double.MAX_VALUE;
		for (Faixa a : f) {
			if (a.material() == Material.BURACO) {
				topo = Math.max(topo, a.y0());
				continue;
			}
			topo = Math.max(topo, a.y1() + (a.material().laje(a.v()) ? 0.5 : 1));
		}
		return topo;
	}

	/** O asfalto do anel e das bocas: o chão do bioma tomando parte, os buracos, a borda esfarelada, a tinta e o entulho. */
	private void pista(List<Faixa> f, List<Faixa> solto, int x, int z, int u, int v, double rho, int h, boolean meio, Zona zona,
			boolean temObjeto) {
		Desgaste d = this.desgaste;
		if (this.coberto > 0 && d.ruido(x, z, 5.0, R_COBERTO) < this.coberto) {
			f.add(new Faixa(h, h, Material.COBERTURA, 0));
			if (this.coberto > 0.18 && d.ruido(x, z, 3.0, R_MONTE) < this.coberto - 0.18) {
				f.add(new Faixa(h + 1, h + 1, Material.MONTE, 0));
			}
			return;
		}
		if (d.buraco(x, z)) {
			f.add(new Faixa(h, h, Material.BURACO, 0));
			return;
		}
		boolean borda = zona == Zona.ANEL && (rho < this.ilha + 1.5 || rho >= this.pista - 0.5);
		if (borda && d.ruido(x, z, 3.0, R_BORDA) < 0.25) {
			f.add(new Faixa(h, h, Material.SOLO, 0));
			return;
		}
		int tinta = this.tinta(u, v, rho, zona);
		if (tinta >= 0 && tinta < 2) {
			// a tinta branca de dê a preferência (o bloco da faixa de pedestre); na pista de meio bloco, a laje pintada
			if (meio) {
				f.add(new Faixa(h, h, Material.ASFALTO, 0));
				f.add(new Faixa(h + 1, h + 1, Material.TINTA, tinta | 2));
			} else {
				f.add(new Faixa(h, h, Material.TINTA, tinta));
			}
		} else if (tinta >= 2 && !meio) {
			// o tracejado amarelo entre as faixas do anel (o asfalto com faixa da estrada, só no bloco inteiro)
			f.add(new Faixa(h, h, Material.FAIXA_AMARELA, tinta - 2));
		} else {
			f.add(new Faixa(h, h, Material.ASFALTO, 0));
			if (meio) {
				f.add(new Faixa(h + 1, h + 1, Material.LAJE_DE_ASFALTO, 0));
			}
		}
		if (!meio && !temObjeto && d.dado(x, z, R_ENTULHO) < this.entulho) {
			solto.add(new Faixa(h + 1, h + 1, d.dado(x, z, R_MONTE) < 0.35 ? Material.ENTULHO : Material.LAJE_DE_ENTULHO, 0));
		}
	}

	/**
	 * A tinta da coluna: −1 nenhuma; 0 ou 1 a linha de dê a preferência (o eixo da listra: atravessada na entrada, um bloco
	 * sim, um não); 2 ou 3 o tracejado do anel (2 + o eixo da tangente).
	 */
	private int tinta(int u, int v, double rho, Zona zona) {
		if (zona == Zona.BOCA) {
			int[] b = braco(u, v);
			if (!entrada(b[2]) || rho >= this.pista + 1.5 || Math.floorMod(b[2], 2) == 0) {
				return -1;
			}
			// a listra corre de través da avenida: no braço leste-oeste, ao longo de z
			return b[0] % 2 == 0 ? 1 : 0;
		}
		double meioDoAnel = this.ilha + 0.5 + PISTA / 2.0;
		if (Math.abs(rho - meioDoAnel) >= 0.5) {
			return -1;
		}
		double angulo = Math.atan2(v, u) + Math.PI;
		long traco = (long) Math.floor(angulo * meioDoAnel / 3.0);
		if ((traco & 1) != 0 || this.desgaste.dado(this.semente, traco, C_TINTA) < 0.3) {
			return -1;
		}
		// a tangente (v, −u): corre mais em x ou em z
		return 2 + (Math.abs(v) >= Math.abs(u) ? 0 : 1);
	}

	// ------------------------------------------------------------------------------------------------- os objetos
	private void por(int x, int z, Faixa faixa) {
		this.pecas.computeIfAbsent(chave(x, z), k -> new ArrayList<>()).add(faixa);
	}

	private boolean ocupada(int x, int z) {
		return this.pecas.containsKey(chave(x, z));
	}

	/** A coluna ou uma das oito vizinhas tem objeto? */
	private boolean vizinhoOcupado(int x, int z) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (this.ocupada(x + dx, z + dz)) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * O y de cima do chão da coluna, sem os objetos (o pé de um objeto fica nele). No canto, o de cima do bloco inteiro que a
	 * coluna ganha debaixo do objeto (a placa que falta ou a laje não mudam o pé).
	 */
	private int pe(int x, int z) {
		double canto = this.alturaDoCanto(x, z);
		if (!Double.isNaN(canto)) {
			return (int) Math.floor(canto) + 2;
		}
		Coluna c = this.coluna(x, z);
		return c == null ? Integer.MIN_VALUE : (int) Math.ceil(c.topo() - 1e-9);
	}

	/**
	 * A ilha (as árvores mortas no anel de dentro do meio-fio) e a calçada de fora (os postes de luz). Os cantos, depois do
	 * metrô (mobiliar): a escada do acesso pode subir neles.
	 */
	private void mobiliarIlhaEAnel(Povoados povoados) {
		long s = this.semente;
		// as árvores mortas: a cada ~5 blocos do anel de dentro (a 2 do meio-fio); 75% de pé, algumas caídas, outras só o toco
		double ra = this.ilha - 2;
		int n = Math.max(6, (int) Math.round(2 * Math.PI * ra / 5));
		double giro = povoados.dado(s, 0, C_ARVORE_GIRO) * 2 * Math.PI / n;
		for (int i = 0; i < n; i++) {
			if (povoados.dado(s, i, C_ARVORE) >= 0.75) {
				continue;
			}
			double a = giro + 2 * Math.PI * i / n;
			int u = (int) Math.round(ra * Math.cos(a));
			int v = (int) Math.round(ra * Math.sin(a));
			int x = this.cx + u;
			int z = this.cz + v;
			if (this.zonaRelativa(u, v) != Zona.ILHA || this.centro.encosta(x, z, x, z, 1) || this.ocupada(x, z)) {
				continue;
			}
			int y = this.pe(x, z);
			double jeito = povoados.dado(s, i, C_ARVORE_JEITO);
			if (jeito < 0.15) {
				// caída ao longo do anel: o toco e o tronco deitado no chão seco
				int[] passo = tangente(u, v);
				int deitadas = 0;
				for (int k = 1; k <= 3; k++) {
					int xk = x + passo[0] * k;
					int zk = z + passo[1] * k;
					if (this.zona(xk, zk) != Zona.ILHA || this.centro.encosta(xk, zk, xk, zk, 0) || this.ocupada(xk, zk) || this.pe(xk, zk) != y) {
						break;
					}
					this.por(xk, zk, new Faixa(y, y, Material.TRONCO, passo[0] == 1 ? 0 : 2));
					deitadas++;
				}
				this.por(x, z, new Faixa(y, y, Material.TRONCO, 1));
				this.objetos.add(new Objeto("arvore", deitadas > 0 ? "caida" : "toco", x, y, z));
			} else if (jeito < 0.3) {
				this.por(x, z, new Faixa(y, y, Material.TRONCO, 1));
				this.objetos.add(new Objeto("arvore", "toco", x, y, z));
			} else {
				int alto = 2 + (int) (povoados.dado(s, i, C_ARVORE_ALTURA) * 4);
				this.por(x, z, new Faixa(y, y + alto - 1, Material.TRONCO, 1));
				this.objetos.add(new Objeto("arvore", "de_pe", x, y, z));
			}
		}
		// os postes de luz da calçada de fora: dois em cada quarto, longe das bocas, na coluna junto do anel
		double rp = this.pista + 1;
		for (int q = 0; q < 4; q++) {
			for (int k = 0; k < 2; k++) {
				int i = q * 2 + k;
				double graus = 90 * q + (k == 0 ? 30 : 60) + (povoados.dado(s, i, C_POSTE) - 0.5) * 8;
				double a = Math.toRadians(graus);
				int u = (int) Math.round(rp * Math.cos(a));
				int v = (int) Math.round(rp * Math.sin(a));
				this.poste(povoados, i, this.cx + u, this.cz + v, u, v, Zona.CALCADA);
			}
		}
	}

	/**
	 * Um poste de luz na coluna (x, z) (de calçada ou de canto), com o braço para o centro: inteiro (40%; o braço de 2 e a
	 * luminária apagada), o toco de 1 a 3 (25%), caído ao longo da calçada (15%), dobrado para fora (10%) ou sumido (10%). O pé
	 * na sapata de concreto, como o da rua. As peças são as dos postes da rua (PostesDeLuz.pecas, a regra das juntas; as juntas
	 * em toda parte, o pedido do dono de 07/10/2026: "O bloco de poste horizontal não se liga ao vertical"): o alto do inteiro
	 * dobra no cotovelo para o braço, a ponta do braço tem a abraçadeira e a luminária pende dela pelo pescoço; o toco e o pé do
	 * caído têm as lascas (as do caído para o lado da queda), e o caído deita NO CHÃO (o cano de 4 px rente ao chão), com o pé
	 * partido encostado no toco; o dobrado é o batido da rua (o toco e o poste torto). Antes, o POSTE reto ia até o alto, o
	 * braço era o POSTE deitado na meia altura do vizinho (6 px de vão), a luminária ficava no teto do bloco (6 px abaixo do
	 * braço), o toco era cortado reto e o caído flutuava 6 px acima da calçada.
	 */
	private void poste(Povoados povoados, int i, int x, int z, int u, int v, Zona deve) {
		if (this.zona(x, z) != deve || this.ocupada(x, z)) {
			return;
		}
		long s = this.semente;
		int h = (int) Math.floor(this.altura(x, z));
		int y;
		if (deve == Zona.CALCADA) {
			// a sapata: a calçada inteira e o concreto no lugar da placa de cima
			this.por(x, z, new Faixa(h, h, Material.CALCADA, 0));
			this.por(x, z, new Faixa(h + 1, h + 1, Material.CONCRETO, 0));
			y = h + 2;
		} else {
			y = this.pe(x, z);
		}
		double e = povoados.dado(s, i, C_POSTE_ESTADO);
		int[] braco = Math.abs(u) >= Math.abs(v) ? new int[] {-Integer.signum(u), 0} : new int[] {0, -Integer.signum(v)};
		int fora = rumo(-braco[0], -braco[1]);
		int[] passo = tangente(u, v);
		PostesDeLuz.Estado estado = e < 0.4 ? PostesDeLuz.Estado.INTEIRO : e < 0.65 ? PostesDeLuz.Estado.TOCO : e < 0.8 ? PostesDeLuz.Estado.CAIDO
				: e < 0.9 ? PostesDeLuz.Estado.BATIDO : PostesDeLuz.Estado.SUMIDO;
		int altura = switch (estado) {
			case INTEIRO -> PostesDeLuz.ALTURA;
			case TOCO -> 1 + (int) (povoados.dado(s, i, C_POSTE_ALTURA) * 3);
			case BATIDO -> 1 + (int) (povoados.dado(s, i, C_POSTE_ALTURA) * 2);
			default -> 1;
		};
		boolean forte = estado == PostesDeLuz.Estado.BATIDO && povoados.dado(s, i, C_POSTE_DOBRA) < 0.5;
		int deitados = 0;
		boolean parou = false;
		for (PostesDeLuz.Peca c : PostesDeLuz.pecas(estado, altura, fora, rumo(passo[0], passo[1]))) {
			int xk = x + c.dx();
			int zk = z + c.dz();
			if (c.parte() == PostesDeLuz.Parte.DEITADO) {
				// caído ao longo da calçada (a tangente), só por cima do chão da mesma altura; para no primeiro que não deita
				parou |= this.zona(xk, zk) != deve || this.ocupada(xk, zk)
						|| (deve == Zona.CALCADA ? (int) Math.floor(this.altura(xk, zk)) != h : this.pe(xk, zk) != y);
				if (parou) {
					continue;
				}
				if (deve == Zona.CALCADA) {
					// na calçada, debaixo do poste deitado a calçada inteira (sem a laje, o poste ficaria meio bloco no ar)
					this.por(xk, zk, new Faixa(h, h + 1, Material.CALCADA, 0));
				}
				deitados++;
			}
			this.por(xk, zk, faixa(c, y + c.dy(), forte));
		}
		String nome = switch (estado) {
			case INTEIRO -> "inteiro";
			case TOCO -> "toco";
			case CAIDO -> deitados > 0 ? "caido" : "toco";
			case BATIDO -> "torto";
			default -> "sumido";
		};
		this.objetos.add(new Objeto(deve == Zona.CALCADA ? "poste" : "poste_do_canto", nome, x, y, z));
	}

	/** A faixa de uma peça do poste (PostesDeLuz.Peca) no y dela. */
	private static Faixa faixa(PostesDeLuz.Peca c, int y, boolean forte) {
		if (c.forma() != JuntasDoPoste.Forma.RETO && (c.parte() == PostesDeLuz.Parte.POSTE || c.parte() == PostesDeLuz.Parte.BRACO
				|| c.parte() == PostesDeLuz.Parte.DEITADO)) {
			return new Faixa(y, y, Material.PECA_DO_POSTE, c.forma().ordinal() * 4 + (c.rumo() & 3));
		}
		return switch (c.parte()) {
			case POSTE -> new Faixa(y, y, Material.POSTE, 1);
			case BRACO -> new Faixa(y, y, Material.POSTE, (c.rumo() & 1) == 1 ? 0 : 2);
			case LUMINARIA -> new Faixa(y, y, Material.LUMINARIA, c.presaNoBraco() ? 1 : 0);
			case TORTO -> new Faixa(y, y, Material.POSTE_TORTO, (c.rumo() & 3) + (forte ? 4 : 0));
			case DEITADO, LUMINARIA_CAIDA -> new Faixa(y, y, Material.POSTE_CAIDO, (c.rumo() & 1) == 1 ? 0 : 2);
		};
	}

	/** O passo de um bloco ao longo do anel (o sentido do trânsito, anti-horário visto de cima) na coluna relativa (u, v). */
	static int[] tangente(int u, int v) {
		if (Math.abs(v) >= Math.abs(u)) {
			return new int[] {v >= 0 ? 1 : -1, 0};
		}
		return new int[] {0, u >= 0 ? -1 : 1};
	}

	/** O rumo (0 norte, 1 leste, 2 sul, 3 oeste) do passo (dx, dz). */
	static int rumo(int dx, int dz) {
		if (Math.abs(dx) >= Math.abs(dz) && dx != 0) {
			return dx > 0 ? 1 : 3;
		}
		return dz > 0 ? 2 : 0;
	}

	/**
	 * O mobiliário dos quatro cantos da praça (depois do metrô: 'reservas' são os lotes dos acessos, que a escada pode abrir):
	 * o canteiro seco (a mureta de concreto, o chão do bioma e, em 60%, a árvore morta), um ou dois bancos virados para a
	 * rotatória (alguns quebrados) e o poste. Nada a menos de 1 bloco de uma reserva.
	 */
	void mobiliar(Povoados povoados, List<int[]> reservas) {
		long s = this.semente;
		for (int q = 0; q < 4; q++) {
			int su = q == 0 || q == 3 ? 1 : -1;
			int sv = q < 2 ? 1 : -1;
			// o canteiro: no meio do canto, na diagonal
			double dc = (this.calcada + PlantaDaMetropole.PRACA * Math.sqrt(2)) / 2 / Math.sqrt(2);
			int cu = su * (int) Math.round(dc + (povoados.dado(s, q, C_CANTEIRO) - 0.5) * 2);
			int cv = sv * (int) Math.round(dc + (povoados.dado(s, q + 4, C_CANTEIRO) - 0.5) * 2);
			if (povoados.dado(s, q + 8, C_CANTEIRO) < 0.85) {
				this.canteiro(povoados, q, this.cx + cu, this.cz + cv, reservas);
			}
			// os bancos: na beira do canto do lado da rotatória, virados para ela
			int bancos = povoados.dado(s, q, C_BANCO) < 0.3 ? 0 : povoados.dado(s, q + 4, C_BANCO) < 0.6 ? 1 : 2;
			double rb = this.calcada + 2;
			for (int b = 0; b < bancos; b++) {
				double a = Math.toRadians((su > 0 ? (sv > 0 ? 45 : -45) : (sv > 0 ? 135 : -135)) + (b == 0 ? -9 : 9));
				int u = (int) Math.round(rb * Math.cos(a));
				int v = (int) Math.round(rb * Math.sin(a));
				int x = this.cx + u;
				int z = this.cz + v;
				if (this.zona(x, z) != Zona.CANTO || this.ocupada(x, z) || perto(reservas, x, z, 1)) {
					continue;
				}
				int frente = rumo(-u, -v);
				boolean quebrado = povoados.dado(s, q * 2 + b, C_BANCO_QUEBRADO) < 0.35;
				int y = this.pe(x, z);
				this.por(x, z, new Faixa(y, y, Material.BANCO, frente + (quebrado ? 4 : 0)));
				this.objetos.add(new Objeto("banco", quebrado ? "quebrado" : "inteiro", x, y, z));
			}
			// as árvores mortas nas covas do calçamento (de 1 a 4; algumas só o toco)
			int arvores = 1 + (int) (povoados.dado(s, q, C_ARVORE_DO_CANTO) * 4);
			for (int a = 0; a < arvores; a++) {
				int u = su * (9 + (int) (povoados.dado(s, q * 8 + a, C_ARVORE_DO_CANTO) * (PlantaDaMetropole.PRACA - 10)));
				int v = sv * (9 + (int) (povoados.dado(s, q * 8 + a + 4, C_ARVORE_DO_CANTO) * (PlantaDaMetropole.PRACA - 10)));
				int x = this.cx + u;
				int z = this.cz + v;
				if (this.zona(x, z) != Zona.CANTO || Math.hypot(u, v) < this.calcada + 2.5 || perto(reservas, x, z, 1) || this.vizinhoOcupado(x, z)) {
					continue;
				}
				int y = this.pe(x, z);
				int alto = povoados.dado(s, q * 8 + a, C_ARVORE_DO_CANTO_ALTURA) < 0.25 ? 1
						: 2 + (int) (povoados.dado(s, q * 8 + a + 4, C_ARVORE_DO_CANTO_ALTURA) * 3);
				this.por(x, z, new Faixa(y - 1, y - 1, Material.SOLO, 0));
				this.por(x, z, new Faixa(y, y + alto - 1, Material.TRONCO, 1));
				this.objetos.add(new Objeto("arvore_do_canto", alto == 1 ? "toco" : "de_pe", x, y, z));
			}
			// o poste do canto: perto da quina de fora do quadrado
			if (povoados.dado(s, q, C_COM_POSTE_NO_CANTO) < 0.7) {
				int pu = su * (PlantaDaMetropole.PRACA - 2);
				int pv = sv * (PlantaDaMetropole.PRACA - 2);
				int x = this.cx + pu;
				int z = this.cz + pv;
				if (!perto(reservas, x, z, 1)) {
					this.poste(povoados, 8 + q, x, z, pu, pv, Zona.CANTO);
				}
			}
		}
	}

	/** O canteiro seco de 3 por 3 com o meio em (x, z): a mureta (com falhas), o chão do bioma e, às vezes, a árvore morta. */
	private void canteiro(Povoados povoados, int q, int x, int z, List<int[]> reservas) {
		int y = Integer.MIN_VALUE;
		for (int a = -1; a <= 1; a++) {
			for (int b = -1; b <= 1; b++) {
				if (this.zona(x + a, z + b) != Zona.CANTO || this.ocupada(x + a, z + b) || perto(reservas, x + a, z + b, 1)) {
					return;
				}
				int p = this.pe(x + a, z + b);
				if (y != Integer.MIN_VALUE && p != y) {
					return;
				}
				y = p;
			}
		}
		long s = this.semente;
		for (int a = -1; a <= 1; a++) {
			for (int b = -1; b <= 1; b++) {
				if (a == 0 && b == 0) {
					continue;
				}
				if (povoados.dado(s, q * 9 + (a + 1) * 3 + b + 1, C_CANTEIRO_FALHA) >= 0.15) {
					this.por(x + a, z + b, new Faixa(y, y, Material.CONCRETO_RACHADO, 0));
				} else {
					this.por(x + a, z + b, new Faixa(y, y, Material.LAJE_DE_ENTULHO, 0));
				}
			}
		}
		this.por(x, z, new Faixa(y - 1, y, Material.SOLO, 0));
		String estado = "seco";
		if (povoados.dado(s, q, C_CANTEIRO_ARVORE) < 0.6) {
			int alto = 2 + (int) (povoados.dado(s, q + 4, C_CANTEIRO_ARVORE) * 3);
			this.por(x, z, new Faixa(y + 1, y + alto, Material.TRONCO, 1));
			estado = "com_arvore";
		}
		this.objetos.add(new Objeto("canteiro", estado, x, y, z));
	}

	/** (x, z) fica a menos de 'folga' (ou dentro) de algum retângulo {x0, z0, x1, z1}? */
	static boolean perto(List<int[]> retangulos, int x, int z, int folga) {
		for (int[] r : retangulos) {
			if (x >= r[0] - folga && x <= r[2] + folga && z >= r[1] - folga && z <= r[3] + folga) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A base de uma placa em pé na coluna (x, z) da calçada de fora ou da ilha divisora (a Sinalizacao): {o y do pé, 1 se a
	 * laje de cima vira a sapata de concreto}. A mesma conta da Sinalizacao.base para a calçada da rua.
	 */
	public int[] baseDaPlaca(int x, int z) {
		Zona zona = this.zona(x, z);
		double alt = this.altura(x, z);
		int y = (int) Math.floor(alt);
		boolean meio = alt - y >= 0.5;
		if (zona == Zona.CALCADA && this.desgaste.ruido(x, z, 2.0, 14) < Leito.SEM_LAJE) {
			return new int[] {y + 1, 0};
		}
		return new int[] {y + 2, meio ? 0 : 1};
	}
}
