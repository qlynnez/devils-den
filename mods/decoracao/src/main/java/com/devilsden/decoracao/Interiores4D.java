package com.devilsden.decoracao;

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
 * OS GANCHOS DA FRENTE 4D NOS PRÉDIOS (a decoração parte 3, a onda 4, 13/11/2026; a lista §3.12 a §3.17 e os cortes das frentes de antes; ⚑
 * tudo é proposta do agente, para o dono julgar nas fotos). A chave é a RegraDa4D (na regra de antes e no mundo sem a parte 3, nada daqui).
 * O jeito é o das frentes de dentro (a 1D, a 2S, a 2A, a 3D, a 4A, a 4S): as receitas de sempre não mudam (a digital do InterioresTest); tudo
 * o que é da 4D é feito no refazer e no pós-passe, com o sorteio dela (o SAL daqui, um por cômodo):
 * <ul>
 * <li>O REFAZER (refazer, no parteDois depois do da 4S): a GARAGEM da casa (a cara da 4R, que nascia vazia: a tralha da 4D, fora da faixa do
 * carro da 4C; Casa4D), a CABINE DA POLÍCIA da praça e do parque (o cômodo de dentro da base comunitária da 4R: a cara nova
 * BASE_COMUNITARIA; Praca4D) e a PLATAFORMA da estação e o ARMAZÉM do terminal (as caras novas pelo Ambiente.doNome: a balança; Praca4D),
 * refeitos com a receita deles;</li>
 * <li>O PÓS-PASSE (parteTres, no fim do Interiores.parteTres, depois do da 4S): o comércio (Comercio4D), o escritório e o banco
 * (Escritorio4D), a casa (Casa4D), a praça, a escola, a igreja e a estação (Praca4D), nos cômodos de sempre: a troca no lugar e o
 * acréscimo, com a regra do mundo (o pôr da 4A); e o do prédio inteiro (doPredio: o cofre arrombado, um por prédio).</li>
 * </ul>
 * Fora dos prédios (a rua, o metrô, a obra parada, o lote vazio, a rua da vila), o Rua4D, chamado pelo Mobiliar. Os refeitórios da base e
 * da indústria (o carrinho de assadeiras com as bandejas), pelos ganchos do InterioresDaBase.local e do InterioresDaIndustria.local.
 */
public final class Interiores4D {
	/** O sal da 4D (o sorteio próprio de cada cômodo e os dados de cada prédio; único no SaisTest). */
	static final long SAL = 0x4D4D_DEC0_3000_4D01L;
	/** As chaves dos sorteios da 4D num cômodo (a receita do refeito; o pós-passe; o do prédio inteiro). */
	static final long CHAVE_DA_RECEITA = 0x4D01L;
	static final long CHAVE_DO_POS_PASSE = 0x4D02L;
	static final long CHAVE_DO_PREDIO = 0x4D03L;

	private Interiores4D() {
	}

	/** O sorteio da 4D num cômodo (a chave diz qual). */
	static SplittableRandom sorteio(long semente, Comodo c, long chave) {
		return new SplittableRandom(Povoados.mistura(semente ^ SAL ^ chave * 0x2545_F491_4F6C_DD1DL ^ Interiores.chaveDoComodo(c) * 0x9E3779B97F4A7C15L));
	}

	/** Um dado de 0 a 1 da 4D pela semente do prédio e a chave. */
	static double dado(long semente, long chave) {
		return Interiores.dado(semente, SAL, chave);
	}

	// ============================================================================================ os ganchos

	/**
	 * O REFAZER DA 4D (o gancho no Interiores.parteDois, depois do da 4S): a garagem da casa, a cabine da polícia, a plataforma e o armazém,
	 * refeitos com a receita deles e o sorteio da 4D (os outros cômodos não andam).
	 */
	static void refazer(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (!RegraDa4D.ativa()) {
			return;
		}
		Casa4D.garagens(p, v, comodos, base, salas);
		Praca4D.cabines(p, v, comodos, base, salas);
		Praca4D.daFerrovia(p, v, comodos, base, salas);
	}

	/** O pós-passe da 4D no cômodo (no fim do Interiores.parteTres, depois do da 4S), com o sorteio da 4D do cômodo. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Cena cena) {
		if (!RegraDa4D.ativa() || s.c.tamanho() < 1 || s.ambiente == Ambiente.NENHUM) {
			return;
		}
		Interiores.Arranjo q = new Interiores.Arranjo(s.a, sorteio(p.semente(), s.c, CHAVE_DO_POS_PASSE));
		Comercio4D.parteTres(p, s, q, cena);
		Escritorio4D.parteTres(p, s, q, cena);
		Casa4D.parteTres(p, s, q, cena);
		Praca4D.parteTres(p, s, q, cena);
	}

	/** O do prédio inteiro (depois do pós-passe de todos os cômodos): o cofre arrombado (um por prédio). */
	static void doPredio(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		if (!RegraDa4D.ativa()) {
			return;
		}
		Escritorio4D.doPredio(p, comodos, salas);
	}

	/** A união das tabelas da 4D (o teste e o medidor: cada item novo só nos ambientes dele). */
	public static Map<Mobilia, Set<Ambiente>> onde() {
		Map<Mobilia, Set<Ambiente>> u = new EnumMap<>(Mobilia.class);
		for (Map<Mobilia, Set<Ambiente>> t : List.of(Comercio4D.ONDE, Escritorio4D.ONDE, Casa4D.ONDE, Praca4D.ONDE)) {
			t.forEach((m, o) -> u.computeIfAbsent(m, k -> EnumSet.noneOf(Ambiente.class)).addAll(o));
		}
		return u;
	}

	// ============================================================================================ os auxiliares do pôr (os da 4D)

	/** Põe com as regras do mundo (o pôr da 4A: a densidade do mundo, o caminho, o bloco de cima, a célula da frente). */
	static boolean por(Interiores.Sala s, Interiores.Arranjo q, int x, int z, Mobilia m, int rumo, Mobilia.Estado e, int variante) {
		if (m.duplo()) {
			return porDuplo(s, q, x, z, m, rumo, e, variante);
		}
		return Aeroporto4A.por(s, q, x, z, m, rumo, e, variante);
	}

	/**
	 * O DE DOIS BLOCOS no pós-passe (a mesa de pingue-pongue, o confessionário): a cabeceira em (x, z) e os pés à frente (no rumo), as duas
	 * células livres, no mesmo chunk (o Mobiliar põe as duas juntas), o caminho aberto, a densidade do mundo (Interiores4A.cabe, contando as
	 * duas) e o bloco de cima livre no Volume das duas, para o alto (a regra do mundo: o Mobiliar.ondePor). Devolve se pôs.
	 */
	static boolean porDuplo(Interiores.Sala s, Interiores.Arranjo a, int x, int z, Mobilia m, int rumo, Mobilia.Estado e, int variante) {
		rumo &= 3;
		int px = x + Comodos.DX[rumo];
		int pz = z + Comodos.DZ[rumo];
		if (a.semDuplo || !a.livre(x, z) || !a.livre(px, pz)) {
			return false;
		}
		int i = z * a.w + x;
		int j = pz * a.w + px;
		if (s != null && (s.emprestada[i] || s.emprestada[j])) {
			return false;
		}
		if ((a.mundoX + x) >> 4 != (a.mundoX + px) >> 4 || (a.mundoZ + z) >> 4 != (a.mundoZ + pz) >> 4) {
			return false;
		}
		if (s != null && m.precisaDoDeCima() && (s.v.em(x, a.c.y + 1, z).solida() || s.v.em(px, a.c.y + 1, pz).solida())) {
			return false;
		}
		if (s != null && !Interiores4A.cabe(s, a)) {
			return false;
		}
		// a densidade conta as duas metades (o cabe vê uma: a outra, aqui)
		if (s != null) {
			a.ocupa[i] = m;
			boolean cabe = Interiores4A.cabe(s, a);
			a.ocupa[i] = null;
			if (!cabe) {
				return false;
			}
		}
		a.ocupa[i] = m;
		a.ocupa[j] = m;
		if (!a.caminho()) {
			a.ocupa[i] = null;
			a.ocupa[j] = null;
			return false;
		}
		a.postos += 2;
		a.rumo[i] = rumo;
		a.rumo[j] = rumo;
		a.estado[i] = e;
		a.estado[j] = e;
		a.pes[i] = false;
		a.pes[j] = true;
		a.variante[i] = variante;
		a.variante[j] = variante;
		return true;
	}

	/** O estado do que não tomba (a parede, o de dois blocos, o pendurado): o gasto pelo estado do prédio, senão o inteiro. */
	static Mobilia.Estado gastoOuInteiro(Interiores.Arranjo q) {
		return q.r.nextDouble() < 0.3 + 0.5 * (1 - q.estadoDoPredio) ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
	}

	/** A variante pela tabela de pesos (a soma não precisa dar 1). */
	static int pesos(SplittableRandom r, double... p) {
		return Aeroporto4A.pesos(r, p);
	}

	/**
	 * Encostado numa parede de verdade do cômodo (a célula livre com a parede atrás, virado para dentro), com o estado e a variante dados; de
	 * preferência a até 'perto' passos de uma entrada (perto < 0: em qualquer lugar). Devolve {x, z, rumo} do posto, ou null.
	 */
	static int[] encostado(Interiores.Sala s, Interiores.Arranjo q, Mobilia m, Mobilia.Estado e, int variante, int perto) {
		List<int[]> lista = q.encostos(false);
		if (perto >= 0) {
			int[] dist = q.distancias();
			List<int[]> pertos = new java.util.ArrayList<>();
			for (int[] x : lista) {
				int d = dist[x[1] * q.w + x[0]];
				if (d >= 0 && d <= perto) {
					pertos.add(x);
				}
			}
			if (!pertos.isEmpty()) {
				lista = pertos;
			}
		}
		for (int t = 0; t < 8 && !lista.isEmpty(); t++) {
			int[] x = lista.get(q.r.nextInt(lista.size()));
			if (por(s, q, x[0], x[1], m, x[2], e, variante)) {
				return x;
			}
		}
		return null;
	}

	/** Solto numa célula livre do cômodo (o rumo sorteado), com o estado e a variante dados. Devolve {x, z, rumo}, ou null. */
	static int[] solto(Interiores.Sala s, Interiores.Arranjo q, Mobilia m, Mobilia.Estado e, int variante) {
		for (int t = 0; t < 10; t++) {
			int i = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
			int rumo = q.r.nextInt(4);
			if (por(s, q, i % s.w, i / s.w, m, rumo, e, variante)) {
				return new int[] {i % s.w, i / s.w, rumo};
			}
		}
		return null;
	}
}
