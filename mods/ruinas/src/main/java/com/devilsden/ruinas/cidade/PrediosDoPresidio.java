package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Arquiteto.Desenho;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O PRESÍDIO (M4A3, 15/10/2026; o pedido do dono de 08/10/2026: "Prisões e presídios: incluir o ônibus dos presidiários e mais presença
 * nas ruas da polícia"; o desenho é proposta do agente). Desde 16/10/2026 (a ressalva do dono: "seria interessante que o presídio ficasse
 * periférico à cidade, porque obviamente na vida real jamais seria construído um presídio no meio de prédios comerciais") ele fica FORA da
 * metrópole, na franja dela (o sítio: presidio.Presidios), e o lote do prédio é o SÍTIO INTEIRO, desenhado de frente para o norte (a
 * portaria de fora, z = 0):
 *
 * - a CERCA DE FORA no contorno do lote: o alambrado de ALTURA_DA_CERCA nos postes e a CONCERTINA por cima, o PORTÃO de fora aberto no
 *   meio da frente (a largura do acesso), as TORRES DE LUZ nos cantos (o poste alto com o HOLOFOTE apagado) e os RASGOS (onde a fuga
 *   passou: a cerca rasgada na frente do rombo da muralha; sem o rombo, em 25%);
 * - a FAIXA DE SEGURANÇA (FAIXA blocos dos lados e do fundo): o chão aberto entre a cerca e a muralha, sem nada de pé;
 * - a ESPLANADA da frente (ESPLANADA blocos): o ACESSO de asfalto do portão de fora até o adro, com os postes de luz dos dois lados; o
 *   ESTACIONAMENTO dos visitantes de um lado (as vagas pintadas; os carros largados são do mod Carros) e a GUARITA DE FORA do outro, junto
 *   do portão; o BLOQUEIO POLICIAL na pista (as peças: bloqueio; as viaturas: o mod Carros, NoPresidio);
 * - o MIOLO, o presídio murado de antes (o mesmo desenho do M4A3: miolo), a partir de x = FAIXA e z = ESPLANADA:
 *   - o ADRO de concreto (z 0 a 2) com o MASTRO; a MURALHA de concreto (6 a 8 blocos) a partir de z = FRENTE, com a CONCERTINA por cima;
 *     no SEMIABERTO (25%), o alambrado de 4 com a concertina no lugar da muralha;
 *   - a PORTARIA no meio da fachada: a ECLUSA (dois portões de aço com o vão coberto entre eles), a ADMINISTRAÇÃO de 2 andares à esquerda
 *     (encostada na muralha, por dentro, com a escada) e a SALA DA REVISTA à direita, as duas com a porta para a eclusa;
 *   - o PÁTIO DOS VEÍCULOS (o asfalto de PATIO_Z0 a PATIO_Z1, livre de peças: o mod Carros põe ali o ônibus de presos e as viaturas);
 *   - o MURO DE DENTRO com o portão, a calçada e, atrás, os PAVILHÕES (1 ou 2, de 2 ou 3 andares): o corredor no meio, as celas de 3 x 3
 *     dos dois lados com a frente de grade e a porta de grade (fechada ou ARROMBADA), a janelinha gradeada no alto, a escada no fundo do
 *     corredor; com dois, às vezes o CORREDOR COBERTO na calçada, de uma porta à outra;
 *   - o PÁTIO DO BANHO DE SOL ao lado (ou entre) os pavilhões: a quadra, o alambrado alto e a concertina;
 *   - as GUARITAS (2 a 4) nos cantos: a torre de concreto sobre a muralha, a cabine de grade e vidro e o HOLOFOTE apagado no teto;
 *   - o ESTRAGO próprio (além do de todo prédio, Arquiteto.estragar): o ROMBO da fuga na muralha (1 ou 2, em 40%), uma guarita caída
 *     (30%) e as portas das celas arrombadas (de 10% a 40%, pelo estado).
 * O miolo sai do sorteio do prédio, primeiro (o desenho dele é o de antes, bloco a bloco: PrediosDoPresidioTest); o de fora, de um sorteio
 * próprio (SAL_DE_FORA): o sorteio do prédio segue para o estrago como antes. Sem gente, sem palavra, sem letreiro. Todos os números são
 * proposta do agente.
 */
public final class PrediosDoPresidio {
	static final int A = Predio.ALTURA_DO_ANDAR;
	/** A linha da muralha da frente (o z do desenho do miolo); antes dela, o adro. */
	public static final int FRENTE = 3;
	/** O pátio dos veículos, no desenho do miolo: de z PATIO_Z0 a PATIO_Z1, de x 2 a w - 3. */
	public static final int PATIO_Z0 = 11;
	public static final int PATIO_Z1 = 18;
	/** O muro entre o pátio dos veículos e os pavilhões. */
	static final int MURO_DE_DENTRO = 19;
	/** O começo da área dos pavilhões (depois da calçada de 2). */
	static final int PAVILHOES_Z0 = 22;
	/** A largura de um pavilhão: a parede, as celas, a grade, o corredor de 3, a grade, as celas e a parede. */
	static final int LARGURA_DO_PAVILHAO = 13;
	/** O miolo menor de cada lado (no desenho: a fachada e o fundo) em que o presídio murado cabe. */
	public static final int MINIMO_LARGURA = 30;
	public static final int MINIMO_FUNDO = 34;
	/** A guarita: o quadrado no canto. */
	static final int GUARITA = 3;

	// ------------------------------------------------------------------------------ o sítio de fora (16/10/2026; proposta do agente)
	/** A faixa de segurança dos lados e do fundo: da cerca de fora até a muralha. */
	public static final int FAIXA = 9;
	/** A esplanada da frente: da cerca de fora até o adro do miolo (o acesso, o estacionamento, a guarita de fora e o bloqueio). */
	public static final int ESPLANADA = 30;
	/** A cerca de fora: o alambrado de 1 a ALTURA_DA_CERCA, a concertina em cima; os postes a cada POSTES_DA_CERCA. */
	public static final int ALTURA_DA_CERCA = 4;
	static final int POSTES_DA_CERCA = 4;
	/** O acesso pela esplanada: as colunas de m - MEIO_ACESSO a m + MEIO_ACESSO (m = w / 2): 7 de largura, como o acesso de fora. */
	public static final int MEIO_ACESSO = 3;
	/** O meio das viaturas do bloqueio policial, na esplanada (o z do desenho). */
	static final double BLOQUEIO_Z = 14;
	/** O estacionamento dos visitantes: de z ESTACIONAMENTO_Z0 a ESTACIONAMENTO_Z1, as vagas de 3 de largura e FUNDO_DA_VAGA de fundo. */
	static final int ESTACIONAMENTO_Z0 = 6;
	static final int ESTACIONAMENTO_Z1 = 24;
	static final int FUNDO_DA_VAGA = 6;
	/** O sorteio do que fica fora do miolo (a cerca, a esplanada) e o do bloqueio e dos carros da esplanada. */
	static final long SAL_DE_FORA = 0x0F0E_A5A1_D10A_1717L;
	public static final long SAL_DO_BLOQUEIO = 0x0B10_C0E1_0D0A_1718L;
	/**
	 * A meia viatura {ao longo, de lado} onde o meio da coluna de uma peça do bloqueio não entra: a viatura do mod Carros (68 x 28 dezesseis
	 * avos: 2,1 x 0,9 de meia) mais a meia coluna e uma folga (medido com a Pegada de verdade: NoPresidioTest, nenhuma célula de veículo em
	 * cima de uma peça).
	 */
	static final double[] MEIA_VIATURA = {2.6, 1.6};

	private PrediosDoPresidio() {
	}

	/** A fachada do lote (o w do desenho) com o miolo de fachada 'larguraDoMiolo'. */
	public static int largura(int larguraDoMiolo) {
		return larguraDoMiolo + 2 * FAIXA;
	}

	/** O fundo do lote (o d do desenho) com o miolo de fundo 'fundoDoMiolo'. */
	public static int fundo(int fundoDoMiolo) {
		return fundoDoMiolo + ESPLANADA + FAIXA;
	}

	/** O lote de fachada w e fundo d cabe o sítio (o miolo do tamanho mínimo, a faixa e a esplanada)? */
	public static boolean cabe(int w, int d) {
		return w - 2 * FAIXA >= MINIMO_LARGURA && d - ESPLANADA - FAIXA >= MINIMO_FUNDO;
	}

	/**
	 * O SÍTIO INTEIRO de fachada w e fundo d (de frente para o norte): o miolo primeiro, pelo sorteio do prédio (o mesmo desenho de antes),
	 * colado em (FAIXA, ESPLANADA); a cerca de fora, a faixa e a esplanada, pelo sorteio próprio (o do prédio segue para o estrago).
	 */
	static Desenho desenhar(int w, int d, int andares, double estado, long semente, SplittableRandom r) {
		int wm = w - 2 * FAIXA;
		int dm = d - ESPLANADA - FAIXA;
		Desenho miolo = miolo(wm, dm, andares, estado, semente, r);
		Volume dentro = miolo.volume();
		Volume v = new Volume(w, Math.max(dentro.altura, 11), d);
		SplittableRandom f = new SplittableRandom(Povoados.mistura(semente ^ SAL_DE_FORA));
		Arquiteto.quintal(v, w, d);
		int m = w / 2;
		// 1. o acesso pela esplanada, do portão de fora até o adro do miolo
		for (int x = m - MEIO_ACESSO; x <= m + MEIO_ACESSO; x++) {
			for (int z = 0; z < ESPLANADA; z++) {
				v.por(x, 0, z, f.nextDouble() < 0.05 ? Peca.CHAO : Peca.ASFALTO);
			}
		}
		// 2. o estacionamento dos visitantes (um lado: as faixas das vagas de 3 em 3) e a guarita de fora (o outro lado, junto do portão)
		int lado = ladoDoEstacionamento(semente);
		int[] e = estacionamento(w, lado);
		for (int x = e[0]; x <= e[2]; x++) {
			for (int z = e[1]; z <= e[3]; z++) {
				v.por(x, 0, z, f.nextDouble() < 0.07 ? Peca.CHAO : Peca.ASFALTO);
			}
		}
		for (int z = e[1]; z <= e[3]; z += 3) {
			for (int x = e[0]; x <= e[2]; x++) {
				if (v.em(x, 0, z) == Peca.ASFALTO && f.nextDouble() < 0.85) {
					v.por(x, 0, z, Peca.VAGA, Estabelecimentos.L);
				}
			}
		}
		guaritaDeFora(v, lado > 0 ? m - MEIO_ACESSO - 5 : m + MEIO_ACESSO + 3, lado > 0 ? Estabelecimentos.L : Estabelecimentos.O, f);
		// os postes de luz dos dois lados do acesso, a cada 10 (o primeiro depois da guarita de fora)
		for (int z = 7; z < ESPLANADA - 2; z += 10) {
			posteDeLuz(v, m - MEIO_ACESSO - 1, z, Estabelecimentos.L, f);
			posteDeLuz(v, m + MEIO_ACESSO + 1, z, Estabelecimentos.O, f);
		}
		// 3. o miolo colado (todas as peças dele, com o rumo)
		for (int y = 0; y < dentro.altura; y++) {
			for (int z = 0; z < dm; z++) {
				for (int x = 0; x < wm; x++) {
					Peca p = dentro.em(x, y, z);
					if (p != Peca.NADA) {
						v.por(FAIXA + x, y, ESPLANADA + z, p, dentro.rumo(x, y, z));
					}
				}
			}
		}
		// 4. a cerca de fora com o portão e as torres de luz dos cantos
		cercaDeFora(v, w, d, m);
		int[][] torres = {{2, 2, Estabelecimentos.S}, {w - 3, 2, Estabelecimentos.S}, {2, d - 3, Estabelecimentos.N}, {w - 3, d - 3, Estabelecimentos.N}};
		for (int[] t : torres) {
			torreDeLuz(v, t[0], t[1], t[2], f);
		}
		// 5. os rasgos da cerca: na frente de cada rombo da muralha (a fuga passou por ali); sem rombo, em 25% um rasgo qualquer
		List<int[]> rombos = rombos(dentro, wm, dm);
		for (int[] rombo : rombos) {
			rasgo(v, w, d, rombo[0], rombo[0] == 0 ? rombo[1] + FAIXA : rombo[1] + ESPLANADA, f);
		}
		if (rombos.isEmpty() && f.nextDouble() < 0.25) {
			int qual = f.nextInt(3);
			int ao = qual == 0 ? 4 + f.nextInt(Math.max(1, w - 8)) : ESPLANADA + 2 + f.nextInt(Math.max(1, d - ESPLANADA - 6));
			rasgo(v, w, d, qual, ao, f);
		}
		return new Desenho(v, miolo.armacao());
	}

	/** O lado do acesso em que fica o estacionamento dos visitantes (+1 a direita de quem entra, olhando o miolo: x maior), pela semente. */
	static int ladoDoEstacionamento(long semente) {
		return (Povoados.mistura(semente ^ SAL_DE_FORA ^ 0x1A_D0L) & 1) == 0 ? 1 : -1;
	}

	/** O estacionamento dos visitantes no desenho, do lado 'lado' do acesso: {x0, z0, x1, z1} (as vagas de través do acesso, em x). */
	static int[] estacionamento(int w, int lado) {
		int m = w / 2;
		int x0 = lado > 0 ? m + MEIO_ACESSO + 3 : m - MEIO_ACESSO - 2 - FUNDO_DA_VAGA;
		return new int[] {x0, ESTACIONAMENTO_Z0, x0 + FUNDO_DA_VAGA - 1, ESTACIONAMENTO_Z1};
	}

	/** A cerca de fora no contorno do lote: o alambrado nos postes, a concertina em cima, o portão aberto no meio da frente. */
	private static void cercaDeFora(Volume v, int w, int d, int m) {
		int h = ALTURA_DA_CERCA;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				boolean borda = x == 0 || x == w - 1 || z == 0 || z == d - 1;
				if (!borda) {
					continue;
				}
				boolean emX = z == 0 || z == d - 1;
				int rumo = emX ? 1 : 0;
				if (z == 0 && x >= m - MEIO_ACESSO - 1 && x <= m + MEIO_ACESSO + 1) {
					// o portão de fora: os dois postes altos e o vão aberto (as folhas foram levadas)
					boolean poste = x == m - MEIO_ACESSO - 1 || x == m + MEIO_ACESSO + 1;
					for (int y = 1; y <= h + 1; y++) {
						v.por(x, y, z, poste ? Peca.POSTE : Peca.AR, rumo);
					}
					continue;
				}
				boolean canto = (x == 0 || x == w - 1) && (z == 0 || z == d - 1);
				boolean poste = canto || (emX ? x : z) % POSTES_DA_CERCA == 0;
				for (int y = 1; y <= h; y++) {
					v.por(x, y, z, poste ? Peca.POSTE : Peca.ALAMBRADO, rumo);
				}
				v.por(x, h + 1, z, Peca.CONCERTINA, rumo);
			}
		}
	}

	/**
	 * O rasgo da cerca de fora: de 3 a 5 blocos do alambrado e da concertina caídos (os postes ficam), no fundo (qual 0, 'ao' é o x), na
	 * esquerda (1) ou na direita (2) ('ao' é o z), nunca na frente nem nos cantos.
	 */
	private static void rasgo(Volume v, int w, int d, int qual, int ao, SplittableRandom f) {
		int largura = 3 + f.nextInt(3);
		for (int k = -largura / 2; k <= largura / 2; k++) {
			int x = qual == 0 ? ao + k : qual == 1 ? 0 : w - 1;
			int z = qual == 0 ? d - 1 : ao + k;
			boolean foraDoLado = qual == 0 ? x <= 0 || x >= w - 1 : z <= ESPLANADA || z >= d - 1;
			if (foraDoLado || v.em(x, 1, z) == Peca.POSTE) {
				continue;
			}
			for (int y = 1; y <= ALTURA_DA_CERCA + 1; y++) {
				if (v.em(x, y, z) == Peca.ALAMBRADO || v.em(x, y, z) == Peca.CONCERTINA) {
					v.por(x, y, z, Peca.AR);
				}
			}
		}
	}

	/**
	 * Os ROMBOS da muralha do miolo (os vãos da borda de trás e dos lados de trás, no y 3, longe das guaritas): {lado (0 o fundo, 1 a
	 * esquerda, 2 a direita), o meio do vão ao longo dele (x no fundo, z nos lados)}, um por vão.
	 */
	static List<int[]> rombos(Volume dentro, int wm, int dm) {
		List<int[]> achados = new ArrayList<>();
		int[][] lados = {{0, dm - 1}, {1, 0}, {2, wm - 1}};
		for (int[] l : lados) {
			int n = l[0] == 0 ? wm : dm;
			int abertos = 0;
			for (int a = 0; a <= n; a++) {
				boolean aberto = false;
				if (a < n) {
					int x = l[0] == 0 ? a : l[1];
					int z = l[0] == 0 ? l[1] : a;
					boolean fora = l[0] == 0 ? a < GUARITA || a >= wm - GUARITA : a < PAVILHOES_Z0 || a >= dm - GUARITA;
					aberto = !fora && !dentro.em(x, 3, z).solida();
				}
				if (aberto) {
					abertos++;
				} else if (abertos > 0) {
					achados.add(new int[] {l[0], a - 1 - abertos / 2});
					abertos = 0;
				}
			}
		}
		return achados;
	}

	/** A guarita de fora, junto do portão: o quadradinho de 3 x 3 com o vidro quebrado e a laje, a porta para o acesso (o lado 'porta'). */
	private static void guaritaDeFora(Volume v, int gx, int porta, SplittableRandom f) {
		for (int x = gx; x <= gx + 2; x++) {
			for (int z = 1; z <= 3; z++) {
				boolean borda = x == gx || x == gx + 2 || z == 1 || z == 3;
				v.por(x, 0, z, Peca.CONCRETO);
				for (int y = 1; y <= 3; y++) {
					Peca peca = Peca.AR;
					if (borda) {
						boolean janela = y == 2 && (x == gx + 1 || z == 2);
						boolean quebrado = f.nextDouble() < 0.7;
						peca = !janela ? Peca.PAREDE : z == 1 || z == 3 ? (quebrado ? Peca.VIDRO_QUEBRADO_X : Peca.VIDRO_X)
								: (quebrado ? Peca.VIDRO_QUEBRADO_Z : Peca.VIDRO_Z);
					}
					v.por(x, y, z, peca);
				}
				v.por(x, 4, z, Peca.LAJE);
			}
		}
		int px = porta == Estabelecimentos.L ? gx + 2 : gx;
		v.por(px, 1, 2, Peca.AR);
		v.por(px, 2, 2, Peca.AR);
	}

	/** O poste de luz da esplanada, com o braço para o acesso: inteiro (60%), partido (25%) ou sumido. */
	private static void posteDeLuz(Volume v, int x, int z, int braco, SplittableRandom f) {
		double s = f.nextDouble();
		int altura = s < 0.6 ? 5 : s < 0.85 ? 2 + f.nextInt(2) : 0;
		if (altura > 0 && altura < 5) {
			Estabelecimentos.postePartido(v, x, z, altura, braco);
			return;
		}
		for (int y = 1; y <= altura; y++) {
			v.por(x, y, z, Peca.POSTE);
		}
		if (altura == 5) {
			v.por(x + Estabelecimentos.dx(braco), 5, z + Estabelecimentos.dz(braco), Peca.CANO, braco);
			v.por(x + Estabelecimentos.dx(braco), 4, z + Estabelecimentos.dz(braco), Peca.LUMINARIA);
		}
	}

	/** A torre de luz do canto: o poste de 8 com o holofote apagado virado para dentro; às vezes partida (25%). */
	private static void torreDeLuz(Volume v, int x, int z, int rumo, SplittableRandom f) {
		if (f.nextDouble() < 0.25) {
			Estabelecimentos.postePartido(v, x, z, 2 + f.nextInt(4), rumo);
			return;
		}
		for (int y = 1; y <= 8; y++) {
			v.por(x, y, z, Peca.POSTE);
		}
		v.por(x, 9, z, Peca.HOLOFOTE, rumo);
	}

	static Desenho miolo(int w, int d, int andares, double estado, long semente, SplittableRandom r) {
		boolean semiaberto = r.nextDouble() < 0.25;
		int h = semiaberto ? 4 : 6 + r.nextInt(3);
		int pavimentos = Math.max(2, Math.min(3, andares));
		Volume v = new Volume(w, Math.max(h + 8, pavimentos * A + 6), d);
		Arquiteto.quintal(v, w, d);
		int m = w / 2;
		// o adro na frente da muralha
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < FRENTE; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		// as guaritas: quantas e quais cantos (os do fundo primeiro)
		int quantas = 2 + r.nextInt(3);
		boolean[] guarita = new boolean[4];
		int[][] cantos = {{0, d - GUARITA}, {w - GUARITA, d - GUARITA}, {0, FRENTE}, {w - GUARITA, FRENTE}};
		for (int k = 0; k < quantas; k++) {
			guarita[k] = true;
		}
		// 1. a muralha (ou o alambrado do semiaberto) com a concertina
		for (int x = 0; x < w; x++) {
			for (int z = FRENTE; z < d; z++) {
				boolean borda = x == 0 || x == w - 1 || z == FRENTE || z == d - 1;
				if (!borda) {
					continue;
				}
				boolean emX = z == FRENTE || z == d - 1;
				int rumo = emX ? 1 : 0;
				if (semiaberto) {
					boolean poste = (emX ? x : z - FRENTE) % 5 == 0 || (x == 0 || x == w - 1) && (z == FRENTE || z == d - 1);
					v.por(x, 1, z, Peca.BASE);
					for (int y = 2; y <= h; y++) {
						v.por(x, y, z, poste ? Peca.POSTE : Peca.ALAMBRADO, rumo);
					}
				} else {
					for (int y = 1; y <= h; y++) {
						v.por(x, y, z, Peca.CONCRETO);
					}
				}
				v.por(x, h + 1, z, Peca.CONCERTINA, rumo);
			}
		}
		// 2. a portaria: o portão de fora, a eclusa coberta e o portão de dentro
		int z2 = FRENTE + 7;
		for (int x = m - 2; x <= m + 1; x++) {
			for (int y = 1; y <= Math.min(4, h); y++) {
				v.por(x, y, FRENTE, Peca.AR);
			}
			v.por(x, h + 1, FRENTE, semiaberto ? Peca.AR : Peca.CONCERTINA, 1);
			for (int z = FRENTE; z <= z2; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
				v.por(x, 5, z, Peca.LAJE);
			}
		}
		Estabelecimentos.portaDeAco(v, m - 2, m + 1, FRENTE, 4, true, r);
		Estabelecimentos.portaDeAco(v, m - 2, m + 1, z2, 4, true, r);
		for (int z = FRENTE + 1; z < z2; z++) {
			for (int y = 1; y <= 4; y++) {
				v.por(m - 3, y, z, Peca.PAREDE);
				v.por(m + 2, y, z, Peca.PAREDE);
			}
		}
		for (int z = FRENTE; z <= z2; z++) {
			v.por(m - 3, 5, z, Peca.PAREDE);
			v.por(m + 2, 5, z, Peca.PAREDE);
		}
		v.por(m - 3, 1, z2, Peca.PILAR);
		v.por(m + 2, 1, z2, Peca.PILAR);
		for (int y = 2; y <= 4; y++) {
			v.por(m - 3, y, z2, Peca.PILAR);
			v.por(m + 2, y, z2, Peca.PILAR);
		}
		int portaZ = FRENTE + 4;
		// 3. a administração, à esquerda da eclusa: 2 andares, as janelas gradeadas no térreo, a escada
		int ax0 = guarita[2] ? GUARITA : 1;
		int ax1 = m - 4;
		int az0 = FRENTE + 1;
		int az1 = z2;
		if (ax1 - ax0 >= 5) {
			Arquiteto.corpo(v, ax0, az0, ax1, az1, 2 * A, true);
			Arquiteto.laje(v, ax0, az0, ax1, az1, A, null);
			Arquiteto.lajeComMureta(v, ax0, az0, ax1, az1, 2 * A, r);
			for (int x = ax0 + 2; x < ax1 - 1; x += 3) {
				for (int y = 2; y <= 3; y++) {
					v.por(x, y, az1, Peca.GRADE_X);
					v.por(x, A + y, az1, Arquiteto.vidro(r, true, estado));
				}
			}
			for (int x = ax0; x <= ax1; x++) {
				v.por(x, A, az1, Peca.PAINEL_AZUL);
			}
			for (int y = 1; y <= 2; y++) {
				v.por(ax1, y, portaZ, Peca.AR);
				v.por(m - 3, y, portaZ, Peca.AR);
				v.por((ax0 + ax1) / 2, y, az1, Peca.AR);
			}
			Arquiteto.escadaria(v, ax0 + 1, az0 + 1, 0, 1, 1, 0, 1);
		}
		// 4. a sala da revista, à direita: 1 andar, a porta para a eclusa e a do pátio
		int sx0 = m + 3;
		int sx1 = Math.min(guarita[3] ? w - GUARITA - 1 : w - 2, m + 9);
		if (sx1 - sx0 >= 4) {
			Arquiteto.corpo(v, sx0, az0, sx1, az1, A, true);
			Arquiteto.lajeComMureta(v, sx0, az0, sx1, az1, A, r);
			for (int y = 1; y <= 2; y++) {
				v.por(sx0, y, portaZ, Peca.AR);
				v.por(m + 2, y, portaZ, Peca.AR);
				v.por((sx0 + sx1) / 2, y, az1, Peca.AR);
			}
			for (int x = sx0 + 2; x < sx1; x += 3) {
				v.por(x, 3, az1, Peca.GRADE_X);
			}
		}
		// o mastro no adro, à direita do portão
		Estabelecimentos.mastro(v, Math.min(w - 2, m + 4), 1, 9, Estabelecimentos.L, r);
		// 5. o pátio dos veículos: o asfalto, livre
		for (int x = 1; x <= w - 2; x++) {
			for (int z = z2 + 1; z <= PATIO_Z1; z++) {
				v.por(x, 0, z, r.nextDouble() < 0.05 ? Peca.CHAO : Peca.ASFALTO);
			}
		}
		// 6. o muro de dentro com o portão
		for (int x = 1; x <= w - 2; x++) {
			for (int y = 1; y <= 4; y++) {
				v.por(x, y, MURO_DE_DENTRO, Peca.CONCRETO);
			}
			v.por(x, 5, MURO_DE_DENTRO, Peca.CONCERTINA, 1);
		}
		for (int x = m - 1; x <= m + 1; x++) {
			v.por(x, 5, MURO_DE_DENTRO, Peca.AR);
		}
		Estabelecimentos.portaDeAco(v, m - 1, m + 1, MURO_DE_DENTRO, 3, true, r);
		v.por(m - 1, 4, MURO_DE_DENTRO, Peca.CONCRETO);
		// a calçada de dentro
		for (int x = 1; x <= w - 2; x++) {
			for (int z = MURO_DE_DENTRO + 1; z < PAVILHOES_Z0; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		// 7. os pavilhões e o pátio do banho de sol
		int zb0 = PAVILHOES_Z0;
		int zb1 = d - 2;
		double arrombadas = 0.1 + 0.3 * (1 - estado);
		boolean dois = w - 2 >= 2 * LARGURA_DO_PAVILHAO + 8;
		int pa = 1;
		int pb = w - 1 - LARGURA_DO_PAVILHAO;
		int px0;
		int px1;
		if (dois) {
			pavilhao(v, pa, zb0, zb1, pavimentos, arrombadas, r);
			pavilhao(v, pb, zb0, zb1, pavimentos, arrombadas, r);
			px0 = pa + LARGURA_DO_PAVILHAO + 1;
			px1 = pb - 2;
			if (r.nextBoolean()) {
				corredorCoberto(v, pa + 6, pb + 6);
			}
		} else {
			boolean esquerda = r.nextBoolean();
			int p = esquerda ? pa : pb;
			pavilhao(v, p, zb0, zb1, pavimentos, arrombadas, r);
			px0 = esquerda ? pa + LARGURA_DO_PAVILHAO + 1 : 2;
			px1 = esquerda ? w - 3 : pb - 2;
		}
		patioDoSol(v, px0, zb0, px1, zb1 - 1, r);
		// 8. as guaritas (as torres sobre a muralha)
		int caida = r.nextDouble() < 0.3 ? r.nextInt(quantas) : -1;
		for (int k = 0; k < 4; k++) {
			if (guarita[k]) {
				int rumo = k < 2 ? (r.nextBoolean() ? Estabelecimentos.S : k == 0 ? Estabelecimentos.O : Estabelecimentos.L)
						: (r.nextBoolean() ? Estabelecimentos.N : k == 2 ? Estabelecimentos.O : Estabelecimentos.L);
				guarita(v, cantos[k][0], cantos[k][1], h, rumo, k == caida, r);
			}
		}
		// 9. o rombo da fuga na muralha (40%): 1 ou 2, no fundo ou nos lados de trás, com o entulho
		if (r.nextDouble() < 0.4) {
			int rombos = 1 + (r.nextDouble() < 0.35 ? 1 : 0);
			for (int k = 0; k < rombos; k++) {
				rombo(v, w, d, h, r);
			}
		}
		return new Desenho(v, true);
	}

	/** O pavilhão de x0 a x0 + 12, de z0 a z1: as celas dos dois lados do corredor, a escada no fundo, as portas nas pontas. */
	static void pavilhao(Volume v, int x0, int z0, int z1, int andares, double arrombadas, SplittableRandom r) {
		int x1 = x0 + LARGURA_DO_PAVILHAO - 1;
		int topo = andares * A;
		Arquiteto.corpo(v, x0, z0, x1, z1, topo, true);
		for (int k = 1; k < andares; k++) {
			Arquiteto.laje(v, x0, z0, x1, z1, k * A, null);
		}
		Arquiteto.lajeComMureta(v, x0, z0, x1, z1, topo, r);
		// a última divisória antes da escada (o fundo: os 4 blocos dela ficam livres)
		int fim = z0;
		while (fim + 4 <= z1 - 5) {
			fim += 4;
		}
		for (int f = 0; f < andares; f++) {
			int base = f * A;
			for (int[] lado : new int[][] {{x0 + 1, x0 + 3, x0 + 4, x0}, {x0 + 9, x0 + 11, x0 + 8, x1}}) {
				int c0 = lado[0];
				int c1 = lado[1];
				int grade = lado[2];
				int fora = lado[3];
				for (int z = z0 + 1; z <= fim; z++) {
					boolean divisoria = (z - z0) % 4 == 0;
					for (int y = base + 1; y <= base + 3; y++) {
						if (divisoria) {
							for (int x = c0; x <= c1; x++) {
								v.por(x, y, z, Peca.PAREDE);
							}
							v.por(grade, y, z, Peca.PAREDE);
						} else {
							v.por(grade, y, z, Peca.GRADE_Z);
						}
					}
				}
				for (int z = z0 + 2; z < fim; z += 4) {
					// a porta da cela (no meio da frente de grade): fechada (a grade) ou arrombada (o vão)
					boolean arrombada = r.nextDouble() < arrombadas;
					for (int y = base + 1; y <= base + 2; y++) {
						v.por(grade, y, z, arrombada ? Peca.AR : Peca.GRADE_Z);
					}
					// a janelinha gradeada no alto da parede de fora
					v.por(fora, base + 3, z, Peca.GRADE_Z);
				}
			}
		}
		// as portas das pontas do corredor (na frente, para a calçada; no fundo, ao lado da escada)
		for (int y = 1; y <= 2; y++) {
			v.por(x0 + 6, y, z0, Peca.AR);
			v.por(x0 + 7, y, z1, Peca.AR);
		}
		if (andares >= 2) {
			Arquiteto.escadaria(v, x0 + 5, z1 - 4, 0, 1, 1, 0, andares - 1);
		}
	}

	/** O corredor coberto na calçada de dentro, de uma porta de pavilhão à outra: os pilares e a laje. */
	static void corredorCoberto(Volume v, int xa, int xb) {
		for (int x = xa; x <= xb; x++) {
			for (int z = MURO_DE_DENTRO + 1; z < PAVILHOES_Z0; z++) {
				v.porSeVazio(x, 4, z, Peca.LAJE);
			}
			if ((x - xa) % 4 == 0 || x == xb) {
				for (int y = 1; y <= 3; y++) {
					v.porSeVazio(x, y, PAVILHOES_Z0 - 1, Peca.PILAR);
				}
			}
		}
	}

	/** O pátio do banho de sol: a quadra (se cabe), o alambrado alto com a concertina e a abertura na frente. */
	static void patioDoSol(Volume v, int x0, int z0, int x1, int z1, SplittableRandom r) {
		if (x1 - x0 < 4 || z1 - z0 < 4) {
			return;
		}
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		if (x1 - x0 >= 8 && z1 - z0 >= 8) {
			Estabelecimentos.quadra(v, x0 + 1, z0 + 1, x1 - 1, z1 - 1);
		}
		int meio = (x0 + x1) / 2;
		Estabelecimentos.cercaDeAlambrado(v, x0, z0, x1, z1, 4, meio - 1, meio + 1, r);
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean borda = x == x0 || x == x1 || z == z0 || z == z1;
				if (borda && v.em(x, 4, z).solida()) {
					v.por(x, 5, z, Peca.CONCERTINA, z == z0 || z == z1 ? 1 : 0);
				}
			}
		}
	}

	/** A guarita no canto (x0, z0) (o quadrado de GUARITA): a torre maciça até a muralha, a cabine e o holofote; caída, o toco e o entulho. */
	static void guarita(Volume v, int x0, int z0, int h, int rumo, boolean caida, SplittableRandom r) {
		int x1 = x0 + GUARITA - 1;
		int z1 = z0 + GUARITA - 1;
		int alto = caida ? Math.max(3, h - 2 - r.nextInt(2)) : h + 1;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = 1; y <= alto; y++) {
					v.por(x, y, z, Peca.CONCRETO);
				}
				for (int y = alto + 1; y <= h + 6; y++) {
					v.por(x, y, z, Peca.AR);
				}
			}
		}
		if (caida) {
			// o que caiu: o entulho em volta do toco, por dentro do lote
			for (int n = 0; n < 10; n++) {
				int x = x0 - 2 + r.nextInt(GUARITA + 4);
				int z = z0 - 2 + r.nextInt(GUARITA + 4);
				if (v.dentro(x, 1, z) && !v.em(x, 1, z).solida() && v.em(x, 0, z).solida()) {
					v.por(x, 1, z, r.nextBoolean() ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
				}
			}
			return;
		}
		// a cabine: os pilares nos cantos, o peitoril, a grade e o vidro; o teto e o holofote apagado
		int piso = h + 1;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean canto = (x == x0 || x == x1) && (z == z0 || z == z1);
				boolean borda = x == x0 || x == x1 || z == z0 || z == z1;
				boolean emX = z == z0 || z == z1;
				for (int y = piso + 1; y <= piso + 3; y++) {
					if (canto) {
						v.por(x, y, z, Peca.PILAR);
					} else if (borda) {
						v.por(x, y, z, y == piso + 1 ? Peca.PAREDE : y == piso + 2 ? (emX ? Peca.GRADE_X : Peca.GRADE_Z)
								: Arquiteto.vidro(r, emX, 0.5));
					} else {
						v.por(x, y, z, Peca.AR);
					}
				}
				v.por(x, piso + 4, z, Peca.LAJE);
			}
		}
		v.por(x0 + 1, piso + 5, z0 + 1, Peca.HOLOFOTE, rumo);
	}

	/** O rombo da fuga: um pedaço da muralha (de 3 a 5) derrubado até o chão, no fundo ou nos lados de trás, e o entulho dele. */
	static void rombo(Volume v, int w, int d, int h, SplittableRandom r) {
		int lado = r.nextInt(3);
		int largura = 3 + r.nextInt(3);
		int inicio;
		if (lado == 0) {
			inicio = GUARITA + 1 + r.nextInt(Math.max(1, w - 2 * GUARITA - 2 - largura));
		} else {
			inicio = PAVILHOES_Z0 + r.nextInt(Math.max(1, d - GUARITA - 1 - largura - PAVILHOES_Z0));
		}
		for (int k = 0; k < largura; k++) {
			int x = lado == 0 ? inicio + k : lado == 1 ? 0 : w - 1;
			int z = lado == 0 ? d - 1 : inicio + k;
			int resto = k == 0 || k == largura - 1 ? 1 + r.nextInt(3) : 0;
			for (int y = 1 + resto; y <= h + 1; y++) {
				v.por(x, y, z, Peca.AR);
			}
			// o entulho para dentro do lote, junto do rombo
			int dx = lado == 1 ? 1 : lado == 2 ? -1 : 0;
			int dz = lado == 0 ? -1 : 0;
			for (int passo = 0; passo <= 1 + r.nextInt(2); passo++) {
				int ex = x + dx * passo;
				int ez = z + dz * passo;
				if (passo == 0 && resto > 0) {
					continue;
				}
				if (!v.em(ex, 1, ez).solida()) {
					v.por(ex, 1, ez, passo == 0 || r.nextBoolean() ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
				}
			}
		}
	}

	/** A fachada do desenho do prédio (o w: de través da frente). */
	static int larguraDoDesenho(Predio p) {
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		return troca ? p.profundidade() : p.largura();
	}

	/**
	 * O pátio dos veículos do presídio no mundo (para o mod Carros): {x0, z0, x1, z1, eixo}, com o eixo 0 se o pátio é comprido em x (as
	 * frentes norte e sul) e 1 se em z. As colunas são as do asfalto, de x 2 a w - 3 do miolo (uma de folga da muralha), no sítio a partir de
	 * (FAIXA, ESPLANADA).
	 */
	public static int[] patioDosVeiculos(Predio p) {
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		int wm = larguraDoDesenho(p) - 2 * FAIXA;
		int[] a = noMundo(p, FAIXA + 2, ESPLANADA + PATIO_Z0);
		int[] b = noMundo(p, FAIXA + wm - 3, ESPLANADA + PATIO_Z1);
		return new int[] {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1]), troca ? 1 : 0};
	}

	// ======================================================================== o bloqueio e os carros da esplanada (16/10/2026)
	/** O papel de um veículo da esplanada: a viatura do bloqueio (inteira ou batida) ou o carro largado no estacionamento. */
	public enum Papel { VIATURA, VIATURA_BATIDA, ESTACIONADO }

	/** Um veículo da esplanada: o meio no mundo (contínuo), o rumo do jogo (0 sul, 90 oeste), o papel, a porta aberta e a semente. */
	public record Veiculo(double x, double z, float rumo, Papel papel, boolean portaAberta, long semente) {
	}

	/** O bloqueio policial da esplanada: as peças (no mundo, y = Sinalizacao.NO_CHAO: o chão do lote) e as viaturas. */
	public record Bloqueio(List<Sinalizacao.Bloco> pecas, List<Veiculo> viaturas) {
	}

	/**
	 * O BLOQUEIO POLICIAL NA FRENTE DO PRESÍDIO (o de antes ficava na rua da fachada; agora, na pista da esplanada, entre o portão de fora e
	 * o adro): 2 VIATURAS atravessadas no meio da pista (BLOQUEIO_Z), no arranjo do bloqueio da rua (em V 40%, em linha 35%, uma de lado
	 * 25%), a porta do motorista aberta em 55%, a primeira BATIDA em 20%; o leque de 4 a 6 CONES antes delas, do lado de quem chega pelo
	 * portão (30% caídos); 2 ou 3 CAVALETES de través (20% caídos); às vezes (35%) a BARREIRA de concreto atrás das viaturas; a peça que
	 * cairia debaixo de uma viatura fica de fora (MEIA_VIATURA; os sorteios seguem iguais). O sorteio é
	 * próprio (a semente do prédio com SAL_DO_BLOQUEIO). Conta pura: as peças são das obras do chunk (ObrasDoPresidio), as viaturas do mod
	 * Carros (NoPresidio).
	 */
	public static Bloqueio bloqueio(Predio p) {
		int w = larguraDoDesenho(p);
		double u0 = w / 2 + 0.5;
		SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DO_BLOQUEIO));
		double uArranjo = q.nextDouble();
		boolean barreira = q.nextDouble() < 0.35;
		double uBatida = q.nextDouble();
		SplittableRandom r = new SplittableRandom(q.nextLong());
		double l0 = -(MEIO_ACESSO + 0.5) + 0.2;
		double l1 = MEIO_ACESSO + 0.5 - 0.2;
		double largura = l1 - l0;
		double s = BLOQUEIO_Z;
		// as viaturas: {o z, o lado (do meio da pista), o giro (graus, da pista para dentro)}
		List<double[]> poses = new ArrayList<>();
		if (uArranjo < 0.4) {
			double g = 30 + r.nextInt(11);
			poses.add(new double[] {s - 1.4, l0 + largura * 0.3, g});
			poses.add(new double[] {s + 1.4, l0 + largura * 0.7, -g});
		} else if (uArranjo < 0.75) {
			poses.add(new double[] {s - 1.5, 0, 90 + r.nextInt(11) - 5});
			poses.add(new double[] {s + 1.5, 0, 90 + r.nextInt(11) - 5});
		} else {
			poses.add(new double[] {s - 1.2, 0, 90 + r.nextInt(11) - 5});
			poses.add(new double[] {s + 2.0, l1 - 0.9, r.nextInt(7) - 3});
		}
		List<Veiculo> viaturas = new ArrayList<>();
		// o corpo de cada viatura no mundo {x, z, a frente em x, em z}: nenhuma peça debaixo dele (a revisão, 16/10/2026: 1 em 9 viaturas
		// cobria um cavalete ou um cone, que ficava atravessado no carro)
		List<double[]> corpos = new ArrayList<>();
		for (int k = 0; k < poses.size(); k++) {
			double[] pose = poses.get(k);
			double[] meio = noMundo(p, u0 + pose[1], pose[0]);
			double g = Math.toRadians(pose[2]);
			double[] frente = paraOMundo(p.frente(), Math.sin(g), Math.cos(g));
			Papel papel = k == 0 && uBatida < 0.2 ? Papel.VIATURA_BATIDA : Papel.VIATURA;
			viaturas.add(new Veiculo(meio[0], meio[1], rumo(frente), papel, r.nextDouble() < 0.55, r.nextLong()));
			corpos.add(new double[] {meio[0], meio[1], frente[0], frente[1]});
		}
		List<Sinalizacao.Bloco> pecas = new ArrayList<>();
		double[] pista = paraOMundo(p.frente(), 0, 1);
		int rumoDaPista = Sinalizacao.rumo(pista[0], pista[1]);
		// os cones em leque antes das viaturas (quem chega vem do portão de fora, z = 0): da beira longe até a perto
		int cones = 4 + r.nextInt(3);
		for (int c = 0; c < cones; c++) {
			double u = (c + 0.5) / cones;
			boolean caido = r.nextDouble() < 0.3;
			int rumo = caido ? r.nextInt(4) : rumoDaPista;
			peca(pecas, corpos, p, u0 + l1 + (l0 - l1) * u, s - (5 + 4 * (1 - u)), Coisa.CONE, rumo, caido ? 1 : 0);
		}
		// os cavaletes de través, junto das viaturas
		int cavaletes = 2 + r.nextInt(2);
		for (int c = 0; c < cavaletes; c++) {
			boolean caido = r.nextDouble() < 0.2;
			peca(pecas, corpos, p, u0 + l0 + largura * (c + 0.5) / cavaletes, s - 4, Coisa.CAVALETE, caido ? r.nextInt(4) : rumoDaPista, caido ? 1 : 0);
		}
		// a barreira de concreto atrás das viaturas, de través (com as falhas)
		if (barreira) {
			for (double l = l0 + 0.5; l <= l1 - 0.3; l += 1) {
				if (r.nextDouble() < 0.85) {
					peca(pecas, corpos, p, u0 + l, s + 6, Coisa.BARREIRA, rumoDaPista, 0);
				}
			}
		}
		return new Bloqueio(List.copyOf(pecas), List.copyOf(viaturas));
	}

	/**
	 * Uma peça deitada no chão do lote no ponto (u, v) do desenho (a peça repetida na mesma coluna não entra, nem a que cai debaixo do corpo
	 * de uma viatura: o retângulo dela, MEIA_VIATURA, em volta do meio, ao longo da frente).
	 */
	private static void peca(List<Sinalizacao.Bloco> pecas, List<double[]> corpos, Predio p, double u, double v, Coisa coisa, int rumo, int estado) {
		double[] m = noMundo(p, u, v);
		int x = (int) Math.floor(m[0]);
		int z = (int) Math.floor(m[1]);
		for (Sinalizacao.Bloco b : pecas) {
			if (b.x() == x && b.z() == z) {
				return;
			}
		}
		for (double[] c : corpos) {
			double dx = x + 0.5 - c[0];
			double dz = z + 0.5 - c[1];
			if (Math.abs(dx * c[2] + dz * c[3]) < MEIA_VIATURA[0] && Math.abs(-dx * c[3] + dz * c[2]) < MEIA_VIATURA[1]) {
				return;
			}
		}
		pecas.add(new Sinalizacao.Bloco(x, Sinalizacao.NO_CHAO, z, coisa, rumo, estado, false));
	}

	/**
	 * OS CARROS LARGADOS NO ESTACIONAMENTO DOS VISITANTES: cada vaga (entre duas faixas) com um carro em 35%, de frente ou de ré para o
	 * acesso, um pouco torto. O sorteio é próprio (a semente do prédio com SAL_DO_BLOQUEIO e o canal das vagas). O tipo e a pintura são do
	 * mod Carros (NoPresidio).
	 */
	public static List<Veiculo> estacionados(Predio p) {
		int w = larguraDoDesenho(p);
		int lado = ladoDoEstacionamento(p.semente());
		int[] e = estacionamento(w, lado);
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DO_BLOQUEIO ^ 0x7A6A_5L));
		List<Veiculo> carros = new ArrayList<>();
		double uMeio = (e[0] + e[2] + 1) / 2.0;
		for (int z = e[1]; z + 3 <= e[3]; z += 3) {
			boolean ocupada = r.nextDouble() < 0.35;
			boolean deFrente = r.nextBoolean();
			double torto = (r.nextDouble() - 0.5) * 12;
			long semente = r.nextLong();
			if (!ocupada) {
				continue;
			}
			// de frente para o acesso: o nariz para o lado do acesso (x menor se o estacionamento fica no x maior)
			double fx = deFrente ? -lado : lado;
			double g = Math.toRadians(torto);
			double[] frente = paraOMundo(p.frente(), fx * Math.cos(g), Math.sin(g));
			double[] meio = noMundo(p, uMeio, z + 2.0);
			carros.add(new Veiculo(meio[0], meio[1], rumo(frente), Papel.ESTACIONADO, false, semente));
		}
		return carros;
	}

	/** O rumo do jogo (0 sul, 90 oeste, 180 norte, 270 leste) de quem olha para o vetor (fx, fz) do mundo. */
	static float rumo(double[] f) {
		double graus = Math.toDegrees(Math.atan2(-f[0], f[1]));
		return (float) (graus < 0 ? graus + 360 : graus);
	}

	/** O vetor (vx, vz) do desenho (de frente para o norte) no mundo, girado pela frente do prédio como o Volume.girado. */
	public static double[] paraOMundo(Predio.Frente frente, double vx, double vz) {
		return switch (frente) {
			case LESTE -> new double[] {-vz, vx};
			case SUL -> new double[] {-vx, -vz};
			case OESTE -> new double[] {vz, -vx};
			default -> new double[] {vx, vz};
		};
	}

	/** O ponto contínuo (u, v) do desenho (de frente para o norte) no mundo: {x, z}, girado como o Volume.girado. */
	public static double[] noMundo(Predio p, double u, double v) {
		return noMundo(p.frente(), p.x0(), p.z0(), larguraDoDesenho(p), p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE
				? p.largura() : p.profundidade(), u, v);
	}

	/**
	 * O ponto contínuo (u, v) do desenho de fachada w e fundo d (de frente para o norte) no mundo, no lote de canto (x0, z0) virado para
	 * 'frente': {x, z}. A coluna (x, z) inteira do desenho cobre o contínuo de (x, z) a (x + 1, z + 1).
	 */
	public static double[] noMundo(Predio.Frente frente, int x0, int z0, int w, int d, double u, double v) {
		return switch (frente) {
			case LESTE -> new double[] {x0 + d - v, z0 + u};
			case SUL -> new double[] {x0 + w - u, z0 + d - v};
			case OESTE -> new double[] {x0 + v, z0 + w - u};
			default -> new double[] {x0 + u, z0 + v};
		};
	}

	/** O ponto (x, z) do desenho (de frente para o norte) no mundo, girado como o Volume.girado. */
	public static int[] noMundo(Predio p, int x, int z) {
		int bigW = p.largura();
		int bigD = p.profundidade();
		int lx;
		int lz;
		switch (p.frente()) {
			case LESTE -> {
				lx = bigW - 1 - z;
				lz = x;
			}
			case SUL -> {
				lx = bigW - 1 - x;
				lz = bigD - 1 - z;
			}
			case OESTE -> {
				lx = z;
				lz = bigD - 1 - x;
			}
			default -> {
				lx = x;
				lz = z;
			}
		}
		return new int[] {p.x0() + lx, p.z0() + lz};
	}
}
