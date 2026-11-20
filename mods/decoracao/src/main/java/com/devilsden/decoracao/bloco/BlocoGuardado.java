package com.devilsden.decoracao.bloco;

import com.devilsden.decoracao.Mobilia;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Um móvel GUARDADO (a 3ª leva da decoração, 16/10/2026; o overhaul do loot): o arquivo, o armário, o gaveteiro, a geladeira, o guarda-roupa,
 * o armário de remédios, o de armas, o dos bombeiros, a bancada, o tambor. O mesmo móvel (a FACING e o ESTADO), com o inventário
 * (GuardadoBlockEntity) que abre na tela do tamanho dele (desde a L1, o pacote 2: 5, 9, 18 ou 27 lugares pelo GuardaDaMobilia; antes, 27 e a
 * tela de 3 fileiras). Quebrado, solta o que tinha dentro (como o barril). ⚠ O gêmeo é o BlocoGuardadoDuplo: o que mudar no abrir muda lá.
 */
public class BlocoGuardado extends BlocoMovel implements EntityBlock {
	public BlocoGuardado(Mobilia mobilia, BlockBehaviour.Properties propriedades) {
		super(mobilia, propriedades);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return new GuardadoBlockEntity(pos, estado);
	}

	@Override
	@SuppressWarnings("deprecation")
	public InteractionResult use(BlockState estado, Level mundo, BlockPos pos, Player jogador, InteractionHand mao, BlockHitResult acerto) {
		if (mundo.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (mundo.getBlockEntity(pos) instanceof GuardadoBlockEntity guardado) {
			jogador.openMenu(guardado);
		}
		return InteractionResult.CONSUME;
	}

	/** O item renomeado na bigorna dá o nome ao móvel (como o baú e o barril do jogo). */
	@Override
	public void setPlacedBy(Level mundo, BlockPos pos, BlockState estado, LivingEntity quem, ItemStack item) {
		if (item.hasCustomHoverName() && mundo.getBlockEntity(pos) instanceof GuardadoBlockEntity guardado) {
			guardado.setCustomName(item.getHoverName());
		}
	}

	@Override
	@SuppressWarnings("deprecation")
	public void onRemove(BlockState estado, Level mundo, BlockPos pos, BlockState novo, boolean movendo) {
		if (!estado.is(novo.getBlock())) {
			if (mundo.getBlockEntity(pos) instanceof Container c) {
				Containers.dropContents(mundo, pos, c);
				mundo.updateNeighbourForOutputSignal(pos, this);
			}
			super.onRemove(estado, mundo, pos, novo, movendo);
		}
	}

	@Override
	@SuppressWarnings("deprecation")
	public void tick(BlockState estado, ServerLevel mundo, BlockPos pos, RandomSource sorte) {
		if (mundo.getBlockEntity(pos) instanceof GuardadoBlockEntity guardado) {
			guardado.reconferir();
		}
	}

	@Override
	@SuppressWarnings("deprecation")
	public boolean hasAnalogOutputSignal(BlockState estado) {
		return true;
	}

	@Override
	@SuppressWarnings("deprecation")
	public int getAnalogOutputSignal(BlockState estado, Level mundo, BlockPos pos) {
		return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(mundo.getBlockEntity(pos));
	}
}
