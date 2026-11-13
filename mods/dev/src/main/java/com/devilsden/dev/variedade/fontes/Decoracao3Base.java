package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.InterioresDaBase;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.Bases;
import com.devilsden.ruinas.militar.PlantaDaBase;

/**
 * A FONTE "decoracao3_base" (a autoauditoria final da decoração parte 3, 13/11/2026): a base militar por dentro com as frentes 1F, 2S e 4A
 * (InterioresDaBase.daBase, o mesmo do mundo), uma vez por base (o meio do sítio no retângulo). As famílias:
 * <ul>
 * <li>"amb:AMBIENTE": a base com algum cômodo mobiliado daquele ambiente (o denominador);</li>
 * <li>"MOBILIA@AMBIENTE": a base com o bloco novo da parte 3 naquele ambiente (a fração das bases: a base é rara, a frente mede por cômodo);</li>
 * <li>"fora:MOBILIA@AMBIENTE": o bloco novo fora da lista dele (o Interiores.ONDE_DA_PARTE_3: o limite é 0), cada móvel;</li>
 * <li>as cenas da 2S: "partida_as_pressas" e "paiol_ARROMBADO/LACRADO/ENTERRADO".</li>
 * </ul>
 */
public final class Decoracao3Base implements Fonte {
	@Override
	public String nome() {
		return "decoracao3_base";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (PlantaDaBase p : r.bases().perto(x0, z0, x1, z1, 0)) {
			Bases.Sitio s = p.sitio();
			double mx = (s.x0() + s.x1()) / 2.0;
			double mz = (s.z0() + s.z1()) / 2.0;
			if (mx < x0 || mx >= x1 + 1 || mz < z0 || mz >= z1 + 1) {
				continue;
			}
			InterioresDaBase.Mobiliada m = InterioresDaBase.daBase(p);
			Set<String> itens = new TreeSet<>();
			Set<Ambiente> ambientes = EnumSet.noneOf(Ambiente.class);
			for (InterioresDaBase.ComodoDaBase c : m.comodos()) {
				if (c.moveis() > 0) {
					ambientes.add(c.ambiente());
				}
			}
			for (int i = 0; i < m.moveis().size(); i++) {
				Interiores.Movel mv = m.moveis().get(i);
				Ambiente a = m.ambientes().get(i);
				ambientes.add(a);
				if (!Decoracao3Dentro.DA_PARTE_3.contains(mv.mobilia())) {
					continue;
				}
				itens.add(mv.mobilia() + "@" + a);
				Set<Ambiente> onde = Interiores.ONDE_DA_PARTE_3.get(mv.mobilia());
				if (onde == null || !onde.contains(a)) {
					l.add(new Coisa("fora:" + mv.mobilia() + "@" + a, mv.x() + 0.5, mv.z() + 0.5, a.name(), s.cidade().semente()));
				}
			}
			long sem = s.cidade().semente();
			for (Ambiente a : ambientes) {
				l.add(new Coisa("amb:" + a, mx + 0.001 * a.ordinal(), mz, a.name(), sem));
			}
			int k = 0;
			for (String it : itens) {
				l.add(new Coisa(it, mx, mz + 0.001 * k++, it, sem));
			}
			if (m.partida()) {
				l.add(new Coisa("partida_as_pressas", mx, mz, String.valueOf(s.porte()), sem));
			}
			if (m.paiol() != null) {
				l.add(new Coisa("paiol_" + m.paiol().name().toLowerCase(Locale.ROOT), mx, mz, String.valueOf(s.porte()), sem));
			}
			// a 4A: a central de rádio militar, o console e o caldeirão (os blocos novos já contam acima; aqui, só a base que tem algum)
			if (itens.stream().anyMatch(t -> t.startsWith(Mobilia.CONSOLE_DE_RADAR.name()))) {
				l.add(new Coisa("com_console", mx, mz, String.valueOf(s.porte()), sem));
			}
		}
		return l;
	}
}
