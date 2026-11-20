package com.devilsden.carros.loot;

import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/**
 * O CONTÊINER DO COMPARTIMENTO, um por jogador que abre (a L2 da Alpha jogável, o pacote 1, 20/11/2026; a crítica técnica M9): os itens são
 * os do {@link LootDoVeiculo.Guarda} da ficha (dois jogadores no mesmo porta-malas veem a mesma lista), e a tela vale enquanto o jogador
 * está a até {@link #DISTANCIA} blocos do PONTO CLICADO, guardado ao abrir.
 * <p>
 * Por que não o do jogo: o Container.stillValidBlockEntity mede até o bloco da ficha (Container.java:78-91), e o ContainerOpenersCounter
 * procura o jogador numa caixa de 5 blocos em volta dele (ContainerOpenersCounter.java:45-51); na traseira do ônibus, do caminhão e do vagão
 * (de 6 a 11 blocos do meio), a tela abriria e fecharia no tique seguinte. Aqui a conta é do ponto, e os sons de abrir e de fechar e os
 * eventos de jogo (a escuta da criatura) saem dele.
 */
public final class ContainerDoVeiculo implements Container {
	/** Até onde a tela vale, do ponto clicado (os 8 blocos do jogo: Container.DEFAULT_DISTANCE_LIMIT). */
	public static final int DISTANCIA = Container.DEFAULT_DISTANCE_LIMIT;
	/** O material do veículo para o som de abrir e de fechar (a carroceria; a S0 dá o som de cada material no SonsDosMateriais). */
	public static final Material MATERIAL = Material.CHAPA;

	private final CarroBlockEntity ficha;
	private final LootDoVeiculo.Guarda guarda;
	private final Vec3 ponto;

	public ContainerDoVeiculo(CarroBlockEntity ficha, LootDoVeiculo.Guarda guarda, Vec3 ponto) {
		this.ficha = ficha;
		this.guarda = guarda;
		this.ponto = ponto;
	}

	/** O ponto clicado (de onde a distância conta e os sons saem). */
	public Vec3 ponto() {
		return this.ponto;
	}

	public LootDoVeiculo.Guarda guarda() {
		return this.guarda;
	}

	public CarroBlockEntity ficha() {
		return this.ficha;
	}

	@Override
	public int getContainerSize() {
		return this.guarda.lugares();
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack s : this.guarda.itens()) {
			if (!s.isEmpty()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack getItem(int i) {
		return i >= 0 && i < this.guarda.lugares() ? this.guarda.itens().get(i) : ItemStack.EMPTY;
	}

	@Override
	public ItemStack removeItem(int i, int quantos) {
		ItemStack tirado = ContainerHelper.removeItem(this.guarda.itens(), i, quantos);
		if (!tirado.isEmpty()) {
			this.setChanged();
		}
		return tirado;
	}

	@Override
	public ItemStack removeItemNoUpdate(int i) {
		return ContainerHelper.takeItem(this.guarda.itens(), i);
	}

	@Override
	public void setItem(int i, ItemStack pilha) {
		this.guarda.itens().set(i, pilha);
		if (pilha.getCount() > this.getMaxStackSize()) {
			pilha.setCount(this.getMaxStackSize());
		}
		this.setChanged();
	}

	@Override
	public void setChanged() {
		this.ficha.setChanged();
	}

	/** A ficha ainda é a do mundo e o jogador está a até {@link #DISTANCIA} blocos do ponto clicado. */
	@Override
	public boolean stillValid(Player jogador) {
		return valeAinda(this.ficha, this.ponto, jogador);
	}

	/** A conta do stillValid (a ficha no mundo e a distância ao ponto): o GameTest e o comando do dev a leem. */
	public static boolean valeAinda(CarroBlockEntity ficha, Vec3 ponto, Player jogador) {
		Level level = ficha.getLevel();
		if (level == null || ficha.isRemoved() || level.getBlockEntity(ficha.getBlockPos()) != ficha) {
			return false;
		}
		return jogador.distanceToSqr(ponto) <= DISTANCIA * DISTANCIA;
	}

	@Override
	public void startOpen(Player jogador) {
		if (jogador.isSpectator()) {
			return;
		}
		if (this.guarda.olhando++ == 0) {
			this.soar(jogador, SonsDosMateriais.abrir(MATERIAL), GameEvent.CONTAINER_OPEN);
		}
	}

	@Override
	public void stopOpen(Player jogador) {
		if (jogador.isSpectator()) {
			return;
		}
		this.guarda.olhando = Math.max(0, this.guarda.olhando - 1);
		if (this.guarda.olhando == 0) {
			this.soar(jogador, SonsDosMateriais.fechar(MATERIAL), GameEvent.CONTAINER_CLOSE);
		}
	}

	/** O som e o evento de jogo no ponto clicado (o abrir e o fechar). */
	private void soar(Player jogador, SoundEvent som, GameEvent evento) {
		Level level = this.ficha.getLevel();
		if (level == null || level.isClientSide) {
			return;
		}
		level.playSound(null, this.ponto.x, this.ponto.y, this.ponto.z, som, SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
		level.gameEvent(jogador, evento, this.ponto);
	}

	@Override
	public void clearContent() {
		this.guarda.itens().clear();
		this.setChanged();
	}
}
