package com.devilsden.ruinas.estrada;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * A CHAVE "TODAS" DA QUEDA NA METRÓPOLE (M4A2h, 10/10/2026; a crítica do plano, 9): o mundo de teste em que TODA metrópole tem a queda,
 * para fotografar a variedade perto da origem sem andar ~19 km. Fica SALVA NO MUNDO (data/devilsden_queda_na_metropole.dat, no mundo
 * principal), nunca num estático: o mundo da chave reaberto numa sessão sem o passo do roteiro continua com a queda em toda metrópole, e
 * nenhuma cidade sai cortada pela metade na divisa do que já estava gerado. Desligada sempre (o mundo do pack nunca a liga); só o mod dev
 * liga, ao criar o mundo de teste, antes de qualquer chunk (ligar: recusa se o Rodovias do mundo já existe). O Rodovias.de lê a chave uma
 * vez, quando nasce, e passa às plantas (QuedaNaMetropole.Regras.todas); nos testes, a chave é um parâmetro do Rodovias.
 */
public final class ChaveDaQuedaNaMetropole extends SavedData {
	static final String NOME = "devilsden_queda_na_metropole";
	static final String TODAS = "toda_metropole";

	private boolean todas;

	public ChaveDaQuedaNaMetropole() {
	}

	/** A chave do mundo (a do mundo principal: as metrópoles só existem nele). */
	public static ChaveDaQuedaNaMetropole de(ServerLevel level) {
		ServerLevel principal = level.getServer().overworld();
		return principal.getDataStorage().computeIfAbsent(ChaveDaQuedaNaMetropole::carregar, ChaveDaQuedaNaMetropole::new, NOME);
	}

	/** A chave lida do arquivo do mundo. */
	public static ChaveDaQuedaNaMetropole carregar(CompoundTag dados) {
		ChaveDaQuedaNaMetropole c = new ChaveDaQuedaNaMetropole();
		c.todas = dados.getBoolean(TODAS);
		return c;
	}

	@Override
	public CompoundTag save(CompoundTag dados) {
		dados.putBoolean(TODAS, this.todas);
		return dados;
	}

	/** Toda metrópole tem a queda neste mundo? */
	public boolean todas() {
		return this.todas;
	}

	/** Liga a chave (a conta, sem o mundo: o teste). */
	void ligar() {
		this.todas = true;
		this.setDirty();
	}

	/**
	 * LIGA a chave no mundo (só o mod dev, ao criar o mundo de teste): false se o Rodovias do mundo já nasceu (algum chunk já foi gerado sem
	 * a chave, e a cidade sairia cortada pela metade). Salva com o mundo.
	 */
	public static boolean ligar(ServerLevel level) {
		if (Rodovias.jaNasceu(level)) {
			return false;
		}
		de(level).ligar();
		return true;
	}
}
