package com.devilsden.dev;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.criaturas.novas.anjo.MetasDoAnjo;
import com.devilsden.criaturas.novas.comum.CriaturaNova;
import com.devilsden.ruinas.estatuas.EstatuasNoChunk;
import com.devilsden.ruinas.estatuas.MarcaDasEstatuas;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * O {@code /dd novas} (as criaturas novas, 04/12/2026; a especificação 08, seção 8.1). Só no mod dev, nunca no pack.
 * <pre>
 * /dd novas estado RAIO NOME      o saida/NOME/novas.json: cada criatura nova a até RAIO (o tipo, o UUID, o estado, a casa: a âncora, o
 *                                 poleiro ou a origem; o congelado, o alvo, a posição, se é estátua da geração) e as contagens por tipo
 *                                 e por estado; e se o mundo tem a marca das estátuas
 * /dd novas acordar RAIO          só para as fotos: as estátuas a até RAIO acordam (a gárgula ACORDADA, o anjo ACORDADO)
 * /dd novas petrificar RAIO       só para as fotos: voltam à pedra (a gárgula PEDRA, o anjo DORMENTE)
 * /dd novas olhar                 o orçamento e o relógio do olhar dos anjos (a frente do anjo preenche)
 * </pre>
 */
final class ComandosNovas {
	private ComandosNovas() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").requires(f -> f.hasPermission(2)).then(Commands.literal("novas")
				.then(Commands.literal("estado").then(Commands.argument("raio", IntegerArgumentType.integer(1, 512))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosNovas::estado))))
				.then(Commands.literal("acordar").then(Commands.argument("raio", IntegerArgumentType.integer(1, 512))
						.executes(c -> forcar(c, true))))
				.then(Commands.literal("petrificar").then(Commands.argument("raio", IntegerArgumentType.integer(1, 512))
						.executes(c -> forcar(c, false))))
				.then(Commands.literal("olhar").executes(c -> ComandosNether.dizer(c, "[novas] " + MetasDoAnjo.relatorioDoOlhar())))));
	}

	static Iterable<Entity> perto(CommandSourceStack fonte, int raio) {
		Vec3 p = fonte.getPosition();
		return fonte.getLevel().getEntities((Entity) null, new AABB(p, p).inflate(raio), e -> e instanceof CriaturaNova
				&& e.distanceToSqr(p) <= (double) raio * raio);
	}

	private static int estado(CommandContext<CommandSourceStack> ctx) {
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		ServerLevel level = ctx.getSource().getLevel();
		JsonObject o = new JsonObject();
		JsonArray lista = new JsonArray();
		Map<String, Integer> porTipo = new TreeMap<>();
		Map<String, Integer> porEstado = new TreeMap<>();
		int estatuas = 0;
		for (Entity e : perto(ctx.getSource(), raio)) {
			CriaturaNova n = (CriaturaNova) e;
			String tipo = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
			JsonObject c = new JsonObject();
			c.addProperty("tipo", tipo);
			c.addProperty("uuid", e.getUUID().toString());
			c.addProperty("estado", n.estadoDoComando());
			BlockPos casa = n.casa();
			c.addProperty("casa", casa == null ? "" : casa.getX() + " " + casa.getY() + " " + casa.getZ());
			c.addProperty("congelado", n.congelado());
			if (e instanceof Mob m && m.getTarget() != null) {
				c.addProperty("alvo", m.getTarget().getName().getString());
			}
			c.addProperty("x", e.getX());
			c.addProperty("y", e.getY());
			c.addProperty("z", e.getZ());
			c.addProperty("no_chao", e.onGround());
			c.addProperty("vida", e instanceof LivingEntity le ? le.getHealth() : 0.0F);
			c.addProperty("persistente", e instanceof Mob m && m.isPersistenceRequired());
			boolean daGeracao = e.getTags().contains(EstatuasNoChunk.MARCA);
			c.addProperty("estatua_da_geracao", daGeracao);
			if (daGeracao) {
				estatuas++;
			}
			lista.add(c);
			porTipo.merge(tipo, 1, Integer::sum);
			porEstado.merge(tipo + "/" + n.estadoDoComando(), 1, Integer::sum);
		}
		o.addProperty("raio", raio);
		o.addProperty("marca_das_estatuas", MarcaDasEstatuas.ligadas(level));
		o.addProperty("dia", level.getDayTime());
		JsonObject t = new JsonObject();
		porTipo.forEach(t::addProperty);
		o.add("por_tipo", t);
		JsonObject s = new JsonObject();
		porEstado.forEach(s::addProperty);
		o.add("por_estado", s);
		o.addProperty("estatuas_da_geracao", estatuas);
		o.add("criaturas", lista);
		try {
			ComandosNether.gravar(ComandosNether.pasta(ctx.getSource(), nome).resolve("novas.json"), o);
		} catch (IOException ex) {
			ctx.getSource().sendFailure(Component.literal("[novas] estado: não deu para gravar: " + ex));
			return 0;
		}
		return ComandosNether.dizer(ctx, String.format(Locale.ROOT, "[novas] estado %s: %d criaturas (%s; %s); %d da geração; marca %s", nome,
				lista.size(), porTipo, porEstado, estatuas, MarcaDasEstatuas.ligadas(level)));
	}

	private static int forcar(CommandContext<CommandSourceStack> ctx, boolean acordada) {
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		int n = 0;
		for (Entity e : perto(ctx.getSource(), raio)) {
			((CriaturaNova) e).forcarAcordada(acordada);
			n++;
		}
		return ComandosNether.dizer(ctx, "[novas] " + (acordada ? "acordar" : "petrificar") + ": " + n + " criaturas a até " + raio);
	}
}
