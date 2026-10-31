package com.devilsden.decoracao;

import java.util.EnumMap;
import java.util.Map;

import com.devilsden.decoracao.bloco.BlocoGuardado;
import com.devilsden.decoracao.bloco.BlocoGuardadoComVariante;
import com.devilsden.decoracao.bloco.BlocoMovel;
import com.devilsden.decoracao.bloco.BlocoMovelComVariante;
import com.devilsden.decoracao.bloco.BlocoMovelDuplo;
import com.devilsden.decoracao.bloco.BlocoMovelDuploComVariante;
import com.devilsden.decoracao.bloco.GuardadoBlockEntity;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * O registro dos móveis da decoração (a 1ª e a 2ª leva, 15/10/2026; a 3ª, 16/10/2026: os guardados com o inventário, BlocoGuardado): um bloco por Mobilia (com o item, para o dono pôr à mão no criativo) e a aba
 * própria do criativo ("Devils Den: Decoração"). Os de madeira soam como madeira e pedem machado; os outros, como metal, e pedem picareta
 * (as tags saem do lab/gera_decoracao.py). Nenhum pega fogo (sem fogo no mundo).
 */
public final class BlocosDaDecoracao {
	private static final Map<Mobilia, BlocoMovel> BLOCOS = new EnumMap<>(Mobilia.class);

	static {
		for (Mobilia m : Mobilia.values()) {
			boolean madeira = m.madeira();
			BlockBehaviour.Properties p = BlockBehaviour.Properties.of().mapColor(madeira ? MapColor.WOOD : MapColor.METAL)
					.strength(madeira ? 1.5F : 2.0F, 3.0F).sound(madeira ? SoundType.WOOD : SoundType.METAL).noOcclusion();
			// a parte 2 (17/10/2026): o móvel com variantes desenhadas (a mesa, a cadeira giratória, o balcão, a mesa de bar)
			// a base 6 (a 2A, 31/10/2026): a variante também no de dois blocos (o raio-x) e no guardado (os que pedirem, nas frentes seguintes)
			BlocoMovel b = m.duplo() ? (m.variantes() > 1 ? new BlocoMovelDuploComVariante(m, p) : new BlocoMovelDuplo(m, p))
					: m.guardado() ? (m.variantes() > 1 ? new BlocoGuardadoComVariante(m, p) : new BlocoGuardado(m, p))
					: m.variantes() > 1 ? new BlocoMovelComVariante(m, p) : new BlocoMovel(m, p);
			ResourceLocation id = DevilsDenDecoracao.id(m.id());
			Registry.register(BuiltInRegistries.BLOCK, id, b);
			Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(b, new Item.Properties()));
			BLOCOS.put(m, b);
		}
	}

	/** O inventário dos guardados (a 3ª leva, 16/10/2026): um tipo só para todos os móveis guardados. */
	public static final BlockEntityType<GuardadoBlockEntity> TIPO_GUARDADO = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
			DevilsDenDecoracao.id("guardado"), BlockEntityType.Builder.of(GuardadoBlockEntity::new, java.util.Arrays.stream(Mobilia.values())
					.filter(Mobilia::guardado).map(BLOCOS::get).toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

	public static final CreativeModeTab ABA = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, DevilsDenDecoracao.id("decoracao"),
			FabricItemGroup.builder().title(Component.translatable("itemGroup." + DevilsDenDecoracao.MOD_ID))
					.icon(() -> new ItemStack(BLOCOS.get(Mobilia.CARRINHO_DE_COMPRAS)))
					.displayItems((parametros, saida) -> {
						for (Mobilia m : Mobilia.values()) {
							saida.accept(new ItemStack(BLOCOS.get(m)));
						}
					}).build());

	private BlocosDaDecoracao() {
	}

	/** O bloco do móvel. */
	public static BlocoMovel bloco(Mobilia m) {
		return BLOCOS.get(m);
	}

	/** Todos os blocos (o cliente põe no recorte). */
	public static Iterable<BlocoMovel> todos() {
		return BLOCOS.values();
	}

	/** Chamado no início do mod: carrega a classe (os registros e a aba). */
	public static void iniciar() {
		DevilsDenDecoracao.LOGGER.info("[{}] {} móveis registrados", DevilsDenDecoracao.MOD_ID, BLOCOS.size());
	}
}
