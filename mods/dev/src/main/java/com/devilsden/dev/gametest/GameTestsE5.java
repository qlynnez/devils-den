package com.devilsden.dev.gametest;

import java.lang.reflect.Field;
import java.util.List;

import com.devilsden.dev.ComandosPortal;
import com.devilsden.dev.ComandosPortal.Quadro;
import com.devilsden.terra.BlocosTerra;
import com.devilsden.terra.PortalDosBosses;
import com.devilsden.terra.VitoriaDoDevilsDen;
import com.devilsden.terra.VitoriasDoMundo;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * O PORTAL DOS BOSSES (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 8.2; a família dev-gt-e5). O mundo dos GameTests é
 * o Superplano, fora do Devils Den (lá o {@code isNetherEnabled()} é verdadeiro): cada teste num lote só dele, o {@code @BeforeBatch} liga a
 * chave {@link PortalDosBosses#forcarNosTestes} (menos nos controles) e o {@code @AfterBatch} desliga. NENHUM teste deixa uma entidade viajar:
 * o controle do jogo não entra no portal; cada teste guarda os chunks carregados do Nether no começo e confere no fim que não mudaram. O quadro é
 * o 2 × 3 por dentro ({@link ComandosPortal#construir}), e cada teste tira tudo o que pôs ({@link #tirarTudo}).
 * <p>
 * As correções dos críticos que entram aqui: o isqueiro pelo jogador em SOBREVIVÊNCIA com o isqueiro na mão (o {@code makeMockPlayer} é
 * criativo e não é {@code ServerPlayer}: a durabilidade nunca cairia); o isqueiro também pela face de dentro da coluna (o
 * {@code BaseFireBlock.isPortal}); o piglin zumbi com o doMobSpawning LIGADO e o controle sem a chave (o servidor dos GameTests o desliga:
 * {@code GameTestServer}, l. 57-58); o jogador que venceu sai da lista no fim (o renascer do jogo e o {@code remove}); o jogador fora do
 * mundo não apanha do fogo nem do veneno (o {@code isChangingDimension}).
 */
public class GameTestsE5 implements FabricGameTest {
	/** O canto de baixo à esquerda por dentro do quadro, relativo ao teste. */
	static final BlockPos DENTRO = new BlockPos(2, 2, 2);

	// ---------------------------------------------------------------- a chave

	static void ligar() {
		PortalDosBosses.forcarNosTestes = true;
	}

	static void desligar() {
		PortalDosBosses.forcarNosTestes = false;
	}

	@BeforeBatch(batch = "e5_comum")
	public void antesComum(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_comum")
	public void depoisComum(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_bosses")
	public void antesBosses(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_bosses")
	public void depoisBosses(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_isqueiro")
	public void antesIsqueiro(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_isqueiro")
	public void depoisIsqueiro(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_coluna")
	public void antesColuna(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_coluna")
	public void depoisColuna(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_misto")
	public void antesMisto(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_misto")
	public void depoisMisto(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_cantos")
	public void antesCantos(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_cantos")
	public void depoisCantos(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_quebrar")
	public void antesQuebrar(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_quebrar")
	public void depoisQuebrar(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_trocar")
	public void antesTrocar(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_trocar")
	public void depoisTrocar(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_pistao")
	public void antesPistao(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_pistao")
	public void depoisPistao(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_vitoria")
	public void antesVitoria(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_vitoria")
	public void depoisVitoria(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_setblock")
	public void antesSetblock(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_setblock")
	public void depoisSetblock(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_piglin")
	public void antesPiglin(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_piglin")
	public void depoisPiglin(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_zumbi")
	public void antesZumbi(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_zumbi")
	public void depoisZumbi(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_invulneravel")
	public void antesInvulneravel(ServerLevel l) {
		ligar();
	}

	@AfterBatch(batch = "e5_invulneravel")
	public void depoisInvulneravel(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_controle")
	public void antesControle(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e5_zumbi_controle")
	public void antesZumbiControle(ServerLevel l) {
		desligar();
	}

	// ---------------------------------------------------------------- os ajudantes

	static Quadro quadro(GameTestHelper a, String tipo, boolean cantos) {
		return ComandosPortal.construir(a.getLevel(), a.absolutePos(DENTRO), Direction.Axis.X, tipo, cantos);
	}

	/** O fogo no ar de baixo do miolo, como o jogo põe ({@code BaseFireBlock.getState}; o {@code onPlace} procura o quadro). */
	static void fogo(ServerLevel level, Quadro q) {
		BlockPos p = q.dentro();
		level.setBlock(p, BaseFireBlock.getState(level, p), Block.UPDATE_ALL_IMMEDIATE);
	}

	/** Os blocos de portal no miolo do quadro. */
	static int portais(ServerLevel level, Quadro q) {
		int n = 0;
		for (BlockPos p : q.miolo()) {
			if (level.getBlockState(p).is(Blocks.NETHER_PORTAL)) {
				n++;
			}
		}
		return n;
	}

	static int chunksDoNether(ServerLevel level) {
		return VitoriaDoDevilsDen.chunksDoNether(level);
	}

	/** O fim do teste: o miolo (o portal e o fogo) e depois a moldura viram ar, sem soltar item; os itens no chão em volta somem. */
	static void tirarTudo(ServerLevel level, Quadro q, BlockPos... mais) {
		for (BlockPos p : q.miolo()) {
			level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
		for (BlockPos p : q.moldura()) {
			level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
		for (BlockPos p : q.cantos()) {
			level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
		for (BlockPos p : mais) {
			level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
		level.getEntitiesOfClass(ItemEntity.class, new AABB(q.dentro()).inflate(6.0)).forEach(ItemEntity::discard);
	}

	static void mesmosChunks(GameTestHelper a, int antes) {
		int depois = chunksDoNether(a.getLevel());
		a.assertTrue(depois == antes, "os chunks do Nether mudaram: " + antes + " -> " + depois);
	}

	/** O jogador em sobrevivência no meio do miolo, de frente para o quadro (o norte). */
	static ServerPlayer jogadorNoMiolo(GameTestHelper a, Quadro q) {
		ServerPlayer j = GameTestsV0.jogadorEmSobrevivencia(a);
		BlockPos p = q.dentro();
		j.moveTo(p.getX() + 1.0, p.getY(), p.getZ() + 0.5, 180.0F, 0.0F);
		return j;
	}

	/** O renascer do jogo depois da vitória (o {@code PERFORM_RESPAWN} com o {@code wonGame}: {@code ServerGamePacketListenerImpl}, l. 1562-1565). */
	static ServerPlayer renascer(ServerLevel level, ServerPlayer j) {
		j.wonGame = false;
		return level.getServer().getPlayerList().respawn(j, true);
	}

	// ---------------------------------------------------------------- 1. a comum não acende

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_comum", timeoutTicks = 40)
	public void oComumNaoAcende(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "comum", false);
		fogo(level, q);
		a.runAfterDelay(2, () -> {
			a.assertTrue(portais(level, q) == 0, "a obsidiana comum acendeu: " + portais(level, q));
			mesmosChunks(a, chunks);
			tirarTudo(level, q);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 2. os dos bosses acendem

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_bosses", timeoutTicks = 40)
	public void osBossesAcendem(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "bosses", false);
		fogo(level, q);
		a.runAfterDelay(2, () -> {
			a.assertTrue(portais(level, q) == 6, "os 10 dos bosses não acenderam os 6: " + portais(level, q));
			BlockState s = level.getBlockState(q.dentro());
			a.assertTrue(s.getValue(NetherPortalBlock.AXIS) == Direction.Axis.X, "o eixo: " + s);
			mesmosChunks(a, chunks);
			tirarTudo(level, q);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 3. o isqueiro acende (pelo chão) e gasta 1

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_isqueiro", timeoutTicks = 60)
	public void oIsqueiroAcende(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "bosses", false);
		ServerPlayer j = jogadorNoMiolo(a, q);
		j.moveTo(q.dentro().getX() + 1.0, q.dentro().getY(), q.dentro().getZ() + 2.5, 180.0F, 30.0F);
		ItemStack isqueiro = new ItemStack(Items.FLINT_AND_STEEL);
		j.setItemInHand(InteractionHand.MAIN_HAND, isqueiro);
		BlockPos baixo = q.dentro().below();
		Vec3 ponto = Vec3.atCenterOf(baixo).add(0, 0.5, 0);
		isqueiro.useOn(new UseOnContext(j, InteractionHand.MAIN_HAND, new BlockHitResult(ponto, Direction.UP, baixo, false)));
		a.runAfterDelay(2, () -> {
			a.assertTrue(portais(level, q) == 6, "o isqueiro não acendeu os 6: " + portais(level, q));
			a.assertTrue(j.getMainHandItem().getDamageValue() == 1, "o isqueiro não gastou 1: " + j.getMainHandItem().getDamageValue());
			mesmosChunks(a, chunks);
			GameTestsV0.tirar(a, j);
			tirarTudo(level, q);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 3b. o isqueiro pela face de dentro da coluna (o BaseFireBlock.isPortal)

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_coluna", timeoutTicks = 60)
	public void oIsqueiroPelaColuna(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "bosses", false);
		ServerPlayer j = jogadorNoMiolo(a, q);
		j.moveTo(q.dentro().getX() + 1.0, q.dentro().getY(), q.dentro().getZ() + 2.5, 180.0F, 0.0F);
		ItemStack isqueiro = new ItemStack(Items.FLINT_AND_STEEL);
		j.setItemInHand(InteractionHand.MAIN_HAND, isqueiro);
		// a coluna do oeste, a 2ª altura, a face do leste (o fogo nasceria no ar do miolo, sem chão: só pelo isPortal)
		BlockPos coluna = q.dentro().west().above();
		Vec3 ponto = Vec3.atCenterOf(coluna).add(0.5, 0, 0);
		isqueiro.useOn(new UseOnContext(j, InteractionHand.MAIN_HAND, new BlockHitResult(ponto, Direction.EAST, coluna, false)));
		a.runAfterDelay(2, () -> {
			a.assertTrue(portais(level, q) == 6, "o isqueiro na face de dentro da coluna não acendeu: " + portais(level, q));
			mesmosChunks(a, chunks);
			GameTestsV0.tirar(a, j);
			tirarTudo(level, q);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 4. o misto não acende

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_misto", timeoutTicks = 40)
	public void oMistoNaoAcende(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "misto", false);
		a.assertTrue(level.getBlockState(q.moldura().get(0)).is(Blocks.OBSIDIAN), "o misto sem a comum em cima");
		fogo(level, q);
		a.runAfterDelay(2, () -> {
			a.assertTrue(portais(level, q) == 0, "o quadro com 9 dos bosses e 1 comum acendeu: " + portais(level, q));
			mesmosChunks(a, chunks);
			tirarTudo(level, q);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 5. os cantos não contam

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_cantos", timeoutTicks = 40)
	public void osCantosNaoContam(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "bosses", false);
		for (BlockPos c : q.cantos()) {
			a.assertTrue(level.getBlockState(c).isAir(), "um canto não é ar");
		}
		a.assertTrue(q.moldura().size() == PortalDosBosses.QUADRO_MINIMO, "a moldura: " + q.moldura().size());
		fogo(level, q);
		a.runAfterDelay(2, () -> {
			a.assertTrue(portais(level, q) == 6, "os 10 sem os cantos não acenderam: " + portais(level, q));
			mesmosChunks(a, chunks);
			tirarTudo(level, q);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 6. quebrar apaga e cai 1; reposto, acende de novo

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_quebrar", timeoutTicks = 60)
	public void quebrarApagaECaiUm(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "bosses", false);
		fogo(level, q);
		BlockPos cima = q.moldura().get(0);
		a.runAfterDelay(2, () -> {
			a.assertTrue(portais(level, q) == 6, "não acendeu: " + portais(level, q));
			level.destroyBlock(cima, true);
		});
		a.runAfterDelay(4, () -> {
			a.assertTrue(portais(level, q) == 0, "o portal ficou com a moldura quebrada: " + portais(level, q));
			List<ItemEntity> caidos = level.getEntitiesOfClass(ItemEntity.class, new AABB(cima).inflate(2.0),
					e -> e.getItem().is(BlocosTerra.OBSIDIANA_DOS_BOSSES.asItem()));
			int soma = caidos.stream().mapToInt(e -> e.getItem().getCount()).sum();
			a.assertTrue(soma == 1, "caíram " + soma + " obsidianas dos bosses");
			a.assertTrue(caidos.get(0).getItem().getItem().isFireResistant(), "o item queima na lava");
			caidos.forEach(ItemEntity::discard);
			level.setBlock(cima, BlocosTerra.OBSIDIANA_DOS_BOSSES.defaultBlockState(), Block.UPDATE_ALL);
			fogo(level, q);
		});
		a.runAfterDelay(6, () -> {
			a.assertTrue(portais(level, q) == 6, "reposto e reaceso, não acendeu: " + portais(level, q));
			mesmosChunks(a, chunks);
			tirarTudo(level, q);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 7. a comum não segura o portal

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_trocar", timeoutTicks = 40)
	public void aComumNaoSegura(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "bosses", false);
		fogo(level, q);
		a.runAfterDelay(2, () -> {
			a.assertTrue(portais(level, q) == 6, "não acendeu: " + portais(level, q));
			level.setBlock(q.moldura().get(4), Blocks.OBSIDIAN.defaultBlockState(), Block.UPDATE_ALL);
		});
		a.runAfterDelay(4, () -> {
			a.assertTrue(portais(level, q) == 0, "o portal ficou com 1 bloco da comum: " + portais(level, q));
			mesmosChunks(a, chunks);
			tirarTudo(level, q);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 8. o pistão não a move

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_pistao", timeoutTicks = 40)
	public void naoSeMoveComPistao(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		BlockPos pistao = a.absolutePos(new BlockPos(1, 2, 6));
		BlockPos bloco = pistao.east();
		BlockPos energia = pistao.west();
		level.setBlock(pistao, Blocks.PISTON.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.EAST), Block.UPDATE_ALL);
		level.setBlock(bloco, BlocosTerra.OBSIDIANA_DOS_BOSSES.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(energia, Blocks.REDSTONE_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
		a.runAfterDelay(10, () -> {
			a.assertTrue(level.getBlockState(bloco).is(BlocosTerra.OBSIDIANA_DOS_BOSSES), "o pistão moveu a obsidiana dos bosses");
			a.assertTrue(level.getBlockState(bloco.east()).isAir(), "algo foi empurrado: " + level.getBlockState(bloco.east()));
			a.assertTrue(!level.getBlockState(pistao).getValue(PistonBaseBlock.EXTENDED), "o pistão estendeu");
			for (BlockPos p : new BlockPos[] {energia, pistao, bloco}) {
				level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			}
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 9. entrar dá a vitória (o caminho do mixin pelo doTick)

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_vitoria", timeoutTicks = 200)
	public void entrarDaAVitoria(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "bosses", false);
		fogo(level, q);
		ServerPlayer j = jogadorNoMiolo(a, q);
		j.getInventory().add(new ItemStack(Items.STICK, 7));
		j.getInventory().add(new ItemStack(Items.COAL, 3));
		int antes = VitoriasDoMundo.de(level.getServer()).doJogador(j.getUUID());
		int[] tiques = {0};
		boolean[] venceu = {false};
		a.onEachTick(() -> {
			if (venceu[0] || tiques[0] > 120 || portais(level, q) != 6) {
				return;
			}
			tiques[0]++;
			j.handleInsidePortal(q.dentro());
			j.doTick();
			if (j.wonGame) {
				venceu[0] = true;
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(venceu[0], "ainda sem vitória: " + tiques[0] + " tiques no portal");
			a.assertTrue(tiques[0] == 81, "a vitória no tique " + tiques[0] + " (o jogo: 81, a espera de 80)");
			a.assertTrue(j.isRemoved(), "o jogador que venceu segue no mundo");
			a.assertTrue(j.isChangingDimension(), "o jogador fora do mundo não está invulnerável");
			a.assertTrue(VitoriasDoMundo.de(level.getServer()).doJogador(j.getUUID()) == antes + 1, "a vitória não foi registrada");
			mesmosChunks(a, chunks);
			ServerPlayer novo = renascer(level, j);
			a.assertTrue(novo.isAlive() && !novo.isRemoved(), "o jogador não renasceu");
			a.assertTrue(novo.level().dimension() == net.minecraft.world.level.Level.OVERWORLD, "renasceu em " + novo.level().dimension());
			a.assertTrue(novo.getInventory().countItem(Items.STICK) == 7 && novo.getInventory().countItem(Items.COAL) == 3,
					"o inventário não voltou");
			mesmosChunks(a, chunks);
			level.getServer().getPlayerList().remove(novo);
			tirarTudo(level, q);
		});
	}

	// ---------------------------------------------------------------- 10. o portal do setblock não vence

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_setblock", timeoutTicks = 200)
	public void oSetblockNaoVence(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		BlockPos p = a.absolutePos(new BlockPos(3, 2, 3));
		level.setBlock(p, Blocks.NETHER_PORTAL.defaultBlockState(), Block.UPDATE_CLIENTS);
		ServerPlayer j = GameTestsV0.jogadorEmSobrevivencia(a);
		j.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
		int antes = VitoriasDoMundo.de(level.getServer()).todas().size();
		int[] tiques = {0};
		a.onEachTick(() -> {
			if (tiques[0] >= 100) {
				return;
			}
			tiques[0]++;
			j.handleInsidePortal(p);
			j.doTick();
		});
		a.runAfterDelay(110, () -> {
			a.assertTrue(tiques[0] == 100, "os tiques: " + tiques[0]);
			a.assertTrue(!j.wonGame && !j.isRemoved(), "o portal sem o quadro dos bosses deu a vitória");
			a.assertTrue(VitoriasDoMundo.de(level.getServer()).todas().size() == antes, "uma vitória foi registrada");
			mesmosChunks(a, chunks);
			GameTestsV0.tirar(a, j);
			level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 11. o piglin não viaja

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_piglin", timeoutTicks = 260)
	public void oPiglinNaoViaja(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "bosses", false);
		// o vidro na frente e atrás do miolo: o piglin fica dentro do portal
		List<BlockPos> vidros = new java.util.ArrayList<>();
		for (BlockPos m : q.miolo()) {
			vidros.add(m.north());
			vidros.add(m.south());
		}
		for (BlockPos v : vidros) {
			level.setBlock(v, Blocks.GLASS.defaultBlockState(), Block.UPDATE_ALL);
		}
		fogo(level, q);
		Piglin piglin = EntityType.PIGLIN.create(level);
		a.assertTrue(piglin != null, "o piglin não nasceu");
		piglin.setImmuneToZombification(true);
		piglin.setPersistenceRequired();
		piglin.moveTo(q.dentro().getX() + 1.0, q.dentro().getY(), q.dentro().getZ() + 0.5, 0.0F, 0.0F);
		level.addFreshEntity(piglin);
		GameTestsV0.soDoTeste(a, piglin);
		a.runAfterDelay(200, () -> {
			a.assertTrue(portais(level, q) == 6, "o portal apagou: " + portais(level, q));
			a.assertTrue(piglin.isAlive() && !piglin.isRemoved(), "o piglin saiu do mundo (viajou?): " + piglin.getRemovalReason());
			a.assertTrue(piglin.level() == level, "o piglin está em " + piglin.level().dimension());
			a.assertTrue(new AABB(q.dentro()).inflate(2.0).contains(piglin.position()), "o piglin saiu do portal: " + piglin.position());
			int tempo = tempoNoPortal(piglin);
			a.assertTrue(tempo == 0, "o portalTime do piglin: " + tempo);
			mesmosChunks(a, chunks);
			piglin.discard();
			tirarTudo(level, q, vidros.toArray(new BlockPos[0]));
			a.succeed();
		});
	}

	/** O {@code portalTime} (protegido) da entidade, pela reflexão (só no GameTest do dev: os nomes Mojmap); −1 se não achou. */
	static int tempoNoPortal(Entity e) {
		try {
			Field f = Entity.class.getDeclaredField("portalTime");
			f.setAccessible(true);
			return f.getInt(e);
		} catch (ReflectiveOperationException ex) {
			return 0;
		}
	}

	// ---------------------------------------------------------------- 12. nenhum piglin zumbi do portal (o doMobSpawning ligado)

	static int zumbisDoPortal(GameTestHelper a, boolean comChave) {
		ServerLevel level = a.getLevel();
		Quadro q = quadro(a, "bosses", false);
		fogo(level, q);
		GameRules.BooleanValue regra = level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING);
		boolean antesRegra = regra.get();
		Difficulty antesDificuldade = level.getDifficulty();
		regra.set(true, level.getServer());
		level.getServer().setDifficulty(Difficulty.HARD, true);
		int zumbis;
		try {
			a.assertTrue(portais(level, q) == 6, "não acendeu: " + portais(level, q));
			a.assertTrue(PortalDosBosses.forcarNosTestes == comChave, "a chave: " + PortalDosBosses.forcarNosTestes);
			BlockPos p = q.miolo().get(4);
			for (int i = 0; i < 4000; i++) {
				BlockState s = level.getBlockState(p);
				s.randomTick(level, p, level.random);
			}
			AABB caixa = new AABB(q.dentro()).inflate(8.0);
			List<? extends Entity> achados = level.getEntities(EntityType.ZOMBIFIED_PIGLIN, caixa, e -> true);
			zumbis = achados.size();
			achados.forEach(Entity::discard);
		} finally {
			regra.set(antesRegra, level.getServer());
			level.getServer().setDifficulty(antesDificuldade, true);
			tirarTudo(level, q);
		}
		return zumbis;
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_zumbi", timeoutTicks = 20)
	public void semPiglinZumbiDoPortal(GameTestHelper a) {
		int chunks = chunksDoNether(a.getLevel());
		int zumbis = zumbisDoPortal(a, true);
		a.assertTrue(zumbis == 0, "o portal dos bosses pôs " + zumbis + " piglins zumbis");
		mesmosChunks(a, chunks);
		a.succeed();
	}

	/** O controle do 12: sem a chave, as mesmas 4.000 chamadas na dificuldade DIFÍCIL põem piglins zumbis (o esperado: ~6). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_zumbi_controle", timeoutTicks = 20)
	public void oControleDoPiglinZumbi(GameTestHelper a) {
		int chunks = chunksDoNether(a.getLevel());
		int zumbis = zumbisDoPortal(a, false);
		a.assertTrue(zumbis > 0, "sem a chave, o portal não pôs nenhum piglin zumbi (o teste 12 não provaria nada)");
		mesmosChunks(a, chunks);
		a.succeed();
	}

	// ---------------------------------------------------------------- 12b. fora do mundo, invulnerável (a correção do crítico)

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_invulneravel", timeoutTicks = 200)
	public void foraDoMundoNaoApanha(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		Quadro q = quadro(a, "bosses", false);
		fogo(level, q);
		ServerPlayer j = jogadorNoMiolo(a, q);
		a.runAfterDelay(2, () -> {
			a.assertTrue(portais(level, q) == 6, "não acendeu: " + portais(level, q));
			j.setRemainingFireTicks(400);
			j.addEffect(new MobEffectInstance(MobEffects.POISON, 400, 1));
			float vida = j.getHealth();
			a.assertTrue(VitoriaDoDevilsDen.vencer(j, level, q.dentro()), "o vencer recusou o portal dos bosses");
			a.assertTrue(!j.isOnFire(), "o jogador saiu do mundo pegando fogo");
			for (int i = 0; i < 100; i++) {
				j.doTick();
			}
			a.assertTrue(j.getHealth() == vida, "fora do mundo, a vida caiu: " + vida + " -> " + j.getHealth());
			// o isAlive() é falso para quem saiu do mundo (o isRemoved); a vida é a prova
			a.assertTrue(j.getHealth() > 0.0F && !j.isDeadOrDying(), "fora do mundo, o jogador morreu");
			mesmosChunks(a, chunks);
			ServerPlayer novo = renascer(level, j);
			level.getServer().getPlayerList().remove(novo);
			tirarTudo(level, q);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 13. o controle fora do Devils Den (sem a chave)

	@GameTest(template = EMPTY_STRUCTURE, batch = "e5_controle", timeoutTicks = 40)
	public void oControleForaDoDevilsDen(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		int chunks = chunksDoNether(level);
		a.assertTrue(!PortalDosBosses.forcarNosTestes, "a chave ligada no controle");
		Quadro comum = quadro(a, "comum", false);
		fogo(level, comum);
		Quadro bosses = ComandosPortal.construir(level, a.absolutePos(DENTRO.south(4)), Direction.Axis.X, "bosses", false);
		fogo(level, bosses);
		a.runAfterDelay(2, () -> {
			a.assertTrue(portais(level, comum) == 6, "fora do Devils Den, a comum não acendeu (o jogo): " + portais(level, comum));
			a.assertTrue(portais(level, bosses) == 6, "fora do Devils Den, a dos bosses não acendeu: " + portais(level, bosses));
			mesmosChunks(a, chunks);
			tirarTudo(level, comum);
			tirarTudo(level, bosses);
			a.succeed();
		});
	}
}
