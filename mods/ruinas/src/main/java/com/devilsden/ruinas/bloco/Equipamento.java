package com.devilsden.ruinas.bloco;

import java.util.Map;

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
 * Um EQUIPAMENTO DE SOLO do pátio do aeroporto (M4A1d), em blocos: a carreta de bagagem (o estrado com as grades e a barra
 * de reboque para o FACING) e a escada de embarque (o chassi e a escada subindo para trás, até 2 blocos). O estado: inteira
 * ou virada (a carreta de rodas para cima; a escada caída do lado do chassi). Cada um tem o formato inteiro e o virado,
 * desenhados virados para o norte.
 */
public class Equipamento extends Letreiro {
	public enum Estado implements StringRepresentable {
		INTEIRA("inteira"), VIRADA("virada");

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
	private final Map<Direction, VoxelShape> inteira;
	private final Map<Direction, VoxelShape> virada;

	public Equipamento(BlockBehaviour.Properties propriedades, VoxelShape inteira, VoxelShape virada) {
		super(propriedades);
		this.inteira = Formas.nasQuatro(inteira);
		this.virada = Formas.nasQuatro(virada);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ESTADO, Estado.INTEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ESTADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		Direction frente = estado.getValue(FACING);
		return estado.getValue(ESTADO) == Estado.INTEIRA ? this.inteira.get(frente) : this.virada.get(frente);
	}
}
