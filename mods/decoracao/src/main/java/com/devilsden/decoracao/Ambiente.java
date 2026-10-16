package com.devilsden.decoracao;

import com.devilsden.ruinas.cidade.Predio;

/**
 * Os AMBIENTES da decoração (a 1ª leva, 15/10/2026; proposta do agente para o pedido do dono: "Concentre-se nos interiores das cidades,
 * como nos escritórios, nas vendinhas, nos mercados, etc. e itens típicos de farmácias, hospitais, shoppings, praças"): o que cada cômodo
 * era. O tipo do prédio dá o ambiente de base (doTipo); o andar e o tamanho do cômodo, o do cômodo (doComodo).
 */
public enum Ambiente {
	/** As mesas (a baia ou a sala), as cadeiras giratórias, os arquivos, o bebedouro, o vaso seco, a copiadora, o quadro, a papelada. */
	ESCRITORIO,
	/** A vendinha, a loja de conveniência, a lojinha do posto: o balcão com a caixa, as prateleiras, a geladeira, o freezer, os engradados. */
	VENDINHA,
	/** A gôndola em fileiras, os caixas na frente, as geladeiras no fundo, os carrinhos e as cestas largados, a banca do hortifrúti. */
	MERCADO,
	/** O balcão, as prateleiras brancas de remédio nas paredes, a gôndola baixa, a balança, as cadeiras de espera. */
	FARMACIA,
	/** O térreo do hospital: o balcão da recepção, as fileiras de cadeiras de espera, a cadeira de rodas largada. */
	RECEPCAO,
	/** Os quartos do hospital: as camas na parede, o soro, o monitor apagado, o biombo, o armário de remédios, o carrinho, o oxigênio. */
	ENFERMARIA,
	/** A praça e o parque, a céu aberto: os bancos na beira dos caminhos, as lixeiras, o parquinho, a mesa de jogos, o bebedouro seco. */
	PRACA,
	/** Sem móvel nesta leva (a casa, a escola, a igreja, o shopping... ficam para a 2ª leva). */
	NENHUM;

	/**
	 * O ambiente de base do tipo do prédio. Switch sem default: o tipo novo do enum das Ruínas (o presídio do M4A3, o quartel, a fábrica) não
	 * compila sem a linha dele aqui.
	 */
	public static Ambiente doTipo(Predio.Tipo tipo) {
		return switch (tipo) {
			case TORRE, TORRE_DE_CONTROLE, ESTACAO -> ESCRITORIO;
			case LOJA, CONVENIENCIA, POSTO -> VENDINHA;
			case MERCADO -> MERCADO;
			case FARMACIA -> FARMACIA;
			case HOSPITAL -> RECEPCAO;
			case PARQUE, PRACA -> PRACA;
			// a 2ª leva (o plano, seção 6): a casa, o sobrado e o edifício (o quarto e a cozinha), a escola, a igreja, o shopping, o terminal
			case CASA, SOBRADO, EDIFICIO, ESCOLA, IGREJA, SHOPPING, TERMINAL, DELEGACIA, BOMBEIROS -> NENHUM;
			// os que não têm interior de morar nem de comprar
			case ESQUELETO, MURO, ESTACIONAMENTO, GALPAO, HANGAR, TANQUES, ARMAZEM, PATIO_DE_CARGA, PORTICO, PLATAFORMA, ROTATORIA -> NENHUM;
		};
	}

	/**
	 * O ambiente do cômodo: no hospital, o térreo grande é a recepção e o resto (os andares de cima, as salas pequenas do térreo) são os
	 * quartos; nos outros, o de base.
	 */
	public static Ambiente doComodo(Ambiente base, int andar, int celulas) {
		if (base == RECEPCAO) {
			return andar == 0 && celulas > 30 ? RECEPCAO : ENFERMARIA;
		}
		return base;
	}
}
