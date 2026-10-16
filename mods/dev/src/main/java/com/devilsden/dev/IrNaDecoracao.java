package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.Comodos;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.Mobiliar;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.bloco.BlocoMovelDuplo;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Os comandos da decoração (a 1ª leva, 15/10/2026), debaixo de {@code /dd decoracao}:
 * <pre>
 * /dd decoracao ir AMBIENTE INDICE      a câmera DENTRO do cômodo mais mobiliado do ambiente, no prédio INDICE (o mais perto é o 0)
 * /dd decoracao contar RAIO NOME        quantos móveis por ambiente e por tipo nos prédios a até RAIO (a conta, sem gerar o mundo)
 * /dd decoracao vitrine                 todos os móveis em grade na frente de quem chamou, nos três estados
 * </pre>
 * AMBIENTE: escritorio, vendinha, mercado, farmacia, recepcao, enfermaria, praca. A câmera fica no canto do cômodo mais longe do meio dele
 * (numa célula sem móvel), na altura dos olhos, olhando para o meio; na praça, 6 acima, olhando para baixo. O chat e o log dizem o prédio,
 * o andar e os móveis do cômodo. ⚠ A vitrine escreve no mundo de teste.
 */
final class IrNaDecoracao {
	private IrNaDecoracao() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("decoracao")
				.then(Commands.literal("ir")
						.then(Commands.argument("ambiente", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 200))
										.executes(IrNaDecoracao::ir))))
				.then(Commands.literal("contar")
						.then(Commands.argument("raio", IntegerArgumentType.integer(64, 8000))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(IrNaDecoracao::contar))))
				.then(Commands.literal("vitrine").executes(IrNaDecoracao::vitrine))));
	}

	private record NoPredio(Planta planta, Predio predio) {
	}

	private static List<NoPredio> predios(Rodovias rodovias, int px, int pz, int raio, Ambiente alvo) {
		List<NoPredio> lista = new ArrayList<>();
		List<Long> vistos = new ArrayList<>();
		for (Planta planta : rodovias.plantasPerto(px - raio, pz - raio, px + raio, pz + raio)) {
			for (Predio p : planta.predios()) {
				Ambiente base = Ambiente.doTipo(p.tipo());
				boolean serve = alvo == null ? base != Ambiente.NENHUM
						: alvo == Ambiente.ENFERMARIA ? base == Ambiente.RECEPCAO : base == alvo;
				if (serve && !vistos.contains(p.semente())) {
					vistos.add(p.semente());
					lista.add(new NoPredio(planta, p));
				}
			}
		}
		lista.sort(Comparator.comparingDouble(n -> Math.hypot((n.predio().x0() + n.predio().x1()) / 2.0 - px,
				(n.predio().z0() + n.predio().z1()) / 2.0 - pz)));
		return lista;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		Ambiente alvo;
		try {
			alvo = Ambiente.valueOf(StringArgumentType.getString(ctx, "ambiente").toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] ambiente desconhecido: " + java.util.Arrays.toString(Ambiente.values())));
			return 0;
		}
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		// o índice conta os prédios que TÊM um cômodo do ambiente com móveis (a enfermaria: o hospital de mais de um andar)
		int achados = 0;
		for (int busca : new int[] {1500, 4000, 8000}) {
			achados = 0;
			for (NoPredio n : predios(rodovias, px, pz, busca, alvo)) {
				Predio p = n.predio();
				Volume v = rodovias.volume(p, n.planta().explosoes());
				List<Interiores.Movel> moveis = Mobiliar.doPredio(rodovias, n.planta(), p);
				Comodos.Comodo melhor = null;
				int mais = 0;
				for (Comodos.Comodo c : alvo == Ambiente.PRACA ? Comodos.aoAr(v) : Comodos.de(v)) {
					if (Interiores.ambiente(p, c) != alvo) {
						continue;
					}
					int n2 = 0;
					for (Interiores.Movel m : moveis) {
						n2 += m.y() == p.piso() + c.y && c.contem(m.x() - p.x0(), m.z() - p.z0()) ? 1 : 0;
					}
					if (n2 > mais) {
						mais = n2;
						melhor = c;
					}
				}
				if (melhor == null) {
					continue;
				}
				if (achados++ < indice) {
					continue;
				}
				return camera(ctx, jogador, p, melhor, moveis, alvo, indice);
			}
		}
		ctx.getSource().sendFailure(Component.literal("[dd] só há " + achados + " prédios com " + alvo + " mobiliado a até 8000 blocos"));
		return 0;
	}

	private static int camera(CommandContext<CommandSourceStack> ctx, ServerPlayer jogador, Predio p, Comodos.Comodo c, List<Interiores.Movel> moveis,
			Ambiente alvo, int indice) {
		double mx = 0;
		double mz = 0;
		for (int i : c.celulas) {
			mx += i % c.largura + 0.5;
			mz += i / c.largura + 0.5;
		}
		mx /= c.tamanho();
		mz /= c.tamanho();
		java.util.Set<Long> ocupadas = new java.util.HashSet<>();
		Map<Mobilia, Integer> conta = new TreeMap<>();
		for (Interiores.Movel m : moveis) {
			if (m.y() == p.piso() + c.y && c.contem(m.x() - p.x0(), m.z() - p.z0())) {
				ocupadas.add(BlockPos.asLong(m.x(), m.y(), m.z()));
				conta.merge(m.mobilia(), 1, Integer::sum);
			}
		}
		int melhor = c.celulas[0];
		double longe = -1;
		for (int i : c.celulas) {
			int x = p.x0() + i % c.largura;
			int z = p.z0() + i / c.largura;
			double d = Math.hypot(i % c.largura + 0.5 - mx, i / c.largura + 0.5 - mz);
			if (!ocupadas.contains(BlockPos.asLong(x, p.piso() + c.y, z)) && d > longe) {
				longe = d;
				melhor = i;
			}
		}
		double cx = p.x0() + melhor % c.largura + 0.5;
		double cz = p.z0() + melhor / c.largura + 0.5;
		double alvoX = p.x0() + mx;
		double alvoZ = p.z0() + mz;
		float yaw = (float) Math.toDegrees(Math.atan2(-(alvoX - cx), alvoZ - cz));
		boolean aoAr = alvo == Ambiente.PRACA;
		double cy = p.piso() + c.y + (aoAr ? 6 : 0.1);
		float pitch = aoAr ? 40 : 12;
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), cx, cy, cz, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] decoracao %s %d: %s em (%d, %d) a (%d, %d), andar y %d, estado %.2f, cômodo de %d células: %s",
				alvo.name().toLowerCase(Locale.ROOT), indice, p.tipo(), p.x0(), p.z0(), p.x1(), p.z1(), c.y, p.estado(), c.tamanho(), conta);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Map<String, Map<String, Integer>> porAmbiente = new TreeMap<>();
		Map<String, Integer> predios = new TreeMap<>();
		for (NoPredio n : predios(rodovias, jogador.getBlockX(), jogador.getBlockZ(), raio, null)) {
			Predio p = n.predio();
			predios.merge(p.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			Volume v = rodovias.volume(p, n.planta().explosoes());
			List<Interiores.Movel> moveis = Mobiliar.doPredio(rodovias, n.planta(), p);
			boolean aoAr = Ambiente.doTipo(p.tipo()) == Ambiente.PRACA;
			for (Comodos.Comodo c : aoAr ? Comodos.aoAr(v) : Comodos.de(v)) {
				String a = Interiores.ambiente(p, c).name().toLowerCase(Locale.ROOT);
				for (Interiores.Movel m : moveis) {
					if (m.y() == p.piso() + c.y && c.contem(m.x() - p.x0(), m.z() - p.z0())) {
						porAmbiente.computeIfAbsent(a, k -> new TreeMap<>()).merge(m.mobilia().id(), 1, Integer::sum);
					}
				}
			}
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", jogador.getBlockX(), "z", jogador.getBlockZ()));
		json.put("raio", raio);
		json.put("predios", predios);
		json.put("moveis", porAmbiente);
		try {
			Path pasta = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("decoracao.json"), new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] não deu para gravar a contagem: " + e));
			return 0;
		}
		Map<String, Integer> resumo = new TreeMap<>();
		porAmbiente.forEach((a, m) -> resumo.put(a, m.values().stream().mapToInt(Integer::intValue).sum()));
		String texto = "[dd] decoracao contar " + raio + ": prédios " + predios + "; móveis por ambiente " + resumo;
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x0 = jogador.getBlockX() - 20;
		int y = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 4;
		Mobilia[] todos = Mobilia.values();
		Map<Mobilia, Integer> coluna = new EnumMap<>(Mobilia.class);
		for (int i = 0; i < todos.length; i++) {
			coluna.put(todos[i], i);
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		// o chão de concreto e o ar em cima: 3 fileiras (o inteiro, o gasto, o tombado) de 2 em 2, 13 móveis por linha
		for (Mobilia m : todos) {
			int i = coluna.get(m);
			for (int e = 0; e < 3; e++) {
				int x = x0 + (i % 13) * 3;
				int z = z0 + (i / 13) * 10 + e * 3;
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						level.setBlock(pos.set(x + dx, y - 1, z + dz), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
						for (int dy = 0; dy < 3; dy++) {
							level.setBlock(pos.set(x + dx, y + dy, z + dz), Blocks.AIR.defaultBlockState(), 2);
						}
					}
				}
				Mobilia.Estado estado = Mobilia.Estado.values()[e];
				BlockState s = BlocosDaDecoracao.bloco(m).estado(0, estado);
				if (m.duplo()) {
					level.setBlock(pos.set(x, y, z), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA), 2);
					level.setBlock(pos.set(x, y, z - 1), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES), 2);
				} else {
					level.setBlock(pos.set(x, y, z), s, 2);
				}
			}
		}
		jogador.teleportTo(level, x0 + 18, y + 6, z0 - 8, 0, 35);
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] decoracao vitrine: " + todos.length + " móveis nos 3 estados"), false);
		return 1;
	}
}
