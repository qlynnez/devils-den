package com.devilsden.dev.gametest;

import com.devilsden.criaturas.novas.RegistroDasNovas;
import com.devilsden.criaturas.novas.comum.ParametrosDasNovas;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Mob;

/**
 * OS GAMETESTS DO dragão deformado (as criaturas novas, 04/12/2026; a especificação 08, seção 9.2). A base escreve só o 1º (o tipo registrado,
 * com a vida da tabela da seção 1); a frente {@code novo-dragao} acrescenta os do comportamento, cada um num lote só dele.
 */
public class GameTestsDragao implements FabricGameTest {
	@GameTest(template = EMPTY_STRUCTURE, batch = "dragao_tipo")
	public void oTipoRegistrado(GameTestHelper ajudante) {
		Mob m = RegistroDasNovas.DRAGAO.create(ajudante.getLevel());
		ajudante.assertTrue(m != null, "não criou");
		ajudante.assertTrue(Math.abs(m.getMaxHealth() - ParametrosDasNovas.DRAGAO_VIDA) < 1e-6, "a vida: " + m.getMaxHealth());
		ajudante.succeed();
	}
}
