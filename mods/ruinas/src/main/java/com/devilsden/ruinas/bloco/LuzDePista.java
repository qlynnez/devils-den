package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A LUZ DE BORDA da pista (e a das luzes de aproximação, em cima do mastro) do aeroporto (M4A1d): a base de metal e a
 * lente, apagada (não há energia); quebrada, a lente estilhaçada.
 */
public class LuzDePista extends Block {
	public enum Estado implements StringRepresentable {
		INTEIRA("inteira"), QUEBRADA("quebrada");

		private final String nome;

		Estado(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Estado> ESTADO = EnumProperty.create("estado", Estado.class);
	private static final VoxelShape FORMATO = Block.box(5, 0, 5, 11, 5, 11);

	public LuzDePista(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(ESTADO, Estado.INTEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ESTADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMATO;
	}
}
