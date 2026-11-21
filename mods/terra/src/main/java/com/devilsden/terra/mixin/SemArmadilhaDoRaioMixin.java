package com.devilsden.terra.mixin;

import com.devilsden.terra.DevilsDenTerra;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.server.level.ServerLevel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Nenhum mob do jogo pelo RAIO (a revisão independente da Alpha, 21/11/2026; a decisão do dono sem-mobs-comuns; o plano da Alpha, 3.0
 * item 8). O 6º canal, que o {@link SemMobsComunsMixin} não cobria: na trovoada com chuva, o raio natural do {@code ServerLevel.tickChunk}
 * (1 em 100.000 por chunk por tique) põe um cavalo-esqueleto ARMADILHA quando o {@code doMobSpawning} está ligado e o sorteio da
 * dificuldade passa ({@code ServerLevel.java:444-458}: de 1,5% a 4% dos raios no Normal); com um jogador a 10 blocos, ele vira 4
 * esqueletos montados, de arco e capacete. No mundo Devils Den chove na Floresta Morta e no Leito Seco (a tag chuva_acida da Atmosfera), e
 * o {@code doMobSpawning} fica ligado (o diretor da noite precisa dele).
 * <p>
 * Aqui, só a leitura do {@code doMobSpawning} DESSE ponto (a única do {@code tickChunk}, {@code :448}) vira falsa quando o mundo é do Devils
 * Den: a armadilha não nasce, e o raio cai como o do jogo sem armadilha (ele só fica "visual" quando há armadilha, {@code :464}). Fora do
 * mundo Devils Den, nada muda. O {@code /summon} e o ovo do criativo continuam (recusá-los seria uma restrição que o dono não deu).
 */
@Mixin(ServerLevel.class)
public class SemArmadilhaDoRaioMixin {
	@ModifyExpressionValue(method = "tickChunk", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
	private boolean devilsden$semArmadilhaDoRaio(boolean original) {
		return original && !DevilsDenTerra.ehMundoDevilsDen((ServerLevel) (Object) this);
	}
}
