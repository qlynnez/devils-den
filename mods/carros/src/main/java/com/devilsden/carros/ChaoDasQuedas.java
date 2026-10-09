package com.devilsden.carros;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;

/**
 * O CHÃO DE UMA QUEDA FORA DO AEROPORTO para as cenas dos aviões (M4A2f, 09/10/2026; Quedas): a regra do chão de verdade do lugar, como
 * o ChaoDosAvioes faz no aeroporto. O topo de cada coluna do NÚCLEO da queda é o da conta das Ruínas (QuedasDoMundo.Queda.topo: a
 * superfície planejada mais a marca, o sulco, o buraco do nariz, as craterinhas, a terra jogada; desde 09/10/2026, a regra dos assentos:
 * o caminho segue o chão suavizado, e o assento do destroço principal é plano), o mesmo que o ChaoDaQueda escreve;
 * o bioma não muda a altura (o topo é o mesmo nas duas hipóteses: tudo firme). Fora do núcleo a conta não sabe o chão (a borda volta ao
 * chão de antes): a coluna é proibida. Sem lote, rua, cerca, duna nem mobília (a queda fica longe de tudo: o QuedasDoMundo confere).
 * Guarda o que mediu. Conta pura.
 */
final class ChaoDasQuedas extends ChaoDosAvioes {
	private static final int[] NADA = new int[0];
	final Queda q;
	private final Map<Long, int[]> topos = new HashMap<>();

	ChaoDasQuedas(Queda q) {
		super(q.alvoLiso((int) Math.floor(q.principal()[0]), (int) Math.floor(q.principal()[1])));
		this.q = q;
	}

	@Override
	int[] coluna(int x, int z) {
		int[] c = this.topos.computeIfAbsent(((long) x << 32) ^ (z & 0xFFFFFFFFL), k -> {
			Integer t = this.q.topo(x, z);
			return t == null ? NADA : new int[] {t, t};
		});
		return c.length == 0 ? null : c;
	}

	@Override
	Predio lote(int x, int z) {
		return null;
	}

	@Override
	boolean naDuna(int x, int z) {
		return false;
	}

	@Override
	boolean firme(int x, int z) {
		return this.coluna(x, z) != null;
	}

	@Override
	boolean proibida(int x, int z, Predio hangar, boolean patio) {
		return this.coluna(x, z) == null;
	}

	@Override
	boolean emLote(int x, int z) {
		return false;
	}

	@Override
	int altoDaCerca(int x, int z) {
		return 0;
	}

	@Override
	List<CaixaAlta> mobilia(int x0, int z0, int x1, int z1) {
		return List.of();
	}
}
