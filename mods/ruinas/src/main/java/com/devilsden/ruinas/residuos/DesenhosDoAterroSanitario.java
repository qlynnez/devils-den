package com.devilsden.ruinas.residuos;

import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;

/**
 * AS OBRAS PEQUENAS DO ATERRO SANITÁRIO (a atualização de variação, a frente 1L, 17/10/2026; o desenho do estudo da rua e da energia, §3.2),
 * bloco a bloco, no Material da indústria (a Obra: u ao longo da frente, y de 0 = o chão, v para dentro; a frente local é v = 0, virada
 * para a portaria). Desenhadas aqui, e não chamando a portaria das bases (a sugestão 30 da crítica: o pacote militar é de outra frente). Cada
 * uma com o estrago pelo estado do sítio (o dado da Obra, pela posição: o mesmo desenho dá sempre a mesma obra) e, no fim, o suporte (nada
 * voando). Sem palavra, sem letreiro: a balança sem visor aceso. Todos os números são proposta do agente.
 */
public final class DesenhosDoAterroSanitario {
	private DesenhosDoAterroSanitario() {
	}

	/** O piso de concreto (a camada y = 0 troca o topo do chão) e as quatro paredes de reboco de 1 a 'altura', rachadas pelo estrago. */
	private static void casinha(Obra o, int altura, double estado) {
		o.caixa(0, 0, 0, o.lu - 1, 0, o.lv - 1, Material.CONCRETO);
		for (int y = 1; y <= altura; y++) {
			for (int u = 0; u < o.lu; u++) {
				for (int v = 0; v < o.lv; v++) {
					boolean borda = u == 0 || v == 0 || u == o.lu - 1 || v == o.lv - 1;
					if (borda) {
						o.por(u, y, v, o.dado(u, y, v, 1) < (1 - estado) * 0.5 ? Material.REBOCO_RACHADO : Material.REBOCO);
					}
				}
			}
		}
	}

	/** O teto de laje de concreto em 'y', com os buracos do estrago (e sem nenhum, se 'semTeto': o estrago da guarita). */
	private static void teto(Obra o, int y, double estado, boolean semTeto) {
		if (semTeto) {
			return;
		}
		for (int u = 0; u < o.lu; u++) {
			for (int v = 0; v < o.lv; v++) {
				if (o.dado(u, y, v, 2) >= (1 - estado) * 0.35) {
					o.por(u, y, v, Material.LAJE_CONCRETO);
				}
			}
		}
	}

	/**
	 * A GUARITA da portaria (3 × 3, de pé ao lado do portão): o reboco, a porta para a pista (o vão no lado u = 0), a janela de vidro para a
	 * frente e para a pista e o teto de laje (sem o teto no estrago forte).
	 */
	static Obra.Pronta guarita(long semente, double estado, boolean semTeto) {
		Obra o = new Obra(3, 5, 3, semente ^ 0x6A21L);
		casinha(o, 3, estado);
		// a porta (o vão de 2) no lado da pista e a janela da frente e a do lado da pista
		o.por(0, 1, 1, Material.AR);
		o.por(0, 2, 1, Material.AR);
		o.por(1, 2, 0, o.dado(1, 2, 0, 3) < 0.5 ? Material.VIDRO_QUEBRADO : Material.VIDRO, 0);
		o.por(1, 2, 2, Material.VIDRO_QUEBRADO, 0);
		o.por(1, 1, 1, Material.AR);
		o.por(1, 2, 1, Material.AR);
		o.por(1, 3, 1, Material.AR);
		teto(o, 4, estado, semTeto);
		o.suporte();
		return o.compactar();
	}

	/**
	 * A CANCELA DE TUBO da portaria: o mourão de tubo no lado de fora da pista e a barra (o tubo deitado ao longo de u) atravessando a pista
	 * na altura 1; no estrago, a barra quebrada (só o toco preso no mourão).
	 */
	static Obra.Pronta cancela(long semente, double estado) {
		Obra o = new Obra(9, 2, 1, semente ^ 0xCA2CL);
		int mourao = 8;
		o.por(mourao, 1, 0, Material.TUBO, 1);
		int ate = o.dado(0, 0, 0, 4) < (1 - estado) * 0.6 ? 6 : 0;
		for (int x = ate; x < mourao; x++) {
			o.por(x, 1, 0, Material.TUBO, 0);
		}
		o.suporte();
		return o.compactar();
	}

	/**
	 * A CABINE DA BALANÇA (3 × 3, ao lado da laje: o 2 × 3 do estudo não tem o vão de dentro): o reboco, a janela de vidro para a balança
	 * (o lado u = 0), a porta atrás e o teto. O visor fica apagado (nenhum bloco aceso, nenhuma palavra).
	 */
	static Obra.Pronta cabine(long semente, double estado) {
		Obra o = new Obra(3, 5, 3, semente ^ 0xBA1AL);
		casinha(o, 3, estado);
		o.por(0, 2, 1, o.dado(0, 2, 1, 3) < 0.6 ? Material.VIDRO_QUEBRADO : Material.VIDRO, 2);
		for (int y = 1; y <= 3; y++) {
			o.por(1, y, 1, Material.AR);
		}
		o.por(1, 1, 2, Material.AR);
		o.por(1, 2, 2, Material.AR);
		teto(o, 4, estado, false);
		o.suporte();
		return o.compactar();
	}

	/**
	 * A ADMINISTRAÇÃO (8 × 6, um andar): o reboco, as janelas de vidro (as quebradas pelo estrago) na frente e nos lados, a porta no meio da
	 * frente e o teto de laje com os buracos; por dentro, vazia (a decoração não mobilia a obra do aterro).
	 */
	static Obra.Pronta administracao(long semente, double estado) {
		Obra o = new Obra(8, 6, 6, semente ^ 0xAD01L);
		casinha(o, 4, estado);
		for (int u = 1; u < 7; u += 2) {
			o.por(u, 2, 0, o.dado(u, 2, 0, 3) < 0.55 ? Material.VIDRO_QUEBRADO : Material.VIDRO, 0);
			o.por(u, 2, 5, o.dado(u, 2, 5, 3) < 0.55 ? Material.VIDRO_QUEBRADO : Material.VIDRO, 0);
		}
		for (int v = 2; v < 5; v += 2) {
			o.por(0, 2, v, Material.VIDRO_QUEBRADO, 2);
			o.por(7, 2, v, o.dado(7, 2, v, 3) < 0.5 ? Material.VIDRO_QUEBRADO : Material.VIDRO, 2);
		}
		o.por(4, 1, 0, Material.AR);
		o.por(4, 2, 0, Material.AR);
		for (int u = 1; u < 7; u++) {
			for (int v = 1; v < 5; v++) {
				for (int y = 1; y <= 4; y++) {
					o.por(u, y, v, Material.AR);
				}
			}
		}
		teto(o, 5, estado, false);
		// o entulho do estrago no chão de dentro (o teto que caiu)
		for (int u = 1; u < 7; u++) {
			for (int v = 1; v < 5; v++) {
				if (o.dado(u, 1, v, 5) < (1 - estado) * 0.25) {
					o.por(u, 1, v, Material.ENTULHO);
				}
			}
		}
		o.suporte();
		return o.compactar();
	}
}
