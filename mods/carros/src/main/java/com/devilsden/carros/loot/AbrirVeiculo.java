package com.devilsden.carros.loot;

import java.util.OptionalInt;

import org.jetbrains.annotations.Nullable;

import com.devilsden.carros.bloco.CarroBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * O CLIQUE QUE ABRE O VEÍCULO (a L2 da Alpha jogável, o pacote 1, 20/11/2026): o use do bloco do meio (BlocoCarro) e o dos pedaços
 * (ParteDoCarro, que acha o meio) chegam aqui com o ponto clicado. O lado do clique escolhe o compartimento (CompartimentosDoVeiculo); sem
 * compartimento, o clique passa (a mão faz o de sempre). Abrir é a tela do inventário, na hora, sem animação (o dono: só a criatura se
 * mexe): o sorteio na abertura (o LootDoVeiculo), a tela pelos lugares e o sinal da tampa (a porta aberta 2 na ficha).
 */
public final class AbrirVeiculo {
	private AbrirVeiculo() {
	}

	/**
	 * O use: o veículo cujo bloco da ficha está em 'mestre', clicado no ponto 'ponto' (o hit do jogo). No cliente, só a resposta (o braço
	 * mexe quando há o que abrir: a conta é a mesma, pela ficha que o cliente tem); no servidor, abre.
	 */
	public static InteractionResult usar(Level level, BlockPos mestre, Player jogador, Vec3 ponto) {
		if (!(level.getBlockEntity(mestre) instanceof CarroBlockEntity ficha)) {
			return InteractionResult.PASS;
		}
		Compartimento k = CompartimentosDoVeiculo.doClique(ficha.carro(), ponto.x, ponto.y, ponto.z);
		if (k == null) {
			return InteractionResult.PASS;
		}
		if (!(level instanceof ServerLevel servidor) || !(jogador instanceof ServerPlayer sp)) {
			return InteractionResult.SUCCESS;
		}
		abrir(servidor, ficha, k, sp, ponto);
		return InteractionResult.CONSUME;
	}

	/**
	 * Abre o compartimento 'k' da ficha para o jogador: o plano na primeira vez (o veículo de antes da L2), o sorteio da tabela (uma vez só),
	 * a tela e, se o compartimento fica atrás da tampa, o sinal. Devolve o contêiner aberto, ou null (a tela não abriu).
	 */
	@Nullable
	public static ContainerDoVeiculo abrir(ServerLevel level, CarroBlockEntity ficha, Compartimento k, ServerPlayer jogador, Vec3 ponto) {
		LootDoVeiculo.Guarda g = ficha.lootPlanejado(level.getSeed()).guarda(k);
		g.desembrulhar(level, ponto, jogador);
		ficha.setChanged();
		ContainerDoVeiculo c = new ContainerDoVeiculo(ficha, g, ponto);
		OptionalInt aberta = jogador.openMenu(new SimpleMenuProvider((id, inventario, quem) -> menu(id, inventario, c), Component.translatable(k.chave())));
		if (aberta.isEmpty()) {
			return null;
		}
		if (k.tampa()) {
			ficha.sinalDaTampa();
		}
		return c;
	}

	/** A tela do jogo pelos lugares: o funil (5), o 3 × 3 (9), o baú de 2 fileiras (18) e o de 3 (27). */
	public static AbstractContainerMenu menu(int id, Inventory inventario, Container c) {
		return switch (c.getContainerSize()) {
			case 5 -> new HopperMenu(id, inventario, c);
			case 9 -> new DispenserMenu(id, inventario, c);
			case 18 -> new ChestMenu(MenuType.GENERIC_9x2, id, inventario, c, 2);
			default -> ChestMenu.threeRows(id, inventario, c);
		};
	}
}
