package com.devilsden.dev.gametest;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.dev.DevilsDenDev;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.entidade.Visao;
import com.devilsden.criaturas.noite.DanoDaCriatura;
import com.devilsden.criaturas.noite.DiretorDaNoite;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.datafixers.util.Either;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestListener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

import org.jetbrains.annotations.Nullable;

/**
 * Os GameTests da V0: o tronco da criatura (o não morre, o /kill, o sono, o barco; o tipo sem disco, os atributos, o "viu", o Pacífico, as
 * imunidades e o /dd criatura). A família dev-gt-v0: SÓ a V0 escreve aqui.
 * <p>
 * Rodam no trem, depois do build: {@code gradlew.bat :dev:runGametest} (um mundo plano novo, no criativo, sem o diretor: o mundo plano não é
 * o do Devils Den, e a entidade não depende dele). O relatório em {@code <DEVILSDEN_BUILD>/run-gametest/junit.xml}.
 * <p>
 * O JOGADOR DE TESTE EM SOBREVIVÊNCIA ({@link #jogadorEmSobrevivencia}): o {@code makeMockSurvivalPlayer} do jogo fica FORA do mundo, e o
 * {@code makeMockServerPlayerInLevel} entra no mundo mas CRIATIVO ({@code GameTestHelper.java:189-201}, {@code :227-241}), e o criativo não é
 * alvo. A cópia daqui entra no mundo com o {@code isCreative()} falso e o modo de jogo sobrevivência. A V4 e a V5 o usam.
 */
public class GameTestsV0 implements FabricGameTest {
	// ---------------------------------------------------------------- a rede da higiene (22/11/2026, aprovada pelo integrador)

	/** Os UUIDs das entidades de teste em andamento: o UUID entra no {@link #soDoTeste} e sai quando o teste dela acaba. */
	private static final Set<UUID> DE_TESTE = new HashSet<>();
	/** As criaturas soltas já avisadas no log (cada uma uma vez só). */
	private static final Set<UUID> AVISADAS = new HashSet<>();
	@Nullable
	private static Field campoTestInfo;
	private static boolean semRede;

	/**
	 * Liga a entidade ao teste dela: quando o teste ACABA, por qualquer caminho, ela sai do mundo (o {@link #tirar}). O aviso vem do
	 * {@code GameTestListener} no {@code GameTestInfo} do teste ({@code GameTestInfo.addListener}, público, {@code GameTestInfo.java:201}): o
	 * {@code tick} do teste chama o {@code testPassed} ou o {@code testFailed} no tique em que ele termina ({@code :56-67}), seja no sucesso, na
	 * falha de uma asserção, no tempo esgotado ({@code :91-99}) ou no método do teste lançando ({@code startTest}, {@code :106-118}, que cai no
	 * {@code fail}). O {@code GameTestInfo} só se alcança pelo campo privado do {@code GameTestHelper} (a reflexão, só no GameTest do dev, nunca
	 * no pack), achado pelo TIPO, o único campo {@code GameTestInfo} dele (o {@link #infoDo}); se não houver um só, a rede desliga com uma linha
	 * no log, e fica o comportamento de antes (o {@link #tirar} de cada teste). O {@link #criatura} e o {@link #jogadorEmSobrevivencia} já
	 * ligam; quem cria a própria entidade (o jogador do escudo da V4, o ouvinte do abrigo, o da V6) chama este.
	 */
	public static <E extends Entity> E soDoTeste(GameTestHelper ajudante, E entidade) {
		GameTestInfo info = infoDo(ajudante);
		if (info != null) {
			DE_TESTE.add(entidade.getUUID());
			info.addListener(new GameTestListener() {
				@Override
				public void testStructureLoaded(GameTestInfo i) {
				}

				@Override
				public void testPassed(GameTestInfo i) {
					fimDoTeste(ajudante, entidade);
				}

				@Override
				public void testFailed(GameTestInfo i) {
					fimDoTeste(ajudante, entidade);
				}
			});
		}
		return entidade;
	}

	private static void fimDoTeste(GameTestHelper ajudante, Entity entidade) {
		DE_TESTE.remove(entidade.getUUID());
		tirar(ajudante, entidade);
	}

	/**
	 * O {@code GameTestInfo} do teste, pelo campo privado do {@code GameTestHelper} achado pelo TIPO (22/11/2026, a conferência da 7ª onda): o
	 * nome {@code testInfo} só existe em Mojmap, no dev; no jar de produção (em intermediary: o servidor de fumaça da P1, a rodada B do M8) o
	 * nome é outro, e a busca pelo nome deixava a rede SEMPRE desligada. O tipo vale nos dois: o único campo de instância {@code GameTestInfo}
	 * do {@code GameTestHelper}. Nenhum ou mais de um: a rede desliga com o aviso, como antes. Null se a rede está desligada.
	 */
	@Nullable
	static GameTestInfo infoDo(GameTestHelper ajudante) {
		if (semRede) {
			return null;
		}
		try {
			if (campoTestInfo == null) {
				Field achado = null;
				int quantos = 0;
				for (Field f : GameTestHelper.class.getDeclaredFields()) {
					if (f.getType() == GameTestInfo.class && !Modifier.isStatic(f.getModifiers())) {
						achado = f;
						quantos++;
					}
				}
				if (quantos != 1) {
					throw new NoSuchFieldException(quantos + " campos GameTestInfo no GameTestHelper (o esperado: um só)");
				}
				achado.setAccessible(true);
				campoTestInfo = achado;
			}
			return (GameTestInfo) campoTestInfo.get(ajudante);
		} catch (ReflectiveOperationException | RuntimeException e) {
			semRede = true;
			DevilsDenDev.LOGGER.warn("[aviso] a rede da higiene dos GameTests ficou desligada (o campo GameTestInfo do GameTestHelper): {}", e.toString());
			return null;
		}
	}

	/**
	 * O sinal sem derrubar nada: uma linha {@code [aviso]} para cada criatura no mundo que não é de teste nenhum em andamento (a que sobrou de
	 * um teste que a pôs sem a rede), com a semente e a posição. Nunca falha o teste. Com a rede desligada, não avisa (toda criatura pareceria
	 * solta).
	 */
	static void avisarAsSoltas(ServerLevel level) {
		if (semRede) {
			return;
		}
		for (Entity e : level.getAllEntities()) {
			if (e instanceof CriaturaDoVirus c && !c.isRemoved() && !DE_TESTE.contains(c.getUUID()) && AVISADAS.add(c.getUUID())) {
				DevilsDenDev.LOGGER.warn(String.format(Locale.ROOT,
						"[aviso] uma criatura que não é de teste nenhum em andamento: a semente %d em (%.1f, %.1f, %.1f), a fase %s, o dono %s "
								+ "(a do diretor de um teste da V5 também aparece aqui: ela não passa pela rede)", c.getSemente(), c.getX(), c.getY(),
						c.getZ(), c.fase(), c.dono()));
			}
		}
	}

	/** O jogador de teste em sobrevivência, dentro do mundo (o {@code placeNewPlayer} com a conexão falsa). Tire com {@link #remover}. */
	public static ServerPlayer jogadorEmSobrevivencia(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		ServerPlayer jogador = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "teste-sobrevivencia")) {
			@Override
			public boolean isSpectator() {
				return false;
			}

			@Override
			public boolean isCreative() {
				return false;
			}
		};
		level.getServer().getPlayerList().placeNewPlayer(new Connection(PacketFlow.SERVERBOUND), jogador);
		jogador.setGameMode(GameType.SURVIVAL);
		// a rede: o jogador sai do mundo quando o teste dele acaba, por qualquer caminho
		return soDoTeste(ajudante, jogador);
	}

	/** Tira o jogador de teste do mundo (ele não sai sozinho: a conexão é falsa). */
	public static void remover(GameTestHelper ajudante, ServerPlayer jogador) {
		ajudante.getLevel().getServer().getPlayerList().remove(jogador);
	}

	/**
	 * Tira do mundo o que o teste pôs (22/11/2026, a higiene dos GameTests): a entidade sai (o {@code discard}), o jogador de teste sai da
	 * lista (o {@link #remover}). A criatura de um teste NUNCA sobrevive ao teste dela: solta, ela caça o jogador em sobrevivência de outro
	 * lote (o 23º expresso: a do {@code naoSomeLonge} pegou o jogador do {@code atordoaEVolta}).
	 */
	public static void tirar(GameTestHelper ajudante, Entity... quem) {
		for (Entity e : quem) {
			if (e instanceof ServerPlayer j) {
				if (!j.isRemoved()) {
					remover(ajudante, j);
				}
			} else if (e != null && !e.isRemoved()) {
				e.discard();
			}
		}
	}

	/** A rede do tempo esgotado: 2 tiques antes do fim do tempo do teste (o que falhou por tempo), tira o que ele pôs. */
	public static void aoFim(GameTestHelper ajudante, int timeout, Entity... quem) {
		ajudante.runAfterDelay(timeout - 2, () -> tirar(ajudante, quem));
	}

	/** Uma criatura com a semente dada ANTES do addFreshEntity (como o diretor faz), no meio do bloco relativo. */
	public static CriaturaDoVirus criatura(GameTestHelper ajudante, BlockPos relativo, long semente) {
		ServerLevel level = ajudante.getLevel();
		// o sinal das soltas ANTES de pôr a nova (a rede liga a nova ao teste dela; só o log, nada falha)
		infoDo(ajudante);
		avisarAsSoltas(level);
		CriaturaDoVirus c = CriaturaDoVirus.TIPO.create(level);
		BlockPos p = ajudante.absolutePos(relativo);
		c.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
		c.setSemente(semente);
		level.addFreshEntity(c);
		// a rede: a criatura do teste nunca sobrevive ao teste dela
		return soDoTeste(ajudante, c);
	}

	// ---------------------------------------------------------------- os 4 do pedido

	/** Atordoa e volta: a pancada que zera a barra não mata; ela fica atordoada, levanta e volta a caçar com a vida cheia. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v0_atordoa", timeoutTicks = 800)
	public void atordoaEVolta(GameTestHelper ajudante) {
		ajudante.getLevel().setDayTime(18_000L);
		ServerPlayer jogador = jogadorEmSobrevivencia(ajudante);
		BlockPos p = ajudante.absolutePos(new BlockPos(1, 1, 1));
		jogador.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
		CriaturaDoVirus c = criatura(ajudante, new BlockPos(1, 1, 4), 7L);
		aoFim(ajudante, 800, c, jogador);
		try {
			c.setTarget(jogador);
			c.ordenar(Ordem.CACAR);
			ajudante.assertTrue(c.fase() == Fase.CACA, "não está caçando: " + c.fase());
			boolean feriu = c.hurt(ajudante.getLevel().damageSources().playerAttack(jogador), 1000.0F);
			ajudante.assertTrue(feriu, "a pancada não feriu");
			ajudante.assertTrue(c.isAlive() && !c.isRemoved() && !c.isDeadOrDying(), "a pancada a matou");
			ajudante.assertTrue(c.getHealth() >= CriaturaDoVirus.PISO_DA_VIDA, "a vida passou do piso: " + c.getHealth());
			ajudante.assertTrue(c.fase() == Fase.ATORDOADA, "não ficou atordoada: " + c.fase());
			// mais pancadas atordoada: não morre, não renova o tempo
			c.invulnerableTime = 0;
			c.hurt(ajudante.getLevel().damageSources().playerAttack(jogador), 1000.0F);
			ajudante.assertTrue(c.isAlive() && c.fase() == Fase.ATORDOADA, "a 2ª pancada mudou a fase: " + c.fase());
		} catch (RuntimeException e) {
			tirar(ajudante, c, jogador);
			throw e;
		}
		ajudante.succeedWhen(() -> {
			ajudante.assertTrue(c.fase() == Fase.CACA, "ainda " + c.fase());
			ajudante.assertTrue(c.getHealth() == c.getMaxHealth(), "a vida não voltou cheia: " + c.getHealth());
			ajudante.assertTrue(c.isAlive() && !c.isRemoved(), "sumiu");
			// a criatura E o jogador saem: solta, ela caçaria o jogador de outro lote
			tirar(ajudante, c, jogador);
		});
	}

	/** O /kill remove (sem morte, sem loot); o vazio também. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oKillRemove(GameTestHelper ajudante) {
		MinecraftServer servidor = ajudante.getLevel().getServer();
		CriaturaDoVirus c = criatura(ajudante, new BlockPos(2, 1, 2), 11L);
		CriaturaDoVirus v = null;
		try {
			servidor.getCommands().performPrefixedCommand(servidor.createCommandSourceStack().withSuppressedOutput(), "kill " + c.getStringUUID());
			ajudante.assertTrue(c.isRemoved(), "o /kill não a removeu");
			ajudante.assertTrue(c.getRemovalReason() == Entity.RemovalReason.KILLED, "removida por " + c.getRemovalReason());
			v = criatura(ajudante, new BlockPos(5, 1, 5), 12L);
			v.hurt(ajudante.getLevel().damageSources().fellOutOfWorld(), 4.0F);
			ajudante.assertTrue(v.isRemoved(), "o vazio não a removeu");
		} finally {
			// se o /kill ou o vazio falharem, a criatura não fica solta
			tirar(ajudante, c, v);
		}
		ajudante.succeed();
	}

	/** A cama não deixa dormir e marca o ponto (com o jogador do jogo, o criativo: o "monstros por perto" não entra). */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
	public void aCamaNaoDeixaDormirEMarcaOPonto(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long antes = level.getDayTime();
		level.setDayTime(18_000L);
		BlockState cama = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
		BlockPos pe = new BlockPos(3, 1, 3);
		BlockPos cabeca = new BlockPos(3, 1, 4);
		ajudante.setBlock(pe, cama.setValue(BedBlock.PART, BedPart.FOOT));
		ajudante.setBlock(cabeca, cama.setValue(BedBlock.PART, BedPart.HEAD));
		BlockPos camaAbs = ajudante.absolutePos(cabeca);
		ServerPlayer jogador = ajudante.makeMockServerPlayerInLevel();
		jogador.moveTo(camaAbs.getX() + 1.5, camaAbs.getY(), camaAbs.getZ() + 0.5, 0.0F, 0.0F);
		ajudante.runAfterDelay(3, () -> {
			Either<Player.BedSleepingProblem, Unit> r = jogador.startSleepInBed(camaAbs);
			level.setDayTime(antes);
			ajudante.assertTrue(r.left().orElse(null) == Player.BedSleepingProblem.OTHER_PROBLEM, "a cama deixou dormir ou deu outro problema: " + r);
			ajudante.assertFalse(jogador.isSleeping(), "o jogador está dormindo");
			ajudante.assertTrue(camaAbs.equals(jogador.getRespawnPosition()), "a cama não marcou o ponto: " + jogador.getRespawnPosition());
			ajudante.getLevel().getServer().getPlayerList().remove(jogador);
			ajudante.succeed();
		});
	}

	/** O barco (e o carrinho) não a leva: o canRide falso (o molde do Warden). */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
	public void oBarcoNaoALeva(GameTestHelper ajudante) {
		CriaturaDoVirus c = criatura(ajudante, new BlockPos(3, 1, 3), 13L);
		Boat barco = ajudante.spawn(EntityType.BOAT, new BlockPos(3, 1, 3));
		Minecart carrinho = ajudante.spawn(EntityType.MINECART, new BlockPos(5, 1, 3));
		try {
			ajudante.assertFalse(c.startRiding(barco), "subiu no barco");
			ajudante.assertFalse(c.startRiding(carrinho), "subiu no carrinho");
		} catch (RuntimeException e) {
			tirar(ajudante, c, barco, carrinho);
			throw e;
		}
		ajudante.runAfterDelay(40, () -> {
			try {
				ajudante.assertFalse(c.isPassenger(), "o barco a levou (o empurrão do barco)");
			} finally {
				tirar(ajudante, c, barco, carrinho);
			}
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- as linhas da lista da V0

	/** O tipo nunca vai para o disco, o rastreio de 6 chunks, os atributos de partida, o degrau e o tipo de dano no registro. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oTipoEOsAtributos(GameTestHelper ajudante) {
		EntityType<CriaturaDoVirus> tipo = CriaturaDoVirus.TIPO;
		ajudante.assertFalse(tipo.canSerialize(), "o tipo serializa: a criatura iria para o disco");
		ajudante.assertTrue(tipo.clientTrackingRange() == CriaturaDoVirus.RASTREIO_CHUNKS, "o rastreio: " + tipo.clientTrackingRange());
		ajudante.assertTrue(tipo.getCategory() == MobCategory.MONSTER, "a categoria: " + tipo.getCategory());
		CriaturaDoVirus c = criatura(ajudante, new BlockPos(2, 1, 2), 42L);
		try {
			ajudante.assertTrue(c.getSemente() == 42L && c.genoma().semente() == 42L, "a semente dada antes do addFreshEntity não ficou");
			// o caminho do disco: o chunk grava cada entidade pelo save(tag) (o EntityStorage), e a nossa responde "não"
			ajudante.assertFalse(c.save(new CompoundTag()), "a criatura se gravaria com o chunk");
			// a semente volta igual pelo NBT (o /summon com dados, o /data): um long, nunca um double (a cópia nunca entra no mundo)
			CompoundTag dados = c.saveWithoutId(new CompoundTag());
			CriaturaDoVirus copia = CriaturaDoVirus.TIPO.create(ajudante.getLevel());
			copia.load(dados);
			ajudante.assertTrue(copia.getSemente() == 42L && copia.genoma().equals(c.genoma()), "a semente não voltou igual: " + copia.getSemente());
			ajudante.assertTrue(c.getMaxHealth() == (float) CriaturaDoVirus.VIDA, "a vida: " + c.getMaxHealth());
			ajudante.assertTrue(c.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) == CriaturaDoVirus.DANO, "o dano");
			ajudante.assertTrue(c.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) == CriaturaDoVirus.VELOCIDADE, "a velocidade");
			ajudante.assertTrue(c.getAttributeBaseValue(Attributes.FOLLOW_RANGE) == CriaturaDoVirus.SEGUIR, "o seguir");
			double recuo = c.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
			ajudante.assertTrue(recuo >= 0.8 && recuo <= 1.0, "o recuo: " + recuo);
			ajudante.assertTrue(c.maxUpStep() == CriaturaDoVirus.DEGRAU, "o degrau: " + c.maxUpStep());
			ajudante.assertTrue(c.getBbWidth() < 1.0F, "a largura " + c.getBbWidth() + " não passa na porta");
			ajudante.assertTrue(ajudante.getLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).containsKey(DanoDaCriatura.CHAVE),
					"o tipo de dano devilsden_criaturas:criatura não carregou");
			ajudante.assertTrue(ajudante.getLevel().getGameRules().getBoolean(DiretorDaNoite.REGRA), "a regra criaturasDaNoite começa desligada");
		} finally {
			tirar(ajudante, c);
		}
		ajudante.succeed();
	}

	/** Imune a queda, sufocar e espinho; o fogo fere (é a fraqueza). */
	@GameTest(template = EMPTY_STRUCTURE)
	public void asImunidades(GameTestHelper ajudante) {
		CriaturaDoVirus c = criatura(ajudante, new BlockPos(2, 1, 2), 21L);
		try {
			var danos = ajudante.getLevel().damageSources();
			ajudante.assertFalse(c.hurt(danos.fall(), 30.0F), "a queda feriu");
			ajudante.assertFalse(c.hurt(danos.inWall(), 30.0F), "a parede feriu");
			ajudante.assertFalse(c.hurt(danos.cactus(), 30.0F), "o cacto feriu");
			ajudante.assertFalse(c.hurt(danos.sweetBerryBush(), 30.0F), "o espinho feriu");
			ajudante.assertTrue(c.getHealth() == c.getMaxHealth(), "a vida baixou: " + c.getHealth());
			ajudante.assertTrue(c.hurt(danos.onFire(), 2.0F), "o fogo não feriu");
		} finally {
			tirar(ajudante, c);
		}
		ajudante.succeed();
	}

	/**
	 * Não some longe: o checkDespawn com o único jogador a 200 blocos não a tira. Num lote só dele (o integrador, 20/11/2026): com as metas da
	 * caça da V4, a criatura de um teste caça o jogador em sobrevivência de outro.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v0_longe")
	public void naoSomeLonge(GameTestHelper ajudante) {
		ServerPlayer jogador = jogadorEmSobrevivencia(ajudante);
		BlockPos p = ajudante.absolutePos(new BlockPos(2, 1, 2));
		jogador.moveTo(p.getX() + 200.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
		CriaturaDoVirus c = criatura(ajudante, new BlockPos(2, 1, 2), 31L);
		try {
			ajudante.assertFalse(c.removeWhenFarAway(1.0E6), "o removeWhenFarAway");
			c.checkDespawn();
			ajudante.assertFalse(c.isRemoved(), "o checkDespawn a tirou");
		} finally {
			// a criatura (que NÃO some sozinha: é o que o teste prova) sai junto com o jogador; solta, ela pegou o jogador do atordoaEVolta
			// no 23º expresso
			tirar(ajudante, c, jogador);
		}
		ajudante.succeed();
	}

	/** O "viu": de frente a 6 blocos, sim; de costas, não; com a parede no meio, não. Num lote só dele (o mesmo porquê do naoSomeLonge). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v0_viu")
	public void oViu(GameTestHelper ajudante) {
		ServerPlayer jogador = jogadorEmSobrevivencia(ajudante);
		BlockPos p = ajudante.absolutePos(new BlockPos(1, 1, 1));
		// olhando para o sul (+z), a criatura 6 blocos ao sul; o olhar do jogador é o da CABEÇA (o getViewVector usa o yHeadRot)
		jogador.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
		jogador.setYHeadRot(0.0F);
		CriaturaDoVirus c = criatura(ajudante, new BlockPos(1, 1, 7), 41L);
		try {
			ajudante.assertTrue(Visao.viu(jogador, c), "de frente e sem nada no meio, não viu");
			jogador.setYRot(180.0F);
			jogador.setYHeadRot(180.0F);
			ajudante.assertFalse(Visao.viu(jogador, c), "de costas, viu");
			jogador.setYRot(0.0F);
			jogador.setYHeadRot(0.0F);
			for (int x = 0; x <= 2; x++) {
				for (int y = 0; y <= 4; y++) {
					ajudante.setBlock(new BlockPos(x, y, 4), Blocks.STONE);
				}
			}
			ajudante.assertFalse(Visao.viu(jogador, c), "viu através da pedra");
		} finally {
			tirar(ajudante, c, jogador);
		}
		ajudante.succeed();
	}

	/** O /dd criatura tem os 5 subcomandos da V0 debaixo da raiz. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void osComandosDaV0(GameTestHelper ajudante) {
		CommandNode<CommandSourceStack> raiz = ajudante.getLevel().getServer().getCommands().getDispatcher().getRoot().getChild("dd")
				.getChild("criatura");
		ajudante.assertTrue(raiz != null, "não há o /dd criatura");
		for (String sub : List.of("invocar", "vitrine", "contar", "desligar", "ligar")) {
			ajudante.assertTrue(raiz.getChild(sub) != null, "/dd criatura " + sub + " sumiu");
		}
		ajudante.succeed();
	}

	/**
	 * No Pacífico ela não some na hora (o shouldDespawnInPeaceful falso): se enterra e sai do mundo no fim. Num lote só dela: a dificuldade
	 * vale para o mundo inteiro, e as outras criaturas dos testes do lote se enterrariam junto.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v0_pacifico", timeoutTicks = 200)
	public void oPacificoEnterra(GameTestHelper ajudante) {
		MinecraftServer servidor = ajudante.getLevel().getServer();
		Difficulty antes = ajudante.getLevel().getDifficulty();
		CriaturaDoVirus c = criatura(ajudante, new BlockPos(2, 1, 2), 51L);
		// a rede do tempo esgotado (aos 198 tiques): no mesmo tique, o GameTestInfo.tickInternal roda o runAtTickTime ANTES da sequência do
		// succeedWhen; por isso a rede guarda primeiro se ela saiu do mundo sozinha, depois a tira e devolve a dificuldade (sem isso, o teste
		// que falha deixaria o servidor inteiro no Pacífico) e, se ela não tinha saído, falha. Sem o "saiu", o tirar da rede fazia o
		// c.isRemoved() do succeedWhen passar no mesmo tique, e a criatura que nunca sai do mundo dava verde aos 198 (a conferência da 7ª
		// onda, 22/11/2026)
		ajudante.runAfterDelay(198, () -> {
			boolean saiu = c.isRemoved();
			Fase fase = c.fase();
			tirar(ajudante, c);
			servidor.setDifficulty(antes, true);
			if (!saiu) {
				ajudante.fail("no Pacífico ela não saiu do mundo em 198 tiques: " + fase);
			}
		});
		servidor.setDifficulty(Difficulty.PEACEFUL, true);
		c.checkDespawn();
		if (c.isRemoved()) {
			servidor.setDifficulty(antes, true);
			ajudante.fail("o Pacífico a tirou na hora");
			return;
		}
		ajudante.runAfterDelay(5, () -> {
			if (c.fase() != Fase.ENTERRANDO && !c.isRemoved()) {
				tirar(ajudante, c);
				servidor.setDifficulty(antes, true);
				ajudante.fail("no Pacífico não se enterrou: " + c.fase());
			}
		});
		ajudante.succeedWhen(() -> {
			ajudante.assertTrue(c.isRemoved(), "ainda no mundo: " + c.fase());
			servidor.setDifficulty(antes, true);
		});
	}

	/**
	 * O SUMMON PELO CONSOLE (22/11/2026, o pedido da P1: a 2.5 do plano, "o summon pelo console funciona"; o servidor dedicado de fumaça para
	 * no EULA, e o GameTestServer não tem console): o {@code summon devilsden_criaturas:criatura x y z} pela fonte do CONSOLE do servidor (o
	 * {@code createCommandSourceStack}, a permissão 4), com a saída calada, numa posição do teste. Confere o id do tipo no registro (o
	 * {@code CriaturaDoVirus.registrar}: {@code DevilsDenCriaturas.id("criatura")}) e que nasceu ali UMA criatura do tipo certo, viva, no ponto
	 * dado. As novas se contam pela diferença no mundo inteiro (as de antes do comando e as de depois; nada mais nasce durante o método
	 * do teste), então uma que nascesse fora do ponto também conta e também sai: a rede ({@link #soDoTeste}) liga cada nova ao teste antes
	 * das asserções, e o {@link #tirar} a tira no fim. Num lote só dele.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v0_summon")
	public void oSummonPeloConsoleFunciona(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		MinecraftServer servidor = level.getServer();
		// a fonte do console invoca no overworld (o createCommandSourceStack, MinecraftServer.java:1441): fora dele, a criatura nasceria longe
		// do teste, e solta
		ajudante.assertTrue(level == servidor.overworld(), "o teste não roda no overworld, onde o console invoca: " + level.dimension().location());
		ResourceLocation id = DevilsDenCriaturas.id("criatura");
		ajudante.assertTrue(id.equals(BuiltInRegistries.ENTITY_TYPE.getKey(CriaturaDoVirus.TIPO)),
				"o id do tipo no registro: " + BuiltInRegistries.ENTITY_TYPE.getKey(CriaturaDoVirus.TIPO) + " (esperado " + id + ")");
		BlockPos p = ajudante.absolutePos(new BlockPos(3, 1, 3));
		double x = p.getX() + 0.5;
		double y = p.getY();
		double z = p.getZ() + 0.5;
		// o sinal das soltas ANTES de pôr a nova, como no criatura(...) (só o log, nada falha)
		infoDo(ajudante);
		avisarAsSoltas(level);
		Set<UUID> antes = new HashSet<>();
		for (Entity e : level.getAllEntities()) {
			if (e instanceof CriaturaDoVirus) {
				antes.add(e.getUUID());
			}
		}
		// as coordenadas com o ponto decimal: o summon não soma o 0,5 do centro (o centerCorrect só vale para o número inteiro)
		String comando = String.format(Locale.ROOT, "summon %s %.1f %.1f %.1f", id, x, y, z);
		int resultado = servidor.getCommands().performPrefixedCommand(servidor.createCommandSourceStack().withSuppressedOutput(), comando);
		List<CriaturaDoVirus> nascidas = new ArrayList<>();
		for (Entity e : level.getAllEntities()) {
			if (e instanceof CriaturaDoVirus c && !antes.contains(c.getUUID())) {
				// a rede liga cada nova ao teste ANTES das asserções: se uma falhar, nada fica solto
				nascidas.add(soDoTeste(ajudante, c));
			}
		}
		try {
			ajudante.assertTrue(resultado == 1, "o summon pelo console devolveu " + resultado + " (\"" + comando + "\")");
			ajudante.assertTrue(nascidas.size() == 1, "nasceram " + nascidas.size() + " criaturas com o summon (o esperado: uma só)");
			CriaturaDoVirus c = nascidas.get(0);
			ajudante.assertTrue(c.getType() == CriaturaDoVirus.TIPO, "o tipo: " + c.getType());
			ajudante.assertTrue(c.isAlive() && !c.isRemoved(), "a criatura do summon não está viva");
			ajudante.assertTrue(c.distanceToSqr(x, y, z) < 0.01, String.format(Locale.ROOT, "nasceu em (%.2f, %.2f, %.2f), não em (%.1f, %.1f, %.1f)",
					c.getX(), c.getY(), c.getZ(), x, y, z));
		} finally {
			tirar(ajudante, nascidas.toArray(new Entity[0]));
		}
		ajudante.succeed();
	}
}
