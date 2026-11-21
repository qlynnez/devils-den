package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * A MORTE DO MODO DE MEDIDA SEGUE A REGRA DO JOGO (a V5, pacote 2, o conserto de 21/11/2026, depois da regra nova da graça da V5-p1: a graça só
 * quando ELA o pegou, pela criatura ou com uma caçadora na CAÇA atrás dele a &lt; 16; nas outras mortes de noite, a caçada segue, o degrau não
 * desce e a noite fica {@code morreu}). Antes, o {@code ModoDeMedida} dava a graça ele mesmo ({@code DiretorDaNoite.pego}) em toda morte
 * virtual de noite, e a morte cancelada não marcava nada: o jogador sintético e as noites medidas mediam uma regra que o jogo não tem mais.
 * <p>
 * A regra mora num lugar só (o {@code DiretorDaNoite.morteDeNoite}, pelo {@code MorteNaNoite.depois}); o comportamento dela no mundo é do
 * GameTest ({@code GameTestsV5Calibracao.aMorteDoModoSegueARegraDaNoite}, no trem). Aqui, sem o jogo, a guarda do código: o modo não decide a
 * graça (nenhum {@code pego(} nem {@code morteDeNoite(} nele), e as duas mortes dele (a virtual e a cancelada) passam pela morte do jogo; e
 * nenhum outro lugar do mod dá a graça por fora (só o diretor e o gancho dos GameTests).
 */
class MorteDoModoTest {
	static final Path NOITE = Paths.get("src/main/java/com/devilsden/criaturas/noite");

	static String ler(Path p) throws IOException {
		return Files.readString(p, StandardCharsets.UTF_8);
	}

	/** O código sem os comentários de linha e de bloco (a guarda olha só o que roda). */
	static String semComentarios(String s) {
		return s.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "");
	}

	@Test
	void oModoNaoDecideAGraca() throws IOException {
		String modo = semComentarios(ler(NOITE.resolve("ModoDeMedida.java")));
		assertFalse(modo.contains("pego("), "o modo de medida dá a graça por conta própria (o pego)");
		assertFalse(modo.contains("morteDeNoite("), "o modo de medida decide a morte de noite por conta própria");
		assertEquals(1, ocorrencias(modo, "MorteNaNoite.depois("), "a morte do modo não passa (uma vez só) pela morte do jogo");
		// as duas mortes do modo: a virtual (a vida que vale a 0) e a cancelada (o dano de verdade, pelo ALLOW_DEATH)
		String virtual = corpo(modo, "static void morteVirtual(");
		String cancelada = corpo(modo, "static boolean permitirMorte(");
		assertTrue(virtual.contains("comoNoJogo("), "a morte virtual não passa pela morte do jogo");
		assertTrue(cancelada.contains("comoNoJogo("), "a morte cancelada não passa pela morte do jogo");
		// o golpe virtual leva a fonte de verdade (a do doHurtTarget da criatura) até a morte
		assertTrue(corpo(modo, "static boolean permitirDano(").contains("golpe(j, c, efetivo, fonte)"), "o golpe virtual perdeu a fonte do golpe");
	}

	@Test
	void aGracaSoPeloDiretor() throws IOException {
		List<String> fora = new ArrayList<>();
		try (Stream<Path> s = Files.walk(Paths.get("src/main/java"))) {
			for (Path p : (Iterable<Path>) s.filter(x -> x.toString().endsWith(".java"))::iterator) {
				String nome = p.getFileName().toString();
				if (nome.equals("DiretorDaNoite.java") || nome.equals("MenteDaNoite.java") || nome.equals("TesteDoDiretor.java")) {
					continue;
				}
				String codigo = semComentarios(ler(p));
				// a graça direta, só no diretor (e no gancho dos GameTests); a morte de noite (a regra), só pelo MorteNaNoite
				if (codigo.contains("DiretorDaNoite.pego(") || (codigo.contains("DiretorDaNoite.morteDeNoite(") && !nome.equals("MorteNaNoite.java"))) {
					fora.add(nome);
				}
			}
		}
		assertTrue(fora.isEmpty(), "a graça dada por fora do diretor (e do gancho dos GameTests): " + fora);
		// o MorteNaNoite chega ao diretor pela regra (a morte de noite), não pela graça direta
		String morte = semComentarios(ler(NOITE.resolve("MorteNaNoite.java")));
		assertFalse(morte.contains(" pego("), "o MorteNaNoite dá a graça direto");
	}

	static int ocorrencias(String s, String x) {
		int n = 0;
		for (int i = s.indexOf(x); i >= 0; i = s.indexOf(x, i + 1)) {
			n++;
		}
		return n;
	}

	/** O corpo do método (da assinatura à chave que fecha no mesmo nível). */
	static String corpo(String codigo, String assinatura) {
		int i = codigo.indexOf(assinatura);
		assertTrue(i >= 0, "não achei " + assinatura);
		int a = codigo.indexOf('{', i);
		int nivel = 0;
		for (int k = a; k < codigo.length(); k++) {
			char c = codigo.charAt(k);
			if (c == '{') {
				nivel++;
			} else if (c == '}' && --nivel == 0) {
				return codigo.substring(i, k + 1);
			}
		}
		return codigo.substring(i);
	}
}
