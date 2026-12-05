package com.devilsden.ruinas.estatuas;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * A MARCA "ESTE MUNDO TEM ESTÁTUAS" (as criaturas novas, 04/12/2026; o pedido do dono: "As gárgulas e os anjos só num mundo novo"; a
 * especificação 08, seção 7.1, com a correção B1 da crítica). Salva no mundo principal ({@code data/devilsden_estatuas.dat}), no molde da
 * {@code ChaveDaQuedaNaMetropole}: lida no {@code ServerWorldEvents.LOAD} (a thread do servidor, antes de qualquer chunk) e guardada num
 * mapa que as threads da geração só leem.
 * <ul>
 * <li>o mundo NOVO (o arquivo ainda não existe e o {@code level.dat} ainda não foi inicializado: o {@code MinecraftServer.createLevels} só o
 * marca depois do {@code setInitialSpawn}) ganha a marca ligada e a salva;</li>
 * <li>o save de antes desta versão (já inicializado, sem o arquivo) ganha a marca DESLIGADA, salva também: nenhuma estátua em lugar
 * nenhum, nem nos chunks que ele gerar daqui em diante.</li>
 * </ul>
 */
public final class MarcaDasEstatuas extends SavedData {
	static final String NOME = "devilsden_estatuas";
	static final String LIGADAS = "estatuas";
	private static final Map<ServerLevel, MarcaDasEstatuas> ABERTAS = Collections.synchronizedMap(new WeakHashMap<>());

	private volatile boolean ligadas;
	/** Nasceu agora (o arquivo não existia). */
	private transient boolean nova;

	public MarcaDasEstatuas() {
		this.nova = true;
	}

	public static MarcaDasEstatuas carregar(CompoundTag dados) {
		MarcaDasEstatuas m = new MarcaDasEstatuas();
		m.nova = false;
		m.ligadas = dados.getBoolean(LIGADAS);
		return m;
	}

	@Override
	public CompoundTag save(CompoundTag dados) {
		dados.putBoolean(LIGADAS, this.ligadas);
		return dados;
	}

	public boolean ligadas() {
		return this.ligadas;
	}

	/** A conta pura do nascimento: a marca liga só no arquivo novo de um mundo ainda não inicializado. */
	public static boolean ligaAoNascer(boolean arquivoNovo, boolean mundoInicializado) {
		return arquivoNovo && !mundoInicializado;
	}

	/** O LOAD de um mundo (a thread do servidor): a marca do mundo principal lida ou criada, e guardada. */
	public static void abrir(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD) {
			return;
		}
		MarcaDasEstatuas m = level.getDataStorage().computeIfAbsent(MarcaDasEstatuas::carregar, MarcaDasEstatuas::new, NOME);
		if (m.nova) {
			m.nova = false;
			m.ligadas = ligaAoNascer(true, level.getServer().getWorldData().overworldData().isInitialized());
			m.setDirty();
		}
		ABERTAS.put(level, m);
	}

	public static void fechar(ServerLevel level) {
		ABERTAS.remove(level);
	}

	/** Este mundo tem estátuas? (qualquer thread: só lê o que o LOAD guardou; sem a marca, não) */
	public static boolean ligadas(ServerLevel level) {
		MarcaDasEstatuas m = ABERTAS.get(level.getServer().overworld());
		return m != null && m.ligadas;
	}
}
