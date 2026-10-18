package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.ruinas.bloco.Camadas;
import com.devilsden.ruinas.bloco.PortaDoCofre;
import com.devilsden.ruinas.mineradora.PedraDaMina;
import com.devilsden.ruinas.mineradora.PoDePedra;
import com.devilsden.ruinas.mineradora.TrechoDeCorreia;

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
 * Os blocos da MINERADORA (a decoração parte 3, a frente 1M, 18/10/2026; os ids reservados no plano-onda1): a ROCHA DA CAVA nas três pedras
 * (cava_granito, cava_basalto e cava_calcario: o lado com as meias-canas dos furos de desmonte, os sulcos de cima a baixo, e o escorrido; o
 * topo liso), o PÓ DE PEDRA (em camadas de 2 px, como o cascalho das Ruínas: a pilha cônica sem degrau), o RACHÃO (as pedras de 5 a 8 px com
 * as sombras entre elas; o pó e o rachão na cor da rocha da mina, a propriedade PedraDaMina.ROCHA: "as 3 cores de rocha" das pilhas, a lista
 * 3.7), o VOLANTE DO BRITADOR (o disco de ferro com os raios, 2 × 2 blocos nas 4 partes, no molde da porta do cofre), o
 * TRECHO DE CORREIA (TrechoDeCorreia: a plana e a inclinada, os estados) e o MINÉRIO DE FERRO EMPOBRECIDO do dono (18/10/2026: "a textura de
 * ferro é reduzida, representando pouca quantidade de ferro na pedra"; só nas bancadas, nas pilhas e na carga da gôndola; nunca gerado solto
 * no subsolo). As texturas e os JSON saem do lab/gera_mineradora.py. Sem palavra, sem marca.
 */
public final class BlocosDaMineradora {
	public static final Block CAVA_GRANITO = registrar("cava_granito", new Block(rocha(MapColor.STONE)));
	public static final Block CAVA_BASALTO = registrar("cava_basalto", new Block(rocha(MapColor.DEEPSLATE)));
	public static final Block CAVA_CALCARIO = registrar("cava_calcario", new Block(rocha(MapColor.SAND)));
	public static final Block PO_DE_PEDRA = registrar("po_de_pedra", new PoDePedra(Camadas.propriedades(MapColor.SAND)));
	public static final Block RACHAO = registrar("rachao", new PedraDaMina(rocha(MapColor.STONE).strength(1.2F, 6.0F)));
	public static final Block VOLANTE_DO_BRITADOR = registrar("volante_do_britador", new PortaDoCofre(metal().noOcclusion()));
	public static final Block TRECHO_DE_CORREIA = registrar("trecho_de_correia", new TrechoDeCorreia(metal().strength(2.5F, 6.0F).noOcclusion()));
	public static final Block MINERIO_DE_FERRO_EMPOBRECIDO = registrar("minerio_de_ferro_empobrecido", new Block(rocha(MapColor.RAW_IRON)
			.strength(2.0F, 6.0F)));

	private BlocosDaMineradora() {
	}

	private static BlockBehaviour.Properties rocha(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
				.sound(SoundType.STONE);
	}

	private static BlockBehaviour.Properties metal() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SoundType.METAL);
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** A rocha da cava pelo índice da Mineradoras (0 o granito, 1 o basalto, 2 o calcário). */
	public static Block rochaDaCava(int rocha) {
		return switch (rocha) {
			case 1 -> CAVA_BASALTO;
			case 2 -> CAVA_CALCARIO;
			default -> CAVA_GRANITO;
		};
	}

	/** Chamado no início do mod: carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(CAVA_GRANITO, CAVA_BASALTO, CAVA_CALCARIO, PO_DE_PEDRA, RACHAO, VOLANTE_DO_BRITADOR, TRECHO_DE_CORREIA,
				MINERIO_DE_FERRO_EMPOBRECIDO);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
