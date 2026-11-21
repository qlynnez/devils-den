package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.noite.JanelaDaNoite;
import com.devilsden.criaturas.noite.MenteDaNoite;
import com.devilsden.criaturas.noite.MenteDaNoite.Olhar;
import com.devilsden.criaturas.noite.MenteDaNoite.Papel;
import com.devilsden.criaturas.noite.MenteDaNoite.Pedido;
import com.devilsden.criaturas.noite.MenteDaNoite.Tipo;
import com.devilsden.criaturas.noite.MenteDaNoite.Vaga;
import com.devilsden.criaturas.noite.MenteDaNoite.VagaVista;
import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.PlanoDaNoite;
import com.devilsden.criaturas.noite.Sorte;

import org.junit.jupiter.api.Test;

/**
 * AS 1.000 NOITES por degrau (a V5, pacote 1, 20/11/2026; o pedido da V5, 4.14): a mente do diretor rodada sem o jogo, num mundo de brinquedo
 * (a criatura nasce onde o diretor pede, chega a 5 blocos/s, bate, às vezes é atordoada, às vezes perde o jogador, às vezes some do mundo; o
 * jogador às vezes morre). Confere as faixas da lista da V5: os sinais, os vultos, as caçadas por degrau, o nascer só na janela, a caçada que
 * não para, a graça, o Pacífico e o salto do relógio. Nenhum teste afirma tempo. E a prova da M7 (a revisão independente, 21/11/2026): o
 * vento da caçada nas ~80% e nunca na silenciosa, com o CSV.
 */
class MilNoitesTest {
	static final int NOITES = 1000;

	/** O que uma noite simulada mostrou. */
	static final class Noite {
		MenteDaNoite mente;
		boolean pego;
		int caçadorasNascidas;
		int ensinos;
		int enterrosForaDaHora;
		int pedidosNoPacifico;
		int atrasados;
		final List<Integer> horasDosSinais = new ArrayList<>();
		final List<Integer> horasDosFalsos = new ArrayList<>();
		int primeiroSinal = -1;
		/** Os Medos pedidos pelo aviso e pela caçada perto (o vento da S2). */
		int medosDoAviso;
		int medosDaCacada;
		/** O nível do 1º aviso da caçada (0: sem o Medo). */
		float nivelDoAviso = -1F;
	}

	/** A criatura de brinquedo de uma vaga. */
	static final class Toy {
		boolean viva;
		Fase fase = Fase.ESPREITA;
		double dist;
		int mudaEm;
		boolean enterrando;
		Papel papel;
	}

	static Noite simular(long semente, int degrau, int dificuldade, boolean pesada, double chanceDeMorrer, int saltoDe, int saltoPara,
			boolean pacifico) {
		return simular(semente, degrau, dificuldade, pesada, chanceDeMorrer, saltoDe, saltoPara, pacifico, false);
	}

	/** A noite simulada; {@code silenciosa}: as caçadoras da noite são a silenciosa (o diretor diz antes do aviso; a vista também). */
	static Noite simular(long semente, int degrau, int dificuldade, boolean pesada, double chanceDeMorrer, int saltoDe, int saltoPara,
			boolean pacifico, boolean silenciosa) {
		PlanoDaNoite plano = PlanoDaNoite.gerar(semente, degrau, dificuldade, pesada);
		MenteDaNoite m = new MenteDaNoite(plano, false);
		m.silenciosasPor(v -> silenciosa && v.cacadora());
		Sorte s = new Sorte(semente * 31 + 7);
		Toy[] toys = new Toy[Vaga.values().length];
		for (int i = 0; i < toys.length; i++) {
			toys[i] = new Toy();
		}
		Noite n = new Noite();
		n.mente = m;
		float vidaPerdida = 0F;
		boolean quase = false;
		for (int r = ParametrosDaNoite.MENTE_DE; r <= JanelaDaNoite.FIM; r += 20) {
			if (saltoDe > 0 && r >= saltoDe && r < saltoPara) {
				r = saltoPara;
			}
			VagaVista[] vv = new VagaVista[toys.length];
			int cacadoras = 0;
			boolean viuPerto = false;
			for (int i = 0; i < toys.length; i++) {
				Toy t = toys[i];
				if (t.viva) {
					boolean vista = t.dist < 40 && s.chance(0.5);
					vv[i] = new VagaVista(true, t.fase, t.dist, vista, t.fase == Fase.CACA, t.dist < 20 || s.chance(0.3),
							silenciosa && Vaga.values()[i].cacadora());
					viuPerto |= vista && t.dist < 16;
					if (Vaga.values()[i].cacadora()) {
						cacadoras++;
					}
				} else {
					vv[i] = VagaVista.NENHUMA;
				}
			}
			Olhar o = new Olhar(r, pacifico, true, true, vidaPerdida, false, quase, viuPerto, 3, cacadoras, vv);
			vidaPerdida = 0F;
			quase = false;
			List<Pedido> pedidos = new ArrayList<>(m.passo(o));
			// o mundo de brinquedo
			for (Pedido p : pedidos) {
				aplicar(n, p, toys, r, s, pacifico);
			}
			for (int i = 0; i < toys.length; i++) {
				Toy t = toys[i];
				if (!t.viva) {
					continue;
				}
				if (t.enterrando) {
					if (r >= t.mudaEm) {
						t.viva = false;
					}
					continue;
				}
				if (r >= JanelaDaNoite.CAVAR_INICIO) {
					// o diretor (a V0) enterra todas no fim da noite
					t.enterrando = true;
					t.mudaEm = r + 40;
					continue;
				}
				switch (t.fase) {
					case EMERGINDO -> {
						if (r >= t.mudaEm) {
							t.fase = t.papel == Papel.ESPREITADORA ? Fase.ESPREITA : Fase.CACA;
						}
					}
					case CACA -> {
						t.dist = Math.max(1.5, t.dist - 5.0);
						if (t.dist <= 2.5) {
							if (s.chance(0.5)) {
								vidaPerdida += 3F;
								if (s.chance(chanceDeMorrer)) {
									List<Pedido> g = m.pego(r, "o golpe");
									n.pego = true;
									for (Pedido p : g) {
										aplicar(n, p, toys, r, s, pacifico);
									}
								}
							} else {
								quase = true;
							}
							if (s.chance(0.15)) {
								t.fase = Fase.ATORDOADA;
								t.mudaEm = r + 120;
								t.dist += 3;
							} else if (s.chance(0.05)) {
								t.fase = Fase.PROCURA;
								t.dist += 12;
							}
						}
					}
					case ATORDOADA -> {
						if (r >= t.mudaEm) {
							t.fase = Fase.CACA;
						}
					}
					default -> {
					}
				}
				if (s.chance(0.002) && Vaga.values()[i].cacadora()) {
					// o chunk dela descarregou (o jogador correu longe)
					t.viva = false;
				}
			}
		}
		return n;
	}

	static void aplicar(Noite n, Pedido p, Toy[] toys, int r, Sorte s, boolean pacifico) {
		if (pacifico && p.tipo() != Tipo.MEDO) {
			n.pedidosNoPacifico++;
		}
		if (p.tipo() == Tipo.MEDO && p.porque().startsWith("o aviso")) {
			n.medosDoAviso++;
		}
		if (p.tipo() == Tipo.MEDO && p.porque().startsWith("a caçada")) {
			n.medosDaCacada++;
		}
		if (p.tipo() == Tipo.SINAL && p.vaga() != null && n.nivelDoAviso < 0F) {
			n.nivelDoAviso = p.nivel();
		}
		switch (p.tipo()) {
			case SINAL, SINAL_FALSO -> {
				n.horasDosSinais.add(r);
				if (n.primeiroSinal < 0) {
					n.primeiroSinal = r;
				}
				if (p.tipo() == Tipo.SINAL_FALSO) {
					n.horasDosFalsos.add(r);
				}
			}
			case NASCER -> {
				Toy t = toys[p.vaga().ordinal()];
				t.viva = true;
				t.enterrando = false;
				t.papel = p.papel();
				t.dist = 24 + s.entre(0.0, 40.0);
				t.fase = Fase.EMERGINDO;
				t.mudaEm = r + 60;
				if (p.papel() != Papel.ESPREITADORA && p.papel() != Papel.ENSINO) {
					n.caçadorasNascidas++;
				}
				if (p.papel() == Papel.ENSINO) {
					n.ensinos++;
				}
			}
			case ENTERRAR -> {
				Toy t = toys[p.vaga().ordinal()];
				if (t.viva) {
					t.enterrando = true;
					t.mudaEm = r + 40;
				}
				boolean fora = r < JanelaDaNoite.CAVAR_INICIO && p.papel() == Papel.CACADORA && !p.porque().startsWith("a graça");
				if (fora) {
					n.enterrosForaDaHora++;
				}
			}
			case CONTER -> {
				Toy t = toys[p.vaga().ordinal()];
				t.fase = Fase.PROCURA;
				t.dist = Math.max(t.dist, 28);
			}
			case SOLTAR -> toys[p.vaga().ordinal()].fase = Fase.CACA;
			case PISTA -> {
				Toy t = toys[p.vaga().ordinal()];
				if (s.chance(0.6)) {
					t.fase = Fase.CACA;
				}
			}
			default -> {
			}
		}
	}

	static long semente(int degrau, int noite) {
		return Genomas.mistura(0x5EED_0000L + degrau * 1_000_003L + noite);
	}

	@Test
	void osSinaisOsVultosEAsCacadasPorDegrau() {
		for (int degrau = 1; degrau <= 9; degrau++) {
			int comCacada = 0;
			int espreitas = 0;
			for (int k = 0; k < NOITES; k++) {
				Noite n = simular(semente(degrau, k), degrau, ParametrosDaNoite.NORMAL, false, 0.0, 0, 0, false);
				MenteDaNoite.Contagem c = n.mente.contagem;
				String onde = "degrau " + degrau + ", noite " + k + ": " + n.mente.plano.resumo();
				assertTrue(c.sinais >= ParametrosDaNoite.SINAIS_MIN && c.sinais <= ParametrosDaNoite.SINAIS_MAX, "os sinais " + c.sinais + "; " + onde);
				assertTrue(c.vultos >= 1 && c.vultos <= 3, "os vultos " + c.vultos + " (pulados " + c.vultosPulados + "); " + onde);
				assertEquals(0, c.nascerForaDaJanela, "nasceu fora da janela; " + onde);
				assertEquals(0, n.enterrosForaDaHora, "a caçada parou antes do amanhecer; " + onde);
				int primeira = n.primeiroSinal - JanelaDaNoite.CACADAS_INICIO;
				int[] faixa = degrau <= 2 ? new int[] { 60, 150 } : new int[] { 30, 90 };
				assertTrue(primeira >= faixa[0] * 20 && primeira <= faixa[1] * 20, "a 1ª pista a " + primeira / 20 + " s; " + onde);
				for (int i = 1; i < n.horasDosFalsos.size(); i++) {
					assertTrue(n.horasDosFalsos.get(i) - n.horasDosFalsos.get(i - 1) >= ParametrosDaNoite.FALSO_ENTRE_MIN,
							"dois alarmes falsos a < 120 s: " + n.horasDosFalsos + "; " + onde);
				}
				if (degrau == 1) {
					assertEquals(1, c.revelacoes, "a revelação da N1; " + onde);
					// o pedido de nascer se repete se ela não está no mundo 15 s depois (o brinquedo a faz sumir às vezes); o ensino acaba uma vez só
					assertTrue(n.ensinos >= 1, "a caçada de ensino da N1; " + onde);
					assertTrue(c.ensinos <= 1, "o ensino acabou " + c.ensinos + " vezes; " + onde);
					assertEquals(0, n.caçadorasNascidas, "caçada de verdade na N1; " + onde);
				} else {
					assertEquals(0, c.revelacoes, "a revelação fora da N1; " + onde);
					assertEquals(0, n.ensinos, "o ensino fora da N1; " + onde);
				}
				if (n.caçadorasNascidas > 0) {
					comCacada++;
				}
				if (n.mente.plano.espreita != PlanoDaNoite.SEM) {
					espreitas++;
				}
				if (degrau >= 3) {
					assertTrue(n.caçadorasNascidas >= ParametrosDaNoite.degrau(degrau).cacadoras(), "as caçadoras: " + n.caçadorasNascidas + "; " + onde);
				}
			}
			if (degrau == 2) {
				assertTrue(comCacada >= 650 && comCacada <= 750, "a N2 com caçada em " + comCacada + " de 1.000");
			} else if (degrau >= 3) {
				assertEquals(NOITES, comCacada, "o degrau " + degrau + " sem caçada");
			}
			assertEquals(degrau >= 5 ? NOITES : 0, espreitas, "a espreitadora no degrau " + degrau);
		}
	}

	@Test
	void oFacilTemMenosCacadasEOPacificoNenhuma() {
		int comCacada = 0;
		for (int k = 0; k < NOITES; k++) {
			Noite n = simular(semente(22, k), 2, ParametrosDaNoite.FACIL, false, 0.0, 0, 0, false);
			if (n.caçadorasNascidas > 0) {
				comCacada++;
			}
			Noite p = simular(semente(23, k), 5, ParametrosDaNoite.NORMAL, false, 0.0, 0, 0, true);
			assertEquals(0, p.pedidosNoPacifico, "pedidos no Pacífico");
			assertEquals(0, p.mente.contagem.pedidosDeNascer, "nascer no Pacífico");
		}
		assertTrue(comCacada >= 440 && comCacada <= 540, "o Fácil na N2: " + comCacada + " de 1.000 (0,7 × 0,7)");
	}

	@Test
	void aNoitePesadaTemMaisUmaCacadoraEOPressagio() {
		for (int k = 0; k < 200; k++) {
			Noite n = simular(semente(44, k), 4, ParametrosDaNoite.NORMAL, true, 0.0, 0, 0, false);
			assertEquals(2, n.mente.plano.cacadas.size(), "a pesada da N4 com 2 caçadoras");
			assertEquals(1, n.mente.contagem.pressagios, "o presságio");
			Noite oito = simular(semente(48, k), 8, ParametrosDaNoite.NORMAL, true, 0.0, 0, 0, false);
			assertEquals(3, oito.mente.plano.cacadas.size(), "a pesada da N8 com 3 caçadoras");
			Noite tres = simular(semente(43, k), 3, ParametrosDaNoite.NORMAL, true, 0.0, 0, 0, false);
			assertFalse(tres.mente.plano.pesada, "pesada antes da N4");
		}
	}

	@Test
	void depoisDaGracaSoSinais() {
		int pegos = 0;
		for (int k = 0; k < NOITES; k++) {
			Noite n = simular(semente(55, k), 5, ParametrosDaNoite.NORMAL, false, 0.2, 0, 0, false);
			if (!n.pego) {
				continue;
			}
			pegos++;
			assertTrue(n.mente.graca(), "a graça não ficou");
			assertEquals(0, n.enterrosForaDaHora, "a caçadora enterrada antes da graça");
		}
		assertTrue(pegos > 100, "poucas noites com o jogador pego: " + pegos);
		// depois do pego, nenhum nascer: a mente refeita com a graça não pede nada além de sinais
		PlanoDaNoite plano = PlanoDaNoite.gerar(semente(56, 1), 6, ParametrosDaNoite.NORMAL, false);
		MenteDaNoite m = new MenteDaNoite(plano, true);
		VagaVista[] nada = new VagaVista[Vaga.values().length];
		java.util.Arrays.fill(nada, VagaVista.NENHUMA);
		for (int r = ParametrosDaNoite.MENTE_DE; r <= JanelaDaNoite.FIM; r += 20) {
			for (Pedido p : m.passo(new Olhar(r, false, true, true, 0F, false, false, false, 3, 0, nada))) {
				assertTrue(p.tipo() == Tipo.SINAL_FALSO || p.tipo() == Tipo.CHAMADO || p.tipo() == Tipo.MEDO, "na graça: " + p);
			}
		}
	}

	@Test
	void oSaltoDoRelogioNaoDisparaEmRajada() {
		for (int k = 0; k < 300; k++) {
			Noite n = simular(semente(66, k), 4, ParametrosDaNoite.NORMAL, false, 0.0, 14_000, 20_000, false);
			MenteDaNoite.Contagem c = n.mente.contagem;
			// no segundo do salto, no máximo um sinal (o do próprio segundo)
			int noSalto = 0;
			for (int h : n.horasDosSinais) {
				if (h == 20_000) {
					noSalto++;
				}
			}
			assertTrue(noSalto <= 2, "sinais em rajada no salto: " + noSalto + " (" + n.horasDosSinais + ")");
			assertEquals(0, c.nascerForaDaJanela, "nasceu fora da janela");
		}
	}

	@Test
	void aPistaEOIntervaloDosados() {
		assertEquals(ParametrosDaNoite.PISTA_PERTO, MenteDaNoite.raioDaPista(0F), 1e-9);
		assertEquals(ParametrosDaNoite.PISTA_LONGE, MenteDaNoite.raioDaPista(100F), 1e-9);
		assertEquals(18.0, MenteDaNoite.raioDaPista(50F), 1e-9);
		assertEquals(ParametrosDaNoite.PISTA_LONGE, MenteDaNoite.raioDaPista(500F), 1e-9);
	}

	/**
	 * A PROVA DA M7 (a revisão independente, 21/11/2026: o achado 0 do pedaço "som"; a crítica do terror, M7: "um aviso que nunca falha vira
	 * radar"): em 2.000 noites da N3 (uma caçadora), a fatia das caçadas em que o vento cai com ela perto fica em ~80% (as que tiraram o Medo
	 * do aviso), e a silenciosa (~8% das noites aqui) nunca tem o vento, nem no aviso nem perto. O CSV (uma linha por noite) vai para
	 * {@code $DEVILSDEN_BUILD/m7/vento-das-cacadas.csv}, quando a pasta é dada.
	 */
	@Test
	void aProvaDaM7OVentoNasOitentaENuncaNaSilenciosa() {
		StringBuilder csv = new StringBuilder("noite,semente,silenciosa,medo_do_aviso_no_plano,nivel_do_aviso,medos_do_aviso,vento_da_cacada,"
				+ "medos_da_cacada\n");
		int normais = 0;
		int normaisComVento = 0;
		int silenciosas = 0;
		int silenciosasComVento = 0;
		int silenciosasComAviso = 0;
		int vintePorCentoComVento = 0;
		for (int k = 0; k < 2 * NOITES; k++) {
			long semente = semente(77, k);
			boolean silenciosa = Long.remainderUnsigned(Genomas.mistura(semente ^ 0x5113_0000L), 100) < 8;
			Noite n = simular(semente, 3, ParametrosDaNoite.NORMAL, false, 0.0, 0, 0, false, silenciosa);
			if (n.caçadorasNascidas == 0) {
				continue;
			}
			boolean doPlano = n.mente.plano.cacadas.get(0).comMedo();
			boolean vento = n.medosDaCacada > 0;
			csv.append(String.format(Locale.ROOT, "%d,%d,%s,%s,%.2f,%d,%s,%d%n", k, semente, silenciosa, doPlano, n.nivelDoAviso, n.medosDoAviso, vento,
					n.medosDaCacada));
			if (silenciosa) {
				silenciosas++;
				if (vento) {
					silenciosasComVento++;
				}
				if (n.medosDoAviso > 0 || n.nivelDoAviso > 0F) {
					silenciosasComAviso++;
				}
			} else {
				normais++;
				if (vento) {
					normaisComVento++;
				}
				if (vento && !doPlano) {
					vintePorCentoComVento++;
				}
			}
		}
		String bd = System.getenv("DEVILSDEN_BUILD");
		if (bd != null && !bd.isBlank()) {
			try {
				Path pasta = Path.of(bd, "m7");
				Files.createDirectories(pasta);
				Files.writeString(pasta.resolve("vento-das-cacadas.csv"), csv.toString(), StandardCharsets.UTF_8);
			} catch (IOException e) {
				System.out.println("[m7] o CSV não gravou: " + e);
			}
		}
		double fatia = normaisComVento / (double) normais;
		System.out.println(String.format(Locale.ROOT, "[m7] %d caçadas comuns, o vento perto em %d (%.1f%%); %d silenciosas, o vento em %d, o aviso em %d",
				normais, normaisComVento, 100.0 * fatia, silenciosas, silenciosasComVento, silenciosasComAviso));
		assertTrue(silenciosas >= 100, "poucas silenciosas na prova: " + silenciosas);
		assertTrue(fatia >= 0.75 && fatia <= 0.85, String.format(Locale.ROOT, "o vento da caçada perto em %.1f%% das comuns (o padrão: ~80%%)",
				100.0 * fatia));
		assertEquals(0, vintePorCentoComVento, "o vento da caçada nas que não tiraram o Medo do aviso");
		assertEquals(0, silenciosasComVento, "o vento da caçada perto na silenciosa");
		assertEquals(0, silenciosasComAviso, "o Medo do aviso na silenciosa");
	}
}
