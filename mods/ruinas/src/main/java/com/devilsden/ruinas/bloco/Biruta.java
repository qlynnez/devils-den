package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * A BIRUTA do aeroporto (M4A1d): o pino em cima do poste, o aro e a manga listrada de laranja e branco desbotados, que se
 * afina para o FACING (para onde o "vento" sopra). Rasgada, a ponta foi embora e há furos; sem o pano, só o aro. O desenho
 * passa do bloco (a manga tem 20 px, cerca de 1,25 bloco, e sai 1 bloco inteiro do dela: o modelo não passa de -16); a
 * forma é só o pino, e ninguém tropeça nela.
 */
public class Biruta extends Letreiro {
	public enum Estado implements StringRepresentable {
		INTEIRA("inteira"), RASGADA("rasgada"), SEM_PANO("sem_pano");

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
	private static final VoxelShape PINO = Block.box(6, 0, 6, 10, 12, 10);

	public Biruta(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ESTADO, Estado.INTEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ESTADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return PINO;
	}
}
