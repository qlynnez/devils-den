package com.devilsden.decoracao;

import java.util.List;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Obras4R;
import com.devilsden.ruinas.cidade.PostosDeSaude;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * O GANCHO MÍNIMO da frente 4R na decoração (a decoração parte 3, a onda 4, 06/11/2026; a 4R é das Ruínas: aqui só o que a linha pede para a
 * cara nascer, e nenhum móvel): a GARAGEM da casa (o cômodo de dentro da garagem que as Ruínas desenham: Obras4R.garagem) e as salas do
 * POSTO DE SAÚDE (PostosDeSaude.salas). O cômodo ganha a zona (a cara), e o Interiores.ambientes a respeita; as caras nascem vazias (a 4D e
 * a 4S as mobíliam; o consultório do posto é o CONSULTORIO da 2S, que já tem a receita). Fora da 4R (a RegraDa4R de antes), as Ruínas não
 * desenham nem a garagem nem o posto, e nada daqui acontece.
 */
final class Comodos4R {
	private Comodos4R() {
	}

	/** Marca a zona dos cômodos da garagem da casa e das salas do posto (pela primeira célula de cada um, no y 1). */
	static void marcar(Predio p, Volume v, List<Comodo> comodos) {
		if (p.tipo() == Predio.Tipo.CASA) {
			int[] g = Obras4R.garagemNoVolume(p, v);
			if (g == null) {
				return;
			}
			for (Comodo c : comodos) {
				int i = c.celulas[0];
				int x = i % c.largura;
				int z = i / c.largura;
				if (c.y == 1 && c.zona == null && x >= g[0] && x <= g[2] && z >= g[1] && z <= g[3]) {
					c.zona = Ambiente.GARAGEM;
				}
			}
		} else if (p.tipo() == Predio.Tipo.POSTO_DE_SAUDE) {
			for (Comodo c : comodos) {
				if (c.y != 1 || c.zona != null) {
					continue;
				}
				int i = c.celulas[0];
				c.zona = Ambiente.valueOf(PostosDeSaude.caraEm(p, i % c.largura, i / c.largura).name());
			}
		}
	}

	/** O cômodo tem a zona da 4R (a garagem; a sala do posto, o consultório também)? */
	static boolean daZona(Predio p, Comodo c) {
		return c.zona != null && (c.zona.da4R() || p.tipo() == Predio.Tipo.POSTO_DE_SAUDE && c.zona == Ambiente.CONSULTORIO);
	}
}
