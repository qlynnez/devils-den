package com.devilsden.terra;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Os blocos de base do mundo do Devils Den. O comportamento vem das tags (data/minecraft/tags):
 * a areia queimada é da família "sand" (cai, as cavernas cavam, o arbusto morto nasce nela, vira
 * vidro no forno); o tronco é "logs" e as tábuas são "planks", então todas as receitas de madeira
 * do jogo funcionam com elas (gravetos, bancada, baú, ferramentas, carvão).
 */
public final class BlocosTerra {
	/** Areia escura, queimada pela explosão nuclear. Mesma dureza e som da areia comum. */
	public static final Block AREIA_QUEIMADA = registrar("areia_queimada", new SandBlock(0x7D6E5A,
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)));

	/**
	 * Rocha destruída: parece granito, porém mais cinza (pedido do dono, 03/10/2026), para o ermo não
	 * repetir tanto o pedregulho. Dura como pedra e precisa de picareta. Serve no lugar do pedregulho
	 * em fornalha e ferramentas de pedra (tags stone_crafting_materials e stone_tool_materials).
	 */
	public static final Block ROCHA_DESTRUIDA = registrar("rocha_destruida", new Block(
			BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)));

	/** Tronco de árvore morta e seca, sem folhas. */
	public static final Block TRONCO_MORTO = registrar("tronco_morto", Blocks.log(MapColor.COLOR_GRAY, MapColor.TERRACOTTA_GRAY));

	/** Tábuas da madeira morta: o tronco na bancada vira 4 destas. */
	public static final Block TABUAS_MORTAS = registrar("tabuas_mortas", new Block(
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()));

	/**
	 * A OBSIDIANA DOS BOSSES (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 2.1): a única moldura que acende o portal
	 * do Nether num mundo do Devils Den (o {@link PortalDosBosses}). As propriedades da obsidiana do jogo ({@code Blocks.OBSIDIAN}: o preto
	 * do mapa, o bumbo, a ferramenta certa, a dureza 50 e a resistência 1.200) mais o {@code PushReaction.BLOCK}: a do jogo não se move por
	 * uma lista FIXA do {@code PistonBaseBlock.isPushable}, que não pega a nossa. Quebra com qualquer picareta (a tag mineable/pickaxe, sem
	 * o needs_diamond_tool: não existe picareta de diamante no jogo hoje) e cai ela mesma. O item não queima na lava nem no fogo. Sem luz.
	 * Fora das abas do criativo: a fonte de jogo é o boss (os bosses vêm depois); os testes usam o /dd portal dar ou o /give.
	 */
	public static final Block OBSIDIANA_DOS_BOSSES = registrarComItem("obsidiana_dos_bosses", new Block(
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM)
					.requiresCorrectToolForDrops().strength(50.0F, 1200.0F).pushReaction(PushReaction.BLOCK)),
			new Item.Properties().fireResistant());

	private BlocosTerra() {
	}

	private static Block registrarComItem(String nome, Block bloco, Item.Properties propriedadesDoItem) {
		ResourceLocation id = DevilsDenTerra.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, propriedadesDoItem));
		return bloco;
	}

	private static Block registrar(String nome, Block bloco) {
		return registrarComItem(nome, bloco, new Item.Properties());
	}

	/** Chamado no início do mod: carrega a classe (registrando os blocos) e liga o resto. */
	public static void iniciar() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(aba -> {
			aba.accept(AREIA_QUEIMADA);
			aba.accept(ROCHA_DESTRUIDA);
			aba.accept(TRONCO_MORTO);
		});
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> {
			aba.accept(ROCHA_DESTRUIDA);
			aba.accept(TRONCO_MORTO);
			aba.accept(TABUAS_MORTAS);
		});
		// Madeira queima, como a do jogo (os mesmos números do carvalho).
		FlammableBlockRegistry.getDefaultInstance().add(TRONCO_MORTO, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(TABUAS_MORTAS, 5, 20);
	}
}
