package com.devilsden.dev.variedade.fontes;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;

import com.devilsden.ruinas.estrada.Rodovias;

/**
 * O que uma fonte calcula UMA VEZ POR MUNDO (os sítios do aterro sanitário, as subestações, as linhas: o "de(Rodovias)" das frentes) e guarda
 * enquanto o Rodovias vive (a autoauditoria 2A, 17/10/2026). Conta pura: o mesmo mundo dá o mesmo resultado, em qualquer ordem.
 */
final class PorMundo<T> {
	private final Map<Rodovias, T> guardado = new WeakHashMap<>();
	private final Function<Rodovias, T> conta;

	PorMundo(Function<Rodovias, T> conta) {
		this.conta = conta;
	}

	synchronized T de(Rodovias r) {
		return this.guardado.computeIfAbsent(r, this.conta);
	}
}
