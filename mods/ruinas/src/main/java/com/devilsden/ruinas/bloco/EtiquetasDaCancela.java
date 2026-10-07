package com.devilsden.ruinas.bloco;

import java.util.Locale;

import com.devilsden.ruinas.estrada.FichaDaCancela;
import com.devilsden.ruinas.estrada.FichaDaCancela.Cruz;
import com.devilsden.ruinas.estrada.FichaDaCancela.Lanca;
import com.devilsden.ruinas.estrada.FichaDaCancela.Mastro;
import com.devilsden.ruinas.estrada.FichaDaCancela.Sinal;

import net.minecraft.nbt.CompoundTag;

/**
 * A ficha da cancela (FichaDaCancela, o M4A1a) nas etiquetas do bloco: o mundo salvo e o pacote para o cliente
 * (CancelaBlockEntity) usam as mesmas. As enumerações vão pelo nome, em minúsculas; a ficha sem etiquetas, ou com
 * um nome que não existe, volta como a padrão (a lança abaixada). Fora do CancelaBlockEntity para o teste não
 * carregar o BlockEntity do jogo (que liga o registro de log e cria a pasta logs/).
 */
public final class EtiquetasDaCancela {
	private EtiquetasDaCancela() {
	}

	/** Grava a ficha nas etiquetas (as enumerações pelo nome, em minúsculas). */
	public static void gravar(FichaDaCancela f, CompoundTag tag) {
		tag.putString("lanca", f.lanca().name().toLowerCase(Locale.ROOT));
		tag.putFloat("rumo", f.rumo());
		tag.putFloat("erguida", f.erguida());
		tag.putFloat("comprimento", f.comprimento());
		tag.putBoolean("desbotada", f.desbotada());
		tag.putFloat("pedaco_x", f.pedacoX());
		tag.putFloat("pedaco_y", f.pedacoY());
		tag.putFloat("pedaco_z", f.pedacoZ());
		tag.putFloat("pedaco_rumo", f.pedacoRumo());
		tag.putFloat("pedaco_inclinacao", f.pedacoInclinacao());
		tag.putFloat("pedaco_comprimento", f.pedacoComprimento());
		tag.putString("mastro", f.mastro().name().toLowerCase(Locale.ROOT));
		tag.putFloat("mastro_x", f.mastroX());
		tag.putFloat("mastro_y", f.mastroY());
		tag.putFloat("mastro_z", f.mastroZ());
		tag.putFloat("mastro_rumo", f.mastroRumo());
		tag.putFloat("mastro_inclinacao", f.mastroInclinacao());
		tag.putByte("postes_deitados", (byte) f.postesDeitados());
		tag.putString("sinal", f.sinal().name().toLowerCase(Locale.ROOT));
		tag.putString("cruz", f.cruz().name().toLowerCase(Locale.ROOT));
	}

	/** Lê a ficha das etiquetas; sem a ficha (ou com um nome que não existe), a padrão. */
	public static FichaDaCancela ler(CompoundTag tag) {
		if (!tag.contains("lanca")) {
			return FichaDaCancela.PADRAO;
		}
		try {
			return new FichaDaCancela(Lanca.valueOf(tag.getString("lanca").toUpperCase(Locale.ROOT)), tag.getFloat("rumo"), tag.getFloat("erguida"),
					tag.getFloat("comprimento"), tag.getBoolean("desbotada"), tag.getFloat("pedaco_x"), tag.getFloat("pedaco_y"), tag.getFloat("pedaco_z"),
					tag.getFloat("pedaco_rumo"), tag.getFloat("pedaco_inclinacao"), tag.getFloat("pedaco_comprimento"),
					Mastro.valueOf(tag.getString("mastro").toUpperCase(Locale.ROOT)), tag.getFloat("mastro_x"), tag.getFloat("mastro_y"),
					tag.getFloat("mastro_z"), tag.getFloat("mastro_rumo"), tag.getFloat("mastro_inclinacao"), tag.getByte("postes_deitados"),
					Sinal.valueOf(tag.getString("sinal").toUpperCase(Locale.ROOT)), Cruz.valueOf(tag.getString("cruz").toUpperCase(Locale.ROOT)));
		} catch (IllegalArgumentException e) {
			return FichaDaCancela.PADRAO;
		}
	}
}
