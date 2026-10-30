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
 * A LONA DAS BARRACAS DOS SOLDADOS (16/10/2026; a ressalva do dono: "senti a falta da adição de algumas tendas improvisadas dos
 * soldados"; proposta do agente): o pano grosso verde-oliva ou areia (um bloco por cor). A FORMA: a RAMPA (o pano a 45 graus de canto a
 * canto, subindo para a frente: com a facing norte, baixo no sul e alto no norte; duas rampas de cada lado fazem a barraca de duas águas),
 * a RASGADA (a mesma, com os furos) e a PAREDE (o pano de pé, ao longo de x com a facing norte: o fundo da barraca). A forma de colisão
 * da rampa é a escada de quatro degraus finos que acompanha o pano (por baixo dele, o vão da barraca). Os modelos e as texturas saem do
 * lab/gera_militar.py.
 */
public class Lona extends Letreiro {
	public enum Forma implements StringRepresentable {
		RAMPA("rampa"), RASGADA("rasgada"), PAREDE("parede"),
		// a decoração parte 3, a frente 2B (30/10/2026; no fim: os de antes não mudam): a rampa com a CRUZ vermelha no quadrado branco (a barraca
		// hospital), a lona DOBRADA no chão (o fardo amarrado do acampamento desmontado), a ARRIADA no chão (a barraca que caiu) e a ARRIADA
		// SOBRE o catre (a lona caída por cima dele)
		CRUZ("cruz"), DOBRADA("dobrada"), ARRIADA("arriada"), ARRIADA_SOBRE("arriada_sobre");

		private final String nome;

		Forma(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Forma> FORMA = EnumProperty.create("forma", Forma.class);

	private static final Map<Direction, VoxelShape> RAMPA = Formas.nasQuatro(Shapes.or(Block.box(0, 12, 0, 16, 16, 4), Block.box(0, 8, 4, 16, 12, 8),
			Block.box(0, 4, 8, 16, 8, 12), Block.box(0, 0, 12, 16, 4, 16)));
	private static final Map<Direction, VoxelShape> PAREDE = Formas.nasQuatro(Block.box(0, 0, 7, 16, 16, 9));
	private static final Map<Direction, VoxelShape> DOBRADA = Formas.nasQuatro(Block.box(2, 0, 4, 14, 5, 12));
	private static final Map<Direction, VoxelShape> ARRIADA = Formas.nasQuatro(Block.box(0, 0, 0, 16, 3, 16));
	private static final Map<Direction, VoxelShape> ARRIADA_SOBRE = Formas.nasQuatro(Block.box(0, 0, 1, 16, 8, 15));

	public Lona(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FORMA, Forma.RAMPA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, FORMA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return (switch (estado.getValue(FORMA)) {
			case PAREDE -> PAREDE;
			case DOBRADA -> DOBRADA;
			case ARRIADA -> ARRIADA;
			case ARRIADA_SOBRE -> ARRIADA_SOBRE;
			default -> RAMPA;
		}).get(estado.getValue(FACING));
	}
}
