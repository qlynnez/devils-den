package com.devilsden.carros.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.ruinas.loot.TabelasDoLoot;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

/**
 * O PACOTE DO CHUNK NÃO LEVA O LOOT (a L2 da Alpha jogável, o pacote 1, 20/11/2026; o risco da L2: "o inventário vazando para o cliente").
 * A ficha do disco (o saveWithoutMetadata) tem a etiqueta "loot", com a tabela na chave LootTable (o contrato com o censo da L0); o
 * getUpdateTag, que o jogo manda no pacote do chunk (ClientboundLevelChunkPacketData.java:144-145) e na atualização
 * (ClientboundBlockEntityDataPacket.java:23-24), não. A ficha é a classe de verdade: criada sem o construtor (o tipo de bloco com ficha só
 * existe com o registro do jogo) e enchida pelo load, como o jogo faz ao ler o chunk.
 */
class FichaSemLootTest {
	static CarroBlockEntity fichaSemRegistro() throws ReflectiveOperationException {
		Field f = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
		f.setAccessible(true);
		Object unsafe = f.get(null);
		return (CarroBlockEntity) unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, CarroBlockEntity.class);
	}

	static CompoundTag fichaDoDisco() {
		CompoundTag t = new CompoundTag();
		t.putString("tipo", "seda");
		t.putFloat("dx", 0.5F);
		t.putFloat("dz", 0.5F);
		t.putFloat("rumo", 90);
		t.putInt("cor", 0x7A2A2C);
		t.putByte("porta_aberta", (byte) -1);
		t.putByte("porta_faltando", (byte) -1);
		CompoundTag loot = new CompoundTag();
		loot.putInt("v", LootDoVeiculo.VERSAO);
		CompoundTag pm = new CompoundTag();
		pm.putByte("lugares", (byte) 9);
		pm.putString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG, TabelasDoLoot.Veiculo.PORTAMALAS.tabela().toString());
		pm.putLong(RandomizableContainerBlockEntity.LOOT_TABLE_SEED_TAG, 0x5EEDL);
		loot.put("portamalas", pm);
		CompoundTag pl = new CompoundTag();
		pl.putByte("lugares", (byte) 5);
		loot.put("portaluvas", pl);
		t.put(LootDoVeiculo.ETIQUETA, loot);
		return t;
	}

	@Test
	void oDiscoTemOLootEOClienteNao() throws ReflectiveOperationException {
		CarroBlockEntity be = fichaSemRegistro();
		be.load(fichaDoDisco());
		CompoundTag disco = be.saveWithoutMetadata();
		CompoundTag cliente = be.getUpdateTag();
		System.out.printf(Locale.ROOT, "[medida] a ficha do disco: %d chaves (%d bytes de texto); a do cliente: %d chaves (%d bytes)%n",
				disco.getAllKeys().size(), disco.toString().length(), cliente.getAllKeys().size(), cliente.toString().length());
		assertTrue(disco.contains(LootDoVeiculo.ETIQUETA), "o disco guarda o loot");
		assertEquals(TabelasDoLoot.Veiculo.PORTAMALAS.tabela().toString(),
				disco.getCompound(LootDoVeiculo.ETIQUETA).getCompound("portamalas").getString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG),
				"a tabela na chave LootTable, como o jogo (o censo da L0 a procura em qualquer profundidade)");
		assertEquals(0x5EEDL, disco.getCompound(LootDoVeiculo.ETIQUETA).getCompound("portamalas").getLong(RandomizableContainerBlockEntity.LOOT_TABLE_SEED_TAG));
		assertFalse(cliente.contains(LootDoVeiculo.ETIQUETA), "o pacote do chunk e a atualização não levam o loot");
		assertFalse(cliente.toString().contains(RandomizableContainerBlockEntity.LOOT_TABLE_TAG), "nenhuma tabela vai ao cliente");
		// o cliente recebe a ficha do desenho inteira: as mesmas chaves do disco, menos a do loot
		CompoundTag semLoot = disco.copy();
		semLoot.remove(LootDoVeiculo.ETIQUETA);
		assertEquals(semLoot, cliente, "o cliente recebe a ficha do desenho igual");
		// e o cliente, ao ler a atualização, não inventa loot
		CarroBlockEntity noCliente = fichaSemRegistro();
		noCliente.load(cliente);
		assertNull(noCliente.loot(), "a ficha do cliente sem o loot");
		assertNotNull(be.loot());
		assertEquals(2, be.loot().guardas().size());
		assertTrue(be.loot().temTabela());
		assertNull(be.loot().guarda("portaluvas").tabela(), "o porta-luvas vazio no plano");
	}

	@Test
	void aFichaDeAntesDaL2NaoTemLoot() throws ReflectiveOperationException {
		CompoundTag antes = fichaDoDisco();
		antes.remove(LootDoVeiculo.ETIQUETA);
		CarroBlockEntity be = fichaSemRegistro();
		be.load(antes);
		assertNull(be.loot(), "sem plano: planeja na primeira abertura");
		assertFalse(be.saveWithoutMetadata().contains(LootDoVeiculo.ETIQUETA));
	}

	/**
	 * O /setblock no bloco do meio (o Clearable.tryClear antes de pôr o bloco) esvazia sem derramar também o veículo de antes da L2 (a
	 * revisão independente, 21/11/2026): a ficha sem plano passa ao loot VAZIO, e o derramar (o lootPlanejado) já não planeja nem solta.
	 */
	@Test
	void oClearContentDoVeiculoDeAntesNaoDeixaDerramar() throws ReflectiveOperationException {
		CompoundTag antes = fichaDoDisco();
		antes.remove(LootDoVeiculo.ETIQUETA);
		CarroBlockEntity be = fichaSemRegistro();
		be.load(antes);
		be.clearContent();
		assertNotNull(be.loot(), "o vazio no lugar do sem plano");
		assertTrue(be.loot().guardas().isEmpty(), "nenhum compartimento a derramar");
		assertTrue(be.lootPlanejado(20261003L) == be.loot() && be.loot().guardas().isEmpty(), "o derramar não planeja de novo");
		// e o veículo com o plano: a tabela sai, nada a sortear
		CarroBlockEntity comPlano = fichaSemRegistro();
		comPlano.load(fichaDoDisco());
		comPlano.clearContent();
		assertFalse(comPlano.loot().temTabela(), "o clearContent tira as tabelas");
	}
}
