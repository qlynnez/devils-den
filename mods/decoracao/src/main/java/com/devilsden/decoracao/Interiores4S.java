package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS GANCHOS DA FRENTE 4S NOS PRÉDIOS (a decoração parte 3, a onda 4, 12/11/2026; ⚑ tudo é proposta do agente, para o dono julgar nas fotos).
 * A chave é a RegraDa4S (na regra de antes e no mundo sem a parte 3, nada daqui). O jeito é o das frentes de dentro (a 2S, a 2A, a 4A): as
 * receitas de sempre não mudam (a digital do InterioresTest); tudo o que é da 4S é feito no refazer e no pós-passe, com o sorteio dela (o SAL
 * do Saude4S e o do Emergencia4S, um por cômodo):
 * <ul>
 * <li>O REFAZER (refazer, no parteDois depois do da 4A): os setores do hospital que a 2S deixou para a onda 4 (o RAIO_X, a
 * LAVANDERIA_HOSPITALAR, o NECROTERIO: Saude4S.setores) e os cômodos da delegacia e do presídio que a 2A deixou (a SALA_DE_PROVAS, o
 * CARTORIO, a OFICINA_DE_COSTURA e a LAVANDERIA_DO_PRESIDIO: Emergencia4S.comodos), refeitos com a receita deles;</li>
 * <li>O PÓS-PASSE (parteTres, no fim do Interiores.parteTres, depois do da 4A): os itens novos da saúde (Saude4S) e da emergência
 * (Emergencia4S) nos cômodos de sempre e nos promovidos; e o do prédio inteiro (doPredio: o canto da identificação da delegacia).</li>
 * </ul>
 * O pôr é o da 4A (Aeroporto4A.por): a célula livre do cômodo, a densidade do mundo (Interiores4A.cabe), o caminho aberto, o bloco de cima
 * livre no Volume para o que passa de 1 bloco e a célula da frente livre (e reservada) para o que avança nela.
 */
public final class Interiores4S {
	private Interiores4S() {
	}

	/** O REFAZER DA 4S (o gancho no Interiores.parteDois, depois do da 4A): os setores do hospital e os cômodos da emergência. */
	static void refazer(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (!RegraDa4S.ativa()) {
			return;
		}
		Saude4S.setores(p, v, comodos, base, salas);
		Emergencia4S.comodos(p, v, comodos, base, salas);
		// o posto de saúde da 4R (13/11/2026): as salas que nascem vazias, refeitas com as receitas da 4S
		Saude4S.posto(p, v, comodos, base, salas);
	}

	/** O pós-passe da 4S no cômodo (no fim do Interiores.parteTres, depois do da 4A), com o sorteio da 4S do cômodo. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Cena cena) {
		if (!RegraDa4S.ativa() || s.c.tamanho() < 1 || s.ambiente == Ambiente.NENHUM) {
			return;
		}
		Saude4S.parteTres(p, s, new Interiores.Arranjo(s.a, Saude4S.sorteio(p.semente(), s.c, Saude4S.CHAVE_DO_POS_PASSE)), cena);
		Emergencia4S.parteTres(p, s, new Interiores.Arranjo(s.a, Emergencia4S.sorteio(p.semente(), s.c, Emergencia4S.CHAVE_DO_POS_PASSE)), cena);
	}

	/** O do prédio inteiro (depois do pós-passe de todos os cômodos): o canto da identificação da delegacia. */
	static void doPredio(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		if (!RegraDa4S.ativa()) {
			return;
		}
		Emergencia4S.doPredio(p, comodos, salas);
	}

	/** A união das tabelas da 4S (o teste e o medidor: cada item novo só nos ambientes dele). */
	public static Map<Mobilia, Set<Ambiente>> onde() {
		Map<Mobilia, Set<Ambiente>> u = new EnumMap<>(Mobilia.class);
		for (Map<Mobilia, Set<Ambiente>> t : List.of(Saude4S.ONDE, Emergencia4S.ONDE)) {
			t.forEach((m, o) -> u.computeIfAbsent(m, k -> EnumSet.noneOf(Ambiente.class)).addAll(o));
		}
		return u;
	}

	// ============================================================================================ os auxiliares do pôr (os da 4S)

	/** O sorteio de um cômodo da 4S (o sal da família e a chave). */
	static SplittableRandom sorteio(long sal, long semente, Comodo c, long chave) {
		return new SplittableRandom(Povoados.mistura(semente ^ sal ^ chave * 0x2545_F491_4F6C_DD1DL ^ Interiores.chaveDoComodo(c) * 0x9E3779B97F4A7C15L));
	}

	/** Põe com as regras do mundo (o pôr da 4A: a densidade do mundo, o caminho, o bloco de cima, a célula da frente). */
	static boolean por(Interiores.Sala s, Interiores.Arranjo q, int x, int z, Mobilia m, int rumo, int variante) {
		Mobilia.Estado e = q.sortear(m);
		return Aeroporto4A.por(s, q, x, z, m, rumo, e, variante);
	}

	/** Põe com o estado dado. */
	static boolean por(Interiores.Sala s, Interiores.Arranjo q, int x, int z, Mobilia m, int rumo, Mobilia.Estado e, int variante) {
		return Aeroporto4A.por(s, q, x, z, m, rumo, e, variante);
	}

	/**
	 * Encostado numa parede de verdade do cômodo (a célula livre com a parede atrás, virado para dentro), de preferência a até 'perto' passos de
	 * uma entrada (perto < 0: em qualquer lugar). Devolve {x, z, rumo} do posto, ou null.
	 */
	static int[] encostado(Interiores.Sala s, Interiores.Arranjo q, Mobilia m, int variante, int perto) {
		List<int[]> lista = q.encostos(false);
		if (perto >= 0) {
			int[] dist = q.distancias();
			List<int[]> pertos = new ArrayList<>();
			for (int[] e : lista) {
				int d = dist[e[1] * q.w + e[0]];
				if (d >= 0 && d <= perto) {
					pertos.add(e);
				}
			}
			if (!pertos.isEmpty()) {
				lista = pertos;
			}
		}
		for (int t = 0; t < 8 && !lista.isEmpty(); t++) {
			int[] e = lista.get(q.r.nextInt(lista.size()));
			if (por(s, q, e[0], e[1], m, e[2], variante)) {
				return e;
			}
		}
		return null;
	}

	/** Solto numa célula livre do cômodo (o rumo sorteado). Devolve {x, z, rumo}, ou null. */
	static int[] solto(Interiores.Sala s, Interiores.Arranjo q, Mobilia m, int variante) {
		for (int t = 0; t < 10; t++) {
			int i = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
			int rumo = q.r.nextInt(4);
			if (por(s, q, i % s.w, i / s.w, m, rumo, variante)) {
				return new int[] {i % s.w, i / s.w, rumo};
			}
		}
		return null;
	}

	/** Ao lado (de um lado ou do outro, no mesmo rumo) do móvel da célula i. Devolve se pôs. */
	static boolean aoLado(Interiores.Sala s, Interiores.Arranjo q, int i, Mobilia m, int variante) {
		int rumo = s.a.rumo[i];
		int[] lados = q.r.nextBoolean() ? new int[] {(rumo + 1) & 3, (rumo + 3) & 3} : new int[] {(rumo + 3) & 3, (rumo + 1) & 3};
		for (int lado : lados) {
			int x = i % s.w + Comodos.DX[lado];
			int z = i / s.w + Comodos.DZ[lado];
			if (s.c.contem(x, z) && por(s, q, x, z, m, rumo, variante)) {
				return true;
			}
		}
		return false;
	}

	/** O de parede (o CIMA) numa parede qualquer do cômodo, com a variante dada (a regra do mundo: a parede de verdade no bloco de cima). */
	static boolean naParede(Interiores.Sala s, Interiores.Arranjo q, Mobilia m, int variante) {
		return s.naParedeDaParteTres(m, q, variante);
	}

	/** A variante pela tabela de pesos (a soma não precisa dar 1). */
	static int pesos(SplittableRandom r, double... p) {
		double soma = 0;
		for (double x : p) {
			soma += x;
		}
		double u = r.nextDouble() * soma;
		for (int k = 0; k < p.length; k++) {
			u -= p[k];
			if (u < 0) {
				return k;
			}
		}
		return p.length - 1;
	}

	/** O estado do que não tomba (a parede, o de dois blocos): o gasto pelo estado do prédio, senão o inteiro. */
	static Mobilia.Estado gastoOuInteiro(Interiores.Arranjo q) {
		return q.r.nextDouble() < 0.3 + 0.5 * (1 - q.estadoDoPredio) ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
	}

	/**
	 * A REGRA DO MUNDO no cômodo refeito (o molde é o refazer da 4A): o que passa de 1 bloco só fica com o bloco de cima livre no Volume; o
	 * que avança na célula da frente só fica com ela livre (e a reserva); o duplo também confere o bloco de cima dos pés. Só tira (ou volta
	 * a variante que avança para a fechada): o sorteio não anda.
	 */
	static void regraDoMundo(Volume v, Interiores.Arranjo a) {
		Comodo c = a.c;
		for (int i : c.celulas) {
			Mobilia m = a.ocupa[i];
			if (m == null) {
				continue;
			}
			int x = i % c.largura;
			int z = i / c.largura;
			if (m.avancaNaFrente(a.variante[i])) {
				int fx = x + Comodos.DX[a.rumo[i]];
				int fz = z + Comodos.DZ[a.rumo[i]];
				// a célula da frente: no cômodo, sem móvel e no ar (a receita já a reservou: a reserva dela não conta), ou a variante fechada
				if (!c.contem(fx, fz) || a.ocupa[fz * c.largura + fx] != null || c.entrada[fz * c.largura + fx] || v.em(fx, c.y, fz).solida()) {
					a.variante[i] = 0;
				} else {
					c.reservada[fz * c.largura + fx] = true;
				}
			}
			if (m.precisaDoDeCima() && v.em(x, c.y + 1, z).solida()) {
				tirar(a, i);
			}
		}
	}

	/** Tira o móvel da célula i (e a outra metade do de dois blocos). */
	static void tirar(Interiores.Arranjo a, int i) {
		Mobilia m = a.ocupa[i];
		if (m == null) {
			return;
		}
		boolean pes = a.pes[i];
		int rumo = a.rumo[i];
		a.ocupa[i] = null;
		if (!m.passavel()) {
			a.postos--;
		}
		if (m.duplo()) {
			int sinal = pes ? -1 : 1;
			int x = i % a.w + sinal * Comodos.DX[rumo];
			int z = i / a.w + sinal * Comodos.DZ[rumo];
			if (a.c.contem(x, z) && a.ocupa[z * a.w + x] == m) {
				a.ocupa[z * a.w + x] = null;
				if (!m.passavel()) {
					a.postos--;
				}
			}
		}
	}
}
