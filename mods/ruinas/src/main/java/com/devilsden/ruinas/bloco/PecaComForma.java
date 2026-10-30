package com.devilsden.ruinas.bloco;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * UMA PEÇA VIRADA COM FORMAS (a decoração parte 3, a frente 2B, 30/10/2026; proposta do agente): a PecaVirada (a FACING) com a FORMA de 0 a
 * 7, cada uma com o contorno e a colisão dela (olhando para o norte; as outras três direções giram). A forma 0 é o jeito de antes do bloco
 * que já existia (a caixa militar fechada, a parede de sacos de três fiadas, o catre e a mesa de pé): o mundo de antes sai igual. A forma
 * acima das que o bloco tem usa a última. A colisão vazia (Shapes.empty) é o objeto que se atravessa (o miúdo do chão: os coturnos, o rádio).
 * As formas de cada bloco e o desenho delas estão no BlocosMilitares e no lab/gera_militar.py.
 */
public class PecaComForma extends Letreiro {
	public static final IntegerProperty FORMA = IntegerProperty.create("forma", 0, 7);
	private final List<Map<Direction, VoxelShape>> contornos = new ArrayList<>();
	private final List<Map<Direction, VoxelShape>> colisoes = new ArrayList<>();

	/** 'contornos' e 'colisoes' por forma, olhando para o norte (a colisão null é a do contorno). */
	public PecaComForma(BlockBehaviour.Properties propriedades, VoxelShape[] contornos, VoxelShape[] colisoes) {
		super(propriedades);
		for (int i = 0; i < contornos.length; i++) {
			this.contornos.add(Formas.nasQuatro(contornos[i]));
			VoxelShape c = colisoes == null || i >= colisoes.length || colisoes[i] == null ? contornos[i] : colisoes[i];
			this.colisoes.add(Formas.nasQuatro(c));
		}
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FORMA, 0));
	}

	/** O mesmo, com a colisão do contorno em todas as formas. */
	public PecaComForma(BlockBehaviour.Properties propriedades, VoxelShape... contornos) {
		this(propriedades, contornos, null);
	}

	/** Quantas formas o bloco tem. */
	public int formas() {
		return this.contornos.size();
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, FORMA);
	}

	private int forma(BlockState estado) {
		return Math.min(estado.getValue(FORMA), this.contornos.size() - 1);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return this.contornos.get(this.forma(estado)).get(estado.getValue(FACING));
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return this.colisoes.get(this.forma(estado)).get(estado.getValue(FACING));
	}

	/** A colisão vazia (o miúdo que se atravessa). */
	public static VoxelShape semColisao() {
		return Shapes.empty();
	}
}
