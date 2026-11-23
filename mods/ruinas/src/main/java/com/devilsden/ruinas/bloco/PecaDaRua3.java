package com.devilsden.ruinas.bloco;

import java.util.List;
import java.util.function.Predicate;

import com.devilsden.nucleo.AtravessaPassagemAberta;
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
	/**
	 * A forma girada de cada estado, guardada pelo estado (a revisão independente da Alpha, 21/11/2026): no máximo uma forma por estado. A
	 * lógica está no CacheDeFormas, à parte, para o teste sem o jogo (o CacheDeFormasTest); null quando a peça é o cubo inteiro.
	 */
	private final CacheDeFormas<BlockState> formas;
	/** O material pelo estado (a S0); null: o som do Properties. Posto uma vez, no registro, antes do mundo. */
	private SomDoEstado som;
	/**
	 * Os estados que são PASSAGEM ABERTA gerada (a porta aberta e o vão da cabine da polícia: a 8ª onda da revisão da V4-p2, 22/11/2026, o
	 * item 4); null: nenhum. Posto uma vez, no registro.
	 */
	private Predicate<BlockState> passagem;

	protected PecaDaRua3(BlockBehaviour.Properties propriedades, Forma forma) {
		super(propriedades);
		this.extras = PROPRIEDADES.get();
		this.forma = forma;
		this.formas = forma == null ? null : new CacheDeFormas<>(forma::de, e -> e.getValue(FACING));
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	/**
	 * As propriedades extras chegam antes do super (o createBlockStateDefinition é chamado de dentro do construtor do Block): por isso o
	 * bloco nasce pelo de(...), que as guarda no fio só durante o new.
	 */
	private static final ThreadLocal<List<Property<?>>> PROPRIEDADES = ThreadLocal.withInitial(List::of);

	/** A peça com a forma (olhando para o norte; null: o cubo) e as propriedades extras, nesta ordem. */
	public static PecaDaRua3 de(BlockBehaviour.Properties propriedades, Forma forma, Property<?>... extras) {
		return de(PecaDaRua3::new, propriedades, forma, extras);
	}

	/** O construtor de uma subclasse (a defensa com o block entity, a frente B3 dos ajustes da Alpha, 22/11/2026). */
	@FunctionalInterface
	public interface Fabrica<T extends PecaDaRua3> {
		T nova(BlockBehaviour.Properties propriedades, Forma forma);
	}

	/** O mesmo, para uma subclasse: as propriedades extras chegam pelo fio antes do construtor dela. */
	public static <T extends PecaDaRua3> T de(Fabrica<T> fabrica, BlockBehaviour.Properties propriedades, Forma forma, Property<?>... extras) {
		PROPRIEDADES.set(List.of(extras));
		try {
			return fabrica.nova(propriedades, forma);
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
		return this.formas == null ? Shapes.block() : this.formas.forma(estado);
	}

	/**
	 * A passagem aberta gerada deixa passar a criatura como a porta aberta posta (a regra do integrador, 22/11/2026 ~06:22): o corpo que
	 * atravessa ({@link AtravessaPassagemAberta}, a criatura) não colide com a forma de passagem (os batentes de 3/16 da cabine deixam 0,625,
	 * menos que a menor largura do genoma). O jogador e os outros bichos colidem como antes.
	 */
	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		if (this.passagem != null && AtravessaPassagemAberta.noContexto(contexto) && this.passagem.test(estado)) {
			return Shapes.empty();
		}
		return super.getCollisionShape(estado, mundo, pos, contexto);
	}

	/** O olhar segue a forma do bloco para todo mundo (o do jogo chamaria o {@link #getCollisionShape} acima, vazio para ela). */
	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getVisualShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return super.getCollisionShape(estado, mundo, pos, contexto);
	}

	/** Os estados que são passagem aberta gerada (chamado no registro, como o {@link #comSom}). */
	public PecaDaRua3 comPassagem(Predicate<BlockState> passagem) {
		this.passagem = passagem;
		return this;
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

	/** Quantas formas giradas o cache guarda (o teste do vazamento: no máximo uma por estado). */
	public int formasGuardadas() {
		return this.formas == null ? 0 : this.formas.guardadas();
	}

	/** As propriedades extras, na ordem do registro. */
	public List<Property<?>> extras() {
		return this.extras;
	}
}
