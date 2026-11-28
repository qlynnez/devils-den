package com.devilsden.criaturas.goals.abrigo;

import java.util.List;
import java.util.Locale;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.noite.LugarDeNascer;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

/**
 * O {@code /dd criatura abrigo} (a V4, pacote 2): as provas do abrigo no jogo rodando, só com o mod de teste carregado (o devilsden_dev, que
 * nunca vai ao pack: o {@code MetasDoAbrigo.iniciar()} só registra com ele). Nenhum executes nas raízes {@code dd} e {@code criatura} (as do
 * integrador, o {@code RaizesDaAlpha}).
 * <ul>
 * <li>{@code comodo NOITE [BLOCO]}: um cômodo POSTO em volta do jogador (o vão de 3 × 3 × 3, as paredes e o teto do bloco, pedregulho sem
 * dizer, todos com a marca do posto) e uma criatura a 8 blocos, caçando-o, com a noite N;</li>
 * <li>{@code postos [X Z]}: as posições postas no chunk do jogador e nos 9 em volta (a marca que volta com o chunk); com X Z, o chunk de lá,
 * se está carregado (longe dele, a prova de que saiu da memória);</li>
 * <li>{@code fogueira SEGUNDOS}: a lenha das fogueiras a ≤ 8 blocos;</li>
 * <li>{@code tocha}, {@code tocha SEGUNDOS} e {@code tocha relogio SEGUNDOS} (a J4, 26/11/2026): as luzes com relógio a ≤ 8 blocos (o resto,
 * a janela do aviso, a idade); o resto delas; e o relógio a toda luz que queima a ≤ 8 blocos, com ou sem ele (a tocha do comando, a prova no
 * jogo);</li>
 * <li>{@code encenacoes} e {@code encenacoes zerar} (a J4): as encenações perto do fogo desde que o mundo abriu (o servidor subiu) ou desde o
 * último zerar; a fração de verdade sai do GameTest {@code aFracaoDasEncenacoesPertoDoFogo};</li>
 * <li>{@code noite N [PESADA]}: a noite das criaturas a ≤ 64 blocos (a ponte provisória; no merge, o {@code setNoite} da entidade);</li>
 * <li>{@code estado}: as contas do abrigo da criatura mais perto.</li>
 * </ul>
 */
final class ComandosDoAbrigo {
	private ComandosDoAbrigo() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext contexto) {
		dispatcher.register(Commands.literal("dd").requires(fonte -> fonte.hasPermission(2))
				.then(Commands.literal("criatura").then(Commands.literal("abrigo")
						.then(Commands.literal("comodo").then(Commands.argument("noite", IntegerArgumentType.integer(1, 999))
								.executes(ctx -> comodo(ctx, Blocks.COBBLESTONE.defaultBlockState()))
								.then(Commands.argument("bloco", BlockStateArgument.block(contexto))
										.executes(ctx -> comodo(ctx, BlockStateArgument.getBlock(ctx, "bloco").getState())))))
						.then(Commands.literal("postos").executes(ComandosDoAbrigo::postos)
								.then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer())
										.executes(ComandosDoAbrigo::postosEm))))
						.then(Commands.literal("fogueira").then(Commands.argument("segundos", IntegerArgumentType.integer(0, 3600))
								.executes(ComandosDoAbrigo::fogueira)))
						.then(Commands.literal("tocha").executes(ComandosDoAbrigo::tocha)
								.then(Commands.argument("segundos", IntegerArgumentType.integer(1, 3600)).executes(ComandosDoAbrigo::tochaResto))
								.then(Commands.literal("relogio").then(Commands.argument("segundos", IntegerArgumentType.integer(1, 3600))
										.executes(ComandosDoAbrigo::tochaRelogio))))
						.then(Commands.literal("encenacoes").executes(ComandosDoAbrigo::encenacoes)
								.then(Commands.literal("zerar").executes(ComandosDoAbrigo::encenacoesZerar)))
						.then(Commands.literal("noite").then(Commands.argument("n", IntegerArgumentType.integer(1, 999))
								.executes(ctx -> noite(ctx, false))
								.then(Commands.argument("pesada", BoolArgumentType.bool())
										.executes(ctx -> noite(ctx, BoolArgumentType.getBool(ctx, "pesada"))))))
						.then(Commands.literal("estado").executes(ComandosDoAbrigo::estado)))));
	}

	/** {@code tocha}: as luzes com relógio a ≤ 8 blocos. */
	private static int tocha(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		List<BlockPos> perto = LuzesQueApagam.comRelogioPerto(level, jogador.blockPosition(), 8);
		if (perto.isEmpty()) {
			dizer(ctx, "[abrigo] tocha: nenhuma luz com relógio a ≤ 8 blocos");
			return 0;
		}
		for (BlockPos p : perto) {
			RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, p);
			if (r == null) {
				continue;
			}
			dizer(ctx, String.format(Locale.ROOT, "[abrigo] tocha em %d %d %d (%s): resta %.0f s, a janela do aviso %.0f s, posta há %.0f s",
					p.getX(), p.getY(), p.getZ(), BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()), r.resto() / 20.0,
					r.baixa() / 20.0, (level.getGameTime() - r.postaEm()) / 20.0));
		}
		return perto.size();
	}

	/** {@code tocha SEGUNDOS}: o resto das luzes com relógio a ≤ 8 blocos. */
	private static int tochaResto(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		int segundos = IntegerArgumentType.getInteger(ctx, "segundos");
		int n = 0;
		for (BlockPos p : LuzesQueApagam.comRelogioPerto(level, jogador.blockPosition(), 8)) {
			if (LuzesQueApagam.definirResto(level, p, segundos * 20)) {
				n++;
			}
		}
		dizer(ctx, String.format(Locale.ROOT, "[abrigo] tocha: %d luz(es) com %d s de resto", n, segundos));
		return n;
	}

	/** {@code tocha relogio SEGUNDOS}: o relógio a toda luz que queima a ≤ 8 blocos, com ou sem ele. */
	private static int tochaRelogio(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		int segundos = IntegerArgumentType.getInteger(ctx, "segundos");
		BlockPos c = jogador.blockPosition();
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(c.offset(-8, -8, -8), c.offset(8, 8, 8))) {
			BlockState s = level.getBlockState(p);
			if (LuzesQueApagam.tipo(s.getBlock()) != null && LuzesQueApagam.darRelogio(level, p, s, segundos * 20)) {
				n++;
			}
		}
		dizer(ctx, String.format(Locale.ROOT, "[abrigo] tocha relogio: %d luz(es) com o relógio de %d s", n, segundos));
		return n;
	}

	/** {@code encenacoes}: a medida do fogo (a Q50 b): se a fração passar de ~1 em 3, o +2 vira +1. */
	private static int encenacoes(CommandContext<CommandSourceStack> ctx) {
		int n = LugarDeNascer.encenacoes();
		int f = LugarDeNascer.encenacoesNoFogo();
		dizer(ctx, String.format(Locale.ROOT, "[medida] as encenações desde que o mundo abriu (ou o último zerar): %d; perto do fogo: %d (%.1f%%; o "
				+ "teto é ~33%%)", n, f, n == 0 ? 0.0 : 100.0 * f / n));
		return n;
	}

	/** {@code encenacoes zerar}: zera a conta (uma medida nova no mesmo mundo). */
	private static int encenacoesZerar(CommandContext<CommandSourceStack> ctx) {
		LugarDeNascer.zerarMedida();
		dizer(ctx, "[medida] as encenações: a conta zerada");
		return 1;
	}

	private static void dizer(CommandContext<CommandSourceStack> ctx, String texto) {
		DevilsDenCriaturas.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
	}

	private static int comodo(CommandContext<CommandSourceStack> ctx, BlockState parede) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		int noite = IntegerArgumentType.getInteger(ctx, "noite");
		BlockPos pe = jogador.blockPosition();
		int postos = 0;
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				for (int dy = 0; dy <= 3; dy++) {
					BlockPos p = pe.offset(dx, dy, dz);
					boolean borda = Math.abs(dx) == 2 || Math.abs(dz) == 2 || dy == 3;
					if (borda) {
						level.setBlock(p, parede, 3);
						MarcaDoPosto.marcar(level, p, parede.getBlock());
						postos++;
					} else {
						level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
					}
				}
			}
		}
		jogador.teleportTo(pe.getX() + 0.5, pe.getY(), pe.getZ() + 0.5);
		BlockPos onde = PlanoDaBrecha.chao(level, pe.offset(8, 2, 0));
		CriaturaDoVirus c = CriaturaDoVirus.TIPO.create(level);
		if (c == null) {
			return 0;
		}
		long semente = level.getRandom().nextLong();
		c.moveTo(onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, 90.0F, 0.0F);
		c.setSemente(semente);
		level.addFreshEntity(c);
		PonteDaEntidade.definirNoite(c, noite);
		c.setTarget(jogador);
		c.ordenar(Ordem.CACAR);
		dizer(ctx, String.format(Locale.ROOT, "[dd] abrigo: o cômodo de %d blocos postos (%s) em %d %d %d; a criatura a 8 blocos, a semente %x, a noite %d",
				postos, parede.getBlock().getName().getString(), pe.getX(), pe.getY(), pe.getZ(), semente, noite));
		return postos;
	}

	private static int postos(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos aqui = BlockPos.containing(ctx.getSource().getPosition());
		int noChunk = MarcaDoPosto.quantos(MarcaDoPosto.chunk(level, aqui));
		int nove = 0;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				LevelChunk ch = MarcaDoPosto.chunk(level, aqui.offset(dx * 16, 0, dz * 16));
				nove += MarcaDoPosto.quantos(ch);
			}
		}
		dizer(ctx, String.format(Locale.ROOT, "[dd] abrigo: postos no chunk %d %d: %d; nos 9 chunks em volta: %d", aqui.getX() >> 4, aqui.getZ() >> 4,
				noChunk, nove));
		return nove;
	}

	/** As posições postas no chunk de (x, z), se ele está carregado (a prova de que o chunk saiu da memória, longe dele). */
	private static int postosEm(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		int x = IntegerArgumentType.getInteger(ctx, "x");
		int z = IntegerArgumentType.getInteger(ctx, "z");
		LevelChunk ch = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
		if (ch == null) {
			dizer(ctx, String.format(Locale.ROOT, "[dd] abrigo: o chunk %d %d não está carregado", x >> 4, z >> 4));
			return -1;
		}
		int n = MarcaDoPosto.quantos(ch);
		dizer(ctx, String.format(Locale.ROOT, "[dd] abrigo: o chunk %d %d está carregado, com %d postos", x >> 4, z >> 4, n));
		return n;
	}

	private static int fogueira(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		int tiques = IntegerArgumentType.getInteger(ctx, "segundos") * 20;
		BlockPos aqui = BlockPos.containing(ctx.getSource().getPosition());
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(aqui.offset(-8, -4, -8), aqui.offset(8, 4, 8))) {
			if (level.getBlockState(p).getBlock() instanceof CampfireBlock && Fogueiras.definirLenha(level, p, tiques)) {
				n++;
			}
		}
		dizer(ctx, String.format(Locale.ROOT, "[dd] abrigo: a lenha de %d fogueira(s) em %d s", n, tiques / 20));
		return n;
	}

	private static List<CriaturaDoVirus> perto(CommandContext<CommandSourceStack> ctx, double raio) {
		return ctx.getSource().getLevel().getEntitiesOfClass(CriaturaDoVirus.class, new AABB(BlockPos.containing(ctx.getSource().getPosition())).inflate(raio));
	}

	private static int noite(CommandContext<CommandSourceStack> ctx, boolean pesada) {
		int n = IntegerArgumentType.getInteger(ctx, "n");
		List<CriaturaDoVirus> todas = perto(ctx, 64.0);
		for (CriaturaDoVirus c : todas) {
			PonteDaEntidade.definirNoite(c, n);
			PonteDaEntidade.definirPesada(c, pesada);
		}
		dizer(ctx, String.format(Locale.ROOT, "[dd] abrigo: a noite %d%s em %d criatura(s)", n, pesada ? " (pesada)" : "", todas.size()));
		return todas.size();
	}

	private static int estado(CommandContext<CommandSourceStack> ctx) {
		List<CriaturaDoVirus> todas = perto(ctx, 96.0);
		CriaturaDoVirus c = todas.stream().min((a, b) -> Double.compare(a.distanceToSqr(ctx.getSource().getPosition()),
				b.distanceToSqr(ctx.getSource().getPosition()))).orElse(null);
		if (c == null) {
			dizer(ctx, "[dd] abrigo: nenhuma criatura a 96 blocos");
			return 0;
		}
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		dizer(ctx, String.format(Locale.ROOT,
				"[dd] abrigo: a criatura %x (a noite %d%s, a fase %s): %d roídos %s, %d vidros, %d portas, %d batidas, %d trocas, %d cavadas, %d saídas, %d flechas, %d fugas do calor, %d tiques presa",
				c.getSemente(), PonteDaEntidade.noite(c), PonteDaEntidade.pesada(c) ? " pesada" : "", c.fase(), e.roidos, e.temposDeRoer, e.vidros,
				e.portas, e.batidas, e.trocas, e.cavadas, e.saidas, e.flechas, e.fugas, e.tiquesPresa));
		return e.roidos;
	}
}
