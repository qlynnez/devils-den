package com.devilsden.carros;

import java.util.List;
import java.util.SplittableRandom;

/**
 * O NACIONAL (M4A2c, 08/10/2026; o pedido do dono: os aviões comerciais por tipo de voo, "intermunicipal [...], nacional e
 * internacional", com as cores e os modelos variados; o plano do M4A2, 3.1 e 8.3): a família nova desta parte, o JATO REGIONAL (a
 * classe E175/E190, sem marca nem nome: FamiliaJatoRegional, gerada de lab/veiculos/_jato_regional.py), nos 2 comprimentos (2 e 4
 * tonéis: 31,7 e 36,2 m), com a ESCADA EMBUTIDA da porta 1E. O jato_medio (a parte M4A2a) também voa o nacional; as companhias
 * nacionais são as NA1 a NA8 do PinturasDeAviao (o mundo escolhe 3 ou 4). Conta pura. Proposta do agente: quem põe o avião no
 * aeroporto (a parte e2, o NoAeroporto) chama daqui.
 */
public final class FamiliasNacionais {
	/** O id da família (FamiliasDeAviao.porId). */
	public static final String JATO_REGIONAL = "jato_regional";
	/** Os comprimentos (quantos tonéis): o curto, a classe E175, e o longo, a E190. */
	public static final int CURTO = 2;
	public static final int LONGO = 4;
	/** A chance da escada embutida numa porta 1E aberta (o plano, 3.1: "escada embutida na porta 1 (50% das abertas)"). */
	public static final double ESCADA_EMBUTIDA = 0.5;
	/** O acessório da escada embutida no nariz do jato regional. */
	public static final String ACESSORIO_DA_ESCADA = "escada_embutida";

	private FamiliasNacionais() {
	}

	/** A família do jato regional. */
	public static FamiliaDeAviao jatoRegional() {
		return FamiliasDeAviao.porId(JATO_REGIONAL);
	}

	/**
	 * Os esquemas das companhias NACIONAIS (NA1 a NA8: o PinturasDeAviao, que o mundo sorteia), para quem fica fora do pacote (a vitrine
	 * nacional do devilsden_dev: um esquema por cena).
	 */
	public static List<PinturasDeAviao.Esquema> esquemas() {
		return List.of(PinturasDeAviao.NACIONAIS);
	}

	/**
	 * A ESCADA EMBUTIDA: no nariz do jato regional com a porta 1E aberta (a 0), inteira, e o trem do nariz de pé (o avião de rodas: no de
	 * nariz no chão ou de barriga, ela ficaria no ar ou dentro do chão; ela não tem caixa), liga o acessório em ESCADA_EMBUTIDA das vezes;
	 * nas outras, o acabamento fica como está (a porta aberta, sem escada: a do pátio, se a soleira deixar). O sorteio gasta um número
	 * sempre (o que vem depois não muda com a porta).
	 */
	public static Montagem.Acabamento comEscada(Montagem.Parte p, Montagem.Acabamento a, SplittableRandom q) {
		double v = q.nextDouble();
		int bit = p.tipo().bit(ACESSORIO_DA_ESCADA);
		if (bit == 0 || p.secao().papel() != FamiliaDeAviao.Papel.NARIZ || a.portaAberta() != 0 || a.portaFaltando() == 0) {
			return a;
		}
		int extras = (p.extras() | a.extrasMais()) & ~a.extrasMenos();
		if ((extras & p.tipo().bit("trem")) == 0) {
			return a;
		}
		return v < ESCADA_EMBUTIDA ? a.comExtras(bit, 0) : a;
	}

	/**
	 * O PÉ DA ESCADA EMBUTIDA no espaço do avião (px; o D0): {x0, z0, x1, z1}, o retângulo no chão do lado esquerdo da porta 1E, da
	 * fuselagem ao pé da escada. Ela não tem caixa: quem põe um veículo na porta (o caminhão da escada, a fila de bagagem) não entra
	 * nele.
	 */
	public static double[] peDaEscada(int toneis) {
		double[] e = FamiliaJatoRegional.escada(toneis);
		return new double[] {e[0], e[3] - e[4], e[1], e[3] + e[4]};
	}

	/** O topo da escada embutida (a soleira da porta 1E), px do chão do D0. */
	public static double topoDaEscada(int toneis) {
		return FamiliaJatoRegional.escada(toneis)[2];
	}
}
