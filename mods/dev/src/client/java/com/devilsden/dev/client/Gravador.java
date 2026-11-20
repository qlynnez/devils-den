package com.devilsden.dev.client;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import com.devilsden.dev.roteiro.Captura;
import com.devilsden.dev.roteiro.Passo;
import com.devilsden.dev.roteiro.Roteiro;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;

/**
 * O passo {@code gravar SEGUNDOS NOME [QPS] [interface] [fundo]} (o pacote 2 da E1 da Alpha, 20/11/2026): os quadros do jogo por SEGUNDOS,
 * QPS por segundo (20 sem dizer: um por tique), em {@code saida/NOME/quadros/NNNNN.png}, com a hora de cada um no {@code gravar.csv}; o
 * {@code lab/captura.py} junta o vídeo ({@code video.mp4}, com o som do trecho quando o jogo grava o WAV), faz a folha de 12 quadros e
 * apaga os PNG.
 * <p>
 * O quadro é o do {@code Screenshot.takeScreenshot} do jogo (o mesmo da {@code foto}): a textura do quadro principal lida da placa num tique
 * (o último quadro desenhado). Só a leitura fica na linha do desenho (o tempo dela vai no CSV: é o peso da captura no FPS); o resto (o
 * espelho de cima para baixo, a redução para 960 de largura e o PNG) vai aos 2 trabalhadores do fundo ({@link FundoDaCaptura}). Sem a
 * opção {@code interface}, a interface fica escondida desde 2 tiques antes do 1º quadro. Com a fila do fundo cheia (24 quadros), o quadro
 * se perde e se conta.
 */
final class Gravador {
	private static final int FILA_MAXIMA = 24;
	/** Os tiques entre esconder a interface e o 1º quadro (o quadro do tique já foi desenhado antes: o seguinte sai sem ela). */
	private static final int TIQUES_ANTES = 2;
	/** No {@code sair}, o fundo tem até isto para acabar os PNG da fila. */
	private static final long ESPERA_NO_SAIR_MS = 15_000;
	private static final String CABECALHO_DO_RESUMO = "nome,segundos_pedidos,segundos_medidos,qps_pedido,quadros,perdidos,vagas_puladas,"
			+ "falhas,janela_largura,janela_altura,fator,png_largura,png_altura,leitura_ms_mediana,leitura_ms_p95,leitura_ms_pior,png_ms_mediana,"
			+ "png_mb,interface,som,som_segundos,cortada,data";

	private final Passo passo;
	private final String nome;
	private final int segundos;
	private final int qps;
	private final boolean fundo;
	private final boolean comInterface;
	private final Path pasta;
	private final Path pastaDosQuadros;
	private final StringBuilder csv = new StringBuilder("quadro,tempo_ms,leitura_ms,arquivo\n");
	private final List<Double> leituras = new ArrayList<>();
	private final ConcurrentLinkedQueue<Double> pngMs = new ConcurrentLinkedQueue<>();
	private final AtomicInteger naFila = new AtomicInteger();
	private final AtomicLong bytes = new AtomicLong();
	private final AtomicInteger falhas = new AtomicInteger();
	private volatile String erroDoFundo;
	private int espera = TIQUES_ANTES;
	private long inicioNs = -1;
	private long fimNs;
	private long ultimaVaga = -1;
	private int quadros;
	private int perdidos;
	private long puladas;
	private int largura;
	private int altura;
	private int fator = 1;
	private boolean acabou;
	private TrechoDeSom som;
	private String semSom;

	private Gravador(Minecraft mc, Passo passo, Path dir) throws IOException {
		this.passo = passo;
		this.nome = passo.texto(1);
		this.segundos = passo.inteiro(0);
		this.qps = Roteiro.qpsDoGravar(passo);
		this.fundo = Roteiro.temOpcao(passo, "fundo");
		this.comInterface = Roteiro.temOpcao(passo, "interface");
		this.pasta = dir.resolve("saida").resolve(this.nome);
		this.pastaDosQuadros = this.pasta.resolve("quadros");
		limparDeAntes(this.pasta);
		Files.createDirectories(this.pastaDosQuadros);
		if (!this.comInterface) {
			InterfaceEscondida.esconder(mc, this);
		}
	}

	static Gravador comecar(Minecraft mc, Passo passo, Path dir) throws IOException {
		return new Gravador(mc, passo, dir);
	}

	/** O que uma gravação de antes com o mesmo nome deixou (os PNG, o vídeo, a folha, o som): a pasta nova não mistura as duas. */
	private static void limparDeAntes(Path pasta) throws IOException {
		Path quadros = pasta.resolve("quadros");
		if (Files.isDirectory(quadros)) {
			try (DirectoryStream<Path> pngs = Files.newDirectoryStream(quadros, "*.png")) {
				for (Path p : pngs) {
					Files.delete(p);
				}
			}
		}
		for (String velho : List.of("gravar.csv", "gravar_resumo.csv", "video.mp4", "folha.png", "som.wav", "som.csv")) {
			Files.deleteIfExists(pasta.resolve(velho));
		}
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

	/** A cada tique: tira o quadro quando a vaga dele chega; true quando os segundos acabaram. */
	boolean coletar(Minecraft mc) {
		if (this.acabou) {
			return true;
		}
		long agora = System.nanoTime();
		if (this.inicioNs < 0) {
			if (this.espera-- > 0) {
				return false;
			}
			this.inicioNs = agora;
			this.fimNs = agora + this.segundos * 1_000_000_000L;
			try {
				this.som = TrechoDeSom.comecar(this.pasta.resolve("som.wav"), this.segundos);
			} catch (IOException | RuntimeException e) {
				this.semSom = e.getMessage();
			}
		}
		if (agora >= this.fimNs) {
			this.parar(mc);
			return true;
		}
		long vaga = Captura.vaga(agora - this.inicioNs, this.qps);
		if (vaga > this.ultimaVaga) {
			if (this.ultimaVaga >= 0) {
				this.puladas += vaga - this.ultimaVaga - 1;
			}
			this.ultimaVaga = vaga;
			this.tirar(mc, agora);
		}
		return false;
	}

	private void parar(Minecraft mc) {
		this.acabou = true;
		if (!this.comInterface) {
			InterfaceEscondida.devolver(mc, this);
		}
	}

	/** Lê o último quadro desenhado da placa (na linha do desenho) e manda o resto ao fundo. */
	private void tirar(Minecraft mc, long agora) {
		if (this.naFila.get() >= FILA_MAXIMA) {
			this.perdidos++;
			return;
		}
		long t0 = System.nanoTime();
		RenderTarget alvo = mc.getMainRenderTarget();
		int w = alvo.width;
		int h = alvo.height;
		NativeImage imagem = new NativeImage(w, h, false);
		RenderSystem.bindTexture(alvo.getColorTextureId());
		imagem.downloadTexture(0, false);
		double ms = (System.nanoTime() - t0) / 1e6;
		this.leituras.add(ms);
		this.quadros++;
		String arquivo = String.format(Locale.ROOT, "%05d.png", this.quadros);
		this.csv.append(this.quadros).append(',').append(f((agora - this.inicioNs) / 1e6, 1)).append(',').append(f(ms, 2)).append(",quadros/")
				.append(arquivo).append('\n');
		this.largura = w;
		this.altura = h;
		this.fator = Captura.fator(w);
		int k = this.fator;
		Path destino = this.pastaDosQuadros.resolve(arquivo);
		this.naFila.incrementAndGet();
		FundoDaCaptura.executar(() -> {
			try {
				long p0 = System.nanoTime();
				int[] abgr;
				try {
					abgr = imagem.getPixelsRGBA();
				} finally {
					imagem.close();
				}
				BufferedImage png = new BufferedImage(w / k, h / k, BufferedImage.TYPE_INT_RGB);
				int[] rgb = Captura.reduzir(abgr, w, h, k);
				System.arraycopy(rgb, 0, ((DataBufferInt) png.getRaster().getDataBuffer()).getData(), 0, rgb.length);
				escreverPng(png, destino);
				this.bytes.addAndGet(Files.size(destino));
				this.pngMs.add((System.nanoTime() - p0) / 1e6);
			} catch (Throwable t) {
				this.falhas.incrementAndGet();
				this.erroDoFundo = t.toString();
			} finally {
				this.naFila.decrementAndGet();
			}
		});
	}

	/** O PNG com a compressão rápida (o deflate fraco: ~1 MB por quadro de 960 × 600, apagado depois do vídeo). */
	private static void escreverPng(BufferedImage imagem, Path destino) throws IOException {
		ImageWriter escritor = ImageIO.getImageWritersByFormatName("png").next();
		try (ImageOutputStream saida = ImageIO.createImageOutputStream(destino.toFile())) {
			ImageWriteParam p = escritor.getDefaultWriteParam();
			if (p.canWriteCompressed()) {
				p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
				p.setCompressionQuality(0.85F);
			}
			escritor.setOutput(saida);
			escritor.write(null, new IIOImage(imagem, null, null), p);
		} finally {
			escritor.dispose();
		}
	}

	/** Os segundos acabaram, a fila do fundo esvaziou e o trecho do som (se há) foi copiado. */
	boolean pronto() {
		return this.acabou && this.naFila.get() == 0 && (this.som == null || this.som.pronto());
	}

	/**
	 * Fecha a gravação: escreve o {@code gravar.csv} e o {@code gravar_resumo.csv} e devolve a linha do log. {@code cortada}: o roteiro
	 * acabou antes (o TEMPO ESGOTADO, um erro): espera a fila do fundo (até 15 s) e corta o som no que houver.
	 */
	String terminar(Minecraft mc, boolean cortada) {
		if (!this.acabou) {
			this.parar(mc);
		}
		if (cortada) {
			long limite = System.currentTimeMillis() + ESPERA_NO_SAIR_MS;
			while (this.naFila.get() > 0 && System.currentTimeMillis() < limite) {
				try {
					Thread.sleep(20);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					break;
				}
			}
			if (this.som != null) {
				this.som.cortar();
			}
		}
		if (this.som != null) {
			this.som.escreverCsv(this.nome);
		}
		double medidos = this.inicioNs < 0 ? 0 : (Math.min(System.nanoTime(), this.fimNs) - this.inicioNs) / 1e9;
		List<Double> pngs = new ArrayList<>(this.pngMs);
		int w2 = this.largura / this.fator;
		int h2 = this.altura / this.fator;
		String somNoCsv = this.som == null ? "nao" : this.som.erro() == null ? "sim" : "erro";
		String linha = String.join(",", this.nome, String.valueOf(this.segundos), f(medidos, 3), String.valueOf(this.qps),
				String.valueOf(this.quadros), String.valueOf(this.perdidos), String.valueOf(this.puladas), String.valueOf(this.falhas.get()),
				String.valueOf(this.largura), String.valueOf(this.altura), String.valueOf(this.fator), String.valueOf(w2), String.valueOf(h2),
				f(percentil(this.leituras, 50), 2), f(percentil(this.leituras, 95), 2), f(percentil(this.leituras, 100), 2),
				f(percentil(pngs, 50), 1), f(this.bytes.get() / 1e6, 1), this.comInterface ? "sim" : "nao", somNoCsv,
				this.som == null ? "" : f(this.som.segundos(), 3), cortada ? "sim" : "nao",
				LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
		String erroDeEscrita = null;
		try {
			Files.writeString(this.pasta.resolve("gravar.csv"), this.csv.toString(), StandardCharsets.UTF_8);
			Files.writeString(this.pasta.resolve("gravar_resumo.csv"), CABECALHO_DO_RESUMO + "\n" + linha + "\n", StandardCharsets.UTF_8);
		} catch (IOException e) {
			erroDeEscrita = e.toString();
		}
		String somNoLog = this.som != null ? this.som.resumo() : "sem o som (" + this.semSom + ")";
		if (this.quadros == 0 || this.falhas.get() == this.quadros || erroDeEscrita != null) {
			return "ERRO: o gravar " + this.nome + " não gravou nenhum quadro" + (cortada ? " (CORTADO)" : "")
					+ (erroDeEscrita != null ? "; o CSV: " + erroDeEscrita : "") + (this.erroDoFundo != null ? "; o fundo: " + this.erroDoFundo : "");
		}
		return String.format(Locale.ROOT,
				"gravar %s%s: %d quadros em %.1f s (%d por segundo pedidos; %d perdidos, %d vagas puladas, %d falhas), %dx%d de %dx%d; "
						+ "a leitura na linha do desenho: mediana %.2f ms, p95 %.2f ms, pior %.1f ms; o PNG no fundo %.0f ms (%.0f MB); %s%s",
				this.nome, cortada ? " CORTADO" : "", this.quadros, medidos, this.qps, this.perdidos, this.puladas, this.falhas.get(), w2, h2,
				this.largura, this.altura, percentil(this.leituras, 50), percentil(this.leituras, 95), percentil(this.leituras, 100),
				percentil(pngs, 50), this.bytes.get() / 1e6, somNoLog, this.erroDoFundo != null ? "; o fundo: " + this.erroDoFundo : "");
	}

	/** O percentil pelo posto mais perto (100 é o pior; 0 sem amostra). */
	private static double percentil(List<Double> amostras, int p) {
		if (amostras.isEmpty()) {
			return 0;
		}
		List<Double> o = new ArrayList<>(amostras);
		o.sort(null);
		int i = (int) Math.ceil(p / 100.0 * o.size()) - 1;
		return o.get(Math.max(0, Math.min(o.size() - 1, i)));
	}

	private static String f(double v, int casas) {
		return String.format(Locale.ROOT, "%." + casas + "f", v);
	}
}
