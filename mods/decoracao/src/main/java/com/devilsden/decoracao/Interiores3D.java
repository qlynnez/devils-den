package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS GANCHOS DA FRENTE 3D (a decoração parte 3, a onda 3, a decoração de dentro, 05/11/2026; a lista §3.9, §3.12 a §3.16; ⚑ tudo é proposta
 * do agente, para o dono julgar nas fotos). A chave é a RegraDa3D (na regra de antes e no mundo sem a parte 3, nada daqui). O jeito é o das
 * frentes de dentro (a 1D, a 2S, a 2A): as receitas de sempre não mudam (a digital do InterioresTest); tudo o que é da 3D é feito no
 * pós-passe, com o sorteio dela (o SAL daqui, um por cômodo):
 * <ul>
 * <li>OS PEDAÇOS AO AR (comAoAr) no fim do Interiores.comodos: o quintal, a varanda larga e a laje da casa e do sobrado (Casa3D), a quadra e
 * o pátio da escola (a base 5, Praca3D), o piso do coreto (Praca3D), o cofre do banco e o pé do caixa eletrônico (Comercio3D);</li>
 * <li>O REFAZER (refazer, no parteDois depois dos cômodos da 2A): as CARAS NOVAS da loja (Comercio3D: a padaria, o açougue, o material de
 * construção, 12% das lojas, o salão do térreo) e o QUARTO DE CRIANÇA (Casa3D: o menor quarto das casas de 2 quartos ou mais, 25%),
 * promovidos e refeitos; os pedaços ao ar, a OBRA (o esqueleto) e os RESTOS (o muro), refeitos com a receita deles;</li>
 * <li>O PÓS-PASSE (parteTres, no fim do Interiores.parteTres: o berço, o carrinho, as marcas de altura e os pendurados de antes não andam):
 * o armário aéreo, a rede, a churrasqueira e a cadeira de fio nos cômodos da casa; o manequim desmontado, as cédulas, os cantos do mercado
 * e a churrascaria no comércio; o parquinho quebrado e o comércio ambulante na praça; e a cena das bandeirinhas;</li>
 * <li>A CALÇADA DA FRENTE (daCalcada, no mundo: pela base 3 da 3I): a cadeira de fio da casa da vila, o carrinho ambulante na frente da
 * escola e o rastro do mercado saqueado.</li>
 * </ul>
 */
public final class Interiores3D {
	/** O sal da 3D (o sorteio próprio de cada cômodo e os dados de cada prédio; único no SaisTest). */
	static final long SAL = 0x3D3D_DEC0_3000_3D01L;
	/** As chaves dos sorteios da 3D num cômodo (a receita do refeito; o pós-passe; a cena). */
	static final long CHAVE_DA_RECEITA = 0x3D01L;
	static final long CHAVE_DO_POS_PASSE = 0x3D02L;
	static final long CHAVE_DA_CENA = 0xD3C0_0007L;

	private Interiores3D() {
	}

	/** O sorteio da 3D num cômodo (a chave diz qual). */
	static SplittableRandom sorteio(long semente, Comodo c, long chave) {
		return new SplittableRandom(Povoados.mistura(semente ^ SAL ^ chave * 0x2545_F491_4F6C_DD1DL ^ Interiores.chaveDoComodo(c) * 0x9E3779B97F4A7C15L));
	}

	/** Um dado de 0 a 1 da 3D pela semente do prédio e a chave. */
	static double dado(long semente, long chave) {
		return Interiores.dado(semente, SAL, chave);
	}

	// ============================================================================================ os pedaços ao ar

	/** Os cômodos do prédio com os pedaços ao ar da 3D no FIM (fora da 3D, a lista de antes). */
	static List<Comodo> comAoAr(Predio p, Volume v, List<Comodo> l) {
		if (!RegraDa3D.ativa()) {
			return l;
		}
		List<Comodo> mais = switch (p.tipo()) {
			case CASA, SOBRADO -> Casa3D.aoAr(p, v);
			case ESCOLA -> Praca3D.aoArDaEscola(v);
			case PRACA, PARQUE -> Praca3D.coreto(v);
			case BANCO -> Comercio3D.cofre(v);
			default -> List.of();
		};
		if (mais.isEmpty()) {
			return l;
		}
		List<Comodo> todos = new ArrayList<>(l);
		// o pedaço ao ar nunca divide a célula com um cômodo de dentro (no mesmo y): o que dividir fica de fora
		for (Comodo m : mais) {
			boolean junto = false;
			for (int k = 0; k < l.size() && !junto; k++) {
				Comodo c = l.get(k);
				for (int q = 0; q < m.celulas.length && !junto && c.y == m.y; q++) {
					junto = c.contem(m.celulas[q] % m.largura, m.celulas[q] / m.largura);
				}
			}
			if (!junto) {
				todos.add(m);
			}
		}
		return todos;
	}

	// ============================================================================================ o refazer

	/**
	 * A PROMOÇÃO DA 3D (conta pura; o dev e o teste a leem): o ambiente de cada cômodo depois da 3D, a partir dos de base (o
	 * Interiores.ambientes), e quais são refeitos: o salão da loja que vira a cara nova, o menor quarto que vira o de criança, e todos os
	 * cômodos de ambiente da 3D (os pedaços ao ar, a obra, os restos). Fora da 3D, os de base, nenhum refeito.
	 */
	public record Promocao(Ambiente[] ambientes, boolean[] refazer) {
	}

	public static Promocao promocao(Predio p, List<Comodo> comodos, Ambiente[] base) {
		Ambiente[] a = base.clone();
		boolean[] refazer = new boolean[a.length];
		if (!RegraDa3D.ativa()) {
			return new Promocao(a, refazer);
		}
		for (int k = 0; k < a.length; k++) {
			refazer[k] = base[k].da3D();
		}
		Ambiente cara = Comercio3D.caraNova(p);
		if (cara != null) {
			int salao = Comercio3D.salaoDaLoja(p, comodos, base);
			if (salao >= 0) {
				a[salao] = cara;
				refazer[salao] = true;
			}
		}
		for (int k : Casa3D.quartosDeCrianca(p, comodos, base)) {
			a[k] = Ambiente.QUARTO_DE_CRIANCA;
			refazer[k] = true;
		}
		return new Promocao(a, refazer);
	}

	/**
	 * REFAZ os cômodos da 3D (o gancho no Interiores.parteDois, depois dos cômodos da 2A): a sala de cada cômodo promovido ou da 3D é refeita
	 * com a receita dele e o sorteio da 3D (as outras salas não andam).
	 */
	static void refazer(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (!RegraDa3D.ativa()) {
			return;
		}
		Promocao pr = promocao(p, comodos, base);
		for (int k = 0; k < comodos.size(); k++) {
			if (!pr.refazer()[k] || salas[k] == null) {
				continue;
			}
			Comodo c = comodos.get(k);
			Ambiente amb = pr.ambientes()[k];
			Interiores.Arranjo a = new Interiores.Arranjo(c, p.estado(), false, sorteio(p.semente(), c, CHAVE_DA_RECEITA), p.frente(), amb);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			Interiores.mobiliar(a, amb);
			salas[k] = new Interiores.Sala(a, p, salas[k].v, amb);
			// o quadro da receita só com a parede de verdade atrás no bloco de cima (a regra do carregar)
			salas[k].semQuadroNoAr();
			// o que pede o Volume (os apoios da rede no muro e nos pilares da varanda; o entulho e a chaminé dos restos)
			switch (amb) {
				case RESTOS -> Obra3D.restos(salas[k]);
				case QUINTAL, VARANDA -> Casa3D.redeAoAr(salas[k]);
				default -> {
				}
			}
		}
	}

	// ============================================================================================ o pós-passe e a cena

	/** A CENA da 3D no cômodo (depois de todas as outras; no máximo uma por prédio): as bandeirinhas na quadra da escola. */
	static Interiores.Cena cena(long semente, Comodo c, Interiores.Sala s) {
		if (!RegraDa3D.ativa()) {
			return null;
		}
		return Praca3D.cena(semente, c, s);
	}

	/** O pós-passe da 3D no cômodo (no fim do Interiores.parteTres), com o sorteio da 3D do cômodo; a cena da 3D, se é a dele. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Cena cena) {
		if (!RegraDa3D.ativa() || s.c.tamanho() < 1) {
			return;
		}
		Interiores.Arranjo tres = new Interiores.Arranjo(s.a, sorteio(p.semente(), s.c, CHAVE_DO_POS_PASSE));
		Casa3D.parteTres(p, s, tres);
		Comercio3D.parteTres(p, s, tres, cena);
		Praca3D.parteTres(p, s, tres, cena);
	}

	/** O do prédio inteiro (depois do pós-passe de todos os cômodos): a betoneira da obra (uma por esqueleto, no térreo). */
	static void doPredio(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		if (!RegraDa3D.ativa()) {
			return;
		}
		Obra3D.doPredio(p, comodos, salas);
	}

	// ============================================================================================ a calçada da frente (no mundo)

	/**
	 * O que a 3D põe na CALÇADA DA FRENTE do prédio (a base 3 da 3I, no mundo: o Mobiliar o põe): a cadeira de fio da casa da vila, o carrinho
	 * ambulante na frente da escola e o rastro do mercado saqueado; fora das células que a 3I usou na mesma calçada. Vazio fora da 3D.
	 */
	public static List<Interiores.Movel> daCalcada(Rodovias rodovias, Planta planta, Predio p, Interiores.Mobiliado mob) {
		if (!RegraDa3D.ativa()) {
			return List.of();
		}
		boolean casa = p.tipo() == Predio.Tipo.CASA && dado(p.semente(), Casa3D.CHAVE_DA_CALCADA) < Casa3D.CADEIRA_NA_CALCADA;
		boolean escola = p.tipo() == Predio.Tipo.ESCOLA && dado(p.semente(), Praca3D.CHAVE_DA_ESCOLA) < Praca3D.AMBULANTE_NA_ESCOLA;
		boolean saque = p.tipo() == Predio.Tipo.MERCADO && mob != null && mob.cena() == Interiores.Cena.MERCADO_SAQUEADO
				&& dado(p.semente(), Comercio3D.CHAVE_DO_RASTRO) < Comercio3D.RASTRO;
		if (!casa && !escola && !saque) {
			return List.of();
		}
		List<Trecho> vias = new ArrayList<>();
		for (Trecho t : rodovias.trechosPerto(p.x0() - 12, p.z0() - 12, p.x1() + 12, p.z1() + 12)) {
			if (!t.ferrovia()) {
				vias.add(t);
			}
		}
		List<Rua3I.Frente> frente = Rua3I.calcadaDaFrente(rodovias, vias, p);
		if (frente.isEmpty()) {
			return List.of();
		}
		Set<Long> usadas = new HashSet<>();
		for (Rua3I.Item i : Rua3I.doPredio(rodovias, planta, p)) {
			usadas.add(chave(i.x(), i.z()));
		}
		List<Interiores.Movel> saida = new ArrayList<>();
		if (casa) {
			com.devilsden.ruinas.povoado.Povoados.Povoado cidade = Rua3I.cidadeEm(rodovias, (p.x0() + p.x1()) / 2, (p.z0() + p.z1()) / 2);
			if (cidade != null && cidade.tipo() == Povoados.Tipo.VILA) {
				Casa3D.cadeirasNaCalcada(p, frente, usadas, saida);
			}
		}
		if (escola) {
			Praca3D.ambulanteNaEscola(p, frente, usadas, saida);
		}
		if (saque) {
			Comercio3D.rastro(p, frente, usadas, saida);
		}
		return saida;
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** A célula da frente que serve (no topo inteiro, livre, na coluna dada ou menor, fora do meio-fio se pedido), a partir da sorteada. */
	static Rua3I.Frente achar(List<Rua3I.Frente> frente, Set<Long> usadas, int colunaMax, boolean semMeioFio, double u) {
		int ini = (int) (u * frente.size());
		for (int q = 0; q < frente.size(); q++) {
			Rua3I.Frente f = frente.get((ini + q) % frente.size());
			if (f.inteira() && f.coluna() <= colunaMax && !(semMeioFio && f.meioFio()) && !usadas.contains(chave(f.x(), f.z()))) {
				return f;
			}
		}
		return null;
	}

	/** O móvel da calçada (o y do topo inteiro dela) e a célula marcada. */
	static void naCalcada(List<Interiores.Movel> saida, Set<Long> usadas, Rua3I.Frente f, Mobilia m, int rumo, Mobilia.Estado e, int variante) {
		usadas.add(chave(f.x(), f.z()));
		saida.add(new Interiores.Movel(f.x(), (int) Math.rint(f.topo()), f.z(), m, rumo & 3, e, false, variante));
	}

	/** A união das tabelas da 3D (o teste e o medidor: cada item novo só nos ambientes dele). */
	public static java.util.Map<Mobilia, Set<Ambiente>> onde() {
		java.util.Map<Mobilia, Set<Ambiente>> u = new java.util.EnumMap<>(Mobilia.class);
		for (java.util.Map<Mobilia, Set<Ambiente>> t : List.of(Comercio3D.ONDE, Casa3D.ONDE, Obra3D.ONDE, Praca3D.ONDE)) {
			t.forEach((m, o) -> u.computeIfAbsent(m, k -> java.util.EnumSet.noneOf(Ambiente.class)).addAll(o));
		}
		return u;
	}
}
