package com.devilsden.criaturas.lampiao;

import org.jetbrains.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

/**
 * O TEMPO DO LAMPIÃO NO ITEM (o Topo do Nether, etapa 3, 02/12/2026; o dono: "o item guarda o tempo já aceso ao ser posto e retirado"). O
 * 1.20.1 não tem os componentes de item (chegam no 1.20.5): o estado é a etiqueta NBT da pilha, a chave {@link #CHAVE} (int, em tiques, de 0
 * a {@link Lampiao#DURACAO} − 1): o tempo JÁ ACESO. Ausente vale 0 (cheio); gravar 0 TIRA a chave, e o lampião cheio empilha com o do
 * comando e o da criativa. Não usar a {@code BlockStateTag}: o {@code BlockItem.place} a lê.
 * <p>
 * A conta pura (testada pelo {@code TempoDoLampiaoTest}, sem iniciar o jogo): só lê as constantes de compilação do {@link Lampiao}.
 */
public final class TempoDoLampiao {
	public static final String CHAVE = "tempo_aceso";
	/** A largura cheia da barra do item (a do jogo). */
	public static final int BARRA = 13;
	/** Um minuto, em tiques (a dica). */
	public static final int MINUTO = 1200;

	private TempoDoLampiao() {
	}

	/** O tempo aceso cortado na faixa: o negativo vale 0, o que passa vale {@code DURACAO − 1} (o resto nunca é 0 num item aceso). */
	public static int cortar(int tempoAceso) {
		return Math.max(0, Math.min(Lampiao.DURACAO - 1, tempoAceso));
	}

	/** O tempo já aceso na etiqueta (ausente: 0). */
	public static int tempoAceso(@Nullable CompoundTag etiqueta) {
		if (etiqueta == null || !etiqueta.contains(CHAVE, Tag.TAG_ANY_NUMERIC)) {
			return 0;
		}
		return cortar(etiqueta.getInt(CHAVE));
	}

	/** Grava na etiqueta (0 tira a chave). */
	public static void gravar(CompoundTag etiqueta, int tempoAceso) {
		int t = cortar(tempoAceso);
		if (t == 0) {
			etiqueta.remove(CHAVE);
		} else {
			etiqueta.putInt(CHAVE, t);
		}
	}

	/** Grava na pilha (0 tira a chave, e a etiqueta vazia some: o cheio empilha com o do comando). */
	public static void gravar(ItemStack pilha, int tempoAceso) {
		int t = cortar(tempoAceso);
		if (t == 0) {
			pilha.removeTagKey(CHAVE);
		} else {
			pilha.getOrCreateTag().putInt(CHAVE, t);
		}
	}

	/** O resto do relógio de um lampião posto com este tempo aceso (no mínimo 1). */
	public static int resto(int tempoAceso) {
		return Math.max(1, Lampiao.DURACAO - cortar(tempoAceso));
	}

	/** O tempo aceso de volta ao item, pelo resto do relógio. */
	public static int tempoDoResto(int resto) {
		return cortar(Lampiao.DURACAO - resto);
	}

	/** A largura da barra (13 cheio, 0 no fim). */
	public static int largura(int tempoAceso) {
		return Math.round((float) BARRA * resto(tempoAceso) / Lampiao.DURACAO);
	}

	/** Os minutos da dica, arredondados para cima (36.000 → 30; 1 → 1). */
	public static int minutos(int resto) {
		return (Math.max(0, resto) + MINUTO - 1) / MINUTO;
	}

	/** O lampião posto com este resto já nasce com a chama baixa (o mesmo corte do pulso: o resto ≤ a janela)? */
	public static boolean jaNaJanela(int resto, int janela) {
		return resto <= janela;
	}

	/** A janela da chama baixa sorteada (de {@link Lampiao#JANELA_MIN} a {@link Lampiao#JANELA_MAX}). */
	public static int janela(RandomSource r) {
		return Lampiao.JANELA_MIN + r.nextInt(Lampiao.JANELA_MAX - Lampiao.JANELA_MIN + 1);
	}
}
