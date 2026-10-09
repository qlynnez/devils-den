package com.devilsden.carros;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * UMA FAMÍLIA DE AVIÃO (M4A2a, 08/10/2026; o plano do M4A2, 2 e 3.2): as seções que montam o avião (cada uma um TipoDeCarro de
 * categoria AVIAO) e onde fica o meio de cada uma no ESPAÇO DO AVIÃO (px: x para a direita, y para cima com o chão em 0 no avião
 * inteiro de rodas, a frente em -z, o z = 0 no meio do tonel da asa), por COMPRIMENTO (quantos tonéis: o curto, o médio e o longo
 * do jato_medio). Mais: os APOIOS (os pontos que a pose pelos 3 apoios encosta no chão: PoseNosApoios), a PORTA 1E (a da escada do
 * pátio), o MEIO do avião (o "grupo" da ficha: a distância do desenho conta dele) e a PLANTA dos painéis de asa (os testes).
 * <p>
 * A ficha de cada família é gerada pelo lab/tipos_java.py (FamiliaJatoMedio, de lab/veiculos/_aviao.py) e registrada em
 * FamiliasDeAviao. Conta pura.
 */
public final class FamiliaDeAviao {
	/** O papel da seção no avião (a ordem é a da fuselagem, da frente para trás, e depois as outras). */
	public enum Papel {
		NARIZ, TONEL, TONEL_ASA, CAUDA, DERIVA, PROFUNDOR, ASA_INT, ASA_EXT, MOTOR;

		/** É da fuselagem (as juntas da cinta: o nariz, os tonéis, o tonel da asa e a cauda)? */
		public boolean daFuselagem() {
			return this.ordinal() <= CAUDA.ordinal();
		}

		/** É uma peça plana, com o lado escolhido pela rolagem (a asa e o profundor: o direito é o esquerdo girado 180 graus)? */
		public boolean espelhada() {
			return this == PROFUNDOR || this == ASA_INT || this == ASA_EXT;
		}
	}

	/**
	 * Uma seção no espaço do avião: o papel, o tipo (null no TONEL: a montagem escolhe a variante, a crítica 12), o meio (px), a
	 * rolagem a mais (graus: o diedro, e o lado direito, que é o esquerdo + 180), o lado (-1 o esquerdo, 1 o direito, 0 o meio) e
	 * se pode virar 180 graus (o tonel simétrico).
	 */
	public record Secao(Papel papel, TipoDeCarro tipo, double x, double y, double z, float rolagem, int lado, boolean viravel) {
	}

	/** Um apoio (px, no espaço do avião): o nome ("roda_nariz", "principal_e", "radome", "ponta_d"...) e o ponto. */
	public record Apoio(String nome, double x, double y, double z) {
	}

	private final String id;
	private final Map<Integer, List<Secao>> secoes;
	private final Map<Integer, List<Apoio>> apoios;
	private final Map<Integer, double[]> portas;
	private final Map<Integer, double[]> centros;
	private final List<TipoDeCarro> toneis;
	private final Map<TipoDeCarro, double[][]> plantas;

	private FamiliaDeAviao(Construtor c) {
		this.id = c.id;
		this.secoes = Collections.unmodifiableMap(c.secoes);
		this.apoios = Collections.unmodifiableMap(c.apoios);
		this.portas = Collections.unmodifiableMap(c.portas);
		this.centros = Collections.unmodifiableMap(c.centros);
		this.toneis = List.copyOf(c.toneis);
		this.plantas = Collections.unmodifiableMap(c.plantas);
	}

	public String id() {
		return this.id;
	}

	/** Os comprimentos (quantos tonéis) que a família tem, em ordem. */
	public List<Integer> comprimentos() {
		return List.copyOf(this.secoes.keySet());
	}

	/** As seções do avião de 'toneis' tonéis, na ordem da fuselagem (da frente para trás) e depois as outras. */
	public List<Secao> secoes(int toneis) {
		List<Secao> s = this.secoes.get(toneis);
		if (s == null) {
			throw new IllegalArgumentException(this.id + ": não tem " + toneis + " tonéis");
		}
		return s;
	}

	public List<Apoio> apoios(int toneis) {
		return this.apoios.get(toneis);
	}

	/**
	 * Os 3 apoios das RODAS (a pose do avião de rodas, o D0): a roda do nariz e as duas principais, os nomes RODAS, que toda família
	 * declara (o contrato: sem um deles, o erro sai aqui, com o nome; o teste das famílias confere todas). Na bequilha (o teco-teco de
	 * roda na cauda), a "roda_nariz" é a da cauda: a pose fica de nariz para cima. ⛑ 08/10/2026, a integração do M4A2: as cenas do
	 * aeroporto pegavam os apoios com o y no chão (y < 0,5), a bequilha (a 16,4 px) ficava com 2, e a pose lia o terceiro fora da lista.
	 */
	public List<String> apoiosDeRodas(int toneis) {
		for (String roda : RODAS) {
			if (this.apoios(toneis) == null || this.apoio(toneis, roda) == null) {
				throw new IllegalStateException(this.id + " de " + toneis + " tonéis: falta o apoio " + roda + " (os 3 das rodas)");
			}
		}
		return RODAS;
	}

	/** O trem do avião é de bequilha (a roda que a família chama de "roda_nariz" fica atrás das principais: a da cauda)? */
	public boolean deBequilha(int toneis) {
		this.apoiosDeRodas(toneis);
		return this.apoio(toneis, RODAS.get(0)).z() > this.apoio(toneis, RODAS.get(1)).z();
	}

	/** Os nomes dos 3 apoios das rodas (a da frente, ou a da cauda na bequilha, e as principais esquerda e direita). */
	public static final List<String> RODAS = List.of("roda_nariz", "principal_e", "principal_d");

	/** O apoio pelo nome (null se não tem). */
	public Apoio apoio(int toneis, String nome) {
		for (Apoio a : this.apoios(toneis)) {
			if (a.nome().equals(nome)) {
				return a;
			}
		}
		return null;
	}

	/** A porta 1E: {o x do casco na soleira, a altura da soleira, o z do meio do vão} (px). */
	public double[] porta(int toneis) {
		return this.portas.get(toneis).clone();
	}

	/** O meio do avião (px): entre a ponta do nariz e o fim da cauda, na altura do eixo. */
	public double[] centro(int toneis) {
		return this.centros.get(toneis).clone();
	}

	/** As variantes do tonel (a crítica, 12: duas, "a" e "b"). */
	public List<TipoDeCarro> toneis() {
		return this.toneis;
	}

	/** A planta de um painel de asa (no espaço da peça, a asa esquerda: {x, z} da raiz e da ponta, px), ou null. */
	public double[][] planta(TipoDeCarro tipo) {
		return this.plantas.get(tipo);
	}

	/** Os tipos de seção da família (sem repetir). */
	public List<TipoDeCarro> tipos() {
		List<TipoDeCarro> t = new ArrayList<>(this.toneis);
		for (List<Secao> lista : this.secoes.values()) {
			for (Secao s : lista) {
				if (s.tipo() != null && !t.contains(s.tipo())) {
					t.add(s.tipo());
				}
			}
		}
		return t;
	}

	/** Monta a ficha da família (o FamiliaJatoMedio, gerado). */
	public static final class Construtor {
		private final String id;
		private final Map<Integer, List<Secao>> secoes = new TreeMap<>();
		private final Map<Integer, List<Apoio>> apoios = new TreeMap<>();
		private final Map<Integer, double[]> portas = new TreeMap<>();
		private final Map<Integer, double[]> centros = new TreeMap<>();
		private final List<TipoDeCarro> toneis = new ArrayList<>();
		private final Map<TipoDeCarro, double[][]> plantas = new EnumMap<>(TipoDeCarro.class);

		public Construtor(String id) {
			this.id = id;
		}

		public Construtor toneis(TipoDeCarro... t) {
			this.toneis.addAll(List.of(t));
			return this;
		}

		public Construtor secao(int n, Papel papel, TipoDeCarro tipo, double x, double y, double z, float rolagem, int lado, boolean viravel) {
			this.secoes.computeIfAbsent(n, k -> new ArrayList<>()).add(new Secao(papel, tipo, x, y, z, rolagem, lado, viravel));
			return this;
		}

		public Construtor apoio(int n, String nome, double x, double y, double z) {
			this.apoios.computeIfAbsent(n, k -> new ArrayList<>()).add(new Apoio(nome, x, y, z));
			return this;
		}

		public Construtor porta(int n, double x, double y, double z) {
			this.portas.put(n, new double[] {x, y, z});
			return this;
		}

		public Construtor centro(int n, double x, double y, double z) {
			this.centros.put(n, new double[] {x, y, z});
			return this;
		}

		public Construtor planta(TipoDeCarro tipo, double[][] pontos) {
			this.plantas.put(tipo, pontos);
			return this;
		}

		public FamiliaDeAviao pronta() {
			for (Map.Entry<Integer, List<Secao>> e : this.secoes.entrySet()) {
				e.setValue(List.copyOf(e.getValue()));
			}
			for (Map.Entry<Integer, List<Apoio>> e : this.apoios.entrySet()) {
				e.setValue(List.copyOf(e.getValue()));
			}
			return new FamiliaDeAviao(this);
		}
	}
}
