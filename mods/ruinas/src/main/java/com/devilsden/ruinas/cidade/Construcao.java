package com.devilsden.ruinas.cidade;

import java.util.List;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Ergue os prédios das vilas e das ruínas (M3b), chunk a chunk, depois das estradas: cada chunk só
 * mexe nas próprias colunas, e a coluna sai igual seja qual for o chunk gerado primeiro, porque tudo
 * vem da ficha do prédio (Predio), das explosões da planta e do Estrago.
 *
 * Em cada coluna de um prédio:
 * - a FUNDAÇÃO enche do chão até o piso (a encosta fica à mostra, como um muro de arrimo); acima do
 *   piso, sai o morro e a árvore;
 * - nas BORDAS, a parede, até onde o Estrago deixou: janelas (vazias ou de vidro quebrado), a porta
 *   na fachada, pilares de concreto nos cantos (e, no sobrado, a cada 4 blocos);
 * - por DENTRO, as lajes de cada andar e o telhado, com buracos, só até onde as paredes em volta
 *   ainda chegam; no térreo, entulho (mais onde o de cima caiu).
 * Fora dos prédios, em volta das explosões, o entulho espalhado no chão.
 */
public final class Construcao {
	private Construcao() {
	}

	/** Os blocos de cada estilo. */
	private record Materiais(Block parede, Block paredeGasta, BlockState pilar, Block piso, Block laje, Block telhado, Block base) {
	}

	private static Materiais materiais(Estilo estilo) {
		BlockState concreto = BlocosRuinas.CONCRETO.defaultBlockState();
		return switch (estilo) {
			case REBOCO -> new Materiais(BlocosRuinas.REBOCO, BlocosRuinas.REBOCO_RACHADO, concreto, BlocosRuinas.CONCRETO,
					BlocosRuinas.CONCRETO, BlocosRuinas.CONCRETO, BlocosRuinas.CONCRETO_RACHADO);
			case TIJOLO -> new Materiais(BlocosRuinas.TIJOLO_QUEIMADO, BlocosRuinas.REBOCO_RACHADO, concreto, BlocosTerra.TABUAS_MORTAS,
					BlocosRuinas.CONCRETO, BlocosRuinas.CONCRETO_RACHADO, Blocks.COBBLESTONE);
			case CONCRETO -> new Materiais(BlocosRuinas.CONCRETO, BlocosRuinas.CONCRETO_RACHADO, concreto, BlocosRuinas.CONCRETO,
					BlocosRuinas.CONCRETO, BlocosRuinas.CONCRETO_RACHADO, BlocosRuinas.CONCRETO_RACHADO);
			case MADEIRA -> new Materiais(BlocosTerra.TABUAS_MORTAS, BlocosTerra.TABUAS_MORTAS, BlocosTerra.TRONCO_MORTO.defaultBlockState(),
					BlocosTerra.TABUAS_MORTAS, BlocosTerra.TABUAS_MORTAS, BlocosTerra.TABUAS_MORTAS, Blocks.COBBLESTONE);
		};
	}

	/** Os prédios e o entulho deste chunk; diz se pôs algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<Planta> plantas = rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15);
		if (plantas.isEmpty()) {
			return false;
		}
		Estrago estrago = new Estrago(rodovias.desgaste());
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Planta planta : plantas) {
			for (Predio p : planta.predios()) {
				if (!p.encosta(x0, z0, x0 + 15, z0 + 15, 0)) {
					continue;
				}
				for (int x = Math.max(x0, p.x0()); x <= Math.min(x0 + 15, p.x1()); x++) {
					for (int z = Math.max(z0, p.z0()); z <= Math.min(z0 + 15, p.z1()); z++) {
						coluna(level, pos, x, z, p, planta.explosoes(), estrago);
						fez = true;
					}
				}
			}
		}
		for (Planta planta : plantas) {
			for (Explosao e : planta.explosoes()) {
				fez |= entulhoEspalhado(level, pos, x0, z0, e, plantas, estrago);
			}
		}
		return fez;
	}

	// ------------------------------------------------------------------------------ uma coluna
	private static void coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, Predio p, List<Explosao> explosoes,
			Estrago estrago) {
		int piso = p.piso();
		int chao = Estrada.chao(level, pos, x, z);
		Materiais m = materiais(p.estilo());
		for (int y = chao + 1; y < piso; y++) {
			colocar(level, pos.set(x, y, z), m.base);
		}
		Estrada.limparAcima(level, pos, x, piso + 1, z);
		if (p.tipo() == Tipo.PRACA) {
			double r = estrago.ruido(x, z, 2.0, 77);
			colocar(level, pos.set(x, piso, z), r < 0.1 ? BlocosRuinas.ENTULHO : BlocosRuinas.CALCADA);
			return;
		}
		boolean borda = x == p.x0() || x == p.x1() || z == p.z0() || z == p.z1();
		colocar(level, pos.set(x, piso, z), borda ? m.base : m.piso);
		switch (p.tipo()) {
			case MURO -> muro(level, pos, x, z, p, m, borda, estrago);
			case ESQUELETO -> esqueleto(level, pos, x, z, p, explosoes, borda, estrago);
			default -> paredes(level, pos, x, z, p, explosoes, m, borda, estrago);
		}
	}

	/** A casa e o sobrado: paredes com janelas e porta, lajes e telhado por dentro. */
	private static void paredes(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, Predio p, List<Explosao> explosoes,
			Materiais m, boolean borda, Estrago estrago) {
		int piso = p.piso();
		if (!borda) {
			dentro(level, pos, x, z, p, explosoes, m.laje, m.telhado, estrago);
			return;
		}
		boolean ladoX = x == p.x0() || x == p.x1();
		boolean ladoZ = z == p.z0() || z == p.z1();
		boolean canto = ladoX && ladoZ;
		int u = ladoX ? z - p.z0() : x - p.x0();
		int h = estrago.alturaDaParede(p, x, z, explosoes);
		BlockState vidro = BlocosRuinas.VIDRO_QUEBRADO.defaultBlockState();
		vidro = ladoX ? vidro.setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true)
				: vidro.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true);
		for (int k = 1; k <= h; k++) {
			int y = piso + k;
			int noAndar = k % Predio.ALTURA_DO_ANDAR;
			if (!canto && porta(p, x, z, k)) {
				continue;
			}
			if (!canto && noAndar != 0 && janela(p, u, noAndar)) {
				if (k < h && estrago.dado(x, y, z, 72) < 0.3) {
					level.setBlock(pos.set(x, y, z), vidro, 2);
				}
				continue;
			}
			boolean pilar = canto || noAndar == 0 || (p.tipo() == Tipo.SOBRADO && u % 4 == 0);
			if (pilar) {
				level.setBlock(pos.set(x, y, z), m.pilar, 2);
			} else {
				colocar(level, pos.set(x, y, z), estrago.ruido(x + y * 7, z, 3.0, 73) < 0.3 ? m.paredeGasta : m.parede);
			}
		}
	}

	/** A estrutura de concreto: pilares nos cantos e a cada 4 blocos da borda, e as lajes. */
	private static void esqueleto(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, Predio p, List<Explosao> explosoes,
			boolean borda, Estrago estrago) {
		if (!borda) {
			dentro(level, pos, x, z, p, explosoes, BlocosRuinas.CONCRETO, BlocosRuinas.CONCRETO_RACHADO, estrago);
			return;
		}
		boolean ladoX = x == p.x0() || x == p.x1();
		boolean ladoZ = z == p.z0() || z == p.z1();
		int u = ladoX ? z - p.z0() : x - p.x0();
		boolean pilar = (ladoX && ladoZ) || u % 4 == 0;
		int h = estrago.alturaDaParede(p, x, z, explosoes);
		for (int k = 1; k <= h; k++) {
			if (pilar || k % Predio.ALTURA_DO_ANDAR == 0) {
				colocar(level, pos.set(x, p.piso() + k, z), BlocosRuinas.CONCRETO);
			}
		}
	}

	/** O que sobrou de uma casa derrubada: o muro baixo, com falhas, e entulho dentro. */
	private static void muro(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, Predio p, Materiais m, boolean borda,
			Estrago estrago) {
		if (borda) {
			if (estrago.ruido(x, z, 2.0, 76) >= 0.3) {
				int altura = p.estado() > 0.5 ? 2 : 1;
				for (int k = 1; k <= altura; k++) {
					colocar(level, pos.set(x, p.piso() + k, z), estrago.dado(x, k, z, 79) < 0.3 ? m.paredeGasta : m.parede);
				}
			}
			return;
		}
		double r = estrago.dado(x, 0, z, 75);
		if (r < 0.3) {
			colocar(level, pos.set(x, p.piso() + 1, z), r < 0.1 ? m.paredeGasta : BlocosRuinas.ENTULHO);
			if (r < 0.08) {
				colocar(level, pos.set(x, p.piso() + 2, z), BlocosRuinas.LAJE_DE_ENTULHO);
			}
		}
	}

	/** Por dentro: as lajes dos andares e o telhado (com buracos), até onde as paredes chegam; entulho no térreo. */
	private static void dentro(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, Predio p, List<Explosao> explosoes,
			Block laje, Block telhado, Estrago estrago) {
		int h = estrago.alturaDentro(p, x, z, explosoes);
		for (int andar = 1; andar <= p.andares(); andar++) {
			int nivel = andar * Predio.ALTURA_DO_ANDAR;
			if (nivel > h) {
				break;
			}
			if (estrago.ruido(x, z + nivel * 31, 2.5, 74) < 0.08 + 0.35 * (1 - p.estado())) {
				continue;
			}
			colocar(level, pos.set(x, p.piso() + nivel, z), andar == p.andares() ? telhado : laje);
		}
		double caiu = 1 - (double) h / Math.max(1, p.altura());
		double r = estrago.dado(x, 0, z, 75);
		if (r < 0.1 + 0.5 * caiu) {
			colocar(level, pos.set(x, p.piso() + 1, z), BlocosRuinas.ENTULHO);
			if (r < 0.03 + 0.2 * caiu) {
				colocar(level, pos.set(x, p.piso() + 2, z), BlocosRuinas.LAJE_DE_ENTULHO);
			}
		}
	}

	/** A porta: na fachada, no meio (2 de largura se a parede tiver 10 ou mais), no térreo. */
	private static boolean porta(Predio p, int x, int z, int k) {
		if (k > 2) {
			return false;
		}
		boolean naFachada = switch (p.frente()) {
			case OESTE -> x == p.x0();
			case LESTE -> x == p.x1();
			case NORTE -> z == p.z0();
			case SUL -> z == p.z1();
		};
		if (!naFachada) {
			return false;
		}
		boolean frenteEmZ = p.frente() == Predio.Frente.OESTE || p.frente() == Predio.Frente.LESTE;
		int comprimento = frenteEmZ ? p.z1() - p.z0() + 1 : p.x1() - p.x0() + 1;
		int u = frenteEmZ ? z - p.z0() : x - p.x0();
		return u == comprimento / 2 || (comprimento >= 10 && u == comprimento / 2 - 1);
	}

	/** A janela: na casa, uma de 1 bloco a cada 3; no sobrado, largas, entre os pilares, e mais altas. */
	private static boolean janela(Predio p, int u, int noAndar) {
		if (p.tipo() == Tipo.SOBRADO) {
			return (noAndar == 2 || noAndar == 3) && u % 4 != 0;
		}
		return noAndar == 2 && u % 3 == 1;
	}

	/** O entulho que a explosão espalhou no chão em volta, fora dos prédios: mais perto, mais. */
	private static boolean entulhoEspalhado(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0, Explosao e, List<Planta> plantas,
			Estrago estrago) {
		double alcance = e.raio() * 1.7;
		int xa = Math.max(x0, (int) Math.floor(e.x() - alcance));
		int xb = Math.min(x0 + 15, (int) Math.ceil(e.x() + alcance));
		int za = Math.max(z0, (int) Math.floor(e.z() - alcance));
		int zb = Math.min(z0 + 15, (int) Math.ceil(e.z() + alcance));
		boolean fez = false;
		for (int x = xa; x <= xb; x++) {
			for (int z = za; z <= zb; z++) {
				double d = e.distancia(x, z);
				if (d >= alcance || dentroDeAlgum(plantas, x, z)) {
					continue;
				}
				double chance = 0.5 * Math.pow(1 - d / alcance, 2);
				double r = estrago.dado(x, (int) e.y(), z, 78);
				if (r >= chance) {
					continue;
				}
				int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
				if (!level.getBlockState(pos.set(x, topo, z)).isFaceSturdy(level, pos, Direction.UP)) {
					continue;
				}
				colocar(level, pos.set(x, topo + 1, z), r < chance * 0.5 ? BlocosRuinas.ENTULHO : BlocosRuinas.LAJE_DE_ENTULHO);
				fez = true;
			}
		}
		return fez;
	}

	private static boolean dentroDeAlgum(List<Planta> plantas, int x, int z) {
		for (Planta planta : plantas) {
			for (Predio p : planta.predios()) {
				if (p.contem(x, z)) {
					return true;
				}
			}
		}
		return false;
	}

	private static void colocar(WorldGenLevel level, BlockPos pos, Block bloco) {
		level.setBlock(pos, bloco.defaultBlockState(), 2);
	}
}
