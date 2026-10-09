package com.devilsden.carros;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * AS FAMÍLIAS DE AVIÃO registradas (M4A2a, 08/10/2026). Cada parte do M4A2 escreve só no bloco de âncora dela, uma linha por família
 * (o plano do M4A2, 8.2: as partes b, c e d correm em paralelo e não brigam no merge). A ordem não importa (o id é a chave).
 */
public final class FamiliasDeAviao {
	private static final List<FamiliaDeAviao> TODAS = new ArrayList<>();

	static {
		// --- M4A2a: a fatia vertical (o corredor único, o A320 de referência) ---
		TODAS.add(FamiliaJatoMedio.criar());
		// --- M4A2b: o intermunicipal ---
		TODAS.add(FamiliasIntermunicipais.tecoTeco());
		TODAS.add(FamiliasIntermunicipais.bimotor());
		TODAS.add(FamiliasIntermunicipais.turboeliceRegional());
		// --- M4A2c: o nacional ---
		TODAS.add(FamiliaJatoRegional.criar());
		// --- M4A2d: o internacional ---
		TODAS.add(FamiliasInternacionais.jatoLargo());
	}

	private FamiliasDeAviao() {
	}

	public static List<FamiliaDeAviao> todas() {
		return Collections.unmodifiableList(TODAS);
	}

	/** A família pelo id ("jato_medio"), ou null. */
	public static FamiliaDeAviao porId(String id) {
		for (FamiliaDeAviao f : TODAS) {
			if (f.id().equals(id)) {
				return f;
			}
		}
		return null;
	}
}
