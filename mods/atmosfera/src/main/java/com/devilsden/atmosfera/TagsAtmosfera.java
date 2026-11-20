package com.devilsden.atmosfera;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/**
 * As tags de bioma pelas quais a Atmosfera conversa com a Terra (data/devilsden_atmosfera/tags/
 * worldgen/biome/). A Atmosfera não conhece os biomas pelo nome no código: quem diz onde há chuva
 * ácida, tempestade de areia ou neblina são estas listas. Se a Terra sair do pack, as listas ficam
 * vazias e nada quebra (as entradas são "required": false).
 */
public final class TagsAtmosfera {
	/** Onde chove, e a chuva é ácida (pedido do dono: só a Floresta Morta e o Leito Seco). */
	public static final TagKey<Biome> CHUVA_ACIDA = tag("chuva_acida");
	/** Onde há tempestade de areia (só o Deserto Queimado). */
	public static final TagKey<Biome> TEMPESTADE_DE_AREIA = tag("tempestade_de_areia");
	/** Onde há tempestade de poeira (só o Ermo de Pedra). */
	public static final TagKey<Biome> TEMPESTADE_DE_POEIRA = tag("tempestade_de_poeira");
	/** Onde acontece a grande erupção (as Terras Vulcânicas). */
	public static final TagKey<Biome> GRANDE_ERUPCAO = tag("grande_erupcao");
	/** Onde a neblina densa aparece de manhã (todos os biomas do Devils Den). */
	public static final TagKey<Biome> NEBLINA_DA_MANHA = tag("neblina_da_manha");
	/** Onde se ouve o vento. */
	public static final TagKey<Biome> VENTO = tag("vento");
	/** Onde há cinzas no ar (o vulcânico já tem as dele, mais fortes). */
	public static final TagKey<Biome> CINZAS_NO_AR = tag("cinzas_no_ar");
	/** Onde o escuro tem o humor das ruínas no lugar do ambient.cave do jogo (os cinco biomas; a S2 da Alpha, 20/11/2026). */
	public static final TagKey<Biome> HUMOR_DAS_RUINAS = tag("humor_das_ruinas");

	private TagsAtmosfera() {
	}

	private static TagKey<Biome> tag(String nome) {
		return TagKey.create(Registries.BIOME, DevilsDenAtmosfera.id(nome));
	}
}
