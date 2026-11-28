package com.devilsden.criaturas.goals.caca;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * A REDE DO SUSTO (a J3, 26/11/2026; a D5 (a) do escopo): o pacote {@code devilsden_criaturas:susto} do servidor SÓ à vítima (o molde do
 * {@code Medo} do núcleo). Os outros jogadores veem a criatura no mundo (de pé, no rosto dele) e ouvem a voz dela pelo evento 108; a cena na
 * tela, a respiração no ouvido, o impacto e o chiado são só da vítima ({@code client/SustoNaTela}).
 * <p>
 * Os 3 recados: o {@link #AVISO} (o começo do aviso do susto: a respiração dela no ouvido), a {@link #CENA} (o começo do susto: a câmera, a
 * luz no desenho, o som, a vinheta) e o {@link #FIM} (ela não matou: a luz, a linha cortada ou o fogo no aviso e no bote; o fogo no susto; o
 * totem; o modo de medida). O pacote leva a criatura (o id da entidade), a semente da cena, o lado no mundo e os tiques do passo.
 * <p>
 * O servidor conta os recados de cada jogador ({@link #envios}): o GameTest confere que, com 2 jogadores, só a vítima recebe (o jogador de
 * teste tem a conexão falsa e não recebe nada; a conta é a do que o servidor quis mandar, e a quem).
 */
public final class RedeDoSusto {
	/** O canal do pacote do servidor ao cliente. */
	public static final ResourceLocation CANAL = DevilsDenCriaturas.id("susto");
	public static final byte AVISO = 0;
	public static final byte CENA = 1;
	public static final byte FIM = 2;

	/** O que o pacote leva. */
	public record Recado(byte tipo, int criatura, long semente, int lado, int tiques) {
	}

	private static final Map<UUID, int[]> ENVIOS = new HashMap<>();

	private RedeDoSusto() {
	}

	/** O aviso do susto (a respiração no ouvido), à vítima. */
	public static void aviso(ServerPlayer vitima, CriaturaDoVirus c, CenaDoSusto cena) {
		enviar(vitima, new Recado(AVISO, c.getId(), cena.semente(), cena.lado().ordinal(), cena.aviso()));
	}

	/** O susto (a cena), à vítima. */
	public static void cena(ServerPlayer vitima, CriaturaDoVirus c, CenaDoSusto cena) {
		enviar(vitima, new Recado(CENA, c.getId(), cena.semente(), cena.lado().ordinal(), cena.susto()));
	}

	/** Ela não matou: a cena se desfaz no cliente da vítima. */
	public static void fim(ServerPlayer vitima, CriaturaDoVirus c, CenaDoSusto cena) {
		enviar(vitima, new Recado(FIM, c.getId(), cena.semente(), cena.lado().ordinal(), 0));
	}

	static void enviar(ServerPlayer vitima, Recado r) {
		synchronized (ENVIOS) {
			ENVIOS.computeIfAbsent(vitima.getUUID(), u -> new int[3])[r.tipo()]++;
		}
		if (ServerPlayNetworking.canSend(vitima, CANAL)) {
			ServerPlayNetworking.send(vitima, CANAL, montar(r));
		}
	}

	public static FriendlyByteBuf montar(Recado r) {
		FriendlyByteBuf dados = PacketByteBufs.create();
		dados.writeByte(r.tipo());
		dados.writeVarInt(r.criatura());
		dados.writeLong(r.semente());
		dados.writeByte(r.lado());
		dados.writeVarInt(Math.max(0, r.tiques()));
		return dados;
	}

	public static Recado ler(FriendlyByteBuf dados) {
		byte tipo = dados.readByte();
		int criatura = dados.readVarInt();
		long semente = dados.readLong();
		int lado = dados.readByte();
		int tiques = dados.readVarInt();
		return new Recado(tipo, criatura, semente, lado, tiques);
	}

	/** Quantos recados do tipo o servidor mandou ao jogador (o GameTest; 0 se nenhum). */
	public static int envios(UUID jogador, byte tipo) {
		synchronized (ENVIOS) {
			int[] n = ENVIOS.get(jogador);
			return n == null || tipo < 0 || tipo >= n.length ? 0 : n[tipo];
		}
	}

	/** Esquece as contas (o servidor parou). */
	public static void limpar() {
		synchronized (ENVIOS) {
			ENVIOS.clear();
		}
	}
}
