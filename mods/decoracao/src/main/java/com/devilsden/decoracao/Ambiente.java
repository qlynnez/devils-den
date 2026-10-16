package com.devilsden.decoracao;

import com.devilsden.ruinas.cidade.Predio;

/**
 * Os AMBIENTES da decoração (a 1ª leva, 15/10/2026; proposta do agente para o pedido do dono: "Concentre-se nos interiores das cidades,
 * como nos escritórios, nas vendinhas, nos mercados, etc. e itens típicos de farmácias, hospitais, shoppings, praças"; a 2ª leva, no mesmo
 * dia: o shopping, as caras da loja, a escola, a igreja e a casa): o que cada cômodo era. O tipo do prédio dá o ambiente de BASE (doTipo);
 * o andar, o tamanho do cômodo, o sorteio da cara da loja e a ordem dos cômodos do andar dão o do cômodo (Interiores.ambientes).
 */
public enum Ambiente {
	/** As mesas (a baia ou as mesas agrupadas da sala), as cadeiras giratórias, os arquivos, o bebedouro, o vaso seco, a copiadora. */
	ESCRITORIO,
	/** A vendinha, a loja de conveniência, a lojinha do posto: o balcão com a caixa, as prateleiras, a geladeira, o freezer, os engradados. */
	VENDINHA,
	/** A gôndola em fileiras, os caixas na frente, as geladeiras no fundo, os carrinhos e as cestas largados, a banca do hortifrúti. */
	MERCADO,
	/** O balcão, as prateleiras brancas de remédio nas paredes, a gôndola baixa, a balança, as cadeiras de espera. */
	FARMACIA,
	/** O térreo do hospital: o balcão da recepção perto da porta, as fileiras de cadeiras de espera, a cadeira de rodas largada. */
	RECEPCAO,
	/** Os quartos do hospital: as camas na parede, o soro, o monitor apagado, o biombo, o armário de remédios, o carrinho, o oxigênio. */
	ENFERMARIA,
	/** A praça e o parque, a céu aberto: os bancos na beira dos caminhos, as lixeiras, o parquinho, a mesa de jogos, o bebedouro seco. */
	PRACA,
	// ------------------------------------------------------------------------------------------------ a 2ª leva (15/10/2026)
	/** A cara da loja (e a loja do shopping): as araras de roupa, os manequins sem rosto, o balcão com a caixa, o banquinho. */
	LOJA_DE_ROUPA,
	/** A loja de vitrine do shopping (os eletrônicos, os relógios): os balcões de vidro, as prateleiras, as TVs de tubo apagadas. */
	ELETRONICOS,
	/** A cara da loja: o balcão com as banquetas, a geladeira de bebidas, as mesas de bar e as cadeiras de plástico, a sinuca, os cacos. */
	BAR,
	/** A cara da loja: as mesas com a toalha e as cadeiras de madeira, a cozinha no fundo (o fogão industrial), as cadeiras empilhadas. */
	RESTAURANTE,
	/** A cara da loja (e a loja do shopping): o balcão com as banquetas, a chapa (o fogão industrial), as mesinhas de lanchonete. */
	LANCHONETE,
	/** O corredor do shopping (e o saguão do terminal): os bancos, os vasos secos, a escada rolante parada, o manequim largado. */
	SHOPPING,
	/** A praça de alimentação do shopping: as mesas de lanchonete com as cadeiras de plástico, as lixeiras, o lixo. */
	PRACA_DE_ALIMENTACAO,
	/** A sala de aula: as carteiras em fileiras viradas para o quadro-negro, a mesa do professor, os armários de aço, a estante. */
	ESCOLA,
	/** A nave da igreja: os bancos em fileiras virados para o altar, o ambão, os castiçais apagados, a pia batismal seca. */
	IGREJA,
	/** A sala da casa: o sofá, a poltrona, a TV de tubo, a mesa de centro, o tapete sujo. */
	SALA,
	/** O quarto: a cama (de casal ou de solteiro) com a cabeceira na parede, o criado-mudo, o guarda-roupa. */
	QUARTO,
	/** A cozinha: o fogão, a geladeira e a pia na parede, a mesa de jantar com as cadeiras. */
	COZINHA,
	/** O banheiro: a privada, a pia e o box, secos. */
	BANHEIRO,
	/** A casa de um cômodo só (a quitinete): a cama, o fogão, a geladeira, o sofá e a TV juntos. */
	QUITINETE,
	// ------------------------------------------------------------------------------------------------ o presídio (M4A3, 16/10/2026)
	/** A cela do presídio (o cômodo fechado de até 12 células): a cama de solteiro na parede e a privada. Proposta do agente. */
	CELA,
	/** Sem móvel (o depósito pequeno demais, o prédio sem interior). */
	NENHUM;

	/**
	 * O ambiente de BASE do tipo do prédio. Switch sem default: o tipo novo do enum das Ruínas (o presídio do M4A3, o quartel, a fábrica) não
	 * compila sem a linha dele aqui. A LOJA, o SHOPPING, a CASA e a ESCOLA são resolvidos cômodo a cômodo (Interiores.ambientes).
	 */
	public static Ambiente doTipo(Predio.Tipo tipo) {
		return switch (tipo) {
			case TORRE, TORRE_DE_CONTROLE, ESTACAO -> ESCRITORIO;
			case CONVENIENCIA, POSTO -> VENDINHA;
			// a LOJA ganha a cara pelo sorteio (a vendinha, a roupa, o bar, o restaurante, a lanchonete)
			case LOJA -> VENDINHA;
			case MERCADO -> MERCADO;
			case FARMACIA -> FARMACIA;
			case HOSPITAL -> RECEPCAO;
			case PARQUE, PRACA -> PRACA;
			case SHOPPING, TERMINAL -> SHOPPING;
			case ESCOLA -> ESCOLA;
			case IGREJA -> IGREJA;
			case CASA, SOBRADO, EDIFICIO -> SALA;
			// a delegacia e os bombeiros esperam o M4A3 (o plano, seção 2)
			case DELEGACIA, BOMBEIROS -> NENHUM;
			// o presídio (M4A3): as celas fechadas (Interiores.ambientes: até 12 células); o resto sem móvel
			case PRESIDIO -> CELA;
			// os que não têm interior de morar nem de comprar
			case ESQUELETO, MURO, ESTACIONAMENTO, GALPAO, HANGAR, TANQUES, ARMAZEM, PATIO_DE_CARGA, PORTICO, PLATAFORMA, ROTATORIA -> NENHUM;
		};
	}

	/** O ambiente é da casa (a sala, o quarto, a cozinha, o banheiro, a quitinete)? */
	public boolean daCasa() {
		return this == SALA || this == QUARTO || this == COZINHA || this == BANHEIRO || this == QUITINETE;
	}
}
