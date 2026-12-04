package com.devilsden.criaturas.client.nether;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

import org.jetbrains.annotations.Nullable;

/**
 * A APARÊNCIA FORÇADA, só para as fotos (a retexturização, 03/12/2026): o {@code /ddc tex} do mod dev liga e desliga. Vazia, não faz nada (o
 * jogo de verdade nunca a toca). Por tipo: a variante (a textura), a expressão (qualquer palavra: {@code calmo}, {@code agressivo},
 * {@code panico}, e as das frentes, como o {@code atirando} do ghast) e uma textura trocada (a 2x da prancha {@code tex-comparar-escala}).
 */
public final class AparenciaForcada {
	private static final Map<EntityType<?>, Integer> VARIANTE = new HashMap<>();
	private static final Map<EntityType<?>, String> EXPRESSAO = new HashMap<>();
	private static final Map<EntityType<?>, ResourceLocation> TEXTURA = new HashMap<>();

	private AparenciaForcada() {
	}

	public static void variante(EntityType<?> tipo, @Nullable Integer v, @Nullable ResourceLocation textura) {
		if (v == null) {
			VARIANTE.remove(tipo);
			TEXTURA.remove(tipo);
		} else {
			VARIANTE.put(tipo, v);
			if (textura == null) {
				TEXTURA.remove(tipo);
			} else {
				TEXTURA.put(tipo, textura);
			}
		}
	}

	public static void expressao(EntityType<?> tipo, @Nullable String e) {
		if (e == null) {
			EXPRESSAO.remove(tipo);
		} else {
			EXPRESSAO.put(tipo, e);
		}
	}

	@Nullable
	public static Integer variante(EntityType<?> tipo) {
		return VARIANTE.get(tipo);
	}

	@Nullable
	public static String expressao(EntityType<?> tipo) {
		return EXPRESSAO.get(tipo);
	}

	@Nullable
	public static ResourceLocation textura(EntityType<?> tipo) {
		return TEXTURA.get(tipo);
	}

	public static void limpar() {
		VARIANTE.clear();
		EXPRESSAO.clear();
		TEXTURA.clear();
	}

	public static String descrever() {
		return "variantes " + VARIANTE + ", expressões " + EXPRESSAO + ", texturas " + TEXTURA;
	}
}
