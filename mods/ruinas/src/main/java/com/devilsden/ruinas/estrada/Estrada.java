package com.devilsden.ruinas.estrada;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Luminaria;
import com.devilsden.ruinas.bloco.PecaDoPoste;
import com.devilsden.ruinas.bloco.Placa;
import com.devilsden.ruinas.bloco.PosteCaido;
import com.devilsden.ruinas.bloco.PosteTorto;
import com.devilsden.ruinas.cidade.Construcao;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.Terraplenagem;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;
import com.devilsden.terra.BlocosTerra;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A RODOVIA, construída chunk a chunk (pedido do dono, 04/10/2026). Roda uma vez em cada chunk, no
 * último passo da geração (depois das árvores, das crateras e dos lagos), e só mexe nas colunas do
 * próprio chunk; o poste pode passar 2 blocos para o vizinho.
 *
 * Em cada coluna, olhando a rodovia mais perto (Rodovias) e a altura do asfalto ali (Greide):
 * - PISTA (7 blocos de largura): asfalto do bioma (Piso), com faixa no meio, buracos, borda
 *   esfarelada e trechos cobertos (Desgaste); meio bloco de altura vira laje;
 * - ACOSTAMENTO (1 bloco de cada lado): o chão do bioma. Não há calçada;
 * - por baixo: se o chão está até VAO_DA_PONTE blocos abaixo, ATERRO até o asfalto; mais fundo,
 *   PONTE de concreto, com pilares e mureta quebrada;
 * - por cima: o que estiver acima do asfalto sai (o CORTE no morro, as árvores, os arbustos);
 * - dos lados, até TALUDE blocos: rampas de 45°, descendo do aterro ou subindo para o morro.
 * Nos trechos destruídos, a pista some e sobra entulho; na ponte, sobra o vão e os pilares.
 * Os postes ficam no acostamento, a cada ESPACO_POSTE blocos, alternando o lado (a regra é a do PostesDeLuz).
 * Nada fica "voando": todo bloco solto (entulho, poste caído) é posto em cima de chão firme.
 *
 * A RUA de vila (M3b) usa o mesmo caminho, mais estreita: 5 blocos de asfalto, sem faixa, e no lugar
 * do acostamento a CALÇADA de 2 blocos, meio bloco acima da rua (o meio-fio); postes a cada 20.
 * A AVENIDA da metrópole (M3c3) é mais larga: o canteiro central de 3 blocos (calçada levantada, com
 * uma árvore morta a cada 12), 4 de asfalto de cada lado e 2 de calçada; postes a cada 24. As
 * larguras de cada via estão em Povoados.Via.
 * Antes das estradas, na metrópole, o chão aplainado (Terraplenagem, M3c3); a rodovia que chega nela
 * termina na primeira rua (Rodovias.faixaConstruida). Depois dele, o chão do aeroporto (ChaoDoAeroporto, M4A1d) e o do
 * terminal de carga (ChaoDoTerminal, 07/10/2026: o núcleo em H − 1 e o talude). No centro da metrópole, a rotatória
 * (ObrasDaRotatoria, 07/10/2026) fica com as colunas dela, no lugar da avenida. Depois das estradas, o mesmo chunk recebe os
 * trilhos (Trilhos, M4A1a: a via, as obras e a passagem de nível; antes dos postes, que pulam o trilho), os
 * prédios das vilas e das ruínas (Construcao), o chão da queda de avião dentro da metrópole (ObrasDaQueda, M4A2h-c), o mobiliário
 * das ruas (Sinalizacao, Mobiliario: os semáforos, as faixas de pedestre, as placas e os pontos de ônibus) e o metrô (ObrasDoMetro,
 * M4A1c).
 */
public class Estrada extends Feature<NoneFeatureConfiguration> {
	/** Meia largura da pista da rodovia: 7 blocos de asfalto (as larguras de cada via estão em Povoados.Via). */
	static final double MEIA_PISTA = Via.RODOVIA.meiaPista;
	/** Até aqui é acostamento: 1 bloco de cada lado (na rodovia; a avenida vai mais longe). */
	static final double BORDA = Via.RODOVIA.borda;
	/** O canteiro central da avenida: as colunas a menos disto do meio. */
	public static final double CANTEIRO = 1.5;
	/** A rampa de cada lado (do aterro e do corte) vai até esta distância da borda. */
	public static final int TALUDE = 8;
	/** Mais que isto de vão entre o chão e o asfalto vira ponte; até isto, aterro. */
	public static final int VAO_DA_PONTE = 4;
	/** Pilares da ponte: um par a cada ESPACO_PILAR blocos, a LADO_DO_PILAR do meio da pista. */
	static final double ESPACO_PILAR = 16;
	static final double LADO_DO_PILAR = 2.5;
	static final double RAIO_DO_PILAR = 0.85;
	/** Um poste a cada ESPACO_POSTE blocos, alternando o lado; inteiros, ALTURA_POSTE blocos. */
	static final double ESPACO_POSTE = 36;
	static final double ESPACO_POSTE_RUA = 20;
	static final double ESPACO_POSTE_AVENIDA = 24;
	/** Na avenida, uma árvore morta no canteiro a cada ESPACO_ARVORE blocos. */
	static final double ESPACO_ARVORE = 12;
	static final int ALTURA_POSTE = 6;

	/**
	 * Quem constrói no chunk depois das estradas e dos prédios (o mod dos carros, M4). Um gancho em vez de
	 * outra feature: assim a ordem é sempre a mesma em todos os biomas (estrada, prédio, o resto).
	 */
	@FunctionalInterface
	public interface DepoisDasRuinas {
		/** Constrói o que é seu nas colunas do chunk de canto (x0, z0); diz se pôs algo. */
		boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias);
	}

	/** Os ganchos de DepoisDasRuinas, na ordem em que os mods se inscreveram. */
	public static final List<DepoisDasRuinas> DEPOIS = new CopyOnWriteArrayList<>();

	/** O que a estrada sabe de uma coluna: o trecho mais perto, a estação, o lado e a altura do asfalto. */
	record Coluna(Trecho trecho, double estacao, double lado, double altura) {
	}

	public Estrada(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		ChunkPos chunk = new ChunkPos(ctx.origin());
		int x0 = chunk.getMinBlockX();
		int z0 = chunk.getMinBlockZ();
		Rodovias rodovias = Rodovias.de(level.getLevel());
		// as colunas das rodovias e das ruas (conta pura, antes de qualquer bloco: o chão do terminal desvia delas)
		List<Trecho> trechos = rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15);
		Coluna[] colunas = trechos.isEmpty() ? null : colunas(rodovias, trechos, x0, z0);
		// na metrópole, antes de tudo, o chão aplainado (M3c3); no aeroporto (M4A1d), o chão em H, o pavimento e as crateras; no
		// terminal de carga (M4A1b, 07/10/2026), o núcleo em H − 1 e o talude de volta ao chão cru
		boolean fez = Terraplenagem.aplainar(level, x0, z0, rodovias);
		fez = ChaoDoAeroporto.aplainar(level, x0, z0, rodovias) || fez;
		fez = ChaoDaQueda.aplainar(level, x0, z0, rodovias) || fez; // as quedas de avião fora dos aeroportos (M4A2f, 09/10/2026)
		fez = ChaoDoTerminal.aplainar(level, x0, z0, rodovias, colunas) || fez;
		// a rotatória do centro da metrópole (07/10/2026, ObrasDaRotatoria): as colunas dela saem da lista das ruas (e dos postes
		// da avenida) e são feitas aqui, no lugar da avenida
		fez = ObrasDaRotatoria.construir(level, x0, z0, rodovias, colunas) || fez;
		// as pistas de terra (M4A2g): o chão, o leito, a trilha e a mobília; antes das ruas (a trilha termina na beira da rodovia)
		fez = ChaoDaPista.construir(level, x0, z0, rodovias) || fez;
		// os distritos industriais (M4A5, 16/10/2026): o chão, a cerca e as obras; o acesso termina na beira da rodovia, como a trilha
		fez = com.devilsden.ruinas.industria.ObrasDaIndustria.construir(level, x0, z0, com.devilsden.ruinas.industria.IndustriasDoMundo.de(level.getLevel())) || fez;
		// as bases militares (16/10/2026): o chão e a obra do núcleo; o acesso termina na beira da rodovia, como o dos distritos
		com.devilsden.ruinas.militar.BasesDoMundo bases = com.devilsden.ruinas.militar.BasesDoMundo.de(rodovias);
		fez = com.devilsden.ruinas.militar.ObrasDaBase.construir(level, x0, z0, bases) || fez;
		// os presídios fora das cidades (16/10/2026): o chão do sítio e o acesso; o prédio do lote é da Construcao, pelo plantasPerto
		com.devilsden.ruinas.presidio.PresidiosDoMundo presidios = rodovias.presidios();
		fez = com.devilsden.ruinas.presidio.ObrasDoPresidio.construir(level, x0, z0, presidios) || fez;
		// a atualização de variação (o commit de reserva, 16/10/2026): o aterro sanitário (a frente 1L) e depois as subestações e as torres das
		// linhas de alta tensão (a 1E), o nível 5 antes do 6; o chão e as obras de cada sítio, como os dos presídios
		fez = com.devilsden.ruinas.residuos.ObrasDoAterroSanitario.construir(level, x0, z0, rodovias) || fez;
		fez = com.devilsden.ruinas.energia.ObrasDaEnergia.construir(level, x0, z0, rodovias) || fez;
		// a mineradora (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026; a 1M): o nível 7, depois da energia (lê todos os sítios de antes, e nenhum de
		// antes a lê); o chão, a cava e as obras do sítio, como os do aterro sanitário
		fez = com.devilsden.ruinas.mineradora.ObrasDaMineradora.construir(level, x0, z0, rodovias) || fez;
		// a queda do helicóptero no ermo (a decoração parte 3, a frente 2B, 30/10/2026): o nível 8, depois da mineradora (lê todos os sítios de
		// antes, e nenhum de antes a lê); o assento, o sulco, o chão queimado, o espinho, o rádio e a rede; o helicóptero é do Carros (NaBase)
		fez = com.devilsden.ruinas.militar.QuedasDeHelicoptero.construir(level, x0, z0, rodovias) || fez;
		// a queda de avião dentro da metrópole (M4A2h-c): as árvores do canteiro e os postes leem o plano dela (conta pura)
		List<QuedaNaMetropole.Plano> quedas = ObrasDaQueda.quedas(rodovias, x0, z0);
		// o chão do mundo de cada coluna, lido antes de construí-la (a defensa, a mureta e o poste de luz perguntam pelo mesmo: a revisão da
		// junção 30 da frente B3, 22/11/2026)
		int[] chaos = new int[256];
		if (colunas != null) {
			// a calçada de cada lote (a 2R, 30/10/2026): o material de cada lote das cidades em volta (vazia na regra de antes)
			List<CalcadaDosLotes> calcadas = CalcadaDosLotes.perto(rodovias, x0, z0);
			BlockPos.MutableBlockPos aqui = new BlockPos.MutableBlockPos();
			for (int i = 0; i < 256; i++) {
				if (colunas[i] != null) {
					chaos[i] = chao(level, aqui, x0 + (i & 15), z0 + (i >> 4));
					construir(level, rodovias, rodovias.desgaste(), x0 + (i & 15), z0 + (i >> 4), colunas[i], quedas, calcadas, chaos[i]);
					fez = true;
				}
			}
		}
		// os trilhos (M4A1a, plano §3.5): depois das rodovias (a passagem de nível lê a pista e põe a cancela), antes dos postes
		// (que pulam o trilho e as reservas da cancela), dos prédios, do mobiliário e dos carros
		boolean trilhos = Trilhos.construir(level, x0, z0, rodovias, colunas);
		if (colunas != null && fez) {
			postes(level, rodovias, x0, z0, trechos, colunas, quedas, chaos);
		}
		fez |= trilhos;
		// a cerca de arame farpado e a porteira da rodovia (a decoração parte 3, a frente 3O, 31/10/2026): fora da faixa da pista (a 13,5 a 17,5
		// do eixo), depois dos postes e antes dos prédios (ela foge deles pela conta)
		fez = CercaDaRodovia.construir(level, x0, z0, rodovias) || fez;
		// a cerca e a mobília do aeroporto (M4A1d): depois das ruas (o limparAcima delas não as apaga), antes dos prédios
		fez = ChaoDoAeroporto.mobiliar(level, x0, z0, rodovias) || fez;
		// depois das estradas, os prédios das vilas e das ruínas, o mobiliário das ruas e o que os outros mods pediram (os carros)
		fez = Construcao.construir(level, x0, z0, rodovias) || fez;
		// o chão da queda de avião dentro da metrópole (M4A2h-c, ObrasDaQueda): depois dos prédios (antes, a fundação encheria a vala e a rua
		// viraria ponte em cima dela), antes do mobiliário (que já sai sem o que a queda pegou)
		fez = ObrasDaQueda.construir(level, x0, z0, rodovias) || fez;
		// o mobiliário das ruas (o ajuste do M4a): depois dos prédios (o entulho já caiu), antes dos carros (que desviam dele).
		// Chamado daqui, e não por um gancho DEPOIS: o Fabric não garante a ordem dos mods.
		fez = Mobiliario.construir(level, x0, z0, rodovias, trechos) || fez;
		// as lixeiras e as caçambas (a atualização de variação, a frente 1L; o commit de reserva, 16/10/2026): depois do mobiliário (lê as
		// reservas da Sinalizacao sem mudá-la), antes das peças dos bloqueios
		fez = ColetaNoChunk.construir(level, x0, z0, rodovias, trechos) || fez;
		// a rua da 3R (a decoração parte 3, a frente 3R, 31/10/2026): a fita, a interdição, o ponto de táxi, o cartaz no poste, a cruz e a
		// barricada, depois da coleta e das peças dos bloqueios (as fitas leem os cones no mundo); nada na regra de antes
		fez = Rua3R.construir(level, x0, z0, rodovias) || fez;
		// a rua da 4R (a decoração parte 3, a onda 4, a frente 4R, 10/11/2026): a fita de pregos, os estados do cone e do cavalete, o pilarete,
		// a obra parada e a pipa no poste, depois da 3R (o cavalete trocado no mundo não é ponta de fita dela); nada na regra de antes
		fez = Rua4R.construir(level, x0, z0, rodovias) || fez;
		// as peças dos bloqueios militares (16/10/2026: as entradas das metrópoles e os acessos das bases), no chão firme da coluna, com a
		// rodovia pronta; os veículos deles são do mod Carros (NaBase)
		fez = com.devilsden.ruinas.militar.ObrasDaBase.pecas(level, x0, z0, bases) || fez;
		// as peças do bloqueio policial na esplanada dos presídios (16/10/2026), em cima do chão do lote já pronto
		fez = com.devilsden.ruinas.presidio.ObrasDoPresidio.pecas(level, x0, z0, presidios) || fez;
		// o metrô (M4A1c): depois do mobiliário (o afundamento abre a pista pronta), antes dos carros e dos trens (que desviam
		// dele pelas reservas da Sinalizacao). Chamado daqui, e não por um gancho DEPOIS: o Fabric não garante a ordem dos mods
		fez = ObrasDoMetro.construir(level, x0, z0, rodovias) || fez;
		for (DepoisDasRuinas depois : DEPOIS) {
			fez = depois.construir(level, x0, z0, rodovias) || fez;
		}
		// as estátuas (as criaturas novas, 04/12/2026; a especificação 08, 7.1 e a correção B2): a última coisa do chunk, depois de todo bloco
		// e dos ganchos DEPOIS; só entidades, nenhum bloco muda; só no mundo nascido com a marca das estátuas
		fez = com.devilsden.ruinas.estatuas.EstatuasNoChunk.construir(level, x0, z0, rodovias) || fez;
		return fez;
	}

	/**
	 * Para cada coluna do chunk (índice lz * 16 + lx), a rodovia mais perto, se estiver a até BORDA + TALUDE.
	 * Da rodovia que termina numa metrópole, só conta o pedaço de pé (Rodovias.faixaConstruida).
	 */
	static Coluna[] colunas(Rodovias rodovias, List<Trecho> trechos, int x0, int z0) {
		int[][] faixas = new int[trechos.size()][];
		double[][] dePe = new double[trechos.size()][];
		for (int i = 0; i < trechos.size(); i++) {
			faixas[i] = Povoados.indicesPerto(trechos.get(i), x0, z0, x0 + 15, z0 + 15, Rodovias.ALCANCE + Povoados.PASSO);
			dePe[i] = faixas[i] == null ? null : rodovias.faixaConstruida(trechos.get(i), x0, z0, x0 + 15, z0 + 15);
		}
		Coluna[] colunas = new Coluna[256];
		for (int lz = 0; lz < 16; lz++) {
			for (int lx = 0; lx < 16; lx++) {
				Trecho melhorTrecho = null;
				Posicao melhor = null;
				for (int i = 0; i < trechos.size(); i++) {
					if (faixas[i] == null) {
						continue;
					}
					Posicao p = Povoados.posicao(trechos.get(i), x0 + lx + 0.5, z0 + lz + 0.5, faixas[i][0], faixas[i][1]);
					if (p != null && dePe[i] != null && (p.estacao() < dePe[i][0] || p.estacao() > dePe[i][1])) {
						continue;
					}
					if (p != null && Math.abs(p.lado()) < trechos.get(i).via().borda + TALUDE
							&& (melhor == null || Math.abs(p.lado()) < Math.abs(melhor.lado()))) {
						melhor = p;
						melhorTrecho = trechos.get(i);
					}
				}
				if (melhor != null) {
					colunas[lz * 16 + lx] = new Coluna(melhorTrecho, melhor.estacao(), melhor.lado(),
							rodovias.greide().altura(melhorTrecho, melhor.estacao()));
				}
			}
		}
		return colunas;
	}

	// ------------------------------------------------------------------------------ uma coluna
	private static void construir(WorldGenLevel level, Rodovias rodovias, Desgaste d, int x, int z, Coluna c, List<QuedaNaMetropole.Plano> quedas,
			List<CalcadaDosLotes> calcadas, int chao) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		double a = Math.abs(c.lado());
		Via via = c.trecho().via();
		double meiaPista = via.meiaPista;
		// a mesma regra do mobiliário das ruas (Leito.faixa): canteiro, pista, calçada (ou acostamento) e fora
		Leito.Faixa faixa = Leito.faixa(via, a);
		int h = (int) Math.floor(c.altura());
		boolean meioBloco = c.altura() - h >= 0.5;
		boolean ponte = Leito.ponte(h, chao);
		Piso piso = Piso.de(level.getBiome(pos.set(x, h, z)));
		boolean destruido = d.destruido(c.trecho(), c.estacao());

		if (faixa == Leito.Faixa.FORA) {
			talude(level, pos, x, z, h, chao, ponte, (int) Math.ceil(a - via.borda + 1e-6), piso);
			return;
		}
		if (ponte) {
			if (pilar(c)) {
				// o pilar vai do chão até debaixo do tabuleiro; na ponte que caiu, sobra um toco mais baixo
				int topo = destruido ? h - 2 - (int) (d.dado(x, z, 40) * 5) : h - 2;
				for (int y = chao + 1; y <= topo; y++) {
					colocar(level, pos.set(x, y, z), BlocosRuinas.CONCRETO);
				}
			}
			if (destruido) {
				return;
			}
			colocar(level, pos.set(x, h - 1, z), BlocosRuinas.CONCRETO);
		} else {
			for (int y = chao + 1; y < h; y++) {
				colocar(level, pos.set(x, y, z), piso.aterro);
			}
		}
		limparAcima(level, pos, x, h + 1, z);
		if (destruido) {
			entulho(level, pos, x, z, h, piso, d);
		} else if (faixa == Leito.Faixa.CANTEIRO) {
			canteiro(level, pos, x, z, h, meioBloco, c, d, quedas);
		} else if (faixa == Leito.Faixa.PISTA) {
			pista(level, pos, x, z, h, meioBloco, ponte, piso, d, c, meiaPista);
		} else if (ponte) {
			colocar(level, pos.set(x, h, z), BlocosRuinas.CONCRETO);
			// a defensa metálica da 3R (31/10/2026) no lugar da mureta, na coluna de fora da ponte da rodovia (Defensas; null na regra de antes);
			// desde a frente B3 dos ajustes (22/11/2026), só na coluna dona de um pedaço da linha, com a ficha da lâmina contínua
			Defensas.Defensa defensa = Defensas.naColuna(rodovias, c, x, z, h, chao, true);
			if (defensa != null) {
				Defensas.por(level, pos.set(x, h + 1, z), defensa);
				return;
			}
			// a outra coluna do acostamento num pedaço com a defensa: sem a mureta (a lâmina contínua passa por ela; a revisão da junção 30)
			if (Defensas.semMureta(rodovias, c, x, z, h, chao)) {
				return;
			}
			// a mureta da ponte: um bloco de altura, com falhas
			double r = d.ruido(x, z, 2.0, 12);
			if (r > 0.3) {
				colocar(level, pos.set(x, h + 1, z), r > 0.55 ? BlocosRuinas.CONCRETO : BlocosRuinas.CONCRETO_RACHADO);
			}
		} else if (c.trecho().rua()) {
			calcada(level, pos, x, z, h, meioBloco, piso, d, c, calcadas);
		} else {
			colocar(level, pos.set(x, h, z), piso.acostamento);
			// a defensa metálica da 3R (31/10/2026) em cima do acostamento do aterro alto e da curva fechada (Defensas; nenhum bloco da pista muda);
			// desde a frente B3 dos ajustes (22/11/2026), só na coluna dona de um pedaço da linha, com a ficha da lâmina contínua
			Defensas.Defensa defensa = Defensas.naColuna(rodovias, c, x, z, h, chao, false);
			if (defensa != null) {
				Defensas.por(level, pos.set(x, h + 1, z), defensa);
			}
		}
	}

	/**
	 * A calçada da rua de vila: meio bloco acima da rua (o meio-fio). Na rua com laje (meio bloco), a
	 * calçada é um bloco inteiro a mais. Algumas placas sumiram (fica o chão) ou quebraram (fica a base).
	 * A altura de cima, sem ler o mundo: Leito.topoDaCalcada.
	 */
	private static void calcada(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int h, boolean meioBloco, Piso piso,
			Desgaste d, Coluna c, List<CalcadaDosLotes> calcadas) {
		double r = d.ruido(x, z, 2.0, 14);
		if (r < Leito.SEM_CALCADA) {
			colocar(level, pos.set(x, h, z), piso.cobertura);
			return;
		}
		colocar(level, pos.set(x, h, z), BlocosRuinas.CALCADA);
		if (r >= Leito.SEM_LAJE) {
			Block antes = meioBloco ? BlocosRuinas.CALCADA : BlocosRuinas.LAJE_DE_CALCADA;
			// a calçada de cada lote (a 2R, RU 34 ◆): o bloco de cima no material do lote da frente, na mesma forma (o cubo ou a laje de baixo)
			for (CalcadaDosLotes cl : calcadas) {
				int[] m = cl.material(c.trecho(), c.estacao(), c.lado(), x, z, chaoDoPiso(piso));
				if (m != null) {
					level.setBlock(pos.set(x, h + 1, z), CalcadaDosLotes.bloco(antes.defaultBlockState(), m[0], m[1]), 2);
					return;
				}
			}
			colocar(level, pos.set(x, h + 1, z), antes);
		}
	}

	/** O chão do bioma para a terra batida da calçada do lote: 0 a areia, 1 o cascalho, 2 a lama seca, 3 a terra grossa. */
	static int chaoDoPiso(Piso piso) {
		return switch (piso) {
			case ARENOSO -> 0;
			case DE_LAMA -> 2;
			case DE_TERRA -> 3;
			default -> 1;
		};
	}


	/**
	 * O canteiro central da avenida (M3c3): a calçada levantada como a do lado, com uma árvore morta a
	 * cada ESPACO_ARVORE blocos na coluna do meio (algumas caíram ou foram cortadas). Na cidade da queda de avião (M4A2h-c), a árvore
	 * no núcleo, num monte, no voo baixo ou na asa baixa sai inteira ou fica o toco de 1 (ObrasDaQueda.arvore, pela conta).
	 */
	private static void canteiro(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int h, boolean meioBloco, Coluna c,
			Desgaste d, List<QuedaNaMetropole.Plano> quedas) {
		colocar(level, pos.set(x, h, z), BlocosRuinas.CALCADA);
		int altura = ObrasDaQueda.arvore(quedas, x, z, Leito.arvoreDoCanteiro(c.trecho(), c.estacao(), c.lado(), d), Set.of());
		if (altura > 0) {
			for (int y = h + 1; y <= h + altura; y++) {
				colocar(level, pos.set(x, y, z), BlocosTerra.TRONCO_MORTO);
			}
			return;
		}
		colocar(level, pos.set(x, h + 1, z), meioBloco ? BlocosRuinas.CALCADA : BlocosRuinas.LAJE_DE_CALCADA);
	}

	private static void pista(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int h, boolean meioBloco, boolean ponte,
			Piso piso, Desgaste d, Coluna c, double meiaPista) {
		double cobre = d.cobertura(c.trecho(), c.estacao());
		if (cobre > 0 && d.ruido(x, z, 2.0, 7) < cobre) {
			colocar(level, pos.set(x, h, z), piso.cobertura);
			if (piso.monte != null && cobre > 0.5 && d.ruido(x, z, 3.0, 8) < cobre - 0.35) {
				colocar(level, pos.set(x, h + 1, z), piso.monte);
			}
			return;
		}
		if (!ponte && d.buraco(x, z)) {
			colocar(level, pos.set(x, h, z), piso.buraco);
			return;
		}
		if (Math.abs(c.lado()) > meiaPista - 0.9 && d.ruido(x, z, 3.0, 9) < 0.3) {
			// a borda esfarelada: o asfalto quebrou e ficou o chão (na ponte, o concreto)
			colocar(level, pos.set(x, h, z), ponte ? BlocosRuinas.CONCRETO_RACHADO : piso.acostamento);
			return;
		}
		if (Math.abs(c.lado()) <= 0.5 && !meioBloco && d.faixa(c.trecho(), c.estacao())) {
			// uma coluna só por estação: na estrada em diagonal, a faixa larga de 1 bloco pegaria 2
			// colunas lado a lado, e saíam duas listras (⛑ 04/10/2026, foto m3a_deserto)
			double[] dir = Povoados.direcaoNaEstacao(c.trecho(), c.estacao());
			if (Math.abs(c.lado()) <= 0.5 * Math.max(Math.abs(dir[0]), Math.abs(dir[1]))) {
				Direction.Axis eixo = Math.abs(dir[0]) > Math.abs(dir[1]) ? Direction.Axis.X : Direction.Axis.Z;
				level.setBlock(pos.set(x, h, z), BlocosRuinas.ASFALTO_COM_FAIXA.defaultBlockState().setValue(AsfaltoComFaixa.EIXO, eixo), 2);
				return;
			}
		}
		Block asfalto = d.ruido(x, z, 6.0, 10) < piso.chanceAsfalto ? piso.asfalto : piso.alternativa;
		colocar(level, pos.set(x, h, z), asfalto);
		Block laje = BlocosRuinas.lajeDe(asfalto);
		if (meioBloco && laje != null) {
			colocar(level, pos.set(x, h + 1, z), laje);
		}
	}

	/** Onde a pista sumiu: o chão do bioma, pedaços de asfalto e, aqui e ali, entulho em cima. */
	private static void entulho(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int h, Piso piso, Desgaste d) {
		double r = d.dado(x, z, 41);
		colocar(level, pos.set(x, h, z), r < 0.2 ? BlocosRuinas.ASFALTO_RACHADO : piso.cobertura);
		if (r > 0.94) {
			Block pedaco = r > 0.98 ? BlocosRuinas.ASFALTO_RACHADO : r > 0.96 ? Blocks.COBBLESTONE : BlocosTerra.ROCHA_DESTRUIDA;
			colocar(level, pos.set(x, h + 1, z), pedaco);
		}
	}

	/** O lado da estrada: rampa de 45° descendo do aterro, ou subindo do corte até o morro (o do trilho também: Trilhos). */
	static void talude(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int h, int chao, boolean ponte,
			int distancia, Piso piso) {
		if (chao < h) {
			// ao lado de uma ponte, sem rampa: viraria um morro de terra
			int alvo = h - distancia;
			if (ponte || alvo <= chao) {
				return;
			}
			for (int y = chao + 1; y < alvo; y++) {
				colocar(level, pos.set(x, y, z), piso.aterro);
			}
			colocar(level, pos.set(x, alvo, z), piso.talude);
		} else if (chao > h) {
			int alvo = h + distancia;
			if (chao <= alvo) {
				return;
			}
			limparAcima(level, pos, x, alvo + 1, z);
			colocar(level, pos.set(x, alvo, z), piso.talude);
		}
	}

	/** Esta coluna (de ponte) é de um pilar? Um par de pilares redondos a cada ESPACO_PILAR blocos. */
	static boolean pilar(Coluna c) {
		double ds = c.estacao() - (Math.floor(c.estacao() / ESPACO_PILAR) * ESPACO_PILAR + ESPACO_PILAR / 2);
		double dl = Math.abs(c.lado()) - LADO_DO_PILAR;
		return ds * ds + dl * dl < RAIO_DO_PILAR * RAIO_DO_PILAR;
	}

	// --------------------------------------------------------------------------------- postes
	/**
	 * Os postes deste chunk: a estação, o lado, a coluna e o estado saem da conta (PostesDeLuz: um a cada
	 * ESPACO_POSTE blocos, alternando o lado, no acostamento ou na beira da calçada; longe dos povoados e fora dos
	 * trechos destruídos; 35% inteiros, com braço e luminária, 1 em cada 10 deles batido por um carro; 25% quebrados,
	 * um toco; 20% caídos ao longo da estrada; 20% sumidos). Aqui, o que depende do mundo: a coluna é do próprio chunk
	 * e do próprio trecho, e o poste fica em cima do que estiver ali (o acostamento, a calçada, a mureta da ponte) se
	 * for firme e na altura da pista. O batido força a base (07/10/2026): a laje da calçada debaixo dele vira concreto
	 * (a sapata, como a do semáforo), e ele existe até onde a laje recusaria o poste. Na cidade da queda de avião (M4A2h-c), o poste é o
	 * que a queda deixa (ObrasDaQueda.poste: o estado forçado, o caído para fora do núcleo, e o que encostaria no núcleo ou num monte, com
	 * o pé, o braço ou o caído, não nasce), pela conta: o braço e o caído passam para o chunk vizinho.
	 */
	private static void postes(WorldGenLevel level, Rodovias rodovias, int x0, int z0, List<Trecho> trechos, Coluna[] colunas,
			List<QuedaNaMetropole.Plano> quedas, int[] chaos) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		Desgaste d = rodovias.desgaste();
		for (Trecho t : trechos) {
			// os postes pulam o trilho e a cancela (M4A1a: PassagensDaRodovia.apagaPoste; só geometria)
			PassagensDaRodovia ferrovia = t.rua() ? null : rodovias.ferroviaNoChao().passagens(t);
			// a rede da rodovia (a atualização de variação, 17/10/2026): os pedaços do trecho e o pedaço de pé (o vão para um poste que o mundo
			// não tem termina no último: a passagem de nível, a queda e a rodovia que virou rua na metrópole)
			List<RedeDaRodovia.Pedaco> pedacos = t.rua() ? null : RedeDaRodovia.pedacos(t, d);
			double[] dePe = t.rua() ? null : rodovias.faixaConstruida(t, x0 - 80, z0 - 80, x0 + 95, z0 + 95);
			java.util.function.Predicate<PostesDeLuz.Poste> apagado = q -> ferrovia != null && ferrovia.apagaPoste(q)
					|| ObrasDaQueda.poste(quedas, q, Set.of()) == null || dePe != null && (q.estacao() < dePe[0] || q.estacao() > dePe[1])
					|| RedeDaRodovia.apagaNoMundo(rodovias, q);
			double menor = Double.MAX_VALUE;
			double maior = -Double.MAX_VALUE;
			for (Coluna c : colunas) {
				if (c != null && c.trecho() == t) {
					menor = Math.min(menor, c.estacao());
					maior = Math.max(maior, c.estacao());
				}
			}
			if (menor > maior) {
				continue;
			}
			for (PostesDeLuz.Poste deAntes : PostesDeLuz.entre(t, d, menor, maior)) {
				int bx = deAntes.x();
				int bz = deAntes.z();
				if (bx < x0 || bx > x0 + 15 || bz < z0 || bz > z0 + 15) {
					continue;
				}
				Coluna c = colunas[(bz - z0) * 16 + (bx - x0)];
				if (c == null || c.trecho() != t || ferrovia != null && ferrovia.apagaPoste(deAntes)) {
					continue;
				}
				// a rede da rodovia (17/10/2026): nenhum poste num bloqueio militar nem no alcance de um sítio (RedeDaRodovia.apagaNoMundo)
				if (pedacos != null && RedeDaRodovia.apagaNoMundo(rodovias, deAntes)) {
					continue;
				}
				PostesDeLuz.Poste p = ObrasDaQueda.poste(quedas, deAntes, Set.of());
				if (p == null) {
					continue;
				}
				// o poste no trecho com a defensa some, como antes (a frente B3 dos ajustes, 22/11/2026: a regra da conta; antes, a lâmina não era
				// firme por cima e o poste não nascia; a lâmina contínua passa pela coluna vizinha do dono e o atravessaria)
				if (Defensas.tiraOPoste(rodovias, t, p, (int) Math.floor(c.altura()), chaos[(bz - z0) * 16 + (bx - x0)])) {
					continue;
				}
				// o poste fica em cima do que estiver ali (acostamento, mureta da ponte), se for firme e na altura da pista
				int h = (int) Math.floor(c.altura());
				int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz) - 1;
				if (topo < h - 1 || topo > h + 1) {
					continue;
				}
				BlockState embaixo = level.getBlockState(pos.set(bx, topo, bz));
				if (!embaixo.isFaceSturdy(level, pos, Direction.UP)) {
					// a laje da calçada não é firme por cima: a sapata de concreto no lugar dela, como a do semáforo (⛑ 07/10/2026:
					// sem ela, ~40% dos postes desenhados das ruas não nasciam; o dono mandou consertar). O poste que sumiu não deixa
					// sapata
					if (p.estado() == PostesDeLuz.Estado.SUMIDO || !com.devilsden.ruinas.BlocosDaRua2R.lajeDeCalcada(embaixo)) {
						continue;
					}
					level.setBlock(pos, BlocosRuinas.CONCRETO.defaultBlockState(), 2);
				}
				poste(level, pos, bx, topo + 1, bz, p);
				if (pedacos != null) {
					fios(level, pos, t, d, rodovias.greide(), pedacos, p, topo + 1, apagado);
					// o transformador de poste da 3O (a decoração parte 3, 31/10/2026): a conta na RedeDaRodovia, o bloco e as quedas no TransformadorDePoste
					TransformadorDePoste.escrever(level, pos, t, d, pedacos, p, topo + 1);
				}
			}
		}
	}

	/**
	 * Os FIOS do poste (a atualização de variação, 17/10/2026; FichaDosFios: os meios-vãos para os vizinhos de pé, o fio ao chão, o pendurado,
	 * os fios no chão da sequência derrubada), guardados no bloco do alto dele (o isolador do metal, o meio da cruzeta da madeira) ou no toco
	 * do derrubado, relativos ao bloco. O poste que não ficou inteiro de pé (o alto não coube) não tem o bloco: nada.
	 */
	private static void fios(WorldGenLevel level, BlockPos.MutableBlockPos pos, Trecho t, Desgaste d, Greide g, List<RedeDaRodovia.Pedaco> pedacos,
			PostesDeLuz.Poste p, int base, java.util.function.Predicate<PostesDeLuz.Poste> apagado) {
		List<FichaDosFios.Fio> fios = FichaDosFios.doPoste(t, d, g, pedacos, p, base, apagado);
		if (fios.isEmpty()) {
			return;
		}
		int[] onde = p.seguraFio() ? FichaDosFios.blocoDoAlto(p, base) : new int[] {p.x(), base, p.z()};
		if (level.getBlockEntity(pos.set(onde[0], onde[1], onde[2])) instanceof com.devilsden.ruinas.bloco.FiosBlockEntity be) {
			List<FichaDosFios.Fio> relativos = new ArrayList<>();
			for (FichaDosFios.Fio f : fios) {
				relativos.add(f.relativo(onde[0], onde[1], onde[2]));
			}
			be.guardar(relativos);
		}
	}

	/**
	 * Escreve as peças do poste (PostesDeLuz.pecas, a conta das juntas: o cotovelo, a ponta do braço com a luminária
	 * pendurada, o toco com as lascas, o caído no chão encostado no toco). O poste em pé para no primeiro bloco que não
	 * cabe (e aí não há braço); o braço vai até onde couber, e a luminária só pende de uma ponta que entrou; o caído só
	 * deita em chão firme, e para no primeiro que não deita.
	 */
	private static void poste(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, PostesDeLuz.Poste p) {
		boolean emPe = true;
		boolean braco = true;
		boolean deitado = true;
		for (PostesDeLuz.Peca c : PostesDeLuz.pecas(p)) {
			pos.set(x + c.dx(), y + c.dy(), z + c.dz());
			switch (c.parte()) {
				case POSTE, TORTO -> {
					if (!emPe) {
						return;
					}
					emPe = colocarSeLivre(level, pos, estadoDaPeca(c, p.forte(), p.feitio()));
				}
				case BRACO -> {
					if (p.feitio() == PostesDeLuz.Feitio.MADEIRA) {
						// a cruzeta: só no poste que ficou inteiro de pé; o meio (com o alto do tronco) vem primeiro, e as pontas só se ele
						// coube (a revisão da 1E, 17/10/2026: sem o meio, as pontas ficavam no ar, longe do tronco)
						if (emPe && braco) {
							boolean posto = colocarSeLivre(level, pos, estadoDaPeca(c, false, p.feitio()));
							if (c.forma() == JuntasDoPoste.Forma.RETO) {
								braco = posto;
							}
						}
					} else {
						braco = emPe && braco && colocarSeLivre(level, pos, estadoDaPeca(c, false));
					}
				}
				case LUMINARIA -> {
					if (emPe && braco) {
						colocarSeLivre(level, pos, estadoDaPeca(c, false));
					}
				}
				case DEITADO, LUMINARIA_CAIDA -> {
					if (!deitado || !level.getBlockState(pos.set(x + c.dx(), y + c.dy() - 1, z + c.dz())).isFaceSturdy(level, pos, Direction.UP)) {
						deitado = false;
						continue;
					}
					deitado = colocarSeLivre(level, pos.set(x + c.dx(), y + c.dy(), z + c.dz()), estadoDaPeca(c, false, p.feitio()));
				}
			}
		}
		// o isolador no alto do cotovelo do poste de metal da rede (o bloco que guarda os fios), só no que ficou inteiro de pé
		if (emPe && p.feitio() == PostesDeLuz.Feitio.METAL && p.estado() == PostesDeLuz.Estado.INTEIRO) {
			colocarSeLivre(level, pos.set(x, y + p.toco(), z), com.devilsden.ruinas.BlocosDaEnergia.ISOLADOR_DO_POSTE.defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, com.devilsden.ruinas.industria.ObrasDaIndustria.direcao(Sinalizacao.rumo(p.foraX(), p.foraZ()))));
		}
	}

	/**
	 * O bloco de cada peça do poste de luz (as juntas são o PecaDoPoste; o rumo 0 norte, 1 leste, 2 sul, 3 oeste; 'forte'
	 * é a dobra do batido). Público para a vitrine dos postes do devilsden_dev e para o aeroporto (ChaoDoAeroporto: os
	 * mastros, o poste da biruta e o de aproximação, desde as juntas em toda parte, 07/10/2026).
	 */
	public static BlockState estadoDaPeca(PostesDeLuz.Peca c, boolean forte) {
		return estadoDaPeca(c, forte, PostesDeLuz.Feitio.SIMPLES);
	}

	/**
	 * O mesmo, pelo feitio do poste (a rede da rodovia, 17/10/2026): no de MADEIRA, o POSTE é o tronco (o toco com as lascas), o DEITADO o
	 * tronco caído, o TORTO o alto dobrado e o BRACO a cruzeta (o meio e as pontas); o de metal, as peças de hoje.
	 */
	public static BlockState estadoDaPeca(PostesDeLuz.Peca c, boolean forte, PostesDeLuz.Feitio feitio) {
		if (feitio == PostesDeLuz.Feitio.MADEIRA) {
			return daMadeira(c, forte);
		}
		Direction rumo = switch (c.rumo() & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		if (c.forma() != JuntasDoPoste.Forma.RETO && (c.parte() == PostesDeLuz.Parte.POSTE || c.parte() == PostesDeLuz.Parte.BRACO
				|| c.parte() == PostesDeLuz.Parte.DEITADO)) {
			return BlocosRuinas.PECA_DO_POSTE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, rumo)
					.setValue(PecaDoPoste.FORMA, PecaDoPoste.Forma.values()[c.forma().ordinal()]);
		}
		return switch (c.parte()) {
			case POSTE -> BlocosRuinas.POSTE.defaultBlockState();
			case BRACO -> BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, rumo.getAxis());
			case LUMINARIA -> BlocosRuinas.LUMINARIA.defaultBlockState().setValue(Luminaria.PRESA, c.presaNoBraco() ? Luminaria.Presa.BRACO
					: Luminaria.Presa.TETO);
			case TORTO -> BlocosRuinas.POSTE_TORTO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, rumo)
					.setValue(PosteTorto.INCLINACAO, forte ? PosteTorto.Inclinacao.FORTE : PosteTorto.Inclinacao.MEIA);
			case DEITADO -> BlocosRuinas.POSTE_CAIDO.defaultBlockState().setValue(PosteCaido.EIXO, rumo.getAxis());
			case LUMINARIA_CAIDA -> BlocosRuinas.LUMINARIA.defaultBlockState().setValue(Luminaria.PRESA, Luminaria.Presa.CHAO);
		};
	}

	/** O bloco da peça do poste de madeira (o tronco, o caído, o alto dobrado e a cruzeta). */
	private static BlockState daMadeira(PostesDeLuz.Peca c, boolean forte) {
		Direction rumo = com.devilsden.ruinas.industria.ObrasDaIndustria.direcao(c.rumo());
		return switch (c.parte()) {
			case DEITADO, LUMINARIA_CAIDA -> com.devilsden.ruinas.BlocosDaEnergia.POSTE_DE_MADEIRA.defaultBlockState().setValue(RotatedPillarBlock.AXIS,
					rumo.getAxis());
			case TORTO -> com.devilsden.ruinas.BlocosDaEnergia.POSTE_DE_MADEIRA_TORTO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, rumo)
					.setValue(PosteTorto.INCLINACAO, forte ? PosteTorto.Inclinacao.FORTE : PosteTorto.Inclinacao.MEIA);
			case BRACO, LUMINARIA -> com.devilsden.ruinas.BlocosDaEnergia.CRUZETA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, rumo)
					.setValue(com.devilsden.ruinas.bloco.Cruzeta.PARTE, c.forma() == JuntasDoPoste.Forma.PONTA ? com.devilsden.ruinas.bloco.Cruzeta.Parte.PONTA
							: com.devilsden.ruinas.bloco.Cruzeta.Parte.MEIO);
			case POSTE -> com.devilsden.ruinas.BlocosDaEnergia.POSTE_DE_MADEIRA.defaultBlockState().setValue(com.devilsden.ruinas.bloco.PosteDeMadeira.FORMA,
					c.forma() == JuntasDoPoste.Forma.TOCO ? com.devilsden.ruinas.bloco.PosteDeMadeira.Forma.TOCO : com.devilsden.ruinas.bloco.PosteDeMadeira.Forma.RETO);
		};
	}

	// ------------------------------------------------------------------------------- ajudantes
	/**
	 * O topo do chão firme da coluna: desce do bloco mais alto pulando o ar, os líquidos, as plantas,
	 * os troncos e o que a própria estrada pôs (poste, luminária).
	 */
	public static int chao(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z) {
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
		while (y > level.getMinBuildHeight()) {
			BlockState s = level.getBlockState(pos.set(x, y, z));
			if (!s.isAir() && s.getFluidState().isEmpty() && s.blocksMotion() && !s.is(BlockTags.LOGS) && !daEstrada(s)) {
				return y;
			}
			y--;
		}
		return y;
	}

	/**
	 * Tira tudo da coluna de y0 para cima (morro, árvore, arbusto), menos o que a estrada pôs. Se cortar
	 * um tronco, derruba o resto da árvore (derrubar).
	 */
	public static void limparAcima(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y0, int z) {
		int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
		List<BlockPos> troncos = null;
		for (int y = y0; y < topo; y++) {
			BlockState s = level.getBlockState(pos.set(x, y, z));
			if (!s.isAir() && !daEstrada(s)) {
				if (s.is(BlockTags.LOGS)) {
					if (troncos == null) {
						troncos = new ArrayList<>();
					}
					troncos.add(pos.immutable());
				}
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
			}
		}
		if (troncos != null) {
			derrubar(level, troncos, x >> 4, z >> 4);
		}
	}

	/**
	 * O resto da árvore que a estrada cortou: os troncos encostados nos que saíram (também na
	 * diagonal), até 64 blocos, sem passar dos chunks vizinhos (o limite de escrita da geração).
	 * ⛑ 04/10/2026 — sem isto, o galho de fora do corte ficava voando (foto m3a_corte).
	 */
	private static void derrubar(WorldGenLevel level, List<BlockPos> cortados, int cx, int cz) {
		ArrayDeque<BlockPos> fila = new ArrayDeque<>(cortados);
		Set<BlockPos> vistos = new HashSet<>(cortados);
		int derrubados = 0;
		while (!fila.isEmpty() && derrubados < 64) {
			BlockPos p = fila.poll();
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						BlockPos q = p.offset(dx, dy, dz);
						if (Math.abs((q.getX() >> 4) - cx) > 1 || Math.abs((q.getZ() >> 4) - cz) > 1 || !vistos.add(q)) {
							continue;
						}
						if (level.getBlockState(q).is(BlockTags.LOGS)) {
							level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
							derrubados++;
							fila.add(q);
						}
					}
				}
			}
		}
	}

	/** O chão do bioma em pos (o do acostamento: areia queimada, cascalho, lama seca, terra grossa). */
	public static Block chaoDoBioma(WorldGenLevel level, BlockPos pos) {
		return Piso.de(level.getBiome(pos)).acostamento;
	}

	/** O asfalto da pista no bioma em pos (o do estacionamento e do posto, M3c2). */
	public static Block asfaltoDoBioma(WorldGenLevel level, BlockPos pos) {
		return Piso.de(level.getBiome(pos)).asfalto;
	}

	/** O que enche o aterro no bioma em pos. */
	public static Block aterroDoBioma(WorldGenLevel level, BlockPos pos) {
		return Piso.de(level.getBiome(pos)).aterro;
	}

	/**
	 * O que a estrada (e o mobiliário das ruas) pôs em pé: não é chão, e o corte não tira. Desde o M4A1a, também o mastro da
	 * passagem de nível (a cancela, o sinal e a cruz; a placa de aviso é uma Placa). O chão queimado da queda passa por baixo delas
	 * (ObrasDaQueda.queimar: o caído do poste do vizinho atravessa a divisa).
	 */
	static boolean daEstrada(BlockState s) {
		return s.is(BlocosRuinas.POSTE) || s.is(BlocosRuinas.LUMINARIA) || s.is(BlocosRuinas.SEMAFORO) || s.is(BlocosRuinas.POSTE_TORTO)
				|| s.is(BlocosRuinas.POSTE_CAIDO) || s.is(BlocosRuinas.PECA_DO_POSTE) || s.getBlock() instanceof Placa || s.is(BlocosRuinas.COBERTURA_DO_PONTO)
				|| s.is(BlocosRuinas.BANCO_DO_PONTO) || s.is(BlocosRuinas.CANCELA) || s.is(BlocosRuinas.SINAL_DA_FERROVIA)
				|| s.is(BlocosRuinas.CRUZ_DA_FERROVIA) || com.devilsden.ruinas.BlocosDaEnergia.daEstrada(s);
	}

	private static void colocar(WorldGenLevel level, BlockPos pos, Block bloco) {
		level.setBlock(pos, bloco.defaultBlockState(), 2);
	}

	/** Põe o bloco se o lugar estiver livre (ar ou planta); diz se pôs. */
	private static boolean colocarSeLivre(WorldGenLevel level, BlockPos pos, BlockState estado) {
		BlockState atual = level.getBlockState(pos);
		if (!atual.canBeReplaced() || !atual.getFluidState().isEmpty()) {
			return false;
		}
		level.setBlock(pos, estado, 2);
		return true;
	}
}
