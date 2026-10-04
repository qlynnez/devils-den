package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Luminaria;
import com.devilsden.ruinas.bloco.Poste;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * Os blocos das rodovias (M3a). O asfalto muda com o bioma, a pedido do dono (04/10/2026):
 * - no deserto, coberto de areia, "levemente amarelado": o ASFALTO ARENOSO;
 * - no ermo, "mais empoeirado… cinza apagado": o ASFALTO EMPOEIRADO;
 * - no leito seco e na floresta morta, o ASFALTO RACHADO e, menos, o ASFALTO comum.
 * Cada um tem a sua LAJE (meio bloco), que deixa a subida da estrada em degraus de meio bloco. O
 * CONCRETO faz as pontes (tabuleiro, pilares e mureta). O POSTE e a LUMINÁRIA, apagada, são a
 * iluminação, quase sempre quebrada.
 * Todos são duros como pedra e pedem picareta (tag mineable/pickaxe).
 */
public final class BlocosRuinas {
	public static final Block ASFALTO = registrar("asfalto", asfalto());
	public static final Block ASFALTO_RACHADO = registrar("asfalto_rachado", asfalto());
	public static final Block ASFALTO_ARENOSO = registrar("asfalto_arenoso", asfalto());
	public static final Block ASFALTO_EMPOEIRADO = registrar("asfalto_empoeirado", asfalto());
	public static final Block ASFALTO_COM_FAIXA = registrar("asfalto_com_faixa", new AsfaltoComFaixa(propriedadesDoAsfalto()));

	public static final Block LAJE_DE_ASFALTO = registrar("laje_de_asfalto", new SlabBlock(propriedadesDoAsfalto()));
	public static final Block LAJE_DE_ASFALTO_RACHADO = registrar("laje_de_asfalto_rachado", new SlabBlock(propriedadesDoAsfalto()));
	public static final Block LAJE_DE_ASFALTO_ARENOSO = registrar("laje_de_asfalto_arenoso", new SlabBlock(propriedadesDoAsfalto()));
	public static final Block LAJE_DE_ASFALTO_EMPOEIRADO = registrar("laje_de_asfalto_empoeirado", new SlabBlock(propriedadesDoAsfalto()));

	public static final Block CONCRETO = registrar("concreto", concreto());
	public static final Block CONCRETO_RACHADO = registrar("concreto_rachado", concreto());

	public static final Block POSTE = registrar("poste", new Poste(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));
	public static final Block LUMINARIA = registrar("luminaria", new Luminaria(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops().strength(1.5F, 3.0F).sound(SoundType.LANTERN).noOcclusion()));

	private BlocosRuinas() {
	}

	private static BlockBehaviour.Properties propriedadesDoAsfalto() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops().strength(1.5F, 6.0F);
	}

	private static Block asfalto() {
		return new Block(propriedadesDoAsfalto());
	}

	private static Block concreto() {
		return new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops().strength(1.8F, 6.0F));
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod: carrega a classe (registrando os blocos) e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(ASFALTO, ASFALTO_RACHADO, ASFALTO_ARENOSO, ASFALTO_EMPOEIRADO, ASFALTO_COM_FAIXA,
				LAJE_DE_ASFALTO, LAJE_DE_ASFALTO_RACHADO, LAJE_DE_ASFALTO_ARENOSO, LAJE_DE_ASFALTO_EMPOEIRADO,
				CONCRETO, CONCRETO_RACHADO, POSTE, LUMINARIA);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}

	/** A laje feita do mesmo asfalto (ou null, se o bloco não tiver laje). */
	public static Block lajeDe(Block asfalto) {
		if (asfalto == ASFALTO) {
			return LAJE_DE_ASFALTO;
		}
		if (asfalto == ASFALTO_RACHADO) {
			return LAJE_DE_ASFALTO_RACHADO;
		}
		if (asfalto == ASFALTO_ARENOSO) {
			return LAJE_DE_ASFALTO_ARENOSO;
		}
		if (asfalto == ASFALTO_EMPOEIRADO) {
			return LAJE_DE_ASFALTO_EMPOEIRADO;
		}
		return null;
	}
}
