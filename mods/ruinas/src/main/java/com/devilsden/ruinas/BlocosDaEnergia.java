package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.ruinas.bloco.Cruzeta;
import com.devilsden.ruinas.bloco.FiosBlockEntity;
import com.devilsden.ruinas.bloco.IsoladorDoPoste;
import com.devilsden.ruinas.bloco.PecaVirada;
import com.devilsden.ruinas.bloco.PosteDeMadeira;
import com.devilsden.ruinas.bloco.PosteTorto;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * Os blocos da ENERGIA (a atualização de variação, a frente 1E, 17/10/2026; os ids reservados no plano da variação, §9.1): o POSTE DE
 * MADEIRA (o tronco em pé, o toco e o deitado) e o alto dele dobrado (o POSTE DE MADEIRA TORTO, o inclinado e o batido, no molde do
 * PosteTorto de metal), a CRUZETA (o meio e as pontas, com os isoladores), o ISOLADOR do poste de metal da rede, a VIGA DIAGONAL dos braços
 * da torre de alta tensão (a viga girada 45 graus) e a PONTA DA TORRE (o mastro do para-raios); e o block entity dos FIOS (FiosBlockEntity:
 * o isolador, o meio da cruzeta, o toco de madeira e a ponta da torre). As texturas e os JSON saem do lab/gera_energia.py. Sem palavra,
 * sem pictograma; a madeira não pega fogo da lava.
 */
public final class BlocosDaEnergia {
	public static final Block POSTE_DE_MADEIRA = registrar("poste_de_madeira", new PosteDeMadeira(madeira()));
	public static final Block POSTE_DE_MADEIRA_TORTO = registrar("poste_de_madeira_torto", new PosteTorto(madeira()));
	public static final Block CRUZETA = registrar("cruzeta", new Cruzeta(madeira()));
	public static final Block ISOLADOR_DO_POSTE = registrar("isolador_do_poste", new IsoladorDoPoste(metal(),
			Shapes.or(Block.box(6, 0, 6, 10, 3, 10), Block.box(7, 3, 2, 9, 5, 14), Block.box(6.5, 5, 2.5, 9.5, 9, 5.5), Block.box(6.5, 5, 10.5, 9.5, 9, 13.5))));
	public static final Block VIGA_DIAGONAL = registrar("viga_diagonal", new PecaVirada(metal().strength(3.0F, 6.0F), Block.box(4, 6, 4, 12, 10, 12)));
	public static final Block PONTA_DA_TORRE = registrar("ponta_da_torre", new IsoladorDoPoste(metal().strength(3.0F, 6.0F),
			Shapes.or(Block.box(6, 0, 6, 10, 12, 10), Block.box(7, 12, 7, 9, 16, 9))));

	/** Os fios (o pé de cada um: o isolador, o meio da cruzeta, o toco de madeira e a ponta da torre). */
	public static final BlockEntityType<FiosBlockEntity> TIPO_FIOS = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, DevilsDenRuinas.id("fios"),
			BlockEntityType.Builder.of(FiosBlockEntity::new, ISOLADOR_DO_POSTE, CRUZETA, POSTE_DE_MADEIRA, PONTA_DA_TORRE).build(null));

	private BlocosDaEnergia() {
	}

	private static BlockBehaviour.Properties madeira() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion();
	}

	private static BlockBehaviour.Properties metal() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2.0F, 6.0F).sound(SoundType.METAL)
				.noOcclusion();
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/**
	 * O que a rede pôs em pé ou deitado na beira da estrada (a Estrada.daEstrada: não é chão, e o corte e o vizinho gerado depois não tiram):
	 * o poste de madeira, o alto torto, a cruzeta e o isolador.
	 */
	public static boolean daEstrada(BlockState s) {
		return s.is(POSTE_DE_MADEIRA) || s.is(POSTE_DE_MADEIRA_TORTO) || s.is(CRUZETA) || s.is(ISOLADOR_DO_POSTE);
	}

	/** Chamado no início do mod (o DevilsDenRuinas): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(POSTE_DE_MADEIRA, POSTE_DE_MADEIRA_TORTO, CRUZETA, ISOLADOR_DO_POSTE, VIGA_DIAGONAL, PONTA_DA_TORRE);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
