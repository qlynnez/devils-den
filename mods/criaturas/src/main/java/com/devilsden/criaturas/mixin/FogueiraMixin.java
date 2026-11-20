package com.devilsden.criaturas.mixin;

import com.devilsden.criaturas.goals.abrigo.Fogueiras;
import com.devilsden.criaturas.goals.abrigo.LenhaDaFogueira;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A FOGUEIRA QUE QUEIMA LENHA (a V4, pacote 2; a família V-f): a lenha na entidade de bloco da fogueira do jogo (a comum e a das almas), o
 * gasto no tique da fogueira acesa ({@code CampfireBlockEntity.cookTick}, que só roda acesa e no servidor, {@code CampfireBlock.java:302-310})
 * e a lenha no NBT da fogueira (sai e volta com o chunk). A lógica é a de {@link Fogueiras}.
 */
@Mixin(CampfireBlockEntity.class)
public abstract class FogueiraMixin implements LenhaDaFogueira {
	@Unique
	private int devilsden$lenha = LenhaDaFogueira.NOVA;

	@Override
	public int devilsden$lenha() {
		return this.devilsden$lenha;
	}

	@Override
	public void devilsden$definirLenha(int tiques) {
		this.devilsden$lenha = tiques;
	}

	@Inject(method = "cookTick", at = @At("HEAD"))
	private static void devilsden$queimar(Level level, BlockPos pos, BlockState estado, CampfireBlockEntity fogueira, CallbackInfo ci) {
		Fogueiras.queimar(level, pos, estado, fogueira);
	}

	@Inject(method = "load", at = @At("TAIL"))
	private void devilsden$lerLenha(CompoundTag tag, CallbackInfo ci) {
		if (tag.contains(LenhaDaFogueira.CHAVE)) {
			this.devilsden$lenha = tag.getInt(LenhaDaFogueira.CHAVE);
		}
	}

	@Inject(method = "saveAdditional", at = @At("TAIL"))
	private void devilsden$gravarLenha(CompoundTag tag, CallbackInfo ci) {
		tag.putInt(LenhaDaFogueira.CHAVE, this.devilsden$lenha);
	}
}
