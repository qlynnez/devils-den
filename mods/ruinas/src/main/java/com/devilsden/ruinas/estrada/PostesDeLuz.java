package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * OS POSTES DE LUZ das rodovias, das ruas e das avenidas, pela conta: a regra que era da Estrada.postes (e a cópia
 * dela na Sinalizacao), agora num lugar só, sem nada do Minecraft (07/10/2026, o pedido do dono "veículos batidos nos
 * postes": o mod dos carros precisa saber onde fica cada poste e como ele está).
 * - ESTAÇÃO: um poste a cada 36 blocos na rodovia, 20 na rua e 24 na avenida (as constantes da Estrada), no meio de
 *   cada espaço; nunca a menos de 6 blocos das pontas da rua (na rodovia, de 80: perto dos povoados) nem no trecho
 *   destruído;
 * - LADO: alternando (o k par do lado +1 da normal, o ímpar do -1);
 * - COLUNA: na beira de fora do acostamento (ou da calçada), a borda - 0,5 do meio da via;
 * - ESTADO (o dado 31 do trecho): 35% inteiro (com braço e luminária), 25% toco (de 1 a 3), 20% caído ao longo da
 *   estrada, 20% sumido. Do inteiro sai o BATIDO (3,5% de todos; ~1 por km de rodovia, proposta do agente): um carro
 *   bateu nele, e sobrou o toco de 1 ou 2 com o poste dobrado para fora da pista (o PosteTorto, meia ou forte: os
 *   dados 32 e 33), sem a luminária. O carro dele é do mod dos carros (NoPoste).
 * O que depende do mundo (a coluna é do próprio chunk e do próprio trecho, o chão é firme e está na altura da pista)
 * fica na Estrada. A conta igual dá o mesmo poste nos dois chunks e nos dois mods.
 */
public final class PostesDeLuz {
	/** Como ficou o poste (o dado 31; o BATIDO sai do começo do INTEIRO). */
	public enum Estado { INTEIRO, BATIDO, TOCO, CAIDO, SUMIDO }

	/** A parte dos postes que um carro derrubou (tirada dos inteiros). ⚑ Proposta do agente: ~1 por km de rodovia. */
	public static final double CHANCE_BATIDO = 0.035;
	/** O comprimento do poste caído ao longo da estrada, depois do toco (Estrada.poste): o mobiliário e as motos desviam dele. */
	public static final int CAIDO = 4;

	/**
	 * Um poste: a estação k, a estação (do meio dele, ao longo do trecho), o lado (+1 ou -1, o da normal), a coluna
	 * (x, z), a direção da estrada ali (dirX, dirZ), o estado, a altura do que fica em pé (o inteiro, 6; o toco e o
	 * batido, a altura do toco; o caído, 1; o sumido, 0) e, no batido, se o poste dobrou forte (45 graus) ou meio (22,5).
	 */
	public record Poste(long k, double estacao, int lado, int x, int z, double dirX, double dirZ, Estado estado, int toco, boolean forte) {
		/** Para fora da pista, do lado do poste (a normal com o sinal do lado): x. */
		public double foraX() {
			return -this.dirZ * this.lado;
		}

		/** Para fora da pista, do lado do poste: z. */
		public double foraZ() {
			return this.dirX * this.lado;
		}
	}

	private PostesDeLuz() {
	}

	/** O espaço entre os postes do trecho: 24 na avenida, 20 na rua, 36 na rodovia. */
	public static double espaco(Trecho t) {
		return t.via() == Via.AVENIDA ? Estrada.ESPACO_POSTE_AVENIDA : t.rua() ? Estrada.ESPACO_POSTE_RUA : Estrada.ESPACO_POSTE;
	}

	/** Até esta distância das pontas do trecho não há poste: 6 na rua; na rodovia, a dos povoados (80). */
	public static double pontas(Trecho t) {
		return t.rua() ? 6 : Desgaste.INTEIRA_PERTO_DO_POVOADO;
	}

	/** A estação do poste k (no meio do espaço dele). */
	private static double estacao(Trecho t, long k) {
		double espaco = espaco(t);
		return k * espaco + espaco / 2;
	}

	/** O poste k existe na conta? (fora das pontas e do trecho destruído) */
	private static boolean existe(Trecho t, Desgaste d, long k) {
		double s = estacao(t, k);
		double pontas = pontas(t);
		return s >= pontas && s <= t.comprimento() - pontas && !d.destruido(t, s);
	}

	/** O estado pelo dado 31 do poste (sorte de 0 a 1). */
	public static Estado estado(double sorte) {
		if (sorte < CHANCE_BATIDO) {
			return Estado.BATIDO;
		}
		if (sorte < 0.35) {
			return Estado.INTEIRO;
		}
		if (sorte < 0.6) {
			return Estado.TOCO;
		}
		return sorte < 0.8 ? Estado.CAIDO : Estado.SUMIDO;
	}

	/** O poste da estação k do trecho, ou null se ali não há poste (nas pontas, no trecho destruído). */
	public static Poste daEstacao(Trecho t, Desgaste d, long k) {
		if (!existe(t, d, k)) {
			return null;
		}
		double s = estacao(t, k);
		int lado = (k & 1) == 0 ? 1 : -1;
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		double nx = -dir[1];
		double nz = dir[0];
		// na beira de fora do acostamento (ou da calçada)
		int bx = (int) Math.floor(p[0] + nx * lado * (t.via().borda - 0.5));
		int bz = (int) Math.floor(p[1] + nz * lado * (t.via().borda - 0.5));
		double sorte = d.dado(t.semente(), k, 31);
		Estado estado = estado(sorte);
		int toco = switch (estado) {
			case INTEIRO -> Estrada.ALTURA_POSTE;
			case BATIDO -> d.dado(t.semente(), k, 32) < 0.5 ? 1 : 2;
			case TOCO -> 1 + (int) ((sorte - 0.35) / 0.25 * 3);
			case CAIDO -> 1;
			case SUMIDO -> 0;
		};
		boolean forte = estado == Estado.BATIDO && d.dado(t.semente(), k, 33) < 0.5;
		return new Poste(k, s, lado, bx, bz, dir[0], dir[1], estado, toco, forte);
	}

	/**
	 * Os postes do trecho cujas estações cobrem [s0, s1], com um espaço a mais de cada lado (a mesma volta da
	 * Estrada.postes: o braço e o poste caído passam para o chunk vizinho).
	 */
	public static List<Poste> entre(Trecho t, Desgaste d, double s0, double s1) {
		double espaco = espaco(t);
		List<Poste> postes = new ArrayList<>();
		for (long k = (long) Math.floor(s0 / espaco) - 1; k <= (long) Math.ceil(s1 / espaco); k++) {
			Poste p = daEstacao(t, d, k);
			if (p != null) {
				postes.add(p);
			}
		}
		return postes;
	}

	/** Todos os postes do trecho, na ordem das estações. */
	public static List<Poste> doTrecho(Trecho t, Desgaste d) {
		return entre(t, d, 0, t.comprimento());
	}

	/**
	 * Há um poste (em qualquer estado, até o sumido: o toco ou o buraco dele) no lado 'lado' do trecho a menos de
	 * 'folga' da estação 's'? O mobiliário das ruas desvia dele (a mesma conta que a Sinalizacao tinha).
	 */
	public static boolean perto(Trecho t, Desgaste d, double s, int lado, double folga) {
		double espaco = espaco(t);
		for (long k = (long) Math.floor((s - folga) / espaco) - 1; k <= (long) Math.ceil((s + folga) / espaco); k++) {
			int ladoK = (k & 1) == 0 ? 1 : -1;
			if (ladoK == lado && Math.abs(estacao(t, k) - s) < folga && existe(t, d, k)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A coluna do poste da rua (ou da avenida) é firme por cima, sem mexer nela? A mesma conta da Estrada.calcada: a
	 * calçada com a laje (a placa de cima) só é firme no meio bloco, quando ela é a calçada inteira; sem a laje (o ruído
	 * 14 abaixo de Leito.SEM_LAJE), o bloco de baixo ou o chão são firmes. A laje de baixo nunca é firme por cima (o
	 * SupportType.FULL do 1.20.1), e a Estrada só põe o poste em chão firme: onde a coluna não é firme, o poste não
	 * nasceria (⛑ 07/10/2026: ~40% dos postes das ruas e das avenidas não nasciam; o dono mandou consertar, e a Estrada
	 * troca a laje pela sapata de concreto em todo poste que não sumiu). Na rodovia (o acostamento), sempre firme.
	 */
	public static boolean firme(Poste p, Trecho t, Desgaste d, Greide g) {
		if (!t.rua()) {
			return true;
		}
		Posicao pos = Povoados.posicao(t, p.x() + 0.5, p.z() + 0.5);
		double h = g.altura(t, Math.max(0, Math.min(t.comprimento(), pos.estacao())));
		boolean meio = h - Math.floor(h) >= 0.5;
		return meio || d.ruido(p.x(), p.z(), 2.0, 14) < Leito.SEM_LAJE;
	}
}
