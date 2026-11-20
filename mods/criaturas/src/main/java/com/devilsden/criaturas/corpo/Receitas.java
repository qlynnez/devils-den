package com.devilsden.criaturas.corpo;

import java.util.List;

import com.devilsden.criaturas.genoma.Genoma;

import net.minecraft.nbt.CompoundTag;

/**
 * DE ONDE SAI A RECEITA da árvore (a V1, pacote 2, 20/11/2026): o genoma e a volta mudada viram a {@link Receita} (as peças e os estados
 * assados). Conta pura, no lado comum.
 * <p>
 * A receita é a BASE da árvore: o corpo do trailer na forma do genoma ({@code forma_a}, {@code forma_b}, {@code forma_c}; a forma dá os 47
 * caroços e o ombro do 6º braço). O resto do indivíduo (o fenótipo da V2: os ajustes dos ossos, os braços além dos 6 do trailer, as partes
 * das famílias) entra pela EDIÇÃO da montagem, a {@link MontagemDoFenotipo} (o arquivo da V2), no {@link Montagem.Rascunho}.
 */
public final class Receitas {
	/** A peça do corpo do trailer (o {@code corpo_trailer.bbmodel}). */
	public static final String CORPO = "corpo_trailer";

	private Receitas() {
	}

	/** A receita da criatura de genoma e volta dados (hoje, a do trailer: a volta muda a árvore pela edição). */
	public static Receita de(Genoma genoma, CompoundTag volta) {
		return doTrailer(genoma, volta);
	}

	/** O corpo do trailer na forma do genoma. */
	public static Receita doTrailer(Genoma genoma, CompoundTag volta) {
		return new Receita(List.of(CORPO), List.of(forma(genoma)));
	}

	/** O nome do estado da forma do genoma no corpo do trailer ({@code forma_a}, {@code forma_b}, {@code forma_c}). */
	public static String forma(Genoma genoma) {
		return "forma_" + genoma.letraDaForma();
	}
}
