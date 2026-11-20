package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.devilsden.criaturas.acoes.Acao;
import com.devilsden.criaturas.acoes.Esqueleto;
import com.devilsden.criaturas.acoes.LeitorDeAcoes;
import com.devilsden.criaturas.acoes.Passada;
import com.devilsden.criaturas.corpo.Montagem;
import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.corpo.Receita;
import com.devilsden.criaturas.corpo.Receitas;
import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.entidade.Fase;
import com.google.gson.JsonParser;

/**
 * As AÇÕES da criatura (a V3, 20/11/2026; a lista da V3, as provas P-01 e P-03): toda ação dos recursos lê e monta do JSON (o leitor puro: o
 * que o {@code AcoesDaCriatura} do cliente recebe), com os nomes do contrato, os gatilhos que existem e o tamanho anotado; e NENHUMA VIRADA DE
 * JUNTA (o {@code checar_movimento} do trailer, {@code lab/video/criatura.py:903-938}, portado): quadro a quadro, a normal do plano de dobra
 * de cada junta das cadeias não inverte, nas 3 formas, a ação e a espelhada; o maior passo de junta por quadro anotado.
 */
class AcoesDaCriaturaTest {
	static final Set<String> ESPERADAS = new TreeSet<>(List.of("atordoado", "aviso", "bater", "bote", "de_pe", "debater", "enterrar", "espera",
			"espera_baixa", "grito", "levantar", "rastejar", "recuo", "roer", "sair_da_terra", "sem_efeito"));
	static final List<String> CADEIAS = List.of("a_e", "a_d", "b_e", "b_d", "c_d", "c_e", "pe_e", "pe_d");

	static Montagem.Plano plano(char forma) throws Exception {
		return Montagem.montar(MontagemTest.biblioteca(), new Receita(List.of(Receitas.CORPO), List.of("forma_" + forma)));
	}

	@Test
	void todaAcaoLeEMontaDoJson() throws Exception {
		Map<String, Long> tam = new TreeMap<>();
		Map<String, Acao> acoes = EsqueletoDoPlano.acoes(tam);
		assertEquals(ESPERADAS, acoes.keySet());
		Set<String> ossos = new HashSet<>(Ossos.todos());
		Set<String> gatilhos = new HashSet<>();
		long total = 0;
		for (Acao a : acoes.values()) {
			assertTrue(a.duracao() > 0.0F, a.nome());
			for (String o : a.ossos().keySet()) {
				assertTrue(ossos.contains(o), a.nome() + ": o osso " + o + " fora do contrato");
				if (a.apoios()) {
					assertFalse(cadeiaDeApoio(o), a.nome() + ": com os apoios do IK, o osso " + o + " não vem no JSON");
				}
			}
			for (String k : a.alvos().keySet()) {
				assertTrue(Passada.DO_TRAILER.contains(k), a.nome() + ": o alvo " + k);
			}
			for (String g : a.gatilhos()) {
				assertTrue(gatilhoExiste(g), a.nome() + ": o gatilho " + g);
				gatilhos.add(g);
			}
			if (a.espelhavel()) {
				Acao e = a.espelhada();
				for (String o : e.ossos().keySet()) {
					assertTrue(a.ossos().containsKey(Acao.outroLado(o)) || a.ossos().containsKey(o), a.nome() + ": o espelho inventou " + o);
				}
				assertEquals(a.alvos().keySet().size(), e.alvos().keySet().size());
				assertEquals(!a.alvos().isEmpty(), e.ikDosAlvos(), a.nome() + ": o espelho com os alvos vai pelo IK deles");
			}
			int chaves = 0;
			for (Acao.Canais c : a.ossos().values()) {
				chaves += (c.rotacao() == null ? 0 : c.rotacao().length) + (c.posicao() == null ? 0 : c.posicao().length);
			}
			for (float[][] k : a.alvos().values()) {
				chaves += k.length;
			}
			total += tam.get(a.nome());
			System.out.printf(Locale.ROOT, "[V3] %-13s %5.2f s, %2d ossos, %4d quadros-chave, %5.1f KB%s%n", a.nome(), a.duracao(), a.ossos().size(),
					chaves, tam.get(a.nome()) / 1024.0, a.laco() ? ", laço" : a.temLacoNoFim() ? ", laço no fim" : "");
		}
		System.out.printf(Locale.ROOT, "[V3] as %d ações: %.1f KB ao todo%n", acoes.size(), total / 1024.0);
		for (byte ev : EventosDaCriatura.TODOS) {
			assertTrue(gatilhos.contains("evento:" + (ev & 0xFF)), "o evento " + ev + " sem ação");
		}
		for (String g : List.of("andar", "espera", "fase:EMERGINDO", "fase:ENTERRANDO", "fase:ATORDOADA", "fase:LEVANTANDO", "fase:FUGINDO",
				"marca:DE_PE", "marca:RECUANDO")) {
			assertTrue(gatilhos.contains(g), "sem ação para " + g);
		}
		long esperas = acoes.values().stream().filter(a -> a.disparadaPor("espera")).count();
		assertTrue(esperas >= 2, "a espera tem de ter ao menos 2 (nada com cara de padrão)");
	}

	static boolean cadeiaDeApoio(String o) {
		for (String enc : List.of("a_e", "a_d", "b_e", "b_d")) {
			if (o.equals(Ossos.mao(enc)) || o.startsWith("braco_" + enc + "_")) {
				return true;
			}
		}
		return o.startsWith("coxa_") || o.startsWith("canela_") || o.startsWith("pe_");
	}

	static boolean gatilhoExiste(String g) {
		if (g.equals("andar") || g.equals("espera")) {
			return true;
		}
		if (g.startsWith("evento:")) {
			int id = Integer.parseInt(g.substring(7));
			for (byte ev : EventosDaCriatura.TODOS) {
				if ((ev & 0xFF) == id) {
					return true;
				}
			}
			return false;
		}
		if (g.startsWith("fase:")) {
			return Fase.porNome(g.substring(5)) != null;
		}
		return g.equals("marca:DE_PE") || g.equals("marca:RECUANDO");
	}

	@Test
	void nenhumaViradaDeJuntaNasAcoes() throws Exception {
		Map<String, Acao> acoes = EsqueletoDoPlano.acoes(null);
		int viradasTotal = 0;
		List<String> relato = new ArrayList<>();
		for (char forma : new char[] {'a', 'b', 'c'}) {
			EsqueletoDoPlano ep = new EsqueletoDoPlano(plano(forma));
			for (Acao a0 : acoes.values()) {
				for (Acao a : a0.espelhavel() ? List.of(a0, a0.espelhada()) : List.of(a0)) {
					double[] maior = {0.0};
					List<String> viradas = new ArrayList<>();
					medir(ep, a, viradas, maior);
					viradasTotal += viradas.size();
					if (!viradas.isEmpty()) {
						relato.add(forma + "/" + a.nome() + ": " + viradas.subList(0, Math.min(6, viradas.size())));
					}
					if (forma == 'a') {
						System.out.printf(Locale.ROOT, "[V3] %-22s maior passo de junta por quadro (24 qps): %5.1f cm%n", a.nome(), maior[0] * EsqueletoDoPlano.CM);
					}
				}
			}
		}
		assertEquals(0, viradasTotal, "juntas viradas: " + relato);
	}

	/** O checar_movimento: a 24 qps, a ação inteira (e mais uma volta da parte em laço). */
	static void medir(EsqueletoDoPlano ep, Acao a, List<String> viradas, double[] maior) {
		Map<String, double[][]> antes = new TreeMap<>();
		Map<String, double[][]> pontosAntes = new TreeMap<>();
		Map<String, double[]> lados = new TreeMap<>();
		float fim = a.duracao() + (a.temLacoNoFim() ? a.lacoAte() - a.lacoDe() : 0.0F);
		int quadros = Math.round(fim * 24.0F);
		for (int q = 0; q <= quadros; q++) {
			float t = a.tempo(q / 24.0F, true);
			ep.reiniciar();
			ep.somar(a, t, 1.0);
			ep.esq.calcular();
			if (a.ikDosAlvos()) {
				// as cadeias pelo IK do jogo até os alvos assados (o AnimadorDaCriatura.alvosDaAcao)
				int raiz = ep.esq.indice("raiz");
				double[] rr = ep.esq.rotacao(raiz).clone();
				double[] pr = ep.esq.pivo(raiz).clone();
				float[] v = new float[3];
				for (Map.Entry<String, float[][]> k : a.alvos().entrySet()) {
					int[] cad = ep.cadeia(k.getKey());
					int punho = ep.punho(k.getKey());
					if (cad == null || punho < 0 || !ep.visivel(ep.esq.nome(cad[0]))) {
						continue;
					}
					LeitorDeAcoes.avaliar(k.getValue(), t, v);
					double[] w = Esqueleto.aplicar(rr, new double[] {v[0], v[1], v[2]});
					double[] alvo = {pr[0] + w[0], pr[1] + w[1], pr[2] + w[2]};
					double[] polo = Esqueleto.aplicar(rr, Passada.polo(k.getKey(), new double[] {v[0], v[1], v[2]}));
					ep.esq.ik(cad, punho, alvo, polo, 1.0, lados.computeIfAbsent(k.getKey(), x -> new double[3]), 10.0 / 24.0);
				}
			}
			for (String enc : CADEIAS) {
				int[] cad = ep.cadeia(enc);
				int punho = ep.punho(enc);
				if (cad == null || punho < 0) {
					continue;
				}
				// a cadeia que o IK do jogo põe (a ação com os alvos): a dobra do cotovelo; a assada no Blender: cada junta
				double[][] n = a.ikDosAlvos() && a.alvos().containsKey(enc) ? new double[][] {ep.esq.normalDoCotovelo(cad, punho)} : ep.esq.normais(cad, punho);
				double[][] pts = new double[cad.length + 1][];
				for (int k = 0; k < cad.length; k++) {
					pts[k] = ep.esq.pivo(cad[k]).clone();
				}
				pts[cad.length] = ep.esq.pivo(punho).clone();
				double[][] na = antes.get(enc);
				if (na != null) {
					for (int k = 0; k < n.length; k++) {
						double d = n[k][0] * na[k][0] + n[k][1] * na[k][1] + n[k][2] * na[k][2];
						if (Esqueleto.norma(n[k]) > 0 && Esqueleto.norma(na[k]) > 0 && d < -0.3) {
							viradas.add(enc + "/junta" + (k + 1) + "@" + q);
						}
					}
					double[][] pa = pontosAntes.get(enc);
					for (int k = 0; k < pts.length; k++) {
						maior[0] = Math.max(maior[0], Esqueleto.dist(pts[k], pa[k]));
					}
				}
				antes.put(enc, n);
				pontosAntes.put(enc, pts);
			}
		}
	}

	@Test
	void oEspelhoTrocaOsLadosEOSinal() throws Exception {
		assertEquals("braco_a_d_1", Acao.outroLado("braco_a_e_1"));
		assertEquals("braco_c_e_3", Acao.outroLado("braco_c_d_3"));
		assertEquals("mao_b_e", Acao.outroLado("mao_b_d"));
		assertEquals("braco_d_d_2", Acao.outroLado("braco_d_e_2"));
		assertEquals("a_d", Acao.outroLado("a_e"));
		assertEquals("pescoco_a", Acao.outroLado("pescoco_a"));
		assertEquals("tronco_b", Acao.outroLado("tronco_b"));
		assertEquals("braco_f_1", Acao.outroLado("braco_f_1"));
		Acao bote = EsqueletoDoPlano.acoes(null).get("bote");
		assertNotNull(bote);
		Acao e = bote.espelhada();
		float[][] r = bote.ossos().get("cabeca").rotacao();
		float[][] re = e.ossos().get("cabeca").rotacao();
		for (int i = 0; i < r.length; i++) {
			assertEquals(r[i][1], re[i][1], 1e-6);
			assertEquals(-r[i][2], re[i][2], 1e-6);
			assertEquals(-r[i][3], re[i][3], 1e-6);
		}
		assertTrue(bote.ossos().containsKey("braco_a_e_1") && !e.ossos().containsKey("braco_a_d_1") && e.ikDosAlvos(),
				"o braço espelhado vai pelo IK do alvo espelhado");
		assertTrue(e.alvos().get("pe_e") == bote.alvos().get("pe_e"), "as pernas não espelham");
		float[][] ae = bote.alvos().get("a_e");
		float[][] ad = e.alvos().get("a_d");
		assertEquals(-ae[0][1], ad[0][1], 1e-6);
	}

	@Test
	void oTempoDoLacoEDaParteEmLaco() throws Exception {
		Map<String, Acao> acoes = EsqueletoDoPlano.acoes(null);
		Acao rast = acoes.get("rastejar");
		assertTrue(rast.laco());
		assertEquals(0.5F * rast.duracao(), rast.tempo(2.5F * rast.duracao(), false), 1e-4);
		Acao at = acoes.get("atordoado");
		assertTrue(at.temLacoNoFim());
		float dentro = at.tempo(at.lacoAte() + 0.3F, true);
		assertEquals(at.lacoDe() + 0.3F, dentro, 1e-4);
		assertEquals(at.duracao(), at.tempo(at.duracao() + 5.0F, false), 1e-6);
		Acao bote = acoes.get("bote");
		assertEquals(bote.duracao(), bote.tempo(9.0F, true), 1e-6);
	}

	@Test
	void oJsonQuebradoERecusado() {
		String bom = "{\"devilsden\":{\"formato\":1,\"acao\":\"x\"},\"duracao\":0.5,\"laco\":false,\"interpolacao\":\"catmullrom\","
				+ "\"ossos\":{\"cabeca\":{\"rotacao\":[[0,0,0,0],[0.5,10,0,0]]}}}";
		assertEquals(0.5F, LeitorDeAcoes.ler(JsonParser.parseString(bom).getAsJsonObject(), "x").duracao());
		for (String ruim : List.of(bom.replace("\"formato\":1", "\"formato\":2"), bom.replace("[0.5,10,0,0]", "[0.4,10,0,0]"),
				bom.replace("[0.5,10,0,0]", "[0.0,10,0,0]"), bom.replace("[0.5,10,0,0]", "[0.5,10,0]"), bom.replace("catmullrom", "linear"),
				bom.replace("\"laco\":false", "\"laco\":{\"de\":0.4,\"ate\":0.9}"))) {
			assertThrows(IllegalArgumentException.class, () -> LeitorDeAcoes.ler(JsonParser.parseString(ruim).getAsJsonObject(), "x"), ruim);
		}
	}
}
