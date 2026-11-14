package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.decoracao.Rua3I;
import com.devilsden.decoracao.Rua4D;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.PostosDeSaude;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A FONTE "decoracao3_rua" (a autoauditoria final da decoração parte 3, 13/11/2026): o que a decoração põe na rua fora dos prédios, pelas
 * contas do mundo:
 * <ul>
 * <li>"rua3i:MOBILIA:APOIO": o da rua da 3I chunk a chunk (Rua3I.daRua: o lixo acumulado do abrigo, a folha presa no vidro e no poste, os
 * móveis da barricada, os jornais da banca aberta, a lixeira de aro do ponto da avenida da 4A);</li>
 * <li>"rua4d:DE:MOBILIA": os miúdos da 4D (Rua4D.miudos, uma conta por cidade: a vala, o tapume, a caçamba de entulho e o bota-fora grande);</li>
 * <li>"bota_fora_grande": a cena do corte 10 da 4D, uma por lote vazio que a tem (o lugar: o meio do lote). Com o "bota_fora_da_calcada" da
 * decoracao3_dentro (a 3I), é a mesma cena (a RU 12): o λ conta junto, até 0,5 por caminhada com a folga da amostra (o Relatorio.comFolga:
 * 0,774 nas 60 caminhadas) e na catraca do medido (o Relatorio.BOTA_FORA_POR_CAMINHADA).</li>
 * </ul>
 */
public final class Decoracao3Rua implements Fonte {
	private static final PorChunk DA_CIDADE = new PorChunk(48);

	@Override
	public String nome() {
		return "decoracao3_rua";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
			for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
				for (Rua3I.Item it : Rua3I.daRua(r, cx << 4, cz << 4)) {
					if (it.x() >= x0 && it.x() <= x1 && it.z() >= z0 && it.z() <= z1) {
						String familia = "rua3i:" + it.mobilia() + ":" + it.apoio();
						l.add(new Coisa(familia, it.x() + 0.5, it.z() + 0.5, it.mobilia() + ":v" + it.variante(),
								Povoados.mistura(it.mobilia().ordinal() * 31L + it.variante() * 7L + it.rumo())));
					}
				}
			}
		}
		for (Planta pl : r.plantasPerto(x0, z0, x1, z1)) {
			Povoado c = pl instanceof PlantaDaVila v ? v.vila() : pl instanceof PlantaDaMetropole m ? m.metropole() : null;
			if (c != null) {
				l.addAll(DA_CIDADE.no(r, c.semente(), x0, z0, x1, z1, () -> daCidade(r, c)));
			}
		}
		return l;
	}

	/** Os miúdos da 4D na cidade inteira e as cenas do bota-fora grande (uma por lote vazio). */
	static List<Coisa> daCidade(Rodovias r, Povoado c) {
		List<Coisa> l = new ArrayList<>();
		int raio = c.raio() + 96;
		List<Rua4D.Miudo> ms = Rua4D.miudos(r, c, c.x() - raio, c.z() - raio, c.x() + raio, c.z() + raio);
		List<PostosDeSaude.LoteVazio> lotes = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).lotesVazios() : r.planta(c).lotesVazios();
		for (Rua4D.Miudo m : ms) {
			l.add(new Coisa("rua4d:" + m.de() + ":" + m.mobilia(), m.x() + 0.5, m.z() + 0.5, m.mobilia() + ":v" + m.variante(),
					Povoados.mistura(m.mobilia().ordinal() * 31L + m.variante() * 7L + m.rumo())));
		}
		for (PostosDeSaude.LoteVazio lote : lotes) {
			int n = 0;
			for (Rua4D.Miudo m : ms) {
				if ("bota_fora".equals(m.de()) && m.x() >= lote.x0() && m.x() <= lote.x1() && m.z() >= lote.z0() && m.z() <= lote.z1()) {
					n++;
				}
			}
			if (n > 0) {
				l.add(new Coisa("bota_fora_grande", (lote.x0() + lote.x1()) / 2.0 + 0.5, (lote.z0() + lote.z1()) / 2.0 + 0.5, "bota_fora_" + n, lote.semente()));
			}
		}
		return l;
	}
}
