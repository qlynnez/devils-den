package com.devilsden.criaturas.client.nether;

import com.devilsden.criaturas.DevilsDenCriaturas;

import net.minecraft.resources.ResourceLocation;

/** As texturas NOSSAS dos mobs do Nether: {@code devilsden_criaturas:textures/entity/nether/<criatura>/<criatura>_NN.png} (NN de 01). */
public final class TexturasDoNether {
	private TexturasDoNether() {
	}

	/** A textura da variante {@code i} (de 0). */
	public static ResourceLocation textura(String criatura, int i) {
		return textura(criatura, i, "");
	}

	/** A textura da variante {@code i} com um sufixo ({@code "_atirando"}, para o ghast). */
	public static ResourceLocation textura(String criatura, int i, String sufixo) {
		return new ResourceLocation(DevilsDenCriaturas.MOD_ID,
				String.format(java.util.Locale.ROOT, "textures/entity/nether/%s/%s_%02d%s.png", criatura, criatura, i + 1, sufixo));
	}
}
