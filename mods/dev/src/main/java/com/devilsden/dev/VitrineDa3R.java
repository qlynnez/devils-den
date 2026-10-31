package com.devilsden.dev;

import java.util.Locale;

import com.devilsden.ruinas.BlocosDaRua;
import com.devilsden.ruinas.BlocosDaRua2R;
import com.devilsden.ruinas.BlocosDaRua3R;
import com.devilsden.ruinas.BlocosRuinas;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A VITRINE DA 3R (a decoração parte 3, a onda 3, 31/10/2026): <code>/dd rua3r vitrine</code> monta, no chão debaixo de quem chama, as formas
 * dos blocos novos da 3R em fileiras (para o norte a câmera, cada fileira 15 blocos mais ao sul): 0 os cartazes na parede (as 6 formas, as
 * imagens e os pictogramas), 1 o anel no poste e o tapume com o cartaz, 2 o andaime (inteiro, as tiras, furado, sem a tela) e o caído, 3 a
 * caçamba (os 5 estados nas 5 cores), 4 a coluna do coreto e o pneu-placa, 5 a defensa (as 7 formas e os 4 ângulos), 6 a cruz (as 7
 * formas), 7 a guarita e as vagas pintadas. <code>/dd rua3r vitrine ver N</code> põe a câmera de frente para a fileira N.
 */
final class VitrineDa3R {
	private static final int FLAGS = Block.UPDATE_CLIENTS;
	private static BlockPos origem;
	static final int FILEIRAS = 8;
	private static final int[] LARGURAS = {36, 26, 26, 30, 28, 26, 14, 20};

	private VitrineDa3R() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("rua3r").then(Commands.literal("vitrine").executes(VitrineDa3R::montar)
				.then(Commands.literal("ver").then(Commands.argument("fileira", IntegerArgumentType.integer(0, FILEIRAS - 1)).executes(VitrineDa3R::ver))))));
	}

	private static BlockState virado(Block b, Direction d) {
		return b.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d);
	}

	private static void por(ServerLevel level, int x, int y, int z, BlockState s) {
		level.setBlock(new BlockPos(x, y, z), s, FLAGS);
	}

	private static int montar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x0 = jogador.getBlockX();
		int y0 = jogador.getBlockY();
		int z0 = jogador.getBlockZ();
		origem = new BlockPos(x0, y0, z0);
		for (int x = x0 - 4; x <= x0 + 40; x++) {
			for (int z = z0 - 14; z <= z0 + FILEIRAS * 15 + 4; z++) {
				for (int y = y0; y <= y0 + 8; y++) {
					level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), FLAGS);
				}
				level.setBlock(new BlockPos(x, y0 - 1, z), Blocks.GRAY_CONCRETE.defaultBlockState(), FLAGS);
			}
		}
		Direction n = Direction.NORTH;
		// 0. os cartazes: a parede de concreto ao sul, os cartazes de frente para o norte
		int z = z0;
		for (int x = x0; x < x0 + 36; x++) {
			for (int y = y0; y <= y0 + 2; y++) {
				por(level, x, y, z + 1, BlocosRuinas.CONCRETO.defaultBlockState());
			}
		}
		for (int i = 0; i < 18; i++) {
			por(level, x0 + 2 * i, y0, z, virado(BlocosDaRua3R.CARTAZ_COLADO, n).setValue(BlocosDaRua3R.IMAGEM, i).setValue(BlocosDaRua3R.FORMA_6, i % 6));
			if (i < 12) {
				por(level, x0 + 2 * i, y0 + 1, z, virado(BlocosDaRua3R.CARTAZ_COLADO, n).setValue(BlocosDaRua3R.IMAGEM, i).setValue(BlocosDaRua3R.FORMA_6, (i + 3) % 6));
			}
		}
		// 1. o anel no poste (inteiro e rasgado) e o tapume (os 3 materiais, com e sem cartaz, a tábua arrancada)
		z = z0 + 15;
		for (int k = 0; k < 2; k++) {
			for (int y = y0; y <= y0 + 3; y++) {
				por(level, x0 + 3 * k, y, z, BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
			}
			por(level, x0 + 3 * k, y0 + 1, z, virado(BlocosDaRua3R.CARTAZ_NO_POSTE, n).setValue(BlocosDaRua3R.IMAGEM_12, 3 + k * 4)
					.setValue(BlocosDaRua3R.ESTADO_2, k));
		}
		for (int m = 0; m < 3; m++) {
			for (int k = 0; k < 2; k++) {
				int x = x0 + 8 + m * 6 + k * 2;
				for (int c = 0; c < 2; c++) {
					BlockState t = virado(BlocosDaRua3R.TAPUME, n).setValue(BlocosDaRua3R.MATERIAL_3, m).setValue(BlocosDaRua3R.ESTADO_2, k == 1 && c == 0 ? 1 : 0)
							.setValue(BlocosDaRua3R.CARTAZ_NO_TAPUME, k == 0 ? 1 + m * 3 : 0);
					por(level, x + c, y0, z, t.setValue(BlocosDaRua.CIMA, false));
					por(level, x + c, y0 + 1, z, t.setValue(BlocosDaRua.CIMA, true));
				}
			}
		}
		// 2. o andaime: 4 quadros de largo por 3 de alto (a tela inteira, as tiras, furada, sem a tela) e o caído (as 3 formas, as 3 cores)
		z = z0 + 30;
		for (int tela = 1; tela <= 4; tela++) {
			int xa = x0 + (tela - 1) * 5;
			for (int i = 0; i < 4; i++) {
				for (int y = 0; y < 3; y++) {
					por(level, xa + i, y0 + y, z, virado(BlocosDaRua3R.ANDAIME, n).setValue(BlocosDaRua3R.TUBO, i % 2 == 0 || i == 3)
							.setValue(BlocosDaRua3R.PRANCHA, y == 2).setValue(BlocosDaRua3R.TELA, tela % 4).setValue(BlocosDaRua3R.COR_3, (tela - 1) % 3));
				}
			}
		}
		for (int f = 0; f < 3; f++) {
			por(level, x0 + 21 + 2 * f, y0, z, virado(BlocosDaRua3R.ANDAIME_CAIDO, n).setValue(BlocosDaRua3R.FORMA_3, f).setValue(BlocosDaRua3R.COR_3, f));
		}
		// 3. a caçamba: os 5 estados, cada um numa cor (a parte 0 a 2 na frente, 3 a 5 atrás)
		z = z0 + 45;
		for (int e = 0; e < 5; e++) {
			for (int parte = 0; parte < 6; parte++) {
				por(level, x0 + e * 6 + parte % 3, y0, z + parte / 3, virado(BlocosDaRua3R.CACAMBA_DE_ENTULHO, n).setValue(BlocosDaRua3R.PARTE_6, parte)
						.setValue(BlocosDaRua3R.COR_5, e).setValue(BlocosDaRua3R.ESTADO_5, e));
			}
		}
		// 4. a coluna do coreto (as 3 formas nas 3 cores, a de pé com 2 de alto e o capitel) e o pneu-placa (no poste, caído, o poste deitado)
		z = z0 + 60;
		for (int cor = 0; cor < 3; cor++) {
			int x = x0 + cor * 6;
			por(level, x, y0, z, virado(BlocosDaRua3R.COLUNA_DO_CORETO, n).setValue(BlocosDaRua3R.COR_3, cor).setValue(BlocosDaRua3R.FORMA_3, 0));
			por(level, x, y0 + 1, z, virado(BlocosDaRua3R.COLUNA_DO_CORETO, n).setValue(BlocosDaRua3R.COR_3, cor).setValue(BlocosDaRua3R.FORMA_3, 0));
			por(level, x, y0 + 2, z, virado(BlocosDaRua3R.COLUNA_DO_CORETO, n).setValue(BlocosDaRua3R.COR_3, cor).setValue(BlocosDaRua3R.FORMA_3, 1));
			por(level, x + 2, y0, z, virado(BlocosDaRua3R.COLUNA_DO_CORETO, n).setValue(BlocosDaRua3R.COR_3, cor).setValue(BlocosDaRua3R.FORMA_3, 2));
		}
		por(level, x0 + 20, y0, z, virado(BlocosDaRua3R.PNEU_PLACA, n).setValue(BlocosDaRua3R.FORMA_4, 1));
		por(level, x0 + 20, y0 + 1, z, virado(BlocosDaRua3R.PNEU_PLACA, n).setValue(BlocosDaRua3R.FORMA_4, 1));
		por(level, x0 + 20, y0 + 2, z, virado(BlocosDaRua3R.PNEU_PLACA, n).setValue(BlocosDaRua3R.FORMA_4, 0));
		por(level, x0 + 23, y0, z, virado(BlocosDaRua3R.PNEU_PLACA, n).setValue(BlocosDaRua3R.FORMA_4, 2));
		por(level, x0 + 25, y0, z, virado(BlocosDaRua3R.PNEU_PLACA, Direction.EAST).setValue(BlocosDaRua3R.FORMA_4, 3));
		// 5. a defensa: as 7 formas de frente (o ângulo do meio) e os 4 ângulos da inteira (a pista ao norte)
		z = z0 + 75;
		for (int f = 0; f < 7; f++) {
			por(level, x0 + 2 * f, y0, z, virado(BlocosDaRua3R.DEFENSA_METALICA, n).setValue(BlocosDaRua3R.FORMA_7, f).setValue(BlocosDaRua3R.ANGULO, 2)
					.setValue(BlocosDaRua3R.FERRUGEM_FORTE, f == 6));
		}
		for (int j = 0; j < 4; j++) {
			for (int k = 0; k < 3; k++) {
				por(level, x0 + 16 + 3 * j + k, y0, z, virado(BlocosDaRua3R.DEFENSA_METALICA, n).setValue(BlocosDaRua3R.FORMA_7, 0).setValue(BlocosDaRua3R.ANGULO, j));
			}
		}
		// 6. a cruz: as 7 formas
		z = z0 + 90;
		for (int f = 0; f < 7; f++) {
			por(level, x0 + 2 * f, y0, z, virado(BlocosDaRua3R.CRUZ_DE_BEIRA_DE_ESTRADA, n).setValue(BlocosDaRua3R.FORMA_7, f));
		}
		// 7. a guarita (inteira, sem a porta, tombada) e as vagas pintadas (as 5 formas, inteiras e apagadas)
		z = z0 + 105;
		for (int e = 0; e < 2; e++) {
			por(level, x0 + 2 * e, y0, z, virado(BlocosDaRua3R.GUARITA_DE_TAXI, n).setValue(BlocosDaRua3R.ESTADO_3, e).setValue(BlocosDaRua.CIMA, false));
			por(level, x0 + 2 * e, y0 + 1, z, virado(BlocosDaRua3R.GUARITA_DE_TAXI, n).setValue(BlocosDaRua3R.ESTADO_3, e).setValue(BlocosDaRua.CIMA, true));
		}
		por(level, x0 + 4, y0, z, virado(BlocosDaRua3R.GUARITA_DE_TAXI, Direction.EAST).setValue(BlocosDaRua3R.ESTADO_3, 2).setValue(BlocosDaRua.CIMA, false));
		por(level, x0 + 5, y0, z, virado(BlocosDaRua3R.GUARITA_DE_TAXI, Direction.EAST).setValue(BlocosDaRua3R.ESTADO_3, 2).setValue(BlocosDaRua.CIMA, true));
		for (int f = 0; f < 5; f++) {
			for (int a = 0; a < 2; a++) {
				por(level, x0 + 8 + f + a * 6, y0 - 1, z, Blocks.BLACK_CONCRETE.defaultBlockState());
				por(level, x0 + 8 + f + a * 6, y0, z, virado(BlocosDaRua3R.VAGA_PINTADA, n).setValue(BlocosDaRua3R.FORMA_5, f).setValue(BlocosDaRua3R.APAGADA, a == 1)
						.setValue(BlocosDaRua2R.LAJE, false));
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] a vitrine da 3R em (%d, %d, %d): %d fileiras, de 15 em 15 para o sul (o /dd rua3r vitrine ver N)", x0, y0,
				z0, FILEIRAS);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		if (origem == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vitrine da 3R ainda não foi montada"));
			return 0;
		}
		int n = IntegerArgumentType.getInteger(ctx, "fileira");
		double largura = LARGURAS[n];
		double alvoX = origem.getX() + largura / 2.0;
		double alvoZ = origem.getZ() + n * 15 + 0.5;
		double distancia = Math.min(13, Math.max(6, largura * 0.5));
		double camY = origem.getY() + 2.0 + distancia * 0.22;
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		float pitch = (float) Math.toDegrees(Math.atan2(camY + 1.62 - (origem.getY() + 0.8), distancia));
		jogador.teleportTo(jogador.serverLevel(), alvoX, camY, alvoZ - distancia, 0F, pitch);
		String texto = "[dd] a vitrine da 3R, a fileira " + n;
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
