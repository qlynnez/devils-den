package com.devilsden.atmosfera.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.devilsden.atmosfera.chuva.ChuvaAcida;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Quando chove, o jogo sorteia uma coluna por chunk a cada ~16 ticks e chama handlePrecipitation
 * no bloco mais alto dela (é assim que a chuva enche caldeirões). Aqui, a mesma gota corrói: a
 * plantação morre e a água comum vira contaminada (ChuvaAcida.noChao). Blocos que têm a própria
 * reação à chuva (o caldeirão) continuam com ela.
 */
@Mixin(Block.class)
public class ChuvaNoChaoMixin {
	@Inject(method = "handlePrecipitation", at = @At("HEAD"))
	private void devilsden$chuvaAcida(BlockState estado, Level level, BlockPos pos, Biome.Precipitation tipo, CallbackInfo ci) {
		if (tipo == Biome.Precipitation.RAIN && level instanceof ServerLevel servidor) {
			ChuvaAcida.noChao(servidor, estado, pos);
		}
	}
}
