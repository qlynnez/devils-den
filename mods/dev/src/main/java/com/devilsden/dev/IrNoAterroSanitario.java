package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * A câmera e a contagem dos aterros sanitários (a atualização de variação, a frente 1L; o esboço do commit de reserva, 16/10/2026), com os
 * comandos reservados no plano da variação (§9.5):
 * <pre>
 * /dd aterro_sanitario ir CENA INDICE VISTA DIST ALT
 * /dd aterro_sanitario contar RAIO
 * </pre>
 * Por enquanto, nenhum comando: o registrar não registra nada.
 */
final class IrNoAterroSanitario {
	private IrNoAterroSanitario() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
