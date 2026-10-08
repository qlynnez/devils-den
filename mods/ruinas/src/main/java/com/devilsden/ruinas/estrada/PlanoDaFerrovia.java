package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.estrada.ObrasDoTrilho.Arrancado;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Ponte;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Tunel;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Zona;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Tipo;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Desenho.Dono;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O PLANO DA FERROVIA NUM CHUNK (M4A1a, rodada 2; trilho.md seções 1, 2, 6 a 10 e cancela.md seções 3 a 5): coluna a
 * coluna, o que o Trilhos põe no mundo. Conta pura (o PlanoDaFerroviaTest confere a seção, as alturas, a passagem, a
 * ordem dos chunks): o mundo só entra no Trilhos, para o chão de verdade (as crateras, as ravinas), o bioma e o bloco da
 * pista onde o trilho é embutido.
 *
 * A SEÇÃO (pela distância |lado| ao eixo do trilho mais perto; na coluna dona, o trilho dono dela):
 * - COROA (até 1,5): o topo do lastro T; o dono põe o bloco do trilho no nível de T, as vizinhas o LASTRO (inclinado);
 * - OMBRO (até 2,5): T − 4 px, LASTRO; BERMA (até 3,5): T − 8 px, CASCALHO (inclinado);
 * - TALUDE (até 3,5 + 16): a rampa de 45° a partir do topo da berma, a da Estrada (o aterro e o talude do bioma).
 * A ALTURA (a via contínua, o ajuste do dono de 07/10/2026): o dono leva as duas bordas do passo dele em px inteiros
 * (ObrasDoTrilho.bordasDoDono: a mesma conta do vizinho, que começa onde ele acaba), o bloco na linha do topo mais baixo
 * (GeometriaDoTrilho.linhaDoDono) e o nível e a rampa no estado; a laje do modelo dele cobre a coroa. As vizinhas da COROA
 * ficam 1 ou 2 px abaixo do topo mais baixo dos donos cujo passo encosta nelas (|s_dono − s_coluna| < passo/2 +
 * 0,5·(|ux| + |uz|), trilho.md 2; GeometriaDoTrilho.topoDaVizinha: nunca no plano da laje), o OMBRO 4 px abaixo delas e a
 * BERMA 8 px abaixo da referência da estação (ObrasDoTrilho.topo). Os donos são contados com MARGEM colunas de folga em
 * volta do chunk, só para a altura.
 * A BEIRA DA VIA (08/10/2026, o pendente das fotos finais do teste_m4n: o ombro e a berma ainda subiam de 2 em 2 px, com uma
 * divisa escura a cada degrau, ao lado da laje lisa): as colunas de fora do dono que levam lastro ou cascalho (as vizinhas
 * da coroa, o ombro, a berma, e o dono sem o bloco: a beira da rodovia, o cruzamento com outro trilho) levam o LASTRO e o
 * CASCALHO INCLINADOS (CamadaInclinada): o topo passa pelos 4 cantos da coluna, e cada canto fica na altura de canto(faixa,
 * H), com H o topo do lastro contínuo do trilho da coluna no PONTO do canto (ObrasDoTrilho.topoDoLastro na estação dele:
 * a mesma função da laje e dos trens). O vizinho divide o canto: nenhum degrau ao longo da via. 'topo' é o canto mais
 * baixo, 'cantos' o padrão dos outros (CantosDoLastro).
 *
 * AS OBRAS (pelo perfil, ObrasDoTrilho): LEITO e PATIO (aterro até 10, corte até 16, o pontilhão de concreto sobre o vão
 * de verdade maior que 10, decidido no Trilhos pelo chão real), VIADUTO (o tabuleiro de concreto, o guarda-corpo, os
 * pilares, o encontro, o vão caído), TRELICA (a ponte de aço: a chapa, as paredes da Warren, o pórtico) e TUNEL (a seção
 * com o revestimento, os nichos, a boca, o entulho, sem luz).
 *
 * A RODOVIA (a coluna dela, a mesma que a Estrada construiu): o trilho NUNCA mexe na faixa de uma rodovia (|lado da
 * rodovia| < borda), nem no talude dela com o talude do trilho, a não ser na passagem dela:
 * - NIVEL: só o dono, embutido no bloco da pista (PISTA: o Trilhos põe o TRILHO_NA_PASSAGEM com o piso lido ali); a
 *   rodovia fica plana na cota da passagem (o greide final, 07/10/2026) e o trilho chega plano nela (cota − EMBUTIDO); a
 *   rampa até o topo do acostamento (ObrasDoTrilho.alturaDaVia) fica em zero, e só sobra se a rodovia recusou a cota;
 * - POR_CIMA: o tabuleiro passa por cima, sem pilar nem encontro a menos de borda + 1 (SEM_PILAR);
 * - POR_BAIXO (debaixo da ponte que a rodovia já tem): na faixa (mais 1), só a coroa e o ombro, limpando só até o bloco
 *   debaixo do tabuleiro da rodovia (SOB_A_PONTE: 'extra' é o último y limpo): o leito, o viaduto (sem pilar) e o túnel,
 *   que ali se abre e vira leito; nunca a treliça (ObrasDoTrilho);
 * - CORTADA: nada na faixa nem no talude da rodovia (nem a laje de um dono por cima deles), e o trilho para antes
 *   (CORTADA_SO_LASTRO e CORTADA_DORMENTES); o trecho só com o lastro guarda o dono e a laje da via contínua (o lastro
 *   contínuo, 08/10/2026) até a BEIRA da rodovia: o dono cuja laje passaria por cima da faixa ou do talude dela fica com as
 *   camadas (lajeNaRodovia, ⛑ 08/10/2026, a revisão).
 * A sinalização da passagem de NÍVEL (SinalizacaoDaPassagem, o plano pelas PassagensDaRodovia) entra no chunk onde
 * ficam as peças dela.
 */
public final class PlanoDaFerrovia {
	// ------------------------------------------------------------------ a seção (trilho.md 1; = Via.FERROVIA(2.5, 3.5))
	public static final double COROA = 1.5;
	public static final double OMBRO = Via.FERROVIA.meiaPista;
	public static final double BERMA = Via.FERROVIA.borda;
	/** O talude do trilho vai até isto além da berma (o corte de até 16 a 45°). */
	public static final int TALUDE = 16;
	public static final double ALCANCE = BERMA + TALUDE;
	/** O ombro fica isto (px) abaixo do topo do lastro da coroa; a berma, BERMA_ABAIXO. */
	public static final int OMBRO_ABAIXO = 4;
	public static final int BERMA_ABAIXO = 8;
	/**
	 * A beira da via (08/10/2026): o canto da vizinha da coroa fica isto (px) abaixo do topo do lastro contínuo, arredondado
	 * para cima (de 1 a 2 px abaixo, como as camadas de antes: nunca no plano da laje, e nunca abaixo do pé do bloco do dono,
	 * que fica 2 px ou mais abaixo da borda mais baixa dele); o ombro OMBRO_ABAIXO e a berma BERMA_ABAIXO abaixo dela.
	 */
	public static final int VIZINHA_ABAIXO = 2;
	/**
	 * A beira da via: o canto a até isto (blocos) do eixo de OUTRO trilho fica também abaixo dele, se for mais baixo: a laje do
	 * outro (até MEIA_LAJE, 1,53 bloco do eixo dele) e meio bloco de folga. Onde duas vias correm perto (a agulha, a saída do
	 * pátio), a laje de uma passa por cima de colunas da outra. Mais longe, nada: cada trilho com a beira dele (o degrau entre
	 * as duas fica na divisa, de través, como entre as coroas).
	 */
	public static final double OUTRA_VIA = 2.0;
	/**
	 * A beira da via: o canto olha os pontos a até isto (colunas) dele, e fica no máximo CantosDoLastro.SUBIDA px por coluna
	 * acima do mais baixo deles (o suave: onde o outro trilho fica mais baixo, a beira desce até ele sem saltar dentro de uma
	 * coluna, o que o estado não guarda).
	 */
	public static final int SUAVE = 4;
	/**
	 * O outro trilho baixa o canto no máximo isto (px). A conta: com a via subindo até 0,8 px por bloco (1,13 por canto na
	 * diagonal), o suave de SUAVE colunas só fica sem salto na borda da janela se a queda for até 2·SUAVE + 2 − 1,13·(SUAVE + 1)
	 * = 4,35 px. Onde duas lajes se cobrem (a agulha), a diferença é de 0 a 3 px; mais que QUEDA + 2, a beira de um ficaria
	 * acima da laje do outro (o BeiraDaViaTest reprova: nenhum na malha).
	 */
	public static final int QUEDA = 4;
	/** Os donos de fora do chunk que entram na conta da altura (colunas de cada lado). */
	public static final int MARGEM = 3;
	/** As obras (proposta do agente, trilho.md 7): o aterro até isto; mais fundo, o pontilhão. */
	public static final int ATERRO_MAXIMO = (int) PerfilDoTrilho.ATERRO_MAXIMO;
	/** O pilar do viaduto: o fuste até PILAR do eixo (e a 1 bloco do apoio), o capitel do martelo até CAPITEL; o duplo a ±1,5. */
	public static final double PILAR = 1.6;
	public static final double CAPITEL = 2.6;
	public static final double PILAR_DUPLO = 1.5;
	/** O pontilhão: um pilar a cada isto. */
	public static final double PILAR_DO_PONTILHAO = 16;
	/** A treliça: os painéis de Y a Y + 4, o banzo de cima em Y + ALTURA_DA_TRELICA; o pórtico a cada PORTICO blocos; a Warren de WARREN. */
	public static final int ALTURA_DA_TRELICA = 5;
	public static final int PORTICO = 8;
	public static final int WARREN = 10;
	/** O túnel: o ar até Y + 5 na coroa (Y + 4 no ombro), o teto acima; a boca até BOCA do eixo e até Y + VERGA. */
	public static final int AR_DO_TUNEL = 5;
	public static final double BOCA = 6.5;
	public static final int VERGA = 8;
	/** A passagem cortada: só o lastro até isto além da zona, só os dormentes até CORTADA_DORMENTES. */
	public static final double CORTADA_SO_LASTRO = 4;
	public static final double CORTADA_DORMENTES = 8;

	// ------------------------------------------------------------------ as marcas da coluna
	public static final int PILAR_M = 1;
	public static final int CAPITEL_M = 2;
	public static final int ENCONTRO = 4;
	public static final int GRADE = 8;
	public static final int CAIDO = 16;
	public static final int PARTIDO = 32;
	public static final int PORTICO_M = 64;
	public static final int NICHO = 128;
	public static final int BOCA_M = 256;
	public static final int VERGA_M = 512;
	public static final int ENTULHO = 1024;
	public static final int FURO = 2048;
	public static final int TIJOLO = 4096;
	public static final int SEM_PILAR = 8192;
	public static final int PONTILHAO = 16384;

	public enum Faixa { COROA, OMBRO, BERMA, TALUDE }

	public enum Obra { LEITO, PATIO, VIADUTO, TRELICA, TUNEL }

	/**
	 * O estado da via no dono: inteira, arrancada (sobram os dormentes, só na reta; ou só o lastro) ou o para-choque. O
	 * SO_LASTRO guarda o dono, só com a laje da via contínua (o lastro contínuo, 08/10/2026: Trilho.Estado.SO_LASTRO na reta, o
	 * dormente nenhum na curva), menos na zona cortada por outro trilho (naCortadaDeTrilho) e na beira da rodovia da passagem
	 * cortada (lajeNaRodovia): ali, as camadas, sem o dono.
	 */
	public enum Estado { INTEIRA, SO_DORMENTES, SO_LASTRO, PARA_CHOQUE }

	/** A coluna e a rodovia: nada, o dono embutido na pista (NIVEL), por cima dela, debaixo da ponte dela. */
	public enum Cruza { NADA, PISTA, SOBRE, SOB_A_PONTE }

	/** A rodovia de uma coluna (o mesmo que a Estrada.Coluna): o trecho, a estação, o lado e a altura do asfalto (o greide). */
	public record Rodovia(Trecho trecho, double estacao, double lado, double altura) {
		public double borda() {
			return this.trecho.via().borda;
		}
	}

	/**
	 * O plano de uma coluna:
	 * - o trilho (a semente e o papel), a estação e o lado nele, a faixa da seção e a obra; 'cruza', a rodovia;
	 * - 'topo' (px absolutos): o topo desta coluna (no dono, o topo do lastro mais baixo das duas bordas; nas camadas, de 2
	 *   em 2: a vizinha da coroa, o ombro 4 px abaixo, a berma e o talude 8 px abaixo da referência); 'topoDaVia', o topo do
	 *   lastro da via aqui (o do dono; nas outras, o do dono mais baixo que encosta, ou o da estação): a LINHA DA VIA,
	 *   linhaDaVia(topoDaVia), é o bloco do dono, e o tabuleiro, o túnel e a treliça contam dela; 'rampa', no dono, quanto a
	 *   borda de saída fica acima da de entrada (px);
	 * - 'forma': a forma global do dono (FormasDoTrilho), ou −1 se a coluna não é dona; 'estado' da via no dono; a
	 *   madeira dos dormentes; o rumo do para-choque (0 a 7, ou −1);
	 * - as 'marcas' (PILAR_M, ENCONTRO...) e o 'extra' (na PISTA, naPista: 4·⌊asfalto⌋ + 2·acostamento + meio bloco;
	 *   SOB_A_PONTE, o último y que se limpa; no guarda-corpo do viaduto, o eixo do mundo da via; na parede da treliça, a
	 *   Warren u (0 a 9) + 10·eixo; no chão dela, o eixo; o monte de entulho do túnel);
	 * - a cobertura: quanto (de 0 a 0,75) e o dado da célula (coberta se < 0,25 vezes a chance do bioma);
	 * - 'cantos' (a beira da via, 08/10/2026): na coluna de lastro ou de cascalho sem o bloco dono, o padrão dos 4 cantos
	 *   (CantosDoLastro.padrao: quanto cada um fica acima do mais baixo, que é o 'topo'); −1 nas camadas de antes, no dono e
	 *   no talude.
	 */
	public record Coluna(int x, int z, long trilho, Papel papel, double estacao, double lado, Faixa faixa, Obra obra, Cruza cruza, int topo,
			int topoDaVia, int forma, Estado estado, boolean madeira, int rumoDoParaChoque, int marcas, int extra, double cobre,
			double sorteDaCobertura, int rampa, int cantos) {
		public boolean tem(int marca) {
			return (this.marcas & marca) != 0;
		}

		public boolean dono() {
			return this.forma >= 0;
		}

		/**
		 * O dono põe o bloco dele (o trilho, a curva, o para-choque: o modelo com a laje)? Não na pista. Desde o lastro contínuo
		 * (08/10/2026) também o SO_LASTRO: o dono só com a laje (antes, as camadas, com o degrau de 2 px).
		 */
		public boolean desenha() {
			return this.dono() && this.cruza != Cruza.PISTA;
		}

		/** A coluna leva o lastro (ou o cascalho) inclinado: a beira da via, sem o bloco dono (desde 08/10/2026). */
		public boolean inclinada() {
			return !this.desenha() && this.cantos >= 0;
		}

		/**
		 * O bloco (y) do topo da coluna: o do dono (GeometriaDoTrilho.linhaDoDono), o do canto mais baixo do inclinado
		 * (CantosDoLastro.linha: o nível de 1 a 16 px) ou o das camadas (⌊topo/16⌋).
		 */
		public int y() {
			return this.desenha() ? GeometriaDoTrilho.linhaDoDono(this.topo)
					: this.inclinada() ? CantosDoLastro.linha(this.topo) : Math.floorDiv(this.topo, 16);
		}

		/**
		 * No dono, o nível (px acima do pé do bloco dele, de 2 a 17); no inclinado, o do canto mais baixo (1 a 16); nas camadas,
		 * quantas (0 a 7) no bloco y().
		 */
		public int nivel() {
			return this.desenha() ? GeometriaDoTrilho.nivelDoDono(this.topo)
					: this.inclinada() ? CantosDoLastro.nivel(this.topo) : Math.floorMod(this.topo, 16) / 2;
		}

		/** Os 4 cantos (px absolutos, na ordem do CantosDoLastro) do inclinado; nas camadas, os 4 no topo. */
		public int[] cantosNoMundo() {
			if (!this.inclinada()) {
				return new int[] {this.topo, this.topo, this.topo, this.topo};
			}
			int[] d = CantosDoLastro.deltas(this.cantos);
			return new int[] {this.topo + d[0], this.topo + d[1], this.topo + d[2], this.topo + d[3]};
		}

		/** O topo (px absolutos) do lastro inclinado ou das camadas no ponto (x, z) do mundo, dentro da coluna (o que o jogo desenha). */
		public double topoEm(double x, double z) {
			return this.inclinada() ? CantosDoLastro.altura(this.cantosNoMundo(), x - this.x, z - this.z) : this.topo;
		}

		/**
		 * ⚑ Na ponte (o viaduto e a treliça), o bloco do tabuleiro debaixo desta coluna da coroa (o Trilhos.pilha põe o topo
		 * sempre em y(), com os cantos onde o plano manda): o de baixo da linha da via, ou o de baixo do topo, se o topo cai no
		 * tabuleiro ou abaixo dele. É a vizinha da coroa perto da divisa da linha, com o canto mais baixo rente ao tabuleiro (o
		 * lastro contínuo ali já desceu até a linha de baixo): o tabuleiro desce um bloco debaixo dela, rente ao da coluna vizinha
		 * de baixo (⛑ 08/10/2026, a revisão da beira da via: antes o Trilhos subia o inclinado para a linha da via, um bloco cheio
		 * de lastro até 14 px acima da laje, cobrindo os dormentes; 75 colunas na malha).
		 */
		public int tabuleiroNaPonte() {
			return Math.min(linhaDaVia(this.topoDaVia), this.y()) - 1;
		}
	}

	/** A linha da via (o bloco y do dono) do topo do lastro da via em px: o tabuleiro fica em linha − 1, o teto do túnel acima dela. */
	public static int linhaDaVia(int topoDaVia) {
		return GeometriaDoTrilho.linhaDoDono(topoDaVia);
	}

	/** Um trilho solto na berma (o pedaço arrancado): a coluna, o rumo (0 a 15, de 22,5 em 22,5°) e se está erguido. */
	public record Solto(int x, int z, int rumo, boolean erguido) {
	}

	/** O plano do chunk: as colunas (na ordem lz·16 + lx), os trilhos soltos e as sinalizações de NÍVEL com peças nele. */
	public record Plano(int x0, int z0, List<Coluna> colunas, List<Solto> soltos, List<SinalizacaoDaPassagem.Plano> sinalizacoes) {
		public boolean vazio() {
			return this.colunas.isEmpty() && this.soltos.isEmpty() && this.sinalizacoes.isEmpty();
		}

		/** As sementes das sinalizações (para comparar dois planos: o Plano da sinalização guarda o Trecho). */
		public List<Long> sementesDasSinalizacoes() {
			List<Long> s = new ArrayList<>();
			for (SinalizacaoDaPassagem.Plano p : this.sinalizacoes) {
				s.add(p.semente());
			}
			return s;
		}
	}

	private PlanoDaFerrovia() {
	}

	/** O passo do eixo (blocos) que cada dono da direção cobre: 1 na reta, 1,41 na diagonal, de 1,03 a 1,25 nas cordas. */
	static double passo(int direcao) {
		int[] p = FormasDoTrilho.PASSO[direcao];
		return Math.hypot(p[0], p[1]) / FormasDoTrilho.periodo(direcao);
	}

	/** A faixa da seção pela distância ao eixo. */
	public static Faixa faixa(double a) {
		return a <= COROA ? Faixa.COROA : a <= OMBRO ? Faixa.OMBRO : a <= BERMA ? Faixa.BERMA : Faixa.TALUDE;
	}

	/** O topo (px) da coluna de faixa 'f' com o topo do lastro da coroa T. */
	public static int topo(Faixa f, int tVia) {
		return switch (f) {
			case COROA -> tVia;
			case OMBRO -> tVia - OMBRO_ABAIXO;
			default -> tVia - BERMA_ABAIXO;
		};
	}

	/**
	 * ⚑ A BEIRA DA VIA (08/10/2026): o canto (px absolutos) da coluna de faixa f (a coroa fora do dono, o ombro ou a berma) no
	 * ponto onde o topo do lastro contínuo da via é h (px, com fração: ObrasDoTrilho.topoDoLastro na estação do ponto). A
	 * vizinha da coroa ⌈h⌉ − VIZINHA_ABAIXO (de 1 a 2 px abaixo da laje), o ombro OMBRO_ABAIXO e a berma BERMA_ABAIXO abaixo
	 * dela. Uma conta só do ponto: as duas colunas que dividem o canto dão o mesmo número.
	 */
	public static int canto(Faixa f, double h) {
		int v = (int) Math.ceil(h - 1e-6) - VIZINHA_ABAIXO;
		return switch (f) {
			case COROA -> v;
			case OMBRO -> v - OMBRO_ABAIXO;
			default -> v - BERMA_ABAIXO;
		};
	}

	/** O y do teto do túnel na faixa (a coroa ou o ombro) com o topo do lastro da via T: a linha da via + 6 na coroa, + 5 no ombro. */
	public static int tetoDoTunel(Faixa f, int tVia) {
		return linhaDaVia(tVia) + (f == Faixa.COROA ? AR_DO_TUNEL + 1 : AR_DO_TUNEL);
	}

	/**
	 * As colunas das rodovias de um chunk pela conta (as rodovias do Povoados, sem as ruas e sem o recorte das que chegam
	 * numa metrópole): a regra da Estrada.colunas, para os testes e as ferramentas. O Trilhos usa as da própria Estrada.
	 */
	public static Rodovia[] rodovias(Povoados povoados, Greide greide, int x0, int z0) {
		double alcance = Via.RODOVIA.borda + Estrada.TALUDE;
		return rodovias(povoados.trechosPerto(x0, z0, x0 + 15, z0 + 15, alcance + 1 + Povoados.PASSO), greide, x0, z0);
	}

	/** As colunas das rodovias dadas no chunk (a mais perto de cada coluna, a até borda + Estrada.TALUDE), ou null. */
	public static Rodovia[] rodovias(List<Trecho> trechos, Greide greide, int x0, int z0) {
		double alcance = Via.RODOVIA.borda + Estrada.TALUDE;
		if (trechos.isEmpty()) {
			return null;
		}
		int[][] faixas = new int[trechos.size()][];
		for (int i = 0; i < trechos.size(); i++) {
			faixas[i] = Povoados.indicesPerto(trechos.get(i), x0, z0, x0 + 15, z0 + 15, alcance + 1 + Povoados.PASSO);
		}
		Rodovia[] saida = new Rodovia[256];
		for (int lz = 0; lz < 16; lz++) {
			for (int lx = 0; lx < 16; lx++) {
				Trecho melhorT = null;
				Posicao melhor = null;
				for (int i = 0; i < trechos.size(); i++) {
					if (faixas[i] == null) {
						continue;
					}
					Posicao p = Povoados.posicao(trechos.get(i), x0 + lx + 0.5, z0 + lz + 0.5, faixas[i][0], faixas[i][1]);
					if (p != null && Math.abs(p.lado()) < trechos.get(i).via().borda + Estrada.TALUDE
							&& (melhor == null || Math.abs(p.lado()) < Math.abs(melhor.lado()))) {
						melhor = p;
						melhorT = trechos.get(i);
					}
				}
				if (melhor != null) {
					saida[lz * 16 + lx] = new Rodovia(melhorT, melhor.estacao(), melhor.lado(), greide.altura(melhorT, melhor.estacao()));
				}
			}
		}
		return saida;
	}

	/** O plano do chunk de canto (x0, z0); 'rodovias' são as colunas das rodovias dele (null: nenhuma). */
	public static Plano doChunk(FerroviaNoChao f, int x0, int z0, Rodovia[] rodovias) {
		return doChunk(f, x0, z0, rodovias, true);
	}

	/**
	 * O plano do chunk; 'lastroContinuo' falso dá o trecho só com o lastro de antes de 08/10/2026 (sem o dono: as camadas na
	 * altura das vizinhas, de 2 em 2 px), só para a medida (o LastroContinuoTest confere que o teste separa os dois); a beira,
	 * então, também a de antes.
	 */
	static Plano doChunk(FerroviaNoChao f, int x0, int z0, Rodovia[] rodovias, boolean lastroContinuo) {
		return doChunk(f, x0, z0, rodovias, lastroContinuo, lastroContinuo);
	}

	/**
	 * O plano do chunk; 'beiraLisa' falso dá a beira da via de antes de 08/10/2026 (as vizinhas, o ombro e a berma em camadas de
	 * 2 em 2 px, pelo dono mais baixo que encosta e pela referência da estação), só para a medida (o BeiraDaViaTest confere que
	 * o teste separa os dois).
	 */
	static Plano doChunk(FerroviaNoChao f, int x0, int z0, Rodovia[] rodovias, boolean lastroContinuo, boolean beiraLisa) {
		List<SinalizacaoDaPassagem.Plano> sinais = sinalizacoes(f, x0, z0, rodovias);
		List<Trilho> trilhos = f.trilhosPerto(x0, z0, x0 + 15, z0 + 15, ALCANCE + 2);
		if (trilhos.isEmpty()) {
			return new Plano(x0, z0, List.of(), List.of(), sinais);
		}
		Chunk c = new Chunk(f, x0, z0, trilhos, rodovias, lastroContinuo, beiraLisa);
		List<Coluna> colunas = new ArrayList<>();
		Map<Long, Coluna> porChave = new HashMap<>();
		for (int lz = 0; lz < 16; lz++) {
			for (int lx = 0; lx < 16; lx++) {
				Coluna col = c.coluna(lx, lz);
				if (col != null) {
					colunas.add(col);
					porChave.put(Desenho.chave(col.x(), col.z()), col);
				}
			}
		}
		return new Plano(x0, z0, List.copyOf(colunas), c.soltos(porChave), sinais);
	}

	/**
	 * As sinalizações de NÍVEL com alguma peça no chunk: dos cruzamentos das rodovias do chunk (PassagensDaRodovia, a
	 * mesma conta das reservas), só os que o perfil do trilho fez NIVEL (a zona de NÍVEL no mesmo ponto).
	 */
	static List<SinalizacaoDaPassagem.Plano> sinalizacoes(FerroviaNoChao f, int x0, int z0, Rodovia[] rodovias) {
		if (rodovias == null) {
			return List.of();
		}
		Map<Long, Trecho> rods = new LinkedHashMap<>();
		for (Rodovia r : rodovias) {
			if (r != null && !r.trecho().rua() && !r.trecho().ferrovia()) {
				rods.putIfAbsent(r.trecho().semente(), r.trecho());
			}
		}
		List<SinalizacaoDaPassagem.Plano> saida = new ArrayList<>();
		for (Trecho r : rods.values()) {
			for (PassagensDaRodovia.Cruzamento c : f.passagens(r).cruzamentos()) {
				if (c.plano() == null || !toca(c.plano(), x0, z0)) {
					continue;
				}
				for (Zona z : f.obras(c.trilho()).zonas()) {
					if (z.tipo() == Tipo.NIVEL && !z.deTrilho() && z.outra() == r.semente() && Math.abs(z.sTrilho() - c.sTrilho()) < 1e-6) {
						saida.add(c.plano());
						break;
					}
				}
			}
		}
		return List.copyOf(saida);
	}

	/** Alguma peça do plano cai no chunk? (o mastro pela coluna do pé, como o EscritorDaPassagem; a placa por bloco) */
	static boolean toca(SinalizacaoDaPassagem.Plano p, int x0, int z0) {
		for (SinalizacaoDaPassagem.Mao m : p.maos()) {
			if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
				return true;
			}
		}
		for (SinalizacaoDaPassagem.Aviso a : p.avisos()) {
			for (SinalizacaoDaPassagem.Bloco b : a.blocos()) {
				if (b.x() >= x0 && b.x() <= x0 + 15 && b.z() >= z0 && b.z() <= z0 + 15) {
					return true;
				}
			}
		}
		return false;
	}

	/** A conta de um chunk: os trilhos perto, os donos com a margem, as obras e as janelas de cada trilho. */
	private static final class Chunk {
		private final int x0;
		private final int z0;
		private final List<Trilho> trilhos;
		private final Rodovia[] rodovias;
		private final Map<Long, Dono> donos;
		private final Map<Long, Integer> indice = new HashMap<>();
		private final ObrasDoTrilho[] obras;
		private final int[][] janelas;
		private final Posicao[] pos;
		private final boolean lastroContinuo;
		private final boolean beiraLisa;
		/**
		 * O topo do lastro contínuo (px) de cada trilho em cada canto do chunk e em volta dele (a grade de 17 + 2·SUAVE de lado) e
		 * a distância (blocos) do canto ao eixo dele, contados na primeira vez (NaN antes); e, por trilho da coluna, o canto que
		 * vale (noCanto: o mais baixo e o suave), na grade de 17 × 17.
		 */
		private final double[][] nosCantos;
		private final double[][] ladosNosCantos;
		private final double[][] suaves;

		Chunk(FerroviaNoChao f, int x0, int z0, List<Trilho> trilhos, Rodovia[] rodovias, boolean lastroContinuo, boolean beiraLisa) {
			this.x0 = x0;
			this.z0 = z0;
			this.trilhos = trilhos;
			this.rodovias = rodovias;
			this.lastroContinuo = lastroContinuo;
			this.beiraLisa = beiraLisa;
			this.nosCantos = new double[trilhos.size()][];
			this.ladosNosCantos = new double[trilhos.size()][];
			this.suaves = new double[trilhos.size()][];
			this.donos = Desenho.donos(trilhos, x0 - MARGEM, z0 - MARGEM, x0 + 15 + MARGEM, z0 + 15 + MARGEM);
			int n = trilhos.size();
			this.obras = new ObrasDoTrilho[n];
			this.janelas = new int[n][];
			this.pos = new Posicao[n];
			for (int i = 0; i < n; i++) {
				Trilho t = trilhos.get(i);
				this.indice.put(t.semente(), i);
				this.janelas[i] = Povoados.indicesPerto(t.trecho(), x0 - MARGEM, z0 - MARGEM, x0 + 15 + MARGEM, z0 + 15 + MARGEM, ALCANCE + Povoados.PASSO);
				// as obras (e o perfil) só dos trilhos que chegam perto de verdade
				this.obras[i] = this.janelas[i] == null ? null : f.obras(t);
			}
		}

		/**
		 * O topo do lastro contínuo (px, com fração) que vale no canto (x, z) do mundo (um canto do chunk) para a coluna do
		 * trilho i. Primeiro o do PONTO, g: o do trilho i ali (a estação dele: Povoados.posicao, a mesma janela das colunas, e a
		 * ObrasDoTrilho.topoDoLastro nela), ou o de outro trilho cujo eixo passa a até OUTRA_VIA do ponto, se for mais baixo (na
		 * agulha e onde duas vias correm perto, a laje do outro passa por cima da coluna: a beira fica debaixo dela, como as
		 * camadas de antes ficavam debaixo do dono mais baixo que encosta). Depois o SUAVE: o menor g(Q) + SUBIDA·d dos pontos Q a
		 * até SUAVE colunas (d, a distância de colunas, a maior das duas): onde o outro trilho fica bem mais baixo, a beira desce
		 * até ele SUBIDA px por coluna (o que o estado guarda: CantosDoLastro.SUBIDA), em vez de saltar dentro de uma coluna (o
		 * salto seria aparado e deixaria um degrau no vizinho). Longe do outro trilho a via sobe menos que isso, e o suave é o
		 * próprio g. Tudo pelo ponto: o canto de duas colunas, e de dois chunks (que veem os mesmos trilhos e os mesmos pedaços
		 * perto dele), dá o mesmo número. 'senao' se o ponto não tem estação no trilho i.
		 */
		private double noCanto(int i, int x, int z, double senao) {
			if (this.suaves[i] == null) {
				double[] f = new double[17 * 17];
				int w = 17 + 2 * SUAVE;
				double[] g = new double[w * w];
				for (int dz = 0; dz < w; dz++) {
					for (int dx = 0; dx < w; dx++) {
						g[dz * w + dx] = this.doPonto(i, this.x0 - SUAVE + dx, this.z0 - SUAVE + dz);
					}
				}
				for (int cz = 0; cz < 17; cz++) {
					for (int cx = 0; cx < 17; cx++) {
						double menor = Double.NaN;
						for (int qz = -SUAVE; qz <= SUAVE; qz++) {
							for (int qx = -SUAVE; qx <= SUAVE; qx++) {
								double v = g[(cz + SUAVE + qz) * w + cx + SUAVE + qx] + CantosDoLastro.SUBIDA * Math.max(Math.abs(qx), Math.abs(qz));
								menor = Double.isNaN(v) ? menor : Double.isNaN(menor) ? v : Math.min(menor, v);
							}
						}
						f[cz * 17 + cx] = menor;
					}
				}
				this.suaves[i] = f;
			}
			double v = this.suaves[i][(z - this.z0) * 17 + (x - this.x0)];
			return Double.isNaN(v) ? senao : v;
		}

		/**
		 * O g do canto (x, z) para o trilho i: o topo dele ali, ou o de outro trilho a até OUTRA_VIA, se mais baixo, mas no máximo
		 * QUEDA px abaixo do dele (NaN sem estação). Com a queda limitada, o suave de SUAVE colunas nunca salta (a conta está na
		 * QUEDA).
		 */
		private double doPonto(int i, int x, int z) {
			double proprio = this.doTrilhoNoCanto(i, x, z);
			if (Double.isNaN(proprio)) {
				return proprio;
			}
			double h = proprio;
			for (int k = 0; k < this.trilhos.size(); k++) {
				if (k != i && this.obras[k] != null && this.ladoNoCanto(k, x, z) <= OUTRA_VIA) {
					double o = this.doTrilhoNoCanto(k, x, z);
					h = Double.isNaN(o) ? h : Math.min(h, o);
				}
			}
			return Math.max(h, proprio - QUEDA);
		}

		/** O índice do canto (x, z) na grade de cada trilho (o chunk e SUAVE colunas em volta). */
		private int naGrade(int x, int z) {
			return (z - this.z0 + SUAVE) * (17 + 2 * SUAVE) + (x - this.x0 + SUAVE);
		}

		/** O topo do lastro contínuo do trilho k no canto (NaN sem estação), contado na primeira vez, e a distância ao eixo dele. */
		private double doTrilhoNoCanto(int k, int x, int z) {
			int c = this.naGrade(x, z);
			if (this.nosCantos[k] == null) {
				int w = 17 + 2 * SUAVE;
				this.nosCantos[k] = new double[w * w];
				this.ladosNosCantos[k] = new double[w * w];
				java.util.Arrays.fill(this.nosCantos[k], Double.NaN);
				java.util.Arrays.fill(this.ladosNosCantos[k], Double.NaN);
			}
			if (Double.isNaN(this.ladosNosCantos[k][c])) {
				int[] j = this.janelas[k];
				Posicao q = j == null || this.obras[k] == null ? null : Povoados.posicao(this.trilhos.get(k).trecho(), x, z, j[0], j[1]);
				this.nosCantos[k][c] = q == null ? Double.NaN : this.obras[k].topoDoLastro(q.estacao());
				this.ladosNosCantos[k][c] = q == null ? Double.MAX_VALUE : Math.abs(q.lado());
			}
			return this.nosCantos[k][c];
		}

		private double ladoNoCanto(int k, int x, int z) {
			this.doTrilhoNoCanto(k, x, z);
			return this.ladosNosCantos[k][this.naGrade(x, z)];
		}

		/** As posições da coluna (x, z) em cada trilho (null fora da janela). */
		private void posicoes(int x, int z) {
			for (int i = 0; i < this.trilhos.size(); i++) {
				int[] j = this.janelas[i];
				this.pos[i] = j == null ? null : Povoados.posicao(this.trilhos.get(i).trecho(), x + 0.5, z + 0.5, j[0], j[1]);
			}
		}

		Coluna coluna(int lx, int lz) {
			int x = this.x0 + lx;
			int z = this.z0 + lz;
			this.posicoes(x, z);
			Dono d = this.donos.get(Desenho.chave(x, z));
			int dono = d == null ? -1 : this.indice.getOrDefault(d.trilho(), -1);
			int i = dono;
			if (i < 0 || this.pos[i] == null) {
				double menor = Double.MAX_VALUE;
				i = -1;
				for (int k = 0; k < this.trilhos.size(); k++) {
					// a lista vem na ordem da prioridade: no empate fica o de mais prioridade
					if (this.pos[k] != null && Math.abs(this.pos[k].lado()) < menor) {
						menor = Math.abs(this.pos[k].lado());
						i = k;
					}
				}
				dono = -1;
			}
			if (i < 0 || this.obras[i] == null) {
				return null;
			}
			Posicao p = this.pos[i];
			double a = Math.abs(p.lado());
			if (a > ALCANCE) {
				return null;
			}
			Trilho t = this.trilhos.get(i);
			ObrasDoTrilho o = this.obras[i];
			double s = p.estacao();
			Faixa faixa = faixa(a);
			Rodovia r = this.rodovias == null ? null : this.rodovias[lz * 16 + lx];
			double ar = r == null ? Double.MAX_VALUE : Math.abs(r.lado());
			Zona zona = o.zona(s);
			boolean daRodovia = zona != null && !zona.deTrilho() && r != null && r.trecho().semente() == zona.outra();
			int marcas = 0;
			Cruza cruza = Cruza.NADA;
			int extra = 0;
			PerfilDoTrilho.Obra po = o.perfil().obra(s);
			Obra obra = switch (po) {
				case PATIO -> Obra.PATIO;
				case TUNEL -> Obra.TUNEL;
				case VIADUTO -> {
					Ponte pt = o.ponte(s);
					yield pt != null && pt.trelica() ? Obra.TRELICA : Obra.VIADUTO;
				}
				default -> Obra.LEITO;
			};
			boolean ponte = obra == Obra.VIADUTO || obra == Obra.TRELICA;

			// a rodovia: o trilho nunca mexe na faixa dela, a não ser na passagem dela
			boolean porBaixo = daRodovia && zona.tipo() == Tipo.POR_BAIXO;
			if (r != null && ar < r.borda() + (porBaixo ? 1 : 0)) {
				if (!daRodovia) {
					return null;
				}
				switch (zona.tipo()) {
					case NIVEL -> {
						if (dono != i || d == null) {
							return null;
						}
						return new Coluna(x, z, t.semente(), t.papel(), s, p.lado(), faixa, Obra.LEITO, Cruza.PISTA, 16 * (int) Math.floor(r.altura() + 1),
								16 * (int) Math.floor(r.altura() + 1), FormaDoDono.forma(d), Estado.INTEIRA, o.madeira(), -1, 0, naPista(r), 0, 1, 0, -1);
					}
					case POR_CIMA -> {
						if (!ponte) {
							return null;
						}
						cruza = Cruza.SOBRE;
					}
					case POR_BAIXO -> {
						// ⛑ 07/10/2026, a revisão: o viaduto e o túnel davam null aqui, e a via ficava com um buraco debaixo da
						// ponte da rodovia (a ravina que as duas atravessam). O viaduto segue (o tabuleiro, sem pilar:
						// SEM_PILAR); o túnel se abre (o tabuleiro da rodovia é o teto: vira o leito); a treliça não chega aqui
						// (ObrasDoTrilho: o banzo de cima, em Y + 5, bateria no tabuleiro da rodovia)
						if (a > OMBRO || obra == Obra.TRELICA) {
							return null;
						}
						if (obra == Obra.TUNEL) {
							obra = Obra.LEITO;
						}
						cruza = Cruza.SOB_A_PONTE;
						extra = (int) Math.floor(r.altura()) - 2;
					}
					default -> {
						return null;
					}
				}
			}
			if (daRodovia && zona.tipo() == Tipo.CORTADA && ar < r.borda() + Estrada.TALUDE) {
				return null;
			}
			// o talude da rodovia fica: o do trilho não entra nele
			if (faixa == Faixa.TALUDE && r != null && !ponte) {
				return null;
			}
			if (ponte && r != null && ar < r.borda() + 1) {
				marcas |= SEM_PILAR;
			}

			// a altura (a via contínua): o dono pelas bordas do passo dele; as vizinhas da coroa e o ombro pelo dono mais baixo
			// que encosta (1 ou 2 px abaixo da laje dele); a berma e o talude pela referência da estação. Na zona de NÍVEL, a
			// rampa até a pista já vem na altura da via (ObrasDoTrilho.alturaDaVia)
			boolean doDono = d != null && dono == i && faixa == Faixa.COROA;
			int[] bordas = doDono ? o.bordasDoDono(d, FormaDoDono.forma(d)) : null;
			int tVia;
			int topo;
			if (doDono) {
				tVia = Math.min(bordas[0], bordas[1]);
				topo = tVia;
			} else if (faixa == Faixa.COROA || faixa == Faixa.OMBRO) {
				tVia = this.menorS(x, z, o.topoNaBorda(s));
				topo = topo(faixa, GeometriaDoTrilho.topoDaVizinha(tVia));
			} else {
				tVia = o.topoNaBorda(s);
				topo = topo(faixa, o.topo(s));
			}

			// o dono e o estado da via (o vão caído da ponte, mais abaixo, tira o dono)
			int forma = -1;
			Estado estado = Estado.INTEIRA;
			int rumo = -1;
			int rampa = 0;
			if (doDono) {
				forma = FormaDoDono.forma(d);
				boolean reta = FormasDoTrilho.eReta(forma);
				if (o.temParaChoque() && FormaDoDono.ultimo(d, t.trecho().comprimento())) {
					estado = Estado.PARA_CHOQUE;
					rumo = FormaDoDono.rumoDoParaChoque(t.pernas().get(t.pernas().size() - 1));
				} else {
					estado = estadoDaVia(o, s);
					if (estado == Estado.SO_DORMENTES && !reta) {
						estado = Estado.SO_LASTRO;
					}
				}
				rampa = bordas[1] - bordas[0];
				if (estado == Estado.SO_LASTRO && (!this.lastroContinuo || naCortadaDeTrilho(o, s) || lajeNaRodovia(o, s, d))) {
					// sem o bloco dono, as camadas na altura das vizinhas: o cruzamento com outro trilho (o lastro do de menos
					// prioridade não passa por cima do trilho do outro; nenhum nos mundos medidos), a beira da rodovia na passagem
					// cortada (a laje passaria por cima da faixa ou do talude dela, onde a cortada não põe nada: ⛑ 08/10/2026, a
					// revisão) e, só para a medida, o jeito de antes do lastro contínuo (08/10/2026)
					forma = -1;
					estado = Estado.INTEIRA;
					topo = GeometriaDoTrilho.topoDaVizinha(tVia);
					rampa = 0;
				} else if (estado == Estado.PARA_CHOQUE) {
					// o fim da via é plano (o pátio, a plataforma do ramal): de 2 em 2 px, como o para-choque
					topo = GeometriaDoTrilho.CAMADA * Math.floorDiv(tVia, GeometriaDoTrilho.CAMADA);
					tVia = topo;
					rampa = 0;
				} else if (Math.abs(rampa) > GeometriaDoTrilho.rampaMaxima(!reta)) {
					// nunca na linha nem no ramal (a subida de 1 em 30 dá até 1 px por passo): a rampa que o bloco guarda
					rampa = Integer.signum(rampa) * GeometriaDoTrilho.rampaMaxima(!reta);
				}
			}
			// a beira da via (08/10/2026): a coluna de lastro ou de cascalho sem o bloco dono leva o inclinado, pelos cantos (o topo
			// do lastro contínuo do trilho dela no ponto de cada canto); 'topo' fica o canto mais baixo
			int cantos = -1;
			if (this.beiraLisa && forma < 0 && faixa != Faixa.TALUDE) {
				double h = o.topoDoLastro(s);
				int[] k = CantosDoLastro.aparados(new int[] {canto(faixa, this.noCanto(i, x, z, h)), canto(faixa, this.noCanto(i, x + 1, z, h)),
						canto(faixa, this.noCanto(i, x + 1, z + 1, h)), canto(faixa, this.noCanto(i, x, z + 1, h))});
				topo = Math.min(Math.min(k[0], k[1]), Math.min(k[2], k[3]));
				cantos = CantosDoLastro.padraoDe(k);
			}
			// o bloco do topo desta coluna: o do dono (também o só com o lastro, desde 08/10/2026), o do inclinado ou o das camadas
			int yTopo = forma >= 0 ? GeometriaDoTrilho.linhaDoDono(topo) : cantos >= 0 ? CantosDoLastro.linha(topo) : Math.floorDiv(topo, 16);

			// o túnel: a boca fica também no talude e no leito da frente dela
			Tunel boca = bocaPerto(o, s);
			if (boca != null && !ponte && a <= BOCA && faixa != Faixa.COROA && faixa != Faixa.OMBRO) {
				obra = Obra.TUNEL;
				marcas |= BOCA_M;
			}
			if (faixa == Faixa.TALUDE && (ponte || obra == Obra.TUNEL && (marcas & BOCA_M) == 0)) {
				return null;
			}
			if (obra == Obra.TUNEL) {
				Tunel tu = o.tunel(s) != null ? o.tunel(s) : boca;
				if (tu == null) {
					return null;
				}
				marcas |= tu.tijolo() ? TIJOLO : 0;
				if (faixa == Faixa.COROA || faixa == Faixa.OMBRO) {
					if (s - tu.s0() <= 1 || tu.s1() - s <= 1) {
						marcas |= VERGA_M;
					}
					// o monte em blocos a partir de Y (o bloco do topo desta faixa) até debaixo do teto dela: no ombro, Y cai um
					// bloco quando T mod 16 < 4 (⛑ 07/10/2026, a revisão: com AR_DO_TUNEL fixo sobravam 1 ou 2 blocos de ar na boca)
					double[] monte = monte(tu, s, tetoDoTunel(faixa, tVia) - yTopo);
					if (monte[0] >= 1) {
						marcas |= ENTULHO;
						extra = (int) monte[0];
						if (monte[1] > 0 && faixa == Faixa.COROA) {
							marcas |= FURO;
						}
					}
				} else if (faixa == Faixa.BERMA && (marcas & BOCA_M) == 0 && nicho(tu, s, p.lado())) {
					marcas |= NICHO;
				}
			}
			boolean caido = false;
			if (ponte) {
				Ponte pt = o.ponte(s);
				if (pt != null) {
					marcas |= this.marcasDaPonte(pt, s, a, x, z);
					caido = (marcas & (CAIDO | PARTIDO)) != 0;
					if (obra == Obra.VIADUTO && faixa == Faixa.BERMA) {
						// o guarda-corpo de grade emenda ao longo da via: o eixo do mundo mais perto dela
						extra = Math.abs(p.dirX()) >= Math.abs(p.dirZ()) ? 0 : 1;
					}
					if (obra == Obra.TRELICA) {
						int u = Math.floorMod((pt.eixo() == 0 ? x : z) - pt.inicio(), WARREN);
						extra = faixa == Faixa.BERMA ? u + WARREN * pt.eixo() : pt.eixo();
						if ((faixa == Faixa.COROA || faixa == Faixa.OMBRO)
								&& (s - pt.s0() < 1 || pt.s1() - s < 1 || Math.floorMod((int) Math.floor(s - pt.s0()), PORTICO) == 0)) {
							marcas |= PORTICO_M;
						}
					}
				}
			}

			if (caido && doDono) {
				// o dono do vão que caiu: sem a via (o Trilhos põe o entulho no chão de baixo)
				forma = -1;
				estado = Estado.INTEIRA;
				rumo = -1;
				rampa = 0;
				topo = GeometriaDoTrilho.topoDaVizinha(tVia);
				cantos = -1;
			}
			double cobre = 0;
			double sorte = 1;
			if ((obra == Obra.LEITO || obra == Obra.PATIO) && faixa != Faixa.TALUDE && cruza == Cruza.NADA) {
				cobre = o.cobre(s);
				sorte = o.sorteDaCobertura(s);
			}
			return new Coluna(x, z, t.semente(), t.papel(), s, p.lado(), faixa, obra, cruza, topo, tVia, forma, estado, o.madeira(), rumo, marcas,
					extra, cobre, sorte, rampa, cantos);
		}

		/**
		 * O topo do lastro (px) mais baixo dos donos (de qualquer trilho) cujo passo encosta na coluna, na coroa e no ombro
		 * deles: o mínimo das duas bordas de cada um (a laje dele cobre a coluna com o topo acima disso); sem nenhum, 'senao'.
		 */
		private int menorS(int x, int z, int senao) {
			int menor = Integer.MAX_VALUE;
			for (int dx = -MARGEM; dx <= MARGEM; dx++) {
				for (int dz = -MARGEM; dz <= MARGEM; dz++) {
					Dono e = this.donos.get(Desenho.chave(x + dx, z + dz));
					if (e == null) {
						continue;
					}
					int k = this.indice.getOrDefault(e.trilho(), -1);
					Posicao q = k < 0 ? null : this.pos[k];
					if (q == null || this.obras[k] == null || Math.abs(q.lado()) > OMBRO) {
						continue;
					}
					double r = 0.5 * (Math.abs(q.dirX()) + Math.abs(q.dirZ()));
					if (Math.abs(e.estacao() - q.estacao()) < passo(e.direcao()) / 2 + r - 1e-6) {
						int[] b = this.obras[k].bordasDoDono(e, FormaDoDono.forma(e));
						menor = Math.min(menor, Math.min(b[0], b[1]));
					}
				}
			}
			return menor == Integer.MAX_VALUE ? senao : menor;
		}

		/** As marcas da coluna na ponte: o pilar, o capitel, o encontro, o guarda-corpo de grade, o vão caído e o pilar partido. */
		private int marcasDaPonte(Ponte pt, double s, double a, int x, int z) {
			int m = pt.grade() ? GRADE : 0;
			double[] ap = pt.apoios();
			for (int k = 1; k + 1 < ap.length; k++) {
				double ds = Math.abs(s - ap[k]);
				if (pt.trelica() || pt.martelo()) {
					if (ds <= 1 && a <= PILAR) {
						m |= PILAR_M;
					} else if (ds <= 1 && a <= CAPITEL && !pt.trelica()) {
						m |= CAPITEL_M;
					}
				} else if (ds <= 0.6 && Math.abs(a - PILAR_DUPLO) <= 0.6) {
					m |= PILAR_M;
				}
			}
			if ((s - pt.s0() <= 1 || pt.s1() - s <= 1) && a <= BERMA) {
				m |= ENCONTRO;
			}
			int v = pt.vao(s);
			if (v >= 0) {
				for (int k : new int[] {v - 1, v, v + 1}) {
					if (k < 0 || k >= pt.caidos().length || !pt.caidos()[k]) {
						continue;
					}
					double de = ap[k];
					double ate = ap[k + 1];
					if (s > de + 1 && s < ate - 1) {
						m |= CAIDO;
					} else if (k > 0 && s > de && s <= de + 1 || k + 2 < ap.length && s >= ate - 1 && s < ate) {
						// a fileira do pilar do lado do vão que caiu: o topo partido, o vergalhão para cima
						m |= PARTIDO;
					}
				}
			}
			return m;
		}

		/** Os trilhos soltos dos pedaços arrancados que caem no chunk, na berma do trilho dono dela. */
		List<Solto> soltos(Map<Long, Coluna> porChave) {
			List<Solto> saida = new ArrayList<>();
			for (int i = 0; i < this.trilhos.size(); i++) {
				ObrasDoTrilho o = this.obras[i];
				if (o == null) {
					continue;
				}
				Trilho t = this.trilhos.get(i);
				for (Arrancado a : o.arrancados()) {
					for (int k = 0; k < a.soltos(); k++) {
						double s = a.s0() + 2 + 2.5 * k;
						if (s > t.trecho().comprimento() || o.inteiro(s)) {
							continue;
						}
						double[] p = Povoados.pontoNaEstacao(t.trecho(), s);
						double[] dir = Povoados.direcaoNaEstacao(t.trecho(), s);
						double lado = a.ladoDosSoltos() * 3;
						int x = (int) Math.floor(p[0] - dir[1] * lado);
						int z = (int) Math.floor(p[1] + dir[0] * lado);
						if (x < this.x0 || x > this.x0 + 15 || z < this.z0 || z > this.z0 + 15) {
							continue;
						}
						Coluna c = porChave.get(Desenho.chave(x, z));
						if (c == null || c.trilho() != t.semente() || c.faixa() != Faixa.BERMA || c.cruza() != Cruza.NADA
								|| c.obra() != Obra.LEITO && c.obra() != Obra.PATIO) {
							continue;
						}
						int rumo = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dir[1], dir[0])) / 22.5) + ((k & 1) == 1 ? 8 : 0), 16);
						saida.add(new Solto(x, z, rumo, o.erguido(a, k)));
					}
				}
			}
			return List.copyOf(saida);
		}
	}

	/**
	 * O 'extra' da coluna PISTA: 4·⌊asfalto⌋ + 2·(é o acostamento) + (o greide pede meio bloco). No acostamento a Estrada
	 * não põe laje, e o chão dele (a areia do deserto) não é a cobertura da pista: o trilho embutido sempre aparece.
	 */
	public static int naPista(Rodovia r) {
		int h = (int) Math.floor(r.altura());
		boolean meio = r.altura() - h >= 0.5;
		boolean acostamento = Math.abs(r.lado()) >= r.trecho().via().meiaPista;
		return 4 * h + (acostamento ? 2 : 0) + (meio ? 1 : 0);
	}

	/** O estado da via no dono pela passagem cortada (a da rodovia e a do outro trilho) e pelo pedaço arrancado. */
	static Estado estadoDaVia(ObrasDoTrilho o, double s) {
		Estado e = Estado.INTEIRA;
		for (Zona z : o.zonas()) {
			if (z.tipo() != Tipo.CORTADA) {
				continue;
			}
			double fora = Math.abs(s - z.sTrilho()) - z.zona();
			if (z.deTrilho() ? fora <= 0 : fora <= CORTADA_SO_LASTRO) {
				return Estado.SO_LASTRO;
			}
			if (!z.deTrilho() && fora <= CORTADA_DORMENTES) {
				e = Estado.SO_DORMENTES;
			}
		}
		if (e != Estado.INTEIRA) {
			return e;
		}
		Arrancado a = o.arrancado(s);
		if (a != null) {
			return a.soDormentes() ? Estado.SO_DORMENTES : Estado.SO_LASTRO;
		}
		return Estado.INTEIRA;
	}

	/**
	 * A estação fica na zona cortada por outro trilho, de mais prioridade (a CORTADA de trilho: ali este fica só com o lastro)?
	 * Ali o dono não fica (as camadas, como antes do lastro contínuo): a laje dele passa 1,6 bloco para os lados e cobriria o
	 * trilho do outro, que cruza em outra altura. Nenhuma nos mundos medidos (08/10/2026).
	 */
	static boolean naCortadaDeTrilho(ObrasDoTrilho o, double s) {
		for (Zona z : o.zonas()) {
			if (z.tipo() == Tipo.CORTADA && z.deTrilho() && z.contem(s)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A BEIRA DA RODOVIA na passagem cortada (⛑ 08/10/2026, a revisão do lastro contínuo): a laje do dono 'd' (na estação s)
	 * cobriria uma coluna da faixa ou do talude da rodovia de uma zona CORTADA (|lado| < borda + Estrada.TALUDE, onde a cortada
	 * não põe nada)? A laje passa até 1,6 bloco para os lados e meio passo para a frente (GeometriaDoTrilho.colunasDaLaje), e a
	 * coluna do dono pode ficar fora do talude com a laje dentro: quanto mais oblíquo o cruzamento, mais donos (no cenário do
	 * LastroContinuoTest a 12°, 19 donos com a laje sobre 28 colunas; a revisão mediu até 1,95 bloco talude adentro, cerca de um
	 * bloco acima do chão dele). Ali o dono do só o lastro fica sem o bloco, com as camadas, como antes do lastro contínuo (o
	 * degrau de antes sobra na beira: 2 px de camada a camada, 1 a 3 px da laje para as camadas). A conta é a da coluna da
	 * rodovia (Povoados.posicao, como as colunas da Estrada), pela rodovia da própria zona (outraVia).
	 */
	public static boolean lajeNaRodovia(ObrasDoTrilho o, double s, Dono d) {
		List<Zona> zonas = o.zonas();
		int[][] laje = null;
		for (int k = 0; k < zonas.size(); k++) {
			Zona z = zonas.get(k);
			// o só o lastro da cortada vai até CORTADA_SO_LASTRO além da zona; mais 2 de folga (a estação da coluna e a do passo)
			if (z.tipo() != Tipo.CORTADA || z.deTrilho() || Math.abs(s - z.sTrilho()) > z.zona() + CORTADA_SO_LASTRO + 2) {
				continue;
			}
			Trecho r = o.outraVia(k);
			double alcance = r.via().borda + Estrada.TALUDE;
			laje = laje == null ? GeometriaDoTrilho.colunasDaLaje(FormaDoDono.forma(d)) : laje;
			for (int[] c : laje) {
				double x = d.x() + c[0] + 0.5, zc = d.z() + c[1] + 0.5;
				int[] j = Povoados.indicesPerto(r, x, zc, x, zc, alcance + 1 + Povoados.PASSO);
				Posicao p = j == null ? null : Povoados.posicao(r, x, zc, j[0], j[1]);
				if (p != null && Math.abs(p.lado()) < alcance) {
					return true;
				}
			}
		}
		return false;
	}

	/** O túnel cuja boca fica a até 1 bloco da estação (dos dois lados dela), ou null. */
	static Tunel bocaPerto(ObrasDoTrilho o, double s) {
		for (Tunel t : o.tuneis()) {
			if (Math.abs(s - t.s0()) <= 1 || Math.abs(s - t.s1()) <= 1) {
				return t;
			}
		}
		return null;
	}

	/** O nicho do túnel fica nesta coluna da parede? (a cada 'nicho' blocos, alternando o lado) */
	static boolean nicho(Tunel tu, double s, double lado) {
		int k = 0;
		for (double sn = tu.primeiroNicho(); sn < tu.s1() - 4; sn += tu.nicho(), k++) {
			if (Math.abs(s - sn) < 0.5 && Math.signum(lado) == ((k & 1) == 0 ? 1 : -1)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O monte de entulho do túnel na estação: {altura (blocos a partir de Y, até 'teto': os blocos de Y até debaixo do teto
	 * da faixa), 1 se é o meio do desabamento (o buraco no teto)}. A boca entulhada: um monte a 45° apoiado no piso, cheio
	 * até o teto na boca; o desabamento: um monte em triângulo, de 2 a 4 de altura no meio.
	 */
	static double[] monte(Tunel tu, double s, int teto) {
		double h = 0;
		double meio = 0;
		if (tu.entulhoA() > 0 && s >= tu.s0() && s <= tu.s0() + tu.entulhoA()) {
			h = Math.max(h, Math.min(teto, Math.ceil(tu.s0() + tu.entulhoA() - s)));
		}
		if (tu.entulhoB() > 0 && s <= tu.s1() && s >= tu.s1() - tu.entulhoB()) {
			h = Math.max(h, Math.min(teto, Math.ceil(s - (tu.s1() - tu.entulhoB()))));
		}
		for (double[] d : tu.desabamentos()) {
			if (s < d[0] || s > d[1]) {
				continue;
			}
			double c = (d[0] + d[1]) / 2;
			double hd = Math.round(d[2] * (1 - Math.abs(s - c) / ((d[1] - d[0]) / 2)));
			if (hd >= d[2] - 0.5) {
				meio = 1;
			}
			h = Math.max(h, Math.min(teto, hd));
		}
		return new double[] {h, meio};
	}
}
