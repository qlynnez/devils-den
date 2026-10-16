package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.carros.Avioes;
import com.devilsden.carros.NaIndustria;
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
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Põe os móveis nos interiores (a 1ª leva da decoração, 15/10/2026; o plano, seção 3.6) e, desde a 2ª leva, o lixo nas calçadas, chunk a chunk, pelo gancho das Ruínas
 * (Estrada.DEPOIS), como os Carros. Para cada prédio com ambiente que encosta no chunk: os móveis dele (Interiores, guardados pela semente
 * do prédio) que caem no chunk, cada um SÓ onde o mundo tem AR (não derruba parede, entulho, baú nem pedaço de carro) e o bloco de baixo
 * tem a face de cima firme (nada voa). Não muda o prédio: o desenho das Ruínas fica como estava.
 *
 * Os VEÍCULOS: a ordem dos ganchos do Fabric não é garantida (o comentário do Estrada.place), e o carro só põe um pedaço onde está livre;
 * por isso a decoração LÊ os veículos do chunk (os de antes do Estacionar: a Frota, as vagas, a frente dos prédios, as paleteiras dos
 * mercados; e o avião e os jogados da queda na metrópole) e desvia das células deles, venha quem vier primeiro.
 * Desde a 3ª leva (16/10/2026): os GUARDADOS (o baú e o barril que a Construcao pôs viram o móvel do cômodo, com a mesma tabela de loot e a
 * mesma semente: Guardados), os interiores da INDÚSTRIA (o escritório, o refeitório e os galpões das plantas: InterioresDaIndustria, desviando
 * dos veículos do NaIndustria) e o lixo também na calçada de MEIA-LAJE (a camada fina, meio bloco abaixo, em cima da laje).
 * ⚠ Só nos chunks novos: o mundo que já existe não ganha móveis.
 */
public final class Mobiliar implements Estrada.DepoisDasRuinas {
	private static final Map<Long, List<Interiores.Movel>> GUARDADOS = new ConcurrentHashMap<>();
	/** Os guardados (os baús que viram móveis) de cada prédio, e os móveis de cada obra da indústria (pelo canto e pelo y da colocada). */
	private static final Map<Long, List<Guardados.Guardado>> BAUS = new ConcurrentHashMap<>();
	private static final Map<Long, List<Interiores.Movel>> DA_INDUSTRIA = new ConcurrentHashMap<>();
	private static final int GUARDADOS_MAX = 1500;
	/** Os prédios cuja conta falhou (o aviso sai uma vez só). */
	private static final Set<Long> FALHAS = ConcurrentHashMap.newKeySet();
	/** O rumo em x e z (0 norte, 1 leste, 2 sul, 3 oeste; o mesmo do Comodos). */
	private static final int[] DX = {0, 1, 0, -1};
	private static final int[] DZ = {-1, 0, 1, 0};

	/** Esquece os móveis guardados (o mundo novo: o desenho dos prédios depende da chave da queda, que é do mundo). */
	static void esquecer() {
		GUARDADOS.clear();
		BAUS.clear();
		DA_INDUSTRIA.clear();
	}

	/** Os guardados do prédio (os baús e os barris do desenho que viram móveis), feitos uma vez e guardados. */
	public static List<Guardados.Guardado> guardadosDoPredio(Rodovias rodovias, Planta planta, Predio p) {
		if (BAUS.size() > GUARDADOS_MAX) {
			BAUS.clear();
		}
		List<Guardados.Guardado> g = BAUS.get(p.semente());
		if (g != null) {
			return g;
		}
		List<Guardados.Guardado> novos = Guardados.doPredio(p, rodovias.volume(p, planta.explosoes()));
		BAUS.putIfAbsent(p.semente(), novos);
		return novos;
	}

	/** Os móveis de uma obra da indústria (a entrada ou um lote), feitos uma vez e guardados. */
	public static List<Interiores.Movel> daObra(PlantaDaIndustria.Colocada c, InterioresDaIndustria.DeQue de, double estado) {
		if (DA_INDUSTRIA.size() > GUARDADOS_MAX) {
			DA_INDUSTRIA.clear();
		}
		long chave = Povoados.mistura(((long) c.x0() << 32) ^ (c.z0() & 0xFFFFFFFFL) ^ (long) c.y0() * 0x9E3779B97F4A7C15L);
		List<Interiores.Movel> m = DA_INDUSTRIA.get(chave);
		if (m != null) {
			return m;
		}
		List<Interiores.Movel> novos = InterioresDaIndustria.noMundo(c, de, estado);
		DA_INDUSTRIA.putIfAbsent(chave, novos);
		return novos;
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
				if (!p.encosta(x0, z0, x0 + 15, z0 + 15, 0)) {
					continue;
				}
				// os guardados primeiro (o baú da Construcao vira o móvel do cômodo; o tipo sem ambiente também: o galpão, o armazém)
				try {
					for (Guardados.Guardado g : guardadosDoPredio(rodovias, planta, p)) {
						if (g.x() >= x0 && g.x() <= x0 + 15 && g.z() >= z0 && g.z() <= z0 + 15) {
							fez |= trocarGuardado(level, pos, g);
						}
					}
				} catch (RuntimeException e) {
					avisar(x0, z0, e);
				}
				if (Ambiente.doTipo(p.tipo()) == Ambiente.NENHUM) {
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
		try {
			fez |= industria(level, pos, x0, z0);
		} catch (RuntimeException e) {
			avisar(x0, z0, e);
		}
		return fez;
	}

	/**
	 * O GUARDADO (a 3ª leva): onde o mundo tem o baú (ou o barril) que a Construcao pôs, o móvel guardado do cômodo, com a MESMA tabela e a
	 * MESMA semente do loot (lidas do baú: o "já saqueado", sem tabela, vira o móvel vazio). Sem o baú ali (o mundo velho, o pedaço de carro
	 * por cima), nada muda.
	 * A revisão (16/10/2026): passa a gravação INTEIRA do baú (a tabela e a semente, ou os itens que alguém tenha posto, e o nome), para nada
	 * sumir; e só mexe onde a região deixa escrever (senão o baú perdia o conteúdo e ficava sem o móvel).
	 */
	private static boolean trocarGuardado(WorldGenLevel level, BlockPos.MutableBlockPos pos, Guardados.Guardado g) {
		BlockPos aqui = new BlockPos(g.x(), g.y(), g.z());
		if (level.isOutsideBuildHeight(aqui) || !level.ensureCanWrite(aqui)) {
			return false;
		}
		BlockState antes = level.getBlockState(aqui);
		if (!(antes.getBlock() instanceof ChestBlock) && !(antes.getBlock() instanceof BarrelBlock)) {
			return false;
		}
		BlockEntity velho = level.getBlockEntity(aqui);
		CompoundTag conteudo = paraOGuardado(velho == null ? null : velho.saveWithoutMetadata());
		// o baú sai antes (senão a região devolvia o baú velho no lugar do móvel novo)
		level.getChunk(aqui).removeBlockEntity(aqui);
		// o guardado alto (o guarda-roupa, a geladeira, os armários: seguram até 2 blocos) debaixo de algo (a prateleira, o teto baixo) vira o
		// gaveteiro, com o mesmo loot (a revisão da 4ª leva: o alto atravessava o que estava em cima)
		Mobilia qual = g.mobilia().precisaDoDeCima() && !livreEmCima(level, new BlockPos.MutableBlockPos(), g.x(), g.y(), g.z()) ? Mobilia.GAVETEIRO
				: g.mobilia();
		if (!level.setBlock(aqui, BlocosDaDecoracao.bloco(qual).estado(g.rumo(), g.estado()), 2)) {
			return false;
		}
		if (!conteudo.isEmpty() && level.getBlockEntity(aqui) instanceof RandomizableContainerBlockEntity novo) {
			// o load lê a tabela e a semente (sorteio na primeira abertura) ou os itens, como o jogo grava; nunca o getItem aqui (o
			// unpackLootTable sem o mundo do bloco quebra na geração)
			novo.load(conteudo);
		}
		return true;
	}

	/**
	 * O que passa do baú para o móvel guardado (sem o jogo): a tabela e a semente do loot (LootTable e LootTableSeed) ou, sem tabela, os
	 * itens (Items); e o nome (CustomName). O vazio (o já saqueado) volta vazio.
	 */
	public static CompoundTag paraOGuardado(CompoundTag bau) {
		CompoundTag t = new CompoundTag();
		if (bau == null) {
			return t;
		}
		if (bau.contains(RandomizableContainerBlockEntity.LOOT_TABLE_TAG, 8)) {
			t.putString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG, bau.getString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG));
			if (bau.contains(RandomizableContainerBlockEntity.LOOT_TABLE_SEED_TAG, 4)) {
				t.putLong(RandomizableContainerBlockEntity.LOOT_TABLE_SEED_TAG, bau.getLong(RandomizableContainerBlockEntity.LOOT_TABLE_SEED_TAG));
			}
		} else if (bau.contains("Items", 9) && !bau.getList("Items", 10).isEmpty()) {
			t.put("Items", bau.getList("Items", 10).copy());
		}
		if (bau.contains("CustomName", 8)) {
			t.putString("CustomName", bau.getString("CustomName"));
		}
		return t;
	}

	/** A tabela e a semente do loot de um baú. */
	public record Loot(ResourceLocation tabela, long semente) {
	}

	/** A tabela e a semente do loot do guardado (lidas como o jogo grava: LootTable e LootTableSeed), ou null (o vazio, o já aberto). */
	public static Loot loot(BlockEntity be) {
		return be == null ? null : loot(be.saveWithoutMetadata());
	}

	/** O mesmo, da gravação do baú. */
	public static Loot loot(CompoundTag t) {
		if (!t.contains(RandomizableContainerBlockEntity.LOOT_TABLE_TAG, 8)) {
			return null;
		}
		ResourceLocation id = ResourceLocation.tryParse(t.getString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG));
		return id == null ? null : new Loot(id, t.getLong(RandomizableContainerBlockEntity.LOOT_TABLE_SEED_TAG));
	}

	/**
	 * OS INTERIORES DA INDÚSTRIA (a 3ª leva): o escritório e o refeitório da entrada, os galpões dos lotes, a casa de comando da subestação
	 * (InterioresDaIndustria), só onde o mundo tem ar e fora das células dos veículos do distrito (o NaIndustria: a ordem dos ganchos não é
	 * garantida).
	 */
	private static boolean industria(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0) {
		IndustriasDoMundo mundo = IndustriasDoMundo.de(level.getLevel());
		List<PlantaDaIndustria> perto = mundo.perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		Set<Long> veiculos = new HashSet<>();
		for (Carro c : NaIndustria.perto(mundo, x0, z0, x0 + 15, z0 + 15)) {
			marcar(veiculos, c);
		}
		boolean fez = false;
		for (PlantaDaIndustria p : perto) {
			List<Object[]> obras = new ArrayList<>();
			obras.add(new Object[] {p.entrada(), InterioresDaIndustria.DeQue.ENTRADA, 0.6});
			for (PlantaDaIndustria.LoteNoMundo l : p.lotes()) {
				obras.add(new Object[] {l.colocada(), InterioresDaIndustria.deQue(l.tipo()), l.estado()});
			}
			for (Object[] o : obras) {
				PlantaDaIndustria.Colocada c = (PlantaDaIndustria.Colocada) o[0];
				int[] r = c.retangulo();
				if (r[0] > x0 + 15 || r[2] < x0 || r[1] > z0 + 15 || r[3] < z0) {
					continue;
				}
				for (Interiores.Movel m : daObra(c, (InterioresDaIndustria.DeQue) o[1], (Double) o[2])) {
					if (m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15 || m.mobilia().duplo()) {
						continue;
					}
					int y = ondePor(level, pos, m.mobilia(), m.x(), m.y(), m.z(), veiculos);
					if (y != Integer.MIN_VALUE) {
						level.setBlock(pos.set(m.x(), y, m.z()), BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), m.estado()), 2);
						fez = true;
					}
				}
			}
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
			Mobilia qual = l.mobilia();
			int y;
			if (Math.abs(topo - Math.rint(topo)) > 1e-6) {
				// a calçada de MEIA-LAJE (a 3ª leva): a camada fina, meio bloco abaixo (em cima da laje), no bloco de cima da laje; só onde a laje
				// de baixo está mesmo ali
				y = (int) Math.floor(topo) + 1;
				BlockState laje = level.getBlockState(pos.set(l.x(), y - 1, l.z()));
				if (!(laje.getBlock() instanceof SlabBlock) || laje.getValue(SlabBlock.TYPE) != SlabType.BOTTOM
						|| veiculosEm(rodovias, veiculos, l.x(), l.z()).contains(BlockPos.asLong(l.x(), y, l.z()))
						|| !level.getBlockState(pos.set(l.x(), y, l.z())).isAir()) {
					continue;
				}
				qual = LixoNasRuas.naLaje(qual);
			} else {
				y = (int) Math.rint(topo);
				if (!cabe(level, pos, l.x(), y, l.z(), veiculosEm(rodovias, veiculos, l.x(), l.z()))) {
					continue;
				}
			}
			double u = LixoNasRuas.dado(l.x(), l.z(), 3);
			Mobilia.Estado e = qual.tomba && u < 0.25 ? Mobilia.Estado.TOMBADO : u < 0.65 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
			level.setBlock(pos.set(l.x(), y, l.z()), BlocosDaDecoracao.bloco(qual).estado(l.rumo(), e), 2);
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
		int y = ondePor(level, pos, m.mobilia(), m.x(), m.y(), m.z(), veiculosEm(rodovias, veiculos, m.x(), m.z()));
		if (y == Integer.MIN_VALUE) {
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
		level.setBlock(pos.set(m.x(), y, m.z()), estado, 2);
		return true;
	}

	/**
	 * O y onde o móvel entra, ou Integer.MIN_VALUE (a revisão da 4ª leva, 16/10/2026): o lugar do cabe e, para o que passa de 1 bloco (os
	 * altos que seguram até 2 blocos, as bancadas com o painel e o espelho, a cortina), também o bloco de CIMA com ar e sem veículo (senão o
	 * móvel atravessava o teto baixo, o entulho, a laje caída). O quadro vai no bloco de cima do piso, na altura da parede.
	 */
	private static int ondePor(WorldGenLevel level, BlockPos.MutableBlockPos pos, Mobilia m, int x, int y, int z, Set<Long> veiculos) {
		if (!cabe(level, pos, x, y, z, veiculos)) {
			return Integer.MIN_VALUE;
		}
		if (!m.precisaDoDeCima() && !m.noBlocoDeCima()) {
			return y;
		}
		if (!livreEmCima(level, pos, x, y, z) || veiculos.contains(BlockPos.asLong(x, y + 1, z))) {
			return Integer.MIN_VALUE;
		}
		return m.noBlocoDeCima() ? y + 1 : y;
	}

	/** O bloco de cima tem ar (e está dentro da altura do mundo). */
	private static boolean livreEmCima(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z) {
		pos.set(x, y + 1, z);
		return !level.isOutsideBuildHeight(pos) && level.getBlockState(pos).isAir();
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
