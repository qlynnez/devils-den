package com.devilsden.carros;

import com.devilsden.carros.bloco.BlocoCarro;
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
