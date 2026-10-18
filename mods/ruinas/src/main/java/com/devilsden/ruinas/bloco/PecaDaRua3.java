package com.devilsden.ruinas.bloco;

import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Uma PEÇA DA RUA, DO METRÔ OU DO AEROPORTO da decoração parte 3 (a frente 1R, 18/10/2026; proposta do agente): o bloco com a frente
 * (FACING, como o letreiro) e as propriedades de quem registra (o estado, a cor, a parte...), na ordem dada. A forma de cada estado vem de
 * quem registra (olhando para o norte; as outras três direções giram); sem forma, o cubo. Os desenhos estão no lab/gera_rua.py.
 */
public class PecaDaRua3 extends Letreiro {
	/** A forma (olhando para o norte) de cada estado; null: o cubo inteiro. */
	public interface Forma {
		VoxelShape de(BlockState estado);
	}

	private final List<Property<?>> extras;
	private final Forma forma;
	private final Map<Direction, Map<VoxelShape, VoxelShape>> giradas = new java.util.EnumMap<>(Direction.class);

	protected PecaDaRua3(BlockBehaviour.Properties propriedades, Forma forma) {
		super(propriedades);
		this.extras = PROPRIEDADES.get();
		this.forma = forma;
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	/**
	 * As propriedades extras chegam antes do super (o createBlockStateDefinition é chamado de dentro do construtor do Block): por isso o
	 * bloco nasce pelo de(...), que as guarda no fio só durante o new.
	 */
	private static final ThreadLocal<List<Property<?>>> PROPRIEDADES = ThreadLocal.withInitial(List::of);

	/** A peça com a forma (olhando para o norte; null: o cubo) e as propriedades extras, nesta ordem. */
	public static PecaDaRua3 de(BlockBehaviour.Properties propriedades, Forma forma, Property<?>... extras) {
		PROPRIEDADES.set(List.of(extras));
		try {
			return new PecaDaRua3(propriedades, forma);
		} finally {
			PROPRIEDADES.remove();
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
		for (Property<?> p : PROPRIEDADES.get()) {
			builder.add(p);
		}
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		if (this.forma == null) {
			return Shapes.block();
		}
		VoxelShape norte = this.forma.de(estado);
		if (norte == null) {
			return Shapes.block();
		}
		Direction d = estado.getValue(FACING);
		synchronized (this.giradas) {
			return this.giradas.computeIfAbsent(d, k -> new java.util.HashMap<>()).computeIfAbsent(norte, n -> Formas.girar(n, d));
		}
	}

	/** As propriedades extras, na ordem do registro. */
	public List<Property<?>> extras() {
		return this.extras;
	}
}
