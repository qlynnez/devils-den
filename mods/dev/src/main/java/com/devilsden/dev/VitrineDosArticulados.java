package com.devilsden.dev;

import java.util.List;

import com.devilsden.carros.Articulados;
import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

/**
 * A VITRINE DOS ARTICULADOS (a frente F6 da rota nova, 28/11/2026; o roteiro rota-f6): o ônibus articulado de 2 partes e o de 3 partes
 * MONTADOS (Articulados.vitrineMontada: a corrente, as sanfonas, a de nariz no chão e a de lado), lado a lado num chão de pedra no ar, cada um
 * na pose do mundo ou da F6 (o reto, o dobrado, o canivete, a sanfona rasgada, a desengatada, a tombada). O de 3 partes só aparece aqui até a
 * megalópole (a 8.18b). A vitrine da 4C (as duas caixas soltas, VitrineDa4C) não muda.
 * <pre>
 * /dd articulados vitrine            monta a fileira (60 blocos ao sul da da 4C, no y 150; 14 itens)
 * /dd articulados vitrine ver K VISTA DIST ALT   a câmera na junta de trás do item K
 * /dd articulados motivos            os motivos das variações que não couberam até aqui (Articulados.motivos), no log
 * </pre>
 */
final class VitrineDosArticulados {
	static final int X0 = -2320;
	static final int Y = 150;
	static final int Z = -4573;
	static final int PASSO = 24;
	/** O chão de cada item: de MEIO blocos de cada lado em x e, em z, de ANTES à frente da caixa da frente a DEPOIS atrás dela (o rumo 180). */
	static final int MEIO = 11;
	static final int ANTES = 8;
	static final int DEPOIS = 25;
	/** O rumo dos ônibus: a frente para -z, as caixas de trás para +z. */
	static final float RUMO = 180;

	private VitrineDosArticulados() {
	}

	static List<Articulados.Montado> itens() {
		return Articulados.vitrineMontada(X0 + 0.5, PASSO, Z + 0.5, Y, RUMO);
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		// o K da vitrine é o "indice" da câmera do /dd (IrNaColeta.camera: INDICE VISTA DIST ALT)
		dispatcher.register(Commands.literal("dd").then(Commands.literal("articulados").then(Commands.literal("vitrine")
				.executes(VitrineDosArticulados::montar).then(Commands.literal("ver").then(IrNaColeta.camera(VitrineDosArticulados::ver))))));
		// os motivos das variações que não couberam até aqui, no mundo do jogo (a medida do ArticuladosTest: Articulados.motivos)
		dispatcher.register(Commands.literal("dd").then(Commands.literal("articulados").then(Commands.literal("motivos").executes(c -> {
			String texto = "[dd] articulados motivos: " + com.devilsden.carros.Articulados.motivos();
			DevilsDenDev.LOGGER.info(texto);
			c.getSource().sendSuccess(() -> Component.literal(texto), false);
			return 1;
		}))));
	}

	private static int montar(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		List<Articulados.Montado> l = itens();
		for (int k = 0; k < l.size(); k++) {
			int cx = X0 + k * PASSO;
			for (int x = cx - MEIO; x <= cx + MEIO; x++) {
				for (int z = Z - ANTES; z <= Z + DEPOIS; z++) {
					level.setBlock(pos.set(x, Y - 1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
					for (int y = Y; y < Y + 8; y++) {
						level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
			Articulados.Montado it = l.get(k);
			// as caixas da frente para trás (a junta: a célula de duas caixas fica com a primeira, como no mundo)
			for (int i = 0; i < it.caixas().size(); i++) {
				Carro c = it.caixas().get(i);
				for (int chx = Math.floorDiv(cx - MEIO, 16); chx <= Math.floorDiv(cx + MEIO, 16); chx++) {
					for (int chz = Math.floorDiv(Z - ANTES, 16); chz <= Math.floorDiv(Z + DEPOIS, 16); chz++) {
						Estacionar.colocar(level, c, it.poses().get(i), chx * 16, chz * 16, pos, null);
					}
				}
			}
		}
		String texto = "[dd] articulados vitrine: " + l.size() + " itens de (" + X0 + ", " + Y + ", " + Z + ") a cada " + PASSO + " blocos em x";
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		int k = IntegerArgumentType.getInteger(ctx, "indice");
		List<Articulados.Montado> l = itens();
		if (k >= l.size()) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vitrine tem " + l.size() + " itens"));
			return 0;
		}
		Articulados.Montado it = l.get(k);
		// a junta de trás: o meio entre as duas últimas caixas (a sanfona, a desengatada, a tombada), de frente para a lateral (o rumo da frente)
		List<Carro> c = it.caixas();
		Carro a = c.get(c.size() - 2);
		Carro b = c.get(c.size() - 1);
		return IrNaColeta.voar(ctx, jogador, new double[] {(a.x() + b.x()) / 2, Y, (a.z() + b.z()) / 2}, c.get(0).rumo(), it.cena(),
				"articulados vitrine " + k);
	}
}
