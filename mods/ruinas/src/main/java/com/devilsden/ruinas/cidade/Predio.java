package com.devilsden.ruinas.cidade;

/**
 * Um prédio da vila ou de uma ruína, só a "ficha": onde fica (o retângulo [x0, x1] × [z0, z1],
 * alinhado à grade do mundo), quantos andares tem, de que é feito, para que lado fica a fachada e
 * quanto sobrou dele (o estado, de 0 a 1). Quem constrói é a Construcao, coluna por coluna.
 *
 * O PISO é o y do bloco do chão do térreo: na vila, um acima do asfalto da rua da frente (o degrau
 * da porta); na ruína solta, a altura do terreno.
 */
public record Predio(Tipo tipo, int x0, int z0, int x1, int z1, int andares, int piso, Estilo estilo, Frente frente, double estado,
		long semente) {
	/** Cada andar tem 4 blocos: a laje e 3 de pé-direito. */
	public static final int ALTURA_DO_ANDAR = 4;

	public enum Tipo {
		/** 1 ou 2 andares, paredes e janelas. */
		CASA,
		/** 2 a 4 andares, com pilares de concreto nas paredes. */
		SOBRADO,
		/** Só a estrutura de concreto: pilares e lajes, sem paredes. */
		ESQUELETO,
		/** O que sobrou de uma casa derrubada: o muro baixo e o entulho. */
		MURO,
		/** A praça do centro da vila, onde as rodovias chegam: só o chão de calçada. */
		PRACA,
		/** A torre da metrópole (M3c3): 8 a 24 andares de escritório, pele de vidro, o núcleo com a escada e o elevador. */
		TORRE,
		/** O prédio de apartamentos da metrópole (M3c3): 4 a 14 andares, sacadas, às vezes pilotis ou lojas no térreo. */
		EDIFICIO,
		/** O estacionamento descoberto (M3c3): o asfalto com as vagas, a cerca, a guarita e os postes. */
		ESTACIONAMENTO,
		/** O parque seco (M3c3): os caminhos, as árvores mortas, os bancos e a fonte sem água. */
		PARQUE,
		/** Os estabelecimentos pequenos (M3c2), num lote de casa: a loja de rua, a farmácia, a loja de conveniência. */
		LOJA, FARMACIA, CONVENIENCIA,
		/**
		 * Os estabelecimentos grandes (M3c2): num quarteirão inteiro da vila, à beira da rodovia (o
		 * posto) ou soltos no meio do nada (Estabelecimentos).
		 */
		POSTO, MERCADO, HOSPITAL, DELEGACIA, ESCOLA, SHOPPING, IGREJA, BOMBEIROS, GALPAO,
		/**
		 * Os prédios do aeroporto (M4A1d, PrediosDoAeroporto): o TERMINAL (o saguão, a fachada de vidro do pátio, as pontes
		 * de embarque), o HANGAR (a estrutura de aço, a chapa, o teto em arco ou plano, o portão), a TORRE de controle (a base,
		 * o fuste com a escada, a cabine de vidro) e os TANQUES de combustível. No fim do enum: contam como estabelecimento.
		 */
		TERMINAL, HANGAR, TORRE_DE_CONTROLE, TANQUES,
		/**
		 * A ferrovia (M4A1b, PrediosDaFerrovia): o ARMAZEM do terminal de carga (o galpão com o cais no trilho), o PATIO_DE_CARGA
		 * (o asfalto, a sucata, às vezes as pilhas de contêineres), o PORTICO (o pátio de contêineres com o pórtico de vigas; conta
		 * como um maquinário), a ESTACAO de passageiros e a PLATAFORMA dela. ⚑ Sempre no fim do enum.
		 */
		ARMAZEM, PATIO_DE_CARGA, PORTICO, ESTACAO, PLATAFORMA,
		/**
		 * O centro da rotatória da metrópole (07/10/2026, Rotatoria e Monumentos): a plataforma no meio da ilha com a fonte seca
		 * ou o monumento. Os 'andares' guardam o tipo do centro (Rotatoria.Centro). Não é estabelecimento. ⚑ No fim do enum.
		 */
		ROTATORIA,
		/**
		 * O PRESÍDIO da metrópole (M4A3, 15/10/2026; PrediosDoPresidio): murado, com as guaritas, a portaria, a administração, os pavilhões
		 * das celas, o pátio do banho de sol e o pátio dos veículos. Desde 16/10/2026, fora da cidade (presidio.Presidios): o lote é o sítio
		 * inteiro, com a cerca de fora, a faixa de segurança e a esplanada. Conta como estabelecimento. ⚑ No fim do enum.
		 */
		PRESIDIO,
		/**
		 * O COMÉRCIO das cidades (a ressalva 5 do dono, 16/10/2026; PrediosDoComercio, ComercioDaCidade): o BANCO (a agência, num lote de
		 * casa da metrópole e das vilas médias: a fachada sóbria, a porta de vidro quebrada, os caixas eletrônicos arrombados, o balcão dos
		 * caixas com o vidro, o cofre com a porta redonda aberta), a OFICINA mecânica (o galpão de rua com os portões de enrolar, o fosso, o
		 * elevador de carro) e a FEIRA (a feirinha a céu aberto num quarteirão das vilas: as barracas de lona e as bancas de caixotes).
		 * Contam como estabelecimento. ⚑ No fim do enum.
		 */
		BANCO, OFICINA, FEIRA,
		/**
		 * A BORRACHARIA de beira de estrada (a decoração parte 3, a onda 3, a frente 3R, 31/10/2026; Borracharias): o barraco de tábua, de
		 * chapa ou de tijolo à vista com a frente aberta, o pátio de terra com as pilhas de pneus e o pneu-placa branco no poste da beira da
		 * pista. Conta como estabelecimento; a decoração a mobília como a OFICINA do posto. ⚑ No fim do enum.
		 */
		BORRACHARIA,
		/**
		 * O POSTO DE SAÚDE (a decoração parte 3, a onda 4, a frente 4R, 06/11/2026; PostosDeSaude): a unidade básica de 1 andar, de reboco
		 * branco com a faixa azul ou verde, o letreiro com a casinha da cruz e o "UBS", a espera e as salas (os consultórios, a vacina, o
		 * curativo, a odontologia, a farmácia básica). Nos lotes vazios das vilas sem hospital e da metrópole. Conta como estabelecimento; a
		 * decoração (a ESPERA_DO_POSTO e as salas) o mobília pela cara de cada sala. ⚑ No fim do enum.
		 */
		POSTO_DE_SAUDE;

		/** É um estabelecimento (M3c2), e não uma casa? */
		public boolean estabelecimento() {
			return this.ordinal() >= LOJA.ordinal() && this != ROTATORIA;
		}
	}

	/** De que o prédio é feito (Paleta): estilo misto, sem país (pedido do dono, 04/10/2026). */
	public enum Estilo { REBOCO, TIJOLO, CONCRETO, MADEIRA }

	/** O lado da fachada, virado para a rua: é onde fica a porta. */
	public enum Frente { NORTE, SUL, LESTE, OESTE }

	public boolean contem(int x, int z) {
		return x >= this.x0 && x <= this.x1 && z >= this.z0 && z <= this.z1;
	}

	/** A altura total, do piso ao telhado. */
	public int altura() {
		return this.andares * ALTURA_DO_ANDAR;
	}

	/** O lote no eixo x. */
	public int largura() {
		return this.x1 - this.x0 + 1;
	}

	/** O lote no eixo z. */
	public int profundidade() {
		return this.z1 - this.z0 + 1;
	}

	/** O retângulo do prédio, alargado de 'folga', encosta no retângulo [ax0, ax1] × [az0, az1]? */
	public boolean encosta(int ax0, int az0, int ax1, int az1, int folga) {
		return this.x1 + folga >= ax0 && this.x0 - folga <= ax1 && this.z1 + folga >= az0 && this.z0 - folga <= az1;
	}
}
