package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A BASE POR DENTRO DA 4A (a decoração parte 3, a onda 4, a frente 4A, 06/11/2026; a lista §3.3; as fichas MI 3, 8, 20 e 26 e os cortes da 2A
 * e da 2S: a central militar na sala de rádio, o baú de madeira crua; ⚑ os números são proposta do agente, para o dono julgar nas fotos). Um
 * PÓS-PASSE com o sorteio próprio (o SAL daqui), em cada cômodo da base, depois do da 2S (o InterioresDaBase.local): só ACRESCENTA (o
 * caldeirão, a plataforma, o console, a central militar) e TROCA NO LUGAR a variante (o armário de aço do soldado, o baú de madeira crua). A
 * chave é a RegraDa4A: na regra de antes e no mundo sem a parte 3, nada daqui.
 * <ul>
 * <li>o REFEITÓRIO (o térreo do "refeitorio"): o CALDEIRÃO BASCULANTE na parede da cozinha (50%: ao lado do fogão industrial, 1 ou o par);
 * também no refeitório do presídio e no da indústria (30%: parteTres e o Industria4A);</li>
 * <li>o HANGAR DO CAÇA e a GARAGEM: a PLATAFORMA DE MANUTENÇÃO (60% e 40%): ao lado do caça (a beira do meio reservado, virada para ele) ou
 * encostada na parede; no hangar do caça, também o MACACO DE AVIÃO (30%);</li>
 * <li>a TORRE (a cabine): o CONSOLE DE RADAR (80%, 1 ou 2, as costas no vidro); a SALA DE RÁDIO: o console (25%) e a CENTRAL DE RÁDIO MILITAR
 * (as variantes 3 e 4 da 2A, 50%: o corte da 2A);</li>
 * <li>o ALOJAMENTO, a SALA DE RÁDIO e a GARAGEM: o ARMÁRIO DO SOLDADO (a variante oliva do armário de aço: a base 6 no guardado): fechado com
 * o porta-cadeado, aberto e revirado, arrombado; o cinza de antes fica em parte deles; o BAÚ DE MADEIRA CRUA (o corte da 2S: a variante do
 * baú de pé de cama, 12% dos fechados).</li>
 * </ul>
 */
public final class Base4A {
	/** O sal da 4A nas bases (o sorteio próprio de cada cômodo, à parte do de antes e do da 2S; único no SaisTest). */
	static final long SAL = 0xBA5E_DEC0_4A00_0003L;

	/** Os ambientes de cada item da 4A nas bases (e no refeitório do presídio e da indústria). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.CALDEIRAO_BASCULANTE, EnumSet.of(Ambiente.REFEITORIO)),
			Map.entry(Mobilia.PLATAFORMA_DE_MANUTENCAO, EnumSet.of(Ambiente.HANGAR_DO_CACA, Ambiente.GARAGEM_MILITAR)),
			Map.entry(Mobilia.CONSOLE_DE_RADAR, EnumSet.of(Ambiente.TORRE_DA_BASE, Ambiente.SALA_DE_RADIO)),
			Map.entry(Mobilia.MACACO_DE_AVIAO, EnumSet.of(Ambiente.HANGAR_DO_CACA)),
			Map.entry(Mobilia.CENTRAL_DE_RADIO, EnumSet.of(Ambiente.SALA_DE_RADIO)),
			// o corte da 1F: os miúdos de verdade (a latinha, a PET, o jornal) dentro dos cômodos da base
			Map.entry(Mobilia.LATINHA, EnumSet.of(Ambiente.ALOJAMENTO, Ambiente.REFEITORIO, Ambiente.GARAGEM_MILITAR, Ambiente.SALA_DE_RADIO,
					Ambiente.HANGAR_DO_CACA)),
			Map.entry(Mobilia.GARRAFA_PET, EnumSet.of(Ambiente.ALOJAMENTO, Ambiente.REFEITORIO, Ambiente.GARAGEM_MILITAR, Ambiente.SALA_DE_RADIO,
					Ambiente.HANGAR_DO_CACA)),
			Map.entry(Mobilia.JORNAL_NO_CHAO, EnumSet.of(Ambiente.ALOJAMENTO, Ambiente.REFEITORIO, Ambiente.SALA_DE_RADIO)));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	static final double CALDEIRAO_NA_BASE = 0.50;
	static final double CALDEIRAO_NO_PRESIDIO = 0.30;
	static final double PAR_DE_CALDEIROES = 0.30;
	static final double PLATAFORMA_NO_HANGAR = 0.60;
	static final double PLATAFORMA_NA_GARAGEM = 0.40;
	static final double MACACO_NO_HANGAR_DO_CACA = 0.30;
	static final double CONSOLE_NA_TORRE = 0.80;
	static final double CONSOLE_NA_SALA = 0.25;
	static final double CENTRAL_MILITAR = 0.50;
	/** O armário do soldado (a variante oliva) nos armários de aço do alojamento; nos da sala de rádio e da garagem, metade. */
	static final double OLIVA_NO_ALOJAMENTO = 0.85;
	static final double OLIVA_NO_RESTO = 0.50;
	static final double BAU_DE_MADEIRA_CRUA = 0.12;
	/** Os miúdos de verdade (o corte da 1F) por cômodo da base. */
	static final double MIUDOS_DE_VERDADE = 0.25;

	private Base4A() {
	}

	/** O sorteio da 4A no cômodo da base (pela semente da base, a parte e o cômodo: os de antes não andam). */
	static SplittableRandom sorteio(long semente, int indice, com.devilsden.decoracao.Comodos.Comodo c) {
		return new SplittableRandom(com.devilsden.ruinas.povoado.Povoados.mistura(semente ^ SAL ^ (indice + 1) * 0x9E3779B97F4A7C15L
				^ ((long) c.y << 32 ^ c.celulas[0]) * 0x2545_F491_4F6C_DD1DL));
	}

	/**
	 * O PÓS-PASSE DA 4A num cômodo da base (no InterioresDaBase.local, depois do da 2S), no Arranjo do cômodo com o sorteio da 4A; 'deParede':
	 * as células com um de parede (o extintor, o relógio: o alto e o que passa do bloco ficam longe delas).
	 */
	static void noComodo(Interiores.Arranjo q, Volume v, Ambiente a, Set<Integer> deParede) {
		SplittableRandom r = q.r;
		int n = q.c.tamanho();
		switch (a) {
			case REFEITORIO -> {
				if (n >= 12 && r.nextDouble() < CALDEIRAO_NA_BASE) {
					caldeirao(null, q, v, deParede);
				}
			}
			case HANGAR_DO_CACA -> {
				if (r.nextDouble() < PLATAFORMA_NO_HANGAR) {
					for (int k = 1 + r.nextInt(2); k > 0; k--) {
						plataformaPertoDoVeiculo(q, v, deParede);
					}
				}
				if (r.nextDouble() < MACACO_NO_HANGAR_DO_CACA) {
					macacoPertoDoVeiculo(q, v, deParede);
				}
			}
			case GARAGEM_MILITAR -> {
				if (r.nextDouble() < PLATAFORMA_NA_GARAGEM) {
					plataformaPertoDoVeiculo(q, v, deParede);
				}
				oliva(q, OLIVA_NO_RESTO);
			}
			case TORRE_DA_BASE -> {
				if (n >= 12 && r.nextDouble() < CONSOLE_NA_TORRE) {
					consoles(q, v, deParede, 1 + r.nextInt(2));
				}
			}
			case SALA_DE_RADIO -> {
				if (r.nextDouble() < CONSOLE_NA_SALA) {
					consoles(q, v, deParede, 1);
				}
				if (n >= 8 && r.nextDouble() < CENTRAL_MILITAR) {
					centralMilitar(q, v, deParede);
				}
				oliva(q, OLIVA_NO_RESTO);
			}
			case ALOJAMENTO -> {
				oliva(q, OLIVA_NO_ALOJAMENTO);
				madeiraCrua(q);
			}
			default -> {
			}
		}
		if (ONDE.get(Mobilia.LATINHA).contains(a) && n >= 6 && r.nextDouble() < MIUDOS_DE_VERDADE) {
			for (int k = 1 + r.nextInt(2); k > 0; k--) {
				double u = r.nextDouble();
				Mobilia m = u < 0.45 ? Mobilia.LATINHA : u < 0.75 ? Mobilia.GARRAFA_PET : Mobilia.JORNAL_NO_CHAO;
				if (!ONDE.get(m).contains(a)) {
					m = Mobilia.LATINHA;
				}
				for (int t = 0; t < 10; t++) {
					int i = q.c.celulas[r.nextInt(q.c.celulas.length)];
					if (!deParede.contains(i) && Aeroporto4A.por(null, q, i % q.w, i / q.w, m, r.nextInt(4), Mobilia.Estado.GASTO,
							LixoNasRuas.varianteDoDado(m, r.nextDouble()))) {
						break;
					}
				}
			}
		}
	}

	/** O pós-passe da 4A num cômodo de prédio (o refeitório do presídio: o caldeirão). */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q) {
		if (s.ambiente == Ambiente.REFEITORIO && p.tipo().name().equals("PRESIDIO") && s.c.tamanho() >= 12 && q.r.nextDouble() < CALDEIRAO_NO_PRESIDIO) {
			caldeirao(s, q, s.v, Set.of());
		}
	}

	/** A célula livre e a de cima no Volume (o que passa do bloco), fora das que têm um de parede. */
	private static boolean cabe(Interiores.Arranjo q, Volume v, Set<Integer> deParede, int x, int z, Mobilia m) {
		int i = z * q.w + x;
		return q.c.contem(x, z) && q.livre(x, z) && !deParede.contains(i) && (!m.passaDoBloco() || !v.em(x, q.c.y + 1, z).solida());
	}

	/** A variante do caldeirão: de pé com a tampa aberta 45%, basculado 20%, sem a tampa 15%, sem o volante 10%, basculado até o fim 10%. */
	static int varianteDoCaldeirao(SplittableRandom r) {
		return Aeroporto4A.pesos(r, 45, 20, 15, 10, 10);
	}

	/**
	 * O CALDEIRÃO BASCULANTE (MI 8) na parede da cozinha do refeitório: ao lado do fogão industrial (o mesmo encosto), senão numa parede livre;
	 * o par emendado (30%). Seco. 's' é a sala do prédio (o presídio) ou null (a base).
	 */
	static boolean caldeirao(Interiores.Sala s, Interiores.Arranjo q, Volume v, Set<Integer> deParede) {
		SplittableRandom r = q.r;
		List<int[]> lugares = new ArrayList<>();
		List<int[]> todos = q.encostos(false);
		for (int[] e : todos) {
			for (int k = 0; k < 4; k++) {
				int nx = e[0] + Comodos.DX[k];
				int nz = e[1] + Comodos.DZ[k];
				if (q.c.contem(nx, nz) && q.ocupa[nz * q.w + nx] == Mobilia.FOGAO_INDUSTRIAL) {
					lugares.add(e);
				}
			}
		}
		if (lugares.isEmpty()) {
			lugares = todos;
		}
		java.util.Collections.shuffle(lugares, new java.util.Random(r.nextLong()));
		for (int[] e : lugares) {
			int i = e[1] * q.w + e[0];
			if (s != null && s.emprestada[i] || !cabe(q, v, deParede, e[0], e[1], Mobilia.CALDEIRAO_BASCULANTE)) {
				continue;
			}
			if (Aeroporto4A.por(s, q, e[0], e[1], Mobilia.CALDEIRAO_BASCULANTE, e[2], Aeroporto4A.gastoOuInteiro(q), varianteDoCaldeirao(r))) {
				if (r.nextDouble() < PAR_DE_CALDEIROES) {
					int lado = (e[2] + (r.nextBoolean() ? 1 : 3)) & 3;
					int x = e[0] + Comodos.DX[lado];
					int z = e[1] + Comodos.DZ[lado];
					if (cabe(q, v, deParede, x, z, Mobilia.CALDEIRAO_BASCULANTE) && (q.c.paredes[z * q.w + x] & (1 << ((e[2] + 2) & 3))) != 0
							&& (s == null || !s.emprestada[z * q.w + x])) {
						Aeroporto4A.por(s, q, x, z, Mobilia.CALDEIRAO_BASCULANTE, e[2], Aeroporto4A.gastoOuInteiro(q), r.nextDouble() < 0.7 ? 0 : 2);
					}
				}
				return true;
			}
		}
		return false;
	}

	/**
	 * A PLATAFORMA perto do veículo do desenho (o caça, o caminhão: a beira das células reservadas do meio, virada para ele: "ao lado do nariz
	 * ou da asa"), senão encostada na parede; a tombada de lado em 10% (com a célula da frente livre).
	 */
	static boolean plataformaPertoDoVeiculo(Interiores.Arranjo q, Volume v, Set<Integer> deParede) {
		SplittableRandom r = q.r;
		List<int[]> beira = new ArrayList<>();
		for (int i : q.c.celulas) {
			int x = i % q.w;
			int z = i / q.w;
			if (q.c.reservada[i] || q.c.entrada[i]) {
				continue;
			}
			for (int k = 0; k < 4; k++) {
				int nx = x + Comodos.DX[k];
				int nz = z + Comodos.DZ[k];
				if (q.c.contem(nx, nz) && q.c.reservada[nz * q.w + nx] && !q.c.entrada[nz * q.w + nx]) {
					beira.add(new int[] {x, z, k});
				}
			}
		}
		java.util.Collections.shuffle(beira, new java.util.Random(r.nextLong()));
		for (int[] e : beira) {
			if (cabe(q, v, deParede, e[0], e[1], Mobilia.PLATAFORMA_DE_MANUTENCAO)
					&& Aeroporto4A.por(null, q, e[0], e[1], Mobilia.PLATAFORMA_DE_MANUTENCAO, e[2], Aeroporto4A.gastoOuInteiro(q),
							Aeroporto4A.varianteDaPlataforma(r))) {
				return true;
			}
		}
		List<int[]> encostos = q.encostos(false);
		java.util.Collections.shuffle(encostos, new java.util.Random(r.nextLong()));
		boolean tombada = r.nextDouble() < 0.10;
		for (int[] e : encostos) {
			int va = tombada ? 4 : Aeroporto4A.varianteDaPlataforma(r);
			if (cabe(q, v, deParede, e[0], e[1], Mobilia.PLATAFORMA_DE_MANUTENCAO) && (va != 4 || frenteNoAr(q, v, e))
					&& Aeroporto4A.por(null, q, e[0], e[1], Mobilia.PLATAFORMA_DE_MANUTENCAO, e[2], Aeroporto4A.gastoOuInteiro(q), va)) {
				return true;
			}
		}
		return false;
	}

	/** A célula da frente do posto ({x, z, rumo}) tem o ar no Volume (o tombado comprido avança nela). */
	private static boolean frenteNoAr(Interiores.Arranjo q, Volume v, int[] e) {
		int fx = e[0] + Comodos.DX[e[2]];
		int fz = e[1] + Comodos.DZ[e[2]];
		return !v.em(fx, q.c.y, fz).solida() && !v.em(e[0], q.c.y + 1, e[1]).solida();
	}

	/** O MACACO perto do caça (a beira do meio reservado, o aberto ou o erguido), no hangar do caça. */
	static boolean macacoPertoDoVeiculo(Interiores.Arranjo q, Volume v, Set<Integer> deParede) {
		SplittableRandom r = q.r;
		List<Integer> beira = new ArrayList<>();
		for (int i : q.c.celulas) {
			int x = i % q.w;
			int z = i / q.w;
			if (q.c.reservada[i]) {
				continue;
			}
			for (int k = 0; k < 4; k++) {
				int nx = x + Comodos.DX[k];
				int nz = z + Comodos.DZ[k];
				if (q.c.contem(nx, nz) && q.c.reservada[nz * q.w + nx] && !q.c.entrada[nz * q.w + nx]) {
					beira.add(i);
					break;
				}
			}
		}
		java.util.Collections.shuffle(beira, new java.util.Random(r.nextLong()));
		for (int i : beira) {
			int x = i % q.w;
			int z = i / q.w;
			if (cabe(q, v, deParede, x, z, Mobilia.MACACO_DE_AVIAO)
					&& Aeroporto4A.por(null, q, x, z, Mobilia.MACACO_DE_AVIAO, r.nextInt(4), Aeroporto4A.gastoOuInteiro(q), r.nextDouble() < 0.5 ? 0 : 1)) {
				return true;
			}
		}
		return false;
	}

	/** Os consoles de radar nas paredes (ou no vidro) da cabine da torre e da sala de rádio, virados para dentro. */
	static int consoles(Interiores.Arranjo q, Volume v, Set<Integer> deParede, int quantos) {
		SplittableRandom r = q.r;
		List<int[]> lista = new ArrayList<>();
		for (int i : q.c.celulas) {
			int x = i % q.w;
			int z = i / q.w;
			int lados = q.c.paredes[i] | q.c.vidros[i];
			if (lados == 0 || !cabe(q, v, deParede, x, z, Mobilia.CONSOLE_DE_RADAR)) {
				continue;
			}
			for (int k = 0; k < 4; k++) {
				if ((lados & (1 << k)) != 0) {
					lista.add(new int[] {x, z, (k + 2) & 3});
				}
			}
		}
		java.util.Collections.shuffle(lista, new java.util.Random(r.nextLong()));
		int postos = 0;
		for (int[] e : lista) {
			if (postos >= quantos) {
				break;
			}
			if (!cabe(q, v, deParede, e[0], e[1], Mobilia.CONSOLE_DE_RADAR)) {
				continue;
			}
			Mobilia.Estado est = q.r.nextDouble() < 0.12 ? Mobilia.Estado.TOMBADO : Aeroporto4A.gastoOuInteiro(q);
			if (Aeroporto4A.por(null, q, e[0], e[1], Mobilia.CONSOLE_DE_RADAR, e[2], est, Aeroporto4A.varianteDoConsole(r))) {
				postos++;
			}
		}
		return postos;
	}

	/** A CENTRAL DE RÁDIO MILITAR (a 2A desenhou as variantes 3 e 4: oliva com a chave de Morse, saqueada) numa parede da sala de rádio. */
	static boolean centralMilitar(Interiores.Arranjo q, Volume v, Set<Integer> deParede) {
		List<int[]> encostos = q.encostos(false);
		java.util.Collections.shuffle(encostos, new java.util.Random(q.r.nextLong()));
		for (int[] e : encostos) {
			if (cabe(q, v, deParede, e[0], e[1], Mobilia.CENTRAL_DE_RADIO)
					&& Aeroporto4A.por(null, q, e[0], e[1], Mobilia.CENTRAL_DE_RADIO, e[2], Aeroporto4A.gastoOuInteiro(q), q.r.nextDouble() < 0.6 ? 3 : 4)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O ARMÁRIO DO SOLDADO (MI 3): cada armário de aço do cômodo vira o oliva com a chance dada (o resto fica o cinza de antes): fechado com o
	 * porta-cadeado 60%, aberto e revirado 28%, arrombado 12%; o que a 2S abriu (a partida às pressas) vira o oliva aberto (o estado aberto do
	 * bloco é o desenho de antes, o cinza: o oliva aberto é a variante).
	 */
	static void oliva(Interiores.Arranjo q, double chance) {
		for (int i : q.c.celulas) {
			if (q.ocupa[i] != Mobilia.ARMARIO_DE_ACO || q.variante[i] != 0) {
				continue;
			}
			boolean aberto = q.estado[i] == Mobilia.Estado.ABERTO;
			if (q.r.nextDouble() >= chance && !aberto) {
				continue;
			}
			int v = aberto ? 2 : 1 + Aeroporto4A.pesos(q.r, 60, 28, 12);
			q.variante[i] = v;
			if (q.estado[i] == Mobilia.Estado.ABERTO || q.estado[i] == Mobilia.Estado.QUEBRADO) {
				q.estado[i] = Mobilia.Estado.GASTO;
			}
		}
	}

	/** O BAÚ DE MADEIRA CRUA (o corte da 2S; a base 6): 12% dos baús de pé de cama fechados (o inteiro e o gasto) viram o de madeira crua. */
	static void madeiraCrua(Interiores.Arranjo q) {
		for (int i : q.c.celulas) {
			if (q.ocupa[i] == Mobilia.BAU_DE_PE_DE_CAMA && q.variante[i] == 0
					&& (q.estado[i] == Mobilia.Estado.INTEIRO || q.estado[i] == Mobilia.Estado.GASTO) && q.r.nextDouble() < BAU_DE_MADEIRA_CRUA) {
				q.variante[i] = 1;
			}
		}
	}
}
