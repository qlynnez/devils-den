package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Arrancado;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Classe;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Desabamento;
import com.devilsden.ruinas.cidade.PlantaDoMetro.EstadoDaCobertura;
import com.devilsden.ruinas.cidade.PlantaDoMetro.EstadoDoTotem;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.cidade.PlantaDoMetro.TipoDeDesabamento;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O PLANO DO METRÔ num chunk (M4A1c): o que cada coluna recebe, pela conta (PlantaDoMetro), sem nada do Minecraft. Quem
 * escreve é o ObrasDoMetro. Cada coluna é uma lista de FAIXAS (de y0 a y1, um material e uma variante), em três camadas,
 * nesta ordem:
 * 1. as CASCAS: o concreto da vala, as aduelas dos tubos, o azulejo, as lajes, as paredes das escadas;
 * 2. os VÃOS: o ar do túnel, das estações e das escadas. O vão vence a casca: é assim que a escada fura a parede da
 *    estação, a baldeação fura o teto da funda e o afundamento abre a pista;
 * 3. as PEÇAS: o lastro, a via (o bloco dono da ferrovia, com a bitola larga), as plataformas, os degraus, as luminárias,
 *    as placas, o entulho.
 * Os elementos vêm em ordem fixa (as linhas, as baldeações, os acessos, o estrago), e cada coluna é conta pura da fileira
 * s e do lado l: o plano de um chunk é o mesmo, seja qual for o chunk gerado antes.
 *
 * As seções (l é o lado a partir do eixo da avenida; Y o bloco do topo do lastro, T em px):
 * - RASA, túnel (|l| ≤ 5): a laje de fundo em Y − 2; as vias com o eixo em ±2 (a coroa de 3 colunas da ferrovia, o lastro
 *   em Y − 1); a passarela em ±4, na altura do piso do vagão; as paredes em ±5; o ar de Y a Y + 5; o teto de Y + 6 a Y + 7,
 *   com a mísula (a escada de cabeça para baixo) em ±4 e os cabos (o poste deitado) em Y + 4.
 * - RASA, estação (|l| ≤ 8): as plataformas de lado (4 a 7, a borda amarela em 4), o azulejo da parede, a faixa da cor da
 *   linha, a placa do símbolo, os pilares no meio (ou as vigas no teto), as luminárias de teto, os bancos.
 * - FUNDA, túnel (|l| ≤ 7): os dois tubos em arco de aduelas, as vias em ±4, a parede do meio (com a passagem de emergência
 *   a cada 64), as passarelas em ±6.
 * - FUNDA, estação: a ilha (|l| ≤ 2), o salão até Y + 7 e o MEZANINO (o piso em Y + 10, o teto em Y + 14), com as duas
 *   escadas para a ilha, a bilheteria, as catracas e a placa grande. Na baldeação, sem mezanino, o teto em Y + 6.
 * ⚑ As medidas e as chances são proposta do agente (o estudo do metrô, seção 4).
 */
public final class PlanoDoMetro {
	/** O que vai na faixa (o ObrasDoMetro traduz em bloco do jogo; a variante diz o estado). */
	public enum Material {
		/** O ar. */
		AR,
		/** Tira tudo de y0 para cima (Estrada.limparAcima): a escada aberta para o céu, o buraco do afundamento. */
		LIMPAR_ACIMA,
		CONCRETO, CONCRETO_RACHADO,
		/** A aduela do tubo da funda: v = 1 rachada. */
		ADUELA,
		/** O azulejo da estação: v = cor (0 branco, 1 creme, 2 cinza) + 3 × rachado. */
		AZULEJO,
		/** O lastro da ferrovia em camadas: v = camadas (1 a 8). */
		LASTRO,
		/**
		 * O lastro inclinado da ferrovia (a beira da via, 08/10/2026: as vizinhas da coroa, a coluna do meio da rasa e a de dentro
		 * do tubo da funda): v = o nível (o canto mais baixo, 1 a 16 px) − 1 | o padrão dos cantos (CantosDoLastro) << 4. ⚑ A
		 * conta mora em {@link PlanoDoMetro#inclinado} e nos leitores dela (nivelDoInclinado, cantosDoInclinado).
		 */
		LASTRO_INCLINADO,
		/**
		 * O bloco dono da via (Trilho.estado, a via contínua): v = a ALTURA da reta (GeometriaDoTrilho.altura: o nível e a
		 * rampa, 0 a 79) | estado << 7 (0 inteiro, 1 só os dormentes, 2 só o lastro: o ordinal do Trilho.Estado) | madeira << 9
		 * | rumo z << 10. ⚑ A conta mora em {@link PlanoDoMetro#trilho} e nos leitores dela (alturaDoTrilho, estadoDoTrilho,
		 * madeiraDoTrilho, rumoZDoTrilho): ninguém desmonta o v à mão (desde o só o lastro, 08/10/2026, o estado tem 2 bits).
		 */
		TRILHO,
		/** O para-choque da ferrovia no fim da linha: v = rumo (0 a 7) | altura (0 a 7: o topo em 2 + 2a px) << 3 | madeira << 6. */
		PARA_CHOQUE,
		CALCADA,
		/** As lajes: v = 0 embaixo, 1 em cima, 2 dupla. */
		LAJE_DE_CALCADA, BORDA, LAJE_DE_CONCRETO, LAJE_DE_ENTULHO,
		/** A escada de concreto: v = frente (0 norte, 1 leste, 2 sul, 3 oeste) | de cabeça para baixo << 2. */
		ESCADA,
		/** O poste e a viga: v = eixo (0 x, 1 y, 2 z). */
		POSTE, VIGA,
		/** O poste caído no chão (o cano de 4 px rente ao chão; as juntas em toda parte, 07/10/2026): v = eixo (0 x, 2 z). */
		POSTE_CAIDO,
		/** A peça do poste (o PecaDoPoste: o pé do totem caído, arrancado com a chapa da base): v = forma (JuntasDoPoste.Forma) × 4 + rumo. */
		PECA_DO_POSTE,
		LUMINARIA,
		/** A luminária de teto: v = eixo z (0/1) | estado << 1 (0 inteira, 1 pendurada, 2 caída). */
		LUMINARIA_DE_TETO,
		/** O painel da cor: v = 0 vermelho, 1 azul, 2 verde, 3 amarelo. */
		PAINEL,
		/** A placa do metrô (o símbolo): v = frente. */
		PLACA,
		/** Os painéis (a grade, os vidros): v = 0 ao longo de x, 1 ao longo de z. */
		GRADE, VIDRO_SUJO, VIDRO_QUEBRADO,
		ENTULHO, VERGALHAO, CHAPA,
		/** O aterro do bioma (a caverna debaixo da laje). */
		ATERRO,
		/** A cobertura do bioma (a areia nos degraus), só nos pisos de areia e de cascalho. */
		COBERTURA,
		/**
		 * A decoração parte 3 (a frente 1R, 18/10/2026; ⚑ proposta do agente), no fim: o PAINEL DE ANÚNCIO na casca da parede (v = a peça | a
		 * imagem << 3 | o estado << 7 | a frente << 10), a FAIXA DO MAPA na casca (v = a cor | o trecho << 2 | a marca << 4 | o estado << 7 |
		 * a frente << 10), o NÚMERO pintado na frente da parede (v = o algarismo | amarelo << 4 | o estado << 5 | a frente << 7) e o ORELHÃO
		 * do mezanino (v = o estado | a cor << 3 | a concha de cima << 5 | a frente << 6). O nome do plano era PAINEL: já é o painel da cor
		 * (a faixa), e o do anúncio virou ANUNCIO.
		 */
		ANUNCIO, MAPA, NUMERO, ORELHAO,
		/**
		 * A frente 2R da decoração parte 3 (a onda 2, 30/10/2026; ⚑ proposta do agente), no fim: a CATRACA no lugar da grade da linha de
		 * catracas (v = o estado | a frente << 3), o PORTÃO DE SERVIÇO na ponta da linha (v = o estado | a frente << 3), a MÁQUINA DE BILHETES
		 * (v = o estado | a cor da linha << 3 | o cima << 5 | a frente << 6), o GUICHÊ no lugar do vidro da bilheteria (v = o estado | o cima
		 * << 2 | a frente << 3) e o PORTÃO SANFONADO na passagem do acesso (v = o estado | a parte << 3 | a linha << 5 | a cor << 7 | a frente
		 * << 9).
		 */
		CATRACA, PORTAO_DE_SERVICO, MAQUINA, GUICHE, SANFONADO
	}

	public record Faixa(int y0, int y1, Material material, int v) {
	}

	/** Uma coluna do chunk: as faixas na ordem de escrita e o fundo (o y mais baixo das cascas, para a caverna debaixo). */
	public record Coluna(int x, int z, List<Faixa> faixas, int fundo) {
	}

	public record Plano(List<Coluna> colunas) {
		public boolean vazio() {
			return this.colunas.isEmpty();
		}
	}

	static final int CASCA = 0;
	static final int VAO = 1;
	static final int PECA = 2;
	/** A cada quantas fileiras: as luminárias do túnel, a passagem de emergência da funda, as placas e os pilares da estação. */
	static final int LUZ_DO_TUNEL = 16;
	static final int EMERGENCIA = 64;
	static final int PLACA_CADA = 12;
	static final int PILAR_CADA = 8;

	/** O estado do TRILHO na variante (o ordinal do Trilho.Estado): inteiro, só os dormentes, só o lastro (08/10/2026). */
	public static final int TRILHO_INTEIRO = 0;
	public static final int SO_DORMENTES = 1;
	public static final int SO_LASTRO = 2;

	private PlanoDoMetro() {
	}

	/** ⚑ A variante do TRILHO (Material.TRILHO): a ALTURA da reta, o estado (TRILHO_INTEIRO, SO_DORMENTES, SO_LASTRO), a madeira e o rumo z. */
	public static int trilho(int altura, int estado, boolean madeira, boolean rumoZ) {
		return altura | estado << 7 | (madeira ? 1 : 0) << 9 | (rumoZ ? 1 : 0) << 10;
	}

	/** A ALTURA da reta (GeometriaDoTrilho.altura) da variante do TRILHO. */
	public static int alturaDoTrilho(int v) {
		return v & 127;
	}

	/** O estado (TRILHO_INTEIRO, SO_DORMENTES, SO_LASTRO) da variante do TRILHO. */
	public static int estadoDoTrilho(int v) {
		return v >> 7 & 3;
	}

	public static boolean madeiraDoTrilho(int v) {
		return (v >> 9 & 1) == 1;
	}

	public static boolean rumoZDoTrilho(int v) {
		return (v >> 10 & 1) == 1;
	}

	/** ⚑ A variante do LASTRO_INCLINADO: o nível (o canto mais baixo, 1 a 16 px acima do pé do bloco) e o padrão dos cantos. */
	public static int inclinado(int nivel, int cantos) {
		return nivel - CantosDoLastro.NIVEL_DE | cantos << 4;
	}

	/** O nível (o canto mais baixo, px acima do pé do bloco) da variante do LASTRO_INCLINADO. */
	public static int nivelDoInclinado(int v) {
		return (v & 15) + CantosDoLastro.NIVEL_DE;
	}

	/** O padrão dos cantos (CantosDoLastro) da variante do LASTRO_INCLINADO. */
	public static int cantosDoInclinado(int v) {
		return v >> 4;
	}

	/** Quanto (px) o topo do bloco dono fica acima do lastro, pelo estado: o trilho (3), o dormente (1) ou nada (só o lastro). */
	public static double acimaDoLastro(int estado) {
		return estado == TRILHO_INTEIRO ? GeometriaDoTrilho.TOPO_DO_TRILHO : estado == SO_DORMENTES ? GeometriaDoTrilho.DORMENTE_ALTO : 0;
	}

	// ---------------------------------------------------------------------------------------------- a obra
	/** As três listas de cada coluna da obra: o chunk (de x0, z0 a x0 + 15, z0 + 15) ou, no teste, um retângulo maior. */
	private static final class Obra {
		final int x0;
		final int z0;
		final int x1;
		final int z1;
		final int largura;
		final List<Faixa>[][] listas;
		final int[] fundo;

		@SuppressWarnings("unchecked")
		Obra(int x0, int z0, int x1, int z1) {
			this.x0 = x0;
			this.z0 = z0;
			this.x1 = x1;
			this.z1 = z1;
			this.largura = x1 - x0 + 1;
			int n = this.largura * (z1 - z0 + 1);
			this.listas = new List[3][n];
			this.fundo = new int[n];
			java.util.Arrays.fill(this.fundo, Integer.MAX_VALUE);
		}

		void por(int camada, int x, int z, int y0, int y1, Material m, int v) {
			if (y1 < y0 || x < this.x0 || x > this.x1 || z < this.z0 || z > this.z1) {
				return;
			}
			int i = (z - this.z0) * this.largura + (x - this.x0);
			if (this.listas[camada][i] == null) {
				this.listas[camada][i] = new ArrayList<>(8);
			}
			this.listas[camada][i].add(new Faixa(y0, y1, m, v));
			if (camada == CASCA) {
				this.fundo[i] = Math.min(this.fundo[i], y0);
			}
		}

		Plano plano() {
			List<Coluna> colunas = new ArrayList<>();
			for (int i = 0; i < this.fundo.length; i++) {
				List<Faixa> todas = null;
				for (int c = 0; c < 3; c++) {
					if (this.listas[c][i] != null) {
						if (todas == null) {
							todas = new ArrayList<>();
						}
						todas.addAll(this.listas[c][i]);
					}
				}
				if (todas != null) {
					colunas.add(new Coluna(this.x0 + i % this.largura, this.z0 + i / this.largura, List.copyOf(todas), this.fundo[i]));
				}
			}
			return new Plano(List.copyOf(colunas));
		}
	}

	/** A obra vista de uma linha: (s, l) da linha para (x, z) do mundo, e as direções. */
	private record Ref(Obra o, PlantaDoMetro m, Linha l) {
		void casca(int s, int lado, int y0, int y1, Material mat, int v) {
			this.o.por(CASCA, this.l.x(s, lado), this.l.z(s, lado), y0, y1, mat, v);
		}

		void vao(int s, int lado, int y0, int y1) {
			this.o.por(VAO, this.l.x(s, lado), this.l.z(s, lado), y0, y1, Material.AR, 0);
		}

		void peca(int s, int lado, int y0, int y1, Material mat, int v) {
			this.o.por(PECA, this.l.x(s, lado), this.l.z(s, lado), y0, y1, mat, v);
		}

		void peca(int s, int lado, int y, Material mat, int v) {
			this.peca(s, lado, y, y, mat, v);
		}

		/** A frente (0 norte, 1 leste, 2 sul, 3 oeste) do passo (ds ao longo da linha, dl de lado). */
		int frente(int ds, int dl) {
			int dx = this.l.norteSul() ? dl : ds;
			int dz = this.l.norteSul() ? ds : dl;
			return Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? 1 : 3) : (dz > 0 ? 2 : 0);
		}

		/** O eixo (do poste, da viga) ao longo da linha e de través. */
		int eixoAoLongo() {
			return this.l.norteSul() ? 2 : 0;
		}

		int eixoDeTraves() {
			return this.l.norteSul() ? 0 : 2;
		}

		/** O painel (a grade) que corre ao longo da linha, e o de través. */
		int painelAoLongo() {
			return this.l.norteSul() ? 1 : 0;
		}

		int painelDeTraves() {
			return this.l.norteSul() ? 0 : 1;
		}

		int x(int s, int lado) {
			return this.l.x(s, lado);
		}

		int z(int s, int lado) {
			return this.l.z(s, lado);
		}

		/** O ruído da cidade na coluna (s, lado). */
		double ruido(int s, int lado, double escala, long canal) {
			return this.m.ruido(this.x(s, lado), this.z(s, lado), escala, canal);
		}

		/** O dado da cidade na coluna (s, lado) e no y. */
		double dado(int s, int lado, int y, long canal) {
			return this.m.dado(this.m.semente() ^ (this.x(s, lado) * 0x632BE59BD9B4E019L + y * 0x9E3779B97F4A7C15L), this.z(s, lado), canal);
		}
	}

	// ----------------------------------------------------------------------------------------- a entrada
	/** O plano do metrô no chunk de canto (x0, z0). */
	public static Plano doChunk(PlantaDoMetro m, int x0, int z0) {
		return doRetangulo(m, x0, z0, x0 + 15, z0 + 15);
	}

	/**
	 * O plano do metrô num retângulo qualquer (de x0, z0 a x1, z1). O jogo só pede o do chunk; o retângulo grande (a cidade
	 * inteira de uma vez) é a referência do PlanoDoMetroTest: cada coluna feita pelo próprio chunk tem de ser igual à dele,
	 * seja onde for a divisa dos chunks.
	 */
	static Plano doRetangulo(PlantaDoMetro m, int x0, int z0, int x1, int z1) {
		Obra o = new Obra(x0, z0, x1, z1);
		if (m == null || !m.encosta(x0, z0, x1, z1)) {
			return o.plano();
		}
		for (Linha l : m.linhas()) {
			secoes(new Ref(o, m, l));
		}
		for (Estacao e : m.estacoes()) {
			if (e.baldeacao() && m.linhas().get(e.linha()).classe() == Classe.FUNDA) {
				baldeacao(o, m, e);
			}
		}
		for (Acesso a : m.acessos()) {
			acesso(new Ref(o, m, m.linhas().get(a.linha())), a);
		}
		for (Desabamento d : m.desabamentos()) {
			desabamento(new Ref(o, m, m.linhas().get(d.linha())), d);
		}
		for (Estacao e : m.estacoes()) {
			if (e.pontaCaida() != 0) {
				pontaCaida(new Ref(o, m, m.linhas().get(e.linha())), e);
			}
		}
		return o.plano();
	}

	/** As fileiras (de sa a sb) e os lados (de la a lb) da linha que caem na obra (o chunk), ou null. {s0, s1, l0, l1}. */
	private static int[] noChunk(Ref r, int sa, int sb, int la, int lb) {
		Linha l = r.l();
		Obra o = r.o();
		int s0;
		int s1;
		int l0;
		int l1;
		if (l.norteSul()) {
			s0 = Math.max(sa, o.z0 - l.base());
			s1 = Math.min(sb, o.z1 - l.base());
			l0 = Math.max(la, o.x0 - l.eixo());
			l1 = Math.min(lb, o.x1 - l.eixo());
		} else {
			s0 = Math.max(sa, o.x0 - l.base());
			s1 = Math.min(sb, o.x1 - l.base());
			l0 = Math.max(la, o.z0 - l.eixo());
			l1 = Math.min(lb, o.z1 - l.eixo());
		}
		return s0 > s1 || l0 > l1 ? null : new int[] {s0, s1, l0, l1};
	}

	// --------------------------------------------------------------------------------------- as seções
	private static void secoes(Ref r) {
		Linha l = r.l();
		int[] f = noChunk(r, l.de() - 1, l.ate() + 1, -8, 8);
		if (f == null) {
			return;
		}
		for (int s = f[0]; s <= f[1]; s++) {
			Estacao e = r.m().estacaoEm(l.numero(), s);
			for (int lado = f[2]; lado <= f[3]; lado++) {
				if (e == null) {
					if (l.classe() == Classe.RASA) {
						rasaTunel(r, s, lado, l.topoEm(s));
					} else {
						fundaTunel(r, s, lado, l.topoEm(s));
					}
				} else if (l.classe() == Classe.RASA) {
					rasaEstacao(r, e, s, lado);
				} else if (e.baldeacao()) {
					fundaBaldeacao(r, e, s, lado);
				} else {
					fundaEstacao(r, e, s, lado);
				}
			}
		}
	}

	/** O piso de yBase até o topo P (de meio em meio bloco): os blocos cheios e, no meio bloco, a laje de baixo. */
	private static void piso(Ref r, int s, int lado, int yBase, double p, Material cheio, Material topo, int vTopo, Material laje, int vLaje) {
		int f = (int) Math.floor(p + 1e-9);
		if (p - f >= 0.5 - 1e-9) {
			r.peca(s, lado, yBase, f - 1, cheio, 0);
			r.peca(s, lado, f, laje, vLaje);
		} else {
			r.peca(s, lado, yBase, f - 2, cheio, 0);
			r.peca(s, lado, f - 1, topo, vTopo);
		}
	}

	/** O piso da passarela: a altura do piso do vagão (a cota mais 1,5), de meio em meio bloco para baixo. */
	private static double pisoDaPassarela(int topo) {
		return Math.floor((topo / 16.0 + 1.5) * 2) / 2;
	}

	/**
	 * A via na coluna a d colunas do eixo dela (d de −1 a 1; o dono em 0; d = 9 é a coluna de lastro fora da coroa, a do
	 * meio da rasa e a de dentro do tubo da funda, que fica como as vizinhas), pela via contínua (as bordas da fileira em px
	 * inteiros, Linha.bordaAntes e bordaDepois): o dono (o trilho, ou o para-choque na ponta) no bloco da linha da borda mais
	 * baixa (GeometriaDoTrilho.linhaDoDono), com o nível e a rampa, em cima do lastro cheio; as vizinhas no lastro inclinado
	 * (a beira da via, 08/10/2026), em cima do lastro cheio: os cantos de cada borda a PlanoDaFerrovia.canto dela (2 px abaixo),
	 * o mesmo plano da laje, sem o degrau de 2 em 2 px de antes (as camadas, 1 ou 2 px abaixo da borda mais baixa). O trilho arrancado deixa os
	 * dormentes, ou só o lastro: desde o lastro contínuo (08/10/2026) o dono fica também ali, só com a laje (o estado
	 * so_lastro), sem o degrau das camadas de 2 em 2 px (a rampa do metrô sobe 2 px por fileira: antes, um degrau a cada
	 * fileira do pedaço arrancado). 'topo' (o meio da fileira) fica para as cascas.
	 */
	private static void via(Ref r, int s, int lado, int d, int topo) {
		Linha l = r.l();
		int entrada = l.bordaAntes(s);
		int saida = l.bordaDepois(s);
		int menor = Math.min(entrada, saida);
		Arrancado a = d == 0 ? r.m().arrancadoEm(l.numero(), s) : null;
		boolean ponta = s == l.de() || s == l.ate();
		if (d != 0) {
			// a beira da via (08/10/2026): os dois cantos de cada borda da fileira (a de trás no x ou no z menor) a 2 px dela; a
			// fileira vizinha divide a borda, e o lastro sobe sem degrau junto da laje (a rampa do metrô: 2 px por fileira)
			int antes = PlanoDaFerrovia.canto(PlanoDaFerrovia.Faixa.COROA, entrada), depois = PlanoDaFerrovia.canto(PlanoDaFerrovia.Faixa.COROA, saida);
			int[] k = CantosDoLastro.aparados(l.norteSul() ? new int[] {antes, antes, depois, depois} : new int[] {antes, depois, depois, antes});
			int baixo = Math.min(Math.min(k[0], k[1]), Math.min(k[2], k[3]));
			int y = CantosDoLastro.linha(baixo);
			r.peca(s, lado, y - 1, Material.LASTRO, 8);
			r.peca(s, lado, y, Material.LASTRO_INCLINADO, inclinado(CantosDoLastro.nivel(baixo), CantosDoLastro.padraoDe(k)));
			return;
		}
		int madeira = l.madeira() ? 1 : 0;
		if (ponta) {
			// a ponta é plana, de 2 em 2 px (PlantaDoMetro.greideLinear): o para-choque
			int t = GeometriaDoTrilho.CAMADA * Math.floorDiv(menor, GeometriaDoTrilho.CAMADA);
			int y = GeometriaDoTrilho.linhaDoDono(t);
			int altura = Math.max(0, Math.min(GeometriaDoTrilho.ALTURAS_DO_PARA_CHOQUE - 1,
					(GeometriaDoTrilho.nivelDoDono(t) - GeometriaDoTrilho.NIVEL_DO_DONO_DE) / GeometriaDoTrilho.CAMADA));
			int rumo = s == l.ate() ? (l.norteSul() ? 2 : 0) : (l.norteSul() ? 6 : 4);
			r.peca(s, lado, y - 1, Material.LASTRO, 8);
			r.peca(s, lado, y, Material.PARA_CHOQUE, rumo | altura << 3 | madeira << 6);
			return;
		}
		int y = GeometriaDoTrilho.linhaDoDono(menor);
		int rampa = Math.max(-GeometriaDoTrilho.RAMPA_DA_RETA, Math.min(GeometriaDoTrilho.RAMPA_DA_RETA, saida - entrada));
		int altura = GeometriaDoTrilho.altura(false, GeometriaDoTrilho.nivelDoDono(menor), rampa);
		int estado = a == null ? TRILHO_INTEIRO : a.soLastro() ? SO_LASTRO : SO_DORMENTES;
		r.peca(s, lado, y - 1, Material.LASTRO, 8);
		r.peca(s, lado, y, Material.TRILHO, trilho(altura, estado, madeira == 1, l.norteSul()));
	}

	/**
	 * Algum acesso desta linha passa pela coluna (s, lado): o lote, a passagem pela parede da estação ou a coluna da
	 * plataforma logo depois dela? Ali não vão o banco, a bilheteria, a luminária nem a viga do teto (ficariam no caminho).
	 */
	private static boolean noAcesso(Ref r, int s, int lado) {
		for (Acesso a : r.m().acessos()) {
			if (a.linha() != r.l().numero()) {
				continue;
			}
			int u = (s - a.s0()) * a.sentido();
			int j = lado * a.lado() - a.ladoDe();
			if (u >= 0 && u < a.comprimento() && j >= -2 && j < PlantaDoMetro.LARGURA_DO_ACESSO) {
				return true;
			}
		}
		return false;
	}

	/** Quanto a cidade perdeu (de 0,3 a 0,7): as luminárias que faltam, os cabos arrancados. */
	private static double perda(Ref r) {
		return 0.3 + (0.65 - r.m().estado());
	}

	/** A luminária de teto na coluna, no y dado, pelo ruído: inteira, pendurada, caída no piso p (só no piso inteiro) ou sumida. */
	private static void luminariaDeTeto(Ref r, int s, int lado, int y, double piso) {
		double u = r.dado(s, lado, y, PlantaDoMetro.R_LUZ);
		double perda = perda(r);
		int eixoZ = r.l().norteSul() ? 1 : 0;
		if (u < perda * 0.5) {
			return;
		}
		if (u < perda * 0.75) {
			r.peca(s, lado, y, Material.LUMINARIA_DE_TETO, eixoZ | 1 << 1);
			return;
		}
		if (u < perda) {
			if (piso == Math.floor(piso)) {
				r.peca(s, lado, (int) piso, Material.LUMINARIA_DE_TETO, eixoZ | 2 << 1);
			}
			return;
		}
		r.peca(s, lado, y, Material.LUMINARIA_DE_TETO, eixoZ);
	}

	/** O teto rachado pelo ruído (as cascas de y0 a y1 trocadas por concreto rachado, onde o ruído é baixo). */
	private static void rachar(Ref r, int s, int lado, int y0, int y1, double limite) {
		for (int y = y0; y <= y1; y++) {
			if (r.dado(s, lado, y, PlantaDoMetro.R_RACHADO) < limite) {
				r.casca(s, lado, y, y, Material.CONCRETO_RACHADO, 0);
			}
		}
	}

	// ----------------------------------------------------------------------------------------------- a rasa
	private static void rasaTunel(Ref r, int s, int lado, int topo) {
		int a = Math.abs(lado);
		if (a > 5) {
			return;
		}
		Linha l = r.l();
		int y = Math.floorDiv(topo, 16);
		r.casca(s, lado, y - 2, y + 7, Material.CONCRETO, 0);
		if (s < l.de() || s > l.ate()) {
			return;   // a parede do fim da linha
		}
		rachar(r, s, lado, y + 6, y + 6, 0.25);
		if (a <= 4) {
			r.vao(s, lado, y, y + 5);
		}
		int sinal = lado >= 0 ? 1 : -1;
		if (a <= 3) {
			via(r, s, lado, a == 0 ? 9 : lado - 2 * sinal, topo);
		} else if (a == 4) {
			piso(r, s, lado, y, pisoDaPassarela(topo), Material.CONCRETO, Material.CONCRETO, 0, Material.LAJE_DE_CONCRETO, 0);
			r.peca(s, lado, y + 5, Material.ESCADA, r.frente(0, sinal) | 4);
			numeroDoTunel(r, s, lado, y + 3);
			if (r.ruido(s, lado, 8.0, PlantaDoMetro.R_CABOS) >= perda(r) * 0.6) {
				r.peca(s, lado, y + 4, Material.POSTE, r.eixoAoLongo());
			}
		}
		luzDoTunel(r, s, lado, 3, y + 5);
	}

	/** A luminária velha (a do poste) a cada LUZ_DO_TUNEL fileiras, alternando o lado (na coluna ±'coluna'), pendurada em y. */
	private static void luzDoTunel(Ref r, int s, int lado, int coluna, int y) {
		if (Math.floorMod(s, LUZ_DO_TUNEL) != LUZ_DO_TUNEL / 2) {
			return;
		}
		int qual = Math.floorMod(Math.floorDiv(s, LUZ_DO_TUNEL), 2) == 0 ? 1 : -1;
		if (lado == coluna * qual && r.dado(s, lado, y, PlantaDoMetro.R_LUZ) >= perda(r)) {
			r.peca(s, lado, y, Material.LUMINARIA, 0);
		}
	}

	/**
	 * O pilar do meio da estação rasa de pilares (o concreto de Y a Y + 5 na coluna 0, a cada PILAR_CADA fileiras: a mesma regra do
	 * rasaEstacao): a base 10 (PlantaDoMetro.chaoEm) o tira do lastro (o conserto do metrô, 30/10/2026).
	 */
	public static boolean pilarDoMeio(Estacao e, int ds, int lado) {
		return e.pilares() && lado == 0 && Math.floorMod(ds, PILAR_CADA) == PILAR_CADA / 2;
	}

	private static void rasaEstacao(Ref r, Estacao e, int s, int lado) {
		int a = Math.abs(lado);
		if (a > 8) {
			return;
		}
		int topo = e.topo();
		int y = Math.floorDiv(topo, 16);
		int ds = s - e.s();
		boolean dentro = Math.abs(ds) <= PlantaDoMetro.MEIA_CAIXA - 1;
		int sinal = lado >= 0 ? 1 : -1;
		double p = e.plataforma();
		r.casca(s, lado, y - 2, y + 7, Material.CONCRETO, 0);
		rachar(r, s, lado, y + 6, y + 6, 0.2);
		if (dentro && a == 8) {
			azulejo(r, s, lado, y + 2, y + 5);
			if (e.faixa() && r.ruido(s, lado, 5.0, PlantaDoMetro.R_FAIXA) > 0.18) {
				r.casca(s, lado, y + 4, y + 4, Material.PAINEL, r.l().cor());
			}
			if (Math.floorMod(ds, PLACA_CADA) == PLACA_CADA / 2) {
				r.casca(s, lado, y + 3, y + 3, Material.PLACA, r.frente(0, -sinal));
			}
			// a parte 3 (a frente 1R): os anúncios, a faixa do mapa e o número da estação
			parede3(r, e, s, lado, y + 2, y + 3, sinal * 7, false);
		}
		if (dentro && a == 7) {
			frente3(r, e, s, lado, y + 2, y + 3, false);
		}
		if (dentro ? a <= 7 : a <= 4) {
			r.vao(s, lado, y, y + 5);
		}
		if (a <= 3) {
			via(r, s, lado, a == 0 ? 9 : lado - 2 * sinal, topo);
		} else if (dentro && a <= 7) {
			piso(r, s, lado, y, p, Material.CONCRETO, a == 4 ? Material.BORDA : Material.CALCADA, a == 4 ? 2 : 0,
					a == 4 ? Material.BORDA : Material.LAJE_DE_CALCADA, 0);
		} else if (a == 4) {
			piso(r, s, lado, y, pisoDaPassarela(topo), Material.CONCRETO, Material.CONCRETO, 0, Material.LAJE_DE_CONCRETO, 0);
		}
		boolean livre = !dentro || a < 4 || !noAcesso(r, s, lado);
		if (dentro && Math.floorMod(ds, PILAR_CADA) == PILAR_CADA / 2) {
			if (e.pilares() && lado == 0) {
				r.peca(s, lado, y, y + 5, Material.CONCRETO, 0);
			} else if (!e.pilares() && a <= 7 && livre) {
				// a viga pendurada em Y + 5 por cima das plataformas e encaixada no teto (Y + 6) por cima das vias: o vão do
				// vagão fica livre até Y + 6 (⛑ 07/10/2026, a revisão: a viga inteira em Y + 5 batia no trem mais alto)
				r.peca(s, lado, a <= 3 ? y + 6 : y + 5, Material.VIGA, r.eixoDeTraves());
			}
		}
		if (!livre) {
			return;
		}
		// a luminária de teto a cada 4, menos na fileira da viga (ela tomava o lugar de um pedaço da viga)
		if (dentro && a == 5 && Math.floorMod(ds, 4) == 0 && (e.pilares() || Math.floorMod(ds, PILAR_CADA) != PILAR_CADA / 2)) {
			luminariaDeTeto(r, s, lado, y + 5, p);
		}
		if (dentro && a == 7 && e.bancos() && (Math.floorMod(ds, 12) == 2 || Math.floorMod(ds, 12) == 3)) {
			banco(r, s, lado, p, r.frente(0, sinal));
		}
		if (dentro && a >= 5 && a <= 7 && p == Math.floor(p) && r.dado(s, lado, y, PlantaDoMetro.R_ENTULHO) < 0.025) {
			r.peca(s, lado, (int) p, Material.LAJE_DE_ENTULHO, 0);
		}
	}

	// ------------------------------------------------------------------- a parede da parte 3 (a decoração parte 3, a frente 1R, 18/10/2026)
	/** Uma peça da parte 3 do metrô, no mundo (para o /dd cidade e as contas): o tipo (anuncio, mapa, numero, orelhao), o lugar, o rumo, a variante. */
	public record ItemDaParte3(String tipo, int x, int y, int z, int rumo, int v, int estacao) {
	}

	/**
	 * Todas as peças da parte 3 do metrô da cidade (a mesma conta do plano, sem pôr nada): o painel de anúncio (uma por painel, a peça de
	 * baixo à esquerda), cada ladrilho da faixa do mapa, cada número (o das plataformas e o dos túneis) e o orelhão do mezanino (o poste).
	 */
	public static List<ItemDaParte3> itensDaParte3(PlantaDoMetro m) {
		List<ItemDaParte3> l = new ArrayList<>();
		for (int k = 0; k < m.estacoes().size(); k++) {
			Estacao e = m.estacoes().get(k);
			Linha li = m.linhas().get(e.linha());
			Ref r = new Ref(null, m, li);
			boolean funda = li.classe() == Classe.FUNDA;
			int y = Math.floorDiv(e.topo(), 16);
			for (int ds = -(PlantaDoMetro.MEIA_CAIXA - 1); ds <= PlantaDoMetro.MEIA_CAIXA - 1; ds++) {
				int s = e.s() + ds;
				for (int sinal = -1; sinal <= 1; sinal += 2) {
					List<Item3> itens = new ArrayList<>(itens3(r, e, s, (funda ? 7 : 8) * sinal, y + 2, funda && !e.baldeacao() ? y + 4 : y + 3,
							(funda ? 6 : 7) * sinal, false));
					if (funda && !e.baldeacao()) {
						itens.addAll(itens3(r, e, s, 8 * sinal, y + 10, y + 12, 7 * sinal, true));
					}
					for (Item3 i : itens) {
						String tipo = switch (i.material()) {
							case ANUNCIO -> (i.v() & 7) == 0 ? "anuncio" : null;
							case MAPA -> "mapa";
							case NUMERO -> "numero";
							case ORELHAO -> (i.v() >> 5 & 1) == 0 ? "orelhao" : null;
							default -> null;
						};
						if (tipo != null) {
							int rumo = i.material() == Material.NUMERO ? i.v() >> 7 & 3 : i.material() == Material.ORELHAO ? i.v() >> 6 & 3 : i.v() >> 10 & 3;
							l.add(new ItemDaParte3(tipo, li.x(s, i.lado()), i.y(), li.z(s, i.lado()), rumo, i.v(), k));
						}
					}
				}
			}
		}
		for (Linha li : m.linhas()) {
			for (int s = li.de(); s <= li.ate(); s++) {
				if (Math.floorMod(s, 128) != 64 || m.estacaoEm(li.numero(), s) != null) {
					continue;
				}
				int a = li.classe() == Classe.RASA ? 4 : 6;
				for (int sinal = -1; sinal <= 1; sinal += 2) {
					int y = Math.floorDiv(li.topoEm(s), 16) + 3;
					l.add(new ItemDaParte3("numero", li.x(s, a * sinal), y, li.z(s, a * sinal), 0, li.numero() + 1, -1));
				}
			}
		}
		return l;
	}

	/** O sal da parte 3 no metrô (o da rua da parte 3: o plano-onda1, 2.4; os canais 2180 a 2199). */
	static final long SAL_DA_PARTE_3 = Sinalizacao.SAL_DA_RUA_3;
	/** Os canais (2180 a 2199): a faixa do mapa, os anúncios, a imagem, o estado, o número, o orelhão do mezanino. */
	static final int C_FAIXA_DO_MAPA = 2180, C_FAIXA_LONGA = 2181, C_FAIXA_ONDE = 2182, C_ESTADO_DO_MAPA = 2183, C_ANUNCIO = 2184,
			C_IMAGEM = 2185, C_ESTADO_DO_ANUNCIO = 2186, C_ESTADO_DO_NUMERO = 2187, C_ORELHAO = 2188, C_ESTADO_DO_ORELHAO = 2189;
	/** O começo (ds) de cada lugar de anúncio de 3 colunas na parede da caixa (entre as placas do metrô, em ds ≡ 6 mod 12). */
	static final int[] ANUNCIOS = {-23, -16, -11, -4, 1, 8, 13, 20};
	/** O começo dos três módulos inteiros (a faixa longa de 8 cobre P + 2 a P + 9: os dois anúncios e o meio). */
	static final int[] MODULOS = {-18, -6, 6};
	/** A chance de cada lugar de anúncio ter o painel (comum: o dono, "posters nas paredes"). ⚑ proposta do agente */
	static final double CHANCE_DO_ANUNCIO = 0.70;

	/** O dado da parte 3 do metrô: a semente da estação misturada com o sal próprio. */
	private static double d3(Ref r, long a, long b, long canal) {
		return r.m().dado(Povoados.mistura(a ^ SAL_DA_PARTE_3), b, canal);
	}

	/** O lugar (o começo em ds) da faixa do mapa na parede (do lado 'sinal', do mezanino ou da plataforma), e quantas colunas: {ds0, n}; null: sem. */
	private static int[] faixaDoMapa(Ref r, Estacao e, int sinal, boolean mezanino) {
		long k = sinal * 2 + (mezanino ? 1 : 0) + 8;
		if (d3(r, e.semente(), k, C_FAIXA_DO_MAPA) >= (mezanino ? 0.5 : 0.9)) {
			return null;
		}
		int modulo = MODULOS[(int) (d3(r, e.semente(), k, C_FAIXA_ONDE) * MODULOS.length)];
		if (mezanino) {
			modulo = MODULOS[1];
		}
		if (d3(r, e.semente(), k, C_FAIXA_LONGA) < 0.5) {
			return new int[] {modulo + 2, 8};
		}
		return new int[] {d3(r, e.semente(), k + 16, C_FAIXA_ONDE) < 0.5 ? modulo + 2 : modulo + 7, 3};
	}

	/** As colunas ds0 a ds0 + n − 1 da parede (do lado de 'lado') estão livres: nenhum acesso nem baldeação furando, nem a ponta que caiu? */
	private static boolean paredeLivre(Ref r, Estacao e, int ds0, int n, int lado, boolean mezanino) {
		if (ds0 < -(PlantaDoMetro.MEIA_CAIXA - 1) || ds0 + n - 1 > PlantaDoMetro.MEIA_CAIXA - 1) {
			return false;
		}
		if (mezanino && (ds0 < -15 || ds0 + n - 1 > 15)) {
			return false;
		}
		if (e.baldeacao() && ds0 <= 4 && ds0 + n - 1 >= -4) {
			return false;
		}
		if (e.pontaCaida() != 0) {
			int fundo = PlantaDoMetro.MEIA_CAIXA - 1 - e.pontaComprimento() - 2;
			if (e.pontaCaida() > 0 ? ds0 + n - 1 > fundo : ds0 < -fundo) {
				return false;
			}
		}
		for (int ds = ds0 - 1; ds <= ds0 + n; ds++) {
			if (noAcesso(r, e.s() + ds, lado)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * A PAREDE DA PARTE 3 na coluna (s, lado) da parede de azulejo da estação (a decoração parte 3, a frente 1R; os pedidos do dono: "posters
	 * nas paredes" e o mapa sem nenhuma letra; os números pintados, a resposta 1; ⚑ o resto é proposta do agente). Na casca, por cima do
	 * azulejo: os PAINÉIS DE ANÚNCIO de 3 × 2 (de yBaixo a yBaixo + 1) nos lugares entre as placas do metrô (70% de cada lugar), e a FAIXA DO
	 * MAPA da linha (em yBaixo + 1: a longa de 8 ou a curta de 3, numa parede de cada plataforma em 90%, no mezanino em 50%), feita da rede de
	 * verdade (as estações em ordem, as baldeações, o você está aqui). Na frente da parede (a coluna ladoDaFrente), o NÚMERO da estação pintado
	 * ao lado de cada placa do metrô (em yNumero; o número dela na linha, de 1 a 9). No mezanino, o ORELHÃO encostado na parede (metade dos
	 * mezaninos). Nenhum lugar onde um acesso, a baldeação ou a ponta caída fura ou cobre a parede: o painel sai inteiro ou não sai.
	 */
	private static void parede3(Ref r, Estacao e, int s, int lado, int yBaixo, int yNumero, int ladoDaFrente, boolean mezanino) {
		for (Item3 i : itens3(r, e, s, lado, yBaixo, yNumero, ladoDaFrente, mezanino)) {
			if (i.casca()) {
				r.casca(s, i.lado(), i.y(), i.y(), i.material(), i.v());
			}
		}
	}

	/**
	 * As peças da parte 3 NA FRENTE da parede (o número, o orelhão do mezanino), postas pela coluna da frente (a conta é a da parede do lado
	 * dela): cada coluna do plano só escreve nela mesma, e o plano não depende da divisa dos chunks.
	 */
	private static void frente3(Ref r, Estacao e, int s, int lado, int yBaixo, int yNumero, boolean mezanino) {
		int sinal = lado >= 0 ? 1 : -1;
		for (Item3 i : itens3(r, e, s, lado + sinal, yBaixo, yNumero, lado, mezanino)) {
			if (!i.casca() && i.lado() == lado) {
				r.peca(s, lado, i.y(), i.material(), i.v());
			}
		}
	}

	/** Uma peça da parede da parte 3: na casca (a parede) ou na frente dela (a peça), a coluna de lado, o y, o material e a variante. */
	private record Item3(boolean casca, int lado, int y, Material material, int v) {
	}

	/**
	 * A parte 3 põe algo na coluna (s) da parede do lado 'sinal' da estação (o anúncio, a faixa do mapa, o número ou o orelhão do mezanino)? A
	 * mesma conta do plano (a base 10: as paredes livres para a decoração, PlantaDoMetro.paredesEm).
	 */
	public static boolean ocupadaNaParte3(PlantaDoMetro m, Estacao e, int s, int sinal, boolean mezanino) {
		Linha l = m.linhas().get(e.linha());
		int lado = (mezanino || l.classe() == Classe.RASA ? 8 : 7) * sinal;
		return !itens3(new Ref(null, m, l), e, s, lado, 0, 1, lado - sinal, mezanino).isEmpty();
	}

	/** As peças da parede da parte 3 na coluna (s, lado): a conta de parede3, sem pôr nada. */
	private static List<Item3> itens3(Ref r, Estacao e, int s, int lado, int yBaixo, int yNumero, int ladoDaFrente, boolean mezanino) {
		List<Item3> itens = new ArrayList<>(2);
		if (com.devilsden.ruinas.cidade.RegraDaParte3.antes()) {
			return itens;
		}
		int ds = s - e.s();
		int sinal = lado >= 0 ? 1 : -1;
		int frente = r.frente(0, -sinal);
		// o viajante de frente para a parede: a esquerda dele é o s menor?
		boolean esquerdaMenor = r.l().norteSul() ? sinal > 0 : sinal < 0;
		int[] faixa = faixaDoMapa(r, e, sinal, mezanino);
		boolean naFaixa = faixa != null && ds >= faixa[0] && ds < faixa[0] + faixa[1] && paredeLivre(r, e, faixa[0], faixa[1], lado, mezanino);
		if (naFaixa) {
			int i = esquerdaMenor ? ds - faixa[0] : faixa[0] + faixa[1] - 1 - ds;
			int[] ladrilho = ladrilhoDaFaixa(r, e, faixa[1], i, esquerdaMenor);
			double u = d3(r, e.semente(), (long) ds * 4 + sinal + (mezanino ? 2 : 0) + 64, C_ESTADO_DO_MAPA);
			int estado = u < 0.50 ? 0 : u < 0.75 ? 1 : u < 0.87 ? 2 : u < 0.95 ? 3 : 4;
			itens.add(new Item3(true, lado, yBaixo + 1, Material.MAPA, r.l().cor() | ladrilho[0] << 2 | ladrilho[1] << 4 | estado << 7 | frente << 10));
		}
		for (int k = 0; k < ANUNCIOS.length && !naFaixa; k++) {
			int ds0 = ANUNCIOS[k];
			if (ds < ds0 || ds > ds0 + 2) {
				continue;
			}
			boolean daFaixa = faixa != null && ds0 + 2 >= faixa[0] && ds0 < faixa[0] + faixa[1] && paredeLivre(r, e, faixa[0], faixa[1], lado, mezanino);
			long chave = (long) k * 8 + sinal * 2 + (mezanino ? 1 : 0) + 16;
			if (daFaixa || d3(r, e.semente(), chave, C_ANUNCIO) >= CHANCE_DO_ANUNCIO || !paredeLivre(r, e, ds0, 3, lado, mezanino)) {
				break;
			}
			int imagem = imagemDoAnuncio(r, e, k, sinal, mezanino);
			double u = d3(r, e.semente(), chave, C_ESTADO_DO_ANUNCIO) + 0.25 * (0.45 - r.m().estado());
			int estado = u < 0.40 ? 0 : u < 0.65 ? 1 : u < 0.80 ? 2 : u < 0.90 ? 3 : 4;
			int coluna = esquerdaMenor ? ds - ds0 : 2 - (ds - ds0);
			for (int linha = 0; linha < 2; linha++) {
				itens.add(new Item3(true, lado, yBaixo + linha, Material.ANUNCIO, (coluna + 3 * linha) | imagem << 3 | estado << 7 | frente << 10));
			}
		}
		// o número da estação ao lado de cada placa do metrô (na plataforma)
		if (!mezanino && Math.floorMod(ds, PLACA_CADA) == PLACA_CADA / 2 + 1 && Math.abs(ds) <= PlantaDoMetro.MEIA_CAIXA - 1
				&& !noAcesso(r, s, lado)) {
			int numero = r.m().estacoesDa(e.linha()).indexOf(e) + 1;
			if (numero >= 1 && numero <= 9) {
				double u = d3(r, e.semente(), (long) ds * 4 + sinal + 128, C_ESTADO_DO_NUMERO);
				int estado = u < 0.6 ? 0 : u < 0.9 ? 1 : 2;
				itens.add(new Item3(false, ladoDaFrente, yNumero, Material.NUMERO, numero | estado << 5 | frente << 7));
			}
		}
		// o orelhão do mezanino, encostado na parede (no meio da caixa, onde a faixa do mapa não está)
		if (mezanino && ds == -1 && sinal == (d3(r, e.semente(), 1, C_ORELHAO) < 0.5 ? 1 : -1) && d3(r, e.semente(), 0, C_ORELHAO) < 0.5
				&& (faixa == null || faixa[0] > -1 || faixa[0] + faixa[1] - 1 < -1) && !noAcesso(r, s, lado)) {
			double u = d3(r, e.semente(), 2, C_ESTADO_DO_ORELHAO);
			int estado = u < 0.25 ? 0 : u < 0.45 ? 1 : u < 0.63 ? 2 : u < 0.75 ? 3 : u < 0.9 ? 4 : 5;
			int cor = d3(r, e.semente(), 3, C_ESTADO_DO_ORELHAO) < 0.7 ? 0 : 1;
			itens.add(new Item3(false, ladoDaFrente, yBaixo, Material.ORELHAO, estado | cor << 3 | frente << 6));
			itens.add(new Item3(false, ladoDaFrente, yBaixo + 1, Material.ORELHAO, estado | cor << 3 | 1 << 5 | frente << 6));
		}
		return itens;
	}

	/** A imagem do anúncio do lugar k da parede (de 0 a 11), nunca a mesma do lugar de antes na mesma parede. */
	private static int imagemDoAnuncio(Ref r, Estacao e, int k, int sinal, boolean mezanino) {
		long base = sinal * 2 + (mezanino ? 1 : 0) + 32;
		int antes = k == 0 ? -1 : (int) (d3(r, e.semente(), (k - 1) * 8L + base, C_IMAGEM) * 12);
		int esta = (int) (d3(r, e.semente(), k * 8L + base, C_IMAGEM) * 12);
		return esta == antes ? (esta + 1 + (int) (d3(r, e.semente(), k * 8L + base, C_IMAGEM + 1000) * 11)) % 12 : esta;
	}

	/**
	 * O ladrilho i (da esquerda de quem olha) da faixa de n colunas da linha da estação e: {o trecho, a marca} (BlocosDaRua.MAPA_DO_METRO).
	 * As estações da linha em ordem (da esquerda para a direita de quem olha); a longa mostra a linha inteira (ou as 8 em volta desta), a
	 * curta a de antes, esta e a de depois.
	 */
	static int[] ladrilhoDaFaixa(Ref r, Estacao e, int n, int i, boolean esquerdaMenor) {
		List<Estacao> todas = r.m().estacoesDa(e.linha());
		List<Estacao> ordem = new ArrayList<>(todas);
		if (!esquerdaMenor) {
			java.util.Collections.reverse(ordem);
		}
		int total = ordem.size();
		int aqui = ordem.indexOf(e);
		int primeira;
		if (n >= 8) {
			primeira = total <= n ? -(n - total) / 2 : Math.max(0, Math.min(total - n, aqui - n / 2 + 1));
		} else {
			primeira = aqui - 1;
		}
		int j = primeira + i;
		if (j < 0 || j >= total) {
			return new int[] {0, 0};
		}
		int trecho = total == 1 ? 1 : j == 0 ? 2 : j == total - 1 ? 3 : 1;
		Estacao q = ordem.get(j);
		int marca = q.equals(e) ? (q.baldeacao() ? 4 : 3) : q.baldeacao() ? 2 : 1;
		return new int[] {trecho, marca};
	}

	/** O número da linha (de 1 a 9) pintado a cada 128 fileiras do túnel, nas duas passarelas, de frente para a via. */
	private static void numeroDoTunel(Ref r, int s, int lado, int y) {
		if (Math.floorMod(s, 128) != 64 || r.l().numero() > 8 || com.devilsden.ruinas.cidade.RegraDaParte3.antes()) {
			return;
		}
		int sinal = lado >= 0 ? 1 : -1;
		double u = d3(r, r.l().semente(), (long) s * 2 + sinal, C_ESTADO_DO_NUMERO);
		int estado = u < 0.5 ? 0 : u < 0.85 ? 1 : 2;
		r.peca(s, lado, y, Material.NUMERO, (r.l().numero() + 1) | 1 << 4 | estado << 5 | r.frente(0, -sinal) << 7);
	}

	/** O azulejo da parede de y0 a y1, com os rachados pelo dado de cada bloco. */
	private static void azulejo(Ref r, int s, int lado, int y0, int y1) {
		int cor = r.m().azulejo();
		for (int y = y0; y <= y1; y++) {
			boolean rachado = r.dado(s, lado, y, PlantaDoMetro.R_AZULEJO) < 0.15 + 0.4 * (0.65 - r.m().estado());
			r.casca(s, lado, y, y, Material.AZULEJO, cor + (rachado ? 3 : 0));
		}
	}

	/** O banco (a escada de concreto com o encosto para a parede) no piso p; no meio bloco, sobre um degrau de calçada. */
	private static void banco(Ref r, int s, int lado, double p, int frente) {
		int f = (int) Math.floor(p);
		if (p == f) {
			r.peca(s, lado, f, Material.ESCADA, frente);
		} else {
			r.peca(s, lado, f, Material.CALCADA, 0);
			r.peca(s, lado, f + 1, Material.ESCADA, frente);
		}
	}

	// ----------------------------------------------------------------------------------------------- a funda
	/** O topo do vão de cada coluna do tubo (|l| de 2 a 6), relativo a Y; −1 fora do vão. */
	private static int vaoDoTubo(int a) {
		return switch (a) {
			case 4 -> 6;
			case 3, 5 -> 5;
			case 2, 6 -> 4;
			default -> -1;
		};
	}

	private static void fundaTunel(Ref r, int s, int lado, int topo) {
		int a = Math.abs(lado);
		if (a > 7) {
			return;
		}
		Linha l = r.l();
		int y = Math.floorDiv(topo, 16);
		boolean rachada = r.ruido(s, lado, 4.0, PlantaDoMetro.R_ADUELA) < 0.25;
		r.casca(s, lado, y - 2, y + 7, Material.ADUELA, rachada ? 1 : 0);
		if (s < l.de() || s > l.ate()) {
			return;
		}
		if (a <= 1) {
			r.casca(s, lado, y - 1, y + 7, Material.CONCRETO, 0);
		}
		int vao = vaoDoTubo(a);
		if (vao > 0) {
			r.vao(s, lado, y, y + vao);
		}
		if (a <= 1 && Math.floorMod(s, EMERGENCIA) == EMERGENCIA / 2) {
			r.vao(s, lado, y + 1, y + 3);
		}
		pecasDoTubo(r, s, lado, topo);
		luzDoTunel(r, s, lado, 4, y + 6);
	}

	/** As peças do tubo: a via, o lastro do lado, a passarela, as mísulas do arco e os cabos. */
	private static void pecasDoTubo(Ref r, int s, int lado, int topo) {
		int a = Math.abs(lado);
		int y = Math.floorDiv(topo, 16);
		int sinal = lado >= 0 ? 1 : -1;
		if (a >= 3 && a <= 5) {
			via(r, s, lado, lado - 4 * sinal, topo);
		} else if (a == 2) {
			// o lastro do lado de dentro: na altura das vizinhas, pelas bordas da fileira (como a coluna do meio da rasa). No
			// meio da fileira (o 'topo'), ficava até 2 px acima da laje do dono, que passa 0,5 px para dentro desta coluna
			// (⛑ 07/10/2026, a revisão da via contínua)
			via(r, s, lado, 9, topo);
		} else if (a == 6) {
			piso(r, s, lado, y, pisoDaPassarela(topo), Material.CONCRETO, Material.CONCRETO, 0, Material.LAJE_DE_CONCRETO, 0);
			if (r.ruido(s, lado, 8.0, PlantaDoMetro.R_CABOS) >= perda(r) * 0.6) {
				r.peca(s, lado, y + 4, Material.POSTE, r.eixoAoLongo());
			}
			if (r.m().estacaoEm(r.l().numero(), s) == null) {
				numeroDoTunel(r, s, lado, y + 3);
			}
		}
		int vao = vaoDoTubo(a);
		if (a != 4 && vao > 0) {
			// a mísula do arco: a escada de cabeça para baixo, virada para longe do meio do tubo
			r.peca(s, lado, y + vao + 1, Material.ESCADA, r.frente(0, a > 4 ? sinal : -sinal) | 4);
		}
	}

	private static void fundaEstacao(Ref r, Estacao e, int s, int lado) {
		int a = Math.abs(lado);
		if (a > 8) {
			return;
		}
		int topo = e.topo();
		int y = Math.floorDiv(topo, 16);
		int ds = s - e.s();
		int sinal = lado >= 0 ? 1 : -1;
		boolean dentro = Math.abs(ds) <= PlantaDoMetro.MEIA_CAIXA - 1;
		if (!dentro) {
			// a ponta da caixa: os tubos, fechados em cima pela parede do mezanino
			fundaTunel(r, s, lado, topo);
			r.casca(s, lado, a == 8 ? y - 2 : y + 8, y + 15, Material.CONCRETO, 0);
			return;
		}
		double p = e.plataforma();
		r.casca(s, lado, y - 2, y + 15, Material.CONCRETO, 0);
		rachar(r, s, lado, y + 14, y + 14, 0.2);
		if (a == 7) {
			azulejo(r, s, lado, y + 2, y + 7);
			if (e.faixa() && r.ruido(s, lado, 5.0, PlantaDoMetro.R_FAIXA) > 0.18) {
				r.casca(s, lado, y + 5, y + 5, Material.PAINEL, r.l().cor());
			}
			if (Math.floorMod(ds, PLACA_CADA) == PLACA_CADA / 2) {
				r.casca(s, lado, y + 4, y + 4, Material.PLACA, r.frente(0, -sinal));
			}
			parede3(r, e, s, lado, y + 2, y + 4, sinal * 6, false);
		}
		if (a == 6) {
			frente3(r, e, s, lado, y + 2, y + 4, false);
		}
		if (a == 7) {
			frente3(r, e, s, lado, y + 10, y + 12, true);
		}
		if (a == 8) {
			azulejo(r, s, lado, y + 10, y + 13);
			if (ds == 0) {
				r.casca(s, lado, y + 12, y + 12, Material.PLACA, r.frente(0, -sinal));
			}
			parede3(r, e, s, lado, y + 10, y + 12, sinal * 7, true);
		}
		if (a <= 7) {
			r.casca(s, lado, y + 9, y + 9, Material.CALCADA, 0);
		}
		if (a <= 6) {
			r.vao(s, lado, y, y + 7);
		}
		if (a <= 7) {
			r.vao(s, lado, y + 10, y + 13);
		}
		if (a >= 3 && a <= 5) {
			via(r, s, lado, lado - 4 * sinal, topo);
		} else if (a <= 2) {
			piso(r, s, lado, y, p, Material.CONCRETO, a == 2 ? Material.BORDA : Material.CALCADA, a == 2 ? 2 : 0,
					a == 2 ? Material.BORDA : Material.LAJE_DE_CALCADA, 0);
		} else if (a == 6) {
			piso(r, s, lado, y, p, Material.CONCRETO, Material.CONCRETO, 0, Material.LAJE_DE_CONCRETO, 0);
		}
		escadasDoMezanino(r, e, s, lado);
		if (a == 2 && Math.floorMod(ds, 4) == 2) {
			luminariaDeTeto(r, s, lado, y + 7, p);
		}
		if (a == 4 && Math.floorMod(ds, 6) == 0) {
			luminariaDeTeto(r, s, lado, y + 13, y + 10);
		}
		if (e.catracas() && Math.abs(ds) == 17 && a <= 7 && a % 2 == 0) {
			if (com.devilsden.ruinas.cidade.RegraDa2R.ativa()) {
				// a catraca de verdade (a 2R, RU 25 ◆): o pedestal no lugar da grade, o braço atravessando o vão; o caminho nunca fecha
				r.peca(s, lado, y + 10, Material.CATRACA, estadoDaCatraca(d2r(r.m(), e.semente(), (long) ds * 32 + lado, C_CATRACA))
						| r.frente(ds > 0 ? 1 : -1, 0) << 3);
			} else {
				r.peca(s, lado, y + 10, Material.GRADE, r.painelDeTraves());
			}
		}
		if (e.catracas() && Math.abs(ds) == 17 && lado == 7 * ladoDoServico(r.m(), e) && com.devilsden.ruinas.cidade.RegraDa2R.ativa()
				&& !noAcesso(r, s, lado) && !noAcesso(r, s, 8 * sinal)) {
			double u = d2r(r.m(), e.semente(), ds, C_ESTADO_DO_SERVICO);
			int estado = u < 0.30 ? 0 : u < 0.90 ? 1 : 2;
			r.peca(s, lado, y + 10, Material.PORTAO_DE_SERVICO, estado | r.frente(ds > 0 ? 1 : -1, 0) << 3);
		}
		if (a >= 5 && noAcesso(r, s, lado)) {
			return;
		}
		if (a >= 6) {
			for (int[] mq : maquinasDoMezanino(r.m(), e)) {
				if (mq[0] == ds && mq[1] == lado) {
					r.peca(s, lado, y + 10 + (mq[3] == 3 ? 0 : mq[2]), Material.MAQUINA, mq[3] | r.l().cor() << 3 | mq[2] << 5 | r.frente(0, -sinal) << 6);
				}
			}
		}
		if (e.bancos() && a == 7 && (Math.abs(ds) == 2 || Math.abs(ds) == 3)) {
			r.peca(s, lado, y + 10, Material.ESCADA, r.frente(0, sinal));
		}
		if (e.bilheteria() && !bilheteriaNoCaminho(r, e)) {
			bilheteria(r, e, s, lado, y + 10);
		}
	}

	/** Algum acesso chega no mezanino pelo lado da bilheteria, nas fileiras dela (a passagem daria na parede de trás)? */
	private static boolean bilheteriaNoCaminho(Ref r, Estacao e) {
		for (int ds = 18; ds <= 22; ds++) {
			for (int l = 5; l <= 8; l++) {
				if (noAcesso(r, e.s() + ds * e.ladoDaBilheteria(), l * e.ladoDaBilheteria())) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * As duas escadas do mezanino para a ilha (3 de largura, colunas −1 a 1), descendo para o meio da caixa: o degrau j em
	 * y = ⌊piso da ilha⌋ + j, na fileira ±(6 + j); o vão em cima de cada um fura a laje do mezanino, com a grade em volta.
	 */
	private static void escadasDoMezanino(Ref r, Estacao e, int s, int lado) {
		int a = Math.abs(lado);
		if (a > 2) {
			return;
		}
		int y = Math.floorDiv(e.topo(), 16);
		int f = (int) Math.floor(e.plataforma());
		int n = y + 10 - f;
		int jAberto = y + 5 - f;
		int ds = s - e.s();
		for (int sentido = -1; sentido <= 1; sentido += 2) {
			int j = sentido * ds - 6;
			if (a <= 1 && j >= 0 && j < n) {
				r.peca(s, lado, f + j, Material.ESCADA, r.frente(sentido, 0));
				r.peca(s, lado, f, f + j - 1, Material.CONCRETO, 0);
				r.vao(s, lado, f + j + 1, f + j + 3);
			}
			if (a == 2 && j >= jAberto && j < n) {
				r.peca(s, lado, y + 10, Material.GRADE, r.painelAoLongo());
			}
			if (a <= 1 && j == jAberto - 1) {
				r.peca(s, lado, y + 10, Material.GRADE, r.painelDeTraves());
			}
		}
	}

	/** A bilheteria no mezanino, numa ponta e num lado: o balcão de concreto, o vidro (às vezes quebrado) e o teto baixo. */
	private static void bilheteria(Ref r, Estacao e, int s, int lado, int piso) {
		int ds = (s - e.s()) * e.ladoDaBilheteria();
		int l = lado * e.ladoDaBilheteria();
		if (ds < 19 || ds > 21 || l < 5 || l > 7) {
			return;
		}
		if (l == 5 && ds == 20) {
			r.peca(s, lado, piso, Material.CONCRETO, 0);
			if (com.devilsden.ruinas.cidade.RegraDa2R.ativa()) {
				// o guichê (a 2R, RU 26): o vidro com o furo de voz e a concha do troco, inteiro, trincado ou sem, no lugar do vidro de antes
				int estado = estadoDoGuiche(r.m(), e);
				int frente = r.frente(0, -e.ladoDaBilheteria());
				r.peca(s, lado, piso + 1, Material.GUICHE, estado | frente << 3);
				r.peca(s, lado, piso + 2, Material.GUICHE, estado | 1 << 2 | frente << 3);
				r.peca(s, lado, piso + 3, Material.CONCRETO, 0);
				return;
			}
			Material vidro = r.dado(s, lado, piso, PlantaDoMetro.R_VIDRO) < 0.5 ? Material.VIDRO_QUEBRADO : Material.VIDRO_SUJO;
			r.peca(s, lado, piso + 1, piso + 2, vidro, r.painelAoLongo());
		} else if (l == 5 || ds == 19 || ds == 21) {
			r.peca(s, lado, piso, piso + 2, Material.CONCRETO, 0);
		}
		r.peca(s, lado, piso + 3, Material.CONCRETO, 0);
	}

	/** A funda na baldeação: sem mezanino, o salão até Y + 5 e o teto encostado na laje de fundo da rasa. */
	private static void fundaBaldeacao(Ref r, Estacao e, int s, int lado) {
		int a = Math.abs(lado);
		if (a > 8) {
			return;
		}
		int topo = e.topo();
		int y = Math.floorDiv(topo, 16);
		int ds = s - e.s();
		int sinal = lado >= 0 ? 1 : -1;
		boolean dentro = Math.abs(ds) <= PlantaDoMetro.MEIA_CAIXA - 1;
		if (!dentro) {
			fundaTunel(r, s, lado, topo);
			if (a == 8) {
				r.casca(s, lado, y - 2, y + 7, Material.CONCRETO, 0);
			}
			return;
		}
		double p = e.plataforma();
		r.casca(s, lado, y - 2, y + 7, Material.CONCRETO, 0);
		if (a == 7) {
			azulejo(r, s, lado, y + 2, y + 5);
			if (e.faixa() && r.ruido(s, lado, 5.0, PlantaDoMetro.R_FAIXA) > 0.18) {
				r.casca(s, lado, y + 4, y + 4, Material.PAINEL, r.l().cor());
			}
			if (Math.floorMod(ds, PLACA_CADA) == PLACA_CADA / 2) {
				r.casca(s, lado, y + 3, y + 3, Material.PLACA, r.frente(0, -sinal));
			}
			parede3(r, e, s, lado, y + 2, y + 3, sinal * 6, false);
		}
		if (a == 6) {
			frente3(r, e, s, lado, y + 2, y + 3, false);
		}
		if (a <= 6) {
			r.vao(s, lado, y, y + 5);
		}
		if (a >= 3 && a <= 5) {
			via(r, s, lado, lado - 4 * sinal, topo);
		} else if (a <= 2) {
			piso(r, s, lado, y, p, Material.CONCRETO, a == 2 ? Material.BORDA : Material.CALCADA, a == 2 ? 2 : 0,
					a == 2 ? Material.BORDA : Material.LAJE_DE_CALCADA, 0);
		} else if (a == 6) {
			piso(r, s, lado, y, p, Material.CONCRETO, Material.CONCRETO, 0, Material.LAJE_DE_CONCRETO, 0);
		}
		if (a == 2 && Math.floorMod(ds, 4) == 2) {
			luminariaDeTeto(r, s, lado, y + 5, p);
		}
	}

	// -------------------------------------------------------------------------------------------- a baldeação
	/**
	 * As escadas da baldeação (na linha funda): da plataforma da rasa, pela parede dela (l da rasa = ±8, as colunas −1 a 1
	 * da funda), descendo para fora até a ilha da funda; o poço tem a casca de concreto em cima do teto da funda, e o vão
	 * fura o teto dela.
	 */
	private static void baldeacao(Obra o, PlantaDoMetro m, Estacao ef) {
		Estacao er = m.estacoes().get(ef.outra());
		Ref r = new Ref(o, m, m.linhas().get(ef.linha()));
		double pr = er.plataforma();
		double pf = ef.plataforma();
		int fr = (int) Math.floor(pr);
		int ff = (int) Math.floor(pf);
		int n = fr - ff;
		int yf = Math.floorDiv(ef.topo(), 16);
		for (int sinal = -1; sinal <= 1; sinal += 2) {
			int sPassagem = ef.s() + sinal * 8;
			int[] f = noChunk(r, Math.min(sPassagem, ef.s() + sinal * (9 + n)), Math.max(sPassagem, ef.s() + sinal * (9 + n)), -2, 2);
			if (f == null) {
				continue;
			}
			for (int lado = -1; lado <= 1; lado++) {
				abertura(r, sPassagem, lado, pr);
			}
			for (int j = 0; j < n; j++) {
				int s = ef.s() + sinal * (9 + n - 1 - j);
				int yj = ff + j;
				for (int lado = -2; lado <= 2; lado++) {
					r.casca(s, lado, Math.max(yf + 6, yj - 1), yj + 4, Material.CONCRETO, 0);
				}
				for (int lado = -1; lado <= 1; lado++) {
					r.peca(s, lado, yj, Material.ESCADA, r.frente(-sinal, 0));
					r.peca(s, lado, ff, yj - 1, Material.CONCRETO, 0);
					r.vao(s, lado, yj + 1, yj + 3);
				}
			}
		}
	}

	/** A passagem de 3 de altura com o piso em p: no meio bloco, a laje de calçada embaixo. */
	private static void abertura(Ref r, int s, int lado, double p) {
		int f = (int) Math.floor(p + 1e-9);
		if (p - f >= 0.5 - 1e-9) {
			r.peca(s, lado, f, Material.LAJE_DE_CALCADA, 0);
			r.vao(s, lado, f + 1, f + 3);
		} else {
			r.vao(s, lado, f, f + 2);
		}
	}

	// ----------------------------------------------------------------------------------------------- os acessos
	/**
	 * A escada do acesso (o estudo, seções 4 e 5): o patamar de baixo, os degraus (um patamar de 2 a cada 6), o teto enquanto
	 * cabe debaixo do chão, a parte aberta para o céu com a grade em volta, a cobertura, o patamar de cima calçado e o totem.
	 * A passagem atravessa a parede da estação (as colunas 8 e 9). Desde a rotatória (07/10/2026), a da estação da praça é a
	 * mesma escada (passa coberta debaixo do anel e sobe no canto da praça); a de antes, nas colunas 4 a 8 descendo pelo teto
	 * da estação, saiu com a praça de calçada.
	 */
	private static void acesso(Ref r, Acesso a) {
		Linha l = r.l();
		PlantaDoMetro m = r.m();
		Estacao e = m.estacoes().get(a.estacao());
		int sig = a.lado();
		int d = a.sentido();
		int lmin = a.ladoDe();
		int comp = a.comprimento();
		int sFim = a.s0() + d * (comp - 1);
		if (noChunk(r, Math.min(a.s0(), sFim), Math.max(a.s0(), sFim), Math.min(sig * (lmin - 1), sig * (lmin + 4)),
				Math.max(sig * (lmin - 1), sig * (lmin + 4))) == null) {
			return;
		}
		double p = a.piso();
		int f = (int) Math.floor(p + 1e-9);
		int[] us = a.degraus();
		int n = us.length;
		int uTopo = us[n - 1];
		int gTopo = a.topoDaEscada();
		// o primeiro degrau aberto para o céu (o teto dele, y + 4, passaria do chão)
		int uAberto = uTopo;
		for (int i = 0; i < n; i++) {
			if (f + i + 4 > a.chaoEm(us[i], 2)) {
				uAberto = us[i];
				break;
			}
		}
		// a cobertura acaba uma fileira antes do totem, em uTopo + 2 (⛑ 07/10/2026, a revisão: na praça de antes, o pilar do
		// canto e o totem caíam na mesma coluna)
		int uFimDaCobertura = a.comprimento() - 2;
		int degrau = 0;
		for (int u = 0; u < comp; u++) {
			int s = a.s0() + d * u;
			while (degrau + 1 < n && us[degrau + 1] <= u) {
				degrau++;
			}
			boolean noDegrau = u >= 3 && u <= uTopo && us[degrau] == u;
			for (int j = 0; j < PlantaDoMetro.LARGURA_DO_ACESSO; j++) {
				int lado = sig * (lmin + j);
				int g = a.chaoEm(u, j);
				boolean parede = j == 0 || j == 4;
				if (u <= uTopo) {
					r.casca(s, lado, f - 1, g, Material.CONCRETO, 0);
				}
				if (u <= 2 && j == 0) {
					// a passagem pela parede da estação (a coluna 8) e pela do lote (a 9)
					abertura(r, s, sig * (lmin - 1), p);
					abertura(r, s, lado, p);
				}
				if (parede) {
					if (u >= uAberto && u <= uTopo) {
						r.peca(s, lado, g + 1, Material.GRADE, r.painelAoLongo());
					}
					continue;
				}
				// as colunas da escada
				if (u <= 2) {
					abertura(r, s, lado, p);
				} else if (u <= uTopo) {
					// o y do degrau, ou o do bloco do patamar do meio, rente ao topo do degrau de antes (⛑ 07/10/2026, a
					// revisão: o patamar em f + degrau + 1 deixava um ressalto de 1 bloco sem escada)
					int piso = f + degrau;
					int ar0 = piso + 1;
					// onde o chão desta coluna fica abaixo do degrau (o chão do lote desce para o lado), o concreto até ele
					r.peca(s, lado, g + 1, noDegrau ? piso - 1 : piso, Material.CONCRETO, 0);
					if (noDegrau) {
						r.peca(s, lado, piso, Material.ESCADA, r.frente(d, 0));
					}
					if (piso + 4 > g) {
						r.vao(s, lado, ar0, g);
						// limpa de cima do chão, ou de cima do degrau quando ele fica acima do chão da coluna (⛑ 07/10/2026, a
						// revisão: o LIMPAR_ACIMA em g + 1 apagava o degrau de cima onde o chão do lado era 1 mais baixo)
						int limpo = Math.max(g, piso) + 1;
						r.peca(s, lado, limpo, limpo, Material.LIMPAR_ACIMA, 0);
					} else {
						r.vao(s, lado, ar0, piso + 3);
					}
					if (u == uAberto - 1 && piso + 4 <= g) {
						r.peca(s, lado, g + 1, Material.GRADE, r.painelDeTraves());
					}
				} else {
					// o patamar de cima, calçado e plano na altura do último degrau (gTopo): o chão do lote varia de 1 de uma
					// coluna para outra, e o patamar no chão de cada uma deixava um ressalto de 1 bloco do lado do degrau (⛑
					// 07/10/2026, a revisão); o concreto embaixo onde o chão é mais baixo
					r.peca(s, lado, g + 1, gTopo - 1, Material.CONCRETO, 0);
					r.peca(s, lado, gTopo, Material.CALCADA, 0);
					r.peca(s, lado, gTopo + 1, gTopo + 1, Material.LIMPAR_ACIMA, 0);
				}
			}
		}
		estragoDoAcesso(r, a, f, us);
		cobertura(r, a, uAberto, uFimDaCobertura, gTopo);
		totem(r, a, e, gTopo);
		if (com.devilsden.ruinas.cidade.RegraDa2R.ativa()) {
			acesso2R(r, a);
		}
	}

	/** O entulho da escada: entulhada até o teto na metade de baixo, o entulho espalhado nos degraus, a areia nos de cima. */
	private static void estragoDoAcesso(Ref r, Acesso a, int f, int[] us) {
		int sig = a.lado();
		int d = a.sentido();
		int lmin = a.ladoDe();
		int n = us.length;
		for (int i = 0; i < n; i++) {
			int s = a.s0() + d * us[i];
			int y = f + i;
			for (int j = 1; j <= 3; j++) {
				int lado = sig * (lmin + j);
				int g = a.chaoEm(us[i], j);
				if (a.entulhado() && i < n / 2) {
					r.peca(s, lado, y + 1, Math.min(y + 3, g), Material.ENTULHO, 0);
				} else if (a.espalhado() && r.dado(s, lado, y, PlantaDoMetro.R_DEGRAU) < 0.2) {
					r.peca(s, lado, y + 1, Material.LAJE_DE_ENTULHO, 0);
				} else if (a.areia() && i >= n - 2) {
					r.peca(s, lado, y + 1, Material.COBERTURA, 0);
				}
			}
		}
		if (a.entulhado()) {
			for (int u = 0; u <= 2; u++) {
				int s = a.s0() + d * u;
				for (int j = 1; j <= 3; j++) {
					int fp = (int) Math.floor(a.piso() + 1e-9);
					int y0 = a.piso() - fp >= 0.5 ? fp + 1 : fp;
					r.peca(s, sig * (lmin + j), y0, fp + 2, Material.ENTULHO, 0);
				}
			}
		}
	}

	/** A cobertura sobre a parte aberta e o patamar de cima (o estilo da cidade, o estado do acesso). */
	private static void cobertura(Ref r, Acesso a, int u0, int u1, int gTopo) {
		int sig = a.lado();
		int d = a.sentido();
		int lmin = a.ladoDe();
		boolean metal = r.m().coberturaDeMetal();
		Material pilar = metal ? Material.VIGA : Material.CONCRETO;
		int vPilar = metal ? 1 : 0;
		Material teto = metal ? Material.CHAPA : Material.LAJE_DE_CONCRETO;
		EstadoDaCobertura estado = a.cobertura();
		int altura = switch (estado) {
			case INTEIRA, SEM_TETO -> 3;
			case CAIDA -> 2;
			case SUMIDA -> 1;
		};
		for (int u : new int[] {u0, u1}) {
			for (int j : new int[] {0, 4}) {
				int s = a.s0() + d * u;
				int lado = sig * (lmin + j);
				int g = a.chaoEm(u, j);
				r.peca(s, lado, g + 1, g + Math.min(altura, gTopo + 3 - g), pilar, vPilar);
			}
		}
		if (estado == EstadoDaCobertura.INTEIRA) {
			for (int u = u0; u <= u1; u++) {
				for (int j = 0; j < PlantaDoMetro.LARGURA_DO_ACESSO; j++) {
					r.peca(a.s0() + d * u, sig * (lmin + j), gTopo + 4, teto, 0);
				}
			}
		} else if (estado == EstadoDaCobertura.CAIDA) {
			// o teto caiu no patamar de cima: as chapas (ou as lajes) deitadas no chão (na praça, na fileira de cima)
			int uTopo = a.degraus()[a.degraus().length - 1];
			for (int u = uTopo + 1; u <= Math.max(u1, uTopo + 1); u++) {
				for (int j = 1; j <= 3; j++) {
					int s = a.s0() + d * u;
					int lado = sig * (lmin + j);
					if (r.dado(s, lado, gTopo, PlantaDoMetro.R_DEGRAU) < 0.6) {
						r.peca(s, lado, gTopo + 1, metal ? Material.CHAPA : Material.LAJE_DE_CONCRETO, 0);   // no patamar plano
					}
				}
			}
		}
	}

	/** O totem: o poste, o painel da cor (as duas cores na baldeação) e a placa do símbolo; ou caído no chão. */
	private static void totem(Ref r, Acesso a, Estacao e, int gTopo) {
		if (a.totem() == EstadoDoTotem.SEM) {
			return;
		}
		int sig = a.lado();
		int d = a.sentido();
		int lmin = a.ladoDe();
		int u = a.comprimento() - 1;
		int j = 0;
		int s = a.s0() + d * u;
		int lado = sig * (lmin + j);
		int g = a.chaoEm(u, j);
		int cor = r.l().cor();
		int outraCor = e.baldeacao() ? r.m().linhas().get(r.m().estacoes().get(e.outra()).linha()).cor() : -1;
		if (a.totem() == EstadoDoTotem.CAIDO) {
			// arrancado e deitado no chão, para dentro do lote, todo no patamar plano (gTopo): o pé com a chapa da base (o totem
			// não deixa toco; a chapa encosta na coluna onde ele ficava), o cano e o painel. As juntas em toda parte (07/10/2026):
			// o cano NO CHÃO; antes, o POSTE deitado na meia altura do bloco (6 px no ar), com o pé na coluna dele, no chão do lote,
			// que fica até 1 bloco acima ou abaixo do patamar (o caído partia em dois degraus)
			int caiu = r.frente(0, sig);
			r.peca(s, sig * (lmin + j + 1), gTopo + 1, Material.PECA_DO_POSTE, JuntasDoPoste.Forma.CAIDO_ARRANCADO.ordinal() * 4 + caiu);
			r.peca(s, sig * (lmin + j + 2), gTopo + 1, Material.POSTE_CAIDO, r.eixoDeTraves());
			r.peca(s, sig * (lmin + j + 3), gTopo + 1, Material.PAINEL, cor);
			return;
		}
		r.peca(s, lado, g + 1, g + 2, Material.POSTE, 1);
		r.peca(s, lado, g + 3, Material.PAINEL, cor);
		int y = g + 4;
		if (outraCor >= 0) {
			r.peca(s, lado, y++, Material.PAINEL, outraCor);
		}
		r.peca(s, lado, y, Material.PLACA, r.frente(0, -sig));
	}

	// ------------------------------------------------------------------------------------------------ o estrago
	/** O topo do vão do túnel na coluna (relativo a Y): o da vala na rasa, o do tubo na funda; −1 fora do vão. */
	private static int vaoDoTunel(Classe c, int a) {
		if (c == Classe.RASA) {
			return a <= 4 ? 5 : -1;
		}
		return vaoDoTubo(a);
	}

	/**
	 * O desabamento: CORTADO (o entulho enche o vão até o teto, em cone nas pontas; o teto vira entulho e concreto rachado,
	 * com o vergalhão pendurado nas pontas), MONTE (até 3 de altura, dá para passar; o teto rachado) e AFUNDAMENTO (o funil
	 * do teto da rasa até a pista, com o entulho subindo em cone até perto do asfalto: o céu entra).
	 */
	private static void desabamento(Ref r, Desabamento dz) {
		Linha l = r.l();
		Classe c = l.classe();
		int largura = c == Classe.RASA ? 5 : 7;
		int[] f = noChunk(r, dz.s0() - 1, dz.s1() + 1, -largura, largura);
		if (f == null) {
			return;
		}
		if (dz.tipo() == TipoDeDesabamento.AFUNDAMENTO) {
			afundamento(r, dz);
			return;
		}
		for (int s = f[0]; s <= f[1]; s++) {
			int topo = l.topoEm(s);
			int y = Math.floorDiv(topo, 16);
			int e = Math.min(s - dz.s0(), dz.s1() - s);
			for (int lado = f[2]; lado <= f[3]; lado++) {
				int a = Math.abs(lado);
				int vao = vaoDoTunel(c, a);
				if (vao < 0) {
					continue;
				}
				int teto = y + vao + 1;
				if (e < 0) {
					// a fileira de fora: o vergalhão pendurado do teto partido
					if (dz.tipo() == TipoDeDesabamento.CORTADO && (c == Classe.RASA ? a == 2 : a == 4)
							&& r.dado(s, lado, teto, PlantaDoMetro.R_MONTE) < 0.7) {
						r.peca(s, lado, teto - 1, Material.VERGALHAO, 1);
					}
					continue;
				}
				int alto;
				if (dz.tipo() == TipoDeDesabamento.CORTADO) {
					alto = e >= 2 ? teto - 1 : y + (vao * (e + 1)) / 3;
					boolean aberto = r.dado(s, lado, teto, PlantaDoMetro.R_TETO) < 0.5;
					r.casca(s, lado, teto, teto, aberto ? Material.ENTULHO : Material.CONCRETO_RACHADO, 0);
				} else {
					alto = y + Math.min(3, 1 + e) - (r.dado(s, lado, y, PlantaDoMetro.R_MONTE) < 0.3 ? 1 : 0);
					alto = Math.min(alto, teto - 3);
					r.casca(s, lado, teto, teto, Material.CONCRETO_RACHADO, 0);
				}
				if (alto >= y) {
					boolean laje = alto < teto - 1 && r.dado(s, lado, alto, PlantaDoMetro.R_ENTULHO) < 0.4;
					r.peca(s, lado, y, laje ? alto - 1 : alto, Material.ENTULHO, 0);
					if (laje) {
						r.peca(s, lado, alto, Material.LAJE_DE_ENTULHO, 0);
					}
				}
			}
		}
	}

	/**
	 * O afundamento (só na rasa): o funil do teto do túnel até o topo da pista, com raio 1 no teto e 2 na pista (mais largo
	 * em cima: a areia do aterro fica apoiada), centrado a 3,5 do eixo, dentro das faixas de rolamento (lado de 1,5 a 5,5);
	 * o entulho em cone no túnel e no funil, até 3 abaixo do asfalto no meio.
	 */
	private static void afundamento(Ref r, Desabamento dz) {
		Linha l = r.l();
		int meio = dz.meio();
		double lc = dz.lado() * 3.5;
		int[] f = noChunk(r, dz.s0() - 1, dz.s1() + 1, -5, 5);
		if (f == null) {
			return;
		}
		for (int s = f[0]; s <= f[1]; s++) {
			int topo = l.topoEm(s);
			int y = Math.floorDiv(topo, 16);
			double asf = l.asfaltoEm(s);
			int h = (int) Math.floor(asf);
			int hTopo = asf - h >= 0.5 ? h + 1 : h;
			int teto = y + 6;
			for (int lado = f[2]; lado <= f[3]; lado++) {
				double dist = Math.hypot(s - meio, lado - lc);
				// o monte no túnel, mais alto debaixo do buraco
				if (Math.abs(lado) <= 4) {
					int alto = y + 5 - (int) Math.floor(dist * 0.8);
					if (alto >= y) {
						r.peca(s, lado, y, alto, Material.ENTULHO, 0);
					}
					r.casca(s, lado, teto, teto, Material.CONCRETO_RACHADO, 0);
				}
				if (dist > 2.0 || Math.abs(lado) < 2 || Math.abs(lado) > 5) {
					continue;
				}
				// o funil: o vão de y0 (onde o raio, de 1 no teto a 2 na pista, alcança a coluna) até o topo da pista
				int altura = Math.max(1, hTopo - teto);
				int y0 = dist <= 1.0 ? teto : teto + (int) Math.ceil((dist - 1.0) * altura);
				if (y0 > hTopo) {
					continue;
				}
				r.vao(s, lado, y0, hTopo);
				r.peca(s, lado, hTopo + 1, hTopo + 1, Material.LIMPAR_ACIMA, 0);
				int entulho = hTopo - 3 - (int) Math.floor(2 * dist);
				if (entulho >= y0) {
					r.peca(s, lado, y0, entulho, Material.ENTULHO, 0);
				}
			}
		}
	}

	/** A ponta da estação que caiu: o entulho em rampa até o teto, contra a parede do fim; o teto rachado; o vergalhão no começo. */
	private static void pontaCaida(Ref r, Estacao e) {
		Linha l = r.l();
		int lado = e.pontaCaida();
		int comp = e.pontaComprimento();
		int de = e.s() + lado * (PlantaDoMetro.MEIA_CAIXA - comp);
		int ate = e.s() + lado * (PlantaDoMetro.MEIA_CAIXA - 1);
		int largura = l.classe() == Classe.RASA ? 7 : 6;
		int[] f = noChunk(r, Math.min(de, ate), Math.max(de, ate), -largura, largura);
		if (f == null) {
			return;
		}
		int y = Math.floorDiv(e.topo(), 16);
		// o salão vai até Y + 5 na rasa e na baldeação da funda (sem mezanino), e até Y + 7 na funda com o mezanino
		int tetoDoVao = l.classe() == Classe.RASA || e.baldeacao() ? y + 5 : y + 7;
		for (int s = f[0]; s <= f[1]; s++) {
			int k = Math.abs(s - de) + 1;
			int alto = y - 1 + (int) Math.round((double) k / comp * (tetoDoVao - y + 1));
			for (int ld = f[2]; ld <= f[3]; ld++) {
				r.casca(s, ld, tetoDoVao + 1, tetoDoVao + 1, Material.CONCRETO_RACHADO, 0);
				if (alto >= y) {
					r.peca(s, ld, y, Math.min(alto, tetoDoVao), Material.ENTULHO, 0);
				}
				if (k == 1 && Math.abs(ld) % 3 == 1 && alto < tetoDoVao - 1) {
					r.peca(s, ld, tetoDoVao, Material.VERGALHAO, 1);
				}
			}
		}
	}

	/** A semente misturada da coluna (para quem precisar de um sorteio estável por coluna fora do plano). */
	static long mistura(long a) {
		return Povoados.mistura(a);
	}

	// ======================================================= o metrô da 2R (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026)
	// A catraca de verdade no lugar da grade (RU 25 ◆), o portão de serviço na ponta da linha, as máquinas de bilhetes do mezanino e do patamar
	// da rasa, o guichê da bilheteria (RU 26) e o portão sanfonado na passagem do acesso (RU 29 ◆). ⚑ Os números são proposta do agente. Na
	// regra de antes (RegraDa2R), o plano é o de antes, coluna a coluna (o MetroDa2RTest).

	/** O sal da 2R no metrô (o da rua da 2R; os canais 2280 a 2299). */
	static final long SAL_DA_2R = Sinalizacao.SAL_DA_RUA_2R;
	static final int C_CATRACA = 2280, C_SERVICO = 2281, C_ESTADO_DO_SERVICO = 2282, C_MAQUINAS = 2283, C_QUANTAS = 2284, C_ESTADO_DA_MAQUINA = 2285,
			C_GUICHE = 2286, C_SANFONADO = 2287, C_ESTADO_DO_SANFONADO = 2288, C_COR_DO_SANFONADO = 2289, C_FECHO = 2290, C_MAQUINA_DA_RASA = 2291,
			C_ESTADO_DA_MAQUINA_DA_RASA = 2292, C_CATRACAS_DA_RASA = 2293, C_ESTADO_DA_CATRACA_DA_RASA = 2294, C_QUANTAS_DA_RASA = 2295;
	/** As chances (⚑): as máquinas em 60% dos mezaninos e em 30% dos patamares da rasa; o sanfonado em 35% dos acessos; as catracas da rasa, 40%. */
	static final double MAQUINAS_NO_MEZANINO = 0.60, MAQUINA_NA_RASA = 0.30, SANFONADO = 0.35, CATRACAS_NA_RASA = 0.40;

	/** Os estados do portão sanfonado (BlocosDaRua2R: na ordem). */
	public static final int FECHADO = 0, MEIO = 1, ABERTO = 2, ARROMBADO = 3, CAIDO = 4, CADEADO_CORTADO = 5;

	/** O dado da 2R no metrô: a semente (da estação ou do acesso) misturada com o sal próprio. */
	static double d2r(PlantaDoMetro m, long a, long b, long canal) {
		return m.dado(Povoados.mistura(a ^ SAL_DA_2R), b, canal);
	}

	/** O estado da catraca pelo sorteio: inteira 35%, o braço caído 25%, sem o braço 15%, a tampa aberta 15%, arrancada 7%, tombada 3%. */
	static int estadoDaCatraca(double u) {
		return u < 0.35 ? 0 : u < 0.60 ? 1 : u < 0.75 ? 2 : u < 0.90 ? 3 : u < 0.97 ? 4 : 5;
	}

	/** O estado da máquina pelo sorteio: inteira 30%, a tela estilhaçada 30%, arrombada 25%, tombada 10%, sem a frente 5%. */
	static int estadoDaMaquina(double u) {
		return u < 0.30 ? 0 : u < 0.60 ? 1 : u < 0.85 ? 2 : u < 0.95 ? 3 : 4;
	}

	/** O estado do guichê da bilheteria: o vidro inteiro 40%, trincado 35%, sem o vidro 25%. */
	static int estadoDoGuiche(PlantaDoMetro m, Estacao e) {
		double u = d2r(m, e.semente(), 3, C_GUICHE);
		return u < 0.40 ? 0 : u < 0.75 ? 1 : 2;
	}

	/** O lado (+1 ou −1) da vaga a 7 da linha de catracas onde fica o portão de serviço (a ponta da linha). */
	static int ladoDoServico(PlantaDoMetro m, Estacao e) {
		return d2r(m, e.semente(), 0, C_SERVICO) < 0.5 ? 1 : -1;
	}

	/**
	 * As MÁQUINAS DE BILHETES do mezanino (a mesma conta do plano e da base 10): em MAQUINAS_NO_MEZANINO dos mezaninos, de 2 a 4 em fila,
	 * encostadas na parede do OUTRO lado da bilheteria, na parte de fora da linha de catracas (ds × o lado da bilheteria de 19 a 22), viradas
	 * para o meio; nenhuma onde um acesso chega. Cada célula: {ds, lado, cima (0 ou 1), estado}; a tombada deita para o meio (a parte de cima
	 * na coluna 6, no mesmo piso). Vazia na regra de antes, na rasa e na baldeação.
	 */
	public static List<int[]> maquinasDoMezanino(PlantaDoMetro m, Estacao e) {
		List<int[]> l = new ArrayList<>();
		if (!com.devilsden.ruinas.cidade.RegraDa2R.ativa() || e.baldeacao() || m.linhas().get(e.linha()).classe() != Classe.FUNDA
				|| d2r(m, e.semente(), 1, C_MAQUINAS) >= MAQUINAS_NO_MEZANINO) {
			return l;
		}
		Ref r = new Ref(null, m, m.linhas().get(e.linha()));
		int lb = e.ladoDaBilheteria();
		int n = 2 + (int) (d2r(m, e.semente(), 2, C_QUANTAS) * 3);
		int parede = -7 * lb;
		for (int i = 0; i < n; i++) {
			int ds = lb * (19 + i);
			int s = e.s() + ds;
			if (noAcesso(r, s, parede) || noAcesso(r, s, parede + lb) || noAcesso(r, s, -8 * lb)) {
				continue;
			}
			if (e.pontaCaida() != 0 && ds * e.pontaCaida() > PlantaDoMetro.MEIA_CAIXA - 3 - e.pontaComprimento()) {
				continue;
			}
			int estado = estadoDaMaquina(d2r(m, e.semente(), 8 + i, C_ESTADO_DA_MAQUINA));
			l.add(new int[] {ds, parede, 0, estado});
			l.add(new int[] {ds, estado == 3 ? parede + lb : parede, 1, estado});
		}
		return l;
	}

	/**
	 * O PORTÃO SANFONADO do acesso (RU 29 ◆; a mesma conta do plano e da base 10): {estado, cor, a ponta do fecho invertida (0 ou 1)}, ou null.
	 * Em SANFONADO dos acessos que não estão entulhados: fechado com o cadeado 20%, o cadeado cortado 5%, meio aberto 25%, aberto 30%,
	 * arrombado 15%, caído no chão 5%. Nunca fecha o último acesso aberto da estação (a regra da única entrada): se nenhum outro acesso dela
	 * fica aberto (os entulhados e os fechados não contam), o fechado fica meio aberto.
	 */
	public static int[] portaoDoAcesso(PlantaDoMetro m, Acesso a) {
		int[] cru = portaoCru(m, a);
		if (cru == null || !fecha(cru[0])) {
			return cru;
		}
		// os outros acessos da mesma estação, na ordem da lista: o fechado vale só se sobra um aberto contando os fechados que vieram antes
		boolean abertoDepois = false;
		boolean abertoAntes = false;
		boolean antes = true;
		for (Acesso b : m.acessos()) {
			if (b == a) {
				antes = false;
				continue;
			}
			if (b.estacao() != a.estacao() || b.entulhado()) {
				continue;
			}
			int[] pb = portaoCru(m, b);
			boolean aberto = pb == null || !fecha(pb[0]);
			if (aberto && antes) {
				abertoAntes = true;
			} else if (antes) {
				// um fechado antes deste: ele vale (é ele que conta primeiro); este só fecha se ainda sobra um aberto
				continue;
			} else if (aberto) {
				abertoDepois = true;
			}
		}
		return abertoAntes || abertoDepois ? cru : new int[] {MEIO, cru[1], cru[2]};
	}

	/** O estado fecha a passagem (o fechado com o cadeado e o do cadeado cortado, ainda encostado)? */
	static boolean fecha(int estado) {
		return estado == FECHADO || estado == CADEADO_CORTADO;
	}

	private static int[] portaoCru(PlantaDoMetro m, Acesso a) {
		if (!com.devilsden.ruinas.cidade.RegraDa2R.ativa() || a.entulhado() || d2r(m, a.semente(), 1, C_SANFONADO) >= SANFONADO) {
			return null;
		}
		double u = d2r(m, a.semente(), 2, C_ESTADO_DO_SANFONADO);
		int estado = u < 0.20 ? FECHADO : u < 0.25 ? CADEADO_CORTADO : u < 0.50 ? MEIO : u < 0.80 ? ABERTO : u < 0.95 ? ARROMBADO : CAIDO;
		return new int[] {estado, (int) (d2r(m, a.semente(), 3, C_COR_DO_SANFONADO) * 3), d2r(m, a.semente(), 4, C_FECHO) < 0.5 ? 1 : 0};
	}

	/** A célula (a parte de 0 a 2 ao longo da passagem, a linha de 0 a 2 de baixo para cima) do portão sanfonado tem bloco? */
	public static boolean celulaDoPortao(int estado, int parte, int linha) {
		return switch (estado) {
			case MEIO -> parte >= 1 || linha == 2;
			case ABERTO -> parte == 2 || linha == 2;
			case CAIDO -> linha == 0;
			default -> true;
		};
	}

	/** As catracas da passagem do acesso da estação RASA (a linha curta, RU 25): quantas (0, 2 ou 3), em CATRACAS_NA_RASA dos acessos dela. */
	public static int catracasDaRasa(PlantaDoMetro m, Acesso a) {
		if (!com.devilsden.ruinas.cidade.RegraDa2R.ativa() || a.entulhado() || m.linhas().get(a.linha()).classe() != Classe.RASA
				|| d2r(m, a.semente(), 5, C_CATRACAS_DA_RASA) >= CATRACAS_NA_RASA) {
			return 0;
		}
		return d2r(m, a.semente(), 6, C_QUANTAS_DA_RASA) < 0.5 ? 2 : 3;
	}

	/** As fileiras (u) das catracas da rasa: as duas pontas, ou as três. */
	public static int[] fileirasDasCatracas(int n) {
		return n == 3 ? new int[] {0, 1, 2} : n == 2 ? new int[] {0, 2} : new int[0];
	}

	/** A máquina de bilhetes do patamar de baixo da RASA (u = 1, encostada na parede de fora): o estado, ou −1 (sem). */
	public static int maquinaDaRasa(PlantaDoMetro m, Acesso a) {
		if (!com.devilsden.ruinas.cidade.RegraDa2R.ativa() || a.entulhado() || m.linhas().get(a.linha()).classe() != Classe.RASA
				|| d2r(m, a.semente(), 7, C_MAQUINA_DA_RASA) >= MAQUINA_NA_RASA) {
			return -1;
		}
		return estadoDaMaquina(d2r(m, a.semente(), 8, C_ESTADO_DA_MAQUINA_DA_RASA));
	}

	/**
	 * O que a 2R põe no acesso: o PORTÃO SANFONADO na coluna 9 da passagem (as fileiras 0 a 2, as linhas 0 a 2 do vão), as CATRACAS da rasa na
	 * coluna 8 (a parede da estação) e a MÁQUINA DE BILHETES no patamar de baixo da rasa (a fileira 1, a coluna 3 da escada, encostada na parede
	 * de fora). No piso de meio bloco, debaixo de cada peça, a calçada inteira no lugar da laje (a soleira: o piso dela fica meio bloco acima).
	 */
	private static void acesso2R(Ref r, Acesso a) {
		double p = a.piso();
		int f = (int) Math.floor(p + 1e-9);
		boolean laje = p - f >= 0.5 - 1e-9;
		int piso = laje ? f + 1 : f;
		int sig = a.lado();
		int d = a.sentido();
		int lmin = a.ladoDe();
		int[] pt = portaoDoAcesso(r.m(), a);
		if (pt != null) {
			for (int u = 0; u <= 2; u++) {
				int s = a.s0() + d * u;
				int lado = sig * lmin;
				int parte = pt[2] == 1 ? 2 - u : u;
				if (laje && celulaDoPortao(pt[0], parte, 0)) {
					r.peca(s, lado, f, Material.CALCADA, 0);
				}
				for (int linha = 0; linha <= 2; linha++) {
					if (celulaDoPortao(pt[0], parte, linha)) {
						r.peca(s, lado, piso + linha, Material.SANFONADO, pt[0] | parte << 3 | linha << 5 | pt[1] << 7 | r.frente(0, -sig) << 9);
					}
				}
			}
		}
		for (int u : fileirasDasCatracas(catracasDaRasa(r.m(), a))) {
			int s = a.s0() + d * u;
			int lado = sig * (lmin - 1);
			if (laje) {
				r.peca(s, lado, f, Material.CALCADA, 0);
			}
			r.peca(s, lado, piso, Material.CATRACA, estadoDaCatraca(d2r(r.m(), a.semente(), 16 + u, C_ESTADO_DA_CATRACA_DA_RASA)) | r.frente(0, -sig) << 3);
		}
		int mq = maquinaDaRasa(r.m(), a);
		if (mq >= 0) {
			int s = a.s0() + d;
			int cor = r.l().cor();
			int frente = r.frente(0, -sig);
			int lado = sig * (lmin + 3);
			if (laje) {
				r.peca(s, lado, f, Material.CALCADA, 0);
			}
			r.peca(s, lado, piso, Material.MAQUINA, mq | cor << 3 | frente << 6);
			if (mq == 3) {
				int lado2 = sig * (lmin + 2);
				if (laje) {
					r.peca(s, lado2, f, Material.CALCADA, 0);
				}
				r.peca(s, lado2, piso, Material.MAQUINA, mq | cor << 3 | 1 << 5 | frente << 6);
			} else {
				r.peca(s, lado, piso + 1, Material.MAQUINA, mq | cor << 3 | 1 << 5 | frente << 6);
			}
		}
	}

	/**
	 * A célula (u, j) do acesso (j −1 a coluna 8, 0 a 9, 1 a 3 a escada; a base 10) tem uma peça da 2R no piso (o portão sanfonado, a catraca da
	 * rasa, a máquina do patamar)? A base 10 a tira do chão livre.
	 */
	public static boolean ocupadaNoAcesso2R(PlantaDoMetro m, Acesso a, int u, int j) {
		if (!com.devilsden.ruinas.cidade.RegraDa2R.ativa() || u < 0 || u > 2) {
			return false;
		}
		if (j == 0) {
			int[] pt = portaoDoAcesso(m, a);
			return pt != null && celulaDoPortao(pt[0], pt[2] == 1 ? 2 - u : u, 0);
		}
		if (j == -1) {
			for (int k : fileirasDasCatracas(catracasDaRasa(m, a))) {
				if (k == u) {
					return true;
				}
			}
			return false;
		}
		int mq = maquinaDaRasa(m, a);
		return mq >= 0 && u == 1 && (j == 3 || mq == 3 && j == 2);
	}

	/** A célula (ds, lado) do mezanino tem uma máquina de bilhetes (a base 10 a tira do chão livre)? */
	public static boolean maquinaNoMezanino(PlantaDoMetro m, Estacao e, int ds, int lado) {
		for (int[] mq : maquinasDoMezanino(m, e)) {
			if (mq[0] == ds && mq[1] == lado) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Uma peça da 2R no metrô, no mundo (para o /dd rua2r e as contas): o tipo, o bloco de baixo dela, o estado, a estação e a FRENTE (fx, fz:
	 * o passo de um bloco para o lado de onde se vê a peça de frente; a catraca e o portão de serviço, para fora da área paga; a máquina e o
	 * guichê, para o meio do vão; o sanfonado e o da rasa, para o lado da estação).
	 */
	public record Peca2R(String tipo, int x, int y, int z, int estado, int estacao, int fx, int fz) {
	}

	/** O passo de um bloco ao longo da linha (s + 1) e de lado (lado + 1), na fileira s. */
	private static int[] aoLongo(Linha li, int s) {
		return new int[] {Integer.signum(li.x(s + 1, 0) - li.x(s, 0)), Integer.signum(li.z(s + 1, 0) - li.z(s, 0))};
	}

	private static int[] deLado(Linha li, int s) {
		return new int[] {Integer.signum(li.x(s, 1) - li.x(s, 0)), Integer.signum(li.z(s, 1) - li.z(s, 0))};
	}

	/**
	 * Todas as peças da 2R no metrô da cidade (a mesma conta do plano, sem pôr nada): cada catraca do mezanino, cada máquina (o bloco de
	 * baixo), o guichê (o de baixo), o portão sanfonado (a parte do meio da linha de baixo ou, no aberto, o feixe), as catracas e a máquina da
	 * rasa. O y é o do bloco da peça.
	 */
	public static List<Peca2R> pecasDa2R(PlantaDoMetro m) {
		List<Peca2R> l = new ArrayList<>();
		if (!com.devilsden.ruinas.cidade.RegraDa2R.ativa()) {
			return l;
		}
		for (int k = 0; k < m.estacoes().size(); k++) {
			Estacao e = m.estacoes().get(k);
			Linha li = m.linhas().get(e.linha());
			int y = Math.floorDiv(e.topo(), 16);
			boolean mezanino = li.classe() == Classe.FUNDA && !e.baldeacao();
			if (!mezanino) {
				continue;
			}
			Ref rf = new Ref(null, m, li);
			int[] ao = aoLongo(li, e.s());
			int[] dl = deLado(li, e.s());
			if (e.catracas()) {
				int ls = 7 * ladoDoServico(m, e);
				for (int ds : new int[] {-17, 17}) {
					int sd = Integer.signum(ds);
					for (int lado = -6; lado <= 6; lado += 2) {
						l.add(new Peca2R("catraca", li.x(e.s() + ds, lado), y + 10, li.z(e.s() + ds, lado),
								estadoDaCatraca(d2r(m, e.semente(), (long) ds * 32 + lado, C_CATRACA)), k, sd * ao[0], sd * ao[1]));
					}
					// o portão de serviço (a mesma conta do plano: fora dos acessos)
					if (!noAcesso(rf, e.s() + ds, ls) && !noAcesso(rf, e.s() + ds, 8 * Integer.signum(ls))) {
						double u = d2r(m, e.semente(), ds, C_ESTADO_DO_SERVICO);
						l.add(new Peca2R("portao_de_servico", li.x(e.s() + ds, ls), y + 10, li.z(e.s() + ds, ls), u < 0.30 ? 0 : u < 0.90 ? 1 : 2, k,
								sd * ao[0], sd * ao[1]));
					}
				}
			}
			for (int[] mq : maquinasDoMezanino(m, e)) {
				if (mq[2] == 0) {
					int sl = -Integer.signum(mq[1]);
					l.add(new Peca2R("maquina", li.x(e.s() + mq[0], mq[1]), y + 10, li.z(e.s() + mq[0], mq[1]), mq[3], k, sl * dl[0], sl * dl[1]));
				}
			}
			if (e.bilheteria()) {
				int lb = e.ladoDaBilheteria();
				boolean noCaminho = false;
				Ref r = new Ref(null, m, li);
				for (int ds = 18; ds <= 22 && !noCaminho; ds++) {
					for (int lado = 5; lado <= 8; lado++) {
						noCaminho |= noAcesso(r, e.s() + ds * lb, lado * lb);
					}
				}
				if (!noCaminho) {
					l.add(new Peca2R("guiche", li.x(e.s() + 20 * lb, 5 * lb), y + 11, li.z(e.s() + 20 * lb, 5 * lb), estadoDoGuiche(m, e), k, -lb * dl[0],
							-lb * dl[1]));
				}
			}
		}
		for (Acesso a : m.acessos()) {
			Linha li = m.linhas().get(a.linha());
			double p = a.piso();
			int f = (int) Math.floor(p + 1e-9);
			int piso = p - f >= 0.5 - 1e-9 ? f + 1 : f;
			int[] dl = deLado(li, a.s0());
			int sl = -Integer.signum(a.lado());
			int[] pt = portaoDoAcesso(m, a);
			if (pt != null) {
				int u = pt[0] == ABERTO ? (pt[2] == 1 ? 0 : 2) : 1;
				int s = a.s0() + a.sentido() * u;
				l.add(new Peca2R("sanfonado", li.x(s, a.lado() * a.ladoDe()), piso, li.z(s, a.lado() * a.ladoDe()), pt[0], a.estacao(), sl * dl[0],
						sl * dl[1]));
			}
			for (int u : fileirasDasCatracas(catracasDaRasa(m, a))) {
				int s = a.s0() + a.sentido() * u;
				l.add(new Peca2R("catraca_da_rasa", li.x(s, a.lado() * (a.ladoDe() - 1)), piso, li.z(s, a.lado() * (a.ladoDe() - 1)),
						estadoDaCatraca(d2r(m, a.semente(), 16 + u, C_ESTADO_DA_CATRACA_DA_RASA)), a.estacao(), sl * dl[0], sl * dl[1]));
			}
			int mq = maquinaDaRasa(m, a);
			if (mq >= 0) {
				int s = a.s0() + a.sentido();
				l.add(new Peca2R("maquina_da_rasa", li.x(s, a.lado() * (a.ladoDe() + 3)), piso, li.z(s, a.lado() * (a.ladoDe() + 3)), mq, a.estacao(),
						sl * dl[0], sl * dl[1]));
			}
		}
		return l;
	}
}

