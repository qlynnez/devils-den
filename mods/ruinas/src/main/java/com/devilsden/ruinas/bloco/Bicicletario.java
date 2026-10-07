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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O BICICLETÁRIO de ferro das vilas (pedido do dono de 07/10/2026: "bicicletários (estruturas de ferro) nas
 * cidades menores"): um arco em U invertido de cano fino por bloco, em pé ao longo da rua, perto da frente
 * (o FACING olha para a rua: a bicicleta presa encosta desse lado). Dois ou três em fila fazem um
 * bicicletário. O estado: inteiro, torto (o arco dobrou 22,5 graus no pé) ou caído (arrancado do pé, deitado
 * no chão); a FERRUGEM de 1 a 3, como a dos veículos (cumulativa: o grau 2 tem a do 1). O desenho da
 * ferrugem e a travessa do meio variam pela posição (o blockstate).
 */
public class Bicicletario extends Letreiro {
	public enum Estado implements StringRepresentable {
		INTEIRO("inteiro"), TORTO("torto"), CAIDO("caido");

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
	public static final IntegerProperty FERRUGEM = IntegerProperty.create("ferrugem", 1, 3);
	/** De pé: as chapas dos pés e o arco (z 3..5, a 3 pixels da frente), até o alto (13 pixels). */
	private static final Map<Direction, VoxelShape> INTEIRO = Formas.nasQuatro(Shapes.or(Block.box(1, 0, 2, 15, 1, 6), Block.box(2, 0, 3, 14, 13, 5)));
	/** Torto: o arco inclinado para a frente ou para trás; a caixa cobre os dois. */
	private static final Map<Direction, VoxelShape> TORTO = Formas.nasQuatro(Block.box(1, 0, 0, 15, 12, 10));
	/** Caído: o arco deitado no chão, para trás do pé, e os tocos dos pés. */
	private static final Map<Direction, VoxelShape> CAIDO = Formas.nasQuatro(Shapes.or(Block.box(1, 0, 2, 15, 3, 6), Block.box(1, 0, 6, 15, 2, 16)));

	public Bicicletario(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ESTADO, Estado.INTEIRO).setValue(FERRUGEM, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ESTADO, FERRUGEM);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		Direction frente = estado.getValue(FACING);
		return switch (estado.getValue(ESTADO)) {
			case INTEIRO -> INTEIRO.get(frente);
			case TORTO -> TORTO.get(frente);
			case CAIDO -> CAIDO.get(frente);
		};
	}
}
