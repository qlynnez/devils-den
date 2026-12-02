package com.devilsden.ruinas.nether;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.devilsden.ruinas.nether.PopulacaoDoNether.Bioma;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import org.junit.jupiter.api.Test;

/**
 * AS ZONAS DOS MOBS DO NETHER, SEM {@code Level} (o Topo do Nether, etapa 2, 02/12/2026; a especificação, seção 7.1): o hoglin é recusado
 * dentro do disco mais 16 e aceito fora; o piglin só dentro de um disco de cidade; os arredores do vulcão pelas 4 amostras (N, S, L, O) a
 * 32 blocos, com um bioma de mentira.
 */
class LugarDoNetherTest {
	static final Povoado VILA = new Povoado(Povoados.Tipo.VILA, 0, 0, 120, 1L);
	static final Povoado RUINA = new Povoado(Povoados.Tipo.RUINA, 1000, 0, 30, 2L);
	static final List<Povoado> DISCOS = List.of(VILA, RUINA);

	@Test
	void oHoglinForaDoDiscoMais16() {
		assertFalse(PopulacaoDoNether.zonaDoHoglin(0, 0, DISCOS), "o miolo");
		assertFalse(PopulacaoDoNether.zonaDoHoglin(119, 0, DISCOS), "dentro do disco");
		assertFalse(PopulacaoDoNether.zonaDoHoglin(135.9, 0, DISCOS), "na folga de 16");
		assertTrue(PopulacaoDoNether.zonaDoHoglin(136.1, 0, DISCOS), "fora da folga");
		assertFalse(PopulacaoDoNether.zonaDoHoglin(1000 + 45, 0, DISCOS), "a ruína é cidade pequena (a decisão 2)");
		assertTrue(PopulacaoDoNether.zonaDoHoglin(1000 + 47, 0, DISCOS));
	}

	@Test
	void oPiglinSoNaCidade() {
		assertNotNull(PopulacaoDoNether.cidadeEm(0, 119, DISCOS));
		assertNull(PopulacaoDoNether.cidadeEm(0, 121, DISCOS));
		assertNotNull(PopulacaoDoNether.cidadeEm(1010, 0, DISCOS), "a ruína");
		Povoado cruzamento = new Povoado(Povoados.Tipo.CRUZAMENTO, 5000, 0, 50, 3L);
		assertNull(PopulacaoDoNether.cidadeEm(5000, 0, List.of(cruzamento)), "a esquina não é cidade");
	}

	@Test
	void osArredoresDoVulcao() {
		// o vulcão de mentira: x < 0
		PopulacaoDoNether.Biomas b = (x, z) -> x < 0 ? Bioma.VULCAO : Bioma.OUTRO;
		assertTrue(PopulacaoDoNether.zonaDoWither(b, -5, 0), "dentro do vulcão");
		assertFalse(PopulacaoDoNether.arredoresDoVulcao(b, -5, 0), "dentro não é arredor");
		assertTrue(PopulacaoDoNether.arredoresDoVulcao(b, 31, 0), "a 31 da borda: a amostra do oeste cai no vulcão");
		assertTrue(PopulacaoDoNether.zonaDoWither(b, 31, 0));
		assertFalse(PopulacaoDoNether.arredoresDoVulcao(b, 32, 0), "a 32: a amostra cai em x 0, fora");
		assertFalse(PopulacaoDoNether.zonaDoWither(b, 100, 0));
		// pelo norte: o vulcão em z < 0
		PopulacaoDoNether.Biomas n = (x, z) -> z < 0 ? Bioma.VULCAO : Bioma.DESERTO;
		assertTrue(PopulacaoDoNether.arredoresDoVulcao(n, 0, 20));
		assertFalse(PopulacaoDoNether.arredoresDoVulcao(n, 0, 40));
	}

	/** O despawn do jogo é em 3D: 127 no plano com 16 de desnível passa dos 128; o diretor recusa o pé a mais de 120 em 3D. */
	@Test
	void oPeCabeNoDespawnEm3D() {
		assertTrue(PopulacaoDoNether.cabeNoDespawn(120.0 * 120.0), "a 120");
		assertFalse(PopulacaoDoNether.cabeNoDespawn(120.1 * 120.1), "a 120,1");
		assertFalse(PopulacaoDoNether.cabeNoDespawn(127.0 * 127.0 + 16.5 * 16.5), "127 no plano e 16,5 de desnível: o jogo apagaria");
		assertTrue(PopulacaoDoNether.cabeNoDespawn(116.0 * 116.0 + 30.0 * 30.0), "a bolha: 116 no plano e 30 de desnível ainda cabem");
		assertFalse(PopulacaoDoNether.cabeNoDespawn(116.0 * 116.0 + 31.0 * 31.0), "116 no plano e 31 de desnível não");
	}
}
