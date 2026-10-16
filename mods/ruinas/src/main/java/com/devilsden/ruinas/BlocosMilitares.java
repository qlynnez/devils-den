package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.ruinas.bloco.Lona;
import com.devilsden.ruinas.bloco.PecaVirada;
import com.devilsden.ruinas.bloco.Vara;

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
 * Os blocos das bases militares e dos bloqueios das rodovias (16/10/2026; numa classe à parte, como os da polícia; proposta do agente):
 * os SACOS DE AREIA, a parede de sacos em três fiadas desencontradas, ao longo de x quando a frente é o norte (a PecaVirada, como a
 * barreira de concreto). A concertina, o holofote e a barreira de concreto são os da polícia (BlocosDaPolicia).
 * <p>
 * ⛑ 17/10/2026 (a ressalva do dono: "senti a falta da adição de algumas tendas improvisadas dos soldados, onde apenas colocar um veículo
 * blindado estacionado deu a impressão de ser muito superficial"): O ACAMPAMENTO dos soldados, nos bloqueios e nas bases: a LONA das
 * barracas (verde-oliva e areia; a rampa, a rasgada e a parede: Lona), a VARA da estrutura (Vara), o CATRE, a MESA DOBRÁVEL, os GALÕES,
 * a CAIXA MILITAR, o VARAL com os panos e o LIXO do acampamento (as PecaVirada). As texturas e os JSON saem do lab/gera_militar.py. Sem
 * palavra, sem insígnia, sem estêncil.
 */
public final class BlocosMilitares {
	public static final Block SACOS_DE_AREIA = registrar("sacos_de_areia", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.SAND)
			.strength(1.2F, 4.0F).sound(SoundType.WOOL).noOcclusion(), Block.box(0, 0, 2, 16, 16, 14)));
	// o acampamento (17/10/2026)
	public static final Block LONA_VERDE = registrar("lona_verde", new Lona(lona(MapColor.COLOR_GREEN)));
	public static final Block LONA_AREIA = registrar("lona_areia", new Lona(lona(MapColor.SAND)));
	public static final Block VARA = registrar("vara", new Vara(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.8F)
			.sound(SoundType.WOOD).noOcclusion()));
	public static final Block CATRE = registrar("catre", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
			.strength(0.6F).sound(SoundType.WOOL).noOcclusion(), Block.box(0, 0, 2, 16, 6.5, 14)));
	public static final Block MESA_DOBRAVEL = registrar("mesa_dobravel", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
			.strength(0.8F).sound(SoundType.WOOD).noOcclusion(), Block.box(0, 0, 1, 16, 13.5, 15)));
	public static final Block GALOES = registrar("galoes", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
			.strength(1.0F).sound(SoundType.METAL).noOcclusion(), Block.box(2, 0, 2, 14, 10.5, 13)));
	public static final Block CAIXA_MILITAR = registrar("caixa_militar", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
			.strength(1.5F).sound(SoundType.WOOD).noOcclusion(), Block.box(0, 0, 2.5, 16, 9, 13.5)));
	public static final Block VARAL = registrar("varal", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.2F)
			.sound(SoundType.WOOL).noOcclusion().noCollission(), Block.box(0, 7, 7, 16, 14, 9)));
	public static final Block LIXO_DE_ACAMPAMENTO = registrar("lixo_de_acampamento", new PecaVirada(BlockBehaviour.Properties.of()
			.mapColor(MapColor.DIRT).strength(0.1F).sound(SoundType.GRAVEL).noOcclusion().noCollission(), Block.box(0, 0, 0, 16, 2, 16)));

	private BlocosMilitares() {
	}

	private static BlockBehaviour.Properties lona(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).strength(0.5F).sound(SoundType.WOOL).noOcclusion();
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod (depois dos blocos da polícia): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(SACOS_DE_AREIA, LONA_VERDE, LONA_AREIA, VARA, CATRE, MESA_DOBRAVEL, GALOES, CAIXA_MILITAR, VARAL, LIXO_DE_ACAMPAMENTO);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
