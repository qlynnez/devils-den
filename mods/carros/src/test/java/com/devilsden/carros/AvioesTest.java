package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiPredicate;
import java.util.function.Function;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Avioes.Contexto;
import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Onde;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Classe;
import com.devilsden.ruinas.povoado.Aeroportos.Medidas;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import net.minecraft.core.BlockPos;

/**
 * OS AVIÕES NOS AEROPORTOS (M4A2e2, 08/10/2026; Avioes e CenasDosAvioes): em aeroportos sintéticos (o sítio do PlantaDoAeroportoTest, num
 * mundo vazio de chão plano: com e sem acidente, das duas classes) e num mundo de teste (o ComposicoesTest: os povoados, a malha e o
 * Rodovias de verdade), confere o contrato e imprime as medidas ([medida], em docs/arquitetura/13-os-avioes.md):
 * - cada célula tem um dono só (as seções, as peças, os miúdos: a crítica do M4A2, 4), a coluna do meio de cada objeto tem uma célula
 *   dele (o bloco que desenha: a crítica, 5) e toda coluna que a colisão de um objeto corta tem uma célula dele, ou, na seção, de uma do
 *   grupo rígido dela (a peça fina, a LISTRA: a crítica, 5; desde a revisão de 08/10/2026, em toda pose, não só nas peças);
 * - nada se encosta (a caixa com a altura a FOLGA, menos o escombro deitado em cima do esmagado) nem na mobília alta, nem na CERCA (a
 *   conta daqui, pela PlantaDoAeroporto.cerca); nada em lote (menos o hangar do avião), na rua, no chão que a conta não sabe e, fora das
 *   posições, no pátio; nenhuma célula dentro do chão;
 * - nada flutua nem entra no chão: o ponto mais baixo do desenho de cada grupo rígido (o avião, a metade do partido, a seção solta) e de
 *   cada peça encosta no chão, e só no chão firme (as dunas: a crítica, 6); debaixo da face de baixo, o vão até VAO_DA_PECA; os apoios
 *   das rodas a até VAO_DO_APOIO; o chão de cada coluna é o da planta e, no lote, o PISO do prédio (a conta daqui: alturaReal; o chão
 *   do hangar tem o teste dele);
 * - o fogo queima só o chão firme que a conta conhece, fora dos lotes, das ruas, da fuligem da planta e da DUNA (a conta daqui, pelo
 *   Desgaste); no acidente o fogo é da planta, e o tonel da asa fica no centro dele (a crítica, 8);
 * - as chances: os lugares que sortearam um avião contra a chance de cada lugar (a ±3σ: a crítica, 14), e quantos couberam;
 * - toda família registrada passa pelos quatro graus, e a que falta cai no jato_medio (a aviação geral e o hangar pequeno ficam vazios);
 * - a cauda de pé em ~60% dos destroçados (≥ 300 deles: a crítica, 14); nenhuma cena (onde + grau + fogo + família + comprimento) passa de
 *   35% dos aviões; a pintura e o estado (o esquema, o grau e o jeito) repetidos no mesmo aeroporto só até o esperado pelas chances (a
 *   ±3σ: o plano, 8.3) e nenhum avião igual a outro (o dono: "nada com cara de padrão");
 * - a ordem dos chunks não muda nada, a conta dá o mesmo duas vezes e as posições que o NoAeroporto lê são as do plano inteiro;
 * - o custo por aeroporto (até CUSTO_MAXIMO_MS: o teto do plano, 7.3, com a folga do build inteiro);
 * - e cada conferência tem a prova: com o dado estragado, ela reprova (asProvas e o fim de alguns testes).
 */
class AvioesTest {
	private static final int SINTETICOS = 60;
	private static final long MUNDO = 12345;
	/** O ponto mais baixo do desenho encosta no chão a até TOCA (blocos) e entra nele até ENTRA. */
	static final double TOCA = 0.03;
	static final double ENTRA = 0.03;
	/**
	 * O custo médio da conta de um aeroporto (ms, quente): o teto do plano (7.3) é 150 ms; o build inteiro (os testes dos outros mods
	 * rodando junto) mediu ~2,5 vezes o do teste sozinho, e a folga vai até o dobro do teto (⛑ 08/10/2026, a revisão da e2: era 1.500, e
	 * uma regressão de 10 vezes passava).
	 */
	static final double CUSTO_MAXIMO_MS = 300;
	static final List<PlantaDoAeroporto> PLANTAS = new ArrayList<>();
	static final List<Avioes.Plano> PLANOS = new ArrayList<>();
	private static final Map<Predio, Volume> VOLUMES = new IdentityHashMap<>();
	/** O desgaste dos aeroportos sintéticos (a duna: a conta do fogo, daqui). */
	static Desgaste desgaste;
	private static double segundos;

	@BeforeAll
	static void medir() {
		long inicio = System.nanoTime();
		Povoados vazio = new Povoados(77, (x, z) -> true);
		Ferrovias semTrem = new Ferrovias(vazio, (x, z) -> 64, Ferrovias.SEM_VULCOES);
		Greide greide = new Greide((x, z) -> 64);
		desgaste = new Desgaste(vazio);
		Random r = new Random(23);
		for (int k = 0; k < SINTETICOS; k++) {
			PlantaDoAeroporto p = PlantaDoAeroporto.de(sintetico(r), vazio, semTrem, greide, desgaste, new double[] {25, 25, 25, 25});
			PLANTAS.add(p);
			PLANOS.add(Avioes.calcular(p, MUNDO, volumes(p), false));
		}
		segundos = (System.nanoTime() - inicio) / 1e9;
	}

	@AfterAll
	static void soltar() {
		PLANTAS.clear();
		PLANOS.clear();
		VOLUMES.clear();
		Avioes.esquecer();
		CenasDosAvioes.soltar();
		DesenhoDoModelo.soltar();
	}

	/** O desenho de cada hangar (o Volume do Arquiteto com as explosões do aeroporto), guardado. */
	static Function<Predio, Volume> volumes(PlantaDoAeroporto p) {
		return q -> VOLUMES.computeIfAbsent(q, k -> Arquiteto.projetar(k, p.explosoes()));
	}

	/** Um sítio sintético (a metrópole em (0, 0), o aeroporto ao norte ou a oeste dela; o do PlantaDoAeroportoTest). */
	static Sitio sintetico(Random r) {
		Classe c = r.nextBoolean() ? Classe.REGIONAL : Classe.INTERNACIONAL;
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 0, 0, c == Classe.REGIONAL ? 495 : 512, r.nextLong());
		Medidas md = Medidas.de(c, r.nextDouble(), r.nextDouble());
		boolean emX = r.nextBoolean();
		int distancia = m.raio() + 300 + md.vFrente();
		int cx = emX ? 0 : -distancia;
		int cz = emX ? -distancia : 0;
		int limite = md.meiaU() - md.la() / 2 - 140;
		int uT = r.nextInt(2 * limite + 1) - limite;
		int uG = uT + (r.nextBoolean() ? 1 : -1) * md.la() / 4;
		return new Sitio(m, c, md, cx, cz, emX, 1, 300, emX ? 270 : 180, uT, uG, 0, Aeroportos.semente(m));
	}

	// ============================================================================================== os objetos do plano

	/** Um objeto do plano: o Carro, as células dele, o avião, o grupo rígido (as seções com o mesmo 'centro') e se é uma peça. */
	record Obj(Carro c, Set<Long> cels, int aviao, int grupo, boolean peca) {
	}

	static List<Obj> objetos(Avioes.Plano pl) {
		List<Obj> s = new ArrayList<>();
		Map<double[], Integer> grupos = new IdentityHashMap<>();
		for (Avioes.Secao q : pl.secoes()) {
			Integer g = grupos.get(q.centro());
			if (g == null) {
				g = grupos.size();
				grupos.put(q.centro(), g);
			}
			s.add(new Obj(q.carro(), q.celulas(), q.aviao(), g, false));
		}
		int g = grupos.size();
		for (Avioes.PecaSolta q : pl.pecas()) {
			s.add(new Obj(q.carro(), q.celulas(), q.aviao(), g++, true));
		}
		return s;
	}

	static String nome(Avioes.Plano pl, Obj o) {
		Avioes.Aviao a = pl.avioes().get(o.aviao());
		Carro c = o.c();
		return String.format(Locale.ROOT, "%s (%d, %d) avião %d (%s D%d %s): %s em (%.2f, %.2f, %.2f)", pl.planta().sitio().classe(),
				pl.planta().sitio().cx(), pl.planta().sitio().cz(), o.aviao(), a.cena(), a.grau(), a.jeito(), c.tipo(), c.x(), c.chao(), c.z());
	}

	static String ponto(long k) {
		return "(" + BlockPos.getX(k) + ", " + BlockPos.getY(k) + ", " + BlockPos.getZ(k) + ")";
	}

	static long coluna(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** O lugar onde o avião está posto (o hangar e o desenho dele, se é do hangar; o pátio só nas posições). */
	static Contexto contexto(PlantaDoAeroporto p, Avioes.Aviao a) {
		if (a.cena() == Avioes.Cena.HANGAR) {
			PlantaDoAeroporto.Lugar l = p.lugaresDeAviao().get(a.lugar());
			for (Predio q : p.predios()) {
				if (q.tipo() == Predio.Tipo.HANGAR && q.contem((int) Math.floor(l.x()), (int) Math.floor(l.z()))) {
					return new Contexto(q, volumes(p).apply(q), false);
				}
			}
		}
		return a.cena() == Avioes.Cena.POSICAO ? Contexto.PATIO : Contexto.FORA;
	}

	/** O escombro deitado em cima do avião esmagado (encosta nele: Lote.encostados): o chão dele bem acima do chão do hangar. */
	static boolean escombroEmCima(Avioes.Plano pl, Obj o, ChaoDosAvioes chao) {
		return o.peca() && o.c().tipo() == TipoDeCarro.PECA_ESCOMBRO && pl.avioes().get(o.aviao()).jeito().startsWith("esmagado")
				&& o.c().chao() > chao.altura(o.c().x(), o.c().z()) + 0.9;
	}

	static void semProblemas(String o, List<String> problemas) {
		assertTrue(problemas.isEmpty(), o + ": " + problemas.size() + " problemas; os primeiros: " + problemas.subList(0, Math.min(12, problemas.size())));
	}

	// ============================================================================================== as conferências

	/**
	 * As CÉLULAS: um dono só por célula (as seções, as peças e os miúdos), cada célula da pegada do dono, a coluna do meio de cada objeto
	 * com uma célula dele (o bloco que desenha), a peça com a pegada inteira e, em todo objeto, uma célula em toda coluna que a colisão
	 * dele corta (3 dos 16 raios: a regra da Pegada; a peça fina, sem a espessura mínima, fica sem a célula na coluna): na peça, dela; na
	 * seção, de alguma seção do grupo rígido dela (a LISTRA; ⛑ 08/10/2026, a revisão da e2: antes, só nas peças).
	 */
	static List<String> celulas(Avioes.Plano pl) {
		List<String> p = new ArrayList<>();
		Map<Long, Integer> dono = new HashMap<>();
		ChaoDosAvioes chao = new ChaoDosAvioes(pl.planta());
		List<Obj> os = objetos(pl);
		// as colunas de cada grupo rígido (a união das Pegadas das seções dele)
		Map<Integer, Set<Long>> doGrupo = new HashMap<>();
		for (Obj o : os) {
			Set<Long> g = doGrupo.computeIfAbsent(o.grupo(), k -> new HashSet<>());
			for (Pegada.Celula cel : Pegada.celulas(o.c())) {
				g.add(coluna(cel.x(), cel.z()));
			}
		}
		for (int i = 0; i < os.size(); i++) {
			Obj o = os.get(i);
			Carro c = o.c();
			// a pegada menos as células de dentro do chão (o bloco do chão fica: Avioes.Lote.foraDoChao)
			Set<Long> pegada = new HashSet<>();
			Set<Long> colunas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				int[] k = chao.coluna(cel.x(), cel.z());
				if (k == null || cel.y() > k[0]) {
					pegada.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
				}
				colunas.add(coluna(cel.x(), cel.z()));
			}
			boolean meio = false;
			for (long k : o.cels()) {
				Integer antes = dono.put(k, i);
				if (antes != null) {
					p.add(nome(pl, o) + ": a célula " + ponto(k) + " também é de " + nome(pl, os.get(antes)));
				}
				if (!pegada.contains(k)) {
					p.add(nome(pl, o) + ": a célula " + ponto(k) + " fora da pegada dele");
				}
				meio |= BlockPos.getX(k) == c.mestreX() && BlockPos.getZ(k) == c.mestreZ();
			}
			if (!meio) {
				p.add(nome(pl, o) + ": sem célula na coluna do meio (o bloco que desenha)");
			}
			if (o.peca()) {
				if (!o.cels().equals(pegada)) {
					p.add(nome(pl, o) + ": a peça sem a pegada inteira");
				}
				p.addAll(listras(nome(pl, o), c, colunas));
			} else {
				p.addAll(listras(nome(pl, o) + " (no grupo dele)", c, doGrupo.get(o.grupo())));
			}
		}
		Set<Long> miudos = new HashSet<>();
		for (Avioes.Miudo m : pl.miudos()) {
			long k = Montagem.chave(m.x(), m.y(), m.z());
			if (!miudos.add(k)) {
				p.add("o miúdo em " + ponto(k) + " repetido");
			}
			if (dono.containsKey(k)) {
				p.add("o miúdo em " + ponto(k) + " na célula de " + nome(pl, os.get(dono.get(k))));
			}
		}
		return p;
	}

	/**
	 * As colunas que a colisão do carro corta (3 dos 16 raios) sem nenhuma célula de 'colunas' (as da pegada dele, ou as do grupo dele),
	 * no retângulo dos cantos das caixas da colisão postas (a seção deitada de lado passa do retângulo do tipo).
	 */
	static List<String> listras(String quem, Carro c, Set<Long> colunas) {
		List<String> p = new ArrayList<>();
		double[] e = envelopeDaColisao(c);
		for (int x = (int) Math.floor(e[0]); x <= (int) Math.floor(e[2]); x++) {
			for (int z = (int) Math.floor(e[1]); z <= (int) Math.floor(e[3]); z++) {
				if (!colunas.contains(coluna(x, z)) && Pegada.raios(c, x, z) >= 3) {
					p.add(quem + ": a coluna (" + x + ", " + z + ") corta a colisão e não tem célula (a peça fina)");
				}
			}
		}
		return p;
	}

	/** {x0, z0, x1, z1}: o retângulo dos cantos das caixas da colisão do carro postas no mundo. */
	static double[] envelopeDaColisao(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double[] e = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				e[0] = Math.min(e[0], c.x() + w[0]);
				e[1] = Math.min(e[1], c.z() + w[2]);
				e[2] = Math.max(e[2], c.x() + w[0]);
				e[3] = Math.max(e[3], c.z() + w[2]);
			}
		}
		return e;
	}

	/** NADA SE ENCOSTA: as caixas com a altura de grupos diferentes a FOLGA (menos o escombro em cima do esmagado) e a mobília a 0,05. */
	static List<String> encostos(Avioes.Plano pl) {
		List<String> p = new ArrayList<>();
		ChaoDosAvioes chao = new ChaoDosAvioes(pl.planta());
		List<Obj> os = objetos(pl);
		List<CaixaAlta> ks = new ArrayList<>();
		for (Obj o : os) {
			ks.add(CaixaAlta.de(o.c()));
		}
		for (int i = 0; i < os.size(); i++) {
			for (int j = i + 1; j < os.size(); j++) {
				Obj a = os.get(i);
				Obj b = os.get(j);
				boolean pode = a.aviao() == b.aviao() && (escombroEmCima(pl, a, chao) || escombroEmCima(pl, b, chao));
				if (a.grupo() != b.grupo() && !pode && ks.get(i).cruza(ks.get(j), Avioes.FOLGA - 1e-6)) {
					p.add(nome(pl, a) + " encosta em " + nome(pl, b));
				}
			}
			double[] e = ks.get(i).caixa().envelope();
			for (CaixaAlta m : chao.mobilia((int) Math.floor(e[0]) - 1, (int) Math.floor(e[1]) - 1, (int) Math.floor(e[2]) + 1, (int) Math.floor(e[3]) + 1)) {
				if (ks.get(i).cruza(m, 0.05 - 1e-6)) {
					p.add(nome(pl, os.get(i)) + " encosta na mobília em (" + m.caixa().x() + ", " + m.caixa().z() + ")");
				}
			}
		}
		return p;
	}

	/**
	 * A CERCA (a conta daqui, pela PlantaDoAeroporto.cerca: o poste e o alambrado de H + 1 até H + o maior dos dois): nenhuma célula de
	 * objeto numa coluna da cerca até o alto dela, e a caixa com a altura de cada objeto a 0,05 da coluna da cerca (⛑ 08/10/2026, a
	 * revisão da e2: a cerca não era mobília, e o profundor e os motores de fora da pista a atravessavam).
	 */
	static List<String> cerca(Avioes.Plano pl) {
		List<String> p = new ArrayList<>();
		PlantaDoAeroporto pa = pl.planta();
		int h = pa.altura();
		for (Obj o : objetos(pl)) {
			for (long k : o.cels()) {
				PlantaDoAeroporto.Cerca ce = pa.cerca(BlockPos.getX(k), BlockPos.getZ(k));
				if (ce != null && BlockPos.getY(k) <= h + Math.max(ce.poste(), ce.painel())) {
					p.add(nome(pl, o) + ": a célula " + ponto(k) + " na cerca");
				}
			}
			CaixaAlta ca = CaixaAlta.de(o.c());
			double[] e = ca.caixa().envelope();
			for (int x = (int) Math.floor(e[0]) - 1; x <= (int) Math.floor(e[2]) + 1; x++) {
				for (int z = (int) Math.floor(e[1]) - 1; z <= (int) Math.floor(e[3]) + 1; z++) {
					PlantaDoAeroporto.Cerca ce = pa.cerca(x, z);
					int alto = ce == null ? 0 : Math.max(ce.poste(), ce.painel());
					if (alto > 0 && ca.cruza(new CaixaAlta(new Trens.Caixa(x + 0.5, z + 0.5, 0, 1, 0.5, 0.5), h + 1, h + 1 + alto), 0.05 - 1e-6)) {
						p.add(nome(pl, o) + " encosta na cerca em (" + x + ", " + z + ")");
					}
				}
			}
		}
		return p;
	}

	/**
	 * AS COLUNAS: nenhuma célula num lote (menos o hangar do avião, e lá fora do desenho dele), na rua, no chão que a conta não sabe ou,
	 * fora das posições, no pátio; nenhuma dentro do chão (abaixo do topo de cima das duas hipóteses). O miúdo: no chão firme, na célula de
	 * cima, fora dos lotes.
	 */
	static List<String> colunas(Avioes.Plano pl) {
		List<String> p = new ArrayList<>();
		PlantaDoAeroporto pa = pl.planta();
		ChaoDosAvioes chao = new ChaoDosAvioes(pa);
		for (Obj o : objetos(pl)) {
			Contexto ctx = contexto(pa, pl.avioes().get(o.aviao()));
			for (long k : o.cels()) {
				int x = BlockPos.getX(k);
				int y = BlockPos.getY(k);
				int z = BlockPos.getZ(k);
				if (chao.proibida(x, z, ctx.hangar(), ctx.patio())) {
					p.add(nome(pl, o) + ": a célula " + ponto(k) + " numa coluna proibida (lote, rua, fora da conta ou o pátio)");
				} else if (ctx.hangar() != null && !Avioes.livreNoHangar(ctx.hangar(), ctx.volume(), x, y, z)) {
					p.add(nome(pl, o) + ": a célula " + ponto(k) + " no desenho do hangar");
				} else {
					int[] c = chao.coluna(x, z);
					if (c != null && y <= c[0]) {
						p.add(nome(pl, o) + ": a célula " + ponto(k) + " dentro do chão (o topo em " + c[0] + ")");
					}
				}
			}
		}
		for (Avioes.Miudo m : pl.miudos()) {
			int[] c = chao.coluna(m.x(), m.z());
			Contexto ctx = contexto(pa, pl.avioes().get(m.aviao()));
			if (c == null || c[0] != c[1] || m.y() != c[1] + 1 || !chao.firme(m.x(), m.z()) || chao.proibida(m.x(), m.z(), null, ctx.patio())) {
				p.add("o miúdo em (" + m.x() + ", " + m.y() + ", " + m.z() + ") fora do chão firme de cima, ou numa coluna proibida");
			}
		}
		return p;
	}

	/** A altura do chão (o topo do bloco de cima) numa coluna: (x, z) → blocos. */
	interface Altura {
		double em(int x, int z);
	}

	/**
	 * A ALTURA DE VERDADE do chão, a conta daqui (não a do ChaoDosAvioes: a crítica do M4A2, 2, o teste que compara com a mesma conta não
	 * pega nada): no lote de um prédio, o piso dele + 1 (o Construcao põe o piso e limpa o que fica acima); fora, o topo de cima das duas
	 * hipóteses da planta (PlantaDoAeroporto.chaoDoDestroco + 1: o contrato da e1); H + 1 onde a conta não sabe.
	 */
	static Altura alturaReal(PlantaDoAeroporto pa) {
		return (x, z) -> {
			for (Predio q : pa.predios()) {
				if (q.contem(x, z)) {
					return q.piso() + 1;
				}
			}
			int[] c = pa.chaoDoDestroco(x, z);
			return c == null ? pa.altura() + 1 : c[1] + 1;
		};
	}

	/**
	 * O CHÃO DO HANGAR (⛑ 08/10/2026, a revisão da e2): em cada coluna do lote de cada hangar, a altura do ChaoDosAvioes ('altura') é o piso
	 * do prédio + 1 e o topo nas duas hipóteses é o piso (a duna fica de fora: o Construcao limpa o que fica acima do piso).
	 */
	static List<String> chaoDoHangar(PlantaDoAeroporto pa, Altura altura) {
		List<String> p = new ArrayList<>();
		ChaoDosAvioes chao = new ChaoDosAvioes(pa);
		for (Predio q : pa.predios()) {
			if (q.tipo() != Predio.Tipo.HANGAR) {
				continue;
			}
			for (int x = q.x0(); x <= q.x1(); x++) {
				for (int z = q.z0(); z <= q.z1(); z++) {
					int[] c = chao.coluna(x, z);
					if (altura.em(x, z) != q.piso() + 1 || c == null || c[0] != q.piso() || c[1] != q.piso()) {
						p.add(String.format(Locale.ROOT, "o hangar em (%d, %d): a coluna (%d, %d) com o chão a %.1f (o piso + 1: %d)", q.x0(), q.z0(), x, z,
								altura.em(x, z), q.piso() + 1));
					}
				}
			}
		}
		return p;
	}

	/**
	 * NADA FLUTUA NEM ENTRA NO CHÃO, pelo DESENHO (DesenhoDoModelo: os pontos que o jogo desenha, não a colisão): em cada grupo rígido e em
	 * cada peça, o ponto mais baixo de cada coluna contra o chão dela ('altura': a de verdade, alturaReal); o mais perto encosta (de -ENTRA
	 * a TOCA), as colunas que encostam ficam no chão firme ('firme'), e debaixo da face de baixo (as colunas com o ponto mais baixo a até
	 * meio bloco do mais baixo de todos) o vão fica até VAO_DA_PECA. O escombro em cima do esmagado fica de fora (encosta no avião).
	 * Devolve os problemas; 'medidas' recebe {o menor vão de cada grupo}.
	 */
	static List<String> noChao(Avioes.Plano pl, BiPredicate<Integer, Integer> firme, List<Double> medidas) {
		return noChao(pl, firme, alturaReal(pl.planta()), medidas);
	}

	static List<String> noChao(Avioes.Plano pl, BiPredicate<Integer, Integer> firme, Altura altura, List<Double> medidas) {
		List<String> p = new ArrayList<>();
		PlantaDoAeroporto pa = pl.planta();
		ChaoDosAvioes chao = new ChaoDosAvioes(pa);
		Map<Integer, List<Obj>> grupos = new TreeMap<>();
		for (Obj o : objetos(pl)) {
			if (!escombroEmCima(pl, o, chao)) {
				grupos.computeIfAbsent(o.grupo(), k -> new ArrayList<>()).add(o);
			}
		}
		for (List<Obj> g : grupos.values()) {
			Map<Long, Double> menor = new HashMap<>();
			double maisBaixo = Double.MAX_VALUE;
			for (Obj o : g) {
				for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(o.c())) {
					double[] w = k.p();
					menor.merge(coluna((int) Math.floor(w[0]), (int) Math.floor(w[2])), w[1], Math::min);
					maisBaixo = Math.min(maisBaixo, w[1]);
				}
			}
			String quem = nome(pl, g.get(0)) + (g.size() > 1 ? " e o grupo dele (" + g.size() + ")" : "");
			Contexto ctx = contexto(pa, pl.avioes().get(g.get(0).aviao()));
			double vao = Double.MAX_VALUE;
			for (Map.Entry<Long, Double> e : menor.entrySet()) {
				int x = (int) (e.getKey() >> 32);
				int z = (int) (long) e.getKey().longValue();
				double v = e.getValue() - altura.em(x, z);
				vao = Math.min(vao, v);
				boolean noHangar = ctx.hangar() != null && ctx.hangar().contem(x, z);
				if (v < TOCA && !(noHangar ? Avioes.pisoNoHangar(ctx.hangar(), ctx.volume(), x, z) : firme.test(x, z))) {
					p.add(quem + ": encosta no chão mole ou na mobília em (" + x + ", " + z + ")");
				}
				if (e.getValue() < maisBaixo + 0.5 && v > CenasDosAvioes.VAO_DA_PECA + 1e-6) {
					p.add(String.format(Locale.ROOT, "%s: a face de baixo a %.2f do chão em (%d, %d)", quem, v, x, z));
				}
			}
			medidas.add(vao);
			if (vao > TOCA) {
				p.add(String.format(Locale.ROOT, "%s: flutua (o ponto mais baixo a %.3f do chão)", quem, vao));
			}
			if (vao < -ENTRA) {
				p.add(String.format(Locale.ROOT, "%s: entra no chão (%.3f)", quem, vao));
			}
		}
		return p;
	}

	/**
	 * Os APOIOS das rodas: cada um a até VAO_DO_APOIO do chão (nunca no ar) e no máximo DENTRO_DO_CHAO_DEITADO dentro dele (o avião desce
	 * até o DESENHO encostar: o pneu murcho, a caixa do trem mais funda que o pneu desenhado), e o vão guardado é o medido.
	 */
	static List<String> apoios(Avioes.Plano pl) {
		List<String> p = new ArrayList<>();
		Altura chao = alturaReal(pl.planta());
		for (Avioes.Aviao a : pl.avioes()) {
			for (double[] ap : a.apoios()) {
				double v = ap[1] - chao.em((int) Math.floor(ap[0]), (int) Math.floor(ap[2]));
				if (v > CenasDosAvioes.VAO_DO_APOIO + 1e-6 || v < -CenasDosAvioes.DENTRO_DO_CHAO_DEITADO - 1e-6 || Math.abs(v - ap[3]) > 1e-6) {
					p.add(String.format(Locale.ROOT, "avião %d (%s D%d %s): o apoio em (%.2f, %.2f) a %.3f do chão (guardado %.3f)", a.indice(), a.cena(),
							a.grau(), a.jeito(), ap[0], ap[2], v, ap[3]));
				}
			}
		}
		return p;
	}

	/**
	 * A DUNA cobre a coluna em alguma das duas hipóteses de bioma? A conta daqui, pelo Desgaste do mundo da planta 'd' (a do
	 * ChaoDoAeroporto.superficie: a areia ou a cobertura onde o ruído R_DUNA fica abaixo da duna; nunca no miolo da cratera nem no sulco
	 * da terra).
	 */
	static boolean naDuna(PlantaDoAeroporto pa, Desgaste d, int x, int z) {
		if (!pa.dentro(x, z)) {
			return false;
		}
		int[] c = pa.crateraEm(x, z);
		if (c != null && c[0] > 0) {
			return false;
		}
		PlantaDoAeroporto.Marca mk = pa.superficie(x, z).base() == PlantaDoAeroporto.Base.TERRA ? pa.marca(x, z) : null;
		if (mk != null && mk.sulco() != 0) {
			return false;
		}
		for (boolean arenoso : new boolean[] {false, true}) {
			double duna = pa.duna(x, z, arenoso);
			if (duna > 0 && d.ruido(x, z, 2.0, Aeroportos.R_DUNA) < duna) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O FOGO: as colunas queimadas ('queimadas' do fogo 'f') no círculo dele (até 1,25 do raio), no chão firme que a conta conhece, fora
	 * dos lotes e das ruas, fora da fuligem da planta e fora da duna (naDuna, pelo Desgaste 'd' do mundo da planta; ⛑ 08/10/2026, a
	 * revisão da e2); o do hangar, só no piso dele (por dentro das paredes). Nenhum fogo no avião do acidente (o fogo dele é da planta).
	 */
	static List<String> fogo(Avioes.Plano pl, Avioes.Fogo f, List<int[]> queimadas, Desgaste d) {
		List<String> p = new ArrayList<>();
		PlantaDoAeroporto pa = pl.planta();
		ChaoDosAvioes chao = new ChaoDosAvioes(pa);
		if (pl.avioes().get(f.aviao()).cena() == Avioes.Cena.ACIDENTE) {
			p.add("o fogo do avião do acidente (o fogo dele é da planta)");
		}
		for (int[] q : queimadas) {
			int x = q[0];
			int z = q[2];
			String onde = "(" + x + ", " + q[1] + ", " + z + ")";
			if (Math.hypot(x + 0.5 - f.x(), z + 0.5 - f.z()) > f.raio() * 1.25 + 1e-9) {
				p.add("queimou " + onde + " fora do círculo do fogo");
			}
			if (f.hangar() != null) {
				Predio h = f.hangar();
				if (!(x > h.x0() && x < h.x1() && z > h.z0() && z < h.z1()) || q[1] != h.piso()) {
					p.add("o fogo do hangar queimou " + onde + " fora do piso dele");
				}
				continue;
			}
			int[] c = chao.coluna(x, z);
			PlantaDoAeroporto.Superficie s = pa.dentro(x, z) ? pa.superficie(x, z) : null;
			PlantaDoAeroporto.Marca mk = pa.marca(x, z);
			if (c == null || c[0] != c[1] || c[1] != q[1]) {
				p.add("queimou " + onde + " fora do chão firme que a conta conhece");
			} else if (chao.emLote(x, z) || chao.proibida(x, z, null, true)) {
				p.add("queimou " + onde + " num lote ou na rua");
			} else if (s != null && s.fuligem() || mk != null && mk.fuligem()) {
				p.add("queimou " + onde + " em cima da fuligem da planta");
			} else if (naDuna(pa, d, x, z)) {
				p.add("queimou " + onde + " debaixo da duna");
			} else if ((q[3] == 1) != (s != null && s.pavimento())) {
				p.add("queimou " + onde + " com o bloco errado (o pavimento vira o concreto queimado; a terra, o chão queimado)");
			}
		}
		return p;
	}

	/** As colunas que cada fogo do plano queima (no quadrado dele, como o chunk pede). */
	static List<int[]> queimadas(Avioes.Plano pl, Avioes.Fogo f) {
		int r = (int) Math.ceil(f.raio() * 1.3) + 1;
		return Avioes.queimadas(pl.planta(), new ChaoDosAvioes(pl.planta()), f, (int) Math.floor(f.x()) - r, (int) Math.floor(f.z()) - r,
				(int) Math.floor(f.x()) + r, (int) Math.floor(f.z()) + r);
	}

	/** O tipo de cada papel das famílias registradas (o tonel: os tipos de tonel da família). */
	static Map<TipoDeCarro, Papel> papeis() {
		Map<TipoDeCarro, Papel> m = new HashMap<>();
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			for (int n : f.comprimentos()) {
				for (FamiliaDeAviao.Secao s : f.secoes(n)) {
					if (s.tipo() != null) {
						m.put(s.tipo(), s.papel());
					}
				}
			}
			for (TipoDeCarro t : f.toneis()) {
				m.put(t, Papel.TONEL);
			}
		}
		return m;
	}

	/** O avião do ACIDENTE com fogo: o tonel da asa no centro do fogo da planta (a até 12 blocos: o destroço principal; a crítica, 8). */
	static List<String> noFogoDoAcidente(Avioes.Plano pl) {
		List<String> p = new ArrayList<>();
		Map<TipoDeCarro, Papel> papeis = papeis();
		for (Avioes.Aviao a : pl.avioes()) {
			if (a.cena() != Avioes.Cena.ACIDENTE) {
				continue;
			}
			PlantaDoAeroporto.Acidente perto = null;
			double melhor = Double.MAX_VALUE;
			for (PlantaDoAeroporto.Acidente ac : pl.planta().acidentes()) {
				double d = Math.hypot(ac.fogoX() - a.centro()[0], ac.fogoZ() - a.centro()[2]);
				if (d < melhor) {
					melhor = d;
					perto = ac;
				}
			}
			if (perto == null || perto.raioDoFogo() <= 0) {
				continue;
			}
			double d = Double.MAX_VALUE;
			for (Avioes.Secao s : pl.secoes()) {
				if (s.aviao() == a.indice() && papeis.get(s.carro().tipo()) == Papel.TONEL_ASA) {
					d = Math.min(d, Math.hypot(s.carro().x() - perto.fogoX(), s.carro().z() - perto.fogoZ()));
				}
			}
			if (d > 12) {
				p.add(String.format(Locale.ROOT, "o avião %d do acidente (D%d %s): o tonel da asa a %.1f do centro do fogo", a.indice(), a.grau(), a.jeito(), d));
			}
		}
		return p;
	}

	/** O resumo de cada avião bate com o plano (as seções, as peças, o índice). */
	static List<String> resumos(Avioes.Plano pl) {
		List<String> p = new ArrayList<>();
		for (int i = 0; i < pl.avioes().size(); i++) {
			Avioes.Aviao a = pl.avioes().get(i);
			final int k = i;
			long secoes = pl.secoes().stream().filter(s -> s.aviao() == k).count();
			long pecas = pl.pecas().stream().filter(s -> s.aviao() == k).count();
			if (a.indice() != i || secoes != a.secoes() || pecas != a.pecas() || secoes == 0 && pecas == 0) {
				p.add("o avião " + i + ": o resumo não bate (" + a.secoes() + " seções, " + a.pecas() + " peças) com o plano (" + secoes + ", " + pecas + ")");
			}
		}
		return p;
	}

	/** Todas as conferências de um plano (o teste das famílias e o mundo de teste; 'd': o Desgaste do mundo da planta). */
	static List<String> tudo(Avioes.Plano pl, Desgaste d) {
		List<String> p = new ArrayList<>();
		p.addAll(celulas(pl));
		p.addAll(encostos(pl));
		p.addAll(cerca(pl));
		p.addAll(colunas(pl));
		ChaoDosAvioes chao = new ChaoDosAvioes(pl.planta());
		p.addAll(noChao(pl, chao::firme, new ArrayList<>()));
		p.addAll(apoios(pl));
		for (Avioes.Fogo f : pl.fogos()) {
			p.addAll(fogo(pl, f, queimadas(pl, f), d));
		}
		p.addAll(noFogoDoAcidente(pl));
		p.addAll(resumos(pl));
		p.addAll(livres(pl, new int[2]));
		return p;
	}

	// ============================================================================================== os testes do contrato

	@Test
	void cadaCelulaTemUmDonoSoEOBlocoDoMeio() {
		List<String> p = new ArrayList<>();
		int objetos = 0;
		for (Avioes.Plano pl : PLANOS) {
			p.addAll(celulas(pl));
			p.addAll(resumos(pl));
			objetos += pl.secoes().size() + pl.pecas().size();
		}
		semProblemas("as células", p);
		System.out.printf(Locale.ROOT, "[medida] as células: %d objetos em %d aeroportos, um dono por célula, o bloco do meio em todos, nenhuma listra (a "
				+ "coluna cortada pela colisão sem célula: as peças e as seções, pelo grupo rígido)%n", objetos, PLANOS.size());
	}

	@Test
	void nadaSeEncostaNemNaMobiliaNemNaCerca() {
		List<String> p = new ArrayList<>();
		int planos = 0;
		for (Avioes.Plano pl : PLANOS) {
			p.addAll(encostos(pl));
			p.addAll(cerca(pl));
			planos++;
		}
		System.out.printf(Locale.ROOT, "[medida] os encostos: %d aeroportos, nada encostado, nada na mobília nem na cerca%n", planos);
		semProblemas("os encostos", p);
	}

	@Test
	void oChaoDoHangarEOPisoDele() {
		// ⛑ 08/10/2026, a revisão da e2: o chão do hangar vinha do chaoDoDestroco (a duna dava H + 2 no lote, onde o Construcao limpa)
		List<String> p = new ArrayList<>();
		int hangares = 0;
		int colunas = 0;
		int antes = 0;
		for (PlantaDoAeroporto pa : PLANTAS) {
			ChaoDosAvioes chao = new ChaoDosAvioes(pa);
			p.addAll(chaoDoHangar(pa, chao::altura));
			// a prova: a conta de antes (o chaoDoDestroco também no lote) reprova onde a duna passa pelo hangar
			Altura deAntes = (x, z) -> {
				int[] c = pa.chaoDoDestroco(x, z);
				return c == null ? pa.altura() + 1 : c[1] + 1;
			};
			antes += chaoDoHangar(pa, deAntes).size();
			for (Predio q : pa.predios()) {
				if (q.tipo() == Predio.Tipo.HANGAR) {
					hangares++;
					colunas += (q.x1() - q.x0() + 1) * (q.z1() - q.z0() + 1);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o chão do hangar: %d hangares, %d colunas no piso + 1; a conta de antes (o chão da duna no lote) erraria %d%n",
				hangares, colunas, antes);
		semProblemas("o chão do hangar", p);
		assertTrue(antes > 0, "a prova do chão do hangar: nenhuma duna passa por um hangar dos aeroportos sintéticos");
	}

	@Test
	void nadaEmLoteNaRuaNoPatioNemDentroDoChao() {
		List<String> p = new ArrayList<>();
		for (Avioes.Plano pl : PLANOS) {
			p.addAll(colunas(pl));
		}
		semProblemas("as colunas", p);
	}

	@Test
	void nadaFlutuaNemEntraNoChaoEOApoioFicaNoFirme() {
		List<String> p = new ArrayList<>();
		List<Double> vaos = new ArrayList<>();
		int apoios = 0;
		for (Avioes.Plano pl : PLANOS) {
			ChaoDosAvioes chao = new ChaoDosAvioes(pl.planta());
			p.addAll(noChao(pl, chao::firme, vaos));
			p.addAll(apoios(pl));
			for (Avioes.Aviao a : pl.avioes()) {
				apoios += a.apoios().size();
			}
		}
		Collections.sort(vaos);
		System.out.printf(Locale.ROOT, "[medida] o chão: %d grupos e peças, o ponto mais baixo do desenho de %.3f a %.3f do chão (mediana %.3f); %d apoios de "
				+ "rodas conferidos%n", vaos.size(), vaos.get(0), vaos.get(vaos.size() - 1), vaos.get(vaos.size() / 2), apoios);
		semProblemas("o chão", p);
	}

	@Test
	void oFogoQueimaSoOChaoFirmeEOAcidenteFicaNoCentroDoFogo() {
		List<String> p = new ArrayList<>();
		int fogos = 0;
		int colunas = 0;
		int duna = 0;
		for (Avioes.Plano pl : PLANOS) {
			for (Avioes.Fogo f : pl.fogos()) {
				List<int[]> q = queimadas(pl, f);
				p.addAll(fogo(pl, f, q, desgaste));
				fogos++;
				colunas += q.size();
				// as colunas de duna no círculo do fogo que ficaram sem queimar (a areia por cima)
				int r = (int) Math.ceil(f.raio() * 1.25) + 1;
				for (int x = (int) Math.floor(f.x()) - r; x <= (int) Math.floor(f.x()) + r; x++) {
					for (int z = (int) Math.floor(f.z()) - r; z <= (int) Math.floor(f.z()) + r; z++) {
						duna += f.hangar() == null && Math.hypot(x + 0.5 - f.x(), z + 0.5 - f.z()) <= f.raio() && naDuna(pl.planta(), desgaste, x, z) ? 1 : 0;
					}
				}
			}
			p.addAll(noFogoDoAcidente(pl));
		}
		System.out.printf(Locale.ROOT, "[medida] o fogo das cenas: %d fogos, %d colunas queimadas (%.0f por fogo); %d colunas de duna no raio, sem queimar%n", fogos,
				colunas, colunas / Math.max(1.0, fogos), duna);
		semProblemas("o fogo", p);
		assertTrue(fogos > 0, "nenhum fogo nas cenas");
	}

	// ============================================================================================== as chances (a crítica, 14)

	/** O observado cabe no esperado a ±3σ (mais 1, a contagem inteira)? Null se cabe; senão, o porquê. */
	static String chance(String nome, double observado, double esperado, double variancia) {
		double s = Math.sqrt(variancia);
		if (Math.abs(observado - esperado) <= 3 * s + 1) {
			return null;
		}
		return String.format(Locale.ROOT, "%s: %.0f contra %.1f ± %.1f (3σ)", nome, observado, esperado, 3 * s);
	}

	@Test
	void asChancesBatemComOsSorteiosEQuaseTudoCabe() {
		// a lotação das posições é sorteada por aeroporto (uniforme na faixa da classe): a variância soma a do sorteio de cada posição e a
		// da lotação (n² · Var(L))
		double espPos = 0;
		double varPos = 0;
		Map<String, Integer> lugares = new TreeMap<>();
		Map<String, Integer> sorteados = new TreeMap<>();
		Map<String, Integer> postos = new TreeMap<>();
		int acidentes = 0;
		for (Avioes.Plano pl : PLANOS) {
			PlantaDoAeroporto p = pl.planta();
			double[] faixa = p.sitio().classe() == Classe.INTERNACIONAL ? Avioes.LOTACAO_INTERNACIONAL : Avioes.LOTACAO_REGIONAL;
			double media = (faixa[0] + faixa[1]) / 2;
			double varL = (faixa[1] - faixa[0]) * (faixa[1] - faixa[0]) / 12;
			int n = 0;
			for (PlantaDoAeroporto.Lugar l : p.lugaresDeAviao()) {
				lugares.merge(l.onde().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				n += l.onde() == Onde.POSICAO ? 1 : 0;
			}
			espPos += n * media;
			varPos += n * (media - (varL + media * media)) + (double) n * n * varL;
			pl.sorteados().forEach((k, v) -> sorteados.merge(k, v, Integer::sum));
			Set<String> comAviao = new HashSet<>();
			for (Avioes.Aviao a : pl.avioes()) {
				if (a.lugar() >= 0 && comAviao.add(a.cena() + "/" + a.lugar())) {
					postos.merge(a.cena().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				}
				if (a.cena() == Avioes.Cena.ACIDENTE) {
					postos.merge("acidente", 1, Integer::sum);
				}
			}
			acidentes += p.acidentes().size();
		}
		List<String> fora = new ArrayList<>();
		fora.add(chance("as posições", sorteados.getOrDefault("posicao", 0), espPos, varPos));
		Object[][] simples = {{"taxiway", Avioes.TAXIWAY}, {"pista", Avioes.PISTA}, {"fora_da_pista", Avioes.FORA_DA_PISTA}, {"hangar", Avioes.HANGAR},
			{"aviacao_geral", Avioes.AVIACAO_GERAL}};
		for (Object[] s : simples) {
			int n = lugares.getOrDefault((String) s[0], 0);
			double c = (Double) s[1];
			fora.add(chance((String) s[0], sorteados.getOrDefault((String) s[0], 0), n * c, n * c * (1 - c)));
		}
		int tx = sorteados.getOrDefault("taxiway", 0);
		fora.add(chance("o segundo da taxiway", sorteados.getOrDefault("taxiway_segundo", 0), tx * Avioes.SEGUNDO_NA_FILA,
				tx * Avioes.SEGUNDO_NA_FILA * (1 - Avioes.SEGUNDO_NA_FILA)));
		fora.removeIf(s -> s == null);
		assertEquals(acidentes, (int) sorteados.getOrDefault("acidente", 0), "todo acidente da planta sorteia o avião dele");
		// o quanto coube (proposta: quase tudo nas posições e no acidente; a aviação geral e o hangar pequeno sem as famílias pequenas)
		Map<String, String> coube = new TreeMap<>();
		for (Map.Entry<String, Integer> e : sorteados.entrySet()) {
			if (!e.getKey().equals("taxiway_segundo")) {
				coube.put(e.getKey(), String.format(Locale.ROOT, "%d de %d", postos.getOrDefault(e.getKey(), 0), e.getValue()));
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as chances (%d aeroportos): os lugares %s; sorteados %s (a posição: %.1f ± %.1f); couberam %s%n", PLANOS.size(),
				lugares, sorteados, espPos, 3 * Math.sqrt(varPos), coube);
		semProblemas("as chances", fora);
		assertTrue(postos.getOrDefault("posicao", 0) >= 0.85 * sorteados.getOrDefault("posicao", 0), "poucas posições couberam: " + coube);
		assertTrue(postos.getOrDefault("acidente", 0) >= 0.75 * acidentes, "poucos acidentes couberam: " + coube);
		for (String k : new String[] {"taxiway", "pista", "fora_da_pista"}) {
			assertTrue(postos.getOrDefault(k, 0) >= 0.6 * sorteados.getOrDefault(k, 0), "pouco coube em " + k + ": " + coube);
		}
	}

	@Test
	void oGrauSegueOsPesosEOEstadoDoAeroporto() {
		// a conta do grau (Avioes.grau): o D2 e o D3 vezes o fator do estado, o resto na mesma proporção; pelo u uniforme, as frações
		double[][] pesos = {Avioes.GRAUS_POSICAO, Avioes.GRAUS_TAXIWAY, Avioes.GRAUS_PISTA, Avioes.GRAUS_FORA};
		for (double[] g : pesos) {
			for (double fator : new double[] {0.5, 1.0, 1.5}) {
				int[] n = new int[4];
				int total = 100_000;
				for (int i = 0; i < total; i++) {
					n[Avioes.grau(g, fator, (i + 0.5) / total)]++;
				}
				double alto = (g[2] + g[3]) * fator;
				double baixo = g[0] + g[1];
				double[] esperado = g.clone();
				if (baixo > 0 && alto < 1) {
					double e = (1 - alto) / baixo;
					esperado = new double[] {g[0] * e, g[1] * e, g[2] * fator, g[3] * fator};
				}
				double soma = Arrays.stream(esperado).sum();
				for (int k = 0; k < 4; k++) {
					assertEquals(esperado[k] / soma, n[k] / (double) total, 1e-3, Arrays.toString(g) + " no fator " + fator + ": o D" + k);
				}
			}
		}
		// a prova: um peso errado reprova
		int[] n = new int[4];
		for (int i = 0; i < 1000; i++) {
			n[Avioes.grau(Avioes.GRAUS_POSICAO, 1, (i + 0.5) / 1000)]++;
		}
		assertTrue(Math.abs(n[0] / 1000.0 - 0.5) > 0.1, "a prova do grau");
	}

	// ============================================================================================== as famílias e as cenas

	/** O primeiro lugar do tipo na planta (o índice nos lugaresDeAviao), ou -1. */
	static int lugar(PlantaDoAeroporto p, Onde onde) {
		List<PlantaDoAeroporto.Lugar> ls = p.lugaresDeAviao();
		for (int i = 0; i < ls.size(); i++) {
			if (ls.get(i).onde() == onde) {
				return i;
			}
		}
		return -1;
	}

	/** Põe UMA cena numa mesa vazia (a família, o comprimento, o grau, o fogo e a semente) num lugar de PISTA: o plano, ou null. */
	static Avioes.Plano cena(PlantaDoAeroporto p, FamiliaDeAviao f, int n, int grau, boolean fogo, long semente) {
		int i = lugar(p, Onde.PISTA);
		if (i < 0) {
			return null;
		}
		PlantaDoAeroporto.Lugar l = p.lugaresDeAviao().get(i);
		Avioes.Mesa m = new Avioes.Mesa(p, MUNDO, volumes(p));
		CenasDosAvioes.Ficha fi = CenasDosAvioes.ficha(m, f, n, (semente & 1) == 0, semente, grau, fogo, Avioes.Cena.PISTA, i);
		if (!CenasDosAvioes.porNoLugar(m, fi, l.x(), l.z(), (float) l.rumo(), null, false)) {
			return null;
		}
		return Avioes.plano(m, 0, Map.of());
	}

	@Test
	void cadaFamiliaRegistradaPassaPelosQuatroGraus() {
		// a família que ainda não está registrada (as partes b, c e d) cai no jato_medio; as pequenas deixam a aviação geral vazia
		FamiliaDeAviao reserva = FamiliasDeAviao.porId(Avioes.RESERVA);
		assertNotNull(reserva, "a reserva");
		assertSame(reserva, Avioes.familia("familia_que_nao_existe"), "a família que falta cai na reserva");
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			assertSame(f, Avioes.familia(f.id()), "a família registrada é ela mesma");
		}
		boolean pequenas = Avioes.PEQUENAS.stream().anyMatch(id -> FamiliasDeAviao.porId(id) != null);
		for (Avioes.Plano pl : PLANOS) {
			for (Avioes.Aviao a : pl.avioes()) {
				assertNotNull(FamiliasDeAviao.porId(a.familia()), "o avião de uma família que não existe: " + a.familia());
				if (!pequenas) {
					assertFalse(a.cena() == Avioes.Cena.AVIACAO_GERAL, "a aviação geral sem as famílias pequenas fica vazia");
				}
			}
		}
		// cada família registrada, cada comprimento, os quatro graus (com e sem fogo), numa mesa vazia de cada vez: cabe em até 40
		// sementes, e o plano passa por todas as conferências
		List<String> p = new ArrayList<>();
		Map<String, Integer> jeitos = new TreeMap<>();
		int cenas = 0;
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			for (int n : f.comprimentos()) {
				for (int g = 0; g < 4; g++) {
					boolean posto = false;
					for (int s = 0; s < 40 && !posto; s++) {
						PlantaDoAeroporto pa = PLANTAS.get((s + g * 7 + n * 3) % PLANTAS.size());
						Avioes.Plano pl = cena(pa, f, n, g, g >= 2 && s % 2 == 1, 1000L * g + 31L * s + n);
						if (pl != null) {
							posto = true;
							cenas++;
							p.addAll(tudo(pl, desgaste));
							jeitos.merge("D" + g + " " + pl.avioes().get(0).jeito(), 1, Integer::sum);
						}
					}
					assertTrue(posto, f.id() + " de " + n + " tonéis, D" + g + ": não coube em 40 sementes");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as famílias registradas %s pelos quatro graus: %d cenas, os jeitos %s%n",
				FamiliasDeAviao.todas().stream().map(FamiliaDeAviao::id).toList(), cenas, jeitos);
		semProblemas("as famílias", p);
	}

	/** O destroçado tem a cauda de pé (um grupo com a cauda e a deriva juntas)? */
	static boolean caudaDePe(Avioes.Plano pl, Map<TipoDeCarro, Papel> papeis) {
		Map<double[], Set<Papel>> grupos = new IdentityHashMap<>();
		for (Avioes.Secao s : pl.secoes()) {
			grupos.computeIfAbsent(s.centro(), k -> new HashSet<>()).add(papeis.get(s.carro().tipo()));
		}
		for (Set<Papel> g : grupos.values()) {
			if (g.contains(Papel.CAUDA) && g.contains(Papel.DERIVA)) {
				return true;
			}
		}
		return false;
	}

	@Test
	void aCaudaDePeEmSessentaPorCentoDosDestrocados() {
		// a crítica, 14: "cauda de pé ~60% dos D3" pede pelo menos ~300 D3; o gerador direto: um D3 de cada vez numa mesa vazia. A cauda de
		// pé é a cauda com a deriva (e os profundores): só as famílias que têm a deriva à parte (⛑ 08/10/2026, a integração do M4A2: o
		// teco-teco e o bimotor têm a deriva na cauda, e nunca ficam de pé)
		Map<TipoDeCarro, Papel> papeis = papeis();
		List<FamiliaDeAviao> fs = new ArrayList<>();
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			if (f.secoes(f.comprimentos().get(0)).stream().anyMatch(s -> s.papel() == Papel.DERIVA)) {
				fs.add(f);
			}
		}
		int amostras = 0;
		int dePe = 0;
		int tentativas = 0;
		for (int k = 0; amostras < 320 && k < 1200; k++) {
			FamiliaDeAviao f = fs.get(k % fs.size());
			int n = f.comprimentos().get(k % f.comprimentos().size());
			tentativas++;
			Avioes.Plano pl = cena(PLANTAS.get(k % PLANTAS.size()), f, n, 3, k % 4 == 0, 77_000L + k);
			if (pl == null) {
				continue;
			}
			amostras++;
			dePe += caudaDePe(pl, papeis) ? 1 : 0;
		}
		double taxa = dePe / (double) amostras;
		double s = Math.sqrt(CenasDosAvioes.DE_PE * (1 - CenasDosAvioes.DE_PE) / amostras);
		System.out.printf(Locale.ROOT, "[medida] a cauda de pé: %d de %d destroçados (%.1f%%; a chance %.0f%% ± %.1f, 3σ), em %d tentativas%n", dePe, amostras,
				100 * taxa, 100 * CenasDosAvioes.DE_PE, 300 * s, tentativas);
		assertTrue(amostras >= 300, "poucos destroçados couberam: " + amostras + " de " + tentativas);
		String fora = caudaFora(dePe, amostras);
		assertTrue(fora == null, fora);
		// a prova: nenhuma de pé, e todas, reprovam; e o destroçado com a cauda e a deriva em grupos diferentes não tem a cauda de pé
		assertNotNull(caudaFora(0, 320), "a prova da cauda de pé (nenhuma)");
		assertNotNull(caudaFora(320, 320), "a prova da cauda de pé (todas)");
		boolean provada = false;
		for (int k = 0; k < 40 && !provada; k++) {
			Avioes.Plano pl = cena(PLANTAS.get(k % PLANTAS.size()), fs.get(0), fs.get(0).comprimentos().get(0), 3, false, 77_000L + k);
			if (pl != null && caudaDePe(pl, papeis)) {
				// a deriva num grupo só dela (o mesmo carro, outro meio)
				List<Avioes.Secao> ss = new ArrayList<>();
				for (Avioes.Secao q : pl.secoes()) {
					boolean deriva = papeis.get(q.carro().tipo()) == Papel.DERIVA;
					ss.add(deriva ? new Avioes.Secao(q.carro(), q.ordem(), q.centro().clone(), q.celulas(), q.chunks(), q.aviao()) : q);
				}
				assertFalse(caudaDePe(com(pl, ss, pl.pecas(), pl.avioes()), papeis), "a prova da cauda de pé (a deriva solta)");
				provada = true;
			}
		}
		assertTrue(provada, "a prova da cauda de pé: nenhum destroçado com ela");
	}

	/** A taxa da cauda de pé ('dePe' de 'amostras') cabe na chance DE_PE a ±3σ? Null se cabe; senão, o porquê. */
	static String caudaFora(int dePe, int amostras) {
		double taxa = dePe / (double) amostras;
		double s = Math.sqrt(CenasDosAvioes.DE_PE * (1 - CenasDosAvioes.DE_PE) / amostras);
		return Math.abs(taxa - CenasDosAvioes.DE_PE) <= 3 * s ? null
				: String.format(Locale.ROOT, "a cauda de pé em %.1f%% (a chance %.0f%% ± %.1f, 3σ)", 100 * taxa, 100 * CenasDosAvioes.DE_PE, 300 * s);
	}

	/** A cena de um avião (a crítica, 14: onde, o grau, o fogo, a família e o comprimento). */
	static String cenaDe(Avioes.Aviao a) {
		return a.cena() + "/D" + a.grau() + (a.fogo() ? "/fogo" : "") + "/" + a.familia() + "/" + a.toneis();
	}

	/** A assinatura de um avião (o que o jogador vê, menos o lugar): o resumo e o acabamento de cada seção e peça. */
	static String assinatura(Avioes.Plano pl, Avioes.Aviao a) {
		StringBuilder s = new StringBuilder(cenaDe(a) + "/" + a.jeito() + "/" + a.esquema() + "/" + a.ferrugem());
		List<String> partes = new ArrayList<>();
		for (Obj o : objetos(pl)) {
			if (o.aviao() == a.indice()) {
				Carro c = o.c();
				partes.add(c.tipo() + ":" + c.cor() + ":" + c.cor2() + ":" + c.ferrugem() + ":" + c.vidro() + ":" + c.rodas() + ":" + c.amassado() + ":"
						+ c.extras() + ":" + c.portaAberta() + ":" + c.portaFaltando());
			}
		}
		Collections.sort(partes);
		return s.append(partes).toString();
	}

	/** Os aviões iguais a outro do mesmo aeroporto. */
	static List<String> repetidos(Avioes.Plano pl) {
		List<String> p = new ArrayList<>();
		Map<String, Integer> vistos = new HashMap<>();
		for (Avioes.Aviao a : pl.avioes()) {
			Integer antes = vistos.put(assinatura(pl, a), a.indice());
			if (antes != null) {
				p.add("o avião " + a.indice() + " (" + cenaDe(a) + ") igual ao " + antes);
			}
		}
		return p;
	}

	/** A cena mais comum passa de 35% dos aviões? Null se não; senão, o porquê. */
	static String maiorCena(Map<String, Integer> cenas, int total) {
		Map.Entry<String, Integer> maior = Collections.max(cenas.entrySet(), Map.Entry.comparingByValue());
		return maior.getValue() <= 0.35 * total ? null : "a cena " + maior.getKey() + " passa de 35%: " + cenas;
	}

	/** O estado de um avião para a repetição (o plano, 8.3: "pintura e estado repetidos no mesmo aeroporto só até o esperado"). */
	static String estado(Avioes.Aviao a) {
		return a.esquema() + "/D" + a.grau() + "/" + a.jeito();
	}

	/** O estrato de um avião (o que muda as chances do estado dele: a classe do aeroporto e a cena). */
	static String estrato(Avioes.Plano pl, Avioes.Aviao a) {
		return pl.planta().sitio().classe() + "/" + a.cena();
	}

	/**
	 * AS REPETIÇÕES do estado ('chave': o esquema, o grau e o jeito) no mesmo aeroporto contra o esperado pelas chances: as chances de cada
	 * estado medidas em todos os aviões do mesmo estrato (a classe e a cena), e em cada aeroporto os pares de aviões com o mesmo estado (o
	 * esperado: a soma, em cada par, de Σ p·p dos dois estratos; a variância com a covariância dos pares que dividem um avião, pelos trios).
	 * Devolve {observado, esperado, variância}.
	 */
	static double[] repeticoes(List<Avioes.Plano> planos, Function<Avioes.Aviao, String> chave) {
		Map<String, Map<String, Integer>> porEstrato = new HashMap<>();
		Map<String, Integer> nDoEstrato = new HashMap<>();
		for (Avioes.Plano pl : planos) {
			for (Avioes.Aviao a : pl.avioes()) {
				porEstrato.computeIfAbsent(estrato(pl, a), k -> new HashMap<>()).merge(chave.apply(a), 1, Integer::sum);
				nDoEstrato.merge(estrato(pl, a), 1, Integer::sum);
			}
		}
		double observado = 0;
		double esperado = 0;
		double variancia = 0;
		for (Avioes.Plano pl : planos) {
			List<Map<String, Double>> ps = new ArrayList<>();
			List<String> ks = new ArrayList<>();
			for (Avioes.Aviao a : pl.avioes()) {
				String e = estrato(pl, a);
				Map<String, Double> p = new HashMap<>();
				porEstrato.get(e).forEach((k, v) -> p.put(k, v / (double) nDoEstrato.get(e)));
				ps.add(p);
				ks.add(chave.apply(a));
			}
			int n = ps.size();
			double[][] par = new double[n][n];
			for (int i = 0; i < n; i++) {
				for (int j = i + 1; j < n; j++) {
					double s = 0;
					for (Map.Entry<String, Double> e : ps.get(i).entrySet()) {
						s += e.getValue() * ps.get(j).getOrDefault(e.getKey(), 0.0);
					}
					par[i][j] = s;
					par[j][i] = s;
					esperado += s;
					variancia += s * (1 - s);
					observado += ks.get(i).equals(ks.get(j)) ? 1 : 0;
				}
			}
			for (int i = 0; i < n; i++) {
				for (int j = i + 1; j < n; j++) {
					for (int l = j + 1; l < n; l++) {
						double t = 0;
						for (Map.Entry<String, Double> e : ps.get(i).entrySet()) {
							t += e.getValue() * ps.get(j).getOrDefault(e.getKey(), 0.0) * ps.get(l).getOrDefault(e.getKey(), 0.0);
						}
						variancia += 2 * (3 * t - par[i][j] * par[i][l] - par[i][j] * par[j][l] - par[i][l] * par[j][l]);
					}
				}
			}
		}
		return new double[] {observado, esperado, variancia};
	}

	@Test
	void nenhumaCenaPassaDe35PorCentoEARepeticaoFicaNoEsperado() {
		Map<String, Integer> cenas = new TreeMap<>();
		Map<String, Integer> esquemas = new TreeMap<>();
		Map<String, Integer> jeitos = new TreeMap<>();
		List<String> p = new ArrayList<>();
		int total = 0;
		for (Avioes.Plano pl : PLANOS) {
			for (Avioes.Aviao a : pl.avioes()) {
				cenas.merge(cenaDe(a), 1, Integer::sum);
				esquemas.merge(a.esquema(), 1, Integer::sum);
				jeitos.merge(a.cena() + "/D" + a.grau() + "/" + a.jeito(), 1, Integer::sum);
				total++;
			}
			p.addAll(repetidos(pl));
		}
		Map.Entry<String, Integer> maior = Collections.max(cenas.entrySet(), Map.Entry.comparingByValue());
		double[] r = repeticoes(PLANOS, AvioesTest::estado);
		System.out.printf(Locale.ROOT, "[medida] a variedade: %d aviões, %d cenas, a maior %s com %d (%.1f%%); a pintura e o estado (o esquema, o grau e o "
				+ "jeito) repetidos no mesmo aeroporto: %.0f pares contra %.1f ± %.1f (3σ) esperados; os esquemas %s; os jeitos %s%n", total, cenas.size(),
				maior.getKey(), maior.getValue(), 100.0 * maior.getValue() / total, r[0], r[1], 3 * Math.sqrt(r[2]), esquemas, jeitos);
		String mc = maiorCena(cenas, total);
		assertTrue(mc == null, mc);
		String rep = chance("a pintura e o estado repetidos no mesmo aeroporto", r[0], r[1], r[2]);
		assertTrue(rep == null, rep);
		semProblemas("os aviões repetidos", p);
		// a prova: uma cena com 80% reprova os 35%; o mesmo estado em todos os aviões de cada aeroporto (os pares observados) contra o
		// esperado pelas chances de verdade reprova a repetição
		assertNotNull(maiorCena(Map.of("a", 4, "b", 1), 5), "a prova dos 35%");
		double[] todos = repeticoes(PLANOS, a -> "o mesmo");
		assertNotNull(chance("prova", todos[0], r[1], r[2]), "a prova da repetição");
	}

	// ============================================================================================== o mundo de teste

	/** Os aeroportos do mundo de teste (até 'quantos'). */
	static List<PlantaDoAeroporto> doMundo(Rodovias r, int quantos) {
		List<PlantaDoAeroporto> ps = new ArrayList<>();
		for (int cx = 0; cx < 16 && ps.size() < quantos; cx++) {
			for (int cz = 0; cz < 16 && ps.size() < quantos; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				PlantaDoAeroporto p = m == null ? null : r.aeroportos().planta(m);
				if (p != null) {
					ps.add(p);
				}
			}
		}
		return ps;
	}

	/** O que um chunk põe, num conjunto só: os carros das seções e das peças, os miúdos ({x, y, z}) e as colunas queimadas ({x, y, z, bloco}). */
	static Set<Object> doChunk(Avioes.NoChunk n) {
		Set<Object> s = new HashSet<>();
		n.secoes().forEach(q -> s.add(q.carro()));
		n.pecas().forEach(q -> s.add(q.carro()));
		n.miudos().forEach(m -> s.add(List.of(m.x(), m.y(), m.z())));
		n.queimar().forEach(q -> s.add(List.of(q[0], q[1], q[2], q[3])));
		return s;
	}

	/** O retângulo {x0, z0, x1, z1} de tudo o que o plano põe (as células, os miúdos e os fogos). */
	static int[] envelope(Avioes.Plano pl) {
		int[] e = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
		for (long k : pl.celulas()) {
			e[0] = Math.min(e[0], BlockPos.getX(k));
			e[1] = Math.min(e[1], BlockPos.getZ(k));
			e[2] = Math.max(e[2], BlockPos.getX(k));
			e[3] = Math.max(e[3], BlockPos.getZ(k));
		}
		for (Avioes.Fogo f : pl.fogos()) {
			int r = (int) Math.ceil(f.raio() * 1.3) + 1;
			e[0] = Math.min(e[0], (int) Math.floor(f.x()) - r);
			e[1] = Math.min(e[1], (int) Math.floor(f.z()) - r);
			e[2] = Math.max(e[2], (int) Math.floor(f.x()) + r);
			e[3] = Math.max(e[3], (int) Math.floor(f.z()) + r);
		}
		return e;
	}

	@Test
	void aOrdemDosChunksNaoMudaNadaEAsPosicoesSaoAsDoNoAeroporto() {
		Rodovias r = ComposicoesTest.mundo(11);
		List<PlantaDoAeroporto> ps = doMundo(r, 3);
		assertFalse(ps.isEmpty(), "nenhum aeroporto no mundo de teste");
		Avioes.Plano a = null;
		int avioes = 0;
		for (PlantaDoAeroporto q : ps) {
			Avioes.Plano pl = Avioes.doAeroporto(q, r);
			avioes += pl.avioes().size();
			// a conta é a mesma duas vezes (sem o guardado)
			Avioes.Plano outra = Avioes.calcular(q, Avioes.mundo(r), x -> r.volume(x, q.explosoes()), false);
			assertEquals(pl.secoes().stream().map(Avioes.Secao::carro).toList(), outra.secoes().stream().map(Avioes.Secao::carro).toList(), "as seções, de novo");
			assertEquals(pl.pecas().stream().map(Avioes.PecaSolta::carro).toList(), outra.pecas().stream().map(Avioes.PecaSolta::carro).toList(), "as peças, de novo");
			assertEquals(pl.miudos(), outra.miudos(), "os miúdos, de novo");
			// as posições que o NoAeroporto lê (só a fase delas, o mundo 0) são as do plano inteiro: as mesmas caixas, células e portas
			Avioes.Plano dp = Avioes.dasPosicoes(q);
			assertEquals(dp.caixasDasPosicoes(), pl.caixasDasPosicoes(), "as caixas das posições");
			List<double[]> s1 = new ArrayList<>();
			List<double[]> s2 = new ArrayList<>();
			for (Avioes.Aviao v : dp.avioes()) {
				s1.add(v.soleira());
			}
			for (Avioes.Aviao v : pl.avioes()) {
				if (v.cena() == Avioes.Cena.POSICAO) {
					s2.add(v.soleira());
				}
			}
			assertEquals(s1.size(), s2.size(), "os aviões das posições");
			for (int i = 0; i < s1.size(); i++) {
				assertTrue(Arrays.equals(s1.get(i), s2.get(i)), "a porta do avião " + i + " das posições");
			}
			semProblemas("o aeroporto do mundo de teste", tudo(pl, r.desgaste()));
			if (a == null || pl.avioes().size() > a.avioes().size()) {
				a = pl;
			}
		}
		assertNotNull(a);
		assertTrue(avioes > 0, "nenhum avião nos aeroportos do mundo de teste");
		// outro mundo (o mesmo sal), o guardado esquecido, e o plano pedido chunk a chunk numa ordem embaralhada
		Avioes.esquecer();
		Rodovias r2 = ComposicoesTest.mundo(11);
		int[] e = envelope(a);
		List<int[]> chunks = new ArrayList<>();
		for (int cx = Math.floorDiv(e[0], 16); cx <= Math.floorDiv(e[2], 16); cx++) {
			for (int cz = Math.floorDiv(e[1], 16); cz <= Math.floorDiv(e[3], 16); cz++) {
				chunks.add(new int[] {cx, cz});
			}
		}
		Collections.shuffle(chunks, new Random(7));
		Set<Carro> achados = new HashSet<>();
		Set<List<Integer>> miudos = new HashSet<>();
		Set<List<Integer>> queimadas = new HashSet<>();
		Set<Carro> esperados = new HashSet<>();
		Set<List<Integer>> miudosEsperados = new HashSet<>();
		Set<List<Integer>> queimadasEsperadas = new HashSet<>();
		Map<Long, Avioes.Plano> planos = new HashMap<>();
		// o que cada chunk põe (os objetos, os miúdos e as colunas queimadas), chunk a chunk: o achado e o esperado
		Map<List<Integer>, Set<Object>> porChunk = new HashMap<>();
		Map<List<Integer>, Set<Object>> esperadoPorChunk = new HashMap<>();
		for (int[] k : chunks) {
			int x0 = k[0] * 16;
			int z0 = k[1] * 16;
			Avioes.NoChunk n = Avioes.perto(r2, x0, z0, x0 + 15, z0 + 15);
			n.secoes().forEach(s -> achados.add(s.carro()));
			n.pecas().forEach(s -> achados.add(s.carro()));
			n.miudos().forEach(m -> miudos.add(List.of(m.x(), m.y(), m.z())));
			n.queimar().forEach(q -> queimadas.add(List.of(q[0], q[1], q[2], q[3])));
			porChunk.put(List.of(k[0], k[1]), doChunk(n));
			// o esperado: o plano de cada aeroporto perto, pela mesma conta do chunk (Avioes.noChunk)
			int al = TipoDeCarro.ALCANCE + 64;
			Set<Object> esperado = new HashSet<>();
			for (PlantaDoAeroporto q : r2.aeroportos().perto(x0 - al, z0 - al, x0 + 15 + al, z0 + 15 + al, 0)) {
				Avioes.Plano pq = planos.computeIfAbsent(q.sitio().semente(), s -> Avioes.calcular(q, Avioes.mundo(r2), x -> r2.volume(x, q.explosoes()), false));
				Avioes.NoChunk m = Avioes.noChunk(pq, x0, z0, x0 + 15, z0 + 15);
				m.secoes().forEach(s -> esperados.add(s.carro()));
				m.pecas().forEach(s -> esperados.add(s.carro()));
				m.miudos().forEach(mi -> miudosEsperados.add(List.of(mi.x(), mi.y(), mi.z())));
				m.queimar().forEach(q2 -> queimadasEsperadas.add(List.of(q2[0], q2[1], q2[2], q2[3])));
				esperado.addAll(doChunk(m));
			}
			esperadoPorChunk.put(List.of(k[0], k[1]), esperado);
		}
		assertEquals(esperados, achados, "as seções e as peças pelos chunks noutra ordem");
		assertEquals(miudosEsperados, miudos, "os miúdos pelos chunks noutra ordem");
		assertEquals(queimadasEsperadas, queimadas, "o chão queimado pelos chunks noutra ordem");
		assertEquals(esperadoPorChunk, porChunk, "o que cada chunk põe, noutra ordem");
		// a prova: o que um chunk põe trocado com o do chunk seguinte da lista (a ordem importando) reprova
		Map<List<Integer>, Set<Object>> trocado = new HashMap<>();
		for (int i = 0; i < chunks.size(); i++) {
			int[] k = chunks.get(i);
			int[] seguinte = chunks.get((i + 1) % chunks.size());
			trocado.put(List.of(k[0], k[1]), porChunk.get(List.of(seguinte[0], seguinte[1])));
		}
		assertFalse(esperadoPorChunk.equals(trocado), "a prova da ordem dos chunks");
		// cada seção e cada peça do plano aparece no chunk do bloco do meio dela e no de cada célula dela
		for (Avioes.Secao s : a.secoes()) {
			assertTrue(achados.contains(s.carro()), "uma seção do plano não apareceu em nenhum chunk");
			assertTrue(s.chunks().contains(Avioes.chunk(s.carro().mestreX(), s.carro().mestreZ())), "o chunk do bloco do meio");
			for (long c : s.celulas()) {
				assertTrue(s.chunks().contains(Avioes.chunk(BlockPos.getX(c), BlockPos.getZ(c))), "o chunk de uma célula");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o mundo de teste: %d aeroportos, %d aviões; a ordem dos chunks: %d chunks embaralhados, %d objetos, %d miúdos, "
				+ "%d colunas queimadas iguais (%d aeroportos perto)%n", ps.size(), avioes, chunks.size(), achados.size(), miudos.size(), queimadas.size(),
				planos.size());
	}

	// ============================================================================================== a integração do M4A2

	/** O acessório do cubo é dos que descem ao chão sem a caixa da colisão (o escorregador, a escada embutida do jato regional)? */
	static boolean semCaixa(DesenhoDoModelo.Cubo k) {
		String e = k.extra();
		return e != null && (e.equals("extra_escorregador") || e.equals("extra_" + FamiliasNacionais.ACESSORIO_DA_ESCADA));
	}

	/** Os cantos dos cubos desenhados do escorregador e da escada embutida no mundo (a conta daqui: os cubos e os bits). */
	static List<double[]> pontosSemCaixa(Carro c) {
		List<double[]> p = new ArrayList<>();
		try {
			for (DesenhoDoModelo.Cubo k : DesenhoDoModelo.cubos(c.tipo())) {
				if (semCaixa(k) && DesenhoDoModelo.desenhado(k, c)) {
					for (double[] q : k.cantos()) {
						p.add(DesenhoDoModelo.noMundo(c, q));
					}
				}
			}
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
		return p;
	}

	/** Algum ponto dentro da caixa com a altura (a 'folga')? */
	static boolean dentro(List<double[]> pontos, CaixaAlta ca, double folga) {
		for (double[] q : pontos) {
			if (new CaixaAlta(new Trens.Caixa(q[0], q[2], 1, 0, 0.001, 0.001), q[1], q[1]).cruza(ca, folga)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O ESCORREGADOR E A ESCADA EMBUTIDA LIVRES (a integração do M4A2, 08/10/2026): os dois descem ao chão sem a caixa da colisão, e nada
	 * do plano (as peças, as seções dos outros aviões) fica com a caixa num ponto do desenho deles. Devolve os problemas; 'conta' soma
	 * {escorregadores, escadas embutidas}.
	 */
	static List<String> livres(Avioes.Plano pl, int[] conta) {
		List<String> p = new ArrayList<>();
		for (Avioes.Secao s : pl.secoes()) {
			Carro c = s.carro();
			List<double[]> pts = pontosSemCaixa(c);
			if (pts.isEmpty()) {
				continue;
			}
			conta[(c.extras() & c.tipo().bit(FamiliasNacionais.ACESSORIO_DA_ESCADA)) != 0 ? 1 : 0]++;
			for (Avioes.Secao o : pl.secoes()) {
				if (o.aviao() != s.aviao() && dentro(pts, CaixaAlta.de(o.carro()), 0)) {
					p.add("o avião " + s.aviao() + ": o escorregador ou a escada dentro da seção " + o.carro().tipo() + " do avião " + o.aviao());
				}
			}
			for (Avioes.PecaSolta o : pl.pecas()) {
				if (dentro(pts, CaixaAlta.de(o.carro()), 0)) {
					p.add("o avião " + s.aviao() + ": o escorregador ou a escada dentro da peça " + o.carro().tipo() + " em (" + o.carro().x() + ", "
							+ o.carro().z() + ")");
				}
			}
		}
		return p;
	}

	@Test
	void oEscorregadorEAEscadaEmbutidaFicamLivres() {
		List<String> p = new ArrayList<>();
		int[] conta = new int[2];
		for (Avioes.Plano pl : PLANOS) {
			p.addAll(livres(pl, conta));
		}
		System.out.printf(Locale.ROOT, "[medida] os acessórios sem a caixa da colisão: %d escorregadores e %d escadas embutidas do jato regional nos %d "
				+ "aeroportos, nada do plano dentro deles%n", conta[0], conta[1], PLANOS.size());
		semProblemas("o escorregador e a escada embutida", p);
		// a escada embutida liga nas cenas: o jato regional parado de rodas (o pneu cheio) com a porta 1E aberta, na pista de um aeroporto
		// sintético, em 200 sementes; a escada em metade das portas (FamiliasNacionais.ESCADA_EMBUTIDA, a ±3σ), e livre
		FamiliaDeAviao jr = FamiliasDeAviao.porId(FamiliasNacionais.JATO_REGIONAL);
		int portas = 0;
		int escadas = 0;
		for (int s = 0; s < 200; s++) {
			PlantaDoAeroporto pa = PLANTAS.get(s % PLANTAS.size());
			int i = lugar(pa, Onde.PISTA);
			if (i < 0) {
				continue;
			}
			PlantaDoAeroporto.Lugar l = pa.lugaresDeAviao().get(i);
			Avioes.Mesa m = new Avioes.Mesa(pa, MUNDO, volumes(pa));
			int n = jr.comprimentos().get(s % 2);
			CenasDosAvioes.Ficha fi = CenasDosAvioes.ficha(m, jr, n, false, 9_000L + s, 0, false, Avioes.Cena.PISTA, i);
			fi.portaAberta = true;
			fi.escorregador = false;
			fi.rodas = 0;
			if (!CenasDosAvioes.porNoLugar(m, fi, l.x(), l.z(), (float) l.rumo(), null, false)) {
				continue;
			}
			Avioes.Plano pl = Avioes.plano(m, 0, Map.of());
			portas++;
			for (Avioes.Secao q : pl.secoes()) {
				escadas += (q.carro().extras() & q.carro().tipo().bit(FamiliasNacionais.ACESSORIO_DA_ESCADA)) != 0 ? 1 : 0;
			}
			p.addAll(tudo(pl, desgaste));
		}
		System.out.printf(Locale.ROOT, "[medida] a escada embutida nas cenas: %d escadas em %d jatos regionais de rodas com a porta 1E aberta%n", escadas,
				portas);
		semProblemas("a escada embutida nas cenas", p);
		assertTrue(portas >= 100, "poucos jatos regionais couberam: " + portas);
		String fora = chance("a escada embutida", escadas, portas * FamiliasNacionais.ESCADA_EMBUTIDA,
				portas * FamiliasNacionais.ESCADA_EMBUTIDA * (1 - FamiliasNacionais.ESCADA_EMBUTIDA));
		assertTrue(fora == null, fora);
		// a prova: uma peça posta no pé do primeiro escorregador ou escada achado reprova
		boolean provada = false;
		for (Avioes.Plano pl : PLANOS) {
			for (Avioes.Secao s : pl.secoes()) {
				List<double[]> pts = pontosSemCaixa(s.carro());
				if (pts.isEmpty() || provada) {
					continue;
				}
				double[] pe = pts.get(0);
				Carro roda = new Carro(TipoDeCarro.PECA_RODA, pe[0], pe[2], pe[1], 0, 0, 0, Postura.Apoio.CHAO, 0x808080, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1);
				List<Avioes.PecaSolta> pecas = new ArrayList<>(pl.pecas());
				pecas.add(new Avioes.PecaSolta(roda, Set.of(), Set.of(), s.aviao()));
				assertFalse(livres(com(pl, pl.secoes(), pecas, pl.avioes()), new int[2]).isEmpty(), "a prova do escorregador e da escada livres");
				provada = true;
			}
		}
		assertTrue(provada, "a prova: nenhum escorregador nem escada embutida nos aeroportos sintéticos");
	}

	/** A pintura do avião é uma das particulares (P1 a P12: Intermunicipais.PARTICULARES)? */
	static boolean particular(String esquema) {
		return Intermunicipais.particular(esquema) != null;
	}

	/**
	 * O INTERMUNICIPAL NAS CENAS (a integração do M4A2, 08/10/2026): o teco-teco e o bimotor com a pintura particular e os outros com a
	 * das companhias; a HÉLICE (o acessório "helice", que a Montagem não liga) nos motores e na cabine do teco-teco, com ela e sem ela; e o
	 * acabamento coerente em toda seção (a polaina só com o trem inteiro, a hélice do teco-teco nunca com o capô arrancado). 'conta' soma
	 * {com a hélice, sem}. Devolve os problemas.
	 */
	static List<String> intermunicipal(List<Avioes.Plano> planos, int[] conta) {
		List<String> p = new ArrayList<>();
		Map<TipoDeCarro, Papel> papeis = papeis();
		for (Avioes.Plano pl : planos) {
			for (Avioes.Aviao a : pl.avioes()) {
				boolean pequeno = Intermunicipais.TECO_TECO.equals(a.familia()) || Intermunicipais.BIMOTOR.equals(a.familia());
				if (pequeno != particular(a.esquema())) {
					p.add("o avião " + a.indice() + " (" + a.familia() + "): a pintura " + a.esquema());
				}
			}
			for (Avioes.Secao s : pl.secoes()) {
				Carro c = s.carro();
				TipoDeCarro t = c.tipo();
				int helice = t.bit("helice");
				if (helice != 0) {
					conta[(c.extras() & helice) != 0 ? 0 : 1]++;
					boolean arrancado = papeis.get(t) == Papel.NARIZ
							&& Amassado.forma(c.amassado(), Amassado.Zona.FRENTE) == AmassadoDoAviao.RADOME_ARRANCADO;
					if (arrancado && (c.extras() & helice) != 0) {
						p.add(t + " do avião " + s.aviao() + ": a hélice com o capô arrancado");
					}
				}
				int polaina = t.bit("carenagem_das_rodas");
				if (polaina != 0 && (c.extras() & polaina) != 0 && ((c.extras() & t.bit("trem")) == 0 || (c.extras() & t.bit("trem_quebrado")) != 0)) {
					p.add(t + " do avião " + s.aviao() + ": a polaina sem o trem inteiro");
				}
			}
		}
		if (conta[0] == 0 || conta[1] == 0) {
			p.add("a hélice: " + conta[0] + " com e " + conta[1] + " sem (as cenas pedem as duas)");
		}
		return p;
	}

	@Test
	void oIntermunicipalNasCenasTemAPinturaParticularEAHelice() {
		int[] conta = new int[2];
		List<String> p = intermunicipal(PLANOS, conta);
		Map<String, Integer> familias = new TreeMap<>();
		for (Avioes.Plano pl : PLANOS) {
			for (Avioes.Aviao a : pl.avioes()) {
				familias.merge(a.familia(), 1, Integer::sum);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as famílias nos %d aeroportos %s; as seções com a hélice %d, sem ela %d%n", PLANOS.size(), familias, conta[0],
				conta[1]);
		semProblemas("o intermunicipal nas cenas", p);
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			assertTrue(familias.containsKey(f.id()), "nenhum " + f.id() + " nos aeroportos sintéticos: " + familias);
		}
		// a prova: o mesmo plano com a hélice tirada de toda seção (a Montagem sozinha, sem o acabamento do intermunicipal) reprova
		List<Avioes.Plano> semHelice = new ArrayList<>();
		for (Avioes.Plano pl : PLANOS) {
			List<Avioes.Secao> ss = new ArrayList<>();
			for (Avioes.Secao s : pl.secoes()) {
				Carro c = s.carro();
				int sem = c.extras() & ~c.tipo().bit("helice");
				ss.add(new Avioes.Secao(new Carro(c.tipo(), c.x(), c.z(), c.chao(), c.rumo(), c.inclinacao(), c.rolagem(), c.apoio(), c.cor(), c.cor2(),
						c.ferrugem(), c.vidro(), c.rodas(), c.portaAberta(), c.portaFaltando(), c.amassado(), sem, c.fila(), c.semente()), s.ordem(),
						s.centro(), s.celulas(), s.chunks(), s.aviao()));
			}
			semHelice.add(com(pl, ss, pl.pecas(), pl.avioes()));
		}
		assertFalse(intermunicipal(semHelice, new int[2]).isEmpty(), "a prova da hélice");
	}

	/**
	 * Os 3 APOIOS DAS RODAS de toda família e o CONTRATO DA POSE (a integração do M4A2, 08/10/2026: a bequilha do teco-teco tem a roda da
	 * frente atrás, a 16,4 px do chão, e as cenas pegavam 2 apoios): toda família registrada dá os 3 (FamiliaDeAviao.apoiosDeRodas) e a
	 * pose de rodas os encosta no chão plano; a pose com 2 apoios, ou com um apoio entre os ausentes, é recusada com o erro dito (não um
	 * índice fora da lista no meio da conta).
	 */
	@Test
	void osApoiosDasRodasDeTodaFamiliaEOContratoDaPose() {
		List<String> p = new ArrayList<>();
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			for (int n : f.comprimentos()) {
				List<String> rodas = CenasDosAvioes.apoiosDasRodas(f, n);
				if (rodas.size() != 3) {
					p.add(f.id() + " " + n + ": os apoios das rodas " + rodas);
					continue;
				}
				PoseNosApoios.Resultado r = PoseNosApoios.resolver(f, n, rodas, null, (x, z) -> 64, 0, 0, 0, PoseNosApoios.Faixa.PARADO);
				if (r == null || r.vao() > 0.01) {
					p.add(f.id() + " " + n + ": a pose de rodas " + (r == null ? "nula" : "com o vão " + r.vao()));
				}
				boolean bequilha = f.deBequilha(n);
				if (bequilha != (Intermunicipais.TECO_TECO.equals(f.id()) && n == Intermunicipais.BEQUILHA)) {
					p.add(f.id() + " " + n + ": de bequilha " + bequilha);
				}
			}
		}
		assertEquals(List.of(), p);
		FamiliaDeAviao tt = FamiliasDeAviao.porId(Intermunicipais.TECO_TECO);
		IllegalArgumentException dois = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
				() -> PoseNosApoios.resolver(tt, Intermunicipais.BEQUILHA, List.of("principal_e", "principal_d"), null, (x, z) -> 64, 0, 0, 0,
						PoseNosApoios.Faixa.PARADO));
		assertTrue(dois.getMessage().contains("3 apoios"), dois.getMessage());
		org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> PoseNosApoios.resolver(tt, 1,
				List.of("radome", "principal_e", "principal_d"), List.of("radome"), null, List.of(), (x, z) -> 64, 0, 0, 0, PoseNosApoios.Faixa.PARADO));
		// a prova: a regra de antes (os apoios com o y no chão) dá 2 na bequilha
		long noChao = tt.apoios(Intermunicipais.BEQUILHA).stream().filter(a -> a.y() < 0.5).count();
		assertEquals(2, noChao, "a prova dos apoios das rodas: a regra de antes na bequilha");
	}

	// ================================================================================= a revisão da integração do M4A2

	/**
	 * O piso do que cabe de cada família e comprimento no D0, na pista dos aeroportos sintéticos (o chão plano e firme). Medido em
	 * 09/10/2026 com a correção do pneu murcho: todas em 40 de 40; sem ela, o turbo-hélice e a bequilha com a escada ou a polaina e o
	 * pneu murcho nunca cabiam (os dois ~75%).
	 */
	static final double PISO_DO_D0 = 0.9;

	/**
	 * O D0 de uma família e comprimento na pista dos aeroportos sintéticos, em 'vezes' sementes: {postos, tentados, com o pneu murcho}.
	 * 'forcarMurcho': o pneu murcho em todos (a regra de antes da revisão: o murcho sem olhar o que desce abaixo do aro).
	 */
	static int[] noD0(FamiliaDeAviao f, int n, int vezes, boolean forcarMurcho) {
		int[] c = new int[3];
		for (int s = 0; s < vezes; s++) {
			PlantaDoAeroporto pa = PLANTAS.get(s % PLANTAS.size());
			int i = lugar(pa, Onde.PISTA);
			if (i < 0) {
				continue;
			}
			PlantaDoAeroporto.Lugar l = pa.lugaresDeAviao().get(i);
			Avioes.Mesa m = new Avioes.Mesa(pa, MUNDO, volumes(pa));
			CenasDosAvioes.Ficha fi = CenasDosAvioes.ficha(m, f, n, false, 7_000L + s, 0, false, Avioes.Cena.PISTA, i);
			if (forcarMurcho) {
				fi.rodas = 1;
			}
			c[1]++;
			c[2] += fi.rodas == 1 ? 1 : 0;
			c[0] += CenasDosAvioes.porNoLugar(m, fi, l.x(), l.z(), (float) l.rumo(), null, false) ? 1 : 0;
		}
		return c;
	}

	/**
	 * O PNEU MURCHO NÃO DEIXA NENHUMA FAMÍLIA DE FORA (a revisão da integração do M4A2, 09/10/2026): o murcho desce o avião 1,5 px, e o
	 * que a ficha liga abaixo do aro (a escada do turbo-hélice, a polaina da bequilha) entrava no chão: o avião nunca cabia, e a posição e a
	 * taxiway punham o jato_medio no lugar dele sem avisar. Toda família e comprimento, no D0 na pista, cabe em PISO_DO_D0 das sementes, e
	 * o murcho continua saindo em toda família (a regra não o apaga).
	 */
	@Test
	void oPneuMurchoNaoDeixaNenhumaFamiliaDeFora() {
		List<String> p = new ArrayList<>();
		StringBuilder medida = new StringBuilder();
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			for (int n : f.comprimentos()) {
				int[] c = noD0(f, n, 40, false);
				medida.append(String.format(Locale.ROOT, "%s %d: %d de %d (%d murchos); ", f.id(), n, c[0], c[1], c[2]));
				if (c[1] == 0 || c[0] < PISO_DO_D0 * c[1]) {
					p.add(f.id() + " de " + n + ": cabe " + c[0] + " de " + c[1]);
				}
				if (c[2] == 0) {
					p.add(f.id() + " de " + n + ": nenhum pneu murcho em " + c[1]);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o D0 de cada família na pista (o piso %.0f%%): %s%n", PISO_DO_D0 * 100, medida);
		semProblemas("o D0 de cada família", p);
		// a prova: o murcho em todos (a regra de antes) deixa de fora o turbo-hélice com a escada e a bequilha com a polaina
		FamiliaDeAviao tr = FamiliasDeAviao.porId(Intermunicipais.TURBOELICE);
		FamiliaDeAviao tt = FamiliasDeAviao.porId(Intermunicipais.TECO_TECO);
		for (int[] c : new int[][] {noD0(tr, tr.comprimentos().get(0), 40, true), noD0(tt, Intermunicipais.BEQUILHA, 40, true)}) {
			assertTrue(c[0] < PISO_DO_D0 * c[1], "a prova do pneu murcho: cabe " + c[0] + " de " + c[1]);
		}
	}

	/** Um avião posto numa posição do pátio (a mesa e se coube). */
	record NaPosicao(Avioes.Mesa m, boolean posto) {
	}

	/**
	 * Põe UM avião D0 na primeira posição do pátio, como o Avioes.posicoes (o nariz na parada), com a ficha ajustada ('ajuste') e, antes,
	 * o que já está na mesa ('antes', ou null).
	 */
	static NaPosicao naPosicao(PlantaDoAeroporto pa, FamiliaDeAviao f, int n, long semente, java.util.function.Consumer<CenasDosAvioes.Ficha> ajuste,
			java.util.function.Consumer<Avioes.Mesa> antes) {
		int i = lugar(pa, Onde.POSICAO);
		Avioes.Mesa m = new Avioes.Mesa(pa, MUNDO, volumes(pa));
		if (i < 0) {
			return new NaPosicao(m, false);
		}
		if (antes != null) {
			antes.accept(m);
		}
		PlantaDoAeroporto.Lugar l = pa.lugaresDeAviao().get(i);
		CenasDosAvioes.Ficha fi = CenasDosAvioes.ficha(m, f, n, false, semente, 0, false, Avioes.Cena.POSICAO, i);
		ajuste.accept(fi);
		double[] fr = Trens.frente(l.rumo());
		double ate = pa.paradaDoNariz(l) + CenasDosAvioes.pontaDoNariz(f, n) / 16.0;
		return new NaPosicao(m, CenasDosAvioes.porNoLugar(m, fi, l.x() + fr[0] * ate, l.z() + fr[1] * ate, (float) l.rumo(), null, true));
	}

	/** A seção do plano com a caixa livre (o escorregador ou a escada embutida), ou null. */
	static Carro comCaixaLivre(Avioes.Plano pl) {
		for (Avioes.Secao s : pl.secoes()) {
			if (CenasDosAvioes.semCaixa(s.carro()) != null) {
				return s.carro();
			}
		}
		return null;
	}

	/** Um ponto da caixa livre a 3/4 do casco para fora ({x, z}: longe da seção, ainda dentro da caixa). */
	static double[] longeDoCasco(Carro c, CaixaAlta livre) {
		Trens.Caixa k = livre.caixa();
		double[] r = Trens.direita(new double[] {k.fx(), k.fz()});
		double lado = Math.signum((k.x() - c.x()) * r[0] + (k.z() - c.z()) * r[1]);
		return new double[] {k.x() + r[0] * lado * k.meia() * 0.5, k.z() + r[1] * lado * k.meia() * 0.5};
	}

	/**
	 * A CAIXA LIVRE PELO CÓDIGO DE PRODUÇÃO (a revisão da integração do M4A2, 09/10/2026: as provas de antes só mostravam que o detector do
	 * teste funciona; sem a caixa livre no lote e nas caixasDasPosicoes, os testes passavam igual). O jato médio parado numa posição com
	 * o escorregador, e o jato regional com a escada embutida: (a) a peça pedida (CenasDosAvioes.peca) no pé deles é recusada (a caixa
	 * livre foi à mesa pelo Lote.semCaixa e pelo Avioes.por); (b) o veículo do pátio ali encosta (NoAeroporto.encostaNosAvioes, nas
	 * caixasDasPosicoes); (c) com uma caixa já na mesa no pé deles, o escorregador não desce ("escorregador_encosta": o avião fica de
	 * fora) e a escada fica recolhida (Avioes.livreEncosta). As provas: sem a caixa livre, a peça cabe e o veículo não encosta; com a caixa
	 * longe, o avião entra com o escorregador e a escada.
	 */
	@Test
	void aCaixaLivreRecusaAPecaOVeiculoEOQueJaEstaNaMesa() {
		FamiliaDeAviao jm = FamiliasDeAviao.porId(Avioes.RESERVA);
		FamiliaDeAviao jr = FamiliasDeAviao.porId(FamiliasNacionais.JATO_REGIONAL);
		java.util.function.Consumer<CenasDosAvioes.Ficha> comEscorregador = fi -> {
			fi.portaAberta = true;
			fi.escorregador = true;
			fi.portaCaida = false;
			fi.tanque = false;
			fi.rodas = 0;
		};
		java.util.function.Consumer<CenasDosAvioes.Ficha> comAPortaAberta = fi -> {
			fi.portaAberta = true;
			fi.escorregador = false;
			fi.portaCaida = false;
			fi.tanque = false;
			fi.rodas = 0;
		};
		for (boolean escada : new boolean[] {false, true}) {
			FamiliaDeAviao f = escada ? jr : jm;
			int n = f.comprimentos().get(0);
			java.util.function.Consumer<CenasDosAvioes.Ficha> ajuste = escada ? comAPortaAberta : comEscorregador;
			String nome = escada ? "a escada embutida" : "o escorregador";
			// o primeiro avião que coube com o acessório
			PlantaDoAeroporto pa = null;
			long semente = 0;
			NaPosicao np = null;
			for (int s = 0; s < 200 && pa == null; s++) {
				PlantaDoAeroporto q = PLANTAS.get(s % PLANTAS.size());
				NaPosicao t = naPosicao(q, f, n, 31_000L + s, ajuste, null);
				if (t.posto() && comCaixaLivre(Avioes.plano(t.m(), 0, Map.of())) != null) {
					pa = q;
					semente = 31_000L + s;
					np = t;
				}
			}
			assertNotNull(pa, nome + ": nenhum avião coube numa posição com ele");
			Avioes.Plano pl = Avioes.plano(np.m(), 0, Map.of());
			Carro c = comCaixaLivre(pl);
			CaixaAlta livre = CenasDosAvioes.semCaixa(c);
			assertEquals(escada, (c.extras() & c.tipo().bit(FamiliasNacionais.ACESSORIO_DA_ESCADA)) != 0, nome + ": o acessório do avião posto");
			double[] q = longeDoCasco(c, livre);
			double chao = pa.altura() + 1;
			// (a) a peça
			Avioes.Mesa m = np.m();
			assertFalse(CenasDosAvioes.peca(m, new Avioes.Lote(m.chao), TipoDeCarro.PECA_RODA, q[0], q[1], 0, 0, 0, 0, 0x808080, 1, 1L, Contexto.PATIO,
					Double.NaN), nome + ": a peça no pé dele coube");
			// (b) o veículo do pátio
			Carro v = NoAeroporto.veiculo(TipoDeCarro.PALETEIRA, 1, q[0], q[1], chao, 0, 0, 0);
			Trens.Caixa kv = NoAeroporto.caixa(v, Mecanismo.REPOUSO);
			assertTrue(NoAeroporto.encostaNosAvioes(pl.caixasDasPosicoes(), kv, v, Mecanismo.REPOUSO, NoAeroporto.FOLGA), nome + ": o veículo no pé dele");
			// as provas de (a) e (b): sem a caixa livre, a peça cabe e o veículo não encosta
			assertTrue(m.caixas.remove(livre), nome + ": a caixa livre não estava na mesa");
			assertTrue(CenasDosAvioes.peca(m, new Avioes.Lote(m.chao), TipoDeCarro.PECA_RODA, q[0], q[1], 0, 0, 0, 0, 0x808080, 1, 1L, Contexto.PATIO,
					Double.NaN), nome + ": a prova da peça (sem a caixa livre, ela cabe)");
			List<CaixaAlta> semLivre = new ArrayList<>(pl.caixasDasPosicoes());
			assertTrue(semLivre.remove(livre), nome + ": a caixa livre não estava nas caixasDasPosicoes");
			assertFalse(NoAeroporto.encostaNosAvioes(semLivre, kv, v, Mecanismo.REPOUSO, NoAeroporto.FOLGA), nome + ": a prova do veículo");
			// (c) com uma caixa pequena já na mesa no pé dele (a peça de um avião de antes)
			CaixaAlta obstaculo = new CaixaAlta(new Trens.Caixa(q[0], q[1], 1, 0, 0.1, 0.1), chao, chao + 0.3);
			NaPosicao com = naPosicao(pa, f, n, semente, ajuste, mm -> mm.caixas.add(obstaculo));
			if (escada) {
				assertTrue(com.posto(), nome + ": o avião não coube com a caixa no pé da escada " + com.m().recusas);
				Carro sem = comCaixaLivre(Avioes.plano(com.m(), 0, Map.of()));
				assertTrue(sem == null, nome + ": a escada desceu sobre a caixa");
			} else {
				assertFalse(com.posto(), nome + ": o escorregador desceu sobre a caixa");
				assertTrue(com.m().recusas.containsKey("escorregador_encosta"), nome + ": o motivo " + com.m().recusas);
			}
			// a prova de (c): a caixa longe (100 blocos) não muda nada
			CaixaAlta longe = new CaixaAlta(new Trens.Caixa(q[0] + 100, q[1], 1, 0, 0.1, 0.1), chao, chao + 0.3);
			NaPosicao semObstaculo = naPosicao(pa, f, n, semente, ajuste, mm -> mm.caixas.add(longe));
			assertTrue(semObstaculo.posto() && comCaixaLivre(Avioes.plano(semObstaculo.m(), 0, Map.of())) != null, nome + ": a prova da caixa no pé");
			System.out.printf(Locale.ROOT, "[medida] %s pelo código de produção: %s n=%d semente %d; a peça e o veículo no pé dele recusados (sem a caixa "
					+ "livre, cabem); com uma caixa já no pé, %s%n", nome, f.id(), n, semente, escada ? "a escada fica recolhida" : "o avião fica de fora");
		}
	}

	/**
	 * A PORTA DA CENA É A DA FAMÍLIA (a revisão da integração do M4A2, 09/10/2026: a porta 1E das cenas era sempre a do nariz; no
	 * turbo-hélice a soleira é a de trás, na cauda, e a porta caída ia ao pé dela com a do nariz, a de carga, faltando; às vezes com o
	 * escorregador, que o turbo-hélice não tem): a parte da porta (CenasDosAvioes.parteDaPorta) de cada família passa pela soleira e tem a
	 * porta do lado dela no desenho; toda porta aberta ou faltando dos planos é a da parte da porta, no lado dela; o turbo-hélice não abre
	 * nem derruba a porta da cena (a de trás é a da escada: as variações); e a porta caída do jato fica ao pé da soleira, com a parte da
	 * porta sem ela, e o escorregador só na família que o tem.
	 */
	@Test
	void aPortaDaCenaEADaFamilia() throws java.io.IOException {
		List<String> p = new ArrayList<>();
		Map<String, String> partes = new TreeMap<>();
		Map<String, int[]> portas = new HashMap<>();
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			for (int n : f.comprimentos()) {
				List<Montagem.Parte> ps = Montagem.partes(f, n, false, 1);
				Montagem.Parte d = CenasDosAvioes.parteDaPorta(f, n, ps);
				if (d == null) {
					p.add(f.id() + " " + n + ": sem a parte da porta");
					continue;
				}
				int lado = CenasDosAvioes.ladoDaPorta(f, n, d);
				portas.put(f.id() + "/" + n, new int[] {d.ordem(), lado});
				partes.put(f.id() + " " + n, d.secao().papel() + " (" + d.tipo() + ", lado " + lado + ")");
				if (Math.abs(f.porta(n)[2] - d.secao().z()) > d.tipo().comprimento / 2.0) {
					p.add(f.id() + " " + n + ": a soleira fora da parte da porta " + d.tipo());
				}
				String grupo = lado == 0 ? "porta_esquerda" : "porta_direita";
				if (DesenhoDoModelo.cubos(d.tipo()).stream().noneMatch(k -> k.em(grupo))) {
					p.add(f.id() + " " + n + ": " + d.tipo() + " sem a " + grupo);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a parte da porta de cada família: %s%n", partes);
		FamiliaDeAviao tr = FamiliasDeAviao.porId(Intermunicipais.TURBOELICE);
		for (int n : tr.comprimentos()) {
			assertEquals(Papel.CAUDA, CenasDosAvioes.parteDaPorta(tr, n, Montagem.partes(tr, n, false, 1)).secao().papel(), "a porta do turbo-hélice");
		}
		// toda porta aberta ou faltando dos planos é a da parte da porta da família, no lado dela
		int[] abertas = new int[1];
		for (Avioes.Plano pl : PLANOS) {
			p.addAll(portasForaDaParte(pl, portas, abertas));
		}
		// o turbo-hélice: a cena nunca abre nem derruba a porta (as fichas das posições, D0 e D1)
		Avioes.Mesa m0 = new Avioes.Mesa(PLANTAS.get(0), MUNDO, volumes(PLANTAS.get(0)));
		int deCena = 0;
		for (int s = 0; s < 300; s++) {
			CenasDosAvioes.Ficha fi = CenasDosAvioes.ficha(m0, tr, tr.comprimentos().get(s % 2), false, 50_000L + s, s % 2, false, Avioes.Cena.POSICAO, 0);
			deCena += fi.portaAberta || fi.portaCaida || fi.escorregador ? 1 : 0;
		}
		if (deCena > 0) {
			p.add("o turbo-hélice: a cena abriu ou derrubou a porta em " + deCena + " de 300 fichas");
		}
		// a porta caída do jato (forçada, numa posição): a peça ao pé da soleira, a parte da porta sem ela, o escorregador só onde a família tem
		int caidas = 0;
		for (FamiliaDeAviao f : List.of(FamiliasDeAviao.porId(Avioes.RESERVA), FamiliasDeAviao.porId(FamiliasNacionais.JATO_REGIONAL))) {
			int n = f.comprimentos().get(0);
			for (int s = 0; s < 40; s++) {
				NaPosicao np = naPosicao(PLANTAS.get(s % PLANTAS.size()), f, n, 61_000L + s, fi -> {
					fi.portaCaida = true;
					fi.portaAberta = false;
					fi.escorregador = false;
					fi.tanque = false;
				}, null);
				if (!np.posto()) {
					continue;
				}
				Avioes.Plano pl = Avioes.plano(np.m(), 0, Map.of());
				Avioes.Aviao a = pl.avioes().get(0);
				int[] d = portas.get(f.id() + "/" + n);
				for (Avioes.Secao s2 : pl.secoes()) {
					if (s2.ordem() == d[0] && s2.carro().portaFaltando() != d[1]) {
						p.add(f.id() + ": a parte da porta com a porta " + s2.carro().portaFaltando() + " faltando");
					}
				}
				for (Avioes.PecaSolta q : pl.pecas()) {
					if (q.carro().tipo() != TipoDeCarro.PECA_PORTA) {
						continue;
					}
					caidas++;
					double dist = Math.hypot(q.carro().x() - a.soleira()[0], q.carro().z() - a.soleira()[2]);
					if (dist > 4) {
						p.add(f.id() + ": a porta caída a " + dist + " blocos da soleira");
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as portas abertas ou faltando dos %d aeroportos: %d, todas na parte da porta; o turbo-hélice sem a "
				+ "porta da cena em 300 fichas; %d portas caídas dos jatos ao pé da soleira%n", PLANOS.size(), abertas[0], caidas);
		assertTrue(abertas[0] > 0, "nenhuma porta aberta ou faltando nos aeroportos sintéticos");
		assertTrue(caidas > 10, "poucas portas caídas: " + caidas);
		semProblemas("a porta da cena", p);
		// as provas: a regra de antes (a porta do nariz) põe a soleira do turbo-hélice fora da parte (a conferência da soleira reprova); a
		// porta faltando no nariz de um turbo-hélice (como antes) reprova a conferência dos planos
		for (int n : tr.comprimentos()) {
			Montagem.Parte nariz = Montagem.partes(tr, n, false, 1).stream().filter(x -> x.secao().papel() == Papel.NARIZ).findFirst().orElseThrow();
			assertTrue(Math.abs(tr.porta(n)[2] - nariz.secao().z()) > nariz.tipo().comprimento / 2.0, "a prova da parte da porta do turbo-hélice");
		}
		boolean provada = false;
		for (Avioes.Plano pl : PLANOS) {
			for (int k = 0; k < pl.secoes().size() && !provada; k++) {
				Avioes.Secao s = pl.secoes().get(k);
				Carro c = s.carro();
				if (!Intermunicipais.TURBOELICE.equals(pl.avioes().get(s.aviao()).familia()) || c.tipo() != TipoDeCarro.AVIAO_TR_NARIZ) {
					continue;
				}
				List<Avioes.Secao> ss = new ArrayList<>(pl.secoes());
				ss.set(k, new Avioes.Secao(new Carro(c.tipo(), c.x(), c.z(), c.chao(), c.rumo(), c.inclinacao(), c.rolagem(), c.apoio(), c.cor(), c.cor2(),
						c.ferrugem(), c.vidro(), c.rodas(), -1, 0, c.amassado(), c.extras(), c.fila(), c.semente()), s.ordem(), s.centro(), s.celulas(),
						s.chunks(), s.aviao()));
				assertFalse(portasForaDaParte(com(pl, ss, pl.pecas(), pl.avioes()), portas, new int[1]).isEmpty(), "a prova das portas dos planos");
				provada = true;
			}
		}
		assertTrue(provada, "a prova: nenhum turbo-hélice nos aeroportos sintéticos");
	}

	/**
	 * As portas abertas ou faltando do plano fora da parte da porta da família ('portas': {a ordem da parte, o lado} por "família/n"),
	 * ou no outro lado; 'conta' soma as portas vistas.
	 */
	static List<String> portasForaDaParte(Avioes.Plano pl, Map<String, int[]> portas, int[] conta) {
		List<String> p = new ArrayList<>();
		Map<TipoDeCarro, Papel> papeis = papeis();
		for (Avioes.Secao s : pl.secoes()) {
			Carro c = s.carro();
			if (c.portaAberta() < 0 && c.portaFaltando() < 0) {
				continue;
			}
			Avioes.Aviao a = pl.avioes().get(s.aviao());
			int[] d = portas.get(a.familia() + "/" + a.toneis());
			int porta = c.portaAberta() >= 0 ? c.portaAberta() : c.portaFaltando();
			conta[0]++;
			if (d == null || s.ordem() != d[0] || porta != d[1]) {
				p.add(a.familia() + " " + a.toneis() + " (" + a.cena() + " D" + a.grau() + "): a porta " + porta + " aberta ou faltando em "
						+ papeis.get(c.tipo()) + " " + c.tipo());
			}
		}
		return p;
	}

	// ============================================================================================== as contagens e o custo

	@Test
	void asContagensEOCusto() {
		// a crítica, 16: as contagens de novo (os blocos-mestre: um por seção e um por peça), por classe
		Map<String, int[]> porClasse = new TreeMap<>();
		Map<String, Integer> porCena = new TreeMap<>();
		Map<String, Integer> porGrau = new TreeMap<>();
		Map<String, Integer> pecas = new TreeMap<>();
		Map<String, Integer> recusas = new TreeMap<>();
		Map<String, Double> tempos = new TreeMap<>();
		int fogos = 0;
		for (Avioes.Plano pl : PLANOS) {
			int[] c = porClasse.computeIfAbsent(pl.planta().sitio().classe().name().toLowerCase(Locale.ROOT), k -> new int[5]);
			c[0]++;
			c[1] += pl.avioes().size();
			c[2] += pl.secoes().size() + pl.pecas().size();
			c[3] += pl.miudos().size();
			c[4] += pl.pecas().size();
			for (Avioes.Aviao a : pl.avioes()) {
				porCena.merge(a.cena().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				porGrau.merge("D" + a.grau() + (a.fogo() ? "_fogo" : ""), 1, Integer::sum);
			}
			for (Avioes.PecaSolta q : pl.pecas()) {
				pecas.merge(q.carro().tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			pl.recusas().forEach((k, v) -> recusas.merge(k, v, Integer::sum));
			pl.tempos().forEach((k, v) -> tempos.merge(k, v / PLANOS.size(), Double::sum));
			fogos += pl.fogos().size();
		}
		for (Map.Entry<String, int[]> e : porClasse.entrySet()) {
			int[] c = e.getValue();
			System.out.printf(Locale.ROOT, "[medida] %s: %d aeroportos, %.1f aviões, %.0f blocos-mestre (seções e peças; %.0f peças) e %.0f miúdos por aeroporto%n",
					e.getKey(), c[0], c[1] / (double) c[0], c[2] / (double) c[0], c[4] / (double) c[0], c[3] / (double) c[0]);
		}
		System.out.printf(Locale.ROOT, "[medida] os aviões por cena %s, por grau %s; as peças %s; %d fogos; as recusas %s%n", porCena, porGrau, pecas, fogos,
				recusas);
		// o custo: a conta inteira de novo, quente (os modelos lidos, o JIT), nos 20 primeiros
		List<Double> ms = new ArrayList<>();
		for (int i = 0; i < Math.min(20, PLANTAS.size()); i++) {
			PlantaDoAeroporto p = PLANTAS.get(i);
			ms.add(Avioes.calcular(p, MUNDO, volumes(p), false).ms());
		}
		Collections.sort(ms);
		double media = ms.stream().mapToDouble(Double::doubleValue).average().orElse(0);
		System.out.printf(Locale.ROOT, "[medida] o custo (quente, %d aeroportos): a média %.1f ms, a mediana %.1f, o p90 %.1f, o pior %.1f; por fase %s; "
				+ "o @BeforeAll (a planta e a conta, frio) %.1f s%n", ms.size(), media, ms.get(ms.size() / 2), ms.get(ms.size() * 9 / 10), ms.get(ms.size() - 1),
				tempos, segundos);
		assertTrue(media < CUSTO_MAXIMO_MS, "a conta dos aviões custa demais: " + media + " ms por aeroporto (o teto " + CUSTO_MAXIMO_MS + ")");
		assertTrue(porCena.size() >= 5, "poucas cenas: " + porCena);
	}

	// ============================================================================================== as provas

	@Test
	void asProvas() {
		// cada conferência reprova com o dado estragado
		Avioes.Plano pl = null;
		for (Avioes.Plano q : PLANOS) {
			if (q.secoes().size() > 10 && q.pecas().size() > 2 && !q.fogos().isEmpty()) {
				pl = q;
				break;
			}
		}
		assertNotNull(pl, "um plano com seções, peças e fogo");
		final Avioes.Plano base = pl;
		ChaoDosAvioes chao = new ChaoDosAvioes(base.planta());
		Avioes.Secao s0 = base.secoes().get(0);
		Avioes.PecaSolta p0 = base.pecas().get(0);
		// a célula em dois donos: a peça com uma célula da seção
		Set<Long> com = new HashSet<>(p0.celulas());
		com.add(s0.celulas().iterator().next());
		assertFalse(celulas(trocarPeca(base, 0, new Avioes.PecaSolta(p0.carro(), com, p0.chunks(), p0.aviao()))).isEmpty(), "a prova do dono");
		// sem o bloco do meio: a seção sem as células da coluna do meio
		Set<Long> sem = new HashSet<>(s0.celulas());
		sem.removeIf(k -> BlockPos.getX(k) == s0.carro().mestreX() && BlockPos.getZ(k) == s0.carro().mestreZ());
		List<Avioes.Secao> ss = new ArrayList<>(base.secoes());
		ss.set(0, new Avioes.Secao(s0.carro(), s0.ordem(), s0.centro(), sem, s0.chunks(), s0.aviao()));
		assertFalse(celulas(com(base, ss, base.pecas(), base.avioes())).isEmpty(), "a prova do bloco do meio");
		// a peça fina sem célula: a porta (6 px) com o chão no meio de um bloco
		Carro porta = new Carro(TipoDeCarro.PECA_PORTA, 0.5, 0.5, 64.6, 0, 0, 0, Postura.Apoio.CHAO, 0, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1);
		Set<Long> colunasDaPorta = new HashSet<>();
		for (Pegada.Celula c : Pegada.celulas(porta)) {
			colunasDaPorta.add(coluna(c.x(), c.z()));
		}
		assertFalse(listras("prova", porta, colunasDaPorta).isEmpty(), "a prova da peça fina");
		// encosta: a mesma peça de novo, meio bloco ao lado (sem células)
		Carro ao = p0.carro().comLugar(p0.carro().x() + 0.5, p0.carro().z(), p0.carro().chao());
		List<Avioes.PecaSolta> ps = new ArrayList<>(base.pecas());
		ps.add(new Avioes.PecaSolta(ao, Set.of(), p0.chunks(), p0.aviao()));
		assertFalse(encostos(com(base, base.secoes(), ps, base.avioes())).isEmpty(), "a prova do encosto");
		// no lote: a peça no meio de um prédio
		Predio q = base.planta().predios().get(0);
		Carro noLote = p0.carro().comLugar((q.x0() + q.x1()) / 2.0, (q.z0() + q.z1()) / 2.0, p0.carro().chao());
		Set<Long> cels = new HashSet<>();
		for (Pegada.Celula c : Pegada.celulas(noLote)) {
			cels.add(Montagem.chave(c.x(), c.y(), c.z()));
		}
		assertFalse(colunas(trocarPeca(base, 0, new Avioes.PecaSolta(noLote, cels, p0.chunks(), p0.aviao()))).isEmpty(), "a prova do lote");
		// flutua e entra no chão: a peça um bloco acima e um abaixo
		for (double dy : new double[] {1, -1}) {
			Carro c = p0.carro().comChao(p0.carro().chao() + dy);
			Avioes.Plano pl2 = trocarPeca(base, 0, new Avioes.PecaSolta(c, p0.celulas(), p0.chunks(), p0.aviao()));
			assertFalse(noChao(pl2, chao::firme, new ArrayList<>()).isEmpty(), "a prova do chão (" + dy + ")");
		}
		// o chão mole: tudo mole
		assertFalse(noChao(base, (x, z) -> false, new ArrayList<>()).isEmpty(), "a prova do chão firme");
		// o apoio longe do chão
		Avioes.Aviao deRodas = null;
		for (Avioes.Plano q2 : PLANOS) {
			for (Avioes.Aviao v : q2.avioes()) {
				if (!v.apoios().isEmpty() && deRodas == null) {
					deRodas = v;
					List<double[]> longe = new ArrayList<>();
					for (double[] ap : v.apoios()) {
						longe.add(new double[] {ap[0], ap[1] + 0.2, ap[2], ap[3] + 0.2});
					}
					List<Avioes.Aviao> as = new ArrayList<>(q2.avioes());
					as.set(v.indice(), new Avioes.Aviao(v.indice(), v.cena(), v.lugar(), v.familia(), v.toneis(), v.grau(), v.fogo(), v.jeito(), v.esquema(),
							v.ferrugem(), v.centro(), v.rumo(), v.soleira(), v.portaAberta(), v.fora(), v.chaoDaPorta(), longe, v.secoes(), v.pecas()));
					assertFalse(apoios(com(q2, q2.secoes(), q2.pecas(), as)).isEmpty(), "a prova do apoio");
				}
			}
		}
		assertNotNull(deRodas, "um avião de rodas");
		// o fogo num lote
		Avioes.Fogo f = base.fogos().get(0);
		List<int[]> queimadas = new ArrayList<>(queimadas(base, f));
		queimadas.add(new int[] {(q.x0() + q.x1()) / 2, base.planta().altura(), (q.z0() + q.z1()) / 2, 1});
		assertFalse(fogo(base, f, queimadas, desgaste).isEmpty(), "a prova do fogo");
		// a chance fora da faixa
		assertNotNull(chance("prova", 60, 30, 21), "a prova da chance");
		// o avião repetido: o mesmo avião duas vezes
		Avioes.Aviao a0 = base.avioes().get(0);
		List<Avioes.Secao> dobro = new ArrayList<>(base.secoes());
		List<Avioes.Aviao> dois = new ArrayList<>(base.avioes());
		int novo = dois.size();
		for (Avioes.Secao s : base.secoes()) {
			if (s.aviao() == a0.indice()) {
				dobro.add(new Avioes.Secao(s.carro(), s.ordem(), s.centro(), s.celulas(), s.chunks(), novo));
			}
		}
		List<Avioes.PecaSolta> pecasDobro = new ArrayList<>(base.pecas());
		for (Avioes.PecaSolta s : base.pecas()) {
			if (s.aviao() == a0.indice()) {
				pecasDobro.add(new Avioes.PecaSolta(s.carro(), s.celulas(), s.chunks(), novo));
			}
		}
		dois.add(new Avioes.Aviao(novo, a0.cena(), a0.lugar(), a0.familia(), a0.toneis(), a0.grau(), a0.fogo(), a0.jeito(), a0.esquema(), a0.ferrugem(),
				a0.centro(), a0.rumo(), a0.soleira(), a0.portaAberta(), a0.fora(), a0.chaoDaPorta(), a0.apoios(), a0.secoes(), a0.pecas()));
		assertFalse(repetidos(com(base, dobro, pecasDobro, dois)).isEmpty(), "a prova do repetido");
		// ---- as provas da revisão de 08/10/2026
		// a LISTRA na seção: a porta fina (a do meio de um bloco) como uma seção de um grupo só dela
		List<Avioes.Secao> comListra = new ArrayList<>(base.secoes());
		Set<Long> celsDaPorta = new HashSet<>();
		for (Pegada.Celula c : Pegada.celulas(porta)) {
			celsDaPorta.add(Montagem.chave(c.x(), c.y(), c.z()));
		}
		comListra.add(new Avioes.Secao(porta, 0, new double[] {porta.x(), porta.chao(), porta.z()}, celsDaPorta, Set.of(), s0.aviao()));
		assertTrue(celulas(com(base, comListra, base.pecas(), base.avioes())).stream().anyMatch(t -> t.contains("no grupo dele") && t.contains("corta a colisão")),
				"a prova da listra na seção");
		// a CERCA: a peça numa coluna da cerca (a primeira com poste ou alambrado, na borda do retângulo dela)
		PlantaDoAeroporto pa = base.planta();
		int[] k = pa.sitio().cerca();
		int[] naCerca = null;
		for (int x = k[0]; x <= k[2] && naCerca == null; x++) {
			PlantaDoAeroporto.Cerca ce = pa.cerca(x, k[1]);
			naCerca = ce != null && Math.max(ce.poste(), ce.painel()) > 0 ? new int[] {x, k[1]} : null;
		}
		assertNotNull(naCerca, "uma coluna da cerca");
		Carro naCercaC = p0.carro().comLugar(naCerca[0] + 0.5, naCerca[1] + 0.5, pa.altura() + 1);
		Set<Long> celsNaCerca = new HashSet<>();
		for (Pegada.Celula c : Pegada.celulas(naCercaC)) {
			celsNaCerca.add(Montagem.chave(c.x(), c.y(), c.z()));
		}
		assertFalse(cerca(trocarPeca(base, 0, new Avioes.PecaSolta(naCercaC, celsNaCerca, p0.chunks(), p0.aviao()))).isEmpty(), "a prova da cerca");
		// o CHÃO DO HANGAR: o avião do hangar contra o chão do lote um bloco acima (o piso + 2) reprova
		boolean hangarProvado = false;
		for (Avioes.Plano q2 : PLANOS) {
			if (hangarProvado || q2.avioes().stream().noneMatch(v -> v.cena() == Avioes.Cena.HANGAR)) {
				continue;
			}
			Altura real = alturaReal(q2.planta());
			ChaoDosAvioes ch2 = new ChaoDosAvioes(q2.planta());
			Altura acima = (x, z) -> real.em(x, z) + (ch2.emLote(x, z) ? 1 : 0);
			assertTrue(noChao(q2, ch2::firme, real, new ArrayList<>()).isEmpty(), "o plano com o hangar passa com o chão de verdade");
			assertFalse(noChao(q2, ch2::firme, acima, new ArrayList<>()).isEmpty(), "a prova do chão do hangar");
			hangarProvado = true;
		}
		assertTrue(hangarProvado, "um avião no hangar");
		// o FOGO NO ACIDENTE: o tonel da asa levado 30 blocos para longe do centro do fogo da planta
		Map<TipoDeCarro, Papel> papeis = papeis();
		boolean acidenteProvado = false;
		for (Avioes.Plano q2 : PLANOS) {
			if (acidenteProvado || q2.planta().acidentes().stream().noneMatch(ac -> ac.raioDoFogo() > 0)
					|| q2.avioes().stream().noneMatch(v -> v.cena() == Avioes.Cena.ACIDENTE)) {
				continue;
			}
			assertTrue(noFogoDoAcidente(q2).isEmpty(), "o acidente passa");
			List<Avioes.Secao> longe = new ArrayList<>();
			for (Avioes.Secao s : q2.secoes()) {
				boolean asa = q2.avioes().get(s.aviao()).cena() == Avioes.Cena.ACIDENTE && papeis.get(s.carro().tipo()) == Papel.TONEL_ASA;
				longe.add(asa ? new Avioes.Secao(s.carro().comLugar(s.carro().x() + 30, s.carro().z(), s.carro().chao()), s.ordem(), s.centro(), s.celulas(),
						s.chunks(), s.aviao()) : s);
			}
			assertFalse(noFogoDoAcidente(com(q2, longe, q2.pecas(), q2.avioes())).isEmpty(), "a prova do fogo do acidente");
			acidenteProvado = true;
		}
		assertTrue(acidenteProvado, "um acidente com fogo e o avião dele");
		// a DUNA: uma coluna de duna (firme, fora dos lotes, das ruas e da fuligem) no círculo de um fogo, queimada de propósito
		boolean dunaProvada = false;
		for (Avioes.Plano q2 : PLANOS) {
			ChaoDosAvioes ch2 = new ChaoDosAvioes(q2.planta());
			for (Avioes.Fogo f2 : q2.fogos()) {
				int r2 = (int) Math.floor(f2.raio());
				for (int x = (int) Math.floor(f2.x()) - r2; x <= (int) Math.floor(f2.x()) + r2 && !dunaProvada && f2.hangar() == null; x++) {
					for (int z = (int) Math.floor(f2.z()) - r2; z <= (int) Math.floor(f2.z()) + r2 && !dunaProvada; z++) {
						int[] c = ch2.coluna(x, z);
						PlantaDoAeroporto.Superficie sf = q2.planta().dentro(x, z) ? q2.planta().superficie(x, z) : null;
						PlantaDoAeroporto.Marca mk = q2.planta().marca(x, z);
						if (Math.hypot(x + 0.5 - f2.x(), z + 0.5 - f2.z()) > f2.raio() || c == null || c[0] != c[1] || ch2.proibida(x, z, null, true)
								|| sf != null && sf.fuligem() || mk != null && mk.fuligem() || !naDuna(q2.planta(), desgaste, x, z)) {
							continue;
						}
						List<int[]> qd = new ArrayList<>(queimadas(q2, f2));
						qd.add(new int[] {x, c[1], z, sf != null && sf.pavimento() ? 1 : 0});
						assertTrue(fogo(q2, f2, qd, desgaste).stream().anyMatch(t -> t.contains("duna")), "a prova da duna");
						dunaProvada = true;
					}
				}
			}
		}
		assertTrue(dunaProvada, "uma coluna de duna no círculo de um fogo");
	}

	/** O plano com as seções, as peças e os aviões trocados (a prova). */
	static Avioes.Plano com(Avioes.Plano p, List<Avioes.Secao> secoes, List<Avioes.PecaSolta> pecas, List<Avioes.Aviao> avioes) {
		return new Avioes.Plano(p.planta(), avioes, secoes, pecas, p.miudos(), p.fogos(), p.celulas(), p.caixas(), p.recusas(), p.sorteados(), p.ms(), p.tempos());
	}

	/** O plano com a peça 'i' trocada (a prova). */
	static Avioes.Plano trocarPeca(Avioes.Plano p, int i, Avioes.PecaSolta nova) {
		List<Avioes.PecaSolta> ps = new ArrayList<>(p.pecas());
		ps.set(i, nova);
		return com(p, p.secoes(), ps, p.avioes());
	}

	// ============================================================================================== a prévia (não é teste)

	/**
	 * Exporta um avião de cada cena e jeito para a prévia em Python (build/avioes-cenas/*.json: as poses de cada seção e peça, os miúdos e o
	 * chão em volta). Só com a variável de ambiente DEVILSDEN_EXPORTAR_AVIOES (a prévia é do agente; o teste não precisa dela).
	 */
	@Test
	void exportar() throws java.io.IOException {
		Assumptions.assumeTrue(System.getenv("DEVILSDEN_EXPORTAR_AVIOES") != null, "a prévia só com DEVILSDEN_EXPORTAR_AVIOES");
		java.nio.file.Path pasta = java.nio.file.Path.of("build", "avioes-cenas");
		java.nio.file.Files.createDirectories(pasta);
		Set<String> vistos = new HashSet<>();
		for (Avioes.Plano p : PLANOS) {
			ChaoDosAvioes chao = new ChaoDosAvioes(p.planta());
			for (Avioes.Aviao a : p.avioes()) {
				String nome = a.cena() + "_D" + a.grau() + "_" + a.jeito() + (a.fogo() ? "_fogo" : "");
				if (!vistos.add(nome)) {
					continue;
				}
				StringBuilder s = new StringBuilder("{\"carros\": [");
				double x0 = Double.MAX_VALUE;
				double z0 = Double.MAX_VALUE;
				double x1 = -Double.MAX_VALUE;
				double z1 = -Double.MAX_VALUE;
				boolean primeiro = true;
				for (Obj o : objetos(p)) {
					if (o.aviao() != a.indice()) {
						continue;
					}
					Carro c = o.c();
					Postura.Matriz m = Postura.matriz(c);
					double[] org = m.noMundo(0, 0, 0);
					double[] ex = m.noMundo(1, 0, 0);
					double[] ey = m.noMundo(0, 1, 0);
					double[] ez = m.noMundo(0, 0, 1);
					StringBuilder formas = new StringBuilder();
					for (Amassado.Zona z : Amassado.Zona.values()) {
						formas.append(formas.length() == 0 ? "" : ",").append(Amassado.forma(c.amassado(), z));
					}
					StringBuilder extras = new StringBuilder();
					for (int k = 0; k < c.tipo().quantosExtras(); k++) {
						if ((c.extras() >> k & 1) != 0) {
							extras.append(extras.length() == 0 ? "" : ",").append("\"").append(c.tipo().extra(k)).append("\"");
						}
					}
					s.append(primeiro ? "" : ",").append(String.format(Locale.ROOT,
							"{\"tipo\": \"%s\", \"p\": [%.4f, %.4f, %.4f], \"R\": [[%.6f, %.6f, %.6f], [%.6f, %.6f, %.6f], [%.6f, %.6f, %.6f]], \"t\": [%.6f, %.6f, %.6f],"
									+ " \"formas\": [%s], \"extras\": [%s], \"rodas\": %d, \"vidro\": %d, \"cor\": %d, \"cor2\": %d, \"variante\": %d, \"ferrugem\": %d,"
									+ " \"falta\": %d, \"escala\": %d}",
							c.tipo().nome(), c.x(), c.chao(), c.z(), ex[0] - org[0], ey[0] - org[0], ez[0] - org[0], ex[1] - org[1], ey[1] - org[1], ez[1] - org[1],
							ex[2] - org[2], ey[2] - org[2], ez[2] - org[2], org[0], org[1], org[2], formas, extras, c.rodas(), c.vidro(), c.cor(), c.cor2(),
							TipoDeCarro.variantePintura2(c.extras()), c.ferrugem(), c.portaFaltando(), c.tipo().escala));
					primeiro = false;
					x0 = Math.min(x0, c.x());
					z0 = Math.min(z0, c.z());
					x1 = Math.max(x1, c.x());
					z1 = Math.max(z1, c.z());
				}
				s.append("], \"miudos\": [");
				primeiro = true;
				for (Avioes.Miudo mi : p.miudos()) {
					if (mi.aviao() == a.indice()) {
						s.append(primeiro ? "" : ",").append(String.format(Locale.ROOT, "[%d, %d, %d, %d]", mi.x(), mi.y(), mi.z(), mi.chapa() ? 1 : 0));
						primeiro = false;
					}
				}
				int gx0 = (int) Math.floor(x0) - 24;
				int gz0 = (int) Math.floor(z0) - 24;
				int gx1 = (int) Math.floor(x1) + 24;
				int gz1 = (int) Math.floor(z1) + 24;
				s.append(String.format(Locale.ROOT, "], \"chao\": {\"x0\": %d, \"z0\": %d, \"nx\": %d, \"nz\": %d, \"h\": [", gx0, gz0, gx1 - gx0 + 1, gz1 - gz0 + 1));
				primeiro = true;
				Set<Long> queimadas = new HashSet<>();
				for (Avioes.Fogo f : p.fogos()) {
					if (f.aviao() == a.indice()) {
						for (int[] q : Avioes.queimadas(p.planta(), chao, f, gx0, gz0, gx1, gz1)) {
							queimadas.add(coluna(q[0], q[2]));
						}
					}
				}
				for (int x = gx0; x <= gx1; x++) {
					for (int z = gz0; z <= gz1; z++) {
						int[] c = chao.coluna(x, z);
						PlantaDoAeroporto.Superficie sf = p.planta().dentro(x, z) ? p.planta().superficie(x, z) : null;
						PlantaDoAeroporto.Marca mk = p.planta().marca(x, z);
						int tipo = queimadas.contains(coluna(x, z)) || sf != null && sf.fuligem() || mk != null && mk.fuligem() ? 3
								: chao.emLote(x, z) ? 4 : sf != null && sf.pavimento() ? 1 : 2;
						s.append(primeiro ? "" : ",").append(c == null ? "null" : "[" + c[0] + "," + c[1] + "," + tipo + "]");
						primeiro = false;
					}
				}
				s.append("]}}");
				java.nio.file.Files.writeString(pasta.resolve(nome + ".json"), s.toString());
			}
		}
	}
}
