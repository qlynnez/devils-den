package com.devilsden.dev.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;

/**
 * Os GameTests da L1: o loot nos móveis (o abrir e o fechar de cada tamanho).
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já no ponto de entrada fabric-gametest do fabric.mod.json do dev, para
 * nenhuma frente mexer nele: SÓ a L1 escreve aqui (a família dev-gt-l1). Cada teste é um método público com
 * {@code @GameTest(template = EMPTY_STRUCTURE)} (ou uma estrutura própria em data/devilsden_dev/gametest/structures/) que recebe o
 * GameTestHelper e termina no succeed(). Rodam no trem, depois do build: gradlew.bat :dev:runGametest (um mundo plano novo, no criativo).
 */
public class GameTestsL1 implements FabricGameTest {
}
