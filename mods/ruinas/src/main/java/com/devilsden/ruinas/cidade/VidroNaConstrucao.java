package com.devilsden.ruinas.cidade;

import com.devilsden.ruinas.bloco.VidroQuebravel.Estagio;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O VIDRO NO MUNDO (a atualização de variação, a frente 2G, 17/10/2026; o pedido do dono, item 4; o contrato §8.7 do plano da variação):
 * o estágio, o ponto e o material de cada vidro, conta pura. O desenho NÃO muda: o Volume guarda a peça (VIDRO_X/Z, VIDRO_QUEBRADO_X/Z,
 * VIDRO_FUME) como antes, e a Construcao escolhe o bloco pela peça, pela vizinhança no desenho e pela semente do prédio, como o comércio
 * (ComercioNaConstrucao). Assim o HASH_DOS_DESENHOS, a planta, a sinalização e a decoração (que lê a peça) ficam iguais; só o mundo muda, e a
 * foto é em mundo novo. A mistura de inteiro, quebrado e vão de cada prédio é a de hoje (o Arquiteto.vidro e o Estabelecimentos.vidraca).
 * <ul>
 * <li>o INTEIRO fica inteiro; no prédio de estado abaixo de 0,8, 15% dele sai trincado de um ponto de dentro (nunca furado, metade nem
 * estilhaçado);
 * <li>o QUEBRADO de hoje sai trincado 30%, furado 25%, metade 25%, estilhaçado 20%; no prédio destruído (o estado abaixo de 0,5, até 0),
 * a metade e o estilhaçado sobem até +5 e +10 pontos, tirados do trincado e do furado;
 * <li>o PONTO, um dos 9 de dentro, pelo dado da peça (a emenda das janelas de 1 × 2 e 2 × 2 ficou fora: o corte, §6.1);
 * <li>o MATERIAL: a peça VIDRO_FUME é o fumê; a quebrada (o desenho não guarda de que vidro ela era) é a do vidro inteiro mais perto no
 * mesmo plano, até 3 em volta (o anel mais perto decide; no empate, o comum): a fachada fumê quebra em fumê (proposta do agente).
 * </ul>
 * Os outros escritores (a indústria, o metrô e o ponto de ônibus) não têm o desenho do prédio: o dado da posição do mundo (daPosicao,
 * doAbrigo). O dado é um long (SAL_VIDRO com o canal, a semente e a posição), nunca um double[] (a lição a-semente-no-double-perde-os-bits).
 */
public final class VidroNaConstrucao {
	/** O sal do vidro (reservado no plano da variação, §9.4). */
	public static final long SAL_VIDRO = 0x71D2_0A00_0ACA_2020L;
	/** Os canais (2020 a 2039, reservados no plano da variação, §9.4; 2029 a 2039 de reserva). */
	static final int C_TRINCA_DO_INTEIRO = 2020;
	static final int C_ESTAGIO = 2021;
	static final int C_PONTO = 2022;
	static final int C_ESTAGIO_DA_OBRA = 2023;
	static final int C_PONTO_DA_OBRA = 2024;
	static final int C_ESTAGIO_DO_ABRIGO = 2025;
	static final int C_PONTO_DO_ABRIGO = 2026;
	static final int C_TRINCA_DA_OBRA = 2027;
	static final int C_TRINCA_DO_ABRIGO = 2028;
	/** Todos os canais desta tabela (o teste confere que não se repetem e ficam em 2020 a 2039). */
	static final int[] CANAIS = {C_TRINCA_DO_INTEIRO, C_ESTAGIO, C_PONTO, C_ESTAGIO_DA_OBRA, C_PONTO_DA_OBRA, C_ESTAGIO_DO_ABRIGO,
			C_PONTO_DO_ABRIGO, C_TRINCA_DA_OBRA, C_TRINCA_DO_ABRIGO};

	/** A chance de o vidro inteiro sair trincado, no prédio de estado abaixo de ESTADO_DA_TRINCA (proposta do agente, EVD A4). */
	public static final double TRINCA_DO_INTEIRO = 0.15;
	public static final double ESTADO_DA_TRINCA = 0.8;
	/** A divisão do quebrado de hoje: trincado, furado, metade, estilhaçado (proposta do agente, EVD A4). */
	static final double[] DO_QUEBRADO = {0.30, 0.25, 0.25, 0.20};
	/** O estado do prédio abaixo do qual a metade e o estilhaçado sobem (o destruído), até o estado 0. */
	static final double ESTADO_DESTRUIDO = 0.5;
	/** No abrigo do ponto de ônibus (o vidro temperado), o quebrado: trincado (o craquelado) ou estilhaçado (proposta do agente, EVD A4). */
	static final double TRINCADO_DO_ABRIGO = 0.45;
	/** O ponto guardado no vidro inteiro (o do meio: o inteiro não mostra ponto; o 1º golpe põe o dele). */
	public static final int MEIO = 4;
	/** Até onde (no mesmo plano) a peça quebrada procura o vidro inteiro que diz o material dela. */
	static final int RAIO_DO_MATERIAL = 3;

	private VidroNaConstrucao() {
	}

	/** O vidro de uma peça: o material (fumê ou o comum), o eixo da placa (emX: ao longo do x), o estágio e o ponto (0 a 8). */
	public record Vidro(boolean fume, boolean emX, Estagio estagio, int ponto) {
	}

	/** A peça é de vidro (a Construcao põe uma vidraça)? */
	public static boolean vidro(Peca peca) {
		return peca == Peca.VIDRO_X || peca == Peca.VIDRO_Z || peca == Peca.VIDRO_QUEBRADO_X || peca == Peca.VIDRO_QUEBRADO_Z
				|| peca == Peca.VIDRO_FUME;
	}

	/** A peça de vidro está quebrada no desenho (VIDRO_QUEBRADO_X/Z)? */
	public static boolean quebrada(Peca peca) {
		return peca == Peca.VIDRO_QUEBRADO_X || peca == Peca.VIDRO_QUEBRADO_Z;
	}

	/** A placa da peça corre ao longo do x (o rumo do VIDRO_FUME é para onde ele corre: 1 leste, ímpar)? */
	public static boolean emX(Peca peca, int rumo) {
		return switch (peca) {
			case VIDRO_X, VIDRO_QUEBRADO_X -> true;
			case VIDRO_FUME -> rumo % 2 == 1;
			default -> false;
		};
	}

	/** O vidro de partida da peça (sem o dado: o inteiro, ou o trincado no meio), para quem só tem a peça. */
	public static Vidro dePartida(Peca peca, int rumo) {
		return new Vidro(peca == Peca.VIDRO_FUME, emX(peca, rumo), quebrada(peca) ? Estagio.TRINCADO : Estagio.INTEIRO, MEIO);
	}

	/**
	 * O vidro da peça (lx, ly, lz) do desenho do prédio (a semente e o estado dele), ou null se a peça não é vidro. O mesmo em qualquer ordem
	 * dos chunks: só lê o desenho.
	 */
	public static Vidro daPeca(Volume v, int lx, int ly, int lz, long semente, double estado) {
		Peca peca = v.em(lx, ly, lz);
		if (!vidro(peca)) {
			return null;
		}
		boolean emX = emX(peca, v.rumo(lx, ly, lz));
		long lugar = lugar(semente, lx, ly, lz);
		if (!quebrada(peca)) {
			boolean trinca = estado < ESTADO_DA_TRINCA && dado(lugar, C_TRINCA_DO_INTEIRO) < TRINCA_DO_INTEIRO;
			return new Vidro(peca == Peca.VIDRO_FUME, emX, trinca ? Estagio.TRINCADO : Estagio.INTEIRO, trinca ? ponto(lugar, C_PONTO) : MEIO);
		}
		return new Vidro(fumeDaQuebrada(v, lx, ly, lz, emX), emX, doQuebrado(dado(lugar, C_ESTAGIO), estado), ponto(lugar, C_PONTO));
	}

	/**
	 * O estágio do quebrado pelo sorteio u (0 a 1) e o estado do prédio: trincado, furado, metade e estilhaçado (DO_QUEBRADO); abaixo do
	 * estado 0,5, a metade ganha até 5 pontos e o estilhaçado até 10, tirados do trincado (10) e do furado (5).
	 */
	public static Estagio doQuebrado(double u, double estado) {
		double k = Math.max(0, Math.min(1, (ESTADO_DESTRUIDO - estado) / ESTADO_DESTRUIDO));
		double trincado = DO_QUEBRADO[0] - 0.10 * k;
		double furado = DO_QUEBRADO[1] - 0.05 * k;
		double metade = DO_QUEBRADO[2] + 0.05 * k;
		if (u < trincado) {
			return Estagio.TRINCADO;
		}
		if (u < trincado + furado) {
			return Estagio.FURADO;
		}
		return u < trincado + furado + metade ? Estagio.METADE : Estagio.ESTILHACADO;
	}

	/**
	 * O material da peça quebrada: o do vidro inteiro mais perto no mesmo plano (os anéis de 1 a RAIO_DO_MATERIAL em volta, na ordem; no anel
	 * que tiver algum, o fumê se for maioria). Sem nenhum por perto, o comum.
	 */
	static boolean fumeDaQuebrada(Volume v, int lx, int ly, int lz, boolean emX) {
		Peca inteiro = emX ? Peca.VIDRO_X : Peca.VIDRO_Z;
		for (int d = 1; d <= RAIO_DO_MATERIAL; d++) {
			int fume = 0;
			int comum = 0;
			for (int du = -d; du <= d; du++) {
				for (int dv = -d; dv <= d; dv++) {
					if (Math.max(Math.abs(du), Math.abs(dv)) != d) {
						continue;
					}
					int x = emX ? lx + du : lx;
					int z = emX ? lz : lz + du;
					int y = ly + dv;
					Peca q = v.em(x, y, z);
					if (q == Peca.VIDRO_FUME && emX(q, v.rumo(x, y, z)) == emX) {
						fume++;
					} else if (q == inteiro) {
						comum++;
					}
				}
			}
			if (fume + comum > 0) {
				return fume > comum;
			}
		}
		return false;
	}

	/**
	 * O vidro de um escritor sem o desenho do prédio (a indústria, as bases e o aterro pela ObrasDaIndustria; o metrô): pelo dado da posição
	 * do mundo e de 'mais' (a origem da obra, ou 0). O inteiro fica inteiro (85%; 15% trincado); o quebrado, na divisão do prédio de estado
	 * médio. O material é sempre o comum (as obras não têm o fumê).
	 */
	public static Vidro daPosicao(boolean quebrado, boolean emX, int x, int y, int z, long mais) {
		long lugar = lugar(Povoados.mistura(mais ^ 0x0B4A_D0A5L), x, y, z);
		if (!quebrado) {
			boolean trinca = dado(lugar, C_TRINCA_DA_OBRA) < TRINCA_DO_INTEIRO;
			return new Vidro(false, emX, trinca ? Estagio.TRINCADO : Estagio.INTEIRO, trinca ? ponto(lugar, C_PONTO_DA_OBRA) : MEIO);
		}
		return new Vidro(false, emX, doQuebrado(dado(lugar, C_ESTAGIO_DA_OBRA), ESTADO_DESTRUIDO), ponto(lugar, C_PONTO_DA_OBRA));
	}

	/**
	 * O vidro do abrigo do ponto de ônibus (o temperado, que não fura nem parte ao meio: craquela inteiro ou desaba em cacos), pelo dado da
	 * posição: o inteiro fica inteiro (85%; 15% trincado); o quebrado sai trincado (45%) ou estilhaçado.
	 */
	public static Vidro doAbrigo(boolean quebrado, boolean emX, int x, int y, int z) {
		long lugar = lugar(SAL_VIDRO ^ 0xAB_1260L, x, y, z);
		if (!quebrado) {
			boolean trinca = dado(lugar, C_TRINCA_DO_ABRIGO) < TRINCA_DO_INTEIRO;
			return new Vidro(false, emX, trinca ? Estagio.TRINCADO : Estagio.INTEIRO, trinca ? ponto(lugar, C_PONTO_DO_ABRIGO) : MEIO);
		}
		Estagio e = dado(lugar, C_ESTAGIO_DO_ABRIGO) < TRINCADO_DO_ABRIGO ? Estagio.TRINCADO : Estagio.ESTILHACADO;
		return new Vidro(false, emX, e, ponto(lugar, C_PONTO_DO_ABRIGO));
	}

	/** O lugar (um long) da peça: a semente com a posição e o sal. */
	static long lugar(long semente, int x, int y, int z) {
		return Povoados.mistura(semente ^ SAL_VIDRO ^ x * 0x632BE59BD9B4E019L ^ y * 0x9E3779B97F4A7C15L ^ z * 0xBF58476D1CE4E5B9L);
	}

	/** O sorteio (0 a 1) do canal no lugar. */
	static double dado(long lugar, int canal) {
		return (Povoados.mistura(lugar ^ canal * 0xD1B54A32D192ED03L) >>> 11) * 0x1.0p-53;
	}

	/** O ponto (0 a 8) do canal no lugar. */
	static int ponto(long lugar, int canal) {
		return (int) (dado(lugar, canal) * QuebraDoVidro.PONTOS);
	}
}
