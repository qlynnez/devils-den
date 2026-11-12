package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Arquiteto.Desenho;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O POSTO DE SAÚDE (a decoração parte 3, a onda 4, a frente 4R, 06/11/2026; a lista §3.4, SA 33, +4S; ⚑ proposta do agente, para o dono
 * julgar nas fotos): a unidade básica, o "hospital da vila", o tipo de prédio novo (Predio.Tipo.POSTO_DE_SAUDE, no fim do enum; a linha no
 * Ambiente.POR_NOME da decoração, a ESPERA_DO_POSTO, no mesmo commit).
 * <p>
 * ONDE: nos LOTES VAZIOS (o terreno que a planta deixou sem prédio: nada de antes muda, só o lote que vira posto): na vila sem hospital,
 * num lote da cruz das ruas principais (até 0,7 do raio; dois lotes vazios vizinhos do mesmo lado da rua viram um posto só), em 70% delas;
 * na metrópole, de 2 a 4, nos lotes vazios longe do centro (de 0,55 do raio para fora). Sem lote vazio que caiba, sem posto. Na RegraDa4R
 * de antes, nada (o lote fica vazio).
 * <p>
 * O DESENHO: só o térreo, de reboco branco com a faixa de painel azul ou verde em cima e a mureta; as janelas altas com a grade; a porta
 * larga no meio da fachada com a marquise de concreto, a calçada de concreto até a rua e o banco do ponto debaixo da marquise; o letreiro
 * (o pictograma da casinha com a cruz e o "UBS") na faixa, em cima da porta. Dentro, a ESPERA na frente do meio (o maior cômodo, com a
 * porta da rua) e as salas dos lados (ou no fundo, no posto estreito), cada uma com a porta para a espera: os CONSULTÓRIOS, a SALA DE
 * VACINA, a SALA DE CURATIVO, a ODONTOLOGIA (70%) e a FARMÁCIA BÁSICA (60%). As variações: inteiro ou meio desabado (o estrago de sempre,
 * pelo estado), com o muro baixo e o portão (35%), sem a odontologia, sem a farmácia básica. As salas nascem VAZIAS: a decoração (a 4S)
 * as mobília pela cara de cada uma (o contrato salas()). A van da saúde na frente é do Carros (a 4C), pelo NaFrente.
 */
public final class PostosDeSaude {
	/** O sal do posto de saúde (os canais 2560 a 2579). */
	public static final long SAL_DOS_POSTOS = 0x0B3A_4E00_0004_2560L;
	static final long C_TEM = 2560, C_LOTE = 2561, C_QUANTOS = 2562, C_ODONTO = 2563, C_FARMACIA = 2564, C_MURO = 2565, C_FAIXA = 2566,
			C_SEMENTE = 2567, C_ESTADO = 2568, C_JANELAS = 2569, C_MARQUISE = 2570;
	/** A chance do posto na vila sem hospital (a ficha: 70%). */
	public static final double NA_VILA = 0.70;
	static final int A = Predio.ALTURA_DO_ANDAR;

	/** A cara de cada sala (o nome é o do Ambiente da decoração). */
	public enum Cara { ESPERA_DO_POSTO, CONSULTORIO, SALA_DE_VACINA, SALA_DE_CURATIVO, ODONTOLOGIA, FARMACIA_BASICA, BANHEIRO }

	/** Uma sala do posto no quadro do lote (o Volume girado: x de x0 a x1, z de z0 a z1, no y 1), a cara e a porta dela {x, z}. */
	public record Sala(Cara cara, int x0, int z0, int x1, int z1, int portaX, int portaZ) {
		public boolean contem(int x, int z) {
			return x >= this.x0 && x <= this.x1 && z >= this.z0 && z <= this.z1;
		}
	}

	/** Um lote vazio da planta (o contrato da 4R: o terreno baldio): o retângulo, o piso, a frente para a rua e a semente do lote. */
	public record LoteVazio(int x0, int z0, int x1, int z1, int piso, Frente frente, long semente, boolean principal, double distancia) {
		int largura() {
			return this.frente == Frente.LESTE || this.frente == Frente.OESTE ? this.z1 - this.z0 + 1 : this.x1 - this.x0 + 1;
		}

		int fundo() {
			return this.frente == Frente.LESTE || this.frente == Frente.OESTE ? this.x1 - this.x0 + 1 : this.z1 - this.z0 + 1;
		}
	}

	private PostosDeSaude() {
	}

	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DOS_POSTOS ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	// ============================================================================================ onde (a planta)
	/** O lote vazio cabe um posto (de frente 11 ou mais e de fundo 10 ou mais)? */
	static boolean cabe(LoteVazio l) {
		return l.largura() >= 10 && l.fundo() >= 10;
	}

	/**
	 * O posto na VILA sem hospital (a PlantaDaVila o chama depois de todos os lotes, do comércio e do coreto), em 70% delas, no primeiro que
	 * couber (de frente 11 ou mais e de fundo 10 ou mais): o maior lote vazio da cruz das ruas principais (até 0,7 do raio; dois vizinhos do
	 * mesmo lado da mesma rua viram um lote só); o maior lote vazio da vila (até 0,85); o muro da casa derrubada da cruz (o lote que só tinha o
	 * muro e o entulho); a casa térrea da cruz. O vazio vira um prédio no fim da lista; o muro e a casa trocam de tipo no lugar (o resto da
	 * lista fica o de antes: só o lote que vira posto muda).
	 */
	static void naVila(Povoado vila, List<Predio> predios, List<LoteVazio> vazios) {
		if (!RegraDa4R.ativa()) {
			return;
		}
		for (Predio p : predios) {
			if (p.tipo() == Tipo.HOSPITAL) {
				return;
			}
		}
		if (dado(vila.semente(), 0, C_TEM) >= NA_VILA) {
			return;
		}
		for (int passo = 0; passo < 2; passo++) {
			List<LoteVazio> candidatos = new ArrayList<>();
			for (LoteVazio l : juntos(vazios)) {
				if ((passo == 1 || l.principal()) && l.distancia() <= (passo == 0 ? 0.7 : 0.85) && cabe(l)) {
					candidatos.add(l);
				}
			}
			if (!candidatos.isEmpty()) {
				// o maior (a área), no empate o mais perto do centro
				candidatos.sort((a, b) -> {
					int c = Integer.compare(b.largura() * b.fundo(), a.largura() * a.fundo());
					return c != 0 ? c : Double.compare(a.distancia(), b.distancia());
				});
				LoteVazio l = candidatos.get(Math.min(candidatos.size() - 1, (int) (dado(vila.semente(), 1, C_LOTE) * Math.min(2, candidatos.size()))));
				predios.add(predio(l, vila.semente()));
				return;
			}
		}
		// sem lote vazio que caiba: o muro (a casa derrubada) e depois a casa térrea, perto da cruz (o meio do lote a até 20 da linha dela)
		for (Tipo tipo : new Tipo[] {Tipo.MURO, Tipo.CASA}) {
			int melhor = -1;
			double perto = Double.MAX_VALUE;
			for (int k = 0; k < predios.size(); k++) {
				Predio q = predios.get(k);
				if (q.tipo() != tipo || tipo == Tipo.CASA && q.andares() > 1) {
					continue;
				}
				boolean deFrente = q.frente() == Frente.NORTE || q.frente() == Frente.SUL;
				int largura = deFrente ? q.largura() : q.profundidade();
				int fundo = deFrente ? q.profundidade() : q.largura();
				double mx = (q.x0() + q.x1()) / 2.0;
				double mz = (q.z0() + q.z1()) / 2.0;
				double daCruz = Math.min(Math.abs(mx - vila.x()), Math.abs(mz - vila.z()));
				double doMeio = Math.hypot(mx - vila.x(), mz - vila.z()) / vila.raio();
				if (largura < 10 || fundo < 10 || daCruz > 20 || doMeio > 0.7) {
					continue;
				}
				double ordem = doMeio + dado(q.semente(), 0, C_LOTE) * 0.2;
				if (ordem < perto) {
					perto = ordem;
					melhor = k;
				}
			}
			if (melhor >= 0) {
				Predio q = predios.get(melhor);
				LoteVazio l = new LoteVazio(q.x0(), q.z0(), q.x1(), q.z1(), q.piso(), q.frente(), q.semente(), true, 0);
				predios.set(melhor, predio(l, vila.semente()));
				return;
			}
		}
	}

	/** Os postos da METRÓPOLE: de 2 a 4, nos lotes vazios que cabem longe do centro (0,55 do raio para fora), espalhados (a 120 um do outro). */
	static List<Predio> naMetropole(Povoado metropole, List<LoteVazio> vazios) {
		List<Predio> saida = new ArrayList<>();
		if (!RegraDa4R.ativa()) {
			return saida;
		}
		int quantos = 2 + (int) (dado(metropole.semente(), 0, C_QUANTOS) * 3);
		List<LoteVazio> candidatos = new ArrayList<>();
		for (LoteVazio l : vazios) {
			if (l.distancia() >= 0.55 && cabe(l)) {
				candidatos.add(l);
			}
		}
		// a ordem pelo sorteio de cada lote (a semente dele): nenhum padrão de lugar
		candidatos.sort((a, b) -> Double.compare(dado(a.semente(), 0, C_LOTE), dado(b.semente(), 0, C_LOTE)));
		for (LoteVazio l : candidatos) {
			if (saida.size() >= quantos) {
				break;
			}
			boolean longe = true;
			for (Predio q : saida) {
				longe &= Math.hypot((q.x0() + q.x1()) / 2.0 - (l.x0() + l.x1()) / 2.0, (q.z0() + q.z1()) / 2.0 - (l.z0() + l.z1()) / 2.0) >= 120;
			}
			if (longe) {
				saida.add(predio(l, metropole.semente()));
			}
		}
		return saida;
	}

	/** Os lotes vazios da lista e, juntos, os pares vizinhos do mesmo lado da mesma rua (a frente e o fundo iguais, a 1 ou 2 um do outro). */
	static List<LoteVazio> juntos(List<LoteVazio> vazios) {
		List<LoteVazio> l = new ArrayList<>(vazios);
		for (int i = 0; i + 1 < vazios.size(); i++) {
			LoteVazio a = vazios.get(i);
			LoteVazio b = vazios.get(i + 1);
			if (a.frente() != b.frente() || a.principal() != b.principal()) {
				continue;
			}
			boolean emX = a.frente() == Frente.NORTE || a.frente() == Frente.SUL;
			boolean mesmaLinha = emX ? a.z0() == b.z0() && a.z1() == b.z1() : a.x0() == b.x0() && a.x1() == b.x1();
			int vao = emX ? Math.max(b.x0() - a.x1(), a.x0() - b.x1()) - 1 : Math.max(b.z0() - a.z1(), a.z0() - b.z1()) - 1;
			if (!mesmaLinha || vao < 1 || vao > 2 || Math.abs(a.piso() - b.piso()) > 1) {
				continue;
			}
			int x0 = Math.min(a.x0(), b.x0());
			int z0 = Math.min(a.z0(), b.z0());
			int x1 = Math.max(a.x1(), b.x1());
			int z1 = Math.max(a.z1(), b.z1());
			l.add(new LoteVazio(x0, z0, x1, z1, Math.min(a.piso(), b.piso()), a.frente(), a.semente() ^ b.semente() * 31, a.principal(),
					(a.distancia() + b.distancia()) / 2));
		}
		return l;
	}

	/** O prédio do posto no lote: 1 andar, de reboco, a frente do lote; o estado pelo sorteio dele (o de sempre das vilas: de 0,3 a 0,95). */
	static Predio predio(LoteVazio l, long sal) {
		long semente = Povoados.mistura(l.semente() ^ sal ^ SAL_DOS_POSTOS);
		double u = dado(semente, 0, C_ESTADO);
		double estado = u < 0.15 ? 0.88 + 0.08 * dado(semente, 1, C_ESTADO) : 0.3 + 0.55 * dado(semente, 2, C_ESTADO);
		return new Predio(Tipo.POSTO_DE_SAUDE, l.x0(), l.z0(), l.x1(), l.z1(), 1, l.piso(), Estilo.REBOCO, l.frente(), estado, semente);
	}

	// ============================================================================================ o desenho
	/** As salas no quadro do desenho de frente para o norte (a fachada em z = 0): a mesma conta para o desenho e para o contrato. */
	static List<Sala> salasDoDesenho(int w, int d, long semente) {
		int bx0 = 1;
		int bx1 = w - 2;
		int bz0 = d >= 11 ? 2 : 1;
		int bz1 = d - 1;
		int ix0 = bx0 + 1;
		int ix1 = bx1 - 1;
		int iz0 = bz0 + 1;
		int iz1 = bz1 - 1;
		int iw = ix1 - ix0 + 1;
		int id = iz1 - iz0 + 1;
		int porta = (bx0 + bx1) / 2;
		// o consultório sempre primeiro; as outras na ordem do sorteio do posto (o posto pequeno, de 2 ou 3 salas, fica com umas ou outras)
		List<Cara> outras = new ArrayList<>(List.of(Cara.SALA_DE_VACINA, Cara.SALA_DE_CURATIVO, Cara.CONSULTORIO));
		if (dado(semente, 0, C_ODONTO) < 0.70) {
			outras.add(Cara.ODONTOLOGIA);
		}
		if (dado(semente, 0, C_FARMACIA) < 0.60) {
			outras.add(Cara.FARMACIA_BASICA);
		}
		outras.sort((a, b) -> Double.compare(dado(semente, a.ordinal(), C_SEMENTE), dado(semente, b.ordinal(), C_SEMENTE)));
		List<Cara> caras = new ArrayList<>();
		caras.add(Cara.CONSULTORIO);
		caras.addAll(outras);
		caras.add(Cara.CONSULTORIO);
		List<Sala> salas = new ArrayList<>();
		List<int[]> lugares = new ArrayList<>();
		if (iw >= 14) {
			// o T: a espera no meio (a frente toda até o fundo), as alas dos lados, cada uma em 1 a 3 salas ao longo do fundo
			int ew = Math.max(4, Math.min(7, iw / 3));
			int ex0 = porta - ew / 2 + 1;
			int ex1 = ex0 + ew - 1;
			salas.add(new Sala(Cara.ESPERA_DO_POSTO, ex0, iz0, ex1, iz1, porta, bz0));
			int nz = id >= 9 ? 3 : id >= 6 ? 2 : 1;
			for (int lado = 0; lado < 2; lado++) {
				int ax0 = lado == 0 ? ix0 : ex1 + 2;
				int ax1 = lado == 0 ? ex0 - 2 : ix1;
				if (ax1 - ax0 + 1 < 2) {
					continue;
				}
				int passo = (id + 1) / nz;
				for (int k = 0; k < nz; k++) {
					int z0 = iz0 + k * passo;
					int z1 = k == nz - 1 ? iz1 : z0 + passo - 2;
					if (z1 - z0 + 1 < 2) {
						continue;
					}
					// a porta: na parede do lado da espera, no meio da sala
					lugares.add(new int[] {ax0, z0, ax1, z1, lado == 0 ? ex0 - 1 : ex1 + 1, (z0 + z1) / 2});
				}
			}
		} else {
			// o posto estreito: a espera na frente (a largura toda, de 3 de fundo), as salas no fundo, lado a lado, com a porta para a espera
			int ez1 = Math.min(iz1 - 3, iz0 + 2);
			salas.add(new Sala(Cara.ESPERA_DO_POSTO, ix0, iz0, ix1, ez1, porta, bz0));
			int nx = iw >= 11 ? 3 : 2;
			int passo = (iw + 1) / nx;
			for (int k = 0; k < nx; k++) {
				int x0 = ix0 + k * passo;
				int x1 = k == nx - 1 ? ix1 : x0 + passo - 2;
				lugares.add(new int[] {x0, ez1 + 2, x1, iz1, (x0 + x1) / 2, ez1 + 1});
			}
		}
		for (int k = 0; k < lugares.size(); k++) {
			int[] l = lugares.get(k);
			salas.add(new Sala(caras.get(Math.min(k, caras.size() - 1)), l[0], l[1], l[2], l[3], l[4], l[5]));
		}
		return salas;
	}

	/**
	 * O DESENHO do posto (de frente para o norte), num lote de w de frente por d de fundo: o corpo de reboco de 1 andar com a laje e a mureta,
	 * a faixa de painel em cima, as janelas altas gradeadas, a porta larga com a marquise, o letreiro, a calçada de concreto, o banco, as
	 * paredes de dentro das salas com as portas e, às vezes, o muro baixo com o portão.
	 */
	static Desenho desenhar(int w, int d, double estado, long semente, SplittableRandom r) {
		int bx0 = 1;
		int bx1 = w - 2;
		int bz0 = d >= 11 ? 2 : 1;
		int bz1 = d - 1;
		int topo = A;
		Volume v = new Volume(w, topo + 3, d);
		Arquiteto.quintal(v, w, d);
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, true);
		Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		Peca faixa = dado(semente, 0, C_FAIXA) < 0.55 ? Peca.PAINEL_AZUL : Peca.PAINEL_VERDE;
		// a fachada varia pela semente (o medidor de repetição, 12/11/2026: dois postos da mesma largura saíam com a mesma fachada na mesma
		// caminhada): as janelas a cada 3 ou a cada 2, a partir de 2 ou de 1; a marquise curta, longa ou nenhuma (abaixo)
		int passo = dado(semente, 0, C_JANELAS) < 0.6 ? 3 : 2;
		int comeco = dado(semente, 1, C_JANELAS) < 0.5 ? 2 : 1;
		// as janelas altas com a grade (y 2 e 3), nas quatro paredes
		for (int lado = 0; lado < 4; lado++) {
			boolean emX = lado < 2;
			int comprimento = emX ? bx1 - bx0 : bz1 - bz0;
			for (int u = comeco; u < comprimento - 1; u += passo) {
				int x = emX ? bx0 + u : lado == 2 ? bx0 : bx1;
				int z = emX ? lado == 0 ? bz0 : bz1 : bz0 + u;
				for (int y = 2; y <= 3; y++) {
					v.por(x, y, z, emX ? Peca.GRADE_X : Peca.GRADE_Z);
				}
			}
		}
		// a faixa de painel na fachada e nos lados, no alto da parede (y 4)
		for (int x = bx0; x <= bx1; x++) {
			v.por(x, topo, bz0, faixa);
		}
		for (int z = bz0; z <= bz1; z++) {
			v.por(bx0, topo, z, faixa);
			v.por(bx1, topo, z, faixa);
		}
		// as salas: as paredes de dentro (do y 1 ao 3) em volta de cada uma, com a porta para a espera
		List<Sala> salas = salasDoDesenho(w, d, semente);
		for (Sala s : salas) {
			if (s.cara() == Cara.ESPERA_DO_POSTO) {
				continue;
			}
			for (int x = s.x0() - 1; x <= s.x1() + 1; x++) {
				for (int z = s.z0() - 1; z <= s.z1() + 1; z++) {
					boolean borda = x == s.x0() - 1 || x == s.x1() + 1 || z == s.z0() - 1 || z == s.z1() + 1;
					if (!borda || x <= bx0 || x >= bx1 || z <= bz0 || z >= bz1) {
						continue;
					}
					for (int y = 1; y < topo; y++) {
						v.por(x, y, z, x == s.portaX() && z == s.portaZ() && y <= 2 ? Peca.AR : Peca.PAREDE);
					}
				}
			}
		}
		// a porta da rua (larga, no meio da fachada), a marquise de concreto em cima e o letreiro na faixa
		int porta = (bx0 + bx1) / 2;
		Arquiteto.porta(v, porta, bz0, true);
		double m = dado(semente, 0, C_MARQUISE);
		int aba = m < 0.45 ? 1 : m < 0.80 ? 2 : -1;
		for (int x = porta - aba; aba > 0 && x <= porta + 1 + aba; x++) {
			if (x > bx0 && x < bx1) {
				v.por(x, 3, bz0 - 1, Peca.LAJE_DE_CONCRETO);
			}
		}
		v.por(porta, topo, bz0, Peca.LETREIRO_DO_POSTO, 0);
		v.marcar(porta, topo, bz0, 0, Volume.MARCA_4R, Obras4R.codigo(0, estado < 0.45 ? 1 : 0, 0, 0));
		v.por(porta + 1, topo, bz0, Peca.LETREIRO_DO_POSTO, 0);
		v.marcar(porta + 1, topo, bz0, 0, Volume.MARCA_4R, Obras4R.codigo(1, estado < 0.45 ? 1 : 0, 0, 0));
		// a calçada de concreto da porta até a rua
		for (int z = 0; z < bz0; z++) {
			for (int x = porta - 1; x <= porta + 2; x++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		// o muro baixo e o portão (35%): o muro de 1 na beira do lote, o portão aberto na frente da calçada
		if (dado(semente, 0, C_MURO) < 0.35) {
			for (int x = 0; x < w; x++) {
				for (int z = 0; z < d; z++) {
					boolean borda = x == 0 || x == w - 1 || z == 0;
					boolean noCorpo = x >= bx0 && x <= bx1 && z >= bz0;
					if (!borda || noCorpo || z == 0 && x >= porta - 1 && x <= porta + 2) {
						continue;
					}
					v.por(x, 1, z, Peca.BASE);
				}
			}
		}
		return new Desenho(v, false);
	}

	/**
	 * As SALAS do posto no Volume do lote (o CONTRATO para a decoração, a 4S: cada cômodo do posto ganha a cara da sala em que ele está;
	 * o resto é a espera): o retângulo de cada uma no quadro do Volume girado (x e z a partir do canto do lote), a cara e a porta.
	 */
	public static List<Sala> salas(Predio p) {
		if (p.tipo() != Tipo.POSTO_DE_SAUDE) {
			return List.of();
		}
		int[] wd = Obras3R.medidas(p);
		List<Sala> l = new ArrayList<>();
		for (Sala s : salasDoDesenho(wd[0], wd[1], p.semente())) {
			int[] a = Obras3R.girar(p, wd[0], wd[1], s.x0(), s.z0());
			int[] b = Obras3R.girar(p, wd[0], wd[1], s.x1(), s.z1());
			int[] q = Obras3R.girar(p, wd[0], wd[1], s.portaX(), s.portaZ());
			l.add(new Sala(s.cara(), Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1]), q[0], q[1]));
		}
		return l;
	}

	/** A cara da célula (x, z) do lote no posto: a da sala que a contém, ou a espera. */
	public static Cara caraEm(Predio p, int x, int z) {
		for (Sala s : salas(p)) {
			if (s.cara() != Cara.ESPERA_DO_POSTO && s.contem(x, z)) {
				return s.cara();
			}
		}
		return Cara.ESPERA_DO_POSTO;
	}
}
