package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.MaquinaDaCriatura;
import com.devilsden.criaturas.entidade.MaquinaDaCriatura.Degrau;
import com.devilsden.criaturas.entidade.MaquinaDaCriatura.Saida;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.goals.caca.Caca;

import org.junit.jupiter.api.Test;

/**
 * Os DEGRAUS DO ATORDOADO na máquina (a V4, pacote 1; a {@code lista-v4p1.md}, A-01 a A-05): o acumulado, o grande (cai, se enterra, some e
 * sai da terra), o fogo (foge, se enterra, some, sai da terra), o enterrar e voltar do abrigo, o amanhecer que cancela a volta, as contas do
 * tempo do fogo (× 0,75 a cada vez, mínimo 20 s) e do grande (15 a 30 s ao todo).
 */
class DegrausDoAtordoadoTest {
	static int ate(MaquinaDaCriatura m, boolean temAlvo, Saida esperada) {
		return MaquinaDaCriaturaTest.ate(m, temAlvo, esperada);
	}

	@Test
	void oAcumuladoLevantaEVolta() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.ordenar(Ordem.CACAR);
		assertTrue(m.pedirAtordoado(90));
		assertEquals(Degrau.ACUMULADO, m.degrau());
		assertEquals(90, ate(m, true, Saida.LEVANTOU));
		assertEquals(MaquinaDaCriatura.TIQUES_LEVANTANDO, ate(m, true, Saida.VOLTOU));
		assertEquals(Degrau.ACUMULADO, m.degrau(), "o degrau fica até a entidade fechar a volta");
		m.fecharAVolta();
		assertEquals(Degrau.NENHUM, m.degrau());
		assertEquals(Fase.CACA, m.fase());
	}

	@Test
	void oGrandeCaiSeEnterraSomeEVolta() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.ordenar(Ordem.CACAR);
		assertTrue(m.pedirAtordoadoGrande(50, 300));
		assertEquals(Fase.ATORDOADA, m.fase());
		assertEquals(Degrau.GRANDE, m.degrau());
		assertFalse(m.pedirAtordoado(100), "caída, nada renova");
		assertFalse(m.pedirAtordoadoGrande(50, 300));
		assertEquals(50, ate(m, true, Saida.MUDOU), "a queda");
		assertEquals(Fase.ENTERRANDO, m.fase());
		assertEquals(MaquinaDaCriatura.TIQUES_ENTERRANDO, ate(m, true, Saida.ENTERROU), "o enterrar");
		assertEquals(Fase.SUMIDA, m.fase());
		assertTrue(m.fase().parada(), "sumida, a IA para");
		assertEquals(300, ate(m, true, Saida.REAPARECEU), "o tempo sumida");
		assertEquals(Fase.EMERGINDO, m.fase());
		assertEquals(MaquinaDaCriatura.TIQUES_EMERGINDO, ate(m, true, Saida.VOLTOU), "sai da terra e VOLTA (não só muda)");
		assertEquals(Fase.CACA, m.fase(), "com o alvo, caça");
		assertEquals(Degrau.GRANDE, m.degrau());
	}

	@Test
	void oFogoFogeSeEnterraSomeEVolta() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.ordenar(Ordem.PROCURAR);
		assertTrue(m.pedirFuga(40, 900));
		assertEquals(Fase.FUGINDO, m.fase());
		assertFalse(m.fase().parada(), "fugindo, a IA anda (a meta da fuga)");
		assertTrue(m.fase().ocupada(), "fugindo, as ordens de andar esperam");
		m.ordenar(Ordem.CACAR);
		assertEquals(Fase.FUGINDO, m.fase(), "a ordem do diretor não interrompe a fuga");
		assertFalse(m.pedirFuga(40, 900), "o fogo de novo, fugindo, nada muda");
		assertEquals(40, ate(m, false, Saida.MUDOU), "a fuga");
		assertEquals(Fase.ENTERRANDO, m.fase());
		assertEquals(MaquinaDaCriatura.TIQUES_ENTERRANDO, ate(m, false, Saida.ENTERROU));
		assertEquals(900, ate(m, false, Saida.REAPARECEU));
		assertEquals(MaquinaDaCriatura.TIQUES_EMERGINDO, ate(m, false, Saida.VOLTOU));
		assertEquals(Fase.CACA, m.fase(), "a ordem guardada vale na volta");
		assertEquals(Degrau.FOGO, m.degrau());
	}

	@Test
	void oFogoValeSobreACaidaMasNaoSaindoDaTerra() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.ordenar(Ordem.CACAR);
		m.pedirAtordoado(100);
		assertTrue(m.pedirFuga(40, 900), "caída e queimada: grita e foge");
		assertEquals(Degrau.FOGO, m.degrau());
		MaquinaDaCriatura e = new MaquinaDaCriatura();
		e.emergir();
		assertFalse(e.pedirFuga(40, 900), "saindo da terra, invulnerável");
	}

	@Test
	void oAmanhecerCancelaAVolta() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.ordenar(Ordem.CACAR);
		m.pedirFuga(40, 900);
		ate(m, false, Saida.MUDOU);
		ate(m, false, Saida.ENTERROU);
		assertEquals(Fase.SUMIDA, m.fase());
		assertFalse(m.ordenar(Ordem.ENTERRAR));
		assertEquals(1, ate(m, false, Saida.SUMIR), "sumida, o amanhecer a tira do mundo no tique seguinte");
		MaquinaDaCriatura f = new MaquinaDaCriatura();
		f.pedirFuga(40, 900);
		f.ordenar(Ordem.ENTERRAR);
		assertEquals(MaquinaDaCriatura.TIQUES_ENTERRANDO, ate(f, false, Saida.SUMIR), "fugindo, o amanhecer: se enterra e sai, sem volta");
		assertTrue(new MaquinaDaCriatura().ordenar(Ordem.RECOLHER));
	}

	@Test
	void oEnterrarEVoltarDoAbrigo() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.ordenar(Ordem.PROCURAR);
		assertTrue(m.enterrarEVoltar(60));
		assertEquals(Fase.ENTERRANDO, m.fase());
		assertEquals(Degrau.NENHUM, m.degrau(), "não é atordoado: nenhuma imunidade, nenhuma marca");
		assertEquals(MaquinaDaCriatura.TIQUES_ENTERRANDO, ate(m, false, Saida.ENTERROU));
		assertEquals(60, ate(m, false, Saida.REAPARECEU));
		assertEquals(MaquinaDaCriatura.TIQUES_EMERGINDO, ate(m, false, Saida.VOLTOU));
		assertEquals(Fase.PROCURA, m.fase(), "volta à fase de antes");
		MaquinaDaCriatura a = new MaquinaDaCriatura();
		a.pedirAtordoado(100);
		assertFalse(a.enterrarEVoltar(60), "caída, o abrigo não a enterra");
	}

	@Test
	void oEmergirDoDiretorNaoEhVolta() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.emergir();
		m.ordenar(Ordem.CACAR);
		assertEquals(MaquinaDaCriatura.TIQUES_EMERGINDO, ate(m, true, Saida.MUDOU), "o sair da terra do diretor é MUDOU, não VOLTOU");
	}

	@Test
	void oTempoDoFogoEDoGrande() {
		assertEquals(900, Caca.tiquesDoFogo(900, 0));
		assertEquals(675, Caca.tiquesDoFogo(900, 1), "−25% na 2ª vez da noite");
		assertEquals(506, Caca.tiquesDoFogo(900, 2));
		assertEquals(Caca.FOGO_PISO, Caca.tiquesDoFogo(900, 3), "o mínimo de 20 s");
		assertEquals(1800, Caca.tiquesDoFogo(2400, 1));
		for (int fogos = 0; fogos < 10; fogos++) {
			int t = Caca.tiquesDoFogo(Caca.FOGO_MIN, fogos);
			assertTrue(t >= Caca.FOGO_PISO && t <= Caca.FOGO_MAX, "o fogo " + fogos + ": " + t);
		}
		for (int total = Caca.GRANDE_TOTAL_MIN; total <= Caca.GRANDE_TOTAL_MAX; total += 25) {
			for (int queda = Caca.GRANDE_QUEDA_MIN; queda <= Caca.GRANDE_QUEDA_MAX; queda += 10) {
				int tudo = queda + MaquinaDaCriatura.TIQUES_ENTERRANDO + Caca.tiquesSumidaDoGrande(total, queda) + MaquinaDaCriatura.TIQUES_EMERGINDO;
				assertEquals(total, tudo, "o grande inteiro dura o sorteado (15 a 30 s)");
			}
		}
		assertTrue(Caca.IMUNE_MIN == 160 && Caca.IMUNE_MAX == 300, "a imunidade de 8 a 15 s");
		assertTrue(Caca.FUGA_MIN == 30 && Caca.FUGA_MAX == 60, "a fuga de 1,5 a 3 s");
	}
}
