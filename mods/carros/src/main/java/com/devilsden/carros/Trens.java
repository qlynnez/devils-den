package com.devilsden.carros;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.estrada.FerroviaNoChao;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.ObrasDoTrilho;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A GEOMETRIA DOS TRENS NO TRILHO (M4A1b, parte 2; o estudo dos trens, 4.1; a crítica do M4A1, 2.2): conta pura.
 * <ul>
 * <li>O TOPO DO TRILHO debaixo de um ponto da via é o da construção (a via contínua, 07/10/2026): o topo do lastro em linha
 * reta entre as bordas do passo do dono que desenha o trilho ali (ObrasDoTrilho.topoDoLastro, a mesma conta do modelo: as
 * bordas em px inteiros, o vizinho começando onde o dono acaba), mais o TOPO_DO_TRILHO (3 px: o dormente e o boleto;
 * GeometriaDoTrilho). Nenhum degrau de bloco a bloco: as rodas andam no plano que o bloco desenha.</li>
 * <li>NO TRILHO, o veículo de meio na estação s e frente para o 'sentido' tem os pivôs dos truques nas estações s ± b (b, a
 * meia distância entre os pivôs: TipoDeCarro.truque): o rumo é a corda entre os dois, a inclinação sai das duas alturas
 * (sen = (hA − hB)/2b) e o chão é a média. A altura de cada pivô é a do truque apoiado nos eixos dele (a via contínua,
 * 07/10/2026): a média do topo do trilho debaixo de cada eixo ({@link #eixosDoTruque}), e não o topo debaixo do pivô: o
 * truque não se inclina no desenho, e assim as rodas ficam a menos de 1 px do trilho mesmo onde a rampa muda de um bloco
 * para o outro. Na curva, cada truque
 * segue o trilho debaixo dele e gira em volta do pivô (o Mecanismo: o giro POSITIVO leva a ponta da frente do truque para a
 * DIREITA do veículo; numa curva para a direita, o da frente gira positivo e o de trás, negativo).</li>
 * <li>A CAIXA (o retângulo do veículo no chão, girado) sai das caixas da colisão postas na pose (Postura): serve para o teste
 * dos eixos separados (SAT) entre os veículos, com a folga.</li>
 * <li>O CHÃO ao lado do trilho (o do veículo fora dele) é o da construção: a coroa na laje do dono (o topo do lastro contínuo),
 * o ombro 4 px abaixo da vizinha da coroa (ObrasDoTrilho.topo, 1 ou 2 px abaixo da laje), a berma 8 px abaixo dela e o talude
 * a 45° até o chão cru (a regra da Estrada.talude que o Trilhos usa), ou o chão cru longe dele.</li>
 * </ul>
 * O sentido do Carro: o rumo como o do jogo (0 sul, 90 oeste: a frente em (−sen, cos)); a direita do veículo é (−f.z, f.x).
 */
public final class Trens {
	/** As rodas do truque que saiu do trilho ficam isto abaixo do topo do trilho (px): no lastro, entre os dormentes (proposta do agente). */
	public static final double AFUNDA = 6;

	private Trens() {
	}

	// =============================================================================================== os vetores
	/** O rumo (graus, como o do jogo: 0 sul, 90 oeste) da direção (fx, fz). */
	public static float rumo(double fx, double fz) {
		double r = Math.toDegrees(Math.atan2(-fx, fz));
		return (float) (r < 0 ? r + 360 : r);
	}

	/** A frente (x, z) do rumo. */
	public static double[] frente(double rumo) {
		double r = Math.toRadians(rumo);
		return new double[] {-Math.sin(r), Math.cos(r)};
	}

	/** A direita (x, z) de quem olha para f: (−f.z, f.x). */
	public static double[] direita(double[] f) {
		return new double[] {-f[1], f[0]};
	}

	/** A posição de (x, z) no trecho, olhando só os pontos perto (a linha é comprida). */
	public static Posicao posicao(Trecho t, double x, double z) {
		int[] j = Povoados.indicesPerto(t, x, z, x, z, Povoados.PASSO + 24);
		return j == null ? Povoados.posicao(t, x, z) : Povoados.posicao(t, x, z, j[0], j[1]);
	}

	// ========================================================================================= o topo do trilho
	/**
	 * O topo do trilho (blocos) na estação s: o topo do lastro contínuo da via ali (ObrasDoTrilho.topoDoLastro: o plano que o
	 * bloco dono desenha, de uma borda do passo à outra) mais o TOPO_DO_TRILHO. É a função da altura do trilho: o pivô do
	 * truque fica exatamente no boleto, em qualquer ponto do passo (o TrensTest e o ComposicoesTest conferem contra o modelo).
	 */
	public static double topoDoTrilho(FerroviaNoChao f, Trilho t, double s) {
		return (f.obras(t).topoDoLastro(s) + GeometriaDoTrilho.TOPO_DO_TRILHO) / 16.0;
	}

	/**
	 * Os eixos do truque do tipo (px ao longo, a partir do pivô): os do truque do vagão a ±13 (lab/veiculos/_trem.py,
	 * EIXOS_VAGAO, também o do metrô), os três da locomotiva a −30, 0 e 30 (lab/veiculos/locomotiva.py); o auto de linha não
	 * tem truque (o rodeiro é o pivô), nem o do metrô (a 2ª parte da 4C, 13/11/2026). O TrensTest confere contra as rodas dos modelos.
	 */
	public static double[] eixosDoTruque(TipoDeCarro tipo) {
		return tipo == TipoDeCarro.LOCOMOTIVA ? new double[] {-30, 0, 30}
				: tipo == TipoDeCarro.AUTO_DE_LINHA || tipo == TipoDeCarro.AUTO_DE_LINHA_DO_METRO ? new double[] {0} : new double[] {-13, 13};
	}

	/** A altura (blocos) do pivô do truque na estação s, apoiado nos eixos: a média do topo do trilho debaixo de cada um. */
	public static double alturaDoTruque(FerroviaNoChao f, Trilho t, TipoDeCarro tipo, double s) {
		double soma = 0;
		double[] eixos = eixosDoTruque(tipo);
		for (double e : eixos) {
			soma += topoDoTrilho(f, t, s + e / 16.0);
		}
		return soma / eixos.length;
	}

	/** O topo do lastro (blocos) na estação s: a laje da coroa (o chão dos truques fora do trilho, na coroa). */
	static double topoDoLastro(FerroviaNoChao f, Trilho t, double s) {
		return f.obras(t).topoDoLastro(s) / 16.0;
	}

	// ============================================================================================ no trilho
	/**
	 * A pose de um veículo de trilho: o meio (x, z), o chão (o do meio da corda entre os pivôs), o rumo, a inclinação, o giro de
	 * cada truque (graus; o Mecanismo) e a inclinação de cada truque em relação ao corpo (graus; o Mecanismo: o truque segue o
	 * trilho debaixo dos eixos dele, a via contínua).
	 */
	public record NaVia(double x, double z, double chao, float rumo, float inclinacao, float giroDaFrente, float giroDeTras, float inclinaDaFrente,
			float inclinaDeTras) {
	}

	/** Os pivôs dos truques do tipo: a meia distância entre eles (blocos). */
	static double meiaBase(TipoDeCarro tipo) {
		return tipo.truque / 16.0;
	}

	/** O veículo de trilho com o meio na estação s da via e a frente para o 'sentido' (+1: as estações maiores). */
	public static NaVia naVia(FerroviaNoChao f, Trilho t, TipoDeCarro tipo, double s, int sentido) {
		double b = meiaBase(tipo);
		double sA = s + sentido * b;
		double sB = s - sentido * b;
		double[] pa = Povoados.pontoNaEstacao(t.trecho(), sA);
		double[] pb = Povoados.pontoNaEstacao(t.trecho(), sB);
		return pose(f, t, tipo, pa, alturaDoTruque(f, t, tipo, sA), sA, pb, alturaDoTruque(f, t, tipo, sB), sB, sentido, b, Float.NaN);
	}

	/**
	 * O veículo de trilho com o truque da FRENTE fora do trilho (o descarrilado na agulha, o primeiro da cauda da sanfona): o de
	 * trás nos trilhos, o da frente a 'desvio' blocos do eixo (o lado pela normal do trecho, (−d.z, d.x)) e afundado no lastro
	 * (AFUNDA), ou, 'semTruque', com a ponta do estrado no lastro (o truque arrancado: TipoDeCarro.semRodas). O truque da frente
	 * fica torto ('giroFora', graus).
	 */
	public static NaVia comAFrenteFora(FerroviaNoChao f, Trilho t, TipoDeCarro tipo, double s, int sentido, double desvio, boolean semTruque,
			float giroFora) {
		double b = meiaBase(tipo);
		double sA = s + sentido * b;
		double sB = s - sentido * b;
		double[] pa = Povoados.pontoNaEstacao(t.trecho(), sA);
		double[] d = Povoados.direcaoNaEstacao(t.trecho(), sA);
		pa = new double[] {pa[0] - d[1] * desvio, pa[1] + d[0] * desvio};
		double[] pb = Povoados.pontoNaEstacao(t.trecho(), sB);
		double hA = semTruque ? topoDoLastro(f, t, sA) - tipo.semRodas / 16.0 : topoDoTrilho(f, t, sA) - AFUNDA / 16.0;
		return pose(f, t, tipo, pa, hA, sA, pb, alturaDoTruque(f, t, tipo, sB), sB, sentido, b, giroFora);
	}

	/**
	 * A pose pela corda entre os pivôs (pa, a frente, e pb), as alturas deles, o giro dos truques pelo trilho debaixo de cada um
	 * e a inclinação de cada truque (a do trilho entre os eixos dele menos a do corpo; o da frente fora do trilho, 0).
	 */
	private static NaVia pose(FerroviaNoChao f, Trilho t, TipoDeCarro tipo, double[] pa, double hA, double sA, double[] pb, double hB, double sB,
			int sentido, double b, float giroDaFrenteFixo) {
		double dx = pa[0] - pb[0];
		double dz = pa[1] - pb[1];
		double l = Math.hypot(dx, dz);
		double[] fr = {dx / l, dz / l};
		double seno = Math.max(-1, Math.min(1, (hA - hB) / (2 * b)));
		float inclinacao = (float) Math.toDegrees(Math.asin(seno));
		boolean foraDoTrilho = !Float.isNaN(giroDaFrenteFixo);
		float giroA = foraDoTrilho ? giroDaFrenteFixo : giro(t, sA, sentido, fr);
		float giroB = giro(t, sB, sentido, fr);
		float inclinaA = foraDoTrilho ? 0 : inclinaDoTruque(f, t, tipo, sA, sentido) - inclinacao;
		float inclinaB = inclinaDoTruque(f, t, tipo, sB, sentido) - inclinacao;
		return new NaVia((pa[0] + pb[0]) / 2, (pa[1] + pb[1]) / 2, (hA + hB) / 2, rumo(fr[0], fr[1]), inclinacao, giroA, giroB, inclinaA, inclinaB);
	}

	/**
	 * A inclinação (graus, positiva sobe para o 'sentido') do trilho entre os eixos de ponta do truque na estação s: a reta do
	 * eixo de trás ao da frente (o truque apoiado nos dois). Sem truque (o rodeiro do auto de linha), 0.
	 */
	public static float inclinaDoTruque(FerroviaNoChao f, Trilho t, TipoDeCarro tipo, double s, int sentido) {
		double[] eixos = eixosDoTruque(tipo);
		double e = eixos[eixos.length - 1] / 16.0;
		if (e <= 0) {
			return 0;
		}
		double frente = topoDoTrilho(f, t, s + sentido * e);
		double tras = topoDoTrilho(f, t, s - sentido * e);
		return (float) Math.toDegrees(Math.atan((frente - tras) / (2 * e)));
	}

	/**
	 * Onde fica (blocos, no mundo) o ponto (x, y, z) do truque k do veículo (px no espaço do gerador, a partir do pivô dele, que
	 * fica na altura do eixo, raioDaRoda acima do topo do trilho: lab/veiculos/_trem.py; a frente em -z), com o giro e a
	 * inclinação do Mecanismo e a pose do corpo: a conta do desenho (CarroRenderer: o truque gira primeiro na inclinação, em
	 * volta do x dele, depois no giro, em volta do y; o corpo, pela Postura). O pé da roda é y = −raioDaRoda. Para os testes.
	 */
	public static double[] noTruque(Carro c, Mecanismo m, int k, double x, double y, double z) {
		double[] p = giraNoTruque(m, k, x, y, z);
		double pivo = (k == 0 ? -1 : 1) * c.tipo().truque;
		return noMundo(c, p[0] / 16.0, (c.tipo().raioDaRoda + p[1]) / 16.0, (pivo + p[2]) / 16.0);
	}

	/**
	 * O ponto (x, y, z) do truque k (px no espaço do gerador, a partir do pivô) depois da inclinação (em volta do x: a ponta da
	 * frente, -z, sobe) e do giro (em volta do y: a ponta da frente vai para a direita, +x) do Mecanismo, nessa ordem (a do
	 * ModelPart). O TrensTest confere contra a conta do jogo com os sinais do CarroRenderer.
	 */
	public static double[] giraNoTruque(Mecanismo m, int k, double x, double y, double z) {
		double i = Math.toRadians(m.inclina(k));
		double g = Math.toRadians(m.giro(k));
		double y1 = y * Math.cos(i) - z * Math.sin(i);
		double z1 = y * Math.sin(i) + z * Math.cos(i);
		double x2 = x * Math.cos(g) - z1 * Math.sin(g);
		double z2 = x * Math.sin(g) + z1 * Math.cos(g);
		return new double[] {x2, y1, z2};
	}

	/**
	 * O giro (graus) do truque na estação s de quem tem a frente 'fr': o ângulo da tangente do trilho ali (no sentido do
	 * veículo) a partir da frente, positivo para a DIREITA (o Mecanismo).
	 */
	static float giro(Trilho t, double s, int sentido, double[] fr) {
		double[] d = Povoados.direcaoNaEstacao(t.trecho(), s);
		double tx = d[0] * sentido;
		double tz = d[1] * sentido;
		double[] r = direita(fr);
		return (float) Math.toDegrees(Math.atan2(tx * r[0] + tz * r[1], tx * fr[0] + tz * fr[1]));
	}

	// ============================================================================================ a caixa
	/**
	 * O retângulo do veículo no chão (blocos): o meio, a frente (vetor de tamanho 1), o meio comprimento ao longo dela e a meia
	 * largura de lado. Para o teste dos eixos separados (SAT).
	 */
	public record Caixa(double x, double z, double fx, double fz, double meio, double meia) {
		/** Os quatro cantos {x, z}. */
		public double[][] cantos() {
			double rx = -this.fz;
			double rz = this.fx;
			return new double[][] {{this.x + this.fx * this.meio + rx * this.meia, this.z + this.fz * this.meio + rz * this.meia},
				{this.x + this.fx * this.meio - rx * this.meia, this.z + this.fz * this.meio - rz * this.meia},
				{this.x - this.fx * this.meio - rx * this.meia, this.z - this.fz * this.meio - rz * this.meia},
				{this.x - this.fx * this.meio + rx * this.meia, this.z - this.fz * this.meio + rz * this.meia}};
		}

		/** Os dois retângulos se encostam, a menos de 'folga' um do outro? (nenhum eixo separa: SAT) */
		public boolean cruza(Caixa o, double folga) {
			double[][] a = this.cantos();
			double[][] b = o.cantos();
			double[][] eixos = {{this.fx, this.fz}, {-this.fz, this.fx}, {o.fx, o.fz}, {-o.fz, o.fx}};
			for (double[] e : eixos) {
				double aMin = Double.MAX_VALUE;
				double aMax = -Double.MAX_VALUE;
				double bMin = Double.MAX_VALUE;
				double bMax = -Double.MAX_VALUE;
				for (int i = 0; i < 4; i++) {
					double pa = a[i][0] * e[0] + a[i][1] * e[1];
					double pb = b[i][0] * e[0] + b[i][1] * e[1];
					aMin = Math.min(aMin, pa);
					aMax = Math.max(aMax, pa);
					bMin = Math.min(bMin, pb);
					bMax = Math.max(bMax, pb);
				}
				if (aMax + folga <= bMin || bMax + folga <= aMin) {
					return false;
				}
			}
			return true;
		}

		/** O retângulo do mundo que contém a caixa: {x0, z0, x1, z1}. */
		public double[] envelope() {
			double[] e = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (double[] c : this.cantos()) {
				e[0] = Math.min(e[0], c[0]);
				e[1] = Math.min(e[1], c[1]);
				e[2] = Math.max(e[2], c[0]);
				e[3] = Math.max(e[3], c[1]);
			}
			return e;
		}

		/** Alguns pontos da caixa (os cantos, um pouco para dentro, os meios das bordas e o meio): onde se mede o chão. */
		public double[][] amostras() {
			double m = Math.max(0, this.meio - 0.25);
			double w = Math.max(0, this.meia - 0.25);
			double rx = -this.fz;
			double rz = this.fx;
			double[][] p = new double[9][];
			int k = 0;
			for (int i = -1; i <= 1; i++) {
				for (int j = -1; j <= 1; j++) {
					p[k++] = new double[] {this.x + this.fx * m * i + rx * w * j, this.z + this.fz * m * i + rz * w * j};
				}
			}
			return p;
		}
	}

	/** O ponto do modelo (blocos, no espaço do gerador: a frente em −z) no mundo: {x, y, z}. */
	public static double[] noMundo(Carro c, double mx, double my, double mz) {
		double[] w = Postura.matriz(c).noMundo(mx, my, mz);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	/** A caixa do veículo na pose dele: as caixas da colisão (TipoDeCarro.caixas) postas no mundo, no rumo dele. */
	public static Caixa caixa(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double[] f = frente(c.rumo());
		double[] r = direita(f);
		double fMin = Double.MAX_VALUE;
		double fMax = -Double.MAX_VALUE;
		double rMin = Double.MAX_VALUE;
		double rMax = -Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				double pf = w[0] * f[0] + w[2] * f[1];
				double pr = w[0] * r[0] + w[2] * r[1];
				fMin = Math.min(fMin, pf);
				fMax = Math.max(fMax, pf);
				rMin = Math.min(rMin, pr);
				rMax = Math.max(rMax, pr);
			}
		}
		double cf = (fMin + fMax) / 2;
		double cr = (rMin + rMax) / 2;
		return new Caixa(c.x() + f[0] * cf + r[0] * cr, c.z() + f[1] * cf + r[1] * cr, f[0], f[1], (fMax - fMin) / 2, (rMax - rMin) / 2);
	}

	// ============================================================================================== o chão
	/**
	 * O CHÃO perto dos trilhos (a superfície, em blocos), pela regra da construção: o trilho mais perto da coluna (o de menor
	 * |lado|, como o PlanoDaFerrovia faz nas colunas que não são donas), a faixa da seção (coroa T, ombro T − 4 px, berma T −
	 * 8 px), o talude da Estrada a 45° (até o chão cru, e nada se o aterro passa do máximo) e o chão cru mais longe. Guarda o
	 * chão cru de cada coluna (no jogo, cada medida custa ~2 ms).
	 */
	static final class Chao {
		private final FerroviaNoChao f;
		private final List<Trilho> trilhos;
		private final Greide greide;
		private final Map<Long, Integer> cru = new HashMap<>();

		Chao(FerroviaNoChao f, List<Trilho> trilhos) {
			this.f = f;
			this.trilhos = trilhos;
			this.greide = f.greide();
		}

		/** O chão cru (o bloco do topo) da coluna. */
		int cru(int x, int z) {
			return this.cru.computeIfAbsent(Desenho.chave(x, z), k -> this.greide.chaoEm(x, z));
		}

		/** A superfície (blocos) no ponto (x, z). */
		double em(double x, double z) {
			int bx = (int) Math.floor(x);
			int bz = (int) Math.floor(z);
			Trilho melhor = null;
			Posicao perto = null;
			for (Trilho t : this.trilhos) {
				Posicao p = posicao(t.trecho(), bx + 0.5, bz + 0.5);
				if (p != null && (perto == null || Math.abs(p.lado()) < Math.abs(perto.lado()))) {
					perto = p;
					melhor = t;
				}
			}
			if (melhor == null || Math.abs(perto.lado()) > PlanoDaFerrovia.ALCANCE) {
				return this.cru(bx, bz) + 1;
			}
			double a = Math.abs(perto.lado());
			double sc = Math.max(0, Math.min(melhor.trecho().comprimento(), perto.estacao()));
			int tVia = this.f.obras(melhor).topo(sc);
			PlanoDaFerrovia.Faixa faixa = PlanoDaFerrovia.faixa(a);
			if (faixa == PlanoDaFerrovia.Faixa.COROA && a <= GeometriaDoTrilho.MEIA_LAJE / 16) {
				// debaixo da laje do dono: o topo do lastro contínuo
				return this.f.obras(melhor).topoDoLastro(sc) / 16.0;
			}
			if (faixa != PlanoDaFerrovia.Faixa.TALUDE) {
				return PlanoDaFerrovia.topo(faixa, tVia) / 16.0;
			}
			// o talude (Trilhos.leito e Estrada.talude): a rampa de 45° da berma até o chão
			int h = Math.floorDiv(PlanoDaFerrovia.topo(faixa, tVia) - 1, 16);
			int chao = this.cru(bx, bz);
			if (h - 1 - chao > PlanoDaFerrovia.ATERRO_MAXIMO) {
				return chao + 1;
			}
			int d = (int) Math.ceil(a - PlanoDaFerrovia.BERMA - 1e-6);
			int y = chao < h ? Math.max(chao, h - d) : chao > h ? Math.min(chao, h + d) : chao;
			return y + 1;
		}

		/** O chão debaixo da caixa: {o mais alto, o mais baixo} das amostras dela. */
		double[] debaixo(Caixa c) {
			double alto = -Double.MAX_VALUE;
			double baixo = Double.MAX_VALUE;
			for (double[] p : c.amostras()) {
				double h = this.em(p[0], p[1]);
				alto = Math.max(alto, h);
				baixo = Math.min(baixo, h);
			}
			return new double[] {alto, baixo};
		}

		/**
		 * A inclinação do chão debaixo da caixa (o plano pelas amostras: o ombro, a berma, o talude): {ao longo da frente (graus,
		 * positiva sobe a frente: a inclinação do Carro), de lado (graus, positiva desce a direita: a rolagem)}, até INCLINA_ATE.
		 */
		double[] inclinacao(Caixa c) {
			double[][] p = c.amostras();
			double[] h = new double[9];
			for (int k = 0; k < 9; k++) {
				h[k] = this.em(p[k][0], p[k][1]);
			}
			double m = Math.max(0.25, c.meio() - 0.25);
			double w = Math.max(0.25, c.meia() - 0.25);
			// as amostras: i (de trás para a frente) por fora, j (da esquerda para a direita) por dentro
			double frente = (h[6] + h[7] + h[8] - h[0] - h[1] - h[2]) / 3 / (2 * m);
			double direita = (h[2] + h[5] + h[8] - h[0] - h[3] - h[6]) / 3 / (2 * w);
			double a = Math.max(-INCLINA_ATE, Math.min(INCLINA_ATE, Math.toDegrees(Math.atan(frente))));
			double b = Math.max(-INCLINA_ATE, Math.min(INCLINA_ATE, Math.toDegrees(Math.atan(-direita))));
			return new double[] {a, b};
		}

		/**
		 * O veículo apoiado no chão: {o chão dele (o do Carro: a base encosta no ponto mais alto), o maior vão entre a base e o
		 * chão}. A base de cada amostra (5 ao longo por 3 de lado, dentro da caixa) é a da colisão na pose (Pegada.cortar).
		 */
		double[] assentar(Carro v) {
			Caixa c = caixa(v);
			Postura.Matriz m = Postura.matriz(v);
			double[] d = m.direcaoNoModelo(0, 1, 0);
			double[][] caixas = v.tipo().caixas(v.rodas(), v.amassado(), v.extras());
			double rx = -c.fz();
			double rz = c.fx();
			double maior = -Double.MAX_VALUE;
			double menor = Double.MAX_VALUE;
			for (int i = 0; i < 5; i++) {
				for (int j = 0; j < 3; j++) {
					double ao = (i / 2.0 - 1) * Math.max(0, c.meio() - 0.2);
					double lado = (j - 1) * Math.max(0, c.meia() - 0.2);
					double x = c.x() + c.fx() * ao + rx * lado;
					double z = c.z() + c.fz() * ao + rz * lado;
					double[] corte = Pegada.cortar(m.noModelo(x - v.x(), 0, z - v.z()), d, caixas);
					if (corte == null) {
						continue;
					}
					double precisa = this.em(x, z) - corte[0];
					maior = Math.max(maior, precisa);
					menor = Math.min(menor, precisa);
				}
			}
			return maior == -Double.MAX_VALUE ? new double[] {this.em(v.x(), v.z()), 0} : new double[] {maior, maior - menor};
		}

		/**
		 * O veículo fora do trilho deitado no chão: a pose inclinada pelo plano do chão (a rolagem dada mais a de lado; 'semRolar':
		 * só a da frente, a plataforma com os contêineres) e apoiado (assentar); null se fica um vão maior que 'vao' debaixo dele.
		 */
		Carro apoiar(Carro v, double vao, boolean semRolar) {
			double[] i = this.inclinacao(caixa(v));
			Carro inclinado = v.comAngulos((float) i[0], semRolar ? v.rolagem() : (float) (v.rolagem() + i[1]));
			double[] a = this.assentar(inclinado);
			return a[1] > vao ? null : inclinado.comChao(a[0]);
		}
	}

	/** O chão debaixo do veículo fora do trilho inclina até isto (graus) de cada lado. */
	static final double INCLINA_ATE = 22;
}
