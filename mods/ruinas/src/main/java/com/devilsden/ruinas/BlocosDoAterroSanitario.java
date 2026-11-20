package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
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
 * Os blocos do ATERRO SANITÁRIO (a atualização de variação, a frente 1L, 17/10/2026; os ids reservados no plano da variação §9.1): o LIXO
 * COMPACTADO do maciço (o cubo: o lixo prensado com a terra, o plástico e o papel à mostra; o som de cascalho), a MANTA de PEAD das lagoas
 * secas (a camada de 1 px, preta, com as rugas; nada líquido), o LODO SECO rachado do fundo delas (o cubo) e a TAMPA DO DRENO de gás (o
 * queimador APAGADO em cima do tubo: o chapéu de chapa, sem fogo). As texturas e os JSON saem do lab/gera_aterro_sanitario.py. Sem
 * palavra, sem marca. O fardo de reciclável (fardo_de_reciclavel) fica reservado: é do galpão de triagem, fora desta rodada (o corte).
 */
public final class BlocosDoAterroSanitario {
	public static final Block LIXO_COMPACTADO = registrar("lixo_compactado", new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN)
			.strength(0.9F).sound(SoundType.GRAVEL)));
	public static final Block MANTA_DE_PEAD = registrar("manta_de_pead", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
			.strength(0.4F).sound(SonsDosMateriais.tipo(Material.PLASTICO)).noOcclusion(), Block.box(0, 0, 0, 16, 1, 16)));
	public static final Block LODO_SECO = registrar("lodo_seco", new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY)
			.strength(0.7F).sound(SoundType.GRAVEL)));
	public static final Block TAMPA_DE_DRENO = registrar("tampa_de_dreno", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.strength(2.0F, 4.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion(), Block.box(3, 0, 3, 13, 9, 13)));

	private BlocosDoAterroSanitario() {
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod: carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(LIXO_COMPACTADO, MANTA_DE_PEAD, LODO_SECO, TAMPA_DE_DRENO);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
