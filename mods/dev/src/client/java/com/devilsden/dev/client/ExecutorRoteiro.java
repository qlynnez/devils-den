package com.devilsden.dev.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.devilsden.dev.ChaveDoRoteiro;
import com.devilsden.dev.DevilsDenDev;
import com.devilsden.dev.roteiro.Passo;
import com.devilsden.dev.roteiro.Roteiro;

import net.fabricmc.fabric.impl.resource.loader.ModResourcePackUtil;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/**
 * Roda o roteiro de teste sozinho. Se existir {@code run/roteiro.txt} quando o jogo abre, ele vira
 * {@code roteiro.em_execucao.txt} e os passos rodam um por tick (o formato está em {@link Roteiro}).
 * No fim, ele vira {@code roteiro.feito.txt} e o jogo fecha: abrir o jogo de novo à mão não repete o
 * roteiro. O que aconteceu fica em {@code run/saida/roteiro.log}.
 *
 * ⚠ O mundo criado usa {@code ModResourcePackUtil.createDefaultDataConfiguration()}, da Fabric API
 * (pacote impl, interno). É o mesmo que a tela de criar mundo usa, e é o que liga os dados dos mods
 * (biomas, terreno). Sem isso, o mundo nasceria sem o conteúdo do Devils Den.
 */
public final class ExecutorRoteiro {
	/** O limite da rodada (o do Roteiro: o IrNaQuedaDaMetropoleTest confere que os roteiros do M4A2h cabem nele). */
	private static final long TEMPO_MAXIMO_MS = Roteiro.TEMPO_MAXIMO_MS;
	private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
	private static ExecutorRoteiro atual;

	private final List<Passo> passos;
	private final Path dir;
	private final Path emExecucao;
	private final long inicio = System.currentTimeMillis();
	private int indice;
	private int espera;
	private int aguardando;
	private boolean mundoPedido;
	private boolean fotoPreparada;
	private boolean encerrando;
	private int sinal;
	private boolean sinalEnviado;
	private int teclasIgnoradas;
	/** A chave pedida pelo passo "chave" (M4A2h-e), conferida quando o mundo abrir; null sem pedido. */
	private String chavePedida;

	private ExecutorRoteiro(List<Passo> passos, Path dir, Path emExecucao) {
		this.passos = passos;
		this.dir = dir;
		this.emExecucao = emExecucao;
	}

	public static void iniciarSeHouver(Minecraft mc) {
		Path dir = mc.gameDirectory.toPath();
		Path arquivo = dir.resolve("roteiro.txt");
		if (!Files.exists(arquivo)) {
			return;
		}
		try {
			List<Passo> passos = Roteiro.ler(Files.readAllLines(arquivo, StandardCharsets.UTF_8));
			Path emExecucao = dir.resolve("roteiro.em_execucao.txt");
			Files.move(arquivo, emExecucao, StandardCopyOption.REPLACE_EXISTING);
			Files.createDirectories(dir.resolve("saida"));
			// Sem isto o roteiro trava: a tela de acessibilidade da 1ª vez, e a pausa automática quando
			// a janela perde o foco (o dono pode estar usando outra janela; o mundo pararia junto).
			mc.options.onboardAccessibility = false;
			mc.options.pauseOnLostFocus = false;
			atual = new ExecutorRoteiro(passos, dir, emExecucao);
			atual.registrar("roteiro com " + passos.size() + " passos");
		} catch (Exception e) {
			DevilsDenDev.LOGGER.error("[roteiro] não deu para ler roteiro.txt", e);
			try {
				Files.move(arquivo, dir.resolve("roteiro.erro.txt"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignorado) {
				// sem o que fazer: o log acima já diz o motivo
			}
		}
	}

	public static void tickGlobal(Minecraft mc) {
		if (atual != null) {
			atual.tick(mc);
		}
	}

	/**
	 * ⛑ 03/10/2026 — a janela do jogo abre na tela do dono e pode roubar o foco. No roteiro m1g, o
	 * jogador andou centenas de blocos sem nenhum comando, e as fotos saíram longe do lugar pedido
	 * (aprendizados/a-janela-do-teste-recebe-o-teclado). Enquanto o roteiro roda, no começo de cada
	 * tick, antes de o jogo ler as teclas: solta todas e libera o mouse (mouse solto não gira a câmera).
	 */
	public static void ignorarTecladoEMouse(Minecraft mc) {
		if (atual == null || atual.encerrando) {
			return;
		}
		boolean apertada = false;
		for (KeyMapping tecla : mc.options.keyMappings) {
			apertada |= tecla.isDown();
		}
		KeyMapping.releaseAll();
		mc.mouseHandler.releaseMouse();
		if (apertada && atual.teclasIgnoradas++ == 0) {
			atual.registrar("⚠ teclado ou mouse chegou à janela do jogo: ignorado, o roteiro segue");
		}
	}

	private void tick(Minecraft mc) {
		if (this.encerrando || mc.getOverlay() != null) {
			return;
		}
		if (System.currentTimeMillis() - this.inicio > TEMPO_MAXIMO_MS) {
			this.registrar("TEMPO ESGOTADO");
			this.sair(mc);
			return;
		}
		if (mc.screen instanceof PauseScreen) {
			mc.setScreen(null);
		}
		if (this.espera > 0) {
			this.espera--;
			return;
		}
		if (this.indice >= this.passos.size()) {
			this.registrar("fim do roteiro");
			this.sair(mc);
			return;
		}
		Passo passo = this.passos.get(this.indice);
		try {
			this.executar(mc, passo);
		} catch (Exception e) {
			this.registrar("ERRO na linha " + passo.linha() + ": " + e);
			DevilsDenDev.LOGGER.error("[roteiro] erro", e);
			this.sair(mc);
		}
	}

	private void executar(Minecraft mc, Passo passo) {
		switch (passo.acao()) {
			case "mundo" -> this.mundo(mc, passo);
			case "esperar" -> {
				this.espera = passo.inteiro(0);
				this.avancar(passo);
			}
			case "comando" -> {
				mc.player.connection.sendCommand(passo.resto(0));
				this.avancar(passo);
			}
			case "aguardar_arquivo" -> {
				if (Files.exists(this.dir.resolve(passo.texto(0)))) {
					this.avancar(passo);
				} else if (++this.aguardando > passo.inteiro(1)) {
					this.registrar("o arquivo não apareceu a tempo: " + passo.texto(0));
					this.avancar(passo);
				}
			}
			case "foto" -> this.foto(mc, passo);
			case "sincronizar" -> this.sincronizar(mc, passo);
			case "distancia" -> {
				// No mundo de um jogador, o servidor manda os chunks até a distância de visão do cliente.
				mc.options.renderDistance().set(passo.inteiro(0));
				this.avancar(passo);
			}
			case "chave" -> {
				// a chave do mundo de teste NOVO (M4A2h-e): pedida aqui, ligada no LOAD do mundo principal, conferida depois do "mundo"
				ChaveDoRoteiro.pedir(passo.texto(0));
				this.chavePedida = passo.texto(0);
				this.avancar(passo);
			}
			case "sair" -> this.sair(mc);
			case "entregar" -> this.entregar();
			default -> throw new IllegalStateException("ação sem execução: " + passo.acao());
		}
	}

	private void mundo(Minecraft mc, Passo passo) {
		String nome = passo.texto(0);
		if (!this.mundoPedido) {
			this.mundoPedido = true;
			if (mc.getLevelSource().levelExists(nome)) {
				this.registrar("abrindo o mundo existente '" + nome + "'");
				mc.createWorldOpenFlows().loadLevel(new TitleScreen(), nome);
			} else {
				this.registrar("criando o mundo '" + nome + "' com a semente " + passo.longo(1));
				LevelSettings ajustes = new LevelSettings(nome, GameType.CREATIVE, false, Difficulty.NORMAL, true,
						new GameRules(), ModResourcePackUtil.createDefaultDataConfiguration());
				mc.createWorldOpenFlows().createFreshLevel(nome, ajustes, new WorldOptions(passo.longo(1), true, false),
						WorldPresets::createNormalWorldDimensions);
			}
			return;
		}
		if (mc.level != null && mc.player != null && mc.screen == null) {
			if (this.chavePedida != null && !this.conferirChave(mc)) {
				return;
			}
			this.espera = 40;
			this.avancar(passo);
		}
	}

	/**
	 * A chave pedida antes do "mundo" (M4A2h-e): o resultado do LOAD e do SERVER_STARTED (ChaveDoRoteiro). Ligada no mundo novo ou já ligada
	 * (o mundo da chave reaberto): segue. Recusada (o mundo velho sem a chave) ou sem resposta: o roteiro para, porque as fotos da variedade
	 * sairiam de cidades sem a queda.
	 */
	private boolean conferirChave(Minecraft mc) {
		ChaveDoRoteiro.Resultado r = ChaveDoRoteiro.resultado();
		String nome = this.chavePedida;
		this.chavePedida = null;
		if (r == null || !r.nome().equals(nome)) {
			this.registrar("ERRO: a chave " + nome + " não chegou ao mundo (o LOAD do mundo principal não a viu)");
			this.sair(mc);
			return false;
		}
		this.registrar(r.texto());
		if (!r.vale()) {
			this.registrar("ERRO: o roteiro para (a chave " + nome + " não vale neste mundo)");
			this.sair(mc);
			return false;
		}
		return true;
	}

	private void foto(Minecraft mc, Passo passo) {
		if (!this.fotoPreparada) {
			mc.options.hideGui = true;
			this.fotoPreparada = true;
			this.espera = 5;
			return;
		}
		// A posição da câmera vai para o log: dá para conferir depois onde cada foto foi tirada.
		this.registrar(String.format("câmera de %s em (%d, %d, %d), yaw %.0f, pitch %.0f", passo.texto(0),
				mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(), mc.player.getYRot(), mc.player.getXRot()));
		Screenshot.grab(mc.gameDirectory, passo.texto(0) + ".png", mc.getMainRenderTarget(),
				mensagem -> this.registrar("foto: " + mensagem.getString()));
		mc.options.hideGui = false;
		this.fotoPreparada = false;
		this.avancar(passo);
	}

	/**
	 * Barreira: manda "/dd sinal N" e espera o arquivo saida/sinal-N. O servidor executa os comandos
	 * em ordem, então o sinal só aparece depois que TODOS os anteriores terminaram.
	 */
	private void sincronizar(Minecraft mc, Passo passo) {
		Path arquivo = this.dir.resolve("saida").resolve("sinal-" + this.sinal);
		if (!this.sinalEnviado) {
			this.sinal++;
			arquivo = this.dir.resolve("saida").resolve("sinal-" + this.sinal);
			try {
				Files.deleteIfExists(arquivo);
			} catch (IOException e) {
				DevilsDenDev.LOGGER.warn("[roteiro] não deu para apagar {}", arquivo, e);
			}
			mc.player.connection.sendCommand("dd sinal " + this.sinal);
			this.sinalEnviado = true;
			return;
		}
		if (Files.exists(arquivo)) {
			this.sinalEnviado = false;
			this.avancar(passo);
		} else if (++this.aguardando > passo.inteiro(0)) {
			this.registrar("o servidor não respondeu ao sinal " + this.sinal + " a tempo");
			this.sinalEnviado = false;
			this.avancar(passo);
		}
	}

	/** Termina o roteiro sem fechar o jogo: o teclado e o mouse voltam ao dono (o jogo aberto à mão). */
	private void entregar() {
		this.encerrando = true;
		this.registrar("roteiro entregue ao dono: o jogo segue aberto");
		try {
			Files.move(this.emExecucao, this.dir.resolve("roteiro.feito.txt"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			DevilsDenDev.LOGGER.warn("[roteiro] não deu para marcar o roteiro como feito", e);
		}
	}

	private void sair(Minecraft mc) {
		this.encerrando = true;
		if (this.teclasIgnoradas > 0) {
			this.registrar("teclado ou mouse ignorado em " + this.teclasIgnoradas + " tick(s)");
		}
		this.registrar("saindo do jogo");
		try {
			Files.move(this.emExecucao, this.dir.resolve("roteiro.feito.txt"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			DevilsDenDev.LOGGER.warn("[roteiro] não deu para marcar o roteiro como feito", e);
		}
		if (mc.level != null) {
			mc.level.disconnect();
			mc.clearLevel(new GenericDirtMessageScreen(Component.literal("Saindo...")));
		}
		mc.stop();
	}

	private void avancar(Passo passo) {
		this.registrar("ok linha " + passo.linha() + ": " + passo.acao() + " " + String.join(" ", passo.args()));
		this.indice++;
		this.aguardando = 0;
	}

	private void registrar(String mensagem) {
		DevilsDenDev.LOGGER.info("[roteiro] {}", mensagem);
		try {
			Files.writeString(this.dir.resolve("saida").resolve("roteiro.log"),
					LocalTime.now().format(HORA) + "  " + mensagem + System.lineSeparator(),
					StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			DevilsDenDev.LOGGER.warn("[roteiro] não deu para escrever o log", e);
		}
	}
}
