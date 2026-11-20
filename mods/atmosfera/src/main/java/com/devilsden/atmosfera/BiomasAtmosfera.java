package com.devilsden.atmosfera;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.biome.AmbientParticleSettings;

/**
 * O que a Atmosfera muda nos biomas da Terra, sem mexer nos arquivos dela (Fabric Biome
 * Modification), escolhendo os biomas pelas tags (TagsAtmosfera):
 * - liga a chuva onde há chuva ácida (a Terra gera todos os biomas sem chuva);
 * - põe cinzas leves no ar (o vulcânico mantém as dele, mais densas).
 * O vento de fundo NÃO é mais o laço do bioma (o {@code setAmbientSound(VENTO)}, que repetia o mesmo arquivo de 12 s ~300 vezes por
 * hora, no volume cheio também dentro de casa): desde a S2 da Alpha jogável (o pacote 2, 20/11/2026) ele é o motor do vento do
 * cliente ({@code com.devilsden.atmosfera.client.vento.MotorDoVento}), nos mesmos biomas da tag {@code vento}.
 * Sem a Atmosfera no pack, os biomas ficam como a Terra os fez: secos, silenciosos, sem cinzas.
 */
public final class BiomasAtmosfera {
	/** Cinzas leves: bem menos que as do vulcão (0,05). */
	static final float CINZAS = 0.006F;

	private BiomasAtmosfera() {
	}

	public static void iniciar() {
		BiomeModifications.create(DevilsDenAtmosfera.id("chuva_acida")).add(ModificationPhase.POST_PROCESSING,
				BiomeSelectors.tag(TagsAtmosfera.CHUVA_ACIDA), contexto -> contexto.getWeather().setPrecipitation(true));
		BiomeModifications.create(DevilsDenAtmosfera.id("cinzas")).add(ModificationPhase.POST_PROCESSING,
				BiomeSelectors.tag(TagsAtmosfera.CINZAS_NO_AR),
				contexto -> contexto.getEffects().setParticleConfig(new AmbientParticleSettings(ParticleTypes.WHITE_ASH, CINZAS)));
	}
}
