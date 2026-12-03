package com.devilsden.terra.mixin;

import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.RegrasDoNether;

import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * O DESPAWN DO JOGO FICA FORA DA FUGA (o Topo do Nether, etapa 4, 03/12/2026; o desvio medido na 1ª rodada do roteiro topo-nether-e4-panico:
 * dos 8 marcados a até 96 blocos em 12.000, só 1 seguia no mundo em 13.000, e o despawn da noite não tirou NENHUM). O {@code Mob.checkDespawn}
 * do jogo (l. 676-700) tira ao acaso, 1 em 800 por tique, o mob a mais de 32 blocos do jogador com o {@code noActionTime} acima de 600 (o
 * piglin escondido e parado chega lá em 30 s): à noite, sem o diretor repor, o bairro esvaziava em ~1 min, DENTRO da distância de
 * renderização. O dono: "fora da render distance, à noite, elas despawnam" (e dentro, não). Com o mob marcado num estado da fuga, no tipo do
 * ermo, o despawn do jogo não roda: quem tira é o {@code DespawnDaNoite} (fora do alcance de rastreio de todos). De dia, nada muda.
 */
@Mixin(Mob.class)
public abstract class NoiteSemDespawnAoAcasoMixin {
	@Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true)
	private void devilsden$naFugaQuemTiraEaNoite(CallbackInfo ci) {
		Mob mob = (Mob) (Object) this;
		if (RegrasDoNether.marcado(mob) && NoiteDoNether.estado(mob).daFuga() && RegrasDoNether.ativo(mob.level())) {
			ci.cancel();
		}
	}
}
