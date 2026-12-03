package com.devilsden.terra.mixin;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.terra.RegrasDoNether;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O PIGLIN SEMPRE HOSTIL E SEM TROCA (o Topo do Nether, etapa 2, 02/12/2026; o pedido do dono: "com ou sem armadura de ouro, mesmo com ouro
 * oferecido. Sem troca"; a especificação, seção 2). Quatro injeções no HEAD do {@code PiglinAi} (conferidas no 1.20.1), cada uma só com
 * {@link RegrasDoNether#ativo} (o tipo do ermo, ou a chave dos GameTests):
 * <ul>
 * <li>{@code isWearingGold} devolve false: o sensor do piglin sempre acha o jogador "sem ouro", e o piglin mira quem usa ouro;</li>
 * <li>{@code canAdmire} devolve false: dar o lingote na mão não faz nada (o {@code mobInteract} cai no PASS);</li>
 * <li>{@code wantsToPickup} devolve false com o lingote e os itens da tag {@code piglin_loved}: sem pegar o ouro do chão, o "admirar" (que
 * vem antes da luta) não acontece; a comida e as armas seguem como o jogo;</li>
 * <li>{@code getBarterResponseItems} devolve a lista vazia: a rede de segurança (a obsidiana da troca nunca sai).</li>
 * </ul>
 * O datapack não basta: o lingote e o ouro da armadura estão fixos no código, e valeria em todo mundo do save.
 */
@Mixin(PiglinAi.class)
public abstract class PiglinSemTrocaMixin {
	@Inject(method = "isWearingGold", at = @At("HEAD"), cancellable = true)
	private static void devilsden$ouroNaoProtege(LivingEntity entidade, CallbackInfoReturnable<Boolean> cir) {
		if (RegrasDoNether.ativo(entidade.level())) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "canAdmire", at = @At("HEAD"), cancellable = true)
	private static void devilsden$naoAdmira(Piglin piglin, ItemStack item, CallbackInfoReturnable<Boolean> cir) {
		if (RegrasDoNether.ativo(piglin.level())) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "wantsToPickup", at = @At("HEAD"), cancellable = true)
	private static void devilsden$naoPegaOuro(Piglin piglin, ItemStack item, CallbackInfoReturnable<Boolean> cir) {
		if (RegrasDoNether.ativo(piglin.level()) && (item.is(Items.GOLD_INGOT) || item.is(ItemTags.PIGLIN_LOVED))) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "getBarterResponseItems", at = @At("HEAD"), cancellable = true)
	private static void devilsden$semTroca(Piglin piglin, CallbackInfoReturnable<List<ItemStack>> cir) {
		if (RegrasDoNether.ativo(piglin.level())) {
			cir.setReturnValue(new ArrayList<>());
		}
	}
}
