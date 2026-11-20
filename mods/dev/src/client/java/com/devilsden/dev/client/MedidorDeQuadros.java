package com.devilsden.dev.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;

import com.devilsden.dev.roteiro.Passo;
import com.devilsden.dev.roteiro.Quadros;
import com.devilsden.dev.roteiro.Roteiro;
import com.mojang.blaze3d.platform.GlUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.util.FrameTimer;

/**
 * O passo {@code medir_fps SEGUNDOS NOME [jogador] [fundo]} (a E1 da Alpha, 19/11/2026): o tempo de cada quadro do cliente, lido do
 * {@code FrameTimer} do jogo, o mesmo do gráfico do F3 ({@code Minecraft.runTick} guarda nele o intervalo entre o fim de um quadro e o do
 * seguinte: o tique, o desenho, a troca da tela, a espera do VSync e a do teto). O anel do jogo guarda 240 quadros; a medida o lê a cada
 * tique (20 por segundo), então só perderia quadro acima de ~4.800 FPS.
 * <p>
 * Sem opção, a medida é LIVRE: o VSync desligado e o teto no "ilimitado" (260) durante ela, para medir a folga da máquina, e as duas
 * opções voltam ao que eram no fim. Com {@code jogador}, as opções ficam como estão (o padrão do jogo: o VSync e 120).
 * <p>
 * As saídas, em {@code saida/NOME/}: o {@code quadros.csv} (um quadro por linha) e o {@code resumo.csv} (uma linha com a conta do
 * {@link Quadros} e o que valeu na medida: a janela, as opções, a posição, a hora, os chunks desenhados, a placa). O formato está no doc 05.
 */
final class MedidorDeQuadros {
	/** O teto "ilimitado" das opções do jogo ({@code Options.UNLIMITED_FRAMERATE_CUTOFF}). */
	private static final int SEM_TETO = Options.UNLIMITED_FRAMERATE_CUTOFF;
	private static final String CABECALHO_DO_RESUMO = "nome,modo,segundos_pedidos,segundos_medidos,quadros,fps_medio,mediana_ms,p95_ms,p99_ms,"
			+ "lento1_ms,fps_lento1,pior_ms,cortada,largura,altura,tela_cheia,vsync,teto_fps,distancia,simulacao,graficos,nuvens,x,y,z,yaw,pitch,"
			+ "hora_do_dia,chunks_desenhados,entidades,placa,data";

	private final Passo passo;
	private final String nome;
	private final int segundos;
	private final boolean livre;
	private final boolean fundo;
	private final long fimNs;
	private final boolean vsyncAntes;
	private final int tetoAntes;
	private long[] nanos = new long[8192];
	private int n;
	private int lido;

	private MedidorDeQuadros(Minecraft mc, Passo passo) {
		this.passo = passo;
		this.nome = passo.texto(1);
		this.segundos = passo.inteiro(0);
		this.livre = !Roteiro.temOpcao(passo, "jogador");
		this.fundo = Roteiro.temOpcao(passo, "fundo");
		this.vsyncAntes = mc.options.enableVsync().get();
		this.tetoAntes = mc.options.framerateLimit().get();
		if (this.livre) {
			mc.options.enableVsync().set(false);
			mc.options.framerateLimit().set(SEM_TETO);
		}
		this.lido = mc.getFrameTimer().getLogEnd();
		this.fimNs = System.nanoTime() + this.segundos * 1_000_000_000L;
	}

	static MedidorDeQuadros comecar(Minecraft mc, Passo passo) {
		return new MedidorDeQuadros(mc, passo);
	}

	Passo passo() {
		return this.passo;
	}

	String nome() {
		return this.nome;
	}

	boolean fundo() {
		return this.fundo;
	}

	/** Lê os quadros novos do anel do jogo; true quando os segundos pedidos passaram. */
	boolean coletar(Minecraft mc) {
		FrameTimer ft = mc.getFrameTimer();
		long[] log = ft.getLog();
		int fim = ft.getLogEnd();
		while (this.lido != fim) {
			if (this.n == this.nanos.length) {
				this.nanos = Arrays.copyOf(this.nanos, this.n * 2);
			}
			this.nanos[this.n++] = log[this.lido];
			this.lido = ft.wrapIndex(this.lido + 1);
		}
		return System.nanoTime() >= this.fimNs;
	}

	/**
	 * Fecha a medida: lê o resto, devolve as opções, escreve os dois arquivos e devolve a linha do log. {@code cortada}: a rodada acabou antes
	 * (o TEMPO ESGOTADO, um erro); o resumo diz.
	 */
	String terminar(Minecraft mc, Path dir, boolean cortada) {
		this.coletar(mc);
		boolean vsync = mc.options.enableVsync().get();
		int teto = mc.options.framerateLimit().get();
		if (this.livre) {
			mc.options.enableVsync().set(this.vsyncAntes);
			mc.options.framerateLimit().set(this.tetoAntes);
		}
		Quadros.Resumo r = Quadros.resumir(this.nanos, this.n);
		String modo = this.livre ? "livre" : "jogador";
		String opcoes = (vsync ? "VSync" : "sem VSync") + ", " + (teto >= SEM_TETO ? "sem teto" : "teto " + teto);
		String janela = mc.getWindow().getWidth() + "x" + mc.getWindow().getHeight() + (mc.getWindow().isFullscreen() ? " tela cheia" : "");
		try {
			Path pasta = dir.resolve("saida").resolve(this.nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("quadros.csv"), this.quadrosCsv(), StandardCharsets.UTF_8);
			Files.writeString(pasta.resolve("resumo.csv"), CABECALHO_DO_RESUMO + "\n" + this.linhaDoResumo(mc, r, modo, vsync, teto, cortada) + "\n",
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			return "ERRO: o medir_fps " + this.nome + " não gravou a saída: " + e;
		}
		if (r.vazio()) {
			return "ERRO: o medir_fps " + this.nome + " não mediu nenhum quadro (" + modo + ", " + opcoes + ")";
		}
		return String.format(Locale.ROOT,
				"medir_fps %s (%s: %s; %s)%s: %d quadros em %.1f s; FPS médio %.1f; mediana %.2f ms; p95 %.2f ms; p99 %.2f ms; "
						+ "1%% mais lento %.2f ms (FPS %.1f); pior %.1f ms",
				this.nome, modo, opcoes, janela, cortada ? " CORTADA" : "", r.quadros(), r.segundos(), r.fpsMedio(), r.medianaMs(), r.p95Ms(),
				r.p99Ms(), r.lento1Ms(), r.fpsLento1(), r.piorMs());
	}

	private String quadrosCsv() {
		StringBuilder sb = new StringBuilder(this.n * 24 + 32).append("quadro,inicio_ms,ms\n");
		long inicio = 0;
		for (int i = 0; i < this.n; i++) {
			sb.append(i + 1).append(',').append(String.format(Locale.ROOT, "%.3f", inicio / 1e6)).append(',')
					.append(String.format(Locale.ROOT, "%.3f", this.nanos[i] / 1e6)).append('\n');
			inicio += this.nanos[i];
		}
		return sb.toString();
	}

	private String linhaDoResumo(Minecraft mc, Quadros.Resumo r, String modo, boolean vsync, int teto, boolean cortada) {
		var p = mc.player;
		var nivel = mc.level;
		return String.join(",",
				this.nome, modo, String.valueOf(this.segundos), f(r.segundos(), 3), String.valueOf(r.quadros()), f(r.fpsMedio(), 2),
				f(r.medianaMs(), 3), f(r.p95Ms(), 3), f(r.p99Ms(), 3), f(r.lento1Ms(), 3), f(r.fpsLento1(), 2), f(r.piorMs(), 3),
				cortada ? "sim" : "nao",
				String.valueOf(mc.getWindow().getWidth()), String.valueOf(mc.getWindow().getHeight()), mc.getWindow().isFullscreen() ? "sim" : "nao",
				vsync ? "sim" : "nao", teto >= SEM_TETO ? "ilimitado" : String.valueOf(teto),
				String.valueOf(mc.options.renderDistance().get()), String.valueOf(mc.options.simulationDistance().get()),
				mc.options.graphicsMode().get().name().toLowerCase(Locale.ROOT), mc.options.cloudStatus().get().name().toLowerCase(Locale.ROOT),
				p == null ? "" : f(p.getX(), 1), p == null ? "" : f(p.getY(), 1), p == null ? "" : f(p.getZ(), 1),
				p == null ? "" : f(p.getYRot(), 1), p == null ? "" : f(p.getXRot(), 1),
				nivel == null ? "" : String.valueOf(nivel.getDayTime() % 24000L),
				String.valueOf(mc.levelRenderer.countRenderedChunks()), nivel == null ? "" : String.valueOf(nivel.getEntityCount()),
				GlUtil.getRenderer().replace(',', ' ').replace('"', ' '),
				LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
	}

	private static String f(double v, int casas) {
		return String.format(Locale.ROOT, "%." + casas + "f", v);
	}
}
