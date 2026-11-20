package com.devilsden.dev.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;

/**
 * Os GameTests da V0: o tronco da criatura (o não morre, a noite, o sono, o jogador em sobrevivência).
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já no ponto de entrada fabric-gametest do fabric.mod.json do dev, para
 * nenhuma frente mexer nele: SÓ a V0 escreve aqui (a família dev-gt-v0). Cada teste é um método público com
 * {@code @GameTest(template = EMPTY_STRUCTURE)} (ou uma estrutura própria em data/devilsden_dev/gametest/structures/) que recebe o
 * GameTestHelper e termina no succeed(). Rodam no trem, depois do build: gradlew.bat :dev:runGametest (um mundo plano novo, no criativo).
 */
public class GameTestsV0 implements FabricGameTest {
}
