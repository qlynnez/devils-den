package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Biruta;
import com.devilsden.ruinas.bloco.Equipamento;
import com.devilsden.ruinas.bloco.LuzDePista;
import com.devilsden.ruinas.bloco.PlacaDeConcreto;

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
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * Os blocos do aeroporto (M4A1d; numa classe à parte, para a dos blocos das Ruínas não crescer a cada fase): a PLACA DE
 * CONCRETO da pista e do pátio (com a junta), a PINTURA BRANCA e a AMARELA (o bloco inteiro pintado: a borda, o piano, os
 * números, os chevrons, as marcas de espera), a FAIXA AMARELA fina do eixo da taxiway no concreto, o CONCRETO QUEIMADO
 * (o terminal e a torre que pegaram fogo), a LUZ DE PISTA, a BIRUTA e os equipamentos de solo (a CARRETA DE BAGAGEM e a
 * ESCADA DE EMBARQUE). As texturas saem do lab/gera_texturas.py ("o aeroporto"); os JSON, do lab/gera_aeroporto.py.
 * Todos pedem picareta (tag mineable/pickaxe), menos a biruta, de pano.
 */
public final class BlocosDoAeroporto {
	public static final Block PLACA_DE_CONCRETO = registrar("placa_de_concreto", new PlacaDeConcreto(concreto(MapColor.COLOR_LIGHT_GRAY)));
	public static final Block PINTURA_BRANCA = registrar("pintura_branca", new Block(concreto(MapColor.QUARTZ)));
	public static final Block PINTURA_AMARELA = registrar("pintura_amarela", new Block(concreto(MapColor.COLOR_YELLOW)));
	public static final Block FAIXA_AMARELA = registrar("faixa_amarela", new AsfaltoComFaixa(concreto(MapColor.COLOR_LIGHT_GRAY)));
	public static final Block CONCRETO_QUEIMADO = registrar("concreto_queimado", new Block(concreto(MapColor.COLOR_BLACK)));
	public static final Block LUZ_DE_PISTA = registrar("luz_de_pista", new LuzDePista(metal().mapColor(MapColor.COLOR_YELLOW)
			.strength(1.5F, 4.0F).noOcclusion()));
	public static final Block BIRUTA = registrar("biruta", new Biruta(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
			.strength(0.5F).sound(SoundType.WOOL).noCollission().noOcclusion().ignitedByLava()));
	public static final Block CARRETA_DE_BAGAGEM = registrar("carreta_de_bagagem", new Equipamento(metal().strength(2.0F, 6.0F).noOcclusion(),
			Block.box(1, 0, 1, 15, 9, 15), Block.box(1, 0, 1, 15, 7, 15)));
	public static final Block ESCADA_DE_EMBARQUE = registrar("escada_de_embarque", new Equipamento(metal().mapColor(MapColor.QUARTZ)
			.strength(2.5F, 6.0F).noOcclusion(), Shapes.or(Block.box(2, 0, 0, 14, 7, 16), Block.box(4, 7, 0, 12, 22, 10)),
			Shapes.or(Block.box(2, 0, 0, 14, 7, 16), Block.box(14, 0, 0, 16, 3, 10))));

	private BlocosDoAeroporto() {
	}

	private static BlockBehaviour.Properties concreto(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
				.strength(1.8F, 6.0F);
	}

	private static BlockBehaviour.Properties metal() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().sound(SoundType.METAL);
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod (depois dos blocos das Ruínas): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(PLACA_DE_CONCRETO, PINTURA_BRANCA, PINTURA_AMARELA, FAIXA_AMARELA, CONCRETO_QUEIMADO, LUZ_DE_PISTA, BIRUTA,
				CARRETA_DE_BAGAGEM, ESCADA_DE_EMBARQUE);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
