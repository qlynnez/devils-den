package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Marca;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.NoChunk;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Zona;
import com.devilsden.ruinas.cidade.Volume;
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
 * concreto queimado (o pavimento) e o chão queimado (a terra) no raio do fogo e no rastro do combustível (as pontas do rastro desfiadas e
 * a beira dele queimada pela metade, pelo ruído da coluna); e A IDADE (o estudo da destruição, 9: "nada fresco"): o fundo coberto pela
 * areia do bioma (Piso.cobertura) em 20 a 40% do comprimento, em trechos de 5 a 12, do lado do vento da cidade, com as bordas pelo ruído
 * (a beira do lado ondula e passa do eixo, as pontas saem em dente). Abaixo do topo, o vão (a caverna, o buraco da pista, o meio bloco de
 * uma laje) enche com a terra do bioma; acima, TUDO sai, pelo laço próprio (a crítica, 16: o Estrada.limparAcima deixa o que a estrada pôs
 * e o "derrubar" dele tira troncos dos chunks vizinhos, o pilar de madeira de um prédio inclusive, conforme a ordem dos chunks; o teste
 * lê o fonte do escritor). A árvore do canteiro é de uma coluna só: sai inteira com ela;</li>
 * <li>o MONTE fora dos lotes (a zona MONTE: o alto que caiu para a frente, o arrasado que transborda, a saída do rasgo; o de dentro do lote
 * golpeado é do Arquiteto, a parte b): a altura é a do Plano.monte (os blocos inteiros e a laje de entulho no meio bloco que sobra, como o
 * monte do desabamento: Construcao.monteNaRua), em cima da SUPERFÍCIE da coluna pela conta (a regra da Estrada: a pista, a laje da
 * calçada e do canteiro, o chão da planta fora da rua), nunca a do mundo; o vão debaixo da base (o buraco da pista) enche com a terra, e
 * tudo da base para cima sai antes dos pedaços, pelo mesmo laço próprio do núcleo (11/10/2026, a primeira rodada no jogo: a árvore morta
 * do terreno de pé no chão que a terraplenagem não mexe, o monte do desabamento do prédio ao lado e o entulho das explosões ficavam por
 * cima do monte, 1 a 2 acima da conta);</li>
 * <li>o CHÃO QUEIMADO fora do núcleo e dos montes (a crítica, 8): as colunas a até o raio do fogo (o Plano.noFogo, com a beira pelo
 * ruído) abertas para o céu fora dos prédios de pé, na altura da conta e nunca a do heightmap (o braço do poste do vizinho muda o heightmap
 * conforme a ordem dos chunks). Quem queima decide a FAIXA, pela conta, nunca o formato do bloco (⛑ a revisão de 10/10/2026: pelo formato,
 * a rua em rampa saía em listras): a pista queima num tom só por rua (o concreto queimado onde a pista dela no fogo é toda de bloco
 * inteiro; senão, o bloco e a laje no asfalto rachado); a calçada e o canteiro não queimam (não há laje queimada), e a borda fica no
 * meio-fio; o chão fora das ruas vira o chão queimado; nos lotes, o que não está de pé (o parque, o estacionamento, o muro e a zona do
 * arrasado: Plano.noArrasado) e o quintal aberto do lote de pé (pelo Volume, o desenho do prédio), no piso. O bloco só queima aberto para
 * o céu, e as peças da estrada por cima não contam (o caído do poste do vizinho deita antes ou depois: o mesmo mundo nas duas ordens).</li>
 * </ul>
 * Os postes de luz, o mobiliário (a Sinalizacao) e as árvores do canteiro leem a queda pela conta, cada um no passo dele (o braço do poste
 * e o caído passam para o chunk vizinho: decididos aqui, saem iguais em qualquer ordem de chunks): poste, arvore e quedas, abaixo.
 * <p>
 * Nenhum bloco novo, nenhum líquido nem fogo do jogo. ⚑ Os números que não são do plano são proposta do agente: a idade, os pedaços do
 * monte, as bordas pelo ruído. Os canais da parte c são os de QuedaNaMetropole.CANAIS_DO_CHAO (1680 a 1689).
 */
public final class ObrasDaQueda {
	/**
	 * A idade (1680): a fração do sulco coberta e o lado do vento; os trechos cobertos (1681); os pedaços do monte (1682); as pontas do
	 * rastro (1683); o comprimento dos trechos da idade (1684); as bordas da idade, o dente das pontas e a beira do lado (1685); a onda da
	 * beira do lado (1686).
	 */
	static final long C_IDADE = QuedaNaMetropole.CANAIS_DO_CHAO[0];
	static final long C_TRECHO = QuedaNaMetropole.CANAIS_DO_CHAO[1];
	static final long C_MONTE = QuedaNaMetropole.CANAIS_DO_CHAO[2];
	static final long C_RASTRO = QuedaNaMetropole.CANAIS_DO_CHAO[3];
	static final long C_COMPRIMENTO = QuedaNaMetropole.CANAIS_DO_CHAO[4];
	static final long C_BORDA = QuedaNaMetropole.CANAIS_DO_CHAO[5];
	static final long C_ONDA = QuedaNaMetropole.CANAIS_DO_CHAO[6];
	/** O vão debaixo do topo (a caverna, o buraco) enche com a terra do bioma até esta profundidade. */
	static final int ENCHE = 12;
	/**
	 * A idade (o estudo da destruição, 9): o sulco coberto em 20 a 40% do comprimento, em trechos de TRECHOS blocos (5 a 12), com o dente
	 * das pontas (DENTE: ± metade, pela coluna), a beira do lado em onda (ONDA: ± 1,5 a cada PASSO_DA_ONDA, pela linha) e o dente dela
	 * (± metade de DENTE_DO_LADO, pela coluna). ⚑ proposta. TRECHO: o trecho fixo de antes da revisão (só a prova, IDADE_COM_RUIDO).
	 */
	static final double[] IDADE = {0.2, 0.4};
	static final int TRECHO = 8;
	static final double[] TRECHOS = {5, 12};
	static final double DENTE = 2.5;
	static final double ONDA = 1.5;
	static final double PASSO_DA_ONDA = 6;
	static final double DENTE_DO_LADO = 1.0;
	/** Os trechos da idade são contados a partir daqui (antes do toque) até ATE_ONDE: o sulco mais longo cabe com folga. */
	static final double DESDE = -64;
	static final double ATE_ONDE = 800;
	/**
	 * O rastro do combustível (a marca queimado do plano fora do fogo, D 6): as pontas desfiadas em PONTA blocos (a chance de queimar sobe
	 * de 1/(PONTA + 1) a 1 em direção ao meio do rastro) e a beira do sulco queimada pela metade (BEIRA_DO_RASTRO). ⚑ proposta
	 */
	static final int PONTA = 3;
	static final double BEIRA_DO_RASTRO = 0.5;
	/** O tom da pista queimada (a variante da faixa QUEIMAR): o preto (o concreto queimado) ou o rachado (o bloco e a laje). */
	public static final int PRETO = 0;
	public static final int RACHADO = 1;
	/** Só a prova (Regra.PECAS_DA_ESTRADA desligada): o queimar respeita as peças da estrada por cima, a regra de antes. */
	public static final int RESPEITA_AS_PECAS = 2;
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
		/** A laje solta de asfalto rachado na beira do núcleo, em cima do topo (QuedaNaMetropole.Plano.lajeSolta; a integração, 10/10/2026). */
		LAJE_RACHADA,
		/**
		 * O bloco de y, aberto para o céu (as peças da estrada por cima não contam), vira queimado: o pavimento, o concreto queimado; a terra,
		 * o chão queimado; a laje do asfalto, a do asfalto rachado. Na variante RACHADO (a pista em rampa), o asfalto inteiro vira o asfalto
		 * rachado (o tom da laje).
		 */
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
		/**
		 * O ALTO da coluna: o y do bloco de cima que a obra deixa (o topo; no núcleo com a laje solta da beira, a laje em cima dele). O
		 * no_mundo do /dd metropole queda contar confere o mundo por aqui (11/10/2026: ele conferia o núcleo pelo topo, e a laje solta da
		 * beira, posta pela obra, contava como o núcleo 1 acima da conta).
		 */
		public int alto() {
			int a = this.topo;
			for (Faixa f : this.faixas) {
				if (f.material() == Material.LAJE_RACHADA) {
					a = Math.max(a, f.y0());
				}
			}
			return a;
		}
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
	 * árvores do canteiro leem a queda; desligada, o de antes). Desde a revisão de 10/10/2026: LOTES_ABERTOS (o chão queimado nos lotes que
	 * não estão de pé; desligada, nenhum lote queima), QUEIMA_PELA_FAIXA (a faixa decide quem queima e o tom da pista; desligada, o formato
	 * do bloco: as listras da rua em rampa), PECAS_DA_ESTRADA (o queimado passa por baixo das peças da estrada; desligada, a peça por cima
	 * segura o bloco, e o caído do vizinho deixa o mundo pela ordem dos chunks), IDADE_COM_RUIDO (as bordas da idade pelo ruído; desligada,
	 * os trechos de 8 cortados no eixo) e BORDA_DO_RASTRO (as pontas do rastro desfiadas e a beira dele pela metade; desligada, o retângulo).
	 * Desde a segunda revisão (10/10/2026): QUINTAL_ABERTO (o quintal aberto do lote de pé queima, pelo Volume; desligada, o lote de pé fica
	 * inteiro sem fogo, e o chão de fora queima em riscos até a divisa). Desde a primeira rodada no jogo (11/10/2026): MONTE_LIMPO (a coluna
	 * do monte limpa da base para cima antes dos pedaços; desligada, o que estava em cima fica: a árvore morta, o monte do desabamento).
	 */
	public enum Regra { LIMPAR_ACIMA, MONTE_FORA_DOS_LOTES, MOBILIARIO, LOTES_ABERTOS, QUEIMA_PELA_FAIXA, PECAS_DA_ESTRADA, IDADE_COM_RUIDO,
		BORDA_DO_RASTRO, QUINTAL_ABERTO, MONTE_LIMPO }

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
			Obras obras = doChunk(q, planta, rodovias.greide(), rodovias.desgaste(), rodovias.povoados(), p -> rodovias.volume(p, planta.explosoes()),
					x0, z0, Set.of());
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
				case QUEIMAR -> queimar(level, pos, x, f.y0(), z, f.v());
				case LAJE_RACHADA -> level.setBlock(pos.set(x, f.y0(), z), BlocosRuinas.LAJE_DE_ASFALTO_RACHADO.defaultBlockState(), 2);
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
	 * O chão queimado: o bloco em y, aberto para o céu, vira queimado se for inteiro; a laje do asfalto (a pista de meio bloco) vira a laje do
	 * asfalto rachado, a mais escura que existe (nenhum bloco novo: a altura não muda, e os carros e o mobiliário seguem apoiados nela). Na
	 * variante RACHADO (a pista com laje no fogo), o asfalto inteiro vira o asfalto rachado também: o mesmo tom da laje. Quem queima e o tom
	 * vêm da conta (o doChunk, pela faixa), nunca do formato do bloco: ⛑ 10/10/2026, a revisão, o formato decidia (o inteiro queimava, a laje
	 * da calçada e do canteiro ficava), e a rua em rampa saía em listras de preto e claro a cada ~6 blocos na calçada e no canteiro (a
	 * revisão mediu 1.323 trocas em 42 de 60 quedas do mundo 11), e de preto e cinza na pista. Aberto para o céu: o ar, a planta e AS PEÇAS
	 * DA ESTRADA (o caído do poste do vizinho deita até 4 blocos, passa a divisa e só deita em chão firme: o queimado é firme como o asfalto,
	 * e o mundo sai o mesmo em qualquer ordem dos chunks; ⛑ antes, a peça segurava o bloco, e a revisão mediu 11 peças de caído sobre o
	 * queimado de outro chunk, em 5 de 120 quedas).
	 */
	private static void queimar(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, int v) {
		BlockState acima = level.getBlockState(pos.set(x, y + 1, z));
		if (!acima.isAir() && !acima.canBeReplaced() && ((v & RESPEITA_AS_PECAS) != 0 || !Estrada.daEstrada(acima))) {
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
		if ((v & RACHADO) != 0 && asfalto(s)) {
			if (!s.is(BlocosRuinas.ASFALTO_RACHADO)) {
				level.setBlock(pos, BlocosRuinas.ASFALTO_RACHADO.defaultBlockState(), 2);
			}
		} else if (asfalto(s) || s.is(BlocosRuinas.CALCADA) || com.devilsden.ruinas.BlocosDaRua2R.calcadaDoLote(s) || s.is(BlocosRuinas.CONCRETO) || s.is(BlocosRuinas.CONCRETO_RACHADO)) {
			level.setBlock(pos, BlocosDoAeroporto.CONCRETO_QUEIMADO.defaultBlockState(), 2);
		} else if (!s.hasBlockEntity() && !s.is(BlocosDoAeroporto.CONCRETO_QUEIMADO)) {
			level.setBlock(pos, BlocosDoAeroporto.CHAO_QUEIMADO.defaultBlockState(), 2);
		}
	}

	/** Os asfaltos inteiros da pista (e a faixa pintada dela). */
	private static boolean asfalto(BlockState s) {
		return s.is(BlocosRuinas.ASFALTO) || s.is(BlocosRuinas.ASFALTO_RACHADO) || s.is(BlocosRuinas.ASFALTO_ARENOSO) || s.is(BlocosRuinas.ASFALTO_EMPOEIRADO)
				|| s.is(BlocosRuinas.ASFALTO_COM_FAIXA);
	}

	// ============================================================================================ a conta (o chunk)
	/**
	 * AS OBRAS DO CHUNK de canto (x0, z0), conta pura: as colunas do núcleo, dos montes fora dos lotes e do chão queimado, pelo índice da
	 * queda (Plano.porChunk; nada no índice, nada aqui). 'volume': o prédio desenhado de cada lote (o jogo passa o Rodovias.volume, puro e
	 * guardado, o mesmo que a Construcao escreve: o quintal aberto do lote de pé queima). 'desligadas': só as provas dos testes (o jogo passa
	 * Set.of()).
	 */
	public static Obras doChunk(Plano q, PlantaDaMetropole planta, Greide greide, Desgaste desgaste, Povoados povoados,
			Function<Predio, Volume> volume, int x0, int z0, Set<Regra> desligadas) {
		NoChunk no = q.porChunk(Math.floorDiv(x0, 16), Math.floorDiv(z0, 16));
		if (no == null) {
			return Obras.VAZIA;
		}
		List<Predio> lotes = lotesPerto(planta, x0, z0);
		List<Trecho> ruas = ruasPerto(planta, x0, z0);
		Idade idade = Idade.de(q, povoados, !desligadas.contains(Regra.IDADE_COM_RUIDO));
		Map<Trecho, Integer> tons = new IdentityHashMap<>();
		Map<Long, Boolean> eixo = new HashMap<>();
		List<Coluna> colunas = new ArrayList<>();
		int cx = planta.metropole().x();
		int cz = planta.metropole().z();
		int praca = PlantaDaMetropole.PRACA + 1;
		double borda = planta.metropole().raio() - PlantaDaMetropole.BORDA_DO_CHAO;
		for (int z = z0; z < z0 + 16; z++) {
			for (int x = x0; x < x0 + 16; x++) {
				Zona zona = no.zona(x, z);
				if (zona == Zona.NUCLEO) {
					colunas.add(nucleo(q, ruas, povoados, idade, eixo, x, z, desligadas));
					continue;
				}
				Predio lote = loteEm(lotes, x, z);
				if (zona == Zona.MONTE) {
					if (lote == null || desligadas.contains(Regra.MONTE_FORA_DOS_LOTES)) {
						colunas.add(monte(q, planta, ruas, greide, desgaste, povoados, lote, x, z, desligadas));
					}
					continue;
				}
				// o chão queimado (a zona FORA nunca está no fogo: o índice já o diz); longe da praça (o chão da rotatória é dela) e dentro do
				// chão aplainado (fora dele, a superfície é a do mundo)
				if (zona == Zona.FORA || !q.noFogo(x, z)) {
					continue;
				}
				double dx = x + 0.5 - cx;
				double dz = z + 0.5 - cz;
				if (Math.abs(x - cx) <= praca && Math.abs(z - cz) <= praca || Math.sqrt(dx * dx + dz * dz) > borda) {
					continue;
				}
				Coluna queimada = queimada(q, planta, ruas, greide, desgaste, volume, lote, tons, x, z, desligadas);
				if (queimada != null) {
					colunas.add(queimada);
				}
			}
		}
		return colunas.isEmpty() ? Obras.VAZIA : new Obras(List.copyOf(colunas));
	}

	/**
	 * A COLUNA QUEIMADA fora do núcleo e dos montes (a coluna no fogo, longe da praça e dentro do chão aplainado), ou null: não queima. Pela
	 * conta, nunca pelo mundo (a crítica, 8; a revisão de 10/10/2026):
	 * <ul>
	 * <li>no LOTE, no piso, o que não está de pé: o lote aberto (o parque, o estacionamento, o muro), a zona do arrasado (Plano.noArrasado:
	 * o corte leva tudo do piso para cima) e, no lote de pé, o QUINTAL ABERTO (quintalAberto: pelo Volume, o desenho que a Construcao
	 * escreve; ⛑ a segunda revisão de 10/10/2026: sem ele, o chão de fora dos lotes queimava até a divisa e o quintal não, e o fogo saía em
	 * riscos pretos de 1 a 2 blocos contornando os lotes). O prédio de pé fica (o telhado e o vidro queimados são da parte b);</li>
	 * <li>na RUA, pela faixa: a calçada e o canteiro não queimam (não há laje queimada, e a laje e o bloco inteiro se alternam na rampa:
	 * a borda fica no meio-fio); a pista no tom da rua (tomDaPista);</li>
	 * <li>fora deles (o talude, o chão da planta), o bloco da superfície.</li>
	 * </ul>
	 */
	static Coluna queimada(Plano q, PlantaDaMetropole planta, List<Trecho> ruas, Greide greide, Desgaste desgaste, Function<Predio, Volume> volume,
			Predio lote, Map<Trecho, Integer> tons, int x, int z, Set<Regra> desligadas) {
		int pecas = desligadas.contains(Regra.PECAS_DA_ESTRADA) ? RESPEITA_AS_PECAS : 0;
		if (lote != null) {
			if (desligadas.contains(Regra.LOTES_ABERTOS)) {
				return null;
			}
			if (!(aberto(lote) || q.noArrasado(x, z))
					&& (desligadas.contains(Regra.QUINTAL_ABERTO) || !quintalAberto(volume.apply(lote), x - lote.x0(), z - lote.z0()))) {
				return null;
			}
			int y = lote.piso();
			return new Coluna(x, z, Tipo.QUEIMADA, y, List.of(new Faixa(y, y, Material.QUEIMAR, PRETO | pecas)));
		}
		int tom = PRETO;
		if (!desligadas.contains(Regra.QUEIMA_PELA_FAIXA)) {
			Leito l = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
			if (l != null && (l.faixa() == Leito.Faixa.CALCADA || l.faixa() == Leito.Faixa.CANTEIRO)) {
				return null;
			}
			if (l != null && l.faixa() == Leito.Faixa.PISTA) {
				tom = tons.computeIfAbsent(l.rua(), t -> tomDaPista(q, t, greide));
			}
		}
		// o bloco onde fica a superfície (a laje, no meio bloco)
		int y = (int) Math.ceil(superficie(planta, ruas, greide, desgaste, null, x, z)) - 1;
		return new Coluna(x, z, Tipo.QUEIMADA, y, List.of(new Faixa(y, y, Material.QUEIMAR, tom | pecas)));
	}

	/** O lote aberto, sem prédio de pé: o parque, o estacionamento, o muro (o que sobrou da casa derrubada). */
	static boolean aberto(Predio lote) {
		return lote.tipo() == Predio.Tipo.PARQUE || lote.tipo() == Predio.Tipo.ESTACIONAMENTO || lote.tipo() == Predio.Tipo.MURO;
	}

	/**
	 * O QUINTAL ABERTO do lote de pé na coluna (lx, lz) do desenho: no piso (o y 0 do Volume), o chão do quintal, a calçada ou o pavimento do
	 * pátio (o asfalto, a vaga e o concreto: o queimar os leva ao concreto queimado, como o do estacionamento), e nada por cima (só NADA e
	 * AR: o céu aberto). O piso do prédio, a base, a quadra (o queimar a levaria ao chão queimado) e o que tem algo em cima (a parede, o
	 * telhado, a bomba, o pneu, o entulho) ficam. O mundo ainda confere o bloco de cima no queimar (o entulho espalhado das explosões não
	 * está no desenho).
	 */
	static boolean quintalAberto(Volume v, int lx, int lz) {
		Peca chao = v.em(lx, 0, lz);
		if (chao != Peca.CHAO && chao != Peca.CALCADA && chao != Peca.ASFALTO && chao != Peca.VAGA && chao != Peca.CONCRETO) {
			return false;
		}
		for (int y = 1; y < v.altura; y++) {
			if (v.em(lx, y, lz).solida()) {
				return false;
			}
		}
		return true;
	}

	/**
	 * O TOM DA PISTA da rua no fogo, um só para a rua inteira (a revisão de 10/10/2026: nunca pelo formato do bloco): PRETO (o concreto
	 * queimado) se a pista dela a até o alcance do fogo é toda de bloco inteiro (o greide da rua vai em reta de uma ponta à outra: basta
	 * a altura nas duas pontas do pedaço de perto); senão RACHADO (o bloco inteiro e a laje no asfalto rachado: o mesmo tom). A emenda entre
	 * as ruas fica no cruzamento, onde o Leito troca de rua.
	 */
	static int tomDaPista(Plano q, Trecho rua, Greide greide) {
		// o pedaço da rua cujas colunas da pista podem estar no fogo: as estações a até o alcance mais a meia pista (a coluna da pista fica a
		// até a meia pista da linha dela) e a folga de meio bloco, a corda do círculo em cada segmento do trecho; desde a catástrofe
		// (11/10/2026), o de cada chama (o fogo do tonel e as espalhadas: o Plano.alcancesDoFogo), juntos
		double s0 = Double.MAX_VALUE;
		double s1 = -Double.MAX_VALUE;
		double[] xs = rua.xs();
		double[] zs = rua.zs();
		double[] ss = rua.s();
		for (double[] f : q.alcancesDoFogo()) {
			double r = f[2] + rua.via().meiaPista + 0.75;
			for (int i = 0; i + 1 < xs.length; i++) {
				double ex = xs[i + 1] - xs[i];
				double ez = zs[i + 1] - zs[i];
				double len2 = ex * ex + ez * ez;
				double fx = xs[i] - f[0];
				double fz = zs[i] - f[1];
				// |(xs, zs) + u e − c|² = r²: a u² + 2 b u + cc = 0
				double b = fx * ex + fz * ez;
				double cc = fx * fx + fz * fz - r * r;
				double disc = b * b - len2 * cc;
				if (len2 <= 0 || disc < 0) {
					continue;
				}
				double raiz = Math.sqrt(disc);
				double u0 = Math.max(0, (-b - raiz) / len2);
				double u1 = Math.min(1, (-b + raiz) / len2);
				if (u0 > u1) {
					continue;
				}
				s0 = Math.min(s0, ss[i] + u0 * (ss[i + 1] - ss[i]));
				s1 = Math.max(s1, ss[i] + u1 * (ss[i + 1] - ss[i]));
			}
		}
		if (s0 > s1) {
			return RACHADO;
		}
		// o greide da rua vai em reta de uma ponta à outra: o mais baixo e o mais alto do pedaço ficam nas pontas dele
		double ha = greide.altura(rua, s0);
		double hb = greide.altura(rua, s1);
		double baixo = Math.min(ha, hb);
		double alto = Math.max(ha, hb);
		return Math.floor(baixo) == Math.floor(alto) && alto - Math.floor(alto) < 0.5 ? PRETO : RACHADO;
	}

	/**
	 * A COLUNA DO NÚCLEO em (x, z), conta pura: o topo do plano (QuedaNaMetropole.Plano.topo, a mesma função que o mod Carros lê), o material
	 * pela marca e a idade, o vão de baixo enchido e tudo de cima tirado. 'ruas': as da planta perto da coluna (ruasPerto); null se a coluna
	 * não é do núcleo.
	 */
	public static Coluna coluna(Plano q, List<Trecho> ruas, Povoados povoados, int x, int z) {
		return q.nucleo(x, z) ? nucleo(q, ruas, povoados, Idade.de(q, povoados, true), new HashMap<>(), x, z, Set.of()) : null;
	}

	private static Coluna nucleo(Plano q, List<Trecho> ruas, Povoados povoados, Idade idade, Map<Long, Boolean> eixo, int x, int z,
			Set<Regra> desligadas) {
		Marca mk = q.marca(x, z);
		int topo = q.topo(x, z);
		boolean queimado = mk.queimado() && (desligadas.contains(Regra.BORDA_DO_RASTRO) || queimaNoRastro(q, povoados, mk, eixo, x, z));
		Material m;
		if (mk.revirada()) {
			m = queimado ? Material.CHAO_QUEIMADO : idade.coberta(q, povoados, x, z) ? Material.COBERTURA : Material.TERRA;
		} else if (mk.rua()) {
			Leito l = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
			if (l == null || l.faixa() == Leito.Faixa.FORA) {
				m = queimado ? Material.CHAO_QUEIMADO : Material.CHAO;
			} else if (queimado) {
				m = Material.CONCRETO_QUEIMADO;
			} else if (mk.leque() && q.entulhoNaRua(x, z)) {
				// o chão da faixa larga (a catástrofe, 11/10/2026): o entulho derramado na rua, em riscos no rumo
				m = Material.ENTULHO;
			} else {
				m = l.faixa() == Leito.Faixa.PISTA ? Material.ASFALTO_RACHADO : Material.CALCADA;
			}
		} else if (mk.leque()) {
			// o lote arrasado debaixo da faixa larga (a catástrofe): o entulho do prédio, com os riscos de concreto rachado no rumo; queimado, o
			// concreto queimado
			m = queimado ? Material.CONCRETO_QUEIMADO : q.concretoNoLote(x, z) ? Material.CONCRETO_RACHADO : Material.ENTULHO;
		} else {
			m = queimado ? Material.CHAO_QUEIMADO : Material.CHAO;
		}
		List<Faixa> faixas = new ArrayList<>(3);
		// a ordem: o vão de baixo primeiro (a areia e o cascalho do topo nunca ficam no ar), o topo, e o de cima sai
		faixas.add(new Faixa(topo - 1, topo - 1, Material.ENCHER, 0));
		faixas.add(new Faixa(topo, topo, m, 0));
		if (!desligadas.contains(Regra.LIMPAR_ACIMA)) {
			faixas.add(new Faixa(topo + 1, topo + 1, Material.LIMPAR_ACIMA, 0));
		}
		if (q.lajeSolta(x, z)) {
			// a laje solta de asfalto rachado na beira (o plano, 4.5; a integração): depois do limpar, em cima do topo
			faixas.add(new Faixa(topo + 1, topo + 1, Material.LAJE_RACHADA, 0));
		}
		return new Coluna(x, z, Tipo.NUCLEO, topo, List.copyOf(faixas));
	}

	/**
	 * A coluna do núcleo com a marca queimada queima? No fogo (o Plano.noFogo), sempre; fora dele, a marca é o RASTRO do combustível (D 6:
	 * as manchas ao longo do sulco), que sai com as pontas desfiadas e a beira pela metade, pelo ruído da coluna (⛑ a revisão de 10/10/2026:
	 * o rastro saía em retângulos da largura inteira do sulco, com as pontas retas). A ponta é a distância, ao longo do sulco (o rumo do
	 * deslize), até a primeira coluna do eixo sem a marca queimada: de 1 a PONTA, a chance de queimar sobe de 1/(PONTA + 1); mais longe, o
	 * meio do rastro, queima (a beira, pela metade).
	 */
	static boolean queimaNoRastro(Plano q, Povoados povoados, Marca mk, Map<Long, Boolean> eixo, int x, int z) {
		if (q.noFogo(x, z) || q.jeito() == QuedaNaMetropole.Jeito.MERGULHO) {
			return true;
		}
		double[] tq = q.toque();
		double[] r = q.rumoDoDeslize();
		double t = (x + 0.5 - tq[0]) * r[0] + (z + 0.5 - tq[2]) * r[1];
		int ponta = PONTA + 1;
		for (int j = 1; j <= PONTA && ponta > PONTA; j++) {
			for (int sinal = -1; sinal <= 1; sinal += 2) {
				double s = t + sinal * j;
				int ex = (int) Math.floor(tq[0] + s * r[0]);
				int ez = (int) Math.floor(tq[2] + s * r[1]);
				if (!eixo.computeIfAbsent(chave(ex, ez), k -> {
					Marca e = q.marca(ex, ez);
					return e != null && e.queimado();
				})) {
					ponta = j;
					break;
				}
			}
		}
		double chance = (double) ponta / (PONTA + 1) * (mk.beira() ? BEIRA_DO_RASTRO : 1);
		return povoados.dado(q.semente() ^ chave(x, z) * 0x632BE59BD9B4E019L, 0, C_RASTRO) < chance;
	}

	/**
	 * Uma coluna de monte: os pedaços em cima da superfície pela conta, a laje no meio bloco que sobra, o vão de baixo enchido e, antes dos
	 * pedaços, tudo da base para cima tirado (Regra.MONTE_LIMPO: a coluna acaba no topo da conta, como a do núcleo).
	 */
	private static Coluna monte(Plano q, PlantaDaMetropole planta, List<Trecho> ruas, Greide greide, Desgaste desgaste, Povoados povoados,
			Predio lote, int x, int z, Set<Regra> desligadas) {
		double h = q.monte(x, z);
		int n = (int) Math.floor(h);
		boolean laje = h - n >= 0.5;
		int base = (int) Math.floor(superficie(planta, ruas, greide, desgaste, lote, x, z));
		List<Faixa> faixas = new ArrayList<>(n + 3);
		faixas.add(new Faixa(base - 1, base - 1, Material.ENCHER, 0));
		if (!desligadas.contains(Regra.MONTE_LIMPO)) {
			// o que estava em cima da superfície sai (a árvore morta do terreno, o monte do desabamento, o entulho das explosões, a laje da
			// calçada): o laço próprio, como no núcleo (a crítica, 16: nada do limparAcima nem do derrubar)
			faixas.add(new Faixa(base, base, Material.LIMPAR_ACIMA, 0));
		}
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
	 * A IDADE (o estudo da destruição, 9: "nada fresco"): a fração do fundo coberta pela areia do bioma (20 a 40%), em trechos ao longo do
	 * sulco, do lado do vento (um por cidade); no mergulho, a cratera do lado do vento, em faixas atravessadas a ele. Com o ruído (a revisão
	 * de 10/10/2026: os trechos de 8 cortados reto no eixo liam como estêncil, contra a regra do dono "nada com cara de padrão"): os trechos
	 * de 5 a 12 (os 'cortes', contados de DESDE a ATE_ONDE ao longo do sulco), a ponta de cada um em dente (a coluna anda até DENTE / 2 ao
	 * longo do sulco) e a beira do lado em onda (a linha que passa do eixo para os dois lados, até ONDA, mais o dente de cada coluna). Sem o
	 * ruído (só a prova, IDADE_COM_RUIDO), os trechos de TRECHO e o corte no eixo de antes.
	 */
	record Idade(double fracao, int lado, double vx, double vz, double[] cortes, boolean ruido) {
		static Idade de(Plano q, Povoados povoados, boolean ruido) {
			double fracao = IDADE[0] + (IDADE[1] - IDADE[0]) * povoados.dado(q.semente(), 0, C_IDADE);
			int lado = povoados.dado(q.semente(), 1, C_IDADE) < 0.5 ? -1 : 1;
			double ang = 2 * Math.PI * povoados.dado(q.semente(), 2, C_IDADE);
			double[] cortes = null;
			if (ruido) {
				List<Double> l = new ArrayList<>();
				double t = DESDE;
				for (int k = 0; t <= ATE_ONDE; k++) {
					l.add(t);
					t += TRECHOS[0] + (TRECHOS[1] - TRECHOS[0]) * povoados.dado(q.semente(), k, C_COMPRIMENTO);
				}
				cortes = new double[l.size()];
				for (int i = 0; i < cortes.length; i++) {
					cortes[i] = l.get(i);
				}
			}
			return new Idade(fracao, lado, StrictMath.cos(ang), StrictMath.sin(ang), cortes, ruido);
		}

		boolean coberta(Plano q, Povoados povoados, int x, int z) {
			double px = x + 0.5;
			double pz = z + 0.5;
			// t: ao longo do sulco (no mergulho, atravessado ao vento, a partir de D mais 64: os cortes começam em DESDE); l: para o lado do
			// vento (no mergulho, ao longo dele, a partir de D)
			double t;
			double l;
			if (q.jeito() == QuedaNaMetropole.Jeito.MERGULHO) {
				double[] d = q.planejado();
				l = (px - d[0]) * this.vx + (pz - d[1]) * this.vz;
				t = -(px - d[0]) * this.vz + (pz - d[1]) * this.vx + (this.ruido ? 64 : 1000);
			} else {
				double[] tq = q.toque();
				double[] r = q.rumoDoDeslize();
				t = (px - tq[0]) * r[0] + (pz - tq[2]) * r[1];
				l = (-(px - tq[0]) * r[1] + (pz - tq[2]) * r[0]) * this.lado;
			}
			double limite = q.jeito() == QuedaNaMetropole.Jeito.MERGULHO ? 0 : -0.5;
			if (!this.ruido) {
				return l >= limite && povoados.dado(q.semente(), (long) Math.floor(t / TRECHO), C_TRECHO) < this.fracao;
			}
			long coluna = q.semente() ^ chave(x, z) * 0x632BE59BD9B4E019L;
			// a beira do lado: a onda pela linha (os nós a cada PASSO_DA_ONDA, ligados pelo smoothstep) e o dente de cada coluna
			double u = t / PASSO_DA_ONDA;
			long k = (long) Math.floor(u);
			double f = u - k;
			f = f * f * (3 - 2 * f);
			double a = 2 * povoados.dado(q.semente(), k, C_ONDA) - 1;
			double b = 2 * povoados.dado(q.semente(), k + 1, C_ONDA) - 1;
			limite += ONDA * (a + (b - a) * f) + DENTE_DO_LADO * (povoados.dado(coluna, 1, C_BORDA) - 0.5);
			if (l < limite) {
				return false;
			}
			// a ponta em dente: a coluna anda ao longo do sulco antes de achar o trecho dela
			double td = t + DENTE * (povoados.dado(coluna, 0, C_BORDA) - 0.5);
			int i = Arrays.binarySearch(this.cortes, td);
			long trecho = i >= 0 ? i : -i - 2;
			return povoados.dado(q.semente(), trecho, C_TRECHO) < this.fracao;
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
