package com.devilsden.nucleo;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * O MEDO (a Alpha jogável, a R-A1, 19/11/2026; o plano da Alpha, 2.3 e 4.1, a família N): o nível de 0 a 1 que o diretor da noite manda a
 * cada jogador, pelo servidor, e que o cliente guarda e deixa cair sozinho (o decaimento). O motor do vento lê: o vento cai quando o medo
 * sobe (o plano, 2.3).
 * <p>
 * <b>O contrato.</b> Quem escreve é SÓ o diretor da V5, pelo servidor, e SÓ por {@link #enviar}. Quem lê é SÓ a S2 (o motor do vento), no
 * cliente, pelo {@code com.devilsden.nucleo.client.MedoNoCliente.nivel()}. Ninguém mais. O receptor mora no cliente do núcleo
 * ({@code DevilsDenNucleoClient}).
 * <p>
 * <b>O pacote</b> ({@link #CANAL}, {@code devilsden_nucleo:medo}): o nível (um float, de 0 a 1) e o tempo de segurar (os tiques, um VarInt).
 * O cliente segura o nível esse tempo e depois o deixa cair à metade a cada {@link #MEIA_VIDA_TIQUES}; abaixo do {@link #PISO}, zero. Para
 * zerar na hora, o diretor manda 0. Com o jogo pausado, o nível não cai; fora do mundo, zera.
 */
public final class Medo {
	/** O canal do pacote do servidor ao cliente. */
	public static final ResourceLocation CANAL = DevilsDenNucleo.id("medo");
	/** A meia-vida da queda no cliente: 100 tiques (5 s). PROPOSTA de partida: a V5 e a S2 acertam pela medida, com o integrador. */
	public static final int MEIA_VIDA_TIQUES = 100;
	/** Abaixo deste nível, zero (a queda não fica rastejando no fim). */
	public static final float PISO = 0.01F;

	private Medo() {
	}

	/** O que o pacote leva: o nível (0 a 1) e os tiques de segurar (0 ou mais). */
	public record Recado(float nivel, int segurarTiques) {
		public Recado {
			nivel = limitar(nivel);
			segurarTiques = Math.max(0, segurarTiques);
		}
	}

	/** Manda o nível ao jogador, sem segurar (a queda começa já). Só o diretor da V5 chama. */
	public static void enviar(ServerPlayer jogador, float nivel) {
		enviar(jogador, nivel, 0);
	}

	/** Manda o nível ao jogador, segurado por {@code segurarTiques} antes de cair. Só o diretor da V5 chama. */
	public static void enviar(ServerPlayer jogador, float nivel, int segurarTiques) {
		if (ServerPlayNetworking.canSend(jogador, CANAL)) {
			ServerPlayNetworking.send(jogador, CANAL, montar(new Recado(nivel, segurarTiques)));
		}
	}

	public static FriendlyByteBuf montar(Recado recado) {
		FriendlyByteBuf dados = PacketByteBufs.create();
		dados.writeFloat(recado.nivel());
		dados.writeVarInt(recado.segurarTiques());
		return dados;
	}

	public static Recado ler(FriendlyByteBuf dados) {
		float nivel = dados.readFloat();
		int segurar = dados.readVarInt();
		return new Recado(nivel, segurar);
	}

	/** O nível dentro de [0, 1]; o NaN e o negativo viram 0. */
	public static float limitar(float nivel) {
		if (!(nivel > 0F)) {
			return 0F;
		}
		return Math.min(nivel, 1F);
	}

	/** O nível depois de {@code tiques} de queda, pela meia-vida; abaixo do {@link #PISO}, 0. */
	public static float decair(float nivel, int tiques) {
		float n = limitar(nivel);
		if (tiques <= 0) {
			return n;
		}
		float depois = (float) (n * Math.pow(0.5, (double) tiques / MEIA_VIDA_TIQUES));
		return depois < PISO ? 0F : depois;
	}
}
