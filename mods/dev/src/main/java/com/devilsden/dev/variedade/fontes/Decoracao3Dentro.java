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
 * A FONTE "decoracao3_dentro" (a decoração parte 3, a frente 1D, 18/10/2026; o plano-onda1 §2.6): os cômodos dos prédios das vilas, das
 * metrópoles e dos aeroportos, mobiliados como no mundo (Interiores.mobiliado, com o pós-passe da parte 3), contados por caminhada. As famílias
 * (o molde da decoracao2):
 * <ul>
 * <li>"comodo:AMBIENTE": os cômodos com móveis de antes e de 6 células ou mais (o denominador das faixas);</li>
 * <li>"MOBILIA@AMBIENTE": o móvel novo da 1D (o bloco dela no Mobilia e o carrinho de bebê do terminal) num desses cômodos, uma vez por cômodo;</li>
 * <li>"fora:MOBILIA@AMBIENTE": o móvel novo da 1D num ambiente fora da lista dele (o Interiores.ONDE_DA_PARTE_3: o limite é 0);</li>
 * <li>"teto_caido", "ultima_rodada", "mercado_saqueado": as cenas novas, uma por prédio que a tem (o λ por caminhada: até 0,5).</li>
 * </ul>
 */
public final class Decoracao3Dentro implements Fonte {
	private static final Set<Mobilia> DA_1D = daUmD();

	private static Set<Mobilia> daUmD() {
		Set<Mobilia> s = EnumSet.range(Mobilia.BUFFET, Mobilia.BERCO);
		s.add(Mobilia.CARRINHO_DE_BEBE);
		return s;
	}

	@Override
	public String nome() {
		return "decoracao3_dentro";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (Planta pl : r.plantasPerto(x0, z0, x1, z1)) {
			if (!(pl instanceof PlantaDaVila) && !(pl instanceof PlantaDaMetropole) && !(pl instanceof com.devilsden.ruinas.cidade.PlantaDoAeroporto)) {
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
						if (DA_1D.contains(m.mobilia())) {
							novos.add(m.mobilia());
						} else {
							dasReceitas = true;
						}
					}
					for (Mobilia m : novos) {
						Set<Ambiente> onde = Interiores.ONDE_DA_PARTE_3.get(m);
						if (onde == null || !onde.contains(a)) {
							l.add(new Coisa("fora:" + m + "@" + a, cx, cz, a.name(), p.semente() * 31 + k));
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
				if (mob.cena() != null && mob.cena() != Interiores.Cena.SALA_SAQUEADA) {
					l.add(new Coisa(mob.cena().name().toLowerCase(java.util.Locale.ROOT), (p.x0() + p.x1()) / 2.0, (p.z0() + p.z1()) / 2.0, p.tipo().name(),
							p.semente()));
				}
			}
		}
		return l;
	}
}
