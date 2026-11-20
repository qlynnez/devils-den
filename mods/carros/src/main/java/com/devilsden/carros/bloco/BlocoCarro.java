package com.devilsden.carros.bloco;

import com.devilsden.carros.loot.AbrirVeiculo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O bloco do meio do carro (M4a): guarda a ficha (CarroBlockEntity) e é por ele que o cliente desenha o
 * carro inteiro (CarroRenderer); a colisão dele é a de um pedaço (ALTURA, em oitavos). Quebrar o carro
 * tira todos os pedaços.
 * <p>
 * Desde a L2 da Alpha jogável (20/11/2026): o clique abre o compartimento do lado clicado (AbrirVeiculo; o pedaço acha este bloco e
 * chama o mesmo), e quebrar derrama o que o veículo guarda (CarroBlockEntity.derramar) antes de tirar os pedaços.
 */
public class BlocoCarro extends BaseEntityBlock {
	private static final VoxelShape[] FORMAS = new VoxelShape[9];

	static {
		for (int i = 1; i <= 8; i++) {
			FORMAS[i] = Block.box(0, 0, 0, 16, i * 2, 16);
		}
	}

	public BlocoCarro(Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(ParteDoCarro.ALTURA, 8));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ParteDoCarro.ALTURA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter level, BlockPos pos, CollisionContext contexto) {
		return FORMAS[estado.getValue(ParteDoCarro.ALTURA)];
	}

	@Override
	public RenderShape getRenderShape(BlockState estado) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return new CarroBlockEntity(pos, estado);
	}

	/** O clique no bloco do meio: o compartimento do lado clicado (AbrirVeiculo), ou nada (o tipo sem um dentro, o lado sem compartimento). */
	@Override
	public InteractionResult use(BlockState estado, Level level, BlockPos pos, Player jogador, InteractionHand mao, BlockHitResult hit) {
		return AbrirVeiculo.usar(level, pos, jogador, hit.getLocation());
	}

	@Override
	public void onRemove(BlockState estado, Level level, BlockPos pos, BlockState novo, boolean movido) {
		if (!level.isClientSide && !novo.is(this) && level.getBlockEntity(pos) instanceof CarroBlockEntity be) {
			// a L2: o que o veículo guarda cai no chão (o fechado sorteia antes), e só então os pedaços saem
			if (level instanceof ServerLevel servidor) {
				be.derramar(servidor);
			}
			ParteDoCarro.desmontar(level, be.carro(), pos, be.ordem());
		}
		super.onRemove(estado, level, pos, novo, movido);
	}
}
