package com.devilsden.ruinas.cidade;

import java.util.List;

/**
 * A FAIXA DO AVIÃO (M4A2h, 10/10/2026; o plano do M4A2h, 3.2 e 3.4, e a crítica, 1): a silhueta de cada família grande vista de frente,
 * no plano de través (o lado l a partir do eixo da fuselagem, positivo para a direita de quem voa; a altura h a partir do eixo), que a
 * queda na metrópole arrasta pela linha. Conta pura, nos blocos (1 bloco = 1 m, como no doc 13). As Ruínas não leem o mod Carros (o porte
 * é só o nome, como nas quedas do ermo): a TABELA DAS MEDIDAS é daqui, tirada dos modelos das famílias do mod Carros em 10/10/2026 (o px
 * das FamiliasIntermunicipais, FamiliaJatoRegional, FamiliaJatoMedio e FamiliasInternacionais dividido por 16: o eixo, a barriga, as
 * naceles, as pontas das asas, a deriva) e conferida pelo teste do mod Carros na parte d (o teste 4 dela: ±0,5).
 * <p>
 * As LÂMINAS (D 3.2): a FUSELAGEM (o círculo do raio; a casca, 1 bloco em volta), os MOTORES (o disco da nacele, um de cada lado, debaixo
 * da asa baixa dos jatos ou da asa alta do turbo-hélice; a casca, 1 em volta), as ASAS (a fenda de 3 de alto na raiz a 1 na ponta, subindo
 * pelo diedro da raiz à ponta; a asa alta do turbo-hélice em cima da coroa) e a DERIVA (|l| ≤ 1, da coroa até o topo). ⚑ A crítica, 1: a
 * asa e a deriva são SÓ CASCA (passam pelo cortar do Arquiteto: o concreto cai, o aço fica); só a fuselagem e os motores têm MIOLO (sai
 * tudo, o aço também). Sem isso, a fenda da asa sem aço separava o prédio do chão e o rasgo nunca saía.
 * <p>
 * A asa quebra (a QuedaNaMetropole decide onde): a meia envergadura daquele lado encolhe ({@link Estado}); o motor que saiu deixa de
 * cortar. A geometria da asa (a altura e a espessura em cada l) é sempre a da asa inteira: a parte que ficou é a mesma.
 */
public final class FaixaDoAviao {
	/** A lâmina da silhueta. */
	public enum Lamina { FUSELAGEM, MOTOR, ASA, DERIVA }

	/** O que a lâmina faz no bloco: FORA (nada), CASCA (o cortar: o concreto cai, o aço fica) ou MIOLO (sai tudo, o aço também). */
	public enum Parte { FORA, CASCA, MIOLO }

	/** Um bloco tocado pela silhueta: a lâmina, o lado dela (−1 esquerda, 1 direita, 0 no meio) e a parte. */
	public record Golpe(Lamina lamina, int lado, Parte parte) {
		public static final Golpe NADA = new Golpe(null, 0, Parte.FORA);

		public boolean toca() {
			return this.parte != Parte.FORA;
		}
	}

	/**
	 * As medidas de uma família (blocos; a altura a partir do eixo da fuselagem): o raio da fuselagem, a asa alta (o turbo-hélice) ou
	 * baixa, a altura do meio da asa na raiz, o lado, a altura e o raio do meio de cada motor e o topo da deriva. Onde cada lâmina fica atrás
	 * do nariz é da VARIANTE (o avião é rígido ao longo da linha, e a asa chega num lugar depois do nariz).
	 */
	public record Medidas(String porte, double raio, boolean asaAlta, double raizDaAsa, double motorLado, double motorAltura, double motorRaio,
			double topoDaDeriva) {
		/** Onde a asa começa, de lado (a raiz, encostada na fuselagem). */
		public double inicioDaAsa() {
			return this.raio * 0.9;
		}
	}

	/**
	 * Uma VARIANTE da família (o que o mod Carros monta, pelos tonéis): o comprimento (m, o de tudo no desenho: da ponta do nariz à ponta da
	 * cauda ou da deriva, a que for mais atrás), a meia envergadura inteira (com a ponta curva, se tem), a altura do meio da asa na ponta (o
	 * diedro), se tem a ponta curva (a aleta) e ONDE CADA LÂMINA FICA ATRÁS DA PONTA DO NARIZ (m, ao longo do avião, no desenho): a ASA (o
	 * meio dela, da frente da raiz ao fim da ponta), o MOTOR (o meio da nacele), a DERIVA (o meio dela) e o TONEL DA ASA (o meio da seção
	 * TONEL_ASA: o centro do fogo, o tanque); e O GRUPO DA CAUDA (a cauda, a deriva e os profundores: o comprimento e a meia largura, o
	 * leito da cauda presa). ⛑ 10/10/2026, a integração do M4A2h: eram frações do comprimento iguais em toda família (a asa a
	 * 0,45, o motor a 0,40, a deriva a 0,88); nas variantes compridas o tonel a mais fica na frente da asa, e a asa e o motor do jato largo de
	 * 4 e 5 tonéis ficavam até ~9 blocos na frente dos do desenho.
	 */
	public record Variante(int toneis, double comprimento, double meiaEnvergadura, double pontaDaAsa, boolean ponta, double asa, double motor,
			double deriva, double tonel, double comprimentoDaCauda, double meiaDaCauda) {
	}

	/** O estado da silhueta num ponto da linha: a meia envergadura de cada lado (o raio da fuselagem: a asa toda caiu) e os motores presos. */
	public record Estado(double meiaEsquerda, double meiaDireita, boolean motorEsquerdo, boolean motorDireito) {
		public double meia(int lado) {
			return lado < 0 ? this.meiaEsquerda : this.meiaDireita;
		}

		public boolean motor(int lado) {
			return lado < 0 ? this.motorEsquerdo : this.motorDireito;
		}

		/** O mesmo estado com a meia envergadura de um lado. */
		public Estado comMeia(int lado, double meia) {
			return lado < 0 ? new Estado(meia, this.meiaDireita, this.motorEsquerdo, this.motorDireito)
					: new Estado(this.meiaEsquerda, meia, this.motorEsquerdo, this.motorDireito);
		}

		/** O mesmo estado sem o motor de um lado. */
		public Estado semMotor(int lado) {
			return lado < 0 ? new Estado(this.meiaEsquerda, this.meiaDireita, false, this.motorDireito)
					: new Estado(this.meiaEsquerda, this.meiaDireita, this.motorEsquerdo, false);
		}
	}

	// ------------------------------------------------------------------------------------------- a tabela
	/**
	 * As famílias grandes (o turbo-hélice e os três jatos; o teco-teco e o bimotor nunca caem na cidade). Os números, dos modelos (px / 16):
	 * - turboelice_regional: o eixo a 30 px, o raio 23; a asa alta a 60 px (+1,88), a ponta a ±215,9 px (13,49); os motores a ±66 px e 44 px
	 *   (+0,88), a nacele de raio ~11 px (0,69); a altura 7,65 m (122,4 px: a deriva a +5,78);
	 * - jato_regional: o eixo a 50 px, o raio 25,5; a asa de −0,72 na raiz a −0,23 na ponta (±203,3 px, 12,71; com a ponta curva, 13,18); os
	 *   motores a ±64 px e 19 px (−1,94), a nacele de raio 12 px (0,75); a altura 9,80 m (a deriva a +6,68);
	 * - jato_medio: o eixo a 62 px, o raio 31,5; a asa de −1,18 na raiz a −0,05 na ponta (±273,0 px, 17,06; com a ponta curva, ~17,9); os
	 *   motores a ±92 px e 25 px (−2,31), a nacele de raio 17,5 px (1,09); a deriva a +7,33 (o desenho: 11,2 m de altura; ⛑ 10/10/2026, a
	 *   integração do M4A2h: era +7,93, a altura nominal da família, 11,8 m, menos o eixo, e a trava de coerência da parte d a pegou contra
	 *   o desenho);
	 * - jato_largo: o eixo a 88 px, o raio 45; a asa de −1,88 na raiz a −0,07 na ponta curta (±378,4 px, 23,65) e +0,53 na longa (±477,9
	 *   px, 29,87; com a aleta, 30,21); os motores a ±149,4 px e 35 px (−3,31), a nacele de raio 24 px (1,5); a altura 16,8 m (a deriva a
	 *   +11,3).
	 * O COMPRIMENTO e onde cada lâmina fica atrás da ponta do nariz, de cada variante, saem do avião montado pelo mod Carros (o
	 * QuedasNaMetropoleTest, a sonda da integração de 10/10/2026: os cantos desenhados das seções). ⛑ A integração do M4A2h: o comprimento
	 * do jato largo era o da fuselagem até o fim do cone (55, 61,5 e 68), e a deriva passa 3,25 dele; o da tabela é um só, o de tudo no
	 * desenho (58,3, 64,8 e 71,3; nas outras famílias, a diferença era de 0,04 a 0,23).
	 */
	public static final List<Medidas> MEDIDAS = List.of(
			new Medidas("turboelice_regional", 1.4375, true, 1.88, 4.125, 0.875, 0.69, 5.78),
			new Medidas("jato_regional", 1.59, false, -0.72, 4.0, -1.94, 0.75, 6.68),
			new Medidas("jato_medio", 1.97, false, -1.18, 5.75, -2.31, 1.09, 7.33),
			new Medidas("jato_largo", 2.81, false, -1.88, 9.34, -3.31, 1.5, 11.3));

	/**
	 * As variantes de cada família, na ordem de MEDIDAS: {os tonéis, o comprimento, a meia envergadura, o diedro da ponta, a ponta curva, a
	 * asa, o motor, a deriva, o tonel da asa (atrás da ponta do nariz), o comprimento e a meia largura do grupo da cauda}.
	 */
	public static final List<List<Variante>> VARIANTES = List.of(
			List.of(new Variante(1, 22.86, 13.49, 1.88, false, 12.83, 11.97, 20.30, 12.53, 7.80, 3.66),
					new Variante(2, 27.36, 13.49, 1.88, false, 12.83, 11.97, 24.80, 12.53, 7.80, 3.66)),
			List.of(new Variante(2, 31.73, 12.71, -0.23, false, 15.70, 12.97, 28.86, 14.47, 12.38, 5.28),
					new Variante(2, 31.73, 13.18, -0.23, true, 15.85, 12.97, 28.86, 14.47, 12.38, 5.28),
					new Variante(4, 36.23, 12.71, -0.23, false, 17.95, 15.22, 33.36, 16.72, 12.38, 5.28),
					new Variante(4, 36.23, 13.18, -0.23, true, 18.10, 15.22, 33.36, 16.72, 12.38, 5.28)),
			List.of(new Variante(1, 31.92, 17.06, -0.05, false, 17.85, 14.03, 27.95, 15.91, 13.00, 6.11),
					new Variante(1, 31.92, 17.9, -0.05, true, 18.28, 14.03, 27.95, 15.91, 13.00, 6.11),
					new Variante(2, 37.79, 17.06, -0.05, false, 17.85, 14.03, 33.82, 15.91, 13.00, 6.11),
					new Variante(2, 37.79, 17.9, -0.05, true, 18.28, 14.03, 33.82, 15.91, 13.00, 6.11),
					new Variante(3, 43.67, 17.06, -0.05, false, 23.72, 19.91, 39.70, 21.78, 13.00, 6.11),
					new Variante(3, 43.67, 17.9, -0.05, true, 24.15, 19.91, 39.70, 21.78, 13.00, 6.11)),
			List.of(new Variante(3, 58.30, 23.65, -0.07, false, 32.26, 28.59, 52.85, 29.53, 16.75, 9.50),
					new Variante(4, 64.80, 30.21, 0.53, true, 40.99, 35.09, 59.35, 36.03, 16.75, 9.50),
					new Variante(5, 71.30, 30.21, 0.53, true, 40.99, 35.09, 65.85, 36.03, 16.75, 9.50)));

	/** A espessura da fenda da asa: 3 na raiz e 1 na ponta (D 3.2). */
	static final double ASA_NA_RAIZ = 3;
	static final double ASA_NA_PONTA = 1;
	/** A deriva tem 1 bloco de cada lado do eixo (D 3.2). */
	static final double MEIA_DERIVA = 1;

	private FaixaDoAviao() {
	}

	/** O índice da família pelo porte (o id do mod Carros), ou −1. */
	public static int indice(String porte) {
		for (int i = 0; i < MEDIDAS.size(); i++) {
			if (MEDIDAS.get(i).porte().equals(porte)) {
				return i;
			}
		}
		return -1;
	}

	public static Medidas medidas(String porte) {
		return MEDIDAS.get(indice(porte));
	}

	public static List<Variante> variantes(String porte) {
		return VARIANTES.get(indice(porte));
	}

	/** O estado da silhueta inteira: as duas asas e os dois motores. */
	public static Estado inteiro(Variante v) {
		return new Estado(v.meiaEnvergadura(), v.meiaEnvergadura(), true, true);
	}

	// ----------------------------------------------------------------------------------------- a silhueta
	/** A altura do meio da asa no lado a (≥ 0), pelo diedro: da raiz até a ponta da asa inteira, em linha reta. */
	public static double meioDaAsa(Medidas m, Variante v, double a) {
		double a0 = m.inicioDaAsa();
		double t = Math.max(0, Math.min(1, (a - a0) / Math.max(1e-9, v.meiaEnvergadura() - a0)));
		return m.raizDaAsa() + (v.pontaDaAsa() - m.raizDaAsa()) * t;
	}

	/** A meia espessura da fenda da asa no lado a: 1,5 na raiz e 0,5 na ponta da asa inteira. */
	public static double meiaEspessura(Medidas m, Variante v, double a) {
		double a0 = m.inicioDaAsa();
		double t = Math.max(0, Math.min(1, (a - a0) / Math.max(1e-9, v.meiaEnvergadura() - a0)));
		return (ASA_NA_RAIZ + (ASA_NA_PONTA - ASA_NA_RAIZ) * t) / 2;
	}

	/**
	 * O golpe da silhueta no ponto (l, h) do plano de través (já desfeita a rolagem), com o estado dado. Quando duas lâminas pegam o mesmo
	 * ponto, vale a de dentro: o miolo da fuselagem, o miolo do motor, a casca da fuselagem, a casca do motor, a asa, a deriva.
	 */
	public static Golpe em(Medidas m, Variante v, Estado e, double l, double h) {
		double rf = Math.sqrt(l * l + h * h);
		if (rf <= m.raio()) {
			return new Golpe(Lamina.FUSELAGEM, 0, Parte.MIOLO);
		}
		for (int lado = -1; lado <= 1; lado += 2) {
			if (e.motor(lado)) {
				double dl = l - lado * m.motorLado();
				double dh = h - m.motorAltura();
				if (Math.sqrt(dl * dl + dh * dh) <= m.motorRaio()) {
					return new Golpe(Lamina.MOTOR, lado, Parte.MIOLO);
				}
			}
		}
		if (rf <= m.raio() + 1) {
			return new Golpe(Lamina.FUSELAGEM, 0, Parte.CASCA);
		}
		for (int lado = -1; lado <= 1; lado += 2) {
			if (e.motor(lado)) {
				double dl = l - lado * m.motorLado();
				double dh = h - m.motorAltura();
				if (Math.sqrt(dl * dl + dh * dh) <= m.motorRaio() + 1) {
					return new Golpe(Lamina.MOTOR, lado, Parte.CASCA);
				}
			}
		}
		int lado = l < 0 ? -1 : 1;
		double a = Math.abs(l);
		if (a <= e.meia(lado) && a >= m.inicioDaAsa() && Math.abs(h - meioDaAsa(m, v, a)) <= meiaEspessura(m, v, a)) {
			return new Golpe(Lamina.ASA, lado, Parte.CASCA);
		}
		if (a <= MEIA_DERIVA && h >= m.raio() && h <= m.topoDaDeriva()) {
			return new Golpe(Lamina.DERIVA, 0, Parte.CASCA);
		}
		return Golpe.NADA;
	}

	/**
	 * O FUNDO DA SILHUETA no lado l (a altura do ponto mais baixo dela ali, a partir do eixo; NaN se nenhuma lâmina passa por l): o que o
	 * alto cortado (a classe B) tira fica acima disto. Conta o miolo e a casca da fuselagem, os motores presos e a asa até a meia
	 * envergadura do estado.
	 */
	public static double fundoEm(Medidas m, Variante v, Estado e, double l) {
		double a = Math.abs(l);
		double fundo = Double.NaN;
		double rc = m.raio() + 1;
		if (a <= rc) {
			fundo = -Math.sqrt(rc * rc - a * a);
		}
		for (int lado = -1; lado <= 1; lado += 2) {
			double dl = Math.abs(l - lado * m.motorLado());
			double rm = m.motorRaio() + 1;
			if (e.motor(lado) && dl <= rm) {
				double f = m.motorAltura() - Math.sqrt(rm * rm - dl * dl);
				fundo = Double.isNaN(fundo) ? f : Math.min(fundo, f);
			}
		}
		int lado = l < 0 ? -1 : 1;
		if (a <= e.meia(lado) && a >= m.inicioDaAsa()) {
			double f = meioDaAsa(m, v, a) - meiaEspessura(m, v, a);
			fundo = Double.isNaN(fundo) ? f : Math.min(fundo, f);
		}
		return fundo;
	}

	/** O ponto mais baixo da silhueta inteira de pé (sem rolagem), a partir do eixo: a nacele dos jatos ou a barriga (negativo). */
	public static double fundo(Medidas m, Variante v, Estado e) {
		double f = -m.raio();
		for (int lado = -1; lado <= 1; lado += 2) {
			if (e.motor(lado)) {
				f = Math.min(f, m.motorAltura() - m.motorRaio());
			}
		}
		if (!m.asaAlta()) {
			f = Math.min(f, m.raizDaAsa() - ASA_NA_RAIZ / 2);
		}
		return f;
	}

	/** O ponto mais alto da silhueta (o topo da deriva), a partir do eixo. */
	public static double topo(Medidas m) {
		return m.topoDaDeriva();
	}

	/**
	 * O ponto mais baixo da silhueta GIRADA pela rolagem (rad; positiva: a asa direita para baixo), a partir do eixo, contando as pontas das
	 * asas e as naceles (a crítica, 3: a folga sobre a praça se mede aqui, não na linha).
	 */
	public static double fundoGirado(Medidas m, Variante v, Estado e, double rolagem) {
		double c = StrictMath.cos(rolagem);
		double s = StrictMath.sin(rolagem);
		double fundo = Math.min(-m.raio(), fundo(m, v, e) * c);
		for (int lado = -1; lado <= 1; lado += 2) {
			// a ponta da asa e a raiz, pelo lado e a altura no plano do avião (h' = −l·sen + h·cos)
			double meia = e.meia(lado);
			if (meia > m.inicioDaAsa()) {
				double l = lado * meia;
				double h = meioDaAsa(m, v, meia) - meiaEspessura(m, v, meia);
				fundo = Math.min(fundo, -l * s + h * c);
			}
			if (e.motor(lado)) {
				double l = lado * m.motorLado();
				fundo = Math.min(fundo, -l * s + m.motorAltura() * c - m.motorRaio());
			}
		}
		return fundo;
	}
}
