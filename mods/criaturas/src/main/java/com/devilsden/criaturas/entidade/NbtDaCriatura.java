package com.devilsden.criaturas.entidade;

import java.util.UUID;

import com.devilsden.criaturas.genoma.Marcas;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import org.jetbrains.annotations.Nullable;

/**
 * O NBT da criatura: só o {@code /summon} com dados, o {@code /data} e o {@code /dd criatura} o usam, porque ela NUNCA vai para o disco (o
 * {@code disableSaving()}). Conta pura, testada sem o jogo ({@code NbtDaCriaturaTest}): a semente volta igual (um {@code long}, nunca um
 * {@code double}: a lição a-semente-no-double-perde-os-bits).
 */
public final class NbtDaCriatura {
	public static final String SEMENTE = "semente";
	public static final String FASE = "fase";
	public static final String TIQUES = "tiques";
	public static final String MARCAS = "marcas";
	public static final String VOLTA = "volta";
	public static final String DONO = "dono";

	/** O que se lê de volta (cada campo pode faltar). */
	public record Lido(@Nullable Long semente, @Nullable Fase fase, int tiques, @Nullable Byte marcas, @Nullable CompoundTag volta,
			@Nullable UUID dono) {
	}

	private NbtDaCriatura() {
	}

	public static void gravar(CompoundTag tag, long semente, Fase fase, int tiques, byte marcas, CompoundTag volta, @Nullable UUID dono) {
		tag.putLong(SEMENTE, semente);
		tag.putString(FASE, fase.name());
		tag.putInt(TIQUES, tiques);
		tag.putByte(MARCAS, marcas);
		tag.put(VOLTA, volta.copy());
		if (dono != null) {
			tag.putUUID(DONO, dono);
		}
	}

	public static Lido ler(CompoundTag tag) {
		Long semente = tag.contains(SEMENTE, Tag.TAG_LONG) ? tag.getLong(SEMENTE) : null;
		Fase fase = tag.contains(FASE, Tag.TAG_STRING) ? Fase.porNome(tag.getString(FASE)) : null;
		int tiques = tag.getInt(TIQUES);
		Byte marcas = tag.contains(MARCAS, Tag.TAG_BYTE) ? tag.getByte(MARCAS) : null;
		CompoundTag volta = tag.contains(VOLTA, Tag.TAG_COMPOUND) ? tag.getCompound(VOLTA).copy() : null;
		UUID dono = tag.hasUUID(DONO) ? tag.getUUID(DONO) : null;
		return new Lido(semente, fase, tiques, marcas, volta, dono);
	}

	/** A volta lida, ou a vazia. */
	public static CompoundTag voltaOuVazia(@Nullable CompoundTag volta) {
		return volta != null ? volta : Marcas.voltaVazia();
	}
}
