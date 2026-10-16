package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.ruinas.bloco.PecaVirada;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Os blocos das bases militares e dos bloqueios das rodovias (16/10/2026; numa classe à parte, como os da polícia; proposta do agente):
 * os SACOS DE AREIA, a parede de sacos em três fiadas desencontradas, ao longo de x quando a frente é o norte (a PecaVirada, como a
 * barreira de concreto). A concertina, o holofote e a barreira de concreto são os da polícia (BlocosDaPolicia). A textura e os JSON saem
 * do lab/gera_militar.py. Sem palavra, sem insígnia.
 */
public final class BlocosMilitares {
	public static final Block SACOS_DE_AREIA = registrar("sacos_de_areia", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.SAND)
			.strength(1.2F, 4.0F).sound(SoundType.WOOL).noOcclusion(), Block.box(0, 0, 2, 16, 16, 14)));

	private BlocosMilitares() {
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod (depois dos blocos da polícia): carrega a classe e põe o bloco na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(SACOS_DE_AREIA);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
