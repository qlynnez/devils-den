package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.BlocosDaEnergia;
import com.devilsden.ruinas.BlocosDaPolicia;
import com.devilsden.ruinas.BlocosMilitares;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.FiosBlockEntity;
import com.devilsden.ruinas.bloco.PecaComForma;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.estrada.FichaDosFios.Enfeite;
import com.devilsden.ruinas.estrada.FichaDosFios.Fio;
import com.devilsden.ruinas.estrada.FichaDosFios.Ponta;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A VITRINE DOS FIOS (a base 7 da decoração parte 3, a frente 2B, 30/10/2026): <code>/dd fios vitrine</code> monta, no chão debaixo de quem
 * chama, para o leste (+x), num tablado de 44 × 18, o que a base 7 sabe fazer, para a foto (os itens que a usam vêm depois: a fita zebrada
 * na 3R, o preso no fio na 4R, o transformador na 3O):
 * <ol>
 * <li>as PONTAS FORA DOS POSTES com a FITA ZEBRADA: a amarela esticada entre dois cones; a vermelha frouxa entre dois cavaletes; a partida (a
 * ponta de lá sem o cone: cai pendurada) e a desbotada;</li>
 * <li>o poste de luz até o batente de uma porta, e o X das duas fitas na porta;</li>
 * <li>os ENFEITES NO VÃO entre dois postes: a pipa (com a linha até o chão: a QUEDA CURTA), o par de tênis, a sacola e, no outro vão, só a
 * armação;</li>
 * <li>o cabo do gerador no chão até a lona (o nó dos fios) e o ESTAI do mastro de treliça até a âncora.</li>
 * </ol>
 * Nada aceso, sem palavra. Os fios ficam no nó dos fios (o bloco que não se vê) ou na âncora.
 */
final class VitrineDosFios {
	private static final int FLAGS = Block.UPDATE_CLIENTS;

	private VitrineDosFios() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("fios").then(Commands.literal("vitrine").executes(VitrineDosFios::montar))));
	}

	private static int montar(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		int x0 = (int) Math.floor(ctx.getSource().getPosition().x);
		int z0 = (int) Math.floor(ctx.getSource().getPosition().z);
		int y0 = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);
		montar(level, x0, y0, z0);
		String texto = String.format(Locale.ROOT, "[dd] a vitrine dos fios em (%d, %d, %d), para o leste: as fitas (x %d a %d), a porta (x %d), os enfeites (x %d a %d),"
				+ " o cabo e o estai (x %d a %d)", x0, y0, z0, x0, x0 + 8, x0 + 15, x0 + 20, x0 + 32, x0 + 35, x0 + 41);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	static void montar(ServerLevel level, int x0, int y0, int z0) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		// o tablado (o concreto cinza) e o ar em volta, largo e alto (a 1ª rodada, 30/10/2026: o morro em volta tapava as câmeras)
		VitrineDaCampanha.limpar(level, x0 - 18, x0 + 60, z0 - 28, z0 + 30, y0, y0 + 24);
		for (int x = x0 - 2; x <= x0 + 42; x++) {
			for (int z = z0 - 3; z <= z0 + 14; z++) {
				level.setBlock(pos.set(x, y0 - 1, z), Blocks.GRAY_CONCRETE.defaultBlockState(), FLAGS);
			}
		}
		// 1. as fitas: a amarela esticada entre os cones; a vermelha frouxa entre os cavaletes; a partida (sem o cone de lá) e a desbotada
		por(level, x0 + 1, y0, z0, virado(BlocosDaPolicia.CONE, Direction.NORTH));
		por(level, x0 + 6, y0, z0, virado(BlocosDaPolicia.CONE, Direction.NORTH));
		double[] a = FichaDosFios.pontaEm(Ponta.CONE, x0 + 1, y0, z0, 0, 1, 0, 0);
		double[] b = FichaDosFios.pontaEm(Ponta.CONE, x0 + 6, y0, z0, 0, -1, 0, 0);
		no(level, x0 + 1, y0 + 1, z0, List.of(FichaDosFios.fita(a, b, FichaDosFios.Material.FITA_AMARELA, 0.012, false, new int[] {x0 + 6, y0, z0})));
		por(level, x0 + 1, y0, z0 + 3, virado(BlocosDaPolicia.CAVALETE, Direction.NORTH));
		por(level, x0 + 7, y0, z0 + 3, virado(BlocosDaPolicia.CAVALETE, Direction.NORTH));
		a = FichaDosFios.pontaEm(Ponta.CAVALETE, x0 + 1, y0, z0 + 3, 0, 1, 0, 0);
		b = FichaDosFios.pontaEm(Ponta.CAVALETE, x0 + 7, y0, z0 + 3, 0, -1, 0, 0);
		no(level, x0 + 1, y0 + 1, z0 + 3, List.of(FichaDosFios.fita(a, b, FichaDosFios.Material.FITA_VERMELHA, 0.08, false, new int[] {x0 + 7, y0, z0 + 3})));
		por(level, x0 + 1, y0, z0 + 6, virado(BlocosDaPolicia.CONE, Direction.NORTH));
		a = FichaDosFios.pontaEm(Ponta.CONE, x0 + 1, y0, z0 + 6, 0, 1, 0, 0);
		// a ponta de lá num cone que não existe: o renderizador a confere e a fita cai pendurada; e a ponta solta no chão (a queda curta)
		no(level, x0 + 1, y0 + 1, z0 + 6, List.of(FichaDosFios.fita(a, new double[] {x0 + 6.5, y0 + 0.64, z0 + 6.5}, FichaDosFios.Material.FITA_AMARELA, 0.02, false,
				new int[] {x0 + 6, y0, z0 + 6}), FichaDosFios.queda(new double[] {x0 + 4.2, y0 + 0.5, z0 + 7.5}, 1, 0, 0.45, FichaDosFios.Material.FITA_VERMELHA, true,
						0.6)));
		por(level, x0 + 1, y0, z0 + 9, virado(BlocosDaPolicia.CAVALETE, Direction.NORTH));
		por(level, x0 + 7, y0, z0 + 10, virado(BlocosDaPolicia.CONE, Direction.NORTH));
		a = FichaDosFios.pontaEm(Ponta.CAVALETE, x0 + 1, y0, z0 + 9, 0, 1, 0.2, 0);
		b = FichaDosFios.pontaEm(Ponta.CONE, x0 + 7, y0, z0 + 10, 0, -1, -0.2, 0);
		no(level, x0 + 1, y0 + 1, z0 + 9, List.of(FichaDosFios.fita(a, b, FichaDosFios.Material.FITA_VERMELHA, 0.05, true, new int[] {x0 + 7, y0, z0 + 10})));
		// 2. o poste de luz até o batente da porta, e o X das duas fitas na porta (a porta de ferro entre dois pilares de concreto)
		for (int y = 0; y < 4; y++) {
			por(level, x0 + 11, y0 + y, z0 + 1, BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
		}
		for (int y = 0; y < 3; y++) {
			por(level, x0 + 15, y0 + y, z0, BlocosRuinas.CONCRETO.defaultBlockState());
			por(level, x0 + 15, y0 + y, z0 + 2, BlocosRuinas.CONCRETO.defaultBlockState());
		}
		por(level, x0 + 15, y0 + 2, z0 + 1, BlocosRuinas.CONCRETO.defaultBlockState());
		BlockState porta = Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.WEST);
		por(level, x0 + 15, y0, z0 + 1, porta.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
		por(level, x0 + 15, y0 + 1, z0 + 1, porta.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		a = FichaDosFios.pontaEm(Ponta.POSTE, x0 + 11, y0, z0 + 1, 0, 1, 0, 0);
		b = new double[] {x0 + 14.85, y0 + 1.0, z0 + 0.95};
		List<Fio> naPorta = new ArrayList<>();
		// a ponta de lá é a PORTA (o bloco que o cliente confere: o batente de concreto não segura fio, e a fita caía; a 1ª rodada)
		naPorta.add(FichaDosFios.fita(a, b, FichaDosFios.Material.FITA_AMARELA, 0.05, false, new int[] {x0 + 15, y0, z0 + 1}));
		naPorta.add(FichaDosFios.fita(new double[] {x0 + 14.8, y0 + 1.8, z0 + 0.98}, new double[] {x0 + 14.8, y0 + 0.2, z0 + 2.02},
				FichaDosFios.Material.FITA_VERMELHA, 0.01, false, new int[] {x0 + 15, y0, z0 + 1}));
		naPorta.add(FichaDosFios.fita(new double[] {x0 + 14.8, y0 + 0.2, z0 + 0.98}, new double[] {x0 + 14.8, y0 + 1.8, z0 + 2.02},
				FichaDosFios.Material.FITA_VERMELHA, 0.01, false, new int[] {x0 + 15, y0 + 1, z0 + 1}));
		no(level, x0 + 14, y0 + 2, z0 + 1, naPorta);
		// 3. os enfeites no vão entre dois postes (3 cabos: a pipa com a linha, o tênis, a sacola; no outro vão, a armação)
		for (int y = 0; y < 6; y++) {
			por(level, x0 + 20, y0 + y, z0 + 2, BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
			por(level, x0 + 32, y0 + y, z0 + 2, BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
			por(level, x0 + 20, y0 + y, z0 + 8, BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
			por(level, x0 + 32, y0 + y, z0 + 8, BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
		}
		List<Fio> vao = new ArrayList<>();
		double[][] alturas = {{5.7, 0.35, Enfeite.PIPA.ordinal()}, {5.35, 0.6, Enfeite.TENIS.ordinal()}, {5.0, 0.8, Enfeite.SACOLA.ordinal()}};
		for (double[] h : alturas) {
			Fio f = FichaDosFios.fita(new double[] {x0 + 20.7, y0 + h[0], z0 + 2.5}, new double[] {x0 + 32.3, y0 + h[0], z0 + 2.5}, FichaDosFios.Material.CABO,
					0.02, false, new int[] {x0 + 32, y0 + 5, z0 + 2});
			vao.add(FichaDosFios.comEnfeite(f, Enfeite.values()[(int) h[2]], h[1], 0));
		}
		// a linha da pipa até o chão (a queda curta: a linha fina e clara)
		double[] pipa = vao.get(0).em(0.35);
		vao.add(FichaDosFios.queda(new double[] {pipa[0], pipa[1] - 0.6, pipa[2]}, 0.3, 1, pipa[1] - 0.6 - y0, FichaDosFios.Material.LINHA, false, 0.4));
		no(level, x0 + 21, y0 + 6, z0 + 2, vao);
		Fio outro = FichaDosFios.fita(new double[] {x0 + 20.7, y0 + 5.5, z0 + 8.5}, new double[] {x0 + 32.3, y0 + 5.5, z0 + 8.5}, FichaDosFios.Material.CABO, 0.025,
				false, new int[] {x0 + 32, y0 + 5, z0 + 8});
		no(level, x0 + 21, y0 + 6, z0 + 8, List.of(FichaDosFios.comEnfeite(outro, Enfeite.ARMACAO, 0.5, 1)));
		// 4. o gerador com o cabo no chão até a lona, e o estai do mastro de treliça até a âncora
		por(level, x0 + 36, y0, z0 + 1, BlocosMilitares.GERADOR_DE_CAMPANHA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
				.setValue(PecaComForma.FORMA, 1));
		por(level, x0 + 40, y0, z0 + 4, BlocosMilitares.LONA_VERDE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
				.setValue(com.devilsden.ruinas.bloco.Lona.FORMA, com.devilsden.ruinas.bloco.Lona.Forma.DOBRADA));
		no(level, x0 + 36, y0 + 1, z0 + 1, FichaDosFios.noChao(List.of(new double[] {x0 + 36.5, y0 + 0.25, z0 + 1.5}, new double[] {x0 + 37.2, y0 + 0.03, z0 + 2.3},
				new double[] {x0 + 38.4, y0 + 0.03, z0 + 2.8}, new double[] {x0 + 40.2, y0 + 0.03, z0 + 4.2}), FichaDosFios.Material.CABO));
		for (int y = 0; y < 8; y++) {
			por(level, x0 + 38, y0 + y, z0 + 10, BlocosMilitares.MASTRO_DE_TRELICA.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
		}
		por(level, x0 + 33, y0, z0 + 10, BlocosDaEnergia.ANCORA_DO_ESTAI.defaultBlockState());
		por(level, x0 + 41, y0, z0 + 12, BlocosDaEnergia.ANCORA_DO_ESTAI.defaultBlockState());
		guardar(level, x0 + 33, y0, z0 + 10, List.of(FichaDosFios.fita(new double[] {x0 + 33.5, y0 + 0.6, z0 + 10.5}, FichaDosFios.pontaEm(Ponta.MASTRO, x0 + 38,
				y0 + 7, z0 + 10, 0, -1, 0, 0.5), FichaDosFios.Material.ESTAI, 0.006, false, new int[] {x0 + 38, y0 + 7, z0 + 10})));
		guardar(level, x0 + 41, y0, z0 + 12, List.of(FichaDosFios.fita(new double[] {x0 + 41.5, y0 + 0.6, z0 + 12.5}, FichaDosFios.pontaEm(Ponta.MASTRO, x0 + 38,
				y0 + 4, z0 + 10, 0, 1, 0.6, 0.5), FichaDosFios.Material.ESTAI, 0.12, false, new int[] {x0 + 38, y0 + 4, z0 + 10})));
	}

	private static BlockState virado(Block b, Direction d) {
		return b.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d);
	}

	private static void por(ServerLevel level, int x, int y, int z, BlockState s) {
		level.setBlock(new BlockPos(x, y, z), s, FLAGS);
	}

	/** O nó dos fios em (x, y, z) com os fios (no mundo), relativos a ele. */
	private static void no(ServerLevel level, int x, int y, int z, List<Fio> fios) {
		por(level, x, y, z, BlocosDaEnergia.NO_DOS_FIOS.defaultBlockState());
		guardar(level, x, y, z, fios);
	}

	private static void guardar(ServerLevel level, int x, int y, int z, List<Fio> fios) {
		if (level.getBlockEntity(new BlockPos(x, y, z)) instanceof FiosBlockEntity be) {
			List<Fio> rel = new ArrayList<>();
			for (Fio f : fios) {
				rel.add(f.relativo(x, y, z));
			}
			be.guardar(rel);
		}
	}
}
