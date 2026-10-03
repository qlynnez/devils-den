package com.devilsden.terra.vulcao;

import com.devilsden.terra.DevilsDenTerra;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Os blocos do bioma vulcânico (pedido do dono, 03/10/2026). Onde cada um nasce: as features
 * Caldeira, CrateraDeLava e FocoRadioativo. A lava passageira é um fluido (FluidosTerra).
 */
public final class BlocosVulcao {
	/** Fogo verde: só em cima da escória radioativa, como o fogo das almas. Não tem item. */
	public static final Block FOGO_RADIOATIVO = bloco("fogo_radioativo", new FogoRadioativo(BlockBehaviour.Properties.of()
			.mapColor(MapColor.EMERALD).replaceable().noCollission().instabreak().lightLevel(estado -> 12)
			.sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY).noLootTable()));

	/** Rocha vulcânica com veios verdes. Precisa de picareta, como o basalto. */
	public static final Block ESCORIA_RADIOATIVA = blocoComItem("escoria_radioativa", new EscoriaRadioativa(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_GREEN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
			.strength(1.25F, 4.2F).sound(SoundType.BASALT).lightLevel(estado -> 3)));

	/** O fundo das crateras, debaixo da lava: as erupções saem dele. Não tem item nem drop. */
	public static final Block RESPIRADOURO = bloco("respiradouro", new Respiradouro(BlockBehaviour.Properties.of()
			.mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
			.strength(5.0F, 6.0F).lightLevel(estado -> 3).randomTicks().noLootTable()));

	/** A bomba que voa na erupção e vira lava passageira ao cair. Não tem item. */
	public static final Block BOMBA_DE_LAVA = bloco("bomba_de_lava", new BombaDeLava(BlockBehaviour.Properties.of()
			.mapColor(MapColor.NETHER).strength(0.5F).lightLevel(estado -> 15).noLootTable()));

	private BlocosVulcao() {
	}

	private static Block bloco(String nome, Block bloco) {
		return Registry.register(BuiltInRegistries.BLOCK, DevilsDenTerra.id(nome), bloco);
	}

	private static Block blocoComItem(String nome, Block bloco) {
		bloco(nome, bloco);
		Registry.register(BuiltInRegistries.ITEM, DevilsDenTerra.id(nome), new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod: registra os blocos, põe a escória no criativo e liga a fumaça. */
	public static void iniciar() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(aba -> aba.accept(ESCORIA_RADIOATIVA));
		ServerTickEvents.END_WORLD_TICK.register(FumacaDoVulcao::tick);
	}
}
