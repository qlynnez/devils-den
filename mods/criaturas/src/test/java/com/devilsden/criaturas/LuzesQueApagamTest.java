package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.devilsden.criaturas.goals.abrigo.Fogueiras;
import com.devilsden.criaturas.goals.abrigo.LuzesQueApagam;
import com.devilsden.criaturas.goals.abrigo.RelogiosDoChunk;
import com.devilsden.criaturas.lampiao.Lampiao;
import com.devilsden.criaturas.lampiao.TempoDoLampiao;

import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.impl.attachment.AttachmentSerializingImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;

/**
 * AS LUZES QUE APAGAM sem o jogo (a J4 dos ajustes da Alpha, 26/11/2026; a lista-j4.md, C2): as faixas sorteadas (a tocha de 3 a 6 min, a
 * mesma da fogueira sem lenha; a lanterna e a abóbora de 10 a 15; a janela do aviso de 20 a 40 s), o pulso de 2 s, a conta do modelo da
 * chuva com as constantes (o pedido: ~5 s na mediana, quase todas em 20 s; a prova da chuva no jogo é o GameTest
 * naChuvaAExpostaApagaEACobertaNao) e o relógio que grava com o chunk e volta igual (o caminho do {@code ChunkSerializer} pela
 * Fabric API, o molde do {@code AbrigoTest}).
 */
class LuzesQueApagamTest {
	@Test
	void asFaixasSorteadasFicamDentro() {
		RandomSource r = RandomSource.create(0xA1FA_6300L);
		int minT = Integer.MAX_VALUE, maxT = 0, minL = Integer.MAX_VALUE, maxL = 0, minJ = Integer.MAX_VALUE, maxJ = 0;
		for (int i = 0; i < 20_000; i++) {
			int t = LuzesQueApagam.duracao(LuzesQueApagam.Tipo.TOCHA, r);
			int l = LuzesQueApagam.duracao(i % 2 == 0 ? LuzesQueApagam.Tipo.LANTERNA : LuzesQueApagam.Tipo.ABOBORA, r);
			int j = LuzesQueApagam.janela(r);
			minT = Math.min(minT, t);
			maxT = Math.max(maxT, t);
			minL = Math.min(minL, l);
			maxL = Math.max(maxL, l);
			minJ = Math.min(minJ, j);
			maxJ = Math.max(maxJ, j);
		}
		assertEquals(Fogueiras.ACESA_MIN, LuzesQueApagam.TOCHA_MIN, "a tocha começa na faixa da fogueira sem lenha");
		assertEquals(Fogueiras.ACESA_MAX, LuzesQueApagam.TOCHA_MAX, "a tocha acaba na faixa da fogueira sem lenha");
		assertTrue(minT >= 3 * 1200 && maxT <= 6 * 1200 && minT < 3 * 1200 + 100 && maxT > 6 * 1200 - 100, "a tocha: " + minT + " a " + maxT);
		assertTrue(minL >= 10 * 1200 && maxL <= 15 * 1200 && minL < 10 * 1200 + 100 && maxL > 15 * 1200 - 100, "a lanterna: " + minL + " a " + maxL);
		assertTrue(minJ >= 20 * 20 && maxJ <= 40 * 20 && minJ < 20 * 20 + 5 && maxJ > 40 * 20 - 5, "a janela: " + minJ + " a " + maxJ);
		assertTrue(LuzesQueApagam.AVISO_MAX < LuzesQueApagam.TOCHA_MIN, "a janela cabe na tocha mais curta");
		assertEquals(40, LuzesQueApagam.PULSO, "o pulso de 2 s");
		assertEquals(60, LuzesQueApagam.PERDAO, "o perdão de 3 s");
		System.out.printf(Locale.ROOT, "[medida] a tocha de %.1f a %.1f min; a lanterna de %.1f a %.1f min; a janela de %.0f a %.0f s%n", minT / 1200.0,
				maxT / 1200.0, minL / 1200.0, maxL / 1200.0, minJ / 20.0, maxJ / 20.0);
	}

	/**
	 * A CONTA DO MODELO DA CHUVA com as constantes (não o código do pulso: a revisão da J4): a tocha exposta pulsa a cada
	 * {@link LuzesQueApagam#PULSO} tiques, e cada pulso apaga com {@link LuzesQueApagam#CHANCE_NA_CHUVA}. A chuva começa numa fase qualquer do
	 * pulso: o tempo até apagar é a fase (de 0 a 2 s) mais 2 s por pulso que não apagou.
	 */
	@Test
	void aChuvaApagaEmCincoSegundosNaMediana() {
		Random r = new Random(0xA1FA_6301L);
		int n = 200_000;
		double[] t = new double[n];
		for (int i = 0; i < n; i++) {
			double s = r.nextDouble() * LuzesQueApagam.PULSO / 20.0;
			while (r.nextFloat() >= LuzesQueApagam.CHANCE_NA_CHUVA) {
				s += LuzesQueApagam.PULSO / 20.0;
			}
			t[i] = s;
		}
		Arrays.sort(t);
		double mediana = t[n / 2];
		double p95 = t[(int) (n * 0.95)];
		long ate20 = Arrays.stream(t).filter(x -> x <= 20.0).count();
		assertTrue(mediana >= 4.0 && mediana <= 6.0, "a mediana " + mediana + " s (o pedido: ~5 s)");
		assertTrue(p95 <= 22.0, "o 95% " + p95 + " s (o pedido: quase todas em 20 s)");
		assertTrue(ate20 >= 0.93 * n, "até 20 s: " + ate20 + " de " + n);
		System.out.printf(Locale.ROOT, "[medida] a conta do modelo da chuva com as constantes: a mediana %.1f s, o 95%% %.1f s, %.1f%% até 20 s%n", mediana, p95,
				100.0 * ate20 / n);
	}

	@Test
	void oRelogioGravaComOChunkEVoltaIgual() {
		AttachmentType<RelogiosDoChunk> tipo = LuzesQueApagam.TIPO;
		assertEquals("devilsden_criaturas:relogios", tipo.identifier().toString());
		assertTrue(tipo.isPersistent(), "o anexo grava no disco");
		RelogiosDoChunk relogios = new RelogiosDoChunk();
		long a = new BlockPos(3, 64, 5).asLong();
		long b = new BlockPos(3, 65, 6).asLong();
		long c = new BlockPos(-1, -40, 15).asLong();
		relogios.por(a, 4321, 600, 123_456_789L);
		relogios.por(b, 15 * 1200, 400, 7L);
		relogios.por(c, 1, 800, 0L);
		Tag nbt = RelogiosDoChunk.CODEC.encodeStart(NbtOps.INSTANCE, relogios).getOrThrow(false, e -> {
		});
		RelogiosDoChunk lidos = RelogiosDoChunk.CODEC.parse(NbtOps.INSTANCE, nbt).getOrThrow(false, e -> {
		});
		igual(relogios, lidos);
		IdentityHashMap<AttachmentType<?>, Object> anexos = new IdentityHashMap<>();
		anexos.put(tipo, relogios);
		CompoundTag chunk = new CompoundTag();
		AttachmentSerializingImpl.serializeAttachmentData(chunk, anexos);
		assertTrue(chunk.contains(AttachmentTarget.NBT_ATTACHMENT_KEY), "o chunk gravado leva os anexos");
		IdentityHashMap<AttachmentType<?>, Object> voltaram = AttachmentSerializingImpl.deserializeAttachmentData(chunk.copy());
		assertNotNull(voltaram, "os anexos voltaram");
		RelogiosDoChunk deVolta = (RelogiosDoChunk) voltaram.get(tipo);
		assertNotNull(deVolta, "o relógio não voltou");
		igual(relogios, deVolta);
		// o tirar (a prova do pilar, que move o relógio pelo LuzesQueApagam.mover com o tique no lugar novo, é o GameTest oPilarLevaORelogio)
		assertNotNull(deVolta.tirar(c));
		assertNull(deVolta.de(c), "o relógio tirado ficou");
		assertEquals(2, deVolta.tamanho());
		System.out.printf(Locale.ROOT, "[medida] o anexo do chunk com 3 relógios: %s%n", chunk);
	}

	private static void igual(RelogiosDoChunk esperado, RelogiosDoChunk visto) {
		assertEquals(esperado.tamanho(), visto.tamanho(), "o número de relógios");
		for (long p : esperado.posicoes()) {
			RelogiosDoChunk.Relogio e = esperado.de(p);
			RelogiosDoChunk.Relogio v = visto.de(p);
			assertNotNull(v, "o relógio de " + BlockPos.of(p) + " sumiu");
			assertEquals(e.resto(), v.resto(), "o resto");
			assertEquals(e.baixa(), v.baixa(), "a janela");
			assertEquals(e.postaEm(), v.postaEm(), "a hora em que foi posta");
		}
	}

	/**
	 * O LAMPIÃO (o Topo do Nether, etapa 3, 02/12/2026; o dono: "dura pelo menos 5 vezes a tocha comum"): a duração fixa é pelo menos 5 × a
	 * tocha mais longa, e a janela da chama baixa fica de 60 a 120 s em 10.000 sorteios (cabe na duração, e a duração do tipo é a fixa).
	 */
	@Test
	void oLampiaoDuraCincoVezesATochaEAJanelaFicaDentro() {
		assertTrue(Lampiao.DURACAO >= 5 * LuzesQueApagam.TOCHA_MAX, "o lampião dura " + Lampiao.DURACAO + " tiques, menos que 5 × a tocha");
		assertEquals(36_000, Lampiao.DURACAO, "o lampião cheio: 30 min");
		assertEquals(Lampiao.DURACAO, LuzesQueApagam.duracao(LuzesQueApagam.Tipo.LAMPIAO, RandomSource.create(1L)), "a duração do tipo é a fixa");
		RandomSource r = RandomSource.create(0x1A_3B1AL);
		int min = Integer.MAX_VALUE, max = 0;
		for (int i = 0; i < 10_000; i++) {
			int j = TempoDoLampiao.janela(r);
			min = Math.min(min, j);
			max = Math.max(max, j);
		}
		assertTrue(min >= 1200 && max <= 2400 && min < 1200 + 20 && max > 2400 - 20, "a janela do lampião: " + min + " a " + max);
		assertTrue(Lampiao.JANELA_MAX < Lampiao.DURACAO, "a janela cabe no lampião");
		assertTrue(!LuzesQueApagam.Tipo.LAMPIAO.apagaNaChuva, "a chuva não apaga o lampião (a vela atrás do vidro)");
		System.out.printf(Locale.ROOT, "[medida] o lampião %d tiques (%.1f × a tocha mais longa); a janela de %.0f a %.0f s%n", Lampiao.DURACAO,
				Lampiao.DURACAO / (double) LuzesQueApagam.TOCHA_MAX, min / 20.0, max / 20.0);
	}
}
