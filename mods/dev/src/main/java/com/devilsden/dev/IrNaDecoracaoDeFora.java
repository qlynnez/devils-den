package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * A câmera e a contagem da frente 1F da decoração parte 3 (o esboço do commit de reserva da onda 1, 18/10/2026), com os comandos reservados no plano-onda1:
 * <pre>
 * /dd decoracao_fora ir base|usinagem|metro|miudo|carrinho INDICE VISTA DIST ALT
 * /dd decoracao_fora contar RAIO
 * </pre>
 * Por enquanto, nenhum comando: o registrar não registra nada.
 */
final class IrNaDecoracaoDeFora {
	private IrNaDecoracaoDeFora() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
