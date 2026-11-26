package com.devilsden.criaturas.goals.abrigo;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

/**
 * OS RELÓGIOS DE UM CHUNK (as luzes que apagam, a J4 dos ajustes da Alpha, 26/11/2026): o relógio de cada luz que o JOGADOR pôs (a tocha, a
 * lanterna, a abóbora acesa), pela posição ({@code BlockPos.asLong}). É o valor do anexo do chunk ({@link LuzesQueApagam#TIPO}), no molde
 * das {@link MarcasDoChunk}: muda no lugar, e quem muda chama o {@code setUnsaved(true)}.
 * <p>
 * No disco, uma lista de {p: a posição, r: o resto em tiques, b: a janela da chama baixa em tiques, t: o tique do mundo em que foi posta}.
 */
public final class RelogiosDoChunk {
	/** O relógio de uma luz: o resto (desconta a cada pulso), a janela da chama baixa (o aviso) e a hora em que foi posta (os 3 s de perdão). */
	public static final class Relogio {
		int resto;
		final int baixa;
		final long postaEm;

		Relogio(int resto, int baixa, long postaEm) {
			this.resto = resto;
			this.baixa = baixa;
			this.postaEm = postaEm;
		}

		/** Os tiques de fogo que restam. */
		public int resto() {
			return this.resto;
		}

		/** A janela do aviso: com o resto até aqui, a chama baixa (a tocha) ou a fumaça e o estalo (a lanterna, a abóbora). */
		public int baixa() {
			return this.baixa;
		}

		/** O tique do mundo ({@code getGameTime}) em que o jogador a pôs. */
		public long postaEm() {
			return this.postaEm;
		}
	}

	private record Entrada(long p, int r, int b, long t) {
	}

	private static final Codec<Entrada> ENTRADA = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("p").forGetter(Entrada::p),
			Codec.INT.fieldOf("r").forGetter(Entrada::r), Codec.INT.fieldOf("b").forGetter(Entrada::b), Codec.LONG.fieldOf("t").forGetter(
					Entrada::t)).apply(i, Entrada::new));
	/** O codec do anexo: a lista dos relógios. */
	public static final Codec<RelogiosDoChunk> CODEC = ENTRADA.listOf().xmap(RelogiosDoChunk::deLista, RelogiosDoChunk::paraLista);

	private final Long2ObjectMap<Relogio> relogios = new Long2ObjectOpenHashMap<>();

	/** Põe (ou troca) o relógio da posição. */
	public void por(long posicao, int resto, int baixa, long postaEm) {
		this.relogios.put(posicao, new Relogio(resto, baixa, postaEm));
	}

	/** O relógio da posição, ou null. */
	@Nullable
	public Relogio de(long posicao) {
		return this.relogios.get(posicao);
	}

	/** Tira o relógio; devolve o que havia (ou null). */
	@Nullable
	public Relogio tirar(long posicao) {
		return this.relogios.remove(posicao);
	}

	/** Muda o relógio de lugar (o pilar que afunda); devolve se havia. */
	public boolean mover(long de, long para) {
		Relogio r = this.relogios.remove(de);
		if (r == null) {
			return false;
		}
		this.relogios.put(para, r);
		return true;
	}

	public int tamanho() {
		return this.relogios.size();
	}

	public boolean vazio() {
		return this.relogios.isEmpty();
	}

	/** As posições com relógio (uma cópia: o /dd e o teste). */
	public long[] posicoes() {
		return this.relogios.keySet().toLongArray();
	}

	static RelogiosDoChunk deLista(List<Entrada> lista) {
		RelogiosDoChunk m = new RelogiosDoChunk();
		for (Entrada e : lista) {
			m.relogios.put(e.p(), new Relogio(e.r(), e.b(), e.t()));
		}
		return m;
	}

	static List<Entrada> paraLista(RelogiosDoChunk m) {
		List<Entrada> lista = new ArrayList<>(m.relogios.size());
		for (Long2ObjectMap.Entry<Relogio> e : m.relogios.long2ObjectEntrySet()) {
			Relogio r = e.getValue();
			lista.add(new Entrada(e.getLongKey(), r.resto, r.baixa, r.postaEm));
		}
		lista.sort((a, b) -> Long.compare(a.p(), b.p()));
		return lista;
	}
}
