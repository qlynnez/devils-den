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
 * OS GANCHOS DA FRENTE 4D NOS PRÉDIOS (a decoração parte 3, a onda 4, 13/11/2026; a lista §3.12 a §3.17 e os cortes das frentes de antes; ⚑
 * tudo é proposta do agente, para o dono julgar nas fotos). A chave é a RegraDa4D (na regra de antes e no mundo sem a parte 3, nada daqui).
 * O jeito é o das frentes de dentro (a 1D, a 2S, a 2A, a 3D, a 4A, a 4S): as receitas de sempre não mudam (a digital do InterioresTest); tudo
 * o que é da 4D é feito no refazer e no pós-passe, com o sorteio dela (o SAL daqui, um por cômodo e por família):
 * <ul>
 * <li>O REFAZER (refazer, no parteDois depois do da 4S): a GARAGEM da casa (a cara da 4R, que nascia vazia: a tralha da 4D, fora da faixa do
 * carro da 4C; Casa4D), a CABINE DA POLÍCIA da praça e do parque (o cômodo de dentro da base comunitária da 4R: a cara nova
 * BASE_COMUNITARIA; Praca4D) e a PLATAFORMA da estação e o ARMAZÉM do terminal (as caras novas pelo Ambiente.doNome: a balança; Praca4D),
 * refeitos com a receita deles;</li>
 * <li>O PÓS-PASSE (parteTres, no fim do Interiores.parteTres, depois do da 4S): o comércio (Comercio4D), o escritório e o banco
 * (Escritorio4D), a casa (Casa4D), a praça, a escola, a igreja e a estação (Praca4D), nos cômodos de sempre, cada família com o sorteio dela
 * (mexer numa não anda a outra): a troca no lugar e o acréscimo, com a regra do mundo (o pôr da 4A); e o do prédio inteiro (doPredio: o
 * cofre arrombado, um por prédio).</li>
 * </ul>
 * Fora dos prédios (a rua, o metrô, a obra parada, o lote vazio, a rua da vila), o Rua4D, chamado pelo Mobiliar. Os refeitórios da base e
 * da indústria (o carrinho de assadeiras com as bandejas), pelos ganchos do InterioresDaBase.local (naBase) e do InterioresDaIndustria.local
 * (naIndustria).
 */
public final class Interiores4D {
	/** O sal da 4D (o sorteio próprio de cada cômodo e os dados de cada prédio; único no SaisTest). */
	static final long SAL = 0x4D4D_DEC0_3000_4D01L;
	/** As chaves dos sorteios da 4D num cômodo (a receita do refeito; o pós-passe de cada família; o do prédio inteiro; a base; a indústria). */
	static final long CHAVE_DA_RECEITA = 0x4D01L;
	static final long CHAVE_DO_POS_PASSE = 0x4D02L;
	static final long CHAVE_DO_PREDIO = 0x4D03L;
	static final long CHAVE_DA_BASE = 0x4D04L;
	static final long CHAVE_DA_INDUSTRIA = 0x4D05L;
	/** As famílias do pós-passe (cada uma com o sorteio dela no cômodo). */
	static final int DO_COMERCIO = 1;
	static final int DO_ESCRITORIO = 2;
	static final int DA_CASA = 3;
	static final int DA_PRACA = 4;
	static final int DOS_CORTES = 5;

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

	/** O Arranjo do pós-passe de uma família no cômodo (os vetores do cômodo, o sorteio da família). */
	static Interiores.Arranjo arranjo(Predio p, Interiores.Sala s, int familia) {
		return new Interiores.Arranjo(s.a, sorteio(p.semente(), s.c, CHAVE_DO_POS_PASSE + ((long) familia << 16)));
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

	/** O pós-passe da 4D no cômodo (no fim do Interiores.parteTres, depois do da 4S), cada família com o sorteio dela no cômodo. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Cena cena) {
		if (!RegraDa4D.ativa() || s.c.tamanho() < 1 || s.ambiente == Ambiente.NENHUM) {
			return;
		}
		Comercio4D.parteTres(p, s, arranjo(p, s, DO_COMERCIO), cena);
		Escritorio4D.parteTres(p, s, arranjo(p, s, DO_ESCRITORIO), cena);
		Casa4D.parteTres(p, s, arranjo(p, s, DA_CASA), cena);
		Praca4D.parteTres(p, s, arranjo(p, s, DA_PRACA), cena);
		// os cortes das frentes de antes, no fim da cadeia (os miúdos de verdade, a lata de conserva, a porta-pallet desabada, o torno)
		Cortes4D.parteTres(p, s, arranjo(p, s, DOS_CORTES), cena);
	}

	/** O do prédio inteiro (depois do pós-passe de todos os cômodos): o cofre arrombado e a mesa de pingue-pongue (um por prédio). */
	static void doPredio(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		if (!RegraDa4D.ativa()) {
			return;
		}
		Escritorio4D.doPredio(p, comodos, salas);
		Praca4D.doPredio(p, comodos, salas);
	}

	/**
	 * O REFEITÓRIO DA BASE (o gancho no InterioresDaBase.local, depois do Base4A.noComodo; o sorteio da 4D da base: o de antes não anda): o
	 * carrinho de assadeiras com as bandejas do bandejão (Comercio4D.noRefeitorio). 'deParede': as células com um de parede.
	 */
	public static void naBase(Interiores.Arranjo arr, Volume v, Ambiente a, Set<Integer> deParede, long semente, int indice) {
		if (!RegraDa4D.ativa() || a != Ambiente.REFEITORIO) {
			return;
		}
		Comodo c = arr.c;
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ CHAVE_DA_BASE * 0x2545_F491_4F6C_DD1DL ^ (indice + 1) * 0x9E3779B97F4A7C15L
				^ ((long) c.y << 32 ^ c.celulas[0]) * 0x632B_E59B_D9B4_E019L));
		Comercio4D.noRefeitorio(null, new Interiores.Arranjo(arr, r), v, deParede);
	}

	/**
	 * O REFEITÓRIO DA INDÚSTRIA (o gancho no fim do InterioresDaIndustria.local, depois do Industria3I.posPasse; o sorteio da 4D da obra: o de
	 * antes não anda): o carrinho de assadeiras com as bandejas no refeitório da ENTRADA (Comercio4D.noRefeitorio). Os móveis no quadro local
	 * (x = u, y, z = v); só acrescenta, no fim da lista (a entrada não tem turno: a conta do mundo é a mesma lista).
	 */
	public static List<Interiores.Movel> naIndustria(long semente, double estado, Volume v, List<Comodo> comodos, Ambiente[] amb,
			List<Interiores.Movel> lista) {
		if (!RegraDa4D.ativa()) {
			return lista;
		}
		List<Interiores.Movel> saida = null;
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (amb[k] != Ambiente.REFEITORIO) {
				continue;
			}
			SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ CHAVE_DA_INDUSTRIA * 0x2545_F491_4F6C_DD1DL
					^ (k + 1) * 0x9E3779B97F4A7C15L ^ ((long) c.y << 32 ^ c.celulas[0]) * 0x632B_E59B_D9B4_E019L));
			Interiores.Arranjo arr = new Interiores.Arranjo(c, estado, false, r, Predio.Frente.NORTE, Ambiente.REFEITORIO);
			arr.semDuplo = true;
			for (Interiores.Movel m : lista) {
				if (m.y() != c.y || !c.contem(m.x(), m.z())) {
					continue;
				}
				int i = m.z() * c.largura + m.x();
				arr.ocupa[i] = m.mobilia();
				arr.rumo[i] = m.rumo();
				arr.estado[i] = m.estado();
				arr.variante[i] = m.variante();
				if (!m.mobilia().passavel()) {
					arr.postos++;
				}
			}
			boolean[] tinha = new boolean[arr.ocupa.length];
			for (int i : c.celulas) {
				tinha[i] = arr.ocupa[i] != null;
			}
			Comercio4D.noRefeitorio(null, arr, v, Set.of());
			for (int i : c.celulas) {
				if (!tinha[i] && arr.ocupa[i] != null) {
					if (saida == null) {
						saida = new ArrayList<>(lista);
					}
					saida.add(new Interiores.Movel(i % c.largura, c.y, i / c.largura, arr.ocupa[i], arr.rumo[i], arr.estado[i], false, arr.variante[i]));
				}
			}
		}
		return saida == null ? lista : saida;
	}

	/** A união das tabelas da 4D (o teste e o medidor: cada item novo só nos ambientes dele). */
	public static Map<Mobilia, Set<Ambiente>> onde() {
		Map<Mobilia, Set<Ambiente>> u = new EnumMap<>(Mobilia.class);
		for (Map<Mobilia, Set<Ambiente>> t : List.of(Comercio4D.ONDE, Escritorio4D.ONDE, Casa4D.ONDE, Praca4D.ONDE, Cortes4D.ONDE)) {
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
		if (!Aeroporto4A.por(s, q, x, z, m, rumo, e, variante)) {
			return false;
		}
		q.pes[z * q.w + x] = false;
		return true;
	}

	/**
	 * O pôr sem a sala (a base e a indústria, que têm as regras delas): o pôr da 4A sem a sala, a densidade do Arranjo (o alvo + 1), o bloco
	 * de cima livre no Volume para o que passa de 1 bloco ou avança na frente, e fora das células com um de parede.
	 */
	static boolean porSemSala(Interiores.Arranjo q, Volume v, Set<Integer> deParede, int x, int z, Mobilia m, int rumo, Mobilia.Estado e, int variante) {
		int i = z * q.w + x;
		if (!q.c.contem(x, z) || deParede.contains(i) || (m.precisaDoDeCima() || m.passaDoBloco() || m.avancaNaFrente(variante))
				&& v.em(x, q.c.y + 1, z).solida()) {
			return false;
		}
		if (m.avancaNaFrente(variante)) {
			int fx = x + Comodos.DX[rumo & 3];
			int fz = z + Comodos.DZ[rumo & 3];
			if (!q.c.contem(fx, fz) || deParede.contains(fz * q.w + fx) || v.em(fx, q.c.y, fz).solida()) {
				return false;
			}
		}
		if (!m.passavel() && !Interiores4A.cabe(null, q)) {
			return false;
		}
		if (!Aeroporto4A.por(null, q, x, z, m, rumo, e, variante)) {
			return false;
		}
		q.pes[i] = false;
		return true;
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

	/** O estado do que tomba: tombado na chance dada (mais no prédio destruído), senão o gasto ou o inteiro. */
	static Mobilia.Estado tombadoOu(Interiores.Arranjo q, double tombado) {
		return q.r.nextDouble() < tombado * (1.5 - 0.5 * q.estadoDoPredio) ? Mobilia.Estado.TOMBADO : gastoOuInteiro(q);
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
			List<int[]> pertos = new ArrayList<>();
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

	/**
	 * Encostado numa parede de verdade PERTO de um dos 'alvos' (a até 'raio' células, na maior das duas distâncias; os mais perto primeiro) e
	 * a 'minimo' passos ou mais da entrada (minimo < 0: qualquer); sem alvos, só pela distância. Devolve {x, z, rumo}, ou null.
	 */
	static int[] encostadoPerto(Interiores.Sala s, Interiores.Arranjo q, Mobilia m, Mobilia.Estado e, int variante, List<Integer> alvos, int raio,
			int minimo) {
		int[] dist = q.distancias();
		List<int[]> lista = new ArrayList<>();
		for (int[] x : q.encostos(false)) {
			int i = x[1] * q.w + x[0];
			if (minimo >= 0 && dist[i] < minimo) {
				continue;
			}
			int perto = alvos.isEmpty() ? 0 : Integer.MAX_VALUE;
			for (int a : alvos) {
				perto = Math.min(perto, Math.max(Math.abs(a % q.w - x[0]), Math.abs(a / q.w - x[1])));
			}
			if (perto <= raio) {
				lista.add(new int[] {x[0], x[1], x[2], perto, q.r.nextInt(1 << 16)});
			}
		}
		lista.sort((a, b) -> a[3] != b[3] ? Integer.compare(a[3], b[3]) : Integer.compare(a[4], b[4]));
		for (int t = 0; t < Math.min(10, lista.size()); t++) {
			int[] x = lista.get(t);
			if (por(s, q, x[0], x[1], m, x[2], e, variante)) {
				return new int[] {x[0], x[1], x[2]};
			}
		}
		return null;
	}

	/**
	 * Ao longo da mesma parede, dos dois lados do posto (no mesmo rumo, cada vizinho com a parede atrás), até 'mais' móveis a mais, com a
	 * variante de cada um pela posição (varianteDe.applyAsInt(k), k = 1, 2...) e o estado dado. Devolve quantos pôs a mais.
	 */
	static int aoLongo(Interiores.Sala s, Interiores.Arranjo q, int[] posto, Mobilia m, int mais, Mobilia.Estado e,
			java.util.function.IntUnaryOperator varianteDe) {
		int postas = 0;
		int parede = 1 << ((posto[2] + 2) & 3);
		int[] lados = q.r.nextBoolean() ? new int[] {(posto[2] + 1) & 3, (posto[2] + 3) & 3} : new int[] {(posto[2] + 3) & 3, (posto[2] + 1) & 3};
		for (int lado : lados) {
			int x = posto[0];
			int z = posto[1];
			while (postas < mais) {
				x += Comodos.DX[lado];
				z += Comodos.DZ[lado];
				if (!s.c.contem(x, z) || (s.c.paredes[z * s.w + x] & parede) == 0
						|| !por(s, q, x, z, m, posto[2], e, varianteDe.applyAsInt(postas + 1))) {
					break;
				}
				postas++;
			}
		}
		return postas;
	}

	/** Ao lado (de um lado ou do outro, no mesmo rumo) do móvel da célula i, com a parede atrás se 'naParede'. Devolve {x, z, rumo}, ou null. */
	static int[] aoLado(Interiores.Sala s, Interiores.Arranjo q, int i, Mobilia m, Mobilia.Estado e, int variante, boolean naParede) {
		int rumo = s.a.rumo[i];
		int parede = 1 << ((rumo + 2) & 3);
		int[] lados = q.r.nextBoolean() ? new int[] {(rumo + 1) & 3, (rumo + 3) & 3} : new int[] {(rumo + 3) & 3, (rumo + 1) & 3};
		for (int lado : lados) {
			int x = i % s.w + Comodos.DX[lado];
			int z = i / s.w + Comodos.DZ[lado];
			if (s.c.contem(x, z) && (!naParede || (s.c.paredes[z * s.w + x] & parede) != 0) && por(s, q, x, z, m, rumo, e, variante)) {
				return new int[] {x, z, rumo};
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

	/**
	 * Solto numa célula livre PERTO de um dos 'alvos' (a até 'raio' células, na maior das duas distâncias; sem alvos, nada), o rumo sorteado.
	 * Devolve {x, z, rumo}, ou null.
	 */
	static int[] soltoPerto(Interiores.Sala s, Interiores.Arranjo q, Mobilia m, Mobilia.Estado e, int variante, List<Integer> alvos, int raio) {
		if (alvos.isEmpty()) {
			return null;
		}
		List<Integer> perto = new ArrayList<>();
		for (int i : s.c.celulas) {
			if (!q.livre(i % s.w, i / s.w)) {
				continue;
			}
			for (int a : alvos) {
				if (Math.max(Math.abs(a % s.w - i % s.w), Math.abs(a / s.w - i / s.w)) <= raio) {
					perto.add(i);
					break;
				}
			}
		}
		for (int t = 0; t < 8 && !perto.isEmpty(); t++) {
			int i = perto.remove(q.r.nextInt(perto.size()));
			int rumo = q.r.nextInt(4);
			if (por(s, q, i % s.w, i / s.w, m, rumo, e, variante)) {
				return new int[] {i % s.w, i / s.w, rumo};
			}
		}
		return null;
	}

	/**
	 * O DE PAREDE (o CIMA) numa parede do cômodo LONGE da entrada (as paredes do terço mais longe primeiro: a parede do fundo), com a regra do
	 * naParedeDaParteTres (a parede de verdade atrás no bloco de cima do piso, o bloco de cima livre), o estado dado e a variante. Devolve se pôs.
	 */
	static boolean naParedeDoFundo(Interiores.Sala s, Interiores.Arranjo q, Mobilia m, Mobilia.Estado e, int variante) {
		int[] dist = q.distancias();
		List<int[]> lista = new ArrayList<>();
		int longe = 0;
		for (int i : s.c.celulas) {
			for (int k = 0; k < 4; k++) {
				if ((s.c.paredes[i] & (1 << k)) != 0) {
					lista.add(new int[] {i, (k + 2) & 3, dist[i], q.r.nextInt(1 << 16)});
					longe = Math.max(longe, dist[i]);
				}
			}
		}
		lista.sort((a, b) -> a[2] != b[2] ? Integer.compare(b[2], a[2]) : Integer.compare(a[3], b[3]));
		for (int t = 0; t < Math.min(12, lista.size()); t++) {
			int[] x = lista.get(t);
			int i = x[0];
			int cx = i % s.w;
			int cz = i / s.w;
			if (s.c.reservada[i] || !s.livreEmCima(cx, cz, true) || !s.paredeEmCima(cx, cz, (x[1] + 2) & 3)) {
				continue;
			}
			s.naParede[i] = true;
			s.deParede.add(new Interiores.Movel(s.p.x0() + cx, s.p.piso() + s.c.y, s.p.z0() + cz, m, x[1], e, false, variante));
			return true;
		}
		return false;
	}

	/** As células do cômodo com um dos móveis dados (fora das emprestadas). */
	static List<Integer> celulasDe(Interiores.Sala s, Mobilia... ms) {
		List<Integer> lista = new ArrayList<>();
		for (int i : s.c.celulas) {
			if (s.emprestada[i] || s.a.ocupa[i] == null) {
				continue;
			}
			for (Mobilia m : ms) {
				if (s.a.ocupa[i] == m) {
					lista.add(i);
					break;
				}
			}
		}
		return lista;
	}
}
