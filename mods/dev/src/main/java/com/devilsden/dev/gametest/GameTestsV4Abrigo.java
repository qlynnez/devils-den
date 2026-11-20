package com.devilsden.dev.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;

/**
 * Os GameTests da V4, pacote 2: o abrigo (a brecha no cômodo fechado, a tocha na brecha, a fogueira).
 * <p>
 * A classe nasceu vazia no conserto da R-A1 (a Alpha jogável, 20/11/2026), já no ponto de entrada fabric-gametest do fabric.mod.json do
 * dev, para nenhuma frente mexer nele: SÓ o pacote 2 da V4 escreve aqui (a família dev-gt-v4-abrigo); o pacote 1 (a caça) escreve na
 * GameTestsV4. Uma classe fora do fabric-gametest é ignorada EM SILÊNCIO (FabricGameTestHelper.java:129-134): por isso cada pacote em
 * paralelo tem a sua, já registrada. Cada teste é um método público com {@code @GameTest(template = EMPTY_STRUCTURE)} (ou uma estrutura
 * própria em data/devilsden_dev/gametest/structures/) que recebe o GameTestHelper e termina no succeed(). Rodam no trem, depois do build:
 * gradlew.bat :dev:runGametest (um mundo plano novo, no criativo).
 */
public class GameTestsV4Abrigo implements FabricGameTest {
}
