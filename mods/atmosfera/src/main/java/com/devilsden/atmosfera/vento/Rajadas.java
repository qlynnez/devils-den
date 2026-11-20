package com.devilsden.atmosfera.vento;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.ToDoubleFunction;

import com.devilsden.atmosfera.vento.CatalogoDoVento.Rajada;

/**
 * As rajadas do vento (a S2 da Alpha jogável, o pacote 2, 20/11/2026): QUANDO a próxima vem (Poisson: o intervalo exponencial, nunca
 * fixo) e QUAL toca (nenhuma das 12 últimas, um terço das 36). Lógica pura; o {@code MotorDoVento} põe a rajada no mundo, com posição.
 */
public final class Rajadas {
	/** Nenhuma das últimas 12 volta (as regras do manifesto). */
	public static final int SEM_AS_ULTIMAS = 12;
	/** As rajadas por minuto pela força da cama (PROPOSTA; a prova do pacote 1 usou 3 por minuto). */
	public static final double CALMO = 1.5;
	public static final double MEDIO = 3.0;
	public static final double AGITADO = 5.0;
	/** As rajadas a mais por minuto na tempestade cheia (as de hoje vinham a cada ~3 s: 20 por minuto). */
	public static final double NA_TEMPESTADE = 15.0;

	private final Random sorte;
	private final List<String> ultimas = new ArrayList<>();

	public Rajadas(Random sorte) {
		this.sorte = sorte;
	}

	/** A taxa (por minuto) pela força da cama, a altura (0 a 1: +50% no alto) e a tempestade (0 a 1). */
	public static double porMinuto(String forca, double altura, double tempestade) {
		double base = switch (forca == null ? "" : forca) {
			case "calmo" -> CALMO;
			case "agitado" -> AGITADO;
			default -> MEDIO;
		};
		return base * (1.0 + 0.5 * clamp01(altura)) + NA_TEMPESTADE * clamp01(tempestade);
	}

	/** O intervalo até a próxima, em tiques: exponencial com a média 1.200 / taxa (Poisson). */
	public double intervalo(double porMinuto) {
		double taxa = Math.max(porMinuto, 0.01);
		return -Math.log(1.0 - this.sorte.nextDouble()) * 1200.0 / taxa;
	}

	/** Sorteia a próxima pelo peso de cada uma, sem as 12 últimas. */
	public Rajada sortear(List<Rajada> lista, ToDoubleFunction<Rajada> peso) {
		int de = Math.max(0, this.ultimas.size() - SEM_AS_ULTIMAS);
		List<String> recentes = this.ultimas.subList(de, this.ultimas.size());
		List<Rajada> candidatas = new ArrayList<>();
		List<Double> pesos = new ArrayList<>();
		double total = 0;
		for (Rajada r : lista) {
			double p = peso.applyAsDouble(r);
			if (p > 0 && !recentes.contains(r.id())) {
				candidatas.add(r);
				pesos.add(p);
				total += p;
			}
		}
		if (candidatas.isEmpty()) {
			for (Rajada r : lista) {
				candidatas.add(r);
				pesos.add(1.0);
			}
			total = candidatas.size();
		}
		double x = this.sorte.nextDouble() * total;
		Rajada escolhida = candidatas.get(candidatas.size() - 1);
		for (int i = 0; i < candidatas.size(); i++) {
			x -= pesos.get(i);
			if (x < 0) {
				escolhida = candidatas.get(i);
				break;
			}
		}
		this.ultimas.add(escolhida.id());
		if (this.ultimas.size() > 4 * SEM_AS_ULTIMAS) {
			this.ultimas.subList(0, this.ultimas.size() - 2 * SEM_AS_ULTIMAS).clear();
		}
		return escolhida;
	}

	/** O peso de cada tipo (PROPOSTA): a com areia vale 3 na tempestade de areia, 1,5 no deserto e 0,6 no resto; as outras, 1. */
	public static double pesoDoTipo(String tipo, boolean tempestadeDeAreia, boolean deserto) {
		if (!"com_areia".equals(tipo)) {
			return 1.0;
		}
		return tempestadeDeAreia ? 3.0 : deserto ? 1.5 : 0.6;
	}

	/** As últimas sorteadas, da mais velha à mais nova. */
	public List<String> ultimas() {
		return java.util.Collections.unmodifiableList(this.ultimas);
	}

	private static double clamp01(double v) {
		return Math.max(0.0, Math.min(1.0, v));
	}
}
