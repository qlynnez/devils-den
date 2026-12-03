package com.devilsden.terra.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.devilsden.terra.PortalDosBosses;
import com.devilsden.terra.VitoriaDoDevilsDen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * A vitória ao entrar no portal (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 5.1). Onde a regra do portal vale, a conta
 * do tempo dentro do portal ({@code Entity.handleNetherPortal}, l. 2007-2036 do 1.20.1) é a NOSSA, que nunca chama o {@code getLevel(NETHER)}
 * nem o {@code changeDimension}: o jogador que fica o tempo do jogo dentro (80 tiques; 1 no criativo) vence ({@link VitoriaDoDevilsDen}); o
 * passageiro não conta; nenhuma outra entidade viaja. Fora de um portal, nada: lê só os dois campos ({@code isInsidePortal} e
 * {@code portalTime}) e devolve ao jogo.
 */
@Mixin(Entity.class)
public abstract class PortalDaVitoriaMixin {
	@Shadow
	protected boolean isInsidePortal;
	@Shadow
	protected int portalTime;
	@Shadow
	protected BlockPos portalEntrancePos;

	@Shadow
	protected abstract void processPortalCooldown();

	@Shadow
	public abstract int getPortalWaitTime();

	@Shadow
	public abstract Level level();

	@Shadow
	public abstract boolean isPassenger();

	@Shadow
	public abstract void setPortalCooldown();

	@Inject(method = "handleNetherPortal", at = @At("HEAD"), cancellable = true)
	private void devilsden$portalDaVitoria(CallbackInfo ci) {
		if (!this.isInsidePortal && this.portalTime <= 0) {
			return;
		}
		if (!(this.level() instanceof ServerLevel s) || !PortalDosBosses.ativo(s)) {
			return;
		}
		boolean jogador = (Object) this instanceof ServerPlayer;
		VitoriaDoDevilsDen.Passo p = VitoriaDoDevilsDen.passo(this.isInsidePortal, this.isPassenger(), jogador, this.portalTime,
				this.getPortalWaitTime());
		this.portalTime = p.tempo();
		this.isInsidePortal = false;
		if (p.vence()) {
			this.setPortalCooldown();
			VitoriaDoDevilsDen.vencer((ServerPlayer) (Object) this, s, this.portalEntrancePos);
		}
		this.processPortalCooldown();
		ci.cancel();
	}
}
