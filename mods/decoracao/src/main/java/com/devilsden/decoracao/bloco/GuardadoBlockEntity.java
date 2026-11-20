package com.devilsden.decoracao.bloco;

import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.GuardaDaMobilia;
import com.devilsden.decoracao.MateriaisDaMobilia;
import com.devilsden.nucleo.som.SonsDosMateriais;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O INVENTÁRIO do móvel guardado (a 3ª leva da decoração, 16/10/2026): 27 lugares, a tabela de loot sorteada na primeira vez que alguém
 * abre (a mesma do baú que a Construcao tinha posto: o Mobiliar passa a tabela e a semente), o som de abrir e de fechar (o do barril: a
 * porta de madeira ou de metal). O molde é o BarrelBlockEntity do jogo (1.20.1), sem a propriedade OPEN.
 * <p>
 * O TAMANHO pelo móvel (a R-A2 da Alpha, 19/11/2026): os lugares saem do GuardaDaMobilia, no getContainerSize, ao nascer e no load.
 * <p>
 * A TELA de cada tamanho (a L1, o pacote 2, 20/11/2026; o plano 2.2): 5 o funil (HopperMenu), 9 o ejetor (DispenserMenu, 3 × 3), 18 o baú de
 * 2 fileiras, 27 o de 3 (e as de 4 a 6 fileiras, que nenhum móvel usa ainda): {@link #menu}. O ChestMenu.threeRows recusa o contêiner menor
 * (o checkContainerSize). O isOwnContainer reconhece a tela pela VAGA (o contêiner do 1º lugar é este: Slot.container), não pela classe do
 * menu: antes só reconhecia o ChestMenu, e no funil e no ejetor o tique que reconfere quem está com o móvel aberto contaria 0, tocaria o som
 * de fechar com a tela aberta e emitiria o CONTAINER_CLOSE (ContainerOpenersCounter.java:63-66).
 * <p>
 * O SOM de abrir e de fechar pelo MATERIAL do móvel (o MateriaisDaMobilia da variante, no SonsDosMateriais do núcleo, que a S0 enche; até
 * ela, o do barril para todos). A contagem dos sons ({@link #sonsDeAbrir}, {@link #sonsDeFechar}) é a prova do GameTestsL1 (não se grava).
 */
public class GuardadoBlockEntity extends RandomizableContainerBlockEntity {
	private NonNullList<ItemStack> itens;
	/** Os sons de abrir e de fechar tocados desde que a ficha carregou (a prova do GameTestsL1; não se grava). */
	private int sonsDeAbrir;
	private int sonsDeFechar;
	private final ContainerOpenersCounter abertos = new ContainerOpenersCounter() {
		@Override
		protected void onOpen(Level mundo, BlockPos pos, BlockState estado) {
			GuardadoBlockEntity.this.sonsDeAbrir++;
			GuardadoBlockEntity.this.som(true);
		}

		@Override
		protected void onClose(Level mundo, BlockPos pos, BlockState estado) {
			GuardadoBlockEntity.this.sonsDeFechar++;
			GuardadoBlockEntity.this.som(false);
		}

		@Override
		protected void openerCountChanged(Level mundo, BlockPos pos, BlockState estado, int antes, int depois) {
		}

		@Override
		protected boolean isOwnContainer(Player jogador) {
			return GuardadoBlockEntity.this.ehATelaDeste(jogador.containerMenu);
		}
	};

	public GuardadoBlockEntity(BlockPos pos, BlockState estado) {
		super(BlocosDaDecoracao.TIPO_GUARDADO, pos, estado);
		this.itens = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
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

	/** Os lugares do móvel (o GuardaDaMobilia); o bloco que não é móvel, ou o móvel sem ficha, fica com os 27 de antes. */
	@Override
	public int getContainerSize() {
		int lugares = this.getBlockState().getBlock() instanceof BlocoMovel b ? GuardaDaMobilia.lugares(b.mobilia) : 0;
		return lugares > 0 ? lugares : GuardaDaMobilia.LUGARES_DE_HOJE;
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
		return menu(id, inventario, this);
	}

	/**
	 * A tela do jogo para o contêiner pelo tamanho dele (os GuardaDaMobilia.TAMANHOS_COM_TELA): 5 o funil, 9 o ejetor, 18 a 54 o baú de 2 a 6
	 * fileiras. O tamanho sem tela é erro (o GuardaDaMobilia não o aceita).
	 */
	public static AbstractContainerMenu menu(int id, Inventory inventario, Container conteiner) {
		int lugares = conteiner.getContainerSize();
		return switch (lugares) {
			case 5 -> new HopperMenu(id, inventario, conteiner);
			case 9 -> new DispenserMenu(id, inventario, conteiner);
			case 18 -> new ChestMenu(MenuType.GENERIC_9x2, id, inventario, conteiner, 2);
			case 27 -> ChestMenu.threeRows(id, inventario, conteiner);
			case 36 -> new ChestMenu(MenuType.GENERIC_9x4, id, inventario, conteiner, 4);
			case 45 -> new ChestMenu(MenuType.GENERIC_9x5, id, inventario, conteiner, 5);
			case 54 -> ChestMenu.sixRows(id, inventario, conteiner);
			default -> throw new IllegalStateException("o guardado de " + lugares + " lugares não tem a tela do jogo (5, 9 ou 9 por fileira)");
		};
	}

	/** A tela é a deste móvel? Pela vaga: o contêiner do 1º lugar (qualquer menu: o funil, o ejetor, o baú). */
	public boolean ehATelaDeste(AbstractContainerMenu menu) {
		return menu != null && !menu.slots.isEmpty() && menu.slots.get(0).container == this;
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

	/** Quantas vezes o som de abrir tocou desde que a ficha carregou (a prova do GameTestsL1). */
	public int sonsDeAbrir() {
		return this.sonsDeAbrir;
	}

	/** Quantas vezes o som de fechar tocou desde que a ficha carregou (a prova: nenhum com a tela aberta). */
	public int sonsDeFechar() {
		return this.sonsDeFechar;
	}

	/** O som de abrir ou de fechar pelo material do móvel (a variante do estado); o do barril no bloco que não é móvel. */
	private void som(boolean abrir) {
		if (this.level == null) {
			return;
		}
		SoundEvent som;
		if (this.getBlockState().getBlock() instanceof BlocoMovel b) {
			var material = MateriaisDaMobilia.material(b.mobilia, BlocoMovel.variante(this.getBlockState()));
			som = abrir ? SonsDosMateriais.abrir(material) : SonsDosMateriais.fechar(material);
		} else {
			som = abrir ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE;
		}
		BlockPos p = this.worldPosition;
		this.level.playSound(null, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, som, SoundSource.BLOCKS, 0.5F,
				this.level.random.nextFloat() * 0.1F + 0.9F);
	}
}
