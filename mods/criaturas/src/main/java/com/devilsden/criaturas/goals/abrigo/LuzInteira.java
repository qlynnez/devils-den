package com.devilsden.criaturas.goals.abrigo;

import java.util.Set;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.phys.Vec3;

/**
 * A LUZ VOLTA INTEIRA? (a D4 da J4, 26/11/2026: "a tocha acesa arrancada vira graveto, com 3 s de perdão"): a condição de loot
 * {@code devilsden_criaturas:luz_inteira}, verdadeira quando a luz arrancada não tem relógio (a posta antes desta versão, a do
 * {@code setBlock}) ou foi posta há menos de {@link LuzesQueApagam#PERDAO} tiques (o clique errado). As tabelas de loot da tocha, da tocha
 * das almas, da lanterna, da lanterna das almas e da abóbora acesa ({@code data/minecraft/loot_tables/blocks/}) dão a luz inteira com ela e
 * o graveto (e o resto: as pepitas da lanterna, a abóbora entalhada) sem ela. Sem isso, o "pega e põe" recomeça o relógio, e a luz nunca
 * acaba (na sessão do dono, 19 postas e 15 pegas de volta).
 * <p>
 * O loot roda depois de o bloco sair e DEPOIS do {@code PlayerBlockBreakEvents.AFTER} da Fabric (que dispara no {@code Block.destroy},
 * antes do {@code playerDestroy}): por isso nada tira o relógio ao quebrar; ele sai no próximo pulso, e a condição ainda o lê.
 */
public final class LuzInteira implements LootItemCondition {
	public static final ResourceLocation ID = DevilsDenCriaturas.id("luz_inteira");
	static final LuzInteira INSTANCIA = new LuzInteira();
	public static final LootItemConditionType TIPO = new LootItemConditionType(new Serializador());

	private LuzInteira() {
	}

	@Override
	public LootItemConditionType getType() {
		return TIPO;
	}

	@Override
	public Set<LootContextParam<?>> getReferencedContextParams() {
		return Set.of(LootContextParams.ORIGIN);
	}

	@Override
	public boolean test(LootContext contexto) {
		Vec3 origem = contexto.getParamOrNull(LootContextParams.ORIGIN);
		return origem == null || LuzesQueApagam.inteira(contexto.getLevel(), BlockPos.containing(origem));
	}

	/** O JSON da condição não tem campo nenhum. */
	static final class Serializador implements net.minecraft.world.level.storage.loot.Serializer<LuzInteira> {
		@Override
		public void serialize(JsonObject json, LuzInteira condicao, JsonSerializationContext contexto) {
		}

		@Override
		public LuzInteira deserialize(JsonObject json, JsonDeserializationContext contexto) {
			return INSTANCIA;
		}
	}
}
