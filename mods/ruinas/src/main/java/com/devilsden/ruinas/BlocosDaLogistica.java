package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.Pallet;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * Os blocos da logística (o ajuste do M4A1, 07/10/2026; numa classe à parte, como os do aeroporto e os do metrô): o PALLET de
 * madeira (o vazio, o quebrado, a pilha, o carregado; no cais, em cima da laje), que a Construcao põe no armazém, no pátio de
 * carga e no mercado (Logistica). As texturas saem do lab/gera_texturas.py ("a logística"); os JSON, do lab/gera_galpoes.py. Pede
 * machado (tag mineable/axe) e pega fogo.
 */
public final class BlocosDaLogistica {
	public static final Block PALLET = registrar("pallet", new Pallet(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS).strength(1.0F, 2.0F).sound(SonsDosMateriais.tipo(Material.MADEIRA_LEVE)).noOcclusion().ignitedByLava()));

	private BlocosDaLogistica() {
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod (depois dos blocos do aeroporto): carrega a classe e põe o pallet na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(PALLET);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
