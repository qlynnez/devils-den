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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O sinal da passagem de nível (o M4A1a): a travessa no mastro com as duas luzes vermelhas, apagadas (não há
 * energia), a viseira em cima de cada uma e o fundo preto atrás. Gira em 16 passos (NoMastro), virado para quem chega.
 * - estado: apagado (as duas lentes inteiras, escuras), quebrado (as duas lentes partidas) ou falta_uma (uma das
 *   caixas de luz caiu).
 * O mesmo nome dos estados da ficha (FichaDaCancela.Sinal): o mastro deitado desenha este bloco.
 */
public class SinalDaFerrovia extends NoMastro {
	public enum Estado implements StringRepresentable {
		APAGADO("apagado"), QUEBRADO("quebrado"), FALTA_UMA("falta_uma");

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
	private static final VoxelShape CONTORNO = Shapes.or(Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0), Block.box(0.0, 2.0, 0.0, 16.0, 12.0, 16.0));

	public SinalDaFerrovia(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(ROTACAO, 0).setValue(ESTADO, Estado.APAGADO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ROTACAO, ESTADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return CONTORNO;
	}
}
