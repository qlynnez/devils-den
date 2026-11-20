package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.NbtDaCriatura;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Marcas;

import net.minecraft.nbt.CompoundTag;

import org.junit.jupiter.api.Test;

/** A semente que volta igual pelo NBT (a lista da V0, V0-08; a lição a-semente-no-double-perde-os-bits). */
class NbtDaCriaturaTest {
	static final long[] SEMENTES = {0L, 1L, -1L, Long.MAX_VALUE, Long.MIN_VALUE, (1L << 53) + 1, -(1L << 53) - 1, 0xA1FA_0001L,
			0x7FFF_FFFF_FFFF_FFFEL};

	@Test
	void aSementeVoltaIgual() {
		UUID dono = UUID.fromString("11111111-2222-4333-8444-555555555555");
		for (long s : SEMENTES) {
			CompoundTag tag = new CompoundTag();
			CompoundTag volta = Marcas.maisUmaVolta(Marcas.voltaVazia());
			NbtDaCriatura.gravar(tag, s, Fase.ATORDOADA, 37, Marcas.QUEIMADA, volta, dono);
			NbtDaCriatura.Lido lido = NbtDaCriatura.ler(tag.copy());
			assertEquals(s, lido.semente(), "a semente " + s);
			assertEquals(Genomas.sortear(s), Genomas.sortear(lido.semente()), "o genoma da semente " + s);
			assertEquals(Fase.ATORDOADA, lido.fase());
			assertEquals(37, lido.tiques());
			assertEquals(Marcas.QUEIMADA, (byte) lido.marcas());
			assertEquals(1, Marcas.voltas(lido.volta()));
			assertEquals(dono, lido.dono());
		}
	}

	/** O que a lição ensina: o 2^53 + 1 passado por um double volta outro (por isso a semente é LONG no NBT e no pacote). */
	@Test
	void oDoublePerdeOsBits() {
		long s = (1L << 53) + 1;
		assertNotEquals(s, (long) (double) s);
	}

	@Test
	void oQueFaltaFicaNulo() {
		NbtDaCriatura.Lido lido = NbtDaCriatura.ler(new CompoundTag());
		assertNull(lido.semente());
		assertNull(lido.fase());
		assertNull(lido.marcas());
		assertNull(lido.volta());
		assertNull(lido.dono());
	}
}
