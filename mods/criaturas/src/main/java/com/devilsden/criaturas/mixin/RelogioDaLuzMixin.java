package com.devilsden.criaturas.mixin;

import com.devilsden.criaturas.goals.abrigo.LuzesQueApagam;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * O PULSO DAS LUZES QUE APAGAM (a J4 dos ajustes da Alpha, 26/11/2026; a família V-f): o tique agendado de um bloco ({@code ServerLevel.tickBlock},
 * {@code ServerLevel.java:707-711}) da tocha, da lanterna, da abóbora acesa ou da chama baixa vai ao {@link LuzesQueApagam#pulsoAgendado}.
 * Nenhuma delas tem tique agendado no jogo (a tocha de redstone tem o dela e fica fora); o jogo segue depois (o {@code tick} delas não faz
 * nada). Um só {@code @Inject} em vez de dar o {@code tick} a cada classe: o jogo salva o atraso relativo do tique e só o roda em chunk que
 * tica (o relógio para com o chunk parado), e não repete o tique do mesmo lugar e bloco. A escolha está na {@code lista-j4.md}.
 */
@Mixin(ServerLevel.class)
public abstract class RelogioDaLuzMixin {
	@Inject(method = "tickBlock", at = @At("HEAD"))
	private void devilsden$pulsoDaLuz(BlockPos pos, Block bloco, CallbackInfo ci) {
		if (LuzesQueApagam.tipo(bloco) != null) {
			LuzesQueApagam.pulsoAgendado((ServerLevel) (Object) this, pos, bloco);
		}
	}
}
