package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuartelEDelegacia;
import com.devilsden.ruinas.cidade.QuartelEDelegacia.Retangulo;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A EMERGÊNCIA DA FRENTE 4S (a decoração parte 3, a onda 4, 12/11/2026; a lista §3.1 e §3.2; as fichas EM 9, 11, 14, 16, 18, 19, 24, 29 e 34
 * e LA 34). Tudo é proposta do agente; a palavra final é a foto no jogo.
 * <ul>
 * <li>OS CÔMODOS QUE A 2A DEIXOU PARA A ONDA 4 (os cortes da 2A; a promocao): na delegacia de 2 andares, das salas de cima que a 2A fez
 * investigadores, a menor vira a SALA_DE_PROVAS e a seguinte o CARTORIO; no presídio, parte das oficinas do 2º pavilhão vira a OFICINA_DE_COSTURA
 * e o térreo grande do 3º pavilhão, a LAVANDERIA_DO_PRESIDIO. Cada cômodo promovido é refeito com a receita dele e o sorteio da 4S (os outros
 * não andam): o armário de provas, a máquina de escrever, a máquina de costura e a lavadora definem o lugar.</li>
 * <li>OS ITENS NOVOS (o pós-passe da 4S; os de antes não andam): o espelho falso no interrogatório (de 1 a 3 emendados); a bandeja da cela
 * ao lado do beliche e a grade arrombada (as variantes da grade e da porta da cela de hoje, trocadas no lugar); o suporte de EPR, o
 * cilindro rolado e a mangueira estendida na garagem do quartel; o abrigo de mangueira nos públicos e no comércio; e, no prédio inteiro,
 * o canto da identificação da delegacia (a régua de altura na parede e o tripé virado para ela).</li>
 * </ul>
 * Tudo só com a RegraDa4S ativa.
 */
public final class Emergencia4S {
	/** O sal da 4S na emergência (o sorteio próprio de cada cômodo e os dados de cada prédio; único na decoração). */
	static final long SAL = 0xE4E5_DEC0_4500_4502L;
	static final long CHAVE_DA_RECEITA = 0x4511L;
	static final long CHAVE_DO_POS_PASSE = 0x4512L;

	/** Os ambientes novos da 4S na emergência (os que a regra promove). */
	public static final Set<Ambiente> NOVOS = EnumSet.of(Ambiente.SALA_DE_PROVAS, Ambiente.CARTORIO, Ambiente.OFICINA_DE_COSTURA,
			Ambiente.LAVANDERIA_DO_PRESIDIO);

	/** Os públicos e o comércio do abrigo de mangueira (os cômodos grandes de circulação: o corredor, o saguão, o salão). */
	static final Set<Ambiente> DO_ABRIGO = EnumSet.of(Ambiente.SHOPPING, Ambiente.RECEPCAO, Ambiente.CORREDOR_DO_HOSPITAL, Ambiente.DELEGACIA,
			Ambiente.GARAGEM_DOS_BOMBEIROS, Ambiente.AGENCIA, Ambiente.MERCADO, Ambiente.ESCOLA, Ambiente.SAGUAO, Ambiente.ESPERA,
			Ambiente.PRACA_DE_ALIMENTACAO, Ambiente.ADMINISTRACAO);

	/** Os ambientes de cada peça da 4S na emergência (a complementaridade: o Frente4STest reprova a peça fora da lista dela). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.ARMARIO_DE_PROVAS, EnumSet.of(Ambiente.SALA_DE_PROVAS)),
			Map.entry(Mobilia.ESPELHO_FALSO, EnumSet.of(Ambiente.INTERROGATORIO)),
			Map.entry(Mobilia.REGUA_DE_ALTURA, EnumSet.of(Ambiente.DELEGACIA)),
			Map.entry(Mobilia.TRIPE_DE_CAMERA, EnumSet.of(Ambiente.DELEGACIA)),
			Map.entry(Mobilia.MAQUINA_DE_COSTURA, EnumSet.of(Ambiente.OFICINA_DE_COSTURA)),
			Map.entry(Mobilia.BANDEJA_DA_CELA, EnumSet.of(Ambiente.CELA, Ambiente.DELEGACIA)),
			Map.entry(Mobilia.SUPORTE_DE_EPR, EnumSet.of(Ambiente.GARAGEM_DOS_BOMBEIROS)),
			Map.entry(Mobilia.MANGUEIRA_ESTENDIDA, EnumSet.of(Ambiente.GARAGEM_DOS_BOMBEIROS)),
			Map.entry(Mobilia.ABRIGO_DE_MANGUEIRA, EnumSet.copyOf(DO_ABRIGO)));

	// ---------------------------------------------------------------------------------------- as chances (proposta do agente)
	static final double SALA_DE_PROVAS = 0.65;
	static final double CARTORIO = 0.6;
	/** Com uma sala de investigadores só: ela vira a sala de provas ou o cartório. */
	static final double UMA_SO = 0.5;
	static final double COSTURA_NA_OFICINA = 0.45;
	static final double LAVANDERIA_NO_PRESIDIO = 0.6;
	static final double DEFINE = 0.78;
	static final double ESPELHO = 0.55;
	static final double IDENTIFICACAO = 0.35;
	static final double BANDEJA = 0.35;
	static final double GRADE_ARROMBADA = 0.2;
	static final double EPR = 0.45;
	static final double CILINDRO_ROLADO = 0.25;
	static final double MANGUEIRA = 0.35;
	static final double ABRIGO = 0.22;

	private Emergencia4S() {
	}

	/** O sorteio da 4S num cômodo da emergência (a chave diz qual: a receita, o pós-passe). */
	static SplittableRandom sorteio(long semente, Comodo c, long chave) {
		return Interiores4S.sorteio(SAL, semente, c, chave);
	}

	// ================================================================================================= a regra dos cômodos

	/**
	 * A PROMOÇÃO DA 4S (conta pura, o mesmo em qualquer ordem dos chunks; o dev e o teste a leem): o ambiente de cada cômodo com a 4S, a
	 * partir da promoção da 2A (InterioresDaEmergencia.promocao), e quais a 4S refaz. Fora da delegacia e do presídio, ou na regra de antes,
	 * os da 2A, nenhum refeito.
	 */
	public static InterioresDaEmergencia.Promocao promocao(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base) {
		InterioresDaEmergencia.Promocao da2A = InterioresDaEmergencia.promocao(p, v, comodos, base);
		Ambiente[] a = da2A.ambientes().clone();
		boolean[] refazer = new boolean[a.length];
		if (!RegraDa4S.ativa()) {
			return new InterioresDaEmergencia.Promocao(a, refazer);
		}
		long semente = p.semente();
		if (p.tipo() == Predio.Tipo.DELEGACIA) {
			// as salas de cima da delegacia de 2 andares que ficaram DELEGACIA (as dos investigadores que a 2A refez e as de mais de uma porta
			// que ela deixou), de 6 a 60 células, fora a maior (o hall da escada), da menor para a maior
			int andarDeCima = 1 + Predio.ALTURA_DO_ANDAR;
			List<Integer> salas = new ArrayList<>();
			int maior = -1;
			for (int k = 0; k < a.length; k++) {
				Comodo c = comodos.get(k);
				if (c.y == andarDeCima && a[k] == Ambiente.DELEGACIA && c.tamanho() >= 6 && (maior < 0 || c.tamanho() > comodos.get(maior).tamanho())) {
					maior = k;
				}
			}
			for (int k = 0; k < a.length; k++) {
				Comodo c = comodos.get(k);
				if (k != maior && c.y == andarDeCima && a[k] == Ambiente.DELEGACIA && c.tamanho() >= 6 && c.tamanho() <= 60) {
					salas.add(k);
				}
			}
			salas.sort(Comparator.comparingInt((Integer k) -> comodos.get(k).tamanho()).thenComparingInt(k -> k));
			if (salas.size() >= 2) {
				int j = 0;
				if (Interiores.dado(semente, SAL, 0x4E10_0001L) < SALA_DE_PROVAS) {
					promover(a, refazer, salas.get(j++), Ambiente.SALA_DE_PROVAS);
				}
				if (Interiores.dado(semente, SAL, 0x4E10_0002L) < CARTORIO) {
					promover(a, refazer, salas.get(j), Ambiente.CARTORIO);
				}
			} else if (salas.size() == 1 && Interiores.dado(semente, SAL, 0x4E10_0003L) < UMA_SO) {
				promover(a, refazer, salas.get(0), Interiores.dado(semente, SAL, 0x4E10_0004L) < 0.5 ? Ambiente.SALA_DE_PROVAS : Ambiente.CARTORIO);
			}
		} else if (p.tipo() == Predio.Tipo.PRESIDIO) {
			for (int k = 0; k < a.length; k++) {
				if (a[k] == Ambiente.OFICINA_DO_PRESIDIO && Interiores.dado(semente, SAL, 0x4E10_0005L) < COSTURA_NA_OFICINA) {
					promover(a, refazer, k, Ambiente.OFICINA_DE_COSTURA);
				}
			}
			// a lavanderia: o térreo grande do 2º pavilhão (o presídio tem 2 no máximo) quando a 2A não fez a oficina nele
			List<Retangulo> pav = QuartelEDelegacia.pavilhoesDoPresidio(p, v);
			boolean temOficina = false;
			for (Ambiente am : a) {
				temOficina |= am == Ambiente.OFICINA_DO_PRESIDIO || am == Ambiente.OFICINA_DE_COSTURA;
			}
			if (pav.size() >= 2 && !temOficina && Interiores.dado(semente, SAL, 0x4E10_0006L) < LAVANDERIA_NO_PRESIDIO) {
				int lavanderia = -1;
				for (int k = 0; k < a.length; k++) {
					Comodo c = comodos.get(k);
					int n = c.tamanho();
					if (c.y == 1 && n > 16 && base[k] != Ambiente.NENHUM && a[k] == base[k] && 2 * dentro(p, c, pav.get(1)) >= n
							&& (lavanderia < 0 || n > comodos.get(lavanderia).tamanho())) {
						lavanderia = k;
					}
				}
				promover(a, refazer, lavanderia, Ambiente.LAVANDERIA_DO_PRESIDIO);
			}
		}
		return new InterioresDaEmergencia.Promocao(a, refazer);
	}

	private static void promover(Ambiente[] a, boolean[] refazer, int k, Ambiente amb) {
		if (k >= 0) {
			a[k] = amb;
			refazer[k] = true;
		}
	}

	/** Quantas células do cômodo caem no retângulo do mundo. */
	private static int dentro(Predio p, Comodo c, Retangulo r) {
		int n = 0;
		for (int i : c.celulas) {
			n += r != null && r.contem(p.x0() + i % c.largura, p.z0() + i / c.largura) ? 1 : 0;
		}
		return n;
	}

	/** Promove e refaz os cômodos da 4S (o gancho no Interiores4S.refazer), com a regra do mundo. */
	static void comodos(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (p.tipo() != Predio.Tipo.DELEGACIA && p.tipo() != Predio.Tipo.PRESIDIO) {
			return;
		}
		InterioresDaEmergencia.Promocao pr = promocao(p, v, comodos, base);
		for (int k = 0; k < comodos.size(); k++) {
			if (!pr.refazer()[k] || salas[k] == null) {
				continue;
			}
			Comodo c = comodos.get(k);
			Ambiente amb = pr.ambientes()[k];
			Interiores.Arranjo a = new Interiores.Arranjo(c, p.estado(), false, sorteio(p.semente(), c, CHAVE_DA_RECEITA), p.frente(), amb);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			receita(a, amb, c.tamanho());
			Interiores4S.regraDoMundo(v, a);
			salas[k] = new Interiores.Sala(a, p, salas[k].v, amb);
			salas[k].semQuadroNoAr();
		}
	}

	// ================================================================================================= as receitas

	/** A receita do cômodo promovido da 4S (o refazer; o Interiores.mobiliar também a chama). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		switch (amb) {
			case SALA_DE_PROVAS -> salaDeProvas(a, n);
			case CARTORIO -> cartorio(a, n);
			case OFICINA_DE_COSTURA -> costura(a, n);
			case LAVANDERIA_DO_PRESIDIO -> Saude4S.receita(a, amb, n);
			default -> {
			}
		}
	}

	/**
	 * A SALA DE PROVAS: os ARMÁRIOS-GAIOLA de provas (o que define, em DEFINE: 1 a 3 na parede), cada um cheio, arrombado (a tela rasgada e
	 * os sacos no chão), vazio ou meio cheio; os arquivos, as caixas de papelão, a prateleira, a mesa do responsável, a papelada.
	 */
	private static void salaDeProvas(Interiores.Arranjo a, int n) {
		if (a.r.nextDouble() < DEFINE && a.corrida(Mobilia.ARMARIO_DE_PROVAS, 1 + (n >= 12 ? 1 : 0) + a.r.nextInt(2)) != null) {
			for (int[] e : a.daCorrida) {
				double u = a.r.nextDouble() * (0.6 + 0.4 * a.estadoDoPredio);
				a.variante[e[1] * a.w + e[0]] = u < 0.14 ? 1 : u < 0.28 ? 2 : u < 0.5 ? 3 : 0;
			}
		}
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 1 + a.r.nextInt(2));
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 1);
		}
		if (n >= 9 && a.r.nextDouble() < 0.4) {
			a.corridaComCadeiras(Mobilia.MESA_DE_ESCRITORIO, 1, Mobilia.CADEIRA_GIRATORIA, 0.8);
		}
		for (int k = 1 + n / 15; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/**
	 * O CARTÓRIO: as mesas do escrivão com a MÁQUINA DE ESCREVER (o 8º ao 11º desenho da mesa de escritório, pela base 6: com a folha no rolo,
	 * sem a folha com a pilha, coberta pela capa encardida, a folha e a pilha; o que define, em DEFINE), as giratórias, os arquivos, o balcão
	 * do atendimento perto da porta, a papelada.
	 */
	private static void cartorio(Interiores.Arranjo a, int n) {
		boolean maquinas = a.r.nextDouble() < DEFINE;
		int mesas = 1 + (n >= 14 ? 1 : 0) + (n >= 24 ? 1 : 0);
		if (a.corridaComCadeiras(Mobilia.MESA_DE_ESCRITORIO, mesas, Mobilia.CADEIRA_GIRATORIA, 0.85) == 0) {
			a.ilha(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
		}
		boolean alguma = false;
		for (int i : a.c.celulas) {
			if (a.ocupa[i] == Mobilia.MESA_DE_ESCRITORIO && maquinas && (!alguma || a.r.nextDouble() < 0.6)) {
				a.variante[i] = 7 + Interiores4S.pesos(a.r, 0.45, 0.2, 0.2, 0.15);
				alguma = true;
			}
		}
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 2 + a.r.nextInt(2));
		if (n >= 10 && a.r.nextDouble() < 0.4) {
			a.balcao(1, 2, Mobilia.BALCAO, Mobilia.BALCAO, false);
		}
		for (int k = 1 + n / 12; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/**
	 * A OFICINA DE COSTURA do presídio: as MÁQUINAS DE COSTURA (o que define, em DEFINE) em fileiras com a cadeira de plástico de quem costura
	 * (no salão grande) e na parede; a industrial (a maioria) e a de pedal, a cabeça caída, coberta, os retalhos no chão; os cestos, os
	 * engradados, a mesa de corte, a arara com os uniformes.
	 */
	private static void costura(Interiores.Arranjo a, int n) {
		if (a.r.nextDouble() < DEFINE) {
			if (n >= 30) {
				a.fileiras(Mobilia.MAQUINA_DE_COSTURA, 2, Mobilia.CADEIRA_DE_PLASTICO, 2 + n / 30);
			}
			a.corridaComCadeiras(Mobilia.MAQUINA_DE_COSTURA, 2 + a.r.nextInt(3), Mobilia.CADEIRA_DE_PLASTICO, 0.6);
			for (int i : a.c.celulas) {
				if (a.ocupa[i] == Mobilia.MAQUINA_DE_COSTURA) {
					double u = a.r.nextDouble() * (0.6 + 0.4 * a.estadoDoPredio);
					a.variante[i] = u < 0.1 ? 1 : u < 0.14 ? 3 : u < 0.22 ? 4 : u < 0.3 ? 5 : u < 0.34 ? 6 : a.r.nextDouble() < 0.2 ? 2 : 0;
				}
			}
		}
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			if (!a.canto(Mobilia.CESTO_DE_ROUPA)) {
				a.solto(Mobilia.CESTO_DE_ROUPA);
			}
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.MESA_DE_REFEITORIO, 1);
		}
		if (a.r.nextDouble() < 0.3) {
			a.corrida(Mobilia.ARARA_DE_ROUPAS, 1);
		}
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.ENGRADADOS);
		}
		for (int k = n / 40; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	// ================================================================================================= o pós-passe da 4S

	/** O pós-passe da 4S na emergência (no cômodo, com o sorteio da 4S): cada peça nos lugares da lista dela. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
		SplittableRandom r = q.r;
		switch (s.ambiente) {
			case INTERROGATORIO -> {
				if (r.nextDouble() < ESPELHO) {
					espelho(s, q);
				}
			}
			case CELA, DELEGACIA -> {
				if (s.ambiente == Ambiente.CELA || p.tipo() == Predio.Tipo.DELEGACIA) {
					cela(s, q);
				}
			}
			case GARAGEM_DOS_BOMBEIROS -> {
				if (r.nextDouble() < EPR) {
					epr(s, q);
				}
				if (r.nextDouble() < MANGUEIRA) {
					mangueira(s, q);
				}
			}
			default -> {
			}
		}
		if (DO_ABRIGO.contains(s.ambiente) && s.c.tamanho() >= 12 && r.nextDouble() < ABRIGO) {
			abrigo(s, q);
		}
	}

	/**
	 * O ESPELHO FALSO do interrogatório, no bloco de cima do piso: de 1 a 3 blocos emendados ao longo de uma parede de verdade (as pontas
	 * pela posição: o sozinho, a esquerda, o meio, a direita); o inteiro, o trincado e o estilhaçado; o sozinho torto, pendurado por uma ponta.
	 */
	private static void espelho(Interiores.Sala s, Interiores.Arranjo q) {
		int estado = Interiores4S.pesos(q.r, 0.6 * (0.6 + 0.4 * q.estadoDoPredio), 0.25, 0.15);
		int quantos = Interiores4S.pesos(q.r, 0.3, 0.4, 0.3) + 1;
		List<int[]> paredes = new ArrayList<>();
		for (int i : s.c.celulas) {
			for (int k = 0; k < 4; k++) {
				if ((s.c.paredes[i] & (1 << k)) != 0) {
					paredes.add(new int[] {i, (k + 2) & 3});
				}
			}
		}
		for (int t = 0; t < 10 && !paredes.isEmpty(); t++) {
			int[] e = paredes.get(q.r.nextInt(paredes.size()));
			int rumo = e[1];
			int dir = (rumo + 1) & 3;
			List<Integer> fila = new ArrayList<>();
			int x = e[0] % s.w;
			int z = e[0] / s.w;
			while (fila.size() < quantos && s.c.contem(x, z) && (s.c.paredes[z * s.w + x] & (1 << ((rumo + 2) & 3))) != 0 && cabeNaParede(s, z * s.w + x, rumo)) {
				fila.add(z * s.w + x);
				x += Comodos.DX[dir];
				z += Comodos.DZ[dir];
			}
			if (fila.isEmpty()) {
				continue;
			}
			for (int k = 0; k < fila.size(); k++) {
				int ponta = fila.size() == 1 ? 0 : k == 0 ? 1 : k == fila.size() - 1 ? 3 : 2;
				int v = estado * 4 + ponta;
				if (fila.size() == 1 && q.r.nextDouble() < 0.12) {
					v = 12;
				}
				s.naParedeEm(fila.get(k), Mobilia.ESPELHO_FALSO, rumo, v, q);
			}
			return;
		}
	}

	/** O de parede cabe na célula i (o bloco de cima livre de outro de parede e do que passa do bloco, a parede de verdade atrás nele)? */
	private static boolean cabeNaParede(Interiores.Sala s, int i, int rumo) {
		int x = i % s.w;
		int z = i / s.w;
		return !s.c.reservada[i] && s.livreEmCima(x, z, true) && s.paredeEmCima(x, z, (rumo + 2) & 3);
	}

	/**
	 * A CELA: a BANDEJA (35% das celas com beliche): de pé encostada no beliche (as costas viradas para ele), ou no chão perto dele (virada, com
	 * a caneca, só a caneca, empilhadas, com a sacola de roupas); a GRADE ARROMBADA (20% das celas com grade: as barras entortadas, a serrada,
	 * a ferrugem forte; a porta arrancada no chão, entortada, enferrujada), trocadas no lugar.
	 */
	private static void cela(Interiores.Sala s, Interiores.Arranjo q) {
		List<Integer> beliches = s.onde(Mobilia.BELICHE);
		if (!beliches.isEmpty() && q.r.nextDouble() < BANDEJA) {
			int i = beliches.get(q.r.nextInt(beliches.size()));
			int v = Interiores4S.pesos(q.r, 0.3, 0.15, 0.15, 0.12, 0.1, 0.05, 0.13);
			boolean posta = false;
			for (int k = 0; k < 4 && !posta; k++) {
				int x = i % s.w + Comodos.DX[k];
				int z = i / s.w + Comodos.DZ[k];
				// de pé: as costas (z 16 do modelo) viradas para o beliche, a frente para longe dele (o rumo k)
				posta = s.c.contem(x, z) && Interiores4S.por(s, q, x, z, Mobilia.BANDEJA_DA_CELA, v == 0 ? k : q.r.nextInt(4), Mobilia.Estado.GASTO, v);
			}
		}
		List<Integer> grades = s.onde(Mobilia.GRADE_DE_CELA);
		List<Integer> portas = s.onde(Mobilia.PORTA_DE_CELA);
		if (!grades.isEmpty() && q.r.nextDouble() < GRADE_ARROMBADA) {
			for (int k = 1 + q.r.nextInt(2); k > 0; k--) {
				int i = grades.get(q.r.nextInt(grades.size()));
				s.a.variante[i] = Interiores4S.pesos(q.r, 0, 0.4, 0.25, 0.35);
			}
			for (int i : portas) {
				if (q.r.nextDouble() < 0.6) {
					s.a.variante[i] = Interiores4S.pesos(q.r, 0, 0.35, 0.3, 0.35);
				}
			}
		}
	}

	/**
	 * O SUPORTE DE EPR na parede da garagem (cheio, com 1 ou 2 lugares vazios, um conjunto caído na frente, o visor trincado, vazio) e, às
	 * vezes, um CILINDRO solto rolado no chão longe dele (a variante 6).
	 */
	private static void epr(Interiores.Sala s, Interiores.Arranjo q) {
		int v = Interiores4S.pesos(q.r, 0.35 * (0.6 + 0.4 * q.estadoDoPredio), 0.15, 0.12, 0.13, 0.12, 0.13);
		if (Interiores4S.encostado(s, q, Mobilia.SUPORTE_DE_EPR, v, -1) != null && q.r.nextDouble() < CILINDRO_ROLADO) {
			List<Integer> soltas = new ArrayList<>();
			for (int i : s.c.celulas) {
				if (s.c.paredes[i] == 0 && q.livre(i % s.w, i / s.w)) {
					soltas.add(i);
				}
			}
			for (int t = 0; t < 6 && !soltas.isEmpty(); t++) {
				int i = soltas.get(q.r.nextInt(soltas.size()));
				if (Interiores4S.por(s, q, i % s.w, i / s.w, Mobilia.SUPORTE_DE_EPR, q.r.nextInt(4), Mobilia.Estado.GASTO, 6)) {
					return;
				}
			}
		}
	}

	/**
	 * A MANGUEIRA ESTENDIDA no chão da garagem (seca): um trecho de 2 a 5 células em linha reta (a reta, o S, o engate, a rasgada) que
	 * termina na PONTA com o esguicho ou MEIO ENROLADA; quando a linha bate em algo, a CURVA vira para o lado livre e segue. As formas pelo
	 * vizinho: o rumo de cada pedaço é o da linha (a ponta olha para onde a mangueira vai).
	 */
	private static void mangueira(Interiores.Sala s, Interiores.Arranjo q) {
		for (int t = 0; t < 6; t++) {
			int i = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
			int d = q.r.nextInt(4);
			List<int[]> pedacos = new ArrayList<>();
			int x = i % s.w;
			int z = i / s.w;
			int quantos = 2 + q.r.nextInt(4);
			boolean virou = false;
			while (pedacos.size() < quantos && q.livre(x, z) && !s.emprestada[z * s.w + x]) {
				pedacos.add(new int[] {x, z, d, -1});
				int nx = x + Comodos.DX[d];
				int nz = z + Comodos.DZ[d];
				if (!virou && pedacos.size() < quantos && !q.livre(nx, nz)) {
					// a curva: vira para um lado livre (a direita do rumo, a curva com o rumo d; a esquerda, com o rumo d + 1)
					int direita = (d + 1) & 3;
					int esquerda = (d + 3) & 3;
					int[] ultimo = pedacos.get(pedacos.size() - 1);
					if (q.livre(x + Comodos.DX[direita], z + Comodos.DZ[direita])) {
						ultimo[3] = d;
						d = direita;
						virou = true;
					} else if (q.livre(x + Comodos.DX[esquerda], z + Comodos.DZ[esquerda])) {
						ultimo[3] = (d + 1) & 3;
						d = esquerda;
						virou = true;
					}
					nx = x + Comodos.DX[d];
					nz = z + Comodos.DZ[d];
				}
				x = nx;
				z = nz;
			}
			if (pedacos.size() < 2) {
				continue;
			}
			boolean enrolada = q.r.nextDouble() < 0.3;
			boolean suja = q.r.nextDouble() < 0.2;
			for (int k = 0; k < pedacos.size(); k++) {
				int[] e = pedacos.get(k);
				int v;
				int rumo = e[2];
				if (e[3] >= 0) {
					v = suja ? 8 : 1;
					rumo = e[3];
				} else if (k == pedacos.size() - 1) {
					v = enrolada ? 5 : suja ? 9 : 3;
				} else {
					double u = q.r.nextDouble();
					v = u < 0.12 ? 2 : u < 0.22 ? 4 : u < 0.3 ? 6 : suja ? 7 : 0;
				}
				Interiores4S.por(s, q, e[0], e[1], Mobilia.MANGUEIRA_ESTENDIDA, rumo, Interiores4S.gastoOuInteiro(q), v);
			}
			return;
		}
	}

	/**
	 * O ABRIGO DE MANGUEIRA na parede (o bloco de cima do piso), perto de uma entrada (a até 4 passos): fechado, o vidro quebrado, aberto e
	 * vazio, sem a porta, a mangueira meio para fora, com o acionador, desbotado (mais no destruído).
	 */
	private static void abrigo(Interiores.Sala s, Interiores.Arranjo q) {
		int v = Interiores4S.pesos(q.r, 0.36 * (0.6 + 0.4 * q.estadoDoPredio), 0.15, 0.12, 0.1, 0.1, 0.12, 0.06);
		int[] dist = q.distancias();
		List<int[]> paredes = new ArrayList<>();
		for (int i : s.c.celulas) {
			if (dist[i] < 0 || dist[i] > 4) {
				continue;
			}
			for (int k = 0; k < 4; k++) {
				if ((s.c.paredes[i] & (1 << k)) != 0) {
					paredes.add(new int[] {i, (k + 2) & 3});
				}
			}
		}
		for (int t = 0; t < 8 && !paredes.isEmpty(); t++) {
			int[] e = paredes.get(q.r.nextInt(paredes.size()));
			if (cabeNaParede(s, e[0], e[1]) && s.naParedeEm(e[0], Mobilia.ABRIGO_DE_MANGUEIRA, e[1], v, q)) {
				return;
			}
		}
		Interiores4S.naParede(s, q, Mobilia.ABRIGO_DE_MANGUEIRA, v);
	}

	// ================================================================================================= o do prédio inteiro

	/**
	 * O CANTO DA IDENTIFICAÇÃO da delegacia (EM 16; em IDENTIFICACAO das delegacias, num cômodo da delegacia): a RÉGUA DE ALTURA colada numa
	 * parede de verdade (a régua com os números, ou o painel de faixas) e o TRIPÉ a 2 células na frente dela, virado para ela (com a câmera,
	 * sem a câmera, caído); sem lugar para o tripé, só a régua.
	 */
	static void doPredio(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		if (p.tipo() != Predio.Tipo.DELEGACIA || Interiores.dado(p.semente(), SAL, 0x4E1D_0001L) >= IDENTIFICACAO) {
			return;
		}
		List<Integer> candidatas = new ArrayList<>();
		for (int k = 0; k < salas.length; k++) {
			if (salas[k] != null && salas[k].ambiente == Ambiente.DELEGACIA && salas[k].c.tamanho() >= 9) {
				candidatas.add(k);
			}
		}
		if (candidatas.isEmpty()) {
			return;
		}
		int k = candidatas.get((int) (Interiores.dado(p.semente(), SAL, 0x4E1D_0002L) * candidatas.size()));
		Interiores.Sala s = salas[k];
		Interiores.Arranjo q = new Interiores.Arranjo(s.a, sorteio(p.semente(), s.c, 0x4E1D_0003L));
		int regua = q.r.nextDouble() < 0.7 ? 0 : 1;
		int tripe = Interiores4S.pesos(q.r, 0.55, 0.25, 0.2);
		List<int[]> encostos = q.encostos(false);
		// as paredes com o tripé a 2 na frente primeiro; sem nenhuma, só a régua
		for (int fase = 0; fase < 2; fase++) {
			for (int t = 0; t < 10 && !encostos.isEmpty(); t++) {
				int[] e = encostos.get(q.r.nextInt(encostos.size()));
				int fx = e[0] + 2 * Comodos.DX[e[2]];
				int fz = e[1] + 2 * Comodos.DZ[e[2]];
				boolean comTripe = q.livre(fx, fz) && q.livre(e[0] + Comodos.DX[e[2]], e[1] + Comodos.DZ[e[2]]);
				if (fase == 0 && !comTripe || !Interiores4S.por(s, q, e[0], e[1], Mobilia.REGUA_DE_ALTURA, e[2], Interiores4S.gastoOuInteiro(q), regua)) {
					continue;
				}
				if (comTripe) {
					Interiores4S.por(s, q, fx, fz, Mobilia.TRIPE_DE_CAMERA, (e[2] + 2) & 3, Interiores4S.gastoOuInteiro(q), tripe);
				}
				return;
			}
		}
	}
}
