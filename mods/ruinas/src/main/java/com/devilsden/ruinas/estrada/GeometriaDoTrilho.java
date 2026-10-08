package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.estrada.FormasDoTrilho.Forma;

/**
 * A geometria do trilho (M4A1a): as CAIXAS que o modelo de cada bloco da ferrovia desenha, em px dentro do bloco (x e z
 * de 0 a 16, y a partir do pé do bloco). Conta pura, sem nada do Minecraft: o cliente transforma as caixas em
 * elementos de modelo (ModelosDosTrilhos), e os testes conferem a emenda, a esquadria, o sinal do giro e o alcance.
 *
 * <b>A bitola larga</b> (a escolha do dono, 07/10/2026: "Deixe o trilho com 3 blocos de largura, criando um bloco único
 * para ele"): 24 px entre os eixos dos trilhos (1,5 m), dormentes de 40 px (2,5 m). ⚑ {@link #MEIA_BITOLA} é a constante
 * ÚNICA da bitola: o TRILHO, a passagem, o para-choque e (no M4A1b) os truques dos trens leem daqui.
 *
 * <b>O bloco dono</b> desenha, por cima do lastro: os dormentes (1 px acima do lastro), os dois trilhos (2 × 2 px, em cima
 * dos dormentes) e a LAJE do lastro, a cama da via na largura da coroa ({@link #MEIA_LAJE} de cada lado do eixo: as
 * colunas vizinhas da coroa ficam 1 ou 2 px abaixo dela, {@link #topoDaVizinha}). O desenho passa até 1,6 bloco para as
 * colunas vizinhas.
 *
 * <b>A via contínua</b> (o ajuste do dono de 07/10/2026, antes do M4A2: "É essencial que a transição entre blocos em níveis
 * diferentes seja fluida"): o topo do lastro do dono não é mais plano. Ele sobe em linha reta, ao longo do eixo, da altura
 * na borda de ENTRADA do passo (a ponta −u da forma) até a da borda de SAÍDA (a +u), e o dono vizinho começa exatamente na
 * altura em que este acaba: as bordas são px inteiros, a mesma conta dos dois lados (ObrasDoTrilho.topoNaBorda). Cada
 * caixa leva o gradiente do plano (gx, gz: px de subida por px andado), e o cliente inclina os vértices
 * ({@link #deformar}): o lastro, os dormentes e os trilhos sobem juntos, também através da divisa vertical dos blocos (o
 * bloco cujo topo chega a 17 px encontra o vizinho que começa em 1 px do bloco de cima). Na dobra, cada meio passo tem o
 * seu plano, com a mesma subida por px de eixo; a laje dos dois meios se encontra na meia-esquadria do vértice.
 * O estado do bloco guarda o NÍVEL (o topo mais baixo das duas bordas, de 2 a 17 px acima do pé do bloco:
 * {@link #linhaDoDono}, {@link #nivelDoDono}) e a RAMPA (saída − entrada, em px: −2 a 2 na reta, −1 a 1 na curva).
 * As colunas de camadas (as vizinhas, o lastro e o cascalho) continuam de 2 em 2 px: {@link #blocoDoTopo} e
 * {@link #nivelDoTopo}.
 *
 * <b>O sinal do giro</b> ({@link #anguloDoJogo}, a lição a-convencao-do-sinal-mora-num-lugar-so): uma caixa nasce ao
 * longo de +x e gira em volta do eixo +y do jogo pelo ângulo dado; o giro do jogo (FaceBakery, Quaternionf.rotationAxis)
 * leva +x para (cos a, −sen a), então o ângulo que leva +x para (ux, uz) é −atan2(uz, ux). Escrito AQUI e só aqui; o
 * teste confere a diagonal (1, 1) pelos cantos.
 */
public final class GeometriaDoTrilho {
	/** Metade da bitola: o eixo de cada trilho a 12 px do eixo da via (24 px = 1,5 m entre os eixos). */
	public static final double MEIA_BITOLA = 12;
	public static final double TRILHO_LARGO = 2;
	public static final double TRILHO_ALTO = 2;
	/** Metade do comprimento do dormente: 20 px do eixo, 2,5 m de ponta a ponta. */
	public static final double MEIO_DORMENTE = 20;
	public static final double DORMENTE_LARGO = 4;
	/** O dormente aparece 1 px acima do lastro (o resto, enterrado). */
	public static final double DORMENTE_ALTO = 1;
	/** O topo do trilho, acima do topo do lastro (px). */
	public static final double TOPO_DO_TRILHO = DORMENTE_ALTO + TRILHO_ALTO;
	/** Os dormentes das formas de curva ficam 0,05 px abaixo: onde um dormente da curva cruza um da reta (a agulha), não brigam. */
	public static final double ABAIXO_NA_CURVA = 0.05;
	/**
	 * A laje das formas de curva fica 0,2 px abaixo (proposta do agente, a via contínua): na agulha, a laje do desvio (uma
	 * corda) passa por cima da da linha (uma reta) por uns 10 blocos, no mesmo plano, e as duas brigariam (0,05 px ainda
	 * pisca de longe). Na emenda de uma reta com uma corda da mesma via sobra um degrau de 0,2 px na laje, que não se vê; o
	 * trilho emenda exato (ele não desce na curva).
	 */
	public static final double ABAIXO_DA_LAJE_NA_CURVA = 0.2;
	/** A espessura de uma camada do lastro (px) e quantos níveis cabem no bloco do trilho (0 a 7). */
	public static final int CAMADA = 2;
	public static final int NIVEIS = 8;
	/** Na passagem de nível, o boleto embutido fica 0,1 px acima do piso (sem brigar com o asfalto vizinho). */
	public static final double ACIMA_DO_PISO = 0.1;
	/** O sulco escuro do lado de dentro de cada trilho embutido (px). */
	public static final double SULCO_LARGO = 1;
	/** O desvio lateral do trilho flambado, no meio do passo (px; proposta do agente). */
	public static final double FLAMBAGEM = 1.5;
	/** O para-choque: os postes (4 × 4 × 12 px) atrás da viga (40 × 6 × 4 px), na altura do engate (o estudo). */
	public static final double POSTE_LADO = 4;
	public static final double POSTE_ALTO = 12;
	public static final double VIGA_ALTA = 6;
	/** O trilho solto: o pedaço de 28 px (1,75 bloco) e a inclinação do erguido (encostado). Proposta do agente. */
	public static final double TRILHO_SOLTO = 28;
	public static final double INCLINACAO_DO_ERGUIDO = 22.5;
	/**
	 * Os rumos do trilho solto: 16, de 22,5 em 22,5° na volta inteira. O erguido não é simétrico (a ponta levantada vai
	 * para o rumo): com 8 em meia volta, todo trilho encostado do mundo apontaria para o mesmo lado da bússola (⛑ 07/10/2026,
	 * a revisão da rodada 1b; nada-com-cara-de-padrao).
	 */
	public static final int RUMOS_DO_TRILHO_SOLTO = 16;
	/**
	 * Acima deste vão (px) entre os dormentes dos dois lados do vértice da dobra, entra um dormente no meio dele (proposta
	 * do agente: o passo normal vai de 7,5 a 10 px; só as dobras com a diagonal passam disto, com 12,5).
	 */
	public static final double VAO_NO_VERTICE = 11;
	/**
	 * A laje do lastro do dono vai até isto (px) de cada lado do eixo: a coroa (1,5 bloco) mais meio px, para a face de lado
	 * da laje ficar na frente da face de lado da vizinha (o mesmo plano, na reta, brigaria). Proposta do agente.
	 */
	public static final double MEIA_LAJE = 24.5;
	/** A laje em faixas de no máximo isto (px) de largura e de comprimento: a textura do lastro não estica (a UV vai de 0 a 16). */
	public static final double FAIXA_DA_LAJE = 17;
	/** A laje cobre uma coluna se entra nela mais do que isto (px; {@link #colunasDaLaje}): o toque na divisa não conta. */
	public static final double DENTRO_DA_COLUNA = 1e-3;
	/** O topo do lastro do dono fica de NIVEL_DO_DONO_DE a NIVEL_DO_DONO_DE + NIVEIS_DO_DONO − 1 px (2 a 17) acima do pé do bloco dele. */
	public static final int NIVEL_DO_DONO_DE = 2;
	public static final int NIVEIS_DO_DONO = 16;
	/** A rampa (px, saída − entrada) que o estado guarda: até 2 na reta (o metrô, 1 em 8: 2 px por bloco), até 1 na curva (1 em 30). */
	public static final int RAMPA_DA_RETA = 2;
	public static final int RAMPA_DA_CURVA = 1;
	/** O para-choque (sempre plano): a altura a (0 a 7) é o topo do lastro em NIVEL_DO_DONO_DE + 2·a px. */
	public static final int ALTURAS_DO_PARA_CHOQUE = 8;
	/**
	 * A caixa da OCLUSÃO dos donos (o TRILHO, o TRILHO_NA_CURVA e o PARA_CHOQUE) vai no máximo até aqui (px): nunca o bloco
	 * cheio. Com 16 ou 17 px a caixa do lastro é o bloco cheio, e o jogo trata o bloco como opaco (isSolidRender, a luz 0
	 * guardada na posição dele); o modelo da via, sem a oclusão de ambiente, acende pela luz da própria posição toda face que
	 * o jogo não chama de rente (as inclinadas, as das caixas giradas e, desde a luz da via, as de lado:
	 * {@link #inclinarParaALuz}), e elas sairiam escuras: a divisa da rampa, o pátio inteiro (nível 16) e o para-choque de
	 * altura 7 (⛑ 07/10/2026, a revisão da via contínua; antes o nível ia só até 14 px). A colisão e o apoio continuam até o
	 * nível.
	 */
	public static final int TOPO_DA_OCLUSAO = 15;
	/**
	 * ⚑ A LUZ DA VIA (⛑ 07/10/2026, as fotos da divisa): quanto (px) o cliente leva PARA DENTRO da caixa uma aresta de toda
	 * face da via que não olha para cima e fica paralela ao eixo da direção dela ({@link #inclinarParaALuz}). 1/128 px (1/2048
	 * de bloco), e passa folgado do 1e-5 de bloco com que o Indigo da Fabric API chama duas coordenadas de iguais
	 * (GeometryHelper.isQuadParallelToFace, Mth.equal; o jogo compara exato). Não se vê porque é para dentro: a aresta movida
	 * fica atrás da face vizinha da caixa, que não se move naquela aresta, e debaixo do topo (para fora, abria uma fresta em
	 * cada aresta de cada caixa: a revisão da luz da via, 08/10/2026).
	 */
	public static final double INCLINACAO_DA_LUZ = 1.0 / 128;

	/** A peça de cada caixa: escolhe a textura e as faixas de UV. LAJE: a laje do lastro do dono (a cama da coroa). */
	public enum Peca { LASTRO, DORMENTE, DORMENTE_PODRE, TRILHO, TALA, PISO, TRILHO_EMBUTIDO, SULCO, POSTE, VIGA, LAJE }

	/** As faces de uma caixa, no referencial dela (o comprimento ao longo de +x): OESTE é a ponta de trás, LESTE a da frente. */
	public enum Lado { CIMA, BAIXO, NORTE, SUL, OESTE, LESTE }

	/** As variantes do bloco TRILHO (sorteadas pela posição no cliente, com peso). */
	public enum Variante { NORMAL, PODRE, FALTANDO, JUNTA, FLAMBADO }

	/**
	 * Uma caixa: o meio da base (cx, y0, cz), comprida ao longo de (ux, uz) (unitário), 'largura' de través e 'altura'
	 * para cima. 'inclinacao' (graus, quase sempre 0) gira a caixa em volta do eixo z, pela aresta de baixo da ponta de
	 * trás: só no trilho solto erguido, e então (ux, uz) = (1, 0) e o rumo vai no giro do modelo inteiro.
	 * A via contínua: (gx, gz) é o gradiente do plano da via (px de subida por px andado em x e em z): todo vértice da caixa
	 * sobe gx·(x − cx) + gz·(z − cz), e y0 é a base no meio (cx, cz). 'vertice' (só na laje da dobra, senão null): {vx, vz,
	 * ax, az, bx, bz, ponta}: o vértice da dobra, as direções dos dois meios passos (a que chega e a que sai) e a ponta da
	 * caixa que fica nele (+1 a da frente, −1 a de trás); os cantos dessa ponta vão para a meia-esquadria ({@link #deformar}).
	 */
	public record Caixa(double cx, double y0, double cz, double ux, double uz, double comprimento, double largura, double altura, Peca peca,
			double inclinacao, double gx, double gz, double[] vertice) {
		public Caixa(double cx, double y0, double cz, double ux, double uz, double comprimento, double largura, double altura, Peca peca,
				double inclinacao) {
			this(cx, y0, cz, ux, uz, comprimento, largura, altura, peca, inclinacao, 0, 0, null);
		}

		public Caixa(double cx, double y0, double cz, double ux, double uz, double comprimento, double largura, double altura, Peca peca) {
			this(cx, y0, cz, ux, uz, comprimento, largura, altura, peca, 0);
		}

		/** A caixa é plana (nenhum vértice sobe nem anda)? Então o cliente a assa como um elemento comum. */
		public boolean plana() {
			return this.gx == 0 && this.gz == 0 && this.vertice == null;
		}

		/** A base da caixa (px) acima do ponto (x, z), pelo plano (no meio, y0). */
		public double baseEm(double x, double z) {
			return this.y0 + this.gx * (x - this.cx) + this.gz * (z - this.cz);
		}

		/** O topo da caixa (px) acima do ponto (x, z), pelo plano. */
		public double topoEm(double x, double z) {
			return this.baseEm(x, z) + this.altura;
		}

		public float anguloDoJogo() {
			return GeometriaDoTrilho.anguloDoJogo(this.ux, this.uz);
		}

		/** Sem giro nenhum (ao longo de x). */
		public boolean alinhada() {
			return this.ux == 1 && this.uz == 0 && this.inclinacao == 0;
		}

		/** Os 4 cantos vistos de cima (x, z), na ordem: trás-direita, frente-direita, frente-esquerda, trás-esquerda. */
		public double[][] cantos() {
			double mx = this.ux * this.comprimento / 2, mz = this.uz * this.comprimento / 2;
			double nx = -this.uz * this.largura / 2, nz = this.ux * this.largura / 2;
			return new double[][] {{this.cx - mx + nx, this.cz - mz + nz}, {this.cx + mx + nx, this.cz + mz + nz},
					{this.cx + mx - nx, this.cz + mz - nz}, {this.cx - mx - nx, this.cz - mz - nz}};
		}

		/** As duas pontas do eixo da caixa (x, z): a de trás e a da frente. */
		public double[][] pontas() {
			double mx = this.ux * this.comprimento / 2, mz = this.uz * this.comprimento / 2;
			return new double[][] {{this.cx - mx, this.cz - mz}, {this.cx + mx, this.cz + mz}};
		}
	}

	/** Um pedaço reto do eixo dentro do dono: de S a E, numa direção de passo 'seg' px, com 'n' dormentes; [f0, f1] é a fração do passo. */
	private record Pedaco(double sx, double sz, double ex, double ez, double seg, int n, double f0, double f1) {
		double ux() {
			return (this.ex - this.sx) / Math.hypot(this.ex - this.sx, this.ez - this.sz);
		}

		double uz() {
			return (this.ez - this.sz) / Math.hypot(this.ex - this.sx, this.ez - this.sz);
		}

		double comprimento() {
			return Math.hypot(this.ex - this.sx, this.ez - this.sz);
		}
	}

	/**
	 * O PLANO DA VIA no dono: o topo do lastro sobe 'g' px por px de eixo, da entrada (a ponta S do primeiro pedaço) à
	 * saída; cada pedaço tem o seu plano, inclinado ao longo dele, e os dois se encontram no vértice da dobra. Plano (g = 0)
	 * na passagem de nível e no para-choque.
	 */
	private record Plano(List<Pedaco> eixo, double entrada, double g) {
		static Plano plano(List<Pedaco> eixo, double altura) {
			return new Plano(eixo, altura, 0);
		}

		/** O topo do lastro (px) no começo do pedaço k. */
		double inicio(int k) {
			return k == 0 ? this.entrada : this.entrada + this.g * this.eixo.get(0).comprimento();
		}

		/** O topo do lastro (px) acima de (x, z), pelo plano do pedaço k. */
		double em(int k, double x, double z) {
			Pedaco p = this.eixo.get(k);
			return this.inicio(k) + this.g * ((x - p.sx()) * p.ux() + (z - p.sz()) * p.uz());
		}

		double gx(int k) {
			return this.g * this.eixo.get(k).ux();
		}

		double gz(int k) {
			return this.g * this.eixo.get(k).uz();
		}

		/** Uma caixa do pedaço k com o meio da base em (cx, cz), 'acima' px acima do topo do lastro ali, inclinada pelo plano. */
		Caixa caixa(int k, double cx, double acima, double cz, double ux, double uz, double comprimento, double largura, double altura, Peca peca) {
			return new Caixa(cx, this.em(k, cx, cz) + acima, cz, ux, uz, comprimento, largura, altura, peca, 0, this.gx(k), this.gz(k), null);
		}
	}

	private GeometriaDoTrilho() {
	}

	/** ⚑ O ângulo (graus) do giro do jogo em volta de +y que leva +x para (ux, uz). O ÚNICO lugar do sinal. */
	public static float anguloDoJogo(double ux, double uz) {
		return (float) -Math.toDegrees(Math.atan2(uz, ux));
	}

	/**
	 * O ponto (x, z) girado como o jogo gira um vértice (FaceBakery.applyElementRotation, em volta de +y por 'angulo'
	 * graus, pelo centro (ox, oz)). Para o teste e a prévia conferirem o sinal com a mesma conta do jogo.
	 */
	public static double[] girarComoOJogo(double x, double z, double ox, double oz, double angulo) {
		double a = Math.toRadians(angulo), c = Math.cos(a), s = Math.sin(a), dx = x - ox, dz = z - oz;
		return new double[] {ox + dx * c + dz * s, oz - dx * s + dz * c};
	}

	/** O bloco (y) onde fica o trilho de topo do lastro T (px absolutos, par). */
	public static int blocoDoTopo(int topoPx) {
		return Math.floorDiv(topoPx, 16);
	}

	/** O nível (0 a 7: camadas de 2 px) do trilho de topo do lastro T (px absolutos, par). */
	public static int nivelDoTopo(int topoPx) {
		return Math.floorMod(topoPx, 16) / CAMADA;
	}

	/** O topo do lastro em px absolutos para uma altura em blocos, arredondado para a camada de 2 px. */
	public static int topoEmPx(double altura) {
		return CAMADA * (int) Math.round(8 * altura);
	}

	/** A altura (px) de n camadas do LASTRO e do CASCALHO (de 1 a 8). */
	public static int alturaDasCamadas(int camadas) {
		return CAMADA * camadas;
	}

	// ======================================================================= o dono na via contínua (07/10/2026)
	/**
	 * O bloco (y) do dono cujo topo do lastro mais baixo (a borda mais baixa do passo) é sMin px absolutos: o nível fica de 2
	 * a 17 px acima do pé dele. Nunca 0 ou 1: o topo da cama cheia de baixo (o pé do bloco) ficaria no plano da laje, e as
	 * vizinhas (1 ou 2 px abaixo, {@link #topoDaVizinha}) cairiam no bloco de baixo do dono.
	 */
	public static int linhaDoDono(int sMin) {
		return Math.floorDiv(sMin - NIVEL_DO_DONO_DE, 16);
	}

	/** O nível do dono (px acima do pé do bloco dele, de 2 a 17) para o topo mais baixo sMin. */
	public static int nivelDoDono(int sMin) {
		return sMin - 16 * linhaDoDono(sMin);
	}

	/**
	 * O topo (px, par: as camadas) da coluna vizinha da coroa cujo dono mais baixo que encosta nela tem o topo do lastro em
	 * s px: 1 ou 2 px abaixo da laje do dono, nunca no plano dela (as duas faces de cima brigariam).
	 */
	public static int topoDaVizinha(int s) {
		return CAMADA * Math.floorDiv(s - 1, CAMADA);
	}

	/** A rampa máxima (px) que o bloco guarda: a reta (TRILHO) ou a curva (TRILHO_NA_CURVA). */
	public static int rampaMaxima(boolean curva) {
		return curva ? RAMPA_DA_CURVA : RAMPA_DA_RETA;
	}

	/** Quantos valores tem a ALTURA do bloco (o nível × a rampa): 80 na reta, 48 na curva. */
	public static int alturas(boolean curva) {
		return NIVEIS_DO_DONO * (2 * rampaMaxima(curva) + 1);
	}

	/** A ALTURA do estado (o número salvo no bloco) do nível (2 a 17 px) e da rampa (px). */
	public static int altura(boolean curva, int nivel, int rampa) {
		int r = rampaMaxima(curva);
		if (nivel < NIVEL_DO_DONO_DE || nivel >= NIVEL_DO_DONO_DE + NIVEIS_DO_DONO || Math.abs(rampa) > r) {
			throw new IllegalArgumentException("nível " + nivel + " ou rampa " + rampa + " fora do bloco " + (curva ? "da curva" : "da reta"));
		}
		return (nivel - NIVEL_DO_DONO_DE) * (2 * r + 1) + rampa + r;
	}

	/** O nível (px) da ALTURA. */
	public static int nivelDaAltura(boolean curva, int altura) {
		return NIVEL_DO_DONO_DE + altura / (2 * rampaMaxima(curva) + 1);
	}

	/** A rampa (px) da ALTURA. */
	public static int rampaDaAltura(boolean curva, int altura) {
		int r = rampaMaxima(curva);
		return altura % (2 * r + 1) - r;
	}

	/** O topo do lastro (px no bloco) do para-choque de altura a (0 a 7). */
	public static int nivelDoParaChoque(int altura) {
		return NIVEL_DO_DONO_DE + CAMADA * altura;
	}

	/**
	 * O topo (px) da caixa da oclusão de um dono com o lastro em 'nivel' px: o próprio nível, cortado em
	 * {@link #TOPO_DA_OCLUSAO} (o dono nunca é opaco). Começa no pé do bloco: o topo do bloco de baixo continua escondido.
	 */
	public static int topoDaOclusao(int nivel) {
		return Math.min(nivel, TOPO_DA_OCLUSAO);
	}

	/**
	 * O topo (px) do contorno de um dono (o TRILHO e o TRILHO_NA_CURVA: a caixa da seleção, do lastro até o topo do trilho na
	 * borda mais alta, no máximo 24). Quando ele dá 16 (o nível mais a rampa somando 13), o contorno é o bloco cheio, e o
	 * jogo (Block.propagatesSkylightDown) seguraria a luz do céu no dono: por isso os dois blocos a deixam passar sempre (a
	 * luz da via, {@link #inclinarParaALuz}).
	 */
	public static double topoDoContorno(int nivel, int rampa) {
		return Math.min(24, nivel + Math.abs(rampa) + TOPO_DO_TRILHO);
	}

	/**
	 * O topo (px) do contorno do dono SÓ COM O LASTRO ({@link #soOLastro}: o TRILHO de estado so_lastro, o TRILHO_NA_CURVA de
	 * dormente nenhum): o lastro até a borda mais alta, sem os dormentes nem os trilhos por cima (no máximo 19 px).
	 */
	public static double topoDoContornoDoLastro(int nivel, int rampa) {
		return nivel + Math.abs(rampa);
	}

	/**
	 * ⚑ O vértice de uma caixa como o jogo o desenha (px no bloco): a caixa plana (o FaceBakery já girou), depois a subida
	 * pelo plano da via (gx, gz) e, na laje da dobra, os cantos da ponta que fica no vértice levados para a meia-esquadria
	 * (a mesma conta dos trilhos: os dois meios da laje se encontram sem fresta nem sobra). O cliente (ModelosDosTrilhos)
	 * e os testes usam esta conta, e só ela.
	 */
	public static double[] deformar(Caixa c, double x, double y, double z) {
		double ny = y + c.gx() * (x - c.cx()) + c.gz() * (z - c.cz());
		double[] v = c.vertice();
		if (v == null) {
			return new double[] {x, ny, z};
		}
		double ao = (x - c.cx()) * c.ux() + (z - c.cz()) * c.uz();
		if (Math.abs(ao - v[6] * c.comprimento() / 2) > 1e-3) {
			return new double[] {x, ny, z};
		}
		// o lado o do ponto em relação ao eixo do próprio meio passo, levado para a paralela a o na meia-esquadria
		double o = -(x - v[0]) * c.uz() + (z - v[1]) * c.ux();
		double n1x = -v[3], n1z = v[2], n2x = -v[5], n2z = v[4];
		double cos = v[2] * v[4] + v[3] * v[5];
		return new double[] {v[0] + o * (n1x + n2x) / (1 + cos), ny, v[1] + o * (n1z + n2z) / (1 + cos)};
	}

	/**
	 * ⚑ A LUZ DA VIA (⛑ 07/10/2026, as fotos da divisa: docs/design/fotos/ajustes-m4a2/conferencia). O modelo não usa a
	 * oclusão de ambiente, e o jogo acende cada face com a luz de UMA posição (ModelBlockRenderer.renderModelFaceFlat e
	 * calculateShape, conferidos no código do 1.20.1; o Indigo da Fabric API faz a mesma conta): a do próprio dono, ou a do
	 * vizinho para onde a face olha, quando ela é "rente". E o jogo chama de rente a face PARALELA ao lado do bloco (as 4
	 * coordenadas daquele eixo iguais) que fica no lado do bloco OU ALÉM dele, e, quando a colisão do bloco é o cubo cheio (o
	 * dono de nível 16 e 17: anda-se no topo do bloco), TODA face paralela, onde estiver. A via passa até 1,6 bloco para os
	 * lados: o lado da laje, as pontas dos dormentes e os lados dos trilhos eram acesos pela coluna vizinha, e a vizinha do
	 * nível 17 é a camada cheia de 16 px (opaca: a luz guardada nela é 0); com a colisão cheia, também os lados de dentro (e
	 * do outro lado da divisa fica a cama cheia). Saíam pretos: o retângulo no lado da laje, o lado dos trilhos e as pontas
	 * dos dormentes da divisa. O conserto: a face que não olha para cima e é paralela ao eixo dela tem a aresta dos vértices 0
	 * e 1 levada {@link #INCLINACAO_DA_LUZ} px PARA DENTRO da caixa, ao longo do eixo (a face gira em volta da aresta oposta,
	 * que é paralela à primeira, e continua plana): deixa de ser paralela, e o jogo a acende pela posição do dono, que nunca é
	 * opaca ({@link #TOPO_DA_OCLUSAO}) e guarda a luz do ar da via. As de cima ficam como estão: o jogo as acende pelo bloco de
	 * cima (o ar sobre a via) ou pelo dono. O cliente (ModelosDosTrilhos) chama esta conta em todo quad da via contínua,
	 * depois de {@link #deformar}.
	 * <p>
	 * ⛑ Para dentro, nunca para fora (a revisão da luz da via, 08/10/2026). Os vértices 0 e 1 de toda face de lado são uma
	 * aresta vertical (FaceInfo do 1.20.1: a NORTH em x máximo e z mínimo, a EAST em x e z máximos, a SOUTH em x mínimo e z
	 * máximo, a WEST em x e z mínimos), e cada aresta vertical da caixa é a 0-1 de uma face só: a outra face dela não se move
	 * ali. Para fora, a face movida se afastava 1/128 px da vizinha e do topo, e abria uma fresta (de δ/√2 na aresta, uma
	 * cunha de 0 a δ em cima) por onde se via o lastro dentro do dormente e do trilho: pontos que piscam de perto. Para dentro,
	 * a aresta movida afunda atrás da face vizinha e debaixo do topo; na rampa ela sai no máximo 0,001 px acima do topo (a
	 * inclinação dele vezes 1/128 px), e não se vê.
	 *
	 * @param v os 4 vértices da face (px no bloco: {x, y, z}), na ordem do quad (0 e 1 são uma aresta); mudados aqui
	 * @param eixo o eixo da direção da face: 0 x, 1 y, 2 z
	 * @param sentido o sentido da direção da face no eixo: +1 ou −1
	 * @return se a face foi inclinada
	 */
	public static boolean inclinarParaALuz(double[][] v, int eixo, int sentido) {
		if (eixo == 1 && sentido > 0) {
			return false;
		}
		double min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
		for (double[] p : v) {
			min = Math.min(min, p[eixo]);
			max = Math.max(max, p[eixo]);
		}
		// paralela com folga (o jogo compara exato, o Indigo com 1e-5 de bloco): toda face que um dos dois chamaria de paralela
		// é inclinada (o giro de 90° e de 180° do FaceBakery sai exato em float: medido no LuzDaViaTest, 07/10/2026)
		if (max - min >= INCLINACAO_DA_LUZ / 2) {
			return false;
		}
		// para dentro (contra o sentido da face): a aresta afunda atrás da face vizinha, sem fresta
		v[0][eixo] -= sentido * INCLINACAO_DA_LUZ;
		v[1][eixo] -= sentido * INCLINACAO_DA_LUZ;
		return true;
	}

	/** Quantos dormentes por passo do eixo: 3 na diagonal (a cada 7,54 px), 2 nas outras (a cada 8 a 10 px). */
	public static int dormentesPorPasso(int direcao) {
		return direcao == 4 || direcao == 12 ? 3 : 2;
	}

	/** Meio passo do eixo (px) na direção: a meia distância entre os donos vizinhos (8 na reta, 11,31 na diagonal). */
	public static double meioPasso(int direcao) {
		int[] p = direcao == FormasDoTrilho.DIRECOES ? new int[] {-1, 0} : FormasDoTrilho.PASSO[direcao];
		int q = Math.max(Math.abs(p[0]), Math.abs(p[1]));
		return 8 * Math.hypot(p[0], p[1]) / q;
	}

	/** O ponto onde o eixo da forma cruza a linha do meio do bloco (px). */
	private static double[] ponto(int direcao, int desvio) {
		int[] p = FormasDoTrilho.PASSO[direcao];
		return Math.abs(p[0]) >= Math.abs(p[1]) ? new double[] {8, 8 + desvio} : new double[] {8 + desvio, 8};
	}

	/** Um passo inteiro do eixo, centrado em (px, pz). */
	private static Pedaco passo(double px, double pz, int direcao) {
		double[] u = FormasDoTrilho.unitario(direcao);
		double h = meioPasso(direcao);
		return new Pedaco(px - h * u[0], pz - h * u[1], px + h * u[0], pz + h * u[1], 2 * h, dormentesPorPasso(direcao % FormasDoTrilho.DIRECOES), 0, 1);
	}

	/** Os pedaços do eixo dentro do dono: um na reta e na corda, dois na dobra (chegando ao vértice e saindo dele). */
	private static List<Pedaco> eixo(int forma) {
		Forma f = FormasDoTrilho.forma(forma);
		if (f.tipo() != FormasDoTrilho.Tipo.DOBRA) {
			double[] p = ponto(f.direcao(), f.desvio());
			return List.of(passo(p[0], p[1], f.direcao()));
		}
		// o lado 0 anda em +u(par) e sai em +u(par + 1) (os braços em −u(par) e +u(par + 1)); o lado 1 anda em +u(par + 1) e
		// sai em +u(par). O par 15 vai até a direção "16", (−1, 0): os dois vetores apontam para o oeste e ficam vizinhos.
		int chega = f.lado() == 0 ? f.direcao() : f.direcao() + 1;
		int sai = f.lado() == 0 ? f.direcao() + 1 : f.direcao();
		double[] a = FormasDoTrilho.unitario(chega), b = FormasDoTrilho.unitario(sai);
		double ha = meioPasso(chega), hb = meioPasso(sai);
		int na = dormentesPorPasso(chega % FormasDoTrilho.DIRECOES), nb = dormentesPorPasso(sai % FormasDoTrilho.DIRECOES);
		return List.of(new Pedaco(8 - ha * a[0], 8 - ha * a[1], 8, 8, 2 * ha, na, 0, 0.5),
				new Pedaco(8, 8, 8 + hb * b[0], 8 + hb * b[1], 2 * hb, nb, 0.5, 1));
	}

	/** O comprimento do eixo da forma dentro do dono (px): o passo inteiro, ou os dois meios passos da dobra. */
	public static double comprimentoDoPasso(int forma) {
		double l = 0;
		for (Pedaco p : eixo(forma)) {
			l += p.comprimento();
		}
		return l;
	}

	/**
	 * As pontas do eixo da forma no dono (px no bloco): {x, z} da ENTRADA (a ponta −u, onde o topo do lastro vale o da
	 * borda de entrada) e {x, z} da SAÍDA.
	 */
	public static double[][] pontasDoPasso(int forma) {
		List<Pedaco> e = eixo(forma);
		Pedaco a = e.get(0), b = e.get(e.size() - 1);
		return new double[][] {{a.sx(), a.sz()}, {b.ex(), b.ez()}};
	}

	/**
	 * As caixas do bloco dono (TRILHO e TRILHO_NA_CURVA) da forma global, com o topo do lastro de 'nivel' px (o mais baixo
	 * das duas bordas, de 2 a 17) e a 'rampa' (px, saída − entrada), com ou sem os trilhos (sem: o trilho arrancado, só os
	 * dormentes) e a variante (só a reta tem as outras; a curva usa NORMAL). A laje do lastro, os dormentes e os trilhos
	 * sobem juntos pelo plano da via (a via contínua, a classe).
	 */
	public static List<Caixa> doDono(int forma, int nivel, int rampa, boolean trilhos, Variante variante) {
		return dono(forma, nivel, rampa, trilhos, true, variante);
	}

	/**
	 * As caixas do dono SÓ COM O LASTRO (o lastro contínuo do trecho sem os trilhos, 08/10/2026: o pedaço arrancado que ficou
	 * só com o lastro, a curva arrancada e o lastro antes da passagem cortada): só a LAJE, a mesma do dono inteiro, no mesmo
	 * plano da via contínua (as bordas do passo em px inteiros), sem os dormentes nem os trilhos. O dono vizinho, inteiro ou
	 * não, começa onde este acaba: antes, a coluna ficava sem dono, com o lastro em camadas de 2 em 2 px (o degrau e a
	 * divisa escura a cada borda de camada, nas fotos aj_rampa.png e aj_divisa_ao_longo.png do mundo teste_m4m).
	 */
	public static List<Caixa> soOLastro(int forma, int nivel, int rampa) {
		return dono(forma, nivel, rampa, false, false, Variante.NORMAL);
	}

	/**
	 * As colunas que a LAJE do dono da forma cobre vista de cima: {dx, dz} a partir da coluna do dono, as que ela cobre com área
	 * (mais de {@link #DENTRO_DA_COLUNA} px para dentro). A laje vai até MEIA_LAJE de cada lado do eixo e de uma ponta do passo à
	 * outra (na dobra, até a meia-esquadria, pelo {@link #deformar}): passa até 1,6 bloco para os lados e entra 0,5 px nas
	 * colunas do ombro. A mesma no dono inteiro e no só o lastro, em todo nível e rampa: uma conta por forma. O PlanoDaFerrovia
	 * não deixa a laje do só o lastro sobre a faixa nem o talude da rodovia na passagem cortada (lajeNaRodovia).
	 */
	public static int[][] colunasDaLaje(int forma) {
		return PegadaDaLaje.COLUNAS[forma];
	}

	/**
	 * As colunas da laje de cada forma, contadas uma vez, no primeiro pedido (numa classe à parte: a conta usa as tabelas
	 * estáticas da GeometriaDoTrilho, já prontas quando esta carrega).
	 */
	private static final class PegadaDaLaje {
		static final int[][][] COLUNAS = new int[FormasDoTrilho.TODAS][][];

		static {
			for (int f = 0; f < FormasDoTrilho.TODAS; f++) {
				COLUNAS[f] = colunas(f);
			}
		}

		private static int[][] colunas(int forma) {
			List<double[][]> pecas = new ArrayList<>();
			double x0 = Double.MAX_VALUE, z0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, z1 = -Double.MAX_VALUE;
			for (Caixa c : soOLastro(forma, NIVEL_DO_DONO_DE, 0)) {
				double[][] q = c.cantos();
				for (int i = 0; i < 4; i++) {
					double[] d = deformar(c, q[i][0], 0, q[i][1]);
					q[i] = new double[] {d[0], d[2]};
					x0 = Math.min(x0, d[0]);
					z0 = Math.min(z0, d[2]);
					x1 = Math.max(x1, d[0]);
					z1 = Math.max(z1, d[2]);
				}
				pecas.add(q);
			}
			List<int[]> s = new ArrayList<>();
			for (int dx = (int) Math.floor(x0 / 16); dx <= (int) Math.floor(x1 / 16); dx++) {
				for (int dz = (int) Math.floor(z0 / 16); dz <= (int) Math.floor(z1 / 16); dz++) {
					double[][] coluna = {{16 * dx, 16 * dz}, {16 * dx + 16, 16 * dz}, {16 * dx + 16, 16 * dz + 16}, {16 * dx, 16 * dz + 16}};
					for (double[][] q : pecas) {
						if (seCobrem(q, coluna)) {
							s.add(new int[] {dx, dz});
							break;
						}
					}
				}
			}
			return s.toArray(new int[0][]);
		}

		/** Os dois quadriláteros convexos (x, z) se cobrem com área? Pelos eixos separadores: os lados de cada um. */
		private static boolean seCobrem(double[][] a, double[][] b) {
			for (double[][] p : new double[][][] {a, b}) {
				for (int i = 0; i < 4; i++) {
					double ex = p[(i + 1) % 4][0] - p[i][0], ez = p[(i + 1) % 4][1] - p[i][1], l = Math.hypot(ex, ez);
					if (l < 1e-9) {
						continue;
					}
					double nx = -ez / l, nz = ex / l;
					double aMin = Double.MAX_VALUE, aMax = -Double.MAX_VALUE, bMin = Double.MAX_VALUE, bMax = -Double.MAX_VALUE;
					for (int k = 0; k < 4; k++) {
						double pa = a[k][0] * nx + a[k][1] * nz, pb = b[k][0] * nx + b[k][1] * nz;
						aMin = Math.min(aMin, pa);
						aMax = Math.max(aMax, pa);
						bMin = Math.min(bMin, pb);
						bMax = Math.max(bMax, pb);
					}
					if (aMax <= bMin + DENTRO_DA_COLUNA || bMax <= aMin + DENTRO_DA_COLUNA) {
						return false;
					}
				}
			}
			return true;
		}
	}

	/** O dono: a laje sempre; os dormentes e os trilhos se pedidos (os trilhos só com os dormentes debaixo). */
	private static List<Caixa> dono(int forma, int nivel, int rampa, boolean trilhos, boolean dormentes, Variante variante) {
		boolean curva = !FormasDoTrilho.eReta(forma);
		double entrada = nivel + Math.max(0, -rampa), saida = nivel + Math.max(0, rampa);
		List<Pedaco> eixo = eixo(forma);
		Plano plano = new Plano(eixo, entrada, (saida - entrada) / comprimentoDoPasso(forma));
		List<Caixa> s = new ArrayList<>();
		laje(s, eixo, plano, Math.max(entrada, saida), curva ? ABAIXO_DA_LAJE_NA_CURVA : 0);
		if (!dormentes) {
			return s;
		}
		dormentes(s, eixo, plano, curva ? -ABAIXO_NA_CURVA : 0, variante);
		if (trilhos) {
			// o trilho em cima do plano (não desce na curva: emenda exato com o da reta)
			trilhos(s, eixo, plano, DORMENTE_ALTO, TRILHO_ALTO, TRILHO_LARGO, MEIA_BITOLA, Peca.TRILHO, variante);
		}
		return s;
	}

	/**
	 * A laje do lastro: em cada pedaço do eixo, da ponta dele à outra e de −MEIA_LAJE a +MEIA_LAJE de lado, com o topo no
	 * plano da via e a base 'espessura' px abaixo (o topo mais alto do passo: a base nunca passa do pé do bloco, e cobre o
	 * topo das vizinhas). Em faixas de até FAIXA_DA_LAJE (a textura não estica). Na dobra, a ponta de cada meio que fica no
	 * vértice vai para a meia-esquadria (o vertice da caixa, {@link #deformar}).
	 */
	private static void laje(List<Caixa> s, List<Pedaco> eixo, Plano plano, double espessura, double abaixo) {
		int faixas = (int) Math.ceil(2 * MEIA_LAJE / FAIXA_DA_LAJE);
		double largura = 2 * MEIA_LAJE / faixas;
		for (int k = 0; k < eixo.size(); k++) {
			Pedaco p = eixo.get(k);
			double l = p.comprimento(), ux = p.ux(), uz = p.uz(), nx = -uz, nz = ux;
			int partes = (int) Math.ceil(l / FAIXA_DA_LAJE - 1e-9);
			double comprimento = l / partes;
			for (int j = 0; j < partes; j++) {
				double ao = (j + 0.5) * comprimento;
				int ponta = eixo.size() == 1 ? 0 : k == 0 && j == partes - 1 ? 1 : k == 1 && j == 0 ? -1 : 0;
				double[] vertice = null;
				if (ponta != 0) {
					Pedaco a = eixo.get(0), b = eixo.get(1);
					vertice = new double[] {a.ex(), a.ez(), a.ux(), a.uz(), b.ux(), b.uz(), ponta};
				}
				for (int f = 0; f < faixas; f++) {
					double lado = -MEIA_LAJE + (f + 0.5) * largura;
					double cx = p.sx() + ux * ao + nx * lado, cz = p.sz() + uz * ao + nz * lado;
					s.add(new Caixa(cx, plano.em(k, cx, cz) - abaixo - espessura, cz, ux, uz, comprimento, largura, espessura, Peca.LAJE, 0,
							plano.gx(k), plano.gz(k), vertice));
				}
			}
		}
	}

	/**
	 * Os dormentes: o padrão de cada passo inteiro ((j + 0,5)/n do passo), contínuo de dono a dono. Na dobra, cada meio
	 * leva os seus; o dormente que cairia no vértice (o da diagonal, n = 3) não entra como está: entre a dobra de 3/4 para
	 * 45° ele ficaria a 5 px do vizinho (um dormente dobrado) e, sem ele, sobraria um vão de 12,5 px. Entra um no MEIO do
	 * vão, de través ao pedaço onde cai (no vértice exato, de través à bissetriz): os vãos ficam de 6,3 px.
	 */
	private static void dormentes(List<Caixa> s, List<Pedaco> eixo, Plano plano, double acima, Variante variante) {
		List<Caixa> d = new ArrayList<>();
		double antes = 0, depois = 0;
		int doPrimeiro = 0;
		for (int k = 0; k < eixo.size(); k++) {
			Pedaco p = eixo.get(k);
			double ux = p.ux(), uz = p.uz();
			double primeiro = Double.MAX_VALUE, ultimo = -Double.MAX_VALUE;
			for (int j = 0; j < p.n(); j++) {
				double f = (j + 0.5) / p.n();
				boolean dentro = eixo.size() == 1 || (k == 0 ? f < 0.5 - 1e-9 : f > 0.5 + 1e-9);
				if (!dentro) {
					continue;
				}
				primeiro = Math.min(primeiro, f);
				ultimo = Math.max(ultimo, f);
				double u = (f - p.f0()) * p.seg();
				d.add(dormente(plano, k, p.sx() + ux * u, p.sz() + uz * u, ux, uz, acima));
			}
			if (eixo.size() > 1) {
				if (k == 0) {
					antes = (0.5 - ultimo) * p.seg();
					doPrimeiro = d.size();
				} else {
					depois = (primeiro - 0.5) * p.seg();
				}
			}
		}
		if (eixo.size() > 1 && antes + depois > VAO_NO_VERTICE) {
			Pedaco a = eixo.get(0), b = eixo.get(1);
			double m = (depois - antes) / 2;
			Caixa meio;
			if (Math.abs(m) < 1e-9) {
				double bx = a.ux() + b.ux(), bz = a.uz() + b.uz(), l = Math.hypot(bx, bz);
				meio = dormente(plano, 0, 8, 8, bx / l, bz / l, acima);
			} else if (m > 0) {
				meio = dormente(plano, 1, 8 + b.ux() * m, 8 + b.uz() * m, b.ux(), b.uz(), acima);
			} else {
				meio = dormente(plano, 0, 8 + a.ux() * m, 8 + a.uz() * m, a.ux(), a.uz(), acima);
			}
			d.add(doPrimeiro, meio);
		}
		for (int i = 0; i < d.size(); i++) {
			Caixa c = d.get(i);
			if (variante == Variante.PODRE && i == 0) {
				c = new Caixa(c.cx(), c.y0(), c.cz(), c.ux(), c.uz(), c.comprimento(), c.largura(), c.altura(), Peca.DORMENTE_PODRE, 0, c.gx(), c.gz(),
						null);
			}
			if (variante == Variante.FALTANDO && i == d.size() - 1) {
				continue;
			}
			s.add(c);
		}
	}

	/** Um dormente do pedaço k com o meio em (x, z), de través à via de rumo (ux, uz), apoiado no plano. */
	private static Caixa dormente(Plano plano, int k, double x, double z, double ux, double uz, double acima) {
		return plano.caixa(k, x, acima, z, -uz, ux, 2 * MEIO_DORMENTE, DORMENTE_LARGO, DORMENTE_ALTO, Peca.DORMENTE);
	}

	/**
	 * Os dois trilhos (ou os boletos embutidos, ou os sulcos) a 'meia' px do eixo, 'acima' px acima do plano da via e
	 * 'altura' de alto. No vértice da dobra os dois pedaços se encontram em meia-esquadria: no ponto onde as duas paralelas
	 * se cruzam (ali o plano de cada meio difere do outro em até 0,2 px, dentro do bloco; nas bordas do passo, nunca).
	 */
	private static void trilhos(List<Caixa> s, List<Pedaco> eixo, Plano plano, double acima, double altura, double largura, double meia, Peca peca,
			Variante variante) {
		for (int lado = -1; lado <= 1; lado += 2) {
			double o = lado * meia;
			for (int i = 0; i < eixo.size(); i++) {
				Pedaco p = eixo.get(i);
				double ux = p.ux(), uz = p.uz(), nx = -uz, nz = ux;
				double[] a = {p.sx() + o * nx, p.sz() + o * nz};
				double[] b = {p.ex() + o * nx, p.ez() + o * nz};
				if (eixo.size() > 1) {
					double[] m = esquadria(eixo.get(0), eixo.get(1), o);
					if (i == 0) {
						b = m;
					} else {
						a = m;
					}
				}
				if (variante == Variante.FLAMBADO) {
					double[] meio = {(a[0] + b[0]) / 2 + FLAMBAGEM * nx, (a[1] + b[1]) / 2 + FLAMBAGEM * nz};
					s.add(entre(plano, i, a, meio, acima, largura, altura, peca));
					s.add(entre(plano, i, meio, b, acima, largura, altura, peca));
				} else {
					s.add(entre(plano, i, a, b, acima, largura, altura, peca));
				}
				if (variante == Variante.JUNTA && i == 0) {
					// a junta (as talas aparafusadas dos dois lados do trilho), no começo do passo: metade dela fica no dono de trás
					for (int t = -1; t <= 1; t += 2) {
						double d = t * (largura / 2 + 0.25);
						s.add(plano.caixa(i, a[0] + d * nx, acima, a[1] + d * nz, ux, uz, 6, 0.5, 1.5, Peca.TALA));
					}
				}
			}
		}
	}

	/** O ponto de meia-esquadria da paralela a 'o' px do eixo, no vértice entre os pedaços a (chega) e b (sai). */
	static double[] esquadria(Pedaco a, Pedaco b, double o) {
		double n1x = -a.uz(), n1z = a.ux(), n2x = -b.uz(), n2z = b.ux();
		double cos = a.ux() * b.ux() + a.uz() * b.uz();
		return new double[] {a.ex() + o * (n1x + n2x) / (1 + cos), a.ez() + o * (n1z + n2z) / (1 + cos)};
	}

	/** A caixa ao longo do segmento de a a b (x, z), 'acima' px acima do plano do pedaço k. */
	private static Caixa entre(Plano plano, int k, double[] a, double[] b, double acima, double largura, double altura, Peca peca) {
		double dx = b[0] - a[0], dz = b[1] - a[1], l = Math.hypot(dx, dz);
		return plano.caixa(k, (a[0] + b[0]) / 2, acima, (a[1] + b[1]) / 2, dx / l, dz / l, l, largura, altura, peca);
	}

	/** A caixa plana ao longo do segmento de a a b (x, z). */
	private static Caixa entre(double[] a, double[] b, double y0, double largura, double altura, Peca peca) {
		double dx = b[0] - a[0], dz = b[1] - a[1], l = Math.hypot(dx, dz);
		return new Caixa((a[0] + b[0]) / 2, y0, (a[1] + b[1]) / 2, dx / l, dz / l, l, largura, altura, peca);
	}

	/** A correção da meia-esquadria (px) na dobra: quanto a ponta do trilho anda além do ponto reto, 12·tan(δ/2). */
	public static double correcaoDaEsquadria(int forma) {
		List<Pedaco> e = eixo(forma);
		if (e.size() < 2) {
			return 0;
		}
		double[] m = esquadria(e.get(0), e.get(1), MEIA_BITOLA);
		Pedaco a = e.get(0);
		return Math.hypot(m[0] - (a.ex() - MEIA_BITOLA * a.uz()), m[1] - (a.ez() + MEIA_BITOLA * a.ux()));
	}

	/**
	 * As caixas do TRILHO_NA_PASSAGEM: o piso da rodovia (o bloco cheio, ou a laje com 'metade'), os boletos embutidos
	 * 0,1 px acima dele e o sulco escuro do lado de dentro de cada um, na geometria da forma (a mesma bitola).
	 */
	public static List<Caixa> daPassagem(int forma, boolean metade) {
		double h = metade ? 8 : 16;
		List<Caixa> s = new ArrayList<>();
		s.add(new Caixa(8, 0, 8, 1, 0, 16, 16, h, Peca.PISO));
		List<Pedaco> eixo = eixo(forma);
		Plano plano = Plano.plano(eixo, h);
		trilhos(s, eixo, plano, ACIMA_DO_PISO - 1, 1, TRILHO_LARGO, MEIA_BITOLA, Peca.TRILHO_EMBUTIDO, Variante.NORMAL);
		trilhos(s, eixo, plano, ACIMA_DO_PISO / 2 - 1, 1, SULCO_LARGO, MEIA_BITOLA - (TRILHO_LARGO + SULCO_LARGO) / 2, Peca.SULCO, Variante.NORMAL);
		return s;
	}

	/** O vetor unitário (x, z) do rumo r do para-choque (0 a 7, de 45 em 45 graus a partir de +x, girando para +z). */
	public static double[] rumoDoParaChoque(int rumo) {
		double a = Math.toRadians(45 * rumo);
		double x = Math.abs(Math.cos(a)) < 1e-9 ? 0 : Math.cos(a), z = Math.abs(Math.sin(a)) < 1e-9 ? 0 : Math.sin(a);
		return new double[] {x, z};
	}

	/**
	 * As caixas do PARA_CHOQUE de rumo r e altura a (o topo do lastro em 2 + 2a px, plano): a via chega de −u e acaba no
	 * bloco. A laje do lastro (a mesma do dono, MEIA_LAJE de cada lado), os dormentes e os trilhos do passo (os trilhos até
	 * o meio dos postes), os dois postes sobre os trilhos e a viga atravessada na frente deles, na altura do engate (acima do
	 * boleto). 'u' aponta para onde o trem pararia.
	 */
	public static List<Caixa> doParaChoque(int rumo, int altura) {
		double[] u = rumoDoParaChoque(rumo);
		int direcao = FormasDoTrilho.direcao((int) Math.round(u[0] * 2), (int) Math.round(u[1] * 2));
		double h = meioPasso(direcao), base = nivelDoParaChoque(altura);
		double nx = -u[1], nz = u[0];
		List<Caixa> s = new ArrayList<>();
		Pedaco p = new Pedaco(8 - h * u[0], 8 - h * u[1], 8 + h * u[0], 8 + h * u[1], 2 * h, dormentesPorPasso(direcao), 0, 1);
		Plano plano = Plano.plano(List.of(p), base);
		laje(s, List.of(p), plano, base, 0);
		dormentes(s, List.of(p), plano, 0, Variante.NORMAL);
		double topo = base + DORMENTE_ALTO;
		// o poste vai de 2 a 6 px ao longo de u (o meio em c, logo atrás da viga); o trilho acaba no MEIO dele: a ponta do
		// trilho no fundo do poste (u = 6) brigava com a face de trás dele (⛑ 07/10/2026, a revisão da rodada 1b)
		double c = POSTE_LADO / 2 + POSTE_LADO / 2;
		double fim = c;
		for (int lado = -1; lado <= 1; lado += 2) {
			double o = lado * MEIA_BITOLA;
			double[] a = {8 - h * u[0] + o * nx, 8 - h * u[1] + o * nz}, b = {8 + fim * u[0] + o * nx, 8 + fim * u[1] + o * nz};
			s.add(entre(a, b, topo, TRILHO_LARGO, TRILHO_ALTO, Peca.TRILHO));
			s.add(new Caixa(8 + c * u[0] + o * nx, topo, 8 + c * u[1] + o * nz, u[0], u[1], POSTE_LADO, POSTE_LADO, POSTE_ALTO, Peca.POSTE));
		}
		s.add(new Caixa(8, topo + POSTE_ALTO - VIGA_ALTA, 8, nx, nz, 2 * MEIO_DORMENTE, POSTE_LADO, VIGA_ALTA, Peca.VIGA));
		return s;
	}

	/**
	 * As caixas do TRILHO_SOLTO, no referencial dele (ao longo de +x; o rumo vai no giro do modelo inteiro,
	 * {@link #rumoDoTrilhoSolto}): deitado no chão, ou erguido (encostado), com a ponta de trás no chão e a da frente a
	 * 10,7 px de altura, o meio da projeção no meio do bloco.
	 */
	public static List<Caixa> doTrilhoSolto(boolean erguido) {
		if (!erguido) {
			return List.of(new Caixa(8, 0, 8, 1, 0, TRILHO_SOLTO, TRILHO_LARGO, TRILHO_ALTO, Peca.TRILHO));
		}
		double projecao = TRILHO_SOLTO * Math.cos(Math.toRadians(INCLINACAO_DO_ERGUIDO));
		double inicio = 8 - projecao / 2;
		return List.of(new Caixa(inicio + TRILHO_SOLTO / 2, 0, 8, 1, 0, TRILHO_SOLTO, TRILHO_LARGO, TRILHO_ALTO, Peca.TRILHO, INCLINACAO_DO_ERGUIDO));
	}

	/**
	 * O giro (graus, a convenção de {@link #anguloDoJogo}) do trilho solto de rumo k (0 a 15): k·22,5° a partir de +x,
	 * girando para +z, na volta inteira. O +x do modelo (a ponta levantada do erguido) vai para (cos, sen) desse ângulo.
	 */
	public static float rumoDoTrilhoSolto(int rumo) {
		double a = Math.toRadians(22.5 * rumo);
		return anguloDoJogo(Math.cos(a), Math.sin(a));
	}

	/**
	 * A UV (u0, v0, u1, v1, em texels de 0 a 16) da face 'lado' da caixa, ou null quando a face não é desenhada (as de
	 * baixo do que está apoiado, as laterais do boleto embutido). Cada peça lê a sua faixa da textura (lab/gera_texturas.py,
	 * "a ferrovia"): o dormente, linhas 0-3 o topo, 4 o lado, 6-9 o topo podre, 10 o lado podre; o trilho, linhas 0-1 o
	 * boleto, 2-3 a alma, 4-5 a ponta; o para-choque, a viga listrada em cima à esquerda e o poste na direita.
	 */
	public static float[] uv(Caixa c, Lado lado) {
		float comprido = (float) Math.min(16, c.comprimento());
		float alto = (float) Math.min(16, c.altura());
		return switch (c.peca()) {
			case LASTRO, PISO -> switch (lado) {
				case CIMA, BAIXO -> new float[] {0, 0, 16, 16};
				default -> new float[] {0, 16 - alto, 16, 16};
			};
			// a laje: a textura do lastro sem esticar (a faixa tem até FAIXA_DA_LAJE); a base fica dentro da cama e das vizinhas
			case LAJE -> {
				float largo = (float) Math.min(16, c.largura());
				yield switch (lado) {
					case CIMA -> new float[] {0, 0, comprido, largo};
					case NORTE, SUL -> new float[] {0, 16 - alto, comprido, 16};
					case OESTE, LESTE -> new float[] {0, 16 - alto, largo, 16};
					case BAIXO -> null;
				};
			}
			case DORMENTE -> switch (lado) {
				case CIMA -> new float[] {0, 0, 16, 4};
				case NORTE, SUL -> new float[] {0, 4, 16, 5};
				case OESTE, LESTE -> new float[] {0, 4, 4, 5};
				case BAIXO -> null;
			};
			case DORMENTE_PODRE -> switch (lado) {
				case CIMA -> new float[] {0, 6, 16, 10};
				case NORTE, SUL -> new float[] {0, 10, 16, 11};
				case OESTE, LESTE -> new float[] {0, 10, 4, 11};
				case BAIXO -> null;
			};
			case TRILHO -> switch (lado) {
				case CIMA -> new float[] {0, 0, comprido, 2};
				case NORTE, SUL -> new float[] {0, 2, comprido, 4};
				case OESTE, LESTE -> new float[] {0, 4, 2, 6};
				case BAIXO -> c.inclinacao() != 0 ? new float[] {0, 2, comprido, 4} : null;
			};
			case TALA -> switch (lado) {
				case CIMA -> new float[] {0, 2, 6, 2.5F};
				case NORTE, SUL -> new float[] {0, 2, 6, 3.5F};
				case OESTE, LESTE -> new float[] {0, 2, 0.5F, 3.5F};
				case BAIXO -> null;
			};
			case TRILHO_EMBUTIDO -> lado == Lado.CIMA ? new float[] {0, 0, comprido, 2} : null;
			case SULCO -> lado == Lado.CIMA ? new float[] {0, 2, comprido, 3} : null;
			case POSTE -> switch (lado) {
				case CIMA -> new float[] {12, 12, 16, 16};
				case BAIXO -> null;
				default -> new float[] {12, 0, 16, 12};
			};
			case VIGA -> switch (lado) {
				case NORTE, SUL -> new float[] {0, 0, 12, 6};
				case CIMA, BAIXO -> new float[] {0, 6, 12, 10};
				case OESTE, LESTE -> new float[] {0, 10, 4, 16};
			};
		};
	}

	/**
	 * A face fica no contorno do bloco (o lastro e o piso alinhados, dentro do bloco): o cliente a esconde quando o vizinho a
	 * cobre. A laje nunca: ela passa para as vizinhas, e o vizinho cheio esconderia a face inteira.
	 */
	public static boolean colada(Caixa c, Lado lado) {
		if (!c.alinhada() || !c.plana() || (c.peca() != Peca.LASTRO && c.peca() != Peca.PISO)) {
			return false;
		}
		double x0 = c.cx() - c.comprimento() / 2, x1 = c.cx() + c.comprimento() / 2;
		double z0 = c.cz() - c.largura() / 2, z1 = c.cz() + c.largura() / 2;
		if (x0 < 0 || x1 > 16 || z0 < 0 || z1 > 16) {
			return false;
		}
		return switch (lado) {
			case BAIXO -> c.y0() == 0;
			case CIMA -> c.y0() + c.altura() == 16;
			case NORTE -> z0 == 0;
			case SUL -> z1 == 16;
			case OESTE -> x0 == 0;
			case LESTE -> x1 == 16;
		};
	}

	/** Quantas faces a caixa desenha (os quads do modelo assado). */
	public static int faces(Caixa c) {
		int n = 0;
		for (Lado l : Lado.values()) {
			if (uv(c, l) != null) {
				n++;
			}
		}
		return n;
	}
}
