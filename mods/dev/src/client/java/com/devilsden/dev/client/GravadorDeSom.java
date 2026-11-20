package com.devilsden.dev.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.devilsden.dev.roteiro.Passo;
import com.devilsden.dev.roteiro.Roteiro;

/**
 * O passo {@code gravar_som SEGUNDOS NOME [fundo]} (o pacote 2 da E1 da Alpha, 20/11/2026): o trecho de SEGUNDOS do WAV do jogo em
 * {@code saida/NOME/som.wav}, com o {@code som.csv} (o formato e de onde veio). Sem o WAV do jogo (o jogo aberto sem o escritor wave), o
 * passo escreve o ERRO com o porquê e o roteiro segue. O {@code lab/analisa_som.py} mede o trecho (o RT60, o centroide, o nível, o vento)
 * e desenha o espectrograma.
 */
final class GravadorDeSom {
	private final Passo passo;
	private final String nome;
	private final boolean fundo;
	private final TrechoDeSom trecho;

	private GravadorDeSom(Passo passo, TrechoDeSom trecho) {
		this.passo = passo;
		this.nome = passo.texto(1);
		this.fundo = Roteiro.temOpcao(passo, "fundo");
		this.trecho = trecho;
	}

	/** Marca o começo do trecho; sem o WAV do jogo, IllegalStateException com o porquê. */
	static GravadorDeSom comecar(Passo passo, Path dir) throws IOException {
		Path pasta = dir.resolve("saida").resolve(passo.texto(1));
		Files.createDirectories(pasta);
		Files.deleteIfExists(pasta.resolve("som.csv"));
		return new GravadorDeSom(passo, TrechoDeSom.comecar(pasta.resolve("som.wav"), passo.inteiro(0)));
	}

	Passo passo() {
		return this.passo;
	}

	String nome() {
		return this.nome;
	}

	boolean fundo() {
		return this.fundo;
	}

	/** O WAV passou do fim do trecho e a cópia acabou. */
	boolean pronto() {
		return this.trecho.pronto();
	}

	/** Fecha o trecho (cortado: copia o que houver) e devolve a linha do log. */
	String terminar(boolean cortada) {
		if (cortada) {
			this.trecho.cortar();
		}
		this.trecho.escreverCsv(this.nome);
		if (this.trecho.erro() != null || this.trecho.segundos() <= 0) {
			return "ERRO: o gravar_som " + this.nome + " não gravou: " + (this.trecho.erro() != null ? this.trecho.erro() : "o trecho saiu vazio");
		}
		return "gravar_som " + this.nome + (cortada ? " CORTADO" : "") + ": " + this.trecho.resumo();
	}
}
