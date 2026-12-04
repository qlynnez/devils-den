package com.devilsden.dev.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.IntStream;

import com.devilsden.criaturas.novas.RegistroDasNovas;
import com.devilsden.criaturas.novas.comum.CriaturaNova;
import com.devilsden.ruinas.estatuas.EstatuasNoChunk;
import com.devilsden.ruinas.estatuas.PontoDeEstatua;
import com.devilsden.ruinas.nether.DespawnDaNoite;
import com.devilsden.ruinas.nether.DiretorDoNether;
import com.devilsden.ruinas.nether.LugarDoNether;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Mob;
import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.RegrasDoNether;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * OS GAMETESTS DA BASE DAS CRIATURAS NOVAS (04/12/2026; a especificação 08, seção 9.2, com as correções B8, E1 e o risco 11.1). Cada teste
 * num lote só dele.
 * <ol>
 * <li>os 3 tipos estão no registro (pelo {@code getOptional}), são os do {@code RegistroDasNovas}, o diretor do Nether lê o dragão pelo id e
 * cada um cria uma {@link CriaturaNova};</li>
 * <li>a gárgula e o anjo postos pelo {@code EstatuasNoChunk.criar} são persistentes, têm a marca e o UUID pedido, e de pedra não saem do
 * lugar;</li>
 * <li>no Pacífico, a estátua fica (o {@code checkDespawn} do jogo apaga até a persistente quando o {@code shouldDespawnInPeaceful} é
 * verdadeiro); o dragão sai, como o ghast;</li>
 * <li>o dragão marcado pelo diretor não entra na fuga: em 13.000, o {@code NoiteDoNether.infoSeHouver} dele é nulo e o estado é {@code DIA}
 * (a B8), e o ghast do mesmo teste entra (a prova de que a fuga rodou);</li>
 * <li>o passo das estátuas não muda bloco nenhum (a E1, no mundo de verdade: o {@code ServerLevel} é um {@code WorldGenLevel});</li>
 * <li>as 3 nascem e salvam fora da thread do servidor (o risco 11.1: a estátua nasce na thread da geração).</li>
 * </ol>
 */
public class GameTestsNovasBase implements FabricGameTest {
	/** O piso de pedra 5 x 5 em y 1 (relativo): as estátuas ficam em y 2. */
	static void piso(GameTestHelper ajudante) {
		for (int x = 1; x <= 5; x++) {
			for (int z = 1; z <= 5; z++) {
				ajudante.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
			}
		}
	}

	static Entity estatua(GameTestHelper ajudante, EstatuasNoChunk.Tipo tipo, BlockPos relativo, UUID u) {
		BlockPos p = ajudante.absolutePos(relativo);
		Entity e = EstatuasNoChunk.criar(ajudante.getLevel(), tipo, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 90.0F, u);
		ajudante.assertTrue(e != null, "a estátua " + tipo + " não nasceu");
		ajudante.getLevel().addFreshEntity(e);
		return e;
	}

	/** 1: os 3 tipos registrados. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "novas_tipos")
	public void osTresTiposRegistrados(GameTestHelper ajudante) {
		List<EntityType<?>> tipos = RegistroDasNovas.tipos();
		for (int i = 0; i < 3; i++) {
			EntityType<?> t = BuiltInRegistries.ENTITY_TYPE.getOptional(new net.minecraft.resources.ResourceLocation("devilsden_criaturas",
					RegistroDasNovas.IDS.get(i))).orElse(null);
			ajudante.assertTrue(t == tipos.get(i), "o tipo " + RegistroDasNovas.IDS.get(i) + " fora do registro");
			Entity e = t.create(ajudante.getLevel());
			ajudante.assertTrue(e instanceof CriaturaNova, "não é CriaturaNova: " + e);
		}
		ajudante.assertTrue(LugarDoNether.tipo(Mob.DRAGAO) == RegistroDasNovas.DRAGAO, "o diretor não acha o dragão pelo id");
		ajudante.assertTrue(DiretorDoNether.mobDe(RegistroDasNovas.DRAGAO) == Mob.DRAGAO, "o mobDe do dragão");
		ajudante.assertTrue(DiretorDoNether.mobDe(RegistroDasNovas.GARGULA) == null, "a gárgula não é do diretor");
		ajudante.succeed();
	}

	/** 2: as estátuas da geração são persistentes e de pedra. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "novas_persistentes", timeoutTicks = 100)
	public void asEstatuasSaoPersistentes(GameTestHelper ajudante) {
		piso(ajudante);
		UUID ug = new UUID(0x1234L, 0x8000000000005678L);
		Entity g = estatua(ajudante, EstatuasNoChunk.Tipo.GARGULA, new BlockPos(2, 2, 2), ug);
		Entity a = estatua(ajudante, EstatuasNoChunk.Tipo.ANJO, new BlockPos(4, 2, 4), new UUID(0x4321L, 0x8000000000008765L));
		double gy = g.getY();
		double ax = a.getX();
		ajudante.runAfterDelay(60, () -> {
			for (Entity e : new Entity[] {g, a}) {
				ajudante.assertTrue(!e.isRemoved(), "a estátua saiu do mundo: " + e);
				ajudante.assertTrue(((net.minecraft.world.entity.Mob) e).isPersistenceRequired(), "não é persistente: " + e);
				ajudante.assertTrue(e.getTags().contains(EstatuasNoChunk.MARCA), "sem a marca: " + e);
			}
			ajudante.assertTrue(g.getUUID().equals(ug), "o UUID pedido");
			ajudante.assertTrue(Math.abs(g.getY() - gy) < 0.01 && Math.abs(a.getX() - ax) < 0.01, "a estátua se mexeu");
			g.discard();
			a.discard();
			ajudante.succeed();
		});
	}

	/** 3: no Pacífico, a estátua fica; o dragão sai. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "novas_pacifico", timeoutTicks = 40)
	public void noPacificoAEstatuaFica(GameTestHelper ajudante) {
		piso(ajudante);
		Entity g = estatua(ajudante, EstatuasNoChunk.Tipo.GARGULA, new BlockPos(2, 2, 2), new UUID(11L, 0x8000000000000011L));
		Entity a = estatua(ajudante, EstatuasNoChunk.Tipo.ANJO, new BlockPos(4, 2, 4), new UUID(12L, 0x8000000000000012L));
		net.minecraft.world.entity.Mob d = RegistroDasNovas.DRAGAO.create(ajudante.getLevel());
		BlockPos p = ajudante.absolutePos(new BlockPos(3, 5, 3));
		d.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
		ajudante.getLevel().addFreshEntity(d);
		MinecraftServer servidor = ajudante.getLevel().getServer();
		Difficulty antes = ajudante.getLevel().getDifficulty();
		servidor.setDifficulty(Difficulty.PEACEFUL, true);
		try {
			((net.minecraft.world.entity.Mob) g).checkDespawn();
			((net.minecraft.world.entity.Mob) a).checkDespawn();
			d.checkDespawn();
		} finally {
			servidor.setDifficulty(antes, true);
		}
		ajudante.assertTrue(!g.isRemoved() && !a.isRemoved(), "o Pacífico apagou a estátua");
		ajudante.assertTrue(d.isRemoved(), "o dragão ficou no Pacífico");
		g.discard();
		a.discard();
		ajudante.succeed();
	}

	@BeforeBatch(batch = "novas_fuga")
	public void antesFuga(ServerLevel l) {
		RegrasDoNether.forcarNosTestes = true;
		NoiteDoNether.relogioDosTestes = 13_000L;
		DespawnDaNoite.ligado = false;
	}

	@AfterBatch(batch = "novas_fuga")
	public void depoisFuga(ServerLevel l) {
		RegrasDoNether.forcarNosTestes = false;
		NoiteDoNether.relogioDosTestes = null;
		DespawnDaNoite.ligado = true;
	}

	/** 4: o dragão do diretor fica fora da fuga (a B8); o ghast do mesmo teste entra. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "novas_fuga", timeoutTicks = 100)
	public void oDragaoFicaForaDaFuga(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		net.minecraft.world.entity.Mob d = DiretorDoNether.criar(level, Mob.DRAGAO, ajudante.absolutePos(new BlockPos(2, 4, 2)), 0.0, 0.0,
				MobSpawnType.COMMAND);
		net.minecraft.world.entity.Mob g = DiretorDoNether.criar(level, Mob.GHAST, ajudante.absolutePos(new BlockPos(4, 3, 4)), 0.0, 0.0,
				MobSpawnType.COMMAND);
		ajudante.assertTrue(d != null && g != null, "o diretor não criou");
		ajudante.assertTrue(RegrasDoNether.marcado(d), "o dragão sem a marca");
		GameTestsV0.aoFim(ajudante, 100, d, g);
		ajudante.runAfterDelay(40, () -> {
			ajudante.assertTrue(NoiteDoNether.infoSeHouver(d) == null, "o dragão entrou na fuga");
			ajudante.assertTrue(NoiteDoNether.estado(d) == NoiteDoNether.Estado.DIA, "o estado do dragão: " + NoiteDoNether.estado(d));
			ajudante.assertTrue(NoiteDoNether.infoSeHouver(g) != null, "o ghast não entrou na fuga (a fuga não rodou?)");
			d.discard();
			g.discard();
			ajudante.succeed();
		});
	}

	/** 5: o passo das estátuas não muda bloco nenhum (a E1). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "novas_blocos", timeoutTicks = 40)
	public void asEstatuasNaoMudamBloco(GameTestHelper ajudante) {
		piso(ajudante);
		ajudante.setBlock(new BlockPos(5, 2, 5), Blocks.TORCH);
		ServerLevel level = ajudante.getLevel();
		BlockPos o = ajudante.absolutePos(BlockPos.ZERO);
		List<BlockState> antes = new ArrayList<>();
		for (BlockPos q : BlockPos.betweenClosed(o, o.offset(7, 7, 7))) {
			antes.add(level.getBlockState(q));
		}
		BlockPos g = ajudante.absolutePos(new BlockPos(2, 0, 2));
		BlockPos a = ajudante.absolutePos(new BlockPos(4, 0, 4));
		BlockPos t = ajudante.absolutePos(new BlockPos(5, 0, 5));
		ConcurrentLinkedQueue<Entity> postas = new ConcurrentLinkedQueue<>();
		EstatuasNoChunk.Criador criador = (tipo, x, y, z, giro, u) -> {
			Entity e = EstatuasNoChunk.criar(level, tipo, x + 0.5, y, z + 0.5, giro, u);
			if (e != null && level.addFreshEntity(e)) {
				postas.add(e);
				return true;
			}
			return false;
		};
		EstatuasNoChunk.LeitorDoChunk leitor = EstatuasNoChunk.leitor(level);
		int n = 0;
		for (EstatuasNoChunk.Tipo tipo : EstatuasNoChunk.Tipo.values()) {
			for (BlockPos p : List.of(tipo == EstatuasNoChunk.Tipo.GARGULA ? g : a, t)) {
				// a faixa: do piso + 1 até + 6 (a tocha em (5, 2, 5) recusa: não é ar)
				n += EstatuasNoChunk.colocar(level.getSeed(), p.getX() & ~15, p.getZ() & ~15, tipo,
						List.of(new PontoDeEstatua(p.getX(), p.getZ(), o.getY() + 2, o.getY() + 6, 45.0F)), leitor, criador);
			}
		}
		int i = 0;
		for (BlockPos q : BlockPos.betweenClosed(o, o.offset(7, 7, 7))) {
			ajudante.assertTrue(Objects.equals(antes.get(i++), level.getBlockState(q)), "o bloco mudou em " + q.immutable());
		}
		ajudante.assertTrue(n == 2, "as estátuas postas: " + n + " (a gárgula e o anjo; a da tocha recusada)");
		for (Entity e : postas) {
			ajudante.assertTrue(Math.abs(e.getY() - (o.getY() + 2)) < 0.01, "os pés no piso: " + e.getY());
			e.discard();
		}
		ajudante.succeed();
	}

	/** 6: as 3 nascem e salvam fora da thread do servidor (o risco 11.1). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "novas_threads", timeoutTicks = 200)
	public void asNovasNascemForaDaThread(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		ConcurrentLinkedQueue<String> erros = new ConcurrentLinkedQueue<>();
		for (EntityType<?> tipo : RegistroDasNovas.tipos()) {
			IntStream.range(0, 200).parallel().forEach(i -> {
				try {
					Entity e = tipo.create(level);
					e.setUUID(new UUID(i, 0x8000000000000000L | i));
					e.moveTo(i, 100, i, i, 0.0F);
					CompoundTag tag = new CompoundTag();
					if (!e.save(tag) || !tag.contains("id")) {
						erros.add(tipo + ": não salvou");
					}
				} catch (RuntimeException ex) {
					erros.add(tipo + ": " + ex);
				}
			});
		}
		ajudante.assertTrue(erros.isEmpty(), "fora da thread: " + erros.size() + " erros, o 1º: " + erros.peek());
		ajudante.succeed();
	}
}
