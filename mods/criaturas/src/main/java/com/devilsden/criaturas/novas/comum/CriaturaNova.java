package com.devilsden.criaturas.novas.comum;

import net.minecraft.core.BlockPos;

import org.jetbrains.annotations.Nullable;

/**
 * O QUE AS 3 CRIATURAS NOVAS DIZEM AOS COMANDOS DE TESTE (04/12/2026; a especificação 08, seção 8.1: o {@code /dd novas estado}, o
 * {@code /dd novas acordar|petrificar}). Cada frente preenche na própria entidade.
 */
public interface CriaturaNova {
	/** O nome do estado ({@code PEDRA}, {@code ACORDADA}, {@code DORMENTE}, {@code CIRCULO}...). */
	String estadoDoComando();

	/** A casa: a âncora do dragão, o poleiro da gárgula, a origem do anjo (ou null). */
	@Nullable
	BlockPos casa();

	/** O anjo está congelado pelo olhar (os outros: falso). */
	default boolean congelado() {
		return false;
	}

	/** Só para as fotos ({@code /dd novas acordar|petrificar}): força a estátua acordada ou de pedra. O dragão ignora. */
	default void forcarAcordada(boolean acordada) {
	}
}
