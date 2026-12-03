package com.devilsden.terra.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.server.level.ServerPlayer;

/**
 * O campo privado {@code isChangingDimension} do {@code ServerPlayer} (l. 178 do 1.20.1), para a vitória do Devils Den fazer o que a saída do
 * End faz ({@code changeDimension}, l. 731): o jogador fora do mundo, com a tela aberta, fica invulnerável ({@code isInvulnerableTo}, l. 949)
 * e não morre do fogo, do veneno ou da fome enquanto o servidor segue (o dedicado e o mundo aberto em LAN não pausam). A correção do crítico
 * na especificação 05-etapa5, 5.2.
 */
@Mixin(ServerPlayer.class)
public interface JogadorMudandoDeDimensaoAcessor {
	@Accessor("isChangingDimension")
	void devilsden$setMudandoDeDimensao(boolean valor);
}
