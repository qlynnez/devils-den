package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.carros.Carro;
import com.devilsden.carros.DesenhoDoModelo;
import com.devilsden.carros.Militares;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.ruinas.BlocosRuinas;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A vitrine dos VEÍCULOS MILITARES (M4A4, 15/10/2026; o plano dos militares, 2, "D/VitrineMilitar.java"), debaixo de {@code /dd militar}:
 * <pre>
 * /dd militar vitrine           limpa um pátio de concreto a sudeste de quem chamou (120 x 180 blocos, o ar limpo até 16 de altura) e
 *                               põe os militares lado a lado, de nariz para o norte: cada coluna um tipo (o jipe, o caminhão, o
 *                               blindado, o helicóptero, o caça), cada linha um grau (o parado, o avariado, o destruído) de duas bases
 *                               (duas famílias de cor e de camuflagem); na última faixa, os dois aviões de transporte (o curto e o
 *                               longo) com a pintura militar
 * /dd militar vitrine SEMENTE   o mesmo, com as bases e os veículos de outra semente
 * /dd militar ir N VISTA DIST ALT  a câmera no veículo N da última vitrine (0 a 29: a linha x 5 + a coluna; 30 e 31 os transportes),
 *                               nas vistas lado, frente, tras, diagonal, diagonal_tras e cima, a DIST blocos e ALT acima do pátio
 * </pre>
 * Cada veículo vai no mundo pelo Militares.colocarInteiro (o Estacionar de cada chunk que ele toca, como no mundo de verdade). A
 * mensagem diz quantos veículos e quantos ficaram sem o bloco do meio (tem de ser 0). ⚠ Escreve no mundo de teste.
 */
final class VitrineMilitar {
	private static final int FLAGS = Block.UPDATE_CLIENTS;
	private static final int AR = 16;
	private static final int MARGEM = 8;
	/** O passo das colunas e das linhas (blocos). */
	private static final int COLUNA = 24;
	private static final int LINHA = 22;
	private static final int LARGURA = COLUNA * 5;
	/** As seis linhas dos tipos (3 graus x 2 bases) e a faixa do transporte. */
	private static final int FUNDO = LINHA * 6 + 48;
	/** O rumo: o nariz para o norte (-z). */
	private static final float RUMO = 180;

	private VitrineMilitar() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("militar").then(Commands.literal("vitrine")
				.executes(ctx -> vitrine(ctx, 20261015L))
				.then(Commands.argument("semente", IntegerArgumentType.integer()).executes(ctx -> vitrine(ctx, IntegerArgumentType.getInteger(ctx,
						"semente")))))
				.then(Commands.literal("ir").then(Commands.argument("n", IntegerArgumentType.integer(0, 31))
						.then(Commands.argument("vista", StringArgumentType.word()).then(Commands.argument("dist", IntegerArgumentType.integer(0, 400))
								.then(Commands.argument("alt", IntegerArgumentType.integer(-10, 200)).executes(VitrineMilitar::ir))))))));
	}

	/** A última vitrine: o y do pátio e o meio de cada veículo (os 30 e os 2 transportes). */
	private record Ultima(int y, double[][] meios) {
	}

	private static volatile Ultima ultima;

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Ultima u = ultima;
		if (u == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] rode antes a /dd militar vitrine (o ir lê a última vitrine)"));
			return 0;
		}
		int n = IntegerArgumentType.getInteger(ctx, "n");
		String vista = StringArgumentType.getString(ctx, "vista");
		int dist = IntegerArgumentType.getInteger(ctx, "dist");
		int alt = IntegerArgumentType.getInteger(ctx, "alt");
		double[] alvo = {u.meios()[n][0], u.y() + 1.5, u.meios()[n][2]};
		double dx = switch (vista) {
			case "lado" -> -1;
			case "frente", "tras", "cima" -> 0;
			default -> -Math.sqrt(0.5);
		};
		double dz = switch (vista) {
			case "lado" -> 0;
			case "frente" -> -1;
			case "tras" -> 1;
			case "cima" -> 0.001;
			case "diagonal_tras" -> Math.sqrt(0.5);
			default -> -Math.sqrt(0.5);
		};
		double camX = alvo[0] + dx * dist;
		double camZ = alvo[2] + dz * dist;
		double camY = u.y() + alt;
		float yaw = (float) Math.toDegrees(Math.atan2(-(alvo[0] - camX), alvo[2] - camZ));
		double horizontal = Math.hypot(alvo[0] - camX, alvo[2] - camZ);
		float pitch = "cima".equals(vista) ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvo[1], Math.max(0.01, horizontal)));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] militar ir %d: %s, a %d blocos, %d acima do pátio", n, vista, dist, alt);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int vitrine(CommandContext<CommandSourceStack> ctx, long semente) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int px = jogador.getBlockX();
		int py = jogador.getBlockY();
		int pz = jogador.getBlockZ();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockState concreto = BlocosRuinas.CONCRETO.defaultBlockState();
		BlockState ar = Blocks.AIR.defaultBlockState();
		int x0 = px + MARGEM;
		int z0 = pz + MARGEM;
		for (int x = x0 - 2; x <= x0 + LARGURA + 2; x++) {
			for (int z = z0 - 2; z <= z0 + FUNDO + 2; z++) {
				level.setBlock(pos.set(x, py - 1, z), concreto, FLAGS);
				for (int y = 0; y <= AR; y++) {
					if (!level.getBlockState(pos.set(x, py + y, z)).isAir()) {
						level.setBlock(pos, ar, FLAGS);
					}
				}
			}
		}
		List<Carro> postos = new ArrayList<>();
		double[][] meios = new double[32][];
		long[] bases = {semente * 31 + 7, semente * 31 + 1013};
		for (int b = 0; b < bases.length; b++) {
			for (int grau = 0; grau <= Militares.DESTRUIDO; grau++) {
				int linha = b * 3 + grau;
				for (int k = 0; k < Militares.TIPOS.size(); k++) {
					TipoDeCarro t = Militares.TIPOS.get(k);
					double cx = x0 + k * COLUNA + COLUNA / 2.0;
					double cz = z0 + linha * LINHA + LINHA / 2.0;
					Carro c = Militares.montar(t, cx, cz, py, RUMO, grau, bases[b], semente * 7919L + linha * 101L + k);
					Militares.colocarInteiro(level, c);
					meios[postos.size()] = new double[] {cx, cz};
					postos.add(c);
				}
			}
		}
		int secoes = 0;
		for (int n = 1; n <= 2; n++) {
			double cx = x0 + (n == 1 ? 30 : 90);
			double cz = z0 + LINHA * 6 + 24;
			Militares.Transporte tr = Militares.transporte(n, cx, cz, py, RUMO, 0, bases[n - 1], semente * 13 + n);
			tr.colocarInteiro(level);
			secoes += tr.secoes().size();
			meios[29 + n] = new double[] {cx, 0, cz};
		}
		for (int i = 0; i < 30; i++) {
			meios[i] = new double[] {meios[i][0], 0, meios[i][1]};
		}
		ultima = new Ultima(py, meios);
		int semMeio = 0;
		for (Carro c : postos) {
			if (!Pegada.temMeio(c)) {
				semMeio++;
				DevilsDenDev.LOGGER.warn("[dd] vitrine militar: o {} em ({}, {}) ficou sem o bloco do meio", c.tipo().nome(), c.x(), c.z());
			}
		}
		DesenhoDoModelo.soltar();
		String texto = String.format(Locale.ROOT,
				"[dd] vitrine militar: %d veículos (5 tipos x 3 graus x 2 bases), %d sem o bloco do meio, e os 2 transportes (%d seções); o pátio de"
						+ " (%d, %d) a (%d, %d), y %d; as colunas: jipe, caminhão, blindado, helicóptero, caça; as linhas: o parado, o avariado, o"
						+ " destruído (a 1ª base) e de novo (a 2ª)",
				postos.size(), semMeio, secoes, x0, z0, x0 + LARGURA, z0 + FUNDO, py);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return postos.size();
	}
}
