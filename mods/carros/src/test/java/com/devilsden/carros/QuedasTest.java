package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Marca;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Tipo;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import net.minecraft.core.BlockPos;

/**
 * OS AVIÕES CAÍDOS FORA DOS AEROPORTOS (M4A2f, 09/10/2026; Quedas, CenasDasQuedas, ChaoDasQuedas): nas quedas de um mundo de teste (o
 * do ComposicoesTest: os povoados, a malha, os aeroportos e o Rodovias de verdade) e de um mundo vazio no CHÃO DE RELEVO (o
 * RelevoDeMentira das Ruínas, calibrado pelo jogo: desde 09/10/2026, a regra dos assentos; as quedas do ermo e as da aproximação de
 * aeroportos sintéticos, para ter muitas, de todos os portes) e no chão suave de antes (a comparação), confere o contrato das cenas dos
 * aeroportos (o AvioesTest) no chão da queda, pela conta DAQUI (o topo das Ruínas, QuedasDoMundo.Queda.topo, e não o ChaoDasQuedas):
 * - um dono por célula, o bloco do meio, nenhuma listra; nenhuma célula fora do núcleo da queda nem dentro do chão; o miúdo na célula de
 *   cima do chão;
 * - nada se encosta (a caixa com a altura a FOLGA);
 * - nada flutua nem entra no chão: o ponto mais baixo do desenho de cada grupo e de cada peça encosta no chão da conta (de -0,03 a
 *   0,03), e debaixo da face de baixo o vão fica até VAO_DA_PECA;
 * - o nariz cravado fica no buraco (a ponta ao menos 1 abaixo da superfície, a inclinação da queda) e a cauda de pé fica de pé;
 * - as seções soltas ficam deitadas (desde as fotos do jogo de 09/10/2026: a asa inteira do teco-teco de pé, como um poste): a
 *   inclinação de cada uma até o limite da forma dela (CenasDosAvioes.INCLINACAO_MAXIMA) e, desde a revisão do mesmo dia (a deriva em
 *   T de lado, com o profundor de pé), de lado a altura até a dela deitada (ALTURA_DE_LADO);
 * - a saída (a cena do tipo que não cabe): o destroçado ao longo do caminho, ou só as peças e os miúdos; nenhuma cicatriz vazia;
 * - os montes: só nas células livres da camada de cima do chão, ao lado da pegada da seção solta ou da peça meio coberta, longe dos
 *   outros objetos; o queimado só no chão queimado da queda; meio coberta a ~35% (a ±3σ);
 * - o fogo é o da queda (nenhum chão queimado do mod Carros) e queima as seções;
 * - a ordem dos chunks não muda nada (outro mundo igual, os chunks embaralhados);
 * - quantas cabem, por tipo, e o custo (impressos: docs/arquitetura/13-os-avioes.md).
 * Cada conferência tem a prova de que sabe falhar (o dado estragado de propósito).
 */
class QuedasTest {
	private static final long SAL = 11;
	private static final long MUNDO = 12345;
	/** O ponto mais baixo do desenho encosta no chão a até TOCA (blocos) e entra nele até ENTRA (os do AvioesTest). */
	static final double TOCA = AvioesTest.TOCA;
	static final double ENTRA = AvioesTest.ENTRA;
	private static final List<Quedas.Plano> PLANOS = new ArrayList<>();
	private static final List<Quedas.Plano> DO_MUNDO = new ArrayList<>();
	/** O chão de cada plano de PLANOS (a contagem por chão): o mundo do ComposicoesTest, o relevo ou o suave. */
	private static final List<String> CHAO_DO_PLANO = new ArrayList<>();
	/** De cada chão do mundo vazio, cada queda {a semente, as medidas do chão cru que o plano dela pediu} (o oChunkQueMontaOPlano). */
	private static final Map<String, List<long[]>> DO_PLANO_POR_QUEDA = new HashMap<>();
	/**
	 * O teto das medidas do chão cru do chunk que monta o plano de uma queda, no relevo (o calibrado pelo jogo; ~2 ms cada, ~1,9 s): o
	 * medido em 09/10/2026, 695 (o plano do jato largo, 677, e o pior chunk dele), com uma folga de ~15% (a guarda contra o plano ou o
	 * campo que passam a medir mais), 800. ⛑ A revisão do contorno do assento (09/10/2026): 891, uma queda inteira de jato largo da
	 * aproximação que o assento maior mandou para outro lugar, num chão mais áspero (o destroçado tentado de novo, 15 seções soltas sem
	 * lugar; a média do chunk ficou em ~141, e a do jato largo em ~326, como antes; no serrilhado, 672, e antes do contorno ele chegava a
	 * 905): o teto passou a 950 (~1,9 s, uma vez por queda). ⛑ A segunda revisão do mesmo dia (o perfil da volta, a seção solta acomodada e
	 * a metade de uma seção do partido como seção solta): 768 (um jato largo da queda inteira; a média ~146, a do jato largo ~324; no
	 * serrilhado, 744): o teto voltou a 800. ⛑ A junção com as quantidades do dono (10/10/2026: ~1 queda a cada 170 km² no ermo, 289 quedas
	 * no relevo): 744, um jato largo da queda inteira, como antes (a média ~117, a do jato largo ~278; no serrilhado, 744): o teto continua 800.
	 */
	static final long PIOR_CHUNK_COM_O_PLANO = 800;
	private static Rodovias mundo;
	private static double msPorQueda;

	@BeforeAll
	static void medir() {
		long t0 = System.nanoTime();
		mundo = ComposicoesTest.mundo(SAL);
		for (Queda q : doMundo(mundo)) {
			// a semente do mundo das companhias, a do jogo (Avioes.mundo): a mesma conta do Quedas.perto
			Quedas.Plano pl = Quedas.calcular(q, Avioes.mundo(mundo));
			DO_MUNDO.add(pl);
			PLANOS.add(pl);
			CHAO_DO_PLANO.add("mundo");
		}
		// o mundo vazio (sem povoados, sem vulcões) no chão de RELEVO (o do jogo) e no chão suave de antes (o do ComposicoesTest): as
		// quedas do ermo de 25 × 25 células e as da aproximação de 300 aeroportos sintéticos (os jatos grandes)
		double ms = 0;
		int n = 0;
		// desde o teto do campo das Ruínas (09/10/2026), também o relevo SERRILHADO (os dentes das serras: o campo deita no chão de verdade,
		// a até 3 dele, o QuedasDoMundo.TETO_DO_CAMPO, e as cenas cabem nele do mesmo jeito); de cada chão, as medidas do chão cru que o
		// plano das cenas pediu (o teto do campo, sob demanda: Queda.medidasDoCampo)
		StringBuilder medidas = new StringBuilder();
		for (String chao : List.of("relevo", "suave", "serrilhado")) {
			Greide.Chao g = chao.equals("relevo") ? RelevoDeMentira::chao : chao.equals("serrilhado") ? RelevoDeMentira::serrilhado : ComposicoesTest::chao;
			long doPlano = 0;
			int doChao = 0;
			for (Queda q : doMundoVazio(g, 25, 300)) {
				Quedas.Plano pl = Quedas.calcular(q, MUNDO);
				PLANOS.add(pl);
				CHAO_DO_PLANO.add(chao);
				ms += pl.avioes().ms();
				n++;
				doPlano += q.medidasDoCampo();
				doChao++;
				DO_PLANO_POR_QUEDA.computeIfAbsent(chao, k -> new ArrayList<>()).add(new long[] {q.semente(), q.medidasDoCampo()});
			}
			medidas.append(String.format(Locale.ROOT, "%s %.0f; ", chao, (double) doPlano / Math.max(1, doChao)));
		}
		msPorQueda = ms / Math.max(1, n);
		System.out.printf(Locale.ROOT, "[medida] %d quedas do mundo %d e %d do mundo vazio, no relevo, no suave e no serrilhado (%.1f ms por queda, a conta das cenas); "
				+ "as medidas do chão cru que o plano pediu por queda (o teto do campo): %s%.1f s ao todo%n", DO_MUNDO.size(), SAL, n, msPorQueda, medidas,
				(System.nanoTime() - t0) / 1e9);
	}

	/**
	 * As quedas de um mundo vazio no chão dado: as do ermo de 'celulas' × 'celulas' células e as da aproximação de 'aeroportos' aeroportos
	 * sintéticos (como o QuedasDoMundoTest.sintetico: a metrópole em (k × 40.000, 0), o sítio de cada classe, a pista em x ou em z).
	 */
	static List<Queda> doMundoVazio(Greide.Chao chao, int celulas, int aeroportos) {
		Povoados vazio = new Povoados(77, (x, z) -> true);
		Ferrovias semTrem = new Ferrovias(vazio, (x, z) -> 64, Ferrovias.SEM_VULCOES);
		QuedasDoMundo qv = new QuedasDoMundo(vazio, semTrem, new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES), Ferrovias.SEM_VULCOES,
				new Greide(chao), new Desgaste(vazio));
		List<Queda> qs = new ArrayList<>();
		for (int cx = 0; cx < celulas; cx++) {
			for (int cz = 0; cz < celulas; cz++) {
				Queda q = qv.doErmo(cx, cz);
				if (q != null) {
					qs.add(q);
				}
			}
		}
		Random r = new Random(23);
		for (int k = 0; k < aeroportos; k++) {
			Queda q = qv.daAproximacao(sintetico(r, k * 40000));
			if (q != null) {
				qs.add(q);
			}
		}
		return qs;
	}

	/** Um sítio sintético (o do QuedasDoMundoTest e do PlantaDoAeroportoTest), com a metrópole em (deslocamento, 0). */
	static Sitio sintetico(Random r, int deslocamento) {
		Aeroportos.Classe c = r.nextBoolean() ? Aeroportos.Classe.REGIONAL : Aeroportos.Classe.INTERNACIONAL;
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, deslocamento, 0, c == Aeroportos.Classe.REGIONAL ? 495 : 512, r.nextLong());
		Aeroportos.Medidas md = Aeroportos.Medidas.de(c, r.nextDouble(), r.nextDouble());
		boolean emX = r.nextBoolean();
		int distancia = m.raio() + 300 + md.vFrente();
		int cx = deslocamento + (emX ? 0 : -distancia);
		int cz = emX ? -distancia : 0;
		int limite = md.meiaU() - md.la() / 2 - 140;
		int uT = r.nextInt(2 * limite + 1) - limite;
		int uG = uT + (r.nextBoolean() ? 1 : -1) * md.la() / 4;
		return new Sitio(m, c, md, cx, cz, emX, 1, 300, emX ? 270 : 180, uT, uG, 0, Aeroportos.semente(m));
	}

	@AfterAll
	static void soltar() {
		PLANOS.clear();
		DO_MUNDO.clear();
		CHAO_DO_PLANO.clear();
		DO_PLANO_POR_QUEDA.clear();
		mundo = null;
		Quedas.esquecer();
		Avioes.esquecer();
		CenasDosAvioes.soltar();
		DesenhoDoModelo.soltar();
	}

	/** As quedas do mundo (H1 de cada aeroporto e H2 de cada célula do ermo, nos 98 × 98 km). */
	static List<Queda> doMundo(Rodovias r) {
		List<Queda> qs = new ArrayList<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				Sitio s = m == null ? null : r.aeroportos().aeroportos().sitio(m);
				Queda q = s == null ? null : r.quedas().daAproximacao(s);
				if (q != null) {
					qs.add(q);
				}
			}
		}
		for (int cx = 0; cx < 12; cx++) {
			for (int cz = 0; cz < 12; cz++) {
				Queda q = r.quedas().doErmo(cx, cz);
				if (q != null) {
					qs.add(q);
				}
			}
		}
		return qs;
	}

	static String nome(Quedas.Plano pl, Carro c) {
		return String.format(Locale.ROOT, "%s: %s em (%.2f, %.2f, %.2f)", pl.queda(), c.tipo(), c.x(), c.chao(), c.z());
	}

	static long coluna(int x, int z) {
		return AvioesTest.coluna(x, z);
	}

	/** A altura de verdade do chão (o topo do bloco de cima) pela conta das Ruínas: o topo da queda + 1; NaN fora do núcleo. */
	static double altura(Queda q, int x, int z) {
		Integer t = q.topo(x, z);
		return t == null ? Double.NaN : t + 1;
	}

	// ============================================================================================== as conferências

	/**
	 * AS CÉLULAS E AS COLUNAS: um dono por célula, cada uma da pegada do dono menos as de dentro do chão, a coluna do meio com uma
	 * célula, nenhuma listra (pelo grupo rígido), nenhuma célula fora do núcleo ou dentro do chão; o miúdo na célula de cima do chão, de
	 * ninguém.
	 */
	static List<String> celulas(Quedas.Plano pl) {
		List<String> p = new ArrayList<>();
		Queda q = pl.queda();
		List<AvioesTest.Obj> os = AvioesTest.objetos(pl.avioes());
		Map<Integer, Set<Long>> doGrupo = new HashMap<>();
		for (AvioesTest.Obj o : os) {
			Set<Long> g = doGrupo.computeIfAbsent(o.grupo(), k -> new HashSet<>());
			for (Pegada.Celula cel : Pegada.celulas(o.c())) {
				g.add(coluna(cel.x(), cel.z()));
			}
		}
		Map<Long, Integer> dono = new HashMap<>();
		for (int i = 0; i < os.size(); i++) {
			AvioesTest.Obj o = os.get(i);
			Carro c = o.c();
			Set<Long> pegada = new HashSet<>();
			Set<Long> colunas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				Integer t = q.topo(cel.x(), cel.z());
				if (t == null || cel.y() > t) {
					pegada.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
				}
				colunas.add(coluna(cel.x(), cel.z()));
			}
			boolean meio = false;
			for (long k : o.cels()) {
				Integer antes = dono.put(k, i);
				if (antes != null) {
					p.add(nome(pl, c) + ": a célula " + AvioesTest.ponto(k) + " também é de " + nome(pl, os.get(antes).c()));
				}
				if (!pegada.contains(k)) {
					p.add(nome(pl, c) + ": a célula " + AvioesTest.ponto(k) + " fora da pegada dele");
				}
				Integer t = q.topo(BlockPos.getX(k), BlockPos.getZ(k));
				if (t == null) {
					p.add(nome(pl, c) + ": a célula " + AvioesTest.ponto(k) + " fora do núcleo da queda");
				} else if (BlockPos.getY(k) <= t) {
					p.add(nome(pl, c) + ": a célula " + AvioesTest.ponto(k) + " dentro do chão (o topo em " + t + ")");
				}
				meio |= BlockPos.getX(k) == c.mestreX() && BlockPos.getZ(k) == c.mestreZ();
			}
			if (!meio) {
				p.add(nome(pl, c) + ": sem célula na coluna do meio (o bloco que desenha)");
			}
			p.addAll(AvioesTest.listras(nome(pl, c), c, o.peca() ? colunas : doGrupo.get(o.grupo())));
		}
		for (Avioes.Miudo m : pl.avioes().miudos()) {
			long k = Montagem.chave(m.x(), m.y(), m.z());
			Integer t = q.topo(m.x(), m.z());
			if (dono.containsKey(k) || t == null || m.y() != t + 1) {
				p.add(pl.queda() + ": o miúdo em " + AvioesTest.ponto(k) + " numa célula de alguém ou fora da célula de cima do chão");
			}
		}
		return p;
	}

	/** NADA SE ENCOSTA: as caixas com a altura de grupos diferentes a FOLGA. */
	static List<String> encostos(Quedas.Plano pl) {
		List<String> p = new ArrayList<>();
		List<AvioesTest.Obj> os = AvioesTest.objetos(pl.avioes());
		List<CaixaAlta> ks = new ArrayList<>();
		for (AvioesTest.Obj o : os) {
			ks.add(CaixaAlta.de(o.c()));
		}
		for (int i = 0; i < os.size(); i++) {
			for (int j = i + 1; j < os.size(); j++) {
				if (os.get(i).grupo() != os.get(j).grupo() && ks.get(i).cruza(ks.get(j), Avioes.FOLGA - 1e-6)) {
					p.add(nome(pl, os.get(i).c()) + " encosta em " + nome(pl, os.get(j).c()));
				}
			}
		}
		return p;
	}

	/**
	 * NADA FLUTUA NEM ENTRA NO CHÃO, pelo DESENHO: em cada grupo rígido e em cada peça, o ponto mais baixo de cada coluna contra o chão
	 * dela pela conta das Ruínas; o mais perto encosta (de -ENTRA a TOCA), e debaixo da face de baixo (as colunas com o ponto mais baixo a
	 * até meio bloco do mais baixo de todos) o vão fica até VAO_DA_PECA. 'subir' soma ao chão (a prova).
	 */
	static List<String> noChao(Quedas.Plano pl, double subir) {
		List<String> p = new ArrayList<>();
		Queda q = pl.queda();
		Map<Integer, List<AvioesTest.Obj>> grupos = new TreeMap<>();
		for (AvioesTest.Obj o : AvioesTest.objetos(pl.avioes())) {
			grupos.computeIfAbsent(o.grupo(), k -> new ArrayList<>()).add(o);
		}
		for (List<AvioesTest.Obj> g : grupos.values()) {
			Map<Long, Double> menor = new HashMap<>();
			double maisBaixo = Double.MAX_VALUE;
			for (AvioesTest.Obj o : g) {
				for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(o.c())) {
					double[] w = k.p();
					menor.merge(coluna((int) Math.floor(w[0]), (int) Math.floor(w[2])), w[1], Math::min);
					maisBaixo = Math.min(maisBaixo, w[1]);
				}
			}
			String quem = nome(pl, g.get(0).c()) + (g.size() > 1 ? " e o grupo dele (" + g.size() + ")" : "");
			double vao = Double.MAX_VALUE;
			for (Map.Entry<Long, Double> e : menor.entrySet()) {
				int x = (int) (e.getKey() >> 32);
				int z = (int) (long) e.getKey();
				double chao = altura(q, x, z) + subir;
				if (Double.isNaN(chao)) {
					p.add(quem + ": o desenho fora do núcleo em (" + x + ", " + z + ")");
					continue;
				}
				double v = e.getValue() - chao;
				vao = Math.min(vao, v);
				if (e.getValue() < maisBaixo + 0.5 && v > CenasDosAvioes.VAO_DA_PECA + 1e-6) {
					p.add(String.format(Locale.ROOT, "%s: a face de baixo a %.2f do chão em (%d, %d)", quem, v, x, z));
				}
			}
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
	 * OS MONTES: cada um numa célula de ninguém (nem miúdo), na camada de cima do chão da conta (o topo + 1), no núcleo, numa coluna
	 * vizinha (as 8 em volta) da pegada de alguma seção solta ou peça, e longe (0,05) de todo objeto que não seja um desses vizinhos; o
	 * queimado só no chão queimado.
	 */
	static List<String> montes(Quedas.Plano pl) {
		List<String> p = new ArrayList<>();
		Queda q = pl.queda();
		Set<Long> ocupadas = new HashSet<>(pl.avioes().celulas());
		for (Avioes.Miudo m : pl.avioes().miudos()) {
			ocupadas.add(Montagem.chave(m.x(), m.y(), m.z()));
		}
		List<AvioesTest.Obj> os = AvioesTest.objetos(pl.avioes());
		Set<Long> vistos = new HashSet<>();
		for (Quedas.Monte k : pl.montes()) {
			long cel = Montagem.chave(k.x(), k.y(), k.z());
			Integer t = q.topo(k.x(), k.z());
			if (!vistos.add(cel) || ocupadas.contains(cel) || t == null || k.y() != t + 1) {
				p.add(q + ": o monte em " + AvioesTest.ponto(cel) + " repetido, ocupado ou fora da camada de cima do chão");
				continue;
			}
			Marca mk = q.marca(k.x(), k.z());
			if (k.queimado() != (mk != null && mk.fuligem())) {
				p.add(q + ": o monte em " + AvioesTest.ponto(cel) + " queimado fora do chão queimado (ou o contrário)");
			}
			CaixaAlta bloco = new CaixaAlta(new Trens.Caixa(k.x() + 0.5, k.z() + 0.5, 0, 1, 0.5, 0.5), k.y(), k.y() + 1);
			int vizinhos = 0;
			int encostados = 0;
			for (AvioesTest.Obj o : os) {
				boolean vizinho = false;
				for (long c : o.cels()) {
					vizinho |= Math.abs(BlockPos.getX(c) - k.x()) <= 1 && Math.abs(BlockPos.getZ(c) - k.z()) <= 1;
				}
				vizinhos += vizinho ? 1 : 0;
				encostados += !vizinho && bloco.cruza(CaixaAlta.de(o.c()), 0.05) ? 1 : 0;
			}
			if (vizinhos == 0 || encostados > 0) {
				p.add(q + ": o monte em " + AvioesTest.ponto(cel) + " longe de todo objeto, ou encostado num que não é o dele");
			}
		}
		return p;
	}

	/** Tudo o que se confere num plano. */
	static List<String> tudo(Quedas.Plano pl) {
		List<String> p = new ArrayList<>(celulas(pl));
		p.addAll(encostos(pl));
		p.addAll(noChao(pl, 0));
		p.addAll(montes(pl));
		if (!pl.avioes().fogos().isEmpty()) {
			p.add(pl.queda() + ": o mod Carros queimou o chão (o fogo da queda é das Ruínas)");
		}
		return p;
	}

	static void semProblemas(String o, List<String> p) {
		assertTrue(p.isEmpty(), o + ": " + p.size() + " problemas; os primeiros: " + p.subList(0, Math.min(12, p.size())));
	}

	@Test
	void oContratoDasCenasNoChaoDaQueda() {
		List<String> p = new ArrayList<>();
		int objetos = 0;
		for (Quedas.Plano pl : PLANOS) {
			p.addAll(tudo(pl));
			objetos += pl.avioes().secoes().size() + pl.avioes().pecas().size();
		}
		System.out.printf(Locale.ROOT, "[medida] o contrato: %d quedas, %d objetos (as seções e as peças) conferidos%n", PLANOS.size(), objetos);
		semProblemas("o contrato", p);
		// a prova: o chão um quarto de bloco acima (tudo entra nele), uma célula repetida, um monte numa célula ocupada
		Quedas.Plano pl = null;
		for (Quedas.Plano k : PLANOS) {
			if (k.aviao() != null && !k.montes().isEmpty() && k.avioes().secoes().size() > 1) {
				pl = k;
				break;
			}
		}
		assertTrue(pl != null, "nenhuma queda com o avião e os montes");
		assertFalse(noChao(pl, 0.25).isEmpty());
		List<Avioes.Secao> secoes = new ArrayList<>(pl.avioes().secoes());
		Avioes.Secao a = secoes.get(0);
		Avioes.Secao b = secoes.get(1);
		Set<Long> mais = new HashSet<>(b.celulas());
		mais.add(a.celulas().iterator().next());
		secoes.set(1, new Avioes.Secao(b.carro(), b.ordem(), b.centro(), mais, b.chunks(), b.aviao()));
		Avioes.Plano estragado = AvioesTest.com(pl.avioes(), secoes, pl.avioes().pecas(), pl.avioes().avioes());
		assertFalse(celulas(new Quedas.Plano(pl.queda(), estragado, pl.montes())).isEmpty());
		long cel = a.celulas().iterator().next();
		List<Quedas.Monte> montes = new ArrayList<>(pl.montes());
		montes.add(new Quedas.Monte(BlockPos.getX(cel), BlockPos.getY(cel), BlockPos.getZ(cel), false));
		assertFalse(montes(new Quedas.Plano(pl.queda(), pl.avioes(), montes)).isEmpty());
	}

	// ============================================================================================== as cenas

	@Test
	void oNarizCravadoFicaNoBuracoEACaudaDePe() {
		int[] contagem = new int[2];
		List<String> p = narizECauda(CenasDasQuedas.CRAVADA, 3, contagem);
		System.out.printf(Locale.ROOT, "[medida] %d narizes cravados e %d caudas de pé conferidos%n", contagem[0], contagem[1]);
		semProblemas("o nariz e a cauda", p);
		assertTrue(contagem[0] >= 5 && contagem[1] >= 3, "poucos: " + contagem[0] + " narizes, " + contagem[1] + " caudas");
		// a prova: a ponta 4 abaixo da superfície e a deriva 12 acima do chão reprovam
		assertFalse(narizECauda(4, 12, new int[2]).isEmpty());
	}

	/**
	 * O nariz cravado (a ponta ao menos 'cravada' abaixo da superfície, a inclinação da queda ± 6) e a cauda de pé (o alto da deriva ao
	 * menos 'dePe' acima do chão), só os que ficaram na cena do tipo (a saída é o destroçado); 'contagem' recebe {narizes, caudas}.
	 */
	static List<String> narizECauda(double cravada, double dePe, int[] contagem) {
		List<String> p = new ArrayList<>();
		int narizes = 0;
		int caudas = 0;
		for (Quedas.Plano pl : PLANOS) {
			Queda q = pl.queda();
			Avioes.Aviao a = pl.aviao();
			if (a == null) {
				continue;
			}
			if (q.tipo() == Tipo.NARIZ && "cravado".equals(a.jeito())) {
				// a seção do nariz: a ponta (o ponto mais baixo do desenho) ao menos 1 abaixo da superfície, a inclinação da queda (± 6)
				QuedasDoMundo.Ponto b = q.pontos().get(0);
				double superficie = q.alvoLiso((int) Math.floor(b.x()), (int) Math.floor(b.z())) + 1;
				Carro nariz = null;
				Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
				for (Avioes.Secao s : pl.avioes().secoes()) {
					if (papeis.get(s.carro().tipo()) == Papel.NARIZ) {
						nariz = s.carro();
					}
				}
				if (nariz == null) {
					p.add(q + ": o nariz cravado sem a seção do nariz");
					continue;
				}
				double baixo = Double.MAX_VALUE;
				for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(nariz)) {
					baixo = Math.min(baixo, k.p()[1]);
				}
				double inclinacao = -nariz.inclinacao();
				if (baixo > superficie - cravada + 1e-6 || Math.abs(inclinacao - q.inclinacao()) > 6 + 1e-3) {
					p.add(String.format(Locale.ROOT, "%s: o nariz a %.2f da superfície, inclinado %.1f (a queda: %.1f)", q, baixo - superficie, inclinacao,
							q.inclinacao()));
				}
				narizes++;
			}
			if (q.tipo() == Tipo.CAUDA && "cauda_de_pe".equals(a.jeito())) {
				// a deriva de pé: o alto dela bem acima do chão (a cauda de pé, não deitada)
				double alto = -Double.MAX_VALUE;
				double chao = altura(q, (int) Math.floor(a.centro()[0]), (int) Math.floor(a.centro()[2]));
				Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
				for (Avioes.Secao s : pl.avioes().secoes()) {
					if (papeis.get(s.carro().tipo()) == Papel.DERIVA) {
						alto = Math.max(alto, CaixaAlta.de(s.carro()).y1());
					}
				}
				if (alto - chao < dePe) {
					p.add(String.format(Locale.ROOT, "%s: a deriva só %.1f acima do chão", q, alto - chao));
				}
				caudas++;
			}
		}
		contagem[0] = narizes;
		contagem[1] = caudas;
		return p;
	}

	/**
	 * AS SEÇÕES SOLTAS FICAM DEITADAS (⛑ 09/10/2026, as fotos do jogo no mundo teste_m4u: na queda inteira do teco-teco de 2 tonéis em
	 * (28.982, −22.227), uma seção comprida e fina, a ASA INTEIRA do teco-teco, ficou DE PÉ, ~11 blocos de altura, como um poste: o giro
	 * das soltas, CenasDosAvioes.giroDaSolta, tratava o tonel da asa dos pequenos como fuselagem e o rolava de lado em 30% das vezes). Em
	 * cada seção que é um grupo só dela (a seção solta do destroçado e da saída, o resto do nariz cravado, os pedaços da cauda de pé, as
	 * soltas e as metades de uma seção do partido), menos o NARIZ CRAVADO (inclinado de propósito, no buraco), a inclinação pela forma dela
	 * (CenasDosAvioes.FormaDaSolta, pelo desenho dela: o eixo da roliça, o plano da plana, o da deriva, o do profundor da deriva em T de
	 * cabeça para baixo e o das hastes da roliça com hastes) fica até a INCLINACAO_MAXIMA da forma; e, sem olhar a forma (⛑ a revisão do
	 * mesmo dia: a deriva em T do turbo-hélice deitada de lado, com o profundor de pé, ~7,3 blocos, e a cabine do teco-teco de lado na
	 * ponta de uma haste passavam), DE LADO (a rolagem mais perto de ±90 que de 0 e de 180) a altura do desenho fica até ALTURA_DE_LADO
	 * vezes a altura dela deitada (o mesmo giro, rolado de volta a 90 graus: de rodas ou virada) mais FOLGA_DE_LADO. A cauda de pé (de pé
	 * de propósito) é um grupo de várias e não entra. Impressos: as soltas e as de cima do limite por cena (o jeito do avião) e por porte,
	 * e, por forma, a maior inclinação, a maior altura do desenho (o alto menos o baixo: o poste da asa de pé, ~11) e a maior razão de
	 * lado contra deitada. As provas: a asa inteira de um pequeno rolada de lado (o giro de antes do primeiro conserto), a deriva em T e a
	 * cabine do teco-teco de lado (o giro de antes da revisão) são pegas, as duas pela altura de lado.
	 * <p>
	 * E APOIADAS NO CHÃO DE VERDADE (⛑ a segunda revisão de 09/10/2026, num chão plano; ⛑ a terceira, no chão da queda): o centro de massa
	 * de cada uma (o meio dos cubos desenhados pesado pelo volume, cada medida ao menos 1 px: centroDeMassa, contado aqui) fica em cima da
	 * casca dos pontos do desenho a até APOIO do chão debaixo de cada um (o topo da conta das Ruínas), a até FORA_DO_APOIO dela
	 * (apoioNoChao): a seção equilibrada numa ponta tomba, e a encostada só na beira de um degrau, o resto no ar sobre o de baixo, também.
	 * Até a terceira revisão o teste conferia o apoio só num chão plano (o centro de massa contra os pontos até APOIO do mais baixo do
	 * desenho), e no chão da queda só imprimia: 59 de 2.057 soltas ficavam assim, em ~1 de cada 6 quedas com soltas no relevo (a
	 * secaoSolta acomodava num chão plano e punha no lugar pelo ponto mais baixo). Impressos, por forma e pela rolagem (de rodas, de lado,
	 * virada): as soltas, o maior fora do apoio e a menor área do apoio no chão de verdade; e as TOMBADAS NO CHÃO DO LUGAR (as que num chão
	 * plano não param: deitadas sobre um degrau). As provas do apoio: os giros de antes da acomodação (CenasDosAvioes.acomodada) nas seções
	 * das quedas, postos no chão de verdade pelo ponto mais baixo, todos pegos, e acomodados, num chão plano, todos apoiados: a cabine do
	 * teco-teco virada a −172 graus (a da revisão: na ponta de uma haste), a cauda do teco-teco e a do bimotor viradas (em pé sobre a
	 * deriva), a cauda do teco-teco de rodas na pose exata (só na bequilha), a deriva em T de cabeça para baixo a −175 (numa ponta do
	 * profundor) e a asa inteira dos pequenos a 8 graus (numa ponta); e a prova do degrau (provaDoDegrau): as tombadas no chão do lugar
	 * com a pose de antes da terceira revisão (acomodada num chão plano e posta no mesmo lugar pelo ponto mais baixo) pairam e são pegas.
	 */
	@Test
	void asSecoesSoltasFicamDeitadas() {
		Map<String, int[]> porCena = new TreeMap<>();
		Map<String, int[]> porPorte = new TreeMap<>();
		Map<String, double[]> porForma = new TreeMap<>();
		Map<String, double[]> porPose = new TreeMap<>();
		List<String> p = new ArrayList<>();
		for (Quedas.Plano pl : PLANOS) {
			p.addAll(soltasDeitadas(pl, porCena, porPorte, porForma, porPose));
		}
		StringBuilder t = new StringBuilder();
		int soltas = 0;
		for (int[] c : porCena.values()) {
			soltas += c[0];
		}
		t.append("por cena: ");
		porCena.forEach((k, c) -> t.append(String.format(Locale.ROOT, "%s %d de %d; ", k, c[1], c[0])));
		t.append("por porte: ");
		porPorte.forEach((k, c) -> t.append(String.format(Locale.ROOT, "%s %d de %d; ", k, c[1], c[0])));
		t.append("por forma, a maior inclinação, a maior altura, a maior razão de lado contra deitada: ");
		porForma.forEach((k, c) -> t.append(String.format(Locale.ROOT, "%s %.1f graus, %.1f blocos e %.2f (%d soltas, %d de lado; o maior fora do apoio %.3f); ", k,
				c[0], c[1], c[4], (int) c[2], (int) c[3], c[5])));
		t.append("por forma e pela rolagem, as soltas, as tombadas no chão do lugar (num chão plano não param), o maior fora do apoio e a menor área do apoio no "
				+ "chão de verdade: ");
		porPose.forEach((k, c) -> t.append(String.format(Locale.ROOT, "%s %d, %d, %.3f e %.2f; ", k, (int) c[0], (int) c[3], c[1], c[2])));
		System.out.printf(Locale.ROOT, "[medida] as seções soltas (%d em %d quedas), as acima do limite da inclinação (%s), mais altas de lado que %.2f vezes "
				+ "deitadas mais %.1f ou com o centro de massa a mais de %.2f fora do apoio no chão de verdade (os pontos do desenho até %.2f do chão debaixo "
				+ "deles): %s%n", soltas, PLANOS.size(), java.util.Arrays.toString(CenasDosAvioes.INCLINACAO_MAXIMA), ALTURA_DE_LADO, FOLGA_DE_LADO,
				FORA_DO_APOIO, APOIO, t);
		// por queda: as quedas com soltas e as com uma solta fora do apoio no chão de verdade, por chão
		Map<String, int[]> porQueda = new TreeMap<>();
		for (int i = 0; i < PLANOS.size(); i++) {
			Quedas.Plano pl = PLANOS.get(i);
			int[] f = soltasNoChao(pl);
			if (f[0] > 0) {
				int[] c = porQueda.computeIfAbsent(CHAO_DO_PLANO.get(i), k -> new int[3]);
				c[0]++;
				c[1] += f[1] > 0 ? 1 : 0;
				c[2] += f[2] > 0 ? 1 : 0;
			}
		}
		StringBuilder tq = new StringBuilder();
		porQueda.forEach((k, c) -> tq.append(String.format(Locale.ROOT, "%s %d quedas com soltas, %d com uma fora do apoio, %d com uma tombada no chão do lugar; ",
				k, c[0], c[1], c[2])));
		System.out.printf(Locale.ROOT, "[medida] as soltas no chão de verdade, por queda: %s%n", tq);
		assertTrue(soltas > 1000, "poucas soltas: " + soltas);
		semProblemas("as seções soltas deitadas", p);
		// as provas: a asa inteira de um pequeno de lado (o giro do primeiro conserto pegou), a deriva em T de lado e a cabine do teco-teco
		// de lado (o giro de antes da revisão), as duas pela altura de lado (sem olhar a forma)
		Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
		assertTrue(provaDeLado(c -> papeis.get(c.tipo()) == Papel.TONEL_ASA && CenasDosAvioes.forma(Papel.TONEL_ASA, c) == CenasDosAvioes.FormaDaSolta.PLANA, 90,
				false), "a asa inteira de pé passou (ou nenhuma asa inteira solta nas quedas)");
		assertTrue(provaDeLado(c -> CenasDosAvioes.forma(papeis.get(c.tipo()), c) == CenasDosAvioes.FormaDaSolta.EM_T, 88, true),
				"a deriva em T de lado passou (ou nenhuma deriva em T solta nas quedas)");
		assertTrue(provaDeLado(c -> (c.tipo() == TipoDeCarro.AVIAO_TT_CABINE || c.tipo() == TipoDeCarro.AVIAO_TT_CABINE_B)
				&& CenasDosAvioes.forma(Papel.NARIZ, c) == CenasDosAvioes.FormaDaSolta.COM_HASTES, 90, true), "a cabine do teco-teco de lado passou (ou nenhuma solta)");
		// as provas do apoio (a segunda revisão): os giros de antes da acomodação, pegos; acomodados, apoiados
		assertTrue(provaDoApoio(c -> c.tipo() == TipoDeCarro.AVIAO_TT_CABINE_B || c.tipo() == TipoDeCarro.AVIAO_TT_CABINE, 0, -172),
				"a cabine do teco-teco virada na ponta da haste passou (ou nenhuma solta)");
		assertTrue(provaDoApoio(c -> c.tipo() == TipoDeCarro.AVIAO_TT_CAUDA_B, 0, 172), "a cauda do teco-teco virada, em pé sobre a deriva, passou (ou nenhuma solta)");
		assertTrue(provaDoApoio(c -> c.tipo() == TipoDeCarro.AVIAO_BM_CAUDA, 0, 172), "a cauda do bimotor virada, em pé sobre a deriva, passou (ou nenhuma solta)");
		assertTrue(provaDoApoio(c -> c.tipo() == TipoDeCarro.AVIAO_TT_CAUDA_B, 0, 0), "a cauda do teco-teco de rodas, só na bequilha, passou (ou nenhuma solta)");
		assertTrue(provaDoApoio(c -> CenasDosAvioes.forma(papeis.get(c.tipo()), c) == CenasDosAvioes.FormaDaSolta.EM_T, 0, -175),
				"a deriva em T numa ponta do profundor passou (ou nenhuma solta)");
		assertTrue(provaDoApoio(c -> c.tipo() == TipoDeCarro.AVIAO_TT_ASA, 0, 8), "a asa inteira do teco-teco numa ponta passou (ou nenhuma solta)");
		// a prova do degrau (a terceira revisão): a pose de antes, acomodada num chão plano e posta pelo ponto mais baixo no mesmo lugar
		assertTrue(provaDoDegrau(), "a seção encostada na beira de um degrau, o resto no ar, passou (ou nenhuma tombada no chão do lugar)");
	}

	/**
	 * As soltas de um plano no chão de verdade {as soltas, as com o centro de massa fora do apoio (apoioNoChao), as tombadas no chão do
	 * lugar (num chão plano não param: foraDoApoio)}; o nariz cravado fica de fora (inclinado de propósito, no buraco).
	 */
	static int[] soltasNoChao(Quedas.Plano pl) {
		int[] f = new int[3];
		if (pl.aviao() == null) {
			return f;
		}
		Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
		Map<double[], Integer> grupos = sozinhas(pl);
		for (Avioes.Secao s : pl.avioes().secoes()) {
			Carro c = s.carro();
			if (grupos.get(s.centro()) != 1 || papeis.get(c.tipo()) == Papel.NARIZ && "cravado".equals(pl.aviao().jeito())) {
				continue;
			}
			f[0]++;
			f[1] += apoioNoChao(pl.queda(), c)[0] > FORA_DO_APOIO ? 1 : 0;
			f[2] += foraDoApoio(c) > FORA_DO_APOIO ? 1 : 0;
		}
		return f;
	}

	/**
	 * A PROVA DO DEGRAU (a terceira revisão de 09/10/2026): as soltas TOMBADAS NO CHÃO DO LUGAR (as que num chão plano não param: deitadas
	 * sobre um degrau, CenasDosAvioes.acomodadaNoChao) com a pose de antes da revisão, a acomodada num chão plano (CenasDosAvioes.acomodada)
	 * posta no mesmo lugar pelo ponto mais baixo do desenho (assentada): ao menos metade delas fica com o centro de massa fora do apoio no
	 * chão de verdade, e a primeira dessas é pega pelo soltasDeitadas no plano dela. Impressos: quantas, quantas fora do apoio e PAIRANDO
	 * (mais da metade das colunas da face de baixo, as com o ponto mais baixo a até meio bloco do mais baixo de todos, a mais de 0,35 do
	 * chão: a asa inteira do teco-teco ~0,75 acima do terraço, encostada só no canto do degrau), e em quantas quedas. Falso se nenhuma
	 * serve.
	 */
	static boolean provaDoDegrau() {
		Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
		int n = 0;
		int fora = 0;
		int pairando = 0;
		double maior = 0;
		Set<Queda> quedas = new HashSet<>();
		Set<Queda> quedasFora = new HashSet<>();
		Carro primeira = null;
		Quedas.Plano dela = null;
		for (Quedas.Plano pl : PLANOS) {
			if (pl.aviao() == null) {
				continue;
			}
			Map<double[], Integer> grupos = sozinhas(pl);
			for (Avioes.Secao s : pl.avioes().secoes()) {
				Carro c = s.carro();
				if (grupos.get(s.centro()) != 1 || papeis.get(c.tipo()) == Papel.NARIZ && "cravado".equals(pl.aviao().jeito()) || foraDoApoio(c) <= FORA_DO_APOIO) {
					continue;
				}
				n++;
				quedas.add(pl.queda());
				Carro antes = assentada(pl.queda(), CenasDosAvioes.acomodada(c));
				double f = apoioNoChao(pl.queda(), antes)[0];
				if (f > FORA_DO_APOIO) {
					fora++;
					quedasFora.add(pl.queda());
					maior = Math.max(maior, f);
					pairando += pairado(pl.queda(), antes) > 0.5 ? 1 : 0;
					if (primeira == null) {
						primeira = c;
						dela = pl;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do degrau: %d soltas tombadas no chão do lugar (em %d quedas); com a pose de antes (acomodada num chão plano, "
				+ "posta no mesmo lugar pelo ponto mais baixo), %d fora do apoio no chão de verdade (até %.2f; em %d quedas), %d pairando%n", n, quedas.size(), fora,
				maior, quedasFora.size(), pairando);
		if (primeira == null) {
			return false;
		}
		Carro alvo = primeira;
		List<String> p = estragada(dela, c -> c == alvo, CenasDosAvioes::acomodada, "acomodada num chão plano (a pose de antes da terceira revisão)");
		return n > 0 && fora * 2 >= n && p != null && p.stream().anyMatch(k -> k.contains("fora do apoio"));
	}

	/**
	 * A fração das colunas da FACE DE BAIXO (as com o ponto mais baixo do desenho a até meio bloco do mais baixo de todos) com o ponto mais
	 * baixo a mais de 0,35 do chão de verdade debaixo dela (a seção pairando: o vão de 0,35 a VAO_DA_PECA).
	 */
	static double pairado(Queda q, Carro c) {
		Map<Long, Double> menor = new HashMap<>();
		double baixo = Double.MAX_VALUE;
		double[] d = CenasDosAvioes.desenho(List.of(c), true);
		for (int i = 0; i < d.length; i += 3) {
			menor.merge(coluna((int) Math.floor(d[i]), (int) Math.floor(d[i + 2])), d[i + 1], Math::min);
			baixo = Math.min(baixo, d[i + 1]);
		}
		int face = 0;
		int alto = 0;
		for (Map.Entry<Long, Double> e : menor.entrySet()) {
			double ch = altura(q, (int) (e.getKey() >> 32), (int) (long) e.getKey());
			if (Double.isNaN(ch) || e.getValue() >= baixo + 0.5) {
				continue;
			}
			face++;
			alto += e.getValue() - ch > 0.35 ? 1 : 0;
		}
		return face == 0 ? 0 : alto / (double) face;
	}

	/**
	 * O Carro posto no chão de verdade da queda pelo ponto mais baixo do desenho (como a secaoSolta: o chão a somar para o ponto mais alto
	 * contra o chão da coluna dele encostar), no mesmo lugar e no mesmo giro.
	 */
	static Carro assentada(Queda q, Carro c) {
		double[] d = CenasDosAvioes.desenho(List.of(c), true);
		double subir = -Double.MAX_VALUE;
		for (int i = 0; i < d.length; i += 3) {
			double ch = altura(q, (int) Math.floor(d[i]), (int) Math.floor(d[i + 2]));
			if (!Double.isNaN(ch)) {
				subir = Math.max(subir, ch - d[i + 1]);
			}
		}
		return subir == -Double.MAX_VALUE ? c : c.comChao(c.chao() + subir);
	}

	/** De lado, a altura de uma seção solta fica até isto vezes a altura dela deitada (de rodas ou virada, o mesmo giro) mais FOLGA_DE_LADO. */
	static final double ALTURA_DE_LADO = 1.2;
	static final double FOLGA_DE_LADO = 0.5;
	/**
	 * O APOIO (a segunda revisão de 09/10/2026, num chão plano; a terceira, no chão de verdade: apoioNoChao; ⚑ proposta do agente): os pontos
	 * do desenho até APOIO acima do mais baixo (no chão de verdade, do chão debaixo de cada um) encostam (o chão de verdade não é uma mesa:
	 * a folga de ~2 px), e o centro de massa fica a até FORA_DO_APOIO da casca deles (blocos). Os mesmos números do
	 * CenasDosAvioes.apoiadaNoChao.
	 */
	static final double APOIO = 0.15;
	static final double FORA_DO_APOIO = 0.05;

	/**
	 * A PROVA de lado: a primeira seção solta das quedas em que 'qual' vale, rolada para 'rolagem' (de lado, como o giro de antes), é pega
	 * pelo soltasDeitadas (com 'pelaAltura', pela altura de lado: sem olhar a forma). Falso se nenhuma seção serve.
	 */
	static boolean provaDeLado(java.util.function.Predicate<Carro> qual, float rolagem, boolean pelaAltura) {
		List<String> p = estragada(qual, c -> rolado(c, rolagem), "rolada a " + rolagem);
		return p != null && (pelaAltura ? p.stream().anyMatch(k -> k.contains("de lado")) : !p.isEmpty());
	}

	/**
	 * A PROVA do apoio: as seções soltas das quedas em que 'qual' vale, com a inclinação e a rolagem de um giro de antes da acomodação (o
	 * mesmo rumo): ao menos metade delas fica fora do apoio num chão plano (o estado de cada uma muda: o amassado, a haste rasgada), e a
	 * primeira dessas, posta no chão de verdade pelo ponto mais baixo (assentada), é pega pelo soltasDeitadas no plano dela; todas,
	 * acomodadas num chão plano (CenasDosAvioes.acomodada), ficam apoiadas nele. Falso se nenhuma seção serve.
	 */
	static boolean provaDoApoio(java.util.function.Predicate<Carro> qual, float inclinacao, float rolagem) {
		Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
		int n = 0;
		int pegas = 0;
		int acomodadas = 0;
		double maior = 0;
		for (Quedas.Plano pl : PLANOS) {
			if (pl.aviao() == null) {
				continue;
			}
			Map<double[], Integer> grupos = sozinhas(pl);
			for (Avioes.Secao s : pl.avioes().secoes()) {
				Carro c = s.carro();
				if (grupos.get(s.centro()) != 1 || papeis.get(c.tipo()) == Papel.NARIZ && "cravado".equals(pl.aviao().jeito()) || !qual.test(c)) {
					continue;
				}
				Carro e = c.comAngulos(inclinacao, rolagem);
				double fora = foraDoApoio(e);
				n++;
				pegas += fora > FORA_DO_APOIO ? 1 : 0;
				maior = Math.max(maior, fora);
				acomodadas += foraDoApoio(CenasDosAvioes.acomodada(e)) <= FORA_DO_APOIO ? 1 : 0;
			}
		}
		List<String> p = estragada(c -> qual.test(c) && foraDoApoio(c.comAngulos(inclinacao, rolagem)) > FORA_DO_APOIO, c -> c.comAngulos(inclinacao, rolagem),
				String.format(Locale.ROOT, "inclinada a %.0f e rolada a %.0f", inclinacao, rolagem));
		System.out.printf(Locale.ROOT, "[medida] a prova do apoio (inclinada a %.0f e rolada a %.0f): %d de %d fora do apoio (até %.2f), acomodadas, %d de %d apoiadas%n",
				inclinacao, rolagem, pegas, n, maior, acomodadas, n);
		return n > 0 && pegas * 2 >= n && acomodadas == n && p != null && p.stream().anyMatch(k -> k.contains("fora do apoio"));
	}

	/**
	 * Os problemas do soltasDeitadas com a primeira seção solta das quedas em que 'qual' vale ESTRAGADA ('estragar'; no mesmo plano, posta
	 * no chão de verdade pelo ponto mais baixo do desenho: assentada); null se nenhuma seção serve.
	 */
	static List<String> estragada(java.util.function.Predicate<Carro> qual, java.util.function.UnaryOperator<Carro> estragar, String como) {
		for (Quedas.Plano pl : PLANOS) {
			List<String> p = estragada(pl, qual, estragar, como);
			if (p != null) {
				return p;
			}
		}
		return null;
	}

	/** O mesmo, num plano só. */
	static List<String> estragada(Quedas.Plano pl, java.util.function.Predicate<Carro> qual, java.util.function.UnaryOperator<Carro> estragar, String como) {
		Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
		if (pl.aviao() == null) {
			return null;
		}
		List<Avioes.Secao> secoes = new ArrayList<>(pl.avioes().secoes());
		for (int i = 0; i < secoes.size(); i++) {
			Carro c = secoes.get(i).carro();
			// a seção solta (um grupo só dela), menos o nariz cravado (inclinado de propósito: o soltasDeitadas não o confere)
			if (sozinhas(pl).get(secoes.get(i).centro()) != 1 || papeis.get(c.tipo()) == Papel.NARIZ && "cravado".equals(pl.aviao().jeito())
					|| !qual.test(c)) {
				continue;
			}
			Avioes.Secao s = secoes.get(i);
			secoes.set(i, new Avioes.Secao(assentada(pl.queda(), estragar.apply(c)), s.ordem(), s.centro(), s.celulas(), s.chunks(), s.aviao()));
			Quedas.Plano estragado = new Quedas.Plano(pl.queda(), AvioesTest.com(pl.avioes(), secoes, pl.avioes().pecas(), pl.avioes().avioes()), pl.montes());
			List<String> p = soltasDeitadas(estragado, new TreeMap<>(), new TreeMap<>(), new TreeMap<>(), new TreeMap<>());
			System.out.printf(Locale.ROOT, "[medida] a prova (%s %s): %s%n", c.tipo(), como, p);
			return p;
		}
		return null;
	}

	/**
	 * O quanto o centro de massa da seção, num CHÃO PLANO, fica fora do APOIO dela (blocos; 0 dentro): o centro de massa é o meio dos
	 * cubos desenhados pesado pelo volume, cada medida ao menos 1 px (centroDeMassa, contado aqui), e o apoio, a casca dos pontos do
	 * desenho até APOIO acima do mais baixo. {o fora, a área do apoio}.
	 */
	static double[] apoio(Carro c) {
		double[] d = CenasDosAvioes.desenho(c);
		double baixo = Double.MAX_VALUE;
		for (int i = 1; i < d.length; i += 3) {
			baixo = Math.min(baixo, d[i]);
		}
		List<double[]> encostam = new ArrayList<>();
		for (int i = 0; i < d.length; i += 3) {
			if (d[i + 1] <= baixo + APOIO) {
				encostam.add(new double[] {d[i], d[i + 2]});
			}
		}
		double[] cm = centroDeMassa(c);
		List<double[]> h = cascaDoApoio(encostam);
		return new double[] {foraDaCasca(new double[] {cm[0], cm[2]}, h), area(h)};
	}

	/**
	 * O CENTRO DE MASSA da seção no giro dela (blocos, relativo ao meio: o espaço do desenho), contado aqui: o meio de cada cubo que o
	 * CarroRenderer desenha (DesenhoDoModelo.desenhado) pesado pelo volume, cada medida ao menos 1 px.
	 */
	static double[] centroDeMassa(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double e = c.tipo().escala / 16.0;
		double[] cm = new double[3];
		double v = 0;
		try {
			for (DesenhoDoModelo.Cubo k : DesenhoDoModelo.cubos(c.tipo())) {
				if (!DesenhoDoModelo.desenhado(k, c)) {
					continue;
				}
				double vol = Math.max(1, Math.abs(k.ate()[0] - k.de()[0])) * Math.max(1, Math.abs(k.ate()[1] - k.de()[1]))
						* Math.max(1, Math.abs(k.ate()[2] - k.de()[2]));
				double[] meio = k.conta((k.de()[0] + k.ate()[0]) / 2.0, (k.de()[1] + k.ate()[1]) / 2.0, (k.de()[2] + k.ate()[2]) / 2.0);
				double[] w = m.noMundo(meio[0] * e, meio[1] * e, meio[2] * e);
				for (int i = 0; i < 3; i++) {
					cm[i] += w[i] * vol;
				}
				v += vol;
			}
		} catch (java.io.IOException ex) {
			throw new java.io.UncheckedIOException(ex);
		}
		return new double[] {cm[0] / v, cm[1] / v, cm[2] / v};
	}

	/** O quanto o centro de massa fica fora do apoio num chão plano (apoio). */
	static double foraDoApoio(Carro c) {
		return apoio(c)[0];
	}

	/**
	 * O APOIO NO CHÃO DE VERDADE da queda (o topo da conta das Ruínas; o chão em degraus de bloco) {o quanto o centro de massa fica fora,
	 * a área do apoio}: o apoio é a casca dos pontos do desenho até APOIO acima do chão debaixo de cada um; sem nenhum, o fora é MAX_VALUE
	 * (a seção flutua).
	 */
	static double[] apoioNoChao(Queda q, Carro c) {
		double[] d = CenasDosAvioes.desenho(List.of(c), true);
		List<double[]> encostam = new ArrayList<>();
		for (int i = 0; i < d.length; i += 3) {
			double ch = altura(q, (int) Math.floor(d[i]), (int) Math.floor(d[i + 2]));
			if (!Double.isNaN(ch) && d[i + 1] - ch <= APOIO) {
				encostam.add(new double[] {d[i], d[i + 2]});
			}
		}
		if (encostam.isEmpty()) {
			return new double[] {Double.MAX_VALUE, 0};
		}
		double[] cm = centroDeMassa(c);
		List<double[]> h = cascaDoApoio(encostam);
		return new double[] {foraDaCasca(new double[] {c.x() + cm[0], c.z() + cm[2]}, h), area(h)};
	}

	/** A área do polígono {x, z} (0 com menos de 3 pontos). */
	static double area(List<double[]> h) {
		double area = 0;
		for (int i = 0; h.size() >= 3 && i < h.size(); i++) {
			double[] a = h.get(i);
			double[] b = h.get((i + 1) % h.size());
			area += (a[0] * b[1] - a[1] * b[0]) / 2;
		}
		return Math.abs(area);
	}

	/** A casca convexa dos pontos {x, z} (a cadeia monótona), em volta (contra o relógio, x para a direita e z para cima). */
	static List<double[]> cascaDoApoio(List<double[]> pontos) {
		List<double[]> s = new ArrayList<>(pontos);
		s.sort((a, b) -> a[0] != b[0] ? Double.compare(a[0], b[0]) : Double.compare(a[1], b[1]));
		if (s.size() < 3) {
			return s;
		}
		double[][] h = new double[2 * s.size()][];
		int k = 0;
		for (double[] q : s) {
			while (k >= 2 && giro(h[k - 2], h[k - 1], q) <= 0) {
				k--;
			}
			h[k++] = q;
		}
		for (int i = s.size() - 2, t = k + 1; i >= 0; i--) {
			double[] q = s.get(i);
			while (k >= t && giro(h[k - 2], h[k - 1], q) <= 0) {
				k--;
			}
			h[k++] = q;
		}
		return new ArrayList<>(java.util.Arrays.asList(h).subList(0, Math.max(1, k - 1)));
	}

	static double giro(double[] o, double[] a, double[] b) {
		return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
	}

	/** A distância do ponto até o segmento de 'a' a 'b' ({x, z}). */
	static double aoSegmento(double[] p, double[] a, double[] b) {
		double vx = b[0] - a[0];
		double vz = b[1] - a[1];
		double l2 = vx * vx + vz * vz;
		double t = l2 == 0 ? 0 : Math.max(0, Math.min(1, ((p[0] - a[0]) * vx + (p[1] - a[1]) * vz) / l2));
		return Math.hypot(p[0] - a[0] - vx * t, p[1] - a[1] - vz * t);
	}

	/** O quanto o ponto fica fora da casca (0 dentro; a ponta e a aresta não têm dentro). */
	static double foraDaCasca(double[] p, List<double[]> h) {
		if (h.size() == 1) {
			return Math.hypot(p[0] - h.get(0)[0], p[1] - h.get(0)[1]);
		}
		if (h.size() == 2) {
			return aoSegmento(p, h.get(0), h.get(1));
		}
		boolean dentro = true;
		double menor = Double.MAX_VALUE;
		for (int i = 0; i < h.size(); i++) {
			double[] a = h.get(i);
			double[] b = h.get((i + 1) % h.size());
			if (giro(a, b, p) < 0) {
				dentro = false;
			}
			menor = Math.min(menor, aoSegmento(p, a, b));
		}
		return dentro ? 0 : menor;
	}

	/** A pose pela rolagem: de rodas (até 45 de 0), virada (até 45 de 180) ou de lado. */
	static String pose(Carro c) {
		double r = ((c.rolagem() % 360) + 360) % 360;
		return r < 45 || r > 315 ? "rodas" : r > 135 && r < 225 ? "virada" : "lado";
	}

	/** O Carro com outra rolagem (o mesmo lugar, rumo e inclinação). */
	static Carro rolado(Carro c, float rolagem) {
		return new Carro(c.tipo(), c.x(), c.z(), c.chao(), c.rumo(), c.inclinacao(), rolagem, c.apoio(), c.cor(), c.cor2(), c.ferrugem(), c.vidro(), c.rodas(),
				c.portaAberta(), c.portaFaltando(), c.amassado(), c.extras(), c.fila(), c.semente());
	}

	/** A altura do desenho do Carro no giro dele (blocos: o ponto mais alto menos o mais baixo). */
	static double alturaDoDesenho(Carro c) {
		double[] d = CenasDosAvioes.desenho(c);
		double baixo = Double.MAX_VALUE;
		double alto = -Double.MAX_VALUE;
		for (int i = 1; i < d.length; i += 3) {
			baixo = Math.min(baixo, d[i]);
			alto = Math.max(alto, d[i]);
		}
		return alto - baixo;
	}

	/**
	 * A ALTURA DEITADA de uma seção DE LADO (a rolagem mais perto de ±90 que de 0 e de 180): a maior das duas alturas do mesmo giro rolado
	 * de volta a 90 graus (uma de rodas, a outra virada); NaN se ela não está de lado.
	 */
	static double alturaDeitada(Carro c) {
		double r = ((c.rolagem() % 360) + 360) % 360;
		if (Math.round(r / 90) % 2 == 0) {
			return Double.NaN;
		}
		return Math.max(alturaDoDesenho(rolado(c, c.rolagem() - 90)), alturaDoDesenho(rolado(c, c.rolagem() + 90)));
	}

	/** Quantas seções há no grupo de cada seção (o centro do grupo é o mesmo vetor: 1 é a seção solta). */
	static Map<double[], Integer> sozinhas(Quedas.Plano pl) {
		Map<double[], Integer> porGrupo = new java.util.IdentityHashMap<>();
		for (Avioes.Secao s : pl.avioes().secoes()) {
			porGrupo.merge(s.centro(), 1, Integer::sum);
		}
		return porGrupo;
	}

	/**
	 * As seções soltas de um plano (asSecoesSoltasFicamDeitadas) acima do limite da inclinação da forma delas, mais altas de lado que
	 * deitadas (ALTURA_DE_LADO e FOLGA_DE_LADO) ou com o centro de massa fora do apoio no chão de verdade (apoioNoChao, FORA_DO_APOIO);
	 * 'porCena' e 'porPorte' recebem {as soltas, as acima}, 'porForma' {a maior inclinação, a maior altura do desenho, as soltas, as de lado,
	 * a maior razão de lado contra deitada, o maior fora do apoio}, e 'porPose' (a forma e a pose pela rolagem) {as soltas, o maior fora do
	 * apoio, a menor área do apoio, as tombadas no chão do lugar (num chão plano não param: foraDoApoio)}.
	 */
	static List<String> soltasDeitadas(Quedas.Plano pl, Map<String, int[]> porCena, Map<String, int[]> porPorte, Map<String, double[]> porForma,
			Map<String, double[]> porPose) {
		List<String> p = new ArrayList<>();
		Avioes.Aviao a = pl.aviao();
		if (a == null) {
			return p;
		}
		Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
		Map<double[], Integer> porGrupo = sozinhas(pl);
		for (Avioes.Secao s : pl.avioes().secoes()) {
			Carro c = s.carro();
			Papel papel = papeis.get(c.tipo());
			if (porGrupo.get(s.centro()) != 1 || papel == Papel.NARIZ && "cravado".equals(a.jeito())) {
				continue;
			}
			CenasDosAvioes.FormaDaSolta f = CenasDosAvioes.forma(papel, c);
			double incl = CenasDosAvioes.inclinacao(c, f);
			double altura = alturaDoDesenho(c);
			// de lado contra deitada (o motor rola livre: a nacele é redonda, e o pilone que sai dela é curto)
			double deitada = papel == Papel.MOTOR ? Double.NaN : alturaDeitada(c);
			boolean inclinada = incl > CenasDosAvioes.INCLINACAO_MAXIMA[f.ordinal()] + 1e-3;
			if (inclinada && f == CenasDosAvioes.FormaDaSolta.EM_T && altura <= alturaDoDesenho(c.comAngulos(0, 180)) + FOLGA_DE_LADO) {
				// a deriva em T acomodada que tombou de frente ou de trás sobre a ponta da deriva (o leme caído tira o centro de massa de cima da
				// corda do profundor: CenasDosAvioes.INCLINACAO_MAXIMA) vale se fica mais baixa que de cabeça para baixo (o ⊥)
				inclinada = false;
			}
			boolean deLado = !Double.isNaN(deitada) && altura > ALTURA_DE_LADO * deitada + FOLGA_DE_LADO + 1e-6;
			double[] ap = apoioNoChao(pl.queda(), c);
			boolean semApoio = ap[0] > FORA_DO_APOIO;
			boolean acima = inclinada || deLado || semApoio;
			int[] pc = porCena.computeIfAbsent(a.jeito(), k -> new int[2]);
			int[] pp = porPorte.computeIfAbsent(a.familia(), k -> new int[2]);
			pc[0]++;
			pp[0]++;
			pc[1] += acima ? 1 : 0;
			pp[1] += acima ? 1 : 0;
			double[] pf = porForma.computeIfAbsent(f.name(), k -> new double[6]);
			pf[0] = Math.max(pf[0], incl);
			pf[1] = Math.max(pf[1], altura);
			pf[2]++;
			if (!Double.isNaN(deitada)) {
				pf[3]++;
				pf[4] = Math.max(pf[4], altura / deitada);
			}
			pf[5] = Math.max(pf[5], ap[0]);
			double[] po = porPose.computeIfAbsent(f.name() + " " + pose(c), k -> new double[] {0, 0, Double.MAX_VALUE, 0});
			po[0]++;
			po[3] += foraDoApoio(c) > FORA_DO_APOIO ? 1 : 0;
			po[1] = Math.max(po[1], ap[0]);
			po[2] = Math.min(po[2], ap[1]);
			if (semApoio) {
				p.add(String.format(Locale.ROOT, "%s (%s): a seção %s %s %s (rolagem %.0f, inclinação %.1f) com o centro de massa a %.2f fora do apoio no chão "
						+ "de verdade (a área do apoio %.2f)", nome(pl, c), a.jeito(), papel, f, pose(c), c.rolagem(), c.inclinacao(), ap[0], ap[1]));
			}
			if (inclinada) {
				p.add(String.format(Locale.ROOT, "%s (%s): a seção %s %s inclinada %.1f graus (o limite %.0f), %.1f blocos de altura", nome(pl, c), a.jeito(), papel,
						f, incl, CenasDosAvioes.INCLINACAO_MAXIMA[f.ordinal()], altura));
			}
			if (deLado) {
				p.add(String.format(Locale.ROOT, "%s (%s): a seção %s %s de lado com %.1f blocos de altura (deitada, %.1f: o limite %.1f)", nome(pl, c), a.jeito(),
						papel, f, altura, deitada, ALTURA_DE_LADO * deitada + FOLGA_DE_LADO));
			}
		}
		return p;
	}

	@Test
	void quaseTodaQuedaCabeEOFogoEDaQueda() {
		Map<String, int[]> porTipo = new TreeMap<>();
		Map<String, int[]> porChao = new TreeMap<>();
		Map<String, Integer> familias = new TreeMap<>();
		Map<String, Integer> recusas = new TreeMap<>();
		int secoes = 0;
		int pecas = 0;
		int miudos = 0;
		int montes = 0;
		int meioCobertas = 0;
		int objetosSoltos = 0;
		List<String> p = new ArrayList<>();
		Map<String, Integer> saidas = new TreeMap<>();
		for (int i = 0; i < PLANOS.size(); i++) {
			Quedas.Plano pl = PLANOS.get(i);
			Queda q = pl.queda();
			int[] c = porTipo.computeIfAbsent(q.tipo().name(), k -> new int[2]);
			c[0]++;
			int[] ch = porChao.computeIfAbsent(CHAO_DO_PLANO.get(i) + " " + q.tipo().name(), k -> new int[2]);
			int[] cp = porChao.computeIfAbsent(CHAO_DO_PLANO.get(i) + " " + q.porte(), k -> new int[2]);
			ch[0]++;
			cp[0]++;
			pl.avioes().recusas().forEach((k, v) -> recusas.merge(k, v, Integer::sum));
			Avioes.Aviao a = pl.aviao();
			if (a == null) {
				continue;
			}
			if (daCena(q.tipo(), a.jeito())) {
				c[1]++;
				ch[1]++;
				cp[1]++;
			} else {
				saidas.merge(q.tipo() + " " + a.jeito(), 1, Integer::sum);
			}
			familias.merge(a.familia(), 1, Integer::sum);
			if (a.fogo() != q.raioDoFogo() > 0) {
				p.add(q + ": o fogo do avião não é o da queda");
			}
			if (!a.familia().equals(q.porte())) {
				p.add(q + ": a família " + a.familia() + " no lugar do porte");
			}
			if (a.fogo()) {
				for (Avioes.Secao s : pl.avioes().secoes()) {
					if (s.carro().ferrugem() != PinturasDeAviao.QUEIMADO && s.carro().ferrugem() != PinturasDeAviao.DESTROCO) {
						p.add(q + ": a seção " + s.carro().tipo() + " de um avião com fogo sem o queimado nem o destroço");
					}
				}
			}
			secoes += pl.avioes().secoes().size();
			pecas += pl.avioes().pecas().size();
			miudos += pl.avioes().miudos().size();
			montes += pl.montes().size();
			// as meio cobertas: as seções soltas e as peças com um monte em volta
			Map<double[], Integer> porGrupo = new java.util.IdentityHashMap<>();
			for (Avioes.Secao s : pl.avioes().secoes()) {
				porGrupo.merge(s.centro(), 1, Integer::sum);
			}
			List<Set<Long>> soltos = new ArrayList<>();
			for (Avioes.Secao s : pl.avioes().secoes()) {
				if (porGrupo.get(s.centro()) == 1) {
					soltos.add(s.celulas());
				}
			}
			for (Avioes.PecaSolta s : pl.avioes().pecas()) {
				soltos.add(s.celulas());
			}
			for (Set<Long> cels : soltos) {
				objetosSoltos++;
				boolean coberta = false;
				for (Quedas.Monte k : pl.montes()) {
					for (long cel : cels) {
						coberta |= Math.abs(BlockPos.getX(cel) - k.x()) <= 1 && Math.abs(BlockPos.getZ(cel) - k.z()) <= 1;
					}
				}
				meioCobertas += coberta ? 1 : 0;
			}
		}
		int sorteadas = PLANOS.size();
		int postas = 0;
		for (int[] c : porTipo.values()) {
			postas += c[1];
		}
		StringBuilder t = new StringBuilder();
		porTipo.forEach((k, c) -> t.append(k).append(' ').append(c[1]).append(" de ").append(c[0]).append("; "));
		StringBuilder tc = new StringBuilder();
		porChao.forEach((k, c) -> tc.append(k).append(' ').append(c[1]).append(" de ").append(c[0]).append("; "));
		System.out.printf(Locale.ROOT, "[medida] couberam na cena do tipo %d de %d quedas (%s); por chão, por tipo e por porte: %s; na saída %s; as famílias %s; %d "
				+ "seções, %d peças, %d miúdos, %d montes; meio cobertas %d de %d soltas; as recusas %s%n", postas, sorteadas, t, tc, saidas, familias, secoes, pecas,
				miudos, montes, meioCobertas, objetosSoltos, recusas);
		semProblemas("o fogo e a família", p);
		// nenhuma cicatriz vazia: toda queda tem o avião da cena do tipo ou o da saída (o chão das Ruínas já tem o sulco e o fogo)
		semProblemas("as cicatrizes vazias", cicatrizesVazias(PLANOS));
		assertTrue(postas >= 0.85 * sorteadas, "couberam " + postas + " de " + sorteadas);
		for (Map.Entry<String, int[]> e : porTipo.entrySet()) {
			assertTrue(e.getValue()[1] >= 0.6 * e.getValue()[0], e.getKey() + ": couberam " + e.getValue()[1] + " de " + e.getValue()[0]);
		}
		// no relevo (o chão do jogo), cada tipo e cada porte também (a regra dos assentos: o caminho segue o chão, o assento é plano)
		for (Map.Entry<String, int[]> e : porChao.entrySet()) {
			if (e.getKey().startsWith("relevo ") && e.getValue()[0] >= 10) {
				assertTrue(e.getValue()[1] >= 0.8 * e.getValue()[0], e.getKey() + ": couberam " + e.getValue()[1] + " de " + e.getValue()[0]);
			}
		}
		// meio cobertas: a chance de cada seção solta e peça (35%); a conta daqui conta também o vizinho encostado no monte de outro (mais) e
		// perde as que não acharam célula livre em volta (menos): a faixa de 0,6 a 1,4 vezes a chance
		assertTrue(meioCobertas <= 1.4 * objetosSoltos * Quedas.MEIO_COBERTA, "meio cobertas demais: " + meioCobertas + " de " + objetosSoltos);
		assertTrue(meioCobertas >= 0.6 * objetosSoltos * Quedas.MEIO_COBERTA, "meio cobertas de menos: " + meioCobertas + " de " + objetosSoltos);
		assertTrue(msPorQueda < 300, "a conta das cenas: " + msPorQueda + " ms por queda");
	}

	/** O avião deste jeito é o da cena do tipo (a barriga: o partido, ou o capotado dos pequenos)? O resto é a saída. */
	static boolean daCena(Tipo t, String jeito) {
		return switch (t) {
			case QUEDA -> jeito.equals("queda");
			case BARRIGA -> jeito.equals("partido") || jeito.equals("capotado");
			case NARIZ -> jeito.equals("cravado");
			default -> jeito.equals("cauda_de_pe");
		};
	}

	/** As quedas sem nada posto (sem o avião da cena nem o da saída): a marca no chão sem nenhum destroço. */
	static List<String> cicatrizesVazias(List<Quedas.Plano> planos) {
		List<String> p = new ArrayList<>();
		for (Quedas.Plano pl : planos) {
			if (pl.aviao() == null || pl.avioes().secoes().isEmpty() && pl.avioes().pecas().isEmpty() && pl.avioes().miudos().isEmpty()) {
				p.add(pl.queda() + ": nada posto (as recusas " + pl.avioes().recusas() + ")");
			}
		}
		return p;
	}

	/**
	 * A SAÍDA (Quedas.calcular de PELO_DESTROCADO e de PELAS_PECAS: a cena do tipo pulada de propósito, como se não coubesse): o
	 * destroçado de saída ao longo do caminho de cada tipo, e só as peças e os miúdos, no mesmo contrato das cenas (tudo) e com algo
	 * posto em toda queda. A prova: o plano sem nada é pego.
	 */
	@Test
	void aSaidaCabeQuandoACenaDoTipoNaoCabe() {
		List<String> p = new ArrayList<>();
		Map<String, Integer> jeitos = new TreeMap<>();
		List<Quedas.Plano> forcados = new ArrayList<>();
		Map<Tipo, Integer> porTipo = new TreeMap<>();
		for (Quedas.Plano pl : PLANOS) {
			Queda q = pl.queda();
			// até 6 de cada tipo, pelas duas saídas
			if (porTipo.merge(q.tipo(), 1, Integer::sum) > 6) {
				continue;
			}
			for (int desde : new int[] {Quedas.PELO_DESTROCADO, Quedas.PELAS_PECAS}) {
				Quedas.Plano f = Quedas.calcular(q, MUNDO, desde);
				forcados.add(f);
				p.addAll(tudo(f));
				Avioes.Aviao a = f.aviao();
				jeitos.merge(q.tipo() + " " + (a == null ? "nada" : a.jeito() + " D" + a.grau()), 1, Integer::sum);
				if (a != null && desde == Quedas.PELAS_PECAS && !f.avioes().secoes().isEmpty()) {
					p.add(q + ": só as peças com uma seção");
				}
				if (a != null && a.grau() != 3) {
					p.add(q + ": a saída com o grau " + a.grau());
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a saída forçada: %d planos (as duas saídas de até 6 quedas de cada tipo); os jeitos %s%n", forcados.size(), jeitos);
		semProblemas("a saída", p);
		semProblemas("a saída, as cicatrizes vazias", cicatrizesVazias(forcados));
		// a prova: o plano sem o avião (as seções, as peças e o resumo tirados) é pego
		Quedas.Plano um = forcados.get(0);
		Quedas.Plano vazio = new Quedas.Plano(um.queda(), AvioesTest.com(um.avioes(), List.of(), List.of(), List.of()), List.of());
		assertFalse(cicatrizesVazias(List.of(vazio)).isEmpty());
	}

	// ============================================================================================== o chunk que monta o plano

	/**
	 * O CHUNK QUE MONTA O PLANO paga as medidas dele (a revisão de 09/10/2026): o Estacionar monta o plano de uma queda no primeiro chunk
	 * que chega a 2 blocos dela (o Quedas.perto), e esse chunk paga, de uma vez, as medidas do chão cru que o plano pede (o teto do campo
	 * das Ruínas, sob demanda, guardado na queda: Queda.medidasDoCampo) e as dele mesmo (o ChaoDaQueda: os cantos das células do chunk e
	 * as colunas que eles não certificam; ~2 ms cada no jogo). Nas quedas do mundo vazio no relevo e no serrilhado, uma segunda cópia de
	 * cada (a conta é determinística: o doMundoVazio de novo, com outro chão cru guardado), sem o plano, com o chão inteiro pedido chunk a
	 * chunk (q.alvo, como o ChaoDaQueda e o QuedasDoMundoTest.oTetoDoCampoEOCusto): o chunk que monta o plano paga até as medidas do
	 * plano (as do medir(), na primeira cópia) mais o pior chunk da segunda (com o plano antes, o chunk pede o mesmo ou menos). Depois, o
	 * plano montado na segunda cópia não mede mais nada: as medidas dele são do chão da queda (entram nas do chão inteiro). Os dois
	 * limites sabem falhar: o primeiro chunk acima de PIOR_CHUNK_COM_O_PLANO no relevo, e o plano que mede fora do chão da queda.
	 */
	@Test
	void oChunkQueMontaOPlanoPagaAsMedidasDele() {
		StringBuilder t = new StringBuilder();
		long piorNoRelevo = 0;
		for (String chao : List.of("relevo", "serrilhado")) {
			Greide.Chao g = chao.equals("relevo") ? RelevoDeMentira::chao : RelevoDeMentira::serrilhado;
			List<long[]> doPlano = DO_PLANO_POR_QUEDA.get(chao);
			List<Queda> copias = doMundoVazio(g, 25, 300);
			assertEquals(doPlano.size(), copias.size(), chao + ": as mesmas quedas nas duas cópias");
			long somaDoPlano = 0;
			long maiorPlano = 0;
			long piorChunk = 0;
			long primeiro = 0;
			long somaDoPrimeiro = 0;
			String qual = "";
			List<String> foraDoChao = new ArrayList<>();
			Map<String, long[]> porPorte = new TreeMap<>();
			for (int i = 0; i < copias.size(); i++) {
				Queda q = copias.get(i);
				assertEquals(doPlano.get(i)[0], q.semente(), chao + ": a mesma queda nas duas cópias");
				assertEquals(0, q.medidasDoCampo(), q + ": a cópia nova não mediu nada do chão ainda");
				long plano = doPlano.get(i)[1];
				int[] c = q.caixa();
				long piorDaQueda = 0;
				for (int x0 = Math.floorDiv(c[0], 16) * 16; x0 <= c[2]; x0 += 16) {
					for (int z0 = Math.floorDiv(c[1], 16) * 16; z0 <= c[3]; z0 += 16) {
						long antes = q.medidasDoCampo();
						for (int x = x0; x < x0 + 16; x++) {
							for (int z = z0; z < z0 + 16; z++) {
								if (q.noChao(x, z)) {
									q.alvo(x, z, 64);
								}
							}
						}
						piorDaQueda = Math.max(piorDaQueda, q.medidasDoCampo() - antes);
					}
				}
				long doChaoInteiro = q.medidasDoCampo();
				Quedas.calcular(q, MUNDO);
				if (q.medidasDoCampo() != doChaoInteiro) {
					foraDoChao.add(q + ": o plano mediu " + (q.medidasDoCampo() - doChaoInteiro) + " fora do chão inteiro");
				}
				somaDoPlano += plano;
				maiorPlano = Math.max(maiorPlano, plano);
				long[] pp = porPorte.computeIfAbsent(q.porte(), k -> new long[3]);
				pp[0]++;
				pp[1] += plano + piorDaQueda;
				pp[2] = Math.max(pp[2], plano + piorDaQueda);
				piorChunk = Math.max(piorChunk, piorDaQueda);
				somaDoPrimeiro += plano + piorDaQueda;
				if (plano + piorDaQueda > primeiro) {
					primeiro = plano + piorDaQueda;
					qual = q.porte() + " " + q.tipo();
				}
			}
			int n = Math.max(1, copias.size());
			t.append(String.format(Locale.ROOT, "%s (%d quedas): o plano %.0f medidas por queda (a maior %d), o pior chunk sem o plano %d, o chunk que monta o "
					+ "plano até %d (%.0f ms; %s; a média %.0f); ", chao, copias.size(), (double) somaDoPlano / n, maiorPlano, piorChunk, primeiro, primeiro * 2.0,
					qual, (double) somaDoPrimeiro / n));
			t.append("por porte, a média e o maior do chunk que monta o plano: ");
			porPorte.forEach((k, v) -> t.append(String.format(Locale.ROOT, "%s %.0f e %d; ", k, (double) v[1] / v[0], v[2])));
			semProblemas(chao + ": o plano mede só o chão da queda", foraDoChao);
			assertTrue(maiorPlano > 0, chao + ": o plano não mediu nada (o teto do campo sem o chão cru?)");
			if (chao.equals("relevo")) {
				piorNoRelevo = primeiro;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o chunk que monta o plano das cenas (as medidas do chão cru, ~2 ms cada no jogo): %s%n", t);
		assertTrue(piorNoRelevo <= PIOR_CHUNK_COM_O_PLANO, "o chunk que monta o plano pede " + piorNoRelevo + " medidas no relevo");
	}

	// ============================================================================================== a ordem dos chunks

	@Test
	void aOrdemDosChunksNaoMudaNada() {
		// o mundo de novo (outra instância de tudo), os chunks em volta das quedas embaralhados: o mesmo que as quedas do primeiro põem
		Rodovias outro = ComposicoesTest.mundo(SAL);
		List<int[]> chunks = new ArrayList<>();
		Map<String, Set<Object>> antes = new HashMap<>();
		int k = 0;
		for (Quedas.Plano pl : DO_MUNDO) {
			if (pl.aviao() == null || k++ >= 4) {
				continue;
			}
			int[] c = pl.queda().caixa();
			for (int x = Math.floorDiv(c[0], 16) * 16; x <= c[2]; x += 16) {
				for (int z = Math.floorDiv(c[1], 16) * 16; z <= c[3]; z += 16) {
					chunks.add(new int[] {x, z});
				}
			}
		}
		assertTrue(chunks.size() > 50, "poucos chunks: " + chunks.size());
		for (int[] ch : chunks) {
			Set<Object> s = new HashSet<>();
			for (Quedas.Plano pl : DO_MUNDO) {
				Quedas.NoChunk n = Quedas.noChunk(pl, ch[0], ch[1], ch[0] + 15, ch[1] + 15);
				s.addAll(AvioesTest.doChunk(n.avioes()));
				s.addAll(n.montes());
			}
			antes.put(ch[0] + "," + ch[1], s);
		}
		Quedas.esquecer();
		List<int[]> embaralhados = new ArrayList<>(chunks);
		Collections.shuffle(embaralhados, new Random(9));
		int iguais = 0;
		int objetos = 0;
		for (int[] ch : embaralhados) {
			Quedas.NoChunk n = Quedas.perto(outro, ch[0], ch[1], ch[0] + 15, ch[1] + 15);
			Set<Object> s = new HashSet<>(AvioesTest.doChunk(n.avioes()));
			s.addAll(n.montes());
			assertEquals(antes.get(ch[0] + "," + ch[1]), s, "o chunk " + ch[0] + ", " + ch[1]);
			iguais++;
			objetos += s.size();
		}
		System.out.printf(Locale.ROOT, "[medida] a ordem dos chunks: %d chunks iguais, %d coisas postas (o mundo %d de novo, embaralhado)%n", iguais, objetos,
				SAL);
		assertTrue(objetos > 0);
		// a prova: o mesmo chunk com as quedas de outro mundo não dá o mesmo
		Quedas.esquecer();
		Rodovias terceiro = ComposicoesTest.mundo(22);
		boolean diferente = false;
		for (int[] ch : chunks) {
			Quedas.NoChunk n = Quedas.perto(terceiro, ch[0], ch[1], ch[0] + 15, ch[1] + 15);
			Set<Object> s = new HashSet<>(AvioesTest.doChunk(n.avioes()));
			s.addAll(n.montes());
			diferente |= !s.equals(antes.get(ch[0] + "," + ch[1]));
		}
		assertTrue(diferente);
		Quedas.esquecer();
	}

	/**
	 * O HASH DE ANTES DO M4A2h (10/10/2026; o plano do M4A2h, 5.1, e a crítica, 8): os planos das 940 quedas do ermo deste teste (as 57 do mundo
	 * 11 e as 883 do mundo vazio, no relevo, no suave e no serrilhado: docs/arquitetura/13-os-avioes.md, "Medido", a junção), tirados no main
	 * antes de qualquer mudança da queda na metrópole: a queda, o avião, as seções, as peças, os miúdos, os fogos, as células e os montes
	 * (HashDeAntes, das Ruínas). A queda na metrópole não pode mudar o ermo (a parte d do M4A2h, teste 8).
	 * <p>
	 * ⛑ 17/10/2026 (a atualização de variação, a frente 1V; a crítica do plano, ponto 5): a roda de avião e a perna de um eixo deitam (as peças do
	 * ermo saem do mesmo CenasDosAvioes.pedido); o de antes, 0xC8EF658C126AC1E1L, sai de novo com a rolagem de antes (a prova no
	 * AvioesDeAntesTest.aRodaDePeDaOsNumerosDeAntes).
	 */
	static final long HASH_DOS_PLANOS_DE_ANTES = 0xCD6E377C69857F99L;

	/** O hash dos planos, na ordem. */
	static long hashDosPlanos(List<Quedas.Plano> planos) {
		long[] partes = new long[planos.size()];
		for (int i = 0; i < planos.size(); i++) {
			Quedas.Plano pl = planos.get(i);
			partes[i] = com.devilsden.ruinas.cidade.HashDeAntes.hash(pl.queda(), pl.queda().semente(), pl.avioes().avioes(), pl.avioes().secoes(),
					pl.avioes().pecas(), pl.avioes().miudos(), pl.avioes().fogos(), pl.avioes().celulas(), pl.montes());
		}
		return com.devilsden.ruinas.cidade.HashDeAntes.hash(partes);
	}

	@Test
	void osPlanosDoErmoSaoOsDeAntes() {
		long h = hashDosPlanos(PLANOS);
		System.out.printf(Locale.ROOT, "[medida] o hash dos planos das %d quedas do ermo: 0x%016XL (o de antes do M4A2h: 0x%016XL)%n", PLANOS.size(), h,
				HASH_DOS_PLANOS_DE_ANTES);
		assertEquals(940, PLANOS.size(), "as quedas do ermo deste teste mudaram");
		assertEquals(HASH_DOS_PLANOS_DE_ANTES, h, "os planos das quedas do ermo mudaram");
		// a prova: os mesmos planos sem o último dão outro hash
		assertTrue(hashDosPlanos(PLANOS.subList(0, PLANOS.size() - 1)) != h);
	}

	/**
	 * O ERMO NÃO MUDA COM A ORDEM DA CIDADE (M4A2h-d, 10/10/2026; o plano do M4A2h, 5.5, teste 8): o destroçado ganhou a ordem dos papéis
	 * como parâmetro (a da cidade: QuedasNaMetropole.ordem, os motores na frente, de 0,85 a 1,15), e o ermo segue com a de sempre (o hash
	 * de antes, aqui e no osPlanosDoErmoSaoOsDeAntes). A prova: as quedas do destroçado (o tipo QUEDA) com a ordem da cidade dão outros
	 * planos.
	 */
	@Test
	void oErmoNaoMudaComAOrdemDaCidade() {
		assertEquals(HASH_DOS_PLANOS_DE_ANTES, hashDosPlanos(PLANOS), "o ermo mudou");
		// os números da junção (doc 13, "Medido", a junção): 935 de 940 na cena do tipo (as outras, na saída)
		int naCena = 0;
		for (Quedas.Plano pl : PLANOS) {
			Avioes.Aviao a = pl.aviao();
			naCena += a != null && !a.jeito().equals(Quedas.DESTROCADO_DE_SAIDA) && !a.jeito().equals(Quedas.SO_AS_PECAS) ? 1 : 0;
		}
		assertEquals(935, naCena, "as quedas do ermo na cena do tipo");
		List<Quedas.Plano> comACidade = new ArrayList<>();
		int trocadas = 0;
		int diferentes = 0;
		for (int i = 0; i < PLANOS.size(); i++) {
			Quedas.Plano pl = PLANOS.get(i);
			if (pl.queda().tipo() != Tipo.QUEDA || trocadas >= 20) {
				comACidade.add(pl);
				continue;
			}
			trocadas++;
			long mundoDoPlano = i < DO_MUNDO.size() ? Avioes.mundo(mundo) : MUNDO;
			Quedas.Plano outro = Quedas.calcular(pl.queda(), mundoDoPlano, Quedas.PELA_CENA, QuedasNaMetropole::ordem);
			diferentes += hashDosPlanos(List.of(outro)) != hashDosPlanos(List.of(pl)) ? 1 : 0;
			comACidade.add(outro);
		}
		System.out.printf(Locale.ROOT, "[medida] o ermo com a ordem da cidade (a prova do teste 8 da parte d): %d quedas do destroçado trocadas, %d planos diferentes%n",
				trocadas, diferentes);
		assertTrue(trocadas > 0 && diferentes > 0, "a prova: a ordem da cidade não mudou nenhum destroçado");
		assertTrue(hashDosPlanos(comACidade) != HASH_DOS_PLANOS_DE_ANTES, "a prova: o hash não viu a ordem da cidade");
	}
}
