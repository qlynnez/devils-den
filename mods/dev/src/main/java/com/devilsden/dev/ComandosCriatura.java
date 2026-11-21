package com.devilsden.dev;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import com.devilsden.atmosfera.TagsAtmosfera;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.noite.DiretorDaNoite;
import com.devilsden.criaturas.noite.JanelaDaNoite;
import com.devilsden.ruinas.BlocosRuinas;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Os subcomandos de {@code /dd criatura} do tronco da criatura (a V0, 20/11/2026; a família dev-v0):
 * <pre>
 * /dd criatura invocar SEMENTE ESTADO DIST   uma criatura a DIST blocos na frente de quem chama, com a semente e a fase (ESPREITA, CACA,
 *                                            PROCURA, ATORDOADA, LEVANTANDO, EMERGINDO, ENTERRANDO); na CACA, o alvo é quem chama
 * /dd criatura vitrine N [SEMENTE]           N criaturas SEM IA numa fileira no tablado de concreto (o molde do VitrineDa4R), a 6 ao sul de
 *                                            quem chama, olhando para o norte, uma a cada 4 blocos em x; as sementes SEMENTE, SEMENTE+1...
 * /dd criatura contar RAIO                   as criaturas vivas no raio, por fase e por semente, e os outros mobs (o "nenhum mob do jogo")
 * /dd criatura desligar | ligar              a regra criaturasDaNoite (desligada, o diretor recolhe as ativas no tique seguinte)
 * </pre>
 * A raiz sozinha ({@code /dd criatura}) é do RaizesDaAlpha. Cada comando escreve a linha {@code [dd] criatura ...} no log (as provas do
 * roteiro {@code alpha-v0}).
 */
final class ComandosCriatura {
	/** O espaço entre as criaturas da vitrine (o corpo rastejando tem ~2,5 m). */
	static final int ENTRE = 4;

	private ComandosCriatura() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("criatura")
				.then(Commands.literal("invocar")
						.then(Commands.argument("semente", LongArgumentType.longArg())
								.then(Commands.argument("estado", StringArgumentType.word())
										.suggests((ctx, b) -> SharedSuggestionProvider.suggest(nomesDasFases(), b))
										.then(Commands.argument("dist", DoubleArgumentType.doubleArg(0.0, 96.0))
												.executes(ComandosCriatura::invocar)))))
				.then(Commands.literal("vitrine")
						.then(Commands.argument("n", IntegerArgumentType.integer(1, 32))
								.executes(ctx -> vitrine(ctx, false))
								.then(Commands.argument("semente", LongArgumentType.longArg())
										.executes(ctx -> vitrine(ctx, true)))))
				.then(Commands.literal("contar")
						.then(Commands.argument("raio", IntegerArgumentType.integer(1, 100_000))
								.executes(ComandosCriatura::contar)))
				.then(Commands.literal("desligar").executes(ctx -> ligar(ctx, false)))
				.then(Commands.literal("ligar").executes(ctx -> ligar(ctx, true)))
				// a prova do "nenhum mob do jogo" no canal do raio (a revisão da Alpha, 21/11/2026): ir aonde chove e a trovoada acelerada
				.then(Commands.literal("chuva").executes(ComandosCriatura::chuva))
				.then(Commands.literal("trovoada")
						.then(Commands.argument("vezes", IntegerArgumentType.integer(1, 1_000_000))
								.executes(ComandosCriatura::trovoada)))));
	}

	static List<String> nomesDasFases() {
		List<String> l = new ArrayList<>();
		for (Fase f : Fase.values()) {
			l.add(f.name());
		}
		return l;
	}

	static int invocar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		ServerLevel level = fonte.getLevel();
		long semente = LongArgumentType.getLong(ctx, "semente");
		Fase fase = Fase.porNome(StringArgumentType.getString(ctx, "estado"));
		if (fase == null) {
			fonte.sendFailure(Component.literal("[dd] criatura invocar: o estado é um de " + nomesDasFases()));
			return 0;
		}
		double dist = DoubleArgumentType.getDouble(ctx, "dist");
		Vec3 de = fonte.getPosition();
		float yaw = fonte.getRotation().y;
		double x = de.x - Mth.sin(yaw * Mth.DEG_TO_RAD) * dist;
		double z = de.z + Mth.cos(yaw * Mth.DEG_TO_RAD) * dist;
		double y = chao(level, Mth.floor(x), Mth.floor(de.y), Mth.floor(z));
		CriaturaDoVirus c = CriaturaDoVirus.TIPO.create(level);
		if (c == null) {
			return 0;
		}
		float olhar = yaw + 180.0F;
		c.moveTo(x, y, z, olhar, 0.0F);
		c.setYHeadRot(olhar);
		c.setYBodyRot(olhar);
		c.setSemente(semente);
		if (fase == Fase.CACA && fonte.getEntity() instanceof LivingEntity alvo) {
			c.setTarget(alvo);
		}
		c.definirFase(fase);
		level.addFreshEntity(c);
		Genoma g = c.genoma();
		String texto = String.format(Locale.ROOT, "[dd] criatura invocar: semente %d, %s, a %.1f blocos em (%.1f, %.1f, %.1f); forma %s, escala %.3f, "
				+ "velocidade %.3f, assinatura %d", semente, c.fase(), dist, x, y, z, g.letraDaForma(), g.escala(), g.velocidade(),
				Genomas.assinatura(semente));
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O pé da criatura na coluna: a altura de quem chama se ali cabe; senão o chão de cima. */
	static double chao(ServerLevel level, int x, int y, int z) {
		BlockPos p = new BlockPos(x, y, z);
		if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()
				&& level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) {
			return y;
		}
		return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
	}

	static int vitrine(CommandContext<CommandSourceStack> ctx, boolean comSemente) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int n = IntegerArgumentType.getInteger(ctx, "n");
		long base = comSemente ? LongArgumentType.getLong(ctx, "semente") : level.random.nextLong();
		int x0 = jogador.getBlockX();
		int y0 = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 6;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		// o tablado: o chão de concreto e o ar até 6 de alto, de 3 antes da 1ª a 3 depois da última
		for (int x = x0 - 3; x <= x0 + ENTRE * (n - 1) + 3; x++) {
			for (int z = z0 - 3; z <= z0 + 3; z++) {
				level.setBlock(pos.set(x, y0 - 1, z), BlocosRuinas.CONCRETO.defaultBlockState(), 2);
				for (int y = y0; y <= y0 + 6; y++) {
					level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}
		TreeSet<Long> assinaturas = new TreeSet<>();
		StringBuilder formas = new StringBuilder();
		for (int i = 0; i < n; i++) {
			CriaturaDoVirus c = CriaturaDoVirus.TIPO.create(level);
			if (c == null) {
				continue;
			}
			// olhando para o norte (o yaw 180), para quem chamou
			c.moveTo(x0 + ENTRE * i + 0.5, y0, z0 + 0.5, 180.0F, 0.0F);
			c.setYHeadRot(180.0F);
			c.setYBodyRot(180.0F);
			c.setNoAi(true);
			c.setSemente(base + i);
			level.addFreshEntity(c);
			assinaturas.add(Genomas.assinatura(base + i));
			formas.append(c.genoma().letraDaForma());
		}
		String texto = String.format(Locale.ROOT, "[dd] criatura vitrine: %d criaturas em (%d, %d, %d), as sementes %d a %d; as formas %s; %d "
				+ "assinaturas distintas", n, x0, y0, z0, base, base + n - 1, formas, assinaturas.size());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return n;
	}

	static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		ServerLevel level = fonte.getLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		Vec3 centro = fonte.getPosition();
		double r2 = (double) raio * raio;
		Map<Fase, Integer> porFase = new EnumMap<>(Fase.class);
		TreeSet<Long> sementes = new TreeSet<>();
		Map<String, Integer> outros = new TreeMap<>();
		int vivas = 0;
		int doDiretor = 0;
		double maisPerto = Double.MAX_VALUE;
		for (Entity e : level.getAllEntities()) {
			if (e.isRemoved() || e.distanceToSqr(centro) > r2) {
				continue;
			}
			if (e instanceof CriaturaDoVirus c) {
				vivas++;
				porFase.merge(c.fase(), 1, Integer::sum);
				sementes.add(c.getSemente());
				if (DiretorDaNoite.doDiretor(c)) {
					doDiretor++;
				}
				maisPerto = Math.min(maisPerto, Math.sqrt(c.distanceToSqr(centro)));
			} else if (e instanceof Mob) {
				outros.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), 1, Integer::sum);
			}
		}
		int outrosMobs = outros.values().stream().mapToInt(Integer::intValue).sum();
		String perto = vivas > 0 ? String.format(Locale.ROOT, "; a mais perto a %.1f blocos", maisPerto) : "";
		String texto = String.format(Locale.ROOT, "[dd] criatura contar %d: vivas=%d (do diretor %d); por estado %s; sementes %s; outros mobs=%d %s; "
				+ "relógio %d (%s); regra criaturasDaNoite=%b%s", raio, vivas, doDiretor, porFase, sementes, outrosMobs, outros,
				JanelaDaNoite.relogio(level.getDayTime()), JanelaDaNoite.momento(level.getDayTime()),
				level.getGameRules().getBoolean(DiretorDaNoite.REGRA), perto);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return vivas;
	}

	/** Os biomas onde chove no mundo Devils Den (a tag chuva_acida da Atmosfera: a Floresta Morta e o Leito Seco). */
	static boolean chove(Holder<Biome> bioma) {
		return bioma.is(TagsAtmosfera.CHUVA_ACIDA);
	}

	/**
	 * {@code /dd criatura chuva}: leva quem chama ao chão a céu aberto do bioma com chuva mais perto (a Floresta Morta ou o Leito Seco), onde
	 * o raio natural cai (o {@code isRainingAt} do {@code ServerLevel.tickChunk} pede a chuva no ponto).
	 */
	static int chuva(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		Pair<BlockPos, Holder<Biome>> achado = level.findClosestBiome3d(ComandosCriatura::chove, jogador.blockPosition(), 6400, 32, 64);
		if (achado == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] criatura chuva: nenhum bioma com chuva a 6.400 blocos"));
			return 0;
		}
		BlockPos p = achado.getFirst();
		// o chão a céu aberto (o chunk é carregado agora, no fio principal: é um comando de teste)
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ());
		jogador.teleportTo(level, p.getX() + 0.5, y, p.getZ() + 0.5, jogador.getYRot(), 0.0F);
		String texto = String.format(Locale.ROOT, "[dd] criatura chuva: %s em (%d, %d, %d)",
				achado.getSecond().unwrapKey().map(k -> k.location().toString()).orElse("?"), p.getX(), y, p.getZ());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * {@code /dd criatura trovoada VEZES}: a TROVOADA ACELERADA, a prova de que o raio natural não põe mob do jogo no mundo Devils Den (a
	 * revisão da Alpha, 21/11/2026). Com a chuva e a trovoada ligadas, roda o {@code ServerLevel.tickChunk} de cada chunk que tica a até 6
	 * chunks de quem chama, VEZES vezes, sem os tiques aleatórios dos blocos (o {@code randomTickSpeed} 0): o raio sai 1 vez em 100.000 por
	 * chunk ({@code ServerLevel.java:444}) e, no jogo, a armadilha do cavalo-esqueleto em 1,5% a 4% deles ({@code :448-458}). Conta os raios e
	 * os cavalos-esqueleto novos. Sem o {@code SemArmadilhaDoRaioMixin} da Terra, os cavalos aparecem; com ele, 0. A chuva e a trovoada
	 * sobem aos poucos no jogo: o {@code /weather thunder} vem uns 300 tiques antes.
	 */
	static int trovoada(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		ServerLevel level = fonte.getLevel();
		int vezes = IntegerArgumentType.getInteger(ctx, "vezes");
		ChunkPos centro = new ChunkPos(BlockPos.containing(fonte.getPosition()));
		List<LevelChunk> chunks = new ArrayList<>();
		int comChuva = 0;
		for (int dx = -6; dx <= 6; dx++) {
			for (int dz = -6; dz <= 6; dz++) {
				ChunkPos c = new ChunkPos(centro.x + dx, centro.z + dz);
				LevelChunk chunk = level.getChunkSource().getChunkNow(c.x, c.z);
				if (chunk != null && level.isPositionEntityTicking(c.getMiddleBlockPosition(64))) {
					chunks.add(chunk);
					if (chove(level.getBiome(c.getMiddleBlockPosition(64)))) {
						comChuva++;
					}
				}
			}
		}
		int raiosAntes = contar(level, EntityType.LIGHTNING_BOLT);
		int cavalosAntes = contar(level, EntityType.SKELETON_HORSE);
		long inicio = System.nanoTime();
		for (int v = 0; v < vezes; v++) {
			for (LevelChunk chunk : chunks) {
				level.tickChunk(chunk, 0);
			}
		}
		long ms = (System.nanoTime() - inicio) / 1_000_000L;
		int raios = contar(level, EntityType.LIGHTNING_BOLT) - raiosAntes;
		int cavalos = contar(level, EntityType.SKELETON_HORSE) - cavalosAntes;
		String texto = String.format(Locale.ROOT, "[dd] criatura trovoada %d: %d chunks (%d com chuva), chovendo=%b, trovoada=%b, %d raios, "
				+ "%d cavalos-esqueleto novos (armadilhas), doMobSpawning=%b, dificuldade %s, em %d ms: %s", vezes, chunks.size(), comChuva,
				level.isRaining(), level.isThundering(), raios, cavalos, level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING),
				level.getDifficulty().getKey(), ms, cavalos == 0 ? "nenhum mob do jogo" : "MOB DO JOGO NO MUNDO");
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return cavalos;
	}

	static int contar(ServerLevel level, EntityType<?> tipo) {
		int n = 0;
		for (Entity e : level.getAllEntities()) {
			if (e.getType() == tipo && !e.isRemoved()) {
				n++;
			}
		}
		return n;
	}

	static int ligar(CommandContext<CommandSourceStack> ctx, boolean ligada) {
		ServerLevel level = ctx.getSource().getLevel();
		level.getGameRules().getRule(DiretorDaNoite.REGRA).set(ligada, level.getServer());
		String texto = "[dd] criatura " + (ligada ? "ligar" : "desligar") + ": a regra criaturasDaNoite = " + ligada
				+ (ligada ? "" : " (o diretor recolhe as ativas no próximo tique)");
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
