package com.devilsden.graficos;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A ENTREGA DO SHADER (a G3, 21/11/2026; [crit-tec M11]): copia se falta, regrava quando o SHA-256 difere (a troca de versão), não toca o
 * igual, nunca toca o {@code DevilsDenShaders.zip.txt} (as opções do jogador), e o zip sem a pasta shaders/ não se copia.
 */
class EntregaDoShaderTest {
	@TempDir
	Path jogo;

	static byte[] zip(String versao, boolean comShaders) throws IOException {
		ByteArrayOutputStream b = new ByteArrayOutputStream();
		try (ZipOutputStream z = new ZipOutputStream(b)) {
			z.putNextEntry(new ZipEntry(comShaders ? "shaders/shaders.properties" : "LEIA.txt"));
			z.write(("profile.BAIXO = !SHADOW_COLOR\n# a versão " + versao + "\n").getBytes(StandardCharsets.UTF_8));
			z.closeEntry();
		}
		return b.toByteArray();
	}

	@Test
	void copiaSeFalta() throws IOException {
		Path sp = this.jogo.resolve("shaderpacks");
		byte[] a = zip("A", true);
		assertEquals(EntregaDoShader.Resultado.COPIADO, EntregaDoShader.entregar(a, sp));
		assertArrayEquals(a, Files.readAllBytes(sp.resolve(EntregaDoShader.NOME)));
		assertFalse(Files.exists(sp.resolve(EntregaDoShader.NOME + ".novo")), "nenhum temporário fica");
	}

	@Test
	void aTrocaDeVersaoRegravaENaoTocaAsOpcoesDoJogador() throws IOException {
		Path sp = this.jogo.resolve("shaderpacks");
		Files.createDirectories(sp);
		byte[] velho = zip("velha", true);
		byte[] novo = zip("nova", true);
		assertNotEquals(EntregaDoShader.sha256(velho), EntregaDoShader.sha256(novo));
		Files.write(sp.resolve(EntregaDoShader.NOME), velho);
		byte[] opcoes = "SHADOW_COLOR=false\nTAAU=true\n# do jogador\n".getBytes(StandardCharsets.ISO_8859_1);
		Path txt = sp.resolve(EntregaDoShader.NOME + ".txt");
		Files.write(txt, opcoes);
		FileTime antes = FileTime.fromMillis(1_700_000_000_000L);
		Files.setLastModifiedTime(txt, antes);
		assertEquals(EntregaDoShader.Resultado.REGRAVADO, EntregaDoShader.entregar(novo, sp));
		assertArrayEquals(novo, Files.readAllBytes(sp.resolve(EntregaDoShader.NOME)), "a pasta tem a versão nova");
		assertArrayEquals(opcoes, Files.readAllBytes(txt), "o .zip.txt intacto, byte a byte");
		assertEquals(antes, Files.getLastModifiedTime(txt), "o .zip.txt nem foi aberto para escrita");
		assertFalse(Files.exists(sp.resolve(EntregaDoShader.NOME + ".novo")));
	}

	@Test
	void oIgualNaoSeToca() throws IOException {
		Path sp = this.jogo.resolve("shaderpacks");
		byte[] a = zip("A", true);
		EntregaDoShader.entregar(a, sp);
		FileTime marca = FileTime.fromMillis(1_600_000_000_000L);
		Files.setLastModifiedTime(sp.resolve(EntregaDoShader.NOME), marca);
		assertEquals(EntregaDoShader.Resultado.IGUAL, EntregaDoShader.entregar(a.clone(), sp));
		assertEquals(marca, Files.getLastModifiedTime(sp.resolve(EntregaDoShader.NOME)), "a 2ª abertura não regrava");
	}

	@Test
	void oZipSemShadersNaoSeCopia() throws IOException {
		Path sp = this.jogo.resolve("shaderpacks");
		assertEquals(EntregaDoShader.Resultado.SEM_SHADER_NO_JAR, EntregaDoShader.entregar(zip("A", false), sp));
		assertEquals(EntregaDoShader.Resultado.SEM_SHADER_NO_JAR, EntregaDoShader.entregar(null, sp));
		assertEquals(EntregaDoShader.Resultado.SEM_SHADER_NO_JAR, EntregaDoShader.entregar(new byte[] {1, 2, 3}, sp));
		assertFalse(Files.exists(sp.resolve(EntregaDoShader.NOME)));
	}

	@Test
	void oArquivoDeDentroDoZip() throws IOException {
		byte[] a = zip("A", true);
		assertTrue(new String(EntregaDoShader.arquivoDoZip(a, "shaders/shaders.properties"), StandardCharsets.UTF_8).startsWith("profile.BAIXO"));
		assertEquals(null, EntregaDoShader.arquivoDoZip(a, "shaders/nada.txt"));
		assertEquals(64, EntregaDoShader.sha256(a).length());
	}
}
