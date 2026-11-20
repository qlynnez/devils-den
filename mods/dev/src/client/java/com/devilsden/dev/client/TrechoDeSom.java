package com.devilsden.dev.client;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.devilsden.dev.roteiro.Wav;

/**
 * Um trecho do WAV do jogo (o pacote 2 da E1, 20/11/2026): a posição do arquivo no começo do passo e a de SEGUNDOS depois; quando o WAV
 * passa do fim, a cópia (no fundo) vira {@code saida/NOME/som.wav}, com o cabeçalho certo, e o {@code som.csv} diz de onde veio.
 * <p>
 * A posição é o tamanho do arquivo: o escritor grava a cada ~10 ms e a biblioteca do C junta até 4 KB (~21 ms a 48 kHz, 16 bits, 2
 * canais) antes de escrever, então o trecho começa até ~30 ms antes do passo (o som do passo nunca fica de fora do começo).
 */
final class TrechoDeSom {
	private static final String CABECALHO_DO_CSV = "nome,segundos_pedidos,segundos,inicio_no_wav_s,taxa,canais,bits,formato,wav_do_jogo,cortado,data";
	/** No {@code sair}, a cópia do trecho cortado espera até isto. */
	private static final long ESPERA_NO_SAIR_MS = 5_000;

	private final Path wav;
	private final Wav.Formato formato;
	private final long inicio;
	private final long fim;
	private final Path destino;
	private final double segundosPedidos;
	private volatile long copiados = -1;
	private volatile String erro;
	private volatile boolean pedido;
	private boolean cortado;

	private TrechoDeSom(Path wav, Wav.Formato formato, long inicio, double segundos, Path destino) {
		this.wav = wav;
		this.formato = formato;
		this.inicio = inicio;
		this.fim = inicio + Wav.bytesDe(formato, segundos);
		this.destino = destino;
		this.segundosPedidos = segundos;
	}

	/** Marca o começo do trecho agora; sem o WAV do jogo, IllegalStateException com o porquê (o passo escreve o ERRO). */
	static TrechoDeSom comecar(Path destino, double segundos) throws IOException {
		SomDoJogo.Estado e = SomDoJogo.estado();
		if (e.wav() == null) {
			throw new IllegalStateException(e.porQueNao());
		}
		Wav.Formato f = SomDoJogo.formato(e.wav());
		long inicio = Wav.alinhar(f, SomDoJogo.tamanho(e.wav()));
		Files.deleteIfExists(destino);
		return new TrechoDeSom(e.wav(), f, inicio, segundos, destino);
	}

	/** true quando o trecho está no destino (ou deu erro): o WAV passou do fim, e a cópia do fundo acabou. */
	boolean pronto() {
		if (this.copiados >= 0 || this.erro != null) {
			return true;
		}
		if (!this.pedido) {
			try {
				long agora = SomDoJogo.tamanho(this.wav);
				if (agora < this.inicio) {
					this.erro = "o WAV do jogo recomeçou no meio do trecho (o OpenAL reabriu o aparelho do som)";
					return true;
				}
				if (agora >= this.fim) {
					this.pedido = true;
					FundoDaCaptura.executar(() -> this.copiar(this.fim));
				}
			} catch (IOException ex) {
				this.erro = "o WAV do jogo não se lê: " + ex;
				return true;
			}
		}
		return false;
	}

	/** O roteiro acabou antes (o {@code sair}, o TEMPO ESGOTADO): copia o que o WAV tiver até agora, e espera a cópia (até 5 s). */
	void cortar() {
		if (!this.pedido && this.erro == null) {
			this.pedido = true;
			try {
				long agora = Wav.alinhar(this.formato, SomDoJogo.tamanho(this.wav));
				this.cortado = agora < this.fim;
				this.copiar(Math.max(this.inicio, Math.min(this.fim, agora)));
			} catch (IOException ex) {
				this.erro = "o WAV do jogo não se lê: " + ex;
			}
		}
		long limite = System.currentTimeMillis() + ESPERA_NO_SAIR_MS;
		while (this.copiados < 0 && this.erro == null && System.currentTimeMillis() < limite) {
			try {
				Thread.sleep(10);
			} catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
				return;
			}
		}
	}

	private void copiar(long ate) {
		long n = ate - this.inicio;
		try (FileChannel de = FileChannel.open(this.wav, StandardOpenOption.READ);
				FileChannel para = FileChannel.open(this.destino, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
						StandardOpenOption.WRITE)) {
			para.write(ByteBuffer.wrap(Wav.cabecalho(this.formato, n)));
			long feito = 0;
			while (feito < n) {
				long k = de.transferTo(this.inicio + feito, n - feito, para);
				if (k <= 0) {
					throw new IOException("o WAV do jogo acabou antes do fim do trecho (" + feito + " de " + n + " bytes)");
				}
				feito += k;
			}
			this.copiados = n;
		} catch (IOException | RuntimeException ex) {
			this.erro = "a cópia do trecho falhou: " + ex;
		}
	}

	String erro() {
		return this.erro;
	}

	/** Os segundos copiados (0 sem a cópia). */
	double segundos() {
		return this.copiados < 0 ? 0 : this.formato.segundos(this.copiados);
	}

	Wav.Formato formato() {
		return this.formato;
	}

	/** O som.csv ao lado do som.wav: o trecho, de onde ele veio no WAV do jogo e o formato. */
	void escreverCsv(String nome) {
		if (this.copiados < 0) {
			return;
		}
		Wav.Formato f = this.formato;
		String linha = String.join(",", nome, f(this.segundosPedidos, 3), f(this.segundos(), 3),
				f(f.segundos(this.inicio - f.inicioDosDados()), 3), String.valueOf(f.taxa()), String.valueOf(f.canais()),
				String.valueOf(f.bits()), f.codigo() == 3 ? "float" : "pcm", this.wav.toString().replace(',', ' '), this.cortado ? "sim" : "nao",
				LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
		try {
			Files.writeString(this.destino.resolveSibling("som.csv"), CABECALHO_DO_CSV + "\n" + linha + "\n", StandardCharsets.UTF_8);
		} catch (IOException ex) {
			this.erro = "o som.csv não se gravou: " + ex;
		}
	}

	/** A parte do som na linha do log. */
	String resumo() {
		if (this.erro != null) {
			return "ERRO no som: " + this.erro;
		}
		return String.format(Locale.ROOT, "som %.2f s (%s)%s em %s", this.segundos(), this.formato.descricao(),
				this.cortado ? ", CORTADO" : "", this.destino.getParent().getFileName() + "/" + this.destino.getFileName());
	}

	private static String f(double v, int casas) {
		return String.format(Locale.ROOT, "%." + casas + "f", v);
	}
}
