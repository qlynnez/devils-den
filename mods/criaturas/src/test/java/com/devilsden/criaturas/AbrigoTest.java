package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.devilsden.criaturas.goals.abrigo.Fogueiras;
import com.devilsden.criaturas.goals.abrigo.MarcaDoPosto;
import com.devilsden.criaturas.goals.abrigo.MarcasDoChunk;
import com.devilsden.criaturas.goals.abrigo.TempoDeRoer;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.impl.attachment.AttachmentSerializingImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

/**
 * O ABRIGO SEM O JOGO (a V4, pacote 2; a lista {@code lista-v4-abrigo.md}): as faixas do roer pela dureza, os tiques e a noite pesada, os
 * custos do caminho (a luz, a brecha, o raio da fogueira por semente), o teto da lenha de cada fogueira e a marca do posto que grava com o
 * chunk e volta igual (o mesmo caminho do ChunkSerializer, pela Fabric API, sem o jogo: o molde do VasculharTest da L0). O roer, a fogueira e
 * a brecha no mundo são os GameTests da GameTestsV4Abrigo.
 */
class AbrigoTest {
	@Test
	void asFaixasDoRoerPelaDureza() {
		assertEquals(TempoDeRoer.Faixa.MOLE, TempoDeRoer.faixa(0.0F), "a dureza 0");
		assertEquals(TempoDeRoer.Faixa.MOLE, TempoDeRoer.faixa(0.5F), "a terra e a areia");
		assertEquals(TempoDeRoer.Faixa.MOLE, TempoDeRoer.faixa(0.8F), "a lã");
		assertEquals(TempoDeRoer.Faixa.MEDIA, TempoDeRoer.faixa(1.0F), "a borda de 1");
		assertEquals(TempoDeRoer.Faixa.MEDIA, TempoDeRoer.faixa(1.5F), "a pedra");
		assertEquals(TempoDeRoer.Faixa.MEDIA, TempoDeRoer.faixa(2.0F), "o pedregulho, o tijolo, a tábua");
		assertEquals(TempoDeRoer.Faixa.MEDIA, TempoDeRoer.faixa(2.5F), "a borda de 2,5 fica no meio");
		assertEquals(TempoDeRoer.Faixa.DURA, TempoDeRoer.faixa(3.0F), "a ardósia");
		assertEquals(TempoDeRoer.Faixa.DURA, TempoDeRoer.faixa(5.0F), "o bloco de ferro, a porta de ferro");
		assertEquals(TempoDeRoer.Faixa.NUNCA, TempoDeRoer.faixa(10.0F), "a borda de 10: nunca");
		assertEquals(TempoDeRoer.Faixa.NUNCA, TempoDeRoer.faixa(50.0F), "a obsidiana");
		assertEquals(TempoDeRoer.Faixa.NUNCA, TempoDeRoer.faixa(-1.0F), "o inquebrável");
		assertEquals(4, TempoDeRoer.minimo(TempoDeRoer.Tipo.ROER, 0.5F));
		assertEquals(30, TempoDeRoer.maximo(TempoDeRoer.Tipo.ROER, 2.0F));
		assertEquals(TempoDeRoer.PORTA_MIN, TempoDeRoer.minimo(TempoDeRoer.Tipo.PORTA, 3.0F), "a porta de madeira não segue a dureza");
		assertEquals(TempoDeRoer.VIDRO_MAX, TempoDeRoer.maximo(TempoDeRoer.Tipo.VIDRO, 0.3F));
	}

	@Test
	void osTiquesDentroDaFaixaEANoitePesada() {
		assertEquals(300, TempoDeRoer.tiques(15, 30, 0.0, false), "o mínimo do pedregulho: 15 s");
		assertEquals(600, TempoDeRoer.tiques(15, 30, 1.0, false), "o máximo: 30 s");
		assertEquals(Math.round(300 / 1.3), TempoDeRoer.tiques(15, 30, 0.0, true), "a noite pesada: 30% mais rápido");
		assertEquals(1, TempoDeRoer.tiques(0, 0, 0.5, false), "nunca menos de 1 tique");
		// o sorteio: o mesmo bloco e a mesma criatura dão o mesmo tempo; os tempos cobrem a faixa
		long semente = 20261120L;
		int menor = Integer.MAX_VALUE;
		int maior = Integer.MIN_VALUE;
		for (int i = 0; i < 5_000; i++) {
			long pos = BlockPos.asLong(i % 61, 60 + i % 7, i / 61);
			double u = TempoDeRoer.sorteio(semente, pos);
			assertEquals(u, TempoDeRoer.sorteio(semente, pos), "o mesmo lugar, o mesmo sorteio");
			assertTrue(u >= 0.0 && u < 1.0, "o sorteio fora de [0, 1): " + u);
			int t = TempoDeRoer.tiques(15, 30, u, false);
			menor = Math.min(menor, t);
			maior = Math.max(maior, t);
		}
		System.out.printf(Locale.ROOT, "[medida] o pedregulho em 5.000 lugares: de %d a %d tiques%n", menor, maior);
		assertTrue(menor <= 320 && maior >= 580, "o sorteio não cobre a faixa: " + menor + " a " + maior);
	}

	@Test
	void osCustosDoCaminho() {
		assertEquals(0.0F, CustosDoCaminho.custoDaLuz(0));
		assertEquals(0.0F, CustosDoCaminho.custoDaLuz(7), "abaixo de 8, o escuro não custa");
		assertEquals(CustosDoCaminho.CUSTO_DA_PENUMBRA, CustosDoCaminho.custoDaLuz(8));
		assertEquals(CustosDoCaminho.CUSTO_DO_CLARO, CustosDoCaminho.custoDaLuz(15));
		assertTrue(CustosDoCaminho.custoDaLuz(15) < 8.0F, "a luz é custo moderado: ela passa");
		assertEquals(11.25F, CustosDoCaminho.custoDaBrecha(22.5F), 1.0E-6, "o pedregulho médio");
		assertEquals(0.0F, CustosDoCaminho.custoDaBrecha(-1.0F));
		assertTrue(CustosDoCaminho.dentroDoRaio(5, 64, 0, 0, 64, 0, 5), "a 5 blocos, dentro do raio 5");
		assertFalse(CustosDoCaminho.dentroDoRaio(5, 65, 0, 0, 64, 0, 5), "a 5,1 blocos, fora");
		int[] raios = new int[7];
		int n = 30_000;
		for (int i = 0; i < n; i++) {
			int r = CustosDoCaminho.raioDaFogueira(0x5EED_0000L + i * 7919L);
			assertTrue(r >= CustosDoCaminho.RAIO_MIN && r <= CustosDoCaminho.RAIO_MAX, "o raio fora de 4 a 6: " + r);
			raios[r]++;
		}
		for (int r = CustosDoCaminho.RAIO_MIN; r <= CustosDoCaminho.RAIO_MAX; r++) {
			double fatia = (double) raios[r] / n;
			System.out.printf(Locale.ROOT, "[medida] o raio da fogueira %d em %.3f das criaturas%n", r, fatia);
			assertEquals(1.0 / 3.0, fatia, 0.02, "cada raio em ~1/3 das criaturas");
		}
		assertEquals(CustosDoCaminho.raioDaFogueira(42L), CustosDoCaminho.raioDaFogueira(42L), "a mesma semente, o mesmo raio");
	}

	@Test
	void oTetoDaLenhaDeCadaFogueira() {
		for (int i = 0; i < 2_000; i++) {
			BlockPos p = new BlockPos(i * 3 - 3000, 64, i * 7 - 900);
			int teto = Fogueiras.teto(p);
			assertTrue(teto >= Fogueiras.TETO_MIN && teto <= Fogueiras.TETO_MAX, "o teto fora de 12 a 15 min: " + teto);
			assertEquals(teto, Fogueiras.teto(p), "o mesmo lugar, o mesmo teto");
		}
		assertTrue(Fogueiras.ACESA_MIN == 3 * 1200 && Fogueiras.ACESA_MAX == 6 * 1200, "acesa, de 3 a 6 min");
		assertTrue(Fogueiras.SOMA_MIN == 2 * 1200 && Fogueiras.SOMA_MAX == 4 * 1200, "a lenha soma de 2 a 4 min");
	}

	@Test
	void aMarcaDoPostoGravaComOChunkEVoltaIgual() {
		AttachmentType<MarcasDoChunk> tipo = MarcaDoPosto.TIPO;
		assertEquals("devilsden_criaturas:postos", tipo.identifier().toString());
		assertTrue(tipo.isPersistent(), "o anexo grava no disco");
		MarcasDoChunk marcas = new MarcasDoChunk();
		ResourceLocation pedregulho = new ResourceLocation("minecraft", "cobblestone");
		ResourceLocation porta = new ResourceLocation("minecraft", "oak_door");
		marcas.marcar(new BlockPos(3, 64, 5).asLong(), pedregulho);
		marcas.marcar(new BlockPos(3, 65, 5).asLong(), pedregulho);
		marcas.marcar(new BlockPos(-1, -40, 15).asLong(), porta);
		marcas.marcar(new BlockPos(-1, -39, 15).asLong(), porta);
		marcas.marcar(new BlockPos(0, 319, 0).asLong(), new ResourceLocation("devilsden_terra", "tabuas_mortas"));
		// o codec sozinho
		Tag nbt = MarcasDoChunk.CODEC.encodeStart(NbtOps.INSTANCE, marcas).getOrThrow(false, e -> {
		});
		MarcasDoChunk lidas = MarcasDoChunk.CODEC.parse(NbtOps.INSTANCE, nbt).getOrThrow(false, e -> {
		});
		assertEquals(marcas.comoMapa(), lidas.comoMapa(), "o codec devolveu outras marcas");
		// o que o ChunkSerializer grava e lê (o mixin da Fabric API chama estes no fim do write e no read)
		IdentityHashMap<AttachmentType<?>, Object> anexos = new IdentityHashMap<>();
		anexos.put(tipo, marcas);
		CompoundTag chunk = new CompoundTag();
		AttachmentSerializingImpl.serializeAttachmentData(chunk, anexos);
		assertTrue(chunk.contains(AttachmentTarget.NBT_ATTACHMENT_KEY), "o chunk gravado leva os anexos");
		IdentityHashMap<AttachmentType<?>, Object> voltaram = AttachmentSerializingImpl.deserializeAttachmentData(chunk.copy());
		assertNotNull(voltaram, "os anexos voltaram");
		MarcasDoChunk deVolta = (MarcasDoChunk) voltaram.get(tipo);
		assertNotNull(deVolta, "a marca do posto não voltou");
		Map<Long, ResourceLocation> esperado = marcas.comoMapa();
		assertEquals(esperado, deVolta.comoMapa(), "as marcas voltaram outras");
		assertEquals(5, deVolta.tamanho());
		assertTrue(deVolta.desmarcar(new BlockPos(3, 64, 5).asLong()) && !deVolta.desmarcar(new BlockPos(3, 64, 5).asLong()), "o desmarcar");
		System.out.printf(Locale.ROOT, "[medida] o anexo do chunk com 5 marcas: %s%n", chunk);
	}

	/**
	 * AS MENSAGENS DO ABRIGO NAS DUAS LÍNGUAS (a revisão independente, 21/11/2026; o molde do {@code KitDaPrimeiraNoite}): toda chave que o código
	 * do abrigo e da navegação passa ao {@code Component.translatable} existe no {@code en_us.json} e no {@code pt_br.json} das criaturas, e
	 * nenhum texto fixo ({@code Component.literal}) vai ao jogador. O {@code ComandosDoAbrigo} (o {@code /dd criatura abrigo}, só com o mod de
	 * teste, que nunca vai ao pack) fica de fora. Para o módulo inteiro, basta pôr as outras pastas na lista {@code pastas}.
	 */
	@Test
	void asMensagensDoAbrigoTemAChaveNasDuasLinguas() throws Exception {
		Path raiz = Path.of("src/main/java/com/devilsden/criaturas");
		List<String> pastas = List.of("goals/abrigo", "navegacao");
		List<Path> fontes = new ArrayList<>();
		for (String pasta : pastas) {
			try (Stream<Path> s = Files.list(raiz.resolve(pasta))) {
				s.filter(p -> p.toString().endsWith(".java")).forEach(fontes::add);
			}
		}
		assertTrue(fontes.size() >= 20, "o código do abrigo não foi achado (a pasta de trabalho é o módulo?): " + fontes.size() + " arquivos");
		Pattern chave = Pattern.compile("Component\\.translatable(?:WithFallback)?\\(\\s*\"([^\"]+)\"");
		Pattern literal = Pattern.compile("Component\\.literal\\(");
		Set<String> chaves = new TreeSet<>();
		for (Path f : fontes) {
			String texto = Files.readString(f, StandardCharsets.UTF_8);
			Matcher m = chave.matcher(texto);
			while (m.find()) {
				chaves.add(m.group(1));
			}
			if (!f.getFileName().toString().equals("ComandosDoAbrigo.java")) {
				assertFalse(literal.matcher(texto).find(), "texto fixo ao jogador em " + f.getFileName() + " (o Component.translatable, com a chave)");
			}
		}
		assertTrue(chaves.contains("devilsden_criaturas.fogueira.cheia") && chaves.contains("devilsden_criaturas.fogueira.lenha"),
				"as chaves da fogueira não foram achadas: " + chaves);
		for (String lingua : List.of("en_us", "pt_br")) {
			Path arquivo = Path.of("src/main/resources/assets/devilsden_criaturas/lang/" + lingua + ".json");
			JsonObject json = JsonParser.parseString(Files.readString(arquivo, StandardCharsets.UTF_8)).getAsJsonObject();
			for (String k : chaves) {
				assertTrue(json.has(k) && !json.get(k).getAsString().isBlank(), "a chave " + k + " não está no " + lingua + ".json");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as mensagens do abrigo: %d chaves (%s), nas duas línguas%n", chaves.size(), chaves);
	}
}
