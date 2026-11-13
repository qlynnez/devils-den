package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.estrada.Rodovias;

/**
 * A FRENTE 4C NO CHUNK (a decoração parte 3, a onda 4, 05/11/2026; a RegraDa4C): o lugar único por onde o Estacionar chama o que a 4C põe nos
 * veículos dele. No veiculosDoChunk (depois dos de antes, dos da 2C e dos da 3C, antes dos filtros da queda e da coleta):
 * <ul>
 * <li>as TROCAS NO LUGAR: a viatura com os acessórios (Viaturas4C), o caminhão de bombeiro com as persianas abertas (Bombeiros4C), o caminhão
 * do resgate na rodovia que vira o auto-resgate;</li>
 * <li>os veículos NOVOS: a frota nas baias vazias e o auto-escada dos quartéis (Bombeiros4C), a carreta de contêiner na fila de bagagem e o CCI
 * do aeroporto (Aeroporto4C), a perfuratriz e o pipa da mina (NaMineradora4C), a bicicleta infantil da calçada (Calcada4C);</li>
 * <li>os MIÚDOS: o que caiu das persianas abertas, os calços nas rodas do nariz dos aviões (os do chunk).</li>
 * </ul>
 * As bases militares são do NaBase (NaBase4C, pelo NaBase.perto). Cada coisa num sorteio à parte: nada de antes anda.
 */
public final class Veiculos4C {
	private Veiculos4C() {
	}

	static boolean noChunk(int x, int z, int x0, int z0) {
		return x >= x0 && x <= x0 + 15 && z >= z0 && z <= z0 + 15;
	}

	/**
	 * Os veículos da 4C do chunk de (x0, z0): troca no lugar os de antes, soma os novos em 'carros', guarda as poses (a base 9) e os miúdos (só
	 * os do chunk).
	 */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros, Map<Carro, Mecanismo> poses, List<Miudos2C.Miudo> miudos) {
		List<Miudos2C.Miudo> novos = new ArrayList<>();
		// o caminhão do resgate na rodovia (o da 2C) que vira o auto-resgate: pela semente dele, na lista do resgate
		Map<Long, Bombeiros4C.Item> doResgate = new HashMap<>();
		for (Carro c : Resgates.perto(rodovias, x0, z0, x0 + 15, z0 + 15).veiculos()) {
			if (c.tipo() == TipoDeCarro.BOMBEIRO) {
				Bombeiros4C.Item it = Bombeiros4C.doResgate(rodovias, c);
				if (it != null) {
					doResgate.put(c.semente(), it);
				}
			}
		}
		for (int i = 0; i < carros.size(); i++) {
			Carro c = carros.get(i);
			if (c.tipo() == TipoDeCarro.POLICIA) {
				carros.set(i, Viaturas4C.trocada(c));
			} else if (c.tipo() == TipoDeCarro.BOMBEIRO) {
				Bombeiros4C.Item r = doResgate.get(c.semente());
				if (r != null) {
					carros.set(i, r.carro());
					poses.put(r.carro(), r.mecanismo());
					novos.addAll(Bombeiros4C.caidos(r.carro(), r.mecanismo()));
					continue;
				}
				Object[] p = Bombeiros4C.persianas(c);
				if (p != null) {
					Carro n = (Carro) p[0];
					Mecanismo m = (Mecanismo) p[1];
					carros.set(i, n);
					poses.put(n, m);
					novos.addAll(Bombeiros4C.caidos(n, m));
				}
			}
		}
		// a frota nas baias e o auto-escada dos quartéis
		for (Bombeiros4C.Item it : Bombeiros4C.perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.add(it.carro());
			if (it.mecanismo() != Mecanismo.REPOUSO) {
				poses.put(it.carro(), it.mecanismo());
			}
			novos.addAll(Bombeiros4C.caidos(it.carro(), it.mecanismo()));
		}
		// a perfuratriz e o pipa da mina (a pose da base 9 da perfuratriz)
		for (NaMineradora3C.Maquina m : NaMineradora4C.perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.add(m.carro());
			if (m.mecanismo() != Mecanismo.REPOUSO) {
				poses.put(m.carro(), m.mecanismo());
			}
		}
		// a bicicleta infantil da calçada
		for (Calcada4C.Item it : Calcada4C.perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.add(it.carro());
		}
		for (Miudos2C.Miudo m : novos) {
			if (noChunk(m.x(), m.z(), x0, z0)) {
				miudos.add(m);
			}
		}
	}

	// ============================================================================================ a câmera (o /dd veiculos4c do devilsden_dev)
	/** As coisas que a câmera procura (o /dd veiculos4c ir COISA ...). */
	public static final List<String> COISAS = List.of("viatura_antena", "viatura_antena_torta", "viatura_antena_partida", "viatura_farol",
			"viatura_giroflex_torto", "viatura_giroflex_pendurado", "viatura_microfone", "viatura_colete", "persianas", "persianas_todas",
			"persianas_caidas", "auto_resgate", "auto_resgate_aberto", "auto_tanque", "picape_de_comando", "auto_resgate_no_resgate", "auto_escada",
			"auto_escada_erguida", "auto_escada_janela", "auto_escada_torta", "jipe_carregado", "caminhao_carregado", "blindado_carregado",
			"helicoptero_amarrado", "helicoptero_resgate", "helicoptero_escorado", "pa_do_rotor", "tanque_militar", "tanque_na_linha",
			"shelter_comunicacoes", "shelter_ambulancia", "shelter_apeado", "reboque", "reboque_engatado", "carreta_de_conteiner", "cci_no_quartel",
			"cci_no_destroco", "calcos", "caixa_de_isopor", "perfuratriz", "perfuratriz_em_pe", "perfuratriz_deitada", "perfuratriz_torta", "pipa",
			"bicicleta_infantil", "bicicleta_infantil_tombada", "bicicleta_infantil_na_escola");

	/** Um alvo da câmera: o meio, o chão, o rumo (o do jogo) e o que é. */
	public record Alvo(double x, double y, double z, float rumo, String texto) {
	}

	private static Alvo alvo(Carro c, String texto) {
		return new Alvo(c.x(), c.chao(), c.z(), c.rumo(), String.format(java.util.Locale.ROOT, "%s (%s) em (%.1f, %.1f, %.1f)", c.tipo().nome(), texto,
				c.x(), c.chao(), c.z()));
	}

	private static boolean tem(Carro c, String extra) {
		return (c.extras() & c.tipo().bit(extra)) != 0;
	}

	/** Os alvos da coisa no quadrado de lado 2 'raio' em volta de (px, pz), do mais perto para o mais longe (a mesma conta que o mundo põe). */
	public static List<Alvo> achar(Rodovias r, String coisa, int px, int pz, int raio) {
		int x0 = px - raio;
		int z0 = pz - raio;
		int x1 = px + raio;
		int z1 = pz + raio;
		List<Alvo> l = new ArrayList<>();
		if (coisa.startsWith("viatura") || coisa.startsWith("persianas") || coisa.startsWith("auto_") || coisa.equals("picape_de_comando")) {
			acharNaCidade(r, coisa, x0, z0, x1, z1, l);
		} else if (coisa.startsWith("jipe") || coisa.startsWith("caminhao") || coisa.startsWith("blindado") || coisa.startsWith("helicoptero")
				|| coisa.equals("pa_do_rotor") || coisa.startsWith("tanque") || coisa.startsWith("shelter") || coisa.startsWith("reboque")) {
			acharNasBases(r, coisa, x0, z0, x1, z1, l);
		} else if (coisa.startsWith("carreta") || coisa.startsWith("cci") || coisa.equals("calcos") || coisa.equals("caixa_de_isopor")) {
			acharNosAeroportos(r, coisa, x0, z0, x1, z1, l);
		} else if (coisa.startsWith("perfuratriz") || coisa.equals("pipa")) {
			com.devilsden.ruinas.mineradora.MineradorasDoMundo md = com.devilsden.ruinas.mineradora.MineradorasDoMundo.de(r);
			for (com.devilsden.ruinas.mineradora.PlantaDaMineradora p : md.perto(x0, z0, x1, z1, 0)) {
				for (NaMineradora3C.Maquina m : NaMineradora4C.daMina(md, p)) {
					boolean perf = m.carro().tipo() == TipoDeCarro.PERFURATRIZ;
					if (coisa.equals("pipa") && !perf || coisa.equals("perfuratriz") && perf || perf && coisa.equals("perfuratriz_" + m.cena())) {
						l.add(alvo(m.carro(), m.cena()));
					}
				}
			}
		} else if (coisa.startsWith("bicicleta_infantil")) {
			// as ruas das cidades do retângulo (⛑ 06/11/2026: o trechosPerto dá as ruas só das cidades perto do meio dele)
			java.util.Set<Long> vistos = new java.util.HashSet<>();
			List<com.devilsden.ruinas.povoado.Povoados.Trecho> ruas = new ArrayList<>();
			for (com.devilsden.ruinas.cidade.Planta planta : plantasDasCidades(r, x0, z0, x1, z1)) {
				if (planta instanceof com.devilsden.ruinas.cidade.PlantaDaVila v) {
					ruas.addAll(v.ruas());
				} else if (planta instanceof com.devilsden.ruinas.cidade.PlantaDaMetropole m) {
					ruas.addAll(m.ruas());
				}
			}
			for (com.devilsden.ruinas.povoado.Povoados.Trecho t : ruas) {
				if (!t.rua() || !vistos.add(t.semente())) {
					continue;
				}
				for (Calcada4C.Item it : Calcada4C.daRua(r, t)) {
					if (coisa.equals("bicicleta_infantil") || coisa.equals("bicicleta_infantil_tombada") && it.cena().equals("tombada")
							|| coisa.equals("bicicleta_infantil_na_escola") && it.onde().equals("escola")) {
						l.add(alvo(it.carro(), it.cena()));
					}
				}
			}
		}
		l.removeIf(a -> Math.abs(a.x() - px) > raio || Math.abs(a.z() - pz) > raio);
		l.sort((a, b) -> Double.compare(Math.hypot(a.x() - px, a.z() - pz), Math.hypot(b.x() - px, b.z() - pz)));
		return l;
	}

	/**
	 * As plantas das cidades (as vilas e as metrópoles) que encostam no retângulo, célula a célula (⛑ 06/11/2026: o Rodovias.plantasPerto só olha
	 * os povoados das células em volta do MEIO do retângulo, ~6.000 blocos; a busca larga não via as metrópoles de longe); até 6.000 de lado,
	 * também as de beira de rodovia e as outras do plantasPerto (as mesmas do mundo).
	 */
	static List<com.devilsden.ruinas.cidade.Planta> plantasDasCidades(Rodovias r, int x0, int z0, int x1, int z1) {
		List<com.devilsden.ruinas.cidade.Planta> l = new ArrayList<>();
		java.util.Set<Object> vistas = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
		if (x1 - x0 <= 12000) {
			for (com.devilsden.ruinas.cidade.Planta p : r.plantasPerto(x0, z0, x1, z1)) {
				if (vistas.add(p)) {
					l.add(p);
				}
			}
		}
		int celula = com.devilsden.ruinas.povoado.Povoados.CELULA_VILA;
		for (int cx = Math.floorDiv(x0, celula) - 1; cx <= Math.floorDiv(x1, celula) + 1; cx++) {
			for (int cz = Math.floorDiv(z0, celula) - 1; cz <= Math.floorDiv(z1, celula) + 1; cz++) {
				com.devilsden.ruinas.povoado.Povoados.Povoado no = r.povoados().noDaCelula(cx, cz);
				if (no == null) {
					continue;
				}
				double dx = Math.max(0, Math.max(x0 - no.x(), no.x() - x1));
				double dz = Math.max(0, Math.max(z0 - no.z(), no.z() - z1));
				if (Math.hypot(dx, dz) > no.raio() + 40) {
					continue;
				}
				com.devilsden.ruinas.cidade.Planta p = no.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(no)
						: r.planta(no);
				if (vistas.add(p)) {
					l.add(p);
				}
			}
		}
		return l;
	}

	/** As viaturas das delegacias, as persianas, a frota e o auto-escada dos quartéis, o auto-resgate do resgate na rodovia. */
	private static void acharNaCidade(Rodovias r, String coisa, int x0, int z0, int x1, int z1, List<Alvo> l) {
		for (com.devilsden.ruinas.cidade.Planta planta : plantasDasCidades(r, x0, z0, x1, z1)) {
			for (com.devilsden.ruinas.cidade.Predio p : planta.predios()) {
				if (p.x1() < x0 || p.x0() > x1 || p.z1() < z0 || p.z0() > z1) {
					continue;
				}
				if (p.tipo() == com.devilsden.ruinas.cidade.Predio.Tipo.DELEGACIA && coisa.startsWith("viatura")) {
					for (Carro c0 : NaFrente.doPredio(r, p)) {
						Carro c = Viaturas4C.trocada(c0);
						if (c.tipo() == TipoDeCarro.POLICIA && daViatura(c, coisa)) {
							l.add(alvo(c, coisa));
						}
					}
				}
				if (p.tipo() != com.devilsden.ruinas.cidade.Predio.Tipo.BOMBEIROS) {
					continue;
				}
				if (coisa.startsWith("persianas")) {
					List<Carro> doQuartel = new ArrayList<>(NaFrente.doPredio(r, p));
					doQuartel.addAll(NoQuartel.doPredio(r, planta, p).veiculos());
					for (Carro c0 : doQuartel) {
						Object[] pa = Bombeiros4C.persianas(c0);
						if (pa == null) {
							continue;
						}
						Carro c = (Carro) pa[0];
						Mecanismo m = (Mecanismo) pa[1];
						boolean todas = m.base9().faltando() == 0xFF;
						boolean caidas = !Bombeiros4C.caidos(c, m).isEmpty();
						if (coisa.equals("persianas") || coisa.equals("persianas_todas") && todas || coisa.equals("persianas_caidas") && caidas) {
							l.add(alvo(c, coisa));
						}
					}
					continue;
				}
				for (Bombeiros4C.Item it : Bombeiros4C.doQuartel(r, planta, p)) {
					if (daFrota(it, coisa)) {
						l.add(alvo(it.carro(), it.cena()));
					}
				}
			}
		}
		if (coisa.equals("auto_resgate_no_resgate")) {
			for (Carro c : Resgates.perto(r, x0, z0, x1, z1).veiculos()) {
				Bombeiros4C.Item it = c.tipo() == TipoDeCarro.BOMBEIRO ? Bombeiros4C.doResgate(r, c) : null;
				if (it != null) {
					l.add(alvo(it.carro(), it.cena()));
				}
			}
		}
	}

	private static boolean daViatura(Carro c, String coisa) {
		if (coisa.equals("viatura_farol")) {
			return tem(c, "viatura_farol_frente") || tem(c, "viatura_farol_lado");
		}
		if (coisa.equals("viatura_colete")) {
			return tem(c, "viatura_colete_capo") || tem(c, "viatura_colete_teto");
		}
		return tem(c, coisa);
	}

	private static boolean daFrota(Bombeiros4C.Item it, String coisa) {
		TipoDeCarro t = it.carro().tipo();
		if (coisa.equals("auto_resgate")) {
			return t == TipoDeCarro.AUTO_RESGATE;
		}
		if (coisa.equals("auto_resgate_aberto")) {
			return t == TipoDeCarro.AUTO_RESGATE && it.cena().endsWith("aberto");
		}
		if (coisa.equals("auto_tanque")) {
			return t == TipoDeCarro.CAMINHAO_TANQUE;
		}
		if (coisa.equals("picape_de_comando")) {
			return t == TipoDeCarro.PICAPE_DE_COMANDO;
		}
		if (coisa.equals("auto_escada")) {
			return t == TipoDeCarro.AUTO_ESCADA;
		}
		return t == TipoDeCarro.AUTO_ESCADA && (coisa.equals("auto_escada_erguida") && it.cena().equals("erguida")
				|| coisa.equals("auto_escada_janela") && it.cena().equals("ate_a_janela") || coisa.equals("auto_escada_torta") && it.cena().equals("torta"));
	}

	/** Os veículos das bases (as trocas e os novos da 4C). */
	private static void acharNasBases(Rodovias r, String coisa, int x0, int z0, int x1, int z1, List<Alvo> l) {
		for (com.devilsden.ruinas.militar.PlantaDaBase p : com.devilsden.ruinas.militar.BasesDoMundo.de(r).perto(x0, z0, x1, z1, 0)) {
			List<Carro> antes = NaBase2C.daBase(p, NaBase.daBase(p)).veiculos();
			List<Carro> base = NaBase4C.daBase(p, antes);
			java.util.Set<Long> deAntes = new java.util.HashSet<>();
			for (Carro c : antes) {
				deAntes.add(c.semente());
			}
			for (Carro c : base) {
				if (daBase(c, coisa, !deAntes.contains(c.semente()), base)) {
					l.add(alvo(c, coisa));
				}
			}
		}
	}

	private static boolean daBase(Carro c, String coisa, boolean novo, List<Carro> base) {
		TipoDeCarro t = c.tipo();
		return switch (coisa) {
			case "jipe_carregado" -> t == TipoDeCarro.JIPE && (tem(c, "transmissao_antena") || tem(c, "sapa_ferramentas") || tem(c, "socorro_macas"));
			case "caminhao_carregado" -> t == TipoDeCarro.CAMINHAO_MILITAR
					&& (tem(c, "tropa_mochilas") || tem(c, "tropa_lona_enrolada") || tem(c, "tropa_carga_caida"));
			case "blindado_carregado" -> t == TipoDeCarro.BLINDADO && (tem(c, "tropa_escotilha") || tem(c, "tropa_interior"));
			case "helicoptero_amarrado" -> t == TipoDeCarro.HELICOPTERO && tem(c, "travas_rotor");
			case "helicoptero_resgate" -> t == TipoDeCarro.HELICOPTERO && tem(c, "socorro_cruz");
			case "helicoptero_escorado" -> t == TipoDeCarro.HELICOPTERO && tem(c, "travas_escora");
			case "pa_do_rotor" -> t == TipoDeCarro.PECA_PA_DO_ROTOR;
			case "tanque_militar" -> t == TipoDeCarro.CAMINHAO_TANQUE_MILITAR && novo;
			case "tanque_na_linha" -> t == TipoDeCarro.CAMINHAO_TANQUE_MILITAR && tem(c, "mangueira_puxada");
			case "shelter_comunicacoes" -> t == TipoDeCarro.CAMINHAO_COM_SHELTER && tem(c, "shelter_mastro");
			case "shelter_ambulancia" -> t == TipoDeCarro.CAMINHAO_COM_SHELTER && tem(c, "shelter_cruz");
			case "shelter_apeado" -> t == TipoDeCarro.PECA_SHELTER;
			case "reboque" -> t == TipoDeCarro.REBOQUE_MILITAR;
			case "reboque_engatado" -> t == TipoDeCarro.REBOQUE_MILITAR && engatado(c, base);
			default -> false;
		};
	}

	/** Os da 4C nos aeroportos: as carretas trocadas, os CCIs, os calços e as caixas de isopor. */
	private static void acharNosAeroportos(Rodovias r, String coisa, int x0, int z0, int x1, int z1, List<Alvo> l) {
		for (com.devilsden.ruinas.cidade.PlantaDoAeroporto p : r.aeroportos().perto(x0, z0, x1, z1, 0)) {
			Aeroporto4C.DoAeroporto d = Aeroporto4C.doAeroporto(p, r);
			if (coisa.equals("carreta_de_conteiner")) {
				for (Carro c : d.trocas().values()) {
					l.add(alvo(c, coisa));
				}
			} else if (coisa.startsWith("cci")) {
				for (NoAeroporto.NoPatio v : d.veiculos()) {
					boolean noQuartel = v.grupo() < 3000;
					if (coisa.equals("cci_no_quartel") == noQuartel) {
						l.add(alvo(v.carro(), coisa));
					}
				}
			} else {
				Miudos2C.Coisa qual = coisa.equals("calcos") ? Miudos2C.Coisa.CALCO_DE_RODA : Miudos2C.Coisa.CAIXA_DE_ISOPOR;
				for (Miudos2C.Miudo m : d.miudos()) {
					if (m.coisa() == qual) {
						l.add(new Alvo(m.x() + 0.5, m.y(), m.z() + 0.5, 0, String.format(java.util.Locale.ROOT, "%s em (%d, %d, %d)", coisa, m.x(), m.y(), m.z())));
					}
				}
			}
		}
	}

	/** O reboque está engatado num jipe (o olhal a meio bloco do fundo de algum jipe da base)? */
	static boolean engatado(Carro reboque, List<Carro> base) {
		double[] f = Trens.frente(reboque.rumo());
		double ox = reboque.x() + f[0] * 44 / 16.0;
		double oz = reboque.z() + f[1] * 44 / 16.0;
		for (Carro c : base) {
			if (c.tipo() != TipoDeCarro.JIPE) {
				continue;
			}
			double[] g = Trens.frente(c.rumo());
			double fx = c.x() - g[0] * 33 / 16.0;
			double fz = c.z() - g[1] * 33 / 16.0;
			if (Math.hypot(fx - ox, fz - oz) < 0.6) {
				return true;
			}
		}
		return false;
	}

	/** Esquece o que a 4C guarda (os mundos novos; os testes da regra de antes). */
	static void esquecer() {
		Bombeiros4C.esquecer();
		NaBase4C.esquecer();
		Aeroporto4C.esquecer();
		NaMineradora4C.esquecer();
		Calcada4C.esquecer();
		Veiculos4C2.esquecer();
	}
}
