package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Obra;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Passagem;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Perfil;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Tipo;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.TrechoDeObra;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * Os comandos da ferrovia (M4A1a), debaixo de {@code /dd}:
 * <pre>
 * /dd ferrovia perfil RAIO NOME   o perfil das linhas e dos ramais a até RAIO blocos de quem chamou, pela conta (sem gerar
 *                                 terreno; o chão é o cru, do gerador), em saida/NOME/ferrovia_perfil.json: os km, a parte
 *                                 de cada obra (leito, túnel, viaduto), os túneis por km, os cruzamentos por tipo (nível,
 *                                 por cima, por baixo, cortada), e o custo (as medidas do chão e o tempo)
 * </pre>
 * Os pátios entram só na contagem (são planos). O mapa da malha está no /dd povoados (MalhaFerroviaria).
 */
public final class ComandosFerrovia {
	private ComandosFerrovia() {
	}

	static int perfil(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Rodovias rodovias = Rodovias.de(fonte.getLevel());
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		int px = centro.getX();
		int pz = centro.getZ();
		long inicio = System.nanoTime();
		String custoAntes = rodovias.custo();
		List<Trilho> trilhos = rodovias.ferrovias().trilhosPerto(px - raio, pz - raio, px + raio, pz + raio, 0);
		PerfilDoTrilho perfis = rodovias.perfilDoTrilho();
		double[] kmPorPapel = new double[Papel.values().length];
		double[] kmPorObra = new double[Obra.values().length];
		int[] porTipo = new int[Tipo.values().length];
		int tuneis = 0;
		int viadutos = 0;
		double subidaMaxima = 0;
		List<Map<String, Object>> lista = new ArrayList<>();
		for (Trilho t : trilhos) {
			double km = t.trecho().comprimento() / 1000;
			kmPorPapel[t.papel().ordinal()] += km;
			if (t.papel() == Papel.PATIO) {
				continue;
			}
			Perfil p = perfis.perfil(t);
			int tuneisAqui = 0;
			Map<String, Double> obras = new LinkedHashMap<>();
			for (TrechoDeObra o : p.obras()) {
				kmPorObra[o.obra().ordinal()] += (o.s1() - o.s0()) / 1000;
				obras.merge(o.obra().name().toLowerCase(Locale.ROOT), Math.round(o.s1() - o.s0()) / 1000.0, Double::sum);
				tuneisAqui += o.obra() == Obra.TUNEL ? 1 : 0;
				viadutos += o.obra() == Obra.VIADUTO ? 1 : 0;
			}
			tuneis += tuneisAqui;
			Map<String, Integer> tipos = new LinkedHashMap<>();
			for (Passagem pa : p.passagens()) {
				porTipo[pa.tipo().ordinal()]++;
				tipos.merge(pa.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			double minimo = Double.MAX_VALUE;
			double maximo = -Double.MAX_VALUE;
			for (int i = 0; i < p.s().length; i++) {
				minimo = Math.min(minimo, p.h()[i]);
				maximo = Math.max(maximo, p.h()[i]);
				if (i > 0 && p.s()[i] > p.s()[i - 1]) {
					subidaMaxima = Math.max(subidaMaxima, Math.abs(p.h()[i] - p.h()[i - 1]) / (p.s()[i] - p.s()[i - 1]));
				}
			}
			Map<String, Object> item = new LinkedHashMap<>();
			item.put("papel", t.papel().name().toLowerCase(Locale.ROOT));
			item.put("semente", t.semente());
			item.put("de", List.of(t.trecho().a().x(), t.trecho().a().z()));
			item.put("ate", List.of(t.trecho().b().x(), t.trecho().b().z()));
			item.put("km", Math.round(km * 100) / 100.0);
			item.put("altura", List.of(Math.round(minimo * 10) / 10.0, Math.round(maximo * 10) / 10.0));
			item.put("obras_km", obras);
			item.put("tuneis", tuneisAqui);
			item.put("passagens", tipos);
			lista.add(item);
		}
		double kmVias = kmPorPapel[Papel.LINHA.ordinal()] + kmPorPapel[Papel.RAMAL.ordinal()];
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", px, "z", pz));
		json.put("raio", raio);
		json.put("km", Map.of("linha", arredondar(kmPorPapel[Papel.LINHA.ordinal()]), "ramal", arredondar(kmPorPapel[Papel.RAMAL.ordinal()]), "patio",
				arredondar(kmPorPapel[Papel.PATIO.ordinal()])));
		Map<String, Object> parte = new LinkedHashMap<>();
		for (Obra o : Obra.values()) {
			if (o != Obra.PATIO) {
				parte.put(o.name().toLowerCase(Locale.ROOT), kmVias == 0 ? 0 : Math.round(1000 * kmPorObra[o.ordinal()] / kmVias) / 10.0);
			}
		}
		json.put("obras_porcento", parte);
		json.put("tuneis", tuneis);
		json.put("tuneis_por_km", kmVias == 0 ? 0 : Math.round(100 * tuneis / kmVias) / 100.0);
		json.put("viadutos", viadutos);
		Map<String, Integer> tipos = new LinkedHashMap<>();
		for (Tipo t : Tipo.values()) {
			tipos.put(t.name().toLowerCase(Locale.ROOT), porTipo[t.ordinal()]);
		}
		json.put("passagens", tipos);
		json.put("subida_maxima", Math.round(subidaMaxima * 10000) / 10000.0);
		json.put("custo_antes", custoAntes);
		json.put("custo_depois", rodovias.custo());
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		json.put("trilhos", lista);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("ferrovia_perfil.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT,
				"[dd] ferrovia perfil '%s': %.1f km de linha e ramal a até %d blocos; obras %s; %.2f túneis por km; passagens %s; %.1f s", nome, kmVias,
				raio, parte, kmVias == 0 ? 0 : tuneis / kmVias, tipos, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static double arredondar(double km) {
		return Math.round(km * 10) / 10.0;
	}
}
