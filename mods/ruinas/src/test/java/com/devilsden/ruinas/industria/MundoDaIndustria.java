package com.devilsden.ruinas.industria;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * O MUNDO DE TESTE DA INDÚSTRIA (M4A5): os povoados com os vulcões, a ferrovia, os aeroportos, as pistas de terra e as quedas de avião do
 * mesmo sal (como os do QuedasDoMundoTest), no chão de relevo (RelevoDeMentira, o calibrado pelo jogo), e os distritos (Industrias e
 * IndustriasDoMundo: sem os postos das rodovias; a altura da junção pelo chão cru).
 */
final class MundoDaIndustria {
	static final int LADO = 98304;

	final long sal;
	final Povoados povoados;
	final Ferrovias.Vulcoes vulcoes;
	final Ferrovias ferrovias;
	final Aeroportos aeroportos;
	final Greide greide;
	final Desgaste desgaste;
	final Pistas pistas;
	final QuedasDoMundo quedas;
	final Industrias industrias;
	final IndustriasDoMundo mundo;

	MundoDaIndustria(long sal) {
		this.sal = sal;
		this.povoados = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
		this.vulcoes = vulcoes(sal);
		this.ferrovias = new Ferrovias(this.povoados, RelevoDeMentira::chao, this.vulcoes);
		this.aeroportos = new Aeroportos(this.povoados, this.ferrovias, this.vulcoes);
		this.greide = new Greide(RelevoDeMentira::chao);
		this.desgaste = new Desgaste(this.povoados);
		this.pistas = new Pistas(this.povoados, this.ferrovias, this.aeroportos, this.vulcoes, RelevoDeMentira::chao);
		this.quedas = new QuedasDoMundo(this.povoados, this.ferrovias, this.aeroportos, this.vulcoes, this.greide, this.desgaste, this.pistas);
		this.industrias = new Industrias(this.povoados, this.ferrovias, this.aeroportos, this.vulcoes, RelevoDeMentira::chao, caixasDasPistas(this.pistas),
				caixasDasQuedas(this.quedas));
		this.mundo = new IndustriasDoMundo(this.industrias, t -> List.of(), a -> RelevoDeMentira.chao((int) Math.floor(a[2]), (int) Math.floor(a[3])));
	}

	static Ferrovias.Vulcoes vulcoes(long sal) {
		return (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
	}

	static Industrias.Caixas caixasDasPistas(Pistas pistas) {
		return (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (Pistas.Sitio s : pistas.sitiosPerto(x0, z0, x1, z1, folga)) {
				c.add(s.alcance());
			}
			return c;
		};
	}

	static Industrias.Caixas caixasDasQuedas(QuedasDoMundo quedas) {
		return (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (QuedasDoMundo.Queda q : quedas.perto(x0, z0, x1, z1, folga)) {
				c.add(q.caixa());
			}
			return c;
		};
	}

	/** As metrópoles da área de LADO × LADO. */
	List<Povoado> metropoles() {
		List<Povoado> m = new ArrayList<>();
		for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
				Povoado p = this.povoados.metropoleDaCelula(cx, cz);
				if (p != null) {
					m.add(p);
				}
			}
		}
		return m;
	}
}
