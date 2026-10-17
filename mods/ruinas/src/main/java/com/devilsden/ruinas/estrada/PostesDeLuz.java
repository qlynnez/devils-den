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
 *
 * A REDE DA RODOVIA (a atualização de variação, a frente 1E, 17/10/2026; o plano da variação §5.4 A): na rodovia, o REGIME do pedaço
 * (RedeDaRodovia) diz o poste de cada estação: o de metal da ILUMINADA (o de hoje, com o isolador no alto e os 2 fios), o de madeira da
 * MADEIRA e da MADEIRA_SEM_FIO (só as estações pares, o passo de 72; a cruzeta de 3 blocos), nenhum na VAZIA; o lado é o do pedaço (um
 * lado só), e o dado 31 de cada poste fica (o regime só muda os cortes: ESTADOS). As ruas e as avenidas não mudam (o PostesDeLuzTest). Na
 * regra de antes (RedeDaRodovia.naRegraDeAntes, só nas provas), a rodovia volta à conta de antes.
 */
public final class PostesDeLuz {
	/**
	 * Como ficou o poste (o dado 31; o BATIDO sai do começo do INTEIRO). Os da rede da rodovia, no fim (a atualização de variação, 17/10/2026:
	 * o código de antes não muda): o TORTO (o de metal dobrado sem o carro), o INCLINADO (o de madeira que pendeu: o toco alto e o alto
	 * dobrado) e o SEM_CRUZETA (o de madeira de pé, sem a cruzeta: os fios caíram).
	 */
	public enum Estado { INTEIRO, BATIDO, TOCO, CAIDO, SUMIDO, TORTO, INCLINADO, SEM_CRUZETA }

	/**
	 * De que é o poste: o cano de metal de antes (SIMPLES: as ruas, as avenidas e a rodovia na regra de antes), o de metal da rede (METAL: a
	 * ILUMINADA da rodovia, com o isolador no alto) e o de madeira (MADEIRA: a cruzeta, os 3 ou 4 fios).
	 */
	public enum Feitio { SIMPLES, METAL, MADEIRA }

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
	 * Uma peça do poste, a partir do pé (dx, dy, dz): o que é, a forma (JuntasDoPoste; a RETO é o bloco simples) e o rumo. No poste de
	 * MADEIRA (a rede da rodovia, 17/10/2026: as mesmas partes, para quem lê as peças não mudar), o POSTE é o tronco (RETO ou o TOCO com as
	 * lascas), o DEITADO o tronco caído, o TORTO o alto dobrado e o BRACO a CRUZETA (RETO o meio, com o alto do tronco; PONTA as pontas, o
	 * rumo para fora); o bloco de cada uma sai do feitio do poste (Estrada.estadoDaPeca)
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
	public record Poste(long k, double estacao, int lado, int x, int z, double dirX, double dirZ, Estado estado, int toco, boolean forte, Feitio feitio) {
		/** O poste de metal de antes (SIMPLES): o das ruas, o da regra de antes e o de quem o refaz no estado novo (a queda na metrópole). */
		public Poste(long k, double estacao, int lado, int x, int z, double dirX, double dirZ, Estado estado, int toco, boolean forte) {
			this(k, estacao, lado, x, z, dirX, dirZ, estado, toco, forte, Feitio.SIMPLES);
		}

		/** O poste de pé, inteiro, que segura os fios (o de metal com o isolador, o de madeira com a cruzeta)? */
		public boolean seguraFio() {
			return this.estado == Estado.INTEIRO && this.feitio != Feitio.SIMPLES;
		}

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
		int fora = Sinalizacao.rumo(p.foraX(), p.foraZ());
		int ao = Sinalizacao.rumo(p.dirX(), p.dirZ());
		if (p.feitio() == Feitio.MADEIRA) {
			return daMadeira(p.estado(), p.toco(), fora, ao);
		}
		// o de metal da rede: as peças de hoje (o torto é o batido sem o carro); o isolador no alto é da Estrada (não é das juntas)
		return pecas(p.estado() == Estado.TORTO ? Estado.BATIDO : p.estado(), p.toco(), fora, ao);
	}

	/** O comprimento do poste de madeira caído (os deitados depois do toco), como o de metal. */
	public static final int CAIDO_DE_MADEIRA = 4;

	/**
	 * As peças do poste de MADEIRA (a rede da rodovia, 17/10/2026), de baixo para cima (as partes de antes: Peca): o INTEIRO, o tronco de
	 * 'altura' (7 ou 8) com a cruzeta no último bloco (o BRACO: o meio, com o tronco, e as duas pontas de través da pista, a 1 bloco: os 3
	 * isoladores); o SEM_CRUZETA, só o tronco; o TOCO, de 1 a 3 com as lascas; o CAIDO, o toco e os deitados ao longo da estrada; o
	 * INCLINADO e o BATIDO, o toco e o alto dobrado para fora da pista (o TORTO); o SUMIDO, nada.
	 */
	public static List<Peca> daMadeira(Estado estado, int altura, int fora, int ao) {
		List<Peca> pecas = new ArrayList<>();
		switch (estado) {
			case INTEIRO -> {
				for (int y = 0; y < altura - 1; y++) {
					pecas.add(new Peca(0, y, 0, Parte.POSTE, JuntasDoPoste.Forma.RETO, 0, false));
				}
				int[] d = JuntasDoPoste.passo(fora);
				pecas.add(new Peca(0, altura - 1, 0, Parte.BRACO, JuntasDoPoste.Forma.RETO, fora, false));
				pecas.add(new Peca(d[0], altura - 1, d[1], Parte.BRACO, JuntasDoPoste.Forma.PONTA, fora, false));
				pecas.add(new Peca(-d[0], altura - 1, -d[1], Parte.BRACO, JuntasDoPoste.Forma.PONTA, (fora + 2) & 3, false));
			}
			case SEM_CRUZETA -> {
				for (int y = 0; y < altura; y++) {
					pecas.add(new Peca(0, y, 0, Parte.POSTE, JuntasDoPoste.Forma.RETO, 0, false));
				}
			}
			case TOCO -> {
				for (int y = 0; y < altura; y++) {
					pecas.add(new Peca(0, y, 0, Parte.POSTE, y == altura - 1 ? JuntasDoPoste.Forma.TOCO : JuntasDoPoste.Forma.RETO, fora, false));
				}
			}
			case CAIDO -> {
				int[] d = JuntasDoPoste.passo(ao);
				pecas.add(new Peca(0, 0, 0, Parte.POSTE, JuntasDoPoste.Forma.TOCO, ao, false));
				for (int i = 1; i <= CAIDO_DE_MADEIRA; i++) {
					pecas.add(new Peca(d[0] * i, 0, d[1] * i, Parte.DEITADO, JuntasDoPoste.Forma.RETO, ao, false));
				}
			}
			case INCLINADO, BATIDO, TORTO -> {
				for (int y = 0; y < altura; y++) {
					pecas.add(new Peca(0, y, 0, Parte.POSTE, JuntasDoPoste.Forma.RETO, 0, false));
				}
				pecas.add(new Peca(0, altura, 0, Parte.TORTO, JuntasDoPoste.Forma.RETO, fora, false));
			}
			case SUMIDO -> {
				// o poste sumiu (levaram a madeira)
			}
		}
		return pecas;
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
			case SUMIDO, INCLINADO, SEM_CRUZETA -> {
				// o poste sumiu (levaram o metal); o INCLINADO e o SEM_CRUZETA são só da madeira (daMadeira)
			}
			case TORTO -> {
				// o torto de metal é o batido sem o carro (pecas(Poste) troca antes de chegar aqui)
				for (int y = 0; y < altura; y++) {
					pecas.add(new Peca(0, y, 0, Parte.POSTE, JuntasDoPoste.Forma.RETO, 0, false));
				}
				pecas.add(new Peca(0, altura, 0, Parte.TORTO, JuntasDoPoste.Forma.RETO, fora, false));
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
	public static double estacao(Trecho t, long k) {
		double espaco = espaco(t);
		return k * espaco + espaco / 2;
	}

	/** O poste k existe na conta de antes? (fora das pontas e do trecho destruído) */
	private static boolean existe(Trecho t, Desgaste d, long k) {
		double s = estacao(t, k);
		double pontas = pontas(t);
		return s >= pontas && s <= t.comprimento() - pontas && !d.destruido(t, s);
	}

	/** O estado pelo dado 31 do poste (sorte de 0 a 1): a conta de antes (as ruas, as avenidas e a rodovia na regra de antes). */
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

	/**
	 * Os CORTES do dado 31 em cada regime da rede da rodovia (a atualização de variação; ⚑ proposta do agente, o plano §5.4 A e o ERE §4.1, com
	 * o torto e o inclinado abaixo do teto de 10% dos postes): o fim de cada estado, na ordem dos ESTADOS_*.
	 * <ul>
	 * <li>ILUMINADA (metal): batido 3,5, inteiro 58, torto 6, toco 12, caído 12, sumido 8,5;</li>
	 * <li>MADEIRA: batido 2,5, inteiro 63,5, inclinado 8, toco 8, caído 10, sumido 4, sem cruzeta 4;</li>
	 * <li>MADEIRA_SEM_FIO: batido 2, inteiro 48, inclinado 8, toco 14, caído 14, sumido 10, sem cruzeta 4.</li>
	 * </ul>
	 */
	static final double[] CORTES_METAL = {0.035, 0.615, 0.675, 0.795, 0.915, 1.0};
	static final Estado[] ESTADOS_METAL = {Estado.BATIDO, Estado.INTEIRO, Estado.TORTO, Estado.TOCO, Estado.CAIDO, Estado.SUMIDO};
	static final double[] CORTES_MADEIRA = {0.025, 0.66, 0.74, 0.82, 0.92, 0.96, 1.0};
	static final double[] CORTES_SEM_FIO = {0.02, 0.50, 0.58, 0.72, 0.86, 0.96, 1.0};
	static final Estado[] ESTADOS_MADEIRA = {Estado.BATIDO, Estado.INTEIRO, Estado.INCLINADO, Estado.TOCO, Estado.CAIDO, Estado.SUMIDO,
			Estado.SEM_CRUZETA};

	private static double[] cortes(RedeDaRodovia.Regime regime) {
		return switch (regime) {
			case ILUMINADA -> CORTES_METAL;
			case MADEIRA -> CORTES_MADEIRA;
			default -> CORTES_SEM_FIO;
		};
	}

	/** O estado pelo dado 31 no regime (o primeiro corte acima da sorte); a regra de antes e a VAZIA, estado(sorte). */
	public static Estado estado(RedeDaRodovia.Regime regime, double sorte) {
		if (regime != RedeDaRodovia.Regime.ILUMINADA && regime != RedeDaRodovia.Regime.MADEIRA && regime != RedeDaRodovia.Regime.MADEIRA_SEM_FIO) {
			return estado(sorte);
		}
		double[] cortes = cortes(regime);
		Estado[] estados = regime == RedeDaRodovia.Regime.ILUMINADA ? ESTADOS_METAL : ESTADOS_MADEIRA;
		for (int i = 0; i < cortes.length; i++) {
			if (sorte < cortes[i]) {
				return estados[i];
			}
		}
		return estados[estados.length - 1];
	}

	/** O começo e o fim do corte do TOCO no regime (a altura do toco pela sorte, como a conta de antes). */
	private static double[] faixaDoToco(RedeDaRodovia.Regime regime) {
		double[] cortes = cortes(regime);
		Estado[] estados = regime == RedeDaRodovia.Regime.ILUMINADA ? ESTADOS_METAL : ESTADOS_MADEIRA;
		for (int i = 1; i < estados.length; i++) {
			if (estados[i] == Estado.TOCO) {
				return new double[] {cortes[i - 1], cortes[i]};
			}
		}
		return new double[] {0, 1};
	}

	/** O poste da estação k do trecho, ou null se ali não há poste (nas pontas, no trecho destruído, no pedaço vazio). */
	public static Poste daEstacao(Trecho t, Desgaste d, long k) {
		return daEstacao(t, d, t.rua() ? null : RedeDaRodovia.pedacos(t, d), k);
	}

	/** O mesmo, com os pedaços da rede já contados (null nas ruas e nas avenidas). */
	public static Poste daEstacao(Trecho t, Desgaste d, List<RedeDaRodovia.Pedaco> pedacos, long k) {
		if (!existe(t, d, k)) {
			return null;
		}
		double s = estacao(t, k);
		RedeDaRodovia.Pedaco pedaco = pedacos == null ? null : RedeDaRodovia.em(pedacos, s);
		RedeDaRodovia.Regime regime = pedaco == null ? RedeDaRodovia.Regime.ANTIGA : pedaco.regime();
		boolean madeira = regime == RedeDaRodovia.Regime.MADEIRA || regime == RedeDaRodovia.Regime.MADEIRA_SEM_FIO;
		if (regime == RedeDaRodovia.Regime.VAZIA || madeira && (k & 1) != 0) {
			return null;
		}
		int lado = regime == RedeDaRodovia.Regime.ANTIGA ? (k & 1) == 0 ? 1 : -1 : pedaco.lado();
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		double nx = -dir[1];
		double nz = dir[0];
		// na beira de fora do acostamento (ou da calçada)
		int bx = (int) Math.floor(p[0] + nx * lado * (t.via().borda - 0.5));
		int bz = (int) Math.floor(p[1] + nz * lado * (t.via().borda - 0.5));
		double sorte = d.dado(t.semente(), k, 31);
		if (regime == RedeDaRodovia.Regime.ANTIGA) {
			Estado estado = estado(sorte);
			int toco = switch (estado) {
				case INTEIRO -> Estrada.ALTURA_POSTE;
				case BATIDO -> d.dado(t.semente(), k, 32) < 0.5 ? 1 : 2;
				case TOCO -> 1 + (int) ((sorte - 0.35) / 0.25 * 3);
				case CAIDO -> 1;
				default -> 0;
			};
			boolean forte = estado == Estado.BATIDO && d.dado(t.semente(), k, 33) < 0.5;
			return new Poste(k, s, lado, bx, bz, dir[0], dir[1], estado, toco, forte, Feitio.SIMPLES);
		}
		Estado estado = pedaco.derrubado(s) ? Estado.CAIDO : estado(regime, sorte);
		int alto = madeira ? 7 + (d.dado(t.semente(), k, RedeDaRodovia.C_ALTURA) < 0.5 ? 0 : 1) : Estrada.ALTURA_POSTE;
		int toco = switch (estado) {
			case INTEIRO, SEM_CRUZETA -> alto;
			case BATIDO -> d.dado(t.semente(), k, 32) < 0.5 ? 1 : 2;
			case TORTO -> d.dado(t.semente(), k, 32) < 0.5 ? 2 : 3;
			case INCLINADO -> Math.min(alto - 2, 4 + (int) (3 * d.dado(t.semente(), k, RedeDaRodovia.C_INCLINADO)));
			case TOCO -> {
				double[] f = faixaDoToco(regime);
				yield Math.max(1, Math.min(3, 1 + (int) ((sorte - f[0]) / (f[1] - f[0]) * 3)));
			}
			case CAIDO -> 1;
			case SUMIDO -> 0;
		};
		boolean forte = (estado == Estado.BATIDO || estado == Estado.TORTO) && d.dado(t.semente(), k, 33) < 0.5
				|| estado == Estado.INCLINADO && d.dado(t.semente(), k, 33) < 0.25;
		return new Poste(k, s, lado, bx, bz, dir[0], dir[1], estado, toco, forte, madeira ? Feitio.MADEIRA : Feitio.METAL);
	}

	/**
	 * Os postes do trecho cujas estações cobrem [s0, s1], com um espaço a mais de cada lado (a mesma volta da
	 * Estrada.postes: o braço e o poste caído passam para o chunk vizinho).
	 */
	public static List<Poste> entre(Trecho t, Desgaste d, double s0, double s1) {
		double espaco = espaco(t);
		List<RedeDaRodovia.Pedaco> pedacos = t.rua() ? null : RedeDaRodovia.pedacos(t, d);
		List<Poste> postes = new ArrayList<>();
		for (long k = (long) Math.floor(s0 / espaco) - 1; k <= (long) Math.ceil(s1 / espaco); k++) {
			Poste p = daEstacao(t, d, pedacos, k);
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
	 * 'folga' da estação 's'? O mobiliário das ruas desvia dele (a mesma conta que a Sinalizacao tinha). Na rodovia, o poste da rede: o
	 * lado do pedaço, nenhum no vazio, a madeira só nas estações pares.
	 */
	public static boolean perto(Trecho t, Desgaste d, double s, int lado, double folga) {
		double espaco = espaco(t);
		List<RedeDaRodovia.Pedaco> pedacos = t.rua() ? null : RedeDaRodovia.pedacos(t, d);
		boolean antes = pedacos == null || pedacos.get(0).regime() == RedeDaRodovia.Regime.ANTIGA;
		for (long k = (long) Math.floor((s - folga) / espaco) - 1; k <= (long) Math.ceil((s + folga) / espaco); k++) {
			double sk = estacao(t, k);
			if (Math.abs(sk - s) >= folga || !existe(t, d, k)) {
				continue;
			}
			int ladoK;
			if (antes) {
				ladoK = (k & 1) == 0 ? 1 : -1;
			} else {
				RedeDaRodovia.Pedaco p = RedeDaRodovia.em(pedacos, sk);
				boolean madeira = p.regime() == RedeDaRodovia.Regime.MADEIRA || p.regime() == RedeDaRodovia.Regime.MADEIRA_SEM_FIO;
				if (p.regime() == RedeDaRodovia.Regime.VAZIA || madeira && (k & 1) != 0) {
					continue;
				}
				ladoK = p.lado();
			}
			if (ladoK == lado) {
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
