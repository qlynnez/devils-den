package com.devilsden.dev.gametest;

import java.util.List;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.WorldPresetTags;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/**
 * A TELA SÓ COM O DEVILS DEN (a Q49 b do dono, 22/11/2026: "a tela deve mostrar só o mundo do Devils Den"; a frente J1, 28/11/2026, a
 * prova barata que a revisão independente pediu). A tela de criar mundo monta a lista dos tipos pelas tags world_preset normal e extended
 * (o WorldCreationUiState.updatePresetLists); as duas, gravadas pelo tags_da_tela() do lab/gera_terra.py, têm de dar só o minecraft:normal
 * (o Devils Den). O preset flat continua no registro: o servidor de GameTest o pede pelo nome (o Superplano dele). Pega também outro mod
 * que some um tipo às tags.
 */
public class GameTestsJ1 implements FabricGameTest {
	@GameTest(template = EMPTY_STRUCTURE)
	public void aTelaSoMostraODevilsDen(GameTestHelper ajudante) {
		Registry<WorldPreset> presets = ajudante.getLevel().registryAccess().registryOrThrow(Registries.WORLD_PRESET);
		for (TagKey<WorldPreset> tag : List.of(WorldPresetTags.NORMAL, WorldPresetTags.EXTENDED)) {
			List<String> tipos = presets.getTag(tag)
					.map(lista -> lista.stream().map(h -> h.unwrapKey().map(k -> k.location().toString()).orElse("?")).toList())
					.orElse(List.of());
			ajudante.assertTrue(tipos.equals(List.of("minecraft:normal")),
					"a tag " + tag.location() + " dá " + tipos + ": a tela mostraria outro tipo além do Devils Den");
		}
		ajudante.assertTrue(presets.containsKey(WorldPresets.NORMAL), "o preset normal (o Devils Den) sumiu do registro");
		ajudante.assertTrue(presets.containsKey(WorldPresets.FLAT), "o preset flat sumiu do registro: o servidor de GameTest o pede pelo nome");
		ajudante.succeed();
	}
}
