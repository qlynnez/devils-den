package com.devilsden.ruinas.energia;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS LINHAS DE ALTA TENSÃO (a atualização de variação, a frente 1E, 17/10/2026; o plano da variação §5.4 D, a simplificação da §1.1: a linha
 * acompanha a rodovia; o padrão da pergunta 9), pela conta pura: na rodovia entre duas cidades com subestação (SubestacoesDasCidades.tem),
 * com a chance de 0,8 se uma ponta é metrópole e 0,5 entre vilas, de UM lado só, a 44 a 70 do eixo (mais longe que o fundo das subestações
 * das pontas), terminando na subestação da franja (a linha nunca atravessa a cidade: [[a-ligacao-termina-na-primeira-rua]]) ou, se a
 * subestação da cidade fica noutra rodovia, numa torre de ancoragem na beira da cidade. As TORRES a cada 180 a 260, deslizando ±8, 16 ou 24
 * ao longo da rodovia para fugir do que houver (SubestacoesDasCidades.livre: o pé a mais de 24 do eixo das rodovias, longe das cidades, dos
 * prédios, dos sítios, dos bloqueios, das pistas, das quedas, dos aeroportos e dos vulcões); sem lugar, a torre não nasce, e um vão de mais de
 * VAO_MAXIMO parte a linha. Os estados da torre: inteira 85%, sem um braço 8%, partida 4% (o alto caído ao lado, os cabos no chão), só as
 * pernas 3% (o furto); os vãos: os condutores e o para-raios 85%, sem cabo 10%, um condutor partido pendurado 5%.
 * <p>
 * Os sorteios: a semente do trecho com SAL_LINHA, nos canais 1980 a 1999 (reservados no plano §9.4; CANAIS).
 */
public final class LinhasDeTransmissao {
	/** O sal das contas das linhas de alta tensão (plano §9.4); os canais 1980 a 1999. */
	public static final long SAL_LINHA = 0x11A4_DE7A_A5A0_1980L;

	/** A chance da linha: uma ponta metrópole, ou as duas vilas (⚑ proposta do agente: o plano §5.4 D). */
	static final double CHANCE_COM_METROPOLE = 0.8;
	static final double CHANCE_ENTRE_VILAS = 0.5;
	/** O afastamento da linha (do eixo da rodovia): de AFASTAMENTO a AFASTAMENTO + AFASTAMENTO_MAIS. */
	static final double AFASTAMENTO = 44;
	static final double AFASTAMENTO_MAIS = 26;
	/** O vão entre as torres: de VAO a VAO + VAO_MAIS; um vão maior que VAO_MAXIMO (uma torre que não coube) parte a linha. */
	static final double VAO = 180;
	static final double VAO_MAIS = 80;
	static final double VAO_MAXIMO = 520;
	/** Os deslizes de cada torre ao longo da rodovia, na ordem. */
	static final int[] DESLIZES = {0, 8, -8, 16, -16, 24, -24};
	/** A torre de ancoragem da ponta sem subestação fica a isto da borda da cidade. */
	static final double ANCORAGEM = 70;
	/** A altura da torre: de ALTURA a ALTURA + ALTURA_MAIS (a do lote da indústria). */
	static final int ALTURA = 28;
	static final int ALTURA_MAIS = 9;
	/** A grossura do condutor e do para-raios. */
	static final float GROSSURA = 0.1F;
	static final float GROSSURA_DO_PARA_RAIOS = 0.065F;

	static final long C_TEM = 1980;
	static final long C_LADO = 1981;
	static final long C_AFASTAMENTO = 1982;
	static final long C_VAO = 1983;
	static final long C_ALTURA = 1984;
	static final long C_ESTADO = 1985;
	static final long C_CABOS = 1986;
	static final long C_PARTIDO = 1987;
	static final long C_FLECHA = 1988;
	/** Os canais (o LinhasTest confere: nenhum se repete, todos na faixa 1980 a 1999). */
	public static final long[] CANAIS = {C_TEM, C_LADO, C_AFASTAMENTO, C_VAO, C_ALTURA, C_ESTADO, C_CABOS, C_PARTIDO, C_FLECHA};

	/** Como ficou a torre. */
	public enum EstadoDaTorre { INTEIRA, SEM_BRACO, PARTIDA, SO_AS_PERNAS }

	/** Como ficou o vão entre duas torres de pé. */
	public enum Vao { CABOS, SEM_CABO, PARTIDO }

	/**
	 * Uma torre: o meio (x, z), o chão dela (y0, o chão cru no meio), a altura, a estação e o índice na linha, o estado, o giro dos braços
	 * (TorresDaLinha: 0 ao longo de x, 1 ao longo de z, 2 a diagonal (+x, +z) e 3 a outra) e se é a última de uma sequência (o cabo não segue
	 * para a próxima).
	 */
	public record Torre(int x, int z, int y0, int altura, double estacao, int indice, EstadoDaTorre estado, int giro, boolean fimDaSequencia) {
		/** De pé o bastante para segurar os cabos (a inteira e a sem um braço)? */
		public boolean dePe() {
			return this.estado == EstadoDaTorre.INTEIRA || this.estado == EstadoDaTorre.SEM_BRACO;
		}
	}

	/** Uma linha: a rodovia, o lado, o afastamento, as torres na ordem e as subestações das pontas (null: a ancoragem). */
	public record Linha(Trecho trecho, int lado, double afastamento, List<Torre> torres, SubestacoesDasCidades.Sitio deA, SubestacoesDasCidades.Sitio deB) {
	}

	private final SubestacoesDasCidades subestacoes;

	LinhasDeTransmissao(SubestacoesDasCidades subestacoes) {
		this.subestacoes = subestacoes;
	}

	public com.devilsden.ruinas.estrada.Rodovias rodovias() {
		return this.subestacoes.rodovias();
	}

	public SubestacoesDasCidades subestacoes() {
		return this.subestacoes;
	}

	private double dado(Trecho t, long i, long canal) {
		return this.subestacoes.rodovias().povoados().dado(Povoados.mistura(t.semente() ^ SAL_LINHA), i, canal);
	}

	/** A rodovia tem a linha? (as duas pontas com subestação sorteada, e o dado da linha) */
	public boolean temLinha(Trecho t) {
		if (t.rua() || t.ferrovia() || !this.subestacoes.tem(t.a()) || !this.subestacoes.tem(t.b())) {
			return false;
		}
		boolean metropole = t.a().tipo() == Povoados.Tipo.METROPOLE || t.b().tipo() == Povoados.Tipo.METROPOLE;
		return this.dado(t, 0, C_TEM) < (metropole ? CHANCE_COM_METROPOLE : CHANCE_ENTRE_VILAS);
	}

	/** O lado da linha (+1 ou −1, o da normal da rodovia). */
	public int lado(Trecho t) {
		return this.dado(t, 0, C_LADO) < 0.5 ? 1 : -1;
	}

	/** A linha da rodovia (null se ela não tem, ou se não sobrou espaço entre as pontas). */
	public Linha linha(Trecho t) {
		if (!this.temLinha(t)) {
			return null;
		}
		int lado = this.lado(t);
		SubestacoesDasCidades.Sitio a = this.subestacoes.sitio(t.a());
		SubestacoesDasCidades.Sitio b = this.subestacoes.sitio(t.b());
		SubestacoesDasCidades.Sitio deA = a != null && a.trecho().semente() == t.semente() && a.lado() == lado ? a : null;
		SubestacoesDasCidades.Sitio deB = b != null && b.trecho().semente() == t.semente() && b.lado() == lado ? b : null;
		int fundo = Math.max(deA != null ? deA.fundo() : 0, deB != null ? deB.fundo() : 0);
		double afastamento = Math.max(AFASTAMENTO + AFASTAMENTO_MAIS * this.dado(t, 0, C_AFASTAMENTO), 28 + fundo + 14);
		double s0 = deA != null ? deA.estacao() : t.a().raio() + ANCORAGEM;
		double s1 = deB != null ? deB.estacao() : t.comprimento() - t.b().raio() - ANCORAGEM;
		if (s1 - s0 < 2 * VAO) {
			return null;
		}
		List<double[]> estacoes = new ArrayList<>();
		double s = s0;
		for (int i = 0; s < s1 - 1e-6; i++) {
			estacoes.add(new double[] {s, i});
			double proximo = s + VAO + VAO_MAIS * this.dado(t, i, C_VAO);
			s = proximo > s1 - VAO * 0.6 ? s1 : proximo;
		}
		estacoes.add(new double[] {s1, estacoes.size()});
		List<Torre> torres = new ArrayList<>();
		for (double[] e : estacoes) {
			int i = (int) e[1];
			boolean ponta = i == 0 || i == estacoes.size() - 1;
			Torre torre = this.torre(t, lado, afastamento, e[0], i, ponta);
			if (torre == null) {
				continue;
			}
			if (!torres.isEmpty() && Math.abs(torre.estacao() - torres.get(torres.size() - 1).estacao()) > VAO_MAXIMO) {
				// a torre que faltou partiu a linha: a de antes fecha uma sequência
				Torre ultima = torres.remove(torres.size() - 1);
				torres.add(new Torre(ultima.x(), ultima.z(), ultima.y0(), ultima.altura(), ultima.estacao(), ultima.indice(), ultima.estado(), ultima.giro(), true));
			}
			torres.add(torre);
		}
		if (torres.size() < 2) {
			return null;
		}
		return new Linha(t, lado, afastamento, List.copyOf(torres), deA, deB);
	}

	/** A torre i da linha (null se nenhum deslize cabe). As pontas ficam sempre inteiras (a ancoragem). */
	private Torre torre(Trecho t, int lado, double afastamento, double s, int i, boolean ponta) {
		for (int deslize : DESLIZES) {
			double sd = s + deslize;
			if (sd < 1 || sd > t.comprimento() - 1) {
				continue;
			}
			double[] p = Povoados.pontoNaEstacao(t, sd);
			double[] dir = Povoados.direcaoNaEstacao(t, sd);
			int x = (int) Math.floor(p[0] - dir[1] * lado * afastamento);
			int z = (int) Math.floor(p[1] + dir[0] * lado * afastamento);
			int giro = TorresDaLinha.giro(-dir[1], dir[0]);
			int[] r = TorresDaLinha.retangulo(x, z, giro);
			if (!SubestacoesDasCidades.livre(this.subestacoes.rodovias(), r[0] - 3, r[1] - 3, r[2] + 3, r[3] + 3, t, 24) || this.outraSubestacao(t, r)) {
				continue;
			}
			int altura = ALTURA + (int) (ALTURA_MAIS * this.dado(t, i, C_ALTURA));
			double u = this.dado(t, i, C_ESTADO);
			EstadoDaTorre estado = ponta || u < 0.85 ? EstadoDaTorre.INTEIRA : u < 0.93 ? EstadoDaTorre.SEM_BRACO : u < 0.97 ? EstadoDaTorre.PARTIDA
					: EstadoDaTorre.SO_AS_PERNAS;
			int y0 = this.subestacoes.rodovias().greide().chaoEm(x, z);
			return new Torre(x, z, y0, altura, sd, i, estado, giro, false);
		}
		return null;
	}

	/** O pé da torre encosta na subestação de uma cidade que não é ponta da linha (a das pontas fica ao lado de propósito: a chegada)? */
	private boolean outraSubestacao(Trecho t, int[] r) {
		for (SubestacoesDasCidades.Sitio s : this.subestacoes.sitiosPerto(r[0], r[1], r[2], r[3], 4)) {
			if (s.cidade().semente() != t.a().semente() && s.cidade().semente() != t.b().semente()) {
				return true;
			}
			int[] c = s.retangulo();
			if (c[0] <= r[2] + 2 && c[2] >= r[0] - 2 && c[1] <= r[3] + 2 && c[3] >= r[1] - 2) {
				return true;
			}
		}
		return false;
	}

	/** O vão da torre i à próxima (as duas de pé). */
	public Vao vao(Trecho t, int i) {
		double u = this.dado(t, i, C_CABOS);
		return u < 0.85 ? Vao.CABOS : u < 0.95 ? Vao.SEM_CABO : Vao.PARTIDO;
	}

	/**
	 * Os CABOS que a torre 'k' da linha desenha (no mundo; o BE da ponta da torre os guarda relativos): os meios-vãos para as vizinhas de pé
	 * (os 4 condutores, das pontas dos braços, e o para-raios, do mastro), o vão inteiro até o chão para a vizinha partida ou só com as pernas,
	 * o vão inteiro até a chegada da subestação da ponta. A torre que não está de pé não desenha nada (as vizinhas desenham os cabos dela).
	 */
	public List<FichaDosFios.Fio> cabos(Linha l, int k) {
		List<FichaDosFios.Fio> fios = new ArrayList<>();
		Torre a = l.torres().get(k);
		if (!a.dePe()) {
			return fios;
		}
		List<double[]> deCa = TorresDaLinha.pontas(a);
		for (int sentido : new int[] {-1, 1}) {
			int j = k + sentido;
			boolean fimAqui = sentido > 0 ? a.fimDaSequencia() : j >= 0 && l.torres().get(j).fimDaSequencia();
			if (j < 0 || j >= l.torres().size()) {
				// a ponta da linha: o vão inteiro até a chegada da subestação (se há)
				SubestacoesDasCidades.Sitio sub = j < 0 ? l.deA() : l.deB();
				if (sub != null) {
					paraAChegada(l, a, deCa, sub.chegada(), fios);
				}
				continue;
			}
			if (fimAqui) {
				continue;
			}
			Torre b = l.torres().get(j);
			int menor = Math.min(a.indice(), b.indice());
			double vao = Math.hypot(b.x() - a.x(), b.z() - a.z());
			double flecha = vao * (0.03 + 0.012 * this.dado(l.trecho(), menor, C_FLECHA));
			if (b.dePe()) {
				Vao v = this.vao(l.trecho(), menor);
				if (v == Vao.SEM_CABO) {
					continue;
				}
				List<double[]> deLa = TorresDaLinha.pontas(b);
				int partido = v == Vao.PARTIDO ? 1 + (int) (this.dado(l.trecho(), menor, C_PARTIDO) * 4) : -1;
				int[] alto = TorresDaLinha.ponta(b);
				for (int c = 0; c < deCa.size(); c++) {
					double[] p = deCa.get(c);
					double[] q = deLa.get(c);
					if (p == null) {
						continue;
					}
					if (q == null || c == partido) {
						fios.add(pendurado(p, b, c == 0));
						continue;
					}
					fios.add(new FichaDosFios.Fio(p[0], p[1], p[2], q[0], q[1], q[2], flecha, 0, 0.5, 0, c == 0 ? GROSSURA_DO_PARA_RAIOS : GROSSURA, true, alto[0],
							alto[1], alto[2]));
				}
				continue;
			}
			// a vizinha caiu (a partida, a só com as pernas): os cabos daqui até o chão do pé dela
			int chao = this.subestacoes.rodovias().greide().chaoEm(b.x(), b.z());
			for (int c = 0; c < deCa.size(); c++) {
				double[] p = deCa.get(c);
				if (p == null) {
					continue;
				}
				double ex = p[0] + (b.x() + 0.5 - p[0]) * 0.55;
				double ez = p[2] + (b.z() + 0.5 - p[2]) * 0.55;
				double ey = this.subestacoes.rodovias().greide().chaoEm((int) Math.floor(ex), (int) Math.floor(ez)) + 1.05;
				fios.add(new FichaDosFios.Fio(p[0], p[1], p[2], ex, ey, ez, Math.hypot(ex - p[0], ez - p[2]) * 0.08, 0, 1, 0, c == 0 ? GROSSURA_DO_PARA_RAIOS
						: GROSSURA, false, 0, 0, 0));
				fios.add(new FichaDosFios.Fio(ex, ey, ez, b.x() + 0.5 + (c - 2) * 1.2, chao + 1.05, b.z() + 0.5, 0, 0, 1, 0, GROSSURA, false, 0, 0, 0));
			}
		}
		return fios;
	}

	/** O cabo partido pendurado da ponta p (para o lado da torre b). */
	private static FichaDosFios.Fio pendurado(double[] p, Torre b, boolean paraRaios) {
		double hx = b.x() + 0.5 - p[0];
		double hz = b.z() + 0.5 - p[2];
		double hl = Math.max(1e-6, Math.hypot(hx, hz));
		return new FichaDosFios.Fio(p[0], p[1], p[2], p[0] + hx / hl * 2.5, p[1] - 7, p[2] + hz / hl * 2.5, 0.4, 0, 1, 0, paraRaios ? GROSSURA_DO_PARA_RAIOS : GROSSURA,
				false, 0, 0, 0);
	}

	/** O vão da torre da ponta até a chegada da subestação (inteiro: a subestação não tem o BE dos cabos). */
	private static void paraAChegada(Linha l, Torre a, List<double[]> deCa, List<double[]> chegada, List<FichaDosFios.Fio> fios) {
		if (chegada.isEmpty()) {
			return;
		}
		boolean comMastro = chegada.size() >= 5;
		for (int c = 0; c < deCa.size(); c++) {
			double[] p = deCa.get(c);
			if (p == null) {
				continue;
			}
			double[] q;
			if (comMastro) {
				q = chegada.get(c);
				if (q == null) {
					continue;
				}
			} else {
				if (c == 0) {
					continue;
				}
				q = chegada.get((c - 1) % chegada.size());
			}
			double vao = Math.hypot(q[0] - p[0], q[2] - p[2]);
			fios.add(new FichaDosFios.Fio(p[0], p[1], p[2], q[0], q[1], q[2], vao * 0.03, 0, 1, 0, c == 0 ? GROSSURA_DO_PARA_RAIOS : GROSSURA, false, 0, 0, 0));
		}
	}

	/** O comprimento da linha (a soma dos vãos das sequências), em blocos. */
	public static double comprimento(Linha l) {
		double soma = 0;
		for (int i = 0; i + 1 < l.torres().size(); i++) {
			if (!l.torres().get(i).fimDaSequencia()) {
				soma += Math.abs(l.torres().get(i + 1).estacao() - l.torres().get(i).estacao());
			}
		}
		return soma;
	}

}
