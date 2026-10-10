package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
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

import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.devilsden.ruinas.cidade.FaixaDoAviao;
import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.PoseDaCauda;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Zona;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;

/**
 * O AVIÃO E OS CARROS DA QUEDA DENTRO DA METRÓPOLE (M4A2h-d, 10/10/2026; o plano do M4A2h, 5.5, com a crítica; QuedasNaMetropole,
 * ChaoDaMetropole). No mundo 11 do relevo de mentira das Ruínas (o do HashDeAntes e do QuedaNaMetropoleTest: os povoados com os vulcões, o
 * Rodovias de verdade) com a CHAVE (toda metrópole tem a queda: ~115 quedas, de todos os jeitos e famílias), o plano do avião de cada
 * queda, e os 11 testes da parte d, cada um com a PROVA de que sabe falhar (o código de produção com o dado ou a regra estragada):
 * <ol>
 * <li>o CONTRATO (o molde do QuedasTest): um dono por célula, cada uma da pegada do dono e fora do chão, a coluna do meio com uma, nenhuma
 * listra; nada se encosta; NADA FLUTUA NEM ENTRA NO CHÃO pelo DESENHO, contra o chão da conta tirado aqui, sem o ChaoDaMetropole (o topo
 * do núcleo da QuedaNaMetropole; no lote, o desenho do prédio pelo Rodovias.volume, o piso aberto debaixo do objeto; na rua, a regra da
 * Estrada pelo Leito, o greide e o desgaste): o ponto mais baixo encosta (de −0,03 a 0,03) e a face de baixo fica a até 0,85;</li>
 * <li>NENHUMA CÉLULA DENTRO DE PRÉDIO DE PÉ: nenhuma célula do avião nem de um carro jogado num bloco sólido do desenho do prédio;</li>
 * <li>NENHUM CARRO DE ANTES NA FAIXA: as listas do Estacionar (a Frota, a rotatória, as vagas, a frente dos prédios, as paleteiras) dos
 * chunks da queda, com o filtro único, sem nenhum veículo no núcleo, num monte, no voo baixo ou na asa baixa, nem encostado no avião;</li>
 * <li>A FAIXA É O AVIÃO: a tabela da FaixaDoAviao contra os modelos das famílias do mod Carros (±0,5) e a envergadura e o comprimento da
 * cena iguais aos da variante;</li>
 * <li>A ORDEM DA CIDADE (a crítica, 7): os motores do chão de 0,85 a 1,15, a cauda do chão de 0,55 a 0,8 (ou atrás da fuselagem), nenhuma peça do chão antes de T,
 * as do ar perto do acontecimento delas;</li>
 * <li>A CAUDA: a pose da cauda posta e, na presa, os 3 apoios no desenho a até 0,05 da laje;</li>
 * <li>OS JOGADOS: as poses (capotado, de lado, de rodas) nas chances, o queimado só dentro do fogo;</li>
 * <li>(o ermo igual: QuedasTest.oErmoNaoMudaComAOrdemDaCidade, ao lado do osPlanosDoErmoSaoOsDeAntes);</li>
 * <li>AS CIDADES SEM A QUEDA IGUAIS: o filtro e o avião não tocam a cidade sem a queda (e o FrotaSemAQuedaTest, o hash de antes);</li>
 * <li>A ORDEM DOS CHUNKS: o que cada chunk põe é o mesmo com os chunks embaralhados, noutra instância do mundo;</li>
 * <li>O CUSTO: o plano do avião e o chunk que o monta (o plano, 4.9).</li>
 * </ol>
 * Os números ficam impressos ([medida]: docs/arquitetura/13-os-avioes.md, "O avião e os carros da queda na metrópole"). ⚠ Sem a parte b
 * juntada, o desenho dos prédios é o de antes (sem o corte): o chão do arrasado é o do térreo de pé (quase nenhum), a cauda presa fica
 * no telhado do alto cortado e a parada no prédio não acha o térreo aberto. Rodar de novo na integração.
 */
class QuedasNaMetropoleTest {
	static final long SAL = HashDeAntes.MUNDO;
	static final double TOCA = AvioesTest.TOCA;
	static final double ENTRA = AvioesTest.ENTRA;
	static final List<QuedasNaMetropole.Plano> PLANOS = new ArrayList<>();
	static final Map<Long, PlantaDaMetropole> PLANTAS = new HashMap<>();
	/** O tempo de CPU da linha do teste em cada plano (ms; o custo: o relógio da parede sobe com a máquina ocupada). */
	static final List<Double> CPU = new ArrayList<>();
	static Rodovias mundo;
	static long cores;

	static Rodovias mundo(long sal, boolean todas) {
		return new Rodovias(HashDeAntes.povoados(sal), RelevoDeMentira::chao, HashDeAntes.vulcoes(sal), (x, z) -> HashDeAntes.PESOS, todas);
	}

	/** As metrópoles do mundo, na ordem das células (16 × 16: os 98 × 98 km). */
	static List<Povoado> metropoles(Rodovias r) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m != null) {
					l.add(m);
				}
			}
		}
		return l;
	}

	@BeforeAll
	static void medir() {
		long t0 = System.nanoTime();
		// a Frota e o bairro guardados de outra classe (o mundo 11 sem a chave: o FrotaSemAQuedaTest) não valem aqui
		DevilsDenCarros.esquecerOMundo();
		mundo = mundo(SAL, true);
		cores = Avioes.mundo(mundo);
		for (Povoado m : metropoles(mundo)) {
			PlantaDaMetropole pl = mundo.plantaDaMetropole(m);
			if (pl.queda() == null) {
				continue;
			}
			PLANTAS.put(pl.queda().semente(), pl);
			long c0 = cpu();
			PLANOS.add(QuedasNaMetropole.calcular(pl, mundo, cores));
			CPU.add((cpu() - c0) / 1e6);
		}
		System.out.printf(Locale.ROOT, "[medida] o avião das quedas nas metrópoles: %d quedas no mundo %d (a chave), %.1f s%n", PLANOS.size(), SAL,
				(System.nanoTime() - t0) / 1e9);
	}

	/** O que o plano pôs, em poucas palavras (as seções, as peças, os miúdos e os jogados, com o meio de cada um). */
	static String resumo(QuedasNaMetropole.Plano pl) {
		StringBuilder s = new StringBuilder();
		for (Avioes.Secao c : pl.avioes().secoes()) {
			s.append(String.format(Locale.ROOT, "%s(%.3f,%.3f,%.3f)", c.carro().tipo(), c.carro().x(), c.carro().chao(), c.carro().z()));
		}
		for (Avioes.PecaSolta c : pl.avioes().pecas()) {
			s.append(String.format(Locale.ROOT, "%s(%.3f,%.3f,%.3f)", c.carro().tipo(), c.carro().x(), c.carro().chao(), c.carro().z()));
		}
		for (Avioes.PecaSolta c : pl.jogados()) {
			s.append(String.format(Locale.ROOT, "%s(%.3f,%.3f,%.3f)", c.carro().tipo(), c.carro().x(), c.carro().chao(), c.carro().z()));
		}
		return s.append(pl.avioes().miudos().size()).toString();
	}

	/** O tempo de CPU da linha do teste (ns). */
	static long cpu() {
		return java.lang.management.ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
	}

	@AfterAll
	static void soltar() {
		PLANOS.clear();
		CPU.clear();
		PLANTAS.clear();
		mundo = null;
		DevilsDenCarros.esquecerOMundo();
		Avioes.esquecer();
		CenasDosAvioes.soltar();
		DesenhoDoModelo.soltar();
	}

	static PlantaDaMetropole planta(QuedasNaMetropole.Plano pl) {
		return PLANTAS.get(pl.queda().semente());
	}

	static String nome(QuedasNaMetropole.Plano pl, Carro c) {
		return String.format(Locale.ROOT, "%s: %s em (%.2f, %.2f, %.2f)", pl.queda(), c.tipo(), c.x(), c.chao(), c.z());
	}

	static void semProblemas(String o, List<String> p) {
		assertTrue(p.isEmpty(), o + ": " + p.size() + " problemas; os primeiros: " + p.subList(0, Math.min(12, p.size())));
	}

	/** Todos os objetos do plano: o avião (as seções e as peças) e os jogados (cada um o grupo dele). */
	static List<AvioesTest.Obj> objetos(QuedasNaMetropole.Plano pl) {
		List<AvioesTest.Obj> os = new ArrayList<>(AvioesTest.objetos(pl.avioes()));
		int g = 100_000;
		for (Avioes.PecaSolta j : pl.jogados()) {
			os.add(new AvioesTest.Obj(j.carro(), j.celulas(), j.aviao(), g++, true));
		}
		return os;
	}

	// ============================================================================================== o chão de verdade

	/**
	 * O CHÃO DA CONTA na coluna (a altura: o topo do bloco de cima; na laje, meio bloco acima do y dela), tirado aqui sem o
	 * ChaoDaMetropole: no NÚCLEO, o topo da QuedaNaMetropole mais 1; no LOTE, o bloco sólido mais alto do desenho do prédio (o
	 * Rodovias.volume, o mesmo da Construcao) com o topo a até 'ate' (o piso aberto debaixo do objeto); na RUA, a regra da Estrada (a pista:
	 * o asfalto, a laje no greide de meio bloco, sem ela na cobertura, no buraco e na borda esfarelada; a calçada e o canteiro, as do Leito).
	 * NaN onde a conta não sabe.
	 */
	static double chaoDeVerdade(QuedasNaMetropole.Plano pl, int x, int z, double ate) {
		QuedaNaMetropole.Plano q = pl.queda();
		if (q.nucleo(x, z)) {
			return q.topo(x, z) + 1;
		}
		PlantaDaMetropole planta = planta(pl);
		for (Predio p : planta.predios()) {
			if (p.contem(x, z) && p.tipo() != Predio.Tipo.ROTATORIA) {
				Volume v = mundo.volume(p, planta.explosoes());
				for (int ly = v.altura - 1; ly >= 0; ly--) {
					if (v.em(x - p.x0(), ly, z - p.z0()).solida() && p.piso() + ly + 1 <= ate + ENTRA + 1e-6) {
						return p.piso() + ly + 1;
					}
				}
				return Double.NaN;
			}
		}
		Leito l = Leito.em(planta.ruas(), x, z);
		if (l == null) {
			return Double.NaN;
		}
		Desgaste d = mundo.desgaste();
		double alt = mundo.greide().altura(l.rua(), l.estacao());
		int h = (int) Math.floor(alt);
		return switch (l.faixa()) {
			case PISTA -> {
				double cobre = d.cobertura(l.rua(), l.estacao());
				boolean semLaje = cobre > 0 && d.ruido(x, z, 2.0, 7) < cobre || d.buraco(x, z)
						|| Math.abs(l.lado()) > l.rua().via().meiaPista - 0.9 && d.ruido(x, z, 3.0, 9) < 0.3;
				yield semLaje ? h + 1 : Frota.degrau(alt);
			}
			case CALCADA -> Leito.topoDaCalcada(d, x, z, alt);
			case CANTEIRO -> Leito.topoDoCanteiro(alt);
			default -> Double.NaN;
		};
	}

	// ============================================================================================== 1. o contrato

	/**
	 * AS CÉLULAS: um dono por célula, cada uma da pegada do dono e fora do chão da conta (abaixo do chão: y < o chão inteiro), a coluna do
	 * meio com uma, nenhuma listra (pelo grupo rígido); o miúdo na célula de cima do chão inteiro, de ninguém.
	 */
	static List<String> celulas(QuedasNaMetropole.Plano pl) {
		List<String> p = new ArrayList<>();
		List<AvioesTest.Obj> os = objetos(pl);
		Map<Integer, Set<Long>> doGrupo = new HashMap<>();
		for (AvioesTest.Obj o : os) {
			Set<Long> g = doGrupo.computeIfAbsent(o.grupo(), k -> new HashSet<>());
			for (Pegada.Celula cel : Pegada.celulas(o.c())) {
				g.add(AvioesTest.coluna(cel.x(), cel.z()));
			}
		}
		Map<Long, Integer> dono = new HashMap<>();
		for (int i = 0; i < os.size(); i++) {
			AvioesTest.Obj o = os.get(i);
			Carro c = o.c();
			Set<Long> pegada = new HashSet<>();
			Set<Long> colunas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				pegada.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
				colunas.add(AvioesTest.coluna(cel.x(), cel.z()));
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
				double chao = chaoDeVerdade(pl, BlockPos.getX(k), BlockPos.getZ(k), BlockPos.getY(k) + 1);
				if (Double.isNaN(chao)) {
					p.add(nome(pl, c) + ": a célula " + AvioesTest.ponto(k) + " numa coluna que a conta não sabe");
				} else if (BlockPos.getY(k) < Math.floor(chao)) {
					p.add(nome(pl, c) + ": a célula " + AvioesTest.ponto(k) + " dentro do chão (" + chao + ")");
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
			double chao = chaoDeVerdade(pl, m.x(), m.z(), m.y());
			if (dono.containsKey(k) || Double.isNaN(chao) || chao != Math.floor(chao) || m.y() != chao) {
				p.add(pl.queda() + ": o miúdo em " + AvioesTest.ponto(k) + " numa célula de alguém ou fora da célula de cima do chão (" + chao + ")");
			}
		}
		return p;
	}

	/** NADA SE ENCOSTA: as caixas com a altura de grupos diferentes (o avião e os jogados) a FOLGA. */
	static List<String> encostos(QuedasNaMetropole.Plano pl) {
		List<String> p = new ArrayList<>();
		List<AvioesTest.Obj> os = objetos(pl);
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
	 * NADA FLUTUA NEM ENTRA NO CHÃO, pelo DESENHO: em cada grupo rígido, em cada peça e em cada jogado, o ponto mais baixo de cada coluna
	 * contra o chão da conta (chaoDeVerdade) mais 'subir' (a prova); o mais perto encosta (de −ENTRA a TOCA) e a face de baixo (as colunas
	 * com o ponto mais baixo a até meio bloco do mais baixo de todos) fica a até VAO_DA_PECA.
	 */
	static List<String> noChao(QuedasNaMetropole.Plano pl, double subir) {
		List<String> p = new ArrayList<>();
		Map<Integer, List<AvioesTest.Obj>> grupos = new TreeMap<>();
		for (AvioesTest.Obj o : objetos(pl)) {
			grupos.computeIfAbsent(o.grupo(), k -> new ArrayList<>()).add(o);
		}
		for (List<AvioesTest.Obj> g : grupos.values()) {
			Map<Long, Double> menor = new HashMap<>();
			double maisBaixo = Double.MAX_VALUE;
			for (AvioesTest.Obj o : g) {
				for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(o.c())) {
					double[] w = k.p();
					menor.merge(AvioesTest.coluna((int) Math.floor(w[0]), (int) Math.floor(w[2])), w[1], Math::min);
					maisBaixo = Math.min(maisBaixo, w[1]);
				}
			}
			String quem = nome(pl, g.get(0).c()) + (g.size() > 1 ? " e o grupo dele (" + g.size() + ")" : "");
			double vao = Double.MAX_VALUE;
			String onde = "";
			for (Map.Entry<Long, Double> e : menor.entrySet()) {
				int x = (int) (e.getKey() >> 32);
				int z = (int) (long) e.getKey();
				double chao = chaoDeVerdade(pl, x, z, e.getValue()) + subir;
				if (Double.isNaN(chao)) {
					if (e.getValue() < maisBaixo + 0.5) {
						p.add(quem + ": a face de baixo sobre uma coluna que a conta não sabe em (" + x + ", " + z + ")");
					}
					continue;
				}
				double v = e.getValue() - chao;
				if (v < vao) {
					vao = v;
					onde = String.format(Locale.ROOT, " na coluna (%d, %d), o chão %.2f", x, z, chao);
				}
				if (e.getValue() < maisBaixo + 0.5 && v > CenasDosAvioes.VAO_DA_PECA + 1e-6) {
					p.add(String.format(Locale.ROOT, "%s: a face de baixo a %.2f do chão em (%d, %d)", quem, v, x, z));
				}
			}
			if (vao > TOCA) {
				p.add(String.format(Locale.ROOT, "%s: flutua (o ponto mais baixo a %.3f do chão)", quem, vao));
			}
			if (vao < -ENTRA) {
				p.add(String.format(Locale.ROOT, "%s: entra no chão (%.3f%s)", quem, vao, onde));
			}
		}
		return p;
	}

	@Test
	void oContratoDoAviaoNaCidade() {
		List<String> p = new ArrayList<>();
		int objetos = 0;
		int comAviao = 0;
		for (QuedasNaMetropole.Plano pl : PLANOS) {
			p.addAll(celulas(pl));
			p.addAll(encostos(pl));
			p.addAll(noChao(pl, 0));
			if (!pl.avioes().fogos().isEmpty()) {
				p.add(pl.queda() + ": o mod Carros queimou o chão (o chão queimado da cidade é do ObrasDaQueda)");
			}
			objetos += pl.avioes().secoes().size() + pl.avioes().pecas().size() + pl.jogados().size();
			comAviao += pl.avioes().secoes().isEmpty() ? 0 : 1;
		}
		System.out.printf(Locale.ROOT, "[medida] o contrato: %d quedas (%d com seções), %d objetos (as seções, as peças e os jogados) conferidos%n", PLANOS.size(),
				comAviao, objetos);
		// as seções postas nos rasantes, por papel (quantas e em quantas quedas), contra as pedidas
		Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
		Map<String, int[]> porPapel = new TreeMap<>();
		int rasantes = 0;
		int pedidas = 0;
		int postas = 0;
		for (QuedasNaMetropole.Plano k : PLANOS) {
			if (!k.medidas().jeito().startsWith("metropole_")) {
				continue;
			}
			rasantes++;
			pedidas += k.medidas().pedidas();
			postas += k.avioes().secoes().size();
			Map<String, Integer> aqui = new TreeMap<>();
			for (Avioes.Secao c : k.avioes().secoes()) {
				aqui.merge(String.valueOf(papeis.get(c.carro().tipo())), 1, Integer::sum);
			}
			aqui.forEach((x, v) -> {
				int[] a = porPapel.computeIfAbsent(x, y -> new int[2]);
				a[0] += v;
				a[1]++;
			});
		}
		StringBuilder r = new StringBuilder();
		porPapel.forEach((x, v) -> r.append(x).append(' ').append(v[0]).append(" (em ").append(v[1]).append("); "));
		System.out.printf(Locale.ROOT, "[medida] as seções dos %d rasantes: %d postas de %d pedidas; por papel: %s%n", rasantes, postas, pedidas, r);
		semProblemas("o contrato", p);
		assertTrue(objetos > 500, "poucos objetos: " + objetos);
		// a prova: o chão um quarto de bloco acima (tudo entra nele), uma célula repetida
		QuedasNaMetropole.Plano pl = null;
		for (QuedasNaMetropole.Plano k : PLANOS) {
			if (k.avioes().secoes().size() > 1) {
				pl = k;
				break;
			}
		}
		assertTrue(pl != null, "nenhuma queda com duas seções");
		assertFalse(noChao(pl, 0.25).isEmpty(), "a prova do chão");
		List<Avioes.Secao> secoes = new ArrayList<>(pl.avioes().secoes());
		Avioes.Secao a = secoes.get(0);
		Avioes.Secao b = secoes.get(1);
		Set<Long> mais = new HashSet<>(b.celulas());
		mais.add(a.celulas().iterator().next());
		secoes.set(1, new Avioes.Secao(b.carro(), b.ordem(), b.centro(), mais, b.chunks(), b.aviao()));
		QuedasNaMetropole.Plano estragado = new QuedasNaMetropole.Plano(pl.queda(), AvioesTest.com(pl.avioes(), secoes, pl.avioes().pecas(),
				pl.avioes().avioes()), pl.jogados(), pl.tirados(), pl.montes(), pl.medidas());
		assertFalse(celulas(estragado).isEmpty(), "a prova da célula");
	}

	// ============================================================================================== 2. nenhuma célula dentro de prédio

	/** As células de todo objeto (o avião e os jogados) que caem num bloco sólido (menos o entulho) do desenho de um prédio. */
	static List<String> dentroDePredio(QuedasNaMetropole.Plano pl, List<AvioesTest.Obj> os) {
		List<String> p = new ArrayList<>();
		PlantaDaMetropole planta = planta(pl);
		for (AvioesTest.Obj o : os) {
			for (long k : o.cels()) {
				int x = BlockPos.getX(k);
				int y = BlockPos.getY(k);
				int z = BlockPos.getZ(k);
				if (pl.queda().nucleo(x, z)) {
					// a coluna do núcleo é do ObrasDaQueda (limpa acima do topo da conta: a parte c) e fica vazia no desenho cortado (o núcleo
					// vazio: a parte b); o chão dela é o topo da conta (o contrato)
					continue;
				}
				for (Predio pr : planta.predios()) {
					if (!pr.contem(x, z) || pr.tipo() == Predio.Tipo.ROTATORIA) {
						continue;
					}
					Peca pc = mundo.volume(pr, planta.explosoes()).em(x - pr.x0(), y - pr.piso(), z - pr.z0());
					if (pc.solida() && pc != Peca.ENTULHO) {
						p.add(nome(pl, o.c()) + ": a célula " + AvioesTest.ponto(k) + " dentro do desenho do prédio " + pr.tipo() + " (" + pc + ")");
					}
				}
			}
		}
		return p;
	}

	@Test
	void nenhumaCelulaDentroDePredioDePe() {
		List<String> p = new ArrayList<>();
		int emLote = 0;
		for (QuedasNaMetropole.Plano pl : PLANOS) {
			List<AvioesTest.Obj> os = objetos(pl);
			p.addAll(dentroDePredio(pl, os));
			for (AvioesTest.Obj o : os) {
				emLote += planta(pl).predios().stream().anyMatch(pr -> pr.contem(o.c().mestreX(), o.c().mestreZ())) ? 1 : 0;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] nenhuma célula dentro de prédio de pé: %d objetos com o meio num lote (o arrasado, a cauda presa, a parada, o "
				+ "rastro do rasgo)%n", emLote);
		semProblemas("dentro de prédio", p);
		// a prova: um objeto levado para dentro de um prédio de pé (as células dele no meio do térreo de um prédio intocado)
		QuedasNaMetropole.Plano pl = PLANOS.get(0);
		Predio alvo = null;
		for (Predio pr : planta(pl).predios()) {
			if (pr.tipo() == Predio.Tipo.EDIFICIO && pl.queda().corte(pr) == null) {
				alvo = pr;
				break;
			}
		}
		assertTrue(alvo != null);
		Set<Long> dentro = new HashSet<>();
		for (int y = alvo.piso(); y <= alvo.piso() + alvo.altura(); y++) {
			dentro.add(Montagem.chave((alvo.x0() + alvo.x1()) / 2, y, (alvo.z0() + alvo.z1()) / 2));
		}
		Carro c = new Carro(TipoDeCarro.PECA_PAINEL, (alvo.x0() + alvo.x1()) / 2.0, (alvo.z0() + alvo.z1()) / 2.0, alvo.piso() + 1, 0, 0, 0,
				Postura.Apoio.CHAO, 0, -1, 0, 0, 0, -1, -1, 0, 0, 0, 1);
		assertFalse(dentroDePredio(pl, List.of(new AvioesTest.Obj(c, dentro, 0, 0, true))).isEmpty(), "a prova");
	}

	// ============================================================================================== 3. o filtro único

	/**
	 * Os veículos de antes do chunk como o Estacionar os junta (a Frota, a rotatória, as vagas e a frente dos prédios, as paleteiras dos
	 * terminais e dos mercados), sem o filtro.
	 */
	static List<Carro> deAntes(Rodovias r, int x0, int z0) {
		List<Carro> carros = new ArrayList<>(Frota.perto(r, x0, z0, x0 + 15, z0 + 15));
		carros.addAll(NaRotatoria.perto(r, x0, z0, x0 + 15, z0 + 15));
		for (Paleteiras.Paleteira v : Paleteiras.dosTerminaisPerto(r, x0, z0, x0 + 15, z0 + 15)) {
			carros.add(v.carro());
		}
		for (com.devilsden.ruinas.cidade.Planta planta : r.plantasPerto(x0, z0, x0 + 15, z0 + 15)) {
			for (Predio p : planta.predios()) {
				if (Vagas.temCarros(p.tipo()) && p.encosta(x0, z0, x0 + 15, z0 + 15, 0)) {
					carros.addAll(Vagas.doPredio(p, () -> r.volume(p, planta.explosoes())));
				}
				if (NaFrente.temCarros(p.tipo()) && p.encosta(x0, z0, x0 + 15, z0 + 15, 12 + TipoDeCarro.ALCANCE_DA_RUA)) {
					carros.addAll(NaFrente.doPredio(r, p));
				}
				if (p.tipo() == Predio.Tipo.MERCADO && p.encosta(x0, z0, x0 + 15, z0 + 15, 4)) {
					for (Paleteiras.Paleteira v : Paleteiras.doMercadoPerto(p, () -> r.volume(p, planta.explosoes()), x0, z0, x0 + 15, z0 + 15)) {
						carros.add(v.carro());
					}
				}
			}
		}
		return carros;
	}

	/**
	 * O veículo de antes que ficou no caminho da queda: uma célula (ou a coluna do meio) no núcleo, num monte, no voo baixo ou na asa baixa
	 * (a zona), ou encostado no avião ou num jogado. Devolve o motivo, ou null.
	 */
	static String noCaminho(QuedasNaMetropole.Plano pl, Carro c) {
		QuedaNaMetropole.Plano q = pl.queda();
		Set<Zona> zonas = java.util.EnumSet.noneOf(Zona.class);
		zonas.add(q.zona(c.mestreX(), c.mestreZ()));
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			zonas.add(q.zona(cel.x(), cel.z()));
		}
		for (Zona z : zonas) {
			if (z != Zona.FORA && z != Zona.FOGO) {
				return "na zona " + z;
			}
		}
		CaixaAlta ca = CaixaAlta.de(c);
		for (CaixaAlta o : pl.avioes().caixas()) {
			if (ca.cruza(o, Avioes.FOLGA - 1e-6)) {
				return "encostado no avião ou num jogado";
			}
		}
		return null;
	}

	@Test
	void nenhumCarroDeAntesNaFaixa() {
		List<String> p = new ArrayList<>();
		int quedas = 0;
		int chunks = 0;
		int antes = 0;
		int tirados = 0;
		int semFiltro = 0;
		int debaixoDaAsa = 0;
		for (QuedasNaMetropole.Plano pl : PLANOS) {
			if (quedas >= 10) {
				break;
			}
			quedas++;
			int[] e = pl.queda().extensao();
			for (int x0 = Math.floorDiv(e[0], 16) * 16; x0 <= e[2]; x0 += 16) {
				for (int z0 = Math.floorDiv(e[1], 16) * 16; z0 <= e[3]; z0 += 16) {
					QuedasNaMetropole.NoChunk n = QuedasNaMetropole.perto(mundo, x0, z0, x0 + 15, z0 + 15);
					List<Carro> carros = deAntes(mundo, x0, z0);
					chunks++;
					antes += carros.size();
					for (Carro c : carros) {
						String motivo = noCaminho(pl, c);
						if (motivo != null) {
							semFiltro++;
							debaixoDaAsa += motivo.endsWith("ASA_BAIXA") ? 1 : 0;
						}
						if (n.engole(c)) {
							tirados++;
						} else if (motivo != null) {
							p.add(nome(pl, c) + ": ficou depois do filtro, " + motivo);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o filtro único: %d quedas, %d chunks, %d veículos de antes, %d no caminho sem o filtro (%d debaixo da asa baixa), "
				+ "%d tirados pelo filtro%n", quedas, chunks, antes, semFiltro, debaixoDaAsa, tirados);
		semProblemas("o filtro único", p);
		// a prova: sem o filtro, ficam veículos no caminho, e debaixo da asa (a crítica, 11)
		assertTrue(semFiltro > 0 && debaixoDaAsa > 0, "a prova: sem o filtro, nada no caminho (" + semFiltro + ", " + debaixoDaAsa + ")");
	}

	// ============================================================================================== 4. a faixa é o avião

	/** O avião de 'n' tonéis montado de rodas no chão plano, de frente para o norte (o espaço do avião = o do mundo, x à direita). */
	static List<Carro> montado(FamiliaDeAviao f, int n, boolean ponta) {
		return Montagem.montar(f, n, ponta, 1, new Montagem.Pose(0, 0, 0, 180, 0, 0), p -> Montagem.Acabamento.simples(0, -1, 0, 1, 0));
	}

	/**
	 * As medidas do avião desenhado (blocos, a partir do eixo da fuselagem: o y do centro da família): {a meia envergadura, o comprimento
	 * de tudo, o raio da fuselagem (a meia altura do tonel desenhado), o lado e a altura do meio do motor, o raio do motor (a meia largura
	 * dele), o topo da deriva, o comprimento da fuselagem (do nariz ao fim da cauda: o "comprimento" das famílias e da tabela)}.
	 */
	static double[] medidasDoDesenho(FamiliaDeAviao f, int n, boolean ponta) {
		double eixo = f.centro(n)[1] / 16.0;
		Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
		double meia = 0;
		double z0 = Double.MAX_VALUE;
		double z1 = -Double.MAX_VALUE;
		double[] tonel = {Double.MAX_VALUE, -Double.MAX_VALUE};
		double[] motor = {Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE};
		double deriva = -Double.MAX_VALUE;
		double[] fz = {Double.MAX_VALUE, -Double.MAX_VALUE};
		for (Carro c : montado(f, n, ponta)) {
			Papel papel = papeis.get(c.tipo());
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(c)) {
				double[] w = k.p();
				meia = Math.max(meia, Math.abs(w[0]));
				z0 = Math.min(z0, w[2]);
				z1 = Math.max(z1, w[2]);
				if (papel == Papel.TONEL && !k.acessorio()) {
					tonel[0] = Math.min(tonel[0], w[1]);
					tonel[1] = Math.max(tonel[1], w[1]);
				}
				if (papel == Papel.MOTOR && w[0] > 0 && !k.acessorio()) {
					motor[0] = Math.min(motor[0], w[0]);
					motor[1] = Math.max(motor[1], w[0]);
					motor[2] = Math.min(motor[2], w[1]);
					motor[3] = Math.max(motor[3], w[1]);
				}
				if (papel == Papel.DERIVA) {
					deriva = Math.max(deriva, w[1]);
				}
				if (papel != null && papel.daFuselagem()) {
					fz[0] = Math.min(fz[0], w[2]);
					fz[1] = Math.max(fz[1], w[2]);
				}
			}
		}
		return new double[] {meia, z1 - z0, (tonel[1] - tonel[0]) / 2, (motor[0] + motor[1]) / 2, (motor[2] + motor[3]) / 2 - eixo,
				(motor[1] - motor[0]) / 2, deriva - eixo, fz[1] - fz[0]};
	}

	/**
	 * ⚠ AS DIVERGÊNCIAS DA TABELA REPORTADAS (a trava de coerência, 10/10/2026: a tabela é da parte a, nas Ruínas; quem decide é o dono):
	 * o topo da deriva do jato_medio, 7,93 na FaixaDoAviao (a altura nominal de 11,8 m menos o eixo) e 7,33 no desenho (11,2 m). O teste
	 * as aceita só enquanto existirem: corrigida a tabela, a linha sai daqui (o teste reprova a divergência que sumiu).
	 */
	static final Set<String> DIVERGENCIAS_REPORTADAS = Set.of("jato_medio: o topo da deriva");

	/** A tabela da FaixaDoAviao contra o desenho de cada variante (±0,5): os problemas ('reportadas': as divergências achadas da lista). */
	static List<String> faixaContraDesenho(Function<FaixaDoAviao.Variante, int[]> comoMontar) {
		return faixaContraDesenho(comoMontar, new HashSet<>());
	}

	static List<String> faixaContraDesenho(Function<FaixaDoAviao.Variante, int[]> comoMontar, Set<String> reportadas) {
		List<String> p = new ArrayList<>();
		for (FaixaDoAviao.Medidas md : FaixaDoAviao.MEDIDAS) {
			FamiliaDeAviao f = FamiliasDeAviao.porId(md.porte());
			for (FaixaDoAviao.Variante va : FaixaDoAviao.variantes(md.porte())) {
				int[] m = comoMontar.apply(va);
				double[] d = medidasDoDesenho(f, m[0], m[1] == 1);
				String quem = md.porte() + " de " + va.toneis() + " tonéis" + (va.ponta() ? " com a ponta" : "");
				// o comprimento: o da fuselagem (do nariz ao fim da cauda) ou o de tudo (com a deriva), o mais perto (as famílias declaram de
				// jeitos diferentes: o turbo-hélice até a ponta da deriva, 22,86 e 22,67; o jato largo até o fim do cone, 55,05 e 55, a deriva
				// passa 3,25 dele)
				double comprimento = Math.abs(d[7] - va.comprimento()) <= Math.abs(d[1] - va.comprimento()) ? d[7] : d[1];
				double[][] pares = {{d[0], va.meiaEnvergadura()}, {comprimento, va.comprimento()}, {d[2], md.raio()}, {d[3], md.motorLado()},
						{d[4], md.motorAltura()}, {d[5], md.motorRaio()}, {d[6], md.topoDaDeriva()}};
				String[] nomes = {"a meia envergadura", "o comprimento", "o raio da fuselagem", "o lado do motor", "a altura do motor", "o raio do motor",
						"o topo da deriva"};
				for (int i = 0; i < pares.length; i++) {
					if (Math.abs(pares[i][0] - pares[i][1]) > 0.5) {
						String chave = md.porte() + ": " + nomes[i];
						if (DIVERGENCIAS_REPORTADAS.contains(chave)) {
							reportadas.add(chave);
							continue;
						}
						p.add(String.format(Locale.ROOT, "%s: %s %.2f no desenho, %.2f na faixa", quem, nomes[i], pares[i][0], pares[i][1]));
					}
				}
				System.out.printf(Locale.ROOT, "[medida] a faixa e o desenho, %s: a meia envergadura %.2f (%.2f), o comprimento da fuselagem %.2f (%.2f; o de tudo, "
						+ "com a deriva, %.2f), o raio %.2f (%.2f), o motor a %.2f e %.2f (%.2f e %.2f), raio %.2f (%.2f), a deriva %.2f (%.2f)%n", quem, d[0],
						va.meiaEnvergadura(), d[7], va.comprimento(), d[1], d[2], md.raio(), d[3], d[4], md.motorLado(), md.motorAltura(), d[5], md.motorRaio(), d[6],
						md.topoDaDeriva());
			}
		}
		return p;
	}

	@Test
	void aFaixaEOAviao() {
		// a tabela das Ruínas contra os modelos das famílias (o avião montado como a cena o monta: os tonéis e a ponta da variante); as
		// divergências reportadas ao dono, só enquanto existirem
		Set<String> reportadas = new HashSet<>();
		semProblemas("a faixa e o desenho", faixaContraDesenho(va -> new int[] {va.toneis(), va.ponta() ? 1 : 0}, reportadas));
		assertEquals(DIVERGENCIAS_REPORTADAS, reportadas, "a divergência reportada sumiu (a tabela foi corrigida?): tire-a de DIVERGENCIAS_REPORTADAS");
		// a cena monta a família, os tonéis e a ponta da variante das Ruínas
		List<String> p = new ArrayList<>();
		int conferidos = 0;
		for (QuedasNaMetropole.Plano pl : PLANOS) {
			Avioes.Aviao a = pl.aviao();
			if (a == null) {
				continue;
			}
			conferidos++;
			if (!a.familia().equals(pl.queda().familia()) || a.toneis() != pl.queda().variante().toneis()) {
				p.add(pl.queda() + ": a cena montou " + a.familia() + " de " + a.toneis() + " tonéis, a faixa é " + pl.queda().familia() + " de "
						+ pl.queda().variante().toneis());
			}
			for (Avioes.Secao s : pl.avioes().secoes()) {
				if (!FamiliasDeAviao.porId(pl.queda().familia()).tipos().contains(s.carro().tipo())) {
					p.add(pl.queda() + ": a seção " + s.carro().tipo() + " não é da família da faixa");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a faixa é o avião: %d aviões conferidos contra a variante das Ruínas%n", conferidos);
		semProblemas("a cena e a faixa", p);
		assertTrue(conferidos > 50);
		// a prova: a ponta longa do jato largo trocada pela curta na cena (os tonéis do curto, 3) não é a envergadura da faixa
		assertFalse(faixaContraDesenho(va -> new int[] {va.ponta() && va.meiaEnvergadura() > 25 ? 3 : va.toneis(), va.ponta() ? 1 : 0}).isEmpty(),
				"a prova da ponta longa");
	}

	// ============================================================================================== 5. a ordem da cidade

	/** O u (0 em T, 1 em S) do meio de um Carro posto, pela linha do deslize da queda. */
	static double u(QuedasNaMetropole.Plano pl, Carro c) {
		return new QuedasNaMetropole.Linha(pl.queda()).uEm(c.x(), c.z())[0];
	}

	/** As seções postas de cada papel no plano, com o grupo delas (o centro). */
	static Map<Papel, List<Avioes.Secao>> porPapel(Avioes.Plano pl) {
		Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
		Map<Papel, List<Avioes.Secao>> m = new TreeMap<>();
		for (Avioes.Secao s : pl.secoes()) {
			if (s.aviao() == 0) {
				m.computeIfAbsent(papeis.get(s.carro().tipo()), k -> new ArrayList<>()).add(s);
			}
		}
		return m;
	}

	/**
	 * A ORDEM DA CIDADE nos rasantes postos pela cena (o jeito "metropole_*"): os motores do chão (a Posta "chao") com o meio de 0,85 a 1,15
	 * (a folga: a busca da seção solta, 11 blocos, e o sorteio da cauda deitada), a cauda do chão de 0,55 a 0,8 (no deslize curto, atrás do último pedaço da fuselagem), nenhuma seção do chão antes de T (a crítica, 7: só por
	 * um acontecimento), e as do ar (a asa de fora, o motor no prédio) a até 14 + 7 do acontecimento delas. 'u' e o lado de cada uma pelo
	 * meio dela posto ({u, contagem}).
	 */
	static List<String> ordem(QuedasNaMetropole.Plano pl, Map<String, int[]> conta) {
		List<String> p = new ArrayList<>();
		QuedasNaMetropole.Medidas md = pl.medidas();
		if (!md.jeito().startsWith("metropole_")) {
			return p;
		}
		double comp = Math.max(1e-6, pl.queda().sParada() - pl.queda().sToque());
		// a folga: a busca da seção solta (os passos de 5 ao longo da linha e o anel de 6 em volta: QuedasNaMetropole.PASSOS_DA_SOLTA) e o
		// sorteio da cauda deitada (±0,02)
		double folga = (QuedasNaMetropole.PASSOS_DA_SOLTA[2] + 6) / comp + 0.02;
		Map<Papel, List<Avioes.Secao>> secoes = porPapel(pl.avioes());
		// o u do pedaço da fuselagem mais para trás (a cauda fica atrás dele quando o deslize é curto)
		double atrasDaFuselagem = Double.MAX_VALUE;
		for (Papel f : List.of(Papel.NARIZ, Papel.TONEL, Papel.TONEL_ASA)) {
			for (Avioes.Secao s : secoes.getOrDefault(f, List.of())) {
				atrasDaFuselagem = Math.min(atrasDaFuselagem, u(pl, s.carro()));
			}
		}
		Set<Carro> doAr = new HashSet<>();
		for (QuedasNaMetropole.Posta po : md.onde()) {
			if (!po.jeito().equals("chao")) {
				for (Avioes.Secao s : secoes.getOrDefault(po.papel(), List.of())) {
					if (Math.hypot(s.carro().x() - po.x(), s.carro().z() - po.z()) < 3) {
						doAr.add(s.carro());
					}
				}
			}
		}
		for (Map.Entry<Papel, List<Avioes.Secao>> e : secoes.entrySet()) {
			for (Avioes.Secao s : e.getValue()) {
				if (doAr.contains(s.carro())) {
					conta.computeIfAbsent("do_ar", k -> new int[1])[0]++;
					continue;
				}
				double us = u(pl, s.carro());
				if (us < -folga) {
					p.add(String.format(Locale.ROOT, "%s: a seção do chão %s antes de T (u %.2f; o deslize %.1f, o jeito %s, as postas dela %s)", pl.queda(), e.getKey(), us,
							comp, md.jeito(), postasDe(md, e.getKey())));
				}
				if (e.getKey() == Papel.MOTOR) {
					conta.computeIfAbsent("motores", k -> new int[1])[0]++;
					if (us < QuedasNaMetropole.MOTORES[0] - folga || us > QuedasNaMetropole.MOTORES[1] + folga) {
						p.add(String.format(Locale.ROOT, "%s: o motor do chão em u %.2f (de 0,85 a 1,15)", pl.queda(), us));
					}
				}
				if (e.getKey() == Papel.CAUDA && md.cauda() != PoseDaCauda.PRESA && !md.jeito().equals("metropole_avenida")) {
					conta.computeIfAbsent("caudas", k -> new int[1])[0]++;
					// de 0,55 a 0,8; no deslize curto (a fuselagem passa da faixa da cauda), atrás do último pedaço da fuselagem
					boolean naFaixa = us >= QuedasNaMetropole.CAUDA[0] - folga && us <= QuedasNaMetropole.CAUDA[1] + folga;
					boolean atras = us <= Math.min(QuedasNaMetropole.CAUDA[1], atrasDaFuselagem) + folga;
					if (!naFaixa && !atras) {
						p.add(String.format(Locale.ROOT, "%s: a cauda do chão em u %.2f (de 0,55 a 0,8, ou atrás da fuselagem, %.2f)", pl.queda(), us,
								atrasDaFuselagem));
					}
				}
			}
		}
		// as do ar perto do acontecimento: a asa de fora e o motor do prédio, a até QUEDA_DA_PECA (14) + a busca (7) da coluna dele
		for (QuedasNaMetropole.Posta po : md.onde()) {
			if (po.jeito().equals("ar")) {
				conta.computeIfAbsent("pecas_do_ar", k -> new int[1])[0]++;
				boolean perto = false;
				for (QuedaNaMetropole.Destroco d : pl.queda().destrocos()) {
					// o lugar posto a até a busca da coluna livre (5 da asa, 4 do motor) do ponto onde a peça cai, e ele a até QUEDA_DA_PECA (14) do
					// acontecimento
					perto |= !Double.isNaN(d.caiX()) && Math.hypot(d.caiX() - po.x(), d.caiZ() - po.z()) <= 5 + 1e-6
							&& Math.hypot(d.x() - d.caiX(), d.z() - d.caiZ()) <= 14 + 1e-6;
				}
				if (!perto) {
					p.add(pl.queda() + ": a peça do ar " + po.papel() + " longe de um acontecimento");
				}
			}
		}
		return p;
	}

	static String postasDe(QuedasNaMetropole.Medidas md, Papel papel) {
		StringBuilder s = new StringBuilder();
		for (QuedasNaMetropole.Posta po : md.onde()) {
			if (po.papel() == papel) {
				s.append(String.format(Locale.ROOT, "[%s u %.2f em (%.1f, %.1f)]", po.jeito(), po.u(), po.x(), po.z()));
			}
		}
		return s.toString();
	}

	@Test
	void aOrdemDaCidade() {
		List<String> p = new ArrayList<>();
		Map<String, int[]> conta = new TreeMap<>();
		int rasantes = 0;
		for (QuedasNaMetropole.Plano pl : PLANOS) {
			p.addAll(ordem(pl, conta));
			rasantes += pl.medidas().jeito().startsWith("metropole_") ? 1 : 0;
		}
		StringBuilder s = new StringBuilder();
		conta.forEach((k, v) -> s.append(k).append(' ').append(v[0]).append("; "));
		System.out.printf(Locale.ROOT, "[medida] a ordem da cidade: %d rasantes postos pela cena; %s%n", rasantes, s);
		semProblemas("a ordem da cidade", p);
		assertTrue(conta.getOrDefault("motores", new int[1])[0] > 20, "poucos motores no chão");
		// a prova: as mesmas quedas com a ordem do destroçado de sempre (os motores de 0,15 a 0,45: CenasDosAvioes.tDoPapel) reprovam
		List<String> prova = new ArrayList<>();
		int k = 0;
		for (QuedasNaMetropole.Plano pl : PLANOS) {
			if (!pl.medidas().jeito().startsWith("metropole_") || k++ >= 15) {
				continue;
			}
			QuedasNaMetropole.Plano outro = QuedasNaMetropole.calcular(planta(pl), mundo, cores, CenasDosAvioes::tDoPapel);
			prova.addAll(ordem(outro, new TreeMap<>()));
		}
		assertFalse(prova.isEmpty(), "a prova: a ordem de sempre passou");
	}

	// ============================================================================================== 6. a cauda

	@Test
	void aCauda() {
		Map<String, int[]> poses = new TreeMap<>();
		List<String> p = new ArrayList<>();
		int presas = 0;
		double maior = 0;
		List<Carro> umaPresa = null;
		QuedasNaMetropole.Plano daPresa = null;
		for (QuedasNaMetropole.Plano pl : PLANOS) {
			PoseDaCauda plano = pl.queda().cauda().pose();
			PoseDaCauda posta = pl.medidas().cauda();
			poses.computeIfAbsent(plano + "->" + posta, k -> new int[1])[0]++;
			if (posta == PoseDaCauda.PRESA) {
				presas++;
				List<Carro> cauda = caudaPosta(pl);
				double vao = apoiosNaLaje(pl, cauda, 0);
				if (Double.isNaN(vao) || vao > QuedasNaMetropole.APOIO_NA_LAJE + 1e-9) {
					p.add(pl.queda() + ": a cauda presa sem os 3 apoios a até 0,05 da laje (" + vao + ")");
				} else {
					maior = Math.max(maior, vao);
				}
				umaPresa = cauda;
				daPresa = pl;
			}
			// a posta é a do plano, ou a deitada (a saída da presa sem laje e da de pé sem lugar); nunca outra
			if (posta != null && posta != plano && posta != PoseDaCauda.DEITADA) {
				p.add(pl.queda() + ": a cauda " + posta + " onde o plano pedia " + plano);
			}
		}
		StringBuilder s = new StringBuilder();
		poses.forEach((k, v) -> s.append(k).append(' ').append(v[0]).append("; "));
		System.out.printf(Locale.ROOT, "[medida] a cauda (a do plano -> a posta): %s presas %d, o maior vão dos 3 apoios %.3f%n", s, presas, maior);
		semProblemas("a cauda", p);
		// as três poses aparecem (a deitada é a saída das outras duas), e a do plano segue as chances dele (45, 30, 25: o QuedaNaMetropoleTest)
		assertTrue(poses.keySet().stream().anyMatch(k -> k.endsWith("->DEITADA")), "nenhuma cauda deitada");
		if (umaPresa != null) {
			// a prova: a laje um quarto de bloco acima, os apoios não encostam
			assertTrue(Double.isNaN(apoiosNaLaje(daPresa, umaPresa, 0.25)), "a prova da laje");
		}
	}

	/**
	 * As seções da cauda presa: o grupo rígido da seção da CAUDA posta no lote do prédio (a cauda, a deriva e, quando couberam juntos, os
	 * profundores).
	 */
	static List<Carro> caudaPosta(QuedasNaMetropole.Plano pl) {
		List<Carro> l = new ArrayList<>();
		Map<TipoDeCarro, Papel> papeis = AvioesTest.papeis();
		long predio = pl.queda().cauda().predio();
		Predio p = pl.queda().corte(predio).predio();
		double[] grupo = null;
		for (Avioes.Secao s : pl.avioes().secoes()) {
			if (papeis.get(s.carro().tipo()) == Papel.CAUDA && p.contem(s.carro().mestreX(), s.carro().mestreZ())) {
				grupo = s.centro();
			}
		}
		for (Avioes.Secao s : pl.avioes().secoes()) {
			if (grupo != null && s.centro() == grupo) {
				l.add(s.carro());
			}
		}
		return l;
	}

	/** Os 3 apoios no desenho contra a laje do prédio (o desenho dele pelo Rodovias: o bloco sólido mais alto) mais 'subir'. */
	static double apoiosNaLaje(QuedasNaMetropole.Plano pl, List<Carro> cauda, double subir) {
		PlantaDaMetropole planta = planta(pl);
		Predio predio = pl.queda().corte(pl.queda().cauda().predio()).predio();
		Volume desenho = mundo.volume(predio, planta.explosoes());
		ChaoDosAvioes laje = new ChaoDosAvioes(0) {
			@Override
			int[] coluna(int x, int z) {
				if (!predio.contem(x, z)) {
					return null;
				}
				int y = ChaoDaMetropole.topoDoDesenho(predio, desenho, x, z, Integer.MAX_VALUE);
				return y == Integer.MIN_VALUE ? null : new int[] {y, y};
			}

			@Override
			public double altura(double x, double z) {
				int[] c = this.coluna((int) Math.floor(x), (int) Math.floor(z));
				return c == null ? -4096 : c[1] + 1 + subir;
			}
		};
		return QuedasNaMetropole.apoiosNaLaje(cauda, laje);
	}

	// ============================================================================================== 7. os jogados

	/** As poses dos jogados e o queimado só dentro do fogo: {capotado, de lado, de rodas, queimados}, os problemas em 'p'. */
	static int[] jogados(QuedasNaMetropole.Plano pl, List<Avioes.PecaSolta> jogados, List<String> p) {
		int[] c = new int[4];
		for (Avioes.PecaSolta j : jogados) {
			Carro carro = j.carro();
			Postura.Jeito jeito = carro.postura();
			if (jeito == Postura.Jeito.CAPOTADO) {
				c[0]++;
			} else if (jeito == Postura.Jeito.DE_LADO) {
				c[1]++;
			} else if (jeito == Postura.Jeito.RODAS) {
				c[2]++;
			} else {
				p.add(nome(pl, carro) + ": o jogado " + jeito + " (sem apoio)");
			}
			boolean queimado = queimado(pl, carro);
			boolean noFogo = pl.queda().noFogo(carro.mestreX(), carro.mestreZ());
			if (queimado && !noFogo) {
				p.add(nome(pl, carro) + ": queimado fora do fogo");
			}
			c[3] += queimado ? 1 : 0;
			if (pl.queda().nucleo(carro.mestreX(), carro.mestreZ())) {
				p.add(nome(pl, carro) + ": o jogado no sulco");
			}
		}
		return c;
	}

	/** O carro da Frota que a queda tirou e jogou como 'j' (a mesma semente). */
	static Carro original(QuedasNaMetropole.Plano pl, Carro j) {
		for (Carro c : pl.tirados()) {
			if (c.semente() == j.semente() && c.tipo() == j.tipo()) {
				return c;
			}
		}
		throw new AssertionError(nome(pl, j) + ": o jogado sem o carro tirado");
	}

	/**
	 * O jogado ficou QUEIMADO (o queimado barato: a cor do calor sobre a dele, a ferrugem 3, sem vidro, sem pneu)? Pela cor do carro tirado
	 * (o carro da Frota pode já ter a ferrugem 3, sem vidro e sem pneu).
	 */
	static boolean queimado(QuedasNaMetropole.Plano pl, Carro j) {
		Carro o = original(pl, j);
		return j.ferrugem() == 3 && j.vidro() == 2 && j.rodas() == 1 && j.cor() == PinturasDeAviao.queimada(o.cor()) && j.cor() != o.cor();
	}

	@Test
	void osJogados() {
		List<String> p = new ArrayList<>();
		int[] total = new int[4];
		int tirados = 0;
		for (QuedasNaMetropole.Plano pl : PLANOS) {
			int[] c = jogados(pl, pl.jogados(), p);
			for (int i = 0; i < 4; i++) {
				total[i] += c[i];
			}
			tirados += pl.tirados().size();
		}
		int n = total[0] + total[1] + total[2];
		System.out.printf(Locale.ROOT, "[medida] os jogados: %d dos %d tirados (60%% voltam: os outros somem debaixo do entulho); capotados %d, de lado %d (com a "
				+ "diagonal), de rodas %d; queimados %d%n", n, tirados, total[0], total[1], total[2], total[3]);
		semProblemas("os jogados", p);
		assertTrue(n >= 30, "poucos jogados: " + n);
		// as poses nas chances (o plano, 4.8: capotado 35, de lado 35 + 15 da diagonal, de rodas 15), a 3 desvios
		double[] alvo = {0.35, 0.50, 0.15};
		for (int i = 0; i < 3; i++) {
			double f = (double) total[i] / n;
			double sigma = Math.sqrt(alvo[i] * (1 - alvo[i]) / n);
			assertTrue(Math.abs(f - alvo[i]) <= 3 * sigma + 0.02, String.format(Locale.ROOT, "a pose %d em %.3f (o alvo %.2f, σ %.3f)", i, f, alvo[i], sigma));
		}
		// a prova: um jogado queimado fora do fogo e um na diagonal são pegos
		QuedasNaMetropole.Plano pl = null;
		for (QuedasNaMetropole.Plano k : PLANOS) {
			if (!k.jogados().isEmpty()) {
				pl = k;
				break;
			}
		}
		Avioes.PecaSolta j = pl.jogados().get(0);
		Carro c = j.carro();
		int[] longe = foraDoFogo(pl.queda());
		Carro fora = new Carro(c.tipo(), longe[0] + 0.5, longe[1] + 0.5, c.chao(), c.rumo(), c.inclinacao(), 45, c.apoio(),
				PinturasDeAviao.queimada(original(pl, c).cor()), c.cor2(), 3, 2, 1, -1, -1,
				c.amassado(), c.extras(), 0, c.semente());
		List<String> prova = new ArrayList<>();
		jogados(pl, List.of(new Avioes.PecaSolta(fora, j.celulas(), j.chunks(), j.aviao())), prova);
		assertEquals(2, prova.size(), "a prova: " + prova);
	}

	/** Uma coluna fora do fogo da queda. */
	static int[] foraDoFogo(QuedaNaMetropole.Plano q) {
		double[] s = q.parada();
		for (int r = 0;; r += 8) {
			int x = (int) Math.floor(s[0]) + r;
			int z = (int) Math.floor(s[2]);
			if (!q.noFogo(x, z)) {
				return new int[] {x, z};
			}
		}
	}

	// ============================================================================================== 9. as cidades sem a queda

	@Test
	void asCidadesSemAQuedaNaoMudam() {
		// no mundo do jogo (sem a chave), nenhuma metrópole sem a queda tem plano, filtro nem jogados em chunk nenhum dela (a Frota e o
		// bairro guardados são da chave: esquecidos antes e depois, como o mundo novo os esquece)
		DevilsDenCarros.esquecerOMundo();
		Rodovias semChave = mundo(SAL, false);
		int cidades = 0;
		int chunks = 0;
		Povoado comQueda = null;
		for (Povoado m : metropoles(semChave)) {
			PlantaDaMetropole pl = semChave.plantaDaMetropole(m);
			if (pl.queda() != null) {
				comQueda = comQueda == null ? m : comQueda;
				continue;
			}
			if (cidades >= 3) {
				continue;
			}
			cidades++;
			for (int x0 = Math.floorDiv(m.x() - m.raio(), 16) * 16; x0 <= m.x() + m.raio(); x0 += 64) {
				for (int z0 = Math.floorDiv(m.z() - m.raio(), 16) * 16; z0 <= m.z() + m.raio(); z0 += 64) {
					QuedasNaMetropole.NoChunk n = QuedasNaMetropole.perto(semChave, x0, z0, x0 + 15, z0 + 15);
					chunks++;
					assertTrue(n.planos().isEmpty() && n.jogados().isEmpty() && n.avioes().vazio(), "a cidade sem a queda em (" + x0 + ", " + z0 + ")");
					for (Carro c : Frota.perto(semChave, x0, z0, x0 + 15, z0 + 15)) {
						assertFalse(n.engole(c));
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as cidades sem a queda: %d metrópoles, %d chunks, nenhum plano nem filtro%n", cidades, chunks);
		DevilsDenCarros.esquecerOMundo();
		assertTrue(cidades == 3 && chunks > 100);
		// a prova: a mesma cidade com a chave tem o plano e o filtro
		Povoado m = null;
		for (Povoado k : metropoles(semChave)) {
			if (semChave.plantaDaMetropole(k).queda() == null) {
				m = k;
				break;
			}
		}
		PlantaDaMetropole comChave = mundo.plantaDaMetropole(m);
		assertTrue(comChave.queda() != null);
		int[] e = comChave.queda().extensao();
		assertFalse(QuedasNaMetropole.perto(mundo, (e[0] + e[2]) / 2, (e[1] + e[3]) / 2, (e[0] + e[2]) / 2 + 15, (e[1] + e[3]) / 2 + 15).planos().isEmpty());
	}

	// ============================================================================================== 10. a ordem dos chunks

	@Test
	void aOrdemDosChunksNaoMudaNada() {
		// as primeiras quedas com o avião: o que cada chunk da extensão delas põe (o avião, os jogados, os montes), contra o mesmo pedido
		// noutra instância do mundo, com os chunks embaralhados
		List<int[]> chunks = new ArrayList<>();
		Map<String, Set<Object>> antes = new LinkedHashMap<>();
		int k = 0;
		for (QuedasNaMetropole.Plano pl : PLANOS) {
			if (pl.aviao() == null || k++ >= 3) {
				continue;
			}
			int[] e = pl.queda().extensao();
			for (int x = Math.floorDiv(e[0], 16) * 16; x <= e[2]; x += 16) {
				for (int z = Math.floorDiv(e[1], 16) * 16; z <= e[3]; z += 16) {
					chunks.add(new int[] {x, z});
					QuedasNaMetropole.NoChunk n = QuedasNaMetropole.noChunk(pl, x, z, x + 15, z + 15);
					Set<Object> s = doChunk(n);
					antes.merge(x + "," + z, s, (a, b) -> {
						Set<Object> u = new HashSet<>(a);
						u.addAll(b);
						return u;
					});
				}
			}
		}
		assertTrue(chunks.size() > 100, "poucos chunks: " + chunks.size());
		QuedasNaMetropole.esquecer();
		Rodovias outro = mundo(SAL, true);
		List<int[]> embaralhados = new ArrayList<>(chunks);
		Collections.shuffle(embaralhados, new Random(9));
		int iguais = 0;
		int objetos = 0;
		Set<String> vistos = new HashSet<>();
		for (int[] ch : embaralhados) {
			if (!vistos.add(ch[0] + "," + ch[1])) {
				continue;
			}
			QuedasNaMetropole.NoChunk n = QuedasNaMetropole.perto(outro, ch[0], ch[1], ch[0] + 15, ch[1] + 15);
			Set<Object> s = doChunk(n);
			Set<Object> esperado = antes.get(ch[0] + "," + ch[1]);
			// o chunk pode ter também o de outra queda perto (a extensão dela): o da primeira lista tem de estar todo nele
			assertTrue(s.containsAll(esperado), "o chunk " + ch[0] + ", " + ch[1]);
			iguais++;
			objetos += esperado.size();
		}
		System.out.printf(Locale.ROOT, "[medida] a ordem dos chunks: %d chunks iguais, %d coisas postas (o mundo %d de novo, embaralhado)%n", iguais, objetos, SAL);
		assertTrue(objetos > 0);
		// a prova: o mesmo chunk noutro mundo (sal 22) não põe o mesmo
		QuedasNaMetropole.esquecer();
		Rodovias terceiro = mundo(22, true);
		boolean diferente = false;
		for (int[] ch : chunks) {
			Set<Object> esperado = antes.get(ch[0] + "," + ch[1]);
			if (esperado.isEmpty()) {
				continue;
			}
			diferente |= !doChunk(QuedasNaMetropole.perto(terceiro, ch[0], ch[1], ch[0] + 15, ch[1] + 15)).containsAll(esperado);
		}
		assertTrue(diferente, "a prova");
		QuedasNaMetropole.esquecer();
	}

	/** O que o chunk põe, comparável: as seções, as peças, os miúdos, os jogados e os montes. */
	static Set<Object> doChunk(QuedasNaMetropole.NoChunk n) {
		Set<Object> s = new HashSet<>(AvioesTest.doChunk(n.avioes()));
		for (Avioes.PecaSolta j : n.jogados()) {
			s.add(j.carro());
		}
		s.addAll(n.montes());
		return s;
	}

	// ============================================================================================== 11. o custo

	@Test
	void oCusto() {
		List<Double> ms = new ArrayList<>();
		Map<String, List<Double>> porFase = new TreeMap<>();
		for (QuedasNaMetropole.Plano pl : PLANOS) {
			ms.add(pl.medidas().ms());
			pl.medidas().tempos().forEach((k, v) -> porFase.computeIfAbsent(k, x -> new ArrayList<>()).add(v));
		}
		Collections.sort(ms);
		Map<String, Integer> recusas = new TreeMap<>();
		Map<String, Integer> jeitos = new TreeMap<>();
		for (QuedasNaMetropole.Plano k : PLANOS) {
			k.medidas().recusas().forEach((x, v) -> recusas.merge(x, v, Integer::sum));
			jeitos.merge(k.medidas().jeito(), 1, Integer::sum);
		}
		System.out.printf(Locale.ROOT, "[medida] os jeitos postos: %s; as recusas somadas: %s%n", jeitos, recusas);
		StringBuilder fs = new StringBuilder();
		porFase.forEach((k, v) -> {
			Collections.sort(v);
			fs.append(String.format(Locale.ROOT, "%s %.1f (máx %.1f); ", k, v.get(v.size() / 2), v.get(v.size() - 1)));
		});
		// o chunk que monta o plano (o primeiro pedido: o plano inteiro) e os outros (o plano guardado)
		QuedasNaMetropole.esquecer();
		QuedasNaMetropole.Plano pl = PLANOS.get(1);
		int[] e = pl.queda().extensao();
		int cx = Math.floorDiv((e[0] + e[2]) / 2, 16) * 16;
		int cz = Math.floorDiv((e[1] + e[3]) / 2, 16) * 16;
		long t0 = System.nanoTime();
		QuedasNaMetropole.perto(mundo, cx, cz, cx + 15, cz + 15);
		double primeiro = (System.nanoTime() - t0) / 1e6;
		List<Double> outros = new ArrayList<>();
		for (int x = Math.floorDiv(e[0], 16) * 16; x <= e[2]; x += 16) {
			for (int z = Math.floorDiv(e[1], 16) * 16; z <= e[3]; z += 16) {
				long t = System.nanoTime();
				QuedasNaMetropole.perto(mundo, x, z, x + 15, z + 15);
				outros.add((System.nanoTime() - t) / 1e6);
			}
		}
		Collections.sort(outros);
		double mediana = ms.get(ms.size() / 2);
		double porChunk = outros.get(outros.size() / 2);
		List<Double> frio = new ArrayList<>(CPU);
		Collections.sort(frio);
		// o plano de novo, duas vezes (o menor): com o que o mundo faz de todo jeito já feito (a Frota das ruas, os desenhos dos prédios, a
		// sinalização da cidade, os desenhos dos modelos), só a conta do avião; e a mesma resposta
		List<Double> cpu = new ArrayList<>();
		for (QuedasNaMetropole.Plano k : PLANOS) {
			double menor = Double.MAX_VALUE;
			for (int vez = 0; vez < 2; vez++) {
				long c0 = cpu();
				QuedasNaMetropole.Plano de = QuedasNaMetropole.calcular(planta(k), mundo, cores);
				menor = Math.min(menor, (cpu() - c0) / 1e6);
				assertEquals(resumo(k), resumo(de), k.queda() + ": o plano mudou na outra conta");
			}
			cpu.add(menor);
		}
		Collections.sort(cpu);
		double medianaDaCpu = cpu.get(cpu.size() / 2);
		System.out.printf(Locale.ROOT, "[medida] o custo: o plano do avião %.1f ms de CPU na mediana (p90 %.1f, o maior %.1f; o teto do plano, 4.9: 150 ms por "
				+ "queda; o menor de duas contas, com o que o mundo faz de todo jeito já feito); a primeira conta (fria), %.1f ms de CPU na mediana (p90 %.1f), "
				+ "%.1f no relógio (p90 %.1f, o maior %.1f); por fase, a mediana no relógio: %s o chunk que monta o plano %.1f ms; cada chunk depois, %.3f ms na "
				+ "mediana (%.3f no maior; o teto: 1 ms a mais)%n", medianaDaCpu, cpu.get(cpu.size() * 9 / 10), cpu.get(cpu.size() - 1), frio.get(frio.size() / 2),
				frio.get(frio.size() * 9 / 10), mediana, ms.get(ms.size() * 9 / 10), ms.get(ms.size() - 1), fs, primeiro, porChunk, outros.get(outros.size() - 1));
		assertTrue(medianaDaCpu <= TETO_DO_PLANO, "o plano do avião: " + medianaDaCpu + " ms de CPU na mediana");
		assertTrue(porChunk <= 1.0, "o chunk: " + porChunk + " ms");
	}

	/**
	 * O teto do plano do avião por queda (o plano, 4.9: ms, a mediana), no TEMPO DE CPU da linha do teste, o menor de duas contas com o que
	 * o mundo faz de todo jeito já feito (a Frota das ruas, os desenhos dos prédios, a sinalização da cidade, os desenhos dos modelos). ⛑
	 * 10/10/2026: com as outras partes compilando ao lado, o relógio da parede da mesma conta ia de 140 a 350 ms, e a CPU da primeira conta
	 * de 125 a 190. A primeira medida, ~900 ms, desceu pelo perfil (o doc 13, "O avião e os carros da queda na metrópole", Medido).
	 */
	static final double TETO_DO_PLANO = 150;
}
