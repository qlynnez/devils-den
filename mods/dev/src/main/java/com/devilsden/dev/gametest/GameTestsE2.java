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
 * <li>o kit: com a espada (o tipo do ermo), 1 espada de madeira; sem, nenhuma; e o mundo plano não é do tipo do ermo;</li>
 * <li>(a revisão de 02/12/2026) o ouvido dos pesadelos: o {@code OuvidoDaCriatura.doNether} reconhece o piglin, a flecha com dono piglin
 * e a bola de fogo com dono ghast, e não o zumbi, o jogador nem a flecha sem dono;</li>
 * <li>(a revisão) a bola de fogo do ghast sem fogo no ermo: o piglin atingido perde vida, nenhum fogo e o chão inteiro;</li>
 * <li>(a revisão, a MEDIDA de um buraco que vai ao dono) o piglin que pega uma armadura de ferro do chão a veste e vira persistente (o
 * {@code Mob.equipItemIfPossible} do jogo): o teste prova o que acontece hoje, até a decisão.</li>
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

	@BeforeBatch(batch = "e2_bola")
	public void antesBola(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "e2_bola")
	public void depoisBola(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "e2_persistente")
	public void antesPersistente(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "e2_persistente")
	public void depoisPersistente(ServerLevel l) {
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

	/** 7: o ouvido dos pesadelos não segue o barulho dos 4 do Nether (nem dos projéteis deles), e segue o resto. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e2_ouvido")
	public void oOuvidoIgnoraOsDoNether(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		Piglin piglin = piglin(ajudante, new BlockPos(1, 1, 1));
		net.minecraft.world.entity.monster.Ghast ghast = net.minecraft.world.entity.EntityType.GHAST.create(level);
		net.minecraft.world.entity.monster.Zombie zumbi = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
		ServerPlayer j = GameTestsV5.jogador(ajudante, new BlockPos(5, 1, 5));
		net.minecraft.world.entity.projectile.Arrow flechaDoPiglin = new net.minecraft.world.entity.projectile.Arrow(level, piglin);
		net.minecraft.world.entity.projectile.Arrow flechaDoJogador = new net.minecraft.world.entity.projectile.Arrow(level, j);
		net.minecraft.world.entity.projectile.Arrow flechaSemDono = new net.minecraft.world.entity.projectile.Arrow(level, 0.0, 0.0, 0.0);
		net.minecraft.world.entity.projectile.LargeFireball bola = new net.minecraft.world.entity.projectile.LargeFireball(level, ghast, 0.0, -1.0, 0.0, 1);
		ajudante.assertTrue(com.devilsden.criaturas.percepcao.OuvidoDaCriatura.doNether(piglin), "o piglin");
		ajudante.assertTrue(com.devilsden.criaturas.percepcao.OuvidoDaCriatura.doNether(ghast), "o ghast");
		ajudante.assertTrue(com.devilsden.criaturas.percepcao.OuvidoDaCriatura.doNether(flechaDoPiglin), "a flecha do piglin");
		ajudante.assertTrue(com.devilsden.criaturas.percepcao.OuvidoDaCriatura.doNether(bola), "a bola de fogo do ghast");
		ajudante.assertTrue(!com.devilsden.criaturas.percepcao.OuvidoDaCriatura.doNether(zumbi), "o zumbi (o controle)");
		ajudante.assertTrue(!com.devilsden.criaturas.percepcao.OuvidoDaCriatura.doNether(j), "o jogador (o controle)");
		ajudante.assertTrue(!com.devilsden.criaturas.percepcao.OuvidoDaCriatura.doNether(flechaDoJogador), "a flecha do jogador");
		ajudante.assertTrue(!com.devilsden.criaturas.percepcao.OuvidoDaCriatura.doNether(flechaSemDono), "a flecha sem dono");
		ajudante.assertTrue(!com.devilsden.criaturas.percepcao.OuvidoDaCriatura.doNether(null), "nada");
		GameTestsV0.tirar(ajudante, j, piglin);
		ajudante.succeed();
	}

	/** 8: a bola de fogo do ghast no ermo: o dano no piglin atingido continua; nenhum fogo, nenhum bloco quebrado. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e2_bola", timeoutTicks = 100)
	public void aBolaDoGhastFereSemFogo(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		Piglin alvo = piglin(ajudante, new BlockPos(3, 1, 3));
		alvo.setNoAi(true);
		float vidaAntes = alvo.getHealth();
		int blocosAntes = blocos(ajudante);
		net.minecraft.world.entity.monster.Ghast ghast = net.minecraft.world.entity.EntityType.GHAST.create(level);
		net.minecraft.world.entity.projectile.LargeFireball bola = new net.minecraft.world.entity.projectile.LargeFireball(level, ghast, 0.0, -1.0, 0.0, 1);
		BlockPos acima = ajudante.absolutePos(new BlockPos(3, 4, 3));
		bola.moveTo(acima.getX() + 0.5, acima.getY(), acima.getZ() + 0.5, 0.0F, 0.0F);
		bola.setDeltaMovement(0.0, -0.5, 0.0);
		level.addFreshEntity(bola);
		GameTestsV0.aoFim(ajudante, 100, alvo, bola);
		ajudante.runAfterDelay(60, () -> {
			ajudante.assertTrue(bola.isRemoved(), "a bola não explodiu");
			ajudante.assertTrue(alvo.isRemoved() || alvo.getHealth() < vidaAntes, "o piglin atingido não perdeu vida: " + alvo.getHealth());
			int fogo = 0;
			for (int x = -2; x < 9; x++) {
				for (int z = -2; z < 9; z++) {
					for (int y = -2; y < 6; y++) {
						if (ajudante.getBlockState(new BlockPos(x, y, z)).is(net.minecraft.world.level.block.Blocks.FIRE)) {
							fogo++;
						}
					}
				}
			}
			int chaoQuebrado = blocosAntes - blocos(ajudante);
			ajudante.assertTrue(fogo == 0, "fogo no ermo: " + fogo);
			ajudante.assertTrue(chaoQuebrado == 0, "o chão quebrado: " + chaoQuebrado);
			com.devilsden.dev.DevilsDenDev.LOGGER.info("[e2_bola] o piglin: a vida de {} para {} ({}), fogo {}, chão quebrado {}", vidaAntes,
					alvo.getHealth(), alvo.isRemoved() ? "morto" : "vivo", fogo, chaoQuebrado);
			GameTestsV0.tirar(ajudante, alvo);
			ajudante.succeed();
		});
	}

	/** Os blocos que não são ar nem fogo na caixa da bola (o chão do teste incluído). */
	static int blocos(GameTestHelper ajudante) {
		int n = 0;
		for (int x = -2; x < 9; x++) {
			for (int z = -2; z < 9; z++) {
				for (int y = -2; y < 6; y++) {
					net.minecraft.world.level.block.state.BlockState b = ajudante.getBlockState(new BlockPos(x, y, z));
					if (!b.isAir() && !b.is(net.minecraft.world.level.block.Blocks.FIRE)) {
						n++;
					}
				}
			}
		}
		return n;
	}

	/**
	 * 9: a MEDIDA (a revisão de 02/12/2026): o piglin que pega uma armadura de ferro do chão a veste e vira persistente (o jogo:
	 * {@code PiglinAi.pickUpItem} → {@code Mob.equipItemIfPossible} → {@code setItemSlotAndDropWhenKilled}). Vai ao dono; o despawn
	 * desses é da etapa 4.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e2_persistente", timeoutTicks = 300)
	public void oPiglinQueVesteFicaPersistente(GameTestHelper ajudante) {
		Piglin piglin = piglin(ajudante, new BlockPos(1, 1, 1));
		ajudante.assertTrue(!piglin.isPersistenceRequired(), "o piglin do diretor nasceu persistente");
		// o encaixe vazio (a revisão da busca, 03/12/2026): o piglin nasce com o peitoral de ouro em ~10% das vezes (o equipamento sorteado
		// do jogo, pelo random do mundo); a busca nova gasta outros sorteios do mesmo random e o servidor de testes passou a cair nele nas
		// 2 rodadas (o peito golden_chestplate, o de ferro no chão). A medida é a do pegar e vestir: sem peitoral, como o GameTest 5 da etapa 4.
		piglin.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		ItemEntity peitoral = ajudante.spawnItem(Items.IRON_CHESTPLATE, new BlockPos(2, 1, 1));
		GameTestsV0.aoFim(ajudante, 300, piglin, peitoral);
		ajudante.runAfterDelay(260, () -> {
			String estado = "o peitoral no chão " + !peitoral.isRemoved() + ", o peito " + piglin.getItemBySlot(EquipmentSlot.CHEST) + ", a mão "
					+ piglin.getMainHandItem() + ", persistente " + piglin.isPersistenceRequired() + ", pega item " + piglin.canPickUpLoot()
					+ ", o inventário " + piglin.getInventory();
			com.devilsden.dev.DevilsDenDev.LOGGER.info("[e2_persistente] {}", estado);
			ajudante.assertTrue(piglin.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE), "o piglin não vestiu o peitoral: " + estado);
			ajudante.assertTrue(piglin.isPersistenceRequired(), "vestiu e não ficou persistente: " + estado);
			GameTestsV0.tirar(ajudante, piglin);
			ajudante.succeed();
		});
	}
}
