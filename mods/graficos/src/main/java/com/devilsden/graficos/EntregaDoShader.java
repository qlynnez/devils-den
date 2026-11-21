package com.devilsden.graficos;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * A ENTREGA DO SHADER (a G3, 21/11/2026; o plano da Alpha, 2.4 e 5.4; [crit-tec M11]): o {@code DevilsDenShaders.zip} que vem dentro do jar
 * do mod vai para {@code shaderpacks/} no {@code preLaunch} (antes do jogo e do Iris). Copia se falta e <b>regrava quando o SHA-256 difere</b>
 * do que está lá: com o "copia se faltar", a versão nova do shader nunca chegaria a quem já tem a velha. Igual, não toca.
 * <p>
 * <b>O {@code DevilsDenShaders.zip.txt} (as opções do jogador no shader) nunca é tocado.</b> Por que no {@code preLaunch}: o Iris segura o zip
 * aberto num FileSystem (o campo zipFileSystem do Iris.java) desde o {@code onRenderSystemInit} até recarregar, e no Windows o arquivo aberto
 * não se regrava; antes do jogo, ninguém o abriu. A troca é pelo arquivo temporário e o {@code move} atômico (nunca um zip pela metade). O zip
 * do jar sem a pasta {@code shaders/} (o build sem a pasta da G1) não se copia. Conta pura: o teste a roda sem o jogo.
 */
public final class EntregaDoShader {
	/** O nome fixo do pacote (nunca com a versão no nome: o iris.properties antigo apontaria para um zip que sumiu). */
	public static final String NOME = "DevilsDenShaders.zip";
	/** Onde o zip mora dentro do jar (o processClientResources do mods/graficos/build.gradle). */
	public static final String DENTRO_DO_JAR = "devilsden_graficos/" + NOME;

	/** O que a entrega fez. */
	public enum Resultado {
		/** não havia: copiado */
		COPIADO,
		/** havia outro (o hash diferente): regravado */
		REGRAVADO,
		/** o mesmo (o hash igual): nada */
		IGUAL,
		/** o jar não traz um pacote de shader (sem a pasta shaders/): nada */
		SEM_SHADER_NO_JAR
	}

	private EntregaDoShader() {
	}

	/**
	 * Entrega o zip do jar em {@code shaderpacks/}. Lança IOException se não deu para escrever (quem chama avisa no log e segue: o jogo
	 * abre com o que havia).
	 */
	public static Resultado entregar(byte[] doJar, Path shaderpacks) throws IOException {
		if (doJar == null || !temShaders(doJar)) {
			return Resultado.SEM_SHADER_NO_JAR;
		}
		Path destino = shaderpacks.resolve(NOME);
		boolean havia = Files.isRegularFile(destino);
		if (havia && sha256(Files.readAllBytes(destino)).equals(sha256(doJar))) {
			return Resultado.IGUAL;
		}
		Files.createDirectories(shaderpacks);
		Path tmp = shaderpacks.resolve(NOME + ".novo");
		Files.write(tmp, doJar);
		try {
			Files.move(tmp, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(tmp, destino, StandardCopyOption.REPLACE_EXISTING);
		} finally {
			Files.deleteIfExists(tmp);
		}
		return havia ? Resultado.REGRAVADO : Resultado.COPIADO;
	}

	/** O zip tem a pasta shaders/ (o que o Iris pede de um pacote)? */
	public static boolean temShaders(byte[] zip) {
		try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(zip))) {
			ZipEntry e;
			while ((e = in.getNextEntry()) != null) {
				if (e.getName().startsWith("shaders/")) {
					return true;
				}
			}
		} catch (IOException e) {
			return false;
		}
		return false;
	}

	/** Um arquivo de dentro do zip (ex.: "shaders/shaders.properties"), ou null se não há. */
	public static byte[] arquivoDoZip(byte[] zip, String nome) throws IOException {
		try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(zip))) {
			ZipEntry e;
			while ((e = in.getNextEntry()) != null) {
				if (e.getName().equals(nome)) {
					return in.readAllBytes();
				}
			}
		}
		return null;
	}

	/** O SHA-256 em hexadecimal. */
	public static String sha256(byte[] dados) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(dados));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	/** Lê tudo de um fluxo (o recurso do jar). */
	public static byte[] ler(InputStream in) throws IOException {
		try (in) {
			return in.readAllBytes();
		}
	}
}
