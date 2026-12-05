package com.devilsden.terra;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * AS REGRAS DOS MOBS DO NETHER (o Topo do Nether, etapa 2, 02/12/2026; a especificação em
 * docs/design/estudos/topo-do-nether/02-etapa2-especificacao.md, seções 2 e 8). O que é comum aos mods: a chave "estas regras valem neste
 * mundo" ({@link #ativo}), a tag de entidade {@code #devilsden_terra:do_nether} (os 4 do Nether: o piglin, o hoglin, o wither skeleton e o
 * ghast) e a marca {@link #MARCA} que o DiretorDoNether (as Ruínas) põe em todo mob que ele cria.
 * <p>
 * Só valem no tipo {@code devilsden_terra:ermo} (os mundos criados desde a etapa 1): nos saves da 0.2.4 (o tipo minecraft:overworld) o
 * piglin viraria zumbi em 15 s, e lá nada muda. {@link #forcarNosTestes} é a chave dos GameTests (o mundo plano deles não é do tipo do
 * ermo); só o mod dev a liga, e cada teste a desliga no fim.
 */
public final class RegrasDoNether {
	/** A tag dos 4 mobs do Nether (data/devilsden_terra/tags/entity_types/do_nether.json). O ouvido dos pesadelos a ignora. */
	public static final TagKey<EntityType<?>> DO_NETHER = TagKey.create(Registries.ENTITY_TYPE, DevilsDenTerra.id("do_nether"));
	/** A marca (a tag de comando, {@code Entity.addTag}) de todo mob posto pelo DiretorDoNether: a contagem e a etapa 4 leem por ela. */
	public static final String MARCA = "devilsden_nether";
	/**
	 * A tag dos pesadelos (data/devilsden_terra/tags/entity_types/pesadelos.json: a criatura do mod criaturas, opcional). A etapa 4 (a noite):
	 * o mob do Nether não revida quem está nela, e foge dela.
	 */
	public static final TagKey<EntityType<?>> PESADELOS = TagKey.create(Registries.ENTITY_TYPE, DevilsDenTerra.id("pesadelos"));

	/**
	 * A tag das criaturas novas (data/devilsden_terra/tags/entity_types/criaturas_novas.json, opcional: o dragão deformado, a gárgula e o anjo
	 * adormecido do mod criaturas, 04/12/2026; a especificação 08, seção 5). O ouvido dos pesadelos a ignora, como a {@link #DO_NETHER}.
	 */
	public static final TagKey<EntityType<?>> CRIATURAS_NOVAS = TagKey.create(Registries.ENTITY_TYPE, DevilsDenTerra.id("criaturas_novas"));

	/** A chave dos GameTests (o mod dev): liga as regras num mundo que não é do tipo do ermo. */
	public static volatile boolean forcarNosTestes;

	private RegrasDoNether() {
	}

	/** As regras dos mobs do Nether valem neste nível? (o tipo do ermo, ou a chave dos GameTests) */
	public static boolean ativo(Level level) {
		return forcarNosTestes || DevilsDenTerra.ehTipoDoErmo(level);
	}

	/** A entidade é um pesadelo (pela tag)? */
	public static boolean pesadelo(Entity entidade) {
		return entidade != null && entidade.getType().is(PESADELOS);
	}

	/** A entidade é um mob marcado pelo diretor do Nether? */
	public static boolean marcado(Entity entidade) {
		return entidade != null && entidade.getTags().contains(MARCA);
	}

	/** A entidade é um dos 4 do Nether (pela tag)? */
	public static boolean doNether(Entity entidade) {
		return entidade != null && entidade.getType().is(DO_NETHER);
	}

	/** A entidade é uma das criaturas novas (pela tag)? */
	public static boolean criaturaNova(Entity entidade) {
		return entidade != null && entidade.getType().is(CRIATURAS_NOVAS);
	}
}
