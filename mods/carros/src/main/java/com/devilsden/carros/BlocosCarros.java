package com.devilsden.carros;

import com.devilsden.carros.bloco.BlocoCarro;
import com.devilsden.carros.bloco.BlocoMiudo;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.carros.bloco.ParteDoCarro;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Os blocos dos carros (M4a): o do meio (CARRO, com a ficha e o desenho) e os pedaços (PARTE, só a
 * colisão). Duros como metal (pedem picareta). Não têm item: o carro nasce com o mundo.
 */
public final class BlocosCarros {
	public static final Block CARRO = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("carro"), new BlocoCarro(propriedades()));
	public static final Block PARTE = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("parte_do_carro"),
			new ParteDoCarro(propriedades()));
	public static final BlockEntityType<CarroBlockEntity> TIPO_CARRO = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
			DevilsDenCarros.id("carro"), BlockEntityType.Builder.of(CarroBlockEntity::new, CARRO).build(null));
	/**
	 * Os BLOCOS MIÚDOS dos destroços de avião (M4A2e2, 08/10/2026; BlocoMiudo, lab/gera_destrocos.py): a mala (deitada, de pé, aberta;
	 * sai com a mão) e a chapa retorcida (dobrada, enrolada, rasgada; picareta). O Avioes os espalha em volta do avião partido e do
	 * destroçado, por último no chunk (Estacionar). Sem item, como os de cima.
	 */
	public static final BlocoMiudo MALA = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("mala"),
			new BlocoMiudo(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.4F).sound(SoundType.WOOL).noOcclusion(),
					Block.box(2.5, 0, 3.7, 13.5, 4, 11.5), Block.box(2.5, 0, 6, 13.5, 8, 10), Block.box(1.5, 0, 1.5, 15.5, 2.6, 15.8)));
	public static final BlocoMiudo CHAPA_RETORCIDA = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("chapa_retorcida"),
			new BlocoMiudo(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F, 3.0F).requiresCorrectToolForDrops()
					.sound(SoundType.METAL).noOcclusion(), Block.box(1, 0, 2, 15, 3, 15), Block.box(2, 0, 3, 14, 7, 12),
					Block.box(1, 0, 1, 15, 2.5, 15)));

	private BlocosCarros() {
	}

	private static BlockBehaviour.Properties propriedades() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(5.0F, 6.0F).requiresCorrectToolForDrops()
				.sound(SoundType.METAL).noOcclusion();
	}

	/** Carrega a classe (os campos acima registram os blocos). */
	public static void iniciar() {
	}
}
