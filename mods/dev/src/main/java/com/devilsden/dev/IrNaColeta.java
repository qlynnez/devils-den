package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * A câmera e a contagem das lixeiras e das caçambas (a atualização de variação, a frente 1L; o esboço do commit de reserva, 16/10/2026),
 * com os comandos reservados no plano da variação (§9.5):
 * <pre>
 * /dd coleta ir lixeira|cacamba INDICE VISTA DIST ALT
 * /dd coleta contar RAIO
 * </pre>
 * Por enquanto, nenhum comando: o registrar não registra nada.
 */
final class IrNaColeta {
	private IrNaColeta() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
