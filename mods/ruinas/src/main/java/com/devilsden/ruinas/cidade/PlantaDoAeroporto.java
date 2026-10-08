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
 * - os LUGARES DE AVIÃO para o M4A2 (as posições, os hangares, a pista, a taxiway, fora da pista).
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

	/** O que vai no topo de uma coluna de dentro da cerca: a base, a tinta (já sem a apagada), as juntas e o estrago. */
	public record Superficie(Base base, Tinta tinta, int junta, boolean rachado, boolean buraco) {
		/** A junta da placa ao longo de X (uma linha de z constante) e ao longo de Z. */
		public static final int JUNTA_X = 1;
		public static final int JUNTA_Z = 2;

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
	 * quebrada; a biruta 1 rasgada, 2 sem o pano e 3 caída; o tambor 1 virado; a de aproximação 1 quebrada), o rumo (0 norte,
	 * 1 leste, 2 sul, 3 oeste: para onde a biruta aponta, para onde o mastro caiu; no mastro inteiro, o eixo da barra de cima
	 * da coroa; no partido, para onde as lascas do toco olham), se fica fora da cerca (no chão natural), no caído (o mastro e
	 * a biruta), quantas colunas ele ocupa deitado além do toco (contando a luminária na ponta do mastro; 0 no resto): a planta
	 * decide (deitar), e não o chunk que constrói cada pedaço; e o jeito (desde as juntas em toda parte, 07/10/2026; 0 no
	 * resto): no mastro inteiro, a coroa (o bit 0: as duas barras; os bits 1 a 4: a luminária k caiu, a abraçadeira vazia).
	 */
	public record Objeto(Coisa coisa, int x, int z, int altura, int estado, int rumo, boolean fora, int deitado, int jeito) {
		/** Quantas colunas o caído ocuparia deitado inteiro: o mastro, a altura (a última é a luminária); a biruta, o poste sem o toco. */
		public int inteiro() {
			if (this.coisa == Coisa.MASTRO && this.estado == 2) {
				return this.altura;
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
	 * hangarzinho (o teco-teco amarrado), no fim (o NoAeroporto só lê a POSICAO); quem o põe na lista é a parte e1.
	 */
	public enum Onde { POSICAO, HANGAR, PISTA, TAXIWAY, FORA_DA_PISTA, AVIACAO_GERAL }

	/**
	 * Um ACIDENTE de avião (M4A2a: o registro do plano do M4A2, 6.4; quem o planeja é a parte e1, o planejarAcidente; até lá, a planta
	 * não tem nenhum): o tipo (a saída pelo fim da pista, a queda antes dela, o acidente na pista), o primeiro toque (x, z), a direção
	 * (o vetor de tamanho 1), o comprimento do caminho, a meia largura do corredor, o centro e o raio do fogo (raio 0: sem fogo), o
	 * porte do avião (o id da família) e a cratera de onde começa (o índice nas crateras(), ou -1).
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
	private final Trecho acesso;
	private final List<Cratera> crateras = new ArrayList<>();
	private final List<Objeto> objetos = new ArrayList<>();
	private final List<Lugar> lugares = new ArrayList<>();
	private final int alturaDaCerca;
	private final int[][] rombos;
	private final int perimetro;
	/** Quantas medidas do chão cru a planta pediu (o custo, para o /dd aeroporto contar e o teste). */
	private int medidas;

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
		p.mobilia(ferrovias);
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
	 * Os acidentes de avião do aeroporto (M4A2a: o ponto de integração; vazio até a parte e1 planejar: o planejarAcidente, entre as
	 * crateras e a mobília).
	 */
	public List<Acidente> acidentes() {
		return Collections.emptyList();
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
	 * cerca, longe das ruas e dos lotes, fora das crateras, dos buracos e das dunas) e nenhum objeto da mobília na coluna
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
	 * MISTURA blocos (smoothstep, como o chão aplainado da metrópole); depois, o natural.
	 */
	public int alvo(int x, int z, int natural) {
		double d = this.sitio.distanciaACerca(x + 0.5, z + 0.5);
		if (d <= 0) {
			return this.h;
		}
		if (d >= Aeroportos.MISTURA) {
			return natural;
		}
		double u = d / Aeroportos.MISTURA;
		double volta = u * u * (3 - 2 * u);
		return (int) Math.round(this.h + (natural - this.h) * volta);
	}

	/** O chão desta coluna é do aeroporto (dentro da cerca ou na mistura)? */
	public boolean noChao(int x, int z) {
		return this.sitio.distanciaACerca(x + 0.5, z + 0.5) < Aeroportos.MISTURA;
	}

	/** O que vai no topo da coluna (x, z) de dentro da cerca; null fora dela. */
	public Superficie superficie(int x, int z) {
		if (!this.sitio.dentro(x, z)) {
			return null;
		}
		int u = this.sitio.u(x, z);
		int v = this.sitio.v(x, z);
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
		int vParada = this.md.vTerminal0() - 12;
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
	}

	private Povoado no(int u, int v, long k) {
		return new Povoado(Povoados.Tipo.CRUZAMENTO, this.sitio.x(u, v), this.sitio.z(u, v), 0,
				Povoados.mistura(this.sitio.semente() ^ Povoados.mistura(k * 0x632BE59BD9B4E019L + 0x5A1A5L)));
	}

	/** A coluna (u, v) fica a menos de 'folga' da faixa de uma rua de dentro (a calçada vai a 4,5 do eixo)? */
	boolean pertoDeRua(int u, int v, double folga) {
		double x = this.sitio.x(u, v) + 0.5;
		double z = this.sitio.z(u, v) + 0.5;
		for (Trecho t : this.ruas) {
			Povoados.Posicao p = Povoados.posicao(t, x, z);
			if (p != null && Math.abs(p.lado()) < 4.5 + folga) {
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
	private void mobilia(Ferrovias ferrovias) {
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
				double s = this.dado(kl++, Aeroportos.C_LUZ);
				if (s < 0.25) {
					continue;
				}
				this.objeto(Coisa.LUZ, u, v, 1, s < 0.55 ? 1 : 0, 0, false);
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
			this.objeto(Coisa.BIRUTA, u, v, 5, estadoDaBiruta, (vento + (this.dado(b + 21, Aeroportos.C_VENTO) < 0.3 ? 1 : 0)) & 3, false);
		}
		// as luzes de aproximação: em 0, 1 ou 2 cabeceiras, no prolongamento do eixo a cada 30, e a barra a 150
		double ap = this.dado(0, Aeroportos.C_APROXIMACAO);
		int cabeceiras = ap < 0.25 ? 0 : ap < 0.7 ? 1 : 2;
		int primeira = this.dado(1, Aeroportos.C_APROXIMACAO) < 0.5 ? -1 : 1;
		List<Trecho> rodovias = this.povoados.trechosPerto(st.alcance()[0], st.alcance()[1], st.alcance()[2], st.alcance()[3], 16);
		List<Ferrovias.Trilho> trilhos = ferrovias.trilhosPerto(st.alcance()[0], st.alcance()[1], st.alcance()[2], st.alcance()[3], 0);
		List<Terminais.Reserva> reservas = ferrovias.reservasPerto(st.alcance()[0], st.alcance()[1], st.alcance()[2], st.alcance()[3], 0);
		for (int c = 0; c < cabeceiras; c++) {
			int sinal = c == 0 ? primeira : -primeira;
			for (int dist = 30; dist <= m.aproximacao(); dist += 30) {
				int u = sinal * (meioLp + dist);
				int[] vs = dist == 150 ? new int[] {-8, -4, 0, 4, 8} : new int[] {0};
				for (int v : vs) {
					if (Math.abs(u) == m.meiaU() || this.mastroDeAproximacaoBloqueado(u, v, rodovias, trilhos, reservas)) {
						continue;
					}
					double s = this.dado(k, Aeroportos.C_MASTRO);
					k++;
					if (s >= 0.8) {
						continue;
					}
					boolean fora = Math.abs(u) > m.meiaU();
					// o rumo: o das lascas do quebrado (as juntas em toda parte, 07/10/2026)
					this.objeto(Coisa.APROXIMACAO, u, v, 3, s < 0.6 ? 0 : 1, (int) (this.dado(k, Aeroportos.C_LASCAS) * 4), fora);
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
	 * - o mastro e a biruta caídos: o TOCO no pé (as lascas para o lado da queda), o pé partido encostado nele e o cano NO
	 *   CHÃO (o comprimento que a planta decidiu, deitar); na ponta do mastro deitado inteiro, a luminária caída. Antes: o
	 *   POSTE deitado na meia altura (6 px no ar) e a luminária do teto na ponta (11 px no ar).
	 */
	public static List<PostesDeLuz.Peca> pecas(Objeto o, int alto) {
		List<PostesDeLuz.Peca> pecas = new ArrayList<>();
		boolean caido = o.coisa() == Coisa.MASTRO && o.estado() == 2 || o.coisa() == Coisa.BIRUTA && o.estado() == 3;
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
	 * da duna em qualquer bioma)? O mastro inteiro só fica de pé onde a conta diz que sim (as juntas em toda parte,
	 * 07/10/2026): a coroa passa para as colunas vizinhas, e o chunk vizinho, que não vê o pé, põe a parte dele pela conta.
	 */
	public boolean firmeEmH(int x, int z) {
		if (!this.sitio.dentro(x, z) || this.cerca(x, z) != null) {
			return false;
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
		List<Trecho> todos = new ArrayList<>(rodovias);
		todos.add(this.acesso);
		for (Trecho t : todos) {
			if (Povoados.indicesPerto(t, x, z, x, z, 16 + t.via().borda) != null) {
				Povoados.Posicao p = Povoados.posicao(t, x + 0.5, z + 0.5);
				if (p != null && Math.abs(p.lado()) < 16 + t.via().borda) {
					return true;
				}
			}
		}
		for (Ferrovias.Trilho t : trilhos) {
			if (Povoados.indicesPerto(t.trecho(), x, z, x, z, 16 + t.folga()) != null) {
				return true;
			}
		}
		for (Terminais.Reserva q : reservas) {
			if (q.distancia(x + 0.5, z + 0.5) < 16) {
				return true;
			}
		}
		for (Povoado no : this.povoados.nosPerto(x, z, 1)) {
			if (no.distancia(x, z) < no.raio() + 16) {
				return true;
			}
		}
		return this.pertoDeLote(u, v, 2) || this.crateraEm(x, z) != null && this.crateraEm(x, z)[0] > 0;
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
		this.lugar((int) ((this.dado(8, Aeroportos.C_EQUIPAMENTO) * 2 - 1) * terco), 0, sentido, 0, 2 * m.meia() + 1, Onde.PISTA);
		this.lugar((int) ((this.dado(9, Aeroportos.C_EQUIPAMENTO) * 2 - 1) * (this.taxiU1 - this.taxiU0) / 2.0 + (this.taxiU0 + this.taxiU1) / 2.0),
				m.vTaxi(), -sentido, 0, 2 * m.meiaTaxi() + 1, Onde.TAXIWAY);
		this.lugar((int) ((this.dado(10, Aeroportos.C_EQUIPAMENTO) * 2 - 1) * terco), -(m.meia() + m.acostamento() + 22), sentido, 1, 30,
				Onde.FORA_DA_PISTA);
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
				+ " objetos, números " + Arrays.toString(this.numeros()) + "]";
	}
}
