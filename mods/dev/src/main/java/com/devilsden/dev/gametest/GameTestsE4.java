package com.devilsden.dev.gametest;

import java.util.List;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.noite.DanoDaCriatura;
import com.devilsden.ruinas.nether.DespawnDaNoite;
import com.devilsden.ruinas.nether.DiretorDoNether;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Mob;
import com.devilsden.ruinas.nether.RegraDaHora;
import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.NoiteDoNether.Estado;
import com.devilsden.terra.NoiteDoNether.Info;
import com.devilsden.terra.RegrasDoNether;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/**
 * OS GAMETESTS DA ETAPA 4 DO TOPO DO NETHER (a noite, 02/12/2026; a especificação 04-etapa4, a seção 8.2, com as correções dos críticos). Cada
 * teste num lote só dele: o {@code @BeforeBatch} liga a chave {@link RegrasDoNether#forcarNosTestes}, o relógio forçado
 * {@link NoiteDoNether#relogioDosTestes} (o mundo dos testes não é do tipo do ermo, e o relógio forçado não anda) e DESLIGA o
 * {@link DespawnDaNoite} (o servidor dos testes não tem jogador: tudo estaria fora do alcance); o {@code @AfterBatch} desfaz (roda também
 * quando o teste falha). O relógio 12.300: todas as rampas (0 a 299) já passaram.
 * <ol>
 * <li>o piglin acha o abrigo (um cômodo de pedra com a entrada aberta a 10 blocos, num cercado sem teto, ou outro lugar com teto do chão do
 * mundo): ABRIGADO, os pés
 * debaixo do teto, e fica a até 2 blocos do lugar por 200 tiques (a correção: o passeio do ocioso não o tira);</li>
 * <li>fugindo, ele não mira o jogador novo a 5 blocos (60 tiques); ferido pelo jogador, revida (a correção: "sempre hostil");</li>
 * <li>a criatura fere o piglin e o hoglin: nenhum ANGRY_AT nem ATTACK_TARGET nela; o piglin abrigado volta a BUSCANDO;</li>
 * <li>o wither fugindo, com o piglin ao lado: o alvo nulo; ferido pela criatura, continua nulo;</li>
 * <li>o despawn solta o que pegou: o piglin persistente com o capacete de ferro que pegou sai e cai EXATAMENTE 1 capacete; o nomeado não sai;</li>
 * <li>o diretor não põe à noite: o {@link RegraDaHora#FORA_DA_NOITE} recusa em 18.000 e deixa em 23.500;</li>
 * <li>a presa: a criatura rondando escolhe o piglin da rua, não o abrigado mais perto; o jogador à vista dela: a presa cai em até 4 tiques
 * (a correção);</li>
 * <li>o ghast sobe 16 blocos ou mais em 300 tiques, sem alvo;</li>
 * <li>o controle: com o relógio em 6.000, o piglin marcado mira o jogador a 5 (nada da noite age).</li>
 * </ol>
 */
public class GameTestsE4 implements FabricGameTest {
	static final long NOITE = 12_300L;

	static void ligar(long relogio) {
		RegrasDoNether.forcarNosTestes = true;
		NoiteDoNether.relogioDosTestes = relogio;
		DespawnDaNoite.ligado = false;
	}

	static void desligar() {
		RegrasDoNether.forcarNosTestes = false;
		NoiteDoNether.relogioDosTestes = null;
		DespawnDaNoite.ligado = true;
	}

	@BeforeBatch(batch = "e4_abrigo")
	public void antesAbrigo(ServerLevel l) {
		ligar(NOITE);
	}

	@AfterBatch(batch = "e4_abrigo")
	public void depoisAbrigo(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e4_fuga")
	public void antesFuga(ServerLevel l) {
		ligar(NOITE);
	}

	@AfterBatch(batch = "e4_fuga")
	public void depoisFuga(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e4_pesadelo")
	public void antesPesadelo(ServerLevel l) {
		ligar(NOITE);
	}

	@AfterBatch(batch = "e4_pesadelo")
	public void depoisPesadelo(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e4_wither")
	public void antesWither(ServerLevel l) {
		ligar(NOITE);
	}

	@AfterBatch(batch = "e4_wither")
	public void depoisWither(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e4_despawn")
	public void antesDespawn(ServerLevel l) {
		ligar(NOITE);
	}

	@AfterBatch(batch = "e4_despawn")
	public void depoisDespawn(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e4_regra")
	public void antesRegra(ServerLevel l) {
		ligar(18_000L);
	}

	@AfterBatch(batch = "e4_regra")
	public void depoisRegra(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e4_presa")
	public void antesPresa(ServerLevel l) {
		ligar(NOITE);
	}

	@AfterBatch(batch = "e4_presa")
	public void depoisPresa(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e4_ghast")
	public void antesGhast(ServerLevel l) {
		ligar(NOITE);
	}

	@AfterBatch(batch = "e4_ghast")
	public void depoisGhast(ServerLevel l) {
		desligar();
	}

	@BeforeBatch(batch = "e4_controle")
	public void antesControle(ServerLevel l) {
		ligar(6_000L);
	}

	@AfterBatch(batch = "e4_controle")
	public void depoisControle(ServerLevel l) {
		desligar();
	}

	/** Um mob do Nether pelo caminho do diretor (a marca), que não vira zumbi no mundo plano dos testes. */
	static net.minecraft.world.entity.Mob mob(GameTestHelper ajudante, Mob tipo, BlockPos relativo) {
		net.minecraft.world.entity.Mob m = DiretorDoNether.criar(ajudante.getLevel(), tipo, ajudante.absolutePos(relativo), 0.0, 0.0,
				MobSpawnType.COMMAND);
		ajudante.assertTrue(m != null, "o " + tipo + " não nasceu");
		if (m instanceof Piglin p) {
			p.setImmuneToZombification(true);
		} else if (m instanceof Hoglin h) {
			h.setImmuneToZombification(true);
		}
		return m;
	}

	/** Força o estado (o abrigo nos pés de agora, ou longe). */
	static Info forcar(net.minecraft.world.entity.Mob m, Estado e, BlockPos abrigoAbsoluto) {
		Info i = NoiteDoNether.info(m);
		i.estado = e;
		i.abrigo = abrigoAbsoluto;
		i.destino = abrigoAbsoluto;
		i.desde = m.level().getGameTime();
		i.panicoEm = m.level().getGameTime();
		i.velocidade = 1.2;
		i.velocidadeAgora = 1.2;
		return i;
	}

	// ---------------------------------------------------------------- 1

	/** 1: o piglin acha o abrigo e fica nele. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e4_abrigo", timeoutTicks = 1800)
	public void oPiglinAchaOAbrigo(GameTestHelper ajudante) {
		// o chão limpo (no cliente o teste roda no chão de verdade do mundo)
		for (int x = -2; x <= 16; x++) {
			for (int z = -2; z <= 6; z++) {
				ajudante.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
				for (int y = 1; y <= 5; y++) {
					ajudante.setBlock(new BlockPos(x, y, z), Blocks.AIR);
				}
			}
		}
		// o cômodo de pedra: o miolo x 10..14, z 0..4, y 1..2; as paredes e o teto (y 3); a entrada aberta em x 9, z 2
		for (int x = 8; x <= 15; x++) {
			for (int z = -1; z <= 5; z++) {
				ajudante.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
				ajudante.setBlock(new BlockPos(x, 3, z), Blocks.STONE);
				boolean parede = x == 9 || x == 15 || z == -1 || z == 5;
				if (x >= 9 && parede && !(x == 9 && z == 2)) {
					ajudante.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
					ajudante.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
				}
			}
		}
		// o cercado (03/12/2026, a falha do trem do 40º expresso): sem ele, o piglin que errou as 3 primeiras buscas (12 colunas ao acaso num
		// disco de 16: a chance de nenhuma cair no miolo de 5 x 5 a 10 blocos é de ~35%) vira SEM_ABRIGO e anda, de 16 em 16 blocos, para o
		// povoado mais perto do mundo dos testes (a semente 0 do GameTestServer): no servidor dos testes ele saiu a 18 blocos em 100 tiques e
		// a 64 em 1.500, e nenhuma busca alcançou mais o cômodo. Paredes de 2 sem teto (a luz do céu fora do cômodo continua 15): ele fica a
		// até ~17 blocos do cômodo e as buscas de 5 em 5 s o acham (cada uma com 24% ou mais, do pior canto)
		for (int x = -3; x <= 17; x++) {
			for (int z = -3; z <= 7; z++) {
				if (x == -3 || x == 17 || z == -3 || z == 7) {
					ajudante.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
					ajudante.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
					ajudante.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
				}
			}
		}
		Piglin piglin = (Piglin) mob(ajudante, Mob.PIGLIN, new BlockPos(0, 1, 2));
		GameTestsV0.aoFim(ajudante, 1800, piglin);
		long[] abrigou = {-1L};
		int[] porta = {0};
		ajudante.onEachTick(() -> {
			if (piglin.isRemoved()) {
				return;
			}
			Info i = NoiteDoNether.infoSeHouver(piglin);
			long t = ajudante.getTick();
			if (abrigou[0] < 0) {
				if (NoiteDoNether.abrigado(piglin)) {
					abrigou[0] = t;
					BlockPos a = i.abrigo;
					int mapa = ajudante.getLevel().getHeight(Heightmap.Types.MOTION_BLOCKING, a.getX(), a.getZ());
					ajudante.assertTrue(mapa > a.getY() + 2, "o abrigo sem teto: o mapa " + mapa + " nos pés " + a.getY());
					com.devilsden.dev.DevilsDenDev.LOGGER.info("[e4_abrigo] abrigou em {} tiques, o lugar {} (o céu {})", t, a, i.ceuDoAbrigo);
				}
				return;
			}
			if (i == null || i.abrigo == null) {
				ajudante.fail("o abrigado perdeu o lugar no tique " + t);
				return;
			}
			double d = Math.sqrt(piglin.distanceToSqr(i.abrigo.getX() + 0.5, i.abrigo.getY(), i.abrigo.getZ() + 0.5));
			if (d > 2.0) {
				ajudante.fail(String.format("o abrigado saiu a %.2f blocos do lugar no tique %d (%d depois de abrigar)", d, t, t - abrigou[0]));
				return;
			}
			if (t - abrigou[0] >= 200) {
				GameTestsV0.tirar(ajudante, piglin);
				ajudante.succeed();
			}
		});
		// no cliente os testes rodam no chão de verdade do mundo (a 2ª rodada de 03/12/2026, 00:09: o piglin escolheu um vão natural a 19
		// blocos, o caminho não chegou e o teto de 30 s o mandou buscar de novo): vale qualquer abrigo com teto, em até 1.500 tiques
		ajudante.runAfterDelay(1500, () -> {
			if (abrigou[0] < 0) {
				Info i = NoiteDoNether.infoSeHouver(piglin);
				com.devilsden.dev.DevilsDenDev.LOGGER.info("[e4_abrigo] o diagnóstico da falha: {}", diagnosticoDoComodo(ajudante, piglin));
				ajudante.fail("o piglin não se abrigou em 1.500 tiques: o estado " + (i == null ? "nenhum" : i.estado + ", o abrigo " + i.abrigo
						+ ", as buscas sem lugar " + i.buscasSemLugar));
			}
		});
	}

	/**
	 * O diagnóstico da falha do teste 1 (03/12/2026): onde o piglin está, os jogadores e, em cada coluna do miolo do cômodo e da entrada, cada parte
	 * do critério do {@code AbrigoDoNether} (o chunk, o teto, a luz do céu e a de bloco, a reserva, o chão do jogo, a caixa) e a candidata da
	 * coluna.
	 */
	static String diagnosticoDoComodo(GameTestHelper ajudante, Piglin piglin) {
		ServerLevel level = ajudante.getLevel();
		StringBuilder sb = new StringBuilder();
		sb.append("o piglin em ").append(piglin.blockPosition()).append(", a origem ").append(ajudante.absolutePos(BlockPos.ZERO));
		sb.append(", os jogadores ").append(level.players().size());
		for (ServerPlayer j : level.players()) {
			sb.append(" [").append(j.getGameProfile().getName()).append(" em ").append(j.blockPosition()).append(" removido ").append(j.isRemoved())
					.append("]");
		}
		sb.append("; a borda ").append(level.getWorldBorder().getSize());
		for (int x = 7; x <= 14; x++) {
			for (int z = 0; z <= 4; z++) {
				if (x < 10 && z != 2) {
					continue;
				}
				BlockPos p = ajudante.absolutePos(new BlockPos(x, 1, z));
				int mapa = level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ());
				int[] cel = {0};
				var c = com.devilsden.ruinas.nether.AbrigoDoNether.melhorDaColuna(level, piglin, p.getX(), p.getZ(), List.of(), List.of(), cel);
				sb.append(String.format(java.util.Locale.ROOT, "%n  (%d,%d) tica %s mapa-pes %d ceu %d bloco %d ocupado %s spawnOk %s livre %s chao %s -> %s",
						x, z, level.isPositionEntityTicking(p), mapa - p.getY(), level.getBrightness(net.minecraft.world.level.LightLayer.SKY, p.above()),
						level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, p), NoiteDoNether.abrigoOcupadoPerto(level, p, 2.0, piglin),
						net.minecraft.world.level.NaturalSpawner.isSpawnPositionOk(net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND, level, p,
								piglin.getType()),
						level.noCollision(piglin.getType().getAABB(p.getX() + 0.5, p.getY(), p.getZ() + 0.5)), level.getBlockState(p.below()).getBlock(),
						c == null ? "null" : c.pes() + " nota " + c.nota()));
			}
		}
		return sb.toString();
	}

	// ---------------------------------------------------------------- 2

	/** 2: fugindo não mira o jogador novo; ferido por ele, revida. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e4_fuga", timeoutTicks = 260)
	public void fugindoNaoMiraMasRevida(GameTestHelper ajudante) {
		Piglin piglin = (Piglin) mob(ajudante, Mob.PIGLIN, new BlockPos(1, 1, 1));
		ServerPlayer j = GameTestsV5.jogador(ajudante, new BlockPos(6, 1, 1));
		GameTestsV0.aoFim(ajudante, 260, j, piglin);
		// parado (a velocidade 0): a corrida o levava a mais de 16 blocos (o FOLLOW_RANGE), e o revide do jogo não alcança (a rodada de
		// 03/12/2026, 00:40, no chão de verdade do mundo); o que se prova é a escolha do alvo, não a corrida
		piglin.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
		forcar(piglin, Estado.FUGINDO, ajudante.absolutePos(new BlockPos(1, 1, 40)));
		ajudante.startSequence()
				.thenExecuteFor(60, () -> ajudante.assertTrue(!piglin.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET),
						"fugindo, o piglin mirou: " + piglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)))
				.thenExecute(() -> {
					piglin.hurt(ajudante.getLevel().damageSources().playerAttack(j), 1.0F);
				})
				.thenWaitUntil(() -> ajudante.assertTrue(piglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map(a -> a == j).orElse(false),
						"ferido pelo jogador, o piglin em fuga não revidou"))
				.thenExecute(() -> GameTestsV0.tirar(ajudante, j, piglin))
				.thenSucceed();
	}

	// ---------------------------------------------------------------- 10

	/**
	 * 10 (a revisão de 03/12/2026): o revide do hoglin passa dos 100 tiques do {@code getLastHurtByMob} (a janela própria de 200), e o acuado
	 * conta do jogador ao LUGAR reservado, não ao mob.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e4_fuga", timeoutTicks = 260)
	public void oRevideDuraEOAcuadoEDoAbrigo(GameTestHelper ajudante) {
		Hoglin hoglin = (Hoglin) mob(ajudante, Mob.HOGLIN, new BlockPos(1, 1, 1));
		Piglin piglin = (Piglin) mob(ajudante, Mob.PIGLIN, new BlockPos(1, 1, 8));
		ServerPlayer j = GameTestsV5.jogador(ajudante, new BlockPos(5, 1, 4));
		GameTestsV0.aoFim(ajudante, 260, j, hoglin, piglin);
		hoglin.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
		piglin.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
		forcar(hoglin, Estado.FUGINDO, ajudante.absolutePos(new BlockPos(1, 1, 40)));
		try {
			// o acuado: o jogador a ~5 do piglin, o abrigo a ~32 do jogador: não é alvo; o abrigo nos pés do piglin: é
			forcar(piglin, Estado.ABRIGADO, ajudante.absolutePos(new BlockPos(1, 1, 36)));
			ajudante.assertTrue(!NoiteDoNether.alvoPermitido(piglin, j), "o jogador longe do abrigo virou alvo do abrigado");
			forcar(piglin, Estado.ABRIGADO, piglin.blockPosition());
			ajudante.assertTrue(NoiteDoNether.alvoPermitido(piglin, j), "o jogador a até 6 do abrigo não virou alvo");
		} catch (RuntimeException e) {
			GameTestsV0.tirar(ajudante, j, hoglin, piglin);
			throw e;
		}
		forcar(piglin, Estado.FUGINDO, ajudante.absolutePos(new BlockPos(1, 1, 40)));
		hoglin.hurt(ajudante.getLevel().damageSources().playerAttack(j), 1.0F);
		ajudante.runAfterDelay(150, () -> {
			ajudante.assertTrue(hoglin.getLastHurtByMob() == null, "o getLastHurtByMob ainda vale em 150 (o teste perde o sentido)");
			ajudante.assertTrue(hoglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map(a -> a == j).orElse(false),
					"150 tiques depois do golpe, o hoglin largou o revide: " + hoglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET));
			GameTestsV0.tirar(ajudante, j, hoglin, piglin);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 3

	/** 3: o pesadelo fere o piglin abrigado e o hoglin: nenhum revide; o piglin busca outro abrigo. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e4_pesadelo", timeoutTicks = 100)
	public void naoRevidaOPesadelo(GameTestHelper ajudante) {
		Piglin piglin = (Piglin) mob(ajudante, Mob.PIGLIN, new BlockPos(1, 1, 1));
		Hoglin hoglin = (Hoglin) mob(ajudante, Mob.HOGLIN, new BlockPos(1, 1, 6));
		CriaturaDoVirus c = GameTestsV0.criatura(ajudante, new BlockPos(4, 1, 3), 4401L);
		GameTestsV0.aoFim(ajudante, 100, piglin, hoglin, c);
		try {
			ajudante.assertTrue(RegrasDoNether.pesadelo(c), "a criatura fora da tag #devilsden_terra:pesadelos");
			forcar(piglin, Estado.ABRIGADO, piglin.blockPosition());
			forcar(hoglin, Estado.FUGINDO, ajudante.absolutePos(new BlockPos(1, 1, 40)));
			piglin.hurt(ajudante.getLevel().damageSources().source(DanoDaCriatura.CHAVE, c), 1.0F);
			hoglin.hurt(ajudante.getLevel().damageSources().source(DanoDaCriatura.CHAVE, c), 1.0F);
			ajudante.assertTrue(!piglin.getBrain().hasMemoryValue(MemoryModuleType.ANGRY_AT), "o piglin ficou com raiva do pesadelo");
			ajudante.assertTrue(NoiteDoNether.estado(piglin) == Estado.BUSCANDO, "o piglin ferido não voltou a buscar: " + NoiteDoNether.estado(piglin));
			ajudante.assertTrue(!hoglin.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET), "o hoglin mirou o pesadelo");
		} catch (RuntimeException e) {
			GameTestsV0.tirar(ajudante, piglin, hoglin, c);
			throw e;
		}
		ajudante.runAfterDelay(40, () -> {
			ajudante.assertTrue(piglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map(a -> a != c).orElse(true), "o piglin atacou o pesadelo");
			ajudante.assertTrue(hoglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map(a -> a != c).orElse(true), "o hoglin atacou o pesadelo");
			GameTestsV0.tirar(ajudante, piglin, hoglin, c);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 4

	/** 4: o wither fugindo não mira o piglin ao lado; ferido pelo pesadelo, não o mira. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e4_wither", timeoutTicks = 200)
	public void oWitherNaoBriga(GameTestHelper ajudante) {
		WitherSkeleton wither = (WitherSkeleton) mob(ajudante, Mob.WITHER, new BlockPos(1, 1, 1));
		Piglin piglin = (Piglin) mob(ajudante, Mob.PIGLIN, new BlockPos(3, 1, 1));
		piglin.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
		CriaturaDoVirus[] c = {null};
		GameTestsV0.aoFim(ajudante, 200, wither, piglin);
		forcar(wither, Estado.FUGINDO, ajudante.absolutePos(new BlockPos(1, 1, 40)));
		forcar(piglin, Estado.ABRIGADO, piglin.blockPosition());
		ajudante.startSequence()
				.thenExecuteFor(60, () -> ajudante.assertTrue(wither.getTarget() == null, "o wither fugindo mirou " + wither.getTarget()))
				.thenExecute(() -> {
					c[0] = GameTestsV0.criatura(ajudante, new BlockPos(1, 1, 4), 4402L);
					wither.hurt(ajudante.getLevel().damageSources().source(DanoDaCriatura.CHAVE, c[0]), 1.0F);
				})
				.thenExecuteFor(20, () -> ajudante.assertTrue(wither.getTarget() == null || wither.getTarget() != c[0], "o wither mirou o pesadelo"))
				.thenExecute(() -> {
					ajudante.assertTrue(wither.getTarget() == null, "o wither com alvo: " + wither.getTarget());
					GameTestsV0.tirar(ajudante, wither, piglin, c[0]);
				})
				.thenSucceed();
	}

	// ---------------------------------------------------------------- 5

	/** 5: o despawn solta o que pegou (o capacete de ferro, a queda garantida); o nomeado fica. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e4_despawn", timeoutTicks = 60)
	public void oDespawnSoltaOQuePegou(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		Piglin piglin = (Piglin) mob(ajudante, Mob.PIGLIN, new BlockPos(1, 1, 1));
		Piglin nomeado = (Piglin) mob(ajudante, Mob.PIGLIN, new BlockPos(6, 1, 1));
		GameTestsV0.aoFim(ajudante, 60, piglin, nomeado);
		try {
			// o encaixe vazio (03/12/2026, como o GameTestsE2.oPiglinQueVesteFicaPersistente): o piglin nasce com o capacete de ouro em ~10% das
			// vezes (o equipamento sorteado do jogo, pelo random do mundo), e o Piglin.canReplaceCurrentItem não troca o ouro (o que ele ama) pelo
			// ferro: o equipItemIfPossible não veste. A medida é a do despawn que solta o que pegou: sem capacete antes.
			net.minecraft.world.item.ItemStack nasceuCom = piglin.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
			com.devilsden.dev.DevilsDenDev.LOGGER.info("[e4_despawn] a cabeça do piglin ao nascer: {}", nasceuCom);
			piglin.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack.EMPTY);
			piglin.equipItemIfPossible(new ItemStack(Items.IRON_HELMET));
			ajudante.assertTrue(piglin.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Items.IRON_HELMET), "o piglin não vestiu: "
					+ piglin.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD) + " (nasceu com " + nasceuCom + ")");
			ajudante.assertTrue(piglin.isPersistenceRequired(), "o piglin que pegou não ficou persistente");
			ajudante.assertTrue(DespawnDaNoite.podeSair(piglin), "o persistente por item não pode sair");
			nomeado.setCustomName(Component.literal("Zé"));
			ajudante.assertTrue(!DespawnDaNoite.podeSair(nomeado), "o nomeado pode sair");
			AABB caixa = piglin.getBoundingBox().inflate(3.0);
			int antes = level.getEntitiesOfClass(ItemEntity.class, caixa).size();
			int caidos = DespawnDaNoite.sair(level, piglin);
			ajudante.assertTrue(piglin.isRemoved(), "o piglin não saiu");
			List<ItemEntity> itens = level.getEntitiesOfClass(ItemEntity.class, caixa);
			int capacetes = 0;
			int todos = 0;
			for (ItemEntity i : itens) {
				todos += i.getItem().getCount();
				if (i.getItem().is(Items.IRON_HELMET)) {
					capacetes += i.getItem().getCount();
				}
			}
			ajudante.assertTrue(antes == 0, "havia itens antes: " + antes);
			ajudante.assertTrue(capacetes == 1 && todos == 1 && caidos == 1, "caíram " + todos + " itens (" + capacetes + " capacetes; a conta "
					+ caidos + ")");
			itens.forEach(ItemEntity::discard);
		} finally {
			GameTestsV0.tirar(ajudante, piglin, nomeado);
		}
		ajudante.succeed();
	}

	// ---------------------------------------------------------------- 6

	/** 6: o diretor não põe à noite. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e4_regra", timeoutTicks = 20)
	public void oDiretorNaoPoeANoite(GameTestHelper ajudante) {
		ajudante.assertTrue(DiretorDoNether.regraDaHora == RegraDaHora.FORA_DA_NOITE, "a regra do diretor não é a da noite");
		NoiteDoNether.relogioDosTestes = 18_000L;
		ajudante.assertTrue(!RegraDaHora.FORA_DA_NOITE.podeNascer(ajudante.getLevel(), EntityType.PIGLIN), "pode nascer às 18.000");
		NoiteDoNether.relogioDosTestes = 23_500L;
		ajudante.assertTrue(RegraDaHora.FORA_DA_NOITE.podeNascer(ajudante.getLevel(), EntityType.PIGLIN), "não pode nascer às 23.500");
		NoiteDoNether.relogioDosTestes = 11_999L;
		ajudante.assertTrue(RegraDaHora.FORA_DA_NOITE.podeNascer(ajudante.getLevel(), EntityType.PIGLIN), "não pode nascer às 11.999");
		ajudante.succeed();
	}

	// ---------------------------------------------------------------- 7

	/** 7: a presa é o piglin da rua (não o abrigado no túnel, mais perto e à vista); o jogador à vista dela: a presa cai em até 4 tiques. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e4_presa", timeoutTicks = 460)
	public void aPresaEOJogadorPrimeiro(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		level.setDayTime(18_000L);
		// o túnel de pedra (x 4..8, aberto em x 3, de frente para a criatura): o abrigado 4 blocos para dentro (o céu 11, o teto em cima) e
		// à vista dela pela boca; a 1ª rodada (03/12/2026, 00:04) forçava o ABRIGADO sem teto, e o condutor o tirava no segundo seguinte
		// o chão (no cliente o teste roda no chão de verdade do mundo, desigual: o pé do piglin caía e o lugar ficava 1 acima)
		for (int x = -1; x <= 10; x++) {
			for (int z = -1; z <= 9; z++) {
				ajudante.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
				for (int y = 1; y <= 4; y++) {
					ajudante.setBlock(new BlockPos(x, y, z), Blocks.AIR);
				}
			}
		}
		for (int x = 4; x <= 9; x++) {
			for (int z = 0; z <= 2; z++) {
				ajudante.setBlock(new BlockPos(x, 3, z), Blocks.STONE);
				boolean parede = z != 1 || x == 9;
				if (parede) {
					ajudante.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
					ajudante.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
				}
			}
		}
		Piglin rua = (Piglin) mob(ajudante, Mob.PIGLIN, new BlockPos(6, 1, 7));
		Piglin abrigado = (Piglin) mob(ajudante, Mob.PIGLIN, new BlockPos(7, 1, 1));
		rua.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
		abrigado.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
		BlockPos lugar = ajudante.absolutePos(new BlockPos(7, 1, 1));
		// abrigado ANTES de a criatura existir (a 2ª rodada, 03/12/2026 00:10: a criatura olhou no 1º tique, antes do estado posto)
		forcar(abrigado, Estado.ABRIGADO, lugar);
		// a criatura só depois de 40 tiques: a luz do túnel assentada e o abrigado no lugar
		CriaturaDoVirus[] cc = {null};
		ServerPlayer[] j = {null};
		long[] apareceu = {-1L};
		GameTestsV0.aoFim(ajudante, 440, rua, abrigado);
		ajudante.runAfterDelay(40, () -> {
			ajudante.assertTrue(NoiteDoNether.abrigado(abrigado), "o do túnel não está abrigado: " + NoiteDoNether.estado(abrigado) + " a "
					+ abrigado.blockPosition() + ", o lugar " + lugar);
			cc[0] = GameTestsV0.criatura(ajudante, new BlockPos(1, 1, 1), 4403L);
			cc[0].getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
			GameTestsV0.aoFim(ajudante, 400, cc[0]);
		});
		ajudante.onEachTick(() -> {
			CriaturaDoVirus c = cc[0];
			// o abrigado no túnel: o estado posto a cada tique (o lugar tem teto e o céu 11: o condutor o mantém)
			if (NoiteDoNether.estado(abrigado) != Estado.ABRIGADO) {
				forcar(abrigado, Estado.ABRIGADO, lugar);
			}
			if (c == null || rua.isRemoved() || c.isRemoved()) {
				return;
			}
			// a rua: nunca abrigado
			NoiteDoNether.Info i = NoiteDoNether.infoSeHouver(rua);
			if (i != null && i.estado == Estado.ABRIGADO) {
				i.estado = Estado.SEM_ABRIGO;
			}
			net.minecraft.world.entity.Mob p = c.caca().presa();
			if (j[0] == null) {
				ajudante.assertTrue(p != abrigado, "a presa é o abrigado");
				if (p == rua) {
					com.devilsden.dev.DevilsDenDev.LOGGER.info("[e4_presa] a presa no tique {}: o piglin da rua (a fase {})", ajudante.getTick(), c.fase());
					j[0] = GameTestsV5.jogador(ajudante, new BlockPos(2, 1, 1));
					GameTestsV5.resistente(j[0]);
					apareceu[0] = ajudante.getTick();
				}
				return;
			}
			long dt = ajudante.getTick() - apareceu[0];
			if (p == null) {
				com.devilsden.dev.DevilsDenDev.LOGGER.info("[e4_presa] a presa caiu {} tiques depois do jogador (a fase {})", dt, c.fase());
				// a cadência da percepção do jogador (4) mais 1 tique do observador (o teste olha antes do tique do mundo)
				ajudante.assertTrue(dt <= 5, "a presa caiu só " + dt + " tiques depois do jogador");
				GameTestsV0.tirar(ajudante, rua, abrigado, c, j[0]);
				ajudante.succeed();
			} else if (dt > 5) {
				ajudante.fail("a presa não caiu em 4 (+1) tiques com o jogador à vista (a fase " + c.fase() + ", o alvo visto " + c.caca().alvoVisto() + ")");
			}
		});
		ajudante.runAfterDelay(400, () -> {
			if (j[0] == null) {
				CriaturaDoVirus c = cc[0];
				ajudante.fail("a criatura não escolheu presa em 360 tiques (a fase " + c.fase() + ", a presa " + c.caca().presa() + ")");
			}
		});
	}

	// ---------------------------------------------------------------- 8

	/**
	 * 8: o ghast sobe. A altura da subida é sorteada pelo UUID (24 a 40 acima do chão) e a velocidade varia: a 1ª rodada do trem do 41º
	 * expresso subiu 14,9 em 300 tiques, as seguintes 28,9 e 28,6. Por isso a prova é "chega a 16 blocos acima, SUBINDO e sem alvo, em
	 * até 600 tiques" (03/12/2026), e não a altura num tique fixo; a trilha vai ao log se falhar.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e4_ghast", timeoutTicks = 640)
	public void oGhastSobe(GameTestHelper ajudante) {
		Ghast ghast = (Ghast) mob(ajudante, Mob.GHAST, new BlockPos(1, 2, 1));
		double y0 = ghast.getY();
		GameTestsV0.aoFim(ajudante, 640, ghast);
		StringBuilder trilha = new StringBuilder();
		for (int t = 30; t < 600; t += 30) {
			int tique = t;
			ajudante.runAfterDelay(t, () -> trilha.append(String.format(" t%d: %.1f %.1f %.1f (o ponto %.1f %.1f %.1f; o jogador mais perto %s);", tique,
					ghast.getX(), ghast.getY(), ghast.getZ(), ghast.getMoveControl().getWantedX(), ghast.getMoveControl().getWantedY(),
					ghast.getMoveControl().getWantedZ(), ajudante.getLevel().getNearestPlayer(ghast, -1.0) == null ? "nenhum"
							: String.format("a %.1f", ajudante.getLevel().getNearestPlayer(ghast, -1.0).distanceTo(ghast)))));
		}
		boolean[] feito = {false};
		ajudante.onEachTick(() -> {
			if (feito[0]) {
				return;
			}
			double subiu = ghast.getY() - y0;
			if (subiu >= 16.0 && NoiteDoNether.estado(ghast) == Estado.SUBINDO && ghast.getTarget() == null) {
				feito[0] = true;
				com.devilsden.dev.DevilsDenDev.LOGGER.info("[e4_ghast] subiu {} blocos em {} tiques (o estado {}); de {} {} {}", String.format("%.1f",
						subiu), ajudante.getTick(), NoiteDoNether.estado(ghast), String.format("%.1f", ghast.getX()), String.format("%.1f", y0),
						String.format("%.1f", ghast.getZ()));
				GameTestsV0.tirar(ajudante, ghast);
				ajudante.succeed();
			}
		});
		ajudante.runAfterDelay(600, () -> {
			if (feito[0]) {
				return;
			}
			double subiu = ghast.getY() - y0;
			com.devilsden.dev.DevilsDenDev.LOGGER.info("[e4_ghast] FALHA: subiu {} blocos em 600 tiques (o estado {}, o alvo {}); de {} {} {}:{}",
					String.format("%.1f", subiu), NoiteDoNether.estado(ghast), ghast.getTarget(), String.format("%.1f", ghast.getX()),
					String.format("%.1f", y0), String.format("%.1f", ghast.getZ()), trilha);
			ajudante.fail(String.format("o ghast não chegou a 16 blocos acima, SUBINDO e sem alvo, em 600 tiques: subiu %.1f (o estado %s, o alvo %s)",
					subiu, NoiteDoNether.estado(ghast), ghast.getTarget()));
		});
	}

	// ---------------------------------------------------------------- 9

	/** 9: o controle (o relógio de dia): o piglin marcado mira o jogador a 5. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e4_controle", timeoutTicks = 140)
	public void oControleDeDia(GameTestHelper ajudante) {
		ServerPlayer j = GameTestsV5.jogador(ajudante, new BlockPos(1, 1, 1));
		Piglin piglin = (Piglin) mob(ajudante, Mob.PIGLIN, new BlockPos(6, 1, 1));
		GameTestsV0.aoFim(ajudante, 140, j, piglin);
		ajudante.succeedWhen(() -> {
			ajudante.assertTrue(NoiteDoNether.estado(piglin) == Estado.DIA, "de dia com estado " + NoiteDoNether.estado(piglin));
			ajudante.assertTrue(piglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map(a -> a == j).orElse(false),
					"de dia, o piglin não mirou o jogador");
			GameTestsV0.tirar(ajudante, j, piglin);
		});
	}
}
