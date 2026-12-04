package com.devilsden.dev;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.phys.Vec3;

/**
 * O {@code /dd tex} (a retexturização dos mobs do Nether, 03/12/2026; a especificação 06, seção 1.4, com a correção 13 dos críticos). Só no
 * mod dev, nunca no pack.
 * <pre>
 * /dd tex vitrine TIPO X Y Z YAW N [OPCOES...]
 * </pre>
 * Põe N indivíduos em fileiras de 6 (1,5 bloco entre eles, 2,5 entre as fileiras), de frente para o YAW, com {@code NoAI} e persistentes.
 * A variante sai na ordem 0..N−1 (o resto pelo número de texturas): o comando sorteia UUIDs até a aparência (a MESMA conta pura do cliente,
 * a {@code Aparencia...} do criaturas) dar a variante e os traços pedidos, com um limite de 1.000.000 de tentativas. O TIPO: {@code piglin},
 * {@code bruto}, {@code ghast}, {@code hoglin}, {@code wither} e as criaturas novas ({@code dragao}, {@code gargula}, {@code anjo}; 04/12/2026).
 * As OPÇÕES (separadas por espaço): {@code equipado} (o equipamento da
 * vitrine de cada criatura), {@code ai} (sem o NoAI) e os traços ({@code maximo}, {@code minimo}, {@code presas=0}...). Os UUIDs vão para
 * {@code saida/tex_vitrine.json} (o último) e para o log.
 */
final class ComandosTexturas {
	static final int POR_FILA = 6;
	static final int TENTATIVAS = 1_000_000;

	private ComandosTexturas() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").requires(f -> f.hasPermission(2)).then(Commands.literal("tex")
				.then(Commands.literal("vitrine").then(Commands.argument("tipo", StringArgumentType.word())
						.then(Commands.argument("pos", Vec3Argument.vec3())
								.then(Commands.argument("yaw", FloatArgumentType.floatArg(-360F, 360F))
										.then(Commands.argument("n", IntegerArgumentType.integer(1, 64))
												.executes(c -> vitrine(c, ""))
												.then(Commands.argument("opcoes", StringArgumentType.greedyString())
														.executes(c -> vitrine(c, StringArgumentType.getString(c, "opcoes")))))))))));
	}

	/** O que cada criatura sabe da vitrine: o tipo, quantas variantes, o achar do UUID e o equipar. */
	interface Vitrine {
		EntityType<? extends Mob> tipo();

		int variantes();

		/** O UUID cumpre a variante e os traços? */
		boolean cumpre(UUID u, int variante, List<String> tracos);

		void equipar(Mob mob, int i);
	}

	static Vitrine vitrineDe(String tipo) {
		return switch (tipo) {
			case "piglin" -> new VitrineDoPiglin(EntityType.PIGLIN);
			case "bruto" -> new VitrineDoPiglin(EntityType.PIGLIN_BRUTE);
			case "ghast" -> VitrineDoGhast.VITRINE;
			case "hoglin" -> VitrineDoHoglin.VITRINE;
			case "wither" -> VitrineDoWither.VITRINE;
			// as criaturas novas (04/12/2026): vazias na base, as frentes preenchem
			case "dragao" -> VitrineDoDragao.VITRINE;
			case "gargula" -> VitrineDaGargula.VITRINE;
			case "anjo" -> VitrineDoAnjo.VITRINE;
			default -> null;
		};
	}

	static UUID achar(Vitrine v, int variante, List<String> tracos, RandomSource r) {
		UUID u = Mth.createInsecureUUID(r);
		for (int i = 0; i < TENTATIVAS; i++) {
			if (v.cumpre(u, variante, tracos)) {
				return u;
			}
			u = Mth.createInsecureUUID(r);
		}
		return null;
	}

	private static int vitrine(CommandContext<CommandSourceStack> ctx, String opcoes) {
		String tipo = StringArgumentType.getString(ctx, "tipo");
		Vitrine v = vitrineDe(tipo);
		if (v == null || v.tipo() == null) {
			return ComandosNether.dizer(ctx, "[tex] tipo desconhecido ou ainda vazio (a frente preenche): " + tipo);
		}
		Vec3 p = Vec3Argument.getVec3(ctx, "pos");
		float yaw = FloatArgumentType.getFloat(ctx, "yaw");
		int n = IntegerArgumentType.getInteger(ctx, "n");
		List<String> ops = new ArrayList<>(Arrays.asList(opcoes.trim().split("\\s+")));
		ops.removeIf(String::isEmpty);
		boolean equipado = ops.remove("equipado");
		boolean comAi = ops.remove("ai");
		ServerLevel level = ctx.getSource().getLevel();
		RandomSource r = RandomSource.create(20261203L ^ (long) Float.floatToIntBits(yaw) ^ Double.doubleToLongBits(p.x) ^ n);
		// o eixo da fileira: perpendicular ao olhar (o olhar do mob: (−sen yaw, cos yaw))
		double rad = Math.toRadians(yaw);
		double fx = -Math.sin(rad), fz = Math.cos(rad);
		double lx = fz, lz = -fx;
		JsonObject o = new JsonObject();
		JsonArray lista = new JsonArray();
		int postos = 0;
		for (int i = 0; i < n; i++) {
			int variante = v.variantes() <= 0 ? 0 : i % v.variantes();
			UUID u = achar(v, variante, ops, r);
			if (u == null) {
				ComandosNether.dizer(ctx, "[tex] nenhum UUID em " + TENTATIVAS + " tentativas para a variante " + variante + " " + ops);
				continue;
			}
			Mob mob = v.tipo().create(level);
			if (mob == null) {
				continue;
			}
			int col = i % POR_FILA;
			int fila = i / POR_FILA;
			double off = (col - (Math.min(n, POR_FILA) - 1) / 2.0) * 1.5;
			double x = p.x + lx * off - fx * fila * 2.5;
			double z = p.z + lz * off - fz * fila * 2.5;
			mob.setUUID(u);
			mob.moveTo(x, p.y, z, yaw, 0F);
			mob.setYHeadRot(yaw);
			mob.setYBodyRot(yaw);
			mob.setNoAi(!comAi);
			mob.setPersistenceRequired();
			if (mob instanceof AbstractPiglin pg) {
				pg.setImmuneToZombification(true);
			}
			if (equipado) {
				v.equipar(mob, i);
			}
			level.addFreshEntityWithPassengers(mob);
			JsonObject e = new JsonObject();
			e.addProperty("i", i);
			e.addProperty("variante", variante);
			e.addProperty("uuid", u.toString());
			e.addProperty("x", x);
			e.addProperty("z", z);
			lista.add(e);
			postos++;
		}
		o.addProperty("tipo", BuiltInRegistries.ENTITY_TYPE.getKey(v.tipo()).toString());
		o.addProperty("opcoes", String.join(" ", ops));
		o.add("postos", lista);
		try {
			ComandosNether.gravar(ComandosNether.pasta(ctx.getSource(), "").resolve("tex_vitrine.json"), o);
		} catch (java.io.IOException ex) {
			DevilsDenDev.LOGGER.warn("[tex] não gravou o tex_vitrine.json", ex);
		}
		return ComandosNether.dizer(ctx, String.format(Locale.ROOT, "[tex] vitrine %s: %d postos (%s%s%s)", tipo, postos,
				equipado ? "equipados" : "sem equipamento", comAi ? ", com a IA" : "", ops.isEmpty() ? "" : ", " + ops));
	}
}
