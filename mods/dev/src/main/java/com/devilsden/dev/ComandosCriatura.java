package com.devilsden.dev;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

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

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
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
				.then(Commands.literal("ligar").executes(ctx -> ligar(ctx, true)))));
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
