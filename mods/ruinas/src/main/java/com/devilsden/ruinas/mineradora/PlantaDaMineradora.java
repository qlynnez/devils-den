package com.devilsden.ruinas.mineradora;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.ObrasDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.mineradora.Mineradoras.Sitio;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.Cena;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.LugarDoCaminhao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Roteador;

/**
 * A PLANTA DE UMA MINERADORA (a decoração parte 3, a frente 1M, 18/10/2026; as fichas IN 27 a 31 e o minério de ferro empobrecido do dono),
 * feita uma vez a partir do sítio (Mineradoras) e guardada (MineradorasDoMundo). Conta pura, numa caixa local de u (ao longo da frente) e v
 * (o fundo: v = 0 é a portaria, virada para a cidade), girada para o mundo pela frente do sítio (o jeito da Colocada da indústria e do
 * aterro). De frente para trás:
 * <ul>
 * <li>a FAIXA DA ENTRADA (v &lt; ENTRADA): a portaria (a guarita e a cancela de tubo) no meio, a pista para dentro, a LINHA DE ESTACIONAMENTO
 * dos caminhões fora de estrada de frente para a leira (os veículos são do mod Carros, pelo lugaresDoCaminhao) e, na grande, o escritório;</li>
 * <li>a PRAÇA DE BRITAGEM: o BRITADOR primário (DesenhosDaMineradora.britador: o muro de arrimo, a moega, o corpo com os dois volantes, o
 * rompedor), o DECK em H + 6 atrás do muro e a rampa dele; na frente do britador, o ponto de transferência Q, de onde saem as duas CORREIAS
 * inclinadas (o trecho_de_correia a 22,5 graus, nos cavaletes de viga a cada 6) até as PILHAS cônicas de brita, de pó de pedra, de rachão ou
 * de minério (o talude de 1 em 1,5; a comida pela pá e a desmoronada); na grande, a oficina e mais 2 ou 3 pilhas soltas;</li>
 * <li>a CAVA em bancadas, a cava em poço que desce de H: 1 bancada na pequena (6 a 9 de alto), 3 ou 4 na grande (6 de alto); cada uma a
 * FACE quase de pé (o bloco da rocha com as meias-canas dos furos, em 2 colunas) e a BERMA de 4 a 6 com a leira na beira; a RAMPA reta de 7
 * de largura na diagonal de uma parede (de 1 em 5 a 1 em 9, cortada de um lado e aterrada do outro) até o fundo; o talude desabado (30%), a
 * pilha de desmonte no pé da face de trás, os matacões, a bacia seca (o lodo seco; nunca água) e o minério de ferro empobrecido em parte das
 * faces; e, onde o chão cru passa de H (a ENCOSTA), as bancadas de cima cortadas no morro, na faixa de trás e nas dos lados;</li>
 * <li>o ALAMBRADO em volta, o ACESSO de asfalto até a rodovia e a mistura voltando ao natural.</li>
 * </ul>
 * Sem água, sem fogo, sem palavra (os números da frota são do mod Carros), sem mob. Os sorteios: a semente do sítio, nos canais 2115 a 2149
 * (CANAIS). Todos os números são proposta do agente.
 */
public final class PlantaDaMineradora {
	/** O acesso de fora: 7 de asfalto e o talude dele (o do aterro). */
	public static final double MEIO_ACESSO = 3.5;
	public static final double TALUDE_DO_ACESSO = 6;
	public static final int FOLGA_DO_ACESSO = (int) Math.ceil(MEIO_ACESSO + TALUDE_DO_ACESSO) + 1;
	/** A faixa da entrada (a portaria, o estacionamento, o escritório). */
	static final int ENTRADA = 16;
	/** O britador: a frente da obra (a saída da correia) em v; o tamanho da obra; o deck e a rampa dele. */
	static final int V_DO_BRITADOR = 36;
	static final int LU_DO_BRITADOR = 13;
	static final int LV_DO_BRITADOR = 16;
	/** O deck fica de v local 11 a 15 da obra (atrás do muro), em H + ALTURA_DO_DECK; a rampa desce 1 a cada RAMPA_DO_DECK. */
	static final int V_DO_DECK = 11;
	public static final int ALTURA_DO_DECK = 6;
	static final int RAMPA_DO_DECK = 4;
	static final int COMPRIMENTO_DA_RAMPA_DO_DECK = ALTURA_DO_DECK * RAMPA_DO_DECK - RAMPA_DO_DECK;
	/** A cava: a frente em v, as faixas dos lados e a de trás (as bancadas de cima, na encosta). */
	static final int V_DA_CAVA = 82;
	static final int FAIXA_DOS_LADOS = 10;
	static final int FAIXA_DE_TRAS = 16;
	/** A face da bancada: a altura da bancada em FACE colunas (quase de pé: 1 de recuo a cada 3 ou 4). */
	static final int FACE = 2;
	/** A berma de 3 em H em volta da beira, antes das bancadas de cima (a encosta). */
	static final int BEIRA = 3;
	/** A meia largura da rampa da cava (7 de cascalho). */
	static final double MEIA_RAMPA = 3.5;
	/** O portão da frente: as colunas a até isto do meio ficam sem alambrado. */
	static final int MEIO_PORTAO = 4;
	/** O cone: 1 de subida a cada TALUDE_DA_PILHA de lado (o desmoronado, TALUDE_DESMORONADO). */
	static final double TALUDE_DA_PILHA = 1.5;
	static final double TALUDE_DESMORONADO = 2.6;
	/** A subida da correia inclinada por bloco (a tangente de 22,5 graus: o giro do modelo) e o meio dela no bloco de saída, em px. */
	public static final double SUBIDA_DA_CORREIA = Math.tan(Math.toRadians(22.5));
	static final double MEIO_DA_SAIDA = 9;
	/** Um cavalete de viga a cada isto de correia. */
	static final int PASSO_DOS_CAVALETES = 6;
	/** O caminhão fora de estrada na linha de estacionamento: a vaga de 7 de largura, o meio a 9 da cerca da frente. */
	static final int VAGA = 7;
	static final int U_DA_PRIMEIRA_VAGA = 6;
	/** O silo de expedição: o canto, a U_DO_SILO do ponto Q em u e em V_DO_SILO, do lado da rampa do deck. */
	static final int U_DO_SILO = 10;
	static final int V_DO_SILO = 60;
	/** A largura do silo de expedição (o DesenhosDaMineradora.silo). */
	static final int LU_DO_SILO = 5;

	// ----------------------------------------------------------------------------------------- os sorteios (canais 2115 a 2149)
	static final long C_BANCADAS = 2115;
	static final long C_ALTURA = 2116;
	static final long C_BERMA = 2117;
	static final long C_RAMPA = 2118;
	static final long C_PILHA = 2119;
	static final long C_CORREIA = 2120;
	static final long C_DESABADO = 2121;
	static final long C_MINERIO = 2122;
	static final long C_CAMINHAO = 2123;
	static final long C_BACIA = 2124;
	static final long C_DESMONTE = 2125;
	static final long C_OBRAS = 2126;
	static final long C_FROTA = 2127;
	static final long C_SOLTAS = 2128;
	/** O arranjo (o conserto da onda 1, 25/10/2026): o espelho (k 0), a troca da britagem (k 1) e o giro da cava (k 2). */
	static final long C_ARRANJO = 2129;
	/** As chances do arranjo (proposta do agente): cada um dos três em metade das minas, sorteados à parte (8 arranjos, mais o lado da rampa). */
	static final double CHANCE_DO_ESPELHO = 0.5;
	static final double CHANCE_DA_TROCA = 0.5;
	static final double CHANCE_DO_GIRO = 0.5;
	/** Os ruídos de coluna (o dado nas coordenadas, sem sal). */
	static final long R_PATIO = 2140;
	static final long R_RACHADO = 2141;
	static final long R_LEIRA = 2142;
	static final long R_MATACAO = 2143;
	static final long R_MATO = 2144;
	static final long R_FACE = 2145;
	static final long R_BURACO = 2146;
	static final long R_CAVA = 2147;
	/** Os pares (sal, canal) do desenho; nenhum se repete com os do sítio nem com os de outra conta (MineradorasTest). */
	public static final long[][] CANAIS = {{Mineradoras.SAL_MINERADORA, C_BANCADAS}, {Mineradoras.SAL_MINERADORA, C_ALTURA},
			{Mineradoras.SAL_MINERADORA, C_BERMA}, {Mineradoras.SAL_MINERADORA, C_RAMPA}, {Mineradoras.SAL_MINERADORA, C_PILHA},
			{Mineradoras.SAL_MINERADORA, C_CORREIA}, {Mineradoras.SAL_MINERADORA, C_DESABADO}, {Mineradoras.SAL_MINERADORA, C_MINERIO},
			{Mineradoras.SAL_MINERADORA, C_CAMINHAO}, {Mineradoras.SAL_MINERADORA, C_BACIA}, {Mineradoras.SAL_MINERADORA, C_DESMONTE},
			{Mineradoras.SAL_MINERADORA, C_OBRAS}, {Mineradoras.SAL_MINERADORA, C_FROTA}, {Mineradoras.SAL_MINERADORA, C_SOLTAS},
			{Mineradoras.SAL_MINERADORA, C_ARRANJO}, {0, R_PATIO},
			{0, R_RACHADO}, {0, R_LEIRA}, {0, R_MATACAO}, {0, R_MATO}, {0, R_FACE}, {0, R_BURACO}, {0, R_CAVA}};

	/** O que a coluna é. */
	public enum Chao {
		FORA, MISTURA, ACESSO, TALUDE, CERCA, PATIO, PISTA, ESTACIONAMENTO, ESTRADA, DECK, RAMPA_DO_DECK, PILHA, CAVA, RAMPA, BANCADA
	}

	/** O material da pilha (o bloco de cima e o de dentro). */
	public enum Monte {
		BRITA, PO_DE_PEDRA, RACHAO, MINERIO
	}

	/**
	 * Uma pilha cônica: o meio local (u, v), a base (o y do chão em que ela nasce), a altura, o talude, o material, o lado comido pela pá (−1
	 * nenhum; 0 a 3 o rumo local do corte, a parede de pé a 'corte' do meio) e se a correia a alimenta.
	 */
	public record Pilha(double u, double v, int base, double altura, double talude, Monte monte, int ladoComido, double corte, boolean daCorreia) {
		/** A altura do cone (acima da base) na coluna local (u, v): 0 fora dele. */
		double em(int cu, int cv) {
			double du = cu + 0.5 - this.u;
			double dv = cv + 0.5 - this.v;
			if (this.ladoComido >= 0) {
				double[] n = {0, -1, 1, 0, 0, 1, -1, 0};
				if (du * n[this.ladoComido * 2] + dv * n[this.ladoComido * 2 + 1] > this.corte) {
					return 0;
				}
			}
			return Math.max(0, this.altura - Math.hypot(du, dv) / this.talude);
		}

		double raio() {
			return this.altura * this.talude;
		}
	}

	/** Um bloco de correia no mundo: a posição, o rumo para onde a linha sobe (0 norte, 1 leste, 2 sul, 3 oeste), o nível (0 plano) e o estado. */
	public record BlocoDeCorreia(int x, int y, int z, int sobe, int nivel, TrechoDeCorreia.Estado estado) {
	}

	/** Um cavalete: a coluna e o y de cima (a viga vai do chão até ele). */
	public record Cavalete(int x, int z, int y1) {
	}

	/**
	 * Um marco para a câmera do dev: o nome (a cena), o ponto {x, z}, o y e a FRENTE (o yaw do lado aberto do marco: o /dd mineradora ir põe a
	 * câmera para lá na vista "frente" e olha de volta para o marco; na vista "cima", é o yaw da tela). As frentes: o meio, o britador, as
	 * pilhas, a correia e a cava para o lado da cidade; a portaria, a moega, o silo e o estacionamento para o fundo (o pátio); a oficina para
	 * o portão; a rampa, as faces com o minério e o desabado para dentro da cava (a câmera fica no ar, nunca dentro da rocha: o
	 * PlantaDaMineradoraTest.asCamerasDoRoteiroFicamNoAr).
	 */
	public record Marco(String nome, double x, double z, double y, float rumo) {
	}

	private final Sitio sitio;
	private final double[] acesso;
	private final int w;
	private final int d;
	private final int h;
	/** As bancadas (n), a altura de cada uma (a), a berma (b) e o passo (p = FACE + b). */
	private final int n;
	private final int a;
	private final int b;
	private final int p;
	/** A cava, local inclusiva. */
	private final int cu0;
	private final int cu1;
	private final int cv0;
	private final int cv1;
	/** A rampa da cava: o lado (+1 a parede de u menor, −1 a de u maior), a grade (colunas por bloco de descida) e o comprimento. */
	private final int sentido;
	private final double grade;
	private final int tMax;
	/** O britador: o canto local da obra e o ponto de transferência Q. */
	private final int bu0;
	private final int qu;
	private final int qv;
	/** O talude desabado: a bancada, o lado (0 a frente, 1 o u maior, 2 o fundo, 3 o u menor), o começo e o comprimento ao longo dele; −1 sem. */
	private final int desJ;
	private final int desLado;
	private final int desDe;
	private final int desAte;
	/** O minério em cada face (a bancada e o lado). */
	private final boolean[][] minerioNaFace;
	/** A bacia seca do fundo: o meio local e o raio (0 sem). */
	private final double baciaU;
	private final double baciaV;
	private final double baciaR;
	private final List<Pilha> pilhas = new ArrayList<>();
	private final List<BlocoDeCorreia> correias = new ArrayList<>();
	private final List<Cavalete> cavaletes = new ArrayList<>();
	private final List<Colocada> obras = new ArrayList<>();
	private final List<LugarDoCaminhao> lugares = new ArrayList<>();
	private final List<Marco> marcos = new ArrayList<>();
	private final int vagas;
	private final boolean matacaoNaMoega;
	private final boolean silo;
	private final String forma;
	/**
	 * O ARRANJO (o conserto da onda 1 da decoração parte 3, 25/10/2026; o pedido do dono: "a planta da mineradora varia de uma mina para
	 * outra", espelhar e girar a cava, trocar o lugar do britador e das pilhas; até ali toda mina saía com o mesmo arranjo). Cada um em metade
	 * das minas, pela semente da mina (o canal C_ARRANJO), à parte:
	 * <ul>
	 * <li>o ESPELHO: a planta inteira espelhada no eixo da portaria (o meio da frente, por onde o acesso chega): o estacionamento, a oficina, a
	 * britagem, a cava; só a conta de local para o mundo muda (mundoDaColuna, local, mundo, yaw e rumo), e as obras ficam no lugar espelhado,
	 * de pé como sempre (a Colocada só gira);</li>
	 * <li>a TROCA: a britagem (o britador com o deck e a rampa dele, as correias, as pilhas, o silo de expedição e as pilhas soltas da grande)
	 * do outro lado da pista, espelhada ali (a pilha de pó de pedra e a de brita trocam de lado), e o estacionamento e a oficina onde estavam;</li>
	 * <li>o GIRO da cava: a rampa ao longo da parede da FRENTE (do canto da boca para o outro lado), e não da parede do lado; a boca fica no
	 * mesmo canto, e a estrada de mina chega nela como antes. As bancadas que cabem contam o comprimento ao longo da rampa.</li>
	 * </ul>
	 * Na regra de antes (RegraDoArranjo, só as provas), nenhum dos três: a mina de 18/10/2026, exata (a digital do PlantaDaMineradoraTest).
	 */
	private final boolean espelho;
	private final boolean troca;
	private final boolean girada;

	private PlantaDaMineradora(Sitio s, double[] acesso, Povoados povoados) {
		this.sitio = s;
		this.acesso = acesso;
		this.w = s.largura();
		this.d = s.fundo();
		this.h = s.altura();
		long semente = s.semente();
		boolean deAntes = RegraDoArranjo.antes();
		this.espelho = !deAntes && povoados.dado(semente, 0, C_ARRANJO) < CHANCE_DO_ESPELHO;
		this.troca = !deAntes && povoados.dado(semente, 1, C_ARRANJO) < CHANCE_DA_TROCA;
		this.girada = !deAntes && povoados.dado(semente, 2, C_ARRANJO) < CHANCE_DO_GIRO;
		// a cava: as bancadas que cabem (a rampa reta de 1 em 5 a 1 em 9 e o fundo de 12), pelo comprimento AO LONGO da rampa (girada: a largura)
		this.cu0 = FAIXA_DOS_LADOS;
		this.cu1 = this.w - 1 - FAIXA_DOS_LADOS;
		this.cv0 = V_DA_CAVA;
		this.cv1 = this.d - 1 - FAIXA_DE_TRAS;
		int comprimento = this.girada ? this.cu1 - this.cu0 + 1 : this.cv1 - this.cv0 + 1;
		int largura = this.girada ? this.cv1 - this.cv0 + 1 : this.cu1 - this.cu0 + 1;
		int bancadas = s.grande() ? (povoados.dado(semente, 0, C_BANCADAS) < 0.5 ? 4 : 3) : 1;
		this.a = s.grande() ? 6 : 6 + (int) (povoados.dado(semente, 0, C_ALTURA) * 4);
		this.b = 4 + (int) (povoados.dado(semente, 0, C_BERMA) * 3);
		this.p = FACE + this.b;
		while (bancadas > 1 && ((comprimento - bancadas * this.p - 12) / (double) (bancadas * this.a) < 5 || largura < 2 * bancadas * this.p + 16)) {
			bancadas--;
		}
		this.n = bancadas;
		this.grade = Math.max(5, Math.min(9, (comprimento - this.n * this.p - 12) / (double) (this.n * this.a)));
		this.tMax = (int) Math.ceil(this.grade * this.n * this.a);
		this.sentido = povoados.dado(semente, 0, C_RAMPA) < 0.5 ? 1 : -1;
		// o britador: a obra à direita da pista, a saída Q na frente dela (na troca, à esquerda: o lugar espelhado no eixo da portaria)
		int quDeAntes = this.w / 2 + (s.grande() ? 6 : 4);
		this.qu = this.troca ? this.w - 1 - quDeAntes : quDeAntes;
		this.qv = V_DO_BRITADOR - 1;
		this.bu0 = this.qu - LU_DO_BRITADOR / 2;
		// o talude desabado (30% das cavas), longe do lado da rampa (girada: a parede da frente)
		if (povoados.dado(semente, 0, C_DESABADO) < 0.3) {
			this.desJ = (int) (povoados.dado(semente, 1, C_DESABADO) * this.n);
			int[] lados = this.girada ? new int[] {1, 2, 3} : this.sentido > 0 ? new int[] {0, 1, 2} : new int[] {0, 2, 3};
			this.desLado = lados[(int) (povoados.dado(semente, 2, C_DESABADO) * 3)];
			int l = 6 + (int) (povoados.dado(semente, 3, C_DESABADO) * 10);
			// o comprimento da parede do lado (a frente e o fundo correm em u; os lados, em v)
			int lado = this.desLado == 0 || this.desLado == 2 ? this.cu1 - this.cu0 + 1 : this.cv1 - this.cv0 + 1;
			int folga = (this.desJ + 1) * this.p + 2;
			int livre = Math.max(1, lado - 2 * folga - l);
			this.desDe = folga + (int) (povoados.dado(semente, 4, C_DESABADO) * livre);
			this.desAte = this.desDe + l - 1;
		} else {
			this.desJ = -1;
			this.desLado = -1;
			this.desDe = 0;
			this.desAte = -1;
		}
		// o minério de ferro empobrecido em parte das faces (a proposta: 20 a 40% delas)
		this.minerioNaFace = new boolean[this.n][4];
		boolean algum = false;
		for (int j = 0; j < this.n; j++) {
			for (int lado = 0; lado < 4; lado++) {
				this.minerioNaFace[j][lado] = povoados.dado(semente, j * 4 + lado, C_MINERIO) < 0.3;
				algum |= this.minerioNaFace[j][lado];
			}
		}
		// a bacia seca no fundo (60%), longe da rampa
		int fundo = this.h - this.n * this.a;
		if (povoados.dado(semente, 0, C_BACIA) < 0.6) {
			this.baciaR = 3.5 + povoados.dado(semente, 1, C_BACIA) * 3;
			this.baciaU = this.sentido > 0 ? this.cu1 - this.n * this.p - this.baciaR - 4 : this.cu0 + this.n * this.p + this.baciaR + 4;
			this.baciaV = this.cv1 - this.n * this.p - this.baciaR - 4;
		} else {
			this.baciaR = 0;
			this.baciaU = 0;
			this.baciaV = 0;
		}
		this.pilhas(povoados, semente, algum, fundo);
		this.correias(povoados, semente);
		this.matacaoNaMoega = povoados.dado(semente, 0, C_OBRAS) < 0.4;
		this.silo = povoados.dado(semente, 1, C_OBRAS) < 0.25;
		this.obras(povoados, semente);
		// a linha de estacionamento: as 2 vagas da pequena cheias; 2 ou 3 das 4 da grande (o fora de estrada de 2 a 6 por mina, a lista 3.7)
		this.vagas = s.grande() ? 2 + (int) (povoados.dado(semente, 0, C_CAMINHAO) * 2) : 2;
		this.lugares(povoados, semente, fundo);
		this.forma = (s.grande() ? "grande" : "pequena") + "_" + this.n + "_bancadas_" + (this.encosta() ? "encosta" : "poco") + "_"
				+ Mineradoras.nomeDaRocha(s.rocha());
		this.marcos(fundo);
		if (com.devilsden.ruinas.industria.RegraDa3O.ativa()) {
			// a 3O da decoração parte 3 (31/10/2026): no fim, num sorteio próprio; as obras e os marcos de antes ficam na mesma ordem
			this.obras3O(povoados, fundo);
		}
	}

	/** A planta do sítio: o acesso é o primeiro candidato que não passa perto de 'lotesAEvitar' ({x0, z0, x1, z1}). */
	public static PlantaDaMineradora de(Sitio s, Povoados povoados, List<int[]> lotesAEvitar) {
		double[] escolhido = null;
		for (double[] a : s.acessos()) {
			boolean livre = true;
			for (int[] l : lotesAEvitar) {
				if (cruza(a, l, MEIO_ACESSO + TALUDE_DO_ACESSO)) {
					livre = false;
					break;
				}
			}
			if (livre) {
				escolhido = a;
				break;
			}
		}
		return new PlantaDaMineradora(s, escolhido, povoados);
	}

	// ============================================================================================ o giro (local e mundo)
	/** A coluna do mundo {x, z} da coluna local (u, v) (o jeito da Colocada: v = 0 na frente). */
	static int[] mundoDaColuna(Frente f, int x0, int z0, int w, int d, int u, int v) {
		return switch (f) {
			case NORTE -> new int[] {x0 + u, z0 + v};
			case LESTE -> new int[] {x0 + d - 1 - v, z0 + u};
			case SUL -> new int[] {x0 + w - 1 - u, z0 + d - 1 - v};
			case OESTE -> new int[] {x0 + v, z0 + w - 1 - u};
		};
	}

	/** A coluna local {u, v} da coluna do mundo (x, z). */
	static int[] local(Frente f, int x0, int z0, int w, int d, int x, int z) {
		int dx = x - x0;
		int dz = z - z0;
		return switch (f) {
			case NORTE -> new int[] {dx, dz};
			case LESTE -> new int[] {dz, d - 1 - dx};
			case SUL -> new int[] {w - 1 - dx, d - 1 - dz};
			case OESTE -> new int[] {w - 1 - dz, dx};
		};
	}

	/** O ponto contínuo do mundo {x, z} do ponto local (u, v) contínuo. */
	static double[] mundo(Frente f, int x0, int z0, int w, int d, double u, double v) {
		return switch (f) {
			case NORTE -> new double[] {x0 + u, z0 + v};
			case LESTE -> new double[] {x0 + (d - v), z0 + u};
			case SUL -> new double[] {x0 + (w - u), z0 + (d - v)};
			case OESTE -> new double[] {x0 + v, z0 + (w - u)};
		};
	}

	/** A direção do mundo {dx, dz} da direção local (du, dv). */
	static double[] direcao(Frente f, double du, double dv) {
		return switch (f) {
			case NORTE -> new double[] {du, dv};
			case LESTE -> new double[] {-dv, du};
			case SUL -> new double[] {-du, -dv};
			case OESTE -> new double[] {dv, -du};
		};
	}

	/** O rumo do mundo (0 norte, 1 leste, 2 sul, 3 oeste) do rumo local (0 −v, 1 +u, 2 +v, 3 −u). */
	int rumo(int local) {
		int voltas = switch (this.sitio.frente()) {
			case NORTE -> 0;
			case LESTE -> 1;
			case SUL -> 2;
			case OESTE -> 3;
		};
		// o espelho troca o +u e o −u (o rumo 1 e o 3)
		int l = this.espelho && (local & 1) == 1 ? local ^ 2 : local;
		return (l + voltas) & 3;
	}

	// O ESPELHO (o arranjo, 25/10/2026): a coluna local u vai para w − 1 − u (o ponto contínuo, para w − u) antes do giro da frente; o eixo é o
	// meio da portaria (u = w/2), por onde o acesso chega. Só estas quatro contas (e o rumo) sabem do espelho: o desenho todo é local.
	int[] local(int x, int z) {
		int[] uv = local(this.sitio.frente(), this.sitio.x0(), this.sitio.z0(), this.w, this.d, x, z);
		if (this.espelho) {
			uv[0] = this.w - 1 - uv[0];
		}
		return uv;
	}

	int[] mundoDaColuna(int u, int v) {
		return mundoDaColuna(this.sitio.frente(), this.sitio.x0(), this.sitio.z0(), this.w, this.d, this.espelho ? this.w - 1 - u : u, v);
	}

	private double[] mundo(double u, double v) {
		return mundo(this.sitio.frente(), this.sitio.x0(), this.sitio.z0(), this.w, this.d, this.espelho ? this.w - u : u, v);
	}

	/** O yaw do jogo (0 sul, 90 oeste) da direção local (du, dv). */
	float yaw(double du, double dv) {
		double[] m = direcao(this.sitio.frente(), this.espelho ? -du : du, dv);
		return (float) Math.toDegrees(Math.atan2(-m[0], m[1]));
	}

	/** A Colocada de uma obra local com o canto (u0, v0), girada com o sítio, no chão y0. */
	private Colocada colocar(com.devilsden.ruinas.industria.Obra.Pronta obra, int u0, int v0, int y0) {
		int[] p0 = this.mundoDaColuna(u0, v0);
		int[] p1 = this.mundoDaColuna(u0 + obra.lu() - 1, v0 + obra.lv() - 1);
		return new Colocada(obra, Math.min(p0[0], p1[0]), Math.min(p0[1], p1[1]), y0, this.sitio.frente());
	}

	// ============================================================================================ o desenho
	private boolean naCava(int u, int v) {
		return u >= this.cu0 && u <= this.cu1 && v >= this.cv0 && v <= this.cv1;
	}

	/** A distância de (u, v) à borda da cava, para dentro (a menor das quatro paredes). */
	private int dentro(int u, int v) {
		return Math.min(Math.min(u - this.cu0, this.cu1 - u), Math.min(v - this.cv0, this.cv1 - v));
	}

	/** A parede mais perto de (u, v) dentro da cava: 0 a frente (v menor), 1 o u maior, 2 o fundo, 3 o u menor. */
	private int ladoDaParede(int u, int v) {
		int[] dd = {v - this.cv0, this.cu1 - u, this.cv1 - v, u - this.cu0};
		int lado = 0;
		for (int i = 1; i < 4; i++) {
			if (dd[i] < dd[lado]) {
				lado = i;
			}
		}
		return lado;
	}

	/** O perfil das bancadas a 'e' colunas da borda da cava (e ≥ 0): a face de 2 colunas e a berma; o fundo em H − n·a. */
	int perfil(int e) {
		int j = e / this.p;
		int r = e % this.p;
		if (j >= this.n) {
			return this.h - this.n * this.a;
		}
		if (r < FACE) {
			return this.h - j * this.a - (int) Math.round(this.a * (r + 1) / (double) FACE);
		}
		return this.h - (j + 1) * this.a;
	}

	/** As bancadas de cima (a encosta), a 'eo' colunas para fora da cava: a beira de 3 em H, depois a face e a berma subindo. */
	int acima(int eo) {
		int dd = eo - 1 - BEIRA;
		if (dd < 0) {
			return 0;
		}
		int j = dd / this.p;
		int r = dd % this.p;
		if (r < FACE) {
			return j * this.a + (int) Math.round(this.a * (r + 1) / (double) FACE);
		}
		return (j + 1) * this.a;
	}

	/** O topo da faixa das bancadas de cima: o morro cortado em degraus onde o chão cru passa de H; senão, H. */
	private int bancada(int u, int v, int natural) {
		return natural > this.h ? Math.min(natural, this.h + this.acima(this.foraDaCava(u, v))) : this.h;
	}

	/**
	 * A base da mistura na coluna de fora (x, z): o topo da coluna da borda do núcleo mais perto (H, ou o degrau da encosta na faixa de trás e
	 * dos lados: a mistura sobe do degrau, e não de H, sem a vala junto da cerca).
	 */
	private int baseDaMistura(int x, int z, int natural) {
		Sitio s = this.sitio;
		int[] uv = this.local(Math.max(s.x0(), Math.min(s.x1(), x)), Math.max(s.z0(), Math.min(s.z1(), z)));
		return this.foraDaCava(uv[0], uv[1]) >= 0 ? this.bancada(uv[0], uv[1], natural) : this.h;
	}

	/** A coluna é da faixa das bancadas de cima (a encosta: os lados e o fundo, do lado de fora da cava)? A distância para fora, ou −1. */
	private int foraDaCava(int u, int v) {
		if (v < this.cv0 || this.naCava(u, v)) {
			return -1;
		}
		int du = u < this.cu0 ? this.cu0 - u : u > this.cu1 ? u - this.cu1 : 0;
		int dv = v > this.cv1 ? v - this.cv1 : 0;
		return Math.max(du, dv);
	}

	/**
	 * O t da rampa (a distância ao longo dela, do começo junto da boca), ou −1 fora do comprimento: em v a partir da frente da cava (a rampa na
	 * parede do lado); girada, em u a partir da parede do canto da boca (a rampa na parede da frente).
	 */
	private int tDaRampa(int u, int v) {
		int t = this.girada ? this.doCantoDaRampa(u) : v - this.cv0;
		return t < 0 || t > this.tMax ? -1 : t;
	}

	/** A distância de (u, v) à parede da rampa: a do lado (a de u do canto da boca); girada, a da frente. */
	private int eDaRampa(int u, int v) {
		return this.girada ? v - this.cv0 : this.doCantoDaRampa(u);
	}

	/** A distância de u à parede de u do canto da boca da rampa (a boca fica nesse canto da frente nas duas orientações). */
	private int doCantoDaRampa(int u) {
		return this.sentido > 0 ? u - this.cu0 : this.cu1 - u;
	}

	/** O meio da rampa (a distância da parede) no t: ela desce e entra na cava junto com as bancadas. */
	private double centroDaRampa(int t) {
		return MEIA_RAMPA + (this.p / (double) this.a) * (t / this.grade);
	}

	private int alturaDaRampa(int t) {
		return this.h - Math.min(this.n * this.a, (int) Math.floor(t / this.grade));
	}

	private boolean naRampa(int u, int v) {
		int t = this.tDaRampa(u, v);
		return t >= 0 && Math.abs(this.eDaRampa(u, v) + 0.5 - this.centroDaRampa(t)) <= MEIA_RAMPA;
	}

	/** O trecho desabado: a coluna (u, v) cai nele? A distância r dentro da bancada dele, ou −1. */
	private int noDesabado(int u, int v) {
		if (this.desJ < 0) {
			return -1;
		}
		int[] dd = {v - this.cv0, this.cu1 - u, this.cv1 - v, u - this.cu0};
		int e = dd[this.desLado];
		int ao = this.desLado == 0 || this.desLado == 2 ? u - this.cu0 : v - this.cv0;
		int r = e - this.desJ * this.p;
		if (r < 0 || r >= this.p || ao < this.desDe || ao > this.desAte || this.ladoDaParede(u, v) != this.desLado) {
			return -1;
		}
		return r;
	}

	/** O y do topo dentro da cava (a bancada, o desabado, a bacia, a pilha de desmonte, a rampa e o corte e o aterro dela). */
	private int alvoNaCava(int u, int v) {
		int e = this.dentro(u, v);
		int base = this.perfil(e);
		int r = this.noDesabado(u, v);
		if (r >= 0) {
			base = Math.max(base, this.h - this.desJ * this.a - (r + 1));
		}
		if (e >= this.n * this.p && this.baciaR > 0 && Math.hypot(u + 0.5 - this.baciaU, v + 0.5 - this.baciaV) <= this.baciaR) {
			base -= 1;
		}
		for (Pilha pl : this.pilhas) {
			if (pl.base() < this.h) {
				double em = pl.em(u, v);
				if (em >= 1) {
					base = Math.max(base, pl.base() + (int) Math.floor(em));
				}
			}
		}
		int t = this.tDaRampa(u, v);
		if (t >= 0) {
			double fora = this.eDaRampa(u, v) + 0.5 - this.centroDaRampa(t);
			int hr = this.alturaDaRampa(t);
			if (Math.abs(fora) <= MEIA_RAMPA) {
				return hr;
			}
			if (fora < -MEIA_RAMPA) {
				return Math.min(base, hr + (int) Math.ceil(-MEIA_RAMPA - fora));
			}
			return Math.max(base, hr - (int) Math.ceil(fora - MEIA_RAMPA));
		}
		return base;
	}

	private boolean noDeck(int u, int v) {
		return u >= this.bu0 && u < this.bu0 + LU_DO_BRITADOR && v >= V_DO_BRITADOR + V_DO_DECK && v < V_DO_BRITADOR + LV_DO_BRITADOR;
	}

	/** O t da rampa do deck (0 junto do deck), ou −1. */
	private int naRampaDoDeck(int u, int v) {
		int t = v - (V_DO_BRITADOR + LV_DO_BRITADOR);
		return u >= this.bu0 && u < this.bu0 + LU_DO_BRITADOR && t >= 0 && t < COMPRIMENTO_DA_RAMPA_DO_DECK ? t : -1;
	}

	private boolean naObraDoBritador(int u, int v) {
		return u >= this.bu0 && u < this.bu0 + LU_DO_BRITADOR && v >= V_DO_BRITADOR && v < V_DO_BRITADOR + LV_DO_BRITADOR;
	}

	private boolean noEstacionamento(int u, int v) {
		return u >= U_DA_PRIMEIRA_VAGA && u < U_DA_PRIMEIRA_VAGA + VAGA * this.vagasMaximas() && v >= 3 && v <= 14;
	}

	private int vagasMaximas() {
		return this.sitio.grande() ? 4 : 2;
	}

	/** A estrada de mina: da boca da rampa da cava até o pé da rampa do deck, na frente da cava. */
	private boolean naEstrada(int u, int v) {
		if (v < this.cv0 - 8 || v > this.cv0 - 4) {
			return false;
		}
		int ur = this.sentido > 0 ? this.cu0 + 3 : this.cu1 - 3;
		return u >= Math.min(ur, this.qu) - 4 && u <= Math.max(ur, this.qu) + 4;
	}

	private boolean naPista(int u, int v) {
		return Math.abs(u - this.w / 2) <= 3 && v >= 0 && v < ENTRADA;
	}

	private boolean naCerca(int u, int v) {
		boolean borda = u == 0 || u == this.w - 1 || v == 0 || v == this.d - 1;
		return borda && !(v == 0 && Math.abs(u - this.w / 2) <= MEIO_PORTAO);
	}

	/** A altura da pilha mais alta na coluna local (acima do chão da pilha), com a pilha; null fora de todas. */
	private Object[] pilhaEm(int u, int v) {
		Pilha melhor = null;
		double alto = 0;
		for (Pilha pl : this.pilhas) {
			if (pl.base() != this.h) {
				continue;
			}
			double em = pl.em(u, v);
			if (em > alto) {
				alto = em;
				melhor = pl;
			}
		}
		return melhor == null ? null : new Object[] {melhor, alto};
	}

	/** O que a coluna é. */
	public Chao chao(int x, int z) {
		if (this.sitio.noNucleo(x, z)) {
			int[] uv = this.local(x, z);
			return this.chaoLocal(uv[0], uv[1]);
		}
		double dAc = this.distanciaAoAcesso(x + 0.5, z + 0.5);
		if (dAc <= MEIO_ACESSO) {
			return Chao.ACESSO;
		}
		if (dAc <= MEIO_ACESSO + TALUDE_DO_ACESSO) {
			return Chao.TALUDE;
		}
		if (this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5) <= Mineradoras.MISTURA) {
			return Chao.MISTURA;
		}
		return Chao.FORA;
	}

	Chao chaoLocal(int u, int v) {
		if (this.naCerca(u, v)) {
			return Chao.CERCA;
		}
		if (this.naCava(u, v)) {
			return this.naRampa(u, v) ? Chao.RAMPA : Chao.CAVA;
		}
		if (this.foraDaCava(u, v) >= 0) {
			return Chao.BANCADA;
		}
		if (this.noDeck(u, v)) {
			return Chao.DECK;
		}
		if (this.naRampaDoDeck(u, v) >= 0) {
			return Chao.RAMPA_DO_DECK;
		}
		Object[] pl = this.pilhaEm(u, v);
		if (pl != null && (double) pl[1] >= 1.0 / 8) {
			return Chao.PILHA;
		}
		if (this.noEstacionamento(u, v)) {
			return Chao.ESTACIONAMENTO;
		}
		if (this.naPista(u, v)) {
			return Chao.PISTA;
		}
		return this.naEstrada(u, v) ? Chao.ESTRADA : Chao.PATIO;
	}

	/** O y do topo do chão da coluna, dado o natural. */
	public int alvo(int x, int z, int natural) {
		Chao c = this.chao(x, z);
		switch (c) {
			case FORA -> {
				return natural;
			}
			case ACESSO -> {
				return this.alturaDoAcesso(x + 0.5, z + 0.5);
			}
			case TALUDE -> {
				double dAc = this.distanciaAoAcesso(x + 0.5, z + 0.5);
				double t = suave((dAc - MEIO_ACESSO) / TALUDE_DO_ACESSO);
				int base = this.alturaDoAcesso(x + 0.5, z + 0.5);
				double fora = this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5);
				int alvoDaMistura = fora <= Mineradoras.MISTURA ? this.misturado(fora, natural, this.baseDaMistura(x, z, natural)) : natural;
				return (int) Math.round(base + (alvoDaMistura - base) * t);
			}
			case MISTURA -> {
				return this.misturado(this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5), natural, this.baseDaMistura(x, z, natural));
			}
			default -> {
				int[] uv = this.local(x, z);
				return this.alvoLocal(uv[0], uv[1], c, natural);
			}
		}
	}

	/** O y do topo na coluna local do núcleo. */
	int alvoLocal(int u, int v, Chao c, int natural) {
		switch (c) {
			case CAVA, RAMPA -> {
				return this.alvoNaCava(u, v);
			}
			case BANCADA -> {
				return this.bancada(u, v, natural);
			}
			case CERCA -> {
				return this.foraDaCava(u, v) >= 0 ? this.bancada(u, v, natural) : this.h;
			}
			case DECK -> {
				return this.h + ALTURA_DO_DECK;
			}
			case RAMPA_DO_DECK -> {
				return this.h + ALTURA_DO_DECK - 1 - this.naRampaDoDeck(u, v) / RAMPA_DO_DECK;
			}
			case PILHA -> {
				Object[] pl = this.pilhaEm(u, v);
				return this.h + (int) Math.floor((double) pl[1]);
			}
			default -> {
				return this.h;
			}
		}
	}

	/** A pilha da coluna (o material e as camadas de 1 a 8 do bloco de cima, 0 o bloco cheio), ou null. Só as pilhas do pátio. */
	public Object[] topoDaPilha(int x, int z) {
		if (!this.sitio.noNucleo(x, z)) {
			return null;
		}
		int[] uv = this.local(x, z);
		Object[] pl = this.pilhaEm(uv[0], uv[1]);
		if (pl == null || (double) pl[1] < 1.0 / 8) {
			return null;
		}
		double alto = (double) pl[1];
		int camadas = (int) Math.round((alto - Math.floor(alto)) * 8);
		return new Object[] {((Pilha) pl[0]).monte(), camadas};
	}

	/** O material da pilha de desmonte da cava na coluna, ou null (o rachão em volta do pé da face). */
	public Monte monteNaCava(int x, int z) {
		if (!this.sitio.noNucleo(x, z)) {
			return null;
		}
		int[] uv = this.local(x, z);
		for (Pilha pl : this.pilhas) {
			if (pl.base() < this.h && pl.em(uv[0], uv[1]) >= 1) {
				return pl.monte();
			}
		}
		return null;
	}

	/** A coluna é da face de uma bancada (as 2 colunas de pé) e qual: {a bancada, o lado}; null se não. */
	public int[] face(int x, int z) {
		if (!this.sitio.noNucleo(x, z)) {
			return null;
		}
		int[] uv = this.local(x, z);
		if (!this.naCava(uv[0], uv[1]) || this.naRampa(uv[0], uv[1])) {
			return null;
		}
		int e = this.dentro(uv[0], uv[1]);
		int j = e / this.p;
		if (j >= this.n || e % this.p >= FACE || this.noDesabado(uv[0], uv[1]) >= 0) {
			return null;
		}
		return new int[] {j, this.ladoDaParede(uv[0], uv[1])};
	}

	/** O minério de ferro empobrecido nesta face (a bancada e o lado)? */
	public boolean minerioNaFace(int j, int lado) {
		return j >= 0 && j < this.n && this.minerioNaFace[j][lado];
	}

	/** A coluna do trecho desabado (o rachão e a terra por cima)? */
	public boolean desabado(int x, int z) {
		if (!this.sitio.noNucleo(x, z)) {
			return false;
		}
		int[] uv = this.local(x, z);
		return this.naCava(uv[0], uv[1]) && this.noDesabado(uv[0], uv[1]) >= 0;
	}

	/** A coluna da bacia seca do fundo (o lodo seco por cima)? */
	public boolean bacia(int x, int z) {
		if (this.baciaR <= 0 || !this.sitio.noNucleo(x, z)) {
			return false;
		}
		int[] uv = this.local(x, z);
		return this.naCava(uv[0], uv[1]) && this.dentro(uv[0], uv[1]) >= this.n * this.p
				&& Math.hypot(uv[0] + 0.5 - this.baciaU, uv[1] + 0.5 - this.baciaV) <= this.baciaR;
	}

	/** A coluna é a berma de alguma bancada (não a face nem o fundo)? */
	private boolean naBerma(int u, int v) {
		if (!this.naCava(u, v) || this.naRampa(u, v)) {
			return false;
		}
		int e = this.dentro(u, v);
		return e / this.p < this.n - 1 && e % this.p >= FACE;
	}

	/**
	 * A LEIRA de segurança em cima da coluna (o cordão de cascalho e rachão), a altura (0 nada): na beira da cava (do lado do pátio, 2
	 * colunas), na beira de cada berma (a coluna junto da queda) e na beira de dentro da rampa; os buracos de erosão pelo ruído.
	 */
	public int leira(int x, int z, Povoados povo) {
		if (!this.sitio.noNucleo(x, z)) {
			return 0;
		}
		int[] uv = this.local(x, z);
		int u = uv[0];
		int v = uv[1];
		double ruido = ObrasDaIndustria.ruido(povo, x, z, 5, R_LEIRA);
		if (ruido < 0.22) {
			return 0;
		}
		if (!this.naCava(u, v)) {
			// a leira da linha de estacionamento: os caminhões de frente para ela
			if (v == 2 && u >= U_DA_PRIMEIRA_VAGA && u < U_DA_PRIMEIRA_VAGA + VAGA * this.vagas) {
				return 1;
			}
			// a beira da cava, do lado de fora (a frente: o pátio; os lados e o fundo: a faixa de fora), menos a boca da rampa
			boolean naBeira = u >= this.cu0 - 2 && u <= this.cu1 + 2 && v >= this.cv0 - 2 && v <= this.cv1 + 2 && !this.naCerca(u, v);
			if (!naBeira) {
				return 0;
			}
			int er = this.doCantoDaRampa(u);
			if (v < this.cv0 && er >= -1 && er <= 2 * MEIA_RAMPA + 1) {
				return 0;
			}
			return ruido > 0.62 ? 2 : 1;
		}
		if (this.naRampa(u, v)) {
			return 0;
		}
		int t = this.tDaRampa(u, v);
		if (t >= 0) {
			double fora = this.eDaRampa(u, v) + 0.5 - this.centroDaRampa(t);
			if (fora > MEIA_RAMPA && fora <= MEIA_RAMPA + 1) {
				return 1;
			}
			if (Math.abs(fora) <= MEIA_RAMPA + 3) {
				return 0;
			}
		}
		int e = this.dentro(u, v);
		return e / this.p < this.n - 1 && e % this.p == this.p - 1 && this.noDesabado(u, v) < 0 ? 1 : 0;
	}

	/** O matacão (o bloco de rocha solto) em cima da coluna: nas bermas e no fundo, poucos (de 0 a ~6 por bancada). */
	public boolean matacao(int x, int z, Povoados povo) {
		if (!this.sitio.noNucleo(x, z)) {
			return false;
		}
		int[] uv = this.local(x, z);
		int u = uv[0];
		int v = uv[1];
		if (!this.naCava(u, v) || this.naRampa(u, v) || this.bacia(x, z)) {
			return false;
		}
		int e = this.dentro(u, v);
		int r = e % this.p;
		boolean noFundo = e >= this.n * this.p;
		if (!noFundo && (r < FACE + 1 || r >= this.p - 1)) {
			return false;
		}
		int t = this.tDaRampa(u, v);
		if (t >= 0 && Math.abs(this.eDaRampa(u, v) + 0.5 - this.centroDaRampa(t)) <= MEIA_RAMPA + 3) {
			return false;
		}
		if (povo.dado(x, z, R_MATACAO) >= (noFundo ? 0.0015 : 0.0025)) {
			return false;
		}
		// nunca debaixo de um caminhão (o NaMineradora do mod Carros põe o veículo no lugar inteiro)
		for (LugarDoCaminhao l : this.lugares) {
			if (Math.abs(l.x() - x - 0.5) < 7 && Math.abs(l.z() - z - 0.5) < 7) {
				return false;
			}
		}
		return true;
	}

	/** O mato seco nas bermas velhas (a mina mais estragada tem mais). */
	public boolean mato(int x, int z, Povoados povo) {
		if (!this.sitio.noNucleo(x, z)) {
			return false;
		}
		int[] uv = this.local(x, z);
		return this.naBerma(uv[0], uv[1]) && povo.dado(x, z, R_MATO) < 0.03 * (1 - this.sitio.estado());
	}

	/**
	 * O ALAMBRADO na coluna da cerca: 0 nada (fora da cerca, ou o portão), 1 o mourão (nos cantos e a cada 4), 2 o painel correndo ao longo
	 * de x do mundo, 3 ao longo de z (o do aterro).
	 */
	public int alambrado(int x, int z) {
		if (!this.sitio.noNucleo(x, z)) {
			return 0;
		}
		int[] uv = this.local(x, z);
		int u = uv[0];
		int v = uv[1];
		if (!this.naCerca(u, v)) {
			return 0;
		}
		boolean aoLongoDeU = v == 0 || v == this.d - 1;
		boolean canto = (u == 0 || u == this.w - 1) && (v == 0 || v == this.d - 1);
		if (canto || Math.floorMod(aoLongoDeU ? u : v, 4) == 0) {
			return 1;
		}
		double[] dir = direcao(this.sitio.frente(), aoLongoDeU ? 1 : 0, aoLongoDeU ? 0 : 1);
		return Math.abs(dir[0]) > 0.5 ? 2 : 3;
	}

	// ============================================================================================ as pilhas e as correias
	/**
	 * As PILHAS: as duas das correias (a de −u e a de +u do ponto Q, de 22 a 30 de correia na pequena e 24 a 34 na grande: o pó de pedra e a
	 * brita; uma delas de minério se alguma face o tem, em 60%), as soltas da grande (2 ou 3, mais baixas, de rachão, brita ou pó) e a de
	 * desmonte no fundo da cava (o rachão no pé da face de trás). A comida pela pá em 30%, a desmoronada em 20%.
	 */
	private void pilhas(Povoados povoados, long semente, boolean algumMinerio, int fundo) {
		boolean deMinerio = algumMinerio && povoados.dado(semente, 0, C_PILHA) < 0.6;
		int[] lc = this.sitio.grande() ? new int[] {24, 34} : new int[] {22, 30};
		for (int i = 0; i < 2; i++) {
			int l = lc[0] + (int) (povoados.dado(semente, 1 + i, C_PILHA) * (lc[1] - lc[0] + 1));
			// a de pó de pedra para −u e a de brita para +u; na troca, espelhadas (o lado de cada uma também troca)
			int sinal = (i == 0 ? -1 : 1) * (this.troca ? -1 : 1);
			// o topo da correia: o meio do último bloco, em px acima do chão de H + 1
			double topo = MEIO_DA_SAIDA + 16 * SUBIDA_DA_CORREIA * (l - 1);
			int yUltimo = (int) Math.floor((topo - 4) / 16);
			double cUltimo = topo - 16 * yUltimo;
			double altura = yUltimo - (cUltimo < 8 ? 1 : 0);
			Monte m = i == 0 ? Monte.PO_DE_PEDRA : Monte.BRITA;
			if (deMinerio && i == 1) {
				m = Monte.MINERIO;
			}
			this.pilhas.add(this.cone(povoados, semente, 10 + i, this.qu + sinal * (l + 1) + 0.5, this.qv + 0.5, this.h, altura, m, true, sinal > 0 ? 3 : 1));
		}
		if (this.sitio.grande()) {
			int soltas = 2 + (povoados.dado(semente, 0, C_SOLTAS) < 0.5 ? 1 : 0);
			Monte[] ms = {Monte.RACHAO, Monte.BRITA, Monte.PO_DE_PEDRA};
			// entre a cerca e o britador, do lado de fora da britagem (na troca, o lugar espelhado no eixo da portaria)
			double livre = (this.troca ? this.w - 1 - this.qu : this.qu) - 10 - 8;
			for (int i = 0; i < soltas; i++) {
				double alt = 4 + povoados.dado(semente, 4 + i, C_SOLTAS) * 2.5;
				double u = 8 + livre * (i + 0.5) / soltas;
				u = this.troca ? this.w - u : u;
				Monte m = ms[(i + (int) (povoados.dado(semente, 8, C_SOLTAS) * 3)) % 3];
				this.pilhas.add(this.cone(povoados, semente, 20 + i, u, 60.5, this.h, alt, m, false, -1));
			}
		}
		// a pilha de desmonte: o rachão no pé da face de trás, no fundo (onde a última detonação parou)
		double du = (this.cu0 + this.cu1) / 2.0 + (povoados.dado(semente, 0, C_DESMONTE) - 0.5) * (this.cu1 - this.cu0 - 2 * this.n * this.p - 16);
		double alt = 3 + povoados.dado(semente, 1, C_DESMONTE) * 2.5;
		this.pilhas.add(new Pilha(du, this.cv1 - this.n * this.p + 0.5, fundo, alt, 1.2, Monte.RACHAO, -1, 0, false));
	}

	/** Um cone: a comida pela pá (30%, nunca do lado da correia) e a desmoronada (20%). */
	private Pilha cone(Povoados povoados, long semente, int k, double u, double v, int base, double altura, Monte m, boolean daCorreia, int ladoDaCorreia) {
		double talude = TALUDE_DA_PILHA;
		double alt = altura;
		if (povoados.dado(semente, k, C_PILHA) < 0.2) {
			talude = TALUDE_DESMORONADO;
			alt = altura * 0.7;
		}
		int lado = -1;
		double corte = 0;
		if (povoados.dado(semente, k + 64, C_PILHA) < 0.3) {
			lado = (int) (povoados.dado(semente, k + 128, C_PILHA) * 4);
			if (lado == ladoDaCorreia) {
				lado = (lado + 2) & 3;
			}
			corte = alt * talude * (0.15 + 0.35 * povoados.dado(semente, k + 192, C_PILHA));
		}
		return new Pilha(u, v, base, alt, talude, m, lado, corte, daCorreia);
	}

	/**
	 * As CORREIAS: o bloco plano em Q (a saída do britador) e as duas linhas inclinadas, de 22,5 graus (a SUBIDA_DA_CORREIA por bloco, o meio
	 * no nível de 1 px do modelo), até em cima do pico de cada pilha; os cavaletes de viga a cada 6 e no fim. O estado da linha: a inteira, o
	 * esqueleto (25%), a correia caída no chão embaixo (8%); na inteira, um bloco em 8 rasgado e um em 4 com a brita velha no V; a mina mais
	 * estragada tem mais esqueleto.
	 */
	private void correias(Povoados povoados, long semente) {
		int[] q = this.mundoDaColuna(this.qu, this.qv);
		int rumoSaida = this.rumo(0);
		this.correias.add(new BlocoDeCorreia(q[0], this.h + 1, q[1], rumoSaida, 0, TrechoDeCorreia.Estado.INTEIRA));
		double e = this.sitio.estado();
		for (int i = 0; i < 2; i++) {
			Pilha pl = this.pilhas.get(i);
			int sinal = (i == 0 ? -1 : 1) * (this.troca ? -1 : 1);
			int l = (int) Math.round(Math.abs(pl.u() - 0.5 - this.qu)) - 1;
			int sobe = this.rumo(sinal > 0 ? 1 : 3);
			double r = povoados.dado(semente, i, C_CORREIA);
			TrechoDeCorreia.Estado linha = r < 0.08 ? TrechoDeCorreia.Estado.NO_CHAO : r < 0.08 + 0.25 * (1.6 - e) ? TrechoDeCorreia.Estado.ESQUELETO
					: TrechoDeCorreia.Estado.INTEIRA;
			for (int k = 0; k < l; k++) {
				int u = this.qu + sinal * (k + 1);
				double meio = MEIO_DA_SAIDA + 16 * SUBIDA_DA_CORREIA * k;
				int dy = (int) Math.floor((meio - 4) / 16);
				int nivel = (int) Math.round(meio - 16 * dy) - 3;
				if (nivel > 16) {
					dy++;
					nivel = 1;
				}
				nivel = Math.max(1, nivel);
				TrechoDeCorreia.Estado est = linha == TrechoDeCorreia.Estado.NO_CHAO ? TrechoDeCorreia.Estado.ESQUELETO : linha;
				if (linha == TrechoDeCorreia.Estado.INTEIRA) {
					double rb = povoados.dado(semente, i * 256 + k, C_CORREIA);
					est = rb < 0.125 ? TrechoDeCorreia.Estado.RASGADA : rb < 0.375 ? TrechoDeCorreia.Estado.COM_BRITA : TrechoDeCorreia.Estado.INTEIRA;
				}
				int[] c = this.mundoDaColuna(u, this.qv);
				int y = this.h + 1 + dy;
				this.correias.add(new BlocoDeCorreia(c[0], y, c[1], sobe, nivel, est));
				int chao = this.h + (int) Math.floor(Math.max(0, pl.em(u, this.qv)));
				if (linha == TrechoDeCorreia.Estado.NO_CHAO && chao == this.h && y > this.h + 2) {
					this.correias.add(new BlocoDeCorreia(c[0], this.h + 1, c[1], sobe, 0, TrechoDeCorreia.Estado.NO_CHAO));
				}
				if ((k % PASSO_DOS_CAVALETES == 3 || k == l - 1) && y - 1 > chao + 1) {
					this.cavaletes.add(new Cavalete(c[0], c[1], nivel < 6 ? y - 2 : y - 1));
				}
			}
		}
	}

	// ============================================================================================ as obras
	/** As obras: a guarita e a cancela da portaria, o britador, o silo de expedição (25%) e, na grande, o escritório e a oficina. */
	private void obras(Povoados povoados, long semente) {
		double e = this.sitio.estado();
		long so = Povoados.mistura(semente ^ C_OBRAS);
		int meio = this.w / 2;
		// a guarita, a cancela e a oficina espelham com a planta (a porta para a pista, o mourão do lado da guarita, o portão para o pátio): a
		// Colocada só gira (o conserto do arranjo, 30/10/2026: na espelhada, a porta da guarita e o portão da oficina davam para a cerca)
		this.obras.add(this.colocar(DesenhosDaMineradora.guarita(so, e, this.espelho), meio + 5, 1, this.h));
		this.obras.add(this.colocar(DesenhosDaMineradora.cancela(so, e, this.espelho), meio - 4, 4, this.h));
		this.obras.add(this.colocar(DesenhosDaMineradora.britador(so, e, this.matacaoNaMoega, this.sitio.rocha()), this.bu0, V_DO_BRITADOR, this.h));
		if (this.silo) {
			this.obras.add(this.colocar(DesenhosDaMineradora.silo(so, e), this.uDoSilo(), V_DO_SILO, this.h));
		}
		if (this.sitio.grande()) {
			this.obras.add(this.colocar(DesenhosDaMineradora.escritorio(so, e), meio + 10, 4, this.h));
			this.obras.add(this.colocar(DesenhosDaMineradora.oficina(so, e, this.espelho), 5, 18, this.h));
		}
	}

	/** O canto do silo de expedição em u: do lado da rampa do deck, a U_DO_SILO de Q (na troca, do outro lado: o lugar espelhado). */
	private int uDoSilo() {
		return this.troca ? this.qu - U_DO_SILO - (LU_DO_SILO - 1) : this.qu + U_DO_SILO;
	}

	// ============================================================================================ os caminhões e os marcos
	/**
	 * Os LUGARES dos caminhões fora de estrada (o NaMineradora do mod Carros): a linha de estacionamento de frente para a leira (2 na pequena,
	 * 2 ou 3 na grande; parado 55%, carregado 30%, sem um pneu 15%), o do fundo da cava (carregado: na grande sempre, na pequena em 35%), na
	 * grande o da oficina (nos cavaletes), e o tombado na leira da beira da cava em 3% das minas: de 2 a 6 por mina; o número da frota de 1 a
	 * 99, um por caminhão, sem repetir na mina.
	 */
	private void lugares(Povoados povoados, long semente, int fundo) {
		List<double[]> pontos = new ArrayList<>();
		List<Cena> cenas = new ArrayList<>();
		for (int i = 0; i < this.vagas; i++) {
			double r = povoados.dado(semente, i, C_CAMINHAO + 0);
			Cena c = r < 0.55 ? Cena.PARADO : r < 0.85 ? Cena.CARREGADO : Cena.SEM_PNEU;
			pontos.add(new double[] {U_DA_PRIMEIRA_VAGA + VAGA * i + VAGA / 2.0, 9.0, 0, -1, this.h + 1});
			cenas.add(c);
		}
		if (this.sitio.grande() || povoados.dado(semente, 51, C_CAMINHAO) < 0.35) {
			double u = (this.cu0 + this.cu1) / 2.0 + 0.5;
			double v = this.cv1 - this.n * this.p - 18.5;
			pontos.add(new double[] {u, v, 1, 0, fundo + 1});
			cenas.add(Cena.CARREGADO);
		}
		if (this.sitio.grande()) {
			pontos.add(new double[] {5 + 6.0, 18 + 9.0, 0, 1, this.h + 1});
			cenas.add(Cena.NA_OFICINA);
		}
		if (povoados.dado(semente, 50, C_CAMINHAO) < 0.03) {
			double u = this.sentido > 0 ? this.cu1 - 14.5 : this.cu0 + 14.5;
			pontos.add(new double[] {u, this.cv0 - 5.5, 1, 0, this.h + 1});
			cenas.add(Cena.TOMBADO);
		}
		List<Integer> usados = new ArrayList<>();
		for (int i = 0; i < pontos.size(); i++) {
			int frota = 1 + (int) (povoados.dado(semente, i, C_FROTA) * 99);
			while (usados.contains(frota)) {
				frota = frota % 99 + 1;
			}
			usados.add(frota);
			double[] pt = pontos.get(i);
			double[] m = this.mundo(pt[0], pt[1]);
			this.lugares.add(new LugarDoCaminhao(m[0], m[1], (int) pt[4], this.yaw(pt[2], pt[3]), cenas.get(i), frota));
		}
	}

	private void marcos(int fundo) {
		// a frente de cada marco é o lado aberto (Marco): o lado da cidade (−v) no pátio; para dentro da cava nas paredes dela
		float paraFora = this.yaw(0, -1);
		float paraDentro = this.yaw(0, 1);
		double[][] paraDentroDaCava = {{0, 1}, {-1, 0}, {0, -1}, {1, 0}};
		double[] c = this.mundo(this.w / 2.0, this.d / 2.0);
		this.marcos.add(new Marco("inteiro", c[0], c[1], this.h, paraFora));
		// o mesmo meio pelo tamanho (o roteiro pede a grande ou a pequena mais perto) e a oficina da grande, vista pelo portão (+u)
		this.marcos.add(new Marco(this.sitio.grande() ? "grande" : "pequena", c[0], c[1], this.h, paraFora));
		if (this.sitio.grande()) {
			double[] of = this.mundo(5 + 6.0, 18 + 10.0);
			this.marcos.add(new Marco("oficina", of[0], of[1], this.h + 4, this.yaw(1, 0)));
		}
		// a portaria vista do pátio (o chão de fora pode subir: a câmera de fora entrava no morro)
		double[] po = this.mundo(this.w / 2.0 + 0.5, 2.5);
		this.marcos.add(new Marco("portaria", po[0], po[1], this.h + 1, paraDentro));
		double[] cv = this.mundo((this.cu0 + this.cu1 + 1) / 2.0, (this.cv0 + this.cv1 + 1) / 2.0);
		this.marcos.add(new Marco("cava", cv[0], cv[1], fundo + 1, paraFora));
		int tm = this.tMax / 2;
		if (this.girada) {
			// a rampa na parede da frente: o meio dela ao longo de u, olhando para dentro da cava (+v)
			double ug = this.sentido > 0 ? this.cu0 + tm + 0.5 : this.cu1 - tm + 0.5;
			double[] ra = this.mundo(ug, this.cv0 + this.centroDaRampa(tm));
			this.marcos.add(new Marco("rampa", ra[0], ra[1], this.alturaDaRampa(tm) + 1, this.yaw(0, 1)));
		} else {
			double ur = this.sentido > 0 ? this.cu0 + this.centroDaRampa(tm) : this.cu1 + 1 - this.centroDaRampa(tm);
			double[] ra = this.mundo(ur, this.cv0 + tm + 0.5);
			this.marcos.add(new Marco("rampa", ra[0], ra[1], this.alturaDaRampa(tm) + 1, this.yaw(this.sentido, 0)));
		}
		double[] br = this.mundo(this.qu + 0.5, this.qv - 3.5);
		this.marcos.add(new Marco("britador", br[0], br[1], this.h + 3, paraFora));
		// a moega, vista de trás (do deck, por onde o caminhão encostava de ré)
		double[] mo = this.mundo(this.qu + 0.5, V_DO_BRITADOR + V_DO_DECK + 1.5);
		this.marcos.add(new Marco("moega", mo[0], mo[1], this.h + ALTURA_DO_DECK + 1, paraDentro));
		for (int i = 0; i < this.pilhas.size(); i++) {
			Pilha pl = this.pilhas.get(i);
			double[] m = this.mundo(pl.u(), pl.v());
			this.marcos.add(new Marco(pl.base() < this.h ? "desmonte" : "pilhas", m[0], m[1], pl.base() + pl.altura() / 2, paraFora));
			if (pl.monte() == Monte.MINERIO) {
				this.marcos.add(new Marco("minerio", m[0], m[1], pl.base() + pl.altura() / 2, paraFora));
			}
			if (pl.daCorreia()) {
				double um = (this.qu + 0.5 + pl.u()) / 2;
				double[] mc = this.mundo(um, this.qv + 0.5);
				this.marcos.add(new Marco("correia", mc[0], mc[1], this.h + 1 + Math.abs(um - this.qu) * SUBIDA_DA_CORREIA, paraFora));
			}
		}
		// o minério nas faces: o meio da face (na parede da rampa, depois do fim dela: a rampa corta as faces daquela parede)
		int ladoDaRampa = this.girada ? 0 : this.sentido > 0 ? 3 : 1;
		for (int j = 0; j < this.n; j++) {
			for (int lado = 0; lado < 4; lado++) {
				if (!this.minerioNaFace[j][lado]) {
					continue;
				}
				int e = j * this.p;
				double vDoLado = lado == ladoDaRampa ? this.cv1 - this.n * this.p - 5.5 : (this.cv0 + this.cv1 + 1) / 2.0;
				// girada, a face da frente depois do fim da rampa (ela corta as faces da parede dela)
				double uDaFrente = lado == ladoDaRampa ? this.sentido > 0 ? this.cu1 - this.n * this.p - 5.5 : this.cu0 + this.n * this.p + 5.5
						: (this.cu0 + this.cu1 + 1) / 2.0;
				double[][] meios = {{uDaFrente, this.cv0 + e + 0.5}, {this.cu1 - e + 0.5, vDoLado},
						{(this.cu0 + this.cu1 + 1) / 2.0, this.cv1 - e + 0.5}, {this.cu0 + e + 0.5, vDoLado}};
				double[] m = this.mundo(meios[lado][0], meios[lado][1]);
				this.marcos.add(new Marco("minerio", m[0], m[1], this.h - j * this.a - this.a / 2.0, this.yaw(paraDentroDaCava[lado][0],
						paraDentroDaCava[lado][1])));
			}
		}
		if (this.desJ >= 0) {
			int e = this.desJ * this.p;
			int meioDes = (this.desDe + this.desAte) / 2;
			double[][] meios = {{this.cu0 + meioDes + 0.5, this.cv0 + e + 0.5}, {this.cu1 - e + 0.5, this.cv0 + meioDes + 0.5},
					{this.cu0 + meioDes + 0.5, this.cv1 - e + 0.5}, {this.cu0 + e + 0.5, this.cv0 + meioDes + 0.5}};
			double[] m = this.mundo(meios[this.desLado][0], meios[this.desLado][1]);
			this.marcos.add(new Marco("desabado", m[0], m[1], this.h - this.desJ * this.a, this.yaw(paraDentroDaCava[this.desLado][0],
					paraDentroDaCava[this.desLado][1])));
		}
		for (LugarDoCaminhao l : this.lugares) {
			this.marcos.add(new Marco("caminhao", l.x(), l.z(), l.y(), l.rumo()));
		}
		if (this.silo) {
			double[] si = this.mundo(this.uDoSilo() + 2.5, V_DO_SILO + 2.5);
			this.marcos.add(new Marco("silo", si[0], si[1], this.h + 4, paraDentro));
		}
		double[] es = this.mundo(U_DA_PRIMEIRA_VAGA + VAGA, 9);
		this.marcos.add(new Marco("estacionamento", es[0], es[1], this.h + 1, paraDentro));
	}

	// ============================================================================================ a 3O na mina (a decoração parte 3)
	/** O sal do sorteio da 3O na mina (a semente da mina com ele: os canais da planta não andam). */
	static final long SAL_3O = 0x3D30_0B5A_C0B4_2251L;

	/**
	 * O que a frente 3O põe na mina (31/10/2026; a lista 3.7 e 3.6; proposta do agente), como obras novas no FIM da lista (as de antes e os
	 * marcos de antes ficam na mesma ordem; o chão de cada coluna não muda): a BOMBA DE DRENAGEM a diesel nos patins no fundo da cava, com a
	 * mangueira chata até a bacia seca (50% das cavas); a TORRE DE PENEIRAMENTO na grande (60%: a viga, os pisos de grade, as peneiras e o
	 * britador cônico; um andar desabado às vezes), a PENEIRA DE RESERVA de lado no pátio da oficina (40%) e as TELAS encostadas na parede dela
	 * (50%); os PNEUS GIGANTES (de pé na parede da oficina, deitados no pátio, o meio pneu de MARCO na beira da estrada de mina: de 2 a 5); os
	 * CARRETÉIS (de 2 a 4, quase todos vazios); as PLACAS (o capacete na guarita, a fileira dos EPIs na oficina). Cada peça só em pátio (ou no
	 * fundo da cava) plano e livre: longe das obras, das correias, dos cavaletes e dos caminhões.
	 */
	private void obras3O(Povoados povoados, int fundo) {
		java.util.SplittableRandom r = new java.util.SplittableRandom(this.sitio.semente() ^ SAL_3O);
		if (r.nextDouble() < 0.5) {
			this.bombaDeDrenagem(r, povoados, fundo);
		}
		if (this.sitio.grande() && r.nextDouble() < 0.6) {
			this.torreDePeneiramento(r, povoados);
		}
		if (this.sitio.grande()) {
			this.naOficina3O(r, povoados);
		}
		// nenhum detalhe em todas (o dono, 06/10/2026: "nada com cara de padrão"): os pneus do pátio em 65% das minas, os carretéis em 70%
		if (r.nextDouble() < 0.65) {
			this.pneus3O(r, povoados);
		}
		boolean comCarreteis = r.nextDouble() < 0.7;
		int carreteis = 2 + r.nextInt(3);
		double[] perto = this.sitio.grande() ? new double[] {20, 30} : new double[] {U_DA_PRIMEIRA_VAGA + VAGA * 2 + 6, 10};
		int[] l = comCarreteis ? this.acharNoPatio(r, povoados, carreteis, 1, perto, 30) : null;
		if (l != null) {
			Obra o = new Obra(carreteis, 2, 1, this.sitio.semente());
			for (int i = 0; i < carreteis; i++) {
				double f = r.nextDouble();
				int forma = f < 0.5 ? 2 : f < 0.8 ? 4 : f < 0.9 ? 5 : r.nextBoolean() ? 1 : 3;
				o.por(i, 1, 0, Material.CARRETEL, r.nextInt(4), Material.extra3O(forma, r.nextDouble() < 0.35 ? 1 : 0));
			}
			this.porItem(o, l[0], l[1], this.h, "carretel_mina", carreteis / 2.0, 0.5);
		}
		this.placas3O(r);
	}

	/** A obra pequena da 3O no canto local (u0, v0), no chão y0, e o marco no meio dela (du, dv do canto). */
	private void porItem(Obra o, int u0, int v0, int y0, String marco, double du, double dv) {
		this.obras.add(this.colocar(o.compactar(), u0, v0, y0));
		double[] m = this.mundo(u0 + du, v0 + dv);
		this.marcos.add(new Marco(marco, m[0], m[1], y0 + 1, this.yaw(0, -1)));
	}

	/** O rumo local L (0 −v, 1 +u, 2 +v, 3 −u) dentro de uma obra posta pela Colocada (que só gira): o espelho troca o +u e o −u. */
	private int dirNaObra(int l) {
		return this.espelho && (l & 1) == 1 ? l ^ 2 : l;
	}

	/**
	 * O retângulo local [u0, u1] × [v0, v1] (com a folga de 1) é do chão 'chao' plano na altura y, sem monte, bacia, desabado, matacão ou
	 * leira, longe (2) das obras, das correias e dos cavaletes e (6) dos caminhões? 'bacia': a bacia seca vale (a ponta da mangueira).
	 */
	private boolean livre3O(Povoados povo, int u0, int v0, int u1, int v1, Chao chao, int y, boolean bacia) {
		for (int u = u0 - 1; u <= u1 + 1; u++) {
			for (int v = v0 - 1; v <= v1 + 1; v++) {
				if (u < 1 || v < 1 || u > this.w - 2 || v > this.d - 2 || this.chaoLocal(u, v) != chao || this.alvoLocal(u, v, chao, this.h) != y) {
					return false;
				}
				int[] m = this.mundoDaColuna(u, v);
				if (this.leira(m[0], m[1], povo) > 0 || this.matacao(m[0], m[1], povo) || this.monteNaCava(m[0], m[1]) != null
						|| this.desabado(m[0], m[1]) || !bacia && this.bacia(m[0], m[1])) {
					return false;
				}
			}
		}
		int[] a = this.mundoDaColuna(u0, v0);
		int[] b = this.mundoDaColuna(u1, v1);
		int x0 = Math.min(a[0], b[0]) - 2;
		int z0 = Math.min(a[1], b[1]) - 2;
		int x1 = Math.max(a[0], b[0]) + 2;
		int z1 = Math.max(a[1], b[1]) + 2;
		for (Colocada c : this.obras) {
			int[] q = c.retangulo();
			if (q[0] <= x1 && q[2] >= x0 && q[1] <= z1 && q[3] >= z0) {
				return false;
			}
		}
		for (BlocoDeCorreia c : this.correias) {
			if (c.x() >= x0 && c.x() <= x1 && c.z() >= z0 && c.z() <= z1) {
				return false;
			}
		}
		for (Cavalete c : this.cavaletes) {
			if (c.x() >= x0 && c.x() <= x1 && c.z() >= z0 && c.z() <= z1) {
				return false;
			}
		}
		for (LugarDoCaminhao l : this.lugares) {
			if (l.x() > x0 - 4 && l.x() < x1 + 5 && l.z() > z0 - 4 && l.z() < z1 + 5) {
				return false;
			}
		}
		return true;
	}

	/** O canto de um retângulo livre de w × d no pátio, o mais perto de 'perto' (a grade de 2 em 2 até o 'raio'; o desempate sorteado). */
	private int[] acharNoPatio(java.util.SplittableRandom r, Povoados povo, int w, int d, double[] perto, int raio) {
		java.util.List<int[]> grade = new java.util.ArrayList<>();
		for (int dv = -raio; dv <= raio; dv += 2) {
			for (int du = -raio; du <= raio; du += 2) {
				grade.add(new int[] {(int) perto[0] + du, (int) perto[1] + dv, r.nextInt(6)});
			}
		}
		grade.sort((p, q) -> Double.compare(Math.hypot(p[0] - perto[0], p[1] - perto[1]) + p[2] * 0.6, Math.hypot(q[0] - perto[0], q[1] - perto[1]) + q[2] * 0.6));
		for (int[] c : grade) {
			// a conta barata antes: os quatro cantos no pátio
			if (this.chaoLocal(c[0], c[1]) != Chao.PATIO || this.chaoLocal(c[0] + w - 1, c[1] + d - 1) != Chao.PATIO
					|| this.chaoLocal(c[0] + w - 1, c[1]) != Chao.PATIO || this.chaoLocal(c[0], c[1] + d - 1) != Chao.PATIO) {
				continue;
			}
			if (this.livre3O(povo, c[0], c[1], c[0] + w - 1, c[1] + d - 1, Chao.PATIO, this.h, false)) {
				return c;
			}
		}
		return null;
	}

	/** A bomba de drenagem a diesel (amarela, nos patins) no fundo da cava, com 2 ou 3 lances de mangueira chata até a bacia seca (ou o meio). */
	private void bombaDeDrenagem(java.util.SplittableRandom r, Povoados povo, int fundo) {
		double cu = this.baciaR > 0 ? this.baciaU : (this.cu0 + this.cu1) / 2.0;
		double cv = this.baciaR > 0 ? this.baciaV : this.cv1 - this.n * this.p - 8;
		int lances = 2 + r.nextInt(2);
		for (int raio = (int) this.baciaR + 2; raio <= (int) this.baciaR + 14; raio += 2) {
			for (int k = 0; k < 16; k++) {
				double ang = (k + r.nextDouble() * 0.5) * Math.PI / 8;
				int u = (int) Math.round(cu + Math.cos(ang) * raio);
				int v = (int) Math.round(cv + Math.sin(ang) * raio);
				// a fila (a bomba e os lances) ao longo de u, para o lado do meio da bacia
				int sentido = cu >= u ? 1 : -1;
				int ua = Math.min(u, u + sentido * lances);
				int ub = Math.max(u, u + sentido * lances);
				if (!this.livre3O(povo, u, v, u, v, Chao.CAVA, fundo, false) || !this.livre3O(povo, ua, v, ub, v, Chao.CAVA, fundo, true)) {
					continue;
				}
				Obra o = new Obra(lances + 1, 2, 1, this.sitio.semente());
				// a bomba numa ponta e os lances até a outra: a sucção dela (o +u do modelo virado para o norte) aponta para os lances
				boolean bombaNoComeco = sentido > 0 != this.espelho;
				for (int i = 0; i <= lances; i++) {
					int a = bombaNoComeco ? i : lances - i;
					if (i == 0) {
						o.por(a, 1, 0, Material.BOMBA_2, bombaNoComeco ? 0 : 2, Material.extra3O(5, 1));
					} else {
						o.por(a, 1, 0, Material.BOMBA, 0, Material.extra3O(i == lances && r.nextBoolean() ? 7 : 6, 0));
					}
				}
				this.porItem(o, ua, v, fundo, "bomba_de_drenagem", sentido > 0 ? 0.5 : lances + 0.5, 0.5);
				return;
			}
		}
	}

	/**
	 * A TORRE DE PENEIRAMENTO (8 × 8, 3 pisos): os quatro pilares de viga, os pisos de grade em y 4, 8 e 12 (o furo da escada de mão), o
	 * guarda-corpo de grade com falhas, de 1 a 3 peneiras nos pisos (de 2 blocos), o britador cônico embaixo; em 15%, o andar do meio
	 * desabado (o piso só com a borda e a peneira dele de lado no piso de baixo).
	 */
	private void torreDePeneiramento(java.util.SplittableRandom r, Povoados povo) {
		double[] perto = {this.troca ? this.qu - 26 : this.qu + 26, V_DO_BRITADOR + 10};
		int[] l = this.acharNoPatio(r, povo, 8, 8, perto, 34);
		if (l == null) {
			return;
		}
		Obra o = new Obra(8, 16, 8, this.sitio.semente() ^ 0x7033L);
		for (int[] c : new int[][] {{0, 0}, {7, 0}, {0, 7}, {7, 7}}) {
			for (int y = 1; y <= 14; y++) {
				o.por(c[0], y, c[1], Material.VIGA, 1);
			}
		}
		boolean desabado = r.nextDouble() < 0.15;
		int cor = r.nextInt(2);
		Material peneira = cor == 0 ? Material.PENEIRA : Material.PENEIRA_2;
		int[] pisos = {4, 8, 12};
		int peneiras = 1 + r.nextInt(3);
		for (int k = 0; k < 3; k++) {
			int y = pisos[k];
			boolean caiu = desabado && k == 1;
			for (int a = 0; a < 8; a++) {
				for (int b = 0; b < 8; b++) {
					boolean pilar = (a == 0 || a == 7) && (b == 0 || b == 7);
					boolean escada = a == 1 && b == 1;
					boolean borda = a == 0 || a == 7 || b == 0 || b == 7;
					if (pilar || escada) {
						continue;
					}
					if (!caiu || borda && o.dado(a, y, b, 1) < 0.6) {
						o.por(a, y, b, Material.GRADE_DE_PISO);
					}
					if (borda && !caiu && o.dado(a, y + 1, b, 2) < 0.7) {
						o.por(a, y + 1, b, Material.GRADE, a == 0 || a == 7 ? 2 : 0);
					}
				}
			}
			if (k < peneiras && !caiu) {
				double e = r.nextDouble();
				int forma = e < 0.15 ? 1 : e < 0.45 ? 2 : 0;
				for (int parte = 0; parte < 2; parte++) {
					o.por(3 + parte, y + 1, 4, peneira, 0, Material.extra3O(forma, parte));
				}
			}
			if (caiu) {
				// a peneira do andar que desabou, de lado no piso de baixo
				for (int parte = 0; parte < 2; parte++) {
					o.por(3 + parte, pisos[0] + 1, 2, peneira, 0, Material.extra3O(3, parte));
				}
			}
		}
		for (int y = 1; y <= 13; y++) {
			o.por(1, y, 1, Material.ESCADA_DE_MAO, 2);
		}
		// o britador cônico embaixo: o corpo de chapa de 2 × 2 × 2 e o eixo
		o.caixa(3, 1, 3, 4, 2, 4, Material.CHAPA);
		o.por(3, 3, 3, Material.TUBO, 1);
		o.suporte();
		this.porItem(o, l[0], l[1], this.h, desabado ? "torre_desabada" : "torre_de_peneiramento", 4, 4);
	}

	/**
	 * Na oficina da grande (u 5 a 16, v 18 a 37; o portão no +u, de v 25 a 30): o pneu gigante de pé encostado na parede de fora (ao sul do
	 * portão: 70%), a PENEIRA DE RESERVA de lado no pátio (40%), as TELAS encostadas na parede (50%) e a fileira dos EPIs ao norte do portão (60%).
	 */
	private void naOficina3O(java.util.SplittableRandom r, Povoados povo) {
		// o pneu de pé em 70% das oficinas (nenhum detalhe em todas)
		if (r.nextDouble() < 0.7 && this.livre3OEncostado(povo, 17, 33, 17, 34)) {
			Obra o = new Obra(1, 3, 2, this.sitio.semente());
			int forma = new int[] {0, 1, 2}[r.nextInt(3)];
			for (int parte = 0; parte < 4; parte++) {
				Material m = parte >= 2 ? Material.PNEU_GIGANTE_2 : Material.PNEU_GIGANTE;
				o.por(0, 1 + (parte >> 1), parte & 1, m, 1, Material.extra3O(forma, parte));
			}
			this.porItem(o, 17, 33, this.h, "pneu_de_pe", 0.5, 1);
		}
		if (r.nextDouble() < 0.4) {
			int[] l = this.acharNoPatio(r, povo, 2, 1, new double[] {21, 34}, 10);
			if (l != null) {
				Obra o = new Obra(2, 2, 1, this.sitio.semente());
				Material peneira = r.nextBoolean() ? Material.PENEIRA : Material.PENEIRA_2;
				for (int parte = 0; parte < 2; parte++) {
					o.por(parte, 1, 0, peneira, 0, Material.extra3O(3, parte));
				}
				this.porItem(o, l[0], l[1], this.h, "peneira_reserva", 1, 0.5);
			}
		}
		if (r.nextDouble() < 0.5 && this.livre3OEncostado(povo, 17, 36, 17, 36)) {
			Obra o = new Obra(1, 2, 1, this.sitio.semente());
			o.por(0, 1, 0, Material.PENEIRA, this.dirNaObra(1), Material.extra3O(r.nextBoolean() ? 4 : 5, 0));
			this.porItem(o, 17, 36, this.h, "telas", 0.5, 0.5);
		}
		if (r.nextDouble() < 0.6) {
			int n = 1 + r.nextInt(3);
			if (this.livre3OEncostado(povo, 17, 20, 17, 20 + n - 1)) {
				Obra o = new Obra(1, 3, n, this.sitio.semente());
				for (int i = 0; i < n; i++) {
					int estado = com.devilsden.ruinas.industria.Obras3O.estadoDaPlaca(r);
					o.por(0, 2, i, com.devilsden.ruinas.industria.Obras3O.placa(false, estado), this.dirNaObra(1),
							Material.extra3O(1 + (i + r.nextInt(4)) % 4, estado));
				}
				this.porItem(o, 17, 20, this.h, "placa_epi", 0.5, n / 2.0);
			}
		}
	}

	/** O livre de uma peça encostada numa parede: o pátio plano na altura do pátio (a peça e a coluna da frente), longe dos caminhões. */
	private boolean livre3OEncostado(Povoados povo, int u0, int v0, int u1, int v1) {
		for (int u = u0; u <= u1 + 1; u++) {
			for (int v = v0; v <= v1; v++) {
				if (this.chaoLocal(u, v) != Chao.PATIO || this.alvoLocal(u, v, Chao.PATIO, this.h) != this.h) {
					return false;
				}
				int[] m = this.mundoDaColuna(u, v);
				if (this.leira(m[0], m[1], povo) > 0 || this.matacao(m[0], m[1], povo)) {
					return false;
				}
			}
		}
		double[] a = this.mundo(u0, v0);
		for (LugarDoCaminhao l : this.lugares) {
			if (Math.hypot(l.x() - a[0], l.z() - a[1]) < 7) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Os pneus gigantes no pátio: 1 ou 2 deitados (raro, dois empilhados; o cortado às vezes) perto da oficina (grande) ou do estacionamento
	 * (pequena), e o meio pneu de MARCO na beira da estrada de mina, a cada 30 a 60 blocos ao longo dela (até 3).
	 */
	private void pneus3O(java.util.SplittableRandom r, Povoados povo) {
		double[] perto = this.sitio.grande() ? new double[] {22, 24} : new double[] {U_DA_PRIMEIRA_VAGA + VAGA * 2 + 4, 6};
		int deitados = 1 + r.nextInt(2);
		for (int k = 0; k < deitados; k++) {
			int[] l = this.acharNoPatio(r, povo, 2, 2, perto, 26);
			if (l == null) {
				break;
			}
			boolean empilhado = r.nextDouble() < 0.1;
			double f = r.nextDouble();
			int forma = f < 0.08 ? 7 : f < 0.38 ? 3 : f < 0.75 ? 4 : 5;
			Obra o = new Obra(2, 3, 2, this.sitio.semente());
			for (int parte = 0; parte < 4; parte++) {
				if (forma == 7 && parte >= 2) {
					continue;
				}
				Material m = parte >= 2 ? Material.PNEU_GIGANTE_2 : Material.PNEU_GIGANTE;
				for (int y = 1; y <= (empilhado && forma != 7 ? 2 : 1); y++) {
					o.por(parte & 1, y, parte >> 1, m, 0, Material.extra3O(forma, parte));
				}
			}
			this.porItem(o, l[0], l[1], this.h, forma == 7 ? "pneu_cortado" : "pneu_deitado", 1, 1);
		}
		// o marco: na beira de cá da estrada de mina (o pátio em v = cv0 − 9, a estrada logo atrás), a cada 30 a 60 ao longo de u
		int ur = this.sentido > 0 ? this.cu0 + 3 : this.cu1 - 3;
		int ua = Math.min(ur, this.qu) - 4;
		int ub = Math.max(ur, this.qu) + 4;
		int vm = this.cv0 - 9;
		int u = this.sentido > 0 ? ua + 2 : ub - 3;
		int marcos = 0;
		while (u >= ua && u <= ub - 1 && marcos < 3) {
			if (this.livre3OEncostado(povo, u, vm, u + 1, vm) && this.chaoLocal(u, vm + 1) == Chao.ESTRADA) {
				Obra o = new Obra(2, 2, 1, this.sitio.semente());
				for (int parte = 0; parte < 2; parte++) {
					o.por(parte, 1, 0, Material.PNEU_GIGANTE, 0, Material.extra3O(6, parte));
				}
				this.porItem(o, u, vm, this.h, "pneu_marco", 1, 0.5);
				marcos++;
				u += (this.sentido > 0 ? 1 : -1) * (30 + r.nextInt(31));
			} else {
				u += this.sentido > 0 ? 2 : -2;
			}
		}
	}

	/** As placas da mina: o capacete na parede de trás da guarita (70%). */
	private void placas3O(java.util.SplittableRandom r) {
		int meio = this.w / 2;
		if (r.nextDouble() < 0.7) {
			int u = meio + 6;
			if (this.chaoLocal(u, 4) == Chao.PATIO) {
				Obra o = new Obra(1, 3, 1, this.sitio.semente());
				int estado = com.devilsden.ruinas.industria.Obras3O.estadoDaPlaca(r);
				o.por(0, 2, 0, com.devilsden.ruinas.industria.Obras3O.placa(false, estado), this.dirNaObra(2), Material.extra3O(1, estado));
				this.porItem(o, u, 4, this.h, "placa_guarita", 0.5, 0.5);
			}
		}
	}

	// ============================================================================================ o acesso
	/** O acesso {px, pz, kx, kz, jx, jz, ...} (a portaria, a curva, a junção) passa a menos de 'folga' do retângulo l? */
	public static boolean cruza(double[] a, int[] l, double folga) {
		for (int k = 0; k <= 2; k += 2) {
			double comprimento = Math.hypot(a[k + 2] - a[k], a[k + 3] - a[k + 1]);
			int m = (int) Math.ceil(comprimento);
			for (int i = 0; i <= m; i++) {
				double t = m == 0 ? 0 : (double) i / m;
				if (Industrias.distancia(l[0], l[1], l[2], l[3], a[k] + (a[k + 2] - a[k]) * t, a[k + 1] + (a[k + 3] - a[k + 1]) * t) < folga) {
					return true;
				}
			}
		}
		return false;
	}

	/** O comprimento do acesso: a saída reta da portaria até a curva, mais a reta da curva até a junção. */
	public static double comprimento(double[] a) {
		return Math.hypot(a[2] - a[0], a[3] - a[1]) + Math.hypot(a[4] - a[2], a[5] - a[3]);
	}

	/** Soma ao alcance {x0, z0, x1, z1} os três pontos do acesso, com a folga do asfalto e do talude. */
	static void somarAoAlcance(int[] a, double[] t) {
		int f = FOLGA_DO_ACESSO;
		for (int k = 0; k <= 4; k += 2) {
			a[0] = Math.min(a[0], (int) Math.floor(t[k]) - f);
			a[1] = Math.min(a[1], (int) Math.floor(t[k + 1]) - f);
			a[2] = Math.max(a[2], (int) Math.floor(t[k]) + f);
			a[3] = Math.max(a[3], (int) Math.floor(t[k + 1]) + f);
		}
	}

	public double distanciaAoAcesso(double px, double pz) {
		double[] ac = this.acesso;
		if (ac == null) {
			return Double.MAX_VALUE;
		}
		return Math.min(Roteador.distanciaAoSegmento(px, pz, ac[0], ac[1], ac[2], ac[3]), Roteador.distanciaAoSegmento(px, pz, ac[2], ac[3], ac[4], ac[5]));
	}

	/** A altura do asfalto do acesso no ponto: de H na portaria até a da junção, em rampa pelo comprimento. */
	public int alturaDoAcesso(double px, double pz) {
		double[] ac = this.acesso;
		if (ac == null) {
			return this.h;
		}
		double l1 = Math.hypot(ac[2] - ac[0], ac[3] - ac[1]);
		double total = comprimento(ac);
		boolean noPrimeiro = Roteador.distanciaAoSegmento(px, pz, ac[0], ac[1], ac[2], ac[3]) <= Roteador.distanciaAoSegmento(px, pz, ac[2], ac[3], ac[4],
				ac[5]);
		int k = noPrimeiro ? 0 : 2;
		double dx = ac[k + 2] - ac[k];
		double dz = ac[k + 3] - ac[k + 1];
		double l2 = dx * dx + dz * dz;
		double t = l2 < 1e-9 ? 0 : Math.max(0, Math.min(1, ((px - ac[k]) * dx + (pz - ac[k + 1]) * dz) / l2));
		double ao = noPrimeiro ? t * l1 : l1 + t * Math.sqrt(l2);
		double u = total < 1e-9 ? 0 : ao / total;
		return (int) Math.round(this.h + (this.alturaDaJuncao() - this.h) * u);
	}

	private int misturado(double dist, int natural, int base) {
		double t = suave(dist / Mineradoras.MISTURA);
		return (int) Math.round(base + (natural - base) * t);
	}

	private static double suave(double u) {
		double t = Math.max(0, Math.min(1, u));
		return t * t * (3 - 2 * t);
	}

	// ============================================================================================ o que os outros leem
	public Sitio sitio() {
		return this.sitio;
	}

	public Povoado cidade() {
		return this.sitio.cidade();
	}

	/** A altura H do núcleo (o pátio). */
	public int altura() {
		return this.h;
	}

	/** As bancadas que couberam (a pequena 1; a grande 3 ou 4). */
	public int bancadas() {
		return this.n;
	}

	/** A altura de cada bancada. */
	public int alturaDaBancada() {
		return this.a;
	}

	/** O y do fundo da cava (o topo do chão dele). */
	public int fundoDaCava() {
		return this.h - this.n * this.a;
	}

	/** A cava de encosta (o chão cru da metade de trás passa de H por uma bancada ou mais) ou de poço? */
	public boolean encosta() {
		return this.sitio.morro() >= this.a;
	}

	/** A forma (o dev e o medidor): o tamanho, as bancadas, a encosta ou o poço e a rocha. */
	public String forma() {
		return this.forma;
	}

	/**
	 * O ARRANJO da planta (o conserto da onda 1, 25/10/2026): "espelhada" ou "direita", "trocada" (a britagem do outro lado da pista) ou "no
	 * lugar", "girada" (a rampa na parede da frente) ou "de lado", e o lado da rampa ("rampa a" o rumo local da parede dela). O dev e o medidor.
	 */
	public String arranjo() {
		return (this.espelho ? "espelhada" : "direita") + "_" + (this.troca ? "trocada" : "no_lugar") + "_" + (this.girada ? "girada" : "de_lado") + "_"
				+ (this.sentido > 0 ? "rampa_esquerda" : "rampa_direita");
	}

	/** O espelho, a troca da britagem e o giro da cava (o arranjo). */
	public boolean espelhada() {
		return this.espelho;
	}

	public boolean trocada() {
		return this.troca;
	}

	public boolean girada() {
		return this.girada;
	}

	/** O talude desabado (30% das cavas)? */
	public boolean comDesabado() {
		return this.desJ >= 0;
	}

	/** O silo de expedição (25% das minas)? */
	public boolean comSilo() {
		return this.silo;
	}

	/** O matacão preso na boca da moega (40% dos britadores)? */
	public boolean comMatacaoNaMoega() {
		return this.matacaoNaMoega;
	}

	/** Quantas faces (bancada e lado) há, e quantas têm o minério. */
	public int[] faces() {
		int com = 0;
		for (boolean[] fs : this.minerioNaFace) {
			for (boolean f : fs) {
				com += f ? 1 : 0;
			}
		}
		return new int[] {this.n * 4, com};
	}

	/** O acesso escolhido {px, pz, kx, kz, jx, jz, semente do trecho, estação, altura da junção}, ou null (sem acesso). */
	public double[] acesso() {
		return this.acesso;
	}

	public int alturaDaJuncao() {
		return this.acesso == null ? this.h : (int) this.acesso[8];
	}

	/** O que a mina mexe {x0, z0, x1, z1}: o núcleo com a mistura e o acesso escolhido com o talude. */
	public int[] alcance() {
		Sitio s = this.sitio;
		int[] al = {s.x0() - Mineradoras.MISTURA, s.z0() - Mineradoras.MISTURA, s.x1() + Mineradoras.MISTURA, s.z1() + Mineradoras.MISTURA};
		if (this.acesso != null) {
			somarAoAlcance(al, this.acesso);
		}
		return al;
	}

	/** As obras (a guarita, a cancela, o britador; na grande, o escritório e a oficina), postas pela Colocada. */
	public List<Colocada> obras() {
		return this.obras;
	}

	public List<Pilha> pilhas() {
		return this.pilhas;
	}

	/** Os blocos de correia (o de Q e os das linhas inclinadas, e a correia caída no chão), no mundo. */
	public List<BlocoDeCorreia> correias() {
		return this.correias;
	}

	public List<Cavalete> cavaletes() {
		return this.cavaletes;
	}

	public List<LugarDoCaminhao> lugaresDoCaminhao() {
		return this.lugares;
	}

	public List<Marco> marcos() {
		return this.marcos;
	}

	/** A coluna local (u, v) no mundo (o dev e os testes). */
	public int[] mundoLocal(int u, int v) {
		return this.mundoDaColuna(u, v);
	}

	/** O retângulo da cava no mundo {x0, z0, x1, z1}. */
	public int[] cava() {
		int[] p0 = this.mundoDaColuna(this.cu0, this.cv0);
		int[] p1 = this.mundoDaColuna(this.cu1, this.cv1);
		return new int[] {Math.min(p0[0], p1[0]), Math.min(p0[1], p1[1]), Math.max(p0[0], p1[0]), Math.max(p0[1], p1[1])};
	}

	/** A boca da rampa da cava (o meio do começo dela, no pátio) e o meio do fundo, no mundo {x, z}. */
	public int[][] bocaEFundo() {
		int ub = this.sentido > 0 ? this.cu0 + (int) MEIA_RAMPA : this.cu1 - (int) MEIA_RAMPA;
		int[] boca = this.mundoDaColuna(ub, this.cv0 - 1);
		int[] meio = this.mundoDaColuna((this.cu0 + this.cu1) / 2, this.cv1 - this.n * this.p - 12);
		return new int[][] {boca, meio};
	}

	@Override
	public String toString() {
		return String.format(Locale.ROOT, "%s: %s, o arranjo %s, %d bancadas de %d (o fundo em %d), a rampa de 1 em %.1f, %d pilhas, %d blocos de correia,"
				+ " %d caminhões, %s%s, %s", this.sitio, this.forma, this.arranjo(), this.n, this.a, this.fundoDaCava(), this.grade, this.pilhas.size(),
				this.correias.size(),
				this.lugares.size(), this.desJ >= 0 ? "com o talude desabado" : "sem desabado", (this.matacaoNaMoega ? ", o matacão na moega" : "") + (this.silo ? ", o silo" : ""),
				this.acesso == null ? "sem acesso" : String.format(Locale.ROOT, "o acesso de %.0f blocos", comprimento(this.acesso)));
	}
}
