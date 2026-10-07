package com.devilsden.ruinas.povoado;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Ferrovias.Guardados;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais.Reserva;

/**
 * AS ESTAÇÕES DE PASSAGEIROS (M4A1b, nível 1: só geometria). O pedido do dono (06/10/2026): "estações de passageiros na
 * superfície, raras, só nas cidades menores (nas megalópoles, o metrô faz esse papel)". Sem armazém na estação (a decisão D4
 * de 07/10/2026: os galpões ficam só no pátio da metrópole). Dois casos (patios.md §4, proposta do agente):
 *
 * - a ESTAÇÃO DE TESTA, no fim de cada ramal: o ramal chega reto e plano na porta cardeal da vila (raio + PORTA, os últimos
 *   PLATAFORMA blocos). O sistema: P é o para-choque (o fim do ramal), u o rumo de P para fora (da vila para longe), s anda
 *   de P para fora e t para o lado +1 (v = (u.z, −u.x)). A plataforma corre ao lado do trilho, de s = −1 a s = Lp, em
 *   |t| de 2 a 1 + largura; em 30%, outra do outro lado. Na frente do para-choque, o lote da ESTAÇÃO (s de −2 para trás, até
 *   a rua de acesso), ou o largo do APEADEIRO (20%: sem prédio). A rua de acesso continua a rua da cruz da vila (E, a ponta
 *   dela em s = −PORTA) até a frente do lote (o nível 2 decide o comprimento pela subida);
 * - a PARADA AO LADO da linha: quando uma perna reta e cardeal de uma linha cruza o prolongamento de um braço da cruz de uma
 *   vila "ao lado" (a linha a menos de raio + AO_LADO), a d − raio de 48 a 400 do centro, longe das pontas da perna, com 60%.
 *   O sistema: C é a coluna do eixo da linha no braço, u o rumo do braço (do centro para a linha), s anda de C para fora (a
 *   vila em s < 0) e t ao longo da linha. A plataforma em s de −(1 + largura) a −2, de t = −Lp/2 a Lp/2; o lote da estação
 *   atrás dela (o largo e o prédio, de frente para a vila) e a rua de acesso pelo braço. O trecho da linha fica plano na
 *   altura dela (a restrição do PerfilDoTrilho, depois das passagens de nível); se não couber, não há parada.
 *
 * As duas ficam fora da estação se a envelope encosta numa rodovia, noutro trilho, noutra vila ou metrópole: as RESERVAS
 * (os retângulos do mundo da envelope) entram nas da Ferrovias.reservasPerto. Nada aqui lê o chão nem o perfil (o nível 2,
 * PlantaDaEstacao, mede os lotes e a subida da rua e pede o perfil: o do ramal na testa, o da linha na parada): sem ciclo. Mas
 * a candidata pede o RAMAL da vila ou as linhas perto (a rota): quem está dentro da rota das linhas não lê estas reservas.
 *
 * OS SORTEIOS: a semente da vila com o SAL_ESTACAO, nos canais 1180 a 1199 (CANAIS).
 */
public final class Estacoes {
	public enum Tipo { TESTA, PARADA }

	/** A plataforma: de COMPRIMENTO_DE a COMPRIMENTO_DE + COMPRIMENTO_SORTEIO − 1 blocos; a largura de LARGURA_DE a LARGURA_DE + 3. */
	static final int COMPRIMENTO_DE = 40;
	static final int COMPRIMENTO_SORTEIO = 61;
	static final int LARGURA_DE = 4;
	/** A chance do apeadeiro (a estação de testa sem prédio) e da segunda plataforma. */
	static final double APEADEIRO = 0.2;
	static final double SEGUNDA_PLATAFORMA = 0.3;
	/** A parada: com esta chance, a d − raio de PARADA_DE a PARADA_ATE do centro, a LONGE_DA_PONTA ou mais das pontas da perna. */
	static final double CHANCE_PARADA = 0.6;
	static final int PARADA_DE = 48;
	static final int PARADA_ATE = 400;
	static final int LONGE_DA_PONTA = 150;
	/** A parada fica a pelo menos isto das pontas da linha (os pátios e as chaves). */
	static final int LONGE_DO_PATIO = 600;
	/** O trecho plano da linha passa disto de cada lado da plataforma. */
	public static final int PLANO_ALEM = 30;
	/** A envelope fica a mais disto das rodovias (a borda e o talude delas), dos outros trilhos e dos povoados (raio + isto). */
	static final double LONGE_DA_RODOVIA = 13;
	static final double LONGE_DE_TRILHO = 4;
	static final double LONGE_DE_POVOADO = 24;

	static final long SAL_ESTACAO = 0xE57A_C0E5_1180L;
	static final long C_APEADEIRO = 1180;
	static final long C_COMPRIMENTO = 1181;
	static final long C_LARGURA = 1182;
	static final long C_LADO = 1183;
	static final long C_SEGUNDA = 1184;
	static final long C_PREDIO = 1185;
	static final long C_PARADA = 1186;
	static final long C_BRACO = 1187;
	/** Os pares (sal, canal) das estações (os canais 1180 a 1199). */
	public static final long[][] CANAIS = {{SAL_ESTACAO, C_APEADEIRO}, {SAL_ESTACAO, C_COMPRIMENTO}, {SAL_ESTACAO, C_LARGURA},
			{SAL_ESTACAO, C_LADO}, {SAL_ESTACAO, C_SEGUNDA}, {SAL_ESTACAO, C_PREDIO}, {SAL_ESTACAO, C_PARADA}, {SAL_ESTACAO, C_BRACO}};

	/**
	 * Uma ESTAÇÃO (nível 1): a vila, o tipo, o trilho (o ramal, ou a linha da parada), a estação no trilho (o para-choque do
	 * ramal, ou o ponto C na linha), o sistema (P, u), as plataformas (o lado: +1 ou −1 em t na testa; na parada sempre do lado
	 * da vila, s < 0), o comprimento e a largura delas, o lote do prédio (largura w ao longo de t na testa e da linha na parada,
	 * e o fundo máximo), se é apeadeiro, a ponta da cruz (E: s e t), e as reservas.
	 */
	public record Estacao(Povoado vila, Tipo tipo, Trilho trilho, double estacao, int px, int pz, int ux, int uz, List<Integer> plataformas,
			int comprimento, int largura, int larguraDoLote, int fundoDoLote, boolean apeadeiro, int sE, int tE, List<Reserva> reservas) {
		public long semente() {
			return Povoados.mistura(this.vila.semente() ^ SAL_ESTACAO);
		}

		/** A coluna (s, t) no mundo: {x, z}. */
		public int[] bloco(int s, int t) {
			return new int[] {this.px + s * this.ux + t * this.uz, this.pz + s * this.uz - t * this.ux};
		}

		/** O retângulo do mundo {x0, z0, x1, z1} de s em [s0, s1] e t em [t0, t1]. */
		public int[] retangulo(int s0, int s1, int t0, int t1) {
			int[] a = this.bloco(s0, t0);
			int[] b = this.bloco(s1, t1);
			return new int[] {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1])};
		}

		/** O (s, t) do bloco (x, z). */
		public int[] local(int x, int z) {
			int dx = x - this.px;
			int dz = z - this.pz;
			return new int[] {dx * this.ux + dz * this.uz, dx * this.uz - dz * this.ux};
		}

		/** O rumo (0 a 3: norte, leste, sul, oeste) de −u (para a vila). */
		public int rumoParaAVila() {
			return Terminais.Terminal.cardeal(-this.ux, -this.uz);
		}
	}

	private final Ferrovias ferrovias;
	private final Guardados<Long, Optional<Estacao>> porVila = new Guardados<>(4096);
	private final Guardados<Long, List<Estacao>> porLinha = new Guardados<>(1024);

	Estacoes(Ferrovias ferrovias) {
		this.ferrovias = ferrovias;
	}

	/** A semente da estação da vila (o sal próprio). */
	static long semente(Povoado vila) {
		return Povoados.mistura(vila.semente() ^ SAL_ESTACAO);
	}

	/** A estação CANDIDATA da vila (a de testa, se ela tem ramal; senão a parada candidata), ou null. Não lê o perfil. */
	public Estacao candidata(Povoado vila) {
		if (vila.tipo() != Povoados.Tipo.VILA) {
			return null;
		}
		Optional<Estacao> guardada = this.porVila.get(vila.semente());
		if (guardada != null) {
			return guardada.orElse(null);
		}
		Trilho ramal = this.ferrovias.ramal(vila);
		Estacao e = ramal != null ? this.testa(vila, ramal) : this.parada(vila);
		return this.porVila.guardar(vila.semente(), Optional.ofNullable(e)).orElse(null);
	}

	/** As estações candidatas cujas reservas chegam a até 'folga' do retângulo, pela semente da vila. */
	public List<Estacao> candidatasPerto(int x0, int z0, int x1, int z1, double folga) {
		double alcance = 150 + PARADA_ATE + COMPRIMENTO_DE + COMPRIMENTO_SORTEIO + folga;
		int cv = Povoados.CELULA_VILA;
		List<Estacao> saida = new ArrayList<>();
		for (int cx = (int) Math.floor((x0 - alcance) / cv); cx <= (int) Math.floor((x1 + alcance) / cv); cx++) {
			for (int cz = (int) Math.floor((z0 - alcance) / cv); cz <= (int) Math.floor((z1 + alcance) / cv); cz++) {
				Povoado v = this.ferrovias.povoados().noDaCelula(cx, cz);
				if (v == null || v.tipo() != Povoados.Tipo.VILA) {
					continue;
				}
				double dx = Math.max(0, Math.max(x0 - v.x(), v.x() - x1));
				double dz = Math.max(0, Math.max(z0 - v.z(), v.z() - z1));
				if (Math.hypot(dx, dz) > alcance) {
					continue;
				}
				Estacao e = this.candidata(v);
				if (e == null) {
					continue;
				}
				for (Reserva r : e.reservas()) {
					if (r.encosta(x0, z0, x1, z1, folga)) {
						saida.add(e);
						break;
					}
				}
			}
		}
		saida.sort(Comparator.comparingLong(e -> e.vila().semente()));
		return saida;
	}

	/**
	 * As paradas candidatas na linha (as restrições do perfil dela: o trecho plano de cada uma), pela estação C. O
	 * PerfilDoTrilho as lê depois das passagens de nível; a que não couber fica sem parada.
	 */
	public List<Estacao> paradasDaLinha(Trilho linha) {
		if (linha.papel() != Papel.LINHA) {
			return List.of();
		}
		List<Estacao> guardada = this.porLinha.get(linha.semente());
		if (guardada != null) {
			return guardada;
		}
		Trecho t = linha.trecho();
		double folga = 520 + PARADA_ATE;
		double x0 = Double.MAX_VALUE;
		double z0 = Double.MAX_VALUE;
		double x1 = -Double.MAX_VALUE;
		double z1 = -Double.MAX_VALUE;
		for (int i = 0; i < t.xs().length; i++) {
			x0 = Math.min(x0, t.xs()[i]);
			z0 = Math.min(z0, t.zs()[i]);
			x1 = Math.max(x1, t.xs()[i]);
			z1 = Math.max(z1, t.zs()[i]);
		}
		List<Estacao> saida = new ArrayList<>();
		int cv = Povoados.CELULA_VILA;
		for (int cx = (int) Math.floor((x0 - folga) / cv); cx <= (int) Math.floor((x1 + folga) / cv); cx++) {
			for (int cz = (int) Math.floor((z0 - folga) / cv); cz <= (int) Math.floor((z1 + folga) / cv); cz++) {
				Povoado v = this.ferrovias.povoados().noDaCelula(cx, cz);
				// só a vila "ao lado" pode ter parada (e ela nunca tem ramal: a linha passa a menos de raio + 400 e o ramal pede raio
				// + 700): sem este filtro, o perfil da linha pediria a rota do ramal de cada vila da caixa dela
				if (v == null || v.tipo() != Povoados.Tipo.VILA || this.ferrovias.aoLado(v) == null) {
					continue;
				}
				Estacao e = this.candidata(v);
				if (e != null && e.tipo() == Tipo.PARADA && e.trilho().semente() == linha.semente()) {
					saida.add(e);
				}
			}
		}
		saida.sort(Comparator.comparingDouble(Estacao::estacao));
		return this.porLinha.guardar(linha.semente(), List.copyOf(saida));
	}

	// ============================================================================ a estação de testa
	private Estacao testa(Povoado v, Trilho ramal) {
		Povoados pv = this.ferrovias.povoados();
		long se = semente(v);
		Perna ultima = ramal.pernas().get(ramal.pernas().size() - 1);
		if (!ultima.octilinear() || (ultima.rumo() / 4 & 1) == 1) {
			return null;
		}
		int c = (ultima.rumo() / 4 + 4) & 7;
		int[] u = Roteador.RUMO[c];
		int px = ultima.x1();
		int pz = ultima.z1();
		int comprimento = COMPRIMENTO_DE + (int) (pv.dado(se, 0, C_COMPRIMENTO) * COMPRIMENTO_SORTEIO);
		int largura = LARGURA_DE + (int) (pv.dado(se, 0, C_LARGURA) * 4);
		int lado = pv.dado(se, 0, C_LADO) < 0.5 ? 1 : -1;
		List<Integer> plataformas = new ArrayList<>(List.of(lado));
		if (pv.dado(se, 0, C_SEGUNDA) < SEGUNDA_PLATAFORMA) {
			plataformas.add(-lado);
		}
		boolean apeadeiro = pv.dado(se, 0, C_APEADEIRO) < APEADEIRO;
		int w = 20 + (int) (pv.dado(se, 1, C_PREDIO) * 11);
		// a ponta da cruz (E) e o desvio da porta (a rota pode ter deslizado a porta até 32 de lado)
		int dx = v.x() - px;
		int dz = v.z() - pz;
		int tCentro = dx * u[1] - dz * u[0];
		int sE = -Ferrovias.PORTA;
		int fundo = Ferrovias.PORTA - 2 - 12 - 4;
		Estacao esboco = new Estacao(v, Tipo.TESTA, ramal, ramal.trecho().comprimento(), px, pz, u[0], u[1], List.copyOf(plataformas), comprimento,
				largura, w, fundo, apeadeiro, sE, tCentro, List.of());
		List<Reserva> reservas = new ArrayList<>();
		long dono = se;
		int tMenos = Math.min(Math.min(-(w / 2) - 1, tCentro - 6), plataformas.contains(-1) ? -(2 + largura) : -2);
		int tMais = Math.max(Math.max(w - 1 - w / 2 + 1, tCentro + 6), plataformas.contains(1) ? 2 + largura : 2);
		int[] frente = esboco.retangulo(sE, -2, tMenos, tMais);
		reservas.add(new Reserva(frente[0], frente[1], frente[2], frente[3], dono));
		for (int sigma : plataformas) {
			int[] r = esboco.retangulo(-2, comprimento + 1, sigma * 2, sigma * (2 + largura));
			reservas.add(new Reserva(r[0], r[1], r[2], r[3], dono));
		}
		if (!this.livre(v, ramal, reservas)) {
			return null;
		}
		return new Estacao(v, Tipo.TESTA, ramal, ramal.trecho().comprimento(), px, pz, u[0], u[1], List.copyOf(plataformas), comprimento, largura, w,
				fundo, apeadeiro, sE, tCentro, List.copyOf(reservas));
	}

	// =============================================================================== a parada ao lado
	private Estacao parada(Povoado v) {
		Povoados pv = this.ferrovias.povoados();
		long se = semente(v);
		if (pv.dado(se, 0, C_PARADA) >= CHANCE_PARADA || this.ferrovias.aoLado(v) == null) {
			return null;
		}
		int alcance = v.raio() + PARADA_ATE + 1;
		List<Trilho> linhas = this.ferrovias.linhasPerto(v.x() - alcance, v.z() - alcance, v.x() + alcance, v.z() + alcance, 0);
		// os quatro braços da cruz, a partir de um sorteado
		int primeiro = (int) (pv.dado(se, 0, C_BRACO) * 4);
		for (int b = 0; b < 4; b++) {
			int a = 2 * ((primeiro + b) & 3);
			int[] u = Roteador.RUMO[a];
			for (Trilho l : linhas) {
				Estacao e = this.naLinha(v, se, l, u);
				if (e != null) {
					return e;
				}
			}
		}
		return null;
	}

	/** A parada no braço u da cruz de v, na linha l (a primeira perna reta, cardeal e perpendicular que cruza o braço), ou null. */
	private Estacao naLinha(Povoado v, long se, Trilho l, int[] u) {
		Povoados pv = this.ferrovias.povoados();
		double comprimentoDaLinha = l.trecho().comprimento();
		for (Perna p : l.pernas()) {
			if (!p.octilinear() || (p.rumo() / 4 & 1) == 1) {
				continue;
			}
			int[] d = Roteador.vetor(p.rumo());
			if (d[0] * u[0] + d[1] * u[1] != 0) {
				continue;
			}
			// o braço: a reta pelo meio da coluna do centro, no rumo u; o cruzamento com a perna
			int passos;
			int cx;
			int cz;
			if (u[0] != 0) {
				// braço em x (leste ou oeste): a perna corre em z, na coluna x = p.x0
				cx = p.x0();
				cz = v.z();
				passos = (cz - p.z0()) * d[1];
			} else {
				cx = v.x();
				cz = p.z0();
				passos = (cx - p.x0()) * d[0];
			}
			int dist = (cx - v.x()) * u[0] + (cz - v.z()) * u[1];
			if (passos < 0 || passos > p.passos() || dist - v.raio() < PARADA_DE || dist - v.raio() > PARADA_ATE) {
				continue;
			}
			int comprimento = COMPRIMENTO_DE + (int) (pv.dado(se, 1, C_COMPRIMENTO) * COMPRIMENTO_SORTEIO);
			int metade = comprimento / 2 + PLANO_ALEM;
			if (passos < LONGE_DA_PONTA + metade || p.passos() - passos < LONGE_DA_PONTA + metade) {
				continue;
			}
			double estacao = p.s0() + passos;
			if (estacao < LONGE_DO_PATIO || estacao > comprimentoDaLinha - LONGE_DO_PATIO) {
				continue;
			}
			int largura = LARGURA_DE + (int) (pv.dado(se, 1, C_LARGURA) * 4);
			int w = 14 + (int) (pv.dado(se, 2, C_PREDIO) * 9);
			int fundo = 14 + (int) (pv.dado(se, 3, C_PREDIO) * 9);
			int sE = -(dist - v.raio());
			Estacao esboco = new Estacao(v, Tipo.PARADA, l, estacao, cx, cz, u[0], u[1], List.of(-1), comprimento, largura, w, fundo, false, sE, 0,
					List.of());
			int sFrente = -(1 + largura) - fundo;
			List<Reserva> reservas = new ArrayList<>();
			int[] estacaoR = esboco.retangulo(sFrente - 6, -2, -(comprimento / 2) - 1, comprimento / 2 + 1);
			reservas.add(new Reserva(estacaoR[0], estacaoR[1], estacaoR[2], estacaoR[3], se));
			if (sE < sFrente - 6) {
				int[] acesso = esboco.retangulo(sE, sFrente - 6, -6, 6);
				reservas.add(new Reserva(acesso[0], acesso[1], acesso[2], acesso[3], se));
			}
			if (!this.livre(v, l, reservas)) {
				continue;
			}
			return new Estacao(v, Tipo.PARADA, l, estacao, cx, cz, u[0], u[1], List.of(-1), comprimento, largura, w, fundo, false, sE, 0,
					List.copyOf(reservas));
		}
		return null;
	}

	/** As reservas ficam longe das rodovias, dos outros trilhos (o próprio fica de fora), dos outros povoados e do proibido? */
	private boolean livre(Povoado v, Trilho proprio, List<Reserva> reservas) {
		Povoados pv = this.ferrovias.povoados();
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;
		for (Reserva r : reservas) {
			x0 = Math.min(x0, r.x0());
			z0 = Math.min(z0, r.z0());
			x1 = Math.max(x1, r.x1());
			z1 = Math.max(z1, r.z1());
		}
		for (Trecho t : pv.trechosPerto(x0, z0, x1, z1, LONGE_DA_RODOVIA + Povoados.PASSO)) {
			for (int i = 0; i < t.xs().length; i++) {
				for (Reserva r : reservas) {
					if (r.distancia(t.xs()[i], t.zs()[i]) < LONGE_DA_RODOVIA) {
						return false;
					}
				}
			}
		}
		for (Trilho t : this.ferrovias.trilhosPerto(x0, z0, x1, z1, LONGE_DE_TRILHO + Povoados.PASSO)) {
			if (t.semente() == proprio.semente()) {
				continue;
			}
			for (int i = 0; i < t.trecho().xs().length; i++) {
				for (Reserva r : reservas) {
					if (r.distancia(t.trecho().xs()[i], t.trecho().zs()[i]) < LONGE_DE_TRILHO + Ferrovias.MEIA_LARGURA) {
						return false;
					}
				}
			}
		}
		for (Povoado no : pv.nosPerto((x0 + x1) / 2, (z0 + z1) / 2, 1)) {
			if (no.equals(v)) {
				continue;
			}
			for (Reserva r : reservas) {
				if (r.distancia(no.x() + 0.5, no.z() + 0.5) < no.raio() + LONGE_DE_POVOADO) {
					return false;
				}
			}
		}
		for (Reserva r : reservas) {
			for (int x = r.x0(); x <= r.x1() + 7; x += 8) {
				for (int z = r.z0(); z <= r.z1() + 7; z += 8) {
					if (pv.proibido(Math.min(x, r.x1()), Math.min(z, r.z1()))) {
						return false;
					}
				}
			}
		}
		return true;
	}
}
