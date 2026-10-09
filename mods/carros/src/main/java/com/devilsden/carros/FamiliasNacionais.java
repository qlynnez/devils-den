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
	/** O escorregador murcho do nariz (o mesmo vão da porta 1E: as duas nunca juntas, comEscada). */
	public static final String ESCORREGADOR = "escorregador";
	/**
	 * O quanto o pé da escada embutida pode ficar fora do chão na pose para ela ligar (blocos, para cima ou para baixo: ~0,8 px;
	 * proposta do agente). ⛑ 08/10/2026 (a revisão do M4A2c): a escada não tem caixa, e no curto com a perna principal quebrada o pé
	 * dela ficava 0,24 m dentro do chão (a esquerda) ou 0,28 m no ar (a direita), e sentado na cauda (10,5 graus), 2,1 m no ar (o
	 * NacionalTest mede).
	 */
	public static final double PE_NO_CHAO = 0.05;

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
	 * A ESCADA EMBUTIDA: liga o acessório em ESCADA_EMBUTIDA das vezes no nariz do jato regional de 'toneis' tonéis quando:
	 * <ul>
	 * <li>a porta 1E está aberta (a 0) e inteira;</li>
	 * <li>o trem do nariz está de pé;</li>
	 * <li>o escorregador não está ligado;</li>
	 * <li>o PÉ DELA FICA NO CHÃO na pose do avião ('pose', no 'chao': peForaDoChao a menos de PE_NO_CHAO).</li>
	 * </ul>
	 * Ela não tem caixa, então o chão é a conta: o trem do nariz de pé não basta (⛑ 08/10/2026, a revisão do M4A2c). Com a perna
	 * principal quebrada (a rolagem dos 3 apoios), ou sentado na cauda, o nariz fica de rodas e o pé da escada entrava no chão ou ficava
	 * no ar.
	 * <p>
	 * QUEM MANDA NA PORTA: a escada e o escorregador descem da mesma soleira, no mesmo vão e para o mesmo lado, e nunca vão juntos. O
	 * escorregador já ligado manda (a escada não liga). A escada ligada põe o escorregador nos acessórios a menos (o extrasMenos), e um
	 * sorteio do escorregador que venha depois não o mostra. Quem chama sorteia o escorregador antes (o plano, 4.1: 8% das portas
	 * abertas).
	 * <p>
	 * Nas outras vezes, o acabamento fica como está: a porta aberta sem escada. A escada do pátio nessas portas ESPERA A DECISÃO DO DONO
	 * (a trava de coerência, docs/arquitetura/13-os-avioes.md, "A família nacional", "O que o dono decide"): a soleira do jato
	 * regional (2,5625 m) cai na faixa dela, mas o plano (6.4) deixa este avião só com a escada parada. O sorteio gasta um número
	 * sempre (o que vem depois não muda com a porta).
	 */
	public static Montagem.Acabamento comEscada(Montagem.Parte p, Montagem.Acabamento a, int toneis, Montagem.Pose pose, PoseNosApoios.Chao chao,
			SplittableRandom q) {
		double v = q.nextDouble();
		int bit = p.tipo().bit(ACESSORIO_DA_ESCADA);
		if (bit == 0 || p.secao().papel() != FamiliaDeAviao.Papel.NARIZ || a.portaAberta() != 0 || a.portaFaltando() == 0) {
			return a;
		}
		int extras = (p.extras() | a.extrasMais()) & ~a.extrasMenos();
		int escorregador = p.tipo().bit(ESCORREGADOR);
		if ((extras & p.tipo().bit("trem")) == 0 || (extras & escorregador) != 0) {
			return a;
		}
		if (v >= ESCADA_EMBUTIDA || Math.abs(peForaDoChao(toneis, pose, chao)) > PE_NO_CHAO) {
			return a;
		}
		return a.comExtras(bit, escorregador);
	}

	/**
	 * O quanto o PÉ DA ESCADA EMBUTIDA fica fora do chão na pose (blocos: + no ar, - dentro do chão; o pior dos 3 pontos do pé, as duas
	 * pontas e o meio do vão, no x do pé). O pé fica no chão do espaço do avião (y = 0, o D0): no avião de rodas pelos 3 trens num chão
	 * plano, 0 (inclinado também).
	 */
	public static double peForaDoChao(int toneis, Montagem.Pose pose, PoseNosApoios.Chao chao) {
		double[] e = FamiliaJatoRegional.escada(toneis);
		double pior = 0;
		for (double z : new double[] {e[3] - e[4], e[3], e[3] + e[4]}) {
			double[] w = pose.noMundo(e[0], 0, z);
			double f = w[1] - chao.altura(w[0], w[2]);
			if (Math.abs(f) > Math.abs(pior)) {
				pior = f;
			}
		}
		return pior;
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
