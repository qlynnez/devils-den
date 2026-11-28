package com.devilsden.criaturas.noite;

import com.devilsden.criaturas.DevilsDenCriaturas;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

/**
 * Os TIPOS DE DANO da criatura:
 * <ul>
 * <li>{@link #CHAVE}, {@code devilsden_criaturas:criatura}: o golpe. O JSON em {@code data/devilsden_criaturas/damage_type/criatura.json}
 * (o molde do {@code mob_attack} do jogo) e a mensagem de morte no lang, PROPOSTA (o dono troca): "%1$s foi alcançado. Ela não morre: o fogo e
 * a luz a afastam." (o plano da Alpha, 2.1 "A noite como jogo", item 5). A V0 o criou; a V5 (a família V-adv) o usa nas conquistas.</li>
 * <li>{@link #SUSTO}, {@code devilsden_criaturas:susto} (a J3, 26/11/2026; o pedido do dono de 22/11/2026, a D6 (a) do escopo): o susto que
 * mata no escuro ({@code goals/caca/MetaDoSusto}). O JSON em {@code damage_type/susto.json} (sem a escala da dificuldade: igual no Fácil, no
 * Normal, no Difícil e no Hardcore, a D7 (a); sem a exaustão) e as tags do jogo em {@code data/minecraft/tags/damage_type/}: a armadura, o
 * escudo, os efeitos (a Resistência), os encantamentos e o intervalo do golpe não o seguram ({@code bypasses_armor}, {@code _shield},
 * {@code _effects}, {@code _resistance}, {@code _enchantments}, {@code _cooldown}; o {@code LivingEntity.hurt} e o
 * {@code getDamageAfterArmorAbsorb}/{@code getDamageAfterMagicAbsorb} do 1.20.1). A criatura é a fonte: a morte conta como "ela o pegou" (a
 * graça). A mensagem: "%1$s morreu de medo no escuro." (en_us: "%1$s was scared to death in the dark."), o padrão do integrador.</li>
 * </ul>
 */
public final class DanoDaCriatura {
	public static final ResourceKey<DamageType> CHAVE = ResourceKey.create(Registries.DAMAGE_TYPE, DevilsDenCriaturas.id("criatura"));
	public static final ResourceKey<DamageType> SUSTO = ResourceKey.create(Registries.DAMAGE_TYPE, DevilsDenCriaturas.id("susto"));

	private DanoDaCriatura() {
	}
}
