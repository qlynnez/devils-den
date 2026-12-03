package com.devilsden.criaturas.lampiao;

import java.util.Set;

import com.devilsden.criaturas.goals.abrigo.LuzesQueApagam;
import com.devilsden.criaturas.goals.abrigo.RelogiosDoChunk;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

/**
 * O TEMPO VOLTA AO ITEM (o Topo do Nether, etapa 3, 02/12/2026): a função de loot {@code devilsden_criaturas:tempo_do_lampiao} da tabela
 * {@code blocks/lampiao}. Se a pilha é o lampião e há relógio no lugar quebrado, o tempo já aceso ({@code DURACAO − resto}) vai à etiqueta;
 * sem relógio (o do {@code setBlock}), a pilha sai sem etiqueta (cheia). Vale por qualquer caminho de quebra (o jogador, o apoio que cai, o
 * pistão, a explosão): o loot roda com o relógio ainda no anexo, que só sai no próximo pulso (a lição da J4, a {@code LuzInteira}).
 */
public final class TempoDoLampiaoNoLoot extends LootItemConditionalFunction {
	TempoDoLampiaoNoLoot(LootItemCondition[] condicoes) {
		super(condicoes);
	}

	@Override
	public LootItemFunctionType getType() {
		return Lampiao.TEMPO_NO_LOOT;
	}

	@Override
	public Set<LootContextParam<?>> getReferencedContextParams() {
		return Set.of(LootContextParams.ORIGIN);
	}

	@Override
	protected ItemStack run(ItemStack pilha, LootContext contexto) {
		Vec3 origem = contexto.getParamOrNull(LootContextParams.ORIGIN);
		if (origem == null || !pilha.is(Lampiao.ITEM)) {
			return pilha;
		}
		RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(contexto.getLevel(), BlockPos.containing(origem));
		if (r != null) {
			TempoDoLampiao.gravar(pilha, TempoDoLampiao.tempoDoResto(r.resto()));
		}
		return pilha;
	}

	/** O JSON da função: só as condições (do molde do jogo). */
	static final class Serializador extends LootItemConditionalFunction.Serializer<TempoDoLampiaoNoLoot> {
		@Override
		public TempoDoLampiaoNoLoot deserialize(JsonObject json, JsonDeserializationContext contexto, LootItemCondition[] condicoes) {
			return new TempoDoLampiaoNoLoot(condicoes);
		}
	}
}
