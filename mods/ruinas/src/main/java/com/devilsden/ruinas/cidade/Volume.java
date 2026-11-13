package com.devilsden.ruinas.cidade;

import java.util.Arrays;

/**
 * O prédio desenhado, bloco a bloco, antes de ir para o mundo: uma caixa de Peca com x (largura), y
 * (altura, a partir do piso do térreo) e z (profundidade). Fora da caixa, é NADA.
 *
 * Cada célula guarda também um RUMO (0 norte, 1 leste, 2 sul, 3 oeste): a direção das peças dos
 * estabelecimentos (Peca). Pôr uma peça sem rumo zera o rumo da célula.
 */
public final class Volume {
	public final int largura;
	public final int altura;
	public final int profundidade;
	private final Peca[] celulas;
	private final byte[] rumos;
	/**
	 * As MARCAS do desenho (a decoração parte 3, a frente 1R, 18/10/2026): os lugares que o desenho anota sem mudar nenhuma célula (a fileira
	 * do check-in, o anel e o centro da restituição, o portão de cada ponte), girados junto com o prédio; e os NÚMEROS pintados que o
	 * PrediosDoAeroporto.parte3 deixa no fim do projetar (a Construcao os põe, cada um na célula de ar colada na parede dele). Nenhum dos dois
	 * entra no hash do desenho (o HashDeAntes lê as células e os rumos).
	 */
	private final java.util.List<Marca> marcas = new java.util.ArrayList<>();
	private final java.util.List<Marca> numeros = new java.util.ArrayList<>();

	/** Uma marca: a célula, o rumo (0 norte, 1 leste, 2 sul, 3 oeste; gira com o prédio), o tipo e o valor. */
	public record Marca(int x, int y, int z, int rumo, int tipo, int valor) {
	}

	/** Os tipos de marca (PrediosDoAeroporto): a fileira do check-in, o anel e o centro da restituição, o portão, o número pintado. */
	public static final int FILEIRA = 1, ANEL = 2, CENTRO_DO_ANEL = 3, PORTAO = 4, NUMERO = 5;
	/** A porta da delegacia (a 3R, 31/10/2026: o X da fita zebrada; a célula de baixo da folha do oeste do desenho, o rumo para fora). */
	public static final int PORTA = 6;
	/**
	 * Os CARTAZES COLADOS (a decoração parte 3, a frente 3R, 31/10/2026): a lista à parte que o Obras3R.cartazes deixa no fim do projetar,
	 * como os números (a célula de ar colada na parede, o rumo para fora, o valor: a imagem | a forma << 5). Nenhuma célula muda: o hash do
	 * desenho, a decoração e os leitores do desenho cru não os veem; a Construcao os põe.
	 */
	private final java.util.List<Marca> colados = new java.util.ArrayList<>();

	public void colar(int x, int y, int z, int rumo, int valor) {
		this.colados.add(new Marca(x, y, z, rumo & 3, 7, valor));
	}

	public java.util.List<Marca> colados() {
		return this.colados;
	}

	public void marcar(int x, int y, int z, int rumo, int tipo, int valor) {
		this.marcas.add(new Marca(x, y, z, rumo & 3, tipo, valor));
		this.indice = null;
	}

	/**
	 * A marca da 4R (a decoração parte 3, a onda 4, 06/11/2026): o código da peça da 4R na célula (a forma, a parte, o estado, a cor: o
	 * Obras4R), que a Construcao lê para escolher o bloco. Nenhuma célula muda por ela.
	 */
	public static final int MARCA_4R = 40;
	private java.util.Map<Long, Marca> indice;

	/** A marca do tipo na célula, ou null (o índice é feito na primeira pergunta e refeito depois de uma marca nova). */
	public Marca marcaEm(int x, int y, int z, int tipo) {
		if (this.indice == null) {
			java.util.Map<Long, Marca> m = new java.util.HashMap<>();
			for (Marca k : this.marcas) {
				m.put(chave(k.x(), k.y(), k.z(), k.tipo()), k);
			}
			this.indice = m;
		}
		return this.indice.get(chave(x, y, z, tipo));
	}

	private static long chave(int x, int y, int z, int tipo) {
		return ((long) (x & 0xFFFF) << 40) ^ ((long) (y & 0xFFF) << 28) ^ ((long) (z & 0xFFFF) << 12) ^ (tipo & 0xFFF);
	}

	public java.util.List<Marca> marcas() {
		return java.util.Collections.unmodifiableList(this.marcas);
	}

	/** O número pintado (valor: o algarismo | amarelo << 4 | o estado << 5) na célula de ar, de frente para o rumo. */
	public void pintarNumero(int x, int y, int z, int rumo, int valor) {
		this.numeros.add(new Marca(x, y, z, rumo & 3, NUMERO, valor));
	}

	public java.util.List<Marca> numeros() {
		return java.util.Collections.unmodifiableList(this.numeros);
	}

	public Volume(int largura, int altura, int profundidade) {
		this.largura = largura;
		this.altura = altura;
		this.profundidade = profundidade;
		this.celulas = new Peca[largura * altura * profundidade];
		this.rumos = new byte[largura * altura * profundidade];
		Arrays.fill(this.celulas, Peca.NADA);
	}

	public boolean dentro(int x, int y, int z) {
		return x >= 0 && y >= 0 && z >= 0 && x < this.largura && y < this.altura && z < this.profundidade;
	}

	public Peca em(int x, int y, int z) {
		return this.dentro(x, y, z) ? this.celulas[(y * this.profundidade + z) * this.largura + x] : Peca.NADA;
	}

	/** O rumo da célula: 0 norte, 1 leste, 2 sul, 3 oeste. */
	public int rumo(int x, int y, int z) {
		return this.dentro(x, y, z) ? this.rumos[(y * this.profundidade + z) * this.largura + x] : 0;
	}

	public void por(int x, int y, int z, Peca peca) {
		this.por(x, y, z, peca, 0);
	}

	/** Põe a peça com o rumo dela (0 norte, 1 leste, 2 sul, 3 oeste). */
	public void por(int x, int y, int z, Peca peca, int rumo) {
		if (this.dentro(x, y, z)) {
			int i = (y * this.profundidade + z) * this.largura + x;
			this.celulas[i] = peca;
			this.rumos[i] = (byte) (rumo & 3);
		}
	}

	/** Põe a peça só onde ainda não há nada sólido. */
	public void porSeVazio(int x, int y, int z, Peca peca) {
		this.porSeVazio(x, y, z, peca, 0);
	}

	public void porSeVazio(int x, int y, int z, Peca peca, int rumo) {
		if (!this.em(x, y, z).solida()) {
			this.por(x, y, z, peca, rumo);
		}
	}

	/**
	 * O mesmo prédio girado: a frente desenhada (norte, z = 0) vai para o lado 'frente' do lote. Nas
	 * frentes leste e oeste, a largura e a profundidade trocam de lugar.
	 */
	public Volume girado(Predio.Frente frente) {
		boolean troca = frente == Predio.Frente.LESTE || frente == Predio.Frente.OESTE;
		int w = troca ? this.profundidade : this.largura;
		int d = troca ? this.largura : this.profundidade;
		Volume girado = new Volume(w, this.altura, d);
		int voltas = switch (frente) {
			case NORTE -> 0;
			case LESTE -> 1;
			case SUL -> 2;
			case OESTE -> 3;
		};
		for (int y = 0; y < this.altura; y++) {
			for (int z = 0; z < this.profundidade; z++) {
				for (int x = 0; x < this.largura; x++) {
					int lx;
					int lz;
					switch (frente) {
						case LESTE -> {
							lx = w - 1 - z;
							lz = x;
						}
						case SUL -> {
							lx = w - 1 - x;
							lz = d - 1 - z;
						}
						case OESTE -> {
							lx = z;
							lz = d - 1 - x;
						}
						default -> {
							lx = x;
							lz = z;
						}
					}
					girado.por(lx, y, lz, this.em(x, y, z).girada(frente), this.rumo(x, y, z) + voltas);
				}
			}
		}
		// as marcas giram com o prédio (a parte 3)
		for (Marca m : this.marcas) {
			int lx = switch (frente) {
				case LESTE -> w - 1 - m.z();
				case SUL -> w - 1 - m.x();
				case OESTE -> m.z();
				default -> m.x();
			};
			int lz = switch (frente) {
				case LESTE -> m.x();
				case SUL -> d - 1 - m.z();
				case OESTE -> d - 1 - m.x();
				default -> m.z();
			};
			girado.marcar(lx, m.y(), lz, m.rumo() + voltas, m.tipo(), m.valor());
		}
		return girado;
	}

	/** Quantas células têm esta peça. */
	public int contar(Peca peca) {
		int n = 0;
		for (Peca p : this.celulas) {
			if (p == peca) {
				n++;
			}
		}
		return n;
	}
}
