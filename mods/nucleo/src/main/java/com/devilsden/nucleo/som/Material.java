package com.devilsden.nucleo.som;

/**
 * O MATERIAL de um bloco, para o som (a Alpha jogável, a R-A1, 19/11/2026; o plano da Alpha, 2.3 e 4.1, a família N). A lista é a tabela
 * PROPOSTA da pesquisa do som (docs/design/estudos/alpha-jogavel/pesquisa-som.md, §7.5; a decisão é do dono), mais o {@link #METAL_AGUDO},
 * o METAL de hoje. O som de cada um (o SoundType, o abrir e o fechar) sai do {@link SonsDosMateriais}.
 * <p>
 * Quem diz o material: na decoração, o MateriaisDaMobilia (a R-A2 cria, com o de hoje: o móvel de madeira é {@link #MADEIRA}, o resto
 * {@link #METAL_AGUDO}; a S0 o gera móvel a móvel); no Carros e nas Ruínas, a S0. Quem lê: o registro da decoração e o BlocoMovel (a R-A2),
 * o abrir e o fechar (a L1, a L2 e a L3), a escuta e os passos da criatura (a V4 e a V6).
 * <p>
 * ⚠ O material novo vai NO FIM (a regra do plano: o tipo novo no fim do enum). A ordem não se grava no mundo, mas as listas andam por ela.
 */
public enum Material {
	/** O aço pesado: o armário de aço, o armário de armas, o fogão industrial, o cofre (a tabela: NETHERITE_BLOCK). */
	ACO_PESADO,
	/** A chapa e a lata: a carroceria, a lixeira de poste, a gôndola, a latinha (a tabela: COPPER). */
	CHAPA,
	/** A grade e a corrente: a grade e a porta de cela (a tabela: CHAIN). */
	GRADE,
	/** O metal miúdo: o castiçal, o suporte de soro, os capacetes no gancho (a tabela: LANTERN). */
	METAL_MIUDO,
	/** A madeira: as mesas, as cadeiras, os armários, os bancos (WOOD; hoje, todo móvel de madeira). */
	MADEIRA,
	/** A madeira leve: os caixotes, os engradados, o compensado (a tabela: BAMBOO_WOOD). */
	MADEIRA_LEVE,
	/** A madeira velha e oca: o banco de igreja, o assoalho (a tabela: NETHER_WOOD). */
	MADEIRA_VELHA,
	/** O tecido e o estofado: o sofá, a poltrona, as camas, o colchão, a cortina, as roupas (a tabela: WOOL). */
	TECIDO,
	/** A cerâmica e a louça: a privada, a pia, o vaso, os cacos de louça (a tabela: DECORATED_POT; o rachado, DECORATED_POT_CRACKED). */
	CERAMICA,
	/** O vidro: o box, o balcão de vidro, as garrafas, o espelho (a tabela: GLASS). */
	VIDRO,
	/** O plástico: a cadeira de plástico, a garrafa PET, o manequim, a carcaça de TV (a tabela: nada no jogo; um som do jogo em outro tom). */
	PLASTICO,
	/** O papel e o papelão: a papelada, o jornal, os livros, a caixa de papelão (a tabela: nada no jogo). */
	PAPEL,
	/** A borracha: os pneus (a tabela: nada no jogo). */
	BORRACHA,
	/** O entulho e o concreto: o entulho solto, o concreto, o tijolo (a tabela: GRAVEL, STONE ou TUFF). */
	ENTULHO,
	/** O saco e a sacola plástica: os sacos de lixo, as sacolas (a tabela: WOOL, por enquanto). */
	SACO,
	/** O METAL de hoje (a pedra tocada no tom 1,5, SoundType.java:29-31): o som de todo móvel que não é de madeira, até a S0. */
	METAL_AGUDO
}
