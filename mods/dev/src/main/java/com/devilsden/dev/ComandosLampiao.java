package com.devilsden.dev;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.devilsden.criaturas.goals.abrigo.LuzesQueApagam;
import com.devilsden.criaturas.goals.abrigo.RelogiosDoChunk;
import com.devilsden.criaturas.lampiao.BlocoDoLampiao;
import com.devilsden.criaturas.lampiao.Lampiao;
import com.devilsden.criaturas.lampiao.TempoDoLampiao;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * OS COMANDOS DO LAMPIÃO (o Topo do Nether, etapa 3, 02/12/2026; a especificação, 7.2), debaixo de {@code /dd lampiao}; o mod dev nunca
 * entra no pack:
 * <pre>
 * /dd lampiao estado RAIO NOME     saida/NOME/lampiao.json: cada lampião a até RAIO blocos (o estado: aceso, baixa ou apagado; pendurado; a
 *                                  luz; o resto, a janela e a idade do relógio), os relógios do anexo no raio e as tochas no raio (a prova
 *                                  de que o reacender não pôs a tocha ao lado)
 * /dd lampiao luz NOME             saida/NOME/luz.json: a luz de bloco de 0 a 10 blocos de cada lampião a até 16 blocos, na horizontal (o leste)
 * /dd lampiao dar TEMPO_ACESO      o lampião aceso com o tempo já aceso na etiqueta, na mão principal (0: sem etiqueta, cheio)
 * /dd lampiao dar apagado          o lampião apagado na mão principal
 * /dd lampiao quebrar X Y Z        a quebra de sobrevivência do próprio jogador ({@code ServerPlayerGameMode.destroyBlock}), com o loot
 * /dd lampiao inventario NOME      saida/NOME/inventario.json: os lampiões do inventário (o tempo_aceso de cada pilha) e as tochas
 * /dd lampiao encher N             N lampiões acesos com o relógio cheio numa grade em volta (só para o desempenho)
 * </pre>
 */
final class ComandosLampiao {
	private ComandosLampiao() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("lampiao")
				.then(Commands.literal("estado").then(Commands.argument("raio", IntegerArgumentType.integer(1, 64))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosLampiao::estado))))
				.then(Commands.literal("luz").then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosLampiao::luz)))
				.then(Commands.literal("dar")
						.then(Commands.literal("apagado").executes(c -> dar(c, -1)))
						.then(Commands.argument("tempo", IntegerArgumentType.integer(0, Lampiao.DURACAO))
								.executes(c -> dar(c, IntegerArgumentType.getInteger(c, "tempo")))))
				.then(Commands.literal("quebrar").then(Commands.argument("x", IntegerArgumentType.integer())
						.then(Commands.argument("y", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer())
								.executes(ComandosLampiao::quebrar)))))
				.then(Commands.literal("inventario").then(Commands.argument("nome", StringArgumentType.word())
						.executes(ComandosLampiao::inventario)))
				.then(Commands.literal("encher").then(Commands.argument("n", IntegerArgumentType.integer(1, 1024))
						.executes(ComandosLampiao::encher)))));
	}

	static boolean lampiao(Block b) {
		return b == Lampiao.LAMPIAO || b == Lampiao.LAMPIAO_APAGADO;
	}

	static String nomeDoEstado(BlockState s) {
		if (s.is(Lampiao.LAMPIAO_APAGADO)) {
			return "apagado";
		}
		return s.getValue(BlocoDoLampiao.BAIXA) ? "baixa" : "aceso";
	}

	/** Os lampiões a até {@code raio} blocos (o cubo), do mais perto ao mais longe. */
	static List<BlockPos> perto(ServerLevel level, BlockPos c, int raio) {
		List<BlockPos> achados = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(c.offset(-raio, -raio, -raio), c.offset(raio, raio, raio))) {
			if (lampiao(level.getBlockState(p).getBlock())) {
				achados.add(p.immutable());
			}
		}
		achados.sort((a, b) -> Double.compare(a.distSqr(c), b.distSqr(c)));
		return achados;
	}

	static int estado(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = j.serverLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		BlockPos c = j.blockPosition();
		JsonArray lista = new JsonArray();
		for (BlockPos p : perto(level, c, raio)) {
			BlockState s = level.getBlockState(p);
			JsonObject o = new JsonObject();
			o.addProperty("pos", p.getX() + " " + p.getY() + " " + p.getZ());
			o.addProperty("estado", nomeDoEstado(s));
			o.addProperty("pendurado", s.getValue(LanternBlock.HANGING));
			o.addProperty("luz", s.getLightEmission());
			// a luz do LUGAR (o motor de luz do mundo), não a emissão do estado (a revisão de 02/12/2026)
			o.addProperty("luz_do_lugar", level.getBrightness(LightLayer.BLOCK, p));
			RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, p);
			o.addProperty("relogio", r != null);
			if (r != null) {
				o.addProperty("resto", r.resto());
				o.addProperty("janela", r.baixa());
				o.addProperty("idade", level.getGameTime() - r.postaEm());
			}
			int tochasAoLado = 0;
			for (Direction d : Direction.values()) {
				Block v = level.getBlockState(p.relative(d)).getBlock();
				if (v == Blocks.TORCH || v == Blocks.WALL_TORCH || v == Blocks.SOUL_TORCH || v == Blocks.SOUL_WALL_TORCH) {
					tochasAoLado++;
				}
			}
			o.addProperty("tochas_nos_6_vizinhos", tochasAoLado);
			lista.add(o);
		}
		int tochas = 0;
		for (BlockPos p : BlockPos.betweenClosed(c.offset(-raio, -raio, -raio), c.offset(raio, raio, raio))) {
			Block b = level.getBlockState(p).getBlock();
			if (b == Blocks.TORCH || b == Blocks.WALL_TORCH || b == Blocks.SOUL_TORCH || b == Blocks.SOUL_WALL_TORCH) {
				tochas++;
			}
		}
		JsonObject o = new JsonObject();
		o.addProperty("raio", raio);
		o.addProperty("tique", level.getGameTime());
		o.addProperty("lampioes", lista.size());
		o.addProperty("relogios_no_raio", LuzesQueApagam.comRelogioPerto(level, c, raio).size());
		o.addProperty("tochas_no_raio", tochas);
		o.add("lista", lista);
		return gravar(ctx, nome, "lampiao.json", o, "[dd] lampiao estado " + nome + ": " + o);
	}

	static int luz(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = j.serverLevel();
		String nome = StringArgumentType.getString(ctx, "nome");
		JsonArray lista = new JsonArray();
		for (BlockPos p : perto(level, j.blockPosition(), 16)) {
			BlockState s = level.getBlockState(p);
			JsonObject o = new JsonObject();
			o.addProperty("pos", p.getX() + " " + p.getY() + " " + p.getZ());
			o.addProperty("estado", nomeDoEstado(s));
			o.addProperty("pendurado", s.getValue(LanternBlock.HANGING));
			JsonArray luzes = new JsonArray();
			for (int d = 0; d <= 10; d++) {
				luzes.add(level.getBrightness(LightLayer.BLOCK, p.east(d)));
			}
			o.add("luz_de_0_a_10_a_leste", luzes);
			lista.add(o);
		}
		JsonObject o = new JsonObject();
		o.add("lista", lista);
		return gravar(ctx, nome, "luz.json", o, "[dd] lampiao luz " + nome + ": " + o);
	}

	static int dar(CommandContext<CommandSourceStack> ctx, int tempo) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ItemStack pilha = new ItemStack(tempo < 0 ? Lampiao.ITEM_APAGADO : Lampiao.ITEM);
		if (tempo > 0) {
			TempoDoLampiao.gravar(pilha, tempo);
		}
		j.setItemInHand(InteractionHand.MAIN_HAND, pilha);
		return ComandosNether.dizer(ctx, "[dd] lampiao dar: " + BuiltInRegistries.ITEM.getKey(pilha.getItem()) + " " + pilha.getTag());
	}

	static int quebrar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		BlockPos p = new BlockPos(IntegerArgumentType.getInteger(ctx, "x"), IntegerArgumentType.getInteger(ctx, "y"),
				IntegerArgumentType.getInteger(ctx, "z"));
		BlockState antes = j.serverLevel().getBlockState(p);
		RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(j.serverLevel(), p);
		boolean ok = j.gameMode.destroyBlock(p);
		return ComandosNether.dizer(ctx, "[dd] lampiao quebrar " + p.toShortString() + ": " + antes + (r == null ? " sem relógio" : " com o resto "
				+ r.resto()) + "; quebrou " + ok);
	}

	static int inventario(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		String nome = StringArgumentType.getString(ctx, "nome");
		JsonArray lista = new JsonArray();
		int tochas = 0;
		int tochasDasAlmas = 0;
		for (int i = 0; i < j.getInventory().getContainerSize(); i++) {
			ItemStack s = j.getInventory().getItem(i);
			if (s.is(Lampiao.ITEM) || s.is(Lampiao.ITEM_APAGADO)) {
				JsonObject o = new JsonObject();
				o.addProperty("slot", i);
				o.addProperty("item", BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
				o.addProperty("quantos", s.getCount());
				o.addProperty("tempo_aceso", TempoDoLampiao.tempoAceso(s.getTag()));
				o.addProperty("tem_etiqueta", s.getTag() != null && s.getTag().contains(TempoDoLampiao.CHAVE));
				lista.add(o);
			}
			if (s.is(net.minecraft.world.item.Items.TORCH)) {
				tochas += s.getCount();
			}
			if (s.is(net.minecraft.world.item.Items.SOUL_TORCH)) {
				tochasDasAlmas += s.getCount();
			}
		}
		JsonObject o = new JsonObject();
		o.add("lampioes", lista);
		o.addProperty("tochas", tochas);
		o.addProperty("tochas_das_almas", tochasDasAlmas);
		return gravar(ctx, nome, "inventario.json", o, "[dd] lampiao inventario " + nome + ": " + o);
	}

	static int encher(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = j.serverLevel();
		int n = IntegerArgumentType.getInteger(ctx, "n");
		int lado = (int) Math.ceil(Math.sqrt(n));
		BlockPos c = j.blockPosition();
		int postos = 0;
		for (int i = 0; i < n; i++) {
			BlockPos p = c.offset(2 * (i % lado) - lado, 0, 2 * (i / lado) - lado);
			if (p.equals(c)) {
				continue;
			}
			level.setBlockAndUpdate(p.below(), Blocks.STONE.defaultBlockState());
			BlockState s = Lampiao.LAMPIAO.defaultBlockState();
			level.setBlockAndUpdate(p, s);
			if (LuzesQueApagam.darRelogio(level, p, s, Lampiao.DURACAO)) {
				postos++;
			}
		}
		return ComandosNether.dizer(ctx, "[dd] lampiao encher: " + postos + " lampiões com relógio (pedidos " + n + ")");
	}

	private static int gravar(CommandContext<CommandSourceStack> ctx, String nome, String arquivo, JsonObject o, String texto) {
		try {
			ComandosNether.gravar(ComandosNether.pasta(ctx.getSource(), nome).resolve(arquivo), o);
		} catch (IOException e) {
			ctx.getSource().sendFailure(net.minecraft.network.chat.Component.literal("[dd] lampiao: não deu para gravar: " + e));
			return 0;
		}
		return ComandosNether.dizer(ctx, texto);
	}
}
