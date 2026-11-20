package com.devilsden.dev.client;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Os 2 trabalhadores do fundo do {@code gravar} e do {@code gravar_som} (o pacote 2 da E1, 20/11/2026): a redução e o PNG de cada quadro,
 * e a cópia do trecho do WAV. Fora da linha do desenho (lá fica só a leitura do quadro da placa) e com a prioridade mais baixa, para pesar
 * pouco no próprio FPS; daemon: o jogo fecha sem esperar por eles (o {@code sair} espera a fila antes).
 */
final class FundoDaCaptura {
	private static final AtomicInteger N = new AtomicInteger();
	private static final ExecutorService TRABALHADORES = Executors.newFixedThreadPool(2, r -> {
		Thread t = new Thread(r, "devilsden-captura-" + N.incrementAndGet());
		t.setDaemon(true);
		t.setPriority(Thread.MIN_PRIORITY);
		return t;
	});

	private FundoDaCaptura() {
	}

	static void executar(Runnable tarefa) {
		TRABALHADORES.execute(tarefa);
	}
}
