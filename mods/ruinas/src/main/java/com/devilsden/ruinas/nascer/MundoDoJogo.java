package com.devilsden.ruinas.nascer;

import java.util.HashSet;
import java.util.Set;

import com.devilsden.terra.vulcao.BlocosVulcao;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * O mundo do jogo como o LugarSeguro o lê (a frente J1, 26/11/2026): cada chunk pedido é GERADO na hora, inteiro (o level.getChunk, o
 * mesmo que a espiral do jogo usa no setInitialSpawn), na thread do servidor. As alturas são as dos heightmaps do chunk pronto (o
 * WORLD_SURFACE e o MOTION_BLOCKING), e o bloco é lido pela colisão de verdade.
 */
final class MundoDoJogo implements LugarSeguro.Mundo {
	private final ServerLevel level;
	private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
	private final Set<Long> lidos = new HashSet<>();
	private LevelChunk chunk;
	private int cx = Integer.MIN_VALUE;
	private int cz = Integer.MIN_VALUE;

	MundoDoJogo(ServerLevel level) {
		this.level = level;
	}

	/** Quantos chunks a busca leu (e gerou, no mundo novo). */
	int chunks() {
		return this.lidos.size();
	}

	private LevelChunk chunk(int x, int z) {
		int ncx = x >> 4;
		int ncz = z >> 4;
		if (this.chunk == null || ncx != this.cx || ncz != this.cz) {
			this.chunk = this.level.getChunk(ncx, ncz);
			this.cx = ncx;
			this.cz = ncz;
			this.lidos.add(((long) ncx << 32) ^ (ncz & 0xFFFFFFFFL));
		}
		return this.chunk;
	}

	@Override
	public int topo(int x, int z) {
		return this.chunk(x, z).getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
	}

	@Override
	public int topoFirme(int x, int z) {
		return this.chunk(x, z).getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15);
	}

	@Override
	public LugarSeguro.Bloco bloco(int x, int y, int z) {
		BlockState s = this.chunk(x, z).getBlockState(this.pos.set(x, y, z));
		if (s.isAir()) {
			return LugarSeguro.Bloco.AR;
		}
		boolean face = Block.isFaceFull(s.getCollisionShape(this.level, this.pos), Direction.UP);
		boolean cubo = s.isCollisionShapeFullBlock(this.level, this.pos);
		return new LugarSeguro.Bloco(face, cubo, !s.getFluidState().isEmpty(), perigo(s));
	}

	/** O que machuca quem nasce do lado: o magma, o fogo, a fogueira, o cacto, a moita de frutas, a neve fofa e os blocos do vulcão. */
	static boolean perigo(BlockState s) {
		return s.is(Blocks.MAGMA_BLOCK) || s.is(BlockTags.FIRE) || s.is(BlockTags.CAMPFIRES) || s.is(Blocks.CACTUS)
				|| s.is(Blocks.SWEET_BERRY_BUSH) || s.is(Blocks.POWDER_SNOW) || s.is(BlocosVulcao.FOGO_RADIOATIVO)
				|| s.is(BlocosVulcao.ESCORIA_RADIOATIVA) || s.is(BlocosVulcao.RESPIRADOURO) || s.is(BlocosVulcao.BOMBA_DE_LAVA);
	}
}
