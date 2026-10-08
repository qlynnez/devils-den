package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;

/**
 * A CAIXA COM A ALTURA (M4A2a, 08/10/2026; o plano do M4A2, 6.4): o retângulo do veículo no chão (Trens.Caixa, o teste dos eixos
 * separados) mais a faixa de y que ele ocupa. Dois objetos se encostam se os retângulos se cruzam com a folga E as alturas se
 * sobrepõem (com a folga): a fila de bagagem passa debaixo da asa, mas não debaixo da fuselagem; o widebody passa a ponta da asa por
 * cima da asa do vizinho só se as alturas não se cruzam. O avião tem uma por seção (doAviao). Conta pura.
 *
 * @param caixa o retângulo no chão (Trens.caixa: as caixas da colisão postas no mundo, no rumo do veículo)
 * @param y0 o fundo (blocos, no mundo)
 * @param y1 o topo (blocos, no mundo)
 */
public record CaixaAlta(Trens.Caixa caixa, double y0, double y1) {
	/** Encosta, a menos de 'folga' (no chão e na altura)? */
	public boolean cruza(CaixaAlta o, double folga) {
		return this.y0 < o.y1 + folga && o.y0 < this.y1 + folga && this.caixa.cruza(o.caixa, folga);
	}

	/** A caixa de um veículo na pose dele (o avião: uma seção). */
	public static CaixaAlta de(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double y0 = Double.MAX_VALUE;
		double y1 = -Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				y0 = Math.min(y0, c.chao() + w[1]);
				y1 = Math.max(y1, c.chao() + w[1]);
			}
		}
		return new CaixaAlta(Trens.caixa(c), y0, y1);
	}

	/** As caixas do avião (uma por seção). */
	public static List<CaixaAlta> doAviao(List<Carro> secoes) {
		List<CaixaAlta> saida = new ArrayList<>();
		for (Carro c : secoes) {
			saida.add(de(c));
		}
		return saida;
	}

	/** Algum par de 'a' e 'b' se encosta? */
	public static boolean cruzam(List<CaixaAlta> a, List<CaixaAlta> b, double folga) {
		for (CaixaAlta x : a) {
			for (CaixaAlta y : b) {
				if (x.cruza(y, folga)) {
					return true;
				}
			}
		}
		return false;
	}
}
