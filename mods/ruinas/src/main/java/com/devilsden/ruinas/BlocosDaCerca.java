package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.PecaComVariante;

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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Os blocos da CERCA DA RODOVIA (a decoração parte 3, a frente 3O, 31/10/2026; a lista 3.17, LA 18; tudo proposta do agente): o MOURÃO de
 * eucalipto (que guarda os fios de arame farpado no block entity dos fios: o arame é desenhado no cliente, como os fios da rede, e segue a
 * curva da rodovia), a PORTEIRA de fazenda e o LATÃO DE LEITE do estrado. Postos pela CercaDaRodovia (estrada/); as texturas e os JSON saem
 * do lab/obras_3o.py. Sem palavra, sem marca.
 */
public final class BlocosDaCerca {
	/**
	 * O MOURÃO de eucalipto rachado (4 × 4 px; o da porteira, 6 × 6). FORMA: 0 o pé (o bloco de baixo, que guarda os fios), 1 o alto (os 6 px
	 * de cima), 2 deitado no chão (o caído), 3 o toco partido, 4 o pé do mourão grosso da porteira, 5 o alto dele, 6 o pé tombando (inclinado).
	 * VARIANTE: 0 o eucalipto cinza do sol, 1 o tratado escuro.
	 */
	public static final Block MOURAO = registrar("mourao", new com.devilsden.ruinas.bloco.PecaComFios(madeira(), new VoxelShape[] {Block.box(6, 0, 6, 10, 16, 10),
			Block.box(6, 0, 6, 10, 6, 10), Block.box(0, 0, 6, 16, 4, 10), Block.box(6, 0, 6, 10, 9, 10), Block.box(5, 0, 5, 11, 16, 11),
			Block.box(5, 0, 5, 11, 8, 11), Block.box(5, 0, 2, 11, 15, 14)}, new VoxelShape[] {null, null, Shapes.empty(), null, null, null, null}));
	/**
	 * A PORTEIRA de fazenda (4 blocos de tábua com a diagonal; a VARIANTE é a PARTE: 0 a da dobradiça, 1 e 2 as do meio, 3 a do trinco; a
	 * FACING olha de través da folha). FORMA: 0 de pé (fechada no vão, ou aberta, girada para fora da rodovia), 1 caída deitada no chão, 2 torta
	 * (presa só na dobradiça de cima, a ponta arrastando no chão).
	 */
	public static final Block PORTEIRA = registrar("porteira", new PecaComVariante(madeira(), new VoxelShape[] {Block.box(0, 0, 7, 16, 16, 9),
			Block.box(0, 0, 0, 16, 2, 16), Block.box(0, 0, 6, 16, 16, 10)}, new VoxelShape[] {null, Shapes.empty(), null}));
	/** O LATÃO DE LEITE de alumínio, vazio (o estrado da porteira, LA 18): FORMA: 0 de pé, 1 amassado, 2 tombado, 3 dois juntos. Sem colisão. */
	public static final Block LATAO_DE_LEITE = registrar("latao_de_leite", new PecaComVariante(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.strength(1.0F, 3.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion().noCollission(), new VoxelShape[] {Block.box(5, 0, 5, 11, 11, 11),
				Block.box(5, 0, 5, 11, 10, 11), Block.box(2, 0, 5, 13, 6, 11), Block.box(1, 0, 3, 15, 11, 13)}, new VoxelShape[] {Shapes.empty(),
				Shapes.empty(), Shapes.empty(), Shapes.empty()}));

	private BlocosDaCerca() {
	}

	private static BlockBehaviour.Properties madeira() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 3.0F).sound(SoundType.WOOD).noOcclusion();
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Todos, na ordem do registro. */
	public static List<Block> todos() {
		return List.of(MOURAO, PORTEIRA, LATAO_DE_LEITE);
	}

	/** O que a cerca pôs na beira da rodovia (a Estrada.daEstrada: não é chão; o corte e o vizinho gerado depois não tiram). */
	public static boolean daCerca(net.minecraft.world.level.block.state.BlockState s) {
		return s.is(MOURAO) || s.is(PORTEIRA) || s.is(LATAO_DE_LEITE);
	}

	/** Chamado no início do mod (o DevilsDenRuinas, antes da energia: o block entity dos fios lê o mourão). */
	public static void iniciar() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos().forEach(aba::accept));
	}
}
