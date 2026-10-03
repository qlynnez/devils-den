package com.devilsden.terra.fluido;

import com.devilsden.terra.DevilsDenTerra;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;

/**
 * Os líquidos do ermo (pedido do dono em 03/10/2026):
 * - ÁGUA CONTAMINADA: turva, causa enjoo (e, no futuro, doenças). Poças raras, só na floresta morta.
 * - ÁGUA RADIOATIVA: verde e brilhante, faz mal. Poças ainda mais raras, só na floresta morta.
 * - MAGMA RADIOATIVO: lava roxa. Pouco no ermo de pedra; a maior parte da lava nas terras vulcânicas.
 * - LAVA PASSAGEIRA: a lava das erupções do vulcão, que some sozinha (LavaPassageira).
 * A lava normal é a do jogo. Onde cada um nasce está em lab/gera_terra.py.
 *
 * ⚠ A ordem dos campos importa: o bloco líquido pergunta pelos fluidos ao ser criado, então os
 * fluidos vêm antes dos blocos. Os baldes e blocos são achados pelos fluidos só depois (Supplier).
 */
public final class FluidosTerra {
	/** Fluidos que não enchem frasco ("não potável"). */
	public static final TagKey<Fluid> NAO_POTAVEL = TagKey.create(Registries.FLUID, DevilsDenTerra.id("nao_potavel"));

	public static final FlowingFluid AGUA_CONTAMINADA = fluido("agua_contaminada", new AguaToxica.Parada(
			() -> FluidosTerra.AGUA_CONTAMINADA, () -> FluidosTerra.AGUA_CONTAMINADA_CORRENTE,
			() -> FluidosTerra.BALDE_AGUA_CONTAMINADA, () -> FluidosTerra.BLOCO_AGUA_CONTAMINADA));
	public static final FlowingFluid AGUA_CONTAMINADA_CORRENTE = fluido("agua_contaminada_corrente", new AguaToxica.Corrente(
			() -> FluidosTerra.AGUA_CONTAMINADA, () -> FluidosTerra.AGUA_CONTAMINADA_CORRENTE,
			() -> FluidosTerra.BALDE_AGUA_CONTAMINADA, () -> FluidosTerra.BLOCO_AGUA_CONTAMINADA));
	public static final FlowingFluid AGUA_RADIOATIVA = fluido("agua_radioativa", new AguaToxica.Parada(
			() -> FluidosTerra.AGUA_RADIOATIVA, () -> FluidosTerra.AGUA_RADIOATIVA_CORRENTE,
			() -> FluidosTerra.BALDE_AGUA_RADIOATIVA, () -> FluidosTerra.BLOCO_AGUA_RADIOATIVA));
	public static final FlowingFluid AGUA_RADIOATIVA_CORRENTE = fluido("agua_radioativa_corrente", new AguaToxica.Corrente(
			() -> FluidosTerra.AGUA_RADIOATIVA, () -> FluidosTerra.AGUA_RADIOATIVA_CORRENTE,
			() -> FluidosTerra.BALDE_AGUA_RADIOATIVA, () -> FluidosTerra.BLOCO_AGUA_RADIOATIVA));
	public static final FlowingFluid MAGMA_RADIOATIVO = fluido("magma_radioativo", new MagmaToxico.Parada(
			() -> FluidosTerra.MAGMA_RADIOATIVO, () -> FluidosTerra.MAGMA_RADIOATIVO_CORRENTE,
			() -> FluidosTerra.BALDE_MAGMA_RADIOATIVO, () -> FluidosTerra.BLOCO_MAGMA_RADIOATIVO));
	public static final FlowingFluid MAGMA_RADIOATIVO_CORRENTE = fluido("magma_radioativo_corrente", new MagmaToxico.Corrente(
			() -> FluidosTerra.MAGMA_RADIOATIVO, () -> FluidosTerra.MAGMA_RADIOATIVO_CORRENTE,
			() -> FluidosTerra.BALDE_MAGMA_RADIOATIVO, () -> FluidosTerra.BLOCO_MAGMA_RADIOATIVO));
	// A lava das erupções: some sozinha. Num balde, vira lava comum (é lava).
	public static final FlowingFluid LAVA_PASSAGEIRA = fluido("lava_passageira", new LavaPassageira(
			() -> FluidosTerra.LAVA_PASSAGEIRA, () -> FluidosTerra.LAVA_PASSAGEIRA_CORRENTE,
			() -> Items.LAVA_BUCKET, () -> FluidosTerra.BLOCO_LAVA_PASSAGEIRA));
	public static final FlowingFluid LAVA_PASSAGEIRA_CORRENTE = fluido("lava_passageira_corrente", new MagmaToxico.Corrente(
			() -> FluidosTerra.LAVA_PASSAGEIRA, () -> FluidosTerra.LAVA_PASSAGEIRA_CORRENTE,
			() -> Items.LAVA_BUCKET, () -> FluidosTerra.BLOCO_LAVA_PASSAGEIRA));

	// Provisório: efeitos do jogo no lugar da radiação e das doenças (ver LiquidoNocivo).
	public static final Block BLOCO_AGUA_CONTAMINADA = bloco("agua_contaminada", new LiquidoNocivo(AGUA_CONTAMINADA,
			BlockBehaviour.Properties.copy(Blocks.WATER).mapColor(MapColor.TERRACOTTA_GREEN), vivo -> {
				vivo.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
				vivo.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0));
			}));
	public static final Block BLOCO_AGUA_RADIOATIVA = bloco("agua_radioativa", new LiquidoNocivo(AGUA_RADIOATIVA,
			BlockBehaviour.Properties.copy(Blocks.WATER).mapColor(MapColor.COLOR_LIGHT_GREEN).lightLevel(estado -> 6), vivo -> {
				vivo.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
				vivo.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
				vivo.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
			}));
	public static final Block BLOCO_MAGMA_RADIOATIVO = bloco("magma_radioativo", new LiquidoNocivo(MAGMA_RADIOATIVO,
			BlockBehaviour.Properties.copy(Blocks.LAVA).mapColor(MapColor.COLOR_PURPLE), vivo -> {
				vivo.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
			}));

	public static final Block BLOCO_LAVA_PASSAGEIRA = bloco("lava_passageira", new LiquidBlock(LAVA_PASSAGEIRA,
			BlockBehaviour.Properties.copy(Blocks.LAVA)));

	public static final Item BALDE_AGUA_CONTAMINADA = balde("balde_agua_contaminada", AGUA_CONTAMINADA);
	public static final Item BALDE_AGUA_RADIOATIVA = balde("balde_agua_radioativa", AGUA_RADIOATIVA);
	public static final Item BALDE_MAGMA_RADIOATIVO = balde("balde_magma_radioativo", MAGMA_RADIOATIVO);

	private FluidosTerra() {
	}

	private static FlowingFluid fluido(String nome, FlowingFluid fluido) {
		return Registry.register(BuiltInRegistries.FLUID, DevilsDenTerra.id(nome), fluido);
	}

	private static Block bloco(String nome, Block bloco) {
		return Registry.register(BuiltInRegistries.BLOCK, DevilsDenTerra.id(nome), bloco);
	}

	private static Item balde(String nome, FlowingFluid fluido) {
		return Registry.register(BuiltInRegistries.ITEM, DevilsDenTerra.id(nome),
				new BucketItem(fluido, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
	}

	/** Chamado no início do mod: carrega a classe (registrando tudo) e põe os baldes no criativo. */
	public static void iniciar() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(aba -> {
			aba.accept(BALDE_AGUA_CONTAMINADA);
			aba.accept(BALDE_AGUA_RADIOATIVA);
			aba.accept(BALDE_MAGMA_RADIOATIVO);
		});
	}
}
