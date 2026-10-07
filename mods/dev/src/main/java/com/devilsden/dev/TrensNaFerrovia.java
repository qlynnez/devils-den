package com.devilsden.dev;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Composicoes;
import com.devilsden.carros.NaFerrovia;
import com.devilsden.carros.NaFerrovia.Cena;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Terminais;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Os trens e o maquinário no mundo (M4A1b, parte 2: o mod Carros, Composicoes), debaixo de {@code /dd ferrovia}:
 * <pre>
 * /dd ferrovia ir TIPO INDICE VISTA DIST ALT   (IrNaFerrovia) com TIPO trem (qualquer composição), parado (no pátio, com
 *                                              locomotiva), vagao_solto (no pátio, sem locomotiva), descarrilado (na garganta do
 *                                              pátio), sanfona, na_linha (parado nos trilhos da linha), empilhadeira,
 *                                              reach_stacker e auto_de_linha: a câmera em volta do primeiro veículo do grupo (a
 *                                              cabeça da composição, ou a máquina), na frente dele (ao_longo), contra, lado,
 *                                              outro_lado, diagonal ou cima
 * </pre>
 * e a contagem por lugar do /dd ferrovia carga (CargaNaFerrovia: os trens e as máquinas postos, por cena, e se conferem com a
 * planta do terminal). Procura nos lugares a até 1.500 blocos e, se não acha, a até 6.000 (os trens da linha ficam a até
 * Composicoes.ALCANCE_DOS_TRENS do terminal deles).
 */
final class TrensNaFerrovia {
	static final List<String> TIPOS = List.of("trem", "parado", "vagao_solto", "descarrilado", "sanfona", "na_linha", "empilhadeira", "reach_stacker",
			"auto_de_linha");

	/** O que foi posto num lugar: as composições, as máquinas, os veículos, se conferem com a planta e os grupos por cena. */
	record Contagem(int trens, int maquinas, int veiculos, boolean conferem, Map<String, Integer> cenas) {
		Map<String, Object> json() {
			Map<String, Object> j = new LinkedHashMap<>();
			j.put("trens", this.trens);
			j.put("maquinas", this.maquinas);
			j.put("veiculos", this.veiculos);
			j.put("conferem", this.conferem);
			j.put("cenas", this.cenas);
			return j;
		}
	}

	/** O primeiro veículo de um grupo, a descrição e a distância até quem chamou. */
	private record Alvo(NaFerrovia v, String descricao, double distancia) {
	}

	private TrensNaFerrovia() {
	}

	/** A contagem do lugar do terminal (Composicoes.doLugar: a mesma conta do Estacionar). */
	static Contagem contagem(Rodovias r, PlantaDoTerminal p) {
		List<NaFerrovia> vs = Composicoes.doLugar(r, p);
		Map<Integer, Cena> grupos = new TreeMap<>();
		for (NaFerrovia v : vs) {
			grupos.putIfAbsent(v.grupo(), v.cena());
		}
		int trens = 0;
		int maquinas = 0;
		Map<String, Integer> cenas = new TreeMap<>();
		for (Cena c : grupos.values()) {
			trens += c.trem() ? 1 : 0;
			maquinas += c.trem() ? 0 : 1;
			cenas.merge(c.name().toLowerCase(Locale.ROOT), 1, Integer::sum);
		}
		return new Contagem(trens, maquinas, vs.size(), trens == p.trens() && maquinas == p.maquinasSoltas(), cenas);
	}

	private static boolean serve(Cena c, String tipo) {
		return switch (tipo) {
			case "trem" -> c.trem();
			case "parado" -> c == Cena.PARADO;
			case "vagao_solto" -> c == Cena.VAGOES_SOLTOS;
			case "descarrilado" -> c == Cena.DESCARRILADO;
			case "sanfona" -> c == Cena.SANFONA;
			case "na_linha" -> c == Cena.NA_LINHA;
			case "empilhadeira" -> c == Cena.EMPILHADEIRA;
			case "reach_stacker" -> c == Cena.REACH_STACKER;
			default -> c == Cena.AUTO_DE_LINHA;
		};
	}

	/** Os grupos do TIPO a até 'raio' de (px, pz), pelo primeiro veículo de cada um, do mais perto ao mais longe. */
	private static List<Alvo> alvos(Rodovias r, String tipo, int px, int pz, int raio) {
		List<Alvo> saida = new ArrayList<>();
		for (Terminais.Terminal t : r.ferrovias().terminaisPerto(px - raio, pz - raio, px + raio, pz + raio, Composicoes.ALCANCE_DOS_TRENS)) {
			PlantaDoTerminal p = r.plantaDoTerminal(t.metropole());
			if (p == null) {
				continue;
			}
			List<NaFerrovia> vs = Composicoes.doLugar(r, p);
			Set<Integer> vistos = new HashSet<>();
			for (NaFerrovia v : vs) {
				if (v.emCima() || v.carro().tipo() == TipoDeCarro.TRUQUE || !serve(v.cena(), tipo) || !vistos.add(v.grupo())) {
					continue;
				}
				double d = Math.hypot(v.carro().x() - px, v.carro().z() - pz);
				if (d > raio) {
					continue;
				}
				long n = vs.stream().filter(o -> o.grupo() == v.grupo()).count();
				String descricao = String.format(Locale.ROOT, "%s (%s, %d veículos no grupo) do lugar de %d,%d", v.cena().name().toLowerCase(Locale.ROOT),
						v.carro().tipo().nome(), n, t.metropole().x(), t.metropole().z());
				saida.add(new Alvo(v, descricao, d));
			}
		}
		saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return saida;
	}

	static int ir(CommandContext<CommandSourceStack> ctx, ServerPlayer jogador, Rodovias rodovias, String tipo, int indice, String vista) {
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Alvo> achados = alvos(rodovias, tipo, px, pz, 1500);
		if (achados.size() <= indice) {
			achados = alvos(rodovias, tipo, px, pz, 6000);
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " lugares (" + tipo + ") da ferrovia a até 6000 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Alvo a = achados.get(indice);
		Carro c = a.v().carro();
		double r = Math.toRadians(c.rumo());
		CargaNaFerrovia.mirar(ctx, jogador, rodovias, c.x(), c.chao(), c.z(), -Math.sin(r), Math.cos(r), vista);
		String texto = String.format(Locale.ROOT, "[dd] ferrovia (%s) %d: %s, em (%.1f, %.2f, %.1f), rumo %.0f, rolagem %.0f, %.0f blocos daqui", tipo, indice,
				a.descricao(), c.x(), c.chao(), c.z(), c.rumo(), c.rolagem(), a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
