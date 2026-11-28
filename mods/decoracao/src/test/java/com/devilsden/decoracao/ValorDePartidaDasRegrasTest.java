package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * A TRAVA DO VALOR DE PARTIDA (a reverificação do integrador da autoauditoria final, 14/11/2026): as três RegraDaAutoauditoria (a do Carros, a
 * das Ruínas e a da decoração) saem do jogo com os consertos LIGADOS (o ThreadLocal com o valor de partida "fora da regra de antes"). Os testes
 * do Carros e do dev não veem o valor de partida: a NaRegraDeAntesDaAutoauditoria (registrada sozinha pelos recursos de teste do Carros, que
 * vão também para o classpath do dev) põe a regra de cada classe. A decoração tem o Carros e as Ruínas no classpath, sem esses recursos; e a
 * conta é numa linha nova, que só tem o valor de partida (e não o que um teste pôs na linha dele). A rodada de fotos de antes troca o valor de
 * partida do Carros e desfaz depois: se o desfazer faltar, este teste reprova.
 * <p>
 * A frente F6 da rota nova (28/11/2026; a regra 5 do plano da rota nova: "a regra nova entra no ValorDePartidaDasRegrasTest"): a RegraDaF6 do
 * Carros (as variações do articulado) também sai do jogo ligada; a rodada de fotos de ANTES da F6 troca o RegraDaF6.DE_PARTIDA e desfaz.
 */
class ValorDePartidaDasRegrasTest {
	@Test
	void asQuatroRegrasSaemDoJogoComOsConsertosLigados() throws InterruptedException {
		boolean[] ativa = new boolean[4];
		Thread linha = new Thread(() -> {
			ativa[0] = com.devilsden.carros.RegraDaAutoauditoria.ativa();
			ativa[1] = com.devilsden.ruinas.RegraDaAutoauditoria.ativa();
			ativa[2] = RegraDaAutoauditoria.ativa();
			ativa[3] = com.devilsden.carros.RegraDaF6.ativa();
		});
		linha.start();
		linha.join();
		assertTrue(ativa[0], "a RegraDaAutoauditoria do Carros sai do jogo na regra de antes (o valor de partida)");
		assertTrue(ativa[1], "a RegraDaAutoauditoria das Ruínas sai do jogo na regra de antes (o valor de partida)");
		assertTrue(ativa[2], "a RegraDaAutoauditoria da decoração sai do jogo na regra de antes (o valor de partida)");
		assertTrue(ativa[3], "a RegraDaF6 do Carros sai do jogo na regra de antes (o RegraDaF6.DE_PARTIDA da rodada de fotos de ANTES ficou)");
	}
}
