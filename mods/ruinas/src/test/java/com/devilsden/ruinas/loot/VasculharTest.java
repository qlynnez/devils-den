package com.devilsden.ruinas.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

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

	@Test
	void osSaisSaoProprios() {
		assertNotEquals(Vasculhar.SAL_DO_VASCULHAR, Vasculhar.SAL_DA_CHANCE_DO_VASCULHAR);
		assertEquals(3, Vasculhar.MAXIMO_DE_PILHAS);
		assertEquals(Vasculhar.MAXIMO_DE_PILHAS, TabelasDoLoot.MENOR_DO_VASCULHAR, "o menor das tabelas do vasculhar é o que o clique solta");
	}
}
