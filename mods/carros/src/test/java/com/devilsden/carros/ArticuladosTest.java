package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O ÔNIBUS ARTICULADO (a 2ª parte da frente 4C, 12/11/2026; Articulados): nas ruas e nas avenidas das metrópoles dos mundos de teste
 * (ComposicoesTest.mundo 11 e 22), as duas caixas no lugar do ônibus parado e inteiro, o pivô das duas no mesmo ponto, o giro no limite, a
 * sanfona no meio do ângulo, o meio do articulado no meio do ônibus; o mínimo do que o define (um zero na medida é defeito: o reto e o dobrado,
 * na rua e na avenida) e a frequência contra a proposta (o raro fica raro). Os números vão no [medida].
 * <p>
 * AS VARIAÇÕES DA F6 DA ROTA NOVA (28/11/2026; a RegraDaF6): as provas do articulado de antes rodam na regra de antes da F6; com ela, os mesmos
 * ônibus viram articulado (os 8,7% ficam), e cada variação (o canivete, a sanfona rasgada, a desengatada, a tombada) tem a prova dela e o
 * mínimo (um zero é defeito); a prova do limite nos chunks de uma metrópole e de vilas; a busca de cada variação; a junta das 3 caixas e a
 * vitrine montada.
 */
class ArticuladosTest {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	@Test
	void oArticuladoNoMundo() {
		Map<String, Integer> n = new TreeMap<>();
		double ruaEmBlocos = 0;
		double maiorJunta = 0;
		double maiorGiro = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> vistas = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (Trecho t : r.plantaDaMetropole(m).ruas()) {
					if (!vistas.add(t.semente())) {
						continue;
					}
					ruaEmBlocos += t.comprimento();
					String via = t.via() == Via.AVENIDA ? "avenida" : "rua";
					for (Carro c : Frota.daEstrada(r, t)) {
						if (c.tipo() != TipoDeCarro.ONIBUS) {
							continue;
						}
						n.merge("onibus", 1, Integer::sum);
						if (!Articulados.apto(r, t, c)) {
							continue;
						}
						n.merge("aptos", 1, Integer::sum);
						n.merge("aptos_na_" + via, 1, Integer::sum);
						if (Articulados.candidato(r, t, c)) {
							n.merge("sorteados", 1, Integer::sum);
						}
						// fora da 2ª parte, nada
						assertNull(RegraDa4C2.naRegraDeAntes(() -> Articulados.doOnibus(r, t, c)), "o articulado na regra de antes");
						// o articulado de antes da F6 (as variações têm as provas delas, abaixo)
						Articulados.Corrente p = RegraDaF6.naRegraDeAntes(() -> Articulados.doOnibus(r, t, c));
						if (p == null) {
							continue;
						}
						n.merge("articulados", 1, Integer::sum);
						n.merge("articulados_na_" + via + "/" + p.cena(), 1, Integer::sum);
						assertEquals(Articulados.Variacao.NENHUMA, p.variacao(), "uma variação na regra de antes da F6");
						assertEquals(2, p.caixas().size(), "o articulado de antes com mais de duas caixas");
						Carro f = p.frente();
						Carro tr = p.tras();
						String doQue = "o articulado do ônibus em (" + c.x() + ", " + c.z() + ")";
						assertEquals(TipoDeCarro.ONIBUS_ARTICULADO, f.tipo(), doQue);
						assertEquals(TipoDeCarro.ONIBUS_ARTICULADO_TRAS, tr.tipo(), doQue);
						assertEquals(c.semente(), f.semente(), doQue + ": a caixa da frente sem a semente do ônibus");
						assertEquals(c.cor(), f.cor(), doQue + ": a pintura da cidade");
						assertEquals(c.cor(), tr.cor(), doQue + ": a pintura da cidade atrás");
						assertTrue(f.deRodas() && tr.deRodas() && Pegada.temMeio(f) && Pegada.temMeio(tr), doQue + ": as caixas fora das rodas");
						// o meio do articulado no meio do ônibus: a caixa da frente DO_MEIO à frente dele ao longo da faixa, no lado dele
						Povoados.Posicao pc = Povoados.posicao(t, c.x(), c.z());
						Povoados.Posicao pf = Povoados.posicao(t, f.x(), f.z());
						assertEquals(pc.lado(), pf.lado(), 0.02, doQue + ": a caixa da frente fora da faixa do ônibus");
						assertEquals(Articulados.DO_MEIO, Math.abs(pf.estacao() - pc.estacao()), 0.02, doQue + ": a caixa da frente fora do lugar");
						// o giro: o rumo da de trás menos o da frente, no limite; a sanfona no meio do ângulo (a base 9 da de trás)
						double giro = ((tr.rumo() - f.rumo()) % 360 + 540) % 360 - 180;
						assertEquals(p.giro(), giro, 1e-3, doQue + ": o giro");
						assertTrue(Math.abs(giro) <= 20.0001, doQue + ": o giro passa de 20 graus: " + giro);
						assertEquals(-p.giro() / 2, p.pose().base9().giroCasa(), 1e-4, doQue + ": a sanfona fora do meio do ângulo");
						assertEquals(0, p.pose().base9().faltando(), doQue + ": a sanfona de antes com peça faltando");
						maiorGiro = Math.max(maiorGiro, Math.abs(giro));
						// o pivô das duas no mesmo ponto
						double junta = junta(f, tr);
						assertTrue(junta <= Articulados.JUNTA_MAXIMA + 1e-9, doQue + ": o pivô das caixas a " + junta * 16 + " px");
						maiorJunta = Math.max(maiorJunta, junta);
						// as portas: a da frente e a do meio na caixa da frente, a tampa do motor na de trás
						if (c.portaAberta() == 2) {
							assertEquals(2, tr.portaAberta(), doQue + ": a tampa do motor");
						} else {
							assertEquals(c.portaAberta(), f.portaAberta(), doQue + ": a porta do ônibus");
						}
						if (tr.portaAberta() == 1) {
							n.merge("porta_de_tras_aberta", 1, Integer::sum);
						}
					}
				}
			}
		}
		double lambda = n.getOrDefault("articulados", 0) / Math.max(1e-9, ruaEmBlocos / 10000.0);
		System.out.printf(Locale.ROOT, "[medida] o ônibus articulado nas ruas das metrópoles dos mundos 11 e 22: %s; %.0f blocos de rua; %.2f por 10 km de "
				+ "rua; o maior giro %.1f graus; o maior desencontro do pivô %.2f px%n", n, ruaEmBlocos, lambda, maiorGiro, maiorJunta * 16);
		// um zero na medida é defeito: o articulado, o reto e o dobrado
		assertTrue(n.getOrDefault("articulados", 0) > 0, "nenhum articulado");
		int retos = 0;
		int dobrados = 0;
		for (Map.Entry<String, Integer> e : n.entrySet()) {
			retos += e.getKey().endsWith("/reto") ? e.getValue() : 0;
			dobrados += e.getKey().endsWith("/dobrado") ? e.getValue() : 0;
		}
		assertTrue(retos > 0 && dobrados > 0, "o articulado sem o reto ou sem o dobrado: " + n);
		// o raro fica raro: até 60% dos ônibus aptos, e até 0,5 por 10 km de rua de metrópole (o teto da cena)
		assertTrue(n.get("articulados") <= 0.6 * n.get("aptos"), "o articulado em mais de 60% dos ônibus aptos");
		assertTrue(lambda <= 0.5, "o articulado passa de 0,5 por 10 km de rua: " + lambda);
	}

	/** O desencontro dos pivôs da frente e da de trás (blocos). */
	static double junta(Carro f, Carro tr) {
		double[] jf = Articulados.ponto(f, Articulados.PIVO_NA_FRENTE);
		double[] jt = Articulados.ponto(tr, -Articulados.PIVO_NA_TRAS);
		return Math.sqrt(Math.pow(jf[0] - jt[0], 2) + Math.pow(jf[1] - jt[1], 2) + Math.pow(jf[2] - jt[2], 2));
	}

	// ============================================================================================== a F6 da rota nova: as variações
	/**
	 * A DIGITAL DO MAIN (a revisão da F6, 28/11/2026): a projeção do Par de antes da F6 (a frente, a de trás, o giro, a pose, a cena e a chave, de
	 * todos os articulados das metrópoles dos mundos 11 e 22, na ordem: rua por rua, ônibus por ônibus), tirada do 9f36fc1f (o main de antes da
	 * F6) por uma sonda compilada contra as fontes dele. Na regra de antes, a Corrente tem de dar a mesma, número a número.
	 * <p>
	 * REFAZER SÓ A PARTIR DO MAIN SEM A F6, NUNCA DO RAMO (colar o valor que o ramo imprime faz a F6 provar contra ela mesma). A receita, no doc
	 * 09 (a seção "Na conta" da F6): o git archive do main, o javac do carros dele contra o classpath do build, e uma sonda com o mesmo laço do
	 * asVariacoesSaemSoEntreOsQueJaCabem e a mesma projeção ('var p = Articulados.doOnibus(r, t, c)' serve ao Par e à Corrente).
	 */
	static final long DIGITAL_DO_MAIN = 0xF20E6955D274C4CBL;
	/**
	 * A digital da F6 ligada (as Correntes inteiras: as caixas, as poses, os giros, a cena, a chave, a variação e os carros tirados). Muda com a
	 * F6 de propósito: na reverificação (28/11/2026) passou de 0xA1CC591089F0A5CAL para esta (o canivete até 27 graus, a rasgada na de trás
	 * pendurada, a lataria, a separação dos tetos no lugar da descida e a tombada nos degraus).
	 */
	static final long DIGITAL_DA_F6 = 0xB01AC63CC933D988L;

	/** A digital (FNV-1a de 64 bits sobre o texto de cada articulado, um por linha). */
	static long digital(long h, String s) {
		for (byte b : s.getBytes(java.nio.charset.StandardCharsets.UTF_8)) {
			h ^= b & 0xff;
			h *= 0x100000001b3L;
		}
		h ^= 0x0A;
		return h * 0x100000001b3L;
	}

	static final long DIGITAL_VAZIA = 0xcbf29ce484222325L;

	/** As digitais medidas pelo medirAsVariacoes (a de antes da F6 e a da F6 ligada) e as contas por variação. */
	record Medida(Map<String, Integer> n, long digitalDeAntes, long digitalDaF6) {
	}

	@Test
	void asVariacoesSaemSoEntreOsQueJaCabem() {
		Medida m = medirAsVariacoes(List.of(ComposicoesTest.mundo(11), ComposicoesTest.mundo(22)), "nos mundos 11 e 22");
		System.out.printf(Locale.ROOT, "[medida] as digitais do articulado nos mundos 11 e 22: o de antes da F6 0x%016XL (o main, 9f36fc1f: 0x%016XL); "
				+ "com a F6 0x%016XL%n", m.digitalDeAntes(), DIGITAL_DO_MAIN, m.digitalDaF6());
		// a regra de antes da F6 é o main número a número; a F6 ligada, a dela
		assertEquals(DIGITAL_DO_MAIN, m.digitalDeAntes(), "a regra de antes da F6 não é o main de antes dela (o 9f36fc1f)");
		assertEquals(DIGITAL_DA_F6, m.digitalDaF6(), "a F6 ligada mudou");
	}

	/**
	 * AS VARIAÇÕES NUM MAPA (o de antes, aqui; o do jogo, no ArticuladosNoMapaDoJogoTest): em cada ônibus das ruas das metrópoles dos 'mundos',
	 * o articulado de antes e o da F6, as provas de cada variação e o mínimo (um zero é defeito); devolve as contas e as digitais.
	 */
	static Medida medirAsVariacoes(List<Rodovias> mundos, String onde) {
		Map<String, Integer> n = new TreeMap<>();
		double[] canivete = {Double.MAX_VALUE, 0};
		double[] recuo = {Double.MAX_VALUE, 0};
		double[] rodasDeTras = {0};
		double[] lataria = {-Double.MAX_VALUE};
		// a face de baixo da tombada: o maior vão, a fração da face a 6 px ou mais e as tombadas em rampa
		double[] faceDaTombada = {0, 0};
		long digitalDeAntes = DIGITAL_VAZIA;
		long digitalDaF6 = DIGITAL_VAZIA;
		double maiorNariz = 0;
		for (Rodovias r : mundos) {
			Set<Long> vistas = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (Trecho t : r.plantaDaMetropole(m).ruas()) {
					if (!vistas.add(t.semente())) {
						continue;
					}
					String via = t.via() == Via.AVENIDA ? "avenida" : "rua";
					for (Carro c : Frota.daEstrada(r, t)) {
						if (c.tipo() != TipoDeCarro.ONIBUS) {
							continue;
						}
						Articulados.Corrente antes = RegraDaF6.naRegraDeAntes(() -> Articulados.doOnibus(r, t, c));
						Articulados.Corrente hoje = Articulados.doOnibus(r, t, c);
						String doQue = "o articulado do ônibus em (" + c.x() + ", " + c.z() + ")";
						// os 8,7% ficam: o mesmo ônibus vira articulado com e sem a F6
						assertEquals(antes == null, hoje == null, doQue + ": a F6 mudou quem vira articulado");
						if (hoje == null) {
							continue;
						}
						digitalDeAntes = digital(digitalDeAntes, antes.frente() + "|" + antes.tras() + "|" + Float.floatToIntBits(antes.giro()) + "|"
								+ antes.pose() + "|" + antes.cena() + "|" + antes.chave());
						digitalDaF6 = digital(digitalDaF6, hoje.caixas() + "|" + hoje.poses() + "|" + hoje.giros() + "|" + hoje.cena() + "|" + hoje.chave()
								+ "|" + hoje.variacao() + "|" + hoje.tirados());
						n.merge("articulados", 1, Integer::sum);
						n.merge(hoje.variacao().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
						n.merge(hoje.variacao().name().toLowerCase(Locale.ROOT) + "_na_" + via, 1, Integer::sum);
						assertEquals(antes.chave(), hoje.chave(), doQue + ": a chave");
						Carro f = hoje.frente();
						Carro tr = hoje.tras();
						int bitRasgada = TipoDeCarro.ONIBUS_ARTICULADO_TRAS.bit("sanfona_rasgada");
						int faltas = hoje.pose().base9().faltando();
						boolean rasgada = (tr.extras() & bitRasgada) != 0;
						// a sanfona rasgada e a inteira escondida andam juntas (o bit 0 das peças que faltam)
						assertEquals(rasgada, (faltas & Articulados.SEM_A_SANFONA) != 0, doQue + ": o acessório da rasgada sem esconder a inteira");
						// as peças da rasgada que cabem na pose (a revisão da F6): a aba (na direita) falta na de lado e com o giro abaixo de -ABA_ATE;
						// no canivete aberto, as duas tiras ficam
						if (rasgada) {
							float giroDaJunta = -2 * hoje.pose().base9().giroCasa();
							if (hoje.variacao() == Articulados.Variacao.TOMBADA || giroDaJunta < -Articulados.ABA_ATE) {
								assertTrue((faltas & Articulados.ABA) != 0, doQue + ": a aba onde ela não cabe");
							}
							if (Math.abs(giroDaJunta) > Articulados.TIRAS_PRESAS) {
								assertEquals(0, faltas & (Articulados.TIRA_DA_ESQUERDA | Articulados.TIRA_DA_DIREITA), doQue + ": uma faixa solta no canivete");
							}
							n.merge((faltas & Articulados.ABA) != 0 ? "rasgada_sem_a_aba" : "rasgada_com_a_aba", 1, Integer::sum);
							n.merge((faltas & Articulados.TOCO) != 0 ? "rasgada_sem_o_toco" : "rasgada_com_o_toco", 1, Integer::sum);
						}
						assertEquals(antes.tras().extras(), tr.extras() & ~bitRasgada, doQue + ": os acessórios de antes da de trás mudaram");
						assertEquals(antes.frente().semente(), f.semente(), doQue + ": a semente da frente");
						assertEquals(antes.tras().semente(), tr.semente(), doQue + ": a semente de trás");
						// os carros tirados: soltos da Frota (da rua, iguais ao sorteio dela), cada um encostado numa caixa da variação; só o canivete, a
						// desengatada e a tombada
						for (Carro x : hoje.tirados()) {
							assertTrue(Articulados.soltoDaFrota(r, x), doQue + ": tirou um " + x.tipo() + " que não é solto da Frota");
							assertTrue(NaFrente.encostaEmAlgum(f, List.of(x)) || NaFrente.encostaEmAlgum(tr, List.of(x)), doQue + ": tirou um carro longe");
						}
						assertTrue(hoje.tirados().isEmpty() || hoje.variacao() == Articulados.Variacao.CANIVETE
								|| hoje.variacao() == Articulados.Variacao.DESENGATADA || hoje.variacao() == Articulados.Variacao.TOMBADA, doQue + ": tirou carro");
						n.merge("carros_tirados_" + hoje.variacao().name().toLowerCase(Locale.ROOT), hoje.tirados().size(), Integer::sum);
						switch (hoje.variacao()) {
							case NENHUMA -> {
								assertEquals(antes.caixas(), hoje.caixas(), doQue + ": o de antes mudou");
								assertEquals(antes.poses(), hoje.poses(), doQue + ": a pose de antes mudou");
							}
							case RASGADA -> {
								assertTrue(rasgada, doQue + ": a rasgada sem o acessório");
								assertEquals(antes.frente(), f, doQue + ": a rasgada mudou a frente");
								assertEquals(antes.tras(), tr.comPintura(tr.cor(), tr.cor2(), tr.extras() & ~bitRasgada), doQue + ": a rasgada mudou a de trás");
								assertEquals(antes.pose().base9().giroCasa(), hoje.pose().base9().giroCasa(), 1e-6, doQue + ": a rasgada mudou a sanfona");
							}
							case CANIVETE -> {
								double g = Math.abs(hoje.giro());
								assertTrue(g >= Articulados.CANIVETE_MINIMO - 1e-4 && g <= Articulados.CANIVETE_ATE + 1e-4, doQue + ": o canivete a " + g);
								assertEquals(diferenca(tr.rumo(), f.rumo()), hoje.giro(), 1e-3, doQue + ": o giro do canivete");
								assertTrue(junta(f, tr) <= Articulados.JUNTA_MAXIMA + 1e-9, doQue + ": o pivô do canivete separado");
								assertEquals(-hoje.giro() / 2, hoje.pose().base9().giroCasa(), 1e-4, doQue + ": a sanfona do canivete fora do meio");
								assertTrue(Articulados.naPistaToda(t, f, c) && Articulados.naPistaToda(t, tr, c), doQue + ": o canivete fora da pista");
								assertTrue(f.deRodas(), doQue + ": a caixa da frente do canivete fora das rodas");
								// as duas rodas de trás no asfalto, nem no ar nem dentro dele (a revisão da F6: o deRodas é só a rolagem)
								double[] fo = Frota.folgas(tr, t, r.greide(), r.desgaste());
								assertTrue(fo != null && Math.abs(fo[2]) <= Frota.FOLGA_TOLERAVEL && Math.abs(fo[3]) <= Frota.FOLGA_TOLERAVEL,
										doQue + ": uma roda de trás do canivete fora do asfalto: " + java.util.Arrays.toString(fo));
								rodasDeTras[0] = Math.max(rodasDeTras[0], Math.max(Math.abs(fo[2]), Math.abs(fo[3])));
								// a lataria dela fora do degrau (a reverificação da F6: o balanço de trás entrava até 7,7 px)
								assertTrue(!Frota.latariaNoDegrau(tr, t, r.greide()), doQue + ": a lataria de trás do canivete dentro do degrau");
								lataria[0] = Math.max(lataria[0], Frota.latariaEntra(tr, t, r.greide()));
								// a de trás com outra arfagem que a da frente leva a rasgada (a sanfona inteira só gira no giro)
								if (Math.abs(tr.inclinacao() - f.inclinacao()) > Articulados.ARFAGEM_DA_INTEIRA) {
									assertTrue(rasgada, doQue + ": a sanfona inteira com a de trás pendurada no degrau");
								}
								// os tetos fora do mesmo plano onde as quinas se cruzam: a da frente subiu 1/8 de px sem mudar célula nenhuma (nenhum bloco do
								// mundo muda, nenhum cai na laje); a da frente de antes é a do assento dela
								if (g > Articulados.QUINAS_SE_CRUZAM) {
									Carro f0 = Frota.assentarNaPista(f, t, r.greide(), r.desgaste());
									if (Math.abs(f.chao() - f0.chao() - Articulados.SEPARACAO_DOS_TETOS) < 1e-6) {
										assertTrue(Articulados.mesmasCelulas(f, f0), doQue + ": a separação dos tetos mudou as células da caixa da frente");
										n.merge("canivete_tetos_separados", 1, Integer::sum);
									} else {
										n.merge("canivete_tetos_juntos", 1, Integer::sum);
									}
								}
								canivete[0] = Math.min(canivete[0], g);
								canivete[1] = Math.max(canivete[1], g);
								n.merge(rasgada ? "canivete_rasgado" : "canivete_inteiro", 1, Integer::sum);
								// nenhum veículo dentro do canivete: os dos chunks das caixas (sem o próprio articulado) não encostam nelas
								assertTrue(!encostaEmAlguem(r, f, tr, c), doQue + ": um veículo dentro do canivete");
							}
							case DESENGATADA -> {
								assertTrue(rasgada, doQue + ": a desengatada sem a sanfona rasgada");
								assertEquals(antes.frente(), f, doQue + ": a desengatada mudou a frente");
								assertTrue(Articulados.atras(f, tr), doQue + ": a desengatada dentro da da frente");
								assertTrue(tr.deRodas(), doQue + ": a desengatada fora das rodas");
								double[] nariz = Articulados.noMundo(tr, 0, Articulados.SOLEIRA, -Articulados.PONTA_DA_FRENTE);
								double chao = Frota.apoioDaRoda(t, r.greide(), r.desgaste(), nariz[0], nariz[2]);
								assertTrue(Math.abs(nariz[1] - chao) <= Articulados.NARIZ_NO_CHAO + 1e-9, doQue + ": o nariz da desengatada a "
										+ (nariz[1] - chao) * 16 + " px do chão");
								maiorNariz = Math.max(maiorNariz, Math.abs(nariz[1] - chao));
								assertTrue(Frota.folgaDasRodas(tr, t, r.greide(), r.desgaste()) <= Frota.FOLGA_TOLERAVEL, doQue + ": a roda de trás no ar");
								double d = distancia(Articulados.ponto(f, Articulados.PIVO_NA_FRENTE), Articulados.ponto(tr, -Articulados.PIVO_NA_TRAS));
								recuo[0] = Math.min(recuo[0], d);
								recuo[1] = Math.max(recuo[1], d);
								assertTrue(!encostaEmAlguem(r, f, tr, c), doQue + ": um veículo encostado na desengatada");
							}
							case TOMBADA -> {
								assertTrue(rasgada, doQue + ": a tombada sem a sanfona rasgada");
								assertEquals(antes.frente(), f, doQue + ": a tombada mudou a frente");
								assertEquals(90, Math.abs(tr.rolagem()), 1e-4, doQue + ": a tombada não está de lado");
								assertEquals(Postura.Jeito.DE_LADO, Postura.Jeito.de(tr.rolagem()), doQue + ": o jeito da tombada");
								assertTrue(Articulados.atras(f, tr), doQue + ": a tombada dentro da da frente");
								assertTrue(Articulados.naPistaToda(t, tr, c), doQue + ": a tombada fora da pista");
								// de lado NO CHÃO (a linha 7 da lista; a reverificação da F6: a FACE DE BAIXO INTEIRA, não uma quina): o assento de todo carro
								// virado não a move; nenhum ponto da face dentro do asfalto; ela encosta dos dois lados do meio dela (a tábua na escada); e
								// nenhuma das pontas fica sobre um degrau mais baixo que o apoio mais perto dela (a ponta no ar)
								assertEquals(tr.chao(), Frota.assentarNaPista(tr, t, r.greide(), r.desgaste()).chao(), 1e-9, doQue + ": a tombada fora do assento");
								Articulados.FaceDeBaixo fb = Articulados.faceDeBaixo(tr, t, r.greide());
								double[] encosta = {Double.NaN, Double.NaN};
								double[] apoioDoEncosto = {Double.NaN, Double.NaN};
								int pontos = 0;
								int noAr = 0;
								double apoioMin = Double.MAX_VALUE;
								double apoioMax = -Double.MAX_VALUE;
								for (int i = 0; i < fb.u().length; i++) {
									if (Double.isNaN(fb.apoio()[i])) {
										continue;
									}
									double vao = fb.face()[i] - fb.apoio()[i];
									assertTrue(vao >= -1 / 16.0 - 1e-9, doQue + ": a face da tombada a " + vao * 16 + " px dentro do asfalto");
									pontos++;
									noAr += vao >= 6 / 16.0 ? 1 : 0;
									faceDaTombada[0] = Math.max(faceDaTombada[0], vao);
									apoioMin = Math.min(apoioMin, fb.apoio()[i]);
									apoioMax = Math.max(apoioMax, fb.apoio()[i]);
									if (vao <= 1 / 16.0) {
										int lado = fb.u()[i] < 0 ? 0 : 1;
										// o encosto mais perto de cada ponta: o primeiro do lado de trás (u < 0) e o último do lado de lá
										if (lado == 0 && Double.isNaN(encosta[0]) || lado == 1) {
											encosta[lado] = fb.u()[i];
											apoioDoEncosto[lado] = fb.apoio()[i];
										}
									}
								}
								assertTrue(!Double.isNaN(encosta[0]) && !Double.isNaN(encosta[1]), doQue + ": a tombada não encosta dos dois lados do meio");
								double primeira = Double.NaN;
								double ultima = Double.NaN;
								for (int i = 0; i < fb.u().length; i++) {
									if (!Double.isNaN(fb.apoio()[i])) {
										ultima = fb.apoio()[i];
										primeira = Double.isNaN(primeira) ? fb.apoio()[i] : primeira;
									}
								}
								assertTrue(primeira >= apoioDoEncosto[0] - Articulados.DEGRAU_DA_PONTA && ultima >= apoioDoEncosto[1] - Articulados.DEGRAU_DA_PONTA,
										doQue + ": uma ponta da tombada no ar, sobre o degrau de baixo");
								faceDaTombada[1] = Math.max(faceDaTombada[1], noAr / (double) pontos);
								if (apoioMax - apoioMin > 1e-6) {
									n.merge("tombada_em_rampa", 1, Integer::sum);
								}
								n.merge(tr.rolagem() > 0 ? "tombada_na_direita" : "tombada_na_esquerda", 1, Integer::sum);
								assertTrue(!encostaEmAlguem(r, f, tr, c), doQue + ": um veículo encostado na tombada");
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as variações do articulado (a F6) %s: %s; o canivete de %.1f a %.1f graus; as rodas de "
				+ "trás do canivete até %.2f px do asfalto, a lataria dela até %.2f px dentro do degrau; o pivô da desengatada a %.2f a %.2f blocos; o nariz "
				+ "até %.1f px do chão; a face de baixo da tombada com o maior vão de %.2f px e até %.0f%% dela a 6 px ou mais; as tentativas que não "
				+ "couberam, por motivo: %s%n", onde, n, canivete[0], canivete[1], rodasDeTras[0] * 16, lataria[0] * 16, recuo[0], recuo[1],
				maiorNariz * 16, faceDaTombada[0] * 16, faceDaTombada[1] * 100, new TreeMap<>(Articulados.MOTIVOS));
		// um zero na medida é defeito: cada variação e o de antes
		for (String v : List.of("nenhuma", "canivete", "rasgada", "desengatada", "tombada", "rasgada_com_a_aba", "rasgada_sem_a_aba", "rasgada_com_o_toco",
				"rasgada_sem_o_toco")) {
			assertTrue(n.getOrDefault(v, 0) > 0, "nenhum articulado " + v + " " + onde + ": " + n);
		}
		return new Medida(n, digitalDeAntes, digitalDaF6);
	}

	/** A quina mais baixa das caixas da colisão (no mundo: x, y, z). */
	static double[] quinaMaisBaixa(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double[] menor = {0, Double.MAX_VALUE, 0};
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				if (c.chao() + w[1] < menor[1]) {
					menor = new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
				}
			}
		}
		return menor;
	}

	private static float diferenca(float a, float b) {
		return (float) (((a - b) % 360 + 540) % 360 - 180);
	}

	private static double distancia(double[] a, double[] b) {
		return Math.sqrt(Math.pow(a[0] - b[0], 2) + Math.pow(a[1] - b[1], 2) + Math.pow(a[2] - b[2], 2));
	}

	/** Alguma das caixas encosta num veículo dos chunks dela (a lista que o mundo põe, sem o próprio articulado e sem o ônibus que saiu)? */
	private static boolean encostaEmAlguem(Rodovias r, Carro f, Carro tr, Carro onibus) {
		Set<Long> chunks = new LinkedHashSet<>();
		for (Carro c : new Carro[] {f, tr}) {
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				chunks.add(((long) Math.floorDiv(cel.x(), 16) << 32) ^ (Math.floorDiv(cel.z(), 16) & 0xFFFFFFFFL));
			}
		}
		List<Carro> outros = new ArrayList<>();
		for (long k : chunks) {
			int cx = (int) (k >> 32) * 16;
			int cz = (int) k * 16;
			for (Carro o : Estacionar.veiculosDoChunk(r, cx, cz, QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15), false).carros()) {
				if (!o.equals(f) && !o.equals(tr) && !(o.tipo() == TipoDeCarro.ONIBUS_ARTICULADO || o.tipo() == TipoDeCarro.ONIBUS_ARTICULADO_TRAS)
						&& !o.equals(onibus)) {
					outros.add(o);
				}
			}
		}
		return NaFrente.encostaEmAlgum(f, outros) || NaFrente.encostaEmAlgum(tr, outros);
	}

	// ============================================================================================== a prova do limite (o molde: a 4C2)
	/**
	 * A PROVA DO LIMITE: a F6 ligada contra a regra de antes DELA (a prova contra o main é a digital do Par, no asVariacoesSaemSoEntreOsQueJaCabem):
	 * nos chunks da amostra, fora do articulado tudo igual e na mesma ordem, menos os carros soltos da Frota que as variações tiram.
	 */
	@Test
	void aRegraDeAntesSaiExataEAF6SoMudaODela() {
		provaDoLimite(ComposicoesTest.mundo(11), "do mundo 11");
	}

	/** A prova do limite num mapa (o de antes, aqui; o do jogo, no ArticuladosNoMapaDoJogoTest): devolve as contas. */
	static Map<String, Integer> provaDoLimite(Rodovias r, String mapa) {
		Set<Long> chunks = new LinkedHashSet<>();
		int metro = 0;
		int vilas = 0;
		for (Povoado m : Frente4C2Test.cidades(r)) {
			boolean metropole = m.tipo() == Povoados.Tipo.METROPOLE;
			if (metropole ? metro++ >= 1 : vilas++ >= 12) {
				continue;
			}
			int a = m.raio() + 30;
			for (int x0 = Math.floorDiv(m.x() - a, 16) * 16; x0 <= m.x() + a; x0 += 16) {
				for (int z0 = Math.floorDiv(m.z() - a, 16) * 16; z0 <= m.z() + a; z0 += 16) {
					chunks.add(((long) (x0 >> 4) << 32) ^ ((z0 >> 4) & 0xFFFFFFFFL));
				}
			}
		}
		// e os chunks em volta das primeiras 40 variações do mundo 11 (a metrópole da amostra pode não ter nenhuma: na de 28/11/2026, 4 articulados
		// e nenhuma variação); os carros tirados são os de TODAS as variações do mundo (a revisão da F6: o conjunto de fora, e não o perto do chunk,
		// que é a conta que a prova confere)
		int variacoes = 0;
		Set<Long> vistas = new HashSet<>();
		Set<Carro> tirados = new HashSet<>();
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			for (Trecho t : r.plantaDaMetropole(m).ruas()) {
				if (!vistas.add(t.semente())) {
					continue;
				}
				for (Carro c : Frota.daEstrada(r, t)) {
					Articulados.Corrente p = c.tipo() == TipoDeCarro.ONIBUS ? Articulados.doOnibus(r, t, c) : null;
					if (p == null || p.variacao() == Articulados.Variacao.NENHUMA) {
						continue;
					}
					tirados.addAll(p.tirados());
					if (variacoes >= 40) {
						continue;
					}
					variacoes++;
					for (int x0 = Math.floorDiv((int) c.x() - 32, 16) * 16; x0 <= c.x() + 32; x0 += 16) {
						for (int z0 = Math.floorDiv((int) c.z() - 32, 16) * 16; z0 <= c.z() + 32; z0 += 16) {
							chunks.add(((long) (x0 >> 4) << 32) ^ ((z0 >> 4) & 0xFFFFFFFFL));
						}
					}
				}
			}
		}
		Map<String, Integer> n = new TreeMap<>();
		n.put("variacoes_na_amostra", variacoes);
		n.put("carros_tirados_no_mundo", tirados.size());
		Set<Carro> sairam = new HashSet<>();
		for (long k : chunks) {
			final int cx = (int) (k >> 32) * 16;
			final int cz = (int) k * 16;
			QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15);
			Estacionar.DeAntes da = RegraDaF6.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false));
			Estacionar.DeAntes dh = Estacionar.veiculosDoChunk(r, cx, cz, q, false);
			String onde = "o chunk (" + cx + ", " + cz + ")";
			// fora do articulado, tudo igual e na mesma ordem (os veículos, as poses, as paleteiras, os pneus e os miúdos), menos os carros soltos da
			// Frota que uma variação perto tirou (cada um encosta numa caixa dela)
			List<Carro> outrosAntes = semOArticulado(da.carros());
			List<Carro> outrosHoje = semOArticulado(dh.carros());
			List<Carro> esperado = new ArrayList<>(outrosAntes);
			int saiu = esperado.size();
			for (Carro c : outrosAntes) {
				if (tirados.contains(c)) {
					sairam.add(c);
				}
			}
			esperado.removeIf(tirados::contains);
			saiu -= esperado.size();
			assertEquals(esperado, outrosHoje, onde + ": a F6 mudou um veículo que não é do articulado nem um carro que ela tirou");
			n.merge("entradas_tiradas", saiu, Integer::sum);
			for (Carro c : outrosHoje) {
				assertEquals(da.poses().get(c), dh.poses().get(c), onde + ": a F6 mudou a pose de " + c.tipo());
			}
			assertEquals(da.paleteiras(), dh.paleteiras(), onde + ": as paleteiras");
			assertEquals(da.pneus(), dh.pneus(), onde + ": os pneus");
			assertEquals(da.miudos3C(), dh.miudos3C(), onde + ": os miúdos");
			n.merge("chunks", 1, Integer::sum);
			n.merge("veiculos_iguais", outrosHoje.size(), Integer::sum);
			int caixasAntes = da.carros().size() - outrosAntes.size();
			int caixasHoje = dh.carros().size() - outrosHoje.size();
			n.merge("caixas_antes", caixasAntes, Integer::sum);
			n.merge("caixas_hoje", caixasHoje, Integer::sum);
			if (!semOArticulado(da.carros()).equals(da.carros()) || caixasHoje > 0) {
				List<Carro> ca = new ArrayList<>(da.carros());
				ca.removeAll(outrosAntes);
				List<Carro> ch = new ArrayList<>(dh.carros());
				ch.removeAll(outrosHoje);
				n.merge(ca.equals(ch) ? "caixas_iguais" : "caixas_mudaram", 1, Integer::sum);
			}
		}
		n.put("carros_tirados_distintos", sairam.size());
		System.out.printf(Locale.ROOT, "[medida] a prova do limite da F6 em %d chunks (1 metrópole e 12 vilas %s, e em volta de 40 variações; "
				+ "as entradas são das listas dos chunks, os carros distintos à parte): %s%n", chunks.size(), mapa, n);
		assertTrue(n.getOrDefault("caixas_mudaram", 0) > 0, "a amostra não tem variação");

		return n;
	}

	private static List<Carro> semOArticulado(List<Carro> l) {
		List<Carro> s = new ArrayList<>();
		for (Carro c : l) {
			if (c.tipo() != TipoDeCarro.ONIBUS_ARTICULADO && c.tipo() != TipoDeCarro.ONIBUS_ARTICULADO_TRAS) {
				s.add(c);
			}
		}
		return s;
	}

	// ============================================================================================== a busca
	@Test
	void aBuscaAchaOArticuladoQueOMundoPoe() {
		// a câmera (o /dd veiculos4c ir onibus_articulado: Busca4C2) acha o articulado perto da metrópole do meio do mundo 11, e o alvo é a caixa
		// da frente que o mundo põe: na lista do chunk do meio dela (a conta do Busca4C2Test, só para esta coisa), com a de trás no chunk dela
		Rodovias r = ComposicoesTest.mundo(11);
		Povoado m = Busca4C2Test.metropole(r);
		List<Busca4C2.Achado> l = Busca4C2.achados(r, null, "onibus_articulado", m.x(), m.z(), 1500);
		System.out.printf(Locale.ROOT, "[medida] a busca do articulado a até 1.500 blocos da metrópole (%d, %d): %d%n", m.x(), m.z(), l.size());
		assertTrue(!l.isEmpty(), "a busca não acha o articulado");
		assertTrue(RegraDa4C2.naRegraDeAntes(() -> Busca4C2.achados(r, null, "onibus_articulado", m.x(), m.z(), 1500)).isEmpty(),
				"a busca acha o articulado na regra de antes");
		for (Busca4C2.Achado a : l.subList(0, Math.min(4, l.size()))) {
			Carro c = a.carro();
			assertEquals(TipoDeCarro.ONIBUS_ARTICULADO, c.tipo(), a.alvo().texto());
			assertTrue(naListaDoChunk(r, c), a.alvo().texto() + ": fora da lista do chunk dele");
		}
		// as variações (a F6): cada uma achada perto, a variação que o mundo põe (a caixa da frente dela na lista do chunk dela), o alvo na caixa
		// da frente de antes (o mesmo lugar na rodada de ANTES: a busca sorteia mesmo com a F6 desligada)
		Map<String, Integer> achadas = new TreeMap<>();
		for (Map.Entry<String, Articulados.Variacao> e : Articulados.NA_BUSCA.entrySet()) {
			// as buscas crescentes do /dd (as da cidade: até 24.000 blocos; a tombada é a mais rara)
			int raio = 0;
			List<Busca4C2.Achado> v = List.of();
			for (int a : new int[] {3000, 12000, 24000}) {
				raio = a;
				v = Busca4C2.achados(r, null, e.getKey(), m.x(), m.z(), a);
				if (!v.isEmpty()) {
					break;
				}
			}
			final int raioFinal = raio;
			achadas.put(e.getKey() + "_ate_" + raio, v.size());
			assertTrue(!v.isEmpty(), "a busca não acha o " + e.getKey() + " a até 24.000 blocos");
			List<Busca4C2.Achado> deAntes = RegraDaF6.naRegraDeAntes(() -> Busca4C2.achados(r, null, e.getKey(), m.x(), m.z(), raioFinal));
			assertEquals(v.size(), deAntes.size(), e.getKey() + ": a busca acha outros na rodada de ANTES");
			for (int i = 0; i < Math.min(3, v.size()); i++) {
				Busca4C2.Achado a = v.get(i);
				assertEquals(a.alvo(), deAntes.get(i).alvo(), e.getKey() + ": o alvo muda na rodada de ANTES");
				assertTrue(naListaDoChunk(r, a.carro()), a.alvo().texto() + ": a caixa da frente da variação fora da lista do chunk dela");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a busca das variações perto da metrópole (%d, %d): %s%n", m.x(), m.z(), achadas);
	}

	private static boolean naListaDoChunk(Rodovias r, Carro c) {
		int cx = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
		int cz = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
		Estacionar.DeAntes da = Estacionar.veiculosDoChunk(r, cx, cz, QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15), false);
		return da.carros().contains(c);
	}

	// ============================================================================================== as medidas e a corrente
	@Test
	void asMedidasDaJuntaBatemComOsModelos() {
		// o articulado de 288 px: a caixa da frente (150) até o pivô (+79: a ponta dela a 4 px), a sanfona (8 à vista) e a de trás (130 de caixa,
		// o pivô em -69: a ponta dela a 4 px); a de trás tem a ficha com a sanfona (143: de -78 a +65)
		assertEquals(150, TipoDeCarro.ONIBUS_ARTICULADO.comprimento);
		assertEquals(143, TipoDeCarro.ONIBUS_ARTICULADO_TRAS.comprimento);
		assertEquals(4, Articulados.PIVO_NA_FRENTE * 16 - TipoDeCarro.ONIBUS_ARTICULADO.comprimento / 2.0, 1e-9, "a ponta da frente a 4 px do pivô");
		assertEquals(4, Articulados.PIVO_NA_TRAS * 16 - 65, 1e-9, "a ponta da de trás a 4 px do pivô");
		assertEquals(288 / 2.0 - 75, Articulados.DO_MEIO * 16, 1e-9, "o meio do articulado no meio do ônibus");
		// a caixa do meio (a F6): a ficha com a sanfona (143: de -78 a +65), o pivô da frente e o de trás a 4 px das pontas; o de 3 partes com 426 px
		assertEquals(143, TipoDeCarro.ONIBUS_ARTICULADO_MEIO.comprimento);
		assertEquals(4, Articulados.PIVO_DE_TRAS_DO_MEIO * 16 - 65, 1e-9, "a ponta de trás da do meio a 4 px do pivô");
		assertEquals(Articulados.PIVO_NA_TRAS * 16, -TipoDeCarro.ONIBUS_ARTICULADO_MEIO.eixoFrente, 1e-9, "o pivô da frente da do meio é o eixo dela");
		// o de 3 partes pelas constantes: o nariz da frente (75 px do meio dela) ao pivô, a do meio de pivô a pivô e a de trás do pivô à cauda (65)
		assertEquals(426, TipoDeCarro.ONIBUS_ARTICULADO.comprimento / 2.0
				+ (Articulados.PIVO_NA_FRENTE + Articulados.PIVO_NA_TRAS + Articulados.PIVO_DE_TRAS_DO_MEIO + Articulados.PIVO_NA_TRAS) * 16 + 65, 1e-9,
				"o de 3 partes");
		// as caixas nunca mais largas que o ônibus nem fora do alcance da rua (a margem da Frota e do Estacionar)
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.ONIBUS_ARTICULADO, TipoDeCarro.ONIBUS_ARTICULADO_TRAS, TipoDeCarro.ONIBUS_ARTICULADO_MEIO}) {
			assertEquals(TipoDeCarro.ONIBUS.largura, t.largura, t + ": a largura");
			assertTrue(Math.hypot(80 / 16.0, t.largura / 32.0) < TipoDeCarro.ALCANCE_DA_RUA - 1, t + ": fora do alcance da rua");
			assertTrue(!t.categoria.daRua(), t + ": na Mistura");
		}
		// o pivô na conta do jogo (a Postura): a caixa reta de rumo 0 põe o pivô dela no eixo, atrás (+z do modelo: o -frente do mundo)
		Carro f = new Carro(TipoDeCarro.ONIBUS_ARTICULADO, 0.5, 0.5, 70, 0, 0, 0, Postura.Apoio.CHAO, 0x3E5E8E, 0xD8D2C0, 1, 0, 0, -1, -1, 0, 0, 0, 1);
		double[] p = Articulados.ponto(f, Articulados.PIVO_NA_FRENTE);
		// rumo 0: a frente para +z (Frota.carroEm: (-sen, cos)); o pivô atrás, em -z
		assertEquals(0.5, p[0], 1e-6);
		assertEquals(0.5 - Articulados.PIVO_NA_FRENTE, p[2], 1e-6, "o pivô da caixa da frente fora do lugar da conta: " + p[2]);
		// a corrente montada (a conta de 2 para N): em vários rumos e giros, cada pivô da frente no pivô de trás da de antes; o de 3 partes, de ponta
		// a ponta, com 426 px no reto
		for (float rumo : new float[] {0, 37, 90, 211}) {
			Carro fr = new Carro(TipoDeCarro.ONIBUS_ARTICULADO, 10.5, -3.5, 70, rumo, 0, 0, Postura.Apoio.CHAO, 0x3E5E8E, 0xD8D2C0, 1, 0, 0, -1, -1, 0, 0, 0, 7);
			List<Carro> c = Articulados.montarCorrente(fr, List.of(TipoDeCarro.ONIBUS_ARTICULADO_MEIO, TipoDeCarro.ONIBUS_ARTICULADO_TRAS),
					new float[] {17, -33}, new double[] {0, 0});
			assertEquals(3, c.size());
			assertEquals(0, distancia(Articulados.ponto(c.get(0), Articulados.PIVO_NA_FRENTE), Articulados.ponto(c.get(1), -Articulados.PIVO_NA_TRAS)), 1e-9,
					"a 1ª junta separada no rumo " + rumo);
			assertEquals(0, distancia(Articulados.ponto(c.get(1), Articulados.PIVO_DE_TRAS_DO_MEIO), Articulados.ponto(c.get(2), -Articulados.PIVO_NA_TRAS)),
					1e-9, "a 2ª junta separada no rumo " + rumo);
			assertEquals(rumo + 17, c.get(1).rumo() + (c.get(1).rumo() < rumo ? 360 : 0), 1e-3, "o giro da 1ª junta");
			List<Carro> reto = Articulados.montarCorrente(fr, List.of(TipoDeCarro.ONIBUS_ARTICULADO_MEIO, TipoDeCarro.ONIBUS_ARTICULADO_TRAS),
					new float[] {0, 0}, new double[] {0, 0});
			double[] nariz = Articulados.noMundo(reto.get(0), 0, 0, -75 / 16.0);
			double[] cauda = Articulados.noMundo(reto.get(2), 0, 0, 65 / 16.0);
			assertEquals(426 / 16.0, distancia(nariz, cauda), 1e-6, "o de 3 partes no reto");
		}
	}

	/**
	 * A VITRINE MONTADA (a F6, o /dd articulados vitrine): o de 2 e o de 3 partes em cada pose; as juntas inteiras com o pivô junto e a sanfona no
	 * meio do ângulo; a desengatada e a tombada fora da de antes; o nariz da desengatada no chão e as rodas de trás nele; nada abaixo do chão.
	 */
	@Test
	void aVitrineMontadaTemAsJuntasNoLugarENadaNoAr() {
		List<Articulados.Montado> l = Articulados.vitrineMontada(1000.5, 24, 2000.5, 150, 180);
		assertEquals(14, l.size(), "os itens da vitrine");
		int tres = 0;
		for (Articulados.Montado it : l) {
			List<Carro> c = it.caixas();
			tres += c.size() == 3 ? 1 : 0;
			for (int i = 1; i < c.size(); i++) {
				Carro a = c.get(i - 1);
				Carro b = c.get(i);
				double pivoAtras = a.tipo() == TipoDeCarro.ONIBUS_ARTICULADO ? Articulados.PIVO_NA_FRENTE : Articulados.PIVO_DE_TRAS_DO_MEIO;
				boolean solta = (it.cena().contains("desengatada") || it.cena().contains("tombada")) && i == c.size() - 1;
				if (solta) {
					assertTrue(Articulados.atras(a, b), it.cena() + ": a solta dentro da de antes");
				} else {
					// a junta inteira (a da frente pode ter subido a separação dos tetos: a pose do mundo)
					assertEquals(0, distancia(Articulados.ponto(a, pivoAtras), Articulados.ponto(b, -Articulados.PIVO_NA_TRAS)), Articulados.SEPARACAO_DOS_TETOS + 1e-9,
							it.cena() + ": a junta " + i);
					assertEquals(-diferenca(b.rumo(), a.rumo()) / 2, it.poses().get(i).base9().giroCasa(), 1e-3, it.cena() + ": a sanfona " + i);
				}
				int bit = b.tipo().bit("sanfona_rasgada");
				assertEquals((b.extras() & bit) != 0, it.poses().get(i).base9().falta(0), it.cena() + ": a rasgada e a inteira escondida juntas");
			}
			Carro ultima = c.get(c.size() - 1);
			if (it.cena().contains("desengatada")) {
				double[] nariz = Articulados.noMundo(ultima, 0, Articulados.SOLEIRA, -Articulados.PONTA_DA_FRENTE);
				double[] roda = Articulados.noMundo(ultima, 0, 0, ultima.tipo().eixoTras / 16.0);
				assertEquals(150, nariz[1], 1e-6, it.cena() + ": o nariz fora do chão");
				assertEquals(150, roda[1], 1e-6, it.cena() + ": a roda de trás fora do chão");
			}
			if (it.cena().contains("tombada")) {
				assertEquals(90, Math.abs(ultima.rolagem()), 1e-6, it.cena() + ": a de trás não está de lado");
			}
			// nada abaixo do chão: a célula mais baixa de cada caixa no chão da vitrine (a de nariz no chão já tem o nariz e a roda conferidos: a
			// caixa da colisão vai do chão das rodas ao teto de ponta a ponta, e a ponta dela desce abaixo do chão com a arfagem)
			for (Carro x : it.cena().contains("desengatada") ? c.subList(0, c.size() - 1) : c) {
				int menor = Integer.MAX_VALUE;
				for (Pegada.Celula cel : Pegada.celulas(x)) {
					menor = Math.min(menor, cel.y());
				}
				assertEquals(150, menor, it.cena() + ": " + x.tipo() + " fora do chão");
			}
		}
		assertEquals(6, tres, "os de 3 partes da vitrine");
		assertNotNull(l.get(0).cena());
	}

	// ============================================================================================== as provas da revisão da F6 (28/11/2026)
	/**
	 * O CANIVETE FORÇADO (a revisão da F6: a sonda do revisor achou 4 ônibus, em ruas em rampa, em que o canivete sorteado à mão deixava uma
	 * roda de trás 8 px no ar ou 8 px dentro do degrau; no 1320a5c9, 11 ou 12 dos 12 sorteios saíam assim). Os mesmos 12 sorteios em dois deles:
	 * cada canivete que sai tem as duas rodas de trás no asfalto, e a recusa nova (o motivo "canivete/rodas_de_tras") acontece.
	 */
	@Test
	void oCaniveteForcadoNaRampaNaoDeixaARodaDeTrasForaDoAsfalto() {
		// os 2 ônibus das rodas de trás (a revisão) e o da lataria (a reverificação: o balanço de trás no degrau de cima)
		double[][] lugares = {{11, 7054.80, 53812.37}, {22, 3805.20, 20960.73}, {11, 14285.00, 41923.30}};
		int canivetes = 0;
		long recusas = 0;
		long recusasDaLataria = 0;
		for (double[] lg : lugares) {
			Rodovias r = ComposicoesTest.mundo((long) lg[0]);
			Trecho tb = null;
			Carro bus = null;
			for (Trecho t : r.trechosPerto((int) lg[1] - 2, (int) lg[2] - 2, (int) lg[1] + 2, (int) lg[2] + 2)) {
				for (Carro c : t.rua() ? Frota.daEstrada(r, t) : List.<Carro>of()) {
					if (c.tipo() == TipoDeCarro.ONIBUS && Math.abs(c.x() - lg[1]) < 0.01 && Math.abs(c.z() - lg[2]) < 0.01) {
						tb = t;
						bus = c;
					}
				}
			}
			assertNotNull(bus, "o ônibus da sonda em (" + lg[1] + ", " + lg[2] + ") no mundo " + (long) lg[0]);
			final Trecho t = tb;
			final Carro c = bus;
			Articulados.Corrente antes = RegraDaF6.naRegraDeAntes(() -> Articulados.doOnibus(r, t, c));
			assertNotNull(antes, "o articulado do ônibus da sonda");
			long antesDaRecusa = recusas("canivete/rodas_de_tras");
			long antesDaLataria = recusas("canivete/lataria");
			for (int k = 0; k < 12; k++) {
				java.util.SplittableRandom q = new java.util.SplittableRandom(Povoados.mistura(antes.chave() ^ 0x5EED_0000L ^ k));
				Articulados.Corrente cv = Articulados.canivete(new Articulados.Lugar(r, t, c), antes, q, Articulados.SEM_A_SANFONA);
				if (cv == null) {
					continue;
				}
				canivetes++;
				double[] fo = Frota.folgas(cv.tras(), t, r.greide(), r.desgaste());
				assertTrue(fo != null && Math.abs(fo[2]) <= Frota.FOLGA_TOLERAVEL && Math.abs(fo[3]) <= Frota.FOLGA_TOLERAVEL,
						"o canivete forçado em (" + c.x() + ", " + c.z() + "), sorteio " + k + ": uma roda de trás fora do asfalto: " + java.util.Arrays.toString(fo));
				assertTrue(!Frota.latariaNoDegrau(cv.tras(), t, r.greide()), "o canivete forçado em (" + c.x() + ", " + c.z() + "), sorteio " + k
						+ ": a lataria de trás dentro do degrau");
			}
			recusas += recusas("canivete/rodas_de_tras") - antesDaRecusa;
			recusasDaLataria += recusas("canivete/lataria") - antesDaLataria;
		}
		System.out.printf(Locale.ROOT, "[medida] o canivete forçado nos 3 ônibus em rampa das sondas (12 sorteios cada): %d canivetes, todos com as rodas de "
				+ "trás no asfalto e a lataria fora do degrau; %d tentativas recusadas pelas rodas de trás e %d pela lataria%n", canivetes, recusas,
				recusasDaLataria);
		assertTrue(recusas > 0, "o caso forçado não passou pela recusa das rodas de trás");
		assertTrue(recusasDaLataria > 0, "o caso forçado não passou pela recusa da lataria");
	}

	private static long recusas(String motivo) {
		java.util.concurrent.atomic.AtomicLong a = Articulados.MOTIVOS.get(motivo);
		return a == null ? 0 : a.get();
	}

	/**
	 * A MARGEM DO PERTO PROVADA NA LISTA (a revisão da F6: a prova do limite tirava os esperados do mesmo perto que devia provar). Nos mundos 11
	 * e 22, sem passar pelo perto: todo chunk a até 48 blocos do ônibus de uma variação que tirou carro não tem nenhum carro tirado do mundo na
	 * lista; todo chunk com uma célula de uma caixa de uma variação tem a caixa na lista. A maior distância, por eixo, do meio do ônibus ao meio
	 * de um carro tirado, mais o alcance da rua, fica dentro da margem (a conta das constantes, a que trava, é a do AlcanceDoEnumTest).
	 */
	@Test
	void oCarroTiradoSaiDeTodaListaEACaixaEntraEmTodas() {
		naLista(List.of(ComposicoesTest.mundo(11), ComposicoesTest.mundo(22)), "nos mundos 11 e 22");
	}

	/** O carro tirado fora de toda lista e a caixa em toda lista, nos 'mundos' (o mapa de antes, aqui; o do jogo, no ArticuladosNoMapaDoJogoTest). */
	static Map<String, Integer> naLista(List<Rodovias> mundos, String onde) {
		Map<String, Integer> n = new TreeMap<>();
		double maiorPorEixo = 0;
		for (Rodovias r : mundos) {
			List<Carro[]> comTirados = new ArrayList<>();
			List<Articulados.Corrente> variacoes = new ArrayList<>();
			Set<Carro> tirados = new HashSet<>();
			Set<Long> vistas = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (Trecho t : r.plantaDaMetropole(m).ruas()) {
					if (!vistas.add(t.semente())) {
						continue;
					}
					for (Carro c : Frota.daEstrada(r, t)) {
						Articulados.Corrente p = c.tipo() == TipoDeCarro.ONIBUS ? Articulados.doOnibus(r, t, c) : null;
						if (p == null || p.variacao() == Articulados.Variacao.NENHUMA) {
							continue;
						}
						variacoes.add(p);
						for (Carro x : p.tirados()) {
							tirados.add(x);
							comTirados.add(new Carro[] {c, x});
							maiorPorEixo = Math.max(maiorPorEixo, Math.max(Math.abs(x.x() - c.x()), Math.abs(x.z() - c.z())));
						}
					}
				}
			}
			Map<Long, List<Carro>> listas = new HashMap<>();
			for (Carro[] bx : comTirados) {
				Carro c = bx[0];
				for (int x0 = Math.floorDiv((int) Math.floor(c.x()) - 48, 16) * 16; x0 <= c.x() + 48; x0 += 16) {
					for (int z0 = Math.floorDiv((int) Math.floor(c.z()) - 48, 16) * 16; z0 <= c.z() + 48; z0 += 16) {
						List<Carro> l = lista(r, listas, x0, z0);
						for (Carro x : l) {
							assertTrue(!tirados.contains(x), "o chunk (" + x0 + ", " + z0 + ") tem o " + x.tipo() + " que uma variação tirou");
						}
					}
				}
			}
			for (Articulados.Corrente p : variacoes) {
				for (Carro cx : p.caixas()) {
					Set<Long> seus = new HashSet<>();
					for (Pegada.Celula cel : Pegada.celulas(cx)) {
						seus.add(((long) Math.floorDiv(cel.x(), 16) << 32) ^ (Math.floorDiv(cel.z(), 16) & 0xFFFFFFFFL));
					}
					for (long k : seus) {
						int x0 = (int) (k >> 32) * 16;
						int z0 = (int) k * 16;
						assertTrue(lista(r, listas, x0, z0).contains(cx), "a caixa " + cx.tipo() + " da variação " + p.cena() + " fora da lista do chunk ("
								+ x0 + ", " + z0 + ") de uma célula dela");
						n.merge("caixa_e_chunk", 1, Integer::sum);
					}
				}
			}
			n.merge("variacoes", variacoes.size(), Integer::sum);
			n.merge("carros_tirados", tirados.size(), Integer::sum);
			n.merge("chunks_conferidos", listas.size(), Integer::sum);
		}
		System.out.printf(Locale.ROOT, "[medida] o carro tirado fora de toda lista a até 48 blocos e a caixa em toda lista das células dela, %s: %s; a "
				+ "maior distância por eixo do ônibus ao carro tirado %.2f blocos (mais o alcance da rua: %.2f; a margem do perto: %d)%n", onde, n,
				maiorPorEixo, maiorPorEixo + TipoDeCarro.ALCANCE_DA_RUA, Articulados.MARGEM_DO_PERTO);
		assertTrue(n.getOrDefault("carros_tirados", 0) > 0, "nenhum carro tirado: a prova não prova nada");
		assertTrue(Articulados.MARGEM_DO_PERTO >= Math.ceil(maiorPorEixo + TipoDeCarro.ALCANCE_DA_RUA), "a margem do perto não cobre o carro tirado mais longe");
		return n;
	}

	private static List<Carro> lista(Rodovias r, Map<Long, List<Carro>> listas, int x0, int z0) {
		return listas.computeIfAbsent(((long) (x0 >> 4) << 32) ^ ((z0 >> 4) & 0xFFFFFFFFL),
				k -> Estacionar.veiculosDoChunk(r, x0, z0, QuedasNaMetropole.perto(r, x0, z0, x0 + 15, z0 + 15), false).carros());
	}

	/**
	 * O "NÃO" DO SOLTO DA FROTA (a revisão da F6: nenhuma prova exercitava a recusa). A variação só tira o carro igual ao sorteio da Frota; o
	 * decorado, a viatura trocada pela 4C e o carro da frente do prédio são de outra conta, e a variação que encosta neles não cabe.
	 */
	@Test
	void soOCarroSoltoDaFrotaSaiComAVariacao() {
		Rodovias r = ComposicoesTest.mundo(11);
		Povoado m = MotoDaPoliciaTest.metropoles(r).get(0);
		Carro solto = null;
		Carro policia = null;
		for (Trecho t : r.plantaDaMetropole(m).ruas()) {
			for (Carro c : Frota.daEstrada(r, t)) {
				if (solto == null && c.tipo().categoria.daRua() && c.tipo() != TipoDeCarro.ONIBUS) {
					solto = c;
				}
				if (policia == null && c.tipo() == TipoDeCarro.POLICIA && !Viaturas4C.trocada(c).equals(c)) {
					policia = c;
				}
			}
		}
		assertNotNull(solto, "nenhum carro da Frota na metrópole");
		assertTrue(Articulados.soltoDaFrota(r, solto), "o carro da Frota não é solto");
		Carro decorado = solto.comPintura(solto.cor(), solto.cor2(), solto.extras() ^ 1);
		assertTrue(!Articulados.soltoDaFrota(r, decorado), "o carro decorado (outro acessório) é solto da Frota");
		assertTrue(!Articulados.soltoDaFrota(r, solto.comLugar(solto.x() + 0.25, solto.z(), solto.chao())), "o carro mudado de lugar é solto da Frota");
		assertNotNull(policia, "nenhuma viatura que a 4C troca na metrópole");
		assertTrue(Articulados.soltoDaFrota(r, policia), "a viatura da Frota não é solta");
		assertTrue(!Articulados.soltoDaFrota(r, Viaturas4C.trocada(policia)), "a viatura trocada pela 4C é solta da Frota");
		Carro daFrente = null;
		for (com.devilsden.ruinas.cidade.Predio p : r.plantaDaMetropole(m).predios()) {
			if (daFrente == null && NaFrente.temCarros(p.tipo())) {
				for (Carro c : NaFrente.doPredio(r, p)) {
					daFrente = daFrente == null && c.tipo().categoria.daRua() ? c : daFrente;
				}
			}
		}
		assertNotNull(daFrente, "nenhum carro da frente de prédio na metrópole");
		assertTrue(!Articulados.soltoDaFrota(r, daFrente), "o carro da frente do prédio é solto da Frota");
	}
}
