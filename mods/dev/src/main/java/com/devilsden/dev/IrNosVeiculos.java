package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * A câmera e a contagem da frente 1C da decoração parte 3 (o esboço do commit de reserva da onda 1, 18/10/2026), com os comandos reservados no plano-onda1:
 * <pre>
 * /dd veiculos ir moto_da_policia|patinete|fora_de_estrada|metade|lixo_no_aterro|gondola INDICE VISTA DIST ALT
 * /dd veiculos contar RAIO
 * </pre>
 * Por enquanto, nenhum comando: o registrar não registra nada.
 */
final class IrNosVeiculos {
	private IrNosVeiculos() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
