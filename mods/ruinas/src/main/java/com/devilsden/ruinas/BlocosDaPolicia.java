package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.PecaDeRua;
import com.devilsden.ruinas.bloco.PecaVirada;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * Os blocos da polícia e do presídio (M4A3, 15/10/2026; numa classe à parte, como os do aeroporto e os do metrô; proposta do agente):
 * - a CONCERTINA: o arame farpado em rolo por cima da muralha e do alambrado do presídio (liga como o alambrado: o IronBarsBlock);
 * - o HOLOFOTE apagado das guaritas (sem luz: o mundo não tem energia);
 * - o CONE de trânsito e o CAVALETE listrado do bloqueio policial, em pé ou caídos;
 * - a BARREIRA de concreto (o "new jersey") do bloqueio.
 * As texturas e os JSON saem do lab/gera_policia.py. Sem palavra, sem logo.
 */
public final class BlocosDaPolicia {
	public static final Block CONCERTINA = registrar("concertina", new IronBarsBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.strength(2.0F, 6.0F).sound(SoundType.CHAIN).noOcclusion()));
	public static final Block HOLOFOTE = registrar("holofote", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.strength(2.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion(), Shapes.or(Block.box(4, 0, 6, 12, 3, 10), Block.box(3, 3, 1, 13, 13, 11))));
	public static final Block CONE = registrar("cone", new PecaDeRua(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
			.strength(0.5F).sound(SonsDosMateriais.tipo(Material.PLASTICO)).noOcclusion(), Block.box(3, 0, 3, 13, 12, 13), Block.box(3, 0, 3, 13, 10, 15)));
	public static final Block CAVALETE = registrar("cavalete", new PecaDeRua(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS).strength(1.0F, 2.0F).sound(SoundType.WOOD).noOcclusion().ignitedByLava(),
			Shapes.or(Block.box(0, 8, 7, 16, 14, 9), Block.box(1, 0, 5, 3, 14, 11), Block.box(13, 0, 5, 15, 14, 11)),
			Block.box(0, 0, 1, 16, 4, 15)));
	public static final Block BARREIRA = registrar("barreira_de_concreto", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
			.instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.5F, 6.0F).noOcclusion(),
			Shapes.or(Block.box(0, 0, 3, 16, 4, 13), Block.box(0, 4, 5, 16, 13, 11))));

	private BlocosDaPolicia() {
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod (depois dos blocos da logística): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(CONCERTINA, HOLOFOTE, CONE, CAVALETE, BARREIRA);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
