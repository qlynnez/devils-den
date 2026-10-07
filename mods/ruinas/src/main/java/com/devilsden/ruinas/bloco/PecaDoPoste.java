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
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * As peças que unem o cano do POSTE (o pedido do dono de 07/10/2026, antes do M4A2: o braço não se ligava ao poste, nem a
 * cabeça do semáforo ao braço). O mesmo cano de 4 px do POSTE, na mesma seção (6 a 10), em formas que só a geração põe
 * (sem item; quebrada, solta o POSTE). A regra de qual forma vai onde é a conta pura JuntasDoPoste (na ordem da Forma de
 * lá); o FACING é o rumo dela:
 * - cotovelo: o alto do poste dobrando para o FACING (o cano sobe até 10 e sai até a face, na meia altura);
 * - ponta: a ponta do braço que corre para o FACING, com a tampa e a abraçadeira no meio (onde pende a cabeça);
 * - abracadeira: o braço inteiro (no eixo do FACING) com a abraçadeira no meio;
 * - partida: a ponta do braço arrancada (o FACING é para fora), com o cano rasgado;
 * - toco: o poste cortado ou partido, com as lascas para cima (o FACING só vira as lascas);
 * - caido_partido / caido_arrancado: o primeiro pedaço do poste caído no chão (caiu para o FACING), o pé encostado no
 *   toco (partido) ou com a chapa da base (arrancado, sem toco);
 * - cruz: o cano em pé com os dois braços (o eixo do FACING), como a cruz da igreja.
 * Os modelos (lab/gera_mobiliario.py) são desenhados virados para o norte e girados pelo blockstate.
 */
public class PecaDoPoste extends Letreiro {
	public enum Forma implements StringRepresentable {
		RETO("reto"), COTOVELO("cotovelo"), PONTA("ponta"), ABRACADEIRA("abracadeira"), PARTIDA("partida"), TOCO("toco"),
		CAIDO_PARTIDO("caido_partido"), CAIDO_ARRANCADO("caido_arrancado"), CRUZ("cruz");

		private final String nome;

		Forma(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	/** A forma (a "reto" nunca vai para o mundo: é o próprio POSTE). */
	public static final EnumProperty<Forma> FORMA = EnumProperty.create("forma", Forma.class);
	private static final Map<Forma, Map<Direction, VoxelShape>> FORMATOS = new EnumMap<>(Forma.class);

	static {
		VoxelShape emPe = Block.box(6, 0, 6, 10, 16, 10);
		VoxelShape deitadoNoZ = Block.box(6, 6, 0, 10, 10, 16);
		FORMATOS.put(Forma.RETO, Formas.nasQuatro(emPe));
		FORMATOS.put(Forma.COTOVELO, Formas.nasQuatro(Shapes.or(Block.box(6, 0, 6, 10, 10, 10), Block.box(6, 6, 0, 10, 10, 6))));
		FORMATOS.put(Forma.PONTA, Formas.nasQuatro(Shapes.or(Block.box(6, 6, 6, 10, 10, 16), Block.box(5.5, 5.5, 7, 10.5, 10.5, 9))));
		FORMATOS.put(Forma.ABRACADEIRA, Formas.nasQuatro(Shapes.or(deitadoNoZ, Block.box(5.5, 5.5, 7, 10.5, 10.5, 9))));
		FORMATOS.put(Forma.PARTIDA, Formas.nasQuatro(Block.box(6, 4, 3, 10, 10, 16)));
		FORMATOS.put(Forma.TOCO, Formas.nasQuatro(Block.box(6, 0, 6, 10, 12, 10)));
		FORMATOS.put(Forma.CAIDO_PARTIDO, Formas.nasQuatro(Block.box(6, 0, 0, 10, 4, 16)));
		FORMATOS.put(Forma.CAIDO_ARRANCADO, Formas.nasQuatro(Block.box(4, 0, 0, 12, 8, 16)));
		FORMATOS.put(Forma.CRUZ, Formas.nasQuatro(Shapes.or(emPe, deitadoNoZ)));
	}

	public PecaDoPoste(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FORMA, Forma.COTOVELO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, FORMA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMATOS.get(estado.getValue(FORMA)).get(estado.getValue(FACING));
	}

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return false;
	}
}
