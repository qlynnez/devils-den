package com.devilsden.graficos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * O {@code iris.properties} conferido no {@code preLaunch} (a G3, 21/11/2026): o pacote que sumiu aponta para o nosso; sem o arquivo, nasce com
 * o nosso e o shader desligado; o que existe e o nome vazio não se tocam; nada liga o shader.
 */
class PropriedadesDoIrisTest {
	@TempDir
	Path jogo;
	Path config;
	Path sp;

	@BeforeEach
	void pastas() throws IOException {
		this.config = Files.createDirectories(this.jogo.resolve("config"));
		this.sp = Files.createDirectories(this.jogo.resolve("shaderpacks"));
		Files.write(this.sp.resolve(EntregaDoShader.NOME), new byte[] {1});
	}

	private void escrever(String texto) throws IOException {
		Files.writeString(this.config.resolve(PropriedadesDoIris.ARQUIVO), texto, StandardCharsets.ISO_8859_1);
	}

	private Properties ler() throws IOException {
		return PropriedadesDoIris.ler(this.config.resolve(PropriedadesDoIris.ARQUIVO));
	}

	@Test
	void semOArquivoNasceComONossoEDesligado() throws IOException {
		assertEquals(PropriedadesDoIris.Resultado.CRIADO, PropriedadesDoIris.conferir(this.config, this.sp, false, true));
		Properties p = this.ler();
		assertEquals(EntregaDoShader.NOME, p.getProperty("shaderPack"));
		assertEquals("false", p.getProperty("enableShaders"));
		assertEquals("true", p.getProperty("disableUpdateMessage"));
	}

	@Test
	void oPacoteQueSumiuApontaParaONosso() throws IOException {
		this.escrever("shaderPack=DevilsDenShaders-0.9.zip\nenableShaders=true\nmaxShadowRenderDistance=24\n");
		assertEquals(PropriedadesDoIris.Resultado.APONTADO, PropriedadesDoIris.conferir(this.config, this.sp, false, true));
		Properties p = this.ler();
		assertEquals(EntregaDoShader.NOME, p.getProperty("shaderPack"));
		assertEquals("false", p.getProperty("enableShaders"), "sem escolha ainda: desligado");
		assertEquals("24", p.getProperty("maxShadowRenderDistance"), "as outras chaves ficam");
	}

	@Test
	void comEscolhaOLigadoFicaComoEstava() throws IOException {
		this.escrever("shaderPack=sumiu.zip\nenableShaders=true\n");
		assertEquals(PropriedadesDoIris.Resultado.APONTADO, PropriedadesDoIris.conferir(this.config, this.sp, true, true));
		assertEquals("true", this.ler().getProperty("enableShaders"));
	}

	@Test
	void oQueExisteNaoSeToca() throws IOException {
		Files.write(this.sp.resolve("photon-b7a37418.zip"), new byte[] {2});
		Files.createDirectories(this.sp.resolve("DevilsDenShaders").resolve("shaders"));
		for (String pacote : new String[] {"photon-b7a37418.zip", "DevilsDenShaders", EntregaDoShader.NOME, "(internal)", ""}) {
			String antes = "shaderPack=" + pacote + "\nenableShaders=true\n";
			this.escrever(antes);
			assertEquals(PropriedadesDoIris.Resultado.NADA, PropriedadesDoIris.conferir(this.config, this.sp, false, true), pacote);
			assertEquals(antes, Files.readString(this.config.resolve(PropriedadesDoIris.ARQUIVO), StandardCharsets.ISO_8859_1), pacote);
		}
	}

	@Test
	void semONossoZipNaoSeApontaParaEle() throws IOException {
		Files.delete(this.sp.resolve(EntregaDoShader.NOME));
		assertEquals(PropriedadesDoIris.Resultado.NADA, PropriedadesDoIris.conferir(this.config, this.sp, false, false));
		assertFalse(Files.exists(this.config.resolve(PropriedadesDoIris.ARQUIVO)));
	}

	@Test
	void oNomeQueSaiDaPastaNaoConta() throws IOException {
		this.escrever("shaderPack=../../fora.zip\n");
		assertEquals(PropriedadesDoIris.Resultado.APONTADO, PropriedadesDoIris.conferir(this.config, this.sp, false, true));
	}
}
