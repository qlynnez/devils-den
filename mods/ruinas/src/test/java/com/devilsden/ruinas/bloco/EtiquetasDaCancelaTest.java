package com.devilsden.ruinas.bloco;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.FichaDaCancela;
import com.devilsden.ruinas.estrada.FichaDaCancela.Cruz;
import com.devilsden.ruinas.estrada.FichaDaCancela.Lanca;
import com.devilsden.ruinas.estrada.FichaDaCancela.Mastro;
import com.devilsden.ruinas.estrada.FichaDaCancela.Sinal;

import net.minecraft.nbt.CompoundTag;

/**
 * A ficha da cancela (o M4A1a) vai e volta pelas etiquetas do bloco sem perder nada (o mundo salvo e o pacote para o
 * cliente usam as mesmas); a ficha sem etiquetas, ou com um nome que não existe, vira a padrão (a lança abaixada).
 * Só as etiquetas (CompoundTag): nenhum registro do jogo é tocado.
 */
class EtiquetasDaCancelaTest {
	@Test
	void aFichaVaiEVoltaPelasEtiquetas() {
		for (Lanca l : Lanca.values()) {
			for (Mastro m : Mastro.values()) {
				FichaDaCancela f = new FichaDaCancela(l, 123.5F, -17.25F, 3.62F, m.ordinal() % 2 == 0, 1.25F, 0.5F, -2.75F, 201.0F, 3.5F, 2.4F, m, 0.3F,
						-1.0F, 1.7F, 95.5F, -2.0F, m.ordinal(), Sinal.values()[l.ordinal() % 3], Cruz.values()[m.ordinal() % 3]);
				CompoundTag tag = new CompoundTag();
				EtiquetasDaCancela.gravar(f, tag);
				assertEquals(f, EtiquetasDaCancela.ler(tag));
			}
		}
	}

	@Test
	void aFichaSemEtiquetasEAPadrao() {
		assertEquals(FichaDaCancela.PADRAO, EtiquetasDaCancela.ler(new CompoundTag()));
		CompoundTag tag = new CompoundTag();
		EtiquetasDaCancela.gravar(FichaDaCancela.abaixada(10, 3), tag);
		tag.putString("lanca", "voando");
		assertEquals(FichaDaCancela.PADRAO, EtiquetasDaCancela.ler(tag));
	}
}
