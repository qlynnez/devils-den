package com.devilsden.dev.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.devilsden.dev.ChaveDoRoteiro;
import com.devilsden.dev.DevilsDenDev;
import com.devilsden.dev.roteiro.Passo;
import com.devilsden.dev.roteiro.Roteiro;
import com.devilsden.dev.roteiro.Rumo;

import net.fabricmc.fabric.impl.resource.loader.ModResourcePackUtil;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;

/**
 * Roda o roteiro de teste sozinho. Se existir {@code run/roteiro.txt} quando o jogo abre, ele vira
 * {@code roteiro.em_execucao.txt} e os passos rodam um por tick (o formato está em {@link Roteiro}).
 * No fim, ele vira {@code roteiro.feito.txt} e o jogo fecha: abrir o jogo de novo à mão não repete o
 * roteiro. O que aconteceu fica em {@code run/saida/roteiro.log}.
 * <p>
 * Os passos da E1 da Alpha (19/11/2026): o {@code medir_fps} (o {@link MedidorDeQuadros}; sem {@code fundo} o roteiro espera, com
 * {@code fundo} os passos seguintes rodam durante a medida e o {@code sair} espera ela acabar), o {@code brilho} (o {@code sair} devolve o
 * de antes), o {@code sobrevivencia}, o {@code limite} (o limite da rodada, lido no começo), o {@code andar}, o {@code correr} e o
 * {@code olhar} (o movimento entra no começo do tique, antes do {@code aiStep} do jogador, pela {@link EntradaDoRoteiro}; o giro do olhar
 * anda a cada quadro, liso; o roteiro espera o movimento acabar).
 * <p>
 * Os passos do pacote 2 da E1 (20/11/2026): o {@code gravar} (o {@link Gravador}: os quadros a cada tique, o PNG no fundo, e o trecho do
 * som quando o jogo grava o WAV), o {@code gravar_som} (o {@link GravadorDeSom}: o trecho do WAV do jogo) e o {@code volume} (o {@code sair}
 * devolve o de antes). O {@code medir_fps}, o {@code gravar} e o {@code gravar_som} podem rodar juntos, cada um com o {@code fundo}; o
 * {@code sair}, o {@code entregar} e o fim do roteiro esperam os três; a interface escondida tem dono ({@link InterfaceEscondida}).
 *
 * ⚠ O mundo criado usa {@code ModResourcePackUtil.createDefaultDataConfiguration()}, da Fabric API
 * (pacote impl, interno). É o mesmo que a tela de criar mundo usa, e é o que liga os dados dos mods
 * (biomas, terreno). Sem isso, o mundo nasceria sem o conteúdo do Devils Den.
 */
public final class ExecutorRoteiro {
	private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
	/** O andar/correr para um ponto termina a esta distância dele (na horizontal). */
	private static final double CHEGADA = 0.7;
	/** O sobrevivencia espera o modo mudar no cliente até isto. */
	private static final int ESPERA_DO_MODO = 200;
	/** O entregar confere a entrada do jogador depois destes tiques (2 s: o jogador de teste ligado a trocaria a cada tique). */
	private static final int CONFERENCIA_DA_ENTREGA = 40;
	private static ExecutorRoteiro atual;

	private final List<Passo> passos;
	private final Path dir;
	private final Path emExecucao;
	private final long inicio = System.currentTimeMillis();
	/** O limite desta rodada: o do passo "limite" (a E1) ou os 20 min de sempre (o IrNaQuedaDaMetropoleTest confere os do M4A2h). */
	private final long limiteMs;
	private int indice;
	private int espera;
	private int aguardando;
	private boolean mundoPedido;
	private boolean fotoPreparada;
	private boolean encerrando;
	/**
	 * Os tiques que faltam para conferir a entrada do jogador depois do entregar (a revisão independente, 21/11/2026: o jogador de teste
	 * seguia trocando o teclado do dono pela entrada do roteiro a cada tique); -1 sem nada a conferir.
	 */
	private int conferirEntrega = -1;
	private int sinal;
	private boolean sinalEnviado;
	private int teclasIgnoradas;
	/** A chave pedida pelo passo "chave" (M4A2h-e), conferida quando o mundo abrir; null sem pedido. */
	private String chavePedida;
	/** A medida do medir_fps em andamento (a E1); null sem medida. */
	private MedidorDeQuadros medidor;
	/** O passo de movimento em andamento (andar, correr, olhar; a E1); null parado. */
	private Movimento movimento;
	/** O brilho de antes do primeiro passo "brilho" (o sair o devolve); null sem o passo. */
	private Double brilhoAntes;
	/** O sobrevivencia já mandou o /gamemode. */
	private boolean modoPedido;
	/** O sair ou o entregar já avisou que espera a medida do fundo. */
	private boolean avisouEspera;
	/** O gravar em andamento (o pacote 2 da E1); null sem gravação. */
	private Gravador gravador;
	/** O gravar_som em andamento (o pacote 2 da E1); null sem gravação. */
	private GravadorDeSom somGravado;
	/** O volume de antes de cada categoria que o passo volume mudou (o sair devolve). */
	private final Map<SoundSource, Double> volumesAntes = new EnumMap<>(SoundSource.class);

	private ExecutorRoteiro(List<Passo> passos, Path dir, Path emExecucao) {
		this.passos = passos;
		this.dir = dir;
		this.emExecucao = emExecucao;
		this.limiteMs = Roteiro.limiteMs(passos);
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
			// A pausa automática quando a janela perde o foco: sem o false, o mundo de um jogador para (o dono pode estar usando outra
			// janela) e o roteiro trava. O false do onboardAccessibility chega tarde para a 1ª tela: o construtor do jogo já a escolheu,
			// e o CLIENT_STARTED dispara depois, no run. Numa pasta nova, o que evita a tela de acessibilidade é a linha
			// onboardAccessibility:false no options.txt antes de abrir; com ela à vista, o roteiro cria o mundo do mesmo jeito (a lição
			// a-tela-de-acessibilidade-vem-antes-do-titulo e o doc 05, "Tela de acessibilidade e pausa automática").
			mc.options.onboardAccessibility = false;
			mc.options.pauseOnLostFocus = false;
			atual = new ExecutorRoteiro(passos, dir, emExecucao);
			atual.registrar("roteiro com " + passos.size() + " passos"
					+ (atual.limiteMs != Roteiro.TEMPO_MAXIMO_MS ? "; limite do roteiro: " + atual.limiteMs / 60_000 + " min" : ""));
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
	 * A tecla de correr apertada pela {@link EntradaDoRoteiro} (o correr e o jogador de teste) não conta como teclado do dono.
	 */
	public static void ignorarTecladoEMouse(Minecraft mc) {
		if (atual == null || atual.encerrando) {
			return;
		}
		boolean apertada = false;
		for (KeyMapping tecla : mc.options.keyMappings) {
			apertada |= tecla.isDown() && !(tecla == mc.options.keySprint && EntradaDoRoteiro.correndo());
		}
		KeyMapping.releaseAll();
		mc.mouseHandler.releaseMouse();
		if (apertada && atual.teclasIgnoradas++ == 0) {
			atual.registrar("⚠ teclado ou mouse chegou à janela do jogo: ignorado, o roteiro segue");
		}
	}

	/** O movimento do roteiro (andar, correr, olhar) no começo do tique, depois do {@link #ignorarTecladoEMouse} e antes do jogador. */
	public static void movimentoNoInicioDoTique(Minecraft mc) {
		if (atual != null && !atual.encerrando && atual.movimento != null && mc.player != null) {
			atual.movimento.aplicar(mc, System.nanoTime());
		}
	}

	/** A cada quadro (o começo do desenho do mundo): o giro do olhar anda liso, não aos saltos de tique. */
	public static void aCadaQuadro(Minecraft mc) {
		if (atual != null && !atual.encerrando && atual.movimento != null && atual.movimento.olhar && mc.player != null) {
			atual.movimento.girar(mc.player, System.nanoTime());
		}
	}

	/** Um passo de movimento do roteiro está rodando (o jogador de teste só escreve enquanto isso). */
	static boolean movendo() {
		return atual != null && !atual.encerrando && atual.movimento != null;
	}

	private void tick(Minecraft mc) {
		// o "titulo" (a B1): o clearLevel roda os tiques do cliente até o servidor integrado parar; o roteiro não anda dentro dele
		if (this.voltandoAoTitulo) {
			return;
		}
		if (this.conferirEntrega >= 0) {
			if (this.conferirEntrega-- == 0) {
				this.conferirEntrada(mc);
			}
			return;
		}
		if (this.encerrando || mc.getOverlay() != null) {
			return;
		}
		if (System.currentTimeMillis() - this.inicio > this.limiteMs) {
			this.registrar("TEMPO ESGOTADO (o limite de " + this.limiteMs / 60_000 + " min)");
			this.sair(mc);
			return;
		}
		if (mc.screen instanceof PauseScreen) {
			mc.setScreen(null);
		}
		if (this.medidor != null && this.medidor.coletar(mc)) {
			MedidorDeQuadros m = this.medidor;
			this.medidor = null;
			this.registrar(m.terminar(mc, this.dir, false));
			if (!m.fundo()) {
				this.avancar(m.passo());
			}
		}
		if (this.gravador != null && this.gravador.coletar(mc) && this.gravador.pronto()) {
			Gravador g = this.gravador;
			this.gravador = null;
			this.registrar(g.terminar(mc, false));
			if (!g.fundo()) {
				this.avancar(g.passo());
			}
		}
		if (this.somGravado != null && this.somGravado.pronto()) {
			GravadorDeSom g = this.somGravado;
			this.somGravado = null;
			this.registrar(g.terminar(false));
			if (!g.fundo()) {
				this.avancar(g.passo());
			}
		}
		if (this.movimento != null) {
			this.seguirMovimento(mc);
			if (this.movimento != null) {
				return;
			}
		}
		if (this.medidor != null && !this.medidor.fundo() || this.gravador != null && !this.gravador.fundo()
				|| this.somGravado != null && !this.somGravado.fundo()) {
			return;
		}
		if (this.espera > 0) {
			this.espera--;
			return;
		}
		if (this.indice >= this.passos.size()) {
			if (this.algoNoFundo()) {
				this.esperarFundo();
				return;
			}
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
			case "titulo" -> this.titulo(mc, passo);
			case "histograma" -> this.histograma(passo);
			case "ceu" -> this.ceu(mc, passo);
			case "entidades" -> this.entidades(mc, passo);
			case "usar" -> this.usar(mc, passo);
			case "tela" -> {
				// o Topo do Nether, etapa 5 (03/12/2026): a tela aberta agora (a da vitória), pela classe
				this.registrar("tela " + passo.texto(0) + ": " + (mc.screen == null ? "nenhuma" : mc.screen.getClass().getName()));
				this.avancar(passo);
			}
			case "fechar_tela" -> {
				// o fechar pelo caminho da própria tela (o onClose: a da vitória pede o renascer ao servidor)
				if (mc.screen == null) {
					this.registrar("ERRO fechar_tela: nenhuma tela aberta");
				} else {
					String classe = mc.screen.getClass().getName();
					mc.screen.onClose();
					this.registrar("fechar_tela: " + classe + " fechada; agora " + (mc.screen == null ? "nenhuma" : mc.screen.getClass().getName()));
				}
				this.avancar(passo);
			}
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
			case "medir_fps" -> this.medirFps(mc, passo);
			case "brilho" -> this.brilho(mc, passo);
			case "sobrevivencia" -> this.sobrevivencia(mc, passo);
			case "limite" -> {
				// o limite vale desde o começo do roteiro (lido no construtor); aqui só fica no log onde ele estava
				this.registrar("limite do roteiro: " + passo.inteiro(0) + " min (contados desde o começo do roteiro)");
				this.avancar(passo);
			}
			case "andar", "correr" -> this.andar(mc, passo);
			case "olhar" -> this.olhar(mc, passo);
			case "gravar" -> this.gravar(mc, passo);
			case "gravar_som" -> this.gravarSom(passo);
			case "volume" -> this.volume(mc, passo);
			case "sair" -> {
				if (this.algoNoFundo()) {
					this.esperarFundo();
					return;
				}
				this.sair(mc);
			}
			case "entregar" -> {
				if (this.algoNoFundo()) {
					this.esperarFundo();
					return;
				}
				this.entregar(mc);
			}
			default -> throw new IllegalStateException("ação sem execução: " + passo.acao());
		}
	}

	/** O "titulo" está dentro do clearLevel (o servidor integrado parando): o tique do roteiro espera. */
	private boolean voltandoAoTitulo;

	/**
	 * O passo "titulo" (a B1 da rota nova, 28/11/2026): salva e sai para o título sem fechar o jogo, como o botão "Salvar e sair" (o
	 * PauseScreen: o disconnect, o clearLevel com a tela de salvar, que espera o servidor integrado parar, e o TitleScreen). O "mundo" seguinte
	 * cria ou abre outro mundo na mesma JVM: a prova do mundo de antes preso (o roteiro b1-mundos, com o "histograma").
	 */
	private void titulo(Minecraft mc, Passo passo) {
		this.avancar(passo);
		this.mundoPedido = false;
		if (mc.level == null) {
			return;
		}
		this.registrar("salvando e saindo para o título (o servidor integrado para)");
		this.voltandoAoTitulo = true;
		try {
			mc.level.disconnect();
			mc.clearLevel(new GenericDirtMessageScreen(Component.translatable("menu.savingLevel")));
			mc.setScreen(new TitleScreen());
		} finally {
			this.voltandoAoTitulo = false;
		}
		this.registrar("no título");
		this.espera = 40;
	}

	/**
	 * O passo "histograma NOME" (a B1): o histograma das classes da JVM inteira (o cliente e o servidor integrado), depois de um GC completo,
	 * pelo mesmo comando do jcmd (o GC.class_histogram, pelo MBean DiagnosticCommand), em saida/NOME.txt; no roteiro.log, quantos objetos
	 * vivos há das classes que dizem se o mundo de antes ficou preso.
	 */
	private void histograma(Passo passo) {
		String nome = passo.texto(0);
		try {
			String h = (String) java.lang.management.ManagementFactory.getPlatformMBeanServer().invoke(
					new javax.management.ObjectName("com.sun.management:type=DiagnosticCommand"), "gcClassHistogram",
					new Object[] {new String[0]}, new String[] {String[].class.getName()});
			Files.writeString(this.dir.resolve("saida").resolve(nome + ".txt"), h, StandardCharsets.UTF_8);
			for (String classe : List.of("com.devilsden.ruinas.estrada.Rodovias", "com.devilsden.ruinas.povoado.Povoados",
					"com.devilsden.ruinas.industria.IndustriasDoMundo", "net.minecraft.server.level.ServerLevel",
					"net.minecraft.client.server.IntegratedServer")) {
				long n = 0;
				for (String l : h.split("\\R")) {
					String[] p = l.trim().split("\\s+");
					if (p.length >= 4 && p[3].equals(classe)) {
						n = Long.parseLong(p[1]);
					}
				}
				this.registrar("[histograma] " + nome + ": " + n + " " + classe);
			}
		} catch (Exception e) {
			this.registrar("ERRO no histograma " + nome + ": " + e);
		}
		this.avancar(passo);
	}

	/**
	 * O passo "ceu NOME" (o Topo do Nether, etapa 1, 02/12/2026; a especificação, 7.1): uma linha em saida/NOME.txt com os números do céu e
	 * do ciclo agora. Do cliente: o dayTime, o tod (getTimeOfDay), a claridade (getSkyDarken), a cor do céu na câmera (getSkyColor × 255), a
	 * cor da neblina depois do FogRenderer (a do shader, × 255), as estrelas, o brilho do nascer (nulo?), a altura das nuvens, o tipo da
	 * dimensão e o bioma nos olhos. Do servidor integrado: o escuro inteiro (getSkyDarken), o isDay e a luz do céu no bloco dos pés. A 1ª linha
	 * do arquivo é o cabeçalho.
	 */
	private void ceu(Minecraft mc, Passo passo) {
		String nome = passo.texto(0);
		try {
			ClientLevel nivel = mc.level;
			Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
			float tod = nivel.getTimeOfDay(1.0F);
			Vec3 ceu = nivel.getSkyColor(camera, 1.0F);
			float[] neblina = com.mojang.blaze3d.systems.RenderSystem.getShaderFogColor();
			float[] nascer = nivel.effects().getSunriseColor(tod, 1.0F);
			net.minecraft.core.BlockPos olhos = net.minecraft.core.BlockPos.containing(mc.player.getEyePosition());
			String bioma = nivel.getBiome(olhos).unwrapKey().map(k -> k.location().toString()).orElse("?");
			String servidor = "-\t-\t-";
			net.minecraft.client.server.IntegratedServer integrado = mc.getSingleplayerServer();
			if (integrado != null) {
				net.minecraft.server.level.ServerLevel srv = integrado.overworld();
				net.minecraft.core.BlockPos pes = mc.player.blockPosition();
				int luz = Math.max(0, srv.getBrightness(net.minecraft.world.level.LightLayer.SKY, pes) - srv.getSkyDarken());
				servidor = srv.getSkyDarken() + "\t" + srv.isDay() + "\t" + luz;
			}
			String linha = String.format(Locale.ROOT, "%d\t%.6f\t%.4f\t%.2f\t%.2f\t%.2f\t%.2f\t%.2f\t%.2f\t%.4f\t%s\t%s\t%s\t%s\t%s\t%s%n",
					nivel.getDayTime(), tod, nivel.getSkyDarken(1.0F), ceu.x * 255, ceu.y * 255, ceu.z * 255, neblina[0] * 255, neblina[1] * 255,
					neblina[2] * 255, nivel.getStarBrightness(1.0F), nascer == null ? "nulo" : "cor", nivel.effects().getCloudHeight(),
					nivel.dimensionTypeId().location(), bioma, servidor, nivel.getRainLevel(1.0F) + "/" + nivel.getThunderLevel(1.0F));
			Path arquivo = this.dir.resolve("saida").resolve(nome + ".txt");
			if (!Files.exists(arquivo)) {
				Files.writeString(arquivo, "dayTime\ttod\tclaridade\tceu_r\tceu_g\tceu_b\tneblina_r\tneblina_g\tneblina_b\testrelas\tnascer"
						+ "\tnuvens\ttipo\tbioma\tescuro_srv\tisDay\tluz_ceu\tchuva/trovoada\n", StandardCharsets.UTF_8);
			}
			Files.writeString(arquivo, linha, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
			this.registrar("[ceu] " + nome + ": " + linha.trim());
		} catch (Exception e) {
			this.registrar("ERRO no ceu " + nome + ": " + e);
		}
		this.avancar(passo);
	}

	/**
	 * O passo "entidades NOME" (o Topo do Nether, etapa 2, a revisão de 02/12/2026: "a cidade se vê infestada do ponto?"): o que o CLIENTE
	 * conhece e o que ele desenharia pela distância, por tipo, em saida/NOME.txt. A distância de desenho é a do jogo
	 * ({@code Entity.shouldRender} da câmera: a caixa × 64 × o {@code viewScale}, {@code Entity.java:1516-1532}); o recorte da tela
	 * (o frustum) fica fora: o número é o teto do que se veria girando a câmera. A 1ª linha: a distância de visão efetiva, o
	 * {@code viewScale} e a "Distância das entidades"; depois, por tipo: as conhecidas, as desenháveis, a mais perto e a mais longe (da
	 * câmera, em 3D) e o limite do desenho daquele tipo.
	 */
	private void entidades(Minecraft mc, Passo passo) {
		String nome = passo.texto(0);
		try {
			Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
			Map<String, double[]> porTipo = new java.util.TreeMap<>();
			for (net.minecraft.world.entity.Entity e : mc.level.entitiesForRendering()) {
				if (e == mc.player || !(e instanceof net.minecraft.world.entity.Mob)) {
					continue;
				}
				String tipo = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
				double[] v = porTipo.computeIfAbsent(tipo, t -> new double[] {0, 0, Double.MAX_VALUE, 0, 0});
				double d = Math.sqrt(e.distanceToSqr(cam));
				v[0]++;
				if (e.shouldRender(cam.x, cam.y, cam.z)) {
					v[1]++;
				}
				v[2] = Math.min(v[2], d);
				v[3] = Math.max(v[3], d);
				double caixa = e.getBoundingBox().getSize();
				v[4] = (Double.isNaN(caixa) ? 1.0 : caixa) * 64.0 * net.minecraft.world.entity.Entity.getViewScale();
			}
			StringBuilder b = new StringBuilder();
			b.append(String.format(Locale.ROOT, "# distancia_efetiva=%d viewScale=%.3f entityDistanceScaling=%.2f camera=%.1f %.1f %.1f%n",
					mc.options.getEffectiveRenderDistance(), net.minecraft.world.entity.Entity.getViewScale(),
					mc.options.entityDistanceScaling().get(), cam.x, cam.y, cam.z));
			b.append("tipo\tconhecidas\tdesenhaveis\tmais_perto\tmais_longe\tlimite_do_desenho\n");
			for (Map.Entry<String, double[]> en : porTipo.entrySet()) {
				double[] v = en.getValue();
				b.append(String.format(Locale.ROOT, "%s\t%d\t%d\t%.1f\t%.1f\t%.1f%n", en.getKey(), (int) v[0], (int) v[1], v[2], v[3], v[4]));
			}
			Files.writeString(this.dir.resolve("saida").resolve(nome + ".txt"), b.toString(), StandardCharsets.UTF_8);
			this.registrar("[entidades] " + nome + ": " + b.toString().replace('\n', ' ').replace('\t', ' '));
		} catch (Exception e) {
			this.registrar("ERRO nas entidades " + nome + ": " + e);
		}
		this.avancar(passo);
	}

	private void mundo(Minecraft mc, Passo passo) {
		String nome = passo.texto(0);
		if (!this.mundoPedido) {
			this.mundoPedido = true;
			if (mc.getLevelSource().levelExists(nome)) {
				this.registrar("abrindo o mundo existente '" + nome + "'");
				mc.createWorldOpenFlows().loadLevel(new TitleScreen(), nome);
			} else {
				// a dificuldade do passo (a J1, 26/11/2026) escolhe onde se nasce; o hardcore é a Sobrevivência no Difícil com o hardcore. Sem ela,
				// o mundo de sempre (o Criativo no Normal) com o nascer do jogo, perto da origem: os roteiros de antes não mudam de lugar
				String dificuldade = Roteiro.dificuldade(passo);
				boolean hardcore = "hardcore".equals(dificuldade);
				Difficulty d = dificuldade == null ? Difficulty.NORMAL : switch (dificuldade) {
					case "pacifico" -> Difficulty.PEACEFUL;
					case "facil" -> Difficulty.EASY;
					case "dificil", "hardcore" -> Difficulty.HARD;
					default -> Difficulty.NORMAL;
				};
				if (dificuldade == null) {
					ChaveDoRoteiro.pedirONascerDoJogo();
				}
				this.registrar("criando o mundo '" + nome + "' com a semente " + passo.longo(1)
						+ (dificuldade == null ? " (o nascer do jogo)" : " no modo " + dificuldade));
				LevelSettings ajustes = new LevelSettings(nome, hardcore ? GameType.SURVIVAL : GameType.CREATIVE, hardcore, d, true,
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
			this.registrarONascer(mc);
			this.espera = 40;
			this.avancar(passo);
		}
	}

	/** A linha "[nascer]" do mundo criado nesta sessão (a J1), no log do roteiro, e o bloco onde o jogador entrou. */
	private void registrarONascer(Minecraft mc) {
		var servidor = mc.getSingleplayerServer();
		String r = servidor == null ? null : com.devilsden.ruinas.nascer.NascerPelaDificuldade.resultado(servidor.overworld());
		if (r != null) {
			this.registrar(r);
		}
		this.registrar("o jogador entrou em " + mc.player.blockPosition().toShortString() + ", yaw " + Math.round(mc.player.getYRot()));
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
			InterfaceEscondida.esconder(mc, "foto");
			this.fotoPreparada = true;
			this.espera = 5;
			return;
		}
		// A posição da câmera vai para o log: dá para conferir depois onde cada foto foi tirada.
		this.registrar(String.format("câmera de %s em (%d, %d, %d), yaw %.0f, pitch %.0f", passo.texto(0),
				mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(), mc.player.getYRot(), mc.player.getXRot()));
		Screenshot.grab(mc.gameDirectory, passo.texto(0) + ".png", mc.getMainRenderTarget(),
				mensagem -> this.registrar("foto: " + mensagem.getString()));
		InterfaceEscondida.devolver(mc, "foto");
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

	/** O medir_fps (a E1): começa a medida; sem "fundo" o roteiro espera ela acabar (o tick avança), com "fundo" segue já. */
	private void medirFps(Minecraft mc, Passo passo) {
		if (this.medidor != null) {
			return; // a medida do fundo ainda roda: esta espera ela acabar
		}
		this.medidor = MedidorDeQuadros.comecar(mc, passo);
		this.registrar("medindo os quadros: " + passo.texto(1) + " por " + passo.inteiro(0) + " s"
				+ (this.medidor.fundo() ? " (no fundo: o roteiro segue)" : ""));
		if (this.medidor.fundo()) {
			this.avancar(passo);
		}
	}

	/**
	 * O gravar (o pacote 2 da E1): começa a gravação; sem "fundo" o roteiro espera ela acabar (o tick avança), com "fundo" segue já. Um
	 * gravar no meio de outro espera o de antes acabar.
	 */
	private void gravar(Minecraft mc, Passo passo) {
		if (this.gravador != null) {
			return;
		}
		try {
			this.gravador = Gravador.comecar(mc, passo, this.dir);
		} catch (IOException e) {
			this.registrar("ERRO: o gravar " + passo.texto(1) + " não criou a pasta: " + e);
			this.avancar(passo);
			return;
		}
		this.registrar("gravando: " + passo.texto(1) + " por " + passo.inteiro(0) + " s, " + Roteiro.qpsDoGravar(passo) + " quadros por segundo"
				+ (this.gravador.fundo() ? " (no fundo: o roteiro segue)" : ""));
		if (this.gravador.fundo()) {
			this.avancar(passo);
		}
	}

	/** O gravar_som (o pacote 2 da E1): o trecho do WAV do jogo; sem o WAV, o ERRO com o porquê, e o roteiro segue. */
	private void gravarSom(Passo passo) {
		if (this.somGravado != null) {
			return;
		}
		try {
			this.somGravado = GravadorDeSom.comecar(passo, this.dir);
		} catch (IOException | RuntimeException e) {
			this.registrar("ERRO: o gravar_som " + passo.texto(1) + " não grava: " + e.getMessage());
			this.avancar(passo);
			return;
		}
		this.registrar("gravando o som: " + passo.texto(1) + " por " + passo.inteiro(0) + " s"
				+ (this.somGravado.fundo() ? " (no fundo: o roteiro segue)" : ""));
		if (this.somGravado.fundo()) {
			this.avancar(passo);
		}
	}

	/** O volume (o pacote 2 da E1): o volume de uma categoria de som, de 0 a 1; o primeiro de cada categoria guarda o de antes para o sair. */
	private void volume(Minecraft mc, Passo passo) {
		String nome = Roteiro.categoriaDeSom(passo);
		SoundSource fonte = null;
		for (SoundSource s : SoundSource.values()) {
			if (s.getName().equals(nome)) {
				fonte = s;
			}
		}
		if (fonte == null) {
			throw new IllegalStateException("a categoria de som " + nome + " não existe no jogo");
		}
		OptionInstance<Double> opcao = mc.options.getSoundSourceOptionInstance(fonte);
		double antes = opcao.get();
		this.volumesAntes.putIfAbsent(fonte, antes);
		opcao.set(passo.decimal(1));
		this.registrar(String.format(Locale.ROOT, "volume %s (%s) de %.2f para %.2f", passo.texto(0), nome, antes, opcao.get()));
		this.avancar(passo);
	}

	/** O brilho (a E1): o gamma do jogo, de 0 a 1; o primeiro guarda o de antes para o sair devolver. */
	private void brilho(Minecraft mc, Passo passo) {
		double antes = mc.options.gamma().get();
		if (this.brilhoAntes == null) {
			this.brilhoAntes = antes;
		}
		mc.options.gamma().set(passo.decimal(0));
		this.registrar(String.format(Locale.ROOT, "brilho de %.2f para %.2f", antes, mc.options.gamma().get()));
		this.avancar(passo);
	}

	/** O sobrevivencia (a E1): o /gamemode survival e a espera do modo no cliente; sem ele em 200 tiques, ERRO e o roteiro para. */
	private void sobrevivencia(Minecraft mc, Passo passo) {
		if (!this.modoPedido) {
			this.modoPedido = true;
			mc.player.connection.sendCommand("gamemode survival");
			return;
		}
		if (mc.gameMode != null && mc.gameMode.getPlayerMode() == GameType.SURVIVAL) {
			this.modoPedido = false;
			LocalPlayer j = mc.player;
			this.registrar(String.format(Locale.ROOT, "modo sobrevivência: vida %.0f, comida %d, %s", j.getHealth(),
					j.getFoodData().getFoodLevel(), j.onGround() ? "no chão" : "no ar (cai)"));
			this.avancar(passo);
		} else if (++this.aguardando > ESPERA_DO_MODO) {
			this.modoPedido = false;
			this.registrar("ERRO: o jogador não passou ao modo sobrevivência em " + ESPERA_DO_MODO + " tiques");
			this.sair(mc);
		}
	}

	/**
	 * O usar (o Topo do Nether, etapa 3, 02/12/2026): o clique direito de verdade, pelo cliente ({@code MultiPlayerGameMode.useItemOn}, o
	 * pacote ao servidor), no centro da FACE do bloco X Y Z, com a mão principal (ou a secundária), olhando para o ponto; o balanço do braço
	 * quando o jogo o pede. Sem agachar (agachado, o jogo pula o {@code use} do bloco). A linha no log: o resultado e o item antes e depois.
	 * O alcance (a revisão da etapa 5, 03/12/2026): o servidor descarta EM SILÊNCIO o pacote quando a distância do olho ao CENTRO do bloco
	 * passa de 6 ({@code ServerGamePacketListenerImpl.handleUseItemOn}, l. 1086 do 1.20.1: {@code MAX_INTERACTION_DISTANCE = 6²}), e o
	 * {@code SUCCESS} do cliente é só a previsão dele; o passo então não usa e registra ERRO com a distância medida.
	 */
	private void usar(Minecraft mc, Passo passo) {
		LocalPlayer j = mc.player;
		net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(passo.coordenada(0).resolver(j.getX()), passo.coordenada(1)
				.resolver(j.getY()), passo.coordenada(2).resolver(j.getZ()));
		net.minecraft.core.Direction face = net.minecraft.core.Direction.byName(passo.texto(3));
		net.minecraft.world.InteractionHand mao = passo.args().size() > 4 ? net.minecraft.world.InteractionHand.OFF_HAND
				: net.minecraft.world.InteractionHand.MAIN_HAND;
		Vec3 ponto = Vec3.atCenterOf(pos).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
		Vec3 olho = j.getEyePosition();
		j.setYRot(Rumo.yawPara(ponto.x - olho.x, ponto.z - olho.z));
		j.setXRot(Rumo.pitchValido(Rumo.pitchPara(ponto.x - olho.x, ponto.y - olho.y, ponto.z - olho.z)));
		j.setShiftKeyDown(false);
		String antes = j.getItemInHand(mao).toString();
		double alcance = olho.distanceToSqr(Vec3.atCenterOf(pos));
		if (alcance > 36.0) {
			this.registrar(String.format(Locale.ROOT, "ERRO usar %d %d %d %s: fora do alcance do servidor (%.2f blocos do olho ao centro do bloco, "
					+ "o limite é 6; o servidor descartaria o uso)", pos.getX(), pos.getY(), pos.getZ(), face.getName(), Math.sqrt(alcance)));
			this.avancar(passo);
			return;
		}
		net.minecraft.world.InteractionResult r = mc.gameMode.useItemOn(j, mao, new net.minecraft.world.phys.BlockHitResult(ponto, face, pos,
				false));
		if (r.shouldSwing()) {
			j.swing(mao);
		}
		this.registrar(String.format(Locale.ROOT, "usar %d %d %d %s (%s): %s; na mão antes %s, depois %s", pos.getX(), pos.getY(), pos.getZ(),
				face.getName(), mao == net.minecraft.world.InteractionHand.OFF_HAND ? "secundária" : "principal", r, antes, j.getItemInHand(mao)));
		this.avancar(passo);
	}

	/** O andar e o correr (a E1): a tecla segurada numa direção, ou para um ponto (vira, pula o degrau de 1 bloco e para ao chegar). */
	private void andar(Minecraft mc, Passo passo) {
		LocalPlayer j = mc.player;
		Movimento m = new Movimento(passo, j);
		m.correr = passo.acao().equals("correr");
		m.tiques = Math.max(1, (int) Math.round(passo.decimal(0) * 20));
		if (passo.args().size() == 2) {
			m.tecla = Rumo.tecla(passo.texto(1));
		} else {
			m.alvoX = passo.coordenada(1).resolver(j.getX());
			m.alvoZ = passo.coordenada(2).resolver(j.getZ());
		}
		this.movimento = m;
	}

	/** O olhar (a E1): gira do ângulo de agora até o pedido em SEGUNDOS (0 é na hora). */
	private void olhar(Minecraft mc, Passo passo) {
		LocalPlayer j = mc.player;
		Movimento m = new Movimento(passo, j);
		m.olhar = true;
		if (passo.args().size() == 3) {
			m.yaw1 = Rumo.embrulhar((float) passo.coordenada(1).resolver(j.getYRot()));
			m.pitch1 = Rumo.pitchValido((float) passo.coordenada(2).resolver(j.getXRot()));
		} else {
			Vec3 olho = j.getEyePosition();
			double x = passo.coordenada(1).resolver(j.getX());
			double y = passo.coordenada(2).resolver(j.getY());
			double z = passo.coordenada(3).resolver(j.getZ());
			m.yaw1 = Rumo.yawPara(x - olho.x, z - olho.z);
			m.pitch1 = Rumo.pitchValido(Rumo.pitchPara(x - olho.x, y - olho.y, z - olho.z));
		}
		m.duracaoNs = Math.round(passo.decimal(0) * 1e9);
		if (m.duracaoNs <= 0) {
			m.girar(j, m.inicioNs);
			this.registrar(String.format(Locale.ROOT, "olhar: yaw %.1f, pitch %.1f", j.getYRot(), j.getXRot()));
			this.avancar(passo);
			return;
		}
		this.movimento = m;
	}

	/** O fim de cada tique com um movimento: conta o tempo, e no fim escreve onde o jogador chegou e avança. */
	private void seguirMovimento(Minecraft mc) {
		Movimento m = this.movimento;
		LocalPlayer j = mc.player;
		if (j == null) {
			this.movimento = null;
			this.registrar("ERRO: o jogador sumiu no meio do " + m.passo.acao());
			this.sair(mc);
			return;
		}
		m.feitos++;
		boolean acabou = m.olhar ? System.nanoTime() >= m.inicioNs + m.duracaoNs : m.chegou || m.feitos >= m.tiques;
		if (!acabou) {
			return;
		}
		this.movimento = null;
		if (m.olhar) {
			m.girar(j, m.inicioNs + m.duracaoNs);
			this.registrar(String.format(Locale.ROOT, "olhar: yaw %.1f, pitch %.1f em %.2f s", j.getYRot(), j.getXRot(), m.duracaoNs / 1e9));
		} else {
			EntradaDoRoteiro.soltar(mc);
			double dx = j.getX() - m.x0;
			double dz = j.getZ() - m.z0;
			double distancia = Math.sqrt(dx * dx + dz * dz);
			double segundos = m.feitos / 20.0;
			String destino = m.tecla != null ? m.passo.texto(1)
					: String.format(Locale.ROOT, "para (%.1f, %.1f): %s", m.alvoX, m.alvoZ, m.chegou ? "chegou"
							: String.format(Locale.ROOT, "parou a %.1f blocos", Math.hypot(m.alvoX - j.getX(), m.alvoZ - j.getZ())));
			this.registrar(String.format(Locale.ROOT, "%s %s: de (%.1f, %.1f, %.1f) a (%.1f, %.1f, %.1f), %.1f blocos em %.2f s (%.2f blocos/s)",
					m.passo.acao(), destino, m.x0, m.y0, m.z0, j.getX(), j.getY(), j.getZ(), distancia, segundos, distancia / segundos));
		}
		this.avancar(m.passo);
	}

	/** O medir_fps, o gravar ou o gravar_som ainda rodam (no fundo). */
	private boolean algoNoFundo() {
		return this.medidor != null || this.gravador != null || this.somGravado != null;
	}

	/** O sair, o entregar e o fim do roteiro esperam o que roda no fundo acabar (avisam uma vez). */
	private void esperarFundo() {
		if (!this.avisouEspera) {
			this.avisouEspera = true;
			List<String> rodando = new ArrayList<>();
			if (this.medidor != null) {
				rodando.add("o medir_fps " + this.medidor.nome());
			}
			if (this.gravador != null) {
				rodando.add("o gravar " + this.gravador.nome());
			}
			if (this.somGravado != null) {
				rodando.add("o gravar_som " + this.somGravado.nome());
			}
			this.registrar("esperando " + String.join(" e ", rodando) + " (no fundo) acabar");
		}
	}

	/**
	 * Termina o roteiro sem fechar o jogo: o teclado e o mouse voltam ao dono (o jogo aberto à mão). Como o {@code sair} antes de soltar a
	 * entrada, desliga o jogador de teste (a revisão independente da Alpha, 21/11/2026: ligado, ele seguia fugindo e batendo sozinho e
	 * tomando o teclado do dono a cada tique, e o CSV crescia); o brilho e os volumes ficam como o roteiro pôs (a noite do dono, o
	 * {@code alpha-v5-dono}, entrega com o brilho 0.5 de propósito). Dois segundos depois, o log confere que a entrada do jogador é o teclado do
	 * dono.
	 */
	private void entregar(Minecraft mc) {
		this.encerrando = true;
		this.movimento = null;
		EntradaDoRoteiro.soltar(mc);
		JogadorDeTeste.fechar(mc);
		this.conferirEntrega = CONFERENCIA_DA_ENTREGA;
		String fica = this.brilhoAntes == null && this.volumesAntes.isEmpty() ? ""
				: String.format(Locale.ROOT, " (o brilho em %.2f e os volumes ficam como o roteiro pôs)", mc.options.gamma().get());
		this.registrar("roteiro entregue ao dono: o jogo segue aberto" + fica);
		try {
			Files.move(this.emExecucao, this.dir.resolve("roteiro.feito.txt"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			DevilsDenDev.LOGGER.warn("[roteiro] não deu para marcar o roteiro como feito", e);
		}
	}

	/** A conferência do entregar: a entrada do jogador é o teclado do dono (o {@code KeyboardInput} do jogo), não a do roteiro. */
	private void conferirEntrada(Minecraft mc) {
		LocalPlayer j = mc.player;
		String segundos = CONFERENCIA_DA_ENTREGA / 20 + " s depois do entregar";
		if (j == null) {
			this.registrar(segundos + ": sem jogador para conferir a entrada");
		} else if (j.input instanceof KeyboardInput) {
			this.registrar(segundos + ": a entrada do jogador é o teclado do dono (o KeyboardInput do jogo)");
		} else {
			this.registrar("ERRO: " + segundos + ", a entrada do jogador é " + j.input.getClass().getSimpleName()
					+ ": o teclado do dono não chega ao jogador");
		}
	}

	private void sair(Minecraft mc) {
		this.encerrando = true;
		if (this.medidor != null) {
			this.registrar(this.medidor.terminar(mc, this.dir, true));
			this.medidor = null;
		}
		if (this.gravador != null) {
			this.registrar(this.gravador.terminar(mc, true));
			this.gravador = null;
		}
		if (this.somGravado != null) {
			this.registrar(this.somGravado.terminar(true));
			this.somGravado = null;
		}
		this.movimento = null;
		EntradaDoRoteiro.soltar(mc);
		JogadorDeTeste.fechar(mc);
		if (this.brilhoAntes != null) {
			mc.options.gamma().set(this.brilhoAntes);
			this.registrar(String.format(Locale.ROOT, "o brilho de volta a %.2f", this.brilhoAntes));
		}
		this.volumesAntes.forEach((fonte, v) -> {
			mc.options.getSoundSourceOptionInstance(fonte).set(v);
			this.registrar(String.format(Locale.ROOT, "o volume de %s de volta a %.2f", fonte.getName(), v));
		});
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
		this.avisouEspera = false;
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

	/**
	 * Um passo de movimento em andamento (a E1). O andar e o correr pedem a entrada a cada começo de tique (a {@link EntradaDoRoteiro});
	 * o olhar gira a cada quadro, pela fração do tempo passado, e no começo de cada tique também (sem quadro, o giro não para).
	 */
	private static final class Movimento {
		final Passo passo;
		final double x0;
		final double y0;
		final double z0;
		final float yaw0;
		final float pitch0;
		final long inicioNs = System.nanoTime();
		int tiques;
		int feitos;
		boolean correr;
		/** A direção da tecla ({frente, lado}); null no movimento para um ponto. */
		float[] tecla;
		double alvoX;
		double alvoZ;
		boolean chegou;
		boolean olhar;
		float yaw1;
		float pitch1;
		long duracaoNs;

		Movimento(Passo passo, LocalPlayer j) {
			this.passo = passo;
			this.x0 = j.getX();
			this.y0 = j.getY();
			this.z0 = j.getZ();
			this.yaw0 = j.getYRot();
			this.pitch0 = j.getXRot();
		}

		void aplicar(Minecraft mc, long agora) {
			LocalPlayer j = mc.player;
			if (this.olhar) {
				this.girar(j, agora);
				return;
			}
			if (this.tecla != null) {
				EntradaDoRoteiro.pedir(mc, this.tecla[0], this.tecla[1], false, this.correr);
				return;
			}
			double dx = this.alvoX - j.getX();
			double dz = this.alvoZ - j.getZ();
			if (this.chegou || dx * dx + dz * dz <= CHEGADA * CHEGADA) {
				this.chegou = true;
				EntradaDoRoteiro.pedir(mc, 0, 0, false, false);
				return;
			}
			float yaw = Rumo.yawPara(dx, dz);
			j.setYRot(yaw);
			boolean pular = j.onGround() && (j.horizontalCollision || JogadorDeTeste.degrau(mc.level, j, Rumo.adiante(yaw)));
			EntradaDoRoteiro.pedir(mc, 1, 0, pular, this.correr);
		}

		void girar(LocalPlayer j, long agora) {
			float f = this.duracaoNs <= 0 ? 1 : Math.min(1.0F, Math.max(0.0F, (agora - this.inicioNs) / (float) this.duracaoNs));
			j.setYRot(Rumo.girarYaw(this.yaw0, this.yaw1, f));
			j.setXRot(Rumo.girarPitch(this.pitch0, this.pitch1, f));
		}
	}
}
