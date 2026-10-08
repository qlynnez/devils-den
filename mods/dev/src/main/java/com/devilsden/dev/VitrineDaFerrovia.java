package com.devilsden.dev;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.CamadaInclinada;
import com.devilsden.ruinas.bloco.Camadas;
import com.devilsden.ruinas.bloco.ParaChoque;
import com.devilsden.ruinas.bloco.Trelica;
import com.devilsden.ruinas.bloco.Trilho;
import com.devilsden.ruinas.bloco.TrilhoNaPassagem;
import com.devilsden.ruinas.bloco.TrilhoNaPassagem.PisoDaPassagem;
import com.devilsden.ruinas.bloco.TrilhoSolto;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia;
import com.devilsden.ruinas.estrada.VitrineDoTrilho;
import com.devilsden.ruinas.estrada.VitrineDoTrilho.Lugar;
import com.devilsden.ruinas.estrada.VitrineDoTrilho.Tipo;
import com.mojang.brigadier.CommandDispatcher;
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
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * A vitrine da ferrovia (M4A1a), debaixo de {@code /dd ferrovia} (o perfil está em ComandosFerrovia):
 * <pre>
 * /dd ferrovia vitrine     põe todos os blocos da ferrovia numa grade ao lado (a leste e ao sul) de quem chamou, para a foto
 * </pre>
 * A vitrine (VitrineDoTrilho.lugares, a conta de onde vai cada um): as 76 formas do bloco dono nos níveis 2, 8 e 16 px, de
 * madeira e de concreto (seis painéis de 10 × 8, a forma i na coluna i % 10 e na linha i / 10); a passagem de nível nas 76
 * formas e nos 5 pisos; os para-choques nos 8 rumos e os trilhos soltos nos 16; as paredes de treliça; os trechos (a reta, as
 * diagonais, a virada de R = 48, a agulha) e as rampas da via contínua (07/10/2026: a reta, a do metrô, a diagonal e a
 * virada subindo, cada dono começando onde o de trás acaba); e o só o lastro (o lastro contínuo, 08/10/2026): as 76 formas
 * só com o lastro nos níveis 2, 8 e 16 (a partir de z + 128) e as mesmas rampas com o meio arrancado (a partir de x + 160,
 * z + 108: inteira, só os dormentes, só o lastro e inteira de novo; na virada, as curvas só com o lastro). O chão vira
 * cascalho e o ar acima é limpo; cada dono ganha o
 * lastro nas 8 vizinhas (1 ou 2 px abaixo do dono mais baixo em volta: GeometriaDoTrilho.topoDaVizinha) e o bloco cheio
 * embaixo. Desde a beira da via (08/10/2026), as rampas ganham a beira inteira como o plano a faz no mundo
 * (VitrineDoTrilho.beira): a coroa de fora do dono, o ombro e a berma no lastro e no cascalho inclinados, sem degrau ao longo
 * delas. Não gera terreno: é só para olhar.
 */
final class VitrineDaFerrovia {
	private static final int FLAGS = Block.UPDATE_CLIENTS;

	private VitrineDaFerrovia() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("ferrovia").then(Commands.literal("vitrine")
				.executes(VitrineDaFerrovia::vitrine))));
	}

	private static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos p = jogador.blockPosition();
		int ox = p.getX() + 3, oz = p.getZ() + 3, y0 = p.getY();
		List<Lugar> lugares = VitrineDoTrilho.lugares();
		int x0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE, alto = 0;
		for (Lugar l : lugares) {
			x0 = Math.min(x0, l.x() - 4);
			z0 = Math.min(z0, l.z() - 4);
			x1 = Math.max(x1, l.x() + 4);
			z1 = Math.max(z1, l.z() + 4);
			alto = Math.max(alto, l.dy());
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockState cascalho = BlocosRuinas.CASCALHO.defaultBlockState();
		BlockState lastro = BlocosRuinas.LASTRO.defaultBlockState();
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				level.setBlock(pos.set(ox + x, y0 - 1, oz + z), cascalho, FLAGS);
				for (int y = y0; y <= y0 + alto + 6; y++) {
					level.setBlock(pos.set(ox + x, y, oz + z), Blocks.AIR.defaultBlockState(), FLAGS);
				}
			}
		}
		// as vizinhas primeiro (o lastro 1 ou 2 px abaixo do dono mais baixo em volta, ou o piso da pista), depois os donos por cima
		Map<Long, Integer> vizinhas = new HashMap<>();
		for (Lugar l : lugares) {
			if (l.topo() < 0) {
				continue;
			}
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					vizinhas.merge(BlockPos.asLong(l.x() + dx, 0, l.z() + dz), l.topo(), Math::min);
				}
			}
		}
		// a beira das rampas (08/10/2026): o lastro e o cascalho inclinados, pelos cantos (VitrineDoTrilho.beira), no lugar das camadas
		List<VitrineDoTrilho.Beira> beira = VitrineDoTrilho.beira();
		for (VitrineDoTrilho.Beira b : beira) {
			vizinhas.remove(BlockPos.asLong(b.x(), 0, b.z()));
			boolean cascalhoNaBerma = b.faixa() == PlanoDaFerrovia.Faixa.BERMA;
			BlockState cama = cascalhoNaBerma ? cascalho : lastro;
			int x = ox + b.x(), z = oz + b.z(), yt = y0 + b.dy();
			for (int k = y0 - 1; k < yt; k++) {
				level.setBlock(pos.set(x, k, z), cama, FLAGS);
			}
			CamadaInclinada bloco = (CamadaInclinada) (cascalhoNaBerma ? BlocosRuinas.CASCALHO_INCLINADO : BlocosRuinas.LASTRO_INCLINADO);
			level.setBlock(pos.set(x, yt, z), bloco.estado(b.nivel(), b.cantos()), FLAGS);
		}
		for (Map.Entry<Long, Integer> e : vizinhas.entrySet()) {
			int x = ox + BlockPos.getX(e.getKey()), z = oz + BlockPos.getZ(e.getKey());
			int t = GeometriaDoTrilho.topoDaVizinha(e.getValue());
			int yt = y0 + Math.floorDiv(t, 16);
			for (int k = y0 - 1; k < yt; k++) {
				level.setBlock(pos.set(x, k, z), lastro, FLAGS);
			}
			if (Math.floorMod(t, 16) > 0) {
				level.setBlock(pos.set(x, yt, z), lastro.setValue(Camadas.CAMADAS, Math.floorMod(t, 16) / 2), FLAGS);
			}
		}
		for (Lugar l : lugares) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					int x = ox + l.x() + dx, z = oz + l.z() + dz;
					if (l.tipo() == Tipo.PASSAGEM) {
						PisoDaPassagem piso = PisoDaPassagem.values()[l.piso()];
						level.setBlock(pos.set(x, y0 - 1, z), BlocosRuinas.CONCRETO.defaultBlockState(), FLAGS);
						level.setBlock(pos.set(x, y0, z), l.metade() ? piso.laje().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM)
								: piso.bloco().defaultBlockState(), FLAGS);
					}
				}
			}
		}
		int postos = 0;
		for (Lugar l : lugares) {
			int y = y0 + l.dy();
			BlockState s = switch (l.tipo()) {
				case TRILHO -> Trilho.estado(l.forma(), l.nivel(), l.rampa(),
						!l.dormentes() ? Trilho.Estado.SO_LASTRO : l.trilhos() ? Trilho.Estado.INTEIRO : Trilho.Estado.SO_DORMENTES, l.madeira());
				case PASSAGEM -> BlocosRuinas.TRILHO_NA_PASSAGEM.defaultBlockState().setValue(TrilhoNaPassagem.FORMA, l.forma())
						.setValue(TrilhoNaPassagem.METADE, l.metade()).setValue(TrilhoNaPassagem.PISO, PisoDaPassagem.values()[l.piso()]);
				case PARA_CHOQUE -> BlocosRuinas.PARA_CHOQUE.defaultBlockState().setValue(ParaChoque.RUMO, l.rumo()).setValue(ParaChoque.ALTURA, l.nivel())
						.setValue(Trilho.DORMENTE, l.madeira() ? Trilho.Dormente.MADEIRA : Trilho.Dormente.CONCRETO);
				case TRILHO_SOLTO -> BlocosRuinas.TRILHO_SOLTO.defaultBlockState().setValue(TrilhoSolto.RUMO, l.rumo())
						.setValue(TrilhoSolto.POSE, l.erguido() ? TrilhoSolto.Pose.ERGUIDO : TrilhoSolto.Pose.DEITADO);
				case TRELICA -> BlocosRuinas.TRELICA.defaultBlockState().setValue(Trelica.EIXO, l.eixoZ() ? Direction.Axis.Z : Direction.Axis.X)
						.setValue(Trelica.PECA, Trelica.PecaDaTrelica.values()[l.peca()]);
			};
			if (l.tipo() == Tipo.TRILHO || l.tipo() == Tipo.PARA_CHOQUE) {
				// o dono em cima do lastro cheio (a vizinha da coroa pode ter posto camadas na coluna dele)
				for (int k = y0 - 1; k < y; k++) {
					level.setBlock(pos.set(ox + l.x(), k, oz + l.z()), lastro, FLAGS);
				}
			}
			level.setBlock(pos.set(ox + l.x(), y, oz + l.z()), s, FLAGS);
			postos++;
		}
		int n = postos, cx = ox, cz = oz, largura = x1 - x0 + 1, fundo = z1 - z0 + 1;
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] vitrine da ferrovia: " + n + " peças a partir de (" + cx + ", " + y0 + ", " + cz
				+ "), " + largura + " × " + fundo + " blocos (as formas a leste e ao sul; os trechos a partir de x + 160; o só o lastro: as formas a partir"
				+ " de z + " + VitrineDoTrilho.LASTRO_Z + ", as rampas arrancadas em x + 160, z + 108)"), false);
		return n;
	}
}
