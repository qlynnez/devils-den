package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoGhast;
import com.devilsden.criaturas.nether.aparencia.AparenciaDoHoglin;
import com.devilsden.criaturas.nether.aparencia.AparenciaDoPiglin;
import com.devilsden.criaturas.nether.aparencia.AparenciaDoWither;
import com.devilsden.criaturas.novas.aparencia.AparenciaDaGargula;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoAnjo;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoDragao;
import com.devilsden.criaturas.novas.comum.LuzQueAfasta;

import org.junit.jupiter.api.Test;

/**
 * NENHUM SAL REPETE (as criaturas novas, 04/12/2026; a especificação 08, 8.1): os {@code SAIS} das aparências do Nether e das 3 novas
 * (lidos por reflexão, o campo {@code SAIS} de cada classe) mais os sais soltos do mod: nenhum nome repete e nenhum {@code hashCode}
 * repete (a {@code VariacaoDoNether} mistura o {@code hashCode} do sal: dois sais com o mesmo hash dariam traços ligados entre si).
 */
class SaisDasNovasTest {
	static final List<Class<?>> APARENCIAS = List.of(AparenciaDoPiglin.class, AparenciaDoGhast.class, AparenciaDoHoglin.class,
			AparenciaDoWither.class, AparenciaDoDragao.class, AparenciaDaGargula.class, AparenciaDoAnjo.class);

	@Test
	void nenhumSalRepete() throws ReflectiveOperationException {
		List<String> todos = new ArrayList<>();
		for (Class<?> c : APARENCIAS) {
			Field f = c.getField("SAIS");
			for (Object o : (List<?>) f.get(null)) {
				todos.add((String) o);
			}
		}
		todos.add(LuzQueAfasta.SAL_DO_FREIO);
		Map<String, Integer> nomes = new HashMap<>();
		Map<Integer, String> hashes = new HashMap<>();
		for (String s : todos) {
			assertTrue(nomes.merge(s, 1, Integer::sum) == 1, "o sal repetido: " + s);
			String antes = hashes.putIfAbsent(s.hashCode(), s);
			assertTrue(antes == null || antes.equals(s), "o hashCode repetido: " + s + " e " + antes);
		}
		assertTrue(todos.size() > 20, "os sais do Nether foram lidos: " + todos.size());
	}
}
