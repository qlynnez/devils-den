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
import java.util.TreeSet;

import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Construcao;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * Os comandos do loot (M3d), debaixo de {@code /dd}:
 * <pre>
 * /dd loot CATEGORIA VEZES NOME     sorteia a tabela (ou "todas") VEZES vezes: em saida/NOME/loot.json, em quantos
 *                                   guardados cada item aparece e quantos vêm no total
 * /dd baus RAIO NOME                os guardados dos prédios a até RAIO blocos, pelo desenho (sem gerar terreno), em
 *                                   saida/NOME/baus.json: por tipo de prédio, quantos têm, quantos guardados, quantos saqueados
 * /dd ir_bau TIPO INDICE PITCH      a câmera na frente do guardado do prédio (o mais baixo), olhando para ele; procura
 *                                   a 1,5 km, depois a 4 e a 8
 * /dd abrir_bau                     abre o guardado do último ir_bau (o jogo sorteia o loot na primeira vez)
 * /dd fechar                        fecha a tela aberta
 * </pre>
 */
final class ComandosLoot {
	/** O guardado do último ir_bau. */
	private static BlockPos ultimo;

	private ComandosLoot() {
	}

	/** As categorias de loot de todos os tipos de prédio, em ordem. */
	private static List<String> categorias() {
		Set<String> todas = new TreeSet<>();
		for (Predio.Tipo tipo : Predio.Tipo.values()) {
			String c = Arquiteto.categoriaDoLoot(tipo);
			if (c != null) {
				todas.add(c);
			}
		}
		return new ArrayList<>(todas);
	}

	static int loot(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		String pedida = StringArgumentType.getString(ctx, "categoria");
		int vezes = IntegerArgumentType.getInteger(ctx, "vezes");
		String nome = StringArgumentType.getString(ctx, "nome");
		List<String> categorias = pedida.equals("todas") ? categorias() : List.of(pedida);
		Map<String, Object> json = new LinkedHashMap<>();
		StringBuilder resumo = new StringBuilder();
		for (String categoria : categorias) {
			LootTable tabela = level.getServer().getLootData().getLootTable(new ResourceLocation(DevilsDenRuinas.MOD_ID, "chests/" + categoria));
			if (tabela == LootTable.EMPTY) {
				ctx.getSource().sendFailure(Component.literal("[dd] não há a tabela chests/" + categoria));
				return 0;
			}
			Map<String, int[]> itens = new TreeMap<>();
			int pilhas = 0;
			int vazios = 0;
			for (int i = 0; i < vezes; i++) {
				LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST);
				Set<String> neste = new HashSet<>();
				List<ItemStack> saiu = tabela.getRandomItems(params);
				vazios += saiu.isEmpty() ? 1 : 0;
				for (ItemStack pilha : saiu) {
					String id = BuiltInRegistries.ITEM.getKey(pilha.getItem()).getPath();
					if (pilha.getItem() == Items.POTION) {
						id = "potion:" + BuiltInRegistries.POTION.getKey(PotionUtils.getPotion(pilha)).getPath();
					}
					int[] conta = itens.computeIfAbsent(id, k -> new int[2]);
					conta[1] += pilha.getCount();
					if (neste.add(id)) {
						conta[0]++;
					}
					pilhas++;
				}
			}
			Map<String, Object> porItem = new LinkedHashMap<>();
			itens.entrySet().stream().sorted((a, b) -> b.getValue()[0] - a.getValue()[0]).forEach(e -> porItem.put(e.getKey(),
					Map.of("em_quantos_por_cento", Math.round(1000.0 * e.getValue()[0] / vezes) / 10.0, "total", e.getValue()[1])));
			Map<String, Object> dela = new LinkedHashMap<>();
			dela.put("guardados_sorteados", vezes);
			dela.put("pilhas_por_guardado", Math.round(100.0 * pilhas / vezes) / 100.0);
			dela.put("vazios", vazios);
			dela.put("itens", porItem);
			json.put(categoria, dela);
			resumo.append(String.format(Locale.ROOT, " %s: %d itens diferentes, %.1f pilhas por guardado;", categoria, itens.size(),
					(double) pilhas / vezes));
		}
		if (!gravar(ctx, nome, "loot.json", json)) {
			return 0;
		}
		String texto = "[dd] loot '" + nome + "' (" + vezes + " sorteios cada):" + resumo;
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
