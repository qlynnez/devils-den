package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.jetbrains.annotations.Nullable;

import com.devilsden.ruinas.guardam.CandidatosDasRuinas;
import com.devilsden.ruinas.guardam.CandidatosDasRuinas.Candidato;
import com.devilsden.ruinas.guardam.CandidatosDasRuinas.Forma;
import com.devilsden.ruinas.guardam.RuinasQueGuardam;
import com.devilsden.ruinas.loot.Vasculhar;
import com.google.gson.GsonBuilder;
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
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Os subcomandos de {@code /dd loot ruinas} (a L3, as Ruínas guardam, 20/11/2026): o vasculhar dos blocos das Ruínas para a foto e para a
 * prova. Tudo debaixo do literal {@code ruinas} (a regra do integrador de 20/11/2026: nenhum literal da L0, censo, vasculhar, chunk e
 * conferir, nem das outras frentes, moveis e veiculos, se repete aqui).
 * <pre>
 * /dd loot ruinas                       os 23 candidatos (guarda ou não, a tabela, a chance e a razão), no log
 * /dd loot ruinas achar ID RAIO [VALOR] o lugar que guarda do ID mais perto (a RAIO chunks, até 16: os 2 anéis de perto gerados se faltam, os
 *                                       outros só se carregados; com VALOR, a forma
 *                                       com esse valor: "seca", "0"...): o jogador a 3 blocos da frente dele, olhando para o bloco-chave
 * /dd loot ruinas revirar [CHANCE]      vasculha o lugar que o jogador olha (ou o do último achar), como o clique; com CHANCE (0 a 100), a
 *                                       chance no lugar da da lista; diz o que soltou e a marca do chunk
 * /dd loot ruinas carregado             o chunk do último revirar está carregado? (a prova do sair e voltar: a marca e a forma)
 * /dd loot ruinas contar RAIO NOME      os chunks CARREGADOS a até RAIO blocos: os blocos da tag, os lugares que guardam (um por grupo) e os
 *                                       já revirados, por id e por forma, em saida/NOME/ruinas_contagem.json (e PRONTO)
 * </pre>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já ligada no DevilsDenDev: SÓ a L3 escreve aqui (a família dev-l3).
 */
final class ComandosLootRuinas {
	/** O bloco-chave do último revirar. */
	@Nullable
	private static BlockPos ultimo;
	/** O bloco-chave do último achar. */
	@Nullable
	private static BlockPos achado;

	private ComandosLootRuinas() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("loot").then(Commands.literal("ruinas")
				.executes(ComandosLootRuinas::lista)
				.then(Commands.literal("achar").then(Commands.argument("id", StringArgumentType.word())
						.then(Commands.argument("raio_chunks", IntegerArgumentType.integer(0, 16)).executes(c -> achar(c, null))
								.then(Commands.argument("valor", StringArgumentType.word())
										.executes(c -> achar(c, StringArgumentType.getString(c, "valor")))))))
				.then(Commands.literal("revirar").executes(c -> revirar(c, -1))
						.then(Commands.argument("chance", IntegerArgumentType.integer(0, 100))
								.executes(c -> revirar(c, IntegerArgumentType.getInteger(c, "chance")))))
				.then(Commands.literal("carregado").executes(ComandosLootRuinas::carregado))
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(8, 512))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosLootRuinas::contar)))))));
	}

	private static void dizer(CommandContext<CommandSourceStack> ctx, String texto) {
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
	}

	/** Os 23 candidatos, no log. */
	private static int lista(CommandContext<CommandSourceStack> ctx) {
		int guardam = 0;
		for (Candidato c : CandidatosDasRuinas.TODOS) {
			StringBuilder s = new StringBuilder("[dd] ruinas: ").append(c.id()).append(c.guarda() ? " GUARDA" : " NAO GUARDA");
			for (Forma f : c.formas()) {
				s.append(String.format(Locale.ROOT, " [%s=%s: %s, %.0f%%, depois %s]", f.propriedade(), f.valores(), f.tabela(), 100 * f.chance(),
						f.aberta() == null ? "a marca" : f.aberta()));
			}
			s.append(" (").append(c.razao()).append(')');
			DevilsDenDev.LOGGER.info(s.toString());
			guardam += c.guarda() ? 1 : 0;
		}
		int g = guardam;
		dizer(ctx, "[dd] ruinas: " + CandidatosDasRuinas.TODOS.size() + " candidatos, " + g + " guardam (a lista no log)");
		return 1;
	}

	/** O lugar que guarda do id mais perto: o jogador a 3 blocos da frente, olhando para a chave. */
	private static int achar(CommandContext<CommandSourceStack> ctx, @Nullable String valor) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		String id = StringArgumentType.getString(ctx, "id");
		// o id exato, ou o começo dele ("lixeira": as três lixeiras)
		List<Block> blocos = new ArrayList<>();
		for (Map.Entry<Block, Candidato> e : RuinasQueGuardam.blocos().entrySet()) {
			if (e.getValue().id().equals(id) || e.getValue().id().startsWith(id)) {
				blocos.add(e.getKey());
			}
		}
		if (blocos.isEmpty()) {
			ctx.getSource().sendFailure(Component.literal("[dd] ruinas achar: " + id + " não é (o começo de) um bloco das Ruínas que guarda"));
			return 0;
		}
		int raio = IntegerArgumentType.getInteger(ctx, "raio_chunks");
		int cx0 = jogador.getBlockX() >> 4;
		int cz0 = jogador.getBlockZ() >> 4;
		for (int r = 0; r <= raio; r++) {
			RuinasQueGuardam.Alvo melhor = null;
			double menor = Double.MAX_VALUE;
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
						continue;
					}
					LevelChunk chunk = r <= 2 ? level.getChunk(cx0 + dx, cz0 + dz) : level.getChunkSource().getChunkNow(cx0 + dx, cz0 + dz);
					if (chunk == null) {
						continue;
					}
					List<RuinasQueGuardam.Alvo> doChunk = new ArrayList<>();
					for (Block bloco : blocos) {
						doChunk.addAll(lugares(level, chunk, bloco));
					}
					for (RuinasQueGuardam.Alvo a : doChunk) {
						if (valor != null && !valor.equals(RuinasQueGuardam.valor(level.getBlockState(a.chave()), a.forma().propriedade()))) {
							continue;
						}
						if (Vasculhar.jaVasculhado(level, a.chave())) {
							continue;
						}
						double d = a.chave().distSqr(jogador.blockPosition());
						if (d < menor) {
							menor = d;
							melhor = a;
						}
					}
				}
			}
			if (melhor != null) {
				BlockPos chave = melhor.chave();
				achado = chave;
				olharDePerto(jogador, level, melhor, frente(level, chave, melhor));
				BlockState s = level.getBlockState(chave);
				dizer(ctx, String.format(Locale.ROOT, "[dd] ruinas achar %s: a chave em (%d, %d, %d), %s; o jogador em (%.1f, %.1f, %.1f)", id,
						chave.getX(), chave.getY(), chave.getZ(), s, jogador.getX(), jogador.getY(), jogador.getZ()));
				return 1;
			}
		}
		ctx.getSource().sendFailure(Component.literal("[dd] ruinas achar: nenhum " + id + (valor == null ? "" : " " + valor)
				+ " que guarda a até " + raio + " chunks"));
		return 0;
	}

	/** Os lugares que guardam do bloco no chunk (um por grupo: o bloco-chave). */
	private static List<RuinasQueGuardam.Alvo> lugares(ServerLevel level, LevelChunk chunk, Block bloco) {
		List<RuinasQueGuardam.Alvo> l = new ArrayList<>();
		LevelChunkSection[] secoes = chunk.getSections();
		for (int i = 0; i < secoes.length; i++) {
			LevelChunkSection secao = secoes[i];
			if (secao.hasOnlyAir() || !secao.maybeHas(s -> s.is(bloco))) {
				continue;
			}
			int y0 = (chunk.getMinSection() + i) << 4;
			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					for (int x = 0; x < 16; x++) {
						if (!secao.getBlockState(x, y, z).is(bloco)) {
							continue;
						}
						BlockPos pos = new BlockPos(chunk.getPos().getMinBlockX() + x, y0 + y, chunk.getPos().getMinBlockZ() + z);
						RuinasQueGuardam.Alvo a = RuinasQueGuardam.alvo(level, pos, null);
						if (a != null && a.chave().equals(pos)) {
							l.add(a);
						}
					}
				}
			}
		}
		return l;
	}

	/** Para onde o lugar olha (a FACING do bloco-chave; sem ela, a face livre). */
	private static Direction frente(ServerLevel level, BlockPos chave, RuinasQueGuardam.Alvo a) {
		BlockState s = level.getBlockState(chave);
		if (s.hasProperty(HorizontalDirectionalBlock.FACING)) {
			return s.getValue(HorizontalDirectionalBlock.FACING);
		}
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (level.getBlockState(chave.relative(d)).isAir()) {
				return d;
			}
		}
		return Direction.SOUTH;
	}

	/**
	 * O jogador perto do lugar, olhando para o meio dele, com a linha de visada livre: a 3 blocos (depois 2 e 4), pela frente primeiro e depois
	 * pelos outros lados; os pés no chão perto da altura da chave (até 3 abaixo e 2 acima), a cabeça livre. Sem nenhum lugar livre, a 3 pela
	 * frente, como antes.
	 */
	private static void olharDePerto(ServerPlayer jogador, ServerLevel level, RuinasQueGuardam.Alvo a, Direction frente) {
		Vec3 alvo = meio(a);
		List<Direction> lados = new ArrayList<>(List.of(frente, frente.getClockWise(), frente.getCounterClockWise(), frente.getOpposite()));
		for (int dist : new int[] {3, 2, 4}) {
			for (Direction d : lados) {
				BlockPos pe = chao(level, a.chave().relative(d, dist));
				if (pe == null) {
					continue;
				}
				Vec3 olho = new Vec3(pe.getX() + 0.5, pe.getY() + jogador.getEyeHeight(), pe.getZ() + 0.5);
				BlockHitResult visada = level.clip(new ClipContext(olho, alvo, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, jogador));
				if (visada.getType() == HitResult.Type.MISS || a.grupo().contains(visada.getBlockPos())) {
					mirar(jogador, level, pe, olho, alvo);
					return;
				}
			}
		}
		BlockPos pe = a.chave().relative(frente, 3);
		mirar(jogador, level, pe, new Vec3(pe.getX() + 0.5, pe.getY() + jogador.getEyeHeight(), pe.getZ() + 0.5), alvo);
	}

	/** O meio do lugar: a média dos blocos do grupo (a porta 2 x 2, a banca), no meio de cada bloco. */
	private static Vec3 meio(RuinasQueGuardam.Alvo a) {
		double x = 0;
		double y = 0;
		double z = 0;
		for (BlockPos p : a.grupo()) {
			x += p.getX() + 0.5;
			y += p.getY() + 0.5;
			z += p.getZ() + 0.5;
		}
		int n = a.grupo().size();
		return new Vec3(x / n, y / n, z / n);
	}

	/** O lugar dos pés perto de 'p': o primeiro, de 2 acima a 3 abaixo, com o chão firme embaixo e os pés e a cabeça livres; ou null. */
	@Nullable
	private static BlockPos chao(ServerLevel level, BlockPos p) {
		for (int dy = 2; dy >= -3; dy--) {
			BlockPos pe = p.above(dy);
			if (livre(level, pe) && livre(level, pe.above()) && !livre(level, pe.below())) {
				return pe;
			}
		}
		return null;
	}

	private static boolean livre(ServerLevel level, BlockPos p) {
		return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty();
	}

	private static void mirar(ServerPlayer jogador, ServerLevel level, BlockPos pe, Vec3 olho, Vec3 alvo) {
		double dx = alvo.x - olho.x;
		double dy = alvo.y - olho.y;
		double dz = alvo.z - olho.z;
		float yaw = (float) (Math.toDegrees(Math.atan2(-dx, dz)));
		float pitch = (float) (-Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))));
		jogador.teleportTo(level, pe.getX() + 0.5, pe.getY(), pe.getZ() + 0.5, yaw, pitch);
	}

	/** Vasculha o lugar que o jogador olha (ou o do último achar), como o clique. */
	private static int revirar(CommandContext<CommandSourceStack> ctx, int chancePedida) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		RuinasQueGuardam.Alvo alvo = null;
		HitResult mira = jogador.pick(6.0, 0.0F, false);
		if (mira instanceof BlockHitResult b && mira.getType() == HitResult.Type.BLOCK) {
			alvo = RuinasQueGuardam.alvo(level, b.getBlockPos(), b.getDirection());
			if (alvo == null) {
				alvo = RuinasQueGuardam.alvo(level, b.getBlockPos(), null);
			}
		}
		if (alvo == null && achado != null) {
			// o achado pela face do lado do jogador (o achado sai para a câmera); a porta do contêiner só pela face dela
			Direction paraOJogador = Direction.getNearest(jogador.getX() - (achado.getX() + 0.5), 0, jogador.getZ() - (achado.getZ() + 0.5));
			alvo = RuinasQueGuardam.alvo(level, achado, paraOJogador);
			if (alvo == null) {
				alvo = RuinasQueGuardam.alvo(level, achado, null);
			}
		}
		if (alvo == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] ruinas revirar: o jogador não olha para um lugar que guarda (nem há o do achar)"));
			return 0;
		}
		BlockPos chave = alvo.chave();
		ultimo = chave;
		BlockState antes = level.getBlockState(chave);
		AABB perto = new AABB(chave).inflate(3.0);
		List<ItemEntity> jaHavia = level.getEntitiesOfClass(ItemEntity.class, perto);
		double chance = chancePedida < 0 ? alvo.forma().chance() : chancePedida / 100.0;
		RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, alvo, jogador, chance);
		StringBuilder itens = new StringBuilder();
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, perto)) {
			if (!jaHavia.contains(e)) {
				itens.append(itens.isEmpty() ? "" : ", ").append(e.getItem().getCount()).append(' ')
						.append(BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).getPath());
			}
		}
		dizer(ctx, String.format(Locale.ROOT, "[dd] ruinas revirar %s em (%d, %d, %d) com %s a %.0f%%: %s [%s]; antes %s, depois %s; %d no grupo; "
				+ "marcas no chunk %d", BuiltInRegistries.BLOCK.getKey(alvo.bloco()).getPath(), chave.getX(), chave.getY(), chave.getZ(),
				alvo.forma().tabela(), 100 * chance, r, itens, antes, level.getBlockState(chave), alvo.grupo().size(),
				Vasculhar.marcas(level.getChunk(chave)).size()));
		return 1;
	}

	/** O chunk do último revirar está carregado? E o lugar: a forma e a marca. */
	private static int carregado(CommandContext<CommandSourceStack> ctx) {
		if (ultimo == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] ruinas carregado: use antes o ruinas revirar"));
			return 0;
		}
		ServerLevel level = ctx.getSource().getLevel();
		boolean carregado = level.getChunkSource().hasChunk(ultimo.getX() >> 4, ultimo.getZ() >> 4);
		String resto = carregado ? String.format(Locale.ROOT, "; o bloco %s; vasculhado %s", level.getBlockState(ultimo),
				Vasculhar.jaVasculhado(level, ultimo)) : "";
		dizer(ctx, "[dd] ruinas chunk do revirar " + ultimo.toShortString() + ": " + (carregado ? "carregado" : "descarregado") + resto);
		return 1;
	}

	/** Os lugares que guardam nos chunks carregados a até 'raio' blocos do jogador, por id e por forma (saida/NOME/ruinas_contagem.json). */
	private static int contar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		int cr = raio >> 4;
		int cx0 = jogador.getBlockX() >> 4;
		int cz0 = jogador.getBlockZ() >> 4;
		Map<String, int[]> porId = new TreeMap<>();
		Map<String, Integer> porForma = new TreeMap<>();
		int chunks = 0;
		int faltaram = 0;
		for (int dx = -cr; dx <= cr; dx++) {
			for (int dz = -cr; dz <= cr; dz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx0 + dx, cz0 + dz);
				if (chunk == null) {
					faltaram++;
					continue;
				}
				chunks++;
				for (Map.Entry<Block, Candidato> e : RuinasQueGuardam.blocos().entrySet()) {
					contarNoChunk(level, chunk, e.getKey(), e.getValue(), porId, porForma);
				}
			}
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("raio", raio);
		json.put("chunks_carregados", chunks);
		json.put("chunks_fora", faltaram);
		Map<String, Object> ids = new LinkedHashMap<>();
		int lugares = 0;
		int revirados = 0;
		StringBuilder resumo = new StringBuilder();
		for (Map.Entry<String, int[]> e : porId.entrySet()) {
			int[] v = e.getValue();
			ids.put(e.getKey(), Map.of("blocos", v[0], "lugares_que_guardam", v[1], "ja_revirados", v[2]));
			lugares += v[1];
			revirados += v[2];
			resumo.append(String.format(Locale.ROOT, " %s %d/%d/%d;", e.getKey(), v[0], v[1], v[2]));
		}
		json.put("por_id", ids);
		json.put("por_forma", porForma);
		json.put("lugares_que_guardam", lugares);
		json.put("ja_revirados", revirados);
		Path pasta = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
		try {
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("ruinas_contagem.json"), new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
			Files.writeString(pasta.resolve("PRONTO"), "ok");
		} catch (IOException ex) {
			ctx.getSource().sendFailure(Component.literal("[dd] ruinas contar: não gravou " + pasta + ": " + ex.getMessage()));
			return 0;
		}
		dizer(ctx, String.format(Locale.ROOT, "[dd] ruinas contar '%s' (raio %d, %d chunks carregados, %d fora): %d lugares que guardam, %d já "
				+ "revirados; por id (blocos/lugares/revirados):%s", nome, raio, chunks, faltaram, lugares, revirados, resumo));
		return 1;
	}

	private static void contarNoChunk(ServerLevel level, LevelChunk chunk, Block bloco, Candidato c, Map<String, int[]> porId,
			Map<String, Integer> porForma) {
		LevelChunkSection[] secoes = chunk.getSections();
		for (int i = 0; i < secoes.length; i++) {
			LevelChunkSection secao = secoes[i];
			if (secao.hasOnlyAir() || !secao.maybeHas(s -> s.is(bloco))) {
				continue;
			}
			int y0 = (chunk.getMinSection() + i) << 4;
			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					for (int x = 0; x < 16; x++) {
						BlockState s = secao.getBlockState(x, y, z);
						if (!s.is(bloco)) {
							continue;
						}
						int[] v = porId.computeIfAbsent(c.id(), k -> new int[3]);
						v[0]++;
						BlockPos pos = new BlockPos(chunk.getPos().getMinBlockX() + x, y0 + y, chunk.getPos().getMinBlockZ() + z);
						RuinasQueGuardam.Alvo a = RuinasQueGuardam.alvo(level, pos, null);
						if (a == null || !a.chave().equals(pos)) {
							continue;
						}
						v[1]++;
						boolean revirado = Vasculhar.jaVasculhado(level, pos);
						v[2] += revirado ? 1 : 0;
						String prop = a.forma().propriedade();
						String forma = prop == null ? c.id() : c.id() + " " + prop + "=" + RuinasQueGuardam.valor(s, prop);
						porForma.merge(forma, 1, Integer::sum);
					}
				}
			}
		}
	}
}
