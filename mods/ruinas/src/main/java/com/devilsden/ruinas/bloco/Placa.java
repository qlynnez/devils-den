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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Uma placa de rua (o mobiliário das ruas, ajuste do M4a; o dono pediu, em 06/10/2026, "placas de vez
 * em quando: Pare aqui, pedestres, avisos de atenção"): a chapa no alto da haste galvanizada, com o
 * desenho na frente (FACING) e o verso cinza. Sem palavra nenhuma (a regra "sem país" dos letreiros), menos
 * a PARE escrita (placa_pare_escrita), com STOP em inglês: a exceção que o dono aprovou em 07/10/2026, e a
 * que vai para o mundo (Sinalizacao.PARE_COM_PALAVRA). A sem palavra (placa_pare) segue registrada.
 *
 * O bloco fica UM ACIMA do pé, e o modelo ocupa 3 blocos (de -16 a 32 pixels): a haste desce até o chão
 * e a chapa fica de 2 a 3 metros de altura. Assim a torta é só girar o modelo inteiro em volta do pé.
 * - estado: inteira, torta (22,5°, para um lado sorteado pela posição), caida (no chão, um bloco atrás
 *   do pé, de costas) ou toco (no pé: só o cano partido; não solta a placa);
 * - furada: os furos de bala (o metal cru e um pouco de ferrugem em volta de cada um);
 * - ferrugem: 1 pouca, 2 média, 3 muita (o dono, 07/10/2026: "a mesma lógica do efeito de ferrugem em todas
 *   as placas, da mesma forma que temos nos veículos"). Toda placa tem alguma; cada grau contém o de baixo,
 *   começa pelas bordas e por baixo e, do 2 para cima, escorre. O grau vem da conta (Sinalizacao); o desenho
 *   da mancha, de 2 sorteados pela posição no blockstate (duas placas do mesmo grau não ficam iguais).
 */
public class Placa extends Letreiro {
	public enum Estado implements StringRepresentable {
		INTEIRA("inteira"), TORTA("torta"), CAIDA("caida"), TOCO("toco");

		private final String nome;

		Estado(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Estado> ESTADO = EnumProperty.create("estado", Estado.class);
	public static final BooleanProperty FURADA = BooleanProperty.create("furada");
	public static final IntegerProperty FERRUGEM = IntegerProperty.create("ferrugem", 1, 3);
	private static final Map<Direction, VoxelShape> INTEIRA = Formas.nasQuatro(Shapes.or(Block.box(7, -16, 8, 9, 30, 10), Block.box(0, 16, 7, 16, 32, 8)));
	private static final Map<Direction, VoxelShape> TORTA = Formas.nasQuatro(Block.box(6, -16, 6, 10, 16, 12));
	private static final Map<Direction, VoxelShape> CAIDA = Formas.nasQuatro(Shapes.or(Block.box(0, 0, 0, 16, 1, 16), Block.box(7, 0, -5, 9, 2, 1)));
	private static final Map<Direction, VoxelShape> TOCO = Formas.nasQuatro(Block.box(7, 0, 8, 9, 8, 10));

	public Placa(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ESTADO, Estado.INTEIRA).setValue(FURADA, false)
				.setValue(FERRUGEM, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ESTADO, FURADA, FERRUGEM);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		Direction lado = estado.getValue(FACING);
		return switch (estado.getValue(ESTADO)) {
			case TORTA -> TORTA.get(lado);
			case CAIDA -> CAIDA.get(lado);
			case TOCO -> TOCO.get(lado);
			default -> INTEIRA.get(lado);
		};
	}

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return false;
	}
}
