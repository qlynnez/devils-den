package com.devilsden.nucleo.som;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * O MATERIAL NO ESTADO (a S0, o pacote 2, 20/11/2026): um material por valor da propriedade, de 0 ao máximo, e nada a mais nem a menos. O
 * SoundType de cada valor (o {@code SonsDosMateriais.tipo}) não se testa aqui: o teste de lógica pura não carrega o jogo (o SoundType pede o
 * Bootstrap); quem confere o Java das tabelas é o lab/test_materiais_da_decoracao.py, e o som no jogo, a rodada.
 */
class SomDoEstadoTest {
	@Test
	void umMaterialPorValorDeZeroAoMaximo() {
		IntegerProperty forma = IntegerProperty.create("forma", 0, 2);
		SomDoEstado som = SomDoEstado.de(forma, Material.ACO_PESADO, Material.GRADE, Material.ENTULHO);
		assertEquals(List.of(Material.ACO_PESADO, Material.GRADE, Material.ENTULHO), som.materiais());
		assertEquals(forma, som.propriedade());
	}

	@Test
	void recusaAListaQueNaoCobreOsValores() {
		IntegerProperty material = IntegerProperty.create("material", 0, 2);
		assertThrows(IllegalArgumentException.class, () -> SomDoEstado.de(material, Material.CHAPA, Material.MADEIRA));
		assertThrows(IllegalArgumentException.class, () -> SomDoEstado.de(material, Material.CHAPA, Material.MADEIRA, Material.PLASTICO,
				Material.PAPEL));
		assertThrows(IllegalArgumentException.class, () -> SomDoEstado.de(material, Material.CHAPA, null, Material.PLASTICO));
		// a propriedade que não começa no 0 não serve (o índice é o valor)
		assertThrows(IllegalArgumentException.class, () -> SomDoEstado.de(IntegerProperty.create("nivel", 1, 3), Material.CHAPA,
				Material.MADEIRA, Material.PLASTICO));
	}

	@Test
	void aListaNaoMudaDepois() {
		Material[] lista = {Material.MADEIRA, Material.PLASTICO};
		SomDoEstado som = SomDoEstado.de(IntegerProperty.create("material", 0, 1), lista);
		lista[0] = Material.VIDRO;
		assertEquals(Material.MADEIRA, som.materiais().get(0));
	}
}
