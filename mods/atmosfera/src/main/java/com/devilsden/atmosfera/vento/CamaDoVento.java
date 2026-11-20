package com.devilsden.atmosfera.vento;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.devilsden.atmosfera.vento.CatalogoDoVento.Segmento;

/**
 * A cama do vento no tempo (a S2 da Alpha jogável, o pacote 2, 20/11/2026): QUAL segmento toca e QUANDO o próximo entra. Lógica pura;
 * o {@code MotorDoVento} do cliente põe cada segmento novo (e a sua gêmea) no jogo e ajusta o volume e o tom a cada tique.
 * <ul>
 * <li><b>O sorteio</b> (as regras do manifesto, o pacote 1): por peso (a paleta do bioma × a força), <b>sem os 4 últimos</b> e <b>sem
 * repetir o par</b>: o segmento que veio depois deste da última vez fica fora (só com os 4 últimos, a prova do pacote 1 achou o par
 * repetido, ~60 s iguais 3 min depois).</li>
 * <li><b>A cabeça</b> de cada segmento anda o TOM por tique (o OpenAL toca mais devagar no tom baixo): a noite e o tom do par mudam a
 * duração de verdade, e o próximo entra quando faltam {@code cruzamento} tiques DO ARQUIVO para o fim do atual. As pontas do arquivo
 * são seno e cosseno de 4 s: a potência fica igual no cruzamento.</li>
 * <li><b>O tom do par</b> (a PROPOSTA medida no pacote 1): cada segmento sorteia um tom de 0,95 a 1,05: a volta do mesmo segmento já
 * não sai igual (a textura cai de 0,063 para 0,053).</li>
 * </ul>
 * O relógio que para na pausa é do motor ({@link RelogioDoVento}): parado, ele manda {@code dt = 0}, e nada anda nem começa aqui.
 */
public final class CamaDoVento {
	/** Nenhum dos últimos 4 volta (o pedido S2). */
	public static final int SEM_OS_ULTIMOS = 4;
	/** O tom do par, sorteado a cada segmento. */
	public static final float TOM_DO_PAR_MIN = 0.95F;
	public static final float TOM_DO_PAR_MAX = 1.05F;
	/** O segmento sai da lista um pouco depois do fim calculado (o áudio pode estar uns tiques atrás da conta). */
	static final double FOLGA_DO_FIM = 20.0;

	/** Um segmento tocando: a cabeça (os tiques do arquivo já tocados) e os sons do cliente (a cama e a gêmea). */
	public static final class Tocando {
		private final Segmento segmento;
		private final float tomDoPar;
		private double cabeca;
		/** Os sons no cliente (o motor guarda aqui; a lógica pura não olha). */
		public Object som;
		public Object somDaGemea;

		Tocando(Segmento segmento, float tomDoPar) {
			this.segmento = segmento;
			this.tomDoPar = tomDoPar;
		}

		public Segmento segmento() {
			return this.segmento;
		}

		public float tomDoPar() {
			return this.tomDoPar;
		}

		/** Os tiques do arquivo já tocados. */
		public double cabeca() {
			return this.cabeca;
		}

		/** Os tiques do arquivo que faltam (negativo: já acabou). */
		public double falta() {
			return this.segmento.tiques() - this.cabeca;
		}
	}

	private final int cruzamento;
	private final Random sorte;
	private final List<String> ultimos = new ArrayList<>();
	private final Map<String, String> depoisDe = new HashMap<>();
	private final List<Tocando> tocando = new ArrayList<>();
	private final List<Tocando> acabados = new ArrayList<>();
	private int sorteios;

	public CamaDoVento(int cruzamentoTiques, Random sorte) {
		this.cruzamento = cruzamentoTiques;
		this.sorte = sorte;
	}

	/**
	 * Sorteia o próximo segmento: por peso, sem os 4 últimos e sem o par (o que veio depois do último da vez passada). Se as regras
	 * deixarem a lista vazia (um bioma com poucos segmentos de peso), sai só o último.
	 */
	public Segmento sortear(List<Segmento> cama, Map<String, Double> pesos) {
		List<Segmento> candidatos = new ArrayList<>();
		int de = Math.max(0, this.ultimos.size() - SEM_OS_ULTIMOS);
		List<String> recentes = this.ultimos.subList(de, this.ultimos.size());
		for (Segmento s : cama) {
			if (pesos.getOrDefault(s.id(), 0.0) > 0 && !recentes.contains(s.id())) {
				candidatos.add(s);
			}
		}
		String ultimo = this.ultimos.isEmpty() ? null : this.ultimos.get(this.ultimos.size() - 1);
		if (ultimo != null && candidatos.size() > 1) {
			String par = this.depoisDe.get(ultimo);
			candidatos.removeIf(s -> s.id().equals(par));
		}
		if (candidatos.isEmpty()) {
			for (Segmento s : cama) {
				if (pesos.getOrDefault(s.id(), 0.0) > 0 && !s.id().equals(ultimo)) {
					candidatos.add(s);
				}
			}
		}
		if (candidatos.isEmpty()) {
			candidatos.addAll(cama);
		}
		double total = 0;
		for (Segmento s : candidatos) {
			total += Math.max(pesos.getOrDefault(s.id(), 0.0), 1e-9);
		}
		double x = this.sorte.nextDouble() * total;
		Segmento escolhido = candidatos.get(candidatos.size() - 1);
		for (Segmento s : candidatos) {
			x -= Math.max(pesos.getOrDefault(s.id(), 0.0), 1e-9);
			if (x < 0) {
				escolhido = s;
				break;
			}
		}
		if (ultimo != null) {
			this.depoisDe.put(ultimo, escolhido.id());
		}
		this.ultimos.add(escolhido.id());
		if (this.ultimos.size() > 4 * SEM_OS_ULTIMOS) {
			this.ultimos.subList(0, this.ultimos.size() - 2 * SEM_OS_ULTIMOS).clear();
		}
		this.sorteios++;
		return escolhido;
	}

	/**
	 * Anda {@code dt} tiques do relógio do motor, com o tom de fora (a noite) multiplicado pelo tom do par de cada segmento. Devolve o
	 * segmento NOVO que começa agora (o primeiro, se nada toca; o próximo, quando faltam {@code cruzamento} tiques do arquivo para o fim do
	 * atual), ou {@code null}. Os que acabaram vão para {@link #acabados()} (o motor para os sons deles).
	 */
	public Tocando avancar(double dt, float tomDeFora, List<Segmento> cama, Map<String, Double> pesos) {
		if (dt > 0) {
			for (Tocando t : this.tocando) {
				t.cabeca += dt * t.tomDoPar * tomDeFora;
			}
		}
		for (int i = this.tocando.size() - 1; i >= 0; i--) {
			Tocando t = this.tocando.get(i);
			if (t.falta() <= -FOLGA_DO_FIM) {
				this.tocando.remove(i);
				this.acabados.add(t);
			}
		}
		Tocando novo = null;
		Tocando atual = this.atual();
		if (atual == null || atual.falta() <= this.cruzamento) {
			novo = this.comecar(cama, pesos);
		}
		return novo;
	}

	private Tocando comecar(List<Segmento> cama, Map<String, Double> pesos) {
		Segmento s = this.sortear(cama, pesos);
		float tom = TOM_DO_PAR_MIN + this.sorte.nextFloat() * (TOM_DO_PAR_MAX - TOM_DO_PAR_MIN);
		Tocando t = new Tocando(s, tom);
		this.tocando.add(t);
		return t;
	}

	/** O segmento mais novo (o que manda no próximo), ou {@code null}. */
	public Tocando atual() {
		return this.tocando.isEmpty() ? null : this.tocando.get(this.tocando.size() - 1);
	}

	/** Os segmentos tocando agora (1, ou 2 no cruzamento), do mais velho ao mais novo. */
	public List<Tocando> tocando() {
		return Collections.unmodifiableList(this.tocando);
	}

	/** Os que acabaram desde a última chamada; a lista esvazia ao ler. */
	public List<Tocando> acabados() {
		List<Tocando> l = new ArrayList<>(this.acabados);
		this.acabados.clear();
		return l;
	}

	/**
	 * Para tudo (o silêncio, o mundo novo, o som perdido): os que tocavam vão para os acabados e o próximo {@link #avancar} começa um
	 * segmento novo. A memória do sorteio (os últimos e os pares) fica: a volta do vento também não repete.
	 */
	public void parar() {
		this.acabados.addAll(this.tocando);
		this.tocando.clear();
	}

	/** Os últimos sorteados, do mais velho ao mais novo (para o estado e o teste). */
	public List<String> ultimos() {
		return Collections.unmodifiableList(this.ultimos);
	}

	public int sorteios() {
		return this.sorteios;
	}
}
