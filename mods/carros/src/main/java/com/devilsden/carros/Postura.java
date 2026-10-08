package com.devilsden.carros;

/**
 * A POSE do veículo (ajuste do M4a, pedido do dono de 06/10/2026: "além de ficar totalmente perpendicular
 * ao solo, o carro poderia ficar inclinado na diagonal direita ou esquerda"). Uma conta só, que o desenho
 * (CarroRenderer) e a colisão (Pegada) fazem igual, do chão para o modelo:
 * 1. o RUMO (a guinada): a frente do modelo, em -Z, vai para (-sen rumo, cos rumo);
 * 2. a INCLINAÇÃO da rua (a arfagem): positiva levanta a frente;
 * 3. o ASSENTO: o ponto mais baixo da seção girada encosta no chão, com a sombra centrada no meio do carro;
 * 4. a ROLAGEM: positiva desce o lado direito do carro (+X). 0 = de rodas; ±90 = de lado; 180 = capotado;
 *    no meio, na diagonal (sempre com um apoio: o barranco, a areia, o poste).
 * Depois disso, o CarroRenderer desvira o modelo (escala -1, -1, 1). Medidas em blocos.
 * Conta pura (CarrosTest).
 */
public final class Postura {
	private Postura() {
	}

	/** O jeito do veículo, pela rolagem. */
	public enum Jeito {
		RODAS, NA_DIAGONAL, DE_LADO, TOMBADO, CAPOTADO;

		public static Jeito de(float rolagem) {
			float a = Math.abs(rolagem);
			// até 20 graus, de rodas: a suspensão rola o carro meio na pista e meio no acostamento ~18 graus
			// (Frota.apoiarNasRodas); a diagonal começa em 20 (meio enterrado na areia)
			if (a < 20) {
				return RODAS;
			}
			if (a < 75) {
				return NA_DIAGONAL;
			}
			if (a < 105) {
				return DE_LADO;
			}
			return a < 165 ? TOMBADO : CAPOTADO;
		}
	}

	/**
	 * Onde o veículo se apoia: no chão (de rodas, de lado, capotado) ou, na diagonal, no que o segura; BICICLETARIO, a
	 * bicicleta presa, quase em pé, encostada no arco (Bicicletarios).
	 */
	public enum Apoio {
		CHAO, TALUDE, CORTE, POSTE, AREIA, CALCADA, DESCANSO, PAREDE, BICICLETARIO
	}

	/** Quem recebe a pose: o PoseStack do desenho ou a Matriz da conta. Ângulos em graus, como o Axis do jogo. */
	public interface Destino {
		void mover(double x, double y, double z);

		void girarX(double graus);

		void girarY(double graus);

		void girarZ(double graus);
	}

	/** Faz o que o PoseStack faz: cada operação multiplica pela direita (vale no referencial já girado). */
	public static final class Matriz implements Destino {
		private final double[][] r = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
		private final double[] t = new double[3];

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

		private void multiplicar(double[][] m) {
			double[][] n = new double[3][3];
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 3; j++) {
					n[i][j] = this.r[i][0] * m[0][j] + this.r[i][1] * m[1][j] + this.r[i][2] * m[2][j];
				}
			}
			for (int i = 0; i < 3; i++) {
				System.arraycopy(n[i], 0, this.r[i], 0, 3);
			}
		}

		/** O ponto do modelo (blocos, no espaço do gerador) no mundo (relativo ao meio do carro no chão). */
		public double[] noMundo(double x, double y, double z) {
			double[] w = new double[3];
			for (int i = 0; i < 3; i++) {
				w[i] = this.t[i] + this.r[i][0] * x + this.r[i][1] * y + this.r[i][2] * z;
			}
			return w;
		}

		/** O ponto do mundo (relativo ao meio do carro no chão) no modelo: a inversa (R transposta). */
		public double[] noModelo(double x, double y, double z) {
			double dx = x - this.t[0];
			double dy = y - this.t[1];
			double dz = z - this.t[2];
			return new double[] {this.r[0][0] * dx + this.r[1][0] * dy + this.r[2][0] * dz, this.r[0][1] * dx + this.r[1][1] * dy + this.r[2][1] * dz,
					this.r[0][2] * dx + this.r[1][2] * dy + this.r[2][2] * dz};
		}

		/** Uma direção do mundo no modelo (sem a translação). */
		public double[] direcaoNoModelo(double x, double y, double z) {
			return new double[] {this.r[0][0] * x + this.r[1][0] * y + this.r[2][0] * z, this.r[0][1] * x + this.r[1][1] * y + this.r[2][1] * z,
					this.r[0][2] * x + this.r[1][2] * y + this.r[2][2] * z};
		}
	}

	/**
	 * Aplica a pose (a guinada, a arfagem, o assento e a rolagem) no destino. A seção de avião (M4A2a; TipoDeCarro.aviao) não
	 * assenta: a pose é rígida, em volta da origem dela (o meio da seção), e a montagem (Montagem) põe cada uma no lugar dela do
	 * avião; o assento pela seção encostaria o avião pela ponta da asa (o plano, 2.2).
	 */
	public static void aplicar(TipoDeCarro t, float rumo, float inclinacao, float rolagem, int rodas, int amassado, int extras, Destino d) {
		d.girarY(180 - rumo);
		// a frente do modelo fica em -Z: +inclinação levanta a frente (⛑ 06/10/2026, o sinal estava trocado)
		d.girarX(inclinacao);
		if (!t.aviao()) {
			double[] a = assento(t, rolagem, rodas, amassado, extras);
			d.mover(a[0], a[1], 0);
		}
		d.girarZ(-rolagem);
	}

	/** A pose do carro numa Matriz (para a colisão e as contas). */
	public static Matriz matriz(Carro c) {
		Matriz m = new Matriz();
		aplicar(c.tipo(), c.rumo(), c.inclinacao(), c.rolagem(), c.rodas(), c.amassado(), c.extras(), m);
		return m;
	}

	/**
	 * O assento: o quanto mover (x, y) no referencial da rua para que o ponto mais baixo da seção girada
	 * encoste no chão e a sombra fique centrada. Com rolagem 0, 0 de lado e -b de altura (o carro sem pneus
	 * desce até o aro, o sem rodas até a lataria); com 180, a altura toda (o teto no chão).
	 */
	public static double[] assento(TipoDeCarro t, float rolagem, int rodas, int amassado, int extras) {
		double r = Math.toRadians(-rolagem);
		double c = Math.cos(r);
		double s = Math.sin(r);
		double minX = Double.MAX_VALUE;
		double maxX = -Double.MAX_VALUE;
		double minY = Double.MAX_VALUE;
		for (double[] p : t.secao(rodas, amassado, extras)) {
			double x = p[0] * c - p[1] * s;
			double y = p[0] * s + p[1] * c;
			minX = Math.min(minX, x);
			maxX = Math.max(maxX, x);
			minY = Math.min(minY, y);
		}
		return new double[] {-(minX + maxX) / 2, -minY};
	}
}
