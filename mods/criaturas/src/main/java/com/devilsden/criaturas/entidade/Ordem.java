package com.devilsden.criaturas.entidade;

/**
 * As ORDENS do diretor à criatura (a API do diretor, o contrato da V0 com a V4 e a V5: {@code CriaturaDoVirus.ordenar(Ordem)}). Ordem nova
 * vai no fim.
 */
public enum Ordem {
	/** rondar fora da vista (a ESPREITA) */
	RONDAR,
	/** caçar o alvo (a CACA) */
	CACAR,
	/** procurar o alvo perdido (a PROCURA) */
	PROCURAR,
	/** sair do mundo NA HORA, sem animação (o relógio fora da faixa, a regra desligada) */
	RECOLHER,
	/** se enterrar com a animação e sair do mundo no fim (o fim da noite, o Pacífico) */
	ENTERRAR
}
