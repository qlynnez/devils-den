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
 * concreto atrás (no leste) para os de parede. Nada flutua: o chão de concreto embaixo de cada um.
 * <pre>
 * /dd decoracao4r vitrine        o tablado (a 6 ao sul de quem chama, uma fileira a cada 4 em x)
 * /dd decoracao4r vitrine ver N  a câmera do oeste para a fileira N
 * </pre>
 */
final class VitrineDa4R {
	static final int POR_FILEIRA = 16;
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
			int x = x0 + 4 * n;
			for (int i = 0; i < l.size(); i++) {
				int z = z0 + 2 * i;
				for (int dx = -1; dx <= 1; dx++) {
					level.setBlock(pos.set(x + dx, y0 - 1, z), BlocosRuinas.CONCRETO.defaultBlockState(), 2);
					for (int y = y0; y <= y0 + 3; y++) {
						level.setBlock(pos.set(x + dx, y, z), Blocks.AIR.defaultBlockState(), 2);
					}
				}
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
		int x = canto[0] + 4 * n;
		int k = estados(blocos.get(n)).size();
		double z = canto[2] + k - 0.5;
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), x - 5.5, canto[1] + 1.5, z, -90, 20);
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
