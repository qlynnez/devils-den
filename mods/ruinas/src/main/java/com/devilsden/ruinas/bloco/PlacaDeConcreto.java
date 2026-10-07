package com.devilsden.ruinas.bloco;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * A PLACA DE CONCRETO da pista e do pátio do aeroporto (M4A1d): o concreto claro de agregado fino com a JUNTA (a linha
 * escura do selante) na borda norte (a junta X: uma linha ao longo de X), na borda oeste (a junta Z: ao longo de Z), nas
 * duas ou em nenhuma. A planta põe a junta a cada 5 blocos nos dois sentidos da pista: placas de 5 × 5 com 4 modelos.
 */
public class PlacaDeConcreto extends Block {
	public enum Junta implements StringRepresentable {
		NENHUMA("nenhuma"), X("x"), Z("z"), XZ("xz");

		private final String nome;

		Junta(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}

		/** A junta pelos bits da planta (PlantaDoAeroporto.Superficie: 1 a de X, 2 a de Z). */
		public static Junta deBits(int bits) {
			return values()[bits & 3];
		}
	}

	public static final EnumProperty<Junta> JUNTA = EnumProperty.create("junta", Junta.class);

	public PlacaDeConcreto(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(JUNTA, Junta.NENHUMA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(JUNTA);
	}

	@Override
	public BlockState rotate(BlockState estado, Rotation rotacao) {
		if (rotacao == Rotation.CLOCKWISE_90 || rotacao == Rotation.COUNTERCLOCKWISE_90) {
			Junta j = estado.getValue(JUNTA);
			return estado.setValue(JUNTA, j == Junta.X ? Junta.Z : j == Junta.Z ? Junta.X : j);
		}
		return estado;
	}
}
