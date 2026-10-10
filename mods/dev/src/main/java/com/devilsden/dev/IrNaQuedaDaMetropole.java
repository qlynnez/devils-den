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
import java.util.TreeMap;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * As QUEDAS DE AVIÃO DENTRO DAS METRÓPOLES (M4A2h-a, 10/10/2026; QuedaNaMetropole, das Ruínas), debaixo de {@code /dd metropole} (ao lado
 * da rotatória, IrNaRotatoria):
 * <pre>
 * /dd metropole quedas RAIO NOME [caminho]   as metrópoles SORTEADAS a até RAIO blocos (até 64.000), só pelo dado (a semente da cidade com
 *                                             o sal da queda: milissegundos, sem gerar nada nem fazer planta); com "caminho", a planta de
 *                                             cada sorteada e o resumo do caminho da queda (a planta inteira, na thread do servidor: sem
 *                                             medida no jogo ainda; a primeira chegada perto de uma metrópole, no M3c3, parava o servidor
 *                                             ~5,4 s com o terreno), em saida/NOME/quedas_nas_metropoles.json: a caixa, as metrópoles da caixa, as
 *                                             sorteadas (o dado, o raio, o metrô, o aeroporto), as achadas, as sem lugar e os motivos das
 *                                             recusas; de cada achada o jeito, a família, o lugar de D, D, T, E, S, a tentativa, os prédios
 *                                             golpeados por classe, os estados trocados, as explosões tiradas e as medidas do chão cru
 * </pre>
 * A chave "todas" do mundo de teste (ChaveDaQuedaNaMetropole: salva no mundo) passa por cima do dado: o chat diz se ela está ligada. O
 * número exato de sorteadas de uma caixa é a trava de coerência do roteiro (a parte e confere pela semente do jogo).
 */
final class IrNaQuedaDaMetropole {
	/**
	 * O maior raio da caixa (128.000 × 128.000, ~16.400 km²: ~430 células de metrópole, ~210 metrópoles pela densidade dos mundos de teste,
	 * ~10 sorteadas).
	 */
	private static final int RAIO_MAXIMO = 64000;

	private IrNaQuedaDaMetropole() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("metropole").then(Commands.literal("quedas")
				.then(Commands.argument("raio", IntegerArgumentType.integer(64, RAIO_MAXIMO)).then(Commands.argument("nome", StringArgumentType.word())
						.executes(c -> quedas(c, false)).then(Commands.literal("caminho").executes(c -> quedas(c, true))))))));
	}

	/** As metrópoles da caixa de raio 'raio' em volta de (px, pz), na ordem das células. */
	static List<Povoado> daCaixa(Povoados povoados, int px, int pz, int raio) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = Math.floorDiv(px - raio, Povoados.CELULA_METROPOLE); cx <= Math.floorDiv(px + raio, Povoados.CELULA_METROPOLE); cx++) {
			for (int cz = Math.floorDiv(pz - raio, Povoados.CELULA_METROPOLE); cz <= Math.floorDiv(pz + raio, Povoados.CELULA_METROPOLE); cz++) {
				Povoado m = povoados.metropoleDaCelula(cx, cz);
				if (m != null && Math.abs(m.x() - px) <= raio && Math.abs(m.z() - pz) <= raio) {
					l.add(m);
				}
			}
		}
		return l;
	}

	/** O resumo do caminho de uma queda (o JSON e o chat). */
	static Map<String, Object> caminho(Plano q) {
		Map<String, Object> c = new LinkedHashMap<>();
		c.put("achada", !q.semLugar());
		c.put("motivos_das_recusas", q.motivos());
		if (q.semLugar()) {
			return c;
		}
		c.put("jeito", q.jeito().name().toLowerCase(Locale.ROOT));
		c.put("jeito_sorteado", q.jeitoSorteado().name().toLowerCase(Locale.ROOT));
		c.put("familia", q.familia());
		c.put("toneis", q.variante().toneis());
		c.put("do_aeroporto", q.doAeroporto());
		c.put("lugar_de_D", q.lugar().name().toLowerCase(Locale.ROOT));
		c.put("tentativa", q.tentativa() + 1);
		c.put("D", ponto(q.planejado()[0], q.planejado()[1]));
		c.put("T", ponto(q.toque()[0], q.toque()[2]));
		c.put("E", ponto(q.entrada()[0], q.entrada()[2]));
		c.put("S", ponto(q.parada()[0], q.parada()[2]));
		c.put("onde_parou", q.ondeParou().name().toLowerCase(Locale.ROOT));
		c.put("descida_graus", Math.round(Math.toDegrees(q.descida()) * 10) / 10.0);
		c.put("voo", Math.round(q.voo()));
		c.put("deslize_ate_S", Math.round(q.sParada() - q.sToque()));
		c.put("primeiro_toque_acima_da_rua", Math.round(q.primeiroToque() * 10) / 10.0);
		Map<String, Integer> classes = new TreeMap<>();
		boolean silhueta = false;
		for (Corte co : q.cortes()) {
			classes.merge(co.classe().letra, 1, Integer::sum);
			silhueta |= co.silhueta();
		}
		c.put("predios_por_classe", classes);
		c.put("silhueta", silhueta);
		c.put("cauda", q.cauda().pose().name().toLowerCase(Locale.ROOT));
		c.put("fogo", q.fogo().tem());
		c.put("estados_trocados", q.estadosTrocados().size());
		c.put("explosoes_tiradas", q.explosoesTiradas().size());
		c.put("montes", q.montes().size());
		c.put("destrocos_do_ar", q.destrocos().size());
		c.put("medidas_do_chao_cru", q.medidasDoChaoCru());
		c.put("ms_do_caminho", Math.round(q.msDoCaminho() * 10) / 10.0);
		c.put("ms_do_plano", Math.round(q.msDoPlano() * 10) / 10.0);
		return c;
	}

	static List<Long> ponto(double x, double z) {
		return List.of(Math.round(x), Math.round(z));
	}

	/** O /dd metropole quedas RAIO NOME [caminho]: as sorteadas da caixa em saida/NOME/quedas_nas_metropoles.json e o resumo no chat. */
	private static int quedas(CommandContext<CommandSourceStack> ctx, boolean comCaminho) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Rodovias rodovias = Rodovias.de(fonte.getLevel());
		QuedaNaMetropole.Regras regras = rodovias.regrasDaQueda();
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		List<Povoado> caixa = daCaixa(rodovias.povoados(), centro.getX(), centro.getZ(), raio);
		List<Map<String, Object>> sorteadas = new ArrayList<>();
		Map<String, Integer> motivos = new TreeMap<>();
		int achadas = 0;
		int semLugar = 0;
		for (Povoado m : caixa) {
			if (!QuedaNaMetropole.tem(rodovias.povoados(), m, regras)) {
				continue;
			}
			Map<String, Object> s = new LinkedHashMap<>();
			s.put("centro", ponto(m.x(), m.z()));
			s.put("raio", m.raio());
			s.put("dado", Math.round(QuedaNaMetropole.dado(rodovias.povoados(), m) * 10000) / 10000.0);
			s.put("metro", m.raio() >= PlantaDoMetro.RAIO_MINIMO);
			s.put("aeroporto", Aeroportos.tem(m));
			s.put("distancia", Math.round(Math.hypot(m.x() - centro.getX(), m.z() - centro.getZ())));
			if (comCaminho) {
				PlantaDaMetropole pl = rodovias.plantaDaMetropole(m);
				// o plano da sorteada, com o sem lugar (o queda() da planta é null nele: o contrato das partes b, c e d)
				Plano q = pl.quedaSorteada();
				Map<String, Object> c = caminho(q);
				s.put("caminho", c);
				if (q.semLugar()) {
					semLugar++;
				} else {
					achadas++;
				}
				q.motivos().forEach((k, n) -> motivos.merge(k, n, Integer::sum));
			}
			sorteadas.add(s);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("caixa", Map.of("centro", ponto(centro.getX(), centro.getZ()), "raio", raio));
		json.put("chave_todas", regras.todas());
		json.put("chance", regras.chance());
		json.put("metropoles_na_caixa", caixa.size());
		json.put("sorteadas", sorteadas.size());
		if (comCaminho) {
			json.put("achadas", achadas);
			json.put("sem_lugar", semLugar);
			json.put("motivos_das_recusas", motivos);
		}
		json.put("tempo_ms", Math.round((System.nanoTime() - inicio) / 1e6));
		json.put("lista", sorteadas);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("quedas_nas_metropoles.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] metropole quedas '%s' (raio %d%s): %d metrópoles na caixa, %d sorteadas%s; %.1f s", nome, raio,
				regras.todas() ? ", a chave TODAS ligada neste mundo" : "", caixa.size(), sorteadas.size(),
				comCaminho ? String.format(Locale.ROOT, ", %d achadas, %d sem lugar (os motivos %s)", achadas, semLugar, motivos) : "",
				(System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
