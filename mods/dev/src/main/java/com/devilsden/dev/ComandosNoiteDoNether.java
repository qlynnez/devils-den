package com.devilsden.dev;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.nether.DespawnDaNoite;
import com.devilsden.ruinas.nether.DiretorDoNether;
import com.devilsden.ruinas.nether.FugaDoNether;
import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.NoiteDoNether.Estado;
import com.devilsden.terra.NoiteDoNether.Info;
import com.devilsden.terra.RegrasDoNether;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

/**
 * OS COMANDOS DA NOITE DOS MOBS DO NETHER (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, a seção 8.3), debaixo de
 * {@code /dd nether noite}:
 * <pre>
 * /dd nether noite estado RAIO NOME   saida/NOME/noite.json: por mob marcado a até RAIO blocos (no plano) de quem chama, o tipo, o estado, a
 *                                     distância a quem chama, o abrigo (a posição, a luz do céu, a de bloco, a distância), abrigado pela
 *                                     POSIÇÃO, o tempo até abrigar (desde o começo do pânico dele), a céu aberto agora, a velocidade (blocos/s),
 *                                     persistente, nomeado, quantos jogadores o rastreiam (a conta do despawn) e o ATTACK_TARGET; o resumo: por
 *                                     estado, abrigados de total, a céu aberto (e fora os SEM_ABRIGO), a mediana e o p90 do tempo até abrigar,
 *                                     os descartados da noite, os soltos no chão, as presas escolhidas, os mortos por pesadelo e os abrigados
 *                                     entre eles; o relógio e a fila de buscas
 * /dd nether noite relogio N|off      o relógio forçado (o NoiteDoNether.relogioDosTestes: os GameTests no cliente); off: o do mundo
 * /dd nether noite despawn on|off     liga ou desliga o despawn da noite (os GameTests)
 * </pre>
 */
final class ComandosNoiteDoNether {
	private ComandosNoiteDoNether() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("nether").then(Commands.literal("noite")
				.then(Commands.literal("estado")
						.then(Commands.argument("raio", IntegerArgumentType.integer(1, 512))
								.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosNoiteDoNether::estado))))
				.then(Commands.literal("relogio")
						.then(Commands.literal("off").executes(c -> relogio(c, null)))
						.then(Commands.argument("t", IntegerArgumentType.integer(0, 23_999))
								.executes(c -> relogio(c, (long) IntegerArgumentType.getInteger(c, "t")))))
				.then(Commands.literal("despawn")
						.then(Commands.literal("on").executes(c -> despawn(c, true)))
						.then(Commands.literal("off").executes(c -> despawn(c, false)))))));
	}

	static int relogio(CommandContext<CommandSourceStack> ctx, Long t) {
		NoiteDoNether.relogioDosTestes = t;
		return ComandosNether.dizer(ctx, "[dd] nether noite relogio: " + (t == null ? "o do mundo" : t));
	}

	static int despawn(CommandContext<CommandSourceStack> ctx, boolean liga) {
		DespawnDaNoite.ligado = liga;
		return ComandosNether.dizer(ctx, "[dd] nether noite despawn: " + (liga ? "ligado" : "DESLIGADO"));
	}

	static int estado(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer j = ctx.getSource().getPlayerOrException();
		ServerLevel level = j.serverLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		long dia = NoiteDoNether.relogioDe(level);
		JsonObject o = new JsonObject();
		o.addProperty("tique", level.getGameTime());
		o.addProperty("relogio", NoiteDoNether.relogio(dia));
		o.addProperty("noite", NoiteDoNether.noite(dia));
		o.addProperty("ativo", RegrasDoNether.ativo(level));
		o.addProperty("distancia_de_visao", level.getServer().getPlayerList().getViewDistance());
		o.addProperty("na_fila", FugaDoNether.naFila(level));
		JsonArray mobs = new JsonArray();
		JsonObject porEstado = new JsonObject();
		List<Double> ateAbrigar = new ArrayList<>();
		int total = 0;
		int abrigados = 0;
		int ceuAberto = 0;
		int ceuAbertoForaSemAbrigo = 0;
		int ate64 = 0;
		int abrigadosAte64 = 0;
		for (Mob m : DiretorDoNether.vivos(level)) {
			if (m.isRemoved()) {
				continue;
			}
			double dx = m.getX() - j.getX();
			double dz = m.getZ() - j.getZ();
			double dist = Math.sqrt(dx * dx + dz * dz);
			if (dist > raio) {
				continue;
			}
			total++;
			Info i = NoiteDoNether.infoSeHouver(m);
			Estado e = i == null ? Estado.DIA : i.estado;
			ComandosNether.mais(porEstado, e.name());
			boolean abrigado = NoiteDoNether.abrigado(m);
			boolean aberto = level.canSeeSky(BlockPos.containing(m.getEyePosition()));
			if (abrigado) {
				abrigados++;
			}
			if (aberto) {
				ceuAberto++;
				if (e != Estado.SEM_ABRIGO) {
					ceuAbertoForaSemAbrigo++;
				}
			}
			if (dist <= 64.0) {
				ate64++;
				if (abrigado) {
					abrigadosAte64++;
				}
			}
			JsonObject x = new JsonObject();
			x.addProperty("uuid", m.getUUID().toString());
			x.addProperty("tipo", BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath());
			x.addProperty("estado", e.name());
			x.addProperty("dist", Math.round(dist * 10) / 10.0);
			x.addProperty("x", Math.round(m.getX() * 10) / 10.0);
			x.addProperty("y", Math.round(m.getY() * 10) / 10.0);
			x.addProperty("z", Math.round(m.getZ() * 10) / 10.0);
			x.addProperty("abrigado", abrigado);
			x.addProperty("a_ceu_aberto", aberto);
			Vec3 v = m.getDeltaMovement();
			x.addProperty("vel_bps", Math.round(Math.sqrt(v.x * v.x + v.z * v.z) * 20.0 * 100) / 100.0);
			x.addProperty("persistente", m.isPersistenceRequired());
			x.addProperty("nomeado", m.hasCustomName());
			x.addProperty("rastreadores", DespawnDaNoite.rastreadores(level, m));
			LivingEntity alvo = alvo(m);
			x.addProperty("alvo", alvo == null ? "" : BuiltInRegistries.ENTITY_TYPE.getKey(alvo.getType()).getPath());
			x.addProperty("ceu_nos_pes", level.getBrightness(LightLayer.SKY, m.blockPosition()));
			if (i != null) {
				x.addProperty("velocidade", Math.round(i.velocidade * 100) / 100.0);
				if (i.abrigo != null) {
					JsonObject a = new JsonObject();
					a.addProperty("x", i.abrigo.getX());
					a.addProperty("y", i.abrigo.getY());
					a.addProperty("z", i.abrigo.getZ());
					a.addProperty("ceu", i.ceuDoAbrigo);
					a.addProperty("bloco", i.blocoDoAbrigo);
					a.addProperty("dist", Math.round(Math.sqrt(m.distanceToSqr(i.abrigo.getX() + 0.5, i.abrigo.getY(), i.abrigo.getZ() + 0.5)) * 10) / 10.0);
					x.add("abrigo", a);
				}
				if (i.abrigouEm >= 0 && i.panicoEm >= 0) {
					double s = (i.abrigouEm - i.panicoEm) / 20.0;
					x.addProperty("ate_abrigar_s", s);
					ateAbrigar.add(s);
				}
				x.addProperty("buscas_sem_lugar", i.buscasSemLugar);
			}
			mobs.add(x);
		}
		JsonObject r = new JsonObject();
		r.addProperty("total", total);
		r.addProperty("abrigados", abrigados);
		r.addProperty("a_ceu_aberto", ceuAberto);
		r.addProperty("a_ceu_aberto_fora_sem_abrigo", ceuAbertoForaSemAbrigo);
		r.addProperty("ate_64", ate64);
		r.addProperty("abrigados_ate_64", abrigadosAte64);
		r.add("por_estado", porEstado);
		Collections.sort(ateAbrigar);
		r.addProperty("ate_abrigar_n", ateAbrigar.size());
		r.addProperty("ate_abrigar_mediana_s", quantil(ateAbrigar, 0.5));
		r.addProperty("ate_abrigar_p90_s", quantil(ateAbrigar, 0.9));
		JsonObject desc = new JsonObject();
		DespawnDaNoite.descartados().forEach((k, n) -> desc.addProperty(k.name().toLowerCase(Locale.ROOT), n));
		r.add("descartados", desc);
		r.addProperty("soltos_no_chao", DespawnDaNoite.soltos());
		r.addProperty("presas_escolhidas", NoiteDoNether.presasEscolhidas);
		r.addProperty("mortos_por_pesadelo", NoiteDoNether.mortosPorPesadelo);
		r.addProperty("mortos_abrigados", NoiteDoNether.mortosAbrigados);
		o.add("resumo", r);
		// a revisão de 03/12/2026: o destino de cada marcado que saiu do mundo à noite (o motivo do jogo, a causa da morte, onde, a distância
		// ao jogador mais perto), para a coorte se seguir pelo UUID
		JsonArray rem = new JsonArray();
		for (FugaDoNether.Removido q : FugaDoNether.removidos()) {
			JsonObject y = new JsonObject();
			y.addProperty("uuid", q.uuid().toString());
			y.addProperty("tipo", q.tipo());
			y.addProperty("motivo", q.motivo());
			y.addProperty("causa", q.causa());
			y.addProperty("x", Math.round(q.x() * 10) / 10.0);
			y.addProperty("y", Math.round(q.y() * 10) / 10.0);
			y.addProperty("z", Math.round(q.z() * 10) / 10.0);
			y.addProperty("tique", q.tique());
			y.addProperty("dist_jogador", Math.round(q.distJogador() * 10) / 10.0);
			rem.add(y);
		}
		o.add("removidos", rem);
		o.add("mobs", mobs);
		try {
			Path p = ComandosNether.pasta(ctx.getSource(), nome);
			ComandosNether.gravar(p.resolve("noite.json"), o);
		} catch (IOException ex) {
			return ComandosNether.dizer(ctx, "[dd] nether noite estado: falhou ao gravar: " + ex.getMessage());
		}
		return ComandosNether.dizer(ctx, String.format(Locale.ROOT, "[dd] nether noite estado %s: relógio %d, %d marcados a até %d, abrigados %d, a céu"
				+ " aberto %d (fora os sem abrigo %d), por estado %s, até abrigar mediana %.1f s, presas %d, mortos por pesadelo %d (abrigados %d),"
				+ " descartados %s, soltos %d", nome, NoiteDoNether.relogio(dia), total, raio, abrigados, ceuAberto, ceuAbertoForaSemAbrigo, porEstado,
				quantil(ateAbrigar, 0.5), NoiteDoNether.presasEscolhidas, NoiteDoNether.mortosPorPesadelo, NoiteDoNether.mortosAbrigados,
				DespawnDaNoite.descartados(), DespawnDaNoite.soltos()));
	}

	static LivingEntity alvo(Mob m) {
		java.util.Optional<LivingEntity> o = m.getBrain().getMemoryInternal(MemoryModuleType.ATTACK_TARGET);
		if (o != null && o.isPresent()) {
			return o.get();
		}
		return m.getTarget();
	}

	static double quantil(List<Double> ordenados, double q) {
		if (ordenados.isEmpty()) {
			return -1.0;
		}
		int k = (int) Math.min(ordenados.size() - 1, Math.floor(q * (ordenados.size() - 1) + 0.5));
		return ordenados.get(k);
	}
}
