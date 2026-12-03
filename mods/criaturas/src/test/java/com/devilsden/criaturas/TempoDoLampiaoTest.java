package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.devilsden.criaturas.lampiao.Lampiao;
import com.devilsden.criaturas.lampiao.TempoDoLampiao;

import net.minecraft.nbt.CompoundTag;

/**
 * O TEMPO DO LAMPIÃO NO ITEM sem o jogo (o Topo do Nether, etapa 3, 02/12/2026; a especificação, 3 e 7.1): a etiqueta {@code tempo_aceso}
 * (ausente vale 0; gravar 0 tira a chave, e o cheio empilha com o do comando), os extremos cortados, o resto e o tempo que somam a duração,
 * a barra de 13 a 0 e a dica que arredonda para cima. A conta pura: só as constantes de compilação do {@link Lampiao} (a classe não se
 * inicia aqui: ela registra os blocos).
 */
class TempoDoLampiaoTest {
	@Test
	void semAChaveECheioEGravarZeroTiraAChave() {
		assertEquals(0, TempoDoLampiao.tempoAceso((CompoundTag) null));
		CompoundTag t = new CompoundTag();
		assertEquals(0, TempoDoLampiao.tempoAceso(t));
		TempoDoLampiao.gravar(t, 6000);
		assertEquals(6000, TempoDoLampiao.tempoAceso(t));
		TempoDoLampiao.gravar(t, 0);
		assertFalse(t.contains(TempoDoLampiao.CHAVE), "gravar 0 tira a chave");
		assertTrue(t.isEmpty(), "a etiqueta do lampião cheio fica vazia (empilha com o do comando)");
		TempoDoLampiao.gravar(t, -50);
		assertTrue(t.isEmpty(), "o negativo vale 0");
	}

	@Test
	void osExtremosSeCortam() {
		assertEquals(0, TempoDoLampiao.cortar(-1));
		assertEquals(Lampiao.DURACAO - 1, TempoDoLampiao.cortar(Lampiao.DURACAO));
		assertEquals(Lampiao.DURACAO - 1, TempoDoLampiao.cortar(Integer.MAX_VALUE));
		CompoundTag t = new CompoundTag();
		t.putInt(TempoDoLampiao.CHAVE, 999_999);
		assertEquals(Lampiao.DURACAO - 1, TempoDoLampiao.tempoAceso(t), "a etiqueta de fora da faixa (o comando) se corta");
		assertEquals(1, TempoDoLampiao.resto(Lampiao.DURACAO + 10), "o resto nunca é 0");
		assertEquals(Lampiao.DURACAO, TempoDoLampiao.resto(-10));
	}

	@Test
	void oRestoEOTempoSomamADuracao() {
		for (int tempo = 0; tempo < Lampiao.DURACAO; tempo += 37) {
			int resto = TempoDoLampiao.resto(tempo);
			assertEquals(Lampiao.DURACAO, resto + tempo, "o tempo " + tempo);
			assertEquals(tempo, TempoDoLampiao.tempoDoResto(resto), "a ida e a volta, o tempo " + tempo);
		}
		assertEquals(0, TempoDoLampiao.tempoDoResto(Lampiao.DURACAO), "o relógio cheio volta sem etiqueta");
		assertEquals(0, TempoDoLampiao.tempoDoResto(Lampiao.DURACAO + 500), "o resto maior que a duração também");
		assertEquals(16_000, TempoDoLampiao.tempoDoResto(20_000));
	}

	@Test
	void aBarraVaiDe13A0EADicaArredondaParaCima() {
		assertEquals(13, TempoDoLampiao.largura(0));
		assertEquals(0, TempoDoLampiao.largura(Lampiao.DURACAO - 1));
		assertEquals(7, TempoDoLampiao.largura(Lampiao.DURACAO / 2), "a metade: 6,5 arredonda para 7");
		int antes = 14;
		for (int tempo = 0; tempo < Lampiao.DURACAO; tempo += 100) {
			int l = TempoDoLampiao.largura(tempo);
			assertTrue(l <= antes && l >= 0 && l <= 13, "a barra não cresce: o tempo " + tempo + " deu " + l);
			antes = l;
		}
		assertEquals(30, TempoDoLampiao.minutos(36_000));
		assertEquals(1, TempoDoLampiao.minutos(1));
		assertEquals(1, TempoDoLampiao.minutos(1200));
		assertEquals(2, TempoDoLampiao.minutos(1201));
		assertEquals(0, TempoDoLampiao.minutos(0));
	}

	/** O item já na janela nasce com a chama baixa (a revisão de 02/12/2026: antes, a luz 15 por até 2 s antes de baixar). */
	@Test
	void oItemNoFimNasceComAChamaBaixa() {
		assertTrue(TempoDoLampiao.jaNaJanela(Lampiao.JANELA_MIN, Lampiao.JANELA_MIN), "o resto igual à janela já é a chama baixa (o corte do pulso)");
		assertTrue(TempoDoLampiao.jaNaJanela(TempoDoLampiao.resto(Lampiao.DURACAO - 100), Lampiao.JANELA_MIN), "o resto 100");
		assertTrue(!TempoDoLampiao.jaNaJanela(TempoDoLampiao.resto(0), Lampiao.JANELA_MAX), "o cheio nunca nasce baixo");
		assertTrue(!TempoDoLampiao.jaNaJanela(Lampiao.JANELA_MAX + 1, Lampiao.JANELA_MAX), "um tique fora da maior janela");
	}
}
