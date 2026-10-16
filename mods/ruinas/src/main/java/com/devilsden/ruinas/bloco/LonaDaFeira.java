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
 * A LONA desbotada da barraca da feira (a ressalva 5 do dono, 16/10/2026; proposta do agente): o pano fino de 1,5 px no pé do bloco, na COR
 * desbotada (o azul, o laranja, o verde, o amarelo, o vermelho), com a sujeira, as manchas de chuva e o pano puído. Em cima dos canos da
 * barraca é o teto; no chão, a lona que caiu. A FORMA: INTEIRA, RASGADA (os rasgos e os furos: o céu aparece) ou CAIDA (a aba pendurada
 * na beira do teto, na face da FACING, com a ponta rasgada). Os modelos e as texturas saem do lab/gera_comercio.py, com o nome
 * lona_da_feira_COR (o bloco é o lona_da_feira). Não é a Lona das barracas dos soldados (o pano grosso verde-oliva ou areia, a rampa de
 * 45 graus e a parede, do lab/gera_militar.py): as duas nasceram no mesmo dia em frentes paralelas, com a forma e a função diferentes, e
 * ficaram dois blocos (16/10/2026).
 */
public class LonaDaFeira extends Letreiro {
	public enum Cor implements StringRepresentable {
		AZUL("azul"), LARANJA("laranja"), VERDE("verde"), AMARELA("amarela"), VERMELHA("vermelha");

		private final String nome;

		Cor(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public enum Forma implements StringRepresentable {
		INTEIRA("inteira"), RASGADA("rasgada"), CAIDA("caida");

		private final String nome;

		Forma(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Cor> COR = EnumProperty.create("cor", Cor.class);
	public static final EnumProperty<Forma> FORMA = EnumProperty.create("forma", Forma.class);
	private static final VoxelShape DEITADA = Block.box(0, 0, 0, 16, 1.5, 16);
	private static final Map<Direction, VoxelShape> PENDURADA = Formas.nasQuatro(Block.box(0, 3, 0, 16, 16, 1.5));

	public LonaDaFeira(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(COR, Cor.AZUL).setValue(FORMA, Forma.INTEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, COR, FORMA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return estado.getValue(FORMA) == Forma.CAIDA ? PENDURADA.get(estado.getValue(FACING)) : DEITADA;
	}
}
