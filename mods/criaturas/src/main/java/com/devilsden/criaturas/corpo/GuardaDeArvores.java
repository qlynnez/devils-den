package com.devilsden.criaturas.corpo;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * A GUARDA das árvores dos indivíduos (a V1, pacote 2, 20/11/2026): uma árvore por semente e volta, com TETO e o descarte da que ficou mais
 * tempo sem uso (a ordem de acesso do {@link LinkedHashMap}). Conta pura e genérica (o teste a confere sem o jogo); o cliente guarda nela as
 * {@code ArvoreDaCriatura} (~300 KB cada pela conta dos objetos: o teto segura a memória).
 * <p>
 * A chave é a semente e o hash da VOLTA (o que cada atordoamento deixou: a V2 muda a árvore pela volta); duas criaturas com a mesma semente e
 * voltas diferentes têm árvores separadas, e nenhuma refaz a da outra a cada quadro. Só o fio do desenho a usa (não é sincronizada).
 *
 * @param <V> a árvore
 */
public final class GuardaDeArvores<V> {
	/** A chave: a semente e o hash da volta. */
	public record Chave(long semente, int volta) {
	}

	private final int teto;
	private final LinkedHashMap<Chave, V> mapa;
	private int montadas;

	public GuardaDeArvores(int teto) {
		if (teto < 1) {
			throw new IllegalArgumentException("o teto da guarda tem de ser ao menos 1");
		}
		this.teto = teto;
		this.mapa = new LinkedHashMap<>(16, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Chave, V> mais) {
				return this.size() > GuardaDeArvores.this.teto;
			}
		};
	}

	/** A árvore da chave; se não há, monta (e a mais velha sai, passado o teto). */
	public V obter(Chave chave, Function<Chave, V> montar) {
		V v = this.mapa.get(chave);
		if (v == null) {
			v = montar.apply(chave);
			this.montadas++;
			this.mapa.put(chave, v);
		}
		return v;
	}

	/** Esvazia (o F3+T: a biblioteca relida). */
	public void limpar() {
		this.mapa.clear();
	}

	public int tamanho() {
		return this.mapa.size();
	}

	public int teto() {
		return this.teto;
	}

	/** Quantas árvores foram montadas desde o começo (as que saíram e voltaram contam de novo). */
	public int montadas() {
		return this.montadas;
	}

	public boolean tem(Chave chave) {
		return this.mapa.containsKey(chave);
	}
}
