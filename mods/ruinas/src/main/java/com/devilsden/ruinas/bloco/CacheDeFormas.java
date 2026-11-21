package com.devilsden.ruinas.bloco;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O CACHE DA FORMA GIRADA POR ESTADO (a revisão independente da Alpha, 21/11/2026; a lógica do PecaDaRua3.getShape, à parte para o teste
 * sem o jogo: o CacheDeFormasTest exercita esta mesma classe, que a PecaDaRua3 usa). A chave é o ESTADO (na peça, o BlockState: um objeto
 * único, em número fixo), então o cache tem no máximo uma forma por estado. A forma do norte é feita e girada uma vez por estado; as giradas
 * pela forma do norte só repartem a mesma girada entre os estados de mesma forma (o memo dos Blocos*), e se consultam uma vez por estado.
 * <p>
 * Antes, a forma girada era guardada só pela forma do norte, uma VoxelShape sem equals nem hashCode: a peça cuja forma faz a caixa na hora
 * (sem o memo: o porta_objetos e mais 14) punha uma entrada nova a cada getShape, para sempre.
 *
 * @param <E> o estado (o BlockState na peça; qualquer objeto no teste)
 */
public final class CacheDeFormas<E> {
	private final Map<E, VoxelShape> porEstado = new ConcurrentHashMap<>();
	private final Map<Direction, Map<VoxelShape, VoxelShape>> giradas = new EnumMap<>(Direction.class);
	private final Function<E, VoxelShape> norteDe;
	private final Function<E, Direction> frenteDe;

	/**
	 * @param norteDe  a forma do estado olhando para o norte (null: o cubo inteiro)
	 * @param frenteDe para onde o estado olha (a FACING)
	 */
	public CacheDeFormas(Function<E, VoxelShape> norteDe, Function<E, Direction> frenteDe) {
		this.norteDe = norteDe;
		this.frenteDe = frenteDe;
	}

	/** A forma do estado, girada pela frente dele: feita na primeira vez, guardada pelo estado. */
	public VoxelShape forma(E estado) {
		VoxelShape guardada = this.porEstado.get(estado);
		return guardada != null ? guardada : this.porEstado.computeIfAbsent(estado, this::girada);
	}

	private VoxelShape girada(E estado) {
		VoxelShape norte = this.norteDe.apply(estado);
		if (norte == null) {
			return Shapes.block();
		}
		Direction d = this.frenteDe.apply(estado);
		synchronized (this.giradas) {
			return this.giradas.computeIfAbsent(d, k -> new HashMap<>()).computeIfAbsent(norte, n -> Formas.girar(n, d));
		}
	}

	/** Quantas formas o cache guarda (o teste do vazamento: no máximo uma por estado), a maior das duas contas. */
	public int guardadas() {
		synchronized (this.giradas) {
			return Math.max(this.porEstado.size(), this.giradas.values().stream().mapToInt(Map::size).sum());
		}
	}
}
