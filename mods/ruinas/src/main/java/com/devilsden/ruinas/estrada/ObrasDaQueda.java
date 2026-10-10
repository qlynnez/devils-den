package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Marca;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.NoChunk;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Zona;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * AS OBRAS DA QUEDA DE AVIÃO DENTRO DA METRÓPOLE (M4A2h-c, 10/10/2026; o plano do M4A2h, 3.6, 3.7 e 5.4, com a crítica, 2, 3, 8 e 16): o
 * CHÃO da queda, um passo do Estrada.place depois da Construcao (os prédios já cortados) e antes do Mobiliario, só nas colunas do próprio
 * chunk. O plano da queda (QuedaNaMetropole, a parte a) diz tudo pela conta; aqui, o que cada coluna recebe (doChunk, conta pura, sem nada
 * do Minecraft: as FAIXAS de cada coluna) e a escrita fina em cima dela (construir). Três tipos de coluna:
 * <ul>
 * <li>o NÚCLEO (a zona NUCLEO do índice: o sulco com a beira, a bacia em T, a cratera do mergulho, os riscos dos motores e da ponta da
 * asa, a terra empurrada): a coluna é da queda. O TOPO é o QuedaNaMetropole.Plano.topo (a mesma função pura que o mod Carros lê: o contrato
 * do plano, 3.6), com o material pela marca: a terra revirada do bioma (Piso.aterro) no fundo e na terra jogada; o asfalto rachado onde
 * era a pista; a calçada sem a laje de cima onde era a calçada e o canteiro (o canteiro esmagado); o chão do bioma no lote arrasado; o
 * concreto queimado (o pavimento) e o chão queimado (a terra) no raio do fogo e no rastro do combustível; e A IDADE (o estudo da
 * destruição, 9: "nada fresco"): o fundo coberto pela areia do bioma (Piso.cobertura) em 20 a 40% do comprimento, em trechos, de um lado
 * só (o vento da cidade). Abaixo do topo, o vão (a caverna, o buraco da pista, o meio bloco de uma laje) enche com a terra do bioma; acima,
 * TUDO sai, pelo laço próprio (a crítica, 16: o Estrada.limparAcima deixa o que a estrada pôs e o "derrubar" dele tira troncos dos chunks
 * vizinhos, o pilar de madeira de um prédio inclusive, conforme a ordem dos chunks). A árvore do canteiro é de uma coluna só: sai inteira
 * com ela;</li>
 * <li>o MONTE fora dos lotes (a zona MONTE: o alto que caiu para a frente, o arrasado que transborda, a saída do rasgo; o de dentro do lote
 * golpeado é do Arquiteto, a parte b): a altura é a do Plano.monte (os blocos inteiros e a laje de entulho no meio bloco que sobra, como o
 * monte do desabamento: Construcao.monteNaRua), em cima da SUPERFÍCIE da coluna pela conta (a regra da Estrada: a pista, a laje da
 * calçada e do canteiro, o chão da planta fora da rua), nunca a do mundo; o vão debaixo da base (o buraco da pista) enche com a terra;</li>
 * <li>o CHÃO QUEIMADO fora do núcleo e dos montes (a crítica, 8): as colunas fora dos lotes a até o raio do fogo (o Plano.noFogo, com a
 * beira pelo ruído), na altura da conta e nunca a do heightmap (o braço do poste do vizinho muda o heightmap conforme a ordem dos chunks);
 * o bloco de cima, aberto para o céu, vira o concreto queimado (o asfalto, a calçada) ou o chão queimado (a terra); a laje do asfalto da
 * pista de meio bloco, a do asfalto rachado (a altura não muda); a laje da calçada e a do canteiro ficam.</li>
 * </ul>
 * Os postes de luz, o mobiliário (a Sinalizacao) e as árvores do canteiro leem a queda pela conta, cada um no passo dele (o braço do poste
 * e o caído passam para o chunk vizinho: decididos aqui, saem iguais em qualquer ordem de chunks): poste, arvore e quedas, abaixo.
 * <p>
 * Nenhum bloco novo, nenhum líquido nem fogo do jogo. ⚑ Os números que não são do plano são proposta do agente: a idade, os pedaços do
 * monte. Os canais da parte c são os de QuedaNaMetropole.CANAIS_DO_CHAO (1680 a 1689).
 */
public final class ObrasDaQueda {
	/** A idade (1680): a fração do sulco coberta e o lado do vento; os trechos cobertos (1681); os pedaços do monte (1682). */
	static final long C_IDADE = QuedaNaMetropole.CANAIS_DO_CHAO[0];
	static final long C_TRECHO = QuedaNaMetropole.CANAIS_DO_CHAO[1];
	static final long C_MONTE = QuedaNaMetropole.CANAIS_DO_CHAO[2];
	/** O vão debaixo do topo (a caverna, o buraco) enche com a terra do bioma até esta profundidade. */
	static final int ENCHE = 12;
	/** A idade (o estudo da destruição, 9): o sulco coberto em 20 a 40% do comprimento, em trechos de TRECHO blocos. ⚑ proposta */
	static final double[] IDADE = {0.2, 0.4};
	static final int TRECHO = 8;
	/** O monte: a viga e o concreto rachado entre o entulho (as chances do Construcao.monteNaRua). */
	static final double VIGA = 0.08;
	static final double CONCRETO = 0.3;

	/** O que vai numa faixa da coluna (construir traduz em bloco do jogo; o bioma dá a terra e a areia). */
	public enum Material {
		/** Tudo de y0 para cima sai (o laço próprio: nada do "derrubar", nada fica). */
		LIMPAR_ACIMA,
		/** O vão de y0 para baixo (o ar, a planta, a laje: o que não é um bloco firme por cima) enche com a terra do bioma, até ENCHE. */
		ENCHER,
		/** O topo do núcleo. */
		ASFALTO_RACHADO, CALCADA, CHAO, TERRA, COBERTURA, CONCRETO_QUEIMADO, CHAO_QUEIMADO,
		/** O monte: os pedaços (a viga: v = eixo, 0 x, 2 z) e a laje de entulho do meio bloco de cima. */
		ENTULHO, CONCRETO_RACHADO, VIGA, LAJE_DE_ENTULHO,
		/** O bloco de cima, se for inteiro e aberto para o céu, vira queimado: o pavimento, o concreto queimado; a terra, o chão queimado. */
		QUEIMAR
	}

	/** O tipo da coluna. */
	public enum Tipo { NUCLEO, MONTE, QUEIMADA }

	/** Uma faixa da coluna: de y0 a y1, o material e a variante. */
	public record Faixa(int y0, int y1, Material material, int v) {
	}

	/**
	 * Uma coluna do chunk: onde, o tipo, o TOPO (o y do bloco de cima que a obra deixa: no núcleo, o QuedaNaMetropole.Plano.topo; no monte, o
	 * último pedaço; na queimada, o bloco que queima) e as faixas na ordem de escrita.
	 */
	public record Coluna(int x, int z, Tipo tipo, int topo, List<Faixa> faixas) {
	}

	/** As obras de um chunk (as colunas na ordem das linhas: z, depois x). */
	public record Obras(List<Coluna> colunas) {
		public static final Obras VAZIA = new Obras(List.of());

		public boolean vazia() {
			return this.colunas.isEmpty();
		}
	}

	/**
	 * As regras da parte c que um teste desliga SÓ PARA A PROVA (nunca no jogo; o jogo passa Set.of()): LIMPAR_ACIMA (a coluna do núcleo
	 * limpa acima do topo; desligada, só o topo é escrito, e o que estava acima fica: a laje, a árvore, o entulho), MONTE_FORA_DOS_LOTES (o
	 * monte daqui só fora dos lotes; desligada, também nos lotes golpeados, que são do Arquiteto) e MOBILIARIO (os postes, o mobiliário e as
	 * árvores do canteiro leem a queda; desligada, o de antes).
	 */
	public enum Regra { LIMPAR_ACIMA, MONTE_FORA_DOS_LOTES, MOBILIARIO }

	private ObrasDaQueda() {
	}

	// =================================================================================================== quem tem
	/**
	 * Os planos das quedas das metrópoles cujo círculo encosta no chunk de canto (x0, z0) (o queda() da planta: só a cidade com o avião). As
	 * peças do poste e do mobiliário passam até 4 blocos para o vizinho: quem lê a queda por elas pergunta pelo plano inteiro, nunca só
	 * pelo índice deste chunk.
	 */
	public static List<Plano> quedas(Rodovias rodovias, int x0, int z0) {
		List<Plano> quedas = new ArrayList<>(1);
		for (PlantaDaMetropole planta : rodovias.metropolesPerto(x0, z0, x0 + 15, z0 + 15, 0)) {
			Plano q = planta.queda();
			if (q != null) {
				quedas.add(q);
			}
		}
		return quedas;
	}

	// ============================================================================================ a escrita (o jogo)
	/** As obras das quedas no chunk de canto (x0, z0); diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		boolean fez = false;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (PlantaDaMetropole planta : rodovias.metropolesPerto(x0, z0, x0 + 15, z0 + 15, 0)) {
			Plano q = planta.queda();
			if (q == null) {
				continue;
			}
			Obras obras = doChunk(q, planta, rodovias.greide(), rodovias.desgaste(), rodovias.povoados(), x0, z0, Set.of());
			for (Coluna c : obras.colunas()) {
				escrever(level, pos, c);
				fez = true;
			}
		}
		return fez;
	}

	/** Escreve uma coluna (só a própria: o mundo só é lido nela, o bioma, o vão debaixo, o bloco que queima). */
	private static void escrever(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c) {
		int x = c.x();
		int z = c.z();
		Piso piso = Piso.de(level.getBiome(pos.set(x, c.topo(), z)));
		for (Faixa f : c.faixas()) {
			switch (f.material()) {
				case LIMPAR_ACIMA -> {
					int alto = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
					for (int y = f.y0(); y < alto; y++) {
						if (!level.getBlockState(pos.set(x, y, z)).isAir()) {
							level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
						}
					}
				}
				case ENCHER -> {
					BlockState terra = piso.aterro.defaultBlockState();
					for (int y = f.y0(); y > f.y0() - ENCHE && y > level.getMinBuildHeight(); y--) {
						BlockState s = level.getBlockState(pos.set(x, y, z));
						if (s.getFluidState().isEmpty() && s.isFaceSturdy(level, pos, Direction.UP)) {
							break;
						}
						level.setBlock(pos, terra, 2);
					}
				}
				case QUEIMAR -> queimar(level, pos, x, f.y0(), z);
				case LAJE_DE_ENTULHO -> {
					// a laje de entulho troca o ar, a planta e a laje da coluna (a da calçada, a do asfalto de meio bloco)
					BlockState s = level.getBlockState(pos.set(x, f.y0(), z));
					if (s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty() || s.getBlock() instanceof SlabBlock) {
						level.setBlock(pos, BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState(), 2);
					}
				}
				default -> {
					BlockState b = bloco(f, piso);
					for (int y = f.y0(); y <= f.y1(); y++) {
						level.setBlock(pos.set(x, y, z), b, 2);
					}
				}
			}
		}
	}

	/** O bloco do jogo de cada material (o bioma dá a terra revirada, o chão e a areia). */
	private static BlockState bloco(Faixa f, Piso piso) {
		Block b = switch (f.material()) {
			case ASFALTO_RACHADO -> BlocosRuinas.ASFALTO_RACHADO;
			case CALCADA -> BlocosRuinas.CALCADA;
			case CHAO -> piso.acostamento;
			case TERRA -> piso.aterro;
			case COBERTURA -> piso.cobertura;
			case CONCRETO_QUEIMADO -> BlocosDoAeroporto.CONCRETO_QUEIMADO;
			case CHAO_QUEIMADO -> BlocosDoAeroporto.CHAO_QUEIMADO;
			case ENTULHO -> BlocosRuinas.ENTULHO;
			case CONCRETO_RACHADO -> BlocosRuinas.CONCRETO_RACHADO;
			case VIGA -> BlocosRuinas.VIGA_DE_METAL;
			default -> Blocks.AIR;
		};
		if (f.material() == Material.VIGA) {
			return b.defaultBlockState().setValue(RotatedPillarBlock.AXIS, f.v() == 0 ? Direction.Axis.X : Direction.Axis.Z);
		}
		return b.defaultBlockState();
	}

	/**
	 * O chão queimado: o bloco em y, aberto para o céu (a laje por cima, o monte, o poste: fica), vira queimado se for inteiro; a laje do
	 * asfalto (a pista de meio bloco) vira a laje do asfalto rachado, a mais escura que existe (nenhum bloco novo: a altura não muda, e os
	 * carros e o mobiliário seguem apoiados nela). ⛑ 10/10/2026, a prévia: só o bloco inteiro queimando, a rua em rampa saía em listras de
	 * preto e cinza a cada 6 blocos (o meio bloco do greide); a laje da calçada e do canteiro fica.
	 */
	private static void queimar(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z) {
		BlockState acima = level.getBlockState(pos.set(x, y + 1, z));
		if (!acima.isAir() && !acima.canBeReplaced()) {
			return;
		}
		BlockState s = level.getBlockState(pos.set(x, y, z));
		if (s.is(BlocosRuinas.LAJE_DE_ASFALTO) || s.is(BlocosRuinas.LAJE_DE_ASFALTO_ARENOSO) || s.is(BlocosRuinas.LAJE_DE_ASFALTO_EMPOEIRADO)) {
			level.setBlock(pos, BlocosRuinas.LAJE_DE_ASFALTO_RACHADO.defaultBlockState().setValue(SlabBlock.TYPE, s.getValue(SlabBlock.TYPE)), 2);
			return;
		}
		if (s.isAir() || !s.getFluidState().isEmpty() || !s.isFaceSturdy(level, pos, Direction.UP)) {
			return;
		}
		if (pavimento(s)) {
			level.setBlock(pos, BlocosDoAeroporto.CONCRETO_QUEIMADO.defaultBlockState(), 2);
		} else if (!s.hasBlockEntity() && !s.is(BlocosDoAeroporto.CONCRETO_QUEIMADO)) {
			level.setBlock(pos, BlocosDoAeroporto.CHAO_QUEIMADO.defaultBlockState(), 2);
		}
	}

	private static boolean pavimento(BlockState s) {
		return s.is(BlocosRuinas.ASFALTO) || s.is(BlocosRuinas.ASFALTO_RACHADO) || s.is(BlocosRuinas.ASFALTO_ARENOSO) || s.is(BlocosRuinas.ASFALTO_EMPOEIRADO)
				|| s.is(BlocosRuinas.ASFALTO_COM_FAIXA) || s.is(BlocosRuinas.CALCADA) || s.is(BlocosRuinas.CONCRETO) || s.is(BlocosRuinas.CONCRETO_RACHADO);
	}

	// ============================================================================================ a conta (o chunk)
	/**
	 * AS OBRAS DO CHUNK de canto (x0, z0), conta pura: as colunas do núcleo, dos montes fora dos lotes e do chão queimado, pelo índice da
	 * queda (Plano.porChunk; nada no índice, nada aqui). 'desligadas': só as provas dos testes (o jogo passa Set.of()).
	 */
	public static Obras doChunk(Plano q, PlantaDaMetropole planta, Greide greide, Desgaste desgaste, Povoados povoados, int x0, int z0,
			Set<Regra> desligadas) {
		NoChunk no = q.porChunk(Math.floorDiv(x0, 16), Math.floorDiv(z0, 16));
		if (no == null) {
			return Obras.VAZIA;
		}
		List<Predio> lotes = lotesPerto(planta, x0, z0);
		List<Trecho> ruas = ruasPerto(planta, x0, z0);
		Idade idade = Idade.de(q, povoados);
		List<Coluna> colunas = new ArrayList<>();
		int cx = planta.metropole().x();
		int cz = planta.metropole().z();
		int praca = PlantaDaMetropole.PRACA + 1;
		double borda = planta.metropole().raio() - PlantaDaMetropole.BORDA_DO_CHAO;
		for (int z = z0; z < z0 + 16; z++) {
			for (int x = x0; x < x0 + 16; x++) {
				Zona zona = no.zona(x, z);
				if (zona == Zona.NUCLEO) {
					colunas.add(nucleo(q, ruas, povoados, idade, x, z, desligadas));
					continue;
				}
				Predio lote = loteEm(lotes, x, z);
				if (zona == Zona.MONTE) {
					if (lote == null || desligadas.contains(Regra.MONTE_FORA_DOS_LOTES)) {
						colunas.add(monte(q, planta, ruas, greide, desgaste, povoados, lote, x, z));
					}
					continue;
				}
				// o chão queimado (a zona FORA nunca está no fogo: o índice já o diz); longe da praça (o chão da rotatória é dela) e dentro do
				// chão aplainado (fora dele, a superfície é a do mundo)
				if (lote != null || zona == Zona.FORA || !q.noFogo(x, z)) {
					continue;
				}
				double dx = x + 0.5 - cx;
				double dz = z + 0.5 - cz;
				if (Math.abs(x - cx) <= praca && Math.abs(z - cz) <= praca || Math.sqrt(dx * dx + dz * dz) > borda) {
					continue;
				}
				// o bloco onde fica a superfície (a laje, no meio bloco): o escritor queima o inteiro e escurece a laje do asfalto
				int y = (int) Math.ceil(superficie(planta, ruas, greide, desgaste, null, x, z)) - 1;
				colunas.add(new Coluna(x, z, Tipo.QUEIMADA, y, List.of(new Faixa(y, y, Material.QUEIMAR, 0))));
			}
		}
		return colunas.isEmpty() ? Obras.VAZIA : new Obras(List.copyOf(colunas));
	}

	/**
	 * A COLUNA DO NÚCLEO em (x, z), conta pura: o topo do plano (QuedaNaMetropole.Plano.topo, a mesma função que o mod Carros lê), o material
	 * pela marca e a idade, o vão de baixo enchido e tudo de cima tirado. 'ruas': as da planta perto da coluna (ruasPerto); null se a coluna
	 * não é do núcleo.
	 */
	public static Coluna coluna(Plano q, List<Trecho> ruas, Povoados povoados, int x, int z) {
		return q.nucleo(x, z) ? nucleo(q, ruas, povoados, Idade.de(q, povoados), x, z, Set.of()) : null;
	}

	private static Coluna nucleo(Plano q, List<Trecho> ruas, Povoados povoados, Idade idade, int x, int z, Set<Regra> desligadas) {
		Marca mk = q.marca(x, z);
		int topo = q.topo(x, z);
		Material m;
		if (mk.revirada()) {
			m = mk.queimado() ? Material.CHAO_QUEIMADO : idade.coberta(q, povoados, x, z) ? Material.COBERTURA : Material.TERRA;
		} else if (mk.rua()) {
			Leito l = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
			if (l == null || l.faixa() == Leito.Faixa.FORA) {
				m = mk.queimado() ? Material.CHAO_QUEIMADO : Material.CHAO;
			} else if (mk.queimado()) {
				m = Material.CONCRETO_QUEIMADO;
			} else {
				m = l.faixa() == Leito.Faixa.PISTA ? Material.ASFALTO_RACHADO : Material.CALCADA;
			}
		} else {
			m = mk.queimado() ? Material.CHAO_QUEIMADO : Material.CHAO;
		}
		List<Faixa> faixas = new ArrayList<>(3);
		// a ordem: o vão de baixo primeiro (a areia e o cascalho do topo nunca ficam no ar), o topo, e o de cima sai
		faixas.add(new Faixa(topo - 1, topo - 1, Material.ENCHER, 0));
		faixas.add(new Faixa(topo, topo, m, 0));
		if (!desligadas.contains(Regra.LIMPAR_ACIMA)) {
			faixas.add(new Faixa(topo + 1, topo + 1, Material.LIMPAR_ACIMA, 0));
		}
		return new Coluna(x, z, Tipo.NUCLEO, topo, List.copyOf(faixas));
	}

	/** Uma coluna de monte: os pedaços em cima da superfície pela conta, a laje no meio bloco que sobra, o vão de baixo enchido. */
	private static Coluna monte(Plano q, PlantaDaMetropole planta, List<Trecho> ruas, Greide greide, Desgaste desgaste, Povoados povoados,
			Predio lote, int x, int z) {
		double h = q.monte(x, z);
		int n = (int) Math.floor(h);
		boolean laje = h - n >= 0.5;
		int base = (int) Math.floor(superficie(planta, ruas, greide, desgaste, lote, x, z));
		List<Faixa> faixas = new ArrayList<>(n + 2);
		faixas.add(new Faixa(base - 1, base - 1, Material.ENCHER, 0));
		double[] rumo = q.rumoDoDeslize();
		int eixo = Math.abs(rumo[0]) >= Math.abs(rumo[1]) ? 0 : 2;
		for (int k = 0; k < n; k++) {
			double u = povoados.dado(q.semente() ^ chave(x, z) * 0x632BE59BD9B4E019L, base + k, C_MONTE);
			Material m = u < VIGA ? Material.VIGA : u < CONCRETO ? Material.CONCRETO_RACHADO : Material.ENTULHO;
			faixas.add(new Faixa(base + k, base + k, m, m == Material.VIGA ? eixo : 0));
		}
		if (laje) {
			faixas.add(new Faixa(base + n, base + n, Material.LAJE_DE_ENTULHO, 0));
		}
		return new Coluna(x, z, Tipo.MONTE, base + n - (laje ? 0 : 1), List.copyOf(faixas));
	}

	/**
	 * A SUPERFÍCIE da coluna (onde se pisa) como a Estrada, a Construcao e o chão aplainado a deixam, pela conta: na rua, pela faixa (a
	 * mesma regra do Leito: a pista com o meio bloco da laje, a calçada com ou sem a laje de cima, o canteiro) e o greide dela; no lote, o
	 * piso do prédio mais 1; fora deles, o chão da planta mais 1. As obras da queda e o teste do limiar (o degrau na beira do núcleo) leem
	 * daqui; ninguém lê o heightmap.
	 */
	public static double superficie(PlantaDaMetropole planta, List<Trecho> ruas, Greide greide, Desgaste desgaste, Predio lote, int x, int z) {
		if (lote != null) {
			return lote.piso() + 1;
		}
		Leito l = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
		if (l == null || l.faixa() == Leito.Faixa.FORA) {
			return planta.chaoDaPlanta(x, z) + 1;
		}
		double h = greide.altura(l.rua(), l.estacao());
		int y = (int) Math.floor(h);
		return switch (l.faixa()) {
			case PISTA -> h - y >= 0.5 ? y + 1.5 : y + 1;
			case CALCADA -> Leito.topoDaCalcada(desgaste, x, z, h);
			default -> Leito.topoDoCanteiro(h);
		};
	}

	/** As ruas da planta cuja faixa (com o talude) pode chegar ao chunk de canto (x0, z0) (o Leito só precisa delas). */
	public static List<Trecho> ruasPerto(PlantaDaMetropole planta, int x0, int z0) {
		List<Trecho> perto = new ArrayList<>();
		for (Trecho t : planta.ruas()) {
			double m = t.via().borda + Estrada.TALUDE + 1;
			double ax = Double.MAX_VALUE;
			double az = Double.MAX_VALUE;
			double bx = -Double.MAX_VALUE;
			double bz = -Double.MAX_VALUE;
			for (int i = 0; i < t.xs().length; i++) {
				ax = Math.min(ax, t.xs()[i]);
				az = Math.min(az, t.zs()[i]);
				bx = Math.max(bx, t.xs()[i]);
				bz = Math.max(bz, t.zs()[i]);
			}
			if (bx + m >= x0 && ax - m <= x0 + 16 && bz + m >= z0 && az - m <= z0 + 16) {
				perto.add(t);
			}
		}
		return perto;
	}

	/** Os lotes (os prédios e o centro da rotatória) que encostam no chunk de canto (x0, z0). */
	static List<Predio> lotesPerto(PlantaDaMetropole planta, int x0, int z0) {
		List<Predio> l = new ArrayList<>();
		for (Predio p : planta.predios()) {
			if (p.encosta(x0, z0, x0 + 15, z0 + 15, 0)) {
				l.add(p);
			}
		}
		return l;
	}

	static Predio loteEm(List<Predio> lotes, int x, int z) {
		for (Predio p : lotes) {
			if (p.contem(x, z)) {
				return p;
			}
		}
		return null;
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/**
	 * A IDADE (o estudo da destruição, 9: "nada fresco"): a fração do fundo coberta pela areia do bioma (20 a 40%), em trechos de TRECHO
	 * blocos ao longo do sulco, só do lado do vento (um por cidade); no mergulho, a cratera do lado do vento, em faixas atravessadas a ele.
	 */
	record Idade(double fracao, int lado, double vx, double vz) {
		static Idade de(Plano q, Povoados povoados) {
			double fracao = IDADE[0] + (IDADE[1] - IDADE[0]) * povoados.dado(q.semente(), 0, C_IDADE);
			int lado = povoados.dado(q.semente(), 1, C_IDADE) < 0.5 ? -1 : 1;
			double ang = 2 * Math.PI * povoados.dado(q.semente(), 2, C_IDADE);
			return new Idade(fracao, lado, StrictMath.cos(ang), StrictMath.sin(ang));
		}

		boolean coberta(Plano q, Povoados povoados, int x, int z) {
			double px = x + 0.5;
			double pz = z + 0.5;
			double t;
			double l;
			if (q.jeito() == QuedaNaMetropole.Jeito.MERGULHO) {
				double[] d = q.planejado();
				l = (px - d[0]) * this.vx + (pz - d[1]) * this.vz;
				t = -(px - d[0]) * this.vz + (pz - d[1]) * this.vx + 1000;
				if (l < 0) {
					return false;
				}
			} else {
				double[] tq = q.toque();
				double[] r = q.rumoDoDeslize();
				t = (px - tq[0]) * r[0] + (pz - tq[2]) * r[1];
				l = -(px - tq[0]) * r[1] + (pz - tq[2]) * r[0];
				if (l * this.lado < -0.5) {
					return false;
				}
			}
			return povoados.dado(q.semente(), (long) Math.floor(t / TRECHO), C_TRECHO) < this.fracao;
		}
	}

	// ======================================================================================== o mobiliário (a conta)
	/**
	 * O POSTE DE LUZ como as quedas o deixam (o QuedaNaMetropole.Plano.estadoDoPoste: o estado forçado da zona do pé, o caído virado para
	 * fora do núcleo, a pegada inteira longe do núcleo e dos montes), ou null: não nasce. O Estrada.postes chama aqui; o NoPoste do mod Carros
	 * lê o mesmo plano. 'desligadas': só as provas.
	 */
	public static PostesDeLuz.Poste poste(List<Plano> quedas, PostesDeLuz.Poste p, Set<Regra> desligadas) {
		if (desligadas.contains(Regra.MOBILIARIO)) {
			return p;
		}
		PostesDeLuz.Poste q = p;
		for (Plano queda : quedas) {
			q = queda.estadoDoPoste(q);
			if (q == null) {
				return null;
			}
		}
		return q;
	}

	/**
	 * A ÁRVORE DO CANTEIRO em (x, z) como as quedas a deixam (o estudo da destruição, 5.4, com a coluna "no núcleo" do plano): 'natural' é a
	 * altura dela no Estrada.canteiro (0: sem árvore); devolve a mesma, 1 (o toco) ou 0 (saiu inteira). Nunca meia árvore: ela é de uma coluna
	 * só, e a coluna do núcleo sai inteira de qualquer jeito.
	 */
	public static int arvore(List<Plano> quedas, int x, int z, int natural, Set<Regra> desligadas) {
		if (natural <= 0 || desligadas.contains(Regra.MOBILIARIO)) {
			return natural;
		}
		for (Plano q : quedas) {
			QuedaNaMetropole.Forcado f = q.estadoDoObjeto(QuedaNaMetropole.Objeto.ARVORE, x, z);
			if (f == null) {
				continue;
			}
			return switch (f.estado()) {
				case NAO_NASCE, SUMIDO -> 0;
				case TOCO -> Math.min(1, natural);
				default -> natural;
			};
		}
		return natural;
	}
}
