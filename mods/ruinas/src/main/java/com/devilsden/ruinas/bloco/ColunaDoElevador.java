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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A COLUNA DO ELEVADOR DE CARRO da oficina (a ressalva 5 do dono, 16/10/2026; proposta do agente): o elevador de duas colunas, uma de cada
 * lado da vaga. A coluna de aço com a tinta descascada e a ferrugem; a PARTE de BAIXO tem a sapata parafusada no chão e o carro do braço
 * com os dois braços baixados apontando para a FACING (para debaixo do carro), com as sapatas de borracha; a do MEIO, o trilho e o cabo; a de
 * CIMA, o topo com a polia. A Construcao acha a parte pela vizinhança (o de baixo sem coluna embaixo, o de cima sem coluna em cima). Os
 * modelos e as texturas saem do lab/gera_comercio.py.
 */
public class ColunaDoElevador extends Letreiro {
	public enum Parte implements StringRepresentable {
		BAIXO("baixo"), MEIO("meio"), CIMA("cima");

		private final String nome;

		Parte(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Parte> PARTE = EnumProperty.create("parte", Parte.class);
	private static final Map<Direction, VoxelShape> BAIXO = Formas.nasQuatro(Shapes.or(Block.box(3, 0, 3, 13, 1, 13), Block.box(5, 1, 6, 11, 16, 12)));
	private static final Map<Direction, VoxelShape> COLUNA = Formas.nasQuatro(Block.box(5, 0, 6, 11, 16, 12));

	public ColunaDoElevador(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PARTE, Parte.BAIXO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, PARTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return (estado.getValue(PARTE) == Parte.BAIXO ? BAIXO : COLUNA).get(estado.getValue(FACING));
	}
}
