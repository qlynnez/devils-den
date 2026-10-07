package com.devilsden.ruinas.estrada;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import com.devilsden.ruinas.estrada.FichaDaCancela.Lanca;
import com.devilsden.ruinas.estrada.FichaDaCancela.Mastro;

/**
 * O DESENHO DA CANCELA como uma lista de giros e peças (o M4A1a, a passagem de nível; a decisão do dono de
 * 07/10/2026, D5: a lança em qualquer ângulo). Uma conta só, que o desenho (CancelaRenderer, com o PoseStack) e a
 * conta (a Matriz daqui: a sinalização da passagem e os testes) fazem igual. É o lugar da convenção do sinal dos
 * giros da cancela ([[a-convencao-do-sinal-mora-num-lugar-so]]):
 * - girarParaORumo: o +X da peça vira o rumo, na convenção do Carro.rumo (0 sul, 90 oeste; vetor (-sen, cos));
 *   é o girarY(-rumo - 90) do PoseStack (o Axis.YP do jogo gira pela mão direita: +X vai para (cos a, -sen a));
 *   com ele, o -Z da caixa (a frente, frenteDaCaixa) olha para o rumo - 90 e o pivô fica no +Z, atrás do mastro;
 * - erguer: o +X sobe acima da horizontal (girarZ(+graus));
 * - deitar (o mastro): o alto do poste (+Y) vira o rumo e a frente do sinal e da cruz (-Z) fica para cima.
 * As peças são modelos de bloco (o espaço de 0 a 1), desenhados com o renderSingleBlock: não são ModelPart, então
 * os giros não invertem ([[o-modelo-invertido-inverte-a-rotacao]] vale só para o modelo de entidade).
 *
 * A origem é o canto do pé (o bloco cancela); o meio da coluna fica em (0,5; 0,5). Medidas em blocos.
 * Conta pura (PoseDaCancelaTest).
 */
public final class PoseDaCancela {
	/**
	 * O pivô da lança no quadro da caixa (antes do giro pelo rumo, que é em volta do meio da coluna): 14,5 px de altura,
	 * ATRÁS do mastro (o +Z do modelo, do lado do trilho), onde o sinal e a cruz não têm nada. ⛑ 07/10/2026 (a revisão):
	 * na frente (z 2,25), do lado das luzes, a lança levantada atravessava a caixa de luz do lado da pista em 1.014 de
	 * 1.315 levantadas nos mastros inteiros (SinalizacaoDaPassagemTest.aLancaNaoAtravessaOSinalNemACruz).
	 */
	public static final double PIVO_X = 0.5;
	public static final double PIVO_Y = 14.5 / 16;
	public static final double PIVO_Z = 13.75 / 16;
	/** Meia altura da lança (2 px): o eixo do pedaço deitado fica isto acima do chão. */
	public static final double MEIA_ALTURA_DA_LANCA = 1.0 / 16;
	/** O raio do poste (4 px de grossura): o eixo do mastro deitado fica isto acima do chão. */
	public static final double RAIO_DO_POSTE = 2.0 / 16;

	private PoseDaCancela() {
	}

	/** As peças do desenho: as da cancela (o bloco peca_da_cancela) e os blocos do mastro deitado. */
	public enum Peca {
		CAIXA, CONTRAPESO, LANCA, LANCA_DESBOTADA, PONTA, PONTA_DESBOTADA, PARTIDA, PARTIDA_DESBOTADA, POSTE, SINAL, CRUZ;

		/** É peça do bloco peca_da_cancela (e não um bloco do mastro)? */
		public boolean daCancela() {
			return this.ordinal() <= PARTIDA_DESBOTADA.ordinal();
		}
	}

	/** Quem recebe o desenho: o PoseStack do renderizador ou a Matriz da conta. Ângulos em graus, como o Axis do jogo. */
	public interface Destino {
		void empilhar();

		void desempilhar();

		void mover(double x, double y, double z);

		void girarX(double graus);

		void girarY(double graus);

		void girarZ(double graus);

		void escalar(double x, double y, double z);

		/** Desenha a peça (um modelo de bloco, de 0 a 1) no quadro de agora; 'estado' é o do sinal e da cruz (o ordinal). */
		void peca(Peca peca, int estado);

		/** Começa um grupo de peças (o renderizador troca a luz: a do pé, a do pedaço no chão, a do mastro deitado). */
		default void grupo(Grupo grupo) {
		}
	}

	/** Os grupos do desenho: a cancela presa no pé, o pedaço no chão e o mastro deitado. */
	public enum Grupo { NO_PE, PEDACO, MASTRO }

	// --------------------------------------------------------------------------------- a convenção
	/** O +X do modelo vira o rumo (convenção do Carro.rumo). ⚑ A única conta do giro horizontal da cancela. */
	public static void girarParaORumo(Destino d, double rumo) {
		d.girarY(-rumo - 90);
	}

	/** O +X do modelo sobe 'graus' acima da horizontal (negativo: desce). */
	public static void erguer(Destino d, double graus) {
		d.girarZ(graus);
	}

	/**
	 * Para onde olha a frente da caixa da lança de rumo dado (o -Z do modelo da caixa: o rumo - 90, de 0 a 360): o lado
	 * de quem chega, para onde o sinal e a cruz do mastro olham. O pivô fica do outro lado (PIVO_Z).
	 */
	public static double frenteDaCaixa(double rumo) {
		double f = (rumo - 90) % 360;
		return f < 0 ? f + 360 : f;
	}

	/** O rumo (graus, de 0 a 360) do vetor horizontal (vx, vz): o inverso de (-sen r, cos r). */
	public static double rumoDoVetor(double vx, double vz) {
		double r = Math.toDegrees(Math.atan2(-vx, vz));
		return r < 0 ? r + 360 : r;
	}

	/** O vetor horizontal (de tamanho 1) do rumo, em graus. */
	public static double[] vetorDoRumo(double rumo) {
		double a = Math.toRadians(rumo);
		return new double[] {-Math.sin(a), Math.cos(a)};
	}

	/**
	 * O ROTATION_16 do bloco cuja frente olha para o rumo dado (a convenção do letreiro em pé do jogo: 0 olha para o
	 * sul, 4 para o oeste, 8 para o norte, 12 para o leste).
	 */
	public static int rotacao16(double rumo) {
		return Math.floorMod((int) Math.round(rumo / 22.5), 16);
	}

	/** Para onde olha a frente do bloco de ROTATION_16 'r' (o rumo, em graus). */
	public static double rumoDaRotacao16(int r) {
		return Math.floorMod(r, 16) * 22.5;
	}

	// --------------------------------------------------------------------------------- os quadros
	/** O quadro da caixa: o modelo girado em volta do meio da coluna, com o +X no rumo da lança. */
	private static void quadroDaCaixa(Destino d, FichaDaCancela f) {
		d.mover(0.5, 0, 0.5);
		girarParaORumo(d, f.rumo());
		d.mover(-0.5, 0, -0.5);
	}

	/** Da caixa para o quadro da lança: a origem no pivô, o +X ao longo da lança (o eixo dela passa na origem). */
	private static void daCaixaParaALanca(Destino d, FichaDaCancela f) {
		d.mover(PIVO_X, PIVO_Y, PIVO_Z);
		erguer(d, f.lancaNaCaixa() ? f.erguida() : 0);
	}

	/** O quadro do pedaço no chão: a origem no começo do eixo dele, o +X ao longo dele. */
	private static void quadroDoPedaco(Destino d, FichaDaCancela f) {
		d.mover(f.pedacoX(), f.pedacoY() + MEIA_ALTURA_DA_LANCA, f.pedacoZ());
		girarParaORumo(d, f.pedacoRumo());
		erguer(d, f.pedacoInclinacao());
	}

	/** O quadro do mastro deitado: a origem no começo do eixo, o +Y (o alto do poste) ao longo dele, a frente para cima. */
	private static void quadroDoMastro(Destino d, FichaDaCancela f) {
		d.mover(f.mastroX(), f.mastroY() + RAIO_DO_POSTE, f.mastroZ());
		girarParaORumo(d, f.mastroRumo());
		d.girarZ(f.mastroInclinacao() - 90);
		d.girarY(90);
	}

	// --------------------------------------------------------------------------------- o desenho
	/**
	 * Desenha tudo o que a ficha pede em volta do pé: a caixa, o contrapeso e a lança (só no pé INTEIRO e com o
	 * mastro de pé), o pedaço no chão e a parte deitada do mastro. 'peInteiro' é o estado do bloco (o toco não tem caixa).
	 */
	public static void desenhar(FichaDaCancela f, boolean peInteiro, Destino d) {
		if (peInteiro && f.mastro() != Mastro.DERRUBADO) {
			d.grupo(Grupo.NO_PE);
			d.empilhar();
			quadroDaCaixa(d, f);
			d.peca(Peca.CAIXA, 0);
			daCaixaParaALanca(d, f);
			d.mover(0, -0.5, -0.5);
			d.peca(Peca.CONTRAPESO, 0);
			if (f.lancaNaCaixa()) {
				lanca(d, f.comprimento(), f.desbotada(), f.lanca() == Lanca.QUEBRADA, false);
			}
			d.desempilhar();
		}
		if (f.temPedaco()) {
			d.grupo(Grupo.PEDACO);
			d.empilhar();
			quadroDoPedaco(d, f);
			d.mover(0, -0.5, -0.5);
			lanca(d, f.pedacoComprimento(), f.desbotada(), false, f.lanca() == Lanca.QUEBRADA);
			d.desempilhar();
		}
		if (f.mastroDeitado()) {
			d.grupo(Grupo.MASTRO);
			d.empilhar();
			quadroDoMastro(d, f);
			d.mover(-0.5, 0, -0.5);
			for (int i = 0; i < f.postesDeitados(); i++) {
				d.peca(Peca.POSTE, 0);
				d.mover(0, 1, 0);
			}
			d.peca(Peca.SINAL, f.sinal().ordinal());
			d.mover(0, 1, 0);
			d.peca(Peca.CRUZ, f.cruz().ordinal());
			d.desempilhar();
		}
	}

	/**
	 * Uma lança de 'comprimento' blocos ao longo de +X, a partir da origem (o eixo dela em y 0,5 e z 0,5 do bloco):
	 * gomos de 1 bloco (a listra de 8 px vermelha e 8 px branca) e o último esticado (de 0,5 a 1,5 bloco). O último
	 * é a PONTA (com o refletor) ou, na lança partida, a PARTIDA; o primeiro do pedaço que caiu é a PARTIDA virada.
	 */
	static void lanca(Destino d, double comprimento, boolean desbotada, boolean pontaPartida, boolean comecoPartido) {
		int n = Math.max(1, (int) Math.round(comprimento));
		double ultimo = comprimento - (n - 1);
		d.empilhar();
		for (int i = 0; i < n; i++) {
			boolean fim = i == n - 1;
			if (fim) {
				d.empilhar();
				d.escalar(ultimo, 1, 1);
				d.peca(pontaPartida ? partida(desbotada) : desbotada ? Peca.PONTA_DESBOTADA : Peca.PONTA, 0);
				d.desempilhar();
			} else if (i == 0 && comecoPartido) {
				// a ponta partida no começo do pedaço: a PARTIDA virada (girada em volta do meio do bloco)
				d.empilhar();
				d.mover(0.5, 0, 0.5);
				d.girarY(180);
				d.mover(-0.5, 0, -0.5);
				d.peca(partida(desbotada), 0);
				d.desempilhar();
			} else {
				d.peca(desbotada ? Peca.LANCA_DESBOTADA : Peca.LANCA, 0);
			}
			d.mover(1, 0, 0);
		}
		d.desempilhar();
	}

	private static Peca partida(boolean desbotada) {
		return desbotada ? Peca.PARTIDA_DESBOTADA : Peca.PARTIDA;
	}

	// --------------------------------------------------------------------------------- os pontos
	/** O pivô da lança, relativo ao canto do pé. */
	public static double[] pivo(FichaDaCancela f) {
		Matriz m = new Matriz();
		quadroDaCaixa(m, f);
		daCaixaParaALanca(m, f);
		return m.noMundo(0, 0, 0);
	}

	/** A ponta da lança presa (o fim do eixo dela), relativa ao canto do pé. */
	public static double[] pontaDaLanca(FichaDaCancela f) {
		Matriz m = new Matriz();
		quadroDaCaixa(m, f);
		daCaixaParaALanca(m, f);
		return m.noMundo(f.lancaNaCaixa() ? f.comprimento() : 0, 0, 0);
	}

	/** O começo e o fim do eixo do pedaço no chão: {x0, y0, z0, x1, y1, z1}, relativos ao canto do pé. */
	public static double[] eixoDoPedaco(FichaDaCancela f) {
		Matriz m = new Matriz();
		quadroDoPedaco(m, f);
		double[] a = m.noMundo(0, 0, 0);
		double[] b = m.noMundo(f.pedacoComprimento(), 0, 0);
		return new double[] {a[0], a[1], a[2], b[0], b[1], b[2]};
	}

	/** O começo e o fim do eixo do mastro deitado: {x0, y0, z0, x1, y1, z1}, relativos ao canto do pé. */
	public static double[] eixoDoMastro(FichaDaCancela f) {
		Matriz m = new Matriz();
		quadroDoMastro(m, f);
		double[] a = m.noMundo(0, 0, 0);
		double[] b = m.noMundo(0, f.comprimentoDoMastroDeitado(), 0);
		return new double[] {a[0], a[1], a[2], b[0], b[1], b[2]};
	}

	/** A frente (a direção da face que se lê) do sinal deitado: o -Z do modelo depois dos giros. */
	public static double[] frenteDoMastroDeitado(FichaDaCancela f) {
		Matriz m = new Matriz();
		quadroDoMastro(m, f);
		return m.direcao(0, 0, -1);
	}

	// --------------------------------------------------------------------------------- a matriz
	/** Uma peça desenhada na Matriz: qual e o quadro dela (o canto 0, 0, 0 e os três eixos do bloco). */
	public record Desenho(Peca peca, int estado, double[] origem, double[] eixoX, double[] eixoY, double[] eixoZ) {
		/** O ponto (x, y, z) do bloco da peça no espaço do pé. */
		public double[] ponto(double x, double y, double z) {
			return new double[] {this.origem[0] + this.eixoX[0] * x + this.eixoY[0] * y + this.eixoZ[0] * z,
					this.origem[1] + this.eixoX[1] * x + this.eixoY[1] * y + this.eixoZ[1] * z,
					this.origem[2] + this.eixoX[2] * x + this.eixoY[2] * y + this.eixoZ[2] * z};
		}
	}

	/**
	 * Faz o que o PoseStack faz: cada operação multiplica pela direita (vale no quadro já girado). Os giros são os
	 * do Axis do jogo (pela mão direita: o girarY de +a leva o +X para (cos a, 0, -sen a)). Guarda as peças desenhadas.
	 */
	public static final class Matriz implements Destino {
		private double[][] r = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
		private double[] t = new double[3];
		private final Deque<double[][]> pilhaR = new ArrayDeque<>();
		private final Deque<double[]> pilhaT = new ArrayDeque<>();
		private final List<Desenho> desenhos = new ArrayList<>();

		@Override
		public void empilhar() {
			this.pilhaR.push(new double[][] {this.r[0].clone(), this.r[1].clone(), this.r[2].clone()});
			this.pilhaT.push(this.t.clone());
		}

		@Override
		public void desempilhar() {
			this.r = this.pilhaR.pop();
			this.t = this.pilhaT.pop();
		}

		@Override
		public void mover(double x, double y, double z) {
			for (int i = 0; i < 3; i++) {
				this.t[i] += this.r[i][0] * x + this.r[i][1] * y + this.r[i][2] * z;
			}
		}

		@Override
		public void girarX(double graus) {
			double a = Math.toRadians(graus);
			this.multiplicar(new double[][] {{1, 0, 0}, {0, Math.cos(a), -Math.sin(a)}, {0, Math.sin(a), Math.cos(a)}});
		}

		@Override
		public void girarY(double graus) {
			double a = Math.toRadians(graus);
			this.multiplicar(new double[][] {{Math.cos(a), 0, Math.sin(a)}, {0, 1, 0}, {-Math.sin(a), 0, Math.cos(a)}});
		}

		@Override
		public void girarZ(double graus) {
			double a = Math.toRadians(graus);
			this.multiplicar(new double[][] {{Math.cos(a), -Math.sin(a), 0}, {Math.sin(a), Math.cos(a), 0}, {0, 0, 1}});
		}

		@Override
		public void escalar(double x, double y, double z) {
			this.multiplicar(new double[][] {{x, 0, 0}, {0, y, 0}, {0, 0, z}});
		}

		@Override
		public void peca(Peca peca, int estado) {
			this.desenhos.add(new Desenho(peca, estado, this.t.clone(), this.direcao(1, 0, 0), this.direcao(0, 1, 0), this.direcao(0, 0, 1)));
		}

		private void multiplicar(double[][] m) {
			double[][] n = new double[3][3];
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 3; j++) {
					n[i][j] = this.r[i][0] * m[0][j] + this.r[i][1] * m[1][j] + this.r[i][2] * m[2][j];
				}
			}
			this.r = n;
		}

		/** O ponto do quadro de agora no espaço de fora. */
		public double[] noMundo(double x, double y, double z) {
			double[] w = new double[3];
			for (int i = 0; i < 3; i++) {
				w[i] = this.t[i] + this.r[i][0] * x + this.r[i][1] * y + this.r[i][2] * z;
			}
			return w;
		}

		/** Uma direção do quadro de agora no espaço de fora (sem a translação). */
		public double[] direcao(double x, double y, double z) {
			return new double[] {this.r[0][0] * x + this.r[0][1] * y + this.r[0][2] * z, this.r[1][0] * x + this.r[1][1] * y + this.r[1][2] * z,
					this.r[2][0] * x + this.r[2][1] * y + this.r[2][2] * z};
		}

		/** As peças desenhadas, na ordem. */
		public List<Desenho> desenhos() {
			return this.desenhos;
		}
	}
}
