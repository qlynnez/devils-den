package com.devilsden.atmosfera;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.AmbientParticleSettings;

/**
 * O que a Atmosfera muda nos biomas da Terra, sem mexer nos arquivos dela (Fabric Biome
 * Modification), escolhendo os biomas pelas tags (TagsAtmosfera):
 * - liga a chuva onde há chuva ácida (a Terra gera todos os biomas sem chuva);
 * - põe cinzas leves no ar (o vulcânico mantém as dele, mais densas).
 * - troca o humor do escuro (o ambient.cave do jogo, o mood_sound) pelo humor das ruínas: o estalo da estrutura, o entulho caindo
 *   longe e o vento pela fresta (a S2 da Alpha jogável, o pacote 2, a parte 2; 20/11/2026), nos cinco biomas.
 * O vento de fundo NÃO é mais o laço do bioma (o {@code setAmbientSound(VENTO)}, que repetia o mesmo arquivo de 12 s ~300 vezes por
 * hora, no volume cheio também dentro de casa): desde a S2 da Alpha jogável (o pacote 2, 20/11/2026) ele é o motor do vento do
 * cliente ({@code com.devilsden.atmosfera.client.vento.MotorDoVento}), nos mesmos biomas da tag {@code vento}.
 * Sem a Atmosfera no pack, os biomas ficam como a Terra os fez: secos, silenciosos, sem cinzas.
 */
public final class BiomasAtmosfera {
	/** Cinzas leves: bem menos que as do vulcão (0,05). */
	static final float CINZAS = 0.006F;
	/**
	 * O humor das ruínas (o mood do jogo): as mesmas regras do ambient.cave que ele troca (o {@code AmbientMoodSettings.LEGACY_CAVE_SETTINGS}):
	 * ~6.000 tiques (5 min) de escuro total juntam o humor, o bloco escuro sorteado a até 8 blocos, o som 2 blocos além dele.
	 */
	static final int HUMOR_ESPERA = 6000;
	static final int HUMOR_BUSCA = 8;
	static final double HUMOR_ALEM = 2.0;

	private BiomasAtmosfera() {
	}

	public static void iniciar() {
		BiomeModifications.create(DevilsDenAtmosfera.id("chuva_acida")).add(ModificationPhase.POST_PROCESSING,
				BiomeSelectors.tag(TagsAtmosfera.CHUVA_ACIDA), contexto -> contexto.getWeather().setPrecipitation(true));
		BiomeModifications.create(DevilsDenAtmosfera.id("cinzas")).add(ModificationPhase.POST_PROCESSING,
				BiomeSelectors.tag(TagsAtmosfera.CINZAS_NO_AR),
				contexto -> contexto.getEffects().setParticleConfig(new AmbientParticleSettings(ParticleTypes.WHITE_ASH, CINZAS)));
		BiomeModifications.create(DevilsDenAtmosfera.id("humor_das_ruinas")).add(ModificationPhase.POST_PROCESSING,
				BiomeSelectors.tag(TagsAtmosfera.HUMOR_DAS_RUINAS), contexto -> contexto.getEffects().setMoodSound(new AmbientMoodSettings(
						SonsAtmosfera.HUMOR_DAS_RUINAS, HUMOR_ESPERA, HUMOR_BUSCA, HUMOR_ALEM)));
	}
}
