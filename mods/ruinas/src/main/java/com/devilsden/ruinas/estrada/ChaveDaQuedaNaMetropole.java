package com.devilsden.ruinas.estrada;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;

import com.devilsden.ruinas.DevilsDenRuinas;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * A CHAVE "TODAS" DA QUEDA NA METRÓPOLE (M4A2h, 10/10/2026; a crítica do plano, 9): o mundo de teste em que TODA metrópole tem a queda,
 * para fotografar a variedade perto da origem sem andar ~19 km. Fica SALVA NO MUNDO (data/devilsden_queda_na_metropole.dat, no mundo
 * principal), nunca num estático: o mundo da chave reaberto numa sessão sem o passo do roteiro continua com a queda em toda metrópole, e
 * nenhuma cidade sai cortada pela metade na divisa do que já estava gerado. Desligada sempre (o mundo do pack nunca a liga); só o mod dev
 * liga, no mundo de teste NOVO, antes de qualquer chunk. O Rodovias lê a chave uma vez, quando nasce, e passa às plantas
 * (QuedaNaMetropole.Regras.todas); nos testes, a chave é um parâmetro do Rodovias.
 * <p>
 * Desde a revisão da parte a (10/10/2026):
 * <ul>
 * <li>LIDA NA THREAD DO SERVIDOR: o DimensionDataStorage do 1.20.1 guarda os dados salvos num HashMap comum, sem trava (o computeIfAbsent
 * faz o get e dois put), e a thread do servidor mexe nele o tempo todo (o EstadoDoClima da Atmosfera a cada tick, o autosave). Lida das
 * threads da geração (o Rodovias.de nasce no Estrada.place), era uma corrida. Agora o ServerWorldEvents.LOAD do mundo principal
 * (DevilsDenRuinas, na thread do servidor) a lê do arquivo e a guarda em ABERTAS; o Rodovias.de, em qualquer thread, só lê de lá. O LOAD
 * vem antes de qualquer chunk: o MinecraftServer.createLevels põe o mundo no mapa (a Fabric chama o LOAD ali, o MinecraftServerMixin da
 * lifecycle) e só depois o setInitialSpawn e o prepareLevels geram os primeiros chunks.</li>
 * <li>O MUNDO NOVO, DE VERDADE: o ligar recusava só quando o Rodovias do mundo estava vivo na memória (o mapa POR_MUNDO), e o mundo
 * reaberto numa sessão nova não tem nenhum Rodovias até gerar um chunk novo: a chave ligava num mundo com as metrópoles já em parte
 * geradas. Agora ele recusa também o mundo com a MARCA DO NASCIMENTO (o Rodovias do mundo, ao nascer, marca 'rodovias_nasceu' no arquivo;
 * o setDirty pela thread do servidor) e o mundo JÁ INICIALIZADO (o level.dat: o MinecraftServer.createLevels só o marca depois do
 * setInitialSpawn; vale também para o mundo de antes da marca). A conta da recusa é pura (podeLigar), com o teste.</li>
 * <li>A LIGAÇÃO PURA (a segunda revisão, 10/10/2026): o ligar e o nascimento do Rodovias passam pela conta pura com a chave inteira
 * (ligar(chave, o Rodovias vivo, o level.dat, as recusas) e aoNascer(chave, o servidor)), e o teste a exercita com a chave lida do
 * arquivo; a prova é a própria produção com as recusas de antes (só o Rodovias vivo). Só os três valores que o mundo devolve (a chave
 * guardada no LOAD, o Rodovias.jaNasceu e o isInitialized do level.dat) ficam para o roteiro da parte e.</li>
 * </ul>
 */
public final class ChaveDaQuedaNaMetropole extends SavedData {
	static final String NOME = "devilsden_queda_na_metropole";
	static final String TODAS = "toda_metropole";
	static final String NASCEU = "rodovias_nasceu";
	/** As chaves dos mundos principais abertos (lidas no LOAD, na thread do servidor; o mundo fechado sai no UNLOAD). */
	private static final Map<ServerLevel, ChaveDaQuedaNaMetropole> ABERTAS = Collections.synchronizedMap(new WeakHashMap<>());

	private volatile boolean todas;
	private volatile boolean nasceu;

	public ChaveDaQuedaNaMetropole() {
	}

	/** A chave lida do arquivo do mundo. */
	public static ChaveDaQuedaNaMetropole carregar(CompoundTag dados) {
		ChaveDaQuedaNaMetropole c = new ChaveDaQuedaNaMetropole();
		c.todas = dados.getBoolean(TODAS);
		c.nasceu = dados.getBoolean(NASCEU);
		return c;
	}

	@Override
	public CompoundTag save(CompoundTag dados) {
		dados.putBoolean(TODAS, this.todas);
		dados.putBoolean(NASCEU, this.nasceu);
		return dados;
	}

	/** Toda metrópole tem a queda neste mundo? */
	public boolean todas() {
		return this.todas;
	}

	/** O Rodovias deste mundo já nasceu numa sessão (a marca salva com o mundo)? */
	public boolean nasceu() {
		return this.nasceu;
	}

	/** Liga a chave (a conta, sem o mundo: o teste). */
	void ligar() {
		this.todas = true;
		this.setDirty();
	}

	/**
	 * Marca o nascimento do Rodovias do mundo (qualquer thread): a marca vale na hora (volatile) e o setDirty, que o autosave lê, vai pela
	 * thread do servidor ('servidor': o MinecraftServer; o teste passa Runnable::run).
	 */
	void marcarNascimento(Executor servidor) {
		if (!this.nasceu) {
			this.nasceu = true;
			servidor.execute(this::setDirty);
		}
	}

	// ======================================================================================================== o mundo
	/** O LOAD de um mundo (a thread do servidor, antes de qualquer chunk dele): a chave do mundo principal lida do arquivo e guardada. */
	public static void abrir(ServerLevel level) {
		if (level.dimension() == Level.OVERWORLD) {
			ABERTAS.put(level, level.getDataStorage().computeIfAbsent(ChaveDaQuedaNaMetropole::carregar, ChaveDaQuedaNaMetropole::new, NOME));
		}
	}

	/** O UNLOAD de um mundo: a chave dele sai (o mapa é fraco; isto só solta mais cedo). */
	public static void fechar(ServerLevel level) {
		ABERTAS.remove(level);
	}

	/**
	 * A chave do mundo principal, a do LOAD; null se o LOAD não a guardou e a thread não é a do servidor (no jogo não acontece: o LOAD vem
	 * antes de qualquer chunk e de qualquer comando). Na thread do servidor, lida do arquivo se ainda não foi.
	 */
	static ChaveDaQuedaNaMetropole aberta(ServerLevel level) {
		ServerLevel principal = level.getServer().overworld();
		ChaveDaQuedaNaMetropole c = ABERTAS.get(principal);
		if (c == null && level.getServer().isSameThread()) {
			abrir(principal);
			c = ABERTAS.get(principal);
		}
		return c;
	}

	/**
	 * O Rodovias do mundo NASCE (qualquer thread: a geração ou um comando): a chave do LOAD, sem ler o armazém, e a marca do nascimento
	 * (aoNascer, a ligação pura).
	 */
	static boolean aoNascerORodovias(ServerLevel level) {
		ChaveDaQuedaNaMetropole c = aberta(level);
		if (c == null) {
			DevilsDenRuinas.LOGGER.error("[{}] a chave da queda na metrópole não foi lida no LOAD do mundo: fica desligada", DevilsDenRuinas.MOD_ID);
		}
		return aoNascer(c, level.getServer());
	}

	/**
	 * O NASCIMENTO, a ligação pura (a segunda revisão, 10/10/2026: o teste a exercita): a chave lida no LOAD ('c'; null fora da thread do
	 * servidor sem o LOAD, e então a desligada, a do pack) marca o nascimento do Rodovias ('servidor': o MinecraftServer, que faz o
	 * setDirty) e diz se a queda vai em toda metrópole.
	 */
	static boolean aoNascer(ChaveDaQuedaNaMetropole c, Executor servidor) {
		if (c == null) {
			return false;
		}
		c.marcarNascimento(servidor);
		return c.todas;
	}

	/** O que recusa o ligar: a marca do nascimento salva no arquivo, o mundo já inicializado (o level.dat) e o Rodovias vivo nesta sessão. */
	enum Recusa { MARCA_DO_NASCIMENTO, MUNDO_INICIALIZADO, RODOVIAS_VIVO }

	/**
	 * As recusas do jogo: todas. Só a prova do teste passa menos (a regra de antes da revisão, só o RODOVIAS_VIVO, que deixava ligar o
	 * mundo reaberto numa sessão nova): nunca no jogo.
	 */
	static final Set<Recusa> RECUSAS = Collections.unmodifiableSet(EnumSet.allOf(Recusa.class));

	/**
	 * A chave pode ligar? Só no mundo NOVO: sem a marca do nascimento salva no arquivo, sem o Rodovias vivo nesta sessão e com o mundo ainda
	 * não inicializado (o level.dat; o mundo reaberto já é inicializado, mesmo o de antes da marca).
	 */
	static boolean podeLigar(boolean nasceuSalvo, boolean rodoviasVivo, boolean mundoInicializado) {
		return podeLigar(nasceuSalvo, rodoviasVivo, mundoInicializado, RECUSAS);
	}

	/** A conta do podeLigar com as recusas dadas (o jogo: RECUSAS; a prova do teste: só as de antes). */
	static boolean podeLigar(boolean nasceuSalvo, boolean rodoviasVivo, boolean mundoInicializado, Set<Recusa> recusas) {
		return !(nasceuSalvo && recusas.contains(Recusa.MARCA_DO_NASCIMENTO)) && !(rodoviasVivo && recusas.contains(Recusa.RODOVIAS_VIVO))
				&& !(mundoInicializado && recusas.contains(Recusa.MUNDO_INICIALIZADO));
	}

	/**
	 * LIGA a chave no mundo (só o mod dev, na thread do servidor, no ServerWorldEvents.LOAD do mundo principal de um mundo de teste NOVO,
	 * antes do setInitialSpawn): false se o mundo não é novo (podeLigar: algum chunk pode já ter sido gerado sem a chave, e a cidade sairia
	 * cortada pela metade). Salva com o mundo. Daqui só saem os três valores do mundo (a chave do LOAD, o Rodovias vivo, o level.dat): a
	 * ligação é a conta pura de baixo, com o teste; o que o mundo devolve se confere no roteiro da parte e.
	 */
	public static boolean ligar(ServerLevel level) {
		ServerLevel principal = level.getServer().overworld();
		return ligar(aberta(principal), Rodovias.jaNasceu(principal), level.getServer().getWorldData().overworldData().isInitialized(), RECUSAS);
	}

	/**
	 * A LIGAÇÃO, pura (a segunda revisão, 10/10/2026: o teste a exercita com a chave lida do arquivo): a chave do LOAD ('c', ou null), o
	 * Rodovias vivo e o level.dat contra as recusas; liga e marca para salvar, ou recusa sem mexer na chave.
	 */
	static boolean ligar(ChaveDaQuedaNaMetropole c, boolean rodoviasVivo, boolean mundoInicializado, Set<Recusa> recusas) {
		if (c == null || !podeLigar(c.nasceu, rodoviasVivo, mundoInicializado, recusas)) {
			return false;
		}
		c.ligar();
		return true;
	}
}
