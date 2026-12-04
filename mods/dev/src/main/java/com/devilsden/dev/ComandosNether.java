package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.ruinas.nether.DiretorDoNether;
import com.devilsden.ruinas.nether.LugarDoNether;
import com.devilsden.ruinas.nether.PopulacaoDoNether;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Alvos;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Mob;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.ProtecaoDoInicio;
import com.devilsden.terra.RegrasDoNether;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * OS COMANDOS DOS MOBS DO NETHER (o Topo do Nether, etapa 2, 02/12/2026; a especificação, seção 7.2), debaixo de {@code /dd nether}:
 * <pre>
 * /dd nether contagem RAIO NOME   saida/NOME/nether.json: os mobs (todos) a até RAIO blocos (no plano) de quem chama, por tipo, por bioma, por
 *                                 povoado (o tipo, o centro e o raio) e "fora", por altura (a rua, o andar coberto, o telhado); os marcados do
 *                                 diretor, os persistentes, os bebês, os zombified_piglin e os zoglin; os inimigos a menos de 100 blocos do
 *                                 ponto de nascer e o estado da bolha (a ProtecaoDoInicio); os alvos de quem chama e o estado do diretor;
 *                                 desde a revisão de 02/12/2026: os piglins com o ATTACK_TARGET em quem chama, o equipamento e o inventário
 *                                 dos piglins do Nether e o inventário de quem chama
 * /dd nether encher TIPO N [PERTO LONGE]  N do tipo (piglin, hoglin, wither, ghast) a 6 a 10 blocos (ou PERTO a LONGE) de quem chama, pelo
 *                                 caminho do diretor (adulto e armado, a marca); até 4 N tentativas para chegar a N postos (a revisão de
 *                                 02/12/2026: o "24" tinha dado 21); para a medida do desempenho e do jogo
 * /dd nether limpar               tira do mundo os marcados do diretor (o discard)
 * /dd nether drops N NOME         rola a tabela entities/piglin N vezes no lugar de quem chama (um bioma do Devils Den) e N vezes no Nether real:
 *                                 saida/NOME/drops.json (os itens, as rolagens com carne, a obsidiana, as proporções)
 * /dd nether mortes N NOME        N piglins de verdade postos e mortos (o kill) no lugar de quem chama: o que caiu no chão, em saida/NOME/mortes.json
 * /dd nether fogo RAIO NOME       saida/NOME/fogo.json: o fogo e os blocos que não são ar num cubo de RAIO (a prova do ghast sem fogo)
 * /dd nether pausar on|off        pausa o diretor (a contagem e a vigia seguem)
 * /dd nether ir_longe BIOMA DIST  voa ao ponto mais perto (em espiral, de 64 em 64, até 12.000) no miolo do bioma (ele e as 4 amostras a 96
 *                                 blocos no bioma; vulcao_borda: fora do vulcão, a 16 blocos dele) a DIST ou mais da borda de toda cidade e ruína
 * </pre>
 */
final class ComandosNether {
	static final List<String> TIPOS = List.of("piglin", "hoglin", "wither", "ghast", "dragao");

	private ComandosNether() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("nether")
				.then(Commands.literal("contagem")
						.then(Commands.argument("raio", IntegerArgumentType.integer(1, 512))
								.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosNether::contagem))))
				.then(Commands.literal("encher")
						.then(Commands.argument("tipo", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(TIPOS, b))
								.then(Commands.argument("n", IntegerArgumentType.integer(1, 200)).executes(c -> encher(c, 6, 10))
										.then(Commands.argument("perto", IntegerArgumentType.integer(2, 120))
												.then(Commands.argument("longe", IntegerArgumentType.integer(2, 120))
														.executes(c -> encher(c, IntegerArgumentType.getInteger(c, "perto"),
																IntegerArgumentType.getInteger(c, "longe"))))))))
				.then(Commands.literal("limpar").executes(ComandosNether::limpar))
				.then(Commands.literal("drops")
						.then(Commands.argument("n", IntegerArgumentType.integer(1, 100000))
								.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosNether::drops))))
				.then(Commands.literal("mortes")
						.then(Commands.argument("n", IntegerArgumentType.integer(1, 2000))
								.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosNether::mortes))))
				.then(Commands.literal("fogo")
						.then(Commands.argument("raio", IntegerArgumentType.integer(1, 32))
								.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosNether::fogo))))
				.then(Commands.literal("pausar")
						.then(Commands.literal("on").executes(c -> pausar(c, true)))
						.then(Commands.literal("off").executes(c -> pausar(c, false))))
				.then(Commands.literal("ir_longe")
						.then(Commands.argument("bioma", StringArgumentType.string())
								.then(Commands.argument("dist", IntegerArgumentType.integer(0, 2000)).executes(ComandosNether::irLonge))))));
	}

	static Path pasta(CommandSourceStack fonte, String nome) throws IOException {
		Path p = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
		Files.createDirectories(p);
		return p;
	}

	static void gravar(Path arquivo, JsonObject o) throws IOException {
		Files.writeString(arquivo, new GsonBuilder().setPrettyPrinting().create().toJson(o), StandardCharsets.UTF_8);
	}

	static int dizer(CommandContext<CommandSourceStack> ctx, String texto) {
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	static void mais(JsonObject o, String chave) {
		o.addProperty(chave, (o.has(chave) ? o.get(chave).getAsInt() : 0) + 1);
	}

	// ---------------------------------------------------------------- a contagem
	static int contagem(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = j.serverLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		AABB caixa = new AABB(j.getX() - raio, level.getMinBuildHeight(), j.getZ() - raio, j.getX() + raio, level.getMaxBuildHeight(), j.getZ() + raio);
		JsonObject porTipo = new JsonObject();
		JsonObject marcadosPorTipo = new JsonObject();
		JsonObject porBioma = new JsonObject();
		JsonObject porPovoado = new JsonObject();
		JsonObject porAltura = new JsonObject();
		JsonObject outros = new JsonObject();
		JsonObject porFaixaDoPonto = new JsonObject();
		int persistentes = 0;
		int bebes = 0;
		int zumbis = 0;
		int zoglins = 0;
		int marcados = 0;
		int doNether = 0;
		int comAlvoEmQuemChama = 0;
		JsonObject equipamentoDosPiglins = new JsonObject();
		JsonObject inventarioDosPiglins = new JsonObject();
		double r2 = (double) raio * raio;
		for (Entity e : level.getEntities((Entity) null, caixa, e -> e instanceof net.minecraft.world.entity.Mob)) {
			double dx = e.getX() - j.getX();
			double dz = e.getZ() - j.getZ();
			if (dx * dx + dz * dz > r2) {
				continue;
			}
			net.minecraft.world.entity.Mob m = (net.minecraft.world.entity.Mob) e;
			String tipo = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
			mais(porTipo, tipo);
			if (e.getType() == EntityType.ZOMBIFIED_PIGLIN) {
				zumbis++;
			}
			if (e.getType() == EntityType.ZOGLIN) {
				zoglins++;
			}
			if (!RegrasDoNether.doNether(e)) {
				mais(outros, tipo);
				continue;
			}
			doNether++;
			if (DiretorDoNether.doDiretor(e)) {
				marcados++;
				mais(marcadosPorTipo, tipo);
			}
			if (m.isPersistenceRequired()) {
				persistentes++;
			}
			if (m.isBaby()) {
				bebes++;
			}
			if (m instanceof Piglin pg) {
				if (pg.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET).map(a -> a == j).orElse(false)) {
					comAlvoEmQuemChama++;
				}
				for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
					ItemStack it = pg.getItemBySlot(slot);
					if (!it.isEmpty()) {
						mais(equipamentoDosPiglins, BuiltInRegistries.ITEM.getKey(it.getItem()).toString());
					}
				}
				for (int k = 0; k < pg.getInventory().getContainerSize(); k++) {
					ItemStack it = pg.getInventory().getItem(k);
					if (!it.isEmpty()) {
						mais(inventarioDosPiglins, BuiltInRegistries.ITEM.getKey(it.getItem()).toString());
					}
				}
			}
			BlockPos p = e.blockPosition();
			mais(porBioma, level.getBiome(p).unwrapKey().map(k -> k.location().toString()).orElse("?") + " " + tipo);
			List<Povoado> discos = LugarDoNether.discosPerto(level, p.getX(), p.getZ());
			Povoado cidade = PopulacaoDoNether.cidadeEm(e.getX(), e.getZ(), discos);
			mais(porPovoado, (cidade == null ? "fora" : cidade.tipo().name().toLowerCase(Locale.ROOT) + " (" + cidade.x() + ", " + cidade.z() + ") raio "
					+ cidade.raio()) + " " + tipo);
			mais(porAltura, altura(level, e) + " " + tipo);
			double px = e.getX() - (level.getSharedSpawnPos().getX() + 0.5);
			double pz = e.getZ() - (level.getSharedSpawnPos().getZ() + 0.5);
			double dp = Math.sqrt(px * px + pz * pz);
			mais(porFaixaDoPonto, (dp < 100 ? "0-100" : dp < 128 ? "100-128" : dp < 200 ? "128-200" : "200+") + " " + tipo);
		}
		JsonObject itensNoChao = new JsonObject();
		JsonObject quantidadeNoChao = new JsonObject();
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			String chave = BuiltInRegistries.ITEM.getKey(item.getItem().getItem()).toString();
			mais(itensNoChao, chave);
			quantidadeNoChao.addProperty(chave, (quantidadeNoChao.has(chave) ? quantidadeNoChao.get(chave).getAsInt() : 0) + item.getItem().getCount());
		}
		// os inimigos a menos de 100 blocos do ponto de nascer (os do Nether, os pesadelos, qualquer Enemy)
		BlockPos ponto = level.getSharedSpawnPos();
		int inimigosNoInicio = 0;
		JsonObject inimigosPorTipo = new JsonObject();
		for (Entity e : level.getEntities((Entity) null, new AABB(ponto).inflate(100, 400, 100), e -> e instanceof Enemy)) {
			double dx = e.getX() - (ponto.getX() + 0.5);
			double dz = e.getZ() - (ponto.getZ() + 0.5);
			if (dx * dx + dz * dz < ProtecaoDoInicio.RAIO_DO_INICIO * ProtecaoDoInicio.RAIO_DO_INICIO) {
				inimigosNoInicio++;
				mais(inimigosPorTipo, BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString());
			}
		}
		JsonObject o = new JsonObject();
		o.addProperty("nome", nome);
		o.addProperty("raio", raio);
		o.addProperty("jogador", String.format(Locale.ROOT, "%.1f %.1f %.1f", j.getX(), j.getY(), j.getZ()));
		o.addProperty("bioma_do_jogador", level.getBiome(j.blockPosition()).unwrapKey().map(k -> k.location().toString()).orElse("?"));
		o.addProperty("dia", level.getDayTime());
		o.addProperty("tipo_do_ermo", RegrasDoNether.ativo(level));
		o.addProperty("dificuldade", level.getDifficulty().getKey());
		o.add("por_tipo", porTipo);
		o.addProperty("do_nether", doNether);
		o.addProperty("marcados", marcados);
		o.add("marcados_por_tipo", marcadosPorTipo);
		o.add("outros_mobs", outros);
		o.add("por_bioma", porBioma);
		o.add("por_povoado", porPovoado);
		o.add("por_altura", porAltura);
		o.add("do_nether_por_distancia_do_ponto", porFaixaDoPonto);
		o.add("itens_no_chao", itensNoChao);
		// a revisão de 02/12/2026: o itens_no_chao conta as ENTIDADES (o jogo junta os itens iguais perto); esta conta os ITENS
		o.add("itens_no_chao_quantidade", quantidadeNoChao);
		o.addProperty("vida_do_jogador", j.getHealth());
		o.addProperty("persistentes", persistentes);
		o.addProperty("bebes", bebes);
		o.addProperty("zombified_piglin", zumbis);
		o.addProperty("zoglin", zoglins);
		o.addProperty("ponto_de_nascer", ponto.getX() + " " + ponto.getY() + " " + ponto.getZ());
		o.addProperty("inimigos_a_menos_de_100_do_ponto", inimigosNoInicio);
		o.add("inimigos_no_inicio_por_tipo", inimigosPorTipo);
		o.addProperty("bolha_ativa", ProtecaoDoInicio.de(level).ativa);
		o.addProperty("bolha_ate_o_dia", ProtecaoDoInicio.de(level).ateODia);
		Alvos alvos = RegrasDoNether.ativo(level) ? DiretorDoNether.alvosDe(level, j) : null;
		if (alvos != null) {
			JsonObject a = new JsonObject();
			for (Mob m : Mob.values()) {
				a.addProperty(m.name().toLowerCase(Locale.ROOT), alvos.de(m));
			}
			o.add("alvos_do_jogador", a);
		}
		JsonArray discos = new JsonArray();
		for (Povoado p : LugarDoNether.discosPerto(level, j.getBlockX(), j.getBlockZ())) {
			if (p.distancia(j.getX(), j.getZ()) < p.raio() + 2 * raio) {
				discos.add(p.tipo().name().toLowerCase(Locale.ROOT) + " (" + p.x() + ", " + p.z() + ") raio " + p.raio() + " a "
						+ Math.round(p.distancia(j.getX(), j.getZ())));
			}
		}
		o.add("povoados_perto", discos);
		o.addProperty("diretor", DiretorDoNether.estado(level));
		o.addProperty("inventario_espadas_de_madeira", j.getInventory().countItem(net.minecraft.world.item.Items.WOODEN_SWORD));
		o.addProperty("piglins_com_alvo_em_quem_chama", comAlvoEmQuemChama);
		o.add("equipamento_dos_piglins", equipamentoDosPiglins);
		o.add("inventario_dos_piglins", inventarioDosPiglins);
		JsonObject inventarioDeQuemChama = new JsonObject();
		for (int k = 0; k < j.getInventory().getContainerSize(); k++) {
			ItemStack it = j.getInventory().getItem(k);
			if (!it.isEmpty()) {
				inventarioDeQuemChama.addProperty(BuiltInRegistries.ITEM.getKey(it.getItem()).toString(),
						(inventarioDeQuemChama.has(BuiltInRegistries.ITEM.getKey(it.getItem()).toString())
								? inventarioDeQuemChama.get(BuiltInRegistries.ITEM.getKey(it.getItem()).toString()).getAsInt() : 0) + it.getCount());
			}
		}
		o.add("inventario_de_quem_chama", inventarioDeQuemChama);
		try {
			gravar(pasta(ctx.getSource(), nome).resolve("nether.json"), o);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] nether contagem: não deu para gravar: " + e));
			return 0;
		}
		return dizer(ctx, "[dd] nether contagem " + nome + ": " + porTipo + "; marcados " + marcados + "; do Nether " + doNether + "; zumbis "
				+ zumbis + "; zoglins " + zoglins + "; persistentes " + persistentes + "; bebês " + bebes + "; inimigos a < 100 do ponto "
				+ inimigosNoInicio + "; bolha " + ProtecaoDoInicio.de(level).ativa + "; alvos " + alvos + "; por altura " + porAltura
				+ "; piglins com o alvo em quem chama " + comAlvoEmQuemChama);
	}

	/** A altura do mob: "coberto" (um andar, um interior), "telhado" (a céu aberto, 4 ou mais acima do mais baixo em volta) ou "rua". */
	static String altura(ServerLevel level, Entity e) {
		BlockPos p = e.blockPosition();
		if (!level.canSeeSky(p)) {
			return "coberto";
		}
		int menor = Integer.MAX_VALUE;
		for (int[] d : new int[][] {{6, 0}, {-6, 0}, {0, 6}, {0, -6}, {4, 4}, {-4, 4}, {4, -4}, {-4, -4}}) {
			menor = Math.min(menor, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX() + d[0], p.getZ() + d[1]));
		}
		return p.getY() - menor >= 4 ? "telhado" : "rua";
	}

	// ---------------------------------------------------------------- encher, limpar, pausar
	static Mob mob(String tipo) {
		return switch (tipo) {
			case "piglin" -> Mob.PIGLIN;
			case "hoglin" -> Mob.HOGLIN;
			case "wither", "wither_skeleton" -> Mob.WITHER;
			case "ghast" -> Mob.GHAST;
			case "dragao", "dragao_deformado" -> Mob.DRAGAO;
			default -> null;
		};
	}

	static int encher(CommandContext<CommandSourceStack> ctx, int perto, int longe) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = j.serverLevel();
		Mob mob = mob(StringArgumentType.getString(ctx, "tipo"));
		if (mob == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] nether encher: tipo desconhecido (piglin, hoglin, wither, ghast, dragao)"));
			return 0;
		}
		int n = IntegerArgumentType.getInteger(ctx, "n");
		int a0 = Math.min(perto, longe);
		int a1 = Math.max(perto, longe);
		int postos = 0;
		for (int i = 0; i < 4 * n && postos < n; i++) {
			double a = level.random.nextDouble() * Math.PI * 2.0;
			double d = a0 + level.random.nextDouble() * (a1 - a0);
			int x = (int) Math.floor(j.getX() + Math.cos(a) * d);
			int z = (int) Math.floor(j.getZ() + Math.sin(a) * d);
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			if (mob == Mob.DRAGAO) {
				// o dragão no ar, como o diretor o põe (a especificação 08, 2.6)
				y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + com.devilsden.ruinas.nether.ParametrosDoNether.DRAGAO_ALTURA_MIN;
			}
			if (DiretorDoNether.criar(level, mob, new BlockPos(x, y, z), 0.0, 0.0, MobSpawnType.COMMAND) != null) {
				postos++;
			}
		}
		return dizer(ctx, "[dd] nether encher: " + postos + " de " + n + " " + mob.name().toLowerCase(Locale.ROOT) + " (a " + a0 + " a " + a1 + ")");
	}

	static int limpar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerLevel level = ctx.getSource().getPlayerOrException().serverLevel();
		int n = 0;
		for (net.minecraft.world.entity.Mob m : DiretorDoNether.vivos(level)) {
			if (!m.isRemoved()) {
				m.discard();
				n++;
			}
		}
		return dizer(ctx, "[dd] nether limpar: " + n + " marcados tirados");
	}

	static int pausar(CommandContext<CommandSourceStack> ctx, boolean pausa) {
		DiretorDoNether.pausado = pausa;
		return dizer(ctx, "[dd] nether pausar: o diretor " + (pausa ? "PAUSADO" : "ligado"));
	}

	// ---------------------------------------------------------------- o drop
	static int drops(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = j.serverLevel();
		int n = IntegerArgumentType.getInteger(ctx, "n");
		String nome = StringArgumentType.getString(ctx, "nome");
		JsonObject o = new JsonObject();
		o.addProperty("n", n);
		o.addProperty("bioma", level.getBiome(j.blockPosition()).unwrapKey().map(k -> k.location().toString()).orElse("?"));
		o.add("devils_den", rolar(level, j.position(), n));
		ServerLevel nether = level.getServer().getLevel(Level.NETHER);
		if (nether != null) {
			o.add("nether_real", rolar(nether, new Vec3(0.5, 64.0, 0.5), n));
		}
		try {
			gravar(pasta(ctx.getSource(), nome).resolve("drops.json"), o);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] nether drops: não deu para gravar: " + e));
			return 0;
		}
		return dizer(ctx, "[dd] nether drops " + nome + ": " + o);
	}

	static final List<String> CARNES = List.of("minecraft:porkchop", "minecraft:beef", "minecraft:mutton", "minecraft:chicken", "minecraft:rabbit");

	/** N rolagens da tabela do piglin com o contexto de morte (o piglin no lugar, o dano genérico), sem matar ninguém. */
	static JsonObject rolar(ServerLevel level, Vec3 onde, int n) {
		LootTable tabela = level.getServer().getLootData().getLootTable(EntityType.PIGLIN.getDefaultLootTable());
		Piglin piglin = EntityType.PIGLIN.create(level);
		piglin.moveTo(onde.x, onde.y, onde.z, 0.0F, 0.0F);
		Map<String, Integer> itens = new TreeMap<>();
		Map<String, Integer> rolagensCom = new TreeMap<>();
		int comCarne = 0;
		int vazias = 0;
		for (int i = 0; i < n; i++) {
			LootParams p = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, piglin).withParameter(LootContextParams.ORIGIN, onde)
					.withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic()).create(LootContextParamSets.ENTITY);
			List<ItemStack> saiu = new ArrayList<>(tabela.getRandomItems(p));
			boolean carne = false;
			java.util.Set<String> nesta = new java.util.TreeSet<>();
			saiu.removeIf(ItemStack::isEmpty);
			for (ItemStack s : saiu) {
				String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
				itens.merge(id, s.getCount(), Integer::sum);
				nesta.add(id);
				carne |= CARNES.contains(id);
			}
			for (String id : nesta) {
				rolagensCom.merge(id, 1, Integer::sum);
			}
			if (carne) {
				comCarne++;
			}
			if (saiu.isEmpty()) {
				vazias++;
			}
		}
		piglin.discard();
		JsonObject o = new JsonObject();
		o.addProperty("dimensao", level.dimension().location().toString());
		o.addProperty("rolagens", n);
		o.addProperty("rolagens_com_carne", comCarne);
		o.addProperty("rolagens_vazias", vazias);
		JsonObject it = new JsonObject();
		itens.forEach(it::addProperty);
		o.add("itens", it);
		JsonObject rc = new JsonObject();
		rolagensCom.forEach(rc::addProperty);
		o.add("rolagens_com_o_item", rc);
		JsonObject prop = new JsonObject();
		for (String c : CARNES) {
			prop.addProperty(c, comCarne == 0 ? 0.0 : 100.0 * rolagensCom.getOrDefault(c, 0) / comCarne);
		}
		o.add("carne_por_tipo_pct", prop);
		o.addProperty("obsidiana", itens.getOrDefault("minecraft:obsidian", 0) + itens.getOrDefault("minecraft:crying_obsidian", 0));
		return o;
	}

	/** N piglins postos e mortos de verdade: o que caiu no chão (a tabela, o equipamento e o inventário). */
	static int mortes(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = j.serverLevel();
		int n = IntegerArgumentType.getInteger(ctx, "n");
		String nome = StringArgumentType.getString(ctx, "nome");
		BlockPos pes = BlockPos.containing(j.getX() + 3, j.getY(), j.getZ());
		AABB caixa = new AABB(pes).inflate(6.0);
		for (ItemEntity antes : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			antes.discard();
		}
		Map<String, Integer> itens = new TreeMap<>();
		int mortos = 0;
		int comCarne = 0;
		for (int i = 0; i < n; i++) {
			net.minecraft.world.entity.Mob m = DiretorDoNether.criar(level, Mob.PIGLIN, pes, 0.0, 0.0, MobSpawnType.COMMAND);
			if (m == null) {
				continue;
			}
			m.kill();
			mortos++;
			boolean carne = false;
			for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
				String id = BuiltInRegistries.ITEM.getKey(item.getItem().getItem()).toString();
				itens.merge(id, item.getItem().getCount(), Integer::sum);
				carne |= CARNES.contains(id);
				item.discard();
			}
			if (carne) {
				comCarne++;
			}
			m.discard();
		}
		JsonObject o = new JsonObject();
		o.addProperty("pedidos", n);
		o.addProperty("mortos", mortos);
		o.addProperty("mortes_com_carne", comCarne);
		o.addProperty("bioma", level.getBiome(pes).unwrapKey().map(k -> k.location().toString()).orElse("?"));
		JsonObject it = new JsonObject();
		itens.forEach(it::addProperty);
		o.add("itens", it);
		o.addProperty("obsidiana", itens.getOrDefault("minecraft:obsidian", 0) + itens.getOrDefault("minecraft:crying_obsidian", 0));
		try {
			gravar(pasta(ctx.getSource(), nome).resolve("mortes.json"), o);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] nether mortes: não deu para gravar: " + e));
			return 0;
		}
		return dizer(ctx, "[dd] nether mortes " + nome + ": " + o);
	}

	// ---------------------------------------------------------------- o fogo do ghast
	/**
	 * O fogo e os blocos num cubo de RAIO em volta de quem chama: saida/NOME/fogo.json com o fogo (fire e soul_fire) e os blocos que não são
	 * ar. Rodado antes e depois das bolas de fogo: a diferença dos blocos é o que a explosão quebrou.
	 */
	static int fogo(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = j.serverLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		int fogo = 0;
		int blocos = 0;
		BlockPos c = j.blockPosition();
		for (BlockPos p : BlockPos.betweenClosed(c.offset(-raio, -raio, -raio), c.offset(raio, raio, raio))) {
			net.minecraft.world.level.block.state.BlockState b = level.getBlockState(p);
			if (b.is(net.minecraft.tags.BlockTags.FIRE)) {
				fogo++;
			}
			if (!b.isAir()) {
				blocos++;
			}
		}
		JsonObject o = new JsonObject();
		o.addProperty("raio", raio);
		o.addProperty("centro", c.getX() + " " + c.getY() + " " + c.getZ());
		o.addProperty("fogo", fogo);
		o.addProperty("blocos_nao_ar", blocos);
		o.addProperty("mob_griefing", level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING));
		o.addProperty("tipo_do_ermo", RegrasDoNether.ativo(level));
		try {
			gravar(pasta(ctx.getSource(), nome).resolve("fogo.json"), o);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] nether fogo: não deu para gravar: " + e));
			return 0;
		}
		return dizer(ctx, "[dd] nether fogo " + nome + ": " + o);
	}

	// ---------------------------------------------------------------- ir longe das cidades
	static int irLonge(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = j.serverLevel();
		String bioma = StringArgumentType.getString(ctx, "bioma");
		int dist = IntegerArgumentType.getInteger(ctx, "dist");
		PopulacaoDoNether.Biomas biomas = LugarDoNether.biomas(level);
		boolean borda = bioma.equals("vulcao_borda");
		ResourceLocation alvo = borda ? null : new ResourceLocation(bioma.contains(":") ? bioma : "devilsden_terra:" + bioma);
		int x0 = j.getBlockX();
		int z0 = j.getBlockZ();
		for (int anel = 0; anel <= 12000; anel += 64) {
			int passos = Math.max(1, (int) (2 * Math.PI * anel / 64));
			for (int k = 0; k < passos; k++) {
				double a = 2 * Math.PI * k / passos;
				int x = x0 + (int) Math.round(Math.cos(a) * anel);
				int z = z0 + (int) Math.round(Math.sin(a) * anel);
				boolean serve;
				if (borda) {
					serve = biomas.em(x, z) != PopulacaoDoNether.Bioma.VULCAO && (biomas.em(x + 16, z) == PopulacaoDoNether.Bioma.VULCAO
							|| biomas.em(x - 16, z) == PopulacaoDoNether.Bioma.VULCAO || biomas.em(x, z + 16) == PopulacaoDoNether.Bioma.VULCAO
							|| biomas.em(x, z - 16) == PopulacaoDoNether.Bioma.VULCAO);
				} else {
					// o miolo do bioma (a 1ª rodada, 02/12/2026: sem isto, o ponto mais perto caía na borda e o círculo de 128 pegava pouco do
					// bioma): o ponto e as 4 amostras a 96 blocos (N, S, L, O) no bioma
					serve = true;
					for (int[] d : new int[][] {{0, 0}, {96, 0}, {-96, 0}, {0, 96}, {0, -96}}) {
						serve &= LugarDoNether.bioma(level, x + d[0], z + d[1]).unwrapKey().map(key -> key.location().equals(alvo)).orElse(false);
					}
				}
				if (!serve) {
					continue;
				}
				boolean longe = true;
				for (Povoado p : LugarDoNether.discosPerto(level, x, z)) {
					if (PopulacaoDoNether.cheio(p.tipo()) > 0 && p.distancia(x, z) < p.raio() + dist) {
						longe = false;
						break;
					}
				}
				if (!longe) {
					continue;
				}
				int topo = level.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15);
				j.teleportTo(level, x + 0.5, topo + 1, z + 0.5, j.getYRot(), 0.0F);
				return dizer(ctx, "[dd] nether ir_longe " + bioma + ": em (" + x + ", " + (topo + 1) + ", " + z + "), a " + anel + " de onde estava");
			}
		}
		ctx.getSource().sendFailure(Component.literal("[dd] nether ir_longe: nenhum " + bioma + " a " + dist + " das cidades até 12.000 blocos"));
		return 0;
	}
}
