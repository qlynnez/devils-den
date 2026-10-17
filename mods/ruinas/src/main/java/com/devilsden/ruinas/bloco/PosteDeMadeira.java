package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O POSTE DE MADEIRA da rede da rodovia (a atualização de variação, a frente 1E, 17/10/2026): o tronco de eucalipto tratado de 6 pixels,
 * cinza do sol, com as rachaduras ao comprido. Em pé (eixo Y) é o poste (RETO) ou o toco com as lascas (TOCO); deitado (X ou Z), o poste
 * caído. O toco guarda os fios do poste derrubado (os fios no chão da sequência derrubada: FiosBlockEntity), só ele. Sem fogo: não pega
 * com a lava (o raio não acende uma fila de postes).
 */
public class PosteDeMadeira extends RotatedPillarBlock implements EntityBlock {
	/** A forma do pedaço: o tronco inteiro ou o toco partido (as lascas em cima). */
	public enum Forma implements StringRepresentable {
		RETO("reto"), TOCO("toco");

		private final String nome;

		Forma(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Forma> FORMA = EnumProperty.create("forma", Forma.class);
	private static final VoxelShape EM_PE = Block.box(5, 0, 5, 11, 16, 11);
	private static final VoxelShape TOCO = Block.box(5, 0, 5, 11, 13, 11);
	private static final VoxelShape AO_LONGO_DE_X = Block.box(0, 0, 5, 16, 6, 11);
	private static final VoxelShape AO_LONGO_DE_Z = Block.box(5, 0, 0, 11, 6, 16);

	public PosteDeMadeira(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.defaultBlockState().setValue(FORMA, Forma.RETO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FORMA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return switch (estado.getValue(AXIS)) {
			case X -> AO_LONGO_DE_X;
			case Z -> AO_LONGO_DE_Z;
			default -> estado.getValue(FORMA) == Forma.TOCO ? TOCO : EM_PE;
		};
	}

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return false;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return estado.getValue(FORMA) == Forma.TOCO ? new FiosBlockEntity(pos, estado) : null;
	}
}
