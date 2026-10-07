package com.devilsden.ruinas.povoado;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.povoado.Ferrovias.Patio;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O TERMINAL DE CARGA da metrópole (M4A1b, nível 1: só geometria). Pedidos do dono (06/10/2026): "Galpões junto às
 * ferrovias, como destino final da mercadoria transportada pelos trens"; decisão D4 de 07/10/2026: "Coloque o pátio [dos
 * galpões] na borda das metrópoles, próximo ao trem, não ao longo da linha". O resto é proposta do agente, do estudo dos
 * pátios (patios.md §3, adaptado ao pátio único da rodada 2 do M4A1a), com os números medidos (PlantaDoTerminalTest).
 *
 * O SISTEMA DO PÁTIO (cardinal): 's' anda do para-choque P (raio + PORTA, s = 0) para fora, até a garganta G (s = PATIO);
 * 't' é o desvio de lado, positivo para o lado +1 do Povoados.posicao da via principal (que vai de G a P). A coluna (s, t)
 * é P + s·u + t·v, com u o rumo do pátio e v = (u.z, −u.x).
 *
 * Num LADO DE CARGA (σ = +1 ou −1), a partir do eixo do pátio:
 * - a VIA DE CARGA, mais uma via do pátio em escada (sai da última lateral do lado, ou da principal, ENTRE_AGULHAS depois
 *   do fim da corda dela, e corre a 4 blocos da anterior até a linha dos para-choques), em |t| = tVia, com o para-choque;
 * - o CAIS, a coluna |t| = tVia + 2 (a 1,5 do eixo dela: o vagão de meia largura até 1,5 não encosta), o fundo dos lotes;
 * - a FILA DE LOTES (os galpões e os pátios de carga) de |t| = tCais até tCais + fundura − 1, de s = −18 até no máximo sFim
 *   (o fim da reta da via de carga: todo galpão tem o cais no trilho);
 * - a RUA DE CARGA (Via.RUA) no eixo |t| = tRua = tCais + fundura + 5, de K (s = −24) até o fim da fila (L).
 * Na frente dos para-choques, a TESTA (s de −18 a −2, de um lado do pátio ao outro) e a rua J→K em s = −24, que cruza a
 * frente do pátio; o ACESSO da cidade (E→J) vem da ponta da avenida da cruz (E, em s = −PORTA, no eixo) até J (s = −24).
 *
 * QUEM TEM TERMINAL: só o pátio cardinal (os prédios só giram de 90 em 90 graus: ao lado de um pátio diagonal a fila viraria
 * escada; medido em 07/10/2026, 19,9% dos pátios são diagonais e ficam sem galpão, decisão para o dono). A COTA de galpões
 * vem do PORTE da metrópole (pequeno 1 a 2, médio 3 a 5, grande 6 a 9; patios.md §3.6) e decide quantos lados abrir (cada
 * lado leva uns (sFim + 18)/62 galpões); o primeiro lado pelo dado. O lado só abre se a faixa dele, com a rua, ficar longe das
 * rodovias, das vilas, das outras metrópoles, dos vulcões e do proibido.
 *
 * Nada aqui lê o chão (o nível 2, PlantaDoTerminal, mede os lotes) nem as linhas: o lado de carga sai do pátio PLANEJADO
 * (Ferrovias.plano), e as RESERVAS (os retângulos do mundo que o terminal pode ocupar) também. Assim as reservas DO TERMINAL
 * (Ferrovias.reservasDosTerminais) saem sem disparar a rota das linhas (sem ciclo: nível 1 → plantas → carros); as das
 * estações (na Ferrovias.reservasPerto, junto com estas) pedem o ramal e as linhas perto.
 *
 * OS SORTEIOS: a semente da metrópole com o SAL_TERMINAL, nos canais 1150 a 1159 (a faixa 1150-1199 do M4A1b; o nível 2 usa
 * 1160 a 1179, as estações 1180 a 1199). A tabela CANAIS e o teste conferem os pares.
 */
public final class Terminais {
	/** Do para-choque (s = 0) para trás: a testa vai de s = TESTA_DE a s = TESTA_ATE; J e K ficam em s = RUA_DA_TESTA. */
	public static final int TESTA_DE = -18;
	public static final int TESTA_ATE = -2;
	public static final int RUA_DA_TESTA = -24;
	/** A primeira agulha da via principal (a contar da garganta): a reta livre dela começa aqui. */
	public static final int AGULHA_DA_PRINCIPAL = Ferrovias.PRIMEIRA_AGULHA;
	/** O cais fica a esta distância (colunas) do eixo da via de carga; a rua de carga, a RECUO_DA_RUA do fim do lote. */
	public static final int CAIS = 2;
	public static final int RECUO_DA_RUA = 6;
	/** A fundura dos lotes da fila: de FUNDURA_DE a FUNDURA_DE + 2·(FUNDURA_PASSOS − 1), de 2 em 2. */
	static final int FUNDURA_DE = 24;
	static final int FUNDURA_PASSOS = 5;
	/** O comprimento médio de um galpão com o pátio de carga dele (a estimativa de quantos cabem num lado). */
	static final double POR_GALPAO = 62;
	/** A faixa de um lado fica a mais disto das rodovias (a borda da rodovia mais o talude dela, 4,5 + 8, e um pouco). */
	static final double LONGE_DA_RODOVIA = 14;
	/** E das vilas (raio + isto) e das outras metrópoles (raio + isto). */
	static final double LONGE_DA_VILA = 24;
	static final double LONGE_DA_METROPOLE = 40;

	static final long SAL_TERMINAL = 0x7E2A_1CA2_0B15L;
	static final long C_PORTE = 1150;
	static final long C_LADO = 1151;
	static final long C_FUNDURA = 1152;
	/** Os pares (sal, canal) do nível 1 do terminal (FerroviasTest confere que não se repetem, também contra a Ferrovias). */
	public static final long[][] CANAIS = {{SAL_TERMINAL, C_PORTE}, {SAL_TERMINAL, C_LADO}, {SAL_TERMINAL, C_FUNDURA}};

	private Terminais() {
	}

	/** Um retângulo do mundo (blocos, inclusivos) que o terminal ou a estação pode ocupar: nada mais nasce nele. */
	public record Reserva(int x0, int z0, int x1, int z1, long dono) {
		/** O retângulo [ax0, ax1] × [az0, az1], alargado de 'folga', encosta nesta reserva? */
		public boolean encosta(int ax0, int az0, int ax1, int az1, double folga) {
			return this.x1 + folga >= ax0 && this.x0 - folga <= ax1 && this.z1 + folga >= az0 && this.z0 - folga <= az1;
		}

		/** A distância do ponto (x, z) ao retângulo (0 dentro). */
		public double distancia(double x, double z) {
			double dx = Math.max(0, Math.max(this.x0 - x, x - (this.x1 + 1)));
			double dz = Math.max(0, Math.max(this.z0 - z, z - (this.z1 + 1)));
			return Math.hypot(dx, dz);
		}
	}

	/**
	 * Um LADO DE CARGA: o lado (σ, +1 ou −1), a via de carga (null no esboço do nível 1, antes do pátio), o |t| do eixo dela,
	 * do cais e do eixo da rua de carga, a fundura dos lotes e o fim da reta da via de carga (sFim, o maior s de um lote).
	 */
	public record Lado(int sigma, Trilho carga, int tVia, int tCais, int fundura, int tRua, int sFim) {
		/** O t com sinal de um afastamento |t| deste lado. */
		public int t(int afastamento) {
			return this.sigma * afastamento;
		}
	}

	/**
	 * O TERMINAL de uma metrópole: o pátio (o planejado: o corpo e as vias são os mesmos do pátio final), o sistema (P e u),
	 * a altura H (o topo do lastro do pátio), a cota de galpões, os lados de carga, a testa (t de 'testaDe' a 'testaAte') e as
	 * reservas no mundo.
	 */
	public record Terminal(Povoado metropole, Patio patio, int px, int pz, int ux, int uz, int altura, int cota, List<Lado> lados, int testaDe,
			int testaAte, List<Reserva> reservas) {
		public long semente() {
			return Povoados.mistura(this.metropole.semente() ^ SAL_TERMINAL);
		}

		/** A coluna (s, t) no mundo: {x, z}. */
		public int[] bloco(int s, int t) {
			return new int[] {this.px + s * this.ux + t * this.uz, this.pz + s * this.uz - t * this.ux};
		}

		/** O retângulo do mundo {x0, z0, x1, z1} de s em [s0, s1] e t em [t0, t1] (em qualquer ordem). */
		public int[] retangulo(int s0, int s1, int t0, int t1) {
			int[] a = this.bloco(s0, t0);
			int[] b = this.bloco(s1, t1);
			return new int[] {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1])};
		}

		/** O (s, t) do bloco (x, z) do mundo. */
		public int[] local(int x, int z) {
			int dx = x - this.px;
			int dz = z - this.pz;
			return new int[] {dx * this.ux + dz * this.uz, dx * this.uz - dz * this.ux};
		}

		/** A ponta da avenida da cruz da cidade (E), no eixo do pátio, em s = −PORTA (o raio). */
		public int[] pontaDaCruz() {
			return this.bloco(-Ferrovias.PORTA, 0);
		}

		/** O rumo (0 a 3: norte, leste, sul, oeste) do vetor (dx, dz) cardinal. */
		public static int cardeal(int dx, int dz) {
			return dz < 0 ? 0 : dx > 0 ? 1 : dz > 0 ? 2 : 3;
		}

		/** O rumo (0 a 3) para onde aponta o lado σ (o +t·σ do mundo). */
		public int rumoDoLado(int sigma) {
			return cardeal(sigma * this.uz, -sigma * this.ux);
		}

		/** O rumo (0 a 3) de u (de P para fora) e o de −u (para a cidade). */
		public int rumoParaFora() {
			return cardeal(this.ux, this.uz);
		}
	}

	// ======================================================================================== a geometria
	/** A semente do terminal de m (o sal próprio: nunca a semente crua da metrópole). */
	static long semente(Povoado m) {
		return Povoados.mistura(m.semente() ^ SAL_TERMINAL);
	}

	/**
	 * A COTA de galpões da metrópole, pelo porte (patios.md §3.6; proposta do agente): pequeno (20%) de 1 a 2, médio (50%) de
	 * 3 a 5, grande (30%) de 6 a 9.
	 */
	public static int cota(Povoados pv, Povoado m) {
		double u = pv.dado(semente(m), 0, C_PORTE);
		if (u < 0.2) {
			return 1 + (int) (u / 0.2 * 2);
		}
		if (u < 0.7) {
			return 3 + (int) ((u - 0.2) / 0.5 * 3);
		}
		return 6 + (int) ((u - 0.7) / 0.3 * 4);
	}

	/**
	 * O esboço de um lado (σ) do pátio de m no rumo k (cardinal), com 'vias' laterais, 'direita' delas no lado +1: sem a
	 * via de carga ainda. A via de carga é a lateral j = (as do lado): sai ENTRE_AGULHAS depois do fim da corda da última.
	 */
	static Lado esboco(Povoados pv, Povoado m, int vias, int direita, int sigma) {
		int quantas = sigma > 0 ? direita : vias - direita;
		int tVia = 4 * (quantas + 1);
		int ao = Ferrovias.PRIMEIRA_AGULHA + (sigma < 0 ? Ferrovias.ESQUERDA_DEPOIS : 0) + quantas * (16 + Ferrovias.ENTRE_AGULHAS);
		int sFim = Ferrovias.PATIO - ao - 16;
		int fundura = FUNDURA_DE + 2 * (int) (pv.dado(semente(m), sigma > 0 ? 1 : 2, C_FUNDURA) * FUNDURA_PASSOS);
		int tCais = tVia + CAIS;
		int tRua = tCais + fundura - 1 + RECUO_DA_RUA;
		return new Lado(sigma, null, tVia, tCais, fundura, tRua, sFim);
	}

	/**
	 * Os LADOS DE CARGA do pátio de m no rumo k (nível 1, só geometria): vazio no pátio diagonal; senão, na ordem (o primeiro
	 * pelo dado), cada lado cuja faixa está livre, até a capacidade estimada cobrir a cota.
	 */
	static int[] lados(Povoados pv, Povoado m, int k, int vias, int direita, List<Trecho> rodovias, List<Povoado> nos, List<double[]> vulcoes) {
		if ((k & 1) == 1) {
			return new int[0];
		}
		int cota = cota(pv, m);
		int primeiro = pv.dado(semente(m), 0, C_LADO) < 0.5 ? 1 : -1;
		int[] p = Ferrovias.porta(m, k, m.raio() + Ferrovias.PORTA);
		int[] u = Roteador.RUMO[k];
		List<Integer> saida = new ArrayList<>();
		double capacidade = 0;
		for (int sigma : new int[] {primeiro, -primeiro}) {
			if (capacidade >= cota) {
				break;
			}
			Lado l = esboco(pv, m, vias, direita, sigma);
			if (!livre(pv, m, p, u, l, rodovias, nos, vulcoes)) {
				continue;
			}
			saida.add(sigma);
			capacidade += (l.sFim() - TESTA_DE) / POR_GALPAO;
		}
		return saida.stream().mapToInt(Integer::intValue).toArray();
	}

	/** O retângulo do mundo {x0, z0, x1, z1} de s em [s0, s1] e t em [t0, t1], no sistema de P e u. */
	static int[] retangulo(int[] p, int[] u, int s0, int s1, int t0, int t1) {
		int ax = p[0] + s0 * u[0] + t0 * u[1];
		int az = p[1] + s0 * u[1] - t0 * u[0];
		int bx = p[0] + s1 * u[0] + t1 * u[1];
		int bz = p[1] + s1 * u[1] - t1 * u[0];
		return new int[] {Math.min(ax, bx), Math.min(az, bz), Math.max(ax, bx), Math.max(az, bz)};
	}

	/** A faixa de um lado: da via de carga até depois da rua, de antes da rua da testa até depois do fim da fila. */
	static int[] faixa(int[] p, int[] u, Lado l) {
		return retangulo(p, u, RUA_DA_TESTA - 6, l.sFim() + 2, l.t(l.tVia() - 1), l.t(l.tRua() + 5));
	}

	/** A faixa do lado fica longe das rodovias, das vilas, das outras metrópoles, dos vulcões e do proibido? */
	private static boolean livre(Povoados pv, Povoado m, int[] p, int[] u, Lado l, List<Trecho> rodovias, List<Povoado> nos,
			List<double[]> vulcoes) {
		int[] r = faixa(p, u, l);
		Reserva faixa = new Reserva(r[0], r[1], r[2], r[3], 0);
		for (Trecho t : rodovias) {
			for (int i = 0; i < t.xs().length; i++) {
				if (faixa.distancia(t.xs()[i], t.zs()[i]) < LONGE_DA_RODOVIA) {
					return false;
				}
			}
		}
		for (Povoado no : nos) {
			if (no.equals(m)) {
				continue;
			}
			double folga = no.tipo() == Tipo.VILA ? LONGE_DA_VILA : LONGE_DA_METROPOLE;
			if (faixa.distancia(no.x() + 0.5, no.z() + 0.5) < no.raio() + folga) {
				return false;
			}
		}
		for (double[] v : vulcoes) {
			if (faixa.distancia(v[0], v[1]) < Ferrovias.FOLGA_VULCAO) {
				return false;
			}
		}
		for (int x = r[0]; x <= r[2] + 7; x += 8) {
			for (int z = r[1]; z <= r[3] + 7; z += 8) {
				if (pv.proibido(Math.min(x, r[2]), Math.min(z, r[3]))) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * O TERMINAL do pátio (planejado), ou null (pátio diagonal, ou sem via de carga). Os lados saem das vias de carga do
	 * pátio (Patio.cargas), na ordem em que foram abertos.
	 */
	static Terminal de(Povoados pv, Patio pt) {
		if (pt == null || pt.cargas().isEmpty() || (pt.rumo() & 1) == 1) {
			return null;
		}
		Povoado m = pt.metropole();
		int k = pt.rumo();
		int[] p = Ferrovias.porta(m, k, m.raio() + Ferrovias.PORTA);
		int[] u = Roteador.RUMO[k];
		int vias = pt.vias().size();
		int direita = 0;
		for (Trilho v : pt.vias()) {
			direita += ladoDe(p, u, v) > 0 ? 1 : 0;
		}
		List<Lado> lados = new ArrayList<>();
		for (Trilho c : pt.cargas()) {
			int sigma = ladoDe(p, u, c);
			Lado e = esboco(pv, m, vias, direita, sigma);
			lados.add(new Lado(sigma, c, e.tVia(), e.tCais(), e.fundura(), e.tRua(), e.sFim()));
		}
		// a testa: de um lado do pátio ao outro, na frente dos para-choques (até a berma da via mais de fora de cada lado)
		int mais = 4 * direita + 3;
		int menos = -(4 * (vias - direita) + 3);
		for (Lado l : lados) {
			if (l.sigma() > 0) {
				mais = l.tVia() + 1;
			} else {
				menos = -(l.tVia() + 1);
			}
		}
		List<Reserva> reservas = new ArrayList<>();
		long dono = semente(m);
		for (Lado l : lados) {
			int[] r = faixa(p, u, l);
			reservas.add(new Reserva(r[0], r[1], r[2], r[3], dono));
		}
		// a frente do pátio (a testa e a rua J→K) e o acesso da cidade (E→J), no eixo
		int[] frente = retangulo(p, u, RUA_DA_TESTA - 6, -1, menos, mais);
		reservas.add(new Reserva(frente[0], frente[1], frente[2], frente[3], dono));
		int[] acesso = retangulo(p, u, -Ferrovias.PORTA, RUA_DA_TESTA, -6, 6);
		reservas.add(new Reserva(acesso[0], acesso[1], acesso[2], acesso[3], dono));
		return new Terminal(m, pt, p[0], p[1], u[0], u[1], (int) Math.round(pt.H()), cota(pv, m), List.copyOf(lados), menos, mais,
				List.copyOf(reservas));
	}

	/** O lado (+1 ou −1) em que a via termina: o sinal do t da última coluna dela. */
	private static int ladoDe(int[] p, int[] u, Trilho via) {
		Desenho.Perna fim = via.pernas().get(via.pernas().size() - 1);
		int dx = fim.x1() - p[0];
		int dz = fim.z1() - p[1];
		return dx * u[1] - dz * u[0] > 0 ? 1 : -1;
	}
}
