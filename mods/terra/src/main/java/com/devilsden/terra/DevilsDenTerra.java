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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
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

	/**
	 * O tipo de dimensão do ermo (data/devilsden_terra/dimension_type/ermo.json, cópia exata do overworld do jogo; o Topo do Nether,
	 * etapa 1, 02/12/2026). O preset do Devils Den põe o overworld nele: é o sinal "este é o mundo do Devils Den" que existe nos dois
	 * lados, porque o tipo chega ao cliente no pacote de login e no de renascer. O céu do Nether e o ciclo 50/50 só agem com ele.
	 */
	public static final ResourceKey<DimensionType> TIPO_ERMO = ResourceKey.create(Registries.DIMENSION_TYPE, id("ermo"));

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
		// a bolha dos 100 blocos do mundo novo (o Topo do Nether, etapa 2, 02/12/2026): a vigia que a desliga
		ProtecaoDoInicio.iniciar();
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	/** Este mundo foi gerado com o terreno do Devils Den? (os mundos comuns e o Nether, não) */
	public static boolean ehMundoDevilsDen(ServerLevel level) {
		return level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator gerador && gerador.stable(TERRENO);
	}

	/**
	 * Este nível é do tipo do ermo (os mundos do Devils Den criados desde a etapa 1 do Topo do Nether)? Serve ao servidor e ao cliente;
	 * os mundos de antes (tipo minecraft:overworld), o Superplano dos GameTests, o Nether e o End respondem não.
	 */
	public static boolean ehTipoDoErmo(Level level) {
		return level != null && TIPO_ERMO.equals(level.dimensionTypeId());
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
