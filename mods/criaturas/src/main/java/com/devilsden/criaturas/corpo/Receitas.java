package com.devilsden.criaturas.corpo;

import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;

import com.devilsden.criaturas.genoma.Genoma;

import net.minecraft.nbt.CompoundTag;

/**
 * DE ONDE SAI A RECEITA da árvore (a V1, pacote 2, 20/11/2026): o genoma e a volta mudada viram a {@link Receita} (as peças e os estados
 * assados). Conta pura, no lado comum.
 * <p>
 * Hoje (o genoma provisório da V0): o corpo do trailer na forma do genoma ({@code forma_a}, {@code forma_b}, {@code forma_c}).
 * <p>
 * O CONTRATO com a V2 (o fenótipo, as famílias de partes): a V2 troca a fonte com {@link #registrar} (uma linha no código dela, por exemplo no
 * {@code static} do {@code Fenotipo} ou do {@code Genomas}, que roda antes do 1º desenho), sem mexer nos arquivos da V1. A função recebe o
 * genoma e a volta (uma CÓPIA: o toco, o broto, a crosta da volta mudada mudam a árvore) e devolve a receita; o desenho guarda uma árvore por
 * semente e volta, então a receita só é pedida quando uma das duas muda.
 */
public final class Receitas {
	/** A peça do corpo do trailer (o {@code corpo_trailer.bbmodel}). */
	public static final String CORPO = "corpo_trailer";

	private static volatile BiFunction<Genoma, CompoundTag, Receita> fonte = Receitas::doTrailer;

	private Receitas() {
	}

	/** A receita da criatura de genoma e volta dados. */
	public static Receita de(Genoma genoma, CompoundTag volta) {
		return fonte.apply(genoma, volta);
	}

	/** Troca a fonte das receitas (a V2). */
	public static void registrar(BiFunction<Genoma, CompoundTag, Receita> nova) {
		fonte = Objects.requireNonNull(nova);
	}

	/** A receita de partida: o corpo do trailer na forma do genoma. */
	public static Receita doTrailer(Genoma genoma, CompoundTag volta) {
		return new Receita(List.of(CORPO), List.of(forma(genoma)));
	}

	/** O nome do estado da forma do genoma no corpo do trailer ({@code forma_a}, {@code forma_b}, {@code forma_c}). */
	public static String forma(Genoma genoma) {
		return "forma_" + genoma.letraDaForma();
	}
}
