package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.BlocosRuinas;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * A VITRINE DA 4R (/dd decoracao4r vitrine; a frente 4R, 10/11/2026): o tablado de concreto com uma fileira por bloco da 4R (BlocosDa4R),
 * cada estado (até 16 por fileira, os primeiros da lista dos estados com a frente para o oeste, de onde vem a câmera) num bloco, a parede de
 * concreto atrás (no leste) para os de parede. Nada flutua: o chão de concreto embaixo de cada um. Desde 12/11/2026, uma fileira a cada 16
 * em x, com o corredor da câmera limpo (o chão e o ar até 7 de alto): com 4, a câmera ficava atrás das paredes da fileira de antes e a foto
 * mostrava só os pilares dela.
 * <pre>
 * /dd decoracao4r vitrine        o tablado (a 6 ao sul de quem chama, uma fileira a cada 16 em x)
 * /dd decoracao4r vitrine ver N  a câmera do oeste para a fileira N
 * </pre>
 */
final class VitrineDa4R {
	static final int POR_FILEIRA = 16;
	/** A distância entre as fileiras em x (o corredor da câmera cabe entre a parede de uma e os estados da outra). */
	static final int ENTRE_FILEIRAS = 16;
	static volatile int[] canto;

	private VitrineDa4R() {
	}

	/** Os estados da fileira de um bloco: a frente para o oeste, os primeiros POR_FILEIRA. */
	static List<BlockState> estados(Block b) {
		List<BlockState> l = new ArrayList<>();
		for (BlockState s : b.getStateDefinition().getPossibleStates()) {
			if (s.hasProperty(HorizontalDirectionalBlock.FACING) && s.getValue(HorizontalDirectionalBlock.FACING) != Direction.WEST) {
				continue;
			}
			l.add(s);
			if (l.size() >= POR_FILEIRA) {
				break;
			}
		}
		return l;
	}

	static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x0 = jogador.getBlockX();
		int y0 = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 6;
		canto = new int[] {x0, y0, z0};
		List<Block> blocos = BlocosDa4R.todos();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int n = 0; n < blocos.size(); n++) {
			List<BlockState> l = estados(blocos.get(n));
			int x = x0 + ENTRE_FILEIRAS * n;
			// o corredor da câmera, do oeste da fileira até a parede: o chão de concreto e o ar até 7 de alto
			for (int dx = -(ENTRE_FILEIRAS - 1); dx <= 1; dx++) {
				for (int z = z0 - 2; z <= z0 + 2 * l.size(); z++) {
					level.setBlock(pos.set(x + dx, y0 - 1, z), BlocosRuinas.CONCRETO.defaultBlockState(), 2);
					for (int y = y0; y <= y0 + 7; y++) {
						level.setBlock(pos.set(x + dx, y, z), Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
			for (int i = 0; i < l.size(); i++) {
				int z = z0 + 2 * i;
				// a parede atrás (no leste), para o que se encosta
				for (int y = y0; y <= y0 + 2; y++) {
					level.setBlock(pos.set(x + 1, y, z), BlocosRuinas.CONCRETO.defaultBlockState(), 2);
				}
				level.setBlock(pos.set(x, y0, z), l.get(i), 2);
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] decoracao4r vitrine: %d fileiras em (%d, %d, %d)", blocos.size(), x0, y0, z0);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		int n = IntegerArgumentType.getInteger(ctx, "n");
		if (canto == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] decoracao4r: a vitrine ainda não foi posta"));
			return 0;
		}
		List<Block> blocos = BlocosDa4R.todos();
		if (n >= blocos.size()) {
			ctx.getSource().sendFailure(Component.literal("[dd] decoracao4r: só há " + blocos.size() + " fileiras"));
			return 0;
		}
		int x = canto[0] + ENTRE_FILEIRAS * n;
		int k = estados(blocos.get(n)).size();
		double z = canto[2] + k - 0.5;
		// a câmera no corredor, longe o bastante para a fileira inteira caber no quadro (2 blocos por estado) e antes da parede da fileira de antes
		double d = Math.min(ENTRE_FILEIRAS - 2.5, 3 + k * 0.65);
		double pes = canto[1] + 0.5 + d * 0.3;
		float pitch = (float) Math.toDegrees(Math.atan2(pes + 1.62 - (canto[1] + 0.5), d));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), x + 0.5 - d, pes, z, -90, pitch);
		String nome = blocos.get(n).getDescriptionId();
		String texto = "[dd] decoracao4r vitrine " + n + ": " + nome + " (" + k + " estados)";
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** As propriedades do bloco (para o texto). */
	static String propriedades(Block b) {
		List<String> l = new ArrayList<>();
		for (Property<?> p : b.getStateDefinition().getProperties()) {
			l.add(p.getName());
		}
		return String.join(", ", l);
	}
}
