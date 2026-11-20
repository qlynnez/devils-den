package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Biruta;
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

/**
 * Os blocos do aeroporto (M4A1d; numa classe à parte, para a dos blocos das Ruínas não crescer a cada fase): a PLACA DE
 * CONCRETO da pista e do pátio (com a junta), a PINTURA BRANCA e a AMARELA (o bloco inteiro pintado: a borda, o piano, os
 * números, os chevrons, as marcas de espera), a FAIXA AMARELA fina do eixo da taxiway no concreto, o CONCRETO QUEIMADO
 * (o terminal e a torre que pegaram fogo), a LUZ DE PISTA e a BIRUTA. As texturas saem do lab/gera_texturas.py ("o
 * aeroporto"); os JSON, do lab/gera_aeroporto.py. Os equipamentos de solo (a carreta de bagagem e a escada de embarque) eram
 * blocos de 1 m até o ajuste do M4A1 (07/10/2026: "a escada do carrinho parece ridiculamente pequena"); agora são veículos do
 * mod Carros, em escala real (NoAeroporto). Saíram do registro: nada foi publicado, e um mundo de teste antigo só perde os
 * blocos (o jogo troca o bloco que não existe mais por ar).
 * Todos pedem picareta (tag mineable/pickaxe), menos a biruta, de pano, e o chão queimado, de pá.
 * O CHÃO QUEIMADO (M4A2e1, 08/10/2026; o plano do M4A2, 4.3): a terra onde o avião pegou fogo (o pavimento queimado é o concreto
 * queimado). O fogo do acidente da planta (PlantaDoAeroporto.marca) é do ChaoDoAeroporto; o das cenas do mod Carros (o avião da
 * posição, o de fora da pista, o esmagado), do próprio mod Carros, com estes dois blocos.
 */
public final class BlocosDoAeroporto {
	public static final Block PLACA_DE_CONCRETO = registrar("placa_de_concreto", new PlacaDeConcreto(concreto(MapColor.COLOR_LIGHT_GRAY)));
	public static final Block PINTURA_BRANCA = registrar("pintura_branca", new Block(concreto(MapColor.QUARTZ)));
	public static final Block PINTURA_AMARELA = registrar("pintura_amarela", new Block(concreto(MapColor.COLOR_YELLOW)));
	public static final Block FAIXA_AMARELA = registrar("faixa_amarela", new AsfaltoComFaixa(concreto(MapColor.COLOR_LIGHT_GRAY)));
	public static final Block CONCRETO_QUEIMADO = registrar("concreto_queimado", new Block(concreto(MapColor.COLOR_BLACK)));
	public static final Block CHAO_QUEIMADO = registrar("chao_queimado", new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
			.strength(0.5F).sound(SoundType.GRAVEL)));
	public static final Block LUZ_DE_PISTA = registrar("luz_de_pista", new LuzDePista(metal().mapColor(MapColor.COLOR_YELLOW)
			.strength(1.5F, 4.0F).noOcclusion()));
	public static final Block BIRUTA = registrar("biruta", new Biruta(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
			.strength(0.5F).sound(SoundType.WOOL).noCollission().noOcclusion().ignitedByLava()));

	private BlocosDoAeroporto() {
	}

	private static BlockBehaviour.Properties concreto(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
				.strength(1.8F, 6.0F);
	}

	private static BlockBehaviour.Properties metal() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().sound(SonsDosMateriais.tipo(Material.METAL_MIUDO));
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod (depois dos blocos das Ruínas): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(PLACA_DE_CONCRETO, PINTURA_BRANCA, PINTURA_AMARELA, FAIXA_AMARELA, CONCRETO_QUEIMADO, CHAO_QUEIMADO, LUZ_DE_PISTA,
				BIRUTA);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
