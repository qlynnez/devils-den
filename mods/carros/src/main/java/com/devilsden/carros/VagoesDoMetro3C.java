package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.povoado.Povoados;

/**
 * O VAGÃO DO METRÔ POR DENTRO DA FRENTE 3C (a decoração parte 3, a onda 3, 31/10/2026; a linha vagao_do_metro_por_dentro da lista, RU 28): os
 * quatro acessórios novos do VAGAO_DO_METRO (TipoDeCarro.ACESSORIOS_DA_3C: o vagão tinha 20, e nenhum acessório vai ao bit 24 ou acima), por um
 * sorteio à parte de cada vagão (o sal SAL), e as variantes de dentro deles pelas peças que faltam da base 9 (Mecanismo.Base9.faltando: o
 * lab/veiculos/vagao_do_metro.py, dentro_3c). Nada de antes muda (o lugar, as portas, a cabine, os truques); só os bits novos e a base 9
 * entram. A FAIXA DO MAPA em cima das portas (85%), os ANÚNCIOS em cima das janelas (70%), as ALÇAS (60%: penduradas; caídas em 15% delas) com
 * os PREFERENCIAIS, o LIXO do piso (70%); no vagão CONTRA O DESABAMENTO, o TRANCO: as alças caídas e o lixo jogados na ponta da frente.
 */
public final class VagoesDoMetro3C {
	public static final long SAL = 0xCA77_0078L;

	private VagoesDoMetro3C() {
	}

	/** O vagão com o dentro da 3C (os outros veículos do metrô, iguais). */
	public static VagoesDoMetro.NoMetro dentro(VagoesDoMetro.NoMetro v) {
		Carro c = v.carro();
		if (c.tipo() != TipoDeCarro.VAGAO_DO_METRO) {
			return v;
		}
		TipoDeCarro t = c.tipo();
		SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL));
		boolean tranco = v.cena() == VagoesDoMetro.Cena.NO_DESABAMENTO;
		int e = 0;
		int faltando = 0;
		if (q.nextDouble() < 0.85) {
			e |= t.bit("vagao_mapa");
		}
		if (q.nextDouble() < 0.7) {
			e |= t.bit("vagao_anuncios");
		}
		double alcas = q.nextDouble();
		if (tranco || alcas < 0.6) {
			e |= t.bit("vagao_alcas");
			// as caídas (falta_2: sem as penduradas) no tranco e em 15% das outras; senão as penduradas (falta_3: sem as caídas)
			faltando |= tranco || alcas < 0.09 ? 4 : 8;
		}
		if (tranco || q.nextDouble() < 0.7) {
			e |= t.bit("vagao_lixo");
			// o lixo do tranco, na ponta da frente (falta_0: sem o espalhado), ou o espalhado (falta_1: sem o da frente)
			faltando |= tranco ? 1 : 2;
		}
		Carro novo = c.comPintura(c.cor(), c.cor2(), c.extras() | e);
		Mecanismo m = v.mecanismo();
		Mecanismo comDentro = new Mecanismo(m.giroTruque0(), m.giroTruque1(), m.soltos(), m.corrida(), m.garfo(), m.lanca(), m.inclinaTruque0(),
				m.inclinaTruque1(), new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, faltando));
		return new VagoesDoMetro.NoMetro(novo, comDentro, v.cena(), v.linha(), v.trem(), v.indice(), v.via(), v.sentido(), v.s(), v.noTrilho());
	}

	/** Os vagões do chunk com o dentro da 3C (sem a 3C, os mesmos). */
	public static List<VagoesDoMetro.NoMetro> dentro(List<VagoesDoMetro.NoMetro> doMetro) {
		if (!RegraDa3C.ativa() || doMetro.isEmpty()) {
			return doMetro;
		}
		List<VagoesDoMetro.NoMetro> l = new ArrayList<>(doMetro.size());
		for (VagoesDoMetro.NoMetro v : doMetro) {
			l.add(dentro(v));
		}
		return l;
	}
}
