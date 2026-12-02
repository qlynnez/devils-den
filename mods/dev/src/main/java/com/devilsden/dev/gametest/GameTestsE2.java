package com.devilsden.dev.gametest;

import com.devilsden.criaturas.noite.EstadoDaNoite;
import com.devilsden.criaturas.noite.KitDaPrimeiraNoite;
import com.devilsden.criaturas.noite.TesteDoDiretor;
import com.devilsden.ruinas.nether.DiretorDoNether;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Mob;
import com.devilsden.terra.RegrasDoNether;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * OS GAMETESTS DA ETAPA 2 DO TOPO DO NETHER (02/12/2026; a especificação, seção 7.1, com as correções dos críticos: os testes num lote próprio,
 * com o {@code @BeforeBatch} e o {@code @AfterBatch}, e o controle em outro; o piglin com o {@code setImmuneToZombification(true)}, porque o
 * mundo plano dos testes não é do tipo do ermo; a espada por um booleano calculado no aoEntrar). A estrutura de teste não é do tipo do ermo:
 * o {@code PiglinSemTrocaMixin} lê a chave {@link RegrasDoNether#forcarNosTestes}, que cada lote daqui LIGA no começo e DESLIGA no fim (o
 * {@code @AfterBatch} roda também quando o teste falha). CADA TESTE NUM LOTE SÓ DELE: o piglin de um teste caçaria o jogador do outro.
 * <ol>
 * <li>o jogador com o peitoral de ouro e um piglin adulto a 6 blocos: em até 100 tiques, o ATTACK_TARGET do piglin é o jogador;</li>
 * <li>um lingote largado a 2 blocos do piglin: em 200 tiques ele não pega e não ganha o ADMIRING_ITEM;</li>
 * <li>o {@code mobInteract} com o lingote na mão devolve PASS e não tira o lingote;</li>
 * <li>um porkchop no chão: o piglin pega (a comida segue como o jogo);</li>
 * <li>o controle, com a chave desligada: o piglin do jogo não ataca quem usa ouro;</li>
 * <li>o kit: com a espada (o tipo do ermo), 1 espada de madeira; sem, nenhuma; e o mundo plano não é do tipo do ermo.</li>
 * </ol>
 */
public class GameTestsE2 implements FabricGameTest {
	static void ligar(ServerLevel l) {
		RegrasDoNether.forcarNosTestes = true;
	}

	static void desligar(ServerLevel l) {
		RegrasDoNether.forcarNosTestes = false;
	}

	@BeforeBatch(batch = "e2_ouro")
	public void antesOuro(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "e2_ouro")
	public void depoisOuro(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "e2_lingote")
	public void antesLingote(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "e2_lingote")
	public void depoisLingote(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "e2_troca")
	public void antesTroca(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "e2_troca")
	public void depoisTroca(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "e2_comida")
	public void antesComida(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "e2_comida")
	public void depoisComida(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "e2_controle")
	public void antesControle(ServerLevel l) {
		desligar(l);
	}

	/** Um piglin adulto e armado, pelo caminho do diretor, que não vira zumbi no mundo plano. */
	static Piglin piglin(GameTestHelper ajudante, BlockPos relativo) {
		BlockPos p = ajudante.absolutePos(relativo);
		Piglin piglin = (Piglin) DiretorDoNether.criar(ajudante.getLevel(), Mob.PIGLIN, p, 0.0, 0.0, MobSpawnType.COMMAND);
		ajudante.assertTrue(piglin != null, "o piglin não nasceu");
		piglin.setImmuneToZombification(true);
		ajudante.assertTrue(!piglin.isBaby(), "o piglin nasceu bebê");
		ajudante.assertTrue(!piglin.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty(), "o piglin nasceu sem arma");
		return piglin;
	}

	/** 1: o ouro não protege. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e2_ouro", timeoutTicks = 140)
	public void oPiglinAtacaQuemUsaOuro(GameTestHelper ajudante) {
		ServerPlayer j = GameTestsV5.jogador(ajudante, new BlockPos(1, 1, 1));
		j.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE));
		Piglin piglin = piglin(ajudante, new BlockPos(7, 1, 1));
		GameTestsV0.aoFim(ajudante, 140, j, piglin);
		ajudante.succeedWhen(() -> {
			ajudante.assertTrue(piglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map(a -> a == j).orElse(false),
					"o piglin não mirou o jogador de peitoral de ouro");
			GameTestsV0.tirar(ajudante, j, piglin);
		});
	}

	/** 2: o lingote no chão fica no chão. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e2_lingote", timeoutTicks = 260)
	public void oPiglinNaoPegaOLingote(GameTestHelper ajudante) {
		Piglin piglin = piglin(ajudante, new BlockPos(1, 1, 1));
		ItemEntity lingote = ajudante.spawnItem(Items.GOLD_INGOT, new BlockPos(3, 1, 1));
		GameTestsV0.aoFim(ajudante, 260, piglin, lingote);
		ajudante.runAfterDelay(200, () -> {
			ajudante.assertTrue(!lingote.isRemoved(), "o piglin pegou o lingote");
			ajudante.assertTrue(!piglin.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_ITEM), "o piglin admirou o ouro");
			ajudante.assertTrue(piglin.getOffhandItem().isEmpty() || !piglin.getOffhandItem().is(Items.GOLD_INGOT), "o lingote na mão dele");
			GameTestsV0.tirar(ajudante, piglin, lingote);
			ajudante.succeed();
		});
	}

	/** 3: dar o lingote na mão não faz nada. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e2_troca", timeoutTicks = 60)
	public void darOLingoteNaoFazNada(GameTestHelper ajudante) {
		ServerPlayer j = GameTestsV5.jogador(ajudante, new BlockPos(1, 1, 1));
		Piglin piglin = piglin(ajudante, new BlockPos(2, 1, 1));
		j.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GOLD_INGOT, 5));
		InteractionResult r = piglin.mobInteract(j, InteractionHand.MAIN_HAND);
		ajudante.assertTrue(r == InteractionResult.PASS, "o mobInteract devolveu " + r);
		ajudante.assertTrue(j.getMainHandItem().is(Items.GOLD_INGOT) && j.getMainHandItem().getCount() == 5, "tirou o lingote: "
				+ j.getMainHandItem());
		ajudante.assertTrue(!piglin.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_ITEM), "o piglin admirou o ouro");
		GameTestsV0.tirar(ajudante, j, piglin);
		ajudante.succeed();
	}

	/** 4: a comida segue como o jogo. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e2_comida", timeoutTicks = 300)
	public void oPiglinPegaAComida(GameTestHelper ajudante) {
		Piglin piglin = piglin(ajudante, new BlockPos(1, 1, 1));
		ItemEntity carne = ajudante.spawnItem(Items.PORKCHOP, new BlockPos(3, 1, 1));
		GameTestsV0.aoFim(ajudante, 300, piglin, carne);
		ajudante.succeedWhen(() -> {
			ajudante.assertTrue(carne.isRemoved(), "o piglin não pegou o porkchop");
			GameTestsV0.tirar(ajudante, piglin);
		});
	}

	/** 5: o controle, sem a chave: o piglin do jogo não ataca quem usa ouro (100 tiques). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e2_controle", timeoutTicks = 160)
	public void oControleSemAChave(GameTestHelper ajudante) {
		ServerPlayer j = GameTestsV5.jogador(ajudante, new BlockPos(1, 1, 1));
		j.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE));
		Piglin piglin = piglin(ajudante, new BlockPos(7, 1, 1));
		GameTestsV0.aoFim(ajudante, 160, j, piglin);
		ajudante.runAfterDelay(100, () -> {
			ajudante.assertTrue(!RegrasDoNether.forcarNosTestes, "a chave ligada no controle");
			ajudante.assertTrue(piglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map(a -> a != j).orElse(true),
					"sem a chave, o piglin atacou quem usa ouro");
			GameTestsV0.tirar(ajudante, j, piglin);
			ajudante.succeed();
		});
	}

	/** 6: a espada de madeira do kit, pelo booleano do aoEntrar. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e2_kit")
	public void aEspadaDoKit(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		ajudante.assertTrue(!KitDaPrimeiraNoite.comEspada(level), "o mundo plano dos testes não é do tipo do ermo");
		ServerPlayer com = GameTestsV5.jogador(ajudante, new BlockPos(1, 1, 1));
		EstadoDaNoite.Jogador ec = TesteDoDiretor.jogador(level, com.getUUID());
		ajudante.assertTrue(KitDaPrimeiraNoite.darSeFalta(com, ec, true), "o kit não saiu");
		ajudante.assertTrue(com.getInventory().countItem(Items.WOODEN_SWORD) == 1, "as espadas: " + com.getInventory().countItem(Items.WOODEN_SWORD));
		ajudante.assertTrue(com.getInventory().countItem(Items.TORCH) == 4 && com.getInventory().countItem(Items.BREAD) == 2, "o resto do kit");
		ajudante.assertTrue(!KitDaPrimeiraNoite.darSeFalta(com, ec, true), "o kit saiu duas vezes");
		ajudante.assertTrue(com.getInventory().countItem(Items.WOODEN_SWORD) == 1, "espada a mais");
		ServerPlayer sem = GameTestsV5.jogador(ajudante, new BlockPos(3, 1, 1));
		EstadoDaNoite.Jogador es = TesteDoDiretor.jogador(level, sem.getUUID());
		ajudante.assertTrue(KitDaPrimeiraNoite.darSeFalta(sem, es, KitDaPrimeiraNoite.comEspada(level)), "o kit não saiu (sem espada)");
		ajudante.assertTrue(sem.getInventory().countItem(Items.WOODEN_SWORD) == 0, "a espada fora do tipo do ermo");
		GameTestsV5.sair(ajudante, com);
		GameTestsV5.sair(ajudante, sem);
		ajudante.succeed();
	}
}
