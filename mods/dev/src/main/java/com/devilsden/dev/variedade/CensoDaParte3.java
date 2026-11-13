package com.devilsden.dev.variedade;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Industria3I;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.InterioresDaBase;
import com.devilsden.decoracao.InterioresDaIndustria;
import com.devilsden.decoracao.Metro3I;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.dev.variedade.fontes.Decoracao3Dentro;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O CENSO DA PARTE 3 (a autoauditoria final da decoração parte 3, 13/11/2026): os lugares raros por dentro, que a caminhada quase não vê de
 * perto. A fonte conta o que fica a até VISTA_PERTO (64) do caminho, e a base, o distrito industrial e o metrô são raros e grandes: nas 60
 * caminhadas da amostra cheia, nenhuma base e nenhuma obra da indústria tinham o meio a até 64 do caminho (as fontes decoracao3_base e
 * decoracao3_industria saíram vazias). O censo conta o mundo inteiro dos dois sais, uma vez por lugar, pelas mesmas contas do mundo:
 * <ul>
 * <li>cada BASE (InterioresDaBase.daBase), cômodo a cômodo (os móveis da base saem na ordem dos cômodos: o ComodoDaBase.moveis diz quantos):
 * "amb:AMBIENTE" (o cômodo de 6 células ou mais, o denominador, como na decoracao3_dentro), "MOBILIA@AMBIENTE" (o cômodo com o bloco novo),
 * "fora:MOBILIA@AMBIENTE" (o bloco novo fora da lista dele: o Interiores.ONDE_DA_PARTE_3), "mesma:GRUPO@AMBIENTE" (o MESMA_COISA) e as cenas
 * da 2S ("base", "partida_as_pressas", "paiol_ARROMBADO/LACRADO/ENTERRADO");</li>
 * <li>cada OBRA da indústria (a entrada e cada lote), cômodo a cômodo (o InterioresDaIndustria.porDentro: as contas do noMundo e do
 * daParedeNoMundo no quadro local, com os cômodos e o ambiente de cada um): "amb:DEQUE.AMBIENTE" e "MOBILIA@DEQUE.AMBIENTE" (o saco só nos
 * galpões dos silos: o lugar é a obra e o cômodo), "obra:DEQUE" e as cenas da 3I ("turno_interrompido", "domino");</li>
 * <li>a peça da ficha que não é o cômodo: "por_peca:BELICHE@ALOJAMENTO" e "por_peca:BAU_DE_PE_DE_CAMA@ALOJAMENTO" (o Relatorio.POR_PECA);</li>
 * <li>cada METRÔ: "metro" e "abrigo_no_metro" (o abrigo da 3I).</li>
 * </ul>
 * Conta pura, a mesma em qualquer ordem.
 */
public final class CensoDaParte3 {
	/** As contagens (a chave, quantos lugares, cômodos ou obras). */
	public final Map<String, Integer> conta = new TreeMap<>();

	private void mais(String k) {
		this.conta.merge(k, 1, Integer::sum);
	}

	/** Quantos da chave (0 se nenhum). */
	public int de(String k) {
		return this.conta.getOrDefault(k, 0);
	}

	/** Conta as bases, as indústrias e os metrôs das metrópoles com o centro no retângulo. */
	public void mundo(Rodovias r, IndustriasDoMundo ind, int x0, int z0, int x1, int z1) {
		Povoados pv = r.povoados();
		for (int cx = Math.floorDiv(x0, Povoados.CELULA_METROPOLE); cx <= Math.floorDiv(x1, Povoados.CELULA_METROPOLE); cx++) {
			for (int cz = Math.floorDiv(z0, Povoados.CELULA_METROPOLE); cz <= Math.floorDiv(z1, Povoados.CELULA_METROPOLE); cz++) {
				Povoado m = pv.metropoleDaCelula(cx, cz);
				if (m == null || m.x() < x0 || m.x() > x1 || m.z() < z0 || m.z() > z1) {
					continue;
				}
				PlantaDaBase pb = r.bases().planta(m);
				if (pb != null) {
					this.base(pb);
				}
				if (ind != null) {
					PlantaDaIndustria d = ind.planta(m);
					if (d != null) {
						this.industria(d);
					}
				}
				PlantaDoMetro metro = r.plantaDaMetropole(m).metro();
				if (metro != null) {
					this.mais("metro");
					if (!Metro3I.abrigo(metro).isEmpty()) {
						this.mais("abrigo_no_metro");
					}
				}
			}
		}
	}

	/** A base, cômodo a cômodo. */
	void base(PlantaDaBase p) {
		InterioresDaBase.Mobiliada m = InterioresDaBase.daBase(p);
		this.mais("base");
		if (m.partida()) {
			this.mais("partida_as_pressas");
		}
		if (m.paiol() != null) {
			this.mais("paiol_" + m.paiol().name().toLowerCase(java.util.Locale.ROOT));
		}
		int ini = 0;
		for (InterioresDaBase.ComodoDaBase c : m.comodos()) {
			List<Interiores.Movel> ms = m.moveis().subList(ini, ini + c.moveis());
			ini += c.moveis();
			Ambiente a = c.ambiente();
			Set<Mobilia> presentes = EnumSet.noneOf(Mobilia.class);
			Set<Mobilia> novos = EnumSet.noneOf(Mobilia.class);
			for (Interiores.Movel mv : ms) {
				presentes.add(mv.mobilia());
				if (Decoracao3Dentro.DA_PARTE_3.contains(mv.mobilia())) {
					novos.add(mv.mobilia());
				}
			}
			for (Mobilia mo : novos) {
				Set<Ambiente> onde = Interiores.ONDE_DA_PARTE_3.get(mo);
				if (onde == null || !onde.contains(a)) {
					this.mais("fora:" + mo + "@" + a);
				}
			}
			for (Map.Entry<String, Set<Mobilia>> g : Decoracao3Dentro.MESMA_COISA.entrySet()) {
				int n = 0;
				for (Mobilia mo : g.getValue()) {
					n += presentes.contains(mo) ? 1 : 0;
				}
				if (n >= 2) {
					this.mais("mesma:" + g.getKey() + "@" + a);
				}
			}
			if (c.tamanho() < 6 || a == Ambiente.NENHUM) {
				continue;
			}
			this.mais("amb:" + a);
			for (Mobilia mo : novos) {
				this.mais(mo + "@" + a);
			}
			// o baú no pé da cama: a ficha (MI 5) mede pelo beliche ("30 a 50% deles"), não pelo alojamento
			if (a == Ambiente.ALOJAMENTO) {
				for (Interiores.Movel mv : ms) {
					if (mv.mobilia() == Mobilia.BELICHE) {
						this.mais("por_peca:BELICHE@ALOJAMENTO");
					} else if (mv.mobilia() == Mobilia.BAU_DE_PE_DE_CAMA) {
						this.mais("por_peca:BAU_DE_PE_DE_CAMA@ALOJAMENTO");
					}
				}
			}
		}
		if (ini != m.moveis().size()) {
			throw new IllegalStateException("os móveis da base não batem com os cômodos: " + ini + " de " + m.moveis().size());
		}
	}

	/** O distrito industrial: a entrada e cada lote. */
	void industria(PlantaDaIndustria d) {
		this.mais("distrito");
		int turno = Industria3I.loteDoTurno(d);
		this.obra(d.entrada(), InterioresDaIndustria.DeQue.ENTRADA, 0.6, false);
		for (int k = 0; k < d.lotes().size(); k++) {
			PlantaDaIndustria.LoteNoMundo lote = d.lotes().get(k);
			this.obra(lote.colocada(), InterioresDaIndustria.deQue(lote.tipo()), lote.estado(), k == turno);
		}
	}

	/**
	 * A obra, cômodo a cômodo (o InterioresDaIndustria.porDentro, no quadro local): o lugar é a obra e o ambiente do cômodo ("SILOS.GALPAO",
	 * "ENTRADA.VESTIARIO"), porque a peça da 3I e da 4A depende dos dois (o saco só nos galpões dos silos); o cômodo de 6 células ou mais.
	 */
	void obra(PlantaDaIndustria.Colocada c, InterioresDaIndustria.DeQue de, double estado, boolean turno) {
		if (c == null) {
			return;
		}
		InterioresDaIndustria.PorDentro d = InterioresDaIndustria.porDentro(c, de, estado, turno);
		List<Set<Mobilia>> porComodo = new java.util.ArrayList<>();
		for (int k = 0; k < d.comodos().size(); k++) {
			porComodo.add(EnumSet.noneOf(Mobilia.class));
		}
		boolean domino = false;
		for (Interiores.Movel m : d.moveis()) {
			int k = comodoDe(d.comodos(), m.x(), m.y(), m.z());
			if (k >= 0 && Decoracao3Dentro.DA_PARTE_3.contains(m.mobilia())) {
				porComodo.get(k).add(m.mobilia());
			}
			domino |= m.mobilia() == Mobilia.PRATELEIRA_PORTA_PALLET && (m.variante() == 6 || m.variante() == 7);
		}
		for (Industria3I.NaParede p : d.daParede()) {
			int k = comodoDe(d.comodos(), p.x(), p.y(), p.z());
			if (k < 0) {
				k = comodoDe(d.comodos(), p.x(), p.y() - 1, p.z());
			}
			if (k >= 0 && p.mobilia() != null && Decoracao3Dentro.DA_PARTE_3.contains(p.mobilia())) {
				porComodo.get(k).add(p.mobilia());
			}
		}
		this.mais("obra:" + de);
		for (int k = 0; k < d.comodos().size(); k++) {
			Ambiente a = d.ambientes()[k];
			if (d.comodos().get(k).tamanho() < 6 || a == Ambiente.NENHUM) {
				continue;
			}
			String lugar = de + "." + a;
			this.mais("amb:" + lugar);
			for (Mobilia m : porComodo.get(k)) {
				this.mais(m + "@" + lugar);
			}
		}
		if (turno) {
			this.mais("turno_interrompido");
		}
		if (domino) {
			this.mais("domino");
		}
	}

	/** O cômodo (o índice) da célula (x, y, z) no quadro local, ou -1. */
	static int comodoDe(List<com.devilsden.decoracao.Comodos.Comodo> cs, int x, int y, int z) {
		for (int k = 0; k < cs.size(); k++) {
			com.devilsden.decoracao.Comodos.Comodo c = cs.get(k);
			if (c.y == y && c.contem(x, z)) {
				return k;
			}
		}
		return -1;
	}
}
