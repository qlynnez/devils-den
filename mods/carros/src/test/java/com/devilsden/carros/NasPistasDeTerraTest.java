package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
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
import java.util.function.Function;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Avioes.Contexto;
import com.devilsden.carros.AvioesTest.Altura;
import com.devilsden.carros.AvioesTest.Obj;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.PlantaDaPista;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import net.minecraft.core.BlockPos;

/**
 * OS TECO-TECOS DAS PISTAS DE TERRA (M4A2g, 09/10/2026; NasPistasDeTerra): em pistas sintéticas (montadas pelo Pistas.montar num mundo vazio,
 * o chão plano: H 64, os eixos, os tamanhos, os lados e os hangares sorteados) e nas pistas de um mundo de teste (o ComposicoesTest: o
 * Rodovias de verdade), confere o contrato dos aviões dos aeroportos (o AvioesTest) com o chão da pista (ChaoDaPistaDeTerra) e imprime as
 * medidas ([medida], em docs/arquitetura/13-os-avioes.md, a parte g):
 * - um dono por célula, o bloco do meio, nenhuma listra; nada se encosta, nem na mobília da pista (a biruta, os postes, os pneus, os
 *   tambores); nada no lote (menos o avião do hangar, fora do desenho dele), nada fora do núcleo (o chão que a conta não sabe), nada dentro
 *   do chão; nada flutua nem entra no chão (o desenho, contra a altura de verdade: no lote, o piso + 1; fora, o topo de cima das duas
 *   hipóteses da planta + 1), os apoios no chão; o fogo só no chão firme do núcleo, fora do lote (o esmagado, no piso dele) e da duna;
 * - só o teco-teco e o bimotor; quantos aviões por pista contra as chances (a pista vazia a ±3σ); quase todo avião sorteado cabe;
 * - a ordem dos chunks não muda nada (o mundo de teste) e a conta dá o mesmo duas vezes; o custo por pista;
 * - desde a integração do M4A2f e g (09/10/2026), os sais dos aviões do mod Carros não se repetem (as pistas e as quedas pegaram o mesmo).
 * Cada conferência tem a prova (o dado estragado reprova).
 */
class NasPistasDeTerraTest {
	private static final int SINTETICAS = 80;
	private static final long MUNDO = 12345;
	static final List<PlantaDaPista> PLANTAS = new ArrayList<>();
	static final List<Avioes.Plano> PLANOS = new ArrayList<>();
	private static final Map<Predio, Volume> VOLUMES = new IdentityHashMap<>();
	private static double msPorPista;

	@BeforeAll
	static void medir() {
		Povoados vazio = new Povoados(77, (x, z) -> true);
		Desgaste desgaste = new Desgaste(vazio);
		Random r = new Random(31);
		long tempo = 0;
		for (int k = 0; k < SINTETICAS; k++) {
			PlantaDaPista p = PlantaDaPista.de(sintetica(r), vazio, desgaste, List.of());
			PLANTAS.add(p);
			long t0 = System.nanoTime();
			PLANOS.add(NasPistasDeTerra.calcular(p, MUNDO, volumes(p)));
			tempo += System.nanoTime() - t0;
		}
		msPorPista = tempo / 1e6 / SINTETICAS;
	}

	@AfterAll
	static void soltar() {
		PLANTAS.clear();
		PLANOS.clear();
		VOLUMES.clear();
		NasPistasDeTerra.esquecer();
		Avioes.esquecer();
		CenasDosAvioes.soltar();
		DesenhoDoModelo.soltar();
	}

	/** O desenho do hangarzinho (o Volume do Arquiteto com a explosão do desabamento), guardado. */
	static Function<Predio, Volume> volumes(PlantaDaPista p) {
		return q -> VOLUMES.computeIfAbsent(q, k -> Arquiteto.projetar(k, p.explosoes()));
	}

	/**
	 * Uma pista sintética: a vila em (0, 0), a pista a 600 dela num ângulo qualquer, os tamanhos, o lado e o arranjo (o hangarzinho do outro
	 * lado da pista em 20%, os recuos no pátio) sorteados, H 64.
	 */
	static Pistas.Sitio sintetica(Random r) {
		Povoado vila = new Povoado(Povoados.Tipo.VILA, 0, 0, 120, r.nextLong());
		double rumo = r.nextDouble() * 2 * Math.PI;
		double angulo = r.nextDouble() * 2 * Math.PI;
		int comprimento = 320 + 32 * r.nextInt(6);
		int meia = 7 + r.nextInt(3);
		int largura = 52 + r.nextInt(17);
		int fundo = 30 + r.nextInt(9);
		int[][] hangares = {{14, 12}, {16, 12}, {16, 14}, {18, 14}};
		double limite = comprimento / 2.0 - largura / 2.0 - 6;
		double uPatio = (r.nextDouble() * 2 - 1) * limite;
		int lado = r.nextBoolean() ? 1 : -1;
		int[] hangar = hangares[r.nextInt(4)];
		int ladoDoHangar = r.nextBoolean() ? 1 : -1;
		Pistas.Arranjo arranjo = new Pistas.Arranjo(r.nextDouble() < 0.2, false, r.nextDouble(), r.nextDouble(), r.nextDouble(), false, 0);
		return Pistas.montar(vila, 600 * Math.cos(rumo) + 0.37, 600 * Math.sin(rumo) + 0.61, angulo, lado, comprimento, meia, uPatio, largura, fundo,
				hangar, ladoDoHangar, arranjo, List.of(), 64, 130, 0, 0, Pistas.semente(vila));
	}

	// ============================================================================================== as conferências

	static String nome(Avioes.Plano pl, Obj o) {
		Avioes.Aviao a = pl.avioes().get(o.aviao());
		Carro c = o.c();
		return String.format(Locale.ROOT, "avião %d (%s D%d %s %s): %s em (%.2f, %.2f, %.2f)", o.aviao(), a.cena(), a.grau(), a.jeito(), a.familia(),
				c.tipo(), c.x(), c.chao(), c.z());
	}

	/** O lugar do avião: o hangarzinho e o desenho dele (o avião do hangar), ou fora. */
	static Contexto contexto(PlantaDaPista p, Avioes.Aviao a) {
		return a.cena() == Avioes.Cena.HANGAR ? new Contexto(p.hangar(), volumes(p).apply(p.hangar()), false) : Contexto.FORA;
	}

	/** A ALTURA DE VERDADE do chão (a conta daqui): no lote, o piso + 1; fora, o topo de cima das duas hipóteses + 1; NaN fora do núcleo. */
	static Altura alturaReal(PlantaDaPista p) {
		return (x, z) -> {
			if (p.hangar().contem(x, z)) {
				return p.hangar().piso() + 1;
			}
			int[] c = p.chaoDoAviao(x, z);
			return c == null ? Double.NaN : c[1] + 1;
		};
	}

	/** AS CÉLULAS: um dono por célula, dentro da pegada, a coluna do meio, a peça com a pegada inteira, nenhuma listra; os miúdos sozinhos. */
	static List<String> celulas(PlantaDaPista p, Avioes.Plano pl) {
		List<String> problemas = new ArrayList<>();
		ChaoDaPistaDeTerra chao = new ChaoDaPistaDeTerra(p);
		Map<Long, Integer> dono = new HashMap<>();
		List<Obj> os = AvioesTest.objetos(pl);
		Map<Integer, Set<Long>> doGrupo = new HashMap<>();
		for (Obj o : os) {
			Set<Long> g = doGrupo.computeIfAbsent(o.grupo(), k -> new HashSet<>());
			for (Pegada.Celula cel : Pegada.celulas(o.c())) {
				g.add(AvioesTest.coluna(cel.x(), cel.z()));
			}
		}
		for (int i = 0; i < os.size(); i++) {
			Obj o = os.get(i);
			Set<Long> pegada = new HashSet<>();
			Set<Long> colunas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(o.c())) {
				int[] k = chao.coluna(cel.x(), cel.z());
				if (k == null || cel.y() > k[0]) {
					pegada.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
				}
				colunas.add(AvioesTest.coluna(cel.x(), cel.z()));
			}
			boolean meio = false;
			for (long k : o.cels()) {
				Integer antes = dono.put(k, i);
				if (antes != null) {
					problemas.add(nome(pl, o) + ": a célula " + AvioesTest.ponto(k) + " também é de " + nome(pl, os.get(antes)));
				}
				if (!pegada.contains(k)) {
					problemas.add(nome(pl, o) + ": a célula " + AvioesTest.ponto(k) + " fora da pegada");
				}
				meio |= BlockPos.getX(k) == o.c().mestreX() && BlockPos.getZ(k) == o.c().mestreZ();
			}
			if (!meio) {
				problemas.add(nome(pl, o) + ": sem célula na coluna do meio");
			}
			problemas.addAll(AvioesTest.listras(nome(pl, o), o.c(), o.peca() ? colunas : doGrupo.get(o.grupo())));
		}
		for (Avioes.Miudo m : pl.miudos()) {
			if (dono.containsKey(Montagem.chave(m.x(), m.y(), m.z()))) {
				problemas.add("o miúdo em (" + m.x() + ", " + m.y() + ", " + m.z() + ") na célula de um objeto");
			}
		}
		return problemas;
	}

	/** NADA SE ENCOSTA: os grupos diferentes a FOLGA (menos o escombro em cima do esmagado) e a mobília da pista (e as 'extras') a 0,05. */
	static List<String> encostos(PlantaDaPista p, Avioes.Plano pl, List<CaixaAlta> extras) {
		List<String> problemas = new ArrayList<>();
		ChaoDaPistaDeTerra chao = new ChaoDaPistaDeTerra(p);
		List<Obj> os = AvioesTest.objetos(pl);
		List<CaixaAlta> ks = new ArrayList<>();
		for (Obj o : os) {
			ks.add(CaixaAlta.de(o.c()));
		}
		for (int i = 0; i < os.size(); i++) {
			for (int j = i + 1; j < os.size(); j++) {
				Obj a = os.get(i);
				Obj b = os.get(j);
				boolean pode = a.aviao() == b.aviao() && (AvioesTest.escombroEmCima(pl, a, chao) || AvioesTest.escombroEmCima(pl, b, chao));
				if (a.grupo() != b.grupo() && !pode && ks.get(i).cruza(ks.get(j), Avioes.FOLGA - 1e-6)) {
					problemas.add(nome(pl, a) + " encosta em " + nome(pl, b));
				}
			}
			double[] e = ks.get(i).caixa().envelope();
			List<CaixaAlta> mobilia = new ArrayList<>(chao.mobilia((int) Math.floor(e[0]) - 1, (int) Math.floor(e[1]) - 1, (int) Math.floor(e[2]) + 1,
					(int) Math.floor(e[3]) + 1));
			mobilia.addAll(extras);
			for (CaixaAlta m : mobilia) {
				if (ks.get(i).cruza(m, 0.05 - 1e-6)) {
					problemas.add(nome(pl, os.get(i)) + " encosta na mobília em (" + m.caixa().x() + ", " + m.caixa().z() + ")");
				}
			}
		}
		return problemas;
	}

	/** AS COLUNAS: nenhuma célula no lote (menos o avião do hangar, fora do desenho dele), fora do núcleo ou dentro do chão. */
	static List<String> colunas(PlantaDaPista p, Avioes.Plano pl) {
		List<String> problemas = new ArrayList<>();
		ChaoDaPistaDeTerra chao = new ChaoDaPistaDeTerra(p);
		for (Obj o : AvioesTest.objetos(pl)) {
			Contexto ctx = contexto(p, pl.avioes().get(o.aviao()));
			for (long k : o.cels()) {
				int x = BlockPos.getX(k);
				int y = BlockPos.getY(k);
				int z = BlockPos.getZ(k);
				boolean noHangar = ctx.hangar() != null && ctx.hangar().contem(x, z);
				if (!p.noNucleo(x, z) || p.hangar().contem(x, z) && !noHangar) {
					problemas.add(nome(pl, o) + ": a célula " + AvioesTest.ponto(k) + " fora do núcleo ou no lote");
				} else if (noHangar && !Avioes.livreNoHangar(ctx.hangar(), ctx.volume(), x, y, z)) {
					problemas.add(nome(pl, o) + ": a célula " + AvioesTest.ponto(k) + " no desenho do hangar");
				} else {
					int[] c = chao.coluna(x, z);
					if (c != null && y <= c[0]) {
						problemas.add(nome(pl, o) + ": a célula " + AvioesTest.ponto(k) + " dentro do chão");
					}
				}
			}
		}
		for (Avioes.Miudo m : pl.miudos()) {
			int[] c = p.chaoDoAviao(m.x(), m.z());
			if (c == null || c[0] != c[1] || m.y() != c[1] + 1 || !p.firme(m.x(), m.z()) || p.hangar().contem(m.x(), m.z())) {
				problemas.add("o miúdo em (" + m.x() + ", " + m.y() + ", " + m.z() + ") fora do chão firme");
			}
		}
		return problemas;
	}

	/**
	 * NADA FLUTUA NEM ENTRA NO CHÃO, pelo desenho (a regra do AvioesTest.noChao): o ponto mais baixo de cada grupo rígido e de cada peça a
	 * -ENTRA..TOCA da altura de verdade ('altura'), só no firme (ou no piso de pé do hangar), e a face de baixo a até VAO_DA_PECA.
	 */
	static List<String> noChao(PlantaDaPista p, Avioes.Plano pl, Altura altura) {
		List<String> problemas = new ArrayList<>();
		ChaoDaPistaDeTerra chao = new ChaoDaPistaDeTerra(p);
		Map<Integer, List<Obj>> grupos = new TreeMap<>();
		for (Obj o : AvioesTest.objetos(pl)) {
			if (!AvioesTest.escombroEmCima(pl, o, chao)) {
				grupos.computeIfAbsent(o.grupo(), k -> new ArrayList<>()).add(o);
			}
		}
		for (List<Obj> g : grupos.values()) {
			Map<Long, Double> menor = new HashMap<>();
			double maisBaixo = Double.MAX_VALUE;
			for (Obj o : g) {
				for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(o.c())) {
					double[] w = k.p();
					menor.merge(AvioesTest.coluna((int) Math.floor(w[0]), (int) Math.floor(w[2])), w[1], Math::min);
					maisBaixo = Math.min(maisBaixo, w[1]);
				}
			}
			String quem = nome(pl, g.get(0)) + (g.size() > 1 ? " e o grupo dele (" + g.size() + ")" : "");
			Contexto ctx = contexto(p, pl.avioes().get(g.get(0).aviao()));
			double vao = Double.MAX_VALUE;
			for (Map.Entry<Long, Double> e : menor.entrySet()) {
				int x = (int) (e.getKey() >> 32);
				int z = (int) (long) e.getKey().longValue();
				double v = e.getValue() - altura.em(x, z);
				if (Double.isNaN(v)) {
					problemas.add(quem + ": em cima do chão que a conta não sabe em (" + x + ", " + z + ")");
					continue;
				}
				vao = Math.min(vao, v);
				boolean noHangar = ctx.hangar() != null && ctx.hangar().contem(x, z);
				if (v < AvioesTest.TOCA && !(noHangar ? Avioes.pisoNoHangar(ctx.hangar(), ctx.volume(), x, z) : chao.firme(x, z))) {
					problemas.add(quem + ": encosta no chão mole ou na mobília em (" + x + ", " + z + ")");
				}
				if (e.getValue() < maisBaixo + 0.5 && v > CenasDosAvioes.VAO_DA_PECA + 1e-6) {
					problemas.add(String.format(Locale.ROOT, "%s: a face de baixo a %.2f do chão em (%d, %d)", quem, v, x, z));
				}
			}
			if (vao > AvioesTest.TOCA) {
				problemas.add(String.format(Locale.ROOT, "%s: flutua (o ponto mais baixo a %.3f do chão)", quem, vao));
			}
			if (vao < -AvioesTest.ENTRA) {
				problemas.add(String.format(Locale.ROOT, "%s: entra no chão (%.3f)", quem, vao));
			}
		}
		for (Avioes.Aviao a : pl.avioes()) {
			for (double[] ap : a.apoios()) {
				double v = ap[1] - altura.em((int) Math.floor(ap[0]), (int) Math.floor(ap[2]));
				if (!(v <= CenasDosAvioes.VAO_DO_APOIO + 1e-6 && v >= -CenasDosAvioes.DENTRO_DO_CHAO_DEITADO - 1e-6)) {
					problemas.add(String.format(Locale.ROOT, "o avião %d (%s): o apoio a %.3f do chão", a.indice(), a.jeito(), v));
				}
			}
		}
		return problemas;
	}

	/** O FOGO: só no círculo dele, no chão firme do núcleo (o topo igual nas duas hipóteses), fora do lote e da duna; o esmagado, no piso. */
	static List<String> fogo(PlantaDaPista p, Avioes.Fogo f, List<int[]> queimadas) {
		List<String> problemas = new ArrayList<>();
		for (int[] q : queimadas) {
			int x = q[0];
			int z = q[2];
			String onde = "(" + x + ", " + q[1] + ", " + z + ")";
			if (Math.hypot(x + 0.5 - f.x(), z + 0.5 - f.z()) > f.raio() * 1.25 + 1e-9) {
				problemas.add("queimou " + onde + " fora do círculo");
			}
			if (f.hangar() != null) {
				Predio h = f.hangar();
				if (!(x > h.x0() && x < h.x1() && z > h.z0() && z < h.z1()) || q[1] != h.piso() || q[3] != 1) {
					problemas.add("o fogo do hangar queimou " + onde + " fora do piso dele");
				}
				continue;
			}
			int[] c = p.chaoDoAviao(x, z);
			if (c == null || c[0] != c[1] || c[1] != q[1] || p.hangar().contem(x, z) || p.cobertaPelaDuna(x, z) || q[3] != 0) {
				problemas.add("queimou " + onde + " fora do chão firme do núcleo, no lote ou na duna");
			}
		}
		return problemas;
	}

	static List<int[]> queimadas(PlantaDaPista p, Avioes.Fogo f) {
		int r = (int) Math.ceil(f.raio() * 1.3) + 1;
		return NasPistasDeTerra.queimadas(new ChaoDaPistaDeTerra(p), f, (int) Math.floor(f.x()) - r, (int) Math.floor(f.z()) - r,
				(int) Math.floor(f.x()) + r, (int) Math.floor(f.z()) + r);
	}

	/** Todas as conferências de um plano. */
	static List<String> tudo(PlantaDaPista p, Avioes.Plano pl) {
		List<String> problemas = new ArrayList<>();
		problemas.addAll(celulas(p, pl));
		problemas.addAll(AvioesTest.resumos(pl));
		problemas.addAll(encostos(p, pl, List.of()));
		problemas.addAll(colunas(p, pl));
		problemas.addAll(noChao(p, pl, alturaReal(p)));
		for (Avioes.Fogo f : pl.fogos()) {
			problemas.addAll(fogo(p, f, queimadas(p, f)));
		}
		for (Avioes.Aviao a : pl.avioes()) {
			if (!NasPistasDeTerra.FAMILIAS[0][0].equals(a.familia()) && !NasPistasDeTerra.FAMILIAS[1][0].equals(a.familia())) {
				problemas.add("o avião " + a.indice() + " da família " + a.familia());
			}
		}
		return problemas;
	}

	// ============================================================================================== os testes

	@Test
	void oContratoDosAvioesNaPista() {
		List<String> p = new ArrayList<>();
		int objetos = 0;
		int fogos = 0;
		int queimadas = 0;
		for (int i = 0; i < PLANOS.size(); i++) {
			p.addAll(tudo(PLANTAS.get(i), PLANOS.get(i)));
			objetos += PLANOS.get(i).secoes().size() + PLANOS.get(i).pecas().size();
			for (Avioes.Fogo f : PLANOS.get(i).fogos()) {
				fogos++;
				queimadas += queimadas(PLANTAS.get(i), f).size();
			}
		}
		AvioesTest.semProblemas("o contrato", p);
		System.out.printf(Locale.ROOT, "[medida] o contrato: %d pistas sintéticas, %d objetos (um dono por célula, nenhuma listra, nada encostado nem na"
				+ " mobília, nada no lote nem fora do núcleo, nada flutua nem entra no chão), %d fogos com %d colunas queimadas%n", PLANOS.size(), objetos, fogos,
				queimadas);
		// as provas: com o chão de verdade meio bloco abaixo, tudo flutua; com a caixa de um avião na mobília, ele encosta; com uma célula
		// repetida, dois donos
		int k = 0;
		while (PLANOS.get(k).secoes().isEmpty()) {
			k++;
		}
		PlantaDaPista pk = PLANTAS.get(k);
		Avioes.Plano pl = PLANOS.get(k);
		Altura real = alturaReal(pk);
		assertFalse(noChao(pk, pl, (x, z) -> real.em(x, z) - 0.5).isEmpty(), "a prova do chão");
		assertFalse(encostos(pk, pl, List.of(CaixaAlta.de(pl.secoes().get(0).carro()))).isEmpty(), "a prova da mobília");
		List<Avioes.Secao> dobradas = new ArrayList<>(pl.secoes());
		dobradas.add(pl.secoes().get(0));
		Avioes.Plano dobrado = new Avioes.Plano(null, pl.avioes(), dobradas, pl.pecas(), pl.miudos(), pl.fogos(), pl.celulas(), pl.caixas(), pl.recusas(),
				pl.sorteados(), pl.ms(), pl.tempos());
		assertFalse(celulas(pk, dobrado).isEmpty(), "a prova das células");
	}

	@Test
	void quantosAvioesEQuaseTodoCabe() {
		int vazias = 0;
		int sorteados = 0;
		int postos = 0;
		Map<String, Integer> familias = new TreeMap<>();
		Map<String, Integer> cenas = new TreeMap<>();
		Map<String, Integer> jeitos = new TreeMap<>();
		Map<String, Integer> recusas = new TreeMap<>();
		Map<Integer, Integer> porPista = new TreeMap<>();
		Map<String, Integer> porLugar = new TreeMap<>();
		for (Avioes.Plano pl : PLANOS) {
			pl.sorteados().forEach((kk, v) -> porLugar.merge(kk, v, Integer::sum));
			// o "hangar_para_o_patio" é o mesmo avião do hangar, posto no pátio: não conta de novo
			int s = pl.sorteados().entrySet().stream().filter(e -> !e.getKey().equals("hangar_para_o_patio")).mapToInt(Map.Entry::getValue).sum();
			sorteados += s;
			vazias += s == 0 ? 1 : 0;
			postos += pl.avioes().size();
			porPista.merge(pl.avioes().size(), 1, Integer::sum);
			pl.recusas().forEach((kk, v) -> recusas.merge(kk, v, Integer::sum));
			for (Avioes.Aviao a : pl.avioes()) {
				familias.merge(a.familia() + "_" + a.toneis(), 1, Integer::sum);
				cenas.merge(a.cena() + " D" + a.grau() + (a.fogo() ? " fogo" : ""), 1, Integer::sum);
				jeitos.merge(a.jeito(), 1, Integer::sum);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os aviões de %d pistas: %d sorteados, %d postos (%.0f%%), %d pistas vazias (%.0f%%; a chance %.0f%%), por pista"
				+ " %s; os sorteados por lugar %s; as famílias %s; as cenas %s; os jeitos %s; as recusas %s; %.1f ms por pista%n", PLANOS.size(), sorteados,
				postos, 100.0 * postos / Math.max(1, sorteados), vazias, 100.0 * vazias / PLANOS.size(), 100 * NasPistasDeTerra.QUANTOS[0], porPista, porLugar,
				familias, cenas, jeitos, recusas, msPorPista);
		double p0 = NasPistasDeTerra.QUANTOS[0];
		double sigma = Math.sqrt(p0 * (1 - p0) / PLANOS.size());
		assertTrue(Math.abs((double) vazias / PLANOS.size() - p0) <= 3 * sigma, "as pistas vazias: " + vazias);
		assertTrue(postos >= 0.8 * sorteados, "couberam " + postos + " de " + sorteados);
		assertTrue(msPorPista < 300, "o custo por pista: " + msPorPista + " ms");
	}

	/** Os sais repetidos da lista (o texto de cada repetição). */
	static List<String> saisRepetidos(Map<String, Long> sais) {
		List<String> p = new ArrayList<>();
		Map<Long, String> vistos = new HashMap<>();
		sais.forEach((nome, sal) -> {
			String antes = vistos.putIfAbsent(sal, nome);
			if (antes != null) {
				p.add(String.format(Locale.ROOT, "%s e %s com o sal 0x%X", antes, nome, sal));
			}
		});
		return p;
	}

	/**
	 * OS SAIS DOS AVIÕES NÃO SE REPETEM (⛑ 09/10/2026, a integração do M4A2f e g: as duas partes correram em paralelo e as duas pegaram o
	 * 0xCA77_0020, o Quedas.SAL_CENA e o NasPistasDeTerra.SAL_PISTAS; as sementes são outras, mas a regra do doc 13 é um sal por sorteio):
	 * os sais do mod Carros desde o M4A2 (as cenas, a ficha, os destroços, a aviação geral, a escada embutida, as quedas e os montes, as
	 * pistas de terra). A prova: a lista com o sal de antes das pistas reprova.
	 */
	@Test
	void osSaisDosAvioesNaoSeRepetem() {
		Map<String, Long> sais = new TreeMap<>();
		sais.put("Avioes.SAL_CENAS", Avioes.SAL_CENAS);
		sais.put("Montagem.SAL_FICHA", Montagem.SAL_FICHA);
		sais.put("Avioes.SAL_DESTROCOS", Avioes.SAL_DESTROCOS);
		sais.put("Avioes.SAL_AVIACAO_GERAL", Avioes.SAL_AVIACAO_GERAL);
		sais.put("Avioes.SAL_ESCADA", Avioes.SAL_ESCADA);
		sais.put("Quedas.SAL_CENA", Quedas.SAL_CENA);
		sais.put("Quedas.SAL_MONTES", Quedas.SAL_MONTES);
		sais.put("NasPistasDeTerra.SAL_PISTAS", NasPistasDeTerra.SAL_PISTAS);
		List<String> p = saisRepetidos(sais);
		assertTrue(p.isEmpty(), p.toString());
		// a prova: o sal das pistas de antes da integração (o mesmo da cena das quedas) reprova
		sais.put("NasPistasDeTerra.SAL_PISTAS", 0xCA77_0020L);
		assertEquals(1, saisRepetidos(sais).size(), "a prova dos sais");
	}

	@Test
	void aOrdemDosChunksNaoMudaNada() {
		Rodovias r = ComposicoesTest.mundo(11);
		List<PlantaDaPista> ps = new ArrayList<>();
		for (int cx = 0; cx < 24 && ps.size() < 3; cx++) {
			for (int cz = 0; cz < 24 && ps.size() < 3; cz++) {
				Povoado c = r.povoados().noDaCelula(cx, cz);
				PlantaDaPista p = c == null ? null : r.pistas().planta(c);
				if (p != null) {
					ps.add(p);
				}
			}
		}
		assertFalse(ps.isEmpty(), "nenhuma pista de terra no mundo de teste");
		Map<List<Integer>, Set<Object>> esperado = new HashMap<>();
		int avioes = 0;
		List<int[]> chunks = new ArrayList<>();
		for (PlantaDaPista p : ps) {
			Avioes.Plano pl = NasPistasDeTerra.daPista(p, r);
			avioes += pl.avioes().size();
			Avioes.Plano outra = NasPistasDeTerra.calcular(p, Avioes.mundo(r), x -> r.volume(x, p.explosoes()));
			assertEquals(pl.secoes().stream().map(Avioes.Secao::carro).toList(), outra.secoes().stream().map(Avioes.Secao::carro).toList(), "de novo");
			assertEquals(pl.miudos(), outra.miudos(), "os miúdos, de novo");
			AvioesTest.semProblemas("a pista do mundo de teste", tudo(p, pl));
			int[] e = p.sitio().caixa();
			for (int cx = Math.floorDiv(e[0], 16); cx <= Math.floorDiv(e[2], 16); cx++) {
				for (int cz = Math.floorDiv(e[1], 16); cz <= Math.floorDiv(e[3], 16); cz++) {
					chunks.add(new int[] {cx, cz});
					esperado.computeIfAbsent(List.of(cx, cz), q -> new HashSet<>())
							.addAll(AvioesTest.doChunk(NasPistasDeTerra.noChunk(p, pl, cx * 16, cz * 16, cx * 16 + 15, cz * 16 + 15)));
				}
			}
		}
		// outro mundo (o mesmo sal), o guardado esquecido, e o que cada chunk põe pedido numa ordem embaralhada
		NasPistasDeTerra.esquecer();
		Rodovias r2 = ComposicoesTest.mundo(11);
		Collections.shuffle(chunks, new Random(7));
		Map<List<Integer>, Set<Object>> achado = new HashMap<>();
		int coisas = 0;
		for (int[] k : chunks) {
			Set<Object> s = AvioesTest.doChunk(NasPistasDeTerra.perto(r2, k[0] * 16, k[1] * 16, k[0] * 16 + 15, k[1] * 16 + 15));
			achado.computeIfAbsent(List.of(k[0], k[1]), q -> new HashSet<>()).addAll(s);
			coisas += s.size();
		}
		assertEquals(esperado, achado, "o que cada chunk põe, noutra ordem");
		// a prova: o que um chunk põe trocado com o do seguinte da lista reprova (se algum chunk põe algo)
		Map<List<Integer>, Set<Object>> trocado = new HashMap<>();
		for (int i = 0; i < chunks.size(); i++) {
			int[] k = chunks.get(i);
			int[] seguinte = chunks.get((i + 1) % chunks.size());
			trocado.put(List.of(k[0], k[1]), achado.get(List.of(seguinte[0], seguinte[1])));
		}
		assertTrue(coisas == 0 || !esperado.equals(trocado), "a prova da ordem dos chunks");
		System.out.printf(Locale.ROOT, "[medida] o mundo de teste: %d pistas de terra, %d aviões; %d chunks embaralhados, %d coisas iguais, chunk a chunk%n",
				ps.size(), avioes, chunks.size(), coisas);
		NasPistasDeTerra.esquecer();
	}
}
