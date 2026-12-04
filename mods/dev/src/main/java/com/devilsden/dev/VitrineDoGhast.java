package com.devilsden.dev;

import java.util.List;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoGhast;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * A vitrine do ghast para o {@code /dd tex vitrine} (a retexturização, 03/12/2026; a especificação 06, seção 1.4). O ghast não segura nada:
 * sem equipamento. Os traços são os da {@link AparenciaDoGhast#cumpre} ({@code cheio}, {@code liso}, {@code pontas}, {@code tumores=N},
 * {@code ossos=N}, {@code grande}, {@code pequeno}) e mais um só da vitrine: {@code v=N} escolhe a variante N (de 0) no lugar da ordem da
 * fileira. O ghast tem 4,5 blocos de largura e a fileira do comando põe um a cada 1,5: por isso o roteiro {@code tex-ghast} chama a
 * vitrine com N = 1 e {@code v=N}, um ghast por chamada, 6 blocos entre eles.
 */
final class VitrineDoGhast implements ComandosTexturas.Vitrine {
	static final VitrineDoGhast VITRINE = new VitrineDoGhast();

	@Override
	public EntityType<? extends Mob> tipo() {
		return EntityType.GHAST;
	}

	@Override
	public int variantes() {
		return AparenciaDoGhast.TEXTURAS;
	}

	@Override
	public boolean cumpre(UUID u, int variante, List<String> tracos) {
		AparenciaDoGhast a = AparenciaDoGhast.de(u);
		int alvo = variante;
		for (String t : tracos) {
			if (t.startsWith("v=")) {
				alvo = Integer.parseInt(t.substring(2));
			}
		}
		if (a.textura() != alvo) {
			return false;
		}
		for (String t : tracos) {
			if (!t.startsWith("v=") && !a.cumpre(t)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void equipar(Mob mob, int i) {
	}
}
