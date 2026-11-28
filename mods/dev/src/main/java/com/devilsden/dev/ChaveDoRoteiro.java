package com.devilsden.dev;

import java.util.Locale;

import com.devilsden.dev.roteiro.Roteiro;
import com.devilsden.ruinas.estrada.ChaveDaQuedaNaMetropole;
import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * A CHAVE DO MUNDO DE TESTE pedida pelo roteiro (M4A2h-e, 10/10/2026; o plano do M4A2h, 5.6, com a crítica, 9): o passo "chave
 * queda_em_toda_metropole", antes do "mundo", liga a chave "todas" da queda de avião na metrópole (a ChaveDaQuedaNaMetropole das Ruínas,
 * salva no mundo) para o mundo de teste NOVO. Só o mod dev liga a chave, e o mod dev nunca entra no pack.
 * <ol>
 * <li>o executor do roteiro (no cliente) PEDE: guarda o nome aqui, antes de criar o mundo;</li>
 * <li>o ServerWorldEvents.LOAD do mundo principal (na thread do servidor, antes de qualquer chunk: o MinecraftServer.createLevels põe o
 * mundo no mapa, a Fabric chama o LOAD ali, e só depois vêm o setInitialSpawn e o prepareLevels) LIGA, pela
 * ChaveDaQuedaNaMetropole.ligar(ServerLevel): ela recusa o mundo que não é novo (a marca do nascimento do Rodovias salva nele, o level.dat
 * já inicializado, o Rodovias vivo nesta sessão);</li>
 * <li>o SERVER_STARTED (depois do prepareLevels: os primeiros chunks já nasceram) CONFERE o que o Rodovias do mundo leu
 * (Rodovias.regrasDaQueda().todas(): a chave que vale);</li>
 * <li>o executor, com o mundo aberto, LÊ o resultado: ligada no mundo novo, já ligada (o mundo da chave reaberto: o ligar recusa e a chave
 * salva vale) ou recusada (o mundo velho sem a chave: o roteiro para).</li>
 * </ol>
 * O pedido vale para o PRIMEIRO mundo principal que carregar (o do passo "mundo" logo depois) e sai dali: nenhum outro mundo da sessão o
 * vê. A chave em si nunca fica num estático (a crítica, 9): só o pedido, de uma vez, fica aqui.
 */
public final class ChaveDoRoteiro {
	/**
	 * O que aconteceu com a chave pedida: o nome, se o ligar ligou, se o mundo já estava inicializado (o level.dat, lido no LOAD, antes do
	 * ligar) e a chave que o Rodovias leu (null até o SERVER_STARTED).
	 */
	public record Resultado(String nome, boolean ligou, boolean inicializado, Boolean noMundo) {
		/** A chave vale no mundo aberto? */
		public boolean vale() {
			return Boolean.TRUE.equals(this.noMundo);
		}

		/** A linha do log do roteiro. */
		public String texto() {
			if (this.noMundo == null) {
				return String.format(Locale.ROOT, "a chave %s: o servidor não conferiu o Rodovias (o SERVER_STARTED não veio)", this.nome);
			}
			if (this.ligou && this.noMundo) {
				return String.format(Locale.ROOT, "a chave %s ligada no mundo novo (salva nele) e lida pelo Rodovias", this.nome);
			}
			if (this.noMundo) {
				return String.format(Locale.ROOT, "a chave %s já estava ligada neste mundo (o mundo reaberto: o ligar recusou, o level.dat %s, e o "
						+ "Rodovias leu a chave salva)", this.nome, this.inicializado ? "inicializado" : "novo");
			}
			return String.format(Locale.ROOT, "a chave %s RECUSADA: o mundo não é novo (o level.dat %s) e a chave está desligada nele; apague o "
					+ "mundo ou troque o nome no passo 'mundo'%s", this.nome, this.inicializado ? "inicializado" : "novo",
					this.ligou ? " (⚠ o ligar ligou, mas o Rodovias não leu a chave)" : "");
		}
	}

	private static volatile String pedida;
	private static volatile Resultado resultado;
	/**
	 * O NASCER DO JOGO pedido pelo roteiro (a frente J1, 26/11/2026): o passo "mundo" sem a dificuldade (os roteiros de antes) pede o ponto
	 * de nascer do jogo, perto da origem, e não o da dificuldade (a cidade grande, a vila, o ermo). Vale para o PRIMEIRO mundo principal que
	 * carregar, como a chave: o LOAD o passa às Ruínas (o NascerPelaDificuldade, antes do setInitialSpawn) e ele sai daqui.
	 */
	private static volatile boolean nascerDoJogo;

	private ChaveDoRoteiro() {
	}

	/** O executor do roteiro pede a chave para o próximo mundo (o passo "chave", antes do "mundo"). */
	public static void pedir(String nome) {
		if (!Roteiro.CHAVES.contains(nome)) {
			throw new IllegalArgumentException("chave desconhecida: " + nome);
		}
		resultado = null;
		pedida = nome;
	}

	/** O executor do roteiro pede o nascer do jogo para o próximo mundo NOVO (o passo "mundo" sem a dificuldade). */
	public static void pedirONascerDoJogo() {
		nascerDoJogo = true;
	}

	/** O que aconteceu com a chave pedida (null: o mundo principal ainda não carregou). */
	public static Resultado resultado() {
		return resultado;
	}

	/** O ServerWorldEvents.LOAD (a thread do servidor): no mundo principal, liga a chave pedida, de uma vez. */
	static void aoCarregar(MinecraftServer servidor, ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD) {
			return;
		}
		if (nascerDoJogo) {
			// o nascer do jogo (a J1): só vale no mundo novo (o setInitialSpawn roda logo depois deste LOAD); no mundo reaberto, nada muda
			nascerDoJogo = false;
			com.devilsden.ruinas.nascer.NascerPelaDificuldade.pedirONascerDoJogo(level);
			DevilsDenDev.LOGGER.info("[dd] o nascer do jogo pedido pelo roteiro, no LOAD do mundo principal");
		}
		String nome = pedida;
		if (nome == null) {
			return;
		}
		pedida = null;
		boolean inicializado = servidor.getWorldData().overworldData().isInitialized();
		boolean ligou = ChaveDaQuedaNaMetropole.ligar(level);
		resultado = new Resultado(nome, ligou, inicializado, null);
		DevilsDenDev.LOGGER.info("[dd] a chave {} pedida pelo roteiro: {} no LOAD do mundo principal (o level.dat {})", nome,
				ligou ? "ligada" : "recusada", inicializado ? "inicializado" : "novo");
	}

	/** O ServerLifecycleEvents.SERVER_STARTED (os primeiros chunks já nasceram): a chave que o Rodovias do mundo leu. */
	static void aoComecar(MinecraftServer servidor) {
		Resultado r = resultado;
		if (r == null || r.noMundo() != null) {
			return;
		}
		boolean todas = Rodovias.de(servidor.overworld()).regrasDaQueda().todas();
		resultado = new Resultado(r.nome(), r.ligou(), r.inicializado(), todas);
		DevilsDenDev.LOGGER.info("[dd] {}", resultado.texto());
	}
}
