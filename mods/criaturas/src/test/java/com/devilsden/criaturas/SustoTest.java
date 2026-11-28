package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.goals.caca.JeitoDaCaca;
import com.devilsden.criaturas.goals.caca.CenaDoSusto;
import com.devilsden.criaturas.goals.caca.CenaDoSusto.Lado;
import com.devilsden.criaturas.noite.ContextoDaNoite;
import com.devilsden.criaturas.noite.MenteDaNoite;
import com.devilsden.criaturas.noite.MenteDaNoite.Papel;
import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.ParametrosDoSusto;
import com.devilsden.criaturas.noite.PlanoDaNoite;
import com.devilsden.criaturas.percepcao.Percepcao;
import com.devilsden.nucleo.Medo;

import org.junit.jupiter.api.Test;

/**
 * O SUSTO QUE MATA NO ESCURO, sem o jogo (a J3, 26/11/2026; o pedido da J3, a seção 5 "As provas"): o escuro (a luz 0, 3, 4, 7 e 8; as mãos,
 * a tocha de redstone), a permissão do diretor (o ensino, as encenadas, a criatura sem diretor), a cena pela semente (os lados: a FRENTE, as
 * COSTAS e DE BAIXO; o DO ALTO nunca, nas duas, desde o peso 0 da 3ª rodada; as faixas; a mesma semente, a mesma cena), a cor do emissivo e o
 * silêncio na conta da mente. O resto (a meta no mundo, a morte, a graça, a rede)
 * é dos GameTests ({@code GameTestsSusto}, no dev); a cena na tela, da rodada no cliente.
 */
class SustoTest {
	static final int SEMENTES = 10_000;

	@Test
	void oEscuro() {
		// a luz de BLOCO nos olhos: até 3 é o escuro; o céu da noite não entra
		assertTrue(Percepcao.semLuz(0, 0), "a luz 0");
		assertTrue(Percepcao.semLuz(3, 0), "a luz 3 (a tocha a 11 blocos)");
		assertFalse(Percepcao.semLuz(4, 0), "a luz 4 (a tocha a 10 blocos) protege");
		assertFalse(Percepcao.semLuz(7, 0), "a luz 7");
		assertFalse(Percepcao.semLuz(8, 0), "a luz 8");
		assertFalse(Percepcao.semLuz(15, 0), "a luz 15");
		// as mãos: o que acende no facho (≥ 8); a tocha de redstone (7) não conta
		assertFalse(Percepcao.semLuz(0, 14), "a tocha na mão");
		assertFalse(Percepcao.semLuz(0, 15), "a lanterna na mão");
		assertFalse(Percepcao.semLuz(0, 10), "a tocha das almas na mão");
		assertFalse(Percepcao.semLuz(0, 8), "a borda do facho (8)");
		assertTrue(Percepcao.semLuz(0, 7), "a tocha de redstone (7) não é luz");
		assertTrue(Percepcao.semLuz(3, 7), "a luz 3 e a tocha de redstone");
		// a mesma régua do facho e do escuro da visão
		assertEquals(Percepcao.LUZ_NA_MAO_MIN, 8);
		assertEquals(Percepcao.ESCURO_ATE, 3);
		for (int luz = 0; luz <= 15; luz++) {
			for (int mao = 0; mao <= 15; mao++) {
				assertEquals(luz <= 3 && mao < 8, Percepcao.semLuz(luz, mao), luz + "/" + mao);
			}
		}
	}

	@Test
	void aPermissao() {
		// a criatura sem diretor (o /summon, os GameTests da V4): a N3, assusta
		assertTrue(ContextoDaNoite.podeAssustar((ContextoDaNoite.Contexto) null), "sem diretor");
		// o ensino assusta desde a 1ª noite (a decisão do dono); as encenadas nunca
		Map<Papel, Boolean> esperado = new EnumMap<>(Papel.class);
		esperado.put(Papel.ENSINO, true);
		esperado.put(Papel.CACADORA, true);
		esperado.put(Papel.ESPREITADORA, true);
		esperado.put(Papel.VULTO, false);
		esperado.put(Papel.REVELACAO, false);
		for (Papel p : Papel.values()) {
			for (int noite = 1; noite <= 9; noite++) {
				ContextoDaNoite.Contexto x = new ContextoDaNoite.Contexto(null, MenteDaNoite.Vaga.PRINCIPAL, p, noite, false, ParametrosDaNoite.NORMAL);
				assertEquals(esperado.get(p), x.susto, p + " na N" + noite);
				assertEquals(esperado.get(p), ContextoDaNoite.podeAssustar(x), p + " na N" + noite);
			}
		}
		// a N1 do ensino: o susto vale, e a trava da vida dos golpes segue (o golpe do ensino nunca tira o último ponto)
		ContextoDaNoite.Contexto ensino = new ContextoDaNoite.Contexto(null, MenteDaNoite.Vaga.PRINCIPAL, Papel.ENSINO, 1, false,
				ParametrosDaNoite.NORMAL);
		ensino.golpeMaximo = 3.0F;
		ensino.golpesMaximos = 3;
		assertTrue(ContextoDaNoite.podeAssustar(ensino));
		assertEquals(0.5F, ContextoDaNoite.golpe(ensino, 3.0F, 1.5F, 1.0F), 1e-6F, "a trava da vida do golpe do ensino na N1");
	}

	@Test
	void aCenaPelaSemente() {
		Random r = new Random(20261126L);
		for (boolean escala : new boolean[] {false, true}) {
			Map<Lado, Integer> lados = new EnumMap<>(Lado.class);
			Set<Integer> avisos = new HashSet<>();
			Set<Integer> sustos = new HashSet<>();
			int[] impactos = new int[CenaDoSusto.VARIANTES];
			int[] chiados = new int[CenaDoSusto.VARIANTES];
			for (int i = 0; i < SEMENTES; i++) {
				long semente = CenaDoSusto.semente(r.nextLong(), r.nextInt(1_000_000), r.nextLong(), r.nextLong());
				CenaDoSusto x = CenaDoSusto.de(semente, escala);
				assertEquals(x, CenaDoSusto.de(semente, escala), "a mesma semente, a mesma cena");
				lados.merge(x.lado(), 1, Integer::sum);
				assertTrue(x.aviso() >= ParametrosDoSusto.AVISO_MIN && x.aviso() <= ParametrosDoSusto.AVISO_MAX, "o aviso " + x.aviso());
				assertTrue(x.susto() >= ParametrosDoSusto.SUSTO_MIN && x.susto() <= ParametrosDoSusto.SUSTO_MAX, "o susto " + x.susto());
				assertTrue(x.puxao() >= ParametrosDoSusto.PUXAO_MIN && x.puxao() <= ParametrosDoSusto.PUXAO_MAX, "o puxão " + x.puxao());
				assertTrue(x.tremor() >= ParametrosDoSusto.TREMOR_MIN && x.tremor() <= ParametrosDoSusto.TREMOR_MAX, "o tremor " + x.tremor());
				assertTrue(x.vinhetaDesde() >= 0.0F && x.vinhetaDesde() < 0.36F, "a vinheta " + x.vinhetaDesde());
				assertTrue(x.tomDoImpacto() >= 0.85F && x.tomDoImpacto() <= 1.08F && x.tomDoChiado() >= 0.9F && x.tomDoChiado() <= 1.15F);
				impactos[x.impacto()]++;
				chiados[x.chiado()]++;
				avisos.add(x.aviso());
				sustos.add(x.susto());
				// a inclinação pelo lado: de baixo, para baixo; do alto, para cima; e a câmera acaba no rosto dela
				switch (x.lado()) {
					case DE_BAIXO -> assertTrue(x.inclinacao() >= 10.0F && x.inclinacao() <= 20.0F, "de baixo " + x.inclinacao());
					case DO_ALTO -> assertTrue(x.inclinacao() <= -10.0F && x.inclinacao() >= -20.0F, "do alto " + x.inclinacao());
					default -> assertTrue(Math.abs(x.inclinacao()) <= 4.0F, x.lado() + " " + x.inclinacao());
				}
				assertEquals(x.lado() == Lado.DE_BAIXO ? x.susto() / 2 : 0, x.dePeDesde());
				// o lado no mundo: a FRENTE com ela atrás dele vira as COSTAS; o resto da cena não muda
				Lado mundo = CenaDoSusto.ladoNoMundo(x.lado(), 150.0);
				assertEquals(x.lado() == Lado.FRENTE ? Lado.COSTAS : x.lado(), mundo);
				CenaDoSusto y = x.comLado(mundo);
				assertEquals(x.susto(), y.susto());
				assertEquals(x.impacto(), y.impacto());
				assertEquals(x.semente(), y.semente());
				assertEquals(x.lado(), CenaDoSusto.ladoNoMundo(x.lado(), 60.0), "de frente, o lado pedido fica");
			}
			for (Lado l : Lado.values()) {
				int n = lados.getOrDefault(l, 0);
				if (l == Lado.DO_ALTO) {
					// fora do sorteio desde a 3ª rodada (28/11/2026): a câmera para cima, sem ela lá em cima, olhava por cima dela
					assertEquals(0, n, "o DO ALTO no sorteio" + (escala ? " (a que escala)" : ""));
				} else {
					assertTrue(n > SEMENTES / 10, l + " quase nunca: " + n + (escala ? " (a que escala)" : ""));
				}
			}
			assertEquals(ParametrosDoSusto.AVISO_MAX - ParametrosDoSusto.AVISO_MIN + 1, avisos.size(), "o aviso varia em toda a faixa");
			assertEquals(ParametrosDoSusto.SUSTO_MAX - ParametrosDoSusto.SUSTO_MIN + 1, sustos.size(), "o susto varia em toda a faixa");
			for (int k = 0; k < CenaDoSusto.VARIANTES; k++) {
				assertTrue(impactos[k] > SEMENTES / 6 && chiados[k] > SEMENTES / 6, "a variante " + k + " do som quase nunca");
			}
			System.out.printf(Locale.ROOT, "[J3] a cena em %d sementes%s: os lados %s%n", SEMENTES, escala ? " (a que escala)" : "", lados);
		}
		// a semente mistura a criatura, o tique e a vítima: trocar qualquer um troca a cena
		long a = CenaDoSusto.semente(1L, 100L, 2L, 3L);
		assertFalse(a == CenaDoSusto.semente(9L, 100L, 2L, 3L) || a == CenaDoSusto.semente(1L, 101L, 2L, 3L)
				|| a == CenaDoSusto.semente(1L, 100L, 7L, 3L), "a semente da cena não mistura tudo");
	}

	@Test
	void aCorDoEmissivo() {
		// a tinta nominal da pele (0,25) e as pontas (0,21 a 0,28), com o quente do gene (o vermelho acima, o azul abaixo)
		float[][] tintas = {{0.25F, 0.25F, 0.25F}, {0.28F, 0.26F, 0.24F}, {0.21F, 0.21F, 0.22F}};
		// o que o Devils Den Shaders faz no emissivo (a 4ª rodada, 28/11/2026: R57 G54 B52 no Mínimo, R77 G50 B38 no Ultra)
		double[] shader = {77.0 / 57.0, 50.0 / 54.0, 38.0 / 52.0};
		for (float[] t : tintas) {
			float[] sem = ParametrosDoSusto.corDoEmissivo(t[0], t[1], t[2], 1.0F, false);
			float[] com = ParametrosDoSusto.corDoEmissivo(t[0], t[1], t[2], 1.0F, true);
			for (int i = 0; i < 3; i++) {
				assertEquals(t[i] * ParametrosDoSusto.EMISSIVO, sem[i], 1e-6F, "sem o shader, a pele × o emissivo");
				assertTrue(com[i] >= 0.0F && com[i] <= 1.0F, "o canal no intervalo");
			}
			// o que sai na tela com o shader: a cor compensada × o que o shader faz; o mesmo carvão do Mínimo (os canais e a luma a ±8%)
			double[] tela = {com[0] * shader[0], com[1] * shader[1], com[2] * shader[2]};
			double lumaSem = 0.299 * sem[0] + 0.587 * sem[1] + 0.114 * sem[2];
			double lumaTela = 0.299 * tela[0] + 0.587 * tela[1] + 0.114 * tela[2];
			assertEquals(1.0, lumaTela / lumaSem, 0.08, "a luma com o shader e a compensação");
			for (int i = 0; i < 3; i++) {
				assertEquals(1.0, tela[i] / sem[i], 0.08, "o canal " + i + " com o shader e a compensação");
			}
		}
		// a fração da cena: 0 apaga, a metade é a metade; e nunca passa de 1
		assertEquals(0.0F, ParametrosDoSusto.corDoEmissivo(0.25F, 0.25F, 0.25F, 0.0F, true)[0], 1e-6F);
		assertEquals(0.25F * ParametrosDoSusto.EMISSIVO * 0.5F, ParametrosDoSusto.corDoEmissivo(0.25F, 0.25F, 0.25F, 0.5F, false)[1], 1e-6F);
		assertEquals(1.0F, ParametrosDoSusto.corDoEmissivo(1.0F, 1.0F, 1.0F, 1.0F, true)[2], 1e-6F);
	}

	@Test
	void oSilencioNaContaDaMente() {
		PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(62L), 2, ParametrosDaNoite.NORMAL, false);
		MenteDaNoite m = new MenteDaNoite(plano, false);
		int r = 15_000;
		m.medoDoSusto(r, ParametrosDoSusto.MEDO_DO_SILENCIO, 80);
		assertEquals(1.0F, m.medoNoCliente(r), 1e-6F, "o silêncio na conta do cliente");
		assertEquals(1.0F, m.medoNoCliente(r + 80), 1e-6F, "segurado até o fim da cena");
		assertEquals(0.5F, m.medoNoCliente(r + 80 + Medo.MEIA_VIDA_TIQUES), 1e-4F, "e cai pela meia-vida do cliente, como os outros");
	}

	/**
	 * A GUARDA DA MIRA (a revisão independente, 28/11/2026): com a cabeça à frente do olho, a mira é a da cabeça; debaixo do olho ou além dele
	 * (a gigante, a cabeça pendurada), o giro fica no rumo dela (nunca vira para a nuca nem roda) e a inclinação para em 75°.
	 */
	/** As gigantes do roteiro {@code j3-susto} (a cena da guarda da mira): a cabeça pendurada e o tronco quebrado para a frente na cintura. */
	static final long GIGANTE_PENDURADA = 20_261_284L;
	static final long GIGANTE_QUEBRADA = 20_262_419L;

	@Test
	void aMiraDaCamera() {
		// ela a +z (o giro 0), o corpo a 1,2 bloco; o olho a 1,62
		float[] m = ParametrosDoSusto.mira(0.0, 1.62, 0.0, 0.0, 0.9, 0.6, 0.0, 1.2);
		assertEquals(0.0F, m[0], 1e-3F, "a cabeça à frente: o giro para ela");
		assertEquals((float) Math.toDegrees(Math.atan2(0.72, 0.6)), m[1], 1e-3F, "a cabeça à frente: a mira de verdade");
		assertEquals(0.6, ParametrosDoSusto.cabecaAFrente(0.0, 0.0, 0.0, 0.6, 0.0, 1.2), 1e-9);
		// a cabeça debaixo do olho e além dele, com um desvio de lado pequeno: o giro fica perto de 0 (nunca 180), a inclinação até 75
		for (double frente = 0.30; frente >= -0.80; frente -= 0.05) {
			for (double lado : new double[] {-0.05, 0.0, 0.05}) {
				for (double altura : new double[] {1.5, 0.9, 0.3, 0.0}) {
					float[] g = ParametrosDoSusto.mira(0.0, 1.62, 0.0, lado, altura, frente, 0.0, 1.2);
					float giro = ((g[0] % 360.0F) + 540.0F) % 360.0F - 180.0F;
					assertTrue(Math.abs(giro) <= 10.0F, String.format(Locale.ROOT, "o giro rodou: %.1f (a cabeça %.2f à frente, %.2f de lado)", giro,
							frente, lado));
					assertTrue(g[1] <= ParametrosDoSusto.MIRA_INCLINA && g[1] >= -ParametrosDoSusto.MIRA_INCLINA, "a inclinação " + g[1]);
				}
			}
		}
		// ela a −x (o giro 90 do jogo), a cabeça além do olho: o giro segue o rumo dela
		float[] w = ParametrosDoSusto.mira(5.0, 65.62, 5.0, 5.3, 64.4, 5.0, 3.8, 5.0);
		assertEquals(90.0F, ((w[0] % 360.0F) + 360.0F) % 360.0F, 1e-3F, "o rumo dela a −x");
		assertTrue(w[1] > 0.0F && w[1] <= ParametrosDoSusto.MIRA_INCLINA, "olhando para baixo, até 75: " + w[1]);
		assertTrue(Double.isNaN(ParametrosDoSusto.cabecaAFrente(0.0, 0.0, 0.3, 0.3, 0.0, 0.0)), "o corpo em cima do olho: sem rumo");
	}

	/**
	 * AS GIGANTES (a revisão independente, 28/11/2026): a escala de 1,30 a 1,40 sai em ~3% das sementes. As que atacam (sem a que espreita e a
	 * paciente) e não escalam, com a cabeça pendurada ou o tronco quebrado para a frente, são as da cena da gigante no roteiro {@code j3-susto}
	 * (a mira medida no cliente: a linha {@code [susto] a mira} no log): a {@link #GIGANTE_PENDURADA} e a {@link #GIGANTE_QUEBRADA}, conferidas
	 * aqui.
	 */
	@Test
	void asGigantes() {
		Genoma pendurada = Genomas.sortear(GIGANTE_PENDURADA);
		Genoma quebrada = Genomas.sortear(GIGANTE_QUEBRADA);
		for (Genoma g : new Genoma[] {pendurada, quebrada}) {
			JeitoDaCaca jeito = JeitoDaCaca.de(g);
			assertTrue(g.escala() >= 1.30F && !g.escalador() && jeito != JeitoDaCaca.QUE_ESPREITA && jeito != JeitoDaCaca.PACIENTE,
					"a gigante do roteiro: " + g.semente());
		}
		assertEquals(Genoma.Lugar.PENDURADA, pendurada.cabeca().lugar(), "a cabeça pendurada");
		assertTrue(quebrada.quebra().onde() != Genoma.Onde.NENHUMA && quebrada.quebra().direcao() == Genoma.Direcao.FRENTE
				&& quebrada.quebra().quanto() >= 90.0F, "o tronco quebrado para a frente");
		int gigantes = 0;
		int n = 20_000;
		StringBuilder achadas = new StringBuilder();
		int quantas = 0;
		for (long semente = 20_261_100L; semente < 20_261_100L + n; semente++) {
			Genoma g = Genomas.sortear(semente);
			if (g.escala() < 1.30F) {
				continue;
			}
			gigantes++;
			JeitoDaCaca jeito = JeitoDaCaca.de(g);
			boolean frente = g.quebra().onde() != Genoma.Onde.NENHUMA && g.quebra().direcao() == Genoma.Direcao.FRENTE;
			if (quantas < 6 && !g.escalador() && jeito != JeitoDaCaca.QUE_ESPREITA && jeito != JeitoDaCaca.PACIENTE
					&& (g.cabeca().lugar() == Genoma.Lugar.PENDURADA || frente)) {
				quantas++;
				achadas.append(String.format(Locale.ROOT, " %d (escala %.3f, %s, a cabeça %s, a quebra %s %s %.0f°, o pescoço %.1f px);", semente,
						g.escala(), jeito, g.cabeca().lugar(), g.quebra().onde(), g.quebra().direcao(), g.quebra().quanto(), g.cabeca().pescocoPx()));
			}
		}
		double fracao = gigantes / (double) n;
		System.out.printf(Locale.ROOT, "[J3] as gigantes (escala >= 1,30) em %d sementes: %.1f%%; as da cena:%s%n", n, 100.0 * fracao, achadas);
		assertTrue(fracao > 0.01 && fracao < 0.06, "a fração das gigantes: " + fracao);
		assertTrue(quantas > 0, "nenhuma gigante da cena");
	}
}
