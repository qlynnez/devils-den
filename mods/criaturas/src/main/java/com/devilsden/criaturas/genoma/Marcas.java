package com.devilsden.criaturas.genoma;

import net.minecraft.nbt.CompoundTag;

/**
 * As MARCAS da criatura, sincronizadas com o cliente (a Alpha jogável; o plano da Alpha, 2.1 "O atordoamento no lugar da morte, e a volta
 * mudada").
 * <p>
 * O CONTRATO da V0 (19/11/2026):
 * <ul>
 * <li>os bits do {@code BYTE} sincronizado ({@code CriaturaDoVirus.marcas()}): o que o desenho e o som precisam saber agora (escalando,
 * atordoada, recuando, no teto, queimada) e a postura ({@link #DE_PE}, que troca a caixa). Bit novo vai no fim (o 1 &lt;&lt; 6);</li>
 * <li>a VOLTA MUDADA, um {@code COMPOUND_TAG} sincronizado ({@code CriaturaDoVirus.volta()}): o que cada atordoamento deixou no corpo (o
 * queimado vira crosta, o membro vira toco e depois broto, a cada volta um broto cresce). O formato é da V2; a V0 só conta as voltas.</li>
 * </ul>
 */
public final class Marcas {
	public static final byte ESCALANDO = 1;
	public static final byte ATORDOADA = 1 << 1;
	public static final byte RECUANDO = 1 << 2;
	public static final byte NO_TETO = 1 << 3;
	public static final byte QUEIMADA = 1 << 4;
	/** A postura: de pé (a caixa de 2,2) ou rastejando (a de 1,25, o padrão). Não é marca da volta. */
	public static final byte DE_PE = 1 << 5;

	/** A volta mudada: a versão do formato (a V2 sobe) e o número de voltas (cada atordoamento que acabou). */
	public static final String VOLTA_FORMATO = "formato";
	public static final String VOLTA_VOLTAS = "voltas";
	public static final int FORMATO_DA_V0 = 1;

	private Marcas() {
	}

	public static boolean tem(byte marcas, byte marca) {
		return (marcas & marca) != 0;
	}

	public static byte com(byte marcas, byte marca, boolean ligada) {
		return (byte) (ligada ? marcas | marca : marcas & ~marca);
	}

	/** A volta de quem nunca foi atordoada. */
	public static CompoundTag voltaVazia() {
		CompoundTag volta = new CompoundTag();
		volta.putInt(VOLTA_FORMATO, FORMATO_DA_V0);
		volta.putInt(VOLTA_VOLTAS, 0);
		return volta;
	}

	/** Uma volta a mais (uma CÓPIA nova: o dado sincronizado só se manda quando o valor muda). */
	public static CompoundTag maisUmaVolta(CompoundTag volta) {
		CompoundTag nova = volta.copy();
		if (!nova.contains(VOLTA_FORMATO)) {
			nova.putInt(VOLTA_FORMATO, FORMATO_DA_V0);
		}
		nova.putInt(VOLTA_VOLTAS, nova.getInt(VOLTA_VOLTAS) + 1);
		return nova;
	}

	public static int voltas(CompoundTag volta) {
		return volta.getInt(VOLTA_VOLTAS);
	}
}
