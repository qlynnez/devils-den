package com.devilsden.criaturas.novas;

import static com.devilsden.criaturas.novas.comum.ParametrosDasNovas.*;

import java.util.List;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.novas.anjo.AnjoAdormecido;
import com.devilsden.criaturas.novas.comum.SonsDasNovas;
import com.devilsden.criaturas.novas.dragao.DragaoDeformado;
import com.devilsden.criaturas.novas.gargula.Gargula;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * O REGISTRO DAS CRIATURAS NOVAS (04/12/2026; o pedido do dono: "Pode fazer as três juntas, do jeito que você propôs"; a especificação
 * docs/design/estudos/topo-do-nether/08-criaturas-novas-especificacao.md, seções 1 e 8.1): os 3 tipos do mod, com os ids em português e sem
 * acento ({@code devilsden_criaturas:dragao_deformado}, {@code :gargula}, {@code :anjo_adormecido}), a categoria MONSTER, as caixas, o
 * rastreio e os atributos (o {@code defaultAttributes} do construtor registra o {@code FabricDefaultAttributeRegistry}: a correção B7), e os
 * sons provisórios ({@link SonsDasNovas}). Nenhum tem {@code SpawnPlacements} nem entrada nos biomas: só o diretor do Nether (o dragão), a
 * geração das Ruínas (as estátuas) e os comandos os põem. Chamado no {@code onInitialize} do mod.
 */
public final class RegistroDasNovas {
	public static final EntityType<DragaoDeformado> DRAGAO = FabricEntityTypeBuilder.<DragaoDeformado>createMob()
			.spawnGroup(MobCategory.MONSTER)
			.entityFactory(DragaoDeformado::new)
			.dimensions(EntityDimensions.fixed(DRAGAO_LARGURA, DRAGAO_ALTURA))
			.trackRangeChunks(DRAGAO_RASTREIO)
			.defaultAttributes(DragaoDeformado::criarAtributos)
			.build();
	public static final EntityType<Gargula> GARGULA = FabricEntityTypeBuilder.<Gargula>createMob()
			.spawnGroup(MobCategory.MONSTER)
			.entityFactory(Gargula::new)
			.dimensions(EntityDimensions.fixed(GARGULA_LARGURA, GARGULA_ALTURA))
			.trackRangeChunks(GARGULA_RASTREIO)
			.defaultAttributes(Gargula::criarAtributos)
			.build();
	public static final EntityType<AnjoAdormecido> ANJO = FabricEntityTypeBuilder.<AnjoAdormecido>createMob()
			.spawnGroup(MobCategory.MONSTER)
			.entityFactory(AnjoAdormecido::new)
			.dimensions(EntityDimensions.fixed(ANJO_LARGURA, ANJO_ALTURA))
			.trackRangeChunks(ANJO_RASTREIO)
			.defaultAttributes(AnjoAdormecido::criarAtributos)
			.trackedUpdateRate(ANJO_ATUALIZACAO)
			.build();

	/** Os ids (o caminho), na ordem: o dragão, a gárgula, o anjo. */
	public static final List<String> IDS = List.of("dragao_deformado", "gargula", "anjo_adormecido");

	private RegistroDasNovas() {
	}

	public static void registrar() {
		SonsDasNovas.registrar();
		Registry.register(BuiltInRegistries.ENTITY_TYPE, DevilsDenCriaturas.id(IDS.get(0)), DRAGAO);
		Registry.register(BuiltInRegistries.ENTITY_TYPE, DevilsDenCriaturas.id(IDS.get(1)), GARGULA);
		Registry.register(BuiltInRegistries.ENTITY_TYPE, DevilsDenCriaturas.id(IDS.get(2)), ANJO);
	}

	/** Os 3 tipos, na ordem dos {@link #IDS}. */
	public static List<EntityType<?>> tipos() {
		return List.of(DRAGAO, GARGULA, ANJO);
	}
}
