package com.devilsden.dev.gametest;

import java.util.List;

import com.mojang.brigadier.tree.CommandNode;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * A FUMAÇA do GameTest (a Alpha jogável, a R-A1, 19/11/2026): o servidor de teste sobe com os nossos mods, o dos gráficos (só cliente) não
 * carrega nele, e as raízes da Alpha estão no /dd. Sem nenhum teste registrado, o servidor de teste nem sobe ("No test batches were
 * given!", GameTestServer.java:72-73) e a execução sai com erro (o MainMixin do Fabric): esta classe deixa a execução gametest verde desde
 * o casco, antes dos testes das frentes. Do integrador; cada frente (cada pacote em paralelo) escreve só na sua classe: GameTestsV0,
 * GameTestsV4 (o pacote 1, a caça), GameTestsV4Abrigo (o pacote 2, o abrigo), GameTestsV5, GameTestsL1, GameTestsL2 e GameTestsL3. A classe
 * que não está no fabric-gametest do fabric.mod.json do dev é ignorada em silêncio (FabricGameTestHelper.java:129-134).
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

	/** As raízes da Alpha (o RaizesDaAlpha) estão no /dd do servidor, cada uma com o executes que lista; o /dd loot da M3d segue lá. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void asRaizesDoDdExistem(GameTestHelper ajudante) {
		CommandNode<CommandSourceStack> dd = ajudante.getLevel().getServer().getCommands().getDispatcher().getRoot().getChild("dd");
		ajudante.assertTrue(dd != null, "não há o /dd no servidor de teste");
		for (String raiz : List.of("criatura", "loot", "som", "graficos")) {
			CommandNode<CommandSourceStack> no = dd.getChild(raiz);
			ajudante.assertTrue(no != null && no.getCommand() != null, "/dd " + raiz + " sem a raiz que lista os subcomandos");
		}
		ajudante.assertTrue(dd.getChild("loot").getChild("categoria") != null, "/dd loot CATEGORIA VEZES NOME (a M3d) sumiu");
		ajudante.succeed();
	}
}
