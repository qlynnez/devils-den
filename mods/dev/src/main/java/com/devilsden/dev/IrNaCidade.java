package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * A câmera e a contagem da frente 1R da decoração parte 3 (o esboço do commit de reserva da onda 1, 18/10/2026), com os comandos reservados no plano-onda1:
 * <pre>
 * /dd cidade ir hidrante|orelhao|painel|outdoor|mupi|mapa|esteira|numero|vocacao INDICE VISTA DIST ALT
 * /dd cidade contar RAIO
 * </pre>
 * Por enquanto, nenhum comando: o registrar não registra nada.
 */
final class IrNaCidade {
	private IrNaCidade() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
