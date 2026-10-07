package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * Um cruzamento em nível do trilho com uma rodovia (o M4A1a, a passagem de nível): onde o eixo do trilho corta o
 * eixo da rodovia. É a entrada da sinalização da passagem (SinalizacaoDaPassagem): quem acha os cruzamentos e
 * decide que este é de NÍVEL é a malha da ferrovia (a outra parte do M4A1a); aqui só se lê o resultado. Conta pura.
 *
 * Os trechos são comparados pela semente(), nunca pela identidade: o cache dos trechos recria o record depois de
 * despejar (plano do M4A1a, item 3.6).
 *
 * @param rodovia a rodovia cruzada (Via.RODOVIA)
 * @param sRodovia a estação do cruzamento na rodovia (blocos, desde a ponta 'a' dela)
 * @param trilho o eixo do trilho, como um Trecho (a polilinha da linha)
 * @param sTrilho a estação do cruzamento no trilho
 * @param teta o ângulo entre os dois eixos, em graus, de 0 a 90
 */
public record CruzamentoDeNivel(Trecho rodovia, double sRodovia, Trecho trilho, double sTrilho, double teta) {
}
