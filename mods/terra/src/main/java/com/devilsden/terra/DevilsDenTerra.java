package com.devilsden.terra;

import com.devilsden.terra.fluido.FluidosTerra;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Terra: o chão do mundo do Devils Den. O tipo de mundo, o terreno sem água e os biomas são dados
 * (JSON gerado por lab/gera_terra.py). Os blocos de base e as árvores mortas são código.
 * Como funciona: docs/arquitetura/06-o-chao-do-mundo.md.
 */
public class DevilsDenTerra implements ModInitializer {
	public static final String MOD_ID = "devilsden_terra";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** O terreno do Devils Den (data/devilsden_terra/worldgen/noise_settings/ermo.json). */
	public static final ResourceKey<NoiseGeneratorSettings> TERRENO = ResourceKey.create(Registries.NOISE_SETTINGS, id("ermo"));

	/** As features feitas em código, usadas pelos JSON de data/devilsden_terra/worldgen/configured_feature/. */
	public static final Feature<NoneFeatureConfiguration> ARVORE_MORTA = new ArvoreMorta(NoneFeatureConfiguration.CODEC);
	public static final Feature<NoneFeatureConfiguration> CRATERA = new Cratera(NoneFeatureConfiguration.CODEC);
	public static final Feature<NoneFeatureConfiguration> ESPINHO_DE_ROCHA = new EspinhoDeRocha(NoneFeatureConfiguration.CODEC);

	@Override
	public void onInitialize() {
		BlocosTerra.iniciar();
		FluidosTerra.iniciar();
		Registry.register(BuiltInRegistries.FEATURE, id("arvore_morta"), ARVORE_MORTA);
		Registry.register(BuiltInRegistries.FEATURE, id("cratera"), CRATERA);
		Registry.register(BuiltInRegistries.FEATURE, id("espinho_de_rocha"), ESPINHO_DE_ROCHA);
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	/** Este mundo foi gerado com o terreno do Devils Den? (os mundos comuns e o Nether, não) */
	public static boolean ehMundoDevilsDen(ServerLevel level) {
		return level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator gerador && gerador.stable(TERRENO);
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
