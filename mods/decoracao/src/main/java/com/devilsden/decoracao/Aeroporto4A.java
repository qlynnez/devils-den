package com.devilsden.decoracao;

import java.util.ArrayList;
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
 * O AEROPORTO POR DENTRO DA 4A (a decoração parte 3, a onda 4, a frente 4A, 06/11/2026; a lista §3.5 e §3.3; as fichas AE 4, 7, 10, 17, 18,
 * 19, 20, 24, 28, 35 e MI 20 e 26; ⚑ os números são proposta do agente, para o dono julgar nas fotos). A chave é a RegraDa4A: na regra de antes
 * e no mundo sem a parte 3, nada daqui, e as digitais de antes saem exatas.
 * <ul>
 * <li>O CORTE DAS ALAS DE CIMA (cortar; o terminal do desenho não tem lojas de parede: a ala é um salão só): a IMIGRAÇÃO (todo internacional
 * com a ala da escada: a faixa da ponta dela, do alto da escada até 10 adiante, com a fileira de cabines de través e a fila na frente), o
 * FREE SHOP (60% dos internacionais: um canto de 10 × 12 colado na parede da fachada, depois da imigração) e a REVISTARIA (35% dos terminais,
 * o regional também: um canto de 6 × 8 na parede da fachada da outra ala). Os pedaços vão no FIM da lista e são refeitos com o sorteio da 4A
 * (Interiores4A.refazer); a ala fica no lugar dela, menor, com os móveis de antes fora dos pedaços (as receitas de sempre leem a lista sem o
 * corte: semCorte, e nada delas anda);</li>
 * <li>O PÓS-PASSE do terminal (parteTres e doTerminal): a MÁQUINA DE EMBALAR perto da porta do saguão (55% dos internacionais, 35% dos
 * regionais; uma por terminal), o GUARDA-VOLUMES na parede do saguão ou da restituição (50% dos terminais; o baú do loot vira ele em 60%: o
 * Guardados), a PASSARELA ROLANTE na ala da espera do internacional (50%), o MEDIDOR DE BAGAGEM em 40% dos portões (ao lado do balcão do
 * portão ou da porta; até 3 por terminal), a MOCHILA (na espera, na restituição e na fila do último voo), a CAIXA DESPACHADA (25% das
 * caixas do terminal e mais algumas na restituição) e o CARRINHO DE BEBÊ na fila do último voo (só no terminal sem nenhum);</li>
 * <li>O HANGAR: o MACACO DE AVIÃO (60% dos hangares grandes, 30% dos hangarzinhos; o erguido DEBAIXO DA ASA é a conta do mundo, no hangar
 * com o avião: debaixoDasAsas) e a PLATAFORMA DE MANUTENÇÃO (30%); a TORRE: o CONSOLE DE RADAR nas salas de controle (40%), virado para
 * dentro, as costas no vidro;</li>
 * <li>A MOCHILA também na sala de aula e no quarto (o mínimo: um acréscimo no pós-passe; as receitas da casa e da escola são da 3D e da 4D).</li>
 * </ul>
 */
public final class Aeroporto4A {
	/** O sal da 4A no aeroporto (o sorteio próprio de cada cômodo e os dados do prédio; único no SaisTest). */
	static final long SAL = 0x4A4A_DEC0_3000_4A01L;
	static final long CHAVE_DA_RECEITA = 0x4A01L;
	static final long CHAVE_DO_POS_PASSE = 0x4A02L;
	static final long CHAVE_DO_TERMINAL = 0x4A03L;

	/** Os ambientes de cada item da 4A no aeroporto, na casa e na escola (a complementaridade: o Frente4ATest reprova o item fora da lista dele). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.ESTEIRA_ROLANTE_PLANA, EnumSet.of(Ambiente.ESPERA)),
			Map.entry(Mobilia.MAQUINA_DE_EMBALAR_MALAS, EnumSet.of(Ambiente.SAGUAO)),
			Map.entry(Mobilia.GUARDA_VOLUMES, EnumSet.of(Ambiente.SAGUAO, Ambiente.RESTITUICAO)),
			Map.entry(Mobilia.TORRE_DE_PERFUMES, EnumSet.of(Ambiente.FREE_SHOP)),
			Map.entry(Mobilia.EXPOSITOR_DE_REVISTAS, EnumSet.of(Ambiente.REVISTARIA)),
			Map.entry(Mobilia.CABINE_DE_IMIGRACAO, EnumSet.of(Ambiente.IMIGRACAO)),
			Map.entry(Mobilia.MACACO_DE_AVIAO, EnumSet.of(Ambiente.HANGAR)),
			Map.entry(Mobilia.MEDIDOR_DE_BAGAGEM, EnumSet.of(Ambiente.ESPERA)),
			Map.entry(Mobilia.MOCHILA, EnumSet.of(Ambiente.SAGUAO, Ambiente.ESPERA, Ambiente.RESTITUICAO, Ambiente.IMIGRACAO, Ambiente.ESCOLA,
					Ambiente.QUARTO, Ambiente.QUARTO_DE_CRIANCA)),
			// a do hangar civil e a do console da torre civil (a base 4A tem as dela, no Base4A.ONDE)
			Map.entry(Mobilia.PLATAFORMA_DE_MANUTENCAO, EnumSet.of(Ambiente.HANGAR)),
			Map.entry(Mobilia.CONSOLE_DE_RADAR, EnumSet.of(Ambiente.ESCRITORIO_DA_INDUSTRIA)),
			// os de antes que a 4A põe nos pedaços dela (o caixa, as revistas no pé do expositor, a fila da imigração, a cesta do free shop)
			Map.entry(Mobilia.REVISTAS, EnumSet.of(Ambiente.REVISTARIA)),
			// a fila da imigração (o organizador de fita da 2A; os papéis da parte 2 vão no Interiores.ONDE)
			Map.entry(Mobilia.ORGANIZADOR_DE_FILA, EnumSet.of(Ambiente.IMIGRACAO)));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	/** O baú do saguão e da restituição que vira o guarda-volumes, com o loot (a ficha AE 17: 60%; o resto, o armário de aço de hoje). */
	static final double GUARDA_VOLUMES_NO_LOOT = 0.60;
	static final double MAQUINA_NO_INTERNACIONAL = 0.55;
	static final double MAQUINA_NO_REGIONAL = 0.35;
	/** A mala e a caixa embrulhadas soltas pelo saguão (o terminal com a máquina). */
	static final double EMBRULHADAS_SOLTAS = 0.35;
	static final double GUARDA_VOLUMES = 0.50;
	static final double PASSARELA = 0.50;
	static final double MEDIDOR_NO_PORTAO = 0.40;
	/** O carrinho de bebê na fila do último voo (o corte da 2A). */
	static final double CARRINHO_NA_FILA = 0.6;
	static final int MEDIDORES_POR_TERMINAL = 3;
	/** A imigração em todo internacional com a ala da escada (o que define o internacional: a ficha AE 20, 100%). */
	static final double IMIGRACAO = 1.0;
	static final double FREE_SHOP = 0.60;
	static final double REVISTARIA = 0.35;
	static final double MACACO_NO_HANGAR = 0.60;
	static final double MACACO_NO_HANGARZINHO = 0.30;
	static final double PLATAFORMA_NO_HANGAR = 0.30;
	/**
	 * O macaco ERGUIDO DEBAIXO DA ASA (a variante 5, a sapata no alto; a cena do motor no berço da 2C): no hangar COM O AVIÃO (o plano dos
	 * aviões dos Carros), em 60% deles (o avião parado no hangar está em manutenção), 1 ou 2 debaixo da asa ou da barriga (a célula do avião
	 * a 2 blocos do chão, o ar até ela): a conta do mundo (debaixoDasAsas), não a do prédio (a conta do prédio não sabe do avião).
	 */
	static final double MACACO_DEBAIXO_DA_ASA = 0.60;
	/** Os macacos debaixo da asa de cada hangar, guardados pela semente do hangar (o Mobiliar pede por chunk). */
	private static final java.util.Map<Long, List<Interiores.Movel>> ASAS = new java.util.concurrent.ConcurrentHashMap<>();
	static final double CONSOLE_NA_TORRE = 0.40;
	static final double CAIXA_DESPACHADA = 0.25;
	static final double CAIXAS_NA_RESTITUICAO = 0.35;
	static final double MOCHILA_NA_ESPERA = 0.25;
	static final double MOCHILA_NA_RESTITUICAO = 0.20;
	static final double MOCHILA_NA_SALA_DE_AULA = 0.25;
	static final double MOCHILA_NO_QUARTO = 0.12;
	static final double MOCHILA_NO_QUARTO_DE_CRIANCA = 0.40;
	/** A ala de cima que se corta (o salão da espera; menor que isto, nenhum pedaço). */
	static final int ALA_MINIMA = 160;
	/** O hangar grande (o resto é o hangarzinho). */
	static final int HANGAR_GRANDE = 300;

	private Aeroporto4A() {
	}

	/** Um dado de 0 a 1 da 4A pela semente do prédio e a chave. */
	static double dado(long semente, long chave) {
		return Interiores.dado(semente, SAL, chave);
	}

	/** O sorteio da 4A num cômodo (a chave diz qual). */
	static SplittableRandom sorteio(long semente, Comodo c, long chave) {
		return new SplittableRandom(Povoados.mistura(semente ^ SAL ^ chave * 0x2545_F491_4F6C_DD1DL ^ Interiores.chaveDoComodo(c) * 0x9E3779B97F4A7C15L));
	}

	/** O sorteio por pesos: devolve o índice (os pesos não precisam somar 1). */
	static int pesos(SplittableRandom r, double... p) {
		double soma = 0;
		for (double q : p) {
			soma += q;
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

	/** A cor do guarda-volumes do terminal (a do loot e a da parede: cinza 45%, laranja 30%, azul 25%). */
	static int corDoGuardaVolumes(Predio p) {
		double u = dado(p.semente(), 0x6A17_0001L);
		return u < 0.45 ? 0 : u < 0.75 ? 1 : 2;
	}

	/** A cor do medidor de bagagem do terminal (a da companhia: o azul, o vermelho, o amarelo, o cinza). */
	static int corDoMedidor(Predio p) {
		return (int) (dado(p.semente(), 0x6A17_0002L) * 4);
	}

	/**
	 * Põe sem a conta da densidade (o pós-passe acrescenta ao cômodo cheio, como o da 3I na indústria): a célula livre do cômodo, o caminho
	 * aberto, o bloco de cima livre no Volume para o que passa de 1 bloco (a regra do mundo: o Mobiliar.ondePor). Devolve se pôs.
	 */
	static boolean por(Interiores.Sala s, Interiores.Arranjo a, int x, int z, Mobilia m, int rumo, Mobilia.Estado e, int variante) {
		if (!a.livre(x, z) || s != null && s.emprestada[z * a.w + x]) {
			return false;
		}
		// a densidade do mundo no prédio (com a sala do Interiores; sem ela, a base e a indústria, que têm as regras delas)
		if (s != null && !m.passavel() && !Interiores4A.cabe(s, a)) {
			return false;
		}
		if (s != null && (m.precisaDoDeCima() || m.avancaNaFrente(variante)) && s.v.em(x, a.c.y + 1, z).solida()) {
			return false;
		}
		if (m.avancaNaFrente(variante)) {
			int fx = x + Comodos.DX[rumo & 3];
			int fz = z + Comodos.DZ[rumo & 3];
			if (!a.livre(fx, fz) || s != null && (s.emprestada[fz * a.w + fx] || s.v.em(fx, a.c.y, fz).solida())) {
				return false;
			}
		}
		int i = z * a.w + x;
		a.ocupa[i] = m;
		a.rumo[i] = rumo & 3;
		if (!m.passavel()) {
			if (!a.caminho()) {
				a.ocupa[i] = null;
				return false;
			}
			a.postos++;
		}
		a.estado[i] = e;
		a.variante[i] = variante;
		if (m.avancaNaFrente(variante)) {
			a.c.reservada[(z + Comodos.DZ[rumo & 3]) * a.w + x + Comodos.DX[rumo & 3]] = true;
		}
		return true;
	}

	/** O 'por' da receita do pedaço do terminal (a imigração, o free shop, a revistaria): o de sempre, na densidade do mundo (o alvo + 1). */
	static boolean porNaReceita(Interiores.Arranjo a, int x, int z, Mobilia m, int rumo, Mobilia.Estado e, int variante) {
		return (m.passavel() || Interiores4A.cabe(null, a)) && por(null, a, x, z, m, rumo, e, variante);
	}

	/** O estado do que não tomba: o gasto pelo estado do prédio, senão o de sempre. */
	static Mobilia.Estado gastoOuInteiro(Interiores.Arranjo a) {
		return a.r.nextDouble() < 0.3 + 0.5 * (1 - a.estadoDoPredio) ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
	}

	// ============================================================================================ o corte das alas de cima

	/** Um pedaço cortado de uma ala: a ala (o índice), as células e o que ele é. */
	private record Corte(int ala, List<Integer> celulas, Ambiente zona) {
	}

	/**
	 * O CORTE (a lista do Interiores.comodos do terminal, no fim): a imigração, o free shop e a revistaria cortados das alas de cima, no FIM da
	 * lista; a ala cortada fica no lugar dela, menor (o antesDoCorte diz a de antes). Fora do terminal, na regra de antes e sem a ala, a mesma
	 * lista.
	 */
	static List<Comodo> cortar(Predio p, Volume v, List<Comodo> l) {
		if (!RegraDa4A.ativa() || p.tipo() != Predio.Tipo.TERMINAL) {
			return l;
		}
		List<Integer> alas = new ArrayList<>();
		for (int k = 0; k < l.size(); k++) {
			Comodo c = l.get(k);
			if (c.y > 1 && c.zona == null && c.tamanho() >= ALA_MINIMA) {
				alas.add(k);
			}
		}
		if (alas.isEmpty()) {
			return l;
		}
		int rumo = InterioresDoAeroporto.rumoDaFrente(p);
		boolean internacional = p.andares() >= 3;
		List<Corte> cortes = new ArrayList<>();
		// a ala da escada (a escada que sobe do térreo chega numa das pontas dela): a imigração e o free shop
		int daEscada = -1;
		int[] ponta = null;
		for (int k : alas) {
			int[] e = pontaDaEscada(v, l.get(k), rumo);
			if (e != null) {
				daEscada = k;
				ponta = e;
				break;
			}
		}
		boolean[] usada = new boolean[l.get(alas.get(0)).entrada.length];
		if (internacional && daEscada >= 0 && dado(p.semente(), 0x1A16_0001L) < IMIGRACAO) {
			List<Integer> faixa = faixa(l.get(daEscada), rumo, ponta, 0, 9, Integer.MAX_VALUE, usada);
			if (faixa.size() >= 30) {
				cortes.add(new Corte(daEscada, faixa, Ambiente.IMIGRACAO));
				marcar(usada, faixa);
			}
		}
		if (internacional && dado(p.semente(), 0x1A16_0002L) < FREE_SHOP) {
			int k = daEscada >= 0 ? daEscada : alas.get(0);
			int[] pt = daEscada >= 0 ? ponta : pontaQualquer(l.get(k), rumo, true);
			List<Integer> canto = faixa(l.get(k), rumo, pt, 11, 22, 9, usada);
			if (canto.size() >= 60) {
				cortes.add(new Corte(k, canto, Ambiente.FREE_SHOP));
				marcar(usada, canto);
			}
		}
		if (dado(p.semente(), 0x1A16_0003L) < REVISTARIA) {
			// na outra ala (a ponta de longe do saguão); sem ela, na mesma, depois do free shop
			int k = -1;
			for (int q : alas) {
				if (q != daEscada) {
					k = q;
					break;
				}
			}
			List<Integer> canto = List.of();
			if (k >= 0) {
				canto = faixa(l.get(k), rumo, pontaQualquer(l.get(k), rumo, false), 2, 9, 5, usada);
			}
			if (canto.size() < 30 && daEscada >= 0) {
				k = daEscada;
				canto = faixa(l.get(k), rumo, ponta, internacional ? 24 : 11, internacional ? 31 : 18, 5, usada);
			}
			if (canto.size() >= 30) {
				cortes.add(new Corte(k, canto, Ambiente.REVISTARIA));
				marcar(usada, canto);
			}
		}
		if (cortes.isEmpty()) {
			return l;
		}
		List<Comodo> saida = new ArrayList<>(l);
		List<Comodo> pedacos = new ArrayList<>();
		for (int k : alas) {
			Comodo ala = l.get(k);
			boolean[] fora = new boolean[ala.entrada.length];
			boolean cortada = false;
			for (Corte c : cortes) {
				if (c.ala() != k) {
					continue;
				}
				cortada = true;
				for (int i : c.celulas()) {
					fora[i] = true;
				}
				Comodo pedaco = Comodos.pedaco(ala, c.celulas(), c.zona());
				pedacos.add(pedaco);
			}
			if (!cortada) {
				continue;
			}
			List<Integer> resto = new ArrayList<>();
			for (int i : ala.celulas) {
				if (!fora[i]) {
					resto.add(i);
				}
			}
			Comodo menor = Comodos.pedaco(ala, resto, null);
			menor.antesDoCorte = ala;
			saida.set(k, menor);
		}
		saida.addAll(pedacos);
		return saida;
	}

	/** A lista de antes do corte (as alas inteiras, sem os pedaços da 4A), ou a mesma lista. */
	static List<Comodo> semCorte(List<Comodo> l) {
		boolean tem = false;
		for (Comodo c : l) {
			tem |= c.antesDoCorte != null || c.zona != null && c.zona.da4A();
		}
		if (!tem) {
			return l;
		}
		List<Comodo> saida = new ArrayList<>();
		for (Comodo c : l) {
			if (c.zona != null && c.zona.da4A()) {
				continue;
			}
			saida.add(c.antesDoCorte != null ? c.antesDoCorte : c);
		}
		return saida;
	}

	private static void marcar(boolean[] usada, List<Integer> celulas) {
		for (int i : celulas) {
			usada[i] = true;
		}
	}

	/** A lateral (o eixo comprido da ala, ao longo da fachada) e a profundidade (da fachada para o pátio) da célula i do cômodo. */
	private static int lateral(Comodo c, int rumo, int i) {
		return Interiores.Arranjo.lateral(rumo, i % c.largura, i / c.largura);
	}

	private static int profundidade(Comodo c, int rumo, int i) {
		return Interiores.Arranjo.profundidade(rumo, i % c.largura, i / c.largura);
	}

	/**
	 * A PONTA DA ESCADA na ala ({a lateral da ponta, o sentido para dentro: 1 ou -1}): a escada (as peças de escada do Volume no y do piso e no
	 * de baixo) a até 2 da caixa da ala; a ponta da lateral mais perto dela. Null sem escada.
	 */
	private static int[] pontaDaEscada(Volume v, Comodo c, int rumo) {
		int x0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z0 = Integer.MAX_VALUE;
		int z1 = Integer.MIN_VALUE;
		for (int i : c.celulas) {
			x0 = Math.min(x0, i % c.largura);
			x1 = Math.max(x1, i % c.largura);
			z0 = Math.min(z0, i / c.largura);
			z1 = Math.max(z1, i / c.largura);
		}
		double soma = 0;
		int n = 0;
		for (int x = x0 - 2; x <= x1 + 2; x++) {
			for (int z = z0 - 2; z <= z1 + 2; z++) {
				if (v.em(x, c.y, z).escada() || v.em(x, c.y - 1, z).escada()) {
					soma += Interiores.Arranjo.lateral(rumo, x, z);
					n++;
				}
			}
		}
		if (n == 0) {
			return null;
		}
		int[] ext = extremos(c, rumo);
		double meio = soma / n;
		return Math.abs(meio - ext[0]) <= Math.abs(meio - ext[1]) ? new int[] {ext[0], 1} : new int[] {ext[1], -1};
	}

	/** A ponta da ala longe do saguão (a de longe do meio do prédio: 'longe') ou a de perto, sem a escada. */
	private static int[] pontaQualquer(Comodo c, int rumo, boolean perto) {
		int[] ext = extremos(c, rumo);
		// o saguão fica do lado da ala de maior largura até o meio: sem o prédio aqui, a ponta de menor lateral é a de longe em metade das alas;
		// a escolha não muda o que o pedaço é (o canto colado na fachada), só a ponta
		return perto ? new int[] {ext[1], -1} : new int[] {ext[0], 1};
	}

	/** A lateral mínima e a máxima da ala. */
	private static int[] extremos(Comodo c, int rumo) {
		int a = Integer.MAX_VALUE;
		int b = Integer.MIN_VALUE;
		for (int i : c.celulas) {
			int l = lateral(c, rumo, i);
			a = Math.min(a, l);
			b = Math.max(b, l);
		}
		return new int[] {a, b};
	}

	/**
	 * As células da ala a uma distância de 'de' a 'ate' da ponta (pela lateral, para dentro) e, com 'fundo' finito, a até 'fundo' da beira da
	 * fachada (a profundidade); fora das já usadas. Só o pedaço ligado maior (o resto volta para a ala).
	 */
	private static List<Integer> faixa(Comodo ala, int rumo, int[] ponta, int de, int ate, int fundo, boolean[] usada) {
		if (ponta == null) {
			return List.of();
		}
		int prof0 = Integer.MAX_VALUE;
		for (int i : ala.celulas) {
			prof0 = Math.min(prof0, profundidade(ala, rumo, i));
		}
		boolean[] dentro = new boolean[ala.entrada.length];
		for (int i : ala.celulas) {
			int d = (lateral(ala, rumo, i) - ponta[0]) * ponta[1];
			int f = profundidade(ala, rumo, i) - prof0;
			dentro[i] = d >= de && d <= ate && f <= fundo && !usada[i];
		}
		// o pedaço ligado maior
		List<Integer> melhor = List.of();
		boolean[] visto = new boolean[dentro.length];
		int w = ala.largura;
		for (int i : ala.celulas) {
			if (!dentro[i] || visto[i]) {
				continue;
			}
			List<Integer> pedaco = new ArrayList<>();
			List<Integer> fila = new ArrayList<>();
			fila.add(i);
			visto[i] = true;
			for (int q = 0; q < fila.size(); q++) {
				int a = fila.get(q);
				pedaco.add(a);
				for (int k = 0; k < 4; k++) {
					int nx = a % w + Comodos.DX[k];
					int nz = a / w + Comodos.DZ[k];
					if (ala.contem(nx, nz) && dentro[nz * w + nx] && !visto[nz * w + nx]) {
						visto[nz * w + nx] = true;
						fila.add(nz * w + nx);
					}
				}
			}
			if (pedaco.size() > melhor.size()) {
				melhor = pedaco;
			}
		}
		List<Integer> saida = new ArrayList<>(melhor);
		java.util.Collections.sort(saida);
		return saida;
	}

	// ============================================================================================ as receitas dos pedaços

	/** A receita do pedaço da ala (a imigração, o free shop, a revistaria), no refazer da 4A. */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		switch (amb) {
			case IMIGRACAO -> imigracao(a, n);
			case FREE_SHOP -> freeShop(a, n);
			case REVISTARIA -> revistaria(a, n);
			default -> {
			}
		}
	}

	/**
	 * O eixo do pedaço ({o eixo da fileira: 0 em x, 1 em z; o rumo para o lado fechado (o da ponta da ala, sem a beira aberta)}): a fileira corre
	 * no comprido do pedaço; o lado aberto é o das entradas da beira com o resto da ala.
	 */
	private static int[] eixoDoPedaco(Interiores.Arranjo a) {
		boolean emX = a.x1 - a.x0 >= a.z1 - a.z0;
		// o lado curto: em x se a fileira corre em z, e vice-versa; as entradas de cada lado do curto
		int menor = 0;
		int maior = 0;
		for (int i : a.c.celulas) {
			if (!a.c.entrada[i]) {
				continue;
			}
			int t = emX ? i / a.w : i % a.w;
			int t0 = emX ? a.z0 : a.x0;
			int t1 = emX ? a.z1 : a.x1;
			if (t == t0) {
				menor++;
			} else if (t == t1) {
				maior++;
			}
		}
		// o rumo para o lado fechado (o de menos entradas): em x a fileira corre em x e o curto é z (o norte é z menor, rumo 0)
		int fechado = emX ? (menor <= maior ? 0 : 2) : (menor <= maior ? 3 : 1);
		return new int[] {emX ? 0 : 1, fechado};
	}

	/** A variante da cabine: inteira 45%, o vidro estilhaçado 20%, a portinhola arrancada 15%, os papéis 10%, revirada 10%. */
	static int varianteDaCabine(SplittableRandom r) {
		return pesos(r, 45, 20, 15, 10, 10);
	}

	/**
	 * A IMIGRAÇÃO (AE 20): a FILEIRA DE CABINES de través da faixa (de 4 a 8, uma célula sim, outra não: o corredor estreito entre elas, por
	 * onde a fila passa), viradas para o lado da escada (de onde o passageiro vem), no meio do curto do pedaço; a FILA dos organizadores na
	 * frente (duas fileiras, a fita da cor de sempre; a ponta aberta alternando); os papéis no chão atrás de algumas; as cadeiras de espera
	 * numa parede; a lixeira.
	 */
	static void imigracao(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		int[] e = eixoDoPedaco(a);
		boolean emX = e[0] == 0;
		int fechado = e[1];
		// a linha das cabines: no meio do curto, um passo para o lado aberto (a fila tem lugar do lado fechado)
		int t0 = emX ? a.z0 : a.x0;
		int t1 = emX ? a.z1 : a.x1;
		int sentidoFechado = fechado == 0 || fechado == 3 ? -1 : 1;
		int linha = (t0 + t1) / 2 - sentidoFechado;
		int c0 = emX ? a.x0 : a.z0;
		int c1 = emX ? a.x1 : a.z1;
		int comprido = c1 - c0 + 1;
		int quantas = Math.max(2, Math.min(8, (comprido - 2) / 2));
		quantas = Math.min(quantas, 4 + r.nextInt(5));
		int ini = c0 + Math.max(1, (comprido - (2 * quantas - 1)) / 2);
		int postas = 0;
		List<int[]> cabines = new ArrayList<>();
		for (int k = 0; k < quantas; k++) {
			int c = ini + 2 * k;
			int x = emX ? c : linha;
			int z = emX ? linha : c;
			if (a.c.contem(x, z) && porNaReceita(a, x, z, Mobilia.CABINE_DE_IMIGRACAO, fechado, gastoOuInteiro(a), varianteDaCabine(r))) {
				cabines.add(new int[] {x, z});
				postas++;
			}
		}
		if (postas > 0) {
			// a fila: duas fileiras de postes do lado fechado, a 2 e a 4 da linha, de ponta a ponta das cabines (a ponta aberta alternando)
			int fita = r.nextDouble() < 0.5 ? 0 : r.nextDouble() < 0.5 ? 1 : 2;
			int[] primeira = cabines.get(0);
			int[] ultima = cabines.get(cabines.size() - 1);
			int a0 = emX ? primeira[0] : primeira[1];
			int a1 = emX ? ultima[0] : ultima[1];
			for (int f = 0; f < 2; f++) {
				int d = 2 + 2 * f;
				for (int c = a0; c <= a1; c++) {
					int x = emX ? c : linha + d * sentidoFechado;
					int z = emX ? linha + d * sentidoFechado : c;
					// a fita do poste corre para o rumo + 1 (o comprido da fila, para o c maior): o último poste não tem para onde levá-la, e a
					// fileira de trás fica aberta também no começo (a volta da fila)
					boolean pontaDaFila = c == a1 || f == 1 && c == a0;
					int rumoDaFita = emX ? 0 : 1;
					if (a.c.contem(x, z) && porNaReceita(a, x, z, Mobilia.ORGANIZADOR_DE_FILA, rumoDaFita, gastoOuInteiro(a), pontaDaFila ? 4 : fita)) {
						if (r.nextDouble() < 0.12) {
							a.estado[z * a.w + x] = Mobilia.Estado.TOMBADO;
						}
					}
				}
			}
			// os papéis atrás de algumas cabines (o lado aberto: o do oficial), e no chão da frente da revirada
			for (int[] c : cabines) {
				int i = c[1] * a.w + c[0];
				int v = a.variante[i];
				if (v == 3 || v == 4 || r.nextDouble() < 0.2) {
					int bx = c[0] - (emX ? 0 : sentidoFechado);
					int bz = c[1] - (emX ? sentidoFechado : 0);
					a.por(bx, bz, Mobilia.PAPEIS_ESPALHADOS, r.nextInt(4));
				}
			}
		}
		a.corrida(Mobilia.CADEIRA_DE_ESPERA, 2 + r.nextInt(3));
		a.canto(Mobilia.LIXEIRA_DE_POSTE);
		for (int k = n / 80; k > 0; k--) {
			a.solto(r.nextBoolean() ? Mobilia.PAPELADA : Mobilia.LIXO_ESPALHADO);
		}
	}

	/** A torre de perfumes no meio: cheia 30%, saqueada 45%, quebrada 18%, tombada 7% (a tombada só com a célula da frente livre). */
	static int varianteDaTorre(SplittableRandom r) {
		return new int[] {0, 1, 2, 5}[pesos(r, 30, 45, 18, 7)];
	}

	/**
	 * O FREE SHOP (AE 18): as TORRES DE PERFUME de parede nas paredes (a cheia e a saqueada), as de ilha no meio em fileiras com o corredor (de
	 * 2 a 6), o caixa perto da entrada (o balcão com a caixa e o balcão), as cestas no chão; os cacos (as garrafas quebradas de hoje) na frente
	 * da quebrada, o lixo.
	 */
	static void freeShop(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		a.balcao(2, 2 + r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		// as de parede
		for (int k = 1 + n / 50; k > 0; k--) {
			int[] e = a.corrida(Mobilia.TORRE_DE_PERFUMES, 2 + r.nextInt(3));
			if (e != null) {
				for (int[] p : a.daCorrida) {
					int i = p[1] * a.w + p[0];
					a.variante[i] = r.nextDouble() < 0.5 ? 3 : 4;
					a.estado[i] = gastoOuInteiro(a);
				}
			}
		}
		// as de ilha: a cada 3 do canto (o corredor de 2), longe da parede
		int ilhas = 2 + r.nextInt(5);
		List<int[]> lugares = new ArrayList<>();
		for (int i : a.c.celulas) {
			int x = i % a.w;
			int z = i / a.w;
			if ((x - a.x0) % 3 == 2 && (z - a.z0) % 3 == 2 && a.c.paredes[i] == 0 && a.livre(x, z)) {
				lugares.add(new int[] {x, z});
			}
		}
		java.util.Collections.shuffle(lugares, new java.util.Random(r.nextLong()));
		for (int[] l : lugares) {
			if (ilhas <= 0) {
				break;
			}
			int v = varianteDaTorre(r);
			int rumo = r.nextInt(4);
			if (porNaReceita(a, l[0], l[1], Mobilia.TORRE_DE_PERFUMES, rumo, gastoOuInteiro(a), v)
					|| v == 5 && porNaReceita(a, l[0], l[1], Mobilia.TORRE_DE_PERFUMES, rumo, gastoOuInteiro(a), 1)) {
				ilhas--;
				int i = l[1] * a.w + l[0];
				if (a.variante[i] == 2) {
					a.por(l[0] + Comodos.DX[rumo], l[1] + Comodos.DZ[rumo], Mobilia.GARRAFAS_QUEBRADAS, r.nextInt(4));
				}
			}
		}
		for (int k = r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.CESTA);
		}
		if (r.nextDouble() < 0.5) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
	}

	/** O expositor de parede: cheio 35%, revirado 50%, vazio 15%. */
	static int varianteDoExpositor(SplittableRandom r) {
		return new int[] {0, 1, 2}[pesos(r, 35, 50, 15)];
	}

	/**
	 * A REVISTARIA (AE 19): os EXPOSITORES em degraus nas paredes (de 2 a 5: cheio, revirado, vazio), o de ilha no meio (o de dois lados) na de
	 * 30 ou mais, o tombado de frente às vezes (a célula da frente livre); o caixa perto da entrada; as REVISTAS no pé do revirado (as da 1F, o
	 * desenho compartilhado da lista §4) e o lixo.
	 */
	static void revistaria(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		a.balcao(2, 1 + r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		int[] e = a.corrida(Mobilia.EXPOSITOR_DE_REVISTAS, 2 + r.nextInt(4));
		List<int[]> postos = new ArrayList<>(a.daCorrida);
		if (n >= 40) {
			e = a.corrida(Mobilia.EXPOSITOR_DE_REVISTAS, 1 + r.nextInt(3));
			postos.addAll(a.daCorrida);
		}
		// o tombado de frente (18% das revistarias): um da parede caído para a frente, as revistas em leque na célula da frente (livre e reservada)
		int tombado = -1;
		if (!postos.isEmpty() && r.nextDouble() < 0.18) {
			int[] p = postos.get(r.nextInt(postos.size()));
			int fx = p[0] + Comodos.DX[p[2]];
			int fz = p[1] + Comodos.DZ[p[2]];
			if (a.livre(fx, fz)) {
				tombado = p[1] * a.w + p[0];
				a.c.reservada[fz * a.w + fx] = true;
			}
		}
		for (int[] p : postos) {
			int i = p[1] * a.w + p[0];
			a.variante[i] = i == tombado ? 5 : varianteDoExpositor(r);
			a.estado[i] = gastoOuInteiro(a);
			if (a.variante[i] == 1) {
				a.por(p[0] + Comodos.DX[p[2]], p[1] + Comodos.DZ[p[2]], Mobilia.REVISTAS, r.nextInt(4));
			}
		}
		if (n >= 30) {
			for (int k = 1 + r.nextInt(2); k > 0; k--) {
				for (int t = 0; t < 8; t++) {
					int i = a.c.celulas[r.nextInt(a.c.celulas.length)];
					int x = i % a.w;
					int z = i / a.w;
					int rumo = r.nextInt(4);
					int v = r.nextDouble() < 0.12 ? 5 : r.nextDouble() < 0.55 ? 4 : 3;
					if (a.c.paredes[i] == 0 && porNaReceita(a, x, z, Mobilia.EXPOSITOR_DE_REVISTAS, rumo, gastoOuInteiro(a), v)) {
						if (v == 5 || v == 4) {
							a.por(x + Comodos.DX[(rumo + 2) & 3], z + Comodos.DZ[(rumo + 2) & 3], Mobilia.REVISTAS, r.nextInt(4));
						}
						break;
					}
				}
			}
		}
		if (r.nextDouble() < 0.5) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	// ============================================================================================ o pós-passe

	/** O pós-passe da 4A no cômodo do aeroporto (e da casa e da escola: a mochila), com o sorteio da 4A do cômodo. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
		Predio.Tipo t = p.tipo();
		switch (s.ambiente) {
			case SAGUAO, RESTITUICAO, REVISTA, ESPERA -> {
				if (t != Predio.Tipo.TERMINAL) {
					return;
				}
				caixasDespachadas(s, q);
				if (s.ambiente == Ambiente.RESTITUICAO && s.c.tamanho() >= 12) {
					if (q.r.nextDouble() < CAIXAS_NA_RESTITUICAO) {
						for (int k = 1 + q.r.nextInt(3); k > 0; k--) {
							soltoComVariante(s, q, Mobilia.CAIXA_DE_PAPELAO, 1 + pesos(q.r, 30, 25, 20, 15, 10));
						}
					}
					if (q.r.nextDouble() < MOCHILA_NA_RESTITUICAO) {
						mochila(s, q, 1);
					}
				}
				if (s.ambiente == Ambiente.SAGUAO && cena == Interiores.Cena.FILA_DO_ULTIMO_VOO) {
					// a fila do último voo: uma ou duas mochilas nas voltas da serpentina, junto das malas; e o carrinho de bebê na fila (o
					// corte da 2A: 35% das filas)
					mochilaNaFila(s, q);
				}
				if (s.ambiente == Ambiente.ESPERA && s.c.tamanho() >= 12 && q.r.nextDouble() < MOCHILA_NA_ESPERA) {
					mochila(s, q, 1 + q.r.nextInt(2));
				}
			}
			case IMIGRACAO -> {
				if (q.r.nextDouble() < 0.3) {
					mochila(s, q, 1);
				}
			}
			case HANGAR -> {
				if (t == Predio.Tipo.HANGAR) {
					hangar(s, q);
				}
			}
			case ESCRITORIO_DA_INDUSTRIA -> {
				if (t == Predio.Tipo.TORRE_DE_CONTROLE) {
					torre(p, s, q);
				}
			}
			case ESCOLA -> {
				if (s.c.tamanho() >= 12 && !s.onde(Mobilia.CARTEIRA).isEmpty() && q.r.nextDouble() < MOCHILA_NA_SALA_DE_AULA) {
					mochilasNasCarteiras(s, q, 1 + q.r.nextInt(3));
				}
			}
			case QUARTO -> {
				if (q.r.nextDouble() < MOCHILA_NO_QUARTO) {
					mochila(s, q, 1);
				}
			}
			case QUARTO_DE_CRIANCA -> {
				if (q.r.nextDouble() < MOCHILA_NO_QUARTO_DE_CRIANCA) {
					mochila(s, q, 1);
				}
			}
			default -> {
			}
		}
	}

	/** A caixa despachada (AE 28): 25% das caixas de papelão do cômodo do terminal ganham a variante (a corda azul, o barbante, a fita e a etiqueta, o filme verde, a rasgada). */
	static void caixasDespachadas(Interiores.Sala s, Interiores.Arranjo q) {
		for (int i : s.onde(Mobilia.CAIXA_DE_PAPELAO)) {
			if (s.a.variante[i] == 0 && q.r.nextDouble() < CAIXA_DESPACHADA) {
				s.a.variante[i] = 1 + pesos(q.r, 30, 25, 20, 15, 10);
			}
		}
	}

	/** Um móvel solto (numa célula livre do cômodo) com a variante dada, pelo Arranjo do pós-passe; o estado sorteado. */
	static boolean soltoComVariante(Interiores.Sala s, Interiores.Arranjo q, Mobilia m, int variante) {
		// a densidade do mundo (a conta dos postos do Arranjo do pós-passe é a da cópia: o Interiores4A.cabe conta o cômodo de verdade)
		if (!m.passavel() && !Interiores4A.cabe(s, q)) {
			return false;
		}
		for (int t = 0; t < 10; t++) {
			int i = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
			if (s.emprestada[i]) {
				continue;
			}
			if (q.por(i % s.w, i / s.w, m, q.r.nextInt(4))) {
				s.a.variante[i] = variante;
				return true;
			}
		}
		return false;
	}

	/** A variante da mochila: a escolar de pé 45% (nas 4 cores), deitada 20%, aberta 15%, a cargueira de pé 12%, tombada 8%. */
	static int varianteDaMochila(SplittableRandom r) {
		int k = pesos(r, 45, 20, 15, 12, 8);
		return switch (k) {
			case 0 -> r.nextInt(4);
			case 1 -> 4 + r.nextInt(2);
			case 2 -> 6 + r.nextInt(2);
			case 3 -> 8 + r.nextInt(2);
			default -> 10 + r.nextInt(2);
		};
	}

	/** 'quantas' mochilas soltas no cômodo (encostadas na parede de preferência: a de pé encosta; senão no meio). */
	static int mochila(Interiores.Sala s, Interiores.Arranjo q, int quantas) {
		int postas = 0;
		List<int[]> encostos = q.encostos(false);
		for (int k = 0; k < quantas; k++) {
			boolean pos = false;
			for (int t = 0; t < 6 && !encostos.isEmpty() && !pos; t++) {
				int[] e = encostos.get(q.r.nextInt(encostos.size()));
				int i = e[1] * s.w + e[0];
				if (!s.emprestada[i] && por(s, q, e[0], e[1], Mobilia.MOCHILA, e[2], q.r.nextDouble() < 0.7 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO,
						varianteDaMochila(q.r))) {
					pos = true;
				}
			}
			for (int t = 0; t < 8 && !pos; t++) {
				int i = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
				if (!s.emprestada[i] && por(s, q, i % s.w, i / s.w, Mobilia.MOCHILA, q.r.nextInt(4), Mobilia.Estado.GASTO, varianteDaMochila(q.r))) {
					pos = true;
				}
			}
			postas += pos ? 1 : 0;
		}
		return postas;
	}

	/** As mochilas no chão da sala de aula, ao lado das carteiras (a de pé encostada no pé da carteira). */
	static void mochilasNasCarteiras(Interiores.Sala s, Interiores.Arranjo q, int quantas) {
		List<Integer> carteiras = s.onde(Mobilia.CARTEIRA);
		java.util.Collections.shuffle(carteiras, new java.util.Random(q.r.nextLong()));
		for (int c : carteiras) {
			if (quantas <= 0) {
				break;
			}
			for (int k : new int[] {1, 3, 0, 2}) {
				int x = c % s.w + Comodos.DX[(s.a.rumo[c] + k) & 3];
				int z = c / s.w + Comodos.DZ[(s.a.rumo[c] + k) & 3];
				if (s.c.contem(x, z) && !s.emprestada[z * s.w + x]
						&& por(s, q, x, z, Mobilia.MOCHILA, (s.a.rumo[c] + k + 2) & 3, Mobilia.Estado.GASTO, q.r.nextDouble() < 0.7 ? q.r.nextInt(6) : 6 + q.r.nextInt(2))) {
					quantas--;
					break;
				}
			}
		}
	}

	/** A mochila na fila do último voo (a cena da 2A): perto dos postes do organizador, na volta livre. */
	/** O carrinho de bebê na fila do último voo (o corte da 2A): numa célula colada num poste da serpentina, a variante pelos pesos da rua. */
	static boolean carrinhoNaFila(Interiores.Sala s, Interiores.Arranjo q) {
		List<Integer> postes = s.onde(Mobilia.ORGANIZADOR_DE_FILA);
		java.util.Collections.shuffle(postes, new java.util.Random(q.r.nextLong()));
		for (int pz : postes) {
			int k = q.r.nextInt(4);
			int x = pz % s.w + Comodos.DX[k];
			int z = pz / s.w + Comodos.DZ[k];
			if (s.c.contem(x, z) && !s.emprestada[z * s.w + x] && por(s, q, x, z, Mobilia.CARRINHO_DE_BEBE, q.r.nextInt(4), Mobilia.Estado.GASTO,
					LixoNasRuas.varianteDoDado(Mobilia.CARRINHO_DE_BEBE, q.r.nextDouble()))) {
				return true;
			}
		}
		return false;
	}

	static void mochilaNaFila(Interiores.Sala s, Interiores.Arranjo q) {
		List<Integer> postes = s.onde(Mobilia.ORGANIZADOR_DE_FILA);
		java.util.Collections.shuffle(postes, new java.util.Random(q.r.nextLong()));
		int quantas = 1 + q.r.nextInt(2);
		for (int pz : postes) {
			if (quantas <= 0) {
				break;
			}
			int k = q.r.nextInt(4);
			int x = pz % s.w + Comodos.DX[k];
			int z = pz / s.w + Comodos.DZ[k];
			if (s.c.contem(x, z) && !s.emprestada[z * s.w + x] && por(s, q, x, z, Mobilia.MOCHILA, q.r.nextInt(4), Mobilia.Estado.GASTO, varianteDaMochila(q.r))) {
				quantas--;
			}
		}
	}

	/**
	 * O HANGAR (AE 35 e MI 20, o do aeroporto civil): o MACACO DE AVIÃO (60% dos hangares grandes, de 1 a 4; 30% dos hangarzinhos, 1): o dobrado
	 * encostado na parede, o aberto e o erguido perto da beira do meio (o lugar do avião), às vezes o sem uma perna caído ou o tombado deitado;
	 * a PLATAFORMA DE MANUTENÇÃO (30%, de 1 a 2) encostada na parede (a amarela, a cinza, sem o guarda-corpo, o degrau faltando), às vezes
	 * tombada de lado.
	 */
	static void hangar(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		boolean grande = s.c.tamanho() >= HANGAR_GRANDE;
		if (r.nextDouble() < (grande ? MACACO_NO_HANGAR : MACACO_NO_HANGARZINHO)) {
			int quantos = grande ? 1 + r.nextInt(4) : 1;
			for (int k = 0; k < quantos; k++) {
				macaco(s, q);
			}
		}
		if (s.c.tamanho() >= 40 && r.nextDouble() < PLATAFORMA_NO_HANGAR) {
			for (int k = 1 + r.nextInt(2); k > 0; k--) {
				plataforma(s, q, false);
			}
		}
		// o erguido DEBAIXO DA ASA não é daqui: a conta do prédio não sabe do avião (o debaixoDasAsas, a conta do mundo)
	}

	/**
	 * O MACACO ERGUIDO DEBAIXO DA ASA no hangar com o avião (a conta do MUNDO: o plano dos aviões do aeroporto, Avioes.doAeroporto, dos
	 * Carros): em 60% dos hangares com o avião, 1 ou 2 macacos na variante 5 (a sapata no alto) nas células do chão do hangar com o avião a 2 blocos (a asa
	 * ou a barriga) e o ar até ele, a 4 ou mais um do outro; o sorteio pela semente do hangar. Guardado por hangar; o Mobiliar o põe pela regra
	 * de sempre (o ar, o chão, o veículo).
	 */
	public static List<Interiores.Movel> debaixoDasAsas(com.devilsden.ruinas.estrada.Rodovias rodovias, com.devilsden.ruinas.cidade.PlantaDoAeroporto planta,
			Predio p) {
		if (!RegraDa4A.ativa() || p.tipo() != Predio.Tipo.HANGAR) {
			return List.of();
		}
		List<Interiores.Movel> g = ASAS.get(p.semente());
		if (g != null) {
			return g;
		}
		if (ASAS.size() > 256) {
			ASAS.clear();
		}
		List<Interiores.Movel> novo = List.copyOf(asas(com.devilsden.carros.Avioes.doAeroporto(planta, rodovias).celulas(), p));
		List<Interiores.Movel> antes = ASAS.putIfAbsent(p.semente(), novo);
		return antes != null ? antes : novo;
	}

	/** Os macacos debaixo do avião do hangar 'p', pelas células dos aviões (as chaves do Montagem.chave). */
	static List<Interiores.Movel> asas(Set<Long> aviao, Predio p) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL ^ 0xA5A5_0001L));
		if (r.nextDouble() >= MACACO_DEBAIXO_DA_ASA) {
			return List.of();
		}
		int y = p.piso() + 1;
		List<int[]> lugares = new ArrayList<>();
		for (int x = p.x0(); x <= p.x1(); x++) {
			for (int z = p.z0(); z <= p.z1(); z++) {
				if (aviao.contains(com.devilsden.carros.Montagem.chave(x, y + 2, z)) && !aviao.contains(com.devilsden.carros.Montagem.chave(x, y + 1, z))
						&& !aviao.contains(com.devilsden.carros.Montagem.chave(x, y, z))) {
					lugares.add(new int[] {x, z});
				}
			}
		}
		List<Interiores.Movel> saida = new ArrayList<>();
		int quantos = 1 + r.nextInt(2);
		for (int t = 0; t < 24 && saida.size() < quantos && !lugares.isEmpty(); t++) {
			int[] l = lugares.get(r.nextInt(lugares.size()));
			boolean longe = true;
			for (Interiores.Movel m : saida) {
				longe &= Math.abs(m.x() - l[0]) + Math.abs(m.z() - l[1]) >= 4;
			}
			if (longe) {
				Mobilia.Estado e = r.nextDouble() < 0.3 + 0.5 * (1 - p.estado()) ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
				saida.add(new Interiores.Movel(l[0], y, l[1], Mobilia.MACACO_DE_AVIAO, r.nextInt(4), e, false, 5));
			}
		}
		return saida;
	}

	/** Um macaco no hangar (o dobrado na parede 35%, o aberto 25% e o erguido 25% perto da beira do meio, o sem uma perna 8%, o tombado 7%). */
	static boolean macaco(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		int k = pesos(r, 35, 25, 25, 8, 7);
		if (k == 0) {
			List<int[]> encostos = q.encostos(false);
			for (int t = 0; t < 8 && !encostos.isEmpty(); t++) {
				int[] e = encostos.get(r.nextInt(encostos.size()));
				if (por(s, q, e[0], e[1], Mobilia.MACACO_DE_AVIAO, e[2], gastoOuInteiro(q), 2)) {
					return true;
				}
			}
			return false;
		}
		int v = k == 1 ? 0 : k == 2 ? 1 : k == 3 ? 3 : 4;
		// perto da beira do meio: a célula livre a 2 ou 3 de uma parede (o meio do hangar, o do avião, fica livre)
		for (int t = 0; t < 12; t++) {
			int i = s.c.celulas[r.nextInt(s.c.celulas.length)];
			int x = i % s.w;
			int z = i / s.w;
			int d = distanciaDaParede(s, x, z, 4);
			if (d < 2 || d > 3) {
				continue;
			}
			if (por(s, q, x, z, Mobilia.MACACO_DE_AVIAO, r.nextInt(4), gastoOuInteiro(q), v)) {
				return true;
			}
		}
		return false;
	}

	/** A distância (em passos retos, até 'max') da célula à parede de encostar mais perto (pelos rumos); max + 1 sem parede. */
	static int distanciaDaParede(Interiores.Sala s, int x, int z, int max) {
		for (int d = 0; d <= max; d++) {
			for (int k = 0; k < 4; k++) {
				int nx = x + d * Comodos.DX[k];
				int nz = z + d * Comodos.DZ[k];
				if (s.c.contem(nx, nz) && (s.c.paredes[nz * s.w + nx] & (1 << k)) != 0) {
					return d;
				}
			}
		}
		return max + 1;
	}

	/** A variante da plataforma encostada: a amarela 35%, a cinza 25%, sem o guarda-corpo 15%, o degrau faltando 10%, a gasta 15%. */
	static int varianteDaPlataforma(SplittableRandom r) {
		return new int[] {0, 1, 2, 3, 5}[pesos(r, 35, 25, 15, 10, 15)];
	}

	/** Uma plataforma de manutenção encostada na parede (virada para dentro), ou tombada de lado (10%, com a célula da frente livre). */
	static boolean plataforma(Interiores.Sala s, Interiores.Arranjo q, boolean base) {
		SplittableRandom r = q.r;
		boolean tombada = r.nextDouble() < 0.10;
		List<int[]> encostos = q.encostos(false);
		for (int t = 0; t < 8 && !encostos.isEmpty(); t++) {
			int[] e = encostos.get(r.nextInt(encostos.size()));
			int v = tombada ? 4 : varianteDaPlataforma(r);
			if (por(s, q, e[0], e[1], Mobilia.PLATAFORMA_DE_MANUTENCAO, e[2], gastoOuInteiro(q), v)) {
				return true;
			}
		}
		return false;
	}

	/** A variante do console: inteiro 45%, a tela trincada 20%, arrancada 20%, o de duas telas 15%. */
	static int varianteDoConsole(SplittableRandom r) {
		return pesos(r, 45, 20, 20, 15);
	}

	/**
	 * A TORRE DE CONTROLE civil (MI 26): nas salas de controle da torre (as de 8 ou mais: a cabine envidraçada e as de baixo, os painéis da 1D),
	 * em 40%, 1 ou 2 CONSOLES DE RADAR com as costas no vidro ou na parede (o operador olha a pista por cima da tela), virados para dentro; o
	 * estado sorteado (o tombado também); a densidade do mundo manda (Interiores4A.cabe).
	 */
	static void torre(Predio p, Interiores.Sala s, Interiores.Arranjo q) {
		if (s.c.tamanho() < 8 || q.r.nextDouble() >= CONSOLE_NA_TORRE) {
			return;
		}
		consoles(s, q, 1 + q.r.nextInt(2), true);
	}

	/** Os consoles encostados no vidro (ou na parede), virados para dentro, lado a lado (as vizinhas emendam o tampo). Devolve quantos pôs. */
	static int consoles(Interiores.Sala s, Interiores.Arranjo q, int quantos, boolean noVidro) {
		List<int[]> lista = new ArrayList<>();
		for (int i : s.c.celulas) {
			int x = i % s.w;
			int z = i / s.w;
			int lados = (noVidro ? s.c.vidros[i] : 0) | s.c.paredes[i];
			if (!q.livre(x, z) || lados == 0 || s.emprestada[i]) {
				continue;
			}
			for (int k = 0; k < 4; k++) {
				if ((lados & (1 << k)) != 0) {
					lista.add(new int[] {x, z, (k + 2) & 3});
				}
			}
		}
		int postos = 0;
		for (int t = 0; t < 8 && postos < quantos && !lista.isEmpty(); t++) {
			int[] e = lista.get(q.r.nextInt(lista.size()));
			Mobilia.Estado est = q.sortear(Mobilia.CONSOLE_DE_RADAR);
			if (por(s, q, e[0], e[1], Mobilia.CONSOLE_DE_RADAR, e[2], est, varianteDoConsole(q.r))) {
				postos++;
				// o vizinho do lado, na mesma parede (as duas telas emendadas)
				int lado = (e[2] + 1) & 3;
				int nx = e[0] + Comodos.DX[lado];
				int nz = e[1] + Comodos.DZ[lado];
				if (postos < quantos && s.c.contem(nx, nz) && ((s.c.paredes[nz * s.w + nx] | (noVidro ? s.c.vidros[nz * s.w + nx] : 0)) & (1 << ((e[2] + 2) & 3))) != 0
						&& por(s, q, nx, nz, Mobilia.CONSOLE_DE_RADAR, e[2], est == Mobilia.Estado.TOMBADO ? Mobilia.Estado.GASTO : est, varianteDoConsole(q.r))) {
					postos++;
				}
			}
		}
		return postos;
	}

	// ============================================================================================ o do terminal inteiro

	/**
	 * O DO TERMINAL INTEIRO (depois do pós-passe de todos os cômodos): a MÁQUINA DE EMBALAR (uma por terminal, no saguão do check-in, a 3 a 6
	 * da porta da frente; e a mala e a caixa embrulhadas soltas pelo saguão), o GUARDA-VOLUMES (a parede de 3 a 6 armários no saguão ou na
	 * restituição, na cor do terminal), a PASSARELA ROLANTE (o internacional, na ala da espera), o MEDIDOR DE BAGAGEM (40% dos portões, até 3
	 * por terminal) e o CARRINHO DE BEBÊ na fila do último voo ('daFila': o cômodo da cena, ou -1).
	 */
	static void doTerminal(Predio p, List<Comodo> comodos, Interiores.Sala[] salas, int daFila) {
		if (p.tipo() != Predio.Tipo.TERMINAL) {
			return;
		}
		// o CARRINHO DE BEBÊ na fila do último voo (o corte da 2A): só no terminal que ainda não tem nenhum (o da 1D: no máximo um por
		// terminal), colado num poste da serpentina
		if (daFila >= 0 && daFila < salas.length && salas[daFila] != null && salas[daFila].ambiente == Ambiente.SAGUAO
				&& dado(p.semente(), 0x6A0B_0001L) < CARRINHO_NA_FILA) {
			boolean tem = false;
			for (Interiores.Sala x : salas) {
				tem |= x != null && !x.onde(Mobilia.CARRINHO_DE_BEBE).isEmpty();
			}
			if (!tem) {
				Interiores.Sala x = salas[daFila];
				carrinhoNaFila(x, new Interiores.Arranjo(x.a, sorteio(p.semente(), x.c, CHAVE_DO_TERMINAL ^ 0x0B)));
			}
		}
		boolean internacional = p.andares() >= 3;
		Interiores.Sala saguao = null;
		for (Interiores.Sala x : salas) {
			if (x != null && x.ambiente == Ambiente.SAGUAO && (saguao == null || x.onde(Mobilia.BALCAO_DE_CHECK_IN).size() > saguao.onde(Mobilia.BALCAO_DE_CHECK_IN).size()
					|| x.onde(Mobilia.BALCAO_DE_CHECK_IN).size() == saguao.onde(Mobilia.BALCAO_DE_CHECK_IN).size() && x.c.tamanho() > saguao.c.tamanho())) {
				saguao = x;
			}
		}
		if (saguao != null && saguao.c.tamanho() >= 12
				&& dado(p.semente(), 0x6A07_0001L) < (internacional ? MAQUINA_NO_INTERNACIONAL : MAQUINA_NO_REGIONAL)) {
			Interiores.Arranjo q = new Interiores.Arranjo(saguao.a, sorteio(p.semente(), saguao.c, CHAVE_DO_TERMINAL));
			maquina(saguao, q);
		}
		if (dado(p.semente(), 0x6A17_0003L) < GUARDA_VOLUMES) {
			List<Interiores.Sala> lugares = new ArrayList<>();
			if (saguao != null) {
				lugares.add(saguao);
			}
			for (Interiores.Sala x : salas) {
				if (x != null && x.ambiente == Ambiente.RESTITUICAO && x.c.tamanho() >= 12) {
					lugares.add(x);
				}
			}
			for (Interiores.Sala x : lugares) {
				Interiores.Arranjo q = new Interiores.Arranjo(x.a, sorteio(p.semente(), x.c, CHAVE_DO_TERMINAL ^ 0x17));
				if (guardaVolumes(p, x, q)) {
					break;
				}
			}
		}
		if (internacional && dado(p.semente(), 0x6A04_0001L) < PASSARELA) {
			for (Interiores.Sala x : salas) {
				if (x != null && x.ambiente == Ambiente.ESPERA && x.c.tamanho() >= 120) {
					Interiores.Arranjo q = new Interiores.Arranjo(x.a, sorteio(p.semente(), x.c, CHAVE_DO_TERMINAL ^ 0x04));
					for (int k = 1 + (q.r.nextDouble() < 0.35 ? 1 : 0); k > 0; k--) {
						passarela(x, q);
					}
				}
			}
		}
		// o MEDIDOR DE BAGAGEM em 40% dos PORTÕES (a porta da ponte de embarque, a marca PORTAO da 1R; a ficha AE 10: "40% dos portões"): ao
		// lado do balcão do portão, se o portão tem um, senão ao lado da porta; até 3 por terminal
		List<Volume.Marca> portoes = null;
		int medidores = 0;
		int cor = corDoMedidor(p);
		for (Interiores.Sala x : salas) {
			if (x == null || x.ambiente != Ambiente.ESPERA || medidores >= MEDIDORES_POR_TERMINAL) {
				continue;
			}
			if (portoes == null) {
				portoes = portoes(p);
			}
			Interiores.Arranjo q = new Interiores.Arranjo(x.a, sorteio(p.semente(), x.c, CHAVE_DO_TERMINAL ^ 0x10));
			for (Volume.Marca m : portoes) {
				if (medidores >= MEDIDORES_POR_TERMINAL) {
					break;
				}
				int r = m.rumo() & 3;
				if (m.y() - 2 != x.c.y || !x.c.contem(m.x() + Comodos.DX[r], m.z() + Comodos.DZ[r]) && !x.c.contem(m.x(), m.z())
						|| q.r.nextDouble() >= MEDIDOR_NO_PORTAO) {
					continue;
				}
				int b = balcaoDoPortao(x, m);
				if (b >= 0 ? medidor(x, q, b, cor) : medidorNaPorta(x, q, m, cor)) {
					medidores++;
				}
			}
		}
	}

	/** As marcas dos portões do terminal (a porta de cada ponte de embarque): uma conta do desenho cru por terminal. */
	static List<Volume.Marca> portoes(Predio p) {
		List<Volume.Marca> l = new ArrayList<>();
		for (Volume.Marca m : com.devilsden.ruinas.cidade.Arquiteto.desenhoCru(p).volume().marcas()) {
			if (m.tipo() == Volume.PORTAO) {
				l.add(m);
			}
		}
		return l;
	}

	/** O balcão do portão da porta 'm' (onde o InterioresDoAeroporto.espera2A o põe: 1 a 2 para dentro, até 3 de lado), ou -1. */
	static int balcaoDoPortao(Interiores.Sala s, Volume.Marca m) {
		int r = m.rumo() & 3;
		int lat = (r + 1) & 3;
		for (int d = 1; d <= 2; d++) {
			for (int off = -3; off <= 3; off++) {
				int x = m.x() + off * Comodos.DX[lat] + d * Comodos.DX[r];
				int z = m.z() + off * Comodos.DZ[lat] + d * Comodos.DZ[r];
				if (s.c.contem(x, z) && s.de(z * s.w + x, Mobilia.BALCAO_DO_PORTAO)) {
					return z * s.w + x;
				}
			}
		}
		return -1;
	}

	/** O medidor ao lado da porta do portão sem o balcão: um passo para dentro, 2 ou 3 de lado, virado para a sala. */
	static boolean medidorNaPorta(Interiores.Sala s, Interiores.Arranjo q, Volume.Marca m, int cor) {
		int r = m.rumo() & 3;
		int lat = (r + 1) & 3;
		int estado = pesos(q.r, 55, 25, 20);
		int c = q.r.nextDouble() < 0.75 ? cor : q.r.nextInt(4);
		for (int off : new int[] {2, -2, 3, -3}) {
			int x = m.x() + off * Comodos.DX[lat] + Comodos.DX[r];
			int z = m.z() + off * Comodos.DZ[lat] + Comodos.DZ[r];
			if (s.c.contem(x, z) && !s.emprestada[z * s.w + x]) {
				Mobilia.Estado e = q.r.nextDouble() < 0.08 ? Mobilia.Estado.TOMBADO : gastoOuInteiro(q);
				if (por(s, q, x, z, Mobilia.MEDIDOR_DE_BAGAGEM, r, e, c * 3 + estado)) {
					return true;
				}
			}
		}
		return false;
	}

	/** A variante da máquina de embalar: inteira 40%, o filme rasgado 15%, o rolo sumido 10%, a mala embrulhada no prato 20%, tombada 15%. */
	static int varianteDaMaquina(SplittableRandom r) {
		return pesos(r, 40, 15, 10, 20, 15);
	}

	/** A MÁQUINA DE EMBALAR no saguão (AE 7): a 3 a 6 da porta da frente, antes do check-in; a mala e a caixa embrulhadas soltas (35%). */
	static boolean maquina(Interiores.Sala s, Interiores.Arranjo q) {
		int[] dist = q.distanciasDaFrente();
		List<Integer> perto = new ArrayList<>();
		for (int i : s.c.celulas) {
			if (dist[i] >= 3 && dist[i] <= 6 && q.livre(i % s.w, i / s.w) && !s.emprestada[i]) {
				perto.add(i);
			}
		}
		java.util.Collections.shuffle(perto, new java.util.Random(q.r.nextLong()));
		int v = varianteDaMaquina(q.r);
		for (int i : perto) {
			int rumo = q.paraAEntrada(i % s.w, i / s.w, dist);
			if (por(s, q, i % s.w, i / s.w, Mobilia.MAQUINA_DE_EMBALAR_MALAS, rumo, gastoOuInteiro(q), v)
					|| v == 4 && por(s, q, i % s.w, i / s.w, Mobilia.MAQUINA_DE_EMBALAR_MALAS, rumo, gastoOuInteiro(q), 0)) {
				if (q.r.nextDouble() < EMBRULHADAS_SOLTAS) {
					soltoComVariante(s, q, Mobilia.CAIXA_DE_PAPELAO, 4);
					// a mala rígida grande embrulhada no filme verde (a 2C: a cor 2), de pé ou deitada
					for (int t = 0; t < 8; t++) {
						int j = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
						if (q.livre(j % s.w, j / s.w) && s.emprestarNoChao(j % s.w, j / s.w, Interiores.Emprestimo.MIUDO_DOS_CARROS, q.r.nextInt(4),
								com.devilsden.carros.Miudos2C.Coisa.MALA_GRANDE.ordinal() * 16 + (q.r.nextBoolean() ? 0 : 1) * 4 + 2)) {
							break;
						}
					}
				}
				return true;
			}
		}
		return false;
	}

	/** O estado do guarda-volumes (a cor do terminal × 3 + o estado): fechado 30%, metade arrombada 35%, todas arrombadas 35% (um terço com as portinhas no chão). */
	static int varianteDoGuardaVolumes(SplittableRandom r, int cor) {
		int k = pesos(r, 30, 35, 23, 12);
		return k * 3 + cor;
	}

	/** O GUARDA-VOLUMES (AE 17): a corrida de 3 a 6 armários numa parede do cômodo (a parede de trás de preferência), na cor do terminal. */
	static boolean guardaVolumes(Predio p, Interiores.Sala s, Interiores.Arranjo q) {
		int cor = corDoGuardaVolumes(p);
		int quer = 3 + q.r.nextInt(4);
		List<int[]> lista = q.encostos(false);
		java.util.Collections.shuffle(lista, new java.util.Random(q.r.nextLong()));
		for (int[] e : lista) {
			int i0 = e[1] * s.w + e[0];
			if (s.emprestada[i0] || !Aeroporto4A.alto(s, e[0], e[1])) {
				continue;
			}
			int parede = 1 << ((e[2] + 2) & 3);
			int lado = (e[2] + 1) & 3;
			// a corrida: todas com a parede atrás e o alto livre
			int ok = 0;
			for (int k = 0; k < quer; k++) {
				int x = e[0] + k * Comodos.DX[lado];
				int z = e[1] + k * Comodos.DZ[lado];
				if (!s.c.contem(x, z) || !q.livre(x, z) || (s.c.paredes[z * s.w + x] & parede) == 0 || !alto(s, x, z) || s.emprestada[z * s.w + x]) {
					break;
				}
				ok++;
			}
			if (ok < 3) {
				continue;
			}
			int postos = 0;
			int estado = varianteDoGuardaVolumes(q.r, cor) / 3;
			for (int k = 0; k < ok; k++) {
				int x = e[0] + k * Comodos.DX[lado];
				int z = e[1] + k * Comodos.DZ[lado];
				// a mesma parede (o estado de cada um anda um pouco: a metade arrombada vizinha da toda arrombada)
				int est = q.r.nextDouble() < 0.7 ? estado : pesos(q.r, 30, 35, 23, 12);
				if (por(s, q, x, z, Mobilia.GUARDA_VOLUMES, e[2], gastoOuInteiro(q), est * 3 + cor)) {
					postos++;
				}
			}
			if (postos >= 3) {
				return true;
			}
		}
		return false;
	}

	/** O bloco de cima da célula está livre no Volume (o alto: o guarda-volumes, a cabine, a torre, a máquina)? */
	static boolean alto(Interiores.Sala s, int x, int z) {
		return !s.v.em(x, s.c.y + 1, z).solida();
	}

	/**
	 * A PASSARELA ROLANTE (AE 4) na ala da espera do internacional: a linha reta de 6 a 14 trechos ao longo do comprido da ala, longe da parede
	 * (o corredor livre dos dois lados), as pontas viradas para fora (a ponta com o pente; sem ele, o fosso, 25%), o meio (o sem o vidro de um
	 * lado 15%, o corrimão arrancado 15%, a mala de bordo esquecida 8%, no máximo uma). Entra com 6 ou mais.
	 */
	static boolean passarela(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		boolean emX = q.x1 - q.x0 >= q.z1 - q.z0;
		int dx = emX ? 1 : 0;
		int dz = emX ? 0 : 1;
		int quer = 6 + r.nextInt(9);
		for (int t = 0; t < 30; t++) {
			int i = s.c.celulas[r.nextInt(s.c.celulas.length)];
			int x0 = i % s.w;
			int z0 = i / s.w;
			List<int[]> linha = new ArrayList<>();
			for (int k = 0; k < quer + 2; k++) {
				int x = x0 + k * dx;
				int z = z0 + k * dz;
				// a célula e as duas do lado livres (o corredor), longe da parede
				boolean ok = s.c.contem(x, z) && q.livre(x, z) && s.c.paredes[z * s.w + x] == 0 && !s.emprestada[z * s.w + x];
				for (int lado : new int[] {-1, 1}) {
					int lx = x + lado * dz;
					int lz = z + lado * dx;
					ok &= s.c.contem(lx, lz) && s.c.paredes[lz * s.w + lx] == 0 && (q.livre(lx, lz) || q.ocupa[lz * s.w + lx] != null
							&& q.ocupa[lz * s.w + lx].passavel());
				}
				if (!ok) {
					break;
				}
				linha.add(new int[] {x, z});
			}
			// a ponta de cada lado com a célula de fora livre (o passageiro chega); a linha de 6 ou mais
			if (linha.size() < 8) {
				continue;
			}
			List<int[]> trechos = linha.subList(1, Math.min(linha.size() - 1, quer + 1));
			if (trechos.size() < 6) {
				continue;
			}
			int rumoA = emX ? 3 : 0;
			int rumoB = emX ? 1 : 2;
			List<Integer> postas = new ArrayList<>();
			boolean mala = false;
			boolean inteira = true;
			for (int k = 0; k < trechos.size() && inteira; k++) {
				int[] c = trechos.get(k);
				int v;
				int rumo;
				if (k == 0 || k == trechos.size() - 1) {
					v = r.nextDouble() < 0.25 ? 4 : 1;
					rumo = k == 0 ? rumoA : rumoB;
				} else {
					double u = r.nextDouble();
					v = u < 0.15 ? 2 : u < 0.30 ? 3 : u < 0.38 && !mala ? 5 : 0;
					mala |= v == 5;
					rumo = r.nextBoolean() ? rumoA : rumoB;
				}
				if (por(s, q, c[0], c[1], Mobilia.ESTEIRA_ROLANTE_PLANA, rumo, gastoOuInteiro(q), v)) {
					postas.add(c[1] * s.w + c[0]);
				} else {
					inteira = false;
				}
			}
			if (!inteira) {
				for (int j : postas) {
					q.ocupa[j] = null;
					q.postos--;
				}
				continue;
			}
			// as pontas reservadas por fora (o lugar de entrar)
			int[] a = linha.get(0);
			int[] b = linha.get(trechos.size() + 1 < linha.size() ? trechos.size() + 1 : linha.size() - 1);
			s.c.reservada[a[1] * s.w + a[0]] = true;
			s.c.reservada[b[1] * s.w + b[0]] = true;
			return true;
		}
		return false;
	}

	/** O MEDIDOR DE BAGAGEM (AE 10) ao lado do balcão do portão (de um lado ou do outro, ou na frente): vazio 55%, a mala entalada 25%, torto 20%. */
	static boolean medidor(Interiores.Sala s, Interiores.Arranjo q, int balcao, int cor) {
		int rumo = s.a.rumo[balcao];
		int estado = pesos(q.r, 55, 25, 20);
		int c = q.r.nextDouble() < 0.75 ? cor : q.r.nextInt(4);
		for (int k : new int[] {1, 3, 0}) {
			int d = (rumo + k) & 3;
			int x = balcao % s.w + Comodos.DX[d];
			int z = balcao / s.w + Comodos.DZ[d];
			if (s.c.contem(x, z) && !s.emprestada[z * s.w + x]) {
				Mobilia.Estado e = q.r.nextDouble() < 0.08 ? Mobilia.Estado.TOMBADO : gastoOuInteiro(q);
				if (por(s, q, x, z, Mobilia.MEDIDOR_DE_BAGAGEM, rumo, e, c * 3 + estado)) {
					return true;
				}
			}
		}
		return false;
	}
}
