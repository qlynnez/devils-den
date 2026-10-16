package com.devilsden.decoracao;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.carros.Avioes;
import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.Paleteiras;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.QuedasNaMetropole;
import com.devilsden.decoracao.bloco.BlocoMovel;
import com.devilsden.decoracao.bloco.BlocoMovelDuplo;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Põe os móveis nos interiores (a 1ª leva da decoração, 15/10/2026; o plano, seção 3.6) e, desde a 2ª leva, o lixo nas calçadas, chunk a chunk, pelo gancho das Ruínas
 * (Estrada.DEPOIS), como os Carros. Para cada prédio com ambiente que encosta no chunk: os móveis dele (Interiores, guardados pela semente
 * do prédio) que caem no chunk, cada um SÓ onde o mundo tem AR (não derruba parede, entulho, baú nem pedaço de carro) e o bloco de baixo
 * tem a face de cima firme (nada voa). Não muda o prédio: o desenho das Ruínas fica como estava.
 *
 * Os VEÍCULOS: a ordem dos ganchos do Fabric não é garantida (o comentário do Estrada.place), e o carro só põe um pedaço onde está livre;
 * por isso a decoração LÊ os veículos do chunk (os de antes do Estacionar: a Frota, as vagas, a frente dos prédios, as paleteiras dos
 * mercados; e o avião e os jogados da queda na metrópole) e desvia das células deles, venha quem vier primeiro.
 * ⚠ Só nos chunks novos: o mundo que já existe não ganha móveis.
 */
public final class Mobiliar implements Estrada.DepoisDasRuinas {
	private static final Map<Long, List<Interiores.Movel>> GUARDADOS = new ConcurrentHashMap<>();
	private static final int GUARDADOS_MAX = 1500;
	/** Os prédios cuja conta falhou (o aviso sai uma vez só). */
	private static final Set<Long> FALHAS = ConcurrentHashMap.newKeySet();
	/** O rumo em x e z (0 norte, 1 leste, 2 sul, 3 oeste; o mesmo do Comodos). */
	private static final int[] DX = {0, 1, 0, -1};
	private static final int[] DZ = {-1, 0, 1, 0};

	/** Esquece os móveis guardados (o mundo novo: o desenho dos prédios depende da chave da queda, que é do mundo). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/** Os móveis do prédio, feitos uma vez e guardados. */
	public static List<Interiores.Movel> doPredio(Rodovias rodovias, Planta planta, Predio p) {
		if (GUARDADOS.size() > GUARDADOS_MAX) {
			GUARDADOS.clear();
		}
		List<Interiores.Movel> guardado = GUARDADOS.get(p.semente());
		if (guardado != null) {
			return guardado;
		}
		// o volume fora do computeIfAbsent (o Rodovias guarda os dele noutro mapa)
		List<Interiores.Movel> novos = Interiores.de(p, rodovias.volume(p, planta.explosoes()));
		GUARDADOS.putIfAbsent(p.semente(), novos);
		return novos;
	}

	@Override
	public boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<Planta> plantas = rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		Map<Long, Set<Long>> veiculos = new HashMap<>();
		boolean fez = false;
		for (Planta planta : plantas) {
			for (Predio p : planta.predios()) {
				if (Ambiente.doTipo(p.tipo()) == Ambiente.NENHUM || !p.encosta(x0, z0, x0 + 15, z0 + 15, 0)) {
					continue;
				}
				List<Interiores.Movel> moveis;
				try {
					moveis = doPredio(rodovias, planta, p);
				} catch (RuntimeException e) {
					// um prédio que a conta não entende fica sem móveis; a geração do mundo não pode cair por causa da decoração
					if (FALHAS.add(p.semente())) {
						DevilsDenDecoracao.LOGGER.warn("[{}] o prédio {} em ({}, {}) ficou sem móveis", DevilsDenDecoracao.MOD_ID, p.tipo(), p.x0(),
								p.z0(), e);
					}
					continue;
				}
				try {
					for (Interiores.Movel m : moveis) {
						if (m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15) {
							continue;
						}
						fez |= por(level, pos, m, rodovias, veiculos, x0, z0);
					}
				} catch (RuntimeException e) {
					// a conta dos veículos (dos Carros) que falha deixa o chunk sem os móveis que faltam; o mundo não cai
					avisar(x0, z0, e);
				}
			}
		}
		try {
			fez |= lixo(level, pos, x0, z0, rodovias, veiculos);
		} catch (RuntimeException e) {
			avisar(x0, z0, e);
		}
		return fez;
	}

	private static void avisar(int x0, int z0, RuntimeException e) {
		if (FALHAS.add(BlockPos.asLong(x0, Integer.MIN_VALUE >> 8, z0))) {
			DevilsDenDecoracao.LOGGER.warn("[{}] o chunk ({}, {}) ficou com a decoração pela metade", DevilsDenDecoracao.MOD_ID, x0, z0, e);
		}
	}

	/**
	 * O LIXO NAS CALÇADAS (a 2ª leva, LixoNasRuas): o topo da calçada sai da conta (o greide da rua e o Leito.topoDaCalcada, como os
	 * bicicletários), não do heightmap (senão o lixo subia no teto do ponto de ônibus); na laje de meio bloco não entra (ficaria voando).
	 */
	private static boolean lixo(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0, Rodovias rodovias, Map<Long, Set<Long>> veiculos) {
		boolean fez = false;
		for (LixoNasRuas.Lixo l : LixoNasRuas.doChunk(rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15), x0, z0)) {
			double topo = Leito.topoDaCalcada(rodovias.desgaste(), l.x(), l.z(), rodovias.greide().altura(l.leito().rua(), l.leito().estacao()));
			if (Math.abs(topo - Math.rint(topo)) > 1e-6) {
				continue;
			}
			int y = (int) Math.rint(topo);
			if (!cabe(level, pos, l.x(), y, l.z(), veiculosEm(rodovias, veiculos, l.x(), l.z()))) {
				continue;
			}
			double u = LixoNasRuas.dado(l.x(), l.z(), 3);
			Mobilia.Estado e = l.mobilia().tomba && u < 0.25 ? Mobilia.Estado.TOMBADO : u < 0.65 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
			level.setBlock(pos.set(l.x(), y, l.z()), BlocosDaDecoracao.bloco(l.mobilia()).estado(l.rumo(), e), 2);
			fez = true;
		}
		return fez;
	}

	/** O lugar serve: não é de veículo, o mundo tem ar e o bloco de baixo tem a face de cima firme. */
	private static boolean cabe(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, Set<Long> veiculos) {
		if (veiculos.contains(BlockPos.asLong(x, y, z)) || !level.getBlockState(pos.set(x, y, z)).isAir()) {
			return false;
		}
		return level.getBlockState(pos.set(x, y - 1, z)).isFaceSturdy(level, pos, Direction.UP);
	}

	/** As células dos veículos do chunk que contém (x, z), feitas uma vez por chamada. */
	private static Set<Long> veiculosEm(Rodovias rodovias, Map<Long, Set<Long>> veiculos, int x, int z) {
		int cx = x & ~15;
		int cz = z & ~15;
		return veiculos.computeIfAbsent(BlockPos.asLong(cx, 0, cz), k -> veiculos(rodovias, cx, cz));
	}

	private static boolean por(WorldGenLevel level, BlockPos.MutableBlockPos pos, Interiores.Movel m, Rodovias rodovias,
			Map<Long, Set<Long>> veiculos, int x0, int z0) {
		if (!cabe(level, pos, m.x(), m.y(), m.z(), veiculosEm(rodovias, veiculos, m.x(), m.z()))) {
			return false;
		}
		BlocoMovel bloco = BlocosDaDecoracao.bloco(m.mobilia());
		BlockState estado = bloco.estado(m.rumo(), m.estado());
		if (bloco instanceof BlocoMovelDuplo) {
			// o móvel de dois blocos entra INTEIRO, as duas metades juntas, quando passa a cabeceira (os pés vêm com ela). Antes, cada metade
			// conferia o ar da outra, e a segunda achava a primeira já posta: saía meia cama. O Interiores só deixa o duplo dentro de um
			// chunk; se ainda assim a outra metade cair fora deste, nenhuma entra.
			if (m.pes()) {
				return false;
			}
			int ox = m.x() + DX[m.rumo() & 3];
			int oz = m.z() + DZ[m.rumo() & 3];
			if (ox < x0 || ox > x0 + 15 || oz < z0 || oz > z0 + 15 || !cabe(level, pos, ox, m.y(), oz, veiculosEm(rodovias, veiculos, ox, oz))) {
				return false;
			}
			level.setBlock(pos.set(m.x(), m.y(), m.z()), estado.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA), 2);
			level.setBlock(pos.set(ox, m.y(), oz), estado.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES), 2);
			return true;
		}
		level.setBlock(pos.set(m.x(), m.y(), m.z()), estado, 2);
		return true;
	}

	/** As células dos veículos do chunk (os de antes, já filtrados pela queda, e o avião e os jogados da queda na metrópole). */
	static Set<Long> veiculos(Rodovias rodovias, int x0, int z0) {
		Set<Long> celulas = new HashSet<>();
		QuedasNaMetropole.NoChunk queda = QuedasNaMetropole.perto(rodovias, x0, z0, x0 + 15, z0 + 15);
		Estacionar.DeAntes deAntes = Estacionar.veiculosDoChunk(rodovias, x0, z0, queda);
		for (Carro c : deAntes.carros()) {
			marcar(celulas, c);
		}
		for (Paleteiras.Paleteira p : deAntes.paleteiras()) {
			marcar(celulas, p.carro());
		}
		for (Avioes.Secao s : queda.avioes().secoes()) {
			marcar(celulas, s.carro());
		}
		for (Avioes.PecaSolta j : queda.avioes().pecas()) {
			marcar(celulas, j.carro());
		}
		for (Avioes.PecaSolta j : queda.jogados()) {
			marcar(celulas, j.carro());
		}
		return celulas;
	}

	private static void marcar(Set<Long> celulas, Carro c) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			celulas.add(BlockPos.asLong(cel.x(), cel.y(), cel.z()));
		}
	}
}
