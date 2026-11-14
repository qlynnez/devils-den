package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A PROVA DA AUTOAUDITORIA FINAL DA DECORAÇÃO PARTE 3 (13/11/2026): os consertos dos tetos e da complementaridade que a medida cheia do
 * medidor pediu (o VariedadeTest -Dvariedade=cheia e o censo da parte 3), atrás da RegraDaAutoauditoria:
 * <ul>
 * <li>OS TETOS (a lista §7.1: cada item em 20 a 60% dos cômodos dele, até 80% o que define o cômodo, nenhum detalhe obrigatório em todos):
 * a maca de exame em 78% dos consultórios (era 90%), a mesa cirúrgica em 78% dos centros cirúrgicos (era em todos), a régua de gases em
 * 55% das UTIs (a chance era por leito: 82%), as bancadas em 78% dos laboratórios (em todos), a mesa chumbada em 78% dos interrogatórios
 * (em todos: a sala sem ela fica com as cadeiras soltas), a maca em 55% das salas de curativo (75%), as estantes em 55% dos coretos (65%),
 * o tanque em 78% das áreas de serviço (85%) e o EPI de prontidão em ~59% das garagens dos bombeiros (o dado do cômodo em 78% sobre os dois
 * sorteios do cabideiro e dos kits, que davam até 76%; a volta do integrador);</li>
 * <li>A COMPLEMENTARIDADE: a cadeira do chefe só no cômodo que ainda é escritório (a sala de provas da 2A, refeita antes, ganhava a cadeira de
 * diretor e às vezes virava a DIRETORIA) e o forro caído da 4D fora do cômodo do teto caído da 1D (o mesmo teto contado duas vezes).</li>
 * </ul>
 * A PROVA DO LIMITE: na regra de antes, o de antes exato (as provas das frentes de antes rodam nela); com os consertos, cômodo a cômodo, o
 * que muda é só: o cômodo de um dos 9 ambientes dos tetos que ficou sem a peça (o que ficou com ela sai igual: o mesmo dado de antes, ou o
 * dado do cômodo à parte; e o dos consertos do mesmo dado que não tinha a peça nem antes também); o cômodo do teto caído com o forro (só o
 * forro sai); e, no prédio com o cômodo do escritório refeito por outra frente, os cômodos da cadeira do chefe. Todo o resto, móvel a móvel,
 * igual. A ÚNICA EXCEÇÃO (a volta do integrador e a reverificação): as receitas de sempre tiram de um sorteio só, cômodo a cômodo na ordem
 * (Interiores.mobiliarComodos), e o cômodo do mesmo dado que perde a peça tira menos números (também o que não cabe a peça: o consultório
 * de 1 célula, em que a corrida tenta e não põe), e os de depois andam. Pode mudar ficando com a peça só o cômodo da receita de sempre (o
 * ambiente de hoje é o de base), com a receita de base mudada (Interiores.deAntes), depois de um cômodo de base do MESMO ambiente sem a peça
 * hoje: medido, 10 consultórios de postos de saúde (a 4S refaz as outras salas do posto com o sorteio dela), e só eles (o teste afirma a
 * contagem). E a regra do mundo (o InterioresTest.conferir) no que mudou.
 */
class AutoauditoriaDecoracaoTest {
	@BeforeEach
	void comOsConsertos() {
		RegraDaAutoauditoria.naLinhaDoTeste(false);
	}

	@AfterEach
	void semARegraDeAntes() {
		RegraDaAutoauditoria.naLinhaDoTeste(false);
	}

	/** Os ambientes dos tetos (o cômodo deles pode mudar inteiro: o sorteio de quem perde a peça anda). */
	static final Set<Ambiente> DOS_TETOS = EnumSet.of(Ambiente.CONSULTORIO, Ambiente.CENTRO_CIRURGICO, Ambiente.UTI, Ambiente.LABORATORIO,
			Ambiente.INTERROGATORIO, Ambiente.SALA_DE_CURATIVO, Ambiente.CORETO, Ambiente.AREA_DE_SERVICO, Ambiente.GARAGEM_DOS_BOMBEIROS);

	/**
	 * Os consertos do MESMO DADO de antes (a chance mais baixa no mesmo nextDouble): o cômodo sem a peça antes também fica sem ela, com os
	 * mesmos sorteios; os outros (o dado do cômodo à parte) pulam os sorteios da peça e podem mudar o resto do cômodo sem ela.
	 */
	static final Set<Ambiente> DO_MESMO_DADO = EnumSet.of(Ambiente.CONSULTORIO, Ambiente.SALA_DE_CURATIVO, Ambiente.CORETO, Ambiente.AREA_DE_SERVICO);

	/** O item de cada teto (o ambiente e a peça) e o teto da regra. */
	static final Object[][] TETOS = {{Ambiente.CONSULTORIO, Mobilia.MACA_DE_EXAME, 0.8}, {Ambiente.CENTRO_CIRURGICO, Mobilia.MESA_CIRURGICA, 0.8},
		{Ambiente.UTI, Mobilia.REGUA_DE_GASES, 0.6}, {Ambiente.LABORATORIO, Mobilia.BANCADA_DE_LABORATORIO, 0.8},
		{Ambiente.INTERROGATORIO, Mobilia.MESA_DE_INTERROGATORIO, 0.8}, {Ambiente.SALA_DE_CURATIVO, Mobilia.MACA_DE_EXAME, 0.6},
		{Ambiente.CORETO, Mobilia.ESTANTE_DE_PARTITURA, 0.6}, {Ambiente.AREA_DE_SERVICO, Mobilia.TANQUE_DE_LAVAR, 0.8},
		{Ambiente.GARAGEM_DOS_BOMBEIROS, Mobilia.EPI_DE_PRONTIDAO, 0.6}};

	/** A peça do teto do ambiente (null: não é dos tetos). */
	static Mobilia pecaDoTeto(Ambiente a) {
		for (Object[] t : TETOS) {
			if (t[0] == a) {
				return (Mobilia) t[1];
			}
		}
		return null;
	}

	/** Os miúdos que o pós-passe da 3I e da 4A põe na célula livre (o vestiário sem os bancos os recebe noutro lugar). */
	static final Set<String> MIUDOS = Set.of("LATINHA", "GARRAFA_PET", "JORNAL_NO_CHAO", "JORNAL_ENROLADO", "REVISTAS", "PAPELADA", "EPIS_LARGADOS");

	/**
	 * A amostra: a das digitais da 2S (os 20 tipos), mais as delegacias de 2 andares da 2A, as praças, as casas, os postos de saúde e os
	 * quartéis dos bombeiros (as garagens do EPI de prontidão: 20 ou mais).
	 */
	static List<Predio> amostra() {
		List<Predio> l = new ArrayList<>();
		for (List<Predio> t : DigitaisDa2STest.amostra().values()) {
			l.addAll(t);
		}
		l.addAll(Frente2ATest.amostra(Tipo.DELEGACIA, 300, 7));
		l.addAll(Frente2ATest.amostra(Tipo.TERMINAL, 40, 12));
		l.addAll(Frente2ATest.amostra(Tipo.PRESIDIO, 40, 13));
		l.addAll(Frente2ATest.amostra(Tipo.PRACA, 200, 8));
		l.addAll(Frente2ATest.amostra(Tipo.PARQUE, 120, 9));
		l.addAll(Frente2ATest.amostra(Tipo.SOBRADO, 600, 10));
		l.addAll(Frente2ATest.amostra(Tipo.CASA, 600, 14));
		l.addAll(Frente2ATest.amostra(Tipo.HOSPITAL, 60, 11));
		l.addAll(Frente4STest.postos(200));
		l.addAll(Frente2ATest.amostra(Tipo.BOMBEIROS, 80, 15));
		return l;
	}

	/** Os móveis das receitas de sempre (Interiores.deAntes: antes dos pós-passes e dos refazeres das frentes) de cada cômodo. */
	static Map<Integer, List<String>> daBase(Predio p, List<Comodo> cs, List<Interiores.Movel> moveis) {
		Map<Integer, List<String>> d = new TreeMap<>();
		for (Interiores.Movel mv : moveis) {
			int k = mv.mobilia().noTeto() && mv.estado() != Mobilia.Estado.TOMBADO ? pendurado(cs, mv.x() - p.x0(), mv.y() - p.piso(), mv.z() - p.z0()) : -1;
			k = k >= 0 ? k : comodoDe(cs, mv.x() - p.x0(), mv.y() - p.piso(), mv.z() - p.z0());
			d.computeIfAbsent(k, q -> new ArrayList<>()).add(mv.toString());
		}
		return d;
	}

	/** Os móveis e os emprestados de cada cômodo (o texto, na ordem), e os de fora de todo cômodo (o índice -1). */
	static Map<Integer, List<String>> porComodo(Predio p, List<Comodo> cs, Interiores.Mobiliado m) {
		Map<Integer, List<String>> d = new TreeMap<>();
		for (Interiores.Movel mv : m.moveis()) {
			// o pendurado no teto (o foco cirúrgico) é do cômodo de baixo: procura primeiro 1 a 6 abaixo (o pé-direito do hospital)
			int k = mv.mobilia().noTeto() && mv.estado() != Mobilia.Estado.TOMBADO ? pendurado(cs, mv.x() - p.x0(), mv.y() - p.piso(), mv.z() - p.z0()) : -1;
			k = k >= 0 ? k : comodoDe(cs, mv.x() - p.x0(), mv.y() - p.piso(), mv.z() - p.z0());
			d.computeIfAbsent(k, q -> new ArrayList<>()).add(mv.toString());
		}
		for (Interiores.Emprestado e : m.emprestados()) {
			int k = comodoDe(cs, e.x() - p.x0(), e.y() - p.piso(), e.z() - p.z0());
			d.computeIfAbsent(k, q -> new ArrayList<>()).add("emprestado:" + e);
		}
		return d;
	}

	/**
	 * O cômodo da célula: o do andar, ou o de baixo até 3 (o de parede fica 1 acima do piso, o pendurado no teto, 2 ou 3); senão, o de uma
	 * célula vizinha (o de parede na célula da parede, a metade do de dois blocos); ou -1.
	 */
	static int comodoDe(List<Comodo> cs, int lx, int ly, int lz) {
		int k = naCelula(cs, lx, ly, lz);
		for (int d = 0; d < 4 && k < 0; d++) {
			k = naCelula(cs, lx + Comodos.DX[d], ly, lz + Comodos.DZ[d]);
		}
		return k;
	}

	static int pendurado(List<Comodo> cs, int lx, int ly, int lz) {
		for (int d = 1; d <= 6; d++) {
			for (int k = 0; k < cs.size(); k++) {
				Comodo c = cs.get(k);
				if (c.y == ly - d && c.contem(lx, lz)) {
					return k;
				}
			}
		}
		return -1;
	}

	static int naCelula(List<Comodo> cs, int lx, int ly, int lz) {
		for (int d = 0; d <= 3; d++) {
			for (int k = 0; k < cs.size(); k++) {
				Comodo c = cs.get(k);
				if (c.y == ly - d && c.contem(lx, lz)) {
					return k;
				}
			}
		}
		return -1;
	}

	/** Quantas peças do móvel a lista tem. */
	static int conta(List<String> l, Mobilia m) {
		int n = 0;
		for (String s : l == null ? List.<String>of() : l) {
			n += s.contains("mobilia=" + m.name() + ",") ? 1 : 0;
		}
		return n;
	}

	static boolean tem(List<String> l, Mobilia m) {
		if (l == null) {
			return false;
		}
		for (String s : l) {
			if (s.contains("mobilia=" + m.name() + ",")) {
				return true;
			}
		}
		return false;
	}

	@Test
	void soMudaOQueOConsertoPede() {
		Map<String, Integer> mudados = new TreeMap<>();
		Map<Ambiente, int[]> comItem = new EnumMap<>(Ambiente.class);
		int predios = 0;
		int comodos = 0;
		int iguais = 0;
		int moveisIguais = 0;
		List<String> fora = new ArrayList<>();
		for (Predio p : amostra()) {
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> cs = Interiores.comodos(p, v);
			Interiores.Mobiliado novo = Interiores.mobiliado(p, v);
			Interiores.Mobiliado antes = RegraDaAutoauditoria.naRegraDeAntes(() -> Interiores.mobiliado(p, v));
			predios++;
			Map<Integer, List<String>> dn = porComodo(p, cs, novo);
			Map<Integer, List<String>> da = porComodo(p, cs, antes);
			// o prédio da cadeira do chefe: um cômodo do escritório que outra frente refez (antes, a DIRETORIA ou a cadeira de diretor nele)
			boolean doChefe = false;
			for (int k = 0; k < cs.size() && k < antes.ambientes().size(); k++) {
				Ambiente an = novo.ambientes().get(k);
				Ambiente aa = antes.ambientes().get(k);
				if (an != Ambiente.ESCRITORIO && an != Ambiente.DIRETORIA && (aa == Ambiente.DIRETORIA || tem(da.get(k), Mobilia.CADEIRA_DE_DIRETOR))
						&& !tem(dn.get(k), Mobilia.CADEIRA_DE_DIRETOR)) {
					doChefe = true;
				}
			}
			// O SORTEIO DO PRÉDIO ANDOU (a única exceção; a volta do integrador e a reverificação): as receitas de sempre (Interiores.deAntes) tiram
			// de um sorteio só, cômodo a cômodo na ordem; o cômodo do mesmo dado que perde a peça tira menos números (até o que não cabe nem a peça,
			// o consultório de 1 célula: a corrida tenta e não põe), e os de depois andam. A exceção: o cômodo da receita de sempre (o ambiente de
			// hoje é o de base), com a receita de base mudada, depois de um cômodo de base do MESMO ambiente sem a peça hoje
			Ambiente[] base = Interiores.ambientes(p, cs);
			Map<Integer, List<String>> baseHoje = daBase(p, cs, Interiores.deAntes(p, v));
			Map<Integer, List<String>> baseAntes = daBase(p, cs, RegraDaAutoauditoria.naRegraDeAntes(() -> Interiores.deAntes(p, v)));
			for (int k = -1; k < cs.size(); k++) {
				List<String> a = da.getOrDefault(k, List.of());
				List<String> n = dn.getOrDefault(k, List.of());
				Ambiente amb = k >= 0 && k < novo.ambientes().size() ? novo.ambientes().get(k) : Ambiente.NENHUM;
				Ambiente ambAntes = k >= 0 && k < antes.ambientes().size() ? antes.ambientes().get(k) : Ambiente.NENHUM;
				if (k >= 0) {
					comodos++;
				}
				// a fração de cada teto (o cômodo de 6 células ou mais, como o medidor)
				if (k >= 0 && cs.get(k).tamanho() >= 6) {
					for (Object[] t : TETOS) {
						if (amb == t[0]) {
							int[] c = comItem.computeIfAbsent(amb, q -> new int[3]);
							c[0]++;
							c[1] += tem(a, (Mobilia) t[1]) ? 1 : 0;
							c[2] += tem(n, (Mobilia) t[1]) ? 1 : 0;
						}
					}
				}
				if (a.equals(n) && amb == ambAntes) {
					iguais++;
					moveisIguais += n.size();
					continue;
				}
				String porque;
				boolean ficouComAPeca = DOS_TETOS.contains(amb) && amb == ambAntes && conta(n, pecaDoTeto(amb)) > 0
						&& conta(n, pecaDoTeto(amb)) >= conta(a, pecaDoTeto(amb));
				// o do mesmo dado que não tinha a peça nem antes: os mesmos sorteios
				boolean semAPecaNoMesmoDado = DO_MESMO_DADO.contains(amb) && amb == ambAntes && conta(a, pecaDoTeto(amb)) == 0 && conta(n, pecaDoTeto(amb)) == 0;
				if (ficouComAPeca || semAPecaNoMesmoDado) {
					// sai igual, menos na receita de sempre, com a receita de base mudada, depois de um cômodo de base do mesmo ambiente sem a peça hoje
					boolean doSorteioDoPredio = k >= 0 && k < base.length && base[k] == amb && !java.util.Objects.equals(baseHoje.get(k), baseAntes.get(k));
					boolean depoisDoQuePerdeu = false;
					for (int j = 0; doSorteioDoPredio && j < k && !depoisDoQuePerdeu; j++) {
						depoisDoQuePerdeu = base[j] == amb && conta(baseHoje.get(j), pecaDoTeto(amb)) == 0;
					}
					doSorteioDoPredio &= depoisDoQuePerdeu;
					if (!doSorteioDoPredio) {
						List<String> saiu = new ArrayList<>(a);
						saiu.removeAll(n);
						List<String> entrou = new ArrayList<>(n);
						entrou.removeAll(a);
						fora.add(p.tipo() + " " + p.semente() + " cômodo " + k + " (" + amb + "): " + (ficouComAPeca ? "ficou com a peça" : "sem a peça antes e depois")
								+ " e mudou; saiu " + saiu.subList(0, Math.min(4, saiu.size())) + "; entrou " + entrou.subList(0, Math.min(4, entrou.size())));
						continue;
					}
					porque = "teto, o sorteio do prédio andou" + (ficouComAPeca ? ", com a peça:" : ", sem a peça antes e depois:") + p.tipo() + ":" + amb;
				} else if (DOS_TETOS.contains(amb) && amb == ambAntes) {
					porque = "teto:" + amb;
				} else if (k >= 0 && k == novo.comodoDaCena() && novo.cena() == Interiores.Cena.TETO_CAIDO && tem(a, Mobilia.FORRO_CAIDO)
						&& !tem(n, Mobilia.FORRO_CAIDO) && amb == ambAntes) {
					// só o forro sai: o resto do cômodo, igual
					List<String> semForro = new ArrayList<>(a);
					semForro.removeIf(s -> s.contains("mobilia=FORRO_CAIDO,"));
					assertEquals(semForro, n, p.tipo() + " " + p.semente() + ": no cômodo do teto caído, só o forro sai");
					porque = "forro_no_teto_caido";
				} else if (doChefe && (ambAntes == Ambiente.DIRETORIA || amb == Ambiente.DIRETORIA || tem(a, Mobilia.CADEIRA_DE_DIRETOR)
						|| tem(n, Mobilia.CADEIRA_DE_DIRETOR))) {
					porque = "chefe:" + ambAntes + "->" + amb;
				} else {
					List<String> so = new ArrayList<>(a);
					so.removeAll(n);
					List<String> novos = new ArrayList<>(n);
					novos.removeAll(a);
					StringBuilder onde = new StringBuilder();
					if (!so.isEmpty()) {
						java.util.regex.Matcher q = java.util.regex.Pattern.compile("x=(-?[0-9]+), y=(-?[0-9]+), z=(-?[0-9]+)").matcher(so.get(0));
						if (q.find()) {
							int qx = Integer.parseInt(q.group(1)) - p.x0();
							int qy = Integer.parseInt(q.group(2)) - p.piso();
							int qz = Integer.parseInt(q.group(3)) - p.z0();
							onde.append(" [local ").append(qx).append(",").append(qy).append(",").append(qz).append("; piso ").append(p.piso()).append("; os cômodos da coluna:");
							for (int j = 0; j < cs.size(); j++) {
								if (cs.get(j).contem(qx, qz)) {
									onde.append(" ").append(j).append("@y").append(cs.get(j).y).append("=").append(j < novo.ambientes().size() ? novo.ambientes().get(j) : "?");
								}
							}
							onde.append("]");
						}
					}
					fora.add(p.tipo() + " " + p.semente() + " cômodo " + k + " (" + ambAntes + " -> " + amb + "): " + a.size() + " -> " + n.size() + "; saiu "
							+ so.subList(0, Math.min(3, so.size())) + "; entrou " + novos.subList(0, Math.min(3, novos.size())) + onde);
					continue;
				}
				mudados.merge(porque, 1, Integer::sum);
			}
			// a regra do mundo no que mudou (o novo inteiro)
			if (!dn.equals(da)) {
				InterioresTest.conferir(p, v, novo.moveis(), new HashMap<>());
			}
		}
		StringBuilder fr = new StringBuilder();
		for (Object[] t : TETOS) {
			int[] c = comItem.getOrDefault((Ambiente) t[0], new int[3]);
			fr.append(String.format(Locale.ROOT, " %s@%s %d de %d antes (%.0f%%), %d depois (%.0f%%; o teto %.0f%%);", t[1], t[0], c[1], c[0],
					c[0] == 0 ? 0 : 100.0 * c[1] / c[0], c[2], c[0] == 0 ? 0 : 100.0 * c[2] / c[0], 100 * (double) t[2]));
		}
		System.out.printf(Locale.ROOT, "[medida] a autoauditoria na decoração: %d prédios, %d cômodos; %d iguais (%d móveis no lugar); os mudados %s%n",
				predios, comodos, iguais, moveisIguais, mudados);
		System.out.printf(Locale.ROOT, "[medida] as frações (os cômodos de 6 células ou mais da amostra):%s%n", fr);
		assertTrue(fora.isEmpty(), "mudou fora do limite (" + fora.size() + "): " + fora.subList(0, Math.min(20, fora.size())));
		// a exceção do sorteio do prédio: só os consultórios dos postos de saúde, os 10 que ficaram com a maca (a medida de 13/11/2026) e 1 sem a
		// maca antes e depois (o do mesmo dado, conferido desde a reverificação de 14/11/2026)
		Map<String, Integer> doSorteio = new TreeMap<>();
		for (Map.Entry<String, Integer> e : mudados.entrySet()) {
			if (e.getKey().startsWith("teto, o sorteio do prédio andou")) {
				doSorteio.put(e.getKey(), e.getValue());
			}
		}
		assertEquals(Map.of("teto, o sorteio do prédio andou, com a peça:POSTO_DE_SAUDE:CONSULTORIO", 10,
				"teto, o sorteio do prédio andou, sem a peça antes e depois:POSTO_DE_SAUDE:CONSULTORIO", 1), doSorteio, "a exceção do sorteio do prédio");
		// cada teto: o item caiu para perto da chance nova, e nenhum em todos
		for (Object[] t : TETOS) {
			int[] c = comItem.getOrDefault((Ambiente) t[0], new int[3]);
			// a área de serviço é rara (a casa de 2 quartos com o quarto pequeno a até 3 da cozinha, em AREA_DE_SERVICO delas): 5 em 3.000 prédios
			assertTrue(c[0] >= (t[0] == Ambiente.AREA_DE_SERVICO ? 3 : t[0] == Ambiente.GARAGEM_DOS_BOMBEIROS ? 20 : 10), t[0] + ": poucos cômodos na amostra ("
					+ c[0] + ")");
			double f = (double) c[2] / c[0];
			double teto = (double) t[2];
			assertTrue(f <= teto + 2 * Math.sqrt(teto * (1 - teto) / c[0]), t[1] + "@" + t[0] + ": " + f + " acima do teto " + teto);
			assertTrue(c[2] < c[0], t[1] + "@" + t[0] + ": em todos");
			assertTrue(c[2] <= c[1], t[1] + "@" + t[0] + ": o conserto não acrescenta");
		}
	}

	/**
	 * O LIMITE NA INDÚSTRIA (o censo da medida cheia: os bancos em todo vestiário, 53 de 53): com os consertos, só mudam o vestiário (os bancos
	 * saem em 22%) e o laboratório da entrada (as bancadas em 78%, pelo dado do cômodo com o canto da obra); todo o resto, móvel a móvel, igual.
	 */
	@Test
	void naIndustriaSoOVestiarioEOLaboratorio() {
		int[] n = new int[6];
		List<String> fora = new ArrayList<>();
		Frente4ATest.obras(120, o -> {
			List<Interiores.Movel> antes = RegraDaAutoauditoria.naRegraDeAntes(() -> InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado()));
			List<Interiores.Movel> hoje = InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado());
			n[0]++;
			List<Comodo> cs = Comodos.de(InterioresDaIndustria.volume(o.obra()));
			Industria4A.Contexto ctx = Industria4A.contexto(o.obra(), o.de(), o.semente(), cs, InterioresDaIndustria.ambientes(o.de(), cs));
			Ambiente[] amb = ctx != null ? ctx.ambientes() : InterioresDaIndustria.ambientes(o.de(), cs);
			Map<Integer, List<String>> a = new TreeMap<>();
			Map<Integer, List<String>> h = new TreeMap<>();
			for (Interiores.Movel m : antes) {
				a.computeIfAbsent(comodoDe(cs, m.x(), m.y(), m.z()), q -> new ArrayList<>()).add(m.toString());
			}
			for (Interiores.Movel m : hoje) {
				h.computeIfAbsent(comodoDe(cs, m.x(), m.y(), m.z()), q -> new ArrayList<>()).add(m.toString());
			}
			for (int k = 0; k < cs.size(); k++) {
				Ambiente am = amb[k];
				boolean comBancos = tem(a.get(k), Mobilia.BANCO_DE_VESTIARIO);
				if (am == Ambiente.VESTIARIO) {
					n[1]++;
					n[2] += comBancos && !tem(h.get(k), Mobilia.BANCO_DE_VESTIARIO) ? 1 : 0;
				} else if (am == Ambiente.LABORATORIO) {
					n[3]++;
					n[4] += tem(a.get(k), Mobilia.BANCADA_DE_LABORATORIO) && !tem(h.get(k), Mobilia.BANCADA_DE_LABORATORIO) ? 1 : 0;
				}
				if (java.util.Objects.equals(a.get(k), h.get(k))) {
					continue;
				}
				if (am == Ambiente.VESTIARIO) {
					// os bancos saem; o resto da receita fica (os armários, o box, a lixeira, os EPIs); só os miúdos do pós-passe da 3I e da 4A, que
					// procuram a célula livre, podem mudar de lugar (a célula do banco ficou livre): nada de peça nova que não seja um deles
					List<String> daReceita = new ArrayList<>(a.getOrDefault(k, List.of()));
					daReceita.removeIf(s -> s.contains("mobilia=BANCO_DE_VESTIARIO,") || MIUDOS.stream().anyMatch(m -> s.contains("mobilia=" + m + ",")));
					assertTrue(h.getOrDefault(k, List.of()).containsAll(daReceita), o.nome() + " " + o.semente() + ": no vestiário, só os bancos saem");
					List<String> novas = new ArrayList<>(h.getOrDefault(k, List.of()));
					novas.removeAll(a.getOrDefault(k, List.of()));
					assertTrue(novas.stream().allMatch(s -> MIUDOS.stream().anyMatch(m -> s.contains("mobilia=" + m + ","))), o.nome() + " " + o.semente()
							+ ": no vestiário, uma peça nova que não é miúdo: " + novas);
					assertTrue(!tem(h.get(k), Mobilia.BANCO_DE_VESTIARIO) || java.util.Objects.equals(
							a.get(k).stream().filter(s -> s.contains("mobilia=BANCO_DE_VESTIARIO,")).toList(),
							h.get(k).stream().filter(s -> s.contains("mobilia=BANCO_DE_VESTIARIO,")).toList()), o.nome() + ": os bancos que ficam são os de antes");
				} else if (am != Ambiente.LABORATORIO) {
					fora.add(o.nome() + " " + o.semente() + " cômodo " + k + " (" + am + ")");
				} else if (tem(h.get(k), Mobilia.BANCADA_DE_LABORATORIO)) {
					// o laboratório que ficou com as bancadas sai igual (o dado do cômodo à parte não anda o sorteio dele)
					fora.add(o.nome() + " " + o.semente() + " cômodo " + k + " (o laboratório com as bancadas mudou)");
				}
			}
			if (!java.util.Objects.equals(a.get(-1), h.get(-1))) {
				fora.add(o.nome() + " " + o.semente() + " fora dos cômodos");
			}
			n[5] += antes.equals(hoje) ? 0 : 1;
		});
		System.out.printf(Locale.ROOT, "[medida] a autoauditoria na indústria: %d obras, %d mudadas; %d vestiários, %d sem os bancos agora (%.0f%%); %d laboratórios, "
				+ "%d sem as bancadas agora%n", n[0], n[5], n[1], n[2], n[1] == 0 ? 0 : 100.0 * n[2] / n[1], n[3], n[4]);
		assertTrue(fora.isEmpty(), "mudou fora do vestiário e do laboratório: " + fora.subList(0, Math.min(10, fora.size())));
		assertTrue(n[1] >= 20 && n[2] > 0 && n[2] < n[1], "a amostra dos vestiários: " + n[1] + ", sem os bancos " + n[2]);
		assertTrue(n[3] > 0 && n[4] > 0 && n[4] < n[3], "a amostra dos laboratórios: " + n[3] + ", sem as bancadas " + n[4]);
	}

	/**
	 * O BOTA-FORA GRANDE DA 4D (o item B.11: com o da calçada da 3I, a mesma cena, 0,70 por caminhada na amostra cheia; o teto das cenas é 0,5
	 * por caminhada, que o medidor confere com a folga da amostra, 0,774 nas 60 caminhadas, e com a catraca do medido): o lote vai de 0,01 a
	 * 0,004 pelo mesmo dado. O LIMITE: no mundo de teste da rua (o LixoNasRuasTest), cada peça de hoje é uma de antes, e o lote que ficou com
	 * o bota-fora tem as mesmas peças. O MÍNIMO NA TAXA DO JOGO (a volta do integrador: o do Frente4DTest roda na regra de antes, a 0,01): ao
	 * menos um lote com o bota-fora, de 6 a 15 coisas cada.
	 */
	@Test
	void oBotaForaGrandeSoSaiDosLotes() {
		com.devilsden.ruinas.estrada.Rodovias r = LixoNasRuasTest.mundo();
		// as cidades do mundo de teste da rua e as vizinhas (as do Frente4DTest.oBotaForaGrande: ~1.500 lotes vazios)
		java.util.Set<Long> vistas = new java.util.HashSet<>();
		List<com.devilsden.ruinas.povoado.Povoados.Povoado> cidades = new ArrayList<>();
		for (com.devilsden.ruinas.povoado.Povoados.Povoado c : LixoNasRuasTest.cidades()) {
			for (com.devilsden.ruinas.povoado.Povoados.Povoado no : r.povoados().nosPerto(c.x(), c.z(), 4)) {
				if ((no.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.VILA || no.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE)
						&& vistas.add(no.semente())) {
					cidades.add(no);
				}
			}
		}
		int antes = 0;
		int hoje = 0;
		int lotes = 0;
		int comBotaFora = 0;
		for (com.devilsden.ruinas.povoado.Povoados.Povoado c : cidades) {
			if (lotes > 1500) {
				break;
			}
			lotes += Rua4D.lotesVazios(r, c).size();
			int x0 = c.x() - c.raio() - 40;
			int z0 = c.z() - c.raio() - 40;
			int x1 = c.x() + c.raio() + 40;
			int z1 = c.z() + c.raio() + 40;
			List<Rua4D.Miudo> a = RegraDaAutoauditoria.naRegraDeAntes(() -> Rua4D.botaFora(r, c, x0, z0, x1, z1));
			List<Rua4D.Miudo> h = Rua4D.botaFora(r, c, x0, z0, x1, z1);
			assertTrue(a.containsAll(h), "o bota-fora de hoje com uma peça que não era de antes");
			antes += a.size();
			hoje += h.size();
			Map<String, Integer> porLote = new HashMap<>();
			for (Rua4D.Miudo m : h) {
				for (com.devilsden.ruinas.cidade.PostosDeSaude.LoteVazio l : Rua4D.lotesVazios(r, c)) {
					if (m.x() > l.x0() && m.x() < l.x1() && m.z() > l.z0() && m.z() < l.z1() && m.mobilia() != Mobilia.PNEU_SOLTO) {
						porLote.merge(l.x0() + "," + l.z0(), 1, Integer::sum);
					}
				}
			}
			for (int coisas : porLote.values()) {
				comBotaFora++;
				assertTrue(coisas >= 6 && coisas <= 15, "o bota-fora de hoje com " + coisas + " coisas");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o bota-fora grande em %d lotes vazios: %d peças antes, %d hoje (cada uma de antes), em %d lotes hoje%n", lotes,
				antes, hoje, comBotaFora);
		assertTrue(antes > 0 && hoje < antes, "a amostra sem o bota-fora de antes, ou nada saiu: " + antes + " e " + hoje);
		assertTrue(hoje > 0 && comBotaFora > 0, "nenhum bota-fora grande na taxa do jogo: " + hoje + " peças, " + comBotaFora + " lotes");
	}

	/** A cadeira de diretor nunca fora do escritório e da diretoria, e o forro caído nunca no cômodo do teto caído (com os consertos). */
	@Test
	void aComplementaridadeDosConsertos() {
		int cadeiras = 0;
		int tetosCaidos = 0;
		for (Predio p : amostra()) {
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> cs = Interiores.comodos(p, v);
			Interiores.Mobiliado m = Interiores.mobiliado(p, v);
			Map<Integer, List<String>> d = porComodo(p, cs, m);
			for (int k = 0; k < cs.size() && k < m.ambientes().size(); k++) {
				Ambiente a = m.ambientes().get(k);
				if (tem(d.get(k), Mobilia.CADEIRA_DE_DIRETOR)) {
					cadeiras++;
					Set<Ambiente> onde = Interiores.ONDE.getOrDefault(Mobilia.CADEIRA_DE_DIRETOR, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA));
					assertTrue(onde.contains(a), p.tipo() + " " + p.semente() + ": a cadeira de diretor no " + a);
				}
				if (k == m.comodoDaCena() && m.cena() == Interiores.Cena.TETO_CAIDO) {
					tetosCaidos++;
					assertTrue(!tem(d.get(k), Mobilia.FORRO_CAIDO), p.tipo() + " " + p.semente() + ": o forro caído no cômodo do teto caído");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a complementaridade dos consertos: %d cadeiras de diretor, todas no escritório ou na diretoria; %d cômodos do "
				+ "teto caído, nenhum com o forro%n", cadeiras, tetosCaidos);
		assertTrue(cadeiras > 0 && tetosCaidos > 0, "a amostra sem a cadeira de diretor ou sem o teto caído: " + cadeiras + " e " + tetosCaidos);
	}
}
