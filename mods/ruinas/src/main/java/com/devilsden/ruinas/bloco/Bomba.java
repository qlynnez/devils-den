package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

/**
 * A bomba de combustível do posto (M3c2), seca e enferrujada: dois blocos de altura, como a porta do
 * jogo. Embaixo, o corpo com o bico; em cima, o mostrador e a placa da bandeira. Uma metade não fica
 * sem a outra (quebrou uma, a outra cai junto) e o item sai só da de baixo (a tabela de loot).
 * O mesmo jeito da planta alta do jogo (DoublePlantBlock), lido no código do 1.20.1.
 */
public class Bomba extends Letreiro {
	public static final EnumProperty<DoubleBlockHalf> METADE = BlockStateProperties.DOUBLE_BLOCK_HALF;
	private static final VoxelShape BAIXO_EM_X = Block.box(3.0, 0.0, 5.0, 13.0, 16.0, 11.0);
	private static final VoxelShape BAIXO_EM_Z = Block.box(5.0, 0.0, 3.0, 11.0, 16.0, 13.0);
	private static final VoxelShape CIMA_EM_X = Block.box(2.0, 0.0, 4.0, 14.0, 13.0, 12.0);
	private static final VoxelShape CIMA_EM_Z = Block.box(4.0, 0.0, 2.0, 12.0, 13.0, 14.0);

	public Bomba(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(METADE, DoubleBlockHalf.LOWER));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, METADE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		// o mostrador olha para o facing: a bomba é larga de um lado ao outro dele
		boolean emX = estado.getValue(FACING).getAxis() == Direction.Axis.Z;
		if (estado.getValue(METADE) == DoubleBlockHalf.LOWER) {
			return emX ? BAIXO_EM_X : BAIXO_EM_Z;
		}
		return emX ? CIMA_EM_X : CIMA_EM_Z;
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		BlockPos pos = contexto.getClickedPos();
		Level level = contexto.getLevel();
		if (pos.getY() >= level.getMaxBuildHeight() - 1 || !level.getBlockState(pos.above()).canBeReplaced(contexto)) {
			return null;
		}
		return super.getStateForPlacement(contexto);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState estado, @Nullable LivingEntity quem, ItemStack item) {
		level.setBlock(pos.above(), estado.setValue(METADE, DoubleBlockHalf.UPPER), 3);
	}

	@Override
	public BlockState updateShape(BlockState estado, Direction direcao, BlockState vizinho, LevelAccessor level, BlockPos pos,
			BlockPos posVizinho) {
		DoubleBlockHalf metade = estado.getValue(METADE);
		boolean aOutraMetade = direcao.getAxis() == Direction.Axis.Y && (metade == DoubleBlockHalf.LOWER) == (direcao == Direction.UP);
		if (aOutraMetade && !(vizinho.is(this) && vizinho.getValue(METADE) != metade)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(estado, direcao, vizinho, level, pos, posVizinho);
	}

	/** No criativo, quebrar a metade de cima não pode soltar o item da de baixo. */
	@Override
	public void playerWillDestroy(Level level, BlockPos pos, BlockState estado, Player jogador) {
		if (!level.isClientSide && jogador.isCreative() && estado.getValue(METADE) == DoubleBlockHalf.UPPER) {
			BlockPos baixo = pos.below();
			BlockState debaixo = level.getBlockState(baixo);
			if (debaixo.is(this) && debaixo.getValue(METADE) == DoubleBlockHalf.LOWER) {
				level.setBlock(baixo, Blocks.AIR.defaultBlockState(), 35);
				level.levelEvent(jogador, 2001, baixo, Block.getId(debaixo));
			}
		}
		super.playerWillDestroy(level, pos, estado, jogador);
	}
}
