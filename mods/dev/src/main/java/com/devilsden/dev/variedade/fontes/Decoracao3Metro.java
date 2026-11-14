package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.decoracao.Emergencia4S;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.Metro3I;
import com.devilsden.decoracao.Rua4A;
import com.devilsden.decoracao.Rua4D;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A FONTE "decoracao3_metro" (a autoauditoria final da decoração parte 3, 13/11/2026): o que as frentes das ondas 3 e 4 puseram no metrô, pelas
 * mesmas contas do mundo (o InterioresDoMetro.construir chama cada uma): o lixo e o abrigo da 3I (Metro3I.doMetro; a cena "abrigo_no_metro",
 * uma por metrô que a tem, no lugar da 1ª peça do Metro3I.abrigo), a lixeira da 4A (Rua4A.doMetro, com o lugar dela: a plataforma, o
 * mezanino), o abrigo de mangueira da 4S (Emergencia4S.doMetro) e o carrinho ambulante no patamar da 4D (Rua4D.ambulantes). A família 1F
 * ("metro:MOBILIA") segue na decoracao3_fora.
 */
public final class Decoracao3Metro implements Fonte {
	@Override
	public String nome() {
		return "decoracao3_metro";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (PlantaDaMetropole planta : r.metropolesPerto(x0, z0, x1, z1, 0)) {
			PlantaDoMetro metro = planta.metro();
			if (metro == null) {
				continue;
			}
			List<Metro3I.Peca> abrigo = Metro3I.abrigo(metro);
			if (!abrigo.isEmpty()) {
				Metro3I.Peca p = abrigo.get(0);
				Ruinas3.dentro(l, x0, z0, x1, z1, "abrigo_no_metro", p.x() + 0.5, p.z() + 0.5, "abrigo_" + abrigo.size(), 0);
			}
			for (Metro3I.Peca p : Metro3I.doMetro(metro, x0, z0, x1, z1)) {
				String qual = p.mobilia() != null ? p.mobilia().name() : "emprestado_" + p.emprestado();
				l.add(new Coisa("metro3i:" + qual, p.x() + 0.5, p.z() + 0.5, qual + ":v" + p.variante(), Povoados.mistura(qual.hashCode() * 31L + p.variante())));
			}
			for (Rua4A.NoMetro n : Rua4A.doMetro(metro, x0, z0, x1, z1)) {
				l.add(new Coisa("lixeira@" + n.onde(), n.x() + 0.5, n.z() + 0.5, "lixeira:v" + n.variante() + (n.parede() ? "_parede" : ""),
						Povoados.mistura(n.variante() * 31L + n.rumo())));
			}
			for (Interiores.Movel m : Emergencia4S.doMetro(metro, x0, z0, x1, z1)) {
				l.add(new Coisa("abrigo_de_mangueira", m.x() + 0.5, m.z() + 0.5, "abrigo:v" + m.variante(), Povoados.mistura(m.variante() * 31L + m.rumo())));
			}
			for (Rua4D.NoAcesso a : Rua4D.ambulantes(metro, planta.metropole().semente(), x0, z0, x1, z1)) {
				l.add(new Coisa("ambulante_no_acesso", a.x() + 0.5, a.z() + 0.5, "ambulante:v" + a.variante(), Povoados.mistura(a.variante() * 31L + a.rumo())));
			}
		}
		return l;
	}
}
