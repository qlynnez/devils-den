package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.DoubleBinaryOperator;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.QuedasNaMetropole;
import com.devilsden.carros.Trens;
import com.devilsden.dev.IrNaQuedaDaMetropole.Achada;
import com.devilsden.dev.IrNaQuedaDaMetropole.Camera;
import com.devilsden.dev.IrNaQuedaDaMetropole.Lugar;
import com.devilsden.dev.IrNaQuedaDaMetropole.SemACena;
import com.devilsden.dev.roteiro.Passo;
import com.devilsden.dev.roteiro.Roteiro;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Classe;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.ObrasDaQueda;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;

/**
 * As ferramentas da QUEDA DE AVIÃO NA METRÓPOLE (M4A2h-e, 10/10/2026; IrNaQuedaDaMetropole: o /dd metropole queda ir e contar), num mundo
 * de mentira com a chave "todas" (toda metrópole com a queda; o chão ondulado, sem vulcões), pelo Rodovias de verdade e pelo plano do avião
 * do mod Carros. Cada teste com a prova, pela produção:
 * 1. cada cena acha o lugar dela, e só a que a queda não tem falha (a torre sem alto cortado, o rasgo sem rasgo nem parada, a silhueta
 *    sem a silhueta, o metrô na cidade sem metrô, a cauda que a cena do mod Carros não pôs, a cidade sem rodovia de pé); a prova: as
 *    falhas que acontecem, uma a uma, contra a conta do plano, e a cauda posta numa queda e não posta noutra;
 * 2. a câmera fica abaixo das nuvens (o pé em y 180 no máximo, nunca a menos de 3 do ponto olhado), olha o lugar e, de cima, põe o avião
 *    voando da esquerda para a direita; a entrada de trás fica fora da cidade; a prova: sem o teto, a câmera alta passa das nuvens, e a
 *    entrada de frente fica dentro; desde a revisão (10/10/2026), a de trás da rodovia fica no eixo dela (a prova: o rumo de antes) e a
 *    câmera fica fora dos prédios (a prova: a câmera de antes, num bloco);
 * 3. os comandos da queda nos roteiros m4a2h-*.txt existem (a cena, a vista, o jeito, a família e os números nos limites do comando); a
 *    prova: a linha com uma cena que não existe;
 * 4. cada roteiro m4a2h-*.txt cabe nos 20 minutos do executor (as esperas no orçamento) com no máximo 2 lugares longe; a prova: o
 *    roteiro com 3 lugares;
 * 5. a contagem diz o que o doc 05 promete (as chaves do JSON) e os números batem entre si; a prova: o JSON sem os carros;
 * 6. desde a revisão, as contas do no_mundo: num mundo igual à conta, nenhum solto, lâmina ou pendurado nos prédios golpeados (as provas:
 *    o térreo de meio prédio tirado, a lâmina de 2 colunas, o bloco voando), e o vão debaixo do avião (as provas: a peça pairando e a
 *    pendurada sobre um piso cortado);
 * 7. desde a primeira rodada no jogo (11/10/2026): o núcleo e os montes conferidos pelo alto da obra (a prova: pelo topo do plano, a laje
 *    solta da beira conta como o núcleo acima da conta); os fluidos pela pegada da queda (a prova: a caixa inteira, a lava das cavernas
 *    debaixo da cidade conta); os apoios pelo desenho (as provas: a peça 1 acima do chão, a coluna da face 2 abaixo); a câmera com a linha
 *    livre até o ponto olhado e a da cauda no meio dela (a prova: a câmera de antes, sem a linha).
 */
class IrNaQuedaDaMetropoleTest {
	static final double[] PESOS = {25, 25, 25, 25};
	/** Quantas quedas o teste olha (as mais perto da origem do mundo de mentira). */
	static final int QUEDAS = 10;
	/**
	 * O orçamento das esperas de um roteiro: dos 20 minutos do executor, o resto fica para o mundo novo (~30 s), a medida das quedas (~1 min
	 * com o caminho), as sincronias e a geração das cidades (mais lenta que a do ermo). ⚑ proposta (a rodada m4a2-fg, com 3,3 min de
	 * esperas, levou 6,5 min).
	 */
	static final double ORCAMENTO_DAS_ESPERAS_S = 12 * 60;
	/** Os lugares longe por roteiro (gerar chunk longe é lento: a regra dos roteiros das quedas). */
	static final int LUGARES_LONGE = 2;

	static Rodovias mundo;
	static List<Achada> quedas;

	@BeforeAll
	static void montar() {
		Povoados p = new Povoados(Povoados.mistura(11L ^ 0x50F0AD05_C1DADE5L), (x, z) -> false);
		mundo = new Rodovias(p, (x, z) -> 64 + (int) Math.round(6 * Math.sin(x / 97.0) * Math.cos(z / 131.0)), Ferrovias.SEM_VULCOES, (x, z) -> PESOS,
				true);
		quedas = IrNaQuedaDaMetropole.achar(mundo, 0, 0, 40000, IrNaQuedaDaMetropole.QUALQUER, IrNaQuedaDaMetropole.QUALQUER, QUEDAS);
	}

	@AfterAll
	static void soltar() {
		mundo = null;
		quedas = null;
	}

	/** O lugar da cena, ou null quando a queda não a tem (SemACena). */
	static Lugar lugarOuNada(String cena, Achada a) {
		try {
			double[] s = a.queda().parada();
			return IrNaQuedaDaMetropole.lugar(cena, a, mundo, s[0], s[2]);
		} catch (SemACena e) {
			return null;
		}
	}

	// ============================================================================================================= 1. as cenas
	@Test
	void cadaCenaAchaOLugarDela() {
		assertEquals(QUEDAS, quedas.size(), "o mundo da chave sem quedas perto da origem");
		Map<String, int[]> porCena = new TreeMap<>();
		Map<String, String> falhas = new TreeMap<>();
		for (Achada a : quedas) {
			for (String cena : IrNaQuedaDaMetropole.CENAS) {
				int[] c = porCena.computeIfAbsent(cena, k -> new int[2]);
				Lugar l;
				try {
					double[] s = a.queda().parada();
					l = IrNaQuedaDaMetropole.lugar(cena, a, mundo, s[0], s[2]);
				} catch (SemACena e) {
					c[1]++;
					falhas.putIfAbsent(cena, e.getMessage());
					// a prova: só falha a cena que a queda não tem
					assertTrue(semACena(cena, a), "a cena " + cena + " falhou numa queda que a tem: " + e.getMessage() + " (" + a.queda() + ")");
					continue;
				}
				c[0]++;
				assertFalse(semACena(cena, a), "a cena " + cena + " achou lugar numa queda que não a tem (" + a.queda() + ")");
				for (double v : new double[] {l.x(), l.z(), l.base(), l.olhar()[0], l.olhar()[1], l.olhar()[2]}) {
					assertTrue(Double.isFinite(v), "a cena " + cena + " com um número que não é número");
				}
				assertEquals(1, Math.hypot(l.rumo()[0], l.rumo()[1]), 1e-9, "o rumo da cena " + cena + " não é unitário");
				Povoado m = a.planta().metropole();
				assertTrue(Math.hypot(l.x() - m.x(), l.z() - m.z()) <= m.raio() + 8, "a cena " + cena + " fora da cidade");
			}
		}
		StringBuilder t = new StringBuilder();
		porCena.forEach((k, c) -> t.append(String.format(Locale.ROOT, "%s %d/%d; ", k, c[0], c[0] + c[1])));
		System.out.printf(Locale.ROOT, "[medida] as cenas nas %d quedas mais perto da origem do mundo da chave: %s as falhas: %s%n", quedas.size(), t, falhas);
		for (String sempre : List.of("principal", "toque", "deslize", "entrada", "cima", "rotatoria")) {
			assertEquals(QUEDAS, porCena.get(sempre)[0], "a cena " + sempre + " não achou lugar em todas");
		}
		for (String alguma : List.of("rodovia", "torre", "rasgo", "cauda")) {
			assertTrue(porCena.get(alguma)[0] > 0, "a cena " + alguma + " em nenhuma queda");
		}
		// a prova: a falha acontece (a cena que a queda não tem), e é a que a conta do plano diz; na cauda, pela produção, uma queda com a
		// cauda posta e outra sem (as medidas da cena dizem qual, e o lugar tem de concordar nas duas)
		assertFalse(falhas.isEmpty(), "nenhuma cena falhou nas " + QUEDAS + " quedas: a prova não aconteceu");
		assertTrue(porCena.get("cauda")[0] > 0 && porCena.get("cauda")[1] > 0, "a cauda posta e a sem cauda nas " + QUEDAS + " quedas: "
				+ Arrays.toString(porCena.get("cauda")));
	}

	/**
	 * A queda não tem o que a cena pede (a conta do plano, sem o lugar): a mesma regra do lugar, conferida por outro caminho. A cauda pela
	 * pose que ficou nas medidas da cena do mod Carros (o lugar procura a seção posta com o papel "cauda"); a rodovia pelas rodovias da
	 * cidade com o pedaço de pé (o lugar procura o encontro mais perto do rasgo). ⛑ 10/10/2026, a revisão da parte e: as duas chamavam o
	 * próprio lugar, e os dois asserts delas nunca podiam falhar.
	 */
	static boolean semACena(String cena, Achada a) {
		List<Corte> cortes = a.queda().cortes();
		return switch (cena) {
			case "torre" -> cortes.stream().noneMatch(co -> co.classe() == Classe.ALTO_CORTADO);
			case "rasgo" -> cortes.stream().noneMatch(co -> co.classe() == Classe.RASGO || co.classe() == Classe.PARADA);
			case "silhueta" -> cortes.stream().noneMatch(Corte::silhueta);
			case "metro" -> a.planta().metro() == null;
			case "rotatoria" -> a.planta().rotatoria() == null;
			case "cauda" -> QuedasNaMetropole.daQueda(a.planta(), mundo).medidas().cauda() == null;
			case "rodovia" -> rodoviasDePe(a).isEmpty();
			default -> false;
		};
	}

	/** As rodovias da cidade com o pedaço de pé (a planta as construiu até o encontro). */
	static List<Trecho> rodoviasDePe(Achada a) {
		return mundo.rodoviasDaCidade(a.planta().metropole()).stream().filter(t -> a.planta().rodoviaConstruida(t) != null).toList();
	}

	// ============================================================================================================ 2. a câmera
	@Test
	void aCameraFicaAbaixoDasNuvensEOlhaOLugar() {
		int cameras = 0;
		int descidas = 0;
		Lugar alto = null;
		for (Achada a : quedas) {
			for (String cena : IrNaQuedaDaMetropole.CENAS) {
				Lugar l = lugarOuNada(cena, a);
				if (l == null) {
					continue;
				}
				for (String vista : IrNaQuedaDaMetropole.VISTAS) {
					for (int[] da : new int[][] {{0, 300}, {250, 60}, {60, 5}, {150, 15}, {6, 0}}) {
						Camera c = IrNaQuedaDaMetropole.camera(l, vista, da[0], da[1], IrNaQuedaDaMetropole.ABAIXO_DAS_NUVENS);
						cameras++;
						descidas += c.y() < c.pedida() ? 1 : 0;
						String onde = cena + " " + vista + " " + da[0] + " " + da[1];
						assertTrue(c.y() <= IrNaQuedaDaMetropole.ABAIXO_DAS_NUVENS + 1e-9 || c.y() <= l.olhar()[1] + IrNaQuedaDaMetropole.ACIMA_DO_OLHAR + 1e-9,
								"a câmera acima das nuvens: " + onde + " em " + c.y());
						assertTrue(c.y() >= Math.min(c.pedida(), Math.max(IrNaQuedaDaMetropole.ABAIXO_DAS_NUVENS, l.olhar()[1] + IrNaQuedaDaMetropole.ACIMA_DO_OLHAR))
								- 1e-9, "a câmera desceu demais: " + onde);
						if (vista.equals("cima")) {
							// de cima: a frente do avião é a direita da foto
							double[] direita = Trens.direita(Trens.frente(c.yaw()));
							assertEquals(1, direita[0] * l.rumo()[0] + direita[1] * l.rumo()[1], 1e-5, "de cima, o avião não voa para a direita: " + onde);
							if (da[1] == 300) {
								alto = l;
							}
						} else if (da[0] > 0) {
							// a câmera olha o ponto do lugar
							double[] f = Trens.frente(c.yaw());
							double dx = l.olhar()[0] - c.x();
							double dz = l.olhar()[2] - c.z();
							double n = Math.hypot(dx, dz);
							assertTrue(n < 1e-6 || (f[0] * dx + f[1] * dz) / n > 0.999, "a câmera não olha o lugar: " + onde);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a câmera: %d posições nas %d quedas, %d descidas pelas nuvens%n", cameras, quedas.size(), descidas);
		assertTrue(descidas > 0, "nenhuma câmera desceu pelas nuvens: o teto não foi exercitado");
		// a prova: sem o teto, a câmera de cima com ALT 300 passa das nuvens
		assertNotNull(alto);
		assertTrue(IrNaQuedaDaMetropole.camera(alto, "cima", 0, 300, Double.MAX_VALUE).y() > IrNaQuedaDaMetropole.ABAIXO_DAS_NUVENS);
	}

	/**
	 * A ENTRADA de trás fica FORA da cidade (o roteiro: DIST 250, ALT 60): o alvo é a borda pela linha, e a câmera recua pela própria linha,
	 * que vem de fora; ela olha o primeiro prédio golpeado no voo (o degrau do skyline), que fica mais para dentro. A prova: a mesma câmera
	 * "de frente" (a VISTA frente) fica mais para dentro. Medido: o primeiro golpe a quanto da borda (o que a distância de visão do roteiro
	 * tem de alcançar: 250 mais isso).
	 */
	@Test
	void aEntradaDeTrasFicaForaDaCidade() {
		int fora = 0;
		int funda = 0;
		List<Long> doGolpe = new ArrayList<>();
		for (Achada a : quedas) {
			Lugar l = IrNaQuedaDaMetropole.lugar("entrada", a, mundo, 0, 0);
			Povoado m = a.planta().metropole();
			Camera tras = IrNaQuedaDaMetropole.camera(l, "tras", 250, 60, IrNaQuedaDaMetropole.ABAIXO_DAS_NUVENS);
			Camera frente = IrNaQuedaDaMetropole.camera(l, "frente", 250, 60, IrNaQuedaDaMetropole.ABAIXO_DAS_NUVENS);
			double dTras = Math.hypot(tras.x() - m.x(), tras.z() - m.z());
			double dFrente = Math.hypot(frente.x() - m.x(), frente.z() - m.z());
			doGolpe.add(Math.round(Math.hypot(l.olhar()[0] - l.x(), l.olhar()[2] - l.z())));
			// com E na borda do círculo (a linha entra por ela: E é onde ela sai do círculo, para trás, se não passou antes de 130 acima do
			// chão), o alvo é a borda e a câmera de trás fica fora
			double[] e = a.queda().entrada();
			if (Math.hypot(e[0] - m.x(), e[2] - m.z()) >= m.raio() - 2) {
				assertTrue(Math.abs(Math.hypot(l.x() - m.x(), l.z() - m.z()) - m.raio()) <= 2, "o alvo da entrada não é a borda: " + a.queda());
				assertTrue(dTras > m.raio(), "a entrada de trás dentro da cidade: " + a.queda() + " a " + dTras + " do centro, raio " + m.raio());
				// a prova: a de frente, pela mesma conta, fica mais para dentro
				assertTrue(dFrente < dTras, "a câmera de frente não ficou mais para dentro: " + a.queda());
				fora++;
			} else {
				funda++;
			}
		}
		doGolpe.sort(null);
		System.out.printf(Locale.ROOT, "[medida] a entrada de trás a 250: %d de %d fora da cidade (%d com E dentro dela); o primeiro golpe a %s da borda%n",
				fora, quedas.size(), funda, doGolpe);
		assertTrue(fora > 0, "nenhuma linha entrando pela borda");
	}

	/** A distância de (x, z) ao eixo da rodovia mais perto da lista (os pontos do trecho, ligados em linha reta). */
	static double foraDoEixo(List<Trecho> rodovias, double x, double z) {
		double melhor = Double.MAX_VALUE;
		for (Trecho t : rodovias) {
			for (int i = 0; i + 1 < t.xs().length; i++) {
				double ax = t.xs()[i];
				double az = t.zs()[i];
				double dx = t.xs()[i + 1] - ax;
				double dz = t.zs()[i + 1] - az;
				double n = dx * dx + dz * dz;
				double f = n < 1e-12 ? 0 : Math.max(0, Math.min(1, ((x - ax) * dx + (z - az) * dz) / n));
				melhor = Math.min(melhor, Math.hypot(x - ax - f * dx, z - az - f * dz));
			}
		}
		return melhor;
	}

	/**
	 * A RODOVIA DE TRÁS fica NA RODOVIA (a revisão da parte e, 10/10/2026: a VISTA tras recuava pelo rumo do encontro para o rasgo, que
	 * ficava de 1 a 59 graus fora dela, e a câmera "rodovia 0 tras 20 12" do roteiro, de 1 a 17 blocos fora do eixo, nas 40 quedas mais perto
	 * da origem deste mundo): o rumo é o da rodovia no encontro (rumoDaRodovia), e a câmera do roteiro fica a até a borda da rodovia
	 * (Via.RODOVIA.borda, 4,5) do eixo de uma rodovia de pé da cidade. A prova: o rumo de antes (do encontro para o ponto do rasgo que a câmera
	 * olha), pela mesma câmera, põe alguma fora.
	 */
	@Test
	void aRodoviaDeTrasFicaNaRodovia() {
		List<Long> agora = new ArrayList<>();
		List<Long> antes = new ArrayList<>();
		double borda = Povoados.Via.RODOVIA.borda;
		for (Achada a : quedas) {
			Lugar l = lugarOuNada("rodovia", a);
			if (l == null) {
				continue;
			}
			List<Trecho> dePe = rodoviasDePe(a);
			Camera c = IrNaQuedaDaMetropole.camera(l, "tras", 20, 12, IrNaQuedaDaMetropole.ABAIXO_DAS_NUVENS);
			double d = foraDoEixo(dePe, c.x(), c.z());
			agora.add(Math.round(d));
			assertTrue(d <= borda, "a câmera de trás da rodovia a " + d + " do eixo (" + a.queda() + ")");
			// a prova: o rumo de antes, do encontro para o ponto olhado
			double[] o = l.olhar();
			Lugar velho = new Lugar(l.x(), l.z(), l.base(), o, IrNaQuedaDaMetropole.direcao(l.x(), l.z(), o[0], o[2], l.rumo()), l.descricao());
			Camera cv = IrNaQuedaDaMetropole.camera(velho, "tras", 20, 12, IrNaQuedaDaMetropole.ABAIXO_DAS_NUVENS);
			antes.add(Math.round(foraDoEixo(dePe, cv.x(), cv.z())));
		}
		System.out.printf(Locale.ROOT, "[medida] a câmera \"rodovia 0 tras 20 12\" nas %d quedas: do eixo da rodovia %s (o rumo de antes, %s)%n", agora.size(),
				agora, antes);
		assertFalse(agora.isEmpty(), "nenhuma rodovia nas quedas");
		assertTrue(antes.stream().anyMatch(d -> d > borda), "o rumo de antes também ficava na rodovia: a prova não aconteceu " + antes);
	}

	/** As câmeras da queda dos roteiros m4a2h-*.txt, sem repetir: {cena, vista, dist, alt}. */
	static List<List<String>> camerasDosRoteiros() throws IOException {
		Set<List<String>> l = new java.util.LinkedHashSet<>();
		for (List<Passo> r : roteiros().values()) {
			for (Passo p : r) {
				String c = p.acao().equals("comando") ? semExecute(p.resto(0)) : "";
				if (c.startsWith("dd metropole queda ir")) {
					String[] t = c.split("\\s+");
					l.add(List.of(t[4], t[6], t[7], t[8]));
				}
			}
		}
		return new ArrayList<>(l);
	}

	/** O lote da planta com o bloco (x, y, z) sólido no desenho (os lotes um a um, pelo Rodovias.volume), ou null. */
	static Predio noBloco(Achada a, int x, int y, int z) {
		for (Predio p : a.planta().predios()) {
			if (x >= p.x0() && x <= p.x1() && z >= p.z0() && z <= p.z1()) {
				Volume v = mundo.volume(p, a.planta().explosoes());
				if (v.dentro(x - p.x0(), y - p.piso(), z - p.z0()) && v.em(x - p.x0(), y - p.piso(), z - p.z0()).solida()) {
					return p;
				}
			}
		}
		return null;
	}

	/** O lote da planta com um bloco sólido do desenho acima de (x, y, z) na coluna, com y no prédio (numa sala dele), ou null. */
	static Predio naSala(Achada a, int x, int y, int z) {
		for (Predio p : a.planta().predios()) {
			if (x >= p.x0() && x <= p.x1() && z >= p.z0() && z <= p.z1() && y >= p.piso()) {
				Volume v = mundo.volume(p, a.planta().explosoes());
				for (int ly = y - p.piso() + 1; ly < v.altura; ly++) {
					if (v.dentro(x - p.x0(), ly, z - p.z0()) && v.em(x - p.x0(), ly, z - p.z0()).solida()) {
						return p;
					}
				}
			}
		}
		return null;
	}

	/** O que ocupa o bloco do ponto (x, y, z), pela conta direto: o avião (as células do plano do mod Carros), um prédio ou o chão; null se nada. */
	static String ocupado(Achada a, Set<Long> aviao, double x, double y, double z) {
		int bx = (int) Math.floor(x);
		int by = (int) Math.floor(y);
		int bz = (int) Math.floor(z);
		if (aviao.contains(BlockPos.asLong(bx, by, bz))) {
			return "o avião";
		}
		Predio p = noBloco(a, bx, by, bz);
		if (p != null) {
			return p.tipo() + " de " + p.andares() + " andares";
		}
		Povoado m = a.planta().metropole();
		boolean comChao = Math.hypot(bx + 0.5 - m.x(), bz + 0.5 - m.z()) <= m.raio() - PlantaDaMetropole.BORDA_DO_CHAO;
		return comChao && by <= IrNaQuedaDaMetropole.chao(a.queda(), a.planta(), x, z) ? "o chão" : null;
	}

	/** As células do avião e dos carros jogados da queda (o plano do mod Carros). */
	static Set<Long> celulasDoAviao(Achada a) {
		QuedasNaMetropole.Plano pl = QuedasNaMetropole.daQueda(a.planta(), mundo);
		Set<Long> s = new HashSet<>();
		pl.avioes().secoes().forEach(x -> s.addAll(x.celulas()));
		pl.avioes().pecas().forEach(x -> s.addAll(x.celulas()));
		pl.jogados().forEach(x -> s.addAll(x.celulas()));
		return s;
	}

	/**
	 * A CÂMERA FICA FORA DOS PRÉDIOS (a revisão da parte e, 10/10/2026: medido pela produção nas 40 quedas mais perto da origem deste mundo,
	 * o olho de 15 das ~480 câmeras dos roteiros caía num bloco de prédio, e o pé de 24; a foto sai tomada pela textura e a rodada se perde):
	 * em cada queda, cada câmera dos roteiros m4a2h passa pelo livre (IrNaQuedaDaMetropole.Obstaculos), e o pé e o olho dela, conferidos pela
	 * conta direto (os lotes um a um, o Rodovias.volume, o chão, as células do avião), ficam no ar, e o olho fora das salas dos prédios
	 * (menos nas cenas de dentro de propósito: o rasgo e a silhueta); ela continua olhando o lugar e o chat diz a mudança. Com as dos
	 * roteiros, a grade de toda cena e toda vista a 45 com 15 de alto e a 60 com 5 (as de rua: as mais arriscadas da medida da revisão). A
	 * prova: a câmera de antes (a do camera, sem o livre) cai num bloco.
	 */
	@Test
	void aCameraNaoFicaDentroDosPredios() throws IOException {
		List<List<String>> doRoteiro = camerasDosRoteiros();
		List<List<String>> cameras = new ArrayList<>(doRoteiro);
		for (String cena : IrNaQuedaDaMetropole.CENAS) {
			for (String vista : IrNaQuedaDaMetropole.VISTAS) {
				cameras.add(List.of(cena, vista, "45", "15"));
				cameras.add(List.of(cena, vista, "60", "5"));
			}
		}
		int total = 0;
		int olhoNoBloco = 0;
		int olhoNoBlocoDoRoteiro = 0;
		int peNoBloco = 0;
		int naSala = 0;
		int andaram = 0;
		int subiram = 0;
		List<String> exemplos = new ArrayList<>();
		for (Achada a : quedas) {
			IrNaQuedaDaMetropole.Obstaculos o = IrNaQuedaDaMetropole.Obstaculos.de(mundo, a);
			Set<Long> aviao = celulasDoAviao(a);
			for (int ic = 0; ic < cameras.size(); ic++) {
				List<String> k = cameras.get(ic);
				String cena = k.get(0);
				String vista = k.get(1);
				Lugar l = lugarOuNada(cena, a);
				if (l == null) {
					continue;
				}
				Camera antes = IrNaQuedaDaMetropole.camera(l, vista, Integer.parseInt(k.get(2)), Integer.parseInt(k.get(3)),
						IrNaQuedaDaMetropole.ABAIXO_DAS_NUVENS);
				IrNaQuedaDaMetropole.Livre livre = IrNaQuedaDaMetropole.livre(antes, l, cena, vista, o);
				Camera c = livre.camera();
				String onde = String.join(" ", k) + " na queda " + a.queda();
				boolean deDentro = IrNaQuedaDaMetropole.DE_DENTRO.contains(cena);
				total++;
				String olho = ocupado(a, aviao, antes.x(), antes.y() + IrNaQuedaDaMetropole.OLHO, antes.z());
				olhoNoBloco += olho != null ? 1 : 0;
				olhoNoBlocoDoRoteiro += olho != null && ic < doRoteiro.size() ? 1 : 0;
				peNoBloco += ocupado(a, aviao, antes.x(), antes.y(), antes.z()) != null ? 1 : 0;
				naSala += !deDentro && naSala(a, (int) Math.floor(antes.x()), (int) Math.floor(antes.y() + IrNaQuedaDaMetropole.OLHO),
						(int) Math.floor(antes.z())) != null ? 1 : 0;
				if (olho != null && exemplos.size() < 4) {
					exemplos.add(String.format(Locale.ROOT, "%s: o olho em %s em (%.0f, %.0f, %.0f)", String.join(" ", k), olho, antes.x(),
							antes.y() + IrNaQuedaDaMetropole.OLHO, antes.z()));
				}
				// depois do livre: o pé e o olho no ar, fora das salas
				assertNull(ocupado(a, aviao, c.x(), c.y() + IrNaQuedaDaMetropole.OLHO, c.z()), "o olho dentro: " + onde + " " + livre.mudanca());
				assertNull(ocupado(a, aviao, c.x(), c.y(), c.z()), "o pé dentro: " + onde + " " + livre.mudanca());
				if (!deDentro) {
					assertNull(naSala(a, (int) Math.floor(c.x()), (int) Math.floor(c.y() + IrNaQuedaDaMetropole.OLHO), (int) Math.floor(c.z())),
							"o olho numa sala: " + onde + " " + livre.mudanca());
				}
				assertEquals(livre.mudanca() != null, c != antes, "a mudança e o chat: " + onde);
				if (livre.mudanca() != null) {
					andaram += c.y() == antes.y() ? 1 : 0;
					subiram += c.y() > antes.y() ? 1 : 0;
				}
				if (!vista.equals("cima")) {
					double[] f = Trens.frente(c.yaw());
					double dx = l.olhar()[0] - c.x();
					double dz = l.olhar()[2] - c.z();
					double n = Math.hypot(dx, dz);
					assertTrue(n < 1e-6 || (f[0] * dx + f[1] * dz) / n > 0.999, "a câmera livre não olha o lugar: " + onde);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a câmera fora dos prédios: %d câmeras (as %d dos roteiros e a grade, %d no todo) nas %d quedas; antes do "
				+ "livre, o olho num bloco em %d (%d das dos roteiros), o pé em %d, o olho numa sala em %d; o livre andou pela vista em %d e subiu em %d. "
				+ "Exemplos: %s%n", total, doRoteiro.size(), cameras.size(), quedas.size(), olhoNoBloco, olhoNoBlocoDoRoteiro, peNoBloco, naSala, andaram,
				subiram, exemplos);
		// a prova: sem o livre, a câmera dos roteiros cai num bloco
		assertTrue(olhoNoBloco > 0, "nenhuma câmera de antes com o olho num bloco: a prova não aconteceu");
	}

	/**
	 * A LINHA do olho até o ponto pela conta direto (ocupado, a cada quarto de bloco), sem as células do que a câmera olha ('doAlvo') e os
	 * últimos 'perto' blocos antes do ponto: o primeiro bloco que a corta, ou null.
	 */
	static String linha(Achada a, Set<Long> aviao, double ox, double oy, double oz, Lugar l, double perto) {
		double[] alvo = l.olhar();
		double dx = alvo[0] - ox;
		double dy = alvo[1] - oy;
		double dz = alvo[2] - oz;
		double n = Math.sqrt(dx * dx + dy * dy + dz * dz);
		// o avião tapa só na cena da cauda (o resto dele, sem as células dela); o prédio olhado não tapa
		Set<Long> tapa = l.doAlvo().isEmpty() ? Set.of() : aviao;
		for (double t = 0; t <= n - perto; t += 0.25) {
			double x = ox + dx * t / n;
			double y = oy + dy * t / n;
			double z = oz + dz * t / n;
			long k = BlockPos.asLong((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
			if (l.doAlvo().contains(k)) {
				continue;
			}
			Predio p = noBloco(a, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
			boolean doOlhado = p != null && l.doPredio() != null && p.x0() == l.doPredio().x0() && p.z0() == l.doPredio().z0();
			String o = ocupado(a, tapa, x, y, z);
			if (o != null && !doOlhado) {
				return String.format(Locale.ROOT, "%s em (%.1f, %.1f, %.1f), a %.0f do ponto", o, x, y, z, n - t);
			}
		}
		return null;
	}

	/**
	 * A CÂMERA COM A LINHA LIVRE (11/10/2026, a primeira rodada no jogo: livre de bloco, a câmera da cauda pela grade olhava as paredes dos
	 * prédios dos dois lados, e a da cidade A, o chão queimado com a cauda escondida atrás do muro): cada câmera dos roteiros e da grade
	 * (aCameraNaoFicaDentroDosPredios), depois do livre, fica fora dos blocos e com a linha do olho até o ponto olhado livre pela conta
	 * direto (linha), menos as que o chat diz "a linha continua cortada" (o ponto escondido de todo lugar da vista e de cima: contadas); a
	 * da CAUDA olha o meio das células do grupo da cauda (o ponto dentro da caixa delas) e vê a cauda. A prova: a câmera de antes (o
	 * livreDeAntes, só o bloco) deixa linhas cortadas.
	 */
	@Test
	void aCameraVeOLugar() throws IOException {
		List<List<String>> doRoteiro = camerasDosRoteiros();
		List<List<String>> cameras = new ArrayList<>(doRoteiro);
		for (String cena : IrNaQuedaDaMetropole.CENAS) {
			for (String vista : IrNaQuedaDaMetropole.VISTAS) {
				cameras.add(List.of(cena, vista, "45", "15"));
				cameras.add(List.of(cena, vista, "60", "5"));
			}
		}
		int total = 0;
		int cortadas = 0;
		int cortadasDoRoteiro = 0;
		int cortadasAntes = 0;
		int continua = 0;
		int caudas = 0;
		int caudasVistas = 0;
		int caudasAntes = 0;
		List<String> exemplos = new ArrayList<>();
		for (Achada a : quedas) {
			IrNaQuedaDaMetropole.Obstaculos o = IrNaQuedaDaMetropole.Obstaculos.de(mundo, a);
			Set<Long> aviao = celulasDoAviao(a);
			for (int ic = 0; ic < cameras.size(); ic++) {
				List<String> k = cameras.get(ic);
				String cena = k.get(0);
				String vista = k.get(1);
				Lugar l = lugarOuNada(cena, a);
				if (l == null) {
					continue;
				}
				double perto = l.doAlvo().isEmpty() ? IrNaQuedaDaMetropole.PERTO_DO_ALVO : IrNaQuedaDaMetropole.PERTO_DAS_CELULAS;
				Camera pedida = IrNaQuedaDaMetropole.camera(l, vista, Integer.parseInt(k.get(2)), Integer.parseInt(k.get(3)), IrNaQuedaDaMetropole.ABAIXO_DAS_NUVENS);
				IrNaQuedaDaMetropole.Livre livre = IrNaQuedaDaMetropole.livre(pedida, l, cena, vista, o);
				IrNaQuedaDaMetropole.Livre antes = IrNaQuedaDaMetropole.livre(pedida, l, cena, vista, o, false);
				Camera c = livre.camera();
				String onde = String.join(" ", k) + " na queda " + a.queda();
				total++;
				// fora dos blocos sempre
				assertNull(ocupado(a, aviao, c.x(), c.y() + IrNaQuedaDaMetropole.OLHO, c.z()), "o olho dentro: " + onde + " " + livre.mudanca());
				assertNull(ocupado(a, aviao, c.x(), c.y(), c.z()), "o pé dentro: " + onde + " " + livre.mudanca());
				String corte = linha(a, aviao, c.x(), c.y() + IrNaQuedaDaMetropole.OLHO, c.z(), l, perto);
				String corteAntes = linha(a, aviao, antes.camera().x(), antes.camera().y() + IrNaQuedaDaMetropole.OLHO, antes.camera().z(), l, perto);
				cortadasAntes += corteAntes != null ? 1 : 0;
				boolean disse = livre.mudanca() != null && livre.mudanca().contains("a linha continua cortada");
				continua += disse ? 1 : 0;
				if (corte != null) {
					cortadas++;
					cortadasDoRoteiro += ic < doRoteiro.size() ? 1 : 0;
					assertTrue(disse, "a linha cortada sem o chat dizer: " + onde + ", " + corte + " (" + livre.mudanca() + ")");
					if (exemplos.size() < 4) {
						exemplos.add(onde.split(" na queda ")[0] + ": " + corte);
					}
				}
				if (cena.equals("cauda")) {
					caudas++;
					double[] meio = l.olhar();
					assertTrue(l.doAlvo().contains(BlockPos.asLong((int) Math.floor(meio[0]), (int) Math.floor(meio[1]), (int) Math.floor(meio[2])))
							|| dentroDaCaixa(l.doAlvo(), meio), "a câmera da cauda não olha a cauda: " + onde);
					caudasVistas += corte == null ? 1 : 0;
					caudasAntes += corteAntes == null ? 1 : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a câmera vê o lugar: %d câmeras nas %d quedas; a linha cortada depois do livre em %d (%d das dos roteiros; o "
				+ "chat diz em %d); a da cauda vê a cauda em %d de %d (a de antes, %d); antes da linha (só o bloco), %d cortadas. Exemplos: %s%n", total,
				quedas.size(), cortadas, cortadasDoRoteiro, continua, caudasVistas, caudas, caudasAntes, cortadasAntes, exemplos);
		assertTrue(caudas > 0, "nenhuma câmera da cauda");
		assertEquals(0, cortadasDoRoteiro, "a linha cortada numa câmera dos roteiros");
		assertTrue(cortadas <= total / 100, "a linha cortada em " + cortadas + " de " + total + " câmeras");
		assertEquals(caudas, caudasVistas, "a câmera da cauda sem ver a cauda");
		// a prova: a câmera de antes deixa linhas cortadas (mais que a de agora)
		assertTrue(cortadasAntes > cortadas, "a prova da linha não pega: antes " + cortadasAntes + ", agora " + cortadas);
	}

	/** O ponto fica dentro da caixa das células? */
	static boolean dentroDaCaixa(Set<Long> celulas, double[] p) {
		double[] m = IrNaQuedaDaMetropole.meioDasCelulas(celulas);
		int[] a = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
		int[] b = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
		for (long k : celulas) {
			int[] v = {BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k)};
			for (int i = 0; i < 3; i++) {
				a[i] = Math.min(a[i], v[i]);
				b[i] = Math.max(b[i], v[i] + 1);
			}
		}
		return m.length == 3 && p[0] >= a[0] && p[0] <= b[0] && p[1] >= a[1] && p[1] <= b[1] && p[2] >= a[2] && p[2] <= b[2];
	}

	// ======================================================================================================= 3. os roteiros
	/** Os roteiros do M4A2h (m4a2h-*.txt), lidos pelo Roteiro. */
	static Map<String, List<Passo>> roteiros() throws IOException {
		Map<String, List<Passo>> r = new LinkedHashMap<>();
		try (Stream<Path> l = Files.list(Path.of("roteiros"))) {
			for (Path a : l.filter(p -> p.getFileName().toString().startsWith("m4a2h-")).sorted().toList()) {
				r.put(a.getFileName().toString(), Roteiro.ler(Files.readAllLines(a, StandardCharsets.UTF_8)));
			}
		}
		return r;
	}

	/** O texto do comando sem o "execute positioned X Y Z run" da frente (a posição de onde a busca conta). */
	static String semExecute(String comando) {
		String[] t = comando.split("\\s+");
		if (t.length > 6 && t[0].equals("execute") && t[1].equals("positioned") && t[5].equals("run")) {
			return String.join(" ", Arrays.copyOfRange(t, 6, t.length));
		}
		return comando;
	}

	/** O erro de um comando da queda na metrópole (o ir, o contar, as quedas), pelos limites e pelas listas do comando; null se serve. */
	static String erroDoComando(String comando) {
		String[] t = semExecute(comando).split("\\s+");
		try {
			if (t.length >= 4 && t[0].equals("dd") && t[1].equals("metropole") && t[2].equals("queda") && t[3].equals("ir")) {
				if (t.length < 9 || t.length > 11) {
					return "o ir pede de 5 a 7 argumentos";
				}
				int indice = Integer.parseInt(t[5]);
				int dist = Integer.parseInt(t[7]);
				int alt = Integer.parseInt(t[8]);
				if (indice < 0 || indice > IrNaQuedaDaMetropole.INDICE_MAXIMO || dist < 0 || dist > IrNaQuedaDaMetropole.DIST_MAXIMA
						|| alt < IrNaQuedaDaMetropole.ALT_MINIMA || alt > IrNaQuedaDaMetropole.ALT_MAXIMA) {
					return "um número fora do limite";
				}
				return IrNaQuedaDaMetropole.erroDosArgumentos(t[4], t[6], t.length > 9 ? t[9] : IrNaQuedaDaMetropole.QUALQUER,
						t.length > 10 ? t[10] : IrNaQuedaDaMetropole.QUALQUER);
			}
			if (t.length >= 4 && t[0].equals("dd") && t[1].equals("metropole") && t[2].equals("queda") && t[3].equals("contar")) {
				int raio = Integer.parseInt(t[4]);
				return t.length == 6 && raio >= IrNaQuedaDaMetropole.RAIO_MINIMO && raio <= IrNaQuedaDaMetropole.CONTAR_ATE ? null : "o contar errado";
			}
			if (t.length >= 3 && t[0].equals("dd") && t[1].equals("metropole") && t[2].equals("quedas")) {
				int raio = Integer.parseInt(t[3]);
				return (t.length == 5 || t.length == 6 && t[5].equals("caminho")) && raio >= IrNaQuedaDaMetropole.RAIO_MINIMO
						&& raio <= IrNaQuedaDaMetropole.RAIO_MAXIMO ? null : "as quedas erradas";
			}
		} catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
			return "número inválido: " + e.getMessage();
		}
		return null;
	}

	@Test
	void osComandosDosRoteirosExistem() throws IOException {
		Map<String, List<Passo>> roteiros = roteiros();
		assertTrue(roteiros.size() >= 3, "faltam os roteiros do M4A2h: " + roteiros.keySet());
		int irs = 0;
		for (Map.Entry<String, List<Passo>> r : roteiros.entrySet()) {
			for (Passo p : r.getValue()) {
				if (!p.acao().equals("comando")) {
					continue;
				}
				String c = p.resto(0);
				assertNull(erroDoComando(c), r.getKey() + ", linha " + p.linha() + ": " + c + " (" + erroDoComando(c) + ")");
				irs += semExecute(c).startsWith("dd metropole queda ir") ? 1 : 0;
			}
		}
		assertTrue(irs >= 20, "poucas câmeras da queda nos roteiros: " + irs);
		// a prova: a cena, a vista, o jeito e a família que não existem, e o número fora do limite, reprovam
		assertNotNull(erroDoComando("dd metropole queda ir nariz 0 cima 0 100"));
		assertNotNull(erroDoComando("dd metropole queda ir principal 0 de_lado 0 100"));
		assertNotNull(erroDoComando("dd metropole queda ir principal 0 cima 0 100 voando"));
		assertNotNull(erroDoComando("dd metropole queda ir principal 0 cima 0 100 grade jato_gigante"));
		assertNotNull(erroDoComando("dd metropole queda ir principal 0 cima 0 500"));
		assertNotNull(erroDoComando("execute positioned 0 90 0 run dd metropole queda contar 64000 x"));
		assertNull(erroDoComando("execute positioned 0 90 0 run dd metropole queda ir entrada 1 tras 250 60 mergulho turboelice_regional"));
	}

	// ============================================================================================================ 4. o tempo
	/**
	 * Os LUGARES LONGE de um roteiro: cada câmera da queda que pode levar a outra cidade (a primeira; a de índice diferente de 0; a com o
	 * jeito ou a família diferentes da anterior; a com o "execute positioned", que conta a ordem de outro lugar). A de índice 0 depois de uma
	 * câmera da mesma busca é a mesma queda (a mais perto da câmera é a dela).
	 */
	static int lugaresLonge(List<Passo> passos) {
		int n = 0;
		String antes = null;
		for (Passo p : passos) {
			if (!p.acao().equals("comando")) {
				continue;
			}
			String c = p.resto(0);
			String sem = semExecute(c);
			if (!sem.startsWith("dd metropole queda ir")) {
				continue;
			}
			String[] t = sem.split("\\s+");
			String filtro = (t.length > 9 ? t[9] : IrNaQuedaDaMetropole.QUALQUER) + " " + (t.length > 10 ? t[10] : IrNaQuedaDaMetropole.QUALQUER);
			if (antes == null || !t[5].equals("0") || !filtro.equals(antes) || !c.equals(sem)) {
				n++;
			}
			antes = filtro;
		}
		return n;
	}

	/** As esperas do roteiro, em segundos (20 ticks = 1 s). */
	static double esperas(List<Passo> passos) {
		double s = 0;
		for (Passo p : passos) {
			s += p.acao().equals("esperar") ? p.inteiro(0) / 20.0 : 0;
		}
		return s;
	}

	@Test
	void cadaRoteiroCabeNoTempo() throws IOException {
		assertTrue(ORCAMENTO_DAS_ESPERAS_S * 1000 < Roteiro.TEMPO_MAXIMO_MS, "o orçamento das esperas passa do limite do executor");
		StringBuilder t = new StringBuilder();
		for (Map.Entry<String, List<Passo>> r : roteiros().entrySet()) {
			double s = esperas(r.getValue());
			int longe = lugaresLonge(r.getValue());
			t.append(String.format(Locale.ROOT, "%s: %.1f min de esperas, %d lugares longe; ", r.getKey(), s / 60, longe));
			assertTrue(s <= ORCAMENTO_DAS_ESPERAS_S, r.getKey() + ": " + s + " s de esperas (o orçamento, " + ORCAMENTO_DAS_ESPERAS_S + ")");
			assertTrue(longe >= 1 && longe <= LUGARES_LONGE, r.getKey() + ": " + longe + " lugares longe (no máximo " + LUGARES_LONGE + ")");
		}
		System.out.printf(Locale.ROOT, "[medida] os roteiros do M4A2h: %s%n", t);
		// a prova: o roteiro com um terceiro lugar (a mesma câmera com outro jeito) passa do limite
		List<String> tres = List.of("mundo t 1", "comando dd metropole queda ir principal 0 cima 0 100 grade",
				"comando dd metropole queda ir principal 0 diagonal 40 10 grade", "comando dd metropole queda ir principal 0 cima 0 100 avenida",
				"comando dd metropole queda ir principal 0 cima 0 100 mergulho", "esperar 20");
		assertEquals(3, lugaresLonge(Roteiro.ler(tres)));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("esperar muito")));
	}

	// ========================================================================================================== 5. a contagem
	/** As chaves que o doc 05 promete em cada cidade do queda_na_metropole.json (os caminhos "a.b"). */
	static final List<String> CHAVES_DA_CIDADE = List.of("centro", "raio", "metro", "aeroporto", "caminho.familia", "caminho.jeito",
			"caminho.rumo_do_voo_graus", "caminho.descida_graus", "caminho.D", "caminho.T", "caminho.E", "caminho.S", "predios.por_tipo",
			"predios.por_classe", "mobiliario_forcado.objetos", "mobiliario_forcado.postes", "carros.tirados", "carros.jogados", "aviao.secoes",
			"aviao.pecas", "aviao.miudos", "aviao.recusas", "custo.medidas_do_chao_cru", "custo.ms_do_plano");

	/** As chaves que faltam no mapa. */
	@SuppressWarnings("unchecked")
	static List<String> faltam(Map<String, Object> m, List<String> chaves) {
		List<String> f = new ArrayList<>();
		for (String c : chaves) {
			Object o = m;
			for (String parte : c.split("\\.")) {
				o = o instanceof Map<?, ?> mapa ? ((Map<String, Object>) mapa).get(parte) : null;
			}
			if (o == null) {
				f.add(c);
			}
		}
		return f;
	}

	@Test
	@SuppressWarnings("unchecked")
	void aContagemDizOQueODocPromete() {
		BlockPos centro = BlockPos.ZERO;
		for (Achada a : quedas.subList(0, 3)) {
			Map<String, Object> c = IrNaQuedaDaMetropole.cidade(mundo, a.planta(), a.queda(), centro);
			assertEquals(List.of(), faltam(c, CHAVES_DA_CIDADE), "a cidade " + a.queda());
			Map<String, Object> carros = (Map<String, Object>) c.get("carros");
			int tirados = (int) carros.get("tirados");
			int varridos = (int) carros.get("varridos");
			int jogados = (int) carros.get("jogados");
			assertTrue(jogados <= varridos && varridos <= tirados, "os carros não batem: " + carros);
			Map<String, Integer> classes = (Map<String, Integer>) ((Map<String, Object>) c.get("predios")).get("por_classe");
			assertEquals(a.queda().cortes().size(), classes.values().stream().mapToInt(Integer::intValue).sum(), "os prédios por classe");
			Map<String, Object> postes = (Map<String, Object>) ((Map<String, Object>) c.get("mobiliario_forcado")).get("postes");
			assertTrue((int) postes.get("nao_nascem") <= (int) postes.get("na_extensao"), "os postes: " + postes);
		}
		// a contagem inteira sem o mundo (o "no_mundo" fica de fora): as quedas a até o raio
		Achada a = quedas.get(0);
		Povoado m = a.planta().metropole();
		Map<String, Object> json = IrNaQuedaDaMetropole.contagem(null, mundo, new BlockPos(m.x(), 64, m.z()), 200);
		assertEquals(List.of(), faltam(json, List.of("centro", "raio", "chave_todas", "total.quedas", "total.sorteadas_sem_lugar", "lista")));
		assertTrue((int) ((Map<String, Object>) json.get("total")).get("quedas") >= 1, "a contagem não achou a queda do centro: " + json.get("total"));
		assertEquals(Boolean.TRUE, json.get("chave_todas"));
		// a prova: o JSON sem os carros reprova
		Map<String, Object> sem = new LinkedHashMap<>(IrNaQuedaDaMetropole.cidade(mundo, a.planta(), a.queda(), centro));
		sem.remove("carros");
		assertEquals(List.of("carros.tirados", "carros.jogados"), faltam(sem, CHAVES_DA_CIDADE));
	}

	// ============================================================================================ 6. o no_mundo (as contas dele)
	/**
	 * O mundo de um lote igual à conta: o desenho dele (o Rodovias.volume, com o corte) do piso para cima, o chão firme abaixo do piso; com os
	 * blocos 'tirados' e os 'postos' (as chaves do BlockPos) mudados.
	 */
	static IrNaQuedaDaMetropole.Firme mundoDoLote(Predio p, Volume v, Set<Long> tirados, Set<Long> postos) {
		return (x, y, z) -> {
			long k = BlockPos.asLong(x, y, z);
			if (postos.contains(k)) {
				return true;
			}
			if (tirados.contains(k)) {
				return false;
			}
			return y < p.piso() || v.dentro(x - p.x0(), y - p.piso(), z - p.z0()) && v.em(x - p.x0(), y - p.piso(), z - p.z0()).solida();
		};
	}

	/** Os prédios golpeados das quedas (B a E e a parada), sem repetir. */
	static List<Predio> golpeados(List<Achada> l) {
		List<Predio> g = new ArrayList<>();
		for (Achada a : l) {
			for (Corte co : a.queda().cortes()) {
				if (co.classe().golpe() && !g.contains(co.predio())) {
					g.add(co.predio());
				}
			}
		}
		return g;
	}

	/** O desenho do prédio golpeado (a planta da queda dele). */
	static Volume volume(Predio p) {
		for (Achada a : quedas) {
			if (a.queda().cortes().stream().anyMatch(co -> co.predio() == p)) {
				return mundo.volume(p, a.planta().explosoes());
			}
		}
		throw new IllegalArgumentException("o prédio não é de nenhuma queda");
	}

	/**
	 * OS PRÉDIOS GOLPEADOS NO MUNDO (a revisão da parte e, 10/10/2026; a crítica, 15: "as lâminas e os pedaços pendurados achados no mundo"):
	 * num mundo igual à conta, a conferirLote do no_mundo não acha soltos, lâminas além da conta nem pendurados em nenhum prédio golpeado das
	 * quedas. A prova, pela mesma conta, em mundos estragados: o térreo tirado de meio prédio (a laje do primeiro andar em balanço, ainda
	 * presa pela outra metade: o "soltos" sozinho não a acha), o prédio alto reduzido a uma lâmina de 2 colunas de largura (o arrasado que
	 * deixa a fatia de pé) e um bloco voando acima do prédio.
	 */
	@Test
	void osPrediosGolpeadosNoMundoBatemComAConta() {
		List<Predio> golpeados = golpeados(quedas.subList(0, 4));
		int finas = 0;
		for (Predio p : golpeados) {
			Volume v = volume(p);
			IrNaQuedaDaMetropole.Lote l = IrNaQuedaDaMetropole.conferirLote(p, v, mundoDoLote(p, v, Set.of(), Set.of()), 320);
			assertEquals(List.of(), l.soltos().stream().map(Arrays::toString).toList(), "os soltos no mundo igual à conta: " + p);
			assertEquals(List.of(), l.laminas().stream().map(Arrays::toString).toList(), "as lâminas no mundo igual à conta: " + p);
			assertEquals(List.of(), l.pendurados().stream().map(Arrays::toString).toList(), "os pendurados no mundo igual à conta: " + p);
			finas += l.finas();
		}
		// as provas, num prédio golpeado largo e alto, de pé (a laje do primeiro andar em mais da metade da metade de oeste; o desenho a mais
		// de 24 de alto)
		Predio p = golpeados.stream().filter(IrNaQuedaDaMetropoleTest::largoEAlto).findFirst().orElseThrow();
		Volume v = volume(p);
		int w = p.x1() - p.x0() + 1;
		int d = p.z1() - p.z0() + 1;
		// 1. o térreo de meio prédio tirado: a laje de cima em balanço
		Set<Long> terreo = new HashSet<>();
		for (int x = 0; x < w / 2; x++) {
			for (int z = 0; z < d; z++) {
				for (int y = 1; y < Predio.ALTURA_DO_ANDAR; y++) {
					terreo.add(BlockPos.asLong(p.x0() + x, p.piso() + y, p.z0() + z));
				}
			}
		}
		IrNaQuedaDaMetropole.Lote semTerreo = IrNaQuedaDaMetropole.conferirLote(p, v, mundoDoLote(p, v, terreo, Set.of()), 320);
		assertFalse(semTerreo.pendurados().isEmpty(), "a laje em balanço sem o térreo de meio prédio: " + p);
		// 2. a lâmina: só 2 colunas de pé, pela coluna mais alta do desenho
		int[] alto = IrNaQuedaDaMetropole.altos(estrutura(v, w, d), pecas(v, w, d), w, v.altura, d);
		int maisAlta = 0;
		for (int i = 0; i < alto.length; i++) {
			maisAlta = alto[i] > alto[maisAlta] ? i : maisAlta;
		}
		int lx = Math.min(maisAlta % w, w - 2);
		Set<Long> fatia = new HashSet<>();
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				for (int y = 1; y < v.altura && (x < lx || x > lx + 1); y++) {
					fatia.add(BlockPos.asLong(p.x0() + x, p.piso() + y, p.z0() + z));
				}
			}
		}
		IrNaQuedaDaMetropole.Lote lamina = IrNaQuedaDaMetropole.conferirLote(p, v, mundoDoLote(p, v, fatia, Set.of()), 320);
		assertFalse(lamina.laminas().isEmpty(), "a lâmina de 2 colunas de " + alto[maisAlta] + " de alto: " + p);
		// 3. um bloco voando acima do prédio
		Set<Long> voando = Set.of(BlockPos.asLong(p.x0(), p.piso() + v.altura + 8, p.z0()));
		assertEquals(1, IrNaQuedaDaMetropole.conferirLote(p, v, mundoDoLote(p, v, Set.of(), voando), 320).soltos().size(), "o bloco voando: " + p);
		System.out.printf(Locale.ROOT, "[medida] os prédios golpeados no mundo igual à conta: %d prédios das 4 primeiras quedas, nenhum solto, lâmina ou "
				+ "pendurado (as colunas finas do desenho: %d); as provas no %s de %d andares: o térreo de meio prédio tirado, %d pendurados; a lâmina "
				+ "de 2 colunas, %d colunas; o bloco voando, 1 solto%n", golpeados.size(), finas, p.tipo(), p.andares(), semTerreo.pendurados().size(),
				lamina.laminas().size());
	}

	/** O prédio das provas: largo (14 × 14), com a laje do primeiro andar em mais da metade da metade de oeste e mais de 24 de alto. */
	static boolean largoEAlto(Predio p) {
		int w = p.x1() - p.x0() + 1;
		int d = p.z1() - p.z0() + 1;
		if (w < 14 || d < 14) {
			return false;
		}
		Volume v = volume(p);
		int laje = 0;
		for (int x = 0; x < w / 2; x++) {
			for (int z = 0; z < d; z++) {
				laje += v.dentro(x, Predio.ALTURA_DO_ANDAR, z) && v.em(x, Predio.ALTURA_DO_ANDAR, z).solida() ? 1 : 0;
			}
		}
		int[] alto = IrNaQuedaDaMetropole.altos(estrutura(v, w, d), pecas(v, w, d), w, v.altura, d);
		return laje > w / 2 * d / 2 && Arrays.stream(alto).max().orElse(0) > 24;
	}

	/** A estrutura do desenho (sólida, sem o vidro), no índice da conferirLote. */
	static boolean[] estrutura(Volume v, int w, int d) {
		boolean[] e = new boolean[w * v.altura * d];
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					Peca pc = v.dentro(x, y, z) ? v.em(x, y, z) : Peca.NADA;
					e[(y * d + z) * w + x] = pc.solida() && !IrNaQuedaDaMetropole.vidro(pc);
				}
			}
		}
		return e;
	}

	static Peca[] pecas(Volume v, int w, int d) {
		Peca[] p = new Peca[w * v.altura * d];
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					p[(y * d + z) * w + x] = v.dentro(x, y, z) ? v.em(x, y, z) : Peca.NADA;
				}
			}
		}
		return p;
	}

	/**
	 * OS APOIOS DO AVIÃO (a revisão da parte e; a crítica, 15: "os pisos onde as peças se apoiam"): a conta do no_mundo acha o vão debaixo de
	 * um grupo de seções do plano do mod Carros: no chão logo abaixo da face de baixo dele, nenhum vão; a prova, o chão 2 blocos mais baixo
	 * (a peça pairando: o vão dela) e o chão só debaixo de metade da face de baixo (a seção pendurada sobre um piso cortado: ela ainda
	 * encosta, e só as colunas penduradas da face a acham). Medido: as peças de 3 quedas no chão da conta (o desenho dos prédios e o chão da
	 * planta; a rua de meia laje, o greide e a mobília não entram, então não é o esperado do jogo: os grupos de seções encostam todos, e as
	 * peças pequenas da rua ficam a 1).
	 */
	@Test
	@SuppressWarnings("unchecked")
	void osApoiosDoAviaoAchamOVao() {
		Achada a = quedas.get(0);
		List<IrNaQuedaDaMetropole.Apoiada> pecas = IrNaQuedaDaMetropole.apoiadas(QuedasNaMetropole.daQueda(a.planta(), mundo));
		IrNaQuedaDaMetropole.Apoiada s = pecas.stream().filter(p -> !p.papel().equals("peca") && !p.papel().equals("jogado")).findFirst().orElseThrow();
		int baixo = s.celulas().stream().mapToInt(BlockPos::getY).min().orElseThrow();
		List<Integer> xs = s.celulas().stream().filter(k -> BlockPos.getY(k) == baixo).map(BlockPos::getX).sorted().toList();
		int meioX = xs.get(xs.size() / 2);
		Map<String, Object> noChao = IrNaQuedaDaMetropole.apoiosPelasCelulas((x, y, z) -> y < baixo, List.of(s), p -> true);
		assertEquals(0, noChao.get("pecas_com_vao"), "a seção no chão: " + noChao);
		assertEquals(0, noChao.get("colunas_da_face_com_vao"), "a seção no chão: " + noChao);
		assertEquals(0, noChao.get("colunas_da_face_penduradas"), "a seção no chão: " + noChao);
		// a prova: a peça pairando 2 acima do chão
		Map<String, Object> pairando = IrNaQuedaDaMetropole.apoiosPelasCelulas((x, y, z) -> y < baixo - 2, List.of(s), p -> true);
		assertEquals(1, pairando.get("pecas_com_vao"), "a seção pairando: " + pairando);
		assertEquals(2, pairando.get("maior_vao"));
		assertEquals(pairando.get("colunas_da_face"), pairando.get("colunas_da_face_penduradas"));
		// a prova: o piso só debaixo de metade da face (cortado)
		Map<String, Object> pendurada = IrNaQuedaDaMetropole.apoiosPelasCelulas((x, y, z) -> y < baixo && x <= meioX, List.of(s), p -> true);
		assertEquals(0, pendurada.get("pecas_com_vao"), "a seção pendurada ainda encosta: " + pendurada);
		assertTrue((int) pendurada.get("colunas_da_face_penduradas") > 0, "a seção pendurada sobre o piso cortado: " + pendurada);
		assertFalse(((List<Object>) pendurada.get("exemplos")).isEmpty());
		// fora do carregado não conta
		assertEquals(1, IrNaQuedaDaMetropole.apoiosPelasCelulas((x, y, z) -> false, List.of(s), p -> false).get("pecas_fora_do_carregado"));
		// medido: as peças de 3 quedas no chão da conta
		StringBuilder t = new StringBuilder();
		for (Achada q : quedas.subList(0, 3)) {
			IrNaQuedaDaMetropole.Obstaculos o = IrNaQuedaDaMetropole.Obstaculos.de(mundo, q);
			List<IrNaQuedaDaMetropole.Apoiada> l = IrNaQuedaDaMetropole.apoiadas(QuedasNaMetropole.daQueda(q.planta(), mundo));
			Map<String, Object> m = IrNaQuedaDaMetropole.apoiosPelasCelulas(o.firmeDaConta(), l, p -> true);
			Map<String, Object> grupos = IrNaQuedaDaMetropole.apoiosPelasCelulas(o.firmeDaConta(), l.stream().filter(p -> !p.papel().equals("peca")
					&& !p.papel().equals("jogado")).toList(), p -> true);
			t.append(String.format(Locale.ROOT, "%s de %s peças com vão (o maior %s; dos %s grupos de seções, %s), %s de %s colunas da face com vão e %s "
					+ "penduradas; ", m.get("pecas_com_vao"), m.get("pecas_conferidas"), m.get("maior_vao"), grupos.get("pecas_conferidas"),
					grupos.get("pecas_com_vao"), m.get("colunas_da_face_com_vao"), m.get("colunas_da_face"), m.get("colunas_da_face_penduradas")));
		}
		System.out.printf(Locale.ROOT, "[medida] os apoios do avião no chão da conta (3 quedas): %s%n", t);
	}

	// ============================================================================== 7. o no_mundo depois da primeira rodada no jogo
	/** O y do bloco mais alto que as faixas da coluna da obra escrevem (o mundo que ela deixa: nem o limpar, nem o encher, nem o queimar). */
	static int escrito(ObrasDaQueda.Coluna c) {
		int alto = Integer.MIN_VALUE;
		for (ObrasDaQueda.Faixa f : c.faixas()) {
			if (f.material() != ObrasDaQueda.Material.LIMPAR_ACIMA && f.material() != ObrasDaQueda.Material.ENCHER
					&& f.material() != ObrasDaQueda.Material.QUEIMAR) {
				alto = Math.max(alto, Math.max(f.y0(), f.y1()));
			}
		}
		return alto;
	}

	/**
	 * O NÚCLEO E OS MONTES PELO ALTO DA OBRA (11/10/2026, a primeira rodada no jogo: o núcleo 1 acima da conta em 7 das 1.019 colunas da
	 * queda pela avenida e 3 das 1.628 da pela grade, todas na laje solta da beira, que a própria obra põe em cima do topo): no mundo que a
	 * obra escreve (o bloco mais alto das faixas dela), a conta do no_mundo (topos) não acha nenhuma coluna diferente. A prova: a conta de
	 * antes (o topo do plano) acha as colunas da laje solta, uma a uma.
	 */
	@Test
	void oNucleoEOsMontesPeloAltoDaObra() {
		IrNaQuedaDaMetropole.Topos agora = new IrNaQuedaDaMetropole.Topos();
		IrNaQuedaDaMetropole.Topos antes = new IrNaQuedaDaMetropole.Topos();
		int lajes = 0;
		for (Achada a : quedas.subList(0, 5)) {
			Plano q = a.queda();
			PlantaDaMetropole planta = a.planta();
			for (long k : q.chunks()) {
				ObrasDaQueda.Obras o = ObrasDaQueda.doChunk(q, planta, mundo.greide(), mundo.desgaste(), mundo.povoados(), p -> mundo.volume(p, planta.explosoes()),
						(int) (k >> 32) * 16, (int) k * 16, Set.of());
				Map<Long, Integer> escrito = new HashMap<>();
				for (ObrasDaQueda.Coluna c : o.colunas()) {
					escrito.put(IrNaQuedaDaMetropole.chave(c.x(), c.z()), escrito(c));
					lajes += c.tipo() == ObrasDaQueda.Tipo.NUCLEO && q.lajeSolta(c.x(), c.z()) ? 1 : 0;
				}
				IrNaQuedaDaMetropole.TopoDoMundo m = (x, z) -> escrito.get(IrNaQuedaDaMetropole.chave(x, z));
				IrNaQuedaDaMetropole.topos(o, Set.of(), m, true, agora);
				IrNaQuedaDaMetropole.topos(o, Set.of(), m, false, antes);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o núcleo e os montes pelo alto da obra (5 quedas): o núcleo %d de %d colunas diferentes, os montes %d de %d; a "
				+ "prova (pelo topo do plano): o núcleo %d diferentes, as lajes soltas %d%n", agora.nucleo()[1], agora.nucleo()[0], agora.montes()[1],
				agora.montes()[0], antes.nucleo()[1], lajes);
		assertTrue(agora.nucleo()[0] > 1000 && agora.montes()[0] > 100, "pouca obra: " + Arrays.toString(agora.nucleo()) + Arrays.toString(agora.montes()));
		assertEquals(0, agora.nucleo()[1] + agora.montes()[1], "o no_mundo acha o mundo da obra diferente da conta: " + agora.exemplos());
		assertTrue(lajes > 0, "nenhuma laje solta nas 5 quedas");
		assertEquals(lajes, antes.nucleo()[1], "a prova: pelo topo do plano, as colunas da laje solta");
	}

	/**
	 * OS FLUIDOS PELA PEGADA DA QUEDA (11/10/2026, a primeira rodada no jogo: os 132 blocos de lava da cidade A e os 13 a 106 das outras
	 * eram das cavernas, dos lagos de lava e das fontes do terreno, de 6 a 30 blocos abaixo da rua, lidos no mundo salvo; nenhum na queda):
	 * a pegada tem o núcleo, os montes, o chão queimado, os lotes golpeados e as células do avião, e separa o fluido da queda (no ar do
	 * sulco, encostado de lado no sulco) do natural (7 abaixo do piso do núcleo, longe dela). A prova: a regra de antes (a caixa inteira)
	 * conta os naturais como da queda.
	 */
	@Test
	void osFluidosPelaPegada() {
		StringBuilder t = new StringBuilder();
		for (Achada a : quedas.subList(0, 4)) {
			QuedasNaMetropole.Plano pl = QuedasNaMetropole.daQueda(a.planta(), mundo);
			Map<Long, Integer> peg = IrNaQuedaDaMetropole.pegada(mundo, a.planta(), a.queda(), pl);
			int lotes = 0;
			for (Corte co : a.queda().cortes()) {
				lotes += co.classe().golpe() ? 1 : 0;
			}
			t.append(String.format(Locale.ROOT, "%d colunas (%d lotes golpeados, %d células do avião); ", peg.size(), lotes, celulasDoAviao(a).size()));
			// toda célula do avião e todo lote golpeado ficam na pegada
			for (long k : celulasDoAviao(a)) {
				Integer piso = peg.get(IrNaQuedaDaMetropole.chave(BlockPos.getX(k), BlockPos.getZ(k)));
				assertTrue(piso != null && piso < BlockPos.getY(k), "a célula do avião fora da pegada: " + BlockPos.of(k));
			}
		}
		// os quatro fluidos de uma queda: na coluna da beira da pegada acima do piso dela (no ar que a queda abriu), 7 abaixo do piso,
		// encostado de lado nela (na vizinha de fora) e longe (no chão do meio da cidade)
		Achada a = quedas.get(0);
		Plano q = a.queda();
		Map<Long, Integer> peg = IrNaQuedaDaMetropole.pegada(mundo, a.planta(), q, QuedasNaMetropole.daQueda(a.planta(), mundo));
		long beira = Long.MAX_VALUE;
		int[] fora = null;
		for (long k : new java.util.TreeSet<>(peg.keySet())) {
			int x = (int) (k >> 32);
			int z = (int) k;
			for (int[] v : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
				if (fora == null && !peg.containsKey(IrNaQuedaDaMetropole.chave(x + v[0], z + v[1]))) {
					fora = new int[] {x + v[0], z + v[1]};
					beira = k;
				}
			}
		}
		assertTrue(fora != null, "nenhuma coluna na beira da pegada");
		int bx = (int) (beira >> 32);
		int bz = (int) beira;
		int piso = peg.get(beira);
		Povoado m = a.planta().metropole();
		int lx = m.x();
		int lz = m.z();
		for (int d = 0; d < m.raio() && (peg.containsKey(IrNaQuedaDaMetropole.chave(lx, lz)) || perto(peg, lx, lz)); d += 7) {
			lx = m.x() + d;
		}
		List<int[]> blocos = List.of(new int[] {bx, piso + 2, bz}, new int[] {bx, piso - 7, bz}, new int[] {fora[0], piso + 2, fora[1]},
				new int[] {lx, a.planta().chaoDaPlanta(lx, lz), lz});
		List<String> ids = List.of("minecraft:lava", "minecraft:lava", "minecraft:flowing_lava", "minecraft:lava");
		IrNaQuedaDaMetropole.Fluidos f = IrNaQuedaDaMetropole.fluidos(peg, blocos, ids, true);
		IrNaQuedaDaMetropole.Fluidos antes = IrNaQuedaDaMetropole.fluidos(peg, blocos, ids, false);
		System.out.printf(Locale.ROOT, "[medida] a pegada da queda: %s os fluidos de prova: na queda %s, naturais %s (%d debaixo da pegada, o mais raso a %d); a "
				+ "regra de antes (a caixa): na queda %s%n", t, f.naQueda(), f.naturais(), f.debaixo(), f.maisRasa(), antes.naQueda());
		assertEquals(Map.of("minecraft:lava", 1, "minecraft:flowing_lava", 1), f.naQueda(), "os fluidos na queda");
		assertEquals(Map.of("minecraft:lava", 2), f.naturais(), "os fluidos naturais");
		assertEquals(1, f.debaixo());
		assertEquals(7, f.maisRasa());
		// a prova: a caixa inteira conta os naturais
		assertEquals(4, antes.naQueda().values().stream().mapToInt(Integer::intValue).sum(), "a prova da pegada");
	}

	/** Alguma das 4 vizinhas da coluna está na pegada? */
	static boolean perto(Map<Long, Integer> peg, int x, int z) {
		for (int[] v : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
			if (peg.containsKey(IrNaQuedaDaMetropole.chave(x + v[0], z + v[1]))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A superfície pela conta (o mundo que a queda deixa, sem ler nada do jogo): no NÚCLEO, o topo da obra (com a laje solta, meio bloco
	 * acima); no LOTE, o topo do bloco sólido mais alto do desenho do prédio (o Rodovias.volume, com o corte) a até o ponto; fora, o chão da
	 * cena do mod Carros (a rua pela regra da Estrada).
	 */
	static IrNaQuedaDaMetropole.Superficie superficieDaConta(Achada a) {
		Plano q = a.queda();
		DoubleBinaryOperator rua = QuedasNaMetropole.chaoDaCena(a.planta(), mundo);
		return (x, y, z) -> {
			if (q.nucleo(x, z)) {
				return q.topo(x, z) + (q.lajeSolta(x, z) ? 1.5 : 1);
			}
			for (Predio p : a.planta().predios()) {
				if (p.contem(x, z) && p.tipo() != Predio.Tipo.ROTATORIA) {
					Volume v = mundo.volume(p, a.planta().explosoes());
					for (int ly = v.altura - 1; ly >= 0; ly--) {
						if (v.em(x - p.x0(), ly, z - p.z0()).solida() && p.piso() + ly + 1 <= y + 1e-6) {
							return p.piso() + ly + 1;
						}
					}
					return Double.NaN;
				}
			}
			return rua.applyAsDouble(x + 0.5, z + 0.5);
		};
	}

	/**
	 * OS APOIOS PELO DESENHO (11/10/2026, a primeira rodada no jogo: 1 ou 2 peças por queda com a célula de baixo 1 acima do chão, e as
	 * colunas da face de baixo penduradas pelas células): na superfície da conta (superficieDaConta), nenhum grupo de seções, peça ou carro
	 * jogado com vão pelo desenho, nem coluna da face de baixo além do contrato das cenas; pelas células, na mesma conta (o bloco firme até a
	 * superfície, a laje de meio bloco inteira), a medida (com a peça apoiada do mod Carros, nenhuma peça só encostada pela beira numa coluna
	 * sem célula). As provas: o chão 1 abaixo debaixo de uma peça (o vão dela) e 2 abaixo numa coluna da face de baixo de um grupo
	 * (pendurada).
	 */
	@Test
	@SuppressWarnings("unchecked")
	void osApoiosPeloDesenho() {
		int conferidas = 0;
		int comVao = 0;
		int penduradas = 0;
		int celulasComVao = 0;
		IrNaQuedaDaMetropole.Apoiada umaPeca = null;
		Achada daPeca = null;
		List<Object> exemplos = new ArrayList<>();
		for (Achada a : quedas.subList(0, 4)) {
			QuedasNaMetropole.Plano pl = QuedasNaMetropole.daQueda(a.planta(), mundo);
			List<IrNaQuedaDaMetropole.Apoiada> l = IrNaQuedaDaMetropole.apoiadas(pl);
			IrNaQuedaDaMetropole.Superficie s = superficieDaConta(a);
			Map<String, Object> m = IrNaQuedaDaMetropole.apoiosPeloDesenho(s, l, p -> true);
			conferidas += (int) m.get("pecas_conferidas");
			comVao += (int) m.get("pecas_com_vao");
			penduradas += (int) m.get("colunas_da_face_penduradas");
			exemplos.addAll((List<Object>) m.get("exemplos"));
			IrNaQuedaDaMetropole.Firme firme = (x, y, z) -> {
				double sup = s.em(x, y + 1, z);
				return !Double.isNaN(sup) && y < sup;
			};
			celulasComVao += (int) IrNaQuedaDaMetropole.apoiosPelasCelulas(firme, l, p -> true).get("pecas_com_vao");
			if (umaPeca == null) {
				umaPeca = l.stream().filter(p -> p.papel().equals("peca")).findFirst().orElse(null);
				daPeca = umaPeca == null ? null : a;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os apoios pelo desenho na conta (4 quedas): %d objetos conferidos, %d com vão, %d colunas da face penduradas; "
				+ "pelas células, na mesma conta, %d com vão. Exemplos: %s%n", conferidas, comVao, penduradas, celulasComVao, exemplos);
		assertTrue(conferidas > 50, "poucos objetos: " + conferidas);
		assertEquals(0, comVao, "objetos do avião com vão pelo desenho na conta: " + exemplos);
		assertEquals(0, penduradas, "colunas da face de baixo penduradas pelo desenho na conta: " + exemplos);
		// as provas: a peça com o chão 1 abaixo (pairando) e um grupo com uma coluna da face de baixo 2 abaixo (pendurado)
		assertTrue(umaPeca != null, "nenhuma peça nas 4 quedas");
		IrNaQuedaDaMetropole.Superficie s = superficieDaConta(daPeca);
		Set<Long> colunas = new HashSet<>();
		for (long k : umaPeca.celulas()) {
			colunas.add(IrNaQuedaDaMetropole.chave(BlockPos.getX(k), BlockPos.getZ(k)));
		}
		double[] d = com.devilsden.carros.Avioes.desenhoNoMundo(umaPeca.carros());
		for (int i = 0; i < d.length; i += 3) {
			colunas.add(IrNaQuedaDaMetropole.chave((int) Math.floor(d[i]), (int) Math.floor(d[i + 2])));
		}
		IrNaQuedaDaMetropole.Superficie abaixo = (x, y, z) -> s.em(x, y, z) - (colunas.contains(IrNaQuedaDaMetropole.chave(x, z)) ? 1 : 0);
		assertEquals(1, IrNaQuedaDaMetropole.apoiosPeloDesenho(abaixo, List.of(umaPeca), p -> true).get("pecas_com_vao"), "a prova: a peça pairando");
		QuedasNaMetropole.Plano pl = QuedasNaMetropole.daQueda(quedas.get(0).planta(), mundo);
		IrNaQuedaDaMetropole.Apoiada grupo = IrNaQuedaDaMetropole.apoiadas(pl).stream().filter(p -> !p.papel().equals("peca") && !p.papel().equals("jogado"))
				.findFirst().orElseThrow();
		double[] g = com.devilsden.carros.Avioes.desenhoNoMundo(grupo.carros());
		double baixo = Double.MAX_VALUE;
		long coluna = 0;
		for (int i = 0; i < g.length; i += 3) {
			if (g[i + 1] < baixo) {
				baixo = g[i + 1];
				coluna = IrNaQuedaDaMetropole.chave((int) Math.floor(g[i]), (int) Math.floor(g[i + 2]));
			}
		}
		long cova = coluna;
		IrNaQuedaDaMetropole.Superficie s0 = superficieDaConta(quedas.get(0));
		IrNaQuedaDaMetropole.Superficie furada = (x, y, z) -> s0.em(x, y, z) - (IrNaQuedaDaMetropole.chave(x, z) == cova ? 2 : 0);
		Map<String, Object> pendurado = IrNaQuedaDaMetropole.apoiosPeloDesenho(furada, List.of(grupo), p -> true);
		assertTrue((int) pendurado.get("colunas_da_face_penduradas") > 0, "a prova: a coluna da face 2 abaixo não ficou pendurada " + pendurado);
	}
}
