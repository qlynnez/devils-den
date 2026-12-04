package com.devilsden.ruinas.estatuas;

/**
 * UM PONTO DE ESTÁTUA (as criaturas novas, 04/12/2026; a especificação 08, seção 7.2): a coluna (x, z), a faixa da busca do chão (dos pés em
 * {@code yAte} até os pés em {@code yDe}, de cima para baixo) e o giro da estátua (em graus, o yaw do jogo). As contas puras
 * ({@link PoleirosDasGargulas} e {@link LugaresDosAnjos}) devolvem estes pontos; o {@link EstatuasNoChunk} confere cada um lendo o chunk.
 */
public record PontoDeEstatua(int x, int z, int yDe, int yAte, float giro) {
}
