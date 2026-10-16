package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Volume;

/** Os cômodos (a 1ª leva da decoração, 15/10/2026) em casos desenhados à mão: a sala com a porta, as duas salas, o corredor, a escada, a praça. */
class ComodosTest {
	/** A caixa de 'w' x 'd' com o piso, as paredes em volta, o ar dentro e a laje do teto em y 4. */
	static Volume caixa(int w, int d) {
		Volume v = new Volume(w, 6, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, Peca.PISO);
				v.por(x, 4, z, Peca.LAJE);
				boolean borda = x == 0 || z == 0 || x == w - 1 || z == d - 1;
				for (int y = 1; y <= 3; y++) {
					v.por(x, y, z, borda ? Peca.PAREDE : Peca.AR);
				}
			}
		}
		return v;
	}

	@Test
	void aSalaComUmaPortaEhUmComodoComAEntradaNaFrenteDaPorta() {
		Volume v = caixa(8, 8);
		v.por(3, 1, 0, Peca.AR);
		v.por(3, 2, 0, Peca.AR);
		List<Comodo> c = Comodos.de(v);
		assertEquals(1, c.size(), "um cômodo só (a porta, o gargalo, fica fora)");
		Comodo sala = c.get(0);
		assertEquals(36, sala.tamanho());
		assertTrue(sala.entrada[1 * 8 + 3], "a célula na frente da porta é entrada");
		assertTrue(sala.reservada[1 * 8 + 3]);
		assertEquals(1, sala.quantasEntradas());
		// a parede norte é de encostar na célula (1, 1): bit 1 (norte) e 8 (oeste)
		assertEquals(1 | 8, sala.paredes[1 * 8 + 1]);
	}

	@Test
	void aParedeComPortaSeparaDuasSalas() {
		Volume v = caixa(13, 8);
		for (int z = 1; z < 7; z++) {
			for (int y = 1; y <= 3; y++) {
				v.por(6, y, z, Peca.PAREDE);
			}
		}
		v.por(6, 1, 3, Peca.AR);
		v.por(6, 2, 3, Peca.AR);
		List<Comodo> c = Comodos.de(v);
		assertEquals(2, c.size());
		for (Comodo sala : c) {
			assertEquals(30, sala.tamanho());
			assertEquals(1, sala.quantasEntradas(), "cada sala tem a entrada colada na porta do meio");
		}
	}

	@Test
	void oCorredorDeUmFicaLivreEASalaSemTetoNaoConta() {
		Volume v = caixa(8, 8);
		// o corredor de 1 (x = 3, de z 1 a 6) entre duas paredes: todo gargalo
		for (int z = 1; z < 7; z++) {
			for (int y = 1; y <= 3; y++) {
				v.por(2, y, z, Peca.PAREDE);
				v.por(4, y, z, Peca.PAREDE);
			}
		}
		List<Comodo> c = Comodos.de(v);
		for (Comodo sala : c) {
			assertFalse(sala.contem(3, 3), "o corredor de 1 não é cômodo (é passagem)");
		}
		// sem o teto (o estrago levou a laje), nada é cômodo
		Volume aberto = caixa(8, 8);
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				aberto.por(x, 4, z, Peca.AR);
			}
		}
		assertTrue(Comodos.de(aberto).isEmpty());
	}

	@Test
	void aEscadaReservaAVolta() {
		Volume v = caixa(8, 8);
		v.por(5, 1, 5, Peca.ESCADA_N);
		Comodo sala = Comodos.de(v).get(0);
		assertTrue(sala.reservada[4 * 8 + 4]);
		assertTrue(sala.reservada[6 * 8 + 4]);
		// entre a escada e a parede sobra 1: é passagem (o gargalo), fora do cômodo
		assertFalse(sala.contem(6, 5));
		assertFalse(sala.reservada[2 * 8 + 2]);
	}

	@Test
	void oBuracoNoTetoNaoParteOComodo() {
		// a 4ª leva (16/10/2026): a faixa de telha caída no meio do galpão (sem teto, mas com teto dos dois lados) continua do cômodo
		Volume v = caixa(20, 12);
		for (int x = 1; x < 19; x++) {
			for (int z = 5; z <= 6; z++) {
				v.por(x, 4, z, Peca.AR);
			}
		}
		List<Comodo> c = Comodos.de(v);
		assertEquals(1, c.size(), "um cômodo só");
		assertEquals(18 * 10, c.get(0).tamanho(), "a faixa sem teto também");
		assertFalse(c.get(0).entrada[5 * 20 + 9], "a beira do buraco não é entrada");
		// o terraço (a laje sem teto nenhum em volta) continua fora
		Volume terraco = caixa(8, 8);
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				terraco.por(x, 4, z, Peca.AR);
			}
		}
		assertTrue(Comodos.de(terraco).isEmpty());
	}

	@Test
	void asPortasDeCadaComodoEADistanciaPelaPassagem() {
		// a 4ª leva: a sala grande com duas portas (a da rua e a do banheiro), o banheiro com uma só; a distância passa pela porta
		Volume v = caixa(13, 8);
		for (int z = 1; z < 7; z++) {
			for (int y = 1; y <= 3; y++) {
				v.por(9, y, z, Peca.PAREDE);
			}
		}
		v.por(9, 1, 3, Peca.AR);
		v.por(9, 2, 3, Peca.AR);
		v.por(4, 1, 0, Peca.AR);
		v.por(4, 2, 0, Peca.AR);
		List<Comodo> c = Comodos.de(v);
		assertEquals(2, c.size());
		Comodo sala = c.get(0).tamanho() > c.get(1).tamanho() ? c.get(0) : c.get(1);
		Comodo banheiro = sala == c.get(0) ? c.get(1) : c.get(0);
		assertEquals(2, sala.portas);
		assertEquals(1, banheiro.portas);
		assertEquals(2, Comodos.distancia(sala, banheiro), "da sala ao banheiro: a porta e o primeiro passo dentro");
	}

	@Test
	void aOficinaDoPostoEhOConcretoDebaixoDaChapa() {
		// a 4ª leva: o piso de concreto debaixo do telhado de chapa (a oficina) conta com o 'comOficina'; debaixo da laje (a cobertura das
		// bombas), não; e o comum (de) não conta nenhum dos dois
		Volume v = new Volume(16, 8, 8);
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 8; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
				v.por(x, 4, z, x < 8 ? Peca.CHAPA : Peca.LAJE);
				boolean borda = x == 0 || x == 7 || z == 7;
				for (int y = 1; y <= 3; y++) {
					v.por(x, y, z, borda && x < 8 ? Peca.PAREDE : Peca.NADA);
				}
			}
		}
		assertTrue(Comodos.de(v).isEmpty());
		List<Comodo> c = Comodos.comOficina(v);
		assertEquals(1, c.size(), "só a oficina");
		assertEquals(6 * 7, c.get(0).tamanho());
	}

	@Test
	void aPracaATeuAbertoTemAsEntradasNaBeira() {
		Volume v = new Volume(10, 4, 10);
		for (int x = 0; x < 10; x++) {
			for (int z = 0; z < 10; z++) {
				v.por(x, 0, z, Peca.CALCADA);
			}
		}
		List<Comodo> c = Comodos.aoAr(v);
		assertEquals(1, c.size());
		assertEquals(100, c.get(0).tamanho());
		assertEquals(36, c.get(0).quantasEntradas(), "a beira do lote toda");
	}
}
