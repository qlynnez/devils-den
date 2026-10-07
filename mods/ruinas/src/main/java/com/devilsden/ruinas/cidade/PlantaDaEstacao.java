package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Estacoes.Estacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais.Terminal;

/**
 * A PLANTA DA ESTAÇÃO de passageiros (M4A1b, nível 2: lê o nível 1, Estacoes, o chão cru, a altura da ponta da cruz da vila
 * e o perfil do trilho: o do ramal na testa, o da linha na parada). O pedido do dono (06/10/2026): "estações de passageiros
 * na superfície, raras, só nas cidades menores"; sem armazém (D4). Proposta do agente (patios.md §4):
 *
 * - NA TESTA do ramal: a PLATAFORMA (ou duas) ao lado do trilho, do para-choque para fora, o lote da ESTACAO na frente do
 *   para-choque (o APEADEIRO, em 20%: só o largo, a PRACA) e a rua de acesso, que continua a rua da cruz da vila (E) até a
 *   frente do lote (F; mais um pedaço de lado até G, se a porta do ramal deslizou). A rua tem de 12 a 29 de comprimento, o
 *   bastante para não subir mais que 1 em 3 (a regra das ruas da vila); se nem 29 bastam, a estação fica sem rua (o barranco).
 *   O piso dos lotes é H_r, a altura do PERFIL no fim do ramal (o topo do lastro): a plataforma fica 1 acima dele. Não é o
 *   alturaB do ramal (o desejado): o PerfilDoTrilho traz a ponta B para dentro do que a subida de 1 em 30 alcança, e no morro
 *   o trilho de verdade fica blocos abaixo ou acima dele. Se o perfil ali não é um bloco inteiro, não há estação;
 * - NA PARADA ao lado da linha: só se o perfil da linha aceitou o trecho plano (PerfilDoTrilho.Perfil.parada) e ali é LEITO;
 *   a plataforma do lado da vila, o lote da estação atrás dela, de frente para a vila, e a rua de acesso pelo braço da cruz, em
 *   nós a cada no máximo 32 com a altura do chão combinada (subida de até 1 em 3, E e F presos); se não fechar, não há parada.
 * Os nós das ruas têm a altura FIXADA aqui (F e G em H − 1; os do meio, combinados), antes de a rua sair desta planta. Um lote
 * cujo chão cru passa de DESNIVEL do piso não entra (a estação de testa sem lote fica só com a plataforma).
 */
public final class PlantaDaEstacao implements Planta {
	/** A rua de acesso da testa: de ACESSO_DE a ACESSO_ATE blocos (o lote da estação fica com o resto até o para-choque). */
	static final int ACESSO_DE = 12;
	static final int ACESSO_ATE = 29;
	/** A subida máxima da rua de acesso (a das ruas da vila). */
	static final double SUBIDA = Greide.INCLINACAO_MAXIMA;
	/** Os nós da rua de acesso da parada ficam a no máximo isto um do outro. */
	static final int ENTRE_NOS = 32;

	static final long SAL_PLANTA = 0x5A1A_E57A_1190L;
	static final long C_ESTILO = 1190;
	static final long C_ANDARES = 1191;
	static final long C_ESTADO = 1192;
	static final long C_EXPLOSAO = 1193;
	/** Os pares (sal, canal) do nível 2 da estação (os canais 1190 a 1199). */
	public static final long[][] CANAIS = {{SAL_PLANTA, C_ESTILO}, {SAL_PLANTA, C_ANDARES}, {SAL_PLANTA, C_ESTADO}, {SAL_PLANTA, C_EXPLOSAO}};

	private final Estacao estacao;
	private final List<Predio> predios = new ArrayList<>();
	private final List<Trecho> ruas = new ArrayList<>();
	private final List<Explosao> explosoes = new ArrayList<>();
	private double altura = Double.NaN;

	private PlantaDaEstacao(Estacao estacao) {
		this.estacao = estacao;
	}

	public Estacao estacao() {
		return this.estacao;
	}

	@Override
	public List<Predio> predios() {
		return Collections.unmodifiableList(this.predios);
	}

	@Override
	public List<Explosao> explosoes() {
		return Collections.unmodifiableList(this.explosoes);
	}

	/** A rua de acesso (os nós já fixados), vazia sem ela. */
	public List<Trecho> ruas() {
		return Collections.unmodifiableList(this.ruas);
	}

	/** A altura do piso (o topo do lastro do trilho ali), ou NaN se a estação não existe. */
	public double altura() {
		return this.altura;
	}

	/** A estação existe (alguma plataforma ou prédio)? */
	public boolean existe() {
		return !this.predios.isEmpty();
	}

	/**
	 * A planta da estação. 'noE': o nó da ponta da cruz da vila (da planta da vila, com a altura já fixada), ou null; 'perfil':
	 * o perfil dos trilhos (a testa lê o do ramal; a parada, o da linha).
	 */
	public static PlantaDaEstacao de(Estacao e, Povoados pv, Greide g, PerfilDoTrilho perfil, Povoado noE) {
		PlantaDaEstacao planta = new PlantaDaEstacao(e);
		if (e.tipo() == Estacoes.Tipo.TESTA) {
			planta.testa(e, pv, g, perfil, noE);
		} else {
			planta.parada(e, pv, g, perfil, noE);
		}
		return planta;
	}

	private Predio predio(Tipo tipo, int[] r, int andares, int piso, Estilo estilo, Frente frente, double estado, long semente) {
		Predio p = new Predio(tipo, r[0], r[1], r[2], r[3], andares, piso, estilo, frente, estado, semente);
		this.predios.add(p);
		return p;
	}

	/** O estilo da estação: tijolo 45%, reboco 40%, madeira 15%. */
	private static Estilo estilo(double u) {
		return u < 0.45 ? Estilo.TIJOLO : u < 0.85 ? Estilo.REBOCO : Estilo.MADEIRA;
	}

	// ======================================================================================= a testa
	private void testa(Estacao e, Povoados pv, Greide g, PerfilDoTrilho perfil, Povoado noE) {
		long se = Povoados.mistura(e.semente() ^ SAL_PLANTA);
		// o piso: o topo do lastro de verdade no para-choque (o perfil é plano nos últimos Ferrovias.PLATAFORMA blocos do ramal),
		// nunca o alturaB desejado (⛑ 07/10/2026, a revisão: num chão de ±40, 3 de 21 estações de testa ficavam de 3 a 14 blocos
		// fora do trilho). Fora do bloco inteiro, a plataforma não casa com o lastro: sem estação
		double hp = perfil.perfil(e.trilho()).altura(e.trilho().trecho().comprimento());
		if (Math.abs(hp - Math.rint(hp)) > 1e-6) {
			return;
		}
		int h = (int) Math.rint(hp);
		this.altura = h;
		// a rua de acesso: de 12 a 29, o bastante para a subida
		int acesso = ACESSO_DE;
		boolean comRua = noE != null;
		if (comRua) {
			double hE = g.alturaDoNo(noE);
			acesso = Math.max(ACESSO_DE, (int) Math.ceil(Math.abs(hE - (h - 1)) / SUBIDA));
			if (acesso > ACESSO_ATE) {
				comRua = false;
				acesso = ACESSO_DE;
			}
		}
		int sF = e.sE() + acesso;
		int w = e.larguraDoLote();
		int t0 = -(w / 2);
		int t1 = w - 1 - w / 2;
		double estado = 0.3 + 0.6 * pv.dado(se, 0, C_ESTADO);
		int[] lote = e.retangulo(sF + 6, -3, t0, t1);
		Frente paraAVila = PlantaDoTerminal.frente(e.rumoParaAVila());
		if (PlantaDoTerminal.plano(g, lote, h)) {
			if (e.apeadeiro()) {
				// o apeadeiro: só o largo de calçada (a praça), mais curto
				int[] largo = e.retangulo(Math.max(sF + 6, -14), -3, t0, t1);
				this.predio(Tipo.PRACA, largo, 0, h, Estilo.CONCRETO, paraAVila, 1, se);
			} else {
				int andares = pv.dado(se, 0, C_ANDARES) < 0.3 ? 2 : 1;
				this.predio(Tipo.ESTACAO, lote, andares, h, estilo(pv.dado(se, 0, C_ESTILO)), paraAVila, estado, Povoados.mistura(se ^ 0xE57L));
			}
		}
		// as plataformas, do para-choque para fora, viradas para o trilho
		for (int sigma : e.plataformas()) {
			int[] r = e.retangulo(-2, e.comprimento(), sigma * 2, sigma * (1 + e.largura()));
			if (PlantaDoTerminal.plano(g, r, h)) {
				Frente paraOTrilho = PlantaDoTerminal.frente(Terminal.cardeal(-sigma * e.uz(), sigma * e.ux()));
				this.predio(Tipo.PLATAFORMA, r, 0, h, Estilo.CONCRETO, paraOTrilho, 0.3 + 0.6 * pv.dado(se, sigma + 2, C_ESTADO),
						Povoados.mistura(se ^ (0x9_1A7L + sigma)));
			}
		}
		if (this.predios.isEmpty()) {
			return;
		}
		// a rua: E (a ponta da cruz) até F, na frente do lote; e de F até G, no eixo do trilho, se a porta deslizou
		if (comRua) {
			long sn = Povoados.mistura(se ^ 0x2A_E5L);
			int[] f = e.bloco(sF, e.tE());
			Povoado noF = new Povoado(Povoados.Tipo.CRUZAMENTO, f[0], f[1], 0, Povoados.mistura(sn ^ 1));
			g.fixarAltura(noF, h - 1);
			this.ruas.add(Povoados.rua(noE, noF));
			if (e.tE() < t0 + 3 || e.tE() > t1 - 3) {
				int[] gg = e.bloco(sF, 0);
				Povoado noG = new Povoado(Povoados.Tipo.CRUZAMENTO, gg[0], gg[1], 0, Povoados.mistura(sn ^ 2));
				g.fixarAltura(noG, h - 1);
				this.ruas.add(Povoados.rua(noF, noG));
			}
		}
		this.explosao(e, pv, se, h);
	}

	// ====================================================================================== a parada
	private void parada(Estacao e, Povoados pv, Greide g, PerfilDoTrilho perfil, Povoado noE) {
		if (noE == null) {
			return;
		}
		PerfilDoTrilho.Perfil p = perfil.perfil(e.trilho());
		double hp = p.parada(e.estacao());
		if (Double.isNaN(hp)) {
			return;
		}
		double meia = e.comprimento() / 2.0;
		for (double s = e.estacao() - meia; s <= e.estacao() + meia; s += 8) {
			if (p.obra(s) != PerfilDoTrilho.Obra.LEITO) {
				return;
			}
		}
		int h = (int) Math.round(hp);
		long se = Povoados.mistura(e.semente() ^ SAL_PLANTA);
		int wp = e.largura();
		int sFrente = -(1 + wp) - e.fundoDoLote();
		int sF = sFrente - 6;
		// a rua de acesso: os nós de E a F a cada no máximo ENTRE_NOS, a altura do chão combinada (E e F presos)
		int n = Math.max(1, (int) Math.ceil((sF - e.sE()) / (double) ENTRE_NOS));
		double[] alturas = new double[n + 1];
		int[] ss = new int[n + 1];
		for (int i = 0; i <= n; i++) {
			ss[i] = e.sE() + (int) Math.round((sF - e.sE()) * (double) i / n);
			int[] b = e.bloco(ss[i], 0);
			alturas[i] = i == 0 ? g.alturaDoNo(noE) : i == n ? h - 1 : g.chaoEm(b[0], b[1]);
		}
		for (int volta = 0; volta < 60; volta++) {
			for (int i = 1; i < n; i++) {
				double lo = Math.max(alturas[i - 1] - SUBIDA * (ss[i] - ss[i - 1]), alturas[i + 1] - SUBIDA * (ss[i + 1] - ss[i]));
				double hi = Math.min(alturas[i - 1] + SUBIDA * (ss[i] - ss[i - 1]), alturas[i + 1] + SUBIDA * (ss[i + 1] - ss[i]));
				alturas[i] = lo <= hi ? Math.max(lo, Math.min(hi, alturas[i])) : (lo + hi) / 2;
			}
		}
		for (int i = 1; i <= n; i++) {
			if (Math.abs(alturas[i] - alturas[i - 1]) > SUBIDA * (ss[i] - ss[i - 1]) + 1e-6) {
				return;
			}
		}
		// os lotes: a plataforma (virada para a linha) e a estação atrás dela (virada para a vila)
		int[] plataforma = e.retangulo(-(1 + wp), -2, -(e.comprimento() / 2), e.comprimento() - 1 - e.comprimento() / 2);
		int w = e.larguraDoLote();
		int[] lote = e.retangulo(sFrente, -(2 + wp), -(w / 2), w - 1 - w / 2);
		if (!PlantaDoTerminal.plano(g, plataforma, h) || !PlantaDoTerminal.plano(g, lote, h)) {
			return;
		}
		this.altura = h;
		this.predio(Tipo.PLATAFORMA, plataforma, 0, h, Estilo.CONCRETO, PlantaDoTerminal.frente(Terminal.cardeal(e.ux(), e.uz())),
				0.3 + 0.6 * pv.dado(se, 1, C_ESTADO), Povoados.mistura(se ^ 0x9_1A7L));
		this.predio(Tipo.ESTACAO, lote, pv.dado(se, 0, C_ANDARES) < 0.3 ? 2 : 1, h, estilo(pv.dado(se, 0, C_ESTILO)),
				PlantaDoTerminal.frente(e.rumoParaAVila()), 0.3 + 0.6 * pv.dado(se, 0, C_ESTADO), Povoados.mistura(se ^ 0xE57L));
		long sn = Povoados.mistura(se ^ 0x2A_E5L);
		Povoado antes = noE;
		for (int i = 1; i <= n; i++) {
			int[] b = e.bloco(ss[i], 0);
			Povoado no = new Povoado(Povoados.Tipo.CRUZAMENTO, b[0], b[1], 0, Povoados.mistura(sn ^ i));
			g.fixarAltura(no, alturas[i]);
			this.ruas.add(Povoados.rua(antes, no));
			antes = no;
		}
		this.explosao(e, pv, se, h);
	}

	/** Uma explosão pequena em 30% das estações (o prédio ferido). */
	private void explosao(Estacao e, Povoados pv, long se, int h) {
		if (pv.dado(se, 0, C_EXPLOSAO) >= 0.3) {
			return;
		}
		Predio p = this.predios.get(0);
		this.explosoes.add(new Explosao((p.x0() + p.x1()) / 2.0 + 0.5 + (pv.dado(se, 1, C_EXPLOSAO) - 0.5) * 8, h + 2 + pv.dado(se, 2, C_EXPLOSAO) * 4,
				(p.z0() + p.z1()) / 2.0 + 0.5 + (pv.dado(se, 3, C_EXPLOSAO) - 0.5) * 8, 4 + pv.dado(se, 4, C_EXPLOSAO) * 4));
	}
}
