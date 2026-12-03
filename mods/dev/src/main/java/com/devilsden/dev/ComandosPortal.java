package com.devilsden.dev;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import com.devilsden.terra.BlocosTerra;
import com.devilsden.terra.PortalDosBosses;
import com.devilsden.terra.VitoriasDoMundo;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;

/**
 * OS COMANDOS DO PORTAL DOS BOSSES (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 8.3), debaixo de {@code /dd portal};
 * o mod dev nunca entra no pack:
 * <pre>
 * /dd portal dar [N]                           N (10 sem dizer) obsidianas dos bosses no inventário de quem chama
 * /dd portal quadro X Y Z EIXO TIPO [cantos]   o quadro 2 × 3 por dentro com o canto de baixo à esquerda POR DENTRO em X Y Z, no eixo x ou z;
 *                                              TIPO: bosses, comum ou misto (9 dos bosses e a comum no 1º de cima); cantos: os 4 cantos do
 *                                              mesmo tipo (sem a palavra, ar); o miolo limpo
 * /dd portal estado RAIO NOME                  saida/NOME/portal.json: os blocos de portal e os de fogo a até RAIO, a regra, as vitórias, o jogador (a
 *                                              dimensão, a posição, o wonGame, a vida, os itens), os piglins zumbis e os itens da obsidiana no
 *                                              chão no raio, o nível do Nether (existe, os chunks carregados, as entidades, o tique médio
 *                                              medido desde o último estado) e a pasta DIM-1 do mundo (a lista com os tamanhos)
 * /dd portal forcar on|off                     a chave dos testes num mundo que não é do Devils Den
 * </pre>
 */
public final class ComandosPortal {
	private static final List<String> TIPOS = List.of("bosses", "comum", "misto");
	// o tique dos níveis (o pedido do crítico: o Nether vazio roda a cada tique; quanto custa?), medido pelo START/END_WORLD_TICK da Fabric
	private static long inicioDoTique;
	private static long somaNether;
	private static long maximoNether;
	private static long somaMundo;
	private static int tiquesMedidos;

	private ComandosPortal() {
	}

	/** O quadro construído: o miolo (6 lugares), a moldura (10) e os cantos (4), em posições absolutas. */
	public record Quadro(BlockPos dentro, Direction.Axis eixo, List<BlockPos> miolo, List<BlockPos> moldura, List<BlockPos> cantos) {
		public List<BlockPos> tudo() {
			List<BlockPos> t = new ArrayList<>(this.miolo);
			t.addAll(this.moldura);
			t.addAll(this.cantos);
			return t;
		}
	}

	/** As posições do quadro 2 × 3 por dentro, com o canto de baixo à esquerda por dentro em {@code dentro}. */
	public static Quadro posicoes(BlockPos dentro, Direction.Axis eixo) {
		Direction largura = eixo == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		Direction volta = largura.getOpposite();
		List<BlockPos> miolo = new ArrayList<>();
		List<BlockPos> moldura = new ArrayList<>();
		for (int j = 0; j < 3; j++) {
			for (int i = 0; i < 2; i++) {
				miolo.add(dentro.relative(largura, i).above(j));
			}
		}
		// o de cima primeiro (o misto troca o 1º): em cima, embaixo, a coluna da volta e a da largura
		for (int i = 0; i < 2; i++) {
			moldura.add(dentro.relative(largura, i).above(3));
		}
		for (int i = 0; i < 2; i++) {
			moldura.add(dentro.relative(largura, i).below());
		}
		for (int j = 0; j < 3; j++) {
			moldura.add(dentro.relative(volta).above(j));
			moldura.add(dentro.relative(largura, 2).above(j));
		}
		List<BlockPos> cantos = List.of(dentro.relative(volta).below(), dentro.relative(largura, 2).below(), dentro.relative(volta).above(3),
				dentro.relative(largura, 2).above(3));
		return new Quadro(dentro.immutable(), eixo, miolo, moldura, cantos);
	}

	/** Constrói o quadro (o miolo em ar; os cantos do mesmo tipo ou ar) e o devolve. */
	public static Quadro construir(ServerLevel level, BlockPos dentro, Direction.Axis eixo, String tipo, boolean comCantos) {
		Quadro q = posicoes(dentro, eixo);
		Block principal = tipo.equals("comum") ? Blocks.OBSIDIAN : BlocosTerra.OBSIDIANA_DOS_BOSSES;
		for (BlockPos p : q.miolo()) {
			level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
		for (int k = 0; k < q.moldura().size(); k++) {
			Block b = k == 0 && tipo.equals("misto") ? Blocks.OBSIDIAN : principal;
			level.setBlock(q.moldura().get(k), b.defaultBlockState(), Block.UPDATE_ALL);
		}
		for (BlockPos p : q.cantos()) {
			level.setBlock(p, comCantos ? principal.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
		return q;
	}

	/** Os blocos de portal no cubo de raio {@code raio} em volta de {@code c}. */
	public static int portaisPerto(ServerLevel level, BlockPos c, int raio) {
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(c.offset(-raio, -raio, -raio), c.offset(raio, raio, raio))) {
			if (level.getBlockState(p).is(Blocks.NETHER_PORTAL)) {
				n++;
			}
		}
		return n;
	}

	/**
	 * Os blocos com a tag {@code minecraft:fire} no cubo de raio {@code raio} em volta de {@code c} (a revisão da etapa 5, 03/12/2026): o
	 * "portais: 0" da obsidiana comum só prova alguma coisa com o fogo de pé no miolo (o isqueiro chegou ao servidor e o portal não nasceu).
	 */
	public static int fogoPerto(ServerLevel level, BlockPos c, int raio) {
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(c.offset(-raio, -raio, -raio), c.offset(raio, raio, raio))) {
			if (level.getBlockState(p).is(net.minecraft.tags.BlockTags.FIRE)) {
				n++;
			}
		}
		return n;
	}

	public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("portal")
				.then(Commands.literal("dar").executes(c -> dar(c, 10))
						.then(Commands.argument("n", IntegerArgumentType.integer(1, 64)).executes(c -> dar(c, IntegerArgumentType.getInteger(c, "n")))))
				.then(Commands.literal("quadro").then(Commands.argument("x", IntegerArgumentType.integer())
						.then(Commands.argument("y", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer())
								.then(Commands.argument("eixo", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(
										List.of("x", "z"), b))
										.then(Commands.argument("tipo", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(
												TIPOS, b)).executes(c -> quadro(c, false))
												.then(Commands.literal("cantos").executes(c -> quadro(c, true)))))))))
				.then(Commands.literal("estado").then(Commands.argument("raio", IntegerArgumentType.integer(1, 64))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosPortal::estado))))
				.then(Commands.literal("forcar")
						.then(Commands.literal("on").executes(c -> forcar(c, true)))
						.then(Commands.literal("off").executes(c -> forcar(c, false))))));
	}

	/** O relógio dos níveis (chamado uma vez pelo DevilsDenDev). */
	static void iniciar() {
		ServerTickEvents.START_WORLD_TICK.register(l -> inicioDoTique = System.nanoTime());
		ServerTickEvents.END_WORLD_TICK.register(l -> {
			long d = System.nanoTime() - inicioDoTique;
			if (l.dimension() == Level.NETHER) {
				somaNether += d;
				maximoNether = Math.max(maximoNether, d);
				tiquesMedidos++;
			} else if (l.dimension() == Level.OVERWORLD) {
				somaMundo += d;
			}
		});
	}

	static int dar(CommandContext<CommandSourceStack> ctx, int n) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		j.getInventory().add(new ItemStack(BlocosTerra.OBSIDIANA_DOS_BOSSES, n));
		return ComandosNether.dizer(ctx, "[dd] portal dar: " + n + " obsidianas dos bosses para " + j.getGameProfile().getName());
	}

	static int quadro(CommandContext<CommandSourceStack> ctx, boolean cantos) {
		String eixoTexto = StringArgumentType.getString(ctx, "eixo");
		String tipo = StringArgumentType.getString(ctx, "tipo");
		if (!eixoTexto.equals("x") && !eixoTexto.equals("z") || !TIPOS.contains(tipo)) {
			ctx.getSource().sendFailure(net.minecraft.network.chat.Component.literal("[dd] portal quadro: o eixo é x ou z; o tipo, " + TIPOS));
			return 0;
		}
		BlockPos dentro = new BlockPos(IntegerArgumentType.getInteger(ctx, "x"), IntegerArgumentType.getInteger(ctx, "y"),
				IntegerArgumentType.getInteger(ctx, "z"));
		Quadro q = construir(ctx.getSource().getLevel(), dentro, eixoTexto.equals("x") ? Direction.Axis.X : Direction.Axis.Z, tipo, cantos);
		return ComandosNether.dizer(ctx, String.format(Locale.ROOT, "[dd] portal quadro %s em %d %d %d, eixo %s%s: %d de moldura, %d de miolo",
				tipo, dentro.getX(), dentro.getY(), dentro.getZ(), eixoTexto, cantos ? ", com os cantos" : "", q.moldura().size(),
				q.miolo().size()));
	}

	static int forcar(CommandContext<CommandSourceStack> ctx, boolean ligar) {
		PortalDosBosses.forcarNosTestes = ligar;
		return ComandosNether.dizer(ctx, "[dd] portal forcar " + (ligar ? "on" : "off"));
	}

	static int estado(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		BlockPos c = j.blockPosition();
		JsonObject o = new JsonObject();
		o.addProperty("nivel", level.dimension().location().toString());
		o.addProperty("regra_ativa", PortalDosBosses.ativo(level));
		o.addProperty("forcar", PortalDosBosses.forcarNosTestes);
		o.addProperty("portais", portaisPerto(level, c, raio));
		o.addProperty("fogo", fogoPerto(level, c, raio));
		AABB caixa = new AABB(c).inflate(raio);
		o.addProperty("piglins_zumbis", level.getEntities(EntityType.ZOMBIFIED_PIGLIN, caixa, e -> true).size());
		int itens = 0;
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, caixa, e -> e.getItem().is(BlocosTerra.OBSIDIANA_DOS_BOSSES.asItem()))) {
			itens += e.getItem().getCount();
		}
		o.addProperty("obsidianas_no_chao", itens);
		JsonArray mobs = new JsonArray();
		for (Entity e : level.getEntities((Entity) null, caixa, e -> e.getType() == EntityType.PIGLIN || e.getType() == EntityType.HOGLIN)) {
			JsonObject m = new JsonObject();
			m.addProperty("tipo", EntityType.getKey(e.getType()).getPath());
			m.addProperty("pos", String.format(Locale.ROOT, "%.2f %.2f %.2f", e.getX(), e.getY(), e.getZ()));
			m.addProperty("vivo", e.isAlive());
			m.addProperty("nivel", e.level().dimension().location().toString());
			mobs.add(m);
		}
		o.add("mobs", mobs);
		// as vitórias
		JsonArray vitorias = new JsonArray();
		for (VitoriasDoMundo.Vitoria v : VitoriasDoMundo.de(level.getServer()).todas()) {
			JsonObject x = new JsonObject();
			x.addProperty("ordem", v.ordem());
			x.addProperty("jogador", v.nome());
			x.addProperty("uuid", v.jogador().toString());
			x.addProperty("tique", v.tique());
			x.addProperty("dia", v.dia());
			x.addProperty("portal", v.portal().getX() + " " + v.portal().getY() + " " + v.portal().getZ());
			vitorias.add(x);
		}
		o.add("vitorias", vitorias);
		// o jogador
		JsonObject jj = new JsonObject();
		jj.addProperty("nome", j.getGameProfile().getName());
		jj.addProperty("nivel", j.level().dimension().location().toString());
		jj.addProperty("pos", String.format(Locale.ROOT, "%.2f %.2f %.2f", j.getX(), j.getY(), j.getZ()));
		jj.addProperty("won_game", j.wonGame);
		jj.addProperty("removido", j.isRemoved());
		jj.addProperty("vivo", j.isAlive());
		jj.addProperty("vida", j.getHealth());
		int pilhas = 0;
		int itensNoInventario = 0;
		for (int i = 0; i < j.getInventory().getContainerSize(); i++) {
			ItemStack s = j.getInventory().getItem(i);
			if (!s.isEmpty()) {
				pilhas++;
				itensNoInventario += s.getCount();
			}
		}
		jj.addProperty("pilhas", pilhas);
		jj.addProperty("itens", itensNoInventario);
		jj.addProperty("obsidianas_no_inventario", j.getInventory().countItem(BlocosTerra.OBSIDIANA_DOS_BOSSES.asItem()));
		o.add("jogador", jj);
		// o nível do Nether: existe, os chunks carregados, as entidades e o tique (medido desde o último estado)
		JsonObject n = new JsonObject();
		ServerLevel nether = level.getServer().getLevel(Level.NETHER);
		n.addProperty("existe", nether != null);
		n.addProperty("chunks_carregados", nether == null ? -1 : nether.getChunkSource().getLoadedChunksCount());
		int entidades = 0;
		if (nether != null) {
			for (Entity e : nether.getAllEntities()) {
				if (e != null) {
					entidades++;
				}
			}
		}
		n.addProperty("entidades", entidades);
		n.addProperty("tiques_medidos", tiquesMedidos);
		n.addProperty("tique_medio_ms", tiquesMedidos == 0 ? 0.0 : somaNether / 1e6 / tiquesMedidos);
		n.addProperty("tique_maximo_ms", maximoNether / 1e6);
		n.addProperty("overworld_tique_medio_ms", tiquesMedidos == 0 ? 0.0 : somaMundo / 1e6 / tiquesMedidos);
		somaNether = 0;
		somaMundo = 0;
		maximoNether = 0;
		tiquesMedidos = 0;
		o.add("nether", n);
		// a pasta DIM-1 do mundo, no disco
		Path raiz = level.getServer().getWorldPath(LevelResource.ROOT);
		Path dim = DimensionType.getStorageFolder(Level.NETHER, raiz);
		JsonObject pasta = new JsonObject();
		pasta.addProperty("caminho", dim.toAbsolutePath().normalize().toString());
		pasta.addProperty("existe", Files.isDirectory(dim));
		JsonArray arquivos = new JsonArray();
		if (Files.isDirectory(dim)) {
			try (Stream<Path> todos = Files.walk(dim)) {
				todos.filter(Files::isRegularFile).sorted().forEach(p -> {
					JsonObject a = new JsonObject();
					a.addProperty("arquivo", dim.relativize(p).toString().replace('\\', '/'));
					try {
						a.addProperty("bytes", Files.size(p));
					} catch (IOException e) {
						a.addProperty("bytes", -1);
					}
					arquivos.add(a);
				});
			} catch (IOException e) {
				pasta.addProperty("erro", e.toString());
			}
		}
		pasta.add("arquivos", arquivos);
		o.add("dim_menos_1", pasta);
		try {
			ComandosNether.gravar(ComandosNether.pasta(ctx.getSource(), nome).resolve("portal.json"), o);
		} catch (IOException e) {
			ctx.getSource().sendFailure(net.minecraft.network.chat.Component.literal("[dd] portal estado: não deu para gravar: " + e));
			return 0;
		}
		return ComandosNether.dizer(ctx, "[dd] portal estado " + nome + ": " + o);
	}
}
