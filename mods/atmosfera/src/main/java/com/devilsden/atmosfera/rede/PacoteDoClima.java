package com.devilsden.atmosfera.rede;

import com.devilsden.atmosfera.DevilsDenAtmosfera;
import com.devilsden.atmosfera.evento.Agenda;
import com.devilsden.atmosfera.evento.TipoDeEvento;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * O que o servidor conta aos jogadores sobre o clima: quanto falta para cada evento acabar (0 =
 * não está acontecendo) e o centro do vulcão da grande erupção. O cliente desenha a neblina, as
 * partículas e o tremor a partir disso. Vai quando um evento começa ou acaba, e quando o jogador entra.
 */
public final class PacoteDoClima {
	public static final ResourceLocation ID = DevilsDenAtmosfera.id("estado_do_clima");

	private PacoteDoClima() {
	}

	public static FriendlyByteBuf montar(Agenda agenda, long agora, int vulcaoX, int vulcaoZ) {
		FriendlyByteBuf dados = PacketByteBufs.create();
		dados.writeVarInt(TipoDeEvento.values().length);
		for (TipoDeEvento tipo : TipoDeEvento.values()) {
			dados.writeVarLong(agenda.restante(tipo, agora));
		}
		dados.writeInt(vulcaoX);
		dados.writeInt(vulcaoZ);
		return dados;
	}

	/** Os ticks que faltam, na ordem de TipoDeEvento (o resto do pacote fica para quem lê). */
	public static long[] lerRestantes(FriendlyByteBuf dados) {
		int n = dados.readVarInt();
		long[] restantes = new long[TipoDeEvento.values().length];
		for (int i = 0; i < n; i++) {
			long r = dados.readVarLong();
			if (i < restantes.length) {
				restantes[i] = r;
			}
		}
		return restantes;
	}
}
