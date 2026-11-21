package com.devilsden.ruinas.bloco;

import java.util.List;
import java.util.Map;

import com.devilsden.nucleo.som.SomDoEstado;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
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
 * <p>
 * O SOM PELO ESTADO (a Alpha, a S0, o pacote 2, 20/11/2026): a peça cujo material muda com uma propriedade (o tapume, a escada prolongável,
 * a tabela de basquete, o pilarete, o fardo, a tampa de bueiro) nasce com o {@link #comSom}; sem ele, o som do Properties.
 */
public class PecaDaRua3 extends Letreiro {
	/** A forma (olhando para o norte) de cada estado; null: o cubo inteiro. */
	public interface Forma {
		VoxelShape de(BlockState estado);
	}

	private final List<Property<?>> extras;
	private final Forma forma;
	private final Map<Direction, Map<VoxelShape, VoxelShape>> giradas = new java.util.EnumMap<>(Direction.class);
	/**
	 * A forma girada de cada estado (a revisão independente da Alpha, 21/11/2026, o achado confirmado pelo cético): o estado é um objeto
	 * único e o número de estados é fixo, então o mapa tem no máximo uma forma por estado. Antes, a forma girada era guardada só pela forma
	 * do norte, uma VoxelShape sem equals nem hashCode: a peça cuja forma faz o Block.box na hora (sem o memo: o porta_objetos e mais 14)
	 * punha uma entrada nova a cada getShape, para sempre. As giradas continuam (a mesma forma do norte, a mesma girada), mas só se
	 * consultam uma vez por estado.
	 */
	private final Map<BlockState, VoxelShape> porEstado = new java.util.concurrent.ConcurrentHashMap<>();
	/** O material pelo estado (a S0); null: o som do Properties. Posto uma vez, no registro, antes do mundo. */
	private SomDoEstado som;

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
		return this.porEstado.computeIfAbsent(estado, this::girada);
	}

	/** A forma do estado, girada pela FACING (a mesma conta de antes; chamada uma vez por estado). */
	private VoxelShape girada(BlockState estado) {
		VoxelShape norte = this.forma.de(estado);
		if (norte == null) {
			return Shapes.block();
		}
		Direction d = estado.getValue(FACING);
		synchronized (this.giradas) {
			return this.giradas.computeIfAbsent(d, k -> new java.util.HashMap<>()).computeIfAbsent(norte, n -> Formas.girar(n, d));
		}
	}

	/** O som pelo material do estado (a S0): chamado no registro, logo depois do {@link #de}. */
	public PecaDaRua3 comSom(SomDoEstado som) {
		if (!this.stateDefinition.getProperties().contains(som.propriedade())) {
			throw new IllegalArgumentException("o som do estado pela propriedade " + som.propriedade().getName() + ", que a peça não tem");
		}
		this.som = som;
		return this;
	}

	@Override
	public SoundType getSoundType(BlockState estado) {
		return this.som != null ? this.som.tipo(estado) : super.getSoundType(estado);
	}

	/** Quantas formas giradas o cache guarda (o teste do vazamento: no máximo uma por estado), a maior das duas contas. */
	public int formasGuardadas() {
		synchronized (this.giradas) {
			return Math.max(this.porEstado.size(), this.giradas.values().stream().mapToInt(Map::size).sum());
		}
	}

	/** As propriedades extras, na ordem do registro. */
	public List<Property<?>> extras() {
		return this.extras;
	}
}
