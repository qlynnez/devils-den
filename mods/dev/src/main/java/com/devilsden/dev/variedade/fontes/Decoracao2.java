package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;

/**
 * A FONTE "decoracao2" (a autoauditoria 2A, 17/10/2026; o plano da variação §9.6 e §11, a crítica, pontos 11 e 12): os cômodos dos prédios
 * das vilas e das metrópoles (o canto do prédio no retângulo), mobiliados como no mundo (Interiores.mobiliado, com o pós-passe da parte 2),
 * contados por caminhada. As famílias:
 * <ul>
 * <li>"comodo:AMBIENTE": os cômodos com móveis das receitas e de 6 células ou mais (o denominador das faixas da 2D);</li>
 * <li>"MOBILIA@AMBIENTE": o móvel novo da parte 2 (Interiores.ONDE) num desses cômodos (cada um uma vez por cômodo);</li>
 * <li>"fora:MOBILIA@AMBIENTE" e "fora:EMPRESTIMO@AMBIENTE": o móvel novo ou o emprestado num ambiente fora da lista dele (a complementaridade:
 * o limite é 0), em qualquer cômodo;</li>
 * <li>"sala_saqueada": a cena rara (Interiores.Cena), uma por prédio que a tem.</li>
 * </ul>
 * O lugar de cada coisa: a primeira célula do cômodo (com o andar no centésimo: dois cômodos nunca se confundem).
 */
public final class Decoracao2 implements Fonte {
	private static final Set<Mobilia> DA_PARTE_2 = EnumSet.copyOf(Interiores.ONDE.keySet());

	@Override
	public String nome() {
		return "decoracao2";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (Planta pl : r.plantasPerto(x0, z0, x1, z1)) {
			if (!(pl instanceof PlantaDaVila) && !(pl instanceof PlantaDaMetropole)) {
				continue;
			}
			for (Predio p : pl.predios()) {
				if (p.x0() < x0 || p.x0() > x1 || p.z0() < z0 || p.z0() > z1 || Ambiente.doTipo(p.tipo()) == Ambiente.NENHUM) {
					continue;
				}
				Volume v = r.volume(p, pl.explosoes());
				List<Comodo> comodos = Interiores.comodos(p, v);
				Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
				for (int k = 0; k < comodos.size(); k++) {
					Comodo c = comodos.get(k);
					Ambiente a = mob.ambientes().get(k);
					double cx = p.x0() + c.celulas[0] % c.largura + 0.5 + 0.01 * c.y;
					double cz = p.z0() + c.celulas[0] / c.largura + 0.5;
					boolean dasReceitas = false;
					Set<Mobilia> novos = EnumSet.noneOf(Mobilia.class);
					for (Interiores.Movel m : mob.moveis()) {
						if (m.y() - p.piso() != c.y || !c.contem(m.x() - p.x0(), m.z() - p.z0())) {
							continue;
						}
						if (DA_PARTE_2.contains(m.mobilia())) {
							novos.add(m.mobilia());
						} else {
							dasReceitas = true;
						}
					}
					for (Mobilia m : novos) {
						if (!Interiores.ONDE.get(m).contains(a)) {
							l.add(new Coisa("fora:" + m + "@" + a, cx, cz, a.name(), p.semente() * 31 + k));
						}
					}
					for (Interiores.Emprestado e : mob.emprestados()) {
						if (e.y() - p.piso() == c.y && c.contem(e.x() - p.x0(), e.z() - p.z0()) && !Interiores.ONDE_EMPRESTADO.get(e.qual()).contains(a)) {
							l.add(new Coisa("fora:" + e.qual() + "@" + a, cx, cz, a.name(), p.semente() * 31 + k));
						}
					}
					if (!dasReceitas || c.tamanho() < 6) {
						continue;
					}
					l.add(new Coisa("comodo:" + a, cx, cz, a.name(), p.semente() * 31 + k));
					for (Mobilia m : novos) {
						l.add(new Coisa(m + "@" + a, cx, cz, a.name(), p.semente() * 31 + k));
					}
				}
				if (mob.cena() != null) {
					l.add(new Coisa(mob.cena().name().toLowerCase(java.util.Locale.ROOT), (p.x0() + p.x1()) / 2.0, (p.z0() + p.z1()) / 2.0, p.tipo().name(),
							p.semente()));
				}
			}
		}
		return l;
	}
}
