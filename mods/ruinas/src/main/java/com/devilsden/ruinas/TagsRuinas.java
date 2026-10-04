package com.devilsden.ruinas;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/**
 * As tags de bioma pelas quais as Ruínas conversam com a Terra (data/devilsden_ruinas/tags/worldgen/
 * biome/). Como na Atmosfera, o código não conhece os biomas pelo nome: as listas dizem onde há
 * estrada e de que jeito ela fica. Se a Terra sair do pack, as listas ficam vazias e nada quebra
 * (as entradas são "required": false).
 */
public final class TagsRuinas {
	/** Onde as rodovias são construídas (todos os biomas do Devils Den, menos o vulcânico). */
	public static final TagKey<Biome> TEM_ESTRADAS = tag("tem_estradas");
	/** Asfalto coberto de areia, levemente amarelado (o Deserto Queimado). */
	public static final TagKey<Biome> PISO_ARENOSO = tag("piso_arenoso");
	/** Asfalto empoeirado, cinza apagado, com cascalho (o Ermo de Pedra). */
	public static final TagKey<Biome> PISO_EMPOEIRADO = tag("piso_empoeirado");
	/** Asfalto rachado sobre lama seca (o Leito Seco). */
	public static final TagKey<Biome> PISO_DE_LAMA = tag("piso_de_lama");
	/** Asfalto rachado com terra grossa (a Floresta Morta). */
	public static final TagKey<Biome> PISO_DE_TERRA = tag("piso_de_terra");

	private TagsRuinas() {
	}

	private static TagKey<Biome> tag(String nome) {
		return TagKey.create(Registries.BIOME, DevilsDenRuinas.id(nome));
	}
}
