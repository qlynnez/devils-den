package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
 *
 * AS PEÇAS (pecas, desde 07/10/2026, o pedido do dono "O bloco de poste horizontal não se liga ao vertical"): o que vai em
 * cada bloco, a partir do pé, com as juntas da regra única (JuntasDoPoste): o alto do poste inteiro dobra no COTOVELO
 * para o braço, a ponta do braço leva a abraçadeira onde a luminária pende (pelo pescoço, presa no braço), o toco tem as
 * lascas, e o caído fica no chão (antes, o POSTE deitado ficava na meia altura, 6 px no ar), com o pé encostado no toco.
 * Desde as juntas em toda parte (07/10/2026), a mesma conta serve a quem não é da estrada: os postes da rotatória do centro
 * da metrópole (Rotatoria.poste, pelo pecas(Estado, ...)) e as peças dos mastros do aeroporto (PlantaDoAeroporto.pecas, que
 * usa a Peca e a regra das juntas; a LUMINARIA_CAIDA é a da ponta do mastro caído).
 */
public final class PostesDeLuz {
	/** Como ficou o poste (o dado 31; o BATIDO sai do começo do INTEIRO). */
	public enum Estado { INTEIRO, BATIDO, TOCO, CAIDO, SUMIDO }

	/** A parte dos postes que um carro derrubou (tirada dos inteiros). ⚑ Proposta do agente: ~1 por km de rodovia. */
	public static final double CHANCE_BATIDO = 0.035;
	/** O comprimento do poste caído ao longo da estrada, depois do toco (Estrada.poste): o mobiliário e as motos desviam dele. */
	public static final int CAIDO = 4;
	/** O comprimento do braço do poste inteiro (a luminária pende da ponta). */
	public static final int BRACO = 2;
	/** A altura do poste inteiro, em blocos (a da Estrada; a rotatória usa a mesma). */
	public static final int ALTURA = Estrada.ALTURA_POSTE;

	/** O que é uma peça do poste de luz. */
	public enum Parte {
		/** o cano em pé (com a forma: reto, cotovelo, toco) */
		POSTE,
		/** o braço deitado na meia altura (reto ou a ponta) */
		BRACO,
		/** a luminária apagada (presa: no braço) */
		LUMINARIA,
		/** o poste dobrado pelo carro que bateu (PosteTorto; o rumo é para fora da pista) */
		TORTO,
		/** o poste caído no chão (o pé dele, encostado no toco, e o resto) */
		DEITADO,
		/**
		 * a luminária caída no chão (Luminaria presa no chão), na ponta do mastro caído do aeroporto (PlantaDoAeroporto.pecas;
		 * os postes da estrada não a usam)
		 */
		LUMINARIA_CAIDA
	}

	/**
	 * Uma peça do poste, a partir do pé (dx, dy, dz): o que é, a forma (JuntasDoPoste; a RETO é o bloco simples) e o rumo
	 * (0 norte, 1 leste, 2 sul, 3 oeste: o da forma; no braço reto e no deitado, o eixo). Na luminária, 'presaNoBraco'
	 * diz que ela pende de um braço.
	 */
	public record Peca(int dx, int dy, int dz, Parte parte, JuntasDoPoste.Forma forma, int rumo, boolean presaNoBraco) {
	}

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

	/**
	 * As peças do poste, de baixo para cima e do pé para a ponta (a ordem em que a Estrada escreve: ela para no primeiro
	 * bloco do poste em pé que não cabe, e o braço e o caído vão até onde couberem):
	 * - INTEIRO: 6 de POSTE, o alto no COTOVELO para a pista, o braço de 2 (a ponta com a abraçadeira) e a luminária
	 *   pendurada debaixo da ponta;
	 * - BATIDO: o toco e o PosteTorto em cima dele, dobrado para fora da pista;
	 * - TOCO: de 1 a 3 de POSTE, o de cima com as lascas (o TOCO);
	 * - CAIDO: o TOCO no pé e 4 deitados no chão ao longo da estrada, o primeiro encostado no toco (CAIDO_PARTIDO);
	 * - SUMIDO: nada.
	 */
	public static List<Peca> pecas(Poste p) {
		return pecas(p.estado(), p.toco(), Sinalizacao.rumo(p.foraX(), p.foraZ()), Sinalizacao.rumo(p.dirX(), p.dirZ()));
	}

	/**
	 * As peças de um poste de luz pela conta de quem o planejou (as juntas em toda parte, 07/10/2026: a rotatória do centro da
	 * metrópole usa esta, com os estados dela): o estado; a altura (o inteiro, ALTURA; o toco e o batido, a do toco; o caído e o
	 * sumido não a leem); o rumo de 'fora' (0 norte, 1 leste, 2 sul, 3 oeste: o braço sai para o lado contrário, o batido
	 * dobra para ele e as lascas do toco olham para ele); e o rumo 'ao' em que o caído deita (as lascas do toco dele olham
	 * para o mesmo lado).
	 */
	public static List<Peca> pecas(Estado estado, int altura, int fora, int ao) {
		List<Peca> pecas = new ArrayList<>();
		switch (estado) {
			case INTEIRO -> {
				int braco = (fora + 2) & 3;
				int[] d = JuntasDoPoste.passo(braco);
				int alto = altura - 1;
				Map<Long, JuntasDoPoste.Tipo> tipos = new HashMap<>();
				for (int y = 0; y <= alto; y++) {
					tipos.put(chave(0, y, 0), JuntasDoPoste.Tipo.POSTE);
				}
				for (int i = 1; i <= BRACO; i++) {
					tipos.put(chave(d[0] * i, alto, d[1] * i), d[0] != 0 ? JuntasDoPoste.Tipo.BRACO_X : JuntasDoPoste.Tipo.BRACO_Z);
				}
				tipos.put(chave(d[0] * BRACO, alto - 1, d[1] * BRACO), JuntasDoPoste.Tipo.PENDURADO);
				JuntasDoPoste.Grade g = (x, y, z) -> tipos.getOrDefault(chave(x, y, z), JuntasDoPoste.Tipo.NADA);
				for (int y = 0; y <= alto; y++) {
					JuntasDoPoste.Junta j = JuntasDoPoste.junta(g, 0, y, 0);
					pecas.add(new Peca(0, y, 0, Parte.POSTE, j.forma(), j.rumo(), false));
				}
				for (int i = 1; i <= BRACO; i++) {
					JuntasDoPoste.Junta j = JuntasDoPoste.junta(g, d[0] * i, alto, d[1] * i);
					pecas.add(new Peca(d[0] * i, alto, d[1] * i, Parte.BRACO, j.forma(), j.forma() == JuntasDoPoste.Forma.RETO ? braco : j.rumo(), false));
				}
				pecas.add(new Peca(d[0] * BRACO, alto - 1, d[1] * BRACO, Parte.LUMINARIA, JuntasDoPoste.Forma.RETO, braco,
						JuntasDoPoste.debaixoDoBraco(g, d[0] * BRACO, alto - 1, d[1] * BRACO)));
			}
			case BATIDO -> {
				for (int y = 0; y < altura; y++) {
					pecas.add(new Peca(0, y, 0, Parte.POSTE, JuntasDoPoste.Forma.RETO, 0, false));
				}
				pecas.add(new Peca(0, altura, 0, Parte.TORTO, JuntasDoPoste.Forma.RETO, fora, false));
			}
			case TOCO -> {
				for (int y = 0; y < altura; y++) {
					JuntasDoPoste.Forma f = y == altura - 1 ? JuntasDoPoste.Forma.TOCO : JuntasDoPoste.Forma.RETO;
					pecas.add(new Peca(0, y, 0, Parte.POSTE, f, fora, false));
				}
			}
			case CAIDO -> {
				int[] d = JuntasDoPoste.passo(ao);
				pecas.add(new Peca(0, 0, 0, Parte.POSTE, JuntasDoPoste.Forma.TOCO, ao, false));
				for (int i = 1; i <= CAIDO; i++) {
					pecas.add(new Peca(d[0] * i, 0, d[1] * i, Parte.DEITADO, i == 1 ? JuntasDoPoste.Forma.CAIDO_PARTIDO : JuntasDoPoste.Forma.RETO, ao,
							false));
				}
			}
			case SUMIDO -> {
				// o poste sumiu (levaram o metal)
			}
		}
		return pecas;
	}

	private static long chave(int x, int y, int z) {
		return ((long) (x & 0xFFFFF) << 40) | ((long) (y & 0xFFFFF) << 20) | (z & 0xFFFFF);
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
