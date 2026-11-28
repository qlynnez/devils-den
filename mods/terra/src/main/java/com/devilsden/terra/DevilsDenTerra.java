package com.devilsden.terra;

import com.devilsden.terra.fluido.FluidosTerra;
import com.devilsden.terra.vulcao.BlocosVulcao;
import com.devilsden.terra.vulcao.Caldeira;
import com.devilsden.terra.vulcao.CrateraDeLava;
import com.devilsden.terra.vulcao.DensidadeVulcao;
import com.devilsden.terra.vulcao.FocoRadioativo;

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
 * (JSON gerado por lab/gera_terra.py). Os blocos de base, as árvores mortas e o vulcão (pacote
 * vulcao) são código.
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
	public static final Feature<NoneFeatureConfiguration> CRATERA_DE_LAVA = new CrateraDeLava(NoneFeatureConfiguration.CODEC);
	public static final Feature<NoneFeatureConfiguration> CALDEIRA = new Caldeira(NoneFeatureConfiguration.CODEC);
	public static final Feature<NoneFeatureConfiguration> FOCO_RADIOATIVO = new FocoRadioativo(NoneFeatureConfiguration.CODEC);

	@Override
	public void onInitialize() {
		BlocosTerra.iniciar();
		FluidosTerra.iniciar();
		BlocosVulcao.iniciar();
		Registry.register(BuiltInRegistries.FEATURE, id("arvore_morta"), ARVORE_MORTA);
		Registry.register(BuiltInRegistries.FEATURE, id("cratera"), CRATERA);
		Registry.register(BuiltInRegistries.FEATURE, id("espinho_de_rocha"), ESPINHO_DE_ROCHA);
		Registry.register(BuiltInRegistries.FEATURE, id("cratera_de_lava"), CRATERA_DE_LAVA);
		Registry.register(BuiltInRegistries.FEATURE, id("caldeira"), CALDEIRA);
		Registry.register(BuiltInRegistries.FEATURE, id("foco_radioativo"), FOCO_RADIOATIVO);
		// O tipo de função de densidade dos vulcões, usado pelo terreno (data/.../density_function/vulcao/).
		Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, id("vulcao"), DensidadeVulcao.CODEC.codec());
		// O filtro dos lugares dos lagos na reserva da rota nova (a B4, 28/11/2026): TerrenoReservado.RESERVAS_DA_ROTA_NOVA, vazia hoje.
		Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, id("fora_da_reserva"), ForaDaReserva.TIPO);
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
