package com.devilsden.ruinas.bloco;

import com.devilsden.ruinas.BlocosDaRua3R;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A DEFENSA METÁLICA com a ficha (a frente B3 dos ajustes da Alpha, 22/11/2026): a PecaDaRua3 de antes (o FACING, o ângulo, a forma, a
 * ferrugem) com o block entity da lâmina contínua. O estado CONTINUA (o da geração) tem o modelo vazio: o DefensaRenderer desenha a lâmina
 * pela ficha; o de antes (os saves velhos, a vitrine, o item) fica com o modelo de antes.
 * <p>
 * A FORMA segue a corda (as caixas da ficha, guardadas no block entity); sem a ficha, a do estado. Por isso o bloco é de forma dinâmica (o
 * jogo não guarda a forma por estado), e a luz, a oclusão e o apoio nunca leem o block entity: o fio da luz e o da malha do chunk chamam
 * essas fora da linha do jogo. Os números são os de antes (a forma de antes não era cheia, nem firme, nem fazia sombra).
 */
public class DefensaMetalica extends PecaDaRua3 implements EntityBlock {
	public DefensaMetalica(BlockBehaviour.Properties propriedades, Forma forma) {
		super(propriedades, forma);
		// o estado de antes é o padrão (o item, a vitrine e o save velho sem a propriedade): só a geração põe o contínuo, com a ficha
		this.registerDefaultState(this.defaultBlockState().setValue(BlocosDaRua3R.CONTINUA, false));
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return new DefensaBlockEntity(pos, estado);
	}

	/** A forma da ficha (o block entity do estado contínuo), ou null. */
	private static VoxelShape daFicha(BlockState estado, BlockGetter mundo, BlockPos pos) {
		if (!estado.getValue(BlocosDaRua3R.CONTINUA) || mundo == null || pos == null) {
			return null;
		}
		return mundo.getBlockEntity(pos) instanceof DefensaBlockEntity be ? be.forma(estado.getValue(BlocosDaRua3R.FORMA_7)) : null;
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		VoxelShape s = daFicha(estado, mundo, pos);
		return s != null ? s : super.getShape(estado, mundo, pos, contexto);
	}

	/** O apoio (o que se põe em cima, o poste de luz da Estrada): a forma do estado, sem o block entity. */
	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getBlockSupportShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return super.getShape(estado, mundo, pos, CollisionContext.empty());
	}

	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getOcclusionShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return Shapes.empty();
	}

	@Override
	@SuppressWarnings("deprecation")
	public boolean isCollisionShapeFullBlock(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return false;
	}

	@Override
	@SuppressWarnings("deprecation")
	public boolean propagatesSkylightDown(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return true;
	}

	@Override
	@SuppressWarnings("deprecation")
	public int getLightBlock(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return 0;
	}

	@Override
	@SuppressWarnings("deprecation")
	public float getShadeBrightness(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return 1.0F;
	}
}
