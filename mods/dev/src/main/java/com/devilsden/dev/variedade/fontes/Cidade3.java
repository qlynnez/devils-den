package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A FONTE "cidade3" (a decoração parte 3, a frente 1R, 18/10/2026): o que a frente põe na rua e se vê da caminhada, os HIDRANTES e os
 * ORELHÕES (a Sinalizacao.parte3 das vilas e das metrópoles). As famílias "hidrante" e "orelhao": o rótulo é o estado (inteiro, desbotado,
 * torto...; a cor e a fileira no orelhão), a assinatura o estado, a cor e o rumo. O metrô, o aeroporto por dentro e o kit da vila não
 * entram aqui: o metrô e o terminal não se veem da rua, e o kit da vila o medidor já conta (a família kit_da_vila).
 */
public final class Cidade3 implements Fonte {
	@Override
	public String nome() {
		return "cidade3";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (Sinalizacao s : r.sinalizacoesPerto(x0, z0, x1, z1, List.of())) {
			for (Sinalizacao.Objeto o : s.parte3()) {
				if (o.x() < x0 || o.x() > x1 || o.z() < z0 || o.z() > z1) {
					continue;
				}
				String familia = o.tipo() == Sinalizacao.Tipo.HIDRANTE ? "hidrante" : "orelhao";
				String[] partes = o.estado().split(", ");
				String rotulo = familia + "_" + partes[0] + (partes.length > 1 ? "_" + partes[1] : "");
				l.add(new Coisa(familia, o.x() + 0.5, o.z() + 0.5, rotulo, Povoados.mistura(rotulo.hashCode() * 31L + o.rumo())));
			}
		}
		return l;
	}
}
