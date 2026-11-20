package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Construcao;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.devilsden.ruinas.loot.Vasculhar;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Os comandos do loot (M3d; a Alpha jogável, a frente L0, 19/11/2026), debaixo de {@code /dd}:
 * <pre>
 * /dd loot TABELA VEZES NOME        sorteia a tabela VEZES vezes (TABELA: "todas", as da TabelasDoLoot; ou o caminho, chests/comida_t0,
 *                                   vasculhar/lixo...; ou só a categoria de hoje, casa): em saida/NOME/loot.json, em quantos guardados cada
 *                                   item aparece, quantos vêm, os pontos de comida por guardado, a chance de arma, de armadura e de escudo,
 *                                   o máximo de pilhas e o fogo nas espadas de ferro
 * /dd loot censo RAIO NOME          o censo do MUNDO (a L0): chunk a chunk, gerando o que faltar (até 40 ms por tique), os baús, os baús com
 *                                   armadilha e os barris do jogo (a meta é 0), os guardados por tipo (com tabela e sem), os veículos (com
 *                                   tabela e sem), os vasculháveis (a tag devilsden_ruinas:vasculhaveis) e os lugares já vasculhados; em
 *                                   saida/NOME/censo.csv (um chunk por linha), censo_baus.csv, censo.json e PRONTO
 * /dd loot vasculhar CHANCE TABELA  vasculha o bloco que o jogador olha (até 6 blocos), como o clique (CHANCE em %; TABELA: o papel, comida, ou
 *                                   o caminho, vasculhar/lixo): a prova do Vasculhar no jogo
 * /dd loot chunk 1 X                diz se o chunk do último vasculhar está carregado (a prova do sair e voltar)
 * /dd loot conferir 1 NOME          confere no jogo rodando que as receitas e os avanços do baú sumiram e que o baú bônus é o no_op
 * /dd baus RAIO NOME                os guardados dos prédios a até RAIO blocos, pelo desenho (sem gerar terreno), em
 *                                   saida/NOME/baus.json: por tipo de prédio, quantos têm, quantos guardados, quantos saqueados
 * /dd ir_bau TIPO INDICE PITCH      a câmera na frente do guardado do prédio (o mais baixo), olhando para ele; procura
 *                                   a 1,5 km, depois a 4 e a 8
 * /dd abrir_bau                     abre o guardado do último ir_bau (o jogo sorteia o loot na primeira vez)
 * /dd fechar                        fecha a tela aberta
 * </pre>
 * O censo, o vasculhar, o chunk e o conferir passam pelo registro de hoje do {@code /dd loot TABELA VEZES NOME} (a TABELA é a palavra do
 * comando; o VEZES, o número): o registro do dev é da reserva e do integrador.
 */
final class ComandosLoot {
	/** O guardado do último ir_bau. */
	private static BlockPos ultimo;
	/** O lugar do último vasculhar do dev. */
	private static BlockPos ultimoVasculhado;

	private ComandosLoot() {
	}

	/** Todas as tabelas do loot da Alpha, na ordem da lista (a TabelasDoLoot). */
	private static List<ResourceLocation> tabelas() {
		return new ArrayList<>(TabelasDoLoot.todas().keySet());
	}

	/** O id pedido: "casa" é a categoria de hoje (chests/casa); com a barra, o caminho nas Ruínas. */
	private static ResourceLocation idPedido(String pedida, String semBarra) {
		return pedida.contains(":") ? new ResourceLocation(pedida)
				: new ResourceLocation(DevilsDenRuinas.MOD_ID, pedida.contains("/") ? pedida : semBarra + pedida);
	}

	static int loot(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		String pedida = StringArgumentType.getString(ctx, "categoria");
		switch (pedida) {
			case "censo":
				return censo(ctx);
			case "vasculhar":
				return vasculhar(ctx);
			case "chunk":
				return chunk(ctx);
			case "conferir":
				return conferir(ctx);
			default:
				break;
		}
		ServerLevel level = ctx.getSource().getLevel();
		int vezes = IntegerArgumentType.getInteger(ctx, "vezes");
		String nome = StringArgumentType.getString(ctx, "nome");
		List<ResourceLocation> pedidas = pedida.equals("todas") ? tabelas() : List.of(idPedido(pedida, "chests/"));
		Map<String, Object> json = new LinkedHashMap<>();
		StringBuilder resumo = new StringBuilder();
		for (ResourceLocation id : pedidas) {
			LootTable tabela = level.getServer().getLootData().getLootTable(id);
			if (tabela == LootTable.EMPTY) {
				ctx.getSource().sendFailure(Component.literal("[dd] não há a tabela " + id));
				return 0;
			}
			Map<String, int[]> itens = new TreeMap<>();
			int pilhas = 0;
			int vazios = 0;
			int maisPilhas = 0;
			int comArma = 0;
			int comArmadura = 0;
			int comEscudo = 0;
			int espadasDeFerro = 0;
			int deFogo = 0;
			double pontos = 0;
			for (int i = 0; i < vezes; i++) {
				LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST);
				Set<String> neste = new HashSet<>();
				List<ItemStack> saiu = tabela.getRandomItems(params);
				vazios += saiu.isEmpty() ? 1 : 0;
				maisPilhas = Math.max(maisPilhas, saiu.size());
				boolean arma = false;
				boolean armadura = false;
				boolean escudo = false;
				for (ItemStack pilha : saiu) {
					String item = BuiltInRegistries.ITEM.getKey(pilha.getItem()).getPath();
					if (pilha.getItem() == Items.POTION) {
						item = "potion:" + BuiltInRegistries.POTION.getKey(PotionUtils.getPotion(pilha)).getPath();
					}
					int[] conta = itens.computeIfAbsent(item, k -> new int[2]);
					conta[1] += pilha.getCount();
					if (neste.add(item)) {
						conta[0]++;
					}
					pilhas++;
					FoodProperties comida = pilha.getItem().getFoodProperties();
					if (comida != null) {
						pontos += pilha.getCount() * (comida.getNutrition() + comida.getNutrition() * comida.getSaturationModifier() * 2.0);
					}
					arma |= pilha.getItem() instanceof SwordItem;
					armadura |= pilha.getItem() instanceof ArmorItem;
					escudo |= pilha.getItem() == Items.SHIELD;
					if (pilha.getItem() == Items.IRON_SWORD) {
						espadasDeFerro++;
						deFogo += EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FIRE_ASPECT, pilha) > 0 ? 1 : 0;
					}
				}
				comArma += arma ? 1 : 0;
				comArmadura += armadura ? 1 : 0;
				comEscudo += escudo ? 1 : 0;
			}
			Map<String, Object> porItem = new LinkedHashMap<>();
			itens.entrySet().stream().sorted((a, b) -> b.getValue()[0] - a.getValue()[0]).forEach(e -> porItem.put(e.getKey(),
					Map.of("em_quantos_por_cento", Math.round(1000.0 * e.getValue()[0] / vezes) / 10.0, "total", e.getValue()[1])));
			Map<String, Object> dela = new LinkedHashMap<>();
			dela.put("guardados_sorteados", vezes);
			dela.put("pilhas_por_guardado", Math.round(100.0 * pilhas / vezes) / 100.0);
			dela.put("pilhas_no_maximo", maisPilhas);
			dela.put("menor_conteiner", TabelasDoLoot.menor(id));
			dela.put("vazios", vazios);
			dela.put("pontos_de_comida_por_guardado", Math.round(100.0 * pontos / vezes) / 100.0);
			dela.put("com_arma_por_cento", Math.round(1000.0 * comArma / vezes) / 10.0);
			dela.put("com_armadura_por_cento", Math.round(1000.0 * comArmadura / vezes) / 10.0);
			dela.put("com_escudo_por_cento", Math.round(1000.0 * comEscudo / vezes) / 10.0);
			dela.put("espadas_de_ferro", espadasDeFerro);
			dela.put("de_fogo", deFogo);
			dela.put("itens", porItem);
			json.put(id.toString(), dela);
			resumo.append(String.format(Locale.ROOT, " %s: %.1f pontos, arma %.0f%%, armadura %.0f%%, até %d pilhas (menor %d);", id.getPath(),
					pontos / vezes, 100.0 * comArma / vezes, 100.0 * comArmadura / vezes, maisPilhas, TabelasDoLoot.menor(id)));
		}
		if (!gravar(ctx, nome, "loot.json", json)) {
			return 0;
		}
		String texto = "[dd] loot '" + nome + "' (" + vezes + " sorteios cada):" + resumo;
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O vasculhar do dev: o bloco que o jogador olha, como o clique. */
	private static int vasculhar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		double chance = IntegerArgumentType.getInteger(ctx, "vezes") / 100.0;
		ResourceLocation tabela = idPedido(StringArgumentType.getString(ctx, "nome"), "vasculhar/");
		HitResult mira = jogador.pick(6.0, 0.0F, false);
		if (!(mira instanceof BlockHitResult bloco) || mira.getType() != HitResult.Type.BLOCK) {
			ctx.getSource().sendFailure(Component.literal("[dd] vasculhar: o jogador não olha para um bloco"));
			return 0;
		}
		ServerLevel level = jogador.serverLevel();
		BlockPos pos = bloco.getBlockPos();
		ultimoVasculhado = pos;
		Vasculhar.Resultado r = Vasculhar.vasculhar(level, pos, jogador, bloco.getDirection(), tabela, chance, null);
		String texto = String.format(Locale.ROOT, "[dd] vasculhar %s em (%d, %d, %d) com %s: %s; marcas no chunk %d", level.getBlockState(pos)
				.getBlock().getDescriptionId(), pos.getX(), pos.getY(), pos.getZ(), tabela, r, Vasculhar.marcas(level.getChunk(pos)).size());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O chunk do último vasculhar está carregado? */
	private static int chunk(CommandContext<CommandSourceStack> ctx) {
		if (ultimoVasculhado == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] chunk: use antes o loot vasculhar"));
			return 0;
		}
		ServerLevel level = ctx.getSource().getLevel();
		boolean carregado = level.getChunkSource().hasChunk(ultimoVasculhado.getX() >> 4, ultimoVasculhado.getZ() >> 4);
		String texto = "[dd] chunk do vasculhar " + ultimoVasculhado.toShortString() + ": " + (carregado ? "carregado" : "descarregado");
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** As receitas e os avanços do baú sumiram? O baú bônus é o no_op? (No jogo rodando: a prova de que a condição falsa pegou.) */
	private static int conferir(CommandContext<CommandSourceStack> ctx) {
		MinecraftServer servidor = ctx.getSource().getServer();
		Map<String, Object> json = new LinkedHashMap<>();
		StringBuilder resumo = new StringBuilder();
		for (String r : List.of("chest", "barrel", "trapped_chest")) {
			boolean existe = servidor.getRecipeManager().byKey(new ResourceLocation("minecraft", r)).isPresent();
			json.put("receita_" + r, existe);
			resumo.append(" receita ").append(r).append(existe ? " EXISTE;" : " fora;");
		}
		for (String a : List.of("recipes/decorations/chest", "recipes/decorations/barrel", "recipes/redstone/trapped_chest")) {
			boolean existe = servidor.getAdvancements().getAdvancement(new ResourceLocation("minecraft", a)) != null;
			json.put("avanco_" + a, existe);
			resumo.append(" avanço ").append(a).append(existe ? " EXISTE;" : " fora;");
		}
		ConfiguredFeature<?, ?> bonus = servidor.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE)
				.get(new ResourceLocation("minecraft", "bonus_chest"));
		boolean noOp = bonus != null && bonus.feature() == Feature.NO_OP;
		json.put("bau_bonus_no_op", noOp);
		resumo.append(" o baú bônus ").append(noOp ? "é o no_op" : "NÃO é o no_op");
		if (!gravar(ctx, StringArgumentType.getString(ctx, "nome"), "conferir.json", json)) {
			return 0;
		}
		String texto = "[dd] loot conferir:" + resumo;
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	static int baus(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		// por tipo: prédios, prédios com guardado, guardados, saqueados, barris
		Map<String, int[]> porTipo = new TreeMap<>();
		Set<Predio> vistos = new HashSet<>();
		for (Planta planta : rodovias.plantasPerto(px - raio, pz - raio, px + raio, pz + raio)) {
			for (Predio p : planta.predios()) {
				if (Math.hypot((p.x0() + p.x1()) / 2.0 - px, (p.z0() + p.z1()) / 2.0 - pz) > raio || !vistos.add(p)
						|| Arquiteto.categoriaDoLoot(p.tipo()) == null) {
					continue;
				}
				Volume v = rodovias.volume(p, planta.explosoes());
				int[] conta = porTipo.computeIfAbsent(p.tipo().name().toLowerCase(Locale.ROOT), k -> new int[5]);
				conta[0]++;
				int aqui = 0;
				for (int y = 0; y < v.altura; y++) {
					for (int z = 0; z < v.profundidade; z++) {
						for (int x = 0; x < v.largura; x++) {
							Peca peca = v.em(x, y, z);
							if (peca != Peca.BAU && peca != Peca.BARRIL && peca != Peca.BARRIL_DEITADO) {
								continue;
							}
							aqui++;
							conta[2]++;
							conta[3] += Construcao.saqueado(p, new BlockPos(p.x0() + x, p.piso() + y, p.z0() + z)) ? 1 : 0;
							conta[4] += peca == Peca.BAU ? 0 : 1;
						}
					}
				}
				conta[1] += aqui > 0 ? 1 : 0;
			}
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", px, "z", pz));
		json.put("raio", raio);
		int predios = 0;
		int guardados = 0;
		int saqueados = 0;
		Map<String, Object> tipos = new LinkedHashMap<>();
		for (Map.Entry<String, int[]> e : porTipo.entrySet()) {
			int[] c = e.getValue();
			tipos.put(e.getKey(), Map.of("predios", c[0], "com_guardado", c[1], "guardados", c[2], "saqueados", c[3], "barris", c[4]));
			predios += c[0];
			guardados += c[2];
			saqueados += c[3];
		}
		json.put("por_tipo", tipos);
		if (!gravar(ctx, nome, "baus.json", json)) {
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] baus '%s': %d prédios a até %d blocos, %d guardados (%d saqueados)", nome, predios, raio,
				guardados, saqueados);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	static int irBau(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		Predio.Tipo tipo;
		try {
			tipo = Predio.Tipo.valueOf(StringArgumentType.getString(ctx, "tipo").toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] tipo desconhecido"));
			return 0;
		}
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		// os prédios do tipo, do mais perto ao mais longe, que tenham guardado
		List<Object[]> achados = new ArrayList<>();
		// a busca cresce como a do ir_predio (⛑ 06/10/2026: a 4 km do posto não havia galpão com guardado)
		for (int busca : new int[] {1500, 4000, 8000}) {
			achados.clear();
			Set<Predio> vistos = new HashSet<>();
			for (Planta planta : rodovias.plantasPerto(px - busca, pz - busca, px + busca, pz + busca)) {
				for (Predio p : planta.predios()) {
					if (p.tipo() != tipo || !vistos.add(p)) {
						continue;
					}
					Volume v = rodovias.volume(p, planta.explosoes());
					int[] bau = maisBaixo(v);
					if (bau != null) {
						achados.add(new Object[] {p, bau, Math.hypot((p.x0() + p.x1()) / 2.0 - px, (p.z0() + p.z1()) / 2.0 - pz), v});
					}
				}
			}
			if (achados.size() > indice) {
				break;
			}
		}
		achados.sort((a, b) -> Double.compare((Double) a[2], (Double) b[2]));
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " " + tipo + " com guardado a até 8 km";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Predio p = (Predio) achados.get(indice)[0];
		int[] bau = (int[]) achados.get(indice)[1];
		Volume v = (Volume) achados.get(indice)[3];
		BlockPos onde = new BlockPos(p.x0() + bau[0], p.piso() + bau[1], p.z0() + bau[2]);
		ultimo = onde;
		// 2 blocos na frente do guardado (para onde a tampa abre), olhando para ele, de cima
		int rumo = v.rumo(bau[0], bau[1], bau[2]);
		int[][] passo = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
		double cx = onde.getX() + 0.5 + passo[rumo][0] * 2.2;
		double cz = onde.getZ() + 0.5 + passo[rumo][1] * 2.2;
		float yaw = (float) Math.toDegrees(Math.atan2(-(onde.getX() + 0.5 - cx), onde.getZ() + 0.5 - cz));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), cx, onde.getY() + 0.2, cz, yaw, FloatArgumentType.getFloat(ctx, "pitch"));
		Peca peca = v.em(bau[0], bau[1], bau[2]);
		String texto = String.format(Locale.ROOT, "[dd] %s %d: %s em (%d, %d, %d), loot %s%s", tipo, indice, peca.name().toLowerCase(Locale.ROOT),
				onde.getX(), onde.getY(), onde.getZ(), Arquiteto.categoriaDoLoot(tipo), Construcao.saqueado(p, onde) ? " (saqueado: vazio)" : "");
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O guardado mais baixo do prédio (x, y, z no lote), ou null. */
	private static int[] maisBaixo(Volume v) {
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					Peca peca = v.em(x, y, z);
					if (peca == Peca.BAU || peca == Peca.BARRIL || peca == Peca.BARRIL_DEITADO) {
						return new int[] {x, y, z};
					}
				}
			}
		}
		return null;
	}

	static int abrirBau(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		if (ultimo == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] use antes o ir_bau"));
			return 0;
		}
		BlockEntity be = jogador.serverLevel().getBlockEntity(ultimo);
		if (!(be instanceof MenuProvider menu)) {
			ctx.getSource().sendFailure(Component.literal("[dd] não há guardado em " + ultimo.toShortString()));
			return 0;
		}
		jogador.openMenu(menu);
		String texto = "[dd] abriu o guardado em " + ultimo.toShortString();
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	static int fechar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ctx.getSource().getPlayerOrException().closeContainer();
		return 1;
	}

	// --------------------------------------------------------------------------------------------- o censo do mundo (a L0 da Alpha)
	/** Os blocos que se vasculham (a decoração, o Carros e as Ruínas os põem na tag; a L1, a L2 e a L3). */
	static final TagKey<Block> VASCULHAVEIS = TagKey.create(Registries.BLOCK, new ResourceLocation(DevilsDenRuinas.MOD_ID, "vasculhaveis"));

	private static int censo(CommandContext<CommandSourceStack> ctx) {
		if (Censo.atual != null) {
			ctx.getSource().sendFailure(Component.literal("[dd] já há um censo em andamento: " + Censo.atual.nome));
			return 0;
		}
		int raio = IntegerArgumentType.getInteger(ctx, "vezes");
		String nome = StringArgumentType.getString(ctx, "nome");
		Censo censo = new Censo(ctx.getSource(), BlockPos.containing(ctx.getSource().getPosition()), raio, nome);
		try {
			Files.createDirectories(censo.pasta);
			Files.deleteIfExists(censo.pasta.resolve("PRONTO"));
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] censo: não deu para criar a pasta: " + e));
			return 0;
		}
		// o tique do censo se liga na primeira vez (o registro do dev é da reserva; o evento aceita ouvinte a qualquer hora)
		if (!Censo.ligado) {
			ServerTickEvents.END_SERVER_TICK.register(s -> Censo.tick());
			Censo.ligado = true;
		}
		Censo.atual = censo;
		String texto = String.format(Locale.ROOT, "[dd] censo '%s': %dx%d chunks a partir de (%d, %d)", nome, censo.lado, censo.lado, censo.cx0 << 4,
				censo.cz0 << 4);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** A ficha guarda uma tabela de loot em qualquer profundidade (a etiqueta LootTable, como o jogo grava: o contrato com a L2)? */
	static boolean temTabela(CompoundTag tag) {
		if (tag.contains(RandomizableContainerBlockEntity.LOOT_TABLE_TAG, Tag.TAG_STRING)) {
			return true;
		}
		for (String chave : tag.getAllKeys()) {
			Tag dentro = tag.get(chave);
			if (dentro instanceof CompoundTag c && temTabela(c)) {
				return true;
			}
			if (dentro instanceof ListTag lista && lista.getElementType() == Tag.TAG_COMPOUND) {
				for (int i = 0; i < lista.size(); i++) {
					if (temTabela(lista.getCompound(i))) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/** O censo em andamento: chunk a chunk, até 40 ms por tique (como o /dd mapa). */
	static final class Censo {
		private static final long ORCAMENTO_NS = 40_000_000L;
		static Censo atual;
		static boolean ligado;

		final ServerLevel level;
		final CommandSourceStack fonte;
		final String nome;
		final Path pasta;
		final int cx0;
		final int cz0;
		final int lado;
		final long inicio = System.currentTimeMillis();
		final StringBuilder csv = new StringBuilder(
				"cx,cz,baus,baus_com_armadilha,barris,guardados_com_tabela,guardados_sem_tabela,veiculos,veiculos_com_tabela,vasculhaveis,vasculhados\n");
		final StringBuilder baus = new StringBuilder("x,y,z,bloco,tabela\n");
		/** Por tipo de ficha (os contêineres que não são do jogo): com tabela, sem tabela. */
		final Map<String, int[]> guardados = new TreeMap<>();
		final long[] total = new long[9];
		int proximo;

		Censo(CommandSourceStack fonte, BlockPos centro, int raio, String nome) {
			this.level = fonte.getLevel();
			this.fonte = fonte;
			this.nome = nome;
			this.pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			this.lado = Math.max(1, (2 * raio) >> 4);
			this.cx0 = (centro.getX() >> 4) - this.lado / 2;
			this.cz0 = (centro.getZ() >> 4) - this.lado / 2;
		}

		static void tick() {
			if (atual == null) {
				return;
			}
			try {
				if (atual.avancar()) {
					atual = null;
				}
			} catch (Exception e) {
				DevilsDenDev.LOGGER.error("[censo] falhou", e);
				atual.fonte.sendFailure(Component.literal("[dd] censo falhou: " + e));
				atual = null;
			}
		}

		private boolean avancar() throws IOException {
			int n = this.lado * this.lado;
			long limite = System.nanoTime() + ORCAMENTO_NS;
			while (this.proximo < n && System.nanoTime() < limite) {
				this.contar(this.cx0 + this.proximo % this.lado, this.cz0 + this.proximo / this.lado);
				this.proximo++;
			}
			if (this.proximo < n) {
				return false;
			}
			this.concluir();
			return true;
		}

		private void contar(int cx, int cz) {
			LevelChunk chunk = this.level.getChunk(cx, cz);
			// 0 baús, 1 com armadilha, 2 barris, 3 guardados com tabela, 4 sem, 5 veículos, 6 veículos com tabela, 7 vasculháveis, 8 vasculhados
			long[] c = new long[9];
			for (BlockEntity be : chunk.getBlockEntities().values()) {
				BlockState estado = be.getBlockState();
				ResourceLocation tipo = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType());
				boolean comTabela = temTabela(be.saveWithoutMetadata());
				if (estado.getBlock() instanceof ChestBlock || estado.getBlock() instanceof BarrelBlock) {
					int qual = estado.getBlock() instanceof BarrelBlock ? 2 : estado.is(Blocks.TRAPPED_CHEST) ? 1 : 0;
					c[qual]++;
					BlockPos p = be.getBlockPos();
					String tabela = be.saveWithoutMetadata().getString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG);
					this.baus.append(String.format(Locale.ROOT, "%d,%d,%d,%s,%s%n", p.getX(), p.getY(), p.getZ(),
							BuiltInRegistries.BLOCK.getKey(estado.getBlock()), tabela));
				} else if (tipo != null && tipo.getNamespace().equals("devilsden_carros") && tipo.getPath().equals("carro")) {
					c[5]++;
					c[6] += comTabela ? 1 : 0;
				} else if (be instanceof RandomizableContainerBlockEntity || comTabela) {
					int[] g = this.guardados.computeIfAbsent(String.valueOf(tipo), k -> new int[2]);
					g[comTabela ? 0 : 1]++;
					c[comTabela ? 3 : 4]++;
				}
			}
			LevelChunkSection[] secoes = chunk.getSections();
			for (LevelChunkSection secao : secoes) {
				if (secao.hasOnlyAir() || !secao.maybeHas(s -> s.is(VASCULHAVEIS))) {
					continue;
				}
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						for (int x = 0; x < 16; x++) {
							c[7] += secao.getBlockState(x, y, z).is(VASCULHAVEIS) ? 1 : 0;
						}
					}
				}
			}
			c[8] = Vasculhar.marcas(chunk).size();
			this.csv.append(cx).append(',').append(cz);
			for (int i = 0; i < c.length; i++) {
				this.csv.append(',').append(c[i]);
				this.total[i] += c[i];
			}
			this.csv.append('\n');
		}

		private void concluir() throws IOException {
			Files.writeString(this.pasta.resolve("censo.csv"), this.csv, StandardCharsets.UTF_8);
			Files.writeString(this.pasta.resolve("censo_baus.csv"), this.baus, StandardCharsets.UTF_8);
			Map<String, Object> json = new LinkedHashMap<>();
			json.put("chunks", this.lado * this.lado);
			json.put("de", Map.of("x", this.cx0 << 4, "z", this.cz0 << 4));
			json.put("baus_do_jogo", this.total[0]);
			json.put("baus_com_armadilha", this.total[1]);
			json.put("barris", this.total[2]);
			json.put("guardados_com_tabela", this.total[3]);
			json.put("guardados_sem_tabela", this.total[4]);
			Map<String, Object> porTipo = new LinkedHashMap<>();
			this.guardados.forEach((k, v) -> porTipo.put(k, Map.of("com_tabela", v[0], "sem_tabela", v[1])));
			json.put("guardados_por_tipo", porTipo);
			json.put("veiculos", this.total[5]);
			json.put("veiculos_com_tabela", this.total[6]);
			json.put("vasculhaveis", this.total[7]);
			json.put("vasculhados", this.total[8]);
			json.put("segundos", (System.currentTimeMillis() - this.inicio) / 1000.0);
			Files.writeString(this.pasta.resolve("censo.json"), new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
			Files.writeString(this.pasta.resolve("PRONTO"), "ok");
			String texto = String.format(Locale.ROOT,
					"[dd] censo '%s': %d chunks; baús do jogo %d, com armadilha %d, barris %d; guardados com tabela %d, sem %d; veículos %d (com tabela"
							+ " %d); vasculháveis %d, vasculhados %d; %.0f s",
					this.nome, this.lado * this.lado, this.total[0], this.total[1], this.total[2], this.total[3], this.total[4], this.total[5],
					this.total[6], this.total[7], this.total[8], (System.currentTimeMillis() - this.inicio) / 1000.0);
			DevilsDenDev.LOGGER.info(texto);
			this.fonte.sendSuccess(() -> Component.literal(texto), false);
		}
	}

	private static boolean gravar(CommandContext<CommandSourceStack> ctx, String nome, String arquivo, Object json) {
		try {
			Path pasta = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve(arquivo), new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
			return true;
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return false;
		}
	}
}
