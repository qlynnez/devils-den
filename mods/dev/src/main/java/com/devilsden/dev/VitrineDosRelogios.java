package com.devilsden.dev;

import java.util.Locale;

import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.Relogio;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A VITRINE DOS RELÓGIOS (a F1 da rota nova, 27/11/2026; /dd decoracao4r relogios): a mistura pelo cliente (a lista de modelos do blockstate,
 * que o jogo sorteia pela posição) só aparece numa GRADE do mesmo estado. Uma parede de concreto de leste a oeste, com as grades de N × N na
 * face norte dela, uma ao lado da outra (3 blocos de vão): 0, o relógio de parede INTEIRO; 1, o relógio de parede GASTO; 2, o relógio de ponto
 * INTEIRO (a variante 0, de vidro); 3, o relógio de ponto GASTO; 4, o relógio das Ruínas (a estação, a torre e a rotatória: o cubo com o
 * mostrador), a hora 0, sem parede (o cubo é cheio). Tudo de frente para o norte, de onde vem a câmera; o chão de concreto embaixo de tudo
 * (nada flutua: os de parede encostam nela; o das Ruínas fica numa coluna de cubos). ⚠ Escreve no mundo de teste.
 * <pre>
 * /dd decoracao4r relogios         as grades (a parede a 8 blocos ao sul de quem chama)
 * /dd decoracao4r relogios ver G D a câmera a D blocos ao norte do meio da grade G, na altura do meio dela, olhando para o sul
 * </pre>
 */
final class VitrineDosRelogios {
	/** O lado da grade (N × N relógios). */
	static final int N = 6;
	/** O vão entre as grades (blocos). */
	static final int VAO = 3;
	/** As grades: o de parede inteiro e gasto, o de ponto inteiro e gasto, o das Ruínas. */
	static final int GRADES = 5;
	private static final String[] NOMES = {"o relógio de parede INTEIRO", "o relógio de parede GASTO", "o relógio de ponto INTEIRO (a variante 0)",
			"o relógio de ponto GASTO (a variante 0)", "o relógio das Ruínas (a hora 0)"};
	/** O canto oeste de baixo da 1ª grade (a célula do relógio; a parede fica 1 ao sul). */
	static volatile int[] canto;

	private VitrineDosRelogios() {
	}

	/** O estado da grade g. */
	static BlockState estado(int g) {
		return switch (g) {
			case 0 -> BlocosDaDecoracao.bloco(Mobilia.RELOGIO_DE_PAREDE).estado(0, Mobilia.Estado.INTEIRO);
			case 1 -> BlocosDaDecoracao.bloco(Mobilia.RELOGIO_DE_PAREDE).estado(0, Mobilia.Estado.GASTO);
			case 2 -> BlocosDaDecoracao.bloco(Mobilia.RELOGIO_DE_PONTO).estado(0, Mobilia.Estado.INTEIRO, 0);
			case 3 -> BlocosDaDecoracao.bloco(Mobilia.RELOGIO_DE_PONTO).estado(0, Mobilia.Estado.GASTO, 0);
			default -> BlocosRuinas.RELOGIO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH).setValue(Relogio.HORA, 0);
		};
	}

	static int montar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x0 = jogador.getBlockX() - (GRADES * (N + VAO)) / 2;
		int y0 = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 8;
		canto = new int[] {x0, y0, z0};
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int largura = GRADES * (N + VAO);
		// o chão de concreto e o ar da frente (o corredor da câmera, até 13 blocos ao norte), a parede atrás (ao sul) com 1 acima da grade
		for (int x = x0 - VAO; x <= x0 + largura; x++) {
			for (int z = z0 - 13; z <= z0 + 1; z++) {
				level.setBlock(pos.set(x, y0 - 1, z), BlocosRuinas.CONCRETO.defaultBlockState(), 2);
				for (int y = y0; y <= y0 + N + 2; y++) {
					level.setBlock(pos.set(x, y, z), z == z0 + 1 && y <= y0 + N ? BlocosRuinas.CONCRETO.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}
		for (int g = 0; g < GRADES; g++) {
			BlockState s = estado(g);
			int xg = x0 + g * (N + VAO);
			for (int i = 0; i < N; i++) {
				for (int j = 0; j < N; j++) {
					level.setBlock(pos.set(xg + i, y0 + j, z0), s, 2);
				}
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] decoracao4r relogios: %d grades de %d x %d em (%d, %d, %d); a parede no z %d", GRADES, N, N, x0,
				y0, z0, z0 + 1);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * O RELÓGIO MAIS PERTO no mundo (a revisão da F1, 28/11/2026: as buscas da conta não mostravam o mostrador da estação, da torre nem do
	 * escritório): varre os chunks carregados a até RAIO de quem chama (a altura, metade disso), acha o bloco mais perto e põe a câmera a D
	 * blocos na frente do mostrador (o rumo do bloco), na altura dele, olhando para ele. O relógio de ponto do chão (o caído, as variantes 8 a 11)
	 * fica de fora.
	 */
	static int perto(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		String qual = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "bloco");
		net.minecraft.world.level.block.Block alvo = switch (qual) {
			case "relogio" -> BlocosRuinas.RELOGIO;
			case "relogio_de_parede" -> BlocosDaDecoracao.bloco(Mobilia.RELOGIO_DE_PAREDE);
			case "relogio_de_ponto" -> BlocosDaDecoracao.bloco(Mobilia.RELOGIO_DE_PONTO);
			default -> null;
		};
		if (alvo == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] decoracao4r perto: relogio, relogio_de_parede ou relogio_de_ponto"));
			return 0;
		}
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		int d = IntegerArgumentType.getInteger(ctx, "distancia");
		BlockPos c = jogador.blockPosition();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockPos melhor = null;
		double d2 = Double.MAX_VALUE;
		for (int dx = -raio; dx <= raio; dx++) {
			for (int dz = -raio; dz <= raio; dz++) {
				if (!level.hasChunkAt(pos.set(c.getX() + dx, c.getY(), c.getZ() + dz))) {
					continue;
				}
				for (int dy = -raio / 2; dy <= raio / 2; dy++) {
					BlockState s = level.getBlockState(pos.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz));
					if (!s.is(alvo) || s.hasProperty(com.devilsden.decoracao.bloco.BlocoMovelComVariante.VARIANTE)
							&& s.getValue(com.devilsden.decoracao.bloco.BlocoMovelComVariante.VARIANTE) >= 8) {
						continue;
					}
					double q = (double) dx * dx + dy * dy + dz * dz;
					if (q < d2) {
						d2 = q;
						melhor = pos.immutable();
					}
				}
			}
		}
		if (melhor == null) {
			String falha = "[dd] decoracao4r perto: só há 0 (" + qual + ") a até " + raio + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Direction f = level.getBlockState(melhor).getValue(HorizontalDirectionalBlock.FACING);
		// o mostrador: o de parede no meio da caixa (y 10/16), o das Ruínas no meio do cubo; o olho 1,62 acima do pé
		double meio = qual.equals("relogio") ? 0.5 : 0.62;
		double x = melhor.getX() + 0.5 + f.getStepX() * (d + 0.5);
		double z = melhor.getZ() + 0.5 + f.getStepZ() * (d + 0.5);
		double y = melhor.getY() + meio - 1.62;
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, x, y, z, f.getOpposite().toYRot(), 0);
		BlockPos m = melhor;
		String texto = String.format(Locale.ROOT, "[dd] decoracao4r perto %s: em (%d, %d, %d), virado para %s, a câmera a %d blocos", qual, m.getX(),
				m.getY(), m.getZ(), f.getName(), d);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		if (canto == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] decoracao4r: a vitrine dos relógios ainda não foi posta"));
			return 0;
		}
		int g = IntegerArgumentType.getInteger(ctx, "grade");
		int d = IntegerArgumentType.getInteger(ctx, "distancia");
		double x = canto[0] + g * (N + VAO) + N / 2.0;
		// o olho (1,62 acima do pé) na altura do meio da grade, a d blocos da face dos relógios (a face norte da célula, z0)
		double y = canto[1] + N / 2.0 - 1.62;
		double z = canto[2] - d;
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), x, y, z, 0, 0);
		String texto = String.format(Locale.ROOT, "[dd] decoracao4r relogios ver %d a %d blocos: %s", g, d, NOMES[g]);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
