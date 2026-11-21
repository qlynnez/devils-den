package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.noite.JanelaDaNoite;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import org.jetbrains.annotations.Nullable;

/**
 * O MEDIDOR DO TIQUE DO SERVIDOR (a V5, pacote 2, a calibração, 20/11/2026; a família dev-v5; o pedido da V5, 4.P2.5: o custo do tique com 5
 * criaturas numa metrópole de noite, contra o sem criatura, com a máquina sozinha). {@code /dd criatura tique SEGUNDOS NOME}: de um
 * {@code START_SERVER_TICK} ao {@code END_SERVER_TICK} seguinte, o tempo de cada tique do servidor (o {@code tickServer} inteiro: os mundos,
 * as entidades, os chunks, o diretor), por SEGUNDOS; no fim, {@code saida/NOME/tique.csv} (uma linha por tique: o número, os ms e as criaturas
 * vivas carregadas) e {@code saida/NOME/tique_resumo.csv} (a média, a mediana, o p95, o p99, o pior, as criaturas, as entidades, o lugar, o
 * relógio). No cliente, o servidor integrado tem o fio dele: o desenho do cliente não entra na conta, mas a máquina carregada entra (por isso a
 * trava {@code maquina-sozinha}). O roteiro espera os SEGUNDOS depois do comando.
 */
final class MedidorDoTique {
	private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
	private static boolean ganchos;
	@Nullable
	private static Medida atual;

	/** Uma medida em curso. */
	static final class Medida {
		final String nome;
		final Path pasta;
		final int tiquesPedidos;
		final List<long[]> linhas = new ArrayList<>();
		long inicio = -1;
		long numero;

		Medida(String nome, Path pasta, int tiquesPedidos) {
			this.nome = nome;
			this.pasta = pasta;
			this.tiquesPedidos = tiquesPedidos;
		}
	}

	private MedidorDoTique() {
	}

	/** Começa a medida (a anterior em curso é jogada fora). */
	static synchronized String comecar(MinecraftServer servidor, String nome, int segundos) {
		if (!ganchos) {
			ganchos = true;
			ServerTickEvents.START_SERVER_TICK.register(MedidorDoTique::antes);
			ServerTickEvents.END_SERVER_TICK.register(MedidorDoTique::depois);
		}
		Path pasta = servidor.getServerDirectory().toPath().resolve("saida").resolve(nome);
		String jogada = atual != null ? " (a medida " + atual.nome + " em curso foi jogada fora)" : "";
		atual = new Medida(nome, pasta, segundos * 20);
		return "a medida do tique " + nome + " por " + segundos + " s" + jogada;
	}

	private static synchronized void antes(MinecraftServer servidor) {
		if (atual != null) {
			atual.inicio = System.nanoTime();
		}
	}

	private static synchronized void depois(MinecraftServer servidor) {
		Medida m = atual;
		if (m == null || m.inicio < 0) {
			return;
		}
		long ns = System.nanoTime() - m.inicio;
		m.inicio = -1;
		m.numero++;
		// as criaturas contadas a cada 20 tiques (contar a cada tique pesaria na própria medida)
		long criaturas = m.numero % 20 == 1 || m.linhas.isEmpty() ? criaturas(servidor) : m.linhas.get(m.linhas.size() - 1)[2];
		m.linhas.add(new long[] { m.numero, ns, criaturas });
		if (m.linhas.size() >= m.tiquesPedidos) {
			atual = null;
			escrever(servidor, m);
		}
	}

	static long criaturas(MinecraftServer servidor) {
		long n = 0;
		for (Entity e : servidor.overworld().getAllEntities()) {
			if (e instanceof CriaturaDoVirus c && !c.isRemoved()) {
				n++;
			}
		}
		return n;
	}

	static void escrever(MinecraftServer servidor, Medida m) {
		double[] ms = new double[m.linhas.size()];
		double soma = 0;
		double somaCriaturas = 0;
		StringBuilder csv = new StringBuilder("tique,ms,criaturas\n");
		for (int i = 0; i < ms.length; i++) {
			long[] l = m.linhas.get(i);
			ms[i] = l[1] / 1_000_000.0;
			soma += ms[i];
			somaCriaturas += l[2];
			csv.append(l[0]).append(',').append(String.format(Locale.ROOT, "%.3f", ms[i])).append(',').append(l[2]).append('\n');
		}
		double[] ordem = ms.clone();
		Arrays.sort(ordem);
		double media = soma / ms.length;
		ServerLevel mundo = servidor.overworld();
		int entidades = 0;
		for (Entity e : mundo.getAllEntities()) {
			entidades++;
		}
		ServerPlayer j = servidor.getPlayerList().getPlayers().isEmpty() ? null : servidor.getPlayerList().getPlayers().get(0);
		String resumo = String.format(Locale.ROOT,
				"nome,segundos,tiques,media_ms,mediana_ms,p95_ms,p99_ms,pior_ms,criaturas_media,entidades,x,y,z,relogio,data%n"
						+ "%s,%.1f,%d,%.3f,%.3f,%.3f,%.3f,%.3f,%.2f,%d,%s,%d,%s%n",
				m.nome, ms.length / 20.0, ms.length, media, mediana(ordem), posto(ordem, 0.95), posto(ordem, 0.99), ordem[ordem.length - 1],
				somaCriaturas / ms.length, entidades,
				j == null ? "," + "," : String.format(Locale.ROOT, "%.1f,%.1f,%.1f", j.getX(), j.getY(), j.getZ()),
				JanelaDaNoite.relogio(mundo.getDayTime()), LocalDateTime.now().format(DATA));
		try {
			Files.createDirectories(m.pasta);
			Files.writeString(m.pasta.resolve("tique.csv"), csv.toString(), StandardCharsets.UTF_8);
			Files.writeString(m.pasta.resolve("tique_resumo.csv"), resumo, StandardCharsets.UTF_8);
		} catch (IOException e) {
			DevilsDenDev.LOGGER.warn("[dd] criatura tique {}: não gravou em {}: {}", m.nome, m.pasta, e.toString());
		}
		DevilsDenDev.LOGGER.info(String.format(Locale.ROOT, "[dd] criatura tique %s: %d tiques, a média %.2f ms, a mediana %.2f, o p95 %.2f, o p99 "
				+ "%.2f, o pior %.2f; %.1f criaturas, %d entidades", m.nome, ms.length, media, mediana(ordem), posto(ordem, 0.95), posto(ordem, 0.99),
				ordem[ordem.length - 1], somaCriaturas / ms.length, entidades));
	}

	/** A mediana (com número par, a média dos dois do meio). */
	static double mediana(double[] ordem) {
		int n = ordem.length;
		return n % 2 == 1 ? ordem[n / 2] : (ordem[n / 2 - 1] + ordem[n / 2]) / 2.0;
	}

	/** O posto mais perto (o menor valor que deixa P abaixo dele ou iguais), como o {@code Quadros} da E1. */
	static double posto(double[] ordem, double p) {
		int i = (int) Math.ceil(p * ordem.length) - 1;
		return ordem[Math.max(0, Math.min(ordem.length - 1, i))];
	}
}
