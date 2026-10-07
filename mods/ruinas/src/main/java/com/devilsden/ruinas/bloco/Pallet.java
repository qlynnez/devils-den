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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O PALLET de madeira (o ajuste do M4A1, 07/10/2026; o dono: "os blocos de pallet [...] ligados à logística"): 1 x 0,75 m (16 x
 * 12 px, o comprido para a FACING) e 0,16 m de alto (2,5 px: as tábuas de baixo, os tocos, as travessas e as tábuas de cima). A
 * FORMA: o vazio, o quebrado (as tábuas que faltam, um toco partido, uma tábua solta), a pilha de 2 a 6 vazios (cada um um pouco
 * fora do de baixo), o carregado com as caixas de papelão, com os sacos, com o fardo embrulhado no filme ou com as caixas caídas
 * (sem palavra, sem marca). Com LAJE, o bloco desenha a meia laje de concreto embaixo e o pallet em cima dela (o pallet no cais
 * do armazém, no lugar da laje). O formato da colisão segue a forma. Os modelos saem do lab/gera_galpoes.py; as texturas, do
 * lab/gera_texturas.py ("a logística").
 */
public class Pallet extends Letreiro {
	/** A forma (a Logistica.Forma das Ruínas tem a mesma lista, na mesma ordem). */
	public enum Forma implements StringRepresentable {
		VAZIO("vazio", 2.5), QUEBRADO("quebrado", 2.5), PILHA_2("pilha_2", 5), PILHA_3("pilha_3", 7.5), PILHA_4("pilha_4", 10), PILHA_5("pilha_5", 12.5),
		PILHA_6("pilha_6", 15), CAIXAS("caixas", 12.5), SACOS("sacos", 9.5), FARDO("fardo", 13.5), CAIXAS_CAIDAS("caixas_caidas", 7.5);

		private final String nome;
		/** A altura do formato (px, acima do pé do pallet). */
		public final double altura;

		Forma(String nome, double altura) {
			this.nome = nome;
			this.altura = altura;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Forma> FORMA = EnumProperty.create("forma", Forma.class);
	public static final BooleanProperty LAJE = BooleanProperty.create("laje");
	/** A meia laje de concreto (px) debaixo do pallet do cais. */
	public static final double ALTURA_DA_LAJE = 8;
	private final Map<Direction, VoxelShape>[][] formatos;

	@SuppressWarnings("unchecked")
	public Pallet(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FORMA, Forma.VAZIO).setValue(LAJE, false));
		this.formatos = new Map[2][Forma.values().length];
		for (int l = 0; l < 2; l++) {
			double base = l == 1 ? ALTURA_DA_LAJE : 0;
			for (Forma f : Forma.values()) {
				VoxelShape norte = Block.box(2, base, 0, 14, Math.min(24, base + f.altura), 16);
				if (l == 1) {
					norte = Shapes.or(Block.box(0, 0, 0, 16, ALTURA_DA_LAJE, 16), norte);
				}
				Map<Direction, VoxelShape> m = new EnumMap<>(Direction.class);
				m.putAll(Formas.nasQuatro(norte));
				this.formatos[l][f.ordinal()] = m;
			}
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, FORMA, LAJE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return this.formatos[estado.getValue(LAJE) ? 1 : 0][estado.getValue(FORMA).ordinal()].get(estado.getValue(FACING));
	}
}
