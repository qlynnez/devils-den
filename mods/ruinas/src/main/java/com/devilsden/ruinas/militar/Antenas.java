package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;

/**
 * AS ANTENAS DA BASE (a decoração parte 3, a frente 2B, 30/10/2026; a ficha MI 16; tudo PROPOSTA do agente), no núcleo da base, cada uma no
 * seu lugar livre (DesenhosDaBase, no fim):
 * <ul>
 * <li>o MASTRO ESTAIADO: a coluna de treliça de 18 a 26 de alto (o MASTRO_DE_TRELICA), as varetas do dipolo no alto (o tubo deitado de 3) e
 * os 3 ESTAIS em dois níveis (a metade e o alto) até as ÂNCORAS de concreto a 8 do pé (a base 7: a âncora guarda os cabos); ao pé, a
 * CASINHA de comunicações de 8 × 6 (a SALA_DE_RADIO: a parte "sala_de_radio", mobiliada pela decoração; o mapa de operações na parede de
 * dentro; às vezes o gerador debaixo da janela). O PARTIDO: a metade de baixo de pé, a de cima deitada no chão ao lado, os estais de baixo
 * frouxos e os de cima no chão; o CAÍDO: o mastro inteiro deitado, os estais no chão;</li>
 * <li>a PARABÓLICA: o prato de chapa de 3 × 3 em degraus, inclinado, no pedestal de concreto, o braço do alimentador; a RACHADA sem um gomo
 * (o pedaço no chão);</li>
 * <li>o RADAR de vigilância: a antena de grade curva de 6 × 2 no pedestal, em cima da casinha de concreto de 4 × 4 e 2 de alto, parado; o
 * TOMBADO: a grade torta no chão ao lado.</li>
 * </ul>
 * Tudo apagado e parado (o radar não gira: as animações por último). Sem palavra, sem insígnia.
 */
public final class Antenas {
	/** O mastro em 70% das bases, a parabólica em 50% dos batalhões e das bases aéreas, o radar em 80% das bases aéreas (a ficha). */
	static final double MASTRO = 0.70;
	static final double PARABOLICA = 0.50;
	static final double RADAR = 0.80;
	/** O caído (o partido e o deitado) em 25% (mais no estado ruim); a parabólica rachada e o radar tombado na mesma conta. */
	static final double CAIDO = 0.15;
	static final double CAIDO_NO_RUIM = 0.20;
	/** A distância das âncoras ao pé do mastro. */
	static final int ANCORA = 8;
	/** O mapa de operações na parede da casinha (60% das salas de rádio, a ficha MI 14). */
	static final double MAPA_NA_SALA = 0.60;

	/** O estado do mastro. */
	public enum Estado {
		INTEIRO, PARTIDO, CAIDO
	}

	/** O mastro desenhado (para os testes e o dev): o pé, a altura, o estado, o rumo da queda e quantos estais. */
	public record Mastro(int u, int v, int altura, Estado estado, int queda, int estais) {
	}

	private Antenas() {
	}

	/** O passo (du, dv) do rumo local (0 −v, 1 +u, 2 +v, 3 −u). */
	static int[] passo(int rumo) {
		return switch (rumo & 3) {
			case 0 -> new int[] {0, -1};
			case 1 -> new int[] {1, 0};
			case 2 -> new int[] {0, 1};
			default -> new int[] {-1, 0};
		};
	}

	/** O tamanho (de cada lado do pé) que o mastro pede: as âncoras a 8; o caído, a altura para o lado da queda. */
	static int[] retangulo(int u, int v, int altura, Estado e, int queda, int raio) {
		int[] r = {u - raio - 1, v - raio - 1, u + raio + 1, v + raio + 1};
		if (e != Estado.INTEIRO) {
			int[] d = passo(queda);
			int n = e == Estado.CAIDO ? altura + 2 : altura / 2 + 3;
			r[0] = Math.min(r[0], u + d[0] * n - 1);
			r[1] = Math.min(r[1], v + d[1] * n - 1);
			r[2] = Math.max(r[2], u + d[0] * n + 1);
			r[3] = Math.max(r[3], v + d[1] * n + 1);
		}
		return r;
	}

	/** As âncoras dos 3 estais (a 120 graus, a 'raio' do pé: 8, ou 6 na base apertada; giradas pelo 'giro' de 0 a 3). */
	static int[][] ancoras(int u, int v, int giro, int raio) {
		int meio = (int) Math.round(raio * 0.5);
		int alto = (int) Math.round(raio * 0.866);
		int[][] base = {{raio, 0}, {-meio, alto}, {-meio, -alto}};
		int[][] a = new int[3][];
		for (int i = 0; i < 3; i++) {
			int du = base[i][0];
			int dv = base[i][1];
			for (int k = 0; k < giro; k++) {
				int t = du;
				du = -dv;
				dv = t;
			}
			a[i] = new int[] {u + du, v + dv};
		}
		return a;
	}

	/**
	 * O MASTRO no pé (u, v) da obra, de 'altura', no estado, caindo para o rumo 'queda' (o partido e o caído), as âncoras giradas por 'giro'.
	 * O chão debaixo é o da base (y 0); o mastro de y 1 a 'altura'.
	 */
	static Mastro mastro(Obra o, int u, int v, int altura, Estado e, int queda, int giro, int raio, SplittableRandom r) {
		int[] d = passo(queda);
		int eixoDaQueda = d[0] != 0 ? 0 : 2;
		int dePe = e == Estado.INTEIRO ? altura : e == Estado.PARTIDO ? altura / 2 : 0;
		o.por(u, 0, v, Material.CONCRETO);
		for (int y = 1; y <= dePe; y++) {
			o.por(u, y, v, Material.MASTRO, 1, 0);
		}
		int deitado = altura - dePe;
		// o pedaço deitado (o de cima do partido, ou o mastro inteiro do caído): no chão, para o lado da queda, a partir do pé (o caído) ou de
		// ao lado do toco (o partido)
		int inicio = e == Estado.CAIDO ? 1 : 2;
		for (int k = 0; k < deitado; k++) {
			o.porSeVazio(u + d[0] * (inicio + k), 1, v + d[1] * (inicio + k), Material.MASTRO, eixoDaQueda);
		}
		// as varetas do dipolo: no alto (de través) ou no chão, na ponta do deitado
		if (e == Estado.INTEIRO) {
			for (int k = -1; k <= 1; k++) {
				o.por(u + k, altura + 1, v, Material.TUBO, 0);
			}
		} else {
			int pu = u + d[0] * (inicio + deitado);
			int pv = v + d[1] * (inicio + deitado);
			for (int k = -1; k <= 1; k++) {
				o.porSeVazio(pu + (d[0] == 0 ? k : 0), 1, pv + (d[1] == 0 ? k : 0), Material.TUBO, d[0] == 0 ? 0 : 2);
			}
		}
		// as âncoras e os estais (a âncora guarda os dois cabos dela: o da metade e o do alto)
		int[][] an = ancoras(u, v, giro, raio);
		int estais = 0;
		for (int[] a : an) {
			o.por(a[0], 0, a[1], Material.CONCRETO);
			o.por(a[0], 1, a[1], Material.ANCORA_DO_ESTAI);
			double[] olhal = {a[0] + 0.5, 1.6, a[1] + 0.5};
			double hx = u + 0.5 - olhal[0];
			double hz = v + 0.5 - olhal[2];
			double hl = Math.hypot(hx, hz);
			for (int nivel : new int[] {altura / 2, altura}) {
				FichaDosFios.Fio f;
				if (nivel <= dePe) {
					// o estai preso no mastro de pé (o meio do bloco de treliça, do lado da âncora); o frouxo: o do toco do partido
					double[] m = {u + 0.5 - hx / hl * 0.26, nivel + 0.5, v + 0.5 - hz / hl * 0.26};
					boolean frouxo = e == Estado.PARTIDO && nivel == dePe;
					f = FichaDosFios.fita(olhal, m, FichaDosFios.Material.ESTAI, frouxo ? 0.12 : 0.006, false, new int[] {u, nivel, v});
				} else {
					// o estai do pedaço que caiu: deitado no chão da âncora até onde o ponto dele foi parar
					int k = nivel - dePe - 1 + inicio;
					double[] fim = {u + d[0] * k + 0.5, 1.05, v + d[1] * k + 0.5};
					double[] meio = {(olhal[0] + fim[0]) / 2 + (r.nextDouble() - 0.5), 1.04, (olhal[2] + fim[2]) / 2 + (r.nextDouble() - 0.5)};
					List<double[]> p = new ArrayList<>();
					p.add(olhal);
					p.add(new double[] {olhal[0] + hx / hl * 0.6, 1.04, olhal[2] + hz / hl * 0.6});
					p.add(meio);
					p.add(fim);
					for (FichaDosFios.Fio g : FichaDosFios.noChao(p, FichaDosFios.Material.ESTAI)) {
						o.prenderFio(a[0], 1, a[1], g);
						estais++;
					}
					continue;
				}
				o.prenderFio(a[0], 1, a[1], f);
				estais++;
			}
		}
		return new Mastro(u, v, altura, e, queda, estais);
	}

	/**
	 * A CASINHA DE COMUNICAÇÕES (a sala de rádio) de 8 × 6 e 1 andar de concreto em (u0, v0), a frente (a porta) para −v: o mapa de
	 * operações na parede do fundo por dentro (60%: a carta inteira, a de 2 ou 3 emendados, o rasgado, o arrancado) e às vezes o gerador
	 * debaixo da janela, do lado de fora. O resto de dentro é da decoração (a parte "sala_de_radio": a SALA_DE_RADIO).
	 */
	static boolean casinha(Obra o, int u0, int v0, double falta, SplittableRandom r) {
		Desenhos.predioSimples(o, u0, v0, 8, 6, 1, Material.CONCRETO, falta * 0.6, r);
		// a parede do fundo cega (sem as janelas: a parede do mapa e dos rádios)
		for (int u = u0 + 1; u <= u0 + 6; u++) {
			for (int y = 2; y <= 3; y++) {
				o.por(u, y, v0 + 5, Material.CONCRETO, 0);
			}
		}
		boolean mapa = r.nextDouble() < MAPA_NA_SALA;
		if (mapa) {
			int vv = v0 + 6 - 2;
			int jeito = Campanha.escolha(r, 45, 25, 15, 15);
			int u = u0 + 2 + r.nextInt(3);
			if (jeito == 1) {
				// a carta de 2 emendados (a ponta esquerda e a direita; o sorteio de antes fica, para a sequência não mudar: a de 3 punha no
				// meio o mapa inteiro, o da borda dos 4 lados, e a emenda aparecia). O mapa olha para -v: quem olha para ele tem o +u à
				// esquerda, então a ponta ESQUERDA (a forma 1) fica no u maior (a foto da vitrine de 30/10/2026 tinha as pontas trocadas)
				r.nextBoolean();
				int n = 2;
				for (int k = 0; k < n; k++) {
					if (!o.em(u + k, 2, vv).solido() && o.em(u + k, 2, vv + 1).solido()) {
						o.por(u + k, 2, vv, Material.MAPA, 0, k == 0 ? 2 : k == n - 1 ? 1 : 0);
					}
				}
			} else if (!o.em(u, 2, vv).solido() && o.em(u, 2, vv + 1).solido()) {
				o.por(u, 2, vv, Material.MAPA, 0, jeito == 0 ? 0 : jeito == 2 ? 3 : 4);
			}
		}
		if (r.nextDouble() < 0.3 && !o.em(u0 - 1, 1, v0 + 2).solido()) {
			o.por(u0 - 1, 1, v0 + 2, Material.GERADOR, 3, Campanha.formaDoGerador(r, r.nextDouble() < 0.3, false));
		}
		return mapa;
	}

	/**
	 * A PARABÓLICA no meio (u, v) da parte de 7 × 7 (30/10/2026, a revisão do integrador: os 3 degraus de antes liam como uma escada): o
	 * PRATO de chapa redondo de 5 × 5 sem os cantos, de UM bloco de grosso, olhando para o rumo 'olha' e deitado para trás (as duas fileiras
	 * de cima recuam um: inclinado para o céu), CÔNCAVO (o miolo de 3 × 3 um bloco atrás da borda), na coluna de concreto do pedestal (na
	 * placa de 3 × 3), e o BRAÇO do alimentador (o tubo saindo do miolo para a frente). Atrás da chapa, só os enchimentos que a prendem pela
	 * face (o suporte da obra tira o que não chega ao chão): entre a borda e o miolo e entre uma fileira e a de cima. A RACHADA sem o gomo de um
	 * canto (o pedaço no chão ao lado).
	 */
	static void parabolica(Obra o, int u, int v, int olha, boolean rachada, SplittableRandom r) {
		int[] d = passo(olha);
		int[] t = passo(olha + 1);
		// a placa e a coluna do pedestal
		for (int a = -1; a <= 1; a++) {
			for (int b = -1; b <= 1; b++) {
				o.por(u + t[0] * a + d[0] * b, 0, v + t[1] * a + d[1] * b, Material.CONCRETO);
			}
		}
		for (int y = 1; y <= 2; y++) {
			o.por(u, y, v, Material.CONCRETO);
		}
		// o gomo que falta na rachada: um canto da borda (o de cima ou o de baixo, de um lado ou do outro); o mesmo sorteio de antes
		int falta = rachada ? r.nextInt(4) : -1;
		int ladoDoGomo = falta % 2 == 0 ? -1 : 1;
		boolean gomoEmCima = falta >= 0 && falta < 2;
		// a chapa: a célula (a, b) do prato fica em f (para a frente, a partir do pedestal), y = 3 + b; Integer.MIN_VALUE = não tem
		int[][] frente = new int[5][5];
		for (int b = 0; b <= 4; b++) {
			for (int a = -2; a <= 2; a++) {
				boolean tem = !(Math.abs(a) == 2 && (b == 0 || b == 4));
				if (falta >= 0 && Integer.signum(a) == ladoDoGomo && Math.abs(a) + (gomoEmCima ? b - 2 : 2 - b) >= 3) {
					tem = false;
				}
				int tilt = b <= 2 ? 0 : -1;
				boolean miolo = Math.abs(a) <= 1 && b >= 1 && b <= 3;
				frente[a + 2][b] = tem ? tilt - (miolo ? 1 : 0) : Integer.MIN_VALUE;
			}
		}
		for (int b = 0; b <= 4; b++) {
			for (int a = -2; a <= 2; a++) {
				int f = frente[a + 2][b];
				if (f == Integer.MIN_VALUE) {
					continue;
				}
				chapa(o, u, v, d, t, a, b, f);
				// os enchimentos atrás: para a vizinha do lado (a + 1) e para a de cima (b + 1), atrás da que está mais na frente
				if (a < 2 && frente[a + 3][b] != Integer.MIN_VALUE) {
					int g = frente[a + 3][b];
					for (int k = Math.max(f, g) - 1; k >= Math.min(f, g); k--) {
						chapa(o, u, v, d, t, f > g ? a : a + 1, b, k);
					}
				}
				if (b < 4 && frente[a + 2][b + 1] != Integer.MIN_VALUE) {
					int g = frente[a + 2][b + 1];
					for (int k = Math.max(f, g) - 1; k >= Math.min(f, g); k--) {
						chapa(o, u, v, d, t, a, f > g ? b : b + 1, k);
					}
				}
			}
		}
		if (falta >= 0) {
			// o gomo que caiu, no chão ao lado do pé
			o.porSeVazio(u + t[0] * 3 * ladoDoGomo + d[0] * 2, 1, v + t[1] * 3 * ladoDoGomo + d[1] * 2, Material.CHAPA, 0);
		}
		// o braço do alimentador: do miolo para a frente, na altura do meio do prato (a chapa do miolo fica em f = -1)
		for (int f = 0; f <= 2; f++) {
			o.por(u + d[0] * f, 5, v + d[1] * f, Material.TUBO, d[0] != 0 ? 0 : 2);
		}
	}

	/** Uma célula da chapa da parabólica: a de través, b de altura (y = 3 + b), f para a frente do pedestal. */
	private static void chapa(Obra o, int u, int v, int[] d, int[] t, int a, int b, int f) {
		o.por(u + t[0] * a + d[0] * f, 3 + b, v + t[1] * a + d[1] * f, Material.CHAPA);
	}

	/**
	 * O RADAR em cima da casinha de concreto de 4 × 4 e 2 de alto em (u0, v0): o pedestal de tubo e a antena de grade curva de 6 × 2 (as
	 * pontas recuadas 1); o TOMBADO: a grade torta deitada no chão ao lado da casinha.
	 */
	static void radar(Obra o, int u0, int v0, boolean tombado, SplittableRandom r) {
		for (int a = 0; a < 4; a++) {
			for (int b = 0; b < 4; b++) {
				o.por(u0 + a, 0, v0 + b, Material.CONCRETO);
				for (int y = 1; y <= 2; y++) {
					o.por(u0 + a, y, v0 + b, Material.CONCRETO);
				}
			}
		}
		int cu = u0 + 1;
		int cv = v0 + 1;
		if (!tombado) {
			o.por(cu, 3, cv, Material.TUBO, 1);
			o.por(cu, 4, cv, Material.TUBO, 1);
			for (int k = -2; k <= 3; k++) {
				int recuo = k == -2 || k == 3 ? 1 : 0;
				for (int y = 5; y <= 6; y++) {
					o.por(cu + k, y, cv + recuo, Material.GRADE, 0);
				}
			}
			return;
		}
		o.por(cu, 3, cv, Material.TUBO, 1);
		// a grade deitada no chão, torta (um pedaço desencontrado)
		int gv = v0 + 5;
		for (int k = -1; k <= 4; k++) {
			o.porSeVazio(u0 + k, 1, gv + (k == 2 ? 1 : 0), Material.GRADE_DE_PISO, 0);
		}
		o.porSeVazio(u0 + 4, 1, v0 + 4, Material.TUBO, 0);
	}
}
