package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.Cacamba;
import com.devilsden.ruinas.bloco.Lixeira;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Os blocos da COLETA DO LIXO (a atualização de variação, a frente 1L, 17/10/2026; os ids reservados no plano da variação §9.1): as três
 * LIXEIRAS de metal na frente das casas (a suspensa, a de grade e a com tampa: Lixeira) e a CAÇAMBA verde do comércio (a plástica de 1.000 L:
 * Cacamba). O plano de onde cada uma fica é o PontosDeColeta; quem as põe no chunk, o ColetaNoChunk. As texturas e os JSON saem do
 * lab/gera_coleta.py. A lixeira de muro e a caçamba metálica ficam reservadas (lixeira_de_muro, cacamba_de_lixo_metalica): fora desta
 * rodada (o corte do plano §5.3).
 */
public final class BlocosDaColeta {
	public static final Block LIXEIRA_SUSPENSA = registrar("lixeira_suspensa", new Lixeira(ferro()));
	public static final Block LIXEIRA_DE_GRADE = registrar("lixeira_de_grade", new Lixeira(ferro().sound(SonsDosMateriais.tipo(Material.GRADE))));
	public static final Block LIXEIRA_COM_TAMPA = registrar("lixeira_com_tampa", new Lixeira(ferro()));
	public static final Block CACAMBA_DE_LIXO = registrar("cacamba_de_lixo", new Cacamba(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
			.strength(1.5F, 3.0F).sound(SonsDosMateriais.tipo(Material.PLASTICO)).noOcclusion()));
	/** As lixeiras na ordem do modelo do PontosDeColeta (0 a suspensa, 1 a de grade, 2 a com tampa). */
	public static final List<Block> LIXEIRAS = List.of(LIXEIRA_SUSPENSA, LIXEIRA_DE_GRADE, LIXEIRA_COM_TAMPA);

	private BlocosDaColeta() {
	}

	private static BlockBehaviour.Properties ferro() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F, 4.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion();
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod: carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(LIXEIRA_SUSPENSA, LIXEIRA_DE_GRADE, LIXEIRA_COM_TAMPA, CACAMBA_DE_LIXO);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
