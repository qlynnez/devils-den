package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import net.minecraft.nbt.CompoundTag;

/**
 * A CHAVE "TODAS" DA QUEDA NA METRÓPOLE (M4A2h-a, 10/10/2026; a crítica do plano, 9): fica no mundo, nunca num estático. Confere:
 * - desligada sempre (o mundo novo, sem o arquivo);
 * - ligada, salva no arquivo do mundo e lida de novo (o mundo reaberto numa sessão sem o passo do roteiro) continua ligada; a prova: a
 *   chave desligada salva e lida continua desligada (o arquivo carrega o valor, não um padrão);
 * - a chave só liga num mundo NOVO (a revisão, 10/10/2026): a marca do nascimento do Rodovias salva com o mundo, o mundo inicializado e o
 *   Rodovias vivo recusam; a prova: a regra de antes (só o Rodovias vivo) ligava no mundo reaberto;
 * - o Rodovias lê a chave (um parâmetro, nos testes; o mundo, no jogo) e toda metrópole tem a queda com ela; sem ela, só as sorteadas;
 * - nenhum estático mutável guarda a chave (o fonte da queda, da planta, do Rodovias e da chave lido); a prova: um "static boolean" no
 *   texto é pego.
 */
class ChaveDaQuedaNaMetropoleTest {
	static final Pattern ESTATICO_MUTAVEL = Pattern.compile("\\bstatic\\s+(?!final\\b)(?:volatile\\s+)?boolean\\s+\\w+\\s*[;=]");

	static List<String> estaticos(String fonte) {
		List<String> l = new ArrayList<>();
		Matcher m = ESTATICO_MUTAVEL.matcher(fonte);
		while (m.find()) {
			l.add(m.group());
		}
		return l;
	}

	@Test
	void aChaveFicaNoMundo() {
		ChaveDaQuedaNaMetropole nova = new ChaveDaQuedaNaMetropole();
		assertFalse(nova.todas(), "a chave nasce ligada");
		nova.ligar();
		assertTrue(nova.todas());
		assertTrue(nova.isDirty(), "a chave ligada não fica para salvar");
		CompoundTag salvo = nova.save(new CompoundTag());
		ChaveDaQuedaNaMetropole reaberta = ChaveDaQuedaNaMetropole.carregar(salvo);
		assertTrue(reaberta.todas(), "o mundo reaberto perdeu a chave");
		// a prova: a desligada, salva e lida, continua desligada (o arquivo carrega o valor)
		ChaveDaQuedaNaMetropole desligada = ChaveDaQuedaNaMetropole.carregar(new ChaveDaQuedaNaMetropole().save(new CompoundTag()));
		assertFalse(desligada.todas());
		assertFalse(ChaveDaQuedaNaMetropole.carregar(new CompoundTag()).todas(), "o arquivo sem a chave liga a queda");
	}

	/** A regra de antes da revisão (10/10/2026): só o Rodovias vivo na memória recusava. */
	static boolean podeLigarAntes(boolean nasceuSalvo, boolean rodoviasVivo, boolean mundoInicializado) {
		return !rodoviasVivo;
	}

	/**
	 * A CHAVE SÓ LIGA NUM MUNDO NOVO (a revisão da parte a, 10/10/2026): a marca do nascimento do Rodovias fica salva com o mundo, e o ligar
	 * recusa o mundo com a marca, o mundo já inicializado (o level.dat) e o Rodovias vivo nesta sessão. A prova: a regra de antes (só o
	 * Rodovias vivo) deixa ligar o mundo reaberto numa sessão nova, com as metrópoles já em parte geradas sem a queda.
	 */
	@Test
	void aChaveSoLigaNumMundoNovo() {
		// o mundo novo, no LOAD (antes do setInitialSpawn): liga
		assertTrue(ChaveDaQuedaNaMetropole.podeLigar(false, false, false));
		// o Rodovias nasce: a marca vale na hora e fica para salvar (o setDirty pela "thread do servidor": aqui, na hora)
		ChaveDaQuedaNaMetropole c = new ChaveDaQuedaNaMetropole();
		assertFalse(c.nasceu());
		c.marcarNascimento(Runnable::run);
		assertTrue(c.nasceu());
		assertTrue(c.isDirty(), "a marca do nascimento não fica para salvar");
		// o mundo reaberto: a marca lida do arquivo, nenhum Rodovias na memória ainda
		ChaveDaQuedaNaMetropole reaberta = ChaveDaQuedaNaMetropole.carregar(c.save(new CompoundTag()));
		assertTrue(reaberta.nasceu(), "a marca do nascimento não ficou salva");
		assertFalse(reaberta.todas());
		assertFalse(ChaveDaQuedaNaMetropole.podeLigar(reaberta.nasceu(), false, true), "a chave liga no mundo reaberto");
		// cada recusa sozinha: a marca (o mundo novo que já gerou chunks noutra sessão sem tick), o mundo inicializado (o mundo de antes da
		// marca, reaberto), o Rodovias vivo (esta sessão, depois do primeiro chunk)
		assertFalse(ChaveDaQuedaNaMetropole.podeLigar(true, false, false));
		assertFalse(ChaveDaQuedaNaMetropole.podeLigar(false, false, true));
		assertFalse(ChaveDaQuedaNaMetropole.podeLigar(false, true, false));
		// a marca do arquivo sem a chave: o mundo de antes da marca não tem a etiqueta, e a falta dela não é a marca
		assertFalse(ChaveDaQuedaNaMetropole.carregar(new CompoundTag()).nasceu());
		// a prova: a regra de antes ligava nos três mundos que não são novos e que o Rodovias desta sessão ainda não viu
		assertTrue(podeLigarAntes(true, false, true) && podeLigarAntes(true, false, false) && podeLigarAntes(false, false, true),
				"a regra de antes já recusava: o teste não prova nada");
		// a marca só uma vez (o segundo nascimento, outra sessão, não pede outro setDirty)
		int[] pedidos = {0};
		reaberta.marcarNascimento(r -> pedidos[0]++);
		assertEquals(0, pedidos[0]);
	}

	@Test
	void oRodoviasLeAChave() {
		long sal = HashDeAntes.MUNDO;
		Rodovias sem = new Rodovias(HashDeAntes.povoados(sal), RelevoDeMentira::chao, HashDeAntes.vulcoes(sal), (x, z) -> HashDeAntes.PESOS, false);
		Rodovias com = new Rodovias(HashDeAntes.povoados(sal), RelevoDeMentira::chao, HashDeAntes.vulcoes(sal), (x, z) -> HashDeAntes.PESOS, true);
		assertFalse(sem.regrasDaQueda().todas());
		assertTrue(com.regrasDaQueda().todas());
		int conferidas = 0;
		Povoados p = sem.povoados();
		for (int cx = 0; cx < 4 && conferidas < 3; cx++) {
			for (int cz = 0; cz < 4 && conferidas < 3; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m == null || QuedaNaMetropole.tem(p, m, QuedaNaMetropole.Regras.PADRAO)) {
					continue;
				}
				assertNull(sem.plantaDaMetropole(m).queda(), "sem a chave, a metrópole não sorteada tem a queda");
				assertNotNull(com.plantaDaMetropole(m).queda(), "com a chave, a metrópole ficou sem a queda");
				conferidas++;
			}
		}
		assertEquals(3, conferidas);
	}

	@Test
	void nenhumEstaticoGuardaAChave() throws IOException {
		Path raiz = Path.of("src", "main", "java", "com", "devilsden", "ruinas");
		for (Path f : List.of(raiz.resolve("cidade").resolve("QuedaNaMetropole.java"), raiz.resolve("cidade").resolve("PlantaDaMetropole.java"),
				raiz.resolve("estrada").resolve("Rodovias.java"), raiz.resolve("estrada").resolve("ChaveDaQuedaNaMetropole.java"))) {
			String fonte = Files.readString(f, StandardCharsets.UTF_8);
			assertTrue(estaticos(fonte).isEmpty(), f + ": " + estaticos(fonte));
		}
		// a prova: um estático mutável no texto é pego; o final, não
		assertEquals(1, estaticos("static boolean todas = false; static final boolean FIXO = true;").size());
	}
}
