package com.devilsden.dev.gametest;

import org.jetbrains.annotations.Nullable;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.carros.loot.AbrirVeiculo;
import com.devilsden.carros.loot.CompartimentosDoVeiculo;
import com.devilsden.carros.loot.ContainerDoVeiculo;
import com.devilsden.carros.loot.LootDoVeiculo;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Os GameTests da L2: o loot nos veículos (a Alpha jogável, o pacote 1, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l2.md,
 * a seção 4). SÓ a L2 escreve aqui (as famílias dev-l2 e dev-gt-l2). Rodam no trem, depois do build: gradlew.bat :dev:runGametest (um mundo
 * plano novo, no criativo).
 * <p>
 * O que provam no jogo de verdade: a traseira do ônibus e a do caminhão-baú abrem por trás com o jogador a mais de 5 blocos do bloco da
 * ficha (a caixa do ContainerOpenersCounter do jogo) e a tela fica aberta 10 s (o ServerPlayer.tick confere o stillValid a cada tique);
 * longe do ponto clicado, ela fecha; a ficha que vai ao cliente (a atualização e o pacote do chunk) não leva o loot; quebrar derrama. Os
 * veículos ficam no alto (o ALTO acima do teste), longe do chão dos testes das outras frentes, e saem no fim.
 */
public class GameTestsL2 implements FabricGameTest {
	/** A altura acima do teste onde os veículos ficam. */
	static final int ALTO = 40;

	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
	public void aTraseiraDoOnibusFicaAberta(GameTestHelper ajudante) {
		traseiraFicaAberta(ajudante, TipoDeCarro.ONIBUS, ALTO);
	}

	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
	public void aTraseiraDoCaminhaoBauFicaAberta(GameTestHelper ajudante) {
		traseiraFicaAberta(ajudante, TipoDeCarro.CAMINHAO_BAU, ALTO + 12);
	}

	/** Quebrar o veículo derrama o que ele guarda (o porta-malas com um pão posto à mão, mais o que a tabela der). */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
	public void quebrarDerrama(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		Carro c = por(ajudante, TipoDeCarro.SEDA, ALTO + 24);
		CarroBlockEntity be = ficha(level, c);
		ajudante.assertTrue(be != null, "o sedã sem a ficha");
		be.planejarLoot(level.getSeed(), true);
		LootDoVeiculo loot = be.lootPlanejado(level.getSeed());
		for (LootDoVeiculo.Guarda g : loot.guardas()) {
			g.desembrulhar(level, Vec3.atCenterOf(be.getBlockPos()), null);
		}
		// um pão posto à mão no 1º lugar do 1º compartimento: nunca vazio
		loot.guardas().iterator().next().itens().set(0, new ItemStack(Items.BREAD));
		int tinha = 0;
		for (LootDoVeiculo.Guarda g : loot.guardas()) {
			for (ItemStack s : g.itens()) {
				tinha += s.getCount();
			}
		}
		AABB caixa = new AABB(be.getBlockPos()).inflate(TipoDeCarro.ALCANCE + 2);
		int antes = 0;
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			antes += e.getItem().getCount();
		}
		level.destroyBlock(be.getBlockPos(), false);
		int caiu = -antes;
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			caiu += e.getItem().getCount();
			e.discard();
		}
		ajudante.assertTrue(caiu == tinha, "quebrar derramou " + caiu + " itens de " + tinha);
		ajudante.assertTrue(level.getBlockEntity(be.getBlockPos()) == null, "a ficha ficou depois de quebrar");
		ajudante.succeed();
	}

	private static void traseiraFicaAberta(GameTestHelper ajudante, TipoDeCarro tipo, int alto) {
		ServerLevel level = ajudante.getLevel();
		Carro c = por(ajudante, tipo, alto);
		CarroBlockEntity be = ficha(level, c);
		ajudante.assertTrue(be != null, tipo.nome() + " sem a ficha");
		be.planejarLoot(level.getSeed(), true);
		// o clique logo atrás da traseira, e o jogador 1,2 bloco para fora dele
		double meio = tipo.comprimento / 32.0;
		double[] p = CompartimentosDoVeiculo.noMundo(be.carro(), 0, 0.6, meio + 0.1);
		double[] o = CompartimentosDoVeiculo.noMundo(be.carro(), 0, 0, meio + 1.2);
		Vec3 ponto = new Vec3(p[0], p[1], p[2]);
		ServerPlayer jogador = ajudante.makeMockServerPlayerInLevel();
		jogador.moveTo(o[0], c.chao(), o[2], 0, 0);
		BlockPos f = be.getBlockPos();
		double aFicha = Math.sqrt(jogador.distanceToSqr(f.getX() + 0.5, f.getY() + 0.5, f.getZ() + 0.5));
		ajudante.assertTrue(aFicha > 5, tipo.nome() + ": o jogador a " + aFicha + " blocos da ficha (o teste pede mais de 5)");
		InteractionResult r = AbrirVeiculo.usar(level, f, jogador, ponto);
		ajudante.assertTrue(r == InteractionResult.CONSUME, tipo.nome() + ": o clique por trás deu " + r);
		AbstractContainerMenu menu = jogador.containerMenu;
		ajudante.assertTrue(menu != jogador.inventoryMenu && menu.slots.get(0).container instanceof ContainerDoVeiculo,
				tipo.nome() + ": a tela não é a do compartimento");
		// a ficha que vai ao cliente: nem a atualização nem o pacote do chunk (o getUpdateTag) levam o loot
		ajudante.assertTrue(be.saveWithoutMetadata().contains(LootDoVeiculo.ETIQUETA), "o disco sem o loot");
		ajudante.assertFalse(be.getUpdateTag().contains(LootDoVeiculo.ETIQUETA), "o getUpdateTag com o loot");
		ClientboundBlockEntityDataPacket pacote = ClientboundBlockEntityDataPacket.create(be);
		ajudante.assertTrue(pacote.getTag() == null || !pacote.getTag().contains(LootDoVeiculo.ETIQUETA), "a atualização com o loot");
		// 10 s depois, a mesma tela; depois, o jogador longe do ponto, e ela fecha no tique seguinte
		ajudante.runAfterDelay(200, () -> {
			ajudante.assertTrue(jogador.containerMenu == menu, tipo.nome() + ": a tela fechou antes de 10 s");
			ajudante.assertTrue(menu.stillValid(jogador), tipo.nome() + ": o stillValid falhou aos 10 s");
			jogador.moveTo(o[0] + 30, c.chao(), o[2], 0, 0);
		});
		ajudante.runAfterDelay(206, () -> {
			ajudante.assertTrue(jogador.containerMenu == jogador.inventoryMenu, tipo.nome() + ": longe do ponto, a tela não fechou");
			level.getServer().getPlayerList().remove(jogador);
			tirar(level, c);
			ajudante.succeed();
		});
	}

	/** Põe o veículo de frente para o sul (o rumo 0) no chão de pedra, 'alto' acima do teste, e devolve o Carro posto. */
	static Carro por(GameTestHelper ajudante, TipoDeCarro tipo, int alto) {
		ServerLevel level = ajudante.getLevel();
		BlockPos base = ajudante.absolutePos(new BlockPos(1, alto, 1));
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int meio = tipo.comprimento / 32 + 2;
		for (int x = base.getX() - 3; x <= base.getX() + 3; x++) {
			for (int z = base.getZ() - meio; z <= base.getZ() + meio; z++) {
				level.setBlock(pos.set(x, base.getY() - 1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
			}
		}
		Carro c = new Carro(tipo, base.getX() + 0.5, base.getZ() + 0.5, base.getY(), 0, 0, 0, Postura.Apoio.CHAO, 0x8E8F86, -1, 1, 0, 0, -1, -1, 0, 0,
				0, 7L);
		for (int chx = Math.floorDiv(base.getX() - 3, 16); chx <= Math.floorDiv(base.getX() + 3, 16); chx++) {
			for (int chz = Math.floorDiv(base.getZ() - meio, 16); chz <= Math.floorDiv(base.getZ() + meio, 16); chz++) {
				Estacionar.colocar(level, c, Mecanismo.REPOUSO, chx * 16, chz * 16, pos, null);
			}
		}
		return c;
	}

	/** A ficha do veículo posto (a coluna do meio), ou null. */
	@Nullable
	static CarroBlockEntity ficha(ServerLevel level, Carro c) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (cel.x() == c.mestreX() && cel.z() == c.mestreZ() && level.getBlockEntity(new BlockPos(cel.x(), cel.y(), cel.z())) instanceof CarroBlockEntity be) {
				return be;
			}
		}
		return null;
	}

	/** Tira o veículo sem derramar (o Clearable antes do ar) e o chão de pedra. */
	static void tirar(ServerLevel level, Carro c) {
		CarroBlockEntity be = ficha(level, c);
		if (be != null) {
			be.clearContent();
			level.setBlock(be.getBlockPos(), Blocks.AIR.defaultBlockState(), 3);
		}
	}
}
