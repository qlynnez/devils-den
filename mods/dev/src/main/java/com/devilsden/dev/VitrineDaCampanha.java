package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.BlocosDaEnergia;
import com.devilsden.ruinas.BlocosMilitares;
import com.devilsden.ruinas.bloco.Lona;
import com.devilsden.ruinas.bloco.PecaComForma;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/**
 * A VITRINE DOS BLOCOS DA FRENTE 2B (a decoração parte 3, a onda 2, 30/10/2026; proposta do agente): /dd campanha vitrine monta, a partir de
 * quem chama, num tablado de concreto, cinco linhas com TODAS as formas dos blocos militares que a 2B fez ou mudou, cada peça de frente para o
 * norte (a câmera fica ao norte da linha, olhando para o sul), duas casas entre uma e outra. A coluna de quem chama fica livre (o tablado
 * só): o roteiro volta a ela com /dd ir X Z 2 0 0 e anda com o tp relativo. As linhas (a 1ª peça em x + 2, a linha L em z + 6 + 6 L: a câmera
 * cabe entre uma linha e a outra):
 * <ol start="0">
 * <li>os sacos de areia (5 formas), a caixa militar (5: a fechada, a aberta, a tampa no chão, a arrombada, a desmanchada), o catre (3) e a
 * mesa dobrável (3);</li>
 * <li>o ouriço e o dente (5), o gerador de campanha (8), a concertina cortada, a barreira tombada, a âncora do estai e o mastro deitado;</li>
 * <li>o rádio e o telefone de campanha (6), os cunhetes vazios (5) e as lonas novas, a verde e a areia (a cruz, a dobrada, a arriada e a
 * arriada sobre);</li>
 * <li>os coturnos (8) e o equipamento do soldado (6);</li>
 * <li>a rede de camuflagem (8: a verde e a areia, cada uma esticada, rasgada, de parede e caída) e o mapa de operações (8; os de parede com
 * a parede atrás; as duas pontas da carta emendada lado a lado).</li>
 * </ol>
 * O ar em volta (de x − 20 a x + 58, de z − 30 a z + 45, 28 de altura) fica limpo: o morro não tapa as câmeras.
 */
final class VitrineDaCampanha {
	private static final int FLAGS = Block.UPDATE_CLIENTS;
	/** Os mapas de parede (as formas com a parede atrás). */
	private static final List<Integer> MAPAS_DE_PAREDE = List.of(0, 1, 2, 3, 4, 7);

	private VitrineDaCampanha() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("campanha").then(Commands.literal("vitrine").executes(VitrineDaCampanha::montar))));
	}

	private static int montar(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		int x = (int) Math.floor(ctx.getSource().getPosition().x);
		int z = (int) Math.floor(ctx.getSource().getPosition().z);
		int y0 = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		int pecas = montar(level, x, y0, z);
		String texto = String.format(Locale.ROOT, "[dd] a vitrine da campanha em (%d, %d, %d): %d peças em 5 linhas (z %d a %d), de frente para o norte",
				x, y0, z, pecas, z + 6, z + 30);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** Monta a vitrine com a coluna de quem chama em (x, z) e o chão em y0; devolve quantas peças pôs. */
	static int montar(ServerLevel level, int x, int y0, int z) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		// o ar em volta, largo e alto (a 1ª rodada, 30/10/2026: o morro em volta tapava as câmeras), e o tablado
		limpar(level, x - 20, x + 58, z - 30, z + 45, y0, y0 + 28);
		for (int xx = x - 4; xx <= x + 42; xx++) {
			for (int zz = z - 16; zz <= z + 33; zz++) {
				level.setBlock(pos.set(xx, y0 - 1, zz), Blocks.GRAY_CONCRETE.defaultBlockState(), FLAGS);
			}
		}
		List<List<BlockState>> linhas = new ArrayList<>();
		// 0. os sacos, a caixa, o catre e a mesa
		List<BlockState> l0 = new ArrayList<>();
		formas(l0, BlocosMilitares.SACOS_DE_AREIA, 5);
		formas(l0, BlocosMilitares.CAIXA_MILITAR, 5);
		formas(l0, BlocosMilitares.CATRE, 3);
		formas(l0, BlocosMilitares.MESA_DOBRAVEL, 3);
		linhas.add(l0);
		// 1. o ouriço, o gerador e as peças do bloqueio rompido e das antenas
		List<BlockState> l1 = new ArrayList<>();
		formas(l1, BlocosMilitares.OURICO, 5);
		formas(l1, BlocosMilitares.GERADOR_DE_CAMPANHA, 8);
		l1.add(norte(BlocosMilitares.CONCERTINA_CORTADA));
		l1.add(norte(BlocosMilitares.BARREIRA_TOMBADA));
		l1.add(BlocosDaEnergia.ANCORA_DO_ESTAI.defaultBlockState());
		l1.add(BlocosMilitares.MASTRO_DE_TRELICA.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
		linhas.add(l1);
		// 2. o rádio, os cunhetes e as lonas novas
		List<BlockState> l2 = new ArrayList<>();
		formas(l2, BlocosMilitares.RADIO_DE_CAMPANHA, 6);
		formas(l2, BlocosMilitares.CUNHETES_VAZIOS, 5);
		for (Block lona : List.of(BlocosMilitares.LONA_VERDE, BlocosMilitares.LONA_AREIA)) {
			for (Lona.Forma f : List.of(Lona.Forma.CRUZ, Lona.Forma.DOBRADA, Lona.Forma.ARRIADA, Lona.Forma.ARRIADA_SOBRE)) {
				l2.add(norte(lona).setValue(Lona.FORMA, f));
			}
		}
		linhas.add(l2);
		// 3. os coturnos e o equipamento
		List<BlockState> l3 = new ArrayList<>();
		formas(l3, BlocosMilitares.COTURNOS, 8);
		formas(l3, BlocosMilitares.EQUIPAMENTO_DE_SOLDADO, 6);
		linhas.add(l3);
		// 4. a rede e o mapa (a última linha: a parede atrás dos mapas não fica na frente de câmera nenhuma); a carta emendada com a ponta
		// direita (a forma 2) no x menor: quem olha para o sul tem o +x à esquerda
		List<BlockState> l4 = new ArrayList<>();
		formas(l4, BlocosMilitares.REDE_DE_CAMUFLAGEM, 8);
		for (int f : new int[] {0, 2, 1, 3, 4, 5, 6, 7}) {
			l4.add(norte(BlocosMilitares.MAPA_DE_OPERACOES).setValue(PecaComForma.FORMA, f));
		}
		linhas.add(l4);
		int pecas = 0;
		for (int l = 0; l < linhas.size(); l++) {
			int zz = z + 6 + 6 * l;
			int xx = x + 2;
			for (BlockState s : linhas.get(l)) {
				level.setBlock(pos.set(xx, y0, zz), s, FLAGS);
				pecas++;
				if (s.getBlock() == BlocosMilitares.MAPA_DE_OPERACOES && MAPAS_DE_PAREDE.contains(s.getValue(PecaComForma.FORMA))) {
					// a parede atrás (o sul): o mapa encosta nela
					level.setBlock(pos.set(xx, y0, zz + 1), Blocks.SMOOTH_STONE.defaultBlockState(), FLAGS);
					level.setBlock(pos.set(xx, y0 + 1, zz + 1), Blocks.SMOOTH_STONE.defaultBlockState(), FLAGS);
				}
				// as duas pontas da carta emendada (a forma 2 e, logo depois, a 1) ficam lado a lado
				boolean pontaDireita = s.getBlock() == BlocosMilitares.MAPA_DE_OPERACOES && s.getValue(PecaComForma.FORMA) == 2;
				xx += pontaDireita ? 1 : 2;
			}
		}
		return pecas;
	}

	/**
	 * O AR na caixa (as duas vitrines da 2B): de cima para baixo e sem avisar os vizinhos (o UPDATE_KNOWN_SHAPE: o arbusto seco que perdia o
	 * chão quebrava e largava o graveto, que saía voando nas fotos da 2ª rodada), e os itens soltos que sobrarem na caixa, fora.
	 */
	static void limpar(ServerLevel level, int x0, int x1, int z0, int z1, int y0, int y1) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = y1; y >= y0; y--) {
					if (!level.getBlockState(pos.set(x, y, z)).isAir()) {
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS | Block.UPDATE_KNOWN_SHAPE);
					}
				}
			}
		}
		level.getEntitiesOfClass(ItemEntity.class, new AABB(x0, y0 - 2, z0, x1 + 1, y1 + 1, z1 + 1)).forEach(ItemEntity::discard);
	}

	private static void formas(List<BlockState> l, Block b, int n) {
		for (int f = 0; f < n; f++) {
			l.add(norte(b).setValue(PecaComForma.FORMA, f));
		}
	}

	private static BlockState norte(Block b) {
		return b.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
	}
}
