package com.devilsden.ruinas.cidade;

/**
 * Uma peça do prédio desenhado (Volume): o que vai em cada bloco, sem dizer ainda de que bloco do
 * jogo (a Construcao escolhe pelo estilo e pelo bioma). As que têm direção ou eixo giram junto com
 * o prédio (girada): _N, _S, _L e _O são norte, sul, leste e oeste; _X, _Y e _Z, o eixo.
 *
 * As LAJE_VIGA são lajes com uma viga de aço dentro: inteiras, parecem laje; quando o concreto cai
 * (o estrago), sobra a viga (pedido do dono, 06/10/2026: "como se fossem partes de concreto que
 * caíram, deixando apenas as vigas de sustentação").
 *
 * As peças dos estabelecimentos (M3c2) não têm uma peça por direção: a direção fica no RUMO da célula
 * (Volume.rumo: 0 norte, 1 leste, 2 sul, 3 oeste), que gira junto com o prédio. Nos letreiros, no
 * toldo, na bomba e na bandeira, o rumo é para onde a peça olha; nos painéis (portão, alambrado, vidro
 * fumê), nas faixas (da quadra, da vaga) e no cano, é para onde eles correm.
 */
public enum Peca {
	/** Fora do prédio: a Construcao não mexe. */
	NADA,
	/** Vazio de propósito (dentro do prédio, a porta, a janela sem vidro). */
	AR,
	/** O chão do quintal, nivelado: o chão do bioma. */
	CHAO,
	PISO, LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, TELHADO,
	PAREDE, PAREDE_GASTA, BASE, PILAR, FAIXA, CALCADA,
	VIDRO_X, VIDRO_Z, VIDRO_QUEBRADO_X, VIDRO_QUEBRADO_Z, GRADE_X, GRADE_Z,
	VIGA_X, VIGA_Y, VIGA_Z, VERGALHAO,
	ESCADA_N, ESCADA_L, ESCADA_S, ESCADA_O,
	TELHA, TELHA_N, TELHA_L, TELHA_S, TELHA_O, TELHA_LAJE,
	ENTULHO, ENTULHO_LAJE, CHAPA, AR_CONDICIONADO, CHAMINE, POSTE, LUMINARIA, TRONCO,
	// ------------------------------------------------------------- os estabelecimentos (M3c2)
	/** O painel de fachada colorido: a faixa e o revestimento das lojas, a bandeira do posto. */
	PAINEL_VERMELHO, PAINEL_AZUL, PAINEL_VERDE, PAINEL_AMARELO, PAINEL_BRANCO,
	/** O letreiro com o desenho de cada estabelecimento, nas duas faces (rumo: para onde olha). */
	LETREIRO_HOSPITAL, LETREIRO_FARMACIA, LETREIRO_POSTO, LETREIRO_MERCADO, LETREIRO_DELEGACIA, LETREIRO_ESCOLA, LETREIRO_BOMBEIROS,
	LETREIRO_LOJA,
	/** O toldo listrado, rasgado (rumo: para onde ele desce, longe da parede). */
	TOLDO_VERMELHO, TOLDO_VERDE, TOLDO_AZUL,
	/** A bomba de combustível, de dois blocos (rumo: para onde o mostrador olha). */
	BOMBA_BAIXO, BOMBA_CIMA,
	/** A bandeira rasgada, presa no mastro (rumo: do mastro para a bandeira). */
	BANDEIRA,
	/** A porta de aço de enrolar, o alambrado e o vidro fumê (rumo: para onde correm). */
	PORTAO, ALAMBRADO, VIDRO_FUME,
	/** O piso da quadra e a faixa dela; o asfalto do estacionamento e a faixa da vaga (rumo: para onde a faixa corre). */
	QUADRA, QUADRA_FAIXA, ASFALTO, VAGA,
	/** O cano, um poste deitado: a trave do gol, o braço da cruz e o do poste (rumo: para onde corre). */
	CANO,
	/** O concreto, em qualquer estilo: as ilhas do posto, os pátios. */
	CONCRETO,
	/** Os pneus empilhados e o tambor de óleo, largados em volta. */
	PNEUS, TAMBOR,
	// ---------------------------------------------------------------------------- o loot (M3d)
	/**
	 * Os guardados com o loot: o baú (rumo: para onde a tampa abre, longe da parede), o barril em pé e
	 * o barril caído (rumo: para onde a tampa olha). A Construcao liga a tabela de loot do tipo do prédio.
	 */
	BAU, BARRIL, BARRIL_DEITADO,
	// ------------------------------------------------------------------------------- o aeroporto (M4A1d)
	/** O concreto queimado, preto de fuligem: as partes do terminal e da torre que pegaram fogo (o resto ficou de pé). */
	QUEIMADO,
	// --------------------------------------------------------------------- a ferrovia (M4A1b)
	/**
	 * A laje de concreto (o deque do cais: o topo a 1,5 do piso, a altura do piso do vagão), a corrente do pórtico (a do jogo),
	 * o letreiro da estação (a locomotiva, sem palavra; rumo: para onde olha) e o relógio parado (rumo: para onde olha).
	 */
	LAJE_DE_CONCRETO, CORRENTE, LETREIRO_ESTACAO, RELOGIO,
	// ------------------------------------------------------------------ as juntas do poste (07/10/2026)
	/**
	 * O alto do poste partido dos lotes (o estacionamento, o parque, a praça, a plataforma): o cano rasgado, com as lascas
	 * (a peça TOCO do PecaDoPoste), como o toco dos postes de luz das ruas e dos semáforos; rumo: para onde as lascas dobram
	 * (o lado do braço que se foi). Sem ele, o poste quebrado acabava cortado reto e parecia um pilarete.
	 */
	TOCO_DO_POSTE,
	// ----------------------------------------------------------------- a logística (o ajuste do M4A1, 07/10/2026)
	/**
	 * O PALLET de madeira (rumo: para onde ele aponta): o vazio (inteiro ou quebrado), a pilha de pallets vazios (de 2 a 6), o
	 * carregado (as caixas, os sacos, o fardo ou as caixas caídas) e o de cima do cais (no lugar da laje de concreto: o bloco
	 * desenha a laje e o pallet em cima dela, de qualquer forma). A forma de cada um sai da posição (Logistica.forma).
	 */
	PALLET_VAZIO, PALLET_PILHA, PALLET_CARGA, PALLET_NA_LAJE,
	// --------------------------------------------------------------- o centro da rotatória (07/10/2026)
	/**
	 * A pedra dos monumentos (Monumentos): os tijolos de pedra, os rachados, a pedra lisa, a laje e o muro (o poste fino de
	 * pedra: as pernas do cavalo, o braço da estátua, a ponta do obelisco).
	 */
	PEDRA, PEDRA_RACHADA, PEDRA_LISA, PEDRA_LAJE, PEDRA_MURO,
	// ------------------------------------------------------------ o presídio (M4A3, 15/10/2026)
	/** O arame em rolo por cima da muralha e do alambrado (o rumo dá o eixo, como o ALAMBRADO) e o holofote apagado da guarita (o rumo é a frente). */
	CONCERTINA, HOLOFOTE,
	// --------------------------------------------- o comércio: o banco, a oficina e a feira (a ressalva 5 do dono, 16/10/2026)
	/**
	 * O BANCO: o CAIXA ELETRÔNICO arrombado na fachada (dois blocos de alto: a metade sai pela vizinhança; rumo: para onde a tela olha),
	 * a PORTA DO COFRE redonda, aberta (2 × 2 blocos: a parte sai pela vizinhança; rumo: para onde a face de fora olha) e as GAVETAS DO
	 * COFRE abertas e vazias, forrando as paredes de dentro (rumo: para onde as portinhas olham).
	 */
	CAIXA_ELETRONICO, PORTA_DO_COFRE, GAVETAS_DO_COFRE,
	/**
	 * A OFICINA: o FOSSO (no y 0: a Construcao cava o piso e o bloco de baixo; o fundo é de concreto) e o degrau da ponta dele (cava só o
	 * piso), a COLUNA DO ELEVADOR de carro (de 1 a 3 de alto; o rumo: para onde os braços apontam) e o PORTÃO de enrolar AMASSADO (o rumo:
	 * para onde corre, como o PORTAO).
	 */
	FOSSO, FOSSO_DEGRAU, ELEVADOR, PORTAO_AMASSADO,
	/**
	 * A FEIRA: a BANCA de caixotes (a mesa com as frutas podres, as secas, vazia ou com a balança: a forma pela posição), a banca TOMBADA e
	 * os CAIXOTES no chão (rumo: a frente); e a LONA desbotada da barraca em cinco cores (no alto, o teto; no chão, a caída; debaixo de outra
	 * lona, a aba pendurada para o rumo).
	 */
	BANCA, BANCA_TOMBADA, CAIXOTES, LONA_AZUL, LONA_LARANJA, LONA_VERDE, LONA_AMARELA, LONA_VERMELHA,
	// ---------------------------------------------------------- a decoração parte 3 (a frente 1R, 18/10/2026)
	/**
	 * A ESTEIRA DE RESTITUIÇÃO, o carrossel de placas do saguão (no lugar do anel de CHAPA de antes; rumo: para onde a esteira corre, no
	 * sentido do relógio visto de cima). A reta ou a curva sai da vizinhança no desenho; o estado (a placa levantada, o vão, a mala), da
	 * posição (PrediosDoAeroporto.esteira).
	 */
	ESTEIRA_DE_RESTITUICAO,
	// ---------------------------------------------------------- a decoração parte 3, a onda 2, a frente 2R (30/10/2026)
	/**
	 * O POSTE DE DESCIDA dos bombeiros (QuartelEDelegacia; o rumo é a frente do bloco): o cano de latão, o tapete com o pé do cano, só o tapete,
	 * o guarda-corpo do furo com o cano, o furo aberto (só o guarda-corpo), o guarda-corpo torto, o alto do cano com a flange e o cano deitado
	 * no chão (na ordem da forma do bloco poste_de_descida); as TÁBUAS mortas que tapam o furo; e a SIRENE no alto da torre de treino (as 4
	 * cornetas, as 3, o cogumelo).
	 */
	DESCIDA_CANO, DESCIDA_TAPETE, DESCIDA_SO_TAPETE, DESCIDA_GUARDA_CORPO, DESCIDA_FURO_ABERTO, DESCIDA_GUARDA_CORPO_TORTO, DESCIDA_TOPO,
	DESCIDA_DEITADO, TABUAS_NO_FURO, SIRENE_QUATRO, SIRENE_TRES, SIRENE_COGUMELO,
	// ---------------------------------------------------------- a decoração parte 3, a onda 3, a frente 3R (31/10/2026)
	/**
	 * O ANDAIME da fachada do esqueleto (Andaimes; o rumo é a frente do andaime, para a rua; o tubo de pé e a prancha saem da posição na
	 * Construcao): o quadro sem a tela, com a tela inteira, com as tiras penduradas e furada; no chão, os tubos, as pranchas e a tela embolada.
	 */
	ANDAIME, ANDAIME_TELA, ANDAIME_TIRAS, ANDAIME_FURADA, ANDAIME_TUBOS_NO_CHAO, ANDAIME_PRANCHAS_NO_CHAO, ANDAIME_TELA_EMBOLADA,
	/** O TAPUME de obra na frente do muro (Andaimes; o rumo é a face de fora): o de baixo e o de cima. */
	TAPUME, TAPUME_CIMA,
	/**
	 * O CORETO da praça e do parque (Coretos): a coluna de ferro pintada, o capitel (o alto da coluna), o toco da coluna quebrada e o piso
	 * de ladrilho ou de pedra portuguesa da plataforma.
	 */
	CORETO_COLUNA, CORETO_CAPITEL, CORETO_TOCO, CORETO_PISO,
	/** A BORRACHARIA de beira de estrada (Borracharias): o pneu-placa no alto do poste de madeira, o poste dele e o pneu-placa caído no chão. */
	PNEU_PLACA, POSTE_DA_PLACA, PNEU_PLACA_CAIDO, POSTE_DA_PLACA_DEITADO,
	// ---------------------------------------------------------- a decoração parte 3, a onda 4, a frente 4R (06/11/2026)
	/**
	 * As peças da 4R no desenho dos prédios (Obras4R), todas DEPOIS do estrago: o bloco de cada uma é o da BlocosDa4R, e a forma, a parte, o
	 * estado e a cor saem da marca da célula (a Volume.MARCA_4R, o código do Obras4R); o rumo é a frente do bloco. A teresa, a escada
	 * prolongável, as mangueiras e a corda da torre, a porta giratória e o porta-objetos, a gaiola de botijões, a tabela de basquete, a
	 * parede da cabine da polícia e o giroflex, a rampa da pista de skate, o letreiro do posto de saúde; a biruta e a luz de borda do heliponto
	 * (os blocos do aeroporto); a pipa presa na árvore da praça e o frade de concreto da beira dela (10/11/2026).
	 */
	TERESA, ESCADA_PROLONGAVEL, MANGUEIRA_DA_TORRE, CORDA_DE_RAPEL, PORTA_GIRATORIA, PORTA_OBJETOS, GAIOLA_DE_BOTIJOES, TABELA_DE_BASQUETE,
	PAREDE_DA_CABINE, GIROFLEX, RAMPA_DE_SKATE, LETREIRO_DO_POSTO, BIRUTA_DO_HELIPONTO, LUZ_DO_HELIPONTO, PIPA_NA_ARVORE, FRADE;

	/** É uma das lonas da feira? */
	public boolean lona() {
		return this == LONA_AZUL || this == LONA_LARANJA || this == LONA_VERDE || this == LONA_AMARELA || this == LONA_VERMELHA;
	}

	public boolean solida() {
		return this != NADA && this != AR;
	}

	/** É escada (por onde se sobe)? */
	public boolean escada() {
		return this == ESCADA_N || this == ESCADA_L || this == ESCADA_S || this == ESCADA_O;
	}

	/** A peça depois de girar o prédio: a frente desenhada (norte) vira a 'frente' de verdade. */
	public Peca girada(Predio.Frente frente) {
		int voltas = switch (frente) {
			case NORTE -> 0;
			case LESTE -> 1;
			case SUL -> 2;
			case OESTE -> 3;
		};
		if (voltas == 0) {
			return this;
		}
		boolean trocaEixo = voltas % 2 == 1;
		return switch (this) {
			case ESCADA_N, ESCADA_L, ESCADA_S, ESCADA_O -> direcao(new Peca[] {ESCADA_N, ESCADA_L, ESCADA_S, ESCADA_O}, voltas);
			case TELHA_N, TELHA_L, TELHA_S, TELHA_O -> direcao(new Peca[] {TELHA_N, TELHA_L, TELHA_S, TELHA_O}, voltas);
			case VIDRO_X -> trocaEixo ? VIDRO_Z : this;
			case VIDRO_Z -> trocaEixo ? VIDRO_X : this;
			case VIDRO_QUEBRADO_X -> trocaEixo ? VIDRO_QUEBRADO_Z : this;
			case VIDRO_QUEBRADO_Z -> trocaEixo ? VIDRO_QUEBRADO_X : this;
			case GRADE_X -> trocaEixo ? GRADE_Z : this;
			case GRADE_Z -> trocaEixo ? GRADE_X : this;
			case VIGA_X -> trocaEixo ? VIGA_Z : this;
			case VIGA_Z -> trocaEixo ? VIGA_X : this;
			case LAJE_VIGA_X -> trocaEixo ? LAJE_VIGA_Z : this;
			case LAJE_VIGA_Z -> trocaEixo ? LAJE_VIGA_X : this;
			default -> this;
		};
	}

	/** Gira uma das quatro direções (na ordem norte, leste, sul, oeste) 'voltas' quartos de volta no sentido do relógio. */
	private Peca direcao(Peca[] ordem, int voltas) {
		for (int i = 0; i < 4; i++) {
			if (ordem[i] == this) {
				return ordem[(i + voltas) % 4];
			}
		}
		return this;
	}
}
