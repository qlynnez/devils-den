package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.devilsden.ruinas.BlocosDaEnergia;
import com.devilsden.ruinas.bloco.FiosBlockEntity;
import com.devilsden.ruinas.bloco.PecaComForma;
import com.devilsden.ruinas.bloco.PecaComVariante;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O TRANSFORMADOR DE POSTE no mundo (a decoração parte 3, a frente 3O, 31/10/2026; a ficha LA 8; a conta é a RedeDaRodovia.transformador):
 * o lugar (lugar: ao lado do poste de madeira, ao longo da rodovia, para um lado sorteado; no de pé, 2 abaixo da cruzeta; no inclinado,
 * pendurado junto do alto do toco; no caído, no chão do acostamento junto do pé), o bloco (a FACING olha para longe do poste) e, no de pé e
 * no estourado, as QUEDAS CURTAS das buchas até os três isoladores da cruzeta (a base 7: os fios guardados no block entity do próprio
 * transformador; no estourado, a bucha partida não tem fio). Só onde o mundo tem ar (o pé do caído, em chão firme); nada aceso.
 */
public final class TransformadorDePoste {
	/** O lugar do transformador (o bloco), o rumo da FACING (0 norte a 3 oeste), a forma, a variante (a cor) e o estado. */
	public record Lugar(int x, int y, int z, int rumo, int forma, int variante, RedeDaRodovia.Transformador estado) {
	}

	/** As buchas no modelo virado para o norte (px): o pé do fio no alto de cada uma. */
	static final double[][] BUCHAS = {{5.2, 17, 8}, {8, 17, 8}, {10.8, 17, 8}};

	private TransformadorDePoste() {
	}

	/** O lugar do transformador do poste p (posto com a base 'base'), ou null se ele não tem. */
	public static Lugar lugar(Trecho t, Desgaste d, List<RedeDaRodovia.Pedaco> pedacos, PostesDeLuz.Poste p, int base) {
		RedeDaRodovia.Transformador tr = RedeDaRodovia.transformador(t, d, pedacos, p);
		if (tr == null) {
			return null;
		}
		int fora = Sinalizacao.rumo(p.foraX(), p.foraZ());
		int rumo = (fora + (d.dado(t.semente(), p.k(), RedeDaRodovia.C_TRANSFORMADOR_LADO) < 0.5 ? 1 : 3)) & 3;
		int[] passo = JuntasDoPoste.passo(rumo);
		int variante = d.dado(t.semente(), p.k() + 1, RedeDaRodovia.C_TRANSFORMADOR_LADO) < 0.7 ? 0 : 1;
		int x = p.x() + passo[0];
		int z = p.z() + passo[1];
		return switch (tr) {
			case NO_POSTE -> new Lugar(x, base + p.toco() - 3, z, rumo, 0, variante, tr);
			case ESTOURADO -> new Lugar(x, base + p.toco() - 3, z, rumo, 1, variante, tr);
			case PENDURADO -> new Lugar(x, base + p.toco() - 2, z, rumo, 4, variante, tr);
			// o caído: do lado de fora do pé (o tronco caído deita ao longo da pista, do lado de cá)
			case CAIDO -> new Lugar(p.x() + JuntasDoPoste.passo(fora)[0], base, p.z() + JuntasDoPoste.passo(fora)[1], rumo, 2, variante, tr);
			case SAQUEADO -> new Lugar(p.x() + JuntasDoPoste.passo(fora)[0], base, p.z() + JuntasDoPoste.passo(fora)[1], rumo, 3, variante, tr);
		};
	}

	/** O ponto do mundo de um ponto do modelo (px, virado para o norte) no bloco (x, y, z) virado para o rumo. */
	static double[] noMundo(int x, int y, int z, int rumo, double[] px) {
		double dx = px[0] - 8;
		double dz = px[2] - 8;
		for (int k = 0; k < (rumo & 3); k++) {
			double t = dx;
			dx = -dz;
			dz = t;
		}
		return new double[] {x + (8 + dx) / 16, y + px[1] / 16, z + (8 + dz) / 16};
	}

	/** As quedas das buchas do transformador de pé (2 no estourado) até os isoladores da cruzeta mais perto de cada uma (no mundo). */
	public static List<FichaDosFios.Fio> quedas(Lugar l, PostesDeLuz.Poste p, int base) {
		List<FichaDosFios.Fio> fios = new ArrayList<>();
		if (l.forma() > 1) {
			return fios;
		}
		List<double[]> pontas = new ArrayList<>(FichaDosFios.pontas(p, base, 3).subList(0, 3));
		for (int i = 0; i < BUCHAS.length; i++) {
			if (l.forma() == 1 && i == 2) {
				continue;
			}
			double[] a = noMundo(l.x(), l.y(), l.z(), l.rumo(), BUCHAS[i]);
			pontas.sort(Comparator.comparingDouble(q -> Math.hypot(q[0] - a[0], q[2] - a[2])));
			double[] b = pontas.remove(0);
			fios.add(FichaDosFios.fita(a, b, FichaDosFios.Material.CABO, 0.04, false, null));
		}
		return fios;
	}

	/** Escreve o transformador do poste p (a base dele no mundo), se ele tiver um e o lugar tiver ar. */
	public static void escrever(WorldGenLevel level, BlockPos.MutableBlockPos pos, Trecho t, Desgaste d, List<RedeDaRodovia.Pedaco> pedacos,
			PostesDeLuz.Poste p, int base) {
		Lugar l = lugar(t, d, pedacos, p, base);
		if (l == null) {
			return;
		}
		int y = l.y();
		if (l.forma() >= 2) {
			// o caído: no chão firme do pé (a coluna de fora pode descer no talude: até 3 abaixo)
			y = -1;
			for (int yy = base + 1; yy >= base - 3; yy--) {
				if (level.getBlockState(pos.set(l.x(), yy - 1, l.z())).isFaceSturdy(level, pos, Direction.UP)) {
					y = yy;
					break;
				}
			}
			if (y < 0) {
				return;
			}
		}
		BlockState atual = level.getBlockState(pos.set(l.x(), y, l.z()));
		if (!atual.isAir() && !atual.canBeReplaced()) {
			return;
		}
		BlockState s = BlocosDaEnergia.TRANSFORMADOR_DE_POSTE.defaultBlockState()
				.setValue(HorizontalDirectionalBlock.FACING, com.devilsden.ruinas.industria.ObrasDaIndustria.direcao(l.rumo()))
				.setValue(PecaComForma.FORMA, l.forma()).setValue(PecaComVariante.VARIANTE, l.variante());
		level.setBlock(pos, s, 2);
		List<FichaDosFios.Fio> fios = quedas(l, p, base);
		if (!fios.isEmpty() && level.getBlockEntity(pos) instanceof FiosBlockEntity be) {
			List<FichaDosFios.Fio> relativos = new ArrayList<>();
			for (FichaDosFios.Fio f : fios) {
				relativos.add(f.relativo(l.x(), y, l.z()));
			}
			be.guardar(relativos);
		}
		if (l.forma() == 3) {
			// as aletas arrancadas do saqueado, no chão ao lado
			int[] passo = JuntasDoPoste.passo(l.rumo());
			BlockState ao = level.getBlockState(pos.set(l.x() + passo[0], y, l.z() + passo[1]));
			if ((ao.isAir() || ao.canBeReplaced()) && level.getBlockState(pos.set(l.x() + passo[0], y - 1, l.z() + passo[1])).isFaceSturdy(level, pos,
					Direction.UP)) {
				level.setBlock(pos.set(l.x() + passo[0], y, l.z() + passo[1]), s.setValue(PecaComForma.FORMA, 5), 2);
			}
		}
	}
}
