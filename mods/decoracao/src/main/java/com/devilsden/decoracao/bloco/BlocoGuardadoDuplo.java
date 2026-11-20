package com.devilsden.decoracao.bloco;

import com.devilsden.decoracao.Mobilia;

import org.jetbrains.annotations.Nullable;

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
 * O GUARDADO DE DOIS BLOCOS (a Alpha jogável, a R-A2, 19/11/2026; o pedido da R-A, 4, R-A2.2): o móvel de dois blocos (BlocoMovelDuplo: a
 * cabeceira e os pés) com a ficha (o GuardadoBlockEntity) só na CABECEIRA; o clique nos pés abre a da cabeceira. O resto é o do
 * BlocoGuardado: a tela, o tique que reconfere quem está com ele aberto, o que tinha dentro solto quando a cabeceira quebra, o nome do item
 * renomeado e o sinal do comparador (na cabeceira).
 * <p>
 * Hoje nenhum móvel o usa (nenhum de dois blocos guarda): o registro o escolhe quando o GuardaDaMobilia der GUARDADO a um móvel de dois blocos
 * (a L1). Quem põe no mundo grava a tabela de loot na ficha da CABECEIRA. ⚠ É o gêmeo do BlocoGuardado: o que mudar no abrir de lá muda aqui.
 */
public class BlocoGuardadoDuplo extends BlocoMovelDuplo implements EntityBlock {
	public BlocoGuardadoDuplo(Mobilia mobilia, BlockBehaviour.Properties propriedades) {
		super(mobilia, propriedades);
	}

	/** A posição da cabeceira do móvel deste estado: a própria, ou a de trás dos pés (os pés = a cabeceira + a FACING). */
	public static BlockPos cabeceira(BlockState estado, BlockPos pos) {
		return estado.getValue(PARTE) == Parte.PES ? pos.relative(estado.getValue(FACING).getOpposite()) : pos;
	}

	/** A ficha só na cabeceira (os pés não têm). */
	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return estado.getValue(PARTE) == Parte.CABECEIRA ? new GuardadoBlockEntity(pos, estado) : null;
	}

	@Override
	@SuppressWarnings("deprecation")
	public InteractionResult use(BlockState estado, Level mundo, BlockPos pos, Player jogador, InteractionHand mao, BlockHitResult acerto) {
		if (mundo.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (mundo.getBlockEntity(cabeceira(estado, pos)) instanceof GuardadoBlockEntity guardado) {
			jogador.openMenu(guardado);
		}
		return InteractionResult.CONSUME;
	}

	/** À mão: as duas metades (o BlocoMovelDuplo) e o nome do item renomeado na ficha da cabeceira. */
	@Override
	public void setPlacedBy(Level mundo, BlockPos pos, BlockState estado, @Nullable LivingEntity quem, ItemStack item) {
		super.setPlacedBy(mundo, pos, estado, quem, item);
		if (item.hasCustomHoverName() && mundo.getBlockEntity(cabeceira(estado, pos)) instanceof GuardadoBlockEntity guardado) {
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
