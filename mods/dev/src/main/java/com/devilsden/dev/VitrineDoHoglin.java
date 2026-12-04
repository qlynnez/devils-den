package com.devilsden.dev;

import java.util.List;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoHoglin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.hoglin.Hoglin;

/**
 * A vitrine do hoglin para o {@code /dd tex vitrine} (a retexturização, 03/12/2026; a especificação 06, seção 1.4). O hoglin não segura
 * nada: o {@code equipado} só o deixa imune à conversão em zoglin (com a IA, fora do mundo do ermo, ele tremeria e viraria zoglin, que
 * fica com o desenho do jogo).
 */
final class VitrineDoHoglin implements ComandosTexturas.Vitrine {
	static final VitrineDoHoglin VITRINE = new VitrineDoHoglin();

	@Override
	public EntityType<? extends Mob> tipo() {
		return EntityType.HOGLIN;
	}

	@Override
	public int variantes() {
		return AparenciaDoHoglin.TEXTURAS;
	}

	@Override
	public boolean cumpre(UUID u, int variante, List<String> tracos) {
		AparenciaDoHoglin a = AparenciaDoHoglin.de(u);
		if (a.textura() != variante) {
			return false;
		}
		for (String t : tracos) {
			if (!a.cumpre(t)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void equipar(Mob mob, int i) {
		if (mob instanceof Hoglin h) {
			h.setImmuneToZombification(true);
		}
	}
}
