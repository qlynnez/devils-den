package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.BancaDaFeira;
import com.devilsden.ruinas.bloco.CaixaEletronico;
import com.devilsden.ruinas.bloco.ColunaDoElevador;
import com.devilsden.ruinas.bloco.LonaDaFeira;
import com.devilsden.ruinas.bloco.PecaVirada;
import com.devilsden.ruinas.bloco.PortaDoCofre;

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

/**
 * Os blocos do COMÉRCIO das cidades (a ressalva 5 do dono, 16/10/2026: "bancos e oficinas mecânicas nas cidades" e as "feirinhas"; numa
 * classe à parte, como os da polícia e os militares; proposta do agente):
 * - o banco: o CAIXA ELETRÔNICO arrombado, a PORTA DO COFRE redonda (2 × 2) e as GAVETAS DO COFRE abertas e vazias;
 * - a oficina: a COLUNA DO ELEVADOR de carro e a PORTA DE AÇO AMASSADA (o portão de enrolar torto e furado, um painel como a porta de aço);
 * - a feira: a BANCA de caixotes e a LONA DA FEIRA desbotada da barraca (não é a Lona das barracas dos soldados, dos BlocosMilitares).
 * As texturas 16 x 16 e os JSON saem do lab/gera_comercio.py. Sem palavra, sem logo; nada é comida de verdade.
 */
public final class BlocosDoComercio {
	public static final Block CAIXA_ELETRONICO = registrar("caixa_eletronico", new CaixaEletronico(BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(4.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).noOcclusion()));
	public static final Block PORTA_DO_COFRE = registrar("porta_do_cofre", new PortaDoCofre(BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(10.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK).noOcclusion()));
	public static final Block GAVETAS_DO_COFRE = registrar("gavetas_do_cofre", new PecaVirada(BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)), Block.box(0, 0, 0, 16, 16, 16)));
	public static final Block COLUNA_DO_ELEVADOR = registrar("coluna_do_elevador", new ColunaDoElevador(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_RED).requiresCorrectToolForDrops().strength(4.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion()));
	public static final Block PORTA_DE_ACO_AMASSADA = registrar("porta_de_aco_amassada", new IronBarsBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion()));
	public static final Block BANCA_DA_FEIRA = registrar("banca_da_feira", new BancaDaFeira(BlockBehaviour.Properties.of()
			.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(1.0F, 2.0F).sound(SoundType.WOOD).noOcclusion()
			.ignitedByLava()));
	public static final Block LONA_DA_FEIRA = registrar("lona_da_feira", new LonaDaFeira(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL)
			.strength(0.3F).sound(SoundType.WOOL).noOcclusion().ignitedByLava()));

	private BlocosDoComercio() {
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod (depois dos blocos militares): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(CAIXA_ELETRONICO, PORTA_DO_COFRE, GAVETAS_DO_COFRE, COLUNA_DO_ELEVADOR, PORTA_DE_ACO_AMASSADA, BANCA_DA_FEIRA,
				LONA_DA_FEIRA);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
