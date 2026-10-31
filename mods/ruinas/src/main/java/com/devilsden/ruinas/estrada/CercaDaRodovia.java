package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.BlocosDaCerca;
import com.devilsden.ruinas.bloco.FiosBlockEntity;
import com.devilsden.ruinas.bloco.PecaComForma;
import com.devilsden.ruinas.bloco.PecaComVariante;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.industria.RegraDa3O;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A CERCA DE ARAME FARPADO E A PORTEIRA DA RODOVIA (a decoração parte 3, a frente 3O, 31/10/2026; a ficha LA 18; a lista 3.17; tudo proposta do
 * agente): uma obra LINEAR no molde da RedeDaRodovia (os pedaços pela conta do trecho, o lado, o sorteio próprio: os canais 2300 a 2315).
 * <ul>
 * <li>OS PEDAÇOS: só no meio da rodovia, fora das zonas das cidades (as da rede: a vila até o raio + 200 a 700, a metrópole + 500 a 1.400, e
 * mais 40), em pedaços de 300 a 900; 30% com cerca, de um lado (10% dos dois); cada pedaço com a distância ao eixo (13,5 a 17,5: fora do talude
 * da pista), 3 ou 4 fios, o tom do mourão (o eucalipto cinza 75%, o tratado escuro) e o estado em trechos de 50 a 100: INTEIRA 55%,
 * ARREBENTADA 22% (vãos com um ou dois fios partidos pendurados), CAÍDA 10% (os mourões deitados, o arame no chão) e SÓ OS MOURÕES 13%.</li>
 * <li>OS MOURÕES a cada 3 ao longo do eixo (a 13,5 a 17,5 dele, para o lado do pedaço), o pé e o alto de eucalipto; 3% faltam, 3% são tocos e
 * 4% tombando. O ARAME é desenhado no cliente (o FiosRenderer, o material ARAME: o fio enferrujado com as farpas), guardado no mourão de cá
 * de cada vão (o block entity dos fios), até o mourão de lá: o que falta deixa o arame pendurado. Sem fio no vão que sobe ou desce mais
 * de 2.</li>
 * <li>A PORTEIRA a cada 600 a 1.500 blocos de cerca (λ ~1 por caminhada de 10 km), onde a cerca corre perto de um eixo do mundo (o vão de 4
 * no chão plano): os dois mourões grossos e a folha de tábua com a diagonal FECHADA (40%), ABERTA para fora (30%), CAÍDA no chão (20%) ou
 * SÓ OS BATENTES (10%); a ESTRADA DE TERRA que entra de 20 a 80 no ermo e some (a terra grossa cada vez mais rala) e a ligação até o talude
 * da pista; em 20%, o ESTRADO DO LEITE do lado da pista (o tablado de 1 × 2 com 1 a 3 latões vazios e amassados).</li>
 * </ul>
 * A RECUSA (recusado: a mesma conta no teste e no mundo): o mourão e a porteira fogem das outras vias (as rodovias, as ruas e o trilho, a
 * 14 do eixo), dos sítios (o distrito, a base e os bloqueios, o presídio, o aterro, a subestação, a linha, a mina, a queda do helicóptero,
 * o chão da metrópole) e dos prédios (os postos e as ruínas da beira, a 3). No mundo, o mourão só nasce no chão natural (o topo na altura
 * do chão cru e o ar em cima: a cratera, o lago e o tronco o recusam). Na RegraDa3O de antes, nada. O 3R (a borracharia de estrada) lê
 * os pedaços pelo contrato ocupa.
 */
public final class CercaDaRodovia {
	public enum Estado { INTEIRA, ARREBENTADA, CAIDA, SO_MOUROES }

	public enum EstadoDaPorteira { FECHADA, ABERTA, CAIDA, SO_BATENTES }

	static final long C_PEDACO = 2300;
	static final long C_TEM = 2301;
	static final long C_LADO = 2302;
	static final long C_DOIS_LADOS = 2303;
	static final long C_DISTANCIA = 2304;
	static final long C_FIOS = 2305;
	static final long C_TOM = 2306;
	static final long C_ESTADO = 2307;
	static final long C_TRECHO_DO_ESTADO = 2308;
	static final long C_MOURAO = 2309;
	static final long C_PORTEIRA = 2310;
	static final long C_PORTEIRA_ESTADO = 2311;
	static final long C_ESTRADO = 2312;
	static final long C_CAMINHO = 2313;
	static final long C_ARREBENTADO = 2314;
	static final long C_LATOES = 2315;
	/** Todos os canais da cerca (o CercaDaRodoviaTest confere: nenhum se repete, nenhum é da rede). */
	public static final long[] CANAIS = {C_PEDACO, C_TEM, C_LADO, C_DOIS_LADOS, C_DISTANCIA, C_FIOS, C_TOM, C_ESTADO, C_TRECHO_DO_ESTADO, C_MOURAO,
			C_PORTEIRA, C_PORTEIRA_ESTADO, C_ESTRADO, C_CAMINHO, C_ARREBENTADO, C_LATOES};

	/** A chance de um pedaço do meio ter a cerca (a ficha: ~30% dos km entre as cidades) e a de ela ter os dois lados. */
	public static final double CHANCE = 0.30;
	public static final double DOIS_LADOS = 0.10;
	/** O passo dos mourões ao longo do eixo. */
	public static final double PASSO = 3;
	/**
	 * A distância entre as TENTATIVAS de porteira, em blocos de cerca (de PORTEIRA_MENOR a PORTEIRA_MENOR + PORTEIRA_MAIS): a ficha pede uma
	 * a cada 600 a 1.500 blocos de cerca ACEITAS; o chão plano e o eixo recusam perto de metade (o Frente3OTest mede a distância das aceitas).
	 */
	static final double PORTEIRA_MENOR = 400;
	static final double PORTEIRA_MAIS = 600;
	/** A distância mínima das outras vias (do eixo delas) e da própria (o talude da pista termina em 12,5). */
	static final double LONGE_DAS_VIAS = 14;
	/** As alturas dos fios acima do chão (3 ou 4 fios). */
	static final double[] TRES = {0.40, 0.80, 1.20};
	static final double[] QUATRO = {0.30, 0.60, 0.90, 1.20};

	/** Um pedaço com a cerca: de s0 a s1, o lado (+1 ou −1, o da normal), a distância ao eixo, os fios, o tom do mourão e o índice (o dado). */
	public record Pedaco(double s0, double s1, int lado, double distancia, int fios, int tom, int indice) {
		public boolean tem(double s) {
			return s >= this.s0 && s <= this.s1;
		}
	}

	/** A porteira: o pedaço, a estação, o mourão grosso A (o da dobradiça) e o eixo do vão (0 o x, 1 o z) com o sentido de A para B, o rumo para
	 * fora da rodovia, o estado, o estrado, o comprimento da estrada de terra e os latões. */
	public record Porteira(Pedaco pedaco, double s, int ax, int az, int eixo, int sentido, int paraFora, EstadoDaPorteira estado, boolean estrado,
			int caminho, int latoes) {
		/** A célula i do vão (0 é A, 1 a 4 a folha, 5 é B). */
		public int[] celula(int i) {
			return this.eixo == 0 ? new int[] {this.ax + this.sentido * i, this.az} : new int[] {this.ax, this.az + this.sentido * i};
		}
	}

	/** O mourão da conta: a coluna, a estação, o pedaço, o estado do trecho, a forma (0 de pé, 2 deitado, 3 toco, 6 tombando) e o rumo. */
	public record Mourao(int x, int z, double s, long k, Pedaco pedaco, Estado estado, int forma, int rumo) {
		public boolean dePe() {
			return this.forma == 0;
		}
	}

	/** O plano de um trecho: os pedaços e as porteiras. */
	public record Plano(List<Pedaco> pedacos, List<Porteira> porteiras) {
	}

	static final Plano VAZIO = new Plano(List.of(), List.of());

	private CercaDaRodovia() {
	}

	// ============================================================================================ a conta
	/** O plano da cerca do trecho (guardado por mundo); vazio na rua, no trilho e na regra de antes. */
	public static Plano plano(Rodovias r, Trecho t) {
		if (!RegraDa3O.ativa() || t.rua() || t.ferrovia()) {
			return VAZIO;
		}
		Guardados g = r.sitioDaVariacao(Guardados.class, x -> new Guardados());
		synchronized (g.planos) {
			Plano p = g.planos.get(t.semente());
			if (p != null) {
				return p;
			}
		}
		Plano p = calcular(t, r.desgaste(), r.greide());
		synchronized (g.planos) {
			g.planos.put(t.semente(), p);
		}
		return p;
	}

	/** Os planos guardados de um mundo (os mais recentes). */
	static final class Guardados {
		final Map<Long, Plano> planos = new LinkedHashMap<>(256, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, Plano> mais) {
				return this.size() > 2048;
			}
		};
	}

	/** O plano pela conta (sem guardar). */
	public static Plano calcular(Trecho t, Desgaste d, Greide g) {
		double l = t.comprimento();
		long s = t.semente();
		double inicio = RedeDaRodovia.zona(t.a(), d.dado(s, 0, RedeDaRodovia.C_PONTA_A)) + 40;
		double fim = l - RedeDaRodovia.zona(t.b(), d.dado(s, 0, RedeDaRodovia.C_PONTA_B)) - 40;
		if (fim - inicio < 300) {
			return VAZIO;
		}
		List<Pedaco> pedacos = new ArrayList<>();
		double s0 = inicio;
		for (int i = 1; s0 < fim - 1e-9; i++) {
			double s1 = s0 + 300 + 600 * d.dado(s, i, C_PEDACO);
			if (s1 > fim - 300) {
				s1 = fim;
			}
			if (d.dado(s, i, C_TEM) < CHANCE) {
				int lado = d.dado(s, i, C_LADO) < 0.5 ? 1 : -1;
				pedacos.add(new Pedaco(s0, s1, lado, 13.5 + 4 * d.dado(s, i, C_DISTANCIA), d.dado(s, i, C_FIOS) < 0.4 ? 3 : 4,
						d.dado(s, i, C_TOM) < 0.75 ? 0 : 1, i));
				if (d.dado(s, i, C_DOIS_LADOS) < DOIS_LADOS) {
					pedacos.add(new Pedaco(s0, s1, -lado, 13.5 + 4 * d.dado(s, i + 1000, C_DISTANCIA), d.dado(s, i + 1000, C_FIOS) < 0.4 ? 3 : 4,
							d.dado(s, i + 1000, C_TOM) < 0.75 ? 0 : 1, i + 1000));
				}
			}
			s0 = s1;
		}
		// as porteiras: ao longo da cerca de cada lado, a cada 600 a 1.500 blocos dela, onde a linha corre perto de um eixo do mundo
		List<Porteira> porteiras = new ArrayList<>();
		for (int lado : new int[] {1, -1}) {
			int n = 0;
			// a cerca andada desde a última porteira (ou do começo) e a próxima distância sorteada; tenta a cada 6 blocos, onde ela couber
			double proxima = PORTEIRA_MENOR * 0.5 + PORTEIRA_MAIS * d.dado(s, lado + 7, C_PORTEIRA);
			double andado = 0;
			for (Pedaco p : pedacos) {
				if (p.lado() != lado) {
					continue;
				}
				for (double sp = p.s0() + 20; sp < p.s1() - 20; sp += 3) {
					andado += 3;
					if (andado < proxima) {
						continue;
					}
					Porteira g0 = porteiraEm(t, d, g, p, sp, n);
					if (g0 != null) {
						porteiras.add(g0);
						n++;
						proxima = PORTEIRA_MENOR + PORTEIRA_MAIS * d.dado(s, lado * 100 + n, C_PORTEIRA);
						andado = 0;
						sp += 20;
					}
				}
			}
		}
		return new Plano(List.copyOf(pedacos), List.copyOf(porteiras));
	}

	/** A porteira na estação sp do pedaço, se a linha corre ali a até 20 graus de um eixo do mundo e o chão cru do vão é plano; senão null. */
	static Porteira porteiraEm(Trecho t, Desgaste d, Greide g, Pedaco p, double sp, int n) {
		double[] dir = Povoados.direcaoNaEstacao(t, sp);
		double cos = Math.cos(Math.toRadians(35));
		int eixo;
		if (Math.abs(dir[0]) >= cos) {
			eixo = 0;
		} else if (Math.abs(dir[1]) >= cos) {
			eixo = 1;
		} else {
			return null;
		}
		double[] q = ponto(t, sp, p);
		int sentido = (eixo == 0 ? dir[0] : dir[1]) > 0 ? 1 : -1;
		int ax = (int) Math.floor(q[0]) - (eixo == 0 ? 3 * sentido : 0);
		int az = (int) Math.floor(q[1]) - (eixo == 1 ? 3 * sentido : 0);
		// o chão cru das 6 células do vão: plano (até 1 de diferença)
		int min = Integer.MAX_VALUE;
		int max = Integer.MIN_VALUE;
		for (int i = 0; i <= 5; i++) {
			int x = eixo == 0 ? ax + sentido * i : ax;
			int z = eixo == 1 ? az + sentido * i : az;
			int y = g.chaoEm(x, z);
			min = Math.min(min, y);
			max = Math.max(max, y);
		}
		if (max - min > 2) {
			return null;
		}
		long s = t.semente();
		// o rumo para fora da rodovia: a normal do lado do pedaço
		double nx = -dir[1] * p.lado();
		double nz = dir[0] * p.lado();
		int paraFora = Math.abs(nx) > Math.abs(nz) ? (nx > 0 ? 1 : 3) : (nz > 0 ? 2 : 0);
		double e = d.dado(s, p.indice() * 64L + n, C_PORTEIRA_ESTADO);
		EstadoDaPorteira estado = e < 0.4 ? EstadoDaPorteira.FECHADA : e < 0.7 ? EstadoDaPorteira.ABERTA : e < 0.9 ? EstadoDaPorteira.CAIDA
				: EstadoDaPorteira.SO_BATENTES;
		boolean estrado = d.dado(s, p.indice() * 64L + n, C_ESTRADO) < 0.2;
		int caminho = 20 + (int) (61 * d.dado(s, p.indice() * 64L + n, C_CAMINHO));
		int latoes = 1 + (int) (3 * d.dado(s, p.indice() * 64L + n, C_LATOES));
		return new Porteira(p, sp, ax, az, eixo, sentido, paraFora, estado, estrado, caminho, latoes);
	}

	/** O ponto da linha da cerca do pedaço na estação s: o eixo mais a normal × o lado × a distância. */
	static double[] ponto(Trecho t, double s, Pedaco p) {
		double[] c = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		return new double[] {c[0] - dir[1] * p.lado() * p.distancia(), c[1] + dir[0] * p.lado() * p.distancia()};
	}

	/** O estado do trecho do pedaço na estação s (os trechos de 50 a 100 de cada pedaço, o dado pelo índice). */
	public static Estado estado(Trecho t, Desgaste d, Pedaco p, double s) {
		long ts = t.semente();
		double tamanho = 50 + 50 * d.dado(ts, p.indice(), C_TRECHO_DO_ESTADO);
		int j = (int) Math.floor((s - p.s0()) / tamanho);
		double u = d.dado(ts, p.indice() * 4096L + j, C_ESTADO);
		return u < 0.55 ? Estado.INTEIRA : u < 0.77 ? Estado.ARREBENTADA : u < 0.87 ? Estado.CAIDA : Estado.SO_MOUROES;
	}

	/** O mourão k do pedaço (a estação 3k), ou null se ele falta (3%) ou cai no vão de uma porteira. */
	public static Mourao mourao(Trecho t, Desgaste d, Plano plano, Pedaco p, long k) {
		double s = k * PASSO;
		if (!p.tem(s)) {
			return null;
		}
		for (Porteira g : plano.porteiras()) {
			if (g.pedaco() == p && Math.abs(g.s() - s) < 4.5) {
				return null;
			}
		}
		long ts = t.semente();
		double u = d.dado(ts, k * 2 + (p.lado() > 0 ? 0 : 1), C_MOURAO);
		Estado e = estado(t, d, p, s);
		if (u < 0.03) {
			return null;
		}
		double[] q = ponto(t, s, p);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		int ao = Math.abs(dir[0]) >= Math.abs(dir[1]) ? (dir[0] > 0 ? 1 : 3) : (dir[1] > 0 ? 2 : 0);
		int forma;
		int rumo = 0;
		if (e == Estado.CAIDA) {
			// deitado ao longo da linha (o modelo deitado corre em x com a frente para o norte); 20% ficam de toco
			forma = u < 0.23 ? 3 : 2;
			rumo = ao == 1 || ao == 3 ? 0 : 1;
		} else {
			forma = u < 0.06 ? 3 : u < 0.10 ? 6 : 0;
			if (forma == 6) {
				// tombando para fora da rodovia (o modelo inclina para o norte: a frente para fora)
				double nx = -dir[1] * p.lado();
				double nz = dir[0] * p.lado();
				rumo = Math.abs(nx) > Math.abs(nz) ? (nx > 0 ? 1 : 3) : (nz > 0 ? 2 : 0);
			}
		}
		return new Mourao((int) Math.floor(q[0]), (int) Math.floor(q[1]), s, k, p, e, forma, rumo);
	}

	/**
	 * O vão do mourão m até o seguinte (n): os fios de arame do pé de cá ao de lá, nas alturas do pedaço, no chão cru de cada um (o mesmo
	 * no teste e no mundo); o vão que sobe ou desce mais de 2 não tem fio; a ARREBENTADA tem em 30% dos vãos um ou dois fios partidos (as
	 * pontas penduradas dos dois lados); a CAÍDA, o arame no chão (dois fios emaranhados).
	 */
	public static List<FichaDosFios.Fio> fios(Trecho t, Desgaste d, Greide g, Mourao m, Mourao n) {
		List<FichaDosFios.Fio> fios = new ArrayList<>();
		if (n == null || m.estado() == Estado.SO_MOUROES) {
			return fios;
		}
		int ya = g.chaoEm(m.x(), m.z());
		int yb = g.chaoEm(n.x(), n.z());
		if (Math.abs(ya - yb) > 2) {
			return fios;
		}
		long ts = t.semente();
		if (m.estado() == Estado.CAIDA) {
			for (int i = 0; i < 2; i++) {
				double o = 0.18 + 0.2 * i;
				fios.addAll(FichaDosFios.noChao(List.of(new double[] {m.x() + 0.5, ya + 1.04, m.z() + o}, new double[] {(m.x() + n.x()) / 2.0 + 0.5 + o,
						(ya + yb) / 2.0 + 1.04, (m.z() + n.z()) / 2.0 + 0.7}, new double[] {n.x() + 0.5, yb + 1.04, n.z() + 0.5 - o}),
						FichaDosFios.Material.ARAME));
			}
			return fios;
		}
		if (!m.dePe() || !n.dePe() && n.forma() != 6) {
			return fios;
		}
		double[] alturas = m.pedaco().fios() == 3 ? TRES : QUATRO;
		boolean desbotado = d.dado(ts, m.pedaco().indice(), C_TOM) > 0.5;
		double partido = m.estado() == Estado.ARREBENTADA ? d.dado(ts, m.k(), C_ARREBENTADO) : 1;
		int partidos = partido < 0.15 ? 2 : partido < 0.30 ? 1 : 0;
		double vao = Math.hypot(n.x() - m.x(), n.z() - m.z());
		for (int i = 0; i < alturas.length; i++) {
			double[] a = {m.x() + 0.5, ya + 1 + alturas[i], m.z() + 0.5};
			double[] b = {n.x() + 0.5, yb + 1 + alturas[i], n.z() + 0.5};
			if (i >= alturas.length - partidos) {
				// o fio partido: as duas pontas penduradas, cada uma do seu mourão
				double u = d.dado(ts, m.k() * 8 + i, C_ARREBENTADO);
				fios.add(FichaDosFios.queda(a, b[0] - a[0], b[2] - a[2], Math.min(alturas[i], 0.5 + 0.6 * u), FichaDosFios.Material.ARAME, desbotado, u));
				fios.add(FichaDosFios.queda(b, a[0] - b[0], a[2] - b[2], Math.min(alturas[i], 0.4 + 0.6 * (1 - u)), FichaDosFios.Material.ARAME, desbotado,
						1 - u));
				continue;
			}
			fios.add(new FichaDosFios.Fio(a[0], a[1], a[2], b[0], b[1], b[2], 0.02 * vao, 0, 1, 0, FichaDosFios.GROSSURA_DO_ARAME, true, n.x(), yb + 1,
					n.z(), FichaDosFios.estilo(FichaDosFios.Material.ARAME, desbotado, FichaDosFios.Enfeite.NENHUM, 0, true, 0)));
		}
		return fios;
	}

	// ============================================================================================ a recusa
	/** O que recusa a cerca num chunk (a conta pura, a mesma no teste e no mundo): as vias perto, os prédios perto e os sítios. */
	public record Recusas(List<Trecho> vias, List<Predio> predios, boolean sitios, Rodovias r) {
		/** A coluna (x, z) é recusada para uma peça da cerca do trecho t? */
		public boolean recusa(Trecho t, int x, int z) {
			for (Trecho v : this.vias) {
				int[] ind = Povoados.indicesPerto(v, x, z, x, z, LONGE_DAS_VIAS + 4);
				if (ind == null) {
					continue;
				}
				Povoados.Posicao pos = Povoados.posicao(v, x + 0.5, z + 0.5, ind[0], ind[1]);
				if (pos != null && Math.abs(pos.lado()) < (v == t ? 13 : LONGE_DAS_VIAS)) {
					return true;
				}
			}
			for (Predio p : this.predios) {
				if (p.encosta(x, z, x, z, 3)) {
					return true;
				}
			}
			return this.sitios && CercaDaRodovia.sitios(this.r, x - 1, z - 1, x + 1, z + 1);
		}
	}

	/** As recusas de uma caixa (o chunk e a folga): as vias e os prédios perto dela e se algum sítio encosta. */
	public static Recusas recusas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Trecho> vias = r.trechosPerto(x0 - 20, z0 - 20, x1 + 20, z1 + 20);
		List<Predio> predios = new ArrayList<>();
		for (Planta p : r.plantasPerto(x0, z0, x1, z1)) {
			for (Predio q : p.predios()) {
				if (q.encosta(x0, z0, x1, z1, 4)) {
					predios.add(q);
				}
			}
		}
		return new Recusas(vias, predios, sitios(r, x0 - 2, z0 - 2, x1 + 2, z1 + 2), r);
	}

	/** Algum sítio encosta no retângulo (o chão da metrópole, o distrito, a base e os bloqueios, o presídio, o aterro, a subestação, a linha,
	 * a mina, a queda do helicóptero)? */
	static boolean sitios(Rodovias r, int x0, int z0, int x1, int z1) {
		if (r.chaoDeMetropoleEncosta(x0, z0, x1, z1) || com.devilsden.ruinas.industria.IndustriasDoMundo.de(r, r.vulcoes()).reservado(x0, z0, x1, z1)
				|| com.devilsden.ruinas.militar.BasesDoMundo.de(r).reservado(x0, z0, x1, z1) || r.presidios().reservado(x0, z0, x1, z1)
				|| com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.de(r).reservado(x0, z0, x1, z1)
				|| com.devilsden.ruinas.energia.SubestacoesDoMundo.de(r).reservado(x0, z0, x1, z1)
				|| com.devilsden.ruinas.energia.LinhasDoMundo.de(r).reservado(x0, z0, x1, z1)
				|| com.devilsden.ruinas.mineradora.MineradorasDoMundo.de(r).reservado(x0, z0, x1, z1)
				|| com.devilsden.ruinas.militar.QuedasDeHelicoptero.de(r).reservado(x0, z0, x1, z1)) {
			return true;
		}
		for (com.devilsden.ruinas.militar.BloqueiosMilitares.Bloqueio b : com.devilsden.ruinas.militar.BasesDoMundo.de(r).bloqueiosPerto(x0, z0, x1, z1, 0)) {
			int[] c = b.caixa();
			if (c[0] <= x1 && c[2] >= x0 && c[1] <= z1 && c[3] >= z0) {
				return true;
			}
		}
		return false;
	}

	/** O contrato do 3R (a borracharia de estrada): o lado do trecho de s0 a s1 tem a cerca? */
	public static boolean ocupa(Rodovias r, Trecho t, double s0, double s1, int lado) {
		for (Pedaco p : plano(r, t).pedacos()) {
			if (p.lado() == lado && p.s0() <= s1 && p.s1() >= s0) {
				return true;
			}
		}
		return false;
	}

	// ============================================================================================ no mundo
	/** A cerca e as porteiras neste chunk (o gancho da Estrada, depois dos postes); diz se mexeu. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias r) {
		if (!RegraDa3O.ativa()) {
			return false;
		}
		List<Trecho> perto = new ArrayList<>();
		for (Trecho t : r.trechosPerto(x0 - 100, z0 - 100, x0 + 115, z0 + 115)) {
			if (!t.rua() && !t.ferrovia() && !plano(r, t).pedacos().isEmpty()) {
				perto.add(t);
			}
		}
		if (perto.isEmpty()) {
			return false;
		}
		Recusas recusas = null;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		Desgaste d = r.desgaste();
		Greide g = r.greide();
		boolean fez = false;
		for (Trecho t : perto) {
			Plano plano = plano(r, t);
			int[] ind = Povoados.indicesPerto(t, x0, z0, x0 + 15, z0 + 15, 22);
			if (ind != null) {
				double sa = t.s()[ind[0]] - 6;
				double sb = t.s()[ind[1]] + 6;
				for (Pedaco p : plano.pedacos()) {
					if (p.s1() < sa || p.s0() > sb) {
						continue;
					}
					for (long k = (long) Math.ceil(Math.max(sa, p.s0()) / PASSO); k * PASSO <= Math.min(sb, p.s1()); k++) {
						Mourao m = mourao(t, d, plano, p, k);
						if (m == null || m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15) {
							continue;
						}
						if (recusas == null) {
							recusas = recusas(r, x0, z0, x0 + 15, z0 + 15);
						}
						if (recusas.recusa(t, m.x(), m.z())) {
							continue;
						}
						fez |= porMourao(level, pos, t, d, g, plano, m, recusas);
					}
				}
			}
			for (Porteira q : plano.porteiras()) {
				int[] a = q.celula(0);
				if (Math.abs(a[0] - (x0 + 8)) > 100 || Math.abs(a[1] - (z0 + 8)) > 100) {
					continue;
				}
				fez |= porPorteira(level, pos, r, t, g, q, x0, z0);
			}
		}
		return fez;
	}

	/** O chão natural da coluna no mundo: o topo firme (sem folha, tronco, planta) na altura do chão cru e o ar (ou a planta) em cima? */
	static boolean chaoNatural(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int cru) {
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
		while (y > cru + 1) {
			BlockState s = level.getBlockState(pos.set(x, y, z));
			if (!s.isAir() && !s.is(BlockTags.LEAVES) && !s.canBeReplaced()) {
				return false;
			}
			y--;
		}
		BlockState topo = level.getBlockState(pos.set(x, cru, z));
		BlockState em = level.getBlockState(pos.set(x, cru + 1, z));
		return topo.isFaceSturdy(level, pos.set(x, cru, z), Direction.UP) && !topo.is(BlockTags.LOGS) && !topo.is(BlockTags.LEAVES)
				&& topo.getFluidState().isEmpty() && (em.isAir() || em.canBeReplaced());
	}

	/** O mourão no mundo (o pé e o alto, ou o deitado, o toco, o que tomba) e os fios do vão até o seguinte. */
	static boolean porMourao(WorldGenLevel level, BlockPos.MutableBlockPos pos, Trecho t, Desgaste d, Greide g, Plano plano, Mourao m, Recusas recusas) {
		int cru = g.chaoEm(m.x(), m.z());
		if (!chaoNatural(level, pos, m.x(), m.z(), cru)) {
			return false;
		}
		int tom = m.pedaco().tom();
		BlockState s = BlocosDaCerca.MOURAO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
				com.devilsden.ruinas.industria.ObrasDaIndustria.direcao(m.rumo())).setValue(PecaComForma.FORMA, m.forma()).setValue(PecaComVariante.VARIANTE, tom);
		level.setBlock(pos.set(m.x(), cru + 1, m.z()), s, 2);
		if (m.forma() == 0) {
			BlockState em = level.getBlockState(pos.set(m.x(), cru + 2, m.z()));
			if (em.isAir() || em.canBeReplaced() || em.is(BlockTags.LEAVES)) {
				level.setBlock(pos, s.setValue(PecaComForma.FORMA, 1), 2);
			}
		}
		// os fios: o vão até o mourão seguinte (o da porteira, se ela vem antes)
		Mourao n = seguinte(t, d, plano, m);
		List<FichaDosFios.Fio> fios = n == null ? List.of() : fios(t, d, g, m, n);
		if (!fios.isEmpty() && level.getBlockEntity(pos.set(m.x(), cru + 1, m.z())) instanceof FiosBlockEntity be) {
			List<FichaDosFios.Fio> relativos = new ArrayList<>();
			for (FichaDosFios.Fio f : fios) {
				relativos.add(f.relativo(m.x(), cru + 1, m.z()));
			}
			be.guardar(relativos);
		}
		return true;
	}

	/** O mourão seguinte da linha (o da estação seguinte; antes do vão de uma porteira, o mourão grosso A dela), ou null. */
	static Mourao seguinte(Trecho t, Desgaste d, Plano plano, Mourao m) {
		for (Porteira q : plano.porteiras()) {
			if (q.pedaco() == m.pedaco() && q.s() > m.s() && q.s() - m.s() < 4.5 + PASSO) {
				int[] a = q.celula(0);
				int[] b = q.celula(5);
				int[] c = Math.hypot(a[0] - m.x(), a[1] - m.z()) < Math.hypot(b[0] - m.x(), b[1] - m.z()) ? a : b;
				return new Mourao(c[0], c[1], q.s(), m.k() + 1, m.pedaco(), m.estado(), 0, 0);
			}
		}
		return mourao(t, d, plano, m.pedaco(), m.k() + 1);
	}

	/**
	 * A porteira no mundo (só as colunas deste chunk): os mourões grossos (o pé e o alto), a folha pelo estado, a estrada de terra para fora (a
	 * terra grossa cada vez mais rala, até o comprimento ou até o chão deixar de ser natural ou plano, ou uma recusa) e a ligação até o talude;
	 * o estrado do leite do lado da pista.
	 */
	static boolean porPorteira(WorldGenLevel level, BlockPos.MutableBlockPos pos, Rodovias r, Trecho t, Greide g, Porteira q, int x0, int z0) {
		boolean fez = false;
		// as recusas da caixa do vão e da estrada de terra inteira (as vias, os prédios e os sítios até a ponta dela)
		int[] fim = {q.celula(2)[0] + JuntasDoPoste.passo(q.paraFora())[0] * q.caminho(), q.celula(2)[1] + JuntasDoPoste.passo(q.paraFora())[1] * q.caminho()};
		Recusas rec = recusas(r, Math.min(Math.min(q.ax(), q.celula(5)[0]), fim[0]) - 2, Math.min(Math.min(q.az(), q.celula(5)[1]), fim[1]) - 2,
				Math.max(Math.max(q.ax(), q.celula(5)[0]), fim[0]) + 2, Math.max(Math.max(q.az(), q.celula(5)[1]), fim[1]) + 2);
		for (int i = 0; i <= 5; i++) {
			int[] c = q.celula(i);
			if (rec.recusa(t, c[0], c[1])) {
				return false;
			}
		}
		int[] fora = JuntasDoPoste.passo(q.paraFora());
		// os mourões grossos e a folha
		for (int i = 0; i <= 5; i++) {
			int[] c = q.celula(i);
			if (c[0] < x0 || c[0] > x0 + 15 || c[1] < z0 || c[1] > z0 + 15) {
				continue;
			}
			int cru = g.chaoEm(c[0], c[1]);
			if (!chaoNatural(level, pos, c[0], c[1], cru)) {
				continue;
			}
			if (i == 0 || i == 5) {
				BlockState s = BlocosDaCerca.MOURAO.defaultBlockState().setValue(PecaComForma.FORMA, 4).setValue(PecaComVariante.VARIANTE, q.pedaco().tom());
				level.setBlock(pos.set(c[0], cru + 1, c[1]), s, 2);
				level.setBlock(pos.set(c[0], cru + 2, c[1]), s.setValue(PecaComForma.FORMA, 5), 2);
				fez = true;
			} else if (q.estado() == EstadoDaPorteira.FECHADA || q.estado() == EstadoDaPorteira.CAIDA) {
				// a folha no vão: de A para B (a dobradiça em A): a FACING com o +x do modelo de A para B
				int facing = q.eixo() == 0 ? (q.sentido() > 0 ? 0 : 2) : (q.sentido() > 0 ? 1 : 3);
				int forma = q.estado() == EstadoDaPorteira.CAIDA ? 1 : 0;
				level.setBlock(pos.set(c[0], cru + 1, c[1]), BlocosDaCerca.PORTEIRA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
						com.devilsden.ruinas.industria.ObrasDaIndustria.direcao(facing)).setValue(PecaComForma.FORMA, forma).setValue(PecaComVariante.VARIANTE, i - 1),
						2);
				fez = true;
			}
		}
		if (q.estado() == EstadoDaPorteira.ABERTA) {
			// a folha aberta: de A para fora da rodovia (o +x do modelo para fora), as 4 partes
			int facing = (q.paraFora() + 3) & 3;
			int[] a = q.celula(0);
			for (int i = 1; i <= 4; i++) {
				int x = a[0] + fora[0] * i;
				int z = a[1] + fora[1] * i;
				if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
					continue;
				}
				int cru = g.chaoEm(x, z);
				if (chaoNatural(level, pos, x, z, cru) && Math.abs(cru - g.chaoEm(a[0], a[1])) <= 1) {
					level.setBlock(pos.set(x, cru + 1, z), BlocosDaCerca.PORTEIRA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
							com.devilsden.ruinas.industria.ObrasDaIndustria.direcao(facing)).setValue(PecaComForma.FORMA, 0).setValue(PecaComVariante.VARIANTE, i - 1), 2);
					fez = true;
				}
			}
		}
		// a estrada de terra: do meio do vão para fora (até o comprimento) e para dentro (até o talude da pista), 3 de largo, cada vez mais rala
		int[] meio = q.celula(2);
		int[] ao = q.eixo() == 0 ? new int[] {1, 0} : new int[] {0, 1};
		int ultimo = g.chaoEm(meio[0], meio[1]);
		for (int dd = -(int) Math.ceil(q.pedaco().distancia() - 12.5); dd <= q.caminho(); dd++) {
			int cx = meio[0] + fora[0] * dd;
			int cz = meio[1] + fora[1] * dd;
			int cru = g.chaoEm(cx, cz);
			if (dd > 0 && (Math.abs(cru - ultimo) > 1 || rec.recusa(t, cx, cz) && dd > 6)) {
				break;
			}
			ultimo = cru;
			double rala = dd <= 0 ? 0.85 : 0.9 * (1 - Math.pow((double) dd / q.caminho(), 1.5));
			for (int w = -1; w <= 1; w++) {
				int x = cx + ao[0] * w;
				int z = cz + ao[1] * w;
				if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
					continue;
				}
				double u = r.desgaste().dado(t.semente(), (long) x * 31 + z, C_CAMINHO);
				if (u < rala * (w == 0 ? 1 : 0.7)) {
					int cy = g.chaoEm(x, z);
					BlockState topo = level.getBlockState(pos.set(x, cy, z));
					if (topo.isFaceSturdy(level, pos, Direction.UP) && !topo.is(BlockTags.LOGS) && !BlocosDaCerca.daCerca(topo)
							&& !topo.is(BlocosTerra.TABUAS_MORTAS)) {
						level.setBlock(pos, Blocks.COARSE_DIRT.defaultBlockState(), 2);
						fez = true;
					}
				}
			}
		}
		if (q.estrado()) {
			// o estrado do leite: do lado da pista, junto do mourão B, ao longo da cerca (2 de comprido), os latões em cima
			int[] b = q.celula(5);
			for (int i = 0; i < 2; i++) {
				int x = b[0] - fora[0] * 2 + ao[0] * q.sentido() * (i + 1);
				int z = b[1] - fora[1] * 2 + ao[1] * q.sentido() * (i + 1);
				if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
					continue;
				}
				int cru = g.chaoEm(x, z);
				if (!chaoNatural(level, pos, x, z, cru) || rec.recusa(t, x, z)) {
					continue;
				}
				level.setBlock(pos.set(x, cru + 1, z), BlocosTerra.TABUAS_MORTAS.defaultBlockState(), 2);
				int forma = i == 0 ? (q.latoes() >= 2 ? 3 : 0) : q.latoes() == 3 ? 1 : q.latoes() == 2 ? -1 : 2;
				if (forma >= 0) {
					level.setBlock(pos.set(x, cru + 2, z), BlocosDaCerca.LATAO_DE_LEITE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
							com.devilsden.ruinas.industria.ObrasDaIndustria.direcao(q.paraFora())).setValue(PecaComForma.FORMA, forma), 2);
				}
				fez = true;
			}
		}
		return fez;
	}

	/** Os mourões da conta de um trecho entre as estações (para os testes, o medidor e o dev): todos os pedaços, sem a recusa. */
	public static List<Mourao> mouroes(Trecho t, Desgaste d, Plano plano, double sa, double sb) {
		List<Mourao> l = new ArrayList<>();
		for (Pedaco p : plano.pedacos()) {
			for (long k = (long) Math.ceil(Math.max(sa, p.s0()) / PASSO); k * PASSO <= Math.min(sb, p.s1()); k++) {
				Mourao m = mourao(t, d, plano, p, k);
				if (m != null) {
					l.add(m);
				}
			}
		}
		return Collections.unmodifiableList(l);
	}
}
