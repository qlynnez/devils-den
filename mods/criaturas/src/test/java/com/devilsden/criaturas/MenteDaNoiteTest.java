package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.MaquinaDaCriatura;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.noite.ContextoDaNoite;
import com.devilsden.criaturas.noite.JanelaDaNoite;
import com.devilsden.criaturas.noite.LugarDeNascer;
import com.devilsden.criaturas.noite.MenteDaNoite;
import com.devilsden.criaturas.noite.MenteDaNoite.Estado;
import com.devilsden.criaturas.noite.MenteDaNoite.Olhar;
import com.devilsden.criaturas.noite.MenteDaNoite.Papel;
import com.devilsden.criaturas.noite.MenteDaNoite.Pedido;
import com.devilsden.criaturas.noite.MenteDaNoite.Tipo;
import com.devilsden.criaturas.noite.MenteDaNoite.Vaga;
import com.devilsden.criaturas.noite.MenteDaNoite.VagaVista;
import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.PlanoDaNoite;
import com.devilsden.criaturas.noite.TitulosDaNoite;

import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.Test;

/**
 * AS REGRAS DA MENTE, uma a uma (a V5, pacote 1, 20/11/2026; a lista da V5, V5-12, V5-14, V5-15, V5-18, V5-19, V5-25): as bordas do título, a
 * intensidade, a pista dosada, o Medo só na subida, a Escuridão só no auge e as duas da N8 que nunca chegam juntas. Sem o jogo. Os consertos
 * da revisão independente (21/11/2026): a mente refeita não repete a revelação nem o ensino e soma a caçada; o vento da caçada só nas ~80% e
 * nunca na silenciosa; o cone da tela nas decisões de tirar do mundo.
 */
class MenteDaNoiteTest {
	static VagaVista[] nenhuma() {
		VagaVista[] v = new VagaVista[Vaga.values().length];
		Arrays.fill(v, VagaVista.NENHUMA);
		return v;
	}

	static Olhar olhar(int r, VagaVista[] v, float vidaPerdida, boolean quase, boolean viuPerto) {
		return new Olhar(r, false, true, true, vidaPerdida, false, quase, viuPerto, 3, 0, v);
	}

	static List<Pedido> de(List<Pedido> l, Tipo t) {
		List<Pedido> o = new ArrayList<>();
		for (Pedido p : l) {
			if (p.tipo() == t) {
				o.add(p);
			}
		}
		return o;
	}

	@Test
	void aMesmaSementeDaAMesmaNoiteENuncaPertoDemais() {
		for (int k = 0; k < 200; k++) {
			long semente = Genomas.mistura(500L + k);
			int degrau = 1 + k % 9;
			PlanoDaNoite a = PlanoDaNoite.gerar(semente, degrau, ParametrosDaNoite.NORMAL, k % 7 == 0);
			PlanoDaNoite b = PlanoDaNoite.gerar(semente, degrau, ParametrosDaNoite.NORMAL, k % 7 == 0);
			assertEquals(a.resumo(), b.resumo(), "o plano mudou com a mesma semente");
			assertEquals(a.sinais, b.sinais, "os sinais mudaram com a mesma semente");
		}
		// o lugar de nascer da caçada e o do vulto nunca a menos de 16 blocos (a regra), e o da caçada a ≥ 24
		assertTrue(ParametrosDaNoite.NASCER_PERTO >= 24 && ParametrosDaNoite.NASCER_PERTO > ParametrosDaNoite.NUNCA_A_MENOS_DE);
		assertTrue(ParametrosDaNoite.VULTO_PERTO > ParametrosDaNoite.NUNCA_A_MENOS_DE);
		assertTrue(ParametrosDaNoite.REVELACAO_PERTO > ParametrosDaNoite.NUNCA_A_MENOS_DE);
	}

	@Test
	void oTituloSaiSoNaBorda() {
		long d = 7L * JanelaDaNoite.DIA;
		assertFalse(TitulosDaNoite.passou(d + 12_998, d + 12_999, 13_000), "12.999 não é a borda");
		assertTrue(TitulosDaNoite.passou(d + 12_999, d + 13_000, 13_000), "13.000 é a borda");
		assertFalse(TitulosDaNoite.passou(d + 13_000, d + 13_001, 13_000), "depois da borda, não de novo");
		assertFalse(TitulosDaNoite.passou(d + 5_000, d + 18_000, 13_000), "o salto por cima não mostra");
		assertTrue(TitulosDaNoite.passou(d + 23_458, d + 23_459, 23_459), "23.459 é a borda do fim");
		assertFalse(TitulosDaNoite.passou(d + 23_458, d + JanelaDaNoite.DIA + 100, 23_459), "o dia virou: não é a mesma noite");
		assertFalse(TitulosDaNoite.passou(d + 13_005, d + 12_990, 13_000), "o relógio para trás");
	}

	@Test
	void aIntensidadeSegueAsRegrasEOsLimites() {
		PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(11L), 3, ParametrosDaNoite.NORMAL, false);
		MenteDaNoite m = new MenteDaNoite(plano, false);
		// sem criatura a < 32: −1,5/s, nunca abaixo de 0
		m.passo(olhar(14_000, nenhuma(), 0F, false, false));
		assertEquals(0F, m.intensidade(), 1e-6F);
		// a vida perdida: +2 por ponto (e o −1,5 de sem criatura)
		m.passo(olhar(14_020, nenhuma(), 5F, false, false));
		assertEquals(10F - 1.5F, m.intensidade(), 1e-4F);
		// vê-la a < 16: +10, de novo só depois de 10 s
		VagaVista[] perto = nenhuma();
		perto[Vaga.ESPREITA.ordinal()] = new VagaVista(true, Fase.ESPREITA, 10.0, true, false, true);
		float antes = m.intensidade();
		m.passo(olhar(14_040, perto, 0F, false, true));
		assertEquals(antes + 10F, m.intensidade(), 1e-4F);
		m.passo(olhar(14_060, perto, 0F, false, true));
		assertEquals(antes + 10F, m.intensidade(), 1e-4F, "o +10 de novo antes de 10 s");
		// o teto 100
		for (int i = 0; i < 40; i++) {
			m.passo(olhar(14_080 + 20 * i, perto, 10F, false, true));
		}
		assertEquals(ParametrosDaNoite.INTENSIDADE_MAX, m.intensidade(), 1e-4F);
	}

	@Test
	void aPistaVemDepoisDoIntervaloEARegiaoPelaIntensidade() {
		PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(21L), 3, ParametrosDaNoite.NORMAL, false);
		MenteDaNoite m = new MenteDaNoite(plano, false);
		int r = 14_000;
		m.forcar(Vaga.PRINCIPAL, Papel.CACADORA, r);
		// o aviso, o nascer, a criatura viva caçando
		VagaVista[] v = nenhuma();
		for (; r < 14_200; r += 20) {
			m.passo(olhar(r, v, 0F, false, false));
		}
		assertEquals(Estado.NASCENDO, m.estado(Vaga.PRINCIPAL));
		v[0] = new VagaVista(true, Fase.CACA, 30.0, false, true, false);
		m.passo(olhar(r, v, 0F, false, false));
		assertEquals(Estado.ATIVA, m.estado(Vaga.PRINCIPAL));
		// ela perde o jogador: a PROCURA; a pista só depois de 8 a 20 s (a intensidade baixa)
		v[0] = new VagaVista(true, Fase.PROCURA, 40.0, false, true, false);
		int perdeu = r + 20;
		int pista = -1;
		double raio = 0.0;
		for (r = perdeu; r < perdeu + 60 * 20 && pista < 0; r += 20) {
			for (Pedido p : m.passo(olhar(r, v, 0F, false, false))) {
				if (p.tipo() == Tipo.PISTA) {
					pista = r;
					raio = p.raio();
				}
			}
		}
		assertTrue(pista >= perdeu + ParametrosDaNoite.PISTA_INTERVALO_MIN, "a pista cedo demais: " + (pista - perdeu) / 20 + " s");
		assertTrue(pista <= perdeu + 2 * ParametrosDaNoite.PISTA_INTERVALO_MAX + 40, "a pista tarde demais: " + (pista - perdeu) / 20 + " s");
		assertTrue(raio >= ParametrosDaNoite.PISTA_PERTO && raio <= ParametrosDaNoite.PISTA_LONGE, "o raio da pista: " + raio);
		assertEquals(MenteDaNoite.raioDaPista(m.intensidade()), raio, 1.0, "o raio pela intensidade");
	}

	@Test
	void oMedoSoNaSubidaEAEscuridaoSoNoAuge() {
		PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(31L), 5, ParametrosDaNoite.NORMAL, false);
		MenteDaNoite m = new MenteDaNoite(plano, false);
		int r = 14_000;
		List<Pedido> aviso = m.forcar(Vaga.PRINCIPAL, Papel.CACADORA, r);
		assertEquals(1, de(aviso, Tipo.SINAL).size(), "o aviso: o som longe");
		List<Pedido> p = m.passo(olhar(r, nenhuma(), 0F, false, false));
		List<Pedido> medos = de(p, Tipo.MEDO);
		assertEquals(1, medos.size(), "o Medo do aviso");
		assertEquals(ParametrosDaNoite.MEDO_AVISO, medos.get(0).nivel(), 1e-6F);
		// no segundo seguinte, o mesmo nível: nada de novo (só a subida vai)
		assertTrue(de(m.passo(olhar(r + 20, nenhuma(), 0F, false, false)), Tipo.MEDO).isEmpty(), "o Medo repetido sem subir");
		// a Escuridão: sem a caçadora perto, nunca, nem com a intensidade no teto
		VagaVista[] longe = nenhuma();
		longe[Vaga.ESPREITA.ordinal()] = new VagaVista(true, Fase.ESPREITA, 10.0, true, false, true);
		for (int i = 0; i < 30; i++) {
			List<Pedido> q = m.passo(olhar(r + 40 + 20 * i, longe, 10F, false, true));
			assertTrue(de(q, Tipo.ESCURIDAO).isEmpty(), "a Escuridão sem a caçadora perto");
		}
		assertEquals(ParametrosDaNoite.INTENSIDADE_MAX, m.intensidade(), 1e-4F);
	}

	@Test
	void asDuasDaN8NuncaChegamJuntas() {
		PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(41L), 8, ParametrosDaNoite.NORMAL, false);
		assertEquals(2, plano.cacadas.size(), "a N8 com duas");
		MenteDaNoite m = new MenteDaNoite(plano, false);
		int r = 22_000;
		// as duas vivas (a mente as adota, como depois do /dd criatura noite), as duas a < 24 caçando
		m.adotar(Vaga.PRINCIPAL, Papel.CACADORA, r);
		m.adotar(Vaga.SEGUNDA, Papel.CACADORA, r);
		VagaVista[] v = nenhuma();
		v[0] = new VagaVista(true, Fase.CACA, 10.0, true, true, true);
		v[1] = new VagaVista(true, Fase.CACA, 18.0, false, true, false);
		List<Pedido> p = m.passo(olhar(r, v, 0F, false, false));
		List<Pedido> conter = de(p, Tipo.CONTER);
		assertEquals(1, conter.size(), "a mais longe não foi contida: " + p);
		assertEquals(Vaga.SEGUNDA, conter.get(0).vaga());
		assertTrue(m.contida(Vaga.SEGUNDA));
		// a 1ª atordoada: a contida é solta
		v[0] = new VagaVista(true, Fase.ATORDOADA, 10.0, true, true, true);
		v[1] = new VagaVista(true, Fase.PROCURA, 30.0, false, false, false);
		List<Pedido> s = m.passo(olhar(r + 20, v, 0F, false, false));
		assertEquals(1, de(s, Tipo.SOLTAR).size(), "a contida não foi solta: " + s);
		assertFalse(m.contida(Vaga.SEGUNDA));
	}

	// ---------------------------------------------------------------- os consertos da revisão independente (21/11/2026)

	/**
	 * Recarregar no meio da noite (o achado 4 de "diretor-da-noite"): a mente não é salva; a refeita retoma do estado o que já passou. Na N1,
	 * nem a revelação (recarregada antes das 13.200) nem a caçada de ensino (recarregada depois dela) voltam, e a caçada soma.
	 */
	@Test
	void aMenteRefeitaNaoRepeteARevelacaoNemOEnsino() {
		for (int k = 0; k < 40; k++) {
			PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(7100L + k), 1, ParametrosDaNoite.NORMAL, false);
			assertTrue(plano.ensino != null && plano.revelacao != PlanoDaNoite.SEM, "a N1 sem a revelação ou o ensino: " + plano.resumo());
			MenteDaNoite a = new MenteDaNoite(plano, false);
			VagaVista[] v = nenhuma();
			int revelou = -1;
			int fim = -1;
			for (int r = ParametrosDaNoite.MENTE_DE; r <= JanelaDaNoite.CACADAS_FIM && fim < 0; r += 20) {
				for (Pedido x : a.passo(olhar(r, v, 0F, false, false))) {
					if (x.tipo() == Tipo.REVELACAO) {
						revelou = r;
					}
					if (x.tipo() == Tipo.NASCER && x.papel() == Papel.ENSINO) {
						// ela nasce e caça (a linha livre: ela o vê); o ensino acaba pelo tempo
						v[0] = new VagaVista(true, Fase.CACA, 20.0, false, true, true);
					}
					if (x.tipo() == Tipo.ENTERRAR && x.papel() == Papel.ENSINO) {
						fim = r;
						v[0] = VagaVista.NENHUMA;
					}
				}
				if (revelou == r) {
					// recarregar logo depois da revelação (antes das 13.200): a refeita não revela de novo
					MenteDaNoite b = new MenteDaNoite(plano, false);
					b.retomar(a.revelacaoFeita(), a.ensinoFeito(), a.tiquesDeCacada(), a.luzNaCacada());
					List<Pedido> p = b.passo(olhar(r + 20, nenhuma(), 0F, false, false));
					assertTrue(de(p, Tipo.REVELACAO).isEmpty(), "a revelação de novo depois de recarregar às " + (r + 20) + "; " + plano.resumo());
				}
			}
			assertTrue(revelou > 0, "a revelação não veio; " + plano.resumo());
			assertTrue(fim > 0, "o ensino não acabou; " + plano.resumo());
			assertTrue(a.revelacaoFeita() && a.ensinoFeito(), "a mente não diz o que já passou");
			assertTrue(a.tiquesDeCacada() > 0, "o ensino não contou como caçada");
			// recarregar depois do ensino: nem o aviso dele nem o nascer voltam até o amanhecer
			MenteDaNoite b = new MenteDaNoite(plano, false);
			b.retomar(a.revelacaoFeita(), a.ensinoFeito(), a.tiquesDeCacada(), a.luzNaCacada());
			assertEquals(a.tiquesDeCacada(), b.tiquesDeCacada(), "a caçada de antes de recarregar se perdeu");
			for (int r = fim + 20; r <= JanelaDaNoite.FIM; r += 20) {
				for (Pedido x : b.passo(olhar(r, nenhuma(), 0F, false, false))) {
					assertFalse(x.tipo() == Tipo.NASCER || x.tipo() == Tipo.REVELACAO || (x.tipo() == Tipo.SINAL && x.vaga() != null),
							"depois de recarregar, o ensino ou a revelação de novo às " + r + ": " + x + "; " + plano.resumo());
				}
			}
		}
		// a luz na mão durante a caçada fica (o "No escuro" não se ganha depois de recarregar)
		MenteDaNoite c = new MenteDaNoite(PlanoDaNoite.gerar(Genomas.mistura(7200L), 3, ParametrosDaNoite.NORMAL, false), false);
		c.retomar(false, false, 400, true);
		assertTrue(c.luzNaCacada(), "a luz na caçada de antes se perdeu");
		assertEquals(400, c.tiquesDeCacada());
	}

	/** Um plano do degrau dado cuja 1ª caçadora tirou (ou não) o Medo do aviso. */
	static PlanoDaNoite planoComMedo(int degrau, boolean comMedo, long sal) {
		for (int k = 0; k < 500; k++) {
			PlanoDaNoite p = PlanoDaNoite.gerar(Genomas.mistura(sal + k), degrau, ParametrosDaNoite.NORMAL, false);
			if (!p.cacadas.isEmpty() && p.cacadas.get(0).comMedo() == comMedo) {
				return p;
			}
		}
		throw new IllegalStateException("nenhum plano");
	}

	/** Uma caçada inteira de um plano da N3: o aviso, o nascer e 90 s com ela a 20 blocos caçando. Os Medos pedidos, pelo porquê. */
	static List<Pedido> umaCacada(PlanoDaNoite plano, boolean silenciosa) {
		MenteDaNoite m = new MenteDaNoite(plano, false);
		m.silenciosasPor(v -> silenciosa);
		List<Pedido> medos = new ArrayList<>();
		VagaVista[] v = nenhuma();
		int nasceu = -1;
		for (int r = ParametrosDaNoite.MENTE_DE; r <= JanelaDaNoite.CACADAS_FIM && (nasceu < 0 || r < nasceu + 90 * 20); r += 20) {
			for (Pedido x : m.passo(olhar(r, v, 0F, false, false))) {
				if (x.tipo() == Tipo.MEDO) {
					medos.add(x);
				}
				if (x.tipo() == Tipo.SINAL && x.vaga() != null) {
					assertEquals(silenciosa || !plano.cacadas.get(0).comMedo() ? 0F : ParametrosDaNoite.MEDO_AVISO, x.nivel(), 1e-6F,
							"o nível do aviso (a silenciosa vem sem)");
				}
				if (x.tipo() == Tipo.NASCER) {
					nasceu = r;
					v[0] = new VagaVista(true, Fase.CACA, 20.0, false, true, false, silenciosa);
				}
			}
		}
		assertTrue(nasceu > 0, "a caçada não nasceu: " + plano.resumo());
		return medos;
	}

	static int porque(List<Pedido> medos, String comeco) {
		int n = 0;
		for (Pedido p : medos) {
			if (p.porque().startsWith(comeco)) {
				n++;
			}
		}
		return n;
	}

	/**
	 * O vento cai na caçada perto só nas ~80% que tiraram o Medo do aviso, e nunca na silenciosa, nem no aviso dela (o achado 0 do pedaço
	 * "som": o vento virava um radar de 32 blocos em 100% das caçadas; a Q40 no padrão).
	 */
	@Test
	void oVentoDaCacadaSoNasOitentaENuncaNaSilenciosa() {
		PlanoDaNoite com = planoComMedo(3, true, 7300L);
		PlanoDaNoite sem = planoComMedo(3, false, 7400L);
		List<Pedido> normal = umaCacada(com, false);
		assertTrue(porque(normal, "o aviso") >= 1, "a caçada das 80% sem o Medo do aviso: " + normal);
		assertTrue(porque(normal, "a caçada") >= 1, "a caçada das 80% sem o vento da caçada perto: " + normal);
		List<Pedido> dos20 = umaCacada(sem, false);
		assertEquals(0, porque(dos20, "o aviso"), "o Medo do aviso nas 20%: " + dos20);
		assertEquals(0, porque(dos20, "a caçada"), "o vento da caçada nas 20% (o radar): " + dos20);
		for (PlanoDaNoite p : List.of(com, sem)) {
			List<Pedido> silenciosa = umaCacada(p, true);
			assertEquals(0, porque(silenciosa, "o aviso"), "o Medo do aviso na silenciosa: " + silenciosa);
			assertEquals(0, porque(silenciosa, "a caçada"), "o vento da caçada na silenciosa: " + silenciosa);
		}
	}

	/** Um ponto a 40 blocos, {@code graus} para o lado do olhar (o olhar para +z). */
	static Vec3 aoLado(double graus) {
		double a = Math.toRadians(graus);
		return new Vec3(Math.sin(a) * 40.0, 0.0, Math.cos(a) * 40.0);
	}

	/**
	 * O cone da tela (o achado 5 de "diretor-da-noite"): o campo de visão do jogo é vertical, e na tela 16:9 a borda fica a 60,6° no FOV 90,
	 * a 64,7° no 100 e a 68,6° no 110; correndo no 110, o canto chega a ~76°. As decisões de tirar do mundo e o nascer fora da vista usam
	 * 80°: o que está a 61 a 79° do olhar ainda está na tela.
	 */
	@Test
	void oConeDaTelaCobreABordaDaTelaLarga() {
		Vec3 olho = Vec3.ZERO;
		Vec3 olhar = new Vec3(0.0, 0.0, 1.0);
		for (double graus : new double[] { 0.0, 30.0, 59.0, 60.6, 64.7, 68.6, 75.0, 76.0, 79.0 }) {
			assertTrue(LugarDeNascer.naTela(olho, olhar, aoLado(graus)), "a " + graus + "° do olhar, ainda na tela larga: fora do cone");
		}
		for (double graus : new double[] { 81.0, 90.0, 120.0, 180.0 }) {
			assertFalse(LugarDeNascer.naTela(olho, olhar, aoLado(graus)), "a " + graus + "° do olhar, fora da tela: dentro do cone");
		}
		// o canto de cima (a 70° do olhar, para cima) também
		double a = Math.toRadians(70.0);
		assertTrue(LugarDeNascer.naTela(olho, olhar, new Vec3(0.0, Math.sin(a) * 40.0, Math.cos(a) * 40.0)), "o canto de cima");
	}

	// ---------------------------------------------------------------- a 2ª reverificação (21/11/2026, D9)

	/**
	 * O relógio que volta DENTRO da noite aberta (o /time set night no meio do aviso; a conta fica, a V5-AA-18) não estica o aviso: a mente
	 * anda os prazos com o relógio, e a caçadora nasce no que faltava do aviso, que no todo fica nos 5 a 12 s (a V5-09). Antes, ela nascia
	 * na hora velha: ~2 min depois do aviso, sem aviso novo.
	 */
	@Test
	void oAvisoNaoEsticaComAVoltaDoRelogio() {
		for (int k = 0; k < 30; k++) {
			PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(7500L + k), 3, ParametrosDaNoite.NORMAL, false);
			MenteDaNoite m = new MenteDaNoite(plano, false);
			int aviso = -1;
			int r = ParametrosDaNoite.MENTE_DE;
			for (; r <= JanelaDaNoite.CACADAS_FIM && aviso < 0; r += 20) {
				for (Pedido p : m.passo(olhar(r, nenhuma(), 0F, false, false))) {
					if (p.tipo() == Tipo.SINAL && p.vaga() != null) {
						aviso = r;
					}
				}
			}
			assertTrue(aviso > 0, "o aviso não veio: " + plano.resumo());
			// 2 s de aviso, e o /time set leva o relógio às 13.000
			int salto = aviso + 40;
			for (int t = aviso + 20; t <= salto; t += 20) {
				assertTrue(de(m.passo(olhar(t, nenhuma(), 0F, false, false)), Tipo.NASCER).isEmpty(), "nasceu antes da volta");
			}
			int volta = JanelaDaNoite.CACADAS_INICIO;
			m.relogioVoltou(salto - volta);
			int nasceu = -1;
			for (int t = volta + 20; t <= volta + 600 * 20 && nasceu < 0; t += 20) {
				if (!de(m.passo(olhar(t, nenhuma(), 0F, false, false)), Tipo.NASCER).isEmpty()) {
					nasceu = t;
				}
			}
			assertTrue(nasceu > 0, "não nasceu depois da volta: " + plano.resumo());
			int avisoReal = (salto - aviso) + (nasceu - volta);
			assertTrue(avisoReal >= ParametrosDaNoite.AVISO_MIN && avisoReal <= ParametrosDaNoite.AVISO_MAX + 20, String.format(Locale.ROOT,
					"o aviso durou %.1f s com a volta (a regra: 5 a 12 s); %s", avisoReal / 20.0, plano.resumo()));
		}
	}

	/**
	 * A volta do relógio no meio da caçada de ensino não a estica: ela acaba no que faltava dos 15 a 25 s (a V5-08). Antes, com o fim na hora
	 * velha, ela caçava minutos.
	 */
	@Test
	void oEnsinoNaoEsticaComAVoltaDoRelogio() {
		for (int k = 0; k < 30; k++) {
			PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(7600L + k), 1, ParametrosDaNoite.NORMAL, false);
			MenteDaNoite m = new MenteDaNoite(plano, false);
			VagaVista[] v = nenhuma();
			int ativa = -1;
			int r = ParametrosDaNoite.MENTE_DE;
			for (; r <= JanelaDaNoite.CACADAS_FIM && ativa < 0; r += 20) {
				for (Pedido p : m.passo(olhar(r, v, 0F, false, false))) {
					if (p.tipo() == Tipo.NASCER && p.papel() == Papel.ENSINO) {
						// ela nasce e caça com a linha livre (o ensino acaba pelo tempo)
						v[0] = new VagaVista(true, Fase.CACA, 10.0, false, true, true);
					}
					if (p.tipo() == Tipo.NASCEU && p.papel() == Papel.ENSINO) {
						ativa = r;
					}
				}
			}
			assertTrue(ativa > 0, "o ensino não nasceu: " + plano.resumo());
			// colada (a 10 blocos): o contato no passo seguinte, e daí os 15 a 25 s (a 7ª onda, o A-11)
			int contato = ativa + 20;
			// 5 s de caçada, e o /time set leva o relógio às 13.000
			int salto = ativa + 100;
			for (int t = ativa + 20; t <= salto; t += 20) {
				m.passo(olhar(t, v, 0F, false, false));
			}
			int volta = JanelaDaNoite.CACADAS_INICIO;
			m.relogioVoltou(salto - volta);
			int fim = -1;
			for (int t = volta + 20; t <= volta + 600 * 20 && fim < 0; t += 20) {
				for (Pedido p : m.passo(olhar(t, v, 0F, false, false))) {
					if (p.tipo() == Tipo.ENTERRAR && p.papel() == Papel.ENSINO) {
						fim = t;
					}
				}
			}
			assertTrue(fim > 0, "o ensino não acabou depois da volta: " + plano.resumo());
			int ensinoReal = (salto - contato) + (fim - volta);
			assertTrue(ensinoReal <= ParametrosDaNoite.ENSINO_DURA_MAX + 20, String.format(Locale.ROOT,
					"o ensino durou %.1f s do contato com a volta (o teto: 25 s); %s", ensinoReal / 20.0, plano.resumo()));
			assertTrue(ensinoReal >= ParametrosDaNoite.ENSINO_DURA_MIN - 20, String.format(Locale.ROOT,
					"o ensino durou só %.1f s do contato com a volta (o piso: 15 s); %s", ensinoReal / 20.0, plano.resumo()));
		}
	}

	// ---------------------------------------------------------------- a 3ª reverificação (21/11/2026)

	/**
	 * A volta do relógio para o crepúsculo (12.600 a 12.999: ainda a noite aberta) no meio do aviso não põe criatura antes das 13.000 (só nas
	 * caçadas o diretor põe criatura, a JanelaDaNoite), e o último aviso antes do nascer fica nos 5 a 12 s (a V5-09): o aviso que ainda cabe
	 * espera o nascer às 13.000; o que não cabe ganha o reaviso curto às 13.000. Antes, com o prazo deslocado (a V5-AA-21), ela nascia até
	 * ~19 s antes das 13.000. O ensino (o degrau 1) e a caçadora (o degrau 3).
	 */
	@Test
	void aVoltaParaOCrepusculoSeguraONascerAte13000() {
		for (int volta : new int[] { 12_600, 12_700, 12_900, 12_990 }) {
			for (int k = 0; k < 20; k++) {
				PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(7800L + k), k % 4 == 0 ? 1 : 3, ParametrosDaNoite.NORMAL, false);
				MenteDaNoite m = new MenteDaNoite(plano, false);
				Vaga vaga = null;
				int aviso = -1;
				for (int r = ParametrosDaNoite.MENTE_DE; r <= JanelaDaNoite.CACADAS_FIM && vaga == null; r += 20) {
					for (Pedido p : m.passo(olhar(r, nenhuma(), 0F, false, false))) {
						if (p.tipo() == Tipo.SINAL && p.vaga() != null) {
							vaga = p.vaga();
							aviso = r;
						}
					}
				}
				assertTrue(vaga != null, "o aviso não veio: " + plano.resumo());
				// 2 s de aviso, e o /time set leva o relógio ao crepúsculo
				int salto = aviso + 40;
				for (int t = aviso + 20; t <= salto; t += 20) {
					m.passo(olhar(t, nenhuma(), 0F, false, false));
				}
				m.relogioVoltou(salto - volta);
				// o tempo de verdade, contado da volta: o aviso tocou 2 s antes dela
				int ultimoSom = aviso - salto;
				int nasceu = -1;
				for (int t = volta + 20; t <= volta + 600 * 20 && nasceu < 0; t += 20) {
					for (Pedido p : m.passo(olhar(t, nenhuma(), 0F, false, false))) {
						if (p.tipo() == Tipo.NASCER) {
							assertTrue(t >= JanelaDaNoite.CACADAS_INICIO, String.format(Locale.ROOT,
									"nasceu às %d, antes das 13.000 (a volta para %d); %s", t, volta, plano.resumo()));
							nasceu = p.vaga() == vaga ? t : nasceu;
						}
						if (p.tipo() == Tipo.REAVISO && p.vaga() == vaga) {
							ultimoSom = t - volta;
						}
					}
				}
				assertTrue(nasceu > 0, "não nasceu depois da volta: " + plano.resumo());
				int doAviso = (nasceu - volta) - ultimoSom;
				assertTrue(doAviso >= ParametrosDaNoite.AVISO_MIN && doAviso <= ParametrosDaNoite.AVISO_MAX + 20, String.format(Locale.ROOT,
						"o último aviso veio %.1f s antes do nascer (a regra: 5 a 12 s; a volta para %d); %s", doAviso / 20.0, volta, plano.resumo()));
			}
		}
	}

	/** A ausente que a volta para o crepúsculo traria antes das 13.000 espera: o reaviso e o nascer só nas caçadas. */
	@Test
	void aAusenteNaoVoltaAntesDas13000() {
		int abaixo = 0;
		for (int k = 0; k < 30; k++) {
			PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(7900L + k), 3, ParametrosDaNoite.NORMAL, false);
			MenteDaNoite m = new MenteDaNoite(plano, false);
			VagaVista[] v = nenhuma();
			Vaga vaga = null;
			int ativa = -1;
			int r = ParametrosDaNoite.MENTE_DE;
			for (; r <= JanelaDaNoite.CACADAS_FIM && ativa < 0; r += 20) {
				for (Pedido p : m.passo(olhar(r, v, 0F, false, false))) {
					if (p.tipo() == Tipo.NASCER && p.papel() == Papel.CACADORA && vaga == null) {
						vaga = p.vaga();
						v[vaga.ordinal()] = new VagaVista(true, Fase.CACA, 60.0, false, false, false);
					}
					if (p.tipo() == Tipo.NASCEU && p.vaga() == vaga) {
						ativa = r;
					}
				}
			}
			assertTrue(ativa > 0, "a caçadora não nasceu: " + plano.resumo());
			// ela caça 10 s e sai do mundo (o chunk, o atordoado): fica ausente; o /time set leva o relógio às 12.620
			for (int t = ativa + 20; t <= ativa + 200; t += 20) {
				m.passo(olhar(t, v, 0F, false, false));
			}
			v[vaga.ordinal()] = VagaVista.NENHUMA;
			int sumiu = ativa + 220;
			m.passo(olhar(sumiu, v, 0F, false, false));
			assertEquals(Estado.AUSENTE, m.estado(vaga), "não ficou ausente: " + plano.resumo());
			int volta = 12_620;
			m.relogioVoltou(sumiu - volta);
			abaixo += m.prazo(vaga) < JanelaDaNoite.CACADAS_INICIO ? 1 : 0;
			int reaviso = -1;
			for (int t = volta + 20; t <= JanelaDaNoite.CACADAS_FIM && reaviso < 0; t += 20) {
				for (Pedido p : m.passo(olhar(t, v, 0F, false, false))) {
					if ((p.tipo() == Tipo.REAVISO || p.tipo() == Tipo.NASCER) && p.vaga() == vaga) {
						assertTrue(t >= JanelaDaNoite.CACADAS_INICIO, String.format(Locale.ROOT, "a ausente voltou às %d (%s), antes das 13.000; %s", t,
								p.tipo(), plano.resumo()));
						reaviso = t;
					}
				}
			}
			assertTrue(reaviso > 0, "a ausente não voltou: " + plano.resumo());
		}
		assertTrue(abaixo > 0, "nenhum caso com a volta da ausente antes das 13.000: o teste não confere nada");
	}

	/**
	 * A volta do relógio que sai do fim da noite (o /time set night às 23.100, com a conta aberta) devolve as vagas que o relógio encerrou: a
	 * caçadora que o amanhecer encerrou e a que desistiu depois das 22.500 voltam pelo reaviso entre 13.000 e 22.500 (o doc 21 6.5: antes
	 * das 23.000, a mente só encerra uma caçadora pelos cinco motivos); a que ainda está no mundo (a meio de se enterrar) volta a caçar. Na
	 * graça, nada volta. Antes, a noite seguia ~8,7 min sem caçada.
	 */
	@Test
	void aVoltaQueSaiDoFimDevolveAsVagas() {
		for (int k = 0; k < 12; k++) {
			for (String caso : new String[] { "o amanhecer", "a desistência", "a graça", "ainda no mundo" }) {
				PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(8000L + k), 3, ParametrosDaNoite.NORMAL, false);
				MenteDaNoite m = new MenteDaNoite(plano, false);
				VagaVista[] v = nenhuma();
				Vaga vaga = null;
				for (int r = ParametrosDaNoite.MENTE_DE; r <= 23_100; r += 20) {
					if (caso.equals("a graça") && vaga != null && !m.graca()) {
						m.pego(r, "o teste");
					}
					for (Pedido p : m.passo(olhar(r, v, 0F, false, false))) {
						if (p.tipo() == Tipo.NASCER && p.papel() == Papel.CACADORA && vaga == null) {
							vaga = p.vaga();
							if (!caso.equals("a desistência")) {
								v[vaga.ordinal()] = new VagaVista(true, Fase.CACA, 60.0, false, false, false);
							}
						}
					}
				}
				assertTrue(vaga != null, "a caçada não veio: " + plano.resumo());
				assertEquals(Estado.ENCERRADA, m.estado(vaga), caso + ": não encerrou no fim da noite; " + plano.resumo());
				// as criaturas se enterraram no amanhecer (fora a que ainda está no mundo); o /time set night leva o relógio às 13.000
				m.relogioVoltou(23_100 - JanelaDaNoite.CACADAS_INICIO);
				if (caso.equals("ainda no mundo")) {
					m.passo(olhar(JanelaDaNoite.CACADAS_INICIO + 20, v, 0F, false, false));
					assertEquals(Estado.ATIVA, m.estado(vaga), "a que ainda está no mundo não voltou a caçar: " + plano.resumo());
					continue;
				}
				v = nenhuma();
				int voltou = -1;
				for (int t = JanelaDaNoite.CACADAS_INICIO + 20; t <= JanelaDaNoite.CACADAS_FIM && voltou < 0; t += 20) {
					for (Pedido p : m.passo(olhar(t, v, 0F, false, false))) {
						if ((p.tipo() == Tipo.REAVISO || p.tipo() == Tipo.NASCER) && p.vaga() == vaga) {
							voltou = t;
						}
					}
				}
				if (caso.equals("a graça")) {
					assertTrue(voltou < 0, "na graça, a caçada voltou às " + voltou + "; " + plano.resumo());
				} else {
					assertTrue(voltou > 0, String.format(Locale.ROOT, "%s: a caçada não voltou depois da volta que saiu do fim; %s", caso,
							plano.resumo()));
				}
			}
		}
	}

	/**
	 * A busca de lugar que já rodava na hora da volta para o crepúsculo não põe a criatura antes das 13.000 (o diretor pergunta à mente a
	 * cada tique, o {@code daBusca}): ela espera as caçadas enquanto a vaga espera o nascer, e sai quando a vaga vira ausente (sem a corrida
	 * da busca que poria a criatura numa vaga ausente). Antes, a busca seguia no tempo do jogo e a punha logo depois da volta.
	 */
	@Test
	void aBuscaDaVoltaEsperaAsCacadasOuSai() {
		int esperas = 0;
		int saidas = 0;
		for (int volta : new int[] { 12_700, 12_950 }) {
			for (int k = 0; k < 20; k++) {
				PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(8100L + k), 3, ParametrosDaNoite.NORMAL, false);
				MenteDaNoite m = new MenteDaNoite(plano, false);
				Vaga vaga = null;
				int pedido = -1;
				for (int r = ParametrosDaNoite.MENTE_DE; r <= JanelaDaNoite.CACADAS_FIM && vaga == null; r += 20) {
					for (Pedido p : m.passo(olhar(r, nenhuma(), 0F, false, false))) {
						if (p.tipo() == Tipo.NASCER && vaga == null) {
							vaga = p.vaga();
							pedido = r;
						}
					}
				}
				assertTrue(vaga != null, "o nascer não veio: " + plano.resumo());
				assertEquals(MenteDaNoite.DaBusca.SEGUE, m.daBusca(vaga, pedido), "a busca não segue no nascer: " + plano.resumo());
				// 1 s de busca sem lugar, e o /time set leva o relógio ao crepúsculo
				int salto = pedido + 20;
				m.passo(olhar(salto, nenhuma(), 0F, false, false));
				m.relogioVoltou(salto - volta);
				for (int t = volta; t < JanelaDaNoite.CACADAS_INICIO; t += 20) {
					if (t > volta) {
						m.passo(olhar(t, nenhuma(), 0F, false, false));
					}
					MenteDaNoite.DaBusca d = m.daBusca(vaga, t);
					assertTrue(d != MenteDaNoite.DaBusca.SEGUE, String.format(Locale.ROOT,
							"a busca seguiria às %d, antes das 13.000 (a volta para %d); %s", t, volta, plano.resumo()));
					esperas += d == MenteDaNoite.DaBusca.ESPERA ? 1 : 0;
					saidas += d == MenteDaNoite.DaBusca.SAI ? 1 : 0;
					if (d == MenteDaNoite.DaBusca.SAI) {
						assertEquals(Estado.AUSENTE, m.estado(vaga), "a busca saiu sem a vaga ausente: " + plano.resumo());
					}
				}
			}
		}
		assertTrue(esperas > 0 && saidas > 0, "os dois caminhos: " + esperas + " esperas e " + saidas + " saídas");
	}

	/**
	 * O aviso forçado (o /dd criatura encenar caca) diz a hora de verdade do nascer: 5 s depois, nas caçadas; no crepúsculo, às 13.000 ou
	 * depois do reaviso das 13.000 (o {@code nascerDoForcado}, que a mensagem usa, bate com a mente). Antes, a mensagem dizia "nasce em 5 s"
	 * também no crepúsculo. E (a 4ª e a 5ª reverificação) no fim da noite: de 22.372 em diante, o nascer pode não caber até as 22.500,
	 * quando nada nasce, e o {@code nascerDoForcado} diz SEM (o encenar não começa o aviso). Em cada uma das 20 fases do segundo (o passo da
	 * mente); o pedido de nascer depois das 22.490 conta como sem nascer: a busca só aceita o lugar bom nos 10 tiques do começo e sai às
	 * 22.501 (o {@code daBusca}), então sem chão mole a criatura não vem.
	 */
	@Test
	void oEncenarNoCrepusculoDizAHoraDoNascer() {
		for (int r : new int[] { 12_600, 12_700, 12_780, 12_850, 12_890, 12_920, 15_000, 22_371, 22_372, 22_380, 22_381, 22_390, 22_450,
				23_100 }) {
			int dito = MenteDaNoite.nascerDoForcado(r);
			boolean algumaSemNascer = false;
			for (int fase = 1; fase <= 20; fase++) {
				PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(8200L + r), 3, ParametrosDaNoite.NORMAL, false);
				MenteDaNoite m = new MenteDaNoite(plano, false);
				assertFalse(m.forcar(Vaga.PRINCIPAL, Papel.CACADORA, r).isEmpty(), "o aviso forçado não veio às " + r);
				int nasceu = -1;
				for (int t = r + fase; t <= r + 60 * 20 && nasceu < 0; t += 20) {
					for (Pedido p : m.passo(olhar(t, nenhuma(), 0F, false, false))) {
						if (p.tipo() == Tipo.NASCER && p.vaga() == Vaga.PRINCIPAL) {
							nasceu = t;
						}
					}
				}
				if (nasceu + ParametrosDaNoite.NASCER_PREFERIR > JanelaDaNoite.CACADAS_FIM) {
					// a busca deste pedido sai às 22.501 antes de aceitar um lugar qualquer: sem chão mole, nada nasce
					nasceu = -1;
				}
				if (dito == PlanoDaNoite.SEM) {
					algumaSemNascer |= nasceu < 0;
				} else {
					assertTrue(nasceu >= dito && nasceu < dito + 20, String.format(Locale.ROOT,
							"forçada às %d (a fase %d do segundo): a mensagem diz o nascer às %d, e ela nasceu às %d", r, fase, dito, nasceu));
				}
			}
			assertTrue(dito != PlanoDaNoite.SEM || algumaSemNascer, "forçada às " + r + ": a mensagem diz que é tarde, e ela nasce em toda fase");
		}
	}

	/**
	 * A busca de lugar sai depois das 22.500 (a 4ª reverificação): a vaga que pediu o nascer até as 22.500 não ganha a criatura na madrugada
	 * (de 22.501 a 22.999 nada nasce); ela segue NASCENDO e desiste no fim do prazo dela. Antes, o portão só tinha o piso das 13.000.
	 */
	@Test
	void aBuscaSaiDepoisDas22500() {
		for (int k = 0; k < 10; k++) {
			PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(8300L + k), 3, ParametrosDaNoite.NORMAL, false);
			MenteDaNoite m = new MenteDaNoite(plano, false);
			int forcado = 22_380 - 20 * k;
			assertFalse(m.forcar(Vaga.PRINCIPAL, Papel.CACADORA, forcado).isEmpty(), "o aviso forçado não veio: " + plano.resumo());
			int pedido = -1;
			for (int t = forcado + 20; t <= JanelaDaNoite.CACADAS_FIM && pedido < 0; t += 20) {
				for (Pedido p : m.passo(olhar(t, nenhuma(), 0F, false, false))) {
					if (p.tipo() == Tipo.NASCER && p.vaga() == Vaga.PRINCIPAL) {
						pedido = t;
					}
				}
			}
			assertTrue(pedido > 0, "o nascer não veio até as 22.500: " + plano.resumo());
			assertEquals(MenteDaNoite.DaBusca.SEGUE, m.daBusca(Vaga.PRINCIPAL, JanelaDaNoite.CACADAS_FIM), "a busca não segue às 22.500");
			assertEquals(MenteDaNoite.DaBusca.SAI, m.daBusca(Vaga.PRINCIPAL, JanelaDaNoite.CACADAS_FIM + 1), String.format(Locale.ROOT,
					"a busca do nascer pedido às %d seguiria às 22.501, na madrugada; %s", pedido, plano.resumo()));
			assertEquals(Estado.NASCENDO, m.estado(Vaga.PRINCIPAL), "a vaga não espera mais o nascer: " + plano.resumo());
		}
	}

	/**
	 * O aviso que o encenar põe numa vaga encerrada apaga o fim guardado dela (a 4ª reverificação): o encenar ensino na vaga da caçadora que
	 * o amanhecer encerrou (ou que desistiu depois das 22.500) não a faz voltar como a de ensino depois da volta do relógio, e a de ensino
	 * forçada que atravessa a volta nasce uma vez só. Antes, o fim guardado da caçadora a reabria com o papel ENSINO.
	 */
	@Test
	void oEncenarNaVagaEncerradaApagaOFimGuardado() {
		for (int k = 0; k < 8; k++) {
			for (String caso : new String[] { "o amanhecer", "a desistência", "a volta antes do passo" }) {
				PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(8400L + k), 3, ParametrosDaNoite.NORMAL, false);
				MenteDaNoite m = new MenteDaNoite(plano, false);
				VagaVista[] v = nenhuma();
				boolean desiste = caso.equals("a desistência");
				int fim = desiste ? 22_820 : 23_100;
				boolean nasceu = false;
				for (int r = ParametrosDaNoite.MENTE_DE; r <= fim; r += 20) {
					for (Pedido p : m.passo(olhar(r, v, 0F, false, false))) {
						if (p.tipo() == Tipo.NASCER && p.vaga() == Vaga.PRINCIPAL && !nasceu) {
							nasceu = true;
							if (!desiste) {
								v[0] = new VagaVista(true, Fase.CACA, 60.0, false, false, false);
							}
						}
					}
				}
				assertTrue(nasceu, "a caçada da principal não veio: " + plano.resumo());
				assertEquals(Estado.ENCERRADA, m.estado(Vaga.PRINCIPAL), caso + ": a principal não encerrou; " + plano.resumo());
				// ela se enterrou; o /dd criatura encenar ensino na vaga encerrada
				v = nenhuma();
				m.passo(olhar(fim + 20, v, 0F, false, false));
				assertFalse(m.forcar(Vaga.PRINCIPAL, Papel.ENSINO, fim + 30).isEmpty(), caso + ": o encenar ensino não começou");
				int volta = fim + 30;
				if (!caso.equals("a volta antes do passo")) {
					m.passo(olhar(fim + 40, v, 0F, false, false));
					volta = fim + 40;
				}
				m.relogioVoltou(volta - JanelaDaNoite.CACADAS_INICIO);
				int ensinos = 0;
				int reavisos = 0;
				for (int t = JanelaDaNoite.CACADAS_INICIO + 20; t <= JanelaDaNoite.CACADAS_FIM; t += 20) {
					for (Pedido p : m.passo(olhar(t, v, 0F, false, false))) {
						if (p.vaga() != Vaga.PRINCIPAL) {
							continue;
						}
						if (p.tipo() == Tipo.NASCER && p.papel() == Papel.ENSINO) {
							ensinos++;
							v[0] = new VagaVista(true, Fase.CACA, 20.0, false, true, true);
						}
						if (p.tipo() == Tipo.ENTERRAR) {
							v[0] = VagaVista.NENHUMA;
						}
						reavisos += p.tipo() == Tipo.REAVISO ? 1 : 0;
					}
				}
				int esperados = caso.equals("a volta antes do passo") ? 1 : 0;
				assertTrue(ensinos == esperados && reavisos == 0, String.format(Locale.ROOT,
						"%s: depois da volta, %d nasceres de ensino (esperado %d) e %d reavisos na principal; %s", caso, ensinos, esperados, reavisos,
						plano.resumo()));
			}
		}
	}

	// ---------------------------------------------------------------- a AA-1a, o A-10 (22/11/2026)

	/**
	 * A caçada de ensino bate de 2 a 3 vezes e vai embora (o doc 21 8.9: "ela vem, bate de 2 a 3 e vai embora"; a AA-1a, o A-10): o plano dá
	 * de 2 a 3 golpes pela semente da noite, o golpe a mais não sai, e nenhum golpe tira o último ponto de vida (a trava), nem no Difícil.
	 * Antes, o "2 a 3" era só o teto do dano: o jogador parado levou 8 golpes em 9 s e morreu.
	 */
	@Test
	void oEnsinoBateDe2A3EVaiEmbora() {
		int dois = 0;
		int tres = 0;
		for (int k = 0; k < 40; k++) {
			long semente = Genomas.mistura(8500L + k);
			PlanoDaNoite plano = PlanoDaNoite.gerar(semente, 1, ParametrosDaNoite.NORMAL, false);
			int golpes = plano.ensinoGolpes();
			assertTrue(golpes >= ParametrosDaNoite.ENSINO_GOLPES_MIN && golpes <= ParametrosDaNoite.ENSINO_GOLPES_MAX, "os golpes do ensino: " + golpes);
			assertEquals(golpes, PlanoDaNoite.gerar(semente, 1, ParametrosDaNoite.NORMAL, false).ensinoGolpes(), "a mesma semente, os mesmos golpes");
			dois += golpes == 2 ? 1 : 0;
			tres += golpes == 3 ? 1 : 0;
			ContextoDaNoite.Contexto x = new ContextoDaNoite.Contexto(null, Vaga.PRINCIPAL, Papel.ENSINO, 1, false, ParametrosDaNoite.NORMAL);
			x.golpeMaximo = plano.ensinoGolpe;
			x.golpesMaximos = golpes;
			// o jogador parado e inteiro: ela tenta bater até o fim dos 15 a 25 s (~1 golpe a cada 1,3 s)
			float vida = 20F;
			int feridas = 0;
			for (int i = 0; i < 12; i++) {
				float d = ContextoDaNoite.golpe(x, 4F, vida, 1F);
				assertTrue(d <= plano.ensinoGolpe, "o golpe passou do teto do dano: " + d);
				if (d > 0F) {
					feridas++;
					vida -= d;
				}
			}
			assertEquals(golpes, feridas, String.format(Locale.ROOT, "o ensino bateu %d vezes (o plano: %d golpes); %s", feridas, golpes,
					plano.resumo()));
		}
		assertTrue(dois > 0 && tres > 0, "a semente sorteia 2 e 3: " + dois + " e " + tres);
		// a trava: o jogador que chegou ferido não morre, nem no Difícil (o jogo multiplica o golpe por 1,5)
		for (float escala : new float[] { 1F, 1.5F }) {
			for (float inicio : new float[] { 1F, 2.5F, 5F, 7F }) {
				ContextoDaNoite.Contexto x = new ContextoDaNoite.Contexto(null, Vaga.PRINCIPAL, Papel.ENSINO, 1, false, ParametrosDaNoite.NORMAL);
				x.golpeMaximo = 3F;
				x.golpesMaximos = 3;
				float vida = inicio;
				for (int i = 0; i < 6; i++) {
					vida -= ContextoDaNoite.golpe(x, 4F, vida, escala) * escala;
				}
				assertTrue(vida >= 1F - 1e-4F, String.format(Locale.ROOT, "o ensino tirou o último ponto: de %.1f a %.2f (× %.1f)", inicio, vida,
						escala));
			}
		}
	}

	// ---------------------------------------------------------------- a 7ª onda (22/11/2026): o A-11 e o empurrão do ensino

	/**
	 * O ensino chega a quem fica parado (a 7ª onda, o A-11): os 15 a 25 s contam do contato (a < 16 blocos), não de sair da terra. Ela nasce
	 * a 50 blocos e anda devagar (1,4 bloco/s, a da AA-1b): o ensino segue até ela chegar e dura de 15 a 25 s dali; a que nunca chega acaba
	 * no teto de segurança. Antes, ela se enterrava pelo tempo a ~20 blocos, sem contato.
	 */
	@Test
	void oEnsinoChegaAQuemFicaParado() {
		for (int k = 0; k < 20; k++) {
			for (boolean chega : new boolean[] { true, false }) {
				PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(8600L + k), 1, ParametrosDaNoite.NORMAL, false);
				MenteDaNoite m = new MenteDaNoite(plano, false);
				VagaVista[] v = nenhuma();
				double dist = -1.0;
				int nasceu = -1;
				int contato = -1;
				int fim = -1;
				for (int r = ParametrosDaNoite.MENTE_DE; r <= JanelaDaNoite.CACADAS_FIM && fim < 0; r += 20) {
					if (dist >= 0.0) {
						dist = chega ? Math.max(3.0, dist - 1.4) : dist;
						v[0] = new VagaVista(true, Fase.CACA, dist, false, true, true);
					}
					for (Pedido p : m.passo(olhar(r, v, 0F, false, false))) {
						if (p.tipo() == Tipo.NASCER && p.papel() == Papel.ENSINO && dist < 0.0) {
							dist = 50.0;
							v[0] = new VagaVista(true, Fase.CACA, dist, false, true, true);
						}
						nasceu = p.tipo() == Tipo.NASCEU && p.papel() == Papel.ENSINO ? r : nasceu;
						contato = p.tipo() == Tipo.CONTATO && p.vaga() == Vaga.PRINCIPAL && contato < 0 ? r : contato;
						fim = p.tipo() == Tipo.ENTERRAR && p.papel() == Papel.ENSINO ? r : fim;
					}
				}
				assertTrue(nasceu > 0 && fim > 0, "o ensino não nasceu ou não acabou: " + plano.resumo());
				if (chega) {
					assertTrue(contato > 0 && contato < fim, String.format(Locale.ROOT, "o ensino acabou %.1f s depois de nascer, antes de chegar; %s",
							(fim - nasceu) / 20.0, plano.resumo()));
					int dura = fim - contato;
					assertTrue(dura >= ParametrosDaNoite.ENSINO_DURA_MIN - 20 && dura <= ParametrosDaNoite.ENSINO_DURA_MAX + 20, String.format(
							Locale.ROOT, "o ensino durou %.1f s do contato (a regra: 15 a 25 s); %s", dura / 20.0, plano.resumo()));
				} else {
					int teto = MaquinaDaCriatura.TIQUES_EMERGINDO + ParametrosDaNoite.ENSINO_TETO;
					assertTrue(contato < 0 && Math.abs(fim - nasceu - teto) <= 20, String.format(Locale.ROOT,
							"a que nunca chega acabou %.1f s depois de nascer (o teto: %.1f s); %s", (fim - nasceu) / 20.0, teto / 20.0, plano.resumo()));
				}
			}
		}
	}

	/**
	 * O golpe do ensino não empurra (a 7ª onda): a trava deixa 1,0 de vida, e o empurrão de 0,4 do jogo o jogava da beira de uma queda; o da
	 * caçadora comum empurra como no jogo. A conta pura; o empurrão de verdade, no GameTest {@code oGolpeDoEnsinoNaoEmpurra}.
	 */
	@Test
	void oGolpeDoEnsinoNaoEmpurra() {
		ContextoDaNoite.Contexto ensino = new ContextoDaNoite.Contexto(null, Vaga.PRINCIPAL, Papel.ENSINO, 1, false, ParametrosDaNoite.NORMAL);
		ensino.golpeMaximo = 3F;
		ensino.golpesMaximos = 3;
		ContextoDaNoite.Contexto cacadora = new ContextoDaNoite.Contexto(null, Vaga.PRINCIPAL, Papel.CACADORA, 3, false, ParametrosDaNoite.NORMAL);
		assertFalse(ContextoDaNoite.empurra(ensino), "o golpe do ensino empurra: com a vida em 1,0, a queda da beira o mata");
		assertTrue(ContextoDaNoite.empurra(cacadora), "o golpe da caçadora comum deixou de empurrar");
		assertTrue(ContextoDaNoite.empurra(null), "o golpe da criatura sem o diretor deixou de empurrar");
	}

	/**
	 * O golpe na janela de invulnerabilidade dele não conta (a AA-1b, 22/11/2026): o bote logo depois do golpe caía nos 10 tiques de
	 * invulnerabilidade do jogador, não feria e contava, e o ensino ia embora depois de 1 golpe de verdade.
	 */
	@Test
	void oGolpeNaJanelaDeInvulnerabilidadeNaoConta() {
		ContextoDaNoite.Contexto x = new ContextoDaNoite.Contexto(null, Vaga.PRINCIPAL, Papel.ENSINO, 1, false, ParametrosDaNoite.NORMAL);
		x.golpeMaximo = 3F;
		x.golpesMaximos = 2;
		assertTrue(ContextoDaNoite.golpe(x, 4F, 20F, 1F, true) > 0F, "o 1º golpe não saiu");
		// a 8ª onda: na janela (de qualquer fonte) o golpe sai com 0: o jogo não fere, e ele não conta
		assertEquals(0F, ContextoDaNoite.golpe(x, 4F, 17F, 1F, false), "o golpe na janela de invulnerabilidade saiu com dano: o jogo fere o que passa do da janela");
		assertEquals(1, x.golpesDados, "o bote na janela de invulnerabilidade (não fere) contou como golpe");
		assertTrue(ContextoDaNoite.golpe(x, 4F, 17F, 1F, true) > 0F, "o 2º golpe de verdade não saiu");
		assertEquals(2, x.golpesDados, "os 2 golpes de verdade");
	}

	/**
	 * A busca do vulto sai depois das 22.500 (de 22.501 a 22.999 nada nasce) e com a principal em uso (o aviso da caçada): a 8ª onda, como a
	 * da caçada pelo {@code daBusca}. Antes, a espera de 30 s do vulto passava das duas bordas.
	 */
	@Test
	void oVultoNaoSaiNaMadrugadaNemNoAvisoDaCacada() {
		PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(8700L), 3, ParametrosDaNoite.NORMAL, false);
		MenteDaNoite m = new MenteDaNoite(plano, false);
		assertEquals(MenteDaNoite.DaBusca.SEGUE, m.daBuscaDoVulto(JanelaDaNoite.CACADAS_FIM), "o vulto não segue às 22.500, com a principal livre");
		assertEquals(MenteDaNoite.DaBusca.SAI, m.daBuscaDoVulto(JanelaDaNoite.CACADAS_FIM + 1), "o vulto seguiria às 22.501, na madrugada");
		assertFalse(m.forcar(Vaga.PRINCIPAL, Papel.CACADORA, 15_000).isEmpty(), "o aviso forçado não veio");
		assertEquals(MenteDaNoite.DaBusca.SAI, m.daBuscaDoVulto(15_010), "o vulto seguiria no meio do aviso da caçada");
	}

	/**
	 * A de ensino sabe onde ele está até o contato (a AA-1b, o A-11d, 22/11/2026): sem contato, a mente dá a ela a pista exata (o raio 0) a
	 * cada segundo, como a revelação sabe onde ele olha; depois do contato, nada. Antes, a perdida só tinha a pista da hora da perda.
	 */
	@Test
	void oEnsinoSabeOndeEleEstaAteOContato() {
		for (int k = 0; k < 10; k++) {
			PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(8800L + k), 1, ParametrosDaNoite.NORMAL, false);
			MenteDaNoite m = new MenteDaNoite(plano, false);
			VagaVista[] v = nenhuma();
			boolean nasceu = false;
			int longe = 0;
			int pistas = 0;
			int depois = 0;
			int contato = -1;
			for (int r = ParametrosDaNoite.MENTE_DE; r <= JanelaDaNoite.CACADAS_FIM && (contato < 0 || longe < 16); r += 20) {
				if (nasceu) {
					// ela o perdeu (a PROCURA, a 30 blocos) por 10 s, e depois chega a 10
					longe++;
					v[0] = longe <= 10 ? new VagaVista(true, Fase.PROCURA, 30.0, false, false, false) : new VagaVista(true, Fase.CACA, 10.0, false, true, false);
				}
				for (Pedido p : m.passo(olhar(r, v, 0F, false, false))) {
					if (p.tipo() == Tipo.NASCER && p.papel() == Papel.ENSINO && !nasceu) {
						nasceu = true;
						v[0] = new VagaVista(true, Fase.PROCURA, 30.0, false, false, false);
					}
					contato = p.tipo() == Tipo.CONTATO && p.vaga() == Vaga.PRINCIPAL && contato < 0 ? r : contato;
					if (p.tipo() == Tipo.PISTA && p.vaga() == Vaga.PRINCIPAL && p.papel() == Papel.ENSINO) {
						assertEquals(0.0, p.raio(), "a pista do ensino não é a exata");
						pistas += contato < 0 ? 1 : 0;
						depois += contato < 0 ? 0 : 1;
					}
				}
			}
			assertTrue(nasceu, "o ensino não nasceu: " + plano.resumo());
			assertTrue(pistas >= 10, "a de ensino perdida não recebeu a pista exata a cada segundo: " + pistas + " pistas; " + plano.resumo());
			assertTrue(contato > 0, "sem contato: " + plano.resumo());
			assertEquals(0, depois, "a pista do ensino seguiu depois do contato; " + plano.resumo());
		}
	}

	/**
	 * A revelação sai com pelo menos 15 s (300 tiques) de busca antes das 13.200, em 2.000 planos da N1 e nas 20 fases do passo do jogador
	 * (o pedido sai no 1º passo com o relógio na hora dela ou depois: até 19 tiques; a 10ª onda: com a hora até as 12.900, o mínimo era
	 * 14,05 s). A rodada do A-11d (22/11/2026): a sorteada às 13.066 tinha 6,7 s e saiu em "nenhum lugar serviu a tempo".
	 */
	@Test
	void aRevelacaoSaiComPeloMenos15sDeBusca() {
		for (int k = 0; k < 2000; k++) {
			PlanoDaNoite plano = PlanoDaNoite.gerar(Genomas.mistura(9100L + k), 1, ParametrosDaNoite.NORMAL, false);
			for (int fase = 0; fase < 20; fase++) {
				int r = plano.revelacao + Math.floorMod(fase - plano.revelacao, 20);
				assertTrue(plano.revelacao >= 12_650 && JanelaDaNoite.REVELACAO_FIM - r >= 300,
						"a revelação às " + plano.revelacao + " sai às " + r + " (a fase " + fase + "), com " + (JanelaDaNoite.REVELACAO_FIM - r)
								+ " tiques de busca; " + plano.resumo());
			}
		}
	}
}
