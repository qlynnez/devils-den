package com.devilsden.ruinas.cidade;

import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A BORRACHARIA DE BEIRA DE ESTRADA (a decoração parte 3, a onda 3, a frente 3R, 31/10/2026; a lista §3.17, LA 16; ⚑ os números são proposta
 * do agente, para o dono julgar nas fotos): um lugar novo da rodovia, no molde do posto (a PlantaDaRodovia a põe depois dos postos, com o sal
 * próprio, no fim da lista dos prédios: os postos e o sorteio deles ficam os de antes), e o desenho dela aqui. O desenho olha para o norte (a
 * pista); o FACING do prédio gira.
 * <ul>
 * <li>o BARRACO de 5 a 7 × 4 ou 5 e 3 de alto no fundo do lote, a frente aberta para a pista: de TÁBUA (o estilo da madeira), de CHAPA
 * enferrujada ou de TIJOLO à vista; o telhado de chapa com o beiral sobre a frente; o chão de cimento; a decoração o mobília como a OFICINA
 * do posto (o Ambiente.POR_NOME);</li>
 * <li>o PÁTIO de terra (o chão do bioma) com as pilhas de pneus e o tambor;</li>
 * <li>o PNEU-PLACA: o pneu comum pintado de branco no alto do poste de madeira, na beira do lote do lado da pista (nenhuma letra);</li>
 * <li>o jeito: inteira (55%), DESABADA (o telhado no chão, as paredes pela metade, o pneu-placa caído; 22%), SÓ O PNEU-PLACA e o chão de terra
 * com o cimento quebrado (13%) e a do PÁTIO VAZIO (10%: sem pilhas, o pátio para a carcaça de um carro, que é do mod Carros).</li>
 * </ul>
 */
public final class Borracharias {
	/** O sal das borracharias (os canais 2420 a 2429; o lugar na PlantaDaRodovia e o desenho). */
	public static final long SAL_DAS_BORRACHARIAS = 0xB0AA_C4A1_0003_2420L;
	static final long C_LUGAR = 2420, C_LADO = 2421, C_LOTE = 2422, C_JEITO = 2423, C_MATERIAL = 2424, C_ESTADO = 2425, C_DESENHO = 2426;
	/** A cada CADA blocos de rodovia, a chance de tentar uma borracharia (⚑ a ficha: λ ~0,8 por caminhada de 10 km, 1 a cada 8 a 15 km). */
	public static final double CADA = 1200, CHANCE = 0.8;
	/** Nunca a menos disto de um posto, de outra borracharia ou da beira de uma cidade (a ficha). */
	public static final double LONGE = 600;
	/** O lote começa a esta distância do meio da pista (o posto, a 5: aqui mais longe, as placas da beira ficam fora do lote). */
	public static final double RECUO = 7;

	public enum Jeito { INTEIRA, DESABADA, SO_A_PLACA, PATIO_VAZIO }

	private Borracharias() {
	}

	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DAS_BORRACHARIAS ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	/** O jeito da borracharia (pela semente do prédio). */
	public static Jeito jeito(long semente) {
		double u = dado(semente, 0, C_JEITO);
		return u < 0.55 ? Jeito.INTEIRA : u < 0.77 ? Jeito.DESABADA : u < 0.90 ? Jeito.SO_A_PLACA : Jeito.PATIO_VAZIO;
	}

	/** O estilo das paredes: a tábua (MADEIRA, 45%), a chapa (CONCRETO marca a chapa, 30%) ou o tijolo à vista (TIJOLO, 25%). */
	static Estilo estilo(long semente) {
		double u = dado(semente, 0, C_MATERIAL);
		return u < 0.45 ? Estilo.MADEIRA : u < 0.75 ? Estilo.CONCRETO : Estilo.TIJOLO;
	}

	/** O lote (largura ao longo da pista, fundo): de 10 a 12 por 9 a 11. */
	static int[] lote(long semente) {
		return new int[] {10 + (int) (dado(semente, 0, C_LOTE) * 3), 9 + (int) (dado(semente, 1, C_LOTE) * 3)};
	}

	/** O desenho da borracharia (de frente para o norte, a pista). */
	static Arquiteto.Desenho desenhar(int w, int d, Estilo estilo, double estado, long semente) {
		Volume v = new Volume(w, 8, d);
		Arquiteto.quintal(v, w, d);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL_DAS_BORRACHARIAS ^ C_DESENHO));
		Jeito jeito = jeito(semente);
		boolean chapa = estilo == Estilo.CONCRETO;
		Peca parede = chapa ? Peca.CHAPA : Peca.PAREDE;
		int bw = Math.min(w - 2, 5 + q.nextInt(3));
		int bd = Math.min(d - 4, 4 + q.nextInt(2));
		int bx0 = q.nextBoolean() ? 1 : w - 1 - bw;
		int bx1 = bx0 + bw - 1;
		int bz1 = d - 2;
		int bz0 = bz1 - bd + 1;
		// o chão de cimento do barraco (no SO_A_PLACA, quebrado: metade das placas)
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				if (jeito != Jeito.SO_A_PLACA || q.nextDouble() < 0.5) {
					v.por(x, 0, z, Peca.PISO);
				}
			}
		}
		if (jeito != Jeito.SO_A_PLACA) {
			// as paredes do fundo e dos lados (a frente aberta: só os dois cantos da frente), 3 de alto
			for (int y = 1; y <= 3; y++) {
				for (int x = bx0; x <= bx1; x++) {
					porParede(v, x, y, bz1, parede, jeito, q);
				}
				for (int z = bz0; z < bz1; z++) {
					porParede(v, bx0, y, z, z == bz0 ? (chapa ? Peca.CHAPA : Peca.PILAR) : parede, jeito, q);
					porParede(v, bx1, y, z, z == bz0 ? (chapa ? Peca.CHAPA : Peca.PILAR) : parede, jeito, q);
				}
			}
			// o telhado de chapa com o beiral de 1 sobre a frente; na desabada, no chão
			for (int x = bx0; x <= bx1; x++) {
				for (int z = bz0 - 1; z <= bz1; z++) {
					if (jeito == Jeito.DESABADA) {
						if (z >= bz0 && z < bz1 && x > bx0 && x < bx1 && q.nextDouble() < 0.6) {
							v.por(x, 1, z, q.nextDouble() < 0.7 ? Peca.CHAPA : Peca.ENTULHO_LAJE);
						}
						continue;
					}
					if (q.nextDouble() < 0.06) {
						continue;
					}
					v.por(x, 4, z, Peca.CHAPA);
				}
			}
		}
		// as pilhas de pneus e o tambor no pátio (a frente e o lado do barraco)
		if (jeito != Jeito.PATIO_VAZIO && jeito != Jeito.SO_A_PLACA) {
			int pilhas = 2 + q.nextInt(3);
			for (int k = 0; k < pilhas; k++) {
				int x = 1 + q.nextInt(w - 2);
				int z = 2 + q.nextInt(Math.max(1, bz0 - 2));
				if (v.em(x, 1, z).solida() || x >= bx0 && x <= bx1 && z >= bz0 - 1) {
					continue;
				}
				int alto = 1 + q.nextInt(3);
				for (int y = 1; y <= alto; y++) {
					v.por(x, y, z, Peca.PNEUS);
				}
			}
			int tx = bx0 > 1 ? bx0 - 1 : bx1 + 1;
			if (tx >= 0 && tx < w && !v.em(tx, 1, bz1).solida()) {
				v.por(tx, 1, bz1, Peca.TAMBOR);
			}
		}
		// o pneu-placa no alto do poste, na beira do lado da pista, num canto do lote (o do lado oposto ao barraco); caído na desabada
		int px = bx0 == 1 ? w - 2 : 1;
		if (jeito == Jeito.DESABADA && q.nextDouble() < 0.7) {
			v.por(px, 1, 0, Peca.PNEU_PLACA_CAIDO, 0);
			int dx = px + (px == 1 ? 1 : -1);
			v.por(dx, 1, 0, Peca.POSTE_DA_PLACA_DEITADO, 1);
		} else {
			v.por(px, 1, 0, Peca.POSTE_DA_PLACA, 0);
			v.por(px, 2, 0, Peca.POSTE_DA_PLACA, 0);
			v.por(px, 3, 0, Peca.PNEU_PLACA, 0);
		}
		return new Arquiteto.Desenho(v, false);
	}

	private static void porParede(Volume v, int x, int y, int z, Peca parede, Jeito jeito, SplittableRandom q) {
		// a desabada: as paredes pela metade (o de cima cai mais)
		if (jeito == Jeito.DESABADA && q.nextDouble() < (y == 1 ? 0.15 : y == 2 ? 0.45 : 0.8)) {
			return;
		}
		v.por(x, y, z, parede);
	}
}
