package com.devilsden.ruinas.presidio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * O MUNDO DE TESTE DOS PRESÍDIOS (16/10/2026): o Rodovias inteiro dos mundos de teste da indústria e das bases (os sais 11 e 22, no chão de
 * relevo, com os postos, as pistas de terra, as quedas, os distritos industriais e as bases militares) e o PresidiosDoMundo.de dele, como
 * no jogo. Guardado por sal (os testes dividem o mesmo; o 'novo' faz outro do zero, para as provas de ordem).
 */
final class MundoDoPresidio {
	static final int LADO = 98304;
	static final double[] PESOS = {25, 25, 25, 25};
	private static final Map<Long, MundoDoPresidio> GUARDADOS = new TreeMap<>();

	final long sal;
	final Rodovias rodovias;
	final PresidiosDoMundo mundo;
	final List<Povoado> metropoles = new ArrayList<>();

	private MundoDoPresidio(long sal, boolean semM4A3) {
		this.sal = sal;
		Povoados p = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
		Rodovias r = new Rodovias(p, RelevoDeMentira::chao, vulcoes(sal), (x, z) -> PESOS, false);
		this.rodovias = semM4A3 ? r.semM4A3() : r;
		this.mundo = PresidiosDoMundo.de(this.rodovias);
		for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null) {
					this.metropoles.add(m);
				}
			}
		}
	}

	static synchronized MundoDoPresidio de(long sal) {
		return GUARDADOS.computeIfAbsent(sal, s -> new MundoDoPresidio(s, false));
	}

	/** Um mundo do zero (as provas de ordem e do "resto igual"). */
	static MundoDoPresidio novo(long sal) {
		return new MundoDoPresidio(sal, false);
	}

	/** O mesmo mundo SEM o M4A3 (sem presídio nem bloqueio policial): a prova de que a cidade não mudou. */
	static MundoDoPresidio semM4A3(long sal) {
		return new MundoDoPresidio(sal, true);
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

	/** As plantas dos presídios do mundo (na ordem das metrópoles). */
	List<PlantaDoPresidio> plantas() {
		List<PlantaDoPresidio> l = new ArrayList<>();
		for (Povoado m : this.metropoles) {
			PlantaDoPresidio p = this.mundo.planta(m);
			if (p != null) {
				l.add(p);
			}
		}
		return l;
	}
}
