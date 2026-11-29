package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.carros.Avioes;
import com.devilsden.carros.Carga;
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
import com.devilsden.ruinas.estrada.GuardadoPorBytes;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;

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
	/**
	 * O MOBILIADO de cada prédio, pela semente dele. Desde a B1 da rota nova (28/11/2026), um LRU por bytes, seguro entre threads (o
	 * GuardadoPorBytes das Ruínas; o peso pelo {@link #peso(Interiores.Mobiliado)}, calibrado pelo PesoDoMobiliadoTest): antes, o mapa
	 * recomeçava inteiro ao passar de 1.500 prédios. O orçamento (PROPOSTA): ORCAMENTO_MOBILIADO; o doc 05, "A memória dos testes e os
	 * guardados por bytes".
	 */
	private static final GuardadoPorBytes<Long, Interiores.Mobiliado> GUARDADOS = new GuardadoPorBytes<>("o mobiliado dos prédios",
			Mobiliar.ORCAMENTO_MOBILIADO, Mobiliar::peso);
	/** Os guardados (os baús que viram móveis) de cada prédio, e os móveis de cada obra da indústria (pelo canto e pelo y da colocada). */
	private static final GuardadoPorBytes<Long, List<Guardados.Guardado>> BAUS = new GuardadoPorBytes<>("os baús dos prédios",
			Mobiliar.ORCAMENTO_BAUS, l -> 96 + 56L * l.size());
	private static final GuardadoPorBytes<Long, List<Interiores.Movel>> DA_INDUSTRIA = new GuardadoPorBytes<>("os móveis das obras da indústria",
			Mobiliar.ORCAMENTO_BAUS, l -> 96 + 56L * l.size());
	/** Os orçamentos (a B1 da rota nova, 28/11/2026; PROPOSTA): o mobiliado, e os baús e os móveis da indústria (cada um). */
	public static final long ORCAMENTO_MOBILIADO = 16L << 20;
	public static final long ORCAMENTO_BAUS = 2L << 20;
	/** Os prédios cuja conta falhou (o aviso sai uma vez só). */
	private static final Set<Long> FALHAS = ConcurrentHashMap.newKeySet();
	/** O rumo em x e z (0 norte, 1 leste, 2 sul, 3 oeste; o mesmo do Comodos). */
	private static final int[] DX = {0, 1, 0, -1};
	private static final int[] DZ = {-1, 0, 1, 0};

	/** Esquece os móveis guardados (o mundo novo: o desenho dos prédios depende da chave da queda, que é do mundo). */
	static void esquecer() {
		GUARDADOS.esquecer();
		BAUS.esquecer();
		DA_INDUSTRIA.esquecer();
	}

	/** Os guardados do prédio (os baús e os barris do desenho que viram móveis), feitos uma vez e guardados. */
	public static List<Guardados.Guardado> guardadosDoPredio(Rodovias rodovias, Planta planta, Predio p) {
		List<Guardados.Guardado> g = BAUS.get(p.semente());
		if (g != null) {
			return g;
		}
		List<Guardados.Guardado> novos = Guardados.doPredio(p, rodovias.volume(p, planta.explosoes()));
		return BAUS.guardarSeNaoTem(p.semente(), novos);
	}

	/** Os móveis de uma obra da indústria (a entrada ou um lote), feitos uma vez e guardados. */
	public static List<Interiores.Movel> daObra(PlantaDaIndustria.Colocada c, InterioresDaIndustria.DeQue de, double estado) {
		long chave = Povoados.mistura(((long) c.x0() << 32) ^ (c.z0() & 0xFFFFFFFFL) ^ (long) c.y0() * 0x9E3779B97F4A7C15L);
		List<Interiores.Movel> m = DA_INDUSTRIA.get(chave);
		if (m != null) {
			return m;
		}
		List<Interiores.Movel> novos = InterioresDaIndustria.noMundo(c, de, estado);
		return DA_INDUSTRIA.guardarSeNaoTem(chave, novos);
	}

	/** Os móveis do prédio, feitos uma vez e guardados. */
	public static List<Interiores.Movel> doPredio(Rodovias rodovias, Planta planta, Predio p) {
		return mobiliadoDoPredio(rodovias, planta, p).moveis();
	}

	/** O prédio mobiliado (os móveis, os emprestados da parte 2, o ambiente final de cada cômodo e a cena), feito uma vez e guardado. */
	public static Interiores.Mobiliado mobiliadoDoPredio(Rodovias rodovias, Planta planta, Predio p) {
		Interiores.Mobiliado guardado = GUARDADOS.get(p.semente());
		if (guardado != null) {
			return guardado;
		}
		// o volume pedido antes, fora daqui (o Rodovias o guarda no guardado dele); o get e o guardarSeNaoTem: duas threads podem fazer a mesma conta
		Interiores.Mobiliado novos = Interiores.mobiliado(p, rodovias.volume(p, planta.explosoes()));
		return GUARDADOS.guardarSeNaoTem(p.semente(), novos);
	}

	/**
	 * O peso do mobiliado em bytes (a B1): os móveis (o registro de 48 bytes e a referência na lista), os emprestados (40 e 4), os ambientes
	 * (uma referência cada) e as listas. Calibrado pelo PesoDoMobiliadoTest (o heap medido com o guardado cheio e vazio).
	 */
	static long peso(Interiores.Mobiliado m) {
		return 200 + 56L * m.moveis().size() + 48L * m.emprestados().size() + 8L * m.ambientes().size();
	}

	/** O guardado do mobiliado (a medida do PesoDoMobiliadoTest). */
	static GuardadoPorBytes<Long, Interiores.Mobiliado> guardadoDoMobiliado() {
		return GUARDADOS;
	}

	/** Os três guardados por bytes do Mobiliar: o mobiliado, os baús e os móveis da indústria (o peso dos baús e a soma dos orçamentos). */
	static List<GuardadoPorBytes<Long, ?>> guardados() {
		return List.of(GUARDADOS, BAUS, DA_INDUSTRIA);
	}

	@Override
	public boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		// a L1 da Alpha (20/11/2026): a REDE DE SEGURANÇA no fim do chunk, também depois de uma exceção (o finally)
		Rede rede = new Rede();
		boolean fez = false;
		try {
			fez = mobiliar(level, x0, z0, rodovias, rede);
		} finally {
			try {
				fez |= rede(level, x0, z0, rede);
			} catch (RuntimeException e) {
				avisar(x0, z0, e);
			}
		}
		return fez;
	}

	/** O chunk inteiro (o de antes da L1): os prédios, o lixo, a indústria, as bases e o metrô. */
	private static boolean mobiliar(WorldGenLevel level, int x0, int z0, Rodovias rodovias, Rede rede) {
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
							// a L1: o lugar que a troca tentou (a rede diz o porquê do baú que sobrar ali)
							rede.tentados.add(BlockPos.asLong(g.x(), g.y(), g.z()));
							fez |= trocarGuardado(level, pos, g);
						}
					}
				} catch (RuntimeException e) {
					rede.excecao = true;
					avisar(x0, z0, e);
				}
				if (Ambiente.doTipo(p.tipo()) == Ambiente.NENHUM) {
					continue;
				}
				Interiores.Mobiliado mobiliado;
				try {
					mobiliado = mobiliadoDoPredio(rodovias, planta, p);
				} catch (RuntimeException e) {
					// um prédio que a conta não entende fica sem móveis; a geração do mundo não pode cair por causa da decoração
					if (FALHAS.add(p.semente())) {
						DevilsDenDecoracao.LOGGER.warn("[{}] o prédio {} em ({}, {}) ficou sem móveis", DevilsDenDecoracao.MOD_ID, p.tipo(), p.x0(),
								p.z0(), e);
					}
					continue;
				}
				try {
					// a L1 da Alpha (20/11/2026): o lugar do loot dos fechados do prédio (o nível do tipo, a chance do estado, o cômodo saqueado)
					LootDoPredio loot = lootDoPredio(rodovias, planta, p, mobiliado);
					for (Interiores.Movel m : mobiliado.moveis()) {
						if (m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15) {
							continue;
						}
						fez |= por(level, pos, m, rodovias, veiculos, x0, z0, loot.de(m));
					}
					// os emprestados da parte 2 (a luminária do metrô, o varal, a mala), depois dos móveis
					for (Interiores.Emprestado e : mobiliado.emprestados()) {
						if (e.x() >= x0 && e.x() <= x0 + 15 && e.z() >= z0 && e.z() <= z0 + 15) {
							fez |= emprestar(level, pos, e, veiculosEm(rodovias, veiculos, e.x(), e.z()));
						}
					}
					// a onda 2 (a frente 2A, 31/10/2026): a mancha de óleo e os calços nas baias vazias do quartel (o contrato das baias da 2C)
					for (Interiores.Movel m : InterioresDaEmergencia.manchasNasBaias(rodovias, planta, p)) {
						if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
							fez |= por(level, pos, m, rodovias, veiculos, x0, z0, loot.de(m));
						}
					}
					// a onda 3 (a frente 3D, 05/11/2026): o que a 3D põe na calçada da frente (a base 3 da 3I): a cadeira de fio da casa da vila, o
					// carrinho ambulante da escola e o rastro do mercado saqueado, fora das células que a 3I usou ali
					List<Interiores.Movel> da3D = Interiores3D.daCalcada(rodovias, planta, p, mobiliado);
					for (Interiores.Movel m : da3D) {
						if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
							fez |= por(level, pos, m, rodovias, veiculos, x0, z0, loot.de(m));
						}
					}
					// a onda 4 (a frente 4A, 06/11/2026): a lixeira seletiva na calçada da frente do mercado, fora das células da 3I e da 3D
					for (Interiores.Movel m : Rua4A.daCalcada(rodovias, planta, p, da3D)) {
						if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
							fez |= por(level, pos, m, rodovias, veiculos, x0, z0, loot.de(m));
						}
					}
					// a onda 4 (a frente 4D, 13/11/2026): o lixo acumulado no térreo aberto da torre e do shopping (o corte 5: a vitrine estilhaçada do
					// lado do vento), nas células livres coladas nela
					for (Interiores.Movel m : Rua4D.noTerreo(rodovias, planta, p, mobiliado)) {
						if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
							fez |= por(level, pos, m, rodovias, veiculos, x0, z0, loot.de(m));
						}
					}
					// a 4A (10/11/2026): o macaco erguido debaixo da asa do avião do hangar (a conta do mundo: o plano dos aviões dos Carros)
					if (planta instanceof com.devilsden.ruinas.cidade.PlantaDoAeroporto aeroporto && p.tipo() == Predio.Tipo.HANGAR) {
						for (Interiores.Movel m : Aeroporto4A.debaixoDasAsas(rodovias, aeroporto, p)) {
							if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
								fez |= por(level, pos, m, rodovias, veiculos, x0, z0, loot.de(m));
							}
						}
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
		// a decoração parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): fora dos Predio, as classes da 1F, cada uma com o que é seu no chunk
		// (por enquanto, nada): os interiores das bases e o metrô
		try {
			fez |= InterioresDaBase.construir(level, x0, z0, rodovias);
		} catch (RuntimeException e) {
			avisar(x0, z0, e);
		}
		try {
			fez |= InterioresDoMetro.construir(level, x0, z0, rodovias);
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
		// a 3D (05/11/2026): o baú de brinquedos do loot, fechado, na cor pela posição (as variantes 0 a 3)
		int variante = qual == Mobilia.BAU_DE_BRINQUEDOS ? (int) (LixoNasRuas.dado(g.x(), g.z(), 0x3D) * 4) : 0;
		// a 4A (06/11/2026): o guarda-volumes do loot, fechado, na cor do terminal (a variante que o Guardados deu)
		if (qual == Mobilia.GUARDA_VOLUMES && g.variante() >= 0) {
			variante = g.variante();
		}
		if (!level.setBlock(aqui, BlocosDaDecoracao.bloco(qual).estado(g.rumo(), g.estado(), variante), 2)) {
			return false;
		}
		// a L1 da Alpha (20/11/2026): a tabela de um dos 14 (a categoria do prédio) vira a do papel do achado do móvel no mesmo nível, com a
		// mesma semente (o saqueado, sem tabela, fica vazio)
		conteudo = LootNosMoveis.trocarTabela(conteudo, qual, level.getSeed(), g.x(), g.y(), g.z());
		if (!conteudo.isEmpty() && level.getBlockEntity(aqui) instanceof RandomizableContainerBlockEntity novo) {
			// o load lê a tabela e a semente (sorteio na primeira abertura) ou os itens, como o jogo grava; nunca o getItem aqui (o
			// unpackLootTable sem o mundo do bloco quebra na geração)
			novo.load(conteudo);
		}
		return true;
	}

	/** O que a troca do chunk deixou para a rede de segurança dizer o porquê: os lugares que ela tentou e se caiu numa exceção. */
	private static final class Rede {
		final Set<Long> tentados = new HashSet<>();
		boolean excecao;
	}

	/**
	 * A REDE DE SEGURANÇA (a L1 da Alpha jogável, 20/11/2026; o dono: "Não existem mais esses baús no mapa"): no fim do Mobiliar de cada
	 * chunk (também depois de uma exceção), os blocos com ficha do chunk (os da geração, com a ficha pendente "DUMMY"); todo baú, baú com
	 * armadilha ou barril do jogo que sobrou vira o GAVETEIRO (o barril, o TAMBOR), virado como ele, com a gravação inteira (a tabela
	 * trocada como na troca); o log diz onde e por quê. A troca de hoje não deixou baú nas amostras da L0: a rede é para o caso que falha.
	 */
	private static boolean rede(WorldGenLevel level, int x0, int z0, Rede rede) {
		boolean fez = false;
		for (BlockPos p : level.getChunk(x0 >> 4, z0 >> 4).getBlockEntitiesPos()) {
			BlockState antes = level.getBlockState(p);
			boolean barril = antes.getBlock() instanceof BarrelBlock;
			if (!barril && !(antes.getBlock() instanceof ChestBlock) || !level.ensureCanWrite(p)) {
				continue;
			}
			Mobilia qual = daRede(barril);
			int rumo = rumoDaRede(antes);
			BlockEntity velho = level.getBlockEntity(p);
			CompoundTag conteudo = LootNosMoveis.trocarTabela(paraOGuardado(velho == null ? null : velho.saveWithoutMetadata()), qual,
					level.getSeed(), p.getX(), p.getY(), p.getZ());
			String porque = rede.tentados.contains(p.asLong()) ? "a troca tentou e não trocou ali"
					: rede.excecao ? "a troca do chunk caiu numa exceção" : "fora dos guardados do desenho";
			level.getChunk(p).removeBlockEntity(p);
			if (!level.setBlock(p, BlocosDaDecoracao.bloco(qual).estado(rumo, LootNosMoveis.estadoDaRede(level.getSeed(), p.getX(), p.getY(),
					p.getZ())), 2)) {
				DevilsDenDecoracao.LOGGER.warn("[{}] a rede não conseguiu trocar o {} em ({}, {}, {}) ({})", DevilsDenDecoracao.MOD_ID,
						antes.getBlock(), p.getX(), p.getY(), p.getZ(), porque);
				continue;
			}
			if (!conteudo.isEmpty() && level.getBlockEntity(p) instanceof RandomizableContainerBlockEntity novo) {
				novo.load(conteudo);
			}
			DevilsDenDecoracao.LOGGER.warn("[{}] a rede trocou o {} em ({}, {}, {}) pelo {}: {}", DevilsDenDecoracao.MOD_ID, antes.getBlock(),
					p.getX(), p.getY(), p.getZ(), qual, porque);
			fez = true;
		}
		return fez;
	}

	/**
	 * A rede de segurança sozinha no chunk de canto (x0, z0) (o GameTest e o dev: o mundo rodando também é um WorldGenLevel), sem o porquê
	 * da troca ("fora dos guardados do desenho"). Diz se trocou algo.
	 */
	public static boolean redeDeSeguranca(WorldGenLevel level, int x0, int z0) {
		return rede(level, x0, z0, new Rede());
	}

	/** O móvel da rede no lugar do contêiner do jogo: o barril vira o tambor; o baú (e o com armadilha), o gaveteiro. */
	static Mobilia daRede(boolean barril) {
		return barril ? Mobilia.TAMBOR : Mobilia.GAVETEIRO;
	}

	/** O rumo do móvel da rede: o da frente do baú ou do barril deitado (o barril em pé, o norte). */
	static int rumoDaRede(BlockState s) {
		return rumoDaRede(s.hasProperty(ChestBlock.FACING) ? s.getValue(ChestBlock.FACING)
				: s.hasProperty(BarrelBlock.FACING) ? s.getValue(BarrelBlock.FACING) : Direction.NORTH);
	}

	/** O rumo do móvel (0 norte, 1 leste, 2 sul, 3 oeste) que olha para 'frente'; para cima e para baixo, o norte. */
	static int rumoDaRede(Direction frente) {
		// o inverso do BlocoMovel.direcao, sem tocar no BlocoMovel: a classe do bloco inicia o registro do jogo ("Not bootstrapped" no teste
		// sem o jogo; a ressalva do integrador de 20/11/2026)
		return switch (frente) {
			case EAST -> 1;
			case SOUTH -> 2;
			case WEST -> 3;
			default -> 0;
		};
	}

	/**
	 * O lugar do loot dos fechados de um prédio (a L1): o do tipo e do estado (LootNosMoveis.doPredio) e, nas células do cômodo da cena
	 * saqueada (a sala, o mercado, a farmácia) e na vendinha saqueada, a chance dos saqueados.
	 */
	record LootDoPredio(LootNosMoveis.Lugar lugar, Set<Long> saqueadas, boolean todoSaqueado) {
		LootNosMoveis.Lugar de(Interiores.Movel m) {
			return this.todoSaqueado || this.saqueadas.contains(BlockPos.asLong(m.x(), m.y(), m.z()))
					? this.lugar.comChance(LootNosMoveis.CHANCE_NOS_SAQUEADOS) : this.lugar;
		}
	}

	private static LootDoPredio lootDoPredio(Rodovias rodovias, Planta planta, Predio p, Interiores.Mobiliado mobiliado) {
		return lootDoPredio(p, () -> rodovias.volume(p, planta.explosoes()), mobiliado);
	}

	/**
	 * O mesmo, sem o jogo (o teste): o volume só é lido no prédio com a cena saqueada (rara), para achar as células do cômodo dela (o x, o y
	 * do piso e o z do mundo).
	 */
	static LootDoPredio lootDoPredio(Predio p, java.util.function.Supplier<com.devilsden.ruinas.cidade.Volume> volume,
			Interiores.Mobiliado mobiliado) {
		LootNosMoveis.Lugar lugar = LootNosMoveis.doPredio(p);
		// a vendinha saqueada (12% das vendinhas: o 1º sorteio das receitas, Interiores.receitas)
		boolean vendinha = Ambiente.doTipo(p.tipo()) == Ambiente.VENDINHA
				&& new java.util.SplittableRandom(Povoados.mistura(p.semente() ^ Interiores.SAL)).nextDouble() < Interiores.SAQUEADA;
		Interiores.Cena cena = mobiliado.cena();
		if (cena != Interiores.Cena.SALA_SAQUEADA && cena != Interiores.Cena.MERCADO_SAQUEADO && cena != Interiores.Cena.FARMACIA_SAQUEADA
				|| mobiliado.comodoDaCena() < 0) {
			return new LootDoPredio(lugar, Set.of(), vendinha);
		}
		Set<Long> celulas = new HashSet<>();
		List<Comodos.Comodo> comodos = Interiores.comodos(p, volume.get());
		if (mobiliado.comodoDaCena() < comodos.size()) {
			Comodos.Comodo c = comodos.get(mobiliado.comodoDaCena());
			for (int i : c.celulas) {
				celulas.add(BlockPos.asLong(p.x0() + i % c.largura, p.piso() + c.y, p.z0() + i / c.largura));
			}
		}
		return new LootDoPredio(lugar, Set.copyOf(celulas), vendinha);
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
				// a L1 da Alpha (20/11/2026): o loot dos fechados da obra (o T1 do galpão, a chance do estado da obra)
				LootNosMoveis.Lugar lugar = new LootNosMoveis.Lugar(LootNosMoveis.NIVEL_DA_INDUSTRIA, LootNosMoveis.chance((Double) o[2]));
				for (Interiores.Movel m : daObra(c, (InterioresDaIndustria.DeQue) o[1], (Double) o[2])) {
					if (m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15 || m.mobilia().duplo()) {
						continue;
					}
					int y = ondePor(level, pos, m.mobilia(), m.x(), m.y(), m.z(), veiculos);
					if (y != Integer.MIN_VALUE) {
						level.setBlock(pos.set(m.x(), y, m.z()), BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), m.estado()), 2);
						// a variante da lista (o retoque da 3I a põe depois, no mesmo bloco: a ficha fica)
						LootNosMoveis.gravar(level, pos.immutable(), m.mobilia(), m.estado(), m.variante(), lugar);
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
	 * bicicletários), não do heightmap (senão o lixo subia no teto do ponto de ônibus); na laje de meio bloco, a camada fina em cima dela.
	 * Desde a atualização de variação (a frente 1L, 17/10/2026): os montes de hoje (as mesmas colunas, com mais cor), os FOCOS em volta das
	 * lixeiras e das caçambas (já com a cota: LixoNasRuas.focosDoChunk), as MANCHAS da carga espalhada dos veículos (Carga, do mod Carros) e
	 * o foco grande da FRENTE DE TRABALHO dos aterros sanitários.
	 */
	private static boolean lixo(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0, Rodovias rodovias, Map<Long, Set<Long>> veiculos) {
		boolean fez = false;
		List<Trecho> trechos = rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15);
		List<LixoNasRuas.Lixo> todos = new ArrayList<>(LixoNasRuas.doChunk(trechos, x0, z0));
		todos.addAll(LixoNasRuas.focosDoChunk(rodovias, trechos, x0, z0));
		for (LixoNasRuas.Lixo l : todos) {
			fez |= porLixo(level, pos, rodovias, veiculos, l, topo(rodovias, l.leito(), l.x(), l.z()));
		}
		fez |= manchas(level, pos, x0, z0, rodovias, trechos, veiculos);
		fez |= frenteDeTrabalho(level, pos, x0, z0, rodovias, veiculos);
		// a onda 2 (a frente 2S, 30/10/2026): o socorro na marquise (a maca e o cilindro na mancha do socorro)
		fez |= socorros(level, pos, x0, z0, rodovias, veiculos);
		return fez;
	}

	/**
	 * O topo pela conta (o y onde o lixo fica; com meio, a laje de meio bloco embaixo): na calçada da rua, o Leito.topoDaCalcada (a conta de
	 * sempre); na pista e no acostamento, o asfalto (meio bloco acima na laje da pista).
	 */
	static double topo(Rodovias rodovias, Leito l, int x, int z) {
		if (l.rua().rua() && l.faixa() == Leito.Faixa.CALCADA) {
			return Leito.topoDaCalcada(rodovias.desgaste(), x, z, rodovias.greide().altura(l.rua(), l.estacao()));
		}
		double altura = rodovias.greide().altura(l.rua(), Math.max(0, Math.min(l.rua().comprimento(), l.estacao())));
		int h = (int) Math.floor(altura);
		return l.faixa() == Leito.Faixa.PISTA && altura - h >= 0.5 ? h + 1.5 : h + 1;
	}

	/** Um monte (ou um miúdo) no topo da conta: na laje de meio bloco, a camada fina meio bloco abaixo; senão, só onde cabe. */
	private static boolean porLixo(WorldGenLevel level, BlockPos.MutableBlockPos pos, Rodovias rodovias, Map<Long, Set<Long>> veiculos, LixoNasRuas.Lixo l,
			double topo) {
		Mobilia qual = l.mobilia();
		int y;
		if (Math.abs(topo - Math.rint(topo)) > 1e-6) {
			// a calçada de MEIA-LAJE (a 3ª leva): a camada fina, meio bloco abaixo (em cima da laje), no bloco de cima da laje; só onde a laje
			// de baixo está mesmo ali
			y = (int) Math.floor(topo) + 1;
			if (!cabeNaLaje(level, pos, l.x(), y, l.z(), veiculosEm(rodovias, veiculos, l.x(), l.z()))) {
				return false;
			}
			qual = LixoNasRuas.naLaje(qual);
		} else {
			y = (int) Math.rint(topo);
			if (!cabe(level, pos, l.x(), y, l.z(), veiculosEm(rodovias, veiculos, l.x(), l.z()))) {
				return false;
			}
		}
		double u = LixoNasRuas.dado(l.x(), l.z(), 3);
		Mobilia.Estado e = qual.tomba && u < 0.25 ? Mobilia.Estado.TOMBADO : u < 0.65 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
		level.setBlock(pos.set(l.x(), y, l.z()), BlocosDaDecoracao.bloco(qual).estado(l.rumo(), e), 2);
		return true;
	}

	/**
	 * As MANCHAS da carga espalhada em volta dos veículos (o contrato da Carga, mod Carros, frente 1V; o item 7 do pedido do dono: "a bagagem
	 * espalhada ao lado do carro"): 3 a 8 coisas no círculo de cada mancha, também no asfalto, fora das células que o Carros enche; o que
	 * cai neste chunk. O lixo do caminhão (LIXO) é o dos focos da caçamba; a bagagem, a mudança e a mercadoria, o papelão, as sacolas e os
	 * papéis (a mala é do Carros).
	 */
	private static boolean manchas(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0, Rodovias rodovias, List<Trecho> trechos,
			Map<Long, Set<Long>> veiculos) {
		List<Carga.Mancha> manchas = Carga.manchasPerto(rodovias, x0, z0, QuedasNaMetropole.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
		if (manchas.isEmpty()) {
			return false;
		}
		List<Trecho> vias = new ArrayList<>();
		for (Trecho t : trechos) {
			if (!t.ferrovia()) {
				vias.add(t);
			}
		}
		boolean fez = false;
		for (Carga.Mancha m : manchas) {
			// a onda 2 (a frente 2S): a mancha do socorro é da saúde (a maca e o cilindro: o socorros), não a da bagagem
			if (InterioresDaSaude.daSaude(m)) {
				continue;
			}
			Set<Long> ocupadas = new HashSet<>();
			for (int[] c : m.ocupadas()) {
				ocupadas.add(LixoNasRuas.chave(c[0], c[c.length - 1]));
			}
			int cx = (int) Math.floor(m.x());
			int cz = (int) Math.floor(m.z());
			int n = 3 + (int) (LixoNasRuas.dado(cx, cz, (int) (m.semente() & 0xFF), LixoNasRuas.C_MANCHA) * 6);
			for (int k = 0; k < n; k++) {
				double ang = LixoNasRuas.dado(cx, cz, k, LixoNasRuas.C_MANCHA_ONDE) * 2 * Math.PI;
				double r = Math.sqrt(LixoNasRuas.dado(cz, cx, k, LixoNasRuas.C_MANCHA_ONDE)) * m.raio();
				int x = (int) Math.floor(m.x() + Math.cos(ang) * r);
				int z = (int) Math.floor(m.z() + Math.sin(ang) * r);
				if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15 || ocupadas.contains(LixoNasRuas.chave(x, z))) {
					continue;
				}
				Leito l = Leito.em(vias, x, z);
				if (l == null || l.faixa() == Leito.Faixa.FORA || l.faixa() == Leito.Faixa.CANTEIRO) {
					continue;
				}
				double u = LixoNasRuas.dado(x, z, k, LixoNasRuas.C_MANCHA_QUAL);
				Mobilia qual = switch (m.tipo()) {
					case LIXO -> LixoNasRuas.doFocoDaCacamba(u);
					case MUDANCA -> u < 0.6 ? Mobilia.CAIXA_DE_PAPELAO : u < 0.8 ? Mobilia.SACOS_DE_LIXO : Mobilia.PAPELADA;
					case MERCADORIA -> u < 0.7 ? Mobilia.CAIXA_DE_PAPELAO : u < 0.85 ? Mobilia.SACOLA_RASGADA : Mobilia.GARRAFA_PET;
					default -> u < 0.35 ? Mobilia.SACOLA_RASGADA : u < 0.6 ? Mobilia.PAPELADA : u < 0.8 ? Mobilia.CAIXA_DE_PAPELAO : Mobilia.JORNAL_NO_CHAO;
				};
				LixoNasRuas.Lixo lixo = new LixoNasRuas.Lixo(x, z, qual, (int) (u * 97) & 3, l);
				fez |= porLixo(level, pos, rodovias, veiculos, lixo, topo(rodovias, l, x, z));
			}
		}
		return fez;
	}

	/**
	 * O FOCO GRANDE da frente de trabalho dos aterros sanitários (o lixo à mostra no topo do maciço: AterrosSanitariosDoMundo, a frente 1L):
	 * os sacos, as sacolas, as caixas e os miúdos espalhados por cima, em ~22% das colunas, onde o mundo tem ar e não há veículo (o caminhão
	 * de lixo do mod Carros na plataforma da frente, os lugaresDoCaminhao: a revisão da 1L, 17/10/2026; antes, o lixo não desviava dele).
	 */
	private static boolean frenteDeTrabalho(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0, Rodovias rodovias,
			Map<Long, Set<Long>> veiculos) {
		boolean fez = false;
		for (int[] f : AterrosSanitariosDoMundo.de(rodovias).frentesDeTrabalho(x0, z0, x0 + 15, z0 + 15)) {
			for (int x = Math.max(x0, f[0]); x <= Math.min(x0 + 15, f[2]); x++) {
				for (int z = Math.max(z0, f[1]); z <= Math.min(z0 + 15, f[3]); z++) {
					// a 3D (05/11/2026): o carrinho de mão largado na frente de trabalho, só nas colunas que ficam sem o lixo (o lixo de antes não anda)
					if (LixoNasRuas.dado(x, z, LixoNasRuas.C_FRENTE) >= 0.22 && Obra3D.carrinhoNoAterro(x, z)
							&& cabe(level, pos, x, f[4], z, veiculosEm(rodovias, veiculos, x, z))) {
						double c = LixoNasRuas.dado(x, z, LixoNasRuas.C_FRENTE_QUAL);
						level.setBlock(pos.set(x, f[4], z), BlocosDaDecoracao.bloco(Mobilia.CARRINHO_DE_MAO).estado((int) (c * 31) & 3,
								c < 0.3 ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO, c < 0.6 ? 1 : 0), 2);
						fez = true;
						continue;
					}
					if (LixoNasRuas.dado(x, z, LixoNasRuas.C_FRENTE) >= 0.22 || !cabe(level, pos, x, f[4], z, veiculosEm(rodovias, veiculos, x, z))) {
						continue;
					}
					double u = LixoNasRuas.dado(x, z, LixoNasRuas.C_FRENTE_QUAL);
					Mobilia qual = u < 0.25 ? Mobilia.SACOS_DE_LIXO : u < 0.40 ? Mobilia.SACO_DE_LIXO : u < 0.60 ? Mobilia.SACOLA_RASGADA
							: u < 0.70 ? Mobilia.CAIXA_DE_PAPELAO : u < 0.78 ? Mobilia.LIXO_ESPALHADO : u < 0.86 ? Mobilia.JORNAL_NO_CHAO
									: u < 0.93 ? Mobilia.LATAS_AMASSADAS : Mobilia.GARRAFA_PET;
					Mobilia.Estado e = u * 7 % 1 < 0.7 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
					level.setBlock(pos.set(x, f[4], z), BlocosDaDecoracao.bloco(qual).estado((int) (u * 31) & 3, e), 2);
					fez = true;
				}
			}
		}
		return fez;
	}

	/** O lugar serve: não é de veículo, o mundo tem ar e o bloco de baixo tem a face de cima firme. */
	static boolean cabe(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, Set<Long> veiculos) {
		if (veiculos.contains(BlockPos.asLong(x, y, z)) || !level.getBlockState(pos.set(x, y, z)).isAir()) {
			return false;
		}
		return level.getBlockState(pos.set(x, y - 1, z)).isFaceSturdy(level, pos, Direction.UP);
	}

	/**
	 * Cabe a camada fina da meia-laje (o _NA_LAJE, desenhado meio bloco abaixo) em (x, y, z): o ar ali, fora dos veículos, e a laje de meio
	 * bloco DE BAIXO embaixo (a calçada de meia-laje; desde o conserto do metrô, 30/10/2026, também a plataforma de meio bloco).
	 */
	static boolean cabeNaLaje(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, Set<Long> veiculos) {
		if (veiculos.contains(BlockPos.asLong(x, y, z)) || !level.getBlockState(pos.set(x, y, z)).isAir()) {
			return false;
		}
		BlockState laje = level.getBlockState(pos.set(x, y - 1, z));
		return laje.getBlock() instanceof SlabBlock && laje.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
	}

	/** As células dos veículos do chunk que contém (x, z), feitas uma vez por chamada. */
	static Set<Long> veiculosEm(Rodovias rodovias, Map<Long, Set<Long>> veiculos, int x, int z) {
		int cx = x & ~15;
		int cz = z & ~15;
		return veiculos.computeIfAbsent(BlockPos.asLong(cx, 0, cz), k -> veiculos(rodovias, cx, cz));
	}

	/**
	 * Põe o móvel do prédio (o porNoLugar) e, desde a L1 da Alpha (20/11/2026), grava o loot do fechado na ficha dele (o LootNosMoveis, no
	 * 'lugar' do prédio; null: nenhum).
	 */
	private static boolean por(WorldGenLevel level, BlockPos.MutableBlockPos pos, Interiores.Movel m, Rodovias rodovias,
			Map<Long, Set<Long>> veiculos, int x0, int z0, LootNosMoveis.Lugar lugar) {
		int y = porNoLugar(level, pos, m, rodovias, veiculos, x0, z0);
		if (y == Integer.MIN_VALUE) {
			return false;
		}
		LootNosMoveis.gravar(level, new BlockPos(m.x(), y, m.z()), m.mobilia(), m.estado(), m.variante(), lugar);
		return true;
	}

	/** Põe o móvel do prédio no mundo; devolve o y do bloco dele (o da ficha, no de dois blocos a cabeceira), ou Integer.MIN_VALUE. */
	private static int porNoLugar(WorldGenLevel level, BlockPos.MutableBlockPos pos, Interiores.Movel m, Rodovias rodovias,
			Map<Long, Set<Long>> veiculos, int x0, int z0) {
		// a 3D (05/11/2026): o de parede caído no chão (o armário aéreo com os cacos) vai no chão, como os outros do chão
		if (m.mobilia().naParede() && !m.mobilia().noChaoNaVariante(m.variante())) {
			return porNaParede(level, pos, m, veiculosEm(rodovias, veiculos, m.x(), m.z()), x0, z0) ? m.y() + 1 : Integer.MIN_VALUE;
		}
		// a 3D: o cordão das bandeirinhas no ar (de um apoio ao outro: a conta já conferiu os apoios no Volume); o embolado no chão vai no chão
		if (m.mobilia() == Mobilia.BANDEIRINHAS && !Praca3D.noChaoDoCordao(m.variante())) {
			return porNoAr(level, pos, m, veiculosEm(rodovias, veiculos, m.x(), m.z())) ? m.y() : Integer.MIN_VALUE;
		}
		// a base 1 (a frente 2S, 30/10/2026): o pendurado no teto (o tombado dele é o caído no chão: vai como os outros)
		if (m.mobilia().noTeto() && m.estado() != Mobilia.Estado.TOMBADO) {
			// a base 2 (a frente 2A, 31/10/2026): o pendurado de parede (o painel no alto da parede, a placa na parede), pela variante
			if (m.mobilia().naParedeNaVariante(m.variante())) {
				return porNaParedeAlta(level, pos, m, veiculosEm(rodovias, veiculos, m.x(), m.z()), x0, z0) ? m.y() : Integer.MIN_VALUE;
			}
			return porNoTeto(level, pos, m, veiculosEm(rodovias, veiculos, m.x(), m.z())) ? m.y() : Integer.MIN_VALUE;
		}
		int y = ondePor(level, pos, m.mobilia(), m.x(), m.y(), m.z(), veiculosEm(rodovias, veiculos, m.x(), m.z()));
		if (y == Integer.MIN_VALUE) {
			return Integer.MIN_VALUE;
		}
		// o quadro (a 4ª leva) também confere a parede no bloco DELE (a parte 2, 17/10/2026): a receita olha a parede do piso, e em 35% dos
		// quadros (739 de 2.094 na amostra do InterioresTest) o bloco de cima é a janela, o vidro ou o vão: o quadro ficava no ar, na frente dela.
		// A conta já o tira (Interiores.parteDois, no Volume); aqui é a rede, só no chunk deste (a revisão da 2D)
		if (m.mobilia().noBlocoDeCima() && !paredeAtras(level, pos, m.x(), y, m.z(), m.rumo(), x0, z0)) {
			return Integer.MIN_VALUE;
		}
		BlocoMovel bloco = BlocosDaDecoracao.bloco(m.mobilia());
		BlockState estado = bloco.estado(m.rumo(), m.estado(), m.variante());
		// a 4A (10/11/2026): o macaco erguido debaixo da asa (a variante 5, a sapata no alto) só com o avião em cima (a célula do veículo a 2
		// ou 3 blocos do chão: a asa); sem ela, o erguido (a 1)
		if (m.mobilia() == Mobilia.MACACO_DE_AVIAO && m.variante() == 5 && !debaixoDaAsa(rodovias, m.x(), y, m.z())) {
			estado = bloco.estado(m.rumo(), m.estado(), 1);
		}
		if (bloco instanceof BlocoMovelDuplo) {
			// o móvel de dois blocos entra INTEIRO, as duas metades juntas, quando passa a cabeceira (os pés vêm com ela). Antes, cada metade
			// conferia o ar da outra, e a segunda achava a primeira já posta: saía meia cama. O Interiores só deixa o duplo dentro de um
			// chunk; se ainda assim a outra metade cair fora deste, nenhuma entra.
			if (m.pes()) {
				return Integer.MIN_VALUE;
			}
			int ox = m.x() + DX[m.rumo() & 3];
			int oz = m.z() + DZ[m.rumo() & 3];
			if (ox < x0 || ox > x0 + 15 || oz < z0 || oz > z0 + 15 || !cabe(level, pos, ox, m.y(), oz, veiculosEm(rodovias, veiculos, ox, oz))) {
				return Integer.MIN_VALUE;
			}
			level.setBlock(pos.set(m.x(), m.y(), m.z()), estado.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA), 2);
			level.setBlock(pos.set(ox, m.y(), oz), estado.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES), 2);
			return m.y();
		}
		level.setBlock(pos.set(m.x(), y, m.z()), estado, 2);
		return y;
	}

	/**
	 * A célula (x, y, z) está DEBAIXO DA ASA de um avião do aeroporto (a 4A, 10/11/2026: o macaco erguido com a sapata no alto): uma célula de
	 * seção de avião (Avioes.perto, os do pátio e do hangar) a 2 ou 3 blocos acima, na mesma coluna.
	 */
	static boolean debaixoDaAsa(Rodovias rodovias, int x, int y, int z) {
		int cx = x & ~15;
		int cz = z & ~15;
		for (Avioes.Secao s : Avioes.perto(rodovias, cx, cz, cx + 15, cz + 15).secoes()) {
			for (Pegada.Celula cel : Pegada.celulas(s.carro())) {
				if (cel.x() == x && cel.z() == z && (cel.y() == y + 2 || cel.y() == y + 3)) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * O y onde o móvel entra, ou Integer.MIN_VALUE (a revisão da 4ª leva, 16/10/2026): o lugar do cabe e, para o que passa de 1 bloco (os
	 * altos que seguram até 2 blocos, as bancadas com o painel e o espelho, a cortina), também o bloco de CIMA com ar e sem veículo (senão o
	 * móvel atravessava o teto baixo, o entulho, a laje caída). O quadro vai no bloco de cima do piso, na altura da parede.
	 */
	static int ondePor(WorldGenLevel level, BlockPos.MutableBlockPos pos, Mobilia m, int x, int y, int z, Set<Long> veiculos) {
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

	/**
	 * O DE PAREDE da parte 2 (o relógio, o extintor, o espelho: Mobilia.naParede), no bloco de cima do piso: só onde ele tem ar e nenhum
	 * veículo, e a parede de trás (no rumo oposto ao da frente) tem a face firme virada para ele (nada pendurado no ar). O móvel do chão
	 * embaixo, se houver, fica.
	 */
	static boolean porNaParede(WorldGenLevel level, BlockPos.MutableBlockPos pos, Interiores.Movel m, Set<Long> veiculos, int x0, int z0) {
		int y = m.y() + 1;
		pos.set(m.x(), y, m.z());
		if (level.isOutsideBuildHeight(pos) || veiculos.contains(BlockPos.asLong(m.x(), y, m.z())) || !level.getBlockState(pos).isAir()) {
			return false;
		}
		if (!paredeAtras(level, pos, m.x(), y, m.z(), m.rumo(), x0, z0)) {
			return false;
		}
		// a parte 3 (a 1D, 18/10/2026): o de parede com a variante (a TV no suporte: com a TV ou só o suporte)
		level.setBlock(pos.set(m.x(), y, m.z()), BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), m.estado(), m.variante()), 2);
		return true;
	}

	/**
	 * O DO AR (a 3D, 05/11/2026: o cordão das bandeirinhas por cima da quadra): no y DELE, só onde ele tem ar e nenhum veículo; os apoios (o
	 * alambrado, a parede) a conta já conferiu no Volume, e o cordão inteiro sai da mesma conta (cada pedaço no chunk dele).
	 */
	static boolean porNoAr(WorldGenLevel level, BlockPos.MutableBlockPos pos, Interiores.Movel m, Set<Long> veiculos) {
		pos.set(m.x(), m.y(), m.z());
		if (level.isOutsideBuildHeight(pos) || veiculos.contains(BlockPos.asLong(m.x(), m.y(), m.z())) || !level.getBlockState(pos).isAir()) {
			return false;
		}
		// o pendurado do cordão partido (o bloco de baixo) só debaixo do pedaço do alto dele, já posto (a mesma coluna: o mesmo chunk; a conta
		// o põe depois do do alto): nunca o barbante solto no ar
		if (m.mobilia() == Mobilia.BANDEIRINHAS && m.variante() == Praca3D.PENDURADO
				&& !level.getBlockState(pos.set(m.x(), m.y() + 1, m.z())).is(BlocosDaDecoracao.bloco(Mobilia.BANDEIRINHAS))) {
			return false;
		}
		pos.set(m.x(), m.y(), m.z());
		level.setBlock(pos, BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), m.estado(), m.variante()), 2);
		return true;
	}

	/**
	 * O PENDURADO NO TETO (a base 1, a frente 2S, 30/10/2026; a mesma regra da luminária da parte 2, para os blocos da decoração): no y DELE
	 * (a conta: o bloco debaixo do teto; a cortina do trilho, o bloco do meio do pé-direito de 3), só onde ele e o bloco de baixo (o modelo
	 * desce nele; na cortina, também o do chão) têm ar e nenhum veículo, e o bloco de cima do pendurado (o teto) tem a face de baixo firme.
	 * Nunca lê o chunk vizinho: a coluna é a dele.
	 */
	static boolean porNoTeto(WorldGenLevel level, BlockPos.MutableBlockPos pos, Interiores.Movel m, Set<Long> veiculos) {
		int y = m.y();
		int de = m.mobilia().doTrilho() ? y - 1 : y - 1;
		int teto = m.mobilia().doTrilho() ? y + 2 : y + 1;
		for (int k = de; k < teto; k++) {
			pos.set(m.x(), k, m.z());
			if (level.isOutsideBuildHeight(pos) || veiculos.contains(BlockPos.asLong(m.x(), k, m.z())) || !level.getBlockState(pos).isAir()) {
				return false;
			}
		}
		pos.set(m.x(), teto, m.z());
		if (level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).isFaceSturdy(level, pos, Direction.DOWN)) {
			return false;
		}
		level.setBlock(pos.set(m.x(), y, m.z()), BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), m.estado(), m.variante()), 2);
		return true;
	}

	/**
	 * A BASE 2, A PAREDE NO ALTO (a frente 2A, 31/10/2026): o pendurado de parede (o painel de palhetas no alto da parede do saguão, a placa
	 * presa na parede: Mobilia.naParedeNaVariante) no y DELE, só onde ele tem ar e nenhum veículo, e a parede de trás (no rumo oposto ao da
	 * frente) tem a face firme virada para ele, dentro do chunk (o paredeAtras: a do vizinho vale pela conta, como o de parede da parte 2).
	 */
	static boolean porNaParedeAlta(WorldGenLevel level, BlockPos.MutableBlockPos pos, Interiores.Movel m, Set<Long> veiculos, int x0, int z0) {
		pos.set(m.x(), m.y(), m.z());
		if (level.isOutsideBuildHeight(pos) || veiculos.contains(BlockPos.asLong(m.x(), m.y(), m.z())) || !level.getBlockState(pos).isAir()) {
			return false;
		}
		if (!paredeAtras(level, pos, m.x(), m.y(), m.z(), m.rumo(), x0, z0)) {
			return false;
		}
		level.setBlock(pos.set(m.x(), m.y(), m.z()), BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), m.estado(), m.variante()), 2);
		return true;
	}

	/**
	 * O SOCORRO (a frente 2S, 30/10/2026: o "+2S" da linha socorro_na_marquise): a maca de rodas e o cilindro na mancha do socorro que a 2C
	 * deixou atrás da ambulância do hospital (InterioresDaSaude.socorrosPerto), no y do chão da ambulância ou 1 acima (a pista em meia laje:
	 * a face firme embaixo), fora dos veículos. Na rua e debaixo da marquise (o lote do hospital, onde a mancha da bagagem não ia).
	 */
	private static boolean socorros(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0, Rodovias rodovias, Map<Long, Set<Long>> veiculos) {
		boolean fez = false;
		for (Interiores.Movel m : InterioresDaSaude.socorrosPerto(rodovias, x0, z0)) {
			Set<Long> deles = veiculosEm(rodovias, veiculos, m.x(), m.z());
			for (int y = m.y(); y <= m.y() + 1; y++) {
				if (cabe(level, pos, m.x(), y, m.z(), deles)) {
					level.setBlock(pos.set(m.x(), y, m.z()), BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), m.estado()), 2);
					fez = true;
					break;
				}
			}
		}
		return fez;
	}

	/**
	 * A parede atrás do de parede (no rumo oposto ao da frente, no mesmo y) tem a face firme virada para ele (nada pendurado no ar). Só
	 * olha o mundo DENTRO do chunk (x0, z0): a parede no chunk vizinho pode ainda não existir (o prédio dele é posto quando ele for decorado),
	 * e o de parede sairia ou não pela ordem dos chunks (a revisão da 2D, 17/10/2026; o mesmo jeito do duplo, que nunca lê o vizinho). Lá,
	 * vale a conta: o Interiores só deixa o de parede e o quadro com a parede de verdade atrás deles no Volume.
	 */
	private static boolean paredeAtras(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, int rumo, int x0, int z0) {
		Direction frente = BlocoMovel.direcao(rumo);
		int px = x - frente.getStepX();
		int pz = z - frente.getStepZ();
		if (px < x0 || px > x0 + 15 || pz < z0 || pz > z0 + 15) {
			return true;
		}
		pos.set(px, y, pz);
		return !level.isOutsideBuildHeight(pos) && level.getBlockState(pos).isFaceSturdy(level, pos, frente);
	}

	/**
	 * O EMPRESTADO da parte 2 (o bloco das Ruínas ou dos Carros, como ele é): a luminária do metrô no bloco debaixo do teto (só onde ele tem
	 * ar e o de cima tem a face de baixo firme: o teto) ou caída no chão; o varal no bloco de cima do piso (só no ar); a mala no chão (o lugar
	 * do cabe). Fora dos veículos.
	 */
	private static boolean emprestar(WorldGenLevel level, BlockPos.MutableBlockPos pos, Interiores.Emprestado e, Set<Long> veiculos) {
		int y = e.y() + e.acima();
		BlockState estado = switch (e.qual()) {
			case LUMINARIA_DE_TETO -> com.devilsden.ruinas.BlocosDoMetro.LUMINARIA_DE_TETO.defaultBlockState()
					.setValue(com.devilsden.ruinas.bloco.LuminariaDeTeto.EIXO, (e.rumo() & 1) == 1 ? Direction.Axis.X : Direction.Axis.Z)
					.setValue(com.devilsden.ruinas.bloco.LuminariaDeTeto.ESTADO, com.devilsden.ruinas.bloco.LuminariaDeTeto.Estado.values()[Math.min(2, e.forma())]);
			case VARAL -> com.devilsden.ruinas.BlocosMilitares.VARAL.defaultBlockState()
					.setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, BlocoMovel.direcao(e.rumo()));
			case MALA -> com.devilsden.carros.BlocosCarros.MALA.estado(e.forma() % 3, e.forma() / 3, e.rumo());
			// a onda 2 (a frente 2A): as malas novas e o desencarcerador da 2C (o Miudos2C diz o bloco)
			case MIUDO_DOS_CARROS -> com.devilsden.carros.Miudos2C.estado(new com.devilsden.carros.Miudos2C.Miudo(e.x(), y, e.z(),
					com.devilsden.carros.Miudos2C.Coisa.values()[e.forma() / 16], (e.forma() / 4) % 4, e.forma() % 4, e.rumo()));
		};
		if (e.acima() == 0) {
			if (!cabe(level, pos, e.x(), y, e.z(), veiculos)) {
				return false;
			}
		} else {
			pos.set(e.x(), y, e.z());
			if (level.isOutsideBuildHeight(pos) || veiculos.contains(BlockPos.asLong(e.x(), y, e.z())) || !level.getBlockState(pos).isAir()) {
				return false;
			}
			if (e.qual() == Interiores.Emprestimo.LUMINARIA_DE_TETO) {
				pos.set(e.x(), y + 1, e.z());
				if (level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).isFaceSturdy(level, pos, Direction.DOWN)) {
					return false;
				}
			}
		}
		level.setBlock(pos.set(e.x(), y, e.z()), estado, 2);
		return true;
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

	static void marcar(Set<Long> celulas, Carro c) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			celulas.add(BlockPos.asLong(cel.x(), cel.y(), cel.z()));
		}
	}
}
