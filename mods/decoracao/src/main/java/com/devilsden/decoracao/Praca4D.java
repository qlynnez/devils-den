package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Obras4R;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A PRAÇA, A ESCOLA, A IGREJA E A ESTAÇÃO DA 4D (a decoração parte 3, a onda 4, a frente 4D, 13/11/2026; a lista §3.16 e §3.17, a parte da
 * 4D da pista_de_skate; as fichas LA 10, 26, 28, 31, 32 e RU 39; ⚑ os números são proposta do agente, para o dono julgar nas fotos), no
 * pós-passe da 4D (Interiores4D.parteTres) e no refazer (a plataforma e o armazém):
 * <ul>
 * <li>A MESA DE PINGUE-PONGUE (LA 26, de dois blocos): na escola em 35% (a base 5 da 3D; na QUADRA, junto do alambrado: o PATIO_DA_ESCOLA
 * é a faixa da entrada em volta do bloco, com quase todas as células reservadas, medido em 13/11/2026; a ficha: "a galeria e a quadra"),
 * na praça em 25% e no parque em 50% (a praça e o parque são a PRACA ao ar: o tipo do prédio diz qual), uma por prédio;</li>
 * <li>OS PNEUS PINTADOS ENTERRADOS (LA 28): a fileira de 3 a 7 pneus meio enterrados, cada um de uma cor (a reta, a minhoca em zigue-zague
 * com os deslocados, um que falta, um arrancado deitado ao lado, as cores quase brancas), na beira da quadra da escola em 30% (a ficha: "a
 * beira da quadra") e na praça e no parque em 15%; com o parquinho no cômodo, uma peça do trio sai (a ficha: "sai uma peça do trio do
 * parquinho"); o pneu é passável (o jogador passa por cima, como a cesta: não fecha o caminho nem conta na densidade);</li>
 * <li>O CONFESSIONÁRIO (LA 31, de dois blocos, alto): na nave da igreja (o cômodo de 25 ou mais) em 40%, ao comprido de uma parede lateral
 * (as costas nela, a frente para a nave); o tombado de costas só com o chão livre atrás (reservado);</li>
 * <li>O VELÁRIO (LA 32): na nave de 55% das igrejas, encostado perto da porta ou no fundo, e a FULIGEM na parede em cima dele em 40% (o CIMA:
 * a mancha alta, a larga, a cera); as velas no chão de um canto, sem a estante, às vezes;</li>
 * <li>O SKATE LARGADO (RU 39): de 1 a 3 na pista de skate do parque (o contrato da 4R: o piso da pista, nas células de concreto livres) e o
 * skate, os patins ou o capacete em 5% dos quartos;</li>
 * <li>A BALANÇA DECIMAL (LA 10): no escritório da ESTAÇÃO em 60% (a divergência 1: o ESCRITORIO é o nome dela no Ambiente.POR_NOME), e só
 * ela na PLATAFORMA (a cara nova, ao ar) em 30% e no ARMAZÉM do terminal (a cara nova) em 30%;</li>
 * <li>O CORTE 11, A CABINE DA POLÍCIA (a base_comunitaria da 4R, EM 8; o contrato Obras4R.cabine: as duas células de dentro): o cômodo dela
 * (o de 2 células da praça e do parque que a parede da cabine fecha) é refeito com a cara nova BASE_COMUNITARIA (não o PLANTAO, que é o
 * plantão do quartel: a divergência 6) e a receita da cabine: o balcão, ou a central de rádio em 50%, na célula de dentro, e a cadeira na
 * outra, se ela não é a da porta.</li>
 * </ul>
 */
public final class Praca4D {
	/** Os ambientes de cada item novo da praça, da escola, da igreja e da estação da 4D (a complementaridade). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.MESA_DE_PINGUE_PONGUE, EnumSet.of(Ambiente.QUADRA, Ambiente.PRACA)),
			Map.entry(Mobilia.PNEU_PINTADO, EnumSet.of(Ambiente.QUADRA, Ambiente.PRACA)),
			Map.entry(Mobilia.CONFESSIONARIO, EnumSet.of(Ambiente.IGREJA)),
			Map.entry(Mobilia.VELARIO, EnumSet.of(Ambiente.IGREJA)),
			Map.entry(Mobilia.FULIGEM_NA_PAREDE, EnumSet.of(Ambiente.IGREJA)),
			Map.entry(Mobilia.SKATE, EnumSet.of(Ambiente.PRACA, Ambiente.QUARTO)),
			Map.entry(Mobilia.BALANCA_DECIMAL, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.PLATAFORMA_DA_ESTACAO, Ambiente.ARMAZEM)),
			// o corte 11: a central de rádio da 2A na cabine da polícia (o balcão e a cadeira são de hoje)
			Map.entry(Mobilia.CENTRAL_DE_RADIO, EnumSet.of(Ambiente.BASE_COMUNITARIA)));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	static final double MESA_NA_ESCOLA = 0.35;
	static final double MESA_NA_PRACA = 0.25;
	static final double MESA_NO_PARQUE = 0.50;
	static final double PNEUS_NA_ESCOLA = 0.30;
	static final double PNEUS_NA_PRACA = 0.15;
	static final double CONFESSIONARIO = 0.40;
	static final double VELARIO = 0.55;
	static final double FULIGEM = 0.40;
	static final double SKATE_NO_QUARTO = 0.05;
	static final double BALANCA_NA_ESTACAO = 0.60;
	static final double BALANCA_NA_PLATAFORMA = 0.30;
	static final double BALANCA_NO_ARMAZEM = 0.30;
	/** A central de rádio na cabine da polícia (a ficha EM 8: "a central de rádio do item 12 (50%)"). */
	static final double CENTRAL_NA_CABINE = 0.50;
	/** A chave do dado de "uma por prédio" (a mesa de pingue-pongue). */
	static final long CHAVE_DA_MESA = 0x4DA5_0001L;

	private Praca4D() {
	}

	// ============================================================================================ o refazer

	/** A receita das caras da 4D (a plataforma, o armazém: só a balança; a cabine fica no refazer dela). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		double chance = amb == Ambiente.PLATAFORMA_DA_ESTACAO ? BALANCA_NA_PLATAFORMA : amb == Ambiente.ARMAZEM ? BALANCA_NO_ARMAZEM : 0;
		if (n >= 6 && a.r.nextDouble() < chance) {
			int i = Obra3D.novo(a, Mobilia.BALANCA_DECIMAL, () -> a.corrida(Mobilia.BALANCA_DECIMAL, 1) != null || a.solto(Mobilia.BALANCA_DECIMAL));
			if (i >= 0) {
				a.variante[i] = varianteDaBalanca(a.r);
				a.estado[i] = Interiores4D.gastoOuInteiro(a);
			}
		}
	}

	/**
	 * O REFAZER DA CABINE DA POLÍCIA (o corte 11): o cômodo de dentro da cabine (as células do Obras4R.cabine, no y dela) refeito com a cara
	 * BASE_COMUNITARIA e a receita da cabine (receitaDaCabine), o sorteio da 4D e a regra do mundo; o Interiores.ambientes não muda (o cômodo
	 * segue PRACA para o loot e as receitas de sempre: a de 2 células não põe nada).
	 */
	static void cabines(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (p.tipo() != Predio.Tipo.PRACA && p.tipo() != Predio.Tipo.PARQUE) {
			return;
		}
		Obras4R.Retangulo4R cab = Obras4R.cabine(p, v);
		if (cab == null) {
			return;
		}
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (p.piso() + c.y != cab.y() || c.tamanho() < 1) {
				continue;
			}
			boolean dentro = true;
			for (int i : c.celulas) {
				int x = p.x0() + i % c.largura;
				int z = p.z0() + i / c.largura;
				dentro &= x >= cab.x0() && x <= cab.x1() && z >= cab.z0() && z <= cab.z1();
			}
			if (!dentro) {
				continue;
			}
			Interiores.Arranjo a = new Interiores.Arranjo(c, p.estado(), false, Interiores4D.sorteio(p.semente(), c, Interiores4D.CHAVE_DA_RECEITA),
					p.frente(), Ambiente.BASE_COMUNITARIA);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			receitaDaCabine(a, v);
			Interiores4S.regraDoMundo(v, a);
			salas[k] = new Interiores.Sala(a, p, salas[k] != null ? salas[k].v : v, Ambiente.BASE_COMUNITARIA);
			salas[k].semQuadroNoAr();
		}
	}

	/**
	 * A RECEITA DA CABINE (2 células): na de dentro (a que não é a da porta), o balcão ou a central de rádio (50%), encostado (virado para a
	 * porta); a cadeira na outra, só se ela também não é a da porta (a porta abre). Sem o armário de bombeiro (não é o plantão do quartel).
	 */
	static void receitaDaCabine(Interiores.Arranjo a, Volume v) {
		Comodo c = a.c;
		int[] dist = a.distancias();
		int dentro = -1;
		for (int i : c.celulas) {
			if (a.livre(i % c.largura, i / c.largura) && !v.em(i % c.largura, c.y, i / c.largura).solida() && (dentro < 0 || dist[i] > dist[dentro])) {
				dentro = i;
			}
		}
		if (dentro < 0) {
			return;
		}
		int x = dentro % c.largura;
		int z = dentro / c.largura;
		int rumo = a.paraAEntrada(x, z);
		Mobilia m = a.r.nextDouble() < CENTRAL_NA_CABINE ? Mobilia.CENTRAL_DE_RADIO : Mobilia.BALCAO;
		if (Aeroporto4A.porNaReceita(a, x, z, m, rumo, Interiores4D.gastoOuInteiro(a), m == Mobilia.CENTRAL_DE_RADIO ? a.r.nextInt(3) : 0)) {
			int fx = x + Comodos.DX[rumo];
			int fz = z + Comodos.DZ[rumo];
			if (a.livre(fx, fz) && !c.entrada[fz * c.largura + fx]) {
				Aeroporto4A.porNaReceita(a, fx, fz, Mobilia.CADEIRA_GIRATORIA, (rumo + 2) & 3, Interiores4D.gastoOuInteiro(a), a.r.nextInt(3));
			}
		}
	}

	/**
	 * O refazer da PLATAFORMA da estação e do ARMAZÉM do terminal (as caras novas pelo Ambiente.doNome): cada cômodo da cara refeito só com a
	 * balança (a receita), o sorteio da 4D e a regra do mundo (Interiores4S.regraDoMundo); os outros cômodos não andam.
	 */
	static void daFerrovia(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (p.tipo() != Predio.Tipo.PLATAFORMA && p.tipo() != Predio.Tipo.ARMAZEM) {
			return;
		}
		for (int k = 0; k < comodos.size(); k++) {
			Ambiente a = base[k];
			if (a != Ambiente.PLATAFORMA_DA_ESTACAO && a != Ambiente.ARMAZEM) {
				continue;
			}
			Comodo c = comodos.get(k);
			Interiores.Arranjo arr = new Interiores.Arranjo(c, p.estado(), false, Interiores4D.sorteio(p.semente(), c, Interiores4D.CHAVE_DA_RECEITA),
					p.frente(), a);
			arr.mundoX = p.x0();
			arr.mundoZ = p.z0();
			receita(arr, a, c.tamanho());
			Interiores4S.regraDoMundo(v, arr);
			salas[k] = new Interiores.Sala(arr, p, salas[k] != null ? salas[k].v : v, a);
			salas[k].semQuadroNoAr();
		}
	}

	/** A variante da balança: verde com os pesos, preta sem os pesos (no chão), tombada de costas, a coluna partida, o saco de juta, a preta com os pesos. */
	static int varianteDaBalanca(SplittableRandom r) {
		return Interiores4D.pesos(r, 22, 18, 12, 12, 16, 20);
	}

	// ============================================================================================ o pós-passe

	/** O pós-passe da praça, da escola, da igreja e da estação da 4D no cômodo (com o sorteio da praça da 4D). */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
		SplittableRandom r = q.r;
		Ambiente am = s.ambiente;
		int n = s.c.tamanho();
		switch (am) {
			case QUADRA, PRACA -> {
				boolean escola = am == Ambiente.QUADRA;
				if (escola && p.tipo() != Predio.Tipo.ESCOLA) {
					return;
				}
				if (n >= 12 && r.nextDouble() < (escola ? PNEUS_NA_ESCOLA : PNEUS_NA_PRACA)) {
					pneus(s, q, escola);
				}
				if (p.tipo() == Predio.Tipo.PARQUE && am == Ambiente.PRACA) {
					skatesNaPista(p, s, q);
				}
			}
			case IGREJA -> {
				if (n >= 25) {
					if (r.nextDouble() < CONFESSIONARIO) {
						confessionario(s, q);
					}
					if (r.nextDouble() < VELARIO) {
						velario(s, q);
					}
				}
			}
			case QUARTO -> {
				if (r.nextDouble() < SKATE_NO_QUARTO) {
					int v = new int[] {0, 6, 1, 7, 2, 3, 4, 5}[Interiores4D.pesos(r, 18, 14, 10, 8, 10, 10, 15, 15)];
					Interiores4D.solto(s, q, Mobilia.SKATE, Interiores4D.gastoOuInteiro(q), v);
				}
			}
			case ESCRITORIO -> {
				if (p.tipo() == Predio.Tipo.ESTACAO && r.nextDouble() < BALANCA_NA_ESTACAO) {
					int v = varianteDaBalanca(r);
					if (Interiores4D.encostado(s, q, Mobilia.BALANCA_DECIMAL, Interiores4D.gastoOuInteiro(q), v, 3) == null) {
						Interiores4D.solto(s, q, Mobilia.BALANCA_DECIMAL, Interiores4D.gastoOuInteiro(q), v);
					}
				}
			}
			default -> {
			}
		}
	}

	/**
	 * O do prédio inteiro (depois do pós-passe de todos os cômodos): a MESA DE PINGUE-PONGUE, uma por prédio no máximo (a ficha: "nunca duas
	 * na mesma praça"), no maior cômodo ao ar dele (a quadra da escola, junto do alambrado; a praça, o parque), pelo dado do prédio.
	 */
	static void doPredio(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		int melhor = -1;
		for (int k = 0; k < salas.length; k++) {
			Interiores.Sala s = salas[k];
			if (s != null && (s.ambiente == Ambiente.QUADRA && p.tipo() == Predio.Tipo.ESCOLA || s.ambiente == Ambiente.PRACA) && s.c.tamanho() >= 16
					&& (melhor < 0 || s.c.tamanho() > salas[melhor].c.tamanho())) {
				melhor = k;
			}
		}
		if (melhor < 0) {
			return;
		}
		Interiores.Sala s = salas[melhor];
		boolean escola = s.ambiente == Ambiente.QUADRA;
		double chance = escola ? MESA_NA_ESCOLA : p.tipo() == Predio.Tipo.PARQUE ? MESA_NO_PARQUE : MESA_NA_PRACA;
		if (Interiores4D.dado(p.semente(), CHAVE_DA_MESA) < chance) {
			mesa(s, new Interiores.Arranjo(s.a, Interiores4D.sorteio(p.semente(), s.c, CHAVE_DA_MESA)), escola);
		}
	}

	// ============================================================================================ a mesa e os pneus

	/**
	 * A MESA DE PINGUE-PONGUE (de dois blocos): na praça e no parque, solta, longe das beiradas; na quadra da escola, na BEIRA (junto do
	 * alambrado, ao comprido dele: fora do meio da quadra). Inteira, sem a rede, rachada, sem tinta, o lixo em cima.
	 */
	private static void mesa(Interiores.Sala s, Interiores.Arranjo q, boolean beira) {
		int v = Interiores4D.pesos(q.r, 35, 20, 15, 15, 15);
		Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
		for (int t = 0; t < 16; t++) {
			int i = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
			int w = beira ? ladoDaBeira(s, i, q.r) : -1;
			if (beira ? w < 0 : s.c.paredes[i] != 0 && t < 10) {
				continue;
			}
			// na beira, ao comprido do alambrado (o rumo do de dois blocos corre ao longo dele)
			int rumo = beira ? (w + (q.r.nextBoolean() ? 1 : 3)) & 3 : q.r.nextInt(4);
			if (Interiores4D.porDuplo(s, q, i % s.w, i / s.w, Mobilia.MESA_DE_PINGUE_PONGUE, rumo, e, v)) {
				return;
			}
		}
	}

	/** Um dos lados da BEIRA da célula (a vizinha fora do cômodo: o alambrado da quadra), ao acaso; -1 sem nenhum. */
	private static int ladoDaBeira(Interiores.Sala s, int i, SplittableRandom r) {
		int k0 = r.nextInt(4);
		for (int d = 0; d < 4; d++) {
			int k = (k0 + d) & 3;
			if (!s.c.contem(i % s.w + Comodos.DX[k], i / s.w + Comodos.DZ[k])) {
				return k;
			}
		}
		return -1;
	}

	/** A célula está na beira do lado w (a vizinha desse lado fora do cômodo)? */
	private static boolean naBeira(Interiores.Sala s, int x, int z, int w) {
		return !s.c.contem(x + Comodos.DX[w], z + Comodos.DZ[w]);
	}

	/**
	 * OS PNEUS PINTADOS: a fileira de 3 a 7 células seguidas (no cômodo, livres, no ar do Volume), cada pneu de uma cor (sem repetir a vizinha;
	 * as quase brancas em 15% das fileiras); a reta (os de pé), a minhoca (os deslocados alternados), um que falta (o buraco na fila), um
	 * arrancado deitado ao lado. Com o parquinho no cômodo, uma peça do trio sai antes (a ficha). Na 'beira' (a quadra da escola), a fileira
	 * corre junto do alambrado (cada célula com a parede do mesmo lado).
	 */
	private static void pneus(Interiores.Sala s, Interiores.Arranjo q, boolean beira) {
		SplittableRandom r = q.r;
		int quantos = 3 + r.nextInt(5);
		// a fileira: um começo e um rumo com as células livres
		for (int t = 0; t < 16; t++) {
			int i = s.c.celulas[r.nextInt(s.c.celulas.length)];
			int w = beira ? ladoDaBeira(s, i, r) : -1;
			if (beira && w < 0) {
				continue;
			}
			int rumo = beira ? (w + (r.nextBoolean() ? 1 : 3)) & 3 : r.nextInt(4);
			int x = i % s.w;
			int z = i / s.w;
			List<int[]> fila = new ArrayList<>();
			for (int k = 0; k < quantos; k++) {
				int cx = x + k * Comodos.DX[rumo];
				int cz = z + k * Comodos.DZ[rumo];
				if (!q.livre(cx, cz) || s.emprestada[cz * s.w + cx] || s.v.em(cx, s.c.y, cz).solida()
						|| beira && !naBeira(s, cx, cz, w)) {
					break;
				}
				fila.add(new int[] {cx, cz});
			}
			if (fila.size() < quantos) {
				continue;
			}
			// a peça do trio que sai (a ficha), antes dos pneus
			List<Integer> trio = new ArrayList<>(s.onde(Mobilia.BALANCO));
			trio.addAll(s.onde(Mobilia.ESCORREGADOR));
			trio.addAll(s.onde(Mobilia.GANGORRA));
			if (!trio.isEmpty()) {
				trio.sort(null);
				int j = trio.get(r.nextInt(trio.size()));
				s.a.ocupa[j] = null;
				s.a.variante[j] = 0;
			}
			boolean minhoca = r.nextDouble() < 0.3;
			boolean brancas = r.nextDouble() < 0.15;
			int falta = r.nextDouble() < 0.25 ? 1 + r.nextInt(quantos - 2) : -1;
			int cor = r.nextInt(6);
			for (int k = 0; k < fila.size(); k++) {
				if (k == falta) {
					continue;
				}
				cor = brancas ? 4 : (cor + 1 + r.nextInt(5)) % 6;
				int v = minhoca && k % 2 == 1 ? 6 + cor : cor;
				// o pneu de pé com o aro no plano da fileira (o eixo do modelo é o x: de lado, a fileira de arcos, a minhoca)
				Interiores4D.por(s, q, fila.get(k)[0], fila.get(k)[1], Mobilia.PNEU_PINTADO, rumo, Interiores4D.gastoOuInteiro(q), v);
			}
			// um arrancado, deitado ao lado da fileira (a cor de um que falta)
			if (r.nextDouble() < 0.3) {
				int lado = (rumo + (r.nextBoolean() ? 1 : 3)) & 3;
				int[] c = fila.get(r.nextInt(fila.size()));
				int ax = c[0] + Comodos.DX[lado];
				int az = c[1] + Comodos.DZ[lado];
				if (s.c.contem(ax, az) && !s.v.em(ax, s.c.y, az).solida()) {
					Interiores4D.por(s, q, ax, az, Mobilia.PNEU_PINTADO, r.nextInt(4), Mobilia.Estado.GASTO, 12 + r.nextInt(4));
				}
			}
			return;
		}
	}

	// ============================================================================================ a igreja

	/**
	 * O CONFESSIONÁRIO ao comprido de uma parede lateral da nave: as duas células com a parede do mesmo lado (as costas do modelo, o leste dele,
	 * ficam nela: o rumo é o da parede menos um quarto de volta), longe da entrada (a nave tem a porta na frente e o altar no fundo); a cortina
	 * roxa, a vinho, a rasgada, sem a porta, sem o genuflexório, a madeira rachada; o tombado de costas (v6) com o chão livre atrás das duas
	 * (a parede não está lá: reservado), no meio da nave.
	 */
	private static void confessionario(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		int v = Interiores4D.pesos(r, 24, 20, 14, 12, 12, 10, 8);
		Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
		Mobilia m = Mobilia.CONFESSIONARIO;
		int[] dist = q.distancias();
		List<int[]> lista = new ArrayList<>();
		for (int i : s.c.celulas) {
			int x = i % s.w;
			int z = i / s.w;
			for (int w = 0; w < 4; w++) {
				int rumo = (w + 3) & 3;
				int px = x + Comodos.DX[rumo];
				int pz = z + Comodos.DZ[rumo];
				if (v == 6) {
					// o tombado: as duas células de trás (o lado w) livres, no ar, e as costas sem parede
					int bx = x + Comodos.DX[w];
					int bz = z + Comodos.DZ[w];
					int cx = px + Comodos.DX[w];
					int cz = pz + Comodos.DZ[w];
					if ((s.c.paredes[i] & (1 << w)) == 0 && s.c.contem(px, pz) && q.livre(bx, bz) && q.livre(cx, cz)
							&& !s.v.em(bx, s.c.y, bz).solida() && !s.v.em(cx, s.c.y, cz).solida()) {
						lista.add(new int[] {x, z, rumo, dist[i], r.nextInt(1 << 16), bx, bz, cx, cz});
					}
				} else if ((s.c.paredes[i] & (1 << w)) != 0 && s.c.contem(px, pz) && (s.c.paredes[pz * s.w + px] & (1 << w)) != 0) {
					lista.add(new int[] {x, z, rumo, dist[i], r.nextInt(1 << 16)});
				}
			}
		}
		// as paredes laterais primeiro (a da frente tem a porta, a do fundo o altar), depois as do meio da nave (nem na porta, nem no fundo)
		int frente = q.rumoDaFrente();
		int longe = 0;
		for (int[] c : lista) {
			longe = Math.max(longe, c[3]);
		}
		int fundo = longe;
		lista.sort((a, b) -> {
			int la = lateral(a, frente) ? 0 : 1;
			int lb = lateral(b, frente) ? 0 : 1;
			int ma = Math.abs(2 * a[3] - fundo);
			int mb = Math.abs(2 * b[3] - fundo);
			return la != lb ? Integer.compare(la, lb) : ma != mb ? Integer.compare(ma, mb) : Integer.compare(a[4], b[4]);
		});
		for (int t = 0; t < Math.min(14, lista.size()); t++) {
			int[] c = lista.get(t);
			if (Interiores4D.porDuplo(s, q, c[0], c[1], m, c[2], e, v) || noLugarDoBanco(s, q, c, m, e, v)) {
				if (v == 6) {
					s.c.reservada[c[6] * s.w + c[5]] = true;
					s.c.reservada[c[8] * s.w + c[7]] = true;
				}
				return;
			}
		}
	}

	/**
	 * O CONFESSIONÁRIO NO LUGAR DA PONTA DE UM BANCO (a nave cheia de bancos: a densidade do mundo deixa um a mais, e o de dois blocos pede
	 * dois): uma das duas células com a ponta de um banco de igreja (a outra livre) tira o banco e tenta de novo; sem lugar, o banco volta.
	 */
	private static boolean noLugarDoBanco(Interiores.Sala s, Interiores.Arranjo q, int[] c, Mobilia m, Mobilia.Estado e, int v) {
		int i = c[1] * s.w + c[0];
		int px = c[0] + Comodos.DX[c[2]];
		int pz = c[1] + Comodos.DZ[c[2]];
		if (!s.c.contem(px, pz)) {
			return false;
		}
		int j = pz * s.w + px;
		int banco = s.de(i, Mobilia.BANCO_DE_IGREJA) && q.livre(px, pz) ? i : s.de(j, Mobilia.BANCO_DE_IGREJA) && q.livre(c[0], c[1]) ? j : -1;
		if (banco < 0) {
			return false;
		}
		Mobilia.Estado antes = s.a.estado[banco];
		int rumo = s.a.rumo[banco];
		int variante = s.a.variante[banco];
		s.a.ocupa[banco] = null;
		if (Interiores4D.porDuplo(s, q, c[0], c[1], m, c[2], e, v)) {
			return true;
		}
		s.a.ocupa[banco] = Mobilia.BANCO_DE_IGREJA;
		s.a.estado[banco] = antes;
		s.a.rumo[banco] = rumo;
		s.a.variante[banco] = variante;
		return false;
	}

	/** O confessionário corre ao longo de uma parede lateral (o rumo dele, o da fileira das duas células, é o da frente da nave ou o oposto)? */
	private static boolean lateral(int[] c, int frente) {
		return (c[2] & 1) == (frente & 1);
	}

	/**
	 * O VELÁRIO encostado perto da porta (a até 4 passos) ou no fundo: cheio de tocos, vazio, tombado com os copinhos quebrados, as velas no
	 * chão sem a estante; a FULIGEM na parede em cima dele (40%: o CIMA, na mesma célula; a cera escorrida com as velas no chão).
	 */
	private static void velario(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		int v = Interiores4D.pesos(r, 42, 26, 16, 16);
		Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
		int[] posto = Interiores4D.encostado(s, q, Mobilia.VELARIO, e, v, r.nextBoolean() ? 4 : -1);
		if (posto == null || r.nextDouble() >= FULIGEM) {
			return;
		}
		int i = posto[1] * s.w + posto[0];
		int f = v == 3 ? 2 : r.nextInt(2);
		s.naParedeEm(i, Mobilia.FULIGEM_NA_PAREDE, posto[2], f, q);
	}

	// ============================================================================================ a pista de skate

	/**
	 * OS SKATES NA PISTA (o contrato da 4R: o piso da pista no mundo; as células de concreto livres são do cômodo PRACA do parque): de 1 a 3,
	 * nas células do cômodo dentro do retângulo, no ar do Volume: de rodas no chão, de cabeça para baixo, partido, sem as rodas, os patins, o
	 * capacete.
	 */
	private static void skatesNaPista(Predio p, Interiores.Sala s, Interiores.Arranjo q) {
		Obras4R.Retangulo4R pista = Obras4R.pistaDeSkate(p, s.v);
		if (pista == null) {
			return;
		}
		List<Integer> dela = new ArrayList<>();
		for (int i : s.c.celulas) {
			int x = p.x0() + i % s.w;
			int z = p.z0() + i / s.w;
			if (x >= pista.x0() && x <= pista.x1() && z >= pista.z0() && z <= pista.z1() && p.piso() + s.c.y == pista.y()
					&& !s.v.em(i % s.w, s.c.y, i / s.w).solida()) {
				dela.add(i);
			}
		}
		SplittableRandom r = q.r;
		for (int k = 1 + r.nextInt(3); k > 0 && !dela.isEmpty(); k--) {
			int v = new int[] {0, 6, 1, 7, 2, 3, 4, 5}[Interiores4D.pesos(r, 18, 14, 12, 8, 12, 12, 12, 12)];
			for (int t = 0; t < 6 && !dela.isEmpty(); t++) {
				int i = dela.remove(r.nextInt(dela.size()));
				if (Interiores4D.por(s, q, i % s.w, i / s.w, Mobilia.SKATE, r.nextInt(4), Interiores4D.gastoOuInteiro(q), v)) {
					break;
				}
			}
		}
	}
}
