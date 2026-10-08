package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A luminária do poste: uma caixa de metal com o vidro rachado por baixo. Apagada: no ermo não há energia (a energia é
 * a moeda do Devils Den). Onde ela está presa (o pedido do dono de 07/10/2026: a peça tem de se ligar ao braço):
 * - teto: só a caixa, no alto do bloco (encostada no que estiver em cima: o teto do túnel, a laje);
 * - braco: pendurada debaixo do braço do poste (o POSTE deitado, na meia altura do bloco de cima), com o pescoço de
 *   6 px que sobe até ele e entra na abraçadeira da ponta (PecaDoPoste);
 * - poste: sentada no alto de um poste em pé (o soquete, o globo e o chapéu), sem o vão de 11 px de antes;
 * - chao: caída no chão, tombada de lado, com o pescoço arrancado (desde as juntas em toda parte, 07/10/2026: a ponta do
 *   mastro caído do aeroporto, onde antes ficava a caixa do teto 11 px no ar). O blockstate gira e entorta pela posição.
 * A geração escolhe pela vizinhança (JuntasDoPoste); posta à mão, olha o bloco de cima e o de baixo.
 */
public class Luminaria extends Block {
	public enum Presa implements StringRepresentable {
		TETO("teto"), BRACO("braco"), POSTE("poste"), CHAO("chao");

		private final String nome;

		Presa(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Presa> PRESA = EnumProperty.create("presa", Presa.class);
	private static final VoxelShape NO_TETO = Block.box(4.0, 11.0, 4.0, 12.0, 16.0, 12.0);
	private static final VoxelShape NO_BRACO = Shapes.or(NO_TETO, Block.box(7.0, 16.0, 7.0, 9.0, 22.0, 9.0));
	private static final VoxelShape NO_POSTE = Block.box(4.0, 0.0, 4.0, 12.0, 9.0, 12.0);
	private static final VoxelShape NO_CHAO = Block.box(3.0, 0.0, 3.0, 13.0, 8.0, 13.0);

	public Luminaria(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(PRESA, Presa.TETO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(PRESA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return switch (estado.getValue(PRESA)) {
			case BRACO -> NO_BRACO;
			case POSTE -> NO_POSTE;
			case CHAO -> NO_CHAO;
			default -> NO_TETO;
		};
	}

	/** Posta à mão: debaixo de um braço, pendurada; em cima de um poste em pé, sentada nele; senão, no teto. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		BlockState acima = contexto.getLevel().getBlockState(contexto.getClickedPos().above());
		BlockState abaixo = contexto.getLevel().getBlockState(contexto.getClickedPos().below());
		boolean braco = acima.getBlock() instanceof Poste && acima.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y
				|| acima.getBlock() instanceof PecaDoPoste;
		boolean poste = abaixo.getBlock() instanceof Poste && abaixo.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y;
		return this.defaultBlockState().setValue(PRESA, braco ? Presa.BRACO : poste ? Presa.POSTE : Presa.TETO);
	}
}
