package com.devilsden.nucleo.som;

/**
 * O MATERIAL de um bloco, para o som (a Alpha jogável, a R-A1, 19/11/2026; o plano da Alpha, 2.3 e 4.1, a família N). A lista é a tabela
 * PROPOSTA da pesquisa do som (docs/design/estudos/alpha-jogavel/pesquisa-som.md, §7.5; a decisão é do dono), mais o {@link #METAL_AGUDO},
 * o METAL de hoje. O som de cada um (o SoundType, o abrir e o fechar) sai do {@link SonsDosMateriais}.
 * <p>
 * Quem diz o material: na decoração, o MateriaisDaMobilia (a R-A2 o criou com a regra de antes; a S0, o pacote 2, 20/11/2026, o gera móvel a
 * móvel e variante a variante pelo lab/materiais_da_decoracao.py); nas Ruínas e no Carros, o {@code .sound(...)} dos auxiliares e o
 * {@link SomDoEstado} (a S0); em todos, as tags {@code devilsden_nucleo:som/<material>}. Quem lê: o registro da decoração e o BlocoMovel (a
 * R-A2), o abrir e o fechar (a L1, a L2 e a L3), a escuta e os passos da criatura (a V4 e a V6), o Sound Physics (a S1, pelas tags).
 * <p>
 * ⚠ O material novo vai NO FIM (a regra do plano: o tipo novo no fim do enum). A ordem não se grava no mundo, mas as listas andam por ela.
 */
public enum Material {
	/** O aço pesado: o armário de armas, o fogão industrial, o cofre, o torno, o trilho e a viga (NETHERITE_BLOCK). */
	ACO_PESADO,
	/** A chapa e a lata: a carroceria, o armário de aço e o arquivo, a geladeira, a gôndola, a latinha, as placas, o poste (COPPER). */
	CHAPA,
	/** A grade e a corrente: a grade e a porta de cela, o carrinho de compras, o alambrado, a concertina (CHAIN). */
	GRADE,
	/** O metal miúdo: o castiçal, o suporte de soro, a cadeira de rodas, o vergalhão, a peça de bicicleta (LANTERN). */
	METAL_MIUDO,
	/** A madeira: as mesas, as cadeiras, os armários, os bancos, as camas, o poste de madeira (WOOD). */
	MADEIRA,
	/** A madeira leve: a banca de caixotes, o cesto de vime, o quadro de cortiça, o pallet, o compensado do tapume (BAMBOO_WOOD). */
	MADEIRA_LEVE,
	/** A madeira velha e oca: o banco de igreja, o altar, o ambão, o confessionário (NETHER_WOOD). */
	MADEIRA_VELHA,
	/** O tecido e o estofado: o sofá, a poltrona, o colchão, a cortina, a mochila, o toldo, a lona, as roupas (WOOL). */
	TECIDO,
	/** A cerâmica e a louça: a privada, a pia, os cacos de louça, a telha, o azulejo, o isolador (DECORATED_POT). */
	CERAMICA,
	/**
	 * O vidro: o box, o balcão de vidro, as garrafas, o espelho, os cacos (o SonsDosMateriais.VIDRO, o nosso: o GLASS do jogo com o passo que
	 * estilhaça, porque o passo do GLASS é o da pedra). A vidraça das Ruínas fica no GLASS do jogo (nela não se pisa).
	 */
	VIDRO,
	/** O plástico: a cadeira de plástico, os engradados, a lixeira de poste, os capacetes, as malas rígidas, o cone, a TV (o nosso). */
	PLASTICO,
	/** O papel e o papelão: a papelada, o jornal, a caixa de papelão, o cartaz colado, as cédulas (o nosso). */
	PAPEL,
	/** A borracha: os pneus, o toco de cabo, a correia da mineradora (a nossa). */
	BORRACHA,
	/** O entulho e o concreto: o entulho, o asfalto, o concreto, o reboco, o lastro (STONE; o "fica" das Ruínas no som de hoje, GRAVEL ou SAND). */
	ENTULHO,
	/** O saco e a sacola plástica: os sacos de lixo, a sacola rasgada, o filme da caixa embalada (o nosso: o passo da lã, o rasgar da bolsa). */
	SACO,
	/** O METAL de antes (a pedra tocada no tom 1,5, SoundType.java:29-31): o de todo móvel que não era de madeira até a S0; hoje, nenhum bloco. */
	METAL_AGUDO
}
