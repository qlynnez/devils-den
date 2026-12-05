package com.devilsden.dev.client;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.criaturas.client.nether.AparenciaForcada;
import com.devilsden.criaturas.client.nether.EstadoDoDesenho;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * O {@code /ddc tex} (a retexturização dos mobs do Nether, 03/12/2026; a especificação 06, seções 1.4 e 7.3). Comando de CLIENTE (a raiz
 * {@code ddc}: com a {@code dd}, o cliente tomaria todo {@code /dd} do roteiro).
 * <pre>
 * /ddc tex estado RAIO NOME              saida/NOME/tex.json: cada piglin, bruto, ghast, hoglin e wither skeleton a até RAIO da câmera (o
 *                                        tipo, o UUID, a CLASSE do renderizador, a textura, a variante, as partes, a expressão, os cubos e os
 *                                        vértices pela conta, o item na mão e a armadura) e o resumo por tipo
 * /ddc tex expressao TIPO PALAVRA|livre   força a expressão do desenho (calmo, agressivo, panico; as frentes: atirando...)
 * /ddc tex variante TIPO N|livre [2x]     força a textura N (de 0); com 2x, a do mod dev na densidade 2x (a prancha tex-comparar-escala)
 * </pre>
 * Só lê o renderizador pela interface {@link EstadoDoDesenho}: as frentes não mexem aqui.
 */
final class ComandosTexturasCliente {
	private ComandosTexturasCliente() {
	}

	static final Map<String, EntityType<?>> TIPOS = Map.of("piglin", EntityType.PIGLIN, "bruto", EntityType.PIGLIN_BRUTE, "ghast",
			EntityType.GHAST, "hoglin", EntityType.HOGLIN, "wither", EntityType.WITHER_SKELETON,
			// as criaturas novas (04/12/2026; a especificação 08, 9.3)
			"dragao", com.devilsden.criaturas.novas.RegistroDasNovas.DRAGAO, "gargula", com.devilsden.criaturas.novas.RegistroDasNovas.GARGULA,
			"anjo", com.devilsden.criaturas.novas.RegistroDasNovas.ANJO);

	static void registrar(CommandDispatcher<FabricClientCommandSource> d) {
		d.register(literal("ddc").then(literal("tex")
				.then(literal("estado").then(argument("raio", IntegerArgumentType.integer(1, 256))
						.then(argument("nome", StringArgumentType.word()).executes(ComandosTexturasCliente::estado))))
				.then(literal("expressao").then(argument("tipo", StringArgumentType.word())
						.then(argument("palavra", StringArgumentType.word()).executes(ComandosTexturasCliente::expressao))))
				.then(literal("variante").then(argument("tipo", StringArgumentType.word())
						.then(argument("n", StringArgumentType.word()).executes(c -> variante(c, false))
								.then(literal("2x").executes(c -> variante(c, true))))))));
	}

	private static int dizer(CommandContext<FabricClientCommandSource> ctx, String texto) {
		ctx.getSource().sendFeedback(Component.literal(texto));
		com.devilsden.dev.DevilsDenDev.LOGGER.info(texto);
		return 1;
	}

	private static EntityType<?> tipo(CommandContext<FabricClientCommandSource> ctx) {
		return TIPOS.get(StringArgumentType.getString(ctx, "tipo"));
	}

	private static int expressao(CommandContext<FabricClientCommandSource> ctx) {
		EntityType<?> t = tipo(ctx);
		if (t == null) {
			return dizer(ctx, "[tex] tipo desconhecido; os tipos: " + TIPOS.keySet());
		}
		String p = StringArgumentType.getString(ctx, "palavra");
		AparenciaForcada.expressao(t, p.equals("livre") ? null : p);
		return dizer(ctx, "[tex] a expressão forçada: " + AparenciaForcada.descrever());
	}

	private static int variante(CommandContext<FabricClientCommandSource> ctx, boolean dois) {
		EntityType<?> t = tipo(ctx);
		if (t == null) {
			return dizer(ctx, "[tex] tipo desconhecido; os tipos: " + TIPOS.keySet());
		}
		String n = StringArgumentType.getString(ctx, "n");
		if (n.equals("livre")) {
			AparenciaForcada.variante(t, null, null);
		} else {
			int v = Integer.parseInt(n);
			String criatura = StringArgumentType.getString(ctx, "tipo");
			if (criatura.equals("bruto")) {
				criatura = "piglin";
			}
			ResourceLocation tex = !dois ? null
					: new ResourceLocation("devilsden_dev",
							String.format(Locale.ROOT, "textures/entity/nether/%s/%s_%02d_2x.png", criatura, criatura, v + 1));
			AparenciaForcada.variante(t, v, tex);
		}
		return dizer(ctx, "[tex] a variante forçada: " + AparenciaForcada.descrever());
	}

	private static int estado(CommandContext<FabricClientCommandSource> ctx) {
		Minecraft mc = ctx.getSource().getClient();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
		JsonArray lista = new JsonArray();
		Map<String, int[]> resumo = new TreeMap<>(); // {quantos, nossos, vértices soma, vértices máx, texturas do jogo}
		Map<String, java.util.Set<Integer>> variantes = new TreeMap<>();
		for (Entity e : mc.level.entitiesForRendering()) {
			if (!(e instanceof Mob mob) || !TIPOS.containsValue(e.getType()) || e.distanceToSqr(cam) > (double) raio * raio) {
				continue;
			}
			String tipo = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
			EntityRenderer<? super Entity> r = mc.getEntityRenderDispatcher().getRenderer(e);
			JsonObject o = new JsonObject();
			o.addProperty("tipo", tipo);
			o.addProperty("uuid", e.getUUID().toString());
			o.addProperty("renderizador", r.getClass().getName());
			o.addProperty("distancia", Math.round(Math.sqrt(e.distanceToSqr(cam)) * 10) / 10.0);
			int[] s = resumo.computeIfAbsent(tipo, k -> new int[5]);
			s[0]++;
			ResourceLocation tex = r.getTextureLocation(e);
			o.addProperty("textura", tex.toString());
			if (!tex.getNamespace().equals("devilsden_criaturas") && !tex.getNamespace().equals("devilsden_dev")) {
				s[4]++;
			}
			if (r instanceof EstadoDoDesenho ed) {
				s[1]++;
				EstadoDoDesenho.Ultimo u = ed.ultimoDesenho(e);
				if (u != null) {
					o.addProperty("variante", u.variante());
					JsonArray partes = new JsonArray();
					u.partes().forEach(partes::add);
					o.add("partes", partes);
					o.addProperty("expressao", u.expressao());
					o.addProperty("cubos", u.cubos());
					o.addProperty("vertices", u.vertices());
					s[2] += u.vertices();
					s[3] = Math.max(s[3], u.vertices());
					variantes.computeIfAbsent(tipo, k -> new java.util.TreeSet<>()).add(u.variante());
				} else {
					o.addProperty("desenhado", false);
				}
			}
			o.addProperty("na_mao", BuiltInRegistries.ITEM.getKey(mob.getMainHandItem().getItem()).toString());
			JsonArray arm = new JsonArray();
			for (EquipmentSlot sl : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
				if (!mob.getItemBySlot(sl).isEmpty()) {
					arm.add(BuiltInRegistries.ITEM.getKey(mob.getItemBySlot(sl).getItem()).toString());
				}
			}
			o.add("armadura", arm);
			o.addProperty("agressivo", mob.isAggressive());
			lista.add(o);
		}
		JsonObject raiz = new JsonObject();
		JsonObject res = new JsonObject();
		StringBuilder linha = new StringBuilder();
		for (Map.Entry<String, int[]> en : resumo.entrySet()) {
			int[] s = en.getValue();
			JsonObject r = new JsonObject();
			r.addProperty("quantos", s[0]);
			r.addProperty("com_o_renderizador_nosso", s[1]);
			r.addProperty("fracao_nossa", s[0] == 0 ? 0 : s[1] / (double) s[0]);
			r.addProperty("vertices_media", s[1] == 0 ? 0 : s[2] / (double) s[1]);
			r.addProperty("vertices_max", s[3]);
			r.addProperty("texturas_do_jogo", s[4]);
			JsonArray vs = new JsonArray();
			variantes.getOrDefault(en.getKey(), java.util.Set.of()).forEach(vs::add);
			r.add("variantes_vistas", vs);
			res.add(en.getKey(), r);
			linha.append(String.format(Locale.ROOT, " %s %d/%d nossos, vértices máx %d, texturas do jogo %d;", en.getKey(), s[1], s[0], s[3],
					s[4]));
		}
		raiz.addProperty("raio", raio);
		raiz.addProperty("forcada", AparenciaForcada.descrever());
		raiz.add("resumo", res);
		raiz.add("mobs", lista);
		try {
			Path p = mc.gameDirectory.toPath().resolve("saida").resolve(nome);
			Files.createDirectories(p);
			Files.writeString(p.resolve("tex.json"), new GsonBuilder().setPrettyPrinting().create().toJson(raiz), StandardCharsets.UTF_8);
		} catch (IOException ex) {
			return dizer(ctx, "[tex] ERRO ao gravar: " + ex);
		}
		return dizer(ctx, "[tex] estado " + nome + ":" + linha);
	}
}
