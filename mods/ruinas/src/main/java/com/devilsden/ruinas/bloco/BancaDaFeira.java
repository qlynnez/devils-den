package com.devilsden.ruinas.bloco;

import java.util.EnumMap;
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
 * A BANCA DE CAIXOTES da feirinha (a ressalva 5 do dono, 17/10/2026: "as feirinhas, onde geralmente são vendidas frutas, comida"; proposta
 * do agente): a mesa de tábuas sobre os cavaletes com os caixotes de madeira em cima, de frente (FACING) para o corredor. A FORMA: PODRE (os
 * caixotes com as frutas apodrecidas, as manchas escuras e o mofo), SECA (as frutas secas e murchas), VAZIA (só os caixotes), BALANCA (a
 * balança de pratos e um caixote), TOMBADA (a mesa caída de lado, os caixotes virados no chão) e CHAO (os caixotes empilhados no chão, um
 * virado, o resto de comida esparramado). Só desenho: nada é comida de verdade (sem comida nova jogável por enquanto). Os modelos e as
 * texturas saem do lab/gera_comercio.py.
 */
public class BancaDaFeira extends Letreiro {
	public enum Forma implements StringRepresentable {
		PODRE("podre", 15), SECA("seca", 14), VAZIA("vazia", 15), BALANCA("balanca", 15), TOMBADA("tombada", 8), CHAO("chao", 9);

		private final String nome;
		/** A altura do formato (px). */
		public final double altura;

		Forma(String nome, double altura) {
			this.nome = nome;
			this.altura = altura;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}

		/** A forma da mesa de pé (as que a Construcao sorteia pela posição). */
		public boolean dePe() {
			return this != TOMBADA && this != CHAO;
		}
	}

	public static final EnumProperty<Forma> FORMA = EnumProperty.create("forma", Forma.class);
	@SuppressWarnings("unchecked")
	private static final Map<Direction, VoxelShape>[] FORMATOS = new Map[Forma.values().length];

	static {
		for (Forma f : Forma.values()) {
			VoxelShape norte = f.dePe() ? Block.box(0, 0, 2, 16, f.altura, 15) : Block.box(1, 0, 1, 15, f.altura, 15);
			Map<Direction, VoxelShape> m = new EnumMap<>(Direction.class);
			m.putAll(Formas.nasQuatro(norte));
			FORMATOS[f.ordinal()] = m;
		}
	}

	public BancaDaFeira(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FORMA, Forma.PODRE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, FORMA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMATOS[estado.getValue(FORMA).ordinal()].get(estado.getValue(FACING));
	}
}
