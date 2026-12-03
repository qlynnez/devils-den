package com.devilsden.terra.mixin;

import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.RegrasDoNether;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * O DESPAWN DO JOGO AO ACASO FICA FORA DA FUGA (o Topo do Nether, etapa 4, 03/12/2026; o desvio medido na 1ª rodada do roteiro
 * topo-nether-e4-panico: dos 8 marcados a até 96 blocos em 12.000, só 1 seguia no mundo em 13.000, e o despawn da noite não tirou NENHUM). O
 * {@code Mob.checkDespawn} do jogo (l. 676-700) tira ao acaso, 1 em 800 por tique (l. 691), o mob a mais de 32 blocos do jogador com o
 * {@code noActionTime} acima de 600 (o piglin escondido e parado chega lá em 30 s): à noite, sem o diretor repor, o bairro esvaziava em ~1 min,
 * DENTRO da distância de renderização. O dono: "fora da render distance, à noite, elas despawnam" (e dentro, não).
 * <p>
 * Só o SORTEIO muda (a revisão de 03/12/2026: antes, o método inteiro era cancelado no HEAD, e com ele o descarte do Pacífico, l. 677-678, e o
 * dos 128 blocos, l. 685-687): com o mob marcado num estado da fuga, no tipo do ermo, o {@code this.random.nextInt(800)} (o único
 * {@code nextInt} do método) devolve 1, e o "== 0" nunca acontece. O Pacífico e os 128 ficam como no jogo; quem tira o resto é o
 * {@code DespawnDaNoite} (fora do alcance de rastreio de todos). De dia, nada muda.
 */
@Mixin(Mob.class)
public abstract class NoiteSemDespawnAoAcasoMixin {
	@Redirect(method = "checkDespawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
	private int devilsden$naFugaSemSorteio(RandomSource random, int ate) {
		Mob mob = (Mob) (Object) this;
		if (RegrasDoNether.marcado(mob) && NoiteDoNether.estado(mob).daFuga() && RegrasDoNether.ativo(mob.level())) {
			return 1;
		}
		return random.nextInt(ate);
	}
}
