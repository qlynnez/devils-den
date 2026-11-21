package com.devilsden.ruinas.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.impl.attachment.AttachmentSerializingImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * O VASCULHAR (a frente L0 da Alpha, 19/11/2026): a marca do lugar grava com o chunk e volta igual (o teste do anexo: o mesmo caminho do
 * ChunkSerializer, pela Fabric API, sem o jogo rodando), o sorteio é o do lugar (o mesmo mundo e a mesma posição dão a mesma resposta) e a
 * chance de quem chama vale na média. O sair e voltar ao chunk no jogo é a rodada (o /dd loot vasculhar e o /dd loot chunk).
 */
class VasculharTest {
	@Test
	void aMarcaGravaComOChunkEVoltaIgual() {
		Vasculhar.registrarAnexo();
		AttachmentType<List<Long>> tipo = Vasculhar.tipo();
		assertEquals("devilsden_ruinas:vasculhados", tipo.identifier().toString());
		assertTrue(tipo.isPersistent(), "o anexo grava no disco");
		List<Long> marcas = List.of(new BlockPos(10, 64, -3).asLong(), new BlockPos(-1, -40, 15).asLong(), new BlockPos(0, 319, 0).asLong());
		IdentityHashMap<AttachmentType<?>, Object> anexos = new IdentityHashMap<>();
		anexos.put(tipo, marcas);
		// o que o ChunkSerializer grava (o mixin da Fabric API chama este serializador no fim do write)
		CompoundTag chunk = new CompoundTag();
		AttachmentSerializingImpl.serializeAttachmentData(chunk, anexos);
		assertTrue(chunk.contains(AttachmentTarget.NBT_ATTACHMENT_KEY), "o chunk gravado leva os anexos");
		// e o que ele lê de volta (o read, quando o chunk carrega de novo)
		IdentityHashMap<AttachmentType<?>, Object> lidos = AttachmentSerializingImpl.deserializeAttachmentData(chunk.copy());
		assertNotNull(lidos, "os anexos voltaram");
		assertEquals(marcas, lidos.get(tipo), "as marcas voltaram iguais");
		System.out.printf(Locale.ROOT, "[medida] o anexo do chunk com 3 marcas: %s%n", chunk);
	}

	@Test
	void oSorteioEDoLugarEAChanceValeNaMedia() {
		long mundo = 20261003L;
		BlockPos a = new BlockPos(100, 70, 200);
		assertEquals(Vasculhar.semente(mundo, a), Vasculhar.semente(mundo, new BlockPos(100, 70, 200)), "o mesmo lugar, a mesma semente");
		assertNotEquals(Vasculhar.semente(mundo, a), Vasculhar.semente(mundo, a.above()), "o vizinho, outra semente");
		assertNotEquals(Vasculhar.semente(mundo, a), Vasculhar.semente(mundo + 1, a), "outro mundo, outra semente");
		for (double chance : new double[] {0.0, 0.15, 0.3, 0.6, 1.0}) {
			int com = 0;
			int n = 20_000;
			for (int i = 0; i < n; i++) {
				long s = Vasculhar.semente(mundo, new BlockPos(i % 137, 60 + i % 11, i / 137));
				com += Vasculhar.temAlgo(s, chance) ? 1 : 0;
				assertEquals(Vasculhar.temAlgo(s, chance), Vasculhar.temAlgo(s, chance), "a mesma resposta no mesmo lugar");
			}
			double medida = (double) com / n;
			System.out.printf(Locale.ROOT, "[medida] a chance %.2f deu %.4f em %d lugares%n", chance, medida, n);
			assertEquals(chance, medida, 0.015, "a chance de quem chama");
		}
		assertFalse(Vasculhar.temAlgo(Vasculhar.semente(mundo, a), 0.0));
		assertTrue(Vasculhar.temAlgo(Vasculhar.semente(mundo, a), 1.0));
	}

	/**
	 * A ressalva do 1º expresso (20/11/2026): a TagKey na inicialização estática tocava o Registries, que pede o Bootstrap do jogo, e o teste
	 * caía ou passava conforme a ordem da suíte ("Not bootstrapped"). Aqui o Vasculhar carrega e inicia num carregador LIMPO (as mesmas
	 * classes, nenhum estado de outro teste): sem erro; e, no mesmo carregador, o Registries cai, a prova de que ali não há bootstrap.
	 */
	@Test
	void aClasseCarregaSemOBootstrap() throws Exception {
		List<URL> urls = new ArrayList<>();
		for (String parte : System.getProperty("java.class.path").split(File.pathSeparator)) {
			if (!parte.isBlank()) {
				urls.add(Path.of(parte).toUri().toURL());
			}
		}
		Thread fio = Thread.currentThread();
		ClassLoader antes = fio.getContextClassLoader();
		try (URLClassLoader limpo = new URLClassLoader(urls.toArray(URL[]::new), ClassLoader.getPlatformClassLoader())) {
			// o carregador do contexto também é o limpo: o log do jogo (o SLF4J pelo ServiceLoader) acha o provedor dele mesmo
			fio.setContextClassLoader(limpo);
			Class<?> vasculhar = Class.forName(Vasculhar.class.getName(), true, limpo);
			assertTrue(vasculhar != Vasculhar.class, "o carregador limpo devolveu a classe da suíte");
			assertEquals(Vasculhar.MAXIMO_DE_PILHAS, vasculhar.getField("MAXIMO_DE_PILHAS").getInt(null));
			assertEquals(Vasculhar.SAL_DO_VASCULHAR, vasculhar.getField("SAL_DO_VASCULHAR").getLong(null));
			// a contraprova: no mesmo carregador, tocar o Registries cai no "Not bootstrapped" (o defeito do 1º expresso, se a TagKey voltar ao
			// estático, faz o Class.forName do Vasculhar acima cair do mesmo jeito)
			Throwable sem = assertThrows(Throwable.class, () -> Class.forName("net.minecraft.core.registries.Registries", true, limpo),
					"o carregador limpo tem o bootstrap: a prova não vale");
			StringBuilder causas = new StringBuilder();
			for (Throwable c = sem; c != null; c = c.getCause()) {
				causas.append(c).append(" | ");
			}
			System.out.printf(Locale.ROOT, "[medida] o Vasculhar iniciou sem o bootstrap; o Registries, no mesmo carregador: %s%n", causas);
			assertTrue(causas.toString().contains("Not bootstrapped"), "o Registries caiu por outro motivo: " + causas);
		} finally {
			fio.setContextClassLoader(antes);
		}
	}

	/**
	 * As mensagens ao jogador não são fixas em português (a revisão independente de 21/11/2026): o Vasculhar não tem Component.literal, e toda
	 * chave devilsden_ruinas.* que o código das Ruínas usa existe no pt_br.json e no en_us.json (o lab/gera_loot.py escreve as do loot).
	 */
	@Test
	void asMensagensTemAChaveNasDuasLinguas() throws Exception {
		String vasculhar = Files.readString(Path.of("src/main/java/com/devilsden/ruinas/loot/Vasculhar.java"), StandardCharsets.UTF_8);
		assertFalse(vasculhar.contains("Component.literal("), "o Vasculhar tem mensagem fixa (Component.literal)");
		Pattern chave = Pattern.compile("\"(devilsden_ruinas\\.[a-z0-9_.]+)\"");
		Set<String> usadas = new TreeSet<>();
		try (Stream<Path> s = Files.walk(Path.of("src/main/java"))) {
			for (Path p : s.filter(f -> f.toString().endsWith(".java")).toList()) {
				Matcher m = chave.matcher(Files.readString(p, StandardCharsets.UTF_8));
				while (m.find()) {
					usadas.add(m.group(1));
				}
			}
		}
		// as chaves do Vasculhar (o MENSAGEM_NADA e o MENSAGEM_JA_REVIRADO, combinadas com a L3), escritas aqui por extenso: o teste compila
		// também contra o Vasculhar de antes, e cai na mensagem fixa (a prova do "falha antes")
		assertTrue(usadas.contains("devilsden_ruinas.vasculhar.nada") && usadas.contains("devilsden_ruinas.vasculhar.ja_revirado"),
				"as chaves do Vasculhar: " + usadas);
		for (String lingua : List.of("pt_br", "en_us")) {
			JsonObject textos = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/devilsden_ruinas/lang/" + lingua + ".json"),
					StandardCharsets.UTF_8)).getAsJsonObject();
			for (String k : usadas) {
				assertTrue(textos.has(k) && !textos.get(k).getAsString().isBlank(), lingua + ": falta a chave " + k);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d chaves de mensagem nas Ruínas, nas duas línguas: %s%n", usadas.size(), usadas);
	}

	@Test
	void osSaisSaoProprios() {
		assertNotEquals(Vasculhar.SAL_DO_VASCULHAR, Vasculhar.SAL_DA_CHANCE_DO_VASCULHAR);
		assertEquals(3, Vasculhar.MAXIMO_DE_PILHAS);
		assertEquals(Vasculhar.MAXIMO_DE_PILHAS, TabelasDoLoot.MENOR_DO_VASCULHAR, "o menor das tabelas do vasculhar é o que o clique solta");
	}
}
