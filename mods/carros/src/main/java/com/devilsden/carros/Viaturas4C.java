package com.devilsden.carros;

import java.util.SplittableRandom;

import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS ACESSÓRIOS DA VIATURA (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.1, `acessorios_da_viatura`, EM 3; o modelo em
 * lab/veiculos/policia.py, acessorios_4c): a TROCA NO LUGAR de toda viatura de antes (a POLICIA da frente da delegacia, dos bloqueios, do pátio,
 * do presídio: Veiculos4C), num sorteio à parte pela semente dela (o mesmo em qualquer chunk), sem mudar o lugar, a pose, a cor nem os
 * acessórios de antes, a não ser o giroflex que entorta (proposta do agente, os números da ficha):
 * <ul>
 * <li>a ANTENA no fim do teto (ANTENA): a reta (60%), a torta (25%) ou a partida, o toco (15%);</li>
 * <li>o FAROL DE BUSCA na coluna do motorista (FAROL): para a frente (60%) ou virado de lado (40%);</li>
 * <li>o GIROFLEX de hoje TORTO (GIROFLEX_TORTO dos que têm) ou PENDURADO pela beira direita (GIROFLEX_PENDURADO; nunca com a porta da direita
 * aberta ou faltando: a barra fica ao lado dela);</li>
 * <li>o MICROFONE pendurado pelo fio, só com a porta do motorista aberta (MICROFONE delas);</li>
 * <li>o COLETE largado no capô (60%) ou no teto (COLETE).</li>
 * </ul>
 * As regras: só na viatura de rodas no chão (a tombada e a capotada ficam como estão: o que é do teto entraria no chão); com o teto amassado,
 * nada do teto (a antena, o giroflex torto, o colete do teto); com a frente amassada, nada no capô. O colete e o giroflex no chão (os miúdos)
 * ficaram de fora (o relatório da 4C).
 */
public final class Viaturas4C {
	public static final long SAL = 0xCA77_0080L;
	static final double ANTENA = 0.55;
	static final double FAROL = 0.30;
	static final double GIROFLEX_TORTO = 0.10;
	static final double GIROFLEX_PENDURADO = 0.06;
	static final double MICROFONE = 0.55;
	static final double COLETE = 0.10;

	private Viaturas4C() {
	}

	/** A viatura com os acessórios da 4C (a mesma, se não sorteou nada ou não pode). */
	static Carro trocada(Carro c) {
		if (c.tipo() != TipoDeCarro.POLICIA || !c.deRodas()) {
			return c;
		}
		TipoDeCarro t = TipoDeCarro.POLICIA;
		SplittableRandom r = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL));
		double uAntena = r.nextDouble();
		double qualAntena = r.nextDouble();
		double uFarol = r.nextDouble();
		double ladoFarol = r.nextDouble();
		double uGiroflex = r.nextDouble();
		double uMicrofone = r.nextDouble();
		double uColete = r.nextDouble();
		double ondeColete = r.nextDouble();
		boolean tetoAmassado = c.amassado(Amassado.Zona.TETO) != 0;
		boolean frenteAmassada = c.amassado(Amassado.Zona.FRENTE) != 0;
		int e = c.extras();
		if (uAntena < ANTENA && !tetoAmassado) {
			e |= t.bit(qualAntena < 0.60 ? "viatura_antena" : qualAntena < 0.85 ? "viatura_antena_torta" : "viatura_antena_partida");
		}
		if (uFarol < FAROL) {
			e |= t.bit(ladoFarol < 0.60 ? "viatura_farol_frente" : "viatura_farol_lado");
		}
		int giroflex = t.bit("giroflex");
		boolean direitaAberta = c.portaAberta() == 1 || c.portaFaltando() == 1;
		if ((e & giroflex) != 0) {
			if (uGiroflex < GIROFLEX_TORTO && !tetoAmassado) {
				e = (e & ~giroflex) | t.bit("viatura_giroflex_torto");
			} else if (uGiroflex < GIROFLEX_TORTO + GIROFLEX_PENDURADO && !direitaAberta) {
				e = (e & ~giroflex) | t.bit("viatura_giroflex_pendurado");
			}
		}
		if (c.portaAberta() == 0 && uMicrofone < MICROFONE) {
			e |= t.bit("viatura_microfone");
		}
		if (uColete < COLETE) {
			boolean capo = ondeColete < 0.60;
			if (capo && !frenteAmassada) {
				e |= t.bit("viatura_colete_capo");
			} else if (!capo && !tetoAmassado) {
				e |= t.bit("viatura_colete_teto");
			}
		}
		return e == c.extras() ? c : c.comPintura(c.cor(), c.cor2(), e);
	}
}
