package com.devilsden.criaturas.noite;

import com.devilsden.criaturas.DevilsDenCriaturas;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

/**
 * O TIPO DE DANO da criatura ({@code devilsden_criaturas:criatura}): o JSON em {@code data/devilsden_criaturas/damage_type/criatura.json}
 * (o molde do {@code mob_attack} do jogo) e a mensagem de morte no lang, PROPOSTA (o dono troca): "%1$s foi alcançado. Ela não morre: o fogo e
 * a luz a afastam." (o plano da Alpha, 2.1 "A noite como jogo", item 5). A V0 o criou; a V5 (a família V-adv) o usa nas conquistas.
 */
public final class DanoDaCriatura {
	public static final ResourceKey<DamageType> CHAVE = ResourceKey.create(Registries.DAMAGE_TYPE, DevilsDenCriaturas.id("criatura"));

	private DanoDaCriatura() {
	}
}
