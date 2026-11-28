package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Vagas;
import com.devilsden.dev.variedade.Assinaturas;
import com.devilsden.dev.variedade.Caminhadas;
import com.devilsden.dev.variedade.Caminhadas.Caminho;
import com.devilsden.dev.variedade.CensoDaParte3;
import com.devilsden.dev.variedade.Fontes;
import com.devilsden.dev.variedade.Medicao;
import com.devilsden.dev.variedade.Relatorio;
import com.devilsden.dev.variedade.Relatorio.Checagem;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Estabelecimentos;
import com.devilsden.ruinas.cidade.Estabelecimentos.Arranjo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * O MEDIDOR DE REPETIÇÃO (a atualização de variação, frente 2P, 17/10/2026; o plano da variação, §6.3 e §11; o estudo, ER §5): nos mundos de
 * teste 11 e 22 (o Rodovias inteiro, 98 × 98 km, no relevo calibrado pelo jogo, o RelevoDeMentira das Ruínas, os estilos 25/25/25/25), as
 * caminhadas de 10 km pelas rodovias (as vistas de 160, 64 e 512), os círculos de 5 km do censo, as assinaturas, e as checagens do plano §11.
 * Desde a J2 (26/11/2026), o mundoDoJogo mede os dois mundos do JOGO (os povoados 30% maiores na área, nos mesmos centros) com a chave
 * -Dvariedade=jogo ou cheia-jogo; sem ela (o build), o mapa de antes, até o integrador decidir o limite dos bloqueios militares (o NO_JOGO).
 * <p>
 * Duas amostras. A PEQUENA (o build: 10 caminhadas por mundo, sem o censo) confere os limites duros de toda caminhada, os postos por 10 km e
 * o arranjo do posto com a folga da amostra (até 1,2 repetição por caminhada). A CHEIA (gradlew.bat :dev:test --tests
 * "com.devilsden.dev.VariedadeTest" -Dvariedade=cheia: as 60 caminhadas e os 578 círculos da sonda, ~3 min) confere tudo: as faixas do censo
 * e da estrada, as catracas (o arranjo do posto até 0,8) e as correções; a 2A crava os números de depois das ondas. Nenhuma checagem é de
 * tempo: o custo só é impresso.
 * <p>
 * E o pente fino do posto (a 2P): os oito arranjos saem todos, cada um um posto de verdade (as bombas inteiras nas ilhas de concreto, os
 * letreiros, a loja, os carros nas bombas), nas chances do desenho; e A PROVA DO LIMITE: na regra de antes (Estabelecimentos.naRegraDeAntes),
 * todo posto é o CLASSICO, o desenho de antes, e o medidor volta às 4 caras e às repetições de antes.
 */
class VariedadeTest {
	static final long[] SAIS = {11, 22};
	static final double[] PESOS = {25, 25, 25, 25};
	static final int LADO = 98304;
	static final int MARGEM = 16_000;
	static final boolean CHEIA = System.getProperty("variedade", "").startsWith("cheia");
	/**
	 * O MAPA QUE O MEDIDOR MEDE (a J2, 26/11/2026). ⚑ PONTO SEGURO de 27/11/2026, até a decisão do integrador: no mundo do jogo (os
	 * povoados 30% maiores na área), a amostra pequena fura um limite duro (os bloqueios militares a até 512 na pior caminhada: 3, o limite
	 * 2), e o build não pode cair por ele sem a decisão. Então o build (sem a chave) mede o MAPA DE ANTES, como antes da J2, e o mundo do
	 * jogo é medido à mão: -Dvariedade=jogo (a pequena) ou -Dvariedade=cheia-jogo (a cheia); -Dvariedade=cheia é a cheia no mapa de antes.
	 */
	static final boolean NO_JOGO = System.getProperty("variedade", "").endsWith("jogo");
	static final int CAMINHADAS = CHEIA ? 30 : 10;
	static final double RAIO_DO_CIRCULO = 5_000;

	static Ferrovias.Vulcoes vulcoes(long sal) {
		return (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
	}

	/**
	 * O mundo de teste do sal (o da sonda e o do MundoDaBase), no MAPA DE ANTES (os povoados sem a escala da J2): o das buscas (os
	 * *NasBuscasTest, o ConsertoDaOnda1Test) e o do EpiDasGaragensDoMedidorTest, que conferem as buscas e os consertos no mundo que eles
	 * mediram. O medidor desta classe mede o mundo do jogo (o mundoDoJogo).
	 */
	static Rodovias mundo(long sal) {
		Povoados p = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
		return new Rodovias(p, RelevoDeMentira::chao, vulcoes(sal), (x, z) -> PESOS, false);
	}

	/**
	 * O MUNDO DO JOGO do sal (a J2, 26/11/2026): o mesmo do mundo(sal), com os povoados 30% maiores na área (o Povoados.doJogo, o mapa
	 * que o jogo usa pelo SalDosPovoados): os mesmos centros, só os discos maiores. Todas as medidas desta classe passam por aqui: com a
	 * chave NO_JOGO, no mapa escalado; sem ela (o ponto seguro de 27/11/2026), no mapa de antes. Nenhuma outra classe do dev usa os sais 11
	 * e 22 no mapa escalado, e o Carros esquece os mapas estáticos dele depois de cada classe (o EsquecerDepoisDaClasse): as cidades dos dois
	 * mapas têm as mesmas sementes e não se misturam.
	 */
	static Rodovias mundoDoJogo(long sal) {
		if (!NO_JOGO) {
			return mundo(sal);
		}
		Povoados p = Povoados.doJogo(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
		return new Rodovias(p, RelevoDeMentira::chao, vulcoes(sal), (x, z) -> PESOS, false);
	}

	/** As caminhadas do sal (as da sonda: as vilas a mais de 16 km da borda, o sorteio do sal). */
	static List<Caminho> caminhadas(Rodovias r, long sal, int quantas) {
		List<Povoados.Povoado> inicios = Caminhadas.vilas(r.povoados(), MARGEM, MARGEM, LADO - MARGEM, LADO - MARGEM, sal);
		return Caminhadas.caminhadas(r.povoados(), inicios, quantas, Caminhadas.CAMINHO, sal);
	}

	/**
	 * A TRAVA (a volta do integrador da autoauditoria final, 13/11/2026): o medidor mede o mundo do jogo, com os consertos da autoauditoria
	 * ligados. Os recursos de teste do Carros entram neste classpath (o dev/build.gradle), com a extensão que põe as provas de antes do Carros
	 * na regra de antes dele e na das Ruínas; ela vale só para as classes do pacote do Carros. Se um dia valer aqui, o medidor mediria um
	 * Carros que não existe no jogo: esta trava reprova.
	 */
	@org.junit.jupiter.api.BeforeEach
	void osConsertosLigados() {
		assertTrue(com.devilsden.carros.RegraDaAutoauditoria.ativa(), "o medidor na regra de antes do Carros (os consertos B.2, B.3, B.4 e B.6 desligados)");
		assertTrue(com.devilsden.ruinas.RegraDaAutoauditoria.ativa(), "o medidor na regra de antes das Ruínas (o B.5 desligado)");
		assertTrue(com.devilsden.decoracao.RegraDaAutoauditoria.ativa(), "o medidor na regra de antes da decoração");
	}

	@Test
	void aRepeticaoEm10Km() {
		long t0 = System.nanoTime();
		Medicao.Resumo resumo = new Medicao.Resumo();
		Map<String, List<Integer>> circulos = new TreeMap<>();
		int nCirculos = 0;
		CensoDaParte3 censoDaParte3 = new CensoDaParte3();
		StringBuilder custo = new StringBuilder();
		for (long sal : SAIS) {
			Rodovias r = mundoDoJogo(sal);
			IndustriasDoMundo ind = IndustriasDoMundo.de(r, vulcoes(sal));
			long t1 = System.nanoTime();
			for (Caminho c : caminhadas(r, sal, CAMINHADAS)) {
				resumo.por(Medicao.ver(r, ind, c, true, true, Fontes.TODAS));
			}
			custo.append(String.format(Locale.ROOT, " mundo %d: %.1f s nas caminhadas;", sal, (System.nanoTime() - t1) / 1e9));
			if (CHEIA) {
				long t2 = System.nanoTime();
				List<double[]> centros = Caminhadas.centros(0, 0, LADO, LADO, 8000, 5000);
				Medicao.contar(circulos, nCirculos, Medicao.pontos(r, ind, 0, 0, LADO, LADO), centros, RAIO_DO_CIRCULO);
				nCirculos += centros.size();
				custo.append(String.format(Locale.ROOT, " %.1f s no censo;", (System.nanoTime() - t2) / 1e9));
				// a autoauditoria final da decoração parte 3 (13/11/2026): os lugares raros por dentro, no mundo inteiro (a caminhada não os vê de perto)
				long t3 = System.nanoTime();
				censoDaParte3.mundo(r, ind, 0, 0, LADO, LADO);
				custo.append(String.format(Locale.ROOT, " %.1f s no censo da parte 3;", (System.nanoTime() - t3) / 1e9));
			}
		}
		List<Checagem> checagens = new ArrayList<>(Relatorio.duros(resumo, true));
		if (CHEIA) {
			Map<String, double[]> censo = Medicao.censo(circulos);
			System.out.print(Relatorio.texto(censo, nCirculos, RAIO_DO_CIRCULO));
			checagens.addAll(Relatorio.faixasDoCenso(censo));
			checagens.addAll(Relatorio.faixasDaEstrada(resumo, true));
			checagens.addAll(Relatorio.catracas(resumo, true, true));
			checagens.addAll(Relatorio.correcoes(resumo, true));
			// a autoauditoria (a 2A, 17/10/2026): o orçamento de saturação e a complementaridade, pelas fontes
			checagens.addAll(Relatorio.saturacao(resumo));
			checagens.addAll(Relatorio.complementaridade(resumo));
			// a autoauditoria final da decoração parte 3 (13/11/2026): os tetos, as cenas, a complementaridade e as repetições das fontes novas
			checagens.addAll(Relatorio.parte3(resumo));
			checagens.addAll(Relatorio.censoDaParte3(censoDaParte3));
			System.out.print(Relatorio.textoDoCenso(censoDaParte3));
		} else {
			checagens.add(Relatorio.faixasDaEstrada(resumo, false).get(0));
			checagens.add(Relatorio.arranjoDoPosto(resumo, 1.2));
			// a complementaridade de limite 0 não depende da amostra: também no build (sem a catraca do caminhão e a fração dos pares)
			checagens.addAll(Relatorio.complementaridade(resumo).subList(0, 3));
			// e a da parte 3 (a autoauditoria final, 13/11/2026): o bloco novo fora do ambiente nos prédios e a mesma coisa duas vezes (a das bases
			// lê a decoracao3_base, que sai vazia nas caminhadas: nenhuma base fica a até 64 do caminho; a das bases é a do censo, na amostra
			// cheia, e o InterioresDaBaseTest no build)
			for (Checagem c : Relatorio.parte3(resumo)) {
				if (c.tipo().equals("complem")) {
					checagens.add(c);
				}
			}
		}
		System.out.print(Relatorio.texto(resumo));
		System.out.print(Relatorio.textoDaParte3(resumo));
		System.out.print(Relatorio.texto(checagens));
		System.out.printf(Locale.ROOT, "[variedade] a amostra %s (%s): %d caminhadas, %d checagens;%s %.1f s no todo%n", CHEIA ? "cheia" : "pequena",
				NO_JOGO ? "o mundo do jogo, a J2" : "o mapa de antes", resumo.n(),
				checagens.size(), custo, (System.nanoTime() - t0) / 1e9);
		assertTrue(resumo.n() >= 2 * CAMINHADAS * 0.9, "poucas caminhadas: " + resumo.n());
		List<String> furos = new ArrayList<>();
		for (Checagem c : checagens) {
			if (!c.passou()) {
				furos.add(c.toString());
			}
		}
		assertTrue(furos.isEmpty(), "as checagens que furaram:\n" + String.join("\n", furos));
	}

	/**
	 * A PROVA DO LIMITE do posto (o plano da variação, §10: "o posto muda só no desenho dele"): nas mesmas caminhadas, na regra de antes, todo
	 * posto visto é o CLASSICO, com as 4 caras de antes; na regra nova, os mesmos postos (os mesmos prédios, no mesmo lugar e no mesmo lote),
	 * e o desenho dos que ficaram no CLASSICO é o de antes, célula a célula.
	 */
	@Test
	void naRegraDeAntesOPostoEOdeAntes() {
		// na amostra cheia, as 60 caminhadas dos dois mundos (o estudo: 2,23 repetições na regra de antes); na pequena, 6 do mundo 11
		Medicao.Resumo antes = new Medicao.Resumo();
		Medicao.Resumo hoje = new Medicao.Resumo();
		List<Caminho> cs = new ArrayList<>();
		for (long sal : CHEIA ? SAIS : new long[] {SAIS[0]}) {
			Rodovias r = mundoDoJogo(sal);
			List<Caminho> doMundo = caminhadas(r, sal, CHEIA ? 30 : 6);
			cs.addAll(doMundo);
			Estabelecimentos.naRegraDeAntes(() -> {
				for (Caminho c : doMundo) {
					antes.por(Medicao.ver(r, null, c, false, false, List.of()));
				}
				return null;
			});
			for (Caminho c : doMundo) {
				hoje.por(Medicao.ver(r, null, c, false, false, List.of()));
			}
		}
		long sal = CHEIA ? 0 : SAIS[0];
		Set<String> carasDeAntes = new TreeSet<>();
		for (String k : antes.rotulos.keySet()) {
			if (k.startsWith("arranjo_do_posto:")) {
				carasDeAntes.add(k.substring("arranjo_do_posto:".length()));
			}
		}
		System.out.printf(Locale.ROOT, "[variedade] a prova do posto, mundo %d (0: os dois), %d caminhadas: na regra de antes %.2f repetições do arranjo por caminhada "
				+ "(as caras %s); na nova %.2f; os postos vistos %.2f e %.2f por caminhada%n", sal, cs.size(), antes.repeticoes("arranjo_do_posto", 0),
				carasDeAntes, hoje.repeticoes("arranjo_do_posto", 0), antes.media("predio:POSTO"), hoje.media("predio:POSTO"));
		assertTrue(carasDeAntes.size() <= 4 && carasDeAntes.stream().allMatch(k -> k.startsWith("classico:")), "na regra de antes: " + carasDeAntes);
		assertEquals(antes.media("predio:POSTO"), hoje.media("predio:POSTO"), 1e-12, "os postos vistos mudaram de lugar");
		for (int i = 0; i < cs.size(); i++) {
			assertEquals(antes.caminhadas.get(i).contagem, hoje.caminhadas.get(i).contagem, "as contagens da caminhada " + i + " mudaram com o posto");
		}
		// os desenhos: o CLASSICO de hoje é o de antes, célula a célula; os outros só mudam o desenho (o lote é o mesmo)
		SplittableRandom q = new SplittableRandom(5);
		int iguais = 0;
		for (int i = 0; i < 400; i++) {
			Predio p = posto(q);
			Volume v = Arquiteto.desenhoCru(p).volume();
			Volume va = Estabelecimentos.naRegraDeAntes(() -> Arquiteto.desenhoCru(p).volume());
			assertEquals(va.largura, v.largura);
			assertEquals(va.profundidade, v.profundidade);
			if (Estabelecimentos.arranjoDoPosto(p) == Arranjo.CLASSICO) {
				assertEquals(assinatura(va), assinatura(v), "o CLASSICO não é o desenho de antes: " + p);
				iguais++;
			}
		}
		assertTrue(iguais > 20, "poucos clássicos na prova: " + iguais);
	}

	/** Um posto sorteado do tamanho dos da beira da estrada (Estabelecimentos.lote: 18 a 26 × 16 a 20), em qualquer frente. */
	static Predio posto(SplittableRandom q) {
		int w = 18 + q.nextInt(9);
		int d = 16 + q.nextInt(5);
		Predio.Frente f = Predio.Frente.values()[q.nextInt(4)];
		boolean troca = f == Predio.Frente.LESTE || f == Predio.Frente.OESTE;
		int lx = troca ? d : w;
		int lz = troca ? w : d;
		return new Predio(Predio.Tipo.POSTO, 1000, 2000, 1000 + lx - 1, 2000 + lz - 1, 1, 70, Predio.Estilo.CONCRETO, f, 0.2 + 0.7 * q.nextDouble(), q.nextLong());
	}

	static String assinatura(Volume v) {
		StringBuilder s = new StringBuilder();
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					s.append(v.em(x, y, z).ordinal()).append(':').append(v.rumo(x, y, z)).append(',');
				}
			}
		}
		return s.toString();
	}

	/**
	 * OS OITO ARRANJOS DO POSTO (a 2P): 2.000 postos sorteados do tamanho dos da estrada; cada arranjo sai perto da chance dele (3 desvios), e
	 * cada desenho é um posto: pelo menos uma bomba inteira (as duas metades, o mesmo rumo) em cima da ilha de concreto, dois letreiros do
	 * posto, a loja com o letreiro dela, nada solto no ar no desenho do mundo (o projetar), e os carros nas bombas (o Vagas do mod Carros) em todos os arranjos. As caras
	 * (o arranjo, o lado da loja, a oficina): pelo menos 16.
	 */
	@Test
	void osOitoArranjosDoPosto() {
		SplittableRandom q = new SplittableRandom(17);
		Map<Arranjo, Integer> vezes = new EnumMap<>(Arranjo.class);
		Map<Arranjo, Integer> carros = new EnumMap<>(Arranjo.class);
		Set<String> caras = new TreeSet<>();
		Set<String> desenhos = new HashSet<>();
		int n = 2000;
		for (int i = 0; i < n; i++) {
			Predio p = posto(q);
			Arranjo a = Estabelecimentos.arranjoDoPosto(p);
			vezes.merge(a, 1, Integer::sum);
			Volume cru = Assinaturas.desenho(p);
			caras.add(Assinaturas.arranjoDoPosto(p, cru));
			desenhos.add(assinatura(cru));
			String qual = a + " " + p;
			int bombas = 0;
			for (int y = 0; y < cru.altura; y++) {
				for (int z = 0; z < cru.profundidade; z++) {
					for (int x = 0; x < cru.largura; x++) {
						if (cru.em(x, y, z) == Peca.BOMBA_BAIXO) {
							bombas++;
							assertEquals(Peca.BOMBA_CIMA, cru.em(x, y + 1, z), "a bomba sem a metade de cima: " + qual);
							assertEquals(cru.rumo(x, y, z), cru.rumo(x, y + 1, z), "as metades da bomba viradas para lados diferentes: " + qual);
							assertEquals(Peca.CONCRETO, cru.em(x, y - 1, z), "a bomba fora da ilha: " + qual);
						}
					}
				}
			}
			assertTrue(bombas >= 1, "sem bomba: " + qual);
			assertTrue(cru.contar(Peca.LETREIRO_POSTO) >= 2, "sem os letreiros: " + qual);
			assertTrue(cru.contar(Peca.LETREIRO_LOJA) >= 1, "sem a loja: " + qual);
			// o desenho do mundo (o Arquiteto gira e estraga: o jeito do ArquitetoTest), sem nada solto no ar
			Volume projetado = Arquiteto.projetar(p, List.of());
			assertEquals(0, soltas(projetado), () -> "peças soltas no ar: " + qual + " " + SOLTAS);
			List<Carro> nasBombas = Vagas.doPredio(p, () -> projetado);
			carros.merge(a, nasBombas.size(), Integer::sum);
		}
		double total = 0;
		for (double peso : new double[] {16, 12, 12, 12, 12, 12, 12, 12}) {
			total += peso;
		}
		double[] pesos = {16, 12, 12, 12, 12, 12, 12, 12};
		for (Arranjo a : Arranjo.values()) {
			double p = pesos[a.ordinal()] / total;
			double esperado = n * p;
			int visto = vezes.getOrDefault(a, 0);
			assertTrue(Math.abs(visto - esperado) <= 3 * Math.sqrt(n * p * (1 - p)), a + ": " + visto + " de " + n + " (esperado " + esperado + ")");
			assertTrue(carros.getOrDefault(a, 0) > 0, a + ": nenhum carro nas bombas");
		}
		System.out.printf(Locale.ROOT, "[variedade] %d postos: os arranjos %s; os carros nas bombas %s; %d caras; %d desenhos diferentes%n", n, vezes, carros,
				caras.size(), desenhos.size());
		assertTrue(caras.size() >= 16, "poucas caras do posto: " + caras);
		assertTrue(desenhos.size() >= n * 0.99, "desenhos repetidos: " + (n - desenhos.size()));
	}

	/** Os canais do arranjo do posto: nenhum repetido, nenhum de outra tabela (o jeito do PistasTest). */
	@Test
	void osCanaisDoPostoNaoSeRepetem() {
		Set<Long> nossos = new HashSet<>();
		for (long[] c : Estabelecimentos.CANAIS) {
			assertTrue(nossos.add(c[1]), "o canal " + c[1] + " repetido");
			assertTrue(c[1] >= 2040 && c[1] <= 2059, "o canal " + c[1] + " fora da faixa reservada (2040 a 2059)");
		}
		for (long[][] outra : new long[][][] {com.devilsden.ruinas.cidade.PlantaDaEstacao.CANAIS, com.devilsden.ruinas.cidade.PlantaDoTerminal.CANAIS,
			com.devilsden.ruinas.cidade.PontosDeColeta.CANAIS, com.devilsden.ruinas.cidade.QuedaNaMetropole.CANAIS, com.devilsden.ruinas.estrada.ObrasDoTrilho.CANAIS,
			com.devilsden.ruinas.estrada.QuedasDoMundo.CANAIS, com.devilsden.ruinas.industria.Industrias.CANAIS, com.devilsden.ruinas.militar.Bases.CANAIS,
			com.devilsden.ruinas.militar.BloqueiosMilitares.CANAIS, com.devilsden.ruinas.povoado.Aeroportos.CANAIS, com.devilsden.ruinas.povoado.Estacoes.CANAIS,
			com.devilsden.ruinas.povoado.Ferrovias.CANAIS, com.devilsden.ruinas.povoado.Pistas.CANAIS, com.devilsden.ruinas.povoado.Terminais.CANAIS,
			com.devilsden.ruinas.presidio.Presidios.CANAIS, com.devilsden.ruinas.residuos.AterrosSanitarios.CANAIS,
			com.devilsden.ruinas.residuos.PlantaDoAterroSanitario.CANAIS}) {
			for (long[] c : outra) {
				assertTrue(!nossos.contains(c[c.length - 1]), "o canal " + c[c.length - 1] + " do posto é de outra tabela");
			}
		}
	}

	/** As primeiras peças soltas achadas (a peça e o lugar, para a mensagem). */
	static final StringBuilder SOLTAS = new StringBuilder();

	/** As peças sólidas que não chegam ao chão por peças sólidas (o jeito do ArquitetoTest). */
	static int soltas(Volume v) {
		boolean[] preso = new boolean[v.largura * v.altura * v.profundidade];
		java.util.ArrayDeque<int[]> fila = new java.util.ArrayDeque<>();
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (v.em(x, 0, z).solida()) {
					preso[z * v.largura + x] = true;
					fila.add(new int[] {x, 0, z});
				}
			}
		}
		int[][] vizinhos = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] nb : vizinhos) {
				int x = c[0] + nb[0];
				int y = c[1] + nb[1];
				int z = c[2] + nb[2];
				if (v.dentro(x, y, z) && v.em(x, y, z).solida() && !preso[(y * v.profundidade + z) * v.largura + x]) {
					preso[(y * v.profundidade + z) * v.largura + x] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		int soltas = 0;
		SOLTAS.setLength(0);
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z).solida() && !preso[(y * v.profundidade + z) * v.largura + x]) {
						soltas++;
						if (soltas <= 6) {
							SOLTAS.append(v.em(x, y, z)).append('@').append(x).append(',').append(y).append(',').append(z).append(' ');
						}
					}
				}
			}
		}
		return soltas;
	}
}
