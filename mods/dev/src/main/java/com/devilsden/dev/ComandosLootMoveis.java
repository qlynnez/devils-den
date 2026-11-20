package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.devilsden.decoracao.GuardaDaMobilia;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.bloco.BlocoGuardadoDuplo;
import com.devilsden.decoracao.bloco.BlocoMovel;
import com.devilsden.decoracao.bloco.BlocoMovelDuplo;
import com.devilsden.decoracao.bloco.GuardadoBlockEntity;
import com.devilsden.decoracao.bloco.UsoDaMobilia;
import com.devilsden.ruinas.loot.Vasculhar;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Os subcomandos de {@code /dd loot moveis} (a L1, o pacote 2, 20/11/2026: os móveis que guardam; a lista em
 * docs/design/estudos/alpha-jogavel/lista-l1p2.md). Para a foto e para a medida, sem a mão do jogador:
 * <ul>
 * <li>{@code abrir X Y Z}: abre a tela do guardado no lugar (a cabeceira, se de dois blocos) para o jogador (a foto da tela aberta);
 * {@code abrir} sozinho abre o último achado pelo {@code perto};</li>
 * <li>{@code perto MOVEL RAIO}: acha o móvel mais perto do jogador nos chunks carregados (até RAIO blocos), põe o jogador na frente dele,
 * olhando para ele, e guarda o lugar (o "último achado");</li>
 * <li>{@code usar}: o clique com o botão direito do jogador no último achado (o vasculhar, a cama), com o antes e o depois no chat e no log:
 * o estado, os itens soltos, a marca do anexo, o renascer;</li>
 * <li>{@code amostra MOVEL VEZES}: o clique do jogador nos VEZES lugares mais perto do vasculhável que guardam e não foram revirados:
 * quantos soltaram algo e o quê (a medida da chance no jogo);</li>
 * <li>{@code onde}: o lugar do jogador e o renascer gravado (a prova da cama, depois do {@code kill} com o doImmediateRespawn);</li>
 * <li>{@code contar RAIO NOME}: o censo dos móveis que guardam nos chunks carregados: por móvel, quantos, quantos vazios pelo desenho e,
 * nos guardados, quantos com a tabela; os blocos com ficha por chunk (a mediana, o p99, o máximo, os acima de 128); um vasculhável ou um
 * guardado presente só nas formas vazias é um zero na medida. Grava em run/saida/NOME/moveis.json e moveis.csv.</li>
 * </ul>
 * A classe nasceu vazia na R-A1 (19/11/2026), já ligada no DevilsDenDev: SÓ a L1 escreve aqui (a família dev-l1). Os literais da L0 (censo,
 * vasculhar, chunk, conferir) e das outras frentes (veiculos, ruinas) não se repetem: tudo mora debaixo de {@code moveis}.
 */
final class ComandosLootMoveis {
	/** O último móvel achado pelo {@code perto} (o {@code abrir} e o {@code usar} sem lugar o usam). */
	@Nullable
	private static BlockPos ultimo;

	private ComandosLootMoveis() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("loot").then(Commands.literal("moveis")
				.requires(fonte -> fonte.hasPermission(2))
				.then(Commands.literal("abrir").executes(ctx -> abrir(ctx, ultimo))
						.then(Commands.argument("pos", BlockPosArgument.blockPos())
								.executes(ctx -> abrir(ctx, BlockPosArgument.getLoadedBlockPos(ctx, "pos")))))
				.then(Commands.literal("perto").then(Commands.argument("movel", StringArgumentType.word())
						.then(Commands.argument("raio", IntegerArgumentType.integer(1, 512)).executes(ComandosLootMoveis::perto))))
				.then(Commands.literal("usar").executes(ComandosLootMoveis::usar))
				.then(Commands.literal("amostra").then(Commands.argument("movel", StringArgumentType.word())
						.then(Commands.argument("vezes", IntegerArgumentType.integer(1, 500)).executes(ComandosLootMoveis::amostra))))
				.then(Commands.literal("onde").executes(ComandosLootMoveis::onde))
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(1, 512))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosLootMoveis::contar)))))));
	}

	private static int falha(CommandContext<CommandSourceStack> ctx, String texto) {
		ctx.getSource().sendFailure(Component.literal("[dd] loot moveis: " + texto));
		return 0;
	}

	private static void dizer(CommandContext<CommandSourceStack> ctx, String texto) {
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
	}

	// --------------------------------------------------------------------------------------------- abrir (a foto da tela)

	private static int abrir(CommandContext<CommandSourceStack> ctx, @Nullable BlockPos pos) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		if (pos == null) {
			return falha(ctx, "nenhum móvel achado ainda (o perto MOVEL RAIO)");
		}
		BlockState estado = jogador.serverLevel().getBlockState(pos);
		BlockPos ficha = estado.hasProperty(BlocoMovelDuplo.PARTE) ? BlocoGuardadoDuplo.cabeceira(estado, pos) : pos;
		if (!(jogador.serverLevel().getBlockEntity(ficha) instanceof GuardadoBlockEntity guardado)) {
			return falha(ctx, "em " + pos.toShortString() + " não há guardado (" + estado.getBlock().getName().getString() + ")");
		}
		jogador.openMenu(guardado);
		dizer(ctx, String.format(Locale.ROOT, "[dd] loot moveis abrir %s: %s, %d lugares, a tela %s", ficha.toShortString(),
				estado.getBlock().getName().getString(), guardado.getContainerSize(), jogador.containerMenu.getClass().getSimpleName()));
		return 1;
	}

	// --------------------------------------------------------------------------------------------- perto, usar e onde

	@Nullable
	private static Mobilia movel(String nome) {
		for (Mobilia m : Mobilia.values()) {
			if (m.id().equalsIgnoreCase(nome)) {
				return m;
			}
		}
		return null;
	}

	private static int perto(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Mobilia m = movel(StringArgumentType.getString(ctx, "movel"));
		if (m == null) {
			return falha(ctx, "não há o móvel " + StringArgumentType.getString(ctx, "movel"));
		}
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		ServerLevel level = jogador.serverLevel();
		BlockPos centro = jogador.blockPosition();
		BlockPos achado = null;
		double menor = Double.MAX_VALUE;
		for (LevelChunk chunk : carregados(level, centro, raio)) {
			for (BlockPos p : doMovel(chunk, m)) {
				BlockState e = level.getBlockState(p);
				// o de dois blocos pela cabeceira (um lugar só); o vazio pelo desenho fica de fora (a prova quer o que guarda)
				if (e.hasProperty(BlocoMovelDuplo.PARTE) && e.getValue(BlocoMovelDuplo.PARTE) != BlocoMovelDuplo.Parte.CABECEIRA
						|| GuardaDaMobilia.jeito(m) != GuardaDaMobilia.Jeito.CAMA && UsoDaMobilia.vazioPeloDesenho(m, e)) {
					continue;
				}
				double d = p.distSqr(centro);
				if (d < menor && d <= (double) raio * raio) {
					menor = d;
					achado = p;
				}
			}
		}
		if (achado == null) {
			return falha(ctx, "nenhum " + m.id() + " que guarda a até " + raio + " blocos, nos chunks carregados");
		}
		ultimo = achado;
		BlockState e = level.getBlockState(achado);
		// o jogador na frente do móvel (a frente olha para a FACING), a 2 blocos; senão num dos lados livres; olhando para o móvel
		Direction frente = e.getValue(BlocoMovel.FACING);
		BlockPos de = null;
		for (Direction d : new Direction[] {frente, frente.getClockWise(), frente.getCounterClockWise(), frente.getOpposite()}) {
			for (int passo = 2; passo >= 1 && de == null; passo--) {
				BlockPos c = achado.relative(d, passo);
				if (UsoDaMobilia.daParaAcordar(level, c)) {
					de = c;
				}
			}
			if (de != null) {
				break;
			}
		}
		if (de == null) {
			de = achado.above(2);
		}
		jogador.teleportTo(level, de.getX() + 0.5, de.getY(), de.getZ() + 0.5, jogador.getYRot(), jogador.getXRot());
		jogador.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(achado));
		dizer(ctx, String.format(Locale.ROOT, "[dd] loot moveis perto %s: %s (%s, a variante %d), a %.1f blocos", m.id(), achado.toShortString(),
				e.getValue(BlocoMovel.ESTADO).getSerializedName(), BlocoMovel.variante(e), Math.sqrt(menor)));
		return 1;
	}

	private static int usar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		BlockPos pos = ultimo;
		if (pos == null) {
			return falha(ctx, "nenhum móvel achado ainda (o perto MOVEL RAIO)");
		}
		ServerLevel level = jogador.serverLevel();
		BlockState antes = level.getBlockState(pos);
		if (!(antes.getBlock() instanceof BlocoMovel)) {
			return falha(ctx, "em " + pos.toShortString() + " não há móvel");
		}
		BlockPos lugar = antes.hasProperty(BlocoMovelDuplo.PARTE) ? BlocoGuardadoDuplo.cabeceira(antes, pos) : pos;
		AABB perto = new AABB(pos).inflate(3);
		int itensAntes = level.getEntitiesOfClass(ItemEntity.class, perto).size();
		Direction face = Direction.getNearest(jogador.getX() - (pos.getX() + 0.5), jogador.getEyeY() - (pos.getY() + 0.5),
				jogador.getZ() - (pos.getZ() + 0.5));
		InteractionResult r = antes.use(level, jogador, InteractionHand.MAIN_HAND,
				new BlockHitResult(Vec3.atCenterOf(pos).relative(face, 0.5), face, pos, false));
		BlockState depois = level.getBlockState(pos);
		int soltos = level.getEntitiesOfClass(ItemEntity.class, perto).size() - itensAntes;
		dizer(ctx, String.format(Locale.ROOT,
				"[dd] loot moveis usar %s %s: %s; a variante %d → %d, o estado %s → %s; soltou %d; marcado no anexo: %s; o renascer: %s%s",
				((BlocoMovel) antes.getBlock()).mobilia.id(), pos.toShortString(), r, BlocoMovel.variante(antes), BlocoMovel.variante(depois),
				antes.getValue(BlocoMovel.ESTADO).getSerializedName(), depois.getValue(BlocoMovel.ESTADO).getSerializedName(), soltos,
				Vasculhar.jaVasculhado(level, lugar) ? "sim" : "não", jogador.getRespawnPosition() == null ? "nenhum"
						: jogador.getRespawnPosition().toShortString(), jogador.isRespawnForced() ? " (forçado)" : ""));
		return 1;
	}

	/**
	 * A AMOSTRA do vasculhar no mundo: o clique do jogador nos VEZES lugares mais perto do móvel (nos chunks carregados, até 192 blocos) que
	 * guardam e ainda não foram revirados; quantos soltaram algo e o quê (os itens soltos somem depois de contados). A medida da chance no
	 * jogo (a Q37 × o vazio da tabela).
	 */
	private static int amostra(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Mobilia m = movel(StringArgumentType.getString(ctx, "movel"));
		if (m == null || GuardaDaMobilia.jeito(m) != GuardaDaMobilia.Jeito.VASCULHAR) {
			return falha(ctx, "não é um vasculhável: " + StringArgumentType.getString(ctx, "movel"));
		}
		int vezes = IntegerArgumentType.getInteger(ctx, "vezes");
		ServerLevel level = jogador.serverLevel();
		BlockPos centro = jogador.blockPosition();
		List<BlockPos> lugares = new ArrayList<>();
		for (LevelChunk chunk : carregados(level, centro, 192)) {
			for (BlockPos p : doMovel(chunk, m)) {
				BlockState e = level.getBlockState(p);
				boolean duplo = e.hasProperty(BlocoMovelDuplo.PARTE);
				if (duplo && e.getValue(BlocoMovelDuplo.PARTE) != BlocoMovelDuplo.Parte.CABECEIRA || UsoDaMobilia.vazioPeloDesenho(m, e)
						|| Vasculhar.jaVasculhado(level, p)) {
					continue;
				}
				lugares.add(p);
			}
		}
		lugares.sort(java.util.Comparator.comparingDouble(p -> p.distSqr(centro)));
		int revirados = 0, comAlgo = 0;
		Map<String, Integer> itens = new java.util.TreeMap<>();
		for (BlockPos p : lugares.subList(0, Math.min(vezes, lugares.size()))) {
			AABB caixa = new AABB(p).inflate(2);
			java.util.Set<ItemEntity> antes = new java.util.HashSet<>(level.getEntitiesOfClass(ItemEntity.class, caixa));
			level.getBlockState(p).use(level, jogador, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false));
			revirados++;
			boolean achou = false;
			for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
				if (!antes.contains(item)) {
					achou = true;
					itens.merge(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item.getItem().getItem()).getPath(),
							item.getItem().getCount(), Integer::sum);
					item.discard();
				}
			}
			comAlgo += achou ? 1 : 0;
		}
		dizer(ctx, String.format(Locale.ROOT, "[dd] loot moveis amostra %s: %d revirados (de %d que guardam e não foram revirados), %d com algo"
				+ " (%.0f%%); os itens: %s", m.id(), revirados, lugares.size(), comAlgo, revirados == 0 ? 0.0 : 100.0 * comAlgo / revirados, itens));
		return revirados;
	}

	private static int onde(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		dizer(ctx, String.format(Locale.ROOT, "[dd] loot moveis onde: o jogador em %s; o renascer %s%s", jogador.blockPosition().toShortString(),
				jogador.getRespawnPosition() == null ? "nenhum" : jogador.getRespawnPosition().toShortString(),
				jogador.isRespawnForced() ? " (forçado)" : ""));
		return 1;
	}

	// --------------------------------------------------------------------------------------------- contar (a medida)

	/** Os chunks carregados em volta do centro (o quadrado do raio). */
	private static List<LevelChunk> carregados(ServerLevel level, BlockPos centro, int raio) {
		List<LevelChunk> chunks = new ArrayList<>();
		int cx = centro.getX() >> 4, cz = centro.getZ() >> 4, r = (raio >> 4) + 1;
		for (int x = cx - r; x <= cx + r; x++) {
			for (int z = cz - r; z <= cz + r; z++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
				if (chunk != null) {
					chunks.add(chunk);
				}
			}
		}
		return chunks;
	}

	/** Os lugares do móvel no chunk (pela paleta de cada seção: só se abre a seção que pode ter o bloco). */
	private static List<BlockPos> doMovel(LevelChunk chunk, @Nullable Mobilia m) {
		List<BlockPos> lugares = new ArrayList<>();
		LevelChunkSection[] secoes = chunk.getSections();
		for (int i = 0; i < secoes.length; i++) {
			LevelChunkSection secao = secoes[i];
			if (secao.hasOnlyAir() || !secao.maybeHas(s -> guarda(s, m))) {
				continue;
			}
			int y0 = chunk.getSectionYFromSectionIndex(i) << 4;
			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					for (int x = 0; x < 16; x++) {
						if (guarda(secao.getBlockState(x, y, z), m)) {
							lugares.add(new BlockPos(chunk.getPos().getMinBlockX() + x, y0 + y, chunk.getPos().getMinBlockZ() + z));
						}
					}
				}
			}
		}
		return lugares;
	}

	/** O estado é de um móvel que guarda (o dado, ou qualquer um que não seja NADA)? */
	private static boolean guarda(BlockState s, @Nullable Mobilia m) {
		return s.getBlock() instanceof BlocoMovel b && (m == null ? GuardaDaMobilia.jeito(b.mobilia) != GuardaDaMobilia.Jeito.NADA : b.mobilia == m);
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		ServerLevel level = jogador.serverLevel();
		long inicio = System.currentTimeMillis();
		// por móvel: 0 todos, 1 vazios pelo desenho, 2 guardados com a tabela, 3 guardados com itens
		Map<Mobilia, long[]> porMovel = new EnumMap<>(Mobilia.class);
		List<Integer> fichasPorChunk = new ArrayList<>();
		List<LevelChunk> chunks = carregados(level, jogador.blockPosition(), raio);
		for (LevelChunk chunk : chunks) {
			fichasPorChunk.add(chunk.getBlockEntities().size());
			for (BlockPos p : doMovel(chunk, null)) {
				BlockState e = chunk.getBlockState(p);
				Mobilia m = ((BlocoMovel) e.getBlock()).mobilia;
				if (e.hasProperty(BlocoMovelDuplo.PARTE) && e.getValue(BlocoMovelDuplo.PARTE) != BlocoMovelDuplo.Parte.CABECEIRA) {
					continue;
				}
				long[] c = porMovel.computeIfAbsent(m, k -> new long[4]);
				c[0]++;
				c[1] += UsoDaMobilia.vazioPeloDesenho(m, e) ? 1 : 0;
				BlockEntity be = chunk.getBlockEntity(p);
				if (be instanceof GuardadoBlockEntity g) {
					// pela gravação (o isEmpty do jogo sortearia a tabela: o RandomizableContainerBlockEntity.unpackLootTable)
					var tag = g.saveWithoutMetadata();
					c[2] += tag.contains("LootTable") ? 1 : 0;
					c[3] += tag.getList("Items", net.minecraft.nbt.Tag.TAG_COMPOUND).isEmpty() ? 0 : 1;
				}
			}
		}
		Collections.sort(fichasPorChunk);
		int n = fichasPorChunk.size();
		int mediana = n == 0 ? 0 : fichasPorChunk.get(n / 2);
		int p99 = n == 0 ? 0 : fichasPorChunk.get(Math.min(n - 1, (int) Math.ceil(n * 0.99) - 1));
		int maximo = n == 0 ? 0 : fichasPorChunk.get(n - 1);
		long acima = fichasPorChunk.stream().filter(f -> f > 128).count();
		StringBuilder csv = new StringBuilder("movel,jeito,papel,lugares,todos,vazios_pelo_desenho,com_tabela,com_itens\n");
		Map<String, Object> moveis = new LinkedHashMap<>();
		List<String> zeros = new ArrayList<>();
		porMovel.forEach((m, c) -> {
			csv.append(String.format(Locale.ROOT, "%s,%s,%s,%d,%d,%d,%d,%d%n", m.id(), GuardaDaMobilia.jeito(m), GuardaDaMobilia.papel(m),
					GuardaDaMobilia.lugares(m), c[0], c[1], c[2], c[3]));
			moveis.put(m.id(), Map.of("jeito", GuardaDaMobilia.jeito(m).name(), "todos", c[0], "vazios", c[1], "com_tabela", c[2], "com_itens", c[3]));
			if (GuardaDaMobilia.jeito(m) != GuardaDaMobilia.Jeito.CAMA && c[0] > 0 && c[1] == c[0]) {
				zeros.add(m.id());
			}
		});
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("chunks_carregados", n);
		json.put("raio", raio);
		json.put("fichas_por_chunk", Map.of("mediana", mediana, "p99", p99, "maximo", maximo, "acima_de_128", acima));
		json.put("so_vazios", zeros);
		json.put("moveis", moveis);
		json.put("segundos", (System.currentTimeMillis() - inicio) / 1000.0);
		try {
			Path pasta = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("moveis.csv"), csv, StandardCharsets.UTF_8);
			Files.writeString(pasta.resolve("moveis.json"), new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
		} catch (IOException ex) {
			return falha(ctx, "não deu para gravar: " + ex);
		}
		dizer(ctx, String.format(Locale.ROOT,
				"[dd] loot moveis contar '%s': %d chunks carregados; %d tipos de móvel que guardam; só nas formas vazias: %s; as fichas por chunk:"
						+ " a mediana %d, o p99 %d, o máximo %d, acima de 128: %d",
				nome, n, porMovel.size(), zeros.isEmpty() ? "nenhum" : String.join(", ", zeros), mediana, p99, maximo, acima));
		return 1;
	}
}
