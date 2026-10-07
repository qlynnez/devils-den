package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntBinaryOperator;

import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * Um mundo de teste do M4A1b (conta pura, como o Rodovias faz no jogo, sem o Minecraft): os povoados com os vulcões (o sal
 * dos povoados sai do dos vulcões, como no FerroviasTest), a malha, o greide, o perfil dos trilhos (com as paradas) e as
 * plantas do terminal e das estações, cada uma feita uma vez. O chão é ondulado em duas escalas: a larga (o H dos pátios
 * varia) e a de ~60 blocos, de ±3 (alguns lotes não cabem, e a fila acaba ali); ou, com 'morros', também os morros de ±40.
 */
final class MundoDaFerrovia {
	/** Os estilos de uma vila de teste (os pesos de Estilo). */
	static final double[] PESOS = {0.35, 0.3, 0.2, 0.15};

	final long sal;
	final Povoados povoados;
	final Ferrovias ferrovias;
	final Greide greide;
	final PerfilDoTrilho perfil;
	private final java.util.Map<Long, PlantaDaMetropole> cidades = new java.util.HashMap<>();

	MundoDaFerrovia(long sal) {
		this(sal, MundoDaFerrovia::chao);
	}

	/** Com outro chão de mentira (o com morros, morros). */
	MundoDaFerrovia(long sal, IntBinaryOperator chao) {
		this.sal = sal;
		this.povoados = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
		this.ferrovias = new Ferrovias(this.povoados, chao, vulcoes(sal));
		this.greide = new Greide(chao::applyAsInt);
		this.perfil = new PerfilDoTrilho(this.greide, this.povoados, this.ferrovias);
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

	/** O chão de mentira: as ondas largas (o FerroviasTest) e a de ~60 blocos, de ±3. */
	static int chao(int x, int z) {
		return 64 + (int) Math.round(4 * Math.sin(x / 700.0) + 3 * Math.cos(z / 900.0) + 3 * Math.sin(x / 61.0 + 0.7) * Math.cos(z / 83.0));
	}

	/**
	 * O chão com MORROS (a revisão de 07/10/2026: num chão de ±40, a ponta do ramal que o perfil alcança fica longe da altura
	 * desejada, e a estação de testa ficava fora do trilho): o chão de sempre e as serras de ±40 ao longo de z, a ~1.250 blocos
	 * da crista ao vale (a vila no alto e a agulha do ramal embaixo, ou o contrário: 4 das 26 pontas de ramal ficam a 4 a 28
	 * blocos da altura desejada, medido em 07/10/2026; com morros mais curtos, nenhuma).
	 */
	static int morros(int x, int z) {
		return chao(x, z) + (int) Math.round(40 * Math.sin(x / 400.0 + 1.3));
	}

	/**
	 * O chão de RELEVO (07/10/2026, a terraplenagem do terminal): as oitavas, a rugosidade e os picos do RelevoDeMentira,
	 * calibrados pelo desvio do chão cru nos aeroportos do jogo e pelos terminais do jogo com a regra antiga. É o chão das medidas
	 * do terminal (o PlantaDoTerminalTest); o ondulado (chao) enganava: quase todo lote cabia no chão cru.
	 */
	static int relevo(int x, int z) {
		return RelevoDeMentira.chao(x, z);
	}

	/** As metrópoles dos quadrados de 0 a 'celulas' − 1. */
	List<Povoado> metropoles(int celulas) {
		List<Povoado> saida = new ArrayList<>();
		for (int cx = 0; cx < celulas; cx++) {
			for (int cz = 0; cz < celulas; cz++) {
				Povoado m = this.povoados.metropoleDaCelula(cx, cz);
				if (m != null) {
					saida.add(m);
				}
			}
		}
		return saida;
	}

	/** As vilas dos quadrados de vila de 0 a 'celulas' − 1. */
	List<Povoado> vilas(int celulas) {
		List<Povoado> saida = new ArrayList<>();
		for (int cx = 0; cx < celulas; cx++) {
			for (int cz = 0; cz < celulas; cz++) {
				Povoado v = this.povoados.noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA) {
					saida.add(v);
				}
			}
		}
		return saida;
	}

	/** A planta do terminal de m (como o Rodovias.plantaDoTerminal, com o nó E da planta da cidade), ou null. */
	PlantaDoTerminal terminal(Povoado m) {
		return this.terminal(m, PlantaDoTerminal.Regra.TERRAPLENAGEM);
	}

	/** A planta do terminal de m com a regra dada (a CHAO_CRU é a de antes da terraplenagem), ou null. */
	PlantaDoTerminal terminal(Povoado m, PlantaDoTerminal.Regra regra) {
		Terminais.Terminal t = this.ferrovias.terminal(m);
		if (t == null) {
			return null;
		}
		int[] e = t.pontaDaCruz();
		return PlantaDoTerminal.de(t, this.povoados, this.greide, this.cidade(m).esquina(e[0], e[1]), regra);
	}

	/** A planta da metrópole (como o Rodovias.plantaDaMetropole, sem o acesso do aeroporto: aqui não há aeroporto), guardada. */
	PlantaDaMetropole cidade(Povoado m) {
		return this.cidades.computeIfAbsent(m.semente(), chave -> {
			int r = m.raio() + 32;
			return PlantaDaMetropole.de(m, this.povoados, this.greide, this.povoados.trechosPerto(m.x() - r, m.z() - r, m.x() + r, m.z() + r, 0), PESOS);
		});
	}

	/** A planta da vila (como o Rodovias.planta). */
	PlantaDaVila vila(Povoado v) {
		int r = v.raio() + 32;
		List<Trecho> rodovias = this.povoados.trechosPerto(v.x() - r, v.z() - r, v.x() + r, v.z() + r, 0);
		return PlantaDaVila.de(v, this.povoados, this.greide, rodovias, PESOS);
	}

	/** A planta da estação da vila (como o Rodovias.plantaDaEstacao), ou null. */
	PlantaDaEstacao estacao(Povoado v) {
		Estacoes.Estacao e = this.ferrovias.estacoes().candidata(v);
		if (e == null) {
			return null;
		}
		int[] ponta = e.bloco(e.sE(), e.tE());
		Povoado noE = this.vila(v).esquina(ponta[0], ponta[1]);
		PlantaDaEstacao p = PlantaDaEstacao.de(e, this.povoados, this.greide, this.perfil, noE);
		return p.existe() ? p : null;
	}
}
