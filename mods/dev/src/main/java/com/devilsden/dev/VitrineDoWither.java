package com.devilsden.dev;

import java.util.List;
import java.util.UUID;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * A vitrine do wither para o {@code /dd tex vitrine}: VAZIA na base (03/12/2026). A frente tex-wither preenche o tipo, as variantes, o
 * {@code cumpre} (pela {@code AparenciaDoWither}) e o equipamento (a especificação 06, seção 1.4).
 */
final class VitrineDoWither implements ComandosTexturas.Vitrine {
	static final VitrineDoWither VITRINE = new VitrineDoWither();

	@Override
	public EntityType<? extends Mob> tipo() {
		return null;
	}

	@Override
	public int variantes() {
		return 0;
	}

	@Override
	public boolean cumpre(UUID u, int variante, List<String> tracos) {
		return true;
	}

	@Override
	public void equipar(Mob mob, int i) {
	}
}
