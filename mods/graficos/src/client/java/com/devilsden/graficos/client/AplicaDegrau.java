package com.devilsden.graficos.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.devilsden.graficos.Degrau;
import com.devilsden.graficos.DevilsDenGraficos;
import com.devilsden.graficos.EntregaDoShader;
import com.devilsden.graficos.Preferencias;
import com.devilsden.nucleo.client.Desenho;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;
import net.minecraft.network.chat.Component;

/**
 * O APLICAR DE UM DEGRAU (a G3, 21/11/2026; o plano da Alpha, 2.4): o mesmo caminho para o botão da tela, a 1ª abertura e o comando
 * {@code ddc graficos degrau}. Aplica sem reiniciar:
 * <ol>
 * <li>as opções do jogo: a distância de desenho, os gráficos, as partículas, as nuvens, as sombras das entidades e a transição de biomas.
 * FATO: o {@code graphicsMode().set} não chama o {@code allChanged()} (o "ao mudar" é vazio; o allChanged só está no botão do jogo,
 * Options.java:182-195): aqui, à mão. O {@code save()} grava o options.txt. <b>Nunca</b> a simulação, a distância das entidades nem o brilho
 * (o terror igual: o TerrorIgualTest lê este arquivo);</li>
 * <li>o Sodium pela {@link PonteSodium} (só com ele);</li>
 * <li>o fator do Desenho do núcleo, por tipo (os veículos, os aviões, os fios e a cancela);</li>
 * <li>o Iris pela {@link PonteIris} (só com ele): o perfil no .zip.txt, o nosso pacote, liga e recarrega (o reload refaz os chunks); o Mínimo
 * desliga;</li>
 * <li>a escolha guardada no {@code config/devilsden/graficos.json} (a {@link Preferencias}).</li>
 * </ol>
 * Roda no fio do cliente (quem chama garante: a tela no clique, o comando pelo {@code Minecraft.tell}).
 */
final class AplicaDegrau {
	private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	private AplicaDegrau() {
	}

	/** O que o aplicar fez: o degrau e os avisos (já traduzíveis), vazios se deu tudo certo. */
	record Resultado(Degrau degrau, List<Component> avisos) {
	}

	static Resultado aplicar(Minecraft mc, Degrau d, String origem) {
		long t0 = System.nanoTime();
		List<Component> avisos = new ArrayList<>();
		Options o = mc.options;
		boolean refazer = false;
		// 1. as opções do jogo (o set de cada OptionInstance só chama o "ao mudar" se o valor mudou)
		o.renderDistance().set(d.chunks);
		GraphicsStatus graficos = d.graficos == Degrau.Graficos.RAPIDOS ? GraphicsStatus.FAST : GraphicsStatus.FANCY;
		if (o.graphicsMode().get() != graficos) {
			o.graphicsMode().set(graficos);
			refazer = true;
		}
		o.particles().set(particulas(d.particulas));
		o.cloudStatus().set(nuvens(d.nuvens));
		o.entityShadows().set(d.sombrasDasEntidades);
		o.biomeBlendRadius().set(d.transicaoDeBiomas);
		o.save();
		// 2. o Sodium
		if (ModsDeFora.SODIUM) {
			try {
				PonteSodium.Aplicado s = PonteSodium.aplicar(d);
				refazer |= s.mudouAsFolhas();
				if (s.aviso() != null) {
					avisos.add(Component.translatable("devilsden_graficos.aviso.sodium", s.aviso()));
				}
			} catch (RuntimeException | LinkageError e) {
				// o código interno do Sodium mudou (outra versão que não a 0.5.13): o aviso, nunca a queda do jogo
				avisos.add(Component.translatable("devilsden_graficos.aviso.sodium", e.toString()));
			}
		}
		// 3. o Desenho do núcleo
		fatores(d);
		// 4. o Iris
		Path config = FabricLoader.getInstance().getConfigDir();
		Path shaderpacks = FabricLoader.getInstance().getGameDir().resolve("shaderpacks");
		Map<String, String> opcoesDoShader = Map.of();
		boolean recarregou = false;
		if (ModsDeFora.IRIS) {
			Map<String, String> perfil = Map.of();
			boolean podeLigar = true;
			if (d.comShader()) {
				perfil = ShaderDoJar.perfis().getOrDefault(d.perfil, Map.of());
				if (!Files.isRegularFile(shaderpacks.resolve(EntregaDoShader.NOME))) {
					avisos.add(Component.translatable("devilsden_graficos.aviso.sem_shader", EntregaDoShader.NOME));
					podeLigar = false;
				} else if (perfil.isEmpty()) {
					avisos.add(Component.translatable("devilsden_graficos.aviso.sem_perfil", d.perfil));
				}
			}
			if (podeLigar) {
				try {
					boolean ligadoAntes = PonteIris.ligado();
					PonteIris.Aplicado i = PonteIris.aplicar(d, perfil, shaderpacks);
					opcoesDoShader = i.opcoesDoShader();
					recarregou = d.comShader() || ligadoAntes;
					if (i.aviso() != null) {
						avisos.add(Component.translatable("devilsden_graficos.aviso.iris", i.aviso()));
					}
				} catch (RuntimeException | LinkageError e) {
					// o código interno do Iris mudou (outra versão que não a 1.7.6): o aviso, nunca a queda do jogo
					avisos.add(Component.translatable("devilsden_graficos.aviso.iris", e.toString()));
				}
			}
		}
		if (refazer && !recarregou) {
			mc.levelRenderer.allChanged();
		}
		// 5. a escolha guardada
		try {
			new Preferencias(d, opcoesDoShader, LocalDateTime.now().format(HORA)).gravar(config);
		} catch (IOException e) {
			avisos.add(Component.translatable("devilsden_graficos.aviso.gravar", e.getMessage()));
		}
		DevilsDenGraficos.LOGGER.info("[{}] o degrau {} aplicado ({}) em {} ms: {} chunks, gráficos {}, partículas {}, nuvens {}, sombras das entidades {}, "
				+ "transição {}; o Sodium {}; o Desenho veículo {} avião {} fios {} cancela {}; o Iris {}{}", DevilsDenGraficos.MOD_ID, d.nome, origem,
				(System.nanoTime() - t0) / 1_000_000, d.chunks, d.graficos, d.particulas, d.nuvens, d.sombrasDasEntidades, d.transicaoDeBiomas,
				ModsDeFora.SODIUM ? "chuva " + d.chuva + " folhas " + d.folhas + " vinheta " + d.vinheta : "ausente", d.fatorVeiculo, d.fatorAviao,
				d.fatorFios, d.fatorCancela, ModsDeFora.IRIS ? (d.comShader() ? "perfil " + d.perfil + " (" + opcoesDoShader.size() + " opções no .zip.txt)" : "desligado")
						: "ausente", avisos.isEmpty() ? "" : "; avisos: " + avisos.stream().map(Component::getString).toList());
		return new Resultado(d, List.copyOf(avisos));
	}

	/** Os fatores do Desenho do degrau (também na abertura, pela escolha guardada). */
	static void fatores(Degrau d) {
		Desenho.definir(Desenho.Tipo.VEICULO, d.fatorVeiculo);
		Desenho.definir(Desenho.Tipo.AVIAO, d.fatorAviao);
		Desenho.definir(Desenho.Tipo.FIOS, d.fatorFios);
		Desenho.definir(Desenho.Tipo.CANCELA, d.fatorCancela);
	}

	static ParticleStatus particulas(Degrau.Particulas p) {
		return switch (p) {
			case TODAS -> ParticleStatus.ALL;
			case REDUZIDAS -> ParticleStatus.DECREASED;
			case MINIMAS -> ParticleStatus.MINIMAL;
		};
	}

	static CloudStatus nuvens(Degrau.Nuvens n) {
		return switch (n) {
			case NAO -> CloudStatus.OFF;
			case RAPIDAS -> CloudStatus.FAST;
			case DETALHADAS -> CloudStatus.FANCY;
		};
	}

	static GraphicsStatus graficos(Degrau.Graficos g) {
		return g == Degrau.Graficos.RAPIDOS ? GraphicsStatus.FAST : GraphicsStatus.FANCY;
	}
}
