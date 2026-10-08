package com.devilsden.carros.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O bloco do meio do carro (M4a): guarda a ficha (CarroBlockEntity) e é por ele que o cliente desenha o
 * carro inteiro (CarroRenderer); a colisão dele é a de um pedaço (ALTURA, em oitavos). Quebrar o carro
 * tira todos os pedaços.
 */
public class BlocoCarro extends BaseEntityBlock {
	private static final VoxelShape[] FORMAS = new VoxelShape[9];

	static {
		for (int i = 1; i <= 8; i++) {
			FORMAS[i] = Block.box(0, 0, 0, 16, i * 2, 16);
		}
	}

	public BlocoCarro(Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(ParteDoCarro.ALTURA, 8));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ParteDoCarro.ALTURA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter level, BlockPos pos, CollisionContext contexto) {
		return FORMAS[estado.getValue(ParteDoCarro.ALTURA)];
	}

	@Override
	public RenderShape getRenderShape(BlockState estado) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return new CarroBlockEntity(pos, estado);
	}

	@Override
	public void onRemove(BlockState estado, Level level, BlockPos pos, BlockState novo, boolean movido) {
		if (!level.isClientSide && !novo.is(this) && level.getBlockEntity(pos) instanceof CarroBlockEntity be) {
			ParteDoCarro.desmontar(level, be.carro(), pos, be.ordem());
		}
		super.onRemove(estado, level, pos, novo, movido);
	}
}
