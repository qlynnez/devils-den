package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.noite.JanelaDaNoite;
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

import org.junit.jupiter.api.Test;

/**
 * AS REGRAS DA MENTE, uma a uma (a V5, pacote 1, 20/11/2026; a lista da V5, V5-12, V5-14, V5-15, V5-18, V5-19, V5-25): as bordas do título, a
 * intensidade, a pista dosada, o Medo só na subida, a Escuridão só no auge e as duas da N8 que nunca chegam juntas. Sem o jogo.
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
}
