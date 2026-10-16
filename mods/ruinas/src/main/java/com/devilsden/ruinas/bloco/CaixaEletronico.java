package com.devilsden.ruinas.bloco;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * O CAIXA ELETRÔNICO arrombado da fachada do banco (a ressalva 5 do dono, 17/10/2026; proposta do agente): o gabinete de aço de dois
 * blocos de alto, embutido na parede, com a frente (FACING) para a rua. Embaixo, o cofre do caixa; em cima, a tela apagada e trincada,
 * o teclado e a boca do cartão. A FORMA: ABERTO (a porta do cofre de baixo arrancada da dobradiça, pendurada aberta, o cofre vazio) ou
 * ARRANCADO (a frente toda arrancada: a tela estourada, o teclado sumido, o buraco escuro). Sem letra, sem logo. Como a bomba do posto,
 * uma metade não fica sem a outra e o item sai só da de baixo. Os modelos e as texturas saem do lab/gera_comercio.py.
 */
public class CaixaEletronico extends Letreiro {
	public enum Forma implements StringRepresentable {
		ABERTO("aberto"), ARRANCADO("arrancado");

		private final String nome;

		Forma(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<DoubleBlockHalf> METADE = BlockStateProperties.DOUBLE_BLOCK_HALF;
	public static final EnumProperty<Forma> FORMA = EnumProperty.create("forma", Forma.class);

	public CaixaEletronico(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(METADE, DoubleBlockHalf.LOWER)
				.setValue(FORMA, Forma.ABERTO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, METADE, FORMA);
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		BlockPos pos = contexto.getClickedPos();
		Level level = contexto.getLevel();
		if (pos.getY() >= level.getMaxBuildHeight() - 1 || !level.getBlockState(pos.above()).canBeReplaced(contexto)) {
			return null;
		}
		return super.getStateForPlacement(contexto);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState estado, @Nullable LivingEntity quem, ItemStack item) {
		level.setBlock(pos.above(), estado.setValue(METADE, DoubleBlockHalf.UPPER), 3);
	}

	@Override
	public BlockState updateShape(BlockState estado, Direction direcao, BlockState vizinho, LevelAccessor level, BlockPos pos,
			BlockPos posVizinho) {
		DoubleBlockHalf metade = estado.getValue(METADE);
		boolean aOutraMetade = direcao.getAxis() == Direction.Axis.Y && (metade == DoubleBlockHalf.LOWER) == (direcao == Direction.UP);
		if (aOutraMetade && !(vizinho.is(this) && vizinho.getValue(METADE) != metade)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(estado, direcao, vizinho, level, pos, posVizinho);
	}

	/** No criativo, quebrar a metade de cima não pode soltar o item da de baixo. */
	@Override
	public void playerWillDestroy(Level level, BlockPos pos, BlockState estado, Player jogador) {
		if (!level.isClientSide && jogador.isCreative() && estado.getValue(METADE) == DoubleBlockHalf.UPPER) {
			BlockPos baixo = pos.below();
			BlockState debaixo = level.getBlockState(baixo);
			if (debaixo.is(this) && debaixo.getValue(METADE) == DoubleBlockHalf.LOWER) {
				level.setBlock(baixo, Blocks.AIR.defaultBlockState(), 35);
				level.levelEvent(jogador, 2001, baixo, Block.getId(debaixo));
			}
		}
		super.playerWillDestroy(level, pos, estado, jogador);
	}
}
