package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.MaquinaDaCriatura;
import com.devilsden.criaturas.entidade.MaquinaDaCriatura.Saida;
import com.devilsden.criaturas.entidade.Ordem;

import org.junit.jupiter.api.Test;

/** A máquina de estados mínima (a lista da V0, V0-16 e V0-18): o atordoa e volta, as ordens, os tempos. */
class MaquinaDaCriaturaTest {
	/** Roda os tiques até a saída pedida; devolve quantos foram. */
	static int ate(MaquinaDaCriatura m, boolean temAlvo, Saida esperada) {
		for (int t = 1; t <= 10_000; t++) {
			if (m.tique(temAlvo) == esperada) {
				return t;
			}
		}
		throw new AssertionError("a saída " + esperada + " não veio; a fase " + m.fase());
	}

	@Test
	void atordoaLevantaEVoltaACacar() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.ordenar(Ordem.CACAR);
		assertEquals(Fase.CACA, m.fase());
		assertTrue(m.pedirAtordoado(100));
		assertEquals(Fase.ATORDOADA, m.fase());
		assertTrue(m.fase().parada(), "atordoada, a IA para");
		assertFalse(m.pedirAtordoado(100), "a mesma pancada não renova o tempo");
		assertEquals(100, ate(m, true, Saida.LEVANTOU), "o atordoado dura o pedido");
		assertEquals(Fase.LEVANTANDO, m.fase());
		assertEquals(MaquinaDaCriatura.TIQUES_LEVANTANDO, ate(m, true, Saida.VOLTOU), "o levantar de 1 s");
		assertEquals(Fase.CACA, m.fase(), "com o alvo, volta a caçar");
	}

	@Test
	void semAlvoQuemCacavaVoltaProcurando() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.ordenar(Ordem.CACAR);
		m.pedirAtordoado(80);
		ate(m, false, Saida.VOLTOU);
		assertEquals(Fase.PROCURA, m.fase());
		MaquinaDaCriatura e = new MaquinaDaCriatura();
		e.pedirAtordoado(80);
		ate(e, false, Saida.VOLTOU);
		assertEquals(Fase.ESPREITA, e.fase(), "quem espreitava volta a espreitar");
	}

	@Test
	void saindoDaTerraEhParadaEVaiParaAOrdem() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.emergir();
		assertEquals(Fase.EMERGINDO, m.fase());
		assertFalse(m.pedirAtordoado(100), "saindo da terra, nada a atordoa (invulnerável)");
		m.ordenar(Ordem.CACAR);
		assertEquals(Fase.EMERGINDO, m.fase(), "a ordem fica para depois do sair");
		assertEquals(MaquinaDaCriatura.TIQUES_EMERGINDO, ate(m, true, Saida.MUDOU));
		assertEquals(Fase.CACA, m.fase());
	}

	@Test
	void enterrarSomeNoFimERecolherNaHora() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.ordenar(Ordem.CACAR);
		assertFalse(m.ordenar(Ordem.ENTERRAR));
		assertEquals(Fase.ENTERRANDO, m.fase());
		m.ordenar(Ordem.ENTERRAR);
		assertFalse(m.pedirAtordoado(100), "se enterrando, não atordoa");
		m.ordenar(Ordem.CACAR);
		assertEquals(Fase.ENTERRANDO, m.fase(), "o enterrar não volta");
		assertEquals(MaquinaDaCriatura.TIQUES_ENTERRANDO, ate(m, true, Saida.SUMIR));
		assertTrue(new MaquinaDaCriatura().ordenar(Ordem.RECOLHER), "o RECOLHER tira na hora");
		MaquinaDaCriatura a = new MaquinaDaCriatura();
		a.pedirAtordoado(100);
		assertTrue(a.ordenar(Ordem.RECOLHER), "até atordoada");
	}

	@Test
	void asOrdensDeAndar() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.ordenar(Ordem.PROCURAR);
		assertEquals(Fase.PROCURA, m.fase());
		m.ordenar(Ordem.RONDAR);
		assertEquals(Fase.ESPREITA, m.fase());
		m.ordenar(Ordem.CACAR);
		assertEquals(Fase.CACA, m.fase());
		m.pedirAtordoado(10);
		m.ordenar(Ordem.RONDAR);
		assertEquals(Fase.ATORDOADA, m.fase(), "atordoada, a ordem de andar espera");
		ate(m, false, Saida.VOLTOU);
		assertEquals(Fase.ESPREITA, m.fase(), "e vale ao voltar");
	}

	@Test
	void oDefinirDoComando() {
		MaquinaDaCriatura m = new MaquinaDaCriatura();
		m.definir(Fase.ATORDOADA, 0);
		assertEquals(MaquinaDaCriatura.ATORDOADO_MIN, m.tiques());
		m.definir(Fase.EMERGINDO, 0);
		assertEquals(MaquinaDaCriatura.TIQUES_EMERGINDO, m.tiques());
		m.definir(Fase.CACA, 99);
		assertEquals(0, m.tiques());
		assertTrue(MaquinaDaCriatura.ATORDOADO_MIN == 80 && MaquinaDaCriatura.ATORDOADO_MAX == 160, "o dano acumulado: de 4 a 8 s");
	}
}
