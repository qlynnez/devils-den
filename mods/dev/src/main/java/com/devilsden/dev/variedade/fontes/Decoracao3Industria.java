package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.devilsden.decoracao.Industria3I;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.InterioresDaIndustria;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A FONTE "decoracao3_industria" (a autoauditoria final da decoração parte 3, 13/11/2026): a indústria por dentro com as frentes 1F, 3I, 4A e
 * 4S, como o mundo a põe (InterioresDaIndustria.noMundo com o turno, e Industria3I.daParedeNoMundo), uma vez por obra (a entrada e cada lote
 * do distrito; o meio da obra no retângulo). As famílias:
 * <ul>
 * <li>"obra:DEQUE": a obra (a ENTRADA, o LOTE, a METALURGICA, a QUIMICA, os SILOS, o ARMAZEM): o denominador;</li>
 * <li>"MOBILIA@DEQUE": a obra com o bloco novo da parte 3 (a fração das obras: a frente mede por cômodo, e a obra não publica os ambientes);</li>
 * <li>as cenas da 3I: "turno_interrompido" (o lote do Industria3I.loteDoTurno) e "domino" (a porta-pallet em queda, as variantes 6 e 7).</li>
 * </ul>
 */
public final class Decoracao3Industria implements Fonte {
	@Override
	public String nome() {
		return "decoracao3_industria";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (PlantaDaIndustria d : IndustriasDoMundo.de(r, r.vulcoes()).perto(x0, z0, x1, z1, 0)) {
			int turno = Industria3I.loteDoTurno(d);
			obra(l, x0, z0, x1, z1, d.entrada(), InterioresDaIndustria.DeQue.ENTRADA, 0.6, false);
			for (int k = 0; k < d.lotes().size(); k++) {
				PlantaDaIndustria.LoteNoMundo lote = d.lotes().get(k);
				obra(l, x0, z0, x1, z1, lote.colocada(), InterioresDaIndustria.deQue(lote.tipo()), lote.estado(), k == turno);
			}
		}
		return l;
	}

	static void obra(List<Coisa> l, int x0, int z0, int x1, int z1, PlantaDaIndustria.Colocada c, InterioresDaIndustria.DeQue de, double estado,
			boolean turno) {
		if (c == null) {
			return;
		}
		int[] q = c.retangulo();
		double mx = (q[0] + q[2]) / 2.0 + 0.5;
		double mz = (q[1] + q[3]) / 2.0 + 0.5;
		if (mx < x0 || mx >= x1 + 1 || mz < z0 || mz >= z1 + 1) {
			return;
		}
		Set<Mobilia> novos = EnumSet.noneOf(Mobilia.class);
		boolean domino = false;
		for (Interiores.Movel m : InterioresDaIndustria.noMundo(c, de, estado, turno)) {
			if (Decoracao3Dentro.DA_PARTE_3.contains(m.mobilia())) {
				novos.add(m.mobilia());
			}
			domino |= m.mobilia() == Mobilia.PRATELEIRA_PORTA_PALLET && (m.variante() == 6 || m.variante() == 7);
		}
		for (Industria3I.NaParede p : Industria3I.daParedeNoMundo(c, de, estado)) {
			if (p.mobilia() != null && Decoracao3Dentro.DA_PARTE_3.contains(p.mobilia())) {
				novos.add(p.mobilia());
			}
		}
		long sem = Povoados.mistura(((long) c.x0() << 32) ^ (c.z0() & 0xFFFFFFFFL) ^ (long) c.y0() * 0x9E3779B97F4A7C15L);
		l.add(new Coisa("obra:" + de, mx, mz, de.name(), sem));
		for (Mobilia m : novos) {
			l.add(new Coisa(m + "@" + de, mx, mz, de.name(), sem));
		}
		if (turno) {
			l.add(new Coisa("turno_interrompido", mx, mz, de.name(), sem));
		}
		if (domino) {
			l.add(new Coisa("domino", mx, mz, de.name(), sem));
		}
	}
}
