package com.devilsden.dev.roteiro;

import java.util.List;

/**
 * Um passo do roteiro de teste: a ação, os argumentos e a linha do arquivo (para a mensagem de erro).
 */
public record Passo(String acao, List<String> args, int linha) {
	public String texto(int i) {
		return this.args.get(i);
	}

	public int inteiro(int i) {
		return Integer.parseInt(this.args.get(i));
	}

	public long longo(int i) {
		return Long.parseLong(this.args.get(i));
	}

	/** Um número com ponto (os segundos do movimento, o brilho, os ângulos; E1, 19/11/2026). NaN e infinito não valem. */
	public double decimal(int i) {
		double d = Double.parseDouble(this.args.get(i));
		if (Double.isNaN(d) || Double.isInfinite(d)) {
			throw new NumberFormatException("não é um número: " + this.args.get(i));
		}
		return d;
	}

	/** Uma coordenada ou um ângulo: o número, ou {@code ~} / {@code ~N} relativo a onde o jogador está (como nos comandos do jogo). */
	public Coordenada coordenada(int i) {
		String s = this.args.get(i);
		if (s.startsWith("~")) {
			String resto = s.substring(1);
			return new Coordenada(true, resto.isEmpty() ? 0 : decimalDe(resto, s));
		}
		return new Coordenada(false, decimalDe(s, s));
	}

	/** Os argumentos a partir de {@code i}, juntos de novo com espaço (para o texto de um comando). */
	public String resto(int i) {
		return String.join(" ", this.args.subList(i, this.args.size()));
	}

	private static double decimalDe(String numero, String original) {
		double d = Double.parseDouble(numero);
		if (Double.isNaN(d) || Double.isInfinite(d)) {
			throw new NumberFormatException("não é um número: " + original);
		}
		return d;
	}

	/** Uma coordenada do roteiro: absoluta, ou relativa (somada à base: a posição dos pés, ou o ângulo de agora). */
	public record Coordenada(boolean relativa, double valor) {
		public double resolver(double base) {
			return this.relativa ? base + this.valor : this.valor;
		}
	}
}
