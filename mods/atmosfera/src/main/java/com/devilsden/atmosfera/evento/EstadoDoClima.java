package com.devilsden.atmosfera.evento;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * A agenda do clima salva junto com o mundo (data/devilsden_clima.dat): fechar e abrir o jogo não
 * zera os intervalos nem traz um evento antes da hora.
 */
public class EstadoDoClima extends SavedData {
	static final String NOME = "devilsden_clima";

	final Agenda agenda = new Agenda();
	boolean primeiraVezSorteada;
	/** O vulcão da grande erupção em andamento. */
	int vulcaoX;
	int vulcaoZ;

	public static EstadoDoClima de(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(EstadoDoClima::carregar, EstadoDoClima::new, NOME);
	}

	private static EstadoDoClima carregar(CompoundTag dados) {
		EstadoDoClima estado = new EstadoDoClima();
		estado.agenda.deNumeros(dados.getLongArray("agenda"));
		estado.primeiraVezSorteada = dados.getBoolean("primeira_vez_sorteada");
		estado.vulcaoX = dados.getInt("vulcao_x");
		estado.vulcaoZ = dados.getInt("vulcao_z");
		return estado;
	}

	@Override
	public CompoundTag save(CompoundTag dados) {
		dados.putLongArray("agenda", this.agenda.comoNumeros());
		dados.putBoolean("primeira_vez_sorteada", this.primeiraVezSorteada);
		dados.putInt("vulcao_x", this.vulcaoX);
		dados.putInt("vulcao_z", this.vulcaoZ);
		return dados;
	}

	public Agenda agenda() {
		return this.agenda;
	}
}
