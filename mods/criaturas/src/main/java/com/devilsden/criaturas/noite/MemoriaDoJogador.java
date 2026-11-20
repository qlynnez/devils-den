package com.devilsden.criaturas.noite;

import java.util.Iterator;
import java.util.LinkedHashSet;

/**
 * A MEMÓRIA DO JOGADOR (a V5, pacote 1, 20/11/2026; o plano da Alpha, 2.1 "A noite como jogo", item 5 da V5): as assinaturas grossas das
 * criaturas que AQUELE jogador já viu, para o diretor nunca escolher uma assinatura já vista (o dono: "o jogador nunca vai conseguir ver a
 * mesma criatura duas vezes", {@code docs/design/03-alpha-jogavel.md:53-54}). Conta pura, salva no {@code EstadoDaNoite} (8 bytes cada).
 * <p>
 * Grava quando o jogador a VÊ (o {@code vistaPor} do servidor), não quando ela nasce: a que nasceu e ninguém viu não gasta o espaço. A
 * mesma criatura na mesma noite (o vulto, a caçada, a volta) é a mesma semente: a memória vale para a ESCOLHA da semente das noites
 * seguintes. O teto é {@link ParametrosDaNoite#MEMORIA_TETO}; acima dele, sai a mais antiga. A V2 (pacote 1) dá a assinatura de verdade
 * (≥ 10^6 classes) e as regras a mais (≥ 3 eixos de diferença das últimas 20 a 30, nunca o mesmo temperamento em seguida): a troca é na
 * {@link SelecaoPeloContexto.Filtros}.
 */
public final class MemoriaDoJogador {
	/** A ordem de entrada: a mais antiga primeiro (a que sai acima do teto). */
	private final LinkedHashSet<Long> vistas = new LinkedHashSet<>();
	private long ultima;
	private boolean temUltima;

	/** O jogador já viu esta assinatura? */
	public boolean viu(long assinatura) {
		return this.vistas.contains(assinatura);
	}

	/** Grava a assinatura vista; devolve se é nova. */
	public boolean lembrar(long assinatura) {
		this.ultima = assinatura;
		this.temUltima = true;
		if (this.vistas.contains(assinatura)) {
			return false;
		}
		this.vistas.add(assinatura);
		while (this.vistas.size() > ParametrosDaNoite.MEMORIA_TETO) {
			Iterator<Long> it = this.vistas.iterator();
			it.next();
			it.remove();
		}
		return true;
	}

	/** A última assinatura vista (ou nenhuma). */
	public boolean temUltima() {
		return this.temUltima;
	}

	public long ultima() {
		return this.ultima;
	}

	public int tamanho() {
		return this.vistas.size();
	}

	/** Para o NBT: na ordem, a mais antiga primeiro. */
	public long[] paraSalvar() {
		long[] l = new long[this.vistas.size()];
		int i = 0;
		for (long a : this.vistas) {
			l[i++] = a;
		}
		return l;
	}

	/** Do NBT. */
	public static MemoriaDoJogador carregar(long[] l) {
		MemoriaDoJogador m = new MemoriaDoJogador();
		for (long a : l) {
			m.lembrar(a);
		}
		m.temUltima = false;
		return m;
	}
}
