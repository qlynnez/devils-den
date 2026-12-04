package com.devilsden.criaturas.novas.comum;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.criaturas.DevilsDenCriaturas;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/**
 * OS SONS PROVISÓRIOS DAS CRIATURAS NOVAS (04/12/2026; a especificação 08, seção 1). Os ids nossos ({@code devilsden_criaturas:dragao.mordida}
 * ...) apontam, no {@code sounds.json}, para eventos do jogo por referência ({@code "type": "event"}), sem arquivo novo: a lista é o
 * {@code lab/criaturas/sons_das_novas.json}, que o {@code lab/sons_da_criatura.py} junta ao {@code sounds.json}. Quando o dono gerar os sons
 * de verdade no ElevenLabs (depois do 07-sons atualizado), troca-se só o json: nenhuma linha daqui muda. O {@code SonsDaCriaturaTest} confere
 * que os três (este, o json do lab e o {@code sounds.json}) têm os mesmos eventos.
 */
public final class SonsDasNovas {
	/** Os eventos, na ordem do json do lab. */
	public static final List<String> EVENTOS = List.of("dragao.ambiente", "dragao.asa", "dragao.mergulho", "dragao.mordida", "dragao.dor",
			"dragao.morte", "gargula.acordar", "gargula.asa", "gargula.golpe", "gargula.dor", "gargula.morte", "gargula.petrificar", "anjo.passo",
			"anjo.golpe", "anjo.dor", "anjo.morte");
	private static final Map<String, SoundEvent> SONS = new LinkedHashMap<>();

	private SonsDasNovas() {
	}

	/** Registra os eventos (o {@code onInitialize}, nos dois lados). */
	public static void registrar() {
		if (!SONS.isEmpty()) {
			return;
		}
		for (String nome : EVENTOS) {
			SoundEvent e = SoundEvent.createVariableRangeEvent(DevilsDenCriaturas.id(nome));
			SONS.put(nome, Registry.register(BuiltInRegistries.SOUND_EVENT, DevilsDenCriaturas.id(nome), e));
		}
	}

	/** O evento pelo nome ({@code "dragao.mordida"}...). */
	public static SoundEvent som(String nome) {
		SoundEvent e = SONS.get(nome);
		if (e == null) {
			throw new IllegalArgumentException("som das novas desconhecido ou ainda não registrado: " + nome);
		}
		return e;
	}
}
