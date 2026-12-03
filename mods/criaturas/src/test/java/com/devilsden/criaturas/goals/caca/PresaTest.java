package com.devilsden.criaturas.goals.caca;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.noite.MenteDaNoite.Papel;

import org.junit.jupiter.api.Test;

/**
 * A ESCOLHA DA PRESA, linha a linha (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, a tabela 6.1, com as correções: a
 * CACADORA e a ESPREITADORA do diretor caçam presa, o ENSINO nunca; na ESPREITA ela larga ao entrar na tela).
 */
class PresaTest {
	@Test
	void quemPodeCacar() {
		assertTrue(Presa.podeCacar(Fase.ESPREITA, false, false, false, null), "a posta à mão, rondando");
		assertTrue(Presa.podeCacar(Fase.PROCURA, false, false, false, null), "procurando");
		assertTrue(Presa.podeCacar(Fase.ESPREITA, false, false, false, Papel.CACADORA), "a caçadora do diretor (a correção)");
		assertTrue(Presa.podeCacar(Fase.ESPREITA, false, false, false, Papel.ESPREITADORA), "a espreitadora do diretor");
		assertFalse(Presa.podeCacar(Fase.ESPREITA, false, false, false, Papel.ENSINO), "o ensino da N1 nunca");
		assertFalse(Presa.podeCacar(Fase.ESPREITA, false, true, false, Papel.VULTO), "a encenada não");
		assertFalse(Presa.podeCacar(Fase.ESPREITA, false, false, true, Papel.CACADORA), "a contida não");
		assertFalse(Presa.podeCacar(Fase.ESPREITA, true, false, false, null), "o jogador percebido vem primeiro");
		assertFalse(Presa.podeCacar(Fase.CACA, false, false, false, null), "na CACA, nunca");
		for (Fase f : Fase.values()) {
			if (f != Fase.ESPREITA && f != Fase.PROCURA) {
				assertFalse(Presa.podeCacar(f, false, false, false, null), f.name());
			}
		}
	}

	@Test
	void quemServeDePresa() {
		assertTrue(Presa.candidata(Fase.ESPREITA, true, true, false, true, false, false), "na rua, à vista dela, fora da tela");
		assertFalse(Presa.candidata(Fase.ESPREITA, false, true, false, true, false, false), "não é do Nether");
		assertFalse(Presa.candidata(Fase.ESPREITA, true, false, false, true, false, false), "morto");
		assertFalse(Presa.candidata(Fase.ESPREITA, true, true, true, true, false, false), "abrigado: o abrigo é seguro");
		assertFalse(Presa.candidata(Fase.ESPREITA, true, true, false, false, false, false), "ela não o vê");
		assertFalse(Presa.candidata(Fase.ESPREITA, true, true, false, true, true, false), "rondando, na tela de alguém");
		assertTrue(Presa.candidata(Fase.PROCURA, true, true, false, true, true, false), "procurando, pode à vista");
		assertFalse(Presa.candidata(Fase.PROCURA, true, true, false, true, false, true), "a fogueira afasta");
	}

	@Test
	void quandoAPresaCai() {
		assertTrue(Presa.continua(Fase.ESPREITA, false, true, false, 100, false));
		assertFalse(Presa.continua(Fase.ESPREITA, true, true, false, 100, false), "o jogador percebido: no mesmo tique");
		assertFalse(Presa.continua(Fase.CACA, false, true, false, 100, false), "a fase mudou");
		assertFalse(Presa.continua(Fase.ESPREITA, false, false, false, 100, false), "a presa morreu");
		assertFalse(Presa.continua(Fase.ESPREITA, false, true, true, 100, false), "a presa se abrigou");
		assertFalse(Presa.continua(Fase.ESPREITA, false, true, false, Presa.PRESA_TETO + 1, false), "o teto de 15 s");
		assertFalse(Presa.continua(Fase.ESPREITA, false, true, false, 100, true), "rondando, ela entrou na tela");
		assertTrue(Presa.continua(Fase.PROCURA, false, true, false, 100, true), "procurando, a tela não importa");
	}
}
