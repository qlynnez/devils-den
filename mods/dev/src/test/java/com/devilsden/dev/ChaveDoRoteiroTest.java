package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.devilsden.dev.ChaveDoRoteiro.Resultado;
import com.devilsden.dev.roteiro.Roteiro;

/**
 * A CHAVE PEDIDA PELO ROTEIRO (M4A2h-e, 10/10/2026; ChaveDoRoteiro): o que o executor lê depois do "mundo". Vale a chave que o Rodovias do
 * mundo leu (ligada no mundo novo, ou já ligada no mundo da chave reaberto); a recusada no mundo velho sem a chave, ou sem a resposta do
 * servidor, para o roteiro. A ligação em si (a ChaveDaQuedaNaMetropole: o mundo novo, a marca do nascimento, o level.dat) é das Ruínas, com
 * o teste dela; o que o mundo devolve se confere no jogo (o roteiro m4a2h-variedade-b reabre o mundo da chave). A prova: a recusada não
 * vale, e o pedido de uma chave que não existe reprova.
 */
class ChaveDoRoteiroTest {
	@Test
	void valeAChaveQueORodoviasLeu() {
		String q = Roteiro.QUEDA_EM_TODA_METROPOLE;
		Resultado novo = new Resultado(q, true, false, true);
		Resultado reaberto = new Resultado(q, false, true, true);
		Resultado velho = new Resultado(q, false, true, false);
		Resultado semResposta = new Resultado(q, true, false, null);
		assertTrue(novo.vale(), novo.texto());
		assertTrue(novo.texto().contains("ligada no mundo novo"), novo.texto());
		assertTrue(reaberto.vale(), reaberto.texto());
		assertTrue(reaberto.texto().contains("já estava ligada"), reaberto.texto());
		// a prova: o mundo velho sem a chave e o servidor sem resposta não valem
		assertFalse(velho.vale(), velho.texto());
		assertTrue(velho.texto().contains("RECUSADA"), velho.texto());
		assertFalse(semResposta.vale(), semResposta.texto());
		assertFalse(new Resultado(q, true, false, false).vale(), "o ligar ligou, mas o Rodovias não leu: não vale");
	}

	@Test
	void soPedeAChaveQueExiste() {
		assertThrows(IllegalArgumentException.class, () -> ChaveDoRoteiro.pedir("queda_em_toda_vila"));
		// o pedido válido apaga o resultado de antes (o executor lê o do mundo novo)
		ChaveDoRoteiro.pedir(Roteiro.QUEDA_EM_TODA_METROPOLE);
		assertNull(ChaveDoRoteiro.resultado());
	}
}
