package com.devilsden.dev.roteiro;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * O WAV do escritor "wave" do OpenAL Soft (o pacote 2 da E1 da Alpha, 20/11/2026): o mix do jogo vai para um arquivo no lugar do
 * alto-falante quando o processo do jogo recebe {@code ALSOFT_DRIVERS=wave} e o {@code ALSOFT_CONF} com {@code [wave] file=...} (o OpenAL
 * Soft 1.23.0 do LWJGL 3.3.2 do jogo de teste; o doc 05). O escritor põe o cabeçalho com os tamanhos em 0xFFFFFFFF e só os acerta quando o
 * aparelho fecha; o trecho que o roteiro grava é a cópia dos bytes entre duas posições do arquivo, com um cabeçalho novo e os tamanhos
 * certos.
 * <p>
 * Lógica pura, sem Minecraft: testada por {@code RoteiroTest}.
 */
public final class Wav {
	/** O cabeçalho do escritor: o RIFF (12), o "fmt " de 40 bytes do WAVE_FORMAT_EXTENSIBLE (48) e o começo do "data" (8). */
	public static final int CABECALHO_DO_ESCRITOR = 68;
	private static final int PCM = 1;
	private static final int FLOAT = 3;
	private static final int EXTENSIVEL = 0xFFFE;

	private Wav() {
	}

	/**
	 * O formato de um WAV: o código (1 PCM, 3 float; o extensível traz o do subformato), os canais, a taxa, os bits, o bloco (os bytes de um
	 * quadro de amostras: os canais vezes os bytes de uma amostra), onde os dados começam e o pedaço "fmt " inteiro (copiado no trecho).
	 */
	public record Formato(int codigo, int canais, int taxa, int bits, int bloco, long inicioDosDados, byte[] fmt) {
		public long bytesPorSegundo() {
			return (long) this.taxa * this.bloco;
		}

		/** Os segundos de um tanto de bytes de dados. */
		public double segundos(long bytes) {
			return bytes / (double) this.bytesPorSegundo();
		}

		public String descricao() {
			return String.format(Locale.ROOT, "%d Hz, %d canais, %d bits%s", this.taxa, this.canais, this.bits,
					this.codigo == FLOAT ? " float" : "");
		}

		@Override
		public boolean equals(Object o) {
			return o instanceof Formato f && f.codigo == this.codigo && f.canais == this.canais && f.taxa == this.taxa && f.bits == this.bits
					&& f.bloco == this.bloco && f.inicioDosDados == this.inicioDosDados && Arrays.equals(f.fmt, this.fmt);
		}

		@Override
		public int hashCode() {
			return 31 * Long.hashCode(this.inicioDosDados) + Arrays.hashCode(this.fmt);
		}
	}

	/** Lê o formato do começo de um WAV (até o começo do pedaço "data"); o que não for WAV dá IllegalArgumentException. */
	public static Formato ler(byte[] comeco) {
		ByteBuffer b = ByteBuffer.wrap(comeco).order(ByteOrder.LITTLE_ENDIAN);
		if (comeco.length < 12 || !texto(comeco, 0).equals("RIFF") || !texto(comeco, 8).equals("WAVE")) {
			throw new IllegalArgumentException("não é um WAV (sem o RIFF/WAVE no começo)");
		}
		int pos = 12;
		byte[] fmt = null;
		while (pos + 8 <= comeco.length) {
			String id = texto(comeco, pos);
			long tamanho = Integer.toUnsignedLong(b.getInt(pos + 4));
			if (id.equals("data")) {
				if (fmt == null) {
					throw new IllegalArgumentException("o WAV não tem o pedaço fmt antes dos dados");
				}
				return formato(fmt, pos + 8L);
			}
			if (id.equals("fmt ")) {
				if (tamanho < 16 || pos + 8 + tamanho > comeco.length) {
					throw new IllegalArgumentException("o pedaço fmt do WAV está cortado");
				}
				fmt = Arrays.copyOfRange(comeco, pos + 8, pos + 8 + (int) tamanho);
			}
			pos += 8 + (int) tamanho + (int) (tamanho & 1);
		}
		throw new IllegalArgumentException("o WAV não tem o pedaço data no começo lido");
	}

	private static Formato formato(byte[] fmt, long inicioDosDados) {
		ByteBuffer f = ByteBuffer.wrap(fmt).order(ByteOrder.LITTLE_ENDIAN);
		int codigo = Short.toUnsignedInt(f.getShort(0));
		int canais = Short.toUnsignedInt(f.getShort(2));
		int taxa = f.getInt(4);
		int bloco = Short.toUnsignedInt(f.getShort(12));
		int bits = Short.toUnsignedInt(f.getShort(14));
		if (codigo == EXTENSIVEL && fmt.length >= 26) {
			codigo = Short.toUnsignedInt(f.getShort(24)); // os 2 primeiros bytes do GUID do subformato: 1 PCM, 3 float
		}
		if (codigo != PCM && codigo != FLOAT) {
			throw new IllegalArgumentException("formato do WAV sem leitura: " + codigo);
		}
		if (canais < 1 || taxa < 1 || bloco != canais * (bits / 8)) {
			throw new IllegalArgumentException("o fmt do WAV não fecha: " + canais + " canais, " + bits + " bits, bloco " + bloco);
		}
		return new Formato(codigo, canais, taxa, bits, bloco, inicioDosDados, fmt);
	}

	/**
	 * O cabeçalho de um WAV novo com o mesmo "fmt " e {@code bytesDeDados} de dados (o trecho): o RIFF com o tamanho certo, o fmt copiado e
	 * o começo do "data".
	 */
	public static byte[] cabecalho(Formato formato, long bytesDeDados) {
		int fmt = formato.fmt().length + (formato.fmt().length & 1);
		ByteBuffer b = ByteBuffer.allocate(12 + 8 + fmt + 8).order(ByteOrder.LITTLE_ENDIAN);
		b.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt((int) (4 + 8 + fmt + 8 + bytesDeDados)).put("WAVE".getBytes(StandardCharsets.US_ASCII));
		b.put("fmt ".getBytes(StandardCharsets.US_ASCII)).putInt(formato.fmt().length).put(formato.fmt());
		if ((formato.fmt().length & 1) == 1) {
			b.put((byte) 0);
		}
		b.put("data".getBytes(StandardCharsets.US_ASCII)).putInt((int) bytesDeDados);
		return b.array();
	}

	/** A posição no arquivo alinhada ao começo de um quadro de amostras (para trás), nunca antes dos dados. */
	public static long alinhar(Formato formato, long posicao) {
		long dentro = Math.max(0, posicao - formato.inicioDosDados());
		return formato.inicioDosDados() + dentro - dentro % formato.bloco();
	}

	/** Os bytes de dados de um tanto de segundos (um número inteiro de quadros de amostras). */
	public static long bytesDe(Formato formato, double segundos) {
		return Math.round(segundos * formato.taxa()) * formato.bloco();
	}

	/**
	 * O arquivo do escritor "wave" no alsoft.ini do OpenAL Soft: o {@code file} da seção {@code [wave]} (o # começa um comentário; o valor
	 * pode vir entre aspas); null sem ele.
	 */
	public static String arquivoDoIni(List<String> linhas) {
		return valorDoIni(linhas, "wave", "file");
	}

	/** Um valor do alsoft.ini: a seção ("general" é a de antes de qualquer seção) e a chave; null sem ele. */
	public static String valorDoIni(List<String> linhas, String secao, String chave) {
		String atual = "general";
		String achado = null;
		for (String bruta : linhas) {
			String linha = bruta.strip();
			if (linha.isEmpty() || linha.startsWith("#")) {
				continue;
			}
			if (linha.startsWith("[") && linha.endsWith("]")) {
				atual = linha.substring(1, linha.length() - 1).strip().toLowerCase(Locale.ROOT);
				continue;
			}
			int igual = linha.indexOf('=');
			if (igual < 0 || !atual.equals(secao) || !linha.substring(0, igual).strip().equalsIgnoreCase(chave)) {
				continue;
			}
			String valor = linha.substring(igual + 1).strip();
			if (valor.length() >= 2 && valor.startsWith("\"") && valor.endsWith("\"")) {
				valor = valor.substring(1, valor.length() - 1);
			} else {
				int comentario = valor.indexOf('#');
				valor = (comentario >= 0 ? valor.substring(0, comentario) : valor).strip();
			}
			achado = valor.isEmpty() ? null : valor; // a última vale, como no OpenAL Soft
		}
		return achado;
	}

	/** A lista de drivers do OpenAL Soft (o ALSOFT_DRIVERS, ou o drivers do ini) pede o escritor "wave"? ("-wave" o tira.) */
	public static boolean pedeWave(String drivers) {
		if (drivers == null) {
			return false;
		}
		for (String d : drivers.split(",")) {
			if (d.strip().equalsIgnoreCase("wave")) {
				return true;
			}
		}
		return false;
	}

	private static String texto(byte[] b, int pos) {
		return new String(b, pos, 4, StandardCharsets.US_ASCII);
	}
}
