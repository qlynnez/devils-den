package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.carros.Amassado;
import com.devilsden.carros.Bicicletarios;
import com.devilsden.carros.Carro;
import com.devilsden.carros.Frota;
import com.devilsden.carros.NaCalcada;
import com.devilsden.carros.NaFrente;
import com.devilsden.carros.NoPoste;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.Vagas;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Os comandos dos carros (M4a), debaixo de {@code /dd}:
 * <pre>
 * /dd carros RAIO NOME                        os carros a até RAIO blocos, pela conta (sem gerar terreno), em
 *                                             saida/NOME/carros.json: por via, por tipo e como estão
 * /dd ir_carro FILTRO INDICE VISTA DIST ALT   a câmera a DIST blocos do carro (o INDICE-ésimo mais perto que passa no
 *                                             FILTRO), ALT blocos acima do chão dele, olhando para o meio dele
 * </pre>
 * FILTRO: qualquer, rodovia, rua, avenida, estacionamento (nas vagas), posto (junto das bombas), o tipo (hatch,
 * seda, picape, van, picape_dupla, policia, ambulancia, onibus, caminhao_bau, caminhao_tanque, caminhao_aberto,
 * basculante, bombeiro, moto, bicicleta), escolar (o ônibus amarelo), giroflex, duas_rodas, na_frente (o veículo
 * na frente do prédio dele: a viatura na delegacia...), no_poste (o carro batido no poste de luz), na_calcada (a moto
 * ou a bicicleta na calçada), bicicletario (a bicicleta presa num bicicletário da vila, encostada no arco); as poses dos de quatro rodas (capotado, de_lado,
 * na_diagonal, virado, no_talude, no_corte, na_areia); fila (no engarrafamento), batido (torto na pista; não o do
 * poste, que tem o no_poste), aro (sem os pneus), sem_rodas, porta (uma aberta), porta_malas (o porta-malas aberto),
 * sem_porta, sem_vidro, inclinado, torto_na_subida (o batido de lado para a subida), laje (no meio bloco; não a moto
 * da calçada, que tem o na_calcada);
 * os amassados: amassado (qualquer zona), frente_pesada, traseira_pesada, engavetado (o da fila que bateu),
 * teto_amassado, lado_amassado, raspado, e "zona.forma" (frente.2: a frente na forma 2; Amassado; o argumento é
 * uma palavra, o "=" não passa). Vários juntos com "+": onibus+porta (o ônibus de porta aberta).
 * VISTA, em volta do carro: frente, tras, esquerda, direita, diagonal (frente e esquerda), diagonal_direita,
 * diagonal_tras (trás e direita), cima (de cima, olhando para baixo) e aberta (do lado da porta aberta, ou
 * por trás, se é o porta-malas).
 * Procura nas estradas, nas ruas e nos lotes a até 400 blocos; das rodovias, a até 6 km.
 */
final class ComandosCarros {
	/** Um carro e a estrada dele (ou o prédio, se está num estacionamento ou num posto). */
	private record Achado(Carro carro, Trecho trecho, Predio predio, double distancia, boolean naFrente) {
		String lugar() {
			return (this.trecho != null ? this.trecho.via().name() : this.predio.tipo().name()).toLowerCase(Locale.ROOT);
		}
	}

	private ComandosCarros() {
	}

	/** Os carros das estradas e ruas a até 'raio' blocos (só o pedaço de pé das rodovias que chegam numa metrópole). */
	private static List<Achado> carros(Rodovias rodovias, int px, int pz, int raio, List<Trecho> trechos) {
		List<Achado> achados = new ArrayList<>();
		Set<Long> vistos = new HashSet<>();
		for (Trecho t : trechos) {
			for (Carro c : Frota.daEstrada(rodovias, t)) {
				double d = Math.hypot(c.x() - px, c.z() - pz);
				if (d > raio || !vistos.add(c.semente())) {
					continue;
				}
				int cx = (int) Math.floor(c.x());
				int cz = (int) Math.floor(c.z());
				double[] dePe = rodovias.faixaConstruida(t, cx - 1, cz - 1, cx + 1, cz + 1);
				if (dePe != null) {
					double s = Povoados.posicao(t, c.x(), c.z()).estacao();
					if (s < dePe[0] || s > dePe[1]) {
						continue;
					}
				}
				achados.add(new Achado(c, t, null, d, false));
			}
		}
		achados.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return achados;
	}

	/** Os carros dos estacionamentos e dos postos a até 'raio' blocos. */
	private static List<Achado> carrosDosLotes(Rodovias rodovias, int px, int pz, int raio) {
		List<Achado> achados = new ArrayList<>();
		Set<Long> vistos = new HashSet<>();
		for (Planta planta : rodovias.plantasPerto(px - raio, pz - raio, px + raio, pz + raio)) {
			for (Predio p : planta.predios()) {
				if (!vistos.add(p.semente())) {
					continue;
				}
				if (Vagas.temCarros(p.tipo())) {
					for (Carro c : Vagas.doPredio(p, () -> rodovias.volume(p, planta.explosoes()))) {
						double d = Math.hypot(c.x() - px, c.z() - pz);
						if (d <= raio) {
							achados.add(new Achado(c, null, p, d, false));
						}
					}
				}
				// o veículo na frente do prédio (a viatura na delegacia...): o lugar é o prédio
				for (Carro c : NaFrente.doPredio(rodovias, p)) {
					double d = Math.hypot(c.x() - px, c.z() - pz);
					if (d <= raio) {
						achados.add(new Achado(c, null, p, d, true));
					}
				}
			}
		}
		achados.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return achados;
	}

	/** O carro está torto na pista (mais de 20 graus da direção da estrada)? */
	private static boolean torto(Achado a) {
		if (a.trecho() == null) {
			return false;
		}
		Povoados.Posicao pos = Povoados.posicao(a.trecho(), a.carro().x(), a.carro().z());
		double r = Math.toRadians(a.carro().rumo());
		double alinhado = Math.abs(-Math.sin(r) * pos.dirX() + Math.cos(r) * pos.dirZ());
		return alinhado < Math.cos(Math.toRadians(20));
	}

	/**
	 * Torto na pista, de rodas: o batido de antes (o carro batido no poste, de 07/10/2026, fica de fora: tem o filtro e
	 * a contagem dele, e os do batido continuam comparáveis com as rodadas anteriores).
	 */
	private static boolean batido(Achado a) {
		return a.carro().deRodas() && torto(a) && !NoPoste.batidoNoPoste(a.carro());
	}

	/** No meio bloco: o de antes (a moto e a bicicleta da calçada, de 07/10/2026, ficam de fora, como no batido). */
	private static boolean naLaje(Achado a) {
		return a.carro().chao() != Math.floor(a.carro().chao()) && !naCalcada(a);
	}

	/** A moto (ou a bicicleta) na calçada da rua dela. */
	private static boolean naCalcada(Achado a) {
		return a.trecho() != null && NaCalcada.naCalcada(a.carro(), a.trecho());
	}

	private static boolean passa(Achado a, String filtro) {
		// "onibus+porta": todos os filtros juntos (o argumento do comando é uma palavra)
		if (filtro.contains("+")) {
			for (String f : filtro.split("\\+")) {
				if (!passa(a, f)) {
					return false;
				}
			}
			return true;
		}
		Carro c = a.carro();
		return switch (filtro) {
			case "qualquer" -> true;
			case "rodovia" -> a.trecho() != null && a.trecho().via() == Povoados.Via.RODOVIA;
			case "rua" -> a.trecho() != null && a.trecho().via() == Povoados.Via.RUA;
			case "avenida" -> a.trecho() != null && a.trecho().via() == Povoados.Via.AVENIDA;
			case "estacionamento" -> a.predio() != null && !a.naFrente() && a.predio().tipo() != Predio.Tipo.POSTO;
			case "na_frente" -> a.naFrente();
			case "bicicletario" -> Bicicletarios.presa(c);
			case "posto" -> a.predio() != null && !a.naFrente() && a.predio().tipo() == Predio.Tipo.POSTO;
			// as poses de quem virou: só os de quatro rodas (a moto e a bicicleta ficam sempre deitadas ou no descanso)
			case "capotado" -> c.capotado() && !c.tipo().categoria.duasRodas();
			case "de_lado" -> (c.postura() == Postura.Jeito.DE_LADO || c.postura() == Postura.Jeito.TOMBADO) && !c.tipo().categoria.duasRodas();
			case "na_diagonal" -> c.postura() == Postura.Jeito.NA_DIAGONAL && !c.tipo().categoria.duasRodas();
			case "virado" -> !c.deRodas() && !c.tipo().categoria.duasRodas();
			case "no_talude" -> c.apoio() == Postura.Apoio.TALUDE;
			case "no_corte" -> c.apoio() == Postura.Apoio.CORTE;
			case "na_areia" -> c.apoio() == Postura.Apoio.AREIA;
			case "fila" -> c.fila() > 0;
			case "batido" -> batido(a);
			case "aro" -> c.rodas() == 1 && c.deRodas();
			case "sem_rodas" -> c.rodas() == 2 && c.deRodas();
			case "porta" -> c.portaAberta() >= 0 && c.portaAberta() < 2 && c.deRodas();
			case "porta_malas" -> c.portaAberta() == 2 && c.deRodas();
			case "sem_porta" -> c.portaFaltando() >= 0 && c.deRodas();
			case "sem_vidro" -> c.vidro() == 2 && c.deRodas();
			case "inclinado" -> Math.abs(c.inclinacao()) > 3;
			// o batido torto na subida (a rolagem da rua: as quatro rodas no asfalto inclinado)
			case "torto_na_subida" -> batido(a) && Math.abs(c.rolagem()) > 1.5;
			case "laje" -> naLaje(a);
			case "amassado" -> Amassado.algum(c.amassado());
			case "escolar" -> c.tipo() == TipoDeCarro.ONIBUS && c.cor2() == 0x2E2C2A;
			case "giroflex" -> (c.extras() & c.tipo().bit("giroflex")) != 0;
			case "duas_rodas" -> c.tipo().categoria.duasRodas();
			// os de 07/10/2026: o carro batido no poste de luz e a moto (ou a bicicleta) na calçada
			case "no_poste" -> a.trecho() != null && NoPoste.batidoNoPoste(c);
			case "na_calcada" -> naCalcada(a);
			case "frente_pesada" -> Amassado.pesado(c.amassado(), Amassado.Zona.FRENTE);
			case "traseira_pesada" -> Amassado.pesado(c.amassado(), Amassado.Zona.TRASEIRA);
			case "engavetado" -> Amassado.encostado(c.amassado());
			case "teto_amassado" -> c.amassado(Amassado.Zona.TETO) != 0;
			case "lado_amassado" -> Amassado.pesado(c.amassado(), Amassado.Zona.LADO_E) || Amassado.pesado(c.amassado(), Amassado.Zona.LADO_D);
			case "raspado" -> raspado(c, Amassado.Zona.LADO_E) || raspado(c, Amassado.Zona.LADO_D);
			default -> filtro.contains(".") ? naForma(c, filtro) : c.tipo().nome().equals(filtro);
		};
	}

	private static boolean raspado(Carro c, Amassado.Zona z) {
		return Amassado.base(z, c.amassado(z)) == Amassado.RASPADA;
	}

	/**
	 * "zona.forma": a zona (frente, traseira, teto, lado_e, lado_d) na forma pedida (o argumento do comando é uma
	 * palavra: o "=" não passa).
	 */
	private static boolean naForma(Carro c, String filtro) {
		String[] p = filtro.split("\\.");
		try {
			return c.amassado(Amassado.Zona.valueOf(p[0].toUpperCase(Locale.ROOT))) == Integer.parseInt(p[1]);
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	/** Os amassados em texto: "frente 2, teto 1" (só as zonas amassadas), ou "nenhum". */
	private static String amassados(Carro c) {
		StringBuilder b = new StringBuilder();
		for (Amassado.Zona z : Amassado.Zona.values()) {
			if (c.amassado(z) != 0) {
				b.append(b.length() > 0 ? ", " : "").append(z.nome()).append(' ').append(c.amassado(z));
			}
		}
		return (b.length() > 0 ? b.toString() : "nenhum") + (Amassado.encostado(c.amassado()) ? ", encostado" : "");
	}

	static int irCarro(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		String filtro = StringArgumentType.getString(ctx, "filtro");
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Achado> passam = new ArrayList<>();
		List<Achado> perto = new ArrayList<>(carros(rodovias, px, pz, 400, rodovias.trechosPerto(px - 400, pz - 400, px + 400, pz + 400)));
		perto.addAll(carrosDosLotes(rodovias, px, pz, 400));
		perto.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		for (Achado a : perto) {
			if (passa(a, filtro)) {
				passam.add(a);
			}
		}
		if (passam.size() <= indice && !List.of("rua", "avenida", "estacionamento", "posto", "na_calcada").contains(filtro)) {
			passam.clear();
			List<Trecho> estradas = new ArrayList<>(rodovias.trechosPerto(px - 400, pz - 400, px + 400, pz + 400));
			estradas.addAll(rodovias.povoados().trechosPerto(px - 6000, pz - 6000, px + 6000, pz + 6000, 0));
			for (Achado a : carros(rodovias, px, pz, 6000, estradas)) {
				if (passa(a, filtro)) {
					passam.add(a);
				}
			}
		}
		if (passam.size() <= indice) {
			String falha = "[dd] só há " + passam.size() + " carros (" + filtro + ") por perto";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Achado a = passam.get(indice);
		Carro c = a.carro();
		if (vista.equals("aberta")) {
			// do lado do que está aberto: a porta da esquerda, a da direita ou o porta-malas
			vista = c.portaAberta() == 1 ? "diagonal_direita" : c.portaAberta() == 2 ? "tras" : "diagonal";
		}
		// a frente do carro aponta para (-sen rumo, cos rumo); a esquerda de quem dirige, para (cos rumo, sen rumo)
		double r = Math.toRadians(c.rumo());
		double fx = -Math.sin(r);
		double fz = Math.cos(r);
		double ex = Math.cos(r);
		double ez = Math.sin(r);
		double[] para = switch (vista) {
			case "frente" -> new double[] {fx, fz};
			case "tras" -> new double[] {-fx, -fz};
			case "esquerda" -> new double[] {ex, ez};
			case "direita" -> new double[] {-ex, -ez};
			case "diagonal" -> new double[] {(fx + ex) / Math.sqrt(2), (fz + ez) / Math.sqrt(2)};
			case "diagonal_direita" -> new double[] {(fx - ex) / Math.sqrt(2), (fz - ez) / Math.sqrt(2)};
			case "diagonal_tras" -> new double[] {(-fx - ex) / Math.sqrt(2), (-fz - ez) / Math.sqrt(2)};
			default -> new double[] {0, 0};
		};
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		double camX = c.x() + para[0] * distancia;
		double camZ = c.z() + para[1] * distancia;
		double camY = c.chao() + IntegerArgumentType.getInteger(ctx, "altura");
		camY = Math.max(camY, rodovias.greide().chaoEm((int) Math.floor(camX), (int) Math.floor(camZ)) + 2);
		// olhando para o meio do carro (os olhos ficam 1,62 acima dos pés)
		double alvoY = c.chao() + 0.7;
		double horizontal = Math.hypot(c.x() - camX, c.z() - camZ);
		float pitch = vista.equals("cima") ? 90 : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? c.rumo() : (float) Math.toDegrees(Math.atan2(-(c.x() - camX), c.z() - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT,
				"[dd] carro (%s) %d: %s em (%.1f, %.1f, %.1f) no lugar %s, rumo %.0f, inclinação %.1f, cor %06X, ferrugem %d, vidro %d%s%s%s%s%s; amassados: %s",
				filtro, indice, c.tipo().nome(), c.x(), c.chao(), c.z(), a.lugar(), c.rumo(), c.inclinacao(),
				c.cor(), c.ferrugem(), c.vidro(), c.rodas() == 1 ? ", só os aros" : c.rodas() == 2 ? ", sem rodas" : "",
				c.portaAberta() >= 0 ? ", porta aberta " + c.portaAberta() : "",
				c.portaFaltando() >= 0 ? ", sem a porta " + c.portaFaltando() : "",
				c.deRodas() ? "" : String.format(Locale.ROOT, ", %s (rolagem %.0f, apoio %s)", c.postura().name().toLowerCase(Locale.ROOT), c.rolagem(),
						c.apoio().name().toLowerCase(Locale.ROOT)),
				c.fila() > 0 ? ", engarrafamento de " + c.fila() : "", amassados(c));
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	static int carros(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Achado> achados = new ArrayList<>(carros(rodovias, px, pz, raio, rodovias.trechosPerto(px - raio, pz - raio, px + raio, pz + raio)));
		achados.addAll(carrosDosLotes(rodovias, px, pz, raio));
		Map<String, Integer> porVia = new TreeMap<>();
		Map<String, Integer> porTipo = new TreeMap<>();
		Map<String, Integer> estado = new LinkedHashMap<>();
		for (String chave : new String[] {"capotados", "de_lado", "na_diagonal", "batidos", "em_engarrafamento", "so_os_aros", "sem_rodas", "porta_aberta", "porta_faltando", "vidro_inteiro",
				"vidro_trincado", "sem_vidro", "sem_ferrugem", "ferrugem_1", "ferrugem_2", "ferrugem_3", "na_laje", "amassados", "amassado_pesado",
				"engavetados", "no_poste", "na_calcada"}) {
			estado.put(chave, 0);
		}
		for (Achado a : achados) {
			Carro c = a.carro();
			porVia.merge(a.lugar(), 1, Integer::sum);
			porTipo.merge(c.tipo().nome(), 1, Integer::sum);
			estado.merge("capotados", c.capotado() ? 1 : 0, Integer::sum);
			estado.merge("de_lado", c.postura() == Postura.Jeito.DE_LADO || c.postura() == Postura.Jeito.TOMBADO ? 1 : 0, Integer::sum);
			estado.merge("na_diagonal", c.postura() == Postura.Jeito.NA_DIAGONAL ? 1 : 0, Integer::sum);
			estado.merge("batidos", batido(a) ? 1 : 0, Integer::sum);
			estado.merge("em_engarrafamento", c.fila() > 0 ? 1 : 0, Integer::sum);
			estado.merge("so_os_aros", c.rodas() == 1 ? 1 : 0, Integer::sum);
			estado.merge("sem_rodas", c.rodas() == 2 ? 1 : 0, Integer::sum);
			estado.merge("porta_aberta", c.portaAberta() >= 0 ? 1 : 0, Integer::sum);
			estado.merge("porta_faltando", c.portaFaltando() >= 0 ? 1 : 0, Integer::sum);
			estado.merge(c.vidro() == 0 ? "vidro_inteiro" : c.vidro() == 1 ? "vidro_trincado" : "sem_vidro", 1, Integer::sum);
			estado.merge(c.ferrugem() == 0 ? "sem_ferrugem" : "ferrugem_" + c.ferrugem(), 1, Integer::sum);
			estado.merge("na_laje", naLaje(a) ? 1 : 0, Integer::sum);
			estado.merge("amassados", Amassado.algum(c.amassado()) ? 1 : 0, Integer::sum);
			boolean pesado = false;
			for (Amassado.Zona z : Amassado.Zona.values()) {
				pesado |= Amassado.pesado(c.amassado(), z);
			}
			estado.merge("amassado_pesado", pesado ? 1 : 0, Integer::sum);
			estado.merge("engavetados", Amassado.encostado(c.amassado()) ? 1 : 0, Integer::sum);
			estado.merge("no_poste", passa(a, "no_poste") ? 1 : 0, Integer::sum);
			estado.merge("na_calcada", passa(a, "na_calcada") ? 1 : 0, Integer::sum);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", px, "z", pz));
		json.put("raio", raio);
		json.put("carros", achados.size());
		json.put("por_via", porVia);
		json.put("por_tipo", porTipo);
		json.put("como_estao", estado);
		try {
			Path pasta = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("carros.json"), new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] carros '%s': %d a até %d blocos, por via %s, por tipo %s", nome, achados.size(), raio, porVia,
				porTipo);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
