package com.devilsden.carros;

import com.devilsden.ruinas.povoado.Ferrovias.Trilho;

/**
 * UM VEÍCULO DA FERROVIA NO MUNDO (M4A1b, parte 2: o lugar dos trens e do maquinário): a ficha de sempre (Carro) e as peças
 * que se mexem (Mecanismo: os truques, a porta que corre, o garfo, a lança), que o bloco do meio guarda juntas
 * (CarroBlockEntity.guardar(carro, mecanismo)); a CENA de que ele faz parte e o GRUPO dela (a composição ou a máquina, pelo
 * índice no lugar); e, se ele está com as rodas nos trilhos, a VIA, a estação do meio dele nela e o sentido (+1: a frente para
 * as estações maiores). Conta pura (Composicoes): o Carro não muda, e a ficha do bloco também não (a tag "mecanismo" já existe).
 *
 * @param carro o veículo (o meio, o chão, a pose, a pintura, os amassados)
 * @param mecanismo as peças que se mexem (REPOUSO nos que não têm)
 * @param cena o que aconteceu ali (o trem parado, o descarrilado, a sanfona, a máquina...)
 * @param grupo o índice da composição ou da máquina no lugar (os veículos de uma composição têm o mesmo grupo)
 * @param via o trilho em que as rodas dele estão (null: fora do trilho, ou não é de trilho)
 * @param estacao a estação do meio dele na via (NaN fora dela)
 * @param sentido +1 se a frente aponta para as estações maiores da via, -1 se para as menores (0 fora dela)
 * @param emCima se ele fica em cima de outro veículo, de propósito (o contêiner no piso da plataforma): fora do teste dos eixos
 *        separados, e o bloco do meio dele pode ir num pedaço do de baixo
 */
public record NaFerrovia(Carro carro, Mecanismo mecanismo, Cena cena, int grupo, Trilho via, double estacao, int sentido, boolean emCima) {
	/** O veículo no chão ou nos trilhos (não em cima de outro). */
	public NaFerrovia(Carro carro, Mecanismo mecanismo, Cena cena, int grupo, Trilho via, double estacao, int sentido) {
		this(carro, mecanismo, cena, grupo, via, estacao, sentido, false);
	}

	/**
	 * A cena (proposta do agente; o dono, 06/10/2026: trens e maquinário "esparsos, muitas vezes descarrilados e
	 * enferrujados"): o trem PARADO numa via do pátio, os VAGOES_SOLTOS (no pátio, sem locomotiva), o DESCARRILADO na garganta
	 * do pátio (os primeiros vagões com um truque fora do trilho, na agulha), a SANFONA na linha (o comboio quebrado em
	 * zigue-zague fora do trilho), o trem parado NA_LINHA (nos trilhos) e as máquinas (a EMPILHADEIRA na doca, a REACH_STACKER
	 * junto das pilhas de contêineres, o AUTO_DE_LINHA numa via do pátio ou na linha perto dele).
	 */
	public enum Cena {
		PARADO, VAGOES_SOLTOS, DESCARRILADO, SANFONA, NA_LINHA, EMPILHADEIRA, REACH_STACKER, AUTO_DE_LINHA;

		/** É de um trem (uma composição), e não de uma máquina? */
		public boolean trem() {
			return this.ordinal() <= NA_LINHA.ordinal();
		}

		/** O trem descarrilou (a garganta e a sanfona)? */
		public boolean descarrilado() {
			return this == DESCARRILADO || this == SANFONA;
		}
	}

	/** As rodas estão nos trilhos (o chão dele é o topo do trilho debaixo dos truques)? */
	public boolean noTrilho() {
		return this.via != null;
	}
}
