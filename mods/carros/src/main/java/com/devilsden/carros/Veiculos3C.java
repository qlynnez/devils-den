package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A FRENTE 3C NO CHUNK (a decoração parte 3, a onda 3, 31/10/2026; a RegraDa3C): o lugar único por onde o Estacionar chama o que a 3C põe. No
 * veiculosDoChunk (depois dos veículos de antes e dos da 2C, antes dos filtros da queda e da coleta): as máquinas da mina e a troca dos
 * caminhões (NaMineradora3C); a carroça e a bicicleta no poste (Calcada3C); o táxi na rua (a troca no lugar) e nos pontos (Taxis); o
 * carro-forte no banco e o arrombado na rodovia, no lugar do caminhão (CarrosFortes); a bicicleta depenada no bicicletário, a de entrega e a
 * empenada na calçada (a troca no lugar). No construir: o vagão por dentro (VagoesDoMetro3C), a porta arrancada (a peça solta) e os miúdos.
 */
public final class Veiculos3C {
	/** As bicicletas presas do bicicletário que ficam depenadas. */
	static final double DEPENADA_NO_BICICLETARIO = 0.35;
	/** As da calçada (deitadas) que são de entrega e as empenadas. */
	static final double DE_ENTREGA = 0.02;
	static final double EMPENADA = 0.035;

	private Veiculos3C() {
	}

	/**
	 * A cor num TOM sorteado (cada canal ±10: a regra do medidor, nenhuma ficha idêntica numa caminhada; a cor continua a mesma de longe: a
	 * pintura à mão da carroça, a cor dos táxis da cidade, a da bicicleta).
	 */
	static int tom(int cor, java.util.SplittableRandom q) {
		int r = Math.max(0, Math.min(255, ((cor >> 16) & 255) + q.nextInt(21) - 10));
		int g = Math.max(0, Math.min(255, ((cor >> 8) & 255) + q.nextInt(21) - 10));
		int b = Math.max(0, Math.min(255, (cor & 255) + q.nextInt(21) - 10));
		return (r << 16) | (g << 8) | b;
	}


	private static boolean noRetangulo(Carro c, int x0, int z0, int a) {
		return c.x() >= x0 - a && c.x() <= x0 + 15 + a + 1 && c.z() >= z0 - a && c.z() <= z0 + 15 + a + 1;
	}

	private static boolean noChunk(int x, int z, int x0, int z0) {
		return x >= x0 && x <= x0 + 15 && z >= z0 && z <= z0 + 15;
	}

	/**
	 * Os veículos da 3C do chunk de (x0, z0): soma em 'carros', troca no lugar os de antes, guarda as poses, os pneus e os miúdos (os do chunk).
	 */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros, Map<Carro, Mecanismo> poses, List<NaMineradora3C.Pneu> pneus,
			List<Miudos2C.Miudo> miudos) {
		// a mina
		for (NaMineradora3C.DaMina dm : NaMineradora3C.perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			if (!dm.trocas().isEmpty()) {
				carros.replaceAll(c -> dm.trocas().getOrDefault(c, c));
			}
			for (NaMineradora3C.Maquina m : dm.maquinas()) {
				if (noRetangulo(m.carro(), x0, z0, NaMineradora3C.ALCANCE)) {
					carros.add(m.carro());
				}
			}
			poses.putAll(dm.poses());
			for (NaMineradora3C.Pneu pn : dm.pneus()) {
				if (noChunk(pn.x(), pn.z(), x0, z0)) {
					pneus.add(pn);
				}
			}
		}
		// as bicicletas de antes: a depenada no bicicletário, a de entrega e a empenada na calçada (a troca no lugar)
		for (int i = 0; i < carros.size(); i++) {
			Carro c = carros.get(i);
			if (c.tipo() != TipoDeCarro.BICICLETA) {
				continue;
			}
			Object[] nova = bicicletaTrocada(c);
			if (nova != null) {
				carros.set(i, (Carro) nova[0]);
				poses.put((Carro) nova[0], (Mecanismo) nova[1]);
			}
		}
		// o táxi na rua da metrópole (a troca no lugar) e os dos pontos
		Taxis.trocarNaRua(rodovias, x0, z0, carros, miudos);
		carros.addAll(Taxis.dosPontosPerto(rodovias, x0, z0, x0 + 15, z0 + 15));
		// a calçada: a carroça e a bicicleta no poste
		for (Calcada3C.Item it : Calcada3C.perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.add(it.carro());
			poses.put(it.carro(), it.mecanismo());
			miudos.addAll(it.miudos());
		}
		// o carro-forte: no banco; o arrombado da rodovia no lugar do caminhão (a viatura atrás)
		carros.addAll(CarrosFortes.dosBancosPerto(rodovias, x0, z0, x0 + 15, z0 + 15));
		for (CarrosFortes.Cena cena : CarrosFortes.perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.removeIf(c -> c.semente() == cena.sai() && c.tipo() != TipoDeCarro.CARRO_FORTE && CarrosFortes.daTroca(c));
			Carro f = cena.carroForte();
			carros.add(f);
			poses.put(f, Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1)));
			if (cena.viatura() != null) {
				carros.add(cena.viatura());
			}
			miudos.addAll(cena.miudos());
		}
		// os acréscimos +3C: os carros da barricada, a picape da interdição, o carro batido na defensa amassada
		carros.addAll(Acrescimos3C.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
		miudos.removeIf(m -> !noChunk(m.x(), m.z(), x0, z0));
	}

	/** A bicicleta de antes trocada no lugar: {a de peças, a pose}; null se fica a de antes. */
	static Object[] bicicletaTrocada(Carro c) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ Calcada3C.SAL_DA_BICICLETA ^ 0xB1C1L));
		double u = q.nextDouble();
		TipoDeCarro t = TipoDeCarro.BICICLETA_DEPENADA;
		int extras = (c.extras() & TipoDeCarro.BICICLETA.bit("cesta")) != 0 ? t.bit("cesta") : 0;
		extras |= (c.extras() & TipoDeCarro.BICICLETA.bit("garupa")) != 0 ? t.bit("garupa") : 0;
		int cor2 = -1;
		int faltando;
		if (Bicicletarios.presa(c)) {
			if (u >= DEPENADA_NO_BICICLETARIO) {
				return null;
			}
			extras |= q.nextBoolean() ? t.bit("trava_u") : t.bit("trava_cabo");
			double d = q.nextDouble();
			faltando = d < 0.45 ? 1 : d < 0.65 ? 3 : d < 0.85 ? 4 : 8;
			if (q.nextDouble() < 0.35) {
				extras |= t.bit("corrente_caida");
			}
		} else if (u < DE_ENTREGA) {
			extras |= t.bit("garupa") | (q.nextDouble() < 0.3 ? t.bit("caixa_aberta") : t.bit("caixa"));
			cor2 = new int[] {0xB8322A, 0xD8782E, 0xD8B83A, 0x4A8A54, 0x2A2A2A}[q.nextInt(5)];
			faltando = 0;
		} else if (u < DE_ENTREGA + EMPENADA) {
			extras |= t.bit("roda_empenada");
			faltando = 1;
		} else {
			return null;
		}
		Carro n = new Carro(t, c.x(), c.z(), c.chao(), c.rumo(), c.inclinacao(), c.rolagem(), c.apoio(), tom(c.cor(), q), cor2, c.ferrugem(), c.vidro(), c.rodas(),
				c.portaAberta(), c.portaFaltando(), c.amassado(), extras, c.fila(), c.semente());
		return new Object[] {n, Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, faltando))};
	}

	/** As peças soltas da 3C perto do chunk (a porta arrancada do carro-forte). */
	static List<JuntoDosCarros.Solta> pecasSoltas(Rodovias rodovias, int x0, int z0) {
		List<JuntoDosCarros.Solta> l = new ArrayList<>();
		for (CarrosFortes.Cena cena : CarrosFortes.perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			l.add(cena.porta());
		}
		return l;
	}

	/** As manchas da 3C cujo círculo encosta no chunk (a carga espalhada da carroça tombada: o lixo de verdade que a decoração enche). */
	static List<Carga.Mancha> manchasPerto(Rodovias rodovias, int x0, int z0) {
		List<Carga.Mancha> l = new ArrayList<>();
		for (Calcada3C.Item it : Calcada3C.perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			Carga.Mancha m = it.mancha();
			if (m == null) {
				continue;
			}
			double dx = Math.max(0, Math.max(x0 - m.x(), m.x() - (x0 + 16)));
			double dz = Math.max(0, Math.max(z0 - m.z(), m.z() - (z0 + 16)));
			if (Math.hypot(dx, dz) <= m.raio()) {
				l.add(m);
			}
		}
		return l;
	}

	// ============================================================================================ a câmera (o /dd veiculos3c do devilsden_dev)
	/** As coisas que a câmera procura (o /dd veiculos3c ir COISA ...). */
	public static final List<String> COISAS = List.of("escavadeira", "escavadeira_descanso", "escavadeira_cavando", "escavadeira_carregando",
			"escavadeira_sem_cacamba", "escavadeira_lanca_partida", "pa", "pa_enfiada", "pa_no_chao", "pa_levantada", "pa_sem_cacamba", "pa_sem_roda",
			"fora_de_estrada_basculado", "fora_de_estrada_sem_pneu", "carroca", "carroca_descansando", "carroca_nivelada", "carroca_tombada",
			"carroca_sem_roda", "bicicleta_presa", "bicicleta_depenada", "bicicleta_encostada", "bicicleta_no_bicicletario", "bicicleta_de_entrega",
			"bicicleta_empenada", "taxi", "taxi_no_ponto", "mototaxi", "carro_forte_no_banco", "carro_forte_arrombado", "vagao", "carro_da_barricada",
			"picape_da_interdicao", "carro_na_defensa", "carroca_na_reserva", "carro_na_defensa_sem_rodas");

	/** Um alvo da câmera: o meio, o chão, o rumo (o do jogo) e o que é. */
	public record Alvo(double x, double y, double z, float rumo, String texto) {
	}

	private static Alvo alvo(Carro c, String texto) {
		return new Alvo(c.x(), c.chao(), c.z(), c.rumo(), String.format(java.util.Locale.ROOT, "%s (%s) em (%.1f, %.1f, %.1f)", c.tipo().nome(), texto,
				c.x(), c.chao(), c.z()));
	}

	/** Os alvos da coisa no quadrado de lado 2 'raio' em volta de (px, pz), do mais perto para o mais longe (a mesma conta que o mundo põe). */
	public static List<Alvo> achar(Rodovias r, String coisa, int px, int pz, int raio) {
		int x0 = px - raio;
		int z0 = pz - raio;
		int x1 = px + raio;
		int z1 = pz + raio;
		List<Alvo> l = new ArrayList<>();
		if (coisa.startsWith("escavadeira") || coisa.startsWith("pa") || coisa.startsWith("fora_de_estrada")) {
			com.devilsden.ruinas.mineradora.MineradorasDoMundo md = com.devilsden.ruinas.mineradora.MineradorasDoMundo.de(r);
			for (com.devilsden.ruinas.mineradora.PlantaDaMineradora p : md.perto(x0, z0, x1, z1, 0)) {
				NaMineradora3C.DaMina dm = NaMineradora3C.daMina(md, p);
				for (NaMineradora3C.Maquina m : dm.maquinas()) {
					String nome = (m.carro().tipo() == TipoDeCarro.ESCAVADEIRA_HIDRAULICA ? "escavadeira" : "pa");
					boolean semRoda = m.carro().tipo() == TipoDeCarro.PA_CARREGADEIRA && m.mecanismo().base9().falta(0);
					if (coisa.equals(nome) || coisa.equals(nome + "_" + m.cena()) || coisa.equals("pa_sem_roda") && semRoda) {
						l.add(alvo(m.carro(), m.cena()));
					}
				}
				for (Map.Entry<Carro, Mecanismo> e : dm.poses().entrySet()) {
					Carro c = e.getKey();
					if (c.tipo() != TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA) {
						continue;
					}
					if (coisa.equals("fora_de_estrada_basculado") && e.getValue().base9().basculada() > 0
							|| coisa.equals("fora_de_estrada_sem_pneu") && e.getValue().base9().falta(0)) {
						l.add(alvo(c, coisa));
					}
				}
			}
		} else if (coisa.equals("carroca_na_reserva")) {
			// a autoauditoria final (a volta do integrador, 13/11/2026): a carroça que ficou descansando na reserva (a tombada e a sem roda que não
			// cabem no lugar da de pé), pela mesma conta da calçada
			int a = TipoDeCarro.ALCANCE_DA_RUA + 2;
			for (com.devilsden.ruinas.povoado.Povoados.Trecho t : r.trechosPerto(x0 - a, z0 - a, x1 + a, z1 + a)) {
				for (Calcada3C.Item it : Calcada3C.naReserva(r, t)) {
					Carro c = it.carro();
					if (c.x() >= x0 - a && c.x() <= x1 + 1 + a && c.z() >= z0 - a && c.z() <= z1 + 1 + a) {
						l.add(alvo(c, "descansando na reserva"));
					}
				}
			}
		} else if (coisa.startsWith("carroca") || coisa.equals("bicicleta_presa") || coisa.equals("bicicleta_depenada")
				|| coisa.equals("bicicleta_encostada")) {
			for (Calcada3C.Item it : Calcada3C.perto(r, x0, z0, x1, z1)) {
				boolean carroca = it.carro().tipo() == TipoDeCarro.CARROCA_DE_CATADOR;
				if (coisa.equals("carroca") && carroca || coisa.equals((carroca ? "carroca_" : "bicicleta_") + it.cena())
						|| coisa.equals("bicicleta_presa") && it.cena().equals("depenada")) {
					l.add(alvo(it.carro(), it.cena()));
				}
			}
		} else if (coisa.startsWith("bicicleta_") || coisa.equals("taxi")) {
			java.util.Set<Long> vistos = new java.util.HashSet<>();
			for (com.devilsden.ruinas.povoado.Povoados.Trecho t : r.trechosPerto(x0, z0, x1, z1)) {
				if (!t.rua() || !vistos.add(t.semente())) {
					continue;
				}
				Frota.Cidade fc = Frota.cidade(r, t);
				for (Carro c : Frota.daEstrada(r, t)) {
					if (coisa.equals("taxi")) {
						if (fc != null && fc.metropole() && Taxis.daTroca(c)) {
							l.add(alvo(Taxis.taxi(c, fc.semente(), new SplittableRandom(c.semente())), "na rua"));
						}
						continue;
					}
					if (c.tipo() != TipoDeCarro.BICICLETA) {
						continue;
					}
					Object[] b = bicicletaTrocada(c);
					if (b == null) {
						continue;
					}
					Carro d = (Carro) b[0];
					String q = Bicicletarios.presa(c) ? "bicicleta_no_bicicletario"
							: (d.extras() & d.tipo().bit("roda_empenada")) != 0 ? "bicicleta_empenada" : "bicicleta_de_entrega";
					if (coisa.equals(q)) {
						l.add(alvo(d, q));
					}
				}
			}
		} else if (coisa.equals("taxi_no_ponto") || coisa.equals("mototaxi")) {
			for (Carro c : Taxis.dosPontosPerto(r, x0, z0, x1, z1)) {
				if ((c.tipo() == TipoDeCarro.MOTO) == coisa.equals("mototaxi")) {
					l.add(alvo(c, coisa));
				}
			}
		} else if (coisa.equals("carro_forte_no_banco")) {
			for (Carro c : CarrosFortes.dosBancosPerto(r, x0, z0, x1, z1)) {
				l.add(alvo(c, c.portaAberta() == 2 ? "a porta aberta" : "parado"));
			}
		} else if (coisa.equals("carro_forte_arrombado")) {
			for (CarrosFortes.Cena c : CarrosFortes.perto(r, x0, z0, x1, z1)) {
				l.add(alvo(c.carroForte(), c.viatura() != null ? "com a viatura" : "sozinho"));
			}
		} else if (coisa.equals("carro_da_barricada") || coisa.equals("picape_da_interdicao") || coisa.equals("carro_na_defensa")
				|| coisa.equals("carro_na_defensa_sem_rodas")) {
			for (Carro c : Acrescimos3C.perto(r, x0, z0, x1, z1)) {
				boolean picape = c.tipo() == TipoDeCarro.PICAPE_DUPLA && c.cor() == 0xB0302A;
				boolean barricada = !c.deRodas();
				String q = picape ? "picape_da_interdicao" : barricada ? "carro_da_barricada" : "carro_na_defensa";
				if (coisa.equals(q)) {
					l.add(alvo(c, q));
				}
				// a autoauditoria final (a volta do integrador, 13/11/2026): o batido na defensa sem rodas, com a forma da frente (o B.4: a quina vira
				// a parede no sem rodas; as fotos de antes e de depois)
				if (coisa.equals("carro_na_defensa_sem_rodas") && q.equals("carro_na_defensa") && c.rodas() == 2) {
					l.add(alvo(c, "na defensa, sem rodas, a frente " + Amassado.forma(c.amassado(), Amassado.Zona.FRENTE)));
				}
			}
		} else if (coisa.equals("vagao")) {
			for (VagoesDoMetro.NoMetro v : VagoesDoMetro.perto(r, x0, z0, x1, z1)) {
				Carro c = VagoesDoMetro3C.dentro(v).carro();
				if (c.tipo() == TipoDeCarro.VAGAO_DO_METRO && (c.extras() & c.tipo().bit("vagao_mapa")) != 0 && v.cena() == VagoesDoMetro.Cena.NA_ESTACAO) {
					l.add(alvo(c, v.cena().name().toLowerCase(java.util.Locale.ROOT)));
				}
			}
		}
		l.sort((a, b) -> Double.compare(Math.hypot(a.x() - px, a.z() - pz), Math.hypot(b.x() - px, b.z() - pz)));
		return l;
	}
}
