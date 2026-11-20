package com.devilsden.dev.gametest;

import java.util.List;

import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.devilsden.ruinas.loot.Vasculhar;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * OS GAMETESTS DA L0 (o tronco do loot da Alpha, 20/11/2026): o bloco que se vasculha, posto à mão, nasce "já revirado" (a ressalva da L3:
 * sem isto, quebrar e pôr de novo daria o loot outra vez, sem fim). O gancho é o UseBlockCallback do Vasculhar.registrar(): ele marca o
 * lugar no anexo do chunk ANTES de o jogo pôr o bloco, e o vasculhar olha a marca primeiro, para qualquer bloco.
 */
public class GameTestsL0 implements FabricGameTest {
	/** O chão do teste e o acerto no topo dele (o clique de pôr um bloco em cima). */
	private static BlockHitResult acertoNoChao(GameTestHelper t) {
		BlockPos chao = t.absolutePos(new BlockPos(2, 0, 2));
		t.getLevel().setBlock(chao, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
		return new BlockHitResult(Vec3.atCenterOf(chao).add(0, 0.5, 0), Direction.UP, chao, false);
	}

	private static int itensPerto(GameTestHelper t, BlockPos pos) {
		return t.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3)).size();
	}

	/** O mecanismo, com um bloco qualquer no filtro: o lugar da colocação fica marcado, e o bloco posto ali dá "já foi revirado", sem soltar. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oBlocoPostoAMaoNasceRevirado(GameTestHelper t) {
		ServerLevel level = t.getLevel();
		BlockHitResult acerto = acertoNoChao(t);
		Player jogador = t.makeMockPlayer();
		jogador.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.BARREL.asItem()));
		BlockPos onde = Vasculhar.marcarAoPor(level, jogador, InteractionHand.MAIN_HAND, acerto, bloco -> bloco == Blocks.BARREL);
		t.assertTrue(onde != null && onde.equals(acerto.getBlockPos().above()), "o lugar da colocação: " + onde);
		t.assertTrue(Vasculhar.jaVasculhado(level, onde), "o lugar da colocação não ficou marcado");
		level.setBlock(onde, Blocks.BARREL.defaultBlockState(), Block.UPDATE_ALL);
		int antes = itensPerto(t, onde);
		Vasculhar.Resultado r = Vasculhar.vasculhar(level, onde, jogador, Direction.UP, TabelasDoLoot.vasculhar(TabelasDoLoot.Papel.COMIDA), 1.0,
				null);
		t.assertTrue(r == Vasculhar.Resultado.JA_VASCULHADO, "o bloco posto à mão deu " + r);
		t.assertTrue(itensPerto(t, onde) == antes, "o bloco posto à mão soltou");
		// o item de outro bloco (fora do filtro) não marca nada
		jogador.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.STONE.asItem()));
		t.assertTrue(Vasculhar.marcarAoPor(level, jogador, InteractionHand.MAIN_HAND, acerto, bloco -> bloco == Blocks.BARREL) == null,
				"o item fora do filtro marcou");
		t.succeed();
	}

	/** O gancho de verdade (o UseBlockCallback, pela tag devilsden_ruinas:vasculhaveis), com o 1º bloco da tag; a tag vazia não tem o que provar. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oGanchoMarcaOsBlocosDaTag(GameTestHelper t) {
		ServerLevel level = t.getLevel();
		List<Block> daTag = BuiltInRegistries.BLOCK.getTag(Vasculhar.vasculhaveis()).map(s -> s.stream().map(Holder::value).toList())
				.orElse(List.of());
		if (daTag.isEmpty()) {
			t.succeed();
			return;
		}
		Block bloco = daTag.get(0);
		BlockHitResult acerto = acertoNoChao(t);
		Player jogador = t.makeMockPlayer();
		jogador.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(bloco.asItem()));
		UseBlockCallback.EVENT.invoker().interact(jogador, level, InteractionHand.MAIN_HAND, acerto);
		BlockPos onde = acerto.getBlockPos().above();
		t.assertTrue(bloco.asItem() == net.minecraft.world.item.Items.AIR || Vasculhar.jaVasculhado(level, onde),
				BuiltInRegistries.BLOCK.getKey(bloco) + ": o lugar da colocação não ficou marcado pelo gancho");
		t.succeed();
	}
}
