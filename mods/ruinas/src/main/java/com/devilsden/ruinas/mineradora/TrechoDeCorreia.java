package com.devilsden.ruinas.mineradora;

import java.util.Locale;
import java.util.Map;

import com.devilsden.ruinas.bloco.Formas;
import com.devilsden.ruinas.bloco.Letreiro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O TRECHO DE CORREIA (a decoração parte 3, a frente 1M, 18/10/2026; a ficha IN 8): um bloco por passo, no eixo da linha (a FACING diz o
 * eixo e, na inclinada, para onde ela SOBE): as duas longarinas, os roletes, a correia de borracha gasta com a borda e o rolete de retorno
 * embaixo. O NÍVEL 0 é a plana (a correia a 9 px, nos pezinhos: a saída do britador); de 1 a 16 é a INCLINADA a 22,5 graus (o giro do modelo,
 * com o rescale: uma linha de blocos sobe 6,6 px por bloco, sem emenda), com o meio da correia a NÍVEL + 3 px do pé do bloco (a planta acha
 * o nível de cada bloco pelo meio da linha: PlantaDaMineradora.correias). O ESTADO: a inteira, o esqueleto (sem a correia, um rolete
 * faltando), a rasgada (o vão e a tira pendurada), com a brita velha no V e a correia caída no chão (só a borracha, deitada). Os modelos e as
 * texturas saem do lab/gera_mineradora.py.
 */
public class TrechoDeCorreia extends Letreiro {
	public static final IntegerProperty NIVEL = IntegerProperty.create("nivel", 0, 16);
	public static final EnumProperty<Estado> ESTADO = EnumProperty.create("estado", Estado.class);

	/** O estado do trecho. */
	public enum Estado implements StringRepresentable {
		INTEIRA, ESQUELETO, RASGADA, COM_BRITA, NO_CHAO;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	@SuppressWarnings("unchecked")
	private static final Map<Direction, VoxelShape>[] FORMAS = new Map[18];

	static {
		FORMAS[0] = Formas.nasQuatro(Block.box(2, 0, 0, 14, 11, 16));
		for (int n = 1; n <= 16; n++) {
			int c = n + 3;
			FORMAS[n] = Formas.nasQuatro(Block.box(2, Math.max(0, c - 4), 0, 14, Math.min(16, c + 3), 16));
		}
		FORMAS[17] = Formas.nasQuatro(Block.box(3, 0, 0, 13, 1, 16));
	}

	public TrechoDeCorreia(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(NIVEL, 0).setValue(ESTADO, Estado.INTEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, NIVEL, ESTADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		int i = estado.getValue(ESTADO) == Estado.NO_CHAO ? 17 : estado.getValue(NIVEL);
		return FORMAS[i].get(estado.getValue(FACING));
	}

	/** O estado do bloco: a linha sobe para 'sobe' (na plana, só o eixo), no 'nivel' (0 plana), com o 'estado'. */
	public BlockState estado(Direction sobe, int nivel, Estado e) {
		return this.defaultBlockState().setValue(FACING, sobe).setValue(NIVEL, e == Estado.NO_CHAO ? 0 : nivel).setValue(ESTADO, e);
	}
}
