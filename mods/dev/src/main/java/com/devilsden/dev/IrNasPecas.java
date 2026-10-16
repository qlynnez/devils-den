package com.devilsden.dev;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Frota;
import com.devilsden.carros.JuntoDosCarros;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * As PEÇAS SOLTAS junto dos carros (16/10/2026, JuntoDosCarros), debaixo de {@code /dd pecas}:
 * <pre>
 * /dd pecas ir TIPO INDICE VISTA DIST ALT   a câmera no INDICE-ésimo lugar (o sorteado) de uma peça do TIPO, do mais perto ao mais
 *                                           longe: roda (a de carro, junto do sem rodas), roda_grande (a do caminhão e do ônibus),
 *                                           porta, capo, para_choque, miudezas, acostamento (o pneu solto da rodovia), pilha (os pneus
 *                                           empilhados do posto) ou qualquer. VISTA: diagonal (de 3/4, do alto), lado ou cima
 * /dd pecas contar RAIO                     as peças que ESTÃO no mundo (os blocos do meio com a ficha de uma peça nos chunks
 *                                           carregados a até RAIO blocos), por tipo
 * </pre>
 * O ir é pela conta (as estradas e os postos a até 2.000 blocos: não gera terreno): o lugar é o sorteado, e o mundo pode ter posto a peça
 * num lugar de reserva (o outro lado do carro, mais perto) ou recusado (o chão torto, a parede, o meio bloco). O contar diz o que entrou.
 */
final class IrNasPecas {
	private static final int RAIO = 2000;

	private IrNasPecas() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("pecas")
				.then(Commands.literal("ir").then(Commands.argument("tipo", StringArgumentType.word())
						.then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
								.then(Commands.argument("vista", StringArgumentType.word())
										.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 200))
												.then(Commands.argument("altura", IntegerArgumentType.integer(0, 200)).executes(IrNasPecas::ir)))))))
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(16, 512)).executes(IrNasPecas::contar)))));
	}

	/** O tipo da peça no filtro do comando. */
	private static boolean serve(String filtro, Carro p, boolean doAcostamento, boolean doPosto) {
		return switch (filtro) {
			case "roda" -> p.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO && !doAcostamento && !doPosto;
			case "roda_grande" -> p.tipo() == TipoDeCarro.PECA_RODA;
			case "porta" -> p.tipo() == TipoDeCarro.PECA_PORTA_DE_CARRO;
			case "capo" -> p.tipo() == TipoDeCarro.PECA_CAPO;
			case "para_choque" -> p.tipo() == TipoDeCarro.PECA_PARA_CHOQUE;
			case "miudezas" -> p.tipo() == TipoDeCarro.PECA_MIUDEZAS;
			case "acostamento" -> doAcostamento;
			case "pilha" -> p.tipo() == TipoDeCarro.PECA_PNEUS_EMPILHADOS;
			default -> true;
		};
	}

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		String filtro = StringArgumentType.getString(ctx, "tipo");
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		int altura = IntegerArgumentType.getInteger(ctx, "altura");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Carro> achadas = new ArrayList<>();
		Set<Long> vistas = new HashSet<>();
		for (Trecho t : rodovias.trechosPerto(px - RAIO, pz - RAIO, px + RAIO, pz + RAIO)) {
			for (Carro c : Frota.daEstrada(rodovias, t)) {
				for (JuntoDosCarros.Solta s : JuntoDosCarros.doCarro(c)) {
					if (serve(filtro, s.primeiro(), false, false) && vistas.add(s.primeiro().semente())) {
						achadas.add(s.primeiro());
					}
				}
			}
			if (filtro.equals("acostamento") || filtro.equals("qualquer")) {
				for (JuntoDosCarros.Solta s : JuntoDosCarros.daRodovia(t, rodovias.greide(), rodovias.desgaste())) {
					if (vistas.add(s.primeiro().semente())) {
						achadas.add(s.primeiro());
					}
				}
			}
		}
		if (filtro.equals("pilha") || filtro.equals("qualquer")) {
			int r = 600;
			for (Planta planta : rodovias.plantasPerto(px - r, pz - r, px + r, pz + r)) {
				for (Predio p : planta.predios()) {
					if (p.tipo() != Predio.Tipo.POSTO) {
						continue;
					}
					for (JuntoDosCarros.Solta s : JuntoDosCarros.doPosto(p, rodovias.volume(p, planta.explosoes()))) {
						if (serve(filtro, s.primeiro(), false, true) && vistas.add(s.primeiro().semente())) {
							achadas.add(s.primeiro());
						}
					}
				}
			}
		}
		achadas.sort((a, b) -> Double.compare(Math.hypot(a.x() - px, a.z() - pz), Math.hypot(b.x() - px, b.z() - pz)));
		if (achadas.size() <= indice) {
			ctx.getSource().sendFailure(Component.literal("[dd] só há " + achadas.size() + " peças '" + filtro + "' a até " + RAIO + " blocos"));
			return 0;
		}
		Carro p = achadas.get(indice);
		double ax = p.x();
		double az = p.z();
		double ay = p.chao() + 0.3;
		double camX;
		double camZ;
		boolean cima = vista.equals("cima");
		double ra = Math.toRadians(p.rumo());
		switch (vista) {
			case "lado" -> {
				camX = ax - Math.cos(ra) * distancia;
				camZ = az - Math.sin(ra) * distancia;
			}
			case "cima" -> {
				camX = ax;
				camZ = az;
			}
			default -> {
				camX = ax + distancia * 0.7;
				camZ = az + distancia * 0.7;
			}
		}
		double camY = p.chao() + altura;
		double horizontal = Math.hypot(ax - camX, az - camZ);
		float pitch = cima ? 90 : (float) Math.toDegrees(Math.atan2(camY + 1.62 - ay, Math.max(0.01, horizontal)));
		float yaw = cima ? 0 : (float) Math.toDegrees(Math.atan2(-(ax - camX), az - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] peça '%s' %d: %s em (%.1f, %.1f, %.1f), rodas %d, extras %d; %.0f blocos daqui (o lugar sorteado: "
				+ "o mundo pode ter usado um de reserva ou recusado; /dd pecas contar diz o que entrou)", filtro, indice, p.tipo().nome(), ax, p.chao(), az,
				p.rodas(), p.extras(), Math.hypot(ax - px, az - pz));
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		ServerLevel level = fonte.getLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		Map<String, Integer> porTipo = new TreeMap<>();
		int carros = 0;
		for (int cx = (centro.getX() - raio) >> 4; cx <= (centro.getX() + raio) >> 4; cx++) {
			for (int cz = (centro.getZ() - raio) >> 4; cz <= (centro.getZ() + raio) >> 4; cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				if (chunk == null) {
					continue;
				}
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					if (!(be instanceof CarroBlockEntity c)) {
						continue;
					}
					if (JuntoDosCarros.TIPOS.contains(c.tipo()) || c.tipo() == TipoDeCarro.PECA_RODA) {
						porTipo.merge(c.tipo().nome(), 1, Integer::sum);
					} else {
						carros++;
					}
				}
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] peças soltas a até %d blocos (chunks carregados): %s; os outros veículos: %d", raio, porTipo,
				carros);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
