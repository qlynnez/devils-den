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

	/** Os argumentos a partir de {@code i}, juntos de novo com espaço (para o texto de um comando). */
	public String resto(int i) {
		return String.join(" ", this.args.subList(i, this.args.size()));
	}
}
