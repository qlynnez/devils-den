package com.devilsden.criaturas.mixin;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Visao;

import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O RASTREIO DA CRIATURA A 96 BLOCOS FIXOS (a V0, 20/11/2026; a família V-e).
 * <p>
 * O desenho a distância fixa ({@code CriaturaDoVirus.shouldRenderAtSqrDistance}) só vale se o servidor manda a criatura ao cliente. O
 * servidor a manda até o rastreio do tipo (6 chunks = 96 blocos) × a escala do servidor ({@code ChunkMap.TrackedEntity.getEffectiveRange},
 * {@code ChunkMap.java:1404-1419}); e, no mundo de um jogador, essa escala é a "Distância das entidades" do cliente
 * ({@code IntegratedServer.java:241-243}): em 50%, o servidor só a mandava até 48 blocos, e a vitrine sumia a 64 (MEDIDO na rodada da V0,
 * 20/11/2026). Aqui o rastreio da criatura fica nos 96 blocos ({@link Visao#DISTANCIA}), com qualquer escala (o degrau gráfico, a
 * porcentagem do servidor dedicado); o teto da distância de visão do servidor ({@code updatePlayer}, {@code :1390}) continua.
 */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class RastreioDaCriaturaMixin {
	@Shadow
	@Final
	Entity entity;

	@Inject(method = "getEffectiveRange", at = @At("RETURN"), cancellable = true)
	private void devilsden$rastreioFixo(CallbackInfoReturnable<Integer> cir) {
		if (this.entity instanceof CriaturaDoVirus) {
			cir.setReturnValue((int) Visao.DISTANCIA);
		}
	}
}
