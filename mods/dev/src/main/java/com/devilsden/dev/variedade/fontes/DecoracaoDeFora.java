package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.decoracao.InterioresDaBase;
import com.devilsden.decoracao.InterioresDoMetro;
import com.devilsden.decoracao.LixoNasRuas;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A FONTE "decoracao3_fora" (a decoração parte 3, a frente 1F, 18/10/2026; a linha reservada no Fontes.TODAS): o que a decoração de fora põe,
 * contado nas caminhadas. As famílias:
 * <ul>
 * <li>"miudo:MOBILIA": os miúdos de verdade nos montes de hoje (LixoNasRuas.doChunk: a latinha, a PET, os jornais, as revistas), com o rótulo
 * da variante (a assinatura: o móvel, a variante e o rumo);</li>
 * <li>"jornais_na_porta" e "carrinho": os da cidade da 1F (o carrinho é o raríssimo: λ ≤ 0,1 por caminhada);</li>
 * <li>"base:AMBIENTE" e "armario_aberto": os cômodos das bases mobiliados (InterioresDaBase) e os armários de armas abertos;</li>
 * <li>"metro:AMBIENTE": os miúdos do metrô (pela base 10 da 1R, ligada desde a integração da onda 1, 18/10/2026).</li>
 * </ul>
 * A usinagem fica no InterioresDaIndustriaTest (a fonte não recebe as indústrias do mundo).
 */
public final class DecoracaoDeFora implements Fonte {
	@Override
	public String nome() {
		return "decoracao3_fora";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
			for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
				int bx = cx << 4;
				int bz = cz << 4;
				List<Trecho> trechos = r.trechosPerto(bx, bz, bx + 15, bz + 15);
				boolean temRua = false;
				for (Trecho t : trechos) {
					temRua |= t.rua();
				}
				if (!temRua) {
					continue;
				}
				for (LixoNasRuas.Lixo f : LixoNasRuas.doChunk(trechos, bx, bz)) {
					if (f.mobilia().variantes() <= 1 && f.mobilia() != Mobilia.LATINHA) {
						continue;
					}
					int v = LixoNasRuas.variante(f.mobilia(), f.x(), f.z());
					l.add(new Coisa("miudo:" + f.mobilia(), f.x() + 0.5, f.z() + 0.5, f.mobilia() + ":v" + v,
							Povoados.mistura(f.mobilia().ordinal() * 31L + v * 7L + f.rumo())));
				}
				for (LixoNasRuas.Lixo f : LixoNasRuas.jornaisNaPorta(r, trechos, bx, bz)) {
					int v = LixoNasRuas.varianteDaPorta(f.x(), f.z());
					l.add(new Coisa("jornais_na_porta", f.x() + 0.5, f.z() + 0.5, "jornais_na_porta:v" + v, 7L * f.rumo() + 31L * v));
				}
				for (LixoNasRuas.Lixo f : LixoNasRuas.carrinhosDoChunk(trechos, bx, bz)) {
					int v = LixoNasRuas.variante(f.mobilia(), f.x(), f.z());
					l.add(new Coisa("carrinho", f.x() + 0.5, f.z() + 0.5, "carrinho:v" + v, v));
				}
			}
		}
		for (PlantaDaBase p : BasesDoMundo.de(r).perto(x0, z0, x1, z1, 0)) {
			InterioresDaBase.Mobiliada m = InterioresDaBase.daBase(p);
			for (InterioresDaBase.ComodoDaBase c : m.comodos()) {
				if (c.u() >= x0 && c.u() <= x1 + 1 && c.v() >= z0 && c.v() <= z1 + 1) {
					l.add(new Coisa("base:" + c.ambiente(), c.u(), c.v(), c.parte(), c.ambiente().ordinal() * 1000L + Math.min(999, c.moveis())));
				}
			}
			for (com.devilsden.decoracao.Interiores.Movel x : m.moveis()) {
				if (m.aberto(x) && x.x() >= x0 && x.x() <= x1 && x.z() >= z0 && x.z() <= z1) {
					l.add(new Coisa("armario_aberto", x.x() + 0.5, x.z() + 0.5, "armario_de_armas", x.rumo()));
				}
			}
		}
		for (PlantaDaMetropole planta : r.metropolesPerto(x0, z0, x1, z1, 0)) {
			if (planta.metro() == null) {
				continue;
			}
			for (com.devilsden.decoracao.Interiores.Movel x : InterioresDoMetro.doMetro(planta.metro(), x0, z0, x1, z1)) {
				l.add(new Coisa("metro:" + x.mobilia(), x.x() + 0.5, x.z() + 0.5, x.mobilia() + ":v" + x.variante(),
						Povoados.mistura(x.mobilia().ordinal() * 31L + x.variante())));
			}
		}
		return l;
	}
}
