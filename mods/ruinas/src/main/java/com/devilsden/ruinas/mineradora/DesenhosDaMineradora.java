package com.devilsden.ruinas.mineradora;

import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;

/**
 * AS OBRAS DA MINERADORA (a decoração parte 3, a frente 1M, 18/10/2026; as fichas IN 27 e 29), bloco a bloco, no Material da indústria (a
 * Obra: u ao longo da frente, y de 0 = o chão, v para dentro; a frente local é v = 0, virada para a portaria). Desenhadas aqui, e não chamando
 * as do aterro (o pacote residuos é de outra conta): a GUARITA e a CANCELA da portaria, o BRITADOR primário e, na grande, o ESCRITÓRIO e a
 * OFICINA. Cada uma com o estrago pelo estado do sítio (o dado da Obra, pela posição) e, no fim, o suporte (nada voando). Sem palavra, sem
 * letreiro, nada aceso. Todos os números são proposta do agente.
 */
public final class DesenhosDaMineradora {
	/** O britador: o meio da obra em u (a correia de saída), a face do muro e o fundo do deck (o PlantaDaMineradora.V_DO_DECK). */
	static final int MEIO = 6;
	static final int MURO = 10;

	private DesenhosDaMineradora() {
	}

	/** O piso de concreto (a camada y = 0 troca o topo do chão) e as quatro paredes de 1 a 'altura', rachadas pelo estrago. */
	private static void casinha(Obra o, int altura, double estado, Material parede, Material rachada) {
		o.caixa(0, 0, 0, o.lu - 1, 0, o.lv - 1, Material.CONCRETO);
		for (int y = 1; y <= altura; y++) {
			for (int u = 0; u < o.lu; u++) {
				for (int v = 0; v < o.lv; v++) {
					boolean borda = u == 0 || v == 0 || u == o.lu - 1 || v == o.lv - 1;
					if (borda) {
						o.por(u, y, v, o.dado(u, y, v, 1) < (1 - estado) * 0.5 ? rachada : parede);
					} else {
						o.por(u, y, v, Material.AR);
					}
				}
			}
		}
	}

	/** O teto de laje em 'y', com os buracos do estrago (os de chapa, a 'chapa'). */
	private static void teto(Obra o, int y, double estado, Material m, double buracos) {
		for (int u = 0; u < o.lu; u++) {
			for (int v = 0; v < o.lv; v++) {
				if (o.dado(u, y, v, 2) >= (1 - estado) * buracos) {
					o.por(u, y, v, m);
				}
			}
		}
	}

	/**
	 * A GUARITA da portaria (3 × 3): o reboco, a porta para a pista (u = 0; na planta ESPELHADA, u = 2: a Colocada só gira, e a guarita
	 * espelhada fica do outro lado da pista; o conserto do arranjo, 30/10/2026), a janela de vidro para a frente e o teto de laje.
	 */
	static Obra.Pronta guarita(long semente, double estado, boolean espelhada) {
		Obra o = new Obra(3, 5, 3, semente ^ 0x61A7L);
		casinha(o, 3, estado, Material.REBOCO, Material.REBOCO_RACHADO);
		int porta = espelhada ? o.lu - 1 : 0;
		o.por(porta, 1, 1, Material.AR);
		o.por(porta, 2, 1, Material.AR);
		o.por(1, 2, 0, o.dado(1, 2, 0, 3) < 0.5 ? Material.VIDRO_QUEBRADO : Material.VIDRO, 0);
		if (estado >= 0.4) {
			teto(o, 4, estado, Material.LAJE_CONCRETO, 0.35);
		}
		o.suporte();
		return o.compactar();
	}

	/**
	 * A CANCELA DE TUBO da portaria: o mourão no lado de fora da pista (o da guarita: u = 8; na planta ESPELHADA, u = 0) e a barra atravessando
	 * na altura 1; no estrago, só o toco junto do mourão.
	 */
	static Obra.Pronta cancela(long semente, double estado, boolean espelhada) {
		Obra o = new Obra(9, 2, 1, semente ^ 0xCA2DL);
		int mourao = espelhada ? 0 : 8;
		o.por(mourao, 1, 0, Material.TUBO, 1);
		int ate = o.dado(0, 0, 0, 4) < (1 - estado) * 0.6 ? 6 : 0;
		for (int k = ate; k < 8; k++) {
			// k conta da ponta solta (0) para o mourão (7); o toco (k de 6 a 7) fica junto dele
			o.por(espelhada ? 8 - k : k, 1, 0, Material.TUBO, 0);
		}
		o.suporte();
		return o.compactar();
	}

	/**
	 * O BRITADOR PRIMÁRIO (13 × 16; a ficha IN 29): na frente (v &lt; MURO), a praça de concreto, a CORREIA de saída no chão (u = MEIO, v de 0
	 * a 9, plana) e o CORPO de aço de 5 × 5 × 4 em cima dos dois pés de concreto, com os dois VOLANTES de 2 × 2 dos lados (o bloco novo, as 4
	 * partes; um faltando em 15%) e o motor; o MURO de arrimo de concreto (v = MURO, de 1 a 6) com a boca da calha; atrás, o DECK (o topo em 6,
	 * o aterro é da planta) com as paredes de arrimo dos lados, a MOEGA de chapa (o oco de 5 × 3 e 3 de fundo; o rachão velho em 50%; o
	 * MATACÃO preso na boca, 'matacao'), o BATENTE listrado de amarelo e preto e o ROMPEDOR no pedestal (de pé 55%, abaixado sobre uma pedra
	 * 35%, caído com o braço partido 10%); a cabine de comando no deck (50% dos britadores, a lista 3.7; a janela quebrada para a moega). O
	 * rachão velho e os matacões na cor da rocha da mina.
	 */
	static Obra.Pronta britador(long semente, double estado, boolean matacao, int rocha) {
		Obra o = new Obra(PlantaDaMineradora.LU_DO_BRITADOR, 13, PlantaDaMineradora.LV_DO_BRITADOR, semente ^ 0xB717L);
		int c = MEIO;
		int deck = PlantaDaMineradora.ALTURA_DO_DECK;
		int v0 = PlantaDaMineradora.V_DO_DECK;
		int v1 = o.lv - 1;
		// a praça e a correia de saída (o estado: inteira ou o esqueleto, pelo estrago)
		o.caixa(0, 0, 0, o.lu - 1, 0, MURO, Material.CONCRETO);
		int correia = o.dado(0, 0, 0, 5) < (1 - estado) * 0.6 ? 1 : 0;
		for (int v = 0; v <= 9; v++) {
			o.por(c, 1, v, Material.MINA_CORREIA, 0, correia);
		}
		// o corpo nos pés, os volantes e o motor
		for (int v = 5; v <= 9; v++) {
			o.por(c - 2, 1, v, Material.CONCRETO);
			o.por(c + 2, 1, v, Material.CONCRETO);
		}
		o.caixa(c - 2, 2, 5, c + 2, 5, 9, Material.CHAPA);
		boolean semUm = o.dado(1, 0, 0, 6) < 0.15;
		boolean semOLeste = o.dado(2, 0, 0, 6) < 0.5;
		for (int fila = 0; fila < 2; fila++) {
			for (int col = 0; col < 2; col++) {
				if (!(semUm && semOLeste)) {
					// o do leste (+u): a frente para o rumo 1, a coluna 0 em v = 6 (a direita é +v)
					o.por(c + 3, 3 + fila, 6 + col, Material.MINA_VOLANTE, 1, col + 2 * fila);
				}
				if (!(semUm && !semOLeste)) {
					// o do oeste (−u): a frente para o rumo 3, a coluna 0 em v = 7 (a direita é −v)
					o.por(c - 3, 3 + fila, 7 - col, Material.MINA_VOLANTE, 3, col + 2 * fila);
				}
			}
		}
		o.por(c + 4, 1, 8, Material.CHAPA);
		o.por(c + 4, 2, 8, Material.CHAPA);
		// o muro de arrimo com a boca da calha (o chão da calha de chapa)
		for (int u = 0; u < o.lu; u++) {
			for (int y = 1; y <= deck; y++) {
				o.por(u, y, MURO, o.dado(u, y, MURO, 7) < (1 - estado) * 0.4 ? Material.CONCRETO_RACHADO : Material.CONCRETO);
			}
		}
		for (int u = c - 1; u <= c + 1; u++) {
			o.por(u, 4, MURO, Material.AR);
			o.por(u, 5, MURO, Material.AR);
			o.por(u, 3, MURO, Material.CHAPA);
		}
		// o deck: as paredes de arrimo dos lados e o topo de concreto
		for (int v = v0; v <= v1; v++) {
			for (int y = 1; y <= deck; y++) {
				o.por(0, y, v, Material.CONCRETO);
				o.por(o.lu - 1, y, v, Material.CONCRETO);
			}
			for (int u = 1; u < o.lu - 1; u++) {
				o.por(u, deck, v, Material.CONCRETO);
			}
		}
		// a moega: o oco de 5 × 3 (de 4 a 6), o fundo de chapa em 3 e as paredes de chapa
		for (int u = c - 3; u <= c + 3; u++) {
			for (int v = v0; v <= v0 + 3; v++) {
				for (int y = 3; y <= deck; y++) {
					boolean oco = u > c - 3 && u < c + 3 && v < v0 + 3 && y >= 4;
					o.por(u, y, v, oco ? Material.AR : Material.CHAPA);
				}
			}
		}
		if (o.dado(3, 0, 0, 8) < 0.5) {
			for (int u = c - 2; u <= c + 2; u++) {
				for (int v = v0; v < v0 + 3; v++) {
					if (o.dado(u, 4, v, 9) < 0.65) {
						o.por(u, 4, v, Material.MINA_RACHAO, 0, rocha);
					}
				}
			}
		}
		if (matacao) {
			o.por(c, 4, MURO, Material.MINA_ROCHA, 0, rocha);
			o.por(c - 1, 4, v0, Material.MINA_ROCHA, 0, rocha);
		}
		// o batente listrado, no fim da moega (o caminhão encostava de ré)
		for (int u = c - 3; u <= c + 3; u++) {
			o.por(u, deck + 1, v0 + 3, (u & 1) == 0 ? Material.PINTURA_AMARELA : Material.ASFALTO);
		}
		// os matacões grandes demais esperando o rompedor, no deck (o segundo no canto, longe da porta da cabine)
		o.por(c + 3, deck + 1, v1, Material.MINA_ROCHA, 0, rocha);
		if (o.dado(4, 0, 0, 8) < 0.5) {
			o.por(c - 5, deck + 1, v1, Material.MINA_ROCHA, 0, rocha);
		}
		// o rompedor: o pedestal e o braço de viga com o martelo (o tubo) na ponta
		o.por(c + 4, deck + 1, v0, Material.CONCRETO);
		o.por(c + 5, deck + 1, v0, Material.CONCRETO);
		double r = o.dado(5, 0, 0, 10);
		if (r < 0.55) {
			for (int y = deck + 2; y <= deck + 5; y++) {
				o.por(c + 4, y, v0, Material.VIGA, 1);
			}
			for (int u = c + 1; u <= c + 3; u++) {
				o.por(u, deck + 5, v0, Material.VIGA, 0);
			}
			o.por(c + 1, deck + 4, v0, Material.TUBO, 1);
		} else if (r < 0.9) {
			for (int y = deck + 2; y <= deck + 3; y++) {
				o.por(c + 4, y, v0, Material.VIGA, 1);
			}
			for (int u = c - 1; u <= c + 3; u++) {
				o.por(u, deck + 3, v0 + 1, Material.VIGA, 0);
			}
			o.por(c + 4, deck + 3, v0 + 1, Material.VIGA, 0);
			for (int y = 5; y <= deck + 2; y++) {
				o.por(c - 1, y, v0 + 1, Material.TUBO, 1);
			}
			o.por(c - 1, 4, v0 + 1, Material.MINA_ROCHA, 0, rocha);
		} else {
			o.por(c + 4, deck + 2, v0, Material.VIGA, 1);
			for (int u = c + 1; u <= c + 4; u++) {
				o.por(u, deck + 1, v1, Material.VIGA, 0);
			}
		}
		// a cabine de comando no deck (50%): a chapa, a janela quebrada para a moega e a porta para a rampa
		if (o.dado(6, 0, 0, 11) < 0.5) {
			for (int u = 1; u <= 3; u++) {
				for (int v = v0; v <= v0 + 2; v++) {
					for (int y = deck + 1; y <= deck + 3; y++) {
						boolean borda = u == 1 || u == 3 || v == v0 || v == v0 + 2;
						o.por(u, y, v, borda ? Material.CHAPA : Material.AR);
					}
					if (o.dado(u, deck + 4, v, 2) >= (1 - estado) * 0.5) {
						o.por(u, deck + 4, v, Material.CHAPA);
					}
				}
			}
			o.por(3, deck + 2, v0 + 1, Material.VIDRO_QUEBRADO, 2);
			o.por(2, deck + 1, v0 + 2, Material.AR);
			o.por(2, deck + 2, v0 + 2, Material.AR);
		}
		o.suporte();
		return o.compactar();
	}

	/**
	 * O SILO DE EXPEDIÇÃO (5 × 5; a ficha IN 31, em 25% das minas): a tremonha quadrada de chapa nas 4 pernas de viga, o fundo a 6 do chão (o
	 * caminhão passava por baixo para encher), o funil com a comporta embaixo, o guarda-corpo de grade em volta da boca; a chapa de cima furada
	 * pelo estrago.
	 */
	static Obra.Pronta silo(long semente, double estado) {
		Obra o = new Obra(5, 11, 5, semente ^ 0x5110L);
		for (int[] p : new int[][] {{0, 0}, {4, 0}, {0, 4}, {4, 4}}) {
			for (int y = 1; y <= 5; y++) {
				o.por(p[0], y, p[1], Material.VIGA, 1);
			}
		}
		for (int u = 0; u < 5; u++) {
			for (int v = 0; v < 5; v++) {
				boolean borda = u == 0 || v == 0 || u == 4 || v == 4;
				for (int y = 6; y <= 9; y++) {
					if (borda) {
						o.por(u, y, v, y >= 8 && o.dado(u, y, v, 1) < (1 - estado) * 0.35 ? Material.AR : Material.CHAPA);
					} else {
						o.por(u, y, v, y == 6 ? Material.CHAPA : Material.AR);
					}
				}
				if (borda && o.dado(u, 10, v, 2) >= (1 - estado) * 0.5) {
					o.por(u, 10, v, Material.GRADE, v == 0 || v == 4 ? 0 : 2);
				}
			}
		}
		o.por(2, 5, 2, Material.CHAPA);
		o.suporte();
		return o.compactar();
	}

	/** O ESCRITÓRIO da grande (10 × 6, um andar): o reboco, as janelas (as quebradas pelo estrago), a porta na frente e o teto com buracos. */
	static Obra.Pronta escritorio(long semente, double estado) {
		Obra o = new Obra(10, 6, 6, semente ^ 0xE5C1L);
		casinha(o, 4, estado, Material.REBOCO, Material.REBOCO_RACHADO);
		for (int u = 1; u < 9; u += 2) {
			o.por(u, 2, 0, o.dado(u, 2, 0, 3) < 0.55 ? Material.VIDRO_QUEBRADO : Material.VIDRO, 0);
			o.por(u, 2, 5, o.dado(u, 2, 5, 3) < 0.55 ? Material.VIDRO_QUEBRADO : Material.VIDRO, 0);
		}
		o.por(4, 1, 0, Material.AR);
		o.por(4, 2, 0, Material.AR);
		teto(o, 5, estado, Material.LAJE_CONCRETO, 0.35);
		for (int u = 1; u < 9; u++) {
			for (int v = 1; v < 5; v++) {
				if (o.dado(u, 1, v, 5) < (1 - estado) * 0.25) {
					o.por(u, 1, v, Material.ENTULHO);
				}
			}
		}
		o.suporte();
		return o.compactar();
	}

	/**
	 * A OFICINA de equipamento pesado da grande (12 × 20 × 9): as paredes de chapa nos pilares de viga, o portão de 6 de alto aberto no lado
	 * de +u (o pátio), a ponte rolante (a viga atravessando no alto, o moitão na corrente) e o telhado de chapa, sem pedaços pelo estrago
	 * ("a oficina sem o telhado"). Por dentro vazia (o pneu gigante e as bancadas são da decoração, nas ondas 3 e 4; o caminhão é do Carros).
	 */
	static Obra.Pronta oficina(long semente, double estado, boolean espelhada) {
		Obra o = new Obra(12, 10, 20, semente ^ 0x0F1CL);
		int alto = 8;
		o.caixa(0, 0, 0, o.lu - 1, 0, o.lv - 1, Material.CONCRETO);
		for (int u = 0; u < o.lu; u++) {
			for (int v = 0; v < o.lv; v++) {
				boolean borda = u == 0 || v == 0 || u == o.lu - 1 || v == o.lv - 1;
				boolean pilar = (u == 0 || u == o.lu - 1) && v % 5 == 0 || (v == 0 || v == o.lv - 1) && (u == 0 || u == o.lu - 1);
				for (int y = 1; y <= alto; y++) {
					if (pilar) {
						o.por(u, y, v, Material.VIGA, 1);
					} else if (borda) {
						o.por(u, y, v, o.dado(u, y, v, 1) < (1 - estado) * 0.15 ? Material.AR : Material.CHAPA);
					} else {
						o.por(u, y, v, Material.AR);
					}
				}
			}
		}
		// o portão aberto no lado de +u (6 de largura, 6 de alto); na planta ESPELHADA, no de −u (o pátio fica do outro lado: a Colocada só gira)
		int portao = espelhada ? 0 : o.lu - 1;
		for (int v = 7; v <= 12; v++) {
			for (int y = 1; y <= 6; y++) {
				o.por(portao, y, v, Material.AR);
			}
		}
		// a ponte rolante: a viga de lado a lado no alto, no meio, e o moitão pendurado
		for (int u = 1; u < o.lu - 1; u++) {
			o.por(u, alto, 10, Material.VIGA, 0);
		}
		int moitao = espelhada ? o.lu - 1 - 5 : 5;
		o.por(moitao, alto - 1, 10, Material.CORRENTE, 1);
		o.por(moitao, alto - 2, 10, Material.CORRENTE, 1);
		// a frente 4R (a decoração parte 3, a onda 4, 10/11/2026): a caçamba de escavadeira solta e os dentes, antes do telhado (o sorteio
		// próprio; nada na regra de antes)
		cacambaNaOficina(o, semente, espelhada);
		// o telhado de chapa com os buracos (a oficina mais estragada fica quase sem ele)
		teto(o, alto + 1, estado, Material.CHAPA, 1.1);
		o.suporte();
		return o.compactar();
	}

	/** A caçamba na oficina (⚑ a ficha: 70% das minas; aqui, as que têm a oficina) e os dentes soltos na porta (50% delas). */
	public static final double CACAMBA_NA_OFICINA = 0.70, DENTES_NA_PORTA = 0.50;

	/**
	 * A CAÇAMBA DE ESCAVADEIRA SOLTA no chão da oficina (a 4R, IN 33: 2 × 2, num canto do fundo, longe do portão): de boca para cima, para
	 * baixo ou de lado; com os 5 dentes, com alguns, sem nenhum. E os DENTES SOLTOS junto do portão, por dentro (no monte, na caixa,
	 * espalhados). O sorteio próprio pela semente da oficina; nada na regra de antes.
	 */
	static void cacambaNaOficina(Obra o, long semente, boolean espelhada) {
		if (!com.devilsden.ruinas.cidade.RegraDa4R.ativa()) {
			return;
		}
		java.util.SplittableRandom r = new java.util.SplittableRandom(com.devilsden.ruinas.povoado.Povoados.mistura(semente ^ 0x0B3A_4E00_0004_2695L));
		if (r.nextDouble() < CACAMBA_NA_OFICINA) {
			double x = r.nextDouble();
			int forma = x < 0.50 ? com.devilsden.ruinas.BlocosDa4R.CACAMBA_BOCA_PARA_CIMA : x < 0.85 ? com.devilsden.ruinas.BlocosDa4R.CACAMBA_BOCA_PARA_BAIXO
					: com.devilsden.ruinas.BlocosDa4R.CACAMBA_DE_LADO;
			double d = r.nextDouble();
			Material m = d < 0.5 ? Material.CACAMBA : d < 0.8 ? Material.CACAMBA_GASTA : Material.CACAMBA_SEM_DENTES;
			// no fundo, do lado do portão fechado (u 2 e 3 longe dele), num dos dois cantos do comprido
			int ua = espelhada ? o.lu - 4 : 2;
			int va = r.nextBoolean() ? 2 : o.lv - 4;
			for (int parte = 0; parte < 4; parte++) {
				o.por(ua + parte % 2, 1, va + parte / 2, m, 0, parte | forma << 2);
			}
		}
		if (r.nextDouble() < DENTES_NA_PORTA) {
			int u = espelhada ? 1 : o.lu - 2;
			int v = r.nextBoolean() ? 6 : 13;
			o.por(u, 1, v, Material.DENTES, r.nextInt(4), r.nextInt(3));
		}
	}
}
