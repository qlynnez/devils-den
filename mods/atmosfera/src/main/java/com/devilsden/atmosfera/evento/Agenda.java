package com.devilsden.atmosfera.evento;

import java.util.function.DoubleSupplier;

/**
 * A agenda do clima: para cada tipo de evento, até quando ele dura (se está ativo) e a partir de
 * quando pode começar de novo. Os tempos são o "game time" do mundo, em ticks.
 *
 * Lógica pura, sem Minecraft: testada por AgendaTest. Quem roda o relógio é o Eventos.
 */
public final class Agenda {
	private final long[] fim = new long[TipoDeEvento.values().length];
	private final long[] proximo = new long[TipoDeEvento.values().length];

	public boolean ativo(TipoDeEvento tipo, long agora) {
		return this.fim[tipo.ordinal()] > agora;
	}

	/** Quantos ticks faltam para o evento acabar (0 se não está ativo). */
	public long restante(TipoDeEvento tipo, long agora) {
		return Math.max(0, this.fim[tipo.ordinal()] - agora);
	}

	public long fim(TipoDeEvento tipo) {
		return this.fim[tipo.ordinal()];
	}

	public long proximo(TipoDeEvento tipo) {
		return this.proximo[tipo.ordinal()];
	}

	/** Já passou o intervalo e o evento não está ativo: pode começar. */
	public boolean podeComecar(TipoDeEvento tipo, long agora) {
		return !this.ativo(tipo, agora) && agora >= this.proximo[tipo.ordinal()];
	}

	/** Estava ativo e o tempo acabou neste tick (ou antes, e ninguém encerrou). */
	public boolean acabou(TipoDeEvento tipo, long agora) {
		long f = this.fim[tipo.ordinal()];
		return f > 0 && f <= agora;
	}

	public void comecar(TipoDeEvento tipo, long agora, long duracao) {
		this.fim[tipo.ordinal()] = agora + Math.max(1, duracao);
	}

	/** Encerra o evento (se estava ativo) e marca a próxima vez. */
	public void encerrar(TipoDeEvento tipo, long agora, long intervalo) {
		this.fim[tipo.ordinal()] = 0;
		this.proximo[tipo.ordinal()] = agora + Math.max(0, intervalo);
	}

	/** Adia o começo (por exemplo, a grande erupção sem ninguém perto de um vulcão). */
	public void adiar(TipoDeEvento tipo, long agora, long espera) {
		this.proximo[tipo.ordinal()] = agora + Math.max(0, espera);
	}

	/** Num mundo novo, sorteia a primeira vez de cada evento dentro do intervalo dele. */
	public void sortearPrimeiraVez(long agora, DoubleSupplier sorteio) {
		for (TipoDeEvento tipo : TipoDeEvento.values()) {
			this.proximo[tipo.ordinal()] = agora + tipo.intervalo(sorteio.getAsDouble());
		}
	}

	/** Para salvar e carregar (EstadoDoClima). */
	public long[] comoNumeros() {
		long[] numeros = new long[this.fim.length * 2];
		System.arraycopy(this.fim, 0, numeros, 0, this.fim.length);
		System.arraycopy(this.proximo, 0, numeros, this.fim.length, this.proximo.length);
		return numeros;
	}

	public void deNumeros(long[] numeros) {
		if (numeros.length != this.fim.length * 2) {
			return;
		}
		System.arraycopy(numeros, 0, this.fim, 0, this.fim.length);
		System.arraycopy(numeros, this.fim.length, this.proximo, 0, this.proximo.length);
	}
}
