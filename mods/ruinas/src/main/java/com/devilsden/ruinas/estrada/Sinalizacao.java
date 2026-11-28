package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import com.devilsden.ruinas.BlocosDaRua;
import com.devilsden.ruinas.BlocosDaRua2R;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Explosao;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.EstadoForcado;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Forcado;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Zona;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O MOBILIÁRIO DAS RUAS (o ajuste do M4a, pedido do dono de 06/10/2026, "As ruas"): os semáforos
 * apagados, as faixas de pedestre, as placas e os pontos de ônibus, planejados de uma vez para uma cidade
 * inteira (vila ou metrópole) ou para uma rodovia, e guardados (Rodovias). Conta pura, sem nada do
 * Minecraft: diz QUAL bloco vai em QUAL lugar; quem escreve no mundo é o Mobiliario, chunk a chunk.
 *
 * O que o dono pediu, e como ficou:
 * - "semáforos desativados (falta de energia, danos, amassados ou até totalmente destruídos, restando
 *   apenas a estrutura de ferro), mas não em toda esquina: a ideia é variar". Só parte dos cruzamentos
 *   tem semáforo (mais nos de avenida com avenida, quase nenhum nos de rua com rua; nas vilas, só alguns
 *   da cruz principal). Cada poste fica numa esquina (à direita de quem chega, depois do cruzamento) e
 *   sai com o seu estado: apagado, torto, amassado (o poste dobrado), caído no chão, só a estrutura ou
 *   sumido (o toco). O lugar dentro da esquina, o braço, a segunda cabeça e a altura também variam;
 * - "faixas de pedestres aqui e ali, mas sem saturar": nos cruzamentos com semáforo, cada rua que chega
 *   com 55%; nos outros, poucos cruzamentos, numa ou duas ruas. A tinta gasta de um jeito em cada faixa;
 * - "placas de vez em quando: Pare aqui, pedestres, avisos de atenção": a PARE nos cruzamentos sem
 *   semáforo (a rua que chega na avenida, a perna do T), a de pedestres antes de uma faixa, a de
 *   atenção, rara, num cruzamento; na rodovia, a de atenção na entrada das cidades, antes de um trecho
 *   destruído e antes de uma descida forte; a PARE onde a rodovia acaba na metrópole (esta, da metrópole);
 * - "pontos de ônibus pelas metrópoles; nas vilas, apenas um símbolo ou placa na rua": na metrópole, o
 *   abrigo (pilares, vidro, banco, cobertura e a placa), nas avenidas e em algumas ruas (as linhas de
 *   ônibus); na vila, só a placa na calçada, às vezes com a faixa amarela da parada no meio-fio;
 * - (07/10/2026) "bicicletários (estruturas de ferro) nas cidades menores": só nas vilas, os arcos de ferro
 *   na calçada da frente da escola, do mercado, da igreja, das lojas da cruz principal e junto da praça.
 *
 * Tudo sai da semente (Povoados.dado, canais 801 a 864; os bicicletários, 870 a 874) e da altura do
 * asfalto (Greide), nunca do mundo: a peça que passa de um chunk para o outro (o braço do semáforo, o
 * poste caído, o abrigo) fica igual, gere-se primeiro o chunk que for. O lugar de cada peça (a calçada, a
 * pista) sai da mesma regra da Estrada (Leito). Só o y de uma peça DEITADA NA PISTA (NO_CHAO) é lido no
 * mundo, na própria coluna (o buraco, a areia por cima). ⚑ Todos os números são proposta do agente, para o
 * dono ajustar pelas fotos.
 *
 * Na cidade da QUEDA DE AVIÃO (M4A2h-c, 10/10/2026; o plano do M4A2h, 3.7 e 4.8): o mobiliário lê o plano da queda (a planta pronta já o
 * tem), sem mudar nenhuma outra decisão daqui (o lugar, o sorteio, a vizinha de cada peça são os de antes): o objeto cuja pegada encosta
 * no NÚCLEO ou num MONTE (as colunas que o ObrasDaQueda reescreve) não nasce; o de perto (o voo baixo, a asa baixa, o fogo) nasce num
 * estado que já existe, o da tabela 4.8 pela coluna mais atingida da pegada; o caído deita para fora do núcleo (o semáforo troca o lado,
 * e, se os dois encostam, fica o toco; a placa fica no toco); a faixa de pedestre não é pintada no núcleo nem nos montes. Nenhum bloco
 * novo. O que a queda mudou fica anotado (naQueda: as medidas e o /dd).
 */
public final class Sinalizacao {
	/**
	 * A placa de PARE vai para o mundo com a palavra escrita? A regra dos letreiros é "sem palavras, sem
	 * país" (04/10/2026), mas o dono decidiu em 07/10/2026: "Você pode escrever a palavra 'stop'; isso é
	 * válido. Use o termo em inglês". Com true, a placa_pare_escrita (STOP); a sem palavra (placa_pare)
	 * segue no jogo, para o /dd comparar_pare.
	 */
	public static final boolean PARE_COM_PALAVRA = true;
	/** A ferrugem das placas, como a dos veículos (Frota): pouca (35%), média (40%) ou muita (25%); nenhuma sem. */
	public static final double FERRUGEM_POUCA = 0.35;
	public static final double FERRUGEM_MEDIA = 0.75;
	/** O y de uma peça deitada na pista: o escritor lê o chão da própria coluna. */
	public static final int NO_CHAO = Integer.MIN_VALUE;

	/** O que vai em cada bloco (o Mobiliario traduz em bloco do jogo). */
	public enum Coisa {
		/** Tira o entulho e a planta do lugar (o pé da placa, por onde passa a haste do modelo). */
		LIVRE,
		/** A laje da calçada debaixo do poste vira concreto: o poste não fica meio bloco no ar. */
		SAPATA,
		/** A laje da calçada (ou o vão dela) vira calçada inteira: o piso do abrigo, o chão da peça caída. */
		PLATAFORMA,
		/**
		 * O POSTE em pé; o BRACO é o POSTE deitado (o rumo dá o eixo). Com o estado acima de 0, a peça que une o cano
		 * (JuntasDoPoste.Forma: o cotovelo, a ponta, a abraçadeira, a partida, o toco; o rumo é o dela): ver ligar.
		 */
		POSTE, BRACO,
		/** A cabeça do semáforo: o estado (Semaforo.Estado, na ordem) e "marca" = pendurada no braço. */
		SEMAFORO,
		/**
		 * O poste dobrado (o estado: 0 meia, 1 forte) e o deitado no chão (o rumo dá o eixo; com o estado acima de 0, o
		 * pé dele, JuntasDoPoste.Forma CAIDO_PARTIDO ou CAIDO_ARRANCADO, caído para o rumo).
		 */
		POSTE_TORTO, POSTE_CAIDO,
		/** As placas: o estado (Placa.Estado, na ordem), "marca" = furada e a ferrugem (1 a 3). */
		PLACA_PARE, PLACA_PEDESTRE, PLACA_ATENCAO, PLACA_ONIBUS,
		/** O abrigo: a cobertura ("marca" = a fileira da frente, com a testeira), o banco e o vidro (o rumo dá o eixo). */
		COBERTURA, BANCO, VIDRO_SUJO, VIDRO_QUEBRADO,
		/** Um arco do bicicletário: o estado junta a forma e a ferrugem (estadoDoBicicletario); o rumo é a frente (a rua). */
		BICICLETARIO,
		/** A placa de dê a preferência (07/10/2026, as bocas da rotatória do centro da metrópole): como as outras placas. */
		PLACA_PREFERENCIA,
		/**
		 * As peças do BLOQUEIO POLICIAL (M4A3, 15/10/2026; Bloqueios, à parte desta sinalização): o cone e o cavalete (o estado 1: caído) e a
		 * barreira de concreto; o rumo é a frente (o cavalete e a barreira atravessam a pista com o rumo da rua).
		 */
		CONE, CAVALETE, BARREIRA,
		/**
		 * A rua da decoração parte 3 (a frente 1R, 18/10/2026; numa lista à parte: Sinalizacao.parte3): o HIDRANTE (o estado de 0 a 4, "marca" =
		 * prata, a ferrugem de 1 a 3; o rumo é a frente, a rua) e o ORELHÃO (o estado de 0 a 6 + 8 × a cor, "marca" = a concha de cima; o rumo
		 * é a abertura, para a calçada). O PAINEL (a ponta do abrigo, o mupi) fica reservado: o corte da onda 1 o tirou.
		 */
		HIDRANTE, ORELHAO, PAINEL,
		/**
		 * A rua da 2R (a frente 2R da decoração parte 3, a onda 2, 30/10/2026; numa lista à parte: Sinalizacao.parte2R): a SIRENE (o estado =
		 * a forma | a ferrugem << 3), a CAIXA DE COMANDO (0 fechada, 1 aberta), a BANCA (a parte | o cima << 3 | o estado << 4 | a cor << 7), o
		 * PICTOGRAMA pintado na parede (o desenho | apagado << 2), a PINTURA NO CHÃO da zona dos patinetes (a forma | apagada << 2 | na laje
		 * << 3), a TRAVA da doca (o estado | a cor << 2), o TOTEM (o estado | a cor << 2 | o cima << 4), o poste de RECARGA (o estado | a cor
		 * << 1), a PAREDE2R (o abrigo de alvenaria: o estado é o índice do bloco, Mobiliario.parede2R), o ATERRO2R (a coluna do chão até o y:
		 * o aterro do bioma, no y o asfalto (0) ou o concreto (1), o ar em cima: a baia e o chão do abrigo da rodovia) e a TRILHA (o chão da
		 * própria coluna, NO_CHAO, vira a terra batida).
		 */
		SIRENE, CAIXA_DE_COMANDO, BANCA, PICTOGRAMA, PINTURA_NO_CHAO, TRAVA, TOTEM, RECARGA, PAREDE2R, ATERRO2R, TRILHA;

		public boolean placa() {
			return this == PLACA_PARE || this == PLACA_PEDESTRE || this == PLACA_ATENCAO || this == PLACA_ONIBUS || this == PLACA_PREFERENCIA;
		}
	}

	/** O que é cada objeto (o /dd ir_rua procura por isto). PREFERENCIA: a placa de dê a preferência da rotatória (07/10/2026). */
	public enum Tipo { SEMAFORO, CRUZAMENTO, FAIXA, PARE, PEDESTRE, ATENCAO, PONTO_METROPOLE, PONTO_VILA, BICICLETARIO, PREFERENCIA, HIDRANTE, ORELHAO, PAINEL,
		SIRENE, BANCA, ABRIGO_DE_ALVENARIA, ESTACAO_DE_ALUGUEL }

	/** Como ficou o poste do semáforo. */
	public enum EstadoDoPoste { APAGADO, TORTO, AMASSADO, CAIDO, ESTRUTURA, SUMIDO }

	/** Como ficou a placa. */
	public enum EstadoDaPlaca { INTEIRA, TORTA, CAIDA, TOCO, SUMIDA }

	/** Como ficou o abrigo do ponto de ônibus. */
	public enum EstadoDoAbrigo { INTEIRO, SEM_VIDRO, SEM_TETO, ESTRUTURA, DESTRUIDO, SUMIDO }

	/** Os estados dos blocos, na ordem dos enums deles (Semaforo.Estado, Placa.Estado, PosteTorto.Inclinacao, Cobertura, Banco). */
	public static final int CABECA_INTEIRA = 0;
	public static final int CABECA_TORTA = 1;
	public static final int CABECA_CARCACA = 2;
	public static final int CABECA_CAIDA = 3;
	public static final int PLACA_INTEIRA = 0;
	public static final int PLACA_TORTA = 1;
	public static final int PLACA_CAIDA = 2;
	public static final int PLACA_TOCO = 3;
	/** As formas do arco do bicicletário (Bicicletario.Estado, na ordem). */
	public static final int BICICLETARIO_INTEIRO = 0;
	public static final int BICICLETARIO_TORTO = 1;
	public static final int BICICLETARIO_CAIDO = 2;

	/** O estado do bloco do bicicletário: a forma (BICICLETARIO_INTEIRO, _TORTO, _CAIDO) e a ferrugem (1 a 3) num número só. */
	public static int estadoDoBicicletario(int forma, int ferrugem) {
		return forma + 3 * (ferrugem - 1);
	}

	/** A forma do arco guardada no estado do bloco (estadoDoBicicletario). */
	public static int formaDoBicicletario(int estado) {
		return estado % 3;
	}

	/** A ferrugem (1 a 3) guardada no estado do bloco (estadoDoBicicletario). */
	public static int ferrugemDoBicicletario(int estado) {
		return estado / 3 + 1;
	}

	/**
	 * Um bloco: onde (o y pode ser NO_CHAO), o quê, o rumo (0 norte, 1 leste, 2 sul, 3 oeste: para onde a
	 * frente olha; nas peças deitadas, o eixo), o estado do bloco, a marca (ver Coisa) e a ferrugem (só nas
	 * placas, de 1 a 3; nas outras peças, 0).
	 */
	public record Bloco(int x, int y, int z, Coisa coisa, int rumo, int estado, boolean marca, int ferrugem) {
		/** A peça sem ferrugem (tudo menos as placas). */
		public Bloco(int x, int y, int z, Coisa coisa, int rumo, int estado, boolean marca) {
			this(x, y, z, coisa, rumo, estado, marca, 0);
		}
	}

	/** O grau de ferrugem de uma placa pelo sorteio 'u' (0 a 1), com as chances dos veículos: 1, 2 ou 3. */
	public static int grauDaFerrugem(double u) {
		return u < FERRUGEM_POUCA ? 1 : u < FERRUGEM_MEDIA ? 2 : 3;
	}

	/**
	 * O nome do bloco de cada placa (o Mobiliario o busca no registro do jogo): a PARE é a escrita (STOP)
	 * se PARE_COM_PALAVRA; null se a coisa não é placa.
	 */
	public static String blocoDaPlaca(Coisa coisa) {
		return switch (coisa) {
			case PLACA_PARE -> PARE_COM_PALAVRA ? "placa_pare_escrita" : "placa_pare";
			case PLACA_PEDESTRE -> "placa_pedestre";
			case PLACA_ATENCAO -> "placa_atencao";
			case PLACA_ONIBUS -> "placa_onibus";
			case PLACA_PREFERENCIA -> "placa_preferencia";
			default -> null;
		};
	}

	/**
	 * Uma peça do mobiliário: o tipo, o estado (o nome, para as contagens), o lugar de referência (a coluna
	 * do pé e o y dele, para a câmera), para onde a frente olha, os blocos e as ruas em que fica (as
	 * sementes dos trechos, para as reservas dos carros).
	 */
	public record Objeto(Tipo tipo, String estado, int x, int y, int z, int rumo, List<Bloco> blocos, List<Long> ruas) {
	}

	/** O chão pintado: a zebra (a faixa de pedestre) ou a faixa amarela da parada; 'gasto' é quanto da tinta já saiu. */
	public record Pintura(int x, int y, int z, boolean emX, boolean zebra, double gasto) {
	}

	/** Um ponto de ônibus num trecho: a estação do começo, quantos blocos tem, o lado (+1 ou -1, o do 'lado' do trecho) e se é abrigo. */
	public record Ponto(double estacao, int comprimento, int lado, boolean abrigo) {
	}

	/**
	 * Um bicicletário num trecho (para o mod dos carros pôr a bicicleta presa): a estação do primeiro arco, quantos
	 * arcos (em fila ao longo da rua, um por bloco), o lado (+1 ou -1, o do 'lado' do trecho), a coluna dos arcos
	 * (|lado| do meio deles: a de dentro da calçada) e quais estão inteiros (o bit i: o arco da estação + i).
	 */
	public record Bicicletario(int estacao, int comprimento, int lado, int coluna, int inteiros) {
		/** O arco da estação + i está inteiro (em pé, sem entortar)? */
		public boolean inteiro(int i) {
			return i >= 0 && i < this.comprimento && (this.inteiros >> i & 1) != 0;
		}
	}

	/**
	 * Um objeto que a queda de avião mudou (M4A2h-c): o tipo, a coluna que decidiu (a mais atingida da pegada; a do pé, se a queda só o
	 * pegou por uma peça caída) e a zona dela, o estado de antes (o sorteio de sempre), o da tabela 4.8 (o EstadoForcado, ou "-") e o que
	 * ficou ("nao_nasce": não nasceu; "toco": o caído que não deitava fora do núcleo; na faixa, "apagada" e quantas linhas sobraram).
	 */
	public record NaQueda(Tipo tipo, QuedaNaMetropole.Objeto objeto, int x, int z, QuedaNaMetropole.Zona zona, String antes, String tabela,
			String depois) {
	}

	private final List<Objeto> objetos;
	private final List<Pintura> pinturas;
	private final Map<Long, List<Objeto>> porChunk = new HashMap<>();
	private final Map<Long, List<Pintura>> pinturasPorChunk = new HashMap<>();
	private final Map<Long, List<Ponto>> pontos;
	private final Map<Long, List<Bicicletario>> bicicletarios;
	private final Map<Long, Trecho> ruas;
	private volatile Map<Long, List<double[]>> reservas;
	/** As reservas de fora do mobiliário, pela semente do trecho: as da cancela da passagem de nível (M4A1a). */
	private final Map<Long, List<double[]>> extras = new HashMap<>();
	/** O que a queda de avião mudou (M4A2h-c), na ordem do planejamento; vazio fora da cidade da queda. */
	private List<NaQueda> naQueda = List.of();
	/**
	 * A RUA DA PARTE 3 (a decoração parte 3, a frente 1R, 18/10/2026): os hidrantes e os orelhões, planejados depois de todo o resto, com o
	 * sal próprio (SAL_DA_RUA_3, os canais 2150 a 2179), numa lista À PARTE dos objetos de antes: os objetos, as reservas dos carros e o
	 * hash de antes (HashDeAntes.daSinalizacao) ficam iguais. O Mobiliario põe os dois; os carros ainda não desviam deles (reservasDaParte3:
	 * a linha para o integrador e o mod Carros).
	 */
	private List<Objeto> parte3 = List.of();
	private List<Hidrante> hidrantes = List.of();
	private final Map<Long, List<Objeto>> parte3PorChunk = new HashMap<>();

	/** O sal da rua da parte 3 (o plano-onda1, 2.4: os canais 2150 a 2179). */
	public static final long SAL_DA_RUA_3 = 0xC1DA_DE03_0000_2150L;

	/**
	 * A RUA DA 2R (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026): a sirene, a banca, o abrigo de alvenaria e a estação dos
	 * compartilhados (a parte2R) e as tampas, planejados depois da rua da 1R, com o sal próprio (SAL_DA_RUA_2R, os canais 2250 a 2279; o metrô
	 * da 2R, 2280 a 2299), à parte: as listas de antes e as da 1R ficam iguais. Os poços das tampas sumidas entram nas reservas dos carros.
	 */
	private List<Objeto> parte2R = List.of();
	private final Map<Long, List<Objeto>> parte2RPorChunk = new HashMap<>();
	private List<Tampa> tampas = List.of();
	private final Map<Long, List<Tampa>> tampasPorChunk = new HashMap<>();
	private Map<Long, List<EstacaoDeAluguel>> estacoesDeAluguel = Map.of();
	/** Os poços das tampas sumidas (a 2R), por trecho: entram no fim das reservas dele. */
	private Map<Long, List<double[]>> pocos2R = Map.of();

	/** O sal da rua da 2R (os canais 2250 a 2299). */
	public static final long SAL_DA_RUA_2R = 0xC1DA_DE03_0002_2250L;

	/**
	 * Uma tampa no chão (a 2R): o bloco (x, y, z) que ela troca (o asfalto da pista, ou o topo da calçada), a forma (BlocosDaRua2R.TAMPA, GRELHA
	 * ou CAIXA), o estado (0 a 3), o rumo e o poço (0 nenhum; 1 ou 2, a fundura do poço da tampa sumida: o ar no lugar e o fundo embaixo).
	 */
	public record Tampa(int x, int y, int z, int forma, int estado, int rumo, int poco) {
	}

	/**
	 * Uma ESTAÇÃO DOS COMPARTILHADOS num trecho (o contrato estacoes(trecho) para o mod Carros, a 3C: a bicicleta da frota presa na doca e os
	 * patinetes na zona): a estação da primeira trava, quantas travas (uma por bloco, ao longo da rua), o lado (+1 ou −1), a coluna das travas
	 * (|lado| do meio delas: o meio-fio), quais estão inteiras (o bit i: a trava da estação + i), a estação do totem, a da primeira célula da
	 * zona dos patinetes e quantas (ao longo da rua), as duas colunas da zona (de, até) e a cor da frota da cidade (0 vermelho, 1 azul, 2 verde,
	 * 3 amarelo).
	 */
	public record EstacaoDeAluguel(int estacao, int travas, int lado, int coluna, int inteiras, int totem, int zona, int zonaComprimento, int zonaDe,
			int zonaAte, int cor) {
		/** A trava da estação + i está inteira (a garra que segura a roda)? */
		public boolean inteira(int i) {
			return i >= 0 && i < this.travas && (this.inteiras >> i & 1) != 0;
		}
	}

	private Sinalizacao(List<Objeto> objetos, List<Pintura> pinturas, Map<Long, List<Ponto>> pontos, Map<Long, List<Bicicletario>> bicicletarios,
			Map<Long, Trecho> ruas) {
		this.objetos = List.copyOf(objetos);
		this.pinturas = List.copyOf(pinturas);
		this.pontos = pontos;
		this.bicicletarios = bicicletarios;
		this.ruas = ruas;
		for (Objeto o : this.objetos) {
			if (o.blocos().isEmpty()) {
				continue;
			}
			int x0 = Integer.MAX_VALUE;
			int z0 = Integer.MAX_VALUE;
			int x1 = Integer.MIN_VALUE;
			int z1 = Integer.MIN_VALUE;
			for (Bloco b : o.blocos()) {
				x0 = Math.min(x0, b.x());
				z0 = Math.min(z0, b.z());
				x1 = Math.max(x1, b.x());
				z1 = Math.max(z1, b.z());
			}
			for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
				for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
					this.porChunk.computeIfAbsent(chave(cx, cz), k -> new ArrayList<>()).add(o);
				}
			}
		}
		for (Pintura p : this.pinturas) {
			this.pinturasPorChunk.computeIfAbsent(chave(p.x() >> 4, p.z() >> 4), k -> new ArrayList<>()).add(p);
		}
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** O trecho (rua, avenida ou rodovia) é desta sinalização? */
	public boolean temARua(Trecho t) {
		return this.ruas.containsKey(t.semente());
	}

	/** Todos os objetos, na ordem em que foram planejados. */
	public List<Objeto> objetos() {
		return this.objetos;
	}

	/** Todas as pinturas. */
	public List<Pintura> pinturas() {
		return this.pinturas;
	}

	/** O que a queda de avião mudou no mobiliário (M4A2h-c): os forçados, os que não nasceram, as faixas apagadas. */
	public List<NaQueda> naQueda() {
		return this.naQueda;
	}

	/** Os objetos com algum bloco no chunk (cx, cz) (o escritor só põe os blocos de dentro dele). */
	public List<Objeto> noChunk(int cx, int cz) {
		return this.porChunk.getOrDefault(chave(cx, cz), List.of());
	}

	/** A rua da parte 3 (os hidrantes e os orelhões), na ordem do planejamento; vazia na rodovia. */
	public List<Objeto> parte3() {
		return this.parte3;
	}

	/** Os objetos da parte 3 com algum bloco no chunk (cx, cz). */
	public List<Objeto> parte3NoChunk(int cx, int cz) {
		return this.parte3PorChunk.getOrDefault(chave(cx, cz), List.of());
	}

	/** A rua da 2R (a sirene, a banca, o abrigo, a estação dos compartilhados), na ordem do planejamento; na rodovia, o abrigo da beira. */
	public List<Objeto> parte2R() {
		return this.parte2R;
	}

	/** Os objetos da 2R com algum bloco no chunk (cx, cz). */
	public List<Objeto> parte2RNoChunk(int cx, int cz) {
		return this.parte2RPorChunk.getOrDefault(chave(cx, cz), List.of());
	}

	/** As tampas da cidade (a 2R): a de ferro, a grelha e a caixa da calçada. */
	public List<Tampa> tampas() {
		return this.tampas;
	}

	/** As tampas do chunk (cx, cz). */
	public List<Tampa> tampasNoChunk(int cx, int cz) {
		return this.tampasPorChunk.getOrDefault(chave(cx, cz), List.of());
	}

	/**
	 * O CONTRATO estacoes(trecho) (a 2R expõe, a 3C chama): as estações dos compartilhados do trecho, para o mod Carros pôr a bicicleta da frota
	 * presa nas travas inteiras e os patinetes dentro e fora da zona. Vazio na vila, na rodovia e no trecho sem estação.
	 */
	public List<EstacaoDeAluguel> estacoes(Trecho t) {
		return this.estacoesDeAluguel.getOrDefault(t.semente(), List.of());
	}

	/** Os objetos da 2R de um tipo (a BANCA para o gancho da decoração, a 3I: o de dentro e os jornais da calçada). */
	public List<Objeto> parte2R(Tipo tipo) {
		List<Objeto> l = new ArrayList<>();
		for (Objeto o : this.parte2R) {
			if (o.tipo() == tipo) {
				l.add(o);
			}
		}
		return l;
	}

	private void comParte2R(List<Objeto> l, List<Tampa> ts, Map<Long, List<EstacaoDeAluguel>> estacoes, Map<Long, List<double[]>> pocos) {
		this.parte2R = List.copyOf(l);
		this.tampas = List.copyOf(ts);
		this.estacoesDeAluguel = Map.copyOf(estacoes);
		for (Objeto o : this.parte2R) {
			java.util.Set<Long> chunks = new java.util.LinkedHashSet<>();
			for (Bloco b : o.blocos()) {
				chunks.add(chave(b.x() >> 4, b.z() >> 4));
			}
			for (long c : chunks) {
				this.parte2RPorChunk.computeIfAbsent(c, k -> new ArrayList<>()).add(o);
			}
		}
		for (Tampa t : this.tampas) {
			this.tampasPorChunk.computeIfAbsent(chave(t.x() >> 4, t.z() >> 4), k -> new ArrayList<>()).add(t);
		}
		// os poços das tampas sumidas: os carros desviam deles pelas reservas de sempre (no fim da lista de cada trecho)
		this.pocos2R = Map.copyOf(pocos);
		this.reservas = null;
	}

	/** Os hidrantes desta cidade (o contrato hidrantesPerto). */
	public List<Hidrante> hidrantes() {
		return this.hidrantes;
	}

	/**
	 * Onde os carros não devem ficar por causa da parte 3 ({estação de, até, lado de, até}, como as reservas): para o mod Carros (o
	 * NaCalcada, a moto e a bicicleta na calçada) e o integrador; as reservas de antes não as incluem.
	 */
	public List<double[]> reservasDaParte3(Trecho t) {
		List<double[]> r = new ArrayList<>();
		for (Objeto o : this.parte3) {
			if (!o.ruas().contains(t.semente())) {
				continue;
			}
			for (Bloco b : o.blocos()) {
				if (b.coisa() == Coisa.SAPATA || b.coisa() == Coisa.PLATAFORMA || b.coisa() == Coisa.LIVRE) {
					continue;
				}
				Posicao p = Povoados.posicao(t, b.x() + 0.5, b.z() + 0.5);
				if (p != null) {
					r.add(new double[] {p.estacao() - 0.5, p.estacao() + 0.5, p.lado() - 0.5, p.lado() + 0.5});
				}
			}
		}
		return r;
	}

	private void comParte3(List<Objeto> l, List<Hidrante> h) {
		this.parte3 = List.copyOf(l);
		this.hidrantes = List.copyOf(h);
		for (Objeto o : this.parte3) {
			java.util.Set<Long> chunks = new java.util.LinkedHashSet<>();
			for (Bloco b : o.blocos()) {
				chunks.add(chave(b.x() >> 4, b.z() >> 4));
			}
			for (long c : chunks) {
				this.parte3PorChunk.computeIfAbsent(c, k -> new ArrayList<>()).add(o);
			}
		}
	}

	/** As pinturas do chunk (cx, cz). */
	public List<Pintura> pinturasNoChunk(int cx, int cz) {
		return this.pinturasPorChunk.getOrDefault(chave(cx, cz), List.of());
	}

	/**
	 * Os pontos de ônibus do trecho (para a frente dos carros pôr o ônibus parado no ponto, na faixa do
	 * meio-fio do lado dele). Vazio se o trecho não é desta cidade ou não tem ponto.
	 */
	public List<Ponto> pontosDeOnibus(Trecho t) {
		return this.pontos.getOrDefault(t.semente(), List.of());
	}

	/**
	 * Os bicicletários do trecho (para a frente dos carros pôr a bicicleta presa, encostada no arco, na coluna do
	 * meio-fio ao lado dele). Vazio se o trecho não é de uma vila desta sinalização ou não tem bicicletário.
	 */
	public List<Bicicletario> bicicletarios(Trecho t) {
		return this.bicicletarios.getOrDefault(t.semente(), List.of());
	}

	/**
	 * Onde os carros não devem ficar no trecho: {estação de, estação até, lado de, lado até} de cada peça em
	 * pé (ou deitada) que fica na faixa dele (da pista até a borda da calçada). Para o mod dos carros
	 * descartar o carro que encostaria nela.
	 */
	public List<double[]> reservas(Trecho t) {
		Map<Long, List<double[]>> r = this.reservas;
		if (r == null) {
			r = new HashMap<>();
			for (Objeto o : this.objetos) {
				for (long semente : o.ruas()) {
					Trecho rua = this.ruas.get(semente);
					if (rua == null) {
						continue;
					}
					double[] caixa = null;
					for (Bloco b : o.blocos()) {
						if (b.coisa() == Coisa.LIVRE || b.coisa() == Coisa.SAPATA || b.coisa() == Coisa.PLATAFORMA) {
							continue;
						}
						Posicao p = Povoados.posicao(rua, b.x() + 0.5, b.z() + 0.5);
						if (p == null || Math.abs(p.lado()) >= rua.via().borda + 0.5 || p.estacao() < 0 || p.estacao() > rua.comprimento()) {
							continue;
						}
						if (caixa == null) {
							caixa = new double[] {p.estacao() - 0.5, p.estacao() + 0.5, p.lado() - 0.5, p.lado() + 0.5};
						} else {
							caixa[0] = Math.min(caixa[0], p.estacao() - 0.5);
							caixa[1] = Math.max(caixa[1], p.estacao() + 0.5);
							caixa[2] = Math.min(caixa[2], p.lado() - 0.5);
							caixa[3] = Math.max(caixa[3], p.lado() + 0.5);
						}
					}
					if (caixa != null) {
						r.computeIfAbsent(semente, k -> new ArrayList<>()).add(caixa);
					}
				}
			}
			for (Map.Entry<Long, List<double[]>> e : this.extras.entrySet()) {
				r.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).addAll(e.getValue());
			}
			// a 2R (30/10/2026): os poços das tampas sumidas, no fim (as de antes ficam na mesma ordem)
			for (Map.Entry<Long, List<double[]>> e : this.pocos2R.entrySet()) {
				r.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).addAll(e.getValue());
			}
			this.reservas = r;
		}
		return r.getOrDefault(t.semente(), List.of());
	}

	// ------------------------------------------------------------------------------ as juntas do poste
	/** Um lugar do plano (a chave da grade das juntas). */
	private record Lugar(int x, int y, int z) {
	}

	/**
	 * As juntas do poste no plano de uma peça (o pedido do dono de 07/10/2026: "O bloco de poste horizontal não se liga ao
	 * vertical, assim como o bloco do semáforo não se conecta ao poste horizontal"). O POSTE e o BRACO ainda sem forma
	 * (estado 0) ganham a da regra única (JuntasDoPoste.junta, a vizinhança no plano, nunca no mundo): o alto do poste
	 * dobra no COTOVELO para o braço, o braço onde pende uma cabeça leva a ABRAÇADEIRA. As formas já escolhidas pelo
	 * estrago (a ponta, a partida, o toco, o pé do caído) ficam; a peça deitada no chão (NO_CHAO) não entra na grade.
	 */
	public static List<Bloco> ligar(List<Bloco> blocos) {
		Map<Lugar, JuntasDoPoste.Tipo> tipos = new HashMap<>();
		for (Bloco b : blocos) {
			if (b.y() == NO_CHAO) {
				continue;
			}
			JuntasDoPoste.Tipo t = switch (b.coisa()) {
				case POSTE -> b.estado() == 0 ? JuntasDoPoste.Tipo.POSTE : JuntasDoPoste.Tipo.OUTRO;
				case BRACO -> (b.rumo() & 1) == 1 ? JuntasDoPoste.Tipo.BRACO_X : JuntasDoPoste.Tipo.BRACO_Z;
				case SEMAFORO -> b.marca() ? JuntasDoPoste.Tipo.PENDURADO : JuntasDoPoste.Tipo.OUTRO;
				case LIVRE -> JuntasDoPoste.Tipo.NADA;
				default -> JuntasDoPoste.Tipo.OUTRO;
			};
			tipos.put(new Lugar(b.x(), b.y(), b.z()), t);
		}
		JuntasDoPoste.Grade grade = (x, y, z) -> tipos.getOrDefault(new Lugar(x, y, z), JuntasDoPoste.Tipo.NADA);
		List<Bloco> ligados = new ArrayList<>(blocos.size());
		for (Bloco b : blocos) {
			if ((b.coisa() == Coisa.POSTE || b.coisa() == Coisa.BRACO) && b.estado() == 0 && b.y() != NO_CHAO) {
				JuntasDoPoste.Junta j = JuntasDoPoste.junta(grade, b.x(), b.y(), b.z());
				if (j.forma() != JuntasDoPoste.Forma.RETO) {
					ligados.add(new Bloco(b.x(), b.y(), b.z(), b.coisa(), j.rumo(), j.forma().ordinal(), b.marca(), b.ferrugem()));
					continue;
				}
			}
			ligados.add(b);
		}
		return ligados;
	}

	// ------------------------------------------------------------------------------ os rumos
	/** O rumo (0 norte, 1 leste, 2 sul, 3 oeste) do passo (dx, dz); na diagonal, o eixo maior. */
	public static int rumo(double dx, double dz) {
		if (Math.abs(dx) > Math.abs(dz)) {
			return dx > 0 ? 1 : 3;
		}
		return dz > 0 ? 2 : 0;
	}

	/** O passo de um bloco no rumo: {dx, dz}. */
	public static int[] passo(int rumo) {
		return switch (rumo & 3) {
			case 1 -> new int[] {1, 0};
			case 2 -> new int[] {0, 1};
			case 3 -> new int[] {-1, 0};
			default -> new int[] {0, -1};
		};
	}

	// ------------------------------------------------------------------------------ as entradas
	/** O mobiliário da vila: 'rodovias' são as que passam perto dela (a mesma lista da planta). */
	public static Sinalizacao daVila(PlantaDaVila planta, Povoados povoados, Greide greide, Desgaste desgaste, List<Trecho> rodovias) {
		return new Plano(povoados, greide, desgaste).cidade(planta.vila(), false, PlantaDaVila.PRACA, planta.ruas(), planta.predios(),
				planta.explosoes(), rodovias, t -> null);
	}

	/** O mobiliário da metrópole: das rodovias que terminam nela, só conta o pedaço de pé. */
	public static Sinalizacao daMetropole(PlantaDaMetropole planta, Povoados povoados, Greide greide, Desgaste desgaste, List<Trecho> rodovias) {
		return daMetropole(planta, povoados, greide, desgaste, rodovias, Set.of());
	}

	/**
	 * O mobiliário da metrópole com as regras da parte c desligadas (só as provas dos testes: ObrasDaQueda.Regra.MOBILIARIO desligada, o
	 * mobiliário não lê a queda).
	 */
	static Sinalizacao daMetropole(PlantaDaMetropole planta, Povoados povoados, Greide greide, Desgaste desgaste, List<Trecho> rodovias,
			Set<ObrasDaQueda.Regra> desligadas) {
		Plano plano = new Plano(povoados, greide, desgaste);
		// as bocas da rotatória do centro (07/10/2026): a placa de dê a preferência e a faixa de pedestre
		plano.rotatoria = planta.rotatoria();
		// a queda de avião dentro da metrópole (M4A2h-c): o plano dela, ou null (as outras 19 de cada 20)
		plano.queda = desligadas.contains(ObrasDaQueda.Regra.MOBILIARIO) ? null : planta.queda();
		// o metrô (a 2R: as estações dos compartilhados perto dos acessos, nenhum poço de tampa em cima das linhas)
		plano.metro = planta.metro();
		Sinalizacao s = plano.cidade(planta.metropole(), true, PlantaDaMetropole.PRACA, planta.ruas(), planta.predios(), planta.explosoes(), rodovias,
				planta::rodoviaConstruida);
		s.naQueda = List.copyOf(plano.naQueda);
		// o afundamento do metrô (M4A1c) abre a pista da avenida: entra nas reservas dela, e os carros desviam
		if (planta.metro() != null) {
			for (int[] b : planta.metro().afundamentos()) {
				for (Trecho rua : planta.ruas()) {
					Posicao meio = Povoados.posicao(rua, (b[0] + b[2]) / 2.0 + 0.5, (b[1] + b[3]) / 2.0 + 0.5);
					if (rua.via() != Via.AVENIDA || meio == null || Math.abs(meio.lado()) > Via.AVENIDA.meiaPista || meio.estacao() <= 0
							|| meio.estacao() >= rua.comprimento()) {
						continue;
					}
					Posicao a = Povoados.posicao(rua, b[0] + 0.5, b[1] + 0.5);
					Posicao c = Povoados.posicao(rua, b[2] + 0.5, b[3] + 0.5);
					s.extras.computeIfAbsent(rua.semente(), k -> new ArrayList<>()).add(new double[] {Math.min(a.estacao(), c.estacao()) - 0.5,
							Math.max(a.estacao(), c.estacao()) + 0.5, Math.min(a.lado(), c.lado()) - 0.5, Math.max(a.lado(), c.lado()) + 0.5});
					break;
				}
			}
		}
		return s;
	}

	/**
	 * As placas da rodovia: 'postos' são os prédios da beira dela (PlantaDaRodovia). Não pergunta a planta
	 * de nenhuma metrópole (a primeira vez dela para o servidor por segundos): a PARE de onde a rodovia
	 * acaba na metrópole é da sinalização da metrópole.
	 */
	public static Sinalizacao daRodovia(Trecho t, Povoados povoados, Greide greide, Desgaste desgaste, List<Predio> postos) {
		return daRodovia(t, povoados, greide, desgaste, postos, List.of(), List.of());
	}

	/**
	 * As placas da rodovia com a ferrovia (M4A1a, PassagensDaRodovia): nenhuma nos pedaços 'evitar' ({estação de, até}:
	 * as passagens e a cancela, com folga), e as 'reservas' da cancela entram nas reservas da rodovia (os carros desviam).
	 */
	public static Sinalizacao daRodovia(Trecho t, Povoados povoados, Greide greide, Desgaste desgaste, List<Predio> postos, List<double[]> evitar,
			List<double[]> reservas) {
		Plano p = new Plano(povoados, greide, desgaste);
		p.evitar = evitar;
		p.rodovia(t, postos);
		Sinalizacao s = p.fim();
		// a 2R (30/10/2026): o abrigo de alvenaria da beira das rodovias que chegam numa vila, à parte (a lista de antes fica igual)
		if (com.devilsden.ruinas.cidade.RegraDa2R.ativa()) {
			double[] dosPostos = new double[postos.size()];
			for (int i = 0; i < postos.size(); i++) {
				Predio q = postos.get(i);
				Posicao pq = Povoados.posicao(t, (q.x0() + q.x1() + 1) / 2.0, (q.z0() + q.z1() + 1) / 2.0);
				dosPostos[i] = pq == null ? -1e9 : pq.estacao();
			}
			p.rodovia2R(t, dosPostos);
			s.comParte2R(p.parte2R, p.tampas, p.estacoesDeAluguel, p.reservas2R);
		}
		if (!reservas.isEmpty()) {
			s.extras.put(t.semente(), List.copyOf(reservas));
		}
		return s;
	}

	// ------------------------------------------------------------------------------ a queda de avião (M4A2h-c)
	/**
	 * O quanto o semáforo está estragado, para o "no mínimo" do fogo (a tabela 4.8: "a estrutura ou pior"): o apagado e o torto ainda têm
	 * as cabeças de pé; a estrutura é só o ferro; o amassado, o caído e o sumido já estão no chão. ⚑ proposta do agente (a ordem do enum
	 * põe o caído antes da estrutura).
	 */
	static int danoDoSemaforo(EstadoDoPoste e) {
		return switch (e) {
			case APAGADO -> 0;
			case TORTO -> 1;
			case ESTRUTURA -> 2;
			case AMASSADO -> 3;
			case CAIDO -> 4;
			case SUMIDO -> 5;
		};
	}

	/**
	 * O estado do semáforo que a queda força (a tabela 4.8 do plano: o caído, o sumido, a estrutura), ou o de antes ('f' null: longe dela);
	 * no fogo ("a estrutura ou pior"), o de antes se já for tão estragado quanto.
	 */
	static EstadoDoPoste semaforoNaQueda(EstadoDoPoste antes, Forcado f) {
		if (f == null) {
			return antes;
		}
		EstadoDoPoste forcado = switch (f.estado()) {
			case CAIDO -> EstadoDoPoste.CAIDO;
			case SUMIDO, NAO_NASCE -> EstadoDoPoste.SUMIDO;
			default -> EstadoDoPoste.ESTRUTURA;
		};
		return f.noMinimo() && danoDoSemaforo(antes) >= danoDoSemaforo(forcado) ? antes : forcado;
	}

	/** O estado da placa que a queda força (a sumida, a caída, o toco); no fogo ("a caída ou pior"), o de antes se já for tão estragada. */
	static EstadoDaPlaca placaNaQueda(EstadoDaPlaca antes, Forcado f) {
		if (f == null) {
			return antes;
		}
		EstadoDaPlaca forcado = switch (f.estado()) {
			case SUMIDO, NAO_NASCE -> EstadoDaPlaca.SUMIDA;
			case TOCO -> EstadoDaPlaca.TOCO;
			default -> EstadoDaPlaca.CAIDA;
		};
		return f.noMinimo() && antes.ordinal() >= forcado.ordinal() ? antes : forcado;
	}

	/** O estado do abrigo que a queda força (o sumido, o destruído, a estrutura); no fogo ("a estrutura ou pior"), o de antes se já for. */
	static EstadoDoAbrigo abrigoNaQueda(EstadoDoAbrigo antes, Forcado f) {
		if (f == null) {
			return antes;
		}
		EstadoDoAbrigo forcado = switch (f.estado()) {
			case SUMIDO, NAO_NASCE -> EstadoDoAbrigo.SUMIDO;
			case ESTRUTURA -> EstadoDoAbrigo.ESTRUTURA;
			default -> EstadoDoAbrigo.DESTRUIDO;
		};
		return f.noMinimo() && antes.ordinal() >= forcado.ordinal() ? antes : forcado;
	}

	/** O tipo do objeto de cada placa (para a anotação da queda). */
	private static Tipo tipoDaPlaca(Coisa coisa) {
		return switch (coisa) {
			case PLACA_PARE -> Tipo.PARE;
			case PLACA_PEDESTRE -> Tipo.PEDESTRE;
			case PLACA_ATENCAO -> Tipo.ATENCAO;
			case PLACA_PREFERENCIA -> Tipo.PREFERENCIA;
			default -> Tipo.PONTO_METROPOLE;
		};
	}

	// ------------------------------------------------------------------------------ o planejamento
	/** Uma rua que chega no cruzamento: o trecho e o rumo de quem chega (u, de fora para o nó). */
	private record Aprox(Trecho t, int ux, int uz, Via via, double comprimento) {
	}

	/** A base de uma peça em pé na calçada: o y do primeiro bloco e se a laje debaixo vira sapata; 'asfalto' é o y do asfalto. */
	private record Base(int y, boolean sapata, int asfalto, boolean meio) {
	}

	private static final class Plano {
		private final Povoados povoados;
		private final Greide greide;
		private final Desgaste desgaste;
		private final List<Objeto> objetos = new ArrayList<>();
		private final List<Pintura> pinturas = new ArrayList<>();
		private final Map<Long, List<Ponto>> pontos = new LinkedHashMap<>();
		private final Map<Long, List<Bicicletario>> bicicletarios = new LinkedHashMap<>();
		private List<Predio> predios = List.of();
		private final Map<Long, Trecho> ruas = new LinkedHashMap<>();
		private Povoado centro;
		private boolean metropole;
		private int praca;
		private List<Trecho> rodovias = List.of();
		private Function<Trecho, double[]> dePe = t -> null;
		private List<Explosao> explosoes = List.of();
		private final List<Arquiteto.Desabamento> desabamentos = new ArrayList<>();
		private final Map<Long, List<Trecho>> incidentes = new LinkedHashMap<>();
		/** Os pedaços da rodovia ({estação de, até}) sem placa: as passagens da ferrovia e a cancela (M4A1a). */
		private List<double[]> evitar = List.of();
		/** A rotatória do centro da metrópole (07/10/2026), ou null (a vila, a rodovia). */
		private Rotatoria rotatoria;
		/** A queda de avião da metrópole (M4A2h-c), ou null (a vila, a rodovia, as outras 19 de cada 20 metrópoles). */
		private QuedaNaMetropole.Plano queda;
		/** O que a queda mudou (Sinalizacao.naQueda). */
		private final List<NaQueda> naQueda = new ArrayList<>();

		Plano(Povoados povoados, Greide greide, Desgaste desgaste) {
			this.povoados = povoados;
			this.greide = greide;
			this.desgaste = desgaste;
		}

		/** A coluna mais atingida pela queda entre 'colunas' ({x, z}): a de zona mais forte (o núcleo, o monte, o voo baixo, a asa baixa, o fogo); null se todas fora. */
		private int[] pior(List<int[]> colunas) {
			int[] pior = null;
			Zona zp = Zona.FORA;
			for (int[] c : colunas) {
				Zona z = this.queda.zona(c[0], c[1]);
				if (z.ordinal() < zp.ordinal()) {
					zp = z;
					pior = c;
				}
			}
			return pior;
		}

		/** O estado forçado do objeto pela queda na coluna mais atingida da pegada ({x, z, a zona}), ou null (sem queda ou longe dela). */
		private Forcado forcado(QuedaNaMetropole.Objeto o, int[] decide) {
			return this.queda == null || decide == null ? null : this.queda.estadoDoObjeto(o, decide[0], decide[1]);
		}

		/** Alguma peça (a coluna de algum bloco, a deitada no chão inclusive) cai no núcleo ou num monte da queda? */
		private boolean encosta(List<Bloco> blocos) {
			if (this.queda == null) {
				return false;
			}
			for (Bloco b : blocos) {
				Zona z = this.queda.zona(b.x(), b.z());
				if (z == Zona.NUCLEO || z == Zona.MONTE) {
					return true;
				}
			}
			return false;
		}

		/** Anota o que a queda fez com o objeto (Sinalizacao.naQueda). */
		private void anotar(Tipo tipo, QuedaNaMetropole.Objeto o, int x, int z, String antes, Forcado f, String depois) {
			this.naQueda.add(new NaQueda(tipo, o, x, z, this.queda.zona(x, z), antes, f == null ? "-" : f.estado().name().toLowerCase(Locale.ROOT)
					+ (f.noMinimo() ? " ou pior" : ""), depois));
		}

		/** As linhas da faixa de pedestre fora do núcleo e dos montes da queda (a faixa não é pintada neles). */
		private List<Pintura> foraDaQueda(List<Pintura> linhas, int x, int z) {
			if (this.queda == null) {
				return linhas;
			}
			List<Pintura> fora = new ArrayList<>(linhas.size());
			for (Pintura p : linhas) {
				Zona zo = this.queda.zona(p.x(), p.z());
				if (zo != Zona.NUCLEO && zo != Zona.MONTE) {
					fora.add(p);
				}
			}
			if (fora.size() < linhas.size()) {
				this.anotar(Tipo.FAIXA, null, x, z, linhas.size() + " linhas", null, fora.isEmpty() ? "nao_nasce" : "apagada, " + fora.size() + " linhas");
			}
			return fora;
		}

		private double dado(long a, long b, long canal) {
			return this.povoados.dado(a, b, canal);
		}

		Sinalizacao fim() {
			return new Sinalizacao(this.objetos, this.pinturas, this.pontos, this.bicicletarios, this.ruas);
		}

		// ------------------------------------------------------------------------- a cidade
		Sinalizacao cidade(Povoado centro, boolean metropole, int praca, List<Trecho> lista, List<Predio> predios, List<Explosao> explosoes,
				List<Trecho> rodovias, Function<Trecho, double[]> dePe) {
			this.centro = centro;
			this.metropole = metropole;
			this.praca = praca;
			this.rodovias = rodovias;
			this.dePe = dePe;
			this.explosoes = explosoes;
			this.predios = predios;
			for (Predio p : predios) {
				Arquiteto.Desabamento d = Arquiteto.desabamento(p);
				if (d != null) {
					this.desabamentos.add(d);
				}
			}
			Map<Long, Povoado> nos = new LinkedHashMap<>();
			for (Trecho t : lista) {
				this.ruas.put(t.semente(), t);
				for (Povoado no : new Povoado[] {t.a(), t.b()}) {
					long k = chave(no.x(), no.z());
					nos.putIfAbsent(k, no);
					this.incidentes.computeIfAbsent(k, c -> new ArrayList<>()).add(t);
				}
			}
			for (Map.Entry<Long, List<Trecho>> e : this.incidentes.entrySet()) {
				Povoado no = nos.get(e.getKey());
				if (e.getValue().size() < 3 || no.equals(centro) || this.pertoDeRodovia(no.x() + 0.5, no.z() + 0.5, 30)) {
					continue;
				}
				this.no(no, e.getValue());
			}
			if (metropole) {
				this.pontosDaMetropole(lista);
				this.chegadas(lista);
				if (this.rotatoria != null) {
					this.rotatoria(this.rotatoria);
				}
			} else {
				this.pontosDaVila(lista);
				// depois de todo o resto da vila: o bicicletário foge das peças que já estão na calçada
				this.bicicletariosDaVila(lista);
			}
			// a rua da parte 3 (a frente 1R, 18/10/2026): depois de tudo, com o sal próprio, numa lista à parte (nada de antes muda)
			if (!com.devilsden.ruinas.cidade.RegraDaParte3.antes()) {
				this.rua3(lista);
			}
			// a rua da 2R (a frente 2R, 30/10/2026): depois da 1R, com o sal próprio, numa lista à parte (nada de antes nem da 1R muda)
			if (com.devilsden.ruinas.cidade.RegraDa2R.ativa()) {
				this.rua2R(lista);
			}
			Sinalizacao s = this.fim();
			s.comParte3(this.parte3, this.hidrantes);
			s.comParte2R(this.parte2R, this.tampas, this.estacoesDeAluguel, this.reservas2R);
			return s;
		}

		// ------------------------------------------------------------------------- a rua da parte 3 (a frente 1R, 18/10/2026)
		/** Os hidrantes por trecho e lado: a avenida e a rua da metrópole, a cruz principal e as outras ruas da vila. ⚑ proposta do agente */
		static final double HIDRANTE_NA_AVENIDA = 0.45, HIDRANTE_NA_RUA = 0.10, HIDRANTE_NA_CRUZ = 0.18, HIDRANTE_NA_VILA = 0.04;
		/** Os orelhões perto das esquinas, por trecho e lado (a avenida, a rua da metrópole, a cruz, as outras da vila). ⚑ */
		static final double ORELHAO_NA_AVENIDA = 0.10, ORELHAO_NA_RUA = 0.04, ORELHAO_NA_CRUZ = 0.10, ORELHAO_NA_VILA = 0.02;

		private final List<Objeto> parte3 = new ArrayList<>();
		private final List<Hidrante> hidrantes = new ArrayList<>();
		private java.util.Set<Long> ocupadas3;
		/** A caixa de cada rua da cidade ({x0, z0, x1, z1}, na ordem da lista): a fachada só pergunta a posição às ruas perto dela. */
		private double[][] caixas3;

		/** O dado da rua da parte 3: a semente misturada com o sal próprio. */
		private double d3(long a, long b, long canal) {
			return this.povoados.dado(Povoados.mistura(a ^ SAL_DA_RUA_3), b, canal);
		}

		/**
		 * OS HIDRANTES E OS ORELHÕES (a decoração parte 3: o hidrante_de_coluna, EM 33; o orelhao, RU 37; ⚑ os números são proposta do agente):
		 * - o hidrante, no meio-fio, de frente para a rua: comum na avenida (45% por trecho e lado), menos na rua (10%), na cruz da vila (18%) e
		 *   nas outras ruas dela (4%); na frente do quartel dos bombeiros (60%), do hospital, do shopping, da escola, do mercado e do galpão (25%
		 *   cada). Inteiro 40%, desbotado 25%, sem as tampas 15%, torto 12% e arrancado 8% (perto de uma explosão, torto 35% e arrancado 40%);
		 *   prata 5%; a ferrugem a dos veículos (pouca 35%, média 40%, muita 25%);
		 * - o orelhão, no meio-fio, com a abertura para a calçada: ocasional, perto das esquinas (10% por trecho e lado na avenida e na cruz da
		 *   vila, 4% na rua, 2% nas outras ruas da vila), na frente do hospital e da escola (30%), em 30% das praças da vila e logo depois de 15%
		 *   dos abrigos; a fileira de dois em 25% dos da praça, do hospital e da escola. Inteiro 25%, o fone pendurado 20%, sem o fone 18%, sem o
		 *   aparelho 12%, rachado 12%, torto 8% e caído 5%; laranja 70%, azul 18%, verde 8% e amarelo 4%.
		 * Cada peça longe das esquinas (a margem do bicicletário), dos postes de luz (o pé e o caído), das rodovias, dos pontos, do monte de
		 * entulho e de qualquer peça (a de antes ou a nova) a menos de um bloco; na cidade da queda, nunca no núcleo nem nos montes.
		 */
		private void rua3(List<Trecho> lista) {
			this.ocupadas3 = new java.util.HashSet<>();
			this.caixas3 = new double[lista.size()][];
			for (int i = 0; i < lista.size(); i++) {
				Trecho t = lista.get(i);
				double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
				for (int k = 0; k < t.xs().length; k++) {
					c[0] = Math.min(c[0], t.xs()[k]);
					c[1] = Math.min(c[1], t.zs()[k]);
					c[2] = Math.max(c[2], t.xs()[k]);
					c[3] = Math.max(c[3], t.zs()[k]);
				}
				this.caixas3[i] = c;
			}
			for (Objeto o : this.objetos) {
				for (Bloco b : o.blocos()) {
					this.ocupadas3.add(chave(b.x(), b.z()));
				}
			}
			// 1. os hidrantes das ruas
			for (Trecho t : lista) {
				for (int lado = -1; lado <= 1; lado += 2) {
					double chance = this.metropole ? (t.via() == Via.AVENIDA ? HIDRANTE_NA_AVENIDA : HIDRANTE_NA_RUA)
							: this.daCruz(t) ? HIDRANTE_NA_CRUZ : HIDRANTE_NA_VILA;
					if (this.d3(t.semente(), lado, 2150) >= chance) {
						continue;
					}
					int de = (int) Math.ceil(this.margem(t.a(), t));
					int ate = (int) Math.floor(t.comprimento() - this.margem(t.b(), t));
					if (ate >= de) {
						this.hidrante(lista, t, lado, de + (int) (this.d3(t.semente(), lado, 2151) * (ate - de + 1)),
								t.via() == Via.AVENIDA ? "avenida" : "rua");
					}
				}
			}
			// 2. os hidrantes e os orelhões da frente dos prédios
			for (Predio p : this.predios) {
				double hid = switch (p.tipo()) {
					case BOMBEIROS -> 0.60;
					case HOSPITAL, SHOPPING, ESCOLA, MERCADO, GALPAO -> 0.25;
					default -> 0;
				};
				double ore = p.tipo() == Predio.Tipo.HOSPITAL || p.tipo() == Predio.Tipo.ESCOLA ? 0.30 : 0;
				if (hid == 0 && ore == 0) {
					continue;
				}
				Object[] rp = this.ruaDaFachada(p, lista);
				if (rp == null) {
					continue;
				}
				Trecho rua = (Trecho) rp[0];
				Posicao pos = (Posicao) rp[1];
				int lado = pos.lado() >= 0 ? 1 : -1;
				String onde = p.tipo().name().toLowerCase(Locale.ROOT);
				if (this.d3(p.semente(), 0, 2155) < hid) {
					int desvio = 2 + (int) (this.d3(p.semente(), 1, 2156) * 4);
					this.hidrante(lista, rua, lado, (int) Math.round(pos.estacao()) + (this.d3(p.semente(), 2, 2156) < 0.5 ? desvio : -desvio), onde);
				}
				if (this.d3(p.semente(), 0, 2165) < ore) {
					int desvio = 4 + (int) (this.d3(p.semente(), 1, 2166) * 4);
					int s0 = (int) Math.round(pos.estacao()) + (this.d3(p.semente(), 2, 2166) < 0.5 ? desvio : -desvio);
					this.orelhoes(lista, rua, lado, s0, this.d3(p.semente(), 0, 2164) < 0.25 ? 2 : 1, onde);
				}
			}
			// 3. os orelhões perto das esquinas
			for (Trecho t : lista) {
				for (int lado = -1; lado <= 1; lado += 2) {
					double chance = this.metropole ? (t.via() == Via.AVENIDA ? ORELHAO_NA_AVENIDA : ORELHAO_NA_RUA)
							: this.daCruz(t) ? ORELHAO_NA_CRUZ : ORELHAO_NA_VILA;
					if (this.d3(t.semente(), lado, 2160) >= chance) {
						continue;
					}
					boolean noComeco = this.d3(t.semente(), lado, 2161) < 0.5;
					int passo = (int) (this.d3(t.semente(), lado, 2162) * 3);
					int s = noComeco ? (int) Math.ceil(this.margemDoBicicletario(t.a(), t)) + passo
							: (int) Math.floor(t.comprimento() - this.margemDoBicicletario(t.b(), t)) - passo;
					this.orelhoes(lista, t, lado, s, 1, "esquina");
				}
			}
			// 4. a praça da vila e os abrigos da metrópole
			if (!this.metropole && this.d3(this.centro.semente(), 0, 2167) < 0.30) {
				List<Trecho> daPraca = new ArrayList<>();
				for (Trecho t : lista) {
					if (t.a().equals(this.centro) || t.b().equals(this.centro)) {
						daPraca.add(t);
					}
				}
				if (!daPraca.isEmpty()) {
					Trecho t = daPraca.get((int) (this.d3(this.centro.semente(), 1, 2167) * daPraca.size()));
					double m = this.margem(this.centro, t);
					int s = t.a().equals(this.centro) ? (int) Math.ceil(m) + 1 : (int) Math.floor(t.comprimento() - m) - 1;
					this.orelhoes(lista, t, this.d3(this.centro.semente(), 2, 2167) < 0.5 ? 1 : -1, s,
							this.d3(this.centro.semente(), 3, 2167) < 0.25 ? 2 : 1, "praca");
				}
			}
			if (this.metropole) {
				for (Map.Entry<Long, List<Ponto>> e : this.pontos.entrySet()) {
					Trecho t = this.ruas.get(e.getKey());
					for (Ponto pt : e.getValue()) {
						if (t == null || !pt.abrigo() || this.d3(t.semente(), (long) pt.estacao() * 4 + pt.lado() + 1, 2168) >= 0.15) {
							continue;
						}
						int s = pt.lado() > 0 ? (int) pt.estacao() + pt.comprimento() + 3 : (int) pt.estacao() - 4;
						this.orelhoes(lista, t, pt.lado(), s, 1, "ponto");
					}
				}
			}
		}

		// ------------------------------------------------------------------------- a rua da 2R (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026)
		/** O metrô da metrópole (as estações dos compartilhados perto dos acessos; nenhum poço de tampa em cima dele), ou null. */
		private com.devilsden.ruinas.cidade.PlantaDoMetro metro;
		private final List<Objeto> parte2R = new ArrayList<>();
		private final List<Tampa> tampas = new ArrayList<>();
		private final Map<Long, List<EstacaoDeAluguel>> estacoesDeAluguel = new LinkedHashMap<>();
		private final Map<Long, List<double[]>> reservas2R = new LinkedHashMap<>();
		private java.util.Set<Long> ocupadas2R = new java.util.HashSet<>();

		/** O dado da rua da 2R: a semente misturada com o sal próprio (os canais 2250 a 2279). */
		private double d2r(long a, long b, long canal) {
			return this.povoados.dado(Povoados.mistura(a ^ SAL_DA_RUA_2R), b, canal);
		}

		/** O ponto (x, z) da coluna da rua reta: a estação s, o lado (+1 ou −1) e o afastamento o do meio dela. */
		private static int[] col(Trecho t, int s, int lado, int o) {
			int ux = Integer.signum(t.b().x() - t.a().x());
			int uz = Integer.signum(t.b().z() - t.a().z());
			return new int[] {t.a().x() + ux * s - uz * lado * o, t.a().z() + uz * s + ux * lado * o};
		}

		/**
		 * A RUA DA 2R (a decoração parte 3, a onda 2, a frente 2R; ⚑ os números são proposta do agente), depois da rua da parte 3 da 1R, numa
		 * lista À PARTE (parte2R), com o sal próprio (SAL_DA_RUA_2R): as ESTAÇÕES DOS COMPARTILHADOS (só na metrópole, metade perto dos acessos
		 * do metrô), os ABRIGOS DE ALVENARIA (nos pontos de placa da vila), a BANCA DE JORNAL (na praça da vila e num canto da rotatória), a
		 * SIRENE DE ALERTA (na praça da vila e na beira da rotatória) e as TAMPAS (a de ferro nas faixas, a grelha na sarjeta antes das esquinas,
		 * a caixa na calçada). Nada de antes muda: as listas de antes, os pontos e as peças da 1R ficam iguais; as peças novas fogem delas e umas
		 * das outras. Só as reservas dos carros ganham os poços das tampas sumidas (os carros desviam deles).
		 */
		private void rua2R(List<Trecho> lista) {
			this.ocupadas2R = new java.util.HashSet<>();
			for (Objeto o : this.objetos) {
				for (Bloco b : o.blocos()) {
					this.ocupadas2R.add(chave(b.x(), b.z()));
				}
			}
			for (Objeto o : this.parte3) {
				for (Bloco b : o.blocos()) {
					this.ocupadas2R.add(chave(b.x(), b.z()));
				}
			}
			if (this.metropole) {
				this.estacoesDeAluguel(lista);
			} else {
				this.abrigosDaVila();
			}
			this.bancaESirene();
			this.tampasDaCidade(lista);
		}

		/** O índice das ruas da cidade por célula de 32 (a lista da conta da 2R, na ordem dela): o Leito.em só nas ruas que podem cobrir a coluna. */
		private List<Trecho> indice2RDe;
		private Map<Long, List<Trecho>> indice2R;

		/**
		 * O Leito da coluna (x, z) entre as ruas da lista, igual ao Leito.em(lista, x, z) (as ruas cuja caixa, alargada da borda e do talude,
		 * cobre a célula, na mesma ordem: o mesmo empate), sem perguntar a todas (a conta da 2R pergunta ~20 mil colunas numa metrópole).
		 */
		private Leito leito2R(List<Trecho> lista, int x, int z) {
			if (this.indice2RDe != lista) {
				this.indice2RDe = lista;
				this.indice2R = new HashMap<>();
				for (Trecho t : lista) {
					double m = t.via().borda + Estrada.TALUDE + 1;
					double x0 = Double.MAX_VALUE;
					double x1 = -Double.MAX_VALUE;
					double z0 = Double.MAX_VALUE;
					double z1 = -Double.MAX_VALUE;
					for (int i = 0; i < t.xs().length; i++) {
						x0 = Math.min(x0, t.xs()[i]);
						x1 = Math.max(x1, t.xs()[i]);
						z0 = Math.min(z0, t.zs()[i]);
						z1 = Math.max(z1, t.zs()[i]);
					}
					for (int cx = (int) Math.floor((x0 - m) / 32); cx <= (int) Math.floor((x1 + m) / 32); cx++) {
						for (int cz = (int) Math.floor((z0 - m) / 32); cz <= (int) Math.floor((z1 + m) / 32); cz++) {
							this.indice2R.computeIfAbsent(chave(cx, cz), k -> new ArrayList<>()).add(t);
						}
					}
				}
			}
			List<Trecho> l = this.indice2R.get(chave(Math.floorDiv(x, 32), Math.floorDiv(z, 32)));
			return l == null ? null : Leito.em(l, x, z);
		}

		private void ocupar2R(List<Bloco> bl) {
			for (Bloco b : bl) {
				this.ocupadas2R.add(chave(b.x(), b.z()));
			}
		}

		/** A coluna (x, z) da calçada do trecho t serve para uma peça da 2R: a calçada dele, longe das esquinas, dos postes, dos pontos e das peças. */
		private boolean cabe2R(List<Trecho> lista, Trecho t, int lado, int s, int o, boolean vizinhas) {
			if (s < Math.ceil(this.margemDoBicicletario(t.a(), t)) || s > t.comprimento() - this.margemDoBicicletario(t.b(), t)) {
				return false;
			}
			if (this.posteDeLuz(t, s, lado, 2) || this.posteCaido(t, s - 1, s + 1, lado)) {
				return false;
			}
			for (Ponto p : this.pontos.getOrDefault(t.semente(), List.of())) {
				if (p.lado() == lado && s >= p.estacao() - 2 && s <= p.estacao() + p.comprimento() + 1) {
					return false;
				}
			}
			int[] c = col(t, s, lado, o);
			for (int dx = vizinhas ? -1 : 0; dx <= (vizinhas ? 1 : 0); dx++) {
				for (int dz = vizinhas ? -1 : 0; dz <= (vizinhas ? 1 : 0); dz++) {
					if (this.ocupadas2R.contains(chave(c[0] + dx, c[1] + dz))) {
						return false;
					}
				}
			}
			Leito l = this.leito2R(lista, c[0], c[1]);
			return l != null && l.rua() == t && l.faixa() == Leito.Faixa.CALCADA && !this.soterrado(c[0], c[1]) && !this.pertoDeRodovia(c[0] + 0.5,
					c[1] + 0.5, 20) && (this.queda == null || this.queda.zona(c[0], c[1]) == Zona.FORA);
		}

		// ......................................................................... as estações dos compartilhados (RU 15)
		/** As cores da frota de aluguel (a mesma dos patinetes da cidade): 0 vermelho, 1 azul, 2 verde, 3 amarelo. */
		private int corDaFrota() {
			return (int) (this.d2r(this.centro.semente(), 1, 2254) * 4);
		}

		/**
		 * AS ESTAÇÕES DOS COMPARTILHADOS da metrópole (a estacao_de_compartilhados, RU 15; ⚑): de 6 a 9 por cidade (o raio/60), metade perto
		 * dos acessos do metrô (a calçada da avenida ao lado do lote do acesso), o resto nas calçadas das avenidas (70%) e das ruas; nunca duas a
		 * menos de 60 blocos. Cada uma: a DOCA de 6 a 12 travas no meio-fio, o TOTEM numa ponta, e a ZONA DOS PATINETES pintada (2 × 4) depois
		 * dele, às vezes com os postes de recarga (40%). Nenhuma na vila (a vila tem o bicicletário).
		 */
		private void estacoesDeAluguel(List<Trecho> lista) {
			long sm = this.centro.semente();
			// pelo raio SORTEADO e pela área (a J2, 26/11/2026: no disco 30% maior, a densidade de antes; de ~8 a ~12)
			int alvo = this.centro.pelaArea(Math.max(6, Math.min(9, this.centro.raioSorteado() / 60 + (int) (this.d2r(sm, 0, 2250) * 2))),
					Povoados.Densidade.COMPARTILHADOS);
			int cor = this.corDaFrota();
			List<double[]> meios = new ArrayList<>();
			int postas = 0;
			if (this.metro != null && !this.metro.acessos().isEmpty()) {
				List<com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso> acessos = this.metro.acessos();
				int n = acessos.size();
				int k0 = (int) (this.d2r(sm, 2, 2250) * n);
				for (int i = 0; i < n && postas < (alvo + 1) / 2; i++) {
					com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso a = acessos.get((k0 + i) % n);
					if (this.d2r(a.semente(), 3, 2250) >= 0.6) {
						continue;
					}
					double cx = (a.x0() + a.x1()) / 2.0 + 0.5;
					double cz = (a.z0() + a.z1()) / 2.0 + 0.5;
					Trecho melhor = null;
					Posicao pm = null;
					for (Trecho t : lista) {
						Posicao q = Povoados.posicao(t, cx, cz);
						if (q == null || Math.abs(q.lado()) > t.via().borda + 12 || q.estacao() < 0 || q.estacao() > t.comprimento()) {
							continue;
						}
						if (pm == null || Math.abs(q.lado()) < Math.abs(pm.lado())) {
							melhor = t;
							pm = q;
						}
					}
					if (melhor != null && this.estacaoDeAluguel(lista, melhor, pm.lado() >= 0 ? 1 : -1, (int) Math.round(pm.estacao()), cor, meios,
							"perto do metrô")) {
						postas++;
					}
				}
			}
			for (int k = 0; postas < alvo && k < 600; k++) {
				Trecho t = lista.get((int) (this.d2r(sm, 100 + k, 2250) * lista.size()));
				if (t.via() != Via.AVENIDA && this.d2r(sm, 900 + k, 2250) < 0.7) {
					continue;
				}
				int lado = this.d2r(sm, 200 + k, 2250) < 0.5 ? 1 : -1;
				double de = this.margemDoBicicletario(t.a(), t);
				double ate = t.comprimento() - this.margemDoBicicletario(t.b(), t);
				if (ate - de < 24) {
					continue;
				}
				int s = (int) (de + 10 + this.d2r(sm, 300 + k, 2250) * (ate - de - 20));
				if (this.estacaoDeAluguel(lista, t, lado, s, cor, meios, t.via() == Via.AVENIDA ? "avenida" : "rua")) {
					postas++;
				}
			}
		}

		/** Uma estação perto da estação sAlvo do trecho (deslizando até 12 para cada lado); diz se coube. */
		private boolean estacaoDeAluguel(List<Trecho> lista, Trecho t, int lado, int sAlvo, int cor, List<double[]> meios, String onde) {
			long ts = t.semente();
			long k = sAlvo * 4L + lado + 2;
			int n = 6 + (int) (this.d2r(ts, k, 2251) * 7);
			boolean recarga = this.d2r(ts, k, 2253) < 0.40;
			// a doca (n), o totem (1), a folga (1), a zona (4) e, com a recarga, a fileira dos postes (1)
			int comprimento = n + 6 + (recarga ? 1 : 0);
			int oF = (int) Math.ceil(t.via().meiaPista);
			int oT = oF + 1;
			int s0 = Integer.MIN_VALUE;
			busca:
			for (int d : new int[] {0, 4, -4, 8, -8, 12, -12}) {
				int c0 = sAlvo - comprimento / 2 + d;
				for (int i = 0; i < comprimento; i++) {
					if (!this.cabe2R(lista, t, lado, c0 + i, oF, true) || !this.cabe2R(lista, t, lado, c0 + i, oT, true)) {
						continue busca;
					}
				}
				int[] m = col(t, c0 + comprimento / 2, lado, oF);
				for (double[] outra : meios) {
					if (Math.hypot(outra[0] - m[0], outra[1] - m[1]) < 60) {
						return false;
					}
				}
				s0 = c0;
				break;
			}
			if (s0 == Integer.MIN_VALUE) {
				return false;
			}
			List<Trecho> soEle = List.of(t);
			int ux = Integer.signum(t.b().x() - t.a().x());
			int uz = Integer.signum(t.b().z() - t.a().z());
			int nx = -uz * lado;
			int nz = ux * lado;
			int paraARua = rumo(-nx, -nz);
			List<Bloco> bl = new ArrayList<>();
			int inteiras = 0;
			int[] m = col(t, s0 + n / 2, lado, oF);
			boolean perto = this.explosaoPerto(m[0], (int) Math.floor(this.greide.altura(t, s0 + n / 2.0)) + 2, m[1]) != null;
			// a doca: as travas no meio-fio, a garra virada para a rua
			for (int i = 0; i < n; i++) {
				int[] c = col(t, s0 + i, lado, oF);
				double u = this.d2r(ts, k * 64 + i, 2251);
				int e = perto ? (u < 0.4 ? 0 : u < 0.7 ? 1 : 2) : u < 0.80 ? 0 : u < 0.92 ? 1 : 2;
				if (e == 0) {
					inteiras |= 1 << i;
				}
				this.deParte3(soEle, bl, c[0], c[1], Coisa.TRAVA, paraARua, e | cor << 2, false, 0);
			}
			// o totem na ponta: inteiro, a tela estilhaçada, sem o painel solar (levado), caído (para dentro), só a chapa
			int sT = s0 + n;
			int[] ct = col(t, sT, lado, oF);
			double ut = this.d2r(ts, k, 2252);
			int et = ut < 0.20 ? 0 : ut < 0.50 ? 1 : ut < 0.80 ? 2 : ut < 0.92 ? 3 : 4;
			int yT = this.deParte3(soEle, bl, ct[0], ct[1], Coisa.TOTEM, paraARua, Math.min(3, et) | cor << 2, false, 0);
			if (et <= 2) {
				bl.add(new Bloco(ct[0], yT + 1, ct[1], Coisa.TOTEM, paraARua, et | cor << 2 | 1 << 4, true));
			} else if (et == 3) {
				int[] cd = col(t, sT, lado, oT);
				this.deParte3(soEle, bl, cd[0], cd[1], Coisa.TOTEM, rumo(nx, nz), 3 | cor << 2 | 1 << 4, true, 0);
			}
			// a zona dos patinetes: o retângulo pintado de 2 × 4 depois da folga, o pictograma numa célula de dentro
			int z0 = sT + 2;
			boolean apagada = this.d2r(ts, k + 1, 2253) < 0.5;
			int[] pista = {-nx, -nz};
			int[] dentro = {nx, nz};
			int[] tras = {-ux, -uz};
			int[] frente = {ux, uz};
			for (int i = 0; i < 4; i++) {
				for (int o : new int[] {oF, oT}) {
					int[] c = col(t, z0 + i, lado, o);
					int[] lateral = o == oF ? pista : dentro;
					int forma;
					int r;
					if (i == 0 || i == 3) {
						int[] fim = i == 0 ? tras : frente;
						forma = 1;
						// o canto: as linhas no norte e no oeste do desenho; o oeste é a esquerda (o anti-horário) do norte
						r = rumo(lateral[0], lateral[1]);
						if (!(fim[0] == lateral[1] && fim[1] == -lateral[0])) {
							r = rumo(fim[0], fim[1]);
						}
					} else if (i == 2 && o == oT) {
						forma = 2;
						r = rumo(frente[0], frente[1]);
					} else {
						forma = 0;
						r = rumo(lateral[0], lateral[1]);
					}
					Base b = this.base(Leito.em(soEle, c[0], c[1]), c[0], c[1]);
					bl.add(new Bloco(c[0], b.y(), c[1], Coisa.PINTURA_NO_CHAO, r, forma | (apagada ? 1 : 0) << 2 | (b.sapata() ? 1 : 0) << 3, false));
				}
			}
			if (recarga) {
				for (int o : new int[] {oT, oF}) {
					if (o == oF && this.d2r(ts, k + 2, 2253) < 0.5) {
						continue;
					}
					int[] c = col(t, z0 + 4, lado, o);
					this.deParte3(soEle, bl, c[0], c[1], Coisa.RECARGA, rumo(frente[0], frente[1]), (this.d2r(ts, k + o, 2253) < 0.3 ? 1 : 0) | cor << 1, false, 0);
				}
			}
			if (this.encosta(bl)) {
				return false;
			}
			this.ocupar2R(bl);
			meios.add(new double[] {m[0], m[1]});
			String[] totens = {"inteiro", "tela_estilhacada", "sem_painel_solar", "caido", "so_a_chapa"};
			this.parte2R.add(new Objeto(Tipo.ESTACAO_DE_ALUGUEL, n + " travas (" + Integer.bitCount(inteiras) + " inteiras), totem " + totens[et]
					+ (apagada ? ", a zona apagada" : "") + (recarga ? ", com a recarga" : "") + ", " + onde, m[0], yT, m[1], paraARua, bl, List.of(ts)));
			this.estacoesDeAluguel.computeIfAbsent(ts, c -> new ArrayList<>()).add(new EstacaoDeAluguel(s0, n, lado, oF, inteiras, sT, z0, 4, oF, oT, cor));
			return true;
		}

		// ......................................................................... os abrigos de alvenaria da vila (RU 21)
		/**
		 * OS ABRIGOS DE ALVENARIA da vila (o abrigo_de_alvenaria, RU 21; ⚑): em 35% dos pontos de placa, o abrigo de 3 ou 4 de frente ao lado
		 * da placa (a 1 de folga, depois dela ou antes): a parede do fundo na coluna de dentro da calçada, as duas do lado, o banco de concreto ao
		 * longo do fundo, o teto de laje e o pictograma do ônibus pintado na parede do lado que dá para a placa. O material: o reboco com a barra
		 * azul, o pintado de amarelo ou de verde, o tijolo, o reboco liso; na vila da Floresta Morta, a madeira (as tábuas mortas e a telha) em
		 * 60%. O estado: inteiro 45% (metade com a pintura descascada), sem o teto 20%, meio desabado 15%, só o banco 10%, e 10% de pé sem o
		 * pictograma; perto de uma explosão, desabado ou só o banco.
		 */
		private void abrigosDaVila() {
			int madeira = 0;
			int total = 0;
			for (Predio p : this.predios) {
				if (p.tipo() == Predio.Tipo.CASA || p.tipo() == Predio.Tipo.SOBRADO) {
					total++;
					if (p.estilo() == Predio.Estilo.MADEIRA) {
						madeira++;
					}
				}
			}
			boolean daFloresta = total > 0 && madeira * 4 >= total;
			for (Map.Entry<Long, List<Ponto>> e : this.pontos.entrySet()) {
				Trecho t = this.ruas.get(e.getKey());
				if (t == null) {
					continue;
				}
				for (Ponto pt : e.getValue()) {
					// o sorteio em 50%: um em cada dois não cabe (o poste, o vizinho, a encosta), e o medido fica perto de 1 em 4
					if (!pt.abrigo() && this.d2r(t.semente(), (long) pt.estacao() * 4 + pt.lado() + 1, 2255) < 0.50) {
						this.abrigoDeAlvenaria(t, pt, daFloresta);
					}
				}
			}
		}

		/** As peças do abrigo (o Mobiliario.estado: Coisa.PAREDE2R e o índice). */
		static final int REBOCO = 0, REBOCO_RACHADO = 1, TIJOLO = 2, MADEIRA = 3, PINTADO_AMARELO = 4, PINTADO_VERDE = 5, BARRA_AZUL = 6, BANCO_DE_CONCRETO = 8,
				LAJE_DO_TETO = 9, TELHA_DO_TETO = 10, ENTULHO_SOLTO = 11;

		private void abrigoDeAlvenaria(Trecho t, Ponto pt, boolean daFloresta) {
			long ts = t.semente();
			long k = (long) pt.estacao() * 4 + pt.lado() + 1;
			int n = this.d2r(ts, k, 2256) < 0.5 ? 3 : 4;
			int lado = pt.lado();
			int sp = (int) pt.estacao();
			boolean depois = this.d2r(ts, k + 1, 2255) < 0.5;
			int oF = (int) Math.ceil(t.via().meiaPista);
			int oT = oF + 1;
			List<Trecho> lista = List.copyOf(this.ruas.values());
			int s0 = Integer.MIN_VALUE;
			busca:
			for (int c0 : depois ? new int[] {sp + 3, sp - 2 - n} : new int[] {sp - 2 - n, sp + 3}) {
				for (int i = 0; i < n; i++) {
					if (!this.cabe2R(lista, t, lado, c0 + i, oF, true) || !this.cabe2R(lista, t, lado, c0 + i, oT, true)) {
						continue busca;
					}
				}
				s0 = c0;
				break;
			}
			if (s0 == Integer.MIN_VALUE) {
				return;
			}
			int ux = Integer.signum(t.b().x() - t.a().x());
			int uz = Integer.signum(t.b().z() - t.a().z());
			int nx = -uz * lado;
			int nz = ux * lado;
			int[] y = new int[n];
			int maisAlto = Integer.MIN_VALUE;
			for (int i = 0; i < n; i++) {
				y[i] = (int) Math.floor(this.greide.altura(t, s0 + i));
				maisAlto = Math.max(maisAlto, y[i]);
			}
			int teto = maisAlto + 4;
			int[] meio = col(t, s0 + n / 2, lado, oF);
			boolean perto = this.explosaoPerto(meio[0], y[n / 2] + 2, meio[1]) != null;
			double ue = this.d2r(ts, k + 2, 2256);
			// 0 inteiro, 1 sem o teto, 2 meio desabado, 3 só o banco
			int estado = perto ? (ue < 0.5 ? 2 : 3) : ue < 0.55 ? 0 : ue < 0.75 ? 1 : ue < 0.90 ? 2 : 3;
			double um = this.d2r(ts, k + 3, 2256);
			int material = daFloresta && um < 0.6 ? MADEIRA : um < 0.35 ? BARRA_AZUL : um < 0.50 ? PINTADO_AMARELO : um < 0.60 ? PINTADO_VERDE
					: um < 0.85 ? TIJOLO : REBOCO;
			boolean descascada = (material == BARRA_AZUL || material == REBOCO || material == PINTADO_AMARELO || material == PINTADO_VERDE)
					&& this.d2r(ts, k + 4, 2256) < 0.5;
			int telhado = material == MADEIRA || this.d2r(ts, k + 5, 2256) < 0.3 ? TELHA_DO_TETO : LAJE_DO_TETO;
			int caiu = this.d2r(ts, k + 6, 2256) < 0.5 ? 0 : n - 1;
			List<Bloco> bl = new ArrayList<>();
			for (int i = 0; i < n; i++) {
				int[] f = col(t, s0 + i, lado, oF);
				int[] tr = col(t, s0 + i, lado, oT);
				bl.add(new Bloco(f[0], y[i] + 1, f[1], Coisa.PLATAFORMA, 0, 0, false));
				bl.add(new Bloco(tr[0], y[i] + 1, tr[1], Coisa.PLATAFORMA, 0, 0, false));
				boolean ponta = i == 0 || i == n - 1;
				if (estado != 3) {
					for (int yy = y[i] + 2; yy < teto; yy++) {
						int linha = yy - y[i] - 2;
						int mat = this.materialDaParede(material, linha, descascada, ts, k * 97 + i * 7 + yy);
						// o fundo e os lados; no meio desabado, o lado que caiu e a metade de cima do fundo dele
						if (!(estado == 2 && i == caiu && linha >= 1)) {
							bl.add(new Bloco(tr[0], yy, tr[1], Coisa.PAREDE2R, 0, mat, false));
						}
						if (ponta && !(estado == 2 && i == caiu)) {
							bl.add(new Bloco(f[0], yy, f[1], Coisa.PAREDE2R, 0, mat, false));
						}
					}
				}
				if (!ponta || estado == 3) {
					bl.add(new Bloco(f[0], y[i] + 2, f[1], Coisa.PAREDE2R, 0, BANCO_DE_CONCRETO, false));
				}
				if (estado == 0 || estado == 2 && i != caiu) {
					bl.add(new Bloco(f[0], teto, f[1], Coisa.PAREDE2R, 0, telhado, false));
					bl.add(new Bloco(tr[0], teto, tr[1], Coisa.PAREDE2R, 0, telhado, false));
				}
				if (estado == 2 && i == caiu) {
					// o entulho da parede que caiu, no chão do abrigo e na calçada da frente
					bl.add(new Bloco(f[0], y[i] + 2, f[1], Coisa.PAREDE2R, 0, ENTULHO_SOLTO, false));
				}
			}
			// o pictograma do ônibus na parede do lado que dá para a placa (por fora)
			boolean pictograma = estado != 3 && !(estado == 2 && caiu == (s0 > sp ? 0 : n - 1)) && this.d2r(ts, k + 7, 2256) < 0.9;
			if (pictograma) {
				int sPic = s0 > sp ? s0 - 1 : s0 + n;
				int[] c = col(t, sPic, lado, oF);
				if (!this.ocupadas2R.contains(chave(c[0], c[1]))) {
					int[] para = s0 > sp ? new int[] {-ux, -uz} : new int[] {ux, uz};
					int yp = (int) Math.floor(this.greide.altura(t, sPic)) + 3;
					bl.add(new Bloco(c[0], yp, c[1], Coisa.PICTOGRAMA, rumo(para[0], para[1]), estado == 1 ? 1 << 2 : 0, false));
				} else {
					pictograma = false;
				}
			}
			if (this.encosta(bl)) {
				return;
			}
			this.ocupar2R(bl);
			String[] estados = {"inteiro", "sem_teto", "meio_desabado", "so_o_banco"};
			String[] materiais = {"reboco", "reboco", "tijolo", "madeira", "pintado de amarelo", "pintado de verde", "reboco com a barra azul"};
			this.parte2R.add(new Objeto(Tipo.ABRIGO_DE_ALVENARIA, estados[estado] + ", " + materiais[material] + (descascada ? ", descascado" : "")
					+ (telhado == TELHA_DO_TETO ? ", telha" : ", laje") + (pictograma ? ", com o pictograma" : ""), meio[0], y[n / 2] + 2, meio[1],
					rumo(-nx, -nz), bl, List.of(ts)));
		}

		/** O bloco de parede do abrigo na linha (0 a de baixo): a barra azul embaixo, o reboco em cima; o descascado troca uns pelo rachado. */
		private int materialDaParede(int material, int linha, boolean descascada, long a, long b) {
			int m = material == BARRA_AZUL ? (linha == 0 ? BARRA_AZUL : REBOCO) : material;
			if (descascada && (m == REBOCO || m == BARRA_AZUL && linha > 0) && this.d2r(a, b, 2256) < 0.4) {
				return REBOCO_RACHADO;
			}
			return m;
		}

		// ......................................................................... a banca de jornal (RU 33) e a sirene (EM 32)
		/**
		 * A BANCA DE JORNAL e a SIRENE DE ALERTA (⚑): na vila, a banca em 35% das praças (na beira de um lado, de frente para o meio) e a
		 * sirene em 10% (na beira do lado oposto); na metrópole, a banca num canto da rotatória em 40% das cidades e a sirene na beira da
		 * rotatória em 50%. Uma banca por cidade, no máximo: nunca duas à vista.
		 */
		private void bancaESirene() {
			long sc = this.centro.semente();
			if (!this.metropole) {
				Predio praca = null;
				for (Predio p : this.predios) {
					if (p.tipo() == Predio.Tipo.PRACA) {
						praca = p;
						break;
					}
				}
				if (praca == null) {
					return;
				}
				int lado = (int) (this.d2r(sc, 0, 2259) * 4);
				if (this.d2r(sc, 1, 2259) < 0.35) {
					this.bancaNaPraca(praca, lado);
				}
				if (this.d2r(sc, 0, 2261) < 0.20) {
					this.sireneNaPraca(praca, (lado + 2) & 3);
				}
			} else if (this.rotatoria != null) {
				if (this.d2r(sc, 1, 2259) < 0.40) {
					this.bancaNaRotatoria();
				}
				if (this.d2r(sc, 0, 2261) < 0.50) {
					this.sireneNaRotatoria();
				}
			}
		}

		/** A célula da beira 'lado' (0 norte, 1 leste, 2 sul, 3 oeste) da praça: 'a' ao longo dela (de 0), 'r' para dentro (0 a beira). */
		private static int[] naBeira(Predio p, int lado, int a, int r) {
			return switch (lado & 3) {
				case 1 -> new int[] {p.x1() - r, p.z0() + a};
				case 2 -> new int[] {p.x1() - a, p.z1() - r};
				case 3 -> new int[] {p.x0() + r, p.z1() - a};
				default -> new int[] {p.x0() + a, p.z0() + r};
			};
		}

		/** Para dentro da praça, a partir da beira 'lado'. */
		private static int[] paraDentro(int lado) {
			return switch (lado & 3) {
				case 1 -> new int[] {-1, 0};
				case 2 -> new int[] {0, -1};
				case 3 -> new int[] {1, 0};
				default -> new int[] {0, 1};
			};
		}

		private void bancaNaPraca(Predio p, int lado) {
			int w = p.x1() - p.x0() + 1;
			int c = w / 2;
			int[] dir = paraDentro(lado);
			// as três colunas a 3 a 5 do meio da beira; o fundo na 2ª fileira, a frente na 3ª (a 1ª é a beira, com os postes nos cantos)
			int[][] fundo = new int[3][];
			int[][] frente = new int[3][];
			for (int i = 0; i < 3; i++) {
				fundo[i] = naBeira(p, lado, c - 5 + i, 1);
				frente[i] = naBeira(p, lado, c - 5 + i, 2);
			}
			this.banca(fundo, frente, dir, p.piso() + 1, false, p.semente(), "na praça da vila");
		}

		/**
		 * A banca de 3 × 2 (as células do fundo e da frente, da esquerda para a direita de quem olha a banca de frente: a parte 0 fica no oeste do
		 * desenho), a frente virada para 'dir', no y (o bloco de baixo); com 'laje', a calçada inteira debaixo (PLATAFORMA).
		 */
		private boolean banca(int[][] fundo, int[][] frente, int[] dir, int y, boolean laje, long semente, String onde) {
			// a parte 0 é a do oeste do desenho: a esquerda (o anti-horário) da frente
			int[] esquerda = {dir[1], -dir[0]};
			java.util.function.ToIntFunction<int[]> ordem = c -> -(c[0] * esquerda[0] + c[1] * esquerda[1]);
			int[][] fu = fundo.clone();
			int[][] fr = frente.clone();
			java.util.Arrays.sort(fu, java.util.Comparator.comparingInt(ordem));
			java.util.Arrays.sort(fr, java.util.Comparator.comparingInt(ordem));
			int[] porta = {fr[1][0] + dir[0], fr[1][1] + dir[1]};
			for (int[][] cs : new int[][][] {fu, fr, {porta}}) {
				for (int[] c : cs) {
					if (this.ocupadas2R.contains(chave(c[0], c[1]))) {
						return false;
					}
				}
			}
			double ue = this.d2r(semente, 2, 2260);
			int estado = ue < 0.32 ? 0 : ue < 0.62 ? 1 : ue < 0.78 ? 2 : ue < 0.89 ? 3 : 4;
			double uc = this.d2r(semente, 3, 2260);
			int cor = (uc < 0.45 ? 0 : uc < 0.75 ? 1 : 2) + (estado != 3 && estado != 4 && this.d2r(semente, 4, 2260) < 0.4 ? 3 : 0);
			int rumo = rumo(dir[0], dir[1]);
			List<Bloco> bl = new ArrayList<>();
			for (int linha = 0; linha < 2; linha++) {
				int[][] cs = linha == 0 ? fr : fu;
				for (int i = 0; i < 3; i++) {
					int parte = linha * 3 + i;
					if (laje) {
						bl.add(new Bloco(cs[i][0], y - 1, cs[i][1], Coisa.PLATAFORMA, 0, 0, false));
					}
					bl.add(new Bloco(cs[i][0], y, cs[i][1], Coisa.BANCA, rumo, parte | estado << 4 | cor << 7, false));
					bl.add(new Bloco(cs[i][0], y + 1, cs[i][1], Coisa.BANCA, rumo, parte | 1 << 3 | estado << 4 | cor << 7, true));
				}
			}
			if (estado == 2) {
				bl.add(new Bloco(porta[0], y, porta[1], Coisa.BANCA, rumo, 6 | estado << 4 | cor << 7, false));
			}
			if (this.encosta(bl)) {
				return false;
			}
			this.ocupar2R(bl);
			String[] estados = {"fechada", "aberta e revirada", "arrombada", "queimada", "so_a_armacao"};
			String[] cores = {"verde", "azul", "cinza"};
			this.parte2R.add(new Objeto(Tipo.BANCA, estados[estado] + ", " + cores[cor % 3] + (cor >= 3 ? " desbotada" : "") + ", " + onde,
					fr[1][0], y, fr[1][1], rumo, bl, List.of()));
			return true;
		}

		/** As colunas de canto da rotatória livres para uma peça: o canto, sem objeto, fora dos lotes dos acessos do metrô, a mesma altura. */
		private boolean livreNoCanto(int x, int z) {
			if (this.rotatoria.zona(x, z) != Rotatoria.Zona.CANTO || !this.rotatoria.livre(x, z) || this.ocupadas2R.contains(chave(x, z))) {
				return false;
			}
			if (this.metro != null) {
				for (com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso a : this.metro.acessos()) {
					if (x >= a.x0() - 2 && x <= a.x1() + 2 && z >= a.z0() - 2 && z <= a.z1() + 2) {
						return false;
					}
				}
			}
			Rotatoria.Coluna c = this.rotatoria.coluna(x, z);
			return c != null && c.limpo();
		}

		private void bancaNaRotatoria() {
			long sc = this.centro.semente();
			int q0 = (int) (this.d2r(sc, 5, 2259) * 4);
			int cx = this.rotatoria.cx();
			int cz = this.rotatoria.cz();
			for (int dq = 0; dq < 4; dq++) {
				int q = (q0 + dq) & 3;
				int su = q == 0 || q == 3 ? 1 : -1;
				int sv = q < 2 ? 1 : -1;
				for (int r = 0; r < 6; r++) {
					// ao longo da beira de fora da calçada da rotatória, longe da diagonal (o canteiro)
					int u = 9 + 2 * r;
					int v = 21 + (r % 4);
					boolean emU = (r & 1) == 0;
					int bu = emU ? u : v;
					int bv = emU ? v : u;
					// a banca corre ao longo de u (ou de v); a frente para o centro, no eixo mais longe
					int[] dir = emU ? new int[] {0, -sv} : new int[] {-su, 0};
					int[][] fundo = new int[3][];
					int[][] frente = new int[3][];
					boolean ok = true;
					double topo = Double.NaN;
					for (int i = 0; i < 3 && ok; i++) {
						int fx = emU ? cx + su * (bu + i) : cx + su * bu;
						int fz = emU ? cz + sv * bv : cz + sv * (bv + i);
						fundo[i] = new int[] {fx, fz};
						frente[i] = new int[] {fx + dir[0], fz + dir[1]};
						for (int[] c : new int[][] {fundo[i], frente[i]}) {
							if (!this.livreNoCanto(c[0], c[1])) {
								ok = false;
								break;
							}
							double tc = this.rotatoria.coluna(c[0], c[1]).topo();
							if (Double.isNaN(topo)) {
								topo = tc;
							} else if (tc != topo) {
								ok = false;
							}
						}
					}
					int[] porta = ok ? new int[] {frente[1][0] + dir[0], frente[1][1] + dir[1]} : null;
					if (!ok || !this.livreNoCanto(porta[0], porta[1])) {
						continue;
					}
					boolean laje = topo - Math.floor(topo) > 0.25;
					if (this.banca(fundo, frente, dir, laje ? (int) Math.floor(topo) + 1 : (int) topo, laje, sc ^ q, "num canto da rotatória")) {
						return;
					}
				}
			}
		}

		private void sireneNaPraca(Predio p, int lado) {
			int w = p.x1() - p.x0() + 1;
			int[] c = naBeira(p, lado, w / 2, 1);
			int[] dir = paraDentro(lado);
			this.sirene(c[0], p.piso() + 1, c[1], dir, false, p.semente(), "na praça da vila");
		}

		private void sireneNaRotatoria() {
			long sc = this.centro.semente();
			int q0 = (int) (this.d2r(sc, 6, 2261) * 4);
			int cx = this.rotatoria.cx();
			int cz = this.rotatoria.cz();
			for (int dq = 0; dq < 4; dq++) {
				int q = (q0 + dq) & 3;
				int su = q == 0 || q == 3 ? 1 : -1;
				int sv = q < 2 ? 1 : -1;
				for (int[] uv : new int[][] {{10, 23}, {23, 10}, {12, 22}, {22, 12}, {9, 24}, {24, 9}}) {
					int x = cx + su * uv[0];
					int z = cz + sv * uv[1];
					if (!this.livreNoCanto(x, z)) {
						continue;
					}
					double topo = this.rotatoria.coluna(x, z).topo();
					boolean laje = topo - Math.floor(topo) > 0.25;
					int[] dir = {-su, 0};
					if (this.sirene(x, laje ? (int) Math.floor(topo) + 1 : (int) topo, z, dir, laje, sc ^ (q * 31L), "na beira da rotatória")) {
						return;
					}
				}
			}
		}

		/**
		 * A sirene no poste (EM 32; ⚑): o poste de 8 a 10 blocos com a caixa de comando no pé (aberta em 40%, os fios cortados) e a cabeça no
		 * alto: as 4 cornetas (40%), as 3 com uma caída no pé (20%), o cogumelo (20%), o poste torto com a cabeça no chão (8%), o poste caído
		 * no chão com a cabeça na ponta (12%). Muda e parada. A ferrugem da cabeça, a dos veículos. Diz se coube.
		 */
		private boolean sirene(int x, int y, int z, int[] dir, boolean laje, long semente, String onde) {
			double ue = this.d2r(semente, 1, 2262);
			int estado = ue < 0.40 ? 0 : ue < 0.60 ? 1 : ue < 0.80 ? 2 : ue < 0.88 ? 3 : 4;
			int altura = 8 + (int) (this.d2r(semente, 2, 2262) * 3);
			boolean aberta = this.d2r(semente, 3, 2262) < 0.4;
			double uf = this.d2r(semente, 4, 2262);
			int ferrugem = uf < 0.35 ? 1 : uf < 0.75 ? 2 : 3;
			int rumo = rumo(dir[0], dir[1]);
			List<Bloco> bl = new ArrayList<>();
			if (laje) {
				bl.add(new Bloco(x, y - 1, z, Coisa.SAPATA, 0, 0, false));
			}
			bl.add(new Bloco(x, y, z, Coisa.CAIXA_DE_COMANDO, rumo, aberta ? 1 : 0, false));
			int[] lado = {dir[1], -dir[0]};
			if (estado <= 2) {
				for (int yy = y + 1; yy < y + altura; yy++) {
					bl.add(new Bloco(x, yy, z, Coisa.POSTE, 0, 0, false));
				}
				bl.add(new Bloco(x, y + altura, z, Coisa.SIRENE, rumo, (estado == 2 ? 2 : estado) | ferrugem << 3, true));
				if (estado == 1) {
					bl.add(new Bloco(x + lado[0], y, z + lado[1], Coisa.SIRENE, rumo, 4 | ferrugem << 3, false));
				}
			} else if (estado == 3) {
				bl.add(new Bloco(x, y + 1, z, Coisa.POSTE_TORTO, rumo, 1, false));
				bl.add(new Bloco(x + lado[0], y, z + lado[1], Coisa.SIRENE, rumo, 3 | ferrugem << 3, false));
			} else {
				// caído: deitado no chão para o lado, a cabeça na ponta
				int comprido = altura - 4;
				for (int i = 1; i <= comprido; i++) {
					bl.add(new Bloco(x + lado[0] * i, y, z + lado[1] * i, Coisa.POSTE_CAIDO, rumo(lado[0], lado[1]), 0, false));
				}
				bl.add(new Bloco(x + lado[0] * (comprido + 1), y, z + lado[1] * (comprido + 1), Coisa.SIRENE, rumo, 3 | ferrugem << 3, false));
			}
			for (Bloco b : bl) {
				if (this.ocupadas2R.contains(chave(b.x(), b.z())) || this.rotatoria != null && b.y() == y && (b.x() != x || b.z() != z)
						&& !this.livreNoCanto(b.x(), b.z())) {
					return false;
				}
			}
			if (this.encosta(bl)) {
				return false;
			}
			this.ocupar2R(bl);
			String[] estados = {"quatro cornetas", "tres cornetas, uma caida", "cogumelo", "poste torto, a cabeca no chao", "caida no chao"};
			this.parte2R.add(new Objeto(Tipo.SIRENE, estados[estado] + (aberta ? ", a caixa aberta" : "") + ", ferrugem " + ferrugem + ", " + onde, x, y,
					z, rumo, bl, List.of()));
			return true;
		}

		// ......................................................................... as tampas (RU 31)
		/**
		 * AS TAMPAS (a tampa_de_bueiro, RU 31; ⚑), em toda cidade: a TAMPA DE FERRO no meio da faixa, uma a cada 40 a 80 blocos de pista
		 * (inteira 40%, rachada 25%, afundada 15%, deslocada 15%, sumida 5%: o poço raso de 1 ou 2, nunca em cima do metrô); a GRELHA da sarjeta
		 * antes das esquinas, em 40% de cada lado de cada rua que chega num cruzamento (inteira 55%, entupida 25%, sem uma barra 15%, sumida 5%: a
		 * caixa de 1 com o lixo); a TAMPA DA CAIXA na calçada, uma a cada 30 a 60 blocos de cada lado (inteira 50%, rachada 30%, aberta e vazia
		 * 20%). Só onde o topo é o bloco inteiro (a laje fica sem: o desenho da tampa no meio bloco não assenta); o poço entra nas reservas dos
		 * carros (desviam dele).
		 */
		private void tampasDaCidade(List<Trecho> lista) {
			for (Trecho t : lista) {
				long ts = t.semente();
				double comp = t.comprimento();
				int oF = (int) Math.ceil(t.via().meiaPista);
				int oT = oF + 1;
				int k = 0;
				for (double s = 12 + this.d2r(ts, 0, 2263) * 30; s < comp - 6; s += 20 + this.d2r(ts, k, 2263) * 30) {
					k++;
					int lado = this.d2r(ts, k, 2264) < 0.5 ? 1 : -1;
					int o = t.via() == Via.AVENIDA ? 3 + (this.d2r(ts, k + 500, 2264) < 0.5 ? 0 : 1) : 1;
					double u = this.d2r(ts, k + 1000, 2264);
					int estado = u < 0.40 ? 0 : u < 0.65 ? 1 : u < 0.80 ? 2 : u < 0.95 ? 3 : 4;
					this.tampa(lista, t, (int) Math.floor(s), lado, o, BlocosDaRua2R.TAMPA, estado, k);
				}
				for (int ponta = 0; ponta < 2; ponta++) {
					Povoado no = ponta == 0 ? t.a() : t.b();
					List<Trecho> inc = this.incidentes.get(chave(no.x(), no.z()));
					if (inc == null || inc.size() < 3 || no.equals(this.centro)) {
						continue;
					}
					double borda = 0;
					for (Trecho outra : inc) {
						if (outra.semente() != ts) {
							borda = Math.max(borda, outra.via().borda);
						}
					}
					for (int lado = -1; lado <= 1; lado += 2) {
						long kk = ponta * 2 + (lado > 0 ? 1 : 0);
						if (this.d2r(ts, kk, 2265) >= 0.40) {
							continue;
						}
						int dist = (int) Math.ceil(borda + 2 + this.d2r(ts, kk + 4, 2265) * 3);
						int s = ponta == 0 ? dist : (int) Math.floor(comp - dist);
						double u = this.d2r(ts, kk, 2266);
						int estado = u < 0.55 ? 0 : u < 0.80 ? 1 : u < 0.95 ? 2 : 4;
						this.tampa(lista, t, s, lado, oF - 1, BlocosDaRua2R.GRELHA, estado, 7000 + kk);
					}
				}
				for (int lado = -1; lado <= 1; lado += 2) {
					int j = 0;
					double de = this.margemDoBicicletario(t.a(), t);
					double ate = comp - this.margemDoBicicletario(t.b(), t);
					for (double s = de + this.d2r(ts, lado, 2267) * 30; s < ate; s += 30 + this.d2r(ts, j * 2L + (lado > 0 ? 1 : 0), 2267) * 30) {
						j++;
						int si = (int) Math.floor(s);
						int o = this.d2r(ts, j * 2L + (lado > 0 ? 1 : 0) + 900, 2267) < 0.5 ? oF : oT;
						if (!this.cabe2R(lista, t, lado, si, o, true)) {
							continue;
						}
						int[] c = col(t, si, lado, o);
						Leito lc = this.leito2R(lista, c[0], c[1]);
						double h = this.greide.altura(t, lc.estacao());
						int hb = (int) Math.floor(h);
						double r = this.desgaste.ruido(c[0], c[1], 2.0, 14);
						int y;
						if (r < Leito.SEM_CALCADA) {
							continue;
						} else if (r < Leito.SEM_LAJE) {
							y = hb;
						} else if (h - hb >= 0.5) {
							y = hb + 1;
						} else {
							continue;
						}
						double u = this.d2r(ts, j * 2L + (lado > 0 ? 1 : 0), 2268);
						int estado = u < 0.50 ? 0 : u < 0.80 ? 1 : 2;
						Tampa tp = new Tampa(c[0], y, c[1], BlocosDaRua2R.CAIXA, estado, rumo(Integer.signum(t.b().x() - t.a().x()),
								Integer.signum(t.b().z() - t.a().z())), 0);
						this.tampas.add(tp);
						this.ocupadas2R.add(chave(c[0], c[1]));
					}
				}
			}
		}

		/** Uma tampa de ferro (ou a grelha) na pista do trecho, na coluna (s, lado, o): só no bloco inteiro, fora do trecho destruído. */
		private void tampa(List<Trecho> lista, Trecho t, int s, int lado, int o, int forma, int estado, long k) {
			int[] c = col(t, s, lado, o);
			Leito l = this.leito2R(lista, c[0], c[1]);
			if (l == null || l.rua() != t || l.faixa() != Leito.Faixa.PISTA || this.desgaste.destruido(t, l.estacao())) {
				return;
			}
			// só onde a Estrada põe o asfalto (a 2ª rodada de fotos, 30/10/2026: a tampa da conta caía na rua coberta de terra, e o Mobiliario,
			// que só tampa o asfalto, não a punha): nem a cobertura do chão, nem o buraco, nem a borda esfarelada (a mesma conta do Estrada.pista)
			double cobre = this.desgaste.cobertura(t, l.estacao());
			if (cobre > 0 && this.desgaste.ruido(c[0], c[1], 2.0, 7) < cobre || this.desgaste.buraco(c[0], c[1])
					|| Math.abs(l.lado()) > t.via().meiaPista - 0.9 && this.desgaste.ruido(c[0], c[1], 3.0, 9) < 0.3) {
				return;
			}
			double h = this.greide.altura(t, l.estacao());
			if (h - Math.floor(h) >= 0.5 || this.queda != null && this.queda.zona(c[0], c[1]) != Zona.FORA) {
				return;
			}
			int poco = 0;
			if (estado == 4) {
				// a sumida: o poço raso (1 ou 2; a grelha, 1), nunca em cima do metrô nem do afundamento
				if (this.pertoDoMetro(c[0], c[1])) {
					estado = 3;
				} else {
					poco = forma == BlocosDaRua2R.GRELHA || this.d2r(t.semente(), k, 2269) < 0.6 ? 1 : 2;
					estado = 0;
				}
			}
			int rumo = forma == BlocosDaRua2R.GRELHA ? rumo(Integer.signum(t.b().x() - t.a().x()), Integer.signum(t.b().z() - t.a().z()))
					: (int) (this.d2r(t.semente(), k, 2264) * 4);
			this.tampas.add(new Tampa(c[0], (int) Math.floor(h), c[1], forma, estado, rumo, poco));
			if (poco > 0) {
				this.reservas2R.computeIfAbsent(t.semente(), x -> new ArrayList<>()).add(new double[] {l.estacao() - 1.0, l.estacao() + 1.0,
						l.lado() - 1.0, l.lado() + 1.0});
			}
		}

		/** A coluna fica a menos de 12 blocos do eixo de uma linha do metrô (ou do lote de um acesso)? Ali o poço não abre. */
		private boolean pertoDoMetro(int x, int z) {
			if (this.metro == null) {
				return false;
			}
			for (com.devilsden.ruinas.cidade.PlantaDoMetro.Linha li : this.metro.linhas()) {
				int ax = li.x(li.de(), 0);
				int az = li.z(li.de(), 0);
				int bx = li.x(li.ate(), 0);
				int bz = li.z(li.ate(), 0);
				if (x >= Math.min(ax, bx) - 12 && x <= Math.max(ax, bx) + 12 && z >= Math.min(az, bz) - 12 && z <= Math.max(az, bz) + 12) {
					return true;
				}
			}
			for (com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso a : this.metro.acessos()) {
				if (x >= a.x0() - 4 && x <= a.x1() + 4 && z >= a.z0() - 4 && z <= a.z1() + 4) {
					return true;
				}
			}
			return false;
		}

		// ......................................................................... o abrigo da beira da rodovia (RU 21)
		/**
		 * O ABRIGO DA BEIRA DA RODOVIA (o abrigo_de_alvenaria, RU 21; ⚑): nas rodovias que chegam numa vila, em 45% de cada ponta de vila, um
		 * abrigo de 3 ou 4 de frente a 200 a 1.400 blocos dela, onde a rodovia está inteira, no chão (nem ponte nem corte fundo) e no bloco
		 * inteiro: a BAIA de asfalto ao lado da pista (o acostamento alargado em 2, de 8 a 12 de comprido), o abrigo atrás dela (o banco na
		 * frente, a parede do fundo, os lados, o teto) e, em metade, a TRILHA de terra que sai dele para o ermo. No máximo dois por rodovia.
		 */
		void rodovia2R(Trecho t, double[] dosPostos) {
			int postos = 0;
			for (int ponta = 0; ponta < 2 && postos < 2; ponta++) {
				Povoado no = ponta == 0 ? t.a() : t.b();
				if (no.tipo() != Povoados.Tipo.VILA || this.d2r(t.semente(), ponta, 2257) >= 0.70) {
					continue;
				}
				double dist = 200 + this.d2r(t.semente(), ponta + 2, 2257) * 1200;
				if (dist > t.comprimento() - 200) {
					continue;
				}
				int lado = this.d2r(t.semente(), ponta + 4, 2257) < 0.5 ? 1 : -1;
				for (int d = 0; d < 12; d++) {
					double s = ponta == 0 ? dist + d * 40 : t.comprimento() - dist - d * 40;
					if (this.abrigoNaRodovia(t, s, lado, dosPostos, ponta)) {
						postos++;
						break;
					}
				}
			}
		}

		private boolean abrigoNaRodovia(Trecho t, double sm, int lado, double[] dosPostos, int ponta) {
			long ts = t.semente();
			long k = (long) sm * 4 + ponta;
			int n = this.d2r(ts, k, 2256) < 0.5 ? 3 : 4;
			int baia = 8 + (int) (this.d2r(ts, k + 1, 2256) * 5);
			double s0 = sm - baia / 2.0;
			if (sm < 200 || sm > t.comprimento() - 200) {
				return false;
			}
			// longe das duas cidades da rodovia (o círculo de cada uma e mais 40): o abrigo da beira é da estrada, nunca da rua
			int[] meio = this.naRodoviaCol(t, sm, lado, 6);
			for (Povoado c : new Povoado[] {t.a(), t.b()}) {
				if (Math.hypot(meio[0] - c.x(), meio[1] - c.z()) < c.raio() + 40) {
					return false;
				}
			}
			for (double p : dosPostos) {
				if (Math.abs(p - sm) < 60) {
					return false;
				}
			}
			for (double s = s0 - 2; s <= s0 + baia + 2; s += 1) {
				double h = this.greide.altura(t, s);
				if (this.desgaste.destruido(t, s) || h - Math.floor(h) >= 0.5 || this.posteDeLuz(t, s, lado, 2)) {
					return false;
				}
			}
			double h0 = this.greide.altura(t, sm);
			int hb = (int) Math.floor(h0);
			List<Bloco> bl = new ArrayList<>();
			java.util.Set<Long> postas = new java.util.HashSet<>();
			// a baia: o asfalto em 4 e 5 do eixo (o acostamento alargado), ao longo de 'baia' blocos
			for (int i = 0; i < baia; i++) {
				double s = s0 + i + 0.5;
				int hb2 = (int) Math.floor(this.greide.altura(t, s));
				for (int o = 4; o <= 5; o++) {
					int[] c = this.naRodoviaCol(t, s, lado, o);
					if (Math.abs(this.greide.chaoEm(c[0], c[1]) - hb2) > 3 || !postas.add(chave(c[0], c[1]))) {
						if (Math.abs(this.greide.chaoEm(c[0], c[1]) - hb2) > 3) {
							return false;
						}
						continue;
					}
					bl.add(new Bloco(c[0], hb2, c[1], Coisa.ATERRO2R, 0, 0, false));
				}
			}
			// o abrigo atrás da baia: o banco e os lados em 6, o fundo em 7
			int teto = hb + 4;
			double ue = this.d2r(ts, k + 2, 2256);
			int estado = ue < 0.50 ? 0 : ue < 0.70 ? 1 : ue < 0.85 ? 2 : 3;
			double um = this.d2r(ts, k + 3, 2256);
			int material = um < 0.4 ? BARRA_AZUL : um < 0.6 ? PINTADO_AMARELO : um < 0.8 ? TIJOLO : REBOCO;
			int caiu = this.d2r(ts, k + 6, 2256) < 0.5 ? 0 : n - 1;
			// o abrigo no quadriculado (a 1ª rodada de fotos, 30/10/2026: na rodovia em diagonal, as colunas de s em s caíam umas sobre as
			// outras e o abrigo virava um bloco fechado): o eixo do quadriculado mais perto da rodovia, a frente para ela, o fundo para fora
			double[] dirA = Povoados.direcaoNaEstacao(t, sm);
			int[] eixo = Math.abs(dirA[0]) >= Math.abs(dirA[1]) ? new int[] {(int) Math.signum(dirA[0]), 0} : new int[] {0, (int) Math.signum(dirA[1])};
			double wx = -dirA[1] * lado;
			double wz = dirA[0] * lado;
			int[] fora = Math.abs(wx) >= Math.abs(wz) ? new int[] {(int) Math.signum(wx), 0} : new int[] {0, (int) Math.signum(wz)};
			int[] c0 = this.naRodoviaCol(t, sm, lado, 6);
			for (int i = 0; i < n; i++) {
				int[] f = {c0[0] + eixo[0] * (i - n / 2), c0[1] + eixo[1] * (i - n / 2)};
				int[] tr = {f[0] + fora[0], f[1] + fora[1]};
				if (Math.abs(this.greide.chaoEm(f[0], f[1]) - hb) > 3 || Math.abs(this.greide.chaoEm(tr[0], tr[1]) - hb) > 3) {
					return false;
				}
				bl.add(new Bloco(f[0], hb, f[1], Coisa.ATERRO2R, 0, 1, false));
				bl.add(new Bloco(tr[0], hb, tr[1], Coisa.ATERRO2R, 0, 1, false));
				boolean pontaA = i == 0 || i == n - 1;
				if (estado != 3) {
					for (int yy = hb + 1; yy < teto; yy++) {
						int mat = this.materialDaParede(material, yy - hb - 1, false, ts, k * 97 + i * 7 + yy);
						if (!(estado == 2 && i == caiu && yy > hb + 1)) {
							bl.add(new Bloco(tr[0], yy, tr[1], Coisa.PAREDE2R, 0, mat, false));
						}
						if (pontaA && !(estado == 2 && i == caiu)) {
							bl.add(new Bloco(f[0], yy, f[1], Coisa.PAREDE2R, 0, mat, false));
						}
					}
				}
				if (!pontaA || estado == 3) {
					bl.add(new Bloco(f[0], hb + 1, f[1], Coisa.PAREDE2R, 0, BANCO_DE_CONCRETO, false));
				}
				if (estado == 0 || estado == 2 && i != caiu) {
					bl.add(new Bloco(f[0], teto, f[1], Coisa.PAREDE2R, 0, LAJE_DO_TETO, false));
					bl.add(new Bloco(tr[0], teto, tr[1], Coisa.PAREDE2R, 0, LAJE_DO_TETO, false));
				}
			}
			// a trilha de terra que sai do abrigo para o ermo (metade)
			boolean trilha = this.d2r(ts, k, 2258) < 0.5;
			if (trilha) {
				int comprida = 10 + (int) (this.d2r(ts, k + 1, 2258) * 15);
				double s = sm;
				for (int o = 8; o < 8 + comprida; o++) {
					s += (this.d2r(ts, k * 31 + o, 2258) - 0.5) * 0.8;
					int[] c = this.naRodoviaCol(t, s, lado, o);
					bl.add(new Bloco(c[0], NO_CHAO, c[1], Coisa.TRILHA, 0, 0, false));
				}
			}
			int[] m = this.naRodoviaCol(t, sm, lado, 6);
			String[] estados = {"inteiro", "sem_teto", "meio_desabado", "so_o_banco"};
			this.parte2R.add(new Objeto(Tipo.ABRIGO_DE_ALVENARIA, estados[estado] + ", na beira da rodovia, a baia de " + baia + (trilha ? ", com a trilha" : ""),
					m[0], hb + 1, m[1], rumo(-fora[0], -fora[1]), bl, List.of(ts)));
			return true;
		}

		/** A coluna (x, z) da rodovia (curva) na estação s, no lado, a 'o' do meio da pista. */
		private int[] naRodoviaCol(Trecho t, double s, int lado, int o) {
			double[] p = Povoados.pontoNaEstacao(t, s);
			double[] dir = Povoados.direcaoNaEstacao(t, s);
			return new int[] {(int) Math.floor(p[0] - dir[1] * lado * o), (int) Math.floor(p[1] + dir[0] * lado * o)};
		}

		/** A rua da fachada do prédio (a mais perto do meio dela, paralela a ela) e a posição do meio nela: {Trecho, Posicao}, ou null. */
		private Object[] ruaDaFachada(Predio p, List<Trecho> lista) {
			int[] f = fachada(p);
			Trecho rua = null;
			Posicao pos = null;
			for (int i = 0; i < lista.size(); i++) {
				Trecho t = lista.get(i);
				double[] c = this.caixas3[i];
				double folga = t.via().borda + 4;
				if (f[0] < c[0] - folga || f[0] > c[2] + folga || f[1] < c[1] - folga || f[1] > c[3] + folga) {
					continue;
				}
				Posicao q = Povoados.posicao(t, f[0] + 0.5, f[1] + 0.5);
				boolean paralela = t.a().x() == t.b().x() ? f[2] != 0 : f[3] != 0;
				if (q == null || !paralela || Math.abs(q.lado()) > t.via().borda + 3 || q.estacao() <= 0 || q.estacao() >= t.comprimento()) {
					continue;
				}
				if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
					rua = t;
					pos = q;
				}
			}
			return rua == null ? null : new Object[] {rua, pos};
		}

		/**
		 * A coluna de calçada do trecho na estação s, lado 'lado', a 'o' do eixo, serve para uma peça da parte 3? A calçada do próprio trecho,
		 * longe das esquinas, dos postes de luz (o pé e o caído), das rodovias, dos pontos, do monte de entulho e de qualquer peça a menos de um
		 * bloco.
		 */
		private boolean cabe3(List<Trecho> lista, Trecho t, int lado, int s, int o) {
			if (s < Math.ceil(this.margemDoBicicletario(t.a(), t)) || s > t.comprimento() - this.margemDoBicicletario(t.b(), t)) {
				return false;
			}
			if (this.posteDeLuz(t, s, lado, 2) || this.posteCaido(t, s - 1, s + 1, lado)) {
				return false;
			}
			for (Ponto p : this.pontos.getOrDefault(t.semente(), List.of())) {
				if (p.lado() == lado && s >= p.estacao() - 3 && s <= p.estacao() + p.comprimento() + 2) {
					return false;
				}
			}
			int ux = Integer.signum(t.b().x() - t.a().x());
			int uz = Integer.signum(t.b().z() - t.a().z());
			int x = t.a().x() + ux * s - uz * lado * o;
			int z = t.a().z() + uz * s + ux * lado * o;
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (this.ocupadas3.contains(chave(x + dx, z + dz))) {
						return false;
					}
				}
			}
			Leito l = Leito.em(List.of(t), x, z);
			if (l == null || l.faixa() != Leito.Faixa.CALCADA || this.soterrado(x, z) || this.pertoDeRodovia(x + 0.5, z + 0.5, 20)) {
				return false;
			}
			return true;
		}

		/** Os blocos em pé de uma peça da parte 3 na coluna (x, z): a sapata, se a calçada tem a laje, e a peça. Diz o y da peça. */
		private int deParte3(List<Trecho> soEle, List<Bloco> bl, int x, int z, Coisa coisa, int rumo, int estado, boolean marca, int ferrugem) {
			Base b = this.base(Leito.em(soEle, x, z), x, z);
			if (b.sapata()) {
				bl.add(new Bloco(x, b.y() - 1, z, Coisa.SAPATA, 0, 0, false));
			}
			bl.add(new Bloco(x, b.y(), z, coisa, rumo, estado, marca, ferrugem));
			return b.y();
		}

		private void ocupar3(List<Bloco> bl) {
			for (Bloco b : bl) {
				this.ocupadas3.add(chave(b.x(), b.z()));
			}
		}

		/** Um hidrante no meio-fio do trecho, na estação s (ou 3 para um lado ou o outro, se não couber). Diz se coube. */
		private boolean hidrante(List<Trecho> lista, Trecho t, int lado, int s0, String onde) {
			long ts = t.semente();
			int oF = (int) Math.ceil(t.via().meiaPista);
			int s = Integer.MIN_VALUE;
			for (int d : new int[] {0, 3, -3}) {
				if (this.cabe3(lista, t, lado, s0 + d, oF)) {
					s = s0 + d;
					break;
				}
			}
			if (s == Integer.MIN_VALUE) {
				return false;
			}
			int ux = Integer.signum(t.b().x() - t.a().x());
			int uz = Integer.signum(t.b().z() - t.a().z());
			int nx = -uz * lado;
			int nz = ux * lado;
			int x = t.a().x() + ux * s + nx * oF;
			int z = t.a().z() + uz * s + nz * oF;
			long k = lado * 8192L + s;
			double e = this.d3(ts, k, 2152);
			List<Trecho> soEle = List.of(t);
			Base base = this.base(Leito.em(soEle, x, z), x, z);
			int estado = this.explosaoPerto(x, base.y(), z) != null
					? (e < 0.25 ? BlocosDaRua.HIDRANTE_DESBOTADO : e < 0.60 ? BlocosDaRua.HIDRANTE_TORTO : BlocosDaRua.HIDRANTE_ARRANCADO)
					: e < 0.40 ? BlocosDaRua.HIDRANTE_INTEIRO : e < 0.65 ? BlocosDaRua.HIDRANTE_DESBOTADO : e < 0.80 ? BlocosDaRua.HIDRANTE_SEM_TAMPAS
							: e < 0.92 ? BlocosDaRua.HIDRANTE_TORTO : BlocosDaRua.HIDRANTE_ARRANCADO;
			boolean prata = this.d3(ts, k, 2153) < 0.05;
			double uf = this.d3(ts, k, 2154);
			int ferrugem = uf < 0.35 ? 1 : uf < 0.75 ? 2 : 3;
			int rumo = rumo(-nx, -nz);
			List<Bloco> bl = new ArrayList<>();
			int y = this.deParte3(soEle, bl, x, z, Coisa.HIDRANTE, rumo, estado, prata, ferrugem);
			if (this.encosta(bl)) {
				return false;
			}
			this.ocupar3(bl);
			String nome = new String[] {"inteiro", "desbotado", "sem_tampas", "torto", "arrancado"}[estado];
			this.parte3.add(new Objeto(Tipo.HIDRANTE, nome + ", " + (prata ? "prata" : "vermelho") + ", ferrugem " + ferrugem + ", " + onde, x, y, z, rumo,
					bl, List.of(ts)));
			this.hidrantes.add(new Hidrante(x, y, z, rumo, estado));
			return true;
		}

		/** 'n' orelhões em fila no meio-fio do trecho, a partir da estação s (ou 3 para um lado ou o outro), com a abertura para a calçada. */
		private boolean orelhoes(List<Trecho> lista, Trecho t, int lado, int s0, int n, String onde) {
			long ts = t.semente();
			int oF = (int) Math.ceil(t.via().meiaPista);
			int s = Integer.MIN_VALUE;
			busca:
			for (int d : new int[] {0, 3, -3}) {
				for (int i = 0; i < n; i++) {
					// a coluna do orelhão e a da frente dele (onde se fica de pé, e onde a concha cai)
					if (!this.cabe3(lista, t, lado, s0 + d + i, oF) || !this.cabe3(lista, t, lado, s0 + d + i, oF + 1)) {
						continue busca;
					}
				}
				s = s0 + d;
				break;
			}
			if (s == Integer.MIN_VALUE) {
				return false;
			}
			int ux = Integer.signum(t.b().x() - t.a().x());
			int uz = Integer.signum(t.b().z() - t.a().z());
			int nx = -uz * lado;
			int nz = ux * lado;
			int rumo = rumo(nx, nz);
			long k0 = lado * 8192L + s;
			double uc = this.d3(ts, k0, 2163);
			int cor = uc < 0.70 ? 0 : uc < 0.88 ? 1 : uc < 0.96 ? 2 : 3;
			List<Bloco> bl = new ArrayList<>();
			StringBuilder estados = new StringBuilder();
			int yMeio = 0;
			List<Trecho> soEle = List.of(t);
			for (int i = 0; i < n; i++) {
				int x = t.a().x() + ux * (s + i) + nx * oF;
				int z = t.a().z() + uz * (s + i) + nz * oF;
				double e = this.d3(ts, k0 * 4 + i, 2169);
				Base base = this.base(Leito.em(soEle, x, z), x, z);
				boolean perto = this.explosaoPerto(x, base.y(), z) != null;
				int estado = perto ? (e < 0.4 ? BlocosDaRua.ORELHAO_RACHADO : e < 0.7 ? BlocosDaRua.ORELHAO_TORTO : BlocosDaRua.ORELHAO_CAIDO)
						: e < 0.25 ? 0 : e < 0.45 ? 1 : e < 0.63 ? 2 : e < 0.75 ? 3 : e < 0.87 ? 4 : e < 0.95 ? 5 : 6;
				int y = this.deParte3(soEle, bl, x, z, Coisa.ORELHAO, rumo, estado + 8 * cor, false, 0);
				if (estado == BlocosDaRua.ORELHAO_CAIDO) {
					// a concha no chão, na coluna da frente (o poste deitou para lá)
					this.deParte3(soEle, bl, x + nx, z + nz, Coisa.ORELHAO, rumo, estado + 8 * cor, true, 0);
				} else {
					bl.add(new Bloco(x, y + 1, z, Coisa.ORELHAO, rumo, estado + 8 * cor, true, 0));
				}
				estados.append(i == 0 ? "" : "+").append(new String[] {"inteiro", "fone_pendurado", "sem_fone", "sem_aparelho", "rachado", "torto",
						"caido"}[estado]);
				if (i == n / 2) {
					yMeio = y;
				}
			}
			if (this.encosta(bl)) {
				return false;
			}
			this.ocupar3(bl);
			int mx = t.a().x() + ux * (s + n / 2) + nx * oF;
			int mz = t.a().z() + uz * (s + n / 2) + nz * oF;
			this.parte3.add(new Objeto(Tipo.ORELHAO, estados + ", " + new String[] {"laranja", "azul", "verde", "amarelo"}[cor]
					+ (n > 1 ? ", fileira de " + n : "") + ", " + onde, mx, yMeio, mz, rumo, bl, List.of(ts)));
			return true;
		}

		/** Alguma rodovia (o pedaço de pé dela) passa a menos de 'd' blocos de (x, z)? */
		private boolean pertoDeRodovia(double x, double z, double d) {
			for (Trecho r : this.rodovias) {
				int[] faixa = Povoados.indicesPerto(r, x, z, x, z, d + Povoados.PASSO);
				if (faixa == null) {
					continue;
				}
				Posicao p = Povoados.posicao(r, x, z, faixa[0], faixa[1]);
				double[] pe = this.dePe.apply(r);
				if (p != null && Math.abs(p.lado()) < d && (pe == null || p.estacao() >= pe[0] - d && p.estacao() <= pe[1] + d)) {
					return true;
				}
			}
			return false;
		}

		/** Alguma explosão da cidade passou perto de (x, y, z)? (1,3 raio na horizontal, e menos de 1 raio na altura) */
		private Explosao explosaoPerto(int x, int y, int z) {
			for (Explosao e : this.explosoes) {
				if (e.distancia(x, z) < 1.3 * e.raio() && Math.abs(e.y() - y) < e.raio()) {
					return e;
				}
			}
			return null;
		}

		/** O monte do prédio que desabou chega a 2 blocos ou mais em (x, z)? */
		private boolean soterrado(int x, int z) {
			for (Arquiteto.Desabamento d : this.desabamentos) {
				if (d.monte(x + 0.5, z + 0.5) >= 2) {
					return true;
				}
			}
			return false;
		}

		private static List<Long> sementes(List<Trecho> lista) {
			List<Long> s = new ArrayList<>(lista.size());
			for (Trecho t : lista) {
				s.add(t.semente());
			}
			return s;
		}

		/** A base de uma peça em pé na coluna de calçada (ou canteiro) 'l': a mesma conta da Estrada.calcada. */
		private Base base(Leito l, int x, int z) {
			double h = this.greide.altura(l.rua(), l.estacao());
			int y = (int) Math.floor(h);
			boolean meio = h - y >= 0.5;
			if (l.rua().via() == Via.RODOVIA) {
				return new Base(y + 1, false, y, meio);
			}
			if (l.faixa() != Leito.Faixa.CANTEIRO && this.desgaste.ruido(x, z, 2.0, 14) < Leito.SEM_LAJE) {
				// sem a laje: a cobertura do bioma, ou a calçada sem a placa de cima
				return new Base(y + 1, false, y, meio);
			}
			// a laje (y + 1, a sapata a troca por concreto) ou, no meio bloco, a calçada inteira
			return new Base(y + 2, !meio, y, meio);
		}

		/**
		 * Uma peça DEITADA na coluna (x, z): na calçada, em cima dela (a laje vira calçada inteira); na pista,
		 * no chão lido pelo escritor (NO_CHAO), menos na pista de meio bloco (a laje), onde não cabe; fora
		 * da via, no chão lido também. Diz se coube.
		 */
		private boolean deitar(List<Trecho> lista, List<Bloco> blocos, int x, int z, Coisa coisa, int rumo, int estado, boolean marca) {
			return this.deitar(lista, blocos, x, z, coisa, rumo, estado, marca, 0);
		}

		/** O mesmo, com a ferrugem da peça (a placa caída leva a da placa). */
		private boolean deitar(List<Trecho> lista, List<Bloco> blocos, int x, int z, Coisa coisa, int rumo, int estado, boolean marca, int ferrugem) {
			Leito l = lista.isEmpty() ? null : Leito.em(lista, x, z);
			if (l == null || l.faixa() == Leito.Faixa.FORA) {
				blocos.add(new Bloco(x, NO_CHAO, z, coisa, rumo, estado, marca, ferrugem));
				return true;
			}
			double h = this.greide.altura(l.rua(), l.estacao());
			boolean meio = h - Math.floor(h) >= 0.5;
			if (l.faixa() == Leito.Faixa.PISTA || l.rua().via() == Via.RODOVIA) {
				if (meio && l.faixa() == Leito.Faixa.PISTA) {
					return false;
				}
				blocos.add(new Bloco(x, NO_CHAO, z, coisa, rumo, estado, marca, ferrugem));
				return true;
			}
			Base b = this.base(l, x, z);
			if (b.sapata()) {
				blocos.add(new Bloco(x, b.y() - 1, z, Coisa.PLATAFORMA, 0, 0, false));
			}
			blocos.add(new Bloco(x, b.y(), z, coisa, rumo, estado, marca, ferrugem));
			return true;
		}

		/** O espaço dos postes de luz do trecho (PostesDeLuz, a regra da Estrada.postes). */
		private static double espacoDosPostes(Trecho t) {
			return PostesDeLuz.espaco(t);
		}

		/** Há um poste de luz (a regra do PostesDeLuz, a mesma da Estrada) no lado 'lado' do trecho a menos de 'folga' da estação 's'? */
		private boolean posteDeLuz(Trecho t, double s, int lado, double folga) {
			return PostesDeLuz.perto(t, this.desgaste, s, lado, folga);
		}

		/**
		 * Algum poste de luz do lado 'lado' do trecho cai (Estrada.poste: a sorte do canal 31 entre 0,6 e 0,8) e fica
		 * deitado ao longo da rua, na coluna dele (a de dentro da calçada), sobre alguma estação de 'de' a 'ate'? O
		 * deitado ocupa as 4 estações depois do pé, no sentido do trecho. Pela conta: o chão que o deixa deitar (ou
		 * não) é o do mundo, então conta todo poste que cai.
		 */
		private boolean posteCaido(Trecho t, int de, int ate, int lado) {
			double espaco = espacoDosPostes(t);
			double pontas = t.rua() ? 6 : Desgaste.INTEIRA_PERTO_DO_POVOADO;
			for (long k = (long) Math.floor((de - 4) / espaco) - 1; k <= (long) Math.ceil(ate / espaco); k++) {
				double sk = k * espaco + espaco / 2;
				int ladoK = (k & 1) == 0 ? 1 : -1;
				if (ladoK != lado || sk + 4 < de || sk + 1 > ate || sk < pontas || sk > t.comprimento() - pontas || this.desgaste.destruido(t, sk)) {
					continue;
				}
				double sorte = this.desgaste.dado(t.semente(), k, 31);
				if (sorte >= 0.6 && sorte < 0.8) {
					return true;
				}
			}
			return false;
		}

		// ------------------------------------------------------------------------- um cruzamento
		private List<Aprox> aproximacoes(Povoado no, List<Trecho> lista) {
			List<Aprox> ap = new ArrayList<>();
			for (Trecho t : lista) {
				Povoado outro = t.a().equals(no) ? t.b() : t.a();
				ap.add(new Aprox(t, -Integer.signum(outro.x() - no.x()), -Integer.signum(outro.z() - no.z()), t.via(), t.comprimento()));
			}
			return ap;
		}

		/** A rua que chega com o rumo (ux, uz), ou null. */
		private static Aprox achar(List<Aprox> ap, int ux, int uz) {
			for (Aprox a : ap) {
				if (a.ux() == ux && a.uz() == uz) {
					return a;
				}
			}
			return null;
		}

		/** A via da linha que cruza a de 'a' (a rua ou a avenida); a rua, se não há. */
		private static Via viaQueCruza(List<Aprox> ap, Aprox a) {
			for (Aprox o : ap) {
				if ((o.ux() == 0) != (a.ux() == 0)) {
					return o.via();
				}
			}
			return Via.RUA;
		}

		private void no(Povoado no, List<Trecho> lista) {
			long sn = no.semente();
			List<Aprox> ap = this.aproximacoes(no, lista);
			boolean cruz = ap.size() >= 4;
			Via viaNS = Via.RUA;
			Via viaLO = Via.RUA;
			for (Aprox a : ap) {
				if (a.ux() == 0) {
					viaNS = a.via();
				} else {
					viaLO = a.via();
				}
			}
			boolean avNS = viaNS == Via.AVENIDA;
			boolean avLO = viaLO == Via.AVENIDA;
			double distancia = no.distancia(this.centro.x(), this.centro.z()) / this.centro.raio();
			boolean nsPrincipal = no.x() == this.centro.x();
			boolean loPrincipal = no.z() == this.centro.z();
			double chance;
			if (this.metropole) {
				chance = avNS && avLO ? (cruz ? 0.8 : 0.6) : avNS || avLO ? (cruz ? 0.4 : 0.25) : (cruz ? 0.07 : 0.03);
				if (distancia >= 0.8) {
					chance /= 2;
				}
			} else {
				chance = (nsPrincipal || loPrincipal) && distancia <= 0.55 ? (cruz ? 0.2 : 0.1) : 0;
			}
			if (this.dado(sn, 0, 801) < chance) {
				this.comSemaforo(no, lista, ap, cruz, avNS || avLO);
			} else {
				this.semSemaforo(no, lista, ap, cruz, avNS, avLO, nsPrincipal, loPrincipal);
			}
		}

		/** O cruzamento com semáforo: 2 a 4 postes, cada um numa esquina, e faixas em parte das ruas. */
		private void comSemaforo(Povoado no, List<Trecho> lista, List<Aprox> ap, boolean cruz, boolean comAvenida) {
			long sn = no.semente();
			// a ordem dos postes: primeiro um par de ruas opostas (os dois postes ficam na diagonal e servem os 4 sentidos)
			List<Aprox> ordem = new ArrayList<>();
			if (cruz) {
				boolean ns = this.dado(sn, 0, 803) < 0.5;
				for (Aprox a : ap) {
					if ((a.ux() == 0) == ns) {
						ordem.add(a);
					}
				}
				List<Aprox> resto = new ArrayList<>(ap);
				resto.removeAll(ordem);
				if (this.dado(sn, 1, 803) < 0.5) {
					Collections.reverse(resto);
				}
				ordem.addAll(resto);
			} else {
				// no T: as duas da via que passa, depois a perna
				for (Aprox a : ap) {
					if (achar(ap, -a.ux(), -a.uz()) != null) {
						ordem.add(a);
					}
				}
				for (Aprox a : ap) {
					if (!ordem.contains(a)) {
						ordem.add(a);
					}
				}
			}
			double q = this.dado(sn, 0, 802);
			int quantos = !this.metropole ? (q < 0.7 ? 2 : 3) : cruz ? (q < 0.45 ? 2 : q < 0.8 ? 3 : 4) : (q < 0.65 ? 2 : 3);
			boolean arrasado = this.dado(sn, 0, 806) < 0.15;
			int postos = 0;
			for (int k = 0; k < Math.min(quantos, ordem.size()); k++) {
				Objeto o = this.poste(no, lista, ap, ordem.get(k), k, arrasado, comAvenida);
				if (o != null) {
					this.objetos.add(o);
					postos++;
				}
			}
			if (postos > 0) {
				this.objetos.add(new Objeto(Tipo.CRUZAMENTO, postos + (arrasado ? " postes, arrasado" : " postes"), no.x(), (int) Math.floor(this.greide.alturaDoNo(no)),
						no.z(), 0, List.of(), sementes(lista)));
			}
			for (int i = 0; i < ap.size(); i++) {
				if (ap.get(i).comprimento() >= 14 && this.dado(sn, i, 810) < 0.55) {
					this.faixa(no, lista, ap, ap.get(i), i);
				}
			}
		}

		/**
		 * Um poste de semáforo, servindo quem chega por 'a': na esquina à direita dele, depois do cruzamento
		 * (é a esquina à direita, antes do cruzamento, de quem chega pela outra rua, 'v').
		 */
		private Objeto poste(Povoado no, List<Trecho> lista, List<Aprox> ap, Aprox a, int k, boolean arrasado, boolean comAvenida) {
			long sn = no.semente();
			int rx = -a.uz();
			int rz = a.ux();
			Aprox v = achar(ap, -rx, -rz);
			Via viaV = viaQueCruza(ap, a);
			int oA = (int) Math.ceil(a.via().meiaPista);
			int oV = (int) Math.ceil(viaV.meiaPista);
			// a coluna dentro do quadrado 2x2 da esquina: 40, 25, 20 e 15%
			double q = this.dado(sn, k, 808);
			int qual = q < 0.4 ? 0 : q < 0.65 ? 1 : q < 0.85 ? 2 : 3;
			int cx = 0;
			int cz = 0;
			int ao = 0;
			Leito l = null;
			for (int tentativa : new int[] {qual, 0}) {
				int ea = tentativa & 1;
				int ev = tentativa >> 1;
				int x = no.x() + a.ux() * (oV + ev) + rx * (oA + ea);
				int z = no.z() + a.uz() * (oV + ev) + rz * (oA + ea);
				Leito aqui = Leito.em(lista, x, z);
				if (aqui != null && aqui.faixa() == Leito.Faixa.CALCADA) {
					cx = x;
					cz = z;
					ao = oV + ev;
					l = aqui;
					break;
				}
			}
			if (l == null) {
				return null;
			}
			Base b = this.base(l, cx, cz);
			Explosao explosao = this.explosaoPerto(cx, b.y(), cz);
			EstadoDoPoste estado;
			if (arrasado || explosao != null) {
				double e = this.dado(sn, k, 809);
				estado = e < 0.5 ? EstadoDoPoste.CAIDO : e < 0.75 ? EstadoDoPoste.SUMIDO : EstadoDoPoste.ESTRUTURA;
			} else {
				double e = this.dado(sn, k, 804);
				estado = e < 0.30 ? EstadoDoPoste.APAGADO : e < 0.50 ? EstadoDoPoste.TORTO : e < 0.62 ? EstadoDoPoste.AMASSADO
						: e < 0.76 ? EstadoDoPoste.CAIDO : e < 0.93 ? EstadoDoPoste.ESTRUTURA : EstadoDoPoste.SUMIDO;
			}
			boolean braco = this.metropole && v != null
					&& this.dado(sn, k, 805) < (v.via() == Via.AVENIDA ? 0.7 : comAvenida ? 0.35 : 0.10);
			int mais = this.dado(sn, k, 807) < 0.3 ? 1 : 0;
			// o bloco mais alto: o braço (com braço) ou a cabeça de cima (na coluna simples)
			int topo = braco ? b.y() + (v.via() == Via.AVENIDA ? 5 : 4) + mais : b.y() + 3 + mais;
			int fa = rumo(-a.ux(), -a.uz());
			int fb = rumo(rx, rz);
			// a queda de avião (M4A2h-c): o semáforo cuja pegada (o pé e o braço por cima da rua) encosta no núcleo ou num monte não nasce; o
			// de perto nasce no estado forçado (a tabela 4.8 do plano), pela coluna mais atingida da pegada
			EstadoDoPoste antes = estado;
			Forcado forcado = null;
			int[] decide = null;
			if (this.queda != null) {
				List<int[]> pegada = new ArrayList<>();
				pegada.add(new int[] {cx, cz});
				if (braco) {
					int ponta = ao - (v.via() == Via.AVENIDA ? 3 : 1);
					for (int i = 1; i <= ponta; i++) {
						pegada.add(new int[] {cx - a.ux() * i, cz - a.uz() * i});
					}
				}
				decide = this.pior(pegada);
				forcado = this.forcado(QuedaNaMetropole.Objeto.SEMAFORO, decide);
				if (forcado != null && forcado.estado() == EstadoForcado.NAO_NASCE) {
					this.anotar(Tipo.SEMAFORO, QuedaNaMetropole.Objeto.SEMAFORO, decide[0], decide[1], antes.name().toLowerCase(Locale.ROOT), forcado, "nao_nasce");
					return null;
				}
				estado = semaforoNaQueda(estado, forcado);
			}
			List<Bloco> bl = new ArrayList<>();
			if (b.sapata()) {
				bl.add(new Bloco(cx, b.y() - 1, cz, Coisa.SAPATA, 0, 0, false));
			}
			switch (estado) {
				case APAGADO, TORTO, ESTRUTURA -> {
					Map<Integer, Bloco> coluna = new LinkedHashMap<>();
					for (int y = b.y(); y <= (braco ? topo : topo - 1); y++) {
						coluna.put(y, new Bloco(cx, y, cz, Coisa.POSTE, 0, 0, false));
					}
					// as cabeças: {x, y, z, rumo, pendurada}. Com o braço, a sentada fica pelo menos um bloco de cano abaixo do
					// cotovelo: a escora da mão-francesa desce 2,7 px no bloco de baixo, do lado do braço, que é o lado para onde a
					// cabeça olha, e cortaria a pala dela (a revisão de 07/10/2026; na rua sem o 'mais', a cabeça desce de 3 para 2)
					List<int[]> cabecas = new ArrayList<>();
					int ya = braco ? Math.min(b.y() + 3, topo - 2) : topo;
					cabecas.add(new int[] {cx, ya, cz, fa, 0});
					if (braco) {
						// o braço sai do alto do poste por cima da rua que cruza, até o meio da faixa de quem chega por ela
						int dx = -a.ux();
						int dz = -a.uz();
						int ponta = ao - (v.via() == Via.AVENIDA ? 3 : 1);
						boolean pontaCaiu = estado == EstadoDoPoste.TORTO && this.dado(sn, k, 812) < 0.3;
						int ultimo = pontaCaiu ? ponta - 1 : ponta;
						for (int i = 1; i <= ultimo; i++) {
							// a ponta do braço (com a abraçadeira, mesmo sem a cabeça: ficou vazia) ou, se ela caiu, o cano partido
							// (as juntas do poste, 07/10/2026); o meio, a regra (ligar)
							int forma = i < ultimo ? 0 : pontaCaiu ? JuntasDoPoste.Forma.PARTIDA.ordinal() : JuntasDoPoste.Forma.PONTA.ordinal();
							bl.add(new Bloco(cx + dx * i, topo, cz + dz * i, Coisa.BRACO, rumo(dx, dz), forma, false));
						}
						if (pontaCaiu) {
							// a ponta do braço se foi, e a cabeça dela está no chão, embaixo
							this.deitar(lista, bl, cx + dx * ponta, cz + dz * ponta, Coisa.SEMAFORO, (fb + (int) (this.dado(sn, k, 813) * 4)) & 3,
									CABECA_CAIDA, false);
						} else {
							cabecas.add(new int[] {cx + dx * ponta, topo - 1, cz + dz * ponta, fb, 1});
							int fora = ao - 5;
							if (v.via() == Via.AVENIDA && fora >= 1 && fora < ponta && this.dado(sn, k, 813) < 0.35) {
								// na avenida, às vezes outra cabeça sobre a faixa de fora
								cabecas.add(new int[] {cx + dx * fora, topo - 1, cz + dz * fora, fb, 1});
							}
						}
					} else if (v != null && this.dado(sn, k, 814) < 0.6) {
						cabecas.add(new int[] {cx, ya - 1, cz, fb, 0});
					}
					int estadoDasCabecas = CABECA_INTEIRA;
					if (estado == EstadoDoPoste.ESTRUTURA) {
						// só a estrutura de ferro: sem as cabeças, ou só a carcaça delas
						estadoDasCabecas = this.dado(sn, k, 811) < 0.5 ? -1 : CABECA_CARCACA;
					}
					int torta = -1;
					if (estado == EstadoDoPoste.TORTO) {
						torta = cabecas.size() > 1 && this.dado(sn, k, 815) < 0.5 ? 1 : 0;
					}
					boolean virada = estado == EstadoDoPoste.TORTO && this.dado(sn, k, 816) < 0.5;
					for (int i = 0; i < cabecas.size() && estadoDasCabecas >= 0; i++) {
						int[] c = cabecas.get(i);
						int est = i == torta ? CABECA_TORTA : estadoDasCabecas;
						// a outra cabeça do torto girou no poste: olha para o lado errado
						int rumo = virada && i != torta ? (c[3] + 1) & 3 : c[3];
						Bloco cabeca = new Bloco(c[0], c[1], c[2], Coisa.SEMAFORO, rumo, est, c[4] == 1);
						if (c[4] == 0) {
							coluna.put(c[1], cabeca);
						} else {
							bl.add(cabeca);
						}
					}
					bl.addAll(0, coluna.values());
				}
				case AMASSADO -> {
					// o toco e o poste dobrado para fora da rua; a cabeça caiu no chão, ao lado
					int toco = 1 + (this.dado(sn, k, 811) < 0.5 ? 1 : 0);
					for (int y = b.y(); y < b.y() + toco; y++) {
						bl.add(new Bloco(cx, y, cz, Coisa.POSTE, 0, 0, false));
					}
					bl.add(new Bloco(cx, b.y() + toco, cz, Coisa.POSTE_TORTO, fb, this.dado(sn, k, 812) < 0.5 ? 0 : 1, false));
					this.deitar(lista, bl, cx + rx, cz + rz, Coisa.SEMAFORO, (int) (this.dado(sn, k, 813) * 4), CABECA_CAIDA, false);
				}
				case CAIDO -> {
					// caiu inteiro para dentro do cruzamento (para a rua de quem chega, ou para a que cruza), com a
					// cabeça na ponta; perto de uma explosão, para longe dela
					boolean toco = this.dado(sn, k, 811) < 0.6;
					int comprimento = topo - b.y() + 1;
					int[][] rumos = {{-rx, -rz}, {-a.ux(), -a.uz()}};
					boolean trocar = explosao != null
							? (cx - explosao.x()) * rumos[1][0] + (cz - explosao.z()) * rumos[1][1] > (cx - explosao.x()) * rumos[0][0] + (cz - explosao.z()) * rumos[0][1]
							: this.dado(sn, k, 812) < 0.5;
					if (trocar) {
						int[] t = rumos[0];
						rumos[0] = rumos[1];
						rumos[1] = t;
					}
					List<Bloco> melhor = null;
					int rumoDaQueda = 0;
					int menosFalhas = Integer.MAX_VALUE;
					for (int[] d : rumos) {
						List<Bloco> deitado = new ArrayList<>();
						int falhas = 0;
						for (int i = 1; i < comprimento; i++) {
							// o pé do caído encosta no toco, partido, ou leva a chapa da base, arrancado (as juntas do poste)
							int pe = i > 1 ? 0 : toco ? JuntasDoPoste.Forma.CAIDO_PARTIDO.ordinal() : JuntasDoPoste.Forma.CAIDO_ARRANCADO.ordinal();
							falhas += this.deitar(lista, deitado, cx + d[0] * i, cz + d[1] * i, Coisa.POSTE_CAIDO, rumo(d[0], d[1]), pe, false) ? 0 : 1;
						}
						falhas += this.deitar(lista, deitado, cx + d[0] * comprimento, cz + d[1] * comprimento, Coisa.SEMAFORO,
								(int) (this.dado(sn, k, 813) * 4), CABECA_CAIDA, false) ? 0 : 1;
						// a queda de avião (M4A2h-c): o caído deita para fora do núcleo e dos montes (o lado que encosta só se os dois encostam)
						if (this.encosta(deitado)) {
							falhas += 1000;
						}
						if (falhas < menosFalhas) {
							melhor = deitado;
							rumoDaQueda = rumo(d[0], d[1]);
							menosFalhas = falhas;
						}
					}
					if (toco) {
						// o toco partido (as juntas do poste, 07/10/2026): as lascas para o lado em que o resto caiu, que só se
						// sabe depois de escolher o lado da queda (a revisão de 07/10/2026)
						bl.add(new Bloco(cx, b.y(), cz, Coisa.POSTE, rumoDaQueda, JuntasDoPoste.Forma.TOCO.ordinal(), false));
					}
					bl.addAll(melhor);
				}
				// levaram o metal: o toco cortado, com as lascas (as juntas do poste, 07/10/2026)
				case SUMIDO -> bl.add(new Bloco(cx, b.y(), cz, Coisa.POSTE, fb, JuntasDoPoste.Forma.TOCO.ordinal(), false));
			}
			if (this.encosta(bl)) {
				// a queda (M4A2h-c): o caído que encosta dos dois lados fica no toco cortado; o que ainda encosta (a cabeça caída do amassado)
				// não nasce
				String depois = "nao_nasce";
				if (estado == EstadoDoPoste.CAIDO) {
					bl.clear();
					if (b.sapata()) {
						bl.add(new Bloco(cx, b.y() - 1, cz, Coisa.SAPATA, 0, 0, false));
					}
					bl.add(new Bloco(cx, b.y(), cz, Coisa.POSTE, fb, JuntasDoPoste.Forma.TOCO.ordinal(), false));
					estado = EstadoDoPoste.SUMIDO;
					depois = "toco";
				}
				int[] onde = decide != null ? decide : new int[] {cx, cz};
				if (this.encosta(bl)) {
					this.anotar(Tipo.SEMAFORO, QuedaNaMetropole.Objeto.SEMAFORO, onde[0], onde[1], antes.name().toLowerCase(Locale.ROOT), forcado, "nao_nasce");
					return null;
				}
				this.anotar(Tipo.SEMAFORO, QuedaNaMetropole.Objeto.SEMAFORO, onde[0], onde[1], antes.name().toLowerCase(Locale.ROOT), forcado, depois);
			} else if (forcado != null) {
				this.anotar(Tipo.SEMAFORO, QuedaNaMetropole.Objeto.SEMAFORO, decide[0], decide[1], antes.name().toLowerCase(Locale.ROOT), forcado,
						estado.name().toLowerCase(Locale.ROOT));
			}
			String nome = estado.name().toLowerCase(Locale.ROOT) + (braco ? ", com braço" : ", coluna");
			return new Objeto(Tipo.SEMAFORO, nome, cx, b.y(), cz, fa, ligar(bl), sementes(lista));
		}

		/**
		 * A faixa de pedestre na rua 'a', perto do cruzamento: a primeira janela de linhas (2 na rua, 3 na
		 * avenida) em que toda a pista de 'a' é mesmo dela (a esquina da avenida tem a calçada da rua entrando).
		 * Diz a última linha (a distância do nó), ou -1 se não coube.
		 */
		private int faixa(Povoado no, List<Trecho> lista, List<Aprox> ap, Aprox a, int k) {
			long sn = no.semente();
			int ox = -a.ux();
			int oz = -a.uz();
			int rx = -a.uz();
			int rz = a.ux();
			int largura = a.via() == Via.AVENIDA ? 3 : 2;
			int meia = (int) Math.floor(a.via().meiaPista);
			List<Integer> laterais = new ArrayList<>();
			for (int o = -meia; o <= meia; o++) {
				if (Leito.faixa(a.via(), Math.abs(o)) == Leito.Faixa.PISTA) {
					laterais.add(o);
				}
			}
			int d0 = (int) Math.ceil(viaQueCruza(ap, a).meiaPista);
			for (int inicio = d0; inicio <= d0 + 5; inicio++) {
				List<Pintura> linhas = new ArrayList<>();
				boolean cabe = true;
				double gasto = 0.15 + 0.45 * this.dado(sn, k, 818);
				for (int d = inicio; d < inicio + largura && cabe; d++) {
					for (int o : laterais) {
						int x = no.x() + ox * d + rx * o;
						int z = no.z() + oz * d + rz * o;
						Leito l = Leito.em(lista, x, z);
						if (l == null || l.rua() != a.t() || l.faixa() != Leito.Faixa.PISTA) {
							cabe = false;
							break;
						}
						linhas.add(new Pintura(x, (int) Math.floor(this.greide.altura(l.rua(), l.estacao())), z, a.ux() != 0, true, gasto));
					}
				}
				if (cabe) {
					int meio = inicio + largura / 2;
					// a queda de avião (M4A2h-c): a faixa não é pintada no núcleo nem nos montes (o lugar e a última linha ficam os de antes)
					List<Pintura> pintadas = this.foraDaQueda(linhas, no.x() + ox * meio, no.z() + oz * meio);
					this.pinturas.addAll(pintadas);
					if (!pintadas.isEmpty()) {
						this.objetos.add(new Objeto(Tipo.FAIXA, String.format(Locale.ROOT, "gasta %.0f%%", gasto * 100), no.x() + ox * meio,
								linhas.get(0).y() + 1, no.z() + oz * meio, rumo(ox, oz), List.of(), sementes(lista)));
					}
					return inicio + largura - 1;
				}
			}
			return -1;
		}

		/** O cruzamento sem semáforo: às vezes uma faixa, a PARE, a de pedestres, a de atenção. */
		private void semSemaforo(Povoado no, List<Trecho> lista, List<Aprox> ap, boolean cruz, boolean avNS, boolean avLO, boolean nsPrincipal,
				boolean loPrincipal) {
			long sn = no.semente();
			// as faixas: poucos cruzamentos, numa ou duas ruas
			double chanceDeFaixa = this.metropole ? (avNS && avLO ? 0.30 : avNS || avLO ? 0.25 : 0.10) : (nsPrincipal || loPrincipal ? 0.15 : 0.04);
			int[] ultimaLinha = new int[ap.size()];
			java.util.Arrays.fill(ultimaLinha, -1);
			if (this.dado(sn, 0, 840) < chanceDeFaixa) {
				int quantas = this.metropole && this.dado(sn, 0, 841) < 0.4 ? 2 : 1;
				List<Integer> ordem = this.embaralhar(ap.size(), sn, 842);
				for (int i : ordem) {
					if (quantas > 0 && ap.get(i).comprimento() >= 14) {
						ultimaLinha[i] = this.faixa(no, lista, ap, ap.get(i), i);
						quantas--;
					}
				}
			}
			// a PARE: na perna do T; na rua que chega na avenida; num cruzamento de ruas, na que não é a preferencial
			boolean[] pare = new boolean[ap.size()];
			if (!cruz) {
				for (int i = 0; i < ap.size(); i++) {
					Aprox a = ap.get(i);
					if (achar(ap, -a.ux(), -a.uz()) == null && this.dado(sn, 0, 850) < 0.30) {
						pare[i] = true;
					}
				}
			} else if (this.metropole && avNS != avLO) {
				if (this.dado(sn, 0, 850) < 0.5) {
					for (int i = 0; i < ap.size(); i++) {
						pare[i] = ap.get(i).via() == Via.RUA && this.dado(sn, i, 851) < 0.7;
					}
				}
			} else if (!this.metropole && nsPrincipal != loPrincipal) {
				for (int i = 0; i < ap.size(); i++) {
					boolean daPrincipal = (ap.get(i).ux() == 0) == nsPrincipal;
					pare[i] = !daPrincipal && this.dado(sn, i, 851) < 0.25;
				}
			} else if (!avNS && !avLO && this.dado(sn, 0, 850) < (this.metropole ? 0.10 : 0.08)) {
				// a preferencial é sorteada; a PARE fica numa rua da outra linha (às vezes nas duas)
				boolean preferencialNS = this.dado(sn, 0, 852) < 0.5;
				List<Integer> outra = new ArrayList<>();
				for (int i = 0; i < ap.size(); i++) {
					if ((ap.get(i).ux() == 0) != preferencialNS) {
						outra.add(i);
					}
				}
				if (!outra.isEmpty()) {
					int primeira = this.dado(sn, 0, 853) < 0.5 ? 0 : outra.size() - 1;
					pare[outra.get(primeira)] = true;
					if (this.dado(sn, 1, 853) < 0.3) {
						outra.forEach(i -> pare[i] = true);
					}
				}
			}
			boolean[] placa = new boolean[ap.size()];
			for (int i = 0; i < ap.size(); i++) {
				Aprox a = ap.get(i);
				if (!pare[i] || a.comprimento() < 14) {
					continue;
				}
				int oV = (int) Math.ceil(viaQueCruza(ap, a).meiaPista);
				int dist = Math.max(oV + 2, ultimaLinha[i] + 1) + (int) (this.dado(sn, i, 860) * 3);
				placa[i] = this.placa(Tipo.PARE, Coisa.PLACA_PARE, no, lista, a, dist, i * 8);
			}
			// a de pedestres, antes da faixa (nunca com a PARE na mesma rua)
			for (int i = 0; i < ap.size(); i++) {
				if (ultimaLinha[i] >= 0 && !pare[i] && this.dado(sn, i, 855) < 0.35) {
					int dist = ultimaLinha[i] + 3 + (int) (this.dado(sn, i, 856) * 4);
					placa[i] = this.placa(Tipo.PEDESTRE, Coisa.PLACA_PEDESTRE, no, lista, ap.get(i), dist, i * 8 + 1);
				}
			}
			// a de atenção ("cruzamento perigoso"), rara
			if (this.dado(sn, 0, 857) < 0.03) {
				for (int i : this.embaralhar(ap.size(), sn, 858)) {
					Aprox a = ap.get(i);
					if (!placa[i] && a.comprimento() >= 14) {
						int dist = (int) Math.ceil(viaQueCruza(ap, a).meiaPista) + 2 + (int) (this.dado(sn, i, 860) * 3);
						if (this.placa(Tipo.ATENCAO, Coisa.PLACA_ATENCAO, no, lista, a, dist, i * 8 + 2)) {
							break;
						}
					}
				}
			}
		}

		/** Os números de 0 a n-1 numa ordem sorteada. */
		private List<Integer> embaralhar(int n, long semente, long canal) {
			List<Integer> ordem = new ArrayList<>();
			for (int i = 0; i < n; i++) {
				ordem.add(i);
			}
			ordem.sort(Comparator.comparingDouble(i -> this.dado(semente, i, canal)));
			return ordem;
		}

		/**
		 * Uma placa na calçada da rua 'a', à direita de quem chega, 'dist' blocos antes do nó, olhando para
		 * quem chega. Diz se coube (a coluna é calçada da própria rua, longe do poste de luz).
		 */
		private boolean placa(Tipo tipo, Coisa coisa, Povoado no, List<Trecho> lista, Aprox a, int dist, int k) {
			long sn = no.semente();
			int ox = -a.ux();
			int oz = -a.uz();
			int rx = -a.uz();
			int rz = a.ux();
			int oA = (int) Math.ceil(a.via().meiaPista);
			int preferido = this.dado(sn, k, 861) < 0.7 ? 0 : 1;
			for (int tentativa = 0; tentativa < 4; tentativa++) {
				int e2 = (tentativa & 1) == 0 ? preferido : 1 - preferido;
				int d = dist + (tentativa >> 1);
				int x = no.x() + ox * d + rx * (oA + e2);
				int z = no.z() + oz * d + rz * (oA + e2);
				Leito l = Leito.em(lista, x, z);
				if (l == null || l.rua() != a.t() || l.faixa() != Leito.Faixa.CALCADA || this.posteDeLuz(l.rua(), l.estacao(), (int) Math.signum(l.lado()), 2.5)) {
					continue;
				}
				List<Bloco> bl = new ArrayList<>();
				int facing = rumo(ox, oz);
				EstadoDaPlaca estado = this.blocosDaPlaca(bl, lista, l, this.base(l, x, z), x, z, coisa, facing, this.dado(sn, k, 862),
						this.dado(sn, k, 863), true);
				// null: a queda de avião a levou (M4A2h-c); o lugar conta como posto (as outras placas do cruzamento ficam as de antes)
				if (estado != null) {
					this.objetos.add(new Objeto(tipo, estado.name().toLowerCase(Locale.ROOT), x, this.base(l, x, z).y(), z, facing, bl, sementes(lista)));
				}
				return true;
			}
			return false;
		}

		/**
		 * Os blocos de uma placa no pé (x, b.y, z), olhando para 'facing': inteira (45%), torta (22%), caída
		 * atrás do pé (15%; sem 'podeCair', o toco), só o toco (12%) ou sumida (6%); 30% furadas. Toda placa
		 * tem a sua ferrugem (o grauDaFerrugem, pela coluna do pé, canal 864), também o toco e a caída. Na cidade da queda de avião (M4A2h-c):
		 * null (não nasce: o pé no núcleo ou num monte, nada entra em 'bl'), ou o estado forçado pela coluna do pé; a caída que deitaria no
		 * núcleo ou num monte fica no toco.
		 */
		private EstadoDaPlaca blocosDaPlaca(List<Bloco> bl, List<Trecho> lista, Leito l, Base b, int x, int z, Coisa coisa, int facing, double sorteio,
				double furo, boolean podeCair) {
			EstadoDaPlaca estado = sorteio < 0.45 ? EstadoDaPlaca.INTEIRA : sorteio < 0.67 ? EstadoDaPlaca.TORTA : sorteio < 0.82 ? EstadoDaPlaca.CAIDA
					: sorteio < 0.94 ? EstadoDaPlaca.TOCO : EstadoDaPlaca.SUMIDA;
			EstadoDaPlaca antes = estado;
			Forcado forcado = this.queda == null ? null : this.forcado(QuedaNaMetropole.Objeto.PLACA, new int[] {x, z});
			if (forcado != null) {
				if (forcado.estado() == EstadoForcado.NAO_NASCE) {
					this.anotar(tipoDaPlaca(coisa), QuedaNaMetropole.Objeto.PLACA, x, z, antes.name().toLowerCase(Locale.ROOT), forcado, "nao_nasce");
					return null;
				}
				estado = placaNaQueda(estado, forcado);
			}
			if (estado == EstadoDaPlaca.CAIDA && !podeCair) {
				estado = EstadoDaPlaca.TOCO;
			}
			boolean furada = furo < 0.3;
			int ferrugem = grauDaFerrugem(this.dado(x, z, 864));
			int inicio = bl.size();
			boolean pelaQueda = false;
			if (b.sapata()) {
				bl.add(new Bloco(x, b.y() - 1, z, Coisa.SAPATA, 0, 0, false));
			}
			switch (estado) {
				case INTEIRA, TORTA -> {
					// o bloco da placa fica um acima do pé; o modelo desce a haste até o chão
					bl.add(new Bloco(x, b.y(), z, Coisa.LIVRE, 0, 0, false));
					bl.add(new Bloco(x, b.y() + 1, z, coisa, facing, estado == EstadoDaPlaca.INTEIRA ? PLACA_INTEIRA : PLACA_TORTA, furada, ferrugem));
				}
				case CAIDA -> {
					// o toco no pé e a placa deitada de costas, um bloco atrás dele
					bl.add(new Bloco(x, b.y(), z, coisa, facing, PLACA_TOCO, false, ferrugem));
					int[] frente = passo(facing);
					int deitada = bl.size();
					if (!this.deitar(lista, bl, x - frente[0], z - frente[1], coisa, facing, PLACA_CAIDA, furada, ferrugem)) {
						estado = EstadoDaPlaca.TOCO;
					} else if (this.encosta(bl.subList(inicio, bl.size()))) {
						// a queda (M4A2h-c): a placa deitada (com a calçada inteira debaixo dela) cairia no núcleo ou num monte; fica o toco
						bl.subList(deitada, bl.size()).clear();
						estado = EstadoDaPlaca.TOCO;
						pelaQueda = true;
					}
				}
				case TOCO -> bl.add(new Bloco(x, b.y(), z, coisa, facing, PLACA_TOCO, false, ferrugem));
				default -> {
				}
			}
			if (forcado != null || pelaQueda) {
				this.anotar(tipoDaPlaca(coisa), QuedaNaMetropole.Objeto.PLACA, x, z, antes.name().toLowerCase(Locale.ROOT), forcado,
						estado.name().toLowerCase(Locale.ROOT));
			}
			return estado;
		}

		// ------------------------------------------------------------------------- a rotatória (07/10/2026)
		/**
		 * As bocas da rotatória do centro da metrópole: a placa de dê a preferência na calçada de fora, à direita de quem entra
		 * (90% das bocas), às vezes a outra na ponta da ilha divisora (35%), as duas olhando para quem chega; e a faixa de
		 * pedestre atravessando a avenida logo depois da calçada da rotatória (70% das bocas), com a ilha divisora de refúgio.
		 * Nenhum semáforo no anel (o centro não é cruzamento: cidade). A linha tracejada de dê a preferência, pintada no chão, é
		 * da própria rotatória (Rotatoria, ObrasDaRotatoria). ⚑ As chances são proposta do agente.
		 */
		private void rotatoria(Rotatoria r) {
			long sr = r.semente();
			List<Trecho> doCentro = this.incidentes.getOrDefault(chave(this.centro.x(), this.centro.z()), List.of());
			for (int k = 0; k < 4; k++) {
				int[] dir = Rotatoria.direcao(k);
				Trecho braco = null;
				for (Trecho t : doCentro) {
					Povoado outro = t.a().equals(this.centro) ? t.b() : t.a();
					if (Integer.signum(outro.x() - this.centro.x()) == dir[0] && Integer.signum(outro.z() - this.centro.z()) == dir[1]) {
						braco = t;
					}
				}
				if (braco == null) {
					continue;
				}
				List<Trecho> lista = List.of(braco);
				int facing = rumo(dir[0], dir[1]);
				if (this.dado(sr, k, Rotatoria.C_PLACA) < 0.9) {
					for (int l : new int[] {-7, -6}) {
						int[] p = r.noBraco(k, r.pista() + 1, l);
						if (this.placaDaRotatoria(r, lista, p[0], p[1], facing, sr, k * 2)) {
							break;
						}
					}
				}
				if (this.dado(sr, k, Rotatoria.C_PLACA_NA_ILHA) < 0.35) {
					int[] p = r.noBraco(k, r.pista() + 2, 0);
					this.placaDaRotatoria(r, lista, p[0], p[1], facing, sr, k * 2 + 1);
				}
				if (this.dado(sr, k, Rotatoria.C_FAIXA) < 0.7) {
					this.faixaDaRotatoria(r, braco, k, facing, sr);
				}
			}
		}

		/** A placa de dê a preferência na coluna (x, z) da calçada de fora ou da ilha divisora; diz se coube. */
		private boolean placaDaRotatoria(Rotatoria r, List<Trecho> lista, int x, int z, int facing, long sr, int k) {
			Rotatoria.Zona zona = r.zona(x, z);
			if (zona != Rotatoria.Zona.CALCADA && zona != Rotatoria.Zona.DIVISOR || !r.livre(x, z)) {
				return false;
			}
			int[] b = r.baseDaPlaca(x, z);
			List<Bloco> bl = new ArrayList<>();
			// sem cair de costas: a placa caída deita pela regra do Leito, que não conhece a calçada da rotatória (vira o toco)
			EstadoDaPlaca estado = this.blocosDaPlaca(bl, lista, null, new Base(b[0], b[1] == 1, b[0] - 2, false), x, z, Coisa.PLACA_PREFERENCIA,
					facing, this.dado(sr, k, Rotatoria.C_PLACA_ESTADO), this.dado(sr, k, Rotatoria.C_PLACA_FURO), false);
			if (estado != null) {
				this.objetos.add(new Objeto(Tipo.PREFERENCIA, estado.name().toLowerCase(Locale.ROOT), x, b[0], z, facing, bl, sementes(lista)));
			}
			return true;
		}

		/** A faixa de pedestre de 3 linhas atravessando a pista do braço k logo depois da calçada de fora da rotatória. */
		private void faixaDaRotatoria(Rotatoria r, Trecho braco, int k, int facing, long sr) {
			double gasto = 0.15 + 0.45 * this.dado(sr, k, Rotatoria.C_FAIXA_GASTO);
			boolean emX = braco.a().z() == braco.b().z();
			List<Trecho> lista = List.of(braco);
			List<Pintura> linhas = new ArrayList<>();
			for (int s = r.calcada() + 1; s <= r.calcada() + 3; s++) {
				for (int l = -6; l <= 6; l++) {
					int[] p = r.noBraco(k, s, l);
					Leito le = Leito.em(lista, p[0], p[1]);
					if (le == null || le.faixa() != Leito.Faixa.PISTA) {
						continue;
					}
					linhas.add(new Pintura(p[0], (int) Math.floor(this.greide.altura(braco, le.estacao())), p[1], emX, true, gasto));
				}
			}
			if (linhas.isEmpty()) {
				return;
			}
			int[] meio = r.noBraco(k, r.calcada() + 2, 0);
			List<Pintura> pintadas = this.foraDaQueda(linhas, meio[0], meio[1]);
			if (pintadas.isEmpty()) {
				return;
			}
			this.pinturas.addAll(pintadas);
			this.objetos.add(new Objeto(Tipo.FAIXA, String.format(Locale.ROOT, "rotatória, gasta %.0f%%", gasto * 100), meio[0], linhas.get(0).y() + 1,
					meio[1], facing, List.of(), sementes(lista)));
		}

		// ------------------------------------------------------------------------- os pontos de ônibus
		/** Quanto deixar livre na ponta 'no' do trecho: a outra rua e 12 blocos (pelo menos 14); na praça, a margem dos carros. */
		private double margem(Povoado no, Trecho t) {
			if (no.equals(this.centro)) {
				return this.praca * Math.sqrt(2) + 4;
			}
			double borda = 0;
			for (Trecho outra : this.incidentes.getOrDefault(chave(no.x(), no.z()), List.of())) {
				if (outra != t) {
					borda = Math.max(borda, outra.via().borda);
				}
			}
			return Math.max(14, borda + 12);
		}

		/** A estação s0 (de um ponto de 'n' blocos) longe dos postes de luz do mesmo lado, ou -1. */
		private int longeDosPostes(Trecho t, int lado, int s0, int n, int de, int ate) {
			for (int s : new int[] {s0, s0 + 5, s0 - 5}) {
				if (s >= de && s <= ate && !this.posteDeLuz(t, s + (n - 1) / 2.0, lado, n / 2.0 + 2)) {
					return s;
				}
			}
			return -1;
		}

		/**
		 * Os abrigos da metrópole: as avenidas e 30% das linhas de rua são linhas de ônibus. Por trecho e por
		 * lado, 18% na avenida, 12% na rua de linha e 1,5% nas outras; longe dos cruzamentos, da praça, dos
		 * postes de luz, das rodovias e de outro ponto do mesmo lado da mesma linha (40 blocos).
		 */
		private void pontosDaMetropole(List<Trecho> lista) {
			long sm = this.centro.semente();
			Map<String, List<Double>> porLinha = new HashMap<>();
			for (Trecho t : lista) {
				boolean ns = t.a().x() == t.b().x();
				int linha = ns ? t.a().x() : t.a().z();
				boolean deOnibus = t.via() == Via.AVENIDA || this.dado(sm, linha, ns ? 820 : 829) < 0.3;
				for (int lado = -1; lado <= 1; lado += 2) {
					double chance = t.via() == Via.AVENIDA ? 0.18 : deOnibus ? 0.12 : 0.015;
					if (this.dado(t.semente(), lado, 821) < chance) {
						this.abrigo(t, lado, porLinha.computeIfAbsent((ns ? "ns" : "lo") + linha + ":" + lado, c -> new ArrayList<>()));
					}
				}
			}
		}

		private void abrigo(Trecho t, int lado, List<Double> daLinha) {
			long ts = t.semente();
			int n = this.dado(ts, lado, 824) < 0.5 ? 3 : 4;
			int de = (int) Math.ceil(this.margem(t.a(), t));
			int ate = (int) Math.floor(t.comprimento() - this.margem(t.b(), t)) - n;
			if (ate < de) {
				return;
			}
			int s0 = this.longeDosPostes(t, lado, de + (int) (this.dado(ts, lado, 822) * (ate - de + 1)), n, de, ate);
			if (s0 < 0) {
				return;
			}
			int ux = Integer.signum(t.b().x() - t.a().x());
			int uz = Integer.signum(t.b().z() - t.a().z());
			int nx = -uz * lado;
			int nz = ux * lado;
			// o meio do ponto, ao longo da linha (para o espaço entre os pontos)
			double meio = (ux != 0 ? t.a().x() : t.a().z()) + s0 + (n - 1) / 2.0;
			for (double outro : daLinha) {
				if (Math.abs(outro - meio) < 40) {
					return;
				}
			}
			int oF = (int) Math.ceil(t.via().meiaPista);
			int oT = oF + 1;
			int mx = t.a().x() + ux * (s0 + n / 2) + nx * oF;
			int mz = t.a().z() + uz * (s0 + n / 2) + nz * oF;
			if (this.pertoDeRodovia(mx + 0.5, mz + 0.5, 20)) {
				return;
			}
			int[] y = new int[n];
			int maisAlto = Integer.MIN_VALUE;
			for (int i = 0; i < n; i++) {
				y[i] = (int) Math.floor(this.greide.altura(t, s0 + i));
				maisAlto = Math.max(maisAlto, y[i]);
				for (int o : new int[] {oF, oT}) {
					if (this.soterrado(t.a().x() + ux * (s0 + i) + nx * o, t.a().z() + uz * (s0 + i) + nz * o)) {
						return;
					}
				}
			}
			daLinha.add(meio);
			int teto = maisAlto + 5;
			int paraARua = rumo(-nx, -nz);
			int eixo = rumo(ux, uz);
			EstadoDoAbrigo estado;
			double e = this.dado(ts, lado, 823);
			if (this.explosaoPerto(mx, y[n / 2] + 2, mz) != null) {
				estado = e < 0.6 ? EstadoDoAbrigo.DESTRUIDO : EstadoDoAbrigo.SUMIDO;
			} else {
				estado = e < 0.25 ? EstadoDoAbrigo.INTEIRO : e < 0.50 ? EstadoDoAbrigo.SEM_VIDRO : e < 0.65 ? EstadoDoAbrigo.SEM_TETO
						: e < 0.80 ? EstadoDoAbrigo.ESTRUTURA : e < 0.92 ? EstadoDoAbrigo.DESTRUIDO : EstadoDoAbrigo.SUMIDO;
			}
			// a queda de avião (M4A2h-c): o abrigo cuja pegada (as 2 fileiras de colunas) encosta no núcleo ou num monte não nasce (o ponto da
			// linha fica: o ônibus dele é do mod Carros, que tira o que a queda engole); o de perto, no estado forçado (a tabela 4.8)
			EstadoDoAbrigo estadoAntes = estado;
			Forcado forcado = null;
			int[] decide = null;
			if (this.queda != null) {
				List<int[]> pegada = new ArrayList<>();
				for (int i = 0; i < n; i++) {
					for (int o : new int[] {oF, oT}) {
						pegada.add(new int[] {t.a().x() + ux * (s0 + i) + nx * o, t.a().z() + uz * (s0 + i) + nz * o});
					}
				}
				decide = this.pior(pegada);
				forcado = this.forcado(QuedaNaMetropole.Objeto.ABRIGO, decide);
				if (forcado != null && forcado.estado() == EstadoForcado.NAO_NASCE) {
					this.anotar(Tipo.PONTO_METROPOLE, QuedaNaMetropole.Objeto.ABRIGO, decide[0], decide[1], estadoAntes.name().toLowerCase(Locale.ROOT),
							forcado, "nao_nasce");
					this.pontos.computeIfAbsent(ts, c -> new ArrayList<>()).add(new Ponto(s0, n, lado, true));
					return;
				}
				estado = abrigoNaQueda(estado, forcado);
			}
			int notas = this.naQueda.size();
			List<Trecho> soEle = List.of(t);
			List<Bloco> bl = new ArrayList<>();
			boolean deBanco = estado != EstadoDoAbrigo.SUMIDO || this.dado(ts, lado, 826) < 0.5;
			for (int i = 0; i < n; i++) {
				int s = s0 + i;
				int fx = t.a().x() + ux * s + nx * oF;
				int fz = t.a().z() + uz * s + nz * oF;
				int tx = t.a().x() + ux * s + nx * oT;
				int tz = t.a().z() + uz * s + nz * oT;
				// o piso do abrigo: a calçada inteira, sem a laje (todas as colunas na mesma altura)
				bl.add(new Bloco(fx, y[i] + 1, fz, Coisa.PLATAFORMA, 0, 0, false));
				bl.add(new Bloco(tx, y[i] + 1, tz, Coisa.PLATAFORMA, 0, 0, false));
				boolean ponta = i == 0 || i == n - 1;
				if (ponta && estado != EstadoDoAbrigo.SUMIDO) {
					int alto = estado == EstadoDoAbrigo.DESTRUIDO ? y[i] + 2 : teto - 1;
					for (int yy = y[i] + 2; yy <= alto; yy++) {
						bl.add(new Bloco(tx, yy, tz, Coisa.POSTE, 0, 0, false));
					}
				}
				if (!ponta && (estado == EstadoDoAbrigo.INTEIRO || estado == EstadoDoAbrigo.SEM_TETO)) {
					for (int j = 0; j < 2; j++) {
						double v = this.dado(ts, lado * 100 + i * 2 + j, 825);
						if (v < 0.80) {
							bl.add(new Bloco(tx, y[i] + 2 + j, tz, v < 0.45 ? Coisa.VIDRO_SUJO : Coisa.VIDRO_QUEBRADO, eixo, 0, false));
						}
					}
				}
				if (!ponta && estado == EstadoDoAbrigo.ESTRUTURA) {
					// sem a cobertura: a viga de cano entre os pilares
					bl.add(new Bloco(tx, teto - 1, tz, Coisa.BRACO, eixo, 0, false));
				}
				boolean banco = !ponta && deBanco && (i == 1 || this.dado(ts, lado * 100 + i, 826) < 0.7)
						&& (estado != EstadoDoAbrigo.ESTRUTURA || this.dado(ts, lado * 100 + i, 827) < 0.5);
				if (banco) {
					double q = this.dado(ts, lado * 100 + i, 839);
					boolean quebrado = estado == EstadoDoAbrigo.DESTRUIDO ? q < 0.5 : q < 0.2;
					bl.add(new Bloco(fx, y[i] + 2, fz, Coisa.BANCO, paraARua, quebrado ? 1 : 0, false));
				}
				if (estado == EstadoDoAbrigo.INTEIRO || estado == EstadoDoAbrigo.SEM_VIDRO) {
					for (int fileira = 0; fileira < 2; fileira++) {
						double chapa = this.dado(ts, lado * 100 + i * 2 + fileira, 828);
						if (estado == EstadoDoAbrigo.INTEIRO && chapa > 0.9) {
							continue;
						}
						bl.add(new Bloco(fileira == 0 ? fx : tx, teto, fileira == 0 ? fz : tz, Coisa.COBERTURA, paraARua, chapa < 0.1 ? 1 : 0, fileira == 0));
					}
				}
			}
			if (estado == EstadoDoAbrigo.SEM_TETO || estado == EstadoDoAbrigo.DESTRUIDO) {
				// as chapas da cobertura no chão, na beira da rua (ou em cima do piso do abrigo)
				int caidas = estado == EstadoDoAbrigo.SEM_TETO && this.dado(ts, lado, 830) < 0.5 ? 2 : 1;
				for (int c = 0; c < caidas; c++) {
					int i = (int) (this.dado(ts, lado * 10 + c, 831) * n);
					int s = s0 + i;
					if (c == 0 && estado == EstadoDoAbrigo.DESTRUIDO) {
						bl.add(new Bloco(t.a().x() + ux * s + nx * oF, y[i] + 2, t.a().z() + uz * s + nz * oF, Coisa.COBERTURA, paraARua, 0, false));
					} else {
						this.deitar(soEle, bl, t.a().x() + ux * s + nx * (oF - 1), t.a().z() + uz * s + nz * (oF - 1), Coisa.COBERTURA,
								(paraARua + c) & 3, c, false);
					}
				}
			}
			// a placa: no meio-fio, antes do abrigo para quem vem (60%) ou depois dele
			boolean comPlaca = estado != EstadoDoAbrigo.SUMIDO || !deBanco;
			if (comPlaca) {
				int antes = lado > 0 ? s0 - 1 : s0 + n;
				int depois = lado > 0 ? s0 + n : s0 - 1;
				int sp = this.dado(ts, lado, 832) < 0.6 ? antes : depois;
				int px = t.a().x() + ux * sp + nx * oF;
				int pz = t.a().z() + uz * sp + nz * oF;
				Leito l = Leito.em(soEle, px, pz);
				if (l != null && l.faixa() == Leito.Faixa.CALCADA) {
					this.blocosDaPlaca(bl, soEle, l, this.base(l, px, pz), px, pz, Coisa.PLACA_ONIBUS, rumo(-ux * lado, -uz * lado),
							estado == EstadoDoAbrigo.DESTRUIDO ? 0.5 + 0.5 * this.dado(ts, lado, 833) : 0.75 * this.dado(ts, lado, 833),
							this.dado(ts, lado, 834), false);
				}
			}
			int im = n / 2;
			this.pontos.computeIfAbsent(ts, c -> new ArrayList<>()).add(new Ponto(s0, n, lado, true));
			if (this.encosta(bl)) {
				// a queda (M4A2h-c): uma chapa caída ou a placa do ponto no núcleo ou num monte; o abrigo não nasce
				int[] onde = decide != null ? decide : new int[] {t.a().x() + ux * (s0 + im) + nx * oF, t.a().z() + uz * (s0 + im) + nz * oF};
				// a placa do ponto ia com ele: a anotação dela sai
				this.naQueda.subList(notas, this.naQueda.size()).clear();
				this.anotar(Tipo.PONTO_METROPOLE, QuedaNaMetropole.Objeto.ABRIGO, onde[0], onde[1], estadoAntes.name().toLowerCase(Locale.ROOT), forcado,
						"nao_nasce");
				return;
			}
			if (forcado != null) {
				this.anotar(Tipo.PONTO_METROPOLE, QuedaNaMetropole.Objeto.ABRIGO, decide[0], decide[1], estadoAntes.name().toLowerCase(Locale.ROOT), forcado,
						estado.name().toLowerCase(Locale.ROOT));
			}
			// só a estrutura: os pilares das pontas dobram no alto para a viga (as juntas do poste, 07/10/2026)
			this.objetos.add(new Objeto(Tipo.PONTO_METROPOLE, estado.name().toLowerCase(Locale.ROOT), t.a().x() + ux * (s0 + im) + nx * oF, y[im] + 2,
					t.a().z() + uz * (s0 + im) + nz * oF, paraARua, ligar(bl), List.of(ts)));
		}

		/**
		 * Os pontos da vila: só a placa na calçada (o pedido do dono: "apenas um símbolo ou placa na rua"), nas
		 * ruas da cruz principal (8% por trecho e lado), numa linha sorteada (6%, em metade das vilas) e,
		 * raros, nas outras (1%); em 35%, a faixa amarela da parada no meio-fio, depois da placa.
		 */
		private void pontosDaVila(List<Trecho> lista) {
			long sv = this.centro.semente();
			String extra = null;
			if (this.dado(sv, 0, 820) < 0.5) {
				List<String> linhas = new ArrayList<>();
				for (Trecho t : lista) {
					boolean ns = t.a().x() == t.b().x();
					int linha = ns ? t.a().x() : t.a().z();
					String nome = (ns ? "ns" : "lo") + linha;
					if (linha != (ns ? this.centro.x() : this.centro.z()) && !linhas.contains(nome)) {
						linhas.add(nome);
					}
				}
				if (!linhas.isEmpty()) {
					extra = linhas.get((int) (this.dado(sv, 1, 820) * linhas.size()));
				}
			}
			for (Trecho t : lista) {
				boolean ns = t.a().x() == t.b().x();
				int linha = ns ? t.a().x() : t.a().z();
				boolean principal = linha == (ns ? this.centro.x() : this.centro.z());
				boolean daExtra = ((ns ? "ns" : "lo") + linha).equals(extra);
				for (int lado = -1; lado <= 1; lado += 2) {
					double chance = principal ? 0.08 : daExtra ? 0.06 : 0.01;
					if (this.dado(t.semente(), lado, 821) < chance) {
						this.placaDeOnibus(t, lado);
					}
				}
			}
		}

		private void placaDeOnibus(Trecho t, int lado) {
			long ts = t.semente();
			int de = (int) Math.ceil(this.margem(t.a(), t));
			int ate = (int) Math.floor(t.comprimento() - this.margem(t.b(), t));
			if (ate < de) {
				return;
			}
			int s0 = this.longeDosPostes(t, lado, de + (int) (this.dado(ts, lado, 822) * (ate - de + 1)), 1, de, ate);
			if (s0 < 0) {
				return;
			}
			int ux = Integer.signum(t.b().x() - t.a().x());
			int uz = Integer.signum(t.b().z() - t.a().z());
			int nx = -uz * lado;
			int nz = ux * lado;
			int oF = (int) Math.ceil(t.via().meiaPista);
			int x = t.a().x() + ux * s0 + nx * oF;
			int z = t.a().z() + uz * s0 + nz * oF;
			List<Trecho> soEle = List.of(t);
			Leito l = Leito.em(soEle, x, z);
			if (l == null || l.faixa() != Leito.Faixa.CALCADA || this.pertoDeRodovia(x + 0.5, z + 0.5, 20)) {
				return;
			}
			List<Bloco> bl = new ArrayList<>();
			int facing = rumo(-ux * lado, -uz * lado);
			EstadoDaPlaca estado = this.blocosDaPlaca(bl, soEle, l, this.base(l, x, z), x, z, Coisa.PLACA_ONIBUS, facing, 0.85 * this.dado(ts, lado, 823),
					this.dado(ts, lado, 834), true);
			boolean amarela = this.dado(ts, lado, 828) < 0.35;
			if (amarela) {
				// a faixa amarela da parada, no meio-fio, depois da placa (no sentido de quem anda daquele lado)
				int quantos = 4 + (int) (this.dado(ts, lado, 835) * 3);
				for (int j = 1; j <= quantos; j++) {
					int s = s0 + lado * j;
					int px = t.a().x() + ux * s + nx * (oF - 1);
					int pz = t.a().z() + uz * s + nz * (oF - 1);
					Leito p = Leito.em(soEle, px, pz);
					if (p != null && p.faixa() == Leito.Faixa.PISTA) {
						this.pinturas.add(new Pintura(px, (int) Math.floor(this.greide.altura(t, p.estacao())), pz, ux != 0, false, 0.2));
					}
				}
			}
			this.objetos.add(new Objeto(Tipo.PONTO_VILA, estado.name().toLowerCase(Locale.ROOT) + (amarela ? ", com a faixa amarela" : ""), x,
					this.base(l, x, z).y(), z, facing, bl, List.of(ts)));
			this.pontos.computeIfAbsent(ts, c -> new ArrayList<>()).add(new Ponto(s0, 1, lado, false));
		}

		// ------------------------------------------------------------------------- os bicicletários
		/** No máximo tantos bicicletários numa vila. ⚑ proposta do agente */
		private static final int BICICLETARIOS_POR_VILA = 4;

		/**
		 * Os BICICLETÁRIOS da vila (pedido do dono de 07/10/2026: "bicicletários (estruturas de ferro) nas cidades
		 * menores"; nunca na metrópole). Onde se deixa a bicicleta: na calçada da frente da escola (60%), do mercado
		 * (40%), da igreja (15%) e das lojas, farmácias e conveniências da cruz principal (8%), e na calçada da cruz
		 * principal logo depois da praça (35% das vilas); no máximo BICICLETARIOS_POR_VILA. ⚑ Os números são proposta do
		 * agente. Canais 870 (a chance e o lugar), 871 (o deslocamento), 872 (2 ou 3 arcos), 873 (a forma de cada arco) e
		 * 874 (a ferrugem).
		 */
		private void bicicletariosDaVila(List<Trecho> lista) {
			long sv = this.centro.semente();
			int postos = 0;
			if (this.dado(sv, 0, 870) < 0.35) {
				// junto da praça: numa das ruas da cruz que saem do centro, logo depois da margem dela
				List<Trecho> daPraca = new ArrayList<>();
				for (Trecho t : lista) {
					if (t.a().equals(this.centro) || t.b().equals(this.centro)) {
						daPraca.add(t);
					}
				}
				if (!daPraca.isEmpty()) {
					Trecho t = daPraca.get((int) (this.dado(sv, 1, 870) * daPraca.size()));
					int lado = this.dado(sv, 2, 870) < 0.5 ? 1 : -1;
					int n = this.dado(sv, 0, 872) < 0.5 ? 2 : 3;
					double m = this.margem(this.centro, t);
					int passo = (int) (this.dado(sv, 0, 871) * 3);
					int alvo = t.a().equals(this.centro) ? (int) Math.ceil(m) + passo : (int) Math.floor(t.comprimento() - m) - n + 1 - passo;
					postos += this.bicicletario(lista, t, lado, alvo, n, "na praça") ? 1 : 0;
				}
			}
			for (Predio p : this.predios) {
				if (postos >= BICICLETARIOS_POR_VILA) {
					break;
				}
				long ps = p.semente();
				double chance = switch (p.tipo()) {
					case ESCOLA -> 0.60;
					case MERCADO -> 0.40;
					case IGREJA -> 0.15;
					case LOJA, FARMACIA, CONVENIENCIA -> 0.08;
					default -> 0;
				};
				if (chance == 0 || this.dado(ps, 0, 870) >= chance) {
					continue;
				}
				// a rua da fachada: a mais perto do meio dela, paralela a ela
				int[] f = fachada(p);
				Trecho rua = null;
				Posicao pos = null;
				for (Trecho t : lista) {
					Posicao q = Povoados.posicao(t, f[0] + 0.5, f[1] + 0.5);
					boolean paralela = t.a().x() == t.b().x() ? f[2] != 0 : f[3] != 0;
					if (q == null || !paralela || Math.abs(q.lado()) > t.via().borda + 3 || q.estacao() <= 0 || q.estacao() >= t.comprimento()) {
						continue;
					}
					if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
						rua = t;
						pos = q;
					}
				}
				boolean loja = p.tipo() == Predio.Tipo.LOJA || p.tipo() == Predio.Tipo.FARMACIA || p.tipo() == Predio.Tipo.CONVENIENCIA;
				if (rua == null || loja && !this.daCruz(rua)) {
					continue;
				}
				// no meio da fachada, deslocado até 3 blocos para um lado ou o outro (sem passar dela)
				int n = this.dado(ps, 1, 872) < 0.5 ? 2 : 3;
				int meiaFachada = (f[2] != 0 ? p.z1() - p.z0() : p.x1() - p.x0()) / 2;
				int folga = Math.max(0, Math.min(3, meiaFachada - n));
				int desvio = (int) Math.round((this.dado(ps, 1, 871) * 2 - 1) * folga);
				int alvo = (int) Math.round(pos.estacao() - (n - 1) / 2.0) + desvio;
				String onde = switch (p.tipo()) {
					case ESCOLA -> "na escola";
					case MERCADO -> "no mercado";
					case IGREJA -> "na igreja";
					case FARMACIA -> "na farmácia";
					case CONVENIENCIA -> "na conveniência";
					default -> "na loja";
				};
				postos += this.bicicletario(lista, rua, pos.lado() >= 0 ? 1 : -1, alvo, n, onde) ? 1 : 0;
			}
		}

		/** O trecho é de uma das duas ruas da cruz principal (as que passam pelo centro)? */
		private boolean daCruz(Trecho t) {
			boolean ns = t.a().x() == t.b().x();
			return ns ? t.a().x() == this.centro.x() : t.a().z() == this.centro.z();
		}

		/** O ponto (x, z) do meio da fachada, logo fora do lote, e a normal para fora {x, z, nx, nz} (a conta do NaFrente.fachada). */
		private static int[] fachada(Predio p) {
			int cx = (p.x0() + p.x1()) / 2;
			int cz = (p.z0() + p.z1()) / 2;
			return switch (p.frente()) {
				case NORTE -> new int[] {cx, p.z0() - 1, 0, -1};
				case SUL -> new int[] {cx, p.z1() + 1, 0, 1};
				case LESTE -> new int[] {p.x1() + 1, cz, 1, 0};
				case OESTE -> new int[] {p.x0() - 1, cz, -1, 0};
			};
		}

		/**
		 * Quanto deixar livre na ponta 'no' do trecho para o bicicletário: na praça, a margem dos carros; na esquina, a
		 * borda da outra rua e 8 blocos, pelo menos 12 (ali ficam o semáforo, a PARE, a faixa e a placa de pedestres). ⚑
		 */
		private double margemDoBicicletario(Povoado no, Trecho t) {
			if (no.equals(this.centro)) {
				return this.margem(no, t);
			}
			double borda = 0;
			for (Trecho outra : this.incidentes.getOrDefault(chave(no.x(), no.z()), List.of())) {
				if (outra.semente() != t.semente()) {
					borda = Math.max(borda, outra.via().borda);
				}
			}
			return Math.max(12, borda + 8);
		}

		/**
		 * Um bicicletário de 'n' arcos no lado 'lado' do trecho, com o primeiro arco na estação 'alvo' (ou na mais perto
		 * dela que sirva): na coluna de dentro da calçada, a do quintal (a do meio-fio fica para a bicicleta presa),
		 * paralelo à rua, com a frente para ela; longe das esquinas, dos postes de luz (do pé, e do poste caído, que
		 * deita na mesma coluna do arco: ⛑ 07/10/2026, a revisão achou 3,8% dos bicicletários planejados em cima de
		 * um, e o arco que o Mobiliario recusa ou o poste cortado dependiam da ordem dos chunks), das rodovias, do
		 * ponto de ônibus (o ônibus parado abre a porta para a calçada) e de qualquer peça que já esteja ali; nunca no
		 * monte de um prédio desabado. Cada arco sai inteiro (88%), torto (9%) ou caído (3%); perto de uma explosão,
		 * inteiro (15%), torto (35%) ou caído (50%). A ferrugem é uma só por bicicletário, a dos veículos: pouca 35%,
		 * média 40%, muita 25%. Na laje da calçada, o arco fica na sapata de concreto. Diz se coube.
		 */
		private boolean bicicletario(List<Trecho> lista, Trecho t, int lado, int alvo, int n, String onde) {
			long ts = t.semente();
			int oD = (int) Math.ceil(t.via().meiaPista) + 1;
			if (oD >= t.via().borda) {
				return false;
			}
			int de = (int) Math.ceil(this.margemDoBicicletario(t.a(), t));
			int ate = (int) Math.floor(t.comprimento() - this.margemDoBicicletario(t.b(), t)) - n + 1;
			if (ate < de) {
				return false;
			}
			// como o longeDosPostes, e também longe do poste caído (nada dele a menos de um bloco dos arcos, como as peças)
			int s0 = -1;
			for (int desvio : new int[] {0, 5, -5}) {
				int s = Math.max(de, Math.min(ate, alvo)) + desvio;
				if (s >= de && s <= ate && !this.posteDeLuz(t, s + (n - 1) / 2.0, lado, n / 2.0 + 2) && !this.posteCaido(t, s - 1, s + n, lado)) {
					s0 = s;
					break;
				}
			}
			if (s0 < 0) {
				return false;
			}
			double meio = s0 + (n - 1) / 2.0;
			for (Ponto p : this.pontos.getOrDefault(ts, List.of())) {
				if (p.lado() == lado && Math.abs(p.estacao() + (p.comprimento() - 1) / 2.0 - meio) < 9) {
					return false;
				}
			}
			int ux = Integer.signum(t.b().x() - t.a().x());
			int uz = Integer.signum(t.b().z() - t.a().z());
			int nx = -uz * lado;
			int nz = ux * lado;
			// as colunas do arco (oD) e da bicicleta (oD - 1): calçada do próprio trecho, sem o monte de entulho
			for (int i = 0; i < n; i++) {
				for (int o = oD - 1; o <= oD; o++) {
					int x = t.a().x() + ux * (s0 + i) + nx * o;
					int z = t.a().z() + uz * (s0 + i) + nz * o;
					Leito l = Leito.em(lista, x, z);
					if (l == null || l.rua().semente() != ts || l.faixa() != Leito.Faixa.CALCADA || this.soterrado(x, z)) {
						return false;
					}
				}
			}
			int mx = t.a().x() + ux * (s0 + n / 2) + nx * oD;
			int mz = t.a().z() + uz * (s0 + n / 2) + nz * oD;
			if (this.pertoDeRodovia(mx + 0.5, mz + 0.5, 20)) {
				return false;
			}
			// nenhuma peça a menos de um bloco do arco e da coluna da bicicleta (a placa, o semáforo, outro bicicletário)
			java.util.Set<Long> ocupadas = new java.util.HashSet<>();
			for (Objeto o : this.objetos) {
				for (Bloco b : o.blocos()) {
					ocupadas.add(chave(b.x(), b.z()));
				}
			}
			for (int s = s0 - 1; s <= s0 + n; s++) {
				for (int o = oD - 2; o <= oD + 1; o++) {
					if (ocupadas.contains(chave(t.a().x() + ux * s + nx * o, t.a().z() + uz * s + nz * o))) {
						return false;
					}
				}
			}
			long k = lado * 4096L + s0;
			double uf = this.dado(ts, k, 874);
			int ferrugem = uf < 0.35 ? 1 : uf < 0.75 ? 2 : 3;
			int facing = rumo(-nx, -nz);
			List<Bloco> bl = new ArrayList<>();
			int inteiros = 0;
			int tortos = 0;
			int caidos = 0;
			int yMeio = 0;
			for (int i = 0; i < n; i++) {
				int x = t.a().x() + ux * (s0 + i) + nx * oD;
				int z = t.a().z() + uz * (s0 + i) + nz * oD;
				Base b = this.base(Leito.em(lista, x, z), x, z);
				double e = this.dado(ts, k * 8 + i, 873);
				int forma = this.explosaoPerto(x, b.y(), z) != null
						? (e < 0.15 ? BICICLETARIO_INTEIRO : e < 0.50 ? BICICLETARIO_TORTO : BICICLETARIO_CAIDO)
						: (e < 0.88 ? BICICLETARIO_INTEIRO : e < 0.97 ? BICICLETARIO_TORTO : BICICLETARIO_CAIDO);
				if (b.sapata()) {
					bl.add(new Bloco(x, b.y() - 1, z, Coisa.SAPATA, 0, 0, false));
				}
				bl.add(new Bloco(x, b.y(), z, Coisa.BICICLETARIO, facing, estadoDoBicicletario(forma, ferrugem), false));
				inteiros |= forma == BICICLETARIO_INTEIRO ? 1 << i : 0;
				tortos += forma == BICICLETARIO_TORTO ? 1 : 0;
				caidos += forma == BICICLETARIO_CAIDO ? 1 : 0;
				if (i == n / 2) {
					yMeio = b.y();
				}
			}
			String estado = (caidos > 0 ? "caido" : tortos > 0 ? "torto" : "inteiro") + ", " + n + " arcos, ferrugem " + ferrugem + ", " + onde;
			this.objetos.add(new Objeto(Tipo.BICICLETARIO, estado, mx, yMeio, mz, facing, bl, List.of(ts)));
			this.bicicletarios.computeIfAbsent(ts, c -> new ArrayList<>()).add(new Bicicletario(s0, n, lado, oD, inteiros));
			return true;
		}

		// ------------------------------------------------------------------------- a rodovia
		/**
		 * A chance da placa de atenção antes de um trecho destruído, em cada sentido. ⚑ Com 12% (a proposta do
		 * desenho) saiu 1 placa a cada 1,3 km de rodovia, quase todas desta: "de vez em quando" pede menos.
		 */
		private static final double ANTES_DO_DESTRUIDO = 0.06;

		/** Uma placa possível da rodovia: a estação, o lado, a placa e a prioridade (0 primeiro). */
		private record Candidata(double s, int lado, Coisa coisa, Tipo tipo, int prioridade) {
		}

		/**
		 * As placas da rodovia, no acostamento, à direita de quem vai na direção do perigo: a ATENÇÃO na entrada
		 * das cidades (45%), antes de um trecho destruído (6%) e antes de uma descida forte (25%). No máximo
		 * uma de atenção a cada 150 blocos de cada lado; nunca a menos de 40 de um posto, perto de um poste de
		 * luz, no trecho destruído, na ponte nem perto das pontas (a 20 blocos do círculo da cidade).
		 */
		void rodovia(Trecho t, List<Predio> postos) {
			long ts = t.semente();
			double comprimento = t.comprimento();
			List<Candidata> candidatas = new ArrayList<>();
			for (int ponta = 0; ponta < 2; ponta++) {
				Povoado p = ponta == 0 ? t.a() : t.b();
				if (p.tipo() != Povoados.Tipo.VILA && p.tipo() != Povoados.Tipo.METROPOLE) {
					continue;
				}
				// quem chega na ponta 'a' anda contra o trecho: a direita dele é o lado -
				int lado = ponta == 0 ? -1 : 1;
				double d = p.raio() + 25 + 30 * this.dado(ts, ponta, 830);
				if (this.dado(ts, ponta, 831) < 0.45) {
					candidatas.add(new Candidata(ponta == 0 ? d : comprimento - d, lado, Coisa.PLACA_ATENCAO, Tipo.ATENCAO, 1));
				}
			}
			for (long k = 0; k * Desgaste.CADA_DESTRUIDO < comprimento; k++) {
				double[] d = this.desgaste.destruidoNaCelula(t, k);
				if (d == null) {
					continue;
				}
				if (this.dado(ts, 2 * k, 834) < ANTES_DO_DESTRUIDO) {
					candidatas.add(new Candidata(d[0] - 20 - 20 * this.dado(ts, 2 * k, 835), 1, Coisa.PLACA_ATENCAO, Tipo.ATENCAO, 2));
				}
				if (this.dado(ts, 2 * k + 1, 834) < ANTES_DO_DESTRUIDO) {
					candidatas.add(new Candidata(d[1] + 20 + 20 * this.dado(ts, 2 * k + 1, 835), -1, Coisa.PLACA_ATENCAO, Tipo.ATENCAO, 2));
				}
			}
			for (double s = 100; s < comprimento - 100; s += 64) {
				double h = this.greide.altura(t, s);
				if (this.greide.altura(t, s + 60) - h <= -10 && this.dado(ts, (long) s, 836) < 0.25) {
					candidatas.add(new Candidata(s, 1, Coisa.PLACA_ATENCAO, Tipo.ATENCAO, 3));
				}
				if (this.greide.altura(t, s - 60) - h <= -10 && this.dado(ts, (long) s + 1, 836) < 0.25) {
					candidatas.add(new Candidata(s, -1, Coisa.PLACA_ATENCAO, Tipo.ATENCAO, 3));
				}
			}
			double[] dosPostos = new double[postos.size()];
			for (int i = 0; i < postos.size(); i++) {
				Predio p = postos.get(i);
				dosPostos[i] = Povoados.posicao(t, (p.x0() + p.x1() + 1) / 2.0, (p.z0() + p.z1() + 1) / 2.0).estacao();
			}
			this.naRodovia(t, candidatas, 0, comprimento, dosPostos, true, List.of(t));
		}

		/**
		 * A PARE onde cada rodovia acaba na metrópole (50%): no acostamento, à direita de quem chega, 8 a 16
		 * blocos antes da primeira rua (o fim do pedaço de pé), onde a coluna for mesmo do acostamento (a rua
		 * que a rodovia encontra pode passar por cima dele). Da metrópole, e não da rodovia: só ela tem a planta.
		 */
		private void chegadas(List<Trecho> lista) {
			for (Trecho r : this.rodovias) {
				double[] pe = this.dePe.apply(r);
				boolean chegaEmB = r.b().equals(this.centro);
				if (pe == null || !chegaEmB && !r.a().equals(this.centro)) {
					continue;
				}
				long ts = r.semente();
				int ponta = chegaEmB ? 1 : 0;
				if (this.dado(ts, ponta, 832) >= 0.5) {
					continue;
				}
				double folga = 8 + 4 * this.dado(ts, ponta, 833);
				// a rodovia antes das ruas, como na Estrada (no empate, fica com ela)
				List<Trecho> vizinhas = new ArrayList<>();
				vizinhas.add(r);
				vizinhas.addAll(lista);
				List<Candidata> candidatas = new ArrayList<>();
				for (int mais = 0; mais <= 8; mais += 2) {
					double s = chegaEmB ? pe[1] - folga - mais : pe[0] + folga + mais;
					// a mais perto do fim vai primeiro (a prioridade, negativa, vem antes da das outras placas)
					candidatas.add(new Candidata(s, chegaEmB ? 1 : -1, Coisa.PLACA_PARE, Tipo.PARE, mais - 10));
				}
				this.naRodovia(r, candidatas, pe[0], pe[1], new double[0], false, vizinhas);
			}
		}

		/**
		 * Põe as placas candidatas que cabem na rodovia (na ordem da prioridade), no acostamento: a coluna tem
		 * de ser acostamento dela entre as 'vizinhas' (ela e as ruas em volta, nessa ordem).
		 */
		private void naRodovia(Trecho t, List<Candidata> lista, double de, double ate, double[] dosPostos, boolean longeDasPontas,
				List<Trecho> vizinhas) {
			long ts = t.semente();
			this.ruas.put(ts, t);
			List<Candidata> candidatas = new ArrayList<>(lista);
			candidatas.sort(Comparator.comparingInt(Candidata::prioridade).thenComparingDouble(Candidata::s));
			List<Candidata> aceitas = new ArrayList<>();
			int n = 0;
			for (Candidata c : candidatas) {
				if (!this.cabeNaRodovia(t, c, de, ate, dosPostos, aceitas, longeDasPontas)) {
					continue;
				}
				double[] p = Povoados.pontoNaEstacao(t, c.s());
				double[] dir = Povoados.direcaoNaEstacao(t, c.s());
				// na beira de fora do acostamento, como o poste de luz
				int x = (int) Math.floor(p[0] - dir[1] * c.lado() * (t.via().borda - 0.5));
				int z = (int) Math.floor(p[1] + dir[0] * c.lado() * (t.via().borda - 0.5));
				List<Trecho> soEle = List.of(t);
				Leito l = Leito.em(vizinhas, x, z);
				if (l == null || l.rua() != t || l.faixa() != Leito.Faixa.CALCADA || Math.signum(l.lado()) != c.lado()) {
					continue;
				}
				// na ponte, o acostamento é a mureta: sem placa
				if (this.greide.altura(t, l.estacao()) - this.greide.chaoEm(x, z) - 1 > Estrada.VAO_DA_PONTE) {
					continue;
				}
				aceitas.add(c);
				int facing = rumo(-dir[0] * c.lado(), -dir[1] * c.lado());
				List<Bloco> bl = new ArrayList<>();
				Base b = this.base(l, x, z);
				EstadoDaPlaca estado = this.blocosDaPlaca(bl, soEle, l, b, x, z, c.coisa(), facing, this.dado(ts, n, 837), this.dado(ts, n, 838), true);
				// null: a queda de avião da metrópole a levou (M4A2h-c: a PARE do fim da rodovia); o sorteio das outras fica o de antes
				if (estado != null) {
					this.objetos.add(new Objeto(c.tipo(), estado.name().toLowerCase(Locale.ROOT) + (c.prioridade() == 2 ? ", antes do trecho destruído"
							: c.prioridade() == 3 ? ", antes da descida" : c.tipo() == Tipo.PARE ? ", no fim da rodovia" : ", na entrada da cidade"), x, b.y(),
							z, facing, bl, List.of(ts)));
				}
				n++;
			}
		}

		private boolean cabeNaRodovia(Trecho t, Candidata c, double de, double ate, double[] dosPostos, List<Candidata> aceitas, boolean longeDasPontas) {
			double s = c.s();
			if (s < Math.max(10, de + 5) || s > Math.min(t.comprimento() - 10, ate - 5)) {
				return false;
			}
			double[] p = Povoados.pontoNaEstacao(t, s);
			for (Povoado ponta : new Povoado[] {t.a(), t.b()}) {
				if (longeDasPontas && ponta.distancia(p[0], p[1]) < ponta.raio() + 20) {
					return false;
				}
			}
			for (double d = -5; d <= 5; d += 1) {
				if (this.desgaste.destruido(t, s + d)) {
					return false;
				}
			}
			for (double sp : dosPostos) {
				if (Math.abs(sp - s) < 40) {
					return false;
				}
			}
			for (double[] e : this.evitar) {
				if (s > e[0] && s < e[1]) {
					return false;
				}
			}
			if (this.posteDeLuz(t, s, c.lado(), 4)) {
				return false;
			}
			for (Candidata a : aceitas) {
				if (a.lado() == c.lado() && Math.abs(a.s() - s) < (a.tipo() == Tipo.ATENCAO && c.tipo() == Tipo.ATENCAO ? 150 : a.tipo() == c.tipo() ? 30 : 20)) {
					return false;
				}
			}
			return true;
		}
	}

	// ===================================================================== o hidrante (a decoração parte 3, a frente 1R; o esboço do commit de reserva da onda 1, 18/10/2026)
	/**
	 * Um HIDRANTE de calçada para o mod Carros (o NoPoste da 1C aceita o torto como alvo: o carro encostado em 1 de cada 4): o bloco (x, y, z),
	 * o rumo e o estado (0 inteiro, 1 desbotado, 2 sem as tampas, 3 torto, o batido, 4 arrancado). A 1R pode acrescentar; trocar, só com o
	 * integrador.
	 */
	public record Hidrante(int x, int y, int z, int rumo, int estado) {
	}

	/** Os hidrantes cujo bloco cai no retângulo, de qualquer planta (as ruas das metrópoles e das vilas), na ordem do planejamento. */
	public static List<Hidrante> hidrantesPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Hidrante> l = new ArrayList<>();
		for (Sinalizacao s : rodovias.sinalizacoesPerto(x0, z0, x1, z1, List.of())) {
			for (Hidrante h : s.hidrantes()) {
				if (h.x() >= x0 && h.x() <= x1 && h.z() >= z0 && h.z() <= z1) {
					l.add(h);
				}
			}
		}
		return l;
	}
}
