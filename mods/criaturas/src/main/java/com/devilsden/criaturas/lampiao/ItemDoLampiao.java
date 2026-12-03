package com.devilsden.criaturas.lampiao;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * O ITEM DO LAMPIÃO (o Topo do Nether, etapa 3, 02/12/2026): o aceso mostra a barra (o comprimento é o que resta; a cor é fixa, o dono é
 * daltônico) e a dica "Resta N min de chama", com a linha de que o tempo só corre com o lampião posto (a decisão 3: na mão e no inventário
 * ele fica parado, como a tocha na mão); o apagado mostra como reacender. A etiqueta só muda no tirar (a função de loot), nunca por tique.
 */
public class ItemDoLampiao extends BlockItem {
	private final boolean aceso;

	public ItemDoLampiao(Block bloco, Properties propriedades, boolean aceso) {
		super(bloco, propriedades);
		this.aceso = aceso;
	}

	@Override
	public boolean isBarVisible(ItemStack pilha) {
		return this.aceso && TempoDoLampiao.tempoAceso(pilha.getTag()) > 0;
	}

	@Override
	public int getBarWidth(ItemStack pilha) {
		return TempoDoLampiao.largura(TempoDoLampiao.tempoAceso(pilha.getTag()));
	}

	@Override
	public int getBarColor(ItemStack pilha) {
		return Lampiao.COR_DA_BARRA;
	}

	@Override
	public void appendHoverText(ItemStack pilha, @Nullable Level level, List<Component> linhas, TooltipFlag bandeira) {
		super.appendHoverText(pilha, level, linhas, bandeira);
		if (this.aceso) {
			int resto = TempoDoLampiao.resto(TempoDoLampiao.tempoAceso(pilha.getTag()));
			linhas.add(Component.translatable("item.devilsden_criaturas.lampiao.resta", TempoDoLampiao.minutos(resto)).withStyle(
					ChatFormatting.GRAY));
			linhas.add(Component.translatable("item.devilsden_criaturas.lampiao.parada").withStyle(ChatFormatting.DARK_GRAY));
		} else {
			linhas.add(Component.translatable("item.devilsden_criaturas.lampiao_apagado.dica").withStyle(ChatFormatting.GRAY));
		}
	}
}
