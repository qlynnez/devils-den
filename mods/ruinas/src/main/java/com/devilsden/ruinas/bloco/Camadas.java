package com.devilsden.ruinas.bloco;

import com.devilsden.ruinas.estrada.GeometriaDoTrilho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O LASTRO (a brita da via) e o CASCALHO (a berma), M4A1a: de 2 em 2 px, como a neve (SnowLayerBlock), mas FIRME: a
 * colisão é a camada inteira (a neve tira uma), e o bloco é chão para a Estrada (forceSolidOn: blocksMotion é true em
 * todas as camadas). É o que deixa a ferrovia subir 2 px a cada 5 blocos na rampa de 1 em 40, em vez do degrau de meio
 * bloco da laje. Com 8 camadas, é o bloco cheio (o estado padrão, o que a geração põe embaixo da via). Na mão, como a
 * neve: cada uso põe uma camada em cima da outra.
 */
public class Camadas extends Block {
	public static final IntegerProperty CAMADAS = IntegerProperty.create("camadas", 1, 8);
	private static final VoxelShape[] FORMA = new VoxelShape[9];

	static {
		for (int n = 1; n <= 8; n++) {
			FORMA[n] = Block.box(0.0, 0.0, 0.0, 16.0, GeometriaDoTrilho.alturaDasCamadas(n), 16.0);
		}
	}

	public Camadas(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(CAMADAS, 8));
	}

	/** A brita solta: pá, som de cascalho, firme como chão. */
	public static BlockBehaviour.Properties propriedades(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).instrument(NoteBlockInstrument.BASEDRUM).strength(0.8F, 3.0F).sound(SoundType.GRAVEL)
				.forceSolidOn();
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CAMADAS);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMA[estado.getValue(CAMADAS)];
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMA[estado.getValue(CAMADAS)];
	}

	@Override
	public VoxelShape getBlockSupportShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return FORMA[estado.getValue(CAMADAS)];
	}

	@Override
	public VoxelShape getVisualShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMA[estado.getValue(CAMADAS)];
	}

	@Override
	public boolean useShapeForLightOcclusion(BlockState estado) {
		return true;
	}

	@Override
	public float getShadeBrightness(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return estado.getValue(CAMADAS) == 8 ? 0.2F : 1.0F;
	}

	/** Só o mesmo bloco na mão, por cima, completa as camadas (nada mais substitui o lastro). */
	@Override
	public boolean canBeReplaced(BlockState estado, BlockPlaceContext contexto) {
		if (estado.getValue(CAMADAS) >= 8 || !contexto.getItemInHand().is(this.asItem())) {
			return false;
		}
		return !contexto.replacingClickedOnBlock() || contexto.getClickedFace() == Direction.UP;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		BlockState ali = contexto.getLevel().getBlockState(contexto.getClickedPos());
		if (ali.is(this)) {
			return ali.setValue(CAMADAS, Math.min(8, ali.getValue(CAMADAS) + 1));
		}
		return this.defaultBlockState().setValue(CAMADAS, 1);
	}
}
