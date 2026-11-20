package com.devilsden.criaturas.goals.abrigo;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.LongStream;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.resources.ResourceLocation;

/**
 * AS MARCAS DE UM CHUNK (a marca do posto, a V4, pacote 2): as posições ({@code BlockPos.asLong}) que o JOGADOR pôs, com o bloco que ele pôs
 * (o id). É o valor do anexo do chunk ({@link MarcaDoPosto#TIPO}); muda no lugar, e quem muda chama o {@code setUnsaved(true)}.
 * <p>
 * No disco, um mapa do id do bloco para a lista das posições (um {@code LongArrayTag}): o mesmo bloco repetido não repete o id. O id que o
 * jogo não conhece mais (o mod que saiu) fica gravado e nunca vale (nenhum bloco do mundo tem esse id).
 */
public final class MarcasDoChunk {
	private static final Codec<long[]> POSICOES = Codec.LONG_STREAM.xmap(LongStream::toArray, LongStream::of);
	/** O codec do anexo: {o id do bloco: [as posições]}. */
	public static final Codec<MarcasDoChunk> CODEC = Codec.unboundedMap(ResourceLocation.CODEC, POSICOES).xmap(MarcasDoChunk::deMapa,
			MarcasDoChunk::paraMapa);

	private final Long2ObjectMap<ResourceLocation> marcas = new Long2ObjectOpenHashMap<>();

	public void marcar(long posicao, ResourceLocation bloco) {
		this.marcas.put(posicao, bloco);
	}

	/** Tira a marca; devolve se havia. */
	public boolean desmarcar(long posicao) {
		return this.marcas.remove(posicao) != null;
	}

	/** O bloco que o jogador pôs na posição, ou null. */
	@Nullable
	public ResourceLocation bloco(long posicao) {
		return this.marcas.get(posicao);
	}

	public int tamanho() {
		return this.marcas.size();
	}

	public boolean vazio() {
		return this.marcas.isEmpty();
	}

	/** Uma cópia (o teste compara o que voltou do disco). */
	public Map<Long, ResourceLocation> comoMapa() {
		return new HashMap<>(this.marcas);
	}

	static MarcasDoChunk deMapa(Map<ResourceLocation, long[]> mapa) {
		MarcasDoChunk m = new MarcasDoChunk();
		for (Map.Entry<ResourceLocation, long[]> e : mapa.entrySet()) {
			for (long p : e.getValue()) {
				m.marcas.put(p, e.getKey());
			}
		}
		return m;
	}

	static Map<ResourceLocation, long[]> paraMapa(MarcasDoChunk m) {
		Map<ResourceLocation, LongArrayList> porBloco = new HashMap<>();
		for (Long2ObjectMap.Entry<ResourceLocation> e : m.marcas.long2ObjectEntrySet()) {
			porBloco.computeIfAbsent(e.getValue(), k -> new LongArrayList()).add(e.getLongKey());
		}
		Map<ResourceLocation, long[]> mapa = new HashMap<>();
		porBloco.forEach((bloco, lista) -> {
			long[] ps = lista.toLongArray();
			Arrays.sort(ps);
			mapa.put(bloco, ps);
		});
		return mapa;
	}
}
