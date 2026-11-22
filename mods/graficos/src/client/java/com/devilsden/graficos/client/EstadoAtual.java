package com.devilsden.graficos.client;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.devilsden.graficos.Degrau;
import com.devilsden.graficos.Preferencias;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

/**
 * O ESTADO DE AGORA contra a escolha guardada (a G3, 21/11/2026): o "Personalizado" da tela. O degrau guardado vale enquanto as opções que ele
 * escreve continuam como ele as deixou: as do jogo, as do Sodium (com ele), o shader ligado e o pacote (com o Iris) e as opções do shader no
 * {@code .zip.txt} contra as que o Iris deixou logo depois da escolha (a tecla K, a tela do Iris e a de vídeo mexem nelas). Lido na hora.
 */
final class EstadoAtual {
	private EstadoAtual() {
	}

	/** O degrau guardado (vazio sem escolha), se o jogador mexeu à mão, e o que difere. */
	record Estado(Optional<Degrau> guardado, boolean personalizado, List<String> diferencas) {
	}

	static Estado ler(Minecraft mc) {
		Path config = FabricLoader.getInstance().getConfigDir();
		Optional<Preferencias> p = Preferencias.ler(config);
		if (p.isEmpty()) {
			return new Estado(Optional.empty(), false, List.of());
		}
		Degrau d = p.get().degrau();
		List<String> dif = new ArrayList<>();
		Options o = mc.options;
		if (o.renderDistance().get() != d.chunks) {
			dif.add("distância " + o.renderDistance().get());
		}
		if (o.graphicsMode().get() != AplicaDegrau.graficos(d.graficos)) {
			dif.add("gráficos " + o.graphicsMode().get());
		}
		if (o.particles().get() != AplicaDegrau.particulas(d.particulas)) {
			dif.add("partículas " + o.particles().get());
		}
		if (o.cloudStatus().get() != AplicaDegrau.nuvens(d.nuvens)) {
			dif.add("nuvens " + o.cloudStatus().get());
		}
		if (o.entityShadows().get() != d.sombrasDasEntidades) {
			dif.add("sombras das entidades " + o.entityShadows().get());
		}
		if (o.biomeBlendRadius().get() != d.transicaoDeBiomas) {
			dif.add("transição de biomas " + o.biomeBlendRadius().get());
		}
		try {
			if (ModsDeFora.SODIUM) {
				String s = PonteSodium.diferencas(d);
				if (!s.isEmpty()) {
					dif.add(s);
				}
			}
		} catch (RuntimeException | LinkageError e) {
			dif.add("o Sodium ilegível (" + e + ")");
		}
		try {
			irisDiferencas(d, p.get(), dif);
		} catch (RuntimeException | LinkageError e) {
			dif.add("o Iris ilegível (" + e + ")");
		}
		return new Estado(Optional.of(d), !dif.isEmpty(), List.copyOf(dif));
	}

	private static void irisDiferencas(Degrau d, Preferencias guardada, List<String> dif) {
		if (ModsDeFora.IRIS) {
			boolean ligado = PonteIris.ligado();
			if (ligado != d.comShader()) {
				dif.add(ligado ? "shader ligado" : "shader desligado");
			} else if (d.comShader()) {
				if (!PonteIris.pacoteENosso()) {
					dif.add("pacote " + PonteIris.pacote());
				} else {
					try {
						Map<String, String> agora = PonteIris.lerTxt(FabricLoader.getInstance().getGameDir().resolve("shaderpacks").resolve(PonteIris.TXT));
						if (!agora.equals(guardada.opcoesDoShader())) {
							dif.add("ajustes finos do shader");
						}
					} catch (IOException e) {
						dif.add("ajustes finos do shader (ilegíveis)");
					}
				}
			}
		}
	}
}
