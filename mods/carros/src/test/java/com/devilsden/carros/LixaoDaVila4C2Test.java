package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.estrada.Lixao4R;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O LIXÃO DA VILA E A CARROÇA SEM RODA (a 2ª parte da frente 4C, a seção J, 13/11/2026; LixaoDaVila4C2), nos mundos de teste (ComposicoesTest.mundo
 * 11 e 22, as vilas das 32 x 32 primeiras células): a conta do lixão contra a da 4R (o Lixao4R.contar), as coisas postas pelo noChunk no chão da
 * conta (o que a 4R constrói; no jogo, o ChaoDoMundo decide), as medidas (um zero na medida é defeito; o raro fica raro), nada flutuando nem
 * dentro de outra coisa, a pilha que assenta no teto afundado, a carroça que encosta no chão pelos três apoios (o .bbmodel, na conta do jogo), a
 * regra de antes e a vitrine. Os números vão no [medida].
 */
class LixaoDaVila4C2Test {
	static final long[] MUNDOS = {11, 22};
	/** As células de vila de cada mundo (de 0 a CELULAS - 1 em x e em z). */
	static final int CELULAS = 32;

	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
		LixaoDaVila4C2.esquecer();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
		LixaoDaVila4C2.esquecer();
		DesenhoDoModelo.soltar();
	}

	/** Os lixões das vilas das primeiras CELULAS x CELULAS células do mundo. */
	static List<Lixao4R.Lixao> lixoes(Rodovias r) {
		List<Lixao4R.Lixao> l = new ArrayList<>();
		for (int cx = 0; cx < CELULAS; cx++) {
			for (int cz = 0; cz < CELULAS; cz++) {
				Povoado v = r.povoados().noDaCelula(cx, cz);
				if (v == null || v.tipo() != Povoados.Tipo.VILA) {
					continue;
				}
				Lixao4R.Lixao lx = Lixao4R.lixao(r, v);
				if (lx != null) {
					l.add(lx);
				}
			}
		}
		return l;
	}

	/** O {x0, z0} do chunk dono. */
	private static int[] chunk(long dono) {
		return new int[] {(int) (dono >> 32) * 16, (int) dono * 16};
	}

	// ============================================================================================ a conta do lixão é a da 4R
	@Test
	void aContaDoLixaoEADa4R() {
		int n = 0;
		for (long sal : MUNDOS) {
			Rodovias r = ComposicoesTest.mundo(sal);
			for (Lixao4R.Lixao l : lixoes(r)) {
				n++;
				Map<String, Integer> minha = new TreeMap<>();
				for (int x = l.x0(); x <= l.x1(); x++) {
					for (int z = l.z0(); z <= l.z1(); z++) {
						if (!l.dentro(x, z)) {
							assertEquals(-1, LixaoDaVila4C2.monte(l, x, z), "o monte fora da mancha");
							continue;
						}
						minha.merge("coluna", 1, Integer::sum);
						minha.merge("monte " + LixaoDaVila4C2.monte(l, x, z), 1, Integer::sum);
						if (LixaoDaVila4C2.queimado(l, x, z)) {
							minha.merge("queimado", 1, Integer::sum);
						}
						if (LixaoDaVila4C2.emCima(l, x, z) == LixaoDaVila4C2.FARDO) {
							minha.merge("fardo", 1, Integer::sum);
						}
					}
				}
				assertEquals(Lixao4R.contar(l), minha, "a conta do lixão diverge da 4R (o Lixao4R.contar)");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a conta do lixão bate com a da 4R em %d lixões%n", n);
		assertTrue(n >= 10, "poucos lixões na amostra: " + n);
	}

	// ============================================================================================ as coisas no chão da conta
	@Test
	void asCarcacasEACarrocaNoLixao() {
		Map<String, Integer> m = new TreeMap<>();
		Map<String, Integer> porLixao = new TreeMap<>();
		int lixoes = 0;
		int comCarcaca = 0;
		int comCarroca = 0;
		int sorteadasSoltas = 0;
		int viradasSorteadas = 0;
		for (long sal : MUNDOS) {
			Rodovias r = ComposicoesTest.mundo(sal);
			for (Lixao4R.Lixao l : lixoes(r)) {
				lixoes++;
				LixaoDaVila4C2.Conta conta = new LixaoDaVila4C2.Conta(r.greide(), l);
				List<LixaoDaVila4C2.Plano> planos = LixaoDaVila4C2.planos(r, l);
				Map<Long, List<LixaoDaVila4C2.Plano>> porChunk = new LinkedHashMap<>();
				for (LixaoDaVila4C2.Plano p : planos) {
					porChunk.computeIfAbsent(p.dono(), k -> new ArrayList<>()).add(p);
					m.merge("planejada_" + p.jeito().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
					if (p.jeito() == LixaoDaVila4C2.Jeito.CARCACA && p.indice() > 0 || p.jeito() == LixaoDaVila4C2.Jeito.CARCACA && planos.stream()
							.noneMatch(o -> o.jeito() == LixaoDaVila4C2.Jeito.DE_CIMA)) {
						sorteadasSoltas++;
						viradasSorteadas += p.molde().rolagem() != 0 ? 1 : 0;
					}
					// os lugares, todos inteiros no chunk dono (a coisa sai uma vez só, gere-se primeiro o chunk que for)
					for (Carro c : p.lugares()) {
						assertEquals(p.dono(), JuntoDosCarros.chunk(JuntoDosCarros.Retangulo.de(c)), "o lugar fora do chunk dono");
					}
				}
				int carcacas = 0;
				boolean carroca = false;
				for (Map.Entry<Long, List<LixaoDaVila4C2.Plano>> e : porChunk.entrySet()) {
					int[] k = chunk(e.getKey());
					// o gancho do Estacionar pede as mesmas coisas do chunk
					List<LixaoDaVila4C2.Plano> doChunk = LixaoDaVila4C2.doChunk(r, k[0], k[1]);
					assertTrue(doChunk.containsAll(e.getValue()), "o doChunk sem as coisas do chunk dono");
					List<LixaoDaVila4C2.Posto> postos = LixaoDaVila4C2.noChunk(e.getValue(), List.of(), k[0], k[1], conta);
					conferir(postos, conta, k[0], k[1], m);
					for (LixaoDaVila4C2.Posto p : postos) {
						if (p.cena().startsWith("carcaca")) {
							carcacas++;
						} else if (p.cena().startsWith("carroca")) {
							carroca = true;
						}
					}
				}
				porLixao.merge(carcacas + " carcaça(s)", 1, Integer::sum);
				comCarcaca += carcacas > 0 ? 1 : 0;
				comCarroca += carroca ? 1 : 0;
			}
		}
		int soltas = m.getOrDefault("carcaca_de_rodas", 0) + m.getOrDefault("carcaca_capotada", 0) + m.getOrDefault("carcaca_de_lado", 0);
		int viradas = m.getOrDefault("carcaca_capotada", 0) + m.getOrDefault("carcaca_de_lado", 0);
		System.out.printf(Locale.ROOT, "[medida] o lixão da vila: %d lixões, %d com carcaça (%.0f%%), %d com a carroça sem roda (%.0f%%); por lixão %s; as "
				+ "viradas %.0f%% das soltas postas (%.0f%% das sorteadas); %s%n", lixoes, comCarcaca, 100.0 * comCarcaca / lixoes, comCarroca, 100.0 * comCarroca
						/ lixoes, porLixao, 100.0 * viradas / Math.max(1, soltas), 100.0 * viradasSorteadas / Math.max(1, sorteadasSoltas), m);
		// um zero na medida é defeito: cada jeito, no chão e em cima do lixo, a pilha, a carroça cheia e a vazia, a roda caída, as peças
		for (String c : new String[] {"carcaca_de_rodas", "carcaca_capotada", "carcaca_de_lado", "carcaca_em_cima", "na_clareira", "no_chao", "em_cima_do_lixo",
				"carroca_sem_roda", "carroca_sem_roda_vazia", "roda_caida_da_carroca", "peca PECA_PORTA_DE_CARRO", "peca PECA_RODA_DE_CARRO", "HATCH", "SEDA",
				"PICAPE"}) {
			assertTrue(m.getOrDefault(c, 0) > 0, "nenhum " + c + ": " + m);
		}
		// o raro fica raro: a carcaça (o que a ficha põe no lixão) até 80% dos lixões; a carroça até 60%
		assertTrue(comCarcaca <= 0.8 * lixoes, "a carcaça em mais de 80% dos lixões");
		assertTrue(comCarroca <= 0.6 * lixoes, "a carroça em mais de 60% dos lixões");
		// a variante que procura o lugar: a virada não sai muito mais do que o sorteio (o lugar se acha com a de rodas)
		assertTrue(viradas <= 1.5 * viradasSorteadas + 2, "as viradas saem mais do que o sorteio: " + viradas + " de " + viradasSorteadas);
	}

	/**
	 * As coisas postas num chunk: cada uma no chão da conta (um topo só em toda a sombra, o chão dela; a de cima no teto afundado da de baixo; a
	 * carroça AFUNDA abaixo do topo), as células livres na conta e de ninguém mais (só a de cima e a de baixo dividem o teto), o estado da carcaça,
	 * a pose da carroça; as contagens em 'm'.
	 */
	private static void conferir(List<LixaoDaVila4C2.Posto> postos, LixaoDaVila4C2.Conta conta, int x0, int z0, Map<String, Integer> m) {
		Map<Long, Integer> donoDaCelula = new HashMap<>();
		for (int i = 0; i < postos.size(); i++) {
			LixaoDaVila4C2.Posto p = postos.get(i);
			Carro c = p.carro();
			m.merge(p.cena(), 1, Integer::sum);
			Lixao4R.Lixao l = conta.lixao;
			boolean deCima = p.cena().equals("carcaca_em_cima");
			Carro debaixo = deCima ? postos.get(i + 1).carro() : null;
			if (p.cena().startsWith("carcaca")) {
				m.merge(c.tipo().name(), 1, Integer::sum);
				assertEquals(2, c.rodas(), "a carcaça com as rodas");
				assertEquals(3, c.ferrugem(), "a carcaça sem a ferrugem forte");
				assertTrue(c.vidro() >= 1, "a carcaça com os vidros inteiros");
				if (c.portaFaltando() >= 0) {
					m.merge("sem_porta", 1, Integer::sum);
				}
				// nada do desenho da carcaça de rodas abaixo do fundo dela (o fundo encosta no chão, ou no teto da de baixo): nada entra
				if (c.deRodas()) {
					assertTrue(maisBaixoDesenhado(c) >= c.tipo().fundo(2) - 0.01, "o desenho da carcaça entra no chão: " + maisBaixoDesenhado(c));
				}
				if (deCima) {
					// a de cima: de rodas, no teto afundado da de baixo (que vem logo depois dela), o meio em cima do teto
					assertTrue(c.deRodas(), "a de cima virada");
					assertTrue(debaixo.deRodas(), "a de baixo virada");
					assertEquals(Amassado.AFUNDADO, Amassado.forma(debaixo.amassado(), Amassado.Zona.TETO), "a de baixo sem o teto afundado");
					double[] teto = LixaoDaVila4C2.TETO_AFUNDADO.get(debaixo.tipo());
					assertNotNull(teto, "a de baixo sem o teto da tabela: " + debaixo.tipo());
					assertEquals(debaixo.chao() + (teto[2] - debaixo.tipo().fundo(2)) / 16 + LixaoDaVila4C2.VAO_DA_PILHA, c.chao(), 1e-9, "a de cima fora do teto");
					double[] noModelo = Postura.matriz(debaixo).noModelo(c.x() - debaixo.x(), 0, c.z() - debaixo.z());
					assertTrue(noModelo[2] * 16 >= teto[0] && noModelo[2] * 16 <= teto[1] && Math.abs(noModelo[0]) <= LixaoDaVila4C2.DESVIO_DA_PILHA + 1e-9,
							"o meio da de cima fora do teto da de baixo: " + noModelo[0] * 16 + ", " + noModelo[2] * 16);
					float giro = (float) (((c.rumo() - debaixo.rumo()) % 180 + 270) % 180 - 90);
					assertTrue(Math.abs(giro) <= LixaoDaVila4C2.GIRO_DA_PILHA + 1e-3, "a de cima torta demais: " + giro);
					assertTrue(apoiadaNasDuasBeiras(c, debaixo, teto), "a de cima sem as duas beiras do teto debaixo do meio dela");
					m.merge("pilha_" + debaixo.tipo().name() + "_" + c.tipo().name(), 1, Integer::sum);
				} else {
					assertTopoUnico(c, conta, c.chao(), "a carcaça");
					boolean noLixo = false;
					for (int[] col : colunas(c)) {
						noLixo |= LixaoDaVila4C2.monte(l, col[0], col[1]) > 0;
					}
					m.merge(noLixo ? "em_cima_do_lixo" : "no_chao", 1, Integer::sum);
					if (LixaoDaVila4C2.naClareira(l, c.mestreX(), c.mestreZ())) {
						m.merge("na_clareira", 1, Integer::sum);
					}
				}
			} else if (p.cena().startsWith("carroca")) {
				assertEquals(TipoDeCarro.CARROCA_DE_CATADOR, c.tipo(), "a carroça");
				assertEquals(LixaoDaVila4C2.ROLAGEM, c.rolagem(), 1e-6, "a carroça fora da rolagem");
				assertTrue(p.mecanismo().base9().falta(0), "a carroça com a roda esquerda");
				assertEquals(LixaoDaVila4C2.JUNTA, p.mecanismo().base9().lanca(), 1e-6, "a caixa fora da junta");
				assertEquals(0, c.extras() & TipoDeCarro.CARROCA_DE_CATADOR.bit("caixote"), "a carroça com o caixote");
				assertTopoUnico(c, conta, c.chao() + LixaoDaVila4C2.AFUNDA, "a carroça");
			} else {
				m.merge("peca " + c.tipo().name(), 1, Integer::sum);
				// a roda caída da carroça: a roda de carro deitada perto de uma carroça do chunk
				if (c.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO) {
					for (LixaoDaVila4C2.Posto o : postos) {
						if (o.carro().tipo() == TipoDeCarro.CARROCA_DE_CATADOR && Math.hypot(o.carro().x() - c.x(), o.carro().z() - c.z()) < 2.6) {
							m.merge("roda_caida_da_carroca", 1, Integer::sum);
						}
					}
				}
			}
			// as células: no chunk, livres na conta e de ninguém mais (a de cima divide com a de baixo só as do teto dela)
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				assertTrue(cel.x() >= x0 && cel.x() <= x0 + 15 && cel.z() >= z0 && cel.z() <= z0 + 15, "a célula fora do chunk");
				assertTrue(conta.livre(cel.x(), cel.y(), cel.z()), "a célula dentro do chão ou de uma coisa da 4R: " + p.cena());
				long ch = JuntoDosCarros.chave(cel.x(), cel.y(), cel.z());
				Integer antes = donoDaCelula.put(ch, i);
				if (antes != null) {
					boolean daPilha = deCima && postos.get(antes) == postos.get(i + 1) || postos.get(antes).cena().equals("carcaca_em_cima") && antes == i - 1;
					assertTrue(daPilha, "duas coisas na mesma célula: " + postos.get(antes).cena() + " e " + p.cena());
					m.merge("celula_dividida_da_pilha", 1, Integer::sum);
				}
			}
		}
	}

	/**
	 * A de cima 'b' assenta de verdade no teto afundado (o V) da de baixo 'a'? As duas beiras da chapa (a ±13 px, no alto dela, de teto[0] a teto[1])
	 * levadas ao espaço da de cima passam debaixo do fundo dela (a ±13,5 px de lado) a até 4 px do meio dela, ao comprido: o meio (o peso) fica entre
	 * as duas beiras, e ela não tomba para nenhum lado.
	 */
	static boolean apoiadaNasDuasBeiras(Carro b, Carro a, double[] teto) {
		Postura.Matriz ma = Postura.matriz(a);
		Postura.Matriz mb = Postura.matriz(b);
		for (int lado : new int[] {-1, 1}) {
			boolean achou = false;
			for (double z = teto[0]; z <= teto[1] && !achou; z += 0.25) {
				double[] w = ma.noMundo(lado * 13 / 16.0, teto[2] / 16, z / 16);
				double[] nb = mb.noModelo(a.x() + w[0] - b.x(), a.chao() + w[1] - b.chao(), a.z() + w[2] - b.z());
				achou = Math.abs(nb[0] * 16) <= 13.5 && Math.abs(nb[2] * 16) <= 4;
			}
			if (!achou) {
				return false;
			}
		}
		return true;
	}

	/** As colunas que a sombra do veículo toca (com a folga do JuntoDosCarros). */
	private static List<int[]> colunas(Carro c) {
		JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(c);
		double[] caixa = k.limites(JuntoDosCarros.FOLGA);
		List<int[]> l = new ArrayList<>();
		for (int bx = (int) Math.floor(caixa[0]); bx <= (int) Math.floor(caixa[2]); bx++) {
			for (int bz = (int) Math.floor(caixa[1]); bz <= (int) Math.floor(caixa[3]); bz++) {
				if (k.tocaColuna(bx, bz, JuntoDosCarros.FOLGA)) {
					l.add(new int[] {bx, bz});
				}
			}
		}
		return l;
	}

	/** Toda coluna que a sombra toca tem o topo 'topo' na conta (nada flutua nem entra no chão). */
	private static void assertTopoUnico(Carro c, LixaoDaVila4C2.Conta conta, double topo, String doQue) {
		for (int[] col : colunas(c)) {
			assertEquals(topo, conta.topo(col[0], col[1]), 1e-9, doQue + " sem o chão inteiro debaixo da sombra");
		}
	}

	// ============================================================================================ a carroça encosta no chão (o .bbmodel)
	@Test
	void aCarrocaSemRodaEncostaNoChaoPeloModelo() throws IOException {
		TipoDeCarro t = TipoDeCarro.CARROCA_DE_CATADOR;
		String[] cargas = {"", "bag,latinhas", "sucata", "papelao,bag,cadeira", "garrafas"};
		double pior = 0;
		for (String carga : cargas) {
			int extras = 0;
			for (String e : carga.isEmpty() ? new String[0] : carga.split(",")) {
				extras |= t.bit(e);
			}
			for (float rumo : new float[] {0, 37, 90, 211}) {
				double chao = 70;
				Carro c = new Carro(t, 100.5, -40.5, chao - LixaoDaVila4C2.AFUNDA, rumo, 0, LixaoDaVila4C2.ROLAGEM, Postura.Apoio.CHAO, 0x4A78A2, 0x82664A, 2,
						2, 0, -1, -1, 0, extras, 0, 7);
				Map<String, Double> menor = new HashMap<>();
				double maisBaixo = Double.MAX_VALUE;
				for (DesenhoDoModelo.Cubo cubo : DesenhoDoModelo.cubos(t)) {
					if (!desenhadoSemRoda(cubo, extras)) {
						continue;
					}
					DesenhoDoModelo.Cubo posto = naJunta(cubo, LixaoDaVila4C2.JUNTA);
					for (double[] p : posto.cantos()) {
						double[] w = DesenhoDoModelo.noMundo(c, p);
						maisBaixo = Math.min(maisBaixo, w[1]);
						String grupo = cubo.nome().equals("roda_d") ? "roda" : cubo.nome().equals("eixo") && p[0] < 0 ? "eixo"
								: cubo.nome().equals("pega") || cubo.nome().startsWith("varal") ? "frente" : "resto";
						menor.merge(grupo, w[1], Math::min);
					}
				}
				// o ponto mais baixo no chão (a 0,05 px), os três apoios nele (a 0,1 px), o resto acima
				assertEquals(chao, maisBaixo, 0.05 / 16, "a carroça fora do chão (" + carga + ", " + rumo + ")");
				for (String g : new String[] {"roda", "eixo", "frente"}) {
					assertEquals(chao, menor.get(g), 0.1 / 16, "o apoio " + g + " fora do chão (" + carga + ", " + rumo + ")");
					pior = Math.max(pior, Math.abs(menor.get(g) - chao) * 16);
				}
				assertTrue(menor.get("resto") >= chao - 1e-6, "o resto da carroça dentro do chão");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a carroça sem roda (a junta %.2f, a rolagem %.2f, desce %.4f px): os três apoios a até %.3f px do chão%n",
				LixaoDaVila4C2.JUNTA, LixaoDaVila4C2.ROLAGEM, LixaoDaVila4C2.AFUNDA * 16, pior);
	}

	/** O cubo que o CarroRenderer desenha na carroça sem a roda esquerda (a base 9: o falta_0), com os pneus (sem os aros) e a carga 'extras'. */
	private static boolean desenhadoSemRoda(DesenhoDoModelo.Cubo c, int extras) {
		if (c.de()[0] == c.ate()[0] && c.de()[1] == c.ate()[1] && c.de()[2] == c.ate()[2]) {
			return false;
		}
		for (DesenhoDoModelo.Grupo g : c.grupos()) {
			String n = g.nome();
			if (n.equals("falta_0") || n.equals("aros")) {
				return false;
			}
			if (n.startsWith("extra_") && (extras & TipoDeCarro.CARROCA_DE_CATADOR.bit(n.substring(6))) == 0) {
				return false;
			}
		}
		return true;
	}

	/** O cubo com a junta da caixa (a base 9: o CarroRenderer soma a junta à rotação do grupo junta_lanca, como a lança). */
	private static DesenhoDoModelo.Cubo naJunta(DesenhoDoModelo.Cubo c, float junta) {
		List<DesenhoDoModelo.Grupo> gs = new ArrayList<>();
		for (DesenhoDoModelo.Grupo g : c.grupos()) {
			if (g.nome().equals("junta_lanca")) {
				float[] r = g.rot() == null ? new float[3] : g.rot().clone();
				r[0] += junta;
				gs.add(new DesenhoDoModelo.Grupo(g.nome(), g.origem(), r));
			} else {
				gs.add(g);
			}
		}
		return new DesenhoDoModelo.Cubo(c.nome(), gs, c.de(), c.ate(), c.rot(), c.pivo(), c.faces(), c.uv());
	}

	// ============================================================================================ o teto afundado da pilha (o .bbmodel)
	@Test
	void oTetoAfundadoDaPilhaEODoModelo() throws IOException {
		for (Map.Entry<TipoDeCarro, double[]> e : LixaoDaVila4C2.TETO_AFUNDADO.entrySet()) {
			double alto = -Double.MAX_VALUE;
			double altoDosAdesivos = -Double.MAX_VALUE;
			double z0 = Double.MAX_VALUE;
			double z1 = -Double.MAX_VALUE;
			for (DesenhoDoModelo.Cubo c : DesenhoDoModelo.cubos(e.getKey())) {
				boolean doTeto = false;
				for (DesenhoDoModelo.Grupo g : c.grupos()) {
					doTeto |= g.nome().endsWith("__teto_2");
				}
				if (!doTeto) {
					continue;
				}
				boolean plano = Math.min(Math.abs(c.ate()[0] - c.de()[0]), Math.min(Math.abs(c.ate()[1] - c.de()[1]), Math.abs(c.ate()[2] - c.de()[2]))) < 1e-6;
				for (double[] p : c.cantos()) {
					if (plano) {
						altoDosAdesivos = Math.max(altoDosAdesivos, p[1]);
					} else {
						alto = Math.max(alto, p[1]);
						if (c.nome().startsWith("teto")) {
							z0 = Math.min(z0, p[2]);
							z1 = Math.max(z1, p[2]);
						}
					}
				}
			}
			double[] t = e.getValue();
			assertEquals(t[2], alto, 0.01, e.getKey() + ": o alto da chapa do teto afundado");
			assertEquals(t[0], z0, 0.15, e.getKey() + ": o começo do teto");
			assertEquals(t[1], z1, 0.15, e.getKey() + ": o fim do teto");
			// a de cima fica acima dos adesivos do vinco (nenhum dentro dela, nenhuma face no mesmo plano)
			assertTrue(t[2] + LixaoDaVila4C2.VAO_DA_PILHA * 16 > altoDosAdesivos + 0.01, e.getKey() + ": a de cima dentro dos adesivos do teto: "
					+ altoDosAdesivos);
			// o fundo do sem rodas é o que o modelo desenha mais baixo (o assento)
			assertEquals(3, e.getKey().fundo(2), 1e-9, e.getKey() + ": o fundo do sem rodas");
			// NADA ATRAVESSA: tudo o que o CarroRenderer desenha da de baixo (o teto afundado, as portas, as colunas, os adesivos, as outras zonas
			// amassadas) fica abaixo do fundo da de cima; e nada da de cima (de qualquer tipo, com os amassados de carcaça) desce abaixo do fundo dela
			for (int[] zonas : new int[][] {{0, 0, 0, 0}, {Amassado.PAREDE, Amassado.PAREDE, Amassado.PESADA_FRENTE, Amassado.RASPADA},
				{Amassado.POSTE, 6, Amassado.RASPADA, Amassado.PESADA_TRAS}, {7, 0, Amassado.LEVE, Amassado.LEVE}}) {
				int a = Amassado.com(Amassado.com(Amassado.com(Amassado.com(Amassado.com(0, Amassado.Zona.TETO, Amassado.AFUNDADO), Amassado.Zona.FRENTE,
						zonas[0]), Amassado.Zona.TRASEIRA, zonas[1]), Amassado.Zona.LADO_E, zonas[2]), Amassado.Zona.LADO_D, zonas[3]);
				for (int aberta : new int[] {-1, 0, 1}) {
					Carro deBaixo = new Carro(e.getKey(), 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, 0x808080, -1, 3, 2, 2, aberta, aberta == 0 ? 1 : 0,
							e.getKey().filtrar(a), 0, 0, 1);
					double maisAlto = -Double.MAX_VALUE;
					for (DesenhoDoModelo.Cubo c : DesenhoDoModelo.cubos(e.getKey())) {
						if (DesenhoDoModelo.desenhado(c, deBaixo)) {
							for (double[] p : c.cantos()) {
								maisAlto = Math.max(maisAlto, p[1]);
							}
						}
					}
					assertTrue(maisAlto < t[2] + LixaoDaVila4C2.VAO_DA_PILHA * 16 - 0.01, e.getKey() + ": o desenho da de baixo passa do fundo da de cima: "
							+ maisAlto);
				}
			}
			System.out.printf(Locale.ROOT, "[medida] o teto afundado do %s: a chapa a %.2f px, de z %.1f a %.1f; os adesivos a %.2f; a de cima a %.2f%n",
					e.getKey().name(), alto, z0, z1, altoDosAdesivos, t[2] + LixaoDaVila4C2.VAO_DA_PILHA * 16);
		}
		// as formas da frente (a nada, as paredes, o poste) e da traseira (a nada, as paredes) que o sorteio da carcaça dá: nenhuma baixa o
		// para-choque abaixo do fundo do sem rodas (a leve e as quinas baixam: o sorteio não as dá)
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.PICAPE}) {
			for (int f : new int[] {0, Amassado.PAREDE, Amassado.POSTE, 7}) {
				for (int tr : new int[] {0, Amassado.PAREDE, 6}) {
					int a = t.filtrar(Amassado.com(Amassado.com(0, Amassado.Zona.FRENTE, f), Amassado.Zona.TRASEIRA, tr));
					for (int aberta : new int[] {-1, 0, 2}) {
						Carro deCima = new Carro(t, 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, 0x808080, -1, 3, 2, 2, aberta, aberta == 0 ? 1 : 0, a, 0, 0, 1);
						double maisBaixo = maisBaixoDesenhado(deCima);
						assertTrue(maisBaixo >= t.fundo(2) - 0.01, t + " (a frente " + f + ", a traseira " + tr + "): o desenho desce abaixo do fundo: "
								+ maisBaixo);
					}
				}
			}
		}
	}

	private static final Map<String, Double> MAIS_BAIXO = new HashMap<>();

	/** O ponto mais baixo (px, no espaço do modelo) de tudo o que o CarroRenderer desenha do veículo (as formas, as portas, os acessórios). */
	static double maisBaixoDesenhado(Carro c) {
		String chave = c.tipo() + "/" + c.amassado() + "/" + c.portaFaltando() + "/" + c.rodas() + "/" + c.vidro() + "/" + c.extras();
		Double guardado = MAIS_BAIXO.get(chave);
		if (guardado != null) {
			return guardado;
		}
		double maisBaixo = Double.MAX_VALUE;
		try {
			for (DesenhoDoModelo.Cubo cubo : DesenhoDoModelo.cubos(c.tipo())) {
				if (DesenhoDoModelo.desenhado(cubo, c)) {
					for (double[] p : cubo.cantos()) {
						maisBaixo = Math.min(maisBaixo, p[1]);
					}
				}
			}
		} catch (IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
		MAIS_BAIXO.put(chave, maisBaixo);
		return maisBaixo;
	}

	// ============================================================================================ a regra de antes
	@Test
	void naRegraDeAntesNada() {
		Rodovias r = ComposicoesTest.mundo(11);
		int vistos = 0;
		for (Lixao4R.Lixao l : lixoes(r)) {
			for (LixaoDaVila4C2.Plano p : LixaoDaVila4C2.planos(r, l)) {
				int[] k = chunk(p.dono());
				assertFalse(LixaoDaVila4C2.doChunk(r, k[0], k[1]).isEmpty(), "o chunk dono sem as coisas");
				assertTrue(RegraDa4C2.naRegraDeAntes(() -> LixaoDaVila4C2.doChunk(r, k[0], k[1])).isEmpty(), "as coisas na regra de antes da 2ª parte");
				assertTrue(RegraDa4R.naRegraDeAntes(() -> LixaoDaVila4C2.doChunk(r, k[0], k[1])).isEmpty(), "as coisas na regra de antes da 4R");
				vistos++;
			}
		}
		assertTrue(vistos > 0, "nenhuma coisa na amostra");
		// o noChunk sem nada não põe nada
		assertTrue(LixaoDaVila4C2.noChunk(List.of(), List.of(), 0, 0, null).isEmpty(), "o noChunk sem coisas");
	}

	// ============================================================================================ a vitrine
	@Test
	void aVitrine() {
		List<LixaoDaVila4C2.NaVitrine> l = LixaoDaVila4C2.vitrine(1000.5, 28, 500.5, 150, 90);
		assertEquals(6, l.size(), "os itens da vitrine");
		Set<String> cenas = new HashSet<>();
		for (LixaoDaVila4C2.NaVitrine it : l) {
			cenas.add(it.cena());
			assertTrue(Pegada.temMeio(it.carro()), "o item sem o bloco do meio: " + it.cena());
		}
		assertEquals(6, cenas.size(), "dois itens com a mesma cena");
		// a pilha: a de cima no teto afundado da de baixo, a porta e a roda do hatch, a roda caída da carroça cheia
		Carro deBaixo = l.get(3).carro();
		List<LixaoDaVila4C2.Posto> junto = LixaoDaVila4C2.daVitrine(deBaixo);
		assertEquals(1, junto.size(), "a pilha sem a de cima");
		Carro deCima = junto.get(0).carro();
		assertEquals(deBaixo.chao() + (20 - 3) / 16.0 + LixaoDaVila4C2.VAO_DA_PILHA, deCima.chao(), 1e-9, "a de cima da vitrine fora do teto");
		assertEquals(2, LixaoDaVila4C2.daVitrine(l.get(0).carro()).size(), "o hatch sem a porta e a roda");
		assertEquals(1, LixaoDaVila4C2.daVitrine(l.get(4).carro()).size(), "a carroça cheia sem a roda caída");
		assertEquals(150 - LixaoDaVila4C2.AFUNDA, l.get(4).carro().chao(), 1e-9, "a carroça da vitrine fora do chão");
		for (LixaoDaVila4C2.NaVitrine it : l) {
			for (LixaoDaVila4C2.Posto p : LixaoDaVila4C2.daVitrine(it.carro())) {
				if (p.carro().tipo().categoria == TipoDeCarro.Categoria.PECA) {
					assertEquals(150, p.carro().chao(), 1e-9, "a peça da vitrine fora do chão");
					assertFalse(JuntoDosCarros.Retangulo.de(p.carro()).encosta(JuntoDosCarros.Retangulo.de(it.carro()), 0.02), "a peça dentro do item: "
							+ it.cena());
				}
			}
		}
	}
}
