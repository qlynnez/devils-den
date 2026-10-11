package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O CHÃO DA QUEDA NA METRÓPOLE para o avião e os carros jogados (M4A2h-d, 10/10/2026; o plano do M4A2h, 3.9, com a crítica, 2 e 8): a
 * regra do chão de verdade da cidade, como o ChaoDosAvioes no aeroporto e o ChaoDasQuedas no ermo. Uma altura por coluna (o y do bloco de
 * cima), só onde a conta a sabe; fora disso a coluna é proibida:
 * <ul>
 * <li>no NÚCLEO da queda, o topo da conta (QuedaNaMetropole.Plano.topo: a coluna inteira é do ObrasDaQueda, a parte c, que escreve o
 * mesmo); com a laje solta de asfalto rachado da beira (QuedaNaMetropole.Plano.lajeSolta; a integração, 10/10/2026), a laje de meio
 * bloco em cima dele, como a da rua;</li>
 * <li>no LOTE de um prédio arrasado, na zona do arrasado (a máscara das peças do plano: QuedaNaMetropole.Plano.naMascara), o bloco firme
 * mais alto do DESENHO do prédio (o Volume do Rodovias, o mesmo que a Construcao põe: o cortado pela queda, a parte b);</li>
 * <li>na RUA (a pista e a calçada da planta, pelo Leito das Ruínas, a mesma regra da Estrada), só onde o topo é de bloco inteiro em
 * qualquer bioma: a pista sem a laje de meio bloco (o greide com a fração abaixo de meio) e sem o monte de areia da cobertura, a calçada
 * sem a placa (a quebrada) ou inteira (no greide de meio bloco); nunca no trecho destruído, no monte de um prédio desabado, no piso do
 * mobiliário, perto de uma explosão, no canteiro, no empate de duas ruas; o BURACO DA PISTA (desde 11/10/2026, a primeira rodada no
 * jogo) é o obstáculo com o alto 1 abaixo do asfalto (o fundo do buraco: o Estrada.pista põe nele o piso.buraco, o AR em todo bioma
 * menos o arenoso, a areia, e a conta não sabe o bioma): nenhuma célula nele, e a face de baixo que passa por cima dele fica 1 acima do
 * fundo, além do VAO_DA_PECA (o carro jogado com duas colunas em cima do buraco ficava pendurado 2 acima do fundo dele);</li>
 * <li>nunca num monte da queda (a zona MONTE: a parte c põe o bloco só em chão firme, e a altura dele não é só da conta), na praça, nas
 * reservas do metrô, além do raio − 24 nem no pedaço de pé das rodovias (a máscara).</li>
 * </ul>
 * A MOBÍLIA ALTA (as caixas que nada pode encostar): os blocos do mobiliário das ruas (a Sinalizacao da cidade) e as peças dos postes de
 * luz no estado que a queda deixa (QuedaNaMetropole.Plano.estadoDoPoste), cada um no y dele; o tronco das árvores mortas do canteiro.
 * <p>
 * OS ANDARES (a crítica, 8: "o chão do avião é de duas dimensões"; Avioes.Contexto): a cena que se apoia num prédio (a cauda presa na
 * laje cortada, o nariz dentro do térreo da parada, o rastro no piso do rasgo, a peça do ar que ficou no prédio) pede o chão no
 * contexto dela (em): o lote do prédio fica aberto, e o chão de cada coluna dele é o bloco firme mais alto do desenho até o nível do
 * andar (o desenho é a colisão: Avioes.confere). Guarda o que mediu. Conta pura.
 */
final class ChaoDaMetropole extends ChaoDosAvioes {
	/** O índice dos lotes e das ruas: quadrados deste lado. */
	private static final int QUADRO = 32;
	/**
	 * A coluna PROIBIDA tem a altura do que está nela (o OBSTÁCULO: o lote de pé, o monte, a árvore, a mobília no piso; obstaculo): nenhuma
	 * célula vai nela, e o desenho que passa por cima não entra no que ela tem. ⛑ 10/10/2026, o contrato do QuedasNaMetropoleTest: com um
	 * buraco fundo nas proibidas (para a pose pelos 3 apoios não ver um morro), o desenho que só raspava a coluna (sem célula nela) entrava
	 * na laje da calçada do monte e do voo baixo (0,5 e 0,8). O de quem a conta não sabe nada (fora da rua e do lote): ALTO acima do meio
	 * da cidade, tão alto que nenhum desenho passa por cima dele.
	 */
	static final int ALTO = 64;
	/**
	 * No lote do arrasado, o chão do avião é o bloco firme mais alto do desenho a até isto acima do piso do lote (blocos: o térreo, o entulho
	 * que ficou nele). ⛑ 10/10/2026, a sonda: sem o limite, o telhado do prédio que a parte b vai arrasar (o desenho de antes dela) virava o
	 * chão das peças, e o nariz cravado do mergulho subia nele (40 recusas "nariz_no_chao_mole" em 21 quedas); a cauda presa e a parada no
	 * prédio têm o andar deles (o Contexto), sem o limite.
	 */
	static final int ALTO_DO_PISO = 2;
	/** A janela do vetor das colunas, no máximo (colunas: ~4 MB de referências). */
	static final long JANELA_MAXIMA = 1_000_000;
	final PlantaDaMetropole planta;
	final QuedaNaMetropole.Plano q;
	final Rodovias r;
	private final Greide greide;
	private final Desgaste desgaste;
	private final NaCalcada.Bairro bairro;
	private final int meio;
	private final Map<Long, int[]> colunas = new HashMap<>();
	/**
	 * As colunas medidas na JANELA da extensão da queda (mais a folga), num vetor (⛑ 10/10/2026, o perfil da sonda: o mapa de Long da
	 * chave (x, z), com o hash x ^ z, caía em árvore nas diagonais e custava ~10% da conta; fora da janela, o mapa).
	 */
	private final int jx0;
	private final int jz0;
	private final int jLargura;
	private final int jAltura;
	private final int[][] janela;
	private final Map<Long, List<Predio>> lotes = new HashMap<>();
	private final Map<Long, List<Trecho>> ruas = new HashMap<>();
	private final Map<Long, Volume> volumes = new HashMap<>();
	private final Map<Trecho, double[]> caixas = new java.util.IdentityHashMap<>();
	private Map<Long, List<CaixaAlta>> mobilia;
	private final Map<List<Avioes.Andar>, NoAndar> vistas = new HashMap<>();
	/** O último contexto pedido e a vista dele (o em(ctx) é chamado a cada conta da cena: a lista dos andares tem o hash dos prédios). */
	private Avioes.Contexto ultimoContexto;
	private ChaoDosAvioes ultimaVista;

	/** O chão conta a laje solta da beira do núcleo (QuedaNaMetropole.Plano.lajeSolta; falso só na prova: a Regra LAJE_NA_BEIRA). */
	private final boolean comLajeSolta;
	/** O buraco da pista é o obstáculo no fundo dele (falso só na prova: a Regra BURACO_ABERTO; o chão de antes, o asfalto inteiro). */
	private final boolean buracoAberto;

	ChaoDaMetropole(PlantaDaMetropole planta, QuedaNaMetropole.Plano q, Rodovias r) {
		this(planta, q, r, true);
	}

	ChaoDaMetropole(PlantaDaMetropole planta, QuedaNaMetropole.Plano q, Rodovias r, boolean comLajeSolta) {
		this(planta, q, r, comLajeSolta, true);
	}

	ChaoDaMetropole(PlantaDaMetropole planta, QuedaNaMetropole.Plano q, Rodovias r, boolean comLajeSolta, boolean buracoAberto) {
		super(planta.chaoDaPlanta(planta.metropole().x(), planta.metropole().z()));
		this.planta = planta;
		this.q = q;
		this.r = r;
		this.comLajeSolta = comLajeSolta;
		this.buracoAberto = buracoAberto;
		this.greide = r.greide();
		this.desgaste = r.desgaste();
		this.meio = planta.chaoDaPlanta(planta.metropole().x(), planta.metropole().z());
		this.bairro = NaCalcada.daMetropole(planta, r.rodoviasDaCidade(planta.metropole()), r.sinalizacao(planta.metropole()));
		int[] e = q.extensao();
		int folga = 48;
		this.jx0 = e[0] - folga;
		this.jz0 = e[1] - folga;
		this.jLargura = Math.max(1, e[2] - e[0] + 1 + 2 * folga);
		this.jAltura = Math.max(1, e[3] - e[1] + 1 + 2 * folga);
		this.janela = (long) this.jLargura * this.jAltura <= JANELA_MAXIMA ? new int[this.jLargura * this.jAltura][] : null;
		for (Predio p : planta.predios()) {
			if (p.tipo() == Predio.Tipo.ROTATORIA) {
				continue;
			}
			for (int gx = Math.floorDiv(p.x0(), QUADRO); gx <= Math.floorDiv(p.x1(), QUADRO); gx++) {
				for (int gz = Math.floorDiv(p.z0(), QUADRO); gz <= Math.floorDiv(p.z1(), QUADRO); gz++) {
					this.lotes.computeIfAbsent(chave(gx, gz), k -> new ArrayList<>()).add(p);
				}
			}
		}
		double alcance = Via.AVENIDA.borda + Estrada.TALUDE;
		for (Trecho t : planta.ruas()) {
			double[] c = this.caixaDaRua(t);
			int x0 = (int) Math.floor(c[0] - alcance);
			int z0 = (int) Math.floor(c[1] - alcance);
			int x1 = (int) Math.ceil(c[2] + alcance);
			int z1 = (int) Math.ceil(c[3] + alcance);
			for (int gx = Math.floorDiv(x0, QUADRO); gx <= Math.floorDiv(x1, QUADRO); gx++) {
				for (int gz = Math.floorDiv(z0, QUADRO); gz <= Math.floorDiv(z1, QUADRO); gz++) {
					this.ruas.computeIfAbsent(chave(gx, gz), k -> new ArrayList<>()).add(t);
				}
			}
		}
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	// ================================================================================================== a coluna
	@Override
	int[] coluna(int x, int z) {
		int ix = x - this.jx0;
		int iz = z - this.jz0;
		if (this.janela != null && ix >= 0 && iz >= 0 && ix < this.jLargura && iz < this.jAltura) {
			int i = iz * this.jLargura + ix;
			int[] c = this.janela[i];
			if (c == null) {
				c = this.medir(x, z);
				this.janela[i] = c;
			}
			return c.length == 2 ? c : null;
		}
		long k = chave(x, z);
		int[] c = this.colunas.get(k);
		if (c == null) {
			c = this.medir(x, z);
			this.colunas.put(k, c);
		}
		return c.length == 2 ? c : null;
	}

	/** A coluna crua: {o chão, o chão}, {y − 1, y} (a laje) ou {o y de cima do obstáculo} (a proibida). */
	private int[] crua(int x, int z) {
		int ix = x - this.jx0;
		int iz = z - this.jz0;
		if (this.janela != null && ix >= 0 && iz >= 0 && ix < this.jLargura && iz < this.jAltura) {
			int i = iz * this.jLargura + ix;
			int[] c = this.janela[i];
			if (c == null) {
				c = this.medir(x, z);
				this.janela[i] = c;
			}
			return c;
		}
		return this.colunas.computeIfAbsent(chave(x, z), k -> this.medir(x, z));
	}

	/** A coluna PROIBIDA com o y do bloco de cima do que está nela (o obstáculo). */
	static int[] obstaculo(int y) {
		return new int[] {y};
	}

	/**
	 * A coluna pela conta (sem guardar): {o topo, o topo} (o y do bloco de cima), {y − 1, y} na LAJE de meio bloco da rua (o y dela: a
	 * altura é y + 0,5; a célula de baixo é o chão, a dela fica livre para a peça e o miúdo não vai nela), ou o OBSTÁCULO (a proibida:
	 * obstaculo, o y de cima do que está nela).
	 */
	private int[] medir(int x, int z) {
		if (this.q.nucleo(x, z)) {
			// o topo da conta; com a laje solta da beira (a integração, 10/10/2026: o plano, 4.5, a parte c a escreve em cima do topo), a laje
			// de meio bloco, como a da rua
			int t = this.q.topo(x, z);
			return this.comLajeSolta && this.q.lajeSolta(x, z) ? new int[] {t, t + 1} : new int[] {t, t};
		}
		Predio p = this.lote(x, z);
		boolean mascara = this.q.naMascara(x, z);
		if (!mascara || this.q.zona(x, z) == QuedaNaMetropole.Zona.MONTE) {
			// fora da máscara (a praça, as reservas, a rodovia, a borda, o lote intocado) e o monte (a parte c põe os blocos dele em cima do
			// chão): o de baixo mais o monte; o lote fora da máscara pelo teto dele (sem o desenho: ⛑ 10/10/2026, o perfil, o desenho de
			// todo lote em volta custava ~15% da conta)
			int base;
			if (p != null) {
				base = mascara ? this.alturaDoDesenho(p, x, z) : tetoDoLote(p);
			} else {
				int meios = this.topoDaRuaEmMeios(x, z);
				base = meios == Integer.MIN_VALUE ? this.tetoDaRua(x, z) : Math.floorDiv(meios, 2);
			}
			return obstaculo(base + (int) Math.round(this.q.monte(x, z)));
		}
		if (p != null) {
			// o piso do andar aberto: o bloco firme mais alto do desenho, perto do piso do lote (o térreo e o entulho do arrasado; o parque, o
			// estacionamento). Um telhado de pé não é chão do avião (antes da parte b, o arrasado ainda está inteiro no desenho): o obstáculo
			int y = this.topoDoDesenho(p, x, z, Integer.MAX_VALUE);
			return y == Integer.MIN_VALUE || y > p.piso() + ALTO_DO_PISO ? obstaculo(this.alturaDoDesenho(p, x, z)) : new int[] {y, y};
		}
		boolean[] buraco = new boolean[1];
		int meios = this.topoDaRuaEmMeios(x, z, buraco);
		if (meios == Integer.MIN_VALUE) {
			return obstaculo(this.tetoDaRua(x, z));
		}
		if (buraco[0] && this.buracoAberto) {
			// o buraco da pista: o ar no asfalto (fora do arenoso, a areia; a conta não sabe o bioma): nenhuma célula nele, o alto do obstáculo
			// no fundo dele (a face de baixo que passa por cima fica 1 acima, além do VAO_DA_PECA), e o desenho alto passa por cima
			return obstaculo(Math.floorDiv(meios, 2) - 1);
		}
		int y = Math.floorDiv(meios, 2);
		return (meios & 1) == 1 ? new int[] {y - 1, y} : new int[] {y, y};
	}

	/** O y de cima que o prédio de pé pode ter (os andares inteiros, o telhado, a caixa d'água e a antena: de sobra). */
	static int tetoDoLote(Predio p) {
		return p.piso() + Predio.ALTURA_DO_ANDAR * Math.max(1, p.andares()) + 12;
	}

	/** O y do bloco sólido mais alto do desenho do prédio na coluna (qualquer peça), ou o do piso − 1 (sem nenhum). */
	int alturaDoDesenho(Predio p, int x, int z) {
		return alturaDoDesenho(p, this.volume(p), x, z);
	}

	static int alturaDoDesenho(Predio p, Volume v, int x, int z) {
		for (int ly = v.altura - 1; ly >= 0; ly--) {
			if (v.em(x - p.x0(), ly, z - p.z0()).solida()) {
				return p.piso() + ly;
			}
		}
		return p.piso() - 1;
	}

	/**
	 * O y de cima do que pode estar na coluna da rua que a conta não dá como chão (o obstáculo): a árvore do canteiro, o tronco dela; o
	 * resto (o monte da cobertura, a mobília no piso, o trecho destruído, o empate, a explosão), 3 acima do greide; fora da rua, ALTO acima
	 * do meio da cidade.
	 */
	int tetoDaRua(int x, int z) {
		List<Trecho> perto = this.ruas.getOrDefault(chave(Math.floorDiv(x, QUADRO), Math.floorDiv(z, QUADRO)), List.of());
		Leito l = Leito.em(perto, x, z);
		if (l == null) {
			return this.meio + ALTO;
		}
		int h = (int) Math.floor(this.greide.altura(l.rua(), Math.max(0, Math.min(l.rua().comprimento(), l.estacao()))));
		int arvore = l.faixa() == Leito.Faixa.CANTEIRO ? this.alturaDaArvore(l.rua(), l) : 0;
		return Math.max(h + 3, h + 1 + arvore);
	}

	/** A coluna tem a laje de meio bloco por cima (a altura é o y dela mais meio)? */
	boolean laje(int x, int z) {
		int[] c = this.coluna(x, z);
		return c != null && c[0] != c[1];
	}

	/** A altura do chão (o topo do bloco de cima; na laje, meio bloco acima do y dela); onde a conta não sabe, a do meio da cidade. */
	@Override
	public double altura(double x, double z) {
		return this.altura((int) Math.floor(x), (int) Math.floor(z));
	}

	@Override
	double altura(int x, int z) {
		int[] c = this.crua(x, z);
		return c.length == 1 ? c[0] + 1 : c[0] != c[1] ? c[1] + 0.5 : c[1] + 1;
	}

	/**
	 * O y do bloco firme mais alto do desenho do prédio na coluna, até o nível (o y do mundo; Integer.MAX_VALUE: o alto do que ficou), ou
	 * Integer.MIN_VALUE: o bloco mais alto até ali não é firme (a luminária, o tronco, a telha de escada, o vidro) ou não há nenhum.
	 */
	int topoDoDesenho(Predio p, int x, int z, int nivel) {
		return topoDoDesenho(p, this.volume(p), x, z, nivel);
	}

	static int topoDoDesenho(Predio p, Volume v, int x, int z, int nivel) {
		int lx = x - p.x0();
		int lz = z - p.z0();
		int ate = nivel == Integer.MAX_VALUE ? v.altura - 1 : Math.min(v.altura - 1, nivel - p.piso());
		for (int ly = ate; ly >= 0; ly--) {
			Peca pc = v.em(lx, ly, lz);
			if (!pc.solida()) {
				continue;
			}
			return firmeNoDesenho(pc) ? p.piso() + ly : Integer.MIN_VALUE;
		}
		return Integer.MIN_VALUE;
	}

	/** A peça do desenho é um bloco inteiro, firme por cima (o piso, a laje, a parede, o concreto, o entulho...)? */
	static boolean firmeNoDesenho(Peca p) {
		return switch (p) {
			case CHAO, PISO, LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, TELHADO, PAREDE, PAREDE_GASTA, BASE, PILAR, FAIXA, CALCADA, ASFALTO, VAGA, QUADRA,
					QUADRA_FAIXA, CONCRETO, QUEIMADO, ENTULHO, TELHA, PEDRA, PEDRA_RACHADA, PEDRA_LISA -> true;
			default -> false;
		};
	}

	/** O desenho do prédio (o do Rodovias: o mesmo que a Construcao põe), guardado. */
	Volume volume(Predio p) {
		return this.volumes.computeIfAbsent(p.semente(), k -> this.r.volume(p, this.planta.explosoes()));
	}

	/**
	 * O TOPO DA RUA na coluna em MEIOS BLOCOS (a regra da Estrada: a pista, a calçada, o canteiro; o mesmo em qualquer bioma): 2·y do bloco
	 * de cima, mais 1 quando ele é a laje de baixo (o topo meio bloco acima do y); Integer.MIN_VALUE fora da rua, na árvore morta do
	 * canteiro, no monte da cobertura (o do bioma), no trecho destruído, no empate de duas ruas, no monte de um prédio desabado, no piso do
	 * mobiliário e perto de uma explosão.
	 */
	int topoDaRuaEmMeios(int x, int z) {
		return this.topoDaRuaEmMeios(x, z, new boolean[1]);
	}

	/** O mesmo, dizendo em 'buraco[0]' se a coluna é um BURACO DA PISTA (o asfalto no y dela é o piso.buraco do Estrada.pista). */
	int topoDaRuaEmMeios(int x, int z, boolean[] buraco) {
		List<Trecho> perto = this.ruas.getOrDefault(chave(Math.floorDiv(x, QUADRO), Math.floorDiv(z, QUADRO)), List.of());
		Leito l = Leito.em(perto, x, z);
		if (l == null) {
			return Integer.MIN_VALUE;
		}
		// o empate: a Estrada fica com a primeira da lista DELA (as rodovias e as ruas perto do chunk), que pode não ser a da planta
		double alcance = Math.abs(l.lado()) + 1;
		for (Trecho o : perto) {
			if (o == l.rua()) {
				continue;
			}
			double[] c = this.caixaDaRua(o);
			if (x + 0.5 < c[0] - alcance || x + 0.5 > c[2] + alcance || z + 0.5 < c[1] - alcance || z + 0.5 > c[3] + alcance) {
				// a outra longe demais para o mesmo lado (a conta barata antes da posição: a caixa dos pontos da curva dela)
				continue;
			}
			Povoados.Posicao p = Povoados.posicao(o, x + 0.5, z + 0.5);
			if (p != null && Math.abs(Math.abs(p.lado()) - Math.abs(l.lado())) < 1e-6) {
				return Integer.MIN_VALUE;
			}
		}
		Trecho t = l.rua();
		double s = Math.max(0, Math.min(t.comprimento(), l.estacao()));
		if (s != l.estacao() || this.desgaste.destruido(t, l.estacao())) {
			return Integer.MIN_VALUE;
		}
		double altura = this.greide.altura(t, l.estacao());
		int h = (int) Math.floor(altura);
		boolean meioBloco = altura - h >= 0.5;
		int meios;
		switch (l.faixa()) {
			case PISTA -> {
				// a regra da Estrada.pista: a cobertura (o chão do bioma, sem a laje; o monte de cima é do bioma, e a coluna fica de fora), o
				// buraco e a borda esfarelada (sem a laje), a faixa pintada e o asfalto (com a laje no greide de meio bloco: todo asfalto do
				// Piso a tem)
				double cobre = this.desgaste.cobertura(t, l.estacao());
				if (cobre > 0 && this.desgaste.ruido(x, z, 2.0, 7) < cobre) {
					if (cobre > 0.5 && this.desgaste.ruido(x, z, 3.0, 8) < cobre - 0.35) {
						return Integer.MIN_VALUE;
					}
					meios = 2 * h;
				} else if (this.desgaste.buraco(x, z)) {
					meios = 2 * h;
					buraco[0] = true;
				} else if (Math.abs(l.lado()) > t.via().meiaPista - 0.9 && this.desgaste.ruido(x, z, 3.0, 9) < 0.3) {
					meios = 2 * h;
				} else {
					meios = meioBloco ? 2 * (h + 1) + 1 : 2 * h;
				}
			}
			case CALCADA -> {
				// a regra da Estrada.calcada (Leito.topoDaCalcada): sem a placa, o bloco de baixo; com ela, a calçada inteira (no meio bloco) ou a
				// laje
				double rr = this.desgaste.ruido(x, z, 2.0, 14);
				meios = rr < Leito.SEM_LAJE ? 2 * h : meioBloco ? 2 * (h + 1) : 2 * (h + 1) + 1;
			}
			case CANTEIRO -> {
				// a regra da Estrada.canteiro: a calçada levantada; na coluna do meio, a árvore morta (o tronco não é chão)
				if (this.alturaDaArvore(t, l) > 0) {
					return Integer.MIN_VALUE;
				}
				meios = meioBloco ? 2 * (h + 1) : 2 * (h + 1) + 1;
			}
			default -> {
				return Integer.MIN_VALUE;
			}
		}
		if (this.bairro.noMonte(x, z) || this.bairro.noPiso(x, z) || this.bairro.explosaoPerto(x, meios / 2 + 1, z)) {
			return Integer.MIN_VALUE;
		}
		return meios;
	}

	/** A caixa dos pontos da curva da rua {x0, z0, x1, z1}, guardada. */
	private double[] caixaDaRua(Trecho t) {
		return this.caixas.computeIfAbsent(t, ChaoDaMetropole::caixa);
	}

	/** A caixa dos pontos da curva da rua {x0, z0, x1, z1} (a curva pode sair da caixa das duas pontas). */
	static double[] caixa(Trecho t) {
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (int i = 0; i < t.xs().length; i++) {
			c[0] = Math.min(c[0], t.xs()[i]);
			c[1] = Math.min(c[1], t.zs()[i]);
			c[2] = Math.max(c[2], t.xs()[i]);
			c[3] = Math.max(c[3], t.zs()[i]);
		}
		return c;
	}

	@Override
	Predio lote(int x, int z) {
		List<Predio> l = this.lotes.get(chave(Math.floorDiv(x, QUADRO), Math.floorDiv(z, QUADRO)));
		if (l != null) {
			for (Predio p : l) {
				if (p.contem(x, z)) {
					return p;
				}
			}
		}
		return null;
	}

	@Override
	boolean naDuna(int x, int z) {
		return false;
	}

	@Override
	boolean firme(int x, int z) {
		return this.coluna(x, z) != null;
	}

	@Override
	boolean proibida(int x, int z, Predio hangar, boolean patio) {
		return this.coluna(x, z) == null;
	}

	@Override
	boolean emLote(int x, int z) {
		return this.lote(x, z) != null;
	}

	@Override
	int altoDaCerca(int x, int z) {
		return 0;
	}

	// ================================================================================================== a mobília
	@Override
	List<CaixaAlta> mobilia(int x0, int z0, int x1, int z1) {
		Map<Long, List<CaixaAlta>> m = this.mobilia();
		List<CaixaAlta> saida = new ArrayList<>();
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				List<CaixaAlta> l = m.get(chave(x, z));
				if (l != null) {
					saida.addAll(l);
				}
				int[] arvore = this.arvoreDoCanteiro(x, z);
				if (arvore != null) {
					saida.add(coluna(x, z, arvore[0], arvore[1]));
				}
			}
		}
		return saida;
	}

	/**
	 * A MOBÍLIA das ruas na extensão da queda (feita uma vez): os blocos do mobiliário (a Sinalizacao: o semáforo, a placa, o abrigo, o
	 * bicicletário; cada bloco no y dele, e a peça deitada no chão no topo da rua) e as peças dos postes de luz no estado que a queda deixa
	 * (o que não nasce fica de fora; cada peça no y dela, com a folga do pé do poste).
	 */
	private Map<Long, List<CaixaAlta>> mobilia() {
		if (this.mobilia != null) {
			return this.mobilia;
		}
		Map<Long, List<CaixaAlta>> m = new HashMap<>();
		int[] e = this.q.extensao();
		int folga = 24;
		Sinalizacao s = this.r.sinalizacao(this.planta.metropole());
		if (s != null) {
			for (Sinalizacao.Objeto o : s.objetos()) {
				if (o.x() < e[0] - folga || o.x() > e[2] + folga || o.z() < e[1] - folga || o.z() > e[3] + folga || !this.nasce(o)) {
					continue;
				}
				for (Sinalizacao.Bloco b : o.blocos()) {
					// a peça deitada no chão (NO_CHAO: o y lido pelo escritor) fica no topo da rua ali (o greide; a laje e a calçada, até 2 acima)
					int h = b.y() == Sinalizacao.NO_CHAO ? this.alturaDaRua(b.x(), b.z()) : 0;
					double y0 = b.y() == Sinalizacao.NO_CHAO ? h - 1 : b.y();
					double y1 = b.y() == Sinalizacao.NO_CHAO ? h + 3 : b.y() + 1;
					m.computeIfAbsent(chave(b.x(), b.z()), k -> new ArrayList<>()).add(coluna(b.x(), b.z(), y0, y1));
				}
			}
		}
		for (Trecho t : this.planta.ruas()) {
			double[] c = this.caixaDaRua(t);
			if (c[2] < e[0] - folga || c[0] > e[2] + folga || c[3] < e[1] - folga || c[1] > e[3] + folga) {
				continue;
			}
			for (PostesDeLuz.Poste p0 : PostesDeLuz.doTrecho(t, this.desgaste)) {
				PostesDeLuz.Poste p = this.q.estadoDoPoste(p0);
				if (p == null || p.estado() == PostesDeLuz.Estado.SUMIDO) {
					continue;
				}
				int h = (int) Math.floor(this.greide.altura(t, Math.max(0, Math.min(t.comprimento(), p.estacao()))));
				for (PostesDeLuz.Peca pc : PostesDeLuz.pecas(p)) {
					// cada peça no y dela: a Estrada põe o poste em cima do topo da coluna, de h − 1 a h + 1 (o pé de h a h + 2); ⛑
					// 10/10/2026, a sonda: com a coluna inteira do chão até o braço, o braço por cima do sulco recusava os pedaços deitados
					// debaixo dele (457 das ~550 recusas dos pedaços)
					int x = p.x() + pc.dx();
					int z = p.z() + pc.dz();
					m.computeIfAbsent(chave(x, z), k -> new ArrayList<>()).add(coluna(x, z, h + pc.dy() - 1, h + pc.dy() + 3));
				}
			}
		}
		this.mobilia = m;
		return m;
	}

	/**
	 * O objeto do mobiliário nasce na cidade da queda (o plano, 3.7; quem decide é a Sinalizacao da parte c, pela mesma conta)? Não nasce o
	 * que encosta no núcleo ou num monte nem o que a queda deixa sumido (QuedaNaMetropole.Plano.estadoDoObjeto); o resto fica, e conta
	 * inteiro (o caído e a estrutura da parte c ficam dentro das colunas dele).
	 */
	boolean nasce(Sinalizacao.Objeto o) {
		for (Sinalizacao.Bloco b : o.blocos()) {
			QuedaNaMetropole.Zona z = this.q.zona(b.x(), b.z());
			if (z == QuedaNaMetropole.Zona.NUCLEO || z == QuedaNaMetropole.Zona.MONTE) {
				return false;
			}
		}
		QuedaNaMetropole.Objeto qual = switch (o.tipo()) {
			case SEMAFORO, CRUZAMENTO -> QuedaNaMetropole.Objeto.SEMAFORO;
			case PONTO_METROPOLE, PONTO_VILA -> QuedaNaMetropole.Objeto.ABRIGO;
			case BICICLETARIO, FAIXA -> null;
			default -> QuedaNaMetropole.Objeto.PLACA;
		};
		QuedaNaMetropole.Forcado f = qual == null ? null : this.q.estadoDoObjeto(qual, o.x(), o.z());
		return f == null || f.estado() != QuedaNaMetropole.EstadoForcado.NAO_NASCE && f.estado() != QuedaNaMetropole.EstadoForcado.SUMIDO;
	}

	/** O rumo da rua na coluna (graus, o do Trens.rumo: a direção dela ali), ou NaN fora da rua. */
	double rumoDaRua(int x, int z) {
		List<Trecho> perto = this.ruas.getOrDefault(chave(Math.floorDiv(x, QUADRO), Math.floorDiv(z, QUADRO)), List.of());
		Leito l = Leito.em(perto, x, z);
		if (l == null) {
			return Double.NaN;
		}
		Povoados.Posicao p = Povoados.posicao(l.rua(), x + 0.5, z + 0.5);
		return p == null ? Double.NaN : Trens.rumo(p.dirX(), p.dirZ());
	}

	/** O y do topo da rua na coluna pelo greide (o da rua mais perto; fora dela, o do meio da cidade). */
	private int alturaDaRua(int x, int z) {
		List<Trecho> perto = this.ruas.getOrDefault(chave(Math.floorDiv(x, QUADRO), Math.floorDiv(z, QUADRO)), List.of());
		Leito l = Leito.em(perto, x, z);
		if (l == null) {
			return this.meio;
		}
		return (int) Math.floor(this.greide.altura(l.rua(), Math.max(0, Math.min(l.rua().comprimento(), l.estacao()))));
	}

	/**
	 * A ÁRVORE MORTA do canteiro na coluna (a regra da Estrada.canteiro: na coluna do meio, uma a cada ESPACO_ARVORE da estação, em 70%,
	 * de 2 a 5 de tronco), fora do núcleo (o ObrasDaQueda limpa a coluna) e do monte, e a que a queda deixa (a que não nasce sai; o toco
	 * fica na caixa da inteira): {o y de baixo, o de cima} da caixa dela, ou null. ⛑
	 * 10/10/2026, a sonda: com a linha do meio inteira como árvore, o canteiro recusava os pedaços pela avenida (2.653 recusas).
	 */
	private int[] arvoreDoCanteiro(int x, int z) {
		QuedaNaMetropole.Zona zo = this.q.zona(x, z);
		if (zo == QuedaNaMetropole.Zona.NUCLEO || zo == QuedaNaMetropole.Zona.MONTE) {
			return null;
		}
		List<Trecho> perto = this.ruas.getOrDefault(chave(Math.floorDiv(x, QUADRO), Math.floorDiv(z, QUADRO)), List.of());
		Leito l = Leito.em(perto, x, z);
		if (l == null || l.faixa() != Leito.Faixa.CANTEIRO) {
			return null;
		}
		int altura = this.alturaDaArvore(l.rua(), l);
		if (altura == 0) {
			return null;
		}
		// a árvore como a queda a deixa (QuedaNaMetropole.Plano.estadoDoObjeto, a ÁRVORE: no voo baixo e na asa baixa, não nasce ou o toco)
		QuedaNaMetropole.Forcado f = this.q.estadoDoObjeto(QuedaNaMetropole.Objeto.ARVORE, x, z);
		if (f != null && (f.estado() == QuedaNaMetropole.EstadoForcado.NAO_NASCE || f.estado() == QuedaNaMetropole.EstadoForcado.SUMIDO)) {
			return null;
		}
		int h = (int) Math.floor(this.greide.altura(l.rua(), l.estacao()));
		return new int[] {h, h + altura + 2};
	}

	/** Na avenida, uma árvore morta no canteiro a cada isto (blocos; a Estrada.ESPACO_ARVORE, a mesma regra). */
	static final double ESPACO_ARVORE = 12;

	/** A altura do tronco da árvore morta do canteiro no lugar do Leito (a regra da Estrada.canteiro), ou 0 (sem árvore). */
	int alturaDaArvore(Trecho t, Leito l) {
		if (Math.abs(l.lado()) >= 0.5) {
			return 0;
		}
		long k = (long) Math.floor(l.estacao() / ESPACO_ARVORE);
		double noTrecho = l.estacao() - k * ESPACO_ARVORE;
		if (noTrecho < ESPACO_ARVORE / 2 || noTrecho >= ESPACO_ARVORE / 2 + 1 || this.desgaste.dado(t.semente(), k, 42) >= 0.7) {
			return 0;
		}
		return 2 + (int) (this.desgaste.dado(t.semente(), k, 43) * 4);
	}

	private static CaixaAlta coluna(int x, int z, double y0, double y1) {
		return new CaixaAlta(new Trens.Caixa(x + 0.5, z + 0.5, 0, 1, 0.5, 0.5), y0, y1);
	}

	// ================================================================================================== os andares
	@Override
	ChaoDosAvioes em(Avioes.Contexto ctx) {
		if (ctx.andares().isEmpty()) {
			return this;
		}
		if (ctx == this.ultimoContexto) {
			return this.ultimaVista;
		}
		ChaoDosAvioes v = this.vistas.computeIfAbsent(ctx.andares(), k -> new NoAndar(this, k));
		this.ultimoContexto = ctx;
		this.ultimaVista = v;
		return v;
	}

	/**
	 * O CHÃO NO CONTEXTO DOS ANDARES: o lote de cada prédio do contexto fica aberto, e o chão de cada coluna dele é o bloco firme mais alto
	 * do desenho até o nível do andar; o resto, o chão da cidade.
	 */
	static final class NoAndar extends ChaoDosAvioes {
		final ChaoDaMetropole base;
		final List<Avioes.Andar> andares;
		private final Map<Long, int[]> colunas = new HashMap<>();

		NoAndar(ChaoDaMetropole base, List<Avioes.Andar> andares) {
			super(base.meio);
			this.base = base;
			this.andares = andares;
		}

		private Avioes.Andar andar(int x, int z) {
			for (Avioes.Andar a : this.andares) {
				if (a.predio().contem(x, z)) {
					return a;
				}
			}
			return null;
		}

		@Override
		int[] coluna(int x, int z) {
			Avioes.Andar a = this.andar(x, z);
			if (a == null) {
				return this.base.coluna(x, z);
			}
			int[] c = this.crua(a, x, z);
			return c.length == 2 ? c : null;
		}

		/** A coluna crua do lote do andar: o chão até o nível dele, ou o obstáculo (o mais alto do desenho; no monte, mais o monte). */
		private int[] crua(Avioes.Andar a, int x, int z) {
			long k = chave(x, z);
			int[] c = this.colunas.get(k);
			if (c == null) {
				if (this.base.q.zona(x, z) == QuedaNaMetropole.Zona.MONTE) {
					// o monte da queda (a parte c põe o bloco dele no chão firme, também dentro do lote) não é chão de ninguém
					c = obstaculo(alturaDoDesenho(a.predio(), a.volume(), x, z) + (int) Math.round(this.base.q.monte(x, z)));
				} else {
					int y = topoDoDesenho(a.predio(), a.volume(), x, z, a.nivel());
					c = y == Integer.MIN_VALUE ? obstaculo(alturaDoDesenho(a.predio(), a.volume(), x, z)) : new int[] {y, y};
				}
				this.colunas.put(k, c);
			}
			return c;
		}

		@Override
		public double altura(double x, double z) {
			return this.altura((int) Math.floor(x), (int) Math.floor(z));
		}

		@Override
		double altura(int x, int z) {
			Avioes.Andar a = this.andar(x, z);
			if (a == null) {
				return this.base.altura(x, z);
			}
			int[] c = this.crua(a, x, z);
			return c.length == 1 ? c[0] + 1 : c[1] + 1;
		}

		@Override
		Predio lote(int x, int z) {
			return this.base.lote(x, z);
		}

		@Override
		boolean naDuna(int x, int z) {
			return false;
		}

		@Override
		boolean firme(int x, int z) {
			return this.coluna(x, z) != null;
		}

		@Override
		boolean proibida(int x, int z, Predio hangar, boolean patio) {
			return this.coluna(x, z) == null;
		}

		@Override
		boolean emLote(int x, int z) {
			return this.base.emLote(x, z);
		}

		@Override
		int altoDaCerca(int x, int z) {
			return 0;
		}

		@Override
		List<CaixaAlta> mobilia(int x0, int z0, int x1, int z1) {
			return this.base.mobilia(x0, z0, x1, z1);
		}

		@Override
		ChaoDosAvioes em(Avioes.Contexto ctx) {
			return this.base.em(ctx);
		}
	}
}
