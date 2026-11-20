package com.devilsden.dev.client;

import java.io.IOException;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

import com.devilsden.dev.roteiro.Wav;

/**
 * O WAV que o jogo grava (o pacote 2 da E1, 20/11/2026): o escritor "wave" do OpenAL Soft, ligado pelo ambiente do processo do jogo
 * ({@code ALSOFT_DRIVERS=wave} e {@code ALSOFT_CONF} apontando um alsoft.ini com {@code [wave] file=...}; o {@code som_wav.sh} da pasta do
 * integrador os põe). O WAV do jogo é UM só, da abertura ao fechamento do jogo; o {@code gravar} e o {@code gravar_som} copiam dele o
 * trecho de cada passo (o {@link TrechoDeSom}).
 * <p>
 * Ligado, o som não sai no alto-falante: o mix inteiro vai para o arquivo, no tempo real (o escritor conta o relógio e alcança o atraso).
 */
final class SomDoJogo {
	/** O WAV achado (ou o porquê de não haver), lido uma vez: o aparelho do som abre antes do roteiro começar. */
	private static Estado estado;

	record Estado(Path wav, String porQueNao) {
	}

	private SomDoJogo() {
	}

	static synchronized Estado estado() {
		if (estado == null || estado.wav() == null) {
			estado = descobrir();
		}
		return estado;
	}

	private static Estado descobrir() {
		String conf = System.getenv("ALSOFT_CONF");
		if (conf == null || conf.isBlank()) {
			return new Estado(null, "o jogo abriu sem o ALSOFT_CONF: o som foi ao alto-falante, sem o WAV (o som_wav.sh liga; o doc 05)");
		}
		List<String> linhas;
		try {
			linhas = Files.readAllLines(Path.of(conf), StandardCharsets.UTF_8);
		} catch (IOException | RuntimeException e) {
			return new Estado(null, "o ALSOFT_CONF não se lê (" + conf + "): " + e);
		}
		if (!Wav.pedeWave(System.getenv("ALSOFT_DRIVERS")) && !Wav.pedeWave(Wav.valorDoIni(linhas, "general", "drivers"))) {
			return new Estado(null, "o OpenAL não pediu o escritor wave (nem o ALSOFT_DRIVERS nem o drivers do " + conf + ")");
		}
		String arquivo = Wav.arquivoDoIni(linhas);
		if (arquivo == null) {
			return new Estado(null, "o " + conf + " não tem o [wave] file");
		}
		Path wav = Path.of(arquivo);
		try {
			// o WAV de uma rodada de antes não vale: o deste jogo nasce quando o aparelho do som abre, depois do processo
			long jogo = ManagementFactory.getRuntimeMXBean().getStartTime();
			if (!Files.isRegularFile(wav) || Files.getLastModifiedTime(wav).toMillis() < jogo - 5_000) {
				return new Estado(null, "o WAV " + wav + " não é deste jogo (o OpenAL não abriu o escritor: veja o 'OpenAL initialized on device' "
						+ "no log do jogo)");
			}
		} catch (IOException e) {
			return new Estado(null, "o WAV " + wav + " não se lê: " + e);
		}
		return new Estado(wav, null);
	}

	/** O tamanho de agora do WAV do jogo (pelo canal: o tamanho da entrada do diretório pode atrasar enquanto o arquivo cresce). */
	static long tamanho(Path wav) throws IOException {
		try (FileChannel c = FileChannel.open(wav, StandardOpenOption.READ)) {
			return c.size();
		}
	}

	/** O formato do WAV do jogo, pelo cabeçalho que o escritor pôs ao abrir. */
	static Wav.Formato formato(Path wav) throws IOException {
		try (InputStream in = Files.newInputStream(wav)) {
			return Wav.ler(in.readNBytes(4096));
		}
	}
}
