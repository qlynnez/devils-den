package com.devilsden.decoracao;

import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * OS GANCHOS DA FRENTE 4A NOS PRÉDIOS (a decoração parte 3, a onda 4, 06/11/2026; ⚑ tudo é proposta do agente, para o dono julgar nas fotos).
 * A chave é a RegraDa4A (na regra de antes e no mundo sem a parte 3, nada daqui). O jeito é o das frentes de dentro (a 1D, a 2S, a 2A, a 3D): as
 * receitas de sempre não mudam (a digital do InterioresTest; o terminal cortado as lê sem o corte: Interiores.semCorte); tudo o que é da 4A
 * é feito no refazer e no pós-passe, com o sorteio dela (o SAL do Aeroporto4A, um por cômodo):
 * <ul>
 * <li>O REFAZER (refazer, no parteDois depois do da 3D): os pedaços das alas de cima do terminal (a imigração, o free shop, a revistaria:
 * Aeroporto4A.cortar), refeitos com a receita deles;</li>
 * <li>O PÓS-PASSE (parteTres, no fim do Interiores.parteTres, depois do da 3D): o terminal, o hangar e a torre (Aeroporto4A); o refeitório do
 * presídio (o caldeirão: Base4A); a praça, o pátio da escola e o corredor do shopping (a lixeira seletiva: Rua4A); a sala de aula e o quarto
 * (a mochila); e o do prédio inteiro (doPredio: a máquina de embalar, o guarda-volumes, a passarela e o medidor do terminal).</li>
 * </ul>
 */
public final class Interiores4A {
	private Interiores4A() {
	}

	/**
	 * O REFAZER DA 4A (o gancho no Interiores.parteDois, depois do da 3D): cada pedaço da ala de cima do terminal é refeito com a receita dele e
	 * o sorteio da 4A; o que passa de 1 bloco só fica com o bloco de cima livre no Volume (a regra do mundo).
	 */
	static void refazer(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (!RegraDa4A.ativa()) {
			return;
		}
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (c.zona == null || !c.zona.da4A() || salas[k] == null) {
				continue;
			}
			Ambiente amb = c.zona;
			Interiores.Arranjo a = new Interiores.Arranjo(c, p.estado(), false, Aeroporto4A.sorteio(p.semente(), c, Aeroporto4A.CHAVE_DA_RECEITA), p.frente(),
					amb);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			Interiores.mobiliar(a, amb);
			// a regra do mundo: o alto com o bloco de cima livre; o tombado comprido com a célula da frente no ar
			for (int i : c.celulas) {
				Mobilia m = a.ocupa[i];
				if (m == null) {
					continue;
				}
				int x = i % c.largura;
				int z = i / c.largura;
				boolean sai = m.precisaDoDeCima() && v.em(x, c.y + 1, z).solida();
				if (m.avancaNaFrente(a.variante[i])) {
					sai |= v.em(x + Comodos.DX[a.rumo[i]], c.y, z + Comodos.DZ[a.rumo[i]]).solida();
				}
				if (sai) {
					a.ocupa[i] = null;
					if (!m.passavel()) {
						a.postos--;
					}
				}
			}
			salas[k] = new Interiores.Sala(a, p, salas[k].v, amb);
			salas[k].semQuadroNoAr();
		}
	}

	/** O pós-passe da 4A no cômodo (no fim do Interiores.parteTres), com o sorteio da 4A do cômodo. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Cena cena) {
		if (!RegraDa4A.ativa() || s.c.tamanho() < 1) {
			return;
		}
		Interiores.Arranjo q = new Interiores.Arranjo(s.a, Aeroporto4A.sorteio(p.semente(), s.c, Aeroporto4A.CHAVE_DO_POS_PASSE));
		Aeroporto4A.parteTres(p, s, q, cena);
		Base4A.parteTres(p, s, q);
		Rua4A.parteTres(p, s, q);
	}

	/** O do prédio inteiro (depois do pós-passe de todos os cômodos): o do terminal. */
	static void doPredio(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		if (!RegraDa4A.ativa()) {
			return;
		}
		Aeroporto4A.doTerminal(p, comodos, salas);
	}

	/** A união das tabelas da 4A (o teste e o medidor: cada item novo só nos ambientes dele). */
	public static java.util.Map<Mobilia, Set<Ambiente>> onde() {
		java.util.Map<Mobilia, Set<Ambiente>> u = new java.util.EnumMap<>(Mobilia.class);
		for (java.util.Map<Mobilia, Set<Ambiente>> t : List.of(Aeroporto4A.ONDE, Base4A.ONDE, Industria4A.ONDE, Rua4A.ONDE)) {
			t.forEach((m, o) -> u.computeIfAbsent(m, k -> java.util.EnumSet.noneOf(Ambiente.class)).addAll(o));
		}
		return u;
	}

	/** Um sorteio próprio (o teste o usa para conferir a conta). */
	static SplittableRandom sorteio(long semente, Comodo c, long chave) {
		return Aeroporto4A.sorteio(semente, c, chave);
	}
}
