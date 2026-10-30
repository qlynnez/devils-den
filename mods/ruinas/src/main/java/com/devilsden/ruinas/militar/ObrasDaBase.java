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
 * dos acessos das bases), cada uma no chão firme da própria coluna (desde 17/10/2026, os sacos dos ninhos no nível da parede, com o nicho
 * e o calço), e o ACAMPAMENTO de cada um com o anel do talude e a rampa da pista até ele.</li>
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
					level.setBlock(pos.set(x, y, z), ObrasDaIndustria.estado(Obra.material(codigo), Obra.dir(codigo), Obra.extra(codigo), c, x, y, z), 2);
					fez = true;
				}
			}
		}
		prenderFios(level, pos, c, x0, z0);
		return fez;
	}

	/**
	 * OS FIOS DA OBRA neste chunk (a base 7 da decoração parte 3, a frente 2B, 30/10/2026): cada fio preso numa célula da obra (a âncora do
	 * estai, o nó dos fios) vai para o mundo pela colocada (os pontos contínuos e a ponta de lá conferida) e é gravado no FiosBlockEntity da
	 * célula, relativo a ela. A célula que o suporte tirou (ou que o chunk não pôs) não tem o BE: o fio fica sem.
	 */
	static void prenderFios(WorldGenLevel level, BlockPos.MutableBlockPos pos, Colocada c, int x0, int z0) {
		List<Obra.FioNaObra> fios = c.obra().fios();
		if (fios.isEmpty()) {
			return;
		}
		java.util.Map<Long, java.util.List<com.devilsden.ruinas.estrada.FichaDosFios.Fio>> porCelula = new java.util.LinkedHashMap<>();
		java.util.Map<Long, int[]> onde = new java.util.HashMap<>();
		for (Obra.FioNaObra f : fios) {
			int[] cel = celulaNoMundo(c, f.u(), f.v());
			if (cel[0] < x0 || cel[0] > x0 + 15 || cel[1] < z0 || cel[1] > z0 + 15) {
				continue;
			}
			int y = c.y0() + f.y();
			com.devilsden.ruinas.estrada.FichaDosFios.Fio l = f.fio();
			double[] a = c.mundo(l.ax(), l.az());
			double[] b = c.mundo(l.bx(), l.bz());
			int[] la = celulaNoMundo(c, l.cx(), l.cz());
			com.devilsden.ruinas.estrada.FichaDosFios.Fio m = new com.devilsden.ruinas.estrada.FichaDosFios.Fio(a[0], c.y0() + l.ay(), a[1], b[0],
					c.y0() + l.by(), b[1], l.flecha(), l.ta(), l.tb(), l.dy(), l.grossura(), l.confere(), la[0], c.y0() + l.cy(), la[1], l.estilo());
			long k = ((long) cel[0] << 40) ^ ((long) (y & 0xFFFFF) << 20) ^ (cel[1] & 0xFFFFF);
			onde.put(k, new int[] {cel[0], y, cel[1]});
			porCelula.computeIfAbsent(k, q -> new java.util.ArrayList<>()).add(m.relativo(cel[0], y, cel[1]));
		}
		for (java.util.Map.Entry<Long, java.util.List<com.devilsden.ruinas.estrada.FichaDosFios.Fio>> e : porCelula.entrySet()) {
			int[] p = onde.get(e.getKey());
			if (level.getBlockEntity(pos.set(p[0], p[1], p[2])) instanceof com.devilsden.ruinas.bloco.FiosBlockEntity be) {
				be.guardar(e.getValue());
			}
		}
	}

	/** A coluna do mundo {x, z} da célula local (u, v) da colocada. */
	static int[] celulaNoMundo(Colocada c, int u, int v) {
		double[] m = c.mundo(u + 0.5, v + 0.5);
		return new int[] {(int) Math.floor(m[0]), (int) Math.floor(m[1])};
	}

	/**
	 * Os BLOQUEIOS MILITARES neste chunk: o chão e a obra de cada acampamento (com o anel do talude), a rampa da pista até ele e as peças
	 * (os sacos dos ninhos no nível da parede, desde 17/10/2026; as outras no chão firme da coluna); diz se pôs alguma coisa.
	 */
	public static boolean pecas(WorldGenLevel level, int x0, int z0, BasesDoMundo mundo) {
		List<BloqueiosMilitares.Bloqueio> perto = mundo.bloqueiosPerto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (BloqueiosMilitares.Bloqueio b : perto) {
			for (Colocada a : b.acampamentos()) {
				fez |= acampamento(level, pos, a, x0, z0);
			}
			for (int[] r : b.rampa()) {
				if (r[0] >= x0 && r[0] <= x0 + 15 && r[1] >= z0 && r[1] <= z0 + 15) {
					fez |= rampa(level, pos, r[0], r[1], r[2]);
				}
			}
			for (BloqueiosMilitares.Peca p : b.pecas()) {
				if (p.x() >= x0 && p.x() <= x0 + 15 && p.z() >= z0 && p.z() <= z0 + 15) {
					fez |= peca(level, pos, p);
				}
			}
		}
		return fez;
	}

	/** O chão do acampamento pode ficar até isto acima ou abaixo do nível dele (o resto é aplainado; mais longe, a coluna fica sem). */
	static final int APLAINA = 4;
	/** O nicho e o calço dos sacos dos ninhos no chunk vão até isto (a conta só deixa o saco a até PILHA_DO_NINHO; a folga é do mundo). */
	static final int NICHO = 3;

	/** O topo do chão firme da coluna: desce pelo ar, pelas folhas, pelos troncos e pelo que se substitui (o mato), sem líquido. */
	private static int topo(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z) {
		int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
		BlockState s = level.getBlockState(pos.set(x, topo, z));
		while (topo > level.getMinBuildHeight() && (s.isAir() || s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(net.minecraft.tags.BlockTags.LOGS)
				|| s.canBeReplaced() && s.getFluidState().isEmpty())) {
			topo--;
			s = level.getBlockState(pos.set(x, topo, z));
		}
		return topo;
	}

	/**
	 * A coluna vai para o chão 'alvo' (o topo dela em 'alvo'): aterrada com o bloco do chão dela (o de baixo do topo, ou o próprio topo) e o
	 * bloco de cima no topo novo ('cima', ou o de cima dela), ou cortada; o que fica acima sai (o mato, a árvore: Estrada.limparAcima).
	 */
	private static void levar(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int topo, int alvo, BlockState cima) {
		BlockState s = level.getBlockState(pos.set(x, topo, z));
		BlockState doTopo = s.isCollisionShapeFullBlock(level, pos) ? s : Blocks.COARSE_DIRT.defaultBlockState();
		BlockState embaixo = level.getBlockState(pos.set(x, topo - 1, z));
		BlockState aterro = embaixo.isCollisionShapeFullBlock(level, pos) ? embaixo : doTopo;
		for (int y = topo + 1; y < alvo; y++) {
			level.setBlock(pos.set(x, y, z), aterro, 2);
		}
		Estrada.limparAcima(level, pos, x, alvo + 1, z);
		if (alvo != topo || cima != null) {
			level.setBlock(pos.set(x, alvo, z), cima != null ? cima : doTopo, 2);
		}
	}

	/**
	 * O ACAMPAMENTO dos soldados ao lado do bloqueio (16/10/2026) nas colunas do chunk: no DESENHO, o chão da coluna vai para o nível do
	 * acampamento (o y0 da obra; aterrado com o bloco do chão, ou cortado), o que estava em cima sai e as células da obra vão no lugar,
	 * giradas pela frente dela; desde 17/10/2026, no ANEL (os lados e o fundo, BloqueiosMilitares.TALUDE_DO_ACAMPAMENTO), a coluna a d do
	 * desenho fica a até d do nível (o talude de 1 para 1: nenhuma parede reta na beira). A coluna com água, ou a do desenho com o chão a
	 * mais de APLAINA do nível, fica como estava: o chunk nunca lê o vizinho, e o mesmo acampamento sai igual em qualquer ordem.
	 */
	static boolean acampamento(WorldGenLevel level, BlockPos.MutableBlockPos pos, Colocada c, int x0, int z0) {
		int[] r = c.retangulo();
		int nivel = c.y0();
		int lu = c.obra().lu();
		int lv = c.obra().lv();
		int anel = BloqueiosMilitares.TALUDE_DO_ACAMPAMENTO;
		boolean fez = false;
		for (int x = Math.max(x0, r[0]); x <= Math.min(x0 + 15, r[2]); x++) {
			for (int z = Math.max(z0, r[1]); z <= Math.min(z0 + 15, r[3]); z++) {
				int topo = topo(level, pos, x, z);
				if (!level.getFluidState(pos.set(x, topo, z)).isEmpty() || !level.getFluidState(pos.set(x, topo + 1, z)).isEmpty()) {
					continue;
				}
				int[] uv = c.local(x, z);
				int d = BloqueiosMilitares.noAnel(uv[0], uv[1], lu, lv, anel);
				if (d > 0) {
					// o anel: o talude de 1 para 1 até o chão do lugar (só no chão de bloco inteiro: o toco de poste e a placa ficam)
					int alvo = Math.max(nivel - d, Math.min(nivel + d, topo));
					if (alvo != topo && level.getBlockState(pos.set(x, topo, z)).isCollisionShapeFullBlock(level, pos)) {
						levar(level, pos, x, z, topo, alvo, null);
						fez = true;
					}
					continue;
				}
				if (Math.abs(topo - nivel) > APLAINA) {
					continue;
				}
				levar(level, pos, x, z, topo, nivel, null);
				short[] coluna = c.obra().coluna(uv[0], uv[1]);
				if (coluna != null) {
					for (int i = 0; i < coluna.length; i += 2) {
						int codigo = coluna[i + 1] & 0xFFFF;
						level.setBlock(pos.set(x, nivel + coluna[i], z), ObrasDaIndustria.estado(Obra.material(codigo), Obra.dir(codigo), Obra.extra(codigo), c, x, nivel + coluna[i], z),
								2);
					}
				}
				fez = true;
			}
		}
		prenderFios(level, pos, c, x0, z0);
		return fez;
	}

	/** Uma coluna da RAMPA da pista até o acampamento (17/10/2026): o chão no y dela, a terra batida por cima (o caminho dos soldados). */
	static boolean rampa(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int y) {
		int topo = topo(level, pos, x, z);
		BlockState s = level.getBlockState(pos.set(x, topo, z));
		// só no chão de bloco inteiro (o toco de poste e a placa da beira ficam como estão)
		if (!s.getFluidState().isEmpty() || !s.isCollisionShapeFullBlock(level, pos) || Math.abs(topo - y) > APLAINA) {
			return false;
		}
		levar(level, pos, x, z, topo, y, Blocks.COARSE_DIRT.defaultBlockState());
		return true;
	}

	/** O bloco do jogo da peça (o painel da concertina de través da via; a barreira, os sacos e o holofote virados pelo rumo). */
	public static BlockState estado(BloqueiosMilitares.Peca p) {
		return estado(p, true);
	}

	/**
	 * O bloco da peça na altura dela: a FORMA da frente 2B da decoração parte 3 (o extra; 30/10/2026) vai em todos, menos nos sacos de areia,
	 * em que só a fiada de cima muda (a de baixo fica a parede de antes: o nível da parede continua).
	 */
	public static BlockState estado(BloqueiosMilitares.Peca p, boolean doTopo) {
		int dir = p.m() == Material.CONCERTINA ? ((p.rumo() & 1) == 0 ? 0 : 2) : p.rumo();
		int extra = p.m() == Material.SACOS_DE_AREIA && !doTopo ? 0 : p.extra();
		return ObrasDaIndustria.estado(p.m(), dir, extra, NO_MUNDO);
	}

	private static boolean peca(WorldGenLevel level, BlockPos.MutableBlockPos pos, BloqueiosMilitares.Peca p) {
		// descendo pelas folhas e troncos (a revisão, 16/10/2026: a copa de uma árvore na beira é "sólida" por cima, e o saco de areia ficava nela)
		int topo = topo(level, pos, p.x(), p.z());
		BlockState s = level.getBlockState(pos.set(p.x(), topo, p.z()));
		if (!s.getFluidState().isEmpty()) {
			return false;
		}
		if (p.nivel() != BloqueiosMilitares.NO_CHAO) {
			// o saco do ninho no nível da parede (17/10/2026): o NICHO cortado no talude que sobe, o CALÇO debaixo do que desce
			if (Math.abs(topo - p.nivel()) > NICHO) {
				return false;
			}
			if (topo != p.nivel()) {
				levar(level, pos, p.x(), p.z(), topo, p.nivel(), null);
			}
			topo = p.nivel();
			s = level.getBlockState(pos.set(p.x(), topo, p.z()));
		}
		if (!s.isFaceSturdy(level, pos, Direction.UP) && !s.is(com.devilsden.ruinas.BlocosMilitares.SACOS_DE_AREIA)) {
			return false;
		}
		boolean fez = false;
		int ate = p.desde() + p.pilha() - 1;
		for (int k = p.desde(); k <= ate; k++) {
			BlockState atual = level.getBlockState(pos.set(p.x(), topo + k, p.z()));
			if (!(atual.isAir() || atual.canBeReplaced() && atual.getFluidState().isEmpty())) {
				break;
			}
			level.setBlock(pos, estado(p, k == ate), 2);
			fez = true;
		}
		return fez;
	}
}
