package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * A câmera e a contagem da rede elétrica (a atualização de variação, a frente 1E; o esboço do commit de reserva, 16/10/2026): as
 * subestações, as torres, os vãos, os postes e as linhas, com os comandos reservados no plano da variação (§9.5):
 * <pre>
 * /dd energia ir subestacao|torre|vao|poste|linha INDICE VISTA DIST ALT
 * /dd energia contar RAIO
 * </pre>
 * Por enquanto, nenhum comando: o registrar não registra nada.
 */
final class IrNaEnergia {
	private IrNaEnergia() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
