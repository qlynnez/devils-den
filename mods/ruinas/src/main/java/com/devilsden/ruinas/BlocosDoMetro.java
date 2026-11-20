package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.Aduela;
import com.devilsden.ruinas.bloco.Azulejo;
import com.devilsden.ruinas.bloco.Letreiro;
import com.devilsden.ruinas.bloco.LuminariaDeTeto;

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
 * Os blocos do METRÔ (M4A1c), à parte dos BlocosRuinas para a mudança ficar num lugar só. A via é a da ferrovia (o TRILHO,
 * o LASTRO e o PARA_CHOQUE, a bitola larga que o dono escolheu em 07/10/2026); aqui, só o que o metrô pede de novo:
 * - o AZULEJO das estações (a cor da cidade: branco, creme ou cinza; inteiro ou rachado);
 * - a ADUELA, o revestimento dos tubos da linha funda (inteira ou rachada);
 * - a LAJE DE CONCRETO (o piso da passarela, o teto da cobertura de concreto dos acessos);
 * - a BORDA DA PLATAFORMA, a laje de concreto com a faixa amarela de alerta (o piso tátil, sem palavra);
 * - a LUMINÁRIA DE TETO, a calha fluorescente apagada (inteira, pendurada por uma ponta ou caída no chão);
 * - a PLACA DO METRÔ, o símbolo do acesso e das paredes: a frente de um trem, sem letra (o estilo "sem país").
 * As texturas saem de lab/gera_texturas.py ("o metrô"); os JSON, de lab/gera_metro.py.
 */
public final class BlocosDoMetro {
	public static final Block AZULEJO = registrar("azulejo", new Azulejo(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ)
			.instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SonsDosMateriais.tipo(Material.CERAMICA))));
	public static final Block ADUELA = registrar("aduela", new Aduela(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY)
			.instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F, 6.0F)));
	/**
	 * A laje de concreto é a mesma do cais do terminal de carga (M4A1b): registrada uma vez só, nos BlocosRuinas (o mesmo id
	 * registrado duas vezes derruba o jogo na abertura, e nenhum teste pega). Os JSON saem do lab/gera_galpoes.py.
	 */
	public static final Block LAJE_DE_CONCRETO = BlocosRuinas.LAJE_DE_CONCRETO;
	public static final Block BORDA_DA_PLATAFORMA = registrar("borda_da_plataforma", new SlabBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F, 6.0F)));
	public static final Block LUMINARIA_DE_TETO = registrar("luminaria_de_teto", new LuminariaDeTeto(BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(1.0F, 3.0F).sound(SoundType.LANTERN).noCollission().noOcclusion()));
	public static final Block PLACA_DO_METRO = registrar("placa_do_metro", new Letreiro(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLUE).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA))));

	private BlocosDoMetro() {
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod (depois dos BlocosRuinas): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(AZULEJO, ADUELA, BORDA_DA_PLATAFORMA, LUMINARIA_DE_TETO, PLACA_DO_METRO);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
