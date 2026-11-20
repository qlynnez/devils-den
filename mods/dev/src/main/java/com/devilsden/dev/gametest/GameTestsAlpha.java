package com.devilsden.dev.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * A FUMAÇA do GameTest (a Alpha jogável, a R-A1, 19/11/2026): o servidor de teste sobe com os nossos mods, e o dos gráficos (só cliente)
 * não carrega nele. Sem nenhum teste registrado, o servidor de teste nem sobe ("No test batches were given!", GameTestServer.java:72-73) e a
 * execução sai com erro (o MainMixin do Fabric): esta classe deixa a execução gametest verde desde o casco, antes dos testes das frentes.
 * Do integrador; cada frente escreve só na sua classe (GameTestsV0, V4, V5, L1, L2, L3).
 */
public class GameTestsAlpha implements FabricGameTest {
	/** Os nossos mods que rodam no servidor (o dos gráficos é só do cliente). */
	static final String[] NO_SERVIDOR = {"devilsden_nucleo", "devilsden_terra", "devilsden_atmosfera", "devilsden_ruinas", "devilsden_carros",
			"devilsden_decoracao", "devilsden_criaturas", "devilsden_dev"};

	@GameTest(template = EMPTY_STRUCTURE)
	public void osModsCarregamNoServidor(GameTestHelper ajudante) {
		FabricLoader carregador = FabricLoader.getInstance();
		for (String mod : NO_SERVIDOR) {
			ajudante.assertTrue(carregador.isModLoaded(mod), mod + " não carregou no servidor de teste");
		}
		ajudante.assertFalse(carregador.isModLoaded("devilsden_graficos"), "devilsden_graficos é só do cliente e carregou no servidor");
		ajudante.succeed();
	}
}
