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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Trens;
import com.devilsden.dev.IrNaQuedaDaMetropole.Achada;
import com.devilsden.dev.IrNaQuedaDaMetropole.Camera;
import com.devilsden.dev.IrNaQuedaDaMetropole.Lugar;
import com.devilsden.dev.IrNaQuedaDaMetropole.SemACena;
import com.devilsden.dev.roteiro.Passo;
import com.devilsden.dev.roteiro.Roteiro;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Classe;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import net.minecraft.core.BlockPos;

/**
 * As ferramentas da QUEDA DE AVIÃO NA METRÓPOLE (M4A2h-e, 10/10/2026; IrNaQuedaDaMetropole: o /dd metropole queda ir e contar), num mundo
 * de mentira com a chave "todas" (toda metrópole com a queda; o chão ondulado, sem vulcões), pelo Rodovias de verdade e pelo plano do avião
 * do mod Carros. Cada teste com a prova, pela produção:
 * 1. cada cena acha o lugar dela, e só a que a queda não tem falha (a torre sem alto cortado, o rasgo sem rasgo nem parada, a silhueta
 *    sem a silhueta, o metrô na cidade sem metrô); a prova: as falhas que acontecem, uma a uma, contra a conta do plano;
 * 2. a câmera fica abaixo das nuvens (o pé em y 180 no máximo, nunca a menos de 3 do ponto olhado), olha o lugar e, de cima, põe o avião
 *    voando da esquerda para a direita; a entrada de trás fica fora da cidade; a prova: sem o teto, a câmera alta passa das nuvens, e a
 *    entrada de frente fica dentro;
 * 3. os comandos da queda nos roteiros m4a2h-*.txt existem (a cena, a vista, o jeito, a família e os números nos limites do comando); a
 *    prova: a linha com uma cena que não existe;
 * 4. cada roteiro m4a2h-*.txt cabe nos 20 minutos do executor (as esperas no orçamento) com no máximo 2 lugares longe; a prova: o
 *    roteiro com 3 lugares;
 * 5. a contagem diz o que o doc 05 promete (as chaves do JSON) e os números batem entre si; a prova: o JSON sem os carros.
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
		// a prova: a falha acontece (a cena que a queda não tem), e é a que a conta do plano diz
		assertFalse(falhas.isEmpty(), "nenhuma cena falhou nas " + QUEDAS + " quedas: a prova não aconteceu");
	}

	/** A queda não tem o que a cena pede (a conta do plano, sem o lugar): a mesma regra do lugar, conferida por outro caminho. */
	static boolean semACena(String cena, Achada a) {
		List<Corte> cortes = a.queda().cortes();
		return switch (cena) {
			case "torre" -> cortes.stream().noneMatch(co -> co.classe() == Classe.ALTO_CORTADO);
			case "rasgo" -> cortes.stream().noneMatch(co -> co.classe() == Classe.RASGO || co.classe() == Classe.PARADA);
			case "silhueta" -> cortes.stream().noneMatch(Corte::silhueta);
			case "metro" -> a.planta().metro() == null;
			case "rotatoria" -> a.planta().rotatoria() == null;
			case "cauda", "rodovia" -> lugarOuNadaSemExcecao(cena, a);
			default -> false;
		};
	}

	/** A cauda e a rodovia dependem do que a cena do avião pôs e das rodovias de pé: a falha delas é a que o próprio lugar diz. */
	private static boolean lugarOuNadaSemExcecao(String cena, Achada a) {
		return lugarOuNada(cena, a) == null;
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
}
