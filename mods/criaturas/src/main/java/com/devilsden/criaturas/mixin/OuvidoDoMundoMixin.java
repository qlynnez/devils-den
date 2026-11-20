package com.devilsden.criaturas.mixin;

import com.devilsden.criaturas.percepcao.OuvidoDaCriatura;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * O OUVIDO NO MUNDO (a V4, pacote 1, 20/11/2026; a família V-e): todo evento do jogo no servidor ({@code ServerLevel.gameEvent}, o caminho
 * de todos: o {@code Level.gameEvent} da entidade e do bloco chega aqui) passa pelo {@link OuvidoDaCriatura#ouvir} antes do despacho do
 * jogo, que só procura ouvintes até 16 blocos ({@code GameEventDispatcher.java:20-48}). Sem criatura carregada, sai na 1ª linha.
 */
@Mixin(ServerLevel.class)
public abstract class OuvidoDoMundoMixin {
	@Inject(method = "gameEvent(Lnet/minecraft/world/level/gameevent/GameEvent;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V",
			at = @At("HEAD"))
	private void devilsden$ouvir(GameEvent evento, Vec3 pos, GameEvent.Context contexto, CallbackInfo ci) {
		OuvidoDaCriatura.ouvir((ServerLevel) (Object) this, evento, pos, contexto);
	}
}
