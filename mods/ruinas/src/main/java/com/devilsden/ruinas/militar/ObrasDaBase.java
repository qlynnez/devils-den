package com.devilsden.ruinas.militar;

import java.util.List;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.ObrasDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.PlantaDaBase.Chao;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A BASE MILITAR CONSTRUÍDA NO CHUNK (16/10/2026; a planta é a PlantaDaBase), em dois passos do Estrada.place:
 * <ul>
 * <li>construir (depois dos distritos industriais, antes das ruas: o acesso termina na beira da rodovia, e a Estrada faz o talude dela por
 * cima): o CHÃO (o núcleo em H, o acesso na altura dele, o talude e a mistura voltando ao natural; o topo do núcleo é o cascalho e a terra
 * batida em manchas, o do acesso o asfalto) e a OBRA do núcleo (DesenhosDaBase: a cerca dupla, a portaria, os prédios, o pátio...), bloco
 * a bloco, girada pela frente da colocada;</li>
 * <li>pecas (no fim, depois do mobiliário: a rodovia já está pronta): as peças dos BLOQUEIOS MILITARES (os das entradas das metrópoles e os
 * dos acessos das bases), cada uma no chão firme da própria coluna.</li>
 * </ul>
 * Fora do alcance de alguma base e de algum bloqueio, nada: devolve false sem tocar no mundo. Os veículos são do mod Carros (NaBase).
 */
public final class ObrasDaBase {
	/** A colocada sem giro: o 'dir' das peças dos bloqueios já é o rumo do mundo. */
	private static final Colocada NO_MUNDO = new Colocada(new Obra.Pronta(1, 1, 1, new short[1][]), 0, 0, 0, Frente.NORTE);

	private ObrasDaBase() {
	}

	/** A base neste chunk: o chão e a obra; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, BasesDoMundo mundo) {
		List<PlantaDaBase> perto = mundo.perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		Povoados povo = mundo.povoados();
		for (PlantaDaBase p : perto) {
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					Chao c = p.chao(x, z);
					if (c != Chao.FORA) {
						fez |= coluna(level, pos, p, povo, c, x, z);
					}
				}
			}
		}
		for (PlantaDaBase p : perto) {
			fez |= obra(level, pos, p.obra(), x0, z0);
		}
		return fez;
	}

	private static boolean coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDaBase p, Povoados povo, Chao c, int x, int z) {
		int natural = Estrada.chao(level, pos, x, z);
		int alvo = p.alvo(x, z, natural);
		BlockState topo = level.getBlockState(pos.set(x, natural, z));
		if (!level.getFluidState(pos.set(x, natural + 1, z)).isEmpty() || topo.isAir()) {
			topo = Blocks.GRAVEL.defaultBlockState();
		}
		if (c == Chao.MISTURA && alvo == natural) {
			return false;
		}
		BlockState embaixo = level.getBlockState(pos.set(x, natural - 1, z));
		BlockState aterro = embaixo.isAir() || !embaixo.getFluidState().isEmpty() ? topo : embaixo;
		for (int y = natural + 1; y < alvo; y++) {
			level.setBlock(pos.set(x, y, z), aterro, 2);
		}
		Estrada.limparAcima(level, pos, x, alvo + 1, z);
		double r = povo.dado(x, z, Bases.R_RACHADO);
		double mancha = ObrasDaIndustria.ruido(povo, x, z, 6, Bases.R_MANCHA);
		BlockState novo = switch (c) {
			case ACESSO -> (r < 0.35 ? BlocosRuinas.ASFALTO_RACHADO : mancha < 0.1 ? topo.getBlock() : BlocosRuinas.ASFALTO).defaultBlockState();
			case NUCLEO -> mancha < 0.4 ? topo : (r < 0.55 ? Blocks.GRAVEL : Blocks.COARSE_DIRT).defaultBlockState();
			default -> topo;
		};
		level.setBlock(pos.set(x, alvo, z), novo, 2);
		if ((c == Chao.NUCLEO || c == Chao.MISTURA) && povo.dado(x, z, Bases.R_MATO) < 0.025) {
			BlockState arbusto = Blocks.DEAD_BUSH.defaultBlockState();
			if (arbusto.canSurvive(level, pos.set(x, alvo + 1, z)) && level.getBlockState(pos).isAir()) {
				level.setBlock(pos, arbusto, 2);
			}
		}
		return true;
	}

	/** A obra posta nas colunas do chunk: cada célula pelo material, girada pela frente da colocada. */
	private static boolean obra(WorldGenLevel level, BlockPos.MutableBlockPos pos, Colocada c, int x0, int z0) {
		int[] r = c.retangulo();
		boolean fez = false;
		for (int x = Math.max(x0, r[0]); x <= Math.min(x0 + 15, r[2]); x++) {
			for (int z = Math.max(z0, r[1]); z <= Math.min(z0 + 15, r[3]); z++) {
				int[] uv = c.local(x, z);
				short[] coluna = c.obra().coluna(uv[0], uv[1]);
				if (coluna == null) {
					continue;
				}
				for (int i = 0; i < coluna.length; i += 2) {
					int y = c.y0() + coluna[i];
					int codigo = coluna[i + 1] & 0xFFFF;
					level.setBlock(pos.set(x, y, z), ObrasDaIndustria.estado(Obra.material(codigo), Obra.dir(codigo), Obra.extra(codigo), c), 2);
					fez = true;
				}
			}
		}
		return fez;
	}

	/** As peças dos bloqueios militares neste chunk, cada uma no chão firme da coluna; diz se pôs alguma. */
	public static boolean pecas(WorldGenLevel level, int x0, int z0, BasesDoMundo mundo) {
		List<BloqueiosMilitares.Bloqueio> perto = mundo.bloqueiosPerto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (BloqueiosMilitares.Bloqueio b : perto) {
			for (BloqueiosMilitares.Peca p : b.pecas()) {
				if (p.x() >= x0 && p.x() <= x0 + 15 && p.z() >= z0 && p.z() <= z0 + 15) {
					fez |= peca(level, pos, p);
				}
			}
			for (Colocada a : b.acampamentos()) {
				fez |= acampamento(level, pos, a, x0, z0);
			}
		}
		return fez;
	}

	/** O chão do acampamento pode ficar até isto acima ou abaixo do nível dele (o resto é aplainado; mais longe, a coluna fica sem). */
	static final int APLAINA = 4;

	/**
	 * O ACAMPAMENTO dos soldados ao lado do bloqueio (16/10/2026) nas colunas do chunk: o chão da coluna vai para o nível do acampamento (o
	 * y0 da obra; aterrado com o bloco do chão, ou cortado), o que estava em cima sai (o mato, a árvore: Estrada.limparAcima) e as células da
	 * obra vão no lugar, giradas pela frente dela. A coluna com água, ou com o chão a mais de APLAINA do nível, fica como estava (sem a parte
	 * do acampamento dela): o chunk nunca lê o vizinho, e o mesmo acampamento sai igual em qualquer ordem.
	 */
	static boolean acampamento(WorldGenLevel level, BlockPos.MutableBlockPos pos, Colocada c, int x0, int z0) {
		int[] r = c.retangulo();
		int nivel = c.y0();
		boolean fez = false;
		for (int x = Math.max(x0, r[0]); x <= Math.min(x0 + 15, r[2]); x++) {
			for (int z = Math.max(z0, r[1]); z <= Math.min(z0 + 15, r[3]); z++) {
				int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
				BlockState s = level.getBlockState(pos.set(x, topo, z));
				while (topo > level.getMinBuildHeight() && (s.isAir() || s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(net.minecraft.tags.BlockTags.LOGS)
						|| s.canBeReplaced() && s.getFluidState().isEmpty())) {
					topo--;
					s = level.getBlockState(pos.set(x, topo, z));
				}
				if (!s.getFluidState().isEmpty() || Math.abs(topo - nivel) > APLAINA) {
					continue;
				}
				BlockState chao = s.isCollisionShapeFullBlock(level, pos) ? s : Blocks.COARSE_DIRT.defaultBlockState();
				for (int y = topo + 1; y <= nivel; y++) {
					level.setBlock(pos.set(x, y, z), chao, 2);
				}
				for (int y = topo; y > nivel; y--) {
					level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
				}
				Estrada.limparAcima(level, pos, x, nivel + 1, z);
				int[] uv = c.local(x, z);
				short[] coluna = c.obra().coluna(uv[0], uv[1]);
				if (coluna != null) {
					for (int i = 0; i < coluna.length; i += 2) {
						int codigo = coluna[i + 1] & 0xFFFF;
						level.setBlock(pos.set(x, nivel + coluna[i], z), ObrasDaIndustria.estado(Obra.material(codigo), Obra.dir(codigo), Obra.extra(codigo), c),
								2);
					}
				}
				fez = true;
			}
		}
		return fez;
	}

	/** O bloco do jogo da peça (o painel da concertina de través da via; a barreira, os sacos e o holofote virados pelo rumo). */
	public static BlockState estado(BloqueiosMilitares.Peca p) {
		int dir = p.m() == Material.CONCERTINA ? ((p.rumo() & 1) == 0 ? 0 : 2) : p.rumo();
		return ObrasDaIndustria.estado(p.m(), dir, 0, NO_MUNDO);
	}

	private static boolean peca(WorldGenLevel level, BlockPos.MutableBlockPos pos, BloqueiosMilitares.Peca p) {
		// descendo pelas folhas e troncos (a revisão, 16/10/2026: a copa de uma árvore na beira é "sólida" por cima, e o saco de areia ficava nela)
		int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, p.x(), p.z()) - 1;
		BlockState s = level.getBlockState(pos.set(p.x(), topo, p.z()));
		while (topo > level.getMinBuildHeight() && (s.isAir() || s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(net.minecraft.tags.BlockTags.LOGS)
				|| s.canBeReplaced() && s.getFluidState().isEmpty())) {
			topo--;
			s = level.getBlockState(pos.set(p.x(), topo, p.z()));
		}
		if (!s.getFluidState().isEmpty() || !s.isFaceSturdy(level, pos, Direction.UP) && !s.is(com.devilsden.ruinas.BlocosMilitares.SACOS_DE_AREIA)) {
			return false;
		}
		BlockState estado = estado(p);
		boolean fez = false;
		for (int k = 1; k <= p.pilha(); k++) {
			BlockState atual = level.getBlockState(pos.set(p.x(), topo + k, p.z()));
			if (!(atual.isAir() || atual.canBeReplaced() && atual.getFluidState().isEmpty())) {
				break;
			}
			level.setBlock(pos, estado, 2);
			fez = true;
		}
		return fez;
	}
}
