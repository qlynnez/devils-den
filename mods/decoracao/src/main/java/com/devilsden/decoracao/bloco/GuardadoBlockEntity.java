package com.devilsden.decoracao.bloco;

import com.devilsden.decoracao.BlocosDaDecoracao;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O INVENTÁRIO do móvel guardado (a 3ª leva da decoração, 16/10/2026): 27 lugares, a tabela de loot sorteada na primeira vez que alguém
 * abre (a mesma do baú que a Construcao tinha posto: o Mobiliar passa a tabela e a semente), o som de abrir e de fechar (o do barril: a
 * porta de madeira ou de metal). O molde é o BarrelBlockEntity do jogo (1.20.1), sem a propriedade OPEN.
 */
public class GuardadoBlockEntity extends RandomizableContainerBlockEntity {
	private NonNullList<ItemStack> itens = NonNullList.withSize(27, ItemStack.EMPTY);
	private final ContainerOpenersCounter abertos = new ContainerOpenersCounter() {
		@Override
		protected void onOpen(Level mundo, BlockPos pos, BlockState estado) {
			GuardadoBlockEntity.this.som(SoundEvents.BARREL_OPEN);
		}

		@Override
		protected void onClose(Level mundo, BlockPos pos, BlockState estado) {
			GuardadoBlockEntity.this.som(SoundEvents.BARREL_CLOSE);
		}

		@Override
		protected void openerCountChanged(Level mundo, BlockPos pos, BlockState estado, int antes, int depois) {
		}

		@Override
		protected boolean isOwnContainer(Player jogador) {
			return jogador.containerMenu instanceof ChestMenu menu && menu.getContainer() == GuardadoBlockEntity.this;
		}
	};

	public GuardadoBlockEntity(BlockPos pos, BlockState estado) {
		super(BlocosDaDecoracao.TIPO_GUARDADO, pos, estado);
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		if (!this.trySaveLootTable(tag)) {
			ContainerHelper.saveAllItems(tag, this.itens);
		}
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		this.itens = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		if (!this.tryLoadLootTable(tag)) {
			ContainerHelper.loadAllItems(tag, this.itens);
		}
	}

	@Override
	public int getContainerSize() {
		return 27;
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.itens;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> itens) {
		this.itens = itens;
	}

	@Override
	protected Component getDefaultName() {
		return this.getBlockState().getBlock().getName();
	}

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inventario) {
		return ChestMenu.threeRows(id, inventario, this);
	}

	@Override
	public void startOpen(Player jogador) {
		if (!this.remove && !jogador.isSpectator()) {
			this.abertos.incrementOpeners(jogador, this.getLevel(), this.getBlockPos(), this.getBlockState());
		}
	}

	@Override
	public void stopOpen(Player jogador) {
		if (!this.remove && !jogador.isSpectator()) {
			this.abertos.decrementOpeners(jogador, this.getLevel(), this.getBlockPos(), this.getBlockState());
		}
	}

	/** O tique agendado: confere quem ainda está com o móvel aberto (o som de fechar). */
	void reconferir() {
		if (!this.remove) {
			this.abertos.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
		}
	}

	private void som(SoundEvent som) {
		if (this.level == null) {
			return;
		}
		BlockPos p = this.worldPosition;
		this.level.playSound(null, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, som, SoundSource.BLOCKS, 0.5F,
				this.level.random.nextFloat() * 0.1F + 0.9F);
	}
}
