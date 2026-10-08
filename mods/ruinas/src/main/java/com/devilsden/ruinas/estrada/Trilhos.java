package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.CamadaInclinada;
import com.devilsden.ruinas.bloco.Camadas;
import com.devilsden.ruinas.bloco.ParaChoque;
import com.devilsden.ruinas.bloco.Trelica;
import com.devilsden.ruinas.bloco.Trilho;
import com.devilsden.ruinas.bloco.TrilhoNaPassagem;
import com.devilsden.ruinas.bloco.TrilhoNaPassagem.PisoDaPassagem;
import com.devilsden.ruinas.bloco.TrilhoSolto;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Coluna;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Cruza;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Faixa;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Plano;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Solto;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Rodovia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * OS TRILHOS NO CHUNK (M4A1a, rodada 2): põe no mundo o plano da ferrovia do chunk (PlanoDaFerrovia, a conta pura), no
 * passo dos trilhos do Estrada.place (depois das rodovias, antes dos postes, dos prédios, do mobiliário e dos carros:
 * plano §3.5). Só mexe nas colunas do próprio chunk; o mundo só é lido na própria coluna (o chão de verdade, com as
 * crateras e as ravinas; o bioma; o bloco da pista onde o trilho é embutido), o que a Estrada deste chunk já pôs.
 *
 * O que vai em cada coluna (Coluna.y() e Coluna.nivel(): no dono, o bloco da linha do topo mais baixo do passo e o nível
 * de 2 a 17 px, com a rampa; no lastro e no cascalho INCLINADOS (a beira da via, 08/10/2026: as vizinhas da coroa, o
 * ombro e a berma), o bloco do canto mais baixo e o nível dele, de 1 a 16 px, com o padrão dos cantos; nas camadas (só a
 * medida da beira de antes), o topo T de 2 em 2 px, o bloco Y = ⌊T/16⌋ e n = (T mod 16)/2 camadas; o tabuleiro, o túnel e
 * a treliça contam da linha da via, PlanoDaFerrovia.linhaDaVia):
 * - LEITO e PÁTIO: o aterro do bioma do chão até Y − 2, a cama cheia em Y − 1 (LASTRO na coroa e no ombro, CASCALHO na
 *   berma) e, em Y, o bloco dono (o TRILHO, o TRILHO_NA_CURVA ou o PARA_CHOQUE, no nível n) ou o inclinado; acima, limpo
 *   (a árvore cortada cai: Estrada.limparAcima). Num vão de verdade maior que ATERRO_MAXIMO (a cratera, a ravina), o
 *   pontilhão: o tabuleiro de concreto em Y − 1 e um pilar a cada 16 blocos (nenhum debaixo da ponte da rodovia); sem
 *   berma. O talude: a rampa da Estrada.
 * - VIADUTO: o tabuleiro de concreto em Y − 1, o lastro só na coroa, o guarda-corpo na berma, os pilares e o encontro
 *   (nunca na faixa da rodovia; o chão deles é lido ANTES do tabuleiro: o heightmap da geração anda a cada bloco); o
 *   vão caído é só o entulho no chão de baixo. Debaixo da ponte da rodovia (POR_BAIXO), a coroa e o ombro, limpando só
 *   até debaixo do tabuleiro dela. Na coroa do viaduto e da treliça (a pilha), o topo fica no bloco do plano, e o
 *   tabuleiro desce um bloco debaixo da vizinha cujo topo cai nele (Coluna.tabuleiroNaPonte).
 * - TRELICA: a chapa enferrujada em Y − 1, as paredes da Warren (o banzo de viga em Y − 1 e Y + 5, os painéis de Y a
 *   Y + 4) e o pórtico atravessado em Y + 5.
 * - TUNEL: o piso como o leito; o ar até Y + 5 (Y + 4 no ombro) e o teto de revestimento; a parede de revestimento na
 *   berma, com os nichos; a boca de concreto; o entulho (na boca entulhada, até o teto) e o buraco do desabamento. A
 *   rocha de fora não é tocada; o ar
 *   é limpo só entre o piso e o teto (limparEntre), nunca até o céu. Sem luz (não há energia).
 * - PISTA (a passagem de nível): o TRILHO_NA_PASSAGEM no bloco do topo da pista (a laje, se ali ela tem meio bloco),
 *   com o piso lido no próprio bloco (o asfalto e a laje de cada bioma, o painel); o buraco e a borda esfarelada viram o
 *   asfalto do bioma; debaixo da areia que cobre a pista, o trilho fica enterrado (nada).
 * Depois das colunas, os trilhos soltos na berma (em chão firme) e a sinalização da passagem de nível
 * (EscritorDaPassagem: o mastro de cada mão e as placas de aviso que caem no chunk).
 */
public final class Trilhos {
	private Trilhos() {
	}

	/** Constrói a ferrovia do chunk de canto (x0, z0); 'colunas' são as das rodovias (Estrada.colunas, ou null). Diz se pôs algo. */
	static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias, Estrada.Coluna[] colunas) {
		Plano plano = PlanoDaFerrovia.doChunk(rodovias.ferroviaNoChao(), x0, z0, converter(colunas));
		if (plano.vazio()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		Desgaste g = rodovias.desgaste();
		for (Coluna c : plano.colunas()) {
			coluna(level, pos, c, g);
		}
		for (Solto s : plano.soltos()) {
			solto(level, pos, s);
		}
		for (SinalizacaoDaPassagem.Plano p : plano.sinalizacoes()) {
			EscritorDaPassagem.noChunk(level, p, x0, z0, 2);
		}
		return true;
	}

	/** As colunas da Estrada na forma do plano (a mesma conta: o trecho, a estação, o lado e o greide). */
	static Rodovia[] converter(Estrada.Coluna[] colunas) {
		if (colunas == null) {
			return null;
		}
		Rodovia[] r = new Rodovia[colunas.length];
		for (int i = 0; i < colunas.length; i++) {
			Estrada.Coluna c = colunas[i];
			r[i] = c == null ? null : new Rodovia(c.trecho(), c.estacao(), c.lado(), c.altura());
		}
		return r;
	}

	private static void coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, Desgaste g) {
		int yv = PlanoDaFerrovia.linhaDaVia(c.topoDaVia());
		Piso piso = Piso.de(level.getBiome(pos.set(c.x(), yv, c.z())));
		if (c.cruza() == Cruza.PISTA) {
			pista(level, pos, c, piso);
			return;
		}
		switch (c.obra()) {
			case VIADUTO -> viaduto(level, pos, c, g);
			case TRELICA -> trelica(level, pos, c, g);
			case TUNEL -> tunel(level, pos, c, g, piso);
			default -> leito(level, pos, c, g, piso);
		}
	}

	// ------------------------------------------------------------------------------------- o leito
	private static void leito(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, Desgaste g, Piso piso) {
		int x = c.x();
		int z = c.z();
		int y = c.y();
		if (c.faixa() == Faixa.TALUDE) {
			int chao = Estrada.chao(level, pos, x, z);
			int h = Math.floorDiv(c.topo() - 1, 16);
			if (h - 1 - chao > PlanoDaFerrovia.ATERRO_MAXIMO) {
				return;
			}
			Estrada.talude(level, pos, x, z, h, chao, false, (int) Math.ceil(Math.abs(c.lado()) - PlanoDaFerrovia.BERMA - 1e-6), piso);
			return;
		}
		boolean sobAPonte = c.cruza() == Cruza.SOB_A_PONTE;
		int chao;
		if (sobAPonte) {
			// debaixo do tabuleiro da rodovia: limpa só até o bloco de baixo dele, e o chão é o primeiro firme debaixo do trilho
			limparEntre(level, pos, x, y, c.extra(), z);
			chao = firmeAbaixo(level, pos, x, y - 1, z, 24);
		} else {
			chao = Estrada.chao(level, pos, x, z);
		}
		Block cama = c.faixa() == Faixa.BERMA ? BlocosRuinas.CASCALHO : BlocosRuinas.LASTRO;
		if (y - 1 - chao > PlanoDaFerrovia.ATERRO_MAXIMO) {
			// o vão de verdade (a cratera, a ravina): o pontilhão, sem berma. Debaixo da ponte da rodovia, sem pilar (o chão
			// ali só é procurado até 24 abaixo; ⛑ 07/10/2026, a revisão: antes, o aterro de 24 ficava pendurado no fosso fundo)
			if (c.faixa() == Faixa.BERMA) {
				return;
			}
			colocar(level, pos.set(x, y - 1, z), BlocosRuinas.CONCRETO.defaultBlockState());
			double s = c.estacao();
			double perto = Math.abs(s - PlanoDaFerrovia.PILAR_DO_PONTILHAO * Math.round(s / PlanoDaFerrovia.PILAR_DO_PONTILHAO));
			if (!sobAPonte && perto <= 0.5 && Math.abs(c.lado()) <= PlanoDaFerrovia.PILAR) {
				for (int k = chao + 1; k <= y - 2; k++) {
					colocar(level, pos.set(x, k, z), BlocosRuinas.CONCRETO.defaultBlockState());
				}
			}
		} else {
			for (int k = chao + 1; k < y - 1; k++) {
				colocar(level, pos.set(x, k, z), piso.aterro.defaultBlockState());
			}
			colocar(level, pos.set(x, y - 1, z), cama.defaultBlockState());
		}
		boolean pos0 = topo(level, pos, c, y, cama);
		if (sobAPonte) {
			limparEntre(level, pos, x, pos0 ? y + 1 : y, c.extra(), z);
		} else {
			Estrada.limparAcima(level, pos, x, pos0 ? y + 1 : y, z);
		}
		cobrir(level, pos, c, g, piso, y);
	}

	/**
	 * O topo da coluna em Y: o bloco dono (pelo estado da via: o nível e a rampa do passo, a via contínua; o só com o lastro
	 * também, desde 08/10/2026), o lastro ou o cascalho inclinado (a beira da via, 08/10/2026: o nível e os cantos do plano) ou
	 * as camadas. Diz se pôs algo em Y.
	 */
	private static boolean topo(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, int y, Block cama) {
		BlockState s = null;
		int n = c.nivel();
		if (c.desenha()) {
			s = switch (c.estado()) {
				case INTEIRA -> Trilho.estado(c.forma(), n, c.rampa(), Trilho.Estado.INTEIRO, c.madeira());
				// na curva não há só os dormentes (o PlanoDaFerrovia já fez SO_LASTRO)
				case SO_DORMENTES -> Trilho.estado(c.forma(), n, c.rampa(), Trilho.Estado.SO_DORMENTES, c.madeira());
				// o lastro contínuo (08/10/2026): o dono só com a laje, na reta e na curva
				case SO_LASTRO -> Trilho.estado(c.forma(), n, c.rampa(), Trilho.Estado.SO_LASTRO, c.madeira());
				case PARA_CHOQUE -> BlocosRuinas.PARA_CHOQUE.defaultBlockState().setValue(ParaChoque.RUMO, c.rumoDoParaChoque())
						.setValue(ParaChoque.ALTURA, Math.max(0, Math.min(GeometriaDoTrilho.ALTURAS_DO_PARA_CHOQUE - 1,
								(n - GeometriaDoTrilho.NIVEL_DO_DONO_DE) / GeometriaDoTrilho.CAMADA)))
						.setValue(Trilho.DORMENTE, c.madeira() ? Trilho.Dormente.MADEIRA : Trilho.Dormente.CONCRETO);
			};
		} else if (c.inclinada()) {
			// a beira da via (08/10/2026): o lastro ou o cascalho inclinado, pelos cantos (o nível é o canto mais baixo, de 1 a 16)
			CamadaInclinada b = (CamadaInclinada) (cama == BlocosRuinas.CASCALHO ? BlocosRuinas.CASCALHO_INCLINADO : BlocosRuinas.LASTRO_INCLINADO);
			s = b.estado(n, c.cantos());
		} else if (n > 0) {
			s = cama.defaultBlockState().setValue(Camadas.CAMADAS, n);
		}
		if (s == null) {
			return false;
		}
		colocar(level, pos.set(c.x(), y, c.z()), s);
		return true;
	}

	/**
	 * Em cima do tabuleiro (o viaduto, a treliça: a linha da via y, o tabuleiro em y − 1), a coluna da coroa: o topo (o dono ou
	 * o inclinado) sempre no bloco do plano, c.y(), e o lastro cheio de cima do tabuleiro até debaixo dele (a vizinha pode
	 * ficar um bloco acima da linha). Onde o topo cai no tabuleiro (a vizinha da coroa com o canto mais baixo rente a ele:
	 * Coluna.tabuleiroNaPonte), o tabuleiro desce para debaixo do topo, com o material dele (⛑ 08/10/2026, a revisão da beira
	 * da via: antes o topo subia para a linha da via, um bloco cheio de lastro até 14 px acima da laje do dono).
	 */
	private static void pilha(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, int y, Block cama, BlockState tabuleiro) {
		int[] p = naPilha(c);
		int t = p[0];
		int topo = p[1];
		if (t < y - 1) {
			// o tabuleiro de y − 1 sai (o topo fica no lugar dele) e desce para debaixo do topo
			for (int k = t + 1; k < y; k++) {
				colocar(level, pos.set(c.x(), k, c.z()), Blocks.AIR.defaultBlockState());
			}
			colocar(level, pos.set(c.x(), t, c.z()), tabuleiro);
		}
		for (int k = y; k < topo; k++) {
			colocar(level, pos.set(c.x(), k, c.z()), cama.defaultBlockState());
		}
		topo(level, pos, c, topo, cama);
	}

	/** Onde a pilha põe a coluna da coroa na ponte (a conta, que o BeiraDaViaTest confere): {o bloco do tabuleiro, o do topo}. */
	static int[] naPilha(Coluna c) {
		return new int[] {c.tabuleiroNaPonte(), c.y()};
	}

	/** A areia e a poeira por cima da via (ObrasDoTrilho.cobre, a chance pelo bioma), e o monte onde é grossa. */
	private static void cobrir(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, Desgaste g, Piso piso, int y) {
		if (c.cobre() <= 0) {
			return;
		}
		double fator = piso == Piso.ARENOSO ? 1.6 : piso == Piso.DE_TERRA ? 0.6 : 1;
		if (c.sorteDaCobertura() >= ObrasDoTrilho.CHANCE_COBERTURA * fator || g.ruido(c.x(), c.z(), 2.0, ObrasDoTrilho.R_COBRE) >= c.cobre()) {
			return;
		}
		colocar(level, pos.set(c.x(), y, c.z()), piso.cobertura.defaultBlockState());
		if (piso.monte != null && c.cobre() > 0.5 && g.ruido(c.x(), c.z(), 3.0, ObrasDoTrilho.R_MONTE) < c.cobre() - 0.35
				&& level.getBlockState(pos.set(c.x(), y + 1, c.z())).canBeReplaced()) {
			colocar(level, pos, piso.monte.defaultBlockState());
		}
	}

	// ------------------------------------------------------------------------------- a passagem de nível
	/**
	 * O dono na pista: o TRILHO_NA_PASSAGEM no lugar do bloco do topo (a laje, na pista de meio bloco), com o piso lido
	 * nele. Debaixo da areia da pista, nada (o trilho enterrado); no buraco e na borda, o asfalto do bioma.
	 */
	private static void pista(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, Piso piso) {
		int h = c.extra() >> 2;
		boolean acostamento = (c.extra() & 2) != 0;
		boolean meio = (c.extra() & 1) == 1;
		int y = h;
		boolean metade = false;
		PisoDaPassagem p = null;
		if (meio && !acostamento) {
			BlockState laje = level.getBlockState(pos.set(c.x(), h + 1, c.z()));
			if (laje.getBlock() instanceof SlabBlock) {
				p = PisoDaPassagem.de(laje.getBlock());
				if (p != null) {
					y = h + 1;
					metade = true;
				}
			}
		}
		if (p == null) {
			Block b = level.getBlockState(pos.set(c.x(), h, c.z())).getBlock();
			p = PisoDaPassagem.de(b);
			if (p == null) {
				if (b == piso.cobertura && !acostamento) {
					return;
				}
				p = PisoDaPassagem.de(piso.asfalto);
				if (p == null) {
					p = PisoDaPassagem.RACHADO;
				}
			}
		}
		colocar(level, pos.set(c.x(), y, c.z()), BlocosRuinas.TRILHO_NA_PASSAGEM.defaultBlockState().setValue(TrilhoNaPassagem.FORMA, c.forma())
				.setValue(TrilhoNaPassagem.METADE, metade).setValue(TrilhoNaPassagem.PISO, p));
	}

	// ----------------------------------------------------------------------------------- o viaduto
	private static void viaduto(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, Desgaste g) {
		int x = c.x();
		int z = c.z();
		int y = PlanoDaFerrovia.linhaDaVia(c.topoDaVia());
		if (c.tem(PlanoDaFerrovia.CAIDO)) {
			entulhoDoVao(level, pos, c, g, false);
			return;
		}
		boolean partido = c.tem(PlanoDaFerrovia.PARTIDO);
		// o chão ANTES do tabuleiro: na geração, o heightmap anda a cada bloco posto (ProtoChunk.setBlockState), e o
		// Estrada.chao lido depois achava o próprio tabuleiro (⛑ 07/10/2026, a revisão: o viaduto saía sem pilar nenhum)
		int chao = chaoDosApoios(level, pos, c);
		colocar(level, pos.set(x, y - 1, z), (partido ? BlocosRuinas.CONCRETO_RACHADO : BlocosRuinas.CONCRETO).defaultBlockState());
		apoios(level, pos, c, y, chao, partido);
		if (c.cruza() == Cruza.SOB_A_PONTE) {
			// debaixo da ponte da rodovia (POR_BAIXO): limpa só até debaixo do tabuleiro dela
			limparEntre(level, pos, x, y, c.extra(), z);
		} else {
			Estrada.limparAcima(level, pos, x, y, z);
		}
		if (partido) {
			// a borda do vão que caiu: o vergalhão para cima, sem via
			colocar(level, pos.set(x, y, z), BlocosRuinas.VERGALHAO.defaultBlockState());
			return;
		}
		switch (c.faixa()) {
			case COROA -> pilha(level, pos, c, y, BlocosRuinas.LASTRO, BlocosRuinas.CONCRETO.defaultBlockState());
			case BERMA -> {
				if (c.tem(PlanoDaFerrovia.GRADE)) {
					BlockState grade = BlocosRuinas.GRADE_ENFERRUJADA.defaultBlockState();
					grade = c.extra() == 0 ? grade.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true)
							: grade.setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
					colocar(level, pos.set(x, y, z), grade);
				} else {
					double r = g.ruido(x, z, 2.0, ObrasDoTrilho.R_GUARDA);
					if (r > 0.3) {
						colocar(level, pos.set(x, y, z), (r > 0.55 ? BlocosRuinas.CONCRETO : BlocosRuinas.CONCRETO_RACHADO).defaultBlockState());
					}
				}
			}
			default -> {
			}
		}
	}

	/** A coluna leva o fuste do pilar ou o encontro (do chão até debaixo do tabuleiro)? */
	private static boolean apoiaNoChao(Coluna c) {
		return !c.tem(PlanoDaFerrovia.SEM_PILAR) && (c.tem(PlanoDaFerrovia.PILAR_M) || c.tem(PlanoDaFerrovia.ENCONTRO));
	}

	/**
	 * O chão da coluna para o pilar e o encontro (Integer.MIN_VALUE se ela não leva nenhum), lido ANTES de qualquer bloco
	 * da obra na coluna: o Estrada.chao desce do heightmap WORLD_SURFACE, que a geração atualiza a cada bloco posto.
	 */
	private static int chaoDosApoios(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c) {
		return apoiaNoChao(c) ? Estrada.chao(level, pos, c.x(), c.z()) : Integer.MIN_VALUE;
	}

	/**
	 * O pilar, o capitel e o encontro da coluna (nunca na faixa da rodovia: SEM_PILAR), do chão até debaixo do tabuleiro;
	 * 'chao' é o de chaoDosApoios, lido antes do tabuleiro.
	 */
	private static void apoios(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, int y, int chao, boolean partido) {
		if (c.tem(PlanoDaFerrovia.SEM_PILAR)) {
			return;
		}
		int x = c.x();
		int z = c.z();
		if (apoiaNoChao(c)) {
			for (int k = chao + 1; k <= y - 2; k++) {
				boolean topo = k == y - 2 && partido;
				colocar(level, pos.set(x, k, z), (topo ? BlocosRuinas.CONCRETO_RACHADO : BlocosRuinas.CONCRETO).defaultBlockState());
			}
		} else if (c.tem(PlanoDaFerrovia.CAPITEL_M)) {
			for (int k = y - 3; k <= y - 2; k++) {
				colocar(level, pos.set(x, k, z), BlocosRuinas.CONCRETO.defaultBlockState());
			}
		}
	}

	/** O que sobrou do vão que caiu, no chão firme debaixo dele: entulho, concreto rachado e trilho solto (na treliça, a viga e a chapa). */
	private static void entulhoDoVao(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, Desgaste g, boolean trelica) {
		int x = c.x();
		int z = c.z();
		int chao = Estrada.chao(level, pos, x, z);
		BlockState embaixo = level.getBlockState(pos.set(x, chao, z));
		BlockState aqui = level.getBlockState(pos.set(x, chao + 1, z));
		if (!embaixo.isFaceSturdy(level, pos.set(x, chao, z), Direction.UP) || !aqui.canBeReplaced() || !aqui.getFluidState().isEmpty()) {
			return;
		}
		double u = g.dado(x, z, ObrasDoTrilho.R_ENTULHO);
		BlockState s;
		if (trelica) {
			int e = c.faixa() == Faixa.BERMA ? c.extra() / PlanoDaFerrovia.WARREN : c.extra();
			s = u < 0.15 ? BlocosRuinas.VIGA_DE_METAL.defaultBlockState().setValue(RotatedPillarBlock.AXIS, eixo(e))
					: u < 0.3 ? BlocosRuinas.CHAPA_ENFERRUJADA.defaultBlockState() : null;
		} else {
			s = u < 0.3 ? BlocosRuinas.ENTULHO.defaultBlockState() : u < 0.4 ? BlocosRuinas.CONCRETO_RACHADO.defaultBlockState()
					: u < 0.45 ? BlocosRuinas.TRILHO_SOLTO.defaultBlockState().setValue(TrilhoSolto.RUMO, (int) (g.dado(z, x, ObrasDoTrilho.R_ENTULHO) * 16) & 15)
							: null;
		}
		if (s != null) {
			colocar(level, pos.set(x, chao + 1, z), s);
		}
	}

	// ------------------------------------------------------------------------------------ a treliça
	private static void trelica(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, Desgaste g) {
		int x = c.x();
		int z = c.z();
		int y = PlanoDaFerrovia.linhaDaVia(c.topoDaVia());
		if (c.tem(PlanoDaFerrovia.CAIDO) || c.tem(PlanoDaFerrovia.PARTIDO)) {
			entulhoDoVao(level, pos, c, g, true);
			return;
		}
		apoios(level, pos, c, y, chaoDosApoios(level, pos, c), false);
		Estrada.limparAcima(level, pos, x, y, z);
		if (c.faixa() == Faixa.BERMA) {
			// a parede: o banzo de baixo e o de cima ao longo da ponte, e os painéis da Warren entre eles
			int u = c.extra() % PlanoDaFerrovia.WARREN;
			Direction.Axis ao = eixo(c.extra() / PlanoDaFerrovia.WARREN);
			BlockState banzo = BlocosRuinas.VIGA_DE_METAL.defaultBlockState().setValue(RotatedPillarBlock.AXIS, ao);
			colocar(level, pos.set(x, y - 1, z), banzo);
			for (int v = 0; v < PlanoDaFerrovia.ALTURA_DA_TRELICA; v++) {
				Trelica.PecaDaTrelica peca = u == v ? Trelica.PecaDaTrelica.SOBE : u == PlanoDaFerrovia.WARREN - 1 - v ? Trelica.PecaDaTrelica.DESCE : null;
				if (peca != null) {
					colocar(level, pos.set(x, y + v, z), BlocosRuinas.TRELICA.defaultBlockState().setValue(Trelica.EIXO, ao).setValue(Trelica.PECA, peca));
				}
			}
			colocar(level, pos.set(x, y + PlanoDaFerrovia.ALTURA_DA_TRELICA, z), banzo);
			return;
		}
		colocar(level, pos.set(x, y - 1, z), BlocosRuinas.CHAPA_ENFERRUJADA.defaultBlockState());
		if (c.faixa() == Faixa.COROA) {
			pilha(level, pos, c, y, BlocosRuinas.LASTRO, BlocosRuinas.CHAPA_ENFERRUJADA.defaultBlockState());
		}
		if (c.tem(PlanoDaFerrovia.PORTICO_M)) {
			Direction.Axis atravessado = eixo(c.extra()) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
			colocar(level, pos.set(x, y + PlanoDaFerrovia.ALTURA_DA_TRELICA, z),
					BlocosRuinas.VIGA_DE_METAL.defaultBlockState().setValue(RotatedPillarBlock.AXIS, atravessado));
		}
	}

	private static Direction.Axis eixo(int e) {
		return e == 0 ? Direction.Axis.X : Direction.Axis.Z;
	}

	// ------------------------------------------------------------------------------------- o túnel
	private static void tunel(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c, Desgaste g, Piso piso) {
		int x = c.x();
		int z = c.z();
		int yv = PlanoDaFerrovia.linhaDaVia(c.topoDaVia());
		BlockState revestimento = c.tem(PlanoDaFerrovia.TIJOLO) ? BlocosRuinas.TIJOLO_QUEIMADO.defaultBlockState()
				: g.ruido(x, z, 3.0, ObrasDoTrilho.R_REVESTIMENTO) < 0.3 ? BlocosRuinas.CONCRETO_RACHADO.defaultBlockState()
						: BlocosRuinas.CONCRETO.defaultBlockState();
		if (c.tem(PlanoDaFerrovia.BOCA_M)) {
			// a parede da boca: de concreto, do piso até a verga (ou até o chão, onde ele é mais baixo)
			int chao = Estrada.chao(level, pos, x, z);
			for (int k = yv - 1; k <= Math.min(yv + PlanoDaFerrovia.VERGA, chao); k++) {
				colocar(level, pos.set(x, k, z), BlocosRuinas.CONCRETO.defaultBlockState());
			}
			return;
		}
		if (c.faixa() == Faixa.BERMA) {
			// a parede: o revestimento do piso até debaixo do teto; o nicho, um recesso de 1 × 2
			for (int k = yv - 1; k <= yv + PlanoDaFerrovia.AR_DO_TUNEL; k++) {
				boolean recesso = c.tem(PlanoDaFerrovia.NICHO) && (k == yv || k == yv + 1);
				colocar(level, pos.set(x, k, z), recesso ? Blocks.AIR.defaultBlockState() : revestimento);
			}
			return;
		}
		int y = c.y();
		int teto = PlanoDaFerrovia.tetoDoTunel(c.faixa(), c.topoDaVia());
		// o piso: a cama em Y − 1 e, onde a ravina passa por baixo, o aterro (até 10) ou o tabuleiro
		int firme = firmeAbaixo(level, pos, x, y - 2, z, PlanoDaFerrovia.ATERRO_MAXIMO + 1);
		if (firme < y - 2 - PlanoDaFerrovia.ATERRO_MAXIMO) {
			colocar(level, pos.set(x, y - 1, z), BlocosRuinas.CONCRETO.defaultBlockState());
		} else {
			for (int k = firme + 1; k < y - 1; k++) {
				colocar(level, pos.set(x, k, z), piso.aterro.defaultBlockState());
			}
			colocar(level, pos.set(x, y - 1, z), BlocosRuinas.LASTRO.defaultBlockState());
		}
		boolean posto = topo(level, pos, c, y, BlocosRuinas.LASTRO);
		limparEntre(level, pos, x, posto ? y + 1 : y, teto - 1, z);
		colocar(level, pos.set(x, teto, z), c.tem(PlanoDaFerrovia.FURO) ? Blocks.AIR.defaultBlockState() : revestimento);
		if (c.tem(PlanoDaFerrovia.VERGA_M)) {
			for (int k = teto + 1; k <= yv + PlanoDaFerrovia.VERGA; k++) {
				colocar(level, pos.set(x, k, z), BlocosRuinas.CONCRETO.defaultBlockState());
			}
		}
		if (c.tem(PlanoDaFerrovia.ENTULHO)) {
			// o monte de entulho apoiado no piso (cobre a via), contado em blocos a partir de Y (o plano o limita a debaixo do
			// teto: na boca entulhada, cheio até ele); o de cima, às vezes a laje, mas nunca encostada no teto (sobraria a fresta)
			for (int k = 0; k < c.extra() && y + k < teto; k++) {
				boolean laje = k == c.extra() - 1 && y + k < teto - 1 && g.dado(x, z, ObrasDoTrilho.R_ENTULHO) < 0.5;
				colocar(level, pos.set(x, y + k, z), (laje ? BlocosRuinas.LAJE_DE_ENTULHO : BlocosRuinas.ENTULHO).defaultBlockState());
			}
		}
	}

	// ------------------------------------------------------------------------------------ os soltos
	/**
	 * O trilho solto na berma, em cima do chão firme (como o poste caído da Estrada). Onde a berma é de camadas ou do
	 * cascalho inclinado (a beira da via, 08/10/2026), ele fica no lugar dela, deitado no bloco cheio de baixo: o topo dela não
	 * é firme por cima (a colisão vai só até o canto mais baixo). O inclinado de 16 px (deitaNoInclinado) e as camadas cheias
	 * são firmes: ele fica por cima.
	 */
	private static void solto(WorldGenLevel level, BlockPos.MutableBlockPos pos, Solto s) {
		int chao = Estrada.chao(level, pos, s.x(), s.z());
		BlockState topo = level.getBlockState(pos.set(s.x(), chao, s.z()));
		int y = chao + 1;
		if (topo.getBlock() instanceof Camadas && topo.getValue(Camadas.CAMADAS) < 8
				|| topo.getBlock() instanceof CamadaInclinada && deitaNoInclinado(topo.getValue(CamadaInclinada.NIVEL))) {
			y = chao;
		}
		if (!level.getBlockState(pos.set(s.x(), y - 1, s.z())).isFaceSturdy(level, pos, Direction.UP)) {
			return;
		}
		BlockState aqui = level.getBlockState(pos.set(s.x(), y, s.z()));
		if (y == chao + 1 && (!aqui.canBeReplaced() || !aqui.getFluidState().isEmpty())) {
			return;
		}
		colocar(level, pos, BlocosRuinas.TRILHO_SOLTO.defaultBlockState().setValue(TrilhoSolto.RUMO, s.rumo())
				.setValue(TrilhoSolto.POSE, s.erguido() ? TrilhoSolto.Pose.ERGUIDO : TrilhoSolto.Pose.DEITADO));
	}

	/**
	 * O trilho solto deita no lugar do cascalho inclinado de nível 'nivel' (na cama cheia de baixo)? Só abaixo de 16 px: o de 16
	 * tem a colisão cheia e o topo no alto do bloco, e ele fica por cima, como na cama cheia (⛑ 08/10/2026, a revisão da beira
	 * da via: no lugar dele, o trilho afundava um bloco inteiro na berma). Abaixo, ele fica até 15 px abaixo do topo dela (as
	 * camadas de antes, até 14).
	 */
	static boolean deitaNoInclinado(int nivel) {
		return nivel < CantosDoLastro.NIVEL_DE + CantosDoLastro.NIVEIS - 1;
	}

	// ------------------------------------------------------------------------------------ ajudantes
	/** Tira tudo da coluna entre y0 e y1 (o túnel, debaixo da ponte): um limparAcima com teto, sem derrubar árvore. */
	static void limparEntre(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y0, int y1, int z) {
		for (int y = y0; y <= y1; y++) {
			if (!level.getBlockState(pos.set(x, y, z)).isAir()) {
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
			}
		}
	}

	/** O primeiro bloco firme da coluna a partir de y, descendo (até 'ate' blocos); y − ate − 1 se não houver. */
	private static int firmeAbaixo(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, int ate) {
		for (int k = y; k >= y - ate; k--) {
			BlockState s = level.getBlockState(pos.set(x, k, z));
			if (!s.isAir() && s.getFluidState().isEmpty() && s.blocksMotion()) {
				return k;
			}
		}
		return y - ate - 1;
	}

	private static void colocar(WorldGenLevel level, BlockPos pos, BlockState estado) {
		level.setBlock(pos, estado, 2);
	}
}
