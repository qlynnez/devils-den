package com.devilsden.ruinas.estatuas;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * ONDE FICAM OS ANJOS ADORMECIDOS (as criaturas novas, 04/12/2026; a especificação 08, seção 7.2, com a correção B3 da crítica; a frente
 * {@code novo-anjo}). A conta pura, testada sem o jogo: a igreja, a praça da vila e o parque da metrópole, sorteados pela {@code semente} do
 * prédio com o sal {@code "estatua/anjo"}, sem tocar no sorteio da planta. Os cemitérios ainda não existem no gerador: quando vierem,
 * chamam o {@link EstatuasNoChunk#anjoEm}.
 * <ul>
 * <li>a IGREJA, 75%: 1 (60%) ou 2 (40%) anjos; cada um diante da fachada (40%: a 2 blocos dela, de costas para a igreja), num dos lados
 * (35%: a 2 blocos da parede, no meio da profundidade) ou nos fundos (25%: a 2 blocos da parede de trás); sem lugar a 2, a 1; sempre a 2 ou 3 blocos do eixo
 * da porta (a correção B3: a 1,5 ou mais; a porta fica livre); o giro dos lados e dos fundos é livre;</li>
 * <li>a PRACA da vila, 50%: 1 ou 2 num ponto sorteado da calçada (a {@link Peca#CALCADA} do piso com 3 de ar em cima);</li>
 * <li>o PARQUE da metrópole, 60%: 1 a 3 nos caminhos (a calçada do piso), fora do chafariz (a 4,5 ou mais do centro);</li>
 * <li>na praça e no parque, metade virada para o centro, metade com o giro livre; 2 anjos do mesmo lote a 3 ou mais um do outro.</li>
 * </ul>
 * O volume é o do lote já girado pela {@code frente} (a coluna {@code (lx, lz)} é o bloco {@code (x0 + lx, z0 + lz)}, o y {@code ly} é o
 * {@code piso + ly}); a fachada desenhada (o z 0 da planta) fica do lado da {@code frente}. O {@link EstatuasNoChunk} confere cada ponto no
 * chunk (o chão firme e o ar de 3 blocos): o ponto que não cabe é largado.
 */
public final class LugaresDosAnjos {
	/** O sal do sorteio dos anjos (o {@code SaisDasNovasTest} confere que nenhum sal repete). */
	public static final String SAL = "estatua/anjo";
	public static final double CHANCE_IGREJA = 0.75;
	public static final double CHANCE_PRACA = 0.50;
	public static final double CHANCE_PARQUE = 0.60;
	/** A distância do anjo à parede da igreja (a especificação: "a 2 blocos dela"). */
	static final int DA_PAREDE = 2;
	/** O raio do chafariz do parque (o 3,3 do desenho, com folga). */
	static final double CHAFARIZ = 4.5;
	/** A distância mínima entre 2 anjos do mesmo lote. */
	static final int ENTRE_ANJOS = 3;

	private LugaresDosAnjos() {
	}

	/** O prédio pode ter estátua (o passo só lê o volume deste)? A igreja, a praça e o parque. */
	public static boolean podeTer(Predio predio) {
		return switch (predio.tipo()) {
			case IGREJA, PRACA, PARQUE -> true;
			default -> false;
		};
	}

	/** Os pontos dos anjos deste prédio (vazio se o sorteio disser que não tem). */
	public static List<PontoDeEstatua> pontos(Predio predio, Volume volume) {
		SplittableRandom r = new SplittableRandom(predio.semente() ^ (long) SAL.hashCode() * 0x9E3779B97F4A7C15L);
		return switch (predio.tipo()) {
			case IGREJA -> r.nextDouble() < CHANCE_IGREJA ? igreja(predio, volume, r) : List.of();
			case PRACA -> r.nextDouble() < CHANCE_PRACA ? livres(predio, volume, r, 1 + r.nextInt(2), 0.0) : List.of();
			case PARQUE -> r.nextDouble() < CHANCE_PARQUE ? livres(predio, volume, r, 1 + r.nextInt(3), CHAFARIZ) : List.of();
			default -> List.of();
		};
	}

	// ---------------------------------------------------------------------------------------------------------------- a igreja

	/** O quadro desenhado: {@code a} ao longo da fachada (0 a W − 1), {@code b} a profundidade a partir da frente (0 a D − 1). */
	private record Quadro(Predio.Frente frente, int largura, int profundidade, int w, int d) {
		static Quadro de(Predio p, Volume v) {
			boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
			int w = v.largura;
			int d = v.profundidade;
			return new Quadro(p.frente(), troca ? d : w, troca ? w : d, w, d);
		}

		int lx(int a, int b) {
			return switch (this.frente) {
				case NORTE -> a;
				case SUL -> this.w - 1 - a;
				case LESTE -> this.w - 1 - b;
				case OESTE -> b;
			};
		}

		int lz(int a, int b) {
			return switch (this.frente) {
				case NORTE -> b;
				case SUL -> this.d - 1 - b;
				case LESTE -> a;
				case OESTE -> this.d - 1 - a;
			};
		}

		/** O giro (o yRot do jogo: 0 olha o +z) de quem olha para FORA da fachada. */
		float paraFora() {
			return switch (this.frente) {
				case NORTE -> 180.0F;
				case SUL -> 0.0F;
				case LESTE -> -90.0F;
				case OESTE -> 90.0F;
			};
		}
	}

	private static boolean construido(Volume v, Quadro q, int a, int b) {
		if (a < 0 || b < 0 || a >= q.largura || b >= q.profundidade) {
			return false;
		}
		int lx = q.lx(a, b);
		int lz = q.lz(a, b);
		for (int y = 1; y <= 3 && y < v.altura; y++) {
			if (v.em(lx, y, lz).solida()) {
				return true;
			}
		}
		return false;
	}

	/** O chão livre: dentro do lote e com 3 de ar (nada de prédio, banco ou árvore) em cima do piso. */
	private static boolean livre(Volume v, Quadro q, int a, int b) {
		return a >= 0 && b >= 0 && a < q.largura && b < q.profundidade && !construido(v, q, a, b);
	}

	/**
	 * O chão (a, b) tem construção dos 2 lados ao longo da fachada E dos 2 lados na profundidade (está dentro do prédio)? O muro do lote (a
	 * 1ª e a última linha e coluna) não conta: ele cerca o pátio inteiro.
	 */
	static boolean cercado(Volume v, Quadro q, int a, int b) {
		boolean menosA = false;
		boolean maisA = false;
		boolean menosB = false;
		boolean maisB = false;
		for (int k = 1; k < q.largura - 1; k++) {
			if (k != a && construido(v, q, k, b)) {
				menosA |= k < a;
				maisA |= k > a;
			}
		}
		for (int k = 1; k < q.profundidade - 1; k++) {
			if (k != b && construido(v, q, a, k)) {
				menosB |= k < b;
				maisB |= k > b;
			}
		}
		return menosA && maisA && menosB && maisB;
	}

	private static List<PontoDeEstatua> igreja(Predio p, Volume v, SplittableRandom r) {
		Quadro q = Quadro.de(p, v);
		int eixo = q.largura / 2;
		// a fachada e os fundos: a 1ª e a última linha com 3 ou mais construídos na FAIXA do eixo (eixo − 3 a eixo + 3, onde ficam os anjos
		// da frente e de trás), fora do muro do lote (a 1ª e a última linha); os lados: o 1º e o último construído nas 3 linhas do meio, fora
		// do muro. Antes (04/12/2026), só a coluna do eixo: a porta da igreja deixa o eixo vazio na fachada, a 1ª coisa achada era o pilar do
		// portão ou a parede do altar, e o anjo "diante da fachada" podia cair DENTRO da nave, entre os bancos (a prova no mundo novo,
		// 05/12/2026: o ponto (2554, 769) da semente 20261204, sem anjo, porque o banco de igreja ocupava a coluna)
		int frente = -1;
		int fundos = -1;
		for (int b = 1; b < q.profundidade - 1; b++) {
			int n = 0;
			for (int a = eixo - 3; a <= eixo + 3; a++) {
				if (a > 0 && a < q.largura - 1 && construido(v, q, a, b)) {
					n++;
				}
			}
			if (n >= 3) {
				if (frente < 0) {
					frente = b;
				}
				fundos = b;
			}
		}
		if (frente < 0) {
			return List.of();
		}
		int meio = (frente + fundos) / 2;
		int esquerda = -1;
		int direita = -1;
		for (int a = 1; a < q.largura - 1; a++) {
			for (int b = meio - 1; b <= meio + 1; b++) {
				if (construido(v, q, a, b)) {
					if (esquerda < 0) {
						esquerda = a;
					}
					direita = a;
					break;
				}
			}
		}
		int quantos = r.nextDouble() < 0.6 ? 1 : 2;
		List<PontoDeEstatua> pontos = new ArrayList<>();
		for (int i = 0; i < quantos * 6 && pontos.size() < quantos; i++) {
			double onde = r.nextDouble();
			int lado = r.nextBoolean() ? 1 : -1;
			int a;
			int b;
			float giro;
			if (onde < 0.40) {
				a = eixo + lado * (2 + r.nextInt(2));
				b = frente - DA_PAREDE;
				giro = q.paraFora() + (float) (r.nextDouble() * 30.0 - 15.0);
			} else if (onde < 0.75) {
				a = lado < 0 ? esquerda - DA_PAREDE : direita + DA_PAREDE;
				b = meio;
				giro = (float) (r.nextDouble() * 360.0 - 180.0);
			} else {
				a = eixo + lado * (2 + r.nextInt(2));
				b = fundos + DA_PAREDE;
				giro = (float) (r.nextDouble() * 360.0 - 180.0);
			}
			if (Math.abs(a + 0.5 - (q.largura / 2.0)) < 1.5) {
				continue;
			}
			if (!livre(v, q, a, b)) {
				// sem os 2 blocos (o lote acaba antes, ou o canteiro ocupa), tenta colado a 1 da parede
				int pb = onde < 0.40 ? b + 1 : onde < 0.75 ? b : b - 1;
				int pa = onde >= 0.40 && onde < 0.75 ? a + (lado < 0 ? 1 : -1) : a;
				if (!livre(v, q, pa, pb)) {
					continue;
				}
				a = pa;
				b = pb;
			}
			if (cercado(v, q, a, b)) {
				// a trava: nunca dentro do prédio (parede dos 2 lados nas 2 direções)
				continue;
			}
			adicionar(pontos, p, q.lx(a, b), q.lz(a, b), giro);
		}
		return pontos;
	}

	// ---------------------------------------------------------------------------------------------------------------- a praça e o parque

	/** Os {@code quantos} pontos na calçada do piso (fora do raio {@code foraDe} do centro), metade virada para o centro. */
	private static List<PontoDeEstatua> livres(Predio p, Volume v, SplittableRandom r, int quantos, double foraDe) {
		double cx = (v.largura - 1) / 2.0;
		double cz = (v.profundidade - 1) / 2.0;
		List<int[]> calcada = new ArrayList<>();
		for (int lz = 1; lz < v.profundidade - 1; lz++) {
			for (int lx = 1; lx < v.largura - 1; lx++) {
				if (v.em(lx, 0, lz) != Peca.CALCADA || Math.hypot(lx - cx, lz - cz) < foraDe) {
					continue;
				}
				boolean ar = true;
				for (int y = 1; y <= 3 && y < v.altura; y++) {
					ar &= !v.em(lx, y, lz).solida();
				}
				if (ar) {
					calcada.add(new int[] {lx, lz});
				}
			}
		}
		List<PontoDeEstatua> pontos = new ArrayList<>();
		for (int i = 0; i < quantos * 6 && pontos.size() < quantos && !calcada.isEmpty(); i++) {
			int[] c = calcada.get(r.nextInt(calcada.size()));
			float giro;
			if (r.nextBoolean()) {
				// virado para o centro (o yRot do jogo: atan2(-dx, dz))
				giro = (float) Math.toDegrees(Math.atan2(-(cx - c[0]), cz - c[1]));
			} else {
				giro = (float) (r.nextDouble() * 360.0 - 180.0);
			}
			adicionar(pontos, p, c[0], c[1], giro);
		}
		return pontos;
	}

	private static void adicionar(List<PontoDeEstatua> pontos, Predio p, int lx, int lz, float giro) {
		int x = p.x0() + lx;
		int z = p.z0() + lz;
		for (PontoDeEstatua o : pontos) {
			if (Math.abs(o.x() - x) < ENTRE_ANJOS && Math.abs(o.z() - z) < ENTRE_ANJOS) {
				return;
			}
		}
		pontos.add(new PontoDeEstatua(x, z, p.piso() - 2, p.piso() + 3, giro));
	}
}
