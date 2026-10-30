package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * O QUARTEL, A DELEGACIA E O PRESÍDIO DA 2R (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026): o poste de descida (◆) e a sirene na
 * torre só mudam o desenho do quartel, e só nas células deles; as paredes de cima (◆) só mudam a delegacia de 2 andares, e só o ar de dentro
 * do andar de cima; na regra de antes (RegraDa2R), o desenho de antes, célula a célula; as frequências; e a BASE 11: cada retângulo dentro do
 * lote e livre (o pátio de trás da delegacia e do quartel, as baias, a administração, a revista e os pavilhões do presídio), nas quatro
 * frentes. Prédios sorteados (o desenho cru do Arquiteto, girado como no mundo). Nenhuma checagem é de tempo.
 */
class QuartelEDelegaciaTest {
	private static final Frente[] FRENTES = Frente.values();

	/** Um prédio do tipo, sorteado pela semente, no lote do tipo, de frente para um dos 4 lados. */
	static Predio predio(Tipo tipo, long semente) {
		SplittableRandom r = new SplittableRandom(semente * 0x9E3779B97F4A7C15L + 77);
		int[] lote = tipo == Tipo.PRESIDIO ? new int[] {52 + r.nextInt(17), 77 + r.nextInt(15)} : Estabelecimentos.lote(tipo, r.nextDouble(), r.nextDouble());
		Frente f = FRENTES[r.nextInt(4)];
		boolean troca = f == Frente.LESTE || f == Frente.OESTE;
		int lx = troca ? lote[1] : lote[0];
		int lz = troca ? lote[0] : lote[1];
		int andares = tipo == Tipo.PRESIDIO ? 2 + r.nextInt(2) : Estabelecimentos.andares(tipo, r.nextDouble());
		return new Predio(tipo, 1000, 2000, 1000 + lx - 1, 2000 + lz - 1, andares, 64, Estilo.CONCRETO, f, 0.3 + 0.6 * r.nextDouble(),
				semente * 1_000_003L + 17);
	}

	@Test
	void oQuartelEADelegaciaSoMudamNasPecasDa2R() {
		Map<String, Integer> conta = new TreeMap<>();
		int outros = 0;
		for (long k = 0; k < 400; k++) {
			for (Tipo tipo : new Tipo[] {Tipo.BOMBEIROS, Tipo.DELEGACIA, Tipo.HOSPITAL, Tipo.ESCOLA}) {
				Predio p = predio(tipo, k);
				Volume hoje = Arquiteto.desenhoCru(p).volume();
				Volume antes = RegraDa2R.naRegraDeAntes(() -> Arquiteto.desenhoCru(p).volume());
				assertEquals(antes.largura, hoje.largura);
				assertEquals(antes.altura, hoje.altura);
				assertEquals(antes.profundidade, hoje.profundidade);
				int mudaram = 0;
				for (int x = 0; x < hoje.largura; x++) {
					for (int y = 0; y < hoje.altura; y++) {
						for (int z = 0; z < hoje.profundidade; z++) {
							Peca h = hoje.em(x, y, z);
							Peca a = antes.em(x, y, z);
							if (h == a) {
								continue;
							}
							mudaram++;
							String troca = a + " → " + h;
							boolean doQuartel = tipo == Tipo.BOMBEIROS && (h.ordinal() >= Peca.DESCIDA_CANO.ordinal() || h == Peca.POSTE && a == Peca.NADA
									|| h == Peca.AR && a == Peca.LAJE || h == Peca.AR && a == Peca.NADA);
							boolean daDelegacia = tipo == Tipo.DELEGACIA && h == Peca.PAREDE && a == Peca.AR && y > Predio.ALTURA_DO_ANDAR;
							assertTrue(doQuartel || daDelegacia, tipo + " " + k + ": " + troca + " em " + x + "," + y + "," + z);
							conta.merge(tipo + ": " + troca, 1, Integer::sum);
						}
					}
				}
				if (tipo != Tipo.BOMBEIROS && tipo != Tipo.DELEGACIA) {
					assertEquals(0, mudaram, tipo + " mudou");
					outros++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite do quartel e da delegacia (400 de cada; o hospital e a escola iguais, %d): %s%n", outros,
				conta);
		assertTrue(conta.keySet().stream().anyMatch(s -> s.startsWith("DELEGACIA")) && conta.keySet().stream().anyMatch(s -> s.startsWith("BOMBEIROS")));
	}

	@Test
	void oPosteDeDescidaPassaPeloFuroEAsFrequencias() {
		Map<Integer, Integer> estados = new TreeMap<>();
		Map<Integer, Integer> sirenes = new TreeMap<>();
		int quarteis = 0;
		int paredes = 0;
		int delegacias2 = 0;
		for (long k = 0; k < 600; k++) {
			Predio p = predio(Tipo.BOMBEIROS, k);
			quarteis++;
			int e = QuartelEDelegacia.posteDeDescida(p.semente());
			estados.merge(e, 1, Integer::sum);
			sirenes.merge(QuartelEDelegacia.sireneNaTorre(p.semente()), 1, Integer::sum);
			Volume v = Arquiteto.desenhoCru(p).volume();
			int canos = 0;
			int furos = 0;
			int tapetes = 0;
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					Peca no4 = v.em(x, Predio.ALTURA_DO_ANDAR, z);
					Peca no5 = v.em(x, Predio.ALTURA_DO_ANDAR + 1, z);
					canos += no4 == Peca.DESCIDA_CANO ? 1 : 0;
					furos += no5 == Peca.DESCIDA_FURO_ABERTO && no4 == Peca.AR ? 1 : 0;
					tapetes += v.em(x, 1, z) == Peca.DESCIDA_TAPETE || v.em(x, 1, z) == Peca.DESCIDA_SO_TAPETE ? 1 : 0;
				}
			}
			if (e == QuartelEDelegacia.INTEIRO || e == QuartelEDelegacia.TORTO) {
				assertEquals(1, canos, "o cano não passa pela laje");
			}
			if (e == QuartelEDelegacia.ARRANCADO) {
				assertEquals(1, furos, "o furo do arrancado não ficou aberto");
			}
			assertEquals(e >= 0 ? 1 : 0, tapetes, "o tapete");
			Predio d = predio(Tipo.DELEGACIA, k);
			if (d.andares() >= 2) {
				delegacias2++;
				Volume dv = Arquiteto.desenhoCru(d).volume();
				Volume da = RegraDa2R.naRegraDeAntes(() -> Arquiteto.desenhoCru(d).volume());
				for (int x = 0; x < dv.largura; x++) {
					for (int z = 0; z < dv.profundidade; z++) {
						if (dv.em(x, Predio.ALTURA_DO_ANDAR + 2, z) == Peca.PAREDE && da.em(x, Predio.ALTURA_DO_ANDAR + 2, z) == Peca.AR) {
							paredes++;
						}
					}
				}
			}
		}
		double com = 1 - estados.getOrDefault(-1, 0) / (double) quarteis;
		double comSirene = 1 - sirenes.getOrDefault(-1, 0) / (double) quarteis;
		System.out.printf(Locale.ROOT, "[medida] o poste de descida em %.0f%% dos %d quartéis (os estados, −1 sem: %s); a sirene na torre em %.0f%% (%s); %d "
				+ "blocos de parede de cima em %d delegacias de 2 andares%n", 100 * com, quarteis, estados, 100 * comSirene, sirenes, paredes, delegacias2);
		assertTrue(com > 0.4 && com < 0.6, "o poste de descida: " + com);
		assertTrue(comSirene > 0.3 && comSirene < 0.5, "a sirene na torre: " + comSirene);
		assertTrue(delegacias2 == 0 || paredes > delegacias2 * 10, "as paredes de cima");
	}

	@Test
	void aBase11DentroDoPredioELivre() {
		int patios = 0;
		int baias = 0;
		int baiasDeCaminhao = 0;
		int quarteis = 0;
		int patiosDoQuartel = 0;
		int administracoes = 0;
		int revistas = 0;
		int pavilhoes = 0;
		int presidios = 0;
		Map<Integer, Integer> porQuartel = new TreeMap<>();
		Map<Integer, Integer> fundos = new TreeMap<>();
		for (long k = 0; k < 240; k++) {
			Predio d = predio(Tipo.DELEGACIA, k);
			Volume vd = Arquiteto.projetar(d, List.of());
			QuartelEDelegacia.Retangulo pt = QuartelEDelegacia.patioDeTrasDaDelegacia(d, vd);
			if (pt != null) {
				patios++;
				assertDentroELivre(d, vd, pt, 1, 2, 0.75, "o pátio da delegacia");
			}
			Predio b = predio(Tipo.BOMBEIROS, k);
			Volume vb = Arquiteto.projetar(b, List.of());
			quarteis++;
			List<QuartelEDelegacia.Retangulo> bs = QuartelEDelegacia.baiasDoQuartel(b, vb);
			// a baia com o entulho do estrago logo na porta não entra (o contrato é o livre); a conta é de quantas sobram
			porQuartel.merge(bs.size(), 1, Integer::sum);
			for (QuartelEDelegacia.Retangulo r : bs) {
				baias++;
				assertDentroELivre(b, vb, r, 1, 3, 1.0, "a baia");
				// o fundo é ao longo da entrada (a frente norte ou sul: em z; leste ou oeste: em x); a largura da baia é 4
				boolean emZ = b.frente() == Frente.NORTE || b.frente() == Frente.SUL;
				int fundo = emZ ? r.z1() - r.z0() + 1 : r.x1() - r.x0() + 1;
				assertEquals(4, emZ ? r.x1() - r.x0() + 1 : r.z1() - r.z0() + 1, "a largura da baia");
				baiasDeCaminhao += fundo >= 9 ? 1 : 0;
				fundos.merge(Math.min(fundo, 11), 1, Integer::sum);
			}
			QuartelEDelegacia.Retangulo pq = QuartelEDelegacia.patioDeTrasDoQuartel(b, vb);
			if (pq != null) {
				patiosDoQuartel++;
				assertDentroELivre(b, vb, pq, 1, 2, 0.7, "o pátio do quartel");
			}
			if (k < 60) {
				Predio p = predio(Tipo.PRESIDIO, k);
				Volume vp = Arquiteto.projetar(p, List.of());
				presidios++;
				QuartelEDelegacia.Retangulo ad = QuartelEDelegacia.administracaoDoPresidio(p, vp);
				if (ad != null) {
					administracoes++;
					assertDentroELivre(p, vp, ad, 1, 2, 0.6, "a administração");
				}
				QuartelEDelegacia.Retangulo rv = QuartelEDelegacia.revistaDoPresidio(p, vp);
				if (rv != null) {
					revistas++;
					assertDentroELivre(p, vp, rv, 1, 2, 0.6, "a revista");
				}
				for (QuartelEDelegacia.Retangulo pv : QuartelEDelegacia.pavilhoesDoPresidio(p, vp)) {
					pavilhoes++;
					assertDentroELivre(p, vp, pv, 1, 1, 0.0, "o pavilhão");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a base 11: %d pátios de delegacia em 240, %d baias em %d quartéis (%d de 9 ou mais de fundo), %d pátios de "
				+ "quartel; nos %d presídios, %d administrações, %d revistas, %d pavilhões%n", patios, baias, quarteis, baiasDeCaminhao, patiosDoQuartel,
				presidios, administracoes, revistas, pavilhoes);
		System.out.printf(Locale.ROOT, "[medida] as baias livres por quartel: %s; o fundo livre de cada baia (da porta ao 1º obstáculo: a escada, o poste "
				+ "de descida, o entulho): %s%n", porQuartel, fundos);
		// o desenho tem 2 ou 3 baias (o escritório do lado não é baia); o entulho do estrago fecha algumas: a maioria fica com 2 ou mais
		int comDuas = 0;
		for (Map.Entry<Integer, Integer> e : porQuartel.entrySet()) {
			assertTrue(e.getKey() <= 3, "um quartel com " + e.getKey() + " baias (o desenho tem 2 ou 3)");
			comDuas += e.getKey() >= 2 ? e.getValue() : 0;
		}
		assertTrue(comDuas > quarteis * 0.6, "os quartéis com 2 baias livres ou mais: " + comDuas + " de " + quarteis);
		// o fundo de 9 (o caminhão inteiro) é a baia sem nada até a parede do fundo; o entulho do estrago encurta as outras
		assertTrue(baias > quarteis * 3 / 2 && baiasDeCaminhao > quarteis / 5, "as baias: " + baias + ", de caminhão " + baiasDeCaminhao);
		assertTrue(patios > 200 && administracoes > presidios / 2 && revistas > presidios / 2 && pavilhoes >= presidios);
	}

	/** O retângulo cabe no lote, o chão firme em toda célula e, de y0 a y1, ao menos a fração 'livre' das células sem nada (o ar). */
	private static void assertDentroELivre(Predio p, Volume v, QuartelEDelegacia.Retangulo r, int y0, int y1, double livre, String o) {
		assertNotNull(r);
		assertTrue(r.x0() >= p.x0() && r.x1() <= p.x1() && r.z0() >= p.z0() && r.z1() <= p.z1(), o + " fora do lote: " + r);
		assertTrue(r.x1() >= r.x0() && r.z1() >= r.z0(), o + " vazio");
		int celulas = 0;
		int livres = 0;
		for (int x = r.x0(); x <= r.x1(); x++) {
			for (int z = r.z0(); z <= r.z1(); z++) {
				celulas++;
				Peca chao = v.em(x - p.x0(), 0, z - p.z0());
				assertTrue(chao.solida(), o + ": sem chão em " + x + "," + z);
				boolean ar = true;
				for (int y = y0; y <= y1; y++) {
					ar &= !v.em(x - p.x0(), y, z - p.z0()).solida();
				}
				livres += ar ? 1 : 0;
			}
		}
		assertTrue(livres >= livre * celulas, o + ": só " + livres + " de " + celulas + " livres");
	}
}
